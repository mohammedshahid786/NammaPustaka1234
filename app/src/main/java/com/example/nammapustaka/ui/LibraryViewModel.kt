package com.example.nammapustaka.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nammapustaka.data.Book
import com.example.nammapustaka.data.LibraryRepository
import com.example.nammapustaka.data.Student
import com.example.nammapustaka.data.Transaction
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class LibraryViewModel(private val repository: LibraryRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _currentStudentName = MutableStateFlow("Select Student")
    val currentStudentName: StateFlow<String> = _currentStudentName

    @OptIn(ExperimentalCoroutinesApi::class)
    val books = _searchQuery.flatMapLatest { query ->
        if (query.isEmpty()) {
            repository.allBooks
        } else {
            repository.searchBooks(query)
        }
    }

    val leaderboard = repository.leaderboard
    val allStudents = repository.allStudents

    init {
        seedDatabase()
    }

    private fun seedDatabase() {
        viewModelScope.launch {
            val currentBooks = repository.allBooks.first()
            if (currentBooks.isEmpty()) {
                val sampleBooks = listOf(
                    Book(id = 1, title = "The Great Gatsby", author = "F. Scott Fitzgerald", category = "Fiction", summary = "A story of wealth and love in the 1920s.", pages = 180, imageUrl = "https://picsum.photos/seed/gatsby/200/300", isbn = "9780743273565"),
                    Book(id = 2, title = "1984", author = "George Orwell", category = "Dystopian", summary = "A chilling tale of a totalitarian future.", pages = 328, imageUrl = "https://picsum.photos/seed/1984/200/300", isbn = "9780451524935"),
                    Book(id = 3, title = "To Kill a Mockingbird", author = "Harper Lee", category = "Classic", summary = "A classic novel about racial injustice.", pages = 281, imageUrl = "https://picsum.photos/seed/mockingbird/200/300", isbn = "9780060935467"),
                    Book(id = 4, title = "The Hobbit", author = "J.R.R. Tolkien", category = "Fantasy", summary = "An epic adventure in Middle-earth.", pages = 310, imageUrl = "https://picsum.photos/seed/hobbit/200/300", isbn = "9780547928227"),
                    Book(id = 5, title = "Clean Code", author = "Robert C. Martin", category = "Technology", summary = "A handbook of agile software craftsmanship.", pages = 464, imageUrl = "https://picsum.photos/seed/cleancode/200/300", isbn = "9780132350884")
                )
                sampleBooks.forEach { repository.insertBook(it) }
            }

            val currentStudents = repository.allStudents.first()
            if (currentStudents.isEmpty()) {
                val sampleStudents = listOf(
                    Student(name = "Arjun", grade = "10th Grade"),
                    Student(name = "Sneha", grade = "9th Grade"),
                    Student(name = "Rahul", grade = "10th Grade")
                )
                sampleStudents.forEach { repository.insertStudent(it) }
            }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun setStudentName(name: String) {
        _currentStudentName.value = name
    }

    fun addBook(book: Book) {
        viewModelScope.launch {
            repository.insertBook(book)
        }
    }

    fun addStudent(name: String, grade: String) {
        viewModelScope.launch {
            repository.insertStudent(Student(name, grade))
        }
    }

    fun borrowBook(bookId: Int, studentName: String) {
        if (studentName == "Select Student" || studentName.isBlank()) return
        
        viewModelScope.launch {
            val activeTransaction = repository.getActiveTransactionForBook(bookId)
            if (activeTransaction == null) {
                val now = System.currentTimeMillis()
                val fourteenDaysInMillis = 1209600000L
                val transaction = Transaction(
                    bookId = bookId,
                    studentName = studentName,
                    borrowDate = now,
                    deadlineDate = now + fourteenDaysInMillis
                )
                repository.insertTransaction(transaction)
                repository.getBookById(bookId)?.let {
                    repository.updateBook(it.copy(isBorrowed = true))
                }
            }
        }
    }

    fun borrowBookByBarcode(barcode: String, studentName: String) {
        if (studentName == "Select Student" || studentName.isBlank()) return
        viewModelScope.launch {
            val book = repository.getBookByIsbn(barcode) ?: barcode.toIntOrNull()?.let { repository.getBookById(it) }
            if (book != null) {
                borrowBook(book.id, studentName)
            }
        }
    }

    fun returnBook(bookId: Int) {
        viewModelScope.launch {
            val activeTransaction = repository.getActiveTransactionForBook(bookId)
            activeTransaction?.let {
                val updatedTransaction = it.copy(
                    returnDate = System.currentTimeMillis(),
                    isReturned = true
                )
                repository.updateTransaction(updatedTransaction)
                repository.getBookById(bookId)?.let { book ->
                    repository.updateBook(book.copy(isBorrowed = false))
                }
            }
        }
    }

    fun updateTransactionDates(id: Int, borrowDate: Long, deadlineDate: Long, returnDate: Long?) {
        viewModelScope.launch {
            repository.getTransactionById(id)?.let { trans ->
                val isReturnedNow = returnDate != null
                val updatedTrans = trans.copy(
                    borrowDate = borrowDate,
                    deadlineDate = deadlineDate,
                    returnDate = returnDate,
                    isReturned = isReturnedNow
                )
                repository.updateTransaction(updatedTrans)
                
                repository.getBookById(trans.bookId)?.let { book ->
                    val shouldBeBorrowed = !isReturnedNow
                    if (book.isBorrowed != shouldBeBorrowed) {
                        repository.updateBook(book.copy(isBorrowed = shouldBeBorrowed))
                    }
                }
            }
        }
    }

    suspend fun getActiveTransaction(bookId: Int): Transaction? {
        return repository.getActiveTransactionForBook(bookId)
    }
}

class LibraryViewModelFactory(private val repository: LibraryRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LibraryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LibraryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
