# Physical-device checks

> Written for 1.0.0. The same checks apply to later versions.

These are remaining checks to perform on actual phones, particularly the Galaxy S23. Emulator checks are not evidence that these have already passed.

- Install the signed APK on Android 10+; confirm icon and professional opening/home screen.
- Allow precise location only when requested; confirm denial leaves the app usable and does not crash.
- Get a GPS fix outdoors with Wi-Fi and mobile data off. Confirm accuracy and coordinates, and that stale fixes require refresh.
- Share through WhatsApp and WhatsApp Business if used. Confirm choosing/cancelling a conversation does not claim a message was delivered.
- Share SMS (carrier charges/segmentation possible), email and another share app. Confirm the actual chosen recipient and note.
- On a recipient Android or iPhone without FindMe, open Google Maps/Waze links. Try absent-map-app/browser fallbacks and copying coordinates into another map app.
- Return to FindMe and select I sent it. Check notifications allowed/denied, channel disabled, sound and vibration.
- In timed mode choose a short interval, lock screen, allow the reminder to arrive and verify Share update, Still here and Stop. Android can delay inexact alarms.
- In movement mode keep FindMe notification visible, walk beyond the threshold with good GPS, remain there long enough for confirmation and check the prompt. Drive only with a passenger handling the phone.
- Verify small stationary GPS drift and poor indoor readings do not repeatedly prompt.
- Stop or expire a session; confirm no session location remains in the UI. Force-stop/restart the phone and verify tracking does not restart silently.
- Enable app lock; test biometric and phone PIN/password fallback, cancellation, returning from messaging, and notification opening.
- Check light/dark/system themes, all accents, reduced motion, haptics, large text, landscape, keyboard and three-button/gesture navigation.
- Add the home shortcut and Quick Settings tile. Both must open sharing for review without automatically sending.
- Install a future higher-versionCode APK signed with the same key over the app; confirm settings survive.
