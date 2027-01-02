// Màn hình sao lưu và chuyển máy: lưu nhật ký với tiến độ học ra file, nhận file từ máy khác.
package vn.hockinhdich.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vn.hockinhdich.controller.SaoLuuController

@Composable
fun ManSaoLuu(c: SaoLuuController, quayLai: () -> Unit) {
    val tep = LocalTepNgoai.current
    DisposableEffect(c) { onDispose { c.boThongBao() } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        DauTrang("Sao lưu và chuyển máy", quayLai) { Text("Máy này có ${c.dangCo}.", color = SonMai.chu) }
        c.thongBao?.let {
            Text(
                it, Modifier.padding(16.dp).fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(8.dp)).padding(16.dp),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Muc("Lưu ra file") {
            Text(
                "File chứa nhật ký, ghi chú, bài đã học, thẻ, điểm quiz và lá số Tử Vi, Bát Tự. Hãy cất ở nơi khác ngoài máy này, ví dụ gửi cho chính bạn hoặc lưu lên Drive.",
                style = MaterialTheme.typography.bodyLarge,
            )
            Button({ tep?.luu() }, Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Lưu ra file") }
        }
        Muc("Nhận từ file") {
            Text(
                "Chọn file đã lưu từ máy khác, từ bản web hoặc từ app cài bằng APK. App gộp thêm vào dữ liệu đang có và không xóa gì.",
                style = MaterialTheme.typography.bodyLarge,
            )
            OutlinedButton({ tep?.mo() }, Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Chọn file để nhận") }
        }
        Text(
            "File không có mật khẩu, ai mở được file thì đọc được câu hỏi, ghi chú và ngày giờ sinh trong lá số.",
            Modifier.padding(16.dp).padding(bottom = 24.dp),
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
