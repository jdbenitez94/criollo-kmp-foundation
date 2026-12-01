# Agent Instructions

- Never append `Co-authored-by` or any AI attribution text to Git commit messages.
- Format all Git commit messages strictly according to Conventional Commits
  (`feat(scope): description`, `fix(scope): description`, `refactor!: ...`), using imperative present-tense verbs.
- Keep the first line under 100 characters.
- All KMP and JVM library modules enforce `explicitApi()`, Kotlin 2.x `abiValidation()`, and **100% Kover line and branch coverage** (`CoverageUnit.LINE` + `CoverageUnit.BRANCH`).
- After changing any public API, regenerate ABI baselines via `./gradlew apiDump` (and `:testing:updateKotlinAbi` / `:project-conventions:updateKotlinAbi` if applicable).
