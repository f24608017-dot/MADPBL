package com.duakhan.foodstore

import com.duakhan.foodstore.data.MenuRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuRepositoryTest {

    @Test
    fun getAllCategory_returnsExactlySixOriginalItems() {
        val allItems = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_ALL)
        assertEquals(6, allItems.size)
        assertEquals(6, allItems.map { it.id }.toSet().size)
    }

    @Test
    fun filterByCategory_returnsExactItemsAndCounts() {
        val burgers = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_BURGERS)
        val fries = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_FRIES)
        val drinks = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_DRINKS)

        assertEquals(listOf("Molten Stack", "Blaze Bird"), burgers.map { it.name })
        assertEquals(
            listOf("Volcano Loaded Fries", "Smoked Garlic Parm Fries"),
            fries.map { it.name },
        )
        assertEquals(
            listOf("Citrus Fizz Cooler", "Midnight Oreo Shake"),
            drinks.map { it.name },
        )
    }

    @Test
    fun filterByUnknownCategory_returnsEmptyList() {
        val unknown = MenuRepository.getItemsByCategory("Desserts")
        assertTrue(unknown.isEmpty())
    }

    @Test
    fun allItems_havePositivePricesAndExpectedAmounts() {
        val allItems = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_ALL)
        assertTrue(allItems.all { it.pricePkr > 0 })

        val pricesByName = allItems.associate { it.name to it.pricePkr }
        assertEquals(850, pricesByName["Molten Stack"])
        assertEquals(780, pricesByName["Blaze Bird"])
        assertEquals(520, pricesByName["Volcano Loaded Fries"])
        assertEquals(420, pricesByName["Smoked Garlic Parm Fries"])
        assertEquals(280, pricesByName["Citrus Fizz Cooler"])
        assertEquals(450, pricesByName["Midnight Oreo Shake"])
    }

    @Test
    fun badges_matchExpectedBestSellerAndSpicyAssignments() {
        val itemsByName = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_ALL)
            .associateBy { it.name }

        assertEquals("Best Seller", itemsByName["Molten Stack"]?.badge)
        assertEquals("Spicy", itemsByName["Blaze Bird"]?.badge)
        assertEquals("Best Seller", itemsByName["Volcano Loaded Fries"]?.badge)
        assertNull(itemsByName["Smoked Garlic Parm Fries"]?.badge)
        assertNull(itemsByName["Citrus Fizz Cooler"]?.badge)
        assertNull(itemsByName["Midnight Oreo Shake"]?.badge)
    }

    @Test
    fun allItems_haveValidDistinctNonZeroImageResIds() {
        val allItems = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_ALL)
        allItems.forEach { item ->
            assertNotEquals("Expected non-zero imageResId for ${item.name}", 0, item.imageResId)
        }
        assertEquals(6, allItems.map { it.imageResId }.toSet().size)
    }

    @Test
    fun allItems_haveNonBlankDescriptions() {
        val allItems = MenuRepository.getItemsByCategory(MenuRepository.CATEGORY_ALL)
        assertTrue(allItems.all { it.description.isNotBlank() })
    }
}
