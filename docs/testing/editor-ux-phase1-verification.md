# Editor UX Phase 1 verification

## Final handoff — verified 2026-09-08

- Full gate: 365/365 tests, 80/80 Roborazzi images, lint 0 errors / 91 warnings, app compile,
  Android-test compile and assembly successful. No repository-wide rerun during final handoff.
- Focused suite without diagnostic init: 186/186 in 31 classes, no failures/errors/skips,
  completed in 51s. The previously interrupted command had already completed successfully.
- Forced fresh APK rebuild: 39 tasks executed, 1m39s, completed 2026-09-07 21:52:55 +05:30.
  `docs/testing/editor-ux-fresh-apk.log` records `--no-build-cache --rerun-tasks` execution.
- APK: `C:/Users/USER/Downloads/ALPHAPICS AI PROJECT/app/build/outputs/apk/debug/app-debug.apk`.
  111,578,874 bytes; SHA-256 `E20E4C21B15293C64CB0FF6A4561B08B5F7D56100A5B64046FBB16858EA7DD11`.
- aapt confirms applicationId `com.aistudio.imagecompressor.qvzkw`, versionName 25.0,
  versionCode 25, debuggable, minSdk 24 / targetSdk 36. apksigner verifies v2 Android Debug signer.
- No app source/build configuration changed after this APK. Only handoff documentation updated.
- ADB rechecked 2026-09-08: no device. **PHYSICAL DEVICE VERIFICATION REQUIRED**.

**ALPHAPICS EDITOR UX FIX TEST APK READY**. Phase 2/Home redesign is not started.

Continuation of the existing working tree on 2026-09-07. No reset, rebuild-from-scratch,
Home redesign, asset replacement, or production-system migration.

## Changes preserved and verified

- Retain the sharp cached spatial image during GPU tone changes instead of substituting the old
  160px raster. Adaptive cached source edges remain 768/1024/1440; live CPU edges are now
  512 for expensive spatial effects and 768 for light/fallback work. Export reads the original.
- Remove the 70ms settled delay. One live consumer finishes a bounded frame while pending inputs
  conflate. Published revisions increase; source/history/clear/close epochs invalidate old work.
  Refinement and other studios retain strict latest-revision cancellation. Live feedback is not
  claimed to display the latest sample before its computation has completed.
- Published bitmaps are released through reference ownership, not recycled under Compose/native
  drawing. Unpublished cancelled results are recycled, including geometry and sharp-cache work.
- Crop fractional zoom-out previously produced inverted floating-point clamp ranges. The exact
  failure was reproduced, corrected and exercised over 10,000 deterministic transitions.
  Local Crop Back handling prevents a crop gesture's back event from leaving for Home.
- Ordinary viewport supports 40–3500% with focal zoom/free bounded pan; crop zoom additionally
  respects crop coverage/minimum span. Zoom percentage responds to viewport state, not render
  completion. Double tap resets to fit; view transforms do not alter exported pixels.
- Compact black editor chrome, independently scrolling inspector, Tools collapse and uncapped
  canvas. Shared thin-slider styling is opt-in to this editor only.

## PDF and sharing correctness

Editor-only PDF is real local processing through the same original-resolution edit renderer.
The shared raster format enum and compressor/Batch/Collage export formats are unchanged.
One RGB image is written losslessly into a PDF 1.4 page using a row-streamed Flate encoder.
Transparency is explicitly flattened onto white; PNG still preserves alpha. Page point dimensions
are capped for extreme panoramas without reducing embedded image pixels. Auxiliary encoding memory
is bounded by row buffers and a 64KiB compression stream; the full edited bitmap still requires RAM.

Native PdfDocument was initially tested but the installed Robolectric runtime returned a zero
document handle before page creation. This was not misreported as an Android device defect.
The final writer produces actual PDF bytes rather than mocking export success. Independent
`pdfinfo` and strict `pypdf` parsing accepted the production-generated 775-byte fixture: one page,
40x60 points, an original-crop 40x60 RGB image and exactly 7,200 blue pixel bytes; valid xref/trailer.

Tests cover raster exports, original-size crop, alpha/white compositing, cancellation after pending
MediaStore insertion, stream write failure propagation, and caller bitmap ownership. PDF publish
must update the pending row successfully. Error cleanup deletes the row/legacy file while retaining
the original exception. Names carry a unique suffix. Documents use Downloads, not image Gallery.

Quick-share lookup runs off-main and returns only resolved, exported, compatible installed apps.
Exact MIME, content URI, ClipData and read-only permission grant are checked. More uses Android's
native chooser; vanished/denied quick targets fall back to it. No invented Stories integration.
Installed destination behavior and legacy-device provider handling need physical acceptance.

## Host-worker investigation — retained, not hidden

Earlier mixed native test workers exited with code 10/socket reset despite isolated passing
assertions. The existing MyApplication uncaught-exception handler explicitly calls exitProcess(10).
The exception that triggered the earlier exits was not recovered, so no unsupported OOM/native
root-cause claim is made. Diagnostic init logging now records per-test boundaries and Android logs.
No test was disabled, no exit code was masked, no production exception handler/Ads initialization
was changed, and no reduced suite is substituted for the repository gate.

PDF/share isolated run: 14/14 passed. Sharp-cache, queue and viewport-layout suites passed in
isolation. First diagnostic full comparison finished normally with only two stale Selective
visibility assertions. After adding explicit inspector scrolling and PDF error hardening,
the next complete comparison ran 365/365 tests across 76 classes, no failures/errors/skips.
The unexplained earlier intermittent worker exit remains a diagnostic limitation, not a proven
production crash or a claimed permanently fixed test-runtime fault.

## Performance evidence (host only)

Native CPU 512px renderer, 30 samples: isolated p50/p95 38/43ms; a full-suite run measured
45/55ms (max 73ms); another loaded run measured 49/61ms. These replace the historical 160px
6/12ms comparison for the current policy. Host compilation of the cached color cube was below
1ms resolution in that benchmark. Separate 768x512 settled samples measured tone 26/36ms,
filter 23/38ms and heavy spatial processing 134/149ms (p50/p95).

These are CPU/render-function measurements, NOT physical touch-to-photon or GPU frame timings.
The two sampled slider callbacks in the full-suite telemetry are insufficient for a defensible
slider-latency percentile claim. Button latency and sustained memory/jank have not been measured
on a phone. Retouch, masks, portrait spatial work, segmentation and original-size exports remain
expensive; bounded preview work does not make every operation zero-lag.

## Visual QA

See `editor-ux-visual-acceptance.md` for each of 47 individually reviewed editor references
(43 intentional replacements and four new viewport/export states). Settings loading-state race
was corrected with a test readiness wait, not a new baseline. All other references are protected.

## Physical acceptance

ADB listed no attached device during this continuation. **PHYSICAL DEVICE VERIFICATION REQUIRED**.
Use the final artifact recorded in PROJECT_STATE.md, not the older P0 APK. Check initial sharpness,
Exposure/Contrast/Saturation and heavy sliders, filters, one-drag Undo/Redo, pinch in/out, pan,
double tap and percentage, crop at extreme zoom with OS edge gestures, text/object transforms,
brush/masks, inspector scrolling/collapse, and original-size JPG/PNG/PDF plus quick share/More.
Home's existing Photo/Video entries, compressor/Batch and History should receive a smoke test.
