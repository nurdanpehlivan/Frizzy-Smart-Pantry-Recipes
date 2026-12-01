package com.shelfie.app.presentation.designsystem

import com.shelfie.app.domain.model.Category
import com.shelfie.app.presentation.common.emoji
import com.shelfie.app.presentation.common.foodEmoji
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodIconsTest {

    @Test
    fun `every category has its own icon`() {
        Category.entries.filter { it != Category.OTHER }.forEach { category ->
            assertTrue("${category.name} ${category.emoji}", FoodIcons.knows(category.emoji))
        }
    }

    @Test
    fun `products found by name get a food icon, not the box`() {
        listOf("Domates", "Süt", "Ispanak", "Yoğurt", "Tavuk göğsü", "Reçel", "Maden suyu", "Simit", "Kahve")
            .forEach { name ->
                val icon = FoodIcons.forEmoji(foodEmoji(name, Category.OTHER))
                assertTrue(name, icon !== FoodIcons.Box)
            }
    }

    @Test
    fun `the variation selector does not change the icon`() {
        assertSame(FoodIcons.forEmoji("🌶"), FoodIcons.forEmoji("🌶️"))
    }

    @Test
    fun `unknown emoji fall back to the box and are not trusted`() {
        assertSame(FoodIcons.Box, FoodIcons.forEmoji("🛸"))
        assertFalse(FoodIcons.knows("🛸"))
    }
}
