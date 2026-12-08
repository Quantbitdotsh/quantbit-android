package sh.quantbit.identity

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import sh.quantbit.crypto.toHexString

@RunWith(AndroidJUnit4::class)
class AndroidIdentityStoreTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val store = AndroidIdentityStore(context)

    @After
    fun clearSyntheticIdentity() {
        context.getSharedPreferences("quantbit.identity", Context.MODE_PRIVATE).edit().clear().apply()
    }

    @Test
    fun generatedIdentityIsEncryptedAndRestored() {
        val first = store.loadOrCreate()
        val restored = store.loadOrCreate()
        assertEquals(first.publicKeyHex, restored.publicKeyHex)
        assertArrayEquals(first.privateKey, restored.privateKey)
        val stored = context.getSharedPreferences("quantbit.identity", Context.MODE_PRIVATE)
            .getString("scalar", "")
        assert(stored != first.privateKey.toHexString())
    }

    @Test
    fun corruptIdentityFailsClosed() {
        context.getSharedPreferences("quantbit.identity", Context.MODE_PRIVATE)
            .edit().putString("scalar", "AA==").apply()
        assertThrows(IdentityStoreException::class.java) { store.loadOrCreate() }
    }
}
