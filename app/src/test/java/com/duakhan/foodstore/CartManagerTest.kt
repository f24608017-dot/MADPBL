package com.duakhan.foodstore

import com.duakhan.foodstore.data.CartManager
import com.duakhan.foodstore.data.MenuRepository
import com.duakhan.foodstore.model.MenuItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CartManagerTest {

    private lateinit var moltenStack: MenuItem
    private lateinit var volcanoFries: MenuItem
    private lateinit var citrusFizz: MenuItem

    @Before
    fun setUp() {
        CartManager.clear()
        val allById = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_ALL)
            .associateBy { it.id }
        moltenStack = allById.getValue("burger_molten_stack")
        volcanoFries = allById.getValue("fries_volcano_loaded")
        citrusFizz = allById.getValue("drink_citrus_fizz_cooler")
    }

    @Test
    fun emptyCart_hasZeroCountsZeroSubtotalZeroDeliveryFeeAndZeroTotal() {
        assertTrue(CartManager.getItems().isEmpty())
        assertEquals(0, CartManager.getTotalItemCount())
        assertEquals(0, CartManager.getSubtotal())
        assertEquals(0, CartManager.getDeliveryFee())
        assertEquals(0, CartManager.getTotal())
        assertEquals(0, CartManager.getQuantity(moltenStack.id))
    }

    @Test
    fun addItem_addsEntryAndComputesSubtotalDeliveryAndTotal() {
        CartManager.addItem(moltenStack)

        assertEquals(1, CartManager.getItems().size)
        assertEquals(1, CartManager.getQuantity(moltenStack.id))
        assertEquals(1, CartManager.getTotalItemCount())
        assertEquals(850, CartManager.getSubtotal())
        assertEquals(CartManager.DELIVERY_FEE_PKR, CartManager.getDeliveryFee())
        assertEquals(850 + CartManager.DELIVERY_FEE_PKR, CartManager.getTotal())
    }

    @Test
    fun addDuplicateItem_incrementsExistingQuantityWithoutDuplicatingRow() {
        CartManager.addItem(moltenStack)
        CartManager.addItem(moltenStack)

        val items = CartManager.getItems()
        assertEquals(1, items.size)
        assertEquals(2, items.first().quantity)
        assertEquals(1700, items.first().totalPrice)
        assertEquals(2, CartManager.getTotalItemCount())
        assertEquals(1700, CartManager.getSubtotal())
    }

    @Test
    fun incrementAndDecrement_updateQuantityAndRemoveAtZero() {
        CartManager.addItem(volcanoFries)
        CartManager.incrementItem(volcanoFries.id)
        assertEquals(2, CartManager.getQuantity(volcanoFries.id))
        assertEquals(1040, CartManager.getSubtotal())

        CartManager.decrementItem(volcanoFries.id)
        assertEquals(1, CartManager.getQuantity(volcanoFries.id))
        assertEquals(520, CartManager.getSubtotal())

        CartManager.decrementItem(volcanoFries.id)
        assertEquals(0, CartManager.getQuantity(volcanoFries.id))
        assertTrue(CartManager.getItems().isEmpty())
        assertEquals(0, CartManager.getDeliveryFee())
        assertEquals(0, CartManager.getTotal())
    }

    @Test
    fun removeItem_deletesTargetEntryOnly() {
        CartManager.addItem(moltenStack)
        CartManager.addItem(citrusFizz)
        CartManager.incrementItem(citrusFizz.id)

        CartManager.removeItem(moltenStack.id)

        assertEquals(0, CartManager.getQuantity(moltenStack.id))
        assertEquals(1, CartManager.getItems().size)
        assertEquals(2, CartManager.getTotalItemCount())
        assertEquals(560, CartManager.getSubtotal())
        assertEquals(760, CartManager.getTotal())
    }

    @Test
    fun clear_emptiesAllCartEntriesAndResetsTotals() {
        CartManager.addItem(moltenStack)
        CartManager.addItem(volcanoFries)
        CartManager.addItem(citrusFizz)

        CartManager.clear()

        assertTrue(CartManager.getItems().isEmpty())
        assertEquals(0, CartManager.getTotalItemCount())
        assertEquals(0, CartManager.getSubtotal())
        assertEquals(0, CartManager.getDeliveryFee())
        assertEquals(0, CartManager.getTotal())
    }

    @Test
    fun edgeCases_operationsOnMissingItemIdAreSafeNoOps() {
        CartManager.incrementItem("non_existent_id")
        CartManager.decrementItem("non_existent_id")
        CartManager.removeItem("non_existent_id")

        assertTrue(CartManager.getItems().isEmpty())
        assertEquals(0, CartManager.getQuantity("non_existent_id"))
        assertEquals(0, CartManager.getTotal())
    }
}
