// Mục Hôm nay ở đầu tab Bài học: chuỗi ngày học, bài kế tiếp, thẻ cần ôn, quiz và quẻ cần xem lại.
package vn.hockinhdich.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.HocController
import vn.hockinhdich.controller.QuizController

/** Các cửa mà mục Hôm nay mở ra. */
class MoTuHomNay(val bai: (String) -> Unit, val onTap: () -> Unit, val quiz: () -> Unit, val nhatKy: () -> Unit)

@Composable
fun HomNayView(c: HocController, quiz: QuizController, soCanXemLai: Int, mo: MoTuHomNay) {
    val lam = c.daLamHomNay
    Text("Hôm nay", Modifier.padding(16.dp, 20.dp, 16.dp, 8.dp), style = MaterialTheme.typography.titleLarge)
    c.baiKeTiep?.let { b -> Viec("學", b.tieuDe, if (lam.bai > 0) "Bài tiếp theo, hôm nay đã xong ${lam.bai} bài" else "Bài tiếp theo", lam.bai > 0) { mo.bai(b.id) } }
    val n = c.soTheCanOn()
    Viec("溫", "Ôn tập 64 quẻ", if (n > 0) "$n thẻ cho hôm nay" else "Đã ôn hết thẻ của hôm nay", n == 0, mo.onTap)
    Viec(
        "試", "Quiz", when {
            quiz.dangLam -> "Đang làm dở: câu ${quiz.viTri + 1} trong ${quiz.bo.size}"
            lam.quiz > 0 -> "Hôm nay đã làm ${lam.quiz} bộ"
            else -> "Tự kiểm tra theo chủ đề, câu hỏi mới mỗi lần"
        }, lam.quiz > 0 && !quiz.dangLam, mo.quiz,
    )
    if (soCanXemLai > 0) Viec("記", "Xem lại quẻ đã gieo", "$soCanXemLai lượt đã hơn 7 ngày, ghi lại việc thật ra sao", false, mo.nhatKy)
}

@Composable
private fun Viec(chuHan: String, ten: String, phu: String, xong: Boolean, bam: () -> Unit) = DongBam(bam) {
    ChuHan(chuHan, 26, MaterialTheme.colorScheme.primary)
    Column(Modifier.weight(1f)) {
        Text(ten, style = MaterialTheme.typography.titleMedium)
        Text(phu, style = MaterialTheme.typography.bodyMedium)
    }
    if (xong) Text("Xong", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
}

/** Bảy ngày gần nhất trên nền đỏ, ngày có học được tô vàng, hôm nay có viền. */
@Composable
fun BayNgayView(c: HocController) = Column(Modifier.padding(top = 12.dp), Arrangement.spacedBy(8.dp)) {
    val ngay = c.bayNgay
    val chuoi = c.chuoiNgay
    val hocHomNay = ngay.last().second
    Row(
        Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = "Bảy ngày qua học ${ngay.count { it.second }} ngày" }, Arrangement.SpaceBetween,
    ) {
        ngay.forEachIndexed { i, (d, co) ->
            Box(
                Modifier.size(36.dp).background(if (co) SonMai.vang else SonMai.nenChim, CircleShape)
                    .border(2.dp, if (i == ngay.lastIndex) SonMai.vang else Color.Transparent, CircleShape),
                Alignment.Center,
            ) { Text("${d.dayOfMonth}", color = if (co) SonMai.chuTrenVang else SonMai.chu, style = MaterialTheme.typography.bodyMedium) }
        }
    }
    Text(
        when {
            chuoi == 0 -> "Mỗi ngày học một chút là đủ. Bắt đầu từ hôm nay nhé."
            hocHomNay -> "Bạn đã học $chuoi ngày liền."
            else -> "Bạn đã học $chuoi ngày liền, hôm nay chưa học."
        }, color = SonMai.chu, style = MaterialTheme.typography.bodyMedium,
    )
}
