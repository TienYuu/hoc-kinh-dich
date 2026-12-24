// Danh sách lý do của lời luận, chia theo nhóm, có điểm từng dòng và tổng điểm.
package vn.hockinhdich.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import vn.hockinhdich.model.KetLuan
import vn.hockinhdich.model.Muc as MucKetLuan
import vn.hockinhdich.model.Nhom
import vn.hockinhdich.model.Viec

@Composable
fun LyDoView(luan: KetLuan, viec: Viec) = Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    val chu = ganThuatNgu(luan.lyDo.map { it.chu })
    val nhieuNhom = luan.lyDo.distinctBy { it.nhom }.size > 1
    luan.lyDo.forEachIndexed { i, y ->
        if (nhieuNhom && (i == 0 || luan.lyDo[i - 1].nhom != y.nhom)) {
            val ten = if (y.nhom == Nhom.VIEC) "Riêng việc ${viec.ten.lowercase()}" else y.nhom.ten
            Text(ten, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.titleMedium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (y.diem > 0) "+${y.diem}" else if (y.diem < 0) "−${-y.diem}" else "•", Modifier.width(28.dp),
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(chu[i], Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        }
    }
    val tong = luan.tongDiem
    Text(
        "Tổng ${if (tong > 0) "+" else if (tong < 0) "−" else ""}${kotlin.math.abs(tong)}. " +
            "Từ +${MucKetLuan.TU_THUAN} trở lên là thuận, từ −${-MucKetLuan.DEN_KHO} trở xuống là khó. Cách chấm điểm này là của app, để dễ cộng các lực.",
        color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
    )
}
