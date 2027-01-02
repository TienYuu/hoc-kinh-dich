# Mục lục dự án: app học Kinh Dịch

Đọc file này trước. Tìm lớp hoặc hàm ở phần "Mục lục mã", rồi chỉ mở đúng dòng cần sửa.

## Tiến độ

- [x] Nội dung: 64 quẻ, 93 bài học, bảng tra Mai Hoa và Lục Hào
- [x] Khung Android, Model đọc nội dung
- [x] Màn hình bài học, tra cứu quẻ, thẻ ôn tập
- [x] Gieo quẻ ba đồng xu, Mai Hoa theo giờ và theo số, luận quẻ, nhật ký
- [x] Bản web dùng chung mã với app
- [x] Chạm vào thuật ngữ để xem giải thích
- [x] Đối chiếu quy tắc Lục Hào với sách, luận riêng từng việc, đoạn đọc chung với lời quẻ
- [x] Bổ sung nội dung 64 quẻ: gợi ý có lý do, giảng hào kỹ hơn, chuyện của triệu cổ
- [x] Tranh minh họa tượng của 64 quẻ, kiểu nét mảnh
- [x] Bài đọc trang kết quả, sáu ví dụ luận trọn vẹn, hai bài cách nhớ 64 quẻ
- [x] Quiz theo chủ đề, câu hỏi sinh mới mỗi lần
- [x] Tranh thành thẻ bài, hiện ở đầu trang kết quả, trang 64 quẻ, bài học, ôn tập và quiz
- [x] Bản web cài được vào máy và chạy không cần mạng
- [x] Lời chú Trình Di, Chu Hy ở 64 quẻ, 384 hào; 4.096 lời Tiêu thị Dịch lâm (bản 0.7.1)
- [x] Thêm 27 bài: từ vựng, ngoại ứng, lỗi thường gặp, nguồn gốc và tư tưởng, chuyện bói trong Tả truyện (bản 0.7.2)
- [x] Tử Vi Đẩu Số: 22 bài học, lập lá số, luận tổng thể, từng cung và vận năm (bản 0.9; Mệnh, Thân, cục và 14 chính tinh khớp thư viện iztro trên 236 lá số)
- [x] Thêm 25 bài: đọc Hệ từ, Thuyết quái, Tạp quái; tám án quẻ trong Tăng San Bốc Dịch chạy qua bộ luận; hai bài ví dụ Mai Hoa (bản 0.9.1)
- [ ] Người dùng chạy thử trên điện thoại và góp ý

## Lệnh thường dùng

- Kiểm thử: `./gradlew testDebugUnitTest`. Ảnh chụp các màn hình nằm ở `app/build/anh/`.
- Đóng gói APK: `./gradlew assembleRelease`, file ở `app/build/outputs/apk/release/`.
- Dựng bản web: `sh cong-cu/dong_goi_web.sh`, thêm `--day` để đẩy lên github.io.
- Khóa ký không nằm trong repo. Chép `khoa-ky.properties` vào thư mục gốc trước khi đóng gói. Mất khóa thì bản mới không cài đè lên bản cũ được.
- Tăng `versionCode` trong `app/build.gradle.kts` mỗi khi gửi bản mới.

## Quy tắc làm việc

1. Mỗi file mã bắt đầu bằng một dòng mô tả: Kotlin dùng `// ...`, Python dùng docstring.
2. Thêm hoặc sửa mã xong thì chạy `python3 cong-cu/muc_luc.py`. Không sửa tay phần mục lục mã.
3. Sửa nội dung ở `noi-dung/nguon/`, rồi chạy `python3 cong-cu/dong_goi.py`. Không sửa tay JSON trong `assets`.
4. Mỗi file mã nên dưới 300 dòng và chỉ làm một việc.
5. Bản Kotlin của phần tính toán phải khớp `noi-dung/mau-*.json`.

## Kiến trúc MVC

Chiều gọi: View gửi thao tác cho Controller, Controller gọi Model, rồi đưa kết quả về View. Model không biết View và không dùng lớp Android trong phần tính toán.

| Tầng | Thư mục (trong `app/src/main/`) | Việc | Không được làm |
|---|---|---|---|
| Model, dữ liệu | `assets/noi-dung/` | JSON quẻ, bài học, bảng tra | |
| Model, mã | `java/.../model/` | Kiểu dữ liệu, đọc kho, tính quẻ, nhật ký | Gọi View hoặc Controller |
| Controller | `java/.../controller/` | Nhận thao tác, giữ trạng thái màn hình | Vẽ giao diện, tự tính quẻ |
| View | `java/.../view/` | Vẽ màn hình | Đọc JSON, tính toán |

**Bản web:** module `web/` biên dịch lại nguyên mã `model`, `controller`, `view` của app bằng Compose Multiplatform. Các lớp `java.*`, `org.json` mà app dùng được thay bằng bản nhỏ trong `web/src/webMain/kotlin/thay-the/`. Khi Model dùng thêm hàm mới của `java.*` thì phải bổ sung ở đó. `MainActivity` và `UngDung` chỉ có trên Android. Thêm chữ Hán mới vào nội dung thì phải tạo lại phông `han_600.ttf`.

**Cài vào máy và chạy không cần mạng (bản web):** các file nằm ở `web/src/webMain/resources/`.
- `manifest.webmanifest`, `bieu-tuong/`: tên và biểu tượng để trình duyệt cho cài.
- `sw.js`: lưu toàn bộ file của app vào kho `hoc-kinh-dich` của trình duyệt, so mã SHA-256 từng file, có bản mới thì chỉ tải file đã đổi. Danh sách file do `cong-cu/goi_web.py` điền sau khi dựng, nên không đưa thẳng thư mục dựng lên trang mà chưa chạy bước này.
- `cai-dat.js`: đăng ký `sw.js` sau khi app đã hiện, vẽ thanh trên cùng (cài vào máy, có bản mới). Trang đang mở vẫn chạy bản cũ, lần mở sau là bản mới.

**Đường đi của một lần gieo:** `ManGieoQue` gọi `GieoQueController`, lưu `LuotGieo` vào `KhoNhatKy`, rồi `KetQuaController` nhờ `TinhKetQua` tính lại từ lượt đã lưu bằng `LucHao` và `LuanLucHao` (hoặc `MaiHoa` và `LuanMaiHoa`), và `ManKetQua` hiển thị. Bài ví dụ trong phần học cũng đi qua `TinhKetQua`, nên bảng và lời luận trong bài luôn khớp với app.

**Thẻ bài:** `TheBai` vẽ khung, số, chữ Hán, tranh, hình quẻ và tên; ba cỡ khai ở `CoThe`. Tranh lấy qua `LocalTranh`, do `GiaoDien` nối vào `TraCuuController.tranh`. Màu trên thẻ cố định, không đổi theo chế độ tối.

**Quiz:** `SinhCauHoi` chọn dạng câu theo chủ đề, `DangCauHoi` tạo từng câu từ dữ liệu quẻ và quy tắc tính, `QuizController` giữ bộ câu đang làm và chấm điểm. Thêm dạng mới thì viết một hàm ở `DangCauHoi` rồi khai trong `SinhCauHoi.cacDang`. Mã bài trong câu hỏi (ví dụ `luc-hao-06`) là số thứ tự bài, nên bài mới phải thêm ở cuối nhóm.

**Tử Vi:** `ManLapLaSo` nhập ngày giờ sinh vào `TuViController`, lưu `NguoiSinh` vào `KhoLaSo` (`la-so.json`), rồi `AnSao.lap` tính `LaSo` mỗi lần mở. `LuanTuVi` chấm điểm và ghép lời từ `KhoTuVi`. Bài học Tử Vi đi qua `HocTuViController`, tiến độ ở `tien-do-tu-vi.json`, tách khỏi bài Kinh Dịch.

## Dữ liệu

| File | Nội dung |
|---|---|
| `noi-dung/mau-kiem-thu.json`, `mau-luc-hao.json` | Kết quả của bộ tính Python, để test Kotlin so từng ô |
| `noi-dung/nguon/que/*.txt` | Luận giải tự soạn. Khóa: `@số loại`, `nho`, `tu`, `loi`, `tuong`, `h1`..`h6`, 13 dòng `- ` (gợi ý theo thứ tự `VIEC` trong `dong_goi.py`), `trieu` (chuyện của triệu cổ), `hoi` |
| `noi-dung/nguon/cach.txt` | Số quẻ, cách cư xử quẻ khuyên (đọc nối sau chữ "khuyên"), chiều của sáu hào: `+` thuận, `=` vừa, `-` khó. Dùng cho đoạn đọc chung ở `TongHop` |
| `noi-dung/nguon/trieu.txt` | Triệu cổ: số, Hán, Hán Việt, nghĩa ngắn |
| `noi-dung/nguon/bai-hoc/*.md` | Bài học. `#` là bài, `?` câu hỏi, `?*` câu chỉ dùng trong bài (không đưa vào quiz), `+` đúng, `-` sai, `=` giải thích. Dòng lệnh: `!gieo` khai quẻ mẫu ngay dưới tên bài (cách, lúc, số quẻ, hào động, việc, câu hỏi, kết luận mong đợi), `!bang` hiện bảng quẻ, `!luan` hiện lời luận của app, `!tranh 1,2` hiện tranh, `!mo` ngăn phần lời giải chỉ hiện sau khi bấm |
| `noi-dung/nguon/thuat-ngu.txt` | Thuật ngữ chạm được ở màn hình kết quả: các cách viết, lời giải ngắn, bài liên quan |
| `noi-dung/du-lieu/64-que.json` | Cấu trúc quẻ, họ, thế ứng, nạp giáp, lục thân, phục thần |
| `noi-dung/du-lieu/nguyen-van-han.json` | Nguyên văn chữ Hán, thoán truyện, đại tượng, tiểu tượng |
| `noi-dung/du-lieu/ngo-tat-to-64-que.json` | Bản dịch Ngô Tất Tố đã sửa lỗi quét |
| `noi-dung/du-lieu/ngo-tat-to-loi-da-sua.json` | Danh sách chỗ đã sửa |
| `noi-dung/du-lieu/trinh-di-chu-hy.json` | Lời chú tách từ sách Ngô Tất Tố, `hao` 0 là lời quẻ. Tám chỗ sách quét bị thiếu ghi ở `THIEU` trong `loi_chu.py` |
| `noi-dung/du-lieu/dich-lam-han.json` | Chữ Hán Dịch lâm, 64 quẻ gốc nhân 64 quẻ biến, kèm số câu dịch |
| `noi-dung/nguon/dich-lam.txt` | 3.141 câu dịch Dịch lâm, `số câu dịch`; các lời gần giống nhau dùng chung một câu |
| `assets/noi-dung/dich-lam/NN.json` | 64 lời của một quẻ gốc, theo thứ tự quẻ biến |
| `assets/noi-dung/que-muc-luc.json` | Danh sách gọn 64 quẻ, dùng cho màn hình tra cứu |
| `assets/noi-dung/que/NN.json` | Đủ nội dung một quẻ |
| `assets/noi-dung/bai-hoc.json` | 93 bài kèm câu hỏi, quẻ mẫu và lời giải của bài ví dụ |
| `assets/noi-dung/bang-tra.json` | Ngũ hành, can chi, bát quái, nạp giáp, vượng suy, lục thú, hợp xung, tuần không, dụng thần |
| `noi-dung/nguon/tu-vi/*.txt` | Nghĩa sao, cung, cách cục, lời khuyên, nét nền. Các cột cách nhau bằng dấu gạch đứng, mẫu ghi ở đầu file |
| `noi-dung/nguon/tu-vi/bai-hoc.md` | Bài học Tử Vi, cách viết như `bai-hoc/*.md`. Lệnh riêng: `!ban` khung 12 chi, `!laso` lá số mẫu |
| `noi-dung/mau-tu-vi.json` | 240 lá số do `cong-cu/an_sao.py` tính theo lối tra bảng, để test Kotlin so từng sao |
| `assets/noi-dung/tu-vi/` | `giai-nghia.json` và `bai-hoc.json`, do `python3 cong-cu/dong_goi_tu_vi.py` tạo |

Trang `xem-thu/index.html` dùng để đọc thử nội dung trên trình duyệt, không thuộc app.

Chuỗi `hao` luôn viết từ hào 1 (dưới cùng) lên hào 6; `1` là dương, `0` là âm.

## Quy ước đã chọn

- Lời quẻ, lời hào: chữ Hán và bản Ngô Tất Tố. Phần giảng tự viết, không chép sách còn bản quyền.
- Mai Hoa: tháng, ngày âm lịch; lập quẻ bằng hai số thì không cộng giờ.
- Lục Hào: tháng tính theo tiết khí; lục thân của hào biến tính theo họ bản quái; Mậu khởi Câu Trần, Kỷ khởi Đằng Xà; Thổ nhập mộ ở Thìn.
- Từ 23 giờ (đầu giờ Tý) tính sang ngày mới, sửa ở `LichAm.thoiDiem`.
- Luận quẻ cộng điểm từng lực: từ +2 là Thuận, từ −3 trở xuống là Khó, còn lại là Lưng chừng. Thang điểm này do app đặt ra, không có trong sách cổ; hai mốc chọn để gieo ngẫu nhiên thì ba mức ra gần đều nhau (`LuanTheoViecTest`).

## Quy ước Tử Vi

- An sao theo lối phổ biến ở Việt Nam, gần với Tử Vi Đẩu Số Tân Biên (Vân Đằng Thái Thứ Lang). Hỏa, Linh đi thuận nghịch theo âm dương nam nữ; Khôi, Việt tuổi Canh ở Ngọ, Dần; Lưu Hà Đinh ở Thìn, Canh ở Thân; đại vận khởi tại Mệnh.
- Tháng nhuận tính như tháng chính, người sinh sau ngày 15 chọn được cách kia. Tuổi Canh mặc định Thái Âm hóa Khoa, Thiên Đồng hóa Kỵ, chọn được bản đảo.
- Từ 23 giờ tính sang ngày hôm sau. App không tự chỉnh múi giờ cũ, chỉ nhắc trong bài 2.
- Ba mức Thuận, Vừa, Cần gắng là thang của app; hai mốc chọn để ba mức ra gần đều nhau (`LuanTuViTest`).
- Đã khớp hai lá số mẫu trên mạng (tuvivietnam.vn, nam 24/8/2000 giờ Tuất; tuvigiacngo.com, nam 15/3 năm Giáp Thìn giờ Ngọ). Cả hai đều là Dương nam, nên chiều nghịch của Âm nam, Dương nữ mới chỉ khớp quy tắc trong sách, chưa có lá số thật để so.
- `sao-cung.txt` là phần tự suy từ tính của sao và việc của cung. Phần còn lại viết lại bằng lời riêng từ Tử Vi Đẩu Số Toàn Thư (Wikisource), tuvi.cohoc.net, hocvienlyso.org, tracuutuvi.com.
- Phần lịch sử ở bài 1: Trần Chiêu Ngâm, tạp chí Trung văn Đại học Thành Công, số 75, năm 2021.

## Đối chiếu với sách Lục Hào

Đã so với "Lục Hào Bảo Điển" (Vương Hổ Ứng, An Hạ dịch). Sách còn bản quyền: chỉ dùng để kiểm quy tắc, không chép lời, không chép ví dụ, không đưa file sách vào repo.

- **Khớp sẵn:** nạp giáp, thế ứng, lục thân, nguyệt phá, tuần không, tiến thoái, phục phản ngâm, ám động, nhật phá, tháng theo tiết khí.
- **Đã sửa cho khớp:** thứ tự chọn dụng thần khi có hai hào cùng loại; hợp với tháng là hợp vượng; hào động bị trống hoặc bị phá mà có gốc thì vẫn có tác dụng; nguyên thần và kỵ thần cùng động thì kỵ thần không đáng ngại; ngày xung hào động mạnh thì càng động; hào tĩnh gặp ngày hợp thì tốt, hào động gặp hợp thì bị giữ.
- **Đã thêm:** tam hợp cục, quẻ lục xung và lục hợp, cả quẻ phản ngâm và phục ngâm, du hồn, quy hồn, Thế với Ứng, chỗ xem riêng của 13 việc.
- **Để ngoài:** tam hình (sách coi là nhẹ), mười hai trạng thái trừ mộ, hào vị chi tiết theo cơ thể và nhà cửa.

## Nguồn và ghi công

- Ngô Tất Tố, Kinh Dịch: hết thời hạn bảo hộ tại Việt Nam. App phải ghi tên ông.
- Lời chú Trình Di, Chu Hy: cũng từ bản Ngô Tất Tố, đọc từ PDF quét; đã sửa khoảng 300 lỗi chữ, chưa đọc soát hết.
- Tiêu thị Dịch lâm: chữ Hán bản Văn Uyên Các Tứ khố toàn thư, Kanripo KR3g0029; vài chữ khó đọc lấy theo Subiectum. Claude dịch ra tiếng Việt.
- Nguyên văn chữ Hán: trích từ wengua-data 0.2.0, CC BY-SA 4.0. App phải ghi nguồn này.
- Quy tắc Lục Hào: đối chiếu với "Lục Hào Bảo Điển", Vương Hổ Ứng, An Hạ dịch.
- Bài học nhóm "Nguồn gốc", "Chuyện xưa" và các bài cuối mỗi nhóm: nguồn ở `noi-dung/nguon/nguon-bai-hoc.md`, lời tự viết.
- Tên triệu cổ: đối chiếu từ blog.udn.com/akiralee/6861426; lời giải nghĩa tự viết.

- Phông chữ Hán bản web chỉ gồm chữ app dùng. Thêm chữ mới thì tạo lại `han_600.otf` bằng `pyftsubset` từ NotoSerifCJKtc-SemiBold.otf.
- Phông bản web: Roboto, Noto Serif CJK TC, Noto Sans Symbols 2, giấy phép SIL OFL 1.1.

## Mục lục mã

<!-- MUC-LUC:BAT-DAU -->
### `app/src/main/java/vn/hockinhdich/controller/BoDieuKhien.kt` (28 dòng)
Tạo mọi controller từ kho nội dung và thư mục lưu dữ liệu; dùng chung cho bản Android và bản web.
- 11: `class BoDieuKhien(kho: KhoNoiDung, thuMuc: File)`

### `app/src/main/java/vn/hockinhdich/controller/DieuHuong.kt` (51 dòng)
Điều hướng: năm tab, mỗi tab giữ chồng màn hình riêng để nút Quay lại hoạt động đúng.
- 9: `enum class Tab(val ten: String, val chu: String)`
- 13: `sealed interface Man`
- 14: `· data object Goc : Man`
- 15: `· data class KetQua(val id: Long) : Man`
- 16: `· data class ChiTietQue(val so: Int) : Man`
- 17: `· data class DocBai(val id: String) : Man`
- 18: `· data object OnTap : Man`
- 19: `· data object Quiz : Man`
- 20: `· data object LapLaSo : Man`
- 21: `· data class XemLaSo(val id: Long) : Man`
- 22: `· data class BaiTuVi(val id: String) : Man`
- 25: `class DieuHuong`
- 35: `· fun chonTab(t: Tab)`
- 39: `· fun mo(m: Man)`
- 44: `· fun thay(m: Man)`
- 48: `· fun quayLai()`

### `app/src/main/java/vn/hockinhdich/controller/GieoQueController.kt` (106 dòng)
Màn hình gieo quẻ: câu hỏi, việc, cách gieo, từng lần tung xu; xong thì lưu nhật ký và mở kết quả.
- 20: `class GieoQueController( private val nhatKy: KhoNhatKy, private val moKetQua: (Long) -> Unit, private val bayGio: () -> LocalDateTime = LocalDateTime::now, )`
- 46: `· fun chonCach(c: CachGieo)`
- 50: `· fun nhapSoTren(s: String)`
- 54: `· fun nhapSoDuoi(s: String)`
- 58: `· fun tung()`
- 65: `· fun nhapSoNgua(ngua: Int)`
- 71: `· fun boLanCuoi()`
- 76: `· fun gieoLai()`
- 81: `· fun thoiDiemNay(): ThoiDiem = LichAm.thoiDiem(bayGio())`
- 83: `· fun xemKetQua()`
- 87: `· fun lapMaiHoa()`

### `app/src/main/java/vn/hockinhdich/controller/HocController.kt` (88 dòng)
Bài học và ôn tập: danh sách bài, câu hỏi, ví dụ kèm lời giải, thẻ ghi nhớ 64 quẻ.
- 14: `class HocController( private val kho: KhoNoiDung, private val tienDo: KhoTienDo, private val tinhKetQua: TinhKetQua, private val homNay: () -> LocalDate = LocalDate::now, )`
- 31: `· fun bai(id: String): BaiHoc = kho.bai(id)`
- 33: `· fun baiSau(id: String): BaiHoc? = kho.baiHoc.getOrNull(kho.baiHoc.indexOfFirst)`
- 35: `· fun luaChon(id: String, cau: Int): Int? = daChon["$id/$cau"]`
- 38: `· fun traLoi(id: String, cau: Int, phuongAn: Int)`
- 50: `· fun viDu(id: String): KetQua? = viDu.getOrPut(id)`
- 52: `· fun daMoLoiGiai(id: String): Boolean`
- 54: `· fun moLoiGiai(id: String)`
- 58: `· fun tomTat(so: Int): QueTomTat = kho.tomTat(so)`
- 69: `· fun soTheCanOn(): Int = tienDo.canOn(homNay()).size`
- 71: `· fun batDauOn()`
- 76: `· fun lat()`
- 81: `· fun danhGia(nho: Boolean)`

### `app/src/main/java/vn/hockinhdich/controller/HocTuViController.kt` (37 dòng)
Bài học Tử Vi: tiến độ và câu trả lời, lưu riêng với bài học Kinh Dịch.
- 25: `· fun bai(id: String): BaiHoc`
- 26: `· fun baiSau(id: String): BaiHoc? = bai.getOrNull(bai.indexOfFirst)`
- 27: `· fun luaChon(id: String, cau: Int): Int? = daChon["$id/$cau"]`
- 30: `· fun traLoi(id: String, cau: Int, phuongAn: Int)`

### `app/src/main/java/vn/hockinhdich/controller/KetQuaController.kt` (45 dòng)
Màn hình kết quả: mở lượt gieo đã lưu, đổi dụng thần, ghi chú.
- 19: `· fun xem(id: Long): KetQua?`
- 25: `· fun chonDungThan(id: Long, d: DungThan)`
- 27: `· fun ghiChu(l: LuotGieo): String`
- 29: `· fun daSuaGhiChu(l: LuotGieo): Boolean = ghiChu(l) != l.ghiChu`
- 31: `· fun goGhiChu(id: Long, chu: String)`
- 35: `· fun luuGhiChu(id: Long)`

### `app/src/main/java/vn/hockinhdich/controller/NhatKyController.kt` (43 dòng)
Màn hình nhật ký: danh sách lượt gieo, xóa có hoàn tác.
- 19: `· fun taiLai()`
- 23: `· fun ban(l: LuotGieo): QueTomTat = kho.theoHao(l.hao)`
- 25: `· fun bien(l: LuotGieo): QueTomTat? =`
- 28: `· fun xoa(l: LuotGieo)`
- 34: `· fun hoanTac()`
- 40: `· fun boHoanTac()`

### `app/src/main/java/vn/hockinhdich/controller/QuizController.kt` (87 dòng)
Quiz: chọn chủ đề và số câu, trả lời từng câu, chấm điểm, làm lại câu sai.
- 39: `· fun diemCua(c: ChuDeQuiz): DiemQuiz? = diem[c]`
- 40: `· fun tenBai(id: String): String = kho.bai(id).tieuDe`
- 42: `· fun batDau(c: ChuDeQuiz)`
- 47: `· fun lamLaiCauSai()`
- 60: `· fun chon(phuongAn: Int)`
- 67: `· fun tiep()`
- 77: `· fun doiChuDe()`

### `app/src/main/java/vn/hockinhdich/controller/ThuatNguController.kt` (30 dòng)
Giải thích thuật ngữ: tìm từ trong câu, giữ từ đang mở và bài học liên quan.
- 17: `· fun tach(cau: String, daGach: MutableSet<String> = mutableSetOf()): List<Manh> = tim.tach(cau, daGach)`
- 19: `· fun theoTen(ten: String): ThuatNgu? = kho.thuatNgu.find`
- 21: `· fun mo(t: ThuatNgu)`
- 25: `· fun dong()`
- 29: `· fun tenBai(t: ThuatNgu): String = kho.bai(t.idBai).tieuDe`

### `app/src/main/java/vn/hockinhdich/controller/TinhKetQua.kt` (61 dòng)
Từ một lượt gieo, tính quẻ, lời cần đọc và lời luận; dùng cho màn hình kết quả và bài học có ví dụ.
- 23: `data class LoiDaChon(val tieuDe: String, val chinh: Boolean, val loi: DoanLoi)`
- 26: `data class KetQua( val luot: LuotGieo, val thoiDiem: ThoiDiem, val ban: QueDayDu, val bien: QueDayDu?, val ho: QueTomTat, val cacLoi: List<LoiDaChon>, val goiY: String, val bang: BangLucHao?, val maiHoa: QueMaiHoa?, val luan: KetLuan, val tongHop: String, val loiLam: LoiLam, )`
- 33: `· fun tinh(l: LuotGieo): KetQua`

### `app/src/main/java/vn/hockinhdich/controller/TraCuuController.kt` (35 dòng)
Màn hình tra cứu 64 quẻ: tìm không dấu theo tên, số, chữ Hán hoặc câu nhớ.
- 28: `· fun que(so: Int): QueDayDu = kho.que(so)`
- 29: `· fun dichLam(so: Int): List<LoiLam> = kho.dichLam(so)`
- 30: `· fun tranh(so: Int): Tranh? = kho.tranh(so)`
- 31: `· fun tomTat(so: Int): QueTomTat = kho.tomTat(so)`

### `app/src/main/java/vn/hockinhdich/controller/TuViController.kt` (151 dòng)
Lập và luận lá số Tử Vi: nhập ngày giờ sinh, lưu, chọn cung, chọn năm xem vận.
- 26: `enum class PhanLuan(val ten: String)`
- 28: `class TuViController( private val kho: KhoTuVi, private val khoLaSo: KhoLaSo, private val moLaSo: (Long) -> Unit, private val homNay: () -> LocalDate = LocalDate::now, )`
- 54: `· fun nhapNgay(s: String)`
- 55: `· fun nhapThang(s: String)`
- 56: `· fun nhapNam(s: String)`
- 59: `· fun batDauNhap(p: NguoiSinh? = null)`
- 90: `· fun lap()`
- 99: `· fun xoa(p: NguoiSinh)`
- 105: `· fun hoanTac()`
- 111: `· fun boHoanTac()`
- 122: `· fun laSo(id: Long): LaSo?`
- 129: `· fun moXem(id: Long)`
- 137: `· fun chonCung(c: ChucNang)`
- 142: `· fun doiNam(l: LaSo, buoc: Int)`
- 146: `· fun tongLuan(l: LaSo): List<DoanLuan> = luan.tongLuan(l)`
- 147: `· fun luanCung(l: LaSo, c: ChucNang): LuanCung = luan.cung(l, l.theo(c))`
- 148: `· fun luanVan(l: LaSo): LuanVan = luan.van(l, namXem.coerceIn(l.ngayAm.nam, l.ngayAm.nam + 119))`
- 149: `· fun phuTinh(ten: String): NghiaPhuTinh? = kho.phuTinh[ten]`
- 150: `· fun trangSinh(ten: String): String = kho.trangSinh.getValue(ten)`

### `app/src/main/java/vn/hockinhdich/controller/UngDung.kt` (12 dòng)
Giữ bộ điều khiển của bản Android để dữ liệu sống qua lần xoay màn hình.
- 8: `class UngDung(app: Application) : AndroidViewModel(app)`

### `app/src/main/java/vn/hockinhdich/model/CaQue.kt` (102 dòng)
Xét cả quẻ: tam hợp cục, quẻ lục xung và lục hợp, phản ngâm, phục ngâm, du hồn, quy hồn.
- 5: `data class TamHop(val chi: List<Chi>, val hanh: Hanh, val thieu: Chi?, val viTri: Set<Int>, val chuaChac: Boolean)`
- 7: `object CaQue`
- 8: `· enum class Kieu`
- 17: `· fun tamHop(b: BangLucHao): TamHop?`
- 29: `· fun xetTamHop(t: TamHop, dich: Hanh): YLuan`
- 49: `· fun kieu(hao: String): Kieu`
- 58: `· fun xetXungHop(b: BangLucHao, viec: Viec): YLuan?`
- 79: `· fun xetNgam(b: BangLucHao): YLuan?`
- 91: `· fun xetHon(b: BangLucHao, viec: Viec): YLuan?`

### `app/src/main/java/vn/hockinhdich/model/DangCauHoi.kt` (257 dòng)
Từng dạng câu hỏi quiz sinh ra từ dữ liệu quẻ và quy tắc tính; mỗi hàm tạo một câu ngẫu nhiên.
- 8: `· fun hoi(dang: String, bai: String, chu: String, dung: String, sai: Collection<String>, giai: String): CauQuiz`
- 22: `· fun hinhTen(): CauQuiz`
- 27: `· fun tranhTen(): CauQuiz`
- 33: `· fun yTen(): CauQuiz`
- 38: `· fun tenCach(): CauQuiz`
- 49: `· fun chuQuai(): CauQuiz`
- 59: `· fun doiHao(): CauQuiz`
- 74: `· fun quaiHinh(): CauQuiz`
- 79: `· fun quaiTuong(): CauQuiz`
- 84: `· fun quaiHanh(): CauQuiz`
- 89: `· fun sinhKhac(): CauQuiz`
- 100: `· fun chiHanh(): CauQuiz`
- 106: `· fun xungHop(): CauQuiz`
- 113: `· fun gio(): CauQuiz`
- 121: `· fun theDung(): CauQuiz`
- 139: `· fun theODau(): CauQuiz`
- 151: `· fun lapSo(): CauQuiz`
- 162: `· fun chiaSau(): CauQuiz`
- 167: `· fun mua(): CauQuiz`
- 176: `· fun lucThan(): CauQuiz`
- 183: `· fun dungThan(): CauQuiz`
- 193: `· fun nguyenKy(): CauQuiz`
- 201: `· fun tuanKhong(): CauQuiz`
- 209: `· fun nguyetPha(): CauQuiz`
- 214: `· fun theUng(): CauQuiz`
- 219: `· fun lucThu(): CauQuiz`
- 226: `· fun sucThang(): CauQuiz`
- 233: `· fun hoa(): CauQuiz`

### `app/src/main/java/vn/hockinhdich/model/GieoXu.kt` (31 dòng)
Gieo quẻ bằng ba đồng xu: sinh ngẫu nhiên và đổi sáu lần gieo thành quẻ.
- 7: `data class LanGieo(val ngua: Int)`
- 20: `object GieoXu`
- 24: `· fun tung(): List<Boolean> = List(3)`
- 26: `· fun thanhLan(xu: List<Boolean>): LanGieo = LanGieo(xu.count)`
- 28: `· fun hao(lan: List<LanGieo>): String = lan.joinToString("")`
- 30: `· fun haoDong(lan: List<LanGieo>): List<Int> = lan.indices.filter`

### `app/src/main/java/vn/hockinhdich/model/KetLuan.kt` (47 dòng)
Kiểu dữ liệu chung của phần luận quẻ: việc hỏi, dụng thần, ý luận có điểm, kết luận.
- 5: `enum class Viec(val ten: String, val dungThan: DungThan)`
- 15: `enum class DungThan(val ten: String, val nghia: String, val lucThan: LucThan?)`
- 25: `enum class Muc(val ten: String)`
- 38: `enum class Nhom(val ten: String)`
- 43: `data class YLuan(val diem: Int, val chu: String, val nhom: Nhom = Nhom.SUC)`
- 45: `data class KetLuan(val muc: Muc, val tomTat: String, val lyDo: List<YLuan>, val thoiGian: String)`

### `app/src/main/java/vn/hockinhdich/model/KhoNhatKy.kt` (71 dòng)
Nhật ký gieo quẻ: chỉ lưu dữ kiện gốc, lời luận được tính lại khi mở. Ghi JSON vào bộ nhớ riêng của app.
- 9: `enum class CachGieo(val ten: String)`
- 15: `data class LuotGieo( val id: Long, val luc: LocalDateTime, val cach: CachGieo, val cauHoi: String, val viec: Viec, val hao: String, val dong: List<Int>, val dungThan: DungThan, val ghiChu: String = "", )`
- 21: `internal fun File.ghiAnToan(chu: String)`
- 33: `· fun tim(id: Long): LuotGieo? = tatCa.find`
- 35: `· fun them(l: LuotGieo)`
- 37: `· fun sua(l: LuotGieo)`
- 39: `· fun xoa(id: Long)`
- 42: `· fun khoiPhuc(l: LuotGieo)`

### `app/src/main/java/vn/hockinhdich/model/KhoTienDo.kt` (95 dòng)
Tiến độ học: bài đã xong, thẻ ghi nhớ 64 quẻ theo cách ôn giãn dần (Leitner), kết quả quiz.
- 10: `data class The(val hop: Int, val henOn: LocalDate)`
- 13: `data class DemDang(val dung: Int, val sai: Int)`
- 16: `data class DiemQuiz(val soLan: Int, val caoNhat: Int)`
- 52: `· fun danhDauXong(idBai: String)`
- 57: `· fun traLoi(so: Int, nho: Boolean, homNay: LocalDate)`
- 65: `· fun canOn(homNay: LocalDate, moi: Int = 8): List<Int>`
- 70: `· fun ghiCauQuiz(dang: String, dung: Boolean)`
- 76: `· fun ghiDiemQuiz(chuDe: ChuDeQuiz, phanTram: Int)`

### `app/src/main/java/vn/hockinhdich/model/LichAm.kt` (128 dòng)
Đổi dương lịch sang âm lịch Việt Nam, can chi ngày giờ và chi tháng theo tiết khí.
- 11: `data class NgayAm(val ngay: Int, val thang: Int, val nam: Int, val nhuan: Boolean)`
- 16: `data class ThoiDiem( val ngayAm: NgayAm, val canChiNgay: CanChi, val chiGio: Chi, val chiThangTiet: Chi, )`
- 21: `object LichAm`
- 27: `· fun thoiDiem(luc: LocalDateTime): ThoiDiem`
- 32: `· fun canChiNgay(ngay: LocalDate): CanChi`
- 38: `· fun chiThangTiet(luc: LocalDateTime): Chi`
- 43: `· fun doiSangAm(ngay: LocalDate): NgayAm`

### `app/src/main/java/vn/hockinhdich/model/LichDoi.kt` (20 dòng)
Kiểm ngày dương lịch và đổi ngày âm sang dương, dùng cho ô nhập ngày sinh.
- 6: `object LichDoi`
- 8: `· fun duong(nam: Int, thang: Int, ngay: Int): LocalDate?`
- 15: `· fun duongTuAm(a: NgayAm): LocalDate?`

### `app/src/main/java/vn/hockinhdich/model/LuanLucHao.kt` (121 dòng)
Luận bảng Lục Hào theo dụng thần: xét sức, hào động, cả quẻ, riêng từng việc rồi kết luận và đoán thời gian.
- 5: `object LuanLucHao`
- 7: `· data class DungThanDaChon(val hao: HaoLucHao, val phuc: PhucThan?)`
- 13: `· fun chonDungThan(b: BangLucHao, d: DungThan): DungThanDaChon`
- 28: `· fun luan(b: BangLucHao, d: DungThan, viec: Viec): KetLuan`

### `app/src/main/java/vn/hockinhdich/model/LuanMaiHoa.kt` (91 dòng)
Luận quẻ Mai Hoa: so Thể với Dụng, mùa, quẻ hỗ, quẻ biến rồi kết luận.
- 5: `object LuanMaiHoa`
- 6: `· fun luan(q: QueMaiHoa, chiThang: Chi, viec: Viec): KetLuan`

### `app/src/main/java/vn/hockinhdich/model/LuanTheoViec.kt` (268 dòng)
Luận riêng cho từng việc: quan hệ với Thế, Thế và Ứng, lục thân giữ Thế, và điểm cần xem của mỗi loại câu hỏi.
- 11: `object LuanTheoViec`
- 12: `· fun xet(b: BangLucHao, d: DungThan, c: DungThanDaChon, viec: Viec): List<YLuan> = Xet(b, d, c, viec).ketQua()`
- 239: `· fun xet(b: BangLucHao, c: DungThanDaChon, coTrom: Boolean)`

### `app/src/main/java/vn/hockinhdich/model/LucHao.kt` (115 dòng)
Lập bảng Lục Hào: họ quẻ, thế ứng, nạp giáp, lục thân, lục thú, tuần không, vượng suy, phục thần.
- 4: `enum class LucThan(val ten: String)`
- 18: `enum class LucThu(val ten: String, val nghia: String)`
- 39: `data class HaoBien(val canChi: CanChi, val lucThan: LucThan)`
- 41: `data class HaoLucHao( val viTri: Int, val duong: Boolean, val canChi: CanChi, val lucThan: LucThan, val lucThu: LucThu, val vuongSuy: VuongSuy, val tuanKhong: Boolean, val nguyetPha: Boolean, val bien: HaoBien?, )`
- 50: `data class PhucThan(val viTri: Int, val canChi: CanChi, val lucThan: LucThan)`
- 52: `data class BangLucHao( val hao: String, val queBien: String, val ho: Quai, val theHe: String, val the: Int, val ung: Int, val ngay: CanChi, val chiThang: Chi, val cacHao: List<HaoLucHao>, val phucThan: List<PhucThan>, )`
- 60: `object LucHao`
- 83: `· fun napGiap(hao: String): List<CanChi>`
- 96: `· fun lap(hao: String, dong: List<Int>, ngay: CanChi, chiThang: Chi): BangLucHao`

### `app/src/main/java/vn/hockinhdich/model/MaiHoa.kt` (50 dòng)
Lập quẻ Mai Hoa theo thời gian hoặc theo hai số, xác định Thể và Dụng.
- 4: `enum class TheDung(val ten: String, val nghia: String)`
- 23: `data class QueMaiHoa(val ban: String, val dong: Int)`
- 35: `object MaiHoa`
- 36: `· fun lap(soTren: Int, soDuoi: Int, tong: Int): QueMaiHoa =`
- 39: `· fun theoHaiSo(soTren: Int, soDuoi: Int): QueMaiHoa =`
- 43: `· fun theoThoiGian(chiNam: Chi, thang: Int, ngay: Int, chiGio: Chi): QueMaiHoa`
- 48: `· fun theoThoiDiem(td: ThoiDiem): QueMaiHoa =`

### `app/src/main/java/vn/hockinhdich/model/NguHanh.kt` (97 dòng)
Ngũ hành, can chi, tám quẻ đơn và các quan hệ sinh, khắc, xung, hợp. Không phụ thuộc Android.
- 4: `enum class Hanh(val ten: String)`
- 17: `enum class Can(val ten: String)`
- 26: `enum class Chi(val ten: String, val hanh: Hanh)`
- 49: `data class CanChi(val can: Can, val chi: Chi)`
- 50: `· override fun toString()`
- 61: `enum class Quai( val ten: String, val hao: String, val hanh: Hanh, val tuong: String, val nguoi: String, val coThe: String, val huong: String, )`
- 83: `enum class VuongSuy(val ten: String)`

### `app/src/main/java/vn/hockinhdich/model/NoiDung.kt` (123 dòng)
Kiểu dữ liệu nội dung (quẻ, bài học) và kho đọc JSON; hàm mở file được truyền vào để không phụ thuộc Android.
- 8: `data class QueTomTat( val so: Int, val ten: String, val tenDayDu: String, val chuHan: String, val hao: String, val loai: String, val cauNho: String, )`
- 14: `data class DoanLoi( val han: String, val hanViet: String, val ngoTatTo: String, val giai: String, val chieu: Muc, val trinhDi: String = "", val chuHy: String = "", )`
- 20: `data class LoiLam(val han: String, val dich: String)`
- 22: `data class QueDayDu( val tomTat: QueTomTat, val queHo: Int, val queDao: Int, val queDoi: Int, val tuKhoa: List<String>, val loiQue: DoanLoi, val tuongHan: String, val tuongGiai: String, val loiHao: List<DoanLoi>, val loiDung: DoanLoi?, /** Cách cư xử mà quẻ khuyên, đọc nối sau chữ "khuyên". */ val cach: String, val trieuHan: String, val trieuTen: String, val trieuNghia: String, val trieuChuyen: String, val goiY: Map<String, String>, val tuHoi: String, val coTranh: Boolean, )`
- 34: `data class CauHoi(val hoi: String, val phuongAn: List<String>, val dung: Int, val giaiThich: String, val rieng: Boolean = false)`
- 37: `data class GieoMau(val luot: LuotGieo, val mongDoi: Muc)`
- 39: `data class BaiHoc( val id: String, val nhom: String, val thuTu: Int, val tieuDe: String, val noiDung: String, val cauHoi: List<CauHoi>, /** Phần chỉ hiện sau khi người học bấm mở; null là bài không có lời giải riêng. */ val loiGiai: String?, val gieo: GieoMau?, )`
- 45: `class KhoNoiDung(internal val doc: (String) -> String)`
- 57: `· fun tomTat(so: Int): QueTomTat`
- 58: `· fun theoHao(hao: String): QueTomTat = theoHao.getValue(hao)`
- 59: `· fun bai(id: String): BaiHoc`
- 60: `· fun que(so: Int): QueDayDu = daDoc.getOrPut(so)`
- 63: `· fun dichLam(ban: Int): List<LoiLam> = lamDaDoc.getOrPut(ban)`
- 68: `· fun tranh(so: Int): Tranh? = if (que(so).coTranh) docTranh(JSONObject(doc("tranh/$)`
- 73: `· fun loi(que: QueDayDu, viTri: Int?): DoanLoi = when (viTri)`
- 122: `internal fun JSONArray.doiTuong(): List<JSONObject> = List(length())`
- 123: `internal fun JSONArray.chuoi(): List<String> = List(length())`

### `app/src/main/java/vn/hockinhdich/model/SinhCauHoi.kt` (72 dòng)
Sinh câu hỏi quiz từ dữ liệu quẻ và quy tắc tính, trộn với câu hỏi trong bài học.
- 6: `enum class ChuDeQuiz(val ten: String, val moTa: String)`
- 16: `data class CauQuiz( val cau: CauHoi, val dang: String, val bai: String, val hao: String? = null, val dong: List<Int> = emptyList(), val tranh: Int? = null, )`
- 27: `· fun bo(chuDe: ChuDeQuiz, soCau: Int, trongSo: (String) -> Double =)`

### `app/src/main/java/vn/hockinhdich/model/SucHao.kt` (100 dòng)
Xét sức của một hào: với tháng, với ngày, tuần không, hào biến; và hào động có đủ lực tác động hay không.
- 4: `object SucHao`
- 6: `· fun mo(h: Hanh): Chi? = when (h)`
- 14: `· fun xetThang(chi: Chi, thang: Chi): YLuan`
- 30: `· fun xetNgay(chi: Chi, ngay: Chi, dong: Boolean, manh: Boolean): YLuan`
- 49: `· fun xetKhong(chi: Chi, ngay: Chi, coGoc: Boolean): YLuan`
- 55: `· fun xetBien(chi: Chi, bien: Chi): YLuan`
- 70: `· fun suc(b: BangLucHao, chi: Chi, dong: Boolean = false): Int`
- 76: `· fun coGoc(b: BangLucHao, chi: Chi): Boolean`
- 81: `· fun amDong(b: BangLucHao, h: HaoLucHao): Boolean =`
- 85: `· fun conLuc(b: BangLucHao, h: HaoLucHao): Boolean`
- 99: `· fun biGiu(b: BangLucHao, h: HaoLucHao): Boolean = h.dong && (h.chi.hop == b.ngay.chi || h.bien!!.canChi.chi == h.chi.hop)`

### `app/src/main/java/vn/hockinhdich/model/TimThuatNgu.kt` (35 dòng)
Tìm thuật ngữ trong một câu và cắt câu thành các mảnh, để View gạch chân mảnh nào chạm được.
- 4: `data class ThuatNgu(val ten: String, val cachViet: List<String>, val nghia: String, val idBai: String)`
- 7: `data class Manh(val chu: String, val thuatNgu: ThuatNgu?)`
- 9: `class TimThuatNgu(tatCa: List<ThuatNgu>)`
- 15: `· fun tach(cau: String, daGach: MutableSet<String>): List<Manh>`

### `app/src/main/java/vn/hockinhdich/model/TinhQue.kt` (41 dòng)
Phép tính trên quẻ sáu hào: hào biến, quẻ hỗ, và quy tắc chọn lời để đọc theo số hào động.
- 5: `object TinhQue`
- 6: `· fun doiHao(hao: String, viTri: Collection<Int>): String =`
- 9: `· fun queHo(hao: String): String = hao.substring(1, 4) + hao.substring(2, 5)`
- 11: `· fun quaiDuoi(hao: String): Quai = Quai.theoHao(hao.take(3))`
- 13: `· fun quaiTren(hao: String): Quai = Quai.theoHao(hao.drop(3))`
- 16: `· fun chonLoi(hao: String, dong: List<Int>): List<LoiCanDoc>`
- 34: `data class LoiCanDoc(val oQueBien: Boolean, val viTri: Int?, val chinh: Boolean)`

### `app/src/main/java/vn/hockinhdich/model/TongHop.kt` (51 dòng)
Ghép phần tính (Lục Hào hoặc Mai Hoa) với lời quẻ thành một đoạn, để hai bên không nói ngược nhau.
- 5: `object TongHop`
- 7: `· fun viet(cachTinh: String, muc: Muc, loi: String, chieu: Muc, tenQue: String, cach: String): String`
- 29: `· fun khaNang(viec: Viec, muc: Muc): String`

### `app/src/main/java/vn/hockinhdich/model/Tranh.kt` (26 dòng)
Tranh minh họa một quẻ: danh sách hình (đường SVG, khóa màu) và hàm đọc từ JSON.
- 8: `class HinhVe(val d: String, val to: Char?, val ke: Char?, val day: Float, val trong: List<HinhVe>?)`
- 11: `class Tranh(val moTa: String, val hinh: List<HinhVe>)`
- 18: `internal fun docTranh(o: JSONObject)`

### `app/src/main/java/vn/hockinhdich/model/tuvi/AnSao.kt` (174 dòng)
An sao Tử Vi theo lối phổ biến ở Việt Nam (Tử Vi Đẩu Số Tân Biên); mọi vị trí tính bằng số cung, Tý là 0, Hợi là 11.
- 10: `object AnSao`
- 49: `· fun napAm(cc: CanChi): String`
- 55: `· fun hanhNapAm(ten: String): Hanh = Hanh.entries.first`
- 58: `· fun canCung(canNam: Can, chi: Int): Can = Can.entries[(canNam.ordinal % 5 * 2 + 2 + (chi + 10) % 12) % 10]`
- 60: `· fun menh(g: Goc): Int = (g.thang + 1 - g.gio.ordinal).mod(12)`
- 61: `· fun than(g: Goc): Int = (g.thang + 1 + g.gio.ordinal).mod(12)`
- 63: `· fun cuc(g: Goc): Cuc`
- 69: `· fun tuVi(cuc: Int, ngay: Int): Int`
- 76: `· fun viTri(g: Goc): Map<String, Int>`
- 133: `· fun tuHoa(can: Can, canhAmKy: Boolean = false): Map<String, Hoa>`
- 138: `· fun triet(can: Can): Set<Int> = (8 - 2 * (can.ordinal % 5)).let`
- 140: `· fun trangSinh(cuc: Cuc, chieu: Int, cung: Int): String`
- 145: `· fun doSang(sao: String, cung: Int): DoSang? =`
- 148: `· fun goc(p: NguoiSinh): Goc`
- 155: `· fun lap(p: NguoiSinh): LaSo`

### `app/src/main/java/vn/hockinhdich/model/tuvi/KhoLaSo.kt` (46 dòng)
Lá số đã lưu: chỉ ghi dữ kiện sinh, lá số được tính lại khi mở. Nằm trong bộ nhớ riêng của app, không gửi đi đâu.
- 16: `· fun tim(id: Long): NguoiSinh? = tatCa.find`
- 19: `· fun luu(p: NguoiSinh)`
- 21: `· fun xoa(id: Long)`

### `app/src/main/java/vn/hockinhdich/model/tuvi/KhoTuVi.kt` (68 dòng)
Nội dung chữ của phần Tử Vi: nghĩa sao, cung, cách cục, lời khuyên và bài học; đọc từ assets/noi-dung/tu-vi.
- 13: `data class NghiaChinhTinh( val ten: String, val han: String, val hanh: String, val nhom: String, val gon: String, val tinh: String, val sang: String, val ham: String, val cung: Map<String, String>, )`
- 18: `enum class LoaiPhu`
- 20: `data class NghiaPhuTinh(val ten: String, val han: String, val loai: LoaiPhu, val nghia: String)`
- 23: `data class NghiaCung(val ten: String, val han: String, val chuVe: String, val cachDoc: String, val khuyen: List<String>)`
- 25: `data class CachCuc(val ma: String, val ten: String, val han: String, val dieuKien: String, val nghia: String)`
- 56: `· fun cung(c: ChucNang): NghiaCung = cung.getValue(c.ten)`
- 57: `· fun nen(khoa: String): String = nen.getString(khoa)`

### `app/src/main/java/vn/hockinhdich/model/tuvi/KieuTuVi.kt` (81 dòng)
Kiểu dữ liệu của lá số Tử Vi: người sinh, mười hai cung, sao đã an, cục, bản mệnh. Không phụ thuộc Android.
- 12: `enum class ChucNang(val ten: String)`
- 17: `enum class DoSang(val ten: String, val chu: String)`
- 23: `enum class Hoa(val ten: String)`
- 25: `enum class Cuc(val ten: String, val so: Int, val hanh: Hanh)`
- 31: `data class SaoAn(val ten: String, val chinh: Boolean, val sang: DoSang?, val hoa: Hoa?)`
- 33: `data class Cung( val chi: Chi, val can: Can, val chucNang: ChucNang, val laThan: Boolean, val sao: List<SaoAn>, val trangSinh: String, val tuan: Boolean, val triet: Boolean, /** Tuổi âm bắt đầu đại vận mười năm ở cung này. */ val daiVan: Int, )`
- 41: `· fun co(ten: String): Boolean`
- 45: `data class TuyChon( /** Sinh sau ngày 15 của tháng nhuận thì tính sang tháng sau. */ val nhuanChiaDoi: Boolean = false, /** Tuổi Canh: Thiên Đồng hóa Khoa, Thái Âm hóa Kỵ; mặc định là ngược lại. */ val canhAmKy: Boolean = false, )`
- 53: `data class NguoiSinh( val id: Long, val ten: String, val nam: Boolean, val ngay: LocalDate, val gio: Int, val tuyChon: TuyChon = TuyChon(), )`
- 58: `data class Goc(val namSinh: CanChi, val thang: Int, val ngay: Int, val gio: Chi, val nam: Boolean)`
- 66: `class LaSo( val nguoi: NguoiSinh, val ngayAm: NgayAm, val goc: Goc, val cuc: Cuc, val banMenh: String, val hanhMenh: Hanh, /** Xếp theo địa chi, từ Tý tới Hợi. */ val cung: List<Cung>, )`
- 74: `· fun theo(c: ChucNang): Cung`
- 75: `· fun cuaSao(ten: String): Cung = cung.first`
- 76: `· fun xungChieu(c: Cung): Cung`
- 77: `· fun tamHop(c: Cung): List<Cung> = listOf(4, 8).map`
- 80: `· fun tuChinh(c: Cung): List<Cung> = listOf(c) + tamHop(c) + xungChieu(c)`

### `app/src/main/java/vn/hockinhdich/model/tuvi/LuanTuVi.kt` (162 dòng)
Luận lá số: chấm từng cung theo sao tại cung và sao chiếu về, rồi ghép thành lời kèm lý do; tổng luận và luận vận năm.
- 5: `enum class MucCung(val ten: String)`
- 8: `data class LyDo(val diem: Int, val chu: String)`
- 11: `data class LoiSao(val sao: SaoAn, val nghia: NghiaChinhTinh, val muon: Boolean, val taiCung: String, val doSang: String?)`
- 13: `data class LuanCung( val cung: Cung, val nghia: NghiaCung, val muc: MucCung, val diem: Int, val tomTat: String, val loiSao: List<LoiSao>, val lyDo: List<LyDo>, val khuyen: String, )`
- 18: `data class DoanLuan(val tieuDe: String, val cau: List<String>)`
- 20: `data class LuanVan(val han: NamHan, val daiVan: LuanCung?, val nam: List<String>, val muc: MucCung, val khuyen: String)`
- 23: `· fun cung(l: LaSo, c: Cung): LuanCung`
- 78: `· fun tatCa(l: LaSo): List<LuanCung> = ChucNang.entries.map`
- 80: `· fun tongLuan(l: LaSo): List<DoanLuan>`
- 118: `· fun van(l: LaSo, nam: Int): LuanVan`

### `app/src/main/java/vn/hockinhdich/model/tuvi/TimCachCuc.kt` (55 dòng)
Dò các cách cục quanh cung Mệnh; điều kiện viết bằng lời ở noi-dung/nguon/tu-vi/cach-cuc.txt.
- 6: `object TimCachCuc`
- 8: `· fun tim(l: LaSo): List<String> = DO.filter`

### `app/src/main/java/vn/hockinhdich/model/tuvi/VanHan.kt` (31 dòng)
Vận hạn của lá số: đại vận mười năm, tiểu hạn, cung lưu niên và chín sao lưu của năm đang xem.
- 9: `data class NamHan( val nam: Int, val canChi: CanChi, val tuoi: Int, val daiVan: Cung?, val tieuHan: Cung, val luuNien: Cung, val saoLuu: Map<Cung, List<String>>, )`
- 13: `object VanHan`
- 16: `· fun canChiNam(nam: Int)`
- 19: `· fun xem(l: LaSo, nam: Int): NamHan`

### `app/src/main/java/vn/hockinhdich/view/BangLucHaoView.kt` (72 dòng)
Bảng Lục Hào sáu hàng, hào 6 ở trên: lục thú, lục thân, can chi, vạch, Thế Ứng, hào biến.
- 24: `fun BangLucHaoView(b: BangLucHao)`

### `app/src/main/java/vn/hockinhdich/view/ChuDe.kt` (69 dòng)
Màu sắc và kiểu chữ: đỏ sơn mài, vàng thếp, có bản sáng và tối.
- 18: `object SonMai`
- 56: `val LocalPhongHan`
- 67: `fun ChuDe(phong: FontFamily? = null, noiDung: @Composable () -> Unit)`

### `app/src/main/java/vn/hockinhdich/view/ChuThuatNgu.kt` (82 dòng)
Chữ có thuật ngữ gạch chân, chạm vào thì mở khung giải thích từ dưới lên.
- 34: `val LocalThuatNgu = staticCompositionLocalOf<ThuatNguController>`
- 40: `fun ganThuatNgu(cacCau: List<String>): List<AnnotatedString>`
- 60: `fun OThuatNgu(chu: String, kieu: TextStyle, mau: Color = Color.Unspecified, tra: String = chu)`
- 71: `fun KhungThuatNgu(c: ThuatNguController, moBai: (String) -> Unit)`

### `app/src/main/java/vn/hockinhdich/view/GiaoDien.kt` (85 dòng)
Khung app: thanh năm tab ở dưới, chọn màn hình theo điều hướng, nút Quay lại.
- 29: `fun GiaoDien(u: BoDieuKhien)`

### `app/src/main/java/vn/hockinhdich/view/LoiChuView.kt` (96 dòng)
Lời chú của Chu Hy, Trình Di và lời Tiêu thị Dịch lâm; dài nên chỉ mở ra khi chạm vào.
- 28: `internal const val NGUON_LAM =`
- 41: `internal fun LoiChu(l: DoanLoi)`
- 62: `internal fun LamKetQua(k: KetQua)`
- 78: `internal fun LamCuaQue(c: TraCuuController, q: QueTomTat)`

### `app/src/main/java/vn/hockinhdich/view/LyDoView.kt` (45 dòng)
Danh sách lý do của lời luận, chia theo nhóm, có điểm từng dòng và tổng điểm.
- 22: `fun LyDoView(luan: KetLuan, viec: Viec)`

### `app/src/main/java/vn/hockinhdich/view/MainActivity.kt` (21 dòng)
Điểm vào của app Android.
- 12: `class MainActivity : ComponentActivity()`
- 15: `· override fun onCreate(savedInstanceState: Bundle?)`

### `app/src/main/java/vn/hockinhdich/view/ManBaiHoc.kt` (95 dòng)
Tab Bài học: danh sách bài theo nhóm, lối vào ôn tập và quiz; màn hình thẻ ghi nhớ.
- 29: `fun ManBaiHoc(c: HocController, quiz: QuizController, cuon: LazyListState, moBai: (String) -> Unit, moOnTap: () -> Unit, moQuiz: () -> Unit)`
- 72: `fun ManOnTap(c: HocController, quayLai: () -> Unit)`

### `app/src/main/java/vn/hockinhdich/view/ManDocBai.kt` (132 dòng)
Trang đọc một bài: văn bản, bảng quẻ mẫu, tranh, câu hỏi và lời giải mở sau.
- 30: `fun ManDocBai(c: HocController, id: String, quayLai: () -> Unit, moBai: (String) -> Unit, moQue: (Int) -> Unit)`
- 66: `fun DongBai(d: String)`
- 116: `fun CauHoiView(h: CauHoi, chon: Int?, bam: (Int) -> Unit)`

### `app/src/main/java/vn/hockinhdich/view/ManGieoQue.kt` (205 dòng)
Màn hình gieo quẻ: nhập câu hỏi, chọn việc và cách gieo, tung ba đồng xu hoặc lập Mai Hoa.
- 55: `fun ManGieoQue(c: GieoQueController)`
- 76: `fun <T> HangChon(nhan: String, ds: List<T>, dang: T, ten: (T) -> String, chon: (T) -> Unit)`
- 95: `fun O(chu: String, doi: (String) -> Unit, goiY: String, modifier: Modifier, so: Boolean = false)`
- 107: `fun NutVang(chu: String, bat: Boolean = true, bam: () -> Unit)`

### `app/src/main/java/vn/hockinhdich/view/ManKetQua.kt` (195 dòng)
Màn hình kết quả: kết luận trước, rồi lý do, lời cần đọc, bảng Lục Hào hoặc Thể Dụng, ghi chú.
- 42: `internal val dinhDangLuc: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm, d/M/yyyy")`
- 45: `fun ManKetQua(c: KetQuaController, id: Long, quayLai: () -> Unit, moQue: (Int) -> Unit, moBai: (String) -> Unit)`
- 96: `internal fun RowScope.TheCoNhan(nhan: String, q: QueTomTat, co: CoThe, moQue: (Int) -> Unit, dong: List<Int> = emptyList())`

### `app/src/main/java/vn/hockinhdich/view/ManNhatKy.kt` (64 dòng)
Nhật ký các lần gieo: xem lại, xóa, hoàn tác xóa.
- 26: `fun ManNhatKy(c: NhatKyController, moKetQua: (Long) -> Unit, diGieo: () -> Unit)`

### `app/src/main/java/vn/hockinhdich/view/ManQuiz.kt` (125 dòng)
Quiz: màn chọn chủ đề, màn trả lời từng câu, màn điểm kèm các câu sai.
- 32: `fun ManQuiz(c: QuizController, quayLai: () -> Unit, moBai: (String) -> Unit)`

### `app/src/main/java/vn/hockinhdich/view/ManTraCuu.kt` (111 dòng)
Tra cứu 64 quẻ: ô tìm, danh sách, và trang chi tiết một quẻ.
- 29: `fun ManTraCuu(c: TraCuuController, cuon: LazyListState, moQue: (Int) -> Unit)`
- 61: `fun ManChiTietQue(c: TraCuuController, so: Int, quayLai: () -> Unit, moQue: (Int) -> Unit)`

### `app/src/main/java/vn/hockinhdich/view/ThanhPhan.kt` (128 dòng)
Thành phần dùng chung: hình vẽ quẻ, đầu trang đỏ, dòng chọn, đoạn lời cổ, văn bản có chữ đậm.
- 44: `fun DrawScope.veHao(duong: Boolean, dong: Boolean, y: Float, day: Float, mau: Color, mauDong: Color)`
- 64: `fun HinhQue(hao: String, rong: Dp, mau: Color, modifier: Modifier = Modifier, dong: List<Int> = emptyList(), vachDong: Color = mau, dauDong: Color = SonMai.vang)`
- 76: `fun DauTrang(tieuDe: String, quayLai: (() -> Unit)? = null, phu: @Composable ColumnScope.() -> Unit =)`
- 88: `fun Muc(tieuDe: String, noiDung: @Composable ColumnScope.() -> Unit)`
- 96: `fun DongBam(bam: () -> Unit, noiDung: @Composable RowScope.() -> Unit)`
- 107: `fun ChuHan(chu: String, co: Int = 20, mau: Color = Color.Unspecified) =`
- 112: `fun LoiCo(l: DoanLoi)`
- 124: `fun chuDam(s: String): AnnotatedString`

### `app/src/main/java/vn/hockinhdich/view/TheBai.kt` (87 dòng)
Thẻ bài của một quẻ: khung sơn mài viền vàng, số quẻ, chữ Hán, tranh, hình quẻ và tên quẻ.
- 38: `val LocalTranh = staticCompositionLocalOf<(Int) -> Tranh?>`
- 41: `enum class CoThe(val rongNhat: Dp, val le: Dp, val vien: Dp, val bo: Dp, val hinhQue: Dp, val chuSo: Int, val chuHan: Int, val chuTen: Int)`
- 48: `internal val MUC = Color(0xFF241012)`
- 54: `fun KhungThe(co: CoThe, modifier: Modifier = Modifier, bam: (() -> Unit)? = null, noiDung: @Composable ColumnScope.() -> Unit)`
- 69: `fun TheBai(q: QueTomTat, co: CoThe, modifier: Modifier = Modifier, dong: List<Int> = emptyList(), bam: (() -> Unit)? = null)`
- 86: `fun HangThe(modifier: Modifier = Modifier, khoang: Dp = 12.dp, noiDung: @Composable RowScope.() -> Unit) =`

### `app/src/main/java/vn/hockinhdich/view/TranhView.kt` (58 dòng)
Vẽ tranh minh họa của một quẻ bằng nét vector mảnh trên nền giấy, sắc nét ở mọi cỡ.
- 26: `internal val GIAY = Color(0xFFFBF8F1)`
- 41: `fun TranhView(t: Tranh, modifier: Modifier = Modifier, moTa: String = t.moTa)`

### `app/src/main/java/vn/hockinhdich/view/tuvi/LuoiLaSo.kt` (139 dòng)
Khung lá số 12 ô quanh một ô giữa: vẽ lá số thật, hoặc khung trống chỉ có địa chi để dạy bài.
- 64: `fun KhungTrong()`
- 78: `fun LuoiLaSo(l: LaSo, chon: Cung?, bam: ((Cung) -> Unit)?)`

### `app/src/main/java/vn/hockinhdich/view/tuvi/ManLapLaSo.kt` (82 dòng)
Màn hình nhập ngày giờ sinh để lập lá số Tử Vi.
- 34: `internal fun tenGio(i: Int): String = when (i)`
- 41: `fun ManLapLaSo(c: TuViController, quayLai: () -> Unit)`

### `app/src/main/java/vn/hockinhdich/view/tuvi/ManTuVi.kt` (104 dòng)
Tab Tử Vi: lối vào lập lá số, các lá số đã lưu và danh sách bài học; trang đọc một bài Tử Vi.
- 39: `fun ManTuVi(c: TuViController, hoc: HocTuViController, cuon: LazyListState, moNhap: () -> Unit, moLaSo: (Long) -> Unit, moBai: (String) -> Unit)`
- 85: `internal fun moTa(p: NguoiSinh)`
- 88: `fun ManBaiTuVi(c: HocTuViController, id: String, quayLai: () -> Unit, moBai: (String) -> Unit)`

### `app/src/main/java/vn/hockinhdich/view/tuvi/ManXemLaSo.kt` (133 dòng)
Trang một lá số: khung 12 cung, tổng luận, luận từng cung kèm lý do, luận vận năm.
- 40: `fun ManXemLaSo(c: TuViController, id: Long, quayLai: () -> Unit, sua: () -> Unit)`

### `app/src/test/java/vn/hockinhdich/model/DoiChieuTest.kt` (84 dòng)
So phần tính Kotlin với bộ tính tham chiếu Python (noi-dung/mau-*.json) và với dữ liệu 64 quẻ.
- 12: `internal val goc: File = generateSequence(File("").absoluteFile)`
- 13: `internal val kho = KhoNoiDung`
- 15: `class DoiChieuTest`
- 46: `· fun `Luc Hao khop ban tham chieu`()`
- 53: `· fun `vi du trong bai hoc`()`
- 70: `· fun `du lieu 64 que doc duoc va phuc than khop`()`

### `app/src/test/java/vn/hockinhdich/model/KhoTest.kt` (67 dòng)
Kiểm lưu và đọc lại nhật ký, tiến độ học, tranh, lời chú và lời Dịch lâm.
- 13: `class KhoTest`
- 18: `· fun `nhat ky luu va doc lai`()`
- 26: `· fun `file hong thi giu ban sao`()`
- 33: `· fun `the ghi nho gian dan`()`
- 46: `· fun `tranh doc duoc va dung khoa mau`()`
- 58: `· fun `loi chu Trinh Di, Chu Hy va Dich lam du cho moi que`()`

### `app/src/test/java/vn/hockinhdich/model/LichAmTest.kt` (50 dòng)
Kiểm lịch âm Việt Nam, can chi ngày, tiết khí bằng các mốc đã biết.
- 9: `class LichAmTest`
- 13: `· fun `mung mot Tet`()`
- 23: `· fun `thang nhuan`()`
- 29: `· fun `can chi`()`
- 35: `· fun `tiet khi doi thang`()`
- 43: `· fun `sau 23 gio sang ngay moi`()`

### `app/src/test/java/vn/hockinhdich/model/LuanQueTest.kt` (64 dòng)
Kiểm quy tắc chọn lời, lời luận Lục Hào và Mai Hoa, xác suất ba đồng xu.
- 8: `class LuanQueTest`
- 12: `· fun `vi du tien bac trong bai Luc Hao 10`()`
- 22: `· fun `dung than an thi dung phuc than`()`
- 30: `· fun `moi to hop deu luan duoc`()`
- 44: `· fun `quy tac Chu Hy`()`
- 56: `· fun `xac suat ba dong xu`()`

### `app/src/test/java/vn/hockinhdich/model/LuanTheoViecTest.kt` (94 dòng)
Kiểm các quy tắc thêm từ sách: tam hợp, lục xung, lục hợp, chọn dụng thần, luận riêng từng việc, đoạn tổng hợp.
- 9: `class LuanTheoViecTest`
- 14: `· fun `muoi que luc xung va tam que luc hop`()`
- 22: `· fun `tam hop can chi giua va khong nhan hao tinh`()`
- 34: `· fun `hai hao cung loai thi lay hao trong hoac bi pha truoc hao giu The`()`
- 43: `· fun `thang hop thi hao yeu thanh co luc`()`
- 49: `· fun `nguyen than va ky than cung dong thi khong bi tru`()`
- 57: `· fun `cung mot que hoi viec khac nhau thi loi khac nhau`()`
- 66: `· fun `doan tong hop khong trai nhau`()`
- 76: `· fun `cac muc phan bo hop ly`()`

### `app/src/test/java/vn/hockinhdich/model/QuizTest.kt` (119 dòng)
Quiz: câu nào cũng phải có đúng một đáp án đúng, không lặp; kết quả được lưu; ví dụ trong bài khớp bộ luận.
- 16: `class QuizTest`
- 22: `· fun `moi cau co phuong an khac nhau va du loi giai`()`
- 43: `· fun `dap an dung khi tinh lai`()`
- 71: `· fun `cham diem luu lai va lam lai cau sai`()`
- 98: `· fun `dang hay sai thi gap nhieu hon`()`
- 106: `· fun `que mau trong bai khop voi bo luan`()`

### `app/src/test/java/vn/hockinhdich/model/ThuatNguTest.kt` (58 dòng)
Kiểm việc tìm thuật ngữ trong câu và việc mọi thuật ngữ đều gặp được trong lời luận.
- 8: `class ThuatNguTest`
- 13: `· fun `tach dung tu va giu nguyen cau`()`
- 23: `· fun `moi thuat ngu chi gach mot lan trong mot muc`()`
- 30: `· fun `bai lien quan co that va loi giai ngan`()`
- 38: `· fun `cac tu kho trong loi luan deu co giai thich`()`

### `app/src/test/java/vn/hockinhdich/model/tuvi/AnSaoTest.kt` (104 dòng)
So bộ an sao với bản Python viết theo lối tra bảng, và với hai lá số mẫu đã đăng trên mạng.
- 18: `class AnSaoTest`
- 26: `· fun `khop bo tinh Python o moi mau`()`
- 49: `· fun `la so mau tu ngay duong lich`()`
- 65: `· fun `gio Ty sau 23 gio tinh sang ngay hom sau`()`
- 76: `· fun `thang nhuan tinh theo tuy chon`()`
- 86: `· fun `van han theo tuoi am`()`
- 98: `· fun `luu roi doc lai`()`

### `app/src/test/java/vn/hockinhdich/model/tuvi/LuanTuViTest.kt` (73 dòng)
Kiểm phần luận lá số: lá số mẫu khớp lời trong bài học, mọi lá số đều có đủ lời, ba mức ra cân nhau.
- 13: `class LuanTuViTest`
- 22: `· fun `la so mau dung nhu bai hoc`()`
- 35: `· fun `moi la so deu luan du va ba muc can nhau`()`
- 57: `· fun `khung chinh tinh dung luat doi xung`()`
- 69: `· fun `du 22 bai hoc, moi bai co cau hoi`()`

### `app/src/test/java/vn/hockinhdich/view/GiaoDienTest.kt` (224 dòng)
Chạy app thật trên Robolectric: đi hết các màn hình, gieo quẻ, lưu nhật ký; chụp ảnh vào app/build/anh/.
- 33: `class GiaoDienTest`
- 52: `· fun `gieo dong xu roi xem luan va nhat ky`()`
- 85: `· fun `khong co hao dong thi chi mot the`()`
- 95: `· fun `Thuan Can hoi su nghiep co doan doc chung`()`
- 110: `· fun `cham thuat ngu roi doc bai va quay lai dung cho`()`
- 127: `· fun `app tung giup va Mai Hoa`()`
- 145: `· fun `tra cuu va bai hoc`()`
- 166: `· fun `bai vi du doan truoc roi mo loi giai`()`
- 185: `· fun `bai nguon goc va chuyen xua mo duoc`()`
- 196: `· fun `quiz tu chon chu de den bang diem`()`
- 216: `· fun `bai nho que co tranh va mo duoc que`()`

### `app/src/test/java/vn/hockinhdich/view/TuViGiaoDienTest.kt` (104 dòng)
Chạy tab Tử Vi trên Robolectric: học bài, lập lá số, đọc tổng luận, từng cung, vận hạn; chụp ảnh vào app/build/anh/.
- 30: `class TuViGiaoDienTest`
- 51: `· fun `lap la so roi doc luan`()`
- 80: `· fun `nhap ngay am, ngay sai va thang nhuan`()`
- 93: `· fun `doc bai hoc co khung va la so mau`()`

### `cong-cu/an_sao.py` (107 dòng)
Bộ an sao Tử Vi viết theo lối đếm cung và tra bảng, độc lập với bản Kotlin; dùng để sinh mẫu đối chiếu mau-tu-vi.json.
- 53: `dem(tu, buoc, thuan=True)`
- 60: `tam_hop(bang, chi)`
- 63: `lap(can, chi, thang, ngay, gio, nam)`
- 101: `mau()`

### `cong-cu/dong_goi.py` (256 dòng)
Gộp nội dung nguồn thành JSON cho app và kiểm tra. Chạy: python3 cong-cu/dong_goi.py
- 15: `doc(ten)`
- 16: `can(dk, tin)`
- 20: `doc_luan_giai()`
- 40: `doc_cach()`
- 52: `gop_que()`
- 91: `doc_gieo(d, noi)`
- 102: `kiem_lenh(noi, chu, gieo)`
- 110: `doc_bai_hoc()`
- 143: `doc_thuat_ngu(bai)`
- 159: `bang_tra()`
- 185: `kiem_vi_du(que)`
- 206: `mau_doi_chieu()`
- 217: `kiem_van_ban(que, bai)`
- 225: `ghi(ten, dl)`
- 231: `ghi_xem_thu(que, bai)`
- 238: `chay()`

### `cong-cu/dong_goi_tu_vi.py` (83 dòng)
Gộp nội dung Tử Vi ở noi-dung/nguon/tu-vi thành JSON cho app và kiểm tra. Chạy: python3 cong-cu/dong_goi_tu_vi.py
- 12: `can(dk, tin)`
- 16: `doc_bang(ten, so_cot)`
- 28: `doc_chinh_tinh()`
- 39: `doc_bai()`
- 57: `chay()`

### `cong-cu/goi_web.py` (36 dòng)
Hoàn thiện thư mục web vừa dựng: bỏ file .map, điền vào sw.js danh sách file cần lưu để chạy không có mạng.
- 8: `ma(f: Path)`
- 12: `rieng(goc: Path, js: str)`
- 18: `dien(goc: Path)`

### `cong-cu/loi_chu.py` (46 dòng)
Đọc lời chú Trình Di, Chu Hy và lời Tiêu thị Dịch lâm cho dong_goi.py, kèm phép kiểm tra.
- 15: `doc_chu_giai(can)`
- 28: `ngat_cau(han)`
- 34: `doc_dich_lam(can)`

### `cong-cu/muc_luc.py` (58 dòng)
Quét file mã, ghi mục lục lớp và hàm vào MUC_LUC_DU_AN.md. Chạy sau mỗi lần thêm hoặc sửa mã; thêm --kiem để chỉ kiểm tra.
- 11: `quet_python(ma)`
- 20: `quet_kotlin(ma)`
- 36: `tao()`
- 47: `chay()`

### `cong-cu/tinh_toan.py` (103 dòng)
Bộ tính tham chiếu: Mai Hoa, Lục Hào, can chi. Bản Kotlin phải cho kết quả giống file này.
- 22: `doi_hao(hao, vi_tri)`
- 27: `que_ho(hao)`
- 31: `lap_mai_hoa(so_tren, so_duoi, tong)`
- 41: `mai_hoa_thoi_gian(chi_nam, thang, ngay, chi_gio)`
- 47: `quan_he_the_dung(the, dung)`
- 54: `vuong_suy(hanh, hanh_thang)`
- 61: `luc_than(hanh_ho, hanh_hao)`
- 68: `tuan_khong(can, chi)`
- 74: `nap_giap(hao)`
- 80: `ho_que(hao)`
- 88: `lap_luc_hao(hao, dong=(), can_ngay=None, chi_ngay=None, chi_thang=None)`

### `cong-cu/tranh/co_ban.py` (177 dòng)
Bút vẽ nét mảnh cho tranh minh họa: đường cong, lớp Tranh và các hình thiên nhiên dùng lại (mây, núi, nước, cây, lửa).
- 10: `so(x)`
- 11: `gap(ds, kin=True)`
- 12: `thang(*cap)`
- 13: `dat(x, y, k=1.0, lat=1, goc=0)`
- 19: `cong(ds, kin=False, cang=0.5)`
- 31: `diem_cong(ds, buoc=8)`
- 42: `ben(ds, day)`
- 53: `tron(x, y, r, ry=None)`
- 56: `tiep(d)`
- 57: `hop(x, y, w, h)`
- 60: `class Tranh`
- 86: `mat_troi(t, x, y, r=40)`
- 89: `trang_khuyet(t, x, y)`
- 92: `nuoc(t, *hang, day=VUA)`
- 97: `song(t, x0, x1, y, dai=48, cao=9, day=DAM, lech=0)`
- 105: `may(t, x, y, k=1.0, lat=1, day=DAM, mau='n')`
- 113: `gio(t, x, y, dai=110, k=1.0, lat=1, day=VUA)`
- 119: `nui(t, ds, nep=(), day=DAM)`
- 127: `co(t, x, y, k=1.0, n=3, day=VUA)`
- 136: `cay(t, x, y, k=1.0, day=DAM, mau='n')`
- 143: `thong(t, x, y, k=1.0, lat=1)`
- 152: `lua(t, x, y, k=1.0, ruot=True)`
- 160: `tre(t, x, y0, y1, day=13, dot=54, nghieng=0.0, lech=0)`
- 172: `la(t, x, y, dai, goc, mau='n', day=VUA, beo=0.2)`

### `cong-cu/tranh/nguoi_vat.py` (128 dòng)
Người, con vật, nhà cửa và đồ dùng vẽ nét mảnh, dùng lại trong tranh nhiều quẻ.
- 5: `nguoi(t, x, y, k=1.0, lat=1, gay=False, non=True)`
- 17: `ngong(t, x, y, k=1.0, goc=-16, lat=1)`
- 28: `chim_xa(t, *cho)`
- 33: `ngua(t, x, y, k=1.0, lat=1, mau='n')`
- 44: `trau(t, x, y, k=1.0, lat=1)`
- 55: `nha(t, x, y, k=1.0, mai='n')`
- 65: `thuyen(t, x, y, k=1.0, lat=1, mui=True)`
- 72: `vit(t, x, y, k=1.0, lat=1)`
- 80: `chim_dau(t, x, y, k=1.0, lat=1, mau='n')`
- 89: `de(t, x, y, k=1.0, lat=1)`
- 108: `hac(t, x, y, k=1.0, lat=1)`
- 120: `cao(t, x, y, k=1.0, lat=1)`

### `cong-cu/tranh/que_01_16.py` (214 dòng)
Tranh nét mảnh của quẻ 1 đến 16.
- 5: `rong_bay(t, song_lung, k=1.0, lat=1)`
- 22: `chan_rong(t, x, y, k=1.0, lat=1)`
- 28: `que_01()`
- 35: `que_02()`
- 42: `que_03()`
- 51: `que_04()`
- 59: `que_05()`
- 68: `que_06()`
- 75: `que_07()`
- 83: `que_08()`
- 92: `banh(t, x, y, r, rx=None)`
- 99: `que_09()`
- 107: `banh_nam(t, x, y)`
- 114: `cop_nam(t, x, y, k=1.0)`
- 131: `que_10()`
- 137: `cong_lang(t, mo)`
- 148: `que_11()`
- 153: `que_12()`
- 159: `que_13()`
- 166: `que_14()`
- 173: `bong_lua(t, x, y, cao, nga)`
- 182: `que_15()`
- 189: `que_16()`

### `cong-cu/tranh/que_17_32.py` (198 dòng)
Tranh nét mảnh của quẻ 17 đến 32.
- 5: `que_17()`
- 15: `que_18()`
- 26: `que_19()`
- 36: `que_20()`
- 46: `que_21()`
- 58: `hoa(t, x, y, r)`
- 64: `que_22()`
- 75: `que_23()`
- 85: `que_24()`
- 95: `que_25()`
- 104: `que_26()`
- 113: `chim_non(t, x, y)`
- 121: `que_27()`
- 133: `que_28()`
- 144: `que_29()`
- 154: `que_30()`
- 163: `que_31()`
- 171: `que_32()`

### `cong-cu/tranh/que_33_48.py` (201 dòng)
Tranh nét mảnh của quẻ 33 đến 48.
- 5: `que_33()`
- 14: `que_34()`
- 23: `que_35()`
- 30: `que_36()`
- 40: `que_37()`
- 48: `que_38()`
- 56: `que_39()`
- 68: `que_40()`
- 83: `gio_com(t, x, y, k=1.0, nap=True)`
- 97: `que_41()`
- 104: `que_42()`
- 114: `que_43()`
- 126: `que_44()`
- 138: `que_45()`
- 145: `que_46()`
- 155: `que_47()`
- 171: `que_48()`

### `cong-cu/tranh/que_49_64.py` (191 dòng)
Tranh nét mảnh của quẻ 49 đến 64.
- 5: `que_49()`
- 15: `que_50()`
- 28: `que_51()`
- 37: `que_52()`
- 48: `que_53()`
- 57: `que_54()`
- 68: `que_55()`
- 76: `que_56()`
- 85: `que_57()`
- 95: `sen(t, x, y, k=1.0)`
- 102: `que_58()`
- 112: `que_59()`
- 124: `que_60()`
- 134: `que_61()`
- 144: `que_62()`
- 154: `que_63()`
- 165: `que_64()`

### `cong-cu/tranh/xuat.py` (21 dòng)
Xuất tranh các quẻ ra JSON cho app (assets/noi-dung/tranh/NN.json). Chạy: python3 cong-cu/tranh/xuat.py
- 10: `chay()`

### `web/src/webMain/kotlin/thay-the/DinhDangNgay.kt` (24 dòng)
Thay thế DateTimeFormatter cho bản web; chỉ hiểu HH, mm, d, M, yyyy.
- 8: `· internal fun ghi(t: LocalDateTime): String`

### `web/src/webMain/kotlin/thay-the/JavaIo.kt` (28 dòng)
Thay thế java.io.File cho bản web: mỗi "file" là một mục trong localStorage của trình duyệt.
- 17: `class File(val path: String)`
- 21: `· fun exists(): Boolean = docMuc(path) != null`
- 22: `· fun mkdirs(): Boolean`
- 23: `· fun readText(): String = docMuc(path) ?: error("Không có $path")`
- 24: `· fun writeText(s: String)`
- 25: `· fun delete(): Boolean = true.also`
- 26: `· fun renameTo(dich: File): Boolean = true.also`
- 27: `· fun copyTo(dich: File, @Suppress("UNUSED_PARAMETER") overwrite: Boolean): File = dich.also`

### `web/src/webMain/kotlin/thay-the/JavaSecurity.kt` (12 dòng)
Thay thế SecureRandom cho bản web, dùng bộ sinh ngẫu nhiên an toàn của trình duyệt.
- 10: `class SecureRandom`
- 11: `· fun nextBoolean(): Boolean = byteNgauNhien() and 1 == 1`

### `web/src/webMain/kotlin/thay-the/JavaText.kt` (14 dòng)
Thay thế Normalizer cho bản web, dùng String.normalize của trình duyệt.
- 10: `object Normalizer`
- 11: `· enum class Form`
- 13: `· fun normalize(s: String, @Suppress("UNUSED_PARAMETER") f: Form): String = tachDau(s)`

### `web/src/webMain/kotlin/thay-the/JavaTime.kt` (82 dòng)
Thay thế phần java.time mà Model dùng, cho bản web.
- 16: `· fun toEpochMilli(): Long`
- 41: `· fun plusDays(n: Long)`
- 42: `· fun getLong(@Suppress("UNUSED_PARAMETER") f: JulianFields): Long`
- 43: `· override fun compareTo(other: LocalDate)`
- 44: `· override fun equals(other: Any?)`
- 45: `· override fun hashCode()`
- 46: `· override fun toString()`
- 63: `· fun toLocalDate()`
- 64: `· fun withNano(@Suppress("UNUSED_PARAMETER") n: Int)`
- 65: `· fun format(f: DateTimeFormatter): String = f.ghi(this)`
- 66: `· override fun toString()`
- 82: `internal fun hai(n: Int)`

### `web/src/webMain/kotlin/thay-the/JavaTimePhu.kt` (4 dòng)
Thay thế JulianFields cho bản web.
- 4: `enum class JulianFields`

### `web/src/webMain/kotlin/thay-the/NutQuayLai.kt` (25 dòng)
Thay thế BackHandler cho bản web: nút Quay lại của trình duyệt đi theo điều hướng trong app.
- 19: `fun BackHandler(enabled: Boolean, onBack: () -> Unit)`

### `web/src/webMain/kotlin/thay-the/OrgJson.kt` (54 dòng)
Thay thế org.json cho bản web, dựa trên kotlinx-serialization.
- 30: `· fun put(k: String, v: Any): JSONObject = apply`
- 31: `· fun getString(k: String): String = m.getValue(k).jsonPrimitive.content`
- 32: `· fun getInt(k: String): Int = m.getValue(k).jsonPrimitive.int`
- 33: `· fun getLong(k: String): Long = m.getValue(k).jsonPrimitive.long`
- 34: `· fun getBoolean(k: String): Boolean = m.getValue(k).jsonPrimitive.boolean`
- 35: `· fun getJSONObject(k: String)`
- 36: `· fun getJSONArray(k: String)`
- 37: `· fun optString(k: String): String`
- 38: `· fun optJSONObject(k: String): JSONObject? = (m[k] as? JsonObject)?.let`
- 39: `· fun optJSONArray(k: String): JSONArray? = (m[k] as? JsonArray)?.let`
- 40: `· fun keys(): Iterator<String> = m.keys.iterator()`
- 41: `· internal fun thanh()`
- 42: `· override fun toString()`
- 45: `class JSONArray internal constructor(internal val goc: JsonArray)`
- 49: `· fun length(): Int`
- 50: `· fun getJSONObject(i: Int)`
- 51: `· fun getString(i: Int): String`
- 52: `· fun getInt(i: Int): Int`
- 53: `· override fun toString()`

### `web/src/webMain/kotlin/vn/hockinhdich/web/Main.kt` (75 dòng)
Điểm vào bản web: nạp nội dung và phông chữ, rồi mở đúng giao diện của app Android.
- 39: `fun main()`

<!-- MUC-LUC:KET-THUC -->
