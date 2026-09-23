# PROJECT_STATE.md — AlphaPics AI Development Continuity

> This file is development-continuity information only. It is NOT application logic.
> No secrets, API keys, or signing credentials are stored here.
> Update after every major successful implementation checkpoint so another AI coding
> model can continue without chat history.

Last updated: 2026-09-23
Last updated by: Codex — Home/navigation performance focused verification GREEN

## CURRENT VERIFIED — Home/navigation performance focused gate GREEN (2026-09-23)

Continued clean `design/premium-black-ui` at `b6cf4d0048273de7e97c3dd380b5fdf6bd226727`.
Removed successful-thumbnail snapshot writes, reused derived collections and added lazy
content identities. Global navigation now composes one destination at a time. Branding
hands off on frames instead of a 560ms timer; optional ads initialize/preload once after UI
readiness. Required token startup, ad rules, all Product IA/routes, engines and assets remain.

Focused result: **70/70 tests**, 12 classes, zero failures/errors/skips; **15/15 strict
captures unchanged**; `:app:compileDebugKotlin` PASS. No references/tolerances changed.
Evidence and exact next step: `docs/testing/home-navigation-performance.md` and
`docs/testing/home-performance-focused-final.log` (1m51s).

No phone attached: **PHYSICAL DEVICE VERIFICATION REQUIRED**. No physical smoothness claim.
Commit/push this branch, then STOP. No full regression, lint, APK or main merge in this phase.
Next authorized work: baseline/candidate device profiling, then the full finalization gate
and fresh APK. Existing APK details below are historical.

## Historical verified — Product IA COMPLETE (2026-09-23)

Resumed `design/premium-black-ui` at clean `de0be365b3cbdf096939ebc2cf4d7b38c7fea2b8`.
The remaining strict AI Filters capture differed only in cached thumbnail sampling after
earlier grid tests. A test-only Coil memory-cache reset fixes that cross-test dependency;
all actual navigation, selection/restoration, card dispatch and utility assertions remain.
No production code, screenshot references or comparison tolerances changed in this closure.

Final filtered gate: **90/90 tests**, 10 classes, zero failures/errors/skips;
**44/44 strict Roborazzi captures unchanged**, including all 42 accepted Product IA references;
`:app:compileDebugKotlin` PASS. Evidence: `docs/testing/product-ia-focused-verified.log`
(1m58s), `docs/testing/product-ia-compile-final.log` and the Product IA acceptance document.

Task COMPLETE; commit/push only to `design/premium-black-ui`, then STOP. **DO NOT MERGE MAIN**.
No full repository suite, lint, APK or physical-device verification was run for this ticket.
Existing APK details below are historical and do not represent this Product IA checkpoint.

## Historical verified — AI-template routing/detail focused gate GREEN (2026-09-22)

Continued `design/premium-black-ui` from saved WIP `6bef2b8`. The latest implementation
ticket limits this run to the AI/local execution boundary and dedicated template detail.
AI cards now open `AiTemplateDetail(templateId)` before photo selection; they cannot enter
the Filters route. Only the genuine Natural color card uses the existing picker/Filters
flow. Home/Looks/Portrait/Tools names and layouts remain; no Home redesign was performed.

Detail includes a fitted sample, outcome/guidance, one/two photo slots, selected-photo
preview, Back and unavailable/loading/error states. Generate and Pro Generate are disabled
with honest coming-soon copy. Availability is rechecked before gateway invocation; no ad,
token, purchase, upload, local fallback or fabricated generation is performed. Production
gateway remains unavailable. Protected engines, app identity/version, launcher, 29 curated
assets and mapping are unchanged by this continuation.

`docs/testing/ai-template-focused-final.log`: **41/41 focused tests**, seven classes,
**0 failures/errors/skips**, **12/12 strict screenshot checks**, `compileDebugKotlin` passed.
BUILD SUCCESSFUL in **1m32s**. Eleven changed/new captures were reviewed individually;
the unchanged launch reference was not replaced. See `docs/testing/ai-template-focused-verification.md`
and `docs/design/ai-template-execution.md`. Native host decode-interruption output is
preserved in logs; these tests do not certify physical-device behavior.

This ticket ends with one focused commit/push to `design/premium-black-ui`; **DO NOT MERGE
MAIN**. No full suite, lint, Android-test compile or APK build was run, as explicitly
instructed. The APK below is historical and DOES NOT contain this routing fix. Next separate
task: full regression/screenshot gate (review any remaining Home caption references rather
than recording blindly), fresh APK and physical-device picker/navigation retest. Do not
start backend, billing, credits, performance work or another design phase automatically.

## Historical verified — premium-black automated gate GREEN (2026-09-21)

Branch `design/premium-black-ui`, continuing saved WIP `556317c`; verified main `e976c01`
is unchanged. Do not repeat the 29-image review/mapping/optimization or prior phases.
The curated assets and mapping are preserved exactly. All requested consumer Local wording
is rewritten without renaming stable internal identifiers. Symbol-only vector launcher,
AlphaPics launcher label and AlphaPics AI in-app branding are in place. Protected engine
diffs are consumer-message changes only, not behavior changes.

Focused redesign/navigation/resource verification: **38/38 passed**, nine classes,
zero failures/errors/skips (`docs/testing/premium-black-focused-3.log`, 4m25s).
The prior caption-clipping/branding fix was preserved. The full comparison completed:
433/433 tests, 97 classes, zero failures/errors/skips, 13m26s. All 76 changed and five new
captures were individually reviewed and accepted with exact reasons in
`docs/testing/premium-black-visual-acceptance.md`; 21 unchanged references were untouched.

FINAL strict gate: **433/433 tests**, **102/102 screenshots**, **0 failures/errors/skips**.
App compilation, Android-test compilation, lint and assembly all passed. Lint: **0 errors,
96 warnings**. `premium-black-final-gate.log`: BUILD SUCCESSFUL in **13m51s**.
Forced fresh `assembleDebug --rerun-tasks`: **39/39 tasks executed**, **1m52s**,
`premium-black-fresh-apk.log`. No further production/test-code changes were necessary.

FINAL NEW APK: `F:\ALPHAPICS AI PROJECT\app\build\outputs\apk\debug\app-debug.apk`
- Built **2026-09-21 20:27:59 +05:30**; **114724402 bytes**; **debug**.
- SHA-256: `82094F4D122275C126BA772C47C816983C1E2488972ECED890DF63E7FBFD5E47`.
- Packaged ID **com.aistudio.imagecompressor.qvzkw**, version **25.0 (25)** unchanged.
- APK v2 signature verified; same Android Debug certificate as verified main.
- Launcher **AlphaPics**, in-app **AlphaPics AI**; compiled adaptive/legacy resources valid.
- All 29 assets and mapping unchanged; packaged WebP payloads hash-identical. Protected
  engine behavior unchanged. Originals remain preserved and excluded from Git.

No unfinished automated verification remains. Commit/push the verified result on
`design/premium-black-ui`; **DO NOT MERGE MAIN**. Stop after handing off this fresh APK.
Do not use the historical APK below. No cloud/billing/backend/new audit work was started.

Evidence/design: `docs/testing/premium-black-verification.md`,
`docs/testing/premium-black-visual-acceptance.md`, `docs/design/premium-black-ui.md`.
ADB has no connected device: **PHYSICAL DEVICE VERIFICATION REQUIRED** before release readiness.

## Previous verified main checkpoint (historical; premium-black work supersedes its handoff)

## CURRENT VERIFIED — final Discovery/Home GREEN (2026-09-21)

Completed the remaining verification from `wip/final-discovery-recovery` checkpoint `382f51f`.
No production source changes were needed in this final continuation. A–D remain complete;
the separate audit PDF's new P0/P1/P2 work was NOT started and is NOT authorized by this handoff.

- Focused discovery/Home: 20/20 passed; final restored-state discovery rerun: 7/7 passed.
- Full gate: **426/426 tests**, 95 classes, **0 failures/errors/skips**, **97/97 screenshots**.
- `compileDebugKotlin`, `verifyRoborazziDebug`, `lintDebug`, `assembleDebug` and
  `compileDebugAndroidTestKotlin` passed. Lint: **0 errors, 100 warnings**.
- `docs/testing/final-discovery-full-gate-2.log`: BUILD SUCCESSFUL, 11m48s.
- Forced fresh `assembleDebug --rerun-tasks`: BUILD SUCCESSFUL, 1m51s, all 39 tasks executed.
- Only the already-diagnosed Portrait reference was corrected after individual visual review:
  its old native tab ripple is absent in the restored idle capture. Assertions/thresholds and
  production animations were not weakened; no other baseline changed in this continuation.

Final APK: `F:\ALPHAPICS AI PROJECT\app\build\outputs\apk\debug\app-debug.apk`
Size: **113919064 bytes**. Version **25.0 (25)**, **debug**.
SHA-256: `00E435488D194ED10FFFC8C0BE1A69938EA7A976A5B0E17CD6D5F0CF97135998`.
Packaged ID: `com.aistudio.imagecompressor.qvzkw`; APK v2 debug signature verified.
Detailed evidence/limitations: `docs/testing/final-discovery-verification.md` and
`docs/testing/final-discovery-visual-acceptance.md`.

No unfinished automated verification remains for this task. This is the final verified
handoff checkpoint; STOP here. Do not start audits or repeat the completed implementation.
**PHYSICAL DEVICE VERIFICATION REQUIRED**: ADB lists no device. Phone interaction, picker,
back/navigation, export/share and release-service behavior are not certified by host tests.

## Historical completed checkpoints (do not repeat implementation)

## CURRENT VERIFIED — A / B / C / D GREEN (2026-09-15)

Phase D full gate `docs/testing/premium-phase-d-full-gate.log`: BUILD SUCCESSFUL 15m27s.
413/413 tests, 91 classes, zero failures/errors/skips; 92/92 screenshots unchanged;
lint 0 errors / 99 warnings; app compilation, debug assembly and Android-test compilation passed.
Evidence: `docs/testing/phase-d-verified-2026-09-15/`. Five exact Home references individually
accepted after three visual iterations. No protected-system regression found.
FIRST unfinished: final UpFoto-inspired launch/discovery stage, design before code, following
the final continuation TXT. Preserve all A–D work. Do not restore Home marketing/ad or Video.
The just-built Phase D APK is intermediate, not final roadmap handoff. ADB empty on Sep 15:
PHYSICAL DEVICE VERIFICATION REQUIRED.

## Phase D verification history (complete; do not repeat)

Resume the running `docs/testing/premium-phase-d-full-gate.log` six-task gate.
Focused Home/navigation passed 7/7 (`premium-phase-d-final-visual-review.log`, 1m58s).
Phase D original photo-first Home, real tool routes, original demo asset and honest local/cloud
catalog copy implemented. Phase C and all prior green work preserved. No Home marketing/ad return.
Iteration 1 identified oversized landscape media; fixed with a bounded media/action row.
1.5× font test exposed Settings shrinkage; repaired header width allocation. Individual image
review then found Camera/Background word breaks; large text now gets full-width primary actions
and two-column quick tools. Do not redo these changes or mass-update screenshots.
All final five intentional Home captures were individually inspected and exactly accepted.
Five protected workflow screenshots were unchanged. Do not repeat the visual acceptance.
FIRST unfinished: finish the full six-task D gate and document GREEN. Only then begin the
final UpFoto experience. The full isolated suite was still advancing without reported failures
at 08:42 IST on Sep 15; no concurrent Gradle invocation or production change during this gate.
Design/acceptance: `docs/design/premium-upgrade-phase-d.md`,
`docs/testing/premium-phase-d-visual-acceptance.md`. No final APK handoff yet.

## CURRENT — Premium Phase C GREEN (2026-09-14)

Full six-task gate: `docs/testing/premium-phase-c-full-gate.log`, **BUILD SUCCESSFUL 14m52s**.
**408/408 tests, 90 classes, zero failures/errors/skips; 89/89 screenshots unchanged;
lint 0 errors / 99 warnings; app compilation, debug assembly and Android-test compilation passed.**
Evidence archived in `docs/testing/phase-c-verified-2026-09-14/`.
32 exact Phase C images individually reviewed before acceptance; all unrelated references preserved.
Background formats/50 colors/photo blur, original-resolution parity, history/cancellation,
black utility/Collage/Product surfaces and removed Video entries are verified.

FIRST unfinished step: Phase D design-before-code, premium Home/discoverability/adaptive polish,
then focused/visual/full gate. Only AFTER D GREEN start final UpFoto discovery/launch experience.
No A/B/C reimplementation. No removed Home banner/ad. Protected production systems preserved.
Phase C intermediate APK (NOT final roadmap handoff): 111,761,455 bytes,
SHA-256 `9C938512474936A25296DCD8EC81303215942A58A5B0FC1CE8F23AEE22B6D505`,
appId com.aistudio.imagecompressor.qvzkw, version 25.0/25, debug, assembled 21:25 IST.
ADB empty: **PHYSICAL DEVICE VERIFICATION REQUIRED**.

## Phase B/C recovery history (completed)

The full standard six-task gate PASSED in **12m48s**:
`docs/testing/premium-phase-b-final-acceptance-gate.log`.
**395/395 tests, 88 classes, zero failures/errors/skips; 85/85 screenshots unchanged;
lint 0 errors / 97 warnings; compileDebugKotlin, assembleDebug and
compileDebugAndroidTestKotlin passed.** No screenshot references changed in the final recovery.
Archived XML/visual summary/lint/metadata: `docs/testing/phase-b-verified-2026-09-14/`.

FIRST unfinished step: complete the running Phase C full six-task acceptance gate:
`docs/testing/premium-phase-c-full-gate.log`. Latest focused run finished successfully:
61/61 tests (`premium-phase-c-acceptance-review.log`, 6m56s). All 32 intentional changed/new
Phase C images were individually reviewed and explicitly accepted in
`docs/testing/premium-phase-c-visual-acceptance.md`; only those exact actuals copied to references.
No mass recording, exclusions, assertion weakening or screenshot threshold changes.
The background-photo loader's bounds-only decode bug was fixed and strict original-size pixel
parity now passes. Narrow/landscape utility and compact background/Collage controls reviewed.
The Product Design audit/native blueprint is in `docs/design/premium-upgrade-phase-c.md`.
Background now has a shared owned-output renderer: ten expanding formats, filtered photo fill,
bounded background-only blur, 50 named swatches and compact contextual controls. Source-coordinate
preview guides temporarily omit canvas padding without altering the document/export.
Initial Background/Export focused run passed (`premium-phase-c-background-focused.log`);
new UI/export parity tests pass; the whole-repository gate remains in progress.
Collage/Resize/Convert/Info/Product have opted into black studio surfaces/thin controls and bounded
inspectors. Only the explicit Local Video entry is removed from Home; no Home redesign yet.
DO NOT mark C GREEN until the acceptance/full gate and individual screenshot reviews finish.
Follow Aap look design.txt and Aadvanced prompt.txt; then D; only after A–D GREEN, final UpFoto
experience. Do not repeat A/B or restore the Home banner/ad. No D/final UpFoto changes yet.

Intermediate Phase B debug APK (NOT the final roadmap handoff): 112,281,462 bytes,
SHA-256 `141CB377B279B30945A39C5FD469F23A0009CB859B617F5B902EE4E2D68070FB`,
version 25.0/25, applicationId com.aistudio.imagecompressor.qvzkw.
ADB empty: **PHYSICAL DEVICE VERIFICATION REQUIRED**.

### Phase B recovery history (completed; do not repeat)

Phase A remains GREEN below; do not repeat it. Read both `Aadvanced prompt.txt` and
`Aap look design.txt` completely. The latter explicitly preserves A and resumes B.

- Preserved existing MagicPath mobile editor concept (project 448080161804550144), P0/Phase1/A.
- 340 new native filter recipes / 34 families passed distinction + zero-strength tests.
  Native lazy family/thumbnail browser now uses real rendered 96px thumbnails, bounded 48-frame
  cache, preserves classic IDs/custom looks/favorites and one-tap/one-drag history.
- Added manual 2D FaceReshape (10 controls), five regional beauty controls, 50 makeup recipes,
  five foundation tones, 12 blush placements, 53 lip swatches, contour/highlight foundation.
  All run in the existing preview/export portrait stage. Precision/3D gaps are explicitly listed
  in `docs/design/premium-capability-ledger.md`; no fake working controls.
- Individually reviewed/accepted eleven exact filter/portrait captures before the interruption;
  guide confined to Frame, full-width selected Frame slider, numeric 2D strength. Preserve them.
- The interrupted full gate FINISHED RED: 389 tests, 24 failures (`premium-phase-b-full-gate.log`).
  Isolated Background/Batch/slider checks passed; History fixture needed a lazy-library scroll
  to its unchanged Warm ID. New filter fixture now awaits all visible thumbnails and the
  latest processed photo; only its exact corrected capture was re-approved. No mass baselines.
- Recovery found/fixed a real Makeup zero-master trap: individual controls bake effective gains
  without re-enabling the rest of a disabled look. Seven model/UI/original-resolution export
  checks passed (`premium-phase-b-export-makeup.log`), including all seven Phase B categories.
- Thumbnail cancellation-return ownership now has explicit finally cleanup. Hoisted portrait
  neutrality checks out of pixel loops; no Phase A processing/gesture policy change.
- Mixed native/legacy worker exited 10 again; failure retained, not counted as passing.
  Gradle now isolates each test class in a fresh 2 GB worker (one at a time); no skipped tests
  or relaxed assertions. This contains host-native/static state; precise upstream cause unknown.
- Preserved focused acceptance **41/41**, Collage **7/7** and all six Collage captures verified.
  The later full isolated gate finished RED (multiple exit-10 workers); no green claim.
- The saved diagnostic completed: Ads initialization from MyApplication outlived a Robolectric
  sandbox, then registerReceiver hit a null ActivityThread. The production uncaught handler
  initiated exit 10; the next sandbox failed during temporary-directory creation. See
  `premium-phase-b-worker-diagnostic.log`. This is evidence of a host lifecycle race, not OOM.
- Test-only application startup now preserves real token initialization without launching the
  real Ads network runtime or installing the production process-exit handler in Gradle. Neither
  shipped Application/manifest nor any Ads/Token code is modified by this isolation.
- Host isolation and >48 Favorites thumbnail regression are now verified: **56/56 focused
  tests (15 classes), 10/10 screenshots**, zero failures/errors/skips, no diagnostic wrapper.
  Favorites now request their visible window and neighbors, retaining the 48-frame cache bound.
- The next full gate completed **393/394 passing**, with no worker reset. The single failure
  was Compressor's external SDK ad-slot size in the host screenshot after startup isolation.
  `premium-phase-b-final-host-isolated-gate.log` is retained. Do not mark this gate green.
- The external ad boundary is now verified: **3/3 tests, 7/7 workflow captures unchanged**
  (`premium-phase-b-ad-boundary-focused-retry.log`). Production Ads/Compressor and baselines are
  unchanged. A new lifecycle test checks nonzero slot, request, configuration and disposal.
- The final six-task gate passed as recorded above. Do not redo completed fixes.
  Main merged manifest still uses MyApplication, Ads/ML Kit providers, applicationId
  com.aistudio.imagecompressor.qvzkw and version 25.0/25; test startup is not shipped.
- No Phase C/D production changes yet. No Home change in this continuation.

## Verified — Premium upgrade Phase A GREEN (2026-09-08)

Authority: `C:/Users/USER/Downloads/Aadvanced prompt.txt`; current continuation explicitly
orders A → B → C → D. Preserve all dirty Phase 1/P0 work. No Home changes in Phase A.

- Histogram UI/background analysis removed; HSL lookup optimized, stronger HSL/Grade,
  full-width selected parameter and compact selectors, short-screen Grade clipping fixed.
- Remaining zoom-overlay failure isolated to frozen test-clock input delivery. Corrected
  test keeps real zoom, exact numeric feedback, 600ms visibility/900ms expiry and preserved
  viewport assertions. No production zoom/crop changes made to satisfy it.
- Shared Batch/Product/Collage/Resize drag preview starvation reproduced and fixed: live
  coalescing while dragging, strict new epoch on release. Published bitmap ownership preserved.
- Focused gate: **236/236**, 45 classes. Color/visual comparison: **66/66** checks.
- Full gate `docs/testing/premium-phase-a-full-gate.log`: **377/377 tests**, 80 classes,
  no failures/errors/skips; **81/81 Roborazzi unchanged**, **lint 0 errors / 91 warnings**;
  compileDebugKotlin, assembleDebug, compileDebugAndroidTestKotlin all passed (2m27s).
- Individually accepted 9 modified / 2 new editor captures. Histogram golden archived in
  `docs/testing/phase-a-baseline-archive`; no mass recording. Home/other captures verify unchanged.
- Evidence: `docs/testing/premium-phase-a-verification.md` and
  `docs/testing/premium-phase-a-visual-acceptance.md`. Isolated host HSL p95 41.450ms,
  Grade 33.221ms at 768×512; these are NOT physical interaction timings.
- Phase A intermediate APK assembled 2026-09-08 19:54:27 +05:30, 111,714,352 bytes.
  Not the final premium-upgrade handoff; B–D and a final fresh APK remain.
- ADB empty. **PHYSICAL DEVICE VERIFICATION REQUIRED**.
- MagicPath tools became available in this continuation; auth/read-only discovery succeeds.
  Use it for Phase B+ mobile concepts only, not as a runtime dependency.

FIRST unfinished step: Phase B filter/portrait foundation design and implementation.
Do NOT repeat Phase A or Phase 1 green gates unless subsequent changes require regression testing.

## Historical — Editor UX Phase 1 automated gate and fresh APK GREEN

Latest user order: finish ONLY Phase 1 handoff. Do NOT start Phase 2 or redesign Home.
Both uploaded master TXT files were read completely:
`D:/ALPHAPICS_FREE_FIRST_PREMIUM_DESIGN_MASTER (1).txt` and
`C:/Users/USER/Downloads/Untitled document (3).txt`. Design-before-code audit/spec:
`docs/design/editor-ux-phase1.md`. Existing dirty tree preserved; no reset/revert/Undo.

- Captured/inspected current Adjust/Crop before edits; no initial regressions. ADB empty.
- Reproduced crop fractional zoom-out crash in deterministic 10,000-step coverage test:
  float rounding inverted coerceIn range. Fixed exact bounds; focused crop/zoom/queue 19 tests
  passed after the fix. Added local Crop Back ownership; viewport 40–3500%, instant zoom label.
- Current edits: 512px complex / 768px light CPU live raster (not old 160px), high-quality cached
  spatial image retained for GPU tone drags; conflated single-consumer live mode prevents render
  starvation. Strict cancellation/revision default remains for refinement/other studios.
  Removed 70ms settled delay. Sharp-cache Compose regression passed in isolation.
- Black compact editor, uncapped canvas, collapsible inspector, scoped thin sliders, compact rail
  implemented; NO Home/brand/banner changes in Phase 1. All 47 editor visual approvals are
  individually documented in `docs/testing/editor-ux-visual-acceptance.md` (43 updated, 4 new).
- Editor-only PDF save/share implementation added. Shared raster enum unchanged. Native PdfDocument
  is not supported in installed Robolectric shadows (native handle 0 / document-is-closed before
  first page); implementation uses a cancellable, row-streamed lossless RGB PDF writer. Actual
  production PDF passed independent strict parsing and pixel validation; cleanup/share tests passed.
- Full required gate PASSED: compileDebugKotlin, testDebugUnitTest **365/365** (76 classes,
  zero failures/errors/skips), verifyRoborazziDebug **80/80**, lintDebug **0 errors / 91 warnings**,
  assembleDebug and compileDebugAndroidTestKotlin. Log: `docs/testing/editor-ux-verify-final.log`.
- Follow-up focused editor suite WITHOUT diagnostic init: **186/186** (31 classes,
  zero failures/errors/skips), BUILD SUCCESSFUL in 51s. Log: `editor-ux-focused-final.log`.
- Forced latest-code rebuild completed 2026-09-07 21:52:55 +05:30 with
  `--no-build-cache --rerun-tasks :app:assembleDebug`: **39/39 tasks executed**, SUCCESS in 1m39s.
  Inspected after interruption on 2026-09-08; no app source/build configuration newer than APK.
  No completed verification or build was repeated unnecessarily during handoff.
- Earlier code-10 mixed-worker exits did not recur in the successful final full/focused runs.
  Existing MyApplication exception handler explains the exit code, not its earlier trigger.
  Trigger remains unknown; no tests were skipped or production crash handling changed to hide it.
- Host-only CPU512 renderer samples and limitations are in
  `docs/testing/editor-ux-phase1-verification.md`; no physical zero-lag claim.

### Final Editor UX Phase 1 debug APK — verified 2026-09-08

- Path: `C:/Users/USER/Downloads/ALPHAPICS AI PROJECT/app/build/outputs/apk/debug/app-debug.apk`
- Filename: `app-debug.apk`; size: **111,578,874 bytes**.
- SHA-256: `E20E4C21B15293C64CB0FF6A4561B08B5F7D56100A5B64046FBB16858EA7DD11`
- Packaged applicationId: `com.aistudio.imagecompressor.qvzkw`.
- Packaged versionName: **25.0**; versionCode: **25**; build type: **debug** (debuggable).
- Packaged minSdk 24 / targetSdk 36. Manifest checked using aapt, not only source configuration.
- APK signature verified: v2, one Android Debug RSA-2048 signer. Certificate SHA-256:
  `7715c1e6a0d5cccd16a770472fe5bc3128ade73a4cdc19f64b34dd302b1d0f1e`.
- ADB on 2026-09-08: no attached devices. **PHYSICAL DEVICE VERIFICATION REQUIRED**.
- **ALPHAPICS EDITOR UX FIX TEST APK READY**. Stop here; next action is user phone testing.
  Do not start Phase 2/Home redesign without the user's next instruction.
- All P0 APKs below are HISTORICAL and must not replace this handoff artifact.

## Historical P0 checkpoint — final automated gate GREEN

- Authoritative continuation: `C:/Users/USER/Downloads/next update Alphapics.txt`, read completely.
- Final gate on 2026-09-07: compileDebugKotlin, **347/347 tests** (0 failures/errors/skips),
  verifyRoborazziDebug (**76/76 unchanged**), lintDebug (**0 errors, 91 warnings**), assembleDebug,
  compileDebugAndroidTestKotlin. Focused editor/video suite: **186/186** passed.
- Follow-up completed: slider cancellation/inspector disposal, export-tap guards, preview error
  recovery, watermark and long-stroke history, Home's real Photo/Video routes, Local Video
  crop/speed/typing history, live music gain, paused player visibility, transport/effect separation,
  encoder cancellation-before-cleanup, cancellable output transfer and export settings snapshots.
- Home's existing scoped compact hero and immediate Edit Photo/Edit Video entries are retained.
  Only greeting/home_tools baselines were accepted in this continuation after individual review;
  all other baseline hashes were unchanged. Earlier crop/editor approvals are preserved.
- ADB check on 2026-09-07 found no device. **PHYSICAL DEVICE PERFORMANCE VERIFICATION REQUIRED**.
  No claim of physical zero lag, codec playback, audio sync, memory stability or GPU acceptance.
- NEXT: user phone acceptance using the fresh APK below. Do not start new roadmap, Fusion or
  cloud work. Do not use the intermediate/pre-P0 APKs listed historically.

### Final P0 debug APK — verified 2026-09-07

- Path: `C:/Users/USER/Downloads/ALPHAPICS AI PROJECT/app/build/outputs/apk/debug/app-debug.apk`
- Filename: `app-debug.apk`; **111,546,018 bytes**.
- SHA-256: `3A2820CCEF8534902677418B09AD68379C1BAFB1473CFFDCAB9D351BCBC717F5`
- Packaged versionName **25.0**, versionCode **25**, build type **debug**, debuggable.
- Packaged applicationId `com.aistudio.imagecompressor.qvzkw`, min SDK 24, target SDK 36.
- Fresh build completed at **2026-09-07 08:01:05 +05:30** using
  `--no-build-cache --rerun-tasks :app:assembleDebug`: **39 tasks executed**, BUILD SUCCESSFUL.
  No clean/reset/revert was used. APK Signature Scheme v2 verification passed (one signer).
- Contains latest P0 slider/preview, direct manipulation, crop, export, Local Video and Home
  changes. Documents were finalized after the build; no production source changed afterward.
- Standard full gate was also rechecked without diagnostic logging (successful, current inputs
  up-to-date). Latest executed full suite remains 347/347 with all 76 screenshots unchanged.
- Build warnings remain: existing SDK metadata-tool mismatch, missing optional Google Services
  configuration under the project's WARN policy, and deprecated APIs. No signing/config change.

**ALPHAPICS P0 INTERACTION TEST APK READY** — physical device performance verification required.

### Recovered checkpoint history (superseded by the final gate above)

- Recovery gate completed on 2026-09-06: compileDebugKotlin, all 335 unit/Compose tests,
  verifyRoborazziDebug (76/76), lintDebug, assembleDebug and compileDebugAndroidTestKotlin.
- The single crop timeout was an obsolete processed-frame expectation, not a crop-engine defect.
  Individually inspected intentional baseline changes are listed in `docs/testing/p0-visual-qa.md`.
  Grid selection, neutral color-cube bypass and small-source preview resampling regressions were
  fixed rather than hidden by recording. Protected screens matched.
- The follow-up interaction/video audit and scoped Home entry work were subsequently completed
  and verified by the final gate above.
- The intermediate APK is not the final handoff. Physical-device performance remains unverified.

- Authoritative order: `D:/Untitled document (2).txt` (P0 interaction/performance).
- Phases 13–18 and the 2026-09-04 final Local Device Studio gate below remain completed.
  Their test counts/APK describe the **pre-P0** tree, not the current uncommitted changes.
- Recovered all interrupted edits without reset/revert. No Gradle/benchmark process was
  running at recovery. The existing APK predates these P0 changes and must not be handed off.
- Partial implementation present: adaptive cached preview source, AGSL color-cube preview,
  bounded CPU interactive fallback, direct crop/object/brush gesture owner, focal zoom,
  overlay selection/history normalization, cached curve LUTs, export bitmap ownership and
  cancellation checkpoints. The earlier P0 compile passed before the last export/model edits.
- Export cancellation UI, focal/direct gestures, cross-studio cached preview queues and
  instrumentation compilation are complete at this recovered gate. The 179-binding inventory
  exists in `INTERACTION_PERFORMANCE_MATRIX.md`; final acceptance notes still need updating.
- Eight P0 references were recorded only after individual comparison and documented intent.
  All other previously completed dirty references were preserved. Home's wide banner is absent.
- Physical-device performance is NOT verified. No device was attached at the prior ADB check.
  Do not claim zero lag or use historical host tests as physical acceptance evidence.

---

## 1. Project identity (DO NOT CHANGE)

- applicationId: `com.aistudio.imagecompressor.qvzkw` (Play Store identity — protected)
- versionCode: `25`
- versionName: `25.0`
- minSdk 24, targetSdk 36, compileSdk 36 (minor 1), JVM 11
- Gradle 9.3.1, Kotlin via Compose plugin, KSP, Roborazzi, Secrets plugin (`.env`)
- Visible branding: AlphaPics AI. Package identity stays production-compatible.
- Signing: release reads `KEYSTORE_PATH` / `STORE_PASSWORD` / `KEY_PASSWORD` env vars;
  debug uses default debug signing.
- Local build: `JAVA_HOME="C:\Program Files\Android\Android Studio\jbr" ./gradlew assembleDebug testDebugUnitTest`
  (`java` is NOT on the shell PATH; Android Studio JBR exists)

## 2. Current development phase

- COMPLETED: Phase 0 (current-state recovery, baseline build/tests verified green)
- COMPLETED: Phase 1 (foundation — AlphaPics Home, visual system, feature catalog, workspaces)
- COMPLETED: Phase 1.5 (premium motion, brand launch cinematic intro, press scale, stagger)
- COMPLETED: Phase 2 (scalable typed destination model + backstack + Crossfade navigation transitions)
- COMPLETED: Phase 3A, 3B, 3C (device photo editor engine, non-destructive EditorState, EditorSession undo/redo history, EditorColorEngine matrix computations, FilterPresetCatalog grading presets, real-time before/after comparison, full-resolution MediaStore export pipeline, format/quality controls, save & share)
- COMPLETED: Phase 4 (AI enhancement engine, on-device LocalAutoEnhancer histogram analysis & equalization, unsharp masking, dynamic tone mapping, interactive before/after comparison canvas with sliding split handle, honest cloud AI capability status)
- COMPLETED: Phase 5 (storage & cache cleanup management in Settings, studio preferences, complete test coverage with 62 passing tests)
- COMPLETED: Local Device Studio continuation audit (all requested tools accounted for in
  `LOCAL_TOOL_MATRIX.md`; UI-only and preview-only controls downgraded honestly)
- COMPLETED: Local Device Studio Light + Color (shared nonlinear pixel renderer for preview
  and export; Exposure, Brightness, Contrast, Highlights, Shadows, Whites, Blacks, Gamma,
  Saturation, adaptive Vibrance, Temperature, Tint, and manual White Balance)
- COMPLETED: Local Device Studio HSL + Curves (eight hue-family Hue/Saturation/Luminance
  controls; master RGB plus Red/Green/Blue curves; touch add/drag/double-tap delete/reset;
  monotone cubic LUT processing; preview/export parity; Apply-based undo/redo)
- COMPLETED: Local Device Studio Detail + Effects (Sharpen, Structure, Clarity, Texture,
  edge-protected Noise Reduction, Dehaze, Vignette, deterministic Grain, Fade, Gaussian,
  Focus, and Radial Blur with block-rendered original-resolution export)
- COMPLETED: Local Device Studio advanced color correction (RGB Color Mix, balanced shadow/
  highlight Split Toning, and independent shadows/midtones/highlights Color Grading)
- COMPLETED: Local Device Studio Transform + Perspective + Lens (free/preset/custom/social
  crops, rotation/flips, auto-filled Straighten, H/V perspective, crop grids, signed lens
  distortion, and H/V axial geometry with preview/export parity)
- COMPLETED: Local Device Studio Retouch + Brushes + Masks (Heal, Clone, Blemish, Red-eye,
  local Blur/Sharpen/Exposure/Brightness/Saturation/Temperature, brush size/feather/strength,
  mask view/erase/reset, and local stroke undo with preview/export parity)
- COMPLETED: Local Device Studio Text + Draw + Shapes + Overlays + Frames + Watermarks
  (editable text styling, freehand brush/eraser with local undo/redo, five vector shape types,
  three built-in vector stickers, border/frame presets, rounded transparent corners, and
  anchored text watermarks with preview/export parity)
- COMPLETED: Local Device Studio Histogram + Presets + Edit History (bounded live luminance/RGB
  preview analysis, expanded deterministic preset catalog, visible built-in/custom intensity,
  persistent favorites, 20 custom Light/Color/Filter looks, and 64 named session checkpoints
  with jump/branch/undo/redo/reset-all)
- COMPLETED: Local Device Studio Collage (2–6 photo grid and Freestyle layouts, per-photo
  pan/zoom/swap, frame drag, spacing/corners/border, solid/gradient/image backgrounds,
  six aspect ratios, text/vector stickers, 40-step document undo/redo, and original-source
  2K/3K/4K JPEG/PNG/WebP MediaStore export)
- COMPLETED: Local Device Studio Resize + Converter + Metadata (explicit width/height and
  percentage resize, aspect lock, long-edge presets, bounded multi-pass filtered resampling,
  JPEG/PNG/WebP conversion, remove/safe-preserve metadata policies, source image/EXIF info,
  40-step settings undo/redo, and original-source MediaStore export)
- COMPLETED: Local Device Studio Batch Studio (up to 20 photos; combined Resize, Convert,
  text Watermark, Logo, Padding/Alignment, and deterministic Preset pipeline; first-item
  preview; per-item progress/status and fault isolation; cancellation; 40-step settings
  undo/redo; MediaStore save and multi-share; protected Batch Compress remains the default)
- COMPLETED: Local Device Studio Portrait / Beauty (visible manual face guide; safe local Skin
  Smooth, Face Light, Face Tone, Eye Light, selective Teeth Light, manual oval Portrait Blur,
  real Blemish-brush handoff, preview/export parity, editor Undo/Redo, and no identity reshaping)
- COMPLETED: Phase 15 Local ML + Background (bundled offline face bounds/landmarks, explicit
  Portrait guide alignment, person-only segmentation, real transparent/solid/photo background
  composition, edge refinement, preview/export parity, PNG transparency, and honest failure states)
- COMPLETED: Editor Stabilization / Visual QA (single-consumer latest-state-wins
  `LatestEditorRenderPipeline` with monotonic revision guard; 768 px cached source preview;
  canvas-only `EditorViewportState` zoom/pan that never touches export; render params strip tool-only
  chrome; published UI frames released by reference rather than unsafe manual recycle; one cached
  source decode shared by the canvas/filter inspector — no Coil/native image-read warnings;
  histogram bounded to 65,536 samples on Adjust only; deterministic Undo/Redo grouping with generic
  Apply/Cancel removed; two authorized baseline re-records; full six-task gate green)
- COMPLETED: Phase 16 / LOCAL-M Selective Adjustments + Reusable Masks (reusable Brush,
  Radial, Linear, people-only Person, and people-inverse Background masks; masked Exposure,
  Contrast, Saturation, Temperature, Blur, and Sharpen; shared bounded preview/original-source
  export engine; one-gesture/one-drag history grouping; honest offline person analysis)
- COMPLETED: Phase 17 / LOCAL-N Product Studio (dedicated product workflow; crop, resize,
  ratio canvas, padding/alignment, logo, watermark, independent text, marketplace ratios,
  format conversion, presets, people-only background replacement, and max-20 batch formatting)
- COMPLETED: Phase 18 / LOCAL-O Local Video Studio (separate offline Media3/ExoPlayer
  architecture; trim, split, crop, rotate, aspect, speed, mute, audio extraction, music mix,
  text/image overlays, filters/color, original-source frame export, cancellable MediaStore output;
  honest crossfade and animated-GIF limitations)
- LOCAL DEVICE STUDIO ROADMAP EXHAUSTED: no Phase 19 / LOCAL-P exists in current repository docs.
- NEXT: physical-device verification of video decoder/encoder compatibility and editor feel.

## 3. What is COMPLETE (do not redo)

### Production compression zone (PROTECTED — do not rewrite)
- `com/example/compression/` — CompressionPolicy, CompressionSettings (+Controls),
  ImageCompressionProcessor (Target Size + Quality modes, outcome types)
- `com/example/imaging/ImageCompressionEngine.kt` — the compression engine
- `com/example/batch/` — BatchScreen, BatchCompressionViewModel, BatchImageProcessor,
  BatchModels, SmartInsights (20-photo batch)
- `com/example/history/` — CompressionHistoryDatabase (Room), HistoryScreen
- MainActivity `performCompression()` flow: validation → DailyTokenManager gate →
  background compress → history insert → save/share → token consume → interstitial.

### Ads / tokens (PROTECTED)
- `com/example/ads/` — AdConfig, BannerAdView, DailyTokenManager (24h cycle),
  InterstitialAdManager (after successful compression), RewardedAdManager (reward token)
- MyApplication: MobileAds init on background thread, interstitial+rewarded preload,
  crash-restart uncaught-exception handler.

### Navigation Foundation (Phase 2, complete)
- `ui/alphapics/navigation/AlphaPicsDestination.kt` — sealed interface `AlphaPicsDestination` (Home, Enhance, Editor, Collage, PhotoUtilities, Placeholder, Compressor, Batch, History, Settings)
- `AlphaPicsNavState` with complete backstack management (`navigateTo`, `pop`, `popToRoot`, `replace`, `canGoBack`)
- `MainActivity.kt` cleanly integrated with `Crossfade(targetState = navState.currentDestination, animationSpec = rememberAlphaPicsFadeSpec())`

### Device Photo Editor Engine (Phase 3A, 3B, 3C, complete)
- `com/example/editor/EditorModel.kt` — Non-destructive data structures (`LightAdjustments`, `ColorAdjustments`, `HslAdjustments`, `CurvesAdjustments`, `DetailAdjustments`, `TransformAdjustments`, `RetouchAdjustments`, `OverlayAdjustments`, `FilterAdjustment`, `EditorState`) and an 18-look `FilterPresetCatalog` including Natural, Portrait, Cinematic, Film, Street, Food, Travel, Landscape, Mono/B&W, Warm, and Cool.
- `com/example/editor/EditorColorEngine.kt` — Math and hardware-accelerated 4x5 `ColorMatrix` composite pipeline blending exposure, contrast, brightness, highlights, shadows, whites, blacks, saturation, vibrance, warmth, tint, and preset intensities.
- `com/example/editor/EditorSession.kt` — Non-destructive session manager tracking working state,
  committed state, bounded undo/redo stacks, before/after toggle, reset category/all actions,
  and a 64-entry named session timeline that preserves Original, supports jump/redo, and replaces
  an abandoned future branch when a new edit is committed.
- `com/example/editor/EditorHistogramEngine.kt` — Cooperative, bounded preview analysis for
  independent luminance/red/green/blue 256-bin histograms; maximum 262,144 samples and transparent
  pixels excluded.
- `com/example/editor/EditorPresetStore.kt` — Dedicated SharedPreferences persistence for favorite
  preset IDs and up to 20 named custom Light/Color/Filter looks. Custom intensity scales the whole
  captured look; corrupt storage falls back safely without touching Room/history persistence.
- `com/example/editor/EditorExportManager.kt` — Memory-safe full-resolution background rendering pipeline with EXIF orientation normalization, geometric transformations (rotation, flips, aspect crops), ColorMatrix filtering, MediaStore scoped storage export to `Pictures/AlphaPics AI/`, and share intent dispatcher.
- `com/example/editor/CurveEngine.kt` — Sanitized control-point editing and deterministic 256-entry monotone cubic Hermite LUTs for master RGB and per-channel curves.
- `com/example/editor/EditorPixelEngine.kt` + `EditorBitmapRenderer.kt` — Shared nonlinear Light, Color, HSL, Color Mix, Split Toning, Color Grading, filter, and curve renderer used by both bounded interactive previews and the original-resolution export path.
- `com/example/editor/EditorRetouchEngine.kt` — Bounded local replay engine for manual Heal,
  Clone, Blemish, Red-eye, local adjustments, feathering, and mask erasure.
- `com/example/editor/EditorOverlayEngine.kt` — Source-resolution transparent-layer replay for
  editable text, freehand drawing/eraser, shapes, built-in vector stickers, frames/rounded
  corners, and anchored text watermarks. Sticker transforms are applied to paths rather than
  shared canvas state.
- `ui/alphapics/editor/AlphaPicsEditorScreen.kt` — Complete studio UI: interactive canvas, instant
  hold-to-compare/toggle before-after, Adjust panels (Light, Color, HSL, Curves, Mix, Split, Grade,
  live Histogram), interactive curve graph, persistent favorites/custom Presets library with
  intensity, named Edit History workspace, Crop/Geometry/Lens controls, Detail/Effects, Retouch,
  six-mode creative overlay inspector, Undo/Redo buttons, and full-resolution Export bottom sheet
  with format (JPEG, PNG, WEBP) & quality selection. Rendered in-memory previews use Compose `Image`;
  URI/resource acquisition remains on Coil.

### Collage Studio (Local Device Studio Phase 11, complete)
- `com/example/collage/CollageModel.kt` — Immutable bounded document model, 2 Split/Stack,
  3 Feature/Rows, 4 Grid, 5 Mosaic, 6 Grid, and Freestyle layouts; normalized frame geometry,
  per-photo pan/zoom, six aspect ratios, canvas styling, and 2K/3K/4K output dimensions.
- `com/example/collage/CollageEngine.kt` — Deterministic compositor shared by bounded live preview
  and export. It uses cover-crop bitmap shaders, rounded slots, spacing, borders, solid/gradient/
  image backgrounds, and the proven `EditorOverlayEngine` for text and original vector stickers.
- `com/example/collage/CollageExportManager.kt` — Original-URI bounds/sample decoding, EXIF
  normalization, explicit memory failure, cancellation/progress, JPEG/PNG/WebP encoding, pending
  MediaStore-row cleanup, and save to `Pictures/AlphaPics AI/` at up to a 4096-pixel long edge.
- `ui/alphapics/collage/AlphaPicsCollageScreen.kt` — Photo-dominant Compose workspace with
  Photo Picker acquisition, layout/Freestyle panels, direct frame drag or photo pan/zoom,
  swap/reset, Canvas/Decorate/Export inspectors, 40-step whole-document undo/redo, and Save/Share.
  It is a typed `AlphaPicsDestination.Collage` reached from the existing empty Editor workspace;
  Home was not changed.
- Collage test coverage includes layout/state bounds, pixel composition, progress/cancellation
  checkpoints, export validation, successful 1024×1024 PNG MediaStore readback, navigation,
  undo/redo interaction, and six native Roborazzi states.

### Resize + Converter + Metadata (Local Device Studio Phase 12, complete)
- `com/example/photo/PhotoUtilityModel.kt` — Immutable Resize/Convert/Info state, explicit or
  percentage sizing, 1–8192-pixel and 64-megapixel safety limits, original/1080/2048/4096
  long-edge presets, aspect preservation, export format/quality, and metadata policy.
- `com/example/photo/PhotoResampler.kt` — Bounded high-quality multi-pass filtered resampling
  with exact output dimensions, alpha propagation, progress, and cooperative cancellation.
- `com/example/photo/PhotoMetadataReader.kt` — Bounds-only source inspection, EXIF orientation
  normalization for displayed dimensions, common safe EXIF fields, date, format/MIME, byte size,
  bounded transparency sampling, and color-space/config information. GPS coordinates are never
  displayed; only their presence is reported.
- `com/example/photo/PhotoUtilityEngine.kt` — Original-source resize/convert export to JPEG,
  PNG, or WebP; EXIF normalization; transparent JPEG flattening; default metadata removal;
  opt-in safe JPEG camera/date preservation with GPS omitted; MediaStore pending-row cleanup;
  progress, cancellation, and explicit memory/size errors.
- `ui/alphapics/photo/AlphaPicsPhotoUtilityScreen.kt` — Photo-dominant native Compose workspace
  with Resize/Convert/Info tabs, gallery/camera acquisition, dimension inputs, percentage slider,
  aspect lock, presets, format/quality and honest metadata policies, source info rows, contextual
  controls, 40-step settings undo/redo, save/share, progress, empty, and error states. Resize and
  Convert use typed `AlphaPicsDestination.PhotoUtilities` routes; Home was not changed.
- Phase 12 tests cover dimension and percentage math, safety limits, multi-pass exact dimensions,
  alpha preservation, metadata/EXIF inspection, PNG/WebP MediaStore readback, JPEG safe-preserve
  and explicit-removal policies, invalid policy rejection, navigation, Undo/Redo, device-URI
  preview/editor export/enhancement regressions, and five native Roborazzi states.

### Batch Studio (Local Device Studio Phase 13, complete)
- `com/example/batchstudio/BatchStudioModel.kt` — Immutable, bounded batch document and settings;
  maximum 20 photos; Resize, Convert, text Watermark, Logo, Padding/Alignment, and deterministic
  local Preset controls; per-item lifecycle/status; first-item preview state; and 40-step settings
  undo/redo.
- `com/example/batchstudio/BatchStudioEngine.kt` — Real combined per-photo local processing with
  EXIF normalization, sampled source/logo decode, bounded resize and output limits, alpha-safe
  PNG/WebP handling, opaque JPEG backing, deterministic presets, text/logo composition, canvas
  padding/alignment, MediaStore pending-row cleanup, and explicit cancellation/memory/format errors.
- `com/example/batchstudio/BatchStudioRunner.kt` and `BatchStudioViewModel.kt` — Sequential progress,
  per-item fault isolation, cancellation propagation, stale-selection inspection protection,
  first-item preview generation, saved-result retention, save/share state, and multi-share intent.
- `ui/alphapics/batchstudio/AlphaPicsBatchStudioScreen.kt` — Separate photo-dominant Compose
  workspace with compact horizontally scrolling tool rail, contextual inspector, Undo/Redo,
  dominant Process action, Photo Picker acquisition, result rail, save/share feedback, empty,
  processing, error, and completed states. It is reached from the protected Batch Compress top-bar
  `Studio` action; the existing Home Batch destination and Batch Compress behavior remain default.
- Phase 13 tests cover settings bounds/history, batch limit and state transitions, cancellation,
  per-item failure isolation, real engine output/alpha/format behavior, navigation, and seven
  native Roborazzi states. The protected Batch Compress screenshot changed only by the intentional
  `Studio` entry; its comparison was visually inspected before accepting the baseline.

### Portrait / Beauty (Local Device Studio Phase 14, complete)
- `com/example/editor/EditorPortraitEngine.kt` — Deterministic, alpha-preserving local renderer
  driven only by a visible bounded manual face ellipse. Edge/color-protected smoothing excludes
  derived eye/mouth regions; face light/tone are feathered; eye light is region-confined; teeth
  light requires neutral sufficiently luminous pixels; manual oval focus blur protects the face.
  Processing uses bounded row caching, progress, and cooperative cancellation, and never warps
  geometry or facial identity.
- `PortraitFrame` and `PortraitAdjustments` in `EditorModel.kt` are immutable, sanitized, and part
  of the non-destructive `EditorState`. `EditorSession.resetPortrait()` is category-isolated;
  Apply/Cancel, 64-step history, Undo/Redo, Reset all, and Before/After remain shared editor behavior.
- `EditorBitmapRenderer.applyAllInPlace()` now sequences global tone, spatial effects, and portrait
  finishing through one weighted progress contract. Both bounded preview and original-resolution
  MediaStore export call that same renderer before existing manual Retouch and Overlay replay.
- `AlphaPicsEditorScreen.kt` adds Portrait beside Retouch in the compact rail, a photo-dominant
  four-tab inspector (Frame, Skin, Features, Focus), a cyan/white non-exporting face/eye/smile guide,
  honest `Manual face guide · On device` and `no subject cutout` copy, and a real handoff to the
  existing Blemish brush. Only Portrait may use the 280 dp inspector maximum needed to keep all
  Frame controls and pinned Cancel/Apply visible; every other editor panel retains its dimensions.
- `Portrait Retouch` and manual `Retouch` catalog entries now carry honest `LOCAL` badges and route
  to real editor tools. Automatic detection, landmarks, segmentation, and subject cutout remain
  unclaimed and are deferred to LOCAL-L.
- Phase 14 test coverage includes model bounds, smoothing selectivity, face/eye/teeth masks, alpha,
  manual focus blur, progress/checkpoints, isolated reset and Undo, real full-resolution export,
  feature routing, Blemish handoff, and four native Roborazzi states using a generated test-only,
  license-safe portrait fixture.

### Local ML + Background (Phase 15, complete)
- `com/example/editor/LocalVisionProcessor.kt` defines bounded normalized face/landmark results,
  primary-face selection, a maximum-512-edge immutable person confidence mask, and the production
  `MlKitLocalVisionProcessor`. The production adapter uses the statically bundled ML Kit face
  detector and selfie segmenter, closes each client, and propagates coroutine cancellation.
- `com/example/editor/EditorBackgroundEngine.kt` is the shared pure compositor for preview and
  export. It bilinearly samples the bounded raw mask, applies smooth threshold/edge-softness
  refinement, preserves existing source alpha, explicitly enables bitmap alpha for transparent
  results, and composites solid or center-cropped replacement-photo backgrounds.
- `BackgroundMode`/`BackgroundAdjustments` are immutable, sanitized, and part of `EditorState`;
  `EditorSession.resetBackground()` is category-isolated and participates in the existing Apply,
  Cancel, Undo/Redo, Before/After, and named-history contracts.
- `EditorBitmapRenderer` analyzes a geometry-aligned bounded bitmap and renders Background after
  Retouch but before Overlays. `EditorExportManager` reruns person segmentation for full-resolution
  output, decodes replacement images with sampling and EXIF orientation, requires PNG for
  transparency before MediaStore mutation, and fails honestly when no reliable person is found.
- `AlphaPicsEditorScreen.kt` adds explicit `Analyze person`, Original/Transparent/Color/Photo
  result modes, a real checkerboard alpha preview, Photo Picker replacement, Cutout/Edge softness,
  and loading/no-person/error states. Portrait Frame adds explicit `Find face`; manual alignment
  remains available on every no-result/error path. Generic subject/object/animal segmentation,
  reusable selective masks, hair matting, and generative removal remain unclaimed.
- The selected libraries are bundled `com.google.mlkit:face-detection:16.1.7` and
  `com.google.mlkit:segmentation-selfie:16.0.0-beta6`. Generic ML Kit subject segmentation was not
  added because its model requires a Google Play services download, which does not meet this
  phase's offline-first contract. Physical-device accuracy, latency, and peak RAM remain release
  validation work; Robolectric does not execute the production native models.
- Phase 15 tests cover mask/model bounds, confidence sampling, transparent/solid/photo pixels,
  alpha enablement for opaque source bitmaps, primary-face selection, isolated Background reset and
  Undo, full-resolution transparent PNG export, invalid-format rejection before MediaStore work,
  and nine native Roborazzi states for analysis, loading, three result modes, edge refinement,
  no-person, error, and detected-face alignment.

### AI Enhancement & Local Processor Pipeline (Phase 4, complete)
- `com/example/enhance/EnhancementModel.kt` — Modes & catalog (Auto, Face, Unblur, Denoise, Restore, Color, Light, Detail, Upscale) and typed `EnhancementResult` structures.
- `com/example/enhance/LocalAutoEnhancer.kt` — Real-time histogram luminance analysis, dynamic auto-exposure mapping, contrast equalization, color vibrance boost, and 3x3 unsharp convolution kernel for edge sharpening.
- `com/example/enhance/EnhancementEngine.kt` — Full lifecycle processor with memory-safe decoding, EXIF correction, cache management, and MediaStore export to `Pictures/AlphaPics AI/`.
- `ui/alphapics/enhance/AlphaPicsEnhancementWorkspace.kt` — Studio workspace with interactive drag comparison handle, instant before/after toggle, live progress indicator, result metrics badge (dimensions/time), Save to Gallery, Share, and honest cloud AI status.

### Storage Management & Settings (Phase 5, complete)
- `com/example/util/AlphaPicsStorageManager.kt` — Safe cache size calculation and recursive temp file cleanup.
- `ui/alphapics/settings/AlphaPicsSettingsScreen.kt` — Storage management section with one-tap Clear Cache and toast feedback.

## 4. Build / test status (verified 2026-09-04)

- `testDebugUnitTest`: 294 tests completed across 57 suites, 0 failures, 0 errors, 0 skipped.
  (+22 tests / +5 suites over Phase 15 from stabilization; 19 preserved tests cover the existing
  Phase 16 selective-engine foundation, whose product UI has not started.)
- `verifyRoborazziDebug`: BUILD SUCCESSFUL. Every current editor baseline verifies byte-identically,
  including the two authorized stabilization re-records (`editor_history`, `editor_retouch_mask`).
  The protected Home baseline verifies unchanged and was not re-recorded. Unit-test output streams
  contain zero Coil interruption / recycled-bitmap / freed-native-image / image-read warnings.
- `assembleDebug`: BUILD SUCCESSFUL.
- `lintDebug`: BUILD SUCCESSFUL, 0 errors, 86 warnings.
- `compileDebugKotlin`: BUILD SUCCESSFUL.
- `compileDebugAndroidTestKotlin`: BUILD SUCCESSFUL.
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk` (102,492,190 bytes;
  SHA-256 `E76FEE9B080B63D0A1181D1F4CA9A22315527E3508023D47B883B607CDC0421E`). The ~73.6 MB of
  uncompressed native ML libraries across four ABIs is unchanged. This is not a Play-delivery
  split-size claim.

## 5. Gate log (append per phase)

- 2026-08-28 Phase 1.5 gate: assembleDebug + testDebugUnitTest (44 tests green).
- 2026-08-28 Phase 2 gate: assembleDebug + testDebugUnitTest (49 tests green) — Navigation refactored to `AlphaPicsDestination` + `Crossfade`.
- 2026-08-28 Phase 3A-3C gate: assembleDebug + testDebugUnitTest (59 tests green) + lintDebug — Device Photo Editor Engine, non-destructive session, undo/redo, color matrix engine, presets, and full-res export pipeline.
- 2026-08-28 Phase 4-5 gate: assembleDebug + testDebugUnitTest (62 tests green) + lintDebug — AI Enhancement Engine, on-device LocalAutoEnhancer, interactive before/after split canvas, and storage management.
- 2026-08-28 Local Device Studio audit gate: compileDebugKotlin + testDebugUnitTest
  (62 tests green) + verifyRoborazziDebug + lintDebug + assembleDebug +
  compileDebugAndroidTestKotlin. Added `LOCAL_TOOL_MATRIX.md` with every requested local
  photo/video capability and honest WORKING/PARTIAL/NOT IMPLEMENTED/UNSUPPORTED status.
  Confirmed the current export path still needs nonlinear tonal/color processing,
  true original-resolution handling, and a recycled-bitmap result fix before further tools.
- 2026-08-28 Local Device Studio Light + Color gate: added `EditorPixelEngine` and
  `EditorBitmapRenderer`; preview and export now share nonlinear tonal/color math, preserve
  alpha, and expose all eight tonal controls. Editor export no longer silently downsamples
  above 4096 px, records result dimensions before recycling, cleans failed MediaStore rows,
  and gives an explicit device-memory error instead of falling back to lower resolution.
  Gate: compileDebugKotlin + testDebugUnitTest (73 tests green) + verifyRoborazziDebug +
  lintDebug (0 errors) + assembleDebug + compileDebugAndroidTestKotlin.
- 2026-08-28 Local Device Studio HSL + Curves gate: added immutable eight-channel HSL
  state, weighted hue-family processing, master/R/G/B curves, sanitized touch point editing,
  smooth monotone cubic LUT interpolation, per-curve/category reset, and preview/export parity.
  Visual QA ran three editor states (Adjust, HSL, Curves): iteration 1 found the Luminance
  slider and curve graph below the pinned action row; iteration 2 compacted the HSL controls
  and curve plot; iteration 3 inset the curve plot so endpoint handles remain visible and
  touchable. Added and visually inspected `editor_hsl.png` and `editor_curves.png`; the Home
  source and Home baseline were not changed. Gate: testDebugUnitTest (85 tests green) +
  verifyRoborazziDebug + compileDebugKotlin + lintDebug (0 errors) + assembleDebug +
  compileDebugAndroidTestKotlin. The first combined verification attempt exposed only the
  known asynchronous Home-logo screenshot pixel variance; its comparison was inspected,
  the baseline was preserved, and the isolated fresh Roborazzi run passed. A separate combined
  retry hit a Gradle test-executor localhost socket reset; isolated no-configuration-cache
  gates then passed.
- 2026-08-28 Local Device Studio Detail + Effects gate: added `EffectAdjustments` and
  `EditorSpatialEngine`, with real local processing for six detail controls and six finish/
  blur effects. Preview and export share `EditorBitmapRenderer.applyAllInPlace`; spatial work
  reads bounded 32-row stripes from an immutable bitmap snapshot instead of allocating
  full-frame managed input/output arrays. Blur averages premultiplied alpha to prevent dark
  transparency halos, grain is deterministic, and export retains original dimensions.
  Visual QA iteration 1 found the third two-column control row below the pinned actions;
  iteration 2 changed both panels to two rows of three compact controls, keeping all tools,
  Reset, Cancel, and Apply visible while preserving canvas prominence. Added and inspected
  `editor_effects.png` and updated `editor_detail.png`; Home source/baseline remained untouched.
  Gate: testDebugUnitTest (100 tests green) + verifyRoborazziDebug + compileDebugKotlin +
  lintDebug (0 errors) + assembleDebug + compileDebugAndroidTestKotlin.
- 2026-08-28 Local Device Studio advanced color corrective gate: added real RGB channel
  mixing, balanced shadow/highlight split toning, and independent shadows/midtones/highlights
  color grading to the shared pixel render plan, with non-destructive state, category reset,
  Apply-based undo/redo, live preview, and original-resolution export parity. Gaussian blur was
  also upgraded from a uniform box average to normalized Gaussian weights and reverified.
  Visual QA added and inspected `editor_color_mix.png`, `editor_split_tone.png`, and
  `editor_color_grading.png`; the Adjust/HSL/Curves baselines were reconciled only for the new
  advanced tab rail. Reset, Cancel, and Apply remain pinned and the photo canvas remains dominant.
  Home source and baseline were not changed; the first full screenshot run's sole failure was
  inspected and confirmed as the known asynchronous Home-logo-only variance, and a fresh isolated
  run passed. One additional retry encountered a Gradle localhost test-executor socket reset before
  the successful isolated run. Gate: testDebugUnitTest (110 tests green) + verifyRoborazziDebug +
  compileDebugKotlin + lintDebug (0 errors, 63 warnings) + assembleDebug +
  compileDebugAndroidTestKotlin. APK: `app/build/outputs/apk/debug/app-debug.apk`.
- 2026-08-28 Local Device Studio Transform + Perspective + Lens gate: added immutable
  normalized free-crop state, preset/custom/social aspect ratios, crop-only off/thirds/fine
  grids, rotation/flips, ±15° auto-filled straighten, manual horizontal/vertical perspective,
  signed barrel/pincushion correction, and horizontal/vertical axial geometry. The shared
  `EditorGeometryEngine` now renders the same bounded preview and original-resolution export;
  its resampler uses a 24-row LRU cache instead of a second full-frame pixel array, performs
  premultiplied-alpha bilinear interpolation, reports progress, and exposes cooperative
  cancellation checkpoints. Crop guides are hidden outside the Crop workspace and never export.
  Visual QA iteration 1 inspected Crop, Geometry, and Lens and confirmed photo prominence,
  compact controls, touch targets, and pinned Reset/Cancel/Apply. Iteration 2 generated a
  deterministic active 4:5 thirds state after an interaction-state race was found in the first
  QA setup; `editor_crop.png`, `editor_crop_grid.png`, `editor_geometry.png`, and
  `editor_lens.png` were inspected and accepted. Home source/baseline remained untouched.
  Robolectric native graphics terminated the new engine-only warp test worker without an
  assertion, so engine bitmap contracts run under stable Robolectric shadow graphics while
  the existing native Roborazzi catalog remains green. Gate: testDebugUnitTest (123 tests green,
  0 skipped) + full verifyRoborazziDebug + compileDebugKotlin + lintDebug (0 errors,
  65 warnings) + assembleDebug + compileDebugAndroidTestKotlin. APK:
  `app/build/outputs/apk/debug/app-debug.apk`.
- 2026-08-28 Local Device Studio Retouch + Brushes + Masks gate: added bounded normalized
  `RetouchStroke` history and a deterministic `EditorRetouchEngine` shared by interactive
  preview and original-resolution export. Real local tools now include Heal, offset Clone,
  Blemish smoothing, red-dominance Red-eye correction, Blur, Sharpen, Exposure, Brightness,
  Saturation, Temperature, and baseline-restoring Erase Mask. Size, feather, strength, Clone
  X/Y source offsets, show/hide mask, clear/reset, and working-stroke undo are functional.
  Histories are bounded at 128 strokes × 512 points, replay uses a 20-row LRU sampler,
  premultiplied-alpha mixing, progress callbacks, and cancellation checkpoints. Healing is
  honestly a local neighboring-source blend, not content-aware or generative processing.
  Visual QA iteration 1 found Clone source controls pushing Cancel/Apply below the inspector
  and square mask caps. Iteration 2 pinned Cancel/Apply, made controls scroll independently,
  and added feathered round-cap masks. Added/inspected `editor_retouch_clone.png` and
  `editor_retouch_mask.png`, and updated `editor_retouch.png`; Home source/baseline remained
  untouched. Gate: testDebugUnitTest (134 tests green, 0 skipped) + full
  verifyRoborazziDebug + compileDebugKotlin + lintDebug (0 errors, 65 warnings) +
  assembleDebug + compileDebugAndroidTestKotlin. APK:
  `app/build/outputs/apk/debug/app-debug.apk`.
- 2026-08-29 Local Device Studio Text + Draw + Shapes + Overlays + Frames + Watermarks
  gate: added immutable bounded overlay models and `EditorOverlayEngine`, shared by bounded
  preview and the existing original-resolution export pipeline. Text supports add/latest-item
  edit, duplicate/delete/clear, size, regular/bold weight, left/center/right alignment, curated
  colors, opacity, rotation, scale, normalized position, letter/line spacing, backdrop, outline,
  and shadow. Drawing supports normalized canvas gestures, round brushes, color/opacity/size,
  layer-only erasure, clear, and bounded local undo/redo. Shapes include rectangle, rounded
  rectangle, circle/oval, line, and arrow with fill/stroke/width/opacity/rotation/resize/move.
  Built-in local stickers include Star, Heart, and Sparkle with move/scale/rotate/flip/opacity,
  duplicate/delete. Frames include None/White/Black/Rounded/Film plus custom color, thickness,
  and rounded transparent PNG corners. Text watermark supports five anchors, scale, rotation,
  opacity, color, and edge padding; image/logo watermarking remains honestly unavailable.
  Histories are bounded at 64 text/shape/sticker items, 128 drawing strokes, and 512 points per
  stroke. Visual QA ran three material iterations across `editor_text.png`, `editor_draw.png`,
  `editor_shape.png`, `editor_sticker.png`, `editor_frame.png`, and `editor_watermark.png`:
  iteration 1 validated hierarchy and found asynchronous capture readiness plus invalid Compose
  packed-color conversion; iteration 2 added processed-preview gating and found native bitmap
  layer clipping; iteration 3 moved in-memory previews to Compose `Image` and sticker transforms
  to path matrices, producing stable clipped full-screen baselines with real rendered output.
  Overlay bitmap invariants run on deterministic Robolectric shadow graphics, while the eraser
  compositing contract remains isolated on native graphics and the complete native Roborazzi
  catalog is green. Final gate: compileDebugKotlin + testDebugUnitTest (147 tests, 0 failures,
  0 errors, 0 skipped) + full verifyRoborazziDebug + lintDebug (0 errors, 70 warnings) +
  assembleDebug + compileDebugAndroidTestKotlin. APK:
  `app/build/outputs/apk/debug/app-debug.apk` (22,285,389 bytes). Home source/baseline and all
  protected compression, batch, persistence, ads/tokens, acquisition, MediaStore, package,
  and signing systems remained untouched.
- 2026-08-29 Local Device Studio Histogram + Presets + Edit History gate: added bounded
  `EditorHistogramEngine` preview analysis with independent 256-bin luminance/R/G/B series,
  transparent-pixel exclusion, cooperative cancellation checkpoints, and a 262,144-sample cap.
  Expanded the deterministic local catalog to 18 presets, including Portrait, Natural,
  Cinematic, Film, Street, Food, Travel, and Landscape. Added visible 0–100% intensity,
  persistent favorite ordering, and `EditorPresetStore` for up to 20 named custom Light/Color/
  Filter looks; custom intensity scales the whole captured look, other editor categories remain
  unchanged, corrupt preferences fail closed to an empty library, and Room is not involved.
  `EditorSession` now owns a 64-entry named timeline that preserves Original, supports jump,
  undo/redo, branch replacement, and reversible Reset all. The dedicated History panel exposes
  checkpoints and session-only copy honestly. Integration testing caught and fixed a shadowed
  Compose state callback before release. Visual QA ran three material iterations across
  `editor_histogram.png`, `editor_filters.png`, `editor_preset_save.png`, and
  `editor_history.png`: iteration 1 validated canvas prominence and exposed singular copy plus
  the selected History tool remaining offscreen; iteration 2 confirmed the problem was not
  layout width but a raw-pixel scroll target; iteration 3 converted the rail stride from dp to
  pixels and reconciled the complete editor screenshot catalog with every selected tool visible.
  Home source and Home baselines were not recorded or changed. Final gate:
  compileDebugKotlin + testDebugUnitTest (158 tests across 25 suites, 0 failures, 0 errors,
  0 skipped) + full verifyRoborazziDebug + lintDebug (0 errors, 73 warnings) + assembleDebug +
  compileDebugAndroidTestKotlin. APK: `app/build/outputs/apk/debug/app-debug.apk`
  (22,319,957 bytes). All protected compression, batch/MAX_BATCH_ITEMS, Room/history, ads/tokens,
  camera/gallery/permissions, MediaStore save/share, application ID, package, and signing systems
  remained untouched. Next gate: Collage.
- 2026-08-29 Local Device Studio Collage gate: added a separate photo-only Collage architecture
  without changing Home or mixing with the single-photo editor/compression engines. Real local
  output now covers 2 Split/Stack, 3 Feature/Rows, 4 Grid, 5 Mosaic, 6 Grid, Freestyle frame drag,
  per-photo pan/zoom, cyclic swap, spacing, corners, border, six aspect ratios, solid/gradient/
  image backgrounds, text, and original vector stickers. Bounded preview and original-source
  export share `CollageEngine`; `CollageExportManager` decodes with EXIF normalization and exports
  JPEG/PNG/WebP at 2K/3K/4K through MediaStore with progress, cancellation, cleanup, and explicit
  memory errors. Whole-document undo/redo retains 40 snapshots and includes photo swaps and
  background selection. Visual QA ran four material iterations across `collage_empty.png`,
  `collage_grid.png`, `collage_canvas.png`, `collage_freestyle.png`, `collage_decorate.png`, and
  `collage_export.png`: the first caught normal coroutine cancellation being surfaced as an error,
  three-column slider crowding, and an overlapping Freestyle hint; later passes fixed lifecycle
  propagation, focus/viewport stability, slider density, deterministic decorated/export states,
  and compact undo/redo ergonomics. Final gate: compileDebugKotlin + testDebugUnitTest (177 tests
  across 29 suites, 0 failures, 0 errors, 0 skipped) + full verifyRoborazziDebug + lintDebug
  (0 errors, 75 warnings) + assembleDebug + compileDebugAndroidTestKotlin. A successful integration
  test also decodes two real source files, composites and encodes a 1024×1024 PNG, saves through
  MediaStore, and reads the result back. All protected compression, batch/MAX_BATCH_ITEMS=20,
  Room/history, ads/tokens, camera/gallery/permissions, MediaStore save/share, application ID,
  package, and signing systems remain intact. Next gate: Resize + Converter + Metadata.
- 2026-08-29 Local Device Studio Resize + Converter + Metadata gate: added a dedicated
  photo-only utility workspace reached through typed Resize and Convert routes without changing
  Home. Width/height, 1–400% scaling, aspect lock, Original/1080/2048/4096 presets, exact bounded
  multi-pass resampling, JPEG/PNG/WebP conversion, quality, metadata removal, safe JPEG camera/date
  preservation, and scrollable source Image Info are real local operations. `PhotoMetadataReader`
  inspects dimensions, megapixels, aspect, format/MIME, byte size, bounded transparency, EXIF
  orientation/date/common fields, and color information without full-resolution decoding; GPS
  coordinates are intentionally hidden and never preserved. The original-source export path
  normalizes EXIF, flattens JPEG transparency on white, preserves PNG/WebP alpha, cleans failed
  pending MediaStore rows, and surfaces cancellation, size, and memory errors. Screenshot QA first
  exposed a bounds-only Android decode contract bug in device-URI preview; the same surgical fix
  was applied to editor export and local enhancement bounds reads and locked with real URI tests.
  Visual pass 1 then confirmed photo prominence and compact Resize/Convert controls; pass 2 removed
  irrelevant history actions from Info and expanded its contextual inspector to avoid a clipped
  summary. Five accepted screenshots cover empty, dimensions, percentage, Convert, and Info.
  Final gate: compileDebugKotlin + testDebugUnitTest (201 tests across 35 suites, 0 failures,
  0 errors, 0 skipped) + full verifyRoborazziDebug + lintDebug (0 errors, 79 warnings) +
  assembleDebug + compileDebugAndroidTestKotlin. APK:
  `app/build/outputs/apk/debug/app-debug.apk` (22,287,446 bytes). All protected compression,
  batch/MAX_BATCH_ITEMS=20, Room/history, ads/tokens, camera/gallery/permissions, MediaStore
  save/share, application ID, package, signing, and the completed Home remain intact. Next gate:
  Batch Studio.
- 2026-08-30 Local Device Studio Batch Studio gate: added a separate typed Batch Studio route
  without changing Home or replacing the protected Batch Compress destination. Up to 20 selected
  photos now share one real local settings pipeline for pixel/percentage resize, aspect preservation,
  JPEG/PNG/WebP/keep-format conversion, text watermark, sampled EXIF-normalized logo, padding,
  alignment, and deterministic presets. The engine normalizes source EXIF, retains PNG/WebP alpha,
  uses an opaque backing for JPEG when required, removes output metadata honestly, enforces bounded
  dimensions/pixels, cleans failed MediaStore rows, and reports explicit processing errors. The
  runner isolates per-item failures while preserving normal coroutine cancellation; the ViewModel
  also guards source inspection generations so stale selection work cannot replace current state.
  Visual QA materially iterated the empty state, workspace density, preview stability, inspector
  clipping, and selected-tool visibility. Seven accepted screenshots cover empty, Resize, Convert,
  Watermark, Logo, Padding, and Preset; a full-screen invalidation fixture eliminated Robolectric
  dirty-region artifacts rather than masking production layout. The protected Batch Compress
  comparison was inspected pixel-for-pixel and changed only by its intentional `Studio` action.
  The first repository gate exposed only that expected Batch baseline delta; after acceptance, lint
  found a min-SDK reference to `Bitmap.Config.HARDWARE`, fixed safely by relying on the platform
  guarantee that hardware bitmaps are immutable. Final six-task gate: compileDebugKotlin +
  testDebugUnitTest (219 tests across 46 suites, 0 failures, 0 errors, 0 skipped) + full
  verifyRoborazziDebug + lintDebug (0 errors, 82 warnings) + assembleDebug +
  compileDebugAndroidTestKotlin, BUILD SUCCESSFUL in 2m 33s. APK:
  `app/build/outputs/apk/debug/app-debug.apk` (22,394,334 bytes). All protected compression and
  target-size/quality logic, Batch Compress/MAX_BATCH_ITEMS=20, Room/history, ads/tokens,
  camera/gallery/permissions, MediaStore save/share, application ID, package, signing, and the
  completed Home remain intact. Next gate: Portrait / Beauty.
- 2026-08-30 Local Device Studio Portrait / Beauty gate: added safe manual-guide portrait finishing
  to the existing editor without changing Home or adding ML claims. A bounded visible face ellipse
  drives edge-protected Skin Smooth, subtle Face Light and warm/cool Face Tone, derived Eye Light,
  neutral-pixel-selective Teeth Light, and feathered manual oval Portrait Blur. The renderer cannot
  reshape geometry or identity, preserves alpha, uses bounded row buffers plus one immutable bitmap,
  reports progress, checks cancellation, and runs identically in preview and original-resolution
  MediaStore export. The Features tab opens the existing real Blemish brush rather than duplicating
  or faking correction. `Portrait Retouch` and `Retouch` route to real editor tools with `LOCAL`
  badges; automatic detection, landmarks, segmentation, and subject cutout remain explicitly deferred.
  Test-first RED was the expected unresolved portrait model/engine/UI contract. The first focused
  GREEN run found and fixed an even-radius sampling edge case; subsequent engine/session tests passed.
  Product Design QA used a generated test-only realistic portrait and two material iterations across
  Frame, Skin, Features, and Focus: iteration 1 found a clipped second Frame slider row and an
  over-wide fixture guide; iteration 2 increased only the Portrait inspector maximum to 280 dp and
  aligned every state to the accurate default guide while preserving canvas prominence. The first
  full repository gate found 16 screenshot deltas; inspected reference/diff/new comparisons showed
  only the intentional Portrait insertion beside Retouch, so only those named baselines were accepted.
  Final six-task gate: compileDebugKotlin + testDebugUnitTest (234 tests across 48 suites, 0 failures,
  0 errors, 0 skipped) + full verifyRoborazziDebug + lintDebug (0 errors, 82 warnings) + assembleDebug
  + compileDebugAndroidTestKotlin, BUILD SUCCESSFUL in 2m 28s. APK:
  `app/build/outputs/apk/debug/app-debug.apk` (22,608,137 bytes). All protected compression and
  target-size/quality logic, Batch Compress/Batch Studio/MAX_BATCH_ITEMS=20, Room/history,
  ads/tokens, camera/gallery/permissions, MediaStore save/share, application ID, package, signing,
  and the completed Home remain intact. Next gate: Local ML + segmentation / background removal.
- 2026-08-31 Phase 15 Local ML + Background gate: selected one bundled offline stack after an
  explicit dependency/model/license/privacy audit: ML Kit face detection 16.1.7 plus person-only
  selfie segmentation beta6. Added bounded local-vision models, a cancellable adapter, a shared
  confidence-mask compositor, transparent/solid/custom-photo background results, edge refinement,
  full-resolution PNG-safe export, and explicit Portrait face-guide alignment. No face recognition,
  identity changes, generic subject segmentation, cloud inference, generative processing, or fake
  progress/result state was added. Product Design QA ran three current-capture passes across nine
  Phase 15 states. Pass 1 exposed a preview-readiness race that could label the untouched source as
  processed; pass 2 exposed opaque source bitmaps collapsing transparent pixels to black; both were
  fixed and covered by regression tests. Pass 3 showed the real checkerboard cutout, solid result,
  and replacement-photo result with a dominant canvas, compact controls, visible Reset/Cancel/Apply,
  honest loading/no-person/error copy, and no clipping. The full catalog's only failures were the
  intentional replacement of the Background Coming Soon card and addition of Portrait `Find face`;
  reference/diff/new outputs were inspected before recording only those two baselines. Final exact
  six-task gate: compileDebugKotlin + testDebugUnitTest (253 tests across 51 suites, 0 failures,
  0 errors, 0 skipped) + full verifyRoborazziDebug + lintDebug (0 errors, 85 warnings) +
  assembleDebug + compileDebugAndroidTestKotlin, BUILD SUCCESSFUL; the exact final-tree incremental
  confirmation completed in 54s after the dependency/dex-producing run completed in 3m 41s. APK:
  `app/build/outputs/apk/debug/app-debug.apk` (101,654,269 bytes; 96.95 MiB; SHA-256
  `199878C77823102B5706EC598B1A4F7BA2979E2829B353CEA7766E1DFECE8AF1`). Home source SHA-256
  remains `F5E76630BFDAFCD1227E976148F8EF5A159A5B634298CF707BB397A75BB3F122`. All protected
  compression and target-size/quality logic, Batch Compress/Batch Studio/MAX_BATCH_ITEMS=20,
  Room/history, ads/tokens, camera/gallery/permissions, MediaStore save/share, application ID,
  package, signing, and the completed Home remain intact. Next gate: Phase 16 / LOCAL-M Selective
  Adjustments + Reusable Masks.
- 2026-08-31 Editor Stabilization / Visual QA gate: recovered the interrupted stabilization working
  tree and finished the interrupted visual-QA/lifecycle verification without restarting the project.
  Confirmed the new preview architecture (`LatestEditorRenderPipeline` latest-state-wins + monotonic
  revision guard, 768 px cached source, canvas-only `EditorViewportState`, tool-only-chrome stripping
  in `EditorRenderParameters`, Compose-owned published-preview disposal) matches
  `docs/testing/editor-performance-regression.md`. Verified full-resolution export
  (`EditorExportManager` decodes at inSampleSize=1, captures result dimensions before recycle, handles
  OOM, and cleans up pending MediaStore rows) with four `EditorExportManagerTest` integration tests.
  Only the two authorized baselines (`editor_history`, `editor_retouch_mask`) plus the previously
  recorded stabilization set were accepted; no unrelated baseline and no Home baseline were recorded.
  Home composable `AlphaPicsHomeScreen.kt` remains byte-identical (SHA-256 `F5E76630…B3F122`);
  `MainActivity.kt` changed only by extracting the feature-routing `when` into
  `destinationForAlphaPicsFeature()` and adding additive Portrait/Retouch editor routes — protected
  compression/ads/tokens/history/save/share flows untouched. Final exact six-task gate:
  compileDebugKotlin + testDebugUnitTest (275 tests across 56 suites, 0 failures, 0 errors, 0 skipped)
  + full verifyRoborazziDebug + lintDebug (0 errors, 86 warnings) + assembleDebug +
  compileDebugAndroidTestKotlin, BUILD SUCCESSFUL in 1m 54s. APK:
  `app/build/outputs/apk/debug/app-debug.apk` (101,868,120 bytes; 97.15 MiB; SHA-256
  `D609A454D1204233511CF8F4B2E5D6A4DF763D2C41AAF4B5D9F85B3BE1525C16`). Also corrected stale
  `LOCAL_TOOL_MATRIX.md` Advanced-export rows (recycled-bitmap dimension bug and origin-downsampling
  claims no longer true). Next gate: Phase 16 / LOCAL-M Selective Adjustments + Reusable Masks.
- 2026-09-04 Phase 16 / LOCAL-M Selective Adjustments + Reusable Masks gate: recovered the
  power-cut checkpoint without changing the completed implementation or its two reviewed new
  baselines. Added a compact editor `Selective` inspector at the end of the existing tool rail,
  reusable Brush/Radial/Linear/Person/Background mask layers, people-only on-device analysis,
  masked Exposure/Contrast/Saturation/Temperature/Blur/Sharpen, live vector brush feedback,
  geometry guides, deterministic preview/export processing, and automatic one-operation history
  grouping. Existing tool order and legacy screenshot scroll positions remain stable; Home was not
  modified. Product Design QA inspected the empty and radial states individually, fixed inspector
  overflow, and accepted only `editor_selective_empty.png` and `editor_selective_radial.png` as
  intentional new baselines. Final exact six-task gate: compileDebugKotlin + testDebugUnitTest
  (300 tests across 58 suites, 0 failures, 0 errors, 0 skipped, empty system-error streams) + full
  verifyRoborazziDebug + lintDebug (0 errors, 86 warnings) + assembleDebug +
  compileDebugAndroidTestKotlin, BUILD SUCCESSFUL in 1m 50s. Phase checkpoint APK:
  `app/build/outputs/apk/debug/app-debug.apk` (102,932,625 bytes; SHA-256
  `CE766103D7F319C628E182F099B1933AAD7522AC7C5352C02FBDFD184A242A2D`). Generic subject/object
  selection remains deliberately unclaimed; Person and Background masks are derived from the
  bundled person-only model. Next gate: Phase 17 / LOCAL-N Product Studio.
- 2026-09-04 Phase 17 / LOCAL-N Product Studio gate: completed a dedicated local Product Studio
  route from the editor utility entry without changing Home. Reused the verified Batch Studio
  picker, first-photo preview, bounded 40-step settings history, per-item progress/cancellation,
  max-20 fault-isolated runner, MediaStore output, and shared full-resolution engine. Added real
  original-source crop/resize, expanding ratio canvas, padding/alignment, solid/photo/transparent
  people-only replacement, separate logo/watermark/product-text layers, marketplace presets,
  format conversion, and deterministic looks. The protected Batch Studio still exposes its
  original six tools and original Compress header action. Product Design QA inspected the new
  empty and populated canvas states against the existing Batch Studio reference; only
  `product_studio_empty.png` and `product_studio_canvas.png` were recorded. Final exact six-task
  gate: compileDebugKotlin + testDebugUnitTest (308 tests across 61 suites, 0 failures, 0 errors,
  0 skipped, empty system-error streams) + full verifyRoborazziDebug + lintDebug (0 errors,
  87 warnings) + assembleDebug + compileDebugAndroidTestKotlin, BUILD SUCCESSFUL in 34s.
  Checkpoint APK: `app/build/outputs/apk/debug/app-debug.apk` (102,492,190 bytes; SHA-256
  `B02E9CF17DBDDFB54D652D8207363BCA619D148EAD994F6E8821527A9662D147`). Home source SHA-256
  remains `F5E76630BFDAFCD1227E976148F8EF5A159A5B634298CF707BB397A75BB3F122`. Generic product/object
  segmentation remains unclaimed; replacement is explicitly people-only. Repository roadmap
  discovery found one remaining numbered local phase: Phase 18 / LOCAL-O Local Video; no Phase 19
  or LOCAL-P definition exists in current repository documentation.
- 2026-09-04 Phase 18 / LOCAL-O Local Video Studio gate: added a separate local-video domain,
  Media3 Transformer export engine, ExoPlayer preview, and Compose workspace without reusing or
  modifying the stabilized photo-render pipeline or Home. Real original-source operations cover
  trim, two-segment split, crop, rotation, output aspect, 0.25–4x speed with pitch preservation,
  mute, M4A audio extraction, looping local music with gain, styled text, the existing AlphaPics
  mark or a selected local image as a sticker, five local looks, exposure/contrast/saturation,
  and original-source JPEG frame export. Export is cancellable, validates non-empty output and
  video dimensions, cleans cache and failed MediaStore rows, and keeps per-segment split failures
  isolated. Crossfade is PARTIAL because Media3 Composition does not support audio/video track
  crossfading; animated GIF is UNSUPPORTED because the audited Android/Media3 stack has no GIF
  encoder. Product Design QA ran two material passes, individually inspected the empty and trim
  states, compared the accepted trim workspace side-by-side with Product Studio at the same Pixel 8
  viewport, and recorded only `local_video_empty.png` and `local_video_trim.png`. The first full
  gate found three new Media3 opt-in lint errors only; they were fixed narrowly and lint reran green.
  Final phase gate: compileDebugKotlin + testDebugUnitTest (321 tests across 67 suites, 0 failures,
  0 errors, 0 skipped) + full verifyRoborazziDebug + lintDebug (0 errors, 89 warnings) +
  assembleDebug + compileDebugAndroidTestKotlin, BUILD SUCCESSFUL in 1m 32s. Home source SHA-256
  remains `F5E76630BFDAFCD1227E976148F8EF5A159A5B634298CF707BB397A75BB3F122`.
  Physical-device encoder/decoder and playback verification remains pending; all protected photo,
  compression, batch, persistence, ads/tokens, media acquisition, package, and signing systems
  remain intact.
- 2026-09-04 Final Local Device Studio repository gate: the exact final-tree six-task gate completed
  with compileDebugKotlin + testDebugUnitTest (322 tests across 67 suites, 0 failures, 0 errors,
  0 skipped) + full verifyRoborazziDebug + lintDebug (0 errors, 89 warnings) + assembleDebug +
  compileDebugAndroidTestKotlin, BUILD SUCCESSFUL. No Phase 19 / LOCAL-P or additional numbered local
  phase exists in the authoritative roadmap. Home remains byte-identical at SHA-256
  `F5E76630BFDAFCD1227E976148F8EF5A159A5B634298CF707BB397A75BB3F122`; physical-device video codec,
  playback, and interaction verification is the next checkpoint. A forced, non-incremental final
  debug packaging run then executed all 39 assemble tasks and completed in 1m 4s. Final APK:
  `app/build/outputs/apk/debug/app-debug.apk` (111,447,714 bytes; 106.28 MiB; SHA-256
  `85B8E390E8738422570CD11BAC9AA1B03FB54ECF1F8119637881C44E187A0FDE`; versionName `25.0`;
  versionCode `25`).
