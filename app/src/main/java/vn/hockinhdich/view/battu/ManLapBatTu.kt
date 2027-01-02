// Màn hình nhập ngày giờ sinh để lập lá số Bát Tự.
package vn.hockinhdich.view.battu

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
import vn.hockinhdich.controller.BatTuController
import vn.hockinhdich.model.LichAm
import vn.hockinhdich.model.battu.LapBatTu
import vn.hockinhdich.view.HangChon
import vn.hockinhdich.view.NutVang
import vn.hockinhdich.view.O
import vn.hockinhdich.view.SonMai

private val le = Modifier.padding(horizontal = 16.dp)

@Composable
fun ManLapBatTu(c: BatTuController, quayLai: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(SonMai.nen).statusBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
        Arrangement.spacedBy(16.dp),
    ) {
        Column(le) {
            TextButton(quayLai, Modifier.heightIn(min = 48.dp), shape = RectangleShape, contentPadding = PaddingValues(end = 16.dp)) { Text("← Quay lại", color = SonMai.vang) }
            Text(if (c.laSua) "Sửa lá số Bát Tự" else "Lập lá số Bát Tự", color = SonMai.chu, style = MaterialTheme.typography.headlineMedium)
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
        if (c.duSo) Loi(moTaNgay(c))
        HangChon("Giờ sinh", listOf(true, false), c.roGio, { if (it) "Biết giờ" else "Không rõ giờ" }) { c.roGio = it }
        if (c.roGio) {
            Row(le.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                O(c.gio, c::nhapGio, "Giờ, 0 đến 23", Modifier.weight(1f), so = true)
                O(c.phut, c::nhapPhut, "Phút", Modifier.weight(1f), so = true)
            }
            if (c.gioHong) Loi("Giờ từ 0 đến 23, phút từ 0 đến 59.")
            c.phutTrongNgay?.let { Loi("Giờ ${LapBatTu.chiGio(it).ten}.") }
        } else Loi("App sẽ lập ba trụ năm, tháng, ngày. Phần cân sức kém chắc hơn khi thiếu trụ giờ.")
        if (c.hoiGioTy) HangChon("Sinh sau 23 giờ", listOf(false, true), c.giuNgay, { if (it) "Giữ trụ ngày hôm ấy" else "Tính sang ngày sau" }) { c.giuNgay = it }
        c.nhacTiet?.let { Loi(it) }
        NutVang(
            when {
                c.duSo && c.ngayDuong == null -> "Không có ngày này"
                c.laNam == null -> "Chọn giới tính"
                !c.duSo -> "Nhập ngày sinh"
                c.gioHong -> "Xem lại giờ sinh"
                !c.duNhap -> "Nhập giờ sinh"
                else -> "Xem lá số"
            },
            c.duNhap, c::lap,
        )
        Loi("Nhập giờ Việt Nam. Ngày giờ sinh chỉ lưu trên máy này, app không gửi đi đâu.")
    }
}

@Composable
private fun Loi(s: String) = Text(s, le, color = SonMai.chu, style = MaterialTheme.typography.bodyLarge)

private fun moTaNgay(c: BatTuController): String {
    val d = c.ngayDuong ?: return if (c.nam.toInt() !in 1900..2100) "App nhận năm từ 1900 đến 2100." else "Không có ngày này trong lịch, hãy xem lại."
    val a = LichAm.doiSangAm(d)
    return "Dương lịch ${d.dayOfMonth}/${d.monthValue}/${d.year}, âm lịch ${a.ngay}/${a.thang}${if (a.nhuan) " nhuận" else ""} năm ${a.canChiNam}."
}
