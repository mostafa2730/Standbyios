# StandBy Studio for Android

Native Kotlin / Jetpack Compose development, package `com.standby.studio`. Inspired by iOS StandBy; not an Apple application.

## Repository status
This repository contains the V13 Smart Stack / Widget Gallery recovery patch, not yet the complete Android project. The existing V11 integrated source archive must be imported before an APK can be built. No compilation or device tests have been verified.

## Import existing source
Extract `StandByAndroid_V11_Integrated_Source.zip`. Apply the patch in `patches/v13` using `python patches/v13/apply.py StandByAndroid_V11_Integrated_Source.zip`, then extract the resulting V13 archive and import the contents of its `StandByAndroid` directory at repository root. Preserve existing app identity and configuration. Do not replace with a new app.

## GitHub Actions
The Android workflow validates patch syntax, checks for the original Gradle project, then runs unit tests and assembles a debug APK when the project is present. Download APK and reports from the Actions run artifacts only after successful build. Missing project files cause an explicit failure rather than a misleading success.

## Development scope
Existing intended features: MediaSession, notification access, LRCLIB lyrics, motion artwork, charging screen saver, weather, photos, world clock and Smart Stack. V13 adds gallery integration. Fullscreen widgets, templates, spaces and further customisation remain incomplete. No claim of verified provider connectivity or device compatibility.
