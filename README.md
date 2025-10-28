# White Label Android TV Player

This is a modular, customizable Android TV player application that you can brand and publish under your own name.

## Project Structure

```
├── core/                    # Shared player library
│   └── All player functionality
└── mybrand-player/          # Example white-label app
    ├── Your branding
    └── Your configuration
```

## Quick Start

1. **Read the module guide**: See [mybrand-player/README.md](src/mybrand-player/README.md)
2. **Customize your brand**:
   - Edit `mybrand-player/build.gradle.kts` (app ID)
   - Edit `mybrand-player/src/main/res/values/` (strings, colors)
   - Replace images in `mybrand-player/src/main/res/`
3. **Build**: Run `./gradlew mybrand-player:assembleRelease`
4. **Publish**: Submit to Google Play or Amazon App Store

## Documentation

- [MyBrand Player README](src/mybrand-player/README.md) - Module-specific guide
- [Full Customization Guide](CUSTOMIZATION.md) - Complete instructions

## Features

- **Modular architecture**: Clean separation between core and branding
- **Android TV optimized**: Built for Fire TV and Android TV devices
- **WebView-based player**: Flexible content delivery
- **Auto-start on boot**: Kiosk mode support
- **Easy customization**: Complete example module included

## Requirements

- Android Studio
- Android SDK 21+
- Java 17

## Building

```bash
# Build example app
./gradlew mybrand-player:assembleDebug

# Build release APK
./gradlew mybrand-player:assembleRelease
```

## Creating Your Own Brand

```bash
# Copy the example module
cp -r mybrand-player yourbrand-player

# Update settings.gradle.kts
echo "include ':yourbrand-player'" >> src/settings.gradle.kts

# Customize yourbrand-player/ with your branding
```

## Support

For issues or questions, please open an issue in this repository.
