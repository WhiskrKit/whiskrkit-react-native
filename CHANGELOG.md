# Changelog

All notable changes to the WhiskrKit React Native wrapper are listed here.
Versions follow [Semantic Versioning](https://semver.org). From 0.4.0 they no
longer mirror the native SDK version; each release lists the versions it requires.

Add a line under **Unreleased** in each pull request. When releasing, rename
**Unreleased** to the new version and date, and start a new empty section.

## Unreleased

## 0.5.0 - 2026-12-31

Requires whiskrkit-swift 0.3.2: set the `:version` of `spm_pkg` to `0.3.2` in
your Podfile. Android still uses whiskrkit-android 0.3.0.

### Added

- `fontFamily` in `WhiskrKitTheme`: use a font that is bundled in your app for
  the survey text on iOS and Android.

### Fixed

These come with whiskrkit-swift 0.3.2 and only affect iOS:

- Score buttons, thumbs and the text field stay readable when the survey's
  background doesn't match the device's light or dark mode.
- `secondaryText` is drawn exactly as given. It was shown at half opacity, so
  surveys with their own `secondaryText` now show stronger subtitles.
- The title and subtitle at the top of full-screen surveys use the theme's colors.

## 0.4.0 - 2026-12-31

Still requires whiskrkit-swift 0.3.1 and whiskrkit-android 0.3.0.

### Added

- `setTheme`: set the colors and corner radii of surveys on iOS and Android,
  with separate colors for dark mode. `setTheme(null)` restores the default look.

### Changed

- On Android, surveys without a theme are now black and white, like on iOS.
  They used Material's default purple before.

### Fixed

- On Android, surveys now follow the system's dark mode. They always used light
  colors before.

## 0.3.1 - 2026-12-29

No changes to the JavaScript API.

- Requires whiskrkit-swift 0.3.1, which adds a privacy manifest
  (`PrivacyInfo.xcprivacy`). It declares the SDK's use of `UserDefaults` and the
  data it collects, and Xcode includes it in your app's privacy report. Set the
  `:version` of `spm_pkg` to `0.3.1` in your Podfile. Android still uses
  whiskrkit-android 0.3.0.

## 0.3.0 - 2026-11-23

Mirrors native SDK version 0.3.0. No changes to the JavaScript API.

- Requires whiskrkit-swift 0.3.0 and whiskrkit-android 0.3.0. Those versions
  render the rating metric the server sends with scale questions (NPS, CSAT,
  CES or custom): fixed colors per metric with an outline on the selected
  score, translated end labels under the scale, stars for 1 to 5 ratings shown
  as stars, and buttons that grow with the text size. No app changes are
  needed. Scale questions from a server without metrics show the neutral
  selected color instead of the old red to green gradient.
- The native SDKs now send `X-WhiskrKit-SDK` with their platform and version,
  for example `ios/0.3.0`. It names the native SDK, not this wrapper.

### Fixed

- On iOS, deselecting a scale rating (tapping the selected score again) no
  longer submits the old score. Fixed in whiskrkit-swift 0.3.0.

## 0.2.0 and earlier

Not recorded here; see the git history and the release tags.
