package top.wsdx233.r2droid.ui.glass

import android.app.ActivityManager
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * Square-inspired Liquid Glass config — clean-room re-implementation.
 *
 * Parameters mirror Square (Lelonio/Square, GPL-3.0, ui/glass/GlassEffect.kt):
 * blur, lens height/amount (0..1 mapped to 0..LENS_MAX_DP), vibrancy (saturation),
 * surface opacity, tint hue/strength, highlight opacity, style, per-surface switches.
 * No Square code is copied here: the refraction itself is NOT ported (see GlassSurface.kt).
 * Square defaults are blur 2dp for small pills + a 48dp lens; r2droid uses a heavier
 * default blur (14dp) because disassembly/hex need frost to stay readable.
 */
const val NO_TINT: Float = -1f
const val LENS_MAX_DP: Float = 48f
const val EdgeHighlightAlpha: Float = 0.35f
private const val LENS_MAX_SHARE: Float = 0.45f

enum class GlassStyle {
    /** Blur + saturation + lens rim. Default. */
    LIQUID,
    /** Blur and saturation only: no lens, no rim. */
    BLUR,
    /** No backdrop sampling — translucent tinted fill at surfaceOpacity. Cheapest. */
    TRANSPARENT,
}

enum class GlassComponent { PROJECT, HEX, DISASM, DECOMPILE, NAV_BAR, SHEET }

@Stable
data class GlassEffectConfig(
    val globalEnabled: Boolean = true,
    val vibrancy: Float = 1.2f,
    /** Blur in dp. Square pill default is 2f; r2droid panel default is 14f. */
    val blurRadius: Float = 14f,
    /** 0..1, mapped to 0..[LENS_MAX_DP] dp of lens refraction height. */
    val lensHeight: Float = 0.4f,
    /** 0..1, mapped to 0..[LENS_MAX_DP] dp of lens refraction amount. */
    val lensAmount: Float = 0.6f,
    val frost: Boolean = true,
    val darkGlass: Boolean = false,
    val chromaticAberration: Boolean = false,
    val surfaceTintColor: Color = Color.Unspecified,
    val highlightColor: Color = Color.Unspecified,
    /** Hue in degrees, [NO_TINT] leaves the material as-is. */
    val tintHue: Float = NO_TINT,
    val tintStrength: Float = 0.5f,
    val highlightOpacity: Float = EdgeHighlightAlpha,
    val style: GlassStyle = GlassStyle.LIQUID,
    val surfaceOpacity: Float = 0.5f,
    val liteMode: Boolean = false,
    val navBarEnabled: Boolean = true,
    val sheetsEnabled: Boolean = true,
) {
    fun isEnabledFor(component: GlassComponent): Boolean = globalEnabled && when (component) {
        GlassComponent.NAV_BAR -> navBarEnabled
        else -> true
    }
    val anyComponentEnabled: Boolean get() = globalEnabled
}

val LocalGlassEffectConfig = staticCompositionLocalOf { GlassEffectConfig() }

/** RenderEffect backdrop blur needs API 31+. RuntimeShader refraction needs API 33+. */
fun isGlassSupported(sdkInt: Int = Build.VERSION.SDK_INT): Boolean =
    sdkInt >= Build.VERSION_CODES.S

@Composable
fun isLowRamDevice(): Boolean {
    val context = LocalContext.current
    return remember {
        context.getSystemService(ActivityManager::class.java)?.isLowRamDevice ?: false
    }
}

@Composable
fun isGlassAllowed(): Boolean = isGlassSupported() && !isLowRamDevice()

fun shouldUseTranslucentGlassFallback(style: GlassStyle, renderEffectSupported: Boolean): Boolean =
    style == GlassStyle.TRANSPARENT || !renderEffectSupported

/** Vibrancy 0..2 -> saturation multiplier. 1 matches Square's x1.5 saturation. */
fun glassSaturation(vibrancy: Float): Float = 1f + 0.5f * vibrancy.coerceIn(0f, 2f)

/** Resolution fraction for backdrop work: more blur hides lower resolution. */
fun glassResolutionScale(blurRadiusDp: Float): Float {
    val t = (blurRadiusDp / 8f).coerceIn(0f, 1f)
    return 1f - t * (1f - 0.30f)
}

enum class GlassProfile(val label: String, val config: GlassEffectConfig) {
    Balanced("Balanced", GlassEffectConfig()),
    Vivid("Vivid", GlassEffectConfig(blurRadius = 18f, vibrancy = 1.6f, lensHeight = 0.55f, lensAmount = 0.75f, surfaceOpacity = 0.42f)),
    Performance("Performance", GlassEffectConfig(style = GlassStyle.BLUR, blurRadius = 8f, lensHeight = 0f, lensAmount = 0f, liteMode = true)),
    Clear("Clear", GlassEffectConfig(style = GlassStyle.TRANSPARENT, surfaceOpacity = 0.32f)),
}
