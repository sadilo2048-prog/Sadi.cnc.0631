# Implementation plan — error diagnostics and CAD/CAM foundation

Date: 2026-12-25
Design: [2026-12-25-error-diagnostics-and-cadcam-foundation-design.md](../specs/2026-12-25-error-diagnostics-and-cadcam-foundation-design.md)

## Scope for this branch

Implement the small, low-risk error-reporting improvement only. The larger CAD/CAM priorities remain staged follow-up work and must not be mixed into this patch.

## Steps

1. Confirm the branch starts from the existing DXF-diagnostics commit and does not target `main` or the protected baseline.
2. Inspect `AppState.eng` exception handling and the existing `app.info` dialog before editing.
3. Change the exception handler to put the complete exception message into `app.info`, clear `busy`, and retain the existing error log. Remove the truncated toast for this failure path to avoid duplicate messages.
4. Run the ARM64 full bundled APK GitHub Actions workflow on this `work/**` branch.
5. Inspect the exact run, jobs, artifact, and APK signature result. Do not call the UI behavior verified from a build alone.
6. Report the remaining manual device check: trigger a DXF import failure and confirm the full message scrolls in the dialog.

## Verification

- Static diff review confirms only the exception-reporting path changed in product code.
- GitHub Actions ARM64 build completes successfully.
- The existing successful DXF diagnostic build at commit `5c8346e3f1af21c7abe75aaaa439ee182b8af639` remains the comparison baseline.
- No merge, release, or update to `main` is performed.
