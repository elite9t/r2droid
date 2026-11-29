package top.wsdx233.r2droid.ui.glass

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Glass settings. SharedPreferences (not DataStore) to match SettingsManager's pattern. */
object GlassStore {
    private const val PREFS = "r2glass_settings"
    private const val KEY_PROFILE = "profile"
    private const val KEY_BLUR = "blur"
    private const val KEY_LENS_H = "lens_h"
    private const val KEY_LENS_A = "lens_a"
    private const val KEY_VIBRANCY = "vibrancy"
    private const val KEY_OPACITY = "opacity"
    private const val KEY_STYLE = "style"
    private const val KEY_LITE = "lite"
    private const val KEY_ENABLED = "enabled"

    private var prefs: SharedPreferences? = null
    private val _config = MutableStateFlow(GlassEffectConfig())
    val config: StateFlow<GlassEffectConfig> = _config.asStateFlow()

    fun initialize(context: Context) {
        if (prefs != null) return
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _config.value = read()
    }

    private fun read(): GlassEffectConfig {
        val p = prefs ?: return GlassEffectConfig()
        val style = runCatching { GlassStyle.valueOf(p.getString(KEY_STYLE, "LIQUID") ?: "LIQUID") }.getOrDefault(GlassStyle.LIQUID)
        return GlassEffectConfig(
            globalEnabled = p.getBoolean(KEY_ENABLED, true),
            blurRadius = p.getFloat(KEY_BLUR, 14f),
            lensHeight = p.getFloat(KEY_LENS_H, 0.4f),
            lensAmount = p.getFloat(KEY_LENS_A, 0.6f),
            vibrancy = p.getFloat(KEY_VIBRANCY, 1.2f),
            surfaceOpacity = p.getFloat(KEY_OPACITY, 0.5f),
            style = style,
            liteMode = p.getBoolean(KEY_LITE, false),
        )
    }

    fun update(transform: (GlassEffectConfig) -> GlassEffectConfig) {
        val next = transform(_config.value)
        _config.value = next
        prefs?.edit()
            ?.putBoolean(KEY_ENABLED, next.globalEnabled)
            ?.putFloat(KEY_BLUR, next.blurRadius)
            ?.putFloat(KEY_LENS_H, next.lensHeight)
            ?.putFloat(KEY_LENS_A, next.lensAmount)
            ?.putFloat(KEY_VIBRANCY, next.vibrancy)
            ?.putFloat(KEY_OPACITY, next.surfaceOpacity)
            ?.putString(KEY_STYLE, next.style.name)
            ?.putBoolean(KEY_LITE, next.liteMode)
            ?.apply()
    }

    fun setProfile(profile: GlassProfile) {
        prefs?.edit()?.putString(KEY_PROFILE, profile.name)?.apply()
        update { profile.config }
    }

    fun reset() = update { GlassEffectConfig() }
}
