// Khung lá số 12 ô quanh một ô giữa: vẽ lá số thật, hoặc khung trống chỉ có địa chi để dạy bài.
package vn.hockinhdich.view.tuvi

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.hockinhdich.model.Chi
import vn.hockinhdich.model.tuvi.Cung
import vn.hockinhdich.model.tuvi.LaSo
import vn.hockinhdich.model.tuvi.LuanTuVi
import vn.hockinhdich.model.tuvi.SaoAn
import vn.hockinhdich.view.SonMai

/** Hàng và cột của từng chi, từ Tý tới Hợi: Tý ở hàng dưới, đi thuận chiều kim đồng hồ. */
private val CHO = listOf(3 to 2, 3 to 1, 3 to 0, 2 to 0, 1 to 0, 0 to 0, 0 to 1, 0 to 2, 0 to 3, 1 to 3, 2 to 3, 3 to 3)

/** Xếp 12 ô theo chi và một ô giữa. Hàng cao theo ô dài nhất, hai hàng giữa thêm phần cho ô giữa đủ chỗ. */
@Composable
private fun Khung(o: @Composable (Int) -> Unit, giua: @Composable () -> Unit) {
    Layout(
        { for (i in 0 until 12) Box(propagateMinConstraints = true) { o(i) }; Box(propagateMinConstraints = true) { giua() } },
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.outline).padding(1.dp),
    ) { ds, gioi ->
        val ke = 1.dp.roundToPx()
        val rong = (gioi.maxWidth - 3 * ke) / 4
        // Cột cuối nhận phần lẻ khi bề rộng không chia hết cho bốn.
        val rongCuoi = gioi.maxWidth - 3 * (rong + ke)
        val cao = IntArray(4) { h -> CHO.indices.filter { CHO[it].first == h }.maxOf { ds[it].maxIntrinsicHeight(rong) } }
        val thieu = ds[12].maxIntrinsicHeight(2 * rong + ke) - (cao[1] + cao[2] + ke)
        if (thieu > 0) { cao[1] += (thieu + 1) / 2; cao[2] += (thieu + 1) / 2 }
        val y = IntArray(4) { h -> (0 until h).sumOf { cao[it] + ke } }
        val dat = ds.take(12).mapIndexed { i, m -> m.measure(Constraints.fixed(if (CHO[i].second == 3) rongCuoi else rong, cao[CHO[i].first])) }
        val datGiua = ds[12].measure(Constraints.fixed(2 * rong + ke, cao[1] + cao[2] + ke))
        layout(gioi.maxWidth, y[3] + cao[3]) {
            dat.forEachIndexed { i, p -> p.place(CHO[i].second * (rong + ke), y[CHO[i].first]) }
            datGiua.place(rong + ke, y[1])
        }
    }
}

@Composable
fun KhungTrong() {
    Khung({ i ->
        Box(Modifier.background(MaterialTheme.colorScheme.surface).heightIn(min = 52.dp), Alignment.Center) {
            Text(Chi.entries[i].ten, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        }
    }) {
        Box(Modifier.background(MaterialTheme.colorScheme.surfaceContainer), Alignment.Center) {
            Text("Đi theo chiều\nkim đồng hồ", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        }
    }
}

/** [chon] là cung đang xem; ba cung chiếu về cung ấy được viền. [bam] null là lá số chỉ để đọc. */
@Composable
fun LuoiLaSo(l: LaSo, chon: Cung?, bam: ((Cung) -> Unit)?) {
    val chieu = chon?.let { l.tuChinh(it).drop(1) }.orEmpty()
    Khung({ i -> l.cung[i].let { c -> OCung(c, c == chon, c in chieu, bam) } }) { OGiua(l) }
}

@Composable
private fun OCung(c: Cung, dangChon: Boolean, chieu: Boolean, bam: ((Cung) -> Unit)?) {
    val mau = MaterialTheme.colorScheme
    val chu = if (dangChon) SonMai.chuTrenVang else mau.onSurface
    val phu = if (dangChon) SonMai.chuTrenVang else mau.onSurfaceVariant
    val du = if (dangChon) SonMai.nen else mau.primary
    Column(
        Modifier.background(if (dangChon) SonMai.vang else mau.surface).then(if (chieu) Modifier.border(3.dp, SonMai.vang) else Modifier)
            .then(
                if (bam == null) Modifier
                else Modifier.clickable { bam(c) }.semantics { contentDescription = "Cung ${c.chucNang.ten}"; selected = dangChon }
            )
            .padding(5.dp).heightIn(min = 96.dp),
        Arrangement.spacedBy(1.dp),
    ) {
        ChuO(c.chucNang.ten + if (c.laThan) ", Thân" else "", du, dam = true)
        if (c.chinhTinh.isEmpty()) ChuO("vô chính diệu", phu)
        c.chinhTinh.forEach { ChuO("${it.ten} ${it.sang?.chu.orEmpty()}", chu, 12, dam = true); DauHoa(it, du) }
        val nho = c.phuTinh.filter { it.ten in HIEN }
        nho.filter { it.ten !in LuanTuVi.SAT }.forEach { ChuO(it.ten, chu); DauHoa(it, du) }
        nho.filter { it.ten in LuanTuVi.SAT }.forEach { ChuO(it.ten, du) }
        Spacer(Modifier.weight(1f))
        val che = listOfNotNull("Tuần".takeIf { c.tuan }, "Triệt".takeIf { c.triet })
        if (che.isNotEmpty()) ChuO(che.joinToString(", "), SonMai.chu, dam = true, nen = SonMai.nen)
        ChuO("${c.can.ten} ${c.chi.ten}", phu)
        ChuO("${c.trangSinh}, ${c.daiVan}", phu)
    }
}

private val HIEN = LuanTuVi.CAT + LuanTuVi.SAT + setOf("Thiên Mã", "Đào Hoa", "Hồng Loan")

@Composable
private fun DauHoa(s: SaoAn, mau: Color) {
    s.hoa?.let { ChuO(it.ten, mau, dam = true) }
}

@Composable
private fun ChuO(chu: String, mau: Color, co: Int = 11, dam: Boolean = false, nen: Color = Color.Transparent) = Text(
    chu, Modifier.background(nen), color = mau, fontSize = co.sp, lineHeight = (co + 3).sp, fontWeight = if (dam) FontWeight.Bold else FontWeight.Normal,
)

@Composable
private fun OGiua(l: LaSo) {
    val a = l.ngayAm
    Column(Modifier.background(SonMai.nen).padding(10.dp), Arrangement.spacedBy(4.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
        @Composable
        fun dong(s: String, dam: Boolean = false, mau: Color = SonMai.chu) =
            Text(s, color = mau, fontSize = 13.sp, lineHeight = 18.sp, textAlign = TextAlign.Center, fontWeight = if (dam) FontWeight.Bold else FontWeight.Normal)
        dong(l.nguoi.ten.ifEmpty { "Lá số" }, true, SonMai.vang)
        dong("${l.goc.amDuong}, năm ${l.goc.namSinh}", true)
        dong("Dương lịch ${l.nguoi.ngay.dayOfMonth}/${l.nguoi.ngay.monthValue}/${l.nguoi.ngay.year}")
        dong("Âm lịch ${a.ngay}/${a.thang}${if (a.nhuan) " nhuận" else ""}")
        dong("Giờ ${l.goc.gio.ten}")
        dong("Mệnh ${l.banMenh}")
        dong(l.cuc.ten)
    }
}
