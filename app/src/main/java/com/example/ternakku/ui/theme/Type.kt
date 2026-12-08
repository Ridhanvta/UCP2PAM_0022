package com.example.ternakku.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.ternakku.R

@Composable
fun ternakTypography(): Typography {
    val density = LocalDensity.current
    val fontSize = with(density) { dimensionResource(R.dimen.text_body_large_size).toSp() }
    val lineHeight = with(density) { dimensionResource(R.dimen.text_body_large_line_height).toSp() }
    val letterSpacing = with(density) { dimensionResource(R.dimen.text_body_large_letter_spacing).toSp() }

    return Typography(
        bodyLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = fontSize,
            lineHeight = lineHeight,
            letterSpacing = letterSpacing
        )
    )
}
