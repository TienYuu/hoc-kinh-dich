// Trang một lá số: khung 12 cung, tổng luận, luận từng cung kèm lý do, luận vận năm.
package vn.hockinhdich.view.tuvi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.PhanLuan
import vn.hockinhdich.controller.TuViController
import vn.hockinhdich.model.tuvi.LaSo
import vn.hockinhdich.model.tuvi.LuanCung
import vn.hockinhdich.model.tuvi.LyDo
import vn.hockinhdich.view.ChuHan
import vn.hockinhdich.view.DauTrang
import vn.hockinhdich.view.Muc
import vn.hockinhdich.view.SonMai
import vn.hockinhdich.view.chuDam

@Composable
fun ManXemLaSo(c: TuViController, id: Long, quayLai: () -> Unit, sua: () -> Unit) {
    val l = c.laSo(id) ?: return
    remember(id) { c.moXem(id) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        DauTrang(l.nguoi.ten.ifEmpty { "Lá số" }, quayLai) {
            Text(moTa(l.nguoi), color = SonMai.chu)
        }
        LuoiLaSo(l, if (c.phan == PhanLuan.VAN) c.luanVan(l).han.daiVan else l.theo(c.chon)) { c.chonCung(it.chucNang) }
        Text("Chạm một ô để đọc cung ấy. Ô viền vàng là các cung chiếu về. Chữ cạnh sao: M miếu, V vượng, Đ đắc, B bình, H hãm. Số ở đáy ô là tuổi vào đại vận.", Modifier.padding(16.dp, 12.dp), style = MaterialTheme.typography.bodyMedium)
        PrimaryTabRow(c.phan.ordinal) {
            PhanLuan.entries.forEach { p -> Tab(p == c.phan, { c.phan = p }, text = { Text(p.ten, style = MaterialTheme.typography.labelLarge) }) }
        }
        when (c.phan) {
            PhanLuan.TONG -> c.tongLuan(l).forEach { d -> Muc(d.tieuDe) { d.cau.forEach { Doan(it) } } }
            PhanLuan.CUNG -> TungCung(c, l)
            PhanLuan.VAN -> VanHan(c, l)
        }
        Column(Modifier.padding(16.dp, 24.dp), Arrangement.spacedBy(8.dp)) {
            Text(
                "Sao an theo lối phổ biến ở Việt Nam, gần với sách Tử Vi Đẩu Số Tân Biên. Ba mức Thuận, Vừa, Cần gắng là thang do app đặt cho dễ đọc, không có trong sách cổ. " +
                    "Tử Vi là vốn văn hóa để học và tự ngẫm, chưa được khoa học chứng minh, nên đừng dựa vào đây để quyết định việc lớn.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
            )
            TextButton({ c.batDauNhap(l.nguoi); sua() }) { Text("Sửa ngày giờ sinh") }
        }
    }
}

@Composable
internal fun Doan(s: String) = Text(chuDam(s), style = MaterialTheme.typography.bodyLarge)

/** Hộp nêu mức và câu tóm tắt của một cung hoặc một năm. */
@Composable
internal fun HopMuc(muc: String, chu: String, khuyen: String) = Column(
    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(12.dp)).padding(16.dp), Arrangement.spacedBy(8.dp),
) {
    Text(muc, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
    if (chu.isNotEmpty()) Doan(chu)
    Doan("**Nên làm:** $khuyen")
}

@Composable
private fun TungCung(c: TuViController, l: LaSo) {
    val x = c.luanCung(l, c.chon)
    Muc("Cung ${x.nghia.ten}, ở ${x.cung.chi.ten}") {
        ChuHan(x.nghia.han, 24, MaterialTheme.colorScheme.primary)
        HopMuc(x.muc.ten, x.tomTat, x.khuyen)
        Text(x.nghia.cachDoc, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
    Muc("Chính tinh") {
        x.loiSao.forEach { s ->
            Text("${s.sao.ten}, hành ${s.nghia.hanh}" + (s.sao.sang?.let { ", ${it.ten}" } ?: "") + if (s.muon) ", sao mượn" else "", style = MaterialTheme.typography.titleMedium)
            ChuHan(s.nghia.han)
            Doan(s.taiCung)
            Doan(s.nghia.tinh + (s.doSang?.let { " $it" } ?: ""))
        }
    }
    Muc("Vì sao chấm ${x.muc.ten.lowercase()}") { CacLyDo(x) }
    Muc("Các sao nhỏ trong cung") {
        x.cung.phuTinh.forEach { s -> c.phuTinh(s.ten)?.let { Doan("**${s.ten}:** ${it.nghia}") } }
        Doan("**Vòng Tràng Sinh, ${x.cung.trangSinh}:** ${c.trangSinh(x.cung.trangSinh)}")
    }
}

@Composable
private fun CacLyDo(x: LuanCung) = x.lyDo.forEach { DongLyDo(it) }

@Composable
internal fun DongLyDo(d: LyDo) = Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
    val dau = if (d.diem > 0) "+${d.diem}" else if (d.diem < 0) "−${-d.diem}" else "0"
    Text(dau, Modifier.width(30.dp), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
    Text(d.chu, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun VanHan(c: TuViController, l: LaSo) {
    val v = c.luanVan(l)
    val h = v.han
    Row(Modifier.fillMaxWidth().padding(16.dp, 16.dp, 16.dp, 0.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        OutlinedButton({ c.doiNam(l, -1) }) { Text("Năm trước") }
        Text("${h.nam}\n${h.canChi}", textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
        OutlinedButton({ c.doiNam(l, 1) }) { Text("Năm sau") }
    }
    Muc("Năm ${h.nam}, ${h.tuoi} tuổi âm") {
        HopMuc(v.muc.ten, "", v.khuyen)
        v.nam.forEach { Doan(it) }
    }
    val d = v.daiVan
    if (d == null) Muc("Đại vận") { Doan("Chưa tới tuổi vào đại vận đầu. Vận đầu bắt đầu lúc ${l.cuc.so} tuổi âm.") }
    else Muc("Đại vận ${d.cung.daiVan} đến ${d.cung.daiVan + 9} tuổi, ở ${d.nghia.ten}") {
        HopMuc(d.muc.ten, "Đọc cung này như cung Mệnh tạm trong mười năm. " + d.tomTat, d.khuyen)
        CacLyDo(d)
    }
}
