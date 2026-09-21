# Premium-black verification — 2026-09-21

Continuation from `design/premium-black-ui` / `ba3c657`, based on verified main `e976c01`.
The 29 curated originals, their mapping, and optimized WebP bytes were not changed in this
continuation. Product Design's hierarchy, density, consistency and honest-action criteria
guide native screenshot review; no new web/runtime prototype or image generation was used.

## Scope and protected-system review

- Black canvas/chrome, neutral supporting surfaces, existing blue/purple action accents.
- Home, Looks, Portrait and Tools retain their four-tab navigation and actual destinations.
- Inspiration detail explicitly applies color/tone only; it does not recreate people, poses,
  clothing or backgrounds. Gallery dispatch occurs only after **Use color look**.
- `BatchStudioEngine.kt`: only the background-photo validation message changed.
- `LocalVisionProcessor.kt`: only the mask-dimension validation message changed.
- `AlphaPicsLocalVideoScreen.kt`: three consumer-copy changes; no playback/export/gesture changes.
- No changes to compressor algorithms, batch limits, Room/migrations, history persistence,
  token/ad logic, renderer/filter recipes, permissions, package/version or signing configuration.
- A case-insensitive whole-word search of all main Kotlin/XML sources leaves Local/local only
  in internal names, variables and comments, not user-facing copy.
- Fifteen superseded density-specific launcher WebPs were removed; adaptive and legacy XML
  now share the symbol-only vector. These old files remain recoverable in Git. Marketing
  originals and curated source images remain intact. Launcher label: AlphaPics; app: AlphaPics AI.

## Focused recovery (no assertion or threshold weakening)

- Focused run 1: 21/24 passed. The old hero-copy assertion was replaced with assertions for
  all three actual curated hero photos. The old immediate-card-dispatch assumption was
  corrected to require the explicit color-look CTA, including no-dispatch-before-confirmation.
- Legacy icon SDK 25 resolves the correct two-layer/vector resource, but that host graphics
  mode cannot rasterize it for a pixel assertion. SDK 25 now checks the actual layer/color
  properties; a separate native SDK 36 test also renders the same legacy XML and verifies
  its black pixel background. Adaptive rendering, launcher label and application ID are tested.
- Focused run 2: 37/38 passed. One new interaction test matched the same card in two rails;
  its selector now targets the Trending ancestor. The production action was correct.
- Focused run 3: **38/38 passed**, nine classes, zero failures/errors/skips, BUILD SUCCESSFUL
  in 4m25s (`premium-black-focused-3.log`). Includes real picker dispatch, all 29 category
  entries, six Portrait collections, Back/restoration, large type and landscape navigation.
- Professional now follows Trending before Fashion Elite, avoiding immediate repetition of
  the first Trending subjects. No asset mapping, recipe or category membership changed.
- Individual image review caught the whole-card rounded clip cutting the first caption
  glyph at its lower corner. Rounding is retained on the photo only; text is no longer
  clipped by the card corner. Launch branding also uses the exact in-app name AlphaPics AI.

## Visual acceptance policy

Use comparison captures first. Inspect each changed/new actual individually and document
the exact accepted reference and reason before copying it. Never mass-record references.
Unchanged references remain untouched. Image readiness, real action assertions, screenshot
tolerances and production animations remain enforced.

## Gate and artifact

Pending focused rerun, individual visual acceptance and full final gate. Do not treat the
previous Discovery APK as the completed premium-black artifact.

## Device boundary

Host tests cannot certify phone smoothness, TalkBack, OEM launcher masks, system-bar insets,
real Gallery/Camera permissions, Save/Share, ad services or physical-device memory behavior.
Physical-device verification remains required before release readiness.
