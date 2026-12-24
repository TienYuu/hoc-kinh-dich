"""Bộ tính tham chiếu: Mai Hoa, Lục Hào, can chi. Bản Kotlin phải cho kết quả giống file này."""
CAN = 'Giáp Ất Bính Đinh Mậu Kỷ Canh Tân Nhâm Quý'.split()
CHI = 'Tý Sửu Dần Mão Thìn Tỵ Ngọ Mùi Thân Dậu Tuất Hợi'.split()
HANH_CHI = dict(zip(CHI, 'Thủy Thổ Mộc Mộc Thổ Hỏa Hỏa Thổ Kim Kim Thổ Thủy'.split()))
QUAI = {'Càn': '111', 'Đoài': '110', 'Ly': '101', 'Chấn': '100', 'Tốn': '011', 'Khảm': '010', 'Cấn': '001', 'Khôn': '000'}
TIEN_THIEN = list(QUAI)  # số 1..8
HANH_QUAI = {'Càn': 'Kim', 'Đoài': 'Kim', 'Ly': 'Hỏa', 'Chấn': 'Mộc', 'Tốn': 'Mộc', 'Khảm': 'Thủy', 'Cấn': 'Thổ', 'Khôn': 'Thổ'}
SINH = {'Mộc': 'Hỏa', 'Hỏa': 'Thổ', 'Thổ': 'Kim', 'Kim': 'Thủy', 'Thủy': 'Mộc'}
KHAC = {'Mộc': 'Thổ', 'Thổ': 'Thủy', 'Thủy': 'Hỏa', 'Hỏa': 'Kim', 'Kim': 'Mộc'}
NAP_GIAP = {  # quẻ dương đi xuôi, quẻ âm đi ngược
    'Càn': ('Giáp', 'Tý', 'Nhâm', 'Ngọ', 2), 'Khảm': ('Mậu', 'Dần', 'Mậu', 'Thân', 2),
    'Cấn': ('Bính', 'Thìn', 'Bính', 'Tuất', 2), 'Chấn': ('Canh', 'Tý', 'Canh', 'Ngọ', 2),
    'Tốn': ('Tân', 'Sửu', 'Tân', 'Mùi', -2), 'Ly': ('Kỷ', 'Mão', 'Kỷ', 'Dậu', -2),
    'Khôn': ('Ất', 'Mùi', 'Quý', 'Sửu', -2), 'Đoài': ('Đinh', 'Tỵ', 'Đinh', 'Hợi', -2)}
LUC_THU = ['Thanh Long', 'Chu Tước', 'Câu Trần', 'Đằng Xà', 'Bạch Hổ', 'Huyền Vũ']
THU_DAU = dict(zip(CAN, [0, 0, 1, 1, 2, 3, 4, 4, 5, 5]))
THE_HE = [((), 6, 'Bát thuần'), ((0,), 1, 'Nhất thế'), ((0, 1), 2, 'Nhị thế'), ((0, 1, 2), 3, 'Tam thế'),
          ((0, 1, 2, 3), 4, 'Tứ thế'), ((0, 1, 2, 3, 4), 5, 'Ngũ thế'), ((0, 1, 2, 4), 4, 'Du hồn'), ((4,), 3, 'Quy hồn')]
TEN_QUAI = {v: k for k, v in QUAI.items()}


def doi_hao(hao, vi_tri):
    """Đổi âm dương các hào ở vị trí (1..6)."""
    return ''.join('10'[int(c)] if i in vi_tri else c for i, c in enumerate(hao, 1))


def que_ho(hao):
    return hao[1:4] + hao[2:5]


def lap_mai_hoa(so_tren, so_duoi, tong):
    """Trả về bản quái, hỗ, biến, hào động, Thể, Dụng, quan hệ."""
    tren, duoi = TIEN_THIEN[(so_tren - 1) % 8], TIEN_THIEN[(so_duoi - 1) % 8]
    dong = (tong - 1) % 6 + 1
    hao = QUAI[duoi] + QUAI[tren]
    the, dung = (tren, duoi) if dong <= 3 else (duoi, tren)
    return dict(ban=hao, ho=que_ho(hao), bien=doi_hao(hao, [dong]), dong=dong, the=the, dung=dung,
                quanHe=quan_he_the_dung(HANH_QUAI[the], HANH_QUAI[dung]))


def mai_hoa_thoi_gian(chi_nam, thang, ngay, chi_gio):
    a = CHI.index(chi_nam) + 1 + thang + ngay
    b = a + CHI.index(chi_gio) + 1
    return lap_mai_hoa(a, b, b)


def quan_he_the_dung(the, dung):
    if the == dung: return 'Tỷ hòa'
    if SINH[dung] == the: return 'Dụng sinh Thể'
    if SINH[the] == dung: return 'Thể sinh Dụng'
    return 'Thể khắc Dụng' if KHAC[the] == dung else 'Dụng khắc Thể'


def vuong_suy(hanh, hanh_thang):
    if hanh == hanh_thang: return 'Vượng'
    if SINH[hanh_thang] == hanh: return 'Tướng'
    if SINH[hanh] == hanh_thang: return 'Hưu'
    return 'Tù' if KHAC[hanh] == hanh_thang else 'Tử'


def luc_than(hanh_ho, hanh_hao):
    if hanh_ho == hanh_hao: return 'Huynh Đệ'
    if SINH[hanh_ho] == hanh_hao: return 'Tử Tôn'
    if SINH[hanh_hao] == hanh_ho: return 'Phụ Mẫu'
    return 'Thê Tài' if KHAC[hanh_ho] == hanh_hao else 'Quan Quỷ'


def tuan_khong(can, chi):
    """Hai chi trống của tuần chứa ngày can chi."""
    dau = (CHI.index(chi) - CAN.index(can)) % 12
    return [CHI[(dau + 10) % 12], CHI[(dau + 11) % 12]]


def nap_giap(hao):
    d, t = NAP_GIAP[TEN_QUAI[hao[:3]]], NAP_GIAP[TEN_QUAI[hao[3:]]]
    chi = lambda dau, buoc: [CHI[(CHI.index(dau) + buoc * i) % 12] for i in range(3)]
    return [(d[0], c) for c in chi(d[1], d[4])] + [(t[2], c) for c in chi(t[3], t[4])]


def ho_que(hao):
    """Trả về (họ, thế hệ, vị trí Thế, vị trí Ứng)."""
    for ho, q in QUAI.items():
        for doi, the, ten in THE_HE:
            if doi_hao(q + q, [i + 1 for i in doi]) == hao:
                return ho, ten, the, (the + 2) % 6 + 1


def lap_luc_hao(hao, dong=(), can_ngay=None, chi_ngay=None, chi_thang=None):
    """Bảng Lục Hào đầy đủ. Lục thân của hào biến tính theo họ của bản quái."""
    ho, the_he, the, ung = ho_que(hao)
    h = HANH_QUAI[ho]
    bien = doi_hao(hao, dong)
    ng, nb = nap_giap(hao), nap_giap(bien)
    khong = tuan_khong(can_ngay, chi_ngay) if can_ngay else []
    ds = []
    for i, (can, chi) in enumerate(ng, 1):
        x = dict(hao=i, can=can, chi=chi, hanh=HANH_CHI[chi], lucThan=luc_than(h, HANH_CHI[chi]), dong=i in dong)
        if can_ngay: x.update(lucThu=LUC_THU[(THU_DAU[can_ngay] + i - 1) % 6], khong=chi in khong)
        if chi_thang: x.update(vuongSuy=vuong_suy(HANH_CHI[chi], HANH_CHI[chi_thang]),
                               nguyetPha=(CHI.index(chi) - CHI.index(chi_thang)) % 12 == 6)
        if i in dong: x['bien'] = dict(can=nb[i-1][0], chi=nb[i-1][1], lucThan=luc_than(h, HANH_CHI[nb[i-1][1]]))
        ds.append(x)
    return dict(ho=ho, theHe=the_he, the=the, ung=ung, bien=bien, tuanKhong=khong, hao=ds)
