<p align="center"><img src="screens/findme-icon.svg" width="96" height="96" alt="FindMe icon"></p>

<h1 align="center">FindMe</h1>

<p align="center"><b>Share where you are, privately.</b><br>A free Android app. No adverts, no tracking, no internet access.</p>

<p align="center"><a href="https://torusapps.com/findme/"><b>Download FindMe APK</b></a> &nbsp;·&nbsp; <a href="https://torusapps.com/apps/">All Torus apps</a> &nbsp;·&nbsp; <a href="https://torusapps.com/findme/privacy/">Privacy policy</a></p>

<p align="center"><img src="screens/findme-1.webp" width="220" alt="FindMe screen 1"> <img src="screens/findme-2.webp" width="220" alt="FindMe screen 2"> <img src="screens/findme-3.webp" width="220" alt="FindMe screen 3"></p>

## Open source

FindMe is free and open source under the [GNU GPL version 3](LICENSE), with the additional terms in [NOTICE](NOTICE). Anyone can read the code, check what it does and build it themselves.

- **Source code:** the [`FindMe/`](FindMe/) folder.
- **How it is secured:** [SECURITY.md](SECURITY.md) explains what it protects against and how.
- **Every release is checked:** the [Verify release](../../actions/workflows/verify.yml) workflow builds FindMe from this code and confirms the published APK matches it file for file (apart from its signature).
- **Forks are welcome,** but they must keep the credit "Based on FindMe by Jonathan Jackson – torusapps.com" in their About screen, use their own name and icon, and stay under GPL-3.0.
- **Questions and ideas:** [Torus Apps community](https://github.com/CustomGPTer/torus-community/discussions).

### Build it yourself

Python 3, JDK 21 and the Android SDK (build tools 37.0.0, platform 37.2), on Linux or WSL. Make a `toolchain` folder in `FindMe` holding `jdk`, `sdk/build-tools/37.0.0`, `sdk/platforms/android-37.2` and `ecj-3.42.0.jar` (links are fine), then:

```
cd FindMe
FINDME_TOOLCHAIN="$PWD/toolchain" python3 tools/build.py
FINDME_TOOLCHAIN="$PWD/toolchain" python3 tools/test.py
python3 ../.github/verify_apk.py FindMe.apk build/FindMe_1.0.5-unsigned.apk
```

Without the private key in `private/`, the build stops with an unsigned APK. The last line compares your build with an APK downloaded from torusapps.com or the Releases page.

## About FindMe

FindMe gets a GPS fix on your phone and turns it into a message with Google Maps and Waze links for WhatsApp, text or email. No live tracking: optional reminders ask if you have moved. It has no internet permission.

### Sharing

- **A message anyone can open:** Google Maps and Waze links, plain coordinates for any other map, the time, your name and your note. The other person needs no app and no account.
- **Accuracy you can see:** Every fix shows its accuracy and age. Old fixes are refused, low-accuracy ones are flagged, and mock locations are ignored.
- **You press send:** FindMe hands the message to the app you choose. Nothing is ever sent automatically.

### Reminders, not tracking

- **Timed check-ins:** Every 5 to 60 minutes for up to four hours, FindMe asks Have you changed location? GPS is not left running.
- **Moved away?:** Or let FindMe nudge you when you are 50 to 10,000 metres from where you shared, after three accurate readings over 30 seconds, with a Stop button always showing.
- **Still here:** Tap Still here to keep your shared point and snooze the next check, or Share update to send a new one.

### Quick to reach

- **Shortcut and tile:** A home-screen shortcut and a Quick Settings tile open the sharing screen, ready for you to check and send.
- **Made to fit you:** Dark, light or follow-system themes, four accent colours, reduced motion and haptics you can switch off. Text follows Android's size setting.
- **Eight languages:** English, French, Spanish, German, Portuguese (Brazil), Russian, Hindi and Simplified Chinese. It follows your phone, or pick one in Settings, Appearance, Language.

### Private by design

- **No internet permission:** Android does not let FindMe connect to anything. Links you send are opened by the other person's own apps.
- **Encrypted on the phone:** Your name, settings and any active reminder are encrypted with a key held in Android Keystore. Backups, screenshots and recent-app previews are blocked.
- **No history kept:** There is no list of places you have been. A reminder's location is deleted when it ends, and an optional app lock asks for your fingerprint or PIN.

## Download the FindMe APK

- **Official download:** [torusapps.com/findme](https://torusapps.com/findme/), with the app's screens, release notes and privacy X-ray.
- **From GitHub:** the APK is attached to each release on the [Releases page](https://github.com/CustomGPTer/findme/releases).
- **Needs:** Android 10 or later. **Works on:** phones, tablets, foldables.
- **Updates:** the free [Torus Apps](https://torusapps.com/torusapps/) app installs every Torus app and keeps them up to date.

## Privacy

| Adverts | Trackers | Internet access |
| :---: | :---: | :---: |
| None | None | No |

Full details: [privacy policy](https://torusapps.com/findme/privacy/) and [terms of use](https://torusapps.com/findme/terms/).

---

FindMe is developed by Jonathan Jackson and is one of the free Android apps at [Torus Apps](https://torusapps.com/), all with no adverts and no tracking. Questions: [hello@torusapps.com](mailto:hello@torusapps.com).

If it's useful to you, you can [buy me a coffee](https://torusapps.com/coffee?from=github). Even one helps, and nothing is ever locked.
