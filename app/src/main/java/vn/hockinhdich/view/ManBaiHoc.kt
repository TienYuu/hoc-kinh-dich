// Bài học: danh sách ba nhóm bài, trang đọc bài kèm câu hỏi, và màn hình thẻ ghi nhớ.
package vn.hockinhdich.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.HocController
import vn.hockinhdich.model.BaiHoc

@Composable
fun ManBaiHoc(c: HocController, cuon: LazyListState, moBai: (String) -> Unit, moOnTap: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), cuon) {
        item {
            DauTrang("Bài học") {
                Text("Đã xong ${c.baiXong.size} trong 30 bài, thuộc ${c.soThuoc} trong 64 quẻ.", color = SonMai.chu)
            }
        }
        item {
            val n = c.soTheCanOn()
            DongBam(moOnTap) {
                ChuHan("溫", 26, MaterialTheme.colorScheme.primary)
                Column(Modifier.weight(1f)) {
                    Text("Ôn tập 64 quẻ", style = MaterialTheme.typography.titleMedium)
                    Text(if (n == 0) "Hôm nay đã ôn xong" else "$n thẻ cho hôm nay", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        c.nhom.forEach { (ten, bai) ->
            item { Text(ten, Modifier.padding(16.dp, 24.dp, 16.dp, 8.dp), style = MaterialTheme.typography.titleLarge) }
            items(bai, key = { it.id }) { b ->
                DongBam({ moBai(b.id) }) {
                    Text("${b.thuTu}", Modifier.width(26.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                    Text(b.tieuDe, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    if (b.id in c.baiXong) Text("Đã xong", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun ManDocBai(c: HocController, id: String, quayLai: () -> Unit, moBai: (String) -> Unit) {
    val b = c.bai(id)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        DauTrang(b.tieuDe, quayLai)
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) { VanBan(b.noiDung) }
        Muc("Ôn tập") { b.cauHoi.indices.forEach { CauHoiView(c, b, it) } }
        c.baiSau(id)?.let { sau -> Button({ moBai(sau.id) }, Modifier.padding(16.dp)) { Text("Bài sau: ${sau.tieuDe}") } }
    }
}

/** Nội dung bài gồm đoạn văn, danh sách "- " và "1. ", cách nhau bằng dòng trống. */
@Composable
private fun VanBan(noiDung: String) {
    val muc = Regex("^(-|\\d+\\.) (.*)$")
    noiDung.split("\n").filter { it.isNotBlank() }.forEach { d ->
        val m = muc.find(d)
        if (m == null) Text(chuDam(d), style = MaterialTheme.typography.bodyLarge)
        else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (m.groupValues[1] == "-") "•" else m.groupValues[1], Modifier.width(22.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyLarge)
            Text(chuDam(m.groupValues[2]), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun CauHoiView(c: HocController, b: BaiHoc, cau: Int) {
    val h = b.cauHoi[cau]
    val chon = c.luaChon(b.id, cau)
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp), Arrangement.spacedBy(8.dp)) {
        Text(h.hoi, style = MaterialTheme.typography.titleMedium)
        h.phuongAn.forEachIndexed { i, p ->
            val dung = chon != null && i == h.dung
            val sai = chon == i && i != h.dung
            Text(
                p + if (dung) "  (đúng)" else if (sai) "  (chưa đúng)" else "",
                Modifier.fillMaxWidth()
                    .background(if (dung) Color(0xFF1D6B3A) else if (sai) SonMai.nen else MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(8.dp))
                    .clickable { c.traLoi(b.id, cau, i) }.heightIn(min = 48.dp).padding(14.dp),
                color = if (dung || sai) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge,
            )
        }
        if (chon != null) Text(h.giaiThich, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun ManOnTap(c: HocController, quayLai: () -> Unit) {
    val q = c.theDangHoi
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        DauTrang(if (q == null) "Hôm nay đã ôn xong" else "Đây là quẻ nào?", quayLai) {
            if (q != null) Text("Còn ${c.conLai} thẻ", color = SonMai.chu)
        }
        if (q == null) {
            Text("Thẻ nào nhớ sẽ quay lại sau 1, 3, 7, 14 rồi 30 ngày. Bạn quay lại vào ngày mai nhé.", Modifier.padding(16.dp), style = MaterialTheme.typography.bodyLarge)
            return@Column
        }
        Column(Modifier.fillMaxWidth().padding(24.dp), Arrangement.spacedBy(16.dp), Alignment.CenterHorizontally) {
            if (!c.daLat) {
                HinhQue(q.hao, 180.dp, MaterialTheme.colorScheme.primary)
                Button(c::lat, Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Xem đáp án") }
            } else {
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                    HinhQue(q.hao, 72.dp, MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f)) {
                        Text("${q.so}. ${q.tenDayDu}", style = MaterialTheme.typography.titleLarge)
                        Text(q.cauNho, style = MaterialTheme.typography.bodyLarge)
                    }
                    ChuHan(q.chuHan, 32)
                }
                remember(q.so) { c.tranh(q.so) }?.let { TranhView(it, Modifier.clip(RoundedCornerShape(12.dp))) }
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
                    OutlinedButton({ c.danhGia(false) }, Modifier.weight(1f).heightIn(min = 56.dp)) { Text("Chưa nhớ") }
                    Button({ c.danhGia(true) }, Modifier.weight(1f).heightIn(min = 56.dp)) { Text("Đã nhớ") }
                }
            }
        }
    }
}
