# FindMe 1.0.0 validation

> This is the record of the first release, 1.0.0. For the current version run `tools/test.py` and the tests in `tools/screens/`.

24 November 2026

## Completed

- Independently extracted the bundled toolchain and rebuilt from a separate recovery directory without dependency downloads. The rebuilt DEX, binary manifest and compiled resource table match the deliverable, and signature verification passes with the restored original key.
- Compiled the complete application and Android resources using the bundled offline toolchain, then produced and verified a release-signed APK.
- 31 executable core checks passed: coordinate bounds and formatting, Google Maps/Waze URL generation, name/note formatting, timestamp handling, freshness boundaries, accuracy filtering, movement confirmation timing, noise reset and invalid-baseline rejection.
- Manifest/source checks passed: Android 10 minimum, no internet/network-state/contacts/SMS reading or sending/background-location/exact-alarm permissions; backups disabled; private reminder receiver; Android Keystore/AES-GCM storage; immutable PendingIntents; protected screen capture.
- Inspected the packaged APK metadata, declared permissions and signing certificate. No private signing material or validation APK is bundled inside the user app.
- Checked the application/source/tests/documentation for the generated signing password; it is absent from those files. The password is deliberately retained only in the private recovery signing configuration.

Evidence: `core-validation.txt`, `build-log.txt` and `release/`.

## Runtime checks blocked

An Android 10 emulator was started, but repeated attempts encountered emulator memory limits and incomplete/unstable Android system-service startup before FindMe could be installed successfully. The Android package service returned system startup/storage-service errors. These are not application test passes. No claim is made that Android instrumentation, actual GPS, notification timing, app-lock authentication, third-party handoffs or rendered screen review has passed.

A separate instrumentation suite and its builder are included (`tests/android/`, `tools/build_validation.py`). It is designed to check Keystore persistence/tamper rejection, screen creation, a prepared-message preview using a clearly defined test location, reminder creation/actions, expiry/deletion and permissions on an installed release. It is not included in the production APK.

## Remaining phone checks

See `DEVICE_CHECKLIST.md`. Actual Galaxy S23 testing remains necessary for GPS acquisition, Samsung battery management, notification delivery while locked, biometric/PIN fallback, keyboard/navigation insets, shortcut/tile behaviour and WhatsApp/SMS/email handoffs. Recipient map-link behaviour must also be checked with real installed navigation apps and browser fallbacks.

The APK is a release-signed build, not a guarantee that every runtime path is error-free. Timed alarms may be delayed by Android; movement tracking can stop when Android stops the app/service. These limits are also described in the app's Help and privacy notice.

## Re-run commands

```sh
python3 tools/test.py
python3 tools/build.py
python3 tools/build_validation.py
```

On an Android 10+ test device with adb available, install the release APK and separate validation APK, grant precise location, then run:

```sh
adb install -r build/FindMe_1.0.0.apk
adb install -r build/validation/FindMe_Validation.apk
adb shell pm grant com.jonjackson.findme android.permission.ACCESS_FINE_LOCATION
adb shell pm grant com.jonjackson.findme android.permission.ACCESS_COARSE_LOCATION
adb shell am instrument -w com.jonjackson.findme.validation/com.jonjackson.findme.validation.Checks
```

On Android 13+, also grant FindMe notification permission before running notification checks. The validation suite resets its target app's local data; use a test installation rather than an installation containing settings you want to keep. Its fixture uses a public Manchester city-centre coordinate, Jon and Sarah; no real message is sent.
