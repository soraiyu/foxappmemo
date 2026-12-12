package com.rtneg.foxappmemo.packagewatch

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rtneg.foxappmemo.data.entity.AppEntity
import com.rtneg.foxappmemo.data.entity.AppRating
import com.rtneg.foxappmemo.data.entity.AppStatus
import com.rtneg.foxappmemo.data.repository.AppRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Handles the one-tap rating actions on the uninstall notification.
 * Updates the memo's rating (creating the memo first if none existed),
 * applies the status rule from [PackageEventLogic], and dismisses the
 * notification.
 */
@AndroidEntryPoint
class RatingActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var appRepository: AppRepository

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_RATE) return
        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: return
        val appName = intent.getStringExtra(EXTRA_APP_NAME) ?: packageName
        val rating = AppRating.fromValue(intent.getIntExtra(EXTRA_RATING, 0)) ?: return
        val appContext = context.applicationContext

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val existing = appRepository.getApp(packageName)
                if (existing == null) {
                    val status = PackageEventLogic.statusForUninstallRating(rating, null)
                        ?: AppStatus.RECONSIDER
                    appRepository.insertAppIfAbsent(
                        AppEntity(
                            packageName = packageName,
                            appName = appName,
                            uninstallDate = System.currentTimeMillis(),
                            rating = rating.value,
                            status = status.label,
                        ),
                    )
                } else {
                    appRepository.updateRating(packageName, rating.value)
                    PackageEventLogic.statusForUninstallRating(
                        rating,
                        AppStatus.fromLabel(existing.status),
                    )?.let { newStatus ->
                        appRepository.updateStatus(packageName, newStatus.label)
                    }
                }
            } finally {
                UninstallNotifier.cancel(appContext, packageName)
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_RATE = "com.rtneg.foxappmemo.action.RATE_UNINSTALLED_APP"
        const val EXTRA_PACKAGE_NAME = "package_name"
        const val EXTRA_APP_NAME = "app_name"
        const val EXTRA_RATING = "rating"
    }
}
