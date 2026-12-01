# 🧩 app-patches

Personal [Morphe](https://morphe.software) patches for Android apps I use.

## ❓ About

Small patches for apps I use, built with the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template).
This project is not affiliated with or endorsed by the Morphe project.

Currently supported:

- **Bandcamp** (`com.bandcamp.android`, tested on 3.3.6)
  - **Open artist links**: `artist.bandcamp.com/album/…` and `/track/…` links open in the app. The app
    only registers `bandcamp.com`, so these links normally open in the browser.
  - **Remove play limits**: disables purchase nagging and playback limits for tracks that are not purchased.

### Credits

- **Remove play limits** is based on the patch of the same name from
  [De-Vanced](https://github.com/RookieEnough/De-Vanced) by RookieEnough, which was forked from
  [ReVanced](https://github.com/ReVanced/revanced-patches). Thanks to both!
- Built on the [Morphe](https://github.com/MorpheApp) patcher and patches template.

### How to use these patches

Click the button below, or manually add this repo url to Morphe Manager: https://github.com/joshg253/app-patches

<a href="https://morphe.software/add-source?github=joshg253/app-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->
> **[v1.0.0-dev.1](https://github.com/joshg253/app-patches/releases/tag/v1.0.0-dev.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Bandcamp**](PATCHES.md#bandcamp-combandcampandroid) | 2 | `3.3.6` | [`com.bandcamp.android`](https://play.google.com/store/apps/details?id=com.bandcamp.android) |
<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.
- The patcher is downloaded from the Morphe GitHub Packages registry, which needs a GitHub token with
  `read:packages`. Provide it to Gradle as `GITHUB_ACTOR` and `GITHUB_TOKEN` (or `gpr.user` and `gpr.key`).
- Building also needs the Android SDK (`ANDROID_HOME`) and Java 21.
- Keep your APK signing keystore safe and out of git. Patched apps can only be updated in place
  when they are signed with the same key.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

app-patches is licensed under the [GNU General Public License v3.0](LICENSE).
Parts are adapted from other GPLv3 projects, see [Credits](#credits).
