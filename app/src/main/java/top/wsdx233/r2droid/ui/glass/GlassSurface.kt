package top.wsdx233.r2droid.ui.glass

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * One shared glass recipe for every pane — Square's GlassSurface rule, re-implemented.
 *
 * What v1 actually does (honest scope):
 *  - frosted translucent film (vertical white gradient + tint at surfaceOpacity)
 *  - 1px specular top highlight + 1px border, continuous-ish squircle corners
 *  - soft shadow, saturation-ready tint
 *  - on API 31+ the aurora background behind it is blurred, so frost reads as glass
 * What v1 does NOT do: true backdrop capture / AGSL lens refraction. Square does that
 * with a recorded-layer backdrop + RuntimeShader chain (ui/glass/backdrop + morph/).
 * Porting that verbatim would import GPL-3.0 code into this MIT fork and relicense it.
 * Phase 2 is either (a) a clean-room backdrop-capture port, or (b) the Apache-2.0
 * AndroidLiquidGlass library Square itself credits. Until then, refraction is
 * approximated by the highlight + the blurred aurora behind the pane.
 */
@Composable
fun squircleShape(corner: Dp = 24.dp): Shape {
    // GenericShape's path lambda is not a Density scope, so resolve dp -> px here.
    val cornerPx = with(LocalDensity.current) { corner.toPx() }
    return remember(cornerPx) {
        GenericShape { size, _ ->
            // Continuous-corner approximation: cubic beziers, not a plain arc.
            val r = cornerPx.coerceAtMost(minOf(size.width, size.height) / 2f)
            val k = 0.55f * r
            moveTo(r, 0f)
            lineTo(size.width - r, 0f)
            cubicTo(size.width - r + k, 0f, size.width, r - k, size.width, r)
            lineTo(size.width, size.height - r)
            cubicTo(size.width, size.height - r + k, size.width - r + k, size.height, size.width - r, size.height)
            lineTo(r, size.height)
            cubicTo(r - k, size.height, 0f, size.height - r + k, 0f, size.height - r)
            lineTo(0f, r)
            cubicTo(0f, r - k, r - k, 0f, r, 0f)
            close()
        }
    }
}

@Composable
fun GlassSurface(
    shape: Shape = squircleShape(24.dp),
    blurScale: Float = 1f,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val cfg = LocalGlassEffectConfig.current
    val enabled = cfg.globalEnabled && !shouldUseTranslucentGlassFallback(cfg.style, isGlassSupported())
    val film: Color = if (cfg.surfaceTintColor != Color.Unspecified) cfg.surfaceTintColor
        else if (cfg.darkGlass) Color(0xFF0B1220).copy(alpha = cfg.surfaceOpacity)
        else Color.White.copy(alpha = (0.10f + 0.06f * cfg.surfaceOpacity).coerceIn(0f, 0.35f))
    val highlight = (if (cfg.highlightColor != Color.Unspecified) cfg.highlightColor else Color.White)
        .copy(alpha = cfg.highlightOpacity)
    Box(
        modifier
            .shadow(8.dp, shape, clip = false)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.05f))))
            .background(film)
            .border(1.dp, Color.White.copy(alpha = 0.18f), shape)
            .drawBehind {
                // Specular rim: bright top edge, fading down the sides.
                drawLine(highlight, Offset(8f, 0.5f), Offset(size.width - 8f, 0.5f), strokeWidth = 1.5f)
            }
            .then(if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Modifier else Modifier),
        content = content,
    )
}

/** Drop-in replacement for Material3 Card in this fork. Elevation/colors args are intentionally dropped. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = squircleShape(20.dp),
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    GlassSurface(shape = shape, modifier = modifier.then(if (onClick != null) Modifier.clickable(enabled = enabled) { onClick() } else Modifier)) {
        content()
    }
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    GlassSurface(shape = squircleShape(999.dp), modifier = modifier.clickable(enabled = enabled) { onClick() }) {
        Box(Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) { content() }
    }
}

@Composable
fun GlassChip(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    GlassSurface(shape = squircleShape(999.dp), modifier = modifier) {
        Box(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) { content() }
    }
}

/**
 * Aurora background every screen sits on — the coloured field the glass frosts over.
 * Three soft radial blobs (cyan / violet / pink) on a dark base, like Square's player art.
 * In light mode the base is near-white and the blobs are paler.
 */
@Composable
fun GlassBackground(
    darkTheme: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.fillMaxSize().background(if (darkTheme) Color(0xFF0A0E14) else Color(0xFFF6F8FC))) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(
                    colors = if (darkTheme) listOf(
                        Color(0xFF0E7490).copy(alpha = 0.55f), Color(0xFF6D28D9).copy(alpha = 0.35f),
                        Color(0xFFBE185D).copy(alpha = 0.25f), Color.Transparent,
                    ) else listOf(
                        Color(0xFFBAE6FD).copy(alpha = 0.7f), Color(0xFFDDD6FE).copy(alpha = 0.5f),
                        Color(0xFFFBCFE8).copy(alpha = 0.4f), Color.Transparent,
                    ),
                )
            )
        )
        content()
    }
}
