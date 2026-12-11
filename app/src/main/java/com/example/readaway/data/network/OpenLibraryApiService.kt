package com.example.readaway.data.network

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApiService {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 5
    ): OpenLibrarySearchResponse

    // Work API pentru a aduce detaliile/descrierea unei carti in format JSON generic
    @GET("{key}.json")
    suspend fun getWorkDetails(
        @Path("key", encoded = true) key: String
    ): Map<String, Any>
}
