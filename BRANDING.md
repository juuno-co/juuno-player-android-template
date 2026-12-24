# Player Branding Guide

This guide explains how to customize the white-label Android TV player with your own brand assets.

## 🎨 Assets Overview

The player requires three types of visual assets for complete branding:

1. **App Icon** - Displayed in launcher and system UI
2. **Splash Logo** - Shown briefly when app launches
3. **TV Banner** - Displayed in Android TV launcher

## 📐 Asset Specifications

### 1. App Icon (`icon.png`)

The app icon must be provided in 5 different sizes for various screen densities.

**Locations:**

```
src/whitelabel-player/src/main/res/mipmap-mdpi/icon.png    (48x48 px)
src/whitelabel-player/src/main/res/mipmap-hdpi/icon.png    (72x72 px)
src/whitelabel-player/src/main/res/mipmap-xhdpi/icon.png   (96x96 px)
src/whitelabel-player/src/main/res/mipmap-xxhdpi/icon.png  (144x144 px)
src/whitelabel-player/src/main/res/mipmap-xxxhdpi/icon.png (192x192 px)
```

**Requirements:**

- **Format:** PNG with transparency
- **Shape:** Square with rounded corners (8dp radius recommended)
- **Background:** Your brand color
- **Foreground:** Your brand logo/icon
- **Style:** Simple and recognizable at small sizes

**Design Guidelines:**

- Keep it simple - icons should be recognizable even at 48x48
- Use high contrast colors
- Avoid small text or details
- Test on both light and dark backgrounds
- Follow [Material Design Icon Guidelines](https://material.io/design/iconography)

**Quick Generation:**
Use [Android Asset Studio](https://romannurik.github.io/AndroidAssetStudio/icons-launcher.html) to generate all densities from one source image.

---

### 2. Splash Screen Logo (`logo_splash.png`)

**Location:**

```
src/whitelabel-player/src/main/res/drawable/logo_splash.png
```

**Requirements:**

- **Format:** PNG with transparency
- **Size:** 512x512 px
- **Background:** Transparent (shown on `colorBackground`, black in the example)
- **Content:** Your brand logo
- **Style:** Simple and bold - displays briefly on launch

**Design Guidelines:**

- Design for your `colorBackground`, which fills the screen behind the logo
- Use a logo that contrasts with that colour
- Keep it centered and simple
- Avoid small details - will be viewed briefly
- File size should be < 100 KB

**Usage:**
This logo appears in the center of a `colorBackground` screen from the moment the app opens until the player takes over. On Android 5, and on Android 12 and later, it appears once the app has started. It's the user's first impression of your brand.

---

### 3. TV Banner (`banner.png`)

**Location:**

```
src/whitelabel-player/src/main/res/drawable-xhdpi/banner.png
```

**Requirements:**

- **Format:** PNG
- **Size:** 320x180 px (16:9 aspect ratio)
- **Content:** Your brand name and/or logo
- **Background:** Your brand color or transparent
- **Style:** Clear and readable from 10 feet away

**Design Guidelines:**

- Must be readable from typical TV viewing distance (10+ feet)
- Use high contrast colors
- Keep text large and bold
- Avoid small details or fine text
- Include safe margins (20px from edges)
- File size should be < 50 KB

**Usage:**
This banner appears in the Android TV home screen launcher alongside other apps. It's how users will identify your app on their TV.

---

## 🔧 How to Replace Assets

### Step 1: Prepare Your Assets

Create your brand assets according to the specifications above. You'll need:

- 5 icon files (one for each density)
- 1 splash logo file
- 1 TV banner file

### Step 2: Replace the Files

Start in the example project root. Run the copy commands in a subshell to keep your current directory.

```bash
(
set -e
cd src/whitelabel-player/src/main/res

# Replace splash logo
cp /path/to/your/logo.png drawable/logo_splash.png

# Replace TV banner
cp /path/to/your/banner.png drawable-xhdpi/banner.png

# Replace app icons (all densities)
cp /path/to/your/icon-48.png mipmap-mdpi/icon.png
cp /path/to/your/icon-72.png mipmap-hdpi/icon.png
cp /path/to/your/icon-96.png mipmap-xhdpi/icon.png
cp /path/to/your/icon-144.png mipmap-xxhdpi/icon.png
cp /path/to/your/icon-192.png mipmap-xxxhdpi/icon.png
)
```

### Step 3: Update Colors (Optional)

Edit `src/whitelabel-player/src/main/res/values/colors.xml`:

```xml
<resources>
    <color name="background_gradient_start">#000000</color>
    <color name="background_gradient_end">#000000</color>
    <color name="fastlane_background">#2196F3</color>
    <color name="search_opaque">#03A9F4</color>
    <color name="selected_background">#03A9F4</color>
    <color name="colorPrimary">#2196F3</color>
    <color name="colorPrimaryDark">#1976D2</color>
    <color name="colorAccent">#03A9F4</color>
    <color name="colorBackground">#000000</color>
</resources>
```

### Step 4: Build and Test

Use a test device without the production app. For an update to an existing installation, follow the [migration checklist](CUSTOMIZATION.md#move-an-existing-app).

```bash
cd src
./gradlew clean whitelabel-player:assembleDebug

# Install on device
adb install whitelabel-player/build/outputs/apk/debug/*-debug-*.apk
```

---

## 🛠️ Design Tools

### Recommended Tools

1. **Figma** - https://figma.com

   - Free, web-based
   - Great for all asset types
   - Collaborative design

2. **Canva** - https://canva.com

   - Free templates available
   - Easy to use
   - Good for banners and logos

3. **Android Asset Studio** - https://romannurik.github.io/AndroidAssetStudio/

   - Generates all icon densities
   - Material Design compliant
   - Free and instant

4. **GIMP** - https://gimp.org
   - Free, open-source
   - Full-featured image editor
   - Cross-platform

### Asset Export Tips

**For Icons:**

- Design at the largest size (192x192)
- Use Android Asset Studio to generate all densities
- Export with transparency
- Test on both light and dark backgrounds

**For Splash Logo:**

- Design at 512x512 or larger
- Export with transparency
- Test on your `colorBackground`
- Optimize file size (use "Save for Web" or similar)

**For TV Banner:**

- Design at exact size (320x180)
- Use bold, large text
- High contrast colors
- Test from 10 feet away
- Optimize file size

---

## ✅ Testing Checklist

After replacing assets, verify:

- [ ] App icon appears correctly in launcher
- [ ] App icon visible in notification bar (if auto-start enabled)
- [ ] Splash logo displays correctly on app launch
- [ ] TV banner shows properly in Android TV launcher
- [ ] Icons look good on light backgrounds (settings, etc.)
- [ ] Icons look good on dark backgrounds (launcher, etc.)
- [ ] All text is readable from typical viewing distance
- [ ] No pixelation or blurriness
- [ ] File sizes are reasonable (icons < 50KB, logo < 100KB, banner < 50KB)
- [ ] App name matches your brand in all locations

---

## 📋 Common Issues and Solutions

### Issue: Icons appear pixelated

**Solution:** Ensure you've provided all 5 density sizes. Don't just copy the same file - Android will scale it and it will look bad.

### Issue: Splash logo is cut off

**Solution:** The splash logo is centered and scaled to fit. Keep important elements in the center 80% of the canvas.

### Issue: TV banner text is unreadable

**Solution:** Increase font size, use higher contrast colors, and test from 10 feet away.

### Issue: Build fails after replacing assets

**Solution:**

1. Verify file names are exactly `icon.png`, `logo_splash.png`, `banner.png` (case-sensitive)
2. Ensure files are in correct directories
3. Verify PNG format (not JPG or other formats)
4. Run `./gradlew clean` before rebuilding

### Issue: Wrong icon shows in launcher

**Solution:**

Check the icon files for every density. Rebuild and install an update with the same signing certificate. Restart the test device to refresh the launcher. Keep the app installed so you can verify that pairing survives the update.

---

## 🎨 Brand Consistency Tips

1. **Use your brand colors** - Update colors.xml to match your brand guidelines
2. **Consistent visual style** - Use the same design language across all assets
3. **Test on real devices** - Emulators don't always represent colors accurately
4. **Get feedback** - Have others test visibility and readability
5. **Document your assets** - Keep source files (PSD, Figma, etc.) for future updates
6. **Version control** - Track asset changes in git to see evolution

---

## 📚 Additional Resources

- [Android App Icon Guidelines](https://developer.android.com/guide/practices/ui_guidelines/icon_design_launcher)
- [Material Design Icons](https://material.io/design/iconography)
- [Android TV Design Guidelines](https://developer.android.com/design/ui/tv)
- [PNG Optimization Tools](https://tinypng.com)

---

## 🆘 Need Help?

If you encounter issues with branding:

1. Check file paths and names (case-sensitive!)
2. Verify PNG format and sizes
3. Run `./gradlew clean` before rebuilding
4. Check Android Studio's build output for specific errors
5. Test on actual hardware, not just emulators
6. Verify assets appear in APK after building

---

**Last Updated:** 2025-10-24
**Version:** 1.0
