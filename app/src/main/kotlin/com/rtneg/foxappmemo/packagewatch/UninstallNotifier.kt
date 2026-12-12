package com.rtneg.foxappmemo.packagewatch

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rtneg.foxappmemo.MainActivity
import com.rtneg.foxappmemo.R
import com.rtneg.foxappmemo.data.entity.AppRating

/**
 * Builds the "how was that app?" notification shown when an app is
 * uninstalled. Each rating is a one-tap action handled by
 * [RatingActionReceiver]; tapping the body opens the memo in the app.
 */
object UninstallNotifier {

    const val CHANNEL_ID = "uninstall_rating"

    /** Intent extra carrying the package to open in MainActivity. */
    const val EXTRA_OPEN_PACKAGE = "open_package_name"

    fun notificationIdFor(packageName: String): Int = packageName.hashCode()

    /**
     * Show the rating notification for [packageName].
     * Silently does nothing when notification permission is not granted.
     */
    fun showRatingNotification(context: Context, packageName: String, appName: String) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val notificationId = notificationIdFor(packageName)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(EXTRA_OPEN_PACKAGE, packageName)
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(R.string.uninstall_notification_title, appName))
            .setContentText(context.getString(R.string.uninstall_notification_text))
            .setContentIntent(openPendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        AppRating.entries.forEach { rating ->
            val actionIntent = Intent(context, RatingActionReceiver::class.java).apply {
                action = RatingActionReceiver.ACTION_RATE
                putExtra(RatingActionReceiver.EXTRA_PACKAGE_NAME, packageName)
                putExtra(RatingActionReceiver.EXTRA_APP_NAME, appName)
                putExtra(RatingActionReceiver.EXTRA_RATING, rating.value)
            }
            val actionPendingIntent = PendingIntent.getBroadcast(
                context,
                // Distinct request code per (package, rating) pair.
                notificationId * 10 + rating.value,
                actionIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            builder.addAction(0, context.getString(rating.labelResId), actionPendingIntent)
        }

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (_: SecurityException) {
            // Permission revoked between the check and posting; stay quiet.
        }
    }

    fun cancel(context: Context, packageName: String) {
        NotificationManagerCompat.from(context).cancel(notificationIdFor(packageName))
    }

    fun hasNotificationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    private fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_uninstall),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notification_channel_uninstall_desc)
        }
        manager.createNotificationChannel(channel)
    }
}
