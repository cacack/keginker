package io.github.cacack.keginker.probe

import io.github.cacack.keginker.nfc.TagKind

/** The capability container of a Hanshow label with its factory firmware (wang551/nowa154-etag, docs/nfc_handylink_protocol.md, fb549ca). */
private val HANSHOW_CC = bytes(0x00, 0x0F, 0x20, 0x00, 0x12, 0x00, 0x18, 0x04, 0x06, 0xE1, 0x04, 0x03, 0x84, 0x00, 0x00)

/** The label ID in a Hanshow label's text record, such as 54-8F-95-8B. */
private val HANSHOW_ID = Regex("Text: [0-9A-F]{2}(-[0-9A-F]{2}){3}")

/** An SES-imagotag (Vusion) label's link (H0nz4k/OpenVusion, tools/ElaTool/README.md, e23a891). */
private const val VUSION_LINK = "URI: https://nfc.imagotag.com/"

/** An XTE label's Bluetooth address, type, height, width and colors (mattjoyce/xte-esl, docs/nfc-findings.md, 24d8fd0). */
private val XTE_IDENTITY = Regex("[0-9A-F]{12},[0-9]+,[0-9]+,[0-9]+,[A-Z]+,")

/**
 * The electronic shelf label [result]'s tag looks like, from what published
 * reads of such labels hold, or null. These run on a battery and take their
 * image by radio, so no NFC query names them; their NDEF record does.
 */
internal fun likelyDisplay(result: ProbeResult): String? {
    val records = result.ndef?.records ?: return null
    val shown = records.map(::describeNdefRecord)
    return when {
        result.kind == TagKind.ISO_DEP && result.capabilityContainer.contentEquals(HANSHOW_CC) && shown.any(HANSHOW_ID::matches) ->
            "Hanshow electronic shelf label. Its maker updates the image by radio; no way to write it over NFC is known. " +
                "Compare the text above with the barcode on its case"
        shown.any { it.startsWith(VUSION_LINK) } ->
            "SES-imagotag (Vusion) electronic shelf label. Its maker updates the image by radio"
        // Its text record lacks the usual language code, so the raw payload is searched.
        records.any { XTE_IDENTITY.containsMatchIn(it.payload.decodeToString()) } ->
            "XTE electronic shelf label. Its maker updates the image over Bluetooth"
        else -> null
    }
}
