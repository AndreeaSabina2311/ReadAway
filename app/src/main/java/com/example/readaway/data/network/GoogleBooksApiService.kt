package com.example.readaway.data.network

import retrofit2.http.GET
import retrofit2.http.Query

interface GoogleBooksApiService {
    @GET("volumes")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("maxResults") maxResults: Int = 15,
        @Query("key") apiKey: String = ApiKey.GOOGLE_BOOKS_API_KEY
    ): GoogleBooksResponse

    @GET("volumes")
    suspend fun searchBooksByIsbn(
        @Query("q") query: String, // va fi de ex: "isbn:978..."
        @Query("maxResults") maxResults: Int = 1,
        @Query("key") apiKey: String = ApiKey.GOOGLE_BOOKS_API_KEY
    ): GoogleBooksResponse
}
