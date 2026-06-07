package com.example.appmanajemeninventaris.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.appmanajemeninventaris.data.Product
import com.example.appmanajemeninventaris.data.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class ProductViewModel(private val repository: ProductRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    
    val products = _searchQuery.flatMapLatest { query ->
        if (query.isEmpty()) {
            repository.allProducts
        } else {
            repository.searchProducts(query)
        }
    }.asLiveData()

    val productCount = repository.productCount.asLiveData()
    val totalAssetValue = repository.totalAssetValue.asLiveData()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun insert(product: Product) = viewModelScope.launch {
        repository.insert(product)
    }

    fun update(product: Product) = viewModelScope.launch {
        repository.update(product)
    }

    fun delete(product: Product) = viewModelScope.launch {
        repository.delete(product)
    }
}
