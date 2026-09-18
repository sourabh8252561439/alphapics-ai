# AlphaPics AI — Phase 14 Portrait / Beauty Specification

Status: implementation-ready design contract, 2026-08-30

## Product boundary

Phase 14 adds safe, deterministic portrait finishing to the existing native photo editor. It
does not add cloud processing, face generation, identity reshaping, automatic face detection,
landmarks, person segmentation, or background cutout. Those capabilities are not simulated;
local ML evaluation remains Phase 15 / LOCAL-L.

The completed Home is not changed. The existing `Portrait Retouch` feature may route into the
editor's Portrait tool, but the Home layout, cards, spacing, copy, ordering, and assets remain
untouched.

## User journey

1. The user opens Portrait Retouch or selects Portrait in the editor rail.
2. A large photo canvas remains dominant. A visible, non-exporting oval guide shows the manual
   face region, with restrained eye and smile markers.
3. In `Frame`, the user aligns the guide using center, width, and height controls. The UI states
   clearly that alignment is manual and local; it never claims that a face was detected.
4. In `Skin`, the user applies edge-protected smoothing, subtle face light, and restrained warm/
   cool face tone.
5. In `Features`, the user brightens the guide-derived eye regions and selectively brightens
   neutral teeth pixels. A Blemish brush action opens the already-functional Retouch blemish tool.
6. In `Focus`, the user applies a feathered oval portrait-focus blur. Copy explicitly says that it
   is a manual focus region, not subject segmentation.
7. Reset, Cancel, Apply, editor Undo/Redo, Before/After, source-resolution export, Save, and Share
   retain their existing behavior.

## Information architecture and interaction

- Main editor rail: add one `Portrait` item beside Retouch, using the existing original AlphaPics
  glyph system and current 68 × 66 dp touch card.
- Context inspector: one compact header, four horizontally accessible tabs (`Frame`, `Skin`,
  `Features`, `Focus`), no dashboard cards, and the existing pinned Cancel/Apply action row.
- Inspector height remains within the existing 152–248 dp workspace contract. Controls scroll
  inside the inspector if necessary; the photo canvas is never collapsed to fit settings.
- Sliders reuse `AlphaPicsValueSlider`; chips reuse `EditorChoiceChip`; colors, type, borders,
  radii, and spacing come only from the current AlphaPics design tokens.
- The face guide is cyan/white at controlled opacity, has no glow-heavy decoration, never exports,
  and is hidden while viewing Original.
- Applying changes creates the named `Portrait finish` history checkpoint. Cancel restores the
  committed portrait state. Reset affects only portrait controls.

## Local processing contract

- A bounded normalized `PortraitFrame` defines the manual face ellipse.
- Skin smoothing uses an edge- and color-difference-protected local average inside the face ellipse,
  excluding the derived eye and mouth regions. Maximum blending remains deliberately restrained.
- Face brightness and tone are subtle, feathered adjustments confined to the face ellipse.
- Eye brightness is confined to two guide-derived elliptical regions.
- Teeth brightness targets low-saturation, sufficiently luminous pixels inside the guide-derived
  mouth region so lips and strongly colored pixels are not indiscriminately whitened.
- Portrait blur uses a feathered inverse face ellipse and is labelled as manual focus blur. It does
  not claim hair/body segmentation.
- No geometry warp or face reshaping is present, so facial identity and proportions cannot change.
- Preview and export call the same renderer after global tone/effects and before manual Retouch.
- Processing preserves alpha, reports progress, checks cancellation, and uses bounded row buffers
  plus one immutable source bitmap rather than full-frame managed pixel arrays.

## States and honest copy

- Empty: `Choose a portrait` and explain that adjustments start only after a local photo is opened.
- Ready: `Manual face guide · On device`; the guide is visible.
- Processing: existing editor preview lifecycle; no fake percentage or AI scan.
- Error: existing editor source/export error states; source remains unchanged.
- Coming later: no automatic face detection or subject cutout badges. The Focus panel says
  `Manual oval focus · no subject cutout`.

## Visual QA acceptance

- Realistic test portrait, not a logo or placeholder, fills the canvas cleanly.
- Face guide aligns to the visible face without obscuring the eyes or smile.
- Selected tool and selected contextual tab are visible without ambiguous offscreen state.
- No control label clips; Reset/Cancel/Apply remain visible; minimum interactive targets remain at
  least 40–44 dp where the current component system provides them.
- Four Roborazzi states cover Frame, Skin, Features, and Focus and are inspected at Pixel 8 size.
- Home baseline is not recorded or modified.

## Working versus deferred

Working in Phase 14: manual face frame, local skin smoothing, face light, face tone, eye light,
selective teeth light, manual portrait-focus blur, existing manual blemish brush handoff,
preview/export parity, Undo/Redo, Before/After, Save, and Share.

Deferred honestly: automatic face/eye/mouth detection, face landmarks, skin segmentation, person
segmentation, true subject-aware portrait blur, automatic background removal, and every form of
face reshaping or identity alteration.
