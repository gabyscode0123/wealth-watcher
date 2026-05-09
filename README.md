# Wealth Watcher - Budget Tracker

Wealth Watcher is a mobile budgeting app for tracking monthly income and expenses, then visualizing the data through financial insights. The project includes the original Android Studio implementation and a native iOS Simulator port built with Xcode.

## Features

- User registration and login
- Monthly income and expense entry
- Month and year dropdown selection
- Local CSV-based data persistence
- Insights screen with income vs. expense bar chart
- Pie chart visualization for income and expense breakdown
- iOS Simulator support through a native Swift/UIKit port

## Tools And Technologies

- Android Studio
- Java
- XML layouts
- Gradle
- Xcode
- Swift
- UIKit
- iOS Simulator
- CSV local storage

## Project Structure

```text
app/      Android app source code
ios/      Native iOS Xcode project and Swift source
gradle/   Gradle wrapper files
```

## Run The Android App

Open the project in Android Studio and run the `app` configuration on an Android emulator or device.

## Run The iOS App

From the project root:

```bash
xcodebuild -project ios/ww.xcodeproj -scheme ww -destination 'generic/platform=iOS Simulator' -derivedDataPath /private/tmp/ww-ios-derived build
xcrun simctl install booted /private/tmp/ww-ios-derived/Build/Products/Debug-iphonesimulator/ww.app
xcrun simctl launch booted com.example.ww.ios
```

If the Simulator app is not visible:

```bash
open -a Simulator
```

## Notes

This repo is intended as a portfolio project showing mobile UI development, local persistence, data-entry workflows, cross-platform adaptation, and basic financial data visualization.
