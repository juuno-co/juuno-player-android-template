# White Label Player Module

This is the example white-label player module. Use it as a template for your own branded player.

## Quick Reference

### Files You Should Customize

```
whitelabel-player/
├── build.gradle.kts                      # Change applicationId, namespace
├── proguard-rules.pro                    # Update package name
└── src/main/
    ├── java/com/whitelabel/              # Rename package to match your brand
    │   └── player/android/app/
    │       ├── MainActivity.kt           # Update package declaration
    │       ├── WebViewActivity.kt        # Update package declaration
    │       └── TvActivity.kt             # Update package declaration
    └── res/
        ├── values/
        │   ├── strings.xml               # APP_NAME, PLAYER_URL, CLASS_WEBVIEW_ACTIVITY
        │   └── colors.xml                # Brand colors
        ├── drawable/
        │   ├── banner.png                # TV launcher banner (320×180px)
        │   └── logo_splash.png           # Splash logo (512×512px)
        └── mipmap-*/
            └── icon.png                  # App icons (5 densities)
```

### Build Commands

```bash
# From repository root
cd src

# Debug build
./gradlew whitelabel-player:assembleDebug

# Release build
./gradlew whitelabel-player:assembleRelease

# Install on connected device
./gradlew whitelabel-player:installDebug
```

### What This Module Does

- **Extends core library** - Inherits all player functionality from `core` module
- **Provides branding** - Your colors, logos, app name
- **Minimal code** - Just 3 tiny wrapper classes that extend core activities
- **Configured via resources** - Everything customizable through XML files

### What This Module Does NOT Do

All actual functionality lives in `src/core/`. This module only contains:
- Your brand configuration
- Your visual assets
- Minimal wrapper activities

This separation means core updates don't affect your branding.

## Full Documentation

See the main documentation files:
- **[../../README.md](../../README.md)** - Project overview
- **[../../CUSTOMIZATION.md](../../CUSTOMIZATION.md)** - Step-by-step customization guide
- **[../../BRANDING.md](../../BRANDING.md)** - Asset specifications

## Creating Your Own Brand Module

Don't modify this module directly if you want to keep it as a reference:

```bash
# Copy this module
cp -r whitelabel-player yourbrand-player

# Add to settings.gradle.kts
echo "include(':yourbrand-player')" >> ../settings.gradle.kts

# Customize following the CUSTOMIZATION.md guide
```

## Dependencies

This module depends on:
- **`:core`** - Shared player library (all functionality)
- Standard AndroidX libraries

That's it! The core module handles everything else.
