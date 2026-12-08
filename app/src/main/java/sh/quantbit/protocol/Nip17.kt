package sh.quantbit.protocol

import sh.quantbit.crypto.Nip44
import sh.quantbit.crypto.hexToBytes
import java.security.SecureRandom

object Nip17 {
    fun wrap(
        sender: IdentityKeys,
        recipientPublicKeyHex: String,
        content: String,
        createdAt: Int = (System.currentTimeMillis() / 1000).toInt(),
        wrapperIdentity: IdentityKeys = IdentityKeys.generate(),
        timeJitter: (Long) -> Int = { now -> (now - SecureRandom().nextInt(172_801)).toInt() },
        additionalTags: List<List<String>> = emptyList(),
    ): NostrEvent {
        val recipientKey = recipientPublicKeyHex.hexToBytes()
        val rumor = rumor(sender, recipientPublicKeyHex, content, createdAt, additionalTags)
        val seal = NostrEvent(
            pubkey = sender.publicKeyHex,
            createdAt = timeJitter(System.currentTimeMillis()),
            kind = 13,
            tags = emptyList(),
            content = Nip44.encrypt(rumor.toJson(), Nip44.conversationKey(sender.privateKey, recipientKey)),
        ).sign(sender)
        return NostrEvent(
            pubkey = wrapperIdentity.publicKeyHex,
            createdAt = timeJitter(System.currentTimeMillis()),
            kind = 1059,
            tags = listOf(listOf("p", recipientPublicKeyHex)),
            content = Nip44.encrypt(seal.toJson(), Nip44.conversationKey(wrapperIdentity.privateKey, recipientKey)),
        ).sign(wrapperIdentity)
    }

    fun rumor(
        sender: IdentityKeys,
        recipientPublicKeyHex: String,
        content: String,
        createdAt: Int,
        additionalTags: List<List<String>> = emptyList(),
    ): NostrEvent {
        require(content.isNotBlank()) { "Private content cannot be blank" }
        require(createdAt > 0) { "Invalid timestamp" }
        require(Regex("[0-9a-f]{64}").matches(recipientPublicKeyHex)) { "Invalid recipient" }
        return NostrEvent(
            pubkey = sender.publicKeyHex,
            createdAt = createdAt,
            kind = 14,
            tags = listOf(listOf("p", recipientPublicKeyHex), listOf("p", sender.publicKeyHex)) + additionalTags,
            content = content,
        ).let { it.copy(id = it.computeEventIdHex()) }
    }

    fun unwrap(event: NostrEvent, recipient: IdentityKeys): NostrEvent {
        require(event.kind == 1059 && event.isValid()) { "Invalid gift wrap" }
        require(event.tags.any { it.size >= 2 && it[0] == "p" && it[1] == recipient.publicKeyHex }) { "Wrong recipient" }
        val recipientKey = recipient.publicKey
        val seal = NostrEvent.fromJson(
            Nip44.decrypt(event.content, Nip44.conversationKey(recipient.privateKey, event.pubkey.hexToBytes())),
        )
        require(seal.kind == 13 && seal.isValid() && seal.tags.isEmpty()) { "Invalid seal" }
        val rumor = NostrEvent.fromJson(
            Nip44.decrypt(seal.content, Nip44.conversationKey(recipient.privateKey, seal.pubkey.hexToBytes())),
        )
        require(rumor.kind == 14 && rumor.sig.isEmpty()) { "Invalid rumor" }
        require(rumor.pubkey == seal.pubkey) { "Rumor and seal authors differ" }
        require(rumor.id == rumor.computeEventIdHex()) { "Invalid rumor id" }
        require(rumor.tags.any { it.size >= 2 && it[0] == "p" && it[1] == recipient.publicKeyHex }) { "Wrong rumor recipient" }
        return rumor
    }

    fun receipt(
        sender: IdentityKeys,
        recipientPublicKeyHex: String,
        messageId: String,
        type: String,
        createdAt: Int = (System.currentTimeMillis() / 1000).toInt(),
        wrapperIdentity: IdentityKeys = IdentityKeys.generate(),
    ): NostrEvent {
        require(type in setOf("delivered", "read")) { "Unknown receipt type" }
        require(Regex("[0-9a-f]{64}").matches(messageId)) { "Invalid message id" }
        return wrap(
            sender = sender,
            recipientPublicKeyHex = recipientPublicKeyHex,
            content = "quantbit.receipt.v1:$type",
            createdAt = createdAt,
            wrapperIdentity = wrapperIdentity,
            additionalTags = listOf(listOf("e", messageId, "", "reply")),
        )
    }
}
