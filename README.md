<p align="center">
  <img src="app/src/main/ic_launcher-web.png" alt="UniTrigger app icon" width="128" height="128">
</p>

<h1 align="center">UniTrigger</h1>

<p align="center">
  <strong>Android assist app to remap the assist gesture and the home button long press to any global action.</strong>
</p>

<p align="center">
  <a href="https://github.com/TuxLux40/unitrigger/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/TuxLux40/unitrigger?label=release&color=2563EB"></a>
  <img alt="Android 6.0 and later (API 23+)" src="https://img.shields.io/badge/Android-API%2023%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Target SDK 35" src="https://img.shields.io/badge/Target%20SDK-35-3DDC84">
  <img alt="Written in Kotlin" src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white">
  <img alt="Material 3 and Material You" src="https://img.shields.io/badge/Material%203-Material%20You-6750A4">
  <a href="LICENSE"><img alt="MIT license" src="https://img.shields.io/github/license/TuxLux40/unitrigger?color=blue"></a>
</p>

UniTrigger is a free and open-source (FOSS) Kotlin app for Android. It replaces the default assistant that opens on the home button long press or the assist gesture. You choose what that trigger does instead. The interface uses Material 3 with Material You dynamic colors on Android 12 and later.

## Features

- Launch any installed app.
- Launch a specific activity of an app.
- Launch an app shortcut.
- Open a web page.
- Toggle the flashlight.
- Toggle screen brightness between low and maximum.
- Go back.
- Open the recent apps screen.
- Use a modern Material 3 design with dynamic color and a dark theme.

Back and Recent apps use the optional "UniTrigger actions" accessibility service.

## Installation

1. Download the latest APK from [GitHub Releases](https://github.com/TuxLux40/unitrigger/releases/latest).
2. Open the APK and allow installation from your browser or file manager if Android asks.
3. For automatic updates, add this repository URL in [ObtainX](https://github.com/bikram-agarwal/ObtainX) or [Obtainium](https://github.com/ImranR98/Obtainium):

```
https://github.com/TuxLux40/unitrigger
```

Requires Android 6.0 (API 23) or later. The app targets Android 15 (API 35).

## Setup

1. Open **Settings > Apps > Default apps > Digital assistant app**. On some devices the path is **Settings > Apps > Advanced > Default apps > Assist & voice input**.
2. Select **UniTrigger** as the assist app.
3. Press and hold the home button, or use the assist gesture, to run your chosen actions.

On devices with gesture navigation, use the assist gesture. The corner swipe or the navigation handle long press opens the assist app, depending on the device.

### Back and Recent apps

1. Open **Settings > Accessibility > UniTrigger actions**.
2. Turn the service on.
3. Enable **Back** or **Open recent apps screen** in UniTrigger.

The accessibility service only performs these two global actions. It does not read screen content.

### Note

Using an assist app other than Google Assistant can disable features such as Active Edge squeeze on Pixel devices.

## Privacy

UniTrigger works offline. It does not request the internet permission, and it does not collect or send any data. The accessibility service does not read screen content.

## Credit

UniTrigger is a maintained fork of [HomeBot](https://github.com/cu-kha/homebot) by s6joui. Thanks to the original author. UniTrigger is released under the [MIT License](LICENSE), the same license as the original project.
