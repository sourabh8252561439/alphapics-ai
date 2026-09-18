# Phase B visual review — 2026-09-09

Product Design + preserved MagicPath mobile concept, native Compose/Roborazzi implementation.
No wholesale recording. Previous images are preserved in `phase-b-baseline-archive`.

Two comparison iterations completed; second run passed 14 checks. Every following image was
opened individually, and existing-state compare images showed old/diff/new together.

| Capture | Intentional difference / review |
|---|---|
| editor_filters | Family navigation, real native thumbnail recipes, consistent star icon. Photo remains dominant. Old eager matrix thumbnails replaced; small canvas-height shift follows compact controls. |
| editor_preset_save | Same family browser; compact name/save row remains usable. No changes to saved-look format/IDs. |
| editor_premium_filters (new) | Real portrait + selected Film recipe; meaningful visible thumbnail differences; full-width strength and history verified. |
| editor_portrait_frame | Found old clipped second slider row. Refined to selected Center X/Y/Width/Height control with one full-width slider. Find face and Reset retained; guide visible only here. |
| editor_portrait_skin | Single wide selected parameter replaces three short tracks; tabs instead of bulky chips. Guide removed from result view. |
| editor_portrait_features | Existing eye/teeth sliders + real Blemish route retained, unclipped. Guide removed from result view. |
| editor_portrait_focus | Existing blur plus honest manual-oval/no-cutout copy; photo unobscured by guide. |
| editor_portrait_reshape (new) | Real image displacement, visible signed strength, explicit Manual 2D label; no anatomy/3D claims. |
| editor_portrait_makeup (new) | Compact category/look/strength hierarchy; existing canvas size; no alignment overlay hiding the result. |
| editor_portrait_beauty_compact (new) | 360×640 viewport, skin tools and full slider reachable; photo remains dominant. |

These ten reviewed captures are approved for targeted baseline update. The eleventh,
`editor_portrait_face_detected`, was separately compared and opened: real detected guide retained,
compact one-parameter Frame controls, same live status in the header (ellipsized visually only).
Its dedicated test passed in `premium-phase-b-face-compare.log`; this specific update is accepted.
Other baselines are not approved by this document.
No Home baseline or production Home changes in Phase B.

## Recovery review — 2026-09-09

The interrupted full gate finished red (389 tests, 24 failures). It is not a green checkpoint.
Focused reruns isolated a lazy-row lookup failure in the History fixture, and the new premium
filter fixture could capture either pending thumbnails or the previous unfiltered photo after
Redo. The fixture now awaits all six visible Film thumbnails and the current processed frame.
Opened its exact before/after comparison: chrome and completed thumbnail row are identical;
the photo now consistently contains the selected Film First recipe, including its grain.
Approve ONLY `editor_premium_filters.png` for this corrected, fully rendered test state.
No engine adjustment or threshold relaxation was used to make the screenshot match.

A later Home comparison differed only within the asynchronously loaded square logo; an
isolated full Home flow verified unchanged. No Home production/baseline change is authorized
by this finding. Compose idle failures are still under repository-wide verification.

Accessibility: selected semantics, named swatches, 44–48dp thumbnail/action hit areas, standard
slider semantics. Touch/assistive tech must still be tested on device; screenshots are not a
compliance claim. Frame's status text may ellipsize on narrow screens; full semantics retained.

## Collage readiness regression review — 2026-09-09 recovery

The isolated Collage run exposed two stale raster references after the existing Phase A
live-preview queue improvement. The fixture previously waited for *any* published bitmap,
so a selected new layout/aspect could be captured over the preceding raster. The production
canvas now exposes current-preview readiness in accessibility semantics; the fixture waits
for that state. The interrupted edit's missing `stateDescription` import was repaired.
No Collage compositor, layout geometry, controls or render policy was changed in this recovery.

Opened each exact reference/diff/current comparison individually before approving:

- `collage_canvas.png`: the selected 4:5 state now contains the real 4:5 cover composition.
  The previous square raster was stretched into that viewport, making circular fixture subjects
  elliptical. Current subjects retain their shape; controls, spacing and chrome are unchanged.
- `collage_freestyle.png`: the selected Freestyle state now contains the actual three floating
  frames, matching their selection outlines. The previous reference showed the old three-photo
  grid beneath Freestyle outlines. The renderer was correct; the capture was premature.

Approve ONLY these two corrected, fully rendered fixture baselines. All other Collage and
Home baselines remain untouched. This is Phase B gate recovery, not Phase C modernization.

Host measurement during the mixed visual suite: native 384×512 portrait (reshape + beauty +
makeup), 30 post-warmup samples, p50 16.0754ms / p95 128.9471ms. Loaded host variability is
disclosed; this is not physical gesture latency. One earlier mixed worker exit 10 is preserved
in `premium-phase-b-foundation.log`; isolated native processing and later comparisons passed.

## Thumbnail-demand recovery review — 2026-09-13/14

Focused verification after the viewport-demand fix: 10/10 unchanged captures. The current
premium-filter test XML reports **0 differing pixels out of 334,443**. Opened the accepted
reference and actual image together; both SHA-256 values are
`DE2B56CB49C25F44E52205679E23D991729C3FD7793269C76DE50849BD4A9FB7`.
Photo prominence, completed thumbnail strip, thin full-width intensity control and rail are
unchanged. No baseline updates. Old `_compare` artifacts can persist after a successful run;
do not mistake an earlier red difference panel for the current comparison result.

The following full gate's only changed capture was Compressor: its external adaptive ad slot
changed height in the sandbox after Ads startup isolation. The current comparison was inspected
individually. Treat this as a test SDK boundary issue, not a Home/Compressor redesign or permission
to overwrite its golden. The screenshot fixture is being made explicitly deterministic; real
ad fill/sizing and touch behavior still require a device.

Final acceptance 2026-09-14: **85/85 unchanged screenshots** in the complete 395-test gate.
The explicit empty external-ad fixture matched the existing Compressor reference; no new
baselines were recorded. All earlier individual Phase B and two Collage approvals are preserved.
