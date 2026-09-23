# Product information architecture: focused visual acceptance

2026-09-23. Continuation of `9994ac0` on `design/premium-black-ui`.
Scope is the canonical capability registry and surface ownership, not a new design phase.

The saved catalog-copy correction passed 3/3. Architecture/editor ownership passed 17/17;
affected discovery/navigation/execution checks passed 36/36. The additional editor comparison
found two real initial-selection failures (Background and Detail), not obsolete assertions.
The rail now waits for placement before revealing the selected item. Create and Selective
deep links have additional no-manual-scroll regression tests. Large-font AI tab names are
centered within their own targets with normal letter spacing; bounds, overflow and two-line
layout assertions were added. No engine code or screenshot tolerance was changed.

One AI Filters host capture had transient missing glyphs after a navigation ripple. It was
rejected, not adopted as a reference. The capture now uses the existing restoration-test
pattern after asserting the real tab tap/selection, then reasserts selection and performs
the original card dispatch checks. Its idle rerun passed and the complete copy was reviewed.

## Individual reference decisions

Each capture below was opened and visually inspected. Editor comparisons were checked
against the existing reference: canvas, processing result, contextual controls and top bar
remain intact. The common rail change is the canonical Looks / Heal / Portrait Retouch /
Create naming, removal of History and unavailable Remove from the primary rail, and the
48dp secondary menu. Off-screen selections reveal their actual measured item rather than
using an enum-index scroll estimate. Only this explicit list may replace/add references.

| Capture basename | Intentional change / review focus |
| --- | --- |
| ia_editor_empty | New: only photo/camera entry, no duplicate utility inventory. |
| ia_editor_rail | New: full Portrait Retouch title and canonical primary operations. |
| ia_editor_history | New: secondary Edit History with one real preset operation. |
| ia_editor_narrow | New: 320dp rail label and secondary action remain in bounds. |
| ia_editor_large_type | New: 1.5x text, readable secondary History menu, no unavailable action. |
| phase_d_home_narrow | Three canonical quick actions, photo/camera entry, AI tab names. |
| phase_d_home_landscape | Same ownership at landscape width; scrollable content preserved. |
| phase_d_home_large_type | Quick actions wrap; long AI tab labels stay within their own targets. |
| discovery_category | Existing image grid and unavailable disclosure; canonical AI navigation. |
| discovery_landscape | Existing wide image grid; navigation and scrolling retained. |
| discovery_large_type | 320dp/1.5x labels readable without overlap or broken-word extra line. |
| discovery_portrait | AI Portraits owns discovery; duplicate local retouch shortcut removed. |
| premium_black_looks | AI Filters heading distinguishes cloud templates from editor Looks. |
| premium_black_tools | Seven canonical utilities once each; no editor-tool or Natural-card duplicate. |
| editor_adjust | Rail-only; exposure/contrast controls and canvas unchanged. |
| editor_hsl | Rail-only; hue selectors and full-width slider unchanged. |
| editor_curves | Rail-only; curve and channel controls unchanged. |
| editor_color_mix | Rail-only; RGB controls unchanged. |
| editor_color_grading | Rail-only; grading controls unchanged. |
| editor_split_tone | Rail-only; split-tone controls unchanged. |
| editor_crop | Rail-only; full-photo crop handles and original/grid-off state unchanged. |
| editor_crop_grid | Rail-only; 4:5 frame and thirds unchanged. |
| editor_geometry | Rail-only; geometry sliders and canvas unchanged. |
| editor_lens | Rail-only; lens controls and canvas unchanged. |
| editor_filters | Looks is local preset ownership; thumbnails/intensity preserved. |
| editor_preset_save | Looks label; save-look input and existing preset workflow preserved. |
| editor_retouch | Heal heading/rail; brush controls unchanged. |
| editor_retouch_clone | Heal heading/rail; clone source controls unchanged. |
| editor_retouch_mask | Heal heading/rail; actual stroke mask unchanged. |
| editor_remove | Honest unavailable legacy deep link retained; no primary Remove action. |
| editor_background | Measured Background item revealed; person-cutout controls unchanged. |
| editor_detail | Measured Detail item revealed; detail sliders unchanged. |
| editor_effects | Detail ownership selected; effects controls unchanged. |
| editor_text | Create ownership selected; text result and contextual tools unchanged. |
| editor_draw | Create ownership selected; drawn result and controls unchanged. |
| editor_shape | Create ownership selected; shape result and controls unchanged. |
| editor_sticker | Create ownership selected; sticker result and controls unchanged. |
| editor_frame | Create ownership selected; frame result and controls unchanged. |
| editor_watermark | Create ownership selected; watermark result and controls unchanged. |
| editor_history | Edit History heading/menu ownership; real operation timeline unchanged. |
| editor_selective_empty | Selected Selective item visible; original image/mask choices unchanged. |
| editor_selective_radial | Selected Selective item visible; radial mask/result unchanged. |

Unchanged `alphapics_launch` and `enhancement_workspace` references are not replaced.
Unrelated references (including historical inspiration-sheet images) are untouched.
No record-all command or relaxed assertions/thresholds are used.

## Final verification

GREEN on 2026-09-23, continued from `de0be365b3cbdf096939ebc2cf4d7b38c7fea2b8`.
The isolated test passed, but the 90-test run reproduced a thumbnail-only mismatch:
earlier category-grid tests left larger, differently sampled images in Coil's memory cache.
Clearing that cache before this one test restores the isolated real-decoding path. The
actual tab tap, selection/restoration, Emerald Evening dispatch and utility assertions
are unchanged. No production code, references, tolerances or assertions were changed.

- Isolated strict regression: 1/1 passed; both captures unchanged (`product-ia-capture-isolated.log`).
- Final filtered gate: **90/90 passed**, 10 classes, zero failures/errors/skips;
  BUILD SUCCESSFUL in 1m58s (`product-ia-focused-verified.log`).
- Strict Roborazzi: **44/44 unchanged**, including **42/42 accepted Product IA references**
  and the two existing unchanged references. No goldens were recorded.
- `:app:compileDebugKotlin`: PASS, including the separate final compile
  (`product-ia-compile-final.log`). The pre-fix 89/90 result remains in
  `product-ia-focused-completion.log`.

Product IA task COMPLETE. No full repository suite, lint, APK, physical-device verification
or main merge was run; this ticket ends with commit/push to `design/premium-black-ui` only.
