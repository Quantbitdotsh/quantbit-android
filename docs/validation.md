# Local-relay pilot validation

## Verified implementation

- `:app:testDebugUnitTest`: 11 JVM tests pass. Coverage includes the official NIP-44 conversation-key/payload vector, NIP-17 wrapping and tamper rejection, event IDs and signatures, real WebSocket exchange between two clients, and controller delivery-state rules.
- `:app:connectedDebugAndroidTest`: two Keystore tests, two normal-UI tests, and one real-relay integration test. The integration requires a configured loopback fixture; it is skipped with an explicit assumption when no endpoint is configured.
- `:app:lintDebug`: passes for the pilot implementation.
- The normal Compose UI has no seeded messages, preview peer, fake hop count, or preview-only send state. Relay acceptance is displayed distinctly from recipient delivery.
- The Android Keystore test restores the same private identity, verifies stored ciphertext is not the private-key hex, and rejects incomplete/corrupt storage.
- A separate emulator check compared the visible public identity before and after `am force-stop` plus a cold activity start; the 64-character identity matched exactly.

## Real relay integration

`LocalRelayMessengerTest` launches the normal `MainActivity`, creates/restores the actual Android identity, and connects a second client with a fresh synthetic identity to the loopback staging relay.

The test verifies all of the following through real UI actions and protocol events:

1. The recipient public key and message are entered through the normal composer.
2. The second client receives a valid kind 1059 gift wrap and decrypts the exact synthetic message from the Android identity.
3. A recipient-signed delivered receipt changes the Android UI to `Delivered`.
4. A second-client private reply is decrypted and displayed by Android.
5. Android returns a delivered receipt referencing the inner rumor ID, not the outer gift-wrap ID.
6. Opening the incoming message emits a corresponding read receipt.

The screenshot is captured only after these assertions pass. Local screenshots and accessibility XML are retained outside the repository. They contain only synthetic identities and text. The second client is instrumentation using the production NIP-44/NIP-17 transport; desktop-client interoperability is not claimed by this test.

## Artifact scope

The debug APK is produced as `app/build/outputs/apk/debug/app-debug.apk`. A suitable pilot artifact must be installed and exercised with a loopback relay before publication. Debug signing and emulator evidence are not production-signing or physical-device evidence.

## Explicitly not implemented or validated

- Bluetooth LE, GATT, mesh routing, multi-hop delivery, and physical-device BLE behavior.
- Public-relay deployment, relay authentication, inbox discovery, automatic reconnect, and persistent conversation history.
- QPX/QB-PQ1 hybrid post-quantum cryptography, forward secrecy, and post-compromise security.
- Independent protocol/security audit, release hardening, and production signing.

No production-ready messenger, public network, or post-quantum security claim is made by this pilot.
