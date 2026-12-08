package sh.quantbit.crypto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import sh.quantbit.protocol.IdentityKeys

class Nip44Test {
    private val secretOne = ByteArray(32).also { it[31] = 1 }
    private val secretTwo = ByteArray(32).also { it[31] = 2 }
    private val nonce = ByteArray(32).also { it[31] = 1 }
    private val conversationKey = "c41c775356fd92eadc63ff5a0dc1da211b268cbea22316767095b2871ea1412d".hexToBytes()
    private val expectedPayload = "AgAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAABee0G5VSK0/9YypIObAtDKfYEAjD35uVkHyB0F4DwrcNaCXlCWZKaArsGrY6M9wnuTMxWfp1RTN9Xga8no+kF5Vsb"

    @Test
    fun officialConversationKeyAndPayloadVectorsPass() {
        val recipient = IdentityKeys.fromPrivateKey(secretTwo)
        assertEquals("c6047f9441ed7d6d3045406e95c07cd85c778e4b8cef3ca7abac09b95c709ee5", recipient.publicKeyHex)
        val derived = Nip44.conversationKey(secretOne, recipient.publicKey)
        assertEquals(conversationKey.toHexString(), derived.toHexString())
        val encrypted = Nip44.encrypt("a", conversationKey, nonce)
        assertEquals(expectedPayload, encrypted)
        assertEquals("a", Nip44.decrypt(encrypted, conversationKey))
    }

    @Test
    fun paddingUsesProtocolBucketsAndBoundaries() {
        assertEquals(32, Nip44.paddedLength(1))
        assertEquals(32, Nip44.paddedLength(32))
        assertEquals(64, Nip44.paddedLength(33))
        assertEquals(256, Nip44.paddedLength(255))
        assertEquals(320, Nip44.paddedLength(257))
        assertEquals(65_536, Nip44.paddedLength(65_535))
        assertEquals(65_536, Nip44.paddedLength(65_536))
    }

    @Test
    fun tamperingAndUnknownVersionsAreRejected() {
        val encrypted = Nip44.encrypt("secret", conversationKey, nonce)
        val modified = encrypted.dropLast(1) + if (encrypted.last() == 'A') 'B' else 'A'
        assertThrows(IllegalArgumentException::class.java) {
            Nip44.decrypt(modified, conversationKey)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Nip44.decrypt("#unsupported", conversationKey)
        }
    }
}
