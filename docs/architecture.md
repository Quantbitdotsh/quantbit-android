# Independent Android architecture

## Milestone

A native Android local-relay debug pilot with owner-supplied branding and independently written application code. It is not a production security release or a claim of completed BLE mesh operation.

## Modules

- `identity`: generates a secp256k1 identity and encrypts its private scalar using an AES key held in Android Keystore. The Keystore wraps the secret; secp256k1 hardware-key generation is not assumed. Corrupt or incomplete data fails closed.
- `crypto`: NIP-44 v2 using an independently selected secp256k1 library and Bouncy Castle primitives. `Secp256k1.ecdhRaw` supplies the unhashed x coordinate required by the public specification.
- `protocol`: independently written Nostr event serialization, signature verification, NIP-17 wrapping, and application delivery/read receipts.
- `relay`: OkHttp WebSocket transport restricted to explicit loopback `ws` endpoints. The relay subscription selects kind 1059 events addressed to the current public identity. Invalid signatures and recipients are discarded.
- `conversation`: one selected lowercase public-key peer, an in-memory message list bounded to 512 entries, event deduplication, and explicit delivery states. `ConversationViewModel` loads identity off the main thread and closes transport on lifecycle cleanup.
- `ui`: owner-branded Compose workspace with selectable public identity, recipient input, message timeline, accessible 44 dp composer target, and an Anatomy dialog explicitly labelled as simulated target structure.

## Message path

1. `ConversationViewModel` restores or creates the Keystore-protected identity and starts `ConversationController`.
2. `send` constructs an unsigned private rumor and keeps its inner ID, then NIP-44/NIP-17 wraps it for the selected peer.
3. A validated relay `OK` changes the outgoing state to `Relay accepted`, not delivered.
4. An incoming gift wrap is signature-checked and decrypted through its seal to the inner rumor. Invalid or unrelated events are discarded.
5. A decrypted text from the selected peer is added to the timeline. The app sends an application `delivered` receipt; opening it sends `read`.
6. Receipts are accepted only from the selected peer, with one valid inner-message reference. An outgoing message becomes delivered/read only from that receipt, not from relay acceptance.

## Configuration and storage

- Package and application ID are `sh.quantbit`.
- Product copy lives in Android resources.
- `QUANTBIT_RELAY_URL` supplies `BuildConfig.RELAY_ENDPOINT` at build time; its default is empty. No port, credential, or host filesystem path is embedded in source.
- Only the debug manifest permits cleartext traffic for local staging. The client accepts only `ws` on `127.0.0.1`, `localhost`, or `::1`.
- The identity scalar is persisted encrypted. Conversation history, peer selection, composer drafts, outbox, and receipt state are in memory only.
- Tests use synthetic identities and no real contacts, accounts, or location.

## Boundaries

- Private messages never fall back to plaintext after encryption failure.
- Relay acceptance is not recipient delivery.
- No automatic reconnect, inbox discovery, Nostr AUTH, public-relay service, or persistent history is included.
- Bluetooth LE, mesh routing, multihop behavior, and physical-device BLE validation are not implemented or claimed.
- No forward-secrecy, post-compromise-security, post-quantum-security, complete-metadata-hiding, production-signing, or independent-audit claim is made.
- Internal tool instructions, credentials, private identities, raw logs, and local machine paths do not belong in the repository.

## Public references

- NIP-44 v2: https://github.com/nostr-protocol/nips/blob/master/44.md
- NIP-17: https://github.com/nostr-protocol/nips/blob/master/17.md
- NIP-59: https://github.com/nostr-protocol/nips/blob/master/59.md
- Android Keystore: https://developer.android.com/privacy-and-security/keystore

External protocol references are not copied into this repository.
