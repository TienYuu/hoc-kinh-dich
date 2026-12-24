// Tra cứu 64 quẻ: ô tìm, danh sách, và trang chi tiết một quẻ.
package vn.hockinhdich.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.TraCuuController
import vn.hockinhdich.model.QueDayDu

@Composable
fun ManTraCuu(c: TraCuuController, cuon: LazyListState, moQue: (Int) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        DauTrang("64 quẻ") {
            OutlinedTextField(
                c.tuKhoa, { c.tuKhoa = it }, Modifier.fillMaxWidth().padding(top = 12.dp), singleLine = true,
                placeholder = { Text("Tìm tên, số hoặc ý nghĩa") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                    focusedTextColor = Color(0xFF241012), unfocusedTextColor = Color(0xFF241012),
                    focusedPlaceholderColor = Color(0xFF634648), unfocusedPlaceholderColor = Color(0xFF634648),
                    focusedBorderColor = SonMai.vang, unfocusedBorderColor = Color.Transparent, cursorColor = SonMai.nen,
                ),
            )
        }
        val ds = c.ketQua
        if (ds.isEmpty()) Text("Không thấy quẻ nào. Bạn thử gõ tên ngắn hơn, ví dụ \"tiet\".", Modifier.padding(16.dp))
        LazyColumn(Modifier.weight(1f), cuon) {
            items(ds, key = { it.so }) { q ->
                DongBam({ moQue(q.so) }) {
                    HinhQue(q.hao, 44.dp, MaterialTheme.colorScheme.primary)
                    Column(Modifier.weight(1f)) {
                        Text("${q.so}. ${q.tenDayDu}", style = MaterialTheme.typography.titleMedium)
                        Text(q.cauNho, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ChuHan(q.chuHan, 24)
                }
            }
        }
    }
}

@Composable
fun ManChiTietQue(c: TraCuuController, so: Int, quayLai: () -> Unit, moQue: (Int) -> Unit) {
    val q = c.que(so)
    val t = q.tomTat
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        DauTrang("$so. ${t.tenDayDu}", quayLai) {
            Row(Modifier.padding(top = 12.dp), Arrangement.spacedBy(20.dp), Alignment.CenterVertically) {
                HinhQue(t.hao, 92.dp, SonMai.chu)
                Column(Modifier.weight(1f)) {
                    ChuHan(t.chuHan, 34, SonMai.vang)
                    Text(t.cauNho, color = SonMai.chu, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        val tranh = remember(so) { c.tranh(so) }
        tranh?.let { TranhView(it) }
        Muc("Lời quẻ") {
            Text("Loại ${t.loai.lowercase()}. Từ khóa: ${q.tuKhoa.joinToString(", ")}.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LoiCo(q.loiQue)
        }
        Muc("Tượng quẻ") {
            Text(q.tuongGiai, style = MaterialTheme.typography.bodyLarge)
            ChuHan(q.tuongHan)
            tranh?.let { Text("Tranh ở trên: ${it.moTa}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        SauHao(q)
        Muc("Gợi ý theo từng việc") {
            q.goiY.forEach { (viec, noi) -> Text(chuDam("**$viec:** $noi"), Modifier.padding(bottom = 6.dp), style = MaterialTheme.typography.bodyLarge) }
        }
        Muc("Triệu cổ") {
            ChuHan(q.trieuHan)
            Text(chuDam("**${q.trieuTen}.** ${q.trieuNghia}"), style = MaterialTheme.typography.bodyLarge)
            Text(q.trieuChuyen, style = MaterialTheme.typography.bodyLarge)
        }
        Muc("Quẻ liên quan") {
            for ((nhan, n) in listOf("Quẻ hỗ" to q.queHo, "Quẻ đảo" to q.queDao, "Quẻ đối" to q.queDoi))
                TextButton({ moQue(n) }) { Text("$nhan: ${c.tomTat(n).tenDayDu}") }
        }
        Text(
            "Lời dịch cổ: Ngô Tất Tố. Nguyên văn chữ Hán: wengua-data 0.2.0, giấy phép CC BY-SA 4.0. Phần giảng và tranh do Claude soạn.",
            Modifier.padding(16.dp).padding(bottom = 24.dp),
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SauHao(q: QueDayDu) = Muc("Sáu hào") {
    q.loiHao.forEachIndexed { i, l ->
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("Hào ${i + 1}, ${if (q.tomTat.hao[i] == '1') "dương" else "âm"}", style = MaterialTheme.typography.titleMedium)
        LoiCo(l)
    }
    q.loiDung?.let {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("Khi cả sáu hào cùng động", style = MaterialTheme.typography.titleMedium)
        LoiCo(it)
    }
}
