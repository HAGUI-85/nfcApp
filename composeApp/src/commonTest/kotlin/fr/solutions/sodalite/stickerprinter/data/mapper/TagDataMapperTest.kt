package fr.solutions.sodalite.stickerprinter.data.mapper

import fr.solutions.sodalite.stickerprinter.data.model.TagDataDto
import kotlin.test.Test
import kotlin.test.assertEquals

class TagDataMapperTest {

    @Test
    fun `toDomain maps all fields correctly`() {
        val dto = TagDataDto(
            tagId = "AABBCCDD",
            productName = "Produit A",
            description = "Une description",
            attributes = mapOf("taille" to "M", "poids" to "500g"),
        )
        val entity = dto.toDomain()
        assertEquals("AABBCCDD", entity.tagId)
        assertEquals("Produit A", entity.productName)
        assertEquals("Une description", entity.description)
        assertEquals("M", entity.attributes["taille"])
        assertEquals("500g", entity.attributes["poids"])
    }

    @Test
    fun `toDomain maps empty attributes`() {
        val dto = TagDataDto(tagId = "X", productName = "P", description = "D")
        val entity = dto.toDomain()
        assertEquals(emptyMap(), entity.attributes)
    }
}
