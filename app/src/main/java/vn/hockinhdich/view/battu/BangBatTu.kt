// Bảng bốn trụ, thanh tỉ lệ năm hành và dãy đại vận; dùng cho cả trang lá số và bài học.
package vn.hockinhdich.view.battu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.hockinhdich.model.Hanh
import vn.hockinhdich.model.battu.BatTu
import vn.hockinhdich.model.battu.DaiVan
import vn.hockinhdich.model.battu.ThapThan
import vn.hockinhdich.model.battu.Tru
import vn.hockinhdich.model.battu.ViTri
import vn.hockinhdich.model.battu.han
import vn.hockinhdich.model.battu.hanh
import vn.hockinhdich.model.tuvi.MucCung
import vn.hockinhdich.view.ChuHan
import vn.hockinhdich.view.SonMai

/** Các hàng xếp ngang để chữ ở bốn trụ thẳng hàng. [bam] null là bảng chỉ để đọc. */
@Composable
fun BangBatTu(b: BatTu, chon: ViTri?, bam: ((ViTri) -> Unit)?) {
    val mau = MaterialTheme.colorScheme

    @Composable
    fun hang(nen: Color, laDau: Boolean = false, o: @Composable ColumnScope.(Tru) -> Unit) = Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        b.tru.forEach { t ->
            val sang = t.viTri == chon && !laDau
            Column(
                Modifier.weight(1f).fillMaxHeight().background(if (sang) mau.surfaceContainerHigh else nen)
                    .then(
                        if (bam == null) Modifier
                        else if (laDau) Modifier.clickable { bam(t.viTri) }.semantics { contentDescription = "Trụ ${t.viTri.ten.lowercase()}"; selected = t.viTri == chon }
                        else Modifier.clickable { bam(t.viTri) }
                    )
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                Arrangement.Center, Alignment.CenterHorizontally,
            ) { o(t) }
        }
    }

    Column(Modifier.fillMaxWidth()) {
        hang(SonMai.nen, laDau = true) { t ->
            Nho(t.viTri.ten, if (t.viTri == chon) SonMai.vang else SonMai.chu, 15, dam = true)
        }
        hang(mau.surface) { t ->
            Nho(t.than?.ten ?: "Mình", mau.onSurfaceVariant)
            ChuHan(t.can.han, 32, if (t.than == null) mau.primary else mau.onSurface)
            Nho("${t.can.ten} ${t.can.hanh.ten}", if (t.than == null) mau.primary else mau.onSurface, 15, dam = true)
        }
        HorizontalDivider(color = mau.outlineVariant)
        hang(mau.surface) { t ->
            ChuHan(t.chi.han, 32, mau.onSurface)
            Nho("${t.chi.ten} ${t.chi.hanh.ten}", mau.onSurface, 15, dam = true)
        }
        HorizontalDivider(color = mau.outlineVariant)
        hang(mau.surface) { t ->
            t.tang.forEachIndexed { i, c ->
                Nho(c.can.ten, mau.onSurface, dam = i == 0)
                Nho(c.than.ten, mau.onSurfaceVariant)
            }
        }
        HorizontalDivider(color = mau.outlineVariant)
        hang(mau.surface) { t ->
            Nho(t.truongSinh, mau.onSurface)
            Nho(t.napAm, mau.onSurfaceVariant)
        }
        HorizontalDivider(color = mau.outlineVariant)
    }
}

@Composable
private fun Nho(s: String, mau: Color, co: Int = 13, dam: Boolean = false) =
    Text(s, color = mau, fontSize = co.sp, lineHeight = (co + 5).sp, textAlign = TextAlign.Center, fontWeight = if (dam) FontWeight.Bold else FontWeight.Normal)

@Composable
fun ThanhNamHanh(phan: Map<Hanh, Int>) = Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
    val mau = MaterialTheme.colorScheme
    val lon = phan.values.max().coerceAtLeast(1)
    phan.forEach { (h, p) ->
        Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { }, Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
            Text(h.ten, Modifier.width(46.dp), style = MaterialTheme.typography.bodyLarge)
            Box(Modifier.weight(1f).height(16.dp)) {
                if (p > 0) Box(Modifier.fillMaxWidth(p.toFloat() / lon).fillMaxHeight().background(mau.primary, RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)))
            }
            Text("$p%", Modifier.width(46.dp), textAlign = TextAlign.End, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

/** Dãy đại vận cuộn ngang. [muc] và [bam] null khi chỉ để minh họa trong bài học. */
@Composable
fun DayDaiVan(b: BatTu, chon: DaiVan?, muc: ((DaiVan) -> MucCung)?, bam: ((DaiVan) -> Unit)?) = Row(
    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = if (bam == null) 0.dp else 16.dp).height(IntrinsicSize.Min), Arrangement.spacedBy(8.dp),
) {
    val mau = MaterialTheme.colorScheme
    b.daiVan.forEach { d ->
        val sang = d == chon
        Column(
            Modifier.width(104.dp).fillMaxHeight()
                .background(if (sang) SonMai.vang else mau.surfaceContainer, RoundedCornerShape(8.dp))
                .then(if (sang) Modifier.border(1.dp, mau.outline, RoundedCornerShape(8.dp)) else Modifier)
                .then(if (bam == null) Modifier else Modifier.clickable { bam(d) }.semantics { contentDescription = "Vận ${d.canChi}, từ ${d.tu}"; selected = sang })
                .padding(8.dp),
            Arrangement.spacedBy(2.dp), Alignment.CenterHorizontally,
        ) {
            val chu = if (sang) SonMai.chuTrenVang else mau.onSurface
            val phu = if (sang) SonMai.chuTrenVang else mau.onSurfaceVariant
            Nho("${d.tu} đến ${d.den}", phu)
            ChuHan(d.canChi.can.han + d.canChi.chi.han, 22, chu)
            Nho("${d.canChi}", chu, 15, dam = true)
            Nho(ThapThan.cua(b.nhatChu, d.canChi.can).ten, phu)
            if (muc != null) Nho(muc(d).ten, if (sang) SonMai.chuTrenVang else mau.primary, dam = true)
        }
    }
}
