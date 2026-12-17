# ReadIt — Android + Chrome message reader

ReadIt is a privacy-first starter project for speaking notification previews aloud on Android and newly added visible text on supported websites through a Chrome extension.

## Android app

- Native Kotlin app (minimum Android 8 / API 26).
- Uses Android's Notification Listener permission. Enable ReadIt in Android Settings → Notifications → Device & app notifications (wording varies).
- Uses Android TextToSpeech; no cloud speech service is used.
- Select which installed launcher apps are allowed to be read. Nothing is read until you select an app and turn reading on.
- Optional screen-off reading.
- Messages are processed on-device and are not uploaded by this app.

Open the android folder in Android Studio and build the app. Install the APK on your phone. Grant notification access, select apps, and enable reading. Android and phone manufacturers may restrict background audio; allow ReadIt to run in the background if your phone asks.

## Chrome extension

1. Open chrome://extensions in desktop Chrome.
2. Enable Developer mode → Load unpacked → choose the chrome-extension folder.
3. Open a supported website and click the extension icon to enable reading for that tab.

The extension observes newly added visible page text only after you enable it for that tab. It does not bypass logins, encryption, or site protections. Some websites use inaccessible frames or virtualized interfaces and may not expose message text. The extension uses browser speech synthesis and works only while the page/browser is active; it is not a background website-wide monitor.

## Important limitations

- Android apps expose message text only when they include it in a notification. Hidden previews or notifications without text cannot be read.
- The Chrome extension is a separate install. Standard Android Chrome does not support desktop extensions; use desktop Chrome or a compatible extension-supporting browser.
- This is starter code and must be built and tested on a real device. It is not yet a signed APK.
- Review permissions carefully. Do not enable reading for private conversations or shared-device notifications unless you are comfortable with their contents being spoken aloud.

## Project layout

- android/ — native Android app
- chrome-extension/ — Manifest V3 extension
