package sh.quantbit.protocol

import com.google.gson.GsonBuilder
import com.google.gson.annotations.SerializedName
import fr.acinq.secp256k1.Secp256k1
import sh.quantbit.crypto.hexToBytes
import sh.quantbit.crypto.toHexString
import java.security.MessageDigest
import java.security.SecureRandom

private val compactGson = GsonBuilder().disableHtmlEscaping().create()

data class NostrEvent(
    val id: String = "",
    val pubkey: String,
    @SerializedName("created_at") val createdAt: Int,
    val kind: Int,
    val tags: List<List<String>>,
    val content: String,
    val sig: String = "",
) {
    fun computeEventIdHex(): String {
        val serialized = compactGson.toJson(listOf(0, pubkey, createdAt, kind, tags, content))
        return MessageDigest.getInstance("SHA-256").digest(serialized.toByteArray(Charsets.UTF_8)).toHexString()
    }

    fun sign(identity: IdentityKeys, auxiliaryRandomness: ByteArray = SecureRandom().generateSeed(32)): NostrEvent {
        require(pubkey == identity.publicKeyHex) { "Event author does not match the identity" }
        val id = computeEventIdHex()
        val signature = Secp256k1.get().signSchnorr(id.hexToBytes(), identity.privateKey, auxiliaryRandomness)
        return copy(id = id, sig = signature.toHexString())
    }

    fun isValid(): Boolean = runCatching {
        id == computeEventIdHex() && Secp256k1.get().verifySchnorr(sig.hexToBytes(), id.hexToBytes(), pubkey.hexToBytes())
    }.getOrDefault(false)

    fun toJson(): String = compactGson.toJson(this)

    companion object {
        fun fromJson(json: String): NostrEvent = compactGson.fromJson(json, NostrEvent::class.java)
    }
}
