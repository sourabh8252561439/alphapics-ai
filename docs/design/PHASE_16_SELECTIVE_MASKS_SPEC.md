# Phase 16 — Selective Adjustments + Reusable Masks

## Product intent

Phase 16 adds professional local adjustments to the existing photo editor without creating a
second editing workflow. The photo remains dominant. A compact `Selective` inspector owns a
bounded stack of re-editable masks, while all processing stays deterministic, offline, and shared
between the cached preview renderer and original-resolution export.

## Product Design decisions

- Append one `Selective` destination to the existing horizontally scrolling editor tool rail. The
  legacy tools retain their order and scroll positions, and Home is unchanged.
- Keep mask creation in a compact horizontal row: Brush, Radial, Linear, Person, Background.
- Show reusable mask layers as concise numbered chips. Selecting a layer exposes its geometry and
  adjustment bundle; it does not create another screen or modal.
- Put mask controls before adjustments so the interaction order reads naturally: choose region,
  refine region, adjust pixels.
- Use the existing premium black/navy surfaces, electric-blue focus border, cyan status copy, 40 dp
  minimum chips, existing typography, and the established slider component.
- Preserve automatic commit ergonomics. A completed brush stroke is one Undo step; a continuous
  slider drag is one Undo step; add, duplicate, invert, delete, and reset are explicit steps. There
  is no generic Apply/Cancel row.
- Keep automatic selections honest. `Person` and `Background` reuse the already bundled on-device
  person segmentation model. They do not claim generic object, animal, or product selection. A
  missing/failed person mask leaves the image unchanged and presents an explicit recovery action.

## Interaction contract

### Empty state

The inspector explains that masks are reusable and offers the five supported mask types. No fake
preview or fake processing starts before the user creates a mask.

### Brush mask

- Paint and Erase modes use the existing zoom-aware canvas coordinate conversion.
- The moving stroke is vector feedback and does not run the bitmap renderer on every pointer tick.
- Stroke release appends one bounded stroke to the active layer and commits one history entry.
- Size and feather use 1–40 and 0–100 ranges respectively.

### Radial and linear masks

- Radial exposes center, radius, feather, and rotation controls.
- Linear exposes start/end coordinates.
- The active geometry is drawn as a lightweight canvas guide while the tool is open.

### Person and background masks

- Both share a transformed `PersonSegmentationMask` with the existing Background tool.
- The inspector says `People only · On device` and provides `Analyze person` when a current mask is
  not available.
- Subject/background layers render as no-ops without a usable mask. Export follows the same rule
  and never invents a selection.

### Adjustments

Every mask carries Exposure, Contrast, Saturation, Temperature, Blur, and Sharpen. Values are
bounded by the model and are rendered in ordered reusable layers. Transparent pixels remain
transparent.

## Processing and safety

- Preview uses the existing cached 960 px source and latest-state-wins render pipeline.
- Export decodes the original source, normalizes orientation, applies geometry, and then invokes
  the same selective engine before later retouch/background/overlay stages.
- Stale/unpublished render results retain the stabilization pipeline's explicit disposal behavior.
- Maximums remain 12 layers, 96 strokes per layer, and 512 points per stroke.
- Failures remain local to the editor; source media is never mutated.

## Visual QA acceptance

- The canvas remains larger than the inspector and visually dominant.
- No clipping at Pixel 8 portrait qualifiers.
- Mask row, layer row, and two-column sliders remain compact and horizontally/vertically scroll as
  needed.
- The active mask and action hierarchy are obvious without relying on color alone.
- No generic Apply/Cancel controls are introduced.
- Existing editor baselines do not change solely because the new tool is appended to the rail.
