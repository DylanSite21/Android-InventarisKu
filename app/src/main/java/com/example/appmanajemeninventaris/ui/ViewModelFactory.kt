package com.example.appmanajemeninventaris.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.appmanajemeninventaris.data.ProductRepository
import com.example.appmanajemeninventaris.data.UserDao

class ViewModelFactory(
    private val repository: ProductRepository? = null,
    private val userDao: UserDao? = null
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(userDao!!) as T
        }
        if (modelClass.isAssignableFrom(ProductViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductViewModel(repository!!) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
