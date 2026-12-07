# Foundation validation

## Verified

- `ANDROID_HOME` / `ANDROID_SDK_ROOT` points to the local Android SDK.
- `./gradlew :app:assembleDebug` succeeds and produces `app/build/outputs/apk/debug/app-debug.apk`.
- `./gradlew :app:lintDebug` succeeds.
- `aapt dump badging` confirms application ID `sh.quantbit`, version code 1, version name 0.1.0, minimum SDK 26, and target SDK 37.
- The debug APK installs on the API 37 emulator. `am start -W -n sh.quantbit/.MainActivity` returns `Status: ok`, `LaunchState: COLD`, and a live process ID.
- The native launch view was captured and inspected. It is a foundation screen, not the final product UI.
- The application was stopped after validation.
- Source scans found no upstream application identifiers, private key material, credentials, or internal instruction files.

## Not yet implemented or validated

- Android Keystore identity generation and restoration.
- NIP-44/NIP-17 private messaging, signature validation, and recipient receipts.
- Bluetooth LE, GATT, mesh routing, relay reconnection, and physical-device behavior.
- The final Prism Lattice messaging workspace and its accessibility flows.
- Production signing, release APK/AAB, public-relay deployment, and independent security review.

No test suite or production-ready messenger is claimed by this foundation. Further milestones must be validated separately before publication as an installable pilot.
