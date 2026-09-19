# Liquid Glass Dropdown: implementation summary

A "liquid glass" dropdown menu for the demo app: a translucent panel that blurs, refracts and lights the photo scrolling behind it, built on the real `SearchableDropdown` from the library. Reference look: a nav-style header ("Team ⌃") with a glass panel below it, edges warped with a slight rainbow split.

## Platform support

| Platform | Result |
|---|---|
| Android 13+ (API 33) | Full effect: blur + saturation, edge refraction with chromatic split, specular rim |
| Android 12 (API 31-32) | Blur + saturation body only (no refraction, no lighting shader) |
| Android < 12 | Tint + border only |
| Desktop / iOS / Web | Stubs: tint + 1.5dp gradient border only (`GlassRim`) |

The effect uses AGSL (`android.graphics.RuntimeShader`) and `RenderEffect`, which are Android-only APIs. The shader math itself is portable. Desktop, iOS and web all run on Skia, where the same code can be run as SkSL (see "Porting" below).

## Files

| File | Role |
|---|---|
| `composeApp/src/commonMain/.../LiquidGlass.kt` | `expect` modifiers + `LiquidGlassSurface` composable, `GlassCornerRadius`, tint, `GlassRim` fallback |
| `composeApp/src/androidMain/.../LiquidGlass.android.kt` | The only real implementation: AGSL shaders, `RenderEffect`s, backdrop sampling |
| `composeApp/src/{desktop,ios,wasmJs}Main/.../LiquidGlass.*.kt` | Stubs (`liquidGlassBody`/`Bevel` = no-op, `Lighting` = border) |
| `composeApp/src/commonMain/.../LiquidGlassPage.kt` | The demo page: scrolling photo backdrop + `SearchableDropdown` using the glass container |
| `composeApp/src/commonMain/composeResources/drawable/eucalyptus.jpg` | Background photo |
| `searchableDropdown/.../data/DropdownConfig.kt`, `ui/DropdownContentPopUp.kt`, `ui/DropdownItemsList.kt` | New library options that made the demo possible |

## How the glass is built

`LiquidGlassSurface(modifier, shape, backdrop, backdropOrigin, tint, content)` stacks layers in a `Box` that has a drop shadow (16dp, low-alpha black) and is clipped to `shape`:

1. **Body**: `liquidGlassBody`. Draws the backdrop, blurred (3px) and saturated (x1.4). Android 12+.
2. **Tint**: flat `Color(0x1AFFFFFF)`.
3. **Bevel**: `liquidGlassBevel`. Draws the backdrop again through the refraction shader, only in a thin band along the inside edge. Android 13+.
4. **Lighting**: `liquidGlassLighting`. Specular rim + inner glow/shade shader. Border fallback below Android 13.
5. **Content**: the menu items.

### Sampling the backdrop
The page records its background into a `GraphicsLayer`:

```kotlin
.drawWithContent {
    scrollState.value.let { backdrop.record { this@drawWithContent.drawContent() } }
    drawLayer(backdrop)
}
```

Each glass layer (`sampleBackdrop` in the Android file) is a `graphicsLayer { clip = true; this.shape = shape; renderEffect = ... }` plus a `drawBehind` that translates and draws the shared layer at the offset `glassPositionOnScreen - backdropOrigin`. Because the effect is a `renderEffect` on the layer, it post-processes the drawn backdrop pixels.

### Shaders (AGSL, `LiquidGlass.android.kt`)
Shared helpers: rounded-rect signed distance `sdRoundedRect` and its gradient `gradSdRoundedRect` (the outward edge normal `n`).

**BevelShader**: `d = -sd` is the distance inside the edge. `t = d / bevel` in 0..1, and pixels with `d <= 0` or `d >= bevel` return transparent, so only the edge band is warped.
- `amount = refractAmount * (1-t)^1.3 * (1 + 0.45 * sin(t*13))`. The sine "ripple" gives the concentric oily rings.
- Displacement = `-n * amount + tangent * amount * 0.4 * sin(t*9 + 1.2)`. The tangent term adds the swirl.
- Chromatic dispersion: R, G, B are sampled at `base*(1+disp)`, `base`, `base*(1-disp)` with `disp = dispersion*(1-t)`.
- Output is premultiplied and faded by `weight = (1-t)^0.55` so the band blends into the clear body.

**LightingShader** (same band idea, uniform `rimWidth`):
- `facing = dot(n, normalize(-0.55, -0.85))`, i.e. light from the top-left.
- Rim: thin (1.6dp), brightest facing the light, weaker highlight on the opposite side.
- Inner glow: `fres = (1-d/bevel)^3`, scaled by facing.
- Shade: a faint dark term (`0.26`), so the edge is still visible over a near-white photo.
- Output premultiplied: `half4(half3(light), a)` with `a >= light`.

### Current tuning (all in `LiquidGlass.android.kt` unless noted)
- `GlassCornerRadius` = 22dp (`LiquidGlass.kt`)
- Body: blur 3px, saturation 1.4
- Bevel: `bevelPx = radius * 1.4`, `refractPx = radius * 0.65`, `dispersion = 0.3`
- Lighting: `bevelPx = radius * 0.8`, `rimWidth = 1.6dp`
- To make the edge effect smaller or larger: change `bevelPx` (band width) and `refractPx` (strength).

## The demo page (`LiquidGlassPage.kt`)
- `BoxWithConstraints` > background `Box` (records the backdrop) > `Column(verticalScroll(scrollState))` > `Image(eucalyptus, ContentScale.Crop, BiasAlignment(0.7f, 0f), height = viewportHeight * 2)`. Initial scroll is set to about 62% once `maxValue > 0`.
- The header/dropdown sits on top, fixed at about 10% of the viewport height, so the photo scrolls under it like a sticky nav.
- Capture `maxHeight` into a `val viewportHeight` first. Inside nested `Box` lambdas the `BoxWithConstraintsScope` receiver is not accessible.
- Text is dark ink (`0xFF16201B`, 15sp, Medium, `FontFamily.SansSerif`, soft white text shadow). White text is unreadable because the photo is mostly white.
- Header is 128dp wide; the popup is 240dp wide, centred under it, and items are left-aligned with 20dp padding and about 44dp rows.

## Library changes that were needed (`DropdownConfig`)
| Option | Purpose |
|---|---|
| `popupWidth: Dp?` | Popup can be wider than the header (default: header width) |
| `popupHorizontalAlignment: Alignment.Horizontal` | Where the popup sits relative to the header (`Start` default) |
| `popupOffset: DpOffset` | Fine offset from the aligned position |
| `selectedItemBackgroundColor: Color` | Was hard-coded `Color.Gray` |
| `dismissOnOutsideTap: Boolean` | When `false`, the popup is non-focusable and touches outside pass through, so the page behind stays scrollable while the menu is open |
| `contentContainer: (@Composable (Modifier, content) -> Unit)?` | Replaces the popup card (background, border, clip) with a custom container. The demo passes `LiquidGlassSurface` here |

Related changes in `DropdownContentPopUp.kt`: the card body was extracted as a `@Composable ColumnScope.() -> Unit`; `DropdownPopupPositionProvider` now applies alignment and offset; `PopupProperties` follows `dismissOnOutsideTap`.

The demo config also uses: transparent header background, `DropdownShadow(showShadow = false, elevation = 0.dp)`, `SearchSettings(searchEnabled = false)`, `popupPlacement = BELOW`, `autoScrollToFit = false`, `showScrollIndicator = false`, and `SingleItemContentConfig.Custom` for both the item and the header text.

## Gotchas (the non-obvious bugs)
1. **The popup is a separate window on Android.** `positionInWindow()` is relative to each window, so the glass and the backdrop disagree. Use `positionOnScreen()` for both (the backdrop origin and the glass position).
2. **The backdrop looked frozen on scroll.** Two causes, both fixed by reading the scroll state in a draw scope. (a) `backdrop.record {}` did not re-run on scroll, so it now reads `scrollState.value`. (b) The popup window is not notified when the main window's layer changes, so the `backdropOrigin` lambda (invoked inside the popup's `drawBehind`) also reads `scrollState.value`, e.g. `backdropOrigin.also { scrollState.value }`. Possible remaining issue: the popup may lag one frame behind the photo.
3. Shader compile errors in AGSL only show up at runtime (crash), not at build time.
4. `LiquidGlassSurface` gets its size from the container modifier passed by the library (`width(popupWidth)` + `heightIn(max)`); the library must keep passing those.

## Porting to Desktop / iOS / Web (not done)
- Replace the stubs with a Skia implementation: `org.jetbrains.skia.RuntimeEffect.makeForShader(sksl)`, `RuntimeShaderBuilder(effect)` with `uniform(...)` for the same uniforms, then `ImageFilter.makeRuntimeShader(builder, "content", null).asComposeRenderEffect()`.
- The AGSL strings should work as SkSL with little or no change (same `half4 main(float2 coord)`, `uniform shader content`, `content.eval`).
- Body blur/saturation: `ImageFilter.makeBlur(...)` and `ColorFilter.makeMatrix(...)` (or Compose's `BlurEffect` and `ColorFilter.colorMatrix`).
- The `positionOnScreen()` approach and the scroll-state read still apply. Verify the shared `GraphicsLayer` across popup layers on each target, since desktop popups can differ from Android's separate window.
- There is no shared Skia source set in the current Gradle setup (desktop = jvm, ios = native, wasmJs = wasm), so it would be either three copies or a new custom intermediate source set.

## Build notes
- Command-line Gradle needs JDK 21: `export JAVA_HOME="$HOME/Applications/Android Studio.app/Contents/jbr/Contents/Home"`. (CLAUDE.md lists `/Applications/...`, but Android Studio lives in `~/Applications` on this machine.)
- Install the demo: `./gradlew :composeApp:installDebug`.
- Repo rule: no code comments.
