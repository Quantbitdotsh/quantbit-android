package sh.quantbit.protocol

import fr.acinq.secp256k1.Secp256k1
import sh.quantbit.crypto.hexToBytes
import sh.quantbit.crypto.toHexString
import java.security.SecureRandom

class IdentityKeys private constructor(
    val privateKey: ByteArray,
    val publicKey: ByteArray,
) {
    val publicKeyHex: String = publicKey.toHexString()

    override fun toString(): String = "IdentityKeys(publicKey=$publicKeyHex)"

    companion object {
        fun fromPrivateKey(privateKey: ByteArray): IdentityKeys {
            require(privateKey.size == 32 && Secp256k1.get().secKeyVerify(privateKey)) { "Invalid private scalar" }
            val uncompressed = Secp256k1.get().pubkeyCreate(privateKey)
            val compressed = Secp256k1.get().pubKeyCompress(uncompressed)
            return IdentityKeys(privateKey.copyOf(), compressed.copyOfRange(1, compressed.size))
        }

        fun fromPrivateKeyHex(privateKeyHex: String): IdentityKeys = fromPrivateKey(privateKeyHex.hexToBytes())

        fun generate(): IdentityKeys {
            val random = SecureRandom()
            while (true) {
                val candidate = ByteArray(32)
                random.nextBytes(candidate)
                if (Secp256k1.get().secKeyVerify(candidate)) return fromPrivateKey(candidate)
            }
        }
    }
}
