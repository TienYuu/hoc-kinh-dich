"""Xuất tranh các quẻ ra JSON cho app (assets/noi-dung/tranh/NN.json). Chạy: python3 cong-cu/tranh/xuat.py"""
import json
from pathlib import Path
from mau import TRANH as MAU_DUYET

RA = Path(__file__).resolve().parents[2] / 'app/src/main/assets/noi-dung/tranh'
CAC_TRANH = {**MAU_DUYET}


def chay():
    RA.mkdir(exist_ok=True)
    tong = 0
    for so, (ve, mo_ta) in sorted(CAC_TRANH.items()):
        s = json.dumps(dict(moTa=mo_ta, hinh=ve().ds), ensure_ascii=False, separators=(',', ':'))
        (RA / f'{so:02d}.json').write_text(s, 'utf-8')
        tong += len(s)
    print(f'Đã xuất {len(CAC_TRANH)} tranh, {tong // 1024} KB')


if __name__ == '__main__':
    chay()
