# Northstar

Habits, tasks, training, nutrition, goals and journal in one calm place.

- **Laptop:** https://laddubasha.github.io/northstar/ (open in Chrome or Brave, then *Install*)
- **Android:** download the latest `.apk` from [Releases](https://github.com/Laddubasha/northstar/releases/latest)

Works fully offline. Data is saved on each device. Google Drive sync and AI features arrive in later updates.

## How it is built
- `www/` is the whole app (one page, bundled fonts, offline support).
- `android/` wraps it as an Android app with [Capacitor](https://capacitorjs.com).
- GitHub Actions builds the Android app and publishes the laptop app on every change to `main`.
- Saved data has a version number; `migrate()` in `www/index.html` upgrades old data, so updates never lose anything.
