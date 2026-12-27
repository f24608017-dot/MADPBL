package com.duakhan.foodstore.model

import java.io.Serializable

/**
 * Represents a line item in the user's active shopping cart.
 */
data class CartItem(
    val menuItem: MenuItem,
    val quantity: Int,
    val totalPrice: Int = menuItem.pricePkr * quantity
) : Serializable
