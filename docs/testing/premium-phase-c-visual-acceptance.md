# Phase C visual / processing acceptance

Status: **GREEN**, 2026-09-14. Phase A and B remain verified and preserved.
Full gate `premium-phase-c-full-gate.log`: BUILD SUCCESSFUL 14m52s, 408/408 tests,
90 classes, zero failures/errors/skips; 89/89 screenshots unchanged; lint 0 errors / 99 warnings;
compileDebugKotlin, assembleDebug and compileDebugAndroidTestKotlin passed.
Evidence archived in `phase-c-verified-2026-09-14/`. Earlier pending statements below describe
the review sequence, not the final status.
Final focused review: 61/61 tests passed (`premium-phase-c-acceptance-review.log`, 6m56s).
41 captures compared: 28 intentional changes, 4 additions, 9 unchanged. No mass recording.
The individually approved files below may now be copied from their reviewed actual images;
all other references remain untouched. Full repository verification is still required.

## Iterations

1. Product Design audit: existing Background Photo, Convert and Product Canvas screenshots.
   Wrote native design gate before implementation; preserved existing MagicPath mobile concept.
2. Initial processing/export tests passed. First UI comparison: 65/65 checks passed, but manual
   inspection rejected the new Background layout: stacked mode/context rows hid blur and clipped
   the second swatch row. No goldens accepted. Flattened it to one scrollable contextual rail,
   shortened the ready header, retained the existing canvas/inspector maximum dimensions.
3. Refined comparison: 49/50 checks passed. The only failing test exposed a real photo-background
   export bug in the existing loader: bounds-only decoding returns null by contract; the loader
   incorrectly threw on that return value. Now validates stream and dimensions separately;
   replacement EXIF-transform failure also disposes its decoded buffer. Full-resolution parity
   test remains strict. [Android decoder contract](https://developer.android.com/reference/android/graphics/BitmapFactory.Options#inJustDecodeBounds).
4. Visual review caught cramped utility controls in short landscape/narrow windows. Landscape
   now places controls beside the photo; portrait reserves sufficient space for primary controls.
   Collage Canvas now selects Spacing/Corners/Border with one full-width slider, eliminating
   the partly hidden third slider. The explicit Edges capture now opens the actual Edges tab.
   Background blur's new visual fixture uses a person-shaped test mask, not a half-frame mask;
   the separate pixel tests still test exact half-frame compositing.

## Individually inspected (pending final capture / approval list)

- `greeting.png`: only Edit Video removal / full-width existing Edit Photo; branding, hero,
  shortcuts, Compress/Batch/History and banner absence preserved. No Phase D redesign.
- `home_tools.png`: same limited entry-point removal; all three production utility routes visible.
- `editor_background_analyze.png`: formats available without segmentation; honest Analyze person.
- `editor_background_photo.png`: photo prominence retained; new thin, full-width blur now visible.
- `editor_background_solid.png`: two complete swatch rows, selected ring, source subject unchanged.
- `editor_background_transparent.png`: checkerboard/alpha intact; full-width Cutout/softness control.
- `editor_background_edges.png`: first refined capture showed Color; fixture now explicitly opens
  Edges so the baseline will verify the correct panel. Await latest numeric-header capture.
- `photo_utility_convert.png`: black surface, thin quality slider, real metadata policy / save flow.
- `photo_utility_resize.png`: original dimension fields and presets retained; larger unobstructed photo.
- `photo_utility_info.png`: readable real metadata rows; long values wrap and remaining rows scroll.
- `collage_grid.png`: active-photo outline and all four cells retained; black backing / clear tools.
- `collage_canvas.png`: retained true 4:5 renderer; refinement to single selected slider needs new review.
- `collage_freestyle.png`: frames and photo-pan/frame-drag control preserved; no raster/canvas mismatch.
- New narrow/landscape utility captures: initial versions rejected for clipped contextual controls;
  revised side-panel/portrait sizing awaiting review.
- New blur capture: initial half-frame synthetic mask was valid processing evidence but not a useful
  portrait visual fixture; replaced as described above, awaiting latest visual review.

## Final individual approval — 2026-09-14

Each named actual image was opened and inspected, including the final refinements:

| Approved image | Visual decision |
| --- | --- |
| greeting.png | Only Video removal; existing Edit Photo fills its row, protected routes retained. |
| home_tools.png | Same scoped entry removal, no banner, no Phase D work. |
| editor_background.png | Full photo and ten-format rail; honest person-analysis action remains visible. |
| editor_background_analyze.png | Same analysis state with portrait; format does not require segmentation. |
| editor_background_edges.png | Actual Edges tab selected, value 68, entire Cutout slider visible. |
| editor_background_transparent.png | Alpha checkerboard retained; Cutout 50 control fully visible. |
| editor_background_photo.png | Photo mode, import action and background-only blur visible. |
| editor_background_solid.png | Two full palette rows and selection ring; subject preserved. |
| editor_background_format.png (new) | True 4:5 expanded canvas, all source pixels retained. |
| editor_background_blur.png (new) | Blur 97 visibly affects background, sharp person and full slider retained. |
| photo_utility_empty.png | Black backing; Gallery/Camera are actual preserved actions. |
| photo_utility_resize.png | Dimension inputs/presets, large canvas, Save accessible. |
| photo_utility_percentage.png | Thin scale slider, output dimensions, Save accessible. |
| photo_utility_convert.png | Real formats/quality/metadata options and Save retained. |
| photo_utility_info.png | Readable metadata; longer content scrolls. |
| phase_c_utility_narrow.png (new) | 360×640: primary options/slider/Save visible; explanatory text scrolls. |
| phase_c_utility_landscape.png (new) | 851×393: photo beside controls, complete slider and Save. |
| collage_empty.png | Existing genuine Choose Photos action on black surface. |
| collage_grid.png | Four cells, selection outline, no decorative outer frame. |
| collage_freestyle.png | Frame/photo transform distinction preserved. |
| collage_canvas.png | Full 4:5 composition and selected Spacing/Corners/Border slider, no clipped third slider. |
| collage_decorate.png | Real text/sticker layers, thin size/rotation; remaining position controls scroll. |
| collage_export.png | JPEG/PNG/WebP, resolution, quality and real Save all visible. |
| batch_studio_empty.png | Honest local batch scope and 20-item limit retained. |
| batch_studio_resize.png | Actual dimensions/ratio controls and processing action visible. |
| batch_studio_convert.png | Format options, honest metadata policy and processing action visible. |
| batch_studio_watermark.png | Real rendered text, position, thin size/opacity controls. |
| batch_studio_logo.png | Real logo layer, selection, size/opacity and processing action. |
| batch_studio_padding.png | Real expanded canvas, padding/color; alignment row scrolls above fixed action. |
| batch_studio_preset.png | Rendered local preset and intensity, honest offline copy. |
| product_studio_empty.png | People-only limitation explicit; real Choose Photos action. |
| product_studio_canvas.png | Ratio/padding match rendered canvas; alignment scrolls above fixed action. |

No threshold or assertion relaxation. Loading/error/no-person, portrait, compressor, enhancement,
History and Settings captures remained unchanged. Long inspectors deliberately scroll rather
than reducing photo space or touch targets. No production ad, token or persistence edits in Phase C.

## Regression / ownership review

- Background render: borrowed source/mask/replacement; only new output and bounded blur scratch
  are disposed on failure/cancellation. The preview queue owns/disposes obsolete unpublished output.
- Export: new expanded output enters the owned set before the preceding geometry buffer is recycled;
  replacement is released in finally, and MediaStore/PDF failure/cancellation rules remain unchanged.
- Format-only processing bypasses segmentation. Crop/Portrait/Retouch/Selective use a source-sized
  preview without changing stored format or exported dimensions; dedicated state/history tests pass.
- Phase A continuous live frames and strict final history epochs remain intact. New controls use the
  existing interaction/history boundary; no parallel unbounded renderer or UI-thread blur introduced.
- Local Video has no Home/editor entry. Internal destination/backend and old history compatibility
  remain. Compressor entry, 20-photo limit, ads/tokens, Room and application/signing identity untouched.
- Black studio styling is opt-in, not a global control/theme rewrite. Fixed export actions remain
  available while long inspectors scroll; standard portrait, narrow utility and landscape utility
  screenshots are separately reviewed. Device/large-font acceptance is not inferred from these shots.

## Host performance (not phone performance)

Real native Background composition + 60% blur, source 768×512, expanded 4:5 canvas,
30 measured samples after 3 warmups: p50 **30.089 ms**, p95 **31.833 ms** in the refined run.
This is host/Robolectric processing time, not end-to-end physical touch latency or jank.
Blur working surface is bounded to 512px; row-composited output retains original source pixels.
No Android device attached on 2026-09-14: **PHYSICAL DEVICE VERIFICATION REQUIRED**.
