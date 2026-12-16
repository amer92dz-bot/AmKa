# AmKa CI & Automated APK Releases

## Overview
The workflow in `.github/workflows/release-apk.yml` automatically builds an installable AmKa debug APK whenever code is pushed to `main` or `master` (or when triggered manually), publishes it as a GitHub Release asset, and optionally updates the Firestore `/appConfig/latest` document so existing installs prompt users via AmKa's built-in self-updater.

Specifically, each run:
1. Checks out the repository and sets up Temurin JDK 21 with Gradle caching (matching `JavaVersion.VERSION_17` bytecode target in `app/build.gradle.kts`).
2. Computes `versionCode = 2 + github.run_number` and `versionName = 1.0.<run_number>`.
3. Decodes the signing keystore from `DEBUG_KEYSTORE_BASE64` into `debug.keystore` (matching the key AI Studio uses so in-place updates succeed without signature mismatch) and decodes `GOOGLE_SERVICES_JSON_BASE64` into `app/google-services.json` if not already tracked.
4. Builds `:app:assembleDebug`, copies the output to `amka-<versionName>.apk`, computes its SHA-256 checksum and byte size, and prints all release metadata to the Actions Job Summary.
5. Creates GitHub Release `v<versionName>` with the APK attached and release notes containing `versionCode`, `versionName`, `sizeBytes`, `sha256`, and `downloadUrl`.
6. If `FIREBASE_SERVICE_ACCOUNT_JSON` is configured, updates `projects/amka-2011/databases/(default)/documents/appConfig/latest` via the Firestore REST API using the commit message (truncated to 2000 characters) as the changelog.

## Required & Optional GitHub Secrets
Add secrets in your GitHub repository under **Settings > Secrets and variables > Actions > New repository secret**:

1. **`DEBUG_KEYSTORE_BASE64` (Required)**
   - `.gitignore` excludes `debug.keystore`, so GitHub Actions does not receive it from git.
   - To ensure CI builds are signed with the exact same certificate as builds installed from AI Studio, set `DEBUG_KEYSTORE_BASE64` to the base64 contents of your workspace `debug.keystore` (or copy the contents of `debug.keystore.base64` from your local workspace).
   - If this secret is missing, the workflow fails immediately rather than generating a mismatched keystore.

2. **`GOOGLE_SERVICES_JSON_BASE64` (Required)**
   - Base64-encoded contents of `app/google-services.json`, required by the Google Services Gradle plugin during `:app:assembleDebug`.
   - The workflow decodes this secret into `app/google-services.json` before assembling the APK (or falls back to an existing `app/google-services.json` if present, failing cleanly if neither exists).

3. **`FIREBASE_SERVICE_ACCOUNT_JSON` (Optional)**
   - Full JSON key of a Google Cloud / Firebase service account in project `amka-2011` with permission to write Firestore documents (e.g., `Cloud Datastore User` / `Firebase Admin`).
   - When present, the workflow automatically patches `/appConfig/latest` with the new release metadata.
   - When absent, the Firestore update step is skipped cleanly without failing the release build, and you can read `sha256`, `sizeBytes`, and `downloadUrl` from the Actions Job Summary or Release notes to update `/appConfig/latest` manually.

## Triggering a Release
- **From AI Studio:** Commit and push your changes to `main` (or `master`) using the AI Studio GitHub panel.
- **Manually in GitHub:** Open the **Actions** tab, select **Build & Release AmKa APK**, and click **Run workflow**.

After pushing or running manually:
- Check the **Actions** tab to monitor progress and inspect the build summary (`versionCode`, `versionName`, `sha256`, `sizeBytes`, and `downloadUrl`).
- Check the **Releases** page to download `amka-<versionName>.apk`.

## Automated Source Bundle (`bundle-code.yml`)
- **What it does:** `.github/workflows/bundle-code.yml` runs on every push to `main` or `master` (ignoring changes under `docs/**`) and collects tracked source/config files (`*.kt`, `*.kts`, `*.xml`, `*.yml`, `*.yaml`, `*.md`, `*.json`, `*.pro`, `*.properties`, `firestore.rules`, `firestore.indexes.json`, `gradlew`, `gradle/wrapper/gradle-wrapper.properties`) into a single Markdown bundle, committing and publishing it exclusively to the dedicated `code-bundle` branch with `chore: regenerate code bundle [skip ci]`.
- **Branch isolation:** `main` is never modified by this workflow, so normal push-to-main from AI Studio no longer requires a pull first.
- **Output location:** `docs/ALL_CODE.md` on the `code-bundle` branch (or `docs/ALL_CODE.md` indexing `docs/code/*.md` if the bundle exceeds ~4 MB).
- **Exclusions by design:** Only `git ls-files` tracked files are scanned, and `google-services.json`, `*.keystore`, `*.jks`, `*.p12`, `*.aab`, `*.apk`, `*.jar`, `*.so`, `*.base64`, `.env*`, `local.properties`, binary files, files over 500 KB, and anything under `build/`, `.gradle/`, `.idea/`, or `captures/` are explicitly excluded.
- **Manual trigger:** Open **Actions > Bundle Source Code for Review > Run workflow** in GitHub.
- **Reading the raw bundle:** Fetch the raw file URL directly from the `code-bundle` branch on GitHub:
  `https://raw.githubusercontent.com/<owner>/<repo>/code-bundle/docs/ALL_CODE.md`
