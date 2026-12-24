"""Hoàn thiện thư mục web vừa dựng: bỏ file .map, điền vào sw.js danh sách file cần lưu để chạy không có mạng."""
import hashlib, json, re, sys
from pathlib import Path

O_TRONG = 'const DANH_SACH = {}; // DIEN-O-DAY'


def ma(f: Path) -> str:
    return hashlib.sha256(f.read_bytes()).hexdigest()


def rieng(goc: Path, js: str) -> dict:
    """File mã của một bản (wasm hoặc js) và các file .wasm mà nó gọi tới."""
    ten = [js] + sorted(set(re.findall(r'[0-9a-f]{20}\.wasm', (goc / js).read_text('utf-8'))))
    return {t: ma(goc / t) for t in ten}


def dien(goc: Path) -> dict:
    for f in goc.rglob('*.map'): f.unlink()
    chung = ['index.html', 'web.js', 'cai-dat.js', 'manifest.webmanifest']
    chung += sorted(f.relative_to(goc).as_posix() for d in ('bieu-tuong', 'composeResources') for f in (goc / d).rglob('*') if f.is_file())
    ds = {'chung': {t: ma(goc / t) for t in chung}, 'wasm': rieng(goc, 'originWasmWeb.js'), 'js': rieng(goc, 'originJsWeb.js')}
    if len(ds['wasm']) < 3 or len(ds['js']) < 2: sys.exit('Không thấy đủ file .wasm, xem lại tên file mà bản dựng tạo ra')
    sw = goc / 'sw.js'
    s = sw.read_text('utf-8')
    if s.count(O_TRONG) != 1: sys.exit('sw.js không còn chỗ trống để điền danh sách')
    sw.write_text(s.replace(O_TRONG, 'const DANH_SACH = ' + json.dumps(ds) + ';'), 'utf-8')
    return ds


if __name__ == '__main__':
    goc = Path(sys.argv[1])
    ds = dien(goc)
    for ban in ('wasm', 'js'):
        tep = [*ds['chung'], *ds[ban]]
        print(f'Bản {ban}: lưu {len(tep)} file, {sum((goc / t).stat().st_size for t in tep) / 1e6:.1f} MB')
