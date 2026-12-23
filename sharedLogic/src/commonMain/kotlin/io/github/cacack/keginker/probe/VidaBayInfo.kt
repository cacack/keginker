package io.github.cacack.keginker.probe

/** Most pixels a side of a decoded panel may have; a reply that claims more, or none, isn't this family's. */
private const val MAX_PANEL_SIDE = 2_000

/** Where [VIDABAY_INFO]'s reply holds the firmware name: 14 ASCII bytes, padded with spaces. */
private val FIRMWARE = 8..21
private const val WIDTH_AT = 23
private const val HEIGHT_AT = 25

/** The length of the session value a [VIDABAY_INFO] reply ends with. */
private const val SESSION_BYTES = 4

/** What a VidaBay Snap frame's [VIDABAY_INFO] reply says about it. */
internal class VidaBayInfo(val firmware: String, val width: Int, val height: Int)

/**
 * Decodes a [VIDABAY_INFO] reply, status word included, at the offsets in
 * Zamua/inkframe's docs/protocol.md; null if it's a refusal or doesn't hold a
 * printable firmware name and a plausible panel size.
 */
internal fun parseVidaBayInfo(reply: ByteArray): VidaBayInfo? {
    if (reply.size < HEIGHT_AT + 2 + SESSION_BYTES) return null
    fun u16(at: Int) = (reply[at].toInt() and 0xFF shl 8) or (reply[at + 1].toInt() and 0xFF)
    val name = reply.copyOfRange(FIRMWARE.first, FIRMWARE.last + 1)
    if (name.any { it !in 0x20..0x7E }) return null
    val firmware = name.decodeToString().trim().ifEmpty { return null }
    val width = u16(WIDTH_AT)
    val height = u16(HEIGHT_AT)
    if (width !in 1..MAX_PANEL_SIDE || height !in 1..MAX_PANEL_SIDE) return null
    return VidaBayInfo(firmware, width, height)
}

/**
 * Where a [VIDABAY_INFO] reply holds its session value: its last 4 bytes, or
 * the 4 before a final `90 00`, since the sources don't settle which. Null
 * for a reply too short to hold one, such as a status word alone.
 */
internal fun vidaBaySession(reply: ByteArray): IntRange? {
    val end = if (isOk(reply)) reply.size - 2 else reply.size
    return if (end >= SESSION_BYTES) end - SESSION_BYTES until end else null
}
