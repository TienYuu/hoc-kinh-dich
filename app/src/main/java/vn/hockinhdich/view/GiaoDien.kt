// Khung app: thanh năm tab ở dưới, chọn màn hình theo điều hướng, nút Quay lại.
package vn.hockinhdich.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import vn.hockinhdich.controller.BoDieuKhien
import vn.hockinhdich.controller.Man
import vn.hockinhdich.controller.MonLaSo
import vn.hockinhdich.controller.Tab
import vn.hockinhdich.view.battu.ManBaiBatTu
import vn.hockinhdich.view.battu.ManBatTu
import vn.hockinhdich.view.battu.ManLapBatTu
import vn.hockinhdich.view.battu.ManXemBatTu
import vn.hockinhdich.view.tuvi.ManBaiTuVi
import vn.hockinhdich.view.tuvi.ManLapLaSo
import vn.hockinhdich.view.tuvi.ManTuVi
import vn.hockinhdich.view.tuvi.ManXemLaSo

@Composable
fun GiaoDien(u: BoDieuKhien) {
    val d = u.dieuHuong
    val cuonQue = rememberLazyListState()
    val cuonBai = rememberLazyListState()
    val cuonTuVi = rememberLazyListState()
    val cuonBatTu = rememberLazyListState()
    val giuCho = rememberSaveableStateHolder()
    // Màn hình đã rời khỏi thì quên vị trí cuộn; màn hình còn nằm dưới thì giữ lại.
    val quayLai = {
        val cu = "${d.tab}/${d.man}"
        d.quayLai()
        giuCho.removeState(cu)
    }
    BackHandler(d.quayLaiDuoc, quayLai)
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { t ->
                    NavigationBarItem(
                        d.tab == t, { d.chonTab(t) }, { ChuHan(t.chu, 20) }, label = { Text(t.ten, maxLines = 1, softWrap = false) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedTextColor = MaterialTheme.colorScheme.primary, unselectedIconColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    )
                }
            }
        },
    ) { le ->
        Box(Modifier.padding(le).consumeWindowInsets(le)) {
            val moQue = { so: Int -> d.mo(Man.ChiTietQue(so)) }
            val moBai = { id: String -> d.mo(Man.DocBai(id)) }
            CompositionLocalProvider(LocalThuatNgu provides u.thuatNgu, LocalTranh provides u.traCuu::tranh) {
                KhungThuatNgu(u.thuatNgu, moBai)
                // Mỗi màn hình giữ vị trí cuộn riêng, nên đọc bài xong quay lại vẫn đúng chỗ đang xem.
                giuCho.SaveableStateProvider("${d.tab}/${d.man}") {
                    when (val m = d.man) {
                        is Man.KetQua -> ManKetQua(u.ketQua, m.id, quayLai, moQue, moBai)
                        is Man.ChiTietQue -> ManChiTietQue(u.traCuu, m.so, quayLai, moQue)
                        is Man.DocBai -> ManDocBai(u.hoc, m.id, quayLai, moBai, moQue)
                        Man.OnTap -> ManOnTap(u.hoc, quayLai)
                        Man.Quiz -> ManQuiz(u.quiz, quayLai, moBai)
                        Man.LapLaSo -> ManLapLaSo(u.tuVi, quayLai)
                        is Man.XemLaSo -> ManXemLaSo(u.tuVi, m.id, quayLai) { d.mo(Man.LapLaSo) }
                        is Man.BaiTuVi -> ManBaiTuVi(u.hocTuVi, m.id, quayLai) { d.mo(Man.BaiTuVi(it)) }
                        Man.LapBatTu -> ManLapBatTu(u.batTu, quayLai)
                        is Man.XemBatTu -> ManXemBatTu(u.batTu, m.id, quayLai) { d.mo(Man.LapBatTu) }
                        is Man.BaiBatTu -> ManBaiBatTu(u.hocBatTu, m.id, quayLai) { d.mo(Man.BaiBatTu(it)) }
                        Man.SaoLuu -> ManSaoLuu(u.saoLuu, quayLai)
                        Man.Goc -> when (d.tab) {
                            Tab.GIEO -> ManGieoQue(u.gieoQue)
                            Tab.QUE -> ManTraCuu(u.traCuu, u.hoc.thuoc, cuonQue, moQue)
                            Tab.HOC -> ManBaiHoc(
                                u.hoc, u.quiz, u.nhatKy.soCanXemLai, cuonBai,
                                MoTuHomNay(moBai, { u.hoc.batDauOn(); d.mo(Man.OnTap) }, { d.mo(Man.Quiz) }) { u.nhatKy.chiCanXemLai = true; d.chonTab(Tab.NHAT_KY) },
                            )
                            Tab.LA_SO -> {
                                val chonMon = { x: MonLaSo -> d.monLaSo = x }
                                if (d.monLaSo == MonLaSo.TU_VI) ManTuVi(u.tuVi, u.hocTuVi, cuonTuVi, chonMon, { u.tuVi.batDauNhap(); d.mo(Man.LapLaSo) }, { d.mo(Man.XemLaSo(it)) }) { d.mo(Man.BaiTuVi(it)) }
                                else ManBatTu(u.batTu, u.hocBatTu, cuonBatTu, chonMon, { u.batTu.batDauNhap(); d.mo(Man.LapBatTu) }, { d.mo(Man.XemBatTu(it)) }) { d.mo(Man.BaiBatTu(it)) }
                            }
                            Tab.NHAT_KY -> ManNhatKy(u.nhatKy, { d.mo(Man.KetQua(it)) }, { d.mo(Man.SaoLuu) }) { d.chonTab(Tab.GIEO) }
                        }
                    }
                }
            }
        }
    }
}
