# Final AlphaPics discovery / launch — design-before-code gate

2026-09-15. Starts ONLY after the archived Phase D 413/413 / 92/92 full green gate.
Product Design is the primary screenshot audit/design workflow. Native Kotlin/Compose runtime.

## Grounding and limits

Current official [UpFoto listing](https://play.google.com/store/apps/details?id=ai.photo.enhancer.photoclear)
and store image viewer reviewed Sep 15 (listing updated Sep 7). Regional title differs; package
identity matches the exact requested reference. Observed: prominent photographic examples,
compact rounded media, a highly legible result/compare story. Store imagery is reference research,
not an installed-app interaction audit; no Android device is attached. Do not claim its live
navigation/launch was measured. The user's explicit discovery architecture supplies those flow
requirements. No proprietary images, icons, text or models are copied into AlphaPics.

Preserved MagicPath native-editor concept viewed: component 448080166233735168, revision
448081297940832256. Its black canvas, slim rail and restrained accents remain the existing
A–D foundation. No website, runtime design dependency or broad editor rebuild.

## Original implementation blueprint

1. Preserve D's original photographic editor entry, brand mark, camera and protected essentials.
   Add original local-look sections beneath essentials, not a replacement marketing/ad banner.
   Single black foundation, blue active actions, compact clear type, restrained 16–20dp corners.
2. Persistent discovery navigation: Home / Looks / Portrait / Tools. Keep it off the fullscreen
   editor/export workspaces. Category Back and tab Back return within discovery; preserve state
   when visiting a workspace. All tabs contain working capabilities, no fake destinations.
3. Data-driven catalog, reusable TemplateSection / TemplateCard, lazy horizontal previews and
   full adaptive category grids through See More. Curated editorial/portrait/travel/seasonal/
   monochrome/artistic local grades draw from stable existing recipes. Tool cards clearly say
   manual tool; no before/after claim for an unprocessed example.
4. Every look thumbnail is the real shared local rendering of the original bundled demo photo.
   Off-main, bounded source and cache; no UI-thread pixel work, unbounded bitmap list or network.
   Loading/error presentation is honest. Published bitmaps are not prematurely recycled.
5. Try Now → actual system photo picker → selected look in the existing editor → compare,
   intensity/edit → existing JPG/PNG/WebP/PDF export and installed-app/More share. Cancelling
   the picker stays in discovery without mutating the current photo. Initial look is one Undo
   step, not mislabeled Original, and is not reapplied after Undo or ordinary recomposition.
6. Original launch overlay: black window/background, original lens mark, short fade/scale,
   concise tagline and slim transition accent. Home composes beneath; no fake percent counter,
   artificial processing promise, network wait, repeated launch on rotation or long hold.
   Honor animation scale via Compose animation; no runtime dependency.
7. Portrait/Background/Collage/Product cards open their actual local workflows. Generative
   anime/avatars/couples/birthday transformations and cloud Enhance/Restore/Upscale are NOT
   implemented or disguised as local filters. No fake controls. Existing honest AI section stays.

## Self-review / tests before implementation

Pass: real capability mapping, no duplicate processor, protected route preservation, original
asset provenance, strict photo-only entry, no Home ad/Video, native-only architecture. Tests:
catalog ID/action integrity; real thumbnail pixels and bounded cache/cancellation; initial-look
Undo/Redo and export parity; category/tab/back and callback dispatch; launch completion/no replay;
small/landscape/large-type screenshots; full unchanged editor/protected regression gate. Inspect
each changed/new image individually before exact baseline acceptance. Phone validation remains
separate from host results. Status: implementation and host verification GREEN 2026-09-21;
426/426 tests, 97/97 screenshots, lint 0 errors and fresh signed debug APK. Evidence:
`../testing/final-discovery-verification.md`. Physical-device verification remains required.
