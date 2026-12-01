package com.shelfie.app.presentation.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Line icons for food, one stroke style on a 24 grid (DESIGN.md: no emoji in the UI). Product
 * detection still produces an emoji key (see `foodEmoji`), and [forEmoji] turns that key into
 * one of these icons, so the matching rules for five languages stay in one place.
 */
object FoodIcons {

    val Tomato = icon("M12 20.5a7.5 7 0 1 0 0-14a7.5 7 0 0 0 0 14Z", "M8.5 7.5L12 9l3.5-1.5", "M12 9V4.5")
    val Leaf = icon("M5 20c0-9 5-15 14-16c1 9-4 15-13 15.5", "M5 20l8-8", "M10 15l-0.5-4", "M13 12l3 0.5")
    val Carrot = icon(
        "M15 9c-2-2-5-1.5-6.5 0L3.5 20.5L15 15.5c1.5-1.5 2-4.5 0-6.5Z",
        "M15 9l2.5-2.5", "M15 9l3 0.5", "M15 9l-0.5-3", "M8 14l1.5 1.5", "M11 11.5l1 1",
    )
    val Garlic = icon(
        "M12 3.5c0 3-6.5 6-6.5 11a6.5 6 0 0 0 13 0c0-5-6.5-8-6.5-11Z",
        "M12 9.5v10", "M9 11.5c-1 2-1 5 0.5 8", "M15 11.5c1 2 1 5-0.5 8",
    )
    val Apple = icon(
        "M12 7.5c-1.5-1-3.8-1.3-5.5 0C4 9.5 4.2 14 6 17c1.3 2.2 3 3.5 4.5 3c0.9-0.3 2.1-0.3 3 0c1.5 0.5 3.2-0.8 4.5-3c1.8-3 2-7.5-0.5-9.5c-1.7-1.3-4-1-5.5 0Z",
        "M12 7.5c0-2 1-3.5 2.5-4",
    )
    val Banana = icon("M4.5 13.5c4 4.5 11.5 4 14.5-3c0.6-1.4 0.6-3 0.2-4.5L18 4.5l-0.9 2.7c-0.7 3.6-3.9 6.8-9.6 6.6Z", "M18 4.5l0.8-1.5")
    val Citrus = icon("M12 4a8 8 0 1 0 0 16a8 8 0 0 0 0-16Z", "M12 7v10", "M7.7 9.5l8.6 5", "M16.3 9.5l-8.6 5")
    val Milk = icon(
        "M8 2.5h8",
        "M9 2.5v2.3a4 4 0 0 1-0.7 2.2l-0.6 1A4 4 0 0 0 7 10.2V19.5a2 2 0 0 0 2 2h6a2 2 0 0 0 2-2v-9.3a4 4 0 0 0-0.7-2.2l-0.6-1A4 4 0 0 1 15 4.8V2.5",
        "M7 15a6.5 6.5 0 0 1 5 0a6.5 6.5 0 0 0 5 0",
    )
    val Bowl = icon("M3.5 11h17a8.5 8 0 0 1-17 0Z", "M8 7.5c0-1 1-1.5 1-2.5", "M12 7.5c0-1 1-1.5 1-2.5", "M16 7.5c0-1 1-1.5 1-2.5")
    val Cheese = icon("M3 17V12l11-6l7 4v7H3Z", "M3 12h18", "M8 14.5h0.01", "M15.5 15h0.01", "M12 15.5h0.01")
    val Butter = icon("M3 14.5L7 9.5h14l-4 5H3Z", "M3 14.5V18h14v-3.5", "M17 18l4-4.5v-4")
    val Egg = icon("M12 21.5c5.5 0 7.3-4.6 6.8-9C18.3 7.6 15.3 3 12 3S5.7 7.6 5.2 12.5c-0.5 4.4 1.3 9 6.8 9Z")
    val Meat = icon(
        "M15 14.8c-3.2 0.9-6.4-1.2-6.9-4.3C7.6 7.4 9.8 4 13.4 3.6c3.4-0.4 6.7 1.7 7.1 5c0.4 3-2.3 5.4-5.5 6.2Z",
        "M10.5 13.5L6 18", "M6 18a1.9 1.9 0 1 0-1.7 2.1", "M6 18a1.9 1.9 0 1 1-2 1.8",
    )
    val Fish = icon("M4 12c3-4.5 7-6 10.5-6c3 0 5.5 2.5 6.5 6c-1 3.5-3.5 6-6.5 6C11 18 7 16.5 4 12Z", "M4 12L2 8.5", "M4 12L2 15.5", "M16.5 10.5h0.01")
    val Bread = icon("M5 10.5C3.5 10 3 8.8 3 8c0-2 3-4 9-4s9 2 9 4c0 0.8-0.5 2-2 2.5V19a1 1 0 0 1-1 1H6a1 1 0 0 1-1-1Z")
    val Grain = icon(
        "M12 21V8",
        "M12 8c-2-1-2.5-3-2-5c2 0.5 3 2.5 2 5Zm0 0c2-1 2.5-3 2-5c-2 0.5-3 2.5-2 5Z",
        "M12 13c-2.5-0.5-4-2.5-4-4.5c2.5 0.5 4 2.5 4 4.5Zm0 0c2.5-0.5 4-2.5 4-4.5c-2.5 0.5-4 2.5-4 4.5Z",
        "M12 18c-2.5-0.5-4-2.5-4-4.5c2.5 0.5 4 2.5 4 4.5Zm0 0c2.5-0.5 4-2.5 4-4.5c-2.5 0.5-4 2.5-4 4.5Z",
    )
    val Pasta = icon("M6.5 3h11l-1 18h-9Z", "M9.5 7.5h5", "M9.5 11.5h5", "M9.5 15.5h5")
    val Jar = icon("M7 3.5h10", "M8 3.5v3", "M16 3.5v3", "M6.5 6.5h11a1 1 0 0 1 1 1V19a2 2 0 0 1-2 2h-9a2 2 0 0 1-2-2V7.5a1 1 0 0 1 1-1Z", "M5.5 11h13")
    val Bottle = icon("M10 2.5h4", "M10.5 2.5v4L8 9.5V20a1.5 1.5 0 0 0 1.5 1.5h5A1.5 1.5 0 0 0 16 20V9.5l-2.5-3v-4", "M8 13h8")
    val Mug = icon("M5 8h11v7a5 5 0 0 1-5 5h-1a5 5 0 0 1-5-5Z", "M16 10h1.5a2.5 2.5 0 0 1 0 5H16", "M8.5 3.5v2", "M12 3.5v2")
    val Sweet = icon(
        "M12 3.5a8.5 8.5 0 1 0 8.5 8.5a3 3 0 0 1-3-3a3 3 0 0 1-2.5-3a3 3 0 0 1-3-2.5Z",
        "M8.5 10h0.01", "M9.5 15h0.01", "M14 14h0.01", "M12 11.5h0.01",
    )
    val Frozen = icon("M12 3v18", "M4.2 7.5l15.6 9", "M19.8 7.5l-15.6 9", "M9.5 4.5L12 6l2.5-1.5", "M9.5 19.5L12 18l2.5 1.5")
    val Dish = icon("M3 17h18", "M5 17a7 7 0 0 1 14 0", "M12 10V8.5", "M10.5 8.5h3", "M4 20h16")
    val Fridge = icon("M6 3h12a1 1 0 0 1 1 1v16a1 1 0 0 1-1 1H6a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1Z", "M5 10h14", "M8.5 6v1.5", "M8.5 13v3")
    val Shelf = icon("M4 3.5h16v17H4Z", "M4 9h16", "M4 14.5h16", "M7 6.5h3", "M14 12h3", "M8 18h3")
    val Receipt = icon("M6 3h12v18l-2-1.5l-2 1.5l-2-1.5l-2 1.5l-2-1.5l-2 1.5Z", "M9 8h6", "M9 12h6", "M9 16h4")
    val Box = icon("M3.5 7.5L12 3.5l8.5 4v9L12 20.5l-8.5-4Z", "M3.5 7.5L12 11.5l8.5-4", "M12 11.5v9")

    private val byEmoji: Map<String, ImageVector> = buildMap {
        fun add(icon: ImageVector, emojis: String) = emojis.split(' ').forEach { this[it] = icon }
        add(Tomato, "🍅")
        add(Leaf, "🥬 🌿 🥦 🫛 🥒 🥗")
        add(Carrot, "🥕 🥔 🍆 🫑 🌶 🌽 🫚 🍄 🫘 🍠")
        add(Garlic, "🧄 🧅")
        add(Apple, "🍎 🍏 🍐 🍑 🍒 🍉 🍈 🍍 🥭 🥝 🍓 🫐 🍇 🥑 🥥")
        add(Banana, "🍌")
        add(Citrus, "🍋 🍊")
        add(Milk, "🥛")
        add(Bowl, "🥣 🍚 🥄 🍲 🍛 🥘 🍜 🫕")
        add(Cheese, "🧀")
        add(Butter, "🧈")
        add(Egg, "🥚 🍳")
        add(Meat, "🍗 🍖 🥩 🥓 🌭")
        add(Fish, "🐟 🦐 🦑 🍤 🐠 🦀")
        add(Bread, "🍞 🥐 🥯 🫓 🥖 🥨")
        add(Grain, "🌾")
        add(Pasta, "🍝")
        add(Jar, "🫙 🍯 🥫 🥜 🧂")
        add(Bottle, "🥤 🧃 💧 🍷 🍺 🫗 🫒 🍾 🧋")
        add(Mug, "☕ 🍵")
        add(Sweet, "🍫 🍪 🍰 🍨 🧁 🍩 🎂 🍬 🍭 🍦")
        add(Frozen, "🧊 ❄")
        add(Dish, "🍕 🍔 🥟 🍟 🥙 🌮 🌯 🥪 🧇 🥞")
        add(Box, "📦")
        // Places, not food: named keys, since 🧊 already means frozen food.
        add(Fridge, "fridge")
        add(Shelf, "shelf 🗄")
        add(Receipt, "receipt 🧾")
    }

    /** Whether [emoji] has its own image or icon, so an AI-picked emoji can be trusted over name matching. */
    fun knows(emoji: String): Boolean = normalize(emoji) in byEmoji || FoodImages.forEmoji(emoji) != null

    /** The icon for a food emoji key; unknown keys get a neutral box. */
    fun forEmoji(emoji: String): ImageVector = byEmoji[normalize(emoji)] ?: Box

    /** Drops the emoji variation selector, so "🌶️" and "🌶" are the same key. */
    private fun normalize(emoji: String) = emoji.replace("️", "").trim()
}

/**
 * A food image: the 3D picture from [FoodImages] when the key has one, else the line icon from
 * [FoodIcons] in [tint]. Decorative: the row, ring or tile around it names the food.
 */
@Composable
fun FoodIcon(
    emoji: String,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    val image = FoodImages.forEmoji(emoji)
    if (image != null) {
        Image(
            painter = painterResource(image),
            contentDescription = null,
            modifier = modifier.size(size),
        )
    } else {
        Image(
            imageVector = FoodIcons.forEmoji(emoji),
            contentDescription = null,
            modifier = modifier.size(size),
            colorFilter = ColorFilter.tint(tint),
        )
    }
}

private fun icon(vararg paths: String): ImageVector =
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .apply {
            paths.forEach { data ->
                addPath(
                    pathData = addPathNodes(data),
                    fill = null,
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 1.7f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }
        .build()
