package com.example.appmanajemeninventaris.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmanajemeninventaris.data.User
import com.example.appmanajemeninventaris.data.UserDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val userDao: UserDao) : ViewModel() {

    private val _loginStatus = MutableStateFlow<AuthResult?>(null)
    val loginStatus = _loginStatus.asStateFlow()

    private val _registerStatus = MutableStateFlow<AuthResult?>(null)
    val registerStatus = _registerStatus.asStateFlow()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            val user = userDao.getUserByUsername(username)
            if (user != null && user.password == password) {
                _loginStatus.value = AuthResult.Success(user)
            } else {
                _loginStatus.value = AuthResult.Error("Username atau password salah")
            }
        }
    }

    fun register(username: String, password: String) {
        viewModelScope.launch {
            val existingUser = userDao.getUserByUsername(username)
            if (existingUser != null) {
                _registerStatus.value = AuthResult.Error("Username sudah digunakan")
            } else {
                val newUser = User(username = username, password = password, role = "USER")
                userDao.insertUser(newUser)
                _registerStatus.value = AuthResult.Success(newUser)
            }
        }
    }

    fun resetStatus() {
        _loginStatus.value = null
        _registerStatus.value = null
    }

    sealed class AuthResult {
        data class Success(val user: User) : AuthResult()
        data class Error(val message: String) : AuthResult()
    }
}
