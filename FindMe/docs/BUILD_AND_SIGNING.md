# Build and signing recovery

> The file names below are from 1.0.0. The build takes the version from the manifest, so the output is `build/FindMe_<version>.apk`.

1. Extract the private recovery ZIP on a Linux x86_64 machine (or suitable WSL environment).
2. Keep `FindMe/toolchain/`, `FindMe/private/`, source and tools together.
3. Run `python3 tools/test.py`, then `python3 tools/build.py` from `FindMe/`.
4. Install `build/FindMe_1.0.0.apk` on an Android 10+ device.

`private/findme-release.p12` is the original RSA-3072 release signing key. `private/signing.json` contains its alias, store password and key password. The build reads passwords from the file into child-process environment variables; it does not put them in command-line arguments or build logs. Keep the entire private archive private. Make at least two secure backups.

The app does not use an online API, account password, server secret or subscription. Keystore encryption keys are generated separately on each installation by Android; they are not the APK signing key and are not exported in the recovery bundle.

For updates retain package `com.jonjackson.findme` and this original signing certificate. Increase versionCode above 100 and change versionName/output filename in the manifest and build script. Signing a replacement with another certificate will not install over this app. Do not uninstall solely to install an ordinary correctly signed update; uninstalling removes local app data.

To verify manually:

```sh
toolchain/sdk/build-tools/37.0.0/apksigner verify --verbose --print-certs build/FindMe_1.0.0.apk
```

If needed, put the bundled JDK's `bin` directory on PATH and use its directory as JAVA_HOME when invoking Android tools directly. The build script already handles this.

The source ZIP excludes `private/`, toolchain and generated outputs. It contains the complete app source, assets, resources, build scripts and tests. Restore the private signing folder and toolchain from the recovery ZIP to produce updates with the same identity.
