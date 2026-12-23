# Configure your Android player

Edit `src/whitelabel-player/src/main/brand-config.properties`. Keep the file in UTF-8.

```properties
brand.applicationId=com.example.signage
brand.name=Example Signage
brand.playerUrl=https://player.example.com/
brand.artifactName=ExamplePlayer
```

The app ID identifies the installed app. The player URL must point to your working player domain. The artifact name is the filename prefix for your APK and AAB. Use letters, digits, underscores or hyphens. The build generates the launcher class and auto-start setting from the application ID.

Replace the images listed in [the branding guide](BRANDING.md). The splash background uses `colorBackground` in `src/whitelabel-player/src/main/res/values/colors.xml`.

## Move an existing app

1. Keep your current project, previous signed APK and original signing material. Record the application ID, launcher component, signing certificate and highest version code across your distribution channels.
2. Start from a fresh copy of this example. Copy your original application ID, app name and player URL into the properties above. Bring across the images and colours. Review any custom code separately. The library replaces the old copy of `src/core`.
3. Check the launcher name. The example uses `<applicationId>.app.MainActivity`. If you previously used a different class package, check launcher shortcuts, auto-start and device management rules before rollout.
4. In `src/gradle.properties`, set `appVersionCode` above all previous uploads and choose your own `appVersionName`. The catalog version selects Juuno’s library and SDK settings independently.
5. Sign using your existing release process. If Google manages your app signing key, your upload key alone cannot produce a matching direct-install update. See [Play App Signing](https://support.google.com/googleplay/android-developer/answer/9842756).
6. Test a signed update on a paired device through the original distribution channel. Check pairing, offline playback and boot. Stop if the signature differs. Do not uninstall or clear data to make the update pass.

## Sign a release

Use Android Studio’s **Generate Signed Bundle or APK** with the appropriate key. For command-line builds you can configure `src/whitelabel-player/keystore.properties` locally. Keep this file and the keystore out of Git.

```properties
storeFile=/absolute/path/to/your.keystore
storePassword=your-store-password
keyAlias=your-key-alias
keyPassword=your-key-password
```

From `src`, run the task for your channel. Both tasks use the configured key. If you have separate app signing and upload keys, sign each output with the appropriate key.

```sh
./gradlew :whitelabel-player:assembleRelease
./gradlew :whitelabel-player:bundleRelease
```

The named APK is in `whitelabel-player/build/outputs/apk/release/`. The named AAB is in `whitelabel-player/build/outputs/aab/release/`. Without signing settings these files are unsigned. Check the APK with `apksigner verify --print-certs` and the bundle with `jarsigner -verify -verbose -certs` before distribution.
