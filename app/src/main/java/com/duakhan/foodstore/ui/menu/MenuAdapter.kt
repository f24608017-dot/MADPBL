package com.duakhan.foodstore.ui.menu

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.duakhan.foodstore.R
import com.duakhan.foodstore.data.CartManager
import com.duakhan.foodstore.model.MenuItem
import com.google.android.material.button.MaterialButton

/**
 * Displays MAD Foods menu cards with food photography, badges, and inline quantity controls.
 */
class MenuAdapter(
    private val onAddClick: (MenuItem) -> Unit,
    private val onIncrementClick: (MenuItem) -> Unit,
    private val onDecrementClick: (MenuItem) -> Unit,
) : ListAdapter<MenuItem, MenuAdapter.MenuViewHolder>(MenuDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_menu, parent, false)
        return MenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MenuViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivItemImage: ImageView = itemView.findViewById(R.id.ivItemImage)
        private val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        private val tvItemBadge: TextView = itemView.findViewById(R.id.tvItemBadge)
        private val tvItemDescription: TextView = itemView.findViewById(R.id.tvItemDescription)
        private val tvItemPrice: TextView = itemView.findViewById(R.id.tvItemPrice)
        private val btnAdd: MaterialButton = itemView.findViewById(R.id.btnAdd)
        private val layoutStepper: LinearLayout = itemView.findViewById(R.id.layoutStepper)
        private val btnDecrement: ImageButton = itemView.findViewById(R.id.btnDecrement)
        private val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        private val btnIncrement: ImageButton = itemView.findViewById(R.id.btnIncrement)

        fun bind(item: MenuItem) {
            val context = itemView.context
            ivItemImage.setImageResource(item.imageResId)
            ivItemImage.contentDescription = context.getString(R.string.store_cd_food_photo, item.name)
            tvItemName.text = item.name
            tvItemDescription.text = item.description
            tvItemPrice.text = context.getString(R.string.store_price_pkr, item.pricePkr)

            if (item.badge != null) {
                tvItemBadge.visibility = View.VISIBLE
                tvItemBadge.text = item.badge
                val isSpicy = item.badge.equals("Spicy", ignoreCase = true)
                val bgColor = ContextCompat.getColor(
                    context,
                    if (isSpicy) R.color.store_badge_spicy_bg else R.color.store_accent_amber,
                )
                val textColor = ContextCompat.getColor(
                    context,
                    if (isSpicy) R.color.store_badge_spicy_text else R.color.store_text_on_amber,
                )
                tvItemBadge.backgroundTintList = ColorStateList.valueOf(bgColor)
                tvItemBadge.setTextColor(textColor)
            } else {
                tvItemBadge.visibility = View.GONE
            }

            val quantity = CartManager.getQuantity(item.id)
            if (quantity > 0) {
                btnAdd.visibility = View.GONE
                layoutStepper.visibility = View.VISIBLE
                tvQuantity.text = quantity.toString()
            } else {
                btnAdd.visibility = View.VISIBLE
                layoutStepper.visibility = View.GONE
            }

            btnAdd.setOnClickListener {
                onAddClick(item)
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) notifyItemChanged(pos)
            }
            btnIncrement.setOnClickListener {
                onIncrementClick(item)
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) notifyItemChanged(pos)
            }
            btnDecrement.setOnClickListener {
                onDecrementClick(item)
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) notifyItemChanged(pos)
            }
        }
    }

    private object MenuDiffCallback : DiffUtil.ItemCallback<MenuItem>() {
        override fun areItemsTheSame(oldItem: MenuItem, newItem: MenuItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: MenuItem, newItem: MenuItem): Boolean {
            return oldItem == newItem
        }
    }
}
