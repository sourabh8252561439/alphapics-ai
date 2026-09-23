# Home/navigation performance — focused checkpoint

2026-09-23. Branch `design/premium-black-ui`; base `b6cf4d0048273de7e97c3dd380b5fdf6bd226727`.
Product IA is protected. This is not a UI redesign or a full-regression/APK checkpoint.

## Source-supported changes

- Discovery success flags and Home sample readiness previously wrote Compose snapshot
  state just to update test tags. Success now updates a volatile, read-only semantics probe;
  screenshot helpers still wait for actual decoded images. Failure remains observable UI
  state and still displays `Photo unavailable`. No mock thumbnails or fake readiness.
- Retained Coil's layout-constrained `AsyncImage` decoding, Crop/TopCenter behavior and all
  29 assets. A real native-decoding test verifies the 154dp card bitmap covers its displayed
  width while remaining smaller than the original artwork. No lower-quality decode override.
- Remembered rail slices, Home section filtering and density-dependent quick-action rows;
  hoisted static sample metadata. Added content types and the utilities-header key without
  changing existing item IDs, ordering, ownership or lazy virtualization.
- Replaced the whole-destination Crossfade with destination-keyed single-screen composition.
  No route/back-stack rewrite. Tests verify outgoing content is gone after two virtual
  frames, picker behavior and Home/category restoration, plus horizontal rail restoration.
- Replaced the fixed 560ms branding hold and scale/fade exit with a frame-driven handoff.
  Branding artwork is unchanged; the strict initial-frame reference still passes. Optional
  startup receives readiness after the uncovered content frame, not after a cosmetic timer.
- Mobile Ads initialization and preload start once per Application after UI readiness.
  Initialization remains off-main; interstitial/rewarded preload runs on main from SDK
  completion. Required token initialization stays in `onCreate`; ad managers, frequency,
  rewards, banner behavior and on-demand loading were not edited.

API references: [Coil Compose](https://coil-kt.github.io/coil/compose/),
[Google Mobile Ads initialization](https://developers.google.com/admob/android/quick-start).
Existing cached registry collections and Compose-memoized lambdas were not speculatively
rewritten. Code review was limited to these five production files and focused tests.

## Verified results

- Initial compile/targeted run: **23/23 PASS**, **10/10 strict captures unchanged**
  (`home-performance-focused-initial.log`, 1m51s).
- Final scoped run: **70/70 PASS**, 12 classes, zero failures/errors/skips;
  `:app:compileDebugKotlin` **PASS** (`home-performance-focused-final.log`, 1m51s).
- Strict Roborazzi: **15/15 unchanged**: Home narrow/landscape/large type, AI Filters,
  AI Portraits, Tools, category normal/landscape/large type, initial launch, and five
  Product IA editor-ownership captures. No golden or tolerance changes.
- Tests include image-success snapshot-write count (zero), real bounded decoding, honest
  image failure, tab/rail state, no outgoing-screen overlap, launch/recomposition/restoration,
  deferred/concurrent one-shot startup, Product IA, AI/local routing and daily tokens.
- Only the image-readiness helper in the legacy broad `GreetingScreenshotTest` was migrated;
  its workflow assertions were not changed and that broad workflow suite was not run here.
- Production diff is limited to the four requested UI files plus their startup dependency
  `MyApplication.kt`. Engines, registry, execution contracts, identity/version, assets and
  accepted references are unchanged.

## Limits and exact next step

ADB reports **no attached device**. These are host correctness/structural checks, not measured
physical-device startup, FPS, p50/p95 frame latency or jank improvements. Virtual Compose
frame assertions are not phone timing measurements. **PHYSICAL DEVICE VERIFICATION REQUIRED.**

In the next explicitly authorized phase, build/install comparable baseline (`b6cf4d0`) and
candidate test builds on the same phone. Capture cold/warm startup, vertical Home flings,
horizontal rail flings and rapid bottom-tab switches; compare frame-time/jank traces and
check ad readiness/reward behavior. Then perform the separately authorized full repository
gate and final fresh APK handoff. No full suite, lint, APK, dependency upgrade or main merge
was performed in this phase. Commit/push this focused checkpoint, then stop.
