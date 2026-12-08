# Independent Android architecture

## Milestone

Build a native Android pilot with owner-supplied branding and independently written application code. There is no desktop or upstream application target in this repository.

## Modules

- `identity`: generates a secp256k1 identity and encrypts its private scalar using an AES key held in Android Keystore. The Keystore wraps the secret; secp256k1 hardware-key generation is not assumed. Corrupt data fails closed.
- `crypto`: NIP-44 v2 using an independently selected secp256k1 library and Bouncy Castle primitives. `Secp256k1.ecdhRaw` supplies the unhashed x coordinate required by the public specification.
- `protocol`: independently written Nostr event serialization, signature verification, NIP-17 wrapping, and application delivery/read receipts.
- `transport.ble`: Android `BluetoothGattServer`, `BluetoothGatt`, advertising, and scanning APIs. A separate protocol document is required before multihop behavior is claimed. No legacy mesh compatibility is assumed.
- `transport.relay`: OkHttp WebSocket transport, with a loopback-only development fixture before any public-relay decision.
- `conversation`: peer validation, per-peer drafts, bounded outbox, reconnect, deduplication, and receipt states.
- `ui`: owner-branded Compose workspace with accessible peer selection, message timeline, delivery states, anatomy, and reduced motion.

## Constraints

- Package and application ID are `sh.quantbit`.
- Product copy lives in Android resources.
- Tests use synthetic identities and no real contacts or location.
- Private messages never fall back to plaintext after an encryption failure.
- Relay `OK` is not a recipient receipt.
- No forward-secrecy, post-compromise-security, post-quantum-security, or independent-audit claim is made.
- Bluetooth behavior is not considered validated by emulator screenshots alone.
- Internal tool instructions, credentials, private identities, and local machine paths do not belong in the repository.

## Current state

The native foundation now includes a Prism Lattice chat workspace with the owner-supplied logo, local fonts, a conversation header, bottom message bubbles, a local-only composer, and a six-layer Anatomy dialog. It uses synthetic preview content and local in-memory messages only; it does not claim transport delivery. Protocol, Keystore, BLE, relay, and production messaging milestones are not represented as complete until validated separately.

## Public references

- NIP-44 v2: https://github.com/nostr-protocol/nips/blob/master/44.md
- NIP-17: https://github.com/nostr-protocol/nips/blob/master/17.md
- NIP-59: https://github.com/nostr-protocol/nips/blob/master/59.md
- Bluetooth permissions: https://developer.android.com/develop/connectivity/bluetooth/bt-permissions
- BLE overview: https://developer.android.com/develop/connectivity/bluetooth/ble/ble-overview
- Android Keystore: https://developer.android.com/privacy-and-security/keystore

External references are not copied into this repository.
