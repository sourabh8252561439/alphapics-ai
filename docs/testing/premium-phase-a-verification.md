# Premium Phase A verification

2026-09-08. Continues the preserved Phase 1 implementation, not a rebuild of it.

## Color / rendering changes

- Histogram UI and the Adjust-triggered background analysis were removed; the standalone
  histogram engine remains for non-UI use and regression coverage.
- HSL uses a bounded 16-entry cache of 361×3 float hue tables (~69 KB of float payload),
  smooth neighboring-channel weights, and interpolated lookups. Hue reaches ±45°, luminance
  ±45%, saturation reaches neutral at -100 and uses available headroom above zero.
  Near-gray colors are protected from unstable positive saturation. Alpha/neutral identity,
  every channel center, remote-channel isolation and hue-gradient continuity are tested.
- Grade chroma is stronger; Split Tone retains its previous strength. Identity basic-tone math
  is bypassed for HSL/Grade-only plans. CPU pixels, previews, GPU LUT construction and export
  share production color math. Preview dimensions remain Phase 1's 512px heavy / 768px light
  live policy with sharp cached spatial content for GPU tone changes.
- Batch/Product, Collage and Resize now complete a live frame while pending drag samples
  conflate. Releasing the drag replaces that worker with a strict final-render epoch. This
  preserves increasing live revisions without allowing a pre-release frame to overwrite final
  output. Existing source/cache/export ownership and history rules are retained.
- Deterministic gated `StudioLivePreviewTest` first failed on the old cancel-every-input queue
  (`premium-phase-a-studio-red.log`), then passed in the expanded focused suite.

## Host timing — NOT phone latency

Native Robolectric, textured 768×512 bitmap, 30 samples per mode. Units below are milliseconds.
No claim about physical touch-to-photon latency, frame pacing, or jank follows from these numbers.

| Mode | Before p50 / p95 | Optimized isolated p50 / p95 | Loaded focused p50 / p95 |
| --- | --- | --- | --- |
| HSL CPU color render | 68.700 / 75.857 | 31.278 / 41.450 | 28.888 / 45.537 |
| Grade CPU color render | 45.032 / 50.733 | 27.027 / 33.221 | 26.262 / 36.612 |
| HSL 17³ color cube | 0.830 / 0.905 | 0.317 / 0.363 | 0.315 / 0.348 |

Before run: `premium-phase-a-benchmark-before.log`; isolated optimized run:
`premium-phase-a-focused-3.log`; loaded focused: `premium-phase-a-focused-final.log`.
Gradle logs do not echo test stdout; measured lines are emitted in JUnit XML as `PREMIUM_HOST_*`.
The isolated run still had the subsequently corrected zoom-test clock failure, disclosed in
`premium-phase-a-visual-acceptance.md`; it was not claimed as a green gate.

## Interaction and visual evidence

The overlay issue was test-clock input delivery, not a changed production zoom algorithm.
The corrected assertion now checks actual zoom change, matching numeric feedback, visibility
at 600ms, expiry by 900ms and viewport preservation. Normal pinch/pan/double-tap, fractional
crop clamps, undo grouping, source/history epochs, cancellation and published-bitmap ownership
remain covered. No generic Apply/Cancel reintroduced. No Home changes in Phase A.

66/66 color/editor comparison checks passed. Eleven captures were individually reviewed
(9 intentional updates, 2 additions); see `premium-phase-a-visual-acceptance.md`.
Old histogram golden is archived and retired, with an absence assertion replacing its capture.

## Current gate

Expanded focused suite: **236/236**, 45 classes (`premium-phase-a-focused-final.log`).
Full required gate GREEN in 2m27s (`premium-phase-a-full-gate.log`): **377/377** tests,
80 classes, zero failures/errors/skips; **81/81 screenshots unchanged**, **lint 0 errors / 91
warnings**, app and Android-test Kotlin compilation plus debug APK assembly passed.
Phase A is GREEN. B–D and the final fresh APK remain. ADB was empty after the gate;
physical-device verification remains required.
