package fr.solutions.sodalite.stickerprinter.data.mapper

import fr.solutions.sodalite.stickerprinter.data.model.NfcTagDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NfcTagMapperTest {

    @Test
    fun `toDomain maps all fields correctly`() {
        val dto = NfcTagDto(
            id = "AABBCCDD",
            techList = listOf("android.nfc.tech.NfcA"),
            ndefMessage = "payload",
        )
        val entity = dto.toDomain()
        assertEquals("AABBCCDD", entity.id)
        assertEquals(listOf("android.nfc.tech.NfcA"), entity.techList)
        assertEquals("payload", entity.ndefMessage)
    }

    @Test
    fun `toDomain maps null ndefMessage`() {
        val dto = NfcTagDto(id = "00112233", techList = emptyList())
        val entity = dto.toDomain()
        assertNull(entity.ndefMessage)
    }
}
