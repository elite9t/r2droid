# R2Droid fork + Square-style Glass reskin

Fork of [wsdx233/r2droid](https://github.com/wsdx233/r2droid) (MIT), base commit
`84a189f` — "chore(deps): update Compose BOM to 2026.11.01 and upgrade AGP/compileSdk".
Upstream is the proven engine for this project: Kotlin + Jetpack Compose, ARM64,
API 24+, bundled radare2 6.2.6, r2ghidra/r2dec, PRoot, r2frida, project lifecycle
with save/restore, write-cache + Patches screen, Hex/Disasm/Decompiler/Graph/Search,
embedded terminal. That already covers the project model asked for (create a project,
add .so/binaries, work on copies, save drafts, export a patched final) — this fork
changes the look, not the engine.

## What changed in this fork

| File | Change |
|---|---|
| `ui/glass/GlassEffect.kt` (new) | Glass config: blur, lens height/amount (0..1 -> 0..48dp), vibrancy, surface opacity, tint hue/strength, highlight, style LIQUID/BLUR/TRANSPARENT, profiles Balanced/Vivid/Performance/Clear. Parameters match Square's; code is clean-room. |
| `ui/glass/GlassSurface.kt` (new) | The single glass recipe: frosted film + vertical gradient + 1px specular top highlight + 1px border + squircle corners + soft shadow. `GlassCard` (drop-in for Material3 Card), `GlassButton`, `GlassChip`, `GlassBackground` aurora (cyan/violet/pink blobs on dark navy, pale on light). |
| `ui/glass/GlassStore.kt` (new) | SharedPreferences + StateFlow glass settings, same pattern as `SettingsManager`. |
| `feature/glass/GlassSettingsScreen.kt` (new) | Settings -> Glass: profile chips, sliders for blur/lens/vibrancy/opacity, style cycle, lite mode, reset. |
| `core/ui/theme/Theme.kt` | Glass palettes (dark navy `#0A0E14`, icy cyan primary; light `#F6F8FC`), dynamic colour OFF by default (one glass recipe everywhere — Square's rule), content wrapped in `GlassBackground` + `LocalGlassEffectConfig`. |
| `activity/MainActivity.kt` | `GlassStore.initialize()`, new `AppScreen.Glass` route, Settings -> Glass wiring. |
| `feature/home/HomeScreen.kt` | Project cards + action buttons: `Card` -> `GlassCard`. |
| `feature/project/ProjectScaffold.kt` | Bottom `NavigationBar` container made transparent so the aurora shows through. |
| `feature/settings/SettingsScreen.kt` | New "Glass" row (General section) + `onNavigateToGlass` param. |

## Licensing — read this before copying Square

- This fork stays MIT (upstream r2droid). New glass files are MIT.
- Square (Lelonio/Square) is **GPL-3.0**. Its glass is not copied here: no file from
  `Square/app/.../ui/glass/` was pasted in. Only its *parameters and principles* were
  re-implemented (same numbers, new code). Copying Square's backdrop/AGSL code verbatim
  would relicense the whole app GPL-3.0 — do that only deliberately, with attribution.
- Square itself credits **AndroidLiquidGlass (Apache-2.0)** for the glass material.
  That is the cleanest Phase-2 route to true refraction (see below).

## What the glass is, honestly

Square's real glass captures the backdrop layer and runs it through a
RenderEffect chain (blur + lens refraction + saturation + frost) with AGSL
RuntimeShaders. This fork's v1 does **not** do backdrop capture: it draws a
frosted film + highlight + border over the aurora background, which reads as
glass and is cheap on low-end phones. Refraction sliders are stored and drive
the highlight/lens parameters, but the lens bend itself is approximated.
On API <31 glass falls back to the translucent film (no blur); on low-RAM
devices `isGlassAllowed()` gates it the same way Square does.

Phase 2 (not done): true refraction — either a clean-room backdrop-capture
port of Square's `ui/glass/backdrop` + `morph/` chain, or the Apache-2.0
AndroidLiquidGlass library. Also remaining: floating glass tab bar
(Square's `FloatingTabBar`, replacing `NavigationBar`), glass sheets/dialogs,
and per-screen passes over Hex / Disasm / Decompiler / Graph (they still use
stock Material surfaces — deliberately left alone so the engine screens keep
their contrast for code).

## Build

Needs Linux x86_64 (or WSL), Android Studio Ladybug+, JDK 21 daemon / JDK 17
toolchain, Android SDK + NDK `28.2.13676358`, Python 3.11+ with venv, meson 1.7.2,
ninja, curl, git. This VM has no JDK/Android SDK, so **this fork was not
compiled here** — syntax was checked by review only.

```bash
# Debug: uses the checked-in native binaries (r2 6.2.6), no native compile.
./gradlew :app:assembleFullDebug
# Release: refreshes the ARM64 native runtime (radare2 + termux/proot + r2ghidra/r2dec)
# via tools/build_native_runtime.py, then builds both APK variants.
python3 -m venv "$HOME/.venvs/r2droid-native" && . "$HOME/.venvs/r2droid-native/bin/activate"
python -m pip install meson==1.7.2
./gradlew :app:assembleFullRelease :app:assembleProotOnlyRelease
```

Install the Full APK on an ARM64 phone (Android 7.0+, API 24). First launch
extracts r2 to private storage. Then: Home -> open a .so -> Hex/Disasm/Decompile,
Settings -> Glass to tune blur/lens/tint live.

## Verify the reskin

1. Home: project cards and action buttons are glass pills/cards over the aurora.
2. Settings -> Glass: change Blur to 28 — panels frost over; switch Profile to
   Performance — glass drops to blur-only; to Clear — translucent film only.
3. Project screen: bottom bar is transparent over the aurora (floating glass
   tab bar is Phase 2, the bar itself is not yet a floating pill).
4. `r2 -v` still reports the bundled version; analysis, patches and project
   save/restore are untouched upstream behaviour.
