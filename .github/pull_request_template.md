# Pull Request

## Summary

<!-- Required. For PRs into main, title + this body become the squash commit (PR_TITLE / PR_BODY).
     Use a Conventional Commits title (feat/fix if a Central release is intended). -->

## Description

<!-- Extra context if needed beyond Summary. -->

## Type of change

- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation
- [ ] Refactoring
- [ ] Tests
- [ ] Build / CI

## Related issues

- Closes #
- Relates to #

## Testing

- [ ] `./gradlew qualityCheck` (Detekt, KtLint, Kover; installs git hooks)
- [ ] JVM tests for touched modules (`./gradlew jvmLibraryTests` or module `jvmTest`)
- [ ] No new entries in `config/detekt/baseline.xml` without justification

## Checklist

### Code quality

- [ ] Detekt passes (`./gradlew detekt`)
- [ ] KtLint passes (`./gradlew ktlintCheck`)
- [ ] Kover **100% LINE + BRANCH** met (`./gradlew koverVerify`) when library code changed
- [ ] KMP source sets considered (commonMain, platform expect/actual as applicable)
- [ ] Docs updated if public behavior / Maven coordinates / CI claims changed (see `docs/guides/contributing.md`)

### Documentation

- [ ] Updated `config/README.md`, `docs/`, `README.md`, or `CHANGELOG.md` if behavior or coordinates changed

## Notes for reviewers

<!-- Optional focus areas -->

<!-- When SUGGEST_SQUASH_ENABLED=true + GEMINI_API_KEY: /suggest-squash then /accept-squash-message -->
