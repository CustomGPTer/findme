# FindMe security

This page explains how FindMe keeps your location under your control, in plain terms, with pointers to the code so anyone can check it.

## No internet

FindMe has no internet permission, so it cannot send anything anywhere itself. It prepares a message with your location and hands it to the app you choose; you press send.

## What FindMe keeps

- Your display name, settings, prepared message and active reminder are encrypted with AES-GCM using a key held in Android Keystore (`MainActivity.java`).
- There is no location history. A reminder's location is deleted when the reminder ends or you stop it.
- Screenshots and recent-app previews are blocked, Android backup is switched off, and an optional fingerprint or PIN lock guards the app.

## Permissions

Precise location (a fresh GPS fix when you share), a foreground service and notifications (reminders), starting after a restart (to clear old sessions), a quick-settings tile and fingerprint (optional). FindMe doesn't ask for contacts, text messages or background location. No adverts, trackers or analytics.

## Check the APK matches this code

Every release is checked automatically: the **Verify release** workflow builds FindMe from this source and compares every file inside the published APK with its own build. The only files allowed to differ are the signature files, which only the original signing key can make, and Android's start-up speed hints in `assets/dexopt/`, which the build tools write slightly differently on each machine. You can run the same check yourself with `.github/verify_apk.py`.

## Reporting a problem

If you find a security problem, please email **hello@torusapps.com** with "FindMe security" in the subject, rather than opening a public issue. Reports are read by the developer, and confirmed issues are fixed and credited (with your permission) on torusapps.com.
