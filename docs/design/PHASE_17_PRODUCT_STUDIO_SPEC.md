# Phase 17 — Product Studio

## Product intent

Product Studio is a dedicated, photo-first local workflow for preparing consistent marketplace and
catalog images. It reuses the already verified Batch Studio selection, progress, isolation, preview,
export, and Undo/Redo foundations; Batch Compress remains the default protected batch workflow.

## Product Design decisions

- Enter Product Studio from the editor's existing empty-state utility area without adding or
  rearranging Home content. Product Studio provides a direct return to Batch Studio; the protected
  Batch Studio header and its Batch Compress link remain visually and functionally unchanged.
- Preserve one dominant first-photo preview, a compact item rail, and a contextual bottom inspector.
- Keep the product rail task-oriented: Crop, Resize, Canvas, Background, Logo, Watermark, Text,
  Convert, Preset. The original Batch Studio still exposes only its existing six tools in their
  existing order.
- Use concise marketplace ratio labels alongside neutral ratios. Marketplace is a named 1:1 preset;
  Etsy 4:3, 3:4, 4:5, 9:16, and 16:9 remain explicit and deterministic.
- Make background capability honest: replacement is people-only through the bundled local segmenter.
  Original background stays the default; no generic product/object cutout is implied.
- Keep the same premium black/navy surfaces, electric-blue primary action, cyan status copy,
  restrained violet, established typography, and 40–48 dp touch targets.

## Processing contract

- Crop occurs before resize and preserves original-source pixels for final export.
- Canvas expands rather than stretches content, applies the selected ratio, then optional padding and
  five-position alignment.
- Solid/photo/transparent replacement uses the bundled person confidence mask. Failed or absent
  person analysis fails only that item with an honest message; later batch items continue.
- Logo, watermark, and independent product text are separate layers and can be used together.
- Preview is bounded to a 720 px long edge and is cancelled by Compose when newer settings arrive.
- Final output uses the original URI, normalized EXIF orientation, bounded dimensions, MediaStore,
  per-item progress, and cleanup of temporary bitmaps and failed pending output rows.

## Visual QA acceptance

- The photo canvas remains dominant over the inspector.
- Product/Batch navigation and local/people-only scope are clear in the top bar and background panel.
- No control clips at Pixel 8 portrait qualifiers; long tool and ratio rails scroll horizontally.
- Existing Batch Studio screenshots remain unchanged.
- Only new Product Studio baselines may be recorded after individual inspection.
