"""Gộp nội dung nguồn thành JSON cho app và kiểm tra. Chạy: python3 cong-cu/dong_goi.py"""
import json, re, sys
from pathlib import Path
import loi_chu
import tinh_toan as T

GOC = Path(__file__).resolve().parent.parent
DL, NG = GOC / 'noi-dung/du-lieu', GOC / 'noi-dung/nguon'
RA = GOC / 'app/src/main/assets/noi-dung'
VIEC = ['Tình thế hiện tại', 'Tương lai', 'Sự nghiệp', 'Học tập', 'Tiền bạc', 'Tình cảm', 'Con cái', 'Sức khỏe',
        'Đi lại', 'Tranh chấp', 'Nhà cửa', 'Tìm đồ mất', 'Giấy tờ']
LOI = []


def doc(ten): return json.loads((DL / ten).read_text('utf-8'))
def can(dk, tin):
    if not dk: LOI.append(tin)


def doc_luan_giai():
    """Đọc nguon/que/*.txt thành {số quẻ: {khóa: nội dung}}."""
    kq = {}
    for f in sorted((NG / 'que').glob('*.txt')):
        q = None
        for d in f.read_text('utf-8').splitlines():
            if d.startswith('@'):
                so, loai = d[1:].split(' ', 1)
                q = kq.setdefault(int(so), {'loai': loai, 'goiY': []})
            elif d.startswith('- '): q['goiY'].append(d[2:].strip())
            elif d.strip():
                k, v = d.split(': ', 1)
                can(k not in q, f'quẻ {so} trùng khóa {k}')
                q[k] = v.strip()
    return kq


CHIEU = {'+': 'THUAN', '=': 'TRUNG', '-': 'KHO'}


def doc_cach():
    """Đọc nguon/cach.txt: số | cách cư xử quẻ khuyên | chiều của sáu hào (+ thuận, = vừa, - khó)."""
    kq = {}
    for d in (NG / 'cach.txt').read_text('utf-8').splitlines():
        so, cach, chieu = (x.strip() for x in d.split('|'))
        can(len(chieu) == 6 and set(chieu) <= set(CHIEU), f'quẻ {so}: chiều sáu hào sai mẫu')
        can(int(so) not in kq, f'cach.txt trùng quẻ {so}')
        kq[int(so)] = (cach, [CHIEU.get(x, 'TRUNG') for x in chieu])
    can(set(kq) == set(range(1, 65)), 'cach.txt chưa đủ 64 quẻ')
    return kq


def gop_que():
    """Gộp cấu trúc, chữ Hán, Ngô Tất Tố, triệu và luận giải thành 64 quẻ."""
    ct, han, ntt = (doc(f)['que'] for f in ('64-que.json', 'nguyen-van-han.json', 'ngo-tat-to-64-que.json'))
    trieu = {int(p[0]): p for p in (d.split('|') for d in (NG / 'trieu.txt').read_text('utf-8').splitlines())}
    lg, cach, chu, kq = doc_luan_giai(), doc_cach(), loi_chu.doc_chu_giai(can), []
    for c, h, n in zip(ct, han, ntt):
        so, g, t = c['so'], lg.get(c['so'], {}), trieu[c['so']]
        thieu = [k for k in ('loai', 'nho', 'tu', 'loi', 'tuong', 'h1', 'h2', 'h3', 'h4', 'h5', 'h6', 'trieu', 'hoi') if not g.get(k)]
        can(not thieu, f'quẻ {so} thiếu {thieu}')
        if thieu: continue
        can(len(g['goiY']) == len(VIEC), f"quẻ {so} có {len(g['goiY'])} gợi ý")
        can(g['loai'] in ('Cát', 'Bình', 'Khó'), f'quẻ {so} loại lạ {g["loai"]}')
        can(c['so'] == h['so'] == n['so'], f'lệch số quẻ {so}')
        nh = {x['hao']: x for x in n['hao']}
        q = {k: c[k] for k in ('so', 'ten', 'tenDayDu', 'chuHan', 'kyHieu', 'hao', 'thuongQuai', 'haQuai', 'nguHanhThuong',
                               'nguHanhHa', 'queHo', 'queDao', 'queDoi', 'hoQue', 'nguHanhHo', 'theHe', 'the', 'ung', 'lucHao', 'phucThan')}
        q.update(loai=g['loai'], cauNho=g['nho'], tuKhoa=[x.strip() for x in g['tu'].split(',')],
                 loiQue=dict(han=h['loiQue'], hanViet=n['loiQue']['dichAm'], ngoTatTo=n['loiQue']['dichNghia'], giai=g['loi'],
                             chieu={'Cát': 'THUAN', 'Bình': 'TRUNG', 'Khó': 'KHO'}[g['loai']], **chu[so, 0]), cach=cach[so][0],
                 thoanHan=h['thoan'], tuong=dict(daiTuongHan=h['daiTuong'], giai=g['tuong']),
                 loiHao=[dict(hao=i, nhan=x['nhan'], han=x['loi'], tieuTuongHan=x['tieuTuong'], hanViet=nh[i]['dichAm'],
                              ngoTatTo=nh[i]['dichNghia'], giai=g[f'h{i}'], chieu=cach[so][1][i - 1], **chu[so, i]) for i, x in enumerate(h['hao'], 1)],
                 trieu=dict(han=t[1], ten=t[2], nghia=t[3], chuyen=g['trieu']), goiY=[dict(viec=a, noiDung=b) for a, b in zip(VIEC, g['goiY'])],
                 tuHoi=g['hoi'], coTranh=(RA / f'tranh/{so:02d}.json').exists())
        if 'dụng' in nh: q['loiDung'] = dict(hanViet=nh['dụng']['dichAm'], ngoTatTo=nh['dụng']['dichNghia'], chieu='THUAN')
        # tính lại độc lập
        b = T.lap_luc_hao(c['hao'])
        can((b['ho'], b['the'], b['ung']) == (c['hoQue'], c['the'], c['ung']), f'quẻ {so} lệch họ, thế ứng')
        can([(x['can'], x['chi'], x['lucThan']) for x in b['hao']] == [(x['can'], x['chi'], x['lucThan']) for x in c['lucHao']],
            f'quẻ {so} lệch nạp giáp')
        kq.append(q)
    can(len(kq) == 64, f'chỉ có {len(kq)} quẻ')
    return kq


MA_VIEC = ['HIEN_TAI', 'TUONG_LAI', 'SU_NGHIEP', 'HOC_TAP', 'TIEN_BAC', 'TINH_CAM', 'CON_CAI', 'SUC_KHOE', 'DI_LAI', 'TRANH_CHAP',
           'NHA_CUA', 'TIM_DO', 'GIAY_TO']


def doc_gieo(d, noi):
    """Dòng `!gieo cách | lúc | số quẻ | hào động | việc | câu hỏi | kết luận mong đợi` của bài có ví dụ."""
    o = [x.strip() for x in d.split('|')]
    can(len(o) == 7, f'{noi}: dòng !gieo sai mẫu')
    if len(o) != 7: return None
    dong = [int(x) for x in o[3].split(',') if x]
    can(o[0] in ('DONG_XU', 'MAI_HOA_GIO', 'MAI_HOA_SO') and o[4] in MA_VIEC and o[6] in CHIEU.values(), f'{noi}: dòng !gieo có mã lạ')
    can(1 <= int(o[2]) <= 64 and all(1 <= x <= 6 for x in dong), f'{noi}: dòng !gieo sai số quẻ hoặc hào')
    return dict(cach=o[0], luc=o[1], que=int(o[2]), dong=dong, viec=o[4], cauHoi=o[5], mongDoi=o[6])


def kiem_lenh(noi, chu, gieo):
    """Lệnh trong bài: `!bang` bảng quẻ, `!luan` lời luận của app, `!tranh 1,2` tranh các quẻ."""
    for d in chu.split('\n'):
        if not d.startswith('!'): continue
        if d in ('!bang', '!luan'): can(gieo, f'{noi}: {d} cần dòng !gieo')
        else: can(re.fullmatch(r'!tranh \d+(,\d+)*', d) and all(1 <= int(x) <= 64 for x in d[7:].split(',')), f'{noi}: lệnh lạ {d}')


def doc_bai_hoc():
    """Đọc nguon/bai-hoc/*.md: '# ' là bài, '?' câu hỏi, '?*' câu chỉ dùng trong bài, '+' đúng, '-' sai, '=' giải thích."""
    kq = []
    for f in sorted((NG / 'bai-hoc').glob('*.md')):
        nhom, stt = f.stem.split('-', 1)[1], 0
        for khoi in re.split(r'^# ', f.read_text('utf-8'), flags=re.M)[1:]:
            stt += 1
            dau, *cau = re.split(r'^\?(?=\*? )', khoi, flags=re.M)
            ten, noi = dau.split('\n', 1)
            gieo = None
            if noi.startswith('!gieo '):
                d, noi = noi.split('\n', 1)
                gieo = doc_gieo(d[6:], f'{f.stem} bài {stt}')
            noi, _, giai = noi.partition('\n!mo\n')
            kiem_lenh(f'{f.stem} bài {stt}', noi + '\n' + giai, gieo)
            hoi = []
            for c in cau:
                d = c.strip().split('\n')
                cau_hoi = d[0].removeprefix('*').strip()
                pa = [x for x in d[1:] if x[:2] in ('+ ', '- ')]
                can(sum(x[0] == '+' for x in pa) == 1 and len(pa) >= 2, f'{f.stem} bài {stt}: "{cau_hoi}" sai số đáp án đúng')
                gt = [x[2:] for x in d if x.startswith('= ')]
                can(len(gt) == 1, f'{f.stem} bài {stt}: "{cau_hoi}" thiếu giải thích')
                hoi.append(dict(hoi=cau_hoi, phuongAn=[x[2:] for x in pa], dung=[x[0] for x in pa].index('+'), giaiThich=gt[0] if gt else '',
                                rieng=d[0].startswith('*') or bool(gieo and giai)))
            can(len(hoi) >= 3, f'{f.stem} bài {stt} chỉ có {len(hoi)} câu')
            b = dict(id=f'{nhom}-{stt:02d}', nhom=nhom, thuTu=stt, tieuDe=ten.strip(), noiDung=noi.strip(), cauHoi=hoi)
            if giai: b['loiGiai'] = giai.strip()
            if gieo: b['gieo'] = gieo
            kq.append(b)
    return kq


def doc_thuat_ngu(bai):
    """Thuật ngữ chạm được ở màn hình kết quả: tên, các cách viết, lời giải, bài liên quan."""
    kq, da, ma = [], set(), {b['id'] for b in bai}
    for d in (NG / 'thuat-ngu.txt').read_text('utf-8').splitlines():
        if not d.strip() or d.startswith('#'): continue
        o = [x.strip() for x in d.split('|')]
        can(len(o) == 3 and all(o), f'thuật ngữ sai mẫu: {d}')
        if len(o) != 3: continue
        viet = [x.strip() for x in o[0].split(';')]
        can(o[2] in ma, f'thuật ngữ {viet[0]}: không có bài {o[2]}')
        can(not da & set(viet), f'thuật ngữ {viet[0]} bị trùng')
        da |= set(viet)
        kq.append(dict(ten=viet[0], cachViet=viet, nghia=o[1], bai=o[2]))
    return kq


def bang_tra():
    """Các bảng tra dùng chung cho Mai Hoa và Lục Hào."""
    cap = lambda s: [x.split() for x in s.split(',')]
    lt = {'Càn': ('Trời', 'Cha, người lớn tuổi', 'Đầu', 'Tây bắc'), 'Đoài': ('Đầm', 'Thiếu nữ', 'Miệng', 'Tây'),
          'Ly': ('Lửa', 'Con gái giữa', 'Mắt', 'Nam'), 'Chấn': ('Sấm', 'Con trai cả', 'Chân', 'Đông'),
          'Tốn': ('Gió', 'Con gái cả', 'Đùi', 'Đông nam'), 'Khảm': ('Nước', 'Con trai giữa', 'Tai', 'Bắc'),
          'Cấn': ('Núi', 'Con trai út', 'Tay', 'Đông bắc'), 'Khôn': ('Đất', 'Mẹ', 'Bụng', 'Tây nam')}
    return dict(
        nguHanh=dict(sinh=T.SINH, khac=T.KHAC), can=T.CAN,
        chi=[dict(ten=c, so=i + 1, hanh=T.HANH_CHI[c], gioTu=(i * 2 - 1) % 24, gioDen=i * 2 + 1, thangAm=(i - 2) % 12 + 1) for i, c in enumerate(T.CHI)],
        batQuai=[dict(ten=q, so=i + 1, hao=T.QUAI[q], kyHieu=chr(0x2630 + i), hanh=T.HANH_QUAI[q], tuong=lt[q][0], nguoi=lt[q][1],
                      coThe=lt[q][2], huong=lt[q][3]) for i, q in enumerate(T.TIEN_THIEN)],
        napGiap={q: dict(ha=[' '.join(x) for x in T.nap_giap(T.QUAI[q] * 2)[:3]], thuong=[' '.join(x) for x in T.nap_giap(T.QUAI[q] * 2)[3:]]) for q in T.QUAI},
        vuongSuy={t: {h: T.vuong_suy(h, t) for h in T.SINH} for t in T.SINH},
        lucThu=dict(thuTu=T.LUC_THU, dauTheoCan=T.THU_DAU),
        lucXung=cap('Tý Ngọ,Sửu Mùi,Dần Thân,Mão Dậu,Thìn Tuất,Tỵ Hợi'), lucHop=cap('Tý Sửu,Dần Hợi,Mão Tuất,Thìn Dậu,Tỵ Thân,Ngọ Mùi'),
        tamHop=[dict(chi=c.split(), hanh=h) for c, h in (('Thân Tý Thìn', 'Thủy'), ('Hợi Mão Mùi', 'Mộc'), ('Dần Ngọ Tuất', 'Hỏa'), ('Tỵ Dậu Sửu', 'Kim'))],
        tienThan={'Dần': 'Mão', 'Tỵ': 'Ngọ', 'Thân': 'Dậu', 'Hợi': 'Tý', 'Sửu': 'Thìn', 'Thìn': 'Mùi', 'Mùi': 'Tuất', 'Tuất': 'Sửu'},
        mo={'Mộc': 'Mùi', 'Hỏa': 'Tuất', 'Kim': 'Sửu', 'Thủy': 'Thìn', 'Thổ': 'Thìn'},
        tuanKhong={f'Giáp {c}': T.tuan_khong('Giáp', c) for c in ('Tý', 'Tuất', 'Thân', 'Ngọ', 'Thìn', 'Dần')},
        dungThan={'Bản thân': 'Thế', 'Tiền bạc, mua bán': 'Thê Tài', 'Công việc, chức vụ': 'Quan Quỷ', 'Thi cử, giấy tờ, nhà, xe, cha mẹ': 'Phụ Mẫu',
                  'Con cái, thú nuôi': 'Tử Tôn', 'Anh em, bạn bè': 'Huynh Đệ', 'Người lạ, đối tác': 'Ứng'},
        quanHeTheDung={'Dụng sinh Thể': 'Rất thuận, được giúp', 'Tỷ hòa': 'Thuận, hợp nhau', 'Thể khắc Dụng': 'Được, nhưng tốn sức',
                       'Thể sinh Dụng': 'Hao tổn, phải cho đi', 'Dụng khắc Thể': 'Bất lợi, bị ép'})


def kiem_vi_du(que):
    """Tính lại mọi ví dụ trong bài học; trả về mẫu kiểm thử cho bản Kotlin."""
    ten = {q['hao']: q['tenDayDu'] for q in que}
    def mh(r, *mong):
        co = (ten[r['ban']], ten[r['ho']], ten[r['bien']], r['dong'], r['the'], r['quanHe'])
        can(all(m is None or m == c for m, c in zip(mong, co)), f'ví dụ Mai Hoa: {co} khác {mong}')
        return dict(zip(('ban', 'ho', 'bien', 'dong', 'the', 'quanHe'), co))
    mau = [
        dict(loai='mai-hoa-thoi-gian', vao=['Thìn', 12, 17, 'Thân'], ra=mh(T.mai_hoa_thoi_gian('Thìn', 12, 17, 'Thân'), 'Trạch Hỏa Cách', 'Thiên Phong Cấu', 'Trạch Sơn Hàm', 1, 'Đoài', 'Dụng khắc Thể')),
        dict(loai='mai-hoa-thoi-gian', vao=['Ngọ', 11, 16, 'Tỵ'], ra=mh(T.mai_hoa_thoi_gian('Ngọ', 11, 16, 'Tỵ'), 'Trạch Địa Tụy', None, 'Thủy Địa Tỷ', 4, 'Khôn', 'Thể sinh Dụng')),
        dict(loai='mai-hoa-so', vao=[14, 21], ra=mh(T.lap_mai_hoa(14, 21, 35), 'Thủy Phong Tỉnh', None, 'Địa Phong Thăng', 5, 'Tốn', None))]
    b = T.lap_luc_hao('110010', (2,), 'Kỷ', 'Mão', 'Dần')
    h = b['hao']
    can(ten[b['bien']] == 'Thủy Lôi Truân' and (b['the'], b['ung']) == (1, 4), 'ví dụ Lục Hào sai quẻ biến, thế ứng')
    can(h[0]['chi'] == 'Tỵ' and h[0]['lucThan'] == 'Thê Tài' and h[0]['vuongSuy'] == 'Tướng', 'ví dụ Lục Hào sai dụng thần')
    can(h[1]['bien'] == dict(can='Canh', chi='Dần', lucThan='Tử Tôn'), 'ví dụ Lục Hào sai hào biến')
    can(h[3]['khong'] and b['tuanKhong'] == ['Thân', 'Dậu'] and h[0]['lucThu'] == 'Đằng Xà', 'ví dụ Lục Hào sai tuần không, lục thú')
    mau.append(dict(loai='luc-hao', vao=['110010', [2], 'Kỷ', 'Mão', 'Dần'], ra=b))
    return mau


def mau_doi_chieu():
    """64 quẻ, mỗi quẻ một tổ hợp hào động, ngày, tháng khác nhau, để test Kotlin so từng ô."""
    ds = []
    for n in range(64):
        hao = f'{n:06b}'
        dong = [i + 1 for i in range(6) if (n * 37 + 11) >> i & 1]
        vao = [hao, dong, T.CAN[n % 10], T.CHI[n % 12], T.CHI[(n * 5 + n // 12) % 12]]
        ds.append(dict(vao=vao, ra=T.lap_luc_hao(*vao)))
    return ds


def kiem_van_ban(que, bai):
    """Bắt chữ lạ trong phần tiếng Việt tự soạn."""
    for noi, s in [(f"quẻ {q['so']}", ' '.join([q['cauNho'], q['loiQue']['giai'], q['tuong']['giai'], q['tuHoi'], q['trieu']['nghia'], q['trieu']['chuyen']] + [x['giai'] for x in q['loiHao']] + [x['noiDung'] for x in q['goiY']])) for q in que] + [(b['id'], b['noiDung'] + b.get('loiGiai', '')) for b in bai]:
        la = set(re.findall(r'[^\w\s.,:;?!()×/+=*"\'−-]', s)) - set('⚊⚋☰☱☲☳☴☵☶☷')
        if noi.startswith('quẻ'): la |= set(re.findall(r'[\u0400-\u04ff\u3400-\u9fff]', s))
        can(not la, f'{noi} có ký tự lạ {la}')


def ghi(ten, dl):
    f = RA / ten
    f.parent.mkdir(parents=True, exist_ok=True)
    f.write_text(json.dumps(dl, ensure_ascii=False, separators=(',', ':')), 'utf-8')


def ghi_xem_thu(que, bai):
    """Dữ liệu cho trang đọc thử xem-thu/index.html."""
    for ten, ds in (('que', que), ('bai', bai)):
        dong = ',\n'.join(json.dumps(x, ensure_ascii=False) for x in ds)
        (GOC / f'xem-thu/{ten}.json').write_text(f'[\n{dong}\n]', 'utf-8')


def chay():
    que, bai = gop_que(), doc_bai_hoc()
    mau = kiem_vi_du(que) if len(que) == 64 else []
    thuat_ngu, lam = doc_thuat_ngu(bai), loi_chu.doc_dich_lam(can)
    kiem_van_ban(que, bai)
    if LOI:
        print('\n'.join(LOI)); sys.exit(f'{len(LOI)} lỗi, chưa ghi file nào')
    ghi('que-muc-luc.json', [{k: q[k] for k in ('so', 'ten', 'tenDayDu', 'chuHan', 'kyHieu', 'hao', 'loai', 'cauNho')} for q in que])
    for q in que: ghi(f"que/{q['so']:02d}.json", q)
    for i, ds in enumerate(lam, 1): ghi(f'dich-lam/{i:02d}.json', ds)
    ghi('bai-hoc.json', bai); ghi('bang-tra.json', bang_tra()); ghi('thuat-ngu.json', thuat_ngu)
    (GOC / 'noi-dung/mau-kiem-thu.json').write_text(json.dumps(mau, ensure_ascii=False, indent=1), 'utf-8')
    (GOC / 'noi-dung/mau-luc-hao.json').write_text(json.dumps(mau_doi_chieu(), ensure_ascii=False, separators=(',', ':')), 'utf-8')
    ghi_xem_thu(que, bai)
    print(f"Đạt: {len(que)} quẻ, {len(bai)} bài, {sum(len(b['cauHoi']) for b in bai)} câu hỏi, {len(thuat_ngu)} thuật ngữ, {sum(map(len, lam))} lời Dịch lâm, {len(mau)} mẫu kiểm thử")


if __name__ == '__main__':
    chay()
