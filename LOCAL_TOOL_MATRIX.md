# AlphaPics AI — Local Tool Matrix

> Audited against the production source through 2026-09-07 (P0 interaction updates below).
> Physical-device interaction/codec acceptance remains pending. A control is `WORKING` only
> when it has a real local result, preview where applicable, full-resolution export,
> offline operation, error handling, and test evidence. UI-only controls are not
> counted as working. Update this matrix after every verified implementation phase.

## Premium Phase C — verified 2026-09-14

Phase D follow-up GREEN 2026-09-15: real Filters/Crop/Collage/Product and existing
Resize/Convert/Info routes now directly discoverable from Home. No processor status changed.
413/413 tests, 92/92 screenshots, lint 0 errors, both compilations and assembly passed.
Final discovery/launch stage GREEN 2026-09-21: 426/426 tests, 97/97 screenshots,
lint 0 errors / 100 warnings, both compilations and fresh APK assembly passed.
Real local look selection, thumbnails, picker/cancellation and editor Undo are verified.
No processor status changed. No Home marketing/ad or Video entry. Phone verification required.

Background Format / Color / Photo: WORKING — ten non-cropping expanded formats, 50 named colors,
filtered imported-photo fill and bounded real background-only blur, shared preview/original-size
export, history and cancellation. Person removal remains people-only ML Kit (not general object AI).
Collage/Resize/Convert/Info/Product retain working processors with black compact studio controls.
Local Video user-facing entries intentionally REMOVED; backend/history compatibility retained.
408/408 tests, 89/89 screenshots, lint 0 errors / 99 warnings, both compilations and APK assembly
passed. Device validation still REQUIRED. Phase D is next; no protected-system changes.

## Premium Phase B — verified 2026-09-14

Filters: WORKING — 340 original recipes / 34 families plus 18 compatible classics, real 96px
thumbnails, viewport-demand regeneration across more than 48 favorites, bounded cache, intensity,
saved global looks and history. Portrait/Skin, manual 2D Face/Reshape, regional Beauty and Makeup
have real shared preview/original-resolution export processing. Manual alignment and precise
anatomical/3D gaps remain PARTIAL/UNSUPPORTED as individually accounted for in
`docs/design/premium-capability-ledger.md`; no fake working buttons.
Gate: 395/395 tests, 85/85 unchanged captures, lint 0 errors / 97 warnings, app compilation,
debug assembly and Android-test compilation passed. Real SDK/ad delivery and phone feel remain
device-only. Phase C is next; all protected compression/persistence/ads/token systems preserved.

## Premium Phase A — verified 2026-09-08

HSL remains WORKING with optimized eight-channel lookup, ±45° hue / ±45% luminance,
full desaturation and positive saturation headroom. Grade remains WORKING with stronger
tonal chroma and one full-width active slider. Histogram is intentionally REMOVED from UI
and background analysis (standalone processor retained). No other tool capability status changed.
Shared studio live-preview starvation fixed without changing processing/export/Undo contracts.
Gate: 377/377 tests, 81/81 captures, lint 0 errors, app/test compilation and assembly passed.

## Editor UX Phase 1 additions

PDF and quick share are editor-only additions. Other local-tool classifications below are unchanged.

| Addition | Status | Real implementation and evidence | Limitation |
|---|---|---|---|
| Editor PDF export | WORKING | Original-resolution editor render, row-streamed lossless RGB PDF, Downloads MediaStore save, cleanup/cancellation tests and independent strict PDF parsing | One image page; alpha flattened onto white; actual phone/provider acceptance pending |
| Editor installed-app quick share + More | WORKING | Compatible installed/exported targets, exact MIME/content URI/read grant; native chooser fallback; intent and resolution tests | Third-party app handling and Stories availability depend on installed apps; phone acceptance pending |

| Tool | Status | Implementation File | Preview | Export | Undo/Redo | Offline | Tests | Known Limitation |
|---|---|---|---|---|---|---|---|---|
| Exposure | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Pixel + bitmap tests | Multiplicative ±2-stop range |
| Brightness | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Pixel + bitmap tests | Global brightness |
| Contrast | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Pixel + bitmap tests | Global midpoint contrast |
| Highlights | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Luminance-selectivity test | Smooth luminance mask |
| Shadows | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Luminance-selectivity test | Smooth luminance mask |
| Whites | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Pixel + bitmap tests | Smooth upper-range mask |
| Blacks | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Pixel + bitmap tests | Smooth lower-range mask |
| Gamma | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Endpoint + midtone test | Global nonlinear gamma |
| Saturation | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Desaturation test | Global saturation |
| Vibrance | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Adaptive vibrance test | Protects already-saturated and neutral pixels |
| Temperature | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Temperature bias test | Manual temperature control |
| Tint | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Pixel + bitmap tests | Manual green/magenta control |
| White Balance | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Pixel + bitmap tests | Manual temperature/tint; no eyedropper |
| HSL | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | HSL pixel + mapping tests | Eight smoothly overlapping hue families |
| Color Mix | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | RGB channel-isolation tests | Three-channel gain mixer; no cross-channel 3x3 matrix |
| Split Toning | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Shadow/highlight isolation tests | Two-way shadow/highlight toning with adjustable balance |
| Color Grading | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Tonal-region isolation + mapping tests | Independent shadows, midtones, and highlights; compact slider UI rather than wheels |
| HSL Red — Hue | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + red target tests | Maximum shift ±45° |
| HSL Red — Saturation | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Red target/isolation test | Smooth neighboring-channel falloff |
| HSL Red — Luminance | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Red target/isolation test | Maximum shift ±45% |
| HSL Orange — Hue | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45° |
| HSL Orange — Saturation | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Smooth neighboring-channel falloff |
| HSL Orange — Luminance | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45% |
| HSL Yellow — Hue | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45° |
| HSL Yellow — Saturation | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Smooth neighboring-channel falloff |
| HSL Yellow — Luminance | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45% |
| HSL Green — Hue | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45° |
| HSL Green — Saturation | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Smooth neighboring-channel falloff |
| HSL Green — Luminance | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45% |
| HSL Cyan/Aqua — Hue | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45° |
| HSL Cyan/Aqua — Saturation | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Smooth neighboring-channel falloff |
| HSL Cyan/Aqua — Luminance | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45% |
| HSL Blue — Hue | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45° |
| HSL Blue — Saturation | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Smooth neighboring-channel falloff |
| HSL Blue — Luminance | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45% |
| HSL Purple — Hue | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45° |
| HSL Purple — Saturation | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Smooth neighboring-channel falloff |
| HSL Purple — Luminance | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45% |
| HSL Magenta — Hue | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45° |
| HSL Magenta — Saturation | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Smooth neighboring-channel falloff |
| HSL Magenta — Luminance | WORKING | `editor/EditorPixelEngine.kt` | Yes | Yes | Yes | Yes | Generic HSL + enum mapping tests | Maximum shift ±45% |
| Master RGB Curve | WORKING | `editor/CurveEngine.kt` | Yes | Yes | Yes | Yes | LUT + pixel tests | 16-point maximum |
| Red Curve | WORKING | `editor/CurveEngine.kt` | Yes | Yes | Yes | Yes | Channel-isolation test | 16-point maximum |
| Green Curve | WORKING | `editor/CurveEngine.kt` | Yes | Yes | Yes | Yes | Shared channel/LUT tests | 16-point maximum |
| Blue Curve | WORKING | `editor/CurveEngine.kt` | Yes | Yes | Yes | Yes | Shared channel/LUT tests | 16-point maximum |
| Curve add control point | WORKING | `editor/CurveEngine.kt` | Yes | Yes | Yes | Yes | Curve editing test | Tap; points remain ordered |
| Curve drag point | WORKING | `editor/CurveEngine.kt` | Yes | Yes | Yes | Yes | Curve editing test | Endpoints retain fixed X positions |
| Curve delete point | WORKING | `editor/CurveEngine.kt` | Yes | Yes | Yes | Yes | Curve editing test | Double-tap; endpoints cannot be deleted |
| Curve reset | WORKING | `editor/CurveEngine.kt` | Yes | Yes | Yes | Yes | Curve + session tests | Per-channel and category reset |
| Curve smooth interpolation | WORKING | `editor/CurveEngine.kt` | Yes | Yes | Yes | Yes | Monotonic S-curve test | Monotone cubic Hermite LUT |
| Curve real-time preview | WORKING | `editor/EditorBitmapRenderer.kt` | Yes | Yes | Yes | Yes | Bitmap + screenshot tests | Preview capped at 1440 px; export is full resolution |
| Curve Undo/Redo | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Session tests | Checkpoint created on Apply |
| Curve full-resolution export | WORKING | `editor/EditorExportManager.kt` | Yes | Yes | Yes | Yes | Renderer + export-path tests | Explicit failure if device cannot allocate full resolution |
| Sharpen | WORKING | `editor/EditorSpatialEngine.kt` | Yes | Yes | Yes | Yes | Edge-contrast + bitmap tests | Local high-pass sharpen; 0..100 |
| Structure | WORKING | `editor/EditorSpatialEngine.kt` | Yes | Yes | Yes | Yes | Local-result + block-parity tests | Broad-radius local contrast |
| Clarity | WORKING | `editor/EditorSpatialEngine.kt` | Yes | Yes | Yes | Yes | Local-result + block-parity tests | Luminance-local contrast |
| Texture | WORKING | `editor/EditorSpatialEngine.kt` | Yes | Yes | Yes | Yes | Local-result + block-parity tests | Fine-radius high pass |
| Noise Reduction | WORKING | `editor/EditorSpatialEngine.kt` | Yes | Yes | Yes | Yes | Impulse suppression + block-parity tests | Edge-protected local denoise; UI label is Denoise |
| Dehaze | WORKING | `editor/EditorSpatialEngine.kt` | Yes | Yes | Yes | Yes | Tone/color separation test | Deterministic tonal dehaze; no depth estimation |
| Vignette | WORKING | `editor/EditorSpatialEngine.kt` | Yes | Yes | Yes | Yes | Center/corner isolation test | Supports dark and light edge finish |
| Grain | WORKING | `editor/EditorSpatialEngine.kt` | Yes | Yes | Yes | Yes | Determinism test | Stable monochrome procedural grain |
| Fade | WORKING | `editor/EditorSpatialEngine.kt` | Yes | Yes | Yes | Yes | Black/white endpoint test | Independent finish control plus Fade preset |
| Gaussian Blur | WORKING | `editor/EditorSpatialEngine.kt` | Yes | Yes | Yes | Yes | Impulse + alpha tests | Radius capped at 6 px for bounded local rendering |
| Focus Blur | WORKING | `editor/EditorSpatialEngine.kt` | Yes | Yes | Yes | Yes | Center-protection test | Fixed centered elliptical focus region |
| Radial Blur | WORKING | `editor/EditorSpatialEngine.kt` | Yes | Yes | Yes | Yes | Center/outer-region test | Fixed image-center origin; 8 px maximum sample distance |
| Bokeh/Portrait Blur | NOT IMPLEMENTED | — | No | No | No | — | No | Needs subject/portrait mask |
| Black & White | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog tests | Preset-based |
| Film looks | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog + screenshot tests | Film, Vintage, Fade, Cinema, and Cinematic looks |
| Cinematic presets | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog + screenshot tests | Distinct Cinema and Cinematic looks |
| Crop | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Geometry + screenshot tests | Centered aspect crop after optional free crop |
| Free Crop | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Four-edge crop test | Four independent normalized trim sliders; no direct canvas handles |
| Rotate | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Geometry tests | 90-degree increments; fine rotation is provided by Straighten |
| Flip Horizontal | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Geometry + session tests | — |
| Flip Vertical | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Geometry + session tests | — |
| Straighten | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Fill/dimension test | ±15° with automatic edge-filling scale |
| Perspective Horizontal | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Warp test | Manual signed correction; no automatic line detection |
| Perspective Vertical | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Warp test | Manual signed correction; no automatic line detection |
| Aspect Ratio | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Preset dimension tests | Centered within the active free-crop bounds |
| Custom Aspect Ratio | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Custom ratio test | Width/height range 1–20 |
| Grid overlay | WORKING | `AlphaPicsEditorScreen.kt` | Yes | N/A | Yes | Yes | Roborazzi screenshot | Crop-only overlay; intentionally excluded from export |
| Rule of thirds | WORKING | `AlphaPicsEditorScreen.kt` | Yes | N/A | Yes | Yes | Active-grid screenshot | Crop-only overlay; intentionally excluded from export |
| Social aspect presets | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Preset dimension tests | Includes 1:1, 4:5, 3:4, 2:3, 3:2, 4:3, 16:9, 9:16, and 1.91:1 |
| Barrel/Pincushion correction | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Real warp + progress tests | One signed manual distortion control; no EXIF lens profile |
| Horizontal geometry | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Real warp test | Manual axial stretch |
| Vertical geometry | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Real warp test | Manual axial stretch |
| Manual lens-style correction | WORKING | `editor/EditorGeometryEngine.kt` | Yes | Yes | Yes | Yes | Warp + cancellation tests | Manual distortion and axial controls; no automatic camera-profile lookup |
| Healing | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Locality + progress tests | Deterministic neighboring-source blend; not semantic/content-aware AI |
| Clone | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Source-offset sampling test | Manual X/Y offset sliders; no draggable source pin |
| Blemish Removal | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Spatial brush tests | Painted local smoothing; no automatic face/blemish detection |
| Red-eye Correction | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Red-selectivity test | Painted red-dominance correction; no automatic eye detection |
| Local Blur | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Local spatial test | Maximum local kernel radius is 6 px per replay sample |
| Local Sharpen | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Local spatial test | Painted 3×3 unsharp result |
| Exposure brush | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Painted-region isolation test | Positive local exposure only |
| Brightness brush | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Erase/baseline test | Positive local brightness only |
| Saturation brush | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Progress replay test | Positive local saturation only |
| Temperature brush | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Alpha-preservation test | Warm local temperature only |
| Blur brush | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Local spatial test | Same engine as Local Blur |
| Sharpen brush | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Local spatial test | Same engine as Local Sharpen |
| Brush size | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Bounds/sanitization test | Diameter range 1–30% of shorter image edge |
| Brush feather | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Bounds/sanitization test | Smooth radial edge falloff |
| Brush strength | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Bounds/sanitization test | Range 1–100% |
| Erase mask | WORKING | `editor/EditorRetouchEngine.kt` | Yes | Yes | Yes | Yes | Baseline restoration test | Restores the pre-retouch image under the erase stroke |
| Show mask | WORKING | `AlphaPicsEditorScreen.kt` | Yes | N/A | Yes | Yes | Mask Roborazzi screenshot | Cyan Retouch-only overlay; intentionally excluded from export |
| Reset mask | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Independent reset test | Resets all local Retouch strokes and settings |
| Brush Undo | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Stroke-history bounds test | Removes the latest working stroke; session redo begins after Apply |
| Add/Edit text | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Pixel/model + Roborazzi tests | Inspector edits the latest text item; 64-item bound |
| Text font size | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Pixel + screenshot tests | 2–24% of shorter edge before scale |
| Text weight / family | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Shared renderer + screenshot tests | Regular/bold; system Sans/Serif/Mono choices. No downloaded font library |
| Text alignment | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Pixel/model tests | Left, center, right |
| Text color | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Pixel + screenshot tests | Curated seven-color local palette |
| Text opacity | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | 0–100% |
| Text rotation | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | ±180° |
| Text scale | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | 25–300% |
| Text position | WORKING | `editor/EditorOverlayEngine.kt`, `EditorDirectManipulation.kt` | Yes | Yes | Yes | Yes | Model + direct-canvas gesture tests | Selected-object drag/pinch/rotation and rotated bounds; phone feel unverified |
| Text letter spacing | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | Android Paint letter spacing |
| Text line spacing | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | 75–200% |
| Text background | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Pixel test | Optional translucent dark rounded backdrop |
| Text stroke/outline | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Pixel test | Optional black outline |
| Text shadow | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Pixel + model test | Adjustable 0–100 strength |
| Freehand drawing | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Native compositing + screenshot tests | 128 strokes × 512 normalized points |
| Draw brush | WORKING | `AlphaPicsEditorScreen.kt` | Yes | Yes | Yes | Yes | Gesture + engine tests | Round-cap freehand brush |
| Draw eraser | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Isolated native compositing test | Clears drawing layer only; never erases source photo |
| Draw color | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Screenshot test | Curated seven-color palette |
| Draw opacity | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | 0–100% |
| Draw brush size | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | 0.2–12% of shorter edge |
| Draw Undo/Redo | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Bounded undo/redo model test | Working-stroke redo clears after a new stroke |
| Rectangle shape | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | All-shapes pixel test | — |
| Rounded rectangle shape | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | All-shapes pixel + screenshot test | Fixed proportional corner radius |
| Circle shape | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | All-shapes pixel test | Oval when width and height differ |
| Line shape | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | All-shapes pixel test | — |
| Arrow shape | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | All-shapes pixel test | Fixed proportional arrow head |
| Shape fill | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Pixel + screenshot test | Uses selected palette color |
| Shape stroke | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Pixel test | Round joins/caps |
| Shape stroke width | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | 0.2–8% |
| Shape opacity | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | 0–100% |
| Shape rotate | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Pixel/model tests | ±180° |
| Shape resize | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | Independent width/height sliders |
| Shape move | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | Normalized X/Y sliders; no direct drag handles |
| Sticker/overlay add | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Sticker pixel + screenshot tests | Local Star, Heart, Sparkle catalog only |
| Sticker/overlay move | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | Normalized X/Y sliders |
| Sticker/overlay scale | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | 3–80% |
| Sticker/overlay rotate | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Native screenshot test | Path-matrix rotation |
| Sticker/overlay flip | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Sticker transform test | Horizontal flip |
| Sticker/overlay opacity | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model bounds test | 0–100% |
| Sticker/overlay delete | WORKING | `AlphaPicsEditorScreen.kt` | Yes | Yes | Yes | Yes | Screenshot fixture coverage | Deletes latest sticker |
| Sticker/overlay duplicate | WORKING | `AlphaPicsEditorScreen.kt` | Yes | Yes | Yes | Yes | Model cap test | Duplicates latest with offset |
| Border | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Pixel + screenshot tests | Source-resolution border |
| Rounded border | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Native Roborazzi test | Rounded preset |
| White border | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Frame screenshot test | — |
| Black border | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Frame engine test | — |
| Custom border color | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Screenshot test | Curated seven-color palette |
| Custom border thickness | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Model/engine test | 0.2–12% of shorter edge |
| Rounded corners | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Alpha-corner pixel test | PNG preserves transparent corners; lossy formats flatten per encoder |
| Frame presets | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Frame screenshot test | None, White, Black, Rounded, Film |
| Text watermark | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Anchor pixel + screenshot tests | Text-only watermark |
| Image/logo watermark | NOT IMPLEMENTED | — | No | No | No | — | No | — |
| Watermark position | WORKING | `editor/EditorOverlayEngine.kt`, `EditorDirectManipulation.kt` | Yes | Yes | Yes | Yes | Anchor pixel + direct placement/history tests | Text watermark supports free direct placement and anchor presets |
| Watermark scale | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Pixel/model tests | 1.5–12% of shorter edge |
| Watermark rotation | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Screenshot test | ±180° |
| Watermark opacity | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Pixel test | 0–100% |
| Watermark padding | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Anchor pixel test | 0–15% UI |
| Watermark anchor presets | WORKING | `editor/EditorOverlayEngine.kt` | Yes | Yes | Yes | Yes | Anchor pixel + screenshot tests | Top-left, top-right, center, bottom-left, bottom-right |
| Before/After hold | WORKING | `AlphaPicsEditorScreen.kt` | Yes | N/A | N/A | Yes | Screenshot test | — |
| Before/After toggle | WORKING | `AlphaPicsEditorScreen.kt` | Yes | N/A | N/A | Yes | Screenshot test | — |
| Before/After draggable split | PARTIAL | `enhance/AlphaPicsEnhancementWorkspace.kt` | Enhance only | N/A | N/A | Yes | Screenshot test | Not wired in Photo Editor |
| Undo/Redo — sliders | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Session tests | History checkpoint is Apply-based |
| Undo/Redo — crop | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Session tests | Center aspect crop only |
| Undo/Redo — transform | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Session tests | Existing transforms only |
| Undo/Redo — curves | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Session tests | Apply-based checkpoint |
| Undo/Redo — filters | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Session tests | Apply-based checkpoint |
| Undo/Redo — retouch | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Session + stroke-history tests | Apply-based session redo; local stroke undo before Apply |
| Undo/Redo — text | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Session + overlay tests | Apply-based checkpoint |
| Undo/Redo — draw | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Explicit drawing undo/redo test | Per-stroke working undo/redo plus Apply-based session history |
| Undo/Redo — overlays | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Session + overlay model tests | Apply-based checkpoint |
| Undo/Redo — masks | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Retouch reset/history tests | Retouch mask state is part of Apply-based history |
| Show operation history | WORKING | `editor/EditorSession.kt`, `AlphaPicsEditorScreen.kt` | Yes | N/A | Yes | Yes | Session + Roborazzi tests | Named session-only checkpoints; maximum 64 including Original |
| Jump back | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Jump/branch session + UI tests | Rebuilds linear undo/redo stacks; a new edit replaces the abandoned future branch |
| Undo step | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Session + Roborazzi tests | Available in the top bar and Edit History panel |
| Redo step | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Session + Roborazzi tests | Available in the top bar and Edit History panel |
| Reset current control | PARTIAL | `AlphaPicsEditorScreen.kt` | Category only | Yes | Yes | Yes | Session tests | No per-control reset gesture |
| Reset category | WORKING | `editor/EditorSession.kt` | Yes | Yes | Yes | Yes | Session tests | Existing categories only |
| Reset all | WORKING | `editor/EditorSession.kt`, `AlphaPicsEditorScreen.kt` | Yes | Yes | Yes | Yes | Session + Roborazzi tests | Explicit action in Edit History; creates a reversible named checkpoint |
| Luminance histogram | WORKING | `editor/EditorHistogramEngine.kt` | Yes | N/A | N/A | Yes | Exact-bin, sampling + Roborazzi tests | Preview analysis is bounded to 262,144 samples and ignores transparent pixels |
| RGB histogram | WORKING | `editor/EditorHistogramEngine.kt` | Yes | N/A | N/A | Yes | Exact-bin, bounded-sampling + Roborazzi tests | Independent normalized red, green, and blue curves |
| Portrait preset | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog + Roborazzi tests | Deterministic local portrait-oriented grade; no face detection |
| Natural preset | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog + Roborazzi tests | Deterministic local grade |
| Cinematic preset | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog tests | — |
| Film preset | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog + Roborazzi tests | Deterministic local grade |
| Vintage preset | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog tests | — |
| Street preset | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog + Roborazzi tests | Deterministic local grade |
| Food preset | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog + Roborazzi tests | Deterministic local grade |
| Travel preset | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog + Roborazzi tests | Deterministic local grade |
| Landscape preset | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog + Roborazzi tests | Deterministic local grade |
| Black & White preset | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog tests | Named Mono |
| Warm preset | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog tests | — |
| Cool preset | WORKING | `editor/EditorModel.kt` | Yes | Yes | Yes | Yes | Catalog tests | — |
| Preset intensity | WORKING | `editor/EditorModel.kt`, `EditorPresetStore.kt` | Yes | Yes | Yes | Yes | Store/model + Roborazzi tests | Built-in and whole custom-look intensity are visible and adjustable from 0–100% |
| Preset favorites | WORKING | `editor/EditorPresetStore.kt` | Yes | N/A | N/A | Yes | Persistence + Roborazzi tests | Stored locally in dedicated SharedPreferences; favorites sort first |
| Custom preset | WORKING | `editor/EditorPresetStore.kt` | Yes | Yes | Yes | Yes | Persistence/intensity tests | Captures Light, Color, and Filter only; other editor categories remain unchanged; maximum 20 |
| Save preset | WORKING | `editor/EditorPresetStore.kt`, `AlphaPicsEditorScreen.kt` | Yes | N/A | N/A | Yes | Persistence + save-form Roborazzi tests | Name is trimmed to 32 characters; blank names become “My look” |
| Delete custom preset | WORKING | `editor/EditorPresetStore.kt`, `AlphaPicsEditorScreen.kt` | Yes | N/A | N/A | Yes | Persistence tests | Deletes the reusable preset but preserves the currently rendered working look |
| Collage 2-photo | WORKING | `collage/CollageModel.kt`, `CollageEngine.kt` | Yes | Yes | Yes | Yes | Model + engine + screenshots | Split and stacked layouts |
| Collage 3-photo | WORKING | `collage/CollageModel.kt`, `CollageEngine.kt` | Yes | Yes | Yes | Yes | Model + engine + screenshots | Feature and row layouts |
| Collage 4-photo | WORKING | `collage/CollageModel.kt`, `CollageEngine.kt` | Yes | Yes | Yes | Yes | Model + engine + screenshots | 2×2 grid |
| Collage more grids | WORKING | `collage/CollageModel.kt`, `CollageEngine.kt` | Yes | Yes | Yes | Yes | Six-photo engine test + screenshots | Five-photo mosaic and six-photo grid; maximum 6 |
| Collage freestyle | WORKING | `collage/CollageModel.kt`, `AlphaPicsCollageScreen.kt` | Yes | Yes | Yes | Yes | Bounds + render + screenshots | Overlapping normalized frames; maximum 6 |
| Collage drag/reposition | WORKING | `ui/alphapics/collage/AlphaPicsCollageScreen.kt` | Live | Yes | Yes | Yes | Bounds + screenshot tests | Toggle between frame drag and photo pan in Freestyle |
| Collage zoom | WORKING | `collage/CollageModel.kt`, `AlphaPicsCollageScreen.kt` | Live | Yes | Yes | Yes | Transform-bound test | Per-photo pinch zoom, clamped to 1×–4× |
| Collage swap | WORKING | `ui/alphapics/collage/AlphaPicsCollageScreen.kt` | Live | Yes | Yes | Yes | Undo/redo UI + screenshots | Swaps selected photo with the next slot |
| Collage spacing | WORKING | `collage/CollageEngine.kt` | Live | Yes | Yes | Yes | Engine + screenshots | 0–12% of the shorter output edge |
| Collage corner radius | WORKING | `collage/CollageEngine.kt` | Live | Yes | Yes | Yes | Engine + screenshots | Slot-relative radius |
| Collage background color | WORKING | `collage/CollageEngine.kt`, `AlphaPicsCollageScreen.kt` | Live | Yes | Yes | Yes | Engine + screenshots | Curated seven-color palette |
| Collage gradient background | WORKING | `collage/CollageEngine.kt`, `AlphaPicsCollageScreen.kt` | Live | Yes | Yes | Yes | Engine + screenshots | Deterministic diagonal two-color gradient |
| Collage image background | WORKING | `collage/CollageExportManager.kt`, `AlphaPicsCollageScreen.kt` | Live | Yes | Yes | Yes | Export guards + screenshots | Requires a device image; cancellation is not silently exported |
| Collage border | WORKING | `collage/CollageEngine.kt` | Live | Yes | Yes | Yes | Pixel render + screenshots | Shared color; 0–6% width |
| Collage aspect ratio | WORKING | `collage/CollageModel.kt`, `AlphaPicsCollageScreen.kt` | Live | Yes | Yes | Yes | Dimension + undo/redo + screenshots | 1:1, 4:5, 3:4, 9:16, 16:9, and 4:3 |
| Collage text | WORKING | `editor/EditorOverlayEngine.kt`, `AlphaPicsCollageScreen.kt` | Live | Yes | Yes | Yes | Overlay engine + screenshots | Controls edit the most recently added text item |
| Collage stickers | WORKING | `editor/EditorOverlayEngine.kt`, `AlphaPicsCollageScreen.kt` | Live | Yes | Yes | Yes | Overlay engine + screenshots | Three original built-in vector kinds; latest-item controls |
| Collage high-resolution export | WORKING | `collage/CollageExportManager.kt` | Yes | Yes | Yes | Yes | 1024px MediaStore readback + export guards | JPEG/PNG/WebP at 2K, 3K, or 4K long edge; explicit memory failure |
| Resize width | WORKING | `photo/PhotoUtilityModel.kt`, `photo/PhotoUtilityEngine.kt` | Live | Yes | Yes | Yes | Model + export + screenshots | 1–8192 px; output also limited to 64 MP |
| Resize height | WORKING | `photo/PhotoUtilityModel.kt`, `photo/PhotoUtilityEngine.kt` | Live | Yes | Yes | Yes | Model + export + screenshots | 1–8192 px; output also limited to 64 MP |
| Resize percentage | WORKING | `photo/PhotoUtilityModel.kt`, `AlphaPicsPhotoUtilityScreen.kt` | Live | Yes | Yes | Yes | Percentage math + Undo/Redo + screenshot | 1–400% |
| Resize maintain aspect ratio | WORKING | `photo/PhotoUtilityModel.kt`, `AlphaPicsPhotoUtilityScreen.kt` | Live | Yes | Yes | Yes | Preset/aspect + screenshot tests | Lock updates the paired dimension |
| Resize high-quality resampling | WORKING | `photo/PhotoResampler.kt` | Live | Yes | Yes | Yes | Exact size/progress + alpha tests | Multi-pass filtered scaling; explicit memory failure |
| Resize dimension presets | WORKING | `photo/PhotoUtilityModel.kt`, `AlphaPicsPhotoUtilityScreen.kt` | Live | Yes | Yes | Yes | Landscape/portrait preset + screenshot tests | Original plus 1080/2048/4096 long edge |
| Batch Resize same size | WORKING | `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Model + engine + screenshots | One shared pixel size applies to the whole batch; 8192 px/64 MP caps |
| Batch Resize same percentage | WORKING | `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Model + engine + screenshots | One shared 1–400% scale applies to the whole batch |
| Batch Resize maintain aspect ratio | WORKING | `batchstudio/BatchStudioModel.kt` | First item | Yes | Settings | Yes | Model + screenshots | Aspect lock updates each photo independently from its oriented source size |
| Batch Resize progress | WORKING | `batchstudio/BatchStudioRunner.kt` | Live | Yes | N/A | Yes | Runner + screenshot tests | Sequential processing favors bounded memory over parallel throughput |
| Batch Resize cancel | WORKING | `batchstudio/BatchStudioViewModel.kt` | Live | Yes | N/A | Yes | Cancellation tests | Stops remaining work; completed outputs remain available |
| Batch Resize per-item errors | WORKING | `batchstudio/BatchStudioRunner.kt` | Status | Yes | N/A | Yes | Fault-isolation tests | A failed item is reported and does not abort later items |
| JPEG conversion | WORKING | `photo/PhotoUtilityEngine.kt` | N/A | Yes | Yes | Yes | EXIF/readability integration tests | Transparency is flattened on white |
| PNG conversion | WORKING | `photo/PhotoUtilityEngine.kt` | N/A | Yes | Yes | Yes | Exact-dimension MediaStore readback | Quality control is correctly omitted; alpha retained |
| WebP conversion | WORKING | `photo/PhotoUtilityEngine.kt` | N/A | Yes | Yes | Yes | Exact-dimension MediaStore readback | Lossy quality on supported Android encoder |
| AVIF conversion | UNSUPPORTED | — | No | No | No | — | No | Android Bitmap encoder has no reliable AVIF output API across minSdk 24–36 |
| Metadata viewer | WORKING | `photo/PhotoMetadataReader.kt`, `AlphaPicsPhotoUtilityScreen.kt` | Viewer | N/A | N/A | Yes | Reader + screenshot tests | Device URI photos only |
| EXIF viewer | WORKING | `photo/PhotoMetadataReader.kt` | Viewer | N/A | N/A | Yes | Orientation/common-field tests | Curated common safe fields; not every vendor tag |
| Metadata dimensions | WORKING | `photo/PhotoMetadataReader.kt` | Viewer | N/A | N/A | Yes | Raw/oriented dimension tests | Display dimensions account for EXIF rotation |
| Metadata file size | WORKING | `photo/PhotoMetadataReader.kt` | Viewer | N/A | N/A | Yes | Real file metadata test | Provider may report unknown size |
| Metadata format | WORKING | `photo/PhotoMetadataReader.kt` | Viewer | N/A | N/A | Yes | PNG/JPEG tests | Derived from decoder MIME with URI fallback |
| Metadata orientation | WORKING | `photo/PhotoMetadataReader.kt`, `photo/PhotoUtilityEngine.kt` | Viewer | Normalized | N/A | Yes | Rotated EXIF + export tests | Output orientation normalized |
| Metadata date | WORKING | `photo/PhotoMetadataReader.kt` | Viewer | Safe JPEG preserve | N/A | Yes | EXIF original-date test | Shown only when source/provider supplies a date |
| Remove metadata | WORKING | `photo/PhotoUtilityEngine.kt` | Policy | Yes | Yes | Yes | JPEG removal + PNG integration tests | Default policy; encoded output retains required format headers only |
| Preserve metadata | WORKING | `photo/PhotoUtilityEngine.kt` | Policy | Yes | Yes | Yes | Safe JPEG preserve/rejection tests | JPEG only; curated camera/date fields, GPS always omitted |
| Image Info dimensions | WORKING | `photo/PhotoMetadataReader.kt` | Viewer | N/A | N/A | Yes | Reader + screenshot tests | — |
| Image Info megapixels | WORKING | `photo/PhotoUtilityModel.kt` | Viewer | N/A | N/A | Yes | Dimension-derived model coverage | Rounded to two decimals in UI |
| Image Info aspect ratio | WORKING | `photo/PhotoUtilityModel.kt` | Viewer | N/A | N/A | Yes | Dimension-derived model coverage | Decimal ratio display |
| Image Info format | WORKING | `photo/PhotoMetadataReader.kt` | Viewer | N/A | N/A | Yes | PNG/JPEG reader tests | — |
| Image Info file size | WORKING | `photo/PhotoMetadataReader.kt` | Viewer | N/A | N/A | Yes | Real file reader test | Provider may report unknown size |
| Image Info transparency | WORKING | `photo/PhotoMetadataReader.kt` | Viewer | N/A | N/A | Yes | Transparent PNG reader test | Bounded 512px sample can miss isolated alpha in very large images |
| Image Info EXIF orientation | WORKING | `photo/PhotoMetadataReader.kt` | Viewer | N/A | N/A | Yes | 90° orientation test | — |
| Image Info color information | WORKING | `photo/PhotoMetadataReader.kt` | Viewer | N/A | N/A | Yes | Reader test | Reports decoded color space/gamut/config, not embedded ICC bytes |
| Skin smoothing | WORKING | `editor/EditorPortraitEngine.kt` | Live | Yes | Yes | Yes | Selectivity + screenshot tests | Edge/color-protected smoothing inside a visible manual face guide; no skin segmentation |
| Blemish correction | WORKING | `editor/EditorRetouchEngine.kt`, `AlphaPicsEditorScreen.kt` | Live | Yes | Yes | Yes | Engine + Compose handoff tests | Manual local brush; not automatic content-aware removal |
| Face brightness | WORKING | `editor/EditorPortraitEngine.kt` | Live | Yes | Yes | Yes | Region/alpha + export tests | Feathered manual face ellipse; no landmark detection |
| Eye brightness | WORKING | `editor/EditorPortraitEngine.kt` | Live | Yes | Yes | Yes | Eye isolation + screenshot tests | Two regions derived from the visible manual guide |
| Teeth brightness | WORKING | `editor/EditorPortraitEngine.kt` | Live | Yes | Yes | Yes | Neutral/saturated selectivity test | Low-saturation luminous pixels inside a guide-derived mouth region; no mouth landmarks |
| Face tone | WORKING | `editor/EditorPortraitEngine.kt` | Live | Yes | Yes | Yes | Engine + screenshot tests | Restrained warm/cool channel bias inside the manual face ellipse |
| Portrait blur | WORKING | `editor/EditorPortraitEngine.kt` | Live | Yes | Yes | Yes | Face-protection + screenshot tests | Manual feathered oval focus; not person-segmented or subject-aware |
| Face Detection | WORKING | `editor/LocalVisionProcessor.kt`, `AlphaPicsEditorScreen.kt` | Guide alignment | N/A | Yes | Yes | Model + Compose tests | Explicit bundled ML Kit run; primary visible face only; physical-device accuracy/latency benchmark pending |
| Person Segmentation | WORKING | `editor/LocalVisionProcessor.kt` | Yes | Yes | Yes | Yes | Model + compositor + export + visual tests | Person-only bundled beta model; not a generic subject/object segmenter |
| Subject Segmentation | NOT IMPLEMENTED | — | No | No | No | — | No | Generic ML Kit subject model requires a Play services download, so it was rejected for offline-first Phase 15 |
| Background Mask | WORKING | `editor/LocalVisionProcessor.kt`, `editor/EditorBackgroundEngine.kt`, `editor/EditorSelectiveEngine.kt` | Yes | Yes | Yes | Yes | Mask/model + compositor + selective/export tests | Reusable selective mask is derived from the inverse of a person-only confidence mask |
| Foreground Cutout | WORKING | `editor/EditorBackgroundEngine.kt`, `AlphaPicsEditorScreen.kt` | Yes | Yes | Yes | Yes | Compositor + export + 9 visual states | People only; hair matting/manual mask painting not implemented |
| Face Landmarks | WORKING | `editor/LocalVisionProcessor.kt` | Detection result | N/A | Yes | Yes | Normalization + face-alignment tests | Eye/mouth/nose landmarks retained locally; Phase 15 guide sizing consumes the face bounds, not identity analysis |
| Subject Selection | PARTIAL | `editor/EditorSelectiveModel.kt`, `editor/EditorSelectiveEngine.kt`, `AlphaPicsEditorScreen.kt` | Live | Yes | Yes | Yes | Selective engine + export + screenshot tests | Reusable people-only selection; generic objects/animals/products are not claimed |
| Background Selection | WORKING | `editor/EditorSelectiveModel.kt`, `editor/EditorSelectiveEngine.kt`, `AlphaPicsEditorScreen.kt` | Live | Yes | Yes | Yes | Selective engine + export + screenshot tests | Reusable inverse of the people-only segmentation mask |
| Offline background removal | WORKING | `editor/LocalVisionProcessor.kt`, `editor/EditorBackgroundEngine.kt` | Yes | Yes | Yes | Yes | Engine + export + visual tests | Bundled and person-only; no generic object/product/animal removal |
| Transparent background output | WORKING | `editor/EditorBackgroundEngine.kt`, `editor/EditorExportManager.kt` | Checkerboard | PNG | Yes | Yes | Opaque-source alpha + PNG MediaStore tests | PNG is mandatory; JPEG/WebP requests are rejected before MediaStore mutation |
| Solid replacement background | WORKING | `editor/EditorBackgroundEngine.kt`, `AlphaPicsEditorScreen.kt` | Yes | Yes | Yes | Yes | Pixel + visual tests | Five curated swatches; no arbitrary color picker yet |
| Custom replacement background | WORKING | `editor/EditorBackgroundEngine.kt`, `AlphaPicsEditorScreen.kt` | Yes | Yes | Yes | Yes | Center-crop + export + visual tests | One Photo Picker image, center-cropped; no depth-aware relighting |
| Background edge refinement | WORKING | `editor/EditorBackgroundEngine.kt`, `AlphaPicsEditorScreen.kt` | Live | Yes | Yes | Yes | Confidence-edge + visual tests | Global threshold and softness; no manual hair/edge brush |
| Brush Mask | WORKING | `editor/EditorSelectiveModel.kt`, `editor/EditorSelectiveEngine.kt`, `AlphaPicsEditorScreen.kt` | Live vector + rendered | Yes | Yes | Yes | Engine + one-stroke history + screenshot tests | Bounded to 96 strokes/layer and 512 points/stroke |
| Radial Mask | WORKING | `editor/EditorSelectiveModel.kt`, `editor/EditorSelectiveEngine.kt`, `AlphaPicsEditorScreen.kt` | Live geometry + rendered | Yes | Yes | Yes | Geometry + render + screenshot tests | Elliptical mask with center, size, feather, and rotation |
| Linear Gradient Mask | WORKING | `editor/EditorSelectiveModel.kt`, `editor/EditorSelectiveEngine.kt`, `AlphaPicsEditorScreen.kt` | Live geometry + rendered | Yes | Yes | Yes | Gradient + render tests | Start/end geometry; one reusable linear ramp per layer |
| Subject Mask | PARTIAL | `editor/LocalVisionProcessor.kt`, `editor/EditorSelectiveModel.kt`, `editor/EditorSelectiveEngine.kt` | Live after analysis | Yes | Yes | Yes | Mask/model + render + export tests | People only; generic object/animal/product subject masks are not available offline |
| Background Mask selection | WORKING | `editor/LocalVisionProcessor.kt`, `editor/EditorSelectiveModel.kt`, `editor/EditorSelectiveEngine.kt` | Live after analysis | Yes | Yes | Yes | Inverse-person + render + export tests | Background is the inverse of the people-only mask |
| Masked Exposure | WORKING | `editor/EditorSelectiveEngine.kt` | Live | Yes | Yes | Yes | Adjustment + export tests | Bounded per reusable layer |
| Masked Contrast | WORKING | `editor/EditorSelectiveEngine.kt` | Live | Yes | Yes | Yes | Adjustment + export tests | Bounded per reusable layer |
| Masked Saturation | WORKING | `editor/EditorSelectiveEngine.kt` | Live | Yes | Yes | Yes | Adjustment + export tests | Bounded per reusable layer |
| Masked Temperature | WORKING | `editor/EditorSelectiveEngine.kt` | Live | Yes | Yes | Yes | Adjustment + export tests | Bounded per reusable layer |
| Masked Blur | WORKING | `editor/EditorSelectiveEngine.kt` | Live | Yes | Yes | Yes | Spatial + alpha + export tests | Full-image blur is blended through the mask |
| Masked Sharpen | WORKING | `editor/EditorSelectiveEngine.kt` | Live | Yes | Yes | Yes | Spatial + alpha + export tests | Full-image sharpen is blended through the mask |
| Product Studio crop | WORKING | `batchstudio/BatchStudioModel.kt`, `batchstudio/BatchStudioEngine.kt`, `AlphaPicsBatchStudioScreen.kt` | First item | Yes | Settings | Yes | Dimension + original-source output + screenshot tests | Five crop anchors; no freeform crop gesture in this batch workflow |
| Product Studio resize | WORKING | `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Model + engine + screenshot tests | Shared dimensions or percentage across selected photos |
| Product Studio canvas | WORKING | `batchstudio/BatchStudioModel.kt`, `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Ratio/dimension + output tests | Expands canvas; never stretches the product photo |
| Product Studio padding | WORKING | `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Dimension + pixel tests | Shared percentage, bounded by 8192 px/64 MP |
| Product Studio alignment | WORKING | `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Placement + screenshot tests | Five anchor positions |
| Product Studio solid background | WORKING | `batchstudio/BatchStudioEngine.kt`, `editor/EditorBackgroundEngine.kt` | First item | Yes | Settings | Yes | People-mask pixel + output tests | Replacement is people-only; canvas fill works without segmentation |
| Product Studio custom background | WORKING | `batchstudio/BatchStudioEngine.kt`, `editor/EditorBackgroundEngine.kt` | First item | Yes | Settings | Yes | Shared compositor + custom-photo tests | One local center-cropped background shared across the batch; people-only replacement |
| Product Studio logo | WORKING | `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Logo pixel/orientation + screenshot tests | One local logo shared across the batch |
| Product Studio watermark | WORKING | `batchstudio/BatchStudioEngine.kt`, `editor/EditorOverlayEngine.kt` | First item | Yes | Settings | Yes | Existing engine + screenshot tests | Text watermark layer is independent from product text |
| Product Studio text | WORKING | `batchstudio/BatchStudioEngine.kt`, `editor/EditorOverlayEngine.kt` | First item | Yes | Settings | Yes | Combined product output tests | Independent anchored text; restrained shared styling controls |
| Product Studio marketplace ratios | WORKING | `batchstudio/BatchStudioModel.kt`, `AlphaPicsBatchStudioScreen.kt` | First item | Yes | Settings | Yes | Ratio math + screenshot tests | 1:1 marketplace, Etsy 4:3, 3:4, 4:5, 9:16, and 16:9 presets |
| Product Studio batch formatting | WORKING | `batchstudio/BatchStudioRunner.kt`, `batchstudio/BatchStudioViewModel.kt` | First item + status | Yes | Settings | Yes | Max/count + fault-isolation + UI tests | Up to 20 photos; one failed item does not stop later items |
| Product Studio background removal | PARTIAL | `batchstudio/BatchStudioEngine.kt`, `editor/LocalVisionProcessor.kt` | First item | Yes | Settings | Yes | People-mask + output tests | Bundled model supports people only, not generic products/objects/animals |
| Batch Compress | WORKING | `batch/BatchImageProcessor.kt` | Status | Yes | N/A | Yes | Batch tests | Protected existing workflow; max 20 |
| Batch Resize | WORKING | `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Model + engine + screenshots | Shared dimensions or percentage; max 20 photos |
| Batch Convert | WORKING | `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Engine + screenshots | Keep/JPEG/PNG/WebP; unsupported readable keep-formats fall back honestly to JPEG |
| Batch Watermark | WORKING | `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Engine + screenshots | Text watermark with shared opacity, scale, and anchor settings |
| Batch Logo | WORKING | `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Sample/orientation + screenshot tests | Requires one device logo image shared across the batch |
| Batch Padding | WORKING | `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Engine + screenshots | Solid shared canvas padding; output remains bounded to 8192 px/64 MP |
| Batch Alignment | WORKING | `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Engine + screenshots | Nine-position alignment inside the padded canvas |
| Batch Preset | WORKING | `batchstudio/BatchStudioEngine.kt` | First item | Yes | Settings | Yes | Engine + screenshots | Deterministic local presets, not AI inference |
| Batch per-item status | WORKING | `batchstudio/BatchStudioRunner.kt`, `batch/BatchModels.kt` | Live | Yes | N/A | Yes | Runner + batch tests | Both Studio and protected compression workflows report per-item state |
| Batch per-item fault isolation | WORKING | `batchstudio/BatchStudioRunner.kt`, `batch/BatchImageProcessor.kt` | Live | Yes | N/A | Yes | Fault-isolation + batch tests | Both workflows continue after an individual non-cancellation failure |
| Social export 1:1 | WORKING | `editor/EditorExportManager.kt` | Yes | Yes | Yes | Yes | Session tests | Center crop |
| Social export 4:5 | WORKING | `editor/EditorExportManager.kt` | Yes | Yes | Yes | Yes | Session tests | Center crop |
| Social export 9:16 | WORKING | `editor/EditorExportManager.kt` | Yes | Yes | Yes | Yes | Session tests | Center crop |
| Social export 16:9 | WORKING | `editor/EditorExportManager.kt` | Yes | Yes | Yes | Yes | Session tests | Center crop |
| Social export 3:4 | NOT IMPLEMENTED | — | No | No | No | — | No | — |
| Social export 4:3 | NOT IMPLEMENTED | — | No | No | No | — | No | — |
| Advanced export JPEG | WORKING | `editor/EditorExportManager.kt` | N/A | Yes | N/A | Yes | EditorExportManagerTest (JPEG round-trip + non-PNG reject) | Alpha flattened to white via prepareForFormat |
| Advanced export PNG | WORKING | `editor/EditorExportManager.kt` | N/A | Yes | N/A | Yes | EditorExportManagerTest (full-res round-trip + transparency) | Preserves alpha/transparency |
| Advanced export WebP | WORKING | `editor/EditorExportManager.kt` | N/A | Yes | N/A | Yes | EditorExportManagerTest (WebP round-trip) | WEBP_LOSSY on API 30+, legacy WEBP below |
| Advanced export quality | WORKING | `AlphaPicsEditorScreen.kt` | N/A | Yes | N/A | Yes | Screenshot test | JPEG/WebP only |
| Advanced export resolution choice | NOT IMPLEMENTED | `editor/EditorExportManager.kt` | No | Full original only | No | Yes | EditorExportManagerTest | Always exports at full original resolution (decodes at inSampleSize=1, no downsample); no user-facing resolution picker |
| Advanced export metadata choice | NOT IMPLEMENTED | — | No | No | No | — | No | — |
| Advanced export file name | PARTIAL | `editor/EditorExportManager.kt` | Generated | Yes | N/A | Yes | No | Not user-editable |
| Advanced export destination | PARTIAL | `editor/EditorExportManager.kt` | Fixed | Yes | N/A | Yes | No | Fixed Pictures/AlphaPics AI destination |
| Advanced export final dimensions | WORKING | `editor/EditorExportManager.kt` | After export | Yes | N/A | Yes | Bitmap renderer tests | Captured before bitmap recycling |
| Advanced export actual encoded size | WORKING | `editor/EditorExportManager.kt` | After export | Yes | N/A | Yes | No | — |
| Advanced export Save | PARTIAL | `AlphaPicsEditorScreen.kt` | N/A | Yes | N/A | Yes | Screenshot test | No export integration test |
| Advanced export Share | PARTIAL | `AlphaPicsEditorScreen.kt` | N/A | Yes | N/A | Yes | Screenshot test | Depends on successful export |
| Advanced export Edit Again | PARTIAL | `AlphaPicsEditorScreen.kt` | Session remains | N/A | Yes | Yes | Session test | Label/action is Done rather than Edit Again |
| Advanced export Compare | WORKING | `AlphaPicsEditorScreen.kt` | Yes | N/A | N/A | Yes | Screenshot test | Available before export, not result sheet |
| Video Trim | WORKING | `video/LocalVideoModel.kt`, `video/LocalVideoEngine.kt`, `AlphaPicsLocalVideoScreen.kt` | Clipped ExoPlayer | Original source | Yes | Yes | Model + plan + UI + screenshots | Device codec verification pending |
| Video Split | WORKING | `video/LocalVideoEngine.kt` | Boundary control | Two original-source clips | Yes | Yes | Interval + plan + UI tests | Exports two segments; does not join unrelated videos |
| Video Crop | WORKING | `video/LocalVideoEngine.kt` | ExoPlayer effect | Original source | Yes | Yes | Plan + Media3 effect tests | Symmetric edge crop control |
| Video Rotate | WORKING | `video/LocalVideoEngine.kt` | ExoPlayer effect | Original source | Yes | Yes | Sanitization + effect tests | 0/90/180/270-degree controls |
| Video Aspect Ratio | WORKING | `video/LocalVideoEngine.kt` | ExoPlayer effect | Original source | Yes | Yes | Plan + effect tests | Fit-with-crop for 1:1, 4:5, 16:9, 9:16 |
| Video Speed | WORKING | `video/LocalVideoEngine.kt` | 0.25–4x playback | Original source | Yes | Yes | Clamp + plan tests | Uses experimental Media3 speed API with pitch preservation; device codec verification pending |
| Video Mute | WORKING | `video/LocalVideoEngine.kt`, `AlphaPicsLocalVideoScreen.kt` | Yes | Original source | Yes | Yes | Plan + history + UI tests | — |
| Video Audio Extraction | WORKING | `video/LocalVideoEngine.kt` | N/A | M4A | Trim settings | Yes | Capability + plan tests | Honest failure when source has no audio; device codec verification pending |
| Video Music Overlay | PARTIAL | `video/LocalVideoEngine.kt`, `AlphaPicsLocalVideoScreen.kt` | Live gain/loop player implemented | Original source MP4 | Yes | Yes | Plan + gain/clock + history/effect graph tests | Mixed preview now implemented; remains PARTIAL pending phone codec/A-V sync acceptance (not sample-accurate preview) |
| Video Text | WORKING | `video/LocalVideoEngine.kt`, `AlphaPicsLocalVideoScreen.kt` | ExoPlayer overlay | Original source | Yes | Yes | Effect graph + UI tests | Single styled text layer |
| Video Stickers | WORKING | `video/LocalVideoEngine.kt`, `AlphaPicsLocalVideoScreen.kt` | ExoPlayer overlay | Original source | Yes | Yes | Effect graph + UI tests | Existing AlphaPics mark or one user-selected local image |
| Video Basic Transitions | PARTIAL | `video/LocalVideoEngine.kt` | Split boundary | Hard-cut segments | Yes | Yes | Interval + capability tests | Hard cut only; current Media3 Composition does not support audio/video crossfade |
| Video Filters | WORKING | `video/LocalVideoEngine.kt` | ExoPlayer effect | Original source | Yes | Yes | Media3 effect graph + UI tests | Original, Mono, Warm, Cool, Cinema |
| Video Color Adjustments | WORKING | `video/LocalVideoEngine.kt` | ExoPlayer effect | Original source | Yes | Yes | Clamp + effect graph tests | Exposure, contrast, saturation |
| Video Frame Export | WORKING | `video/LocalVideoEngine.kt` | Original-source frame | Original-source JPEG | N/A | Yes | Capability + UI tests | Device decoder verification pending |
| Video GIF Creation | UNSUPPORTED | `video/LocalVideoModel.kt`, `AlphaPicsLocalVideoScreen.kt` | No | No | N/A | Yes | Capability + UI tests | Android Media3 has no audited animated-GIF encoder; control is disabled and honest |

## Audit notes

- The Home screen and completed Home banner-removal result are outside this matrix and must not be edited.
- Existing compression, batch compression, history, ads/tokens, camera/gallery, MediaStore save/share,
  Room, application ID, and signing are protected.
- Cloud-only AI Restore, AI Face Enhance, cloud super-resolution, generative fill/remove,
  text-to-image, image-to-image, and AI video generation remain intentionally unclaimed.
- Light, Color, HSL, Curves, Color Mix, Split Toning, Color Grading, Detail, and Effects share
  the same deterministic preview/export pipeline.
- Text, Draw, Shapes, local Stickers, Frames, and text Watermarks now share the same
  deterministic single-photo editor preview/full-resolution export path. Image/logo watermarking
  remains unavailable in that editor; Batch Studio has a separate, real device-logo pipeline.
  Font-family selection remains honestly unavailable.
- Histogram, the expanded preset catalog, favorites, bounded custom looks, visible intensity,
  and named session history are now locally implemented and verified. Custom presets intentionally
  capture Light, Color, and Filter only; HSL, curves, geometry, retouch, and overlays are preserved.
- Collage Studio now uses one deterministic compositor for its bounded live preview and original-
  source export, with 2–6 photo grids/Freestyle, per-photo transform, document undo/redo,
  local overlays, EXIF normalization, MediaStore save, and honest 2K/3K/4K controls.
- Resize, conversion, and source Image Info now use original device URIs, bounded preview work,
  exact-dimension MediaStore readback tests, explicit metadata policies, and a shared photo-first
  native workspace. AVIF remains unsupported for the stated platform-encoder reason.
- Batch Studio now supplies a separate local max-20 workflow for combined Resize, Convert, text
  Watermark, Logo, Padding/Alignment, and deterministic Preset processing. It has first-item
  preview, per-item progress/status and fault isolation, cancellation, settings undo/redo,
  MediaStore save, and multi-share. Protected Batch Compress remains the Home/default workflow.
- Portrait Studio now adds a visible manual face guide and real local smoothing, face light/tone,
  eye light, selective teeth light, manual oval focus blur, and existing Blemish brush handoff.
  It performs no identity reshaping. Phase 15 adds an explicit bundled on-device `Find face`
  alignment action while retaining the complete manual fallback.
- Phase 15 adds bundled offline face bounds/landmarks and person-only segmentation. Background now
  has real transparent PNG, solid, and custom-photo results with shared preview/export composition,
  bounded confidence threshold/softness controls, honest loading/no-result/error states, and tested
  opaque-source alpha handling. It does not claim generic subject/object/product segmentation,
  recognition, reusable subject/background adjustment masks, hair matting, or generative removal.
- The stabilization gate was revalidated after removing a competing startup Coil decode: the editor
  canvas and filter inspector now share one cached source preview; stale unpublished outputs are
  recycled, while displayed bitmaps are released by dropping references to avoid read-after-recycle.
  The 294-test / 57-suite repository gate and affected 45-state Roborazzi run have empty error streams.
- Phase 16 / LOCAL-M adds reusable Brush, Radial, Linear, people-only Person, and inverse-person
  Background masks plus masked Exposure, Contrast, Saturation, Temperature, Blur, and Sharpen.
  Preview and original-source export share one deterministic offline engine; only generic subject
  selection remains partial because the bundled model is deliberately people-only.
- Phase 17 / LOCAL-N adds a dedicated Product Studio with real crop/resize/canvas/padding/alignment,
  separate logo/watermark/text layers, marketplace ratios, format/preset controls, max-20 formatting,
  and honest people-only background replacement. The protected legacy Batch Studio remains intact.
- The final repository-defined local phase is Phase 18 / LOCAL-O Local Video.
- Phase 18 / LOCAL-O is complete with a separate offline Media3/ExoPlayer architecture. All sixteen
  requested video rows are accounted for above: thirteen WORKING, two PARTIAL (music preview and
  crossfade), and one UNSUPPORTED (animated GIF encoder). Physical-device codec/playback verification
  remains pending; no cloud or generative video capability is claimed.
- Final repository verification is green: 322 tests across 67 suites, full Roborazzi verification,
  lint with 0 errors, debug APK assembly, and Android-test Kotlin compilation all passed.
