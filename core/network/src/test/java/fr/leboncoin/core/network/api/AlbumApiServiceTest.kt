package fr.leboncoin.core.network.api

import fr.leboncoin.core.network.di.createAlbumApiService
import fr.leboncoin.core.network.dto.AlbumDto
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.junit4.MockWebServerRule
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AlbumApiServiceTest {

    @get:Rule
    val serverRule = MockWebServerRule()

    @Test
    fun `reads albums and ignores unknown fields`() = runTest {
        val server = serverRule.server
        server.enqueue(
            MockResponse(
                body = """[{"albumId":1,"id":2,"title":"t","url":"u","thumbnailUrl":"tu","extra":true}]"""
            )
        )

        val albums = createAlbumApiService(server.url("/").toString(), OkHttpClient()).getAlbums()

        assertEquals(
            listOf(AlbumDto(id = 2, albumId = 1, title = "t", url = "u", thumbnailUrl = "tu")),
            albums,
        )
        assertEquals("/android-technical-test/technical-test.json", server.takeRequest().target)
    }
}
