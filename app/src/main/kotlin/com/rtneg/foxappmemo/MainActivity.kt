package com.rtneg.foxappmemo

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.rtneg.foxappmemo.data.repository.InstalledAppsRepository
import com.rtneg.foxappmemo.packagewatch.PackageReconciler
import com.rtneg.foxappmemo.packagewatch.PackageWatchPreferences
import com.rtneg.foxappmemo.packagewatch.UninstallNotifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.rtneg.foxappmemo.ui.navigation.FoxAppMemoNavGraph
import com.rtneg.foxappmemo.ui.theme.FoxAppMemoTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /**
     * Injecting the repository here ensures Hilt creates the singleton (and
     * therefore starts loading the installed-apps list in the background) as
     * soon as the Activity is created, rather than waiting for the first screen
     * that needs the data.
     */
    @Inject
    lateinit var installedAppsRepository: InstalledAppsRepository

    @Inject
    lateinit var packageReconciler: PackageReconciler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Extract shared text from intent (e.g., Play Store share)
        val sharedText: String? = when {
            intent?.action == Intent.ACTION_SEND &&
                intent.type == "text/plain" -> intent.getStringExtra(Intent.EXTRA_TEXT)
            else -> null
        }

        // Package to open when launched from the uninstall notification
        val openPackageName = intent?.getStringExtra(UninstallNotifier.EXTRA_OPEN_PACKAGE)

        requestNotificationPermissionOnce()

        // Catch installs/uninstalls whose broadcasts were skipped by
        // Android's background-execution policy.
        lifecycleScope.launch(Dispatchers.IO) {
            packageReconciler.reconcile()
        }

        setContent {
            FoxAppMemoTheme {
                FoxAppMemoNavGraph(
                    sharedText = sharedText,
                    openPackageName = openPackageName,
                )
            }
        }
    }

    /**
     * Ask for POST_NOTIFICATIONS once (Android 13+) so the uninstall
     * rating notification can appear. If denied, the feature simply
     * stays quiet; About's toggle asks again when switched on.
     */
    private fun requestNotificationPermissionOnce() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (!PackageWatchPreferences.isEnabled(this)) return
        if (UninstallNotifier.hasNotificationPermission(this)) return
        if (PackageWatchPreferences.wasPermissionRequested(this)) return
        PackageWatchPreferences.markPermissionRequested(this)
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            REQUEST_POST_NOTIFICATIONS,
        )
    }

    private companion object {
        const val REQUEST_POST_NOTIFICATIONS = 1001
    }
}
