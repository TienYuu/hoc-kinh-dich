// Trang đọc một bài: văn bản, bảng quẻ mẫu, tranh, câu hỏi và lời giải mở sau.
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.HocController
import vn.hockinhdich.controller.KetQua
import vn.hockinhdich.model.CauHoi

@Composable
fun ManDocBai(c: HocController, id: String, quayLai: () -> Unit, moBai: (String) -> Unit, moQue: (Int) -> Unit) {
    val b = c.bai(id)
    val giai = b.loiGiai
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        DauTrang(b.tieuDe, quayLai)
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) { NoiDungBai(c, id, b.noiDung, moQue) }
        Muc(if (giai == null) "Ôn tập" else "Tự đoán trước") {
            b.cauHoi.forEachIndexed { i, h -> CauHoiView(h, c.luaChon(id, i)) { c.traLoi(id, i, it) } }
        }
        if (giai != null) {
            if (c.daMoLoiGiai(id)) Muc("Lời giải") { NoiDungBai(c, id, giai, moQue) }
            else Button({ c.moLoiGiai(id) }, Modifier.fillMaxWidth().padding(16.dp).heightIn(min = 56.dp)) { Text("Mở lời giải") }
        }
        if (giai == null || c.daMoLoiGiai(id)) c.baiSau(id)?.let { sau ->
            Button({ moBai(sau.id) }, Modifier.padding(16.dp)) { Text("Bài sau: ${sau.tieuDe}") }
        }
    }
}

/** Nội dung bài gồm đoạn văn, danh sách "- " và "1. ", và các dòng lệnh bắt đầu bằng "!" (xem dong_goi.py). */
@Composable
private fun NoiDungBai(c: HocController, id: String, noiDung: String, moQue: (Int) -> Unit) {
    val muc = Regex("^(-|\\d+\\.) (.*)$")
    noiDung.split("\n").filter { it.isNotBlank() }.forEach { d ->
        val m = muc.find(d)
        when {
            d == "!bang" -> c.viDu(id)?.let { BangViDu(it, moQue) }
            d == "!luan" -> c.viDu(id)?.let { LuanViDu(it) }
            d.startsWith("!tranh ") -> LuoiTranh(c, d.removePrefix("!tranh ").split(",").map { it.toInt() }, moQue)
            m == null -> Text(chuDam(d), style = MaterialTheme.typography.bodyLarge)
            else -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (m.groupValues[1] == "-") "•" else m.groupValues[1], Modifier.width(22.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyLarge)
                Text(chuDam(m.groupValues[2]), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

/** Quẻ mẫu trình bày giống đầu trang kết quả; gieo xu thì kèm bảng sáu hào, Mai Hoa thì kèm quẻ hỗ. */
@Composable
private fun BangViDu(k: KetQua, moQue: (Int) -> Unit) {
    val t = k.thoiDiem
    Column(
        Modifier.fillMaxWidth().background(SonMai.nen, RoundedCornerShape(12.dp)).padding(16.dp), Arrangement.spacedBy(8.dp),
    ) {
        Text(k.luot.cauHoi, color = SonMai.chu, style = MaterialTheme.typography.titleLarge)
        Text(
            "${k.luot.cach.ten}, ${k.luot.luc.format(dinhDangLuc)}. Ngày ${t.canChiNgay}, tháng ${t.chiThangTiet.ten}.",
            Modifier.padding(bottom = 8.dp), color = SonMai.chu, style = MaterialTheme.typography.bodyMedium,
        )
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
            val rong = if (k.maiHoa == null) 104.dp else 76.dp
            HinhVaTen("Bản quái", k.ban.tomTat, k.luot.dong, Modifier.weight(1f), moQue, rong)
            if (k.maiHoa != null) HinhVaTen("Quẻ hỗ", k.ho, emptyList(), Modifier.weight(1f), moQue, rong)
            k.bien?.let { HinhVaTen("Quẻ biến", it.tomTat, emptyList(), Modifier.weight(1f), moQue, rong) }
        }
    }
    k.bang?.let { BangLucHaoView(it) }
}

@Composable
private fun LuanViDu(k: KetQua) {
    Column(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(12.dp)).padding(16.dp), Arrangement.spacedBy(8.dp),
    ) {
        Text("App chấm: ${k.luan.muc.ten.lowercase()}", style = MaterialTheme.typography.titleLarge)
        LyDoView(k.luan, k.luot.viec)
    }
}

@Composable
private fun LuoiTranh(c: HocController, cacQue: List<Int>, moQue: (Int) -> Unit) {
    cacQue.chunked(2).forEach { hang ->
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
            hang.forEach { so ->
                val q = c.tomTat(so)
                Column(Modifier.weight(1f).clickable { moQue(so) }.padding(bottom = 8.dp), Arrangement.spacedBy(8.dp)) {
                    remember(so) { c.tranh(so) }?.let { TranhView(it, Modifier.clip(RoundedCornerShape(8.dp))) }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        HinhQue(q.hao, 30.dp, MaterialTheme.colorScheme.primary)
                        Text("$so. ${q.tenDayDu}", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

/** Một câu hỏi và các phương án; [chon] null là chưa trả lời. Dùng chung cho bài học và quiz. */
@Composable
fun CauHoiView(h: CauHoi, chon: Int?, bam: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp), Arrangement.spacedBy(8.dp)) {
        Text(h.hoi, style = MaterialTheme.typography.titleMedium)
        h.phuongAn.forEachIndexed { i, p ->
            val dung = chon != null && i == h.dung
            val sai = chon == i && i != h.dung
            Text(
                p + if (dung) "  (đúng)" else if (sai) "  (chưa đúng)" else "",
                Modifier.fillMaxWidth()
                    .background(if (dung) Color(0xFF1D6B3A) else if (sai) SonMai.nen else MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(8.dp))
                    .clickable { bam(i) }.heightIn(min = 48.dp).padding(14.dp),
                color = if (dung || sai) Color.White else MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge,
            )
        }
        if (chon != null) Text(h.giaiThich, style = MaterialTheme.typography.bodyMedium)
    }
}
