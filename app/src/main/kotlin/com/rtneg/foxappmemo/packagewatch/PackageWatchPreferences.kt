package com.rtneg.foxappmemo.packagewatch

import android.content.Context

/**
 * Preferences for the install/uninstall watcher feature.
 *
 * Uses the same SharedPreferences file as the onboarding flag
 * (see NavGraph) so all app preferences live in one place.
 */
object PackageWatchPreferences {

    const val PREFS_NAME = "foxappmemo_prefs"
    private const val KEY_ENABLED = "package_watch_enabled"
    private const val KEY_PERMISSION_REQUESTED = "notification_permission_requested"
    private const val KEY_ENABLED_SINCE = "package_watch_enabled_since"

    /** The feature is on by default; the user can turn it off in About. */
    fun isEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        val editor = prefs(context).edit().putBoolean(KEY_ENABLED, enabled)
        if (enabled) {
            // Only apps installed after this moment are auto-registered by
            // the launch-time reconciliation, so turning the feature on
            // does not flood the list with everything already installed.
            editor.putLong(KEY_ENABLED_SINCE, System.currentTimeMillis())
        }
        editor.apply()
    }

    /**
     * When the feature was first seen enabled. Initialised lazily on first
     * launch so pre-existing installs are not auto-registered en masse.
     */
    fun enabledSince(context: Context): Long {
        val prefs = prefs(context)
        val since = prefs.getLong(KEY_ENABLED_SINCE, 0L)
        if (since != 0L) return since
        val now = System.currentTimeMillis()
        prefs.edit().putLong(KEY_ENABLED_SINCE, now).apply()
        return now
    }

    /**
     * Whether we have already asked for POST_NOTIFICATIONS once at launch.
     * After that we do not nag on every launch; turning the feature on in
     * About asks again.
     */
    fun wasPermissionRequested(context: Context): Boolean =
        prefs(context).getBoolean(KEY_PERMISSION_REQUESTED, false)

    fun markPermissionRequested(context: Context) {
        prefs(context).edit().putBoolean(KEY_PERMISSION_REQUESTED, true).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
