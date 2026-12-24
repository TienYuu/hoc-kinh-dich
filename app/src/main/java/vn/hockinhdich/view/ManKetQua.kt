// Màn hình kết quả: kết luận trước, rồi lý do, lời cần đọc, bảng Lục Hào hoặc Thể Dụng, ghi chú.
package vn.hockinhdich.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.format.DateTimeFormatter
import vn.hockinhdich.controller.KetQua
import vn.hockinhdich.controller.KetQuaController
import vn.hockinhdich.model.DungThan
import vn.hockinhdich.model.Muc as MucKetLuan
import vn.hockinhdich.model.Nhom
import vn.hockinhdich.model.QueMaiHoa
import vn.hockinhdich.model.QueTomTat
import vn.hockinhdich.model.Viec

internal val dinhDangLuc: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm, d/M/yyyy")

@Composable
fun ManKetQua(c: KetQuaController, id: Long, quayLai: () -> Unit, moQue: (Int) -> Unit) {
    val k = c.xem(id)
    if (k == null) {
        DauTrang("Lượt gieo này đã bị xóa", quayLai)
        return
    }
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())) {
        DauKetQua(k, quayLai, moQue)
        KetLuanVaLyDo(k)
        if (k.bang != null) ChonDungThan(c, k)
        CanDoc(k)
        k.bang?.let { BangLucHaoView(it) }
        k.maiHoa?.let { TheDungView(it) }
        GhiChu(c, k)
        Muc("Đọc thêm") {
            Text(ganThuatNgu(listOf("Quẻ hỗ, diễn biến ở giữa: ${k.ho.tenDayDu}. ${k.ho.cauNho}"))[0], style = MaterialTheme.typography.bodyLarge)
            listOfNotNull(k.ban.tomTat, k.bien?.tomTat, k.ho).distinct().forEach { q ->
                TextButton({ moQue(q.so) }) { Text("Mở quẻ ${q.tenDayDu}") }
            }
        }
        Text(
            "Lời luận do app tính theo quy tắc trong phần Bài học, dùng để học và suy ngẫm." +
                if (k.luot.viec == Viec.SUC_KHOE) " Việc sức khỏe hãy hỏi bác sĩ, quẻ không thay cho khám bệnh." else "",
            Modifier.padding(16.dp).padding(bottom = 24.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun DauKetQua(k: KetQua, quayLai: () -> Unit, moQue: (Int) -> Unit) {
    val l = k.luot
    DauTrang(l.cauHoi.ifEmpty { l.viec.ten }, quayLai) {
        val t = k.thoiDiem
        Text(
            "${l.cach.ten}, ${l.luc.format(dinhDangLuc)}. Ngày ${t.canChiNgay}, tháng ${t.chiThangTiet.ten}.",
            Modifier.padding(top = 4.dp, bottom = 16.dp), color = SonMai.chu, style = MaterialTheme.typography.bodyMedium,
        )
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp)) {
            HinhVaTen("Bản quái", k.ban.tomTat, l.dong, Modifier.weight(1f), moQue)
            if (k.bien != null) HinhVaTen("Quẻ biến", k.bien.tomTat, emptyList(), Modifier.weight(1f), moQue)
            else Text("Không có hào động, nên không có quẻ biến.", Modifier.weight(1f), color = SonMai.chu, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun HinhVaTen(nhan: String, q: QueTomTat, dong: List<Int>, modifier: Modifier, moQue: (Int) -> Unit) {
    Column(modifier, Arrangement.spacedBy(6.dp)) {
        OThuatNgu(nhan, MaterialTheme.typography.bodyMedium, SonMai.chu)
        HinhQue(q.hao, 104.dp, SonMai.chu, dong = dong, vachDong = SonMai.vang, dauDong = SonMai.nen)
        TextButton({ moQue(q.so) }, shape = RectangleShape, contentPadding = PaddingValues(0.dp)) {
            Text("${q.so}. ${q.tenDayDu}", color = SonMai.vang, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun KetLuanVaLyDo(k: KetQua) {
    Muc(k.luan.muc.ten) {
        val cau = listOf(k.luan.tomTat, "**Đọc chung với lời quẻ:** ${k.tongHop}", "**Thời gian:** ${k.luan.thoiGian}")
        val (tomTat, tongHop, thoiGian) = ganThuatNgu(cau)
        Text(tomTat, style = MaterialTheme.typography.titleMedium)
        Text(tongHop, style = MaterialTheme.typography.bodyLarge)
        Text(chuDam("**${k.luot.viec.ten}:** ${k.goiY.trimEnd('.')}."), style = MaterialTheme.typography.bodyLarge)
        Text(thoiGian, style = MaterialTheme.typography.bodyLarge)
        Text(
            "Chạm vào từ gạch chân để xem giải thích.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Muc("Vì sao luận như vậy") {
        val chu = ganThuatNgu(k.luan.lyDo.map { it.chu })
        val nhieuNhom = k.luan.lyDo.distinctBy { it.nhom }.size > 1
        k.luan.lyDo.forEachIndexed { i, y ->
            if (nhieuNhom && (i == 0 || k.luan.lyDo[i - 1].nhom != y.nhom)) {
                val ten = if (y.nhom == Nhom.VIEC) "Riêng việc ${k.luot.viec.ten.lowercase()}" else y.nhom.ten
                Text(ten, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (y.diem > 0) "+${y.diem}" else if (y.diem < 0) "−${-y.diem}" else "•", Modifier.width(28.dp),
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(chu[i], Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            }
        }
        val tong = k.luan.tongDiem
        Text(
            "Tổng ${if (tong > 0) "+" else if (tong < 0) "−" else ""}${kotlin.math.abs(tong)}. " +
                "Từ +${MucKetLuan.TU_THUAN} trở lên là thuận, từ −${-MucKetLuan.DEN_KHO} trở xuống là khó. Cách chấm điểm này là của app, để dễ cộng các lực.",
            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun ChonDungThan(c: KetQuaController, k: KetQua) {
    Muc("Đổi dụng thần") {
        Text(
            ganThuatNgu(listOf(if (k.luot.viec == Viec.TINH_CAM) "App lấy hào Ứng làm người kia. Theo sách cổ, hỏi về vợ hoặc bạn gái thì chọn Thê Tài, chồng hoặc bạn trai thì chọn Quan Quỷ."
            else "Dụng thần là hào đại diện cho điều bạn hỏi. Chọn hào khác nếu nó sát câu hỏi của bạn hơn."))[0],
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    FlowRow(Modifier.padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
        DungThan.entries.forEach { d -> FilterChip(d == k.luot.dungThan, { c.chonDungThan(k.luot.id, d) }, { Text(d.ten) }) }
    }
}

@Composable
private fun CanDoc(k: KetQua) {
    Muc("Lời cần đọc") {
        val n = k.luot.dong.size
        Text(
            ganThuatNgu(listOf(if (n == 0) "Không có hào động nên đọc lời quẻ." else "Có $n hào động. Theo quy tắc của Chu Hy thì đọc đoạn dưới đây${if (k.cacLoi.size > 1) ", đoạn đầu là chính" else ""}."))[0],
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        k.tranh?.let { TranhView(it, Modifier.clip(RoundedCornerShape(8.dp))) }
        k.cacLoi.forEach { l ->
            Column(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(8.dp)).padding(16.dp),
                Arrangement.spacedBy(6.dp),
            ) {
                Text(if (l.chinh) l.tieuDe else "${l.tieuDe}, đọc kèm", style = MaterialTheme.typography.titleMedium)
                LoiCo(l.loi)
            }
        }
        Text(chuDam("**Tự hỏi mình:** ${k.ban.tuHoi}"), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun TheDungView(q: QueMaiHoa) {
    Muc("Loại tượng để đoán cụ thể hơn") {
        val vai = listOf("Thể, là bạn" to q.the, "Dụng, là sự việc" to q.dung, "Dụng biến, là kết cục" to q.dungBien)
        val chu = ganThuatNgu(vai.map { (v, x) -> "**$v.** ${x.tuong}; ${x.nguoi.lowercase()}; ${x.coThe.lowercase()}; hướng ${x.huong.lowercase()}." })
        vai.forEachIndexed { i, (_, x) ->
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.Top) {
                Text("${x.ten}\n${x.hanh.ten}", Modifier.width(64.dp), style = MaterialTheme.typography.titleMedium)
                Text(
                    chu[i],
                    Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
private fun GhiChu(c: KetQuaController, k: KetQua) {
    Muc("Ghi chú của bạn") {
        OutlinedTextField(
            c.ghiChu(k.luot), { c.goGhiChu(k.luot.id, it) }, Modifier.fillMaxWidth(), minLines = 3,
            placeholder = { Text("Dự đoán của bạn, và sau này kết quả thật ra sao") },
        )
        Button({ c.luuGhiChu(k.luot.id) }, enabled = c.daSuaGhiChu(k.luot)) {
            Text(if (c.daSuaGhiChu(k.luot) || k.luot.ghiChu.isEmpty()) "Lưu ghi chú" else "Đã lưu")
        }
    }
}
