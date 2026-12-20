package com.noorlearn

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.notifications.CloudNotificationChecker
import com.noorlearn.notifications.CloudPushManager
import com.noorlearn.notifications.ReminderNotifications
import com.noorlearn.notifications.ReminderScheduler
import com.noorlearn.ui.navigation.AppNavigation
import com.noorlearn.ui.theme.*
import dagger.hilt.android.AndroidEntryPoint
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.handleDeeplinks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

// ═══════════════════════════════════════════════════════════════
// NoorLearn Color Scheme — Modern Islamic Minimalism
// Primary: Deep Emerald Green | Secondary: Soft Gold
// Background: Warm Ivory | Cards: Pure White
// ═══════════════════════════════════════════════════════════════
private val NoorLearnColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = LightGreen,
    onPrimaryContainer = PrimaryGreenDark,
    secondary = OrangeAccent,
    secondaryContainer = OrangeLight,
    tertiary = GoldAccent,
    tertiaryContainer = GoldLight,
    background = BeigeBackground,
    surface = CardWhite,
    surfaceVariant = SurfaceElevated,
    onBackground = DarkText,
    onSurface = DarkText,
    onSurfaceVariant = GrayText,
    outline = BorderLight,
    outlineVariant = DividerLight,
    error = ErrorRed
)

private val MidnightSanctuaryColorScheme = darkColorScheme(
    primary = Color(0xFF43B59E),
    onPrimary = Color(0xFF06211D),
    primaryContainer = Color(0xFF143C36),
    onPrimaryContainer = Color(0xFFD6F3EC),
    secondary = Color(0xFFD8B75C),
    secondaryContainer = Color(0xFF3A3118),
    tertiary = Color(0xFF8AA8D6),
    tertiaryContainer = Color(0xFF1B2B45),
    background = Color(0xFF0B1A19),
    surface = Color(0xFF122624),
    surfaceVariant = Color(0xFF193230),
    onBackground = Color(0xFFF3EFE6),
    onSurface = Color(0xFFF3EFE6),
    onSurfaceVariant = Color(0xFFB5C3C0),
    outline = Color(0xFF2B4643),
    outlineVariant = Color(0xFF1E3734),
    error = Color(0xFFF28B82)
)

val LocalIsDarkTheme = compositionLocalOf { false }

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var supabaseClient: SupabaseClient

    @Inject
    lateinit var userPreferences: UserPreferencesDataStore

    private var pendingNotificationRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen BEFORE super.onCreate()
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Handle Supabase Auth deep links & local reminder deep links
        handleAuthRedirectIntent(intent)
        extractNotificationRoute(intent)

        // Ensure notification channels exist & keep offline alarms synced on launch
        ReminderNotifications.ensureChannels(applicationContext)
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching {
                ReminderScheduler.rescheduleFromPreferences(applicationContext, userPreferences)
            }
            runCatching {
                CloudNotificationChecker.checkWhenOnline(applicationContext, userPreferences)
            }
            runCatching {
                val lang = userPreferences.appLanguage.first()
                CloudPushManager.syncTopics(applicationContext, lang, userPreferences)
                CloudPushManager.syncTokenToSupabase(applicationContext, supabaseClient, userPreferences)
            }
        }

        // Keep splash visible until theme finishes loading
        splashScreen.setKeepOnScreenCondition { false }

        enableEdgeToEdge()
        setContent {
            val isDark by userPreferences.darkThemeEnabled.collectAsState(initial = false)
            NoorThemeState.isDark = isDark
            val view = LocalView.current
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
            val scheme = if (isDark) MidnightSanctuaryColorScheme else NoorLearnColorScheme
            CompositionLocalProvider(LocalIsDarkTheme provides isDark) {
                MaterialTheme(
                    colorScheme = scheme,
                    typography = NoorLearnTypography
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = scheme.background
                    ) {
                        AppNavigation(
                            pendingNotificationRoute = pendingNotificationRoute,
                            onNotificationRouteConsumed = { pendingNotificationRoute = null }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthRedirectIntent(intent)
        extractNotificationRoute(intent)
    }

    private fun extractNotificationRoute(intent: Intent?) {
        val route = intent?.getStringExtra(ReminderNotifications.EXTRA_TARGET_ROUTE)
        if (!route.isNullOrBlank()) {
            pendingNotificationRoute = route
            intent.removeExtra(ReminderNotifications.EXTRA_TARGET_ROUTE)
        }
    }

    private fun handleAuthRedirectIntent(intent: Intent?) {
        val data = intent?.data ?: return
        val oauthError = data.getQueryParameter("error_description")
            ?: data.getQueryParameter("error")
        if (!oauthError.isNullOrBlank()) {
            Log.w("MainActivity", "OAuth redirect error: $oauthError")
            Toast.makeText(this, "Sign-in cancelled or failed: $oauthError", Toast.LENGTH_LONG).show()
            return
        }
        Log.w(
            "MainActivity",
            "Handling auth deeplink scheme=${data.scheme}, host=${data.host}, hasCode=${data.getQueryParameter("code") != null}"
        )
        supabaseClient.handleDeeplinks(intent)
    }
}
