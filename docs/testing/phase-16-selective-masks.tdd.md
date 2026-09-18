# Phase 16 — Selective Masks TDD Contract

## Required behavior

- Brush, radial, linear, person, and background masks are reusable editor state.
- Exposure, contrast, saturation, temperature, blur, and sharpen produce real local pixels.
- Preview and full-resolution export use the same deterministic engine.
- A completed brush gesture creates exactly one Undo step.
- Slider drags keep the stabilized automatic-release grouping.
- Person/background masks are honest people-only selections and remain no-ops without analysis.
- Tool chrome does not affect exported pixels.
- Alpha and source media are preserved.

## Evidence plan

1. Model/engine unit tests cover geometry, inversion, person-mask reuse, adjustment math, alpha,
   cancellation checkpoints, sanitization, caps, and chrome stripping.
2. Session tests cover selective reset and Undo/Redo.
3. Compose interaction tests cover brush creation, zoom-aware stroke completion, one history entry,
   mask selection, and absence of Apply/Cancel.
4. Roborazzi captures cover the empty state and a populated radial-adjustment state.
5. Export tests cover selective processing at original resolution and person-mask fallback.
6. The full repository gate must pass before Phase 16 is marked working.

