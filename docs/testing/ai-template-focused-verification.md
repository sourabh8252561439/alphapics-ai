# AI-template routing: focused verification

2026-09-22, `design/premium-black-ui`, continuing `6bef2b8`.

Scope: typed discovery dispatch, dedicated AI detail, photo selection isolation, honest
unavailability, existing local-filter entry, Back/navigation and responsive detail layout.
No Home redesign, engine work, backend, entitlement or payment integration.

## Individual screenshot review / exact acceptance whitelist

Reviewed actual captures individually before copying any reference. Only these eleven
files under `app/src/test/screenshots` are accepted; no bulk recording or threshold change.

| Reference | Intentional difference and review |
| --- | --- |
| `discovery_category.png` | Trending description and card captions explicitly identify unavailable AI templates. Existing photos, grid, scrolling and navigation retained. |
| `discovery_landscape.png` | Same AI availability copy in the existing landscape grid. Persistent navigation remains separate from scrollable photos. |
| `discovery_large_type.png` | AI availability copy wraps at 320dp / 1.5 font scale. Single-column photo layout and reachable bottom navigation retained. |
| `discovery_portrait.png` | Separates planned AI portraits from working Portrait Retouch. New copy wraps without overlap; portrait photos and tool entry retained. |
| `premium_black_looks.png` | Removes misleading local-look promise from AI cards; coming-soon captions visible. Existing photo rails unchanged. |
| `premium_black_tools.png` | Existing six tool entries retained; genuine Natural color entry appears separately under Color looks / On-device. |
| `premium_black_inspiration.png` | Local-only confirmation now illustrates Natural color, not an AI template. Correct photo is decoded; local disclosure and working Use color look CTA remain. |
| `ai_template_detail.png` | New 393x851 detail: fitted sample, planned-style label, outcome/guidance, photo entry, unavailable explanation and both disabled generation options. |
| `ai_template_actions.png` | New normal-size generation-options capture. All content fits without scrolling on this viewport; same layout as detail is intentional. |
| `ai_template_narrow.png` | New 320x640 detail scrolled to actions; pinned Back, complete CTA text and unavailable copy fit without horizontal overflow. |
| `ai_template_large_type.png` | New 320x640 / 1.5 font-scale detail scrolled to actions; both photo slots and wrapping CTA subtitles remain usable. |

`alphapics_launch.png` is unchanged and must not be replaced. Other repository screenshots
are outside this focused run; no unseen Home references are accepted here.

## Verification history

- `ai-template-focused-1.log`: app compilation passed; 37/39 checks passed. Two new
  narrow/large-font checks caught the Back control's measured size below 48dp. Production
  control was corrected to 48dp; assertions were retained.
- `ai-template-detail-2.log`: corrected detail checks passed 7/7; sample prominence and
  CTA typography were individually inspected. No other screen was restyled.
- `ai-template-focused-final.log`: **41/41 passed**, seven classes, **0 failures/errors/skips**;
  **12/12 strict Roborazzi captures unchanged against the individually reviewed references**.
  `compileDebugKotlin` passed. BUILD SUCCESSFUL in **1m32s**, 34 tasks (8 executed, 26 up-to-date).
  No assertions, screenshot thresholds, worker settings or protected processing code changed.

| Focused class | Passed |
| --- | ---: |
| `TemplateExecutionTest` | 8 |
| `DiscoveryCatalogTest` | 2 |
| `PremiumBlackCatalogTest` | 1 |
| `AiTemplateDetailTest` | 7 |
| `AlphaPicsNavigationTest` | 12 |
| `DiscoveryExperienceTest` | 9 |
| `DiscoveryPickerFlowTest` | 2 |

Executed `:app:compileDebugKotlin :app:testDebugUnitTest` with those seven explicit
`--tests` filters, `-Proborazzi.test.verify=true`, `--no-daemon`,
`--no-configuration-cache`, `--no-parallel`, `--max-workers=1`. This is not a claim
that the entire repository suite has been rerun.

Logs preserve native host image-decode cancellation / InterruptedIOException output during
UI disposal (`DiscoveryExperienceTest` / Coil / Robolectric BitmapFactory decode). The final
worker completed successfully; output is not suppressed or relabeled as device performance evidence.
Physical-device navigation/picker retesting remains required. Full regression gate, lint,
Android-test compilation and a fresh APK are explicitly deferred by this ticket.

## Focused change manifest

Production (paths under `app/src/main/java/com/example/`):

- `MainActivity.kt`: typed dispatch and dedicated destination integration only.
- `discovery/TemplateExecution.kt`: unavailable gateway instance, no new singleton.
- `ui/alphapics/navigation/AlphaPicsDestination.kt`: AI detail destination.
- `ui/alphapics/home/AlphaPicsHomeScreen.kt`: AI dispatch bypasses local confirmation; honest copy.
- `ui/alphapics/home/DiscoveryComponents.kt`: local-only confirmation and genuine local look entry.
- `ui/alphapics/discovery/AlphaPicsAiTemplateDetailScreen.kt`: new dedicated detail.

Tests (paths under `app/src/test/java/com/example/`):

- `editor/TemplateExecutionTest.kt` (new).
- `editor/DiscoveryCatalogTest.kt`.
- `editor/PremiumBlackCatalogTest.kt`.
- `ui/alphapics/AiTemplateDetailTest.kt` (new).
- `ui/alphapics/AlphaPicsNavigationTest.kt`.
- `ui/alphapics/DiscoveryExperienceTest.kt`.
- `ui/alphapics/DiscoveryPickerFlowTest.kt`.

Evidence: the eleven screenshot references listed above; `PROJECT_STATE.md`;
`docs/design/ai-template-execution.md`; this report; and the three named focused-run logs.
Local diff review found no changes to stable engines, assets/mapping, build configuration,
application identity/version, launcher, ads, token logic, storage or export/share.
