package com.duakhan.foodstore.data

import com.duakhan.foodstore.R
import com.duakhan.foodstore.model.MenuItem

/**
 * Provides local mock menu data for MAD Foods.
 */
object MenuRepository {

    const val CATEGORY_ALL = "All"
    const val CATEGORY_BURGERS = "Burgers"
    const val CATEGORY_FRIES = "Fries"
    const val CATEGORY_DRINKS = "Drinks"

    private val items: List<MenuItem> = listOf(
        MenuItem(
            id = "burger_molten_stack",
            name = "Molten Stack",
            category = CATEGORY_BURGERS,
            description = "Double smashed beef patties, charred cheddar, caramelized onions, smoky house sauce on toasted brioche.",
            pricePkr = 850,
            badge = "Best Seller",
            imageResId = R.drawable.img_molten_stack,
        ),
        MenuItem(
            id = "burger_blaze_bird",
            name = "Blaze Bird",
            category = CATEGORY_BURGERS,
            description = "Crispy spiced chicken fillet, jalapeño slaw, pickles, fiery chili-garlic mayo.",
            pricePkr = 780,
            badge = "Spicy",
            imageResId = R.drawable.img_blaze_bird,
        ),
        MenuItem(
            id = "fries_volcano_loaded",
            name = "Volcano Loaded Fries",
            category = CATEGORY_FRIES,
            description = "Crinkle-cut fries topped with cheese sauce, chopped smashed beef, and jalapeños.",
            pricePkr = 520,
            badge = "Best Seller",
            imageResId = R.drawable.img_volcano_fries,
        ),
        MenuItem(
            id = "fries_smoked_garlic_parm",
            name = "Smoked Garlic Parm Fries",
            category = CATEGORY_FRIES,
            description = "Crispy fries tossed in roasted garlic butter, herbs, and grated parmesan.",
            pricePkr = 420,
            badge = null,
            imageResId = R.drawable.img_garlic_parm_fries,
        ),
        MenuItem(
            id = "drink_citrus_fizz_cooler",
            name = "Citrus Fizz Cooler",
            category = CATEGORY_DRINKS,
            description = "Sparkling lime and mint refresher with a splash of blood orange.",
            pricePkr = 280,
            badge = null,
            imageResId = R.drawable.img_citrus_fizz,
        ),
        MenuItem(
            id = "drink_midnight_oreo_shake",
            name = "Midnight Oreo Shake",
            category = CATEGORY_DRINKS,
            description = "Thick dark-chocolate vanilla shake blended with crushed cookies.",
            pricePkr = 450,
            badge = null,
            imageResId = R.drawable.img_oreo_shake,
        ),
    )

    fun getItemsByCategory(category: String): List<MenuItem> {
        if (category == CATEGORY_ALL) return items
        return items.filter { it.category == category }
    }
}
