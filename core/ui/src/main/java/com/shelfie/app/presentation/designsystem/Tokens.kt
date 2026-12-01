package com.shelfie.app.presentation.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/*
 * Frizzy's design tokens (DESIGN.md): every corner and every recurring gap comes from here, so a
 * design decision is made once. Screens use the names, never a raw number.
 */

/** Corner radii, a five-step scale. Roles: XS bars and swatches, S status tags, M inputs and
 * row highlights, L cards and buttons, XL bottom sheets. */
object FrizzyRadius {
    val XS = 4.dp
    val S = 8.dp
    val M = 12.dp
    val L = 16.dp
    val XL = 20.dp
}

/** [FrizzyRadius] as shapes, for clip, background and border. */
object FrizzyShapes {
    val XS = RoundedCornerShape(FrizzyRadius.XS)
    val S = RoundedCornerShape(FrizzyRadius.S)
    val M = RoundedCornerShape(FrizzyRadius.M)
    val L = RoundedCornerShape(FrizzyRadius.L)
    val XL = RoundedCornerShape(FrizzyRadius.XL)
}

/** Spacing, on a 4 dp grid. [ScreenEdge] is the side margin of every screen. */
object FrizzySpacing {
    val XS = 4.dp
    val S = 8.dp
    val M = 12.dp
    val L = 16.dp
    val XL = 20.dp
    val XXL = 24.dp
    val ScreenEdge = 20.dp
}
