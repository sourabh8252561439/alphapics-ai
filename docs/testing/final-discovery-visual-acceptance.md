# Final discovery acceptance — 2026-09-20

Scope: finish the interrupted Discovery/Home task after A–D; not the new audit PDF's P0/P1/P2 work.
Recovered branch: `wip/final-discovery-recovery`, implementation checkpoint `4252af3`.

## Focused verification

`final-discovery-visual-review-3.log`: BUILD SUCCESSFUL, 3m49s; 20/20 tests, six classes,
zero failures/errors/skips. Includes real picker cancellation/success, selected-photo picker
entry, return navigation, category scrolling, system Back, restored launch state, initial-look
Undo/Redo without reapplication, exact thumbnail pixel parity, bounded cache and cancellation.
The earlier launch assertion used a paused clock for ordinary recomposition. Its timing/absence
assertions were retained; normal clock idling resumes only after the timed launch checks.

## Exact visual acceptance

Product Design screenshot-led review, native Compose/Roborazzi. No record-all command and no
tolerance/assertion reduction. Iteration 2's Home tools capture was rejected because thumbnails
were still loading. Iteration 3 waits for actual published previews. Large-type previews now keep
the source aspect ratio instead of cropping the head. Each final image below was inspected;
the final four adaptive/category captures completed the interrupted review on resumption.

| Reference | Accepted intentional difference |
|---|---|
| greeting.png | Preserved photo entry/branding/essentials; local-look rail and persistent discovery navigation. |
| home_tools.png | Restored scroll position, loaded local recipes, preserved utility routes and honest cloud status. |
| phase_d_home_narrow.png | Existing 360dp layout preserved above the new bottom navigation; remaining content scrolls. |
| phase_d_home_large_type.png | Existing large-text entry preserved; bottom tabs remain legible and tools scroll. |
| phase_d_home_landscape.png | Existing landscape photo entry preserved; fixed bottom navigation reduces scroll viewport. |
| discovery_category.png | Real recipe pixels, two-column lazy grid, readable labels, last item reachable. |
| discovery_portrait.png | Real local looks and real portrait-editor entry, without generative claims. |
| discovery_landscape.png | Adaptive five-column grid, stable navigation, all ten looks reachable. |
| discovery_large_type.png | One-column 1.5x text layout, uncropped photo proportions, navigation and last item reachable. |
| alphapics_launch.png | Short black branded transition; completion, recomposition and restoration assertions pass. |

Only those ten exact actual files are accepted (five changed and five new). Enhancement,
Settings, Compressor, Batch and History screenshots are unchanged in the focused comparison.
All other references remain untouched. Full repository verification is recorded separately.

Full-gate follow-up: `discovery_portrait` exposed a 0.0018867191 pixel-fraction difference
confined to a transient ripple on the previously tapped Looks tab. The reference had been
captured during that animation; content, typography and photo pixels matched. Advancing the
Compose and platform clocks was insufficient for the native RenderThread ripple. The final test
keeps all real touch/callback assertions, restores saved state, additionally asserts Portrait is
still selected, awaits real thumbnails, then captures the idle restored screen. Only this settled
Portrait reference is re-reviewed/replaced. Production ripple feedback, original assertions and
screenshot thresholds remain intact; no animation is disabled.

2026-09-21 final reference review: the restored-state run passed 7/7 discovery tests,
lint, assembly and Android-test compilation. Its Portrait actual and comparison were
inspected individually: the 0.0032621403 changed-pixel fraction is confined to the old
Looks-tab ripple; photos, content and layout match. Accept only this settled
`discovery_portrait.png`. The other four focused captures already match their references.
Full verification follows this specific reference correction; comparison-mode success
alone is not treated as screenshot-verification success.

Final acceptance GREEN 2026-09-21: `final-discovery-full-gate-2.log` passed all 426 tests
and verified all 97 screenshots, including the corrected Portrait reference, with no
changed/added comparison results. Lint has 0 errors / 100 warnings; app and Android-test
compilation passed. Fresh forced APK assembly and signature/manifest checks also passed.
No production source changes or additional baseline changes were necessary during this
final continuation. See `final-discovery-verification.md` for artifact and gate details.

## Regression boundary and limitations

Discovery uses the existing filter processor on a bounded 240px source, off the main thread,
serialized through a mutex, with a 24-entry cache. Unpublished working images are recycled on
failure/cancellation; published/evicted images remain GC-owned so active views cannot read a
recycled bitmap. Initial recipes are one real editor history step; existing export/render code
and protected compression, database, ads/tokens, signing and application identity are preserved.

The existing demo asset remains intentional for this task. Category-specific photography and
the separate audit PDF's other proposals are explicitly deferred by the user, not silently
claimed complete. Host screenshots/tests do not prove physical-device latency, accessibility,
camera/provider behavior or release readiness. Phone verification remains required.
