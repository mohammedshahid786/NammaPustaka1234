package com.example.nammapustaka.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.nammapustaka.data.Book
import com.example.nammapustaka.data.Transaction
import com.example.nammapustaka.ui.LibraryViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookCatalogScreen(
    viewModel: LibraryViewModel,
    onBookClick: (Int) -> Unit
) {
    val books by viewModel.books.collectAsState(initial = emptyList())
    val searchQuery by viewModel.searchQuery.collectAsState()
    val studentName by viewModel.currentStudentName.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Namma-Pustaka") },
                actions = {
                    TextField(
                        value = searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        placeholder = { Text("Search...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.width(180.dp).padding(end = 8.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Book")
            }
        }
    ) { padding ->
        if (books.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No books found. Tap + to add one!")
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = padding,
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(books) { book ->
                    BookItem(
                        book = book, 
                        onClick = { onBookClick(book.id) },
                        onReturnClick = { viewModel.returnBook(book.id) },
                        onBorrowClick = { viewModel.borrowBook(book.id, studentName) },
                        canBorrow = studentName != "Select Student",
                        viewModel = viewModel
                    )
                }
            }
        }

        if (showAddDialog) {
            AddBookDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { title, author, category, summary, pages ->
                    viewModel.addBook(
                        Book(
                            title = title,
                            author = author,
                            category = category,
                            summary = summary,
                            pages = pages,
                            imageUrl = "https://picsum.photos/seed/${title.hashCode()}/200/300"
                        )
                    )
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun AddBookDialog(onDismiss: () -> Unit, onConfirm: (String, String, String, String, Int) -> Unit) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var pages by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Book") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author") })
                OutlinedTextField(
                    value = pages, 
                    onValueChange = { pages = it }, 
                    label = { Text("Pages") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") })
            }
        },
        confirmButton = {
            Button(onClick = { 
                if (title.isNotBlank() && author.isNotBlank()) {
                    onConfirm(
                        title, 
                        author, 
                        category.ifBlank { "General" }, 
                        summary.ifBlank { "No summary" },
                        pages.toIntOrNull() ?: 0
                    )
                }
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun BookItem(
    book: Book, 
    onClick: () -> Unit, 
    onReturnClick: () -> Unit,
    onBorrowClick: () -> Unit,
    canBorrow: Boolean,
    viewModel: LibraryViewModel
) {
    val transaction by produceState<Transaction?>(initialValue = null, book.id, book.isBorrowed) {
        value = if (book.isBorrowed) viewModel.getActiveTransaction(book.id) else null
    }

    val dateFormat = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(if (book.isBorrowed) 360.dp else 310.dp)
            .padding(4.dp)
    ) {
        Column {
            Box {
                AsyncImage(
                    model = book.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentScale = ContentScale.Crop
                )
                if (book.isBorrowed) {
                    Surface(
                        color = Color.Red.copy(alpha = 0.7f),
                        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = "Borrowed",
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 4.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1
                )
                Text(
                    text = "${book.pages} Pages",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
                
                if (book.isBorrowed) {
                    transaction?.let {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "By: ${it.studentName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "On: ${dateFormat.format(Date(it.borrowDate))}",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = "Due: ${dateFormat.format(Date(it.deadlineDate))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (System.currentTimeMillis() > it.deadlineDate) Color.Red else Color.Unspecified,
                            fontWeight = if (System.currentTimeMillis() > it.deadlineDate) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    Button(
                        onClick = onReturnClick,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Return", style = MaterialTheme.typography.labelSmall)
                    }
                } else {
                    Button(
                        onClick = onBorrowClick,
                        enabled = canBorrow,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        val label = if (canBorrow) "Borrow" else "Select Student"
                        Text(label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
