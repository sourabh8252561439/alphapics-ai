# Editor UX Phase 1 — design-before-code gate

2026-09-07. Product Design audit, scoped native implementation. Latest user order explicitly
defers the Premium Home master until this phase is green. Both uploaded TXT documents were
read completely. No restart, Home redesign, generated app shell, design connector or paid service.

## Current capture and audit

Current-tree `compareRoborazziDebug --tests '*AlphaPicsWorkspaceScreenshotTest'` passed before
edits. Inspected `app/build/outputs/roborazzi/editor_adjust_actual.png` and
`editor_crop_actual.png` individually (984×2399). Existing square logo is test source media,
not a banner. Native captures establish layout, not physical latency or accessibility compliance.

1. Adjust — functioning controls, but large title/subtitle, outlined canvas and 248dp inspector
   compete with the photo. Material sliders are visually thick; two-column controls truncate
   the final row inside scrolling content. Source cap 420dp prevents using extra available height.
2. Crop — real handles and ratios exist; several stacked large chip rows and generous card
   padding consume height. Edge handles abut system Back gesture zones. No editor-local Back
   ownership exists. Physical navigation-escape cause is not yet reproduced on hardware.
3. Export — current implementation offers JPG/PNG/WebP, not PDF. Native chooser exists, but
   success panel has no resolved installed quick targets. Preserve WebP as an additional format.

## Selected original AlphaPics direction

Implement in existing Compose screen, not a new app. Black #000000 editor surface, white
primary text/icons, neutral gray secondary labels/track, blue only for selection/save. Remove
decorative canvas border/radius and editor card framing. Keep existing brand elsewhere unchanged.

- Top: one 48dp row, accessible 48dp Back/Undo/Redo/Compare targets, compact Save. Remove
  redundant session subtitle; no overlapping touch targets on narrow phones.
- Canvas: fills remaining space, no 420dp ceiling, no broad horizontal gutters. Inspector can
  be collapsed to inspect a photo almost fullscreen; controls remain reachable. In short/landscape
  windows bound inspector relative to height instead of requiring a 220dp canvas minimum.
- Context: 8–12dp horizontal inset, small labels, current tool's scrollable controls only.
  Compact maximum height (~176dp standard, a little more for ML/masks), optional expand/collapse.
  Preserve every existing tool/control, history boundary and honest error/coming-soon behavior.
- Bottom: 56dp flat rail, 48dp minimum targets, white 20dp icons, 11sp labels; selected blue
  indicator. Existing tool order/navigation unchanged.
- Sliders: editor-only composition-local styling; 2dp track, 12dp round thumb, 48dp interaction
  row. Keep Material semantics, keyboard/accessibility behavior and current cancellation grouping.
  Do not restyle Compressor or other protected workflows through shared defaults.
- Zoom: fit=100%, 40–3500% navigation range, finite/clamped offsets retain reachable image.
  Instant percentage while viewport changes, dismiss ~800ms after last movement. No scale animation
  or export/history mutation. Crop coverage constraints may clamp more tightly than ordinary zoom.
- Crop: safe rounding at coverage bounds, no inverted clamp range; local Back handling cannot
  pop to Home during a canvas gesture. Explicit toolbar Back remains deliberate navigation.
- Export: JPG/PNG/PDF first, WebP retained; PDF is one original-resolution image page, white page
  background, saved as a document (not falsely labelled Gallery). Real cancel/error cleanup.
  Implementation review: row-streamed lossless RGB PDF encoding replaces PdfDocument, whose native
  page creation is unimplemented in the installed host runtime. This also permits cancellation
  during rows/deflation rather than one opaque native draw. Validate streams/xref and use an
  independent PDF reader; no new runtime dependency. Success uses actual filename/size/dimensions, available resolved app targets, always More native
  chooser. Do not fabricate target availability, use copied logos or require social credentials.

## Performance design constraints

160px spatial raster must not replace a sharp settled image merely because a tone slider moves.
Keep a high-quality cached spatial source for shader tone updates. Do not replay unchanged spatial
operations per color sample. Remove arbitrary refinement debounce; expensive CPU work must remain
off main, bounded, latest/conflated, source-owned and cancellation-safe. Do not solve starvation by
showing a stale frame over a newer published state. Document host timings separately from phone
acceptance. Original-resolution export remains independent of viewport/preview limits.

## Current reference research (principles only)

- [Lightroom mobile gestures](https://helpx.adobe.com/lightroom/mobile/get-started/gesture-controls-in-lightroom-for-mobile.html):
  direct pinch/navigation, fast access to contextual edits and original comparison.
- [B612 official presentation](https://play.google.com/store/apps/details?id=com.linecorp.b612.android):
  visual filters and compact photo-focused editing, not copied layouts/assets or a speed benchmark.
- [Android gesture navigation](https://developer.android.com/develop/ui/views/touch-and-input/gestures/gesturenav):
  edge conflict handling must be scoped, not globally disable system navigation.
- [Android sharing](https://developer.android.com/develop/ui/compose/sharing/send): native Sharesheet
  is the fallback and owns system suggestions. URI read grant; installed app targets only.
- [Android PdfDocument](https://developer.android.com/reference/android/graphics/pdf/PdfDocument):
  native document creation; no paid library or cloud upload.

## Verification / acceptance

Before accepting visual references compare each changed editor screenshot individually with the
current capture and this spec; unrelated goldens must remain untouched. Add narrow/short viewport,
collapse, zoom overlay, crop navigation/math, renderer quality/cache and PDF/share tests. Existing
P0 slider/brush/text one-operation history and stale disposal suites must remain green. Run full
compile/unit/Roborazzi/lint/assembly/Android-test gate, then fresh APK/hash/manifest/signature.
ADB currently empty: physical blur, pointer-to-photon, GPU and OS edge gestures require phone testing.
