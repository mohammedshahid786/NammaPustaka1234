package com.example.nammapustaka.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nammapustaka.data.StudentStats
import com.example.nammapustaka.ui.LibraryViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreen(viewModel: LibraryViewModel) {
    val stats by viewModel.leaderboard.collectAsState(initial = emptyList())
    var showAddStudentDialog by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<StudentStats?>(null) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Reading Leaderboard") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddStudentDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Student")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            if (stats.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No activity yet. Students will appear here after borrowing books!")
                }
            } else {
                LazyColumn {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Rank", fontWeight = FontWeight.Bold)
                            Text("Student & Book Info", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(start = 16.dp))
                            Text("Pages", fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider()
                    }
                    itemsIndexed(stats) { index, stat ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("#${index + 1}", style = MaterialTheme.typography.bodyLarge)
                            
                            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                                Text(stat.studentName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                
                                stat.lastBookTitle?.let { title ->
                                    Text(
                                        text = "Book: $title",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        stat.lastBorrowDate?.let { borrowDate ->
                                            Text(
                                                text = "Borrowed: ${dateFormat.format(Date(borrowDate))}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.Gray
                                            )
                                        }
                                        
                                        stat.lastDeadlineDate?.let { deadline ->
                                            Text(
                                                text = "Due: ${dateFormat.format(Date(deadline))}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (System.currentTimeMillis() > deadline && stat.lastReturnDate == null) Color.Red else Color.Gray,
                                                fontWeight = if (System.currentTimeMillis() > deadline && stat.lastReturnDate == null) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }

                                        stat.lastReturnDate?.let { returnDate ->
                                            Text(
                                                text = "Returned: ${dateFormat.format(Date(returnDate))}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF4CAF50)
                                            )
                                        }
                                    }
                                    
                                    if (stat.lastTransactionId != null) {
                                        IconButton(onClick = { editingTransaction = stat }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit Dates", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            
                            Text("${stat.totalPages}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 4.dp))
                    }
                }
            }
        }

        if (showAddStudentDialog) {
            AddStudentDialog(
                onDismiss = { showAddStudentDialog = false },
                onConfirm = { name, grade ->
                    viewModel.addStudent(name, grade)
                    showAddStudentDialog = false
                }
            )
        }

        editingTransaction?.let { stat ->
            EditDatesDialog(
                stat = stat,
                onDismiss = { editingTransaction = null },
                onConfirm = { borrow, deadline, returned ->
                    stat.lastTransactionId?.let { id ->
                        viewModel.updateTransactionDates(id, borrow, deadline, returned)
                    }
                    editingTransaction = null
                }
            )
        }
    }
}

@Composable
fun EditDatesDialog(
    stat: StudentStats,
    onDismiss: () -> Unit,
    onConfirm: (Long, Long, Long?) -> Unit
) {
    var borrowStr by remember { mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(stat.lastBorrowDate ?: System.currentTimeMillis()))) }
    var deadlineStr by remember { mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(stat.lastDeadlineDate ?: System.currentTimeMillis()))) }
    var returnStr by remember { mutableStateOf(stat.lastReturnDate?.let { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(it)) } ?: "") }

    val parser = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Dates for ${stat.studentName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Book: ${stat.lastBookTitle}", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(value = borrowStr, onValueChange = { borrowStr = it }, label = { Text("Borrow Date (dd/mm/yyyy)") })
                OutlinedTextField(value = deadlineStr, onValueChange = { deadlineStr = it }, label = { Text("Due Date (dd/mm/yyyy)") })
                OutlinedTextField(value = returnStr, onValueChange = { returnStr = it }, label = { Text("Return Date (dd/mm/yyyy) - Optional") })
                Text("Format: DD/MM/YYYY", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        },
        confirmButton = {
            Button(onClick = {
                try {
                    val bDate = parser.parse(borrowStr)?.time ?: System.currentTimeMillis()
                    val dDate = parser.parse(deadlineStr)?.time ?: System.currentTimeMillis()
                    val rDate = if (returnStr.isNotBlank()) parser.parse(returnStr)?.time else null
                    onConfirm(bDate, dDate, rDate)
                } catch (e: Exception) {
                }
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddStudentDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Student") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Student Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = grade,
                    onValueChange = { grade = it },
                    label = { Text("Grade/Class") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onConfirm(name, grade) }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
