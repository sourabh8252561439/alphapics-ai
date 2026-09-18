# Premium Phase B — filter and portrait foundation design

Phase A is GREEN before this work begins. Authority: Aadvanced prompt.txt, Phase B explicitly
defines a filter + face/skin/reshape + scalable makeup FOUNDATION, with staged counts allowed.
No Home redesign or production identity changes in this phase.

## Design gate

Product Design: retain the reviewed large photo, black 48dp top bar, bounded inspector,
56dp tool rail and shared thin slider. B612 remains primary (exact Play listing and published
Body/filter screenshots inspected in Phase A). Original AlphaPics names, recipes and layouts.
Secondary current references: VSCO's category + strength/favorites flow
https://support.vsco.co/en/articles/12698476-using-and-managing-presets ; Lightroom's per-color
control hierarchy https://helpx.adobe.com/uk/lightroom/mobile/adjust-light-and-color/adjust-colors.html ;
Photoroom contextual background workflow https://www.photoroom.com/blog/add-a-background-to-a-photo .
These are interaction principles, not proprietary assets, processing claims or cloned screens.

MagicPath became connected after Phase A. Mobile-sized interactive DESIGN-TIME concept:
https://magicpath.ai/files/448080161804550144 ; component
https://api.magicpath.ai/v1/zealously-cliff-7376 . Its prototype photo effects are clearly labeled
layout-study approximations; production processing remains Kotlin and uses the actual renderer.
No MagicPath/React/WebView runtime code or dependency is installed in the Android app.

## Original implementation decisions

- Family rail above a lazy thumbnail strip, selected intensity below; favorites/custom looks
  preserved. Never compose hundreds of thumbnail images on entry. Thumbnails use actual native
  processing rather than a substitute matrix; caches are bounded and invalidated by source.
- Stable preset IDs preserve prior saved looks. Add curated family recipes and structured variant
  parameters, not duplicate names with identical pixels. Shared color/spatial recipe evaluation
  drives preview, GPU color, original-resolution export and custom preset persistence.
- Portrait retains manual alignment/Find face; use compact navigation for Frame, Skin, Face,
  Makeup, Features and Focus. New local 2D controls must be clearly distinct from unsupported
  3D reconstruction. Entering a tab never edits the photo; one slider drag/one look tap = one Undo.
- Makeup foundation must use bounded, feathered local masks and preserve alpha/outside pixels.
  Provide honest manual alignment and strength controls; do not label approximate masks as precise
  iris/eyelid segmentation. Full fine-grained 3D/landmark catalog needs separate capability accounting.
- Preserve whole-image geometry, crop and viewport/export separation. No hidden auto-beauty.

## Acceptance

Recipe uniqueness/distinction, zero intensity identity, pixel/alpha safety, off-face protection,
history grouping, cancellation, preview/export path parity, focused tests, native portrait/filter
screenshots inspected individually. The detailed requested-tool ledger must explicitly account
for staged or unsupported precision features; foundation GREEN is not a claim that every advanced
3D/makeup subtool is finished. Physical appearance/interaction remains subject to phone acceptance.
