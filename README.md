# Web View Overlay 🪟

A Flutter application that allows you to open any website in a floating, draggable window on top of other apps on your Android device.

## ✨ Features
- Floating Window: Opens a WebView in a draggable overlay window.
- Overlay Support: Works smoothly on top of other applications.
- Smart Keyboard Handling: The soft keyboard works perfectly when typing in web pages.
- Custom Controls: Includes Back and Close buttons, plus a drag handle.
- Beautiful UI: A modern, clean, and user-friendly interface.
- Minimize Feature: Pin the window to the center and minimize it to just the top bar.
- Edge Dragging: Drag the floating window from any of its 4 borders.

## 🛠️ Built With
- [Flutter](https://flutter.dev/) - UI Framework
- [Kotlin](https://kotlinlang.org/) - Native Android integration (MethodChannel & Services)
- Android Overlay API (SYSTEM_ALERT_WINDOW)

## 🚀 How to Use
1. Download the APK from the Releases section.
2. Install the app on your Android device.
3. Grant the "Display over other apps" permission.
4. Enter any website URL and press Open Floating Window.
5. You can drag the window, navigate back, or close it at any time.

## ⚠️ Permissions Required
- SYSTEM_ALERT_WINDOW (To display the floating window).
- FOREGROUND_SERVICE (To keep the window running in the background).
- INTERNET (To load web pages).

## 👨‍💻 Developer
Developed with ❤️ by [fouad-mokrani].

## 📄 License
This project is licensed under the MIT License.
