package io.github.cacack.keginker.nfc

internal const val ST = "STMicroelectronics"
internal const val NXP = "NXP"

/**
 * IC manufacturer codes seen on NFC tags. 02 to 07 are from the ISO/IEC
 * 7816-6 register (Amd 1:2000, Table 9, where 04 is Philips, now NXP); 16
 * and 1D are from Proxmark3's list (client/src/cmdhf14a.c).
 */
private val CHIP_MAKERS = mapOf(
    0x02 to ST,
    0x04 to NXP,
    0x05 to "Infineon",
    0x07 to "Texas Instruments",
    0x16 to "EM Microelectronic",
    0x1D to "Shanghai Fudan Microelectronics",
)

/** The technologies, on Android and iOS, whose UIDs are laid out as ISO/IEC 15693 has them. */
private val NFC_V_TECHNOLOGIES = setOf("NfcV", "ISO 15693")

/**
 * The maker of [tag]'s NFC chip, as its UID claims it: the first byte of a 7-
 * or 10-byte ISO 14443 UID, or the byte after E0 in an ISO 15693 one, which
 * Android gives least significant byte first. Null for a code not listed and
 * for a UID that carries none: a 4-byte one may be random or reused. The chip
 * maker is rarely the display's vendor.
 */
internal fun chipMaker(tag: TagInfo): String? {
    val uid = tag.uid
    val code = when {
        uid.size == 8 && tag.technologies.any { it in NFC_V_TECHNOLOGIES } -> when (0xE0.toByte()) {
            uid[0] -> uid[1]
            uid[7] -> uid[6]
            else -> return null
        }
        uid.size == 7 || uid.size == 10 -> uid[0]
        else -> return null
    }
    return CHIP_MAKERS[code.toInt() and 0xFF]
}
