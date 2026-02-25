# SmartExpense AI - Installation Guide

## APK Location
The debug APK is located at:
```
app/build/outputs/apk/debug/app-debug.apk
```

## How to Install

### Option 1: Android Studio (Recommended)
1. Open Android Studio
2. Open the `MyApplication` project
3. Connect your Android device or start an emulator
4. Click the "Run" button (green arrow) or press Shift+F10
5. Select your device/emulator and the app will install automatically

### Option 2: ADB Command
1. Enable Developer Options on your phone:
   - Settings → About Phone → Tap "Build Number" 7 times
2. Enable USB Debugging:
   - Settings → Developer Options → USB Debugging (ON)
3. Connect your phone to computer via USB
4. Run this command:
   
```
   adb install app/build/outputs/apk/debug/app-debug.apk
   
```

### Option 3: Manual Install
1. Transfer the APK to your phone
2. Open the APK file on your phone
3. Tap Install (enable "Install from unknown sources" if prompted)

## App Details
- Package Name: com.example.myapplication
- Min SDK: 24 (Android 7.0)
- Target SDK: 36

## Features
- Add/Edit/Delete expenses
- Category-wise tracking (Food, Transport, Shopping, Bills, Entertainment)
- Monthly analytics with bar charts
- AI-powered spending insights
- Dark mode support
