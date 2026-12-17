# ReadIt — Android + Chrome message reader

ReadIt reads incoming Android notifications aloud and can read newly appearing text on websites through a Chrome extension.

## Android app
- Native Kotlin Android app (minimum Android 8 / API 26).
- Uses Android's Notification Listener permission. You must enable ReadIt in Android Settings → Notifications → Device & app notifications (wording varies by phone).
- Reads notification title and text using Android TextToSpeech.
- Enable/disable reading and choose whether to read while the screen is off.
- Notification content stays on-device; this project does not upload messages.

Open the `android` folder in Android Studio and build the app. Install the APK on your phone. On first launch, grant notification access when prompted. Android and phone manufacturers may restrict background audio; allow ReadIt to run in the background if your phone asks.

## Chrome extension
1. Open Chrome's extension management page on desktop (`chrome://extensions`).
2. Enable Developer mode → Load unpacked → choose the `chrome-extension` folder.
3. Open a supported website and click the extension icon to enable reading for that tab.

The extension only observes text added to the currently open page after you turn it on. It does not bypass logins, encryption, or site protections. Some websites use inaccessible frames or virtualized interfaces and may not expose message text. Do not use it on shared devices or pages containing information you do not want spoken aloud.

## Important limitations
- Android apps expose message text only when they include it in a notification. Some apps hide message previews, and some notifications contain no readable text.
- This is a starter implementation, not a guarantee that every app/site can be read.
- The Android app and Chrome extension are separate installs. A Chrome extension cannot be installed in standard Android Chrome; use desktop Chrome or a compatible extension-supporting browser.
- Review permissions carefully and only enable reading for apps/pages you trust.

## Project layout
- `android/` — native Android app
- `chrome-extension/` — Manifest V3 extension
