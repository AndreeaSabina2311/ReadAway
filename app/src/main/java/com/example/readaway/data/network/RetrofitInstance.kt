package com.example.readaway.data.network

import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.example.readaway.data.ai.TranslationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

object RetrofitInstance {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "ReadAwayApp/1.0 (contact@example.com)")
                .build()
            chain.proceed(request)
        }
        .build()

    val googleApi: GoogleBooksApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://www.googleapis.com/books/v1/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GoogleBooksApiService::class.java)
    }

    val openLibraryApi: OpenLibraryApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://openlibrary.org/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenLibraryApiService::class.java)
    }

    val wikipediaApi: WikipediaApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://ro.wikipedia.org/w/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(WikipediaApiService::class.java)
    }

    suspend fun fetchOfficialDescription(title: String, author: String): String = withContext(Dispatchers.IO) {
        var bestDescription = ""
        val mainAuthor = author.split(",").firstOrNull()?.trim() ?: author

        // 1. Wikipedia API
        try {
            val wikiQuery = "$title $mainAuthor"
            val response = wikipediaApi.searchAndGetSummary(query = wikiQuery)
            val wikiDesc = response.query?.pages?.values?.firstOrNull()?.extract
            if (wikiDesc != null && wikiDesc.length > 50) {
                bestDescription = wikiDesc
            }
        } catch (_: Exception) { }

        // 2. Google Books Exact Search
        if (bestDescription.length < 300) {
            try {
                val exactQuery = "intitle:\"$title\" inauthor:\"$mainAuthor\""
                val response = googleApi.searchBooks(query = exactQuery)
                val exactDesc = response.items?.firstOrNull { !it.volumeInfo?.description.isNullOrBlank() }?.volumeInfo?.description
                if (exactDesc != null && exactDesc.length > bestDescription.length) {
                    bestDescription = exactDesc
                }
            } catch (_: Exception) { }
        }

        // 3. Google Books Relaxed Search
        if (bestDescription.length < 300) {
            try {
                val relaxedQuery = "intitle:\"$title\""
                val response = googleApi.searchBooks(query = relaxedQuery)
                val relaxedDesc = response.items?.firstOrNull { !it.volumeInfo?.description.isNullOrBlank() }?.volumeInfo?.description
                if (relaxedDesc != null && relaxedDesc.length > bestDescription.length) {
                    bestDescription = relaxedDesc
                }
            } catch (_: Exception) { }
        }

        // 4. AI Translation Fallback
        if (bestDescription.length < 300) {
            try {
                val englishTitle = TranslationHelper.translate(title, "ro", "en")
                val fallbackQuery = "intitle:\"$englishTitle\" inauthor:\"$mainAuthor\""
                val fallbackResponse = googleApi.searchBooks(query = fallbackQuery)
                val enDesc = fallbackResponse.items?.firstOrNull { !it.volumeInfo?.description.isNullOrBlank() }?.volumeInfo?.description
                if (enDesc != null && enDesc.length > bestDescription.length) {
                    bestDescription = enDesc
                }
            } catch (_: Exception) { }
        }

        // 5. Final Translation to Romanian
        if (bestDescription.isNotBlank()) {
            try {
                val inputLang = TranslationHelper.identifyLanguage(title)
                val targetLang = if (inputLang == "en") "en" else "ro"

                var descLang = TranslationHelper.identifyLanguage(bestDescription)
                if (descLang == "und") descLang = "en"

                bestDescription = TranslationHelper.translate(bestDescription, descLang, targetLang)
            } catch (_: Exception) { }
        }
        
        return@withContext bestDescription
    }
}
