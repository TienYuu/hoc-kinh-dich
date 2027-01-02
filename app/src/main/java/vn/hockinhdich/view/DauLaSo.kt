// Đầu trang của tab Lá số: hai nút chọn môn Tử Vi hoặc Bát Tự.
package vn.hockinhdich.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.MonLaSo

@Composable
fun DauLaSo(mon: MonLaSo, loi: String, chonMon: (MonLaSo) -> Unit) = DauTrang("Lập và học lá số") {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp), Arrangement.spacedBy(8.dp)) {
        MonLaSo.entries.forEach { m ->
            val chon = m == mon
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(if (chon) SonMai.vang else SonMai.nenChim)
                    .selectable(chon, role = Role.Tab) { chonMon(m) }.heightIn(min = 48.dp),
                Alignment.Center,
            ) { Text(m.ten, color = if (chon) SonMai.chuTrenVang else SonMai.chu, style = MaterialTheme.typography.titleMedium) }
        }
    }
    Text(loi, color = SonMai.chu, style = MaterialTheme.typography.bodyLarge)
}
