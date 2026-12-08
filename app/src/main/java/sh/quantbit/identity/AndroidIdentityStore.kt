package sh.quantbit.identity

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec
import sh.quantbit.protocol.IdentityKeys

class AndroidIdentityStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("quantbit.identity", Context.MODE_PRIVATE)

    fun loadOrCreate(): IdentityKeys = synchronized(LOCK) {
        val encrypted = preferences.getString("scalar", null)
        val iv = preferences.getString("iv", null)
        if ((encrypted == null) != (iv == null)) throw IdentityStoreException(IllegalStateException("Incomplete identity"))
        if (encrypted != null && iv != null) return load(encrypted, iv)
        val identity = IdentityKeys.generate()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, keystoreKey())
        val serializedIv = cipher.iv
        val encryptedScalar = cipher.doFinal(identity.privateKey)
        val saved = preferences.edit()
            .putString("scalar", Base64.encodeToString(encryptedScalar, Base64.DEFAULT))
            .putString("iv", Base64.encodeToString(serializedIv, Base64.DEFAULT))
            .commit()
        if (!saved) throw IdentityStoreException(IllegalStateException("Identity could not be saved securely"))
        identity
    }

    private fun load(encrypted: String, iv: String): IdentityKeys = try {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, keystoreKey(), GCMParameterSpec(128, Base64.decode(iv, Base64.DEFAULT)))
        IdentityKeys.fromPrivateKey(cipher.doFinal(Base64.decode(encrypted, Base64.DEFAULT)))
    } catch (error: Exception) {
        throw IdentityStoreException(error)
    }

    private fun keystoreKey() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }.let { store ->
        if (!store.containsAlias(ALIAS)) {
            val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            generator.init(
                KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .setRandomizedEncryptionRequired(true)
                    .build(),
            )
            generator.generateKey()
        }
        store.getKey(ALIAS, null)
    }

    private companion object {
        const val ALIAS = "quantbit.identity.v1"
        val LOCK = Any()
    }
}

class IdentityStoreException(cause: Throwable) : Exception("Identity could not be loaded securely", cause)
