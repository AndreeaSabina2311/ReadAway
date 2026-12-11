package com.example.readaway.ui.screens

import android.content.Context
import android.net.Uri
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.readaway.data.network.RetrofitInstance
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import java.io.File
import java.util.concurrent.Executors

data class DigitalBookSuggestion(
    val title: String,
    val author: String,
    val defaultDescription: String
)

data class CameraScannerUiState(
    val isProcessing: Boolean = false,
    val scannedTitle: String = "",
    val scannedAuthor: String = "",
    val generatedDescription: String = "",
    val rawScannedText: String = "",
    val manualInputQuery: String = "",
    val suggestions: List<DigitalBookSuggestion> = emptyList(),
    val scanSuccessMessage: String? = null,
    val errorMessage: String? = null
)

class CameraScannerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CameraScannerUiState())
    val uiState: StateFlow<CameraScannerUiState> = _uiState.asStateFlow()

    private var textRecognizer: com.google.mlkit.vision.text.TextRecognizer? = null
    
    private val barcodeScanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_EAN_13)
            .build()
    )

    private fun getRecognizer(): com.google.mlkit.vision.text.TextRecognizer {
        return textRecognizer ?: TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).also {
            textRecognizer = it
        }
    }
    private val cameraExecutor = Executors.newSingleThreadExecutor()



    private var searchJob: Job? = null

    fun onManualQueryChange(query: String) {
        _uiState.update { it.copy(manualInputQuery = query) }
        
        searchJob?.cancel()
        if (query.isBlank()) {
            _uiState.update { it.copy(suggestions = emptyList()) }
            return
        }

        searchJob = viewModelScope.launch {
            delay(500) // Debounce: asteapta 500ms sa termine utilizatorul de scris
            try {
                // Fetch books from Google API
                val response = RetrofitInstance.googleApi.searchBooks(query = query)
                val bookItems = response.items ?: emptyList()

                val apiSuggestions = bookItems.mapNotNull { item ->
                    val info = item.volumeInfo ?: return@mapNotNull null
                    val title = info.title ?: return@mapNotNull null
                    val author = info.authors?.joinToString(", ") ?: "Autor necunoscut"
                    val desc = info.description ?: "Fără descriere disponibilă."
                    
                    DigitalBookSuggestion(
                        title = title,
                        author = author,
                        defaultDescription = desc
                    )
                }

                _uiState.update {
                    it.copy(suggestions = apiSuggestions)
                }
            } catch (e: Exception) {
                // In caz de eroare (ex: fara internet), ramane lista goala sau se pastreaza cele existente
                e.printStackTrace()
            }
        }
    }

    fun selectSuggestion(suggestion: DigitalBookSuggestion) {
        _uiState.update {
            it.copy(
                scannedTitle = suggestion.title,
                scannedAuthor = suggestion.author,
                generatedDescription = suggestion.defaultDescription,
                manualInputQuery = suggestion.title,
                suggestions = emptyList(),
                scanSuccessMessage = "Carte selectată cu succes!"
            )
        }
    }

    fun updateScannedTitle(title: String) {
        _uiState.update { it.copy(scannedTitle = title) }
    }

    fun updateScannedAuthor(author: String) {
        _uiState.update { it.copy(scannedAuthor = author) }
    }

    fun captureAndRecognizeText(imageCapture: ImageCapture, context: Context) {
        _uiState.update { it.copy(isProcessing = true, errorMessage = null, scanSuccessMessage = null) }

        val photoFile = File.createTempFile("scan_", ".jpg", context.cacheDir)
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val uri = Uri.fromFile(photoFile)
                    try {
                        val inputImage = InputImage.fromFilePath(context, uri)
                        processInputImage(inputImage)
                    } catch (e: Exception) {
                        _uiState.update {
                            it.copy(
                                isProcessing = false,
                                errorMessage = "Eroare la citirea imaginii: ${e.localizedMessage}"
                            )
                        }
                    }
                }

                override fun onError(exc: ImageCaptureException) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            errorMessage = "Eroare la fotografiere: ${exc.localizedMessage}"
                        )
                    }
                }
            }
        )
    }

    fun processImageProxy(imageProxy: ImageProxy) {
        @Suppress("UnsafeOptInUsageError")
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            processInputImage(image) {
                imageProxy.close()
            }
        } else {
            imageProxy.close()
        }
    }

    private fun processInputImage(inputImage: InputImage, onComplete: (() -> Unit)? = null) {
        barcodeScanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                val isbnBarcode = barcodes.firstOrNull { it.format == Barcode.FORMAT_EAN_13 }
                if (isbnBarcode != null && isbnBarcode.rawValue != null) {
                    val isbn = isbnBarcode.rawValue!!
                    fetchBookByIsbn(isbn, onComplete)
                } else {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            errorMessage = "Nu s-a putut detecta niciun cod de bare ISBN pe carte. Asigură-te că focalizezi codul de pe spatele cărții."
                        )
                    }
                    onComplete?.invoke()
                }
            }
            .addOnFailureListener { e ->
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        errorMessage = "Eroare la scanarea codului de bare: ${e.localizedMessage}"
                    )
                }
                onComplete?.invoke()
            }
    }

    private fun fetchBookByIsbn(isbn: String, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.googleApi.searchBooksByIsbn(query = "isbn:$isbn")
                val bestMatch = response.items?.firstOrNull()?.volumeInfo
                
                if (bestMatch != null && !bestMatch.title.isNullOrBlank()) {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            rawScannedText = "ISBN Scanat: $isbn",
                            scannedTitle = bestMatch.title,
                            scannedAuthor = bestMatch.authors?.joinToString(", ") ?: "Autor necunoscut",
                            generatedDescription = "Carte identificată 100% corect prin Codul de Bare (ISBN)!",
                            scanSuccessMessage = "Cod de bare ISBN recunoscut perfect!"
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isProcessing = false,
                            errorMessage = "Am citit codul de bare ($isbn), dar cartea nu există în baza de date Google."
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        errorMessage = "Eroare de conexiune la verificarea codului de bare."
                    )
                }
            }
            onComplete?.invoke()
        }
    }

    private fun parseTitleAndAuthor(blocks: List<com.google.mlkit.vision.text.Text.TextBlock>): Pair<String, String> {
        if (blocks.isEmpty()) return Pair("", "")

        // Adunam toate liniile impreuna cu inaltimea lor (Bounding Box Height) pentru a aproxima marimea fontului
        val allLinesWithHeight = blocks.flatMap { block ->
            block.lines.mapNotNull { line ->
                val text = line.text.trim()
                if (text.length > 2) { // Ignoram caracterele razlete
                    val height = line.boundingBox?.let { it.bottom - it.top } ?: 0
                    Pair(text, height)
                } else null
            }
        }.sortedByDescending { it.second } // Le sortam descrescator dupa marime (Titlul e de obicei cel mai mare)

        if (allLinesWithHeight.isEmpty()) return Pair("", "")

        var author = ""
        var title = ""

        // Curatam si filtram liniile care sunt in mod clar doar slogane de marketing pe coperta
        val spamKeywords = listOf("bestseller", "times", "new york", "introduction", "edition", "translated", "award", "winner", "revised", "with a new", "sunday", "best-selling", "written by", "illustrated by")
        
        val validLines = allLinesWithHeight.filter { (text, _) ->
            !spamKeywords.any { text.lowercase().contains(it) }
        }.map { it.first }

        if (validLines.isEmpty()) {
            return Pair(allLinesWithHeight.first().first, "")
        }

        // 1. Titlul are de obicei fontul cel mai mare (primul din validLines pentru ca le-am sortat descrescator)
        title = validLines.first()

        // 2. Cautam autorul in restul liniilor
        val remainingLines = validLines.drop(1)
        
        // Cautam un semnalizator clar "de", "by", "autor"
        val authorLine = remainingLines.firstOrNull { 
            it.lowercase().startsWith("de ") || 
            it.lowercase().startsWith("by ") || 
            it.lowercase().startsWith("autor: ") 
        }

        if (authorLine != null) {
            author = authorLine.replace(Regex("^(de|by|autor:)\\s*", RegexOption.IGNORE_CASE), "").trim()
        } else {
            // Heuristica: Numele de autori sunt de obicei 2 cuvinte cu litera mare, ex: "Jermaine Jackson" sau "Stephen King"
            // Sau sunt scrise cu MAJUSCULE "FREDRIK BACKMAN"
            val potentialAuthor = remainingLines.firstOrNull { line ->
                val words = line.split(" ")
                words.size in 2..3 && (words.all { it.firstOrNull()?.isUpperCase() == true } || line.all { it.isUpperCase() || it.isWhitespace() })
            }
            if (potentialAuthor != null) {
                author = potentialAuthor
            } else if (remainingLines.isNotEmpty()) {
                // Ca fallback absolut, luam a doua cea mai mare linie
                author = remainingLines.first()
            }
        }

        return Pair(title, author)
    }

    override fun onCleared() {
        super.onCleared()
        textRecognizer?.close()
        barcodeScanner.close()
        cameraExecutor.shutdown()
    }
}
