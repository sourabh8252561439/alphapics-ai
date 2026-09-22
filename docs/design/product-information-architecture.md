# ADR: Canonical product capabilities and surface ownership

Status: accepted for implementation. Date: 2026-09-22. Starting point: `7b5c997`.

## Decision and constraints

Keep the navigation and processing engines; introduce one typed capability registry for
consumer title, description, route, availability and allowed surfaces. Legacy feature IDs
adapt to this metadata. Template descriptors derive from the protected DiscoveryCatalog and
its execution contract. No backend, entitlement, performance project or discovery redesign.

| Capability / content | Primary owner | Explicit secondary placement |
| --- | --- | --- |
| Edit Photo; Camera input | Home photo entry | Editor empty photo input |
| Adjust, Looks, Crop, Heal, Portrait Retouch, Background, Detail, Create, Selective | Editor rail | Portrait Retouch and Background only: Home quick actions |
| Edit History | Secondary editor actions | None |
| Magic Eraser | Unavailable secondary editor capability | Not shown as an available action |
| Compress Photo, Batch Compress, Resize / Convert / Info, Collage, Product Studio, Compression History, Batch Studio | Utilities | Collage only: Home quick action |
| Browse tools | Home gateway | Opens the same utilities catalog as Tools |
| Curated AI templates | AI Filters | Home discovery; portrait subset in AI Portraits |
| Planned larger AI workflows | Reserved AI Studio registry | Not exposed as working features |

Home: primary gallery/camera entry, three quick actions, existing AI rails and one tools
gateway. No Everyday essentials / More ways to edit / duplicate enhancement tool inventories.
AI Portraits is discovery only. Existing tab IDs remain stable; labels distinguish AI Filters
and AI Portraits. Tools is the single utilities catalog, shared by its tab and typed gateway.

## Terminology and duplication rules

- Looks = local color presets; AI Filters = unavailable cloud templates.
- Heal = working brush/healing tools; Portrait Retouch = face/skin/reshape/makeup.
- Background = one person/background workspace, not two remove/replace products.
- Create = text/draw/shapes/stickers/frames/watermark. Internal `text` ID stays stable.
- Edit History = session operations; Compression History = persisted compression outputs.
- Secondary placement must be declared in registry metadata, never composed as a new list.
- UI accepts a descriptor, not an override title/description. Utility tiles, compact quick
  actions, photo discovery cards, primary photo entry and editor rail items stay distinct.
- Product Studio routes to the existing PRODUCT mode; Batch Studio and Batch Compress do
  different jobs and keep their own canonical entries.

## Migration / trade-offs

Rejected per-composable hiding/renaming: smaller initial diff but perpetuates duplication.
Rejected navigation/engine rewrite: unnecessary regression risk. Adopted a metadata adapter:
legacy constants/IDs remain for callers; Background aliases share a workspace; Resize and
Convert aliases share the combined utilities entry (tabs still support explicit deep links).
Engine tool IDs remain unchanged. Empty editor retains photo/camera only; Edit History moves
off the primary rail into a secondary menu. Planned AI Studio concepts remain metadata only.

## Focused validation plan

Unit invariants: unique IDs/aliases, canonical routes/copy, allowed placement, AI/local
separation, utility completeness and editor-only rail. Integration: Home/utilities callbacks,
Back, local look application, AI detail route, PRODUCT mode, empty editor and secondary history.
Review changed captures individually at normal/narrow/large font; compileDebugKotlin.
No full repository gate, lint, APK or main merge in this run. Commit/push then stop.
