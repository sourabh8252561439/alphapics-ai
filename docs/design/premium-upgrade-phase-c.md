# Premium Phase C — design gate and implementation acceptance

2026-09-14. Starts AFTER Phase B's archived 395/395 tests and 85/85 unchanged captures.
Status: **GREEN**, 408/408 tests, 89/89 screenshots, lint 0 errors, both compilations and debug
assembly passed. See `docs/testing/premium-phase-c-visual-acceptance.md` for exact visual approvals.

## Evidence and design-time direction

Product Design audit of the actual Background Photo, Convert and Product Canvas captures:
the photograph already dominates the editor, but Background's pill stack pushes refinement
below the rail; utility/product screens still have thick sliders, large rounded frames and
competing panel outlines. Keep their processing/navigation/history; change only presentation.
Preserve the existing MagicPath mobile editor concept (project 448080161804550144,
component 448080166233735168, revision 448081297940832256). No web/runtime dependency.
Current primary reference: [B612 by SNOW](https://play.google.com/store/apps/details?id=com.linecorp.b612.android),
reviewed 2026-09-14: user-adjustable photo effects, color controls and ratio editing.
Compact contextual controls/photo dominance are AlphaPics design decisions, not copied screens.

## Original native specification

- Background: black inspector; one compact Original/Transparent/Format/Color/Photo/Edges rail
  (flattened after visual QA to avoid clipped controls), with one full-width selected slider.
  Ten formats: Original, Square, 2:3, 3:4, 4:5, 9:16, 3:2, 4:3, 5:4, 16:9.
  Expand the canvas around the full photo, never silently crop/downsample its pixels.
  Original retains the rectangular photograph; other modes use the existing person mask.
  Fifty named solid swatches in a horizontally scrollable two-row palette. Imported photo
  covers the canvas with filtered sampling and real background-only blur. Person pixels stay sharp.
  Cutout and Edge softness share a selected full-width control. All changes use existing history.
  Analysis/error/no-person copy remains honest: local people-only segmentation, not object AI.
- Collage/Resize/Convert/Info/Product: reuse the compact interaction controls, black backing,
  restrained dividers and existing electric-blue action. Reduce frame/panel ornament, not touch
  targets. Preserve real previews, latest-state-wins, export, Undo/Redo, import and error routes.
- Remove visible Local Video entry points only; retain backend and persisted history compatibility.
  No broad Home redesign until Phase D. No change to Compressor or its banner/ad integration.

## Engineering and review gate

Shared background renderer for preview/export. Input bitmaps are borrowed, outputs owned;
temporary blur/canvas buffers are cleaned on success/failure/cancellation. Canvas expansion
has an explicit allocation limit and does not quietly reduce original resolution.
No per-pixel replacement JNI reads; draw the replacement with filtered sampling then composite
foreground rows using the existing bilinear confidence mask. Blur uses bounded local work.

Tests: all format dimensions, unchanged source, alpha, blur isolation, cancellation, source-sized
export parity, history, no-person handling, controls and removed video entry points. Inspect each
intentional visual diff before accepting that exact baseline. No blanket recording.
Then the six-task repository gate, capability/status docs and intermediate APK checkpoint.

## Self-review before code

Pass: original native design, no ornamental Home work, controls correspond to real processing,
large canvas retained, no segmentation quality promises, existing stable architecture retained.
Risks to verify: aspect changes must not leak into source-coordinate crop/mask/retouch gestures;
replacement blur must not blur the person; cancellation cannot publish/recycle a borrowed frame.
Physical latency and ML Kit edge quality remain device-only acceptance requirements.
