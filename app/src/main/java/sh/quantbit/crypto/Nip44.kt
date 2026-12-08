package sh.quantbit.crypto

import fr.acinq.secp256k1.Secp256k1
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.Security
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import org.bouncycastle.crypto.engines.ChaCha7539Engine
import org.bouncycastle.crypto.params.KeyParameter
import org.bouncycastle.crypto.params.ParametersWithIV
import org.bouncycastle.jce.provider.BouncyCastleProvider

object Nip44 {
    private const val VERSION: Byte = 2
    private const val MAX_PLAINTEXT_BYTES = 65_536
    private val random = SecureRandom()

    init {
        if (Security.getProvider("BC") == null) Security.addProvider(BouncyCastleProvider())
    }

    fun conversationKey(privateKey: ByteArray, publicKey: ByteArray): ByteArray {
        require(privateKey.size == 32 && Secp256k1.get().secKeyVerify(privateKey)) { "Invalid private scalar" }
        require(publicKey.size == 32) { "Expected an x-only public key" }
        val sharedX = Secp256k1.get().ecdhRaw(privateKey, byteArrayOf(2) + publicKey)
        return hmac("nip44-v2".toByteArray(), sharedX)
    }

    fun encrypt(plaintext: String, conversationKey: ByteArray, nonce: ByteArray = ByteArray(32).also(random::nextBytes)): String {
        require(conversationKey.size == 32) { "Invalid conversation key" }
        require(nonce.size == 32) { "Invalid nonce" }
        val content = pad(plaintext.toByteArray(Charsets.UTF_8))
        val (key, iv, macKey) = messageKeys(conversationKey, nonce)
        val ciphertext = chaCha20(key, iv, content, Cipher.ENCRYPT_MODE)
        val mac = hmac(macKey, nonce + ciphertext)
        return Base64.getEncoder().encodeToString(byteArrayOf(VERSION) + nonce + ciphertext + mac)
    }

    fun decrypt(payload: String, conversationKey: ByteArray): String {
        require(conversationKey.size == 32) { "Invalid conversation key" }
        require(payload.isNotEmpty() && payload[0] != '#') { "Unknown payload version" }
        require(payload.length >= 132) { "Invalid payload size" }
        val decoded = Base64.getDecoder().decode(payload)
        require(decoded.size >= 99 && decoded[0] == VERSION) { "Unsupported payload version" }
        val nonce = decoded.copyOfRange(1, 33)
        val ciphertext = decoded.copyOfRange(33, decoded.size - 32)
        val expectedMac = decoded.copyOfRange(decoded.size - 32, decoded.size)
        val (key, iv, macKey) = messageKeys(conversationKey, nonce)
        val actualMac = hmac(macKey, nonce + ciphertext)
        require(MessageDigest.isEqual(expectedMac, actualMac)) { "Invalid message authentication code" }
        return String(unpad(chaCha20(key, iv, ciphertext, Cipher.DECRYPT_MODE)), Charsets.UTF_8)
    }

    internal fun paddedLength(length: Int): Int {
        require(length in 1..MAX_PLAINTEXT_BYTES) { "Invalid plaintext length" }
        if (length <= 32) return 32
        val nextPower = Integer.highestOneBit(length - 1) shl 1
        val chunk = if (nextPower <= 256) 32 else nextPower / 8
        return (length - 1) / chunk * chunk + chunk
    }

    private fun pad(plaintext: ByteArray): ByteArray {
        val prefix = if (plaintext.size >= 65_536) {
            ByteBuffer.allocate(6).putShort(0).putInt(plaintext.size).array()
        } else {
            ByteBuffer.allocate(2).putShort(plaintext.size.toShort()).array()
        }
        return prefix + plaintext + ByteArray(paddedLength(plaintext.size) - plaintext.size)
    }

    private fun unpad(padded: ByteArray): ByteArray {
        require(padded.size >= 34) { "Invalid padding" }
        val shortLength = (padded[0].toInt() and 0xff) shl 8 or (padded[1].toInt() and 0xff)
        val extended = shortLength == 0
        val prefixSize = if (extended) 6 else 2
        val length = if (extended) {
            ByteBuffer.wrap(padded, 2, 4).int.toLong() and 0xffffffffL
        } else {
            shortLength.toLong()
        }
        require(length in 1..MAX_PLAINTEXT_BYTES && (!extended || length >= 65_536)) { "Invalid plaintext length" }
        require(prefixSize + paddedLength(length.toInt()) == padded.size) { "Invalid padded size" }
        val contentEnd = prefixSize + length.toInt()
        require(contentEnd <= padded.size) { "Truncated plaintext" }
        return padded.copyOfRange(prefixSize, contentEnd)
    }

    private fun messageKeys(conversationKey: ByteArray, nonce: ByteArray): Triple<ByteArray, ByteArray, ByteArray> {
        val expanded = hkdfExpand(conversationKey, nonce, 76)
        return Triple(expanded.copyOfRange(0, 32), expanded.copyOfRange(32, 44), expanded.copyOfRange(44, 76))
    }

    private fun chaCha20(key: ByteArray, nonce: ByteArray, input: ByteArray, mode: Int): ByteArray {
        val engine = ChaCha7539Engine()
        engine.init(mode == Cipher.ENCRYPT_MODE, ParametersWithIV(KeyParameter(key), nonce))
        return ByteArray(input.size).also { engine.processBytes(input, 0, input.size, it, 0) }
    }

    private fun hkdfExpand(prk: ByteArray, info: ByteArray, length: Int): ByteArray {
        var previous = ByteArray(0)
        val output = ByteBuffer.allocate(length)
        var counter = 1
        while (output.hasRemaining()) {
            previous = hmac(prk, previous + info + byteArrayOf(counter.toByte()))
            output.put(previous, 0, minOf(32, output.remaining()))
            counter += 1
        }
        return output.array()
    }

    private fun hmac(key: ByteArray, input: ByteArray): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        return mac.doFinal(input)
    }
}
