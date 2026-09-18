# Premium upgrade — design/engineering gate, 2026-09-08

Authority: `C:/Users/USER/Downloads/Aadvanced prompt.txt`, read completely. Continue the
verified Phase 1 dirty tree; no reset or recreation. Order A → B → C → D. This document
records Phase A decisions before implementation, not completion of the later phases.

## Reference and design capability evidence

Product Design audit workflow used with fresh native Roborazzi captures on 2026-09-08
(`premium-phase-a-before.log`, successful). Actual captures in `app/build/outputs/roborazzi`
were opened individually for Adjust, HSL, grading, Portrait Features, Background Solid,
and Product Studio. Existing accepted Phase 1 screenshots remain the comparison reference.
Other captured surfaces will be reviewed before their own implementation phase.

Primary reference: https://play.google.com/store/apps/details?id=com.linecorp.b612.android&pcampaignid=web_share
Exact Android listing opened in the in-app browser; update date shown September 1, 2026.
Opened the published Body and filter-browser screenshots. Observed a dominant photo,
compact contextual black rail, a thin single slider, and category/thumbnail hierarchy.
These are published reference images, NOT a hands-on performance test of B612. A visible
August 31, 2026 review alleges unwanted edits on tool entry and poor reset behavior:
useful as a failure case to avoid, not verified evidence of the app's internals.
SNOW's official B612 page: https://b612.snow.me/ . No proprietary visuals/code are copied.

MagicPath skill is installed but no callable connector is exposed after tool/resource
discovery. User-authorized fallback: Product Design + reference research + native QA.
No web prototype, framework conversion, paid dependency, or MagicPath runtime is introduced.

## Findings and original native design

- Preserve Phase 1's full-width uncapped canvas, 48dp top bar, 56dp tool rail, Tools toggle,
  instant zoom label and black surfaces. These are already implemented, not fresh claims.
- HSL and Grade divide the available width into three small tracks. Replace with one
  full-width active parameter, compact Hue/Saturation/Luminance selectors, and semantic
  channel/range selection. A selection must never change image pixels or history itself.
- Keep the inspector bounded and scrollable on compact/landscape screens. Visible tracks
  remain 2dp; controls retain accessible touch targets and text labels.
- Remove Histogram UI and its unconditional Adjust analysis. Keep the standalone analysis
  engine/tests for existing non-UI consumers; do not alter export or persisted edit state.
- HSL's fixed 45-degree squared influence dilutes the selected channel and overlaps nearby
  neutral channels. Use smoothly interpolated neighboring hue centers, full strength at
  each center, stronger ±45° hue / ±45% luminance, positive saturation toward available
  headroom, exact neutral/alpha preservation. Verify all eight channels and remote isolation.
- Grading should have a clearer chroma range while retaining tonal masks and a true zero.
- Cache per-render HSL lookup/neutral decisions; avoid repeated eight-channel work per pixel.
- Inspect studio continuous previews for cancellation starvation. Use live coalescing only
  during a drag; clear the epoch at release/Undo/source transitions to preserve strict results.

## Phase boundaries and acceptance

A: performance/color/control changes above, focused pixel/render/history/crop/gesture tests,
host timing separated from device claims, individual visual comparisons, full green gate.
B: filter family/preset architecture and real portrait/beauty/makeup paths, with an explicit
working/partial/unsupported ledger. Never make unavailable face tools clickable placeholders.
C: background format/color/photo controls, old studio modernization, hide Local Video routes.
D: original premium Home and final visual consistency. No Home changes during A or B.

Each phase must document real processing, preview/export parity, Undo, offline/error/cancel
behavior and verification. Existing protected compressor/Batch processing/Room/History,
ads/tokens, permissions, identity/signing and camera/gallery/save/share are preserved.
No attached physical device was present at the Phase 1 handoff. A new ADB check is required
before any device claim. Final APK is only ready after the latest full gate and fresh build.
