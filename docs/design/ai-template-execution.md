# AI template execution boundary

2026-09-22. Continue `design/premium-black-ui` from saved WIP `6bef2b8`; do not merge main.

## Product Design brief / before-code decision

The physical-device finding supersedes the prior color-look interpretation. All 29
curated AI-style cards represent planned image templates, not filter recipes. Preserve
their files, IDs, titles, category membership and original mapping as provenance. The
mapping's historical recipe column is no longer an execution contract.

Flow: existing Home / Looks / Portrait cards → dedicated template detail → appropriate
photo slot(s) → generation options. Pure black, existing typography/blue/purple accents,
dominant fitted sample photo, compact Back header, readable title/outcome, photo slots,
Generate / Watch an ad followed by Pro Generate / Unlock all effects & no ads.

Cloud generation is NOT connected. Every AI card says coming soon; detail repeats that
the sample is not a generated result. Both generation actions are disabled. Selection is
device-only; nothing is uploaded, no ad is requested, no entitlement/purchase is started,
and no result is fabricated. Intended outcome copy is explicitly future-facing. Couples
require two person photos; pets require a pet photo; other templates request one photo.
Photo loading/failure, missing template, unavailable gateway and handler errors have
explicit states. Back restores category/tab; no selected AI photo enters compressor/editor.

All four tab names remain Home / Looks / Portrait / Tools: this ticket is not a Home
redesign. Relabeling working device tools as AI Studio would imply unavailable capability.
Genuine color-look content is separately labeled in Tools;
only its typed local execution action can enter the existing filter/picker path.

## Engineering boundary

Explicit execution modes: LOCAL_COLOR_LOOK, CLOUD_AI_IMAGE, CLOUD_AI_VIDEO, COMING_SOON.
Only local mode may carry a preset ID. A single tested dispatch function selects a typed
local-picker action or AiTemplateDetail destination. Cloud video is a reserved mode, not
a newly exposed feature. An injected generation gateway is unavailable in production;
availability is checked again at submission before invoking any handler. No ad SDK,
billing, editor rendering or compression logic belongs to the new detail screen.

## Acceptance plan

- Unit: mode invariants; all 29 AI routes never target filters; local route does; gateway
  unavailable/invalid input/cancellation cannot cause success or side effects.
- Integration: actual MainActivity picker dispatch, AI selection isolation, Back restoration,
  local picker cancellation and one-Undo preset entry; existing editor flows retained.
- UI: Generate/Pro and busy-control states, photo load/error, unknown template, normal/narrow/large-font
  layouts; fresh Roborazzi evidence reviewed individually before exact baseline changes.
- This continuation runs only the seven directly affected test classes, their strict
  screenshot verification and `compileDebugKotlin`, per the latest implementation ticket.
  No full repository gate, lint, Android-test compile or APK build is authorized in this
  run. Those remain a separate next verification task; the earlier APK predates this fix.

The detail owns an Activity Result `GetContent` launcher and a saveable one/two-slot input
list. AI selection does not enter the existing editor/compressor picker callback. Bounded
Coil previews report load failure and ignore obsolete callbacks after replacement. The
default unavailable gateway is a remembered instance, not a new global singleton. A
future real gateway must also implement result handoff; this screen cannot invent one.

UpFoto screenshots were not accessible in this message; the user's stated interaction
pattern and existing native AlphaPics code are the design source. No proprietary visual
assets or pixel-for-pixel layout are copied. Physical-device retesting remains required.
