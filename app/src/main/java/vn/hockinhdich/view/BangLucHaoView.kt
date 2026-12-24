// Bảng Lục Hào sáu hàng, hào 6 ở trên: lục thú, lục thân, can chi, vạch, Thế Ứng, hào biến.
package vn.hockinhdich.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import vn.hockinhdich.model.BangLucHao
import vn.hockinhdich.model.HaoLucHao

@Composable
fun BangLucHaoView(b: BangLucHao) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            ganThuatNgu(listOf("Họ ${b.ho.ten} (${b.ho.hanh.ten}), ${b.theHe.lowercase()}. Tháng ${b.chiThang.ten}, ngày ${b.ngay}, " +
                "tuần không ${b.ngay.tuanKhong.joinToString(", ") { it.ten }}."))[0],
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column {
            b.cacHao.asReversed().forEach {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Hang(it, b)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
        if (b.phucThan.isNotEmpty()) Text(
            ganThuatNgu(listOf("Phục thần: " + b.phucThan.joinToString("; ") { "${it.lucThan.ten} ${it.canChi} dưới hào ${it.viTri}" } + "."))[0],
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun Hang(h: HaoLucHao, b: BangLucHao) {
    val mau = MaterialTheme.colorScheme
    val nho = MaterialTheme.typography.bodyMedium
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
        Column(Modifier.width(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.width(48.dp).height(10.dp)) { veHao(h.duong, h.dong, 0f, size.height, mau.onSurface, SonMai.vang) }
            val vai = if (h.viTri == b.the) "Thế" else if (h.viTri == b.ung) "Ứng" else null
            if (vai != null) OThuatNgu(vai, nho.copy(fontWeight = FontWeight.Bold), mau.primary)
        }
        Column(Modifier.weight(1f)) {
            OThuatNgu(h.lucThan.ten, MaterialTheme.typography.titleMedium)
            Text("${h.canChi}, ${h.hanh.ten}", style = nho)
        }
        Column(Modifier.weight(1f)) {
            OThuatNgu(h.lucThu.ten, nho)
            OThuatNgu(h.vuongSuy.ten, nho, mau.onSurfaceVariant)
            if (h.nguyetPha) OThuatNgu("nguyệt phá", nho, mau.onSurfaceVariant)
            if (h.tuanKhong) OThuatNgu("tuần không", nho, mau.onSurfaceVariant)
        }
        Column(Modifier.width(84.dp)) {
            h.bien?.let {
                Text("→ ${it.canChi}", style = nho, color = mau.primary, fontWeight = FontWeight.SemiBold)
                Text(it.lucThan.ten, style = nho, color = mau.primary)
            }
        }
    }
}
