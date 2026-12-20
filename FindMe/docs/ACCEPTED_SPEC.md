# Accepted FindMe specification

User accepted all revised recommendations and recommended question answers.

| Choice | Accepted behaviour |
|---|---|
| Channels | WhatsApp, SMS, email and Android Other apps |
| Recipient | No FindMe installation required |
| Map choices | Google Maps, Waze, plain coordinates for other apps |
| Travel estimates | Removed; navigation handled by recipient's chosen app |
| Connectivity | FindMe has no internet permission; other apps use their own connections |
| Reminder methods | Timed and movement; timed default |
| Interval | 15 minutes by default, adjustable |
| Movement threshold | 250 m by default, adjustable, confirmation across accurate readings |
| Session duration | One hour by default, adjustable |
| Still here | Restart timed interval; movement snooze retains original sent point |
| Recipient label | Optional manually entered name |
| Display name | Saved locally during setup, editable before sharing |
| Start reminder | Sender explicitly confirms I sent it after app handoff |
| Message | Name, timestamp, note, Google/Waze links and coordinates |
| Design | Midnight navy, teal, white; professional original logo/artwork |
| Appearance | Light/dark/system, accents, reduced motion, haptics, system text scaling |
| History | Active sessions only; prepared messages also retained temporarily for explicit confirmation |
| Security | Encrypted local storage, optional Android biometric/device-credential lock |
| Quick access | Home shortcut and Quick Settings tile; review required |
| Platform | Android 10+, native standalone app |
| Delivery | Signed APK, source, private recovery/signing/toolchain, handover |

Timed reminders use inexact Android alarms for low power and minimal permissions; they may be delayed. Movement uses a user-started location foreground service, not all-the-time background-location access. Reminders are prompts for the sender; no message is sent automatically.
