package com.marvellist.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.marvellist.core.ui.R

private val Bangers = FontFamily(Font(R.font.bangers))

private fun TextStyle.lettering() = copy(fontFamily = Bangers, letterSpacing = 1.sp)

/** The comic lettering is only for titles. Long texts keep the default font so they are easy to read */
internal val ComicTypography = Typography().run {
    copy(
        displayLarge = displayLarge.lettering(),
        displayMedium = displayMedium.lettering(),
        displaySmall = displaySmall.lettering(),
        headlineLarge = headlineLarge.lettering(),
        headlineMedium = headlineMedium.lettering(),
        headlineSmall = headlineSmall.lettering(),
        titleLarge = titleLarge.lettering(),
        titleMedium = titleMedium.lettering()
    )
}
