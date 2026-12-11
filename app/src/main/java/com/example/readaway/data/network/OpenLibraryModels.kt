package com.example.readaway.data.network

data class OpenLibrarySearchResponse(
    val docs: List<OpenLibraryDoc>?
)

data class OpenLibraryDoc(
    val key: String?,
    val title: String?,
    val author_name: List<String>?,
    val number_of_pages_median: Int?,
    val cover_i: Long?
)
