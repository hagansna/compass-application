# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is an Android application called "Compass" written in Kotlin, using the Gradle build system with Kotlin DSL configuration files. The project targets Android SDK 36 with a minimum SDK of 24, and uses Java 11 compatibility.

**Package**: `com.hagansna.compass`

## Build System

This project uses Gradle with the Android Gradle Plugin. Key configuration files:
- `build.gradle.kts` - Root project build configuration
- `app/build.gradle.kts` - Application module build configuration
- `settings.gradle.kts` - Project structure and repository configuration
- `gradle.properties` - Project-wide Gradle properties

## Essential Commands

### Building
```bash
./gradlew build           # Build the entire project
./gradlew assembleDebug   # Build debug APK
./gradlew assembleRelease # Build release APK
./gradlew clean           # Clean build artifacts
```

### Testing
```bash
./gradlew test                    # Run unit tests
./gradlew connectedAndroidTest    # Run instrumented tests on connected device/emulator
./gradlew testDebugUnitTest       # Run unit tests for debug build
```

### Installation and Running
```bash
./gradlew installDebug    # Install debug APK on connected device
./gradlew uninstallDebug  # Uninstall debug APK
```

### Other Useful Commands
```bash
./gradlew tasks           # List all available Gradle tasks
./gradlew dependencies    # Display dependency tree
./gradlew lint            # Run Android lint checks
```

## Project Structure

```
compass/
├── app/                          # Main application module
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/hagansna/compass/  # Kotlin/Java source files
│   │   │   ├── res/                        # Android resources (layouts, strings, drawables)
│   │   │   └── AndroidManifest.xml         # App manifest
│   │   ├── test/                           # Unit tests (JUnit)
│   │   └── androidTest/                    # Instrumented tests (Android device/emulator)
│   └── build.gradle.kts                    # App module configuration
└── build.gradle.kts                        # Root project configuration
```

## Testing Architecture

- **Unit Tests**: Located in `app/src/test/java/` - run on JVM without Android framework
- **Instrumented Tests**: Located in `app/src/androidTest/java/` - run on Android device/emulator with Android framework
- Test runner: `androidx.test.runner.AndroidJUnitRunner`
- Instrumented tests use `@RunWith(AndroidJUnit4::class)` annotation

## Android Configuration

- **Application ID**: `com.hagansna.compass`
- **Compile SDK**: 36
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 36
- **Java Version**: 11

## Dependencies

The project uses AndroidX libraries managed through Gradle version catalogs:
- androidx.core:core-ktx
- androidx.appcompat
- Material Design Components
- JUnit for unit testing
- Espresso for UI testing

Dependency versions are managed in the `libs.versions.toml` file (referenced via `libs.plugins` and `libs.*` in build files).

## Development Notes

- The project uses Kotlin DSL for Gradle configuration (`.kts` files)
- AndroidX is enabled (`android.useAndroidX=true`)
- Non-transitive R classes are enabled for reduced R class size
- ProGuard is configured but minification is disabled in debug builds
