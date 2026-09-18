# Phase 15 Local ML + Background — TDD Evidence

Date: 2026-08-30

## Source and journeys

The implementation order comes from LOCAL-L / sections 31–34 of the supplied Complete Local Device
Studio continuation brief. The Product Design and engineering contract is
`docs/design/PHASE_15_LOCAL_ML_BACKGROUND_SPEC.md`.

- As a portrait editor, I can explicitly detect a face on device and align the existing manual guide
  without face recognition, geometry reshaping, or cloud inference.
- As a photo editor, I can explicitly analyze a person, inspect and refine a real local confidence
  mask, and choose Original, transparent, solid, or custom-photo background results.
- As an exporter, I receive the same mask composition at original output dimensions, transparent
  mode is PNG-safe, and inference failure never silently produces a fake success.
- As an existing AlphaPics user, every protected workflow and the completed Home remain unchanged.

## RED evidence

Command:

```text
./gradlew :app:testDebugUnitTest \
  --tests "com.example.editor.EditorBackgroundEngineTest" \
  --tests "com.example.editor.LocalVisionModelTest" \
  --tests "com.example.editor.EditorSessionTest" \
  --tests "com.example.editor.EditorExportManagerTest"
```

Result: expected compile-time RED. The new tests reported unresolved `BackgroundAdjustments`,
`BackgroundMode`, `PersonSegmentationMask`, `EditorBackgroundEngine`, `LocalFaceDetection`,
`LocalVisionProcessor`, `EditorState.background`, `EditorSession.resetBackground`, and the injected
export vision-processor contract. The failure was caused only by the intentionally absent Phase 15
production implementation; existing production Kotlin remained compiled and up to date.

## GREEN and refinement evidence

Focused implementation suite:

```text
./gradlew :app:testDebugUnitTest \
  --tests "com.example.ui.alphapics.AlphaPicsBackgroundScreenshotTest" \
  --tests "com.example.editor.EditorBackgroundEngineTest" \
  --tests "com.example.editor.LocalVisionModelTest" \
  --tests "com.example.editor.EditorSessionTest" \
  --tests "com.example.editor.EditorExportManagerTest"
```

Result: BUILD SUCCESSFUL. The model, compositor, session, export, Compose state, and injected local-
vision foundation is green.

Visual QA used current-run Pixel 8 Roborazzi captures and inspected the source portrait in the same
comparison input as every implementation state. The custom-photo state also included its real
replacement fixture. Three capture/audit passes produced two material refinements:

1. Pass 1 exposed a preview-readiness race: mask-ready tests could see the source bitmap carrying
   the processed-preview semantic before the compositor had finished. The UI now clears the
   processed preview until every required mask/replacement input is available.
2. Pass 2 exposed a real transparency defect for opaque decoded source bitmaps: alpha-zero pixels
   rendered black because the bitmap still declared itself opaque. Transparent composition now
   calls `setHasAlpha(true)` and the engine test begins with an explicitly opaque source bitmap.
3. Pass 3 showed the cutout over the full restrained checkerboard, the selected solid color, and
   the supplied terrace photo, while preserving a dominant canvas, compact inspector, readable
   hierarchy, visible Reset/Cancel/Apply, unambiguous selected modes, and honest loading/no-person/
   error states. No clipping was visible. This is visible-state evidence, not a complete WCAG or
   physical-device accessibility certification.

Focused `verifyRoborazziDebug` passed. The first full-catalog verification failed only for the two
intentional Phase 15 deltas: `editor_background.png` replaced the old Coming Soon card with the real
Person Cutout entry, and `editor_portrait_frame.png` added `Find face`. Their reference, diff, and
actual images were inspected together before recording only those two baselines. Full catalog
verification then passed; no Home baseline was recorded.

Final exact repository gate:

```text
./gradlew :app:compileDebugKotlin :app:testDebugUnitTest :app:verifyRoborazziDebug \
  :app:lintDebug :app:assembleDebug :app:compileDebugAndroidTestKotlin \
  --no-daemon --max-workers=1 --no-configuration-cache
```

Result: BUILD SUCCESSFUL. The dependency/dex-producing run completed in 3m 41s and the exact final-
tree incremental confirmation completed in 54s. `testDebugUnitTest` completed 253 tests across 51
suites with 0 failures, 0 errors, and 0 skipped. Lint completed with 0 errors and 85 warnings. The debug APK is
`app/build/outputs/apk/debug/app-debug.apk`, 101,654,269 bytes (96.95 MiB), SHA-256
`199878C77823102B5706EC598B1A4F7BA2979E2829B353CEA7766E1DFECE8AF1`.

## Test specification

| # | Guarantee | Planned evidence | Type | Result |
|---|---|---|---|---|
| 1 | Background model bounds mode, color, threshold, softness, and URI safely | `EditorBackgroundEngineTest` | Unit | PASS |
| 2 | Raw person masks reject invalid/oversized storage and report bounded coverage | `EditorBackgroundEngineTest` | Unit | PASS |
| 3 | Transparent composition preserves foreground/source alpha and clears background | `EditorBackgroundEngineTest` | Engine | PASS |
| 4 | Solid and custom replacement composition uses feathered confidence edges | `EditorBackgroundEngineTest` | Engine | PASS |
| 5 | Raw mask sampling maps correctly to arbitrary preview/export dimensions | `EditorBackgroundEngineTest` | Engine | PASS |
| 6 | Face results normalize bounds/landmarks and align the Portrait frame safely | `LocalVisionModelTest` | Unit | PASS |
| 7 | Background Reset is isolated and Apply remains undoable | `EditorSessionTest` | Unit | PASS |
| 8 | Original-resolution PNG export reruns segmentation and preserves transparency | `EditorExportManagerTest` | Integration | PASS |
| 9 | Transparent JPEG/WebP requests fail before MediaStore mutation | `EditorExportManagerTest` | Integration | PASS |
| 10 | Background not-analyzed, loading, ready, replacement, edges, error, and no-person states are honest | `AlphaPicsBackgroundScreenshotTest` | Compose/visual | PASS |
| 11 | Portrait `Find face` uses the injected detector and preserves manual fallback | `AlphaPicsBackgroundScreenshotTest` | Compose interaction | PASS |
| 12 | Home source/hash and protected production systems are unchanged | repository audit + full gate | Regression | PASS |

## Coverage and known limits

The deterministic models, compositor, session behavior, orchestration, export integration, and UI
states run under unit/Robolectric tests with injected fake local-vision results. ML Kit's native
model accuracy and device-specific latency/RAM cannot be validated by Robolectric; the production
adapter compiles, but it still requires a representative Android-device benchmark before any
release-quality accuracy, latency, or peak-memory claim. The repository has no configured coverage-
percentage gate, so no percentage is invented.

The final universal debug APK is 79,046,132 bytes larger than the Phase 14 checkpoint. Archive
inspection attributes 73,669,052 bytes to uncompressed native libraries across four ABIs. That
measurement is the actual local debug APK, not a forecast of ABI-split Play delivery size.

One explicit full-catalog rerun printed non-failing native libjpeg end-of-stream messages from a
background decoder coroutine during Robolectric teardown. Gradle still completed successfully and
the XML evidence remained 253 tests, 0 failures, and 0 errors; focused Phase 15 verification and the
exact final six-task gate were also green. This is retained as a test-harness observation to monitor,
not presented as physical-device crash evidence.
