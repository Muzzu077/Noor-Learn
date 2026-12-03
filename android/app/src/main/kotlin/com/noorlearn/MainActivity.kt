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
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.noorlearn.ui.navigation.AppNavigation
import com.noorlearn.ui.theme.*
import dagger.hilt.android.AndroidEntryPoint
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.handleDeeplinks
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

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var supabaseClient: SupabaseClient

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen BEFORE super.onCreate()
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Handle Supabase Auth deep links (e.g., OAuth PKCE callback & email confirmation)
        handleAuthRedirectIntent(intent)

        // Keep splash visible until theme finishes loading
        splashScreen.setKeepOnScreenCondition { false }

        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = NoorLearnColorScheme,
                typography = NoorLearnTypography
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BeigeBackground
                ) {
                    AppNavigation()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleAuthRedirectIntent(intent)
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
