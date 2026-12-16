package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.HolidayTheme

private val LightColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    primaryContainer = CoralContainerLight,
    onPrimaryContainer = OnCoralContainerLight,
    secondary = EmeraldSecondary,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainerLight,
    onSecondaryContainer = OnEmeraldContainerLight,
    tertiary = AmberGold,
    onTertiary = Color(0xFF1F1600),
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = OnAmberContainerLight,
    background = WarmBackgroundLight,
    onBackground = InkPrimaryLight,
    surface = CardSurfaceLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = OutlineLight,
    error = ErrorRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = CoralPrimaryDark,
    onPrimary = Color(0xFF3E1002),
    primaryContainer = CoralContainerDark,
    onPrimaryContainer = Color(0xFFFFDBD1),
    secondary = EmeraldSecondaryDark,
    onSecondary = Color(0xFF002923),
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = Color(0xFFA7F3E9),
    tertiary = AmberGoldDark,
    onTertiary = Color(0xFF2B1E00),
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = Color(0xFFFFE49E),
    background = DarkBackground,
    onBackground = InkPrimaryDark,
    surface = DarkSurface,
    onSurface = InkPrimaryDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = InkSecondaryDark,
    outline = DarkOutline,
    error = ErrorRedDark,
    onError = Color(0xFF3B0909)
)

private fun resolveHolidayColorScheme(
    darkTheme: Boolean,
    holiday: HolidayTheme
): ColorScheme {
    val base = if (darkTheme) DarkColorScheme else LightColorScheme
    return when (holiday) {
        HolidayTheme.NONE -> base
        HolidayTheme.ST_NICHOLAS -> if (darkTheme) {
            base.copy(
                primary = NicholasBlueDark,
                onPrimary = OnDarkAccentText,
                primaryContainer = NicholasContainerDark,
                onPrimaryContainer = Color.White,
                secondary = NicholasGoldDark,
                onSecondary = OnDarkAccentText,
                tertiary = AmberGoldDark
            )
        } else {
            base.copy(
                primary = NicholasBlueLight,
                onPrimary = Color.White,
                primaryContainer = NicholasContainerLight,
                onPrimaryContainer = InkPrimaryLight,
                secondary = NicholasGoldLight,
                onSecondary = Color.White,
                tertiary = AmberGold
            )
        }
        HolidayTheme.CHRISTMAS -> if (darkTheme) {
            base.copy(
                primary = ChristmasCrimsonDark,
                onPrimary = OnDarkAccentText,
                primaryContainer = ChristmasContainerDark,
                onPrimaryContainer = Color.White,
                secondary = ChristmasPineDark,
                onSecondary = OnDarkAccentText,
                tertiary = NicholasGoldDark
            )
        } else {
            base.copy(
                primary = ChristmasCrimsonLight,
                onPrimary = Color.White,
                primaryContainer = ChristmasContainerLight,
                onPrimaryContainer = InkPrimaryLight,
                secondary = ChristmasPineLight,
                onSecondary = Color.White,
                tertiary = NicholasGoldLight
            )
        }
        HolidayTheme.NEW_YEAR -> if (darkTheme) {
            base.copy(
                primary = NewYearEmeraldDark,
                onPrimary = OnDarkAccentText,
                primaryContainer = NewYearContainerDark,
                onPrimaryContainer = Color.White,
                secondary = NewYearChampagneDark,
                onSecondary = OnDarkAccentText,
                tertiary = AmberGoldDark
            )
        } else {
            base.copy(
                primary = NewYearEmeraldLight,
                onPrimary = Color.White,
                primaryContainer = NewYearContainerLight,
                onPrimaryContainer = InkPrimaryLight,
                secondary = NewYearChampagneLight,
                onSecondary = Color.White,
                tertiary = AmberGold
            )
        }
        HolidayTheme.VALENTINE -> if (darkTheme) {
            base.copy(
                primary = ValentineRoseDark,
                onPrimary = OnDarkAccentText,
                primaryContainer = ValentineContainerDark,
                onPrimaryContainer = Color.White,
                secondary = CoralPrimaryDark
            )
        } else {
            base.copy(
                primary = ValentineRoseLight,
                onPrimary = Color.White,
                primaryContainer = ValentineContainerLight,
                onPrimaryContainer = InkPrimaryLight,
                secondary = CoralPrimary
            )
        }
        HolidayTheme.EASTER -> if (darkTheme) {
            base.copy(
                primary = EasterLilacDark,
                onPrimary = OnDarkAccentText,
                primaryContainer = EasterContainerDark,
                onPrimaryContainer = Color.White,
                secondary = EasterMintDark,
                tertiary = AmberGoldDark
            )
        } else {
            base.copy(
                primary = EasterLilacLight,
                onPrimary = Color.White,
                primaryContainer = EasterContainerLight,
                onPrimaryContainer = InkPrimaryLight,
                secondary = EasterMintLight,
                tertiary = AmberGold
            )
        }
        HolidayTheme.UKRAINE_DAY -> if (darkTheme) {
            base.copy(
                primary = UkraineDayBlueDark,
                onPrimary = OnDarkAccentText,
                primaryContainer = UkraineDayContainerDark,
                onPrimaryContainer = Color.White,
                secondary = UkraineDayGoldDark,
                onSecondary = OnDarkAccentText,
                tertiary = UkraineDayGoldDark
            )
        } else {
            base.copy(
                primary = UkraineDayBlueLight,
                onPrimary = Color.White,
                primaryContainer = UkraineDayContainerLight,
                onPrimaryContainer = InkPrimaryLight,
                secondary = UkraineDayGoldLight,
                onSecondary = Color.White,
                tertiary = UkraineDayGoldLight
            )
        }
        HolidayTheme.HALLOWEEN -> if (darkTheme) {
            base.copy(
                primary = HalloweenOrangeDark,
                onPrimary = OnDarkAccentText,
                primaryContainer = HalloweenContainerDark,
                onPrimaryContainer = Color.White,
                secondary = HalloweenPurpleDark
            )
        } else {
            base.copy(
                primary = HalloweenOrangeLight,
                onPrimary = Color.White,
                primaryContainer = HalloweenContainerLight,
                onPrimaryContainer = InkPrimaryLight,
                secondary = HalloweenPurpleLight
            )
        }
    }
}

val YaHalyavaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun YaHalyavaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    activeHoliday: HolidayTheme = HolidayTheme.NONE,
    content: @Composable () -> Unit
) {
    val colorScheme = resolveHolidayColorScheme(darkTheme = darkTheme, holiday = activeHoliday)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = YaHalyavaTypography,
        shapes = YaHalyavaShapes,
        content = content
    )
}
