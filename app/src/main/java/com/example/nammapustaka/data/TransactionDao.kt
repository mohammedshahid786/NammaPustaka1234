package com.example.nammapustaka.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE bookId = :bookId AND isReturned = 0 LIMIT 1")
    suspend fun getActiveTransactionForBook(bookId: Int): Transaction?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)

    @Update
    suspend fun updateTransaction(transaction: Transaction)

    @Query("""
        SELECT studentName, 
               SUM(pages) as totalPages, 
               MAX(borrowDate) as lastBorrowDate, 
               (SELECT deadlineDate FROM transactions t2 WHERE t2.studentName = transactions.studentName ORDER BY borrowDate DESC LIMIT 1) as lastDeadlineDate,
               (SELECT returnDate FROM transactions t5 WHERE t5.studentName = transactions.studentName ORDER BY borrowDate DESC LIMIT 1) as lastReturnDate,
               (SELECT title FROM books JOIN transactions t3 ON books.id = t3.bookId WHERE t3.studentName = transactions.studentName ORDER BY t3.borrowDate DESC LIMIT 1) as lastBookTitle,
               (SELECT id FROM transactions t4 WHERE t4.studentName = transactions.studentName ORDER BY borrowDate DESC LIMIT 1) as lastTransactionId
        FROM transactions 
        JOIN books ON transactions.bookId = books.id 
        GROUP BY studentName 
        ORDER BY totalPages DESC
    """)
    fun getLeaderboard(): Flow<List<StudentStats>>

    @Query("UPDATE transactions SET borrowDate = :borrowDate, deadlineDate = :deadlineDate, returnDate = :returnDate, isReturned = :isReturned WHERE id = :id")
    suspend fun updateTransactionDates(id: Int, borrowDate: Long, deadlineDate: Long, returnDate: Long?, isReturned: Boolean)
    
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Int): Transaction?
}

data class StudentStats(
    val studentName: String,
    val totalPages: Int,
    val lastBorrowDate: Long?,
    val lastDeadlineDate: Long?,
    val lastReturnDate: Long?,
    val lastBookTitle: String?,
    val lastTransactionId: Int?
)
