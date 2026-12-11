package com.example.readaway

import com.example.readaway.ui.screens.CameraScannerViewModel
import com.example.readaway.ui.screens.DigitalBookSuggestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraScannerViewModelTest {

    @Test
    fun manualQueryChange_filtersSuggestions() {
        val viewModel = CameraScannerViewModel()
        viewModel.onManualQueryChange("1984")

        val state = viewModel.uiState.value
        assertEquals("1984", state.manualInputQuery)
        assertTrue(state.suggestions.any { it.title == "1984" })
    }

    @Test
    fun selectSuggestion_populatesTitleAuthorAndDescription() {
        val viewModel = CameraScannerViewModel()
        val suggestion = DigitalBookSuggestion(
            title = "Dune",
            author = "Frank Herbert",
            defaultDescription = "Epopee SF magnifică pe planeta Arrakis."
        )

        viewModel.selectSuggestion(suggestion)

        val state = viewModel.uiState.value
        assertEquals("Dune", state.scannedTitle)
        assertEquals("Frank Herbert", state.scannedAuthor)
        assertEquals("Epopee SF magnifică pe planeta Arrakis.", state.generatedDescription)
        assertNotNull(state.scanSuccessMessage)
    }

    @Test
    fun updateFields_modifiesStateCorrectly() {
        val viewModel = CameraScannerViewModel()

        viewModel.updateScannedTitle("Micul Prinț")
        viewModel.updateScannedAuthor("Antoine de Saint-Exupéry")
        viewModel.updateGeneratedDescription("O carte despre prietenie.")

        val state = viewModel.uiState.value
        assertEquals("Micul Prinț", state.scannedTitle)
        assertEquals("Antoine de Saint-Exupéry", state.scannedAuthor)
        assertEquals("O carte despre prietenie.", state.generatedDescription)
    }
}
