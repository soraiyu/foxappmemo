# F-Droid Build Notes

This document describes how to reproduce a reproducible / F-Droid-compatible build of **FoxAppMemo** and how to submit it to F-Droid.

---

## Why F-Droid submission makes sense

FoxAppMemo is a strong candidate for F-Droid because it meets all core requirements:

| Requirement | Status |
|---|---|
| Free and Open Source (MIT) | ✅ |
| No proprietary SDKs | ✅ (AndroidX / Jetpack only) |
| No Firebase / Play Services / Analytics | ✅ |
| No INTERNET permission | ✅ |
| No ads or in-app purchases | ✅ |
| Reproducible build from source | ✅ |
| Fastlane metadata present | ✅ |

---

## How to submit to F-Droid

1. **Open a Request for Packaging (RFP)** on the F-Droid issue tracker:  
   <https://gitlab.com/fdroid/rfp/-/issues/new>  
   Use the provided template and include the source URL and a brief description.

2. **Wait for a packager** to pick up the request. You can also write the build recipe yourself and open a merge request against [fdroid/fdroiddata](https://gitlab.com/fdroid/fdroiddata).

3. **The build recipe** (`metadata/com.rtneg.foxappmemo.yml`) for fdroiddata should look like the fragment in the [F-Droid metadata](#f-droid-metadata) section below.

   **Important:** because the Android application ID changed from `com.soraiyu.foxappmemo` to `com.rtneg.foxappmemo`, F-Droid will treat this as a **new package/listing**, not an update of the old one. Existing users will **not** receive an automatic update via F-Droid, and app data cannot be migrated automatically between these two package names.

4. **Add screenshots** to `fastlane/metadata/android/en-US/images/phoneScreenshots/` (and `ja-JP/images/phoneScreenshots/`) in the repository. F-Droid will pick them up automatically via the fastlane supply format. Without screenshots the store listing will appear bare.

5. **Add an app icon** at `fastlane/metadata/android/en-US/images/icon.png` (512 × 512 px) for the F-Droid listing.

---

## Locales included in fastlane metadata

| Locale | Path |
|---|---|
| English (en-US) | `fastlane/metadata/android/en-US/` |
| Japanese (ja-JP) | `fastlane/metadata/android/ja-JP/` |

---

## Requirements

| Tool | Version |
|------|---------|
| JDK | 17 (temurin or adoptium) |
| Android SDK | Platform 35, Build-Tools 35.x |
| Gradle (wrapper) | 8.x (provided via `gradlew`) |

No NDK or CMake is required.

---

## Permissions

The only declared permission is:

```xml
<uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />
```

This is needed on Android 11+ to enumerate installed applications via `PackageManager`.

**There is no `INTERNET` permission.** The app never makes network requests; all data is stored locally in a Room (SQLite) database.

---

## Build from source

```bash
# Clone the repository
git clone https://github.com/soraiyu/foxappmemo.git
cd foxappmemo

# Build a release APK (unsigned)
./gradlew :app:assembleRelease

# The APK is written to:
#   app/build/outputs/apk/release/app-release-unsigned.apk
```

### Signed release (optional)

```bash
# Generate a signing key if you don't have one
keytool -genkey -v \
  -keystore release.jks \
  -alias foxappmemo \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000

# Sign with apksigner (part of Android build-tools)
apksigner sign \
  --ks release.jks \
  --ks-key-alias foxappmemo \
  --out app-release-signed.apk \
  app/build/outputs/apk/release/app-release-unsigned.apk
```

---

## Signing key custody

The release signing key is a single point of failure for **all**
distribution channels: F-Droid distributes the developer-signed APK
(see `AllowedAPKSigningKeys` in fdroiddata), and GitHub Releases use
the same key.

- The keystore exists **only** as GitHub Actions Secrets in this
  repository (`ANDROID_KEYSTORE_BASE64` and the related secrets).
- The keystore-generation workflow deletes the local `release.jks`
  after registering the secrets, and GitHub Secrets are write-only —
  the keystore **cannot be read back** from this repository.
- Whether a separate backup was taken when the key was generated
  (March 2026) is **unconfirmed**. If none exists, the key can no
  longer be exported or recovered.
- Losing the key or the secrets means no further updates can be
  published on any channel, including F-Droid.
- Verified 2026-12-07: the certificate SHA-256 of the published
  v1.2.2 APK matches the `AllowedAPKSigningKeys` entry in fdroiddata.

Treat the repository's Secrets as the key itself. In particular, do
**not** re-run the keystore-generation workflow: it replaces the
secrets with a fresh keystore, which would break updates for every
installed user.

---

## Run unit tests

```bash
./gradlew :app:test
```

---

## F-Droid metadata

Fastlane supply metadata lives in `fastlane/metadata/android/`.  
The F-Droid build recipe should point at the root of this repository.

Suggested F-Droid `metadata/com.rtneg.foxappmemo.yml` fragment:

```yaml
Categories:
  - Utilities
License: MIT
SourceCode: https://github.com/soraiyu/foxappmemo
IssueTracker: https://github.com/soraiyu/foxappmemo/issues

Builds:
  - versionName: '1.2.0'
    versionCode: 3
    commit: v1.2.0
    subdir: app
    gradle:
      - yes
```

---

## Anti-features

None declared. The app:

- requires no network access
- collects no analytics or telemetry
- stores all data on-device only
- has no ads or in-app purchases
