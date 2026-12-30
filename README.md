# MyNotes

MyNotes: 16 task-list apps in one app. Tap the app name in the header to choose an app; swipe to switch.

## Web app (GitHub Pages)

- `index.html` – the app
- `manifest.webmanifest`, `sw.js` – install and offline support
- `icon.svg`, `icon-*.png`, `maskable-*.png`, `apple-touch-icon.png` – web app icons

## Native Android app

The `android/` folder is a Capacitor project that packages `index.html` as a native Android app:
full screen, a launch screen with no icon, and the logo on a transparent launcher icon.

Every push runs `.github/workflows/android.yml`, which builds `MyNotes.apk` and puts it on the
**Releases** page (release `apk`). To install, open that page on the phone, download `MyNotes.apk`
and open it. New builds install over the old one and keep the lists.

To change the app, edit `index.html` at the root; the build copies it into the Android project.
