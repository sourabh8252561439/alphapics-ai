# Editor UX Phase 1 — individual visual acceptance, 2026-09-07

Product Design audit against the previous verified working-tree references, NOT Git HEAD.
Reviewed each reference/current pair individually. Generated pairs are under
`app/build/outputs/editor-ux-review`; the read-only `compare-editor-ux.ps1` creates them.
No Home redesign and no unrelated baseline approval. This approval precedes targeted copying.

Common intentional changes: black editor canvas without card border/gutters, compact top controls,
Tools inspector toggle, smaller bottom rail, white 2dp slider tracks and round thumbs. Source aspect
ratio is preserved, with letterboxing rather than forced cropping. Inspectors scroll independently;
partly visible lower rows indicate additional scrollable controls, not removed functionality.
Some workspace-only captures change measured width after removal of the old overflowing chrome.
Whole-root compact phone, fullscreen and landscape captures separately verify viewport fit.
No generic Apply/Cancel returned. Existing disabled states and honest unavailable tools are retained.

## Exact approved editor images

Each row below was opened and inspected; only these filenames may be copied from current actuals.

| Filename | Individual check |
|---|---|
| editor_adjust.png | Light controls, values and Reset; larger photo and independent panel scroll. |
| editor_background.png | Original image and honest Analyze person action. |
| editor_background_analyze.png | Portrait unchanged; analysis action readable. |
| editor_background_edges.png | Mask edge result preserved; lower edge controls scroll. |
| editor_background_error.png | Original retained, failure copy and retry visible. |
| editor_background_loading.png | Indeterminate analysis feedback; original remains visible. |
| editor_background_no_person.png | Honest no-person message and retry, no fabricated cutout. |
| editor_background_photo.png | Replacement photo compositing preserved; replacement action visible. |
| editor_background_solid.png | Solid replacement unchanged; color choices readable. |
| editor_background_transparent.png | Checkerboard and person mask preserved; PNG transparency copy. |
| editor_color_grading.png | Midtone hue/saturation/luminance and tabs. |
| editor_color_mix.png | RGB sliders and numeric values. |
| editor_compact_phone.png | NEW 360x640 root: toolbar, canvas, two slider rows and rail fit. |
| editor_crop.png | Full source, crop handles, Grid off, ratio and rotate/flip controls. |
| editor_crop_grid.png | 4:5 frame/thirds aligned with full underlying source. |
| editor_curves.png | Curve graph endpoints, channels and reset remain reachable. |
| editor_detail.png | Six detail controls fit without obscuring photo. |
| editor_draw.png | Existing stroke matches source-relative placement; drawing controls scroll. |
| editor_effects.png | Six effect sliders remain readable. |
| editor_export_pdf.png | NEW PDF sheet: format choices, original-resolution/white-page copy and Downloads action. |
| editor_filters.png | Thumbnail rail, saved-look action and intensity slider. |
| editor_frame.png | Rounded image frame is a real edit and remains preserved. |
| editor_fullscreen.png | NEW collapsed inspector: maximized canvas, Tools and Save still present. |
| editor_geometry.png | Straighten/perspective values and source guides. |
| editor_histogram.png | Luminance/RGB graph, legend and 65,536-sample label. |
| editor_history.png | One-operation state, Undo/Redo/Reset and checkpoint controls. |
| editor_hsl.png | Channel rail and three thin controls. |
| editor_landscape.png | NEW 800x360 root: controls/rail reachable; source fits aspect, Tools can enlarge canvas. |
| editor_lens.png | Distortion/axis sliders and explanatory copy. |
| editor_portrait_face_detected.png | Guide matches detected face; honest aligned-state copy. |
| editor_portrait_features.png | Eyes/teeth sliders and blemish-brush route. |
| editor_portrait_focus.png | Manual oval blur and non-cutout disclaimer. |
| editor_portrait_frame.png | Guide placement unchanged; dimensions available by panel scroll. |
| editor_portrait_skin.png | Three skin controls, guide and labels. |
| editor_preset_save.png | Save-look text field/action and thumbnail rail. |
| editor_remove.png | Coming Soon unchanged; no fake removal. |
| editor_retouch.png | Brush controls, undo-stroke/mask/clear row. |
| editor_retouch_clone.png | Clone source controls retained below scroll boundary. |
| editor_retouch_mask.png | Cyan mask geometry and Hide mask state preserved. |
| editor_selective_empty.png | Reusable mask choices and people-only disclaimer. |
| editor_selective_radial.png | Radial result/guide preserved; test explicitly scrolls to Exposure. |
| editor_shape.png | Shape geometry and fill/stroke appearance preserved; controls scroll. |
| editor_split_tone.png | Shadow/highlight choices and thin control trio. |
| editor_sticker.png | Sparkle scale/rotation placement unchanged; transform controls scroll. |
| editor_text.png | Text content/alignment preserved; typing and formatting retained. |
| editor_watermark.png | Source-relative watermark remains bottom-right; Mark controls retained. |
| editor_zoomed.png | Zoomed source clips only at canvas bounds; chrome remains reachable. |

## Regressions handled without accepting unrelated images

- Two Selective tests assumed unscrolled controls remained initially visible. Updated to scroll to
  Exposure and Analyze person and assert visibility. Processing/geometry not changed for snapshots.
- Settings cache-size label is asynchronous. One run captured its loading copy. Add a readiness
  wait before capture; keep `settings.png` unchanged. All other non-editor images remain unapproved.
- Four new root captures cover narrow phone, landscape, inspector collapse and PDF save UI.
  Verify exposed an incorrect `app/src/...` prefix in these new tests (Gradle already runs from
  the app module). Corrected to the repository's existing `src/test/screenshots/...` convention;
  no second baseline update and no UI change was needed.
  Full gate must verify all 80 screenshots after these exact 47 approvals (43 replacements, 4 new).

Physical touch comfort, GPU rendering, OEM navigation gestures and share targets still require a phone.
