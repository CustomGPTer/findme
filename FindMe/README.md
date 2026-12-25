# FindMe 1.0.5

Privacy by design. Android 10+ (minimum API 29; target API 36).

An independent native Android app for Jonathan Jackson. FindMe obtains GPS coordinates offline and prepares a fixed location message for WhatsApp, SMS, email or the Android share menu. The recipient needs no FindMe app. Google Maps and Waze links, plus copyable coordinates, let the recipient choose how to find the sender. Navigation and messaging apps use their own connections and privacy settings.

## Included behaviour

- Original FindMe logo and vector opening artwork, dark/light/system themes, four accent colours, reduced motion and optional haptics.
- Precise GPS permission requested when needed. Fresh-fix checks, visible accuracy, low-accuracy warning, no network location provider.
- Local display name, optional meeting note, optional recipient name for reminders; editable preview before sharing.
- Message handoff only. FindMe cannot prove delivery; the sender confirms "I sent it" before reminders start.
- Timed reminders by default: 15-minute interval, one-hour session. No continuous GPS in timed mode. Android may delay inexact alarms.
- Optional movement reminders: default 250 m from the sent location; at least three accurate samples across 30 seconds, accounting for both fixes' accuracy. User-started foreground service and visible Stop notification.
- "Have you changed location?" with Share update, Still here and Stop actions. The sender reviews every updated message.
- AES-GCM encrypted local data with Android Keystore keys, backups/transfer disabled, protected screenshots/recents, optional biometric/device-credential app lock.
- No location-history database. Active and prepared locations have bounded lifetimes and can be deleted manually. Sent messages cannot be revoked by FindMe.
- Dynamic/pinnable sharing shortcut and Quick Settings tile. Help describes every setting and limitation.
- No internet, contacts, SMS reading/sending, background-location or exact-alarm permissions. No ads, accounts, analytics or third-party runtime libraries.

## Build

A conventional Gradle download is not required. The private recovery bundle includes a self-contained Linux x86_64 toolchain, the original FindMe signing certificate and its passwords.

```sh
python3 tools/test.py
python3 tools/build.py
```

Output: `build/FindMe_<version>.apk` (version from the manifest, now 1.0.5).

The separate source archive deliberately excludes private signing material and the large toolchain. Set `FINDME_TOOLCHAIN` to a compatible copy of the supplied toolchain, and restore `private/` from your private recovery bundle to build updates with the same certificate. For pure core tests, the supplied toolchain belongs at `toolchain/`.

Do not change package name `com.jonjackson.findme` or the original signing key when distributing an update. Increase Android versionCode for subsequent releases. Build tools are SDK Build Tools 37.0.0 and Platform 37.2; this does not raise the app's minimum Android requirement.

## Validation

Run `tools/test.py` for the core and privacy checks, and the tests in `tools/screens/` for the screens and services. `docs/VALIDATION.md`, `docs/core-validation.txt` and `docs/release/` are the record of the first release, 1.0.0, and are kept as they were. `docs/DEVICE_CHECKLIST.md` is the list to go through on a real phone. `tools/build_validation.py` builds a separate instrumentation APK; it is not part of the user app and never needs to be installed by ordinary users.

## Permissions

| Permission | Purpose |
|---|---|
| Precise/approximate location | GPS fix and optional explicit movement session |
| Notifications | Reminder prompts and monitoring status on Android 13+ |
| Foreground service / location service | User-started movement monitoring |
| Biometric | Optional Android biometric/device-credential app lock |
| Vibration | Reminder channel and action feedback |
| Receive boot completed | Clear sessions after restart; never resume tracking silently |

## Ownership and notices

© 2026 Jonathan Jackson. Original FindMe app code and vector artwork are supplied for your use and modification. This delivery makes no trademark exclusivity claim for the name FindMe.

The toolchain retains its own notices and licences. Android is a Google platform. WhatsApp, Waze and Google Maps belong to their respective owners; FindMe is independent and does not bundle their code.

## 1.0.1 (26 November 2026)

- Settings, About: Check for updates and FindMe website (both open https://torusapps.com/findme/), More apps (opens https://torusapps.com/), Privacy policy (https://torusapps.com/privacy/) and Email (hello@torusapps.com). All open in the browser or email app; FindMe itself never goes online.
- Bottom bar: full width, flat on the bottom edge, icon over label, pill behind the selected icon.
- Adaptive launcher icon with a themed (monochrome) layer.
- Fixes: Custom distance from the list opens the distance box; saved custom distances show their metres; theme, accent and session length labels; accent picker ticks the current colour; minutes remaining rounds up; "Developed by Jonathan Jackson ©".
- `tools/screens/` is a Gradle wrapper with a Robolectric test that draws every screen for the website (`gradle :app:testDebugUnitTest --tests "*ShotsTest"`, pictures in `app/build/shots`). It is not part of the app build.

## 1.0.4 (23 December 2026)

- Reminders: starting a new session no longer loses the old one if the start fails, and the message is only cleared once the session is running. A prompt always belongs to the session it was sent for.
- Movement reminders say what they are doing: waiting for GPS, checking, or GPS off. Readings with a gap between them no longer count together.
- The message always says how accurate the position is, and a new fix only replaces the one on screen if it is better or newer.
- Saving is done in one place, in order, off the main thread, with a clear message and a retry if the phone refuses.
- FindMe has its own lock screen, so the phone's prompt closing does not leave a blank page. What was on screen survives turning the phone or changing the theme.
- Layouts fit short windows, large text and split screen, and the artwork keeps its proportions.
- Tagged for Torus Apps, so it shows there as installed and gets its updates.
- Tests: `tests/CoreTest.java` covers the new rules and `tools/screens/` has a test for each fault fixed.

## 1.0.5 (25 December 2026)

- Eight languages: English, French, Spanish, German, Portuguese (Brazil), Russian, Hindi and Simplified Chinese. Settings, Appearance, Language: Automatic follows the phone, or pick one. The choice is kept in the encrypted store with the other settings.
- The wording is in `app/src/main/res/values*/strings.xml` and is read through `Str.java`. The shared message is written in the language being shown; its links and coordinates never change.
- `tools/test.py` checks every language has the same wording, with the same values in it.
