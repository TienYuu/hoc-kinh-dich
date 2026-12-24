// Màu sắc và kiểu chữ: đỏ sơn mài, vàng thếp, có bản sáng và tối.
package vn.hockinhdich.view

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Màu của nền sơn mài, giống nhau ở bản sáng và tối. */
object SonMai {
    val nen = Color(0xFF8E1018)
    val nenChim = Color(0xFF6F0A11)
    val vang = Color(0xFFFFD25E)
    val chu = Color.White
    val chuTrenVang = Color(0xFF3A0508)
}

private val sang = lightColorScheme(
    primary = Color(0xFFA5141C), onPrimary = Color.White,
    primaryContainer = SonMai.vang, onPrimaryContainer = SonMai.chuTrenVang,
    secondaryContainer = SonMai.vang, onSecondaryContainer = SonMai.chuTrenVang,
    background = Color.White, onBackground = Color(0xFF241012),
    surface = Color.White, onSurface = Color(0xFF241012), onSurfaceVariant = Color(0xFF634648),
    surfaceContainer = Color(0xFFFBECEB), surfaceContainerHigh = Color(0xFFF6E0DE), surfaceContainerHighest = Color(0xFFF6E0DE),
    outline = Color(0xFF8D6A6B), outlineVariant = Color(0xFFE9CFCD),
)

private val toi = darkColorScheme(
    primary = Color(0xFFFF9A8F), onPrimary = Color(0xFF3A0508),
    primaryContainer = SonMai.vang, onPrimaryContainer = SonMai.chuTrenVang,
    secondaryContainer = SonMai.vang, onSecondaryContainer = SonMai.chuTrenVang,
    background = Color(0xFF1C0F10), onBackground = Color(0xFFF6E9E6),
    surface = Color(0xFF1C0F10), onSurface = Color(0xFFF6E9E6), onSurfaceVariant = Color(0xFFD9BDBA),
    surfaceContainer = Color(0xFF331A1C), surfaceContainerHigh = Color(0xFF402325), surfaceContainerHighest = Color(0xFF402325),
    outline = Color(0xFFA98482), outlineVariant = Color(0xFF54302F),
)

private val chu = Typography(
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
)

/** Phông cho chữ Hán. Android có sẵn phông serif, bản web phải nạp riêng. */
val LocalPhongHan = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }

private fun Typography.doiPhong(p: FontFamily) = copy(
    headlineMedium = headlineMedium.copy(fontFamily = p), titleLarge = titleLarge.copy(fontFamily = p),
    titleMedium = titleMedium.copy(fontFamily = p), titleSmall = titleSmall.copy(fontFamily = p),
    bodyLarge = bodyLarge.copy(fontFamily = p), bodyMedium = bodyMedium.copy(fontFamily = p), bodySmall = bodySmall.copy(fontFamily = p),
    labelLarge = labelLarge.copy(fontFamily = p), labelMedium = labelMedium.copy(fontFamily = p), labelSmall = labelSmall.copy(fontFamily = p),
)

/** [phong] null thì dùng phông của máy. */
@Composable
fun ChuDe(phong: FontFamily? = null, noiDung: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) toi else sang, typography = if (phong == null) chu else chu.doiPhong(phong), content = noiDung)
}
