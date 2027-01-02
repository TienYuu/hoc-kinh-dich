"""Gộp nội dung Bát Tự ở noi-dung/nguon/bat-tu thành JSON cho app và kiểm tra. Chạy: python3 cong-cu/dong_goi_bat_tu.py"""
import json, re, sys
from pathlib import Path

GOC = Path(__file__).resolve().parent.parent
NG, RA = GOC / 'noi-dung/nguon/bat-tu', GOC / 'app/src/main/assets/noi-dung/bat-tu'
CAN = 'Giáp Ất Bính Đinh Mậu Kỷ Canh Tân Nhâm Quý'.split()
THAN = ['Tỷ Kiên', 'Kiếp Tài', 'Thực Thần', 'Thương Quan', 'Thiên Tài', 'Chính Tài', 'Thất Sát', 'Chính Quan', 'Thiên Ấn', 'Chính Ấn']
LENH = ('!la-so', '!nam-hanh', '!dai-van')
LOI = []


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


def doc_bai():
    """Cùng cách viết với tu-vi/bai-hoc.md; lệnh riêng ở LENH: bảng lá số mẫu, tỉ lệ năm hành, dãy đại vận của lá số mẫu."""
    kq = []
    for i, khoi in enumerate(re.split(r'^# ', (NG / 'bai-hoc.md').read_text('utf-8'), flags=re.M)[1:], 1):
        dau, *cau = re.split(r'^\? ', khoi, flags=re.M)
        ten, noi = dau.split('\n', 1)
        can(all(d in LENH for d in noi.split('\n') if d.startswith('!')), f'bài {i}: lệnh lạ')
        hoi = []
        for c in cau:
            d = c.strip().split('\n')
            pa, gt = [x for x in d[1:] if x[:2] in ('+ ', '- ')], [x[2:] for x in d if x.startswith('= ')]
            can(sum(x[0] == '+' for x in pa) == 1 and len(pa) >= 2 and len(gt) == 1 and len(pa) + 2 == len(d), f'bài {i}: "{d[0]}" sai mẫu')
            hoi.append(dict(hoi=d[0], phuongAn=[x[2:] for x in pa], dung=next((k for k, x in enumerate(pa) if x[0] == '+'), 0), giaiThich=''.join(gt)))
        can(len(hoi) >= 3, f'bài {i} chỉ có {len(hoi)} câu hỏi')
        kq.append(dict(id=f'bat-tu-{i:02d}', thuTu=i, tieuDe=ten.strip(), noiDung=noi.strip(), cauHoi=hoi))
    return kq


def chay():
    b_can, than, cach = doc_bang('can.txt', 4), doc_bang('thap-than.txt', 7), doc_bang('cach.txt', 4)
    hanh, sat, vong = doc_bang('hanh.txt', 5), doc_bang('than-sat.txt', 5), doc_bang('truong-sinh.txt', 2)
    quan_he, nen, bai = doc_bang('quan-he.txt', 3), doc_bang('nen.txt', 2), doc_bai()
    can([x[0] for x in b_can] == CAN, 'can.txt sai thứ tự')
    can([x[0] for x in than] == THAN, 'thap-than.txt sai thứ tự')
    can([x[0] for x in hanh] == ['Mộc', 'Hỏa', 'Thổ', 'Kim', 'Thủy'], 'hanh.txt sai thứ tự')
    can(len(vong) == 12, 'truong-sinh.txt chưa đủ 12 chặng')
    can({x[2] for x in sat} == {'cat', 'sat', 'khac'}, 'than-sat.txt có loại lạ')
    bo = lambda khoa, ds: [dict(zip(khoa, x)) for x in ds]
    goi = dict(
        can=bo(('ten', 'hinh', 'tinh', 'yeu'), b_can), than=[dict(ten=x[0], noiVe=x[1], nhieu=x[2], tru=x[3:]) for x in than],
        cach=bo(('ten', 'han', 'nghia', 'viec'), cach), hanh=bo(('ten', 'net', 'nghe', 'nuoi', 'vang'), hanh),
        thanSat=bo(('ten', 'han', 'loai', 'cachTra', 'nghia'), sat), truongSinh=dict(vong), quanHe=bo(('ma', 'ten', 'nghia'), quan_he), nen=dict(nen))
    la = set(re.findall(r'[^\w\s.,:;?!()×/+=*"\'-]', json.dumps([[b['noiDung'], b['cauHoi']] for b in bai], ensure_ascii=False))) - set('[]{}\\')
    can(not la, f'bài học có ký tự lạ {la}')
    if LOI: sys.exit('\n'.join(LOI) + f'\n{len(LOI)} lỗi, chưa ghi file nào')
    RA.mkdir(parents=True, exist_ok=True)
    ghi = lambda f, x: f.write_text(json.dumps(x, ensure_ascii=False, separators=(',', ':')), 'utf-8')
    ghi(RA / 'giai-nghia.json', goi); ghi(RA / 'bai-hoc.json', bai)
    print(f"Đạt: {len(sat)} thần sát, {len(cach)} cách cục, {len(bai)} bài Bát Tự, {sum(len(b['cauHoi']) for b in bai)} câu hỏi")


if __name__ == '__main__':
    chay()
