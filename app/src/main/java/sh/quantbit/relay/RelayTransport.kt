package sh.quantbit.relay

import kotlinx.coroutines.flow.StateFlow
import sh.quantbit.protocol.NostrEvent

interface RelayTransport {
    val connected: StateFlow<Boolean>
    suspend fun connect()
    suspend fun publish(event: NostrEvent): String
    fun close()
}
