// Giữ sẵn toàn bộ app trong máy để mở được khi không có mạng. Danh sách file kèm mã SHA-256 do cong-cu/goi_web.py điền.
const DANH_SACH = {"chung": {"index.html": "4ce1fac42c6caa0d33acc0f981901d036d3068c3c83c28f5df9e328d9d04f16e", "web.js": "6b85efea2a2b11a69e4140475849935a5d3710ee865d50d13f37430ecb016fa2", "cai-dat.js": "8d1114d9eed24925a3a09ebefdff8fff7735f1874b2bc46fb4a7d5879fe98ca5", "manifest.webmanifest": "14c17b093ef67a1e87697296faac008a38b544041e15151b6dce5b3637c21304", "bieu-tuong/180.png": "cb43cedafe25a399ec9c858a21300246682a46011a579ec124ee0be8faeebb1d", "bieu-tuong/192.png": "d3565b5814cade04da3f4d3a6cfeb0f1055ba94f82acad038e318694776090a1", "bieu-tuong/512-tran.png": "b598ca3af5208fb0c1e9d515796fdd2497d5cdbfa3fd612a4fe352f65bd68dab", "bieu-tuong/512.png": "55b3d17b68af3c0790a049d12d0d977b9590ab8696f3b8c855d0763fb94885b5", "composeResources/vn.hockinhdich.web/files/noi-dung.json": "8317f5edb39490320a11de0e1db856c0b20db8df4bc55e5fe2485a16d36377ef", "composeResources/vn.hockinhdich.web/font/han_600.otf": "91f36015d02cb6d2608147eb69a89f07894cd3d715dcf00e48d6312fbec21400", "composeResources/vn.hockinhdich.web/font/ky_hieu.ttf": "9b1b09e2ca7747b3d962250f6161dc6b9655ff6cf9884093b1e0c7d520c30412", "composeResources/vn.hockinhdich.web/font/roboto_400.ttf": "dece7c71bbe61710787f0839c722c65e87355dd2eb4a823e6b5488121ff81e4b", "composeResources/vn.hockinhdich.web/font/roboto_600.ttf": "f478ba88b0292e685e487901dfbb1401457d32d6ebee4030cdfd5698235bffa8", "composeResources/vn.hockinhdich.web/font/roboto_700.ttf": "35757eaa996b3359022f47f164a67ee9eac04971af24c5b8fbd4b89e844ff190"}, "wasm": {"originWasmWeb.js": "b6c9cf22e9e1fd035ca850e4d1bf0e0b3853d9cba03ac6a2e7e369f7da85b98a", "a389523cf4c09f7641dd.wasm": "144a7e3bd5f026423b302d04362414298371e3907d62078923ddbf6c0897313e", "bccfa839aa4b38489c76.wasm": "09ee5d3dcae24a6c90a811999dcc1287e8a669e2deed14e23c7ebd2068e8f73d"}, "js": {"originJsWeb.js": "e89ca458a2e30e6823a4f4361eea616ccb41d1a5f9dbc2cbc7bbe1220e3de832", "bccfa839aa4b38489c76.wasm": "09ee5d3dcae24a6c90a811999dcc1287e8a669e2deed14e23c7ebd2068e8f73d"}};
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
