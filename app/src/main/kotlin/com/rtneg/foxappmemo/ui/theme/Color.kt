package com.rtneg.foxappmemo.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Fox palette shared with KyuubiMask.
 *
 * The brand orange [FoxOrange] (#F6882D) is the background colour of both
 * fox app icons, so it is the primary colour here too. White text on it
 * only reaches a 2.48:1 contrast ratio, so text placed on the brand
 * orange uses the dark brown [FoxBrownDark] (6.61:1), and surfaces that
 * need white text (or orange text on a light background) use the darker
 * derivative [FoxOrangeStrong] (5.02:1 against white, 4.77:1 against
 * [FoxCream]).
 */
val FoxOrange = Color(0xFFF6882D)
val FoxOrangeStrong = Color(0xFFB45309)
val FoxOrangeLight = Color(0xFFFFB26B)
val FoxOrangeContainer = Color(0xFFFFE3C7)
val FoxOrangeDark = Color(0xFF7A3A00)

val FoxAmber = Color(0xFFFFB300)
val FoxAmberLight = Color(0xFFFFE54C)
val FoxAmberDark = Color(0xFF8A5A00)

val FoxBrown = Color(0xFF5D4037)
val FoxBrownLight = Color(0xFFC9A98C)
val FoxBrownDark = Color(0xFF321911)

val FoxCream = Color(0xFFFFF8F0)
val FoxInk = Color(0xFF2B1A0E)
val FoxInkVariant = Color(0xFF6B4A35)

val FoxNightBackground = Color(0xFF1C120B)
val FoxNightSurface = Color(0xFF261A11)
val FoxNightOnSurface = Color(0xFFF5E6D8)

// Status badge colors (functional colours; intentionally unchanged)
val StatusColorTrying = Color(0xFF2196F3)
val StatusColorOngoing = Color(0xFF00BCD4)
val StatusColorMain = Color(0xFF4CAF50)
val StatusColorAvoid = Color(0xFFFF9800)
val StatusColorBlacklist = Color(0xFFF44336)
val StatusColorReconsider = Color(0xFF9C27B0)
