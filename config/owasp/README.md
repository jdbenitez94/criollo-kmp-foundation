# OWASP Dependency-Check

[`suppressions.xml`](suppressions.xml) documents accepted false positives and temporary, dated CVEs for build-time tooling
(Dokka, Kotlin compiler/KGP, and transitive `protobuf-java` on the Dokka analysis classpath) so CI security scans stay actionable.

## CI invocation

The `security` job is a **heavy** check (typically `main` / heavy flag — not every PR).
It caches the NVD database under `OWASP_NVD_DIR` using `NVD_API_KEY` and runs:

```bash
./gradlew dependencyCheckAnalyze --no-configuration-cache -PdependencyCheck.failBuildOnCVSS=7.0
```

When adding a new suppression, include a clear `<notes>` rationale and an `until="..."` expiration date for temporary waivers.
