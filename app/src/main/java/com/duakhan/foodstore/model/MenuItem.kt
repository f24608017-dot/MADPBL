package com.duakhan.foodstore.model

import androidx.annotation.DrawableRes
import java.io.Serializable

/**
 * Represents a menu item offered by MAD Foods.
 */
data class MenuItem(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val pricePkr: Int,
    val badge: String? = null,
    @param:DrawableRes val imageResId: Int,
) : Serializable
