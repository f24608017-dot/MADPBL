package com.duakhan.foodstore.model

import java.io.Serializable

/**
 * Snapshot of a placed order passed to the confirmation screen.
 */
data class OrderSummary(
    val orderId: String,
    val items: List<CartItem>,
    val subtotal: Int,
    val deliveryFee: Int,
    val total: Int,
    val statusStep: Int = 0,
    val estimatedMinutes: String = "25–30 mins",
    val distanceKm: Double = 2.4
) : Serializable
