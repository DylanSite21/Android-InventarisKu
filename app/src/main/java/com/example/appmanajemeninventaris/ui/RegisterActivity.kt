package com.example.appmanajemeninventaris.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.appmanajemeninventaris.InventoryApplication
import com.example.appmanajemeninventaris.databinding.ActivityRegisterBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels {
        ViewModelFactory(userDao = (application as InventoryApplication).database.userDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            val username = binding.etRegUsername.text.toString()
            val password = binding.etRegPassword.text.toString()

            if (username.isNotEmpty() && password.isNotEmpty()) {
                viewModel.register(username, password)
            } else {
                Toast.makeText(this, "Harap isi semua field", Toast.LENGTH_SHORT).show()
            }
        }

        binding.tvBackToLogin.setOnClickListener {
            finish()
        }

        lifecycleScope.launch {
            viewModel.registerStatus.collectLatest { result ->
                when (result) {
                    is AuthViewModel.AuthResult.Success -> {
                        Toast.makeText(this@RegisterActivity, "Registrasi Berhasil! Silakan Login.", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    is AuthViewModel.AuthResult.Error -> {
                        Toast.makeText(this@RegisterActivity, result.message, Toast.LENGTH_SHORT).show()
                        viewModel.resetStatus()
                    }
                    null -> {}
                }
            }
        }
    }
}
