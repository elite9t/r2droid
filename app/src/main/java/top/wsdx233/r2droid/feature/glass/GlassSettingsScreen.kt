package top.wsdx233.r2droid.feature.glass

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import top.wsdx233.r2droid.ui.glass.GlassProfile
import top.wsdx233.r2droid.ui.glass.GlassStore
import top.wsdx233.r2droid.ui.glass.GlassStyle
import top.wsdx233.r2droid.ui.glass.GlassSurface

/**
 * Glass settings — Square's GlassSettings, adapted: profiles at the top,
 * sliders for blur / lens / vibrancy / opacity, style + lite mode.
 * Open from Settings (see RESKIN.md for the one-line wiring).
 */
@Composable
fun GlassSettingsScreen() {
    val cfg by GlassStore.config.collectAsState()
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Glass", style = MaterialTheme.typography.headlineMedium)
            Text("Square-style Liquid Glass. Refraction is approximated in v1 — see RESKIN.md.",
                style = MaterialTheme.typography.bodySmall)
        }
        item {
            GlassSurface {
                Column(Modifier.padding(16.dp)) {
                    Text("Profile", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassProfile.entries.forEach { p ->
                            Button(onClick = { GlassStore.setProfile(p) }) { Text(p.label) }
                        }
                    }
                }
            }
        }
        item { GlassSlider("Blur", cfg.blurRadius, 0f, 28f) { v -> GlassStore.update { c -> c.copy(blurRadius = v) } } }
        item { GlassSlider("Lens height", cfg.lensHeight, 0f, 1f) { v -> GlassStore.update { c -> c.copy(lensHeight = v) } } }
        item { GlassSlider("Lens amount", cfg.lensAmount, 0f, 1f) { v -> GlassStore.update { c -> c.copy(lensAmount = v) } } }
        item { GlassSlider("Vibrancy", cfg.vibrancy, 0f, 2f) { v -> GlassStore.update { c -> c.copy(vibrancy = v) } } }
        item { GlassSlider("Surface opacity", cfg.surfaceOpacity, 0.1f, 0.9f) { v -> GlassStore.update { c -> c.copy(surfaceOpacity = v) } } }
        item {
            GlassSurface {
                Column(Modifier.padding(16.dp)) {
                    GlassToggle("Glass enabled", cfg.globalEnabled) { checked -> GlassStore.update { c -> c.copy(globalEnabled = checked) } }
                    GlassToggle("Lite mode (slower phones)", cfg.liteMode) { checked -> GlassStore.update { c -> c.copy(liteMode = checked) } }
                    GlassToggle("Frost", cfg.frost) { checked -> GlassStore.update { c -> c.copy(frost = checked) } }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Style: ${cfg.style.name}", Modifier.weight(1f))
                        Button(onClick = {
                            val next = when (cfg.style) { GlassStyle.LIQUID -> GlassStyle.BLUR; GlassStyle.BLUR -> GlassStyle.TRANSPARENT; GlassStyle.TRANSPARENT -> GlassStyle.LIQUID }
                            GlassStore.update { it.copy(style = next) }
                        }) { Text("Cycle") }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { GlassStore.reset() }) { Text("Reset to defaults") }
                }
            }
        }
    }
}

@Composable
private fun GlassSlider(label: String, value: Float, min: Float, max: Float, onChange: (Float) -> Unit) {
    GlassSurface {
        Column(Modifier.padding(16.dp)) {
            Text("$label: ${"%.2f".format(value)}")
            Slider(value = value, onValueChange = onChange, valueRange = min..max, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun GlassToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
