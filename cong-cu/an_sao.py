"""Bộ an sao Tử Vi viết theo lối đếm cung và tra bảng, độc lập với bản Kotlin; dùng để sinh mẫu đối chiếu mau-tu-vi.json."""
CAN = 'Giáp Ất Bính Đinh Mậu Kỷ Canh Tân Nhâm Quý'.split()
CHI = 'Tý Sửu Dần Mão Thìn Tỵ Ngọ Mùi Thân Dậu Tuất Hợi'.split()
CHUC_NANG = 'Mệnh,Phụ Mẫu,Phúc Đức,Điền Trạch,Quan Lộc,Nô Bộc,Thiên Di,Tật Ách,Tài Bạch,Tử Tức,Phu Thê,Huynh Đệ'.split(',')

# Cục theo nhóm can năm (hàng) và cặp cung Mệnh Tý Sửu, Dần Mão... (cột)
CUC = [[2, 6, 3, 5, 4, 6], [6, 5, 4, 3, 2, 5], [5, 3, 2, 4, 6, 3], [3, 4, 6, 2, 5, 4], [4, 2, 5, 6, 3, 2]]

# Tử Vi theo ngày 1..30, cho cục 2, 3, 4, 5, 6
TU_VI = {
    2: 'Sửu Dần Dần Mão Mão Thìn Thìn Tỵ Tỵ Ngọ Ngọ Mùi Mùi Thân Thân Dậu Dậu Tuất Tuất Hợi Hợi Tý Tý Sửu Sửu Dần Dần Mão Mão Thìn',
    3: 'Thìn Sửu Dần Tỵ Dần Mão Ngọ Mão Thìn Mùi Thìn Tỵ Thân Tỵ Ngọ Dậu Ngọ Mùi Tuất Mùi Thân Hợi Thân Dậu Tý Dậu Tuất Sửu Tuất Hợi',
    4: 'Hợi Thìn Sửu Dần Tý Tỵ Dần Mão Sửu Ngọ Mão Thìn Dần Mùi Thìn Tỵ Mão Thân Tỵ Ngọ Thìn Dậu Ngọ Mùi Tỵ Tuất Mùi Thân Ngọ Hợi',
    5: 'Ngọ Hợi Thìn Sửu Dần Mùi Tý Tỵ Dần Mão Thân Sửu Ngọ Mão Thìn Dậu Dần Mùi Thìn Tỵ Tuất Mão Thân Tỵ Ngọ Hợi Thìn Dậu Ngọ Mùi',
    6: 'Dậu Ngọ Hợi Thìn Sửu Dần Tuất Mùi Tý Tỵ Dần Mão Hợi Thân Sửu Ngọ Mão Thìn Tý Dậu Dần Mùi Thìn Tỵ Sửu Tuất Mão Thân Tỵ Ngọ',
}

# Theo can năm Giáp..Quý
THEO_CAN = {
    'Lộc Tồn': 'Dần Mão Tỵ Ngọ Tỵ Ngọ Thân Dậu Hợi Tý', 'Kình Dương': 'Mão Thìn Ngọ Mùi Ngọ Mùi Dậu Tuất Tý Sửu',
    'Đà La': 'Sửu Dần Thìn Tỵ Thìn Tỵ Mùi Thân Tuất Hợi', 'Quốc Ấn': 'Tuất Hợi Sửu Dần Sửu Dần Thìn Tỵ Mùi Thân',
    'Đường Phù': 'Mùi Thân Tuất Hợi Tuất Hợi Sửu Dần Thìn Tỵ', 'Thiên Quan': 'Mùi Thìn Tỵ Dần Mão Dậu Hợi Dậu Tuất Ngọ',
    'Thiên Phúc': 'Dậu Thân Tý Hợi Mão Dần Ngọ Tỵ Ngọ Tỵ', 'Thiên Trù': 'Tỵ Ngọ Tý Tỵ Ngọ Thân Dần Ngọ Dậu Tuất',
    'Văn Tinh': 'Tỵ Ngọ Thân Dậu Thân Dậu Hợi Tý Dần Mão', 'Lưu Hà': 'Dậu Tuất Mùi Thìn Tỵ Ngọ Thân Mão Hợi Dần',
    'Thiên Khôi': 'Sửu Tý Hợi Hợi Sửu Tý Ngọ Ngọ Mão Mão', 'Thiên Việt': 'Mùi Thân Dậu Dậu Mùi Thân Dần Dần Tỵ Tỵ',
}
TRIET = ['Thân Dậu', 'Ngọ Mùi', 'Thìn Tỵ', 'Dần Mão', 'Tý Sửu']
TU_HOA = ['Liêm Trinh,Phá Quân,Vũ Khúc,Thái Dương', 'Thiên Cơ,Thiên Lương,Tử Vi,Thái Âm', 'Thiên Đồng,Thiên Cơ,Văn Xương,Liêm Trinh',
          'Thái Âm,Thiên Đồng,Thiên Cơ,Cự Môn', 'Tham Lang,Thái Âm,Hữu Bật,Thiên Cơ', 'Vũ Khúc,Tham Lang,Thiên Lương,Văn Khúc',
          'Thái Dương,Vũ Khúc,Thái Âm,Thiên Đồng', 'Cự Môn,Thái Dương,Văn Khúc,Văn Xương', 'Thiên Lương,Tử Vi,Tả Phù,Vũ Khúc',
          'Phá Quân,Cự Môn,Thái Âm,Tham Lang']

# Theo chi năm Tý..Hợi
THEO_CHI = {
    'Long Trì': 'Thìn Tỵ Ngọ Mùi Thân Dậu Tuất Hợi Tý Sửu Dần Mão', 'Phượng Các': 'Tuất Dậu Thân Mùi Ngọ Tỵ Thìn Mão Dần Sửu Tý Hợi',
    'Giải Thần': 'Tuất Dậu Thân Mùi Ngọ Tỵ Thìn Mão Dần Sửu Tý Hợi', 'Hồng Loan': 'Mão Dần Sửu Tý Hợi Tuất Dậu Thân Mùi Ngọ Tỵ Thìn',
    'Thiên Hỷ': 'Dậu Thân Mùi Ngọ Tỵ Thìn Mão Dần Sửu Tý Hợi Tuất', 'Thiên Khốc': 'Ngọ Tỵ Thìn Mão Dần Sửu Tý Hợi Tuất Dậu Thân Mùi',
    'Thiên Hư': 'Ngọ Mùi Thân Dậu Tuất Hợi Tý Sửu Dần Mão Thìn Tỵ', 'Thiên Đức': 'Dậu Tuất Hợi Tý Sửu Dần Mão Thìn Tỵ Ngọ Mùi Thân',
    'Nguyệt Đức': 'Tỵ Ngọ Mùi Thân Dậu Tuất Hợi Tý Sửu Dần Mão Thìn', 'Thiên Không': 'Sửu Dần Mão Thìn Tỵ Ngọ Mùi Thân Dậu Tuất Hợi Tý',
    'Phá Toái': 'Tỵ Sửu Dậu Tỵ Sửu Dậu Tỵ Sửu Dậu Tỵ Sửu Dậu', 'Cô Thần': 'Dần Dần Tỵ Tỵ Tỵ Thân Thân Thân Hợi Hợi Hợi Dần',
    'Quả Tú': 'Tuất Tuất Sửu Sửu Sửu Thìn Thìn Thìn Mùi Mùi Mùi Tuất', 'Thiên Mã': 'Dần Hợi Thân Tỵ Dần Hợi Thân Tỵ Dần Hợi Thân Tỵ',
    'Hoa Cái': 'Thìn Sửu Tuất Mùi Thìn Sửu Tuất Mùi Thìn Sửu Tuất Mùi', 'Đào Hoa': 'Dậu Ngọ Mão Tý Dậu Ngọ Mão Tý Dậu Ngọ Mão Tý',
    'Kiếp Sát': 'Tỵ Dần Hợi Thân Tỵ Dần Hợi Thân Tỵ Dần Hợi Thân',
}
THAI_TUE = 'Thái Tuế,Thiếu Dương,Tang Môn,Thiếu Âm,Quan Phù,Tử Phù,Tuế Phá,Long Đức,Bạch Hổ,Phúc Đức,Điếu Khách,Trực Phù'.split(',')
BAC_SI = 'Bác Sĩ,Lực Sĩ,Thanh Long,Tiểu Hao,Tướng Quân,Tấu Thư,Phi Liêm,Hỷ Thần,Bệnh Phù,Đại Hao,Phục Binh,Quan Phủ'.split(',')
TRANG_SINH = 'Tràng Sinh,Mộc Dục,Quan Đới,Lâm Quan,Đế Vượng,Suy,Bệnh,Tử,Mộ,Tuyệt,Thai,Dưỡng'.split(',')
KHOI_SINH = {2: 'Thân', 3: 'Hợi', 4: 'Tỵ', 5: 'Thân', 6: 'Dần'}
HOA_LINH = {'Dần Ngọ Tuất': ('Sửu', 'Mão'), 'Thân Tý Thìn': ('Dần', 'Tuất'), 'Tỵ Dậu Sửu': ('Mão', 'Tuất'), 'Hợi Mão Mùi': ('Dậu', 'Tuất')}
TIEU_HAN = {'Dần Ngọ Tuất': 'Thìn', 'Thân Tý Thìn': 'Tuất', 'Tỵ Dậu Sửu': 'Mùi', 'Hợi Mão Mùi': 'Sửu'}


def dem(tu, buoc, thuan=True):
    """Đứng ở cung `tu` kể là một, đếm tới số `buoc`; trả về tên cung dừng lại."""
    i = CHI.index(tu)
    for _ in range(buoc - 1): i = (i + (1 if thuan else 11)) % 12
    return CHI[i]


def tam_hop(bang, chi): return next(v for k, v in bang.items() if chi in k.split())


def lap(can, chi, thang, ngay, gio, nam):
    """can, chi năm; tháng, ngày âm; chi giờ sinh; nam là True hoặc False. Trả về mọi vị trí theo tên cung."""
    c, n, h = CAN.index(can), CHI.index(chi), CHI.index(gio) + 1
    thuan = (c % 2 == 0) == nam
    s = {}
    den_thang = dem('Dần', thang)
    menh, than = dem(den_thang, h, False), dem(den_thang, h)
    cuc = CUC[c % 5][CHI.index(menh) // 2]
    # Chòm Tử Vi đi nghịch, chòm Thiên Phủ đi thuận
    tv = TU_VI[cuc].split()[ngay - 1]
    for ten, b in (('Tử Vi', 1), ('Thiên Cơ', 2), ('Thái Dương', 4), ('Vũ Khúc', 5), ('Thiên Đồng', 6), ('Liêm Trinh', 9)): s[ten] = dem(tv, b, False)
    doi = dict(zip(CHI, 'Thìn Mão Dần Sửu Tý Hợi Tuất Dậu Thân Mùi Ngọ Tỵ'.split()))
    for ten, b in (('Thiên Phủ', 1), ('Thái Âm', 2), ('Tham Lang', 3), ('Cự Môn', 4), ('Thiên Tướng', 5), ('Thiên Lương', 6), ('Thất Sát', 7), ('Phá Quân', 11)):
        s[ten] = dem(doi[tv], b)
    for bang, i in ((THEO_CAN, c), (THEO_CHI, n)):
        for ten, hang in bang.items(): s[ten] = hang.split()[i]
    for i, ten in enumerate(THAI_TUE, 1): s[ten] = dem(chi, i)
    for i, ten in enumerate(BAC_SI, 1): s[ten] = dem(s['Lộc Tồn'], i, thuan)
    for ten, tu, xuoi in (('Tả Phù', 'Thìn', 1), ('Hữu Bật', 'Tuất', 0), ('Thiên Hình', 'Dậu', 1), ('Thiên Riêu', 'Sửu', 1), ('Thiên Y', 'Sửu', 1),
                          ('Thiên Giải', 'Thân', 1), ('Địa Giải', 'Mùi', 1)): s[ten] = dem(tu, thang, xuoi)
    for ten, tu, xuoi in (('Văn Xương', 'Tuất', 0), ('Văn Khúc', 'Thìn', 1), ('Địa Kiếp', 'Hợi', 1), ('Địa Không', 'Hợi', 0), ('Thai Phụ', 'Ngọ', 1), ('Phong Cáo', 'Dần', 1)):
        s[ten] = dem(tu, h, xuoi)
    hoa, linh = tam_hop(HOA_LINH, chi)
    s['Hỏa Tinh'], s['Linh Tinh'] = dem(hoa, h, thuan), dem(linh, h, not thuan)
    s['Tam Thai'], s['Bát Tọa'] = dem(s['Tả Phù'], ngay), dem(s['Hữu Bật'], ngay, False)
    s['Ân Quang'] = dem(dem(s['Văn Xương'], ngay), 2, False)
    s['Thiên Quý'] = dem(dem(s['Văn Khúc'], ngay, False), 2)
    s['Thiên Tài'], s['Thiên Thọ'] = dem(menh, n + 1), dem(than, n + 1)
    s['Thiên Thương'], s['Thiên Sứ'] = dem(menh, 6), dem(menh, 8)
    s['Thiên La'], s['Địa Võng'] = 'Thìn', 'Tuất'
    s['Đẩu Quân'] = dem(dem(chi, thang, False), h)
    dau = (n - c) % 12
    return dict(
        menh=menh, than=than, cuc=cuc, sao=s, hoa=TU_HOA[c].split(','), trangSinh=[dem(KHOI_SINH[cuc], i, thuan) for i in range(1, 13)],
        tuan=[CHI[dau - 2], CHI[dau - 1]], triet=TRIET[c % 5].split(), daiVan=[dem(menh, i, thuan) for i in range(1, 13)],
        canCung=[CAN[((c % 5) * 2 + 2 + (i - 2) % 12) % 10] for i in range(12)], tieuHan=[dem(tam_hop(TIEU_HAN, chi), t, nam) for t in range(1, 13)])


def mau():
    """Bộ mẫu phủ đủ 60 năm can chi, 12 tháng, 30 ngày, 12 giờ, hai giới."""
    ds = []
    for i in range(240):
        vao = [CAN[i % 10], CHI[i % 12], (i * 7 + i // 12) % 12 + 1, (i * 11 + i // 30) % 30 + 1, CHI[(i * 5 + i // 7) % 12], (i // 60 + i) % 2 == 0]
        ds.append(dict(vao=vao, ra=lap(*vao)))
    return ds
