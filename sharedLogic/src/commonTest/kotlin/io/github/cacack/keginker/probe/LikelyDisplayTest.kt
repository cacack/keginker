package io.github.cacack.keginker.probe

import io.github.cacack.keginker.nfc.TagKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private val HANSHOW_CC = bytes(0x00, 0x0F, 0x20, 0x00, 0x12, 0x00, 0x18, 0x04, 0x06, 0xE1, 0x04, 0x03, 0x84, 0x00, 0x00)

private fun text(value: String) = ndefRecord(1, "T", bytes(0x02) + "en$value".encodeToByteArray())

private fun likely(record: ByteArray, cc: ByteArray? = null, kind: TagKind = TagKind.NFC_A) = likelyDisplay(
    ProbeResult(
        tag = null, protocol = "unsupported", kind = kind, acceptedAids = emptyList(),
        capabilityContainer = cc, ndef = parseNdefMessage(record), note = null, exchanges = emptyList(),
    ),
)?.substringBefore(" electronic")

class LikelyDisplayTest {
    @Test
    fun aHanshowLabelNeedsBothItsContainerAndItsId() {
        assertEquals("Hanshow", likely(text("54-8F-95-8B"), HANSHOW_CC, TagKind.ISO_DEP))
        assertNull(likely(text("54-8F-95-8B"), HANSHOW_CC.copyOf(14) + bytes(0xFF), TagKind.ISO_DEP))
        assertNull(likely(text("54-8F-95-8B-00"), HANSHOW_CC, TagKind.ISO_DEP))
        assertNull(likely(text("54-8F-95-8B")))
    }

    @Test
    fun aVusionLinkMustBeOnItsOwnHost() {
        assertEquals("SES-imagotag (Vusion)", likely(ndefRecord(1, "U", bytes(0x04) + "nfc.imagotag.com/AA2CD0C9".encodeToByteArray())))
        assertNull(likely(ndefRecord(1, "U", bytes(0x04) + "nfc.imagotag.com.example/AA2CD0C9".encodeToByteArray())))
    }

    @Test
    fun anXteIdentityIsFoundWithoutALanguageCode() {
        assertEquals("XTE", likely(ndefRecord(1, "T", "36330B001D9F,140,122,250,BWRY,0,0,0,0,CN".encodeToByteArray())))
    }

    @Test
    fun otherTagsGetNoGuess() {
        assertNull(likely(launcherRecord("com.example.epaper")))
        assertNull(likely(text("hello")))
        assertNull(likely(ByteArray(0)))
    }
}
