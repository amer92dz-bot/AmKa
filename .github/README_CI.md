# AmKa CI & Automated APK Releases

## Overview
The workflow in `.github/workflows/release-apk.yml` automatically tests and builds a signed, R8-minified AmKa **release** APK (`isMinifyEnabled = true`, `isShrinkResources = true`) whenever code is pushed to `main` or `master` (or when triggered manually), publishes it as a GitHub Release asset, and optionally updates the Firestore `/appConfig/latest` document so existing installs prompt users via AmKa's built-in self-updater.

Specifically, each run:
1. Checks out the repository and sets up Temurin JDK 21 with Gradle caching (matching `JavaVersion.VERSION_17` bytecode target in `app/build.gradle.kts`).
2. Computes `versionCode = 2 + github.run_number` and `versionName = 1.0.<run_number>`.
3. Decodes the persistent release keystore from `RELEASE_KEYSTORE_BASE64` into `release.keystore` (failing immediately if the keystore or any signing secret is missing) and decodes `GOOGLE_SERVICES_JSON_BASE64` into `app/google-services.json` if not already present.
4. Runs `./gradlew :app:testDebugUnitTest --console=plain`; if any test fails, the workflow halts before building or publishing a release.
5. Builds `:app:assembleRelease`, copies `app/build/outputs/apk/release/app-release.apk` to `amka-<versionName>.apk`, computes its SHA-256 checksum and byte size, and prints all release metadata to the Actions Job Summary.
6. Creates GitHub Release `v<versionName>` with the signed release APK attached and release notes containing `versionCode`, `versionName`, `sizeBytes`, `sha256`, and `downloadUrl`.
7. If `FIREBASE_SERVICE_ACCOUNT_JSON` is configured, updates `projects/amka-2011/databases/(default)/documents/appConfig/latest` via the Firestore REST API using the commit message (truncated to 2000 characters) as the changelog.

> **Important Upgrade Note:** Devices that previously installed a debug-signed APK must uninstall that debug APK once manually before installing a release-signed APK, because Android enforces matching signing certificates for in-place updates. All subsequent updates signed with the same persistent `release.keystore` will install in-place smoothly. **Back up `release.keystore` and `release.keystore.credentials.txt` securely outside Git:** losing the keystore makes future in-place updates to existing installs impossible.

## Required & Optional GitHub Secrets
Add secrets in your GitHub repository under **Settings > Secrets and variables > Actions > New repository secret**:

1. **`RELEASE_KEYSTORE_BASE64` (Required)**
   - `.gitignore` excludes `release.keystore`, `release.keystore.base64`, and `release.keystore.credentials.txt`, so GitHub Actions never receives them from git.
   - Set this secret to the base64 contents of your workspace `release.keystore` (`release.keystore.base64`).

2. **`RELEASE_KEYSTORE_PASSWORD` (Required)**
   - Keystore store password from `release.keystore.credentials.txt` (`KEYSTORE_PASSWORD`).

3. **`RELEASE_KEY_ALIAS` (Required)**
   - Signing key alias from `release.keystore.credentials.txt` (`KEY_ALIAS`, e.g., `amka-release`).

4. **`RELEASE_KEY_PASSWORD` (Required)**
   - Signing key password from `release.keystore.credentials.txt` (`KEY_PASSWORD`).

5. **`GOOGLE_SERVICES_JSON_BASE64` (Required)**
   - Base64-encoded contents of `app/google-services.json`, required by the Google Services Gradle plugin during `:app:assembleRelease`.
   - The workflow decodes this secret into `app/google-services.json` before testing and assembling the APK (or falls back to an existing `app/google-services.json` if present, failing cleanly if neither exists).

6. **`FIREBASE_SERVICE_ACCOUNT_JSON` (Optional)**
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

## Samsung One UI Background Notification Setup
Because AmKa is 100% free/Spark-only (no FCM server or Cloud Functions), background message alerts depend on keeping AmKa allowed to run on devices with aggressive battery management (especially Samsung One UI). Apply these settings once on each phone:
1. **AmKa Settings → Notifications:** Ensure notifications are enabled and leave **Keep connected** turned **ON**.
2. **Battery:** Android **Settings → Apps → AmKa → Battery → Unrestricted**.
3. **Background usage limits:** Android **Settings → Device care → Battery → Background usage limits**:
   - Add **AmKa** to **Never sleeping apps**.
   - Remove **AmKa** from **Sleeping apps** and **Deep sleeping apps** if listed.
4. **Mobile data:** Android **Settings → Apps → AmKa → Mobile data → Allow background data usage** (and **Allow data usage while Data saver is on** if you use Data saver).
5. **Chat heads (optional):** Android **Settings → Apps → AmKa → Appear on top** (Display over other apps) → **Allowed**.
6. **After reboot or force-stop:** Open AmKa once to restart the quiet background connection service.

