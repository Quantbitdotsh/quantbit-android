# Foundation validation

## Verified

- `ANDROID_HOME` / `ANDROID_SDK_ROOT` points to the local Android SDK.
- `./gradlew :app:assembleDebug :app:lintDebug` succeeds and produces `app/build/outputs/apk/debug/app-debug.apk`.
- `aapt dump badging` confirms application ID `sh.quantbit`, version code 1, version name 0.1.0, minimum SDK 26, and target SDK 37.
- The debug APK installs on the API 37 emulator. `am start -W -n sh.quantbit/.MainActivity` returns `Status: ok` and a live activity.
- The native chat workspace was captured and visually reviewed: official logo, local Space Grotesk and IBM Plex Mono fonts, lattice, network row, conversation header, bottom bubbles, and bordered composer.
- Clicking a bubble opens the six-layer Anatomy dialog with the caption `Target protocol QB-PQ1 · simulated structure`. All six layers and Close are present in the accessibility hierarchy.
- The Send control exposes `Send preview message` as its accessibility description.
- The composer accepts `Native_smoke`. Pressing Send appends it to the timeline with `Preview only`; it is not a network delivery.
- Local validation screenshots and accessibility XML are retained outside the repository.

## Not yet implemented or validated

- Android Keystore identity generation and restoration.
- NIP-44/NIP-17 private messaging, signature validation, and recipient receipts.
- Bluetooth LE, GATT, mesh routing, relay reconnection, and physical-device behavior.
- Production signing, release APK/AAB, public-relay deployment, and independent security review.
- A dedicated unit or instrumentation test suite. Current evidence is the build, lint, and synthetic emulator checks above, not a claim of complete messaging validation.

No production-ready messenger is claimed by this foundation. Further milestones must be validated separately before publication as an installable pilot.
