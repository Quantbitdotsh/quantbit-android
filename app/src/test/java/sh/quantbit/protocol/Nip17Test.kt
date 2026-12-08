package sh.quantbit.protocol

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class Nip17Test {
    private val sender = IdentityKeys.fromPrivateKey(ByteArray(32).also { it[31] = 3 })
    private val recipient = IdentityKeys.fromPrivateKey(ByteArray(32).also { it[31] = 4 })
    private val wrapper = IdentityKeys.fromPrivateKey(ByteArray(32).also { it[31] = 5 })

    @Test
    fun giftWrapVerifiesAndDecryptsToOriginalRumor() {
        val wrapped = Nip17.wrap(
            sender = sender,
            recipientPublicKeyHex = recipient.publicKeyHex,
            content = "A real private message",
            createdAt = 1_700_000_000,
            wrapperIdentity = wrapper,
            timeJitter = { 1_700_000_001 },
        )
        assertEquals(1059, wrapped.kind)
        assertTrue(wrapped.isValid())
        val rumor = Nip17.unwrap(wrapped, recipient)
        assertEquals("A real private message", rumor.content)
        assertEquals(sender.publicKeyHex, rumor.pubkey)
        assertEquals(14, rumor.kind)
        assertEquals(rumor.computeEventIdHex(), rumor.id)
        assertTrue(rumor.sig.isEmpty())
    }

    @Test
    fun alteredGiftWrapCannotBeDecrypted() {
        val wrapped = Nip17.wrap(
            sender = sender,
            recipientPublicKeyHex = recipient.publicKeyHex,
            content = "private",
            createdAt = 1_700_000_000,
            wrapperIdentity = wrapper,
            timeJitter = { 1_700_000_001 },
        )
        assertThrows(IllegalArgumentException::class.java) {
            Nip17.unwrap(wrapped.copy(content = wrapped.content.dropLast(1) + "A"), recipient)
        }
    }
}
