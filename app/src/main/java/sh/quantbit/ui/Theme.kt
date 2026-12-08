package sh.quantbit.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import sh.quantbit.R

val Ground = Color(0xFF0B0B0D)
val Ink100 = Color.White
val Ink62 = Color(0x9EFFFFFF)
val Ink50 = Color(0x80FFFFFF)
val Ink18 = Color(0x2EFFFFFF)
val Payload = Color(0xFF2F63FF)
val Handshake = Color(0xFF00E5FF)
val Cipher = Color(0xFFB6FF3B)
val Frame = Color(0xFFFF9F1C)
val Hop = Color(0xFFFF2FB3)
val Relay = Color(0xFF7A5CFF)

private val SpaceGrotesk = FontFamily(
    Font(R.font.space_grotesk_variable, weight = FontWeight.Medium),
    Font(R.font.space_grotesk_variable, weight = FontWeight.SemiBold),
)
private val PlexMono = FontFamily(
    Font(R.font.ibm_plex_mono_regular, weight = FontWeight.Normal),
    Font(R.font.ibm_plex_mono_medium, weight = FontWeight.Medium),
    Font(R.font.ibm_plex_mono_semibold, weight = FontWeight.SemiBold),
)

@Composable
fun QuantbitTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ground,
            onBackground = Ink100,
            surface = Ground,
            onSurface = Ink100,
            primary = Handshake,
            onPrimary = Ground,
        ),
        typography = Typography(
            headlineMedium = androidx.compose.ui.text.TextStyle(
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 30.sp,
                lineHeight = 31.sp,
                letterSpacing = (-0.03).sp,
            ),
            bodyLarge = androidx.compose.ui.text.TextStyle(
                fontFamily = PlexMono,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
            bodyMedium = androidx.compose.ui.text.TextStyle(
                fontFamily = PlexMono,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            ),
            labelSmall = androidx.compose.ui.text.TextStyle(
                fontFamily = PlexMono,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.8.sp,
            ),
        ),
        content = content,
    )
}
