package com.duakhan.foodstore.ui.cart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.duakhan.foodstore.R
import com.duakhan.foodstore.model.CartItem

/**
 * Displays active cart items with quantity steppers, remove action, and item subtotal.
 */
class CartAdapter(
    private val onIncrementClick: (CartItem) -> Unit,
    private val onDecrementClick: (CartItem) -> Unit,
    private val onRemoveClick: (CartItem) -> Unit
) : ListAdapter<CartItem, CartAdapter.CartViewHolder>(CartDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvCartItemName: TextView = itemView.findViewById(R.id.tvCartItemName)
        private val tvCartItemUnitPrice: TextView = itemView.findViewById(R.id.tvCartItemUnitPrice)
        private val btnRemoveItem: ImageButton = itemView.findViewById(R.id.btnRemoveItem)
        private val btnCartDecrement: ImageButton = itemView.findViewById(R.id.btnCartDecrement)
        private val tvCartQuantity: TextView = itemView.findViewById(R.id.tvCartQuantity)
        private val btnCartIncrement: ImageButton = itemView.findViewById(R.id.btnCartIncrement)
        private val tvCartItemSubtotal: TextView = itemView.findViewById(R.id.tvCartItemSubtotal)

        fun bind(cartItem: CartItem) {
            val context = itemView.context
            tvCartItemName.text = cartItem.menuItem.name
            tvCartItemUnitPrice.text = context.getString(
                R.string.store_unit_price_pkr,
                cartItem.menuItem.pricePkr
            )
            tvCartQuantity.text = cartItem.quantity.toString()
            tvCartItemSubtotal.text = context.getString(
                R.string.store_price_pkr,
                cartItem.totalPrice
            )

            btnCartIncrement.setOnClickListener { onIncrementClick(cartItem) }
            btnCartDecrement.setOnClickListener { onDecrementClick(cartItem) }
            btnRemoveItem.setOnClickListener { onRemoveClick(cartItem) }
        }
    }

    private object CartDiffCallback : DiffUtil.ItemCallback<CartItem>() {
        override fun areItemsTheSame(oldItem: CartItem, newItem: CartItem): Boolean {
            return oldItem.menuItem.id == newItem.menuItem.id
        }

        override fun areContentsTheSame(oldItem: CartItem, newItem: CartItem): Boolean {
            return oldItem == newItem
        }
    }
}
