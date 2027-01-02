// Điều hướng: năm tab, mỗi tab giữ chồng màn hình riêng để nút Quay lại hoạt động đúng.
package vn.hockinhdich.controller

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class Tab(val ten: String, val chu: String) {
    GIEO("Gieo quẻ", "占"), QUE("64 quẻ", "卦"), HOC("Bài học", "學"), LA_SO("Lá số", "命"), NHAT_KY("Nhật ký", "記")
}

sealed interface Man {
    data object Goc : Man
    data class KetQua(val id: Long) : Man
    data class ChiTietQue(val so: Int) : Man
    data class DocBai(val id: String) : Man
    data object OnTap : Man
    data object Quiz : Man
    data object LapLaSo : Man
    data class XemLaSo(val id: Long) : Man
    data class BaiTuVi(val id: String) : Man
    data object LapBatTu : Man
    data class XemBatTu(val id: Long) : Man
    data class BaiBatTu(val id: String) : Man
    data object SaoLuu : Man
}

/** Hai môn cùng nằm trong tab Lá số. */
enum class MonLaSo(val ten: String) { TU_VI("Tử Vi"), BAT_TU("Bát Tự") }

class DieuHuong {
    var monLaSo by mutableStateOf(MonLaSo.TU_VI)
    var tab by mutableStateOf(Tab.GIEO)
        private set
    private val chong = mutableStateMapOf<Tab, List<Man>>()
    private val cua: List<Man> get() = chong[tab].orEmpty()

    val man: Man get() = cua.lastOrNull() ?: Man.Goc
    val quayLaiDuoc: Boolean get() = cua.isNotEmpty() || tab != Tab.GIEO

    /** Bấm lại tab đang mở thì về màn hình đầu của tab. */
    fun chonTab(t: Tab) {
        if (t == tab) chong[t] = emptyList() else tab = t
    }

    fun mo(m: Man) {
        chong[tab] = cua + m
    }

    /** Thay màn hình đang mở, để nút Quay lại không về màn hình nhập đã xong. */
    fun thay(m: Man) {
        chong[tab] = cua.dropLast(1) + m
    }

    fun quayLai() {
        if (cua.isNotEmpty()) chong[tab] = cua.dropLast(1) else tab = Tab.GIEO
    }
}
