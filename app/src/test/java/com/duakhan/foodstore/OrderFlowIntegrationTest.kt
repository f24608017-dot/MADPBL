package com.duakhan.foodstore

import com.duakhan.foodstore.data.CartManager
import com.duakhan.foodstore.data.MenuRepository
import com.duakhan.foodstore.model.OrderSummary
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OrderFlowIntegrationTest {

    @Before
    fun setUp() {
        CartManager.clear()
    }

    @Test
    fun fullMenuToCartToOrderConfirmationFlow_producesAccurateSummaryAndClearsCart() {
        // 1. Browse & filter across all 3 categories on Menu screen
        val burger = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_BURGERS)
            .first { it.name == "Molten Stack" }
        val fries = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_FRIES)
            .first { it.name == "Volcano Loaded Fries" }
        val drink = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_DRINKS)
            .first { it.name == "Midnight Oreo Shake" }
        val removedDrink = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_DRINKS)
            .first { it.name == "Citrus Fizz Cooler" }

        // 2. Add items and adjust quantities on Menu & Cart screens
        CartManager.addItem(burger)
        CartManager.incrementItem(burger.id) // 2 x 850 = 1700
        CartManager.addItem(fries) // 1 x 520 = 520
        CartManager.addItem(drink)
        CartManager.incrementItem(drink.id)
        CartManager.decrementItem(drink.id) // 1 x 450 = 450
        CartManager.addItem(removedDrink)
        CartManager.removeItem(removedDrink.id)

        // Verify live Cart state prior to placing order
        assertEquals(3, CartManager.getItems().size)
        assertEquals(4, CartManager.getTotalItemCount())
        assertEquals(2670, CartManager.getSubtotal())
        assertEquals(200, CartManager.getDeliveryFee())
        assertEquals(2870, CartManager.getTotal())

        // 3. Place Order -> generate OrderSummary & clear Cart
        val summary = CartManager.placeOrder()

        assertTrue(
            "Expected orderId matching #MAD-XXXX but got ${summary.orderId}",
            Regex("^#MAD-\\d{4}$").matches(summary.orderId),
        )
        assertEquals(3, summary.items.size)
        assertEquals(2670, summary.subtotal)
        assertEquals(200, summary.deliveryFee)
        assertEquals(2870, summary.total)
        assertEquals(0, summary.statusStep)
        assertEquals("25–30 mins", summary.estimatedMinutes)
        assertEquals(2.4, summary.distanceKm, 0.001)

        // Verify line-item totals inside snapshot
        val linesByName = summary.items.associateBy { it.menuItem.name }
        assertEquals(2, linesByName.getValue("Molten Stack").quantity)
        assertEquals(1700, linesByName.getValue("Molten Stack").totalPrice)
        assertEquals(1, linesByName.getValue("Volcano Loaded Fries").quantity)
        assertEquals(520, linesByName.getValue("Volcano Loaded Fries").totalPrice)
        assertEquals(1, linesByName.getValue("Midnight Oreo Shake").quantity)
        assertEquals(450, linesByName.getValue("Midnight Oreo Shake").totalPrice)

        // Verify cart is completely cleared after checkout
        assertTrue(CartManager.getItems().isEmpty())
        assertEquals(0, CartManager.getTotalItemCount())
        assertEquals(0, CartManager.getSubtotal())
        assertEquals(0, CartManager.getDeliveryFee())
        assertEquals(0, CartManager.getTotal())
    }

    @Test
    fun orderStatusProgression_advancesThroughFourStepsAndCapsAtDelivered() {
        val statusLabels = listOf("Order Placed", "Preparing", "On the Way", "Delivered")
        val maxStep = statusLabels.lastIndex

        val blazeBird = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_BURGERS)
            .first { it.name == "Blaze Bird" }
        CartManager.addItem(blazeBird)
        var order = CartManager.placeOrder()

        assertEquals(0, order.statusStep)
        assertEquals("Order Placed", statusLabels[order.statusStep])

        // Step 0 -> 1 -> 2 -> 3
        order = order.copy(statusStep = (order.statusStep + 1).coerceAtMost(maxStep))
        assertEquals(1, order.statusStep)
        assertEquals("Preparing", statusLabels[order.statusStep])

        order = order.copy(statusStep = (order.statusStep + 1).coerceAtMost(maxStep))
        assertEquals(2, order.statusStep)
        assertEquals("On the Way", statusLabels[order.statusStep])

        order = order.copy(statusStep = (order.statusStep + 1).coerceAtMost(maxStep))
        assertEquals(3, order.statusStep)
        assertEquals("Delivered", statusLabels[order.statusStep])

        // Extra simulated clicks must remain capped at Delivered (step 3)
        order = order.copy(statusStep = (order.statusStep + 1).coerceAtMost(maxStep))
        assertEquals(3, order.statusStep)
        assertEquals("Delivered", statusLabels[order.statusStep])
    }

    @Test
    fun consecutiveOrders_generateDistinctSequentialOrderIds() {
        val garlicFries = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_FRIES)
            .first { it.name == "Smoked Garlic Parm Fries" }

        CartManager.addItem(garlicFries)
        val firstOrder = CartManager.placeOrder()

        CartManager.addItem(garlicFries)
        val secondOrder = CartManager.placeOrder()

        assertNotEquals(firstOrder.orderId, secondOrder.orderId)
        val firstNum = firstOrder.orderId.removePrefix("#MAD-").toInt()
        val secondNum = secondOrder.orderId.removePrefix("#MAD-").toInt()
        assertEquals(firstNum + 1, secondNum)
    }

    @Test
    fun orderSummary_survivesIntentSerializableRoundTrip() {
        val burger = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_BURGERS).first()
        CartManager.addItem(burger)
        val original = CartManager.placeOrder()

        val bytes = ByteArrayOutputStream().use { baos ->
            ObjectOutputStream(baos).use { oos -> oos.writeObject(original) }
            baos.toByteArray()
        }
        val restored = ObjectInputStream(ByteArrayInputStream(bytes)).use { ois ->
            ois.readObject() as OrderSummary
        }

        assertEquals(original, restored)
    }
}
