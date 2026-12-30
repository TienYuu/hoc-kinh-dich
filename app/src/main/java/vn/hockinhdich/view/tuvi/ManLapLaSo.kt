// Màn hình nhập ngày giờ sinh để lập lá số Tử Vi.
package vn.hockinhdich.view.tuvi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.TuViController
import vn.hockinhdich.model.Chi
import vn.hockinhdich.view.HangChon
import vn.hockinhdich.view.NutVang
import vn.hockinhdich.view.O
import vn.hockinhdich.view.SonMai

private val le = Modifier.padding(horizontal = 16.dp)

/** Tên khoảng giờ theo số thứ tự ở [vn.hockinhdich.model.tuvi.NguoiSinh]. */
internal fun tenGio(i: Int): String = when (i) {
    0 -> "Tý, 0 đến 1 giờ"
    12 -> "Tý, 23 đến 24 giờ"
    else -> "${Chi.entries[i].ten}, ${2 * i - 1} đến ${2 * i + 1} giờ"
}

@Composable
fun ManLapLaSo(c: TuViController, quayLai: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(SonMai.nen).statusBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
        Arrangement.spacedBy(16.dp),
    ) {
        Column(le) {
            TextButton(quayLai, Modifier.heightIn(min = 48.dp), shape = RectangleShape, contentPadding = PaddingValues(end = 16.dp)) { Text("← Quay lại", color = SonMai.vang) }
            Text(if (c.laSua) "Sửa lá số" else "Lập lá số", color = SonMai.chu, style = MaterialTheme.typography.headlineMedium)
        }
        O(c.ten, { c.ten = it }, "Tên để nhớ, có thể bỏ trống", le.fillMaxWidth())
        HangChon("Giới tính", listOf(true, false), c.laNam, { if (it == true) "Nam" else "Nữ" }) { c.laNam = it }
        HangChon("Ngày sinh theo", listOf(false, true), c.amLich, { if (it) "Âm lịch" else "Dương lịch" }) { c.amLich = it; c.thangNhuan = false }
        Row(le.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
            O(c.ngay, c::nhapNgay, "Ngày", Modifier.weight(1f), so = true)
            O(c.thang, c::nhapThang, "Tháng", Modifier.weight(1f), so = true)
            O(c.nam, c::nhapNam, "Năm", Modifier.weight(1.3f), so = true)
        }
        if (c.amLich) HangChon("Tháng này là", listOf(false, true), c.thangNhuan, { if (it) "Tháng nhuận" else "Tháng thường" }) { c.thangNhuan = it }
        if (c.duSo) Text(moTaNgay(c), le, color = SonMai.chu, style = MaterialTheme.typography.bodyLarge)
        HangChon("Giờ sinh", (0..12).toList(), c.gio, { tenGio(it ?: 0) }) { c.gio = it }
        if (c.hoiNhuan) HangChon("Sinh sau ngày 15 tháng nhuận", listOf(false, true), c.nhuanChiaDoi, { if (it) "Tính sang tháng sau" else "Tính như tháng chính" }) { c.nhuanChiaDoi = it }
        if (c.hoiCanh) HangChon("Tuổi Canh, Hóa Khoa và Hóa Kỵ", listOf(false, true), c.canhAmKy, { if (it) "Đồng Khoa, Âm Kỵ" else "Âm Khoa, Đồng Kỵ" }) { c.canhAmKy = it }
        NutVang(
            when {
                c.duSo && c.ngayDuong == null -> "Không có ngày này"
                c.laNam == null -> "Chọn giới tính"
                !c.duSo -> "Nhập ngày sinh"
                c.gio == null -> "Chọn giờ sinh"
                else -> "Xem lá số"
            },
            c.duNhap, c::lap,
        )
        Text("Ngày giờ sinh chỉ lưu trên máy này, app không gửi đi đâu.", le, color = SonMai.chu, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun moTaNgay(c: TuViController): String {
    val d = c.ngayDuong ?: return if (c.nam.toInt() !in 1900..2100) "App nhận năm từ 1900 đến 2100." else "Không có ngày này trong lịch, hãy xem lại."
    val a = c.ngayAm ?: return ""
    return "Dương lịch ${d.dayOfMonth}/${d.monthValue}/${d.year}, âm lịch ${a.ngay}/${a.thang}${if (a.nhuan) " nhuận" else ""} năm ${a.canChiNam}" +
        if (c.gio == 12) ". Sinh sau 23 giờ nên tính ngày âm hôm sau." else "."
}
