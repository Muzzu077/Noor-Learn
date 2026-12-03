# Free GitHub Releases Deployment & Auto-Update Guide

NoorLearn is configured to automatically build, sign, and publish APK releases on **GitHub Releases**, and check for updates automatically inside the app (`AppUpdateManager`).

## One-Time GitHub Setup (~3 minutes)

1. Open your repository on GitHub:
   `https://github.com/Muzzu077/Noor-Learn/settings/secrets/actions`
2. Add these **6 Repository Secrets** under **Secrets and variables → Actions**:
   - `RELEASE_KEYSTORE_BASE64`: Run `base64 -w 0 android/noorlearn-release.jks` on your machine and paste the output.
   - `RELEASE_STORE_PASSWORD`: Value of `RELEASE_STORE_PASSWORD` from `android/local.properties`.
   - `RELEASE_KEY_ALIAS`: Value of `RELEASE_KEY_ALIAS` (`noorlearn`) from `android/local.properties`.
   - `RELEASE_KEY_PASSWORD`: Value of `RELEASE_KEY_PASSWORD` from `android/local.properties`.
   - `SUPABASE_URL`: Value of `SUPABASE_URL` from `android/local.properties`.
   - `SUPABASE_KEY`: Value of `SUPABASE_KEY` from `android/local.properties`.

> Keep `android/noorlearn-release.jks` backed up safely off-repo. Android requires all updates to share this exact signing key so users never need to uninstall the app to update.

## How Updates Work After Setup

1. Push any code changes to `main` (or trigger **Actions → Build & Publish NoorLearn APK Release → Run workflow**).
2. GitHub Actions automatically runs unit tests, builds & signs `NoorLearn-release.apk`, increments `versionCode`, generates `version.json`, and publishes a new GitHub Release.
3. Anyone who installs from your **single permanent link** once:
   `https://github.com/Muzzu077/Noor-Learn/releases/latest`
   never needs another APK file sent manually — NoorLearn checks `releases/latest/download/version.json` on launch (and via **Profile → Check for Updates**) and lets them download and install updates inside the app.
