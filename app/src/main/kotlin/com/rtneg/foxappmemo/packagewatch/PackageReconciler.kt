package com.rtneg.foxappmemo.packagewatch

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.rtneg.foxappmemo.data.entity.AppEntity
import com.rtneg.foxappmemo.data.entity.AppStatus
import com.rtneg.foxappmemo.data.repository.AppRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Launch-time fallback for [PackageChangeReceiver].
 *
 * PACKAGE_ADDED / PACKAGE_REMOVED broadcasts can be skipped by Android's
 * background-execution policy when the app sits in a low standby bucket
 * (observed on a real device: "skipped by policy at enqueue: Background
 * execution not allowed"). Reconciling on launch catches what the
 * broadcast missed:
 *
 * - Apps installed since the feature was enabled that have no memo yet
 *   are auto-registered as "trying".
 * - Memos that were recorded while installed (installDate set), are
 *   still unrated, and whose package has since disappeared get their
 *   uninstall date stamped and trigger the rating notification.
 */
@Singleton
class PackageReconciler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appRepository: AppRepository,
) {

    suspend fun reconcile() {
        if (!PackageWatchPreferences.isEnabled(context)) return
        val enabledSince = PackageWatchPreferences.enabledSince(context)
        val pm = context.packageManager
        val installed = installedPackages(pm)
        val memos = appRepository.getAllAppsWithTags().first().map { it.app }
        val memoPackages = memos.mapTo(mutableSetOf()) { it.packageName }

        // New installs the broadcast may have missed.
        for (info in installed) {
            val packageName = info.packageName
            if (packageName == context.packageName) continue
            if (packageName in memoPackages) continue
            if ((info.flags and ApplicationInfo.FLAG_SYSTEM) != 0) continue
            val firstInstallTime = firstInstallTime(pm, packageName) ?: continue
            if (firstInstallTime < enabledSince) continue
            appRepository.insertAppIfAbsent(
                AppEntity(
                    packageName = packageName,
                    appName = pm.getApplicationLabel(info).toString(),
                    installDate = firstInstallTime,
                    status = AppStatus.TRYING.label,
                ),
            )
        }

        // Uninstalls the broadcast may have missed.
        val installedPackages = installed.mapTo(mutableSetOf()) { it.packageName }
        for (memo in memos) {
            if (memo.packageName in installedPackages) continue
            if (memo.installDate == null || memo.uninstallDate != null) continue
            if (memo.rating != null) continue
            appRepository.markUninstalled(memo.packageName, System.currentTimeMillis())
            UninstallNotifier.showRatingNotification(
                context = context,
                packageName = memo.packageName,
                appName = memo.appName,
            )
        }
    }

    private fun installedPackages(pm: PackageManager): List<ApplicationInfo> =
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledApplications(PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getInstalledApplications(0)
            }
        } catch (_: Exception) {
            emptyList()
        }

    private fun firstInstallTime(pm: PackageManager, packageName: String): Long? =
        try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
            info.firstInstallTime
        } catch (_: PackageManager.NameNotFoundException) {
            null
        }
}
