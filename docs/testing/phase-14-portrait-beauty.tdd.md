# Phase 14 Portrait / Beauty — TDD Evidence

Date: 2026-08-30

## Source and journeys

The implementation order came from the supplied Complete Local Device Studio continuation brief,
LOCAL-K / section 30. The repository design contract is
`docs/design/PHASE_14_PORTRAIT_BEAUTY_SPEC.md`.

- As a portrait editor, I can align a visible manual face guide so local processing never claims
  that an undetected face or landmark was found.
- As a portrait editor, I can apply restrained skin smoothing, face light/tone, eye light, selective
  teeth light, and manual oval focus blur with live preview and source-resolution export parity.
- As a portrait editor, I can open the already-real Blemish brush, Apply/Cancel, Undo/Redo, compare,
  save, and share without facial reshaping or cloud processing.
- As an existing AlphaPics user, I retain every protected production workflow and the completed Home.

## RED evidence

Command:

```text
./gradlew :app:testDebugUnitTest --tests "com.example.editor.EditorPortraitEngineTest"
```

Result: expected compile-time RED. `EditorPortraitEngineTest`, the new session assertion, and the
portrait UI test compiled far enough to report unresolved `PortraitAdjustments`, `PortraitFrame`,
`EditorPortraitEngine`, `EditorState.portrait`, and `EditorSession.resetPortrait`. The failure was
caused only by the intentionally missing production implementation.

## GREEN and refinement evidence

- The first focused GREEN run compiled production and tests, then found one real algorithmic edge
  case: an even-radius cross sampler could preserve an alternating checker pattern outside the face.
  The production sampler was corrected to include a nearer cardinal radius.
- Rerunning the same portrait engine and session target passed: BUILD SUCCESSFUL, 19 tests.
- Roborazzi iteration 1 found a clipped second Frame slider row and an oversized non-frame fixture
  guide. Iteration 2 increased only the Portrait inspector maximum height and reused the accurately
  aligned default guide. Four reference-backed Pixel 8 screenshots were inspected and accepted.
- The focused engine/session/navigation/interaction/Roborazzi target passed in 59 seconds.
- The first full repository gate found 16 existing editor screenshot deltas. Representative
  reference/diff/new comparisons confirmed every changed pixel was confined to the intentional
  bottom-rail insertion of Portrait beside Retouch. Only those 16 named baselines were recorded.
- Final six-task repository gate: BUILD SUCCESSFUL in 2 minutes 28 seconds.

## Test specification

| # | Guarantee | Evidence | Type | Result |
|---|---|---|---|---|
| 1 | Manual frame and all effect values are bounded safely inside normalized source coordinates | `EditorPortraitEngineTest.portrait model bounds…` | Unit | PASS |
| 2 | Skin smoothing changes local contrast inside the guide and protects pixels outside it | `EditorPortraitEngineTest.skin smoothing…` | Engine | PASS |
| 3 | Face light is feathered, face-confined, and alpha-preserving | `EditorPortraitEngineTest.face light…` | Engine | PASS |
| 4 | Eye light changes only the two derived guide regions | `EditorPortraitEngineTest.eye brightness…` | Engine | PASS |
| 5 | Teeth light targets neutral mouth pixels and does not whiten saturated lip pixels | `EditorPortraitEngineTest.teeth brightness…` | Engine | PASS |
| 6 | Portrait blur softens outside detail while protecting the face center | `EditorPortraitEngineTest.portrait blur…` | Engine | PASS |
| 7 | Rendering reports progress and cooperative cancellation checkpoints | `EditorPortraitEngineTest.renderer reports…` | Engine | PASS |
| 8 | Portrait Reset is category-isolated and Apply remains undoable | `EditorSessionTest.portrait reset…` | Unit | PASS |
| 9 | Portrait finishing runs through the real original-resolution MediaStore export path | `EditorExportManagerTest.portrait finish…` | Integration | PASS |
| 10 | Catalog routing opens Portrait and Retouch as real editor tools with honest LOCAL badges | `AlphaPicsNavigationTest.portrait and manual retouch…` | Unit | PASS |
| 11 | Blemish action opens the existing selected Blemish brush | `AlphaPicsPortraitScreenshotTest.portrait_blemish_action…` | Compose interaction | PASS |
| 12 | Frame, Skin, Features, and Focus preserve hierarchy, control visibility, and photo prominence | four `editor_portrait_*.png` baselines | Visual regression | PASS |
| 13 | All repository unit and Roborazzi tests remain green | 234 tests across 48 suites | Regression | PASS |

## Coverage and gaps

The repository does not expose a configured line/branch coverage gate, so no percentage is claimed.
The final test set has 234 tests, 0 failures, 0 errors, and 0 skipped. Automatic face/eye/mouth
detection, landmarks, person segmentation, true subject-aware blur, and face reshaping are
intentionally absent. Phase 14 uses a visible manual guide and makes those limitations explicit.

The workspace is not a Git repository, so no RED/GREEN checkpoint commits exist; this evidence file,
the test sources, the accepted screenshot baselines, `PROJECT_STATE.md`, and `LOCAL_TOOL_MATRIX.md`
preserve the sequence instead.
