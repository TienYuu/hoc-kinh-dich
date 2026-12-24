// Chữ có thuật ngữ gạch chân, chạm vào thì mở khung giải thích từ dưới lên.
package vn.hockinhdich.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.ThuatNguController

val LocalThuatNgu = staticCompositionLocalOf<ThuatNguController> { error("Chưa đặt ThuatNguController") }

private val gachChan = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))

/** Các câu cùng một mục: mỗi thuật ngữ chỉ gạch chân ở chỗ đầu tiên. Hiểu cả `**chữ đậm**`. */
@Composable
fun ganThuatNgu(cacCau: List<String>): List<AnnotatedString> {
    val c = LocalThuatNgu.current
    return remember(cacCau, c) {
        val daGach = mutableSetOf<String>()
        cacCau.map { cau ->
            buildAnnotatedString {
                cau.split("**").forEachIndexed { i, doan ->
                    withStyle(if (i % 2 == 1) SpanStyle(fontWeight = FontWeight.Bold) else SpanStyle()) {
                        for ((chu, t) in c.tach(doan, daGach)) {
                            if (t == null) append(chu) else withLink(LinkAnnotation.Clickable(t.ten, gachChan) { c.mo(t) }) { append(chu) }
                        }
                    }
                }
            }
        }
    }
}

/** Một ô chữ mà cả ô là một thuật ngữ, dùng trong bảng. [tra] là từ cần tra khi chữ hiện ra viết tắt. */
@Composable
fun OThuatNgu(chu: String, kieu: TextStyle, mau: Color = Color.Unspecified, tra: String = chu) {
    val c = LocalThuatNgu.current
    val t = remember(tra, c) { c.theoTen(tra) }
    Text(
        chu, if (t == null) Modifier else Modifier.clickable { c.mo(t) }.padding(vertical = 3.dp), color = mau, style = kieu,
        textDecoration = if (t == null) null else TextDecoration.Underline,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhungThuatNgu(c: ThuatNguController, moBai: (String) -> Unit) {
    val t = c.dangMo ?: return
    ModalBottomSheet(
        c::dong, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), Arrangement.spacedBy(12.dp)) {
            Text(t.ten.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.headlineMedium)
            Text(t.nghia, style = MaterialTheme.typography.bodyLarge)
            Button({ c.dong(); moBai(t.idBai) }, Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Đọc bài: ${c.tenBai(t)}") }
        }
    }
}
