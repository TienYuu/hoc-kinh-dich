// Thành phần dùng chung: hình vẽ quẻ, đầu trang đỏ, dòng chọn, đoạn lời cổ, văn bản có chữ đậm.
package vn.hockinhdich.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.hockinhdich.model.DoanLoi

/** Vẽ một vạch; hào động có vòng tròn (lão dương) hoặc dấu chéo (lão âm) ở giữa. */
fun DrawScope.veHao(duong: Boolean, dong: Boolean, y: Float, day: Float, mau: Color, mauDong: Color) {
    val khe = size.width * 0.16f
    if (duong) drawRect(mau, Offset(0f, y), Size(size.width, day))
    else {
        val nua = (size.width - khe) / 2
        drawRect(mau, Offset(0f, y), Size(nua, day))
        drawRect(mau, Offset(nua + khe, y), Size(nua, day))
    }
    if (!dong) return
    val tam = Offset(size.width / 2, y + day / 2)
    val r = day * 0.62f
    val net = Stroke(width = day * 0.28f)
    if (duong) drawCircle(mauDong, r, tam)
    else {
        drawLine(mauDong, tam - Offset(r, r), tam + Offset(r, r), net.width)
        drawLine(mauDong, tam + Offset(-r, r), tam + Offset(r, -r), net.width)
    }
}

@Composable
fun HinhQue(hao: String, rong: Dp, mau: Color, modifier: Modifier = Modifier, dong: List<Int> = emptyList(), vachDong: Color = mau, dauDong: Color = SonMai.vang) {
    val moTa = "Hình quẻ, từ dưới lên: " + hao.map { if (it == '1') "dương" else "âm" }.joinToString()
    // Quẻ đơn ba vạch thấp bằng nửa quẻ sáu vạch, bề dày vạch giữ nguyên.
    Canvas(modifier.width(rong).aspectRatio(1.05f * 6 / hao.length).semantics { contentDescription = moTa }) {
        val day = size.height / (hao.length * 1.5f)
        val buoc = (size.height - day) / (hao.length - 1)
        hao.forEachIndexed { i, c -> veHao(c == '1', i + 1 in dong, size.height - day - buoc * i, day, if (i + 1 in dong) vachDong else mau, dauDong) }
    }
}

/** Đầu trang đỏ, tràn lên dưới thanh trạng thái. */
@Composable
fun DauTrang(tieuDe: String, quayLai: (() -> Unit)? = null, phu: @Composable ColumnScope.() -> Unit = {}) {
    Column(Modifier.fillMaxWidth().background(SonMai.nen).statusBarsPadding().padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
        if (quayLai != null) TextButton(quayLai, Modifier.heightIn(min = 48.dp), shape = RectangleShape, contentPadding = PaddingValues(end = 16.dp)) { Text("← Quay lại", color = SonMai.vang) }
        Text(
            tieuDe, Modifier.padding(top = if (quayLai == null) 20.dp else 0.dp),
            color = SonMai.chu, style = MaterialTheme.typography.headlineMedium,
        )
        phu()
    }
}

@Composable
fun Muc(tieuDe: String, noiDung: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 24.dp), Arrangement.spacedBy(8.dp)) {
        Text(tieuDe, style = MaterialTheme.typography.titleLarge)
        noiDung()
    }
}

@Composable
fun DongBam(bam: () -> Unit, noiDung: @Composable RowScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = bam)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 10.dp),
            Arrangement.spacedBy(16.dp), Alignment.CenterVertically,
        ) { noiDung() }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
fun ChuHan(chu: String, co: Int = 20, mau: Color = Color.Unspecified) =
    Text(chu, color = mau, fontFamily = LocalPhongHan.current, fontWeight = FontWeight.SemiBold, fontSize = co.sp, lineHeight = (co * 1.5).sp)

/** Lời giảng đứng trước vì dễ hiểu nhất, rồi tới nguyên văn và bản dịch cổ. */
@Composable
fun LoiCo(l: DoanLoi) {
    val phu = MaterialTheme.colorScheme.onSurfaceVariant
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (l.giai.isNotEmpty()) Text(l.giai, style = MaterialTheme.typography.bodyLarge)
        if (l.han.isNotEmpty()) ChuHan(l.han)
        if (l.hanViet.isNotEmpty()) Text(l.hanViet, color = phu, style = MaterialTheme.typography.bodyMedium)
        if (l.ngoTatTo.isNotEmpty()) Text("Ngô Tất Tố dịch: ${l.ngoTatTo}", color = phu, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Đổi `**chữ**` thành chữ đậm. */
fun chuDam(s: String): AnnotatedString = buildAnnotatedString {
    s.split("**").forEachIndexed { i, doan ->
        if (i % 2 == 1) withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(doan) } else append(doan)
    }
}
