package com.example.appmanajemeninventaris.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.appmanajemeninventaris.data.Product
import com.example.appmanajemeninventaris.databinding.ItemProductBinding
import java.text.NumberFormat
import java.util.Locale

class ProductAdapter(
    private val isAdmin: Boolean,
    private val onEdit: (Product) -> Unit,
    private val onDelete: (Product) -> Unit
) : ListAdapter<Product, ProductAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProductViewHolder(private val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product) {
            binding.tvItemName.text = product.name
            binding.tvItemSku.text = "SKU: ${product.sku}"
            binding.tvItemCategory.text = "Kategori: ${product.category}"
            binding.tvItemStock.text = "Stok: ${product.stock}"
            
            val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
            binding.tvItemPrice.text = formatter.format(product.price)

            if (isAdmin) {
                binding.llAdminActions.visibility = View.VISIBLE
                binding.btnEdit.setOnClickListener { onEdit(product) }
                binding.btnDelete.setOnClickListener { onDelete(product) }
            } else {
                binding.llAdminActions.visibility = View.GONE
            }
        }
    }

    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }
}
