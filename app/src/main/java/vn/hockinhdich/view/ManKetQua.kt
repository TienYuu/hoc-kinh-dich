// Màn hình kết quả: kết luận trước, rồi lý do, lời cần đọc, bảng Lục Hào hoặc Thể Dụng, ghi chú.
package vn.hockinhdich.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.unit.dp
import java.time.format.DateTimeFormatter
import vn.hockinhdich.controller.KetQua
import vn.hockinhdich.controller.KetQuaController
import vn.hockinhdich.model.DoiChieu
import vn.hockinhdich.model.DungThan
import vn.hockinhdich.model.Muc as MucKetLuan
import vn.hockinhdich.model.QueMaiHoa
import vn.hockinhdich.model.QueTomTat
import vn.hockinhdich.model.Viec

/** Bài "Đọc trang kết quả từng dòng". */
private const val BAI_DOC_KET_QUA = "thuc-hanh-01"

internal val dinhDangLuc: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm, d/M/yyyy")

@Composable
fun ManKetQua(c: KetQuaController, id: Long, quayLai: () -> Unit, moQue: (Int) -> Unit, moBai: (String) -> Unit) {
    val k = c.xem(id)
    if (k == null) {
        DauTrang("Lượt gieo này đã bị xóa", quayLai)
        return
    }
    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState())) {
        DauKetQua(k, quayLai, moQue)
        KetLuan(k, moBai)
        CanhTrenThe(k)
        Muc("Vì sao luận như vậy") { LyDoView(k.luan, k.luot.viec) }
        if (k.bang != null) ChonDungThan(c, k)
        CanDoc(k)
        LamKetQua(k)
        k.bang?.let { Muc("Bảng Lục Hào") { BangLucHaoView(it) } }
        k.maiHoa?.let { TheDungView(it) }
        ViecThat(c, k)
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
        HangThe {
            TheCoNhan("Bản quái", k.ban.tomTat, CoThe.VUA, moQue, l.dong)
            if (k.bien != null) TheCoNhan("Quẻ biến", k.bien.tomTat, CoThe.VUA, moQue)
            else Text("Không có hào động, nên không có quẻ biến.", Modifier.weight(1f), color = SonMai.chu, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Một thẻ trong [HangThe] trên nền đỏ, phía trên ghi vai của quẻ. Chạm vào thẻ thì mở trang quẻ. */
@Composable
internal fun RowScope.TheCoNhan(nhan: String, q: QueTomTat, co: CoThe, moQue: (Int) -> Unit, dong: List<Int> = emptyList()) {
    Column(Modifier.weight(1f).widthIn(max = co.rongNhat).fillMaxHeight(), Arrangement.spacedBy(6.dp)) {
        OThuatNgu(nhan, MaterialTheme.typography.bodyMedium, SonMai.chu)
        TheBai(q, co, Modifier.weight(1f), dong) { moQue(q.so) }
    }
}

/** Kể lại cảnh vẽ trên từng thẻ và ý của quẻ, để nhìn thẻ là nhớ được quẻ nói gì. */
@Composable
private fun CanhTrenThe(k: KetQua) {
    val lay = LocalTranh.current
    val the = listOfNotNull("Bản quái, tình hình lúc này" to k.ban.tomTat, k.bien?.let { "Quẻ biến, hướng đi tới" to it.tomTat })
    Muc(if (the.size > 1) "Hai thẻ nói gì" else "Thẻ bài nói gì") {
        the.forEach { (vai, q) ->
            Text(chuDam("**$vai: ${q.ten}.** ${lay(q.so)?.moTa.orEmpty()} Ý chính: ${q.cauNho}"), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun KetLuan(k: KetQua, moBai: (String) -> Unit) {
    Muc(k.luan.muc.ten) {
        val cau = listOf(k.luan.tomTat, "**Đọc chung với lời quẻ:** ${k.tongHop}", "**Thời gian:** ${k.luan.thoiGian}")
        val (tomTat, tongHop, thoiGian) = ganThuatNgu(cau)
        Text(tomTat, style = MaterialTheme.typography.titleMedium)
        Text(tongHop, style = MaterialTheme.typography.bodyLarge)
        Text(chuDam("**${k.luot.viec.ten}:** ${k.goiY}"), style = MaterialTheme.typography.bodyLarge)
        Text(thoiGian, style = MaterialTheme.typography.bodyLarge)
        Text(
            "Chạm vào từ gạch chân để xem giải thích.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TextButton({ moBai(BAI_DOC_KET_QUA) }, contentPadding = PaddingValues(0.dp)) { Text("Xem cách đọc trang này") }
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

/** Người dùng tự ghi việc thật, app so với lời luận. */
@Composable
private fun ViecThat(c: KetQuaController, k: KetQua) {
    val that = k.luot.thucTe
    Muc("Việc thật ra sao") {
        Text(
            if (that == null) "Khi việc đã ngã ngũ, quay lại đây chọn một mức. Đối chiếu nhiều lần là cách học luận quẻ nhanh nhất."
            else {
                val s = k.luan.muc.doiChieu(that)
                "App chấm ${k.luan.muc.ten.lowercase()}, việc thật ${that.tenThucTe.lowercase()}: ${s.ten.lowercase()}." +
                    if (s == DoiChieu.KHOP) "" else " Đọc lại phần Vì sao luận như vậy, tìm lý do nào bị xem nhẹ, rồi ghi vào ghi chú."
            }, style = MaterialTheme.typography.bodyLarge,
        )
    }
    FlowRow(Modifier.padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
        MucKetLuan.entries.forEach { m -> FilterChip(m == that, { c.ghiThucTe(k.luot.id, m) }, { Text(m.tenThucTe) }) }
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
