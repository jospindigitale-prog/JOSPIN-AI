package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val JospinLightColorScheme = lightColorScheme(
    primary = VipBluePrimary,
    onPrimary = PureWhite,
    primaryContainer = VipBlueContainer,
    onPrimaryContainer = VipBlueOnContainer,
    secondary = VipBlueAccent,
    onSecondary = PureWhite,
    secondaryContainer = SoftBlueSurfaceVariant,
    onSecondaryContainer = VipBluePrimary,
    tertiary = VipBlueDark,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = TextNavy,
    surface = PureWhite,
    onSurface = TextNavy,
    surfaceVariant = SoftBlueBackground,
    onSurfaceVariant = TextMutedBlueGray,
    outline = BorderLightBlue,
)

@Composable
fun JospinAiTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = JospinLightColorScheme,
        typography = Typography,
        content = content,
    )
}
