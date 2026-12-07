# QUANTBIT Android

Native Android project written with Kotlin and Jetpack Compose.

**Status: independent implementation in progress.** This is not a production release or an installable messenger yet.

## Product direction

QUANTBIT explores private peer-to-peer communication without accounts. The first Android milestone is a native workspace with Keystore-wrapped identity, encrypted private messages, explicit delivery states, and independently implemented Bluetooth LE and relay transports.

The application uses the owner-supplied pixel-arch mark and the Prism Lattice design language: dark lattice, white typography, spectral strokes, and reduced-motion support.

## Implementation boundaries

- No upstream application source, compatibility package names, or inherited application assets are used.
- Public protocol specifications and official Android APIs are used instead of legacy adapters.
- Runtime dependencies must have a recorded, compatible licence before use.
- Bluetooth LE is not represented as validated until physical-device tests are complete.
- Public-relay deployment, production signing, and independent security review are outside the current milestone.

See `docs/architecture.md` and `docs/licence-evidence.md`.

## Toolchain

- JDK 21
- Android Gradle Plugin 9.3.1
- Kotlin 2.4.10
- Compile/target SDK 37; minimum SDK 26
- Compose BOM 2026.06.01

```bash
./gradlew :app:assembleDebug
```

The application ID is `sh.quantbit`, distinct from any previous installation.

## Licence

The independently written project source is offered under [Apache License 2.0](LICENSE). Third-party dependencies and the owner-supplied brand asset retain their respective notices; see `NOTICE.md`, `THIRD_PARTY_NOTICES.md`, and `docs/licence-evidence.md`.
