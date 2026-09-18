# Phase D — individual Home visual acceptance

2026-09-15. Product Design screenshot-led audit; native Compose/Roborazzi captures.
Phase C's reviewed references remain preserved. No recording-all or tolerance changes.

## Iteration 1

Focused navigation/export/share run passed (`premium-phase-d-focused-review.log`, 2m15s).
Home route tests now scroll the real lazy list before locating offscreen controls. The old
text-only enhancement-hero assertion is intentionally replaced by the original photographic
editor-entry headline. Enhancement still opens its honest Coming Soon workspace. All protected
Compressor, Batch, History and Settings destination assertions remain intact.

- `greeting`: original photo has dominant hierarchy; AlphaPics mark unchanged; Edit Photo and
  Camera clear, four genuine contextual tools, protected essentials and real studio entries.
  No removed marketing image/ad, Video entry or fake cloud processing. Accept intentional redesign.
- `home_tools`: essentials and studio remain reachable with their original callback identities;
  same initial viewport on the large Pixel 8 host configuration is valid because essentials fit.
- `phase_d_home_narrow`: 360×640, primary actions and four tools visible, essentials legible.
  No clipped labels. Accept this portrait direction.
- `phase_d_home_landscape`: REJECT iteration 1. The proportionally tall hero scrolls branding away
  before reaching photo entry. Refine to a bounded landscape media/action composition.
- Large type: additional 1.5× typography/48dp Settings bounds check added; pending.

## Iterations 2–3 and exact approval

The 1.5× test genuinely failed because Settings shrank below 48dp. Header text now owns a
bounded flexible column while Settings retains its full target. Iteration 2 visual inspection
then rejected mid-word Camera/Background wrapping despite passing bounds tests. Iteration 3
uses stacked primary buttons and two-column tools at large font scales, with no font reduction.
Landscape uses a 190dp-high photo beside the entry buttons, keeping the header and tools visible.

Final focused run: `premium-phase-d-final-visual-review.log`, 7/7 tests, BUILD SUCCESSFUL 1m58s.
Ten comparisons: five protected references unchanged, two intentional Home changes, three new
adaptive captures. Each final actual was opened individually on 2026-09-15 before approval:

| Exact baseline | Approval reason |
|---|---|
| greeting.png | Original photo-first Home, correct routes/capability copy, no old marketing/ad. |
| home_tools.png | Protected essentials plus real studio tools visible and reachable. |
| phase_d_home_narrow.png | 360×640: primary entry, tools and essentials fit without clipping. |
| phase_d_home_landscape.png | 851×393: bounded photo beside buttons, branding/tools visible. |
| phase_d_home_large_type.png | 360×640 at 1.5×: Settings 48dp; full labels, stacked actions, scrollable tools. |

Only these five exact actual files are authorized for copying to references. No other reference
is changed by Phase D. Full gate now PASSED: `premium-phase-d-full-gate.log`, 15m27s,
413/413 tests, 92/92 images unchanged, lint 0 errors / 99 warnings, both compilations and
APK assembly successful. Phase D GREEN; evidence archived in phase-d-verified-2026-09-15/.

## Regression review scope

Home-only composition/catalog discoverability and existing route dispatch. Phase A–C render,
gesture, export processing, Room, compressor policies, ads/tokens and identity are not rewritten.
Original demo-photo provenance: `docs/design/alphapics-demo-photo-provenance.md`.
Host screenshots do not establish phone accessibility compliance, touch latency or real launch
performance. Physical-device validation remains required.
