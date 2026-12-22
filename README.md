# NorthStar

Habits, tasks, training, nutrition, goals and journal in one calm place.

- **Laptop:** https://laddubasha.github.io/northstar/ (open in Chrome or Brave, then *Install*)
- **Android:** download the latest `.apk` from [Releases](https://github.com/Laddubasha/northstar/releases/latest)

Works fully offline. Data is saved on each device. Google Drive sync and AI features arrive in later updates.

## How it is built
- `www/` is the whole app (one page, bundled fonts, offline support).
- `android/` wraps it as an Android app with [Capacitor](https://capacitorjs.com).
- GitHub Actions builds the Android app and publishes the laptop app on every change to `main`.
- Saved data has a version number; `migrate()` in `www/index.html` upgrades old data, so updates never lose anything.


## One app, every situation
- **No account:** everything is saved on the device and works offline.
- **Signed in with Google:** data syncs through a private app folder in *your own* Google Drive, plus a daily backup in a visible "NorthStar backups" folder (last 30 kept).
- **AI (optional):** paste your own Claude API key (Claude Haiku 5.5). The key stays on that device; spending is capped per month. Personal journal entries are never sent.

## Google setup (one time, by the repository owner)
`www/config.js` holds the public Google **Web client ID** used by the laptop app. The Android app needs an **Android** OAuth client (package `com.laddubasha.northstar` + the release key's SHA-1) in the same Google Cloud project; it needs no value in the code.
