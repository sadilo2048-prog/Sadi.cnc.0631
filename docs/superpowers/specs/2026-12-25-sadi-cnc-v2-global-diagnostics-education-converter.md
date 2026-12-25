# Sadi.cnc.0631 v2 — Global Diagnostics, Learning Mode, CAD/CAM Converter

Date: 2026-12-25
Status: Approved for implementation on this experimental branch only.
Branch: `work/sadi-cnc-v2-global-diagnostics-education-converter-2026-12-25`
Base: `0b90045eec6f680d5a1830214d27108f3900291e`

## Product intent

Turn the existing Android-first MobileCAD/FreeCAD application into a more diagnosable and approachable CAD/CAM workspace. Version 2 extends the existing engine-error dialog and DXF preflight diagnostics. It does not replace the CAD engine or claim full CAM maturity.

## Scope A — Global diagnostics

Build a structured, local-first diagnostics layer that gathers evidence across:
- CAD import/export and format recognition;
- geometry/model recompute, rendering and selection;
- drawing, editing, measuring and document transactions;
- CAM-related operations and toolpath calculations when those modules exist;
- Kotlin/JNI/Python engine bridge requests and responses;
- exceptions, ANRs/stalls where observable, memory pressure and performance timings;
- save/open/recovery and file-provider operations;
- settings, feature availability and dependency compatibility.

Each diagnostic finding should carry: stable code, category, severity, status (confirmed / suspected / needs investigation), timestamp, operation, screen or module location, concise message, technical details, evidence/source, probable cause (clearly labeled), suggested next step, and reproduction context when available.

The system must distinguish observed facts from hypotheses. It must not claim universal detection: report which diagnostic domains were actually monitored and which are not instrumented yet. Avoid collecting personal file contents or sending logs externally; reports are generated locally and shared only by explicit user action. Redact secrets, tokens, private paths and unnecessary personal data.

## Scope B — Report outputs

1. Short report: current health, high-priority confirmed findings, affected area, and recommended next action.
2. Copy full report: complete text report to clipboard, with explicit success/failure feedback.
3. Full PDF: locally generated, readable PDF with app/build/device environment, monitored domains, severity, findings, technical traces/log excerpts, reproduction steps and remediation suggestions. Include only evidence available; clearly label missing fields. Save/share through Android's normal document/share flow.

## Scope C — Educational mode

Add a persistent Settings toggle named “حالت آموزشی”. When enabled, selecting a supported menu/tool presents a concise contextual explanation:
- purpose;
- how to use it;
- important prerequisites, caveats or limitations.

The explanation is dismissible and must not block the viewport or normal tool flow. It must not appear for unrelated taps or repeatedly interrupt the user during one operation. Content should be keyed to stable tool/menu identifiers and localized (Persian-first). Unknown tools must not show invented explanations.

## Scope D — Smart CAD/CAM format converter

Implement a dedicated conversion workflow, separate from generic file open/save:
- identify input format by content signature where feasible, not filename alone;
- list only conversions backed by an installed importer/exporter and tested mapping;
- show output format, units, layer/geometry preservation expectations and known losses before conversion;
- preflight source, convert to a new output file, then post-validate and compare measurable properties;
- support batch jobs only after single-file conversion is reliable;
- preview and report unsupported/lost data;
- never overwrite the source;
- keep a conversion log and include it in diagnostics.

Initial format families to evaluate: 2D DXF/DWG/SVG/DWT; 3D STEP/STP, IGES/IGS, STL, OBJ, BREP and formats registered by FreeCAD. DWG must remain unavailable unless a legally usable compatible engine is present. DWT is a template format and must not be advertised as convertible unless tested. Mesh-to-solid/STEP is not lossless and must be described as reconstruction, not restoration of parametric CAD.

CNC/G-code conversion is a separately gated future capability. It must be controller-specific, require explicit destination controller/machine configuration, validate modal state, units, work offsets, tool compensation, cycles and axis limits, and never auto-send or auto-run code. No generic Siemens compatibility claim.

## Architecture principles

- Keep diagnostics instrumentation decoupled from UI and geometry operations.
- Prefer structured events over parsing user-facing strings.
- Use bounded local logs and avoid unbounded memory growth.
- Keep report generation deterministic and redact sensitive fields.
- Keep educational content in a registry keyed by tool IDs, not scattered UI conditionals.
- Use the engine's actual registered import/export types as the source of truth for converter availability.
- Preserve original files and document transactions; conversion failures must not corrupt the active model.
- Add regression fixtures for success, failure, unsupported format, malformed file, unit changes and partial data loss.

## Safety and compatibility

- No automatic CNC order, transfer or execution.
- No production G-code until exact machine/controller configuration and validated sample programs are available.
- No modification to `main`, any `backup/*` branch, release tags, signing secrets or package identity.
- Preserve MobileCAD, FreeCAD and dependency attribution/licensing; no bulk upstream copying.
- A successful build does not prove runtime correctness; device verification is required.

## Acceptance criteria

- Long DXF and non-DXF engine errors remain fully inspectable.
- A structured diagnostics session can be created for each supported operation and captures exceptions/timing where instrumented.
- Short report, copy report and PDF can be produced without crashing or blocking the CAD viewport.
- Findings clearly distinguish confirmed evidence from hypotheses and disclose coverage gaps.
- Educational mode can be enabled/disabled in Settings and gives useful explanations for implemented tools.
- Converter advertises only tested, installed conversions, writes a new file, validates output and records any losses.
- Regression tests and ARM64 build pass; manual device checks are documented separately.
