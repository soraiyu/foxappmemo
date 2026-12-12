# FoxAppMemo

A fully offline Android app for tracking, rating, and annotating your installed apps.

---

## Download

[<img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png" alt="Get it on F-Droid" height="80">](https://f-droid.org/packages/com.rtneg.foxappmemo/)

Or download the signed APK from [GitHub Releases](../../releases).

#### Obtainium

Install and receive automatic update notifications directly from GitHub Releases using [Obtainium](https://github.com/ImranR98/Obtainium).

[<img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="54">](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.rtneg.foxappmemo%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fsoraiyu%2Ffoxappmemo%22%2C%22author%22%3A%22soraiyu%22%2C%22name%22%3A%22FoxAppMemo%22%2C%22preferredApkIndex%22%3A0%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Afalse%2C%5C%22fallbackToOlderReleases%5C%22%3Atrue%2C%5C%22filterReleaseTitlesByRegEx%5C%22%3A%5C%22%5C%22%2C%5C%22filterReleaseNotesByRegEx%5C%22%3A%5C%22%5C%22%2C%5C%22verifyLatestTag%5C%22%3Afalse%2C%5C%22dontSortReleasesList%5C%22%3Afalse%2C%5C%22useLatestAssetDateAsReleaseDate%5C%22%3Afalse%2C%5C%22trackOnly%5C%22%3Afalse%2C%5C%22versionDetection%5C%22%3Atrue%2C%5C%22releaseTitleAsVersion%5C%22%3Afalse%2C%5C%22castNonInstallableLinksAsDownloadLinks%5C%22%3Afalse%2C%5C%22autoApkFilterByArch%5C%22%3Atrue%2C%5C%22appName%5C%22%3A%5C%22%5C%22%2C%5C%22shizukuPretendToBeGooglePlay%5C%22%3Afalse%2C%5C%22allowInsecure%5C%22%3Afalse%2C%5C%22exemptFromBackgroundUpdates%5C%22%3Afalse%2C%5C%22skipUpdateNotifications%5C%22%3Afalse%2C%5C%22about%5C%22%3A%5C%22%5C%22%7D%22%2C%22apkFilterRegEx%22%3A%22app-release%5C%5C.apk%22%2C%22overrideSource%22%3Anull%7D)

Alternatively, import [`obtainium_config.json`](obtainium_config.json) directly in Obtainium via **Add App → Import** to add FoxAppMemo with the correct settings.

---

## Features

- **Auto-register installs** – newly installed apps are added to your memo list automatically as _Trying_; when you uninstall an app, a notification asks how it was so you can rate it with one tap (can be turned off in About)
- **Browse installed apps** – pick any app from the on-device list and add it to your memo list with one tap
- **Memos** – attach a free-text note to any app
- **Simple ratings** – three-level rating: 自分向きじゃない / ふつう / 好き
- **Status labels** – _Trying / Main / Avoid / Blacklist / Reconsider_
- **Tags** – create tags on the fly and filter by multiple tags at once; app genre is auto-detected from the OS and pre-filled as a tag
- **Filters** – search by name or package name, filter by status, tags, and specific rating values via chips
- **JSON export** – save your full memo list as a pretty-printed JSON file using the Storage Access Framework (you choose the destination)
- **Swipe to delete** with confirmation
- **Material You / Material 3** design with a warm fox-inspired colour palette

---

## Privacy

- **No internet permission** – the app never makes any network requests
- All data is stored locally in a Room (SQLite) database on your device
- The only permissions declared are `QUERY_ALL_PACKAGES` (required on Android 11+ to enumerate installed apps) and `POST_NOTIFICATIONS` (for the uninstall rating prompt)

---

## Screenshots

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/01.jpg" width="270" alt="App list"> <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/02.jpg" width="270" alt="Memo detail"> <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/03.jpg" width="270" alt="Filters">

---

## Build from source

### Option A — GitHub Actions (recommended, no local setup needed)

The repository includes a CI workflow (`.github/workflows/build.yml`) that builds
a debug APK automatically on every push and pull request.

#### 1. Enable GitHub Actions for this repository

> Required **only once** by the repository owner.

1. Open the repository on GitHub.
2. Go to **Settings → Actions → General**.
3. Under **Actions permissions**, select **Allow all actions and reusable workflows**.
4. Under **Workflow permissions**, select **Read and write permissions**.
5. Click **Save**.

#### 2. Approve the first workflow run (if prompted)

If you see a yellow banner saying _"This workflow requires approval"_:

1. Click the **[Actions tab](../../actions)**.
2. Find the run named **"Build APK"** with status _"Action required"_.
3. Click **Review pending deployments** (or open the run and click **Approve and run**).

#### 3. Download the APK

Once the workflow finishes (green check-mark ✅):

1. Click the **[Actions tab](../../actions)** and open the latest **"Build APK"** run.
2. Scroll to the **Artifacts** section at the bottom.
3. Click **app-debug** to download the ZIP — it contains `app-debug.apk`.

You can also trigger a build at any time from **Actions → Build APK → Run workflow**.

---

### Option B — Build locally

#### Requirements

| Tool | Version |
|------|---------|
| JDK | 17 |
| Android SDK | Platform 35, Build-Tools 35.x |

```bash
git clone https://github.com/soraiyu/foxappmemo.git
cd foxappmemo
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

Release build (unsigned):

```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release-unsigned.apk
```

### Run tests

```bash
./gradlew :app:test
```

See [FDROID.md](FDROID.md) for signing instructions and the F-Droid build recipe.

---

## Tech stack

| Layer | Library |
|-------|---------|
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose |
| Database | Room |
| DI | Hilt |
| Serialization | Kotlinx Serialization |
| Async | Kotlin Coroutines / Flow |

---

## License

MIT
