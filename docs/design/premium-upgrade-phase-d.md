# Phase D — original AlphaPics Home and final consistency gate

2026-09-14. Starts after C's archived 408/408 tests, 89/89 screenshots and successful full gate.
Product Design is the primary audit/design workflow; native Kotlin/Compose remains the runtime.
Status: GREEN — full gate passed 2026-09-15, 413/413 tests, 92/92 screenshots, lint 0 errors /
99 warnings, app/debug/Android-test builds successful (15m27s). Archived evidence in
docs/testing/phase-d-verified-2026-09-15/. Final UpFoto stage is next, not yet complete.

## Audit and reference decisions

Current actual Home: large text-only gradient hero, nested button frames and repeated card outlines;
Filters/Portrait/Collage/Product are unnecessarily buried. Resize/Convert catalog copy incorrectly
says coming soon despite verified real processing. Editor/utility controls and export/share already
passed A–C and Phase 1: preserve them unless the adaptive audit demonstrates an actual defect.

Primary [B612 by SNOW](https://play.google.com/store/apps/details?id=com.linecorp.b612.android),
current listing reviewed Sep 14: adjustable filters, HSL/curves, photo-ratio and portrait controls.
Adopt immediate tool discovery/contextual density, not branded assets or exact screens. Existing
MagicPath mobile concept remains preserved (project 448080161804550144, component 448080166233735168).

## Original native design

- Black foundation, original square AlphaPics lens mark/branding, 48dp Settings touch target.
- One dominant photographic editor-entry card; original bundled demonstration photo, not an AI
  result claim or restored marketing banner. No text-heavy gradient panel or fake Before/After.
- Primary Edit Photo and Camera enter the real editor/import routes. Preserve existing enhancement
  routes separately, explicitly label cloud enhancement unavailable instead of promising processing.
- Compact Filters / Portrait / Background / Crop tool rail, each routed to its real inspector.
- Preserve Compress / Batch / History as a compact, conspicuous essentials row.
- Collage / Resize / Convert & Info / Product Studio directly discoverable below; actual native
  processors only. No Local Video, generation tools, placeholder controls, ad/banner return.
- Lazy vertical layout, stable keys, 16dp margins and restrained 16–20dp card radii. Fluid width,
  centered content on tablets; narrow and landscape can scroll without losing navigation/actions.
- Share: preserve JPG/PNG/PDF/WebP, installed-app targets and native More fallback, exact MIME/grants,
  cancellation and full-resolution output. No duplicate share implementation or new dependency.

## Self-review / acceptance

Pass: native original hierarchy, honest capability copy, no production-engine rewrites, no copied
assets, no automatic portrait treatment. Every Home control maps to an existing verified tool.
Tests before code: Home tool→workspace/back, camera/gallery callback, no Video/banner, existing
compression/history/settings routes, responsive Home and catalog truthfulness. Inspect each affected
capture individually. Run the full gate before the final UpFoto discovery/launch stage; that stage
has not started. Physical phone latency/appearance remains a separate user acceptance requirement.

## Implemented / code and performance review (2026-09-15)

Changed Home composition, its factually stale Resize/Convert catalog copy and explicit routes for
Filters/Crop/Collage/Product. MainActivity's existing gallery/camera launchers are reused without
altering permissions, URI ownership or protected save/share code. New original demo photo uses
Coil's asynchronous, size-aware decode/cache; no bitmap processing runs in a Home click callback.
Lazy list stable keys retain identity and avoid eagerly rendering all lower sections. No network
request, frame-delay timer, hidden tool work or new runtime dependency was introduced by Home.

Landscape now uses a bounded 190dp media/action row. Large font sizes switch to full-width entry
buttons and two-column quick tools; header text flexes while Settings keeps 48dp. These changes
were driven by the actual failed bounds test and rejected screenshots, not baseline acceptance.
The original logo, typography scale and black/blue identity are retained. Editor, shared renderer,
viewport/export separation, filters, portrait/background processing and full export/share paths
remain the green A–C implementations. Focused export/share checks passed with the first D run.
No new phone performance metrics are claimed: ADB empty on Sep 15.

Exact phase implementation files: MainActivity.kt; AlphaPicsFeature.kt; AlphaPicsHomeScreen.kt;
AlphaPicsHomeComponents.kt (new); AlphaPicsComponents.kt (Home header width allocation only);
alphapics_studio_portrait.png (new original asset); PremiumPhaseDHomeTest.kt (new);
GreetingScreenshotTest.kt (lazy navigation/current Home copy only). Approved image list and
three visual iterations: docs/testing/premium-phase-d-visual-acceptance.md.
