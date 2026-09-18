# Editor Performance & Interaction Stabilization

Date: 2026-08-31  
Scope: the existing native Kotlin/Jetpack Compose photo editor only. Home, compression,
batch compression, ads/tokens, Room/history persistence, camera/gallery, MediaStore save/share,
application identity, and signing are outside this checkpoint and were not redesigned.

## Root causes and old preview path

The pre-stabilization editor coupled every working-state tick to a delayed preview render. A drag
could therefore enqueue repeated work while the slider was still moving. Each render decoded or
worked from a preview as large as 1440 px and replayed the full geometry, global tone/color,
spatial/detail, portrait, retouch, background, and overlay pipeline. The histogram could then scan
up to 262,144 pixels. Generic Apply/Cancel actions delayed history creation, and changing tools
could cancel an uncommitted edit. Zoom/pan was not represented as a dedicated viewport contract.

The result was unnecessary CPU and bitmap churn, delayed visual convergence after rapid input,
history behavior that depended on inspector buttons, and a risk that an obsolete render could
replace a newer requested state.

## New preview architecture

- The source is decoded once per selected photo into a cached preview with a maximum 768 px edge.
  A 960 px trial was measured on the host and rejected because it increased render cost without a
  useful Pixel 8 screenshot benefit. The 768 px source stays independent of the original URI.
- `LatestEditorRenderPipeline` is a single-consumer, latest-state-wins queue. `collectLatest`
  cancels cooperative obsolete work, while a monotonically increasing revision rejects an output
  even when a native/non-cooperative stage finishes after it became stale.
- A processed-preview readiness marker is published only when the accepted frame revision and its
  immutable render parameters match the current request. This prevents tests—and any future
  diagnostic consumer—from mistaking an older accepted bitmap for the current edit while the
  replacement render is still in flight.
- Render parameters omit tool-only chrome such as selected brush mode/size, mask visibility,
  active overlay tool, and drafts that do not change output pixels. Pixel-changing state remains
  intact.
- The Compose slider/thumb state updates synchronously in `EditorSession.workingState`; bitmap
  rendering runs independently on `Dispatchers.Default`. A focused coroutine test holds the
  renderer for 250 ms and verifies the new slider value is already observable while no frame has
  completed.
- Obsolete unpublished outputs are recycled. Published previews are never explicitly recycled:
  the UI drops its reference and lets Android reclaim the bitmap after Compose/native drawing has
  finished. Both recycling an accepted frame in the render callback and recycling it during
  composition disposal were rejected after combined-suite native image-read warnings proved that
  a renderer could still be reading the prior frame.
- Editor startup no longer sends the original URI/resource into Coil while the cached source loader
  is decoding the same photo. The canvas shows the existing loading/error states until the single
  cached preview is ready, and the filter inspector consumes that bitmap. This removes competing
  source decodes, cancellation warnings, and redundant startup work.
- The original device URI remains the source of export. Viewport scale/offset and the bounded
  preview bitmap never enter `EditorState` or `EditorExportManager`, so neither can reduce or
  reframe the exported pixels.

## Cancellation and latest-state-wins behavior

Rapid submissions publish only the last requested revision. Tests cover 50 rapid requests, an
obsolete non-cooperative result, clear during an in-flight render, and accepted/stale output
disposal. A stale frame cannot become the visible `latestFrame`; its bitmap is sent through the
pipeline disposer instead.

## Interaction latency and render measurements

The host-side benchmark uses Robolectric native graphics at 768 x 512 after one warm-up render.
It is a deterministic regression guard, not a physical-device frame-time claim.

| Path | Interaction behavior | Host render p50 | Host render p95 |
| --- | --- | ---: | ---: |
| Light + color slider state | Thumb/state changes immediately; render is independent | 38 ms | 39 ms |
| Cinematic filter tap | One synchronous state/history interaction; preview renders off the UI dispatcher | 37 ms | 38 ms |
| Detail/effects-heavy preview | Input remains independent; expensive spatial work is cancellable where supported | 124 ms | 130 ms |

Button and filter selection callbacks mutate bounded immutable state synchronously; no bitmap
decode, histogram scan, full renderer, MediaStore write, or ML inference is performed directly in
those callbacks. A separate end-to-end button-dispatch p50/p95 is not claimed because this
repository does not have a physical-device macrobenchmark target. The filter row uses stable local
catalog data, and preview work is shared through the same latest-state-wins renderer rather than
started by the tap handler.

## Histogram strategy

Histogram work is now requested only while Adjust is selected, delayed by 160 ms so rapid state
changes can settle, dispatched on `Dispatchers.Default`, cancellation-aware, and bounded to 65,536
samples. Transparent pixels remain excluded. The lower interactive sample ceiling is intentional;
it changes the plotted bins slightly but does not change edited/exported pixels.

## Undo/Redo grouping rules

- One continuous slider drag commits when the interaction finishes and creates exactly one Undo
  step, regardless of the number of intermediate values.
- One filter choice creates one Undo step.
- One completed Retouch stroke creates one Undo step; points shown while moving are vector
  feedback and the raster pipeline runs after completion.
- One completed Draw stroke creates one Undo step.
- Continuous text typing is grouped into one bounded idle commit.
- Tool changes finish the current interaction instead of discarding it.
- Undo first finalizes any pending working interaction, so it always reverses the visible edit.
- A 20-operation mixed Light/Color/Detail/Filter/Transform sequence is verified through every Undo
  state and then every Redo state in chronological order.

Generic inspector Apply/Cancel buttons were deliberately removed. Reset, explicit local
Undo/Redo controls, the editor top-bar Undo/Redo, and named Edit History remain available.

## Zoom and pan

`EditorViewportState` is canvas-only state with a 1x-5x scale, clamped pan, a 2.5x double-tap
focus zoom, and double-tap reset. Compose interaction tests cover pinch zoom, zoomed pan,
double-tap reset, persistence after changing tools, and the absence of any export-state mutation.
Viewport gestures are intentionally disabled while Draw or Retouch owns one-finger input; this
avoids ambiguous brush-versus-pan handling. Users can change tools to navigate the viewport, and
the viewport itself persists.

## Memory behavior

The editor keeps one bounded source preview, one current rendered preview, and optional bounded
background/mask inputs. Renderer intermediates are recycled by the geometry, pixel, portrait,
retouch, background, and overlay stages. The queue recycles stale non-cooperative results;
published frames are reclaimed by Android only after all UI references disappear, avoiding unsafe
manual recycling of displayed images. The canvas and filter/catalog controls share the one cached
source and do not start a second Coil decode. Original-resolution export retains its existing staged
recycling and pending-MediaStore-row cleanup contracts.

This is host-verified lifecycle behavior. Peak RSS and vendor-specific native allocation behavior
still require the requested physical-device test.

## Remaining expensive tools and known limitations

- Structure, clarity, texture, denoise, blur, sharpen, portrait blur, retouch replay, person
  segmentation, background composition, and dense overlays remain the most expensive paths.
- ML model accuracy, first-run initialization time, device p50/p95, thermal behavior, and peak RAM
  cannot be certified by Robolectric.
- Some native bitmap stages are only cancellation-observable at their own cooperative checkpoints;
  the revision guard still prevents their obsolete result from being published.
- Brush/Retouch owns the canvas gesture while active, so simultaneous pinch/pan during a stroke is
  not supported.
- Physical-device validation remains required for slider, button, filter, brush, Undo/Redo,
  pinch, pan, and overall editor feel.

## Product Design / Roborazzi visual QA record

Before any baseline update, every changed editor comparison was opened individually against its
reference. The changes are intentional and scoped to the verified stabilization architecture:

- generic Apply/Cancel rows are absent from editor inspectors;
- short inspectors wrap their content so the photo canvas gains the released vertical space;
- long inspectors remain bounded/scrollable, with a partially visible next row acting as a scroll
  affordance rather than inaccessible clipping;
- the 65K-sample histogram can have slightly different bin geometry;
- editor states that apply a preset/history checkpoint legitimately change photo pixels;
- Portrait/Background states show their real current on-device state and the enabled Undo state
  created by automatic history grouping;
- the new `editor_zoomed` baseline intentionally captures the tested viewport state;
- `editor_remove` changes only because its short honest Coming Soon panel now wraps after the
  generic action-row removal;
- the Draw helper copy was corrected from the obsolete “until you apply” wording to “Each
  completed stroke becomes one Undo step.”

Two remaining comparisons were intentionally held back and investigated before recording. Their
previous references had captured transient pre-render states:

- `editor_history` showed the temporary Compose color-matrix fallback after choosing Warm, not the
  completed nonlinear `EditorPixelEngine` bitmap used by the real preview/export path. The current
  readiness marker waits for that exact Warm render before History is captured.
- `editor_retouch_mask` showed the mask over the source before the Retouch brightness stroke had
  been rasterized. The current capture contains both the completed local Retouch result and its
  requested cyan mask visualization.

Both corrected outputs were produced twice with byte-identical SHA-256 values
(`90F9FEC3…15999` for History and `78D45806…6E0FC` for Retouch mask), and both targeted runs had an
empty native/system error stream. These are verified current-render improvements, not unrelated
visual redesigns; only these two references are authorized for the final targeted record.

The inspected affected set is limited to the four editor visual suites:
`AlphaPicsWorkspaceScreenshotTest`, `AlphaPicsPortraitScreenshotTest`,
`AlphaPicsBackgroundScreenshotTest`, and `AlphaPicsEditorInteractionTest`. No unrelated baseline
is authorized for recording. Home is not part of the affected visual set.

## Verification checkpoint

The full six-task stabilization gate is green (reconfirmed 2026-09-04 with
`JAVA_HOME=<Android Studio JBR>`, `BUILD SUCCESSFUL in 40s` for the final exact-tree incremental
gate after the complete tasks had already executed):

- `compileDebugKotlin`: BUILD SUCCESSFUL.
- `testDebugUnitTest`: 294 tests across 57 suites, 0 failures, 0 errors, 0 skipped. The stabilization
  suites account for +22 tests / +5 suites over the Phase 15 baseline (253/51); the additional 19
  tests are the preserved, not-yet-surfaced Phase 16 selective-engine foundation already present in
  the current working tree.
- `verifyRoborazziDebug`: BUILD SUCCESSFUL. Every current editor baseline — including the two
  authorized re-records (`editor_history`, `editor_retouch_mask`) — verifies byte-identically, and
  the protected Home baseline verifies unchanged without being re-recorded.
- `lintDebug`: BUILD SUCCESSFUL, 0 errors, 86 warnings.
- `assembleDebug`: BUILD SUCCESSFUL.
- `compileDebugAndroidTestKotlin`: BUILD SUCCESSFUL.
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk` (102,492,190 bytes; SHA-256
  `E76FEE9B080B63D0A1181D1F4CA9A22315527E3508023D47B883B607CDC0421E`).
- Lifecycle safety: the unit-test system-out/system-err streams contain zero recycled-bitmap,
  Coil interruption, freed-native-image, or image-read warnings across all 57 suites. The combined
  45-state affected visual/interaction run also has empty system-error streams.
- Protected Home composable `ui/alphapics/home/AlphaPicsHomeScreen.kt` is byte-identical
  (SHA-256 `F5E76630BFDAFCD1227E976148F8EF5A159A5B634298CF707BB397A75BB3F122`). The only protected-area
  source touched is `MainActivity.kt`, a behavior-preserving extraction of the feature-routing `when`
  into `destinationForAlphaPicsFeature()` plus additive Portrait/Retouch editor routes; the
  compression, ads, tokens, history, and MediaStore save/share flows are unchanged.
