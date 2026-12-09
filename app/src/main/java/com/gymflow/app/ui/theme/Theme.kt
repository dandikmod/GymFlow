package com.gymflow.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymflow.app.R

val Sage = Color(0xFF4E9F7A)
val SageDeep = Color(0xFF2F7257)
val SageSoft = Color(0xFFDCEFE3)
val Cream = Color(0xFFFAF7F1)
val CreamDeep = Color(0xFFF0EADF)
val Charcoal = Color(0xFF1F2420)
val CharcoalSoft = Color(0xFF2B312C)
val Peach = Color(0xFFE8A87C)
val Blush = Color(0xFFF6D9C8)
val Mist = Color(0xFFEDF1EC)
val Rose = Color(0xFFC45B52)
val Gold = Color(0xFFD8B25A)

val LightColors = lightColorScheme(
    primary = SageDeep,
    onPrimary = Color.White,
    primaryContainer = SageSoft,
    onPrimaryContainer = Color(0xFF123524),
    secondary = Color(0xFF5F7F6D),
    onSecondary = Color.White,
    secondaryContainer = Mist,
    onSecondaryContainer = Charcoal,
    tertiary = Peach,
    onTertiary = Color(0xFF3D2313),
    tertiaryContainer = Blush,
    onTertiaryContainer = Color(0xFF3D2313),
    background = Cream,
    onBackground = Charcoal,
    surface = Color.White,
    onSurface = Charcoal,
    surfaceVariant = Mist,
    onSurfaceVariant = Color(0xFF57635A),
    outline = Color(0xFFD3DBD3),
    outlineVariant = Color(0xFFE3E9E2),
    error = Rose,
    onError = Color.White,
    errorContainer = Color(0xFFF8E0DD),
    onErrorContainer = Color(0xFF4A1512),
    surfaceContainerLow = Color(0xFFFDFBF6),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF4F1E9)
)

val DarkColors = darkColorScheme(
    primary = Color(0xFF8FD3AF),
    onPrimary = Color(0xFF0C2419),
    primaryContainer = Color(0xFF2C4C3C),
    onPrimaryContainer = Color(0xFFD7F5E6),
    secondary = Color(0xFFA7C7B4),
    onSecondary = Color(0xFF13241B),
    secondaryContainer = Color(0xFF2A322D),
    onSecondaryContainer = Color(0xFFE4EBE6),
    tertiary = Color(0xFFF0B68F),
    onTertiary = Color(0xFF3C2315),
    tertiaryContainer = Color(0xFF4A3123),
    onTertiaryContainer = Color(0xFFFFE1D0),
    background = Color(0xFF131715),
    onBackground = Color(0xFFE7ECE7),
    surface = Color(0xFF1B211D),
    onSurface = Color(0xFFE7ECE7),
    surfaceVariant = Color(0xFF262D28),
    onSurfaceVariant = Color(0xFFAFBBB2),
    outline = Color(0xFF3B453D),
    outlineVariant = Color(0xFF2E3731),
    error = Color(0xFFE59A93),
    onError = Color(0xFF3C0F0C),
    errorContainer = Color(0xFF52221D),
    onErrorContainer = Color(0xFFFADBD8),
    surfaceContainerLow = Color(0xFF181D1A),
    surfaceContainer = Color(0xFF1B211D),
    surfaceContainerHigh = Color(0xFF222924)
)

private val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

val GymTypography = Typography(
    displayLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 46.sp, letterSpacing = (-0.5).sp),
    displayMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.3).sp),
    headlineLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp),
    headlineMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp),
    headlineSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 24.sp),
    titleLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 23.sp),
    titleMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
    titleSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp),
    bodyLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 13.5.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp)
)

val GymShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun GymFlowTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = GymTypography,
        shapes = GymShapes,
        content = content
    )
}
