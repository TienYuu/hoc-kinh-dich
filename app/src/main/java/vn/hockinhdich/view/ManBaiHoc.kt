// Tab Bài học: danh sách bài theo nhóm, lối vào ôn tập và quiz; màn hình thẻ ghi nhớ.
package vn.hockinhdich.view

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
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.HocController
import vn.hockinhdich.controller.QuizController

@Composable
fun ManBaiHoc(c: HocController, quiz: QuizController, cuon: LazyListState, moBai: (String) -> Unit, moOnTap: () -> Unit, moQuiz: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), cuon) {
        item {
            DauTrang("Bài học") {
                Text("Đã xong ${c.baiXong.size} trong ${c.tongSoBai} bài, thuộc ${c.soThuoc} trong 64 quẻ.", color = SonMai.chu)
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
        item {
            DongBam(moQuiz) {
                ChuHan("試", 26, MaterialTheme.colorScheme.primary)
                Column(Modifier.weight(1f)) {
                    Text("Quiz", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (quiz.dangLam) "Đang làm dở: câu ${quiz.viTri + 1} trong ${quiz.bo.size}" else "Tự kiểm tra theo chủ đề, câu hỏi mới mỗi lần",
                        style = MaterialTheme.typography.bodyMedium,
                    )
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
