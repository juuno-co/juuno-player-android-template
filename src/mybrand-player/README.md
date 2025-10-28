# MyBrand Player - Example White Label App

This is a complete, working example of a white-label Android TV player app. Use this as a template for creating your own branded player.

## Quick Customization Guide

### 1. Application ID & Player URL

Edit `build.gradle.kts`:

```kotlin
applicationId = "com.yourbrand.player.android"  // Change this!
```

Edit `src/[SOURCE_FOLDER]/res/values/strings.xml`:

```xml
<string name="PLAYER_URL" translatable="false">https://player.yourdomain.com/</string>
```

### 2. App Name

Edit `src/[SOURCE_FOLDER]/res/values/strings.xml`:

```xml
<string name="APP_NAME" translatable="false">YourBrandName</string>
```

### 3. Brand Colors

Edit `src/[SOURCE_FOLDER]/res/values/colors.xml`:

```xml
<color name="colorPrimary">#YourHexColor</color>
<color name="colorPrimaryDark">#YourHexColor</color>
<color name="colorAccent">#YourHexColor</color>
```

### 4. Images & Icons

Replace these files with your branding:

| File                           | Description        | Size      |
| ------------------------------ | ------------------ | --------- |
| `res/drawable/banner.png`      | TV launcher banner | 320×180px |
| `res/drawable/logo_splash.png` | Splash screen logo | 512x512px |
| `res/mipmap-hdpi/icon.png`     | App icon           | 72x72px   |
| `res/mipmap-mdpi/icon.png`     | App icon           | 48x48px   |
| `res/mipmap-xhdpi/icon.png`    | App icon           | 96x96px   |
| `res/mipmap-xxhdpi/icon.png`   | App icon           | 144x144px |
| `res/mipmap-xxxhdpi/icon.png`  | App icon           | 192x192px |

**Delete all `REPLACE_*.png` placeholder files after adding your images.**

## Building Your App

```bash
# From repository root
./gradlew mybrand-player:assembleDebug    # Debug build
./gradlew mybrand-player:assembleRelease  # Release build
```

Output APK: `mybrand-player/build/outputs/apk/release/MyBrandPlayer-release-v19_1.0.19.apk`

## What This Module Contains

- **AndroidManifest.xml** - App configuration pointing to core activities
- **res/values/** - Strings, colors, themes (YOUR BRANDING)
- **res/drawable/** - Logos and graphics (YOUR BRANDING)
- **res/mipmap-\*/** - App icons (YOUR BRANDING)
- **build.gradle.kts** - Build configuration

## What This Module Does NOT Contain

All the actual app code lives in the `core` module. This module only contains:

- Your branding (colors, images, app name)
- Your configuration (app ID, player URL)
- Android manifest that references core activities

This separation means you get automatic updates to the core player functionality while keeping your branding separate.

## Creating Your Own Player

### Option 1: Rename This Module

```bash
# Rename directory
mv mybrand-player yourbrand-player

# Update settings.gradle.kts
# Change: include ':mybrand-player'
# To:     include ':yourbrand-player'

# Update files in your renamed module as described above
```

### Option 2: Copy This Module

```bash
# Copy entire directory
cp -r mybrand-player yourbrand-player

# Follow same steps as Option 1
```

## Dependencies

This module depends on:

- **core** - The shared player library (automatically updated)

When you build your player, Gradle automatically includes the core library.

## Publishing to App Stores

### Google Play Store

1. Build signed release APK (Android Studio → Build → Generate Signed Bundle)
2. Create Google Play Developer account
3. Upload APK
4. Fill in store listing
5. Submit for review

### Amazon App Store

1. Build signed release APK
2. Create Amazon Developer account
3. Submit APK through Amazon Console
4. Fill in Fire TV specific details
5. Submit for review

## Getting Updates

When updates are released to the core library:

```bash
git fetch template
git merge v1.0.20  # Or whatever version tag
```

Your branding stays intact, core functionality gets updated.

## Need Help?

See the main [CUSTOMIZATION.md](../../CUSTOMIZATION.md) for detailed instructions.

---

**This is a working example** - you can build and run this module as-is to see how it works before customizing.
