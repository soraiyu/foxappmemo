package com.rtneg.foxappmemo.packagewatch

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.rtneg.foxappmemo.data.entity.AppEntity
import com.rtneg.foxappmemo.data.entity.AppStatus
import com.rtneg.foxappmemo.data.repository.AppRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Watches app installs and uninstalls so the memo exists before the user
 * has to remember anything:
 *
 * - New install (non-system): auto-register a memo with status "trying".
 *   Reinstalls keep the existing memo/rating; only the dates refresh.
 * - Uninstall: stamp the uninstall date and, if the app is still unrated,
 *   ask "how was it?" via a notification with one-tap rating actions.
 *
 * Updates (EXTRA_REPLACING) and this app itself are ignored.
 */
@AndroidEntryPoint
class PackageChangeReceiver : BroadcastReceiver() {

    @Inject
    lateinit var appRepository: AppRepository

    override fun onReceive(context: Context, intent: Intent) {
        val packageName = intent.data?.schemeSpecificPart ?: return
        val replacing = intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
        val enabled = PackageWatchPreferences.isEnabled(context)
        val isSelf = packageName == context.packageName

        when (intent.action) {
            Intent.ACTION_PACKAGE_ADDED ->
                handleAdded(context, packageName, enabled, isSelf, replacing)
            Intent.ACTION_PACKAGE_REMOVED ->
                handleRemoved(context, packageName, enabled, isSelf, replacing)
        }
    }

    private fun handleAdded(
        context: Context,
        packageName: String,
        enabled: Boolean,
        isSelf: Boolean,
        replacing: Boolean,
    ) {
        // Resolve label/system flag synchronously while the package exists.
        val appInfo = try {
            context.packageManager.getApplicationInfo(packageName, 0)
        } catch (_: PackageManager.NameNotFoundException) {
            return
        }
        val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        val appName = context.packageManager.getApplicationLabel(appInfo).toString()
        val installDate = firstInstallTime(context, packageName)

        goAsyncLaunch {
            val existing = appRepository.getApp(packageName)
            when (
                PackageEventLogic.onPackageAdded(
                    enabled = enabled,
                    isSelf = isSelf,
                    replacing = replacing,
                    isSystemApp = isSystemApp,
                    hasExistingMemo = existing != null,
                )
            ) {
                PackageEventLogic.AddedAction.IGNORE -> Unit
                PackageEventLogic.AddedAction.REGISTER_NEW ->
                    appRepository.insertAppIfAbsent(
                        AppEntity(
                            packageName = packageName,
                            appName = appName,
                            installDate = installDate,
                            status = AppStatus.TRYING.label,
                        ),
                    )
                PackageEventLogic.AddedAction.MARK_REINSTALLED ->
                    appRepository.markReinstalled(packageName, installDate)
            }
        }
    }

    private fun handleRemoved(
        context: Context,
        packageName: String,
        enabled: Boolean,
        isSelf: Boolean,
        replacing: Boolean,
    ) {
        val appContext = context.applicationContext
        goAsyncLaunch {
            val existing = appRepository.getApp(packageName)
            val action = PackageEventLogic.onPackageRemoved(
                enabled = enabled,
                isSelf = isSelf,
                replacing = replacing,
                hasExistingMemo = existing != null,
                existingRating = existing?.rating,
            )
            if (action == PackageEventLogic.RemovedAction.IGNORE) return@goAsyncLaunch

            if (existing != null) {
                appRepository.markUninstalled(packageName, System.currentTimeMillis())
            }
            // After uninstall the label can no longer be resolved, so fall
            // back to the package name when no memo exists.
            UninstallNotifier.showRatingNotification(
                context = appContext,
                packageName = packageName,
                appName = existing?.appName ?: packageName,
            )
        }
    }

    private fun firstInstallTime(context: Context, packageName: String): Long =
        try {
            val pm = context.packageManager
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
            info.firstInstallTime
        } catch (_: PackageManager.NameNotFoundException) {
            System.currentTimeMillis()
        }

    /** Run [block] asynchronously while keeping the receiver alive. */
    private fun goAsyncLaunch(block: suspend () -> Unit) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                block()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
