# AmKa — Full Code Bundle
Generated at: 2026-12-16T08:01:46Z
Commit: 45b6546
Files: 90

## Table of Contents
- .github/README_CI.md
- .github/workflows/bundle-code.yml
- .github/workflows/release-apk.yml
- app/build.gradle.kts
- app/proguard-rules.pro
- app/schemas/com.amka.ubayusuf.data.local.AmKaDatabase/3.json
- app/schemas/com.amka.ubayusuf.data.local.AmKaDatabase/4.json
- app/schemas/com.amka.ubayusuf.data.local.AmKaDatabase/5.json
- app/src/androidTest/java/com/amka/ubayusuf/ExampleInstrumentedTest.kt
- app/src/main/AndroidManifest.xml
- app/src/main/java/com/amka/ubayusuf/AmKaApplication.kt
- app/src/main/java/com/amka/ubayusuf/MainActivity.kt
- app/src/main/java/com/amka/ubayusuf/core/crypto/AttachmentCodec.kt
- app/src/main/java/com/amka/ubayusuf/core/crypto/SignalIdentityManager.kt
- app/src/main/java/com/amka/ubayusuf/core/crypto/SignalMessagingEngine.kt
- app/src/main/java/com/amka/ubayusuf/core/crypto/SqlCipherSignalProtocolStore.kt
- app/src/main/java/com/amka/ubayusuf/core/firebase/CredentialAuthHelper.kt
- app/src/main/java/com/amka/ubayusuf/core/firebase/FirebaseSparkProvider.kt
- app/src/main/java/com/amka/ubayusuf/core/firebase/FirestoreErrorHandler.kt
- app/src/main/java/com/amka/ubayusuf/core/i18n/LocaleWrapper.kt
- app/src/main/java/com/amka/ubayusuf/core/preferences/UserPreferencesRepository.kt
- app/src/main/java/com/amka/ubayusuf/core/security/KeystoreVaultKeyManager.kt
- app/src/main/java/com/amka/ubayusuf/data/auth/AccountDeletionCoordinator.kt
- app/src/main/java/com/amka/ubayusuf/data/auth/AuthAndAccountRepository.kt
- app/src/main/java/com/amka/ubayusuf/data/auth/UsernameDirectory.kt
- app/src/main/java/com/amka/ubayusuf/data/local/AmKaDaos.kt
- app/src/main/java/com/amka/ubayusuf/data/local/AmKaDatabase.kt
- app/src/main/java/com/amka/ubayusuf/data/local/AmKaEntities.kt
- app/src/main/java/com/amka/ubayusuf/data/messaging/ChatRelayRepository.kt
- app/src/main/java/com/amka/ubayusuf/data/messaging/LocalAttachmentStorage.kt
- app/src/main/java/com/amka/ubayusuf/data/remote/FirestoreModels.kt
- app/src/main/java/com/amka/ubayusuf/data/update/AppUpdateModels.kt
- app/src/main/java/com/amka/ubayusuf/data/update/AppUpdateRepository.kt
- app/src/main/java/com/amka/ubayusuf/ui/AppViewModel.kt
- app/src/main/java/com/amka/ubayusuf/ui/auth/AuthScreen.kt
- app/src/main/java/com/amka/ubayusuf/ui/chat/ChatsTab.kt
- app/src/main/java/com/amka/ubayusuf/ui/chat/ConversationScreen.kt
- app/src/main/java/com/amka/ubayusuf/ui/components/AmKaAvatar.kt
- app/src/main/java/com/amka/ubayusuf/ui/gate/GateStatusScreens.kt
- app/src/main/java/com/amka/ubayusuf/ui/shell/FamilyAndAdminTabs.kt
- app/src/main/java/com/amka/ubayusuf/ui/shell/MainShellScreen.kt
- app/src/main/java/com/amka/ubayusuf/ui/shell/SettingsTab.kt
- app/src/main/java/com/amka/ubayusuf/ui/theme/Color.kt
- app/src/main/java/com/amka/ubayusuf/ui/theme/Theme.kt
- app/src/main/java/com/amka/ubayusuf/ui/theme/Type.kt
- app/src/main/java/com/amka/ubayusuf/ui/update/AppUpdateDialog.kt
- app/src/main/res/drawable/ic_launcher_background.xml
- app/src/main/res/drawable/ic_launcher_foreground.xml
- app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml
- app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml
- app/src/main/res/values-ar-night/themes.xml
- app/src/main/res/values-ar/strings.xml
- app/src/main/res/values-ar/themes.xml
- app/src/main/res/values-night/themes.xml
- app/src/main/res/values/colors.xml
- app/src/main/res/values/strings.xml
- app/src/main/res/values/themes.xml
- app/src/main/res/xml/backup_rules.xml
- app/src/main/res/xml/data_extraction_rules.xml
- app/src/main/res/xml/file_paths.xml
- app/src/test/java/com/amka/ubayusuf/ExampleRobolectricTest.kt
- app/src/test/java/com/amka/ubayusuf/ExampleUnitTest.kt
- app/src/test/java/com/amka/ubayusuf/core/crypto/AttachmentCodecTest.kt
- app/src/test/java/com/amka/ubayusuf/core/crypto/SignalIdentityManagerTest.kt
- app/src/test/java/com/amka/ubayusuf/core/crypto/SignalMessagingProtocolTest.kt
- app/src/test/java/com/amka/ubayusuf/core/firebase/FirebaseSparkInitializationTest.kt
- app/src/test/java/com/amka/ubayusuf/core/security/KeystoreVaultKeyManagerTest.kt
- app/src/test/java/com/amka/ubayusuf/data/auth/UsernameAndContactFlowTest.kt
- app/src/test/java/com/amka/ubayusuf/data/local/AmKaDatabaseMigrationTest.kt
- app/src/test/java/com/amka/ubayusuf/data/local/AmKaDatabaseTest.kt
- app/src/test/java/com/amka/ubayusuf/data/messaging/ChatRelayEndToEndTest.kt
- app/src/test/java/com/amka/ubayusuf/data/messaging/DisappearingMessageCleanupTest.kt
- app/src/test/java/com/amka/ubayusuf/data/messaging/ImageCompressionAndStorageTest.kt
- app/src/test/java/com/amka/ubayusuf/data/update/AppUpdateTest.kt
- app/src/test/java/com/amka/ubayusuf/ui/AmKaAttachmentUiRobolectricTest.kt
- app/src/test/java/com/amka/ubayusuf/ui/AmKaAvatarAndThemeRobolectricTest.kt
- app/src/test/java/com/amka/ubayusuf/ui/AmKaChatUiRobolectricTest.kt
- app/src/test/java/com/amka/ubayusuf/ui/AmKaGlobalFontAuditRobolectricTest.kt
- app/src/test/java/com/amka/ubayusuf/ui/AmKaLocalIdentityRecoveryRobolectricTest.kt
- app/src/test/java/com/amka/ubayusuf/ui/AmKaPresenceAndTypingRobolectricTest.kt
- app/src/test/java/com/amka/ubayusuf/ui/AmKaUiFoundationRobolectricTest.kt
- build.gradle.kts
- firebase.json
- firestore.indexes.json
- firestore.rules
- gradle.properties
- gradle/wrapper/gradle-wrapper.properties
- gradlew
- metadata.json
- settings.gradle.kts

---

## .github/README_CI.md
```markdown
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
- **What it does:** `.github/workflows/bundle-code.yml` runs on every push to `main` or `master` (ignoring changes under `docs/ALL_CODE.md` and `docs/code/**`) and collects tracked source/config files (`*.kt`, `*.kts`, `*.xml`, `*.yml`, `*.yaml`, `*.md`, `*.json`, `*.pro`, `*.properties`, `firestore.rules`, `firestore.indexes.json`, `gradlew`, `gradle/wrapper/gradle-wrapper.properties`) into a single Markdown file, committing it back with `chore: regenerate code bundle [skip ci]`.
- **Output location:** `docs/ALL_CODE.md` (or `docs/ALL_CODE.md` indexing `docs/code/*.md` if the bundle exceeds ~4 MB).
- **Exclusions by design:** Only `git ls-files` tracked files are scanned, and `google-services.json`, `*.keystore`, `*.jks`, `*.p12`, `*.aab`, `*.apk`, `*.jar`, `*.so`, `*.base64`, `.env*`, `local.properties`, binary files, files over 500 KB, and anything under `build/`, `.gradle/`, `.idea/`, or `captures/` are explicitly excluded.
- **Manual trigger:** Open **Actions > Bundle Source Code for Review > Run workflow** in GitHub.
- **Reading the raw bundle:** Fetch the raw file URL directly from GitHub:
  `https://raw.githubusercontent.com/<owner>/<repo>/<branch>/docs/ALL_CODE.md`
```

## .github/workflows/bundle-code.yml
```yaml
name: Bundle Source Code for Review

on:
  push:
    branches: [main, master]
    paths-ignore:
      - 'docs/ALL_CODE.md'
      - 'docs/code/**'
  workflow_dispatch:

permissions:
  contents: write

jobs:
  bundle:
    name: Generate docs/ALL_CODE.md
    runs-on: ubuntu-latest

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4
        with:
          fetch-depth: 0

      - name: Generate consolidated source bundle
        run: |
          python3 - <<'PY'
          import os
          import re
          import shutil
          import subprocess
          from datetime import datetime, timezone

          MAX_FILE_BYTES = 500 * 1024
          SPLIT_THRESHOLD_BYTES = 4 * 1024 * 1024

          INCLUDE_EXTS = {
              ".kt",
              ".kts",
              ".xml",
              ".yml",
              ".yaml",
              ".md",
              ".json",
              ".pro",
              ".properties",
          }
          INCLUDE_EXACT = {
              "firestore.rules",
              "firestore.indexes.json",
              "gradlew",
              "gradle/wrapper/gradle-wrapper.properties",
          }

          EXCLUDE_DIRS = {
              "build",
              ".gradle",
              ".idea",
              "captures",
              ".build-outputs",
              ".git",
          }
          EXCLUDE_EXTS = {
              ".keystore",
              ".jks",
              ".p12",
              ".aab",
              ".apk",
              ".jar",
              ".so",
              ".base64",
              ".pem",
              ".key",
              ".p8",
              ".pfx",
              ".der",
          }
          EXCLUDE_BASENAMES = {
              "google-services.json",
              "local.properties",
          }

          def is_included(rel_path: str) -> bool:
              norm = rel_path.replace("\\", "/")
              if norm == "docs/ALL_CODE.md" or norm.startswith("docs/code/"):
                  return False

              parts = norm.split("/")
              dir_parts = parts[:-1]
              basename = parts[-1]
              low_base = basename.lower()

              if any(d in EXCLUDE_DIRS for d in dir_parts):
                  return False
              if low_base in EXCLUDE_BASENAMES or low_base.startswith(".env"):
                  return False

              _, ext = os.path.splitext(low_base)
              if ext in EXCLUDE_EXTS:
                  return False

              if norm in INCLUDE_EXACT or low_base in {"firestore.rules", "firestore.indexes.json"}:
                  return True
              if ext in INCLUDE_EXTS:
                  return True
              return False

          def is_binary(path: str, raw: bytes) -> bool:
              if b"\x00" in raw:
                  return True
              if shutil.which("file"):
                  res = subprocess.run(
                      ["file", "--mime", "-b", path],
                      capture_output=True,
                      text=True,
                      check=False,
                  )
                  if res.returncode == 0 and "charset=binary" in res.stdout.lower():
                      return True
              try:
                  raw.decode("utf-8")
              except UnicodeDecodeError:
                  return True
              return False

          def lang_for_path(rel_path: str) -> str:
              low = rel_path.lower()
              if low.endswith("firestore.rules"):
                  return "text"
              _, ext = os.path.splitext(low)
              return {
                  ".kt": "kotlin",
                  ".kts": "kotlin",
                  ".groovy": "groovy",
                  ".gradle": "groovy",
                  ".xml": "xml",
                  ".yml": "yaml",
                  ".yaml": "yaml",
                  ".json": "json",
                  ".md": "markdown",
              }.get(ext, "text")

          def fence_for_content(text: str) -> str:
              runs = [len(m.group(0)) for m in re.finditer(r"`{3,}", text)]
              width = max(runs, default=2) + 1
              return "`" * max(3, width)

          git_out = subprocess.check_output(["git", "ls-files", "-z"])
          tracked = [p.decode("utf-8") for p in git_out.split(b"\x00") if p]

          selected = []
          skipped = []
          for rel in sorted(tracked):
              if not is_included(rel):
                  continue
              if not os.path.isfile(rel):
                  continue
              size = os.path.getsize(rel)
              if size > MAX_FILE_BYTES:
                  skipped.append((rel, f"exceeds {MAX_FILE_BYTES} bytes ({size})"))
                  continue
              with open(rel, "rb") as f:
                  raw = f.read()
              if is_binary(rel, raw):
                  skipped.append((rel, "binary"))
                  continue
              text = raw.decode("utf-8")
              selected.append((rel, size, text))

          utc_now = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
          short_sha = subprocess.check_output(
              ["git", "rev-parse", "--short", "HEAD"], text=True
          ).strip()
          total_source_bytes = sum(sz for _, sz, _ in selected)

          def render_section(rel: str, text: str) -> str:
              lang = lang_for_path(rel)
              fence = fence_for_content(text)
              body = text.rstrip("\n")
              return f"## {rel}\n{fence}{lang}\n{body}\n{fence}\n"

          def render_bundle(entries, title="AmKa — Full Code Bundle") -> str:
              lines = [
                  f"# {title}",
                  f"Generated at: {utc_now}",
                  f"Commit: {short_sha}",
                  f"Files: {len(entries)}",
                  "",
                  "## Table of Contents",
              ]
              for rel, _, _ in entries:
                  lines.append(f"- {rel}")
              lines.extend(["", "---", ""])
              for rel, _, text in entries:
                  lines.append(render_section(rel, text))
              return "\n".join(lines).rstrip() + "\n"

          os.makedirs("docs", exist_ok=True)
          single_doc = render_bundle(selected)
          single_bytes = len(single_doc.encode("utf-8"))

          generated_files = []
          if single_bytes <= SPLIT_THRESHOLD_BYTES:
              if os.path.isdir("docs/code"):
                  shutil.rmtree("docs/code")
              with open("docs/ALL_CODE.md", "w", encoding="utf-8") as f:
                  f.write(single_doc)
              generated_files.append(("docs/ALL_CODE.md", single_bytes))
              mode = "single-file"
          else:
              if os.path.isdir("docs/code"):
                  shutil.rmtree("docs/code")
              os.makedirs("docs/code", exist_ok=True)
              groups = {}
              for item in selected:
                  rel = item[0]
                  if "/" in rel:
                      group_key = rel.split("/", 1)[0].lstrip(".") or "config"
                  elif rel.startswith("firestore"):
                      group_key = "firestore"
                  else:
                      group_key = "root"
                  groups.setdefault(group_key, []).append(item)

              index_lines = [
                  "# AmKa — Full Code Bundle (Split Index)",
                  f"Generated at: {utc_now}",
                  f"Commit: {short_sha}",
                  f"Files: {len(selected)}",
                  f"Mode: split (single-file output {single_bytes} bytes > {SPLIT_THRESHOLD_BYTES} bytes)",
                  "",
                  "## Bundle Parts",
              ]
              for group_key in sorted(groups):
                  part_rel = f"docs/code/{group_key}.md"
                  part_entries = groups[group_key]
                  part_doc = render_bundle(part_entries, title=f"AmKa — Code Bundle ({group_key})")
                  part_bytes = len(part_doc.encode("utf-8"))
                  with open(part_rel, "w", encoding="utf-8") as f:
                      f.write(part_doc)
                  generated_files.append((part_rel, part_bytes))
                  index_lines.append(f"- [{part_rel}](code/{group_key}.md) ({len(part_entries)} files, {part_bytes} bytes)")

              index_doc = "\n".join(index_lines) + "\n"
              with open("docs/ALL_CODE.md", "w", encoding="utf-8") as f:
                  f.write(index_doc)
              generated_files.insert(0, ("docs/ALL_CODE.md", len(index_doc.encode("utf-8"))))
              mode = "split"

          total_generated_bytes = sum(sz for _, sz in generated_files)
          summary_path = os.environ.get("GITHUB_STEP_SUMMARY")
          summary_lines = [
              "### AmKa Source Code Bundle",
              f"- **Mode:** `{mode}`",
              f"- **Total files bundled:** `{len(selected)}`",
              f"- **Total source bytes:** `{total_source_bytes}`",
              f"- **Generated bundle size:** `{total_generated_bytes}` bytes",
          ]
          for path_out, sz_out in generated_files:
              summary_lines.append(f"- **Output:** `{path_out}` (`{sz_out}` bytes)")
          if skipped:
              summary_lines.append(f"- **Skipped (>500KB or binary):** `{len(skipped)}`")

          print("\n".join(summary_lines))
          if summary_path:
              with open(summary_path, "a", encoding="utf-8") as sf:
                  sf.write("\n".join(summary_lines) + "\n")
          PY

      - name: Commit and push updated bundle
        run: |
          git config user.name "github-actions[bot]"
          git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
          git add -- docs/ALL_CODE.md
          if git ls-files --error-unmatch docs/code >/dev/null 2>&1 || [ -d docs/code ]; then
            git add -A -- docs/code
          fi
          if git diff --cached --quiet; then
            echo "No changes in docs/ALL_CODE.md; skipping commit."
            exit 0
          fi
          git commit -m "chore: regenerate code bundle [skip ci]"
          git push origin "HEAD:${GITHUB_REF_NAME}"
```

## .github/workflows/release-apk.yml
```yaml
name: Build & Release AmKa APK

on:
  push:
    branches: [main, master]
  workflow_dispatch:

permissions:
  contents: write

jobs:
  build:
    name: Build Debug APK & Publish Release
    runs-on: ubuntu-latest

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Set up JDK 21 (Temurin) with Gradle cache
        uses: actions/setup-java@v4
        with:
          distribution: 'temurin'
          java-version: '21'
          cache: 'gradle'

      - name: Make Gradle wrapper executable
        run: chmod +x gradlew

      - name: Compute release version metadata
        run: |
          VERSION_CODE=$((2 + GITHUB_RUN_NUMBER))
          VERSION_NAME="1.0.${GITHUB_RUN_NUMBER}"
          echo "AMKA_VERSION_CODE=${VERSION_CODE}" >> "$GITHUB_ENV"
          echo "AMKA_VERSION_NAME=${VERSION_NAME}" >> "$GITHUB_ENV"

      - name: Provision debug signing keystore
        env:
          DEBUG_KEYSTORE_BASE64: ${{ secrets.DEBUG_KEYSTORE_BASE64 }}
        run: |
          if [ -f debug.keystore ]; then
            echo "Using tracked debug.keystore from repository."
          elif [ -n "$DEBUG_KEYSTORE_BASE64" ]; then
            printf '%s' "$DEBUG_KEYSTORE_BASE64" | tr -d '[:space:]' | base64 --decode > debug.keystore
            echo "Decoded DEBUG_KEYSTORE_BASE64 into debug.keystore."
          else
            echo "::error::Missing DEBUG_KEYSTORE_BASE64 secret. Add DEBUG_KEYSTORE_BASE64 in Settings > Secrets and variables > Actions."
            exit 1
          fi

      - name: Provision google-services.json
        env:
          GOOGLE_SERVICES_JSON_BASE64: ${{ secrets.GOOGLE_SERVICES_JSON_BASE64 }}
        run: |
          if [ -n "$GOOGLE_SERVICES_JSON_BASE64" ]; then
            printf '%s' "$GOOGLE_SERVICES_JSON_BASE64" | tr -d '[:space:]' | base64 --decode > app/google-services.json
            echo "Decoded GOOGLE_SERVICES_JSON_BASE64 into app/google-services.json."
          elif [ -f app/google-services.json ]; then
            echo "Using existing app/google-services.json from repository."
          else
            echo "::error::Missing GOOGLE_SERVICES_JSON_BASE64 secret. Add GOOGLE_SERVICES_JSON_BASE64 in Settings > Secrets and variables > Actions."
            exit 1
          fi

      - name: Assemble debug APK
        run: |
          ./gradlew :app:assembleDebug \
            -PamkaVersionCode="${AMKA_VERSION_CODE}" \
            -PamkaVersionName="${AMKA_VERSION_NAME}"

      - name: Locate APK and compute release metadata
        run: |
          SRC_APK="app/build/outputs/apk/debug/app-debug.apk"
          if [ ! -f "$SRC_APK" ]; then
            echo "::error::Built APK not found at $SRC_APK"
            exit 1
          fi
          ASSET_NAME="amka-${AMKA_VERSION_NAME}.apk"
          cp "$SRC_APK" "$ASSET_NAME"
          SHA256=$(sha256sum "$ASSET_NAME" | awk '{print $1}' | tr '[:upper:]' '[:lower:]')
          SIZE_BYTES=$(stat -c%s "$ASSET_NAME")
          DOWNLOAD_URL="https://github.com/${GITHUB_REPOSITORY}/releases/download/v${AMKA_VERSION_NAME}/${ASSET_NAME}"

          echo "ASSET_NAME=${ASSET_NAME}" >> "$GITHUB_ENV"
          echo "APK_SHA256=${SHA256}" >> "$GITHUB_ENV"
          echo "APK_SIZE_BYTES=${SIZE_BYTES}" >> "$GITHUB_ENV"
          echo "APK_DOWNLOAD_URL=${DOWNLOAD_URL}" >> "$GITHUB_ENV"

      - name: Write build metadata to job summary
        run: |
          {
            echo "### AmKa Debug APK Release"
            echo "- **versionCode:** \`${AMKA_VERSION_CODE}\`"
            echo "- **versionName:** \`${AMKA_VERSION_NAME}\`"
            echo "- **Asset:** \`${ASSET_NAME}\`"
            echo "- **sizeBytes:** \`${APK_SIZE_BYTES}\`"
            echo "- **sha256:** \`${APK_SHA256}\`"
            echo "- **downloadUrl:** ${APK_DOWNLOAD_URL}"
          } >> "$GITHUB_STEP_SUMMARY"

      - name: Create GitHub Release
        uses: softprops/action-gh-release@v2
        env:
          GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
        with:
          tag_name: v${{ env.AMKA_VERSION_NAME }}
          name: AmKa v${{ env.AMKA_VERSION_NAME }}
          files: ${{ env.ASSET_NAME }}
          body: |
            Automated AmKa release build.

            - **versionCode:** `${{ env.AMKA_VERSION_CODE }}`
            - **versionName:** `${{ env.AMKA_VERSION_NAME }}`
            - **sizeBytes:** `${{ env.APK_SIZE_BYTES }}`
            - **sha256:** `${{ env.APK_SHA256 }}`
            - **downloadUrl:** ${{ env.APK_DOWNLOAD_URL }}

      - name: Check optional Firestore secret
        id: check_firestore
        env:
          FIREBASE_SA: ${{ secrets.FIREBASE_SERVICE_ACCOUNT_JSON }}
        run: |
          if [ -n "$FIREBASE_SA" ]; then
            echo "enabled=true" >> "$GITHUB_OUTPUT"
          else
            echo "enabled=false" >> "$GITHUB_OUTPUT"
          fi

      - name: Authenticate to Google Cloud for Firestore update
        id: gcp_auth
        if: steps.check_firestore.outputs.enabled == 'true'
        uses: google-github-actions/auth@v2
        with:
          credentials_json: ${{ secrets.FIREBASE_SERVICE_ACCOUNT_JSON }}
          create_credentials_file: false
          token_format: 'access_token'
          access_token_scopes: 'https://www.googleapis.com/auth/datastore'

      - name: Update Firestore /appConfig/latest
        if: steps.check_firestore.outputs.enabled == 'true'
        env:
          GCP_ACCESS_TOKEN: ${{ steps.gcp_auth.outputs.access_token }}
        run: |
          if [ -z "$GCP_ACCESS_TOKEN" ]; then
            echo "::error::Failed to obtain Google Cloud access token for Firestore update."
            exit 1
          fi
          CHANGELOG="$(git log -1 --pretty=%B | python3 -c 'import sys; print(sys.stdin.read().strip()[:2000], end="")')"
          PUBLISHED_AT="$(date -u +"%Y-%m-%dT%H:%M:%SZ")"
          jq -n \
            --arg versionCode "$AMKA_VERSION_CODE" \
            --arg versionName "$AMKA_VERSION_NAME" \
            --arg downloadUrl "$APK_DOWNLOAD_URL" \
            --arg sha256 "$APK_SHA256" \
            --arg sizeBytes "$APK_SIZE_BYTES" \
            --arg changelog "$CHANGELOG" \
            --arg publishedAt "$PUBLISHED_AT" \
            '{
              fields: {
                versionCode: { integerValue: $versionCode },
                versionName: { stringValue: $versionName },
                downloadUrl: { stringValue: $downloadUrl },
                sha256: { stringValue: $sha256 },
                sizeBytes: { integerValue: $sizeBytes },
                changelog: { stringValue: $changelog },
                publishedAt: { timestampValue: $publishedAt }
              }
            }' > firestore_payload.json
          curl -fsS -X PATCH \
            -H "Authorization: Bearer ${GCP_ACCESS_TOKEN}" \
            -H "Content-Type: application/json" \
            --data-binary @firestore_payload.json \
            "https://firestore.googleapis.com/v1/projects/amka-2011/databases/(default)/documents/appConfig/latest" >/dev/null
          rm -f firestore_payload.json
          echo "Updated Firestore /appConfig/latest successfully."
```

## app/build.gradle.kts
```kotlin
plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.amka.ubayusuf"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.amka.ubayusuf"
    minSdk = 24
    targetSdk = 36
    versionCode = (project.findProperty("amkaVersionCode") as String?)?.toIntOrNull() ?: 1
    versionName = (project.findProperty("amkaVersionName") as String?) ?: "1.0.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("release")
    }
    debug {
      // Do not remove or modify this signingConfig assignment. It is necessary for Android apps in
      // AI Studio.
      signingConfig = signingConfigs.getByName("debugConfig")
      ndk {
        abiFilters += listOf("arm64-v8a", "x86_64")
      }
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    isCoreLibraryDesugaringEnabled = true
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions {
    unitTests {
      isIncludeAndroidResources = true
      all { test ->
        val preCachedM2 = file("/home/appuser/.m2/repository")
        if (preCachedM2.exists() && System.getProperty("maven.repo.local").isNullOrBlank()) {
          test.systemProperty("maven.repo.local", preCachedM2.absolutePath)
        }
      }
    }
  }
  sourceSets {
    getByName("debug").assets.directories.add("$projectDir/schemas")
  }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
  packaging {
    jniLibs {
      useLegacyPackaging = true
      excludes += listOf("**/libsignal_jni_testing.so")
    }
    resources {
      excludes +=
        listOf(
          "**/*.dylib",
          "**/*.dll",
          "/*.dylib",
          "/*.dll",
          "**/libsignal_jni_testing.so",
          "assets/acknowledgments/libsignal-testing.md",
          "META-INF/*.kotlin_module",
        )
    }
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

// Google Services Gradle plugin processes app/google-services.json with strict package matching.

ksp {
  arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.annotation)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.sqlite)
  implementation(libs.androidx.work.runtime.ktx)
  implementation(libs.coil.compose)
  // implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.auth)
  implementation(libs.androidx.credentials)
  implementation(libs.androidx.credentials.play.services)
  implementation(libs.googleid)
  // implementation(libs.firebase.appcheck.recaptcha)
  // implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.kotlinx.serialization.json)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  // implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  // implementation(libs.retrofit)
  implementation(libs.sqlcipher.android)
  implementation(libs.libsignal.android)
  coreLibraryDesugaring(libs.desugar.jdk.libs)

  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation(libs.androidx.room.testing)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  // "ksp"(libs.moshi.kotlin.codegen)
}
```

## app/proguard-rules.pro
```text
# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
```

## app/schemas/com.amka.ubayusuf.data.local.AmKaDatabase/3.json
```json
{
  "formatVersion": 1,
  "database": {
    "version": 3,
    "identityHash": "c253525b8b89edf9487ed10fcaaa1ffd",
    "entities": [
      {
        "tableName": "members",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `firstName` TEXT NOT NULL, `lastName` TEXT NOT NULL, `photoUrl` TEXT, `status` TEXT NOT NULL, `hideOnlineStatus` INTEGER NOT NULL, `hideLastSeen` INTEGER NOT NULL, `isOnline` INTEGER NOT NULL, `lastSeenAtMs` INTEGER, `isBlocked` INTEGER NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "firstName",
            "columnName": "firstName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "lastName",
            "columnName": "lastName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "photoUrl",
            "columnName": "photoUrl",
            "affinity": "TEXT"
          },
          {
            "fieldPath": "status",
            "columnName": "status",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "hideOnlineStatus",
            "columnName": "hideOnlineStatus",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "hideLastSeen",
            "columnName": "hideLastSeen",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "isOnline",
            "columnName": "isOnline",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "lastSeenAtMs",
            "columnName": "lastSeenAtMs",
            "affinity": "INTEGER"
          },
          {
            "fieldPath": "isBlocked",
            "columnName": "isBlocked",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "updatedAtMs",
            "columnName": "updatedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid"
          ]
        }
      },
      {
        "tableName": "conversations",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`conversationId` TEXT NOT NULL, `peerUid` TEXT NOT NULL, `peerNameSnapshot` TEXT NOT NULL, `lastMessagePreview` TEXT NOT NULL, `lastMessageAtMs` INTEGER NOT NULL, `unreadCount` INTEGER NOT NULL, `peerIdentityChanged` INTEGER NOT NULL, `defaultExpiryMs` INTEGER NOT NULL, PRIMARY KEY(`conversationId`))",
        "fields": [
          {
            "fieldPath": "conversationId",
            "columnName": "conversationId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "peerUid",
            "columnName": "peerUid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "peerNameSnapshot",
            "columnName": "peerNameSnapshot",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "lastMessagePreview",
            "columnName": "lastMessagePreview",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "lastMessageAtMs",
            "columnName": "lastMessageAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "unreadCount",
            "columnName": "unreadCount",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "peerIdentityChanged",
            "columnName": "peerIdentityChanged",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "defaultExpiryMs",
            "columnName": "defaultExpiryMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "conversationId"
          ]
        }
      },
      {
        "tableName": "messages",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`messageId` TEXT NOT NULL, `conversationId` TEXT NOT NULL, `senderUid` TEXT NOT NULL, `recipientUid` TEXT NOT NULL, `bodyText` TEXT NOT NULL, `mediaType` TEXT, `localMediaPath` TEXT, `deliveryStatus` TEXT NOT NULL, `sentAtMs` INTEGER NOT NULL, `expiresAtMs` INTEGER NOT NULL, `isRead` INTEGER NOT NULL, `signalMsgType` INTEGER NOT NULL, PRIMARY KEY(`messageId`))",
        "fields": [
          {
            "fieldPath": "messageId",
            "columnName": "messageId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "conversationId",
            "columnName": "conversationId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "senderUid",
            "columnName": "senderUid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "recipientUid",
            "columnName": "recipientUid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "bodyText",
            "columnName": "bodyText",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "mediaType",
            "columnName": "mediaType",
            "affinity": "TEXT"
          },
          {
            "fieldPath": "localMediaPath",
            "columnName": "localMediaPath",
            "affinity": "TEXT"
          },
          {
            "fieldPath": "deliveryStatus",
            "columnName": "deliveryStatus",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "sentAtMs",
            "columnName": "sentAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "expiresAtMs",
            "columnName": "expiresAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "isRead",
            "columnName": "isRead",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "signalMsgType",
            "columnName": "signalMsgType",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "messageId"
          ]
        },
        "indices": [
          {
            "name": "index_messages_conversationId_sentAtMs",
            "unique": false,
            "columnNames": [
              "conversationId",
              "sentAtMs"
            ],
            "orders": [],
            "createSql": "CREATE INDEX IF NOT EXISTS `index_messages_conversationId_sentAtMs` ON `${TABLE_NAME}` (`conversationId`, `sentAtMs`)"
          },
          {
            "name": "index_messages_expiresAtMs",
            "unique": false,
            "columnNames": [
              "expiresAtMs"
            ],
            "orders": [],
            "createSql": "CREATE INDEX IF NOT EXISTS `index_messages_expiresAtMs` ON `${TABLE_NAME}` (`expiresAtMs`)"
          }
        ]
      },
      {
        "tableName": "signal_identities",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `deviceId` TEXT NOT NULL, `keyVersion` INTEGER NOT NULL, `registrationId` INTEGER NOT NULL, `identityKeyPairB64` TEXT NOT NULL, `identityKeyPubB64` TEXT NOT NULL, `signedPreKeyId` INTEGER NOT NULL, `signedPreKeyRecordB64` TEXT NOT NULL, `kyberPreKeyId` INTEGER NOT NULL, `kyberPreKeyRecordB64` TEXT NOT NULL, `createdAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "deviceId",
            "columnName": "deviceId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "keyVersion",
            "columnName": "keyVersion",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "registrationId",
            "columnName": "registrationId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "identityKeyPairB64",
            "columnName": "identityKeyPairB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "identityKeyPubB64",
            "columnName": "identityKeyPubB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "signedPreKeyId",
            "columnName": "signedPreKeyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "signedPreKeyRecordB64",
            "columnName": "signedPreKeyRecordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "kyberPreKeyId",
            "columnName": "kyberPreKeyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "kyberPreKeyRecordB64",
            "columnName": "kyberPreKeyRecordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "createdAtMs",
            "columnName": "createdAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid"
          ]
        }
      },
      {
        "tableName": "signal_prekeys",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `keyVersion` INTEGER NOT NULL, `keyId` INTEGER NOT NULL, `recordB64` TEXT NOT NULL, `isUploaded` INTEGER NOT NULL, PRIMARY KEY(`uid`, `keyVersion`, `keyId`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "keyVersion",
            "columnName": "keyVersion",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "keyId",
            "columnName": "keyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "recordB64",
            "columnName": "recordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "isUploaded",
            "columnName": "isUploaded",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "keyVersion",
            "keyId"
          ]
        }
      },
      {
        "tableName": "signal_kyber_used_base_keys",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `kyberPreKeyId` INTEGER NOT NULL, `signedPreKeyId` INTEGER NOT NULL, `baseKeyB64` TEXT NOT NULL, `usedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`, `kyberPreKeyId`, `baseKeyB64`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "kyberPreKeyId",
            "columnName": "kyberPreKeyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "signedPreKeyId",
            "columnName": "signedPreKeyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "baseKeyB64",
            "columnName": "baseKeyB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "usedAtMs",
            "columnName": "usedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "kyberPreKeyId",
            "baseKeyB64"
          ]
        }
      },
      {
        "tableName": "signal_sessions",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `remoteName` TEXT NOT NULL, `deviceId` INTEGER NOT NULL, `recordB64` TEXT NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`, `remoteName`, `deviceId`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "remoteName",
            "columnName": "remoteName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "deviceId",
            "columnName": "deviceId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "recordB64",
            "columnName": "recordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "updatedAtMs",
            "columnName": "updatedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "remoteName",
            "deviceId"
          ]
        }
      },
      {
        "tableName": "signal_peer_identities",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `remoteName` TEXT NOT NULL, `deviceId` INTEGER NOT NULL, `identityKeyB64` TEXT NOT NULL, `identityChanged` INTEGER NOT NULL, `verified` INTEGER NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`, `remoteName`, `deviceId`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "remoteName",
            "columnName": "remoteName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "deviceId",
            "columnName": "deviceId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "identityKeyB64",
            "columnName": "identityKeyB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "identityChanged",
            "columnName": "identityChanged",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "verified",
            "columnName": "verified",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "updatedAtMs",
            "columnName": "updatedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "remoteName",
            "deviceId"
          ]
        }
      },
      {
        "tableName": "signal_sender_keys",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `remoteName` TEXT NOT NULL, `deviceId` INTEGER NOT NULL, `distributionId` TEXT NOT NULL, `recordB64` TEXT NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`, `remoteName`, `deviceId`, `distributionId`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "remoteName",
            "columnName": "remoteName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "deviceId",
            "columnName": "deviceId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "distributionId",
            "columnName": "distributionId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "recordB64",
            "columnName": "recordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "updatedAtMs",
            "columnName": "updatedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "remoteName",
            "deviceId",
            "distributionId"
          ]
        }
      },
      {
        "tableName": "security_events",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`alertId` TEXT NOT NULL, `type` TEXT NOT NULL, `bindingSeq` INTEGER NOT NULL, `newDeviceId` TEXT NOT NULL, `newDeviceLabel` TEXT NOT NULL, `acknowledged` INTEGER NOT NULL, `createdAtMs` INTEGER NOT NULL, PRIMARY KEY(`alertId`))",
        "fields": [
          {
            "fieldPath": "alertId",
            "columnName": "alertId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "type",
            "columnName": "type",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "bindingSeq",
            "columnName": "bindingSeq",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "newDeviceId",
            "columnName": "newDeviceId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "newDeviceLabel",
            "columnName": "newDeviceLabel",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "acknowledged",
            "columnName": "acknowledged",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "createdAtMs",
            "columnName": "createdAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "alertId"
          ]
        }
      },
      {
        "tableName": "pending_deletions",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `phase` TEXT NOT NULL, `knownPeerUidsCsv` TEXT NOT NULL, `startedAtMs` INTEGER NOT NULL, `lastError` TEXT, PRIMARY KEY(`uid`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "phase",
            "columnName": "phase",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "knownPeerUidsCsv",
            "columnName": "knownPeerUidsCsv",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "startedAtMs",
            "columnName": "startedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "lastError",
            "columnName": "lastError",
            "affinity": "TEXT"
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid"
          ]
        }
      }
    ],
    "setupQueries": [
      "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
      "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'c253525b8b89edf9487ed10fcaaa1ffd')"
    ]
  }
}
```

## app/schemas/com.amka.ubayusuf.data.local.AmKaDatabase/4.json
```json
{
  "formatVersion": 1,
  "database": {
    "version": 4,
    "identityHash": "c253525b8b89edf9487ed10fcaaa1ffd",
    "entities": [
      {
        "tableName": "members",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `firstName` TEXT NOT NULL, `lastName` TEXT NOT NULL, `photoUrl` TEXT, `status` TEXT NOT NULL, `hideOnlineStatus` INTEGER NOT NULL, `hideLastSeen` INTEGER NOT NULL, `isOnline` INTEGER NOT NULL, `lastSeenAtMs` INTEGER, `isBlocked` INTEGER NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "firstName",
            "columnName": "firstName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "lastName",
            "columnName": "lastName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "photoUrl",
            "columnName": "photoUrl",
            "affinity": "TEXT"
          },
          {
            "fieldPath": "status",
            "columnName": "status",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "hideOnlineStatus",
            "columnName": "hideOnlineStatus",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "hideLastSeen",
            "columnName": "hideLastSeen",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "isOnline",
            "columnName": "isOnline",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "lastSeenAtMs",
            "columnName": "lastSeenAtMs",
            "affinity": "INTEGER"
          },
          {
            "fieldPath": "isBlocked",
            "columnName": "isBlocked",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "updatedAtMs",
            "columnName": "updatedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid"
          ]
        }
      },
      {
        "tableName": "conversations",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`conversationId` TEXT NOT NULL, `peerUid` TEXT NOT NULL, `peerNameSnapshot` TEXT NOT NULL, `lastMessagePreview` TEXT NOT NULL, `lastMessageAtMs` INTEGER NOT NULL, `unreadCount` INTEGER NOT NULL, `peerIdentityChanged` INTEGER NOT NULL, `defaultExpiryMs` INTEGER NOT NULL, PRIMARY KEY(`conversationId`))",
        "fields": [
          {
            "fieldPath": "conversationId",
            "columnName": "conversationId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "peerUid",
            "columnName": "peerUid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "peerNameSnapshot",
            "columnName": "peerNameSnapshot",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "lastMessagePreview",
            "columnName": "lastMessagePreview",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "lastMessageAtMs",
            "columnName": "lastMessageAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "unreadCount",
            "columnName": "unreadCount",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "peerIdentityChanged",
            "columnName": "peerIdentityChanged",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "defaultExpiryMs",
            "columnName": "defaultExpiryMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "conversationId"
          ]
        }
      },
      {
        "tableName": "messages",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`messageId` TEXT NOT NULL, `conversationId` TEXT NOT NULL, `senderUid` TEXT NOT NULL, `recipientUid` TEXT NOT NULL, `bodyText` TEXT NOT NULL, `mediaType` TEXT, `localMediaPath` TEXT, `deliveryStatus` TEXT NOT NULL, `sentAtMs` INTEGER NOT NULL, `expiresAtMs` INTEGER NOT NULL, `isRead` INTEGER NOT NULL, `signalMsgType` INTEGER NOT NULL, PRIMARY KEY(`messageId`))",
        "fields": [
          {
            "fieldPath": "messageId",
            "columnName": "messageId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "conversationId",
            "columnName": "conversationId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "senderUid",
            "columnName": "senderUid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "recipientUid",
            "columnName": "recipientUid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "bodyText",
            "columnName": "bodyText",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "mediaType",
            "columnName": "mediaType",
            "affinity": "TEXT"
          },
          {
            "fieldPath": "localMediaPath",
            "columnName": "localMediaPath",
            "affinity": "TEXT"
          },
          {
            "fieldPath": "deliveryStatus",
            "columnName": "deliveryStatus",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "sentAtMs",
            "columnName": "sentAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "expiresAtMs",
            "columnName": "expiresAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "isRead",
            "columnName": "isRead",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "signalMsgType",
            "columnName": "signalMsgType",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "messageId"
          ]
        },
        "indices": [
          {
            "name": "index_messages_conversationId_sentAtMs",
            "unique": false,
            "columnNames": [
              "conversationId",
              "sentAtMs"
            ],
            "orders": [],
            "createSql": "CREATE INDEX IF NOT EXISTS `index_messages_conversationId_sentAtMs` ON `${TABLE_NAME}` (`conversationId`, `sentAtMs`)"
          },
          {
            "name": "index_messages_expiresAtMs",
            "unique": false,
            "columnNames": [
              "expiresAtMs"
            ],
            "orders": [],
            "createSql": "CREATE INDEX IF NOT EXISTS `index_messages_expiresAtMs` ON `${TABLE_NAME}` (`expiresAtMs`)"
          }
        ]
      },
      {
        "tableName": "signal_identities",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `deviceId` TEXT NOT NULL, `keyVersion` INTEGER NOT NULL, `registrationId` INTEGER NOT NULL, `identityKeyPairB64` TEXT NOT NULL, `identityKeyPubB64` TEXT NOT NULL, `signedPreKeyId` INTEGER NOT NULL, `signedPreKeyRecordB64` TEXT NOT NULL, `kyberPreKeyId` INTEGER NOT NULL, `kyberPreKeyRecordB64` TEXT NOT NULL, `createdAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "deviceId",
            "columnName": "deviceId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "keyVersion",
            "columnName": "keyVersion",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "registrationId",
            "columnName": "registrationId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "identityKeyPairB64",
            "columnName": "identityKeyPairB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "identityKeyPubB64",
            "columnName": "identityKeyPubB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "signedPreKeyId",
            "columnName": "signedPreKeyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "signedPreKeyRecordB64",
            "columnName": "signedPreKeyRecordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "kyberPreKeyId",
            "columnName": "kyberPreKeyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "kyberPreKeyRecordB64",
            "columnName": "kyberPreKeyRecordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "createdAtMs",
            "columnName": "createdAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid"
          ]
        }
      },
      {
        "tableName": "signal_prekeys",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `keyVersion` INTEGER NOT NULL, `keyId` INTEGER NOT NULL, `recordB64` TEXT NOT NULL, `isUploaded` INTEGER NOT NULL, PRIMARY KEY(`uid`, `keyVersion`, `keyId`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "keyVersion",
            "columnName": "keyVersion",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "keyId",
            "columnName": "keyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "recordB64",
            "columnName": "recordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "isUploaded",
            "columnName": "isUploaded",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "keyVersion",
            "keyId"
          ]
        }
      },
      {
        "tableName": "signal_kyber_used_base_keys",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `kyberPreKeyId` INTEGER NOT NULL, `signedPreKeyId` INTEGER NOT NULL, `baseKeyB64` TEXT NOT NULL, `usedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`, `kyberPreKeyId`, `baseKeyB64`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "kyberPreKeyId",
            "columnName": "kyberPreKeyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "signedPreKeyId",
            "columnName": "signedPreKeyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "baseKeyB64",
            "columnName": "baseKeyB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "usedAtMs",
            "columnName": "usedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "kyberPreKeyId",
            "baseKeyB64"
          ]
        }
      },
      {
        "tableName": "signal_sessions",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `remoteName` TEXT NOT NULL, `deviceId` INTEGER NOT NULL, `recordB64` TEXT NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`, `remoteName`, `deviceId`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "remoteName",
            "columnName": "remoteName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "deviceId",
            "columnName": "deviceId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "recordB64",
            "columnName": "recordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "updatedAtMs",
            "columnName": "updatedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "remoteName",
            "deviceId"
          ]
        }
      },
      {
        "tableName": "signal_peer_identities",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `remoteName` TEXT NOT NULL, `deviceId` INTEGER NOT NULL, `identityKeyB64` TEXT NOT NULL, `identityChanged` INTEGER NOT NULL, `verified` INTEGER NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`, `remoteName`, `deviceId`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "remoteName",
            "columnName": "remoteName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "deviceId",
            "columnName": "deviceId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "identityKeyB64",
            "columnName": "identityKeyB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "identityChanged",
            "columnName": "identityChanged",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "verified",
            "columnName": "verified",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "updatedAtMs",
            "columnName": "updatedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "remoteName",
            "deviceId"
          ]
        }
      },
      {
        "tableName": "signal_sender_keys",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `remoteName` TEXT NOT NULL, `deviceId` INTEGER NOT NULL, `distributionId` TEXT NOT NULL, `recordB64` TEXT NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`, `remoteName`, `deviceId`, `distributionId`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "remoteName",
            "columnName": "remoteName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "deviceId",
            "columnName": "deviceId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "distributionId",
            "columnName": "distributionId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "recordB64",
            "columnName": "recordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "updatedAtMs",
            "columnName": "updatedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "remoteName",
            "deviceId",
            "distributionId"
          ]
        }
      },
      {
        "tableName": "security_events",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`alertId` TEXT NOT NULL, `type` TEXT NOT NULL, `bindingSeq` INTEGER NOT NULL, `newDeviceId` TEXT NOT NULL, `newDeviceLabel` TEXT NOT NULL, `acknowledged` INTEGER NOT NULL, `createdAtMs` INTEGER NOT NULL, PRIMARY KEY(`alertId`))",
        "fields": [
          {
            "fieldPath": "alertId",
            "columnName": "alertId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "type",
            "columnName": "type",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "bindingSeq",
            "columnName": "bindingSeq",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "newDeviceId",
            "columnName": "newDeviceId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "newDeviceLabel",
            "columnName": "newDeviceLabel",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "acknowledged",
            "columnName": "acknowledged",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "createdAtMs",
            "columnName": "createdAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "alertId"
          ]
        }
      },
      {
        "tableName": "pending_deletions",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `phase` TEXT NOT NULL, `knownPeerUidsCsv` TEXT NOT NULL, `startedAtMs` INTEGER NOT NULL, `lastError` TEXT, PRIMARY KEY(`uid`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "phase",
            "columnName": "phase",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "knownPeerUidsCsv",
            "columnName": "knownPeerUidsCsv",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "startedAtMs",
            "columnName": "startedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "lastError",
            "columnName": "lastError",
            "affinity": "TEXT"
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid"
          ]
        }
      }
    ],
    "setupQueries": [
      "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
      "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'c253525b8b89edf9487ed10fcaaa1ffd')"
    ]
  }
}
```

## app/schemas/com.amka.ubayusuf.data.local.AmKaDatabase/5.json
```json
{
  "formatVersion": 1,
  "database": {
    "version": 5,
    "identityHash": "4558946eeadd918bc40ed18f59017893",
    "entities": [
      {
        "tableName": "members",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `firstName` TEXT NOT NULL, `lastName` TEXT NOT NULL, `photoUrl` TEXT, `status` TEXT NOT NULL, `hideOnlineStatus` INTEGER NOT NULL, `hideLastSeen` INTEGER NOT NULL, `isOnline` INTEGER NOT NULL, `lastSeenAtMs` INTEGER, `isBlocked` INTEGER NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "firstName",
            "columnName": "firstName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "lastName",
            "columnName": "lastName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "photoUrl",
            "columnName": "photoUrl",
            "affinity": "TEXT"
          },
          {
            "fieldPath": "status",
            "columnName": "status",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "hideOnlineStatus",
            "columnName": "hideOnlineStatus",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "hideLastSeen",
            "columnName": "hideLastSeen",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "isOnline",
            "columnName": "isOnline",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "lastSeenAtMs",
            "columnName": "lastSeenAtMs",
            "affinity": "INTEGER"
          },
          {
            "fieldPath": "isBlocked",
            "columnName": "isBlocked",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "updatedAtMs",
            "columnName": "updatedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid"
          ]
        }
      },
      {
        "tableName": "conversations",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`conversationId` TEXT NOT NULL, `peerUid` TEXT NOT NULL, `peerNameSnapshot` TEXT NOT NULL, `lastMessagePreview` TEXT NOT NULL, `lastMessageAtMs` INTEGER NOT NULL, `unreadCount` INTEGER NOT NULL, `peerIdentityChanged` INTEGER NOT NULL, `defaultExpiryMs` INTEGER NOT NULL, PRIMARY KEY(`conversationId`))",
        "fields": [
          {
            "fieldPath": "conversationId",
            "columnName": "conversationId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "peerUid",
            "columnName": "peerUid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "peerNameSnapshot",
            "columnName": "peerNameSnapshot",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "lastMessagePreview",
            "columnName": "lastMessagePreview",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "lastMessageAtMs",
            "columnName": "lastMessageAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "unreadCount",
            "columnName": "unreadCount",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "peerIdentityChanged",
            "columnName": "peerIdentityChanged",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "defaultExpiryMs",
            "columnName": "defaultExpiryMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "conversationId"
          ]
        }
      },
      {
        "tableName": "messages",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`messageId` TEXT NOT NULL, `conversationId` TEXT NOT NULL, `senderUid` TEXT NOT NULL, `recipientUid` TEXT NOT NULL, `bodyText` TEXT NOT NULL, `mediaType` TEXT, `localMediaPath` TEXT, `deliveryStatus` TEXT NOT NULL, `sentAtMs` INTEGER NOT NULL, `expiresAtMs` INTEGER NOT NULL, `isRead` INTEGER NOT NULL, `signalMsgType` INTEGER NOT NULL, PRIMARY KEY(`messageId`))",
        "fields": [
          {
            "fieldPath": "messageId",
            "columnName": "messageId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "conversationId",
            "columnName": "conversationId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "senderUid",
            "columnName": "senderUid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "recipientUid",
            "columnName": "recipientUid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "bodyText",
            "columnName": "bodyText",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "mediaType",
            "columnName": "mediaType",
            "affinity": "TEXT"
          },
          {
            "fieldPath": "localMediaPath",
            "columnName": "localMediaPath",
            "affinity": "TEXT"
          },
          {
            "fieldPath": "deliveryStatus",
            "columnName": "deliveryStatus",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "sentAtMs",
            "columnName": "sentAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "expiresAtMs",
            "columnName": "expiresAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "isRead",
            "columnName": "isRead",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "signalMsgType",
            "columnName": "signalMsgType",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "messageId"
          ]
        },
        "indices": [
          {
            "name": "index_messages_conversationId_sentAtMs",
            "unique": false,
            "columnNames": [
              "conversationId",
              "sentAtMs"
            ],
            "orders": [],
            "createSql": "CREATE INDEX IF NOT EXISTS `index_messages_conversationId_sentAtMs` ON `${TABLE_NAME}` (`conversationId`, `sentAtMs`)"
          },
          {
            "name": "index_messages_expiresAtMs",
            "unique": false,
            "columnNames": [
              "expiresAtMs"
            ],
            "orders": [],
            "createSql": "CREATE INDEX IF NOT EXISTS `index_messages_expiresAtMs` ON `${TABLE_NAME}` (`expiresAtMs`)"
          }
        ]
      },
      {
        "tableName": "signal_identities",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `deviceId` TEXT NOT NULL, `keyVersion` INTEGER NOT NULL, `registrationId` INTEGER NOT NULL, `identityKeyPairB64` TEXT NOT NULL, `identityKeyPubB64` TEXT NOT NULL, `signedPreKeyId` INTEGER NOT NULL, `signedPreKeyRecordB64` TEXT NOT NULL, `kyberPreKeyId` INTEGER NOT NULL, `kyberPreKeyRecordB64` TEXT NOT NULL, `createdAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "deviceId",
            "columnName": "deviceId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "keyVersion",
            "columnName": "keyVersion",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "registrationId",
            "columnName": "registrationId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "identityKeyPairB64",
            "columnName": "identityKeyPairB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "identityKeyPubB64",
            "columnName": "identityKeyPubB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "signedPreKeyId",
            "columnName": "signedPreKeyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "signedPreKeyRecordB64",
            "columnName": "signedPreKeyRecordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "kyberPreKeyId",
            "columnName": "kyberPreKeyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "kyberPreKeyRecordB64",
            "columnName": "kyberPreKeyRecordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "createdAtMs",
            "columnName": "createdAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid"
          ]
        }
      },
      {
        "tableName": "signal_prekeys",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `keyVersion` INTEGER NOT NULL, `keyId` INTEGER NOT NULL, `recordB64` TEXT NOT NULL, `isUploaded` INTEGER NOT NULL, PRIMARY KEY(`uid`, `keyVersion`, `keyId`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "keyVersion",
            "columnName": "keyVersion",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "keyId",
            "columnName": "keyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "recordB64",
            "columnName": "recordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "isUploaded",
            "columnName": "isUploaded",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "keyVersion",
            "keyId"
          ]
        }
      },
      {
        "tableName": "signal_kyber_used_base_keys",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `kyberPreKeyId` INTEGER NOT NULL, `signedPreKeyId` INTEGER NOT NULL, `baseKeyB64` TEXT NOT NULL, `usedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`, `kyberPreKeyId`, `baseKeyB64`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "kyberPreKeyId",
            "columnName": "kyberPreKeyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "signedPreKeyId",
            "columnName": "signedPreKeyId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "baseKeyB64",
            "columnName": "baseKeyB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "usedAtMs",
            "columnName": "usedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "kyberPreKeyId",
            "baseKeyB64"
          ]
        }
      },
      {
        "tableName": "signal_sessions",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `remoteName` TEXT NOT NULL, `deviceId` INTEGER NOT NULL, `recordB64` TEXT NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`, `remoteName`, `deviceId`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "remoteName",
            "columnName": "remoteName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "deviceId",
            "columnName": "deviceId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "recordB64",
            "columnName": "recordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "updatedAtMs",
            "columnName": "updatedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "remoteName",
            "deviceId"
          ]
        }
      },
      {
        "tableName": "signal_peer_identities",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `remoteName` TEXT NOT NULL, `deviceId` INTEGER NOT NULL, `identityKeyB64` TEXT NOT NULL, `identityChanged` INTEGER NOT NULL, `verified` INTEGER NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`, `remoteName`, `deviceId`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "remoteName",
            "columnName": "remoteName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "deviceId",
            "columnName": "deviceId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "identityKeyB64",
            "columnName": "identityKeyB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "identityChanged",
            "columnName": "identityChanged",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "verified",
            "columnName": "verified",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "updatedAtMs",
            "columnName": "updatedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "remoteName",
            "deviceId"
          ]
        }
      },
      {
        "tableName": "signal_sender_keys",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `remoteName` TEXT NOT NULL, `deviceId` INTEGER NOT NULL, `distributionId` TEXT NOT NULL, `recordB64` TEXT NOT NULL, `updatedAtMs` INTEGER NOT NULL, PRIMARY KEY(`uid`, `remoteName`, `deviceId`, `distributionId`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "remoteName",
            "columnName": "remoteName",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "deviceId",
            "columnName": "deviceId",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "distributionId",
            "columnName": "distributionId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "recordB64",
            "columnName": "recordB64",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "updatedAtMs",
            "columnName": "updatedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid",
            "remoteName",
            "deviceId",
            "distributionId"
          ]
        }
      },
      {
        "tableName": "security_events",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`alertId` TEXT NOT NULL, `type` TEXT NOT NULL, `bindingSeq` INTEGER NOT NULL, `newDeviceId` TEXT NOT NULL, `newDeviceLabel` TEXT NOT NULL, `acknowledged` INTEGER NOT NULL, `createdAtMs` INTEGER NOT NULL, PRIMARY KEY(`alertId`))",
        "fields": [
          {
            "fieldPath": "alertId",
            "columnName": "alertId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "type",
            "columnName": "type",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "bindingSeq",
            "columnName": "bindingSeq",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "newDeviceId",
            "columnName": "newDeviceId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "newDeviceLabel",
            "columnName": "newDeviceLabel",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "acknowledged",
            "columnName": "acknowledged",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "createdAtMs",
            "columnName": "createdAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "alertId"
          ]
        }
      },
      {
        "tableName": "pending_deletions",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`uid` TEXT NOT NULL, `phase` TEXT NOT NULL, `knownPeerUidsCsv` TEXT NOT NULL, `startedAtMs` INTEGER NOT NULL, `lastError` TEXT, PRIMARY KEY(`uid`))",
        "fields": [
          {
            "fieldPath": "uid",
            "columnName": "uid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "phase",
            "columnName": "phase",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "knownPeerUidsCsv",
            "columnName": "knownPeerUidsCsv",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "startedAtMs",
            "columnName": "startedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "lastError",
            "columnName": "lastError",
            "affinity": "TEXT"
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "uid"
          ]
        }
      },
      {
        "tableName": "pending_inbound",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`messageId` TEXT NOT NULL, `relayDocId` TEXT NOT NULL, `senderUid` TEXT NOT NULL, `recipientUid` TEXT NOT NULL, `conversationId` TEXT NOT NULL, `signalMsgType` INTEGER NOT NULL, `bodyText` TEXT NOT NULL, `sentAtMs` INTEGER NOT NULL, `expiresAtEpochMs` INTEGER NOT NULL, `expiresInMs` INTEGER NOT NULL, `identityChanged` INTEGER NOT NULL, `keyVersion` INTEGER NOT NULL, `hasAttachment` INTEGER NOT NULL, `attachmentFileName` TEXT, `attachmentMimeType` TEXT, `attachmentSizeBytes` INTEGER NOT NULL, `attachmentAesKeyB64` TEXT, `attachmentChunkCount` INTEGER NOT NULL, `receivedAtMs` INTEGER NOT NULL, `attemptCount` INTEGER NOT NULL, `lastAttemptAtMs` INTEGER NOT NULL, PRIMARY KEY(`messageId`))",
        "fields": [
          {
            "fieldPath": "messageId",
            "columnName": "messageId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "relayDocId",
            "columnName": "relayDocId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "senderUid",
            "columnName": "senderUid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "recipientUid",
            "columnName": "recipientUid",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "conversationId",
            "columnName": "conversationId",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "signalMsgType",
            "columnName": "signalMsgType",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "bodyText",
            "columnName": "bodyText",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "sentAtMs",
            "columnName": "sentAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "expiresAtEpochMs",
            "columnName": "expiresAtEpochMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "expiresInMs",
            "columnName": "expiresInMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "identityChanged",
            "columnName": "identityChanged",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "keyVersion",
            "columnName": "keyVersion",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "hasAttachment",
            "columnName": "hasAttachment",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "attachmentFileName",
            "columnName": "attachmentFileName",
            "affinity": "TEXT"
          },
          {
            "fieldPath": "attachmentMimeType",
            "columnName": "attachmentMimeType",
            "affinity": "TEXT"
          },
          {
            "fieldPath": "attachmentSizeBytes",
            "columnName": "attachmentSizeBytes",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "attachmentAesKeyB64",
            "columnName": "attachmentAesKeyB64",
            "affinity": "TEXT"
          },
          {
            "fieldPath": "attachmentChunkCount",
            "columnName": "attachmentChunkCount",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "receivedAtMs",
            "columnName": "receivedAtMs",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "attemptCount",
            "columnName": "attemptCount",
            "affinity": "INTEGER",
            "notNull": true
          },
          {
            "fieldPath": "lastAttemptAtMs",
            "columnName": "lastAttemptAtMs",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "messageId"
          ]
        },
        "indices": [
          {
            "name": "index_pending_inbound_recipientUid_receivedAtMs",
            "unique": false,
            "columnNames": [
              "recipientUid",
              "receivedAtMs"
            ],
            "orders": [],
            "createSql": "CREATE INDEX IF NOT EXISTS `index_pending_inbound_recipientUid_receivedAtMs` ON `${TABLE_NAME}` (`recipientUid`, `receivedAtMs`)"
          }
        ]
      }
    ],
    "setupQueries": [
      "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
      "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '4558946eeadd918bc40ed18f59017893')"
    ]
  }
}
```

## app/src/androidTest/java/com/amka/ubayusuf/ExampleInstrumentedTest.kt
```kotlin
package com.amka.ubayusuf

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
  @Test
  fun useAppContext() {
    // Context of the app under test.
    val appContext = InstrumentationRegistry.getInstrumentation().targetContext
    assertEquals(BuildConfig.APPLICATION_ID, appContext.packageName)
  }
}
```

## app/src/main/AndroidManifest.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />

    <application
        android:name=".AmKaApplication"
        android:allowBackup="false"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.AmKa">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize"
            android:theme="@style/Theme.AmKa">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <provider
            android:name="androidx.core.content.FileProvider"
            android:authorities="${applicationId}.fileprovider"
            android:exported="false"
            android:grantUriPermissions="true">
            <meta-data
                android:name="android.support.FILE_PROVIDER_PATHS"
                android:resource="@xml/file_paths" />
        </provider>
    </application>

</manifest>
```

## app/src/main/java/com/amka/ubayusuf/AmKaApplication.kt
```kotlin
package com.amka.ubayusuf

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.firebase.CredentialAuthHelper
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.data.auth.AccountDeletionCoordinator
import com.amka.ubayusuf.data.auth.AuthAndAccountRepository
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
  private val _isAppForeground = MutableStateFlow(false)
  val isAppForeground: StateFlow<Boolean> = _isAppForeground.asStateFlow()

  internal fun setAppForeground(isForeground: Boolean) {
    _isAppForeground.value = isForeground
  }

  val preferencesRepository = UserPreferencesRepository(application)
  val vaultKeyManager = KeystoreVaultKeyManager(preferencesRepository)
  val databaseProvider = AmKaDatabaseProvider(application, vaultKeyManager)
  val signalIdentityManager = SignalIdentityManager()
  val firebaseSparkProvider = FirebaseSparkProvider(application)
  val credentialAuthHelper = CredentialAuthHelper(firebaseSparkProvider)
  val deletionCoordinator =
    AccountDeletionCoordinator(
      appContext = application,
      sparkProvider = firebaseSparkProvider,
      prefsRepo = preferencesRepository,
      databaseProvider = databaseProvider,
      credentialAuthHelper = credentialAuthHelper,
    )
  val authAndAccountRepository =
    AuthAndAccountRepository(
      appContext = application,
      sparkProvider = firebaseSparkProvider,
      prefsRepo = preferencesRepository,
      databaseProvider = databaseProvider,
      signalIdentityManager = signalIdentityManager,
      credentialAuthHelper = credentialAuthHelper,
      deletionCoordinator = deletionCoordinator,
    )
  val localAttachmentStorage =
    com.amka.ubayusuf.data.messaging.LocalAttachmentStorage(application)
  val chatRelayRepository =
    com.amka.ubayusuf.data.messaging.ChatRelayRepository(
      sparkProvider = firebaseSparkProvider,
      databaseProvider = databaseProvider,
      signalIdentityManager = signalIdentityManager,
      attachmentStorage = localAttachmentStorage,
    )
  val appUpdateRepository =
    com.amka.ubayusuf.data.update.AppUpdateRepository(
      appContext = application,
      sparkProvider = firebaseSparkProvider,
      prefsRepo = preferencesRepository,
    )
}

class AmKaApplication : Application() {
  lateinit var container: AppContainer
    private set

  private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
    container.firebaseSparkProvider.initializeDefaultInstances()
    registerActivityLifecycleCallbacks(
      object : ActivityLifecycleCallbacks {
        private var startedActivities = 0
        private var isChangingConfigurations = false

        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

        override fun onActivityStarted(activity: Activity) {
          val wasChanging = isChangingConfigurations
          isChangingConfigurations = false
          if (++startedActivities == 1 && !wasChanging) {
            container.setAppForeground(true)
            applicationScope.launch {
              container.appUpdateRepository.cleanupLaunchedApkIfReturned()
            }
          }
        }

        override fun onActivityResumed(activity: Activity) = Unit

        override fun onActivityPaused(activity: Activity) = Unit

        override fun onActivityStopped(activity: Activity) {
          isChangingConfigurations = activity.isChangingConfigurations
          if (--startedActivities <= 0) {
            startedActivities = 0
            if (!isChangingConfigurations) {
              container.setAppForeground(false)
            }
          }
        }

        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

        override fun onActivityDestroyed(activity: Activity) = Unit
      }
    )
    applicationScope.launch {
      container.authAndAccountRepository.resumePendingDeletionIfNeeded()
      container.appUpdateRepository.cleanupStaleUpdates()
    }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/MainActivity.kt
```kotlin
package com.amka.ubayusuf

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.data.auth.AccountGateState
import com.amka.ubayusuf.ui.AppUiState
import com.amka.ubayusuf.ui.AppViewModel
import com.amka.ubayusuf.ui.auth.AuthScreen
import com.amka.ubayusuf.ui.auth.ProfileCompletionCard
import com.amka.ubayusuf.ui.chat.ConversationScreen
import com.amka.ubayusuf.ui.gate.GateScreenKind
import com.amka.ubayusuf.ui.gate.GateStatusScreen
import com.amka.ubayusuf.ui.shell.MainShellScreen
import com.amka.ubayusuf.ui.theme.AmKaTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val container = (application as AmKaApplication).container
    setContent {
      val appViewModel: AppViewModel =
        viewModel(
          factory =
            AppViewModel.factory(
              prefsRepo = container.preferencesRepository,
              authRepo = container.authAndAccountRepository,
              chatRepo = container.chatRelayRepository,
              isAppForegroundFlow = container.isAppForeground,
              attachmentStorage = container.localAttachmentStorage,
              updateRepo = container.appUpdateRepository,
            )
        )
      val uiState by appViewModel.uiState.collectAsStateWithLifecycle()

      LocalizedLayoutProvider(appLanguage = uiState.preferences.language) { localeState ->
        AmKaTheme(
          themeMode = uiState.preferences.themeMode,
          isArabic = localeState.isArabic,
        ) {
          CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.bodyLarge) {
            AmKaRootContent(
              uiState = uiState,
              onSelectTheme = appViewModel::setThemeMode,
              onSelectLanguage = appViewModel::setLanguage,
              onSignInEmail = appViewModel::signInWithEmail,
              onRegisterEmail = appViewModel::registerWithEmail,
              onSignInGoogle = { appViewModel.signInWithGoogle(this@MainActivity) },
              onCompleteProfile = appViewModel::completePendingProfile,
              onReclaimDevice = appViewModel::reclaimDevice,
              onReinitializeEncryptionKeys = appViewModel::reinitializeEncryptionKeys,
              onForgotPassword = { email ->
                appViewModel.sendPasswordReset(
                  email = email,
                  successMsg = getString(R.string.auth_reset_sent),
                )
              },
              onSignOut = appViewModel::signOut,
              onAcknowledgeAlert = appViewModel::acknowledgeSecurityAlert,
              onUpdatePrivacy = appViewModel::updatePrivacy,
              onUpdateUsername = appViewModel::updateUsername,
              onLookupContactByUsername = appViewModel::lookupContactByUsername,
              onConfirmAddContact = appViewModel::confirmAddContact,
              onClearContactLookup = appViewModel::clearContactLookup,
              onAdminUpdateStatus = appViewModel::adminUpdateStatus,
              onDeleteAccount = appViewModel::deleteMyAccount,
              onOpenConversation = appViewModel::openConversation,
              onCloseConversation = appViewModel::closeConversation,
              onSendMessage = appViewModel::sendEncryptedMessage,
              onDraftChanged = appViewModel::onComposerDraftChanged,
              onPickAttachmentUri = { uri, isImage ->
                appViewModel.selectAttachmentFromUri(this@MainActivity, uri, isImage)
              },
              onClearPendingAttachment = appViewModel::clearPendingAttachment,
              onOpenDocument = { path, mime ->
                appViewModel.openDocumentAttachment(this@MainActivity, path, mime)
              },
              onSelectExpiryMs = appViewModel::selectConversationExpiry,
              onRefreshSafetyNumber = appViewModel::refreshSafetyNumber,
              onVerifyOrAcceptIdentity = appViewModel::verifyOrAcceptPeerIdentity,
              onClearFeedback = appViewModel::clearFeedback,
              onCheckForUpdates = { appViewModel.checkForUpdates(manual = true) },
              onStartAppUpdate = { appViewModel.startAppUpdate(this@MainActivity) },
              onSnoozeUpdate = appViewModel::snoozeCurrentUpdate,
              onCancelUpdateDownload = appViewModel::cancelAppUpdateDownload,
              onOpenUnknownSourcesSettings = {
                appViewModel.openUnknownSourcesSettings(this@MainActivity)
              },
              onRetryInstallAfterPermission = {
                appViewModel.retryInstallAfterPermission(this@MainActivity)
              },
            )
          }
        }
      }
    }
  }
}

@Composable
fun AmKaRootContent(
  uiState: AppUiState,
  onSelectTheme: (com.amka.ubayusuf.core.preferences.ThemeMode) -> Unit,
  onSelectLanguage: (com.amka.ubayusuf.core.preferences.AppLanguage) -> Unit,
  onSignInEmail: (String, String) -> Unit,
  onRegisterEmail: (String, String, String, String, String, String) -> Unit,
  onSignInGoogle: () -> Unit,
  onCompleteProfile: (String, String, String, String) -> Unit,
  onReclaimDevice: () -> Unit,
  onReinitializeEncryptionKeys: () -> Unit = {},
  onForgotPassword: (String) -> Unit,
  onSignOut: () -> Unit,
  onAcknowledgeAlert: (String) -> Unit,
  onUpdatePrivacy: (Boolean, Boolean) -> Unit,
  onAdminUpdateStatus: (String, String) -> Unit,
  onDeleteAccount: () -> Unit,
  onUpdateUsername: (String, String) -> Unit = { _, _ -> },
  onLookupContactByUsername: (String) -> Unit = {},
  onConfirmAddContact: (com.amka.ubayusuf.data.remote.UserProfileDoc) -> Unit = {},
  onClearContactLookup: () -> Unit = {},
  onOpenConversation: (String, String) -> Unit = { _, _ -> },
  onCloseConversation: () -> Unit = {},
  onSendMessage: (String) -> Unit = {},
  onDraftChanged: (String) -> Unit = {},
  onPickAttachmentUri: (Uri, Boolean) -> Unit = { _, _ -> },
  onClearPendingAttachment: () -> Unit = {},
  onOpenDocument: (String, String?) -> Unit = { _, _ -> },
  onSelectExpiryMs: (Long) -> Unit = {},
  onRefreshSafetyNumber: () -> Unit = {},
  onVerifyOrAcceptIdentity: () -> Unit = {},
  onClearFeedback: () -> Unit,
  onCheckForUpdates: () -> Unit = {},
  onStartAppUpdate: () -> Unit = {},
  onSnoozeUpdate: () -> Unit = {},
  onCancelUpdateDownload: () -> Unit = {},
  onOpenUnknownSourcesSettings: () -> Unit = {},
  onRetryInstallAfterPermission: () -> Unit = {},
) {
  val resolvedErrorMessage =
    uiState.errorMessageRes?.let { stringResource(it) } ?: uiState.errorMessage

  when (val gate = uiState.gateState) {
    is AccountGateState.Approved -> {
      key(gate.profile.uid) {
        val activeConv = uiState.activeConversation
        if (activeConv != null) {
          val peerOverview =
            uiState.familyOverviews.firstOrNull { it.profile.uid == activeConv.peerUid }
          val peerProfile = peerOverview?.profile
          ConversationScreen(
            selfUid = gate.profile.uid,
            peerName = activeConv.peerName,
            conversation = activeConv.conversation,
            messages = activeConv.messages,
            safetyNumberInfo = activeConv.safetyNumberInfo,
            isBusy = uiState.isBusy,
            errorMessage = resolvedErrorMessage,
            onBack = onCloseConversation,
            onSendMessage = onSendMessage,
            onDraftChanged = onDraftChanged,
            pendingAttachment = uiState.pendingAttachment,
            onPickAttachmentUri = onPickAttachmentUri,
            onClearPendingAttachment = onClearPendingAttachment,
            onOpenDocument = onOpenDocument,
            onSelectExpiryMs = onSelectExpiryMs,
            onOpenSafetyDialog = onRefreshSafetyNumber,
            onAcceptOrVerifyIdentity = onVerifyOrAcceptIdentity,
            onClearFeedback = onClearFeedback,
            peerUid = activeConv.peerUid,
            peerFirstName = peerProfile?.firstName,
            peerPhotoUrl = peerProfile?.photoUrl,
            peerIsOnline = peerOverview?.isOnline == true && peerOverview.profile.hideOnlineStatus == false,
            peerLastSeenAtMs =
              if (peerOverview?.profile?.hideLastSeen == false) peerOverview.lastSeenAtMs else null,
            isPeerTyping = activeConv.isPeerTyping,
          )
        } else {
          MainShellScreen(
            profile = gate.profile,
            isAdmin = gate.isAdmin,
            activeDeviceId = gate.activeDeviceId,
            keyVersion = gate.securityState?.keyVersion ?: 1L,
            unackedAlerts = gate.unackedAlerts,
            isLocalVaultReady = uiState.isLocalVaultReady,
            familyOverviews = uiState.familyOverviews,
            adminDirectory = uiState.adminDirectory,
            themeMode = uiState.preferences.themeMode,
            language = uiState.preferences.language,
            isBusy = uiState.isBusy,
            errorMessage = resolvedErrorMessage,
            statusMessage = uiState.statusMessage,
            onAcknowledgeAlert = onAcknowledgeAlert,
            onSelectTheme = onSelectTheme,
            onSelectLanguage = onSelectLanguage,
            onUpdatePrivacy = onUpdatePrivacy,
            onAdminUpdateStatus = onAdminUpdateStatus,
            onSignOut = onSignOut,
            onDeleteAccount = onDeleteAccount,
            onClearFeedback = onClearFeedback,
            conversations = uiState.conversations,
            localContacts = uiState.localContacts,
            contactLookupState = uiState.contactLookupState,
            onLookupContactByUsername = onLookupContactByUsername,
            onConfirmAddContact = onConfirmAddContact,
            onClearContactLookup = onClearContactLookup,
            onUpdateUsername = onUpdateUsername,
            onOpenConversation = onOpenConversation,
            updateInstallState = uiState.updateInstallState,
            showUpdateDialog = uiState.showUpdateDialog,
            onCheckForUpdates = onCheckForUpdates,
            onStartAppUpdate = onStartAppUpdate,
            onSnoozeUpdate = onSnoozeUpdate,
            onCancelUpdateDownload = onCancelUpdateDownload,
            onOpenUnknownSourcesSettings = onOpenUnknownSourcesSettings,
            onRetryInstallAfterPermission = onRetryInstallAfterPermission,
          )
        }
      }
    }

    else -> {
      Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          when (gate) {
            AccountGateState.Loading -> {
              Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
              }
            }

            AccountGateState.Unauthenticated -> {
              AuthScreen(
                isFirebaseConfigured = uiState.isFirebaseConfigured,
                isBusy = uiState.isBusy,
                errorMessage = resolvedErrorMessage,
                statusMessage = uiState.statusMessage,
                currentTheme = uiState.preferences.themeMode,
                currentLanguage = uiState.preferences.language,
                onSelectTheme = onSelectTheme,
                onSelectLanguage = onSelectLanguage,
                onSignInEmail = onSignInEmail,
                onRegisterEmail = onRegisterEmail,
                onSignInGoogle = onSignInGoogle,
                onForgotPassword = onForgotPassword,
                onClearFeedback = onClearFeedback,
              )
            }

            is AccountGateState.NeedsProfileCompletion -> {
              ProfileCompletionCard(
                suggestedFirstName = gate.suggestedFirstName,
                suggestedLastName = gate.suggestedLastName,
                email = gate.email,
                isBusy = uiState.isBusy,
                errorMessage = resolvedErrorMessage,
                onSubmit = onCompleteProfile,
                onSignOut = onSignOut,
              )
            }

            is AccountGateState.DeviceSuperseded -> {
              GateStatusScreen(
                kind = GateScreenKind.SUPERSEDED,
                memberName = gate.profile.fullName,
                bindingSeq = gate.bindingSeq,
                onPrimaryAction = onReclaimDevice,
                errorMessage = resolvedErrorMessage,
                isBusy = uiState.isBusy,
                onSignOut = onSignOut,
                uid = gate.profile.uid,
                firstName = gate.profile.firstName,
                photoUrl = gate.profile.photoUrl,
              )
            }

            is AccountGateState.NeedsLocalIdentityRecovery -> {
              GateStatusScreen(
                kind = GateScreenKind.LOCAL_IDENTITY_RECOVERY,
                memberName = gate.profile.fullName,
                unackedAlerts = gate.unackedAlerts,
                onAcknowledgeAlert = onAcknowledgeAlert,
                onPrimaryAction = onReinitializeEncryptionKeys,
                errorMessage = resolvedErrorMessage,
                isBusy = uiState.isBusy,
                onSignOut = onSignOut,
                uid = gate.profile.uid,
                firstName = gate.profile.firstName,
                photoUrl = gate.profile.photoUrl,
              )
            }

            is AccountGateState.PendingApproval -> {
              GateStatusScreen(
                kind = GateScreenKind.PENDING,
                memberName = gate.profile.fullName,
                unackedAlerts = gate.unackedAlerts,
                onAcknowledgeAlert = onAcknowledgeAlert,
                onSignOut = onSignOut,
                uid = gate.profile.uid,
                firstName = gate.profile.firstName,
                photoUrl = gate.profile.photoUrl,
              )
            }

            is AccountGateState.Rejected -> {
              GateStatusScreen(
                kind = GateScreenKind.REJECTED,
                memberName = gate.profile.fullName,
                onSignOut = onSignOut,
                uid = gate.profile.uid,
                firstName = gate.profile.firstName,
                photoUrl = gate.profile.photoUrl,
              )
            }

            is AccountGateState.Suspended -> {
              GateStatusScreen(
                kind = GateScreenKind.SUSPENDED,
                memberName = gate.profile.fullName,
                onSignOut = onSignOut,
                uid = gate.profile.uid,
                firstName = gate.profile.firstName,
                photoUrl = gate.profile.photoUrl,
              )
            }

            is AccountGateState.DeletedTombstoned -> {
              GateStatusScreen(
                kind = GateScreenKind.DELETED,
                memberName = null,
                onSignOut = onSignOut,
              )
            }

            is AccountGateState.Error -> {
              GateStatusScreen(
                kind = GateScreenKind.ERROR,
                memberName = null,
                errorMessage = gate.message,
                onSignOut = onSignOut,
              )
            }

            is AccountGateState.Approved -> Unit
          }
        }
      }
    }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/core/crypto/AttachmentCodec.kt
```kotlin
package com.amka.ubayusuf.core.crypto

import android.util.Base64
import java.io.ByteArrayOutputStream
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

data class ChunkedEncryptedAttachment(
  val aesKeyB64: String,
  val chunks: List<ByteArray>,
  val totalEncryptedBytes: Int,
)

/**
 * Symmetric AES-256-GCM encryption + deterministic chunking aligned strictly with
 * firestore.rules temporary relay limits:
 * - chunks subcollection indices: 0..23 (max 24 chunks)
 * - per-chunk `data` Blob max size: 600,000 bytes (using 550,000 bytes headroom)
 * - max plaintext file size: 12,000,000 bytes (~11.44 MiB / 12 MB), producing <= 12,000,028
 *   encrypted bytes (12-byte IV + plaintext + 16-byte GCM tag), fitting cleanly inside 22 chunks (<= 24).
 */
object AttachmentCodec {
  const val MAX_ATTACHMENT_BYTES: Long = 12_000_000L
  const val MAX_CHUNKS_PER_MESSAGE: Int = 24
  const val MAX_RULE_CHUNK_BYTES: Int = 600_000
  const val DEFAULT_CHUNK_SIZE_BYTES: Int = 550_000

  private const val TRANSFORMATION = "AES/GCM/NoPadding"
  private const val AES_KEY_BYTES = 32
  private const val GCM_IV_BYTES = 12
  private const val GCM_TAG_BITS = 128
  private const val GCM_TAG_BYTES = GCM_TAG_BITS / 8

  private val secureRandom = SecureRandom()

  fun encryptAndChunk(
    plaintextBytes: ByteArray,
    chunkSizeBytes: Int = DEFAULT_CHUNK_SIZE_BYTES,
  ): ChunkedEncryptedAttachment {
    require(plaintextBytes.isNotEmpty()) { "Attachment file cannot be empty." }
    require(plaintextBytes.size.toLong() <= MAX_ATTACHMENT_BYTES) {
      "Attachment exceeds the 12 MB encrypted relay limit."
    }

    val keyBytes = ByteArray(AES_KEY_BYTES).also { secureRandom.nextBytes(it) }
    val iv = ByteArray(GCM_IV_BYTES).also { secureRandom.nextBytes(it) }

    val cipher = Cipher.getInstance(TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
    val ciphertextWithTag = cipher.doFinal(plaintextBytes)

    val encryptedPayload = ByteArray(iv.size + ciphertextWithTag.size)
    System.arraycopy(iv, 0, encryptedPayload, 0, iv.size)
    System.arraycopy(ciphertextWithTag, 0, encryptedPayload, iv.size, ciphertextWithTag.size)

    val chunks = splitIntoChunks(encryptedPayload, chunkSizeBytes)
    val aesKeyB64 = Base64.encodeToString(keyBytes, Base64.NO_WRAP)
    keyBytes.fill(0)

    return ChunkedEncryptedAttachment(
      aesKeyB64 = aesKeyB64,
      chunks = chunks,
      totalEncryptedBytes = encryptedPayload.size,
    )
  }

  fun reassembleAndDecrypt(
    chunks: List<ByteArray>,
    aesKeyB64: String,
  ): ByteArray {
    val encryptedPayload = reassembleChunks(chunks)
    require(encryptedPayload.size >= GCM_IV_BYTES + GCM_TAG_BYTES) {
      "Encrypted attachment payload is truncated."
    }

    val keyBytes = Base64.decode(aesKeyB64, Base64.NO_WRAP)
    require(keyBytes.size == AES_KEY_BYTES) { "Invalid AES-256 attachment key length." }

    return try {
      val iv = encryptedPayload.copyOfRange(0, GCM_IV_BYTES)
      val cipherBytes = encryptedPayload.copyOfRange(GCM_IV_BYTES, encryptedPayload.size)
      val cipher = Cipher.getInstance(TRANSFORMATION)
      cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
      cipher.doFinal(cipherBytes)
    } finally {
      keyBytes.fill(0)
    }
  }

  fun splitIntoChunks(
    bytes: ByteArray,
    chunkSizeBytes: Int = DEFAULT_CHUNK_SIZE_BYTES,
  ): List<ByteArray> {
    require(bytes.isNotEmpty()) { "Cannot split an empty payload into chunks." }
    require(chunkSizeBytes in 1..MAX_RULE_CHUNK_BYTES) {
      "Chunk size must be between 1 and $MAX_RULE_CHUNK_BYTES bytes."
    }
    val expectedChunks = (bytes.size + chunkSizeBytes - 1) / chunkSizeBytes
    require(expectedChunks <= MAX_CHUNKS_PER_MESSAGE) {
      "Payload requires $expectedChunks chunks, exceeding the $MAX_CHUNKS_PER_MESSAGE-chunk relay limit."
    }

    val out = ArrayList<ByteArray>(expectedChunks)
    var offset = 0
    while (offset < bytes.size) {
      val end = minOf(offset + chunkSizeBytes, bytes.size)
      out.add(bytes.copyOfRange(offset, end))
      offset = end
    }
    return out
  }

  fun reassembleChunks(chunks: List<ByteArray>): ByteArray {
    require(chunks.isNotEmpty()) { "Attachment chunk list cannot be empty." }
    require(chunks.size <= MAX_CHUNKS_PER_MESSAGE) {
      "Chunk count ${chunks.size} exceeds max $MAX_CHUNKS_PER_MESSAGE."
    }
    val totalSize = chunks.sumOf { it.size }
    require(totalSize > 0) { "Reassembled attachment cannot be empty." }
    val stream = ByteArrayOutputStream(totalSize)
    for (chunk in chunks) {
      require(chunk.isNotEmpty()) { "Attachment chunk cannot be empty." }
      stream.write(chunk)
    }
    return stream.toByteArray()
  }
}
```

## app/src/main/java/com/amka/ubayusuf/core/crypto/SignalIdentityManager.kt
```kotlin
package com.amka.ubayusuf.core.crypto

import android.util.Base64
import java.security.SecureRandom
import org.signal.libsignal.protocol.IdentityKey
import org.signal.libsignal.protocol.IdentityKeyPair
import org.signal.libsignal.protocol.ecc.ECKeyPair
import org.signal.libsignal.protocol.fingerprint.NumericFingerprintGenerator
import org.signal.libsignal.protocol.kem.KEMKeyPair
import org.signal.libsignal.protocol.kem.KEMKeyType
import org.signal.libsignal.protocol.state.KyberPreKeyRecord
import org.signal.libsignal.protocol.state.PreKeyRecord
import org.signal.libsignal.protocol.state.SignedPreKeyRecord
import org.signal.libsignal.protocol.util.KeyHelper

data class GeneratedPreKey(
  val keyId: Int,
  val keyVersion: Int,
  val publicKeyB64: String,
  val serializedRecordB64: String,
)

data class GeneratedIdentityBundle(
  val registrationId: Int,
  val keyVersion: Int,
  val identityKeyPairB64: String,
  val identityKeyPubB64: String,
  val signedPreKeyId: Int,
  val signedPreKeyPubB64: String,
  val signedPreKeySigB64: String,
  val signedPreKeyRecordB64: String,
  val kyberPreKeyId: Int,
  val kyberPreKeyPubB64: String,
  val kyberPreKeySigB64: String,
  val kyberPreKeyRecordB64: String,
  val oneTimePreKeys: List<GeneratedPreKey>,
)

class SignalIdentityManager(
  private val secureRandom: SecureRandom = SecureRandom(),
) {

  fun generateIdentityAndPreKeys(
    keyVersion: Int,
    otkStartId: Int = keyVersion * 100_000 + 1,
    otkCount: Int = DEFAULT_OTK_BATCH_SIZE,
  ): GeneratedIdentityBundle {
    val identityKeyPair = IdentityKeyPair.generate()
    val registrationId = KeyHelper.generateRegistrationId(false)
    val nowMs = System.currentTimeMillis()

    val signedPreKeyId = keyVersion
    val spkPair = ECKeyPair.generate()
    val spkSig = identityKeyPair.privateKey.calculateSignature(spkPair.publicKey.serialize())
    val signedPreKeyRecord =
      SignedPreKeyRecord(
        signedPreKeyId,
        nowMs,
        spkPair,
        spkSig,
      )

    val kyberPreKeyId = keyVersion
    val kyberPair = KEMKeyPair.generate(KEMKeyType.KYBER_1024)
    val kyberSig = identityKeyPair.privateKey.calculateSignature(kyberPair.publicKey.serialize())
    val kyberPreKeyRecord =
      KyberPreKeyRecord(
        kyberPreKeyId,
        nowMs,
        kyberPair,
        kyberSig,
      )

    val preKeys =
      generatePreKeyBatch(
        keyVersion = keyVersion,
        startId = otkStartId,
        count = otkCount,
      )

    return GeneratedIdentityBundle(
      registrationId = registrationId,
      keyVersion = keyVersion,
      identityKeyPairB64 = encodeB64(identityKeyPair.serialize()),
      identityKeyPubB64 = encodeB64(identityKeyPair.publicKey.serialize()),
      signedPreKeyId = signedPreKeyId,
      signedPreKeyPubB64 = encodeB64(spkPair.publicKey.serialize()),
      signedPreKeySigB64 = encodeB64(spkSig),
      signedPreKeyRecordB64 = encodeB64(signedPreKeyRecord.serialize()),
      kyberPreKeyId = kyberPreKeyId,
      kyberPreKeyPubB64 = encodeB64(kyberPair.publicKey.serialize()),
      kyberPreKeySigB64 = encodeB64(kyberSig),
      kyberPreKeyRecordB64 = encodeB64(kyberPreKeyRecord.serialize()),
      oneTimePreKeys = preKeys,
    )
  }

  fun generatePreKeyBatch(
    keyVersion: Int,
    startId: Int,
    count: Int = DEFAULT_OTK_BATCH_SIZE,
  ): List<GeneratedPreKey> =
    (0 until count).map { offset ->
      val id = startId + offset
      val kp = ECKeyPair.generate()
      val record = PreKeyRecord(id, kp)
      GeneratedPreKey(
        keyId = id,
        keyVersion = keyVersion,
        publicKeyB64 = encodeB64(kp.publicKey.serialize()),
        serializedRecordB64 = encodeB64(record.serialize()),
      )
    }

  fun computeSafetyNumber(
    localUid: String,
    localIdentityKey: IdentityKey,
    remoteUid: String,
    remoteIdentityKey: IdentityKey,
  ): String {
    val generator = NumericFingerprintGenerator(FINGERPRINT_ITERATIONS)
    val fingerprint =
      generator.createFor(
        FINGERPRINT_VERSION,
        localUid.toByteArray(Charsets.UTF_8),
        localIdentityKey,
        remoteUid.toByteArray(Charsets.UTF_8),
        remoteIdentityKey,
      )
    return fingerprint.displayableFingerprint.displayText
  }

  fun generateDeviceId(): String {
    val bytes = ByteArray(16).also { secureRandom.nextBytes(it) }
    return "and_${bytes.joinToString("") { "%02x".format(it) }}"
  }

  private fun encodeB64(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)

  companion object {
    const val DEFAULT_OTK_BATCH_SIZE = 10
    private const val FINGERPRINT_VERSION = 2
    private const val FINGERPRINT_ITERATIONS = 5200
  }
}
```

## app/src/main/java/com/amka/ubayusuf/core/crypto/SignalMessagingEngine.kt
```kotlin
package com.amka.ubayusuf.core.crypto

import android.util.Base64
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.signal.libsignal.protocol.IdentityKey
import org.signal.libsignal.protocol.SessionBuilder
import org.signal.libsignal.protocol.SessionCipher
import org.signal.libsignal.protocol.SignalProtocolAddress
import org.signal.libsignal.protocol.ecc.ECPublicKey
import org.signal.libsignal.protocol.kem.KEMPublicKey
import org.signal.libsignal.protocol.message.CiphertextMessage
import org.signal.libsignal.protocol.message.PreKeySignalMessage
import org.signal.libsignal.protocol.message.SignalMessage
import org.signal.libsignal.protocol.state.PreKeyBundle

@Serializable
data class WireAttachmentMetadata(
  val fileName: String,
  val mimeType: String,
  val fileSizeBytes: Long,
  val aesKeyB64: String,
  val chunkCount: Int,
)

@Serializable
data class WireMessageEnvelope(
  val v: Int = 1,
  val msgId: String,
  val senderUid: String,
  val text: String,
  val sentAtMs: Long,
  val expiresInMs: Long,
  val keyVersion: Int = 1,
  val attachment: WireAttachmentMetadata? = null,
)

data class PeerPreKeyMaterial(
  val peerUid: String,
  val registrationId: Int,
  val deviceId: Int = SqlCipherSignalProtocolStore.DEFAULT_SIGNAL_DEVICE_ID,
  val identityKeyPubB64: String,
  val signedPreKeyId: Int,
  val signedPreKeyPubB64: String,
  val signedPreKeySigB64: String,
  val kyberPreKeyId: Int,
  val kyberPreKeyPubB64: String,
  val kyberPreKeySigB64: String,
  val oneTimePreKeyId: Int? = null,
  val oneTimePreKeyPubB64: String? = null,
)

data class EncryptedWirePayload(
  val signalMsgType: Int,
  val ciphertext: ByteArray,
) {
  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (other !is EncryptedWirePayload) return false
    return signalMsgType == other.signalMsgType && ciphertext.contentEquals(other.ciphertext)
  }

  override fun hashCode(): Int = 31 * signalMsgType + ciphertext.contentHashCode()
}

data class DecryptedWirePayload(
  val envelope: WireMessageEnvelope,
  val identityChanged: Boolean,
)

/**
 * Pure Signal Protocol (libsignal 0.86.5) PQXDH + Double Ratchet engine.
 * All cryptographic primitives, key agreement, ratchet progression, and replay detection
 * delegate strictly to official libsignal APIs.
 */
class SignalMessagingEngine(
  private val json: Json = Json { ignoreUnknownKeys = true },
) {

  fun buildPreKeyBundle(material: PeerPreKeyMaterial): PreKeyBundle {
    val identityKey = IdentityKey(decodeB64(material.identityKeyPubB64))
    val signedPreKey = ECPublicKey(decodeB64(material.signedPreKeyPubB64))
    val signedPreKeySig = decodeB64(material.signedPreKeySigB64)
    val kyberPreKey = KEMPublicKey(decodeB64(material.kyberPreKeyPubB64))
    val kyberPreKeySig = decodeB64(material.kyberPreKeySigB64)
    val otkId = material.oneTimePreKeyId ?: PreKeyBundle.NULL_PRE_KEY_ID
    val otkKey = material.oneTimePreKeyPubB64?.takeIf { it.isNotBlank() }?.let { ECPublicKey(decodeB64(it)) }

    return PreKeyBundle(
      material.registrationId,
      material.deviceId,
      otkId,
      otkKey,
      material.signedPreKeyId,
      signedPreKey,
      signedPreKeySig,
      identityKey,
      material.kyberPreKeyId,
      kyberPreKey,
      kyberPreKeySig,
    )
  }

  fun hasSession(
    store: SqlCipherSignalProtocolStore,
    peerUid: String,
    deviceId: Int = SqlCipherSignalProtocolStore.DEFAULT_SIGNAL_DEVICE_ID,
  ): Boolean =
    store.runExclusive { lockedStore ->
      lockedStore.containsSession(SignalProtocolAddress(peerUid, deviceId))
    }

  fun establishSession(
    store: SqlCipherSignalProtocolStore,
    material: PeerPreKeyMaterial,
  ) {
    val bundle = buildPreKeyBundle(material)
    val remoteAddr = SignalProtocolAddress(material.peerUid, material.deviceId)
    store.runExclusive { lockedStore ->
      SessionBuilder(lockedStore, remoteAddr).process(bundle)
    }
  }

  fun encryptEnvelope(
    store: SqlCipherSignalProtocolStore,
    recipientUid: String,
    envelope: WireMessageEnvelope,
    deviceId: Int = SqlCipherSignalProtocolStore.DEFAULT_SIGNAL_DEVICE_ID,
  ): EncryptedWirePayload {
    val remoteAddr = SignalProtocolAddress(recipientUid, deviceId)
    val plaintextBytes = json.encodeToString(envelope).toByteArray(Charsets.UTF_8)
    return store.runExclusive { lockedStore ->
      val cipher = SessionCipher(lockedStore, remoteAddr)
      val ciphertextMessage = cipher.encrypt(plaintextBytes)
      EncryptedWirePayload(
        signalMsgType = ciphertextMessage.type,
        ciphertext = ciphertextMessage.serialize(),
      )
    }
  }

  fun decryptEnvelope(
    store: SqlCipherSignalProtocolStore,
    senderUid: String,
    signalMsgType: Int,
    ciphertext: ByteArray,
    deviceId: Int = SqlCipherSignalProtocolStore.DEFAULT_SIGNAL_DEVICE_ID,
  ): DecryptedWirePayload {
    val remoteAddr = SignalProtocolAddress(senderUid, deviceId)
    return store.runExclusive { lockedStore ->
      lockedStore.clearReplacedPeerNotification()
      val cipher = SessionCipher(lockedStore, remoteAddr)
      val plaintext =
        when (signalMsgType) {
          CiphertextMessage.PREKEY_TYPE -> cipher.decrypt(PreKeySignalMessage(ciphertext))
          CiphertextMessage.WHISPER_TYPE -> cipher.decrypt(SignalMessage(ciphertext))
          else -> throw IllegalArgumentException("Unsupported Signal ciphertext type: $signalMsgType")
        }
      val identityChanged = lockedStore.lastReplacedPeerName == senderUid
      lockedStore.clearReplacedPeerNotification()
      val envelope = json.decodeFromString(WireMessageEnvelope.serializer(), plaintext.toString(Charsets.UTF_8))
      DecryptedWirePayload(envelope = envelope, identityChanged = identityChanged)
    }
  }

  private fun decodeB64(b64: String): ByteArray = Base64.decode(b64, Base64.NO_WRAP)
}
```

## app/src/main/java/com/amka/ubayusuf/core/crypto/SqlCipherSignalProtocolStore.kt
```kotlin
package com.amka.ubayusuf.core.crypto

import android.util.Base64
import com.amka.ubayusuf.data.local.AmKaDatabase
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.local.SignalKyberBaseKeyEntity
import com.amka.ubayusuf.data.local.SignalPeerIdentityEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import com.amka.ubayusuf.data.local.SignalSenderKeyEntity
import com.amka.ubayusuf.data.local.SignalSessionEntity
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.signal.libsignal.protocol.IdentityKey
import org.signal.libsignal.protocol.IdentityKeyPair
import org.signal.libsignal.protocol.InvalidKeyIdException
import org.signal.libsignal.protocol.NoSessionException
import org.signal.libsignal.protocol.ReusedBaseKeyException
import org.signal.libsignal.protocol.SignalProtocolAddress
import org.signal.libsignal.protocol.ecc.ECPublicKey
import org.signal.libsignal.protocol.groups.state.SenderKeyRecord
import org.signal.libsignal.protocol.state.IdentityKeyStore
import org.signal.libsignal.protocol.state.KyberPreKeyRecord
import org.signal.libsignal.protocol.state.PreKeyRecord
import org.signal.libsignal.protocol.state.SessionRecord
import org.signal.libsignal.protocol.state.SignalProtocolStore
import org.signal.libsignal.protocol.state.SignedPreKeyRecord

/**
 * Thread-safe [SignalProtocolStore] backed synchronously/durably by the user's isolated
 * SQLCipher-encrypted Room vault ([AmKaDatabase]).
 *
 * Hydrated from Room on open, every ratchet step, OTK consumption, PQ base-key usage, and peer
 * identity key record is flushed directly to SQLCipher inside [storeLock] so state survives app
 * restarts with zero custom cryptography.
 */
class SqlCipherSignalProtocolStore private constructor(
  val uid: String,
  private val db: AmKaDatabase,
  private val initialIdentity: SignalIdentityEntity,
  preKeys: List<SignalPreKeyEntity>,
  usedBaseKeys: List<SignalKyberBaseKeyEntity>,
  sessions: List<SignalSessionEntity>,
  peerIdentities: List<SignalPeerIdentityEntity>,
  senderKeys: List<SignalSenderKeyEntity>,
) : SignalProtocolStore {

  private data class AddrKey(val name: String, val deviceId: Int)
  private data class SenderKeyMapKey(val name: String, val deviceId: Int, val distId: String)

  private val storeLock = Any()

  private var identityEntity: SignalIdentityEntity = initialIdentity
  private val identityKeyPair: IdentityKeyPair =
    IdentityKeyPair(decodeB64(initialIdentity.identityKeyPairB64))
  private val localRegistrationId: Int = initialIdentity.registrationId

  private val preKeyMap = mutableMapOf<Int, ByteArray>()
  private val preKeyVersionMap = mutableMapOf<Int, Int>()
  private val signedPreKeyMap = mutableMapOf<Int, ByteArray>()
  private val kyberPreKeyMap = mutableMapOf<Int, ByteArray>()
  private val usedKyberBaseKeys = mutableMapOf<Int, MutableSet<String>>()
  private val sessionMap = mutableMapOf<AddrKey, ByteArray>()
  private val peerIdentityMap = mutableMapOf<AddrKey, SignalPeerIdentityEntity>()
  private val senderKeyMap = mutableMapOf<SenderKeyMapKey, ByteArray>()

  @Volatile
  var lastReplacedPeerName: String? = null
    private set

  init {
    val spk = SignedPreKeyRecord(decodeB64(initialIdentity.signedPreKeyRecordB64))
    signedPreKeyMap[spk.id] = spk.serialize()

    val kpk = KyberPreKeyRecord(decodeB64(initialIdentity.kyberPreKeyRecordB64))
    kyberPreKeyMap[kpk.id] = kpk.serialize()

    preKeys.forEach { entity ->
      preKeyMap[entity.keyId] = decodeB64(entity.recordB64)
      preKeyVersionMap[entity.keyId] = entity.keyVersion
    }

    usedBaseKeys.forEach { entity ->
      usedKyberBaseKeys.getOrPut(entity.kyberPreKeyId) { mutableSetOf() }.add(entity.baseKeyB64)
    }

    sessions.forEach { entity ->
      sessionMap[AddrKey(entity.remoteName, entity.deviceId)] = decodeB64(entity.recordB64)
    }

    peerIdentities.forEach { entity ->
      peerIdentityMap[AddrKey(entity.remoteName, entity.deviceId)] = entity
    }

    senderKeys.forEach { entity ->
      senderKeyMap[SenderKeyMapKey(entity.remoteName, entity.deviceId, entity.distributionId)] =
        decodeB64(entity.recordB64)
    }
  }

  val activeKeyVersion: Int
    get() = identityEntity.keyVersion

  val localDeviceIdString: String
    get() = identityEntity.deviceId

  fun clearReplacedPeerNotification() {
    synchronized(storeLock) { lastReplacedPeerName = null }
  }

  fun remainingPreKeyCount(): Int = synchronized(storeLock) { preKeyMap.size }

  fun getPeerIdentityRecord(remoteName: String, deviceId: Int = DEFAULT_SIGNAL_DEVICE_ID): SignalPeerIdentityEntity? =
    synchronized(storeLock) { peerIdentityMap[AddrKey(remoteName, deviceId)] }

  fun acceptPeerIdentityKey(
    remoteName: String,
    newIdentityKey: IdentityKey,
    verified: Boolean = false,
    deviceId: Int = DEFAULT_SIGNAL_DEVICE_ID,
  ) {
    synchronized(storeLock) {
      val key = AddrKey(remoteName, deviceId)
      val entity =
        SignalPeerIdentityEntity(
          uid = uid,
          remoteName = remoteName,
          deviceId = deviceId,
          identityKeyB64 = encodeB64(newIdentityKey.serialize()),
          identityChanged = false,
          verified = verified,
          updatedAtMs = System.currentTimeMillis(),
        )
      peerIdentityMap[key] = entity
      sessionMap.remove(key)
      runBlocking(Dispatchers.IO) {
        db.signalPeerIdentityDao().upsertPeerIdentity(entity)
        db.signalSessionDao().deleteSession(uid, remoteName, deviceId)
      }
    }
  }

  fun markPeerIdentityVerified(
    remoteName: String,
    verified: Boolean,
    deviceId: Int = DEFAULT_SIGNAL_DEVICE_ID,
  ) {
    synchronized(storeLock) {
      val key = AddrKey(remoteName, deviceId)
      val existing = peerIdentityMap[key] ?: return
      val updated = existing.copy(identityChanged = false, verified = verified, updatedAtMs = System.currentTimeMillis())
      peerIdentityMap[key] = updated
      runBlocking(Dispatchers.IO) {
        db.signalPeerIdentityDao().acknowledgeIdentityChange(uid, remoteName, deviceId, verified, updated.updatedAtMs)
      }
    }
  }

  fun <T> runExclusive(block: (SqlCipherSignalProtocolStore) -> T): T =
    synchronized(storeLock) { block(this) }

  // --- IdentityKeyStore ---

  override fun getIdentityKeyPair(): IdentityKeyPair = identityKeyPair

  override fun getLocalRegistrationId(): Int = localRegistrationId

  override fun saveIdentity(address: SignalProtocolAddress, identityKey: IdentityKey): IdentityKeyStore.IdentityChange =
    synchronized(storeLock) {
      val key = AddrKey(address.name, address.deviceId)
      val newB64 = encodeB64(identityKey.serialize())
      val existing = peerIdentityMap[key]
      val now = System.currentTimeMillis()
      val changed = existing != null && existing.identityKeyB64 != newB64

      if (existing != null && existing.identityKeyB64 == newB64) {
        return@synchronized IdentityKeyStore.IdentityChange.NEW_OR_UNCHANGED
      }

      val entity =
        SignalPeerIdentityEntity(
          uid = uid,
          remoteName = address.name,
          deviceId = address.deviceId,
          identityKeyB64 = newB64,
          identityChanged = changed,
          verified = false,
          updatedAtMs = now,
        )
      peerIdentityMap[key] = entity
      if (changed) {
        lastReplacedPeerName = address.name
      }
      runBlocking(Dispatchers.IO) { db.signalPeerIdentityDao().upsertPeerIdentity(entity) }

      if (changed) IdentityKeyStore.IdentityChange.REPLACED_EXISTING
      else IdentityKeyStore.IdentityChange.NEW_OR_UNCHANGED
    }

  override fun isTrustedIdentity(
    address: SignalProtocolAddress,
    identityKey: IdentityKey,
    direction: IdentityKeyStore.Direction,
  ): Boolean =
    synchronized(storeLock) {
      val existing = peerIdentityMap[AddrKey(address.name, address.deviceId)] ?: return@synchronized true
      val incomingB64 = encodeB64(identityKey.serialize())
      return@synchronized when (direction) {
        IdentityKeyStore.Direction.RECEIVING -> true
        IdentityKeyStore.Direction.SENDING -> existing.identityKeyB64 == incomingB64
      }
    }

  override fun getIdentity(address: SignalProtocolAddress): IdentityKey? =
    synchronized(storeLock) {
      peerIdentityMap[AddrKey(address.name, address.deviceId)]?.let {
        IdentityKey(decodeB64(it.identityKeyB64))
      }
    }

  // --- PreKeyStore ---

  override fun loadPreKey(preKeyId: Int): PreKeyRecord =
    synchronized(storeLock) {
      val bytes = preKeyMap[preKeyId] ?: throw InvalidKeyIdException("No local preKey $preKeyId")
      PreKeyRecord(bytes)
    }

  override fun storePreKey(preKeyId: Int, record: PreKeyRecord) {
    synchronized(storeLock) {
      val bytes = record.serialize()
      val keyVersion = preKeyVersionMap[preKeyId] ?: identityEntity.keyVersion
      preKeyMap[preKeyId] = bytes
      preKeyVersionMap[preKeyId] = keyVersion
      val entity =
        SignalPreKeyEntity(
          uid = uid,
          keyVersion = keyVersion,
          keyId = preKeyId,
          recordB64 = encodeB64(bytes),
          isUploaded = true,
        )
      runBlocking(Dispatchers.IO) { db.signalKeyDao().upsertPreKeys(listOf(entity)) }
    }
  }

  override fun containsPreKey(preKeyId: Int): Boolean =
    synchronized(storeLock) { preKeyMap.containsKey(preKeyId) }

  override fun removePreKey(preKeyId: Int) {
    synchronized(storeLock) {
      preKeyMap.remove(preKeyId)
      preKeyVersionMap.remove(preKeyId)
      runBlocking(Dispatchers.IO) { db.signalKeyDao().deletePreKeyById(uid, preKeyId) }
    }
  }

  // --- SignedPreKeyStore ---

  override fun loadSignedPreKey(signedPreKeyId: Int): SignedPreKeyRecord =
    synchronized(storeLock) {
      val bytes =
        signedPreKeyMap[signedPreKeyId]
          ?: throw InvalidKeyIdException("No signed preKey $signedPreKeyId")
      SignedPreKeyRecord(bytes)
    }

  override fun loadSignedPreKeys(): MutableList<SignedPreKeyRecord> =
    synchronized(storeLock) { signedPreKeyMap.values.map { SignedPreKeyRecord(it) }.toMutableList() }

  override fun storeSignedPreKey(signedPreKeyId: Int, record: SignedPreKeyRecord) {
    synchronized(storeLock) {
      val bytes = record.serialize()
      signedPreKeyMap[signedPreKeyId] = bytes
      if (signedPreKeyId >= identityEntity.signedPreKeyId) {
        val updated =
          identityEntity.copy(
            signedPreKeyId = signedPreKeyId,
            signedPreKeyRecordB64 = encodeB64(bytes),
          )
        identityEntity = updated
        runBlocking(Dispatchers.IO) { db.signalKeyDao().upsertIdentity(updated) }
      }
    }
  }

  override fun containsSignedPreKey(signedPreKeyId: Int): Boolean =
    synchronized(storeLock) { signedPreKeyMap.containsKey(signedPreKeyId) }

  override fun removeSignedPreKey(signedPreKeyId: Int) {
    synchronized(storeLock) { signedPreKeyMap.remove(signedPreKeyId) }
  }

  // --- KyberPreKeyStore (PQXDH) ---

  override fun loadKyberPreKey(kyberPreKeyId: Int): KyberPreKeyRecord =
    synchronized(storeLock) {
      val bytes =
        kyberPreKeyMap[kyberPreKeyId]
          ?: throw InvalidKeyIdException("No Kyber preKey $kyberPreKeyId")
      KyberPreKeyRecord(bytes)
    }

  override fun loadKyberPreKeys(): MutableList<KyberPreKeyRecord> =
    synchronized(storeLock) { kyberPreKeyMap.values.map { KyberPreKeyRecord(it) }.toMutableList() }

  override fun storeKyberPreKey(kyberPreKeyId: Int, record: KyberPreKeyRecord) {
    synchronized(storeLock) {
      val bytes = record.serialize()
      kyberPreKeyMap[kyberPreKeyId] = bytes
      if (kyberPreKeyId >= identityEntity.kyberPreKeyId) {
        val updated =
          identityEntity.copy(
            kyberPreKeyId = kyberPreKeyId,
            kyberPreKeyRecordB64 = encodeB64(bytes),
          )
        identityEntity = updated
        runBlocking(Dispatchers.IO) { db.signalKeyDao().upsertIdentity(updated) }
      }
    }
  }

  override fun containsKyberPreKey(kyberPreKeyId: Int): Boolean =
    synchronized(storeLock) { kyberPreKeyMap.containsKey(kyberPreKeyId) }

  override fun markKyberPreKeyUsed(
    kyberPreKeyId: Int,
    signedPreKeyId: Int,
    baseKey: ECPublicKey,
  ) {
    synchronized(storeLock) {
      if (!kyberPreKeyMap.containsKey(kyberPreKeyId)) {
        throw InvalidKeyIdException("Unknown Kyber preKey $kyberPreKeyId")
      }
      val baseKeyB64 = encodeB64(baseKey.serialize())
      val set = usedKyberBaseKeys.getOrPut(kyberPreKeyId) { mutableSetOf() }
      if (!set.add(baseKeyB64)) {
        throw ReusedBaseKeyException("Ephemeral PQ base key already used for Kyber preKey $kyberPreKeyId")
      }
      val entity =
        SignalKyberBaseKeyEntity(
          uid = uid,
          kyberPreKeyId = kyberPreKeyId,
          signedPreKeyId = signedPreKeyId,
          baseKeyB64 = baseKeyB64,
          usedAtMs = System.currentTimeMillis(),
        )
      runBlocking(Dispatchers.IO) { db.signalKeyDao().insertUsedKyberBaseKey(entity) }
    }
  }

  // --- SessionStore ---

  override fun loadSession(address: SignalProtocolAddress): SessionRecord =
    synchronized(storeLock) {
      val bytes = sessionMap[AddrKey(address.name, address.deviceId)]
      if (bytes == null) SessionRecord() else SessionRecord(bytes)
    }

  override fun loadExistingSessions(addresses: MutableList<SignalProtocolAddress>): MutableList<SessionRecord> =
    synchronized(storeLock) {
      addresses.map { addr ->
        val bytes =
          sessionMap[AddrKey(addr.name, addr.deviceId)]
            ?: throw NoSessionException("No active session for ${addr.name}:${addr.deviceId}")
        SessionRecord(bytes)
      }.toMutableList()
    }

  override fun getSubDeviceSessions(name: String): MutableList<Int> =
    synchronized(storeLock) {
      sessionMap.keys
        .filter { it.name == name && it.deviceId != DEFAULT_SIGNAL_DEVICE_ID }
        .map { it.deviceId }
        .toMutableList()
    }

  override fun storeSession(address: SignalProtocolAddress, record: SessionRecord) {
    synchronized(storeLock) {
      val bytes = record.serialize()
      sessionMap[AddrKey(address.name, address.deviceId)] = bytes
      val entity =
        SignalSessionEntity(
          uid = uid,
          remoteName = address.name,
          deviceId = address.deviceId,
          recordB64 = encodeB64(bytes),
          updatedAtMs = System.currentTimeMillis(),
        )
      runBlocking(Dispatchers.IO) { db.signalSessionDao().upsertSession(entity) }
    }
  }

  override fun containsSession(address: SignalProtocolAddress): Boolean =
    synchronized(storeLock) {
      val bytes = sessionMap[AddrKey(address.name, address.deviceId)] ?: return@synchronized false
      SessionRecord(bytes).hasSenderChain()
    }

  override fun deleteSession(address: SignalProtocolAddress) {
    synchronized(storeLock) {
      sessionMap.remove(AddrKey(address.name, address.deviceId))
      runBlocking(Dispatchers.IO) {
        db.signalSessionDao().deleteSession(uid, address.name, address.deviceId)
      }
    }
  }

  override fun deleteAllSessions(name: String) {
    synchronized(storeLock) {
      val keys = sessionMap.keys.filter { it.name == name }
      keys.forEach { sessionMap.remove(it) }
      runBlocking(Dispatchers.IO) { db.signalSessionDao().deleteSessionsForName(uid, name) }
    }
  }

  // --- SenderKeyStore ---

  override fun storeSenderKey(
    sender: SignalProtocolAddress,
    distributionId: UUID,
    record: SenderKeyRecord,
  ) {
    synchronized(storeLock) {
      val bytes = record.serialize()
      val key = SenderKeyMapKey(sender.name, sender.deviceId, distributionId.toString())
      senderKeyMap[key] = bytes
      val entity =
        SignalSenderKeyEntity(
          uid = uid,
          remoteName = sender.name,
          deviceId = sender.deviceId,
          distributionId = key.distId,
          recordB64 = encodeB64(bytes),
          updatedAtMs = System.currentTimeMillis(),
        )
      runBlocking(Dispatchers.IO) { db.signalSenderKeyDao().upsertSenderKey(entity) }
    }
  }

  override fun loadSenderKey(
    sender: SignalProtocolAddress,
    distributionId: UUID,
  ): SenderKeyRecord? =
    synchronized(storeLock) {
      val bytes = senderKeyMap[SenderKeyMapKey(sender.name, sender.deviceId, distributionId.toString())]
      bytes?.let { SenderKeyRecord(it) }
    }

  private fun encodeB64(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)

  private fun decodeB64(b64: String): ByteArray = Base64.decode(b64, Base64.NO_WRAP)

  companion object {
    const val DEFAULT_SIGNAL_DEVICE_ID = 1

    suspend fun openForUser(
      uid: String,
      databaseProvider: AmKaDatabaseProvider,
    ): SqlCipherSignalProtocolStore? {
      val db = databaseProvider.getDatabaseForUser(uid)
      val identity = db.signalKeyDao().getIdentity(uid) ?: return null
      val preKeys = db.signalKeyDao().getAllPreKeys(uid)
      val usedBaseKeys = db.signalKeyDao().getAllUsedKyberBaseKeys(uid)
      val sessions = db.signalSessionDao().getAllSessions(uid)
      val peerIdentities = db.signalPeerIdentityDao().getAllPeerIdentities(uid)
      val senderKeys = db.signalSenderKeyDao().getAllSenderKeys(uid)
      return SqlCipherSignalProtocolStore(
        uid = uid,
        db = db,
        initialIdentity = identity,
        preKeys = preKeys,
        usedBaseKeys = usedBaseKeys,
        sessions = sessions,
        peerIdentities = peerIdentities,
        senderKeys = senderKeys,
      )
    }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/core/firebase/CredentialAuthHelper.kt
```kotlin
package com.amka.ubayusuf.core.firebase

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.GoogleAuthProvider
import java.security.MessageDigest
import java.util.UUID
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

sealed interface GoogleSignInOutcome {
  data class Success(val credential: AuthCredential) : GoogleSignInOutcome
  data object Cancelled : GoogleSignInOutcome
  data class Failure(val message: String) : GoogleSignInOutcome
}

class CredentialAuthHelper(private val sparkProvider: FirebaseSparkProvider) {

  suspend fun requestGoogleSignIn(activityContext: Context): GoogleSignInOutcome {
    val webClientId = sparkProvider.webClientId
    if (!sparkProvider.isConfigured || webClientId.isNullOrBlank()) {
      return GoogleSignInOutcome.Failure(
        "Google Sign-In requires google-services.json with a configured OAuth web client ID."
      )
    }

    return try {
      val credentialManager = CredentialManager.create(activityContext)
      val rawNonce = UUID.randomUUID().toString()
      val hashedNonce = sha256Hex(rawNonce)

      // Separate GetCredentialRequest containing ONLY GetSignInWithGoogleOption for button clicks.
      val signInOption =
        GetSignInWithGoogleOption.Builder(webClientId)
          .setNonce(hashedNonce)
          .build()

      val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
      val response: GetCredentialResponse =
        credentialManager.getCredential(context = activityContext, request = request)

      val credential = response.credential
      if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
      ) {
        val googleIdCred = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCred = GoogleAuthProvider.getCredential(googleIdCred.idToken, null)
        GoogleSignInOutcome.Success(firebaseCred)
      } else {
        GoogleSignInOutcome.Failure("Unsupported credential type returned.")
      }
    } catch (_: GetCredentialCancellationException) {
      GoogleSignInOutcome.Cancelled
    } catch (_: NoCredentialException) {
      GoogleSignInOutcome.Failure("No Google account available on this device.")
    } catch (e: GetCredentialException) {
      Log.w("AmKaAuth", "Google sign-in credential error: ${e.message}")
      GoogleSignInOutcome.Failure(e.localizedMessage ?: "Unable to retrieve Google credential.")
    } catch (e: Exception) {
      val unwrapped = unwrapFirebaseException(e)
      GoogleSignInOutcome.Failure(unwrapped.localizedMessage ?: "Google Sign-In failed.")
    }
  }

  suspend fun clearCredentialState(context: Context) {
    withContext(NonCancellable) {
      runCatching {
        CredentialManager.create(context.applicationContext)
          .clearCredentialState(ClearCredentialStateRequest())
      }
    }
  }

  private fun sha256Hex(input: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/core/firebase/FirebaseSparkProvider.kt
```kotlin
package com.amka.ubayusuf.core.firebase

import android.content.Context
import android.util.Log
import com.amka.ubayusuf.R
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

/**
 * Provides zero-cost Firebase Spark instances targeting ONLY the `(default)` Firestore database
 * of the AmKa Firebase project (`amka-2011`).
 */
class FirebaseSparkProvider(private val context: Context) {

  private val appContext = context.applicationContext

  val firebaseApp: FirebaseApp? by lazy {
    val existing = FirebaseApp.getApps(appContext).firstOrNull()
    if (existing != null) return@lazy existing
    runCatching { FirebaseApp.initializeApp(appContext) }
      .onFailure {
        Log.e("AmKaSpark", "FirebaseApp initialization failed: ${it.message}", it)
      }
      .getOrNull()
  }

  val projectId: String?
    get() = firebaseApp?.options?.projectId

  val googleAppId: String?
    get() = firebaseApp?.options?.applicationId

  val isConnectedToExpectedProject: Boolean
    get() = projectId == EXPECTED_PROJECT_ID

  val webClientId: String? by lazy {
    runCatching { appContext.getString(R.string.default_web_client_id) }
      .getOrNull()
      ?.takeIf { it.isNotBlank() }
  }

  val hasGoogleWebClientId: Boolean
    get() = webClientId != null

  val auth: FirebaseAuth? by lazy {
    firebaseApp?.let { app ->
      runCatching { FirebaseAuth.getInstance(app) }
        .onFailure { Log.e("AmKaSpark", "FirebaseAuth initialization failed: ${it.message}", it) }
        .getOrNull()
    }
  }

  val firestore: FirebaseFirestore? by lazy {
    firebaseApp?.let { app ->
      runCatching {
          // Spark-only invariant: ALWAYS use the `(default)` Firestore instance, never a named DB.
          FirebaseFirestore.getInstance(app).apply {
            firestoreSettings =
              FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build()
          }
        }
        .onFailure {
          Log.e("AmKaSpark", "Default FirebaseFirestore initialization failed: ${it.message}", it)
        }
        .getOrNull()
    }
  }

  val isConfigured: Boolean
    get() = firebaseApp != null && isConnectedToExpectedProject && auth != null && firestore != null

  /**
   * Eagerly initializes FirebaseApp, FirebaseAuth, and the `(default)` FirebaseFirestore instance
   * and verifies the connected Firebase project ID matches `amka-2011`.
   */
  fun initializeDefaultInstances(): Boolean {
    val app = firebaseApp
    if (app == null) {
      Log.e("AmKaSpark", "FirebaseApp is null; check app/google-services.json.")
      return false
    }
    if (app.options.projectId != EXPECTED_PROJECT_ID) {
      Log.e(
        "AmKaSpark",
        "Unexpected Firebase projectId=${app.options.projectId}; expected $EXPECTED_PROJECT_ID.",
      )
      return false
    }
    val authReady = auth != null
    val firestoreReady = firestore != null
    Log.i(
      "AmKaSpark",
      "Initialized Firebase Spark project=${app.options.projectId} appId=${app.options.applicationId} auth=$authReady firestore=$firestoreReady",
    )
    return authReady && firestoreReady
  }

  companion object {
    const val EXPECTED_PROJECT_ID = "amka-2011"
  }
}
```

## app/src/main/java/com/amka/ubayusuf/core/firebase/FirestoreErrorHandler.kt
```kotlin
package com.amka.ubayusuf.core.firebase

import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.concurrent.ExecutionException
import kotlin.coroutines.cancellation.CancellationException

enum class OperationType {
  CREATE,
  UPDATE,
  DELETE,
  LIST,
  GET,
  WRITE,
}

sealed interface AmKaResult<out T> {
  data class Success<T>(val data: T) : AmKaResult<T>
  data class Error(val message: String, val cause: Throwable? = null) : AmKaResult<Nothing>
}

fun unwrapFirebaseException(t: Throwable): Throwable {
  if (t is CancellationException) throw t
  return if (t is ExecutionException && t.cause != null) t.cause!! else t
}

fun handleFirestoreError(
  throwable: Throwable,
  operationType: OperationType,
  path: String?,
  currentUid: String?,
): String {
  val actual = unwrapFirebaseException(throwable)
  val code =
    when (actual) {
      is FirebaseFirestoreException -> actual.code.name
      is FirebaseException -> actual::class.java.simpleName
      else -> actual::class.java.simpleName
    }
  Log.e(
    "AmKaFirestore",
    "Firestore error [$operationType] path=$path uid=${currentUid ?: "anon"} code=$code msg=${actual.message}",
    actual,
  )
  return when {
    actual is FirebaseFirestoreException &&
      actual.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
      "Permission denied ($code). If performing a security operation, please sign in again."
    actual is FirebaseFirestoreException &&
      actual.code == FirebaseFirestoreException.Code.UNAVAILABLE ->
      "Network unavailable. Check your internet connection and retry."
    else -> actual.localizedMessage ?: "Unexpected server error ($code)"
  }
}
```

## app/src/main/java/com/amka/ubayusuf/core/i18n/LocaleWrapper.kt
```kotlin
package com.amka.ubayusuf.core.i18n

import android.content.Context
import android.content.res.Configuration
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.amka.ubayusuf.core.preferences.AppLanguage
import java.util.Locale

data class ResolvedLocaleState(
  val locale: Locale,
  val isArabic: Boolean,
  val layoutDirection: LayoutDirection,
)

val LocalResolvedLocaleState = compositionLocalOf<ResolvedLocaleState?> { null }

data class CapturedAppLocale(
  val context: Context,
  val configuration: Configuration,
  val layoutDirection: LayoutDirection,
  val resolvedState: ResolvedLocaleState?,
  val activityResultRegistryOwner: ActivityResultRegistryOwner? = null,
)

@Composable
fun rememberCapturedAppLocale(): CapturedAppLocale {
  val context = LocalContext.current
  val configuration = LocalConfiguration.current
  val layoutDirection = LocalLayoutDirection.current
  val resolvedState = LocalResolvedLocaleState.current
  val activityResultRegistryOwner = LocalActivityResultRegistryOwner.current
  return remember(
    context,
    configuration,
    layoutDirection,
    resolvedState,
    activityResultRegistryOwner,
  ) {
    CapturedAppLocale(
      context = context,
      configuration = configuration,
      layoutDirection = layoutDirection,
      resolvedState = resolvedState,
      activityResultRegistryOwner = activityResultRegistryOwner,
    )
  }
}

@Composable
fun ProvideCapturedAppLocale(
  captured: CapturedAppLocale,
  content: @Composable () -> Unit,
) {
  val provided = buildList {
    add(LocalContext provides captured.context)
    add(LocalConfiguration provides captured.configuration)
    add(LocalLayoutDirection provides captured.layoutDirection)
    add(LocalResolvedLocaleState provides captured.resolvedState)
    if (captured.activityResultRegistryOwner != null) {
      add(LocalActivityResultRegistryOwner provides captured.activityResultRegistryOwner)
    }
  }
  CompositionLocalProvider(
    values = provided.toTypedArray(),
    content = content,
  )
}

fun resolveLocaleState(appLanguage: AppLanguage, systemLocale: Locale = Locale.getDefault()): ResolvedLocaleState {
  val locale =
    when (appLanguage) {
      AppLanguage.SYSTEM -> systemLocale
      AppLanguage.ENGLISH -> Locale.forLanguageTag("en")
      AppLanguage.ARABIC -> Locale.forLanguageTag("ar")
    }
  val isArabic = locale.language.equals("ar", ignoreCase = true)
  val direction = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
  return ResolvedLocaleState(locale = locale, isArabic = isArabic, layoutDirection = direction)
}

@Composable
fun LocalizedLayoutProvider(
  appLanguage: AppLanguage,
  content: @Composable (ResolvedLocaleState) -> Unit,
) {
  val baseContext = LocalContext.current
  val baseConfig = LocalConfiguration.current
  val activityResultRegistryOwner = LocalActivityResultRegistryOwner.current
  val systemLocale = baseConfig.locales.get(0) ?: Locale.getDefault()
  val resolved = remember(appLanguage, systemLocale) { resolveLocaleState(appLanguage, systemLocale) }

  val localizedContext: Context
  val localizedConfig: Configuration
  remember(baseContext, baseConfig, resolved.locale) {
    val configCopy = Configuration(baseConfig).apply {
      setLocale(resolved.locale)
      setLayoutDirection(resolved.locale)
    }
    val ctxCopy = baseContext.createConfigurationContext(configCopy)
    Pair(ctxCopy, configCopy)
  }.let { (ctxCopy, configCopy) ->
    localizedContext = ctxCopy
    localizedConfig = configCopy
  }

  val provided = buildList {
    add(LocalContext provides localizedContext)
    add(LocalConfiguration provides localizedConfig)
    add(LocalLayoutDirection provides resolved.layoutDirection)
    add(LocalResolvedLocaleState provides resolved)
    if (activityResultRegistryOwner != null) {
      add(LocalActivityResultRegistryOwner provides activityResultRegistryOwner)
    }
  }
  CompositionLocalProvider(
    values = provided.toTypedArray(),
  ) {
    content(resolved)
  }
}
```

## app/src/main/java/com/amka/ubayusuf/core/preferences/UserPreferencesRepository.kt
```kotlin
package com.amka.ubayusuf.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.security.MessageDigest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class LocalContact(
  val uid: String,
  val username: String,
  val firstName: String,
  val lastName: String,
  val photoUrl: String? = null,
  val addedAtMs: Long = 0L,
) {
  val fullName: String
    get() = "$firstName $lastName".trim().ifBlank { "@$username" }
}

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

enum class AppLanguage(val tag: String?) {
  SYSTEM(null),
  ENGLISH("en"),
  ARABIC("ar"),
}

data class UserPreferences(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val language: AppLanguage = AppLanguage.SYSTEM,
  val pendingDeletionUid: String? = null,
  val lastUpdateCheckAtMs: Long = 0L,
  val snoozedUpdateVersionCode: Int = 0,
  val snoozedUpdateAtMs: Long = 0L,
)

data class UserSecurityCredentials(
  val wrappedDbKeyB64: String? = null,
  val wrappedDbIvB64: String? = null,
  val deviceId: String? = null,
)

fun vaultScopeForUid(uid: String): String {
  val digest = MessageDigest.getInstance("SHA-256").digest(uid.toByteArray(Charsets.UTF_8))
  return digest.take(12).joinToString("") { "%02x".format(it) }
}

private val Context.amkaPrefsDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "amka_user_preferences")

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

  constructor(context: Context) : this(context.applicationContext.amkaPrefsDataStore)

  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LANGUAGE = stringPreferencesKey("language")
    val PENDING_DELETION_UID = stringPreferencesKey("pending_deletion_uid")
    val LAST_UPDATE_CHECK_AT_MS = longPreferencesKey("last_update_check_at_ms")
    val SNOOZED_UPDATE_VERSION_CODE = intPreferencesKey("snoozed_update_version_code")
    val SNOOZED_UPDATE_AT_MS = longPreferencesKey("snoozed_update_at_ms")

    fun wrappedDbKey(scope: String) = stringPreferencesKey("wrapped_db_key_$scope")
    fun wrappedDbIv(scope: String) = stringPreferencesKey("wrapped_db_iv_$scope")
    fun deviceId(scope: String) = stringPreferencesKey("device_id_$scope")
    fun localContacts(scope: String) = stringPreferencesKey("local_contacts_$scope")
  }

  private val jsonCodec = Json { ignoreUnknownKeys = true }

  val preferences: Flow<UserPreferences> =
    dataStore.data.map { prefs ->
      UserPreferences(
        themeMode =
          prefs[Keys.THEME_MODE]?.let { raw ->
            enumValues<ThemeMode>().firstOrNull { it.name == raw }
          } ?: ThemeMode.SYSTEM,
        language =
          prefs[Keys.LANGUAGE]?.let { raw ->
            enumValues<AppLanguage>().firstOrNull { it.name == raw }
          } ?: AppLanguage.SYSTEM,
        pendingDeletionUid = prefs[Keys.PENDING_DELETION_UID],
        lastUpdateCheckAtMs = prefs[Keys.LAST_UPDATE_CHECK_AT_MS] ?: 0L,
        snoozedUpdateVersionCode = prefs[Keys.SNOOZED_UPDATE_VERSION_CODE] ?: 0,
        snoozedUpdateAtMs = prefs[Keys.SNOOZED_UPDATE_AT_MS] ?: 0L,
      )
    }

  suspend fun setThemeMode(mode: ThemeMode) {
    dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setLanguage(language: AppLanguage) {
    dataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun getUserSecurityCredentials(uid: String): UserSecurityCredentials {
    val scope = vaultScopeForUid(uid)
    val prefs = dataStore.data.first()
    return UserSecurityCredentials(
      wrappedDbKeyB64 = prefs[Keys.wrappedDbKey(scope)],
      wrappedDbIvB64 = prefs[Keys.wrappedDbIv(scope)],
      deviceId = prefs[Keys.deviceId(scope)],
    )
  }

  suspend fun saveWrappedDbKey(uid: String, ciphertextB64: String, ivB64: String) {
    val scope = vaultScopeForUid(uid)
    dataStore.edit {
      it[Keys.wrappedDbKey(scope)] = ciphertextB64
      it[Keys.wrappedDbIv(scope)] = ivB64
    }
  }

  suspend fun clearWrappedDbKey(uid: String) {
    val scope = vaultScopeForUid(uid)
    dataStore.edit {
      it.remove(Keys.wrappedDbKey(scope))
      it.remove(Keys.wrappedDbIv(scope))
    }
  }

  suspend fun getDeviceId(uid: String): String? {
    val scope = vaultScopeForUid(uid)
    return dataStore.data.first()[Keys.deviceId(scope)]
  }

  suspend fun saveDeviceId(uid: String, deviceId: String) {
    val scope = vaultScopeForUid(uid)
    dataStore.edit { it[Keys.deviceId(scope)] = deviceId }
  }

  suspend fun clearUserSecurityData(uid: String) {
    val scope = vaultScopeForUid(uid)
    dataStore.edit {
      it.remove(Keys.wrappedDbKey(scope))
      it.remove(Keys.wrappedDbIv(scope))
      it.remove(Keys.deviceId(scope))
      it.remove(Keys.localContacts(scope))
    }
  }

  fun observeLocalContacts(uid: String?): Flow<List<LocalContact>> {
    if (uid.isNullOrBlank()) return kotlinx.coroutines.flow.flowOf(emptyList())
    val key = Keys.localContacts(vaultScopeForUid(uid))
    return dataStore.data.map { prefs -> decodeContacts(prefs[key]) }
  }

  suspend fun getLocalContacts(uid: String): List<LocalContact> {
    val key = Keys.localContacts(vaultScopeForUid(uid))
    return decodeContacts(dataStore.data.first()[key])
  }

  suspend fun upsertLocalContact(uid: String, contact: LocalContact) {
    val key = Keys.localContacts(vaultScopeForUid(uid))
    dataStore.edit { prefs ->
      val current = decodeContacts(prefs[key]).filterNot { it.uid == contact.uid }
      val updated = (current + contact).sortedBy { it.fullName.lowercase() }
      prefs[key] = jsonCodec.encodeToString(updated)
    }
  }

  suspend fun clearLocalContacts(uid: String) {
    val key = Keys.localContacts(vaultScopeForUid(uid))
    dataStore.edit { it.remove(key) }
  }

  private fun decodeContacts(raw: String?): List<LocalContact> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching { jsonCodec.decodeFromString<List<LocalContact>>(raw) }
      .getOrDefault(emptyList())
  }

  suspend fun setPendingDeletionUid(uid: String?) {
    dataStore.edit {
      if (uid == null) it.remove(Keys.PENDING_DELETION_UID)
      else it[Keys.PENDING_DELETION_UID] = uid
    }
  }

  suspend fun recordUpdateCheck(timestampMs: Long) {
    dataStore.edit { it[Keys.LAST_UPDATE_CHECK_AT_MS] = timestampMs }
  }

  suspend fun snoozeUpdateVersion(versionCode: Int, timestampMs: Long) {
    dataStore.edit {
      it[Keys.SNOOZED_UPDATE_VERSION_CODE] = versionCode
      it[Keys.SNOOZED_UPDATE_AT_MS] = timestampMs
    }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/core/security/KeystoreVaultKeyManager.kt
```kotlin
package com.amka.ubayusuf.core.security

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.security.keystore.StrongBoxUnavailableException
import android.util.Base64
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.preferences.vaultScopeForUid
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class WrappedSecret(
  val ciphertextB64: String,
  val ivB64: String,
)

interface KeyWrappingBackend {
  fun encrypt(plaintext: ByteArray, keyAlias: String): WrappedSecret
  fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray
  fun deleteMasterKey(keyAlias: String)
}

class AndroidKeystoreWrappingBackend : KeyWrappingBackend {

  override fun encrypt(plaintext: ByteArray, keyAlias: String): WrappedSecret {
    val secretKey = getOrCreateSecretKey(keyAlias)
    val cipher = Cipher.getInstance(TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, secretKey)
    val iv = cipher.iv
    val ciphertext = cipher.doFinal(plaintext)
    return WrappedSecret(
      ciphertextB64 = Base64.encodeToString(ciphertext, Base64.NO_WRAP),
      ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP),
    )
  }

  override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray {
    val secretKey = getExistingSecretKey(keyAlias)
      ?: throw IllegalStateException("Keystore master key missing for alias=$keyAlias")
    val cipher = Cipher.getInstance(TRANSFORMATION)
    val iv = Base64.decode(wrapped.ivB64, Base64.NO_WRAP)
    val ciphertext = Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)
    cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
    return cipher.doFinal(ciphertext)
  }

  override fun deleteMasterKey(keyAlias: String) {
    val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    if (keyStore.containsAlias(keyAlias)) {
      keyStore.deleteEntry(keyAlias)
    }
  }

  private fun getExistingSecretKey(keyAlias: String): SecretKey? {
    val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    return (keyStore.getEntry(keyAlias, null) as? KeyStore.SecretKeyEntry)?.secretKey
  }

  private fun getOrCreateSecretKey(keyAlias: String): SecretKey {
    getExistingSecretKey(keyAlias)?.let { return it }
    return try {
      generateKey(keyAlias = keyAlias, useStrongBox = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
    } catch (_: StrongBoxUnavailableException) {
      generateKey(keyAlias = keyAlias, useStrongBox = false)
    }
  }

  private fun generateKey(keyAlias: String, useStrongBox: Boolean): SecretKey {
    val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
    val builder =
      KeyGenParameterSpec.Builder(
          keyAlias,
          KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(256)
        .setRandomizedEncryptionRequired(true)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && useStrongBox) {
      builder.setIsStrongBoxBacked(true)
    }
    keyGenerator.init(builder.build())
    return keyGenerator.generateKey()
  }

  companion object {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128
  }
}

class KeystoreVaultKeyManager(
  private val prefsRepo: UserPreferencesRepository,
  private val backend: KeyWrappingBackend = AndroidKeystoreWrappingBackend(),
  private val secureRandom: SecureRandom = SecureRandom(),
) {
  private val mutex = Mutex()

  suspend fun getOrCreateDatabasePassphrase(uid: String): ByteArray =
    mutex.withLock {
      val alias = aliasForUid(uid)
      val creds = prefsRepo.getUserSecurityCredentials(uid)
      val existingCipher = creds.wrappedDbKeyB64
      val existingIv = creds.wrappedDbIvB64
      if (!existingCipher.isNullOrBlank() && !existingIv.isNullOrBlank()) {
        return@withLock backend.decrypt(WrappedSecret(existingCipher, existingIv), alias)
      }
      val freshKey = ByteArray(32).also { secureRandom.nextBytes(it) }
      val wrapped = backend.encrypt(freshKey, alias)
      prefsRepo.saveWrappedDbKey(uid, wrapped.ciphertextB64, wrapped.ivB64)
      freshKey
    }

  suspend fun wipeVaultKey(uid: String) {
    mutex.withLock {
      prefsRepo.clearUserSecurityData(uid)
      runCatching { backend.deleteMasterKey(aliasForUid(uid)) }
    }
  }

  companion object {
    fun aliasForUid(uid: String): String = "amka_sqlcipher_master_v1_${vaultScopeForUid(uid)}"
  }
}
```

## app/src/main/java/com/amka/ubayusuf/data/auth/AccountDeletionCoordinator.kt
```kotlin
package com.amka.ubayusuf.data.auth

import android.content.Context
import android.util.Log
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.CredentialAuthHelper
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.firebase.OperationType
import com.amka.ubayusuf.core.firebase.handleFirestoreError
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.PendingDeletionEntity
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Coordinates Stage A crash-safe resumable account deletion under zero-cost Firebase Spark rules,
 * operating strictly on the user's isolated SQLCipher database and Keystore alias.
 */
class AccountDeletionCoordinator(
  private val appContext: Context,
  private val sparkProvider: FirebaseSparkProvider,
  private val prefsRepo: UserPreferencesRepository,
  private val databaseProvider: AmKaDatabaseProvider,
  private val credentialAuthHelper: CredentialAuthHelper,
) {

  suspend fun deleteCurrentAccount(knownPeerUids: List<String>): AmKaResult<Unit> {
    val auth = sparkProvider.auth
      ?: return AmKaResult.Error("Firebase backend is not configured.")
    val db = sparkProvider.firestore
      ?: return AmKaResult.Error("Firestore backend is not configured.")
    val user = auth.currentUser
      ?: return AmKaResult.Error("No active user session.")
    val uid = user.uid

    // Owner-admin cannot self-delete via client rules (!isAdmin()).
    val isAdmin =
      runCatching { db.collection("admins").document(uid).get().await().exists() }.getOrDefault(false)
    if (isAdmin) {
      return AmKaResult.Error("Owner administrator account cannot be deleted from the client app.")
    }

    return try {
      val dbInstance = databaseProvider.getDatabaseForUser(uid)
      val cachedPeerUids = runCatching { dbInstance.memberDao().getAllMembersOnce().map { it.uid } }.getOrDefault(emptyList())
      val contactPeerUids = runCatching { prefsRepo.getLocalContacts(uid).map { it.uid } }.getOrDefault(emptyList())
      val allPeerUids = (knownPeerUids + cachedPeerUids + contactPeerUids).filter { it.isNotBlank() && it != uid }.distinct()

      prefsRepo.setPendingDeletionUid(uid)
      dbInstance
        .pendingDeletionDao()
        .upsert(
          PendingDeletionEntity(
            uid = uid,
            phase = PHASE_TOMBSTONE,
            knownPeerUidsCsv = allPeerUids.joinToString(","),
            startedAtMs = System.currentTimeMillis(),
          )
        )

      val secSnap = db.collection("securityState").document(uid).get().await()
      val userSnap = db.collection("users").document(uid).get().await()
      val existingUsername = userSnap.getString("username")?.trim()?.takeIf { it.isNotBlank() }
      val alreadyTombstoned = secSnap.getBoolean("accountDeleted") == true
      if (!alreadyTombstoned) {
        val currentSeq = secSnap.getLong("bindingSeq") ?: 1L
        val currentKeyVersion = secSnap.getLong("keyVersion") ?: 1L
        val currentDeviceId = secSnap.getString("activeDeviceId") ?: "unknown"

        val tombstoneBatch = db.batch()
        tombstoneBatch.update(
          db.collection("securityState").document(uid),
          mapOf(
            "uid" to uid,
            "bindingSeq" to currentSeq + 1L,
            "keyVersion" to currentKeyVersion + 1L,
            "activeDeviceId" to "REVOKED",
            "previousDeviceId" to currentDeviceId,
            "accountDeleted" to true,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        tombstoneBatch.update(
          db.collection("users").document(uid),
          mapOf(
            "firstName" to "[Deleted]",
            "lastName" to "[Deleted]",
            "username" to null,
            "photoUrl" to null,
            "status" to "deleted",
            "hideOnlineStatus" to true,
            "hideLastSeen" to true,
            "deletedAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        if (existingUsername != null) {
          tombstoneBatch.delete(db.collection("usernames").document(existingUsername))
        }
        tombstoneBatch.delete(db.collection("users").document(uid).collection("private").document("info"))
        tombstoneBatch.delete(db.collection("users").document(uid).collection("private").document("deviceBinding"))
        tombstoneBatch.delete(db.collection("keyBundles").document(uid))
        tombstoneBatch.commit().await()
      }

      dbInstance
        .pendingDeletionDao()
        .upsert(
          PendingDeletionEntity(
            uid = uid,
            phase = PHASE_SCRUB,
            knownPeerUidsCsv = allPeerUids.joinToString(","),
            startedAtMs = System.currentTimeMillis(),
          )
        )

      scrubRemainingRemoteData(db, uid, allPeerUids)
      finalizeAuthAndLocalWipe(uid)
      AmKaResult.Success(Unit)
    } catch (e: Exception) {
      val msg = handleFirestoreError(e, OperationType.DELETE, "users/$uid", uid)
      runCatching {
        databaseProvider
          .getDatabaseForUser(uid)
          .pendingDeletionDao()
          .upsert(
            PendingDeletionEntity(
              uid = uid,
              phase = PHASE_TOMBSTONE,
              knownPeerUidsCsv = knownPeerUids.joinToString(","),
              startedAtMs = System.currentTimeMillis(),
              lastError = msg,
            )
          )
      }
      AmKaResult.Error(msg, e)
    }
  }

  suspend fun resumePendingDeletionIfNeeded(pendingUid: String) {
    val auth = sparkProvider.auth ?: return
    val db = sparkProvider.firestore ?: return
    val currentUser = auth.currentUser
    if (currentUser == null || currentUser.uid != pendingUid) {
      if (currentUser == null) {
        withContext(NonCancellable) {
          databaseProvider.closeAndWipe(pendingUid)
          prefsRepo.setPendingDeletionUid(null)
        }
      }
      return
    }

    runCatching {
        val secSnap = db.collection("securityState").document(pendingUid).get().await()
        if (secSnap.getBoolean("accountDeleted") == true) {
          val dbInstance = databaseProvider.getDatabaseForUser(pendingUid)
          val savedPeers =
            dbInstance
              .pendingDeletionDao()
              .getByUid(pendingUid)
              ?.knownPeerUidsCsv
              ?.split(",")
              ?.filter { it.isNotBlank() }
              .orEmpty()
          scrubRemainingRemoteData(db, pendingUid, savedPeers)
          finalizeAuthAndLocalWipe(pendingUid)
        }
      }
      .onFailure { Log.w("AmKaDeletion", "Resumable deletion paused: ${it.message}") }
  }

  private suspend fun scrubRemainingRemoteData(
    db: FirebaseFirestore,
    uid: String,
    knownPeerUids: List<String>,
  ) {
    val inboxDocs = runCatching {
      db.collection("relay").document(uid).collection("inbox").get().await().documents
    }.getOrDefault(emptyList())
    for (msgDoc in inboxDocs) {
      for (chunkIdx in 0 until com.amka.ubayusuf.core.crypto.AttachmentCodec.MAX_CHUNKS_PER_MESSAGE) {
        runCatching { msgDoc.reference.collection("chunks").document(chunkIdx.toString()).delete().await() }
      }
      runCatching { msgDoc.reference.delete().await() }
    }

    for (peerUid in knownPeerUids.distinct()) {
      val outbound = runCatching {
        db.collection("relay")
          .document(peerUid)
          .collection("inbox")
          .whereEqualTo("senderUid", uid)
          .get()
          .await()
          .documents
      }.getOrDefault(emptyList())
      for (msgDoc in outbound) {
        for (chunkIdx in 0 until com.amka.ubayusuf.core.crypto.AttachmentCodec.MAX_CHUNKS_PER_MESSAGE) {
          runCatching { msgDoc.reference.collection("chunks").document(chunkIdx.toString()).delete().await() }
        }
        runCatching { msgDoc.reference.delete().await() }
      }
    }

    deleteCollectionDocs(db.collection("keyBundles").document(uid).collection("oneTimePreKeys"))
    deleteCollectionDocs(db.collection("keyBundles").document(uid).collection("preKeyLeases"))
    deleteCollectionDocs(db.collection("users").document(uid).collection("securityAlerts"))
    deleteCollectionDocs(db.collection("users").document(uid).collection("blocked"))
    deleteCollectionDocs(db.collection("deliveryAcks").document(uid).collection("acks"))
    runCatching { db.collection("presenceOnline").document(uid).delete().await() }
    runCatching { db.collection("presenceLastSeen").document(uid).delete().await() }
  }

  private suspend fun deleteCollectionDocs(
    colRef: com.google.firebase.firestore.CollectionReference,
  ) {
    val docs = runCatching { colRef.get().await().documents }.getOrDefault(emptyList())
    if (docs.isEmpty()) return
    docs.chunked(200).forEach { chunk ->
      val batch = colRef.firestore.batch()
      chunk.forEach { batch.delete(it.reference) }
      runCatching { batch.commit().await() }
    }
  }

  private suspend fun finalizeAuthAndLocalWipe(uid: String) {
    withContext(NonCancellable) {
      val currentUser = sparkProvider.auth?.currentUser
      if (currentUser != null && currentUser.uid == uid) {
        runCatching { currentUser.delete().await() }
          .onFailure { Log.w("AmKaDeletion", "FirebaseAuth.delete deferred/requires re-auth: ${it.message}") }
        runCatching { sparkProvider.auth?.signOut() }
      }
      credentialAuthHelper.clearCredentialState(appContext)
      com.amka.ubayusuf.data.messaging.LocalAttachmentStorage(appContext).wipeUserMedia(uid)
      prefsRepo.clearLocalContacts(uid)
      databaseProvider.closeAndWipe(uid)
      prefsRepo.setPendingDeletionUid(null)
    }
  }

  companion object {
    private const val PHASE_TOMBSTONE = "TOMBSTONE"
    private const val PHASE_SCRUB = "SCRUB"
  }
}
```

## app/src/main/java/com/amka/ubayusuf/data/auth/AuthAndAccountRepository.kt
```kotlin
package com.amka.ubayusuf.data.auth

import android.content.Context
import android.os.Build
import com.amka.ubayusuf.core.crypto.GeneratedIdentityBundle
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.CredentialAuthHelper
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.firebase.GoogleSignInOutcome
import com.amka.ubayusuf.core.firebase.OperationType
import com.amka.ubayusuf.core.firebase.handleFirestoreError
import com.amka.ubayusuf.core.firebase.unwrapFirebaseException
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.MemberEntity
import com.amka.ubayusuf.data.local.SecurityEventEntity
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.SecurityAlertDoc
import com.amka.ubayusuf.data.remote.SecurityStateDoc
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface AccountGateState {
  data object Unauthenticated : AccountGateState
  data object Loading : AccountGateState
  data class NeedsProfileCompletion(
    val uid: String,
    val email: String,
    val suggestedFirstName: String,
    val suggestedLastName: String,
  ) : AccountGateState

  data class DeviceSuperseded(
    val profile: UserProfileDoc,
    val remoteDeviceId: String,
    val bindingSeq: Long,
  ) : AccountGateState

  data class PendingApproval(
    val profile: UserProfileDoc,
    val isAdmin: Boolean,
    val unackedAlerts: List<SecurityAlertDoc>,
  ) : AccountGateState

  data class Rejected(val profile: UserProfileDoc) : AccountGateState
  data class Suspended(val profile: UserProfileDoc) : AccountGateState
  data class DeletedTombstoned(val uid: String) : AccountGateState
  data class NeedsLocalIdentityRecovery(
    val profile: UserProfileDoc,
    val isAdmin: Boolean,
    val securityState: SecurityStateDoc?,
    val unackedAlerts: List<SecurityAlertDoc>,
    val activeDeviceId: String,
    val localVaultCorrupted: Boolean = false,
  ) : AccountGateState

  data class Approved(
    val profile: UserProfileDoc,
    val isAdmin: Boolean,
    val securityState: SecurityStateDoc?,
    val unackedAlerts: List<SecurityAlertDoc>,
    val activeDeviceId: String,
  ) : AccountGateState

  data class Error(val message: String) : AccountGateState
}

enum class LocalIdentityHealth {
  READY,
  MISSING_IDENTITY,
  VAULT_UNAVAILABLE,
}

interface AccountGatePort {
  val authUidFlow: Flow<String?>
  fun currentUid(): String?
  fun currentUserDisplayName(): String?
  fun currentUserEmail(): String?
  fun observeUserDoc(uid: String): Flow<AmKaResult<UserProfileDoc?>>
  fun observeSecurityState(uid: String): Flow<AmKaResult<SecurityStateDoc?>>
  fun observeAdminStatus(uid: String): Flow<Boolean>
  fun observeUnackedAlerts(uid: String): Flow<List<SecurityAlertDoc>>
  suspend fun performIdentityAndDeviceReinitialization(
    uid: String,
    localDeviceId: String,
  ): AmKaResult<Unit>

  suspend fun signOut() {}
}

private data class GateRemoteTuple(
  val userRes: AmKaResult<UserProfileDoc?>,
  val secRes: AmKaResult<SecurityStateDoc?>,
  val isAdmin: Boolean,
  val alerts: List<SecurityAlertDoc>,
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AuthAndAccountRepository(
  private val appContext: Context,
  private val sparkProvider: FirebaseSparkProvider,
  private val prefsRepo: UserPreferencesRepository,
  private val databaseProvider: AmKaDatabaseProvider,
  private val signalIdentityManager: SignalIdentityManager,
  private val credentialAuthHelper: CredentialAuthHelper,
  private val deletionCoordinator: AccountDeletionCoordinator,
  private val usernameDirectoryPort: UsernameDirectoryPort =
    FirestoreUsernameDirectoryPort { sparkProvider.firestore },
  private val gatePort: AccountGatePort? = null,
) {

  val isFirebaseConfigured: Boolean
    get() = sparkProvider.isConfigured

  private val _localIdentityRefreshTrigger = MutableStateFlow(0L)
  val localIdentityRefreshTrigger: StateFlow<Long> = _localIdentityRefreshTrigger.asStateFlow()

  fun notifyLocalIdentityChanged() {
    _localIdentityRefreshTrigger.update { it + 1L }
  }

  val authUidFlow: Flow<String?> =
    gatePort?.authUidFlow
      ?: callbackFlow {
        val auth = sparkProvider.auth
        if (auth == null) {
          trySend(null)
          awaitClose {}
          return@callbackFlow
        }
        val listener = FirebaseAuth.AuthStateListener { fa -> trySend(fa.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser?.uid)
        awaitClose { auth.removeAuthStateListener(listener) }
      }

  fun observeGateState(): Flow<AccountGateState> =
    authUidFlow.flatMapLatest { uid ->
      val db = sparkProvider.firestore
      if (uid == null || (gatePort == null && db == null)) {
        flowOf(AccountGateState.Unauthenticated)
      } else {
        val localStateFlow =
          localIdentityRefreshTrigger.map {
            val localDeviceId = getOrCreateLocalDeviceId(uid)
            val identityHealth = checkLocalIdentityHealth(uid)
            localDeviceId to identityHealth
          }
        val remoteFlow =
          combine(
            gatePort?.observeUserDoc(uid) ?: observeUserDoc(db!!, uid),
            gatePort?.observeSecurityState(uid) ?: observeSecurityState(db!!, uid),
            gatePort?.observeAdminStatus(uid) ?: observeAdminStatus(db!!, uid),
            gatePort?.observeUnackedAlerts(uid) ?: observeUnackedAlerts(db!!, uid),
          ) { userRes, secRes, isAdmin, alerts ->
            GateRemoteTuple(userRes, secRes, isAdmin, alerts)
          }
        combine(
          remoteFlow,
          prefsRepo.preferences.map { it.pendingDeletionUid }.distinctUntilChanged(),
          localStateFlow,
        ) { remote, pendingDeletionUid, (localDeviceId, identityHealth) ->
          val userRes = remote.userRes
          val secRes = remote.secRes
          val isAdmin = remote.isAdmin
          val alerts = remote.alerts

          if (secRes is AmKaResult.Error && userRes is AmKaResult.Error) {
            return@combine AccountGateState.Error(userRes.message)
          }
          val user = (userRes as? AmKaResult.Success)?.data
          val sec = (secRes as? AmKaResult.Success)?.data

          if (
            pendingDeletionUid == uid ||
              sec?.accountDeleted == true ||
              user?.status == UserProfileDoc.STATUS_DELETED
          ) {
            return@combine AccountGateState.DeletedTombstoned(uid)
          }
          if (user == null) {
            val displayName =
              gatePort?.currentUserDisplayName() ?: sparkProvider.auth?.currentUser?.displayName
            val email =
              gatePort?.currentUserEmail() ?: sparkProvider.auth?.currentUser?.email.orEmpty()
            val (first, last) = splitDisplayName(displayName)
            return@combine AccountGateState.NeedsProfileCompletion(
              uid = uid,
              email = email,
              suggestedFirstName = first,
              suggestedLastName = last,
            )
          }
          if (sec != null && sec.activeDeviceId.isNotBlank() && sec.activeDeviceId != localDeviceId) {
            return@combine AccountGateState.DeviceSuperseded(
              profile = user,
              remoteDeviceId = sec.activeDeviceId,
              bindingSeq = sec.bindingSeq,
            )
          }
          when (user.status) {
            UserProfileDoc.STATUS_PENDING ->
              AccountGateState.PendingApproval(profile = user, isAdmin = isAdmin, unackedAlerts = alerts)
            UserProfileDoc.STATUS_REJECTED -> AccountGateState.Rejected(profile = user)
            UserProfileDoc.STATUS_SUSPENDED -> AccountGateState.Suspended(profile = user)
            UserProfileDoc.STATUS_APPROVED -> {
              val secMissingDevice = sec != null && sec.activeDeviceId.isBlank()
              if (identityHealth != LocalIdentityHealth.READY || secMissingDevice) {
                AccountGateState.NeedsLocalIdentityRecovery(
                  profile = user,
                  isAdmin = isAdmin,
                  securityState = sec,
                  unackedAlerts = alerts,
                  activeDeviceId = localDeviceId,
                  localVaultCorrupted = identityHealth == LocalIdentityHealth.VAULT_UNAVAILABLE,
                )
              } else {
                AccountGateState.Approved(
                  profile = user,
                  isAdmin = isAdmin,
                  securityState = sec,
                  unackedAlerts = alerts,
                  activeDeviceId = localDeviceId,
                )
              }
            }
            else -> AccountGateState.PendingApproval(profile = user, isAdmin = isAdmin, unackedAlerts = alerts)
          }
        }
      }
    }

  suspend fun signInWithEmail(email: String, password: String): AmKaResult<Unit> {
    val auth = sparkProvider.auth ?: return AmKaResult.Error("Firebase is not configured yet.")
    return try {
      val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
      val user = result.user ?: return AmKaResult.Error("Sign-in returned no user.")
      ensureIdentityAndDeviceBinding(user, firstName = null, lastName = null, username = null, phone = "")
    } catch (e: Exception) {
      val actual = unwrapFirebaseException(e)
      AmKaResult.Error(actual.localizedMessage ?: "Email sign-in failed.", actual)
    }
  }

  suspend fun registerWithEmail(
    firstName: String,
    lastName: String,
    username: String,
    email: String,
    password: String,
    phoneNumber: String,
  ): AmKaResult<Unit> {
    val auth = sparkProvider.auth ?: return AmKaResult.Error("Firebase is not configured yet.")
    val normalizedUsername = UsernamePolicy.normalize(username)
    if (!UsernamePolicy.isValid(normalizedUsername)) {
      return AmKaResult.Error("Username must be 3–20 characters using lowercase letters, numbers, or underscores.")
    }
    return try {
      val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
      val user = result.user ?: return AmKaResult.Error("Account creation returned no user.")
      ensureIdentityAndDeviceBinding(
        user = user,
        firstName = firstName.trim(),
        lastName = lastName.trim(),
        username = normalizedUsername,
        phone = phoneNumber.trim(),
      )
    } catch (e: Exception) {
      val actual = unwrapFirebaseException(e)
      AmKaResult.Error(actual.localizedMessage ?: "Registration failed.", actual)
    }
  }

  suspend fun signInWithGoogle(activityContext: Context): AmKaResult<Unit> {
    val auth = sparkProvider.auth ?: return AmKaResult.Error("Firebase is not configured yet.")
    return when (val outcome = credentialAuthHelper.requestGoogleSignIn(activityContext)) {
      is GoogleSignInOutcome.Cancelled -> AmKaResult.Error("Sign-in cancelled.")
      is GoogleSignInOutcome.Failure -> AmKaResult.Error(outcome.message)
      is GoogleSignInOutcome.Success -> {
        try {
          val authRes = auth.signInWithCredential(outcome.credential).await()
          val user = authRes.user ?: return AmKaResult.Error("Google sign-in returned no user.")
          // Defer new Google accounts to NeedsProfileCompletion so they choose a required username.
          ensureIdentityAndDeviceBinding(user, firstName = null, lastName = null, username = null, phone = "")
        } catch (e: Exception) {
          val actual = unwrapFirebaseException(e)
          AmKaResult.Error(actual.localizedMessage ?: "Google sign-in failed.", actual)
        }
      }
    }
  }

  suspend fun reclaimDeviceForCurrentAccount(): AmKaResult<Unit> {
    val user = sparkProvider.auth?.currentUser ?: return AmKaResult.Error("Not signed in.")
    return ensureIdentityAndDeviceBinding(user, firstName = null, lastName = null, username = null, phone = "")
  }

  suspend fun reinitializeLocalEncryptionKeys(): AmKaResult<Unit> {
    if (gatePort != null) {
      val uid = gatePort.currentUid() ?: return AmKaResult.Error("Not signed in.")
      val localDeviceId = getOrCreateLocalDeviceId(uid)
      val res = gatePort.performIdentityAndDeviceReinitialization(uid, localDeviceId)
      if (res is AmKaResult.Success) {
        notifyLocalIdentityChanged()
      }
      return res
    }
    return reclaimDeviceForCurrentAccount()
  }

  suspend fun checkLocalIdentityHealth(uid: String): LocalIdentityHealth =
    withContext(Dispatchers.IO) {
      val identity =
        runCatching {
          databaseProvider.getDatabaseForUser(uid).signalKeyDao().getIdentity(uid)
        }.getOrElse {
          return@withContext LocalIdentityHealth.VAULT_UNAVAILABLE
        }
      if (
        identity == null ||
          identity.identityKeyPairB64.isBlank() ||
          identity.identityKeyPubB64.isBlank()
      ) {
        LocalIdentityHealth.MISSING_IDENTITY
      } else {
        LocalIdentityHealth.READY
      }
    }

  suspend fun completePendingProfile(
    firstName: String,
    lastName: String,
    username: String,
    phoneNumber: String,
  ): AmKaResult<Unit> {
    val user = sparkProvider.auth?.currentUser ?: return AmKaResult.Error("Not signed in.")
    val normalizedUsername = UsernamePolicy.normalize(username)
    if (!UsernamePolicy.isValid(normalizedUsername)) {
      return AmKaResult.Error("Username must be 3–20 characters using lowercase letters, numbers, or underscores.")
    }
    return ensureIdentityAndDeviceBinding(
      user = user,
      firstName = firstName.trim(),
      lastName = lastName.trim(),
      username = normalizedUsername,
      phone = phoneNumber.trim(),
    )
  }

  suspend fun updateUsername(rawNewUsername: String): AmKaResult<String> {
    val uid = sparkProvider.auth?.currentUser?.uid ?: return AmKaResult.Error("Not signed in.")
    return usernameDirectoryPort.updateUsername(uid, rawNewUsername)
  }

  suspend fun lookupContactByUsername(
    selfUid: String,
    selfUsername: String?,
    rawTargetUsername: String,
  ): ContactLookupOutcome =
    usernameDirectoryPort.lookupApprovedContactByUsername(
      selfUid = selfUid,
      selfUsername = selfUsername,
      rawTargetUsername = rawTargetUsername,
    )

  suspend fun sendPasswordReset(email: String): AmKaResult<Unit> {
    val auth = sparkProvider.auth ?: return AmKaResult.Error("Firebase is not configured yet.")
    return try {
      auth.sendPasswordResetEmail(email.trim()).await()
      AmKaResult.Success(Unit)
    } catch (e: Exception) {
      val actual = unwrapFirebaseException(e)
      AmKaResult.Error(actual.localizedMessage ?: "Unable to send reset email.", actual)
    }
  }

  suspend fun signOut() {
    withContext(NonCancellable) {
      markPresenceOfflineBeforeSignOut()
      runCatching { sparkProvider.auth?.signOut() }
      runCatching { gatePort?.signOut() }
      credentialAuthHelper.clearCredentialState(appContext)
      databaseProvider.closeSession()
    }
  }

  suspend fun resumePendingDeletionIfNeeded() {
    val pendingUid = prefsRepo.preferences.first().pendingDeletionUid ?: return
    deletionCoordinator.resumePendingDeletionIfNeeded(pendingUid)
  }

  suspend fun deleteCurrentAccount(knownPeerUids: List<String>): AmKaResult<Unit> =
    deletionCoordinator.deleteCurrentAccount(knownPeerUids)

  suspend fun acknowledgeSecurityAlert(alertId: String): AmKaResult<Unit> {
    val uid = sparkProvider.auth?.currentUser?.uid ?: return AmKaResult.Error("Not signed in.")
    val db = sparkProvider.firestore ?: return AmKaResult.Error("Firestore unconfigured.")
    return try {
      db.collection("users")
        .document(uid)
        .collection("securityAlerts")
        .document(alertId)
        .update("acknowledged", true)
        .await()
      AmKaResult.Success(Unit)
    } catch (e: Exception) {
      AmKaResult.Error(handleFirestoreError(e, OperationType.UPDATE, "securityAlerts/$alertId", uid), e)
    }
  }

  suspend fun updatePrivacy(hideOnlineStatus: Boolean, hideLastSeen: Boolean): AmKaResult<Unit> {
    val uid = sparkProvider.auth?.currentUser?.uid ?: return AmKaResult.Error("Not signed in.")
    val db = sparkProvider.firestore ?: return AmKaResult.Error("Firestore unconfigured.")
    return try {
      db.collection("users")
        .document(uid)
        .update(
          mapOf(
            "hideOnlineStatus" to hideOnlineStatus,
            "hideLastSeen" to hideLastSeen,
            "lastActivityAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      if (hideOnlineStatus) {
        runCatching { db.collection("presenceOnline").document(uid).delete().await() }
      } else {
        runCatching {
          db.collection("presenceOnline")
            .document(uid)
            .set(mapOf("isOnline" to true, "updatedAt" to FieldValue.serverTimestamp()))
            .await()
        }
      }
      if (hideLastSeen) {
        runCatching { db.collection("presenceLastSeen").document(uid).delete().await() }
      } else {
        runCatching {
          db.collection("presenceLastSeen")
            .document(uid)
            .set(
              mapOf(
                "lastSeenAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        }
      }
      AmKaResult.Success(Unit)
    } catch (e: Exception) {
      AmKaResult.Error(handleFirestoreError(e, OperationType.UPDATE, "users/$uid", uid), e)
    }
  }

  /**
   * Publishes the signed-in user's online/offline status and lastSeen timestamp in strict
   * compliance with `firestore.rules` (/presenceOnline/{uid} and /presenceLastSeen/{uid}) and
   * the user's `hideOnlineStatus` / `hideLastSeen` privacy flags.
   */
  suspend fun setOwnPresence(
    uid: String,
    isOnline: Boolean,
    hideOnlineStatus: Boolean,
    hideLastSeen: Boolean,
  ) {
    val db = sparkProvider.firestore ?: return
    val currentUid = sparkProvider.auth?.currentUser?.uid ?: return
    if (currentUid != uid) return
    withContext(NonCancellable) {
      if (!hideOnlineStatus) {
        runCatching {
          db.collection("presenceOnline")
            .document(uid)
            .set(
              mapOf(
                "isOnline" to isOnline,
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        }.onFailure { e ->
          handleFirestoreError(e, OperationType.WRITE, "presenceOnline/$uid", uid)
        }
      } else {
        runCatching { db.collection("presenceOnline").document(uid).delete().await() }
      }

      if (!hideLastSeen) {
        runCatching {
          db.collection("presenceLastSeen")
            .document(uid)
            .set(
              mapOf(
                "lastSeenAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        }.onFailure { e ->
          handleFirestoreError(e, OperationType.WRITE, "presenceLastSeen/$uid", uid)
        }
      }
    }
  }

  private suspend fun markPresenceOfflineBeforeSignOut() {
    val uid = sparkProvider.auth?.currentUser?.uid ?: return
    val db = sparkProvider.firestore ?: return
    val profile =
      runCatching {
        db.collection("users").document(uid).get().await().toObject(UserProfileDoc::class.java)
      }.getOrNull()
    if (profile != null && profile.status == UserProfileDoc.STATUS_APPROVED) {
      setOwnPresence(
        uid = uid,
        isOnline = false,
        hideOnlineStatus = profile.hideOnlineStatus,
        hideLastSeen = profile.hideLastSeen,
      )
    }
  }

  suspend fun adminUpdateMemberStatus(targetUid: String, newStatus: String): AmKaResult<Unit> {
    val uid = sparkProvider.auth?.currentUser?.uid ?: return AmKaResult.Error("Not signed in.")
    val db = sparkProvider.firestore ?: return AmKaResult.Error("Firestore unconfigured.")
    if (targetUid == uid) {
      return AmKaResult.Error("Admins cannot change their own membership status.")
    }
    return try {
      db.collection("users")
        .document(targetUid)
        .update(
          mapOf(
            "status" to newStatus,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      AmKaResult.Success(Unit)
    } catch (e: Exception) {
      AmKaResult.Error(handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid", uid), e)
    }
  }

  /**
   * Directory listing is strictly restricted to admins (`AdminPanelTab`).
   * Ordinary members NEVER query `/users` list and instead discover peers exclusively by username.
   */
  fun observeDirectoryMembers(currentUid: String, isAdmin: Boolean): Flow<List<UserProfileDoc>> {
    if (!isAdmin) return flowOf(emptyList())
    val db = sparkProvider.firestore ?: return flowOf(emptyList())
    return callbackFlow {
      val listener =
        db.collection("users").addSnapshotListener { snap, error ->
          if (error != null) {
            handleFirestoreError(error, OperationType.LIST, "users", currentUid)
            trySend(emptyList())
            return@addSnapshotListener
          }
          val list =
            snap
              ?.documents
              ?.mapNotNull { it.toObject(UserProfileDoc::class.java) }
              ?.filter { it.status != UserProfileDoc.STATUS_DELETED }
              ?.sortedBy { it.firstName.lowercase() }
              .orEmpty()
          trySend(list)
        }
      awaitClose { listener.remove() }
    }
  }

  /**
   * Observes individual peer profiles (`allow get`), online status, and last seen ONLY for
   * peers already known via local contacts or active local conversations.
   */
  fun observeKnownPeerOverviews(
    currentUid: String,
    peerUids: List<String>,
    fallbackContacts: Map<String, LocalContact>,
  ): Flow<List<FamilyMemberOverview>> {
    val distinctPeers = peerUids.filter { it.isNotBlank() && it != currentUid }.distinct()
    if (distinctPeers.isEmpty()) return flowOf(emptyList())
    val db = sparkProvider.firestore
      ?: return flowOf(
        distinctPeers.mapNotNull { pid ->
          fallbackContacts[pid]?.let { contact ->
            FamilyMemberOverview(
              profile =
                UserProfileDoc(
                  uid = contact.uid,
                  firstName = contact.firstName,
                  lastName = contact.lastName,
                  username = contact.username,
                  photoUrl = contact.photoUrl,
                  status = UserProfileDoc.STATUS_APPROVED,
                )
            )
          }
        }
      )

    val peerFlows =
      distinctPeers.map { peerUid ->
        observeSinglePeerProfile(db, currentUid, peerUid, fallbackContacts[peerUid]).flatMapLatest { profile ->
          if (profile == null || profile.status == UserProfileDoc.STATUS_DELETED) {
            flowOf(null)
          } else {
            combine(
              observePeerPresenceOnline(db, currentUid, profile),
              observePeerLastSeen(db, currentUid, profile),
            ) { onlineState, lastSeenMs ->
              val (rawOnline, onlineUpdatedAtMs) = onlineState
              val isStale =
                rawOnline == true &&
                  onlineUpdatedAtMs != null &&
                  (System.currentTimeMillis() - onlineUpdatedAtMs) > PRESENCE_ONLINE_STALE_MS
              val effectiveOnline =
                if (rawOnline == true && !isStale) true else if (rawOnline != null) false else null
              val effectiveLastSeen =
                when {
                  profile.hideLastSeen -> null
                  lastSeenMs != null -> lastSeenMs
                  isStale -> onlineUpdatedAtMs
                  else -> null
                }
              FamilyMemberOverview(
                profile = profile,
                isOnline = effectiveOnline,
                lastSeenAtMs = effectiveLastSeen,
              )
            }
          }
        }
      }
    return combine(peerFlows) { array -> array.filterNotNull() }
  }

  private fun observeSinglePeerProfile(
    db: FirebaseFirestore,
    currentUid: String,
    peerUid: String,
    fallback: LocalContact?,
  ): Flow<UserProfileDoc?> =
    callbackFlow {
      val fallbackProfile =
        fallback?.let {
          UserProfileDoc(
            uid = it.uid,
            firstName = it.firstName,
            lastName = it.lastName,
            username = it.username,
            photoUrl = it.photoUrl,
            status = UserProfileDoc.STATUS_APPROVED,
          )
        }
      val listener =
        db.collection("users").document(peerUid).addSnapshotListener { snap, error ->
          if (error != null) {
            handleFirestoreError(error, OperationType.GET, "users/$peerUid", currentUid)
            trySend(fallbackProfile)
            return@addSnapshotListener
          }
          val profile = snap?.toObject(UserProfileDoc::class.java) ?: fallbackProfile
          trySend(profile)
        }
      awaitClose { listener.remove() }
    }

  fun observeMemberOverviews(
    currentUid: String,
    approvedMembers: List<UserProfileDoc>,
  ): Flow<List<FamilyMemberOverview>> {
    val db = sparkProvider.firestore
    if (db == null || approvedMembers.isEmpty()) {
      return flowOf(approvedMembers.map { FamilyMemberOverview(profile = it) })
    }
    val memberFlows =
      approvedMembers.map { member ->
        combine(
          observePeerPresenceOnline(db, currentUid, member),
          observePeerLastSeen(db, currentUid, member),
        ) { onlineState, lastSeenMs ->
          val (rawOnline, onlineUpdatedAtMs) = onlineState
          val isStale =
            rawOnline == true &&
              onlineUpdatedAtMs != null &&
              (System.currentTimeMillis() - onlineUpdatedAtMs) > PRESENCE_ONLINE_STALE_MS
          val effectiveOnline = if (rawOnline == true && !isStale) true else if (rawOnline != null) false else null
          val effectiveLastSeen =
            when {
              member.hideLastSeen -> null
              lastSeenMs != null -> lastSeenMs
              isStale -> onlineUpdatedAtMs
              else -> null
            }
          FamilyMemberOverview(
            profile = member,
            isOnline = effectiveOnline,
            lastSeenAtMs = effectiveLastSeen,
          )
        }
      }
    return combine(memberFlows) { array -> array.toList() }
  }

  private fun observePeerPresenceOnline(
    db: FirebaseFirestore,
    currentUid: String,
    member: UserProfileDoc,
  ): Flow<Pair<Boolean?, Long?>> {
    if (member.hideOnlineStatus) return flowOf(null to null)
    return callbackFlow {
      val listener =
        db.collection("presenceOnline")
          .document(member.uid)
          .addSnapshotListener { snap, error ->
            if (error != null) {
              handleFirestoreError(error, OperationType.GET, "presenceOnline/${member.uid}", currentUid)
              trySend(null to null)
              return@addSnapshotListener
            }
            if (snap == null || !snap.exists()) {
              trySend(false to null)
              return@addSnapshotListener
            }
            val isOnline = snap.getBoolean("isOnline") ?: false
            val updatedAtMs =
              snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()
                ?.time
            trySend(isOnline to updatedAtMs)
          }
      awaitClose { listener.remove() }
    }
  }

  private fun observePeerLastSeen(
    db: FirebaseFirestore,
    currentUid: String,
    member: UserProfileDoc,
  ): Flow<Long?> {
    if (member.hideLastSeen) return flowOf(null)
    return callbackFlow {
      val listener =
        db.collection("presenceLastSeen")
          .document(member.uid)
          .addSnapshotListener { snap, error ->
            if (error != null) {
              handleFirestoreError(error, OperationType.GET, "presenceLastSeen/${member.uid}", currentUid)
              trySend(null)
              return@addSnapshotListener
            }
            if (snap == null || !snap.exists()) {
              trySend(null)
              return@addSnapshotListener
            }
            val lastSeenMs =
              snap.getTimestamp("lastSeenAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()
                ?.time
            trySend(lastSeenMs)
          }
      awaitClose { listener.remove() }
    }
  }

  suspend fun fetchMemberOverview(member: UserProfileDoc): FamilyMemberOverview {
    val db = sparkProvider.firestore ?: return FamilyMemberOverview(member)
    val isOnline =
      if (!member.hideOnlineStatus) {
        runCatching {
          val snap = db.collection("presenceOnline").document(member.uid).get().await()
          if (snap.exists()) snap.getBoolean("isOnline") ?: false else false
        }.getOrNull()
      } else null

    val lastSeenMs =
      if (!member.hideLastSeen) {
        runCatching {
          db.collection("presenceLastSeen")
            .document(member.uid)
            .get()
            .await()
            .getTimestamp("lastSeenAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?.toDate()
            ?.time
        }.getOrNull()
      } else null

    return FamilyMemberOverview(profile = member, isOnline = isOnline, lastSeenAtMs = lastSeenMs)
  }

  suspend fun cacheApprovedMembersLocally(uid: String, members: List<FamilyMemberOverview>) {
    val db = runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return
    val entities =
      members.map { overview ->
        MemberEntity(
          uid = overview.profile.uid,
          firstName = overview.profile.firstName,
          lastName = overview.profile.lastName,
          photoUrl = overview.profile.photoUrl,
          status = overview.profile.status,
          hideOnlineStatus = overview.profile.hideOnlineStatus,
          hideLastSeen = overview.profile.hideLastSeen,
          isOnline = overview.isOnline == true,
          lastSeenAtMs = overview.lastSeenAtMs,
          updatedAtMs = System.currentTimeMillis(),
        )
      }
    db.memberDao().upsertMembers(entities)
  }

  suspend fun ensureLocalVaultOpenForUser(uid: String): Boolean =
    runCatching { databaseProvider.getDatabaseForUser(uid).isOpen }.getOrDefault(false)

  fun closeLocalVaultSession() {
    databaseProvider.closeSession()
  }

  /**
   * Best-effort silent refresh of the signed-in user's Google photo URL (Spark-only, no backend).
   * Calls FirebaseAuth.currentUser?.reload(), checks `/users/{uid}`, and updates ONLY the current
   * user's `photoUrl` + `updatedAt` when it differs. Never blocks UI or surfaces errors.
   */
  suspend fun refreshCurrentUserPhotoUrlSilently() {
    val auth = sparkProvider.auth ?: return
    val db = sparkProvider.firestore ?: return
    val user = auth.currentUser ?: return
    runCatching {
      withContext(Dispatchers.IO) {
        user.reload().await()
        val reloadedUser = auth.currentUser ?: return@withContext
        val uid = reloadedUser.uid
        val reloadedPhoto =
          reloadedUser.photoUrl?.toString()?.trim()?.takeIf { it.isNotBlank() }?.take(500)
        val userRef = db.collection("users").document(uid)
        val snap = userRef.get().await()
        val profile = snap.toObject(UserProfileDoc::class.java) ?: return@withContext
        if (profile.status == UserProfileDoc.STATUS_DELETED) return@withContext
        if (profile.deletedAt != null) return@withContext
        val storedPhoto = profile.photoUrl?.trim()?.takeIf { it.isNotBlank() }
        if (reloadedPhoto != storedPhoto) {
          userRef
            .update(
              mapOf(
                "photoUrl" to reloadedPhoto,
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        }
      }
    }
  }

  private suspend fun ensureIdentityAndDeviceBinding(
    user: FirebaseUser,
    firstName: String?,
    lastName: String?,
    username: String?,
    phone: String,
  ): AmKaResult<Unit> {
    val db = sparkProvider.firestore ?: return AmKaResult.Error("Firestore unconfigured.")
    val uid = user.uid

    return try {
      val localDeviceId = getOrCreateLocalDeviceId(uid)
      val secRef = db.collection("securityState").document(uid)
      val userRef = db.collection("users").document(uid)
      val secSnap = secRef.get().await()
      val userSnap = userRef.get().await()

      if (secSnap.exists()) {
        val sec = secSnap.toObject(SecurityStateDoc::class.java)
        if (sec?.accountDeleted == true) {
          return AmKaResult.Error("This account was permanently deleted and cannot be reactivated.")
        }
        val localIdentity =
          runCatching { databaseProvider.getDatabaseForUser(uid).signalKeyDao().getIdentity(uid) }.getOrNull()
        val needsDeviceRotation =
          sec != null && (sec.activeDeviceId != localDeviceId || localIdentity == null)
        if (sec != null && needsDeviceRotation && userSnap.exists()) {
          performDeviceReplacementRotation(db, uid, sec, localDeviceId)
        } else if (sec != null) {
          ensurePrivateInfoCreatedIfMissing(db, user, phone)
        }
        return AmKaResult.Success(Unit)
      }

      if (userSnap.exists()) {
        return AmKaResult.Success(Unit)
      }

      val normalizedUsername = username?.let { UsernamePolicy.normalize(it) }
      if (normalizedUsername == null || !UsernamePolicy.isValid(normalizedUsername)) {
        // New Google sign-in users must complete their profile and choose a username first.
        return AmKaResult.Success(Unit)
      }

      val resolvedFirst = (firstName?.takeIf { it.isNotBlank() } ?: "Family").take(40)
      val resolvedLast = (lastName?.takeIf { it.isNotBlank() } ?: "Member").take(40)
      val bundle = signalIdentityManager.generateIdentityAndPreKeys(keyVersion = 1)
      saveLocalSignalMaterial(uid, localDeviceId, bundle)

      // Batch 1: Atomic registration of users/{uid}, usernames/{username}, securityState/{uid}, deviceBinding, keyBundles/{uid}.
      val batch1 = db.batch()
      val userPayload =
        mutableMapOf<String, Any?>(
          "uid" to uid,
          "firstName" to resolvedFirst,
          "lastName" to resolvedLast,
          "username" to normalizedUsername,
          "status" to UserProfileDoc.STATUS_PENDING,
          "hideOnlineStatus" to false,
          "hideLastSeen" to false,
          "registeredAt" to FieldValue.serverTimestamp(),
          "lastActivityAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      user.photoUrl?.toString()?.take(500)?.takeIf { it.isNotBlank() }?.let {
        userPayload["photoUrl"] = it
      }
      batch1.set(userRef, userPayload)
      batch1.set(
        db.collection("usernames").document(normalizedUsername),
        mapOf("uid" to uid),
      )
      batch1.set(
        secRef,
        mapOf(
          "uid" to uid,
          "bindingSeq" to 1L,
          "keyVersion" to 1L,
          "activeDeviceId" to localDeviceId,
          "accountDeleted" to false,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch1.set(
        userRef.collection("private").document("deviceBinding"),
        mapOf(
          "activeDeviceId" to localDeviceId,
          "deviceLabel" to buildDeviceLabel(),
          "bindingSeq" to 1L,
          "boundAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch1.set(
        db.collection("keyBundles").document(uid),
        mapOf(
          "uid" to uid,
          "deviceId" to localDeviceId,
          "registrationId" to bundle.registrationId,
          "identityKeyPubB64" to bundle.identityKeyPubB64,
          "signedPreKeyId" to bundle.signedPreKeyId,
          "signedPreKeyPubB64" to bundle.signedPreKeyPubB64,
          "signedPreKeySigB64" to bundle.signedPreKeySigB64,
          "kyberPreKeyId" to bundle.kyberPreKeyId,
          "kyberPreKeyPubB64" to bundle.kyberPreKeyPubB64,
          "kyberPreKeySigB64" to bundle.kyberPreKeySigB64,
          "keyVersion" to 1,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch1.commit().await()

      commitPrivateInfoAndPreKeys(db, user, phone, bundle)
      notifyLocalIdentityChanged()
      AmKaResult.Success(Unit)
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED && username != null) {
        AmKaResult.Error("That username is already taken or unavailable. Please choose another.", e)
      } else {
        AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "users/$uid", uid), e)
      }
    }
  }

  private suspend fun ensurePrivateInfoCreatedIfMissing(
    db: FirebaseFirestore,
    user: FirebaseUser,
    phone: String,
  ) {
    val infoRef = db.collection("users").document(user.uid).collection("private").document("info")
    val snap = runCatching { infoRef.get().await() }.getOrNull()
    if (snap != null && !snap.exists()) {
      infoRef.set(
        mapOf(
          "email" to user.email.orEmpty().take(160),
          "phoneNumber" to phone.take(32),
          "phoneVerified" to false,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
    }
  }

  private suspend fun commitPrivateInfoAndPreKeys(
    db: FirebaseFirestore,
    user: FirebaseUser,
    phone: String,
    bundle: GeneratedIdentityBundle,
  ) {
    val uid = user.uid
    val batch2 = db.batch()
    batch2.set(
      db.collection("users").document(uid).collection("private").document("info"),
      mapOf(
        "email" to user.email.orEmpty().take(160),
        "phoneNumber" to phone.take(32),
        "phoneVerified" to false,
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    )
    val otksCol = db.collection("keyBundles").document(uid).collection("oneTimePreKeys")
    bundle.oneTimePreKeys.forEach { otk ->
      batch2.set(
        otksCol.document(otk.keyId.toString()),
        mapOf(
          "keyId" to otk.keyId,
          "keyVersion" to otk.keyVersion,
          "publicKeyB64" to otk.publicKeyB64,
          "status" to "available",
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
    }
    batch2.commit().await()
  }

  private suspend fun performDeviceReplacementRotation(
    db: FirebaseFirestore,
    uid: String,
    sec: SecurityStateDoc,
    newDeviceId: String,
  ) {
    // Generate a fresh distinct deviceId if local signal identity was wiped (e.g., reinstall) so rules accept activeDeviceId != existing().activeDeviceId.
    val effectiveNewDeviceId =
      if (newDeviceId == sec.activeDeviceId) {
        signalIdentityManager.generateDeviceId()
      } else newDeviceId

    val nextSeq = sec.bindingSeq + 1L
    val nextKeyVersion = (sec.keyVersion + 1L).toInt()
    val deviceLabel = buildDeviceLabel()
    val alertId = "alert_$nextSeq"
    val bundle = signalIdentityManager.generateIdentityAndPreKeys(keyVersion = nextKeyVersion)

    // Commit Firestore rotation FIRST so a PERMISSION_DENIED (e.g., stale auth_time > 300s) never leaves
    // local SQLCipher out-of-sync with remote /securityState and /keyBundles.
    val batch1 = db.batch()
    batch1.update(
      db.collection("securityState").document(uid),
      mapOf(
        "uid" to uid,
        "bindingSeq" to nextSeq,
        "keyVersion" to nextKeyVersion.toLong(),
        "activeDeviceId" to effectiveNewDeviceId,
        "previousDeviceId" to sec.activeDeviceId,
        "accountDeleted" to false,
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    )
    batch1.update(
      db.collection("users").document(uid).collection("private").document("deviceBinding"),
      mapOf(
        "activeDeviceId" to effectiveNewDeviceId,
        "deviceLabel" to deviceLabel,
        "bindingSeq" to nextSeq,
        "previousDeviceId" to sec.activeDeviceId,
        "boundAt" to FieldValue.serverTimestamp(),
      ),
    )
    batch1.set(
      db.collection("users").document(uid).collection("securityAlerts").document(alertId),
      mapOf(
        "type" to "new_device_login",
        "bindingSeq" to nextSeq,
        "newDeviceId" to effectiveNewDeviceId,
        "newDeviceLabel" to deviceLabel,
        "acknowledged" to false,
        "createdAt" to FieldValue.serverTimestamp(),
      ),
    )
    batch1.update(
      db.collection("keyBundles").document(uid),
      mapOf(
        "uid" to uid,
        "deviceId" to effectiveNewDeviceId,
        "registrationId" to bundle.registrationId,
        "identityKeyPubB64" to bundle.identityKeyPubB64,
        "signedPreKeyId" to bundle.signedPreKeyId,
        "signedPreKeyPubB64" to bundle.signedPreKeyPubB64,
        "signedPreKeySigB64" to bundle.signedPreKeySigB64,
        "kyberPreKeyId" to bundle.kyberPreKeyId,
        "kyberPreKeyPubB64" to bundle.kyberPreKeyPubB64,
        "kyberPreKeySigB64" to bundle.kyberPreKeySigB64,
        "keyVersion" to nextKeyVersion,
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    )
    batch1.commit().await()

    if (!runCatching { databaseProvider.getDatabaseForUser(uid).isOpen }.getOrDefault(false)) {
      databaseProvider.closeAndWipe(uid)
    }
    if (effectiveNewDeviceId != newDeviceId) {
      prefsRepo.saveDeviceId(uid, effectiveNewDeviceId)
    }
    saveLocalSignalMaterial(uid, effectiveNewDeviceId, bundle)

    val batch2 = db.batch()
    val otksCol = db.collection("keyBundles").document(uid).collection("oneTimePreKeys")
    bundle.oneTimePreKeys.forEach { otk ->
      batch2.set(
        otksCol.document(otk.keyId.toString()),
        mapOf(
          "keyId" to otk.keyId,
          "keyVersion" to otk.keyVersion,
          "publicKeyB64" to otk.publicKeyB64,
          "status" to "available",
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
    }
    batch2.commit().await()

    val dbLocal = databaseProvider.getDatabaseForUser(uid)
    dbLocal.securityEventDao().upsertAll(
      listOf(
        SecurityEventEntity(
          alertId = alertId,
          type = "new_device_login",
          bindingSeq = nextSeq.toInt(),
          newDeviceId = effectiveNewDeviceId,
          newDeviceLabel = deviceLabel,
          acknowledged = false,
          createdAtMs = System.currentTimeMillis(),
        )
      )
    )
    notifyLocalIdentityChanged()
  }

  private suspend fun saveLocalSignalMaterial(
    uid: String,
    deviceId: String,
    bundle: GeneratedIdentityBundle,
  ) {
    val localDb = databaseProvider.getDatabaseForUser(uid)
    val dao = localDb.signalKeyDao()
    dao.upsertIdentity(
      SignalIdentityEntity(
        uid = uid,
        deviceId = deviceId,
        keyVersion = bundle.keyVersion,
        registrationId = bundle.registrationId,
        identityKeyPairB64 = bundle.identityKeyPairB64,
        identityKeyPubB64 = bundle.identityKeyPubB64,
        signedPreKeyId = bundle.signedPreKeyId,
        signedPreKeyRecordB64 = bundle.signedPreKeyRecordB64,
        kyberPreKeyId = bundle.kyberPreKeyId,
        kyberPreKeyRecordB64 = bundle.kyberPreKeyRecordB64,
        createdAtMs = System.currentTimeMillis(),
      )
    )
    dao.upsertPreKeys(
      bundle.oneTimePreKeys.map { otk ->
        SignalPreKeyEntity(
          uid = uid,
          keyVersion = otk.keyVersion,
          keyId = otk.keyId,
          recordB64 = otk.serializedRecordB64,
          isUploaded = true,
        )
      }
    )
    dao.deleteStalePreKeys(uid = uid, minKeyVersion = bundle.keyVersion)
    dao.deleteStaleUsedKyberBaseKeys(uid = uid, minKyberPreKeyId = bundle.kyberPreKeyId)
  }

  private suspend fun getOrCreateLocalDeviceId(uid: String): String {
    val existing = prefsRepo.getDeviceId(uid)
    if (!existing.isNullOrBlank()) return existing
    val created = signalIdentityManager.generateDeviceId()
    prefsRepo.saveDeviceId(uid, created)
    return created
  }

  private fun observeUserDoc(db: FirebaseFirestore, uid: String): Flow<AmKaResult<UserProfileDoc?>> =
    callbackFlow {
      val listener =
        db.collection("users").document(uid).addSnapshotListener { snap, error ->
          if (error != null) {
            trySend(AmKaResult.Error(handleFirestoreError(error, OperationType.GET, "users/$uid", uid), error))
            return@addSnapshotListener
          }
          trySend(AmKaResult.Success(snap?.toObject(UserProfileDoc::class.java)))
        }
      awaitClose { listener.remove() }
    }

  private fun observeSecurityState(db: FirebaseFirestore, uid: String): Flow<AmKaResult<SecurityStateDoc?>> =
    callbackFlow {
      val listener =
        db.collection("securityState").document(uid).addSnapshotListener { snap, error ->
          if (error != null) {
            trySend(AmKaResult.Error(handleFirestoreError(error, OperationType.GET, "securityState/$uid", uid), error))
            return@addSnapshotListener
          }
          trySend(AmKaResult.Success(snap?.toObject(SecurityStateDoc::class.java)))
        }
      awaitClose { listener.remove() }
    }

  private fun observeAdminStatus(db: FirebaseFirestore, uid: String): Flow<Boolean> =
    callbackFlow {
      val listener =
        db.collection("admins").document(uid).addSnapshotListener { snap, _ ->
          trySend(snap?.exists() == true)
        }
      awaitClose { listener.remove() }
    }

  private fun observeUnackedAlerts(db: FirebaseFirestore, uid: String): Flow<List<SecurityAlertDoc>> =
    callbackFlow {
      val listener =
        db.collection("users")
          .document(uid)
          .collection("securityAlerts")
          .whereEqualTo("acknowledged", false)
          .addSnapshotListener { snap, _ ->
            val items =
              snap?.documents?.mapNotNull { doc ->
                doc.toObject(SecurityAlertDoc::class.java)?.copy(id = doc.id)
              }.orEmpty()
            trySend(items)
          }
      awaitClose { listener.remove() }
    }

  private fun splitDisplayName(displayName: String?): Pair<String, String> {
    val parts = displayName?.trim()?.split(Regex("\\s+"))?.filter { it.isNotBlank() }.orEmpty()
    return when (parts.size) {
      0 -> "Family" to "Member"
      1 -> parts[0] to "Member"
      else -> parts.first() to parts.drop(1).joinToString(" ")
    }
  }

  private fun buildDeviceLabel(): String {
    val manufacturer = Build.MANUFACTURER?.trim().orEmpty()
    val model = Build.MODEL?.trim().orEmpty()
    val label = "$manufacturer $model".trim().ifBlank { "Android Device" }
    return label.take(128)
  }

  companion object {
    const val PRESENCE_ONLINE_STALE_MS = 3L * 60L * 1000L
  }
}
```

## app/src/main/java/com/amka/ubayusuf/data/auth/UsernameDirectory.kt
```kotlin
package com.amka.ubayusuf.data.auth

import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.OperationType
import com.amka.ubayusuf.core.firebase.handleFirestoreError
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.Locale
import kotlinx.coroutines.tasks.await

object UsernamePolicy {
  private val USERNAME_REGEX = Regex("^[a-z0-9_]{3,20}$")

  fun normalize(raw: String): String =
    raw.trim().removePrefix("@").lowercase(Locale.ROOT)

  fun isValid(username: String?): Boolean =
    username != null && USERNAME_REGEX.matches(username)
}

sealed interface ContactLookupOutcome {
  data class Found(val profile: UserProfileDoc) : ContactLookupOutcome
  data object NotFound : ContactLookupOutcome
  data object Unapproved : ContactLookupOutcome
  data object BlockedOrUnauthorized : ContactLookupOutcome
  data object SelfNotAllowed : ContactLookupOutcome
  data object OwnUsernameRequired : ContactLookupOutcome
  data object InvalidFormat : ContactLookupOutcome
  data class Error(val message: String) : ContactLookupOutcome
}

interface UsernameDirectoryPort {
  suspend fun updateUsername(uid: String, rawNewUsername: String): AmKaResult<String>
  suspend fun lookupApprovedContactByUsername(
    selfUid: String,
    selfUsername: String?,
    rawTargetUsername: String,
  ): ContactLookupOutcome
}

class FirestoreUsernameDirectoryPort(
  private val firestoreProvider: () -> FirebaseFirestore?,
) : UsernameDirectoryPort {

  override suspend fun updateUsername(uid: String, rawNewUsername: String): AmKaResult<String> {
    val db = firestoreProvider() ?: return AmKaResult.Error("Firestore backend is not configured.")
    val normalized = UsernamePolicy.normalize(rawNewUsername)
    if (!UsernamePolicy.isValid(normalized)) {
      return AmKaResult.Error("Username must be 3–20 characters using lowercase letters, numbers, or underscores.")
    }

    return try {
      val outcome =
        db.runTransaction { tx ->
          val userRef = db.collection("users").document(uid)
          val userSnap = tx.get(userRef)
          if (!userSnap.exists()) {
            return@runTransaction AmKaResult.Error("User profile does not exist yet.")
          }
          val existingUsername =
            userSnap.getString("username")?.let { UsernamePolicy.normalize(it) }?.takeIf { it.isNotBlank() }
          if (existingUsername == normalized) {
            return@runTransaction AmKaResult.Success(normalized)
          }

          val newUsernameRef = db.collection("usernames").document(normalized)
          val newSnap = tx.get(newUsernameRef)
          if (newSnap.exists()) {
            val ownerUid = newSnap.getString("uid")
            if (ownerUid != uid) {
              return@runTransaction AmKaResult.Error("That username is already taken. Please choose another.")
            }
          }

          if (existingUsername != null) {
            tx.delete(db.collection("usernames").document(existingUsername))
          }
          tx.set(newUsernameRef, mapOf("uid" to uid))
          tx.update(
            userRef,
            mapOf(
              "username" to normalized,
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
          AmKaResult.Success(normalized)
        }.await()
      outcome
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
        AmKaResult.Error("That username is already taken or your account is not authorized to claim it.", e)
      } else {
        AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "usernames/$normalized", uid), e)
      }
    }
  }

  override suspend fun lookupApprovedContactByUsername(
    selfUid: String,
    selfUsername: String?,
    rawTargetUsername: String,
  ): ContactLookupOutcome {
    if (!UsernamePolicy.isValid(selfUsername?.let { UsernamePolicy.normalize(it) })) {
      return ContactLookupOutcome.OwnUsernameRequired
    }
    val normalized = UsernamePolicy.normalize(rawTargetUsername)
    if (!UsernamePolicy.isValid(normalized)) {
      return ContactLookupOutcome.InvalidFormat
    }
    if (normalized == UsernamePolicy.normalize(selfUsername.orEmpty())) {
      return ContactLookupOutcome.SelfNotAllowed
    }
    val db = firestoreProvider() ?: return ContactLookupOutcome.Error("Firestore backend is not configured.")

    return try {
      val usernameSnap = db.collection("usernames").document(normalized).get().await()
      if (!usernameSnap.exists()) {
        return ContactLookupOutcome.NotFound
      }
      val targetUid = usernameSnap.getString("uid")?.trim().orEmpty()
      if (targetUid.isBlank()) {
        return ContactLookupOutcome.NotFound
      }
      if (targetUid == selfUid) {
        return ContactLookupOutcome.SelfNotAllowed
      }
      val userSnap = db.collection("users").document(targetUid).get().await()
      val profile = userSnap.toObject(UserProfileDoc::class.java)
        ?: return ContactLookupOutcome.NotFound
      if (profile.status != UserProfileDoc.STATUS_APPROVED) {
        return ContactLookupOutcome.Unapproved
      }
      ContactLookupOutcome.Found(profile.copy(username = profile.username ?: normalized))
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
        ContactLookupOutcome.BlockedOrUnauthorized
      } else {
        ContactLookupOutcome.Error(handleFirestoreError(e, OperationType.GET, "usernames/$normalized", selfUid))
      }
    }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/data/local/AmKaDaos.kt
```kotlin
package com.amka.ubayusuf.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
  @Query("SELECT * FROM members WHERE status = 'approved' ORDER BY firstName ASC")
  fun observeApprovedMembers(): Flow<List<MemberEntity>>

  @Query("SELECT * FROM members WHERE uid = :uid LIMIT 1")
  fun observeMember(uid: String): Flow<MemberEntity?>

  @Query("SELECT * FROM members")
  suspend fun getAllMembersOnce(): List<MemberEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMembers(members: List<MemberEntity>)

  @Query("DELETE FROM members")
  suspend fun clearAll()
}

@Dao
interface ConversationDao {
  @Query("SELECT * FROM conversations ORDER BY lastMessageAtMs DESC")
  fun observeConversations(): Flow<List<ConversationEntity>>

  @Query("SELECT * FROM conversations WHERE conversationId = :conversationId LIMIT 1")
  fun observeConversation(conversationId: String): Flow<ConversationEntity?>

  @Query("SELECT * FROM conversations WHERE conversationId = :conversationId LIMIT 1")
  suspend fun getConversation(conversationId: String): ConversationEntity?

  @Query("SELECT * FROM conversations")
  suspend fun getAllConversationsOnce(): List<ConversationEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(conversation: ConversationEntity)

  @Query(
    "UPDATE conversations SET lastMessagePreview = :preview, lastMessageAtMs = :lastMessageAtMs, unreadCount = :unreadCount WHERE conversationId = :conversationId"
  )
  suspend fun updateConversationSummary(
    conversationId: String,
    preview: String,
    lastMessageAtMs: Long,
    unreadCount: Int,
  )

  @Query("UPDATE conversations SET unreadCount = 0 WHERE conversationId = :conversationId")
  suspend fun markRead(conversationId: String)

  @Query("UPDATE conversations SET peerIdentityChanged = :changed WHERE conversationId = :conversationId")
  suspend fun updateIdentityChanged(conversationId: String, changed: Boolean)

  @Query("UPDATE conversations SET defaultExpiryMs = :expiryMs WHERE conversationId = :conversationId")
  suspend fun updateDefaultExpiry(conversationId: String, expiryMs: Long)

  @Query("DELETE FROM conversations")
  suspend fun clearAll()
}

@Dao
interface MessageDao {
  @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY sentAtMs ASC")
  fun observeMessages(conversationId: String): Flow<List<MessageEntity>>

  @Query("SELECT * FROM messages WHERE messageId = :messageId LIMIT 1")
  suspend fun getMessage(messageId: String): MessageEntity?

  @Query(
    "SELECT * FROM messages WHERE conversationId = :conversationId AND senderUid != :selfUid AND isRead = 0"
  )
  suspend fun getUnreadInboundMessages(conversationId: String, selfUid: String): List<MessageEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(message: MessageEntity)

  @Query("UPDATE messages SET deliveryStatus = :newStatus WHERE messageId = :messageId")
  suspend fun updateDeliveryStatus(messageId: String, newStatus: String)

  @Query("UPDATE messages SET isRead = 1 WHERE conversationId = :conversationId AND isRead = 0")
  suspend fun markConversationMessagesRead(conversationId: String)

  @Query("SELECT * FROM messages WHERE expiresAtMs <= :nowMs")
  suspend fun getExpiredMessages(nowMs: Long): List<MessageEntity>

  @Query(
    "SELECT DISTINCT localMediaPath FROM messages WHERE localMediaPath IS NOT NULL AND localMediaPath != ''"
  )
  suspend fun getAllReferencedMediaPaths(): List<String>

  @Query("SELECT COUNT(*) FROM messages WHERE localMediaPath = :mediaPath")
  suspend fun countMessagesReferencingMedia(mediaPath: String): Int

  @Query(
    "SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY sentAtMs DESC LIMIT 1"
  )
  suspend fun getLatestMessageForConversation(conversationId: String): MessageEntity?

  @Query(
    "SELECT COUNT(*) FROM messages WHERE conversationId = :conversationId AND senderUid != :selfUid AND isRead = 0"
  )
  suspend fun countUnreadInbound(conversationId: String, selfUid: String): Int

  @Query("DELETE FROM messages WHERE expiresAtMs <= :nowMs")
  suspend fun deleteExpired(nowMs: Long): Int

  @Query("DELETE FROM messages")
  suspend fun clearAll()
}

@Dao
interface SignalKeyDao {
  @Query("SELECT * FROM signal_identities WHERE uid = :uid LIMIT 1")
  suspend fun getIdentity(uid: String): SignalIdentityEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertIdentity(identity: SignalIdentityEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPreKeys(preKeys: List<SignalPreKeyEntity>)

  @Query("SELECT * FROM signal_prekeys WHERE uid = :uid AND keyVersion = :keyVersion ORDER BY keyId ASC")
  suspend fun getPreKeys(uid: String, keyVersion: Int): List<SignalPreKeyEntity>

  @Query("SELECT * FROM signal_prekeys WHERE uid = :uid ORDER BY keyVersion DESC, keyId ASC")
  suspend fun getAllPreKeys(uid: String): List<SignalPreKeyEntity>

  @Query("DELETE FROM signal_prekeys WHERE uid = :uid AND keyId = :keyId")
  suspend fun deletePreKeyById(uid: String, keyId: Int)

  @Query("DELETE FROM signal_prekeys WHERE uid = :uid AND keyVersion < :minKeyVersion")
  suspend fun deleteStalePreKeys(uid: String, minKeyVersion: Int)

  @Query("SELECT * FROM signal_kyber_used_base_keys WHERE uid = :uid")
  suspend fun getAllUsedKyberBaseKeys(uid: String): List<SignalKyberBaseKeyEntity>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertUsedKyberBaseKey(entity: SignalKyberBaseKeyEntity)

  @Query("DELETE FROM signal_kyber_used_base_keys WHERE uid = :uid AND kyberPreKeyId < :minKyberPreKeyId")
  suspend fun deleteStaleUsedKyberBaseKeys(uid: String, minKyberPreKeyId: Int)

  @Query("DELETE FROM signal_identities")
  suspend fun clearIdentities()

  @Query("DELETE FROM signal_prekeys")
  suspend fun clearPreKeys()
}

@Dao
interface SignalSessionDao {
  @Query("SELECT * FROM signal_sessions WHERE uid = :uid")
  suspend fun getAllSessions(uid: String): List<SignalSessionEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSession(entity: SignalSessionEntity)

  @Query("DELETE FROM signal_sessions WHERE uid = :uid AND remoteName = :remoteName AND deviceId = :deviceId")
  suspend fun deleteSession(uid: String, remoteName: String, deviceId: Int)

  @Query("DELETE FROM signal_sessions WHERE uid = :uid AND remoteName = :remoteName")
  suspend fun deleteSessionsForName(uid: String, remoteName: String)

  @Query("DELETE FROM signal_sessions")
  suspend fun clearAll()
}

@Dao
interface SignalPeerIdentityDao {
  @Query("SELECT * FROM signal_peer_identities WHERE uid = :uid")
  suspend fun getAllPeerIdentities(uid: String): List<SignalPeerIdentityEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPeerIdentity(entity: SignalPeerIdentityEntity)

  @Query(
    "UPDATE signal_peer_identities SET identityChanged = 0, verified = :verified, updatedAtMs = :updatedAtMs WHERE uid = :uid AND remoteName = :remoteName AND deviceId = :deviceId"
  )
  suspend fun acknowledgeIdentityChange(
    uid: String,
    remoteName: String,
    deviceId: Int,
    verified: Boolean,
    updatedAtMs: Long,
  )

  @Query("DELETE FROM signal_peer_identities")
  suspend fun clearAll()
}

@Dao
interface SignalSenderKeyDao {
  @Query("SELECT * FROM signal_sender_keys WHERE uid = :uid")
  suspend fun getAllSenderKeys(uid: String): List<SignalSenderKeyEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSenderKey(entity: SignalSenderKeyEntity)

  @Query("DELETE FROM signal_sender_keys")
  suspend fun clearAll()
}

@Dao
interface SecurityEventDao {
  @Query("SELECT * FROM security_events ORDER BY bindingSeq DESC")
  fun observeAll(): Flow<List<SecurityEventEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(events: List<SecurityEventEntity>)

  @Query("DELETE FROM security_events")
  suspend fun clearAll()
}

@Dao
interface PendingDeletionDao {
  @Query("SELECT * FROM pending_deletions WHERE uid = :uid LIMIT 1")
  suspend fun getByUid(uid: String): PendingDeletionEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(state: PendingDeletionEntity)

  @Query("DELETE FROM pending_deletions WHERE uid = :uid")
  suspend fun deleteByUid(uid: String)
}

@Dao
interface PendingInboundDao {
  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertIfAbsent(item: PendingInboundEntity): Long

  @Query("SELECT * FROM pending_inbound WHERE messageId = :messageId LIMIT 1")
  suspend fun getById(messageId: String): PendingInboundEntity?

  @Query("SELECT * FROM pending_inbound WHERE recipientUid = :recipientUid ORDER BY receivedAtMs ASC")
  suspend fun getPendingForRecipient(recipientUid: String): List<PendingInboundEntity>

  @Query(
    "UPDATE pending_inbound SET attemptCount = :attemptCount, lastAttemptAtMs = :lastAttemptAtMs WHERE messageId = :messageId"
  )
  suspend fun recordAttempt(messageId: String, attemptCount: Int, lastAttemptAtMs: Long)

  @Query("DELETE FROM pending_inbound WHERE messageId = :messageId")
  suspend fun deleteById(messageId: String): Int

  @Query("DELETE FROM pending_inbound")
  suspend fun clearAll()
}
```

## app/src/main/java/com/amka/ubayusuf/data/local/AmKaDatabase.kt
```kotlin
package com.amka.ubayusuf.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import com.amka.ubayusuf.core.preferences.vaultScopeForUid
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Database(
  entities = [
    MemberEntity::class,
    ConversationEntity::class,
    MessageEntity::class,
    SignalIdentityEntity::class,
    SignalPreKeyEntity::class,
    SignalKyberBaseKeyEntity::class,
    SignalSessionEntity::class,
    SignalPeerIdentityEntity::class,
    SignalSenderKeyEntity::class,
    SecurityEventEntity::class,
    PendingDeletionEntity::class,
    PendingInboundEntity::class,
  ],
  version = 5,
  exportSchema = true,
)
abstract class AmKaDatabase : RoomDatabase() {
  abstract fun memberDao(): MemberDao
  abstract fun conversationDao(): ConversationDao
  abstract fun messageDao(): MessageDao
  abstract fun signalKeyDao(): SignalKeyDao
  abstract fun signalSessionDao(): SignalSessionDao
  abstract fun signalPeerIdentityDao(): SignalPeerIdentityDao
  abstract fun signalSenderKeyDao(): SignalSenderKeyDao
  abstract fun securityEventDao(): SecurityEventDao
  abstract fun pendingDeletionDao(): PendingDeletionDao
  abstract fun pendingInboundDao(): PendingInboundDao
}

val MIGRATION_3_4 = object : Migration(3, 4) {
  override fun migrate(db: SupportSQLiteDatabase) {
    // Baseline no-op migration from v3 to v4 preserving all existing tables and rows.
  }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
  override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS `pending_inbound` (
        `messageId` TEXT NOT NULL,
        `relayDocId` TEXT NOT NULL,
        `senderUid` TEXT NOT NULL,
        `recipientUid` TEXT NOT NULL,
        `conversationId` TEXT NOT NULL,
        `signalMsgType` INTEGER NOT NULL,
        `bodyText` TEXT NOT NULL,
        `sentAtMs` INTEGER NOT NULL,
        `expiresAtEpochMs` INTEGER NOT NULL,
        `expiresInMs` INTEGER NOT NULL,
        `identityChanged` INTEGER NOT NULL,
        `keyVersion` INTEGER NOT NULL,
        `hasAttachment` INTEGER NOT NULL,
        `attachmentFileName` TEXT,
        `attachmentMimeType` TEXT,
        `attachmentSizeBytes` INTEGER NOT NULL,
        `attachmentAesKeyB64` TEXT,
        `attachmentChunkCount` INTEGER NOT NULL,
        `receivedAtMs` INTEGER NOT NULL,
        `attemptCount` INTEGER NOT NULL,
        `lastAttemptAtMs` INTEGER NOT NULL,
        PRIMARY KEY(`messageId`)
      )
      """.trimIndent()
    )
    db.execSQL(
      "CREATE INDEX IF NOT EXISTS `index_pending_inbound_recipientUid_receivedAtMs` ON `pending_inbound` (`recipientUid`, `receivedAtMs`)"
    )
  }
}

/**
 * Provides strictly per-user isolated Room + SQLCipher encrypted vaults.
 *
 * Each authenticated `uid` maps to an isolated DB file (`amka_vault_<scope>.db`), an isolated
 * Android Keystore AES-256-GCM master key, and an isolated 256-bit wrapped SQLCipher passphrase.
 * The in-memory `activePassphrase` is retained ONLY while its DB handle is open (since SQLCipher's
 * `SupportOpenHelperFactory` references the byte array lazily) and is zeroed on `closeSession()`
 * and `closeAndWipe(uid)`.
 */
class AmKaDatabaseProvider(
  private val context: Context,
  private val keyManager: KeystoreVaultKeyManager,
  private val testHelperFactory: SupportSQLiteOpenHelper.Factory? = null,
) {
  private val lock = Any()
  @Volatile private var activeUid: String? = null
  @Volatile private var instance: AmKaDatabase? = null
  @Volatile private var activePassphrase: ByteArray? = null

  suspend fun getDatabaseForUser(uid: String): AmKaDatabase {
    require(uid.isNotBlank()) { "Authenticated UID is required to open encrypted vault." }
    synchronized(lock) {
      if (activeUid == uid && instance?.isOpen == true) {
        return instance!!
      }
      // Close any previous user's open vault before opening the new user's vault.
      closeSessionLocked()
    }

    val passphrase = keyManager.getOrCreateDatabasePassphrase(uid)
    val dbName = dbNameForUid(uid)
    return try {
      val factory =
        testHelperFactory
          ?: run {
            System.loadLibrary("sqlcipher")
            SupportOpenHelperFactory(passphrase)
          }
      synchronized(lock) {
        if (activeUid == uid && instance?.isOpen == true) {
          passphrase.fill(0)
          return@synchronized instance!!
        }
        closeSessionLocked()
        val built =
          Room.databaseBuilder(context.applicationContext, AmKaDatabase::class.java, dbName)
            .openHelperFactory(factory)
            .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
            .build()
        // Trigger immediate SQLite/SQLCipher key verification while passphrase is live.
        built.openHelper.writableDatabase
        activeUid = uid
        instance = built
        activePassphrase = passphrase
        built
      }
    } catch (t: Throwable) {
      passphrase.fill(0)
      throw t
    }
  }

  fun closeSession() {
    synchronized(lock) { closeSessionLocked() }
  }

  suspend fun closeAndWipe(uid: String) {
    synchronized(lock) {
      if (activeUid == uid) {
        closeSessionLocked()
      }
    }
    val appCtx = context.applicationContext
    val dbName = dbNameForUid(uid)
    appCtx.deleteDatabase(dbName)
    appCtx.getDatabasePath("$dbName-wal")?.delete()
    appCtx.getDatabasePath("$dbName-shm")?.delete()
    keyManager.wipeVaultKey(uid)
  }

  private fun closeSessionLocked() {
    runCatching { instance?.close() }
    instance = null
    activeUid = null
    activePassphrase?.fill(0)
    activePassphrase = null
  }

  companion object {
    fun dbNameForUid(uid: String): String = "amka_vault_${vaultScopeForUid(uid)}.db"
  }
}
```

## app/src/main/java/com/amka/ubayusuf/data/local/AmKaEntities.kt
```kotlin
package com.amka.ubayusuf.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class MemberEntity(
  @PrimaryKey val uid: String,
  val firstName: String,
  val lastName: String,
  val photoUrl: String? = null,
  val status: String,
  val hideOnlineStatus: Boolean = false,
  val hideLastSeen: Boolean = false,
  val isOnline: Boolean = false,
  val lastSeenAtMs: Long? = null,
  val isBlocked: Boolean = false,
  val updatedAtMs: Long = 0L,
)

@Entity(tableName = "conversations")
data class ConversationEntity(
  @PrimaryKey val conversationId: String,
  val peerUid: String,
  val peerNameSnapshot: String = "",
  val lastMessagePreview: String = "",
  val lastMessageAtMs: Long = 0L,
  val unreadCount: Int = 0,
  val peerIdentityChanged: Boolean = false,
  val defaultExpiryMs: Long = DEFAULT_EPHEMERAL_MS,
) {
  companion object {
    const val DEFAULT_EPHEMERAL_MS = 7L * 24L * 60L * 60L * 1000L
    const val MAX_SPARK_RELAY_MS = 29L * 24L * 60L * 60L * 1000L
    const val MIN_SPARK_RELAY_MS = 120_000L

    fun canonicalConversationId(uidA: String, uidB: String): String {
      val sorted = listOf(uidA.trim(), uidB.trim()).sorted()
      val candidate = "${sorted[0]}_${sorted[1]}"
      return if (candidate.length <= 128 && candidate.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
        candidate
      } else {
        val digest =
          java.security.MessageDigest.getInstance("SHA-256")
            .digest(candidate.toByteArray(Charsets.UTF_8))
            .take(24)
            .joinToString("") { "%02x".format(it) }
        "dm_$digest"
      }
    }
  }
}

@Entity(
  tableName = "messages",
  indices = [Index(value = ["conversationId", "sentAtMs"]), Index(value = ["expiresAtMs"])],
)
data class MessageEntity(
  @PrimaryKey val messageId: String,
  val conversationId: String,
  val senderUid: String,
  val recipientUid: String,
  val bodyText: String,
  val mediaType: String? = null,
  val localMediaPath: String? = null,
  val deliveryStatus: String,
  val sentAtMs: Long,
  val expiresAtMs: Long,
  val isRead: Boolean = false,
  val signalMsgType: Int = 2,
) {
  companion object {
    const val STATUS_SENDING = "sending"
    const val STATUS_SENT = "sent"
    const val STATUS_DELIVERED = "delivered"
    const val STATUS_READ = "read"
    const val STATUS_FAILED = "failed"
  }
}

@Entity(tableName = "signal_identities")
data class SignalIdentityEntity(
  @PrimaryKey val uid: String,
  val deviceId: String,
  val keyVersion: Int,
  val registrationId: Int,
  val identityKeyPairB64: String,
  val identityKeyPubB64: String,
  val signedPreKeyId: Int,
  val signedPreKeyRecordB64: String,
  val kyberPreKeyId: Int,
  val kyberPreKeyRecordB64: String,
  val createdAtMs: Long,
)

@Entity(
  tableName = "signal_prekeys",
  primaryKeys = ["uid", "keyVersion", "keyId"],
)
data class SignalPreKeyEntity(
  val uid: String,
  val keyVersion: Int,
  val keyId: Int,
  val recordB64: String,
  val isUploaded: Boolean = true,
)

@Entity(
  tableName = "signal_kyber_used_base_keys",
  primaryKeys = ["uid", "kyberPreKeyId", "baseKeyB64"],
)
data class SignalKyberBaseKeyEntity(
  val uid: String,
  val kyberPreKeyId: Int,
  val signedPreKeyId: Int,
  val baseKeyB64: String,
  val usedAtMs: Long,
)

@Entity(
  tableName = "signal_sessions",
  primaryKeys = ["uid", "remoteName", "deviceId"],
)
data class SignalSessionEntity(
  val uid: String,
  val remoteName: String,
  val deviceId: Int,
  val recordB64: String,
  val updatedAtMs: Long,
)

@Entity(
  tableName = "signal_peer_identities",
  primaryKeys = ["uid", "remoteName", "deviceId"],
)
data class SignalPeerIdentityEntity(
  val uid: String,
  val remoteName: String,
  val deviceId: Int,
  val identityKeyB64: String,
  val identityChanged: Boolean = false,
  val verified: Boolean = false,
  val updatedAtMs: Long,
)

@Entity(
  tableName = "signal_sender_keys",
  primaryKeys = ["uid", "remoteName", "deviceId", "distributionId"],
)
data class SignalSenderKeyEntity(
  val uid: String,
  val remoteName: String,
  val deviceId: Int,
  val distributionId: String,
  val recordB64: String,
  val updatedAtMs: Long,
)

@Entity(tableName = "security_events")
data class SecurityEventEntity(
  @PrimaryKey val alertId: String,
  val type: String,
  val bindingSeq: Int,
  val newDeviceId: String,
  val newDeviceLabel: String,
  val acknowledged: Boolean,
  val createdAtMs: Long,
)

@Entity(tableName = "pending_deletions")
data class PendingDeletionEntity(
  @PrimaryKey val uid: String,
  val phase: String,
  val knownPeerUidsCsv: String,
  val startedAtMs: Long,
  val lastError: String? = null,
)

@Entity(
  tableName = "pending_inbound",
  indices = [Index(value = ["recipientUid", "receivedAtMs"])],
)
data class PendingInboundEntity(
  @PrimaryKey val messageId: String,
  val relayDocId: String,
  val senderUid: String,
  val recipientUid: String,
  val conversationId: String,
  val signalMsgType: Int,
  val bodyText: String,
  val sentAtMs: Long,
  val expiresAtEpochMs: Long,
  val expiresInMs: Long,
  val identityChanged: Boolean,
  val keyVersion: Int,
  val hasAttachment: Boolean,
  val attachmentFileName: String? = null,
  val attachmentMimeType: String? = null,
  val attachmentSizeBytes: Long = 0L,
  val attachmentAesKeyB64: String? = null,
  val attachmentChunkCount: Int = 0,
  val receivedAtMs: Long,
  val attemptCount: Int = 0,
  val lastAttemptAtMs: Long = 0L,
)
```

## app/src/main/java/com/amka/ubayusuf/data/messaging/ChatRelayRepository.kt
```kotlin
package com.amka.ubayusuf.data.messaging

import android.util.Base64
import android.util.Log
import androidx.room.withTransaction
import com.amka.ubayusuf.core.crypto.AttachmentCodec
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.crypto.SignalMessagingEngine
import com.amka.ubayusuf.core.crypto.SqlCipherSignalProtocolStore
import com.amka.ubayusuf.core.crypto.WireAttachmentMetadata
import com.amka.ubayusuf.core.crypto.WireMessageEnvelope
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.firebase.OperationType
import com.amka.ubayusuf.core.firebase.handleFirestoreError
import com.amka.ubayusuf.data.local.AmKaDatabase
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.local.PendingInboundEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import com.amka.ubayusuf.data.remote.DeliveryAckDoc
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import com.amka.ubayusuf.data.remote.OneTimePreKeyDoc
import com.amka.ubayusuf.data.remote.PreKeyLeaseDoc
import com.amka.ubayusuf.data.remote.RelayMessageDoc
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.signal.libsignal.protocol.DuplicateMessageException
import org.signal.libsignal.protocol.IdentityKey
import org.signal.libsignal.protocol.UntrustedIdentityException

data class SafetyNumberInfo(
  val formattedNumber: String,
  val identityChanged: Boolean,
  val verified: Boolean,
)

data class InboundRelayItem(
  val docId: String,
  val messageId: String,
  val senderUid: String,
  val recipientUid: String,
  val conversationId: String,
  val senderDeviceId: String,
  val signalMsgType: Int,
  val ciphertext: ByteArray,
  val expiresAtEpochMs: Long,
  val chunkCount: Int = 0,
)

data class InboundAckItem(
  val ackId: String,
  val messageId: String,
  val fromUid: String,
  val toUid: String,
  val ackType: String,
)

data class OutboundRelayUpload(
  val messageId: String,
  val senderUid: String,
  val recipientUid: String,
  val conversationId: String,
  val senderDeviceId: String,
  val signalMsgType: Int,
  val ciphertext: ByteArray,
  val chunkCount: Int,
  val status: String,
  val expiresAtEpochMs: Long,
)

/**
 * Abstraction over Firestore Spark relay operations so production Firestore SDK calls and
 * deterministic end-to-end verification tests exercise identical repository logic.
 */
interface ChatRelayRemotePort {
  val isAvailable: Boolean

  suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc?

  suspend fun fetchAndClaimPeerPreKeyMaterial(selfUid: String, peerUid: String): PeerPreKeyMaterial

  suspend fun uploadRelayMessage(payload: OutboundRelayUpload)

  suspend fun uploadChunkedRelayAttachment(
    payload: OutboundRelayUpload,
    chunks: List<ByteArray>,
  )

  suspend fun downloadRelayChunks(
    recipientUid: String,
    docId: String,
    chunkCount: Int,
  ): List<ByteArray>

  suspend fun deleteRelayMessage(
    recipientUid: String,
    docId: String,
    chunkCount: Int = 0,
  )

  suspend fun sendDeliveryAck(
    senderUid: String,
    fromUid: String,
    messageId: String,
    ackType: String,
  )

  suspend fun deleteDeliveryAck(ownerUid: String, ackId: String)

  suspend fun uploadPreKeyBatch(
    selfUid: String,
    keyVersion: Int,
    batch: List<com.amka.ubayusuf.core.crypto.GeneratedPreKey>,
  )

  fun observeReadyRelayInbox(
    uid: String,
    onItems: (List<InboundRelayItem>) -> Unit,
  ): AutoCloseable

  fun observeDeliveryAcks(
    uid: String,
    onAcks: (List<InboundAckItem>) -> Unit,
  ): AutoCloseable

  suspend fun setTypingState(
    selfUid: String,
    peerUid: String,
    conversationId: String,
    isTyping: Boolean,
  )

  fun observePeerTyping(
    selfUid: String,
    peerUid: String,
    conversationId: String,
  ): Flow<Boolean>
}

class FirestoreChatRelayRemotePort(
  private val sparkProvider: FirebaseSparkProvider,
) : ChatRelayRemotePort {

  override val isAvailable: Boolean
    get() = sparkProvider.firestore != null

  private fun requireDb(): FirebaseFirestore =
    sparkProvider.firestore ?: throw IllegalStateException("Firebase backend is not configured.")

  override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? {
    val db = sparkProvider.firestore ?: return null
    return runCatching {
      db.collection("keyBundles").document(peerUid).get().await().toObject(KeyBundleDoc::class.java)
    }.getOrNull()
  }

  override suspend fun fetchAndClaimPeerPreKeyMaterial(
    selfUid: String,
    peerUid: String,
  ): PeerPreKeyMaterial {
    val db = requireDb()
    val bundleRef = db.collection("keyBundles").document(peerUid)
    val bundle =
      bundleRef.get().await().toObject(KeyBundleDoc::class.java)
        ?: throw IllegalStateException("Peer encryption key bundle is unavailable.")

    var claimedOtkId: Int? = null
    var claimedOtkPubB64: String? = null

    val leaseRef = bundleRef.collection("preKeyLeases").document(selfUid)
    val existingLease =
      runCatching { leaseRef.get().await().toObject(PreKeyLeaseDoc::class.java) }.getOrNull()
    val cooldownElapsed =
      existingLease?.lastClaimedAt?.toDate()?.time?.let { System.currentTimeMillis() - it >= 62_000L } ?: true

    if (cooldownElapsed) {
      // Strictly adheres to firestore.rules limit <= 2 on oneTimePreKeys list queries.
      val availableOtks =
        runCatching {
            bundleRef
              .collection("oneTimePreKeys")
              .whereEqualTo("status", OneTimePreKeyDoc.STATUS_AVAILABLE)
              .whereEqualTo("keyVersion", bundle.keyVersion)
              .limit(2)
              .get()
              .await()
              .documents
          }
          .getOrDefault(emptyList())

      val candidateDoc = availableOtks.firstOrNull()
      if (candidateDoc != null) {
        val claimed =
          runCatching {
            db.runTransaction { tx ->
                val otkSnap = tx.get(candidateDoc.reference)
                if (otkSnap.getString("status") != OneTimePreKeyDoc.STATUS_AVAILABLE) {
                  return@runTransaction null
                }
                val leaseSnap = tx.get(leaseRef)
                val nextSeq = if (leaseSnap.exists()) (leaseSnap.getLong("claimSeq") ?: 0L) + 1L else 1L
                val keyId = (otkSnap.getLong("keyId") ?: return@runTransaction null).toInt()
                val pubB64 = otkSnap.getString("publicKeyB64") ?: return@runTransaction null

                if (leaseSnap.exists()) {
                  tx.update(
                    leaseRef,
                    mapOf(
                      "senderUid" to selfUid,
                      "activePreKeyId" to keyId,
                      "claimSeq" to nextSeq,
                      "lastClaimedAt" to FieldValue.serverTimestamp(),
                    ),
                  )
                } else {
                  tx.set(
                    leaseRef,
                    mapOf(
                      "senderUid" to selfUid,
                      "activePreKeyId" to keyId,
                      "claimSeq" to 1L,
                      "lastClaimedAt" to FieldValue.serverTimestamp(),
                    ),
                  )
                }

                tx.update(
                  candidateDoc.reference,
                  mapOf(
                    "status" to OneTimePreKeyDoc.STATUS_CLAIMED,
                    "claimedByUid" to selfUid,
                    "claimLeaseSeq" to nextSeq,
                    "claimedAt" to FieldValue.serverTimestamp(),
                  ),
                )
                keyId to pubB64
              }
              .await()
          }.getOrNull()

        if (claimed != null) {
          claimedOtkId = claimed.first
          claimedOtkPubB64 = claimed.second
        }
      }
    }

    return PeerPreKeyMaterial(
      peerUid = peerUid,
      registrationId = bundle.registrationId,
      deviceId = SqlCipherSignalProtocolStore.DEFAULT_SIGNAL_DEVICE_ID,
      identityKeyPubB64 = bundle.identityKeyPubB64,
      signedPreKeyId = bundle.signedPreKeyId,
      signedPreKeyPubB64 = bundle.signedPreKeyPubB64,
      signedPreKeySigB64 = bundle.signedPreKeySigB64,
      kyberPreKeyId = bundle.kyberPreKeyId,
      kyberPreKeyPubB64 = bundle.kyberPreKeyPubB64,
      kyberPreKeySigB64 = bundle.kyberPreKeySigB64,
      oneTimePreKeyId = claimedOtkId,
      oneTimePreKeyPubB64 = claimedOtkPubB64,
    )
  }

  override suspend fun uploadRelayMessage(payload: OutboundRelayUpload) {
    val db = requireDb()
    val relayPayload =
      mapOf(
        "messageId" to payload.messageId,
        "senderUid" to payload.senderUid,
        "recipientUid" to payload.recipientUid,
        "conversationId" to payload.conversationId,
        "senderDeviceId" to payload.senderDeviceId,
        "signalMsgType" to payload.signalMsgType,
        "ciphertext" to Blob.fromBytes(payload.ciphertext),
        "chunkCount" to payload.chunkCount,
        "status" to payload.status,
        "sentAt" to FieldValue.serverTimestamp(),
        "expiresAtEpochMs" to payload.expiresAtEpochMs,
      )
    db.collection("relay")
      .document(payload.recipientUid)
      .collection("inbox")
      .document(payload.messageId)
      .set(relayPayload)
      .await()
  }

  override suspend fun uploadChunkedRelayAttachment(
    payload: OutboundRelayUpload,
    chunks: List<ByteArray>,
  ) {
    require(chunks.size == payload.chunkCount && chunks.size in 1..AttachmentCodec.MAX_CHUNKS_PER_MESSAGE) {
      "Invalid attachment chunk count: ${chunks.size}"
    }
    val db = requireDb()
    val msgRef =
      db.collection("relay")
        .document(payload.recipientUid)
        .collection("inbox")
        .document(payload.messageId)

    // Step 1: Create parent manifest in 'uploading' state before creating child chunks.
    msgRef
      .set(
        mapOf(
          "messageId" to payload.messageId,
          "senderUid" to payload.senderUid,
          "recipientUid" to payload.recipientUid,
          "conversationId" to payload.conversationId,
          "senderDeviceId" to payload.senderDeviceId,
          "signalMsgType" to payload.signalMsgType,
          "ciphertext" to Blob.fromBytes(payload.ciphertext),
          "chunkCount" to chunks.size,
          "status" to RelayMessageDoc.STATUS_UPLOADING,
          "sentAt" to FieldValue.serverTimestamp(),
          "expiresAtEpochMs" to payload.expiresAtEpochMs,
        )
      )
      .await()

    var uploadedCount = 0
    try {
      // Step 2: Upload chunks 0..(N-1) under 600KB rule limit.
      for ((idx, chunkBytes) in chunks.withIndex()) {
        msgRef
          .collection("chunks")
          .document(idx.toString())
          .set(
            mapOf(
              "chunkIndex" to idx,
              "senderUid" to payload.senderUid,
              "recipientUid" to payload.recipientUid,
              "data" to Blob.fromBytes(chunkBytes),
              "expiresAtEpochMs" to payload.expiresAtEpochMs,
            )
          )
          .await()
        uploadedCount = idx + 1
      }

      // Step 3: Publish manifest ('uploading' -> 'ready') once all chunks exist.
      msgRef
        .update(
          mapOf(
            "status" to RelayMessageDoc.STATUS_READY,
            "sentAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
    } catch (e: Exception) {
      withContext(NonCancellable) {
        runCatching {
          // Delete uploaded chunks in small batches first so sender rules stay well below the 20-lookup batch cap.
          val chunkIndices = (0 until uploadedCount).toList()
          chunkIndices.chunked(8).forEach { group ->
            val chunkBatch = db.batch()
            group.forEach { idx ->
              chunkBatch.delete(msgRef.collection("chunks").document(idx.toString()))
            }
            chunkBatch.commit().await()
          }
          msgRef.delete().await()
        }
      }
      throw e
    }
  }

  override suspend fun downloadRelayChunks(
    recipientUid: String,
    docId: String,
    chunkCount: Int,
  ): List<ByteArray> {
    val db = requireDb()
    val chunksCol =
      db.collection("relay").document(recipientUid).collection("inbox").document(docId).collection("chunks")
    val out = ArrayList<ByteArray>(chunkCount)
    for (idx in 0 until chunkCount) {
      val snap = chunksCol.document(idx.toString()).get().await()
      val blob = snap.getBlob("data") ?: throw IllegalStateException("Missing attachment chunk #$idx")
      out.add(blob.toBytes())
    }
    return out
  }

  override suspend fun deleteRelayMessage(
    recipientUid: String,
    docId: String,
    chunkCount: Int,
  ) {
    val db = sparkProvider.firestore ?: return
    val msgRef = db.collection("relay").document(recipientUid).collection("inbox").document(docId)
    if (chunkCount <= 0) {
      msgRef.delete().await()
      return
    }
    val batch = db.batch()
    for (idx in 0 until chunkCount.coerceAtMost(AttachmentCodec.MAX_CHUNKS_PER_MESSAGE)) {
      batch.delete(msgRef.collection("chunks").document(idx.toString()))
    }
    batch.delete(msgRef)
    batch.commit().await()
  }

  override suspend fun sendDeliveryAck(
    senderUid: String,
    fromUid: String,
    messageId: String,
    ackType: String,
  ) {
    val db = sparkProvider.firestore ?: return
    val ackId = "${messageId}_${fromUid}_${ackType}"
    db.collection("deliveryAcks")
      .document(senderUid)
      .collection("acks")
      .document(ackId)
      .set(
        mapOf(
          "messageId" to messageId,
          "fromUid" to fromUid,
          "toUid" to senderUid,
          "ackType" to ackType,
          "createdAt" to FieldValue.serverTimestamp(),
        )
      )
      .await()
  }

  override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) {
    val db = sparkProvider.firestore ?: return
    db.collection("deliveryAcks").document(ownerUid).collection("acks").document(ackId).delete().await()
  }

  override suspend fun uploadPreKeyBatch(
    selfUid: String,
    keyVersion: Int,
    batch: List<com.amka.ubayusuf.core.crypto.GeneratedPreKey>,
  ) {
    val db = sparkProvider.firestore ?: return
    val fsBatch = db.batch()
    val otksCol = db.collection("keyBundles").document(selfUid).collection("oneTimePreKeys")
    batch.forEach { otk ->
      fsBatch.set(
        otksCol.document(otk.keyId.toString()),
        mapOf(
          "keyId" to otk.keyId,
          "keyVersion" to otk.keyVersion,
          "publicKeyB64" to otk.publicKeyB64,
          "status" to OneTimePreKeyDoc.STATUS_AVAILABLE,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
    }
    fsBatch.commit().await()
  }

  override fun observeReadyRelayInbox(
    uid: String,
    onItems: (List<InboundRelayItem>) -> Unit,
  ): AutoCloseable {
    val db = sparkProvider.firestore ?: return AutoCloseable {}
    val reg: ListenerRegistration =
      db.collection("relay")
        .document(uid)
        .collection("inbox")
        .whereEqualTo("status", RelayMessageDoc.STATUS_READY)
        .addSnapshotListener { snap, error ->
          if (error != null || snap == null) return@addSnapshotListener
          val items =
            snap.documents.mapNotNull { docSnap ->
              val relayDoc = docSnap.toObject(RelayMessageDoc::class.java) ?: return@mapNotNull null
              val blob = relayDoc.ciphertext ?: return@mapNotNull null
              InboundRelayItem(
                docId = docSnap.id,
                messageId = relayDoc.messageId.ifBlank { docSnap.id },
                senderUid = relayDoc.senderUid,
                recipientUid = relayDoc.recipientUid,
                conversationId = relayDoc.conversationId,
                senderDeviceId = relayDoc.senderDeviceId,
                signalMsgType = relayDoc.signalMsgType,
                ciphertext = blob.toBytes(),
                expiresAtEpochMs = relayDoc.expiresAtEpochMs,
                chunkCount = relayDoc.chunkCount,
              )
            }
          onItems(items)
        }
    return AutoCloseable { reg.remove() }
  }

  override fun observeDeliveryAcks(
    uid: String,
    onAcks: (List<InboundAckItem>) -> Unit,
  ): AutoCloseable {
    val db = sparkProvider.firestore ?: return AutoCloseable {}
    val reg: ListenerRegistration =
      db.collection("deliveryAcks")
        .document(uid)
        .collection("acks")
        .addSnapshotListener { snap, error ->
          if (error != null || snap == null) return@addSnapshotListener
          val items =
            snap.documents.mapNotNull { ackSnap ->
              val ack = ackSnap.toObject(DeliveryAckDoc::class.java) ?: return@mapNotNull null
              InboundAckItem(
                ackId = ackSnap.id,
                messageId = ack.messageId,
                fromUid = ack.fromUid,
                toUid = ack.toUid,
                ackType = ack.ackType,
              )
            }
          onAcks(items)
        }
    return AutoCloseable { reg.remove() }
  }

  override suspend fun setTypingState(
    selfUid: String,
    peerUid: String,
    conversationId: String,
    isTyping: Boolean,
  ) {
    val db = sparkProvider.firestore ?: return
    withContext(NonCancellable) {
      runCatching {
        db.collection("typing")
          .document(conversationId)
          .collection("states")
          .document(selfUid)
          .set(
            mapOf(
              "senderUid" to selfUid,
              "recipientUid" to peerUid,
              "isTyping" to isTyping,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }.onFailure { e ->
        handleFirestoreError(e, OperationType.WRITE, "typing/$conversationId/states/$selfUid", selfUid)
      }
    }
  }

  override fun observePeerTyping(
    selfUid: String,
    peerUid: String,
    conversationId: String,
  ): Flow<Boolean> {
    val db = sparkProvider.firestore ?: return flowOf(false)
    return flow {
      while (currentCoroutineContext().isActive) {
        var shouldRetryAfterPermissionDenied = false
        emitAll(
          callbackFlow {
            val docRef =
              db.collection("typing")
                .document(conversationId)
                .collection("states")
                .document(peerUid)
            val listener =
              docRef.addSnapshotListener { snap, error ->
                if (error != null) {
                  trySend(false)
                  if (error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    // firestore.rules requires resource != null on get; if the peer has never
                    // typed in this conversation yet, re-attach after a short backoff.
                    shouldRetryAfterPermissionDenied = true
                    close()
                  }
                  return@addSnapshotListener
                }
                if (snap == null || !snap.exists()) {
                  trySend(false)
                  return@addSnapshotListener
                }
                val isTyping = snap.getBoolean("isTyping") == true
                val updatedAtMs =
                  snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.toDate()
                    ?.time
                val isFresh =
                  updatedAtMs == null || (System.currentTimeMillis() - updatedAtMs) <= TYPING_STALE_MS
                trySend(isTyping && isFresh)
              }
            awaitClose { listener.remove() }
          }
        )
        if (!shouldRetryAfterPermissionDenied) break
        delay(TYPING_FIRST_DOC_RETRY_MS)
      }
    }
  }

  companion object {
    private const val TYPING_STALE_MS = 12_000L
    private const val TYPING_FIRST_DOC_RETRY_MS = 2_500L
  }
}

class MissingLocalSignalIdentityException :
  IllegalStateException("MISSING_LOCAL_SIGNAL_IDENTITY")

/**
 * Coordinates end-to-end encrypted messaging over Firebase Spark temporary relay + atomic
 * OTK lease transactions, keeping all plaintext and Signal ratchet state strictly inside
 * the local per-user SQLCipher database.
 */
class ChatRelayRepository(
  sparkProvider: FirebaseSparkProvider,
  private val databaseProvider: AmKaDatabaseProvider,
  private val signalIdentityManager: SignalIdentityManager,
  private val signalEngine: SignalMessagingEngine = SignalMessagingEngine(),
  private val remotePort: ChatRelayRemotePort = FirestoreChatRelayRemotePort(sparkProvider),
  private val attachmentStorage: LocalAttachmentStorage? = null,
) {
  private val cryptoMutex = Mutex()
  private val storesByUid = ConcurrentHashMap<String, SqlCipherSignalProtocolStore>()
  private val inFlightInboundIds = ConcurrentHashMap.newKeySet<String>()
  private val inFlightMediaWriteIds = ConcurrentHashMap.newKeySet<String>()
  private val _missingLocalIdentityUid = MutableStateFlow<String?>(null)
  val missingLocalIdentityUid: StateFlow<String?> = _missingLocalIdentityUid.asStateFlow()
  private var syncUid: String? = null
  private var syncScopeJob: Job? = null
  private var relayReg: AutoCloseable? = null
  private var ackReg: AutoCloseable? = null

  fun clearMissingLocalIdentitySignal() {
    _missingLocalIdentityUid.value = null
  }

  fun observeConversations(uid: String?): Flow<List<ConversationEntity>> {
    if (uid.isNullOrBlank()) return flowOf(emptyList())
    return flow {
      val db = runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return@flow
      emitAll(db.conversationDao().observeConversations())
    }
  }

  fun observeConversation(uid: String?, conversationId: String?): Flow<ConversationEntity?> {
    if (uid.isNullOrBlank() || conversationId.isNullOrBlank()) return flowOf(null)
    return flow {
      val db = runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return@flow
      emitAll(db.conversationDao().observeConversation(conversationId))
    }
  }

  fun observeMessages(uid: String?, conversationId: String?): Flow<List<MessageEntity>> {
    if (uid.isNullOrBlank() || conversationId.isNullOrBlank()) return flowOf(emptyList())
    return flow {
      val db = runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return@flow
      emitAll(db.messageDao().observeMessages(conversationId))
    }
  }

  suspend fun setTypingState(
    selfUid: String,
    peerUid: String,
    conversationId: String,
    isTyping: Boolean,
  ) {
    if (!remotePort.isAvailable) return
    runCatching {
      remotePort.setTypingState(
        selfUid = selfUid,
        peerUid = peerUid,
        conversationId = conversationId,
        isTyping = isTyping,
      )
    }
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  fun observePeerTyping(
    selfUid: String?,
    peerUid: String?,
    conversationId: String?,
  ): Flow<Boolean> {
    if (selfUid.isNullOrBlank() || peerUid.isNullOrBlank() || conversationId.isNullOrBlank() || !remotePort.isAvailable) {
      return flowOf(false)
    }
    return remotePort.observePeerTyping(selfUid, peerUid, conversationId)
      .transformLatest { typing ->
        emit(typing)
        if (typing) {
          delay(TYPING_INDICATOR_AUTO_CLEAR_MS)
          emit(false)
        }
      }
      .distinctUntilChanged()
  }

  suspend fun openConversation(
    selfUid: String,
    peerUid: String,
    peerName: String,
  ): String {
    val conversationId = ConversationEntity.canonicalConversationId(selfUid, peerUid)
    val db = databaseProvider.getDatabaseForUser(selfUid)
    cleanupExpiredMessages(selfUid, includeOrphanSweep = false)
    val existing = db.conversationDao().getConversation(conversationId)
    if (existing == null) {
      db.conversationDao().upsert(
        ConversationEntity(
          conversationId = conversationId,
          peerUid = peerUid,
          peerNameSnapshot = peerName,
        )
      )
    } else if (peerName.isNotBlank() && existing.peerNameSnapshot != peerName) {
      db.conversationDao().upsert(existing.copy(peerNameSnapshot = peerName))
    }
    return conversationId
  }

  suspend fun markConversationRead(
    selfUid: String,
    conversationId: String,
  ) {
    val db = runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull() ?: return
    val unread = db.messageDao().getUnreadInboundMessages(conversationId, selfUid)
    db.conversationDao().markRead(conversationId)
    db.messageDao().markConversationMessagesRead(conversationId)

    if (!remotePort.isAvailable) return
    unread.forEach { msg ->
      emitDeliveryAck(
        senderUid = msg.senderUid,
        fromUid = selfUid,
        messageId = msg.messageId,
        ackType = DeliveryAckDoc.ACK_READ,
      )
    }
  }

  suspend fun updateConversationExpiry(
    selfUid: String,
    conversationId: String,
    expiryMs: Long,
  ) {
    val clamped =
      expiryMs.coerceIn(ConversationEntity.MIN_SPARK_RELAY_MS, ConversationEntity.MAX_SPARK_RELAY_MS)
    val db = runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull() ?: return
    db.conversationDao().updateDefaultExpiry(conversationId, clamped)
  }

  suspend fun getSafetyNumberInfo(
    selfUid: String,
    peerUid: String,
  ): SafetyNumberInfo? =
    cryptoMutex.withLock {
      val store = getOrOpenStoreLocked(selfUid) ?: return null
      val peerRecord = store.getPeerIdentityRecord(peerUid) ?: return null
      val remoteIdentity =
        runCatching { IdentityKey(Base64.decode(peerRecord.identityKeyB64, Base64.NO_WRAP)) }.getOrNull()
          ?: return null
      val number =
        signalIdentityManager.computeSafetyNumber(
          localUid = selfUid,
          localIdentityKey = store.identityKeyPair.publicKey,
          remoteUid = peerUid,
          remoteIdentityKey = remoteIdentity,
        )
      SafetyNumberInfo(
        formattedNumber = number,
        identityChanged = peerRecord.identityChanged,
        verified = peerRecord.verified,
      )
    }

  suspend fun verifyOrAcceptPeerIdentity(
    selfUid: String,
    peerUid: String,
    conversationId: String,
    fetchLatestRemoteIfNeeded: Boolean = true,
  ): AmKaResult<Unit> =
    cryptoMutex.withLock {
      val store =
        getOrOpenStoreLocked(selfUid)
          ?: run {
            _missingLocalIdentityUid.value = selfUid
            return@withLock AmKaResult.Error("", MissingLocalSignalIdentityException())
          }
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
          ?: run {
            _missingLocalIdentityUid.value = selfUid
            return@withLock AmKaResult.Error("", MissingLocalSignalIdentityException())
          }

      if (fetchLatestRemoteIfNeeded && remotePort.isAvailable) {
        val bundleDoc = remotePort.fetchPeerKeyBundle(peerUid)
        if (bundleDoc != null && bundleDoc.identityKeyPubB64.isNotBlank()) {
          val remoteIdentity =
            runCatching { IdentityKey(Base64.decode(bundleDoc.identityKeyPubB64, Base64.NO_WRAP)) }
              .getOrNull()
          if (remoteIdentity != null) {
            store.acceptPeerIdentityKey(
              remoteName = peerUid,
              newIdentityKey = remoteIdentity,
              verified = true,
            )
            localDb.conversationDao().updateIdentityChanged(conversationId, false)
            return AmKaResult.Success(Unit)
          }
        }
      }

      store.markPeerIdentityVerified(peerUid, verified = true)
      localDb.conversationDao().updateIdentityChanged(conversationId, false)
      AmKaResult.Success(Unit)
    }

  suspend fun sendEncryptedMessage(
    selfUid: String,
    selfDeviceId: String,
    peerUid: String,
    peerName: String,
    bodyText: String,
    expiryMsOverride: Long? = null,
  ): AmKaResult<Unit> {
    val trimmed = bodyText.trim()
    if (trimmed.isEmpty()) return AmKaResult.Error("Message cannot be empty.")

    if (!remotePort.isAvailable) {
      return AmKaResult.Error("Firebase backend is not configured.")
    }
    val localDb =
      runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
        ?: run {
          _missingLocalIdentityUid.value = selfUid
          return AmKaResult.Error("", MissingLocalSignalIdentityException())
        }
    val conversationId = openConversation(selfUid, peerUid, peerName)
    val conv = localDb.conversationDao().getConversation(conversationId)
    val ttlMs =
      (expiryMsOverride ?: conv?.defaultExpiryMs ?: ConversationEntity.DEFAULT_EPHEMERAL_MS)
        .coerceIn(ConversationEntity.MIN_SPARK_RELAY_MS, ConversationEntity.MAX_SPARK_RELAY_MS)
    val nowMs = System.currentTimeMillis()
    val messageId = UUID.randomUUID().toString()
    val pendingMsg =
      MessageEntity(
        messageId = messageId,
        conversationId = conversationId,
        senderUid = selfUid,
        recipientUid = peerUid,
        bodyText = trimmed,
        deliveryStatus = MessageEntity.STATUS_SENDING,
        sentAtMs = nowMs,
        expiresAtMs = nowMs + ttlMs,
        isRead = true,
      )
    localDb.messageDao().upsert(pendingMsg)

    return try {
      val encrypted =
        cryptoMutex.withLock {
          val store =
            getOrOpenStoreLocked(selfUid)
              ?: throw MissingLocalSignalIdentityException()
          if (!signalEngine.hasSession(store, peerUid)) {
            val peerMaterial = remotePort.fetchAndClaimPeerPreKeyMaterial(selfUid, peerUid)
            signalEngine.establishSession(store, peerMaterial)
          }
          val envelope =
            WireMessageEnvelope(
              msgId = messageId,
              senderUid = selfUid,
              text = trimmed,
              sentAtMs = nowMs,
              expiresInMs = ttlMs,
              keyVersion = store.activeKeyVersion,
            )
          signalEngine.encryptEnvelope(store, peerUid, envelope)
        }

      // Upload ONLY Signal ciphertext bytes + bounded metadata to Spark relay.
      remotePort.uploadRelayMessage(
        OutboundRelayUpload(
          messageId = messageId,
          senderUid = selfUid,
          recipientUid = peerUid,
          conversationId = conversationId,
          senderDeviceId = selfDeviceId,
          signalMsgType = encrypted.signalMsgType,
          ciphertext = encrypted.ciphertext,
          chunkCount = 0,
          status = RelayMessageDoc.STATUS_READY,
          expiresAtEpochMs = nowMs + ttlMs,
        )
      )

      localDb.messageDao().upsert(
        pendingMsg.copy(
          deliveryStatus = MessageEntity.STATUS_SENT,
          signalMsgType = encrypted.signalMsgType,
        )
      )
      val latestConv = localDb.conversationDao().getConversation(conversationId) ?: conv
      if (latestConv != null) {
        localDb.conversationDao().upsert(
          latestConv.copy(
            peerNameSnapshot = peerName.ifBlank { latestConv.peerNameSnapshot },
            lastMessagePreview = trimmed.take(80),
            lastMessageAtMs = nowMs,
          )
        )
      }
      AmKaResult.Success(Unit)
    } catch (e: MissingLocalSignalIdentityException) {
      _missingLocalIdentityUid.value = selfUid
      localDb.messageDao().upsert(pendingMsg.copy(deliveryStatus = MessageEntity.STATUS_FAILED))
      AmKaResult.Error("", e)
    } catch (e: UntrustedIdentityException) {
      localDb.messageDao().upsert(pendingMsg.copy(deliveryStatus = MessageEntity.STATUS_FAILED))
      localDb.conversationDao().updateIdentityChanged(conversationId, true)
      AmKaResult.Error("Peer safety number changed. Confirm the new identity key before sending.", e)
    } catch (e: Exception) {
      localDb.messageDao().upsert(pendingMsg.copy(deliveryStatus = MessageEntity.STATUS_FAILED))
      AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "relay/$peerUid/inbox/$messageId", selfUid), e)
    }
  }

  suspend fun sendEncryptedAttachment(
    selfUid: String,
    selfDeviceId: String,
    peerUid: String,
    peerName: String,
    fileName: String,
    mimeType: String,
    rawBytes: ByteArray,
    captionText: String = "",
    expiryMsOverride: Long? = null,
  ): AmKaResult<Unit> {
    if (rawBytes.isEmpty()) return AmKaResult.Error("Attachment cannot be empty.")
    if (rawBytes.size.toLong() > AttachmentCodec.MAX_ATTACHMENT_BYTES) {
      return AmKaResult.Error("Attachment exceeds the 12 MB encrypted relay limit.")
    }
    if (!remotePort.isAvailable) {
      return AmKaResult.Error("Firebase backend is not configured.")
    }

    val safeName = LocalAttachmentStorage.sanitizeFileName(fileName)
    val safeMime = mimeType.ifBlank { "application/octet-stream" }
    val trimmedCaption = captionText.trim()
    val localDb =
      runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
        ?: run {
          _missingLocalIdentityUid.value = selfUid
          return AmKaResult.Error("", MissingLocalSignalIdentityException())
        }
    val conversationId = openConversation(selfUid, peerUid, peerName)
    val conv = localDb.conversationDao().getConversation(conversationId)
    val ttlMs =
      (expiryMsOverride ?: conv?.defaultExpiryMs ?: ConversationEntity.DEFAULT_EPHEMERAL_MS)
        .coerceIn(ConversationEntity.MIN_SPARK_RELAY_MS, ConversationEntity.MAX_SPARK_RELAY_MS)
    val nowMs = System.currentTimeMillis()
    val messageId = UUID.randomUUID().toString()
    inFlightMediaWriteIds.add(messageId)
    try {
      val savedPath =
        attachmentStorage?.saveAttachmentBytes(
          uid = selfUid,
          messageId = messageId,
          fileName = safeName,
          bytes = rawBytes,
        )

      val pendingMsg =
        MessageEntity(
          messageId = messageId,
          conversationId = conversationId,
          senderUid = selfUid,
          recipientUid = peerUid,
          bodyText = trimmedCaption,
          mediaType = safeMime,
          localMediaPath = savedPath,
          deliveryStatus = MessageEntity.STATUS_SENDING,
          sentAtMs = nowMs,
          expiresAtMs = nowMs + ttlMs,
          isRead = true,
        )
      localDb.messageDao().upsert(pendingMsg)

      return try {
        val chunked = AttachmentCodec.encryptAndChunk(rawBytes)
        val encrypted =
          cryptoMutex.withLock {
            val store =
              getOrOpenStoreLocked(selfUid)
                ?: throw MissingLocalSignalIdentityException()
            if (!signalEngine.hasSession(store, peerUid)) {
              val peerMaterial = remotePort.fetchAndClaimPeerPreKeyMaterial(selfUid, peerUid)
              signalEngine.establishSession(store, peerMaterial)
            }
            val envelope =
              WireMessageEnvelope(
                msgId = messageId,
                senderUid = selfUid,
                text = trimmedCaption,
                sentAtMs = nowMs,
                expiresInMs = ttlMs,
                keyVersion = store.activeKeyVersion,
                attachment =
                  WireAttachmentMetadata(
                    fileName = safeName,
                    mimeType = safeMime,
                    fileSizeBytes = rawBytes.size.toLong(),
                    aesKeyB64 = chunked.aesKeyB64,
                    chunkCount = chunked.chunks.size,
                  ),
              )
            signalEngine.encryptEnvelope(store, peerUid, envelope)
          }

        remotePort.uploadChunkedRelayAttachment(
          payload =
            OutboundRelayUpload(
              messageId = messageId,
              senderUid = selfUid,
              recipientUid = peerUid,
              conversationId = conversationId,
              senderDeviceId = selfDeviceId,
              signalMsgType = encrypted.signalMsgType,
              ciphertext = encrypted.ciphertext,
              chunkCount = chunked.chunks.size,
              status = RelayMessageDoc.STATUS_UPLOADING,
              expiresAtEpochMs = nowMs + ttlMs,
            ),
          chunks = chunked.chunks,
        )

        localDb.messageDao().upsert(
          pendingMsg.copy(
            deliveryStatus = MessageEntity.STATUS_SENT,
            signalMsgType = encrypted.signalMsgType,
          )
        )
        val previewText =
          trimmedCaption.ifBlank {
            attachmentPreviewText(fileName = safeName, mimeType = safeMime)
          }
        val latestConv = localDb.conversationDao().getConversation(conversationId) ?: conv
        if (latestConv != null) {
          localDb.conversationDao().upsert(
            latestConv.copy(
              peerNameSnapshot = peerName.ifBlank { latestConv.peerNameSnapshot },
              lastMessagePreview = previewText.take(80),
              lastMessageAtMs = nowMs,
            )
          )
        }
        AmKaResult.Success(Unit)
      } catch (e: MissingLocalSignalIdentityException) {
        _missingLocalIdentityUid.value = selfUid
        localDb.messageDao().upsert(pendingMsg.copy(deliveryStatus = MessageEntity.STATUS_FAILED))
        AmKaResult.Error("", e)
      } catch (e: UntrustedIdentityException) {
        localDb.messageDao().upsert(pendingMsg.copy(deliveryStatus = MessageEntity.STATUS_FAILED))
        localDb.conversationDao().updateIdentityChanged(conversationId, true)
        AmKaResult.Error("Peer safety number changed. Confirm the new identity key before sending.", e)
      } catch (e: Exception) {
        localDb.messageDao().upsert(pendingMsg.copy(deliveryStatus = MessageEntity.STATUS_FAILED))
        AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "relay/$peerUid/inbox/$messageId", selfUid), e)
      }
    } finally {
      inFlightMediaWriteIds.remove(messageId)
    }
  }

  fun startSyncForUser(uid: String, scope: CoroutineScope) {
    if (syncUid == uid && syncScopeJob?.isActive == true) return
    stopSync()
    syncUid = uid
    val job = Job()
    syncScopeJob = job
    val childScope = CoroutineScope(scope.coroutineContext + job + Dispatchers.IO)

    if (remotePort.isAvailable) {
      relayReg =
        remotePort.observeReadyRelayInbox(uid) { items ->
          if (items.isEmpty()) return@observeReadyRelayInbox
          childScope.launch {
            for (item in items) {
              processInboundRelayItem(uid, item)
            }
          }
        }

      ackReg =
        remotePort.observeDeliveryAcks(uid) { acks ->
          if (acks.isEmpty()) return@observeDeliveryAcks
          childScope.launch {
            processInboundAcks(uid, acks)
          }
        }
    }

    childScope.launch {
      runCatching { cleanupExpiredMessages(uid, includeOrphanSweep = true) }
      if (remotePort.isAvailable) {
        retryPendingInboundItems(uid, respectBackoff = false)
      }
      var tickCount = 0
      while (true) {
        delay(PENDING_RETRY_POLL_INTERVAL_MS)
        tickCount++
        val runOrphanSweep = tickCount % ORPHAN_SWEEP_EVERY_N_TICKS == 0
        runCatching { cleanupExpiredMessages(uid, includeOrphanSweep = runOrphanSweep) }
        if (remotePort.isAvailable) {
          retryPendingInboundItems(uid, respectBackoff = true)
        }
      }
    }
  }

  suspend fun cleanupExpiredMessages(
    uid: String,
    nowMs: Long = System.currentTimeMillis(),
    includeOrphanSweep: Boolean = false,
  ): Int =
    withContext(Dispatchers.IO) {
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return@withContext 0
      val expiredMessages = localDb.messageDao().getExpiredMessages(nowMs)
      val candidateMediaPaths =
        expiredMessages.mapNotNull { it.localMediaPath?.takeIf(String::isNotBlank) }.distinct()
      val expiredConversationIds = expiredMessages.map { it.conversationId }.distinct()

      val deletedCount =
        localDb.withTransaction {
          val deleted =
            if (expiredMessages.isNotEmpty()) {
              localDb.messageDao().deleteExpired(nowMs)
            } else {
              0
            }

          val candidateConversationIds =
            if (deleted > 0 || includeOrphanSweep) {
              val stalePreviewConvIds =
                localDb.conversationDao()
                  .getAllConversationsOnce()
                  .filter {
                    it.lastMessagePreview.isNotBlank() || it.lastMessageAtMs > 0L || it.unreadCount > 0
                  }
                  .map { it.conversationId }
              (expiredConversationIds + stalePreviewConvIds).distinct()
            } else {
              expiredConversationIds
            }

          for (convId in candidateConversationIds) {
            val conv = localDb.conversationDao().getConversation(convId) ?: continue
            val latestRemaining = localDb.messageDao().getLatestMessageForConversation(convId)
            if (latestRemaining == null) {
              if (conv.lastMessagePreview.isNotBlank() || conv.lastMessageAtMs != 0L || conv.unreadCount != 0) {
                localDb.conversationDao().updateConversationSummary(
                  conversationId = convId,
                  preview = "",
                  lastMessageAtMs = 0L,
                  unreadCount = 0,
                )
              }
            } else {
              val refreshedPreview = previewForMessage(latestRemaining)
              val refreshedUnread = localDb.messageDao().countUnreadInbound(convId, uid)
              if (
                conv.lastMessagePreview != refreshedPreview ||
                  conv.lastMessageAtMs != latestRemaining.sentAtMs ||
                  conv.unreadCount != refreshedUnread
              ) {
                localDb.conversationDao().updateConversationSummary(
                  conversationId = convId,
                  preview = refreshedPreview,
                  lastMessageAtMs = latestRemaining.sentAtMs,
                  unreadCount = refreshedUnread,
                )
              }
            }
          }
          deleted
        }

      if (attachmentStorage != null && candidateMediaPaths.isNotEmpty()) {
        for (mediaPath in candidateMediaPaths) {
          val stillReferenced = localDb.messageDao().countMessagesReferencingMedia(mediaPath) > 0
          if (!stillReferenced) {
            val deletedFile = attachmentStorage.deleteUserAttachmentFile(uid, mediaPath)
            if (!deletedFile) {
              Log.w("AmKaRelay", "Deferred attachment file deletion for expired message")
            }
          }
        }
      }

      if (includeOrphanSweep && attachmentStorage != null) {
        runCatching {
          val referencedPaths = localDb.messageDao().getAllReferencedMediaPaths().toSet()
          val protectedPendingIds =
            localDb.pendingInboundDao().getPendingForRecipient(uid).map { it.messageId }.toSet() +
              inFlightMediaWriteIds.toSet()
          attachmentStorage.cleanupOrphanedMediaFiles(
            uid = uid,
            referencedFilePaths = referencedPaths,
            protectedMessageIds = protectedPendingIds,
          )
        }
      }

      deletedCount
    }

  suspend fun retryPendingInboundNow(uid: String) {
    retryPendingInboundItems(uid, respectBackoff = false)
  }

  private suspend fun retryPendingInboundItems(
    uid: String,
    respectBackoff: Boolean,
  ) {
    if (!remotePort.isAvailable) return
    val localDb = runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return
    val pendingList =
      runCatching { localDb.pendingInboundDao().getPendingForRecipient(uid) }
        .getOrDefault(emptyList())
    val nowMs = System.currentTimeMillis()
    for (pending in pendingList) {
      if (respectBackoff) {
        if (pending.attemptCount >= MAX_AUTOMATIC_RETRY_ATTEMPTS) continue
        if (pending.attemptCount > 0 && pending.lastAttemptAtMs > 0L) {
          val backoffMs = retryBackoffMsForAttempt(pending.attemptCount)
          if (nowMs - pending.lastAttemptAtMs < backoffMs) continue
        }
      }
      if (!inFlightInboundIds.add(pending.messageId)) continue
      try {
        finalizePendingInboundItem(selfUid = uid, localDb = localDb, pending = pending)
      } finally {
        inFlightInboundIds.remove(pending.messageId)
      }
    }
  }

  suspend fun processInboundRelayItem(
    selfUid: String,
    item: InboundRelayItem,
  ) {
    val senderUid = item.senderUid
    val messageId = item.messageId.ifBlank { item.docId }
    if (!inFlightInboundIds.add(messageId)) return
    try {
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
          ?: run {
            _missingLocalIdentityUid.value = selfUid
            return
          }

      // Idempotency guard if duplicate snapshot arrives after local persistence when relay delete was interrupted.
      if (localDb.messageDao().getMessage(messageId) != null) {
        localDb.pendingInboundDao().deleteById(messageId)
        runCatching { remotePort.deleteRelayMessage(selfUid, item.docId, item.chunkCount) }
        return
      }

      // If already decrypted and staged in encrypted Room, complete delivery without re-decrypting.
      val alreadyPending = localDb.pendingInboundDao().getById(messageId)
      if (alreadyPending != null) {
        finalizePendingInboundItem(
          selfUid = selfUid,
          localDb = localDb,
          pending = alreadyPending,
          relayDocIdOverride = item.docId,
        )
        return
      }

      val stagedPending: PendingInboundEntity? =
        cryptoMutex.withLock {
          // Re-check inside crypto lock before consuming ratchet state.
          localDb.pendingInboundDao().getById(messageId)?.let { return@withLock it }
          if (localDb.messageDao().getMessage(messageId) != null) {
            runCatching { remotePort.deleteRelayMessage(selfUid, item.docId, item.chunkCount) }
            return@withLock null
          }

          val store =
            getOrOpenStoreLocked(selfUid)
              ?: run {
                _missingLocalIdentityUid.value = selfUid
                return@withLock null
              }

          val decrypted =
            try {
              signalEngine.decryptEnvelope(
                store = store,
                senderUid = senderUid,
                signalMsgType = item.signalMsgType,
                ciphertext = item.ciphertext,
              )
            } catch (_: DuplicateMessageException) {
              val pendingOnDup = localDb.pendingInboundDao().getById(messageId)
              if (pendingOnDup != null) {
                return@withLock pendingOnDup
              }
              // Only delete relay doc if pending_inbound has nothing awaiting completion.
              runCatching { remotePort.deleteRelayMessage(selfUid, item.docId, item.chunkCount) }
              return@withLock null
            } catch (e: Exception) {
              Log.w("AmKaRelay", "Failed decrypting inbound relay message $messageId: ${e.message}")
              return@withLock null
            }

          val env = decrypted.envelope
          if (env.senderUid != senderUid) {
            Log.w("AmKaRelay", "Rejected envelope sender mismatch: ${env.senderUid} != $senderUid")
            return@withLock null
          }

          val attachmentMeta = env.attachment
          if (attachmentMeta != null) {
            if (
              attachmentMeta.chunkCount !in 1..AttachmentCodec.MAX_CHUNKS_PER_MESSAGE ||
                item.chunkCount != attachmentMeta.chunkCount ||
                attachmentMeta.aesKeyB64.isBlank() ||
                attachmentMeta.fileName.isBlank()
            ) {
              Log.w(
                "AmKaRelay",
                "Rejected invalid attachment metadata for $messageId: chunkCount=${item.chunkCount}"
              )
              return@withLock null
            }
          }

          val nowMs = System.currentTimeMillis()
          val conversationId = ConversationEntity.canonicalConversationId(selfUid, senderUid)
          val pending =
            PendingInboundEntity(
              messageId = messageId,
              relayDocId = item.docId,
              senderUid = senderUid,
              recipientUid = selfUid,
              conversationId = conversationId,
              signalMsgType = item.signalMsgType,
              bodyText = env.text,
              sentAtMs = env.sentAtMs,
              expiresAtEpochMs = item.expiresAtEpochMs,
              expiresInMs = env.expiresInMs,
              identityChanged = decrypted.identityChanged,
              keyVersion = env.keyVersion,
              hasAttachment = attachmentMeta != null,
              attachmentFileName = attachmentMeta?.fileName,
              attachmentMimeType = attachmentMeta?.mimeType?.ifBlank { "application/octet-stream" },
              attachmentSizeBytes = attachmentMeta?.fileSizeBytes ?: 0L,
              attachmentAesKeyB64 = attachmentMeta?.aesKeyB64,
              attachmentChunkCount = attachmentMeta?.chunkCount ?: 0,
              receivedAtMs = nowMs,
              attemptCount = 0,
              lastAttemptAtMs = 0L,
            )

          // Persist decrypted payload atomically into SQLCipher Room before any chunk download or prekey network I/O.
          localDb.pendingInboundDao().insertIfAbsent(pending)
          runCatching { replenishPreKeysIfLowLocked(selfUid, store) }
          localDb.pendingInboundDao().getById(messageId) ?: pending
        }

      if (stagedPending != null) {
        finalizePendingInboundItem(
          selfUid = selfUid,
          localDb = localDb,
          pending = stagedPending,
          relayDocIdOverride = item.docId,
        )
      }
    } finally {
      inFlightInboundIds.remove(messageId)
    }
  }

  private suspend fun finalizePendingInboundItem(
    selfUid: String,
    localDb: AmKaDatabase,
    pending: PendingInboundEntity,
    relayDocIdOverride: String? = null,
  ): Boolean {
    val messageId = pending.messageId
    val relayDocId = relayDocIdOverride ?: pending.relayDocId

    if (localDb.messageDao().getMessage(messageId) != null) {
      localDb.pendingInboundDao().deleteById(messageId)
      runCatching { remotePort.deleteRelayMessage(selfUid, relayDocId, pending.attachmentChunkCount) }
      return true
    }

    var mediaType: String? = null
    var localMediaPath: String? = null
    if (pending.hasAttachment) {
      val chunkCount = pending.attachmentChunkCount
      val aesKeyB64 = pending.attachmentAesKeyB64
      val fileName = pending.attachmentFileName
      val safeMime =
        pending.attachmentMimeType?.ifBlank { "application/octet-stream" } ?: "application/octet-stream"

      if (chunkCount !in 1..AttachmentCodec.MAX_CHUNKS_PER_MESSAGE || aesKeyB64.isNullOrBlank() || fileName.isNullOrBlank()) {
        Log.w("AmKaRelay", "Discarded malformed pending inbound attachment $messageId")
        localDb.pendingInboundDao().deleteById(messageId)
        return false
      }

      val plainAttachmentBytes =
        try {
          val chunks = remotePort.downloadRelayChunks(selfUid, relayDocId, chunkCount)
          if (chunks.size != chunkCount) {
            throw IllegalStateException("Incomplete chunk download for $messageId")
          }
          AttachmentCodec.reassembleAndDecrypt(chunks, aesKeyB64)
        } catch (_: Exception) {
          Log.w("AmKaRelay", "Deferred attachment download/decrypt for pending message $messageId")
          localDb.pendingInboundDao().recordAttempt(
            messageId = messageId,
            attemptCount = pending.attemptCount + 1,
            lastAttemptAtMs = System.currentTimeMillis(),
          )
          return false
        }

      if (plainAttachmentBytes.size.toLong() > AttachmentCodec.MAX_ATTACHMENT_BYTES) {
        Log.w("AmKaRelay", "Rejected oversized pending attachment $messageId: ${plainAttachmentBytes.size}")
        localDb.pendingInboundDao().deleteById(messageId)
        return false
      }

      mediaType = safeMime
      localMediaPath =
        try {
          attachmentStorage?.saveAttachmentBytes(
            uid = selfUid,
            messageId = messageId,
            fileName = fileName,
            bytes = plainAttachmentBytes,
          )
        } catch (_: Exception) {
          Log.w("AmKaRelay", "Deferred local attachment save for pending message $messageId")
          localDb.pendingInboundDao().recordAttempt(
            messageId = messageId,
            attemptCount = pending.attemptCount + 1,
            lastAttemptAtMs = System.currentTimeMillis(),
          )
          return false
        }
    }

    val nowMs = System.currentTimeMillis()
    val conversationId = pending.conversationId
    val expiresAtMs =
      if (pending.expiresAtEpochMs > nowMs) pending.expiresAtEpochMs
      else nowMs + pending.expiresInMs.coerceIn(ConversationEntity.MIN_SPARK_RELAY_MS, ConversationEntity.MAX_SPARK_RELAY_MS)
    val previewText =
      pending.bodyText.ifBlank {
        if (pending.hasAttachment) {
          attachmentPreviewText(
            fileName = pending.attachmentFileName.orEmpty(),
            mimeType = mediaType ?: "application/octet-stream",
          )
        } else {
          pending.bodyText
        }
      }

    localDb.withTransaction {
      if (localDb.messageDao().getMessage(messageId) == null) {
        val existingConv = localDb.conversationDao().getConversation(conversationId)
        val peerName =
          existingConv?.peerNameSnapshot?.ifBlank { null }
            ?: localDb.memberDao().getAllMembersOnce().firstOrNull { it.uid == pending.senderUid }
              ?.let { "${it.firstName} ${it.lastName}".trim() }
            ?: pending.senderUid

        localDb.messageDao().upsert(
          MessageEntity(
            messageId = messageId,
            conversationId = conversationId,
            senderUid = pending.senderUid,
            recipientUid = selfUid,
            bodyText = pending.bodyText,
            mediaType = mediaType,
            localMediaPath = localMediaPath,
            deliveryStatus = MessageEntity.STATUS_DELIVERED,
            sentAtMs = pending.sentAtMs,
            expiresAtMs = expiresAtMs,
            isRead = false,
            signalMsgType = pending.signalMsgType,
          )
        )

        val unread = (existingConv?.unreadCount ?: 0) + 1
        localDb.conversationDao().upsert(
          ConversationEntity(
            conversationId = conversationId,
            peerUid = pending.senderUid,
            peerNameSnapshot = peerName,
            lastMessagePreview = previewText.take(80),
            lastMessageAtMs = pending.sentAtMs,
            unreadCount = unread,
            peerIdentityChanged = (existingConv?.peerIdentityChanged == true) || pending.identityChanged,
            defaultExpiryMs = existingConv?.defaultExpiryMs ?: ConversationEntity.DEFAULT_EPHEMERAL_MS,
          )
        )
      }
      localDb.pendingInboundDao().deleteById(messageId)
    }

    emitDeliveryAck(
      senderUid = pending.senderUid,
      fromUid = selfUid,
      messageId = messageId,
      ackType = DeliveryAckDoc.ACK_DELIVERED,
    )
    runCatching {
      remotePort.deleteRelayMessage(selfUid, relayDocId, pending.attachmentChunkCount)
    }
    return true
  }

  suspend fun processInboundAcks(
    selfUid: String,
    acks: List<InboundAckItem>,
  ) {
    val localDb = runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull() ?: return
    for (ack in acks) {
      val existing = localDb.messageDao().getMessage(ack.messageId)
      if (existing != null) {
        val targetStatus =
          when (ack.ackType) {
            DeliveryAckDoc.ACK_READ -> MessageEntity.STATUS_READ
            DeliveryAckDoc.ACK_DELIVERED ->
              if (existing.deliveryStatus == MessageEntity.STATUS_READ) {
                MessageEntity.STATUS_READ
              } else {
                MessageEntity.STATUS_DELIVERED
              }
            else -> existing.deliveryStatus
          }
        localDb.messageDao().updateDeliveryStatus(ack.messageId, targetStatus)
      }
      runCatching { remotePort.deleteDeliveryAck(selfUid, ack.ackId) }
    }
  }

  fun stopSync() {
    runCatching { relayReg?.close() }
    relayReg = null
    runCatching { ackReg?.close() }
    ackReg = null
    syncScopeJob?.cancel()
    syncScopeJob = null
    syncUid = null
    storesByUid.clear()
    inFlightInboundIds.clear()
  }

  private suspend fun replenishPreKeysIfLowLocked(
    selfUid: String,
    store: SqlCipherSignalProtocolStore,
  ) {
    if (store.remainingPreKeyCount() >= OTK_REPLENISH_THRESHOLD) return
    val keyVersion = store.activeKeyVersion
    val localDb = databaseProvider.getDatabaseForUser(selfUid)
    val existingMaxId = localDb.signalKeyDao().getAllPreKeys(selfUid).maxOfOrNull { it.keyId } ?: (keyVersion * 100_000)
    val batch =
      signalIdentityManager.generatePreKeyBatch(
        keyVersion = keyVersion,
        startId = existingMaxId + 1,
        count = SignalIdentityManager.DEFAULT_OTK_BATCH_SIZE,
      )
    localDb.signalKeyDao().upsertPreKeys(
      batch.map { otk ->
        SignalPreKeyEntity(
          uid = selfUid,
          keyVersion = keyVersion,
          keyId = otk.keyId,
          recordB64 = otk.serializedRecordB64,
          isUploaded = true,
        )
      }
    )
    batch.forEach { otk ->
      val record = org.signal.libsignal.protocol.state.PreKeyRecord(Base64.decode(otk.serializedRecordB64, Base64.NO_WRAP))
      store.storePreKey(otk.keyId, record)
    }
    runCatching { remotePort.uploadPreKeyBatch(selfUid, keyVersion, batch) }
  }

  private suspend fun emitDeliveryAck(
    senderUid: String,
    fromUid: String,
    messageId: String,
    ackType: String,
  ) {
    if (senderUid == fromUid) return
    runCatching {
      remotePort.sendDeliveryAck(
        senderUid = senderUid,
        fromUid = fromUid,
        messageId = messageId,
        ackType = ackType,
      )
    }
  }

  fun invalidateCachedStore(uid: String) {
    storesByUid.remove(uid)
  }

  private suspend fun getOrOpenStoreLocked(uid: String): SqlCipherSignalProtocolStore? =
    withContext(Dispatchers.IO) {
      val db = runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return@withContext null
      val currentVersion = db.signalKeyDao().getIdentity(uid)?.keyVersion
      val cached = storesByUid[uid]
      if (cached != null && currentVersion != null && cached.activeKeyVersion == currentVersion && db.isOpen) {
        return@withContext cached
      }
      val opened = SqlCipherSignalProtocolStore.openForUser(uid, databaseProvider) ?: return@withContext null
      storesByUid[uid] = opened
      opened
    }

  private fun previewForMessage(msg: MessageEntity): String {
    val trimmed = msg.bodyText.trim()
    if (trimmed.isNotEmpty()) return trimmed.take(80)
    val mime = msg.mediaType?.takeIf { it.isNotBlank() } ?: return ""
    val fileName = msg.localMediaPath?.let { java.io.File(it).name }?.takeIf { it.isNotBlank() }
    return if (fileName != null) {
      attachmentPreviewText(fileName, mime).take(80)
    } else if (mime.startsWith("image/", ignoreCase = true)) {
      "📷 Photo"
    } else {
      "📎 Attachment"
    }
  }

  private fun attachmentPreviewText(
    fileName: String,
    mimeType: String,
  ): String =
    if (mimeType.startsWith("image/", ignoreCase = true)) {
      "📷 $fileName"
    } else {
      "📎 $fileName"
    }

  companion object {
    private const val OTK_REPLENISH_THRESHOLD = 4
    private const val TYPING_INDICATOR_AUTO_CLEAR_MS = 12_000L
    private const val PENDING_RETRY_POLL_INTERVAL_MS = 10_000L
    private const val ORPHAN_SWEEP_EVERY_N_TICKS = 6
    private const val BASE_RETRY_BACKOFF_MS = 2_000L
    private const val MAX_RETRY_BACKOFF_MS = 60_000L
    private const val MAX_AUTOMATIC_RETRY_ATTEMPTS = 12

    internal fun retryBackoffMsForAttempt(attemptCount: Int): Long {
      if (attemptCount <= 0) return 0L
      val exponent = (attemptCount - 1).coerceAtMost(5)
      return minOf(MAX_RETRY_BACKOFF_MS, BASE_RETRY_BACKOFF_MS shl exponent)
    }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/data/messaging/LocalAttachmentStorage.kt
```kotlin
package com.amka.ubayusuf.data.messaging

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.amka.ubayusuf.core.crypto.AttachmentCodec
import com.amka.ubayusuf.core.preferences.vaultScopeForUid
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LoadedAttachmentFile(
  val uriString: String,
  val fileName: String,
  val mimeType: String,
  val sizeBytes: Long,
  val isImage: Boolean,
  val bytes: ByteArray,
) {
  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (other !is LoadedAttachmentFile) return false
    return uriString == other.uriString &&
      fileName == other.fileName &&
      mimeType == other.mimeType &&
      sizeBytes == other.sizeBytes &&
      isImage == other.isImage &&
      bytes.contentEquals(other.bytes)
  }

  override fun hashCode(): Int {
    var result = uriString.hashCode()
    result = 31 * result + fileName.hashCode()
    result = 31 * result + mimeType.hashCode()
    result = 31 * result + sizeBytes.hashCode()
    result = 31 * result + isImage.hashCode()
    result = 31 * result + bytes.contentHashCode()
    return result
  }
}

sealed class AttachmentReadOutcome {
  data class Success(val file: LoadedAttachmentFile) : AttachmentReadOutcome()
  data object TooLarge : AttachmentReadOutcome()
  data object EmptyOrUnreadable : AttachmentReadOutcome()
}

data class CompressedImagePayload(
  val bytes: ByteArray,
  val mimeType: String,
  val fileName: String,
  val wasCompressed: Boolean,
)

object ImageAttachmentCompressor {
  const val MAX_DIMENSION_PX: Int = 2048
  const val JPEG_QUALITY: Int = 85

  fun compressPickedImageIfBeneficial(
    rawBytes: ByteArray,
    originalMimeType: String,
    originalFileName: String,
  ): CompressedImagePayload {
    if (rawBytes.isEmpty()) {
      return CompressedImagePayload(rawBytes, originalMimeType, originalFileName, wasCompressed = false)
    }
    val bounds =
      android.graphics.BitmapFactory.Options().apply {
        inJustDecodeBounds = true
      }
    android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
    val srcWidth = bounds.outWidth
    val srcHeight = bounds.outHeight
    if (srcWidth <= 0 || srcHeight <= 0) {
      return CompressedImagePayload(rawBytes, originalMimeType, originalFileName, wasCompressed = false)
    }

    val orientation =
      runCatching {
        java.io.ByteArrayInputStream(rawBytes).use { input ->
          android.media.ExifInterface(input).getAttributeInt(
            android.media.ExifInterface.TAG_ORIENTATION,
            android.media.ExifInterface.ORIENTATION_NORMAL,
          )
        }
      }.getOrDefault(android.media.ExifInterface.ORIENTATION_NORMAL)

    val decodeOpts =
      android.graphics.BitmapFactory.Options().apply {
        inSampleSize = computeInSampleSize(srcWidth, srcHeight, MAX_DIMENSION_PX)
      }
    var bitmap =
      android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
        ?: return CompressedImagePayload(rawBytes, originalMimeType, originalFileName, wasCompressed = false)

    try {
      bitmap = applyExifOrientation(bitmap, orientation)
      bitmap = scaleDownIfNeeded(bitmap, MAX_DIMENSION_PX)

      val baos = ByteArrayOutputStream()
      val encoded = bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, JPEG_QUALITY, baos)
      if (!encoded) {
        return CompressedImagePayload(rawBytes, originalMimeType, originalFileName, wasCompressed = false)
      }
      val compressedBytes = baos.toByteArray()
      val exceedsOriginalDim = maxOf(srcWidth, srcHeight) > MAX_DIMENSION_PX
      return if (compressedBytes.isNotEmpty() && (compressedBytes.size < rawBytes.size || (exceedsOriginalDim && rawBytes.size.toLong() > AttachmentCodec.MAX_ATTACHMENT_BYTES))) {
        val baseName = originalFileName.substringBeforeLast('.', originalFileName).ifBlank { "photo" }
        val jpegName =
          if (originalFileName.endsWith(".jpg", ignoreCase = true) ||
            originalFileName.endsWith(".jpeg", ignoreCase = true)
          ) {
            originalFileName
          } else {
            "$baseName.jpg"
          }
        CompressedImagePayload(
          bytes = compressedBytes,
          mimeType = "image/jpeg",
          fileName = jpegName,
          wasCompressed = true,
        )
      } else {
        CompressedImagePayload(
          bytes = rawBytes,
          mimeType = originalMimeType,
          fileName = originalFileName,
          wasCompressed = false,
        )
      }
    } finally {
      if (!bitmap.isRecycled) {
        bitmap.recycle()
      }
    }
  }

  internal fun computeInSampleSize(width: Int, height: Int, maxDim: Int): Int {
    var inSample = 1
    var longest = maxOf(width, height)
    while (longest / 2 >= maxDim) {
      longest /= 2
      inSample *= 2
    }
    return inSample
  }

  private fun applyExifOrientation(
    src: android.graphics.Bitmap,
    orientation: Int,
  ): android.graphics.Bitmap {
    val matrix = android.graphics.Matrix()
    when (orientation) {
      android.media.ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
      android.media.ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
      android.media.ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
        matrix.setRotate(180f)
        matrix.postScale(-1f, 1f)
      }
      android.media.ExifInterface.ORIENTATION_TRANSPOSE -> {
        matrix.setRotate(90f)
        matrix.postScale(-1f, 1f)
      }
      android.media.ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
      android.media.ExifInterface.ORIENTATION_TRANSVERSE -> {
        matrix.setRotate(270f)
        matrix.postScale(-1f, 1f)
      }
      android.media.ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
      else -> return src
    }
    val rotated = android.graphics.Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
    if (rotated !== src) {
      src.recycle()
    }
    return rotated
  }

  private fun scaleDownIfNeeded(
    src: android.graphics.Bitmap,
    maxDim: Int,
  ): android.graphics.Bitmap {
    val longest = maxOf(src.width, src.height)
    if (longest <= maxDim) return src
    val scale = maxDim.toFloat() / longest.toFloat()
    val targetW = (src.width * scale).toInt().coerceAtLeast(1)
    val targetH = (src.height * scale).toInt().coerceAtLeast(1)
    val scaled = android.graphics.Bitmap.createScaledBitmap(src, targetW, targetH, true)
    if (scaled !== src) {
      src.recycle()
    }
    return scaled
  }
}

class LocalAttachmentStorage(
  private val appContext: Context,
) {

  suspend fun readFromContentUri(
    uri: Uri,
    expectImage: Boolean,
  ): AttachmentReadOutcome =
    withContext(Dispatchers.IO) {
      val resolver = appContext.contentResolver
      var queriedName: String? = null
      var queriedSize: Long? = null

      runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
          if (cursor.moveToFirst()) {
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
              queriedName = cursor.getString(nameIdx)
            }
            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
              queriedSize = cursor.getLong(sizeIdx)
            }
          }
        }
      }

      // Allow reading larger raw photos up to MAX_RAW_IMAGE_READ_BYTES before compression;
      // documents and non-image files remain strictly bounded at MAX_ATTACHMENT_BYTES without re-encoding.
      val readCapBytes =
        if (expectImage) MAX_RAW_IMAGE_READ_BYTES else AttachmentCodec.MAX_ATTACHMENT_BYTES
      val knownSize = queriedSize
      if (knownSize != null && knownSize > readCapBytes) {
        return@withContext AttachmentReadOutcome.TooLarge
      }

      val resolvedMime =
        resolver.getType(uri)?.takeIf { it.isNotBlank() }
          ?: inferMimeFromFileName(queriedName)
          ?: if (expectImage) "image/jpeg" else "application/octet-stream"

      val rawBytes =
        try {
          resolver.openInputStream(uri)?.use { input ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(16 * 1024)
            var total = 0L
            while (true) {
              val read = input.read(buffer)
              if (read <= 0) break
              total += read
              if (total > readCapBytes) {
                return@withContext AttachmentReadOutcome.TooLarge
              }
              out.write(buffer, 0, read)
            }
            out.toByteArray()
          }
        } catch (_: Exception) {
          null
        } ?: return@withContext AttachmentReadOutcome.EmptyOrUnreadable

      if (rawBytes.isEmpty()) {
        return@withContext AttachmentReadOutcome.EmptyOrUnreadable
      }

      val isImage = expectImage || resolvedMime.startsWith("image/", ignoreCase = true)
      val defaultName =
        if (isImage) {
          val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(resolvedMime) ?: "jpg"
          "photo_${System.currentTimeMillis()}.$ext"
        } else {
          "document_${System.currentTimeMillis()}"
        }
      val sanitizedOriginalName = sanitizeFileName(queriedName ?: defaultName)

      val finalPayload =
        if (expectImage) {
          ImageAttachmentCompressor.compressPickedImageIfBeneficial(
            rawBytes = rawBytes,
            originalMimeType = resolvedMime,
            originalFileName = sanitizedOriginalName,
          )
        } else {
          CompressedImagePayload(
            bytes = rawBytes,
            mimeType = resolvedMime,
            fileName = sanitizedOriginalName,
            wasCompressed = false,
          )
        }

      if (finalPayload.bytes.size.toLong() > AttachmentCodec.MAX_ATTACHMENT_BYTES) {
        return@withContext AttachmentReadOutcome.TooLarge
      }

      AttachmentReadOutcome.Success(
        LoadedAttachmentFile(
          uriString = uri.toString(),
          fileName = sanitizeFileName(finalPayload.fileName),
          mimeType = finalPayload.mimeType,
          sizeBytes = finalPayload.bytes.size.toLong(),
          isImage = isImage,
          bytes = finalPayload.bytes,
        )
      )
    }

  suspend fun saveAttachmentBytes(
    uid: String,
    messageId: String,
    fileName: String,
    bytes: ByteArray,
  ): String =
    withContext(Dispatchers.IO) {
      val msgDir = File(userMediaRoot(uid), sanitizePathSegment(messageId))
      msgDir.mkdirs()
      val targetFile = File(msgDir, sanitizeFileName(fileName))
      targetFile.writeBytes(bytes)
      targetFile.absolutePath
    }

  suspend fun deleteAttachmentFile(localMediaPath: String?) =
    withContext(Dispatchers.IO) {
      if (localMediaPath.isNullOrBlank()) return@withContext
      runCatching {
        val target = File(localMediaPath)
        val parent = target.parentFile
        target.delete()
        if (parent != null && parent.isDirectory && parent.listFiles().isNullOrEmpty()) {
          parent.delete()
        }
      }
    }

  suspend fun deleteUserAttachmentFile(
    uid: String,
    localMediaPath: String?,
  ): Boolean =
    withContext(Dispatchers.IO) {
      if (uid.isBlank() || localMediaPath.isNullOrBlank()) return@withContext true
      if (!isPathWithinUserMediaRoot(uid, localMediaPath)) return@withContext false
      deleteAttachmentFile(localMediaPath)
      !runCatching { File(localMediaPath).exists() }.getOrDefault(true)
    }

  suspend fun cleanupOrphanedMediaFiles(
    uid: String,
    referencedFilePaths: Set<String>,
    protectedMessageIds: Set<String>,
  ): Int =
    withContext(Dispatchers.IO) {
      if (uid.isBlank()) return@withContext 0
      val root = userMediaRoot(uid)
      if (!root.exists() || !root.isDirectory) return@withContext 0

      val protectedDirNames = protectedMessageIds.map { sanitizePathSegment(it) }.toSet()
      val canonicalReferenced =
        referencedFilePaths
          .mapNotNull { runCatching { File(it).canonicalPath }.getOrNull() }
          .filter { isPathWithinUserMediaRoot(uid, it) }
          .toSet()

      var deletedCount = 0
      val children = root.listFiles() ?: return@withContext 0
      for (entry in children) {
        if (entry.isDirectory) {
          if (entry.name in protectedDirNames) continue
          val nestedFiles = entry.listFiles().orEmpty()
          for (file in nestedFiles) {
            if (!file.isFile) continue
            val canonical = runCatching { file.canonicalPath }.getOrNull() ?: continue
            if (canonical !in canonicalReferenced && isPathWithinUserMediaRoot(uid, canonical)) {
              if (runCatching { file.delete() }.getOrDefault(false)) {
                deletedCount++
              }
            }
          }
          if (entry.listFiles().isNullOrEmpty()) {
            runCatching { entry.delete() }
          }
        } else if (entry.isFile) {
          val canonical = runCatching { entry.canonicalPath }.getOrNull() ?: continue
          if (canonical !in canonicalReferenced && isPathWithinUserMediaRoot(uid, canonical)) {
            if (runCatching { entry.delete() }.getOrDefault(false)) {
              deletedCount++
            }
          }
        }
      }
      deletedCount
    }

  fun isPathWithinUserMediaRoot(
    uid: String,
    localMediaPath: String,
  ): Boolean =
    runCatching {
      val rootCanonical = userMediaRoot(uid).canonicalPath
      val targetCanonical = File(localMediaPath).canonicalPath
      targetCanonical.startsWith("$rootCanonical${File.separator}")
    }.getOrDefault(false)

  suspend fun wipeUserMedia(uid: String) =
    withContext(Dispatchers.IO) {
      runCatching { userMediaRoot(uid).deleteRecursively() }
    }

  fun openDocumentWithIntent(
    context: Context,
    localMediaPath: String,
    mimeType: String?,
  ): Boolean {
    val file = File(localMediaPath)
    if (!file.exists() || !file.isFile) return false
    return runCatching {
      val authority = "${context.packageName}.fileprovider"
      val contentUri = FileProvider.getUriForFile(context, authority, file)
      val resolvedMime =
        mimeType?.takeIf { it.isNotBlank() && it != "application/octet-stream" }
          ?: inferMimeFromFileName(file.name)
          ?: "*/*"
      val intent =
        Intent(Intent.ACTION_VIEW).apply {
          setDataAndType(contentUri, resolvedMime)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          if (context !is android.app.Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
        }
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }

  private fun userMediaRoot(uid: String): File =
    File(File(appContext.filesDir, MEDIA_DIR_NAME), vaultScopeForUid(uid))

  companion object {
    private const val MEDIA_DIR_NAME = "amka_media"
    private const val MAX_RAW_IMAGE_READ_BYTES = 50_000_000L

    fun sanitizeFileName(raw: String): String {
      val trimmed = raw.trim().replace('/', '_').replace('\\', '_').replace("..", "_")
      val cleaned = trimmed.filter { ch -> ch >= ' ' && ch != '\u007F' }
      return cleaned.ifBlank { "attachment" }.take(120)
    }

    private fun sanitizePathSegment(raw: String): String =
      raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "msg" }.take(128)

    fun inferMimeFromFileName(fileName: String?): String? {
      val ext = fileName?.substringAfterLast('.', "")?.lowercase()?.takeIf { it.isNotBlank() } ?: return null
      return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
    }

    fun formatFileSize(bytes: Long): String =
      when {
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${(bytes / 1024L).coerceAtLeast(1L)} KB"
        else -> String.format(java.util.Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
      }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/data/remote/FirestoreModels.kt
```kotlin
package com.amka.ubayusuf.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
  val uid: String = "",
  val firstName: String = "",
  val lastName: String = "",
  val username: String? = null,
  val photoUrl: String? = null,
  val status: String = STATUS_PENDING,
  val hideOnlineStatus: Boolean = false,
  val hideLastSeen: Boolean = false,
  val registeredAt: Timestamp? = null,
  val lastActivityAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
  val deletedAt: Timestamp? = null,
) {
  val fullName: String
    get() = "$firstName $lastName".trim()

  companion object {
    const val STATUS_PENDING = "pending"
    const val STATUS_APPROVED = "approved"
    const val STATUS_REJECTED = "rejected"
    const val STATUS_SUSPENDED = "suspended"
    const val STATUS_DELETED = "deleted"
  }
}

@Keep
@IgnoreExtraProperties
data class UserPrivateInfoDoc(
  val email: String = "",
  val phoneNumber: String = "",
  val phoneVerified: Boolean = false,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SecurityStateDoc(
  val uid: String = "",
  val bindingSeq: Long = 0L,
  val keyVersion: Long = 0L,
  val activeDeviceId: String = "",
  val previousDeviceId: String? = null,
  val accountDeleted: Boolean = false,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DeviceBindingDoc(
  val activeDeviceId: String = "",
  val deviceLabel: String = "",
  val bindingSeq: Long = 0L,
  val previousDeviceId: String? = null,
  val boundAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SecurityAlertDoc(
  val id: String = "",
  val type: String = "",
  val bindingSeq: Long = 0L,
  val newDeviceId: String = "",
  val newDeviceLabel: String = "",
  val acknowledged: Boolean = false,
  val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class KeyBundleDoc(
  val uid: String = "",
  val deviceId: String = "",
  val registrationId: Int = 0,
  val identityKeyPubB64: String = "",
  val signedPreKeyId: Int = 0,
  val signedPreKeyPubB64: String = "",
  val signedPreKeySigB64: String = "",
  val kyberPreKeyId: Int = 0,
  val kyberPreKeyPubB64: String = "",
  val kyberPreKeySigB64: String = "",
  val keyVersion: Int = 1,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OneTimePreKeyDoc(
  val keyId: Int = 0,
  val keyVersion: Int = 1,
  val publicKeyB64: String = "",
  val status: String = STATUS_AVAILABLE,
  val claimedByUid: String? = null,
  val claimLeaseSeq: Long? = null,
  val createdAt: Timestamp? = null,
  val claimedAt: Timestamp? = null,
) {
  companion object {
    const val STATUS_AVAILABLE = "available"
    const val STATUS_CLAIMED = "claimed"
  }
}

@Keep
@IgnoreExtraProperties
data class PreKeyLeaseDoc(
  val senderUid: String = "",
  val activePreKeyId: Int = 0,
  val claimSeq: Long = 0L,
  val lastClaimedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RelayMessageDoc(
  val messageId: String = "",
  val senderUid: String = "",
  val recipientUid: String = "",
  val conversationId: String = "",
  val senderDeviceId: String = "",
  val signalMsgType: Int = 2,
  val ciphertext: Blob? = null,
  val chunkCount: Int = 0,
  val status: String = STATUS_READY,
  val sentAt: Timestamp? = null,
  val expiresAtEpochMs: Long = 0L,
) {
  companion object {
    const val STATUS_READY = "ready"
    const val STATUS_UPLOADING = "uploading"
  }
}

@Keep
@IgnoreExtraProperties
data class RelayChunkDoc(
  val chunkIndex: Int = 0,
  val senderUid: String = "",
  val recipientUid: String = "",
  val data: Blob? = null,
  val expiresAtEpochMs: Long = 0L,
)

@Keep
@IgnoreExtraProperties
data class DeliveryAckDoc(
  val messageId: String = "",
  val fromUid: String = "",
  val toUid: String = "",
  val ackType: String = ACK_DELIVERED,
  val createdAt: Timestamp? = null,
) {
  companion object {
    const val ACK_DELIVERED = "delivered"
    const val ACK_READ = "read"
    const val ACK_EXPIRED_SYNC = "expired_sync"
  }
}

@Keep
@IgnoreExtraProperties
data class PresenceOnlineDoc(
  @get:com.google.firebase.firestore.PropertyName("isOnline")
  @field:com.google.firebase.firestore.PropertyName("isOnline")
  val isOnline: Boolean = false,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PresenceLastSeenDoc(
  val lastSeenAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TypingStateDoc(
  val senderUid: String = "",
  val recipientUid: String = "",
  @get:com.google.firebase.firestore.PropertyName("isTyping")
  @field:com.google.firebase.firestore.PropertyName("isTyping")
  val isTyping: Boolean = false,
  val updatedAt: Timestamp? = null,
)

data class FamilyMemberOverview(
  val profile: UserProfileDoc,
  val isOnline: Boolean? = null,
  val lastSeenAtMs: Long? = null,
)
```

## app/src/main/java/com/amka/ubayusuf/data/update/AppUpdateModels.kt
```kotlin
package com.amka.ubayusuf.data.update

import java.io.File
import java.io.InputStream
import java.net.URL
import java.security.MessageDigest

data class AppUpdateMetadata(
  val versionCode: Int,
  val versionName: String,
  val downloadUrl: String,
  val sha256: String,
  val sizeBytes: Long,
  val changelog: String?,
)

sealed interface UpdateMetadataValidationResult {
  data class Valid(val metadata: AppUpdateMetadata) : UpdateMetadataValidationResult
  data class Invalid(val reason: String) : UpdateMetadataValidationResult
}

sealed interface AppUpdateCheckOutcome {
  data object Throttled : AppUpdateCheckOutcome
  data object UpToDate : AppUpdateCheckOutcome
  data class UpdateAvailable(
    val metadata: AppUpdateMetadata,
    val isSnoozed: Boolean,
  ) : AppUpdateCheckOutcome
  data class Error(val message: String) : AppUpdateCheckOutcome
}

enum class AppUpdateErrorReason {
  DOWNLOAD_FAILED,
  SIZE_MISMATCH,
  SHA256_MISMATCH,
  INVALID_APK,
  PACKAGE_MISMATCH,
  SIGNING_KEY_MISMATCH,
  INSTALL_LAUNCH_FAILED,
}

sealed interface AppUpdateInstallState {
  data object Idle : AppUpdateInstallState
  data object Checking : AppUpdateInstallState
  data object UpToDate : AppUpdateInstallState
  data class Available(val metadata: AppUpdateMetadata) : AppUpdateInstallState
  data class Downloading(
    val metadata: AppUpdateMetadata,
    val progress: Float?,
    val downloadedBytes: Long,
    val totalBytes: Long,
  ) : AppUpdateInstallState
  data class Verifying(val metadata: AppUpdateMetadata) : AppUpdateInstallState
  data class PermissionRequired(val metadata: AppUpdateMetadata) : AppUpdateInstallState
  data class Error(
    val reason: AppUpdateErrorReason? = null,
    val detail: String? = null,
    val metadata: AppUpdateMetadata? = null,
  ) : AppUpdateInstallState
}

object AppUpdatePolicy {
  const val UPDATE_CHECK_INTERVAL_MS: Long = 24L * 60L * 60L * 1000L
  const val MAX_URL_LENGTH: Int = 500
  const val MAX_VERSION_NAME_LENGTH: Int = 64
  const val MAX_CHANGELOG_LENGTH: Int = 2000
  const val MAX_APK_DOWNLOAD_BYTES: Long = 500L * 1024L * 1024L

  private val SHA256_REGEX = Regex("^[0-9a-f]{64}$")

  fun isNewerVersion(remoteVersionCode: Int, installedVersionCode: Int): Boolean =
    remoteVersionCode > 0 && remoteVersionCode > installedVersionCode

  fun shouldRunCheck(nowMs: Long, lastCheckAtMs: Long, manual: Boolean): Boolean {
    if (manual) return true
    if (lastCheckAtMs <= 0L) return true
    val elapsed = nowMs - lastCheckAtMs
    return elapsed < 0L || elapsed >= UPDATE_CHECK_INTERVAL_MS
  }

  fun isVersionSnoozed(
    versionCode: Int,
    snoozedVersionCode: Int,
    snoozedAtMs: Long,
    nowMs: Long,
  ): Boolean {
    if (versionCode <= 0 || snoozedVersionCode != versionCode || snoozedAtMs <= 0L) return false
    val elapsed = nowMs - snoozedAtMs
    return elapsed in 0L until UPDATE_CHECK_INTERVAL_MS
  }

  fun isValidHttpsUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val trimmed = url.trim()
    if (trimmed.length > MAX_URL_LENGTH) return false
    if (!trimmed.startsWith("https://")) return false
    val parsed = runCatching { URL(trimmed) }.getOrNull() ?: return false
    return parsed.protocol.equals("https", ignoreCase = true) && parsed.host.isNotBlank()
  }

  fun validateRawFields(
    versionCode: Long?,
    versionName: String?,
    downloadUrl: String?,
    sha256: String?,
    sizeBytes: Long?,
    changelog: String?,
  ): UpdateMetadataValidationResult {
    if (versionCode == null || versionCode <= 0L || versionCode > Int.MAX_VALUE) {
      return UpdateMetadataValidationResult.Invalid("Invalid versionCode=$versionCode")
    }
    val trimmedVersionName = versionName?.trim().orEmpty()
    if (trimmedVersionName.isEmpty() || trimmedVersionName.length > MAX_VERSION_NAME_LENGTH) {
      return UpdateMetadataValidationResult.Invalid("Invalid versionName='$versionName'")
    }
    val trimmedUrl = downloadUrl?.trim().orEmpty()
    if (!isValidHttpsUrl(trimmedUrl)) {
      return UpdateMetadataValidationResult.Invalid("Invalid or non-HTTPS downloadUrl='$downloadUrl'")
    }
    val rawSha256 = sha256.orEmpty()
    if (!SHA256_REGEX.matches(rawSha256)) {
      return UpdateMetadataValidationResult.Invalid("Invalid sha256 digest format")
    }
    if (sizeBytes == null || sizeBytes <= 0L || sizeBytes > MAX_APK_DOWNLOAD_BYTES) {
      return UpdateMetadataValidationResult.Invalid("Invalid sizeBytes=$sizeBytes")
    }
    if (changelog != null && changelog.length > MAX_CHANGELOG_LENGTH) {
      return UpdateMetadataValidationResult.Invalid("Changelog exceeds $MAX_CHANGELOG_LENGTH chars")
    }
    val normalizedChangelog = changelog?.trim()?.takeIf { it.isNotEmpty() }
    return UpdateMetadataValidationResult.Valid(
      AppUpdateMetadata(
        versionCode = versionCode.toInt(),
        versionName = trimmedVersionName,
        downloadUrl = trimmedUrl,
        sha256 = rawSha256,
        sizeBytes = sizeBytes,
        changelog = normalizedChangelog,
      )
    )
  }

  fun sha256Hex(bytes: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
    return digest.joinToString("") { "%02x".format(it) }
  }

  fun computeFileSha256(file: File): String =
    file.inputStream().use { input -> computeStreamSha256(input) }

  fun verifyFileSha256OrDelete(file: File, expectedSha256: String): Boolean {
    if (!file.exists() || !file.isFile) return false
    val actual = runCatching { computeFileSha256(file) }.getOrNull()
    val matches = actual != null && actual == expectedSha256
    if (!matches) {
      file.delete()
    }
    return matches
  }

  fun computeStreamSha256(input: InputStream): String {
    val md = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(16 * 1024)
    while (true) {
      val read = input.read(buffer)
      if (read <= 0) break
      md.update(buffer, 0, read)
    }
    return md.digest().joinToString("") { "%02x".format(it) }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/data/update/AppUpdateRepository.kt
```kotlin
package com.amka.ubayusuf.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import com.amka.ubayusuf.BuildConfig
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.google.firebase.firestore.DocumentSnapshot
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface ApkPrepareAndInstallOutcome {
  data object InstallerLaunched : ApkPrepareAndInstallOutcome
  data object UnknownSourcesPermissionRequired : ApkPrepareAndInstallOutcome
  data class Failed(
    val reason: AppUpdateErrorReason,
    val detail: String? = null,
  ) : ApkPrepareAndInstallOutcome
}

class AppUpdateRepository(
  private val appContext: Context,
  private val sparkProvider: FirebaseSparkProvider,
  private val prefsRepo: UserPreferencesRepository,
  private val installedVersionCode: Int = BuildConfig.VERSION_CODE,
  private val clockMs: () -> Long = { System.currentTimeMillis() },
) {

  private val updatesDir: File
    get() = File(appContext.cacheDir, UPDATES_CACHE_DIR_NAME)

  @Volatile
  private var launchedApkPath: String? = null

  suspend fun checkForUpdates(manual: Boolean): AppUpdateCheckOutcome =
    withContext(Dispatchers.IO) {
      val nowMs = clockMs()
      val prefs = prefsRepo.preferences.first()
      if (!AppUpdatePolicy.shouldRunCheck(nowMs, prefs.lastUpdateCheckAtMs, manual)) {
        return@withContext AppUpdateCheckOutcome.Throttled
      }

      val db = sparkProvider.firestore
      if (db == null) {
        return@withContext AppUpdateCheckOutcome.Error("Firebase is not configured.")
      }

      try {
        val snap =
          db.collection(COLLECTION_APP_CONFIG)
            .document(DOC_LATEST)
            .get()
            .await()

        prefsRepo.recordUpdateCheck(nowMs)

        if (!snap.exists()) {
          return@withContext AppUpdateCheckOutcome.UpToDate
        }

        val metadata = parseAndValidateSnapshot(snap)
          ?: return@withContext AppUpdateCheckOutcome.UpToDate

        if (!AppUpdatePolicy.isNewerVersion(metadata.versionCode, installedVersionCode)) {
          return@withContext AppUpdateCheckOutcome.UpToDate
        }

        val snoozed =
          if (manual) false
          else {
            AppUpdatePolicy.isVersionSnoozed(
              versionCode = metadata.versionCode,
              snoozedVersionCode = prefs.snoozedUpdateVersionCode,
              snoozedAtMs = prefs.snoozedUpdateAtMs,
              nowMs = nowMs,
            )
          }

        AppUpdateCheckOutcome.UpdateAvailable(metadata = metadata, isSnoozed = snoozed)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.w(TAG, "Update check failed: ${e.message}", e)
        AppUpdateCheckOutcome.Error(e.message ?: "Update check failed.")
      }
    }

  suspend fun snoozeVersion(versionCode: Int) {
    prefsRepo.snoozeUpdateVersion(versionCode = versionCode, timestampMs = clockMs())
  }

  suspend fun cleanupStaleUpdates() =
    withContext(Dispatchers.IO) {
      launchedApkPath = null
      runCatching {
        val dir = updatesDir
        if (dir.exists()) {
          dir.deleteRecursively()
        }
      }
      Unit
    }

  suspend fun cleanupLaunchedApkIfReturned() =
    withContext(Dispatchers.IO) {
      val path = launchedApkPath ?: return@withContext
      launchedApkPath = null
      runCatching { File(path).delete() }
      Unit
    }

  suspend fun downloadVerifyAndInstall(
    metadata: AppUpdateMetadata,
    activityContext: Context,
    onProgress: (downloadedBytes: Long, totalBytes: Long, progress: Float?) -> Unit,
    onVerifying: () -> Unit,
  ): ApkPrepareAndInstallOutcome =
    withContext(Dispatchers.IO) {
      if (!AppUpdatePolicy.isValidHttpsUrl(metadata.downloadUrl)) {
        return@withContext ApkPrepareAndInstallOutcome.Failed(
          AppUpdateErrorReason.DOWNLOAD_FAILED,
          "Download URL must use HTTPS.",
        )
      }

      val targetDir = updatesDir.apply { mkdirs() }
      val apkFile = File(targetDir, "amka-${metadata.versionCode}.apk")

      // If this exact APK was already downloaded and still passes full verification
      // (e.g., user just returned from granting Unknown App Sources permission), reuse it.
      val alreadyVerified = apkFile.exists() && apkFile.isFile &&
        apkFile.length() == metadata.sizeBytes &&
        AppUpdatePolicy.computeFileSha256(apkFile) == metadata.sha256

      if (!alreadyVerified) {
        cleanupDirExcept(targetDir, keepFile = null)
        val partFile = File(targetDir, "amka-${metadata.versionCode}.apk.part")
        try {
          downloadHttpsFile(
            urlStr = metadata.downloadUrl,
            expectedSizeBytes = metadata.sizeBytes,
            destFile = partFile,
            onProgress = onProgress,
          )
          if (partFile.length() != metadata.sizeBytes) {
            partFile.delete()
            return@withContext ApkPrepareAndInstallOutcome.Failed(
              AppUpdateErrorReason.SIZE_MISMATCH,
              "Expected ${metadata.sizeBytes} bytes but received ${partFile.length()} bytes.",
            )
          }
          if (!partFile.renameTo(apkFile)) {
            partFile.copyTo(apkFile, overwrite = true)
            partFile.delete()
          }
        } catch (e: CancellationException) {
          partFile.delete()
          apkFile.delete()
          throw e
        } catch (e: Exception) {
          partFile.delete()
          apkFile.delete()
          Log.w(TAG, "APK download failed: ${e.message}", e)
          return@withContext ApkPrepareAndInstallOutcome.Failed(
            AppUpdateErrorReason.DOWNLOAD_FAILED,
            e.message,
          )
        }
      }

      onVerifying()

      return@withContext verifyAndLaunchInstaller(apkFile = apkFile, metadata = metadata, activityContext = activityContext)
    }

  suspend fun retryInstallExistingApk(
    metadata: AppUpdateMetadata,
    activityContext: Context,
  ): ApkPrepareAndInstallOutcome =
    withContext(Dispatchers.IO) {
      val apkFile = File(updatesDir, "amka-${metadata.versionCode}.apk")
      if (!apkFile.exists() || !apkFile.isFile) {
        return@withContext ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.DOWNLOAD_FAILED)
      }
      verifyAndLaunchInstaller(apkFile = apkFile, metadata = metadata, activityContext = activityContext)
    }

  private suspend fun verifyAndLaunchInstaller(
    apkFile: File,
    metadata: AppUpdateMetadata,
    activityContext: Context,
  ): ApkPrepareAndInstallOutcome {
    try {
      if (apkFile.length() != metadata.sizeBytes) {
        apkFile.delete()
        return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.SIZE_MISMATCH)
      }

      if (!AppUpdatePolicy.verifyFileSha256OrDelete(apkFile, metadata.sha256)) {
        Log.w(TAG, "APK SHA-256 mismatch; cached file deleted.")
        return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.SHA256_MISMATCH)
      }

      val pm = appContext.packageManager
      val archiveInfo = getArchivePackageInfo(pm, apkFile.absolutePath)
      if (archiveInfo == null) {
        apkFile.delete()
        return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.INVALID_APK)
      }

      if (archiveInfo.packageName != appContext.packageName) {
        apkFile.delete()
        Log.w(TAG, "APK packageName mismatch: ${archiveInfo.packageName} != ${appContext.packageName}")
        return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.PACKAGE_MISMATCH)
      }

      val installedInfo = getInstalledPackageInfo(pm, appContext.packageName)
      val installedDigests = installedInfo?.let(::extractSigningCertSha256Digests).orEmpty()
      val archiveDigests = extractSigningCertSha256Digests(archiveInfo)

      if (installedDigests.isEmpty() || archiveDigests.isEmpty() || installedDigests != archiveDigests) {
        apkFile.delete()
        Log.w(TAG, "APK signing certificate mismatch; aborting update install.")
        return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.SIGNING_KEY_MISMATCH)
      }

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !pm.canRequestPackageInstalls()) {
        withContext(Dispatchers.Main) {
          openUnknownSourcesSettings(activityContext)
        }
        return ApkPrepareAndInstallOutcome.UnknownSourcesPermissionRequired
      }

      val launched =
        withContext(Dispatchers.Main) {
          runCatching {
            val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", apkFile)
            val installIntent =
              Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, APK_MIME_TYPE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
              }
            activityContext.startActivity(installIntent)
            true
          }.onFailure { err ->
            Log.w(TAG, "Failed to launch system APK installer: ${err.message}", err)
          }.getOrDefault(false)
        }

      if (!launched) {
        apkFile.delete()
        return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.INSTALL_LAUNCH_FAILED)
      }

      // Defer deletion until the user returns from the system installer (or next check/startup)
      // so PackageInstaller can stream the APK via FileProvider without hitting ENOENT.
      launchedApkPath = apkFile.absolutePath
      return ApkPrepareAndInstallOutcome.InstallerLaunched
    } catch (e: CancellationException) {
      apkFile.delete()
      throw e
    } catch (e: Exception) {
      apkFile.delete()
      Log.w(TAG, "APK verification/install failed: ${e.message}", e)
      return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.INVALID_APK, e.message)
    }
  }

  fun openUnknownSourcesSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val intent =
        Intent(
          Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
          Uri.parse("package:${appContext.packageName}"),
        ).apply {
          if (context !is android.app.Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
        }
      runCatching { context.startActivity(intent) }
        .onFailure { Log.w(TAG, "Unable to open unknown sources settings: ${it.message}", it) }
    }
  }

  private suspend fun downloadHttpsFile(
    urlStr: String,
    expectedSizeBytes: Long,
    destFile: File,
    onProgress: (downloadedBytes: Long, totalBytes: Long, progress: Float?) -> Unit,
  ) {
    var currentUrl = urlStr
    var redirects = 0
    var connection: HttpURLConnection? = null

    try {
      while (true) {
        coroutineContext.ensureActive()
        if (!AppUpdatePolicy.isValidHttpsUrl(currentUrl)) {
          throw IOException("Refused non-HTTPS URL during download.")
        }
        val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
          instanceFollowRedirects = false
          connectTimeout = CONNECT_TIMEOUT_MS
          readTimeout = READ_TIMEOUT_MS
          requestMethod = "GET"
          setRequestProperty("Accept", "application/vnd.android.package-archive, application/octet-stream")
        }
        connection = conn
        conn.connect()

        val code = conn.responseCode
        if (code in 300..399) {
          val location = conn.getHeaderField("Location")?.trim()
          conn.disconnect()
          if (location.isNullOrBlank() || redirects >= MAX_REDIRECTS) {
            throw IOException("Invalid or too many HTTP redirects ($code).")
          }
          val resolved = URL(URL(currentUrl), location).toString()
          if (!resolved.startsWith("https://")) {
            throw IOException("Blocked redirect to non-HTTPS URL.")
          }
          currentUrl = resolved
          redirects++
          continue
        }

        if (code !in 200..299) {
          throw IOException("HTTP $code while downloading update.")
        }

        val contentLength = conn.contentLengthLong.takeIf { it > 0L } ?: expectedSizeBytes
        var totalDownloaded = 0L
        var lastReportedBytes = -1L

        conn.inputStream.use { input ->
          FileOutputStream(destFile).use { output ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
              coroutineContext.ensureActive()
              val read = input.read(buffer)
              if (read <= 0) break
              totalDownloaded += read
              if (totalDownloaded > AppUpdatePolicy.MAX_APK_DOWNLOAD_BYTES) {
                throw IOException("Downloaded APK exceeds maximum allowed size.")
              }
              output.write(buffer, 0, read)

              if (totalDownloaded - lastReportedBytes >= PROGRESS_STEP_BYTES || totalDownloaded == contentLength) {
                lastReportedBytes = totalDownloaded
                val progress =
                  if (contentLength > 0L) (totalDownloaded.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f)
                  else null
                onProgress(totalDownloaded, contentLength, progress)
              }
            }
            output.fd.sync()
          }
        }
        break
      }
    } finally {
      connection?.disconnect()
    }
  }

  private fun parseAndValidateSnapshot(snap: DocumentSnapshot): AppUpdateMetadata? {
    val data = snap.data ?: return null
    val versionCode = (data["versionCode"] as? Number)?.toLong()
    val versionName = data["versionName"] as? String
    val downloadUrl = data["downloadUrl"] as? String
    val sha256 = data["sha256"] as? String
    val sizeBytes = (data["sizeBytes"] as? Number)?.toLong()
    val changelog = data["changelog"] as? String

    return when (
      val res =
        AppUpdatePolicy.validateRawFields(
          versionCode = versionCode,
          versionName = versionName,
          downloadUrl = downloadUrl,
          sha256 = sha256,
          sizeBytes = sizeBytes,
          changelog = changelog,
        )
    ) {
      is UpdateMetadataValidationResult.Valid -> res.metadata
      is UpdateMetadataValidationResult.Invalid -> {
        Log.w(TAG, "Ignoring malformed /appConfig/latest document: ${res.reason}")
        null
      }
    }
  }

  private fun cleanupDirExcept(dir: File, keepFile: File?) {
    dir.listFiles()?.forEach { child ->
      if (keepFile == null || child.absolutePath != keepFile.absolutePath) {
        runCatching { child.deleteRecursively() }
      }
    }
  }

  @Suppress("DEPRECATION")
  private fun getInstalledPackageInfo(pm: PackageManager, packageName: String): PackageInfo? =
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
      } else {
        pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
      }
    }.getOrNull()

  @Suppress("DEPRECATION")
  private fun getArchivePackageInfo(pm: PackageManager, apkPath: String): PackageInfo? =
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.getPackageArchiveInfo(
          apkPath,
          PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong()),
        )
      } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        pm.getPackageArchiveInfo(apkPath, PackageManager.GET_SIGNING_CERTIFICATES)
      } else {
        pm.getPackageArchiveInfo(apkPath, PackageManager.GET_SIGNATURES)
      }
    }.getOrNull()

  @Suppress("DEPRECATION")
  private fun extractSigningCertSha256Digests(info: PackageInfo): Set<String> {
    val signatures =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val signingInfo = info.signingInfo ?: return emptySet()
        val active = signingInfo.apkContentsSigners
        if (active != null && active.isNotEmpty()) active
        else signingInfo.signingCertificateHistory
      } else {
        info.signatures
      } ?: return emptySet()
    return signatures.map { sig -> AppUpdatePolicy.sha256Hex(sig.toByteArray()) }.toSet()
  }

  companion object {
    private const val TAG = "AmKaUpdate"
    private const val COLLECTION_APP_CONFIG = "appConfig"
    private const val DOC_LATEST = "latest"
    private const val UPDATES_CACHE_DIR_NAME = "updates"
    private const val APK_MIME_TYPE = "application/vnd.android.package-archive"
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 30_000
    private const val MAX_REDIRECTS = 5
    private const val PROGRESS_STEP_BYTES = 32L * 1024L
  }
}
```

## app/src/main/java/com/amka/ubayusuf/ui/AppViewModel.kt
```kotlin
package com.amka.ubayusuf.ui

import android.content.Context
import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.unwrapFirebaseException
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.core.preferences.UserPreferences
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.auth.AccountGateState
import com.amka.ubayusuf.data.auth.AuthAndAccountRepository
import com.amka.ubayusuf.data.auth.ContactLookupOutcome
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.messaging.AttachmentReadOutcome
import com.amka.ubayusuf.data.messaging.ChatRelayRepository
import com.amka.ubayusuf.data.messaging.LocalAttachmentStorage
import com.amka.ubayusuf.data.messaging.MissingLocalSignalIdentityException
import com.amka.ubayusuf.data.messaging.SafetyNumberInfo
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.data.update.ApkPrepareAndInstallOutcome
import com.amka.ubayusuf.data.update.AppUpdateCheckOutcome
import com.amka.ubayusuf.data.update.AppUpdateInstallState
import com.amka.ubayusuf.data.update.AppUpdateMetadata
import com.amka.ubayusuf.data.update.AppUpdateRepository
import com.amka.ubayusuf.ui.chat.PendingAttachmentPreview
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ContactLookupErrorReason {
  NOT_FOUND,
  UNAPPROVED,
  SELF_NOT_ALLOWED,
  BLOCKED_OR_UNAUTHORIZED,
  OWN_USERNAME_REQUIRED,
  INVALID_FORMAT,
  GENERIC,
}

sealed interface ContactLookupUiState {
  data object Idle : ContactLookupUiState
  data object Searching : ContactLookupUiState
  data class Found(val profile: UserProfileDoc) : ContactLookupUiState
  data class Error(
    val reason: ContactLookupErrorReason,
    val detail: String? = null,
  ) : ContactLookupUiState
}

data class ActiveConversationTarget(
  val conversationId: String,
  val peerUid: String,
  val peerName: String,
)

data class ActiveConversationUi(
  val conversationId: String,
  val peerUid: String,
  val peerName: String,
  val conversation: ConversationEntity?,
  val messages: List<MessageEntity>,
  val safetyNumberInfo: SafetyNumberInfo?,
  val isPeerTyping: Boolean = false,
)

data class AppUiState(
  val preferences: UserPreferences = UserPreferences(),
  val gateState: AccountGateState = AccountGateState.Loading,
  val isFirebaseConfigured: Boolean = false,
  val isLocalVaultReady: Boolean = false,
  val isBusy: Boolean = false,
  val errorMessage: String? = null,
  @StringRes val errorMessageRes: Int? = null,
  val statusMessage: String? = null,
  val familyOverviews: List<FamilyMemberOverview> = emptyList(),
  val localContacts: List<LocalContact> = emptyList(),
  val contactLookupState: ContactLookupUiState = ContactLookupUiState.Idle,
  val adminDirectory: List<UserProfileDoc> = emptyList(),
  val conversations: List<ConversationEntity> = emptyList(),
  val activeConversation: ActiveConversationUi? = null,
  val pendingAttachment: PendingAttachmentPreview? = null,
  val updateInstallState: AppUpdateInstallState = AppUpdateInstallState.Idle,
  val showUpdateDialog: Boolean = false,
)

private data class FeedbackState(
  val isBusy: Boolean = false,
  val errorMessage: String? = null,
  @StringRes val errorMessageRes: Int? = null,
  val statusMessage: String? = null,
)

private data class PendingAttachmentDraft(
  val preview: PendingAttachmentPreview,
  val bytes: ByteArray,
)

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
  private val prefsRepo: UserPreferencesRepository,
  private val authRepo: AuthAndAccountRepository,
  private val chatRepo: ChatRelayRepository,
  private val isAppForegroundFlow: StateFlow<Boolean> = MutableStateFlow(true),
  private val attachmentStorage: LocalAttachmentStorage? = null,
  private val updateRepo: AppUpdateRepository? = null,
) : ViewModel() {

  private val feedback = MutableStateFlow(FeedbackState())
  private val activeTarget = MutableStateFlow<ActiveConversationTarget?>(null)
  private val safetyNumberState = MutableStateFlow<SafetyNumberInfo?>(null)
  private val pendingAttachmentDraft = MutableStateFlow<PendingAttachmentDraft?>(null)
  private val contactLookupStateFlow = MutableStateFlow<ContactLookupUiState>(ContactLookupUiState.Idle)
  private val updateInstallStateFlow = MutableStateFlow<AppUpdateInstallState>(AppUpdateInstallState.Idle)
  private val showUpdateDialogFlow = MutableStateFlow(false)

  private var lastOnlineSessionProfile: UserProfileDoc? = null
  private var typingClearJob: Job? = null
  private var activeTypingTarget: ActiveConversationTarget? = null
  private var lastTypingSentAtMs: Long = 0L
  private var updateDownloadJob: Job? = null
  private var autoUpdateCheckedUid: String? = null

  private val gateFlow: StateFlow<AccountGateState> =
    authRepo
      .observeGateState()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountGateState.Loading)

  init {
    viewModelScope.launch {
      chatRepo.missingLocalIdentityUid
        .filterNotNull()
        .collect { _ ->
          chatRepo.clearMissingLocalIdentitySignal()
          chatRepo.stopSync()
          authRepo.notifyLocalIdentityChanged()
        }
    }

    viewModelScope.launch {
      authRepo.authUidFlow
        .distinctUntilChanged()
        .collect { uid ->
          if (uid != null) {
            launch { authRepo.refreshCurrentUserPhotoUrlSilently() }
          }
        }
    }

    viewModelScope.launch {
      gateFlow
        .map { (it as? AccountGateState.Approved)?.profile?.uid }
        .distinctUntilChanged()
        .collect { approvedUid ->
          if (approvedUid == null) {
            autoUpdateCheckedUid = null
            updateDownloadJob?.cancel()
            updateDownloadJob = null
            showUpdateDialogFlow.value = false
            updateInstallStateFlow.value = AppUpdateInstallState.Idle
          } else if (autoUpdateCheckedUid != approvedUid) {
            autoUpdateCheckedUid = approvedUid
            checkForUpdates(manual = false)
          }
        }
    }

    viewModelScope.launch {
      combine(
        gateFlow.map { it as? AccountGateState.Approved }.distinctUntilChanged(),
        isAppForegroundFlow,
      ) { approved, isForeground ->
        approved?.profile to isForeground
      }
        .distinctUntilChanged()
        .collectLatest { (profile, isForeground) ->
          if (profile != null && isForeground) {
            lastOnlineSessionProfile = profile
            authRepo.setOwnPresence(
              uid = profile.uid,
              isOnline = true,
              hideOnlineStatus = profile.hideOnlineStatus,
              hideLastSeen = profile.hideLastSeen,
            )
            while (true) {
              delay(PRESENCE_HEARTBEAT_MS)
              authRepo.setOwnPresence(
                uid = profile.uid,
                isOnline = true,
                hideOnlineStatus = profile.hideOnlineStatus,
                hideLastSeen = profile.hideLastSeen,
              )
            }
          } else {
            val prevProfile = profile ?: lastOnlineSessionProfile
            if (prevProfile != null) {
              clearTypingIndicator()
              authRepo.setOwnPresence(
                uid = prevProfile.uid,
                isOnline = false,
                hideOnlineStatus = prevProfile.hideOnlineStatus,
                hideLastSeen = prevProfile.hideLastSeen,
              )
              if (profile == null) {
                lastOnlineSessionProfile = null
              }
            }
          }
        }
    }
  }

  private val vaultReadyFlow: StateFlow<Boolean> =
    combine(authRepo.authUidFlow, authRepo.localIdentityRefreshTrigger) { uid, _ -> uid }
      .map { uid ->
        if (uid == null) {
          chatRepo.stopSync()
          authRepo.closeLocalVaultSession()
          false
        } else {
          authRepo.ensureLocalVaultOpenForUser(uid)
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

  private val conversationsFlow =
    combine(gateFlow, vaultReadyFlow) { gate, vaultReady ->
        if (gate is AccountGateState.Approved && vaultReady) gate.profile.uid else null
      }
      .flatMapLatest { uid -> chatRepo.observeConversations(uid) }

  private val localContactsFlow =
    gateFlow
      .map { (it as? AccountGateState.Approved)?.profile?.uid }
      .distinctUntilChanged()
      .flatMapLatest { uid -> prefsRepo.observeLocalContacts(uid) }

  private val adminDirectoryFlow =
    gateFlow
      .map { gate ->
        if (gate is AccountGateState.Approved && gate.isAdmin) gate.profile.uid else null
      }
      .distinctUntilChanged()
      .flatMapLatest { adminUid ->
        if (adminUid == null) flowOf(emptyList())
        else authRepo.observeDirectoryMembers(adminUid, isAdmin = true)
      }

  private val knownPeerOverviewsFlow =
    combine(gateFlow, localContactsFlow, conversationsFlow) { gate, contacts, convs ->
      val uid = (gate as? AccountGateState.Approved)?.profile?.uid
      Triple(uid, contacts, convs)
    }.flatMapLatest { (uid, contacts, convs) ->
      if (uid == null) {
        chatRepo.stopSync()
        activeTarget.value = null
        safetyNumberState.value = null
        contactLookupStateFlow.value = ContactLookupUiState.Idle
        flowOf(emptyList())
      } else {
        chatRepo.startSyncForUser(uid, viewModelScope)
        val peerUids =
          (contacts.map { it.uid } + convs.map { it.peerUid })
            .filter { it.isNotBlank() && it != uid }
            .distinct()
        authRepo.observeKnownPeerOverviews(
          currentUid = uid,
          peerUids = peerUids,
          fallbackContacts = contacts.associateBy { it.uid },
        ).map { overviews ->
          authRepo.cacheApprovedMembersLocally(uid, overviews)
          overviews
        }
      }
    }

  private val activeConversationFlow =
    combine(gateFlow, vaultReadyFlow, activeTarget, safetyNumberState) { gate, vaultReady, target, safety ->
        val uid = if (gate is AccountGateState.Approved && vaultReady) gate.profile.uid else null
        Triple(uid, target, safety)
      }
      .flatMapLatest { (uid, target, safety) ->
        if (uid == null || target == null) {
          flowOf(null)
        } else {
          combine(
            chatRepo.observeConversation(uid, target.conversationId),
            chatRepo.observeMessages(uid, target.conversationId),
            chatRepo.observePeerTyping(uid, target.peerUid, target.conversationId),
          ) { conv, msgs, isPeerTyping ->
            if (msgs.any { it.senderUid != uid && !it.isRead }) {
              viewModelScope.launch { chatRepo.markConversationRead(uid, target.conversationId) }
            }
            ActiveConversationUi(
              conversationId = target.conversationId,
              peerUid = target.peerUid,
              peerName = target.peerName,
              conversation = conv,
              messages = msgs,
              safetyNumberInfo = safety,
              isPeerTyping = isPeerTyping,
            )
          }
        }
      }

  private val contactsAndChatsFlow =
    combine(
      knownPeerOverviewsFlow,
      localContactsFlow,
      adminDirectoryFlow,
      conversationsFlow,
      activeConversationFlow,
    ) { overviews, contacts, adminList, conversations, activeConv ->
      ChatsBundleState(
        overviews = overviews,
        contacts = contacts,
        adminList = adminList,
        conversations = conversations,
        activeConversation = activeConv,
      )
    }

  private val feedbackAndDraftFlow =
    combine(
      feedback,
      pendingAttachmentDraft,
      contactLookupStateFlow,
      updateInstallStateFlow,
      showUpdateDialogFlow,
    ) { fb, draft, lookup, updateState, showUpdateDialog ->
      FeedbackAndAuxState(
        feedback = fb,
        pendingAttachment = draft?.preview,
        contactLookupState = lookup,
        updateInstallState = updateState,
        showUpdateDialog = showUpdateDialog,
      )
    }

  val uiState: StateFlow<AppUiState> =
    combine(
        prefsRepo.preferences,
        gateFlow,
        vaultReadyFlow,
        feedbackAndDraftFlow,
        contactsAndChatsFlow,
      ) { prefs, gate, isVaultOpen, aux, bundle ->
        AppUiState(
          preferences = prefs,
          gateState = gate,
          isFirebaseConfigured = authRepo.isFirebaseConfigured,
          isLocalVaultReady = isVaultOpen,
          isBusy = aux.feedback.isBusy,
          errorMessage = aux.feedback.errorMessage,
          errorMessageRes = aux.feedback.errorMessageRes,
          statusMessage = aux.feedback.statusMessage,
          familyOverviews = bundle.overviews,
          localContacts = bundle.contacts,
          contactLookupState = aux.contactLookupState,
          adminDirectory = bundle.adminList,
          conversations = bundle.conversations,
          activeConversation = bundle.activeConversation,
          pendingAttachment = aux.pendingAttachment,
          updateInstallState = aux.updateInstallState,
          showUpdateDialog = aux.showUpdateDialog,
        )
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppUiState())

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { prefsRepo.setThemeMode(mode) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { prefsRepo.setLanguage(language) }
  }

  fun clearFeedback() {
    feedback.value =
      feedback.value.copy(errorMessage = null, errorMessageRes = null, statusMessage = null)
  }

  fun signInWithEmail(email: String, password: String) {
    runAction { authRepo.signInWithEmail(email, password) }
  }

  fun registerWithEmail(
    firstName: String,
    lastName: String,
    username: String,
    email: String,
    password: String,
    phoneNumber: String,
  ) {
    runAction { authRepo.registerWithEmail(firstName, lastName, username, email, password, phoneNumber) }
  }

  fun signInWithGoogle(activityContext: Context) {
    runAction {
      authRepo.signInWithGoogle(activityContext).also { res ->
        if (res is AmKaResult.Success) {
          viewModelScope.launch { authRepo.refreshCurrentUserPhotoUrlSilently() }
        }
      }
    }
  }

  fun reclaimDevice() {
    runAction { authRepo.reclaimDeviceForCurrentAccount() }
  }

  fun reinitializeEncryptionKeys() {
    val recoveryUid = (uiState.value.gateState as? AccountGateState.NeedsLocalIdentityRecovery)?.profile?.uid
    runAction {
      authRepo.reinitializeLocalEncryptionKeys().also { res ->
        if (res is AmKaResult.Success) {
          chatRepo.clearMissingLocalIdentitySignal()
          if (recoveryUid != null) {
            chatRepo.invalidateCachedStore(recoveryUid)
          }
        }
      }
    }
  }

  fun completePendingProfile(
    firstName: String,
    lastName: String,
    username: String,
    phoneNumber: String,
  ) {
    runAction { authRepo.completePendingProfile(firstName, lastName, username, phoneNumber) }
  }

  fun updateUsername(newUsername: String, successMsg: String) {
    runAction(successMessage = successMsg) {
      when (val res = authRepo.updateUsername(newUsername)) {
        is AmKaResult.Success -> AmKaResult.Success(Unit)
        is AmKaResult.Error -> AmKaResult.Error(res.message, res.cause)
      }
    }
  }

  fun lookupContactByUsername(rawUsername: String) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    contactLookupStateFlow.value = ContactLookupUiState.Searching
    viewModelScope.launch {
      contactLookupStateFlow.value =
        when (
          val outcome =
            authRepo.lookupContactByUsername(
              selfUid = approved.profile.uid,
              selfUsername = approved.profile.username,
              rawTargetUsername = rawUsername,
            )
        ) {
          is ContactLookupOutcome.Found -> ContactLookupUiState.Found(outcome.profile)
          ContactLookupOutcome.NotFound ->
            ContactLookupUiState.Error(ContactLookupErrorReason.NOT_FOUND)
          ContactLookupOutcome.Unapproved ->
            ContactLookupUiState.Error(ContactLookupErrorReason.UNAPPROVED)
          ContactLookupOutcome.SelfNotAllowed ->
            ContactLookupUiState.Error(ContactLookupErrorReason.SELF_NOT_ALLOWED)
          ContactLookupOutcome.BlockedOrUnauthorized ->
            ContactLookupUiState.Error(ContactLookupErrorReason.BLOCKED_OR_UNAUTHORIZED)
          ContactLookupOutcome.OwnUsernameRequired ->
            ContactLookupUiState.Error(ContactLookupErrorReason.OWN_USERNAME_REQUIRED)
          ContactLookupOutcome.InvalidFormat ->
            ContactLookupUiState.Error(ContactLookupErrorReason.INVALID_FORMAT)
          is ContactLookupOutcome.Error ->
            ContactLookupUiState.Error(ContactLookupErrorReason.GENERIC, outcome.message)
        }
    }
  }

  fun confirmAddContact(profile: UserProfileDoc) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val selfUid = approved.profile.uid
    if (profile.uid.isBlank() || profile.uid == selfUid) return
    val normalizedUsername = profile.username?.trim().orEmpty()
    viewModelScope.launch {
      prefsRepo.upsertLocalContact(
        uid = selfUid,
        contact =
          LocalContact(
            uid = profile.uid,
            username = normalizedUsername,
            firstName = profile.firstName,
            lastName = profile.lastName,
            photoUrl = profile.photoUrl,
            addedAtMs = System.currentTimeMillis(),
          ),
      )
      contactLookupStateFlow.value = ContactLookupUiState.Idle
      val convId = chatRepo.openConversation(selfUid, profile.uid, profile.fullName)
      chatRepo.markConversationRead(selfUid, convId)
      activeTarget.value =
        ActiveConversationTarget(
          conversationId = convId,
          peerUid = profile.uid,
          peerName = profile.fullName,
        )
      safetyNumberState.value = chatRepo.getSafetyNumberInfo(selfUid, profile.uid)
    }
  }

  fun clearContactLookup() {
    contactLookupStateFlow.value = ContactLookupUiState.Idle
  }

  fun sendPasswordReset(email: String, successMsg: String) {
    runAction(successMessage = successMsg) { authRepo.sendPasswordReset(email) }
  }

  fun signOut() {
    viewModelScope.launch {
      feedback.value = FeedbackState(isBusy = true)
      clearTypingIndicator()
      pendingAttachmentDraft.value = null
      contactLookupStateFlow.value = ContactLookupUiState.Idle
      chatRepo.stopSync()
      activeTarget.value = null
      safetyNumberState.value = null
      authRepo.signOut()
      feedback.value = FeedbackState(isBusy = false)
    }
  }

  fun acknowledgeSecurityAlert(alertId: String) {
    runAction { authRepo.acknowledgeSecurityAlert(alertId) }
  }

  fun updatePrivacy(hideOnlineStatus: Boolean, hideLastSeen: Boolean) {
    runAction { authRepo.updatePrivacy(hideOnlineStatus, hideLastSeen) }
  }

  fun adminUpdateStatus(targetUid: String, newStatus: String) {
    runAction { authRepo.adminUpdateMemberStatus(targetUid, newStatus) }
  }

  fun deleteMyAccount() {
    val peers =
      (uiState.value.localContacts.map { it.uid } +
        uiState.value.conversations.map { it.peerUid } +
        uiState.value.familyOverviews.map { it.profile.uid })
        .distinct()
    chatRepo.stopSync()
    runAction { authRepo.deleteCurrentAccount(peers) }
  }

  fun openConversation(peerUid: String, peerName: String) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val selfUid = approved.profile.uid
    val isAllowedPeer =
      uiState.value.localContacts.any { it.uid == peerUid } ||
        uiState.value.conversations.any { it.peerUid == peerUid }
    if (!isAllowedPeer) return
    viewModelScope.launch {
      val convId = chatRepo.openConversation(selfUid, peerUid, peerName)
      chatRepo.markConversationRead(selfUid, convId)
      activeTarget.value =
        ActiveConversationTarget(
          conversationId = convId,
          peerUid = peerUid,
          peerName = peerName,
        )
      safetyNumberState.value = chatRepo.getSafetyNumberInfo(selfUid, peerUid)
    }
  }

  fun closeConversation() {
    clearTypingIndicator()
    pendingAttachmentDraft.value = null
    activeTarget.value = null
    safetyNumberState.value = null
  }

  fun onComposerDraftChanged(draftText: String) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val target = activeTarget.value ?: return
    if (draftText.isBlank()) {
      clearTypingIndicator()
      return
    }
    val now = System.currentTimeMillis()
    if (activeTypingTarget != target || (now - lastTypingSentAtMs) >= TYPING_THROTTLE_MS) {
      activeTypingTarget = target
      lastTypingSentAtMs = now
      viewModelScope.launch {
        chatRepo.setTypingState(
          selfUid = approved.profile.uid,
          peerUid = target.peerUid,
          conversationId = target.conversationId,
          isTyping = true,
        )
      }
    }
    typingClearJob?.cancel()
    typingClearJob =
      viewModelScope.launch {
        delay(TYPING_IDLE_CLEAR_MS)
        clearTypingIndicator()
      }
  }

  private fun clearTypingIndicator() {
    typingClearJob?.cancel()
    typingClearJob = null
    val typingTarget = activeTypingTarget ?: return
    activeTypingTarget = null
    lastTypingSentAtMs = 0L
    val selfUid =
      (uiState.value.gateState as? AccountGateState.Approved)?.profile?.uid
        ?: lastOnlineSessionProfile?.uid
        ?: return
    viewModelScope.launch {
      chatRepo.setTypingState(
        selfUid = selfUid,
        peerUid = typingTarget.peerUid,
        conversationId = typingTarget.conversationId,
        isTyping = false,
      )
    }
  }

  fun selectAttachmentFromUri(
    context: Context,
    uri: Uri,
    expectImage: Boolean,
  ) {
    val storage = attachmentStorage ?: LocalAttachmentStorage(context.applicationContext)
    viewModelScope.launch {
      when (val outcome = storage.readFromContentUri(uri, expectImage)) {
        is AttachmentReadOutcome.Success -> {
          val file = outcome.file
          pendingAttachmentDraft.value =
            PendingAttachmentDraft(
              preview =
                PendingAttachmentPreview(
                  fileName = file.fileName,
                  mimeType = file.mimeType,
                  sizeBytes = file.sizeBytes,
                  isImage = file.isImage,
                  previewUri = file.uriString,
                ),
              bytes = file.bytes,
            )
        }
        AttachmentReadOutcome.TooLarge -> {
          feedback.value =
            feedback.value.copy(errorMessage = context.getString(R.string.chat_attachment_too_large))
        }
        AttachmentReadOutcome.EmptyOrUnreadable -> {
          feedback.value =
            feedback.value.copy(errorMessage = context.getString(R.string.chat_attachment_read_error))
        }
      }
    }
  }

  fun clearPendingAttachment() {
    pendingAttachmentDraft.value = null
  }

  fun openDocumentAttachment(
    context: Context,
    localMediaPath: String,
    mimeType: String?,
  ) {
    val storage = attachmentStorage ?: LocalAttachmentStorage(context.applicationContext)
    if (!storage.openDocumentWithIntent(context, localMediaPath, mimeType)) {
      feedback.value =
        feedback.value.copy(errorMessage = context.getString(R.string.chat_attachment_no_viewer))
    }
  }

  fun sendEncryptedMessage(bodyText: String) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val target = activeTarget.value ?: return
    val pendingDraft = pendingAttachmentDraft.value
    clearTypingIndicator()
    if (pendingDraft != null) {
      pendingAttachmentDraft.value = null
      runAction {
        val res =
          chatRepo.sendEncryptedAttachment(
            selfUid = approved.profile.uid,
            selfDeviceId = approved.activeDeviceId,
            peerUid = target.peerUid,
            peerName = target.peerName,
            fileName = pendingDraft.preview.fileName,
            mimeType = pendingDraft.preview.mimeType,
            rawBytes = pendingDraft.bytes,
            captionText = bodyText,
          )
        safetyNumberState.value = chatRepo.getSafetyNumberInfo(approved.profile.uid, target.peerUid)
        res
      }
    } else {
      runAction {
        val res =
          chatRepo.sendEncryptedMessage(
            selfUid = approved.profile.uid,
            selfDeviceId = approved.activeDeviceId,
            peerUid = target.peerUid,
            peerName = target.peerName,
            bodyText = bodyText,
          )
        safetyNumberState.value = chatRepo.getSafetyNumberInfo(approved.profile.uid, target.peerUid)
        res
      }
    }
  }

  fun selectConversationExpiry(expiryMs: Long) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val target = activeTarget.value ?: return
    viewModelScope.launch {
      chatRepo.updateConversationExpiry(approved.profile.uid, target.conversationId, expiryMs)
    }
  }

  fun refreshSafetyNumber() {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val target = activeTarget.value ?: return
    viewModelScope.launch {
      safetyNumberState.value = chatRepo.getSafetyNumberInfo(approved.profile.uid, target.peerUid)
    }
  }

  fun verifyOrAcceptPeerIdentity() {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val target = activeTarget.value ?: return
    runAction {
      val res =
        chatRepo.verifyOrAcceptPeerIdentity(
          selfUid = approved.profile.uid,
          peerUid = target.peerUid,
          conversationId = target.conversationId,
        )
      safetyNumberState.value = chatRepo.getSafetyNumberInfo(approved.profile.uid, target.peerUid)
      res
    }
  }

  fun checkForUpdates(manual: Boolean) {
    val repo = updateRepo ?: return
    if (uiState.value.gateState !is AccountGateState.Approved) return
    val current = updateInstallStateFlow.value
    if (current is AppUpdateInstallState.Downloading || current is AppUpdateInstallState.Verifying) {
      if (manual) {
        showUpdateDialogFlow.value = true
      }
      return
    }
    if (manual) {
      updateInstallStateFlow.value = AppUpdateInstallState.Checking
    }
    viewModelScope.launch {
      when (val outcome = repo.checkForUpdates(manual = manual)) {
        AppUpdateCheckOutcome.Throttled -> Unit
        AppUpdateCheckOutcome.UpToDate -> {
          if (manual) {
            updateInstallStateFlow.value = AppUpdateInstallState.UpToDate
            showUpdateDialogFlow.value = false
          }
        }
        is AppUpdateCheckOutcome.UpdateAvailable -> {
          updateInstallStateFlow.value = AppUpdateInstallState.Available(outcome.metadata)
          if (manual || !outcome.isSnoozed) {
            showUpdateDialogFlow.value = true
          }
        }
        is AppUpdateCheckOutcome.Error -> {
          if (manual) {
            updateInstallStateFlow.value = AppUpdateInstallState.Error(detail = outcome.message)
          }
        }
      }
    }
  }

  fun openAvailableUpdateDialog() {
    if (currentUpdateMetadata() != null) {
      showUpdateDialogFlow.value = true
    }
  }

  fun snoozeCurrentUpdate() {
    val metadata = currentUpdateMetadata()
    updateDownloadJob?.cancel()
    updateDownloadJob = null
    showUpdateDialogFlow.value = false
    if (metadata != null) {
      updateInstallStateFlow.value = AppUpdateInstallState.Available(metadata)
      viewModelScope.launch {
        updateRepo?.snoozeVersion(metadata.versionCode)
      }
    }
  }

  fun cancelAppUpdateDownload() {
    val metadata = currentUpdateMetadata()
    updateDownloadJob?.cancel()
    updateDownloadJob = null
    updateInstallStateFlow.value =
      if (metadata != null) AppUpdateInstallState.Available(metadata) else AppUpdateInstallState.Idle
  }

  fun startAppUpdate(activityContext: Context) {
    val repo = updateRepo ?: return
    val metadata = currentUpdateMetadata() ?: return
    updateDownloadJob?.cancel()
    updateDownloadJob =
      viewModelScope.launch {
        updateInstallStateFlow.value =
          AppUpdateInstallState.Downloading(
            metadata = metadata,
            progress = null,
            downloadedBytes = 0L,
            totalBytes = metadata.sizeBytes,
          )
        try {
          val outcome =
            repo.downloadVerifyAndInstall(
              metadata = metadata,
              activityContext = activityContext,
              onProgress = { downloaded, total, progress ->
                updateInstallStateFlow.value =
                  AppUpdateInstallState.Downloading(
                    metadata = metadata,
                    progress = progress,
                    downloadedBytes = downloaded,
                    totalBytes = total,
                  )
              },
              onVerifying = {
                updateInstallStateFlow.value = AppUpdateInstallState.Verifying(metadata)
              },
            )
          applyInstallOutcome(metadata, outcome)
        } catch (e: CancellationException) {
          throw e
        }
      }
  }

  fun openUnknownSourcesSettings(activityContext: Context) {
    updateRepo?.openUnknownSourcesSettings(activityContext)
  }

  fun retryInstallAfterPermission(activityContext: Context) {
    val repo = updateRepo ?: return
    val metadata = currentUpdateMetadata() ?: return
    viewModelScope.launch {
      updateInstallStateFlow.value = AppUpdateInstallState.Verifying(metadata)
      val outcome = repo.retryInstallExistingApk(metadata, activityContext)
      applyInstallOutcome(metadata, outcome)
    }
  }

  private fun applyInstallOutcome(
    metadata: AppUpdateMetadata,
    outcome: ApkPrepareAndInstallOutcome,
  ) {
    when (outcome) {
      ApkPrepareAndInstallOutcome.InstallerLaunched -> {
        showUpdateDialogFlow.value = false
        updateInstallStateFlow.value = AppUpdateInstallState.Idle
      }
      ApkPrepareAndInstallOutcome.UnknownSourcesPermissionRequired -> {
        showUpdateDialogFlow.value = true
        updateInstallStateFlow.value = AppUpdateInstallState.PermissionRequired(metadata)
      }
      is ApkPrepareAndInstallOutcome.Failed -> {
        showUpdateDialogFlow.value = true
        updateInstallStateFlow.value =
          AppUpdateInstallState.Error(
            reason = outcome.reason,
            detail = outcome.detail,
            metadata = metadata,
          )
      }
    }
  }

  private fun currentUpdateMetadata(): AppUpdateMetadata? =
    when (val state = updateInstallStateFlow.value) {
      is AppUpdateInstallState.Available -> state.metadata
      is AppUpdateInstallState.Downloading -> state.metadata
      is AppUpdateInstallState.Verifying -> state.metadata
      is AppUpdateInstallState.PermissionRequired -> state.metadata
      is AppUpdateInstallState.Error -> state.metadata
      AppUpdateInstallState.Idle,
      AppUpdateInstallState.Checking,
      AppUpdateInstallState.UpToDate -> null
    }

  private fun runAction(
    successMessage: String? = null,
    block: suspend () -> AmKaResult<Unit>,
  ) {
    viewModelScope.launch {
      feedback.value = FeedbackState(isBusy = true)
      when (val res = block()) {
        is AmKaResult.Success ->
          feedback.value = FeedbackState(isBusy = false, statusMessage = successMessage)
        is AmKaResult.Error ->
          feedback.value = resolveErrorFeedback(res)
      }
    }
  }

  private fun resolveErrorFeedback(err: AmKaResult.Error): FeedbackState {
    val cause = err.cause?.let { unwrapFirebaseException(it) } ?: err.cause
    if (cause is MissingLocalSignalIdentityException) {
      authRepo.notifyLocalIdentityChanged()
      return FeedbackState(
        isBusy = false,
        errorMessageRes = R.string.gate_local_identity_missing_error,
      )
    }
    val isRecentAuth =
      cause is FirebaseAuthRecentLoginRequiredException ||
        (cause is FirebaseFirestoreException &&
          cause.code == FirebaseFirestoreException.Code.PERMISSION_DENIED &&
          uiState.value.gateState.let {
            it is AccountGateState.NeedsLocalIdentityRecovery || it is AccountGateState.DeviceSuperseded
          })
    if (isRecentAuth) {
      return FeedbackState(
        isBusy = false,
        errorMessageRes = R.string.gate_err_recent_auth_required,
      )
    }
    return FeedbackState(isBusy = false, errorMessage = err.message)
  }

  companion object {
    const val PRESENCE_HEARTBEAT_MS = 45_000L
    const val TYPING_THROTTLE_MS = 2_500L
    const val TYPING_IDLE_CLEAR_MS = 4_000L

    fun factory(
      prefsRepo: UserPreferencesRepository,
      authRepo: AuthAndAccountRepository,
      chatRepo: ChatRelayRepository,
      isAppForegroundFlow: StateFlow<Boolean> = MutableStateFlow(true),
      attachmentStorage: LocalAttachmentStorage? = null,
      updateRepo: AppUpdateRepository? = null,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return AppViewModel(
            prefsRepo,
            authRepo,
            chatRepo,
            isAppForegroundFlow,
            attachmentStorage,
            updateRepo,
          ) as T
        }
      }
  }
}

private data class FeedbackAndAuxState(
  val feedback: FeedbackState,
  val pendingAttachment: PendingAttachmentPreview?,
  val contactLookupState: ContactLookupUiState,
  val updateInstallState: AppUpdateInstallState,
  val showUpdateDialog: Boolean,
)

private data class ChatsBundleState(
  val overviews: List<FamilyMemberOverview>,
  val contacts: List<LocalContact>,
  val adminList: List<UserProfileDoc>,
  val conversations: List<ConversationEntity>,
  val activeConversation: ActiveConversationUi?,
)
```

## app/src/main/java/com/amka/ubayusuf/ui/auth/AuthScreen.kt
```kotlin
package com.amka.ubayusuf.ui.auth

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Shield
import com.amka.ubayusuf.data.auth.UsernamePolicy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode

@Composable
fun AuthScreen(
  isFirebaseConfigured: Boolean,
  isBusy: Boolean,
  errorMessage: String?,
  statusMessage: String?,
  currentTheme: ThemeMode,
  currentLanguage: AppLanguage,
  onSelectTheme: (ThemeMode) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onSignInEmail: (email: String, password: String) -> Unit,
  onRegisterEmail: (first: String, last: String, username: String, email: String, password: String, phone: String) -> Unit,
  onSignInGoogle: () -> Unit,
  onForgotPassword: (email: String) -> Unit,
  onClearFeedback: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var isRegisterMode by rememberSaveable { mutableStateOf(false) }
  var firstName by rememberSaveable { mutableStateOf("") }
  var lastName by rememberSaveable { mutableStateOf("") }
  var username by rememberSaveable { mutableStateOf("") }
  var email by rememberSaveable { mutableStateOf("") }
  var password by rememberSaveable { mutableStateOf("") }
  var phone by rememberSaveable { mutableStateOf("") }
  var showPassword by rememberSaveable { mutableStateOf(false) }
  var localValidationError by rememberSaveable { mutableStateOf<String?>(null) }

  Box(
    modifier = modifier.fillMaxSize().imePadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 540.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Quick Language & Theme Bar for immediate LTR/RTL & Light/Dark access
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = {
            val next =
              when (currentLanguage) {
                AppLanguage.ARABIC -> AppLanguage.ENGLISH
                else -> AppLanguage.ARABIC
              }
            onSelectLanguage(next)
          },
          modifier = Modifier.heightIn(min = 48.dp).testTag("auth_language_toggle"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Language,
            contentDescription = stringResource(R.string.settings_language),
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.size(8.dp))
          Text(
            if (currentLanguage == AppLanguage.ARABIC) {
              stringResource(R.string.settings_lang_english)
            } else {
              stringResource(R.string.settings_lang_arabic)
            }
          )
        }

        IconButton(
          onClick = {
            val next = if (currentTheme == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
            onSelectTheme(next)
          },
          modifier = Modifier.size(48.dp).testTag("auth_theme_toggle"),
        ) {
          Icon(
            imageVector =
              if (currentTheme == ThemeMode.DARK) Icons.Outlined.LightMode
              else Icons.Outlined.DarkMode,
            contentDescription = stringResource(R.string.settings_theme),
          )
        }
      }

      // Sanctuary Hero Banner
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(176.dp)
            .clip(MaterialTheme.shapes.large),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_family_sanctuary_banner_1796682254340),
          contentDescription = stringResource(R.string.app_tagline),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(
                    Color.Transparent,
                    MaterialTheme.colorScheme.scrim.copy(alpha = 0.72f),
                  )
                )
              )
              .padding(20.dp),
          contentAlignment = Alignment.BottomStart,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
              )
            }
            Text(
              text = stringResource(R.string.app_subtitle),
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.9f),
            )
          }
        }
      }

      if (!isFirebaseConfigured) {
        Surface(
          color = MaterialTheme.colorScheme.tertiaryContainer,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth().testTag("spark_pending_banner"),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(R.string.auth_spark_banner_title),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Text(
              text = stringResource(R.string.auth_spark_banner_body),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
        }
      }

      // Sign In / Create Account Segmented Mode Switch
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = !isRegisterMode,
          onClick = {
            isRegisterMode = false
            localValidationError = null
            onClearFeedback()
          },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          modifier = Modifier.heightIn(min = 48.dp).testTag("auth_tab_sign_in"),
        ) {
          Text(stringResource(R.string.auth_tab_sign_in))
        }
        SegmentedButton(
          selected = isRegisterMode,
          onClick = {
            isRegisterMode = true
            localValidationError = null
            onClearFeedback()
          },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          modifier = Modifier.heightIn(min = 48.dp).testTag("auth_tab_register"),
        ) {
          Text(stringResource(R.string.auth_tab_register))
        }
      }

      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.auth_welcome_title),
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = stringResource(R.string.auth_welcome_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          if (isRegisterMode) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              OutlinedTextField(
                value = firstName,
                onValueChange = {
                  firstName = it
                  localValidationError = null
                },
                label = { Text(stringResource(R.string.auth_first_name)) },
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("auth_first_name_input"),
              )
              OutlinedTextField(
                value = lastName,
                onValueChange = {
                  lastName = it
                  localValidationError = null
                },
                label = { Text(stringResource(R.string.auth_last_name)) },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("auth_last_name_input"),
              )
            }

            OutlinedTextField(
              value = username,
              onValueChange = {
                username = it
                localValidationError = null
                onClearFeedback()
              },
              label = { Text(stringResource(R.string.auth_username)) },
              supportingText = { Text(stringResource(R.string.auth_username_hint)) },
              leadingIcon = { Icon(Icons.Outlined.AlternateEmail, contentDescription = null) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
              modifier = Modifier.fillMaxWidth().testTag("auth_username_input"),
            )
          }

          OutlinedTextField(
            value = email,
            onValueChange = {
              email = it
              localValidationError = null
              onClearFeedback()
            },
            label = { Text(stringResource(R.string.auth_email)) },
            leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
            singleLine = true,
            keyboardOptions =
              KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
          )

          OutlinedTextField(
            value = password,
            onValueChange = {
              password = it
              localValidationError = null
              onClearFeedback()
            },
            label = { Text(stringResource(R.string.auth_password)) },
            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
            trailingIcon = {
              IconButton(
                onClick = { showPassword = !showPassword },
                modifier = Modifier.size(48.dp),
              ) {
                Icon(
                  imageVector =
                    if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                  contentDescription = stringResource(R.string.auth_password),
                )
              }
            },
            visualTransformation =
              if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions =
              KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
          )

          if (isRegisterMode) {
            OutlinedTextField(
              value = phone,
              onValueChange = { phone = it },
              label = { Text(stringResource(R.string.auth_phone_optional)) },
              leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              modifier = Modifier.fillMaxWidth().testTag("auth_phone_input"),
            )
          }

          val activeError = localValidationError ?: errorMessage
          if (!activeError.isNullOrBlank()) {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth().testTag("auth_error_banner"),
            ) {
              Text(
                text = activeError,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp),
              )
            }
          }

          if (!statusMessage.isNullOrBlank()) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth().testTag("auth_status_banner"),
            ) {
              Text(
                text = statusMessage,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp),
              )
            }
          }

          Button(
            enabled = !isBusy,
            onClick = {
              val trimmedEmail = email.trim()
              if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                localValidationError = context.getString(R.string.auth_err_invalid_email)
                return@Button
              }
              if (password.length < 8) {
                localValidationError = context.getString(R.string.auth_err_short_password)
                return@Button
              }
              if (isRegisterMode && (firstName.isBlank() || lastName.isBlank())) {
                localValidationError = context.getString(R.string.auth_err_missing_name)
                return@Button
              }
              val normalizedUsername = UsernamePolicy.normalize(username)
              if (isRegisterMode && !UsernamePolicy.isValid(normalizedUsername)) {
                localValidationError = context.getString(R.string.auth_err_invalid_username)
                return@Button
              }
              if (!isFirebaseConfigured) {
                localValidationError = context.getString(R.string.auth_err_firebase_unconfigured)
                return@Button
              }
              if (isRegisterMode) {
                onRegisterEmail(
                  firstName.trim(),
                  lastName.trim(),
                  normalizedUsername,
                  trimmedEmail,
                  password,
                  phone.trim(),
                )
              } else {
                onSignInEmail(trimmedEmail, password)
              }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("auth_submit_button"),
          ) {
            if (isBusy) {
              CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
              )
            } else {
              Text(
                if (isRegisterMode) stringResource(R.string.auth_register_email)
                else stringResource(R.string.auth_sign_in_email)
              )
            }
          }

          if (!isRegisterMode) {
            TextButton(
              enabled = !isBusy,
              onClick = {
                val trimmedEmail = email.trim()
                if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                  localValidationError = context.getString(R.string.auth_err_invalid_email)
                } else if (!isFirebaseConfigured) {
                  localValidationError = context.getString(R.string.auth_err_firebase_unconfigured)
                } else {
                  onForgotPassword(trimmedEmail)
                }
              },
              modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp).testTag("auth_forgot_button"),
            ) {
              Text(stringResource(R.string.auth_forgot_password))
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            HorizontalDivider(modifier = Modifier.weight(1f))
            Text(
              text = stringResource(R.string.auth_or_divider),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(modifier = Modifier.weight(1f))
          }

          OutlinedButton(
            enabled = !isBusy,
            onClick = {
              if (!isFirebaseConfigured) {
                localValidationError = context.getString(R.string.auth_err_firebase_unconfigured)
              } else {
                onSignInGoogle()
              }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("auth_google_button"),
          ) {
            Text(stringResource(R.string.auth_continue_google))
          }
        }
      }
    }
  }
}

@Composable
fun ProfileCompletionCard(
  suggestedFirstName: String,
  suggestedLastName: String,
  email: String,
  isBusy: Boolean,
  errorMessage: String?,
  onSubmit: (first: String, last: String, username: String, phone: String) -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var firstName by rememberSaveable { mutableStateOf(suggestedFirstName) }
  var lastName by rememberSaveable { mutableStateOf(suggestedLastName) }
  var username by rememberSaveable { mutableStateOf("") }
  var phone by rememberSaveable { mutableStateOf("") }
  var localValidationError by rememberSaveable { mutableStateOf<String?>(null) }

  Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
    Card(
      modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
      shape = MaterialTheme.shapes.large,
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(R.string.auth_register_email),
          style = MaterialTheme.typography.titleLarge,
        )
        if (email.isNotBlank()) {
          Text(
            text = email,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        OutlinedTextField(
          value = firstName,
          onValueChange = {
            firstName = it
            localValidationError = null
          },
          label = { Text(stringResource(R.string.auth_first_name)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("complete_first_name"),
        )
        OutlinedTextField(
          value = lastName,
          onValueChange = {
            lastName = it
            localValidationError = null
          },
          label = { Text(stringResource(R.string.auth_last_name)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("complete_last_name"),
        )
        OutlinedTextField(
          value = username,
          onValueChange = {
            username = it
            localValidationError = null
          },
          label = { Text(stringResource(R.string.auth_username)) },
          supportingText = { Text(stringResource(R.string.auth_username_hint)) },
          leadingIcon = { Icon(Icons.Outlined.AlternateEmail, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("complete_username"),
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text(stringResource(R.string.auth_phone_optional)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("complete_phone"),
        )
        val shownError = localValidationError ?: errorMessage
        if (!shownError.isNullOrBlank()) {
          Text(
            text = shownError,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        }
        Button(
          enabled = !isBusy && firstName.isNotBlank() && lastName.isNotBlank() && username.isNotBlank(),
          onClick = {
            val normalized = UsernamePolicy.normalize(username)
            if (!UsernamePolicy.isValid(normalized)) {
              localValidationError = context.getString(R.string.auth_err_invalid_username)
              return@Button
            }
            onSubmit(firstName.trim(), lastName.trim(), normalized, phone.trim())
          },
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("complete_profile_submit"),
        ) {
          Text(stringResource(R.string.auth_register_email))
        }
        TextButton(
          onClick = onSignOut,
          modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp),
        ) {
          Text(stringResource(R.string.gate_sign_out))
        }
      }
    }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/ui/chat/ChatsTab.kt
```kotlin
package com.amka.ubayusuf.ui.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.ui.components.AmKaAvatar
import com.amka.ubayusuf.ui.theme.LocalAmKaDarkTheme
import com.amka.ubayusuf.ui.theme.OnlineIndicatorDark
import com.amka.ubayusuf.ui.theme.OnlineIndicatorLight
import com.amka.ubayusuf.ui.theme.ProvideAmKaWindowScope
import com.amka.ubayusuf.ui.theme.rememberAmKaWindowScope
import java.text.DateFormat
import java.util.Date

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.text.input.ImeAction
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.ContactLookupErrorReason
import com.amka.ubayusuf.ui.ContactLookupUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatsTab(
  isLocalVaultReady: Boolean,
  conversations: List<ConversationEntity>,
  familyOverviews: List<FamilyMemberOverview>,
  onOpenChatWithMember: (peerUid: String, peerName: String) -> Unit,
  modifier: Modifier = Modifier,
  ownUsername: String? = null,
  localContacts: List<LocalContact> = emptyList(),
  contactLookupState: ContactLookupUiState = ContactLookupUiState.Idle,
  onLookupContactByUsername: (String) -> Unit = {},
  onConfirmAddContact: (UserProfileDoc) -> Unit = {},
  onClearContactLookup: () -> Unit = {},
) {
  val membersByUid =
    remember(familyOverviews) {
      familyOverviews.associateBy { it.profile.uid }
    }
  val addedContactsWithoutThread =
    remember(localContacts, conversations) {
      val existingPeerUids = conversations.mapTo(HashSet()) { it.peerUid }
      localContacts.filter { it.uid !in existingPeerUids }
    }
  var showAddContactSheet by remember { mutableStateOf(false) }
  var usernameQuery by remember { mutableStateOf("") }

  Box(modifier = modifier.fillMaxSize()) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 600.dp).fillMaxSize().testTag("chats_list"),
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (!isLocalVaultReady) {
          item(key = "vault_error_banner") {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = MaterialTheme.shapes.medium,
              modifier = Modifier.fillMaxWidth().testTag("vault_error_banner"),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ErrorOutline,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                  text = stringResource(R.string.chats_vault_error),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
              }
            }
          }
        }

        if (ownUsername.isNullOrBlank()) {
          item(key = "set_username_hint_banner") {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = MaterialTheme.shapes.medium,
              modifier = Modifier.fillMaxWidth().testTag("chats_set_username_banner"),
            ) {
              Text(
                text = stringResource(R.string.chats_add_contact_set_username_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(14.dp),
              )
            }
          }
        }

        if (conversations.isEmpty() && addedContactsWithoutThread.isEmpty()) {
          item(key = "chats_empty_card") {
            Card(
              modifier = Modifier.fillMaxWidth().padding(top = 24.dp).testTag("chats_vault_card"),
              shape = MaterialTheme.shapes.large,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
              Column(
                modifier = Modifier.padding(28.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Surface(
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.primaryContainer,
                  modifier = Modifier.size(64.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.Chat,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.size(30.dp),
                    )
                  }
                }
                Text(
                  text = stringResource(R.string.chats_empty_title),
                  style = MaterialTheme.typography.headlineSmall,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = stringResource(R.string.chats_empty_body),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = stringResource(R.string.chats_tap_member_hint),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        } else {
          if (conversations.isNotEmpty()) {
            items(conversations, key = { it.conversationId }) { conv ->
              val peerOverview = membersByUid[conv.peerUid]
              val peerProfile = peerOverview?.profile
              val displayName =
                peerProfile?.fullName?.ifBlank { null }
                  ?: conv.peerNameSnapshot.ifBlank { conv.peerUid }
              val peerIsOnline =
                peerOverview?.isOnline == true && peerProfile?.hideOnlineStatus == false
              val peerLastSeenAtMs =
                if (peerProfile?.hideLastSeen == false) peerOverview.lastSeenAtMs else null
              ConversationRow(
                conversation = conv,
                displayName = displayName,
                firstName = peerProfile?.firstName,
                photoUrl = peerProfile?.photoUrl,
                isOnline = peerIsOnline,
                lastSeenAtMs = peerLastSeenAtMs,
                onClick = { onOpenChatWithMember(conv.peerUid, displayName) },
              )
            }
          }

          if (addedContactsWithoutThread.isNotEmpty()) {
            item(key = "added_contacts_header") {
              Text(
                text = stringResource(R.string.chats_add_contact_contacts_header),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp).testTag("chats_added_contacts_header"),
              )
            }
            items(addedContactsWithoutThread, key = { "contact_${it.uid}" }) { contact ->
              val peerOverview = membersByUid[contact.uid]
              val peerProfile = peerOverview?.profile
              val displayName = peerProfile?.fullName?.ifBlank { null } ?: contact.fullName
              val peerIsOnline =
                peerOverview?.isOnline == true && peerProfile?.hideOnlineStatus == false
              val peerLastSeenAtMs =
                if (peerProfile?.hideLastSeen == false) peerOverview.lastSeenAtMs else null
              AddedContactRow(
                contact = contact,
                displayName = displayName,
                firstName = peerProfile?.firstName ?: contact.firstName,
                photoUrl = peerProfile?.photoUrl ?: contact.photoUrl,
                isOnline = peerIsOnline,
                lastSeenAtMs = peerLastSeenAtMs,
                onClick = { onOpenChatWithMember(contact.uid, displayName) },
              )
            }
          }
        }
      }
    }

    FloatingActionButton(
      onClick = {
        usernameQuery = ""
        onClearContactLookup()
        showAddContactSheet = true
      },
      shape = CircleShape,
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
      modifier =
        Modifier.align(Alignment.BottomEnd)
          .padding(20.dp)
          .testTag("chats_new_chat_fab"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = stringResource(R.string.chats_add_contact),
      )
    }
  }

  if (showAddContactSheet) {
    val windowScope = rememberAmKaWindowScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ProvideAmKaWindowScope(windowScope) {
      ModalBottomSheet(
        onDismissRequest = {
          showAddContactSheet = false
          onClearContactLookup()
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
      ) {
        ProvideAmKaWindowScope(windowScope) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
                .testTag("add_contact_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 4.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = stringResource(R.string.chats_add_contact),
                style = MaterialTheme.typography.titleLarge,
              )
              Text(
                text = stringResource(R.string.chats_add_contact_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

            if (ownUsername.isNullOrBlank()) {
              Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().testTag("add_contact_own_username_warning"),
              ) {
                Text(
                  text = stringResource(R.string.chats_add_contact_set_username_hint),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.padding(12.dp),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = usernameQuery,
                onValueChange = {
                  usernameQuery = it
                  if (contactLookupState !is ContactLookupUiState.Idle) {
                    onClearContactLookup()
                  }
                },
                label = { Text(stringResource(R.string.chats_add_contact_username_label)) },
                leadingIcon = { Icon(Icons.Outlined.AlternateEmail, contentDescription = null) },
                singleLine = true,
                enabled = !ownUsername.isNullOrBlank(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions =
                  KeyboardActions(
                    onSearch = {
                      if (!ownUsername.isNullOrBlank() && usernameQuery.isNotBlank()) {
                        onLookupContactByUsername(usernameQuery)
                      }
                    }
                  ),
                modifier = Modifier.weight(1f).testTag("add_contact_username_input"),
              )
              Button(
                enabled =
                  !ownUsername.isNullOrBlank() &&
                    usernameQuery.isNotBlank() &&
                    contactLookupState !is ContactLookupUiState.Searching,
                onClick = { onLookupContactByUsername(usernameQuery) },
                modifier = Modifier.heightIn(min = 52.dp).testTag("add_contact_search_button"),
              ) {
                Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.chats_add_contact_search))
              }
            }

            when (val lookup = contactLookupState) {
              ContactLookupUiState.Idle -> Unit
              ContactLookupUiState.Searching -> {
                Box(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
              }
              is ContactLookupUiState.Error -> {
                val errorText =
                  when (lookup.reason) {
                    ContactLookupErrorReason.NOT_FOUND ->
                      stringResource(R.string.chats_add_contact_err_not_found)
                    ContactLookupErrorReason.UNAPPROVED ->
                      stringResource(R.string.chats_add_contact_err_unapproved)
                    ContactLookupErrorReason.SELF_NOT_ALLOWED ->
                      stringResource(R.string.chats_add_contact_err_self)
                    ContactLookupErrorReason.BLOCKED_OR_UNAUTHORIZED ->
                      stringResource(R.string.chats_add_contact_err_blocked)
                    ContactLookupErrorReason.OWN_USERNAME_REQUIRED ->
                      stringResource(R.string.chats_add_contact_err_own_username_required)
                    ContactLookupErrorReason.INVALID_FORMAT ->
                      stringResource(R.string.auth_err_invalid_username)
                    ContactLookupErrorReason.GENERIC ->
                      lookup.detail ?: stringResource(R.string.chats_add_contact_err_not_found)
                  }
                Surface(
                  color = MaterialTheme.colorScheme.errorContainer,
                  shape = MaterialTheme.shapes.medium,
                  modifier = Modifier.fillMaxWidth().testTag("add_contact_error_banner"),
                ) {
                  Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                  )
                }
              }
              is ContactLookupUiState.Found -> {
                val found = lookup.profile
                Card(
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                  shape = MaterialTheme.shapes.medium,
                  modifier = Modifier.fillMaxWidth().testTag("add_contact_result_card"),
                ) {
                  Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                      AmKaAvatar(
                        uid = found.uid,
                        displayName = found.fullName,
                        firstName = found.firstName,
                        photoUrl = found.photoUrl,
                        size = 48.dp,
                      )
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = found.fullName,
                          style = MaterialTheme.typography.titleMedium,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        found.username?.let { uname ->
                          Text(
                            text = "@$uname",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }
                    }
                    Button(
                      onClick = {
                        showAddContactSheet = false
                        onConfirmAddContact(found)
                      },
                      modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("add_contact_confirm_button"),
                    ) {
                      Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                      Spacer(Modifier.size(8.dp))
                      Text(stringResource(R.string.chats_add_contact_confirm))
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AddedContactRow(
  contact: LocalContact,
  displayName: String,
  firstName: String?,
  photoUrl: String?,
  isOnline: Boolean,
  lastSeenAtMs: Long?,
  onClick: () -> Unit,
) {
  val onlineDotColor =
    if (LocalAmKaDarkTheme.current) OnlineIndicatorDark else OnlineIndicatorLight
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = MaterialTheme.shapes.medium,
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .testTag("added_contact_row_${contact.uid}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp).fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(modifier = Modifier.size(46.dp)) {
        AmKaAvatar(
          uid = contact.uid,
          displayName = displayName,
          firstName = firstName,
          photoUrl = photoUrl,
          size = 46.dp,
        )
        if (isOnline) {
          Box(
            modifier =
              Modifier.align(Alignment.BottomEnd)
                .size(12.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(2.dp)
          ) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .clip(CircleShape)
                  .background(onlineDotColor)
            )
          }
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = displayName,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        val subtitle =
          when {
            isOnline -> "@${contact.username} • ${stringResource(R.string.family_status_online)}"
            lastSeenAtMs != null -> "@${contact.username} • ${formatLastSeenText(lastSeenAtMs)}"
            else -> "@${contact.username}"
          }
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = if (isOnline) onlineDotColor else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun ConversationRow(
  conversation: ConversationEntity,
  displayName: String,
  firstName: String?,
  photoUrl: String?,
  isOnline: Boolean,
  lastSeenAtMs: Long?,
  onClick: () -> Unit,
) {
  val timeText =
    remember(conversation.lastMessageAtMs) {
      if (conversation.lastMessageAtMs <= 0L) ""
      else DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(conversation.lastMessageAtMs))
    }
  val onlineDotColor =
    if (LocalAmKaDarkTheme.current) OnlineIndicatorDark else OnlineIndicatorLight

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = MaterialTheme.shapes.medium,
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .testTag("conversation_row_${conversation.peerUid}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp).fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(modifier = Modifier.size(52.dp)) {
        AmKaAvatar(
          uid = conversation.peerUid,
          displayName = displayName,
          firstName = firstName,
          photoUrl = photoUrl,
          size = 52.dp,
        )
        if (isOnline) {
          Box(
            modifier =
              Modifier.align(Alignment.BottomEnd)
                .size(14.dp)
                .testTag("chats_online_dot_${conversation.peerUid}")
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(2.dp)
          ) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .clip(CircleShape)
                  .background(onlineDotColor)
            )
          }
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = displayName,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          if (timeText.isNotEmpty()) {
            Text(
              text = timeText,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val previewText =
            when {
              conversation.lastMessagePreview.isNotBlank() -> conversation.lastMessagePreview
              isOnline -> stringResource(R.string.family_status_online)
              lastSeenAtMs != null -> formatLastSeenText(lastSeenAtMs)
              else -> stringResource(R.string.chats_no_messages_yet)
            }
          val previewColor =
            if (conversation.lastMessagePreview.isBlank() && isOnline) onlineDotColor
            else MaterialTheme.colorScheme.onSurfaceVariant
          Text(
            text = previewText,
            style = MaterialTheme.typography.bodyMedium,
            color = previewColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (conversation.peerIdentityChanged) {
              Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = stringResource(R.string.chat_identity_changed_title),
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp),
              )
            }
            if (conversation.unreadCount > 0) {
              Badge { Text(conversation.unreadCount.toString()) }
            }
          }
        }
      }
    }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/ui/chat/ConversationScreen.kt
```kotlin
package com.amka.ubayusuf.ui.chat

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.amka.ubayusuf.R
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.messaging.LocalAttachmentStorage
import com.amka.ubayusuf.data.messaging.SafetyNumberInfo
import com.amka.ubayusuf.ui.components.AmKaAvatar
import com.amka.ubayusuf.ui.theme.AmKaAlertDialog
import com.amka.ubayusuf.ui.theme.LocalAmKaDarkTheme
import com.amka.ubayusuf.ui.theme.OnlineIndicatorDark
import com.amka.ubayusuf.ui.theme.OnlineIndicatorLight
import com.amka.ubayusuf.ui.theme.ProvideAmKaWindowScope
import com.amka.ubayusuf.ui.theme.rememberAmKaWindowScope
import java.io.File
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

data class PendingAttachmentPreview(
  val fileName: String,
  val mimeType: String,
  val sizeBytes: Long,
  val isImage: Boolean,
  val previewUri: String? = null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
  selfUid: String,
  peerName: String,
  conversation: ConversationEntity?,
  messages: List<MessageEntity>,
  safetyNumberInfo: SafetyNumberInfo?,
  isBusy: Boolean,
  errorMessage: String?,
  onBack: () -> Unit,
  onSendMessage: (String) -> Unit,
  onSelectExpiryMs: (Long) -> Unit,
  onOpenSafetyDialog: () -> Unit,
  onAcceptOrVerifyIdentity: () -> Unit,
  onClearFeedback: () -> Unit,
  modifier: Modifier = Modifier,
  onDraftChanged: (String) -> Unit = {},
  pendingAttachment: PendingAttachmentPreview? = null,
  onPickAttachmentUri: (Uri, Boolean) -> Unit = { _, _ -> },
  onClearPendingAttachment: () -> Unit = {},
  onOpenDocument: (String, String?) -> Unit = { _, _ -> },
  peerUid: String = conversation?.peerUid.orEmpty(),
  peerFirstName: String? = null,
  peerPhotoUrl: String? = null,
  peerIsOnline: Boolean = false,
  peerLastSeenAtMs: Long? = null,
  isPeerTyping: Boolean = false,
  navigationInsets: WindowInsets = WindowInsets.navigationBars,
  imeInsets: WindowInsets = WindowInsets.ime,
) {
  BackHandler(onBack = onBack)

  var draft by rememberSaveable { mutableStateOf("") }
  var showOverflowMenu by remember { mutableStateOf(false) }
  var showAttachMenu by remember { mutableStateOf(false) }
  var showExpiryDialog by remember { mutableStateOf(false) }
  var showSafetyDialog by remember { mutableStateOf(false) }
  var fullscreenImageMessage by remember { mutableStateOf<MessageEntity?>(null) }
  val listState = rememberLazyListState()
  val snackbarHostState = remember { SnackbarHostState() }
  val windowScope = rememberAmKaWindowScope()

  val hasActivityResultRegistry = LocalActivityResultRegistryOwner.current != null
  val photoPickerLauncher =
    if (hasActivityResultRegistry) {
      rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
          if (uri != null) {
            onPickAttachmentUri(uri, true)
          }
        },
      )
    } else {
      null
    }

  val documentPickerLauncher =
    if (hasActivityResultRegistry) {
      rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
          if (uri != null) {
            onPickAttachmentUri(uri, false)
          }
        },
      )
    } else {
      null
    }

  val density = LocalDensity.current
  val combinedBottomInsets = navigationInsets.union(imeInsets)
  val imeBottomPx = imeInsets.getBottom(density)
  val isImeOpen = imeBottomPx > 0

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.lastIndex)
    }
  }

  LaunchedEffect(isImeOpen) {
    if (isImeOpen && messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.lastIndex)
    }
  }

  LaunchedEffect(errorMessage) {
    val msg = errorMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    onClearFeedback()
  }

  val activeExpiryMs = conversation?.defaultExpiryMs ?: ConversationEntity.DEFAULT_EPHEMERAL_MS
  val activeExpiryLabel =
    when (activeExpiryMs) {
      5L * 60L * 1000L -> stringResource(R.string.chat_expiry_5m)
      24L * 60L * 60L * 1000L -> stringResource(R.string.chat_expiry_24h)
      ConversationEntity.MAX_SPARK_RELAY_MS -> stringResource(R.string.chat_expiry_29d)
      else -> stringResource(R.string.chat_expiry_7d)
    }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    // Handle only top & horizontal insets on Scaffold so bottom IME + nav bar are handled
    // once by the composer Spacer below (preventing double-IME padding that pushes the bar up).
    contentWindowInsets =
      WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
    snackbarHost = {
      Box(
        modifier =
          Modifier.windowInsetsPadding(
            combinedBottomInsets.only(WindowInsetsSides.Bottom)
          )
      ) {
        SnackbarHost(snackbarHostState)
      }
    },
    topBar = {
      Column(modifier = Modifier.fillMaxWidth().testTag("conversation_top_bar")) {
        TopAppBar(
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surface,
              titleContentColor = MaterialTheme.colorScheme.onSurface,
            ),
          navigationIcon = {
            IconButton(
              onClick = onBack,
              modifier = Modifier.size(48.dp).testTag("conversation_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.chat_back),
              )
            }
          },
          title = {
            val isDark = LocalAmKaDarkTheme.current
            val onlineDotColor = if (isDark) OnlineIndicatorDark else OnlineIndicatorLight
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(modifier = Modifier.size(38.dp)) {
                AmKaAvatar(
                  uid = peerUid.ifBlank { peerName },
                  displayName = peerName,
                  firstName = peerFirstName,
                  photoUrl = peerPhotoUrl,
                  size = 38.dp,
                  modifier = Modifier.testTag("conversation_peer_avatar"),
                )
                if (peerIsOnline) {
                  Box(
                    modifier =
                      Modifier.align(Alignment.BottomEnd)
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(1.5.dp)
                        .testTag("conversation_peer_online_dot")
                  ) {
                    Box(
                      modifier =
                        Modifier.fillMaxSize()
                          .clip(CircleShape)
                          .background(onlineDotColor)
                    )
                  }
                }
              }
              Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = peerName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  if (activeExpiryMs > 0L) {
                    Icon(
                      imageVector = Icons.Rounded.Timer,
                      contentDescription = activeExpiryLabel,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                      modifier = Modifier.size(14.dp).testTag("conversation_header_timer_icon"),
                    )
                  }
                }
                val subtitleText =
                  when {
                    isPeerTyping -> stringResource(R.string.chat_typing)
                    peerIsOnline -> stringResource(R.string.family_status_online)
                    peerLastSeenAtMs != null -> formatLastSeenText(peerLastSeenAtMs)
                    safetyNumberInfo?.verified == true -> stringResource(R.string.chat_verified_badge)
                    else -> stringResource(R.string.chat_e2ee_badge)
                  }
                val subtitleColor =
                  when {
                    conversation?.peerIdentityChanged == true -> MaterialTheme.colorScheme.error
                    isPeerTyping -> MaterialTheme.colorScheme.primary
                    peerIsOnline -> onlineDotColor
                    peerLastSeenAtMs != null -> MaterialTheme.colorScheme.onSurfaceVariant
                    else -> MaterialTheme.colorScheme.primary
                  }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector =
                      if (safetyNumberInfo?.verified == true) Icons.Rounded.VerifiedUser
                      else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint =
                      if (conversation?.peerIdentityChanged == true) MaterialTheme.colorScheme.error
                      else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(12.dp),
                  )
                  Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.labelSmall,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("conversation_header_subtitle"),
                  )
                }
              }
            }
          },
          actions = {
            Box {
              IconButton(
                onClick = { showOverflowMenu = true },
                modifier = Modifier.size(48.dp).testTag("conversation_more_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.MoreVert,
                  contentDescription = stringResource(R.string.chat_more_options),
                )
              }
              DropdownMenu(
                expanded = showOverflowMenu,
                onDismissRequest = { showOverflowMenu = false },
                modifier = Modifier.testTag("conversation_overflow_menu"),
              ) {
                ProvideAmKaWindowScope(windowScope) {
                  DropdownMenuItem(
                    leadingIcon = {
                      Icon(
                        imageVector =
                          if (safetyNumberInfo?.verified == true) Icons.Rounded.VerifiedUser
                          else Icons.Rounded.Shield,
                        contentDescription = null,
                        tint =
                          if (conversation?.peerIdentityChanged == true) MaterialTheme.colorScheme.error
                          else MaterialTheme.colorScheme.primary,
                      )
                    },
                    text = {
                      Text(
                        text = stringResource(R.string.chat_safety_number_menu),
                        style = MaterialTheme.typography.bodyMedium,
                      )
                    },
                    onClick = {
                      showOverflowMenu = false
                      onOpenSafetyDialog()
                      showSafetyDialog = true
                    },
                    modifier = Modifier.testTag("menu_safety_number"),
                  )
                  DropdownMenuItem(
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                      )
                    },
                    text = {
                      Column {
                        Text(
                          text = stringResource(R.string.chat_expiry_label),
                          style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                          text = activeExpiryLabel,
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    },
                    onClick = {
                      showOverflowMenu = false
                      showExpiryDialog = true
                    },
                    modifier = Modifier.testTag("menu_disappearing_messages"),
                  )
                }
              }
            }
          },
        )
        HorizontalDivider(
          thickness = 0.5.dp,
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
        )
      }
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .consumeWindowInsets(innerPadding),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      if (conversation?.peerIdentityChanged == true) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
          shape = MaterialTheme.shapes.medium,
          modifier =
            Modifier.widthIn(max = 600.dp)
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp)
              .testTag("conversation_identity_changed_banner"),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
              )
              Text(
                text = stringResource(R.string.chat_identity_changed_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
              )
            }
            val warningBody = stringResource(R.string.chat_identity_changed_body, peerName)
            Text(
              text = warningBody,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
            OutlinedButton(
              onClick = onAcceptOrVerifyIdentity,
              modifier = Modifier.heightIn(min = 48.dp).testTag("accept_new_key_button"),
            ) {
              Text(
                text = stringResource(R.string.chat_accept_new_key),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }

      LazyColumn(
        state = listState,
        modifier =
          Modifier.weight(1f)
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .testTag("messages_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (messages.isEmpty()) {
          item(key = "empty_conversation_state") {
            Box(
              modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.widthIn(max = 360.dp).testTag("conversation_empty_card"),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Shield,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.size(22.dp),
                    )
                  }
                  Text(
                    text = stringResource(R.string.chats_no_messages_yet),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                  )
                  Text(
                    text = stringResource(R.string.chat_empty_subtitle, peerName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
          }
        } else {
            items(messages, key = { it.messageId }) { msg ->
            val isMine = msg.senderUid == selfUid
            MessageBubble(
              message = msg,
              isMine = isMine,
              onPreviewImage = { fullscreenImageMessage = msg },
              onOpenDocument = onOpenDocument,
            )
          }
        }
      }

      // Composer anchored strictly at the bottom of the Column, directly above navigation bar / IME.
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
          )
          AnimatedVisibility(visible = pendingAttachment != null) {
            pendingAttachment?.let { attachment ->
              ComposerAttachmentPreviewCard(
                attachment = attachment,
                onClear = onClearPendingAttachment,
              )
            }
          }
          Row(
            modifier =
              Modifier.widthIn(max = 600.dp)
                .fillMaxWidth()
                .testTag("conversation_composer_bar")
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box {
              IconButton(
                enabled = !isBusy,
                onClick = { showAttachMenu = true },
                modifier = Modifier.size(48.dp).testTag("attach_file_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.AttachFile,
                  contentDescription = stringResource(R.string.chat_attach),
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
              DropdownMenu(
                expanded = showAttachMenu,
                onDismissRequest = { showAttachMenu = false },
                modifier = Modifier.testTag("attachment_picker_menu"),
              ) {
                ProvideAmKaWindowScope(windowScope) {
                  DropdownMenuItem(
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                      )
                    },
                    text = {
                      Text(
                        text = stringResource(R.string.chat_attach_image),
                        style = MaterialTheme.typography.bodyMedium,
                      )
                    },
                    onClick = {
                      showAttachMenu = false
                      photoPickerLauncher?.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                      )
                    },
                    modifier = Modifier.testTag("attach_option_image"),
                  )
                  DropdownMenuItem(
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                      )
                    },
                    text = {
                      Text(
                        text = stringResource(R.string.chat_attach_document),
                        style = MaterialTheme.typography.bodyMedium,
                      )
                    },
                    onClick = {
                      showAttachMenu = false
                      documentPickerLauncher?.launch(arrayOf("*/*"))
                    },
                    modifier = Modifier.testTag("attach_option_document"),
                  )
                }
              }
            }

            TextField(
              value = draft,
              onValueChange = {
                draft = it
                onDraftChanged(it)
              },
              placeholder = {
                Text(
                  text = stringResource(R.string.chat_input_hint),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              },
              textStyle = MaterialTheme.typography.bodyLarge,
              keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
              maxLines = 4,
              shape = RoundedCornerShape(24.dp),
              colors =
                TextFieldDefaults.colors(
                  focusedTextColor = MaterialTheme.colorScheme.onSurface,
                  unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                  focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                  unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                  disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                  focusedIndicatorColor = Color.Transparent,
                  unfocusedIndicatorColor = Color.Transparent,
                  disabledIndicatorColor = Color.Transparent,
                ),
              modifier =
                Modifier.weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("message_input_field"),
            )
            FilledIconButton(
              enabled = (draft.isNotBlank() || pendingAttachment != null) && !isBusy,
              onClick = {
                val payload = draft.trim()
                if (payload.isNotEmpty() || pendingAttachment != null) {
                  draft = ""
                  onSendMessage(payload)
                }
              },
              shape = CircleShape,
              colors =
                IconButtonDefaults.filledIconButtonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                  disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                ),
              modifier = Modifier.size(48.dp).testTag("send_message_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = stringResource(R.string.chat_send),
              )
            }
          }
          Spacer(
            modifier = Modifier.windowInsetsBottomHeight(combinedBottomInsets)
          )
        }
      }
    }
  }

  if (showExpiryDialog) {
    val options =
      listOf(
        Triple(5L * 60L * 1000L, R.string.chat_expiry_5m, "expiry_option_5m"),
        Triple(24L * 60L * 60L * 1000L, R.string.chat_expiry_24h, "expiry_option_24h"),
        Triple(ConversationEntity.DEFAULT_EPHEMERAL_MS, R.string.chat_expiry_7d, "expiry_option_7d"),
        Triple(ConversationEntity.MAX_SPARK_RELAY_MS, R.string.chat_expiry_29d, "expiry_option_29d"),
      )
    AmKaAlertDialog(
      onDismissRequest = { showExpiryDialog = false },
      title = {
        Text(stringResource(R.string.chat_expiry_label))
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          options.forEach { (ms, labelRes, tag) ->
            val selected = activeExpiryMs == ms
            Surface(
              color =
                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                else Color.Transparent,
              shape = MaterialTheme.shapes.small,
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .clip(MaterialTheme.shapes.small)
                  .clickable {
                    showExpiryDialog = false
                    onSelectExpiryMs(ms)
                  }
                  .testTag(tag),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = stringResource(labelRes),
                  style =
                    if (selected) MaterialTheme.typography.labelLarge
                    else MaterialTheme.typography.bodyMedium,
                  color =
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface,
                )
                if (selected) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      },
      confirmButton = {},
      dismissButton = {
        TextButton(
          onClick = { showExpiryDialog = false },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(stringResource(R.string.common_close))
        }
      },
    )
  }

  if (showSafetyDialog) {
    AmKaAlertDialog(
      onDismissRequest = { showSafetyDialog = false },
      title = {
        Text(stringResource(R.string.chat_safety_number_title))
      },
      text = {
        Column(
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.testTag("safety_number_dialog"),
        ) {
          Text(
            text = stringResource(R.string.chat_safety_number_body, peerName),
            style = MaterialTheme.typography.bodyMedium,
          )
          if (safetyNumberInfo == null) {
            Text(
              text = stringResource(R.string.chat_safety_number_pending),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            val grouped =
              remember(safetyNumberInfo.formattedNumber) {
                safetyNumberInfo.formattedNumber.chunked(5).chunked(4).joinToString("\n") {
                  it.joinToString("  ")
                }
              }
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = MaterialTheme.shapes.medium,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = grouped,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(14.dp),
              )
            }
          }
        }
      },
      confirmButton = {
        if (safetyNumberInfo != null && !safetyNumberInfo.verified) {
          Button(
            onClick = {
              onAcceptOrVerifyIdentity()
              showSafetyDialog = false
            },
            modifier = Modifier.heightIn(min = 48.dp).testTag("verify_safety_number_button"),
          ) {
            Text(stringResource(R.string.chat_verify_identity))
          }
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showSafetyDialog = false },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(stringResource(R.string.common_close))
        }
      },
    )
  }

  fullscreenImageMessage?.let { imageMsg ->
    val imageFile = imageMsg.localMediaPath?.let(::File)?.takeIf { it.exists() }
    Dialog(
      onDismissRequest = { fullscreenImageMessage = null },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Surface(
        color = Color.Black.copy(alpha = 0.94f),
        modifier = Modifier.fillMaxSize().testTag("fullscreen_image_dialog"),
      ) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
          if (imageFile != null) {
            AsyncImage(
              model = imageFile,
              contentDescription = stringResource(R.string.chat_attachment_image_preview),
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize().align(Alignment.Center),
            )
          }
          IconButton(
            onClick = { fullscreenImageMessage = null },
            modifier =
              Modifier.align(Alignment.TopEnd)
                .padding(top = 12.dp)
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f))
                .testTag("fullscreen_image_close"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.common_close),
              tint = Color.White,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ComposerAttachmentPreviewCard(
  attachment: PendingAttachmentPreview,
  onClear: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    shape = MaterialTheme.shapes.medium,
    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
    modifier =
      Modifier.widthIn(max = 600.dp)
        .fillMaxWidth()
        .padding(start = 12.dp, end = 12.dp, top = 8.dp)
        .testTag("attachment_preview_card"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      val uriModel = remember(attachment.previewUri) { attachment.previewUri?.let(Uri::parse) }
      if (attachment.isImage && uriModel != null) {
        AsyncImage(
          model = uriModel,
          contentDescription = stringResource(R.string.chat_attachment_image_preview),
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.size(48.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(MaterialTheme.colorScheme.primaryContainer)
              .testTag("attachment_preview_thumbnail"),
        )
      } else {
        Box(
          modifier =
            Modifier.size(48.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (attachment.isImage) Icons.Rounded.Image else Icons.Rounded.Description,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = attachment.fileName,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("attachment_preview_filename"),
        )
        Text(
          text = LocalAttachmentStorage.formatFileSize(attachment.sizeBytes),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("attachment_preview_size"),
        )
      }

      IconButton(
        onClick = onClear,
        modifier = Modifier.size(48.dp).testTag("attachment_preview_remove"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = stringResource(R.string.chat_attach_remove),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun MessageBubble(
  message: MessageEntity,
  isMine: Boolean,
  onPreviewImage: () -> Unit = {},
  onOpenDocument: (String, String?) -> Unit = { _, _ -> },
) {
  val timeText =
    remember(message.sentAtMs) {
      DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(message.sentAtMs))
    }

  val containerColor =
    if (isMine) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surface
  val contentColor =
    if (isMine) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurface
  val bubbleBorder =
    if (isMine) null
    else BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
  val bubbleShape =
    RoundedCornerShape(
      topStart = 20.dp,
      topEnd = 20.dp,
      bottomEnd = if (isMine) 6.dp else 20.dp,
      bottomStart = if (isMine) 20.dp else 6.dp,
    )

  val hasAttachment = !message.mediaType.isNullOrBlank()
  val isImage = message.mediaType?.startsWith("image/", ignoreCase = true) == true
  val mediaFile = remember(message.localMediaPath) { message.localMediaPath?.let(::File) }

  Box(
    modifier = Modifier.fillMaxWidth().testTag("message_bubble_${message.messageId}"),
    contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart,
  ) {
    Surface(
      color = containerColor,
      contentColor = contentColor,
      tonalElevation = if (isMine) 0.dp else 2.dp,
      shadowElevation = 1.dp,
      border = bubbleBorder,
      shape = bubbleShape,
      modifier = Modifier.widthIn(min = 96.dp, max = 310.dp),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        if (hasAttachment && isImage) {
          if (mediaFile != null && mediaFile.exists()) {
            AsyncImage(
              model = mediaFile,
              contentDescription = stringResource(R.string.chat_attachment_photo_label),
              contentScale = ContentScale.Crop,
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 120.dp, max = 240.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .clickable(onClick = onPreviewImage)
                  .testTag("message_image_${message.messageId}"),
            )
          } else {
            Surface(
              color = contentColor.copy(alpha = 0.08f),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(imageVector = Icons.Rounded.Image, contentDescription = null)
                Text(
                  text = stringResource(R.string.chat_attachment_photo_label),
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
          }
        } else if (hasAttachment) {
          val fileName = mediaFile?.name ?: stringResource(R.string.chat_attach_document)
          val fileSize =
            mediaFile?.takeIf { it.exists() }?.length()?.let(LocalAttachmentStorage::formatFileSize)
          Surface(
            color = contentColor.copy(alpha = 0.08f),
            shape = RoundedCornerShape(12.dp),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(enabled = !message.localMediaPath.isNullOrBlank()) {
                  message.localMediaPath?.let { path -> onOpenDocument(path, message.mediaType) }
                }
                .testTag("message_document_${message.messageId}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Description,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
              }
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text = fileName,
                  style = MaterialTheme.typography.titleSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text =
                    listOfNotNull(fileSize, stringResource(R.string.chat_attachment_open_hint))
                      .joinToString(" • "),
                  style = MaterialTheme.typography.labelSmall,
                  color = contentColor.copy(alpha = 0.72f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = stringResource(R.string.chat_attachment_open_hint),
                tint = contentColor.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        if (message.bodyText.isNotBlank()) {
          Text(
            text = message.bodyText,
            style = MaterialTheme.typography.bodyLarge,
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.End,
          modifier = Modifier.align(Alignment.End),
        ) {
          Text(
            text = timeText,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor.copy(alpha = 0.72f),
          )
          if (isMine) {
            Spacer(Modifier.width(4.dp))
            val statusIcon =
              when (message.deliveryStatus) {
                MessageEntity.STATUS_SENDING -> Icons.Rounded.Schedule
                MessageEntity.STATUS_DELIVERED,
                MessageEntity.STATUS_READ -> Icons.Rounded.DoneAll
                MessageEntity.STATUS_FAILED -> Icons.Rounded.ErrorOutline
                else -> Icons.Rounded.Done
              }
            val statusTint =
              when (message.deliveryStatus) {
                MessageEntity.STATUS_READ -> MaterialTheme.colorScheme.primary
                MessageEntity.STATUS_FAILED -> MaterialTheme.colorScheme.error
                else -> contentColor.copy(alpha = 0.72f)
              }
            Icon(
              imageVector = statusIcon,
              contentDescription = message.deliveryStatus,
              tint = statusTint,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun formatLastSeenText(lastSeenAtMs: Long): String {
  val nowMs = System.currentTimeMillis()
  if (nowMs - lastSeenAtMs < 60_000L) {
    return stringResource(R.string.chat_last_seen_just_now)
  }
  val targetCal = Calendar.getInstance().apply { timeInMillis = lastSeenAtMs }
  val todayCal = Calendar.getInstance().apply { timeInMillis = nowMs }
  val yesterdayCal =
    Calendar.getInstance().apply {
      timeInMillis = nowMs
      add(Calendar.DAY_OF_YEAR, -1)
    }
  val timeText =
    remember(lastSeenAtMs) {
      DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(lastSeenAtMs))
    }
  return when {
    targetCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
      targetCal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR) ->
      stringResource(R.string.chat_last_seen_at, timeText)
    targetCal.get(Calendar.YEAR) == yesterdayCal.get(Calendar.YEAR) &&
      targetCal.get(Calendar.DAY_OF_YEAR) == yesterdayCal.get(Calendar.DAY_OF_YEAR) ->
      stringResource(R.string.chat_last_seen_yesterday, timeText)
    else -> {
      val dateText =
        remember(lastSeenAtMs) {
          DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(lastSeenAtMs))
        }
      stringResource(R.string.chat_last_seen_at, dateText)
    }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/ui/components/AmKaAvatar.kt
```kotlin
package com.amka.ubayusuf.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.amka.ubayusuf.ui.theme.AmKaAvatarDarkPalette
import com.amka.ubayusuf.ui.theme.AmKaAvatarLightPalette
import com.amka.ubayusuf.ui.theme.AvatarColorPair
import com.amka.ubayusuf.ui.theme.LocalAmKaDarkTheme
import java.util.Locale

fun resolveAvatarInitial(
  firstName: String?,
  displayName: String?,
): String {
  val source =
    firstName?.trim()?.takeIf { it.isNotEmpty() }
      ?: displayName?.trim()?.takeIf { it.isNotEmpty() }
      ?: return "?"
  val firstCodePoint = source.codePointAt(0)
  return String(Character.toChars(firstCodePoint)).uppercase(Locale.getDefault())
}

fun resolveAvatarColorPair(
  uid: String,
  isDarkTheme: Boolean,
): AvatarColorPair {
  val palette = if (isDarkTheme) AmKaAvatarDarkPalette else AmKaAvatarLightPalette
  val index = Math.floorMod(uid.hashCode(), palette.size)
  return palette[index]
}

@Composable
fun AmKaAvatar(
  uid: String,
  displayName: String,
  photoUrl: String?,
  modifier: Modifier = Modifier,
  firstName: String? = null,
  size: Dp = 44.dp,
) {
  val trimmedUrl = remember(photoUrl) { photoUrl?.trim()?.takeIf { it.isNotEmpty() } }
  val initial = remember(firstName, displayName) { resolveAvatarInitial(firstName, displayName) }
  val isDarkTheme = LocalAmKaDarkTheme.current
  val colorPair = remember(uid, isDarkTheme) { resolveAvatarColorPair(uid = uid, isDarkTheme = isDarkTheme) }

  val description =
    displayName.trim().ifEmpty { firstName?.trim().orEmpty() }.ifEmpty { initial }

  Box(
    modifier = modifier.size(size).clip(CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    if (trimmedUrl != null) {
      SubcomposeAsyncImage(
        model =
          ImageRequest.Builder(LocalContext.current)
            .data(trimmedUrl)
            .crossfade(true)
            .build(),
        contentDescription = description,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
        loading = {
          AvatarNeutralPlaceholder()
        },
        error = {
          AvatarInitialFallback(
            initial = initial,
            colorPair = colorPair,
            size = size,
          )
        },
        success = {
          SubcomposeAsyncImageContent(
            modifier = Modifier.fillMaxSize().testTag("amka_avatar_image")
          )
        },
      )
    } else {
      AvatarInitialFallback(
        initial = initial,
        colorPair = colorPair,
        size = size,
      )
    }
  }
}

@Composable
private fun AvatarNeutralPlaceholder() {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .testTag("amka_avatar_placeholder")
  )
}

@Composable
private fun AvatarInitialFallback(
  initial: String,
  colorPair: AvatarColorPair,
  size: Dp,
) {
  val letterStyle =
    when {
      size >= 52.dp -> MaterialTheme.typography.titleLarge
      size >= 36.dp -> MaterialTheme.typography.titleMedium
      size >= 28.dp -> MaterialTheme.typography.titleSmall
      else -> MaterialTheme.typography.labelMedium
    }
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(colorPair.container)
        .testTag("amka_avatar_fallback"),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initial,
      style = letterStyle,
      color = colorPair.content,
      maxLines = 1,
    )
  }
}
```

## app/src/main/java/com/amka/ubayusuf/ui/gate/GateStatusScreens.kt
```kotlin
package com.amka.ubayusuf.ui.gate

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.data.remote.SecurityAlertDoc
import com.amka.ubayusuf.ui.components.AmKaAvatar

@Composable
fun NewDeviceAlertBanner(
  alert: SecurityAlertDoc,
  onAcknowledge: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.errorContainer,
    shape = MaterialTheme.shapes.medium,
    modifier = modifier.fillMaxWidth().testTag("new_device_alert_banner"),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.Security,
        contentDescription = stringResource(R.string.alert_new_device_title),
        tint = MaterialTheme.colorScheme.onErrorContainer,
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = stringResource(R.string.alert_new_device_title),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onErrorContainer,
        )
        Text(
          text =
            stringResource(
              R.string.alert_new_device_body,
              alert.newDeviceLabel,
              alert.bindingSeq.toInt(),
            ),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onErrorContainer,
        )
      }
      TextButton(
        onClick = { onAcknowledge(alert.id) },
        modifier = Modifier.heightIn(min = 48.dp).testTag("ack_alert_button"),
      ) {
        Text(
          text = stringResource(R.string.alert_acknowledge),
          color = MaterialTheme.colorScheme.onErrorContainer,
        )
      }
    }
  }
}

@Composable
fun GateStatusScreen(
  kind: GateScreenKind,
  memberName: String?,
  bindingSeq: Long = 1L,
  unackedAlerts: List<SecurityAlertDoc> = emptyList(),
  onAcknowledgeAlert: (String) -> Unit = {},
  onPrimaryAction: (() -> Unit)? = null,
  onSignOut: () -> Unit,
  errorMessage: String? = null,
  isBusy: Boolean = false,
  modifier: Modifier = Modifier,
  uid: String = "",
  firstName: String? = null,
  photoUrl: String? = null,
) {
  val (icon, titleRes, bodyText) =
    when (kind) {
      GateScreenKind.PENDING ->
        Triple(
          Icons.Rounded.HourglassTop,
          R.string.gate_pending_title,
          stringResource(R.string.gate_pending_body),
        )
      GateScreenKind.REJECTED ->
        Triple(
          Icons.Rounded.Block,
          R.string.gate_rejected_title,
          stringResource(R.string.gate_rejected_body),
        )
      GateScreenKind.SUSPENDED ->
        Triple(
          Icons.Rounded.PauseCircle,
          R.string.gate_suspended_title,
          stringResource(R.string.gate_suspended_body),
        )
      GateScreenKind.DELETED ->
        Triple(
          Icons.Rounded.DeleteForever,
          R.string.gate_deleted_title,
          stringResource(R.string.gate_deleted_body),
        )
      GateScreenKind.SUPERSEDED ->
        Triple(
          Icons.Rounded.PhonelinkLock,
          R.string.gate_superseded_title,
          stringResource(R.string.gate_superseded_body, bindingSeq.toInt()),
        )
      GateScreenKind.LOCAL_IDENTITY_RECOVERY ->
        Triple(
          Icons.Rounded.Security,
          R.string.gate_local_identity_title,
          stringResource(R.string.gate_local_identity_body),
        )
      GateScreenKind.ERROR ->
        Triple(
          Icons.Rounded.WarningAmber,
          R.string.gate_suspended_title,
          errorMessage ?: stringResource(R.string.gate_suspended_body),
        )
    }

  Box(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      unackedAlerts.firstOrNull()?.let { alert ->
        NewDeviceAlertBanner(alert = alert, onAcknowledge = onAcknowledgeAlert)
      }

      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("gate_status_card"),
      ) {
        Column(
          modifier = Modifier.padding(24.dp).fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint =
              if (kind == GateScreenKind.PENDING) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp),
          )
          if (!memberName.isNullOrBlank()) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              AmKaAvatar(
                uid = uid.ifBlank { memberName },
                displayName = memberName,
                firstName = firstName,
                photoUrl = photoUrl,
                size = 40.dp,
                modifier = Modifier.testTag("gate_member_avatar"),
              )
              Text(
                text = memberName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
          Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
          )
          val preservesBodyOnError =
            kind == GateScreenKind.LOCAL_IDENTITY_RECOVERY || kind == GateScreenKind.SUPERSEDED
          Text(
            text = if (preservesBodyOnError) bodyText else (errorMessage ?: bodyText),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          if (kind == GateScreenKind.LOCAL_IDENTITY_RECOVERY) {
            Text(
              text = stringResource(R.string.gate_local_identity_note),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.testTag("gate_local_identity_note"),
            )
          }
          if (preservesBodyOnError && !errorMessage.isNullOrBlank()) {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth().testTag("gate_error_message"),
            ) {
              Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
          Spacer(Modifier.size(4.dp))
          if (kind == GateScreenKind.SUPERSEDED && onPrimaryAction != null) {
            Button(
              onClick = onPrimaryAction,
              enabled = !isBusy,
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("gate_reclaim_device_button"),
            ) {
              if (isBusy) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(Modifier.size(8.dp))
              }
              Text(stringResource(R.string.gate_reclaim_device))
            }
          }
          if (kind == GateScreenKind.LOCAL_IDENTITY_RECOVERY && onPrimaryAction != null) {
            Button(
              onClick = onPrimaryAction,
              enabled = !isBusy,
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("gate_reinit_keys_button"),
            ) {
              if (isBusy) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(Modifier.size(8.dp))
              }
              Text(stringResource(R.string.gate_reinit_keys))
            }
          }
          if (
            kind == GateScreenKind.PENDING ||
              kind == GateScreenKind.SUPERSEDED ||
              kind == GateScreenKind.LOCAL_IDENTITY_RECOVERY
          ) {
            OutlinedButton(
              onClick = onSignOut,
              enabled = !isBusy,
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("gate_sign_out_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.size(8.dp))
              Text(stringResource(R.string.gate_sign_out))
            }
          } else {
            Button(
              onClick = onSignOut,
              enabled = !isBusy,
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("gate_sign_out_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.size(8.dp))
              Text(stringResource(R.string.gate_sign_out))
            }
          }
        }
      }
    }
  }
}

enum class GateScreenKind {
  PENDING,
  REJECTED,
  SUSPENDED,
  DELETED,
  SUPERSEDED,
  LOCAL_IDENTITY_RECOVERY,
  ERROR,
}
```

## app/src/main/java/com/amka/ubayusuf/ui/shell/FamilyAndAdminTabs.kt
```kotlin
package com.amka.ubayusuf.ui.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.components.AmKaAvatar

@Composable
fun AdminPanelTab(
  currentUid: String,
  directory: List<UserProfileDoc>,
  isBusy: Boolean,
  onUpdateStatus: (targetUid: String, newStatus: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val otherMembers = directory.filter { it.uid != currentUid }
  val pending = otherMembers.filter { it.status == UserProfileDoc.STATUS_PENDING }
  val others = otherMembers.filter { it.status != UserProfileDoc.STATUS_PENDING }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AdminPanelSettings,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = stringResource(R.string.admin_title),
            style = MaterialTheme.typography.titleLarge,
          )
        }
      }

      item {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth().testTag("admin_privacy_notice"),
        ) {
          Text(
            text = stringResource(R.string.admin_privacy_notice),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(14.dp),
          )
        }
      }

      item {
        Text(
          text = stringResource(R.string.admin_pending_section),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      if (pending.isEmpty()) {
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().testTag("admin_empty_pending"),
          ) {
            Text(
              text = stringResource(R.string.admin_empty_pending),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
      } else {
        items(pending, key = { "pending_${it.uid}" }) { member ->
          AdminMemberCard(member = member, isBusy = isBusy, onUpdateStatus = onUpdateStatus)
        }
      }

      if (others.isNotEmpty()) {
        item {
          Spacer(Modifier.size(4.dp))
          Text(
            text = stringResource(R.string.admin_members_section),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        items(others, key = { "member_${it.uid}" }) { member ->
          AdminMemberCard(member = member, isBusy = isBusy, onUpdateStatus = onUpdateStatus)
        }
      }
    }
  }
}

@Composable
private fun AdminMemberCard(
  member: UserProfileDoc,
  isBusy: Boolean,
  onUpdateStatus: (targetUid: String, newStatus: String) -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth().testTag("admin_card_${member.uid}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AmKaAvatar(
          uid = member.uid,
          displayName = member.fullName,
          firstName = member.firstName,
          photoUrl = member.photoUrl,
          size = 40.dp,
        )
        Text(
          text = member.fullName,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.weight(1f),
        )
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = MaterialTheme.shapes.small,
        ) {
          Text(
            text = member.status.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (member.status == UserProfileDoc.STATUS_PENDING) {
          Button(
            enabled = !isBusy,
            onClick = { onUpdateStatus(member.uid, UserProfileDoc.STATUS_APPROVED) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_approve_${member.uid}"),
          ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.admin_approve))
          }
          OutlinedButton(
            enabled = !isBusy,
            onClick = { onUpdateStatus(member.uid, UserProfileDoc.STATUS_REJECTED) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_reject_${member.uid}"),
          ) {
            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.admin_reject))
          }
        } else if (member.status == UserProfileDoc.STATUS_APPROVED) {
          OutlinedButton(
            enabled = !isBusy,
            onClick = { onUpdateStatus(member.uid, UserProfileDoc.STATUS_SUSPENDED) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_suspend_${member.uid}"),
          ) {
            Icon(Icons.Rounded.PauseCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.admin_suspend))
          }
        } else {
          Button(
            enabled = !isBusy,
            onClick = { onUpdateStatus(member.uid, UserProfileDoc.STATUS_APPROVED) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_reactivate_${member.uid}"),
          ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.admin_reactivate))
          }
        }
      }
    }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/ui/shell/MainShellScreen.kt
```kotlin
package com.amka.ubayusuf.ui.shell

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.SecurityAlertDoc
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.data.update.AppUpdateInstallState
import com.amka.ubayusuf.data.update.AppUpdateMetadata
import com.amka.ubayusuf.ui.ContactLookupUiState
import com.amka.ubayusuf.ui.chat.ChatsTab
import com.amka.ubayusuf.ui.components.AmKaAvatar
import com.amka.ubayusuf.ui.theme.LocalAmKaDarkTheme
import com.amka.ubayusuf.ui.gate.NewDeviceAlertBanner
import com.amka.ubayusuf.ui.update.AppUpdateDialog
import kotlinx.serialization.Serializable

@Serializable data object ChatsRoute
@Serializable data object AdminRoute
@Serializable data object SettingsRoute

enum class ShellTab(
  val route: Any,
  val labelRes: Int,
  val icon: ImageVector,
  val tag: String,
) {
  CHATS(ChatsRoute, R.string.nav_chats, Icons.AutoMirrored.Rounded.Chat, "nav_chats"),
  ADMIN(AdminRoute, R.string.nav_admin, Icons.Rounded.AdminPanelSettings, "nav_admin"),
  SETTINGS(SettingsRoute, R.string.nav_settings, Icons.Rounded.Settings, "nav_settings"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainShellScreen(
  profile: UserProfileDoc,
  isAdmin: Boolean,
  activeDeviceId: String,
  keyVersion: Long,
  unackedAlerts: List<SecurityAlertDoc>,
  isLocalVaultReady: Boolean,
  familyOverviews: List<FamilyMemberOverview>,
  adminDirectory: List<UserProfileDoc>,
  themeMode: ThemeMode,
  language: AppLanguage,
  isBusy: Boolean,
  errorMessage: String?,
  statusMessage: String?,
  onAcknowledgeAlert: (String) -> Unit,
  onSelectTheme: (ThemeMode) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onUpdatePrivacy: (hideOnline: Boolean, hideLastSeen: Boolean) -> Unit,
  onAdminUpdateStatus: (targetUid: String, newStatus: String) -> Unit,
  onSignOut: () -> Unit,
  onDeleteAccount: () -> Unit,
  onClearFeedback: () -> Unit,
  modifier: Modifier = Modifier,
  conversations: List<ConversationEntity> = emptyList(),
  localContacts: List<LocalContact> = emptyList(),
  contactLookupState: ContactLookupUiState = ContactLookupUiState.Idle,
  onLookupContactByUsername: (String) -> Unit = {},
  onConfirmAddContact: (UserProfileDoc) -> Unit = {},
  onClearContactLookup: () -> Unit = {},
  onUpdateUsername: (newUsername: String, successMessage: String) -> Unit = { _, _ -> },
  onOpenConversation: (peerUid: String, peerName: String) -> Unit = { _, _ -> },
  updateInstallState: AppUpdateInstallState = AppUpdateInstallState.Idle,
  showUpdateDialog: Boolean = false,
  onCheckForUpdates: () -> Unit = {},
  onStartAppUpdate: () -> Unit = {},
  onSnoozeUpdate: () -> Unit = {},
  onCancelUpdateDownload: () -> Unit = {},
  onOpenUnknownSourcesSettings: () -> Unit = {},
  onRetryInstallAfterPermission: () -> Unit = {},
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val snackbarHostState = remember { SnackbarHostState() }
  var selectedTab by rememberSaveable { mutableStateOf(ShellTab.CHATS) }

  val visibleTabs =
    remember(isAdmin) {
      if (isAdmin) listOf(ShellTab.CHATS, ShellTab.ADMIN, ShellTab.SETTINGS)
      else listOf(ShellTab.CHATS, ShellTab.SETTINGS)
    }

  LaunchedEffect(backStackEntry) {
    val dest = backStackEntry?.destination?.route.orEmpty()
    selectedTab =
      when {
        dest.contains("AdminRoute") && isAdmin -> ShellTab.ADMIN
        dest.contains("SettingsRoute") -> ShellTab.SETTINGS
        else -> ShellTab.CHATS
      }
  }

  LaunchedEffect(errorMessage, statusMessage) {
    val msg = errorMessage ?: statusMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    onClearFeedback()
  }

  val navigateToTab: (ShellTab) -> Unit = { tab ->
    selectedTab = tab
    navController.navigate(tab.route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BackHandler(enabled = selectedTab != ShellTab.CHATS) {
    navigateToTab(ShellTab.CHATS)
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              AmKaAvatar(
                uid = profile.uid,
                displayName = profile.fullName,
                firstName = profile.firstName,
                photoUrl = profile.photoUrl,
                size = 36.dp,
                modifier = Modifier.testTag("shell_user_avatar"),
              )
              Column {
                Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                Text(
                  text = profile.fullName,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        )
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar(modifier = Modifier.testTag("bottom_navigation_bar")) {
            visibleTabs.forEach { tab ->
              NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { navigateToTab(tab) },
                icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                label = { Text(stringResource(tab.labelRes)) },
                modifier = Modifier.testTag(tab.tag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(modifier = Modifier.fillMaxHeight().testTag("navigation_rail")) {
            visibleTabs.forEach { tab ->
              NavigationRailItem(
                selected = selectedTab == tab,
                onClick = { navigateToTab(tab) },
                icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                label = { Text(stringResource(tab.labelRes)) },
                modifier = Modifier.testTag("${tab.tag}_rail"),
              )
            }
          }
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
          unackedAlerts.firstOrNull()?.let { alert ->
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
              NewDeviceAlertBanner(alert = alert, onAcknowledge = onAcknowledgeAlert)
            }
          }

          NavHost(
            navController = navController,
            startDestination = ChatsRoute,
            modifier = Modifier.weight(1f).fillMaxWidth(),
          ) {
            composable<ChatsRoute> {
              ChatsTab(
                isLocalVaultReady = isLocalVaultReady,
                conversations = conversations,
                familyOverviews = familyOverviews,
                onOpenChatWithMember = onOpenConversation,
                ownUsername = profile.username,
                localContacts = localContacts,
                contactLookupState = contactLookupState,
                onLookupContactByUsername = onLookupContactByUsername,
                onConfirmAddContact = onConfirmAddContact,
                onClearContactLookup = onClearContactLookup,
              )
            }
            composable<AdminRoute> {
              if (isAdmin) {
                AdminPanelTab(
                  currentUid = profile.uid,
                  directory = adminDirectory,
                  isBusy = isBusy,
                  onUpdateStatus = onAdminUpdateStatus,
                )
              } else {
                ChatsTab(
                  isLocalVaultReady = isLocalVaultReady,
                  conversations = conversations,
                  familyOverviews = familyOverviews,
                  onOpenChatWithMember = onOpenConversation,
                  ownUsername = profile.username,
                  localContacts = localContacts,
                  contactLookupState = contactLookupState,
                  onLookupContactByUsername = onLookupContactByUsername,
                  onConfirmAddContact = onConfirmAddContact,
                  onClearContactLookup = onClearContactLookup,
                )
              }
            }
            composable<SettingsRoute> {
              SettingsTab(
                profile = profile,
                isAdmin = isAdmin,
                activeDeviceId = activeDeviceId,
                keyVersion = keyVersion,
                themeMode = themeMode,
                language = language,
                isBusy = isBusy,
                onSelectTheme = onSelectTheme,
                onSelectLanguage = onSelectLanguage,
                onUpdatePrivacy = onUpdatePrivacy,
                onSignOut = onSignOut,
                onDeleteAccount = onDeleteAccount,
                onUpdateUsername = onUpdateUsername,
                updateInstallState = updateInstallState,
                onCheckForUpdates = onCheckForUpdates,
              )
            }
          }
        }
      }
    }
  }

  val dialogMetadata: AppUpdateMetadata? =
    when (updateInstallState) {
      is AppUpdateInstallState.Available -> updateInstallState.metadata
      is AppUpdateInstallState.Downloading -> updateInstallState.metadata
      is AppUpdateInstallState.Verifying -> updateInstallState.metadata
      is AppUpdateInstallState.PermissionRequired -> updateInstallState.metadata
      is AppUpdateInstallState.Error -> updateInstallState.metadata
      AppUpdateInstallState.Idle,
      AppUpdateInstallState.Checking,
      AppUpdateInstallState.UpToDate -> null
    }
  if (showUpdateDialog && dialogMetadata != null) {
    AppUpdateDialog(
      metadata = dialogMetadata,
      installState = updateInstallState,
      onUpdateNow = onStartAppUpdate,
      onLater = onSnoozeUpdate,
      onCancelDownload = onCancelUpdateDownload,
      onOpenUnknownSourcesSettings = onOpenUnknownSourcesSettings,
      onRetryInstall = onRetryInstallAfterPermission,
    )
  }
}
```

## app/src/main/java/com/amka/ubayusuf/ui/shell/SettingsTab.kt
```kotlin
package com.amka.ubayusuf.ui.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.BuildConfig
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.auth.UsernamePolicy
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.data.update.AppUpdateInstallState
import com.amka.ubayusuf.ui.components.AmKaAvatar
import com.amka.ubayusuf.ui.theme.AmKaAlertDialog
import com.amka.ubayusuf.ui.update.appUpdateErrorMessage

@Composable
fun SettingsTab(
  profile: UserProfileDoc,
  isAdmin: Boolean,
  activeDeviceId: String,
  keyVersion: Long,
  themeMode: ThemeMode,
  language: AppLanguage,
  isBusy: Boolean,
  onSelectTheme: (ThemeMode) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onUpdatePrivacy: (hideOnline: Boolean, hideLastSeen: Boolean) -> Unit,
  onSignOut: () -> Unit,
  onDeleteAccount: () -> Unit,
  modifier: Modifier = Modifier,
  onUpdateUsername: (newUsername: String, successMessage: String) -> Unit = { _, _ -> },
  updateInstallState: AppUpdateInstallState = AppUpdateInstallState.Idle,
  onCheckForUpdates: () -> Unit = {},
  onOpenAvailableUpdate: () -> Unit = {},
) {
  val context = LocalContext.current
  var showDeleteDialog by remember { mutableStateOf(false) }
  var showUsernameDialog by remember { mutableStateOf(false) }
  var draftUsername by remember(profile.username) { mutableStateOf(profile.username.orEmpty()) }
  var usernameError by remember { mutableStateOf<String?>(null) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = stringResource(R.string.settings_title),
        style = MaterialTheme.typography.headlineSmall,
      )

      // Appearance & Language
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.settings_appearance),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = stringResource(R.string.settings_theme),
            style = MaterialTheme.typography.labelLarge,
          )
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val modes = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)
            val labels =
              listOf(
                R.string.settings_theme_system,
                R.string.settings_theme_light,
                R.string.settings_theme_dark,
              )
            modes.forEachIndexed { index, mode ->
              SegmentedButton(
                selected = themeMode == mode,
                onClick = { onSelectTheme(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                modifier = Modifier.heightIn(min = 48.dp).testTag("settings_theme_${mode.name.lowercase()}"),
              ) {
                Text(stringResource(labels[index]), maxLines = 1)
              }
            }
          }

          Text(
            text = stringResource(R.string.settings_language),
            style = MaterialTheme.typography.labelLarge,
          )
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val langs = listOf(AppLanguage.SYSTEM, AppLanguage.ENGLISH, AppLanguage.ARABIC)
            val langLabels =
              listOf(
                R.string.settings_lang_system,
                R.string.settings_lang_english,
                R.string.settings_lang_arabic,
              )
            langs.forEachIndexed { index, lang ->
              SegmentedButton(
                selected = language == lang,
                onClick = { onSelectLanguage(lang) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = langs.size),
                modifier = Modifier.heightIn(min = 48.dp).testTag("settings_lang_${lang.name.lowercase()}"),
              ) {
                Text(stringResource(langLabels[index]), maxLines = 1)
              }
            }
          }
        }
      }

      // Username Identity Card
      val hasUsername = !profile.username.isNullOrBlank()
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("settings_username_card"),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.AlternateEmail,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = stringResource(R.string.settings_username_section),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Text(
            text =
              if (hasUsername) "@${profile.username}"
              else stringResource(R.string.settings_username_unset),
            style = if (hasUsername) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            color =
              if (hasUsername) MaterialTheme.colorScheme.onSurface
              else MaterialTheme.colorScheme.error,
          )
          OutlinedButton(
            enabled = !isBusy,
            onClick = {
              draftUsername = profile.username.orEmpty()
              usernameError = null
              showUsernameDialog = true
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_username_change_button"),
          ) {
            Text(
              if (hasUsername) stringResource(R.string.settings_username_change)
              else stringResource(R.string.settings_username_set)
            )
          }
        }
      }

      // Privacy Controls
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.settings_privacy),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.settings_hide_online),
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = stringResource(R.string.settings_hide_online_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = profile.hideOnlineStatus,
              enabled = !isBusy,
              onCheckedChange = { checked -> onUpdatePrivacy(checked, profile.hideLastSeen) },
              modifier = Modifier.testTag("settings_hide_online_switch"),
            )
          }

          HorizontalDivider()

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.settings_hide_last_seen),
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = stringResource(R.string.settings_hide_last_seen_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = profile.hideLastSeen,
              enabled = !isBusy,
              onCheckedChange = { checked -> onUpdatePrivacy(profile.hideOnlineStatus, checked) },
              modifier = Modifier.testTag("settings_hide_last_seen_switch"),
            )
          }
        }
      }

      // Security & Local Vault Info
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = stringResource(R.string.settings_security_vault),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Text(
            text = "${stringResource(R.string.settings_device_id)}: ${activeDeviceId.ifBlank { "-" }}",
            style = MaterialTheme.typography.bodySmall,
          )
          Text(
            text = "${stringResource(R.string.settings_key_version)}: v$keyVersion",
            style = MaterialTheme.typography.bodySmall,
          )
          Text(
            text = stringResource(R.string.settings_vault_cipher),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // App Version & Self-Update
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("settings_app_update_card"),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.SystemUpdate,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = stringResource(R.string.settings_updates_section),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.settings_app_version_label),
              style = MaterialTheme.typography.bodyMedium,
            )
            Text(
              text =
                stringResource(
                  R.string.settings_app_version_value,
                  BuildConfig.VERSION_NAME,
                  BuildConfig.VERSION_CODE,
                ),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.testTag("settings_app_version_text"),
            )
          }

          when (updateInstallState) {
            AppUpdateInstallState.Checking -> {
              Text(
                text = stringResource(R.string.update_status_checking),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("settings_update_status_text"),
              )
            }
            AppUpdateInstallState.UpToDate -> {
              Text(
                text = stringResource(R.string.update_status_up_to_date),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("settings_update_status_text"),
              )
            }
            is AppUpdateInstallState.Available -> {
              Text(
                text = stringResource(R.string.update_status_available, updateInstallState.metadata.versionName),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("settings_update_status_text"),
              )
            }
            is AppUpdateInstallState.Error -> {
              Text(
                text = appUpdateErrorMessage(updateInstallState.reason, updateInstallState.detail),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("settings_update_status_text"),
              )
            }
            else -> Unit
          }

          val isChecking = updateInstallState is AppUpdateInstallState.Checking
          OutlinedButton(
            enabled = !isBusy && !isChecking,
            onClick = { onCheckForUpdates() },
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("settings_check_updates_button"),
          ) {
            Text(stringResource(R.string.settings_check_updates))
          }
        }
      }

      // Account Actions
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = stringResource(R.string.settings_account_actions),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            AmKaAvatar(
              uid = profile.uid,
              displayName = profile.fullName,
              firstName = profile.firstName,
              photoUrl = profile.photoUrl,
              size = 56.dp,
              modifier = Modifier.testTag("settings_user_avatar"),
            )
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = profile.fullName.ifBlank { profile.uid },
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text =
                  if (isAdmin) stringResource(R.string.nav_admin)
                  else profile.status.uppercase(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          HorizontalDivider()
          OutlinedButton(
            enabled = !isBusy,
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_sign_out_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text(stringResource(R.string.gate_sign_out))
          }

          if (!isAdmin) {
            Button(
              enabled = !isBusy,
              onClick = { showDeleteDialog = true },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.error,
                  contentColor = MaterialTheme.colorScheme.onError,
                ),
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_delete_account_button"),
            ) {
              Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.size(8.dp))
              Text(stringResource(R.string.settings_delete_account))
            }
          }
        }
      }
    }
  }

  if (showDeleteDialog) {
    AmKaAlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      title = {
        Text(stringResource(R.string.settings_delete_confirm_title))
      },
      text = {
        Text(stringResource(R.string.settings_delete_confirm_body))
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteDialog = false
            onDeleteAccount()
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
          modifier = Modifier.heightIn(min = 48.dp).testTag("settings_confirm_delete_button"),
        ) {
          Text(stringResource(R.string.settings_confirm_delete))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showDeleteDialog = false },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(stringResource(R.string.common_cancel))
        }
      },
    )
  }

  if (showUsernameDialog) {
    val updatedSuccessMsg = stringResource(R.string.settings_username_updated)
    AmKaAlertDialog(
      onDismissRequest = { showUsernameDialog = false },
      title = {
        Text(stringResource(R.string.settings_username_dialog_title))
      },
      text = {
        Column(
          modifier = Modifier.width(268.dp).testTag("settings_username_dialog"),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = draftUsername,
            onValueChange = {
              draftUsername = it
              usernameError = null
            },
            label = { Text(stringResource(R.string.auth_username)) },
            supportingText = { Text(stringResource(R.string.auth_username_hint)) },
            leadingIcon = { Icon(Icons.Outlined.AlternateEmail, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("settings_username_input"),
          )
          usernameError?.let { err ->
            Text(
              text = err,
              color = MaterialTheme.colorScheme.error,
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
      },
      confirmButton = {
        Button(
          enabled = !isBusy,
          onClick = {
            val normalized = UsernamePolicy.normalize(draftUsername)
            if (!UsernamePolicy.isValid(normalized)) {
              usernameError = context.getString(R.string.auth_err_invalid_username)
            } else {
              showUsernameDialog = false
              onUpdateUsername(normalized, updatedSuccessMsg)
            }
          },
          modifier = Modifier.heightIn(min = 48.dp).testTag("settings_username_save_button"),
        ) {
          Text(stringResource(R.string.settings_username_save))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showUsernameDialog = false },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(stringResource(R.string.common_cancel))
        }
      },
    )
  }
}
```

## app/src/main/java/com/amka/ubayusuf/ui/theme/Color.kt
```kotlin
package com.amka.ubayusuf.ui.theme

import androidx.compose.ui.graphics.Color

// Deep Mediterranean Teal & Warm Sand family palette (Light + Dark)
val TealPrimaryLight = Color(0xFF0E6869)
val TealOnPrimaryLight = Color(0xFFFFFFFF)
val TealPrimaryContainerLight = Color(0xFFB8F0EE)
val TealOnPrimaryContainerLight = Color(0xFF002021)

val SageSecondaryLight = Color(0xFF3E6363)
val SageOnSecondaryLight = Color(0xFFFFFFFF)
val SageSecondaryContainerLight = Color(0xFFCFE8E7)
val SageOnSecondaryContainerLight = Color(0xFF082020)

val SandTertiaryLight = Color(0xFF9C6615)
val SandOnTertiaryLight = Color(0xFFFFFFFF)
val SandTertiaryContainerLight = Color(0xFFFFDEAE)
val SandOnTertiaryContainerLight = Color(0xFF321C00)

val BackgroundLight = Color(0xFFF6F9F8)
val OnBackgroundLight = Color(0xFF151D1D)
val SurfaceLight = Color(0xFFFBFDFC)
val OnSurfaceLight = Color(0xFF151D1D)
val SurfaceVariantLight = Color(0xFFDBE5E4)
val OnSurfaceVariantLight = Color(0xFF3F4948)
val OutlineLight = Color(0xFF6F7978)
val ErrorLight = Color(0xFFBA1A1A)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFFDAD6)
val OnErrorContainerLight = Color(0xFF410002)

// Dark Theme Tokens
val TealPrimaryDark = Color(0xFF5BD7D9)
val TealOnPrimaryDark = Color(0xFF003738)
val TealPrimaryContainerDark = Color(0xFF004F51)
val TealOnPrimaryContainerDark = Color(0xFFB8F0EE)

val SageSecondaryDark = Color(0xFFB0CCCC)
val SageOnSecondaryDark = Color(0xFF1B3535)
val SageSecondaryContainerDark = Color(0xFF314B4C)
val SageOnSecondaryContainerDark = Color(0xFFCFE8E7)

val SandTertiaryDark = Color(0xFFF3BF6F)
val SandOnTertiaryDark = Color(0xFF4F3000)
val SandTertiaryContainerDark = Color(0xFF704800)
val SandOnTertiaryContainerDark = Color(0xFFFFDEAE)

val BackgroundDark = Color(0xFF0D1414)
val OnBackgroundDark = Color(0xFFDFE5E4)
val SurfaceDark = Color(0xFF111919)
val OnSurfaceDark = Color(0xFFDFE5E4)
val SurfaceVariantDark = Color(0xFF3A4544)
val OnSurfaceVariantDark = Color(0xFFBEC9C8)
val OutlineDark = Color(0xFF889392)
val ErrorDark = Color(0xFFFFB4AB)
val OnErrorDark = Color(0xFF690005)
val ErrorContainerDark = Color(0xFF93000A)
val OnErrorContainerDark = Color(0xFFFFDAD6)

val OnlineIndicatorLight = Color(0xFF16A34A)
val OnlineIndicatorDark = Color(0xFF4ADE80)

data class AvatarColorPair(
  val container: Color,
  val content: Color,
)

val AmKaAvatarLightPalette =
  listOf(
    AvatarColorPair(container = TealPrimaryContainerLight, content = TealOnPrimaryContainerLight),
    AvatarColorPair(container = Color(0xFFDCE1FF), content = Color(0xFF0E1A4D)),
    AvatarColorPair(container = Color(0xFFF3DAFF), content = Color(0xFF330D47)),
    AvatarColorPair(container = Color(0xFFFFDAD0), content = Color(0xFF3F1006)),
    AvatarColorPair(container = Color(0xFFD7F0C4), content = Color(0xFF122806)),
    AvatarColorPair(container = Color(0xFFFFE0B2), content = Color(0xFF3B2000)),
    AvatarColorPair(container = Color(0xFFD5E7EB), content = Color(0xFF092024)),
  )

val AmKaAvatarDarkPalette =
  listOf(
    AvatarColorPair(container = TealPrimaryContainerDark, content = TealOnPrimaryContainerDark),
    AvatarColorPair(container = Color(0xFF27346F), content = Color(0xFFDCE1FF)),
    AvatarColorPair(container = Color(0xFF4C2263), content = Color(0xFFF3DAFF)),
    AvatarColorPair(container = Color(0xFF692416), content = Color(0xFFFFDAD0)),
    AvatarColorPair(container = Color(0xFF234115), content = Color(0xFFD7F0C4)),
    AvatarColorPair(container = Color(0xFF5C3800), content = Color(0xFFFFE0B2)),
    AvatarColorPair(container = Color(0xFF1E3A40), content = Color(0xFFD5E7EB)),
  )
```

## app/src/main/java/com/amka/ubayusuf/ui/theme/Theme.kt
```kotlin
package com.amka.ubayusuf.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.amka.ubayusuf.core.i18n.CapturedAppLocale
import com.amka.ubayusuf.core.i18n.LocalResolvedLocaleState
import com.amka.ubayusuf.core.i18n.ProvideCapturedAppLocale
import com.amka.ubayusuf.core.i18n.rememberCapturedAppLocale
import com.amka.ubayusuf.core.preferences.ThemeMode
import java.util.Locale

data class AmKaThemeState(
  val themeMode: ThemeMode,
  val isArabic: Boolean,
  val isDarkTheme: Boolean,
)

val LocalAmKaDarkTheme = staticCompositionLocalOf { false }

val LocalAmKaThemeState =
  staticCompositionLocalOf {
    AmKaThemeState(themeMode = ThemeMode.SYSTEM, isArabic = false, isDarkTheme = false)
  }

data class AmKaWindowScope(
  val locale: CapturedAppLocale,
  val themeState: AmKaThemeState,
)

@Composable
fun rememberAmKaWindowScope(): AmKaWindowScope {
  val locale = rememberCapturedAppLocale()
  val themeState = LocalAmKaThemeState.current
  return remember(locale, themeState) {
    AmKaWindowScope(locale = locale, themeState = themeState)
  }
}

@Composable
fun ProvideAmKaWindowScope(
  scope: AmKaWindowScope,
  content: @Composable () -> Unit,
) {
  ProvideCapturedAppLocale(scope.locale) {
    AmKaTheme(
      themeMode = scope.themeState.themeMode,
      isArabic = scope.themeState.isArabic,
    ) {
      content()
    }
  }
}

@Composable
fun AmKaAlertDialog(
  onDismissRequest: () -> Unit,
  confirmButton: @Composable () -> Unit,
  dismissButton: (@Composable () -> Unit)? = null,
  icon: (@Composable () -> Unit)? = null,
  title: (@Composable () -> Unit)? = null,
  text: (@Composable () -> Unit)? = null,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  properties: DialogProperties = DialogProperties(),
) {
  val windowScope = rememberAmKaWindowScope()
  ProvideAmKaWindowScope(windowScope) {
    AlertDialog(
      onDismissRequest = onDismissRequest,
      containerColor = containerColor,
      properties = properties,
      icon =
        icon?.let { iconContent ->
          {
            ProvideAmKaWindowScope(windowScope) {
              iconContent()
            }
          }
        },
      title =
        title?.let { titleContent ->
          {
            ProvideAmKaWindowScope(windowScope) {
              ProvideTextStyle(MaterialTheme.typography.headlineSmall) {
                titleContent()
              }
            }
          }
        },
      text =
        text?.let { textContent ->
          {
            ProvideAmKaWindowScope(windowScope) {
              ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                textContent()
              }
            }
          }
        },
      confirmButton = {
        ProvideAmKaWindowScope(windowScope) {
          ProvideTextStyle(MaterialTheme.typography.labelLarge) {
            confirmButton()
          }
        }
      },
      dismissButton =
        dismissButton?.let { dismissContent ->
          {
            ProvideAmKaWindowScope(windowScope) {
              ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                dismissContent()
              }
            }
          }
        },
    )
  }
}

private val AmKaDarkColorScheme =
  darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = TealOnPrimaryDark,
    primaryContainer = TealPrimaryContainerDark,
    onPrimaryContainer = TealOnPrimaryContainerDark,
    secondary = SageSecondaryDark,
    onSecondary = SageOnSecondaryDark,
    secondaryContainer = SageSecondaryContainerDark,
    onSecondaryContainer = SageOnSecondaryContainerDark,
    tertiary = SandTertiaryDark,
    onTertiary = SandOnTertiaryDark,
    tertiaryContainer = SandTertiaryContainerDark,
    onTertiaryContainer = SandOnTertiaryContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
  )

private val AmKaLightColorScheme =
  lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = TealOnPrimaryLight,
    primaryContainer = TealPrimaryContainerLight,
    onPrimaryContainer = TealOnPrimaryContainerLight,
    secondary = SageSecondaryLight,
    onSecondary = SageOnSecondaryLight,
    secondaryContainer = SageSecondaryContainerLight,
    onSecondaryContainer = SageOnSecondaryContainerLight,
    tertiary = SandTertiaryLight,
    onTertiary = SandOnTertiaryLight,
    tertiaryContainer = SandTertiaryContainerLight,
    onTertiaryContainer = SandOnTertiaryContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
  )

private val AmKaShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun AmKaTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  isArabic: Boolean? = null,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val darkTheme =
    when (themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  val providedLocaleState = LocalResolvedLocaleState.current
  val layoutDir = LocalLayoutDirection.current
  val activeLocale = LocalConfiguration.current.locales.get(0) ?: Locale.getDefault()
  val resolvedIsArabic =
    isArabic
      ?: providedLocaleState?.isArabic
      ?: (layoutDir == LayoutDirection.Rtl || activeLocale.language.equals("ar", ignoreCase = true))

  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> AmKaDarkColorScheme
      else -> AmKaLightColorScheme
    }

  val typography = remember(resolvedIsArabic) { amkaTypography(isArabic = resolvedIsArabic) }
  val themeState =
    remember(themeMode, resolvedIsArabic, darkTheme) {
      AmKaThemeState(themeMode = themeMode, isArabic = resolvedIsArabic, isDarkTheme = darkTheme)
    }

  CompositionLocalProvider(
    LocalAmKaDarkTheme provides darkTheme,
    LocalAmKaThemeState provides themeState,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      shapes = AmKaShapes,
    ) {
      CompositionLocalProvider(
        LocalTextStyle provides MaterialTheme.typography.bodyLarge,
        content = content,
      )
    }
  }
}
```

## app/src/main/java/com/amka/ubayusuf/ui/theme/Type.kt
```kotlin
package com.amka.ubayusuf.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.amka.ubayusuf.R

val CairoFontFamily =
  FontFamily(
    Font(R.font.cairo, FontWeight.Thin),
    Font(R.font.cairo, FontWeight.ExtraLight),
    Font(R.font.cairo, FontWeight.Light),
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo_medium, FontWeight.Medium),
    Font(R.font.cairo_semibold, FontWeight.SemiBold),
    Font(R.font.cairo_bold, FontWeight.Bold),
    Font(R.font.cairo_bold, FontWeight.ExtraBold),
    Font(R.font.cairo_bold, FontWeight.Black),
  )

fun amkaTypography(isArabic: Boolean = false): Typography {
  val bodyLargeLineHeight = if (isArabic) 26.sp else 24.sp
  val bodyMediumLineHeight = if (isArabic) 23.sp else 20.sp
  val bodySmallLineHeight = if (isArabic) 19.sp else 17.sp

  return Typography(
    displayLarge =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = 0.sp,
      ),
    displayMedium =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp,
      ),
    displaySmall =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 42.sp,
        letterSpacing = 0.sp,
      ),
    headlineLarge =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.sp,
      ),
    headlineMedium =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.sp,
      ),
    headlineSmall =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp,
      ),
    titleLarge =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
      ),
    titleSmall =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = bodyLargeLineHeight,
        letterSpacing = 0.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = bodyMediumLineHeight,
        letterSpacing = 0.sp,
      ),
    bodySmall =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = bodySmallLineHeight,
        letterSpacing = 0.sp,
      ),
    labelLarge =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
      ),
    labelSmall =
      TextStyle(
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
      ),
  )
}
```

## app/src/main/java/com/amka/ubayusuf/ui/update/AppUpdateDialog.kt
```kotlin
package com.amka.ubayusuf.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.amka.ubayusuf.R
import com.amka.ubayusuf.data.messaging.LocalAttachmentStorage
import com.amka.ubayusuf.data.update.AppUpdateErrorReason
import com.amka.ubayusuf.data.update.AppUpdateInstallState
import com.amka.ubayusuf.data.update.AppUpdateMetadata
import com.amka.ubayusuf.ui.theme.AmKaAlertDialog
import kotlin.math.roundToInt

@Composable
fun appUpdateErrorMessage(
  reason: AppUpdateErrorReason?,
  detail: String?,
): String =
  when (reason) {
    AppUpdateErrorReason.DOWNLOAD_FAILED -> stringResource(R.string.update_error_download_failed)
    AppUpdateErrorReason.SIZE_MISMATCH -> stringResource(R.string.update_error_size_mismatch)
    AppUpdateErrorReason.SHA256_MISMATCH -> stringResource(R.string.update_error_sha256_mismatch)
    AppUpdateErrorReason.INVALID_APK -> stringResource(R.string.update_error_invalid_apk)
    AppUpdateErrorReason.PACKAGE_MISMATCH -> stringResource(R.string.update_error_package_mismatch)
    AppUpdateErrorReason.SIGNING_KEY_MISMATCH -> stringResource(R.string.update_error_signing_mismatch)
    AppUpdateErrorReason.INSTALL_LAUNCH_FAILED -> stringResource(R.string.update_error_install_launch)
    null -> detail?.takeIf { it.isNotBlank() } ?: stringResource(R.string.update_error_download_failed)
  }

@Composable
fun AppUpdateDialog(
  metadata: AppUpdateMetadata,
  installState: AppUpdateInstallState,
  onUpdateNow: () -> Unit,
  onLater: () -> Unit,
  onCancelDownload: () -> Unit,
  onOpenUnknownSourcesSettings: () -> Unit,
  onRetryInstall: () -> Unit,
) {
  val isDownloadingOrVerifying =
    installState is AppUpdateInstallState.Downloading || installState is AppUpdateInstallState.Verifying
  val isPermissionNeeded = installState is AppUpdateInstallState.PermissionRequired
  val errorState = installState as? AppUpdateInstallState.Error

  AmKaAlertDialog(
    onDismissRequest = {
      if (!isDownloadingOrVerifying) {
        onLater()
      }
    },
    properties =
      DialogProperties(
        dismissOnBackPress = !isDownloadingOrVerifying,
        dismissOnClickOutside = !isDownloadingOrVerifying,
      ),
    icon = {
      Icon(
        imageVector = Icons.Rounded.SystemUpdate,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    title = {
      Text(
        text = stringResource(R.string.update_dialog_title),
        modifier = Modifier.testTag("update_dialog_title"),
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().testTag("update_dialog_content"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text =
            stringResource(
              R.string.update_dialog_version_size,
              metadata.versionName,
              LocalAttachmentStorage.formatFileSize(metadata.sizeBytes),
            ),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )

        if (!metadata.changelog.isNullOrBlank()) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = stringResource(R.string.update_dialog_changelog_label),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .heightIn(max = 160.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
              ) {
                Text(
                  text = metadata.changelog,
                  style = MaterialTheme.typography.bodySmall,
                  modifier = Modifier.testTag("update_dialog_changelog"),
                )
              }
            }
          }
        }

        when (installState) {
          is AppUpdateInstallState.Downloading -> {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              if (installState.progress != null) {
                LinearProgressIndicator(
                  progress = { installState.progress },
                  modifier = Modifier.fillMaxWidth().testTag("update_download_progress"),
                )
                Text(
                  text =
                    stringResource(
                      R.string.update_dialog_downloading,
                      (installState.progress * 100f).roundToInt().coerceIn(0, 100),
                    ),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              } else {
                LinearProgressIndicator(
                  modifier = Modifier.fillMaxWidth().testTag("update_download_progress"),
                )
                Text(
                  text = stringResource(R.string.update_dialog_downloading_indeterminate),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          is AppUpdateInstallState.Verifying -> {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
              Text(
                text = stringResource(R.string.update_dialog_verifying),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          is AppUpdateInstallState.PermissionRequired -> {
            Text(
              text = stringResource(R.string.update_dialog_permission_needed),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
              onClick = onOpenUnknownSourcesSettings,
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("update_open_settings_button"),
            ) {
              Text(stringResource(R.string.update_dialog_open_settings))
            }
          }

          is AppUpdateInstallState.Error -> {
            Text(
              text = appUpdateErrorMessage(errorState?.reason, errorState?.detail),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.testTag("update_dialog_error"),
            )
          }

          else -> Unit
        }
      }
    },
    confirmButton = {
      when {
        isDownloadingOrVerifying -> Unit
        isPermissionNeeded -> {
          Button(
            onClick = onRetryInstall,
            modifier = Modifier.heightIn(min = 48.dp).testTag("update_retry_install_button"),
          ) {
            Text(stringResource(R.string.update_dialog_retry_install))
          }
        }
        else -> {
          Button(
            onClick = onUpdateNow,
            modifier = Modifier.heightIn(min = 48.dp).testTag("update_dialog_confirm_button"),
          ) {
            Text(stringResource(R.string.update_dialog_update_now))
          }
        }
      }
    },
    dismissButton = {
      if (isDownloadingOrVerifying) {
        TextButton(
          onClick = onCancelDownload,
          modifier = Modifier.heightIn(min = 48.dp).testTag("update_dialog_cancel_button"),
        ) {
          Text(stringResource(R.string.common_cancel))
        }
      } else {
        TextButton(
          onClick = onLater,
          modifier = Modifier.heightIn(min = 48.dp).testTag("update_dialog_later_button"),
        ) {
          Text(stringResource(R.string.update_dialog_later))
        }
      }
    },
  )
}
```

## app/src/main/res/drawable/ic_launcher_background.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="#0E6869"
        android:pathData="M0,0h108v108h-108z" />
</vector>
```

## app/src/main/res/drawable/ic_launcher_foreground.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item
        android:width="66dp"
        android:height="66dp"
        android:drawable="@drawable/ic_amka_logo_fg_1796682252786"
        android:gravity="center" />
</layer-list>
```

## app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
```

## app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
```

## app/src/main/res/values-ar-night/themes.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="TextAppearance.AmKa" parent="@android:style/TextAppearance.DeviceDefault">
        <item name="android:fontFamily">@font/cairo</item>
    </style>

    <style name="Theme.AmKa" parent="android:Theme.DeviceDefault.NoActionBar">
        <item name="android:fontFamily">@font/cairo</item>
        <item name="android:textAppearance">@style/TextAppearance.AmKa</item>
    </style>
</resources>
```

## app/src/main/res/values-ar/strings.xml
```xml
<resources>
    <string name="app_name">AmKa</string>
    <string name="app_tagline">ملاذ العائلة الخاص</string>
    <string name="app_subtitle">مراسلة مشفّرة بالكامل بين الطرفين مخصصة لعائلتك فقط</string>

    <!-- Navigation -->
    <string name="nav_chats">المحادثات</string>
    <string name="nav_family">العائلة</string>
    <string name="nav_admin">الإدارة</string>
    <string name="nav_settings">الإعدادات</string>

    <!-- Auth -->
    <string name="auth_welcome_title">مرحباً بك في AmKa</string>
    <string name="auth_welcome_body">سجّل الدخول أو أنشئ ملفك العائلي. يجب موافقة مسؤول العائلة قبل الانضمام إلى المحادثات.</string>
    <string name="auth_tab_sign_in">تسجيل الدخول</string>
    <string name="auth_tab_register">إنشاء حساب</string>
    <string name="auth_first_name">الاسم الأول</string>
    <string name="auth_last_name">اسم العائلة</string>
    <string name="auth_email">البريد الإلكتروني</string>
    <string name="auth_password">كلمة المرور</string>
    <string name="auth_phone_optional">رقم الهاتف (اختياري)</string>
    <string name="auth_username">اسم المستخدم</string>
    <string name="auth_username_hint">أحرف إنجليزية صغيرة أو أرقام أو _ (3–20)</string>
    <string name="auth_sign_in_email">الدخول بالبريد الإلكتروني</string>
    <string name="auth_register_email">طلب الانضمام للعائلة</string>
    <string name="auth_or_divider">أو</string>
    <string name="auth_continue_google">المتابعة عبر Google</string>
    <string name="auth_forgot_password">نسيت كلمة المرور؟</string>
    <string name="auth_reset_sent">تم إرسال رابط إعادة تعيين كلمة المرور إذا كان الحساب موجوداً.</string>
    <string name="auth_err_invalid_email">يرجى إدخال بريد إلكتروني صحيح.</string>
    <string name="auth_err_short_password">يجب أن تتكون كلمة المرور من 8 أحرف على الأقل.</string>
    <string name="auth_err_missing_name">يرجى إدخال الاسم الأول واسم العائلة.</string>
    <string name="auth_err_invalid_username">يجب أن يتكون اسم المستخدم من 3 إلى 20 حرفاً باستخدام أحرف صغيرة أو أرقام أو الشرطة السفلية (_).</string>
    <string name="auth_err_firebase_unconfigured">ملف إعداد Firebase Spark غير موجود بعد. أضف google-services.json لتفعيل التسجيل.</string>
    <string name="auth_spark_banner_title">بانتظار ربط Firebase Spark المجاني</string>
    <string name="auth_spark_banner_body">أضف ملف google-services.json الخاص بمشروع Spark (قاعدة البيانات الافتراضية) لتفعيل المصادقة وFirestore.</string>

    <!-- Approval / Gate States -->
    <string name="gate_pending_title">بانتظار موافقة العائلة</string>
    <string name="gate_pending_body">تم إرسال ملفك ومفاتيح التشفير بأمان. سيقوم مسؤول العائلة بمراجعة طلبك قريباً.</string>
    <string name="gate_rejected_title">لم تتم الموافقة على الطلب</string>
    <string name="gate_rejected_body">لم يتم قبول طلب انضمامك إلى هذه المجموعة العائلية الخاصة. تواصل مع مسؤول العائلة إذا كان ذلك عن طريق الخطأ.</string>
    <string name="gate_suspended_title">تم تعليق الحساب</string>
    <string name="gate_suspended_body">تم إيقاف وصولك إلى المحادثات العائلية مؤقتاً من قِبل مسؤول العائلة.</string>
    <string name="gate_deleted_title">تم إغلاق الحساب نهائياً</string>
    <string name="gate_deleted_body">تم مسح بيانات هذا الحساب وإغلاقه نهائياً. للعودة يلزم إنشاء حساب جديد بموافقة المسؤول.</string>
    <string name="gate_superseded_title">تم استبدال هذا الجهاز بتسجيل دخول آخر</string>
    <string name="gate_superseded_body">أصبح جهاز آخر هو الهوية النشطة لهذا الحساب (التسلسل #%1$d). أعد تسجيل الدخول لإعادة تفويض هذا الجهاز وتدوير المفاتيح.</string>
    <string name="gate_reclaim_device">إعادة تفويض هذا الجهاز</string>
    <string name="gate_local_identity_title">مفاتيح التشفير مفقودة على هذا الجهاز</string>
    <string name="gate_local_identity_body">مفاتيح التشفير المحلية مفقودة على هذا الجهاز (مثلاً بعد مسح بيانات التطبيق أو استعادتها). لا يمكن إرسال الرسائل المشفّرة أو فك تشفيرها حتى يتم إنشاء مفاتيح جديدة على هذا الجهاز.</string>
    <string name="gate_local_identity_note">سيرى أفراد العائلة إشعاراً بأن هذا الجهاز يستخدم هوية تشفير جديدة.</string>
    <string name="gate_reinit_keys">إعادة تهيئة مفاتيح التشفير</string>
    <string name="gate_local_identity_missing_error">مفاتيح التشفير المحلية مفقودة على هذا الجهاز. أعد تهيئة مفاتيح التشفير لمتابعة المراسلة.</string>
    <string name="gate_err_recent_auth_required">يتطلب هذا الإجراء الأمني تسجيل دخول حديثاً. يرجى تسجيل الخروج ثم إعادة تسجيل الدخول للمتابعة.</string>
    <string name="gate_refresh_status">تحديث الحالة</string>
    <string name="gate_sign_out">تسجيل الخروج</string>

    <!-- Security Alert -->
    <string name="alert_new_device_title">تم رصد تسجيل دخول من جهاز جديد</string>
    <string name="alert_new_device_body">أصبح الجهاز \"%1$s\" نشطاً (التسلسل #%2$d). تأكد أنك صاحب الدخول؛ تم تدوير مفتاح الهوية.</string>
    <string name="alert_acknowledge">تأكيد</string>

    <!-- Chats / E2EE Messaging -->
    <string name="chats_empty_title">لا توجد محادثات بعد</string>
    <string name="chats_empty_body">رسائلك مشفّرة بالكامل بين الطرفين ومحفوظة بخصوصية على جهازك.</string>
    <string name="chats_vault_ready">الخزنة المحلية المشفّرة جاهزة</string>
    <string name="chats_vault_error">تعذّر فتح التخزين المحلي المشفّر.</string>
    <string name="chats_new_chat">محادثة جديدة</string>
    <string name="chats_add_contact">إضافة جهة اتصال</string>
    <string name="chats_add_contact_subtitle">أدخل اسم المستخدم الدقيق لأحد أفراد العائلة لإضافته بخصوصية.</string>
    <string name="chats_add_contact_username_label">اسم المستخدم</string>
    <string name="chats_add_contact_search">بحث</string>
    <string name="chats_add_contact_confirm">إضافة وبدء المحادثة</string>
    <string name="chats_add_contact_contacts_header">جهات الاتصال المضافة</string>
    <string name="chats_add_contact_threads_header">المحادثات</string>
    <string name="chats_add_contact_set_username_hint">يرجى تعيين اسم مستخدم خاص بك في الإعدادات قبل إضافة جهات اتصال أو السماح للآخرين بالعثور عليك.</string>
    <string name="chats_add_contact_err_not_found">لم يتم العثور على عضو باسم المستخدم هذا.</string>
    <string name="chats_add_contact_err_unapproved">هذا الحساب غير معتمد للمراسلة العائلية بعد.</string>
    <string name="chats_add_contact_err_self">لا يمكنك إضافة اسم المستخدم الخاص بك كجهة اتصال.</string>
    <string name="chats_add_contact_err_blocked">تعذرت إضافة هذا العضو بسبب قيود الحظر والخصوصية.</string>
    <string name="chats_add_contact_err_own_username_required">يرجى تعيين اسم المستخدم الخاص بك في الإعدادات أولاً.</string>
    <string name="chats_start_with">بدء محادثة</string>
    <string name="chats_tap_member_hint">اضغط + لإضافة فرد من العائلة عبر اسم المستخدم.</string>
    <string name="chats_no_messages_yet">لا توجد رسائل بعد</string>
    <string name="chat_empty_subtitle">المحادثة مع %1$s مشفّرة بالكامل بين الطرفين.</string>
    <string name="chat_e2ee_badge">مشفّرة بين الطرفين</string>
    <string name="chat_more_options">خيارات إضافية</string>
    <string name="chat_input_hint">رسالة</string>
    <string name="chat_send">إرسال</string>
    <string name="chat_back">رجوع</string>
    <string name="chat_safety_number_menu">التحقق من التشفير</string>
    <string name="chat_safety_number_title">رقم الأمان</string>
    <string name="chat_safety_number_body">قارن رقم الأمان هذا شخصياً أو عبر مكالمة مع %1$s للتحقق من مفاتيح التشفير.</string>
    <string name="chat_safety_number_pending">تبادل رسالة أولاً لحساب رقم الأمان المشترك.</string>
    <string name="chat_verify_identity">تأكيد التحقق</string>
    <string name="chat_verified_badge">موثّق</string>
    <string name="chat_identity_changed_title">تغيّر مفتاح الأمان</string>
    <string name="chat_identity_changed_body">قام %1$s بتسجيل جهاز جديد أو تحديث مفتاح الأمان الخاص به. تحقّق من رقم الأمان قبل إرسال رسائل حساسة.</string>
    <string name="chat_accept_new_key">الوثوق بالمفتاح الجديد</string>
    <string name="chat_expiry_label">الرسائل المؤقتة</string>
    <string name="chat_expiry_5m">5 دقائق</string>
    <string name="chat_expiry_24h">24 ساعة</string>
    <string name="chat_expiry_7d">7 أيام</string>
    <string name="chat_expiry_29d">29 يوماً</string>
    <string name="chat_status_sending">جارٍ الإرسال…</string>
    <string name="chat_status_sent">أُرسلت</string>
    <string name="chat_status_delivered">تم التسليم</string>
    <string name="chat_status_read">تمت القراءة</string>
    <string name="chat_status_failed">تعذّر الإرسال</string>
    <string name="chat_typing">يكتب الآن…</string>
    <string name="chat_last_seen_just_now">آخر ظهور منذ لحظات</string>
    <string name="chat_last_seen_at">آخر ظهور %1$s</string>
    <string name="chat_last_seen_yesterday">آخر ظهور أمس، %1$s</string>
    <string name="chat_attach">إرفاق ملف</string>
    <string name="chat_attach_image">صورة</string>
    <string name="chat_attach_document">مستند</string>
    <string name="chat_attach_remove">إزالة المرفق</string>
    <string name="chat_attachment_too_large">حجم الملف يتجاوز الحد الأقصى المسموح به (12 ميجابايت).</string>
    <string name="chat_attachment_read_error">تعذّر قراءة الملف المحدد.</string>
    <string name="chat_attachment_open_hint">اضغط للفتح</string>
    <string name="chat_attachment_no_viewer">لا يوجد تطبيق مثبّت على هذا الجهاز لفتح هذا الملف.</string>
    <string name="chat_attachment_image_preview">معاينة الصورة</string>
    <string name="chat_attachment_photo_label">صورة</string>
    <string name="family_title">أفراد العائلة المعتمدون</string>
    <string name="family_empty">لا يوجد أعضاء معتمدون آخرون بعد.</string>
    <string name="family_status_online">متصل الآن</string>
    <string name="family_status_offline">غير متصل</string>
    <string name="family_status_hidden">مخفي للخصوصية</string>
    <string name="family_message_action">مراسلة</string>
    <string name="admin_title">إدارة عضوية العائلة</string>
    <string name="admin_pending_section">طلبات بانتظار الموافقة</string>
    <string name="admin_members_section">الأعضاء</string>
    <string name="admin_approve">موافقة</string>
    <string name="admin_reject">رفض</string>
    <string name="admin_suspend">تعليق</string>
    <string name="admin_reactivate">إعادة تفعيل</string>
    <string name="admin_empty_pending">لا توجد طلبات انضمام معلّقة.</string>
    <string name="admin_privacy_notice">سياسة الخصوصية الصفرية: يدير المسؤول العضوية فقط ولا يمكنه مطلقاً قراءة الرسائل أو المفاتيح أو المواقع.</string>

    <!-- Settings -->
    <string name="settings_title">الإعدادات</string>
    <string name="settings_appearance">المظهر واللغة</string>
    <string name="settings_theme">السمة</string>
    <string name="settings_theme_system">النظام</string>
    <string name="settings_theme_light">فاتح</string>
    <string name="settings_theme_dark">داكن</string>
    <string name="settings_language">اللغة</string>
    <string name="settings_lang_system">لغة النظام</string>
    <string name="settings_lang_english">English (LTR)</string>
    <string name="settings_lang_arabic">العربية (RTL)</string>
    <string name="settings_privacy">عناصر الخصوصية</string>
    <string name="settings_hide_online">إخفاء حالة الاتصال</string>
    <string name="settings_hide_online_desc">منع باقي الأعضاء من رؤية ما إذا كنت متصلاً الآن.</string>
    <string name="settings_hide_last_seen">إخفاء آخر ظهور</string>
    <string name="settings_hide_last_seen_desc">منع باقي الأعضاء من قراءة توقيت آخر ظهور لك.</string>
    <string name="settings_security_vault">الأمان والخزنة المحلية</string>
    <string name="settings_username_section">اسم المستخدم</string>
    <string name="settings_username_unset">غير معيّن بعد — مطلوب قبل إضافة جهات الاتصال</string>
    <string name="settings_username_change">تغيير اسم المستخدم</string>
    <string name="settings_username_set">تعيين اسم المستخدم</string>
    <string name="settings_username_dialog_title">اختر اسم المستخدم</string>
    <string name="settings_username_save">حفظ</string>
    <string name="settings_username_updated">تم تحديث اسم المستخدم.</string>
    <string name="settings_device_id">معرّف الجهاز النشط</string>
    <string name="settings_key_version">إصدار مفتاح الهوية</string>
    <string name="settings_vault_cipher">التخزين: Room + SQLCipher AES-256 محمي بـ Keystore</string>
    <string name="settings_account_actions">الحساب</string>
    <string name="settings_delete_account">حذف حسابي</string>
    <string name="settings_delete_confirm_title">حذف الحساب نهائياً؟</string>
    <string name="settings_delete_confirm_body">سيتم مسح ملفك الشخصي وإلغاء مفاتيح هويتك وتنظيف مجموعاتك وحذف قاعدة البيانات المحلية المشفّرة نهائياً.</string>
    <string name="settings_confirm_delete">حذف نهائي</string>
    <string name="common_cancel">إلغاء</string>
    <string name="common_close">إغلاق</string>
    <string name="common_loading">جارٍ التحميل…</string>
    <string name="common_error_prefix">خطأ: %1$s</string>

    <!-- In-App Self-Update -->
    <string name="settings_updates_section">تحديثات التطبيق</string>
    <string name="settings_app_version_label">إصدار التطبيق</string>
    <string name="settings_app_version_value">%1$s (%2$d)</string>
    <string name="settings_check_updates">التحقق من التحديثات</string>
    <string name="update_status_checking">جارٍ التحقق من التحديثات…</string>
    <string name="update_status_up_to_date">لديك أحدث إصدار بالفعل.</string>
    <string name="update_status_available">يتوفر تحديث جديد: v%1$s</string>
    <string name="update_dialog_title">تحديث جديد متاح</string>
    <string name="update_dialog_version_size">الإصدار %1$s • %2$s</string>
    <string name="update_dialog_changelog_label">ما الجديد</string>
    <string name="update_dialog_update_now">تحديث الآن</string>
    <string name="update_dialog_later">لاحقاً</string>
    <string name="update_dialog_downloading">جارٍ تنزيل التحديث… %1$d%%</string>
    <string name="update_dialog_downloading_indeterminate">جارٍ تنزيل التحديث…</string>
    <string name="update_dialog_verifying">جارٍ التحقق من حزمة التحديث…</string>
    <string name="update_dialog_permission_needed">اسمح لتطبيق AmKa بتثبيت التطبيقات من إعدادات النظام، ثم اضغط تثبيت التحديث للمتابعة.</string>
    <string name="update_dialog_open_settings">فتح الإعدادات</string>
    <string name="update_dialog_retry_install">تثبيت التحديث</string>
    <string name="update_error_download_failed">تعذّر تنزيل حزمة التحديث. يرجى المحاولة مرة أخرى.</string>
    <string name="update_error_size_mismatch">حجم الملف المنزّل لا يطابق بيانات الإصدار.</string>
    <string name="update_error_sha256_mismatch">فشل التحقق الأمني: بصمة الملف المنزّل غير مطابقة.</string>
    <string name="update_error_invalid_apk">الملف المنزّل ليس حزمة تثبيت صالحة لنظام أندرويد.</string>
    <string name="update_error_package_mismatch">حزمة التحديث تخص تطبيقاً مختلفاً.</string>
    <string name="update_error_signing_mismatch">تعذّر التحديث المباشر: حزمة APK المنزّلة موقّعة بمفتاح مختلف عن التطبيق المثبّت حالياً.</string>
    <string name="update_error_install_launch">تعذّر فتح مثبّت النظام على هذا الجهاز.</string>
</resources>
```

## app/src/main/res/values-ar/themes.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="TextAppearance.AmKa" parent="@android:style/TextAppearance.DeviceDefault">
        <item name="android:fontFamily">@font/cairo</item>
    </style>

    <style name="Theme.AmKa" parent="android:Theme.DeviceDefault.Light.NoActionBar">
        <item name="android:fontFamily">@font/cairo</item>
        <item name="android:textAppearance">@style/TextAppearance.AmKa</item>
    </style>
</resources>
```

## app/src/main/res/values-night/themes.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="TextAppearance.AmKa" parent="@android:style/TextAppearance.DeviceDefault">
        <item name="android:fontFamily">@font/cairo</item>
    </style>

    <style name="Theme.AmKa" parent="android:Theme.DeviceDefault.NoActionBar">
        <item name="android:fontFamily">@font/cairo</item>
        <item name="android:textAppearance">@style/TextAppearance.AmKa</item>
    </style>
</resources>
```

## app/src/main/res/values/colors.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="purple_200">#FFBB86FC</color>
    <color name="purple_500">#FF6200EE</color>
    <color name="purple_700">#FF3700B3</color>
    <color name="teal_200">#FF03DAC5</color>
    <color name="teal_700">#FF018786</color>
    <color name="black">#FF000000</color>
    <color name="white">#FFFFFFFF</color>
</resources>
```

## app/src/main/res/values/strings.xml
```xml
<resources>
    <string name="app_name">AmKa</string>
    <string name="app_tagline">Private Family Sanctuary</string>
    <string name="app_subtitle">End-to-end encrypted messaging exclusively for your family circle</string>

    <!-- Navigation -->
    <string name="nav_chats">Chats</string>
    <string name="nav_family">Family</string>
    <string name="nav_admin">Admin</string>
    <string name="nav_settings">Settings</string>

    <!-- Auth -->
    <string name="auth_welcome_title">Welcome to AmKa</string>
    <string name="auth_welcome_body">Sign in or create your family profile. Every member must be approved by the family admin before joining chats.</string>
    <string name="auth_tab_sign_in">Sign In</string>
    <string name="auth_tab_register">Create Account</string>
    <string name="auth_first_name">First Name</string>
    <string name="auth_last_name">Last Name</string>
    <string name="auth_email">Email Address</string>
    <string name="auth_password">Password</string>
    <string name="auth_phone_optional">Phone Number (optional)</string>
    <string name="auth_username">Username</string>
    <string name="auth_username_hint">lowercase letters, numbers, underscores (3–20)</string>
    <string name="auth_sign_in_email">Sign In with Email</string>
    <string name="auth_register_email">Request Family Access</string>
    <string name="auth_or_divider">or</string>
    <string name="auth_continue_google">Sign in with Google</string>
    <string name="auth_forgot_password">Forgot password?</string>
    <string name="auth_reset_sent">Password reset instructions sent if the account exists.</string>
    <string name="auth_err_invalid_email">Please enter a valid email address.</string>
    <string name="auth_err_short_password">Password must be at least 8 characters.</string>
    <string name="auth_err_missing_name">Please enter both your first and last name.</string>
    <string name="auth_err_invalid_username">Username must be 3–20 characters using lowercase letters, numbers, or underscores.</string>
    <string name="auth_err_firebase_unconfigured">Firebase Spark config (google-services.json) is not bundled yet. Add your project file to enable live sign-in.</string>
    <string name="auth_spark_banner_title">Zero-Cost Spark Backend Pending</string>
    <string name="auth_spark_banner_body">Add your manual Firebase Spark google-services.json (default database) to connect Auth &amp; Firestore.</string>

    <!-- Approval / Gate States -->
    <string name="gate_pending_title">Awaiting Family Approval</string>
    <string name="gate_pending_body">Your identity keys and profile have been submitted securely. The family admin will review your request shortly.</string>
    <string name="gate_rejected_title">Access Not Approved</string>
    <string name="gate_rejected_body">Your request to join this private family circle was not approved. Contact your family administrator if this is a mistake.</string>
    <string name="gate_suspended_title">Account Suspended</string>
    <string name="gate_suspended_body">Access to family chats has been temporarily paused by the family administrator.</string>
    <string name="gate_deleted_title">Account Permanently Closed</string>
    <string name="gate_deleted_body">This account has been scrubbed and permanently tombstoned. Reuse of a deleted identity requires a new account registration.</string>
    <string name="gate_superseded_title">Device Replaced by Another Sign-In</string>
    <string name="gate_superseded_body">Another device became the active Signal identity for this account (binding #%1$d). Re-verify or sign in again to re-authorize this device.</string>
    <string name="gate_reclaim_device">Re-authorize This Device</string>
    <string name="gate_local_identity_title">Encryption Keys Missing on This Device</string>
    <string name="gate_local_identity_body">Your local encryption keys are missing on this device (for example, app data was cleared or restored). Messaging cannot send or decrypt messages until new encryption keys are created here.</string>
    <string name="gate_local_identity_note">Your contacts will see a notice that this device is using a new encryption identity.</string>
    <string name="gate_reinit_keys">Re-initialize encryption keys</string>
    <string name="gate_local_identity_missing_error">Local encryption keys are missing on this device. Re-initialize your encryption keys to continue messaging.</string>
    <string name="gate_err_recent_auth_required">A recent sign-in is required for this security action. Please sign out and sign in again to continue.</string>
    <string name="gate_refresh_status">Check Status</string>
    <string name="gate_sign_out">Sign Out</string>

    <!-- Security Alert -->
    <string name="alert_new_device_title">New Device Sign-In Detected</string>
    <string name="alert_new_device_body">Device \"%1$s\" became active (binding #%2$d). Verify this was you; your Signal identity key was rotated.</string>
    <string name="alert_acknowledge">Acknowledge</string>

    <!-- Chats / E2EE Messaging -->
    <string name="chats_empty_title">No conversations yet</string>
    <string name="chats_empty_body">Your messages are end-to-end encrypted and stored privately on your device.</string>
    <string name="chats_vault_ready">Local Encrypted Vault Ready</string>
    <string name="chats_vault_error">Could not open local encrypted storage.</string>
    <string name="chats_new_chat">New Chat</string>
    <string name="chats_add_contact">Add Contact</string>
    <string name="chats_add_contact_subtitle">Enter a family member\'s exact username to add them privately.</string>
    <string name="chats_add_contact_username_label">Username</string>
    <string name="chats_add_contact_search">Find</string>
    <string name="chats_add_contact_confirm">Add Contact &amp; Start Chat</string>
    <string name="chats_add_contact_contacts_header">Added Contacts</string>
    <string name="chats_add_contact_threads_header">Conversations</string>
    <string name="chats_add_contact_set_username_hint">Set your own username in Settings before adding contacts or letting family members find you.</string>
    <string name="chats_add_contact_err_not_found">No member was found with that username.</string>
    <string name="chats_add_contact_err_unapproved">This account is not approved for family messaging yet.</string>
    <string name="chats_add_contact_err_self">You cannot add your own username as a contact.</string>
    <string name="chats_add_contact_err_blocked">You cannot add this member due to privacy block settings.</string>
    <string name="chats_add_contact_err_own_username_required">Please set your own username in Settings first.</string>
    <string name="chats_start_with">Start Chat</string>
    <string name="chats_tap_member_hint">Tap + to add a family contact by username.</string>
    <string name="chats_no_messages_yet">No messages yet</string>
    <string name="chat_empty_subtitle">Messages with %1$s are end-to-end encrypted.</string>
    <string name="chat_e2ee_badge">End-to-End Encrypted</string>
    <string name="chat_more_options">More options</string>
    <string name="chat_input_hint">Message</string>
    <string name="chat_send">Send</string>
    <string name="chat_back">Back</string>
    <string name="chat_safety_number_menu">Verify Encryption</string>
    <string name="chat_safety_number_title">Safety Number</string>
    <string name="chat_safety_number_body">Compare this safety number in person or over a call with %1$s to verify encryption keys.</string>
    <string name="chat_safety_number_pending">Exchange a message first to compute your shared safety number.</string>
    <string name="chat_verify_identity">Mark as Verified</string>
    <string name="chat_verified_badge">Verified</string>
    <string name="chat_identity_changed_title">Security Key Changed</string>
    <string name="chat_identity_changed_body">%1$s registered a new device or updated their security key. Verify their safety number before sending sensitive messages.</string>
    <string name="chat_accept_new_key">Trust New Key</string>
    <string name="chat_expiry_label">Disappearing Messages</string>
    <string name="chat_expiry_5m">5 minutes</string>
    <string name="chat_expiry_24h">24 hours</string>
    <string name="chat_expiry_7d">7 days</string>
    <string name="chat_expiry_29d">29 days</string>
    <string name="chat_status_sending">Sending…</string>
    <string name="chat_status_sent">Sent</string>
    <string name="chat_status_delivered">Delivered</string>
    <string name="chat_status_read">Read</string>
    <string name="chat_status_failed">Failed</string>
    <string name="chat_typing">Typing…</string>
    <string name="chat_last_seen_just_now">Last seen just now</string>
    <string name="chat_last_seen_at">Last seen %1$s</string>
    <string name="chat_last_seen_yesterday">Last seen yesterday, %1$s</string>
    <string name="chat_attach">Attach file</string>
    <string name="chat_attach_image">Image</string>
    <string name="chat_attach_document">Document</string>
    <string name="chat_attach_remove">Remove attachment</string>
    <string name="chat_attachment_too_large">File exceeds the 12 MB encrypted relay limit.</string>
    <string name="chat_attachment_read_error">Could not read the selected file.</string>
    <string name="chat_attachment_open_hint">Tap to open</string>
    <string name="chat_attachment_no_viewer">No app installed on this device can open this file.</string>
    <string name="chat_attachment_image_preview">Image preview</string>
    <string name="chat_attachment_photo_label">Photo</string>
    <string name="family_title">Approved Family Circle</string>
    <string name="family_empty">No other approved members yet.</string>
    <string name="family_status_online">Online</string>
    <string name="family_status_offline">Offline</string>
    <string name="family_status_hidden">Privacy Hidden</string>
    <string name="family_message_action">Message</string>
    <string name="admin_title">Family Membership Gate</string>
    <string name="admin_pending_section">Pending Requests</string>
    <string name="admin_members_section">Members</string>
    <string name="admin_approve">Approve</string>
    <string name="admin_reject">Reject</string>
    <string name="admin_suspend">Suspend</string>
    <string name="admin_reactivate">Reactivate</string>
    <string name="admin_empty_pending">No pending membership requests.</string>
    <string name="admin_privacy_notice">Zero-access policy: Admins manage membership only and can never view messages, keys, blocks, or locations.</string>

    <!-- Settings -->
    <string name="settings_title">Settings</string>
    <string name="settings_appearance">Appearance &amp; Language</string>
    <string name="settings_theme">Theme</string>
    <string name="settings_theme_system">System</string>
    <string name="settings_theme_light">Light</string>
    <string name="settings_theme_dark">Dark</string>
    <string name="settings_language">Language</string>
    <string name="settings_lang_system">System</string>
    <string name="settings_lang_english">English (LTR)</string>
    <string name="settings_lang_arabic">العربية (RTL)</string>
    <string name="settings_privacy">Privacy Controls</string>
    <string name="settings_hide_online">Hide Online Status</string>
    <string name="settings_hide_online_desc">Block other members from reading whether you are currently online.</string>
    <string name="settings_hide_last_seen">Hide Last Seen</string>
    <string name="settings_hide_last_seen_desc">Block other members from reading your last seen timestamp.</string>
    <string name="settings_security_vault">Security &amp; Local Vault</string>
    <string name="settings_username_section">Username</string>
    <string name="settings_username_unset">Not set yet — required before adding contacts</string>
    <string name="settings_username_change">Change Username</string>
    <string name="settings_username_set">Set Username</string>
    <string name="settings_username_dialog_title">Choose Your Username</string>
    <string name="settings_username_save">Save</string>
    <string name="settings_username_updated">Username updated.</string>
    <string name="settings_device_id">Active Device ID</string>
    <string name="settings_key_version">Identity Key Version</string>
    <string name="settings_vault_cipher">Storage: Room + SQLCipher AES-256 (Keystore Wrapped)</string>
    <string name="settings_account_actions">Account</string>
    <string name="settings_delete_account">Delete My Account</string>
    <string name="settings_delete_confirm_title">Permanently Delete Account?</string>
    <string name="settings_delete_confirm_body">This scrubs your profile, revokes your identity keys, clears your subcollections, and deletes your local encrypted database. This cannot be undone.</string>
    <string name="settings_confirm_delete">Delete Permanently</string>
    <string name="common_cancel">Cancel</string>
    <string name="common_close">Close</string>
    <string name="common_loading">Loading…</string>
    <string name="common_error_prefix">Error: %1$s</string>

    <!-- In-App Self-Update -->
    <string name="settings_updates_section">App Updates</string>
    <string name="settings_app_version_label">App Version</string>
    <string name="settings_app_version_value">%1$s (%2$d)</string>
    <string name="settings_check_updates">Check for Updates</string>
    <string name="update_status_checking">Checking for updates…</string>
    <string name="update_status_up_to_date">You are on the latest version.</string>
    <string name="update_status_available">Update available: v%1$s</string>
    <string name="update_dialog_title">Update Available</string>
    <string name="update_dialog_version_size">Version %1$s • %2$s</string>
    <string name="update_dialog_changelog_label">What\'s New</string>
    <string name="update_dialog_update_now">Update now</string>
    <string name="update_dialog_later">Later</string>
    <string name="update_dialog_downloading">Downloading update… %1$d%%</string>
    <string name="update_dialog_downloading_indeterminate">Downloading update…</string>
    <string name="update_dialog_verifying">Verifying update package…</string>
    <string name="update_dialog_permission_needed">Allow AmKa to install apps in system settings, then tap Install Update to continue.</string>
    <string name="update_dialog_open_settings">Open Settings</string>
    <string name="update_dialog_retry_install">Install Update</string>
    <string name="update_error_download_failed">Failed to download the update package. Please try again.</string>
    <string name="update_error_size_mismatch">Downloaded file size does not match release metadata.</string>
    <string name="update_error_sha256_mismatch">Security check failed: downloaded file checksum does not match.</string>
    <string name="update_error_invalid_apk">Downloaded file is not a valid Android installer package.</string>
    <string name="update_error_package_mismatch">Downloaded APK belongs to a different application ID.</string>
    <string name="update_error_signing_mismatch">In-place update blocked: the downloaded APK is signed with a different key than the installed app.</string>
    <string name="update_error_install_launch">Could not launch the system installer on this device.</string>
</resources>
```

## app/src/main/res/values/themes.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="TextAppearance.AmKa" parent="@android:style/TextAppearance.DeviceDefault">
        <item name="android:fontFamily">@font/cairo</item>
    </style>

    <style name="Theme.AmKa" parent="android:Theme.DeviceDefault.Light.NoActionBar">
        <item name="android:fontFamily">@font/cairo</item>
        <item name="android:textAppearance">@style/TextAppearance.AmKa</item>
    </style>
</resources>
```

## app/src/main/res/xml/backup_rules.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<full-backup-content>
    <exclude domain="root" path="." />
    <exclude domain="database" path="." />
    <exclude domain="sharedpref" path="." />
    <exclude domain="file" path="." />
</full-backup-content>
```

## app/src/main/res/xml/data_extraction_rules.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<data-extraction-rules>
    <cloud-backup>
        <exclude domain="root" path="." />
        <exclude domain="database" path="." />
        <exclude domain="sharedpref" path="." />
        <exclude domain="file" path="." />
    </cloud-backup>
    <device-transfer>
        <exclude domain="root" path="." />
        <exclude domain="database" path="." />
        <exclude domain="sharedpref" path="." />
        <exclude domain="file" path="." />
    </device-transfer>
</data-extraction-rules>
```

## app/src/main/res/xml/file_paths.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<paths xmlns:android="http://schemas.android.com/apk/res/android">
    <files-path
        name="amka_media"
        path="amka_media/" />
    <cache-path
        name="updates"
        path="updates/" />
</paths>
```

## app/src/test/java/com/amka/ubayusuf/ExampleRobolectricTest.kt
```kotlin
package com.amka.ubayusuf

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.i18n.resolveLocaleState
import com.amka.ubayusuf.core.preferences.AppLanguage
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `applicationId and namespace resolve to com_amka_ubayusuf`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("com.amka.ubayusuf", BuildConfig.APPLICATION_ID)
    assertEquals("com.amka.ubayusuf", context.packageName)
  }

  @Test
  fun `app name matches AmKa in default and arabic resources`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("AmKa", context.getString(R.string.app_name))

    val arConfig = Configuration(context.resources.configuration).apply {
      setLocale(Locale.forLanguageTag("ar"))
    }
    val arContext = context.createConfigurationContext(arConfig)
    assertFalse(arContext.getString(R.string.auth_welcome_title).isBlank())
    assertEquals("العربية (RTL)", arContext.getString(R.string.settings_lang_arabic))
  }

  @Test
  fun `resolveLocaleState enforces RTL for Arabic and LTR for English`() {
    val arState = resolveLocaleState(AppLanguage.ARABIC, Locale.ENGLISH)
    assertTrue(arState.isArabic)
    assertEquals(LayoutDirection.Rtl, arState.layoutDirection)

    val enState = resolveLocaleState(AppLanguage.ENGLISH, Locale.forLanguageTag("ar"))
    assertFalse(enState.isArabic)
    assertEquals(LayoutDirection.Ltr, enState.layoutDirection)

    val sysArState = resolveLocaleState(AppLanguage.SYSTEM, Locale.forLanguageTag("ar"))
    assertTrue(sysArState.isArabic)
    assertEquals(LayoutDirection.Rtl, sysArState.layoutDirection)
  }
}
```

## app/src/test/java/com/amka/ubayusuf/ExampleUnitTest.kt
```kotlin
package com.amka.ubayusuf

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }
}
```

## app/src/test/java/com/amka/ubayusuf/core/crypto/AttachmentCodecTest.kt
```kotlin
package com.amka.ubayusuf.core.crypto

import java.security.GeneralSecurityException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AttachmentCodecTest {

  @Test
  fun `chunking and reassembly preserves byte array larger than 1MB`() {
    val sizeBytes = 1_654_321 // > 1.5 MB
    val original = ByteArray(sizeBytes) { idx -> ((idx * 31 + 7) and 0xFF).toByte() }

    val chunks = AttachmentCodec.splitIntoChunks(original)
    assertEquals(4, chunks.size) // ceil(1_654_321 / 550_000) == 4
    chunks.forEach { chunk ->
      assertTrue(chunk.size <= AttachmentCodec.DEFAULT_CHUNK_SIZE_BYTES)
      assertTrue(chunk.size <= AttachmentCodec.MAX_RULE_CHUNK_BYTES)
    }

    val reassembled = AttachmentCodec.reassembleChunks(chunks)
    assertEquals(original.size, reassembled.size)
    assertArrayEquals(original, reassembled)
  }

  @Test
  fun `aes256 gcm encryptAndChunk and reassembleAndDecrypt works up to 12MB limit`() {
    val sizeBytes = AttachmentCodec.MAX_ATTACHMENT_BYTES.toInt() // exact 12,000,000 bytes
    val original = ByteArray(sizeBytes) { idx -> ((idx * 17 + 3) and 0xFF).toByte() }

    val encrypted = AttachmentCodec.encryptAndChunk(original)
    assertEquals(22, encrypted.chunks.size) // ceil(12_000_000 / 550_000) == 22 (<= 24)
    assertTrue(encrypted.chunks.size <= AttachmentCodec.MAX_CHUNKS_PER_MESSAGE)
    encrypted.chunks.forEach { chunk ->
      assertTrue(chunk.size in 1..AttachmentCodec.MAX_RULE_CHUNK_BYTES)
    }
    assertFalse(encrypted.chunks.first().contentEquals(original.copyOfRange(0, encrypted.chunks.first().size)))

    val decrypted = AttachmentCodec.reassembleAndDecrypt(encrypted.chunks, encrypted.aesKeyB64)
    assertArrayEquals(original, decrypted)
  }

  @Test
  fun `supports up to 24 chunks across 12MB encrypted payload`() {
    val sizeBytes = AttachmentCodec.MAX_ATTACHMENT_BYTES.toInt() // 12,000,000 bytes (+28B AES-GCM overhead)
    val original = ByteArray(sizeBytes) { idx -> ((idx * 13 + 5) and 0xFF).toByte() }

    val encrypted = AttachmentCodec.encryptAndChunk(original, chunkSizeBytes = 505_000)
    assertEquals(AttachmentCodec.MAX_CHUNKS_PER_MESSAGE, encrypted.chunks.size) // exact 24 chunks (0..23)
    encrypted.chunks.forEach { chunk ->
      assertTrue(chunk.size in 1..AttachmentCodec.MAX_RULE_CHUNK_BYTES)
    }

    val decrypted = AttachmentCodec.reassembleAndDecrypt(encrypted.chunks, encrypted.aesKeyB64)
    assertArrayEquals(original, decrypted)
  }

  @Test
  fun `rejects oversized payload and detects GCM authentication tag tampering`() {
    val oversized = ByteArray(AttachmentCodec.MAX_ATTACHMENT_BYTES.toInt() + 1) { 1 }
    assertThrows(IllegalArgumentException::class.java) {
      AttachmentCodec.encryptAndChunk(oversized)
    }

    val sample = ByteArray(1_200_000) { idx -> (idx and 0xFF).toByte() }
    val encrypted = AttachmentCodec.encryptAndChunk(sample)
    val tamperedChunks = encrypted.chunks.map { it.copyOf() }
    tamperedChunks[1][10] = (tamperedChunks[1][10].toInt() xor 0xFF).toByte()

    assertThrows(GeneralSecurityException::class.java) {
      AttachmentCodec.reassembleAndDecrypt(tamperedChunks, encrypted.aesKeyB64)
    }
  }
}
```

## app/src/test/java/com/amka/ubayusuf/core/crypto/SignalIdentityManagerTest.kt
```kotlin
package com.amka.ubayusuf.core.crypto

import android.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.signal.libsignal.protocol.IdentityKeyPair
import org.signal.libsignal.protocol.kem.KEMPublicKey
import org.signal.libsignal.protocol.state.KyberPreKeyRecord
import org.signal.libsignal.protocol.state.PreKeyRecord
import org.signal.libsignal.protocol.state.SignedPreKeyRecord

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SignalIdentityManagerTest {

  @Test
  fun `generates valid libsignal identity signed prekey kyber PQ prekey and otk batch`() {
    val manager = SignalIdentityManager()
    val bundle = manager.generateIdentityAndPreKeys(keyVersion = 2, otkCount = 5)

    assertEquals(2, bundle.keyVersion)
    assertEquals(2, bundle.signedPreKeyId)
    assertEquals(2, bundle.kyberPreKeyId)
    assertEquals(5, bundle.oneTimePreKeys.size)
    assertEquals(200_001, bundle.oneTimePreKeys.first().keyId)

    val identityPair = IdentityKeyPair(Base64.decode(bundle.identityKeyPairB64, Base64.NO_WRAP))
    val spkRecord = SignedPreKeyRecord(Base64.decode(bundle.signedPreKeyRecordB64, Base64.NO_WRAP))
    val sigBytes = Base64.decode(bundle.signedPreKeySigB64, Base64.NO_WRAP)

    val validSignature =
      identityPair.publicKey.publicKey.verifySignature(
        spkRecord.keyPair.publicKey.serialize(),
        sigBytes,
      )
    assertTrue("SignedPreKey signature must verify against IdentityKeyPair", validSignature)

    val kyberRecord = KyberPreKeyRecord(Base64.decode(bundle.kyberPreKeyRecordB64, Base64.NO_WRAP))
    val kyberPub = KEMPublicKey(Base64.decode(bundle.kyberPreKeyPubB64, Base64.NO_WRAP))
    val kyberSig = Base64.decode(bundle.kyberPreKeySigB64, Base64.NO_WRAP)
    assertEquals(2, kyberRecord.id)
    assertTrue(
      "Kyber prekey signature must verify against IdentityKeyPair",
      identityPair.publicKey.publicKey.verifySignature(kyberPub.serialize(), kyberSig),
    )

    bundle.oneTimePreKeys.forEach { otk ->
      val parsed = PreKeyRecord(Base64.decode(otk.serializedRecordB64, Base64.NO_WRAP))
      assertEquals(otk.keyId, parsed.id)
      assertEquals(2, otk.keyVersion)
    }

    // Safety number computation must be deterministic and symmetric.
    val bundleBob = manager.generateIdentityAndPreKeys(keyVersion = 1, otkCount = 2)
    val bobIdentity = IdentityKeyPair(Base64.decode(bundleBob.identityKeyPairB64, Base64.NO_WRAP)).publicKey
    val fpA = manager.computeSafetyNumber("alice", identityPair.publicKey, "bob", bobIdentity)
    val fpB = manager.computeSafetyNumber("bob", bobIdentity, "alice", identityPair.publicKey)
    assertEquals(60, fpA.length)
    assertEquals(fpA, fpB)

    val devId = manager.generateDeviceId()
    assertTrue(devId.startsWith("and_"))
    assertEquals(36, devId.length)
  }
}
```

## app/src/test/java/com/amka/ubayusuf/core/crypto/SignalMessagingProtocolTest.kt
```kotlin
package com.amka.ubayusuf.core.crypto

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.signal.libsignal.protocol.DuplicateMessageException
import org.signal.libsignal.protocol.ReusedBaseKeyException
import org.signal.libsignal.protocol.SignalProtocolAddress
import org.signal.libsignal.protocol.UntrustedIdentityException
import org.signal.libsignal.protocol.ecc.ECKeyPair
import org.signal.libsignal.protocol.message.CiphertextMessage
import org.signal.libsignal.protocol.message.PreKeySignalMessage
import org.signal.libsignal.protocol.message.SignalMessage

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SignalMessagingProtocolTest {

  private class InMemoryTestKeyWrapping : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(
        ciphertextB64 = Base64.encodeToString(plaintext, Base64.NO_WRAP),
        ivB64 = Base64.encodeToString(byteArrayOf(7, 8, 9), Base64.NO_WRAP),
      )

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  private suspend fun provisionUser(
    uid: String,
    provider: AmKaDatabaseProvider,
    manager: SignalIdentityManager,
    keyVersion: Int = 1,
    otkCount: Int = 3,
  ): GeneratedIdentityBundle {
    val db = provider.getDatabaseForUser(uid)
    val bundle = manager.generateIdentityAndPreKeys(keyVersion = keyVersion, otkCount = otkCount)
    db.signalKeyDao().upsertIdentity(
      SignalIdentityEntity(
        uid = uid,
        deviceId = "and_${uid}_dev",
        keyVersion = keyVersion,
        registrationId = bundle.registrationId,
        identityKeyPairB64 = bundle.identityKeyPairB64,
        identityKeyPubB64 = bundle.identityKeyPubB64,
        signedPreKeyId = bundle.signedPreKeyId,
        signedPreKeyRecordB64 = bundle.signedPreKeyRecordB64,
        kyberPreKeyId = bundle.kyberPreKeyId,
        kyberPreKeyRecordB64 = bundle.kyberPreKeyRecordB64,
        createdAtMs = 1_000L,
      )
    )
    db.signalKeyDao().upsertPreKeys(
      bundle.oneTimePreKeys.map { otk ->
        SignalPreKeyEntity(
          uid = uid,
          keyVersion = otk.keyVersion,
          keyId = otk.keyId,
          recordB64 = otk.serializedRecordB64,
        )
      }
    )
    return bundle
  }

  private fun toPeerMaterial(
    peerUid: String,
    bundle: GeneratedIdentityBundle,
    includeOtk: Boolean = true,
  ): PeerPreKeyMaterial {
    val otk = if (includeOtk) bundle.oneTimePreKeys.firstOrNull() else null
    return PeerPreKeyMaterial(
      peerUid = peerUid,
      registrationId = bundle.registrationId,
      identityKeyPubB64 = bundle.identityKeyPubB64,
      signedPreKeyId = bundle.signedPreKeyId,
      signedPreKeyPubB64 = bundle.signedPreKeyPubB64,
      signedPreKeySigB64 = bundle.signedPreKeySigB64,
      kyberPreKeyId = bundle.kyberPreKeyId,
      kyberPreKeyPubB64 = bundle.kyberPreKeyPubB64,
      kyberPreKeySigB64 = bundle.kyberPreKeySigB64,
      oneTimePreKeyId = otk?.keyId,
      oneTimePreKeyPubB64 = otk?.publicKeyB64,
    )
  }

  @Test
  fun `pqxdh session establishment bidirectional messaging ratchet progression replay protection and restart persistence`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_signal_e2ee_test").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { File(tmpDir, "signal_prefs.preferences_pb") },
          )
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val aliceUid = "alice_uid_01"
      val bobUid = "bob_uid_02"
      val manager = SignalIdentityManager()
      val engine = SignalMessagingEngine()

      // Separate providers simulate separate user devices with separate encrypted SQLite files.
      val aliceProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        provisionUser(aliceUid, aliceProvider, manager, keyVersion = 1, otkCount = 3)
        val bobBundle = provisionUser(bobUid, bobProvider, manager, keyVersion = 1, otkCount = 3)

        val aliceStore = SqlCipherSignalProtocolStore.openForUser(aliceUid, aliceProvider)!!
        val bobStore = SqlCipherSignalProtocolStore.openForUser(bobUid, bobProvider)!!
        assertEquals(3, bobStore.remainingPreKeyCount())
        assertFalse(engine.hasSession(aliceStore, bobUid))

        // 1. PQXDH Session establishment (Alice -> Bob PreKeyBundle).
        engine.establishSession(aliceStore, toPeerMaterial(bobUid, bobBundle, includeOtk = true))
        assertTrue(engine.hasSession(aliceStore, bobUid))

        // 2. First message uses PREKEY_TYPE (3) containing Kyber ciphertext + ephemeral PQ key.
        val msg1 = WireMessageEnvelope(msgId = "m1", senderUid = aliceUid, text = "Hello Bob", sentAtMs = 1000L, expiresInMs = 60_000L)
        val cipher1 = engine.encryptEnvelope(aliceStore, bobUid, msg1)
        assertEquals(CiphertextMessage.PREKEY_TYPE, cipher1.signalMsgType)

        // Verify plaintext is NOT leaked inside serialized ciphertext.
        val rawCipherTextUtf8 = String(cipher1.ciphertext, Charsets.ISO_8859_1)
        assertFalse(rawCipherTextUtf8.contains("Hello Bob"))

        // Bob decrypts PreKeySignalMessage, establishes matching session, consumes OTK.
        val dec1 = engine.decryptEnvelope(bobStore, aliceUid, cipher1.signalMsgType, cipher1.ciphertext)
        assertEquals("Hello Bob", dec1.envelope.text)
        assertFalse(dec1.identityChanged)
        assertEquals(2, bobStore.remainingPreKeyCount())
        assertTrue(engine.hasSession(bobStore, aliceUid))

        // 3. Double Ratchet progression: identical plaintext yields distinct ciphertexts & advancing counters.
        val msg2a = WireMessageEnvelope(msgId = "m2a", senderUid = aliceUid, text = "Same secret", sentAtMs = 2000L, expiresInMs = 60_000L)
        val msg2b = WireMessageEnvelope(msgId = "m2b", senderUid = aliceUid, text = "Same secret", sentAtMs = 3000L, expiresInMs = 60_000L)
        val cipher2a = engine.encryptEnvelope(aliceStore, bobUid, msg2a)
        val cipher2b = engine.encryptEnvelope(aliceStore, bobUid, msg2b)
        assertFalse("Ratchet must produce distinct ciphertexts", cipher2a.ciphertext.contentEquals(cipher2b.ciphertext))
        val parsed2a = PreKeySignalMessage(cipher2a.ciphertext).whisperMessage
        val parsed2b = PreKeySignalMessage(cipher2b.ciphertext).whisperMessage
        assertEquals(1, parsed2a.counter)
        assertEquals(2, parsed2b.counter)

        // Out-of-order test inside symmetric chain: decrypt m2b then m2a!
        assertEquals("Same secret", engine.decryptEnvelope(bobStore, aliceUid, cipher2b.signalMsgType, cipher2b.ciphertext).envelope.text)
        assertEquals("Same secret", engine.decryptEnvelope(bobStore, aliceUid, cipher2a.signalMsgType, cipher2a.ciphertext).envelope.text)

        // 4. Bidirectional turn switches from PREKEY_TYPE to WHISPER_TYPE (2) and advances DH ratchet.
        val reply = WireMessageEnvelope(msgId = "m3", senderUid = bobUid, text = "Hi Alice!", sentAtMs = 4000L, expiresInMs = 60_000L)
        val cipherReply = engine.encryptEnvelope(bobStore, aliceUid, reply)
        assertEquals(CiphertextMessage.WHISPER_TYPE, cipherReply.signalMsgType)
        assertEquals("Hi Alice!", engine.decryptEnvelope(aliceStore, bobUid, cipherReply.signalMsgType, cipherReply.ciphertext).envelope.text)

        val msg4 = WireMessageEnvelope(msgId = "m4", senderUid = aliceUid, text = "Same secret", sentAtMs = 5000L, expiresInMs = 60_000L)
        val cipher4 = engine.encryptEnvelope(aliceStore, bobUid, msg4)
        assertEquals(CiphertextMessage.WHISPER_TYPE, cipher4.signalMsgType)
        assertEquals(0, SignalMessage(cipher4.ciphertext).counter) // New DH ratchet epoch resets sender counter to 0.
        assertFalse(cipher4.ciphertext.contentEquals(cipher2a.ciphertext))
        assertEquals("Same secret", engine.decryptEnvelope(bobStore, aliceUid, cipher4.signalMsgType, cipher4.ciphertext).envelope.text)

        // 5. Replay protection: replaying either SignalMessage or PreKeySignalMessage must fail.
        try {
          engine.decryptEnvelope(bobStore, aliceUid, cipher4.signalMsgType, cipher4.ciphertext)
          fail("Expected DuplicateMessageException when replaying Whisper SignalMessage")
        } catch (_: DuplicateMessageException) {
          // expected
        }
        try {
          engine.decryptEnvelope(bobStore, aliceUid, cipher1.signalMsgType, cipher1.ciphertext)
          fail("Expected DuplicateMessageException or InvalidKeyIdException when replaying PreKeySignalMessage")
        } catch (_: DuplicateMessageException) {
          // expected
        } catch (_: Exception) {
          // consumed OTK InvalidKeyIdException also blocks replay
        }

        // 6. Kyber PQ base-key reuse protection across restarts.
        val preKeyParsed = PreKeySignalMessage(cipher1.ciphertext)
        try {
          bobStore.markKyberPreKeyUsed(bobBundle.kyberPreKeyId, bobBundle.signedPreKeyId, preKeyParsed.baseKey)
          fail("Expected ReusedBaseKeyException when reusing ephemeral baseKey with Kyber prekey")
        } catch (_: ReusedBaseKeyException) {
          // expected
        }

        // 7. Persistence across simulated app restarts: close DB sessions and reopen completely new providers/stores.
        aliceProvider.closeSession()
        bobProvider.closeSession()

        val restartedAliceProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
        val restartedBobProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
        val reopenedAliceStore = SqlCipherSignalProtocolStore.openForUser(aliceUid, restartedAliceProvider)!!
        val reopenedBobStore = SqlCipherSignalProtocolStore.openForUser(bobUid, restartedBobProvider)!!

        assertTrue(engine.hasSession(reopenedAliceStore, bobUid))
        assertTrue(engine.hasSession(reopenedBobStore, aliceUid))
        assertEquals(2, reopenedBobStore.remainingPreKeyCount())

        // Replaying old cipher4 after restart MUST still fail (ratchet & Kyber state persisted to Room).
        try {
          engine.decryptEnvelope(reopenedBobStore, aliceUid, cipher4.signalMsgType, cipher4.ciphertext)
          fail("Replay must still be blocked after restart")
        } catch (_: DuplicateMessageException) {
          // expected
        }
        try {
          reopenedBobStore.markKyberPreKeyUsed(bobBundle.kyberPreKeyId, bobBundle.signedPreKeyId, preKeyParsed.baseKey)
          fail("Reused Kyber base key must still be blocked after restart")
        } catch (_: ReusedBaseKeyException) {
          // expected
        }

        // Continue ongoing Double Ratchet session seamlessly after restart!
        val postRestartMsg = WireMessageEnvelope(msgId = "m5", senderUid = bobUid, text = "After reboot", sentAtMs = 6000L, expiresInMs = 60_000L)
        val postRestartCipher = engine.encryptEnvelope(reopenedBobStore, aliceUid, postRestartMsg)
        assertEquals(CiphertextMessage.WHISPER_TYPE, postRestartCipher.signalMsgType)
        val decPostRestart =
          engine.decryptEnvelope(reopenedAliceStore, bobUid, postRestartCipher.signalMsgType, postRestartCipher.ciphertext)
        assertEquals("After reboot", decPostRestart.envelope.text)

        restartedAliceProvider.closeAndWipe(aliceUid)
        restartedBobProvider.closeAndWipe(bobUid)
      } finally {
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `pqxdh falls back safely without OTK and flags peer identity key rotation`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val tmpDir = createTempDirectory("amka_signal_rotation_test").toFile()
    val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
    val prefs =
      UserPreferencesRepository(
        PreferenceDataStoreFactory.create(
          scope = scope,
          produceFile = { File(tmpDir, "rot_prefs.preferences_pb") },
        )
      )
    val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
    val aliceUid = "alice_rot"
    val bobUid = "bob_rot"
    val manager = SignalIdentityManager()
    val engine = SignalMessagingEngine()

    val aliceProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
    val bobProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

    try {
      provisionUser(aliceUid, aliceProvider, manager, keyVersion = 1, otkCount = 2)
      val bobV1 = provisionUser(bobUid, bobProvider, manager, keyVersion = 1, otkCount = 2)

      val aliceStore = SqlCipherSignalProtocolStore.openForUser(aliceUid, aliceProvider)!!
      val bobStore = SqlCipherSignalProtocolStore.openForUser(bobUid, bobProvider)!!

      // Establish without OTK (e.g., OTK pool exhausted or 60s lease cooldown active).
      engine.establishSession(aliceStore, toPeerMaterial(bobUid, bobV1, includeOtk = false))
      val c1 =
        engine.encryptEnvelope(
          aliceStore,
          bobUid,
          WireMessageEnvelope(msgId = "k1", senderUid = aliceUid, text = "No OTK PQXDH", sentAtMs = 1L, expiresInMs = 10_000L),
        )
      val d1 = engine.decryptEnvelope(bobStore, aliceUid, c1.signalMsgType, c1.ciphertext)
      assertEquals("No OTK PQXDH", d1.envelope.text)

      // Bob replaces device and rotates identity (keyVersion = 2).
      bobProvider.closeAndWipe(bobUid)
      val bobV2 = provisionUser(bobUid, bobProvider, manager, keyVersion = 2, otkCount = 2)
      val bobStoreV2 = SqlCipherSignalProtocolStore.openForUser(bobUid, bobProvider)!!

      // Attempting to replace Alice's existing session with Bob's unaccepted rotated identity fails TOFU.
      try {
        engine.establishSession(aliceStore, toPeerMaterial(bobUid, bobV2, includeOtk = true))
        fail("Expected UntrustedIdentityException on rotated peer identity before user acceptance")
      } catch (_: UntrustedIdentityException) {
        // expected
      }

      // If Bob initiates from his new device, Alice decrypts and receives identityChanged = true warning.
      val aliceMaterialV1 =
        PeerPreKeyMaterial(
          peerUid = aliceUid,
          registrationId = aliceStore.localRegistrationId,
          identityKeyPubB64 = Base64.encodeToString(aliceStore.identityKeyPair.publicKey.serialize(), Base64.NO_WRAP),
          signedPreKeyId = aliceProvider.getDatabaseForUser(aliceUid).signalKeyDao().getIdentity(aliceUid)!!.signedPreKeyId,
          signedPreKeyPubB64 = aliceProvider.getDatabaseForUser(aliceUid).signalKeyDao().getIdentity(aliceUid)!!.signedPreKeyRecordB64.let {
            org.signal.libsignal.protocol.state.SignedPreKeyRecord(Base64.decode(it, Base64.NO_WRAP)).keyPair.publicKey.serialize().let { b ->
              Base64.encodeToString(b, Base64.NO_WRAP)
            }
          },
          signedPreKeySigB64 = aliceProvider.getDatabaseForUser(aliceUid).signalKeyDao().getIdentity(aliceUid)!!.signedPreKeyRecordB64.let {
            Base64.encodeToString(org.signal.libsignal.protocol.state.SignedPreKeyRecord(Base64.decode(it, Base64.NO_WRAP)).signature, Base64.NO_WRAP)
          },
          kyberPreKeyId = aliceProvider.getDatabaseForUser(aliceUid).signalKeyDao().getIdentity(aliceUid)!!.kyberPreKeyId,
          kyberPreKeyPubB64 = aliceProvider.getDatabaseForUser(aliceUid).signalKeyDao().getIdentity(aliceUid)!!.kyberPreKeyRecordB64.let {
            Base64.encodeToString(org.signal.libsignal.protocol.state.KyberPreKeyRecord(Base64.decode(it, Base64.NO_WRAP)).keyPair.publicKey.serialize(), Base64.NO_WRAP)
          },
          kyberPreKeySigB64 = aliceProvider.getDatabaseForUser(aliceUid).signalKeyDao().getIdentity(aliceUid)!!.kyberPreKeyRecordB64.let {
            Base64.encodeToString(org.signal.libsignal.protocol.state.KyberPreKeyRecord(Base64.decode(it, Base64.NO_WRAP)).signature, Base64.NO_WRAP)
          },
        )

      engine.establishSession(bobStoreV2, aliceMaterialV1)
      val c2 =
        engine.encryptEnvelope(
          bobStoreV2,
          aliceUid,
          WireMessageEnvelope(msgId = "k2", senderUid = bobUid, text = "New phone", sentAtMs = 2L, expiresInMs = 10_000L, keyVersion = 2),
        )
      val d2 = engine.decryptEnvelope(aliceStore, bobUid, c2.signalMsgType, c2.ciphertext)
      assertEquals("New phone", d2.envelope.text)
      assertTrue("Decrypting PreKeySignalMessage from rotated identity must report identityChanged", d2.identityChanged)
      assertTrue(aliceStore.getPeerIdentityRecord(bobUid)!!.identityChanged)

      // Dummy unused call just verifying ECKeyPair import/test isolation cleanly closes.
      ECKeyPair.generate()
      aliceProvider.closeAndWipe(aliceUid)
      bobProvider.closeAndWipe(bobUid)
    } finally {
      tmpDir.deleteRecursively()
    }
  }
}
```

## app/src/test/java/com/amka/ubayusuf/core/firebase/FirebaseSparkInitializationTest.kt
```kotlin
package com.amka.ubayusuf.core.firebase

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.AmKaApplication
import com.amka.ubayusuf.BuildConfig
import com.amka.ubayusuf.R
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FirebaseSparkInitializationTest {

  @Test
  fun `google services resources match amka-2011 and package com_amka_ubayusuf`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("com.amka.ubayusuf", BuildConfig.APPLICATION_ID)
    assertEquals("com.amka.ubayusuf", context.packageName)
    assertEquals("amka-2011", context.getString(R.string.project_id))
    assertEquals(
      "1:69317679317:android:2bdaa5301e719cbad62a5c",
      context.getString(R.string.google_app_id),
    )
    assertEquals(
      "69317679317-r5omnmsgi363eifhdagcn8jkuumuuktc.apps.googleusercontent.com",
      context.getString(R.string.default_web_client_id),
    )
  }

  @Test
  fun `application initializes FirebaseApp, FirebaseAuth, and default Firestore for amka-2011`() {
    val app = ApplicationProvider.getApplicationContext<AmKaApplication>()
    val provider = app.container.firebaseSparkProvider

    assertTrue("Expected Firebase default instances to initialize", provider.initializeDefaultInstances())
    assertTrue(provider.isConfigured)
    assertTrue(provider.isConnectedToExpectedProject)
    assertEquals("amka-2011", provider.projectId)
    assertEquals("1:69317679317:android:2bdaa5301e719cbad62a5c", provider.googleAppId)
    assertTrue(provider.hasGoogleWebClientId)

    val firebaseApp = provider.firebaseApp
    assertNotNull(firebaseApp)
    assertEquals(FirebaseApp.DEFAULT_APP_NAME, firebaseApp?.name)
    assertEquals("amka-2011", firebaseApp?.options?.projectId)

    assertNotNull("Expected FirebaseAuth instance", provider.auth)
    val firestore = provider.firestore
    assertNotNull("Expected default FirebaseFirestore instance", firestore)
    assertSame(FirebaseFirestore.getInstance(firebaseApp!!), firestore)
    assertEquals("amka-2011", firestore?.app?.options?.projectId)
  }
}
```

## app/src/test/java/com/amka/ubayusuf/core/security/KeystoreVaultKeyManagerTest.kt
```kotlin
package com.amka.ubayusuf.core.security

import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import java.io.File
import java.security.SecureRandom
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KeystoreVaultKeyManagerTest {

  private class FakeKeyWrappingBackend : KeyWrappingBackend {
    val deletedAliases = mutableSetOf<String>()
    val usedAliases = mutableSetOf<String>()

    override fun encrypt(plaintext: ByteArray, keyAlias: String): WrappedSecret {
      usedAliases += keyAlias
      val mask = keyAlias.hashCode().toByte()
      val xor = plaintext.map { (it.toInt() xor mask.toInt()).toByte() }.toByteArray()
      return WrappedSecret(
        ciphertextB64 = Base64.encodeToString(xor, Base64.NO_WRAP),
        ivB64 = Base64.encodeToString(byteArrayOf(1, 2, 3, 4), Base64.NO_WRAP),
      )
    }

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray {
      usedAliases += keyAlias
      val mask = keyAlias.hashCode().toByte()
      val cipher = Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)
      return cipher.map { (it.toInt() xor mask.toInt()).toByte() }.toByteArray()
    }

    override fun deleteMasterKey(keyAlias: String) {
      deletedAliases += keyAlias
    }
  }

  @Test
  fun `passphrases and keystore aliases are isolated per uid and wiped cleanly`() = runTest {
    val tmpDir = createTempDirectory("amka_key_mgr_test").toFile()
    val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
    val dataStore =
      PreferenceDataStoreFactory.create(
        scope = scope,
        produceFile = { File(tmpDir, "prefs.preferences_pb") },
      )
    val prefsRepo = UserPreferencesRepository(dataStore)
    val backend = FakeKeyWrappingBackend()
    val manager = KeystoreVaultKeyManager(prefsRepo, backend, SecureRandom())

    val passU1 = manager.getOrCreateDatabasePassphrase("uid_alpha")
    val passU2 = manager.getOrCreateDatabasePassphrase("uid_beta")
    assertEquals(32, passU1.size)
    assertEquals(32, passU2.size)
    assertFalse(passU1.contentEquals(passU2))

    val credsU1 = prefsRepo.getUserSecurityCredentials("uid_alpha")
    val credsU2 = prefsRepo.getUserSecurityCredentials("uid_beta")
    assertTrue(!credsU1.wrappedDbKeyB64.isNullOrBlank())
    assertTrue(!credsU2.wrappedDbKeyB64.isNullOrBlank())
    assertArrayEquals(passU1, manager.getOrCreateDatabasePassphrase("uid_alpha"))

    // Wiping uid_alpha must NOT wipe uid_beta's Keystore alias or wrapped DB key
    manager.wipeVaultKey("uid_alpha")
    assertTrue(backend.deletedAliases.contains(KeystoreVaultKeyManager.aliasForUid("uid_alpha")))
    assertFalse(backend.deletedAliases.contains(KeystoreVaultKeyManager.aliasForUid("uid_beta")))
    assertNull(prefsRepo.getUserSecurityCredentials("uid_alpha").wrappedDbKeyB64)
    assertTrue(!prefsRepo.getUserSecurityCredentials("uid_beta").wrappedDbKeyB64.isNullOrBlank())
    assertArrayEquals(passU2, manager.getOrCreateDatabasePassphrase("uid_beta"))

    tmpDir.deleteRecursively()
  }
}
```

## app/src/test/java/com/amka/ubayusuf/data/auth/UsernameAndContactFlowTest.kt
```kotlin
package com.amka.ubayusuf.data.auth

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.CredentialAuthHelper
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.ContactLookupErrorReason
import com.amka.ubayusuf.ui.ContactLookupUiState
import com.amka.ubayusuf.ui.chat.ChatsTab
import com.amka.ubayusuf.ui.shell.SettingsTab
import com.amka.ubayusuf.ui.theme.AmKaTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class UsernameAndContactFlowTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `UsernamePolicy normalizes leading at-sign and uppercase and enforces regex bounds`() {
    assertEquals("karim_99", UsernamePolicy.normalize("  @Karim_99 "))
    assertEquals("amina", UsernamePolicy.normalize("AMINA"))

    assertTrue(UsernamePolicy.isValid("abc"))
    assertTrue(UsernamePolicy.isValid("karim_01"))
    assertTrue(UsernamePolicy.isValid("a_b_c_12345678901234")) // 20 chars

    assertFalse(UsernamePolicy.isValid(null))
    assertFalse(UsernamePolicy.isValid(""))
    assertFalse(UsernamePolicy.isValid("ab")) // < 3 chars
    assertFalse(UsernamePolicy.isValid("a".repeat(21))) // > 20 chars
    assertFalse(UsernamePolicy.isValid("Karim")) // uppercase not normalized
    assertFalse(UsernamePolicy.isValid("karim-1"))
    assertFalse(UsernamePolicy.isValid("karim.1"))
    assertFalse(UsernamePolicy.isValid("karim 1"))
    assertFalse(UsernamePolicy.isValid("كريم_1"))
  }

  @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
  @Test
  fun `UserPreferencesRepository scopes LocalContacts strictly per UID and clears on deletion`() =
    runBlocking {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher())
      val dataStore =
        PreferenceDataStoreFactory.create(
          scope = scope,
          produceFile = { context.filesDir.resolve("contacts_scope_${System.nanoTime()}.preferences_pb") },
        )
      val prefsRepo = UserPreferencesRepository(dataStore)

      val contactForAlice =
        LocalContact(
          uid = "bob_uid",
          username = "bob_k",
          firstName = "Bob",
          lastName = "Karim",
          addedAtMs = 1_700_000_000_000L,
        )
      val contactForCarol =
        LocalContact(
          uid = "dave_uid",
          username = "dave_m",
          firstName = "Dave",
          lastName = "Mansour",
          addedAtMs = 1_700_000_000_001L,
        )

      prefsRepo.upsertLocalContact("alice_uid", contactForAlice)
      prefsRepo.upsertLocalContact("carol_uid", contactForCarol)

      assertEquals(listOf(contactForAlice), prefsRepo.getLocalContacts("alice_uid"))
      assertEquals(listOf(contactForCarol), prefsRepo.getLocalContacts("carol_uid"))
      assertTrue(prefsRepo.observeLocalContacts(null).first().isEmpty())

      prefsRepo.clearLocalContacts("alice_uid")
      assertTrue(prefsRepo.getLocalContacts("alice_uid").isEmpty())
      assertEquals(listOf(contactForCarol), prefsRepo.getLocalContacts("carol_uid"))
    }

  @Test
  fun `non-admin AuthAndAccountRepository never lists directory and delegates username lookup errors properly`() =
    runBlocking {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val fakePort =
        object : UsernameDirectoryPort {
          override suspend fun updateUsername(uid: String, rawNewUsername: String): AmKaResult<String> =
            AmKaResult.Success(UsernamePolicy.normalize(rawNewUsername))

          override suspend fun lookupApprovedContactByUsername(
            selfUid: String,
            selfUsername: String?,
            rawTargetUsername: String,
          ): ContactLookupOutcome {
            if (selfUsername.isNullOrBlank()) return ContactLookupOutcome.OwnUsernameRequired
            val normalized = UsernamePolicy.normalize(rawTargetUsername)
            if (!UsernamePolicy.isValid(normalized)) return ContactLookupOutcome.InvalidFormat
            return when (normalized) {
              selfUsername -> ContactLookupOutcome.SelfNotAllowed
              "pending_user" -> ContactLookupOutcome.Unapproved
              "blocked_user" -> ContactLookupOutcome.BlockedOrUnauthorized
              "amina_k" ->
                ContactLookupOutcome.Found(
                  UserProfileDoc(
                    uid = "amina_uid",
                    firstName = "Amina",
                    lastName = "Karim",
                    username = "amina_k",
                    status = UserProfileDoc.STATUS_APPROVED,
                  )
                )
              else -> ContactLookupOutcome.NotFound
            }
          }
        }

      val prefsRepo =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(
            produceFile = { context.filesDir.resolve("auth_repo_${System.nanoTime()}.preferences_pb") }
          )
        )
      val sparkProvider = FirebaseSparkProvider(context)
      val credHelper = CredentialAuthHelper(sparkProvider)
      val keyManager = KeystoreVaultKeyManager(prefsRepo)
      val dbProvider = AmKaDatabaseProvider(context, keyManager)
      val repo =
        AuthAndAccountRepository(
          appContext = context,
          sparkProvider = sparkProvider,
          prefsRepo = prefsRepo,
          databaseProvider = dbProvider,
          signalIdentityManager = SignalIdentityManager(),
          credentialAuthHelper = credHelper,
          deletionCoordinator =
            AccountDeletionCoordinator(
              appContext = context,
              sparkProvider = sparkProvider,
              prefsRepo = prefsRepo,
              databaseProvider = dbProvider,
              credentialAuthHelper = credHelper,
            ),
          usernameDirectoryPort = fakePort,
        )

      // Ordinary members never list the /users directory even if queried directly
      assertTrue(repo.observeDirectoryMembers(currentUid = "self_1", isAdmin = false).first().isEmpty())

      assertEquals(
        ContactLookupOutcome.OwnUsernameRequired,
        repo.lookupContactByUsername("self_1", null, "amina_k"),
      )
      assertEquals(
        ContactLookupOutcome.InvalidFormat,
        repo.lookupContactByUsername("self_1", "karim_y", "bad!"),
      )
      assertEquals(
        ContactLookupOutcome.SelfNotAllowed,
        repo.lookupContactByUsername("self_1", "karim_y", "@Karim_Y"),
      )
      assertEquals(
        ContactLookupOutcome.Unapproved,
        repo.lookupContactByUsername("self_1", "karim_y", "pending_user"),
      )
      assertEquals(
        ContactLookupOutcome.BlockedOrUnauthorized,
        repo.lookupContactByUsername("self_1", "karim_y", "blocked_user"),
      )
      assertEquals(
        ContactLookupOutcome.NotFound,
        repo.lookupContactByUsername("self_1", "karim_y", "ghost_user"),
      )
      val found = repo.lookupContactByUsername("self_1", "karim_y", "@Amina_K")
      assertTrue(found is ContactLookupOutcome.Found)
      assertEquals("amina_uid", (found as ContactLookupOutcome.Found).profile.uid)
    }

  @Test
  fun `ChatsTab hides unadded members, requires own username, and surfaces lookup errors`() {
    var ownUsername by mutableStateOf<String?>(null)
    var lookupState by mutableStateOf<ContactLookupUiState>(ContactLookupUiState.Idle)
    val unaddedStranger =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "stranger_1",
            firstName = "Unadded",
            lastName = "Member",
            username = "unadded_m",
            status = UserProfileDoc.STATUS_APPROVED,
          ),
        isOnline = true,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          ChatsTab(
            isLocalVaultReady = true,
            conversations = emptyList(),
            familyOverviews = listOf(unaddedStranger),
            onOpenChatWithMember = { _, _ -> },
            ownUsername = ownUsername,
            localContacts = emptyList(),
            contactLookupState = lookupState,
            onLookupContactByUsername = { query ->
              lookupState =
                when (query.trim()) {
                  "karim_y" -> ContactLookupUiState.Error(ContactLookupErrorReason.SELF_NOT_ALLOWED)
                  "pending_u" -> ContactLookupUiState.Error(ContactLookupErrorReason.UNAPPROVED)
                  else -> ContactLookupUiState.Error(ContactLookupErrorReason.NOT_FOUND)
                }
            },
          )
        }
      }
    }

    composeRule.waitForIdle()
    // Directory is hidden: unadded family member must NOT appear on ChatsTab
    composeRule.onNodeWithText("Unadded Member").assertDoesNotExist()
    composeRule.onNodeWithTag("chats_set_username_banner").assertIsDisplayed()

    // Open add-contact sheet when own username is unset -> warning banner displayed
    composeRule.onNodeWithTag("chats_new_chat_fab").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("add_contact_own_username_warning").assertIsDisplayed()

    // Set own username -> search field enables and self/unapproved/not-found errors render clearly
    ownUsername = "karim_y"
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("add_contact_own_username_warning").assertDoesNotExist()
    composeRule.onNodeWithTag("add_contact_username_input").performTextInput("karim_y")
    composeRule.onNodeWithTag("add_contact_search_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("add_contact_error_banner").assertIsDisplayed()
    composeRule.onNodeWithText("You cannot add your own username as a contact.").assertIsDisplayed()

    composeRule.onNodeWithTag("add_contact_username_input").performTextReplacement("pending_u")
    composeRule.onNodeWithTag("add_contact_search_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("This account is not approved for family messaging yet.").assertIsDisplayed()
  }

  @Test
  fun `SettingsTab displays username card and validates and saves normalized username in dialog`() {
    var savedUsername: String? = null
    val memberProfile =
      UserProfileDoc(
        uid = "member_1",
        firstName = "Layla",
        lastName = "Karim",
        username = null,
        status = UserProfileDoc.STATUS_APPROVED,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          SettingsTab(
            profile = memberProfile,
            isAdmin = false,
            activeDeviceId = "dev_1",
            keyVersion = 1L,
            themeMode = ThemeMode.LIGHT,
            language = AppLanguage.ENGLISH,
            isBusy = false,
            onSelectTheme = {},
            onSelectLanguage = {},
            onUpdatePrivacy = { _, _ -> },
            onSignOut = {},
            onDeleteAccount = {},
            onUpdateUsername = { newUname, _ -> savedUsername = newUname },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_username_card").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("Not set yet — required before adding contacts").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_username_change_button").performScrollTo().performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("settings_username_dialog").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_username_input").performTextInput("x")
    composeRule.onNodeWithTag("settings_username_save_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Username must be 3–20 characters using lowercase letters, numbers, or underscores.").assertIsDisplayed()

    composeRule.onNodeWithTag("settings_username_input").performTextReplacement("@Layla_Karim1")
    composeRule.onNodeWithTag("settings_username_save_button").performClick()
    composeRule.waitForIdle()
    assertEquals("layla_karim1", savedUsername)
  }
}
```

## app/src/test/java/com/amka/ubayusuf/data/local/AmKaDatabaseMigrationTest.kt
```kotlin
package com.amka.ubayusuf.data.local

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AmKaDatabaseMigrationTest {

  @get:Rule
  val helper =
    MigrationTestHelper(
      InstrumentationRegistry.getInstrumentation(),
      AmKaDatabase::class.java,
    )

  private class NoOpBackend : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(
        Base64.encodeToString(plaintext, Base64.NO_WRAP),
        Base64.encodeToString(byteArrayOf(1), Base64.NO_WRAP),
      )

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String) =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  private fun seedV3Database(dbName: String) {
    helper.createDatabase(dbName, 3).apply {
      execSQL(
        """
        INSERT INTO signal_identities (
          uid, deviceId, keyVersion, registrationId, identityKeyPairB64, identityKeyPubB64,
          signedPreKeyId, signedPreKeyRecordB64, kyberPreKeyId, kyberPreKeyRecordB64, createdAtMs
        ) VALUES (
          'uid_alice', 'dev_alice_1', 2, 4242, 'idPairB64==', 'idPubB64==',
          7, 'spkRecB64==', 99, 'kyberRecB64==', 1700000001000
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO signal_prekeys (uid, keyVersion, keyId, recordB64, isUploaded)
        VALUES ('uid_alice', 2, 101, 'otkRec101==', 1)
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO signal_sessions (uid, remoteName, deviceId, recordB64, updatedAtMs)
        VALUES ('uid_alice', 'uid_bob', 1, 'sessionRecB64==', 1700000002000)
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO conversations (
          conversationId, peerUid, peerNameSnapshot, lastMessagePreview,
          lastMessageAtMs, unreadCount, peerIdentityChanged, defaultExpiryMs
        ) VALUES (
          'uid_alice_uid_bob', 'uid_bob', 'Bob Karim', 'Salam alaikum',
          1700000003000, 1, 0, 604800000
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO messages (
          messageId, conversationId, senderUid, recipientUid, bodyText,
          mediaType, localMediaPath, deliveryStatus, sentAtMs, expiresAtMs, isRead, signalMsgType
        ) VALUES (
          'msg_1', 'uid_alice_uid_bob', 'uid_bob', 'uid_alice', 'Salam alaikum',
          'image/jpeg', '/data/vault/img_1.jpg', 'delivered', 1700000003000, 1700604803000, 0, 3
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO pending_deletions (uid, phase, knownPeerUidsCsv, startedAtMs, lastError)
        VALUES ('uid_alice', 'TOMBSTONE_PENDING', 'uid_bob,uid_carol', 1700000004000, 'network timeout')
        """.trimIndent()
      )
      close()
    }
  }

  private fun seedV4Database(dbName: String) {
    helper.createDatabase(dbName, 4).apply {
      execSQL(
        """
        INSERT INTO signal_identities (
          uid, deviceId, keyVersion, registrationId, identityKeyPairB64, identityKeyPubB64,
          signedPreKeyId, signedPreKeyRecordB64, kyberPreKeyId, kyberPreKeyRecordB64, createdAtMs
        ) VALUES (
          'uid_alice', 'dev_alice_1', 2, 4242, 'idPairB64==', 'idPubB64==',
          7, 'spkRecB64==', 99, 'kyberRecB64==', 1700000001000
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO signal_prekeys (uid, keyVersion, keyId, recordB64, isUploaded)
        VALUES ('uid_alice', 2, 101, 'otkRec101==', 1)
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO signal_sessions (uid, remoteName, deviceId, recordB64, updatedAtMs)
        VALUES ('uid_alice', 'uid_bob', 1, 'sessionRecB64==', 1700000002000)
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO conversations (
          conversationId, peerUid, peerNameSnapshot, lastMessagePreview,
          lastMessageAtMs, unreadCount, peerIdentityChanged, defaultExpiryMs
        ) VALUES (
          'uid_alice_uid_bob', 'uid_bob', 'Bob Karim', 'Salam alaikum',
          1700000003000, 1, 0, 604800000
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO messages (
          messageId, conversationId, senderUid, recipientUid, bodyText,
          mediaType, localMediaPath, deliveryStatus, sentAtMs, expiresAtMs, isRead, signalMsgType
        ) VALUES (
          'msg_1', 'uid_alice_uid_bob', 'uid_bob', 'uid_alice', 'Salam alaikum',
          'image/jpeg', '/data/vault/img_1.jpg', 'delivered', 1700000003000, 1700604803000, 0, 3
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO pending_deletions (uid, phase, knownPeerUidsCsv, startedAtMs, lastError)
        VALUES ('uid_alice', 'TOMBSTONE_PENDING', 'uid_bob,uid_carol', 1700000004000, 'network timeout')
        """.trimIndent()
      )
      close()
    }
  }

  @Test
  fun `migrate 3 to 4 validates schema and preserves all key tables and rows`() = runTest {
    val dbName = "migration_test_3_4.db"
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.deleteDatabase(dbName)

    seedV3Database(dbName)

    helper.runMigrationsAndValidate(dbName, 4, true, MIGRATION_3_4).close()

    val migratedDb =
      Room.databaseBuilder(context, AmKaDatabase::class.java, dbName)
        .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
        .allowMainThreadQueries()
        .build()

    try {
      val identity = migratedDb.signalKeyDao().getIdentity("uid_alice")
      assertNotNull(identity)
      assertEquals("dev_alice_1", identity?.deviceId)
      assertEquals(4242, identity?.registrationId)
      assertEquals("idPubB64==", identity?.identityKeyPubB64)

      val preKeys = migratedDb.signalKeyDao().getPreKeys("uid_alice", 2)
      assertEquals(1, preKeys.size)
      assertEquals(101, preKeys.single().keyId)
      assertEquals("otkRec101==", preKeys.single().recordB64)

      val sessions = migratedDb.signalSessionDao().getAllSessions("uid_alice")
      assertEquals(1, sessions.size)
      assertEquals("uid_bob", sessions.single().remoteName)
      assertEquals(1, sessions.single().deviceId)
      assertEquals("sessionRecB64==", sessions.single().recordB64)

      val conversations = migratedDb.conversationDao().observeConversations().first()
      assertEquals(1, conversations.size)
      assertEquals("uid_alice_uid_bob", conversations.single().conversationId)
      assertEquals("Bob Karim", conversations.single().peerNameSnapshot)
      assertEquals(1, conversations.single().unreadCount)

      val messages = migratedDb.messageDao().observeMessages("uid_alice_uid_bob").first()
      assertEquals(1, messages.size)
      assertEquals("msg_1", messages.single().messageId)
      assertEquals("Salam alaikum", messages.single().bodyText)
      assertEquals("image/jpeg", messages.single().mediaType)
      assertEquals("/data/vault/img_1.jpg", messages.single().localMediaPath)

      val pendingDeletion = migratedDb.pendingDeletionDao().getByUid("uid_alice")
      assertNotNull(pendingDeletion)
      assertEquals("TOMBSTONE_PENDING", pendingDeletion?.phase)
      assertEquals("uid_bob,uid_carol", pendingDeletion?.knownPeerUidsCsv)
    } finally {
      migratedDb.close()
      context.deleteDatabase(dbName)
    }
  }

  @Test
  fun `migrate 4 to 5 validates schema creates pending_inbound and preserves existing rows`() =
    runTest {
      val dbName = "migration_test_4_5.db"
      val context = ApplicationProvider.getApplicationContext<Context>()
      context.deleteDatabase(dbName)

      seedV4Database(dbName)

      helper.runMigrationsAndValidate(dbName, 5, true, MIGRATION_4_5).close()

      val migratedDb =
        Room.databaseBuilder(context, AmKaDatabase::class.java, dbName)
          .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
          .allowMainThreadQueries()
          .build()

      try {
        assertEquals(5, migratedDb.openHelper.readableDatabase.version)
        assertNotNull(migratedDb.signalKeyDao().getIdentity("uid_alice"))
        assertEquals(1, migratedDb.messageDao().observeMessages("uid_alice_uid_bob").first().size)
        assertNotNull(migratedDb.pendingDeletionDao().getByUid("uid_alice"))

        // Verify pending_inbound supports insert, lookup, attempt tracking, and delete
        val pending =
          PendingInboundEntity(
            messageId = "pending_1",
            relayDocId = "pending_1",
            senderUid = "uid_bob",
            recipientUid = "uid_alice",
            conversationId = "uid_alice_uid_bob",
            signalMsgType = 3,
            bodyText = "Photo caption",
            sentAtMs = 1700000005000L,
            expiresAtEpochMs = 1700604805000L,
            expiresInMs = 604800000L,
            identityChanged = false,
            keyVersion = 2,
            hasAttachment = true,
            attachmentFileName = "pic.jpg",
            attachmentMimeType = "image/jpeg",
            attachmentSizeBytes = 1024L,
            attachmentAesKeyB64 = "aesKeyStub==",
            attachmentChunkCount = 2,
            receivedAtMs = 1700000005100L,
            attemptCount = 0,
            lastAttemptAtMs = 0L,
          )
        migratedDb.pendingInboundDao().insertIfAbsent(pending)
        migratedDb.pendingInboundDao().recordAttempt("pending_1", attemptCount = 2, lastAttemptAtMs = 1700000006000L)

        val stored = migratedDb.pendingInboundDao().getById("pending_1")
        assertNotNull(stored)
        assertEquals("pic.jpg", stored?.attachmentFileName)
        assertEquals(2, stored?.attemptCount)
        assertEquals(1700000006000L, stored?.lastAttemptAtMs)

        migratedDb.pendingInboundDao().deleteById("pending_1")
        assertNull(migratedDb.pendingInboundDao().getById("pending_1"))
      } finally {
        migratedDb.close()
        context.deleteDatabase(dbName)
      }
    }

  @Test
  fun `AmKaDatabaseProvider opens existing v3 vault at v5 via MIGRATION_3_4 and MIGRATION_4_5 without data loss`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val uid = "uid_alice"
      val dbName = AmKaDatabaseProvider.dbNameForUid(uid)
      context.deleteDatabase(dbName)

      seedV3Database(dbName)

      val tmpDir = createTempDirectory("amka_migration_provider").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val dataStore =
        PreferenceDataStoreFactory.create(
          scope = scope,
          produceFile = { File(tmpDir, "prefs.preferences_pb") },
        )
      val prefsRepo = UserPreferencesRepository(dataStore)
      val keyManager = KeystoreVaultKeyManager(prefsRepo, NoOpBackend())
      val provider =
        AmKaDatabaseProvider(
          context = context,
          keyManager = keyManager,
          testHelperFactory = FrameworkSQLiteOpenHelperFactory(),
        )

      try {
        val db = provider.getDatabaseForUser(uid)
        assertEquals(5, db.openHelper.readableDatabase.version)
        assertNotNull(db.signalKeyDao().getIdentity(uid))
        assertEquals(1, db.signalSessionDao().getAllSessions(uid).size)
        assertEquals(1, db.messageDao().observeMessages("uid_alice_uid_bob").first().size)
        assertNotNull(db.pendingDeletionDao().getByUid(uid))
        assertTrue(db.pendingInboundDao().getPendingForRecipient(uid).isEmpty())
      } finally {
        provider.closeAndWipe(uid)
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `opening v3 database without MIGRATION_3_4 throws instead of wiping data`() {
    val dbName = "migration_missing_throws.db"
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.deleteDatabase(dbName)

    seedV3Database(dbName)

    val unmigratedDb =
      Room.databaseBuilder(context, AmKaDatabase::class.java, dbName)
        .allowMainThreadQueries()
        .build()

    try {
      val error = assertThrows(IllegalStateException::class.java) {
        unmigratedDb.openHelper.writableDatabase
      }
      val msg = error.message.orEmpty()
      assertTrue(
        msg.contains("Migration didn't properly handle") ||
          msg.contains("was required but not found")
      )
    } finally {
      runCatching { unmigratedDb.close() }
      context.deleteDatabase(dbName)
    }
  }
}
```

## app/src/test/java/com/amka/ubayusuf/data/local/AmKaDatabaseTest.kt
```kotlin
package com.amka.ubayusuf.data.local

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AmKaDatabaseTest {

  private class NoOpBackend : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(Base64.encodeToString(plaintext, Base64.NO_WRAP), Base64.encodeToString(byteArrayOf(1), Base64.NO_WRAP))
    override fun decrypt(wrapped: WrappedSecret, keyAlias: String) = Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)
    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  @Test
  fun `per-user room vaults isolate data signal keys and wipe independently`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val tmpDir = createTempDirectory("amka_db_test").toFile()
    val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
    val dataStore =
      PreferenceDataStoreFactory.create(
        scope = scope,
        produceFile = { File(tmpDir, "db_prefs.preferences_pb") },
      )
    val prefsRepo = UserPreferencesRepository(dataStore)
    val keyManager = KeystoreVaultKeyManager(prefsRepo, NoOpBackend())
    val provider =
      AmKaDatabaseProvider(
        context = context,
        keyManager = keyManager,
        testHelperFactory = FrameworkSQLiteOpenHelperFactory(),
      )

    assertNotEquals(
      AmKaDatabaseProvider.dbNameForUid("user_a"),
      AmKaDatabaseProvider.dbNameForUid("user_b"),
    )

    val dbA = provider.getDatabaseForUser("user_a")
    assertTrue(dbA.isOpen)

    dbA.memberDao().upsertMembers(
      listOf(
        MemberEntity(uid = "u1", firstName = "Amina", lastName = "Karim", status = "approved"),
        MemberEntity(uid = "u2", firstName = "Tariq", lastName = "Karim", status = "pending"),
      )
    )
    val approvedA = dbA.memberDao().observeApprovedMembers().first()
    assertEquals(listOf("u1"), approvedA.map { it.uid })

    // Signal identity + prekey rotation test
    val bundleV1 = SignalIdentityManager().generateIdentityAndPreKeys(keyVersion = 1, otkCount = 2)
    dbA.signalKeyDao().upsertIdentity(
      SignalIdentityEntity(
        uid = "user_a",
        deviceId = "dev_1",
        keyVersion = 1,
        registrationId = bundleV1.registrationId,
        identityKeyPairB64 = bundleV1.identityKeyPairB64,
        identityKeyPubB64 = bundleV1.identityKeyPubB64,
        signedPreKeyId = bundleV1.signedPreKeyId,
        signedPreKeyRecordB64 = bundleV1.signedPreKeyRecordB64,
        kyberPreKeyId = bundleV1.kyberPreKeyId,
        kyberPreKeyRecordB64 = bundleV1.kyberPreKeyRecordB64,
        createdAtMs = 100L,
      )
    )
    dbA.signalKeyDao().upsertPreKeys(
      bundleV1.oneTimePreKeys.map {
        SignalPreKeyEntity(uid = "user_a", keyVersion = 1, keyId = it.keyId, recordB64 = it.serializedRecordB64)
      }
    )
    assertEquals(2, dbA.signalKeyDao().getPreKeys("user_a", 1).size)
    dbA.signalKeyDao().deleteStalePreKeys("user_a", minKeyVersion = 2)
    assertEquals(0, dbA.signalKeyDao().getPreKeys("user_a", 1).size)

    // Expiring message cleanup
    dbA.messageDao().upsert(
      MessageEntity(
        messageId = "m_expired",
        conversationId = "c1",
        senderUid = "u1",
        recipientUid = "u2",
        bodyText = "old",
        deliveryStatus = "sent",
        sentAtMs = 100L,
        expiresAtMs = 500L,
      )
    )
    dbA.messageDao().upsert(
      MessageEntity(
        messageId = "m_fresh",
        conversationId = "c1",
        senderUid = "u1",
        recipientUid = "u2",
        bodyText = "new",
        deliveryStatus = "sent",
        sentAtMs = 600L,
        expiresAtMs = 2_000L,
      )
    )
    assertEquals(1, dbA.messageDao().deleteExpired(nowMs = 1_000L))
    assertEquals(listOf("m_fresh"), dbA.messageDao().observeMessages("c1").first().map { it.messageId })

    // Switching to user_b closes user_a vault and isolates tables completely
    val dbB = provider.getDatabaseForUser("user_b")
    assertFalse(dbA.isOpen)
    assertTrue(dbB.isOpen)
    assertEquals(0, dbB.memberDao().getAllMembersOnce().size)
    assertNull(dbB.signalKeyDao().getIdentity("user_a"))

    dbB.pendingDeletionDao().upsert(
      PendingDeletionEntity(uid = "user_b", phase = "TOMBSTONE", knownPeerUidsCsv = "u1", startedAtMs = 1000L)
    )
    assertNotNull(dbB.pendingDeletionDao().getByUid("user_b"))

    provider.closeAndWipe("user_b")
    assertNull(prefsRepo.getUserSecurityCredentials("user_b").wrappedDbKeyB64)
    assertNotNull(prefsRepo.getUserSecurityCredentials("user_a").wrappedDbKeyB64)

    provider.closeAndWipe("user_a")
    tmpDir.deleteRecursively()
  }
}
```

## app/src/test/java/com/amka/ubayusuf/data/messaging/ChatRelayEndToEndTest.kt
```kotlin
package com.amka.ubayusuf.data.messaging

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.crypto.GeneratedIdentityBundle
import com.amka.ubayusuf.core.crypto.GeneratedPreKey
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.crypto.SignalMessagingEngine
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import java.io.File
import java.io.IOException
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ChatRelayEndToEndTest {

  private class InMemoryTestKeyWrapping : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(
        ciphertextB64 = Base64.encodeToString(plaintext, Base64.NO_WRAP),
        ivB64 = Base64.encodeToString(byteArrayOf(3, 4, 5), Base64.NO_WRAP),
      )

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  /**
   * Simulates Firebase Spark relay storage while auditing every field uploaded to verify
   * zero plaintext, attachment, private key, or session key leakage, and allowing fault
   * injection for failed delivery and interrupted cleanup.
   */
  private class AuditingRelayBackend {
    val keyBundles = mutableMapOf<String, KeyBundleDoc>()
    val otks = mutableMapOf<String, MutableMap<Int, String>>() // uid -> (keyId -> pubB64)
    val relayBoxes = mutableMapOf<String, MutableMap<String, OutboundRelayUpload>>()
    val chunkBoxes = mutableMapOf<String, MutableMap<String, MutableMap<Int, ByteArray>>>() // recipient -> msgId -> (idx -> bytes)
    val ackBoxes = mutableMapOf<String, MutableMap<String, InboundAckItem>>()
    val uploadedPreKeyBatches = mutableListOf<GeneratedPreKey>()
    val typingStates = MutableStateFlow<Map<Pair<String, String>, Boolean>>(emptyMap())

    var failNextUpload = false
    var failNextRelayDelete = false
    var failNextAckDelete = false
    var remainingChunkDownloadFailures = 0
    var deleteRelayAttempts = 0
    var deleteAckAttempts = 0

    fun registerUserBundle(uid: String, deviceId: String, bundle: GeneratedIdentityBundle) {
      keyBundles[uid] =
        KeyBundleDoc(
          uid = uid,
          deviceId = deviceId,
          registrationId = bundle.registrationId,
          identityKeyPubB64 = bundle.identityKeyPubB64,
          signedPreKeyId = bundle.signedPreKeyId,
          signedPreKeyPubB64 = bundle.signedPreKeyPubB64,
          signedPreKeySigB64 = bundle.signedPreKeySigB64,
          kyberPreKeyId = bundle.kyberPreKeyId,
          kyberPreKeyPubB64 = bundle.kyberPreKeyPubB64,
          kyberPreKeySigB64 = bundle.kyberPreKeySigB64,
          keyVersion = bundle.keyVersion,
        )
      val map = otks.getOrPut(uid) { mutableMapOf() }
      bundle.oneTimePreKeys.forEach { map[it.keyId] = it.publicKeyB64 }
    }

    fun port(): ChatRelayRemotePort =
      object : ChatRelayRemotePort {
        override val isAvailable: Boolean = true

        override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? = keyBundles[peerUid]

        override suspend fun fetchAndClaimPeerPreKeyMaterial(
          selfUid: String,
          peerUid: String,
        ): PeerPreKeyMaterial {
          val bundle = keyBundles[peerUid] ?: error("Missing bundle for $peerUid")
          val peerOtks = otks[peerUid]
          val claimedEntry = peerOtks?.entries?.firstOrNull()
          if (claimedEntry != null) {
            peerOtks.remove(claimedEntry.key)
          }
          return PeerPreKeyMaterial(
            peerUid = peerUid,
            registrationId = bundle.registrationId,
            identityKeyPubB64 = bundle.identityKeyPubB64,
            signedPreKeyId = bundle.signedPreKeyId,
            signedPreKeyPubB64 = bundle.signedPreKeyPubB64,
            signedPreKeySigB64 = bundle.signedPreKeySigB64,
            kyberPreKeyId = bundle.kyberPreKeyId,
            kyberPreKeyPubB64 = bundle.kyberPreKeyPubB64,
            kyberPreKeySigB64 = bundle.kyberPreKeySigB64,
            oneTimePreKeyId = claimedEntry?.key,
            oneTimePreKeyPubB64 = claimedEntry?.value,
          )
        }

        override suspend fun uploadRelayMessage(payload: OutboundRelayUpload) {
          if (failNextUpload) {
            failNextUpload = false
            throw IOException("Simulated Spark upload failure")
          }
          relayBoxes.getOrPut(payload.recipientUid) { mutableMapOf() }[payload.messageId] = payload
        }

        override suspend fun uploadChunkedRelayAttachment(
          payload: OutboundRelayUpload,
          chunks: List<ByteArray>,
        ) {
          if (failNextUpload) {
            failNextUpload = false
            throw IOException("Simulated Spark chunked upload failure")
          }
          assertEquals("uploading", payload.status)
          assertEquals(chunks.size, payload.chunkCount)
          // Step 1: Manifest created as uploading
          val msgChunks = chunkBoxes.getOrPut(payload.recipientUid) { mutableMapOf() }.getOrPut(payload.messageId) { mutableMapOf() }
          // Step 2: Upload each chunk <= 600KB rule limit
          chunks.forEachIndexed { idx, bytes ->
            assertTrue(bytes.size in 1..600_000)
            msgChunks[idx] = bytes
          }
          // Step 3: Manifest updated to ready
          relayBoxes.getOrPut(payload.recipientUid) { mutableMapOf() }[payload.messageId] =
            payload.copy(status = "ready")
        }

        override suspend fun downloadRelayChunks(
          recipientUid: String,
          docId: String,
          chunkCount: Int,
        ): List<ByteArray> {
          if (remainingChunkDownloadFailures > 0) {
            remainingChunkDownloadFailures--
            throw IOException("Simulated chunk download failure")
          }
          val msgChunks = chunkBoxes[recipientUid]?.get(docId) ?: error("Missing chunk map for $docId")
          return (0 until chunkCount).map { idx ->
            msgChunks[idx] ?: error("Missing chunk #$idx for $docId")
          }
        }

        override suspend fun deleteRelayMessage(
          recipientUid: String,
          docId: String,
          chunkCount: Int,
        ) {
          deleteRelayAttempts++
          if (failNextRelayDelete) {
            failNextRelayDelete = false
            throw IOException("Simulated interrupted relay delete")
          }
          if (chunkCount > 0) {
            chunkBoxes[recipientUid]?.remove(docId)
          }
          relayBoxes[recipientUid]?.remove(docId)
        }

        override suspend fun sendDeliveryAck(
          senderUid: String,
          fromUid: String,
          messageId: String,
          ackType: String,
        ) {
          val ackId = "${messageId}_${fromUid}_${ackType}"
          ackBoxes.getOrPut(senderUid) { mutableMapOf() }[ackId] =
            InboundAckItem(
              ackId = ackId,
              messageId = messageId,
              fromUid = fromUid,
              toUid = senderUid,
              ackType = ackType,
            )
        }

        override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) {
          deleteAckAttempts++
          if (failNextAckDelete) {
            failNextAckDelete = false
            throw IOException("Simulated interrupted ack delete")
          }
          ackBoxes[ownerUid]?.remove(ackId)
        }

        override suspend fun uploadPreKeyBatch(
          selfUid: String,
          keyVersion: Int,
          batch: List<GeneratedPreKey>,
        ) {
          uploadedPreKeyBatches += batch
          val map = otks.getOrPut(selfUid) { mutableMapOf() }
          batch.forEach { map[it.keyId] = it.publicKeyB64 }
        }

        override fun observeReadyRelayInbox(
          uid: String,
          onItems: (List<InboundRelayItem>) -> Unit,
        ): AutoCloseable = AutoCloseable {}

        override fun observeDeliveryAcks(
          uid: String,
          onAcks: (List<InboundAckItem>) -> Unit,
        ): AutoCloseable = AutoCloseable {}

        override suspend fun setTypingState(
          selfUid: String,
          peerUid: String,
          conversationId: String,
          isTyping: Boolean,
        ) {
          typingStates.value =
            typingStates.value + ((conversationId to selfUid) to isTyping)
        }

        override fun observePeerTyping(
          selfUid: String,
          peerUid: String,
          conversationId: String,
        ): Flow<Boolean> =
          typingStates.map { states -> states[conversationId to peerUid] == true }
      }

    fun pendingRelayItemsFor(uid: String): List<InboundRelayItem> =
      relayBoxes[uid]?.values?.map {
        InboundRelayItem(
          docId = it.messageId,
          messageId = it.messageId,
          senderUid = it.senderUid,
          recipientUid = it.recipientUid,
          conversationId = it.conversationId,
          senderDeviceId = it.senderDeviceId,
          signalMsgType = it.signalMsgType,
          ciphertext = it.ciphertext,
          expiresAtEpochMs = it.expiresAtEpochMs,
          chunkCount = it.chunkCount,
        )
      }.orEmpty()

    fun pendingAcksFor(uid: String): List<InboundAckItem> =
      ackBoxes[uid]?.values?.toList().orEmpty()
  }

  private suspend fun provisionIdentity(
    uid: String,
    deviceId: String,
    provider: AmKaDatabaseProvider,
    manager: SignalIdentityManager,
  ): GeneratedIdentityBundle {
    val db = provider.getDatabaseForUser(uid)
    val bundle = manager.generateIdentityAndPreKeys(keyVersion = 1, otkCount = 5)
    db.signalKeyDao().upsertIdentity(
      SignalIdentityEntity(
        uid = uid,
        deviceId = deviceId,
        keyVersion = 1,
        registrationId = bundle.registrationId,
        identityKeyPairB64 = bundle.identityKeyPairB64,
        identityKeyPubB64 = bundle.identityKeyPubB64,
        signedPreKeyId = bundle.signedPreKeyId,
        signedPreKeyRecordB64 = bundle.signedPreKeyRecordB64,
        kyberPreKeyId = bundle.kyberPreKeyId,
        kyberPreKeyRecordB64 = bundle.kyberPreKeyRecordB64,
        createdAtMs = 1_000L,
      )
    )
    db.signalKeyDao().upsertPreKeys(
      bundle.oneTimePreKeys.map {
        SignalPreKeyEntity(uid = uid, keyVersion = 1, keyId = it.keyId, recordB64 = it.serializedRecordB64)
      }
    )
    return bundle
  }

  @Test
  fun `full relay delivery decryption ack cleanup and zero plaintext or private key leak`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_relay_e2e").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = AuditingRelayBackend()
      val remotePort = relay.port()

      val aliceUid = "alice_e2e"
      val bobUid = "bob_e2e"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceBundle = provisionIdentity(aliceUid, "and_alice_1", aliceDbProvider, manager)
        val bobBundle = provisionIdentity(bobUid, "and_bob_1", bobDbProvider, manager)
        relay.registerUserBundle(aliceUid, "and_alice_1", aliceBundle)
        relay.registerUserBundle(bobUid, "and_bob_1", bobBundle)

        val aliceRepo = ChatRelayRepository(sparkProvider, aliceDbProvider, manager, SignalMessagingEngine(), remotePort)
        val bobRepo = ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), remotePort)

        val secretPlaintext = "Secret family dinner pin 8842"
        val sendRes =
          aliceRepo.sendEncryptedMessage(
            selfUid = aliceUid,
            selfDeviceId = "and_alice_1",
            peerUid = bobUid,
            peerName = "Bob Family",
            bodyText = secretPlaintext,
          )
        assertTrue(sendRes is AmKaResult.Success)

        // Audit Firebase relay doc: no plaintext, no private/session keys, valid Signal ciphertext only
        val relayDocs = relay.pendingRelayItemsFor(bobUid)
        assertEquals(1, relayDocs.size)
        val uploaded = relay.relayBoxes[bobUid]!!.values.single()
        assertEquals(3, uploaded.signalMsgType) // PREKEY_TYPE for initial PQXDH message
        assertEquals(0, uploaded.chunkCount)
        assertEquals("ready", uploaded.status)
        assertFalse(String(uploaded.ciphertext, Charsets.UTF_8).contains(secretPlaintext))
        assertFalse(String(uploaded.ciphertext, Charsets.ISO_8859_1).contains("8842"))

        // Audit keyBundles in Firebase: zero private key records uploaded
        val bobRemoteBundle = relay.keyBundles[bobUid]!!
        assertTrue(bobRemoteBundle.kyberPreKeyPubB64.isNotBlank())
        assertTrue(bobRemoteBundle.kyberPreKeySigB64.isNotBlank())
        assertFalse(bobRemoteBundle.identityKeyPubB64 == bobBundle.identityKeyPairB64)

        // Recipient retrieves & decrypts relay item, sends delivered ack, and deletes relay doc
        bobRepo.processInboundRelayItem(bobUid, relayDocs.single())
        assertEquals("Relay document must be deleted after decryption", 0, relay.pendingRelayItemsFor(bobUid).size)

        val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)
        val bobMsgs = bobRepo.observeMessages(bobUid, convId).first()
        assertEquals(1, bobMsgs.size)
        assertEquals(secretPlaintext, bobMsgs.single().bodyText)
        assertEquals(MessageEntity.STATUS_DELIVERED, bobMsgs.single().deliveryStatus)

        // Sender receives delivered ack -> updates status & deletes ack
        val aliceAcks1 = relay.pendingAcksFor(aliceUid)
        assertEquals(1, aliceAcks1.size)
        assertEquals("delivered", aliceAcks1.single().ackType)
        aliceRepo.processInboundAcks(aliceUid, aliceAcks1)
        assertEquals(0, relay.pendingAcksFor(aliceUid).size)
        assertEquals(MessageEntity.STATUS_DELIVERED, aliceRepo.observeMessages(aliceUid, convId).first().single().deliveryStatus)

        // Recipient marks conversation read -> emits read ack -> sender updates STATUS_READ
        bobRepo.markConversationRead(bobUid, convId)
        val aliceAcks2 = relay.pendingAcksFor(aliceUid)
        assertEquals(1, aliceAcks2.size)
        assertEquals("read", aliceAcks2.single().ackType)
        aliceRepo.processInboundAcks(aliceUid, aliceAcks2)
        assertEquals(0, relay.pendingAcksFor(aliceUid).size)
        assertEquals(MessageEntity.STATUS_READ, aliceRepo.observeMessages(aliceUid, convId).first().single().deliveryStatus)

        aliceDbProvider.closeAndWipe(aliceUid)
        bobDbProvider.closeAndWipe(bobUid)
      } finally {
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `failed delivery and interrupted cleanup preserve permanent local message history`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_relay_resilience").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_res.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = AuditingRelayBackend()
      val remotePort = relay.port()

      val aliceUid = "alice_fail"
      val bobUid = "bob_fail"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceBundle = provisionIdentity(aliceUid, "and_a1", aliceDbProvider, manager)
        val bobBundle = provisionIdentity(bobUid, "and_b1", bobDbProvider, manager)
        relay.registerUserBundle(aliceUid, "and_a1", aliceBundle)
        relay.registerUserBundle(bobUid, "and_b1", bobBundle)

        val aliceRepo = ChatRelayRepository(sparkProvider, aliceDbProvider, manager, SignalMessagingEngine(), remotePort)
        val bobRepo = ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), remotePort)
        val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)

        // 1. Simulate failed relay upload -> sender local history stays intact with STATUS_FAILED
        relay.failNextUpload = true
        val failedResult =
          aliceRepo.sendEncryptedMessage(
            selfUid = aliceUid,
            selfDeviceId = "and_a1",
            peerUid = bobUid,
            peerName = "Bob",
            bodyText = "Message that failed upload",
          )
        assertTrue(failedResult is AmKaResult.Error)
        val senderHistoryAfterFail = aliceRepo.observeMessages(aliceUid, convId).first()
        assertEquals(1, senderHistoryAfterFail.size)
        assertEquals("Message that failed upload", senderHistoryAfterFail.single().bodyText)
        assertEquals(MessageEntity.STATUS_FAILED, senderHistoryAfterFail.single().deliveryStatus)
        assertEquals(0, relay.pendingRelayItemsFor(bobUid).size)

        // 2. Subsequent send succeeds and sender retains BOTH local messages
        val okResult =
          aliceRepo.sendEncryptedMessage(
            selfUid = aliceUid,
            selfDeviceId = "and_a1",
            peerUid = bobUid,
            peerName = "Bob",
            bodyText = "Followup delivered message",
          )
        assertTrue(okResult is AmKaResult.Success)
        val senderHistoryAfterRetry = aliceRepo.observeMessages(aliceUid, convId).first()
        assertEquals(2, senderHistoryAfterRetry.size)
        assertEquals(MessageEntity.STATUS_FAILED, senderHistoryAfterRetry[0].deliveryStatus)
        assertEquals(MessageEntity.STATUS_SENT, senderHistoryAfterRetry[1].deliveryStatus)

        // 3. Simulate interrupted relay delete on Bob's side -> Bob still saves plaintext once, then redelivery cleans relay doc
        relay.failNextRelayDelete = true
        val relayItem = relay.pendingRelayItemsFor(bobUid).single()
        bobRepo.processInboundRelayItem(bobUid, relayItem)

        // Relay doc remained because delete threw; Bob's local message MUST already be safely stored!
        assertEquals(1, relay.pendingRelayItemsFor(bobUid).size)
        assertEquals(1, bobRepo.observeMessages(bobUid, convId).first().size)

        // Reconnect triggers listener again -> idempotent guard avoids duplicate rows AND finishes relay deletion
        bobRepo.processInboundRelayItem(bobUid, relayItem)
        assertEquals(0, relay.pendingRelayItemsFor(bobUid).size)
        val bobHistory = bobRepo.observeMessages(bobUid, convId).first()
        assertEquals(1, bobHistory.size)
        assertEquals("Followup delivered message", bobHistory.single().bodyText)
        assertEquals(2, relay.deleteRelayAttempts)

        // 4. Simulate interrupted ack delete on Alice's side -> Alice's delivered status & history remain intact and retry succeeds
        relay.failNextAckDelete = true
        val acks = relay.pendingAcksFor(aliceUid)
        assertNotNull(acks.firstOrNull())
        aliceRepo.processInboundAcks(aliceUid, acks)
        assertEquals(MessageEntity.STATUS_DELIVERED, aliceRepo.observeMessages(aliceUid, convId).first()[1].deliveryStatus)
        assertEquals(1, relay.pendingAcksFor(aliceUid).size)

        aliceRepo.processInboundAcks(aliceUid, relay.pendingAcksFor(aliceUid))
        assertEquals(0, relay.pendingAcksFor(aliceUid).size)
        assertEquals(2, aliceRepo.observeMessages(aliceUid, convId).first().size)

        aliceDbProvider.closeAndWipe(aliceUid)
        bobDbProvider.closeAndWipe(bobUid)
      } finally {
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `typing indicator write and real-time observation toggles true and false per conversation`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_typing_e2e").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_typing.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = AuditingRelayBackend()
      val remotePort = relay.port()

      val aliceUid = "alice_type"
      val bobUid = "bob_type"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceRepo = ChatRelayRepository(sparkProvider, aliceDbProvider, manager, SignalMessagingEngine(), remotePort)
        val bobRepo = ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), remotePort)
        val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)

        assertFalse(aliceRepo.observePeerTyping(aliceUid, bobUid, convId).first())

        bobRepo.setTypingState(bobUid, aliceUid, convId, true)
        assertTrue(aliceRepo.observePeerTyping(aliceUid, bobUid, convId).first())

        bobRepo.setTypingState(bobUid, aliceUid, convId, false)
        assertFalse(aliceRepo.observePeerTyping(aliceUid, bobUid, convId).first())
      } finally {
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `chunked attachment over 1MB encrypts with AES-GCM plus Signal, reassembles, and batch-cleans chunks`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_attach_e2e").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_attach.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = AuditingRelayBackend()
      val remotePort = relay.port()
      val storage = LocalAttachmentStorage(context)

      val aliceUid = "alice_attach"
      val bobUid = "bob_attach"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceBundle = provisionIdentity(aliceUid, "and_a_att", aliceDbProvider, manager)
        val bobBundle = provisionIdentity(bobUid, "and_b_att", bobDbProvider, manager)
        relay.registerUserBundle(aliceUid, "and_a_att", aliceBundle)
        relay.registerUserBundle(bobUid, "and_b_att", bobBundle)

        val aliceRepo =
          ChatRelayRepository(sparkProvider, aliceDbProvider, manager, SignalMessagingEngine(), remotePort, storage)
        val bobRepo =
          ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), remotePort, storage)

        val rawDocumentBytes = ByteArray(1_350_000) { idx -> ((idx * 13 + 5) and 0xFF).toByte() }
        val res =
          aliceRepo.sendEncryptedAttachment(
            selfUid = aliceUid,
            selfDeviceId = "and_a_att",
            peerUid = bobUid,
            peerName = "Bob",
            fileName = "secret_blueprint.pdf",
            mimeType = "application/pdf",
            rawBytes = rawDocumentBytes,
            captionText = "Encrypted blueprint",
          )
        assertTrue(res is AmKaResult.Success)

        val relayItem = relay.pendingRelayItemsFor(bobUid).single()
        assertEquals(3, relayItem.chunkCount) // ceil((1_350_000 + 28) / 550_000) == 3
        assertFalse(String(relayItem.ciphertext, Charsets.UTF_8).contains("secret_blueprint.pdf"))
        assertEquals(3, relay.chunkBoxes[bobUid]?.get(relayItem.messageId)?.size)

        bobRepo.processInboundRelayItem(bobUid, relayItem)
        assertEquals(0, relay.pendingRelayItemsFor(bobUid).size)
        assertTrue(relay.chunkBoxes[bobUid]?.get(relayItem.messageId).isNullOrEmpty())

        val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)
        val bobMsg = bobRepo.observeMessages(bobUid, convId).first().single()
        assertEquals("application/pdf", bobMsg.mediaType)
        assertEquals("Encrypted blueprint", bobMsg.bodyText)
        val savedFile = File(bobMsg.localMediaPath!!)
        assertTrue(savedFile.exists())
        assertEquals("secret_blueprint.pdf", savedFile.name)
        assertTrue(savedFile.readBytes().contentEquals(rawDocumentBytes))

        aliceDbProvider.closeAndWipe(aliceUid)
        bobDbProvider.closeAndWipe(bobUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        storage.wipeUserMedia(bobUid)
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `failed chunk download persists pending_inbound across stopSync and repo restart then recovers without data loss`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_attach_b01_recovery").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_b01.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = AuditingRelayBackend()
      val remotePort = relay.port()
      val storage = LocalAttachmentStorage(context)

      val aliceUid = "alice_b01"
      val bobUid = "bob_b01"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceBundle = provisionIdentity(aliceUid, "and_a_b01", aliceDbProvider, manager)
        val bobBundle = provisionIdentity(bobUid, "and_b_b01", bobDbProvider, manager)
        relay.registerUserBundle(aliceUid, "and_a_b01", aliceBundle)
        relay.registerUserBundle(bobUid, "and_b_b01", bobBundle)

        val aliceRepo =
          ChatRelayRepository(sparkProvider, aliceDbProvider, manager, SignalMessagingEngine(), remotePort, storage)
        val bobRepo =
          ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), remotePort, storage)

        val rawDocumentBytes = ByteArray(1_350_000) { idx -> ((idx * 17 + 9) and 0xFF).toByte() }
        val res =
          aliceRepo.sendEncryptedAttachment(
            selfUid = aliceUid,
            selfDeviceId = "and_a_b01",
            peerUid = bobUid,
            peerName = "Bob",
            fileName = "recovered_blueprint.pdf",
            mimeType = "application/pdf",
            rawBytes = rawDocumentBytes,
            captionText = "Must survive crash",
          )
        assertTrue(res is AmKaResult.Success)

        val relayItem = relay.pendingRelayItemsFor(bobUid).single()
        val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)

        // 1. Signal decrypt succeeds (ratchet advances), but chunk download fails twice.
        relay.remainingChunkDownloadFailures = 2
        bobRepo.processInboundRelayItem(bobUid, relayItem)

        // Verify relay doc & chunks were NOT deleted, message isn't committed yet, and pending_inbound is durably saved.
        assertEquals(1, relay.pendingRelayItemsFor(bobUid).size)
        assertEquals(3, relay.chunkBoxes[bobUid]?.get(relayItem.messageId)?.size)
        assertEquals(0, relay.deleteRelayAttempts)
        assertTrue(bobRepo.observeMessages(bobUid, convId).first().isEmpty())
        val stagedAfterFirstFail =
          bobDbProvider.getDatabaseForUser(bobUid).pendingInboundDao().getById(relayItem.messageId)
        assertNotNull(stagedAfterFirstFail)
        assertTrue(stagedAfterFirstFail!!.hasAttachment)
        assertEquals("recovered_blueprint.pdf", stagedAfterFirstFail.attachmentFileName)
        assertEquals(1, stagedAfterFirstFail.attemptCount)

        // 2. Simulate full stopSync() + process/repository restart (and DB session close/reopen).
        bobRepo.stopSync()
        bobDbProvider.closeSession()
        val bobRepoAfterRestart =
          ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), remotePort, storage)

        // Re-deliver same relay doc while download still fails once: must NOT re-decrypt or delete relay doc.
        bobRepoAfterRestart.processInboundRelayItem(bobUid, relayItem)
        assertEquals(1, relay.pendingRelayItemsFor(bobUid).size)
        assertEquals(0, relay.deleteRelayAttempts)
        val stagedAfterSecondFail =
          bobDbProvider.getDatabaseForUser(bobUid).pendingInboundDao().getById(relayItem.messageId)
        assertEquals(2, stagedAfterSecondFail?.attemptCount)

        // 3. Recovery retry runs with network restored -> downloads chunks, decrypts, commits message, clears pending_inbound, then deletes relay doc.
        assertEquals(0, relay.remainingChunkDownloadFailures)
        bobRepoAfterRestart.retryPendingInboundNow(bobUid)

        val remainingPending =
          bobDbProvider.getDatabaseForUser(bobUid).pendingInboundDao().getPendingForRecipient(bobUid)
        assertTrue("pending_inbound must be cleared after successful delivery", remainingPending.isEmpty())
        assertEquals(0, relay.pendingRelayItemsFor(bobUid).size)
        assertTrue(relay.chunkBoxes[bobUid]?.get(relayItem.messageId).isNullOrEmpty())
        assertEquals(1, relay.deleteRelayAttempts)

        val bobMsgs = bobRepoAfterRestart.observeMessages(bobUid, convId).first()
        assertEquals(1, bobMsgs.size)
        val bobMsg = bobMsgs.single()
        assertEquals("Must survive crash", bobMsg.bodyText)
        assertEquals("application/pdf", bobMsg.mediaType)
        val savedFile = File(bobMsg.localMediaPath!!)
        assertTrue(savedFile.exists())
        assertTrue(savedFile.readBytes().contentEquals(rawDocumentBytes))

        val aliceAcks = relay.pendingAcksFor(aliceUid)
        assertEquals(1, aliceAcks.size)
        assertEquals("delivered", aliceAcks.single().ackType)

        aliceDbProvider.closeAndWipe(aliceUid)
        bobDbProvider.closeAndWipe(bobUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        storage.wipeUserMedia(bobUid)
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `startSyncForUser automatically recovers pending_inbound attachments on app reconnect`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_attach_b01_sync").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_b01_sync.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = AuditingRelayBackend()
      val remotePort = relay.port()
      val storage = LocalAttachmentStorage(context)

      val aliceUid = "alice_sync"
      val bobUid = "bob_sync"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceBundle = provisionIdentity(aliceUid, "and_a_sync", aliceDbProvider, manager)
        val bobBundle = provisionIdentity(bobUid, "and_b_sync", bobDbProvider, manager)
        relay.registerUserBundle(aliceUid, "and_a_sync", aliceBundle)
        relay.registerUserBundle(bobUid, "and_b_sync", bobBundle)

        val aliceRepo =
          ChatRelayRepository(sparkProvider, aliceDbProvider, manager, SignalMessagingEngine(), remotePort, storage)
        val bobRepo =
          ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), remotePort, storage)

        val payload = ByteArray(700_000) { idx -> (idx and 0xFF).toByte() }
        val sendRes =
          aliceRepo.sendEncryptedAttachment(
            selfUid = aliceUid,
            selfDeviceId = "and_a_sync",
            peerUid = bobUid,
            peerName = "Bob",
            fileName = "sync_doc.bin",
            mimeType = "application/octet-stream",
            rawBytes = payload,
          )
        assertTrue(sendRes is AmKaResult.Success)

        val relayItem = relay.pendingRelayItemsFor(bobUid).single()
        relay.remainingChunkDownloadFailures = 1
        bobRepo.processInboundRelayItem(bobUid, relayItem)
        assertNotNull(bobDbProvider.getDatabaseForUser(bobUid).pendingInboundDao().getById(relayItem.messageId))
        bobRepo.stopSync()

        // Network returns; startSyncForUser on restarted repo should automatically drain pending_inbound.
        val bobRepoRestarted =
          ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), remotePort, storage)
        bobRepoRestarted.startSyncForUser(bobUid, scope)

        val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
          val deadline = System.currentTimeMillis() + 5_000L
          while (
            System.currentTimeMillis() < deadline &&
              bobRepoRestarted.observeMessages(bobUid, convId).first().isEmpty()
          ) {
            kotlinx.coroutines.delay(25L)
          }
        }
        bobRepoRestarted.stopSync()

        val msgs = bobRepoRestarted.observeMessages(bobUid, convId).first()
        assertEquals(1, msgs.size)
        val saved = File(msgs.single().localMediaPath!!)
        assertTrue(saved.exists() && saved.readBytes().contentEquals(payload))
        assertTrue(bobDbProvider.getDatabaseForUser(bobUid).pendingInboundDao().getPendingForRecipient(bobUid).isEmpty())
        assertEquals(0, relay.pendingRelayItemsFor(bobUid).size)

        aliceDbProvider.closeAndWipe(aliceUid)
        bobDbProvider.closeAndWipe(bobUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        storage.wipeUserMedia(bobUid)
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `DuplicateMessageException redelivery with pre-staged pending_inbound never deletes relay doc`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_dup_b01").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_dup_b01.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = AuditingRelayBackend()
      val remotePort = relay.port()
      val storage = LocalAttachmentStorage(context)

      val aliceUid = "alice_dup_b01"
      val bobUid = "bob_dup_b01"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceBundle = provisionIdentity(aliceUid, "and_a_dup", aliceDbProvider, manager)
        val bobBundle = provisionIdentity(bobUid, "and_b_dup", bobDbProvider, manager)
        relay.registerUserBundle(aliceUid, "and_a_dup", aliceBundle)
        relay.registerUserBundle(bobUid, "and_b_dup", bobBundle)

        val aliceRepo =
          ChatRelayRepository(sparkProvider, aliceDbProvider, manager, SignalMessagingEngine(), remotePort, storage)
        val bobRepo =
          ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), remotePort, storage)

        val payload = ByteArray(128_000) { idx -> ((idx * 3) and 0xFF).toByte() }
        val res =
          aliceRepo.sendEncryptedAttachment(
            selfUid = aliceUid,
            selfDeviceId = "and_a_dup",
            peerUid = bobUid,
            peerName = "Bob",
            fileName = "contract.pdf",
            mimeType = "application/pdf",
            rawBytes = payload,
          )
        assertTrue(res is AmKaResult.Success)

        val relayItem = relay.pendingRelayItemsFor(bobUid).single()
        relay.remainingChunkDownloadFailures = 1
        bobRepo.processInboundRelayItem(bobUid, relayItem)

        // Confirm pending_inbound exists and relay doc still intact after first download failure.
        val bobDb = bobDbProvider.getDatabaseForUser(bobUid)
        assertNotNull(bobDb.pendingInboundDao().getById(relayItem.messageId))
        assertEquals(1, relay.pendingRelayItemsFor(bobUid).size)
        assertEquals(0, relay.deleteRelayAttempts)

        // Second delivery of exact same relayItem must succeed via pending_inbound without DuplicateMessageException loss.
        bobRepo.processInboundRelayItem(bobUid, relayItem)
        val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)
        val delivered = bobRepo.observeMessages(bobUid, convId).first().single()
        assertTrue(File(delivered.localMediaPath!!).readBytes().contentEquals(payload))
        assertEquals(0, relay.pendingRelayItemsFor(bobUid).size)

        // Verify bounded exponential backoff schedule
        assertEquals(2_000L, ChatRelayRepository.retryBackoffMsForAttempt(1))
        assertEquals(4_000L, ChatRelayRepository.retryBackoffMsForAttempt(2))
        assertEquals(60_000L, ChatRelayRepository.retryBackoffMsForAttempt(10))

        aliceDbProvider.closeAndWipe(aliceUid)
        bobDbProvider.closeAndWipe(bobUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        storage.wipeUserMedia(bobUid)
        tmpDir.deleteRecursively()
      }
    }
}
```

## app/src/test/java/com/amka/ubayusuf/data/messaging/DisappearingMessageCleanupTest.kt
```kotlin
package com.amka.ubayusuf.data.messaging

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.crypto.SignalMessagingEngine
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.local.PendingInboundEntity
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DisappearingMessageCleanupTest {

  private class InMemoryTestKeyWrapping : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(
        ciphertextB64 = Base64.encodeToString(plaintext, Base64.NO_WRAP),
        ivB64 = Base64.encodeToString(byteArrayOf(7, 8, 9), Base64.NO_WRAP),
      )

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  private fun offlineRemotePort(): ChatRelayRemotePort =
    object : ChatRelayRemotePort {
      override val isAvailable: Boolean = false
      override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? = null
      override suspend fun fetchAndClaimPeerPreKeyMaterial(selfUid: String, peerUid: String): PeerPreKeyMaterial =
        error("Offline")
      override suspend fun uploadRelayMessage(payload: OutboundRelayUpload) = error("Offline")
      override suspend fun uploadChunkedRelayAttachment(payload: OutboundRelayUpload, chunks: List<ByteArray>) =
        error("Offline")
      override suspend fun downloadRelayChunks(recipientUid: String, docId: String, chunkCount: Int): List<ByteArray> =
        error("Offline")
      override suspend fun deleteRelayMessage(recipientUid: String, docId: String, chunkCount: Int) = Unit
      override suspend fun sendDeliveryAck(senderUid: String, fromUid: String, messageId: String, ackType: String) = Unit
      override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) = Unit
      override suspend fun uploadPreKeyBatch(
        selfUid: String,
        keyVersion: Int,
        batch: List<com.amka.ubayusuf.core.crypto.GeneratedPreKey>,
      ) = Unit
      override fun observeReadyRelayInbox(uid: String, onItems: (List<InboundRelayItem>) -> Unit): AutoCloseable =
        AutoCloseable {}
      override fun observeDeliveryAcks(uid: String, onAcks: (List<InboundAckItem>) -> Unit): AutoCloseable =
        AutoCloseable {}
      override suspend fun setTypingState(
        selfUid: String,
        peerUid: String,
        conversationId: String,
        isTyping: Boolean,
      ) = Unit
      override fun observePeerTyping(selfUid: String, peerUid: String, conversationId: String): Flow<Boolean> =
        flowOf(false)
    }

  @Test
  fun `expired attachment deletes local media file while keeping non-expired shared-reference and other user files`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_b02_expiry").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_b02.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val dbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val storage = LocalAttachmentStorage(context)
      val repo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(context),
          databaseProvider = dbProvider,
          signalIdentityManager = SignalIdentityManager(),
          signalEngine = SignalMessagingEngine(),
          remotePort = offlineRemotePort(),
          attachmentStorage = storage,
        )

      val aliceUid = "alice_b02_1"
      val bobUid = "bob_b02_1"
      val peerUid = "peer_carol"
      val convId = ConversationEntity.canonicalConversationId(aliceUid, peerUid)

      try {
        val expiredPath =
          storage.saveAttachmentBytes(
            uid = aliceUid,
            messageId = "msg_exp_1",
            fileName = "secret_expired.jpg",
            bytes = byteArrayOf(1, 2, 3, 4),
          )
        val freshPath =
          storage.saveAttachmentBytes(
            uid = aliceUid,
            messageId = "msg_fresh_1",
            fileName = "kept_photo.jpg",
            bytes = byteArrayOf(5, 6, 7, 8),
          )
        val sharedPath =
          storage.saveAttachmentBytes(
            uid = aliceUid,
            messageId = "msg_shared",
            fileName = "shared_doc.pdf",
            bytes = byteArrayOf(9, 10, 11, 12),
          )
        val bobPath =
          storage.saveAttachmentBytes(
            uid = bobUid,
            messageId = "msg_exp_bob",
            fileName = "bob_only.jpg",
            bytes = byteArrayOf(13, 14, 15, 16),
          )

        val aliceDb = dbProvider.getDatabaseForUser(aliceUid)
        val nowMs = 10_000L

        aliceDb.conversationDao().upsert(
          ConversationEntity(
            conversationId = convId,
            peerUid = peerUid,
            peerNameSnapshot = "Carol",
            lastMessagePreview = "Expired attachment caption",
            lastMessageAtMs = 5_000L,
            unreadCount = 2,
          )
        )

        // Expired unique attachment
        aliceDb.messageDao().upsert(
          MessageEntity(
            messageId = "msg_exp_1",
            conversationId = convId,
            senderUid = peerUid,
            recipientUid = aliceUid,
            bodyText = "Expired attachment caption",
            mediaType = "image/jpeg",
            localMediaPath = expiredPath,
            deliveryStatus = MessageEntity.STATUS_DELIVERED,
            sentAtMs = 5_000L,
            expiresAtMs = 9_000L,
            isRead = false,
          )
        )
        // Expired row referencing sharedPath + a non-expired row referencing same sharedPath
        aliceDb.messageDao().upsert(
          MessageEntity(
            messageId = "msg_exp_shared",
            conversationId = convId,
            senderUid = aliceUid,
            recipientUid = peerUid,
            bodyText = "Expired copy",
            mediaType = "application/pdf",
            localMediaPath = sharedPath,
            deliveryStatus = MessageEntity.STATUS_SENT,
            sentAtMs = 3_000L,
            expiresAtMs = 8_000L,
            isRead = true,
          )
        )
        aliceDb.messageDao().upsert(
          MessageEntity(
            messageId = "msg_fresh_shared",
            conversationId = convId,
            senderUid = aliceUid,
            recipientUid = peerUid,
            bodyText = "Active shared copy",
            mediaType = "application/pdf",
            localMediaPath = sharedPath,
            deliveryStatus = MessageEntity.STATUS_SENT,
            sentAtMs = 4_000L,
            expiresAtMs = 20_000L,
            isRead = true,
          )
        )
        // Non-expired unique attachment (oldest, wait — make it newer or check newest remaining!)
        aliceDb.messageDao().upsert(
          MessageEntity(
            messageId = "msg_fresh_1",
            conversationId = convId,
            senderUid = aliceUid,
            recipientUid = peerUid,
            bodyText = "",
            mediaType = "image/jpeg",
            localMediaPath = freshPath,
            deliveryStatus = MessageEntity.STATUS_SENT,
            sentAtMs = 4_500L,
            expiresAtMs = 25_000L,
            isRead = true,
          )
        )
        // Cross-user path guard: even if a DB row pointed at bob's path, alice's cleanup must NEVER delete bob's file.
        aliceDb.messageDao().upsert(
          MessageEntity(
            messageId = "msg_cross_user_spoof",
            conversationId = convId,
            senderUid = peerUid,
            recipientUid = aliceUid,
            bodyText = "Spoofed",
            mediaType = "image/jpeg",
            localMediaPath = bobPath,
            deliveryStatus = MessageEntity.STATUS_DELIVERED,
            sentAtMs = 2_000L,
            expiresAtMs = 7_000L,
            isRead = true,
          )
        )

        val deletedCount = repo.cleanupExpiredMessages(aliceUid, nowMs = nowMs, includeOrphanSweep = false)
        assertEquals(3, deletedCount)

        // Unique expired file and its empty message folder must be deleted.
        assertFalse("Expired attachment file must be removed from disk", File(expiredPath).exists())
        assertFalse("Empty message folder should be cleaned up", File(expiredPath).parentFile!!.exists())

        // Shared file still referenced by msg_fresh_shared and freshPath must remain intact.
        assertTrue("Shared file still referenced by remaining message must remain", File(sharedPath).exists())
        assertTrue("Non-expired message file must remain", File(freshPath).exists())

        // Cross-user file belonging to Bob must NEVER be touched by Alice's cleanup.
        assertTrue("Other user's media file must never be deleted", File(bobPath).exists())

        // Conversation preview must no longer show "Expired attachment caption"; should reflect newest remaining (msg_fresh_1).
        val updatedConv = aliceDb.conversationDao().getConversation(convId)
        assertNotNull(updatedConv)
        assertEquals("📷 kept_photo.jpg", updatedConv!!.lastMessagePreview)
        assertEquals(4_500L, updatedConv.lastMessageAtMs)
        assertEquals(0, updatedConv.unreadCount)

        dbProvider.closeAndWipe(aliceUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        storage.wipeUserMedia(bobUid)
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `conversation with no remaining messages clears lastMessagePreview and triggers on openConversation`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_b02_preview_clear").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_b02_prev.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val dbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val storage = LocalAttachmentStorage(context)
      val repo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(context),
          databaseProvider = dbProvider,
          signalIdentityManager = SignalIdentityManager(),
          signalEngine = SignalMessagingEngine(),
          remotePort = offlineRemotePort(),
          attachmentStorage = storage,
        )

      val aliceUid = "alice_b02_prev"
      val bobUid = "bob_b02_prev"
      val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)

      try {
        val pastMs = System.currentTimeMillis() - 10_000L
        val mediaPath =
          storage.saveAttachmentBytes(
            uid = aliceUid,
            messageId = "msg_gone",
            fileName = "ephemeral.pdf",
            bytes = byteArrayOf(1, 2, 3),
          )
        val db = dbProvider.getDatabaseForUser(aliceUid)
        db.conversationDao().upsert(
          ConversationEntity(
            conversationId = convId,
            peerUid = bobUid,
            peerNameSnapshot = "Bob",
            lastMessagePreview = "Vanish soon",
            lastMessageAtMs = pastMs - 1_000L,
            unreadCount = 1,
          )
        )
        db.messageDao().upsert(
          MessageEntity(
            messageId = "msg_gone",
            conversationId = convId,
            senderUid = bobUid,
            recipientUid = aliceUid,
            bodyText = "Vanish soon",
            mediaType = "application/pdf",
            localMediaPath = mediaPath,
            deliveryStatus = MessageEntity.STATUS_DELIVERED,
            sentAtMs = pastMs - 1_000L,
            expiresAtMs = pastMs,
            isRead = false,
          )
        )

        // Opening the conversation offline triggers expiry + media + preview cleanup.
        repo.openConversation(aliceUid, bobUid, "Bob")

        assertTrue(db.messageDao().observeMessages(convId).first().isEmpty())
        assertFalse(File(mediaPath).exists())
        val conv = db.conversationDao().getConversation(convId)!!
        assertEquals("", conv.lastMessagePreview)
        assertEquals(0L, conv.lastMessageAtMs)
        assertEquals(0, conv.unreadCount)

        dbProvider.closeAndWipe(aliceUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `offline startup orphan sweep removes unreferenced files while protecting pending_inbound and active media`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_b02_orphan").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_b02_orp.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val dbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val storage = LocalAttachmentStorage(context)
      val repo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(context),
          databaseProvider = dbProvider,
          signalIdentityManager = SignalIdentityManager(),
          signalEngine = SignalMessagingEngine(),
          remotePort = offlineRemotePort(),
          attachmentStorage = storage,
        )

      val aliceUid = "alice_b02_orphan"
      val otherUid = "other_b02_orphan"
      val peerUid = "peer_x"
      val convId = ConversationEntity.canonicalConversationId(aliceUid, peerUid)

      try {
        val activePath =
          storage.saveAttachmentBytes(aliceUid, "msg_active", "active.jpg", byteArrayOf(1, 2, 3))
        val orphanPath =
          storage.saveAttachmentBytes(aliceUid, "msg_orphan", "orphan.jpg", byteArrayOf(4, 5, 6))
        val pendingPath =
          storage.saveAttachmentBytes(aliceUid, "msg_pending_b01", "staged.bin", byteArrayOf(7, 8, 9))
        val otherUserOrphan =
          storage.saveAttachmentBytes(otherUid, "msg_other", "other.jpg", byteArrayOf(10, 11))

        val db = dbProvider.getDatabaseForUser(aliceUid)
        db.conversationDao().upsert(
          ConversationEntity(
            conversationId = convId,
            peerUid = peerUid,
            peerNameSnapshot = "Peer",
            lastMessagePreview = "Stale preview from older version",
            lastMessageAtMs = 1_000L,
            unreadCount = 3,
          )
        )
        db.messageDao().upsert(
          MessageEntity(
            messageId = "msg_active",
            conversationId = convId,
            senderUid = aliceUid,
            recipientUid = peerUid,
            bodyText = "Still active",
            mediaType = "image/jpeg",
            localMediaPath = activePath,
            deliveryStatus = MessageEntity.STATUS_SENT,
            sentAtMs = 2_000L,
            expiresAtMs = System.currentTimeMillis() + 60_000L,
            isRead = true,
          )
        )
        db.pendingInboundDao().insertIfAbsent(
          PendingInboundEntity(
            messageId = "msg_pending_b01",
            relayDocId = "msg_pending_b01",
            senderUid = peerUid,
            recipientUid = aliceUid,
            conversationId = convId,
            signalMsgType = 3,
            bodyText = "",
            sentAtMs = 3_000L,
            expiresAtEpochMs = System.currentTimeMillis() + 60_000L,
            expiresInMs = 60_000L,
            identityChanged = false,
            keyVersion = 1,
            hasAttachment = true,
            attachmentFileName = "staged.bin",
            attachmentMimeType = "application/octet-stream",
            attachmentSizeBytes = 3L,
            attachmentAesKeyB64 = "stubKey==",
            attachmentChunkCount = 1,
            receivedAtMs = 3_000L,
          )
        )

        // Start sync completely offline (remotePort.isAvailable == false); initial sweep must clean orphan & reconcile preview.
        repo.startSyncForUser(aliceUid, scope)
        withContext(Dispatchers.IO) {
          val deadline = System.currentTimeMillis() + 5_000L
          while (System.currentTimeMillis() < deadline && File(orphanPath).exists()) {
            delay(25L)
          }
        }
        repo.stopSync()

        assertFalse("Orphaned media file in user directory must be deleted", File(orphanPath).exists())
        assertTrue("Active message attachment must be kept", File(activePath).exists())
        assertTrue("Pending inbound file protected by B01 must be kept", File(pendingPath).exists())
        assertTrue("Other user's media directory must stay untouched", File(otherUserOrphan).exists())

        val conv = db.conversationDao().getConversation(convId)!!
        assertEquals("Still active", conv.lastMessagePreview)
        assertEquals(2_000L, conv.lastMessageAtMs)
        assertEquals(0, conv.unreadCount)

        dbProvider.closeAndWipe(aliceUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        storage.wipeUserMedia(otherUid)
        tmpDir.deleteRecursively()
      }
    }
}
```

## app/src/test/java/com/amka/ubayusuf/data/messaging/ImageCompressionAndStorageTest.kt
```kotlin
package com.amka.ubayusuf.data.messaging

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.crypto.AttachmentCodec
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ImageCompressionAndStorageTest {

  private fun buildNoisyPngBytes(width: Int, height: Int): ByteArray {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(width * height)
    var seed = 0x1234567
    for (i in pixels.indices) {
      seed = seed * 1664525 + 1013904223
      val r = (seed ushr 16) and 0xFF
      val g = (seed ushr 8) and 0xFF
      val b = seed and 0xFF
      pixels[i] = Color.rgb(r, g, b)
    }
    bmp.setPixels(pixels, 0, width, 0, 0, width, height)
    return ByteArrayOutputStream().use { baos ->
      bmp.compress(Bitmap.CompressFormat.PNG, 100, baos)
      bmp.recycle()
      baos.toByteArray()
    }
  }

  @Test
  fun `computeInSampleSize targets max dimension cleanly`() {
    assertEquals(1, ImageAttachmentCompressor.computeInSampleSize(1200, 900, 2048))
    assertEquals(1, ImageAttachmentCompressor.computeInSampleSize(3000, 2000, 2048))
    assertEquals(2, ImageAttachmentCompressor.computeInSampleSize(4096, 3000, 2048))
    assertEquals(4, ImageAttachmentCompressor.computeInSampleSize(8192, 6000, 2048))
  }

  @Test
  fun `large picked image is downscaled to at most 2048px and compressed to JPEG when smaller`() {
    val rawPng = buildNoisyPngBytes(3000, 2000)
    assertTrue("Expected noisy 3000x2000 PNG to be large (> 1 MB)", rawPng.size > 1_000_000)

    val result =
      ImageAttachmentCompressor.compressPickedImageIfBeneficial(
        rawBytes = rawPng,
        originalMimeType = "image/png",
        originalFileName = "family_photo.png",
      )

    assertTrue(result.wasCompressed)
    assertEquals("image/jpeg", result.mimeType)
    assertEquals("family_photo.jpg", result.fileName)
    assertTrue(result.bytes.size < rawPng.size)

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(result.bytes, 0, result.bytes.size, bounds)
    assertTrue(
      "Expected longest side <= 2048, got ${bounds.outWidth}x${bounds.outHeight}",
      maxOf(bounds.outWidth, bounds.outHeight) <= ImageAttachmentCompressor.MAX_DIMENSION_PX,
    )
    assertEquals(2048, maxOf(bounds.outWidth, bounds.outHeight))
  }

  @Test
  fun `keeps original bytes, mimeType, and filename when compressed output is not smaller`() {
    val bmp = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    bmp.setPixel(0, 0, Color.BLACK)
    val tinyPng =
      ByteArrayOutputStream().use { baos ->
        bmp.compress(Bitmap.CompressFormat.PNG, 100, baos)
        bmp.recycle()
        baos.toByteArray()
      }

    val result =
      ImageAttachmentCompressor.compressPickedImageIfBeneficial(
        rawBytes = tinyPng,
        originalMimeType = "image/png",
        originalFileName = "tiny_icon.png",
      )

    assertFalse(result.wasCompressed)
    assertEquals("image/png", result.mimeType)
    assertEquals("tiny_icon.png", result.fileName)
    assertArrayEquals(tinyPng, result.bytes)
  }

  @Test
  fun `documents up to 12MB are never re-encoded and documents above 12MB return TooLarge`() =
    runBlocking<Unit> {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val storage = LocalAttachmentStorage(context)

      // 1. A binary PNG picked as a document (expectImage = false) must keep exact bytes & PNG header
      val rawPng = buildNoisyPngBytes(400, 300)
      val docImageFile = File(context.cacheDir, "diagram_${System.nanoTime()}.png").apply {
        writeBytes(rawPng)
      }
      val docImgOutcome = storage.readFromContentUri(Uri.fromFile(docImageFile), expectImage = false)
      assertTrue(docImgOutcome is AttachmentReadOutcome.Success)
      val loadedImgAsDoc = (docImgOutcome as AttachmentReadOutcome.Success).file
      assertEquals(rawPng.size.toLong(), loadedImgAsDoc.sizeBytes)
      assertArrayEquals(rawPng, loadedImgAsDoc.bytes)
      // Verify PNG magic header (89 50 4E 47) is untouched — never re-encoded to JPEG
      assertEquals(0x89.toByte(), loadedImgAsDoc.bytes[0])
      assertEquals(0x50.toByte(), loadedImgAsDoc.bytes[1])
      docImageFile.delete()

      // 2. Exact 12_000_000-byte document succeeds with exact bytes intact
      val exactLimitBytes = ByteArray(AttachmentCodec.MAX_ATTACHMENT_BYTES.toInt()) { i -> (i and 0xFF).toByte() }
      val exactDocFile = File(context.cacheDir, "report_${System.nanoTime()}.pdf").apply {
        writeBytes(exactLimitBytes)
      }
      val exactOutcome = storage.readFromContentUri(Uri.fromFile(exactDocFile), expectImage = false)
      assertTrue(exactOutcome is AttachmentReadOutcome.Success)
      val loadedDoc = (exactOutcome as AttachmentReadOutcome.Success).file
      assertEquals(AttachmentCodec.MAX_ATTACHMENT_BYTES, loadedDoc.sizeBytes)
      assertArrayEquals(exactLimitBytes, loadedDoc.bytes)
      exactDocFile.delete()

      // 3. 12_000_001-byte document is rejected with TooLarge
      val overLimitBytes = ByteArray(AttachmentCodec.MAX_ATTACHMENT_BYTES.toInt() + 1) { 0x42 }
      val overDocFile = File(context.cacheDir, "oversize_${System.nanoTime()}.pdf").apply {
        writeBytes(overLimitBytes)
      }
      val overOutcome = storage.readFromContentUri(Uri.fromFile(overDocFile), expectImage = false)
      assertEquals(AttachmentReadOutcome.TooLarge, overOutcome)
      overDocFile.delete()
    }

  @Test
  fun `picked image over 12MB raw compresses under 12MB and succeeds`() =
    runBlocking<Unit> {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val storage = LocalAttachmentStorage(context)

      val hugeRawPng = buildNoisyPngBytes(2400, 2000)
      assertTrue("Expected >12MB raw PNG for test, got ${hugeRawPng.size}", hugeRawPng.size > AttachmentCodec.MAX_ATTACHMENT_BYTES)

      val imageFile = File(context.cacheDir, "camera_${System.nanoTime()}.png").apply {
        writeBytes(hugeRawPng)
      }
      val outcome = storage.readFromContentUri(Uri.fromFile(imageFile), expectImage = true)
      assertTrue(outcome is AttachmentReadOutcome.Success)
      val loaded = (outcome as AttachmentReadOutcome.Success).file
      assertEquals("image/jpeg", loaded.mimeType)
      assertTrue(loaded.fileName.endsWith(".jpg"))
      assertTrue(loaded.sizeBytes <= AttachmentCodec.MAX_ATTACHMENT_BYTES)
      imageFile.delete()
    }
}
```

## app/src/test/java/com/amka/ubayusuf/data/update/AppUpdateTest.kt
```kotlin
package com.amka.ubayusuf.data.update

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.BuildConfig
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.shell.MainShellScreen
import com.amka.ubayusuf.ui.shell.SettingsTab
import com.amka.ubayusuf.ui.theme.AmKaTheme
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AppUpdateTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `version comparison treats strictly higher positive remote versionCode as newer`() {
    assertTrue(AppUpdatePolicy.isNewerVersion(remoteVersionCode = 2, installedVersionCode = 1))
    assertTrue(AppUpdatePolicy.isNewerVersion(remoteVersionCode = 10, installedVersionCode = 3))

    assertFalse(AppUpdatePolicy.isNewerVersion(remoteVersionCode = 1, installedVersionCode = 1))
    assertFalse(AppUpdatePolicy.isNewerVersion(remoteVersionCode = 1, installedVersionCode = 2))
    assertFalse(AppUpdatePolicy.isNewerVersion(remoteVersionCode = 0, installedVersionCode = 0))
    assertFalse(AppUpdatePolicy.isNewerVersion(remoteVersionCode = -5, installedVersionCode = 1))
  }

  @Test
  fun `metadata validator enforces https URL, sha256 regex, and positive numeric bounds`() {
    val validSha = "0123456789abcdef".repeat(4)

    val valid =
      AppUpdatePolicy.validateRawFields(
        versionCode = 2L,
        versionName = "1.1.0",
        downloadUrl = "https://github.com/example/amka/releases/download/v1.1.0/amka.apk",
        sha256 = validSha,
        sizeBytes = 12_345_678L,
        changelog = "Fixed sync bug.",
      )
    assertTrue(valid is UpdateMetadataValidationResult.Valid)
    val meta = (valid as UpdateMetadataValidationResult.Valid).metadata
    assertEquals(2, meta.versionCode)
    assertEquals("1.1.0", meta.versionName)
    assertEquals("Fixed sync bug.", meta.changelog)

    val blankChangelog =
      AppUpdatePolicy.validateRawFields(
        versionCode = 3L,
        versionName = "1.2.0",
        downloadUrl = "https://example.com/amka.apk",
        sha256 = validSha,
        sizeBytes = 100L,
        changelog = "   ",
      )
    assertTrue(blankChangelog is UpdateMetadataValidationResult.Valid)
    assertNull((blankChangelog as UpdateMetadataValidationResult.Valid).metadata.changelog)

    // Non-HTTPS URL rejected
    assertTrue(
      AppUpdatePolicy.validateRawFields(
        versionCode = 2L,
        versionName = "1.1.0",
        downloadUrl = "http://example.com/amka.apk",
        sha256 = validSha,
        sizeBytes = 100L,
        changelog = null,
      ) is UpdateMetadataValidationResult.Invalid
    )

    // URL > 500 chars rejected
    assertTrue(
      AppUpdatePolicy.validateRawFields(
        versionCode = 2L,
        versionName = "1.1.0",
        downloadUrl = "https://example.com/" + "a".repeat(500),
        sha256 = validSha,
        sizeBytes = 100L,
        changelog = null,
      ) is UpdateMetadataValidationResult.Invalid
    )

    // Invalid SHA-256 formats (uppercase, wrong length, non-hex) rejected
    for (badSha in listOf(validSha.uppercase(), "abcd", "z".repeat(64), null)) {
      assertTrue(
        AppUpdatePolicy.validateRawFields(
          versionCode = 2L,
          versionName = "1.1.0",
          downloadUrl = "https://example.com/amka.apk",
          sha256 = badSha,
          sizeBytes = 100L,
          changelog = null,
        ) is UpdateMetadataValidationResult.Invalid
      )
    }

    // Invalid versionCode / sizeBytes / blank versionName rejected
    assertTrue(
      AppUpdatePolicy.validateRawFields(
        versionCode = 0L,
        versionName = "1.1.0",
        downloadUrl = "https://example.com/amka.apk",
        sha256 = validSha,
        sizeBytes = 100L,
        changelog = null,
      ) is UpdateMetadataValidationResult.Invalid
    )
    assertTrue(
      AppUpdatePolicy.validateRawFields(
        versionCode = 2L,
        versionName = "1.1.0",
        downloadUrl = "https://example.com/amka.apk",
        sha256 = validSha,
        sizeBytes = 0L,
        changelog = null,
      ) is UpdateMetadataValidationResult.Invalid
    )
    assertTrue(
      AppUpdatePolicy.validateRawFields(
        versionCode = 2L,
        versionName = "   ",
        downloadUrl = "https://example.com/amka.apk",
        sha256 = validSha,
        sizeBytes = 100L,
        changelog = null,
      ) is UpdateMetadataValidationResult.Invalid
    )
  }

  @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
  @Test
  fun `throttle and snooze policy block auto-checks within 24h, allow manual bypass, and persist in app DataStore`() =
    runBlocking {
      val dayMs = AppUpdatePolicy.UPDATE_CHECK_INTERVAL_MS
      val t0 = 1_700_000_000_000L

      // Auto-check throttle
      assertTrue(AppUpdatePolicy.shouldRunCheck(nowMs = t0, lastCheckAtMs = 0L, manual = false))
      assertFalse(AppUpdatePolicy.shouldRunCheck(nowMs = t0 + 3_600_000L, lastCheckAtMs = t0, manual = false))
      assertFalse(AppUpdatePolicy.shouldRunCheck(nowMs = t0 + dayMs - 1L, lastCheckAtMs = t0, manual = false))
      assertTrue(AppUpdatePolicy.shouldRunCheck(nowMs = t0 + dayMs, lastCheckAtMs = t0, manual = false))
      // Manual always bypasses throttle
      assertTrue(AppUpdatePolicy.shouldRunCheck(nowMs = t0 + 1000L, lastCheckAtMs = t0, manual = true))

      // Snooze per versionCode for 24h
      assertTrue(
        AppUpdatePolicy.isVersionSnoozed(
          versionCode = 5,
          snoozedVersionCode = 5,
          snoozedAtMs = t0,
          nowMs = t0 + 60_000L,
        )
      )
      // Newer versionCode bypasses prior snooze
      assertFalse(
        AppUpdatePolicy.isVersionSnoozed(
          versionCode = 6,
          snoozedVersionCode = 5,
          snoozedAtMs = t0,
          nowMs = t0 + 60_000L,
        )
      )
      // Snooze expires after 24h
      assertFalse(
        AppUpdatePolicy.isVersionSnoozed(
          versionCode = 5,
          snoozedVersionCode = 5,
          snoozedAtMs = t0,
          nowMs = t0 + dayMs,
        )
      )

      // Persistence in app-level DataStore survives clearUserSecurityData
      val context = ApplicationProvider.getApplicationContext<Context>()
      val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher())
      val dataStore =
        PreferenceDataStoreFactory.create(
          scope = scope,
          produceFile = { context.filesDir.resolve("update_prefs_${System.nanoTime()}.preferences_pb") },
        )
      val repo = UserPreferencesRepository(dataStore)
      repo.recordUpdateCheck(t0)
      repo.snoozeUpdateVersion(versionCode = 5, timestampMs = t0 + 100L)
      repo.clearUserSecurityData("some_uid")

      val prefs = repo.preferences.first()
      assertEquals(t0, prefs.lastUpdateCheckAtMs)
      assertEquals(5, prefs.snoozedUpdateVersionCode)
      assertEquals(t0 + 100L, prefs.snoozedUpdateAtMs)
    }

  @Test
  fun `sha256 file verifier accepts valid file and deletes file on mismatch`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val dir = File(context.cacheDir, "update_sha_test_${System.nanoTime()}").apply { mkdirs() }
    val payload = "mock-apk-binary-payload-v2".toByteArray()
    val expectedHash = AppUpdatePolicy.sha256Hex(payload)

    val validFile = File(dir, "valid.apk").apply { writeBytes(payload) }
    assertTrue(AppUpdatePolicy.verifyFileSha256OrDelete(validFile, expectedHash))
    assertTrue(validFile.exists())

    val tamperedFile = File(dir, "tampered.apk").apply { writeBytes("corrupted-apk".toByteArray()) }
    assertFalse(AppUpdatePolicy.verifyFileSha256OrDelete(tamperedFile, expectedHash))
    assertFalse(tamperedFile.exists())

    dir.deleteRecursively()
  }

  @Test
  fun `update dialog displays newer version changelog and Later button snoozes it`() {
    val updateMeta =
      AppUpdateMetadata(
        versionCode = BuildConfig.VERSION_CODE + 1,
        versionName = "2.0.0",
        downloadUrl = "https://github.com/example/amka/releases/download/v2.0.0/amka.apk",
        sha256 = "b".repeat(64),
        sizeBytes = 15_728_640L,
        changelog = "• End-to-end encrypted media improvements\n• Faster sync",
      )
    val adminProfile =
      UserProfileDoc(
        uid = "u1",
        firstName = "Uba",
        lastName = "Yusuf",
        username = "ubayusuf",
        status = UserProfileDoc.STATUS_APPROVED,
      )

    var dialogVisible by mutableStateOf(true)
    var snoozedCount = 0

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          MainShellScreen(
            profile = adminProfile,
            isAdmin = false,
            activeDeviceId = "dev_1",
            keyVersion = 1L,
            unackedAlerts = emptyList(),
            isLocalVaultReady = true,
            familyOverviews = emptyList(),
            adminDirectory = emptyList(),
            themeMode = ThemeMode.LIGHT,
            language = AppLanguage.ENGLISH,
            isBusy = false,
            errorMessage = null,
            statusMessage = null,
            onAcknowledgeAlert = {},
            onSelectTheme = {},
            onSelectLanguage = {},
            onUpdatePrivacy = { _, _ -> },
            onAdminUpdateStatus = { _, _ -> },
            onSignOut = {},
            onDeleteAccount = {},
            onClearFeedback = {},
            updateInstallState = AppUpdateInstallState.Available(updateMeta),
            showUpdateDialog = dialogVisible,
            onSnoozeUpdate = {
              snoozedCount++
              dialogVisible = false
            },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("update_dialog_title").assertIsDisplayed()
    composeRule.onNodeWithTag("update_dialog_changelog").assertIsDisplayed()
    composeRule.onNodeWithTag("update_dialog_confirm_button").assertIsDisplayed()

    composeRule.onNodeWithTag("update_dialog_later_button").performClick()
    composeRule.waitForIdle()

    assertEquals(1, snoozedCount)
    composeRule.onNodeWithTag("update_dialog_title").assertDoesNotExist()
  }

  @Test
  fun `SettingsTab renders App Version and triggers Check for Updates`() {
    val profile =
      UserProfileDoc(
        uid = "u1",
        firstName = "Uba",
        lastName = "Yusuf",
        username = "ubayusuf",
        status = UserProfileDoc.STATUS_APPROVED,
      )
    var checkState by mutableStateOf<AppUpdateInstallState>(AppUpdateInstallState.Idle)
    var manualChecks = 0

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          SettingsTab(
            profile = profile,
            isAdmin = false,
            activeDeviceId = "dev_1",
            keyVersion = 1L,
            themeMode = ThemeMode.LIGHT,
            language = AppLanguage.ENGLISH,
            isBusy = false,
            onSelectTheme = {},
            onSelectLanguage = {},
            onUpdatePrivacy = { _, _ -> },
            onSignOut = {},
            onDeleteAccount = {},
            updateInstallState = checkState,
            onCheckForUpdates = {
              manualChecks++
              checkState = AppUpdateInstallState.UpToDate
            },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_app_update_card").performScrollTo().assertIsDisplayed()
    composeRule
      .onNodeWithTag("settings_app_version_text")
      .assertTextContains("${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")

    composeRule.onNodeWithTag("settings_check_updates_button").performScrollTo().performClick()
    composeRule.waitForIdle()

    assertEquals(1, manualChecks)
    composeRule.onNodeWithTag("settings_update_status_text").assertIsDisplayed()
    composeRule.onNodeWithText("You are on the latest version.").assertIsDisplayed()
  }
}
```

## app/src/test/java/com/amka/ubayusuf/ui/AmKaAttachmentUiRobolectricTest.kt
```kotlin
package com.amka.ubayusuf.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.ui.chat.ConversationScreen
import com.amka.ubayusuf.ui.chat.PendingAttachmentPreview
import com.amka.ubayusuf.ui.theme.AmKaTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AmKaAttachmentUiRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `attachment button offers Image and Document, displays selected preview card, and sends or removes cleanly`() {
    var pendingAttachment by mutableStateOf<PendingAttachmentPreview?>(null)
    var clearCount = 0
    var sentCaption: String? = null
    var activeLanguage by mutableStateOf(AppLanguage.ENGLISH)

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = activeLanguage) { locale ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = locale.isArabic) {
          ConversationScreen(
            selfUid = "alice",
            peerName = "Amina",
            conversation =
              ConversationEntity(
                conversationId = "alice_bob",
                peerUid = "bob",
                peerNameSnapshot = "Amina",
              ),
            messages = emptyList(),
            safetyNumberInfo = null,
            isBusy = false,
            errorMessage = null,
            onBack = {},
            onSendMessage = { sentCaption = it },
            onSelectExpiryMs = {},
            onOpenSafetyDialog = {},
            onAcceptOrVerifyIdentity = {},
            onClearFeedback = {},
            pendingAttachment = pendingAttachment,
            onClearPendingAttachment = {
              clearCount++
              pendingAttachment = null
            },
          )
        }
      }
    }

    composeRule.waitForIdle()
    // 1. Attachment icon is visible next to composer and opens Image / Document menu
    composeRule.onNodeWithTag("attach_file_button").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("attachment_picker_menu").assertIsDisplayed()
    composeRule.onNodeWithTag("attach_option_image").assertIsDisplayed()
    composeRule.onNodeWithText("Image").assertIsDisplayed()
    composeRule.onNodeWithTag("attach_option_document").assertIsDisplayed()
    composeRule.onNodeWithText("Document").assertIsDisplayed()

    // Dismiss menu by toggling Arabic and verify Arabic labels in menu too
    activeLanguage = AppLanguage.ARABIC
    composeRule.waitForIdle()
    composeRule.onNodeWithText("صورة").assertIsDisplayed()
    composeRule.onNodeWithText("مستند").assertIsDisplayed()

    // Switch back to English and simulate selecting a fake document
    activeLanguage = AppLanguage.ENGLISH
    pendingAttachment =
      PendingAttachmentPreview(
        fileName = "family_itinerary.pdf",
        mimeType = "application/pdf",
        sizeBytes = 1_572_864L, // 1.50 MB
        isImage = false,
      )
    composeRule.waitForIdle()

    // 2. Preview card displays file name, formatted size, and enables Send button
    composeRule.onNodeWithTag("attachment_preview_card").assertIsDisplayed()
    composeRule.onNodeWithText("family_itinerary.pdf").assertIsDisplayed()
    composeRule.onNodeWithText("1.50 MB").assertIsDisplayed()
    composeRule.onNodeWithTag("send_message_button").assertIsEnabled()

    // 3. Remove button clears preview cleanly
    composeRule.onNodeWithTag("attachment_preview_remove").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    assertEquals(1, clearCount)
    composeRule.onNodeWithTag("attachment_preview_card").assertDoesNotExist()

    // 4. Selecting fake image shows preview and tapping Send invokes onSendMessage even with blank draft
    pendingAttachment =
      PendingAttachmentPreview(
        fileName = "eid_photo.jpg",
        mimeType = "image/jpeg",
        sizeBytes = 640_000L,
        isImage = true,
      )
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("attachment_preview_card").assertIsDisplayed()
    composeRule.onNodeWithText("eid_photo.jpg").assertIsDisplayed()
    composeRule.onNodeWithTag("send_message_button").performClick()
    composeRule.waitForIdle()
    assertEquals("", sentCaption)
  }

  @Test
  fun `conversation bubbles render image preview and clickable document card`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val tmpDir = File(context.filesDir, "test_media").apply { mkdirs() }
    val fakeDoc = File(tmpDir, "passport_scan.pdf").apply { writeBytes(ByteArray(2048) { 42 }) }
    val fakeImg = File(tmpDir, "family_pic.png").apply { writeBytes(byteArrayOf(1, 2, 3, 4)) }

    var openedPath: String? = null
    var openedMime: String? = null

    try {
      val docMsg =
        MessageEntity(
          messageId = "msg_doc",
          conversationId = "alice_bob",
          senderUid = "bob",
          recipientUid = "alice",
          bodyText = "Here is the PDF",
          mediaType = "application/pdf",
          localMediaPath = fakeDoc.absolutePath,
          deliveryStatus = MessageEntity.STATUS_DELIVERED,
          sentAtMs = 1_700_000_000_000L,
          expiresAtMs = 1_800_000_000_000L,
        )
      val imgMsg =
        MessageEntity(
          messageId = "msg_img",
          conversationId = "alice_bob",
          senderUid = "alice",
          recipientUid = "bob",
          bodyText = "",
          mediaType = "image/png",
          localMediaPath = fakeImg.absolutePath,
          deliveryStatus = MessageEntity.STATUS_READ,
          sentAtMs = 1_700_000_010_000L,
          expiresAtMs = 1_800_000_000_000L,
        )

      composeRule.setContent {
        LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
          AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
            ConversationScreen(
              selfUid = "alice",
              peerName = "Amina",
              conversation =
                ConversationEntity(
                  conversationId = "alice_bob",
                  peerUid = "bob",
                  peerNameSnapshot = "Amina",
                ),
              messages = listOf(docMsg, imgMsg),
              safetyNumberInfo = null,
              isBusy = false,
              errorMessage = null,
              onBack = {},
              onSendMessage = {},
              onSelectExpiryMs = {},
              onOpenSafetyDialog = {},
              onAcceptOrVerifyIdentity = {},
              onClearFeedback = {},
              onOpenDocument = { path, mime ->
                openedPath = path
                openedMime = mime
              },
            )
          }
        }
      }

      composeRule.waitForIdle()
      composeRule.onNodeWithTag("message_document_msg_doc").assertIsDisplayed().performClick()
      assertEquals(fakeDoc.absolutePath, openedPath)
      assertEquals("application/pdf", openedMime)
      composeRule.onNodeWithText("passport_scan.pdf").assertIsDisplayed()
      composeRule.onNodeWithText("Here is the PDF").assertIsDisplayed()
      assertTrue(fakeImg.exists())
      composeRule.onNodeWithTag("message_image_msg_img").assertIsDisplayed()
    } finally {
      tmpDir.deleteRecursively()
    }
  }
}
```

## app/src/test/java/com/amka/ubayusuf/ui/AmKaAvatarAndThemeRobolectricTest.kt
```kotlin
package com.amka.ubayusuf.ui

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import coil.Coil
import coil.ImageLoader
import coil.decode.DataSource
import coil.intercept.Interceptor
import coil.request.ErrorResult
import coil.request.SuccessResult
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.auth.AuthScreen
import com.amka.ubayusuf.ui.components.AmKaAvatar
import com.amka.ubayusuf.ui.components.resolveAvatarColorPair
import com.amka.ubayusuf.ui.components.resolveAvatarInitial
import com.amka.ubayusuf.ui.gate.GateScreenKind
import com.amka.ubayusuf.ui.gate.GateStatusScreen
import com.amka.ubayusuf.ui.shell.SettingsTab
import com.amka.ubayusuf.ui.theme.AmKaTheme
import com.amka.ubayusuf.ui.theme.CairoFontFamily
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AmKaAvatarAndThemeRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @After
  fun tearDown() {
    Coil.reset()
  }

  @Test
  fun `MaterialTheme typography inside AmKaTheme resolves Cairo for both Arabic and English`() {
    var arabicTypo: Typography? = null
    var englishTypo: Typography? = null

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) {
        AmKaTheme(themeMode = ThemeMode.LIGHT) {
          arabicTypo = MaterialTheme.typography
        }
      }
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT) {
          englishTypo = MaterialTheme.typography
        }
      }
    }

    composeRule.waitForIdle()
    val ar = requireNotNull(arabicTypo)
    val en = requireNotNull(englishTypo)
    assertEquals(CairoFontFamily, ar.headlineLarge.fontFamily)
    assertEquals(CairoFontFamily, ar.titleLarge.fontFamily)
    assertEquals(CairoFontFamily, ar.bodyLarge.fontFamily)
    assertEquals(CairoFontFamily, ar.labelLarge.fontFamily)

    assertEquals(CairoFontFamily, en.headlineLarge.fontFamily)
    assertEquals(CairoFontFamily, en.titleLarge.fontFamily)
    assertEquals(CairoFontFamily, en.bodyLarge.fontFamily)
    assertEquals(CairoFontFamily, en.labelLarge.fontFamily)
  }

  @Test
  fun `non-conversation screens render with theme typography across Arabic RTL and English LTR`() {
    var activeScreen by mutableStateOf("auth")
    var authDirection: LayoutDirection? = null
    var authBodyFont: Any? = null
    var settingsDirection: LayoutDirection? = null
    var settingsBodyFont: Any? = null
    var gateDirection: LayoutDirection? = null
    var gateBodyFont: Any? = null

    val sampleProfile =
      UserProfileDoc(
        uid = "member_99",
        firstName = "سارة",
        lastName = "يوسف",
        photoUrl = null,
        status = UserProfileDoc.STATUS_APPROVED,
      )

    composeRule.setContent {
      when (activeScreen) {
        "auth" -> {
          LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) {
            AmKaTheme(themeMode = ThemeMode.DARK) {
              authDirection = LocalLayoutDirection.current
              authBodyFont = MaterialTheme.typography.bodyLarge.fontFamily
              AuthScreen(
                isFirebaseConfigured = true,
                isBusy = false,
                errorMessage = null,
                statusMessage = null,
                currentTheme = ThemeMode.DARK,
                currentLanguage = AppLanguage.ARABIC,
                onSelectTheme = {},
                onSelectLanguage = {},
                onSignInEmail = { _, _ -> },
                onRegisterEmail = { _, _, _, _, _, _ -> },
                onSignInGoogle = {},
                onForgotPassword = {},
                onClearFeedback = {},
              )
            }
          }
        }
        "settings" -> {
          LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
            AmKaTheme(themeMode = ThemeMode.LIGHT) {
              settingsDirection = LocalLayoutDirection.current
              settingsBodyFont = MaterialTheme.typography.bodyLarge.fontFamily
              SettingsTab(
                profile = sampleProfile,
                isAdmin = false,
                activeDeviceId = "dev_1",
                keyVersion = 3L,
                themeMode = ThemeMode.LIGHT,
                language = AppLanguage.ENGLISH,
                isBusy = false,
                onSelectTheme = {},
                onSelectLanguage = {},
                onUpdatePrivacy = { _, _ -> },
                onSignOut = {},
                onDeleteAccount = {},
              )
            }
          }
        }
        else -> {
          LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) {
            AmKaTheme(themeMode = ThemeMode.LIGHT) {
              gateDirection = LocalLayoutDirection.current
              gateBodyFont = MaterialTheme.typography.bodyLarge.fontFamily
              GateStatusScreen(
                kind = GateScreenKind.PENDING,
                memberName = sampleProfile.fullName,
                onSignOut = {},
                uid = sampleProfile.uid,
                firstName = sampleProfile.firstName,
                photoUrl = sampleProfile.photoUrl,
              )
            }
          }
        }
      }
    }

    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, authDirection)
    assertEquals(CairoFontFamily, authBodyFont)
    composeRule.onNodeWithTag("auth_submit_button").performScrollTo().assertIsDisplayed()

    activeScreen = "settings"
    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Ltr, settingsDirection)
    assertEquals(CairoFontFamily, settingsBodyFont)
    composeRule.onNodeWithTag("settings_user_avatar").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("amka_avatar_fallback").assertIsDisplayed()

    activeScreen = "gate"
    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, gateDirection)
    assertEquals(CairoFontFamily, gateBodyFont)
    composeRule.onNodeWithTag("gate_member_avatar").assertIsDisplayed()
    composeRule.onNodeWithTag("amka_avatar_fallback").assertIsDisplayed()
  }

  @Test
  fun `AmKaAvatar shows deterministic first-letter fallback when photoUrl is null and renders image when photoUrl succeeds`() {
    assertEquals("A", resolveAvatarInitial(firstName = "amina", displayName = "Zayd Karim"))
    assertEquals("Z", resolveAvatarInitial(firstName = "", displayName = "zayd Karim"))
    assertEquals("?", resolveAvatarInitial(firstName = "  ", displayName = ""))
    assertEquals("س", resolveAvatarInitial(firstName = "سارة", displayName = null))

    val light1 = resolveAvatarColorPair(uid = "uid_alpha", isDarkTheme = false)
    val light2 = resolveAvatarColorPair(uid = "uid_alpha", isDarkTheme = false)
    val dark = resolveAvatarColorPair(uid = "uid_alpha", isDarkTheme = true)
    assertEquals(light1, light2)
    assertNotEquals(light1.container, dark.container)

    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val testLoader =
      ImageLoader.Builder(context)
        .components {
          add(
            Interceptor { chain ->
              val data = chain.request.data.toString()
              if (data.contains("valid-avatar.png")) {
                SuccessResult(
                  drawable = ColorDrawable(Color.rgb(22, 107, 100)),
                  request = chain.request,
                  dataSource = DataSource.MEMORY,
                )
              } else {
                ErrorResult(
                  drawable = null,
                  request = chain.request,
                  throwable = IllegalStateException("Simulated image failure"),
                )
              }
            }
          )
        }
        .build()
    Coil.setImageLoader(testLoader)

    var activePhotoUrl by mutableStateOf<String?>(null)
    var activeFirstName by mutableStateOf<String?>("Layla")
    var activeTheme by mutableStateOf(ThemeMode.LIGHT)

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = activeTheme) {
          AmKaAvatar(
            uid = "uid_alpha",
            displayName = "Layla Karim",
            firstName = activeFirstName,
            photoUrl = activePhotoUrl,
            size = 48.dp,
          )
        }
      }
    }

    // 1. Null photoUrl renders deterministic circular initial fallback
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("amka_avatar_fallback").assertIsDisplayed()
    composeRule.onNodeWithText("L").assertIsDisplayed()

    // 2. Valid photoUrl renders circular loaded image via Coil ImageLoader
    activePhotoUrl = "https://example.com/valid-avatar.png"
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithTag("amka_avatar_image").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("amka_avatar_image").assertIsDisplayed()
    assertTrue(composeRule.onAllNodesWithTag("amka_avatar_fallback").fetchSemanticsNodes().isEmpty())

    // 3. Failing photoUrl falls back gracefully to displayName initial in Dark theme
    activeTheme = ThemeMode.DARK
    activeFirstName = null
    activePhotoUrl = "https://example.com/broken-avatar.png"
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithTag("amka_avatar_fallback").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("amka_avatar_fallback").assertIsDisplayed()
    composeRule.onNodeWithText("L").assertIsDisplayed()
  }

  @Test
  fun `runtime language toggle preserves CairoFontFamily while switching RTL and LTR across screens`() {
    var activeLanguage by mutableStateOf(AppLanguage.ARABIC)
    var convFont: Any? = null
    var chatsFont: Any? = null
    var settingsFont: Any? = null
    var gateFont: Any? = null
    var activeDirection: LayoutDirection? = null
    var activeConfigLang: String? = null

    val sampleProfile =
      UserProfileDoc(
        uid = "member_toggle",
        firstName = "Amina",
        lastName = "Karim",
        photoUrl = null,
        status = UserProfileDoc.STATUS_APPROVED,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = activeLanguage) { localeState ->
        AmKaTheme(
          themeMode = ThemeMode.LIGHT,
          isArabic = localeState.isArabic,
        ) {
          activeDirection = LocalLayoutDirection.current
          activeConfigLang = androidx.compose.ui.platform.LocalConfiguration.current.locales.get(0)?.language

          androidx.compose.foundation.layout.Column {
            convFont = MaterialTheme.typography.bodyLarge.fontFamily
            com.amka.ubayusuf.ui.chat.ConversationScreen(
              selfUid = "alice",
              peerName = "Amina",
              conversation = null,
              messages = emptyList(),
              safetyNumberInfo = null,
              isBusy = false,
              errorMessage = null,
              onBack = {},
              onSendMessage = {},
              onSelectExpiryMs = {},
              onOpenSafetyDialog = {},
              onAcceptOrVerifyIdentity = {},
              onClearFeedback = {},
              modifier = androidx.compose.ui.Modifier.weight(1f),
            )
            chatsFont = MaterialTheme.typography.bodyLarge.fontFamily
            com.amka.ubayusuf.ui.chat.ChatsTab(
              isLocalVaultReady = true,
              conversations = emptyList(),
              familyOverviews = emptyList(),
              onOpenChatWithMember = { _, _ -> },
              modifier = androidx.compose.ui.Modifier.weight(1f),
            )
            settingsFont = MaterialTheme.typography.bodyLarge.fontFamily
            SettingsTab(
              profile = sampleProfile,
              isAdmin = false,
              activeDeviceId = "dev_1",
              keyVersion = 1L,
              themeMode = ThemeMode.LIGHT,
              language = activeLanguage,
              isBusy = false,
              onSelectTheme = {},
              onSelectLanguage = {},
              onUpdatePrivacy = { _, _ -> },
              onSignOut = {},
              onDeleteAccount = {},
              modifier = androidx.compose.ui.Modifier.weight(1f),
            )
            gateFont = MaterialTheme.typography.bodyLarge.fontFamily
            GateStatusScreen(
              kind = GateScreenKind.PENDING,
              memberName = sampleProfile.fullName,
              onSignOut = {},
              uid = sampleProfile.uid,
              firstName = sampleProfile.firstName,
              photoUrl = sampleProfile.photoUrl,
              modifier = androidx.compose.ui.Modifier.weight(1f),
            )
          }
        }
      }
    }

    // 1. Starts in Arabic -> all four screens resolve CairoFontFamily, RTL, locale "ar"
    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, activeDirection)
    assertEquals("ar", activeConfigLang)
    assertEquals(CairoFontFamily, convFont)
    assertEquals(CairoFontFamily, chatsFont)
    assertEquals(CairoFontFamily, settingsFont)
    assertEquals(CairoFontFamily, gateFont)

    // 2. Switch at runtime to English -> all four screens keep CairoFontFamily with LTR, locale "en"
    activeLanguage = AppLanguage.ENGLISH
    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Ltr, activeDirection)
    assertEquals("en", activeConfigLang)
    assertEquals(CairoFontFamily, convFont)
    assertEquals(CairoFontFamily, chatsFont)
    assertEquals(CairoFontFamily, settingsFont)
    assertEquals(CairoFontFamily, gateFont)

    // 3. Switch back to Arabic -> all four screens resolve CairoFontFamily again
    activeLanguage = AppLanguage.ARABIC
    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, activeDirection)
    assertEquals("ar", activeConfigLang)
    assertEquals(CairoFontFamily, convFont)
    assertEquals(CairoFontFamily, chatsFont)
    assertEquals(CairoFontFamily, settingsFont)
    assertEquals(CairoFontFamily, gateFont)
  }

  @Test
  fun `MainShellScreen NavHost tabs top bar bottom bar and dialogs keep CairoFontFamily across Arabic and English at runtime`() {
    var activeLanguage by mutableStateOf(AppLanguage.ARABIC)
    val adminProfile =
      UserProfileDoc(
        uid = "admin_toggle",
        firstName = "Karim",
        lastName = "Family",
        status = UserProfileDoc.STATUS_APPROVED,
      )
    val peerOverview =
      com.amka.ubayusuf.data.remote.FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_1",
            firstName = "Amina",
            lastName = "Karim",
            status = UserProfileDoc.STATUS_APPROVED,
          ),
        isOnline = true,
      )

    var shellBodyFont: Any? = null
    var shellLabelFont: Any? = null
    var shellLayoutDir: LayoutDirection? = null

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = activeLanguage) { localeState ->
        AmKaTheme(
          themeMode = ThemeMode.LIGHT,
          isArabic = localeState.isArabic,
        ) {
          shellLayoutDir = LocalLayoutDirection.current
          shellBodyFont = MaterialTheme.typography.bodyLarge.fontFamily
          shellLabelFont = MaterialTheme.typography.labelLarge.fontFamily
          com.amka.ubayusuf.ui.shell.MainShellScreen(
            profile = adminProfile,
            isAdmin = true,
            activeDeviceId = "dev_1",
            keyVersion = 1L,
            unackedAlerts = emptyList(),
            isLocalVaultReady = true,
            familyOverviews = listOf(peerOverview),
            adminDirectory = listOf(adminProfile, peerOverview.profile),
            themeMode = ThemeMode.LIGHT,
            language = activeLanguage,
            isBusy = false,
            errorMessage = null,
            statusMessage = null,
            onAcknowledgeAlert = {},
            onSelectTheme = {},
            onSelectLanguage = { activeLanguage = it },
            onUpdatePrivacy = { _, _ -> },
            onAdminUpdateStatus = { _, _ -> },
            onSignOut = {},
            onDeleteAccount = {},
            onClearFeedback = {},
          )
        }
      }
    }

    fun renderedFontFamiliesForText(text: String): List<Any?> {
      val nodes = composeRule.onAllNodesWithText(text).fetchSemanticsNodes()
      return nodes.map { node ->
        val action = node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action
        val results = mutableListOf<TextLayoutResult>()
        action?.invoke(results)
        results.firstOrNull()?.layoutInput?.style?.fontFamily
      }
    }

    // Start in Arabic: TopBar/BottomBar/ChatsTab use Arabic strings + Cairo
    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, shellLayoutDir)
    assertEquals(CairoFontFamily, shellBodyFont)
    assertEquals(CairoFontFamily, shellLabelFont)
    composeRule.onNodeWithText("المحادثات").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_family").assertDoesNotExist()
    composeRule.onNodeWithTag("vault_ready_chip").assertDoesNotExist()
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("AmKa"))
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("المحادثات"))
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("لا توجد محادثات بعد"))

    // Navigate to Settings while in Arabic
    composeRule.onNodeWithTag("nav_settings").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    val arSettingsFonts = renderedFontFamiliesForText("الإعدادات")
    assertEquals(2, arSettingsFonts.size)
    assertTrue(arSettingsFonts.all { it == CairoFontFamily })

    // Click English segmented button inside SettingsTab at runtime
    composeRule.onNodeWithTag("settings_lang_english").performScrollTo().assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    assertEquals(AppLanguage.ENGLISH, activeLanguage)
    assertEquals(LayoutDirection.Ltr, shellLayoutDir)
    assertEquals(CairoFontFamily, shellBodyFont)
    assertEquals(CairoFontFamily, shellLabelFont)
    val enSettingsFonts = renderedFontFamiliesForText("Settings")
    assertEquals(2, enSettingsFonts.size)
    assertTrue("Expected Cairo in Settings after switch, got $enSettingsFonts", enSettingsFonts.all { it == CairoFontFamily })
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("AmKa"))
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("Chats"))

    // Visit Admin & Chats tabs in English via NavHost (saveState/restoreState) and test New Chat sheet
    composeRule.onNodeWithTag("nav_admin").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Family Membership Gate").assertIsDisplayed()
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("Family Membership Gate"))

    composeRule.onNodeWithTag("nav_chats").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("vault_ready_chip").assertDoesNotExist()
    composeRule.onNodeWithText("No conversations yet").assertIsDisplayed()
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("No conversations yet"))

    // Switch back to Arabic via SettingsTab
    composeRule.onNodeWithTag("nav_settings").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_lang_arabic").performScrollTo().performClick()
    composeRule.waitForIdle()
    assertEquals(AppLanguage.ARABIC, activeLanguage)
    assertEquals(LayoutDirection.Rtl, shellLayoutDir)
    assertEquals(CairoFontFamily, shellBodyFont)
    assertEquals(CairoFontFamily, shellLabelFont)
    val arSettingsBackFonts = renderedFontFamiliesForText("الإعدادات")
    assertEquals(2, arSettingsBackFonts.size)
    assertTrue(arSettingsBackFonts.all { it == CairoFontFamily })
  }

  @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
  @Test
  @Config(sdk = [36], qualifiers = "ar-w412dp-h915dp-xxhdpi")
  fun `AlertDialog and UserPreferencesRepository keep CairoFontFamily when switching to English under Arabic device locale`() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val dataStoreFile = context.filesDir.resolve("test_lang_prefs_${System.nanoTime()}.preferences_pb")
    val testDispatcher = kotlinx.coroutines.test.UnconfinedTestDispatcher()
    val dataStoreScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + testDispatcher)
    val dataStore =
      androidx.datastore.preferences.core.PreferenceDataStoreFactory.create(
        scope = dataStoreScope,
        produceFile = { dataStoreFile },
      )
    val repo = com.amka.ubayusuf.core.preferences.UserPreferencesRepository(dataStore)

    val memberProfile =
      UserProfileDoc(
        uid = "member_dialog_test",
        firstName = "Amina",
        lastName = "Karim",
        status = UserProfileDoc.STATUS_APPROVED,
      )

    var resolvedIsRtl: Boolean? = null
    var resolvedConfigLang: String? = null
    var resolvedThemeFont: Any? = null
    var observedLanguage: AppLanguage? = null
    var clickCount = 0

    composeRule.setContent {
      val composeScope = androidx.compose.runtime.rememberCoroutineScope()
      val prefs by
        repo.preferences.collectAsState(
          initial = com.amka.ubayusuf.core.preferences.UserPreferences(),
        )
      observedLanguage = prefs.language
      LocalizedLayoutProvider(appLanguage = prefs.language) { localeState ->
        AmKaTheme(themeMode = prefs.themeMode, isArabic = localeState.isArabic) {
          resolvedIsRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
          resolvedConfigLang =
            androidx.compose.ui.platform.LocalConfiguration.current.locales.get(0)?.language
          resolvedThemeFont = MaterialTheme.typography.bodyLarge.fontFamily
          SettingsTab(
            profile = memberProfile,
            isAdmin = false,
            activeDeviceId = "dev_1",
            keyVersion = 1L,
            themeMode = prefs.themeMode,
            language = prefs.language,
            isBusy = false,
            onSelectTheme = {},
            onSelectLanguage = { lang ->
              clickCount++
              composeScope.launch { repo.setLanguage(lang) }
            },
            onUpdatePrivacy = { _, _ -> },
            onSignOut = {},
            onDeleteAccount = {},
          )
        }
      }
    }

    fun renderedFontFamiliesForText(text: String): List<Any?> {
      val nodes = composeRule.onAllNodesWithText(text).fetchSemanticsNodes()
      return nodes.map { node ->
        val action = node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action
        val results = mutableListOf<TextLayoutResult>()
        action?.invoke(results)
        results.firstOrNull()?.layoutInput?.style?.fontFamily
      }
    }

    // 1. Starts in AppLanguage.SYSTEM on Arabic device -> Arabic RTL + Cairo
    composeRule.waitForIdle()
    assertEquals(true, resolvedIsRtl)
    assertEquals("ar", resolvedConfigLang)
    assertEquals(CairoFontFamily, resolvedThemeFont)
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("الإعدادات"))

    // 2. Switch via DataStore to AppLanguage.ENGLISH at runtime -> LTR + Cairo, even on Arabic OS
    composeRule.onNodeWithTag("settings_lang_english").performScrollTo().performClick()
    try {
      composeRule.waitUntil(timeoutMillis = 5_000L) {
        resolvedIsRtl == false && resolvedConfigLang == "en"
      }
    } catch (t: Throwable) {
      throw AssertionError(
        "Timed out: clickCount=$clickCount observedLanguage=$observedLanguage resolvedIsRtl=$resolvedIsRtl resolvedConfigLang=$resolvedConfigLang resolvedThemeFont=$resolvedThemeFont",
        t,
      )
    }
    composeRule.waitForIdle()
    assertEquals(CairoFontFamily, resolvedThemeFont)
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("Settings"))

    // 3. Open Delete Account AlertDialog in English -> dialog title/body/buttons must use Cairo
    composeRule.onNodeWithTag("settings_delete_account_button").performScrollTo().performClick()
    composeRule.waitForIdle()
    val confirmNode = composeRule.onNodeWithTag("settings_confirm_delete_button").assertIsDisplayed().fetchSemanticsNode()
    val confirmTexts = confirmNode.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)
    val confirmLayoutResults = mutableListOf<TextLayoutResult>()
    confirmNode.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(confirmLayoutResults)
    val confirmFont = confirmLayoutResults.firstOrNull()?.layoutInput?.style?.fontFamily
    val arDialogNodes = composeRule.onAllNodesWithText("حذف الحساب نهائياً؟").fetchSemanticsNodes().size
    val enDialogNodes = composeRule.onAllNodesWithText("Permanently Delete Account?").fetchSemanticsNodes().size
    assertEquals(
      "Dialog texts mismatch! confirmTexts=$confirmTexts confirmFont=$confirmFont arDialogNodes=$arDialogNodes enDialogNodes=$enDialogNodes",
      1,
      enDialogNodes,
    )
    assertEquals(CairoFontFamily, confirmFont)
    assertEquals(
      listOf<Any?>(CairoFontFamily),
      renderedFontFamiliesForText("Permanently Delete Account?"),
    )
    assertEquals(
      listOf<Any?>(CairoFontFamily),
      renderedFontFamiliesForText("Delete Permanently"),
    )
  }
}
```

## app/src/test/java/com/amka/ubayusuf/ui/AmKaChatUiRobolectricTest.kt
```kotlin
package com.amka.ubayusuf.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.messaging.SafetyNumberInfo
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.chat.ChatsTab
import com.amka.ubayusuf.ui.chat.ConversationScreen
import androidx.compose.ui.unit.sp
import com.amka.ubayusuf.ui.theme.AmKaTheme
import com.amka.ubayusuf.ui.theme.CairoFontFamily
import com.amka.ubayusuf.ui.theme.amkaTypography
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AmKaChatUiRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `typography uses Cairo for both Arabic and English with zero letterSpacing across all 15 M3 styles`() {
    val arabicTypo = amkaTypography(isArabic = true)
    val arabicStyles =
      listOf(
        arabicTypo.displayLarge,
        arabicTypo.displayMedium,
        arabicTypo.displaySmall,
        arabicTypo.headlineLarge,
        arabicTypo.headlineMedium,
        arabicTypo.headlineSmall,
        arabicTypo.titleLarge,
        arabicTypo.titleMedium,
        arabicTypo.titleSmall,
        arabicTypo.bodyLarge,
        arabicTypo.bodyMedium,
        arabicTypo.bodySmall,
        arabicTypo.labelLarge,
        arabicTypo.labelMedium,
        arabicTypo.labelSmall,
      )
    arabicStyles.forEach { style ->
      assertEquals(CairoFontFamily, style.fontFamily)
      assertEquals(0.sp, style.letterSpacing)
    }

    val englishTypo = amkaTypography(isArabic = false)
    val englishStyles =
      listOf(
        englishTypo.displayLarge,
        englishTypo.displayMedium,
        englishTypo.displaySmall,
        englishTypo.headlineLarge,
        englishTypo.headlineMedium,
        englishTypo.headlineSmall,
        englishTypo.titleLarge,
        englishTypo.titleMedium,
        englishTypo.titleSmall,
        englishTypo.bodyLarge,
        englishTypo.bodyMedium,
        englishTypo.bodySmall,
        englishTypo.labelLarge,
        englishTypo.labelMedium,
        englishTypo.labelSmall,
      )
    englishStyles.forEach { style ->
      assertEquals(CairoFontFamily, style.fontFamily)
      assertEquals(0.sp, style.letterSpacing)
    }
  }

  @Test
  fun `chats tab hides vault ready banner, opens add-contact sheet from FAB, and displays conversation and added-contact rows`() {
    var openedUid: String? = null
    var lookedUpQuery: String? = null
    var confirmedUid: String? = null
    var lookupState by androidx.compose.runtime.mutableStateOf<ContactLookupUiState>(ContactLookupUiState.Idle)

    val peer =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_1",
            firstName = "Amina",
            lastName = "Karim",
            username = "amina_k",
            status = UserProfileDoc.STATUS_APPROVED,
          ),
        isOnline = true,
      )
    val addedContact =
      com.amka.ubayusuf.core.preferences.LocalContact(
        uid = "peer_2",
        username = "tariq_u",
        firstName = "Tariq",
        lastName = "Uba",
        addedAtMs = 1_700_000_000_000L,
      )
    val conv =
      ConversationEntity(
        conversationId = "alice_peer_1",
        peerUid = "peer_1",
        peerNameSnapshot = "Amina Karim",
        lastMessagePreview = "Dinner at 7?",
        lastMessageAtMs = 1_700_000_000_000L,
        unreadCount = 2,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          ChatsTab(
            isLocalVaultReady = true,
            conversations = listOf(conv),
            familyOverviews = listOf(peer),
            onOpenChatWithMember = { uid, _ -> openedUid = uid },
            ownUsername = "karim_y",
            localContacts = listOf(addedContact),
            contactLookupState = lookupState,
            onLookupContactByUsername = { query ->
              lookedUpQuery = query
              lookupState =
                ContactLookupUiState.Found(
                  UserProfileDoc(
                    uid = "peer_3",
                    firstName = "Layla",
                    lastName = "Noor",
                    username = "layla_n",
                    status = UserProfileDoc.STATUS_APPROVED,
                  )
                )
            },
            onConfirmAddContact = { profile -> confirmedUid = profile.uid },
            onClearContactLookup = { lookupState = ContactLookupUiState.Idle },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("vault_ready_chip").assertDoesNotExist()
    composeRule.onNodeWithText("Local Encrypted Vault Ready").assertDoesNotExist()
    composeRule.onNodeWithTag("vault_error_banner").assertDoesNotExist()

    // Tap active conversation row and locally added contact row
    composeRule.onNodeWithTag("conversation_row_peer_1").assertIsDisplayed().performClick()
    assertEquals("peer_1", openedUid)

    composeRule.onNodeWithTag("added_contact_row_peer_2").assertIsDisplayed().performClick()
    assertEquals("peer_2", openedUid)

    // Tap + FAB to open add-contact-by-username sheet (old member directory sheet must not exist)
    composeRule.onNodeWithTag("chats_new_chat_fab").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("new_chat_member_sheet").assertDoesNotExist()
    composeRule.onNodeWithTag("new_chat_member_list").assertDoesNotExist()
    composeRule.onNodeWithTag("add_contact_sheet").assertIsDisplayed()

    composeRule.onNodeWithTag("add_contact_username_input").performTextInput("layla_n")
    composeRule.onNodeWithTag("add_contact_search_button").performClick()
    composeRule.waitForIdle()
    assertEquals("layla_n", lookedUpQuery)
    composeRule.onNodeWithTag("add_contact_result_card").assertIsDisplayed()
    composeRule.onNodeWithText("@layla_n").assertIsDisplayed()
    composeRule.onNodeWithTag("add_contact_confirm_button").performClick()
    composeRule.waitForIdle()
    assertEquals("peer_3", confirmedUid)
  }

  @Test
  fun `chats tab displays vault error banner only when local vault fails to open`() {
    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          ChatsTab(
            isLocalVaultReady = false,
            conversations = emptyList(),
            familyOverviews = emptyList(),
            onOpenChatWithMember = { _, _ -> },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("vault_ready_chip").assertDoesNotExist()
    composeRule.onNodeWithTag("vault_error_banner").assertIsDisplayed()
    composeRule.onNodeWithText("Local Encrypted Vault Ready").assertDoesNotExist()
  }

  @Test
  fun `conversation screen renders RTL Arabic composer safety dialog and identity warning`() {
    var capturedDirection: LayoutDirection? = null
    var sentMessage: String? = null
    var acceptedKey = false
    val msg =
      MessageEntity(
        messageId = "msg_1",
        conversationId = "c1",
        senderUid = "alice",
        recipientUid = "bob",
        bodyText = "مرحباً يا عائلة",
        deliveryStatus = MessageEntity.STATUS_DELIVERED,
        sentAtMs = 1_700_000_000_000L,
        expiresAtMs = 1_800_000_000_000L,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) { locale ->
        capturedDirection = LocalLayoutDirection.current
        AmKaTheme(themeMode = ThemeMode.DARK, isArabic = locale.isArabic) {
          ConversationScreen(
            selfUid = "alice",
            peerName = "كريم",
            conversation =
              ConversationEntity(
                conversationId = "c1",
                peerUid = "bob",
                peerNameSnapshot = "كريم",
                peerIdentityChanged = true,
              ),
            messages = listOf(msg),
            safetyNumberInfo = SafetyNumberInfo("123456789012345678901234567890123456789012345678901234567890", false, false),
            isBusy = false,
            errorMessage = null,
            onBack = {},
            onSendMessage = { sentMessage = it },
            onSelectExpiryMs = {},
            onOpenSafetyDialog = {},
            onAcceptOrVerifyIdentity = { acceptedKey = true },
            onClearFeedback = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, capturedDirection)
    composeRule.onNodeWithTag("conversation_e2ee_pill").assertDoesNotExist()
    assertTrue(composeRule.onAllNodesWithText("PQXDH", substring = true).fetchSemanticsNodes().isEmpty())
    composeRule.onNodeWithTag("conversation_header_timer_icon").assertIsDisplayed()
    composeRule.onNodeWithText("مشفّرة بين الطرفين").assertIsDisplayed()
    composeRule.onNodeWithText("مرحباً يا عائلة").assertIsDisplayed()
    composeRule.onNodeWithTag("conversation_identity_changed_banner").assertIsDisplayed()
    composeRule.onNodeWithTag("accept_new_key_button").performClick()
    assertTrue(acceptedKey)

    // Safety number moved into 3-dot overflow menu
    composeRule.onNodeWithTag("conversation_more_button").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("menu_safety_number").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("safety_number_dialog").assertIsDisplayed()
    composeRule.onNodeWithTag("verify_safety_number_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("message_input_field").performTextInput("رسالة مشفرة")
    composeRule.onNodeWithTag("send_message_button").performClick()
    composeRule.waitForIdle()
    assertEquals("رسالة مشفرة", sentMessage)
  }

  @Test
  fun `conversation header displays simplified English encryption subtitle and timer in overflow menu`() {
    var selectedExpiry: Long? = null
    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { locale ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = locale.isArabic) {
          ConversationScreen(
            selfUid = "alice",
            peerName = "Amina",
            conversation =
              ConversationEntity(
                conversationId = "c1",
                peerUid = "bob",
                peerNameSnapshot = "Amina",
              ),
            messages = emptyList(),
            safetyNumberInfo = null,
            isBusy = false,
            errorMessage = null,
            onBack = {},
            onSendMessage = {},
            onSelectExpiryMs = { selectedExpiry = it },
            onOpenSafetyDialog = {},
            onAcceptOrVerifyIdentity = {},
            onClearFeedback = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithText("End-to-End Encrypted").assertIsDisplayed()
    assertTrue(composeRule.onAllNodesWithText("PQXDH", substring = true).fetchSemanticsNodes().isEmpty())
    composeRule.onNodeWithTag("conversation_e2ee_pill").assertDoesNotExist()
    composeRule.onNodeWithTag("conversation_header_timer_icon").assertIsDisplayed()

    composeRule.onNodeWithTag("conversation_more_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("menu_disappearing_messages").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("expiry_option_24h").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    assertEquals(24L * 60L * 60L * 1000L, selectedExpiry)
  }

  @Test
  fun `composer stays anchored above keyboard when IME opens and restores full height on close`() {
    var imeDp by mutableIntStateOf(0)
    val messages =
      (1..12).map { index ->
        MessageEntity(
          messageId = "msg_$index",
          conversationId = "c1",
          senderUid = if (index % 2 == 0) "alice" else "bob",
          recipientUid = if (index % 2 == 0) "bob" else "alice",
          bodyText = if (index % 2 == 0) "رسالة مشفرة رقم $index" else "Encrypted reply #$index",
          deliveryStatus = MessageEntity.STATUS_DELIVERED,
          sentAtMs = 1_700_000_000_000L + (index * 60_000L),
          expiresAtMs = 1_800_000_000_000L,
        )
      }

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) { locale ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = locale.isArabic) {
          Box(modifier = Modifier.size(width = 400.dp, height = 800.dp).testTag("root_viewport")) {
            ConversationScreen(
              selfUid = "alice",
              peerName = "سارة",
              conversation =
                ConversationEntity(
                  conversationId = "c1",
                  peerUid = "bob",
                  peerNameSnapshot = "سارة",
                ),
              messages = messages,
              safetyNumberInfo = null,
              isBusy = false,
              errorMessage = null,
              onBack = {},
              onSendMessage = {},
              onSelectExpiryMs = {},
              onOpenSafetyDialog = {},
              onAcceptOrVerifyIdentity = {},
              onClearFeedback = {},
              navigationInsets = WindowInsets(bottom = 24.dp),
              imeInsets = WindowInsets(bottom = imeDp.dp),
            )
          }
        }
      }
    }

    composeRule.waitForIdle()
    val rootClosed = composeRule.onNodeWithTag("root_viewport").getBoundsInRoot()
    val topBarClosed = composeRule.onNodeWithTag("conversation_top_bar").getBoundsInRoot()
    val listClosed = composeRule.onNodeWithTag("messages_list").getBoundsInRoot()
    val composerClosed = composeRule.onNodeWithTag("conversation_composer_bar").getBoundsInRoot()
    val rootHeight = rootClosed.bottom.value - rootClosed.top.value
    assertTrue("Expected tall viewport >= 750.dp, was $rootHeight", rootHeight >= 750f)

    // Closed keyboard: composer rests immediately above the 24.dp navigation bar.
    assertEquals(0f, topBarClosed.top.value, 1f)
    assertTrue(
      "Expected composer bottom near ${rootClosed.bottom.value - 24f} when IME is closed, was ${composerClosed.bottom}",
      abs(composerClosed.bottom.value - (rootClosed.bottom.value - 24f)) < 4f,
    )
    val closedListHeight = listClosed.bottom.value - listClosed.top.value
    assertTrue("Expected generous list height when closed, was $closedListHeight", closedListHeight > 500f)

    // Open keyboard (320.dp): composer must sit directly above keyboard (rootBottom - 320.dp),
    // never jump up near the TopAppBar, and LazyColumn must keep positive height & latest message visible.
    imeDp = 320
    composeRule.waitForIdle()
    val topBarOpen = composeRule.onNodeWithTag("conversation_top_bar").getBoundsInRoot()
    val listOpen = composeRule.onNodeWithTag("messages_list").getBoundsInRoot()
    val composerOpen = composeRule.onNodeWithTag("conversation_composer_bar").getBoundsInRoot()

    assertTrue(
      "Expected composer bottom directly above 320.dp keyboard (~${rootClosed.bottom.value - 320f}), was ${composerOpen.bottom}",
      abs(composerOpen.bottom.value - (rootClosed.bottom.value - 320f)) < 6f,
    )
    assertTrue(
      "Composer jumped too close to top bar! composerTop=${composerOpen.top}, topBarBottom=${topBarOpen.bottom}",
      composerOpen.top.value - topBarOpen.bottom.value > 250f,
    )
    val openListHeight = listOpen.bottom.value - listOpen.top.value
    assertTrue(
      "Expected resized list height between topBar and composer, open=$openListHeight closed=$closedListHeight",
      openListHeight in 200f..(closedListHeight - 150f),
    )
    composeRule.onNodeWithTag("message_bubble_msg_12").assertIsDisplayed()

    // Close keyboard again: layout must restore full height.
    imeDp = 0
    composeRule.waitForIdle()
    val listRestored = composeRule.onNodeWithTag("messages_list").getBoundsInRoot()
    val composerRestored = composeRule.onNodeWithTag("conversation_composer_bar").getBoundsInRoot()
    val restoredListHeight = listRestored.bottom.value - listRestored.top.value
    assertTrue(
      "Expected composer bottom restored to closed position (${composerClosed.bottom}), was ${composerRestored.bottom}",
      abs(composerRestored.bottom.value - composerClosed.bottom.value) < 2f,
    )
    assertTrue(
      "Expected list height restored ($closedListHeight), was $restoredListHeight",
      abs(restoredListHeight - closedListHeight) < 2f,
    )
  }
}
```

## app/src/test/java/com/amka/ubayusuf/ui/AmKaGlobalFontAuditRobolectricTest.kt
```kotlin
package com.amka.ubayusuf.ui

import android.content.res.Configuration
import android.util.TypedValue
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.MainActivity
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.messaging.SafetyNumberInfo
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.chat.ChatsTab
import com.amka.ubayusuf.ui.chat.ConversationScreen
import com.amka.ubayusuf.ui.shell.SettingsTab
import com.amka.ubayusuf.ui.theme.AmKaTheme
import com.amka.ubayusuf.ui.theme.CairoFontFamily
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AmKaGlobalFontAuditRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  private fun assertAllRenderedTextNodesUseFont(
    expectedFont: FontFamily,
    contextLabel: String,
  ) {
    val root = composeRule.onRoot(useUnmergedTree = true).fetchSemanticsNode()
    val checkedNodes = mutableListOf<String>()

    fun visit(node: SemanticsNode) {
      val textValues =
        node.config.getOrNull(SemanticsProperties.Text).orEmpty() +
          node.config.getOrNull(SemanticsProperties.EditableText)?.let { listOf(it) }.orEmpty()
      val layoutAction = node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action
      if (textValues.isNotEmpty() && layoutAction != null) {
        val results = mutableListOf<TextLayoutResult>()
        val invoked = layoutAction.invoke(results)
        if (invoked && results.isNotEmpty()) {
          val actualFamily = results.first().layoutInput.style.fontFamily
          val label = textValues.joinToString(" | ") { it.text }
          checkedNodes += "$label -> $actualFamily"
          assertEquals(
            "[$contextLabel] Expected $expectedFont for text '$label', got $actualFamily",
            expectedFont,
            actualFamily,
          )
        }
      }
      node.children.forEach { visit(it) }
    }

    visit(root)
    assertTrue("[$contextLabel] Expected at least one rendered text node", checkedNodes.isNotEmpty())
  }

  private fun assertNodesWithTextUseFont(
    text: String,
    expectedFont: FontFamily,
    contextLabel: String,
  ) {
    val nodes = composeRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes()
    assertTrue("[$contextLabel] Missing node with text '$text'", nodes.isNotEmpty())
    nodes.forEach { node ->
      val results = mutableListOf<TextLayoutResult>()
      node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
      val actualFamily = results.firstOrNull()?.layoutInput?.style?.fontFamily
      assertEquals(
        "[$contextLabel] Expected $expectedFont for '$text', got $actualFamily",
        expectedFont,
        actualFamily,
      )
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "ar-w412dp-h915dp-xxhdpi")
  fun `exhaustive hierarchy traversal verifies Cairo globally across Chats FAB sheet, Conversation overflow and AlertDialogs, Settings AlertDialog, and root LocalTextStyle in both Arabic and English`() {
    var activeLanguage by mutableStateOf(AppLanguage.ARABIC)
    var activeSurface by mutableStateOf("chats")
    var rootLocalTextStyleFont: FontFamily? = null

    val selfProfile =
      UserProfileDoc(
        uid = "self_1",
        firstName = "كريم",
        lastName = "يوسف",
        status = UserProfileDoc.STATUS_APPROVED,
      )
    val peer =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_1",
            firstName = "Amina",
            lastName = "Karim",
            status = UserProfileDoc.STATUS_APPROVED,
          ),
        isOnline = true,
      )
    val conversation =
      ConversationEntity(
        conversationId = "self_1_peer_1",
        peerUid = "peer_1",
        peerNameSnapshot = "Amina Karim",
        lastMessagePreview = "مرحباً بك في العائلة",
        lastMessageAtMs = 1_700_000_000_000L,
        unreadCount = 1,
      )
    val message =
      MessageEntity(
        messageId = "msg_1",
        conversationId = "self_1_peer_1",
        senderUid = "peer_1",
        recipientUid = "self_1",
        bodyText = "السلام عليكم Hello",
        deliveryStatus = MessageEntity.STATUS_DELIVERED,
        sentAtMs = 1_700_000_000_000L,
        expiresAtMs = 1_800_000_000_000L,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = activeLanguage) { localeState ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = localeState.isArabic) {
          rootLocalTextStyleFont = LocalTextStyle.current.fontFamily
          when (activeSurface) {
            "chats" -> {
              ChatsTab(
                isLocalVaultReady = true,
                conversations = listOf(conversation),
                familyOverviews = listOf(peer),
                onOpenChatWithMember = { _, _ -> },
                ownUsername = "karim_y",
                contactLookupState =
                  com.amka.ubayusuf.ui.ContactLookupUiState.Found(
                    peer.profile.copy(username = "amina_k")
                  ),
              )
            }
            "conversation" -> {
              ConversationScreen(
                selfUid = "self_1",
                peerName = "Amina Karim",
                conversation = conversation,
                messages = listOf(message),
                safetyNumberInfo = SafetyNumberInfo("123456789012345678901234567890", false, false),
                isBusy = false,
                errorMessage = null,
                onBack = {},
                onSendMessage = {},
                onSelectExpiryMs = {},
                onOpenSafetyDialog = {},
                onAcceptOrVerifyIdentity = {},
                onClearFeedback = {},
              )
            }
            else -> {
              SettingsTab(
                profile = selfProfile,
                isAdmin = false,
                activeDeviceId = "dev_1",
                keyVersion = 1L,
                themeMode = ThemeMode.LIGHT,
                language = activeLanguage,
                isBusy = false,
                onSelectTheme = {},
                onSelectLanguage = {},
                onUpdatePrivacy = { _, _ -> },
                onSignOut = {},
                onDeleteAccount = {},
              )
            }
          }
        }
      }
    }

    listOf(AppLanguage.ARABIC, AppLanguage.ENGLISH).forEach { lang ->
      val expectedFont = CairoFontFamily
      activeLanguage = lang
      val label = lang.name

      // 1. Chats tab + FAB (+) Add Contact ModalBottomSheet
      activeSurface = "chats"
      composeRule.waitForIdle()
      assertEquals(expectedFont, rootLocalTextStyleFont)
      assertAllRenderedTextNodesUseFont(expectedFont, "$label/ChatsTab")

      composeRule.onNodeWithTag("chats_new_chat_fab").assertIsDisplayed().performClick()
      composeRule.waitForIdle()
      composeRule.onNodeWithTag("add_contact_sheet").assertIsDisplayed()
      assertNodesWithTextUseFont("Amina Karim", expectedFont, "$label/AddContactResult")
      val sheetHeaderText = if (lang == AppLanguage.ARABIC) "إضافة جهة اتصال" else "Add Contact"
      assertNodesWithTextUseFont(sheetHeaderText, expectedFont, "$label/AddContactTitle")
      composeRule.onNodeWithTag("add_contact_confirm_button").performClick()
      composeRule.waitForIdle()

      // 2. Conversation screen + Overflow Menu + Disappearing Messages AlertDialog + Safety Number AlertDialog
      activeSurface = "conversation"
      composeRule.waitForIdle()
      assertEquals(expectedFont, rootLocalTextStyleFont)
      assertAllRenderedTextNodesUseFont(expectedFont, "$label/ConversationScreen")

      // Overflow menu
      composeRule.onNodeWithTag("conversation_more_button").performClick()
      composeRule.waitForIdle()
      val expiryMenuLabel = if (lang == AppLanguage.ARABIC) "الرسائل المؤقتة" else "Disappearing Messages"
      assertNodesWithTextUseFont(expiryMenuLabel, expectedFont, "$label/OverflowMenu")
      composeRule.onNodeWithTag("menu_disappearing_messages").performClick()
      composeRule.waitForIdle()

      // Disappearing Messages AlertDialog
      composeRule.onNodeWithTag("expiry_option_24h").assertIsDisplayed()
      val option24h = if (lang == AppLanguage.ARABIC) "24 ساعة" else "24 hours"
      val closeLabel = if (lang == AppLanguage.ARABIC) "إغلاق" else "Close"
      assertNodesWithTextUseFont(option24h, expectedFont, "$label/ExpiryDialogOption")
      assertNodesWithTextUseFont(closeLabel, expectedFont, "$label/ExpiryDialogClose")
      composeRule.onNodeWithText(closeLabel).performClick()
      composeRule.waitForIdle()

      // Safety Number AlertDialog
      composeRule.onNodeWithTag("conversation_more_button").performClick()
      composeRule.waitForIdle()
      composeRule.onNodeWithTag("menu_safety_number").performClick()
      composeRule.waitForIdle()
      composeRule.onNodeWithTag("safety_number_dialog").assertIsDisplayed()
      val safetyTitle = if (lang == AppLanguage.ARABIC) "رقم الأمان" else "Safety Number"
      assertNodesWithTextUseFont(safetyTitle, expectedFont, "$label/SafetyDialogTitle")
      composeRule.onNodeWithText(closeLabel).performClick()
      composeRule.waitForIdle()

      // 3. Settings screen + Delete Account AlertDialog
      activeSurface = "settings"
      composeRule.waitForIdle()
      assertEquals(expectedFont, rootLocalTextStyleFont)
      assertAllRenderedTextNodesUseFont(expectedFont, "$label/SettingsTab")

      composeRule.onNodeWithTag("settings_delete_account_button").performScrollTo().performClick()
      composeRule.waitForIdle()
      val deleteDialogTitle =
        if (lang == AppLanguage.ARABIC) "حذف الحساب نهائياً؟" else "Permanently Delete Account?"
      val deleteConfirmButton =
        if (lang == AppLanguage.ARABIC) "حذف نهائي" else "Delete Permanently"
      assertNodesWithTextUseFont(deleteDialogTitle, expectedFont, "$label/DeleteDialogTitle")
      assertNodesWithTextUseFont(deleteConfirmButton, expectedFont, "$label/DeleteDialogButton")
      val cancelLabel = if (lang == AppLanguage.ARABIC) "إلغاء" else "Cancel"
      composeRule.onNodeWithText(cancelLabel).performClick()
      composeRule.waitForIdle()
    }
  }

  @Test
  fun `MainActivity window decorView and Theme_AmKa inherit Cairo in both default English and Arabic configs`() {
    val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
    val activity = controller.get()

    val decorTheme = activity.window.decorView.context.theme
    val fontAttr = TypedValue()
    val textAppearanceAttr = TypedValue()
    assertTrue(decorTheme.resolveAttribute(android.R.attr.fontFamily, fontAttr, true))
    assertEquals(R.font.cairo, fontAttr.resourceId)
    assertTrue(decorTheme.resolveAttribute(android.R.attr.textAppearance, textAppearanceAttr, true))
    assertEquals(R.style.TextAppearance_AmKa, textAppearanceAttr.resourceId)

    // Verify Arabic XML theme also resolves Cairo on decorView context
    val baseContext = ApplicationProvider.getApplicationContext<android.content.Context>()
    val arConfig =
      Configuration(baseContext.resources.configuration).apply {
        setLocale(Locale.forLanguageTag("ar"))
      }
    val arContext = baseContext.createConfigurationContext(arConfig)
    arContext.setTheme(R.style.Theme_AmKa)
    val arFontAttr = TypedValue()
    assertTrue(arContext.theme.resolveAttribute(android.R.attr.fontFamily, arFontAttr, true))
    assertEquals(R.font.cairo, arFontAttr.resourceId)

    controller.pause().stop().destroy()
  }
}
```

## app/src/test/java/com/amka/ubayusuf/ui/AmKaLocalIdentityRecoveryRobolectricTest.kt
```kotlin
package com.amka.ubayusuf.ui

import android.content.Context
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.AmKaRootContent
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.crypto.GeneratedIdentityBundle
import com.amka.ubayusuf.core.crypto.GeneratedPreKey
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.crypto.SignalMessagingEngine
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.CredentialAuthHelper
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.auth.AccountDeletionCoordinator
import com.amka.ubayusuf.data.auth.AccountGatePort
import com.amka.ubayusuf.data.auth.AccountGateState
import com.amka.ubayusuf.data.auth.AuthAndAccountRepository
import com.amka.ubayusuf.data.auth.ContactLookupOutcome
import com.amka.ubayusuf.data.auth.UsernameDirectoryPort
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import com.amka.ubayusuf.data.messaging.ChatRelayRemotePort
import com.amka.ubayusuf.data.messaging.ChatRelayRepository
import com.amka.ubayusuf.data.messaging.InboundAckItem
import com.amka.ubayusuf.data.messaging.InboundRelayItem
import com.amka.ubayusuf.data.messaging.MissingLocalSignalIdentityException
import com.amka.ubayusuf.data.messaging.OutboundRelayUpload
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import com.amka.ubayusuf.data.remote.SecurityAlertDoc
import com.amka.ubayusuf.data.remote.SecurityStateDoc
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.theme.AmKaTheme
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AmKaLocalIdentityRecoveryRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  companion object {
    private val uidCounter = AtomicInteger(0)
  }

  private class InMemoryWrappingBackend : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(
        ciphertextB64 = Base64.encodeToString(plaintext, Base64.NO_WRAP),
        ivB64 = Base64.encodeToString(byteArrayOf(7, 8, 9), Base64.NO_WRAP),
      )

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  private class FakeRelayPort : ChatRelayRemotePort {
    override val isAvailable: Boolean = true
    var syncObservedUid: String? = null
    var deleteRelayAttempts: Int = 0
    val relayDocs = mutableMapOf<String, InboundRelayItem>()

    override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? = null

    override suspend fun fetchAndClaimPeerPreKeyMaterial(
      selfUid: String,
      peerUid: String,
    ): PeerPreKeyMaterial = error("Not used")

    override suspend fun uploadRelayMessage(payload: OutboundRelayUpload) = Unit

    override suspend fun uploadChunkedRelayAttachment(
      payload: OutboundRelayUpload,
      chunks: List<ByteArray>,
    ) = Unit

    override suspend fun downloadRelayChunks(
      recipientUid: String,
      docId: String,
      chunkCount: Int,
    ): List<ByteArray> = emptyList()

    override suspend fun deleteRelayMessage(
      recipientUid: String,
      docId: String,
      chunkCount: Int,
    ) {
      deleteRelayAttempts++
      relayDocs.remove(docId)
    }

    override suspend fun sendDeliveryAck(
      senderUid: String,
      fromUid: String,
      messageId: String,
      ackType: String,
    ) = Unit

    override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) = Unit

    override suspend fun uploadPreKeyBatch(
      selfUid: String,
      keyVersion: Int,
      batch: List<GeneratedPreKey>,
    ) = Unit

    override fun observeReadyRelayInbox(
      uid: String,
      onItems: (List<InboundRelayItem>) -> Unit,
    ): AutoCloseable {
      syncObservedUid = uid
      return AutoCloseable {}
    }

    override fun observeDeliveryAcks(
      uid: String,
      onAcks: (List<InboundAckItem>) -> Unit,
    ): AutoCloseable = AutoCloseable {}

    override suspend fun setTypingState(
      selfUid: String,
      peerUid: String,
      conversationId: String,
      isTyping: Boolean,
    ) = Unit

    override fun observePeerTyping(
      selfUid: String,
      peerUid: String,
      conversationId: String,
    ): Flow<Boolean> = MutableStateFlow(false)
  }

  private class FakeAccountGatePort(
    private val prefsRepo: UserPreferencesRepository,
    private val dbProvider: AmKaDatabaseProvider,
    private val signalIdentityManager: SignalIdentityManager,
    private val testUid: String,
    private val initialDeviceId: String,
  ) : AccountGatePort {
    val uidState = MutableStateFlow<String?>(testUid)
    val userDocState =
      MutableStateFlow<AmKaResult<UserProfileDoc?>>(
        AmKaResult.Success(
          UserProfileDoc(
            uid = testUid,
            firstName = "Alice",
            lastName = "Karim",
            username = "alice_k",
            status = UserProfileDoc.STATUS_APPROVED,
          )
        )
      )
    val secState =
      MutableStateFlow<AmKaResult<SecurityStateDoc?>>(
        AmKaResult.Success(
          SecurityStateDoc(
            uid = testUid,
            bindingSeq = 1L,
            keyVersion = 1L,
            activeDeviceId = initialDeviceId,
            accountDeleted = false,
          )
        )
      )
    val adminState = MutableStateFlow(false)
    val alertsState = MutableStateFlow<List<SecurityAlertDoc>>(emptyList())

    var failReinitWithRecentAuth: Boolean = false
    var reinitCalls: Int = 0

    override val authUidFlow: Flow<String?> = uidState

    override fun currentUid(): String? = uidState.value

    override fun currentUserDisplayName(): String? = "Alice Karim"

    override fun currentUserEmail(): String? = "alice@example.com"

    override fun observeUserDoc(uid: String): Flow<AmKaResult<UserProfileDoc?>> = userDocState

    override fun observeSecurityState(uid: String): Flow<AmKaResult<SecurityStateDoc?>> = secState

    override fun observeAdminStatus(uid: String): Flow<Boolean> = adminState

    override fun observeUnackedAlerts(uid: String): Flow<List<SecurityAlertDoc>> = alertsState

    override suspend fun performIdentityAndDeviceReinitialization(
      uid: String,
      localDeviceId: String,
    ): AmKaResult<Unit> {
      reinitCalls++
      if (failReinitWithRecentAuth) {
        return AmKaResult.Error(
          "Permission denied",
          FirebaseFirestoreException(
            "Recent interactive auth required",
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
          ),
        )
      }
      val currentSec = (secState.value as? AmKaResult.Success)?.data ?: SecurityStateDoc(uid = uid)
      val nextDeviceId =
        if (localDeviceId == currentSec.activeDeviceId) signalIdentityManager.generateDeviceId()
        else localDeviceId
      val nextSeq = currentSec.bindingSeq + 1L
      val nextKeyVersion = (currentSec.keyVersion + 1L).toInt()
      val bundle: GeneratedIdentityBundle =
        signalIdentityManager.generateIdentityAndPreKeys(keyVersion = nextKeyVersion)

      if (nextDeviceId != localDeviceId) {
        prefsRepo.saveDeviceId(uid, nextDeviceId)
      }
      val db = dbProvider.getDatabaseForUser(uid)
      db.signalKeyDao().upsertIdentity(
        SignalIdentityEntity(
          uid = uid,
          deviceId = nextDeviceId,
          keyVersion = bundle.keyVersion,
          registrationId = bundle.registrationId,
          identityKeyPairB64 = bundle.identityKeyPairB64,
          identityKeyPubB64 = bundle.identityKeyPubB64,
          signedPreKeyId = bundle.signedPreKeyId,
          signedPreKeyRecordB64 = bundle.signedPreKeyRecordB64,
          kyberPreKeyId = bundle.kyberPreKeyId,
          kyberPreKeyRecordB64 = bundle.kyberPreKeyRecordB64,
          createdAtMs = System.currentTimeMillis(),
        )
      )
      db.signalKeyDao().upsertPreKeys(
        bundle.oneTimePreKeys.map { otk ->
          SignalPreKeyEntity(
            uid = uid,
            keyVersion = otk.keyVersion,
            keyId = otk.keyId,
            recordB64 = otk.serializedRecordB64,
            isUploaded = true,
          )
        }
      )
      secState.value =
        AmKaResult.Success(
          currentSec.copy(
            bindingSeq = nextSeq,
            keyVersion = nextKeyVersion.toLong(),
            activeDeviceId = nextDeviceId,
          )
        )
      return AmKaResult.Success(Unit)
    }

    override suspend fun signOut() {
      uidState.value = null
    }
  }

  private data class Harness(
    val uid: String,
    val deviceId: String,
    val context: Context,
    val prefsRepo: UserPreferencesRepository,
    val dbProvider: AmKaDatabaseProvider,
    val signalIdentityManager: SignalIdentityManager,
    val gatePort: FakeAccountGatePort,
    val relayPort: FakeRelayPort,
    val authRepo: AuthAndAccountRepository,
    val chatRepo: ChatRelayRepository,
    private val viewModelFactory: () -> AppViewModel,
  ) {
    val viewModel: AppViewModel by lazy { viewModelFactory() }

    fun close() {
      chatRepo.stopSync()
      dbProvider.closeSession()
    }
  }

  private fun createHarness(language: AppLanguage = AppLanguage.ENGLISH): Harness =
    runBlocking {
      val uid = "uid_alice_${uidCounter.incrementAndGet()}"
      val deviceId = "dev_alice_${uidCounter.get()}"
      val context = ApplicationProvider.getApplicationContext<Context>()
      val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
      val prefsRepo =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { context.filesDir.resolve("e01_${uid}_${System.nanoTime()}.preferences_pb") },
          )
        )
      prefsRepo.setLanguage(language)
      prefsRepo.saveDeviceId(uid, deviceId)

      val keyManager = KeystoreVaultKeyManager(prefsRepo, InMemoryWrappingBackend())
      val dbProvider =
        AmKaDatabaseProvider(
          context = context,
          keyManager = keyManager,
          testHelperFactory = FrameworkSQLiteOpenHelperFactory(),
        )
      val signalIdentityManager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val credHelper = CredentialAuthHelper(sparkProvider)
      val gatePort = FakeAccountGatePort(prefsRepo, dbProvider, signalIdentityManager, uid, deviceId)
      val relayPort = FakeRelayPort()

      val authRepo =
        AuthAndAccountRepository(
          appContext = context,
          sparkProvider = sparkProvider,
          prefsRepo = prefsRepo,
          databaseProvider = dbProvider,
          signalIdentityManager = signalIdentityManager,
          credentialAuthHelper = credHelper,
          deletionCoordinator =
            AccountDeletionCoordinator(
              appContext = context,
              sparkProvider = sparkProvider,
              prefsRepo = prefsRepo,
              databaseProvider = dbProvider,
              credentialAuthHelper = credHelper,
            ),
          usernameDirectoryPort =
            object : UsernameDirectoryPort {
              override suspend fun updateUsername(uid: String, rawNewUsername: String) =
                AmKaResult.Success(rawNewUsername)

              override suspend fun lookupApprovedContactByUsername(
                selfUid: String,
                selfUsername: String?,
                rawTargetUsername: String,
              ) = ContactLookupOutcome.NotFound
            },
          gatePort = gatePort,
        )
      val chatRepo =
        ChatRelayRepository(
          sparkProvider = sparkProvider,
          databaseProvider = dbProvider,
          signalIdentityManager = signalIdentityManager,
          signalEngine = SignalMessagingEngine(),
          remotePort = relayPort,
        )
      Harness(
        uid = uid,
        deviceId = deviceId,
        context = context,
        prefsRepo = prefsRepo,
        dbProvider = dbProvider,
        signalIdentityManager = signalIdentityManager,
        gatePort = gatePort,
        relayPort = relayPort,
        authRepo = authRepo,
        chatRepo = chatRepo,
        viewModelFactory = {
          AppViewModel(
            prefsRepo = prefsRepo,
            authRepo = authRepo,
            chatRepo = chatRepo,
          )
        },
      )
    }

  private suspend fun seedLocalSignalIdentity(harness: Harness) {
    val bundle = harness.signalIdentityManager.generateIdentityAndPreKeys(keyVersion = 1)
    val db = harness.dbProvider.getDatabaseForUser(harness.uid)
    db.signalKeyDao().upsertIdentity(
      SignalIdentityEntity(
        uid = harness.uid,
        deviceId = harness.deviceId,
        keyVersion = bundle.keyVersion,
        registrationId = bundle.registrationId,
        identityKeyPairB64 = bundle.identityKeyPairB64,
        identityKeyPubB64 = bundle.identityKeyPubB64,
        signedPreKeyId = bundle.signedPreKeyId,
        signedPreKeyRecordB64 = bundle.signedPreKeyRecordB64,
        kyberPreKeyId = bundle.kyberPreKeyId,
        kyberPreKeyRecordB64 = bundle.kyberPreKeyRecordB64,
        createdAtMs = System.currentTimeMillis(),
      )
    )
    db.signalKeyDao().upsertPreKeys(
      bundle.oneTimePreKeys.map { otk ->
        SignalPreKeyEntity(
          uid = harness.uid,
          keyVersion = otk.keyVersion,
          keyId = otk.keyId,
          recordB64 = otk.serializedRecordB64,
          isUploaded = true,
        )
      }
    )
  }

  private fun mountRootUi(harness: Harness) {
    composeRule.setContent {
      val uiState by harness.viewModel.uiState.collectAsStateWithLifecycle()
      LocalizedLayoutProvider(appLanguage = uiState.preferences.language) { localeState ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = localeState.isArabic) {
          AmKaRootContent(
            uiState = uiState,
            onSelectTheme = harness.viewModel::setThemeMode,
            onSelectLanguage = harness.viewModel::setLanguage,
            onSignInEmail = { _, _ -> },
            onRegisterEmail = { _, _, _, _, _, _ -> },
            onSignInGoogle = {},
            onCompleteProfile = { _, _, _, _ -> },
            onReclaimDevice = harness.viewModel::reclaimDevice,
            onReinitializeEncryptionKeys = harness.viewModel::reinitializeEncryptionKeys,
            onForgotPassword = {},
            onSignOut = harness.viewModel::signOut,
            onAcknowledgeAlert = {},
            onUpdatePrivacy = { _, _ -> },
            onAdminUpdateStatus = { _, _ -> },
            onDeleteAccount = {},
            onClearFeedback = harness.viewModel::clearFeedback,
          )
        }
      }
    }
  }

  private fun waitUntilCondition(timeoutMs: Long = 5_000L, predicate: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (!predicate() && System.currentTimeMillis() < deadline) {
      composeRule.mainClock.advanceTimeBy(50)
      composeRule.waitForIdle()
      Thread.sleep(25)
    }
    assertTrue("Timed out waiting for condition", predicate())
  }

  @Test
  fun `approved account with valid local Signal identity opens MainShellScreen without recovery gate`() {
    val harness = createHarness()
    try {
      runBlocking {
        seedLocalSignalIdentity(harness)
        val gate =
          harness.authRepo.observeGateState().first { it !is AccountGateState.Loading }
        assertTrue(gate is AccountGateState.Approved)
      }

      mountRootUi(harness)
      waitUntilCondition {
        composeRule.onAllNodesWithTag("nav_chats").fetchSemanticsNodes().isNotEmpty()
      }
      assertTrue(harness.viewModel.uiState.value.gateState is AccountGateState.Approved)
      composeRule.onNodeWithTag("nav_chats").assertIsDisplayed()
      composeRule.onNodeWithTag("gate_reinit_keys_button").assertDoesNotExist()
    } finally {
      harness.close()
    }
  }

  @Test
  fun `approved account missing local Signal identity blocks messaging behind recovery screen and preserves undecryptable relay items`() {
    val harness = createHarness()
    try {
      runBlocking {
        val gate =
          harness.authRepo.observeGateState().first { it !is AccountGateState.Loading }
        assertTrue(
          "Expected NeedsLocalIdentityRecovery but got $gate",
          gate is AccountGateState.NeedsLocalIdentityRecovery,
        )

        val relayItem =
          InboundRelayItem(
            docId = "relay_msg_1",
            messageId = "msg_1",
            senderUid = "uid_bob",
            recipientUid = harness.uid,
            conversationId = "${harness.uid}__uid_bob",
            senderDeviceId = "dev_bob",
            signalMsgType = 3,
            ciphertext = byteArrayOf(1, 2, 3, 4),
            expiresAtEpochMs = System.currentTimeMillis() + 60_000L,
          )
        harness.relayPort.relayDocs["relay_msg_1"] = relayItem
        harness.chatRepo.processInboundRelayItem(harness.uid, relayItem)
        assertEquals(0, harness.relayPort.deleteRelayAttempts)
        assertTrue(harness.relayPort.relayDocs.containsKey("relay_msg_1"))
      }

      mountRootUi(harness)
      waitUntilCondition {
        composeRule.onAllNodesWithTag("gate_reinit_keys_button").fetchSemanticsNodes().isNotEmpty()
      }

      composeRule.onNodeWithTag("nav_chats").assertDoesNotExist()
      composeRule
        .onNodeWithText(harness.context.getString(R.string.gate_local_identity_title))
        .performScrollTo()
        .assertIsDisplayed()
      composeRule.onNodeWithTag("gate_local_identity_note").performScrollTo().assertIsDisplayed()
      composeRule.onNodeWithTag("gate_reinit_keys_button").performScrollTo().assertIsDisplayed()
      composeRule.onNodeWithTag("gate_sign_out_button").performScrollTo().assertIsDisplayed()
    } finally {
      harness.close()
    }
  }

  @Test
  fun `reinitialize encryption keys handles recent-auth error then succeeds, restores identity, opens MainShell, and starts sync`() {
    val harness = createHarness()
    try {
      runBlocking {
        val sendRes =
          harness.chatRepo.sendEncryptedMessage(
            selfUid = harness.uid,
            selfDeviceId = harness.deviceId,
            peerUid = "uid_bob",
            peerName = "Bob",
            bodyText = "Hello",
          )
        assertTrue(sendRes is AmKaResult.Error)
        val errRes = sendRes as AmKaResult.Error
        assertTrue(errRes.cause is MissingLocalSignalIdentityException)
        assertFalse(errRes.message.contains("Local Signal identity store unavailable"))
        harness.chatRepo.clearMissingLocalIdentitySignal()
      }

      harness.gatePort.failReinitWithRecentAuth = true
      mountRootUi(harness)
      waitUntilCondition {
        composeRule.onAllNodesWithTag("gate_reinit_keys_button").fetchSemanticsNodes().isNotEmpty()
      }

      composeRule.onNodeWithTag("gate_reinit_keys_button").performScrollTo().performClick()
      waitUntilCondition {
        composeRule.onAllNodesWithTag("gate_error_message").fetchSemanticsNodes().isNotEmpty()
      }
      composeRule
        .onNodeWithText(harness.context.getString(R.string.gate_err_recent_auth_required))
        .assertIsDisplayed()
      assertTrue(harness.viewModel.uiState.value.gateState is AccountGateState.NeedsLocalIdentityRecovery)
      runBlocking {
        assertNull(harness.dbProvider.getDatabaseForUser(harness.uid).signalKeyDao().getIdentity(harness.uid))
      }

      harness.gatePort.failReinitWithRecentAuth = false
      composeRule.onNodeWithTag("gate_reinit_keys_button").performScrollTo().performClick()

      waitUntilCondition {
        composeRule.onAllNodesWithTag("nav_chats").fetchSemanticsNodes().isNotEmpty()
      }
      assertTrue(harness.viewModel.uiState.value.gateState is AccountGateState.Approved)
      runBlocking {
        val restoredIdentity =
          harness.dbProvider.getDatabaseForUser(harness.uid).signalKeyDao().getIdentity(harness.uid)
        assertNotNull(restoredIdentity)
        assertEquals(2, restoredIdentity!!.keyVersion)
      }
      assertEquals(harness.uid, harness.relayPort.syncObservedUid)
    } finally {
      harness.close()
    }
  }

  @Test
  fun `higher-priority gate states take precedence over NeedsLocalIdentityRecovery even when local Signal identity is missing`() {
    val harness = createHarness()
    try {
      runBlocking {
        // 1. DeletedTombstoned (via securityState.accountDeleted)
        harness.gatePort.secState.value =
          AmKaResult.Success(
            SecurityStateDoc(
              uid = harness.uid,
              bindingSeq = 2L,
              keyVersion = 2L,
              activeDeviceId = "REVOKED",
              accountDeleted = true,
            )
          )
        assertTrue(
          harness.authRepo.observeGateState().first { it !is AccountGateState.Loading } is
            AccountGateState.DeletedTombstoned
        )

        // 1b. DeletedTombstoned (via pendingDeletionUid)
        harness.gatePort.secState.value =
          AmKaResult.Success(SecurityStateDoc(uid = harness.uid, activeDeviceId = harness.deviceId))
        harness.prefsRepo.setPendingDeletionUid(harness.uid)
        assertTrue(
          harness.authRepo.observeGateState().first { it !is AccountGateState.Loading } is
            AccountGateState.DeletedTombstoned
        )
        harness.prefsRepo.setPendingDeletionUid(null)

        // 2. NeedsProfileCompletion (user doc null)
        harness.gatePort.userDocState.value = AmKaResult.Success(null)
        assertTrue(
          harness.authRepo.observeGateState().first { it !is AccountGateState.Loading } is
            AccountGateState.NeedsProfileCompletion
        )

        // 3. DeviceSuperseded (remote activeDeviceId != localDeviceId)
        harness.gatePort.userDocState.value =
          AmKaResult.Success(
            UserProfileDoc(
              uid = harness.uid,
              firstName = "Alice",
              lastName = "Karim",
              username = "alice_k",
              status = UserProfileDoc.STATUS_APPROVED,
            )
          )
        harness.gatePort.secState.value =
          AmKaResult.Success(
            SecurityStateDoc(
              uid = harness.uid,
              bindingSeq = 2L,
              keyVersion = 2L,
              activeDeviceId = "other_device_xyz",
            )
          )
        assertTrue(
          harness.authRepo.observeGateState().first { it !is AccountGateState.Loading } is
            AccountGateState.DeviceSuperseded
        )

        harness.gatePort.secState.value =
          AmKaResult.Success(
            SecurityStateDoc(uid = harness.uid, activeDeviceId = harness.deviceId)
          )

        // 4. PendingApproval / Rejected / Suspended take precedence over missing local identity
        listOf(
          UserProfileDoc.STATUS_PENDING to AccountGateState.PendingApproval::class,
          UserProfileDoc.STATUS_REJECTED to AccountGateState.Rejected::class,
          UserProfileDoc.STATUS_SUSPENDED to AccountGateState.Suspended::class,
        ).forEach { (status, expectedClass) ->
          harness.gatePort.userDocState.value =
            AmKaResult.Success(
              UserProfileDoc(
                uid = harness.uid,
                firstName = "Alice",
                lastName = "Karim",
                username = "alice_k",
                status = status,
              )
            )
          val emitted =
            harness.authRepo.observeGateState().first { it !is AccountGateState.Loading }
          assertTrue(
            "Expected $expectedClass for status=$status but got $emitted",
            expectedClass.isInstance(emitted),
          )
        }
      }
    } finally {
      harness.close()
    }
  }

  @Test
  fun `arabic localization renders Arabic recovery UI copy and localized error strings without raw English`() {
    val harness = createHarness(language = AppLanguage.ARABIC)
    try {
      harness.gatePort.failReinitWithRecentAuth = true

      mountRootUi(harness)
      waitUntilCondition {
        composeRule.onAllNodesWithTag("gate_reinit_keys_button").fetchSemanticsNodes().isNotEmpty()
      }

      composeRule.onNodeWithText("مفاتيح التشفير مفقودة على هذا الجهاز").performScrollTo().assertIsDisplayed()
      composeRule.onNodeWithText("إعادة تهيئة مفاتيح التشفير").performScrollTo().assertIsDisplayed()
      composeRule.onNodeWithText("تسجيل الخروج").performScrollTo().assertIsDisplayed()
      composeRule.onNodeWithTag("gate_local_identity_note").performScrollTo().assertIsDisplayed()

      composeRule.onNodeWithTag("gate_reinit_keys_button").performScrollTo().performClick()
      waitUntilCondition {
        composeRule.onAllNodesWithTag("gate_error_message").fetchSemanticsNodes().isNotEmpty()
      }
      composeRule
        .onNodeWithText("يتطلب هذا الإجراء الأمني تسجيل دخول حديثاً. يرجى تسجيل الخروج ثم إعادة تسجيل الدخول للمتابعة.")
        .assertIsDisplayed()
      composeRule.onNodeWithText("Local Signal identity store unavailable", substring = true).assertDoesNotExist()
      assertEquals(1, harness.gatePort.reinitCalls)
    } finally {
      harness.close()
    }
  }
}
```

## app/src/test/java/com/amka/ubayusuf/ui/AmKaPresenceAndTypingRobolectricTest.kt
```kotlin
package com.amka.ubayusuf.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.chat.ChatsTab
import com.amka.ubayusuf.ui.chat.ConversationScreen
import com.amka.ubayusuf.ui.theme.AmKaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AmKaPresenceAndTypingRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `conversation screen displays Online, Typing, and Last seen in English and Arabic`() {
    var activeLanguage by mutableStateOf(AppLanguage.ENGLISH)
    var peerIsOnline by mutableStateOf(true)
    var peerLastSeenAtMs by mutableStateOf<Long?>(null)
    var isPeerTyping by mutableStateOf(false)
    var lastDraftSent = ""

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = activeLanguage) { locale ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = locale.isArabic) {
          ConversationScreen(
            selfUid = "alice",
            peerName = "Amina Karim",
            conversation =
              ConversationEntity(
                conversationId = "alice_bob",
                peerUid = "bob",
                peerNameSnapshot = "Amina Karim",
              ),
            messages = emptyList(),
            safetyNumberInfo = null,
            isBusy = false,
            errorMessage = null,
            onBack = {},
            onSendMessage = {},
            onSelectExpiryMs = {},
            onOpenSafetyDialog = {},
            onAcceptOrVerifyIdentity = {},
            onClearFeedback = {},
            onDraftChanged = { lastDraftSent = it },
            peerUid = "bob",
            peerIsOnline = peerIsOnline,
            peerLastSeenAtMs = peerLastSeenAtMs,
            isPeerTyping = isPeerTyping,
          )
        }
      }
    }

    // 1. Peer is Online (English)
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("conversation_peer_online_dot").assertIsDisplayed()
    composeRule.onNodeWithText("Online").assertIsDisplayed()

    // 2. Peer starts Typing (English) -> Typing takes priority over Online
    isPeerTyping = true
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Typing…").assertIsDisplayed()

    // 3. Peer stops typing and goes offline with recent lastSeen -> displays Last seen just now
    isPeerTyping = false
    peerIsOnline = false
    peerLastSeenAtMs = System.currentTimeMillis() - 10_000L
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("conversation_peer_online_dot").assertDoesNotExist()
    composeRule.onNodeWithText("Last seen just now").assertIsDisplayed()

    // 4. Switch to Arabic: Online, Typing, and Last seen localize properly
    activeLanguage = AppLanguage.ARABIC
    peerIsOnline = true
    composeRule.waitForIdle()
    composeRule.onNodeWithText("متصل الآن").assertIsDisplayed()

    isPeerTyping = true
    composeRule.waitForIdle()
    composeRule.onNodeWithText("يكتب الآن…").assertIsDisplayed()

    isPeerTyping = false
    peerIsOnline = false
    peerLastSeenAtMs = System.currentTimeMillis() - 10_000L
    composeRule.waitForIdle()
    composeRule.onNodeWithText("آخر ظهور منذ لحظات").assertIsDisplayed()

    // 5. Typing in composer invokes onDraftChanged callback
    composeRule.onNodeWithTag("message_input_field").performTextInput("مرحباً")
    composeRule.waitForIdle()
    assertEquals("مرحباً", lastDraftSent)
  }

  @Test
  fun `chats tab displays live Online badge and distinguishes Online, Last seen, and Privacy Hidden across known peers`() {
    val now = System.currentTimeMillis()
    val onlineMember =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_online",
            firstName = "Amina",
            lastName = "Karim",
            username = "amina_k",
            status = UserProfileDoc.STATUS_APPROVED,
            hideOnlineStatus = false,
            hideLastSeen = false,
          ),
        isOnline = true,
        lastSeenAtMs = now - 5_000L,
      )
    val offlineWithLastSeenMember =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_lastseen",
            firstName = "Tariq",
            lastName = "Uba",
            username = "tariq_u",
            status = UserProfileDoc.STATUS_APPROVED,
            hideOnlineStatus = false,
            hideLastSeen = false,
          ),
        isOnline = false,
        lastSeenAtMs = now - 15_000L,
      )
    val offlineNoLastSeenMember =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_offline",
            firstName = "Zayd",
            lastName = "Ali",
            username = "zayd_a",
            status = UserProfileDoc.STATUS_APPROVED,
            hideOnlineStatus = false,
            hideLastSeen = true,
          ),
        isOnline = false,
        lastSeenAtMs = null,
      )
    val hiddenMember =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_hidden",
            firstName = "Nadia",
            lastName = "Sami",
            username = "nadia_s",
            status = UserProfileDoc.STATUS_APPROVED,
            hideOnlineStatus = true,
            hideLastSeen = true,
          ),
        isOnline = null,
        lastSeenAtMs = null,
      )

    val convOnline =
      ConversationEntity(
        conversationId = "alice_peer_online",
        peerUid = "peer_online",
        peerNameSnapshot = "Amina Karim",
        lastMessagePreview = "Assalamu alaikum",
        lastMessageAtMs = now,
      )
    val addedContacts =
      listOf(
        com.amka.ubayusuf.core.preferences.LocalContact(
          uid = "peer_lastseen",
          username = "tariq_u",
          firstName = "Tariq",
          lastName = "Uba",
        ),
        com.amka.ubayusuf.core.preferences.LocalContact(
          uid = "peer_offline",
          username = "zayd_a",
          firstName = "Zayd",
          lastName = "Ali",
        ),
        com.amka.ubayusuf.core.preferences.LocalContact(
          uid = "peer_hidden",
          username = "nadia_s",
          firstName = "Nadia",
          lastName = "Sami",
        ),
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          ChatsTab(
            isLocalVaultReady = true,
            conversations = listOf(convOnline),
            familyOverviews =
              listOf(
                onlineMember,
                offlineWithLastSeenMember,
                offlineNoLastSeenMember,
                hiddenMember,
              ),
            onOpenChatWithMember = { _, _ -> },
            ownUsername = "karim_y",
            localContacts = addedContacts,
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("conversation_row_peer_online").assertIsDisplayed()
    composeRule.onNodeWithTag("chats_online_dot_peer_online", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithTag("added_contact_row_peer_lastseen").assertIsDisplayed()
    composeRule.onNodeWithText("@tariq_u • Last seen just now").assertIsDisplayed()
    composeRule.onNodeWithTag("added_contact_row_peer_offline").assertIsDisplayed()
    composeRule.onNodeWithText("@zayd_a").assertIsDisplayed()
    composeRule.onNodeWithTag("added_contact_row_peer_hidden").assertIsDisplayed()
    composeRule.onNodeWithText("@nadia_s").assertIsDisplayed()

    composeRule.onNodeWithTag("chats_new_chat_fab").performClick()
    composeRule.mainClock.advanceTimeBy(600L)
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("new_chat_member_sheet").assertDoesNotExist()
    composeRule.onNodeWithTag("add_contact_sheet").assertIsDisplayed()
  }
}
```

## app/src/test/java/com/amka/ubayusuf/ui/AmKaUiFoundationRobolectricTest.kt
```kotlin
package com.amka.ubayusuf.ui

import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.auth.AuthScreen
import com.amka.ubayusuf.ui.gate.GateScreenKind
import com.amka.ubayusuf.ui.gate.GateStatusScreen
import com.amka.ubayusuf.ui.shell.MainShellScreen
import com.amka.ubayusuf.ui.theme.AmKaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AmKaUiFoundationRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `localized provider sets RTL for Arabic and AuthScreen validates email and register mode`() {
    var capturedDirection: LayoutDirection? = null

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) { localeState ->
        capturedDirection = LocalLayoutDirection.current
        AmKaTheme(themeMode = ThemeMode.DARK, isArabic = localeState.isArabic) {
          AuthScreen(
            isFirebaseConfigured = false,
            isBusy = false,
            errorMessage = null,
            statusMessage = null,
            currentTheme = ThemeMode.DARK,
            currentLanguage = AppLanguage.ARABIC,
            onSelectTheme = {},
            onSelectLanguage = {},
            onSignInEmail = { _, _ -> },
            onRegisterEmail = { _, _, _, _, _, _ -> },
            onSignInGoogle = {},
            onForgotPassword = {},
            onClearFeedback = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, capturedDirection)
    composeRule.onNodeWithTag("spark_pending_banner").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("auth_tab_register").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("auth_first_name_input").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("auth_username_input").performScrollTo().assertIsDisplayed()

    composeRule.onNodeWithTag("auth_email_input").performScrollTo().performTextInput("not-an-email")
    composeRule.onNodeWithTag("auth_submit_button").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("auth_error_banner").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `main shell shows Admin tab only to owner admin and displays Settings actions`() {
    val sampleAdmin =
      UserProfileDoc(
        uid = "admin_1",
        firstName = "Karim",
        lastName = "Family",
        status = UserProfileDoc.STATUS_APPROVED,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          MainShellScreen(
            profile = sampleAdmin,
            isAdmin = true,
            activeDeviceId = "and_device_01",
            keyVersion = 2L,
            unackedAlerts = emptyList(),
            isLocalVaultReady = true,
            familyOverviews = emptyList(),
            adminDirectory = emptyList(),
            themeMode = ThemeMode.LIGHT,
            language = AppLanguage.ENGLISH,
            isBusy = false,
            errorMessage = null,
            statusMessage = null,
            onAcknowledgeAlert = {},
            onSelectTheme = {},
            onSelectLanguage = {},
            onUpdatePrivacy = { _, _ -> },
            onAdminUpdateStatus = { _, _ -> },
            onSignOut = {},
            onDeleteAccount = {},
            onClearFeedback = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_family").assertDoesNotExist()
    composeRule.onNodeWithText("Family").assertDoesNotExist()
    composeRule.onNodeWithTag("vault_ready_chip").assertDoesNotExist()
    composeRule.onNodeWithText("Local Encrypted Vault Ready").assertDoesNotExist()
    composeRule.onNodeWithTag("nav_chats").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_admin").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("admin_privacy_notice").assertIsDisplayed()

    composeRule.onNodeWithTag("nav_settings").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Sign Out").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("settings_delete_account_button").assertDoesNotExist()
  }

  @Test
  fun `main shell hides Admin tab and allows non-admin delete account dialog`() {
    val member =
      UserProfileDoc(
        uid = "member_2",
        firstName = "Layla",
        lastName = "Family",
        status = UserProfileDoc.STATUS_APPROVED,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.SYSTEM, isArabic = false) {
          MainShellScreen(
            profile = member,
            isAdmin = false,
            activeDeviceId = "and_device_02",
            keyVersion = 1L,
            unackedAlerts = emptyList(),
            isLocalVaultReady = true,
            familyOverviews = emptyList(),
            adminDirectory = emptyList(),
            themeMode = ThemeMode.SYSTEM,
            language = AppLanguage.ENGLISH,
            isBusy = false,
            errorMessage = null,
            statusMessage = null,
            onAcknowledgeAlert = {},
            onSelectTheme = {},
            onSelectLanguage = {},
            onUpdatePrivacy = { _, _ -> },
            onAdminUpdateStatus = { _, _ -> },
            onSignOut = {},
            onDeleteAccount = {},
            onClearFeedback = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_family").assertDoesNotExist()
    composeRule.onNodeWithTag("nav_admin").assertDoesNotExist()
    composeRule.onNodeWithTag("nav_chats").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_settings").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_delete_account_button").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_confirm_delete_button").assertIsDisplayed()
  }

  @Test
  fun `gate status screen renders DeviceSuperseded reclaim and sign out controls`() {
    var reclaimClicked = false
    var signOutClicked = false

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          GateStatusScreen(
            kind = GateScreenKind.SUPERSEDED,
            memberName = "Tariq Karim",
            bindingSeq = 3L,
            onPrimaryAction = { reclaimClicked = true },
            onSignOut = { signOutClicked = true },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("gate_reclaim_device_button").performClick()
    composeRule.onNodeWithTag("gate_sign_out_button").performClick()
    composeRule.waitForIdle()
    assertTrue(reclaimClicked)
    assertTrue(signOutClicked)
  }
}
```

## build.gradle.kts
```kotlin
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
}
```

## firebase.json
```json
{
  "firestore": {
    "database": "(default)",
    "rules": "firestore.rules",
    "indexes": "firestore.indexes.json"
  }
}
```

## firestore.indexes.json
```json
{
  "indexes": [
    {
      "collectionGroup": "oneTimePreKeys",
      "queryScope": "COLLECTION",
      "fields": [
        { "fieldPath": "status", "order": "ASCENDING" },
        { "fieldPath": "keyVersion", "order": "ASCENDING" }
      ]
    },
    {
      "collectionGroup": "inbox",
      "queryScope": "COLLECTION",
      "fields": [
        { "fieldPath": "status", "order": "ASCENDING" },
        { "fieldPath": "sentAt", "order": "ASCENDING" }
      ]
    }
  ],
  "fieldOverrides": []
}
```

## firestore.rules
```text
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    // Global default deny
    match /{document=**} {
      allow read, write: if false;
    }

    // -------------------------------------------------------------------------
    // Core Helpers
    // -------------------------------------------------------------------------
    function isSignedIn() { return request.auth != null; }
    function isOwner(uid) { return isSignedIn() && request.auth.uid == uid; }
    function incoming() { return request.resource.data; }
    function existing() { return resource.data; }
    function isValidId(id) {
      return id is string && id.size() >= 1 && id.size() <= 128 && id.matches('^[a-zA-Z0-9_\\-]+$');
    }
    function isServerNow(ts) {
      return ts is timestamp && ts == request.time;
    }
    function isRecentInteractiveAuth() {
      return isSignedIn() &&
             ('auth_time' in request.auth.token) &&
             (request.time.toMillis() / 1000 - request.auth.token.auth_time) <= 300;
    }

    function isAdmin() {
      return isSignedIn() && exists(/databases/$(database)/documents/admins/$(request.auth.uid));
    }
    function isApprovedUid(uid) {
      let p = /databases/$(database)/documents/users/$(uid);
      return exists(p) && get(p).data.status == 'approved';
    }
    function isApprovedMember() { return isSignedIn() && isApprovedUid(request.auth.uid); }

    function isBlockedBy(ownerUid, actorUid) {
      return exists(/databases/$(database)/documents/users/$(ownerUid)/blocked/$(actorUid));
    }
    function isBlockedBetween(uidA, uidB) {
      return isBlockedBy(uidA, uidB) || isBlockedBy(uidB, uidA);
    }

    function isAccountTombstoned(uid) {
      let sec = /databases/$(database)/documents/securityState/$(uid);
      return (existsAfter(sec) && getAfter(sec).data.accountDeleted == true) ||
             (exists(sec) && get(sec).data.accountDeleted == true);
    }

    function allChunksValidOnPublish(recipientUid, messageId, count) {
      return count is int && count >= 1 && count <= 24 &&
             exists(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)/chunks/0) &&
             (count <= 2 || exists(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)/chunks/$(string(int(count / 2))))) &&
             exists(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)/chunks/$(string(count - 1))) &&
             !exists(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)/chunks/$(string(count)));
    }

    function allPossibleChunksDeletedAfter(recipientUid, messageId) {
      return resource == null || (
               !existsAfter(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)/chunks/0) &&
               (existing().chunkCount <= 2 || !existsAfter(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)/chunks/$(string(int(existing().chunkCount / 2))))) &&
               (existing().chunkCount <= 1 || !existsAfter(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)/chunks/$(string(existing().chunkCount - 1)))) &&
               !existsAfter(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)/chunks/$(string(existing().chunkCount)))
             );
    }

    // -------------------------------------------------------------------------
    // 1. Owner Admin Anchor (Seeded manually in Firebase Console; read-only)
    // -------------------------------------------------------------------------
    match /admins/{uid} {
      allow get: if isOwner(uid);
      allow list, create, update, delete: if false;
    }

    // -------------------------------------------------------------------------
    // 2. Permanent Minimal Security State & Tombstone (Owner-only get; NEVER deletable)
    // -------------------------------------------------------------------------
    match /securityState/{uid} {
      allow get: if isOwner(uid);
      allow list: if false;

      allow create: if isOwner(uid) && isValidId(uid) && isRecentInteractiveAuth() &&
                       incoming().keys().hasAll(['uid', 'bindingSeq', 'keyVersion', 'activeDeviceId', 'accountDeleted', 'updatedAt']) &&
                       incoming().keys().hasOnly(['uid', 'bindingSeq', 'keyVersion', 'activeDeviceId', 'previousDeviceId', 'accountDeleted', 'updatedAt']) &&
                       incoming().uid == request.auth.uid &&
                       incoming().bindingSeq == 1 &&
                       incoming().keyVersion == 1 &&
                       incoming().activeDeviceId is string && incoming().activeDeviceId.size() >= 1 && incoming().activeDeviceId.size() <= 128 &&
                       incoming().activeDeviceId != 'REVOKED' &&
                       (!('previousDeviceId' in incoming()) || incoming().previousDeviceId == null) &&
                       incoming().accountDeleted == false &&
                       isServerNow(incoming().updatedAt) &&
                       existsAfter(/databases/$(database)/documents/users/$(uid)) &&
                       getAfter(/databases/$(database)/documents/users/$(uid)/private/deviceBinding).data.activeDeviceId == incoming().activeDeviceId &&
                       getAfter(/databases/$(database)/documents/keyBundles/$(uid)).data.deviceId == incoming().activeDeviceId;

      allow update: if isOwner(uid) && isValidId(uid) && isRecentInteractiveAuth() &&
                       existing().accountDeleted == false &&
                       incoming().uid == existing().uid &&
                       incoming().keys().hasAll(['uid', 'bindingSeq', 'keyVersion', 'activeDeviceId', 'previousDeviceId', 'accountDeleted', 'updatedAt']) &&
                       incoming().keys().hasOnly(['uid', 'bindingSeq', 'keyVersion', 'activeDeviceId', 'previousDeviceId', 'accountDeleted', 'updatedAt']) &&
                       incoming().bindingSeq == existing().bindingSeq + 1 &&
                       incoming().keyVersion == existing().keyVersion + 1 &&
                       incoming().previousDeviceId == existing().activeDeviceId &&
                       isServerNow(incoming().updatedAt) && (
                         (incoming().accountDeleted == false &&
                          incoming().activeDeviceId is string && incoming().activeDeviceId.size() >= 1 && incoming().activeDeviceId.size() <= 128 &&
                          incoming().activeDeviceId != 'REVOKED' &&
                          incoming().activeDeviceId != existing().activeDeviceId &&
                          !exists(/databases/$(database)/documents/users/$(uid)/securityAlerts/$( 'alert_' + string(incoming().bindingSeq) )) &&
                          getAfter(/databases/$(database)/documents/users/$(uid)/securityAlerts/$( 'alert_' + string(incoming().bindingSeq) )).data.type == 'new_device_login' &&
                          getAfter(/databases/$(database)/documents/users/$(uid)/securityAlerts/$( 'alert_' + string(incoming().bindingSeq) )).data.bindingSeq == incoming().bindingSeq &&
                          getAfter(/databases/$(database)/documents/users/$(uid)/securityAlerts/$( 'alert_' + string(incoming().bindingSeq) )).data.newDeviceId == incoming().activeDeviceId &&
                          getAfter(/databases/$(database)/documents/users/$(uid)/securityAlerts/$( 'alert_' + string(incoming().bindingSeq) )).data.acknowledged == false &&
                          getAfter(/databases/$(database)/documents/users/$(uid)/securityAlerts/$( 'alert_' + string(incoming().bindingSeq) )).data.createdAt == request.time &&
                          getAfter(/databases/$(database)/documents/users/$(uid)/private/deviceBinding).data.activeDeviceId == incoming().activeDeviceId &&
                          getAfter(/databases/$(database)/documents/users/$(uid)/private/deviceBinding).data.bindingSeq == incoming().bindingSeq &&
                          getAfter(/databases/$(database)/documents/keyBundles/$(uid)).data.deviceId == incoming().activeDeviceId &&
                          getAfter(/databases/$(database)/documents/keyBundles/$(uid)).data.keyVersion == incoming().keyVersion) ||
                         (!isAdmin() &&
                          incoming().accountDeleted == true &&
                          incoming().activeDeviceId == 'REVOKED' &&
                          getAfter(/databases/$(database)/documents/users/$(uid)).data.status == 'deleted' &&
                          !existsAfter(/databases/$(database)/documents/users/$(uid)/private/info) &&
                          !existsAfter(/databases/$(database)/documents/users/$(uid)/private/deviceBinding) &&
                          !existsAfter(/databases/$(database)/documents/keyBundles/$(uid)))
                       );

      allow delete: if false;
    }

    // -------------------------------------------------------------------------
    // 3. Users Directory (NEVER client-deletable; terminal 'deleted' tombstone)
    // -------------------------------------------------------------------------
    function isValidUsername(u) {
      return u is string && u.size() >= 3 && u.size() <= 20 && u.matches('^[a-z0-9_]+$');
    }

    function isValidUser(data) {
      return data.uid is string && data.uid.size() >= 1 && data.uid.size() <= 128 &&
             data.firstName is string && data.firstName.size() >= 1 && data.firstName.size() <= 40 &&
             data.lastName is string && data.lastName.size() >= 1 && data.lastName.size() <= 40 &&
             (!('username' in data) || data.username == null || isValidUsername(data.username)) &&
             (!('photoUrl' in data) || data.photoUrl == null || (data.photoUrl is string && data.photoUrl.size() <= 500)) &&
             data.status in ['pending', 'approved', 'rejected', 'suspended', 'deleted'] &&
             data.hideOnlineStatus is bool &&
             data.hideLastSeen is bool &&
             data.registeredAt is timestamp && data.registeredAt <= request.time &&
             data.lastActivityAt is timestamp && data.lastActivityAt <= request.time &&
             data.updatedAt is timestamp && data.updatedAt <= request.time &&
             (!('deletedAt' in data) || data.deletedAt == null || (data.deletedAt is timestamp && data.deletedAt <= request.time));
    }

    match /users/{uid} {
      allow get: if isOwner(uid) || isAdmin() || isApprovedMember();
      allow list: if isAdmin();

      allow create: if isOwner(uid) && isValidId(uid) &&
                       incoming().uid == request.auth.uid &&
                       incoming().status == 'pending' &&
                       incoming().keys().hasAll(['uid', 'firstName', 'lastName', 'username', 'status', 'hideOnlineStatus', 'hideLastSeen', 'registeredAt', 'lastActivityAt', 'updatedAt']) &&
                       incoming().keys().hasOnly(['uid', 'firstName', 'lastName', 'username', 'photoUrl', 'status', 'hideOnlineStatus', 'hideLastSeen', 'registeredAt', 'lastActivityAt', 'updatedAt']) &&
                       isValidUsername(incoming().username) &&
                       getAfter(/databases/$(database)/documents/usernames/$(incoming().username)).data.uid == request.auth.uid &&
                       isServerNow(incoming().registeredAt) &&
                       isServerNow(incoming().lastActivityAt) &&
                       isServerNow(incoming().updatedAt) &&
                       isValidUser(incoming()) &&
                       !exists(/databases/$(database)/documents/securityState/$(uid)) &&
                       getAfter(/databases/$(database)/documents/securityState/$(uid)).data.bindingSeq == 1 &&
                       getAfter(/databases/$(database)/documents/securityState/$(uid)).data.accountDeleted == false;

      allow update: if isSignedIn() && isValidId(uid) && isValidUser(incoming()) &&
                       existing().status != 'deleted' &&
                       incoming().uid == existing().uid &&
                       incoming().registeredAt == existing().registeredAt &&
                       isServerNow(incoming().updatedAt) && (
                         (isOwner(uid) &&
                          incoming().status == existing().status &&
                          !('deletedAt' in incoming()) &&
                          incoming().diff(existing()).affectedKeys().hasOnly(['firstName', 'lastName', 'username', 'photoUrl', 'hideOnlineStatus', 'hideLastSeen', 'lastActivityAt', 'updatedAt']) &&
                          (!('username' in incoming().diff(existing()).affectedKeys()) || (
                            isValidUsername(incoming().username) &&
                            getAfter(/databases/$(database)/documents/usernames/$(incoming().username)).data.uid == request.auth.uid &&
                            (!('username' in existing()) || existing().username == null ||
                             !existsAfter(/databases/$(database)/documents/usernames/$(existing().username)))
                          ))) ||
                         (isOwner(uid) && !isAdmin() && isRecentInteractiveAuth() &&
                          incoming().status == 'deleted' &&
                          incoming().firstName == '[Deleted]' &&
                          incoming().lastName == '[Deleted]' &&
                          (!('username' in incoming()) || incoming().username == null) &&
                          (!('photoUrl' in incoming()) || incoming().photoUrl == null) &&
                          incoming().hideOnlineStatus == true &&
                          incoming().hideLastSeen == true &&
                          isServerNow(incoming().deletedAt) &&
                          incoming().diff(existing()).affectedKeys().hasOnly(['firstName', 'lastName', 'username', 'photoUrl', 'status', 'hideOnlineStatus', 'hideLastSeen', 'deletedAt', 'updatedAt']) &&
                          (!('username' in existing()) || existing().username == null ||
                           !existsAfter(/databases/$(database)/documents/usernames/$(existing().username))) &&
                          getAfter(/databases/$(database)/documents/securityState/$(uid)).data.accountDeleted == true) ||
                         (isAdmin() && uid != request.auth.uid &&
                          incoming().status in ['approved', 'rejected', 'suspended'] &&
                          !('deletedAt' in incoming()) &&
                          incoming().diff(existing()).affectedKeys().hasOnly(['status', 'updatedAt']))
                       );

      allow delete: if false;

      match /private/info {
        allow get: if isOwner(uid) || isAdmin();
        allow list: if false;
        allow create, update: if isOwner(uid) &&
                                 get(/databases/$(database)/documents/securityState/$(uid)).data.accountDeleted == false &&
                                 incoming().keys().hasAll(['email', 'phoneNumber', 'phoneVerified', 'updatedAt']) &&
                                 incoming().keys().hasOnly(['email', 'phoneNumber', 'phoneVerified', 'updatedAt']) &&
                                 incoming().email is string && incoming().email.size() <= 160 &&
                                 incoming().phoneNumber is string && incoming().phoneNumber.size() <= 32 &&
                                 incoming().phoneVerified == false &&
                                 isServerNow(incoming().updatedAt);
        allow delete: if isOwner(uid) && !isAdmin() && isAccountTombstoned(uid);
      }

      match /blocked/{targetUid} {
        allow get, list, delete: if isOwner(uid);
        allow create: if isOwner(uid) && isValidId(targetUid) && targetUid != uid &&
                         incoming().keys().hasAll(['targetUid', 'createdAt']) &&
                         incoming().keys().hasOnly(['targetUid', 'createdAt']) &&
                         incoming().targetUid == targetUid &&
                         isServerNow(incoming().createdAt);
        allow update: if false;
      }

      match /private/deviceBinding {
        allow get: if isOwner(uid);
        allow list: if false;
        allow create: if isOwner(uid) && isRecentInteractiveAuth() &&
                         incoming().keys().hasAll(['activeDeviceId', 'deviceLabel', 'bindingSeq', 'boundAt']) &&
                         incoming().keys().hasOnly(['activeDeviceId', 'deviceLabel', 'bindingSeq', 'previousDeviceId', 'boundAt']) &&
                         incoming().activeDeviceId is string && incoming().activeDeviceId.size() >= 1 && incoming().activeDeviceId.size() <= 128 &&
                         incoming().deviceLabel is string && incoming().deviceLabel.size() >= 1 && incoming().deviceLabel.size() <= 128 &&
                         incoming().bindingSeq == 1 &&
                         isServerNow(incoming().boundAt) &&
                         getAfter(/databases/$(database)/documents/securityState/$(uid)).data.bindingSeq == 1 &&
                         getAfter(/databases/$(database)/documents/securityState/$(uid)).data.activeDeviceId == incoming().activeDeviceId &&
                         getAfter(/databases/$(database)/documents/securityState/$(uid)).data.accountDeleted == false;

        allow update: if isOwner(uid) && isRecentInteractiveAuth() &&
                         incoming().keys().hasAll(['activeDeviceId', 'deviceLabel', 'bindingSeq', 'previousDeviceId', 'boundAt']) &&
                         incoming().keys().hasOnly(['activeDeviceId', 'deviceLabel', 'bindingSeq', 'previousDeviceId', 'boundAt']) &&
                         incoming().activeDeviceId is string && incoming().activeDeviceId.size() >= 1 && incoming().activeDeviceId.size() <= 128 &&
                         incoming().activeDeviceId != existing().activeDeviceId &&
                         incoming().deviceLabel is string && incoming().deviceLabel.size() >= 1 && incoming().deviceLabel.size() <= 128 &&
                         incoming().bindingSeq == existing().bindingSeq + 1 &&
                         incoming().previousDeviceId == existing().activeDeviceId &&
                         isServerNow(incoming().boundAt) &&
                         getAfter(/databases/$(database)/documents/securityState/$(uid)).data.bindingSeq == incoming().bindingSeq &&
                         getAfter(/databases/$(database)/documents/securityState/$(uid)).data.activeDeviceId == incoming().activeDeviceId &&
                         getAfter(/databases/$(database)/documents/securityState/$(uid)).data.accountDeleted == false;

        allow delete: if isOwner(uid) && !isAdmin() && isAccountTombstoned(uid);
      }

      match /securityAlerts/{alertId} {
        allow get, list: if isOwner(uid);
        allow create: if isOwner(uid) && isValidId(alertId) &&
                         incoming().keys().hasAll(['type', 'bindingSeq', 'newDeviceId', 'newDeviceLabel', 'acknowledged', 'createdAt']) &&
                         incoming().keys().hasOnly(['type', 'bindingSeq', 'newDeviceId', 'newDeviceLabel', 'acknowledged', 'createdAt']) &&
                         incoming().type == 'new_device_login' &&
                         incoming().bindingSeq is int && incoming().bindingSeq >= 2 &&
                         alertId == 'alert_' + string(incoming().bindingSeq) &&
                         incoming().newDeviceId is string && incoming().newDeviceId.size() >= 1 && incoming().newDeviceId.size() <= 128 &&
                         incoming().newDeviceLabel is string && incoming().newDeviceLabel.size() >= 1 && incoming().newDeviceLabel.size() <= 128 &&
                         incoming().acknowledged == false &&
                         isServerNow(incoming().createdAt) &&
                         getAfter(/databases/$(database)/documents/securityState/$(uid)).data.bindingSeq == incoming().bindingSeq &&
                         getAfter(/databases/$(database)/documents/securityState/$(uid)).data.activeDeviceId == incoming().newDeviceId &&
                         getAfter(/databases/$(database)/documents/securityState/$(uid)).data.accountDeleted == false &&
                         getAfter(/databases/$(database)/documents/users/$(uid)/private/deviceBinding).data.deviceLabel == incoming().newDeviceLabel;

        allow update: if isOwner(uid) &&
                         incoming().diff(existing()).affectedKeys().hasOnly(['acknowledged']) &&
                         existing().acknowledged == false &&
                         incoming().acknowledged == true;

        allow delete: if isOwner(uid) && !isAdmin() && isAccountTombstoned(uid);
      }
    }

    // -------------------------------------------------------------------------
    // 3b. Username Uniqueness & Lookup Index
    // -------------------------------------------------------------------------
    match /usernames/{username} {
      allow get: if isApprovedMember() &&
                    (resource == null || !isBlockedBetween(request.auth.uid, resource.data.uid));
      allow list: if false;

      allow create: if isSignedIn() && isValidUsername(username) &&
                       incoming().keys().hasAll(['uid']) &&
                       incoming().keys().hasOnly(['uid']) &&
                       incoming().uid == request.auth.uid;

      allow update: if isSignedIn() && isValidUsername(username) &&
                       existing().uid == request.auth.uid &&
                       incoming().keys().hasAll(['uid']) &&
                       incoming().keys().hasOnly(['uid']) &&
                       incoming().uid == request.auth.uid;

      allow delete: if isSignedIn() && resource != null && existing().uid == request.auth.uid;
    }

    // -------------------------------------------------------------------------
    // 4. Key Bundles, Leases & Atomic One-Time Pre-Keys (Least-Privilege)
    // -------------------------------------------------------------------------
    match /keyBundles/{uid} {
      allow get: if isOwner(uid) ||
                    (isApprovedMember() && isApprovedUid(uid) && !isBlockedBetween(request.auth.uid, uid));
      allow list: if false;

      allow create: if isOwner(uid) && isValidId(uid) &&
                       incoming().uid == request.auth.uid &&
                       incoming().keys().hasAll(['uid', 'deviceId', 'registrationId', 'identityKeyPubB64', 'signedPreKeyId', 'signedPreKeyPubB64', 'signedPreKeySigB64', 'kyberPreKeyId', 'kyberPreKeyPubB64', 'kyberPreKeySigB64', 'keyVersion', 'updatedAt']) &&
                       incoming().keys().hasOnly(['uid', 'deviceId', 'registrationId', 'identityKeyPubB64', 'signedPreKeyId', 'signedPreKeyPubB64', 'signedPreKeySigB64', 'kyberPreKeyId', 'kyberPreKeyPubB64', 'kyberPreKeySigB64', 'keyVersion', 'updatedAt']) &&
                       incoming().keyVersion == 1 &&
                       incoming().deviceId is string && incoming().deviceId.size() >= 1 && incoming().deviceId.size() <= 128 &&
                       incoming().registrationId is int &&
                       incoming().identityKeyPubB64 is string && incoming().identityKeyPubB64.size() >= 1 && incoming().identityKeyPubB64.size() <= 256 &&
                       incoming().signedPreKeyId is int &&
                       incoming().signedPreKeyPubB64 is string && incoming().signedPreKeyPubB64.size() >= 1 && incoming().signedPreKeyPubB64.size() <= 256 &&
                       incoming().signedPreKeySigB64 is string && incoming().signedPreKeySigB64.size() >= 1 && incoming().signedPreKeySigB64.size() <= 256 &&
                       incoming().kyberPreKeyId is int &&
                       incoming().kyberPreKeyPubB64 is string && incoming().kyberPreKeyPubB64.size() >= 1 && incoming().kyberPreKeyPubB64.size() <= 4096 &&
                       incoming().kyberPreKeySigB64 is string && incoming().kyberPreKeySigB64.size() >= 1 && incoming().kyberPreKeySigB64.size() <= 256 &&
                       isServerNow(incoming().updatedAt) &&
                       getAfter(/databases/$(database)/documents/securityState/$(uid)).data.accountDeleted == false &&
                       getAfter(/databases/$(database)/documents/securityState/$(uid)).data.activeDeviceId == incoming().deviceId &&
                       getAfter(/databases/$(database)/documents/securityState/$(uid)).data.keyVersion == 1;

      allow update: if isOwner(uid) && isValidId(uid) &&
                       incoming().uid == existing().uid &&
                       incoming().keys().hasAll(['uid', 'deviceId', 'registrationId', 'identityKeyPubB64', 'signedPreKeyId', 'signedPreKeyPubB64', 'signedPreKeySigB64', 'kyberPreKeyId', 'kyberPreKeyPubB64', 'kyberPreKeySigB64', 'keyVersion', 'updatedAt']) &&
                       incoming().keys().hasOnly(['uid', 'deviceId', 'registrationId', 'identityKeyPubB64', 'signedPreKeyId', 'signedPreKeyPubB64', 'signedPreKeySigB64', 'kyberPreKeyId', 'kyberPreKeyPubB64', 'kyberPreKeySigB64', 'keyVersion', 'updatedAt']) &&
                       incoming().deviceId is string && incoming().deviceId.size() >= 1 && incoming().deviceId.size() <= 128 &&
                       incoming().registrationId is int &&
                       incoming().identityKeyPubB64 is string && incoming().identityKeyPubB64.size() >= 1 && incoming().identityKeyPubB64.size() <= 256 &&
                       incoming().signedPreKeyId is int &&
                       incoming().signedPreKeyPubB64 is string && incoming().signedPreKeyPubB64.size() >= 1 && incoming().signedPreKeyPubB64.size() <= 256 &&
                       incoming().signedPreKeySigB64 is string && incoming().signedPreKeySigB64.size() >= 1 && incoming().signedPreKeySigB64.size() <= 256 &&
                       incoming().kyberPreKeyId is int &&
                       incoming().kyberPreKeyPubB64 is string && incoming().kyberPreKeyPubB64.size() >= 1 && incoming().kyberPreKeyPubB64.size() <= 4096 &&
                       incoming().kyberPreKeySigB64 is string && incoming().kyberPreKeySigB64.size() >= 1 && incoming().kyberPreKeySigB64.size() <= 256 &&
                       isServerNow(incoming().updatedAt) && (
                         (incoming().deviceId == existing().deviceId &&
                          incoming().identityKeyPubB64 == existing().identityKeyPubB64 &&
                          incoming().keyVersion == existing().keyVersion &&
                          get(/databases/$(database)/documents/securityState/$(uid)).data.accountDeleted == false &&
                          get(/databases/$(database)/documents/securityState/$(uid)).data.activeDeviceId == existing().deviceId) ||
                         (isRecentInteractiveAuth() &&
                          incoming().deviceId != existing().deviceId &&
                          incoming().keyVersion == existing().keyVersion + 1 &&
                          getAfter(/databases/$(database)/documents/securityState/$(uid)).data.accountDeleted == false &&
                          getAfter(/databases/$(database)/documents/securityState/$(uid)).data.activeDeviceId == incoming().deviceId &&
                          getAfter(/databases/$(database)/documents/securityState/$(uid)).data.keyVersion == incoming().keyVersion)
                       );

      allow delete: if isOwner(uid) && !isAdmin() && isAccountTombstoned(uid);

      match /preKeyLeases/{senderUid} {
        allow get: if isOwner(uid) || (isApprovedMember() && request.auth.uid == senderUid);
        allow list: if isOwner(uid);
        allow create: if isApprovedMember() && isValidId(senderUid) && request.auth.uid == senderUid &&
                         isApprovedUid(uid) && !isBlockedBetween(senderUid, uid) &&
                         incoming().keys().hasAll(['senderUid', 'activePreKeyId', 'claimSeq', 'lastClaimedAt']) &&
                         incoming().keys().hasOnly(['senderUid', 'activePreKeyId', 'claimSeq', 'lastClaimedAt']) &&
                         incoming().senderUid == request.auth.uid &&
                         incoming().activePreKeyId is int &&
                         incoming().claimSeq == 1 &&
                         isServerNow(incoming().lastClaimedAt) &&
                         getAfter(/databases/$(database)/documents/keyBundles/$(uid)/oneTimePreKeys/$(string(incoming().activePreKeyId))).data.claimedByUid == request.auth.uid &&
                         getAfter(/databases/$(database)/documents/keyBundles/$(uid)/oneTimePreKeys/$(string(incoming().activePreKeyId))).data.claimLeaseSeq == 1;

        allow update: if isApprovedMember() && isValidId(senderUid) && request.auth.uid == senderUid &&
                         isApprovedUid(uid) && !isBlockedBetween(senderUid, uid) &&
                         incoming().senderUid == existing().senderUid &&
                         incoming().keys().hasAll(['senderUid', 'activePreKeyId', 'claimSeq', 'lastClaimedAt']) &&
                         incoming().keys().hasOnly(['senderUid', 'activePreKeyId', 'claimSeq', 'lastClaimedAt']) &&
                         incoming().activePreKeyId is int &&
                         incoming().claimSeq == existing().claimSeq + 1 &&
                         isServerNow(incoming().lastClaimedAt) &&
                         request.time >= existing().lastClaimedAt + duration.value(60, 's') &&
                         getAfter(/databases/$(database)/documents/keyBundles/$(uid)/oneTimePreKeys/$(string(incoming().activePreKeyId))).data.claimedByUid == request.auth.uid &&
                         getAfter(/databases/$(database)/documents/keyBundles/$(uid)/oneTimePreKeys/$(string(incoming().activePreKeyId))).data.claimLeaseSeq == incoming().claimSeq;

        allow delete: if isOwner(uid) && !isAdmin() && isAccountTombstoned(uid);
      }

      match /oneTimePreKeys/{keyId} {
        allow get: if isOwner(uid) ||
                      (isApprovedMember() && isApprovedUid(uid) && !isBlockedBetween(request.auth.uid, uid) &&
                       resource != null &&
                       resource.data.status == 'available' &&
                       resource.data.keyVersion == get(/databases/$(database)/documents/keyBundles/$(uid)).data.keyVersion);
        allow list: if isOwner(uid) ||
                       (isApprovedMember() && isApprovedUid(uid) && !isBlockedBetween(request.auth.uid, uid) &&
                        resource.data.status == 'available' &&
                        resource.data.keyVersion == get(/databases/$(database)/documents/keyBundles/$(uid)).data.keyVersion &&
                        request.query.limit != null && request.query.limit <= 2);

        allow create: if isOwner(uid) && isValidId(keyId) &&
                         incoming().keys().hasAll(['keyId', 'keyVersion', 'publicKeyB64', 'status', 'createdAt']) &&
                         incoming().keys().hasOnly(['keyId', 'keyVersion', 'publicKeyB64', 'status', 'createdAt']) &&
                         incoming().keyId is int && string(incoming().keyId) == keyId &&
                         incoming().keyVersion is int &&
                         incoming().keyVersion == get(/databases/$(database)/documents/keyBundles/$(uid)).data.keyVersion &&
                         incoming().publicKeyB64 is string && incoming().publicKeyB64.size() >= 1 && incoming().publicKeyB64.size() <= 256 &&
                         incoming().status == 'available' &&
                         isServerNow(incoming().createdAt);

        allow update: if isApprovedMember() && isApprovedUid(uid) && isValidId(keyId) &&
                         !isBlockedBetween(request.auth.uid, uid) &&
                         existing().status == 'available' &&
                         existing().keyVersion == get(/databases/$(database)/documents/keyBundles/$(uid)).data.keyVersion &&
                         incoming().status == 'claimed' &&
                         incoming().claimedByUid == request.auth.uid &&
                         incoming().claimLeaseSeq is int &&
                         isServerNow(incoming().claimedAt) &&
                         incoming().keyId == existing().keyId &&
                         incoming().keyVersion == existing().keyVersion &&
                         incoming().publicKeyB64 == existing().publicKeyB64 &&
                         incoming().createdAt == existing().createdAt &&
                         incoming().diff(existing()).affectedKeys().hasOnly(['status', 'claimedByUid', 'claimLeaseSeq', 'claimedAt']) &&
                         getAfter(/databases/$(database)/documents/keyBundles/$(uid)/preKeyLeases/$(request.auth.uid)).data.activePreKeyId == existing().keyId &&
                         getAfter(/databases/$(database)/documents/keyBundles/$(uid)/preKeyLeases/$(request.auth.uid)).data.claimSeq == incoming().claimLeaseSeq &&
                         getAfter(/databases/$(database)/documents/keyBundles/$(uid)/preKeyLeases/$(request.auth.uid)).data.lastClaimedAt == request.time;

        allow delete: if isOwner(uid) && !isAdmin() && isAccountTombstoned(uid);
      }
    }

    // -------------------------------------------------------------------------
    // 5. Temporary Relay & Exhaustive Lifecycle-Bound Attachment Chunks
    // -------------------------------------------------------------------------
    match /relay/{recipientUid}/inbox/{messageId} {
      allow get, list: if isOwner(recipientUid) && (
                           resource == null ||
                           resource.data.status == 'ready' ||
                           request.time.toMillis() >= resource.data.expiresAtEpochMs ||
                           isAccountTombstoned(recipientUid)
                         ) ||
                          (isSignedIn() && (isApprovedMember() || isAccountTombstoned(request.auth.uid)) &&
                           resource != null &&
                           resource.data.senderUid == request.auth.uid);

      allow create: if isApprovedMember() && isValidId(messageId) &&
                       incoming().senderUid == request.auth.uid &&
                       incoming().recipientUid == recipientUid &&
                       isApprovedUid(recipientUid) &&
                       !isBlockedBetween(request.auth.uid, recipientUid) &&
                       incoming().keys().hasAll(['messageId', 'senderUid', 'recipientUid', 'conversationId', 'senderDeviceId', 'signalMsgType', 'ciphertext', 'chunkCount', 'status', 'sentAt', 'expiresAtEpochMs']) &&
                       incoming().keys().hasOnly(['messageId', 'senderUid', 'recipientUid', 'conversationId', 'senderDeviceId', 'signalMsgType', 'ciphertext', 'chunkCount', 'status', 'sentAt', 'expiresAtEpochMs']) &&
                       incoming().messageId == messageId &&
                       incoming().conversationId is string && incoming().conversationId.size() <= 260 &&
                       incoming().senderDeviceId is string && incoming().senderDeviceId.size() <= 128 &&
                       incoming().signalMsgType in [2, 3] &&
                       incoming().ciphertext is bytes && incoming().ciphertext.size() >= 16 && incoming().ciphertext.size() <= 750000 &&
                       incoming().chunkCount is int && incoming().chunkCount >= 0 && incoming().chunkCount <= 24 &&
                       ((incoming().chunkCount == 0 && incoming().status == 'ready') ||
                        (incoming().chunkCount > 0 && incoming().status == 'uploading')) &&
                       isServerNow(incoming().sentAt) &&
                       incoming().expiresAtEpochMs is int &&
                       incoming().expiresAtEpochMs >= request.time.toMillis() + 60000 &&
                       incoming().expiresAtEpochMs <= request.time.toMillis() + 2592000000;

      allow update: if isApprovedMember() && isValidId(messageId) &&
                       !isBlockedBetween(request.auth.uid, recipientUid) &&
                       existing().senderUid == request.auth.uid &&
                       existing().status == 'uploading' &&
                       existing().chunkCount > 0 &&
                       incoming().status == 'ready' &&
                       isServerNow(incoming().sentAt) &&
                       incoming().diff(existing()).affectedKeys().hasOnly(['status', 'sentAt']) &&
                       allChunksValidOnPublish(recipientUid, messageId, existing().chunkCount);

      allow delete: if allPossibleChunksDeletedAfter(recipientUid, messageId) && (
                         isOwner(recipientUid) ||
                         (resource != null &&
                          isSignedIn() && (isApprovedMember() || isAccountTombstoned(request.auth.uid)) &&
                          resource.data.senderUid == request.auth.uid &&
                          (existing().status == 'uploading' || request.time.toMillis() >= resource.data.expiresAtEpochMs))
                       );

      match /chunks/{chunkIdx} {
        allow get, list: if (isOwner(recipientUid) &&
                             (isAccountTombstoned(recipientUid) ||
                              (resource != null && request.time.toMillis() >= resource.data.expiresAtEpochMs) ||
                              get(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)).data.status == 'ready')) ||
                            (resource != null &&
                             isSignedIn() && (isApprovedMember() || isAccountTombstoned(request.auth.uid)) &&
                             resource.data.senderUid == request.auth.uid);

        allow create: if isApprovedMember() && chunkIdx.matches('^([0-9]|1[0-9]|2[0-3])$') && isValidId(messageId) &&
                         !isBlockedBetween(request.auth.uid, recipientUid) &&
                         exists(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)) &&
                         get(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)).data.senderUid == request.auth.uid &&
                         get(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)).data.status == 'uploading' &&
                         incoming().senderUid == request.auth.uid &&
                         incoming().recipientUid == recipientUid &&
                         incoming().keys().hasAll(['chunkIndex', 'senderUid', 'recipientUid', 'data', 'expiresAtEpochMs']) &&
                         incoming().keys().hasOnly(['chunkIndex', 'senderUid', 'recipientUid', 'data', 'expiresAtEpochMs']) &&
                         incoming().chunkIndex is int &&
                         string(incoming().chunkIndex) == chunkIdx &&
                         incoming().chunkIndex >= 0 &&
                         incoming().chunkIndex < get(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)).data.chunkCount &&
                         incoming().data is bytes && incoming().data.size() >= 1 && incoming().data.size() <= 600000 &&
                         incoming().expiresAtEpochMs == get(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)).data.expiresAtEpochMs;

        allow update: if false;

        allow delete: if isOwner(recipientUid) ||
                         (resource != null &&
                          isSignedIn() && (isApprovedMember() || isAccountTombstoned(request.auth.uid)) &&
                          resource.data.senderUid == request.auth.uid &&
                          (!exists(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)) ||
                           get(/databases/$(database)/documents/relay/$(recipientUid)/inbox/$(messageId)).data.status == 'uploading' ||
                           request.time.toMillis() >= resource.data.expiresAtEpochMs));
      }
    }

    // -------------------------------------------------------------------------
    // 6. Delivery Acknowledgements
    // -------------------------------------------------------------------------
    match /deliveryAcks/{senderUid}/acks/{ackId} {
      allow get, list, delete: if isOwner(senderUid);
      allow create: if isApprovedMember() && isValidId(ackId) &&
                       incoming().fromUid == request.auth.uid &&
                       incoming().toUid == senderUid &&
                       isApprovedUid(senderUid) &&
                       !isBlockedBetween(request.auth.uid, senderUid) &&
                       incoming().keys().hasAll(['messageId', 'fromUid', 'toUid', 'ackType', 'createdAt']) &&
                       incoming().keys().hasOnly(['messageId', 'fromUid', 'toUid', 'ackType', 'createdAt']) &&
                       incoming().messageId is string && incoming().messageId.size() <= 128 &&
                       incoming().ackType in ['delivered', 'read', 'expired_sync'] &&
                       ackId == incoming().messageId + '_' + request.auth.uid + '_' + incoming().ackType &&
                       isServerNow(incoming().createdAt);
      allow update: if false;
    }

    // -------------------------------------------------------------------------
    // 7. Split Presence Collections & Typing (Least-Privilege Reads)
    // -------------------------------------------------------------------------
    match /presenceOnline/{uid} {
      allow get: if isOwner(uid) ||
                    (isApprovedMember() &&
                     isApprovedUid(uid) &&
                     !isBlockedBetween(request.auth.uid, uid) &&
                     get(/databases/$(database)/documents/users/$(uid)).data.hideOnlineStatus == false);
      allow list: if false;
      allow create, update: if isOwner(uid) &&
                               incoming().keys().hasAll(['isOnline', 'updatedAt']) &&
                               incoming().keys().hasOnly(['isOnline', 'updatedAt']) &&
                               incoming().isOnline is bool &&
                               (!incoming().isOnline || !get(/databases/$(database)/documents/users/$(uid)).data.hideOnlineStatus) &&
                               isServerNow(incoming().updatedAt);
      allow delete: if isOwner(uid);
    }

    match /presenceLastSeen/{uid} {
      allow get: if isOwner(uid) ||
                    (isApprovedMember() &&
                     isApprovedUid(uid) &&
                     !isBlockedBetween(request.auth.uid, uid) &&
                     get(/databases/$(database)/documents/users/$(uid)).data.hideLastSeen == false);
      allow list: if false;
      allow create, update: if isOwner(uid) &&
                               incoming().keys().hasAll(['lastSeenAt', 'updatedAt']) &&
                               incoming().keys().hasOnly(['lastSeenAt', 'updatedAt']) &&
                               incoming().lastSeenAt is timestamp &&
                               incoming().lastSeenAt <= request.time &&
                               !get(/databases/$(database)/documents/users/$(uid)).data.hideLastSeen &&
                               isServerNow(incoming().updatedAt);
      allow delete: if isOwner(uid);
    }

    match /typing/{conversationId}/states/{uid} {
      allow get: if isApprovedMember() && resource != null &&
                    (resource.data.senderUid == request.auth.uid || resource.data.recipientUid == request.auth.uid) &&
                    !isBlockedBetween(resource.data.senderUid, resource.data.recipientUid);
      allow list: if false;
      allow create, update: if isApprovedMember() && isOwner(uid) && isValidId(conversationId) &&
                               incoming().keys().hasAll(['senderUid', 'recipientUid', 'isTyping', 'updatedAt']) &&
                               incoming().keys().hasOnly(['senderUid', 'recipientUid', 'isTyping', 'updatedAt']) &&
                               incoming().senderUid == request.auth.uid &&
                               isApprovedUid(incoming().recipientUid) &&
                               !isBlockedBetween(request.auth.uid, incoming().recipientUid) &&
                               incoming().isTyping is bool &&
                               isServerNow(incoming().updatedAt);
      allow delete: if isOwner(uid);
    }

    // -------------------------------------------------------------------------
    // 8. Ephemeral Live Location
    // -------------------------------------------------------------------------
    match /liveLocations/{sessionId} {
      allow get, list: if isApprovedMember() && resource != null &&
                          (resource.data.senderUid == request.auth.uid || resource.data.recipientUid == request.auth.uid) &&
                          !isBlockedBetween(resource.data.senderUid, resource.data.recipientUid);
      allow create: if isApprovedMember() && isValidId(sessionId) &&
                       incoming().senderUid == request.auth.uid &&
                       isApprovedUid(incoming().recipientUid) &&
                       sessionId == incoming().senderUid + '_' + incoming().recipientUid &&
                       !isBlockedBetween(request.auth.uid, incoming().recipientUid) &&
                       incoming().keys().hasAll(['senderUid', 'recipientUid', 'signalMsgType', 'ciphertext', 'expiresAtEpochMs', 'updatedAt']) &&
                       incoming().keys().hasOnly(['senderUid', 'recipientUid', 'signalMsgType', 'ciphertext', 'expiresAtEpochMs', 'updatedAt']) &&
                       incoming().signalMsgType in [2, 3] &&
                       incoming().ciphertext is bytes && incoming().ciphertext.size() >= 16 && incoming().ciphertext.size() <= 8192 &&
                       incoming().expiresAtEpochMs is int &&
                       incoming().expiresAtEpochMs > request.time.toMillis() &&
                       incoming().expiresAtEpochMs <= request.time.toMillis() + 28800000 &&
                       isServerNow(incoming().updatedAt);
      allow update: if isApprovedMember() && isValidId(sessionId) &&
                       existing().senderUid == request.auth.uid &&
                       incoming().senderUid == existing().senderUid &&
                       incoming().recipientUid == existing().recipientUid &&
                       !isBlockedBetween(request.auth.uid, existing().recipientUid) &&
                       incoming().keys().hasAll(['senderUid', 'recipientUid', 'signalMsgType', 'ciphertext', 'expiresAtEpochMs', 'updatedAt']) &&
                       incoming().keys().hasOnly(['senderUid', 'recipientUid', 'signalMsgType', 'ciphertext', 'expiresAtEpochMs', 'updatedAt']) &&
                       incoming().signalMsgType in [2, 3] &&
                       incoming().ciphertext is bytes && incoming().ciphertext.size() >= 16 && incoming().ciphertext.size() <= 8192 &&
                       request.time.toMillis() < existing().expiresAtEpochMs &&
                       incoming().expiresAtEpochMs is int &&
                       incoming().expiresAtEpochMs > request.time.toMillis() &&
                       incoming().expiresAtEpochMs <= request.time.toMillis() + 28800000 &&
                       incoming().expiresAtEpochMs <= existing().expiresAtEpochMs &&
                       isServerNow(incoming().updatedAt);
      allow delete: if isSignedIn() && resource != null && existing().senderUid == request.auth.uid;
    }

    // -------------------------------------------------------------------------
    // 9. App Self-Update Metadata (Spark-only HTTPS APK distribution)
    // -------------------------------------------------------------------------
    match /appConfig/{docId} {
      allow get: if isApprovedMember() && docId == 'latest';
      allow list: if false;
      allow create, update: if isAdmin() && docId == 'latest' &&
                               incoming().keys().hasAll(['versionCode', 'versionName', 'downloadUrl', 'sha256', 'sizeBytes', 'publishedAt']) &&
                               incoming().keys().hasOnly(['versionCode', 'versionName', 'downloadUrl', 'sha256', 'sizeBytes', 'changelog', 'publishedAt']) &&
                               incoming().versionCode is int && incoming().versionCode > 0 &&
                               incoming().versionName is string && incoming().versionName.size() >= 1 && incoming().versionName.size() <= 64 &&
                               incoming().downloadUrl is string && incoming().downloadUrl.size() >= 9 && incoming().downloadUrl.size() <= 500 &&
                               incoming().downloadUrl.matches('^https://.*') &&
                               incoming().sha256 is string && incoming().sha256.matches('^[0-9a-f]{64}$') &&
                               incoming().sizeBytes is int && incoming().sizeBytes > 0 &&
                               (!('changelog' in incoming()) || incoming().changelog == null || (incoming().changelog is string && incoming().changelog.size() <= 2000)) &&
                               isServerNow(incoming().publishedAt);
      allow delete: if false;
    }
  }
}
```

## gradle.properties
```text
# Project-wide Gradle settings.
# IDE (e.g. Android Studio) users:
# Gradle settings configured through the IDE *will override*
# any settings specified in this file.
# For more details on how to configure your build environment visit
# http://www.gradle.org/docs/current/userguide/build_environment.html
# Specifies the JVM arguments used for the daemon process.
# The setting is particularly useful for tweaking memory settings.
org.gradle.jvmargs=-Xmx4g -Dfile.encoding=UTF-8
# When configured, Gradle will run in incubating parallel mode.
# This option should only be used with decoupled projects. For more details, visit
# https://developer.android.com/r/tools/gradle-multi-project-decoupled-projects
org.gradle.parallel=true
# Kotlin code style for this project: "official" or "obsolete":
kotlin.code.style=official
# Enables namespacing of each library's R class so that its R class includes only the
# resources declared in the library itself and none from the library's dependencies,
# thereby reducing the size of the R class for that library
android.nonTransitiveRClass=true
org.gradle.caching=true
org.gradle.configuration-cache=true
# Set the maximum number of workers to 4 to avoid overloading the machine.
org.gradle.workers.max=4
# Set the Kotlin compiler execution strategy to in-process to avoid "Could not
# connect to Kotlin compile daemon" error.
kotlin.compiler.execution.strategy=in-process
# Allow the google-services plugin to work even if the google-services.json is not present.
googleServices.missing.passthrough=true
```

## gradle/wrapper/gradle-wrapper.properties
```text
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-9.3.1-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

## gradlew
```text
#!/bin/sh

#
# Copyright © 2015 the original authors.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#
# SPDX-License-Identifier: Apache-2.0
#

##############################################################################
#
#   Gradle start up script for POSIX generated by Gradle.
#
#   Important for running:
#
#   (1) You need a POSIX-compliant shell to run this script. If your /bin/sh is
#       noncompliant, but you have some other compliant shell such as ksh or
#       bash, then to run this script, type that shell name before the whole
#       command line, like:
#
#           ksh Gradle
#
#       Busybox and similar reduced shells will NOT work, because this script
#       requires all of these POSIX shell features:
#         * functions;
#         * expansions «$var», «${var}», «${var:-default}», «${var+SET}»,
#           «${var#prefix}», «${var%suffix}», and «$( cmd )»;
#         * compound commands having a testable exit status, especially «case»;
#         * various built-in commands including «command», «set», and «ulimit».
#
#   Important for patching:
#
#   (2) This script targets any POSIX shell, so it avoids extensions provided
#       by Bash, Ksh, etc; in particular arrays are avoided.
#
#       The "traditional" practice of packing multiple parameters into a
#       space-separated string is a well documented source of bugs and security
#       problems, so this is (mostly) avoided, by progressively accumulating
#       options in "$@", and eventually passing that to Java.
#
#       Where the inherited environment variables (DEFAULT_JVM_OPTS, JAVA_OPTS,
#       and GRADLE_OPTS) rely on word-splitting, this is performed explicitly;
#       see the in-line comments for details.
#
#       There are tweaks for specific operating systems such as AIX, CygWin,
#       Darwin, MinGW, and NonStop.
#
#   (3) This script is generated from the Groovy template
#       https://github.com/gradle/gradle/blob/HEAD/platforms/jvm/plugins-application/src/main/resources/org/gradle/api/internal/plugins/unixStartScript.txt
#       within the Gradle project.
#
#       You can find Gradle at https://github.com/gradle/gradle/.
#
##############################################################################

# Attempt to set APP_HOME

# Resolve links: $0 may be a link
app_path=$0

# Need this for daisy-chained symlinks.
while
    APP_HOME=${app_path%"${app_path##*/}"}  # leaves a trailing /; empty if no leading path
    [ -h "$app_path" ]
do
    ls=$( ls -ld "$app_path" )
    link=${ls#*' -> '}
    case $link in             #(
      /*)   app_path=$link ;; #(
      *)    app_path=$APP_HOME$link ;;
    esac
done

# This is normally unused
# shellcheck disable=SC2034
APP_BASE_NAME=${0##*/}
# Discard cd standard output in case $CDPATH is set (https://github.com/gradle/gradle/issues/25036)
APP_HOME=$( cd -P "${APP_HOME:-./}" > /dev/null && printf '%s\n' "$PWD" ) || exit

# Use the maximum available, or set MAX_FD != -1 to use that value.
MAX_FD=maximum

warn () {
    echo "$*"
} >&2

die () {
    echo
    echo "$*"
    echo
    exit 1
} >&2

# OS specific support (must be 'true' or 'false').
cygwin=false
msys=false
darwin=false
nonstop=false
case "$( uname )" in                #(
  CYGWIN* )         cygwin=true  ;; #(
  Darwin* )         darwin=true  ;; #(
  MSYS* | MINGW* )  msys=true    ;; #(
  NONSTOP* )        nonstop=true ;;
esac



# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        # IBM's JDK on AIX uses strange locations for the executables
        JAVACMD=$JAVA_HOME/jre/sh/java
    else
        JAVACMD=$JAVA_HOME/bin/java
    fi
    if [ ! -x "$JAVACMD" ] ; then
        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
else
    JAVACMD=java
    if ! command -v java >/dev/null 2>&1
    then
        die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
fi

# Increase the maximum file descriptors if we can.
if ! "$cygwin" && ! "$darwin" && ! "$nonstop" ; then
    case $MAX_FD in #(
      max*)
        # In POSIX sh, ulimit -H is undefined. That's why the result is checked to see if it worked.
        # shellcheck disable=SC2039,SC3045
        MAX_FD=$( ulimit -H -n ) ||
            warn "Could not query maximum file descriptor limit"
    esac
    case $MAX_FD in  #(
      '' | soft) :;; #(
      *)
        # In POSIX sh, ulimit -n is undefined. That's why the result is checked to see if it worked.
        # shellcheck disable=SC2039,SC3045
        ulimit -n "$MAX_FD" ||
            warn "Could not set maximum file descriptor limit to $MAX_FD"
    esac
fi

# Collect all arguments for the java command, stacking in reverse order:
#   * args from the command line
#   * the main class name
#   * -classpath
#   * -D...appname settings
#   * --module-path (only if needed)
#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and GRADLE_OPTS environment variables.

# For Cygwin or MSYS, switch paths to Windows format before running java
if "$cygwin" || "$msys" ; then
    APP_HOME=$( cygpath --path --mixed "$APP_HOME" )

    JAVACMD=$( cygpath --unix "$JAVACMD" )

    # Now convert the arguments - kludge to limit ourselves to /bin/sh
    for arg do
        if
            case $arg in                                #(
              -*)   false ;;                            # don't mess with options #(
              /?*)  t=${arg#/} t=/${t%%/*}              # looks like a POSIX filepath
                    [ -e "$t" ] ;;                      #(
              *)    false ;;
            esac
        then
            arg=$( cygpath --path --ignore --mixed "$arg" )
        fi
        # Roll the args list around exactly as many times as the number of
        # args, so each arg winds up back in the position where it started, but
        # possibly modified.
        #
        # NB: a `for` loop captures its iteration list before it begins, so
        # changing the positional parameters here affects neither the number of
        # iterations, nor the values presented in `arg`.
        shift                   # remove old arg
        set -- "$@" "$arg"      # push replacement arg
    done
fi


# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'

# Collect all arguments for the java command:
#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and optsEnvironmentVar are not allowed to contain shell fragments,
#     and any embedded shellness will be escaped.
#   * For example: A user cannot expect ${Hostname} to be expanded, as it is an environment variable and will be
#     treated as '${Hostname}' itself on the command line.

set -- \
        "-Dorg.gradle.appname=$APP_BASE_NAME" \
        -jar "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" \
        "$@"

# Stop when "xargs" is not available.
if ! command -v xargs >/dev/null 2>&1
then
    die "xargs is not available"
fi

# Use "xargs" to parse quoted args.
#
# With -n1 it outputs one arg per line, with the quotes and backslashes removed.
#
# In Bash we could simply go:
#
#   readarray ARGS < <( xargs -n1 <<<"$var" ) &&
#   set -- "${ARGS[@]}" "$@"
#
# but POSIX shell has neither arrays nor command substitution, so instead we
# post-process each arg (as a line of input to sed) to backslash-escape any
# character that might be a shell metacharacter, then use eval to reverse
# that process (while maintaining the separation between arguments), and wrap
# the whole thing up as a single "set" statement.
#
# This will of course break if any of these variables contains a newline or
# an unmatched quote.
#

eval "set -- $(
        printf '%s\n' "$DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS" |
        xargs -n1 |
        sed ' s~[^-[:alnum:]+,./:=@_]~\\&~g; ' |
        tr '\n' ' '
    )" '"$@"'

exec "$JAVACMD" "$@"
```

## metadata.json
```json
{
  "name": "AmKa",
  "description": "Private end-to-end encrypted family messaging app for Android built on a zero-cost architecture.",
  "requestFramePermissions": [],
  "majorCapabilities": ["MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API"]
}
```

## settings.gradle.kts
```kotlin
pluginManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
    gradlePluginPortal()
  }
}

plugins { id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0" }

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
  repositories {
    google()
    mavenCentral()
  }
}

rootProject.name = "AmKa"

include(":app")
```
