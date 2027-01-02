// Phần Bát Tự của tab Lá số: lối vào lập lá số, các lá số đã lưu, danh sách bài học; trang đọc một bài Bát Tự.
package vn.hockinhdich.view.battu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.BatTuController
import vn.hockinhdich.controller.HocBatTuController
import vn.hockinhdich.controller.MonLaSo
import vn.hockinhdich.model.battu.CanDoi
import vn.hockinhdich.model.battu.SinhBatTu
import vn.hockinhdich.view.CauHoiView
import vn.hockinhdich.view.ChuHan
import vn.hockinhdich.view.DauLaSo
import vn.hockinhdich.view.DauTrang
import vn.hockinhdich.view.DongBai
import vn.hockinhdich.view.DongBam
import vn.hockinhdich.view.Muc
import vn.hockinhdich.view.tuvi.TieuDeNhom

@Composable
fun ManBatTu(
    c: BatTuController, hoc: HocBatTuController, cuon: LazyListState, chonMon: (MonLaSo) -> Unit, moNhap: () -> Unit, moLaSo: (Long) -> Unit, moBai: (String) -> Unit,
) {
    DisposableEffect(c) { onDispose { c.boHoanTac() } }
    Column(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.weight(1f), cuon) {
            item { DauLaSo(MonLaSo.BAT_TU, "Viết ngày giờ sinh thành tám chữ, xem ngũ hành thừa thiếu và học cách tự luận.", chonMon) }
            item {
                DongBam(moNhap) {
                    ChuHan("八字", 26, MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f)) {
                        Text("Lập lá số Bát Tự", style = MaterialTheme.typography.titleMedium)
                        Text("Cần ngày sinh, giới tính; không rõ giờ vẫn lập được", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (c.danhSach.isNotEmpty()) item { TieuDeNhom("Lá số đã lưu") }
            items(c.danhSach, key = { it.id }) { p ->
                DongBam({ moLaSo(p.id) }) {
                    Column(Modifier.weight(1f)) {
                        Text(p.ten.ifEmpty { "Lá số không tên" }, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                        Text(moTa(p), style = MaterialTheme.typography.bodyMedium)
                    }
                    TextButton({ c.xoa(p) }) { Text("Xóa") }
                }
            }
            item { TieuDeNhom("Bài học Bát Tự") }
            items(hoc.bai, key = { it.id }) { b ->
                DongBam({ moBai(b.id) }) {
                    Text("${b.thuTu}", Modifier.width(26.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                    Text(b.tieuDe, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    if (b.id in hoc.baiXong) Text("Đã xong", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (c.vuaXoa != null) Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(horizontal = 16.dp, vertical = 4.dp),
            Arrangement.SpaceBetween, Alignment.CenterVertically,
        ) {
            Text("Đã xóa một lá số")
            TextButton(c::hoanTac) { Text("Hoàn tác") }
        }
    }
}

internal fun moTa(p: SinhBatTu): String {
    val gio = p.phut?.let { "${it / 60} giờ ${(it % 60).toString().padStart(2, '0')}" } ?: "không rõ giờ"
    return "${if (p.nam) "Nam" else "Nữ"}, ${p.ngay.dayOfMonth}/${p.ngay.monthValue}/${p.ngay.year}, $gio"
}

@Composable
fun ManBaiBatTu(c: HocBatTuController, id: String, quayLai: () -> Unit, moBai: (String) -> Unit) {
    val b = c.bai(id)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        DauTrang(b.tieuDe, quayLai)
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
            b.noiDung.split("\n").filter { it.isNotBlank() }.forEach { d ->
                when (d) {
                    "!la-so" -> BangBatTu(c.laSoMau, null, null)
                    "!nam-hanh" -> ThanhNamHanh(CanDoi(c.laSoMau).phanHanh)
                    "!dai-van" -> DayDaiVan(c.laSoMau, null, null, null)
                    else -> DongBai(d)
                }
            }
        }
        Muc("Ôn tập") { b.cauHoi.forEachIndexed { i, h -> CauHoiView(h, c.luaChon(id, i)) { c.traLoi(id, i, it) } } }
        c.baiSau(id)?.let { sau -> Button({ moBai(sau.id) }, Modifier.padding(16.dp)) { Text("Bài sau: ${sau.tieuDe}") } }
    }
}
