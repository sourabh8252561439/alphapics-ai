# Premium Phase A — intentional native screenshot review

2026-09-08. Product Design audit against the accepted Phase 1 captures, same viewport/state.
No Home redesign. No mass recording. `premium-phase-a-focused-visual-4.log`: 66/66 checks
passed; comparison generated 34 screenshots (9 changed, 2 new, 23 unchanged).

The following reference/current pairs were opened individually before acceptance:

| Capture | Intentional change / visual inspection |
| --- | --- |
| editor_adjust | Underlined compact Adjust tabs only. Photo bounds, top bar and light controls preserved. |
| editor_hsl | Eight color swatches and one full-width selected parameter. Photo remains dominant; values/selection clear. |
| editor_color_grading | Full-width active slider; compact tonal regions and parameter tabs, no clipped labels. |
| editor_color_mix | Adjust tabs only; existing channel controls and canvas unchanged. |
| editor_curves | Adjust tabs only; curve plot/handles preserved. |
| editor_split_tone | Adjust tabs only; existing split controls and processing preserved. |
| editor_compact_phone | Compact tabs fit; Save/Back and tool rail remain reachable on 360×640dp. |
| editor_landscape | Histogram entry absent, slimmer tabs; canvas and scrolling remain intact. |
| editor_zoomed | Adjust tabs only; zoomed photo framing and pan unchanged. |
| editor_hsl_portrait (new) | Real portrait fixture, Blue saturation 55: large image and long slider; no decorative placeholder. |
| editor_grade_compact (new) | 360×640dp Grade/Hue state. First iteration clipped region labels on scroll; bounded 184dp color inspector fixes it. Hint and track now both visible, rail separate. |

Iterations: original Phase 1 comparison captured before implementation; first color/control
comparison exposed compact Grade clipping; refined inspector height and embedded tint hint;
second comparison reviewed all 11 intentional captures above. Only these exact captures may
replace/add goldens. Previous versions are archived in `phase-a-baseline-archive`.

The obsolete `editor_histogram.png` is retired because histogram UI AND its background analysis
were explicitly removed. Its old golden is archived, not silently overwritten; the old screenshot
test is replaced with a positive absence assertion. The standalone histogram processor/test stays.

## Zoom-overlay failure classification

Test-clock/input delivery issue, not a production zoom change. The former assertion froze the
Compose clock before injecting a complete 400ms pinch. Probes observed an unchanged 100% viewport;
a split-input probe could show 100% feedback without actually zooming. Neither was accepted.
Normal running-clock pinch/pan/double-tap tests passed. The corrected test delivers the real pinch
with the frame clock running, asserts that the viewport changed, then freezes ONLY the feedback
timeout. It verifies the exact displayed percentage, visibility before 800ms, disappearance after
800ms, and an unchanged viewport after expiry. No gesture production code or timeout was weakened.
`premium-phase-a-zoom-clock.log` and the 66-check comparison pass document recovery.

These are host screenshots/behavior checks, not physical-device touch or display-latency evidence.
