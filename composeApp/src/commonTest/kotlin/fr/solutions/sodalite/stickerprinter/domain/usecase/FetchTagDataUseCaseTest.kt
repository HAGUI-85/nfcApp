package fr.solutions.sodalite.stickerprinter.domain.usecase

import fr.solutions.sodalite.stickerprinter.domain.entity.TagData
import fr.solutions.sodalite.stickerprinter.domain.repository.TagDataRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class FetchTagDataUseCaseTest {

    private val fakeRepository = object : TagDataRepository {
        override suspend fun fetchTagData(tagId: String): TagData {
            if (tagId == "AABBCCDD") {
                return TagData(
                    tagId = tagId,
                    productName = "Produit Test",
                    description = "Description du produit",
                    attributes = mapOf("couleur" to "rouge"),
                )
            }
            throw IllegalStateException("Tag inconnu: $tagId")
        }
    }

    private val useCase = FetchTagDataUseCase(fakeRepository)

    @Test
    fun `invoke returns data for known tag`() = runTest {
        val data = useCase("AABBCCDD")
        assertEquals("Produit Test", data.productName)
        assertEquals("rouge", data.attributes["couleur"])
    }

    @Test
    fun `invoke throws for unknown tag`() = runTest {
        assertFailsWith<IllegalStateException> {
            useCase("UNKNOWN")
        }
    }
}
