package app.mobilecad.freecad

import android.content.Context
import android.os.Build
import androidx.compose.runtime.mutableStateListOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Evidence-backed diagnostic event. Hypotheses are kept separate from observed details. */
data class DiagnosticFinding(
    val code: String,
    val category: String,
    val severity: String,
    val status: String,
    val timestamp: Long,
    val location: String,
    val operation: String,
    val message: String,
    val technicalDetails: String = "",
    val probableCause: String = "",
    val suggestedAction: String = ""
)

/**
 * Local-first, bounded diagnostics store. Coverage is explicit: only instrumented paths are reported as monitored.
 * It deliberately does not upload data or read the user's CAD file contents.
 */
class DiagnosticStore(private val capacity: Int = 100) {
    val findings = mutableStateListOf<DiagnosticFinding>()
    private val startedAt = System.currentTimeMillis()

    fun record(finding: DiagnosticFinding) {
        synchronized(findings) {
            findings.add(finding.copy(
                message = redact(finding.message),
                technicalDetails = redact(finding.technicalDetails),
                probableCause = redact(finding.probableCause),
                suggestedAction = redact(finding.suggestedAction)
            ))
            while (findings.size > capacity) findings.removeAt(0)
        }
    }

    fun recordEngineFailure(
        error: Throwable,
        operation: String = "Engine request",
        category: String = "Engine / Kotlin-JNI-Python bridge",
        location: String = "AppState.eng"
    ) {
        val detail = error.stackTraceToString()
        record(DiagnosticFinding(
            code = "ENGINE-UNHANDLED-001",
            category = category,
            severity = "error",
            status = "confirmed",
            timestamp = System.currentTimeMillis(),
            location = location,
            operation = operation,
            message = error.message?.takeIf { it.isNotBlank() } ?: error.javaClass.simpleName,
            technicalDetails = detail,
            probableCause = "Not determined. The exception is confirmed; its root cause requires investigation.",
            suggestedAction = "Copy the full report and include the operation and file format when reporting this issue."
        ))
    }

    fun shortReport(context: Context): String {
        val snapshot = synchronized(findings) { findings.toList() }
        val errors = snapshot.count { it.severity == "error" }
        val warnings = snapshot.count { it.severity == "warning" }
        return buildString {
            appendLine("Sadi.cnc.0631 — Diagnostic summary")
            appendLine("Findings: ${snapshot.size} | Errors: $errors | Warnings: $warnings")
            appendLine("Monitored: central engine exceptions. Other CAD/CAM domains are not yet fully instrumented.")
            snapshot.takeLast(8).asReversed().forEach {
                appendLine("[${it.severity.uppercase(Locale.ROOT)}] ${it.category} / ${it.location}")
                appendLine(it.message)
                if (it.suggestedAction.isNotBlank()) appendLine("Next: ${it.suggestedAction}")
            }
            if (snapshot.isEmpty()) appendLine("No recorded engine exceptions in this session. This is not a full health certification.")
        }
    }

    fun fullReport(context: Context): String {
        val snapshot = synchronized(findings) { findings.toList() }
        val runtime = Runtime.getRuntime()
        val appVersion = runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "unknown"
        val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z", Locale.US)
        return buildString {
            appendLine("Sadi.cnc.0631 — Full diagnostic report")
            appendLine("Generated: ${date.format(Date())}")
            appendLine("Session started: ${date.format(Date(startedAt))}")
            appendLine("Package: ${context.packageName}")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("Memory used by app runtime: ${(runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024} MB")
            appendLine("Runtime heap limit: ${runtime.maxMemory() / 1024 / 1024} MB")
            appendLine()
            appendLine("Diagnostic coverage")
            appendLine("- Instrumented: central engine request exceptions routed through AppState.eng.")
            appendLine("- Not yet fully instrumented: file import/export success validation, geometry/recompute, rendering, selection/editing, CAM/toolpaths, save/recovery, settings compatibility, ANR/stall sampling and operation-level performance.")
            appendLine("- Reproduction steps are not captured automatically in this initial build; add manual steps when sharing a report.")
            appendLine("- No CAD file contents are included. No data is uploaded.")
            appendLine()
            appendLine("Findings (${snapshot.size})")
            if (snapshot.isEmpty()) appendLine("No findings recorded in this session.")
            snapshot.asReversed().forEachIndexed { index, f ->
                appendLine()
                appendLine("#${index + 1} [${f.severity.uppercase(Locale.ROOT)}] ${f.code}")
                appendLine("Status: ${f.status}")
                appendLine("Category: ${f.category}")
                appendLine("Time: ${date.format(Date(f.timestamp))}")
                appendLine("Location: ${f.location}")
                appendLine("Operation: ${f.operation}")
                appendLine("Message: ${f.message}")
                if (f.probableCause.isNotBlank()) appendLine("Probable cause (not confirmed): ${f.probableCause}")
                if (f.suggestedAction.isNotBlank()) appendLine("Suggested action: ${f.suggestedAction}")
                if (f.technicalDetails.isNotBlank()) {
                    appendLine("Technical details:")
                    appendLine(f.technicalDetails)
                }
            }
        }
    }

    private fun redact(value: String): String = value
        .replace(Regex("(?i)(token|password|secret|api[_-]?key)(\\s*[:=]\\s*)[^\\s,;]+"), "\$1\$2[REDACTED]")
        .replace(Regex("(?i)bearer\\s+[A-Za-z0-9._~+/-]+=*"), "Bearer [REDACTED]")
        .replace(Regex("/storage/emulated/\\d+/[^\\s:]+"), "[PRIVATE_STORAGE_PATH]")
        .replace(Regex("/sdcard/[^\\s:]+"), "[PRIVATE_STORAGE_PATH]")
}
