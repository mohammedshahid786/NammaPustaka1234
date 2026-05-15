package com.example.nammapustaka

import android.app.Application
import com.example.nammapustaka.data.AppDatabase
import com.example.nammapustaka.data.LibraryRepository

class NammaPustakaApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { LibraryRepository(database.bookDao(), database.transactionDao(), database.studentDao()) }
}
