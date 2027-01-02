// Tab Bài học: mục Hôm nay và danh sách bài theo nhóm; màn hình thẻ ghi nhớ.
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.HocController
import vn.hockinhdich.controller.QuizController

@Composable
fun ManBaiHoc(c: HocController, quiz: QuizController, soCanXemLai: Int, cuon: LazyListState, mo: MoTuHomNay) {
    LazyColumn(Modifier.fillMaxSize(), cuon) {
        item {
            DauTrang("Bài học") {
                Text("Đã xong ${c.baiXong.size} trong ${c.tongSoBai} bài, thuộc ${c.thuoc.size} trong 64 quẻ.", color = SonMai.chu)
                BayNgayView(c)
            }
        }
        item { HomNayView(c, quiz, soCanXemLai, mo) }
        c.nhom.forEach { (ten, bai) ->
            item { Text(ten, Modifier.padding(16.dp, 24.dp, 16.dp, 8.dp), style = MaterialTheme.typography.titleLarge) }
            items(bai, key = { it.id }) { b ->
                DongBam({ mo.bai(b.id) }) {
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
            val them = c.soTheHocThem
            if (them > 0) OutlinedButton({ c.batDauOn(hocThem = true) }, Modifier.padding(horizontal = 16.dp).fillMaxWidth().heightIn(min = 56.dp)) { Text("Học thêm $them thẻ mới") }
            return@Column
        }
        Column(Modifier.fillMaxWidth().padding(24.dp), Arrangement.spacedBy(16.dp), Alignment.CenterHorizontally) {
            if (!c.daLat) {
                KhungThe(CoThe.LON) { HinhQue(q.hao, 180.dp, MUC, Modifier.padding(vertical = 40.dp)) }
                Button(c::lat, Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Xem đáp án") }
            } else {
                TheBai(q, CoThe.LON)
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp)) {
                    OutlinedButton({ c.danhGia(false) }, Modifier.weight(1f).heightIn(min = 56.dp)) { Text("Chưa nhớ") }
                    Button({ c.danhGia(true) }, Modifier.weight(1f).heightIn(min = 56.dp)) { Text("Đã nhớ") }
                }
            }
        }
    }
}
