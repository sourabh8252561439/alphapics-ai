# AI template execution boundary

2026-09-21. Continue `design/premium-black-ui` from `80e7c27`; do not merge main.

## Product Design brief / before-code decision

The physical-device finding supersedes the prior color-look interpretation. All 29
curated AI-style cards represent planned image templates, not filter recipes. Preserve
their files, IDs, titles, category membership and original mapping as provenance. The
mapping's historical recipe column is no longer an execution contract.

Flow: Home / AI Filters / AI Portraits → dedicated template detail → appropriate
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

The fourth tab stays Tools, because relabeling working device tools as AI Studio would
imply unavailable capability. Genuine color-look content is separately labeled in Tools;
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
  unavailable/invalid input/double-tap/cancellation cannot cause success or side effects.
- Integration: actual MainActivity picker dispatch, AI selection isolation, Back restoration,
  local picker cancellation and one-Undo preset entry; existing editor flows retained.
- UI: Generate/Pro states, photo load/error, unknown template, normal/narrow/large-font
  layouts; fresh Roborazzi evidence reviewed individually before exact baseline changes.
- Full unit/Robolectric, strict Roborazzi, lint (0 errors), Android-test compile, forced
  fresh assemble; package 25.0 (25), signing and asset integrity checks before push.

UpFoto screenshots were not accessible in this message; the user's stated interaction
pattern and existing native AlphaPics code are the design source. No proprietary visual
assets or pixel-for-pixel layout are copied. Physical-device retesting remains required.
