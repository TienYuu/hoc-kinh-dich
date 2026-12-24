// Màn hình gieo quẻ: nhập câu hỏi, chọn việc và cách gieo, tung ba đồng xu hoặc lập Mai Hoa.
package vn.hockinhdich.view

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.GieoQueController
import vn.hockinhdich.model.CachGieo
import vn.hockinhdich.model.LanGieo
import vn.hockinhdich.model.Viec

@Composable
fun ManGieoQue(c: GieoQueController) {
    Column(
        Modifier.fillMaxSize().background(SonMai.nen).statusBarsPadding().imePadding().verticalScroll(rememberScrollState())
            .padding(vertical = 20.dp),
        Arrangement.spacedBy(16.dp),
    ) {
        Text("Bạn muốn hỏi gì?", le, color = SonMai.chu, style = MaterialTheme.typography.headlineMedium)
        O(c.cauHoi, { c.cauHoi = it }, "Viết một câu hỏi cụ thể", le.fillMaxWidth())
        HangChon("Hỏi về việc", Viec.entries, c.viec, { it.ten }) { c.viec = it }
        HangChon("Cách gieo", CachGieo.entries, c.cach, { it.ten }, c::chonCach)
        when (c.cach) {
            CachGieo.DONG_XU -> TungXu(c)
            CachGieo.MAI_HOA_GIO -> TheoGio(c)
            CachGieo.MAI_HOA_SO -> TheoSo(c)
        }
    }
}

private val le = Modifier.padding(horizontal = 16.dp)

@Composable
private fun <T> HangChon(nhan: String, ds: List<T>, dang: T, ten: (T) -> String, chon: (T) -> Unit) {
    Column {
        Text(nhan, le, color = SonMai.chu, style = MaterialTheme.typography.labelLarge)
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
            ds.forEach { x ->
                FilterChip(
                    x == dang, { chon(x) }, { Text(ten(x)) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = SonMai.nenChim, labelColor = SonMai.chu,
                        selectedContainerColor = SonMai.vang, selectedLabelColor = SonMai.chuTrenVang,
                    ),
                    border = null,
                )
            }
        }
    }
}

@Composable
private fun O(chu: String, doi: (String) -> Unit, goiY: String, modifier: Modifier, so: Boolean = false) = OutlinedTextField(
    chu, doi, modifier, placeholder = { Text(goiY) }, singleLine = so, maxLines = 4,
    keyboardOptions = if (so) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
    colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
        focusedTextColor = Color(0xFF241012), unfocusedTextColor = Color(0xFF241012),
        focusedPlaceholderColor = Color(0xFF634648), unfocusedPlaceholderColor = Color(0xFF634648),
        focusedBorderColor = SonMai.vang, unfocusedBorderColor = Color.Transparent, cursorColor = SonMai.nen,
    ),
)

@Composable
private fun NutVang(chu: String, bat: Boolean = true, bam: () -> Unit) = Button(
    bam, le.fillMaxWidth().heightIn(min = 56.dp), enabled = bat, shape = RoundedCornerShape(8.dp),
    colors = ButtonDefaults.buttonColors(
        containerColor = SonMai.vang, contentColor = SonMai.chuTrenVang,
        disabledContainerColor = SonMai.nenChim, disabledContentColor = Color(0xFFE5BDBB),
    ),
) { Text(chu, style = MaterialTheme.typography.titleMedium) }

@Composable
private fun TungXu(c: GieoQueController) {
    Row(le.fillMaxWidth(), Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
        repeat(3) { DongXu(c.xu?.get(it), c.cacLan.size) }
    }
    if (c.duSauHao) NutVang("Xem lời luận", bam = c::xemKetQua)
    else if (c.tuNhap) Column(le, Arrangement.spacedBy(8.dp)) {
        Text("Lần ${c.cacLan.size + 1}: bạn tung được mấy mặt ngửa?", color = SonMai.chu)
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
            (0..3).forEach { n ->
                Button(
                    { c.nhapSoNgua(n) }, Modifier.weight(1f).heightIn(min = 52.dp), shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(SonMai.vang, SonMai.chuTrenVang),
                ) { Text("$n", style = MaterialTheme.typography.titleMedium) }
            }
        }
    } else NutVang("Tung lần ${c.cacLan.size + 1} trong 6", bam = c::tung)
    CacVach(c.cacLan)
    Row(Modifier.padding(horizontal = 4.dp)) {
        if (!c.duSauHao) TextButton({ c.tuNhap = !c.tuNhap }) {
            Text(if (c.tuNhap) "Để app tung giúp" else "Tôi tung xu thật", color = SonMai.vang)
        }
        if (c.cacLan.isNotEmpty()) {
            if (c.tuNhap) TextButton(c::boLanCuoi) { Text("Bỏ lần cuối", color = SonMai.vang) }
            TextButton(c::gieoLai) { Text("Gieo lại từ đầu", color = SonMai.vang) }
        }
    }
}

/** Đồng xu lỗ vuông; mặt ngửa sáng có bốn chấm, mặt sấp tối và trơn. Mỗi lần tung xoay hai vòng. */
@Composable
private fun DongXu(ngua: Boolean?, lan: Int) {
    val goc by animateFloatAsState(lan * 720f, tween(650), label = "xoay")
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(76.dp).graphicsLayer { rotationY = goc; cameraDistance = 12 * density }) {
            val r = size.minDimension / 2
            val mat = if (ngua == false) Color(0xFFB07F2A) else SonMai.vang
            drawCircle(mat, r)
            drawCircle(SonMai.nenChim, r * 0.86f, style = Stroke(r * 0.06f))
            val lo = r * 0.5f
            drawRect(SonMai.nen, center - Offset(lo / 2, lo / 2), Size(lo, lo))
            if (ngua != false) for ((dx, dy) in listOf(0f to -1f, 0f to 1f, -1f to 0f, 1f to 0f))
                drawCircle(SonMai.nenChim, r * 0.11f, center + Offset(dx * r * 0.56f, dy * r * 0.56f))
        }
        Text(when (ngua) { null -> " "; true -> "Ngửa"; false -> "Sấp" }, color = SonMai.chu, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Sáu hàng, hào 1 ở dưới cùng, hiện dần theo từng lần tung. */
@Composable
private fun CacVach(lan: List<LanGieo>) {
    Column(le.fillMaxWidth(), Arrangement.spacedBy(6.dp)) {
        for (i in 5 downTo 0) Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Text("Hào ${i + 1}", Modifier.width(52.dp), color = SonMai.chu, style = MaterialTheme.typography.bodyMedium)
            val l = lan.getOrNull(i)
            Box(Modifier.weight(1f).height(16.dp).clip(RoundedCornerShape(2.dp)).background(if (l == null) SonMai.nenChim else Color.Transparent)) {
                if (l != null) Canvas(Modifier.fillMaxSize()) { veHao(l.duong, l.dong, 0f, size.height, if (l.dong) SonMai.vang else SonMai.chu, SonMai.nen) }
            }
            Text(
                if (l == null) "" else if (l.dong) "${l.ten}, động" else l.ten, Modifier.width(118.dp),
                color = if (l?.dong == true) SonMai.vang else SonMai.chu, style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (l?.dong == true) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}

@Composable
private fun TheoGio(c: GieoQueController) {
    val td = remember { c.thoiDiemNay() }
    val a = td.ngayAm
    Text(
        "Lập quẻ từ năm, tháng, ngày âm lịch và giờ lúc bạn bấm nút. Bây giờ là giờ ${td.chiGio.ten}, " +
            "ngày ${a.ngay} tháng ${a.thang}${if (a.nhuan) " nhuận" else ""} năm ${a.canChiNam}.",
        le, color = SonMai.chu, style = MaterialTheme.typography.bodyLarge,
    )
    NutVang("Lập quẻ ngay lúc này", bam = c::lapMaiHoa)
}

@Composable
private fun TheoSo(c: GieoQueController) {
    Text(
        "Nghĩ tới câu hỏi rồi ghi hai số đầu tiên hiện ra. Số thứ nhất làm quẻ trên, số thứ hai làm quẻ dưới.",
        le, color = SonMai.chu, style = MaterialTheme.typography.bodyLarge,
    )
    Row(le.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
        O(c.soTren, c::nhapSoTren, "Số thứ nhất", Modifier.weight(1f), so = true)
        O(c.soDuoi, c::nhapSoDuoi, "Số thứ hai", Modifier.weight(1f), so = true)
    }
    NutVang(if (c.duHaiSo) "Lập quẻ" else "Nhập hai số lớn hơn 0", c.duHaiSo, c::lapMaiHoa)
}
