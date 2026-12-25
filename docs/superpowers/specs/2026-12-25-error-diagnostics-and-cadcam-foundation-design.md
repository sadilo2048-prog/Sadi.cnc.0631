# Error diagnostics and CAD/CAM foundation — design

Date: 2026-12-25
Repository: sadilo2048-prog/Sadi.cnc.0631
Base: `work/dxf-import-diagnostics-2026-12-25` at `5c8346e3f1af21c7abe75aaaa439ee182b8af639`

## Intent

Make engine/import failures actionable on a phone. The DXF importer now constructs useful one-line diagnostics when no drawing objects are created, but the generic engine error path reduces every exception to a transient toast containing only its first line. The immediate improvement is to surface the complete exception in the app's existing scrollable information dialog. This benefits DXF and all other engine operations without changing geometry or import semantics.

Longer-term product intent remains an Android-first CAD/CAM app based on the FreeCAD modelling engine, progressing from dependable CAD/import to 2.5D/3-axis CAM and verified machine-specific output.

## Goals

- Preserve the complete engine exception text for user inspection.
- Reuse the existing `app.info` / `AppDialog` UI, which already supports scrolling and XR inline display.
- Avoid changing importer behavior, document transactions, or model state.
- Keep the change isolated on a work branch and verify it with the existing ARM64 APK workflow.
- Use FreeCAD User Hub concepts to prioritize coherent workflows: Sketcher/Part Design for CAD, CAM Job/Stock/Tool/Operations for machining, and post-processing as a separate machine-specific stage.

## Non-goals

- No bulk copying of the FreeCAD repository or upstream MobileCAD commits.
- No changes to `main`, `backup/mobilecad-v0.6.6-baseline`, release tags, signing keys, package identity, or production machine output.
- No G-code execution or automatic transfer to a CNC machine.
- No claim that a generic Siemens post is safe for all SINUMERIK variants.

## Approaches considered

1. Keep the toast and truncate details — smallest change, but the diagnostic information is effectively unusable on a phone.
2. Add a DXF-only diagnostic screen — focused, but duplicates error UI and leaves every other engine failure hard to diagnose.
3. Route engine exceptions into the existing scrollable information dialog — recommended. It is the smallest cross-cutting fix, retains full details, and reuses existing phone/XR UI.

## Chosen design

On an exception caught by `AppState.eng`, clear the busy state and set `app.info` to a localized generic error title plus the complete exception message. Do not also emit the truncated toast. Keep logging the exception as before. The existing `Shell` information dialog remains responsible for presentation and dismissal.

## Acceptance

- A long DXF diagnostic is visible in full and can be scrolled.
- A short engine error is also visible in the same dialog.
- Busy/progress state is cleared after failure.
- The app still builds as ARM64 APK.
- Import success, undo transaction behavior, and geometry are unchanged.

## Next CAD/CAM priorities

1. Validate DXF import with real user files; capture header version, units, layers, extents, entity counts, unsupported entities, and created-object counts.
2. Add safe Zoom-to-Fit after successful 2D import, preserving user camera behavior for other import types.
3. Build regression fixtures for STEP/DXF, including empty, malformed, unit-scaled, layered, and mixed-entity drawings.
4. Improve large-model performance and memory observability without changing baseline rendering behavior blindly.
5. Structure CAM jobs around model, stock, fixture, WCS, machine, tool controller, and ordered operations.
6. Add 2.5D operations before 3-axis finishing; simulate stock removal and collisions before exposing post output.
7. Treat each Siemens controller/machine configuration as a separate, versioned post with verified sample programs and simulation.

## Licensing and provenance

The repository's current build pins FreeCAD and native dependencies by source archive URL and SHA-256 in `engine/sources.lock`; the FreeCAD source is fetched and built rather than blindly copied as an untracked source dump. Preserve upstream license notices and the repository's GPL-3.0-or-later obligations. Any future source reuse must be traced to its exact upstream revision, reviewed for license compatibility, and documented.
