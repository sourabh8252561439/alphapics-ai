# AlphaPics AI — Phase 15 Local ML + Background Specification

Status: implemented and repository-verified, 2026-08-31

## Product boundary

Phase 15 adds two bounded, on-device vision capabilities to the existing native editor:

1. face detection with landmarks to align the already-real Portrait guide; and
2. person segmentation for an honest `Person Cutout` background workflow.

This phase does not add face recognition, identity analysis, face reshaping, generic object or
product segmentation, cloud processing, generative fill, image generation, or Magic Eraser. A
person mask is never described as a universal subject mask. The completed Home and all protected
compression, Batch, history, token, ad, camera, gallery, MediaStore, package, and signing systems
remain unchanged.

## Selected local vision stack

Use one stack only: the statically bundled Google ML Kit Android libraries.

| Capability | Selected artifact | Fit | Decision |
|---|---|---|---|
| Face bounds and landmarks | `com.google.mlkit:face-detection:16.1.7` | Bundled, immediately available, API 23+, about 6.9 MB documented app-size impact | Use |
| Person foreground confidence | `com.google.mlkit:segmentation-selfie:16.0.0-beta6` | Bundled, API 23+, about 4.5 MB documented app-size impact, single-image mode and raw 256 × 256 mask | Use with explicit beta and person-only boundaries |
| Generic subject segmentation | `play-services-mlkit-subject-segmentation` | Model must be downloaded through Google Play services | Reject for this offline-first phase |
| MediaPipe / direct TFLite / ONNX Runtime | Additional runtime and model-selection burden | Would duplicate the selected stack and broaden APK/license risk | Do not install |

The selected libraries work without an internet connection after installation and image inputs and
results are processed on device. ML Kit's published terms state that SDK metrics may still be sent
to Google, so release Data Safety/privacy disclosures must account for diagnostic and usage metrics.
No photo pixels or segmentation outputs are sent to an AlphaPics or Google inference server.

Acceptance measurements:

- preserve `minSdk 24` without manifest model-download declarations;
- request the segmenter's raw mask so retained mask storage is bounded to roughly 256 × 256 floats;
- bound ML input to the existing 1440-pixel preview and use only one geometry bitmap at a time;
- process original-resolution export with a bounded ML analysis bitmap and scale the raw confidence
  mask during composition rather than allocating a full-resolution float mask;
- measure the produced debug APK against the Phase 14 22,608,137-byte checkpoint;
- report device latency/RAM as not hardware-profiled if no compatible physical-device benchmark is
  available; do not invent a measurement.

Primary feasibility sources:

- <https://developers.google.com/ml-kit/vision/face-detection/android>
- <https://developers.google.com/ml-kit/vision/selfie-segmentation/android>
- <https://developers.google.com/ml-kit/vision/subject-segmentation/android>
- <https://developers.google.com/ml-kit/terms>
- <https://developers.google.com/ml-kit/android-data-disclosure>

## User journeys

### Portrait auto-alignment

1. The user opens the existing Portrait tool and keeps the photo-dominant editor canvas.
2. In `Frame`, `Find face` runs the bundled detector only after an explicit tap.
3. While detection runs, a real indeterminate progress state replaces the action; no fake percent or
   scanning animation is shown.
4. The most prominent face aligns the existing visible, non-exporting Portrait guide. Detected eye
   and mouth landmarks are retained by the local abstraction, while Phase 15 changes only the guide
   frame and never reshapes facial geometry.
5. If no face is reliable, the current manual guide remains unchanged and the UI says `No clear face
   found · align the guide manually`.

### Person cutout and background

1. The user opens `Background`; the large image canvas remains dominant.
2. The inspector states `Person Cutout · On device` and explains that the capability is for people,
   not every object.
3. `Analyze person` runs segmentation explicitly. This avoids applying an unreviewed mask and avoids
   repeated inference when the user only passes through the tool.
4. A successful mask enables four result choices: `Original`, `Transparent`, `Color`, and `Photo`.
5. `Transparent` previews the real alpha result over a restrained checker surface and exports as PNG.
6. `Color` offers compact premium neutral/accent swatches; `Photo` opens Android Photo Picker for one
   replacement image and center-crops it behind the person.
7. `Edges` exposes `Cutout` threshold and `Edge softness`; both update the real confidence mask.
8. Reset returns only Background to Original. Cancel restores the committed Background state. Apply
   creates one `Person background` editor-history checkpoint. Editor Undo/Redo and Before/After work
   unchanged.
9. Export reruns the same bundled person segmenter on an oriented, geometry-aligned bounded analysis
   bitmap and uses the same compositor as preview. A segmentation failure stops the export clearly;
   the original is never silently exported as if cutout succeeded.

## Information architecture and visual hierarchy

- Keep the existing `Background` tool in its current rail position; no Home or rail reordering.
- Background inspector uses one compact header and four horizontally reachable modes. It is a
  contextual editor panel, not a dashboard or equal-card grid.
- `Analyze person` is the single high-emphasis electric-blue action before a mask exists.
- Ready state uses compact chips and swatches, with the selected mode unmistakable and a short mask
  status line. Controls reuse current AlphaPics tokens, `EditorChoiceChip`, `AlphaPicsValueSlider`,
  and the pinned Reset/Cancel/Apply action row.
- The canvas remains larger than the inspector at Pixel 8 size. Background may use the existing
  Portrait-only 280 dp inspector maximum only if every edge and action control cannot otherwise fit;
  unrelated tools keep their exact dimensions.
- Transparency indication is functional and restrained: small neutral checks, no decorative glow,
  gradient spectacle, fake scan line, or synthetic asset.
- Touch targets remain 40–48 dp within the existing compact editor system.

## State model and processing contract

- `BackgroundMode`: `ORIGINAL`, `TRANSPARENT`, `SOLID`, `IMAGE`.
- `BackgroundAdjustments`: mode, solid ARGB, optional Photo Picker URI string, confidence threshold,
  and edge softness. Every value is immutable and bounded; Original is neutral.
- `LocalFaceDetection`: normalized face bounds plus optional normalized left-eye, right-eye, mouth,
  and nose landmarks. Results never persist outside the editing session.
- `PersonSegmentationMask`: immutable raw confidence values, dimensions, and derived person coverage.
  Construction rejects invalid dimensions, non-finite values, and oversized masks.
- `LocalVisionProcessor`: suspend abstraction for face detection and person segmentation. Production
  uses bundled ML Kit; tests inject deterministic local fakes without pretending those fakes are the
  production model.
- `EditorBackgroundEngine`: pure compositor shared by preview and export. It bilinearly samples raw
  confidence, applies bounded smooth threshold/softness, preserves source alpha, and composites
  transparent, solid, or center-cropped replacement pixels.
- Processing order: geometry → local vision analysis → global tone/detail/portrait → retouch →
  background composition → overlays. This keeps overlays fully visible and does not recolor a newly
  selected replacement background with foreground adjustments.
- ML Kit clients close after each operation. Cancellation propagates. Analysis and render errors are
  explicit and leave the committed photo state untouched.
- Transparent mode requires PNG in both UI and export manager. Unsupported format requests fail
  before a MediaStore row is created.

## States and honest consumer copy

- Empty: `Choose a photo with a person` and the existing Gallery/Camera actions.
- Not analyzed: `Person Cutout · On device` / `Made for people. Objects stay in Original.`
- Loading: `Finding the person…` with indeterminate progress only.
- Ready: `Person mask ready · on device` plus the chosen result mode.
- No person: `No clear person found` / `Try a closer, well-lit photo. Your original is unchanged.`
- Error: `Person analysis couldn't finish` / retry; never show a successful cutout state.
- Transparent export: `PNG keeps transparency`.
- Generic subject selection and object cutout remain honest coming-later states in the capability
  matrix; no UI claims them.

## Visual QA acceptance

- Use a realistic full-body or waist-up person fixture with visible hair and background separation.
- Capture at least: not-analyzed, transparent ready, solid replacement, custom-photo replacement,
  edge refinement, no-person, and Portrait face-alignment states where deterministic test injection
  permits.
- Put the realistic source fixture and each rendered app result in the same visual comparison input.
- Inspect hair/shoulder edges, transparent indication, photo prominence, action visibility, compact
  density, type hierarchy, selected state, and minimum targets.
- No text clips; Reset/Cancel/Apply remain visible; no unrelated editor screenshot delta is accepted
  without inspecting reference, diff, and new output together.
- Do not record or modify a Home baseline.

## Working versus deferred

Working when Phase 15 is complete: offline bundled face bounds/landmarks, explicit Portrait guide
auto-alignment, bundled person segmentation, real person/background masks, transparent PNG output,
solid and Photo Picker replacement backgrounds, bounded edge refinement, preview/export parity,
Cancel/Apply, Undo/Redo, Before/After, Save, and Share.

Deferred honestly: generic subject/product/animal segmentation, multi-subject selection, sky masks,
manual mask painting, Select Subject/Select Background as reusable adjustment masks, hair matting,
face recognition, identity analysis, automatic face reshaping, and all generative processing.

## Verification outcome

The implemented workspace follows the existing AlphaPics design system and adopts the intended
reference principles without cloning another product: Remini-style result-first canvas prominence,
PhotoRoom-style contextual Background organization and explicit export constraints, and B612-style
compact chips, swatches, dual sliders, and pinned Cancel/Apply ergonomics. The Home and tool order
were not changed.

Three current-run Roborazzi audit passes covered nine new Phase 15 states. Two evidence-backed
refinements corrected processed-preview readiness and opaque-source alpha handling; the final
Transparent, Color, and Photo results visibly render their real compositor output. Full repository
verification completed with 253 tests/51 suites, full Roborazzi verification, zero lint errors,
debug assembly, and Android-test Kotlin compilation. Physical-device model accuracy, latency, and
peak RAM remain explicitly outside the Robolectric evidence boundary.
