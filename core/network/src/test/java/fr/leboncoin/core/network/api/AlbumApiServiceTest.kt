package fr.leboncoin.core.network.api

import fr.leboncoin.core.network.di.createAlbumApiService
import fr.leboncoin.core.network.dto.AlbumDto
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import mockwebserver3.MockResponse
import mockwebserver3.junit4.MockWebServerRule
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AlbumApiServiceTest {

    @get:Rule
    val serverRule = MockWebServerRule()

    @Test
    fun `reads the albums from the expected address`() = runTest {
        answer("[$ALBUM_JSON]")

        val albums = service().getAlbums()

        assertEquals(listOf(ALBUM), albums)
        assertEquals("/android-technical-test/technical-test.json", serverRule.server.takeRequest().target)
    }

    @Test
    fun `ignores unknown fields`() = runTest {
        answer("[${ALBUM_JSON.replaceFirst("{", """{"extra": true,""")}]")

        assertEquals(listOf(ALBUM), service().getAlbums())
    }

    @Test
    fun `reports a truncated answer as a serialization error`() = runTest {
        answer("[$ALBUM_JSON")

        assertSerializationError()
    }

    @Test
    fun `reports a missing field as a serialization error`() = runTest {
        answer("""[{"albumId": 1, "id": 1}]""")

        assertSerializationError()
    }

    private suspend fun assertSerializationError() {
        val error = runCatching { service().getAlbums() }.exceptionOrNull()

        assertTrue("Unexpected result: $error", error is SerializationException)
    }

    private fun answer(body: String) = serverRule.server.enqueue(MockResponse(body = body))

    private fun service() = createAlbumApiService(serverRule.server.url("/").toString(), OkHttpClient())

    private companion object {
        // First album of the real API.
        const val ALBUM_JSON = """{
            "albumId": 1,
            "id": 1,
            "title": "accusamus beatae ad facilis cum similique qui sunt",
            "url": "https://placehold.co/600x600/92c952/white/png",
            "thumbnailUrl": "https://placehold.co/150x150/92c952/white/png"
        }"""
        val ALBUM = AlbumDto(
            id = 1,
            albumId = 1,
            title = "accusamus beatae ad facilis cum similique qui sunt",
            url = "https://placehold.co/600x600/92c952/white/png",
            thumbnailUrl = "https://placehold.co/150x150/92c952/white/png",
        )
    }
}
