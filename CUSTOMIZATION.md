# Customization Guide

Complete step-by-step guide to customizing the white-label Android TV player with your brand.

## Prerequisites

- Android Studio (latest version)
- Android SDK 21+ installed
- Java 17
- Git (for cloning and updates)
- Your branding assets ready (see [BRANDING.md](BRANDING.md))

## Step 1: Configure Your Brand

### 1.1 Application ID

Edit `src/whitelabel-player/build.gradle.kts`:

```kotlin
android {
    namespace = "com.yourbrand.player.android"  // Change this

    defaultConfig {
        applicationId = "com.yourbrand.player.android"  // Change this
        versionCode = 19
        versionName = "1.0.19"
        // ...
    }
}
```

**Important:** Your `applicationId` must be:

- Unique across all apps in the app store
- In reverse domain notation (e.g., `com.acme.signage.android`)
- Never published before under a different brand

### 1.2 App Name and Player URL

Edit `src/whitelabel-player/src/main/res/values/strings.xml`:

```xml
<resources>
    <!-- Your brand name (shown in launcher, notifications) -->
    <string name="APP_NAME" translatable="false">YourBrand Player</string>

    <!-- Your player URL -->
    <string name="PLAYER_URL" translatable="false">https://player.yourdomain.com/</string>

    <!-- WebViewActivity class (update with your package) -->
    <string name="CLASS_WEBVIEW_ACTIVITY" translatable="false">com.yourbrand.player.android.app.WebViewActivity</string>
</resources>
```

## Step 2: Update Package Names (Optional)

You can optionally rename the package in the wrapper activities to match your `applicationId`.

**Option A: Manual Rename (Android Studio)**

1. Right-click on `src/whitelabel-player/src/main/java/com/whitelabel` in Android Studio
2. Select Refactor → Rename
3. Change `whitelabel` to `yourbrand`
4. Update all references

**Option B: Manual File Move**

```bash
cd src/whitelabel-player/src/main/java/com
mv whitelabel yourbrand
```

Then edit each `.kt` file to update the package declaration:

`MainActivity.kt`, `WebViewActivity.kt`:

```kotlin
package com.yourbrand.player.android.app  // Update this line

// Rest of file stays the same
```

If you renamed the package, update the class reference in `src/whitelabel-player/src/main/res/values/strings.xml`:

```xml
<resources>
    <!-- WebViewActivity class (update with your package) -->
    <string name="CLASS_WEBVIEW_ACTIVITY" translatable="false">com.yourbrand.player.android.app.WebViewActivity</string>
</resources>
```

And update ProGuard rules in `src/whitelabel-player/proguard-rules.pro`:

```proguard
# Keep WebViewActivity - resolved by class name string
-keep class com.yourbrand.player.android.app.WebViewActivity { *; }
```

## Step 3: Replace Branding Assets

See [BRANDING.md](BRANDING.md) for detailed asset specifications.

### App Icons (5 densities required)

```bash
cd src/whitelabel-player/src/main/res

# Replace with your icons
cp /path/to/your/icon-48.png mipmap-mdpi/icon.png
cp /path/to/your/icon-72.png mipmap-hdpi/icon.png
cp /path/to/your/icon-96.png mipmap-xhdpi/icon.png
cp /path/to/your/icon-144.png mipmap-xxhdpi/icon.png
cp /path/to/your/icon-192.png mipmap-xxxhdpi/icon.png
```

### Splash Logo

```bash
# Splash screen logo (512×512px PNG with transparency)
cp /path/to/your/splash-logo.png drawable/logo_splash.png
```

### TV Banner

```bash
# Android TV launcher banner (320×180px PNG)
cp /path/to/your/banner.png drawable/banner.png
```

**Tip:** Use [Icon Kitchen](https://icon.kitchen) to generate all icon densities from one source image.

## Step 3.5: Configure Firebase (Optional)

If you want to use Firebase services (Crashlytics, Analytics, etc.), you need to add your own `google-services.json` configuration file.

### Setting Up Firebase

1. **Create a Firebase project** at [Firebase Console](https://console.firebase.google.com/)

2. **Add an Android app** to your project:
   - Package name: Use your `applicationId` (e.g., `com.yourbrand.player.android`)
   - App nickname: Your brand name
   - Debug signing certificate: Optional (recommended for dev)

3. **Download `google-services.json`** from Firebase Console

4. **Place the file** in your player module:
   ```bash
   cp ~/Downloads/google-services.json src/whitelabel-player/google-services.json
   ```

### Security Warning

**NEVER commit `google-services.json` to public repositories!**

The file contains sensitive credentials including:
- API keys
- Project identifiers
- App identifiers

The `.gitignore` is already configured to exclude this file. If you accidentally commit it:
1. Remove the file from git history
2. Rotate your API keys in Firebase Console
3. Restrict API key usage in Google Cloud Console

### Template Reference

See `google-services.json.template` in this directory for the expected file structure. Replace all `YOUR_*` placeholders with your actual Firebase credentials.

### API Key Restrictions (Recommended)

After setting up Firebase, restrict your API key in [Google Cloud Console](https://console.cloud.google.com/apis/credentials):

1. Find your Firebase API key
2. Click to edit restrictions
3. Under "Application restrictions", select "Android apps"
4. Add your package name and SHA-1 fingerprint
5. Under "API restrictions", limit to only the APIs you use

## Step 4: Build and Test

Now that you've customized your brand, it's time to build and test!

See the **🛠️ Building** section in [README.md](README.md#-building) for complete instructions on:

- Setting up `local.properties` with Android SDK path
- Build commands (clean, debug, release)
- Installing on Fire TV or Android TV devices
- Verification checklist

**Quick build:**

```bash
cd src
./gradlew whitelabel-player:assembleDebug
./gradlew whitelabel-player:installDebug  # If device connected via ADB
```

## Step 5: Build Release APK

Ready to publish? You need a signed release build.

See the **Build Signed Release APK** section in [README.md](README.md#build-signed-release-apk) for:
- Generating your signing keystore (one-time setup)
- Signing via Android Studio or Gradle
- Keystore security best practices

**Quick release build:**
```bash
cd src
./gradlew whitelabel-player:assembleRelease
```

## Step 6: Publish to App Stores

Ready to publish your branded app!

See the **📦 Publishing to App Stores** section in [README.md](README.md#-publishing-to-app-stores) for complete instructions on:
- Google Play Store submission process and required assets
- Amazon App Store submission process and required assets
- App store listing preparation tips

Both stores require:
- Signed release APK (from Step 5)
- App icon (512×512px)
- Screenshots
- App description and details

## Advanced: Troubleshooting

### Build Errors

**Error:** `Unresolved reference: whitelabel`

- **Fix:** You renamed the package but missed updating imports in wrapper activities

**Error:** `CLASS_WEBVIEW_ACTIVITY not found`

- **Fix:** Update `CLASS_WEBVIEW_ACTIVITY` in `strings.xml` to match your new package name

**Error:** `Duplicate class` or `conflicting providers`

- **Fix:** Ensure your `applicationId` is unique and different from any installed app

### Runtime Errors

**Error:** "Configuration Error" dialog on launch

- **Fix:** Verify `CLASS_WEBVIEW_ACTIVITY` matches your actual class name exactly
- Check ProGuard rules include your WebViewActivity class

**Error:** Blank screen or URL not loading

- **Fix:** Verify `PLAYER_URL` is correct and accessible
- Check device internet connection
- Review logcat for network errors

### Asset Issues

**Problem:** Icons appear pixelated

- **Fix:** Ensure you provided all 5 density sizes (don't duplicate one size)

**Problem:** Splash logo cut off or wrong size

- **Fix:** Use exactly 512×512px PNG with transparency
- Keep important content in center 80% of canvas

**Problem:** TV banner text unreadable

- **Fix:** Use larger text, higher contrast, test from 10 feet away

## Updating Your App

When core library updates are released:

```bash
# Add template repository as remote (first time only)
git remote add template <template-repo-url>

# Fetch updates
git fetch template

# Merge specific version
git merge v1.0.20  # Or latest version tag

# Resolve conflicts (usually only in build.gradle.kts, strings.xml, colors.xml)
# Your branding files take precedence over template examples
```

**Never modify files in `src/core/`** - these receive automatic updates.

## Best Practices

1. **Version Control:** Commit after each step to track changes
2. **Test Thoroughly:** Test on actual Fire TV hardware, not just emulators
3. **Asset Quality:** Use high-quality source assets, optimize file sizes
4. **Keystore Security:** Store signing keys securely, back them up
5. **Documentation:** Document your specific customizations
6. **Update Regularly:** Merge core library updates for bug fixes and features

## Need Help?

- Check [BRANDING.md](BRANDING.md) for asset specifications
- Review [README.md](README.md) for project overview
- Search existing issues in the repository
- Open a new issue with specific error messages and steps to reproduce

---

**Ready to customize?** Start with Step 1 and work through each section carefully. Test frequently!
