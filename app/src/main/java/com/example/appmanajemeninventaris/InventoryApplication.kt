package com.example.appmanajemeninventaris

import android.app.Application
import com.example.appmanajemeninventaris.data.AppDatabase
import com.example.appmanajemeninventaris.data.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class InventoryApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob())
    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    val repository by lazy { ProductRepository(database.productDao()) }
}
