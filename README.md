# QUANTBIT Android

Native Android project written with Kotlin and Jetpack Compose.

**Status: local-relay debug pilot.** The normal workflow creates/restores an identity, encrypts private messages, and reports recipient receipts through a configured loopback relay. This is not a production release, public-relay service, BLE mesh, or independently audited security product.

## Implemented pilot

- secp256k1 identity whose private scalar is encrypted with an AES-GCM key in Android Keystore; corrupt or incomplete stored identity fails closed.
- NIP-44 v2 encryption and NIP-17 gift-wrap private messages, with event signature verification.
- A selected recipient public key, an empty initial timeline, and a composer connected to the real transport. No seeded conversations or fabricated peers.
- Explicit sending, relay-accepted, delivered, read, received, and failed states. Relay `OK` alone never means delivered.
- Delivery/read receipts bound to the sender and inner private-message ID. Message history and outbox are in memory only.
- Owner-supplied branding, local Space Grotesk/IBM Plex Mono fonts, Prism Lattice styling, and an explicitly simulated Anatomy explanation.

## Limitations

- Only loopback WebSocket relay staging is implemented. Automatic reconnect, inbox discovery, relay authentication, persistent history, and public-relay deployment are not included.
- Bluetooth LE transport, mesh routing, multi-hop behavior, and physical-device BLE validation are not implemented or claimed.
- QPX, QB-PQ1, hybrid post-quantum cryptography, and forward secrecy are not implemented in this pilot. Anatomy is a target-structure illustration, not an observed route.
- The APK is debug-signed. Production signing, release hardening, and an independent security audit remain separate requirements.

## Toolchain

- JDK 21
- Android Gradle Plugin 9.3.1
- Kotlin 2.4.10
- Compile/target SDK 37; minimum SDK 26
- Compose BOM 2026.06.01

The application ID is `sh.quantbit`.

## Build and configure

```bash
./gradlew :app:assembleDebug
```

The default relay endpoint is empty and the UI reports `Relay unavailable`. For a loopback-only staging build, set `QUANTBIT_RELAY_URL` when running Gradle. Do not embed credentials, private keys, or a public relay URL.

```bash
export QUANTBIT_RELAY_URL="ws://127.0.0.1:58087/"
./gradlew :app:installDebug
```

The relay must accept Nostr `EVENT`, `REQ`, and `OK` messages for kind 1059 gift wraps. On an emulator, map a device loopback port to the host fixture rather than exposing the host relay:

```bash
adb reverse tcp:58087 tcp:<host-relay-port>
```

Debug builds permit cleartext only for this local staging setup. The relay client rejects non-loopback and non-`ws` endpoints.

## Validation

```bash
./gradlew :app:testDebugUnitTest :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

The relay integration instrumentation runs only when `QUANTBIT_RELAY_URL` is configured and a corresponding loopback fixture is available. Other identity and UI instrumentation tests do not need a relay. The integration uses a fresh synthetic recipient identity and sends only synthetic text.

See `docs/architecture.md`, `docs/validation.md`, and `docs/licence-evidence.md`.

## Licence

The independently written project source is offered under [Apache License 2.0](LICENSE). Third-party dependencies and the owner-supplied brand asset retain their respective notices; see `NOTICE.md`, `THIRD_PARTY_NOTICES.md`, and `docs/licence-evidence.md`. Apache-2.0, native secp256k1 MIT, Bouncy Castle MIT, runtime attribution, and font notices are packaged in `app/src/main/assets/licenses/`.
