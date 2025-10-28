# White Label Player - Customization Guide

This guide will help you customize the Android Player app with your own branding.

## Overview

This is a white-label Android TV player application that you can customize with your own branding and publish to Google Play Store or Amazon App Store under your own brand.

## Prerequisites

- Android Studio (latest version recommended)
- Basic understanding of file management
- Your branding assets (logo, icons, colors)
- A player URL where your content is hosted

## Quick Start (5 Steps)

### Step 1: Clone or Fork This Repository

```bash
git clone <this-repository-url>
cd android-player-template
```

### Step 2: Choose Your Flavor Name

Decide on a lowercase name for your brand (e.g., `acmesignage`, `mybrand`, `companyname`).

For this guide, we'll use `mybrand` as an example. You can either:

- **Option A**: Customize the existing `mybrand` folder directly
- **Option B**: Copy `mybrand` to your own flavor name (e.g., `acmesignage`)

```bash
# Option B: Create your own flavor
cp -r src/app/src/mybrand src/app/src/acmesignage
```

### Step 3: Edit Configuration File

Edit the `brand-config.properties` file in your flavor directory:

**Location**: `src/app/src/[yourflavor]/brand-config.properties`

```properties
# Your unique application identifier (MUST be unique in app stores)
brand.applicationId=com.yourcompany.player.android

# Your player URL (where content is loaded from)
brand.playerUrl=https://player.yourdomain.com/
```

**IMPORTANT**:

- `brand.applicationId` must be unique across all apps in the app store
- Use reverse domain notation (e.g., `com.acme.signage.android`)
- Never use an applicationId that's already published

### Step 4: Update Branding Assets

#### A. Edit App Name

Edit: `src/app/src/[yourflavor]/res/values/strings.xml`

```xml
<string name="APP_NAME" translatable="false">YourBrandName</string>
```

#### B. Update Colors

Edit: `src/app/src/[yourflavor]/res/values/colors.xml`

Replace the color values with your brand colors:

```xml
<!-- Primary brand colors -->
<color name="colorPrimary">#YourHexColor</color>
<color name="colorPrimaryDark">#YourHexColor</color>
<color name="colorAccent">#YourHexColor</color>
```

#### C. Replace Images

Replace the placeholder image files with your actual branding:

| File Location                  | Description        | Recommended Size                   |
| ------------------------------ | ------------------ | ---------------------------------- |
| `res/drawable/banner.png`      | TV launcher banner | 320×180px                          |
| `res/drawable/logo_splash.png` | Splash screen logo | 512x512px (transparent background) |
| `res/mipmap-hdpi/icon.png`     | App icon (hdpi)    | 72x72px                            |
| `res/mipmap-mdpi/icon.png`     | App icon (mdpi)    | 48x48px                            |
| `res/mipmap-xhdpi/icon.png`    | App icon (xhdpi)   | 96x96px                            |
| `res/mipmap-xxhdpi/icon.png`   | App icon (xxhdpi)  | 144x144px                          |
| `res/mipmap-xxxhdpi/icon.png`  | App icon (xxxhdpi) | 192x192px                          |

**Delete** all files starting with `REPLACE_` after you've added your images.

## Building Your App

### Build APK

```bash
# Build debug version (for testing)
./gradlew assembleYourFlavorDebug

# Build release version (for publishing)
./gradlew assembleYourFlavorRelease
```

Examples:

```bash
./gradlew assembleMyBrandDebug
./gradlew assembleAcmesignageRelease
```

The APK will be generated in:
`src/app/build/outputs/apk/[flavor]/[variant]/`

For example: `YourBrandPlayer-release-v19_1.0.19.apk`

### Install on Device

Connect your Fire TV Stick or Android TV device via ADB:

```bash
# Enable ADB debugging on your Fire TV (Settings > Device > Developer Options)
# Connect to device
adb connect <device-ip-address>

# Install the app
./gradlew installYourFlavorDebug
```

## Publishing to App Stores

### Google Play Store

1. Build a signed release APK (use Android Studio's "Generate Signed Bundle/APK")
2. Create a Google Play Developer account ($25 one-time fee)
3. Upload your APK through the Google Play Console
4. Fill in app details, screenshots, and descriptions
5. Submit for review

### Amazon App Store

1. Build a signed release APK
2. Create an Amazon Developer account
3. Submit your APK through the Amazon Developer Console
4. Fill in app details for Fire TV devices
5. Submit for review

## Getting Updates

When updates are released to this template, you can pull them:

```bash
# Add the template repository as a remote (if you forked)
git remote add template <template-repo-url>

# Fetch and merge updates
git fetch template
git merge template/main

# Resolve any conflicts in your brand-specific files
```

**IMPORTANT**: Never modify files in `src/app/src/main/` directly, as these are core files that receive updates. Only customize files in your flavor directory.

## Troubleshooting

### Build Fails

**Problem**: `brand-config.properties not found`

- **Solution**: Make sure the file exists in `src/app/src/[yourflavor]/brand-config.properties`

**Problem**: Gradle sync fails

- **Solution**: Make sure your flavor is properly defined in `build.gradle.kts`

### App Won't Install

**Problem**: `INSTALL_FAILED_CONFLICTING_PROVIDER`

- **Solution**: Uninstall any existing version of the app first

**Problem**: `INSTALL_FAILED_UPDATE_INCOMPATIBLE`

- **Solution**: Your `applicationId` conflicts with an existing app. Change it in `brand-config.properties`

### Images Not Showing

**Problem**: Banner or logo doesn't appear

- **Solution**: Make sure you replaced the `REPLACE_*.png` files with actual PNG images
- Check that file names match exactly (e.g., `banner.png`, not `Banner.png`)

## Support

For issues with the template or updates, please check the repository's issue tracker or documentation.

## What You Can Customize

✅ **Allowed**:

- App name
- Application ID
- Player URL
- Brand colors
- All images (icons, logos, banners)
- Version code and version name (in `build.gradle.kts`)

❌ **Do Not Modify** (these files receive updates):

- Any files in `src/app/src/main/`
- Core logic files (Activities, Services, Utils)
- AndroidManifest.xml (in main source set)
- Dependencies in `build.gradle.kts`

## Advanced Customization

If you need to customize beyond colors/images/URLs, please consult an Android developer. Modifying core files may prevent you from receiving important updates and bug fixes.

## License

[Your license information here]

---

**Need Help?** Check the documentation or contact support.
