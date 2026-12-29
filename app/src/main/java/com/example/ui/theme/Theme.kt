package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IndiaTruckColorScheme =
  darkColorScheme(
    primary = SaffronPrimary,
    onPrimary = AsphaltDeep,
    primaryContainer = SaffronDeep,
    onPrimaryContainer = TextPrimary,
    secondary = HighwayGreen,
    onSecondary = TextPrimary,
    secondaryContainer = ColorTokens.HighwayGreenContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = BrassGold,
    onTertiary = AsphaltDeep,
    background = AsphaltDeep,
    onBackground = TextPrimary,
    surface = CockpitDark,
    onSurface = TextPrimary,
    surfaceVariant = DashboardSlate,
    onSurfaceVariant = TextSecondary,
    error = VermilionAccent,
    onError = TextPrimary,
    outline = DividerSubtle,
  )

private object ColorTokens {
  val HighwayGreenContainer = androidx.compose.ui.graphics.Color(0xFF0A4D30)
}

val AppShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
  )

@Composable
fun IndiaTruckSimTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = IndiaTruckColorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
