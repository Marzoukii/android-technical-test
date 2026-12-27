package fr.leboncoin.core.network.api

import fr.leboncoin.core.network.dto.AlbumDto
import retrofit2.http.GET

interface AlbumApiService {

    @GET("android-technical-test/technical-test.json")
    suspend fun getAlbums(): List<AlbumDto>

    companion object {
        const val BASE_URL = "https://leboncoin.github.io/"
    }
}
