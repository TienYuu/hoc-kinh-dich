// Thẻ bài của một quẻ: khung sơn mài viền vàng, số quẻ, chữ Hán, tranh, hình quẻ và tên quẻ.
package vn.hockinhdich.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.hockinhdich.model.QueTomTat
import vn.hockinhdich.model.Tranh

/** Lấy tranh theo số quẻ; [GiaoDien] nối vào kho nội dung. */
val LocalTranh = staticCompositionLocalOf<(Int) -> Tranh?> { { null } }

/** Cỡ thẻ: ba thẻ một hàng, hai thẻ một hàng, hoặc một thẻ đứng riêng. Chỉ thẻ lớn có câu nhớ. */
enum class CoThe(val rongNhat: Dp, val le: Dp, val vien: Dp, val bo: Dp, val hinhQue: Dp, val chuSo: Int, val chuHan: Int, val chuTen: Int) {
    NHO(150.dp, 6.dp, 3.dp, 9.dp, 34.dp, 12, 13, 12),
    VUA(230.dp, 8.dp, 4.dp, 12.dp, 52.dp, 15, 17, 15),
    LON(320.dp, 14.dp, 7.dp, 18.dp, 76.dp, 22, 26, 21),
}

private val VANG_CO = Color(0xFFD9A441)
internal val MUC = Color(0xFF241012)
private val MUC_NHAT = Color(0xFF634648)
private val DO = Color(0xFFA5141C)

/** Khung thẻ luôn là nền giấy sáng, kể cả khi máy ở chế độ tối, để tranh giữ đúng màu. */
@Composable
fun KhungThe(co: CoThe, modifier: Modifier = Modifier, bam: (() -> Unit)? = null, khungVang: Boolean = false, noiDung: @Composable ColumnScope.() -> Unit) {
    val ngoai = RoundedCornerShape(co.bo)
    val trong = RoundedCornerShape(co.bo - co.vien)
    Box(
        modifier.widthIn(max = co.rongNhat).clip(ngoai).then(if (bam == null) Modifier else Modifier.clickable(onClick = bam))
            .background(if (khungVang) SonMai.vang else SonMai.nen).border(1.dp, VANG_CO, ngoai).padding(co.vien),
    ) {
        Column(
            Modifier.fillMaxWidth().fillMaxHeight().background(GIAY, trong).border(1.dp, VANG_CO, trong).padding(co.le),
            Arrangement.spacedBy(co.le), Alignment.CenterHorizontally, noiDung,
        )
    }
}

@Composable
fun TheBai(q: QueTomTat, co: CoThe, modifier: Modifier = Modifier, dong: List<Int> = emptyList(), khungVang: Boolean = false, bam: (() -> Unit)? = null) {
    val lay = LocalTranh.current
    val chu = MaterialTheme.typography.titleMedium
    KhungThe(co, modifier, bam, khungVang) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text("${q.so}", color = DO, style = chu, fontWeight = FontWeight.Bold, fontSize = co.chuSo.sp, lineHeight = (co.chuSo * 1.2).sp)
            Text(q.chuHan, color = DO, fontFamily = LocalPhongHan.current, fontWeight = FontWeight.SemiBold, fontSize = co.chuHan.sp, lineHeight = (co.chuHan * 1.2).sp)
        }
        remember(q.so) { lay(q.so) }?.let { TranhView(it, Modifier.border(1.dp, VANG_CO)) }
        HinhQue(q.hao, co.hinhQue, MUC, dong = dong, vachDong = DO, dauDong = SonMai.vang)
        Text(q.tenDayDu, color = MUC, textAlign = TextAlign.Center, style = chu, fontWeight = FontWeight.Bold, fontSize = co.chuTen.sp, lineHeight = (co.chuTen * 1.3).sp)
        if (co == CoThe.LON) Text(q.cauNho, color = MUC_NHAT, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Các thẻ đứng cạnh nhau, cao bằng nhau. */
@Composable
fun HangThe(modifier: Modifier = Modifier, khoang: Dp = 12.dp, noiDung: @Composable RowScope.() -> Unit) =
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Max), Arrangement.spacedBy(khoang), content = noiDung)
