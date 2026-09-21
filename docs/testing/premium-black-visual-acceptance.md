# Premium-black visual acceptance — 2026-09-21

Source checkpoint: `556317c`. Completed comparison: `premium-black-full-compare.log`,
433/433 tests, 97 classes, zero failures/errors/skips, BUILD SUCCESSFUL in 13m26s.

## Review and acceptance

All 76 changed references and five new captures were inspected individually during this
continuation and its saved review checkpoint. Previously reviewed captures were not
needlessly repeated. The final caption-clipping repair was checked in the new full-run
Home/Looks/Portrait and responsive captures. No further production change was necessary.
Product Design criteria used: photo prominence, hierarchy, density, readable captions,
consistent black chrome, real actions and honest limitations.

This explicit whitelist was documented BEFORE copying its actual PNGs to goldens.
No record-all command is used. The 21 unchanged references remain untouched.
The large AlphaPics image in editor/utility tests is their existing input fixture, not
the launcher or a restored Home banner. Existing scrollable inspector clipping at the
scroll boundary and photo colors are not palette regressions.

| Reference (app/src/test/screenshots/) | Individually reviewed acceptance reason |
| --- | --- |
| `greeting.png` | Three-photo Home, symbol branding, unclipped captions, black four-tab navigation. |
| `enhance.png` | Black canvas and neutral photo-entry controls; honest availability state retained. |
| `home_tools.png` | Photo-led Home and existing Compress/Batch/History entries; captions no longer corner-clipped. |
| `settings.png` | Neutral rows/black background, symbol branding; settings, legal links and version intact. |
| `compressor.png` | Black chrome/neutral forms; Target Size, Quality, limits and camera unchanged. |
| `batch.png` | Black/neutral empty state; 20-item limit and Add Photos/Studio actions intact. |
| `history.png` | Black/neutral empty state; persistence and navigation unchanged. |
| `premium_black_icon.png` | NEW: text-free adaptive symbol inside safe mask area, black background. |
| `premium_black_icon_legacy.png` | NEW: matching text-free legacy layered/vector icon, no clipped lettering. |
| `editor_background_edges.png` | Person-mask wording; edge slider and photo unchanged. |
| `editor_background_error.png` | Neutral retry panel; original and failure disclosure preserved. |
| `editor_background_no_person.png` | Neutral retry panel; person-only limitation and original preserved. |
| `editor_background_solid.png` | Person-mask wording/neutral controls; palette and result intact. |
| `editor_background_photo.png` | Person-mask wording/neutral controls; replacement photo and blur intact. |
| `editor_background_transparent.png` | Person-mask wording; checkerboard and edge/save controls intact. |
| `editor_portrait_features.png` | Neutral Blemish action; Eyes/Teeth hierarchy and full photo intact. |
| `editor_selective_radial.png` | Neutral mask selectors; existing scrolled inspector, radial guide and result retained. |
| `editor_selective_empty.png` | Neutral mask selectors/panel; mask guidance and photo retained. |
| `batch_studio_convert.png` | On-device header, neutral PNG controls; three-item queue/process retained. |
| `batch_studio_empty.png` | On-device/color-preset copy, neutral empty panel; 20-item cap intact. |
| `batch_studio_logo.png` | Neutral controls/on-device copy; real logo composite and opacity/size retained. |
| `batch_studio_padding.png` | Neutral controls/header; real padding preview and scrollable alignment retained. |
| `batch_studio_preset.png` | Honest color-look disclosure, neutral controls; real recipe/intensity retained. |
| `batch_studio_resize.png` | On-device header, neutral dimensions; ratio and source retained. |
| `batch_studio_watermark.png` | On-device header, neutral text controls; actual watermark retained. |
| `product_studio_canvas.png` | On-device header, neutral controls; ratio/padding/queue retained. |
| `product_studio_empty.png` | Neutral panel/on-device header; people-only limitation retained. |
| `collage_decorate.png` | Neutral add/selectors; decoration, selection and scrollable transforms unchanged. |
| `collage_grid.png` | Neutral controls; four-cell layout/history unchanged. |
| `collage_canvas.png` | Neutral controls; 4:5 composition and spacing unchanged. |
| `collage_empty.png` | Neutral panel; 2–6-photo requirement and disabled export retained. |
| `collage_freestyle.png` | Neutral controls; arrangement and frame-drag affordance retained. |
| `collage_export.png` | Neutral choices; 4K quality/format/save remain legible. |
| `local_video_empty.png` | Video Editor title and neutral canvas; no new entry point or capability. |
| `local_video_trim.png` | Video Editor title and neutral rail; trim unchanged. Large logo is test input, not launcher. |
| `photo_utility_convert.png` | On-device subtitle/neutral chips; JPEG quality, metadata and save retained. |
| `photo_utility_info.png` | On-device subtitle/neutral surfaces; metadata unchanged. |
| `photo_utility_percentage.png` | On-device/neutral controls; small-source size and ratio/save preserved. |
| `photo_utility_resize.png` | On-device/neutral inputs; dimensions and ratio preserved. |
| `photo_utility_empty.png` | On-device/neutral empty state; camera/gallery preserved. |
| `state_empty.png` | Black/neutral panel; photo/camera actions preserved. |
| `state_loading.png` | Black/neutral panel; truthful opening state preserved. |
| `state_error.png` | Black/neutral panel; warning and recovery actions preserved. |
| `editor_crop.png` | Neutral chips; full photo, crop frame and Grid Off preserved. |
| `editor_shape.png` | Neutral controls; actual rounded shape composite preserved. |
| `editor_crop_grid.png` | Neutral chips; 4:5 frame and thirds preserved. |
| `editor_text.png` | Neutral text inputs/selectors; editable text, font and alignment preserved. |
| `editor_curves.png` | Neutral channel chips/curve panel; curve/photo/control positions preserved. |
| `editor_geometry.png` | On-device wording and neutral chips; three geometry sliders/frame preserved. |
| `editor_lens.png` | Neutral chips; distortion/perspective sliders and frame preserved. |
| `editor_sticker.png` | Neutral chips; sparkle composite, color and transforms preserved. |
| `editor_retouch_mask.png` | Neutral mode/action chips; painted mask, three sliders and stroke controls preserved. |
| `editor_retouch_clone.png` | Neutral mode chips; Clone source sliders and full photo preserved. |
| `enhancement_workspace.png` | Black photo stage/neutral modes and panel; existing availability disclosure retained. |
| `editor_watermark.png` | Neutral text/position selectors; visible watermark and scrollable controls preserved. |
| `editor_preset_save.png` | Neutral saved-look name field; thumbnails, family rail and save action preserved. |
| `editor_remove.png` | Neutral panel; honest unavailable Magic Eraser disclosure retained. |
| `editor_split_tone.png` | Neutral tone selector; hue/saturation/balance and full photo retained. |
| `editor_effects.png` | Neutral Detail/Effects selectors; all six sliders retained. |
| `editor_retouch.png` | Neutral mode/action selectors; three sliders, stroke count and mask actions retained. |
| `editor_draw.png` | Neutral overlay selectors; actual stroke, color controls and one-stroke Undo copy retained. |
| `editor_frame.png` | Neutral frame selectors; actual rounded border and scrollable controls retained. |
| `editor_history.png` | Neutral actions/checkpoints; active Undo and one-operation history retained. |
| `editor_filters.png` | Consumer Save look wording; real thumbnails, intensity and full photo retained. |
| `editor_detail.png` | Neutral Detail/Effects selectors; six detail sliders retained. |
| `discovery_landscape.png` | Photo-dominant responsive category grid, black chrome and persistent four-tab nav. |
| `discovery_category.png` | Real curated two-column Trending grid; short titles and inspiration disclosure; captions unclipped. |
| `discovery_portrait.png` | Working Retouch entry, Professional/Fashion rails and varied curated portraits; captions unclipped. |
| `discovery_large_type.png` | Large-type category becomes one column; Back/title and navigation remain readable and scrollable. |
| `premium_black_looks.png` | NEW: Trending then Professional, varied photos, short unclipped captions and See more. |
| `premium_black_inspiration.png` | NEW: previously reviewed honest detail sheet; exact curated image, color-only disclosure, Use color look/Not now. Unchanged since review. |
| `premium_black_tools.png` | NEW: previously reviewed six real utility entries, black canvas and four-tab navigation. Unchanged since review. |
| `alphapics_launch.png` | Exact AlphaPics AI in-app name on black; existing symbol/progress treatment retained. |
| `editor_premium_filters.png` | Save look wording; distinct film thumbnails/intensity and large photo retained. |
| `editor_export_pdf.png` | Neutral format chips; PDF selected, one-page/original-resolution disclosure and Downloads action retained. |
| `phase_c_utility_landscape.png` | On-device/neutral styling; landscape side-by-side preview/settings/save retained. |
| `phase_c_utility_narrow.png` | On-device/neutral styling; narrow layout, quality/metadata/save retained. |
| `editor_background_blur.png` | Person-mask wording; blur slider, sharp subject and actual background result retained. |
| `phase_d_home_narrow.png` | Three-photo hero, primary Edit Photo, Camera, four shortcuts and persistent nav at narrow width. |
| `phase_d_home_large_type.png` | Brand wraps safely, actions stack, shortcuts use two columns; scroll and four-tab nav retained. |
| `phase_d_home_landscape.png` | Wide three-photo hero and adjacent actions; shortcuts and four-tab nav remain reachable. |

## Verification policy

Run strict `verifyRoborazziDebug` after copying only this whitelist. No assertions,
screenshot thresholds, readiness checks or production animations are weakened.
No automated screenshot result establishes physical-device smoothness or release readiness.
