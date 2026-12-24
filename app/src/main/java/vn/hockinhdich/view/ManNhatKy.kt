// Nhật ký các lần gieo: xem lại, xóa, hoàn tác xóa.
package vn.hockinhdich.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.NhatKyController

@Composable
fun ManNhatKy(c: NhatKyController, moKetQua: (Long) -> Unit, diGieo: () -> Unit) {
    DisposableEffect(c) {
        c.taiLai()
        onDispose { c.boHoanTac() }
    }
    Column(Modifier.fillMaxSize()) {
        DauTrang("Nhật ký")
        if (c.danhSach.isEmpty() && c.vuaXoa == null) Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
            Text("Mỗi lần gieo sẽ tự lưu ở đây, để sau này bạn đối chiếu với kết quả thật.", style = MaterialTheme.typography.bodyLarge)
            Button(diGieo) { Text("Gieo quẻ đầu tiên") }
        }
        LazyColumn(Modifier.weight(1f)) {
            items(c.danhSach, key = { it.id }) { l ->
                DongBam({ moKetQua(l.id) }) {
                    HinhQue(l.hao, 44.dp, MaterialTheme.colorScheme.primary, dong = l.dong)
                    Column(Modifier.weight(1f)) {
                        Text(l.cauHoi.ifEmpty { l.viec.ten }, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                        Text(
                            c.ban(l).tenDayDu + (c.bien(l)?.let { " biến ${it.tenDayDu}" } ?: ", không động"),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            l.luc.format(dinhDangLuc) + if (l.ghiChu.isNotEmpty()) ", có ghi chú" else "",
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton({ c.xoa(l) }) { Text("Xóa") }
                }
            }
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
