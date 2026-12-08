package sh.quantbit.crypto

private val HEX = Regex("[0-9a-fA-F]*")

fun String.hexToBytes(): ByteArray {
    require(length % 2 == 0 && HEX.matches(this)) { "Invalid hexadecimal value" }
    return ByteArray(length / 2) { index ->
        substring(index * 2, index * 2 + 2).toInt(16).toByte()
    }
}

fun ByteArray.toHexString(): String = joinToString("") { "%02x".format(it.toInt() and 0xff) }
