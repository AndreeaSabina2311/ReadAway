package com.example.readaway.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun LibraryScreen(
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    initialFilter: String? = null,
    onBookClick: (Long) -> Unit = {},
    onAddBookClick: () -> Unit = {}
) {
    BookshelfScreen(
        onNavigateBack = onNavigateBack,
        initialFilter = initialFilter,
        onBookClick = onBookClick,
        onAddBookClick = onAddBookClick,
        modifier = modifier
    )
}
