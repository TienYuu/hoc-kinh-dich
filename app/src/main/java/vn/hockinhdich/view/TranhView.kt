// Vẽ tranh minh họa của một quẻ bằng nét vector mảnh trên nền giấy, sắc nét ở mọi cỡ.
package vn.hockinhdich.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import vn.hockinhdich.model.HinhVe
import vn.hockinhdich.model.Tranh

internal val GIAY = Color(0xFFFBF8F1)

private fun mau(c: Char): Color = when (c) {
    'n' -> GIAY
    'd' -> Color(0xFF2F3B45)
    's' -> Color(0xFFD9583B)
    else -> error("Khóa màu lạ: $c")
}

private class NetVe(val duong: Path, val h: HinhVe, val trong: List<NetVe>?)

private fun dung(ds: List<HinhVe>): List<NetVe> =
    ds.map { NetVe(PathParser().parsePathString(it.d).toPath(), it, it.trong?.let(::dung)) }

@Composable
fun TranhView(t: Tranh, modifier: Modifier = Modifier, moTa: String = t.moTa) {
    val net = remember(t) { dung(t.hinh) }
    Canvas(modifier.fillMaxWidth().aspectRatio(Tranh.RONG / Tranh.CAO).semantics { contentDescription = moTa }) {
        clipRect {
            drawRect(GIAY)
            scale(size.width / Tranh.RONG, Offset.Zero) { net.forEach { ve(it) } }
        }
    }
}

private fun DrawScope.ve(n: NetVe) {
    n.trong?.let { con ->
        clipPath(n.duong) { con.forEach { ve(it) } }
        return
    }
    n.h.to?.let { drawPath(n.duong, mau(it)) }
    n.h.ke?.let { drawPath(n.duong, mau(it), style = Stroke(n.h.day, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
}
