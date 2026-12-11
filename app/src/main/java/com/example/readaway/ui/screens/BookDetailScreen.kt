package com.example.readaway.ui.screens

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.automirrored.rounded.StarHalf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readaway.ui.components.AutoSizeText
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.readaway.R
import com.example.readaway.ReadAwayApplication
import com.example.readaway.data.model.Book
import com.example.readaway.data.model.BookStatus
import com.example.readaway.data.model.Quote
import com.example.readaway.ui.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    bookId: Long,
    onBackClick: () -> Unit = {},
    onEditBookClick: (Long) -> Unit = {},
    viewModel: BookDetailViewModel = viewModel(
        factory = ViewModelFactory(
            (LocalContext.current.applicationContext as ReadAwayApplication).repository
        )
    )
) {
    LaunchedEffect(bookId) {
        viewModel.loadBook(bookId)
    }

    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isBookDeleted) {
        if (uiState.isBookDeleted) {
            onBackClick()
        }
    }

    LaunchedEffect(uiState.showReviewSavedMessage) {
        if (uiState.showReviewSavedMessage) {
            snackbarHostState.showSnackbar("Recenzia a fost salvată cu succes!")
            viewModel.hideReviewSavedMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Detalii Carte", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Înapoi"
                        )
                    }
                },
                actions = {
                    uiState.book?.let { book ->
                        IconButton(onClick = { onEditBookClick(book.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Editează cartea"
                            )
                        }
                        IconButton(onClick = { viewModel.setShowDeleteDialog(true) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Șterge cartea",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Se încarcă detaliile cărții...")
            }
        } else if (uiState.book == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Cartea nu a fost găsită.")
            }
        } else {
            val book = uiState.book!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Book Header (Cover, Title, Author, Status)
                BookHeaderSection(
                    book = book,
                    onStatusChange = { newStatus -> viewModel.updateStatus(newStatus) }
                )

                // Reading Progress Section
                ReadingProgressSection(
                    book = book,
                    onUpdateProgress = { newPage -> viewModel.updatePageProgress(newPage) },
                    onOpenDialog = { viewModel.setShowUpdatePageDialog(true) }
                )

                // Book Description Section
                if (book.description.isNotBlank()) {
                    BookDescriptionSection(description = book.description)
                }

                // Rating & Review Editor
                RatingAndReviewSection(
                    rating = uiState.ratingValue,
                    review = uiState.reviewText,
                    onRatingChange = { viewModel.onRatingChange(it) },
                    onReviewChange = { viewModel.onReviewChange(it) },
                    onSaveReview = { viewModel.saveReviewAndRating() }
                )

                // Quotes & Notes Section
                QuotesAndNotesSection(
                    quotes = uiState.quotes,
                    onAddQuoteClick = { viewModel.setShowAddQuoteDialog(true) },
                    onDeleteQuote = { quote -> viewModel.deleteQuote(quote) }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Dialogs
    if (uiState.showDeleteDialog && uiState.book != null) {
        AlertDialog(
            onDismissRequest = { viewModel.setShowDeleteDialog(false) },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Șterge cartea") },
            text = {
                Text("Ești sigur că dorești să ștergi cartea „${uiState.book?.title}”? Toate citatele și notițele asociate vor fi șterse definitiv.")
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.deleteBook() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Șterge")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setShowDeleteDialog(false) }) {
                    Text("Anulează")
                }
            }
        )
    }

    if (uiState.showUpdatePageDialog && uiState.book != null) {
        QuickUpdatePageDialog(
            book = uiState.book!!,
            onDismiss = { viewModel.setShowUpdatePageDialog(false) },
            onConfirm = { newPage ->
                viewModel.updatePageProgress(newPage)
                viewModel.setShowUpdatePageDialog(false)
            }
        )
    }

    if (uiState.showAddQuoteDialog && uiState.book != null) {
        AddQuoteDialog(
            onDismiss = { viewModel.setShowAddQuoteDialog(false) },
            onConfirm = { quoteText, pageNum, noteText ->
                viewModel.addQuote(quoteText, pageNum, noteText)
            }
        )
    }
}

@Composable
fun BookHeaderSection(
    book: Book,
    onStatusChange: (BookStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Large Cover Image
            Box(
                modifier = Modifier
                    .width(110.dp)
                    .height(155.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (!book.coverUri.isNullOrEmpty()) {
                    AsyncImage(
                        model = book.coverUri,
                        contentDescription = book.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        error = painterResource(id = R.drawable.placeholder),
                        placeholder = painterResource(id = R.drawable.placeholder)
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                AutoSizeText(
                    text = book.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                AutoSizeText(
                    text = book.author,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Rating preview
                if (book.rating > 0f) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "%.1f".format(book.rating),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Status Switcher Chips
                Text(
                    text = "Stare citire:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    BookStatus.entries.forEach { status ->
                        val selected = book.status == status
                        val label = when (status) {
                            BookStatus.WANT_TO_READ -> "De citit"
                            BookStatus.READING -> "În curs"
                            BookStatus.COMPLETED -> "Finalizată"
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { onStatusChange(status) },
                            label = {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = when (status) {
                                    BookStatus.COMPLETED -> Color(0xFFE8F5E9)
                                    BookStatus.READING -> MaterialTheme.colorScheme.primaryContainer
                                    BookStatus.WANT_TO_READ -> MaterialTheme.colorScheme.secondaryContainer
                                },
                                selectedLabelColor = when (status) {
                                    BookStatus.COMPLETED -> Color(0xFF1B5E20)
                                    BookStatus.READING -> MaterialTheme.colorScheme.onPrimaryContainer
                                    BookStatus.WANT_TO_READ -> MaterialTheme.colorScheme.onSecondaryContainer
                                }
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReadingProgressSection(
    book: Book,
    onUpdateProgress: (Int) -> Unit,
    onOpenDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasPages = book.totalPages > 0
    val progressFraction = if (hasPages) {
        (book.currentPage.toFloat() / book.totalPages.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val percentage = (progressFraction * 100).toInt()
    val isCompleted = hasPages && book.currentPage >= book.totalPages

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Progres Citire",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (hasPages) {
                    Text(
                        text = "$percentage%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (hasPages) {
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = if (isCompleted) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            } else {
                Text(
                    text = "Număr de pagini necunoscut.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hasPages) {
                    Text(
                        text = "Pagina ${book.currentPage} din ${book.totalPages}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "Pagina curentă: ${book.currentPage}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                TextButton(onClick = onOpenDialog) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (hasPages) "Setează pagina" else "Actualizează progres")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Fast increment / decrement control buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onUpdateProgress((book.currentPage - 10).coerceAtLeast(0)) },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("-10") }

                OutlinedButton(
                    onClick = { onUpdateProgress((book.currentPage - 1).coerceAtLeast(0)) },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("-1") }

                Button(
                    onClick = { 
                        val next = book.currentPage + 1
                        onUpdateProgress(if (hasPages) next.coerceAtMost(book.totalPages) else next) 
                    },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("+1") }

                Button(
                    onClick = { 
                        val next = book.currentPage + 10
                        onUpdateProgress(if (hasPages) next.coerceAtMost(book.totalPages) else next) 
                    },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("+10") }
            }

            // Completed Celebration Banner
            if (isCompleted) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F5E9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "🎉 Felicitări! Ai finalizat această carte!",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1B5E20)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookDescriptionSection(
    description: String,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Descriere",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
fun RatingAndReviewSection(
    rating: Float,
    review: String,
    onRatingChange: (Float) -> Unit,
    onReviewChange: (String) -> Unit,
    onSaveReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Evaluare & Recenzie Personală",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Star Rating Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                (1..5).forEach { starIndex ->
                    val starRating = starIndex.toFloat()
                    val icon = when {
                        rating >= starRating -> Icons.Rounded.Star
                        rating >= starRating - 0.5f -> Icons.AutoMirrored.Rounded.StarHalf
                        else -> Icons.Rounded.StarBorder
                    }
                    IconButton(
                        onClick = { onRatingChange(starRating) }
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = "Nota $starIndex",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = review,
                onValueChange = onReviewChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Recenzia ta personală...") },
                placeholder = { Text("Scrie gândurile tale despre această carte...") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onSaveReview,
                modifier = Modifier.align(Alignment.End),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Salvează Recenzia")
            }
        }
    }
}

@Composable
fun QuotesAndNotesSection(
    quotes: List<Quote>,
    onAddQuoteClick: () -> Unit,
    onDeleteQuote: (Quote) -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.FormatQuote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Citate & Notițe (${quotes.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(onClick = onAddQuoteClick) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Adaugă citat")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (quotes.isEmpty()) {
                Text(
                    text = "Nu ai salvat încă niciun citat pentru această carte.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontStyle = FontStyle.Italic,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    quotes.forEach { quote ->
                        QuoteItemCard(
                            quote = quote,
                            onDelete = { onDeleteQuote(quote) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuoteItemCard(
    quote: Quote,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val formattedDate = remember(quote.timestamp) { dateFormat.format(Date(quote.timestamp)) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FormatQuote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "„${quote.quoteText}”",
                        style = MaterialTheme.typography.bodyMedium,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Medium
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Șterge citat",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (!quote.noteText.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Notă: ${quote.noteText}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (quote.pageNumber != null) {
                    Text(
                        text = "Pagina ${quote.pageNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
fun AddQuoteDialog(
    onDismiss: () -> Unit,
    onConfirm: (quoteText: String, pageNumber: Int?, noteText: String?) -> Unit
) {
    var quoteText by remember { mutableStateOf("") }
    var pageInput by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adaugă un citat nou") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = quoteText,
                    onValueChange = {
                        quoteText = it
                        showError = false
                    },
                    label = { Text("Textul citatului *") },
                    placeholder = { Text("Introduceți citatul...") },
                    minLines = 3,
                    maxLines = 5,
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("Citatul nu poate fi gol", color = MaterialTheme.colorScheme.error) }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { if (it.all { char -> char.isDigit() }) pageInput = it },
                    label = { Text("Număr pagină (opțional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Notă personală (opțională)") },
                    placeholder = { Text("Ce părere ai despre acest citat?") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (quoteText.isBlank()) {
                        showError = true
                    } else {
                        val pageNum = pageInput.toIntOrNull()
                        onConfirm(quoteText, pageNum, noteText)
                    }
                }
            ) {
                Text("Adaugă")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anulează")
            }
        }
    )
}
