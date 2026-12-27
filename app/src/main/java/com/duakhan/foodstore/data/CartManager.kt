package com.duakhan.foodstore.data

import com.duakhan.foodstore.model.CartItem
import com.duakhan.foodstore.model.MenuItem
import com.duakhan.foodstore.model.OrderSummary

/**
 * In-memory singleton managing active cart items, totals, and mock order creation.
 */
object CartManager {

    const val DELIVERY_FEE_PKR = 200

    private val entries = linkedMapOf<String, CartItem>()
    private var nextOrderNumber = 1042

    fun addItem(menuItem: MenuItem) {
        val existing = entries[menuItem.id]
        val newQuantity = (existing?.quantity ?: 0) + 1
        entries[menuItem.id] = CartItem(
            menuItem = menuItem,
            quantity = newQuantity,
            totalPrice = menuItem.pricePkr * newQuantity
        )
    }

    fun incrementItem(itemId: String) {
        val existing = entries[itemId] ?: return
        val newQuantity = existing.quantity + 1
        entries[itemId] = existing.copy(
            quantity = newQuantity,
            totalPrice = existing.menuItem.pricePkr * newQuantity
        )
    }

    fun decrementItem(itemId: String) {
        val existing = entries[itemId] ?: return
        if (existing.quantity <= 1) {
            entries.remove(itemId)
            return
        }
        val newQuantity = existing.quantity - 1
        entries[itemId] = existing.copy(
            quantity = newQuantity,
            totalPrice = existing.menuItem.pricePkr * newQuantity
        )
    }

    fun removeItem(itemId: String) {
        entries.remove(itemId)
    }

    fun getQuantity(itemId: String): Int = entries[itemId]?.quantity ?: 0

    fun getItems(): List<CartItem> = entries.values.toList()

    fun getTotalItemCount(): Int = entries.values.sumOf { it.quantity }

    fun getSubtotal(): Int = entries.values.sumOf { it.totalPrice }

    fun getDeliveryFee(): Int = if (entries.isEmpty()) 0 else DELIVERY_FEE_PKR

    fun getTotal(): Int = getSubtotal() + getDeliveryFee()

    /**
     * Snapshots the current cart into an [OrderSummary] and clears the cart.
     */
    fun placeOrder(): OrderSummary {
        val snapshot = getItems()
        val subtotal = getSubtotal()
        val deliveryFee = getDeliveryFee()
        val total = subtotal + deliveryFee
        val orderId = "#MAD-${nextOrderNumber++}"
        clear()
        return OrderSummary(
            orderId = orderId,
            items = snapshot,
            subtotal = subtotal,
            deliveryFee = deliveryFee,
            total = total,
            statusStep = 0,
            estimatedMinutes = "25–30 mins",
            distanceKm = 2.4
        )
    }

    fun clear() {
        entries.clear()
    }
}
