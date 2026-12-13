# GitHub Actions — criollo-kmp-foundation

CI for the Criollo KMP Foundation monorepo.

## Workflow: `ci.yml`

Three layers: **gate → platform → supply**. Platform and supply jobs `needs` the gate (`build`) so
quality fails fast before emulator/macOS/Windows/SBOM/OWASP spend.

| Job                                      | Layer    | Purpose                                                                                                                                                                                                                                                                                             |
| ---------------------------------------- | -------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `changes`                                | —        | Path filters (`dorny/paths-filter`) for Kryptostore + `supply` paths.                                                                                                                                                                                                                               |
| `build`                                  | Gate     | `qualityCheck` + `jvmLibraryTests` + `apiCheck` + `koverVerify` + `allJsBrowserTests` + `allWasmJsBrowserTests` (+ Codecov/Codacy). Chrome Headless installed on the Ubuntu runner.                                                                                                                                                                                   |
| `ios-simulator-tests`                    | Gate     | `allIosSimulatorTests` on **macos-15** after gate when path filter `ios` matches (Kotlin/Gradle/build-logic/CI); skipped for workflow-docs-only PRs.                                                                                                                                               |
| `kryptostore-android-host-test`          | Platform | `testAndroidHostTest` when `kryptostore/**` (or shared build deps) changes; waits for gate.                                                                                                                                                                                                         |
| `kryptostore-crypto-android-device-test` | Platform | Emulator Keystore when `kryptostore/crypto/**` changes; waits for gate.                                                                                                                                                                                                                             |
| `kryptostore-crypto-macos-jvm-test`      | Platform | `:kryptostore:crypto:jvmTest` on **macos-15**; waits for gate.                                                                                                                                                                                                                                      |
| `kryptostore-crypto-windows-jvm-test`    | Platform | `:kryptostore:crypto:jvmTest` on **windows-2025** (DPAPI); waits for gate.                                                                                                                                                                                                                          |
| `sbom`                                   | Supply   | CycloneDX BOM on push `main`/`dev`; on PRs when `supply` paths change or base is `main`. Also attached to GitHub Releases.                                                                                                                                                                          |
| `dependency-review`                      | —        | GitHub **Dependency Review** on PRs (`fail-on-severity: high`).                                                                                                                                                                                                                                     |
| `security`                               | Supply   | OWASP `dependencyCheckAnalyze` (`failBuildOnCVSS=7.0`); same cadence as SBOM; skipped Dependabot/forks.                                                                                                                                                                                             |

Required secrets: `CODECOV_TOKEN`, `CODACY_API_TOKEN` (or `CODACY_PROJECT_TOKEN`),
`GRADLE_ENCRYPTION_KEY`, `NVD_API_KEY`.

Triggers: push to **`main`** / **`dev`**, and pull_request into **`main`** / **`dev`** / **`release`**
(docs-only / markdown-only changes are skipped via `paths-ignore`). Push to **`release`** does
**not** re-run the Gate — the promote PR already did; `release-please.yml` owns that branch tip.

### Gradle cache policy

| Ref                                                        | Cache                                 |
| ---------------------------------------------------------- | ------------------------------------- |
| Push to `main` / `dev`                                     | Read + **write** (seeds shared cache) |
| PRs into `main` / `dev`, `feature/*`, other branches, tags | **Read-only**                         |

NVD data is **not** stored in Gradle User Home. The security job uses a separate
`actions/cache` keyed by UTC day (`owasp-nvd-<os>-<date>`) and **saves on PRs**, so the
first daily download is slow and later runs reuse it.

GitHub Actions only restores Gradle caches from the **same branch**, the **PR base branch**, or the
**default branch**. Prefer opening feature work as PRs into `dev` so jobs reuse the `dev`
cache; after release squash, `main` also writes a cache line.

## Release automation

| Workflow                                                 | Trigger                                    | Role                                                                                                                    |
| -------------------------------------------------------- | ------------------------------------------ | ----------------------------------------------------------------------------------------------------------------------- |
| [`release-please.yml`](release-please.yml)               | push to `release`                          | Gates: `origin/main` ancestor + existing `v*` on lineage (missing current OK); release PR (CHANGELOG MD012 folded into `chore(release)` tip); on merge → tag, `support/*`, publish, SBOM, sync to **tag SHA** |
| [`normalize-release-changelog.yml`](normalize-release-changelog.yml) | push to `release-please--branches--*` | Same MD012 fold when the release PR branch is updated outside GITHUB_TOKEN |
| [`release.yml`](release.yml)                             | push tag `v*`                              | Manual tag escape hatch → Maven publish (+ GitHub Release if missing) + CycloneDX SBOM; shares per-tag publish concurrency with RP |
| [`dco.yml`](dco.yml)                                     | pull_request                               | Developer Certificate of Origin (`Signed-off-by`) check                                                                 |
| [`publish-snapshots.yml`](publish-snapshots.yml)         | push to `*_snapshot` / `workflow_dispatch` | Next-patch `-SNAPSHOT` → Central Portal snapshots (no tag / no finalize)                                                |
| [`publish-release.yml`](publish-release.yml)             | `workflow_call` / `workflow_dispatch`      | Flagged destinations: Sonatype / GitHub Packages / JitPack (each Environment Approve)                                   |
| [`publish-maven-central.yml`](publish-maven-central.yml) | `workflow_call` on **macos-15**            | Sonatype Portal path; concurrency per tag/ref                                                                           |
| [`publish-github-packages.yml`](publish-github-packages.yml) | `workflow_call` on **macos-15**         | GitHub Packages Maven publish (`github-packages` env)                                                                   |
| [`sync-dev-to-main.yml`](sync-dev-to-main.yml)           | `workflow_call` / manual                   | Post-cut contract: FF `main` to `$TAG^{}`; FF or **force-with-lease** `dev` to the same SHA (no cherry-pick)            |

`dev` never tags releases and does **not** auto-publish SNAPSHOTs (use `*_snapshot` branches).
After a successful cut, **`main` = `dev` = `release` = `$TAG^{}`**. Sync fast-forwards `main` and
fast-forwards or force-aligns `dev` (deploy key); land WIP on `dev` before the cut or replay it
after. Never push hotfixes to `main` and `dev` as separate commits. Version sources for releases:
`version.txt`, `ProjectConfig.version` (`x-release-please-version`), `.release-please-manifest.json`,
and the installation snippet BOM version in `README.md` (`x-release-please-version`).
SNAPSHOT override: `-Pcriollo.version` / next patch from `ProjectConfig.version`.

After any history rewrite, retarget every release tag (`v0.1.0`…) onto a commit that is an
ancestor of `origin/release`. Orphaned tags make Release Please ignore the manifest and open a
bogus `0.2.0` PR from `initial-version`.

See [`docs/publishing.md`](../../docs/guides/publishing.md).

Other workflows:

- [`codeql.yml`](codeql.yml) — Kotlin/Java static security analysis
- [`docs.yml`](docs.yml) — required **Docs** check (lychee + MkDocs + Dokka); deploys GitHub Pages from `main`

## Aggregated Gradle tasks

| Task                  | CI job                                                                                                                                                                               |
| --------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `qualityCheck`           | `ci.yml`, publish workflow (also runs `installGitHooks`)                                                                                                                             |
| `jvmLibraryTests`        | `ci.yml`, publish workflow                                                                                                                                                           |
| `allJsBrowserTests`      | `ci.yml` gate (Chrome Headless)                                                                                                                                                      |
| `allWasmJsBrowserTests`  | `ci.yml` gate (Chrome Headless)                                                                                                                                                      |
| `allIosSimulatorTests`   | `ci.yml` `ios-simulator-tests` on macos-15                                                                                                                                           |
| `installGitHooks`        | local DX / dependency of `qualityCheck`                                                                                                                                              |
| `formatAndCheck`         | local DX (`ktlintFormat` then `qualityCheck`)                                                                                                                                        |
| `localCloudParity`       | optional Markdownlint + jscpd; with `-PlocalCloudParity.coverage=true` also tests + `koverXmlReport` + best-effort Codecov/Codacy CLI uploads (complexity via Detekt/`qualityCheck`) |
| `preparePullRequest`     | runs `localCloudParity` (invoked by manual `gradle/hooks/pre-pr` before `gh pr create`)                                                                                              |
| `publishToMavenLocal`    | root aggregator for `bom`, library modules, and `project-conventions`                                                                                                                |

## Action pinning

Third-party actions use immutable commit SHAs with a version comment for humans, e.g.
`actions/checkout@<sha> # v4`. Dependabot (`github-actions` ecosystem) opens weekly PRs to refresh pins.

## Secrets (release)

| Secret                                                | Description                                                                                                  |
| ----------------------------------------------------- | ------------------------------------------------------------------------------------------------------------ |
| `OSSRH_USERNAME` / `OSSRH_PASSWORD`                   | Central Publisher Portal **user token** (not legacy OSSRH)                                                   |
| `SIGNING_KEY_ID` / `SIGNING_KEY` / `SIGNING_PASSWORD` | In-memory PGP signing for publications                                                                       |
| `CODECOV_TOKEN`                                       | Codecov upload (required by `ci.yml`)                                                                        |
| `CODACY_API_TOKEN`                                    | Codacy account API token (preferred; analysis + coverage)                                                    |
| `CODACY_PROJECT_TOKEN`                                | Codacy project token (fallback if `CODACY_API_TOKEN` is unset)                                               |
| `GRADLE_ENCRYPTION_KEY`                               | Encrypts Gradle configuration-cache entries in Actions cache (required for warm CC)                          |
| `NVD_API_KEY`                                         | NIST NVD API key for OWASP Dependency Check (required; avoids multi-minute rate limits)                      |
| `GEMINI_API_KEY`                                      | Google AI Studio key for `suggest-squash-message.yml` (only when `SUGGEST_SQUASH_ENABLED=true`)              |
| `DEV_SYNC_SSH_KEY`                                    | Private half of write Deploy Key `dev-tip-sync` (ruleset DeployKey bypass) to force-align `dev` → `main` tip |

### Deploy Key scope (`dev-tip-sync`)

- **Purpose only:** fast-forward `refs/heads/main` and `refs/heads/dev` (or push `sync/release-<version>`) after a release ([`sync-dev-to-main.yml`](sync-dev-to-main.yml)).
- **Access:** read/write on **this repository**; must **not** be granted org-wide or reused for other automation.
- **Ruleset:** deploy key is allow-listed for Deploy Key bypass on the branch protection ruleset protecting `dev`.
- **Rotation:** revoke the key under repo Settings → Deploy keys, generate a new pair, update `DEV_SYNC_SSH_KEY`. See [Contributing](../../docs/guides/contributing.md#dev-tip-sync-maintainers).

Publish jobs use GitHub Environments **`maven-central`** (releases) and **`snapshots`** (SNAPSHOT branches).
**`maven-central`** has Required reviewers: after release-please creates the tag/Release, the publish job
waits for **Approve deployment**. `snapshots` stays unattended. See [Publishing](../../docs/guides/publishing.md#github-environments-maintainers).

## Workflow: `suggest-squash-message.yml`

Advisory (never required). Proposes a Conventional Commits squash title/body via Gemini
(Google AI Studio) and can apply it with `/accept-squash-message`.

| Gate                              | Value                                               |
| --------------------------------- | --------------------------------------------------- |
| Variable `SUGGEST_SQUASH_ENABLED` | Must be exact `true` (shipped `false`)              |
| Secret `GEMINI_API_KEY`           | Google AI Studio API key (only needed when enabled) |

Commands on PRs targeting `main`/`dev`: `/suggest-squash`, `/accept-squash-message`.
Auto-suggest on large PRs into `main` (≥15 commits) when enabled.

Squash merge uses **PR title + PR body** (`PR_TITLE` / `PR_BODY`). See [Contributing — Merging to main](../../docs/guides/contributing.md#merging-to-main).

## Variables (release)

| Variable                  | Description                                                 |
| ------------------------- | ----------------------------------------------------------- |
| `MAVEN_CENTRAL_NAMESPACE` | Portal namespace for finalize step (e.g. `dev.jdbenitez94`) |
| `SUGGEST_SQUASH_ENABLED`  | `true` to enable suggest-squash workflow; otherwise off     |

Publish URL is the Portal OSSRH staging API
(`ossrh-staging-api.central.sonatype.com`) for **snapshots only**. Releases publish to a
local Maven repo under `build/central-bundle`, assert the expected POM set, zip it, and
upload via `POST /api/v1/publisher/upload?publishingType=AUTOMATIC`, then poll until
`PUBLISHED` and verify repo1 (`scripts/maven-central/`). A green release job means the
coordinates are fetchable from Maven Central. Releases and snapshots still share
concurrency group `criollo-maven-central-publish`.

## Composite action: `setup-gradle-ci`

Injects CI-friendly settings into [`gradle.properties`](../../gradle.properties) (daemon off, reduced workers, memory cap). See [`action.yml`](../actions/setup-gradle-ci/action.yml).

## Composite action: `setup-android-sdk`

Uses the Ubuntu runner `ANDROID_HOME` (no third-party actions). Symlinks
`platforms/android-37.2` when missing, so AGP `compileSdk = 37.2` resolves. See [`action.yml`](../actions/setup-android-sdk/action.yml).

## Local parity

```bash
./gradlew installGitHooks
./gradlew qualityCheck jvmLibraryTests
```

See [`docs/contributing.md`](../../docs/guides/contributing.md).
