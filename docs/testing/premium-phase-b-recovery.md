# Phase B recovery and regression review — 2026-09-09

Phase A remains GREEN and unchanged. Phase B's interrupted command had actually finished:
389 tests ran, 24 failed, and the build was red. Its log is retained as
`premium-phase-b-full-gate.log`; no successful checkpoint was inferred from the prior chat.

## Recovered failures

- Suite-only Compose idle timeouts reproduced in the saved full run; the affected
  Background/Batch/Product/slider subset subsequently ran without those failures.
- History's classic Warm fixture queried an uncomposed item after the Phase B filter library
  became lazy. The fixture now scrolls the library to the same unchanged preset ID.
- The new premium-filter capture awaited only its first thumbnail. It now awaits all six
  visible thumbnails and the latest processed photo after Redo. The exact corrected capture
  was opened and approved before its single baseline update. No mass recording or relaxed
  image thresholds. See `premium-phase-b-visual-acceptance.md`.
- One Home capture differed only within the asynchronous square logo; the isolated Home
  workflow passed unchanged. No Home production code or baseline was changed in this recovery.
- A mixed focused run exited 10 / socket reset again. The failure is retained in
  `premium-phase-b-final-focused.log`, not counted as a pass. Test-class process isolation
  (`forkEvery = 1`, one worker at a time, same 2 GB heap) now bounds native/static host state.
  This is a host-test containment measure, not proof of a precise upstream root cause or
  a physical app crash. It costs extra JVM startup time and skips no assertions/classes.
  [Gradle documents this isolation mechanism](https://docs.gradle.org/current/userguide/java_testing.html#sec:test_execution).

## Genuine Phase B fixes and added evidence

- Hidden zero makeup master gain could defeat individual controls. Individual controls now
  display/bake effective component gains, preserving the existing result; editing Lips after
  a zero-strength look enables Lips without turning the rest of that look back on.
- The regression first failed on the unchanged implementation. The focused model/UI/exports
  run passed seven checks in `premium-phase-b-export-makeup.log`. The gain-specific UI check
  drives standard slider semantics; existing real drag/history tests remain in the gate.
- New original-resolution PNG export checks exercise Filters, Portrait, Skin, Face, Reshape,
  Beauty and Makeup separately on an 820px-tall input (above default preview size). Every
  category must change actual pixels; decoded export pixels must match the production render.
  Source/output dimensions, readable PNGs, caller ownership and saved-output cleanup are checked.
- Thumbnail ownership is recorded inside the render dispatcher and cleaned in `finally`,
  including cancellation during return and obsolete-family disposal. Published images remain
  Compose-owned and are not recycled underneath the drawing thread.
- Portrait neutrality checks are hoisted out of the per-pixel loop; regional masks, color math,
  alpha, bounds, recipes and old portrait controls are unchanged by that optimization.

## Review scope and limits

Real bounded 2D warping is separate from localized skin/beauty and cosmetic tint processing.
The UI-to-state-to-preview-to-export routes use the same immutable portrait data. Entering
sections does not apply hidden beauty effects. Existing preset IDs/custom global looks persist.
No changes to Compressor, Batch Compressor, Room/History persistence, ads/tokens, app identity,
signing, camera/gallery, or Phase A gestures/render policy were made in this recovery.

This does not claim a precision 3D/anatomical catalog: all missing/partial capabilities remain
explicit in `docs/design/premium-capability-ledger.md`. Manual front-facing face alignment is
required for accurate placements. Host tests do not prove phone appearance or touch latency.

The isolated focused run passed **41/41 tests across 12 classes**, including export parity,
history, cancellation and the current Phase B screenshots (`premium-phase-b-isolated-focused.log`).
The interrupted Collage readiness edit was missing one import; that compile error is fixed.
Its stronger fixture exposed two genuinely stale captures (Canvas aspect and Freestyle raster),
individually reviewed and documented in `premium-phase-b-visual-acceptance.md` before updating
only those two baselines. No engine/layout changes or threshold relaxation were required.

Collage re-verification subsequently passed **7/7 checks and 6/6 captures** unchanged in
`premium-phase-b-collage-verified.log`. Preserve this and the reviewed references.
The complete isolated gate then failed with multiple exit-10 workers in 11m27s; its saved log
is `premium-phase-b-final-isolated-gate.log`. Phase B acceptance is still pending the full gate.
ADB checked again during recovery: no attached device. **PHYSICAL DEVICE VERIFICATION REQUIRED**.

## Worker diagnosis recovered on 2026-09-13

The interrupted logging-only diagnostic had finished (99 tests, one failure and one fail-fast
skip). `premium-phase-b-worker-diagnostic.log:1262` records the actual asynchronous throwable:
`MobileAds.initialize` from `MyApplication.onCreate` tried to register a receiver after its
Robolectric sandbox's ActivityThread had been cleared. ShadowContextImpl threw NullPointerException.
The production global handler invoked process exit 10; temporary-directory setup of the next
test then failed. This explains a concrete host lifecycle race; it does not prove memory pressure
or a device crash. Earlier comments claiming ML Kit leaks/OOM as the root cause were corrected.

The fix is scoped to `src/test`: Robolectric uses `AlphaPicsTestApplication`, which retains real
DailyTokenManager initialization but does not start the real Ads SDK/network runtime or replace
Gradle's uncaught-exception handler. No production Application, Ads, Tokens, manifest or signing
changes. This uses the documented [Robolectric Application configuration](https://robolectric.org/configuring/).
SDK startup/device integration is not claimed as covered by these sandboxed host tests. Real
token persistence tests, render tests and all screenshot assertions remain enabled unchanged.

Review also identified a real Phase B cache-demand bug: more than 48 Favorites could evict a
visible thumbnail, and scrolling back never requested it again. The real lazy-row scroll regression
FAILED on the prior implementation (15 other host-isolation/geometry/token checks passed):
`premium-phase-b-host-isolation-red.log`. The fix requests visible items and four neighboring
items on each side, with a small initial request until layout is measured. Scrolling now changes
demand even within Favorites, allowing evicted looks to be regenerated. Family switches ignore
old layout keys. The cache still holds at most 48 published 96px frames; no recipe, preset ID,
history operation, layout dimension or screenshot threshold changed.

Ownership review: one source and render worker per photo; bounded conflated request queue;
only current demand can publish; unpublished frames are recycled on cancellation or obsolete
return; published frames are released through Compose/GC, never recycled under a live draw.
The 48-frame map bounds retained cache entries, not instant native/graphics memory collection.
Host geometry parity, seven-category export parity and device checks remain separate evidence.

The focused post-fix run without the diagnostic wrapper passed **56/56 across 15 classes**,
zero failures/errors/skips, and **10/10 screenshots** in 4m40s:
`premium-phase-b-host-isolation-focused.log`. No baselines were changed for this cache fix.

## Final gate follow-up — 2026-09-14

The full run completed **394 tests, one failure, no worker exits** in 11m15s. The retained log
is `premium-phase-b-final-host-isolated-gate.log`. Its only failure is the Compressor capture:
without real SDK application startup, the external adaptive ad view reserved a different empty
height. The inspected current comparison shows identical Compressor content above that slot.
No Compressor/Ads source or baseline is changed to accommodate a host SDK sizing artifact.

The workflow screenshot now explicitly uses a test-only external banner boundary with an empty
slot. This does NOT verify real Google ad sizing/delivery. A separate lifecycle test uses a
nonzero slot and checks that the real BannerAdView composable configures its unit/size, requests
once, and destroys its view on removal. The shadow applies only to these two test classes;
it does not shadow AlphaPics production code or change shipped Ads behavior. Standard image
comparison assertions/thresholds remain intact. Actual adaptive ads remain device-only validation.

The first new fixture compile exposed a static reset-name collision with ShadowViewGroup;
renamed only the reset hook. `premium-phase-b-ad-boundary-focused.log` retains that failure.
The retry **passed 3/3 tests and 7/7 unchanged captures in 2m59s**:
`premium-phase-b-ad-boundary-focused-retry.log`.

Packaging separation was checked in the main merged manifest: production MyApplication,
MobileAdsInitProvider and MlKitInitProvider remain present; identity remains
com.aistudio.imagecompressor.qvzkw, versionName 25.0, versionCode 25. Production MyApplication,
Home and source manifest hashes match the pre-recovery snapshot exactly. ADB is still empty.

## Acceptance — GREEN, 2026-09-14

The complete standard six-task gate passed in **12m48s**:
`premium-phase-b-final-acceptance-gate.log`. **395 tests / 88 classes, zero failures/errors/skips;
85/85 screenshots unchanged; lint 0 errors / 97 warnings; app compilation, debug assembly and
Android-test compilation passed.** No diagnostic init, excludes, assertion relaxation or golden
recording was used. Scan of test XML found no uncaught-thread, recycled-bitmap or OOM signatures.
Warnings are dependency/version, SharedPreferences/style, unused-resource and icon-size advice;
no unrelated dependency upgrades or production refactors were made to clear them.

The XML, screenshot summary, lint XML and output metadata are archived in
`phase-b-verified-2026-09-14/`. Original-resolution seven-category parity, history, cancellation,
manual 2D/beauty/makeup processing and the 80-Favorites regression are part of this passing suite.
The precision feature gaps in the capability ledger remain explicit; GREEN does not invent those
features. Phase C may now begin. Physical phone appearance, real Ads/ML Kit behavior and touch
performance still require device verification.
