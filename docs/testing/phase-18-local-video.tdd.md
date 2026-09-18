# Phase 18 — Local Video Studio TDD Contract

## Required behavior

- Settings sanitization clamps time, crop, speed, rotation, opacity, and color values.
- A continuous control gesture becomes one history step; Undo/Redo is bounded and deterministic.
- Trim produces one valid interval; split produces two non-overlapping intervals around the split.
- Export plans preserve original-source processing and keep viewport/playback state out of export.
- Media inspection and frame extraction release retrievers and file descriptors.
- Transformer cancellation removes temporary and pending output resources.
- UI exposes every requested local-video tool and labels unsupported crossfade/GIF capability
  honestly rather than simulating it.
- The photo editor and protected production systems remain byte/behavior compatible.

## Evidence plan

1. Pure model tests cover sanitization, interval math, capability accounting, and history grouping.
2. plan-builder tests cover trim/split, crop/rotation/aspect, speed/mute, overlays, and filter mapping.
3. media integration tests cover source inspection, frame export, and deterministic failure cleanup.
4. Compose tests cover empty, loaded trim, tool navigation, history, and unsupported states.
5. Roborazzi captures are inspected individually before recording any new baseline.
6. The full six-task repository gate must pass before Phase 18 is marked complete.

## Final evidence

- Test-first RED was captured for the initially absent model/history and export-plan contracts.
- Focused model, plan, Media3 effect, navigation, 20-step history, and Compose interaction suites:
  green.
- Product Design / Roborazzi: empty and trim captures inspected individually and side-by-side with
  the existing Product Studio reference at the same Pixel 8 viewport; two intentional new baselines
  recorded; targeted and full verification green.
- Final repository gate: 322 tests across 67 suites; 0 failures, 0 errors, 0 skipped; lint 0 errors / 89
  warnings; APK assembly and Android-test Kotlin compilation green.
- Resource contract: MediaMetadataRetriever releases in `finally`; preview frames recycle on replace
  and disposal; ExoPlayer releases on destination/source disposal; Transformer cancels with the UI
  job; temporary files and failed pending MediaStore rows are deleted.
- Physical-device verification remains pending for playback responsiveness and vendor encoder/decoder
  compatibility. Crossfade is PARTIAL and animated GIF is UNSUPPORTED for the documented Media3
  capability reasons; neither is faked.
