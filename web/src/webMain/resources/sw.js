// Giữ sẵn toàn bộ app trong máy để mở được khi không có mạng. Danh sách file kèm mã SHA-256 do cong-cu/goi_web.py điền.
const DANH_SACH = {}; // DIEN-O-DAY
const KHO = 'hoc-kinh-dich';
const GOC = self.registration.scope;
// Trình duyệt mới chạy bản wasm, trình duyệt cũ chạy bản js; chỉ lưu bản mà máy này dùng.
const FILE = { ...DANH_SACH.chung, ...DANH_SACH[new URL(self.location).searchParams.get('ban')] };

// Mã nằm trong khóa, nên khi có bản mới chỉ phải tải những file đã đổi.
const khoa = f => new URL(`${f}?ma=${FILE[f]}`, GOC).href;

async function maCua(noi) {
  const b = new Uint8Array(await crypto.subtle.digest('SHA-256', noi));
  return Array.from(b, x => x.toString(16).padStart(2, '0')).join('');
}

/** Tải một file và so mã, để không bao giờ trộn file cũ với file mới. */
async function tai(f) {
  for (const cache of ['default', 'reload']) {
    const r = await fetch(new URL(f, GOC), { cache });
    if (!r.ok) continue;
    const noi = await r.arrayBuffer();
    if (await maCua(noi) === FILE[f]) return new Response(noi, { headers: { 'Content-Type': r.headers.get('Content-Type') } });
  }
  throw new Error('Chưa tải được ' + f);
}

async function luuHet() {
  const kho = await caches.open(KHO);
  await Promise.all(Object.keys(FILE).map(async f => {
    if (!await kho.match(khoa(f))) await kho.put(khoa(f), await tai(f));
  }));
}

async function donBanCu() {
  const kho = await caches.open(KHO);
  const con = new Set(Object.keys(FILE).map(khoa));
  for (const q of await kho.keys()) if (!con.has(q.url)) await kho.delete(q);
  await self.clients.claim();
}

self.addEventListener('install', e => e.waitUntil(luuHet()));
self.addEventListener('activate', e => e.waitUntil(donBanCu()));
self.addEventListener('message', e => { if (e.data === 'dung-ban-moi') self.skipWaiting(); });
self.addEventListener('fetch', e => {
  const u = new URL(e.request.url);
  const duong = u.origin + u.pathname;
  if (e.request.method !== 'GET' || !duong.startsWith(GOC)) return;
  const f = decodeURIComponent(duong.slice(GOC.length)) || 'index.html';
  if (!FILE[f]) return;
  e.respondWith(caches.open(KHO).then(k => k.match(khoa(f))).then(r => r || fetch(e.request)));
});
