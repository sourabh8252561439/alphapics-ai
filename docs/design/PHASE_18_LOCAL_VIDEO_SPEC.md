# Phase 18 — Local Video Studio

## Product intent

Local Video Studio is a separate, offline-first workspace for practical video edits and export. It
does not share mutable state or rendering code with the stabilized Photo Editor and does not imply
cloud AI, generative video, or image-to-video capability.

## Product Design decisions

- Enter from the editor's existing empty-state utility area so Home and the intentionally removed
  Home banner remain untouched.
- Preserve a dominant 16:9 media canvas, a minimal top bar, one compact horizontally scrolling tool
  rail, and one contextual inspector. Export stays explicit and visible.
- Use the established deep black/navy surfaces, electric-blue primary action, restrained cyan/violet
  accents, premium typography, and at least 44 dp interactive targets.
- Keep trim and split time controls numeric and deterministic; selected start/end times remain visible.
- Keep unsupported capability honest. Media3 hard cuts are supported; crossfade is labelled
  unavailable because Media3 Composition does not currently crossfade audio/video tracks.
- Keep GIF creation labelled unsupported: the platform and selected audited Media3 stack do not
  provide an animated GIF encoder. Frame export remains fully available.

## Processing contract

- Source inspection reads duration, dimensions, rotation, audio/video tracks, and a bounded preview
  frame without loading an entire video into memory.
- Final MP4 export uses the original URI through Media3 Transformer; trim, crop, rotate, aspect,
  speed, mute, color/filter effects, text, sticker, and optional music are represented in one
  immutable export plan.
- Split exports two independently validated clips. One failed segment does not leave a pending
  MediaStore row.
- Audio extraction copies or transforms the source audio to an audio-only output and reports
  honestly when no audio track exists.
- Frame export uses the original source at the requested timestamp. Preview work never replaces
  original-source export.
- Cancellation stops Transformer and deletes temporary files/pending output rows. Export work stays
  off the Compose UI thread.

## Visual QA acceptance

- The media canvas remains visually dominant at Pixel 8 portrait dimensions.
- Empty, loaded/trim, and unsupported-state copy fit without clipping.
- Tool rail and inspectors are compact, scroll when needed, and never obscure the primary export.
- Existing Home, Photo Editor, Batch Studio, and Product Studio screenshots remain unchanged.
- Only new Local Video Studio baselines may be recorded after individual inspection.

