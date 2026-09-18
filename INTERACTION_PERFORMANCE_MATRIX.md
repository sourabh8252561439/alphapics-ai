# AlphaPics P0 interaction/performance matrix

Updated 2026-09-07 — final automated P0 gate GREEN, **not physical performance acceptance**.
Authoritative orders: `D:/Untitled document (2).txt` and `C:/Users/USER/Downloads/next update Alphapics.txt`. Existing completed tool functionality is
catalogued separately in LOCAL_TOOL_MATRIX.md. No pre-P0 APK is valid for this checkpoint.

## Premium Phase C — GREEN, 2026-09-14

Phase D GREEN 2026-09-15: 413 tests / 92 verified screenshots, lint 0 errors, builds passed.
Home uses lazy stable-key items and asynchronous size-aware original demo-photo loading. Buttons
reuse existing routes; no render/gesture/export processing changes. Landscape media is bounded;
large type preserves 48dp Settings and full-width primary actions. No phone performance claim.

408/408 tests, 89/89 screenshots, lint 0 errors / 99 warnings, app/Android-test compilation and
debug assembly passed. Background format/blur controls use existing history and latest-frame queues;
source-coordinate editing omits canvas padding without altering export. Native blur/composition host
benchmark: 768×512, 30 samples, p50 30.089 / p95 31.833ms in focused run; NOT phone touch latency.
Long utility/Collage/Product inspectors scroll; utility landscape has a side inspector. Protected
compression/ad/token/history systems unchanged. Physical verification REQUIRED.

## Premium Phase B — GREEN, 2026-09-14

395/395 full tests, 85/85 unchanged screenshots, lint 0 errors / 97 warnings, app compilation,
debug assembly and Android-test compilation passed. Existing Phase A/P0 gestures and latest-frame
policies preserved. Filter tap/intensity and portrait/makeup history plus seven-category full-size
export parity verified. Thumbnail demand now follows the visible library and regenerates evicted
favorites without an unbounded bitmap cache. Host Ads startup is isolated from sandbox teardown;
production Ads/Token code is unchanged. These results do not establish physical touch latency.
Evidence: `docs/testing/premium-phase-b-recovery.md`; device verification remains REQUIRED.

## Premium Phase A — GREEN, 2026-09-08

377/377 full checks, 81/81 screenshots, lint 0 errors / 91 warnings, both Kotlin compilations
and debug assembly passed. 236/236 focused checks. HSL/Grade use a single full-width selected
parameter; selecting channels/regions/parameters does not edit history. Histogram UI and its
background work are gone. HSL lookup bounded to 16 hue tables; neutral tone work bypassed.
Batch/Product/Collage/Resize complete live frames during drags, then enter a strict final epoch.
Zoom-overlay regression was corrected test-clock delivery, with stronger viewport/expiry checks.
Host 768×512 isolated p50/p95: HSL 31.278/41.450ms, Grade 27.027/33.221ms; HSL cube
0.317/0.363ms. Physical acceptance remains REQUIRED. No Home redesign in Phase A.
Evidence: `docs/testing/premium-phase-a-verification.md`.

## Editor UX Phase 1 continuation — 2026-09-07

Handoff verified 2026-09-08: 365/365 full tests, 80/80 screenshots, lint 0 errors;
186/186 focused tests without diagnostic init; forced fresh APK build and signature verified.
Exact artifact identity is at the top of PROJECT_STATE.md. No Phase 2/Home work started.

The earlier P0 checkpoint below is historical. Current editor verification is documented in
`docs/testing/editor-ux-phase1-verification.md`; device acceptance is still outstanding.
Sharp spatial previews remain cached during GPU tone drags. CPU live work now uses 512px complex /
768px light images, not the historical 160/256px policy. A continuous single consumer conflates
pending samples without cancelling every in-flight frame; history/source epochs reject obsolete
work. Ordinary viewport supports 40–3500%, focal pan and fit reset. Crop additionally enforces
coverage and safe fractional bounds. Its local Back handler does not pop the Home route.
Thin sliders and independently scrolling/collapsible controls apply only to the editor.
PDF and installed-app sharing are real local paths; destination-app behavior needs phone testing.
No Home redesign was performed in this phase. Physically verified instant controls remain **0**.

## Coverage and evidence rules

Repository-wide search covered native Slider/RangeSlider, all shared slider-row call sites,
pointerInput, drag/transform detectors, crop, curves, brush/mask input, and studio controls.
The inventory below expands HSL's eight channels, grading's three regions, split-tone regions,
and paired/triple slider helpers. It has **179 parameter bindings** (not that many sliders
visible simultaneously). Export-quality controls are explicitly configuration-only; brush
size/feather configure the next stroke. No RangeSlider/draggable/transformable implementation
was found. Gesture owners and buttons are separately listed below.

Status terminology: IMPLEMENTED = code path present and automated gate green; PARTIAL =
a specified interaction is still incomplete. Neither means instant response proven on hardware.
**Physically verified instant controls: 0. Physical delayed/broken counts: not measured.**
Host-native timings are in docs/testing/physical-editor-performance.md, not a substitute for
pointer-to-photon device measurements.

## Paths (apply to every row)

- GPU: cached adaptive source, production 17³ color LUT evaluated on Default, one AGSL platform
  shader on API 33+. API 24–32 uses cached bounded CPU rendering; no source URI per slider sample.
- CPU: one conflated continuous live consumer, 512 px complex / 768 px light interactive
  raster, strict revision-checked larger refinement at rest. Bitmap results allocated off main. Published images
  are immutable by ownership (not recycled while a render thread can read them).
- VECTOR: immediate native Canvas overlay with state-only pointer callbacks; full-resolution
  overlay engine for export. No full-size bitmap per object/brush event.
- STUDIO: cached first/source photos; single latest-state render worker; 256 px during interaction,
  720 px Batch/Product or 900 px Collage/Resize at rest. Decode/ML/logo/background caches off main.
- VIDEO: working state submitted during drag to prepared ExoPlayer/Media3 effects; effect
  construction off main, initialized before prepare, with paused REDRAW. No decoder prepare per trim
  sample. Music gain uses an owned looping audio player, with transport clock correction. Device
  codec/redraw/A-V sync acceptance remains pending; no audio-only effect-graph rebuild.
- CONFIG: immediate state only; actual encode occurs on export. No claim of live JPEG simulation.

For every slider row, main-thread work is control/state/history-boundary update and preview
submission only. No main-thread source decode, full bitmap copy, convolution, ML, EXIF or file I/O
was found in these callbacks. GPU LUT publication creates a small immutable 289×17 texture.
One continuous drag groups history at release; config-only export controls have no document Undo.

## Complete slider bindings

| Tool / control | Type | Preview | Processing thread | Main work | Bitmap allocation | Expected live image | Current/fixed status | Device verification | Source |
|---|---|---|---|---|---|---|---|---|---|
| TargetSize — Target size | Slider | CONFIG | Main state; IO export | State only | None on drag | No; config / next stroke | IMPLEMENTED; automated gate GREEN | REQUIRED | CompressionSettingsControls.kt |
| Quality — Quality | Slider | CONFIG | Main state; IO export | State only | None on drag | No; config / next stroke | IMPLEMENTED; automated gate GREEN | REQUIRED | CompressionSettingsControls.kt |
| VideoInspector — Start | Slider | VIDEO | Main player; Default effect setup | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsLocalVideoScreen.kt |
| VideoInspector — End | Slider | VIDEO | Main player; Default effect setup | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsLocalVideoScreen.kt |
| VideoInspector — Split at | Slider | VIDEO | Main player; Default effect setup | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsLocalVideoScreen.kt |
| VideoInspector — Edge crop | Slider | VIDEO | Main player; Default effect setup | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsLocalVideoScreen.kt |
| VideoInspector — Playback speed | Slider | VIDEO | Main player; Default effect setup | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsLocalVideoScreen.kt |
| VideoInspector — Music volume | Slider | VIDEO | Main player; Default effect setup | State only | Bounded worker output | Yes; audible gain during Play | IMPLEMENTED; device mix acceptance pending | REQUIRED | AlphaPicsLocalVideoScreen.kt |
| VideoInspector — Exposure | Slider | VIDEO | Main player; Default effect setup | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsLocalVideoScreen.kt |
| VideoInspector — Contrast | Slider | VIDEO | Main player; Default effect setup | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsLocalVideoScreen.kt |
| VideoInspector — Saturation | Slider | VIDEO | Main player; Default effect setup | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsLocalVideoScreen.kt |
| Resize — Scale every photo | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsBatchStudioScreen.kt |
| Convert — Quality | Slider | CONFIG | Main state; IO export | State only | None on drag | No; config / next stroke | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsBatchStudioScreen.kt |
| Watermark — Size | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsBatchStudioScreen.kt |
| Watermark — Opacity | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsBatchStudioScreen.kt |
| Logo — Size | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsBatchStudioScreen.kt |
| Logo — Opacity | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsBatchStudioScreen.kt |
| Canvas — Outer padding | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsBatchStudioScreen.kt |
| Background — Person edge | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsBatchStudioScreen.kt |
| Background — Softness | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsBatchStudioScreen.kt |
| ProductText — Size | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsBatchStudioScreen.kt |
| ProductText — Opacity | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsBatchStudioScreen.kt |
| Padding — Padding | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsBatchStudioScreen.kt |
| Preset — Preset intensity | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsBatchStudioScreen.kt |
| SelectiveMask — Size | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveMask — Feather | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveMask — Center X | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveMask — Center Y | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveMask — Width | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveMask — Height | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveMask — Feather | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveMask — Rotation | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveMask — Start X | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveMask — Start Y | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveMask — End X | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveMask — End Y | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveAdjustment — Exposure | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveAdjustment — Contrast | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveAdjustment — Saturation | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveAdjustment — Temperature | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveAdjustment — Blur | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SelectiveAdjustment — Sharpen | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Adjust — Exposure | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Adjust — Contrast | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Adjust — Brightness | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Adjust — Highlights | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Adjust — Shadows | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Adjust — Whites | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Adjust — Blacks | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Adjust — Gamma | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Adjust — Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Adjust — Temperature | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Adjust — Vibrance | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Adjust — Tint | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| ColorMix — Red | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| ColorMix — Green | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| ColorMix — Blue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SplitTone — Shadows Hue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SplitTone — Highlights Hue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SplitTone — Shadows Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SplitTone — Highlights Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| SplitTone — Balance | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| ColorGrading — Shadows Hue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| ColorGrading — Midtones Hue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| ColorGrading — Highlights Hue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| ColorGrading — Shadows Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| ColorGrading — Midtones Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| ColorGrading — Highlights Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| ColorGrading — Shadows Luminance | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| ColorGrading — Midtones Luminance | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| ColorGrading — Highlights Luminance | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Red Hue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Orange Hue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Yellow Hue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Green Hue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Cyan Hue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Blue Hue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Purple Hue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Magenta Hue | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Red Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Orange Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Yellow Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Green Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Cyan Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Blue Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Purple Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Magenta Saturation | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Red Luminance | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Orange Luminance | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Yellow Luminance | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Green Luminance | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Cyan Luminance | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Blue Luminance | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Purple Luminance | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| HslAdjust — Magenta Luminance | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| DetailAdjust — Sharpen | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| DetailAdjust — Structure | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| DetailAdjust — Clarity | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| DetailAdjust — Texture | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| DetailAdjust — Denoise | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| DetailAdjust — Dehaze | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| DetailAdjust — Vignette | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| DetailAdjust — Grain | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| DetailAdjust — Fade | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| DetailAdjust — Gaussian | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| DetailAdjust — Focus | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| DetailAdjust — Radial | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| FilterPresets — Preset / custom intensity | Slider | GPU | Default/IO; GPU where noted | State only | Small LUT; cached source | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Transform — Left trim | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Transform — Top trim | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Transform — Right trim | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Transform — Bottom trim | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Transform — Width | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Transform — Height | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Transform — Straighten | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Transform — Perspective H | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Transform — Perspective V | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Transform — Distortion | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Transform — Horizontal | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Transform — Vertical | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Portrait — Center X | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Portrait — Center Y | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Portrait — Width | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Portrait — Height | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Portrait — Smooth | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Portrait — Face light | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Portrait — Tone | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Portrait — Eyes | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Portrait — Teeth | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Portrait — Portrait blur | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Background — Cutout | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Background — Edge softness | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Retouch — Size | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | No; config / next stroke | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Retouch — Feather | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | No; config / next stroke | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Retouch — Strength | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | No; config / next stroke | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Retouch — Source X | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | No; config / next stroke | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| Retouch — Source Y | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | No; config / next stroke | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayText — Size | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayText — Opacity | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayText — Rotation | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayText — Position X | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayText — Position Y | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayText — Scale | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayText — Letter space | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayText — Line space | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayText — Shadow | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayDraw — Brush size | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | No; config / next stroke | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayDraw — Opacity | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | No; config / next stroke | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayShape — Width | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayShape — Height | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayShape — Stroke | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayShape — Position X | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayShape — Position Y | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayShape — Rotation | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlaySticker — Scale | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlaySticker — Rotation | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlaySticker — Opacity | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlaySticker — Position X | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlaySticker — Position Y | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayFrame — Thickness | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayFrame — Corner radius | Slider | CPU | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayWatermark — Scale | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayWatermark — Rotation | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayWatermark — Opacity | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| OverlayWatermark — Edge padding | Slider | VECTOR | Main Canvas; Default export | State only; vector draw | No raster on drag | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| EditorExportBottomSheet — Quality | Slider | CONFIG | Main state; IO export | State only | None on drag | No; config / next stroke | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsEditorScreen.kt |
| CollageCanvas — Spacing | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsCollageScreen.kt |
| CollageCanvas — Corners | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsCollageScreen.kt |
| CollageCanvas — Border | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsCollageScreen.kt |
| CollageDecorate — Size | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsCollageScreen.kt |
| CollageDecorate — Position X | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsCollageScreen.kt |
| CollageDecorate — Position Y | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsCollageScreen.kt |
| CollageDecorate — Size | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsCollageScreen.kt |
| CollageDecorate — Rotate | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsCollageScreen.kt |
| CollageDecorate — Position X | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsCollageScreen.kt |
| CollageDecorate — Position Y | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsCollageScreen.kt |
| CollageExport — Quality | Slider | CONFIG | Main state; IO export | State only | None on drag | No; config / next stroke | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsCollageScreen.kt |
| Resize — Scale | Slider | STUDIO | Default/IO; GPU where noted | State only | Bounded worker output | Yes | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsPhotoUtilityScreen.kt |
| Convert — Quality | Slider | CONFIG | Main state; IO export | State only | None on drag | No; config / next stroke | IMPLEMENTED; automated gate GREEN | REQUIRED | AlphaPicsPhotoUtilityScreen.kt |

## Gestures and buttons — no silent omissions

| Owner | Inputs / controls | Preview / thread | Current status | Physical verification |
|---|---|---|---|---|
| EditorDirectCanvas | Pinch / zoom-out / focal zoom / zoomed pan / double tap | Main graphics transform, export-independent viewport | Implemented; pure + Compose checks | REQUIRED |
| EditorDirectCanvas Crop | 4 edges + 4 corners; inside drag; pinch photo under fixed frame | Main normalized crop + temporary viewport; export crop only | Implemented; fixed-frame/bounds tests green | REQUIRED |
| EditorDirectCanvas Text | Hit/select, drag, pinch size, rotate; bounds | Main vector Canvas | Implemented; selected duplicate/delete and rotated bounds checked | REQUIRED |
| EditorDirectCanvas Shapes / Stickers | Hit/select, drag, pinch size, rotate | Main vector Canvas | Implemented; same history boundary | REQUIRED |
| Editor Watermark | Direct drag/pinch/rotation; anchor/scale/opacity/padding | Main vector Canvas | Implemented; arbitrary text-watermark position and grouped Undo tested | REQUIRED |
| Editor Draw | Down/move/up; long strokes; eraser; pointer cancel | Immediate vector path; smoothed committed drawing | Implemented; cancellation and 600-event stroke tests green | REQUIRED |
| Editor Retouch / Selective brush | Down/move/up; zoom-aware point mapping; pinch priority | Immediate vector coverage; Default raster on release | Implemented; no generative repair claimed | REQUIRED |
| Editor Curves | RGB/R/G/B add/drag/delete/reset; channel switching | Main graph; production cached LUT / GPU | Implemented; direct graph, LUT pixel tests and screenshot green; phone live check pending | REQUIRED |
| CollageCanvas | Multi-photo hit, pan/zoom; freestyle frame move/scale | Main state; bounded Default compositor | Implemented; history/preview/export tests green; device continuous measurement pending | REQUIRED |
| Enhancement compare | Split-divider drag | Main clip Canvas; existing result bitmap | Existing protected behavior, unchanged | REQUIRED |
| Legacy BeforeAfterSlider | Split-divider drag | Main clip Canvas; existing result bitmap | Existing protected behavior, unchanged | REQUIRED |
| Editor toolbar | Tool / Undo / Redo / compare / reset / filter / preset | Immediate selection/state/ripple; render independent | Latest focused history/input suite green | REQUIRED |
| Export / save / share | Loading/progress; cancel; success/share | IO full-original encode; Main acknowledgement | Cancel UI + cooperative cleanup present; export tests green | REQUIRED |
| Background / portrait Analyze | Find face / person mask / replacement picker | Immediate loading; bundled inference off main | Existing honest no-person/failure states preserved | REQUIRED |
| Batch / Product actions | Pick / logo / background / start / cancel / share | State acknowledgement; IO workers | Cache integration present; affected suite green | REQUIRED |
| Local Video | Tool / play / pause / reset / Undo / Redo / export / cancel | Main player acknowledgement; IO/Media3 export | Crop/speed/text history, music gain, paused redraw and cancellation implemented; codec checks pending | REQUIRED |
| Home | Camera / Edit Photo / Edit Video / tool entry | Native navigation | Both reviewed captures and real Photo/Video routes green; wide banner absent | REQUIRED |

## Final automated checkpoint / physical acceptance outstanding

347/347 tests, 76/76 Roborazzi, lint 0 errors / 91 warnings, APK assembly and Android-test
compilation passed on 2026-09-07. Focused editor/video suite: 186/186. Only the two reviewed Home
baselines were accepted in this continuation; no unrelated references changed.
The full-gate host CPU160 preview measured p50 7 ms / p95 11 ms across 30 frames. This does NOT
prove pointer-to-photon latency, sustained-load starvation freedom, GPU accuracy or audio sync.
No device was connected. Physically verified instant controls remain 0; delayed/broken physical
counts remain unmeasured. Next: fresh APK and the phone acceptance checklist, not more roadmap work.
