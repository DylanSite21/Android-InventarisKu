package com.example.appmanajemeninventaris

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appmanajemeninventaris.data.Product
import com.example.appmanajemeninventaris.data.SessionManager
import com.example.appmanajemeninventaris.databinding.ActivityMainBinding
import com.example.appmanajemeninventaris.databinding.DialogAddProductBinding
import com.example.appmanajemeninventaris.ui.LoginActivity
import com.example.appmanajemeninventaris.ui.ProductAdapter
import com.example.appmanajemeninventaris.ui.ProductViewModel
import com.example.appmanajemeninventaris.ui.ViewModelFactory
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: ProductAdapter
    private val viewModel: ProductViewModel by viewModels {
        ViewModelFactory(repository = (application as InventoryApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        sessionManager = SessionManager(this)
        val role = sessionManager.getRole() ?: "USER"
        val isAdmin = role == "ADMIN"

        setupUI(isAdmin)
        setupRecyclerView(isAdmin)
        setupObservers(isAdmin)
    }

    private fun setupUI(isAdmin: Boolean) {
        if (!isAdmin) {
            binding.fabAdd.visibility = View.GONE
            binding.llSummary.visibility = View.GONE
        }

        binding.etSearch.doAfterTextChanged { text ->
            viewModel.setSearchQuery(text.toString())
        }

        binding.fabAdd.setOnClickListener {
            showProductDialog(null)
        }
    }

    private fun setupRecyclerView(isAdmin: Boolean) {
        adapter = ProductAdapter(
            isAdmin = isAdmin,
            onEdit = { product -> showProductDialog(product) },
            onDelete = { product -> showDeleteConfirmation(product) }
        )
        binding.rvProducts.layoutManager = LinearLayoutManager(this)
        binding.rvProducts.adapter = adapter
    }

    private fun setupObservers(isAdmin: Boolean) {
        viewModel.products.observe(this) { products ->
            adapter.submitList(products)
        }

        if (isAdmin) {
            viewModel.productCount.observe(this) { count ->
                binding.tvTotalProducts.text = count.toString()
            }

            viewModel.totalAssetValue.observe(this) { total ->
                val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
                binding.tvTotalAssets.text = formatter.format(total ?: 0)
            }
        }
    }

    private fun showProductDialog(product: Product?) {
        val dialogBinding = DialogAddProductBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(this)
        builder.setView(dialogBinding.root)

        if (product != null) {
            dialogBinding.tvDialogTitle.text = "Edit Barang"
            dialogBinding.etSku.setText(product.sku)
            dialogBinding.etName.setText(product.name)
            dialogBinding.etCategory.setText(product.category)
            dialogBinding.etPrice.setText(product.price.toString())
            dialogBinding.etStock.setText(product.stock.toString())
        }

        builder.setPositiveButton("Simpan") { _, _ ->
            val sku = dialogBinding.etSku.text.toString()
            val name = dialogBinding.etName.text.toString()
            val category = dialogBinding.etCategory.text.toString()
            val price = dialogBinding.etPrice.text.toString().toIntOrNull() ?: 0
            val stock = dialogBinding.etStock.text.toString().toIntOrNull() ?: 0

            if (sku.isNotEmpty() && name.isNotEmpty()) {
                if (product == null) {
                    viewModel.insert(Product(sku = sku, name = name, category = category, price = price, stock = stock))
                } else {
                    viewModel.update(product.copy(sku = sku, name = name, category = category, price = price, stock = stock))
                }
            } else {
                Toast.makeText(this, "SKU dan Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Batal", null)
        builder.show()
    }

    private fun showDeleteConfirmation(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Barang")
            .setMessage("Apakah Anda yakin ingin menghapus ${product.name}?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.delete(product)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                sessionManager.clearSession()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
