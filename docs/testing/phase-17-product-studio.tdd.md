# Phase 17 — Product Studio TDD Contract

## Required behavior

- Crop, resize, canvas ratio, padding, and alignment produce deterministic dimensions and pixels.
- Solid, photo, and transparent replacement use a real people-only local mask and fail honestly when
  no person is found.
- Logo, watermark, and product text are real independent rendered layers.
- Marketplace ratios and up-to-20-photo batch formatting are real settings, not decorative UI.
- Preview uses bounded local work; final processing uses the original source and preserves per-item
  fault isolation, cancellation, MediaStore cleanup, and output validation.
- Settings changes remain Undo/Redo capable through the existing bounded Batch Studio history.
- Batch Compress and the legacy Batch Studio tool set/order remain unchanged.

## Evidence plan

1. Model tests cover crop/canvas dimension math, ratio presets, sanitization, and visible-operation state.
2. Engine tests cover combined crop/canvas/text output and people-mask background replacement.
3. Existing Batch Studio engine/runner tests cover original-source processing, fault isolation,
   cancellation, per-item progress, logo/watermark, and save output.
4. Compose tests cover the dedicated route, product rail, honest background copy, and settings history.
5. Roborazzi captures cover Product Studio empty and populated canvas/background states; every new
   baseline is inspected individually before acceptance.
6. The full six-task repository gate must pass before Phase 17 is marked complete.

## Final evidence

- Focused Product Studio model, engine, navigation, history, and fault-isolation tests: green.
- Product Design / Roborazzi: two individually inspected new baselines; legacy Batch Studio empty
  and resize states reverified unchanged.
- Repository gate: 308 tests across 61 suites; 0 failures, 0 errors, 0 skipped; full Roborazzi green;
  lint 0 errors / 87 warnings; APK assembly and Android-test Kotlin compilation green.
- Home source remained byte-identical; generic product/object segmentation remains explicitly out of
  scope because the bundled offline model is people-only.
