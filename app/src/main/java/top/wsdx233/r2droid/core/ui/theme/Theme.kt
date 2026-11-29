package top.wsdx233.r2droid.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import top.wsdx233.r2droid.ui.glass.GlassBackground
import top.wsdx233.r2droid.ui.glass.GlassStore
import top.wsdx233.r2droid.ui.glass.LocalGlassEffectConfig

val LocalDarkTheme = androidx.compose.runtime.compositionLocalOf { false }

// Square-style glass palettes (was: stock Material purple). Dark is the default look:
// deep navy base for the aurora, icy cyan primary so disassembly stays readable on glass.
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    secondary = Color(0xFFA5B4FC),
    tertiary = Color(0xFF67E8F9),
    background = Color(0xFF0A0E14),
    surface = Color(0xFF121826),
    surfaceVariant = Color(0xFF1A2233),
    onPrimary = Color(0xFF082F49),
    onBackground = Color(0xFFE2E8F0),
    onSurface = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF94A3B8),
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0369A1),
    secondary = Color(0xFF4F46E5),
    tertiary = Color(0xFF0891B2),
    background = Color(0xFFF6F8FC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE8EEF7),
    onPrimary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF475569),
)

@Composable
fun R2droidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is OFF by default in the glass fork: wallpaper colours would
    // fight the single glass recipe (Square's rule: one material everywhere).
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val glassConfig by GlassStore.config.collectAsState()
    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalGlassEffectConfig provides glassConfig,
    ) {
        MaterialTheme(colorScheme = colorScheme, typography = Typography) {
            GlassBackground(darkTheme = darkTheme) { content() }
        }
    }
}
