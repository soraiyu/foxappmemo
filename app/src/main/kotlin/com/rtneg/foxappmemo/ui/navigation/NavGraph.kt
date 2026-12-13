package com.rtneg.foxappmemo.ui.navigation

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rtneg.foxappmemo.ui.screen.about.AboutScreen
import com.rtneg.foxappmemo.ui.screen.addedit.AddEditScreen
import com.rtneg.foxappmemo.ui.screen.installedapps.InstalledAppsScreen
import com.rtneg.foxappmemo.ui.screen.main.MainScreen
import com.rtneg.foxappmemo.ui.screen.onboarding.OnboardingScreen

private const val PREFS_NAME = "foxappmemo_prefs"
// Onboarding flag lives in its own file, excluded from Auto Backup
// (see res/xml/backup_rules.xml), so a reinstall shows it again.
private const val ONBOARDING_PREFS_NAME = "foxappmemo_onboarding"
private const val KEY_ONBOARDING_SHOWN = "onboarding_shown"

private const val ROUTE_ONBOARDING = "onboarding"
private const val ROUTE_MAIN = "main"
private const val ROUTE_ADD_EDIT = "add_edit"
private const val ROUTE_INSTALLED_APPS = "installed_apps"
private const val ROUTE_ABOUT = "about"
private const val ROUTE_HOW_TO = "how_to"
private const val ARG_PACKAGE_NAME = "packageName"
private const val ARG_APP_NAME = "appName"

@Composable
fun FoxAppMemoNavGraph(sharedText: String? = null, openPackageName: String? = null) {
    val navController = rememberNavController()
    val appContext = LocalContext.current.applicationContext

    val startDestination = remember {
        val prefs = appContext.getSharedPreferences(ONBOARDING_PREFS_NAME, Context.MODE_PRIVATE)
        // Migration: older versions kept the flag in the backed-up prefs file.
        val legacy = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_ONBOARDING_SHOWN, false) ||
            legacy.getBoolean(KEY_ONBOARDING_SHOWN, false)
        ) ROUTE_MAIN else ROUTE_ONBOARDING
    }

    // Launched from the uninstall notification: open that app's memo.
    LaunchedEffect(openPackageName) {
        if (openPackageName != null && startDestination == ROUTE_MAIN) {
            val encoded = Uri.encode(openPackageName)
            navController.navigate("$ROUTE_ADD_EDIT?$ARG_PACKAGE_NAME=$encoded")
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(ROUTE_ONBOARDING) {
            OnboardingScreen(
                onComplete = {
                    appContext.getSharedPreferences(ONBOARDING_PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(KEY_ONBOARDING_SHOWN, true)
                        .commit()
                    navController.navigate(ROUTE_MAIN) {
                        popUpTo(ROUTE_ONBOARDING) { inclusive = true }
                    }
                },
            )
        }

        composable(ROUTE_MAIN) {
            MainScreen(
                onNavigateToAddEdit = { packageName ->
                    if (packageName != null) {
                        val encoded = Uri.encode(packageName)
                        navController.navigate("$ROUTE_ADD_EDIT?$ARG_PACKAGE_NAME=$encoded")
                    } else {
                        navController.navigate(ROUTE_ADD_EDIT)
                    }
                },
                onNavigateToInstalledApps = {
                    navController.navigate(ROUTE_INSTALLED_APPS)
                },
                onNavigateToAbout = {
                    navController.navigate(ROUTE_ABOUT)
                },
            )
        }

        composable(
            route = "$ROUTE_ADD_EDIT?$ARG_PACKAGE_NAME={$ARG_PACKAGE_NAME}&$ARG_APP_NAME={$ARG_APP_NAME}",
            arguments = listOf(
                navArgument(ARG_PACKAGE_NAME) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument(ARG_APP_NAME) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) { backStackEntry ->
            val packageName = backStackEntry.arguments?.getString(ARG_PACKAGE_NAME)
            AddEditScreen(
                onNavigateBack = { navController.popBackStack() },
                sharedText = if (packageName == null) sharedText else null,
            )
        }

        composable(ROUTE_INSTALLED_APPS) {
            InstalledAppsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddEdit = { packageName, appName ->
                    val encodedPkg = Uri.encode(packageName)
                    val encodedName = Uri.encode(appName)
                    navController.navigate(
                        "$ROUTE_ADD_EDIT?$ARG_PACKAGE_NAME=$encodedPkg&$ARG_APP_NAME=$encodedName",
                    )
                },
            )
        }
        composable(ROUTE_ABOUT) {
            AboutScreen(
                onNavigateBack = { navController.popBackStack() },
                onHowToUse = { navController.navigate(ROUTE_HOW_TO) },
            )
        }
        composable(ROUTE_HOW_TO) {
            OnboardingScreen(
                onComplete = { navController.popBackStack() },
                isReplay = true,
            )
        }
    }
}
