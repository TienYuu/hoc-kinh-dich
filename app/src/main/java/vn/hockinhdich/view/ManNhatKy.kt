// Nhật ký các lần gieo: so lời luận với việc thật, lọc lượt cần xem lại, xóa và hoàn tác xóa.
package vn.hockinhdich.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.NhatKyController
import vn.hockinhdich.model.DoiChieu
import vn.hockinhdich.model.LuotGieo

@Composable
fun ManNhatKy(c: NhatKyController, moKetQua: (Long) -> Unit, moSaoLuu: () -> Unit, diGieo: () -> Unit) {
    DisposableEffect(c) {
        c.taiLai()
        onDispose { c.boHoanTac() }
    }
    Column(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.weight(1f)) {
            item {
                DauTrang("Nhật ký") {
                    TextButton(moSaoLuu, Modifier.heightIn(min = 48.dp), shape = RectangleShape, contentPadding = PaddingValues(0.dp)) {
                        Text("Sao lưu và chuyển máy", color = SonMai.vang)
                    }
                }
            }
            if (c.soLuot == 0 && c.vuaXoa == null) item {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
                    Text("Mỗi lần gieo sẽ tự lưu ở đây, để sau này bạn đối chiếu với việc thật.", style = MaterialTheme.typography.bodyLarge)
                    Button(diGieo) { Text("Gieo quẻ đầu tiên") }
                }
            } else item { DoiChieuView(c) }
            items(c.danhSach, key = { it.id }) { l -> DongLuot(c, l) { moKetQua(l.id) } }
        }
        if (c.vuaXoa != null) Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(horizontal = 16.dp, vertical = 4.dp),
            Arrangement.SpaceBetween, Alignment.CenterVertically,
        ) {
            Text("Đã xóa một lượt gieo")
            TextButton(c::hoanTac) { Text("Hoàn tác") }
        }
    }
}

/** Tỉ lệ khớp giữa app và việc thật, kèm lời nhắc để không vội tin con số nhỏ. */
@Composable
private fun DoiChieuView(c: NhatKyController) = Column(Modifier.fillMaxWidth().padding(16.dp), Arrangement.spacedBy(8.dp)) {
    val tk = c.thongKe
    val daGhi = tk.values.sum()
    if (daGhi == 0) Text(
        "Khi việc đã ngã ngũ, mở lại lượt gieo và ghi việc thật ra sao. App sẽ so với lời luận để bạn biết quy tắc nào đáng tin.",
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
    ) else {
        Text("App luận khớp ${tk[DoiChieu.KHOP] ?: 0} trong $daGhi lượt đã ghi", style = MaterialTheme.typography.titleLarge)
        Text(
            "Lệch một bậc ${tk[DoiChieu.LECH] ?: 0} lượt, ngược hẳn ${tk[DoiChieu.NGUOC] ?: 0} lượt. Đoán bừa giữa ba mức cũng trúng khoảng một phần ba, " +
                if (daGhi < DU_NHIEU) "nên cần ghi chừng $DU_NHIEU lượt rồi hãy rút ra kết luận." else "nên chỉ khi khớp hơn hẳn mức ấy mới đáng kể.",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    if (c.soCanXemLai > 0 || c.chiCanXemLai) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(!c.chiCanXemLai, { c.chiCanXemLai = false }, { Text("Tất cả") })
        FilterChip(c.chiCanXemLai, { c.chiCanXemLai = true }, { Text("Cần xem lại (${c.soCanXemLai})") })
    }
}

private const val DU_NHIEU = 30

@Composable
private fun DongLuot(c: NhatKyController, l: LuotGieo, mo: () -> Unit) = DongBam(mo) {
    val phu = MaterialTheme.colorScheme.onSurfaceVariant
    HinhQue(l.hao, 44.dp, MaterialTheme.colorScheme.primary, dong = l.dong)
    Column(Modifier.weight(1f)) {
        Text(l.cauHoi.ifEmpty { l.viec.ten }, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
        Text(c.ban(l).tenDayDu + (c.bien(l)?.let { " biến ${it.tenDayDu}" } ?: ", không động"), style = MaterialTheme.typography.bodyMedium)
        Text(l.luc.format(dinhDangLuc) + if (l.ghiChu.isNotEmpty()) ", có ghi chú" else "", style = MaterialTheme.typography.bodyMedium, color = phu)
        val sau = c.doiChieu(l)?.let { "Việc thật ${l.thucTe!!.tenThucTe.lowercase()}: ${it.ten.lowercase()}" }
            ?: if (c.canXemLai(l)) "Đã hơn ${NhatKyController.CHO_NGAY} ngày, việc thật ra sao?" else null
        sau?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary) }
    }
    TextButton({ c.xoa(l) }) { Text("Xóa") }
}
