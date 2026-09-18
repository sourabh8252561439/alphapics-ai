# AlphaPics P0 physical editor performance

Updated 2026-09-07. Final automated P0 gate GREEN; physical acceptance pending.

**PHYSICAL DEVICE PERFORMANCE VERIFICATION REQUIRED**

No physical run has been recorded for this P0 tree. Host tests do not establish slider
pointer-to-photon latency, GPU refresh behavior, jank, touch ergonomics or device memory safety.
The existing 2026-09-04 APK is pre-P0 and must not be used as this task's final artifact.

## Premium Phase A — automated GREEN, phone acceptance pending

2026-09-08: 377/377 tests, 81/81 screenshots, lint 0 errors, app/test compilation and assembly
passed. HSL/Grade full-width controls, stronger color and optimized lookup; histogram removed.
Shared studio drag previews now avoid cancellation starvation. Corrected zoom-overlay test
verifies real zoom plus timing, not only an appearance assertion. Details and isolated/loaded
host timings: `premium-phase-a-verification.md`. No attached ADB device; no physical claims.
Phase A intermediate APK is not the final B–D premium handoff. Continue from PROJECT_STATE.md.

## Editor UX Phase 1 — historical handoff

Final handoff verified 2026-09-08: `app-debug.apk`, 111,578,874 bytes, versionName 25.0,
versionCode 25, debug; SHA-256 `E20E4C21B15293C64CB0FF6A4561B08B5F7D56100A5B64046FBB16858EA7DD11`.
Build completed 2026-09-07 21:52:55 +05:30; forced 39-task rebuild, manifest/signature verified.
186/186 focused tests also passed without diagnostic init. No Android device attached at handoff.

The previous P0 artifact below is historical, not the Phase 1 phone-testing build. The latest
artifact identity and gate results are recorded at the top of PROJECT_STATE.md.
Current architecture, PDF correctness, host-worker diagnostics and limitations:
`editor-ux-phase1-verification.md`. Current 512px native CPU benchmark measured p50/p95 38/43ms
in isolation and 45/55ms in a loaded full-suite run (30 samples each). Do not compare these as
physical touch-to-photon results. The historical 160px 6/12ms numbers do not describe the new policy.
Ordinary zoom now covers 40–3500%; crop uses coverage-limited zoom and safe fractional clamps.
Sharp-cache tone drags, larger canvas, compact controls, PDF and installed-app sharing need phone QA.
No device was attached on the latest ADB check. **PHYSICAL DEVICE VERIFICATION REQUIRED**.

## Historical P0 test artifact — not the Phase 1 handoff

Built fresh 2026-09-07 08:01:05 +05:30 with `--no-build-cache --rerun-tasks :app:assembleDebug`
(39 tasks executed, BUILD SUCCESSFUL). Signature v2 and packaged manifest verified.

- `C:/Users/USER/Downloads/ALPHAPICS AI PROJECT/app/build/outputs/apk/debug/app-debug.apk`
- 111,546,018 bytes; debug; versionName 25.0; versionCode 25.
- SHA-256: `3A2820CCEF8534902677418B09AD68379C1BAFB1473CFFDCAB9D351BCBC717F5`
- Includes latest slider/preview, direct manipulation, crop, export, Local Video and Home P0 work.
- ADB was checked again after the fresh build: no attached device. No install or physical test
  has been claimed. **ALPHAPICS P0 INTERACTION TEST APK READY** for that next acceptance step.

## Root causes and changes

The previous CPU-only path cancelled a complete image replay at every state change. After its
first refined frame, the fast color fallback was no longer visible. Rendered bitmap identity
also keyed pointer input, so publishing a frame could cancel a live stroke/pinch. Zoom ignored
the focal point; crop lacked handles; objects depended on inspector positioning. Other studios
debounced renders or withheld preview state until release, and some histories committed per tick.

The historical P0 path decoded a bounded source once (adaptive 768/1024/1440 maximum edge depending on
memory/viewport; never silently downsamples export). API 33+ uses one platform AGSL shader with
a 17³ production-math LUT. CPU spatial previews are bounded to 160 px; lightweight fallback
uses 256 px. Larger settled refinement and original-source export remain separate. Only the
latest authoritative revision can publish; rejected bitmaps are recycled. Published images
are released by dropping references, not recycled under Compose's render thread. Curves use a
bounded 16-entry LUT cache; histogram work remains delayed and capped at 65K samples.

Direct gestures retain their own state between frames. Crop edges/corners move the normalized
crop; inside pan/pinch maps a moving image under a stationary frame. Crop presentation transforms
are separate from regular viewport state and export. Text/shapes/stickers draw as vectors;
selection-aware edit/duplicate/delete replaces last-object-only behavior. Draw uses immediate
smoothed vector feedback; long strokes retain their tail within a bounded point list. ACTION_CANCEL
discards an unfinished brush stroke and always releases interaction state. Retouch/masks show
coverage immediately and run final raster processing after release.

Continuous slider/object/brush changes commit one Undo step on completion, independently of
preview work. Text typing is grouped at idle/focus/tool boundaries; selecting an existing
object alone is not an edit. A regression that suppressed draft-text Undo was caught and fixed.

Batch/Product now cache source/background/logo/person mask preview resources. Collage/Resize
use one latest-state worker with 256 px live/900 px settled previews. Batch uses 256/720 px.
Local Video submits working effects during drag and does not re-prepare its decoder per trim
sample. Its prepared processed surface now stays mounted while paused. The effect graph is
initialized before prepare, rebuilt only for visual settings, and requests Media3 REDRAW.
Music uses a separately owned looping audio player with immediate gain, normal-speed output
timeline mapping, drift/seek correction, pause-on-video-buffer/stop and disposal on source change.
Device A/V sync is unverified; this is not a sample-accurate composition-preview claim.
Transport/audio-only changes no longer rebuild GPU effects. Video text groups at idle/tool
boundaries; crop/speed cancellation preserves one Undo step. Exports snapshot settings/tool,
poll real encoder progress and cancel the encoder on its looper before deleting its temp file.
MediaStore transfer uses bounded cancellable chunks; full original video processing is retained.
API contract: [Media3 ExoPlayer](https://developer.android.com/reference/androidx/media3/exoplayer/ExoPlayer#setVideoEffects(java.util.List)).

Export decodes the original once, normalizes orientation, skips a redundant neutral geometry
copy, runs shared effects/overlays, then encodes to MediaStore. Exposure/gamma/contrast constants
are computed per render plan rather than per pixel. Cancellation checkpoints span processing and
encoding, the progress sheet has Cancel export, and unpublished/incomplete output is cleaned up.

## Recorded host measurements (not Android-device acceptance)

Environment: Windows host, Android Studio JBR 21, Robolectric native graphics SDK 36, debug JVM.
These numbers include production CPU renderer/encoder work; they are not mock render delays.

| Measurement | Samples / source | p50 | p95 | Notes |
|---|---|---|---|---|
| Production color cube | 30 varying exposure states | <1 ms | <1 ms | Millisecond tracker resolution; not literal zero |
| CPU interactive preview | 30 frames, 160×120, sharpen/clarity/blur | 7 ms | 11 ms | Final full gate, maximum 32 ms; focused run 4/8 ms |
| Settled CPU tone / filter / heavy | Cached 768×512, 10 / 10 / 6 samples | 52 / 48 / 180 ms | 71 / 52 / 227 ms | Full gate; these are NOT the low-resolution drag path |
| 3 MP original JPEG export | 2000×1500 textured synthetic gradient | 451 ms single run | Not a percentile | 849,885 encoded bytes |
| 12 MP original JPEG export | 4000×3000 textured synthetic gradient | 1,766 ms single run | Not a percentile | 3,257,929 encoded bytes |
| 24 MP original JPEG export | 6000×4000 textured synthetic gradient | 2,994 ms single run | Not a percentile | 6,418,746 encoded bytes |

The isolated focused run measured exports at 258 / 914 / 1,786 ms. Full-gate lint/build work
ran concurrently and affects host timings; do not cherry-pick the fastest run as device latency.

Export includes original URI decode, exposure/contrast/saturation, encode and host test MediaStore.
File preparation is excluded. Synthetic textured images exercise actual processing but do not
represent all camera JPEGs, EXIF variants, masks, ML, geometric warps or storage hardware.
Button latency, actual slider visible latency, GPU frame/jank percentiles and physical memory peaks
have NOT been measured. Do not relabel callback duration as pointer-to-photon latency.

## Real Android instrumentation

The debug build contains a bounded, privacy-safe in-memory telemetry collector: no photo data,
URIs or text content are logged. It records actual Android Window FrameMetrics, callback durations,
completed preview publish time, tone-cube publish time, cancellation/stale counts, sampled Java
heap peak and native heap peak. On leaving the editor it logs `AlphaPicsPerformance`.
Frame counts above 16.7 ms are a 60 Hz reference, not a device-refresh-aware jank verdict.
Frame callback drops are measurement loss, not the same thing as dropped display frames.

`EditorPhysicalPerformanceTest` drives the real editor on an Android device with a generated 12 MP
source, continuous slider input and pinch/pan/double-tap. Its compilation is NOT a device run.
Run when attached:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.EditorPhysicalPerformanceTest'
adb logcat -d -s AlphaPicsPerformance:I
```

## Manual acceptance on the fresh P0 APK

Use a normal 12 MP camera photo. Drag Exposure for five seconds, then Contrast and Saturation;
rapidly alternate controls and filters. Verify that the PHOTO follows, not only the number/thumb.
Pinch in/out, pan, double-tap, and switch tools. Free-crop every edge/corner, move/pinch the photo
under the crop frame, and check the exported crop. Add two text objects; select/drag/scale/rotate
the first, edit its font, duplicate/delete it. Draw a long continuous stroke and erase. Repeat with
Retouch and a selective mask. Undo/Redo 20 mixed operations individually. Export; cancel a second
export; verify the first saved file and share flow. Review Home camera/photo/video entry.

Fail acceptance for a frozen/stale canvas, non-tracking object, unreliable crop/zoom gesture,
UI freeze, crash, bitmap warning, unexpected edit loss, export downsample or accumulating memory.

Also verify Product/Batch changing resize/padding/background/logo settings continuously, then
export. In Local Video, test paused crop/color/filter changes, trim/split seeks, speed 0.25–4x,
mute, music gain from zero to full, looping A/V sync, Undo/Redo, replace-source recovery and
export/cancel/retry. Switch away/background the app and confirm audio stops. Do not accept a
correct number/slider thumb if the visible media or audible mix does not follow.

## Files changed in the final Local Video continuation

- Production: `video/LocalVideoModel.kt`, `video/LocalVideoEngine.kt`,
  `ui/alphapics/video/AlphaPicsLocalVideoScreen.kt`.
- Tests updated: `video/LocalVideoModelTest.kt`, `GreetingScreenshotTest.kt`,
  `ui/alphapics/AlphaPicsLocalVideoScreenshotTest.kt`.
- Test added: `video/LocalVideoTransferTest.kt`.
- Baselines accepted: `greeting.png`, `home_tools.png` only. Earlier working-tree changes from
  completed phases and earlier P0 work remain intact; they are not attributed to this continuation.
- Documentation: PROJECT_STATE.md, INTERACTION_PERFORMANCE_MATRIX.md, this report,
  p0-visual-qa.md and the genuinely changed entries in LOCAL_TOOL_MATRIX.md.
- No continuation edits to Compressor/Target Size/Quality/Batch Compressor core, Room/history,
  ads/tokens, camera/gallery, production Save/Share routes, applicationId or signing configuration.

## Final automated evidence and remaining limits

- 347 tests passed with zero failures/errors/skips; 186 focused editor/video checks passed.
  All 76 screenshots verified unchanged at the final gate, lint 0 errors / 91 warnings,
  app assembly and Android-test compilation passed. No bitmap read-after-recycle, image-read,
  OutOfMemoryError or fatal-exception matches in final test XML. This is not a leak-proof claim.
- Two earlier mixed focused invocations ended with native test-worker exit 10 / socket reset,
  without a failing app assertion. They were not counted as passes. The diagnostic focused
  run and complete repository gate subsequently passed; the precise host exit cause is unknown.
- Native-device GPU behavior (including API 24–32 fallback), high-refresh rates and accessibility
  need physical testing. Preview cube interpolation is an approximation; full output uses exact math.
- Complex retouch, geometric warps, multi-mask convolution and ML can exceed interactive budgets;
  their bounds/refinement strategy needs representative physical-device stress testing.
- UI vector draw allocates small Paint/Path objects; it avoids full bitmaps but is not zero-allocation.
- Arbitrary text-watermark placement, rotated selection bounds, selected-object transforms,
  600-event brush continuity and cancellation are now covered by the focused checks.
- Latest-state revision/disposal tests cover cooperative and non-cooperative stale work and
  error recovery. Render starvation under a particular device's sustained load is not excluded
  by host timings; fail phone acceptance if the image freezes or catches up only on release.
- Paused GPU redraw, music gain/audio sync, codec cancellation and original-video export require
  device testing. Video crop remains symmetric edge crop; GIF/crossfade limitations are unchanged.
- Home route test reaches actual Photo/Video screens and returns; enhancement/compression/history
  workflow screenshots still match. No additional Home redesign is authorized by this checkpoint.
