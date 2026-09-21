# Final Discovery/Home verification — 2026-09-21

Scope: finish the previous task from `wip/final-discovery-recovery` commit `382f51f`.
No new audit/P0/P1/P2 work. No production source edits in this continuation.

## Verification

| Check | Result |
| --- | --- |
| Previously completed focused Discovery/Home suite | 20/20 passed; `final-discovery-visual-review-3.log` |
| Final focused restored-state Discovery suite | 7/7 passed; `final-discovery-restored-portrait.log` |
| Full unit suite | 426/426, 95 classes; 0 failures, errors or skipped tests |
| Roborazzi | 97/97 unchanged against individually reviewed references |
| App Kotlin compilation | Passed |
| Android-test Kotlin compilation | Passed |
| Lint | Passed; 0 errors, 100 warnings |
| Fresh forced debug assembly | Passed; 39/39 tasks executed, 1m51s |
| Packaged manifest/version | Verified with Android build-tools `aapt dump badging` |
| Signature | `apksigner verify --verbose --print-certs` passed; APK v2, one Android Debug signer |

Full gate (`final-discovery-full-gate-2.log`, BUILD SUCCESSFUL in 11m48s):

```powershell
.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest :app:verifyRoborazziDebug :app:lintDebug :app:assembleDebug :app:compileDebugAndroidTestKotlin --no-daemon --no-configuration-cache --no-parallel --max-workers=1
```

Fresh rebuild (`final-discovery-fresh-apk.log`):

```powershell
.\gradlew.bat :app:assembleDebug --rerun-tasks --no-daemon --no-configuration-cache --no-parallel --max-workers=1
```

JDK: Android Studio JBR. SDK: `F:\DevData\AndroidSDK`; artifact verification used build-tools 36.1.0.
No test, assertion, screenshot threshold or production animation was disabled. Only
`discovery_portrait.png` was updated after reviewing the final restored idle capture;
the former reference contained a transient Looks-tab native ripple. All content/layout
matched. Details and prior failed attempts remain in `final-discovery-visual-acceptance.md`
and the earlier logs, not hidden or overwritten.

## Final artifact

- Path: `F:\ALPHAPICS AI PROJECT\app\build\outputs\apk\debug\app-debug.apk`
- Filename: `app-debug.apk`
- Built: 2026-09-21 10:04:00 local time (Asia/Calcutta)
- Size: **113919064 bytes**
- SHA-256: `00E435488D194ED10FFFC8C0BE1A69938EA7A976A5B0E17CD6D5F0CF97135998`
- Application ID: `com.aistudio.imagecompressor.qvzkw`
- Label: AlphaPics AI
- versionName: **25.0**; versionCode: **25**; build type: **debug**
- minSdk: 24; targetSdk: 36; packaged application is debuggable.
- Signer certificate SHA-256: `7715c1e6a0d5cccd16a770472fe5bc3128ade73a4cdc19f64b34dd302b1d0f1e`

The APK is a local build output, not committed to source control. The single reviewed
PNG correction preceded the successful full gate. The gate and fresh build used the
same production/test sources; only verification documentation/logs changed afterward.

## Limits and handoff

**PHYSICAL DEVICE VERIFICATION REQUIRED.** `adb devices -l` listed no device.
Host tests do not establish phone touch latency, camera/provider compatibility or
release-service readiness. On phone, check launch, Home/Looks/Portrait/Tools navigation,
category scrolling, Try → picker select/cancel, initial-look Undo/Redo, editor return,
and export/share plus existing compression/history routes.

The fresh build reports the existing SDK XML-version warning, two LocalVideo deprecated
builder calls, and missing `google-services.json` under the existing WARN policy. Those
were not suppressed or changed; the build succeeds, but Google/Firebase service setup
and release validation are not claimed verified. Lint's 100 warnings remain visible.

This completes the requested previous Discovery/Home task. Push the verified checkpoint,
fast-forward `main` only after confirming ancestry, and stop. The separate audit proposals,
including category-specific imagery and other new work, remain deferred.
