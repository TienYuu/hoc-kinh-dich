// Trang một lá số Bát Tự: bảng bốn trụ, tổng luận, luận từng trụ, đại vận và từng năm kèm lý do.
package vn.hockinhdich.view.battu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.BatTuController
import vn.hockinhdich.controller.PhanBatTu
import vn.hockinhdich.model.battu.BatTu
import vn.hockinhdich.model.battu.SucNhatChu
import vn.hockinhdich.view.DauTrang
import vn.hockinhdich.view.Muc
import vn.hockinhdich.view.SonMai
import vn.hockinhdich.view.tuvi.Doan
import vn.hockinhdich.view.tuvi.DongLyDo
import vn.hockinhdich.view.tuvi.HopMuc

@Composable
fun ManXemBatTu(c: BatTuController, id: Long, quayLai: () -> Unit, sua: () -> Unit) {
    val b = c.laSo(id) ?: return
    remember(id) { c.moXem(id) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        DauTrang(b.nguoi.ten.ifEmpty { "Lá số Bát Tự" }, quayLai) { Text(moTa(b.nguoi), color = SonMai.chu) }
        BangBatTu(b, if (c.phan == PhanBatTu.TRU) c.truDangXem(b) else null, c::chonTru)
        Text(
            "Chạm một cột để đọc trụ ấy. Dưới mỗi chi là các can ẩn và tên thần của chúng, rồi tới chặng trường sinh và nạp âm.",
            Modifier.padding(16.dp, 12.dp), style = MaterialTheme.typography.bodyMedium,
        )
        c.nhacTiet(b)?.let { Text(it, Modifier.padding(16.dp, 0.dp, 16.dp, 12.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyLarge) }
        PrimaryTabRow(c.phan.ordinal) {
            PhanBatTu.entries.forEach { p -> Tab(p == c.phan, { c.phan = p }, text = { Text(p.ten, style = MaterialTheme.typography.labelLarge) }) }
        }
        when (c.phan) {
            PhanBatTu.TONG -> {
                Muc("Tỉ lệ năm hành") { ThanhNamHanh(c.canDoi(b).phanHanh) }
                c.tongLuan(b).forEach { d -> Muc(d.tieuDe) { d.cau.forEach { Doan(it) } } }
            }
            PhanBatTu.TRU -> c.luanTru(b).forEach { d -> Muc(d.tieuDe) { d.cau.forEach { Doan(it) } } }
            PhanBatTu.VAN -> VanHan(c, b)
        }
        Column(Modifier.padding(16.dp, 24.dp), Arrangement.spacedBy(8.dp)) {
            Text(
                "Trụ năm đổi ở Lập xuân, trụ tháng đổi theo tiết khí. Phần trăm, vượng nhược và ba mức Thuận, Vừa, Cần gắng là thang do app đặt cho dễ đọc, không có trong sách cổ. " +
                    "Bát Tự là vốn văn hóa để học và tự ngẫm, chưa được khoa học chứng minh, nên đừng dựa vào đây để quyết định việc lớn.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
            )
            TextButton({ c.batDauNhap(b.nguoi); sua() }) { Text("Sửa ngày giờ sinh") }
        }
    }
}

@Composable
private fun VanHan(c: BatTuController, b: BatTu) {
    val nam = c.namTrongTam(b)
    val van = b.vanCua(nam)
    val suc = remember(b) { c.canDoi(b).suc }
    Muc("Đại vận") {
        val k = b.khoiVan
        val tuoi = listOfNotNull("${k.nam} năm".takeIf { k.nam > 0 }, "${k.thang} tháng".takeIf { k.thang > 0 }).joinToString(" ").let { if (it.isEmpty()) "chưa đầy một tháng tuổi" else "được $it" }
        Doan("Đi ${if (b.thuan) "xuôi" else "ngược"} từ trụ tháng. Vận đầu bắt đầu khoảng tháng ${k.ngayVao.monthValue} năm ${k.ngayVao.year}, khi $tuoi.")
        if (suc == SucNhatChu.LECH_VUONG || suc == SucNhatChu.LECH_NHUOC) Doan("**Lưu ý:** lá số này lệch hẳn một phía, nhiều sách đọc dụng thần ngược lại, nên các mức dưới đây kém chắc.")
    }
    Column(Modifier.padding(top = 12.dp)) { DayDaiVan(b, van, { c.luanVan(b, it).muc }, c::chonVan) }
    if (van == null) Muc("Trước vận đầu") { Doan("Năm $nam chưa vào đại vận nào. Người xưa xem quãng này theo trụ tháng và hoàn cảnh gia đình.") }
    else c.luanVan(b, van).let { l ->
        Muc("Vận ${van.canChi}, ${van.tu} đến ${van.den}") {
            HopMuc(l.muc.ten, "", l.khuyen)
            l.lyDo.forEach { DongLyDo(it) }
        }
    }
    val l = c.luanNam(b)
    Row(Modifier.fillMaxWidth().padding(16.dp, 28.dp, 16.dp, 0.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        OutlinedButton({ c.doiNam(b, -1) }) { Text("Năm trước") }
        Text("$nam\n${l.canChi}", textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        OutlinedButton({ c.doiNam(b, 1) }) { Text("Năm sau") }
    }
    Muc("Năm $nam, ${b.tuoi(nam)} tuổi âm") {
        HopMuc(l.muc.ten, "", l.khuyen)
        l.lyDo.forEach { DongLyDo(it) }
        Text("Năm Bát Tự bắt đầu từ Lập xuân, khoảng ngày 4 tháng 2.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}
