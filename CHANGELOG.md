# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.4.1] - 2026-12-13

### Added

- "How to use" in About replays the onboarding introduction

### Fixed

- Onboarding now shows again after a reinstall: its flag moved to a
  preferences file excluded from Auto Backup (previously the backed-up
  flag made a fresh install look already-onboarded)

### Changed

- Build toolchain generation update: Gradle 9.9.3, AGP 9.5.3 (built-in
  Kotlin), Kotlin 2.4.10, KSP 2.3.15, Hilt 2.61, Compose BOM 2026.12.00,
  compileSdk 37.1 (targetSdk unchanged at 35), kotlinx-serialization 1.13.0,
  navigation-compose 2.10.2. No user-facing behavior change intended.

## [1.4.0] - 2026-12-13

### Added

- Simplified Chinese （简体中文） and Traditional Chinese （繁體中文）
  localization, including the store listing
- About screen now links to the sister fox app KyuubiMask, the MIT
  license and the source code, and shows the app icon and version
- Onboarding explains auto-registering installs and the uninstall
  rating notification
- Dependabot (weekly, Gradle + GitHub Actions) and a `ci-latest`
  prerelease with the latest debug APK

### Changed

- Fox palette unified with KyuubiMask on the icon orange `#F6882D`
  (light and dark themes; dynamic colour is now opt-in)
- Development builds are now named `-dev`: package
  `com.rtneg.foxappmemo.dev`, version suffix `-dev`, app label
  "FoxAppMemo-dev", so they install alongside the release build.
  The `ci-latest` download is renamed to `foxappmemo-dev.apk`

## [1.3.0] - 2026-12-12

### Added

- Auto-register newly installed apps as "trying" so a memo exists without
  having to remember to add one; reinstalls keep the existing memo/rating
- On uninstall, a notification asks how the app was, with one-tap rating
  actions （自分向きじゃない / ふつう / 好き）; rating "not for me" moves an
  untouched record to "avoid". Can be turned off in About

## [1.2.2] - 2026-04-16

### Changed

- Disabled Gradle dependency metadata in APK/bundle for F-Droid signing block compatibility

### Added

- Added workflow to retrieve APK signing certificate hash

## [1.2.1] - 2026-04-12

### Fixed

- Release workflow now correctly builds and signs the release APK using keystore secrets

## [1.2.0] - 2026-04-11

### Changed

- Package renamed from `com.soraiyu.foxappmemo` to `com.rtneg.foxappmemo`
- Release workflow (`release.yml`) added with `workflow_dispatch` and version input
- Release workflow updated to accept both `vX.Y.Z` and `X.Y.Z` semantic version input formats

## [1.1.0] - 2026-04-07

### Changed

- F-Droid metadata and fastlane supply metadata added (ja-JP locale, screenshot directories)
- versionName values are now formatted according to semantic versioning

## [1.0.0] - 2026-04-05

### Added

- Initial release of FoxAppMemo
- App management screen: add, edit, and delete records for installed apps
- Status tracking per app (e.g. using, stopped, uninstalled)
- 3-option rating system (自分向きじゃない / ふつう / 好き)
- Tag support with auto-detection from app category
- Search and filter by status, tag, and rating
- Installed apps picker: browse device apps with icons when adding a record
- App icons loaded from PackageManager displayed in lists and detail screens
- Share-intent support: receive app info shared from other apps
- Export app records as JSON via Storage Access Framework
- First-launch onboarding screen
- English and Japanese (日本語) localization (i18n)
