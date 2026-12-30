"""Gộp nội dung Tử Vi ở noi-dung/nguon/tu-vi thành JSON cho app và kiểm tra. Chạy: python3 cong-cu/dong_goi_tu_vi.py"""
import json, re, sys
from pathlib import Path
import an_sao as A

GOC = Path(__file__).resolve().parent.parent
NG, RA = GOC / 'noi-dung/nguon/tu-vi', GOC / 'app/src/main/assets/noi-dung/tu-vi'
LOI = []
CUNG_PHU = ['Phụ Mẫu', 'Phúc Đức', 'Điền Trạch', 'Nô Bộc', 'Thiên Di', 'Tật Ách', 'Tử Tức', 'Huynh Đệ']


def can(dk, tin):
    if not dk: LOI.append(tin)


def doc_bang(ten, so_cot):
    """Mỗi dòng là một mục, các cột cách nhau bằng dấu |, bỏ dòng ghi chú bắt đầu bằng #."""
    ds = []
    for d in (NG / ten).read_text('utf-8').splitlines():
        if not d.strip() or d.startswith('#'): continue
        o = [x.strip() for x in d.split('|')]
        can(len(o) == so_cot and all(o), f'{ten}: sai mẫu: {d}')
        ds.append(o)
    can(len({o[0] for o in ds}) == len(ds), f'{ten}: có mục trùng')
    return ds


def doc_chinh_tinh():
    kq = []
    for khoi in (NG / 'chinh-tinh.txt').read_text('utf-8').split('@')[1:]:
        dau, *dong = khoi.strip().split('\n')
        ten, han, hanh, nhom = (x.strip() for x in dau.split('|'))
        s = dict(ten=ten, han=han, hanh=hanh, nhom=nhom, **dict(d.split(': ', 1) for d in dong))
        can(set(s) == {'ten', 'han', 'hanh', 'nhom', 'gon', 'tinh', 'sang', 'ham', 'menh', 'quan', 'tai', 'phu'}, f'chính tinh {ten} thiếu hoặc thừa khóa')
        kq.append(s)
    return kq


def doc_bai():
    """Cùng cách viết với bai-hoc/*.md; lệnh riêng: `!ban` khung 12 chi, `!laso` lá số mẫu."""
    kq = []
    for i, khoi in enumerate(re.split(r'^# ', (NG / 'bai-hoc.md').read_text('utf-8'), flags=re.M)[1:], 1):
        dau, *cau = re.split(r'^\? ', khoi, flags=re.M)
        ten, noi = dau.split('\n', 1)
        can(all(d in ('!ban', '!laso') for d in noi.split('\n') if d.startswith('!')), f'bài {i}: lệnh lạ')
        hoi = []
        for c in cau:
            d = c.strip().split('\n')
            pa, gt = [x for x in d[1:] if x[:2] in ('+ ', '- ')], [x[2:] for x in d if x.startswith('= ')]
            can(sum(x[0] == '+' for x in pa) == 1 and len(pa) >= 2 and len(gt) == 1, f'bài {i}: "{d[0]}" sai mẫu')
            hoi.append(dict(hoi=d[0], phuongAn=[x[2:] for x in pa], dung=next((k for k, x in enumerate(pa) if x[0] == '+'), 0), giaiThich=''.join(gt)))
        can(len(hoi) >= 3, f'bài {i} chỉ có {len(hoi)} câu hỏi')
        kq.append(dict(id=f'tu-vi-{i:02d}', thuTu=i, tieuDe=ten.strip(), noiDung=noi.strip(), cauHoi=hoi))
    return kq


def chay():
    chinh, phu, vong, cung = doc_chinh_tinh(), doc_bang('phu-tinh.txt', 4), doc_bang('trang-sinh.txt', 3), doc_bang('cung.txt', 4)
    cach, nen, bai = doc_bang('cach-cuc.txt', 5), doc_bang('nen.txt', 2), doc_bai()
    sao_cung, khuyen = doc_bang('sao-cung.txt', 9), doc_bang('loi-khuyen.txt', 4)
    can([x[0] for x in khuyen] == A.CHUC_NANG, 'loi-khuyen.txt sai thứ tự')
    can({x[0] for x in sao_cung} == {s['ten'] for s in chinh}, 'sao-cung.txt chưa đủ 14 sao')
    theo_sao = {x[0]: dict(zip(CUNG_PHU, x[1:])) for x in sao_cung}
    for s in chinh: s['cung'] = {'Mệnh': s.pop('menh'), 'Quan Lộc': s.pop('quan'), 'Tài Bạch': s.pop('tai'), 'Phu Thê': s.pop('phu')} | theo_sao.get(s['ten'], {})
    moi_sao = set(A.lap('Canh', 'Thìn', 7, 25, 'Tuất', True)['sao'])
    can(moi_sao == {s['ten'] for s in chinh} | {p[0] for p in phu}, f"lệch danh sách sao: {moi_sao ^ ({s['ten'] for s in chinh} | {p[0] for p in phu})}")
    can([v[0] for v in vong] == A.TRANG_SINH, 'trang-sinh.txt sai thứ tự')
    can([c[0] for c in cung] == A.CHUC_NANG, 'cung.txt sai thứ tự')
    can({p[2] for p in phu} == {'cat', 'sat', 'khac'}, 'phu-tinh.txt có loại lạ')
    goi = dict(
        chinhTinh=chinh, phuTinh=[dict(zip(('ten', 'han', 'loai', 'nghia'), p)) for p in phu], trangSinh=[dict(zip(('ten', 'han', 'nghia'), v)) for v in vong],
        cung=[dict(zip(('ten', 'han', 'chuVe', 'cachDoc', 'thuan', 'vua', 'gang'), c + k[1:])) for c, k in zip(cung, khuyen)], cachCuc=[dict(zip(('ma', 'ten', 'han', 'dieuKien', 'nghia'), c)) for c in cach], nen=dict(nen))
    la = set(re.findall(r'[^\w\s.,:;?!()×/+=*"\'-]', json.dumps([[b['noiDung'], b['cauHoi']] for b in bai], ensure_ascii=False))) - set('[]{}\\')
    can(not la, f'bài học có ký tự lạ {la}')
    if LOI: sys.exit('\n'.join(LOI) + f'\n{len(LOI)} lỗi, chưa ghi file nào')
    RA.mkdir(parents=True, exist_ok=True)
    ghi = lambda f, x: f.write_text(json.dumps(x, ensure_ascii=False, separators=(',', ':')), 'utf-8')
    ghi(RA / 'giai-nghia.json', goi); ghi(RA / 'bai-hoc.json', bai); ghi(GOC / 'noi-dung/mau-tu-vi.json', A.mau())
    print(f"Đạt: {len(moi_sao)} sao, {len(cach)} cách cục, {len(bai)} bài Tử Vi, {sum(len(b['cauHoi']) for b in bai)} câu hỏi")


if __name__ == '__main__':
    chay()
