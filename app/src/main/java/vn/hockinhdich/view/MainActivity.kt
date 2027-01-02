// Điểm vào của app Android, và phần chọn file của máy để sao lưu.
package vn.hockinhdich.view

import android.content.ContentResolver
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import vn.hockinhdich.controller.UngDung

class MainActivity : ComponentActivity() {
    private val ungDung: UngDung by viewModels()
    // Máy có thể dựng lại màn hình trong lúc chọn file, nên kết quả luôn báo thẳng cho bộ điều khiển đang sống.
    private val tep = object : TepNgoai {
        private val chonCho = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { u ->
            if (u != null) saoLuu.daLuu(contentResolver.ghiChu(u, saoLuu.noiDung()))
        }
        private val chonFile = registerForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
            if (u != null) saoLuu.nhan(contentResolver.docChu(u))
        }

        override fun luu() = chonCho.launch(saoLuu.tenFile)
        override fun mo() = chonFile.launch(arrayOf("*/*"))
    }
    private val saoLuu get() = ungDung.bo.saoLuu

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Đầu mọi màn hình là nền đỏ, nên biểu tượng thanh trạng thái luôn màu sáng.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContent { ChuDe { CompositionLocalProvider(LocalTepNgoai provides tep) { GiaoDien(ungDung.bo) } } }
    }
}

private const val LON_NHAT = 20_000_000

internal fun ContentResolver.ghiChu(u: Uri, chu: String): Boolean = try {
    openOutputStream(u, "wt")!!.use { it.write(chu.toByteArray()) }
    true
} catch (e: Exception) {
    false
}

internal fun ContentResolver.docChu(u: Uri): String? = try {
    openInputStream(u)!!.use { v ->
        val b = v.docToiDa(LON_NHAT + 1)
        if (b.size > LON_NHAT) null else b.decodeToString()
    }
} catch (e: Exception) {
    null
}

/** InputStream.readNBytes chỉ có từ Android 13. */
private fun java.io.InputStream.docToiDa(n: Int): ByteArray {
    val ra = java.io.ByteArrayOutputStream()
    val dem = ByteArray(8192)
    while (ra.size() < n) {
        val k = read(dem, 0, minOf(dem.size, n - ra.size()))
        if (k < 0) break
        ra.write(dem, 0, k)
    }
    return ra.toByteArray()
}
