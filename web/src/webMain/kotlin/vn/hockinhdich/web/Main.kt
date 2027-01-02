// Điểm vào bản web: nạp nội dung và phông chữ, rồi mở đúng giao diện của app Android.
package vn.hockinhdich.web

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ComposeViewport
import java.io.File
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.preloadFont
import org.json.JSONObject
import vn.hockinhdich.controller.BoDieuKhien
import vn.hockinhdich.model.KhoNoiDung
import vn.hockinhdich.view.ChuDe
import vn.hockinhdich.view.GiaoDien
import vn.hockinhdich.view.LocalPhongHan
import vn.hockinhdich.view.LocalTepNgoai
import vn.hockinhdich.view.SonMai

@OptIn(ExperimentalWasmJsInterop::class)
private fun anManCho(): Unit = js("window.kinhDichXong()")

@OptIn(ExperimentalComposeUiApi::class, ExperimentalResourceApi::class)
fun main() = ComposeViewport("app") {
    var bo by remember { mutableStateOf<BoDieuKhien?>(null) }
    val thuong by preloadFont(Res.font.roboto_400)
    val vua by preloadFont(Res.font.roboto_600, FontWeight.SemiBold)
    val dam by preloadFont(Res.font.roboto_700, FontWeight.Bold)
    val han by preloadFont(Res.font.han_600)
    val kyHieu by preloadFont(Res.font.ky_hieu)
    val boPhong = LocalFontFamilyResolver.current
    var phongXong by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val goi = JSONObject(Res.readBytes("files/noi-dung.json").decodeToString())
        bo = BoDieuKhien(KhoNoiDung(goi::getString), File("kinh-dich"))
    }
    val phong = listOfNotNull(thuong, vua, dam).takeIf { it.size == 3 }?.let { remember(it) { FontFamily(it) } }
    val phongHan = han?.let { remember(it) { FontFamily(it) } }
    // Nạp trước để chữ Hán và ký hiệu nằm lẫn trong câu tiếng Việt cũng hiện được.
    LaunchedEffect(phongHan, kyHieu) {
        val h = phongHan ?: return@LaunchedEffect
        val k = kyHieu ?: return@LaunchedEffect
        boPhong.preload(h)
        boPhong.preload(FontFamily(k))
        phongXong = true
    }

    val b = bo
    if (b != null && phong != null && phongHan != null && phongXong) {
        LaunchedEffect(Unit) { anManCho() }
        CompositionLocalProvider(LocalPhongHan provides phongHan, LocalTepNgoai provides remember(b) { TepWeb(b.saoLuu) }) {
            ChuDe(phong) {
                Box(Modifier.fillMaxSize().background(SonMai.nenChim), Alignment.TopCenter) {
                    Box(Modifier.widthIn(max = 560.dp)) { GiaoDien(b) }
                }
            }
        }
    }
}
