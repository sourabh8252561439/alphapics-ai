# P0 visual QA — 2026-09-06

## Editor UX Phase 1 follow-up — 2026-09-07

The P0 approvals below are preserved history. Current Product Design review is documented in
`editor-ux-visual-acceptance.md`: 47 individually opened editor images, including four new root
viewport/export captures. Exact approval was documented before targeted baseline copying.
No Home redesign or unrelated baseline acceptance. Selective tests now scroll the compact
inspector, Settings waits for its asynchronous cache label, and the new capture paths use the
app module's existing convention. No production behavior was changed to satisfy stale tests.


Product Design audit of the existing native Compose UI; no web rebuild, Figma or OpenPencil.
The reference is the last verified working-tree baseline, not HEAD (which predates completed work).

## Crop checkpoint — intentional change approved before recording

`AlphaPicsWorkspaceScreenshotTest.editor_crop_grid_state` timed out because it awaited
`editor_current_processed_preview` for an aspect-only crop. The new Crop workspace deliberately
does NOT raster-crop that source: it displays the full photo beneath normalized, interactive crop
bounds. The actual frame is independently visible as `crop_grid_overlay`.

The focused comparison was run without recording and its `editor_crop_grid_compare.png` opened
individually. The new image shows a correctly proportioned 4:5 frame with eight edge/corner handles,
thirds guides and the complete source behind it. Header, Save, Crop/Geometry/Lens tabs, ratio rail,
rotation/flip/grid controls, panel bounds and main tool rail are unchanged. No Apply/Cancel was added.
The source is no longer pre-cropped/enlarged behind a decorative second crop outline. This is the
intended direct-manipulation behavior, not an output-size regression; export still consumes cropRect.

Only this test's wait was changed to source-ready plus visible crop-guide assertion. Its one baseline
is approved for targeted recording. No other baseline is approved by this entry.

The audit separately found a genuine regression: DirectCropGuide ignored Grid off/Fine grid and
always drew thirds. Restore the selected grid's subdivisions without changing the crop math.

## Remaining comparison

The first full verify compared 76 references: 66 matched, 10 differed. Each difference was opened
individually. Two genuine regressions were fixed instead of accepted: bypass the quantized identity
color cube (Reset must leave pixels unchanged), and stop enlarging small Resize preview sources.
Recomparison then matched the original zoomed, Info, Resize and Percentage references unchanged.

The following seven exact references are approved for targeted recording after individual review:

| Reference | Visible change and reason |
|---|---|
| editor_crop | Eight real crop handles and boundary; Grid off correctly hides interior lines. Image and controls otherwise match. |
| editor_geometry | Same crop-tool boundary, retained while the Geometry subtab is active. Sliders, labels and panel unchanged. |
| editor_lens | Same crop boundary in the Lens subtab; no change to distortion controls or photo pixels. |
| editor_text | Sans/Serif/Mono choices precede alignment in the existing scrollable style rail. Text/photo, panel size and color rail unchanged. |
| editor_draw | The old angular three-point stroke is now a smoothed quadratic stroke, shared by preview/export. Endpoints, size, color and controls retained. |
| batch_studio_logo | Only logo resampling pixels differ (0.058% of screenshot); cached source is drawn directly into the same target rectangle instead of allocating a second scaled bitmap. Position, opacity and all UI unchanged. |
| photo_utility_convert | Small source now stays at its native preview dimensions rather than 512→900→screen resampling. Geometry, dimensions, metadata and controls unchanged; full-resolution export unchanged. |

No other references are approved here. The verified crop-grid baseline was not mass-recorded.
Home, Compressor, History, enhancement and other protected screens matched during this gate.
Host screenshots establish layout, not physical touch responsiveness or GPU correctness.

## Remaining Home audit / bounded implementation specification

Official Google Play B612 presentation was opened and visually inspected (Remove and Filters
screens) on 2026-09-06: large content area, small contextual bottom rail, near-canvas sliders,
horizontal thumbnails and direct-photo feedback. This is presentation research, not a measured
run of B612. No branding, wording, icons or assets are copied.
Source: https://play.google.com/store/apps/details?id=com.linecorp.b612.android

AlphaPics' current `home_tools.png` was opened: the enhancement hero repeats its entry instructions
and consumes excessive height; Edit Photo is below a second section and Video has no direct entry.
The uploaded P0 order explicitly permits only the Home changes needed for this objective.

Implement a Home-only compact hero (same branding, primary enhancement action and Camera), omit
its redundant photo-entry introduction, and place 48dp Edit Photo / Edit Video actions immediately
below it. Remove the now-duplicate lower Edit Photo section. Preserve all four enhancement
shortcuts, Quick Tools, settings, production navigation callbacks, palette and square brand logo.
The wide marketing banner remains absent; no replacement decorative asset. Other uses of shared
hero/photo-entry components retain their existing appearance through default parameters.
Verify actual routes and compare the two Home captures individually before recording them.

## Home comparison acceptance — 2026-09-07

Opened `greeting_compare.png` and `home_tools_compare.png` individually, each with old/reference,
diff and current image side by side. Both show the specified compact enhancement hero and
48dp Edit Photo/Edit Video row. All four enhancement shortcuts and all three Quick Tools fit
the initial Pixel 8 viewport; labels, logo, settings and buttons are unclipped. `home_tools`
no longer needs the small scroll offset from its old capture. No wide banner or replacement
decoration appears. These two exact Home baselines are approved for acceptance; no unrelated
baseline is approved. The existing editor references are not being recorded again.
Home route assertions are added to GreetingScreenshotTest and must pass in the final gate.

## Local Video follow-up scope

No layout redesign. The prepared video surface stays mounted when paused; processed effects
are no longer hidden behind a static original frame. Video/audio errors now appear on a loaded
canvas as well as the empty state. Play/Pause receives an accessible label. Music copy now
describes live playback gain. Crop remains the existing symmetric edge-crop control, not a
new photo-style free-crop editor. Decoder/GPU redraw and audio synchronisation require a phone.
The existing empty and trim references must remain unchanged.

## Final verification — 2026-09-07

The two accepted Home artifacts were copied only to their corresponding golden paths; a SHA-256
comparison of the complete baseline directory confirmed only `greeting.png` and `home_tools.png`
changed. No mass record task was used. The final repository gate verified **all 76 references
unchanged**. Home's real Photo/Video navigation test passed, along with video crop-cancel/speed
Undo/Redo and grouped typing tests. The empty and trim video screenshots remained unchanged.
The temporary host test-trace script was removed after diagnosis; no production work was discarded.

Audit steps: (1) Home entry — compact and unclipped; (2) editor/crop — prior individually approved
direct controls preserved, no generic Apply/Cancel; (3) Local Video empty/trim — existing layout
preserved, live-player behavior requires physical testing. Native screenshot verification does
not certify TalkBack, large-font layout, GPU/codec output, audio sync, or touch responsiveness.

Evidence: `app/src/test/screenshots/greeting.png`, `home_tools.png`, `editor_crop_grid.png`,
`local_video_empty.png`, `local_video_trim.png`; runtime summary in
`app/build/test-results/roborazzi/debug/results-summary.json`.
