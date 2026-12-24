// Quiz: màn chọn chủ đề, màn trả lời từng câu, màn điểm kèm các câu sai.
package vn.hockinhdich.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.QuizController
import vn.hockinhdich.model.CauQuiz
import vn.hockinhdich.model.ChuDeQuiz

@Composable
fun ManQuiz(c: QuizController, quayLai: () -> Unit, moBai: (String) -> Unit) {
    // Mỗi câu một vị trí cuộn riêng, để câu sau luôn bắt đầu từ đầu trang.
    key(c.bo, c.viTri) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            when {
                c.bo.isEmpty() -> ChonChuDe(c, quayLai)
                c.dangLam -> DangHoi(c, quayLai, moBai)
                else -> BangDiem(c, quayLai, moBai)
            }
        }
    }
}

@Composable
private fun ChonChuDe(c: QuizController, quayLai: () -> Unit) {
    DauTrang("Quiz", quayLai) { Text("Chọn số câu, rồi chạm vào một chủ đề để bắt đầu.", color = SonMai.chu) }
    Row(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
        QuizController.CAC_SO_CAU.forEach { n -> FilterChip(c.soCau == n, { c.soCau = n }, { Text("$n câu") }) }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    ChuDeQuiz.entries.forEach { cd ->
        DongBam({ c.batDau(cd) }) {
            Column(Modifier.weight(1f)) {
                Text(cd.ten, style = MaterialTheme.typography.titleMedium)
                Text(cd.moTa, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
            c.diemCua(cd)?.let {
                Column(horizontalAlignment = Alignment.End) {
                    Text("${it.caoNhat}%", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                    Text("cao nhất, ${it.soLan} lần", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
    Text(
        "Câu hỏi được tạo mới mỗi lần. Dạng nào bạn hay sai sẽ gặp nhiều hơn.",
        Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun DangHoi(c: QuizController, quayLai: () -> Unit, moBai: (String) -> Unit) {
    val q = c.cauDangHoi ?: return
    val chon = c.daChon
    DauTrang("Câu ${c.viTri + 1} trong ${c.bo.size}", quayLai) { Text("${c.chuDe?.ten}. Đúng ${c.soDung} câu.", color = SonMai.chu) }
    Column(Modifier.fillMaxWidth().padding(16.dp), Arrangement.spacedBy(16.dp)) {
        HinhCuaCau(q)
        CauHoiView(q.cau, chon, c::chon)
        if (chon != null) {
            Button(c::tiep, Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text(if (c.viTri + 1 < c.bo.size) "Câu tiếp" else "Xem điểm") }
            if (chon != q.cau.dung) DocLai(c, q, moBai)
        }
        TextButton(c::doiChuDe, Modifier.align(Alignment.CenterHorizontally)) { Text("Bỏ bộ này, chọn chủ đề khác") }
    }
}

@Composable
private fun HinhCuaCau(q: CauQuiz) {
    q.hao?.let { HinhQue(it, 128.dp, MaterialTheme.colorScheme.primary, dong = q.dong) }
    val lay = LocalTranh.current
    q.tranh?.let { so ->
        // Thẻ che số, chữ Hán và tên quẻ, vì đó là đáp án.
        Box(Modifier.fillMaxWidth(), Alignment.TopCenter) {
            KhungThe(CoThe.LON) { remember(so) { lay(so) }?.let { TranhView(it, moTa = "Tranh của quẻ cần đoán") } }
        }
    }
}

@Composable
private fun DocLai(c: QuizController, q: CauQuiz, moBai: (String) -> Unit) =
    OutlinedButton({ moBai(q.bai) }, Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Đọc lại bài: ${c.tenBai(q.bai)}") }

@Composable
private fun BangDiem(c: QuizController, quayLai: () -> Unit, moBai: (String) -> Unit) {
    val sai = c.cauSai
    DauTrang("Đúng ${c.soDung} trong ${c.bo.size} câu", quayLai) { Text(c.chuDe?.ten.orEmpty(), color = SonMai.chu) }
    Column(Modifier.fillMaxWidth().padding(16.dp), Arrangement.spacedBy(12.dp)) {
        if (sai.isEmpty()) Text("Bạn đúng hết. Thử tăng số câu hoặc chọn chủ đề khác nhé.", style = MaterialTheme.typography.bodyLarge)
        else Button(c::lamLaiCauSai, Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Làm lại ${sai.size} câu sai") }
        OutlinedButton({ c.chuDe?.let(c::batDau) }, Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Bộ mới cùng chủ đề") }
        OutlinedButton(c::doiChuDe, Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Đổi chủ đề") }
    }
    if (sai.isNotEmpty()) Muc("Các câu chưa đúng") {
        sai.forEach { q ->
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), Arrangement.spacedBy(8.dp)) {
                q.hao?.let { HinhQue(it, 64.dp, MaterialTheme.colorScheme.primary, dong = q.dong) }
                Text(q.cau.hoi, style = MaterialTheme.typography.titleMedium)
                Text(chuDam("**Đáp án: ${q.cau.phuongAn[q.cau.dung]}.** ${q.cau.giaiThich}"), style = MaterialTheme.typography.bodyLarge)
                TextButton({ moBai(q.bai) }) { Text("Đọc bài: ${c.tenBai(q.bai)}") }
            }
        }
    }
}
