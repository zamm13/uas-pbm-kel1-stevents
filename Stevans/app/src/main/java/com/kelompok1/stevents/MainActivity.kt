package com.kelompok1.stevents

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kelompok1.stevents.data.ThemeMode
import com.kelompok1.stevents.ui.components.SteventsBottomBar
import com.kelompok1.stevents.ui.components.bottomNavItems
import com.kelompok1.stevents.ui.navigation.SteventsNavHost
import com.kelompok1.stevents.ui.navigation.SteventsRoutes
import com.kelompok1.stevents.ui.theme.LocalSteventsDarkTheme
import com.kelompok1.stevents.ui.theme.SteventsTheme
import com.kelompok1.stevents.ui.welcome.WelcomeScreen
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    private val pendingDetailId = MutableStateFlow<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (savedInstanceState == null) {
            consumeNavigationIntent(intent)
        }

        val app = application as SteventsApp
        val userPrefsRepo = app.userPreferencesRepository

        setContent {
            val themeMode by userPrefsRepo.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            val onboardingCompleted by userPrefsRepo.onboardingCompleted
                .collectAsStateWithLifecycle(initialValue = null)
            val navigateToDetailId by pendingDetailId.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            SteventsTheme(darkTheme = darkTheme) {
                when (onboardingCompleted) {
                    false -> WelcomeScreen(
                        onStart = { app.completeOnboarding() }
                    )
                    true -> SteventsMainApp(
                        navigateToDetailId = navigateToDetailId ?: -1L,
                        onDetailNavigationHandled = { pendingDetailId.value = null }
                    )
                    null -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeNavigationIntent(intent)
    }

    private fun consumeNavigationIntent(intent: Intent?) {
        val agendaId = intent?.getLongExtra("navigate_to_detail", -1L) ?: -1L
        if (agendaId > 0) {
            intent?.removeExtra("navigate_to_detail")
            pendingDetailId.value = agendaId
        }
    }
}

@Composable
fun SteventsMainApp(
    navigateToDetailId: Long = -1L,
    onDetailNavigationHandled: () -> Unit = {}
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomNavItems.map { it.route }
    val darkTheme = LocalSteventsDarkTheme.current
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                !(darkTheme || currentRoute == SteventsRoutes.MINGGU_INI)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                SteventsBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(SteventsRoutes.MINGGU_INI) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        SteventsNavHost(
            navController = navController,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        )
    }

    if (navigateToDetailId > 0) {
        LaunchedEffect(navigateToDetailId) {
            navController.navigate(SteventsRoutes.detail(navigateToDetailId, LocalDate.now().toString()))
            onDetailNavigationHandled()
        }
    }
}
