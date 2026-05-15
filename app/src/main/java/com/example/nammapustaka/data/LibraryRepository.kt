package com.example.nammapustaka.data

import kotlinx.coroutines.flow.Flow

class LibraryRepository(
    private val bookDao: BookDao,
    private val transactionDao: TransactionDao,
    private val studentDao: StudentDao
) {
    val allBooks: Flow<List<Book>> = bookDao.getAllBooks()
    val leaderboard: Flow<List<StudentStats>> = transactionDao.getLeaderboard()
    val allStudents: Flow<List<Student>> = studentDao.getAllStudents()

    fun getBooksByCategory(category: String): Flow<List<Book>> = bookDao.getBooksByCategory(category)
    
    fun searchBooks(query: String): Flow<List<Book>> = bookDao.searchBooks(query)

    suspend fun insertBook(book: Book) = bookDao.insertBook(book)
    
    suspend fun updateBook(book: Book) = bookDao.updateBook(book)

    suspend fun getBookById(id: Int): Book? = bookDao.getBookById(id)

    suspend fun getBookByIsbn(isbn: String): Book? = bookDao.getBookByIsbn(isbn)

    suspend fun insertTransaction(transaction: Transaction) = transactionDao.insertTransaction(transaction)

    suspend fun updateTransaction(transaction: Transaction) = transactionDao.updateTransaction(transaction)

    suspend fun getActiveTransactionForBook(bookId: Int): Transaction? = transactionDao.getActiveTransactionForBook(bookId)

    suspend fun insertStudent(student: Student) = studentDao.insertStudent(student)
    
    suspend fun deleteStudent(student: Student) = studentDao.deleteStudent(student)

    suspend fun updateTransactionDates(id: Int, borrowDate: Long, deadlineDate: Long, returnDate: Long?, isReturned: Boolean) =
        transactionDao.updateTransactionDates(id, borrowDate, deadlineDate, returnDate, isReturned)

    suspend fun getTransactionById(id: Int): Transaction? = transactionDao.getTransactionById(id)
}
