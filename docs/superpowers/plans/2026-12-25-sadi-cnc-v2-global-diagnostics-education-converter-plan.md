# Sadi.cnc.0631 v2 — implementation plan

Date: 2026-12-25
Design: `docs/superpowers/specs/2026-12-25-sadi-cnc-v2-global-diagnostics-education-converter.md`
Branch: `work/sadi-cnc-v2-global-diagnostics-education-converter-2026-12-25`

## Guardrails

- Work only on this experimental branch.
- Keep `main`, all `backup/*` branches, v1 diagnostics branch and the earlier v2 branch unchanged.
- Do not merge or publish a release.
- Inspect exact UI/engine APIs before each patch; keep commits small and review diffs.
- Do not label features complete based only on compilation. Require tests and manual device checks.

## Phase 0 — branch integration and baseline

1. Start from the reviewed full-error-dialog commit `0b90045eec6f680d5a1830214d27108f3900291e`.
2. Integrate the DXF preflight/modern importer path from the earlier v2 work branch.
3. Verify the resulting diff against both source branches.
4. Verify current ARM64 workflow and record a clean baseline run.

## Phase 1 — diagnostics foundation and report UX

1. Map current logging, engine bridge, file operations, recompute, rendering, settings and lifecycle paths.
2. Add structured diagnostic models, bounded session store, severity/status taxonomy, timestamps, redaction and coverage metadata.
3. Instrument engine requests/responses and central exception paths first; then add operation-specific hooks for import/export, save/recovery, recompute, selection/editing and performance/memory.
4. Keep observed facts separate from probable causes and suggestions.
5. Add a diagnostics screen/entry point with a concise health summary and finding list.
6. Add “کپی گزارش کامل” with clipboard confirmation.
7. Add short report and local PDF export/share.
8. Add automated tests for event recording, redaction, bounded storage, report formatting and failure paths.
9. Verify on-device with a deliberate DXF failure and at least one non-DXF engine failure.

## Phase 2 — educational mode

1. Locate Settings and tool/menu dispatch identifiers.
2. Add persisted “حالت آموزشی” setting.
3. Create a Persian-first help registry keyed by stable tool IDs.
4. Add a non-blocking dismissible contextual explanation surface.
5. Cover the existing menus/tools incrementally; unknown tools show no fabricated guidance.
6. Test toggle persistence, dismissal, viewport interaction and no repeated interruption.

## Phase 3 — CAD/CAM converter

1. Inventory importer/exporter registrations from the running FreeCAD engine.
2. Build an explicit source→target capability matrix from actual installed modules.
3. Implement content-based detection and source preflight.
4. Implement one-file conversion to a new path, preserving the original.
5. Post-validate output and compare units, bounding box, object counts, layers and topology where applicable.
6. Show unsupported/lost data and store a conversion diagnostic record.
7. Add batch conversion only after single-file acceptance tests.
8. Evaluate DWG/DWT only if a compatible and legally usable engine is available.
9. Keep G-code/controller conversion out of this phase unless exact machine configuration and validated test programs are supplied.

## Phase 4 — integration and release candidate

1. Run regression fixtures for DXF, STEP, IGES, STL, OBJ and each enabled conversion pair.
2. Run static checks and ARM64 full bundled APK workflow.
3. Inspect workflow jobs, artifacts, signing and APK checksum.
4. Perform manual Android device tests: import/export, diagnostics copy/PDF, educational mode and conversion.
5. Publish a test report and APK link; do not merge to `main` without a separate explicit request.

## Definition of done

Each phase is complete only when its code, automated tests, successful build, and required manual checks are separately documented. Unsupported formats and uninstrumented diagnostic areas must be disclosed, not hidden.
