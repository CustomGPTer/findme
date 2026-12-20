# FindMe privacy notice

Version 1.0.0 — 24 November 2026

FindMe obtains a GPS position on your phone when you request a share, or during an explicitly enabled movement-reminder session. The app has no internet permission and no account, advertising, analytics, location server or online API. It does not read your messages or contacts.

Your display name and settings, along with any prepared message and active reminder location, are stored locally using AES-GCM encryption and Android Keystore. Android cloud backup and device transfer are disabled for app data. The optional app lock uses Android's biometric/device-credential screen. Screenshots and recent-app previews are protected.

The message you choose to share contains coordinates, a timestamp and any name or meeting note you enter. WhatsApp, your SMS app, your email app and other chosen apps handle delivery. They apply their own permissions, network use, retention and privacy terms. A recipient opening a Google Maps or Waze link sends the destination to that service. Coordinates can be copied into another mapping app. Map and messaging apps are separate from FindMe.

A shared point is a fixed location. It does not reveal subsequent movement. The recipient does not need FindMe. FindMe cannot verify delivery or the actual recipient you choose in another app. A recipient name entered in FindMe is only a reminder label.

Timed reminders do not continuously access GPS. Optional movement detection uses a visible, user-started location foreground service with a Stop action; positions are processed on the phone. Notifications hide personal details in their public lock-screen version, subject to Android's lock-screen settings.

There is no location-history list. Reminder-session locations are removed when the session ends or is stopped. Automatic expiry uses Android alarms and can be delayed; expired sessions are additionally removed on the next app access or service check. Prepared messages expire after an hour on next use. Restart clears sessions after unlock. Delete locations in Settings stops reminders and clears active/prepared location data immediately at application level. Display settings remain until changed or app data is cleared. Deletion is not a claim of forensic flash-storage erasure.

FindMe cannot recall a sent message, remove recipients' copies, prevent forwarding or hide information from the messaging/navigation apps you select. App permissions do not change Android's own location-service configuration or the behaviour of other apps.

FindMe is independent of Google Maps, Waze and WhatsApp.
