# Dependency and asset licence evidence

The independently written foundation is offered under Apache-2.0 after source/provenance review. Third-party components retain their own licences. Each implementation and release milestone must be reviewed again before distribution.

| Dependency / asset | Version or source | Evidence and intended use |
| --- | --- | --- |
| Android Gradle Plugin | 9.3.1 | Android build toolchain. |
| Kotlin | 2.4.10 | Apache-2.0; Android language and standard library. |
| Compose BOM | 2026.06.01 | AndroidX UI dependency alignment; no upstream application UI code. |
| Kotlin coroutines | 1.11.0 | Apache-2.0; state and asynchronous transport. |
| OkHttp | 5.4.0 | Apache-2.0, confirmed from the official repository's `LICENSE.txt`. WebSocket transport. |
| Bouncy Castle | 1.85 | MIT, confirmed from the official repository's `LICENSE.html`. HKDF and ChaCha primitives. |
| ACINQ `secp256k1-kmp` and `secp256k1-kmp-jni-android` / `secp256k1-kmp-jni-jvm` | 0.25.0 | Apache-2.0 from the published Maven POM and repository `LICENSE`. Key validation, ECDH and Schnorr operations. JNI Android is bundled for the app; JNI JVM is test-only. The bundled native secp256k1 implementation and its MIT provenance must be reviewed and included in the release notices. |
| Gson | 2.14.0 | Apache-2.0; protocol JSON. |
| OkHttp MockWebServer | 5.4.0 | Apache-2.0; test-only relay. Not shipped in the app. |
| Space Grotesk | Variable, Medium/SemiBold | SIL Open Font License 1.1; font file and licence must be bundled. |
| IBM Plex Mono | Regular/Medium/SemiBold | SIL Open Font License 1.1; font files and licences must be bundled. |
| QUANTBIT pixel-arch mark | Owner-supplied | Owner-provided brand asset; no third-party logo licence inferred. |

## Protocol and test-vector boundary

NIP-44 v2 and NIP-17 are public technical references. Their prose and pseudocode are not copied into this repository.

`TODO:` the NIPs repository did not expose a licence through GitHub's licence endpoint. The official vector file is at `paulmillr/nip44/nip44.vectors.json`, with SHA-256 `269ed0f69e4c192512cc779e78c555090cebc7c785b609e338a62afc3ce25040`. Before bundling or generating tests from it, record a clear usage basis and preserve its source URL and checksum.

## Provenance gate

Before publication:

1. No upstream application source, identifiers, documentation, or private identity material is present.
2. New implementation files are traceable to official Android/API specifications or original project work.
3. Every runtime and test dependency has a compatible licence and required notices.
4. Internal instruction files, credentials, `.env*`, and private identities are absent.
5. BLE and relay claims are limited to actual validation on the relevant devices and environments.
