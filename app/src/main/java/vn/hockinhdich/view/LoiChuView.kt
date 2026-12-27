// Lời chú của Chu Hy, Trình Di và lời Tiêu thị Dịch lâm; dài nên chỉ mở ra khi chạm vào.
package vn.hockinhdich.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.KetQua
import vn.hockinhdich.controller.TraCuuController
import vn.hockinhdich.model.DoanLoi
import vn.hockinhdich.model.LoiLam
import vn.hockinhdich.model.QueTomTat

internal const val NGUON_LAM =
    "Tiêu thị Dịch lâm: chữ Hán theo bản Tứ khố toàn thư (Kanripo), Claude dịch."

/** Nút mở, đóng một phần dài; trạng thái giữ lại khi xoay màn hình. */
@Composable
private fun PhanMoRa(khoa: Any, moRa: String, dongLai: String, noiDung: @Composable () -> Unit) {
    var mo by rememberSaveable(khoa) { mutableStateOf(false) }
    TextButton({ mo = !mo }, contentPadding = PaddingValues(0.dp)) { Text(if (mo) dongLai else moRa) }
    if (mo) noiDung()
}

/** Lời chú dưới một đoạn lời quẻ hoặc lời hào. Chu Hy đứng trước vì ngắn và nói thẳng vào việc xem quẻ. */
@Composable
internal fun LoiChu(l: DoanLoi) {
    val chu = listOf("Chu Hy" to l.chuHy, "Trình Di" to l.trinhDi).filter { it.second.isNotEmpty() }
    if (chu.isEmpty()) return
    val ten = chu.joinToString(" và ") { it.first }
    PhanMoRa(l.hanViet, "Đọc lời chú của $ten", "Đóng lời chú") {
        Column(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(8.dp)).padding(12.dp),
            Arrangement.spacedBy(12.dp),
        ) {
            chu.forEach { (ai, loi) ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(ai, style = MaterialTheme.typography.titleMedium)
                    Text(loi, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

/** Lời Dịch lâm của đúng cặp quẻ vừa gieo, ở trang kết quả. */
@Composable
internal fun LamKetQua(k: KetQua) = Muc("Lời Dịch lâm") {
    val bien = k.bien?.tomTat
    Text(
        if (bien != null) "Lời cho quẻ ${k.ban.tomTat.ten} biến sang quẻ ${bien.ten}." else "Lời cho quẻ ${k.ban.tomTat.ten} không có hào động.",
        style = MaterialTheme.typography.titleMedium,
    )
    MotLoiLam(k.loiLam)
    Text(
        "Dịch lâm là sách bói thời Hán, tương truyền của Tiêu Diên Thọ, mỗi cặp quẻ gốc và quẻ biến có một câu thơ. " +
            "Hãy đọc như một hình ảnh gợi ý, app không dùng lời này để kết luận tốt xấu.",
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Cả 64 lời Dịch lâm bắt đầu từ một quẻ, ở trang chi tiết quẻ. */
@Composable
internal fun LamCuaQue(c: TraCuuController, q: QueTomTat) = Muc("Tiêu thị Dịch lâm") {
    Text(
        "Sách bói thời Hán, tương truyền của Tiêu Diên Thọ. Quẻ ${q.ten} có 64 lời, mỗi lời ứng với một quẻ biến.",
        style = MaterialTheme.typography.bodyLarge,
    )
    PhanMoRa(q.so, "Đọc 64 lời của quẻ ${q.ten}", "Đóng 64 lời") {
        c.dichLam(q.so).forEachIndexed { i, l ->
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(if (i + 1 == q.so) "Không có hào động" else "Biến sang ${c.tomTat(i + 1).ten}", style = MaterialTheme.typography.titleMedium)
            MotLoiLam(l)
        }
    }
}

@Composable
private fun MotLoiLam(l: LoiLam) {
    Text(l.dich, style = MaterialTheme.typography.bodyLarge)
    ChuHan(l.han, 18)
}
