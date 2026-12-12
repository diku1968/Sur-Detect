package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.AiRiyazViewModel
import com.example.ui.screens.AiTeacherScreen
import com.example.ui.screens.ClassicalPracticeScreen
import com.example.ui.screens.DetailedReportScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PitchDetectorScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SongAnalysisScreen
import com.example.ui.screens.SongPracticeScreen
import com.example.ui.screens.SurRepairScreen
import com.example.ui.screens.WesternPracticeScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.SongAnalysisViewModel
import com.example.ui.viewmodel.SurDetectViewModel
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            try {
                FirebaseApp.initializeApp(context)
            } catch (ex: Exception) {
                Log.w(TAG, "FirebaseApp initialization skipped (google-services.json not present): ${ex.message}")
                return
            }
        }

        val app = FirebaseApp.getInstance()
        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = app.persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            FirebaseAppCheck.getInstance(app).installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance(app).installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                }
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                SurDetectApp()
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Pitch : Screen("pitch", "Pitch", Icons.Default.Mic)
    object SongAnalysis : Screen("song_analysis", "Analysis", Icons.Default.Audiotrack)
    object Classical : Screen("classical", "Classical", Icons.Default.MusicNote)
    object Western : Screen("western", "Western", Icons.Default.GraphicEq)
    object Songs : Screen("songs", "Songs", Icons.Default.QueueMusic)
    object AiTeacher : Screen("ai_teacher", "AI Teacher", Icons.Default.AutoAwesome)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
}

@Composable
fun SurDetectApp() {
    val navController = rememberNavController()
    val viewModel: SurDetectViewModel = viewModel()
    val aiViewModel: AiRiyazViewModel = viewModel()
    val songAnalysisViewModel: SongAnalysisViewModel = viewModel()

    val items = listOf(
        Screen.Home,
        Screen.Pitch,
        Screen.SongAnalysis,
        Screen.Classical,
        Screen.Western,
        Screen.AiTeacher,
        Screen.Profile
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(viewModel = viewModel, navController = navController)
            }
            composable(Screen.Pitch.route) {
                PitchDetectorScreen(viewModel = viewModel)
            }
            composable(Screen.SongAnalysis.route) {
                SongAnalysisScreen(viewModel = songAnalysisViewModel, navController = navController)
            }
            composable(Screen.Classical.route) {
                ClassicalPracticeScreen(viewModel = viewModel)
            }
            composable(Screen.Western.route) {
                WesternPracticeScreen(viewModel = viewModel)
            }
            composable(Screen.Songs.route) {
                SongPracticeScreen(viewModel = viewModel)
            }
            composable(Screen.AiTeacher.route) {
                AiTeacherScreen(viewModel = viewModel, aiViewModel = aiViewModel)
            }
            composable(Screen.Profile.route) {
                ProfileScreen(viewModel = viewModel)
            }
            composable(
                route = "detailed_report/{analysisId}",
                arguments = listOf(navArgument("analysisId") { type = NavType.LongType })
            ) { backStackEntry ->
                val analysisId = backStackEntry.arguments?.getLong("analysisId") ?: 0L
                DetailedReportScreen(analysisId = analysisId, viewModel = songAnalysisViewModel, navController = navController)
            }
            composable(
                route = "sur_repair/{analysisId}",
                arguments = listOf(navArgument("analysisId") { type = NavType.LongType })
            ) { backStackEntry ->
                val analysisId = backStackEntry.arguments?.getLong("analysisId") ?: 0L
                SurRepairScreen(analysisId = analysisId, navController = navController)
            }
        }
    }
}
