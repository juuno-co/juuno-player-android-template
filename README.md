# Android signage player

Build a branded APK for direct installation or an Android App Bundle for Google Play. Gradle downloads the player library and its Android SDK settings from Juuno’s Maven repository. The example does not need a Juuno checkout, a GitHub token or a Firebase project.

## Start here

1. Install JDK 21, Android SDK Platform 36 and Android SDK Build Tools. Set `ANDROID_HOME` or open `src` in Android Studio.
2. For an existing app, follow the [migration checklist](CUSTOMIZATION.md#move-an-existing-app) before you build.
3. Edit [brand-config.properties](src/whitelabel-player/src/main/brand-config.properties). Replace the [launcher icons, splash logo and TV banner](BRANDING.md).
4. Build a debug APK from the repository root.

```sh
cd src
./gradlew :whitelabel-player:assembleDebug
```

Find it under `whitelabel-player/build/outputs/apk/debug/`. Use a test device without the production app. Debug and release builds use the same application ID and can have different signing certificates.

## Ship and update

Follow the [signing and release instructions](CUSTOMIZATION.md#sign-a-release). An unsigned release will build successfully. Android cannot install it until you sign it.

For routine updates, set `playerCatalogVersion` in [gradle.properties](src/gradle.properties) to the version in the release notes. Review any required tooling changes. Increase your app’s own version code, build, sign and test an update over your previous release.
