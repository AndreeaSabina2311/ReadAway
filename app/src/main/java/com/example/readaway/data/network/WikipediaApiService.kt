package com.example.readaway.data.network

import retrofit2.http.GET
import retrofit2.http.Query

// Modele pentru Wikipedia API
data class WikiResponse(
    val query: WikiQuery?
)

data class WikiQuery(
    val pages: Map<String, WikiPage>?
)

data class WikiPage(
    val pageid: Long?,
    val title: String?,
    val extract: String?
)

interface WikipediaApiService {
    @GET("api.php?action=query&prop=extracts&exintro=1&explaintext=1&format=json&generator=search&gsrlimit=1")
    suspend fun searchAndGetSummary(
        @Query("gsrsearch") query: String
    ): WikiResponse
}
