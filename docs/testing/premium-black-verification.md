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

The interrupted full comparison completed successfully: **433/433 tests**, 97 classes,
zero failures/errors/skips, BUILD SUCCESSFUL in 13m26s (`premium-black-full-compare.log`).
Its 76 changed references and five new captures were individually reviewed and explicitly
documented in `premium-black-visual-acceptance.md` before copying those exact actuals.
The 21 unchanged references were left untouched. No further production fix was needed.
The strict full gate **PASSED** in 13m51s (`premium-black-final-gate.log`):

| Check | Final result |
| --- | --- |
| Full unit/Robolectric suite | 433/433; 97 classes; 0 failures/errors/skips |
| Strict Roborazzi verification | 102/102 unchanged against reviewed references |
| App Kotlin compilation | Passed |
| Android-test Kotlin compilation | Passed |
| Lint | Passed; 0 errors, 96 warnings |
| Gate debug assembly | Passed |

```powershell
.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest :app:verifyRoborazziDebug :app:lintDebug :app:assembleDebug :app:compileDebugAndroidTestKotlin --no-daemon --no-configuration-cache --no-parallel --max-workers=1
```

The earlier 38/38 focused result is preserved, not redundantly repeated. No additional
production/test-code fix was needed. No assertion, tolerance, test or animation was
disabled. Forced fresh `assembleDebug --rerun-tasks` **PASSED** after the green gate:
**39/39 tasks executed, 1m52s**, `premium-black-fresh-apk.log`.

```powershell
.\gradlew.bat :app:assembleDebug --rerun-tasks --no-daemon --no-configuration-cache --no-parallel --max-workers=1
```

## Final fresh APK

- Exact path: `F:\ALPHAPICS AI PROJECT\app\build\outputs\apk\debug\app-debug.apk`
- Filename: `app-debug.apk`
- Built: **2026-09-21 20:27:59 +05:30** (after the final green gate)
- Exact size: **114724402 bytes**
- SHA-256: `82094F4D122275C126BA772C47C816983C1E2488972ECED890DF63E7FBFD5E47`
- Packaged applicationId: **com.aistudio.imagecompressor.qvzkw** (unchanged)
- versionName: **25.0**; versionCode: **25**; variant: **debug**, debuggable
- minSdk: 24; targetSdk: 36
- Packaged application label: **AlphaPics AI**; launcher activity label: **AlphaPics**
- `aapt dump badging` and output metadata agree on package/version/variant.
- `apksigner verify --verbose --print-certs`: **Verifies**, APK v2, one RSA-2048 Android Debug signer.
- Signer certificate SHA-256: `7715c1e6a0d5cccd16a770472fe5bc3128ade73a4cdc19f64b34dd302b1d0f1e`.
  This exactly matches the verified main APK; signing configuration is unchanged.
- Both packaged legacy launcher XMLs parse as layered drawables; both API-26 resources
  parse as adaptive icons with foreground/background/monochrome references. No obsolete
  launcher WebP remains packaged. API-25/native adaptive resource tests already passed.
- All **29** packaged curated WebP payloads hash-identically to the preserved source assets.
- APK is a local build artifact, not committed to Git. Final source is `556317c`; only
  reviewed goldens, documentation and verification logs changed in this continuation.

Existing nonblocking build diagnostics remain visible: SDK XML-version mismatch,
missing `google-services.json` under the existing WARN policy, annotation-target warning,
and two deprecated LocalVideo builder calls. No service credentials or release-service
readiness is claimed. Lint warnings were not suppressed to achieve the green result.

## Device boundary

Host tests cannot certify phone smoothness, TalkBack, OEM launcher masks, system-bar insets,
real Gallery/Camera permissions, Save/Share, ad services or physical-device memory behavior.
Physical-device verification remains required before release readiness.

## Continuation integrity checks

- Resumed clean `design/premium-black-ui` at `556317c`; did not reset or reimplement work.
- Verified all 29 original SHA-256 hashes against the preserved asset report. Verified
  all 29 optimized WebPs byte-for-byte using their Git blobs at `ba3c657`: **1,207,768 bytes**.
  The 29-row mapping and report have no diff from that checkpoint. Originals remain untracked.
- Production/test Kotlin is unchanged in this final-verification continuation. Relative to
  main `e976c01`, protected BatchStudioEngine and LocalVisionProcessor changes remain one
  validation-message rewrite each; Video UI changes remain three consumer strings only.
- Gradle package/version/signing configuration has no diff from verified main. Adaptive
  and legacy mipmaps both resolve the existing symbol foreground and black background;
  no reference requires any of the 15 removed raster launcher resources. Focused resource
  tests already passed; packaged-resource verification passed after the fresh assembly.
- `adb devices -l` again reported no connected device during final verification.

## Handoff

Automated premium-black acceptance is GREEN. Commit/push this verified checkpoint to
`design/premium-black-ui` only; **do not merge main**. No new feature, audit, cloud,
billing, backend or AlphaCredits work was started. Stop after the APK handoff.

**PHYSICAL DEVICE VERIFICATION REQUIRED.** Install this exact new APK and check OEM
launcher icon masks/label, Home/Looks/Portrait/Tools navigation, horizontal rails/See more,
large text, honest color-look picker select/cancel, editor gestures/Undo/export/share,
and existing compression/Batch/History routes. Host results are not a phone-performance claim.
