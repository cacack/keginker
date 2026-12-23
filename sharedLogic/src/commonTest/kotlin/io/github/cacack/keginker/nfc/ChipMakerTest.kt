package io.github.cacack.keginker.nfc

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private fun maker(technology: String, vararg uid: Int) =
    chipMaker(TagInfo(listOf(technology), ByteArray(uid.size) { uid[it].toByte() }))

class ChipMakerTest {
    @Test
    fun aSevenByteUidNamesItsMaker() {
        assertEquals("Shanghai Fudan Microelectronics", maker("IsoDep", 0x1D, 1, 2, 3, 4, 5, 6))
        assertEquals("NXP", maker("NfcA", 0x04, 1, 2, 3, 4, 5, 6))
    }

    @Test
    fun anNfcVUidNamesItsMakerInEitherByteOrder() {
        assertEquals("STMicroelectronics", maker("ISO 15693", 0xE0, 0x02, 0x24, 1, 2, 3, 4, 5))
        assertEquals("STMicroelectronics", maker("NfcV", 5, 4, 3, 2, 1, 0x24, 0x02, 0xE0))
    }

    @Test
    fun aUidWithoutAMakerCodeNamesNone() {
        // 4 bytes; Waveshare's ASCII WSDZ10m; an 8-byte FeliCa ID; an 8-byte ID without E0.
        assertNull(maker("NfcA", 0x04, 1, 2, 3))
        assertNull(chipMaker(TagInfo(listOf("NfcA"), "WSDZ10m".encodeToByteArray())))
        assertNull(maker("NfcF", 0xE0, 0x02, 1, 2, 3, 4, 5, 6))
        assertNull(maker("NfcV", 0x02, 0x02, 1, 2, 3, 4, 0x02, 0x02))
        assertNull(maker("unknown"))
    }
}
