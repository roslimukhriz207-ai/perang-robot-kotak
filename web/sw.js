// Keeps a copy of the game on the device so it opens without internet.
// Bump VERSION whenever the game files change, so phones pick up the update.
const VERSION = 'perang-robot-kotak-v13';
const FILES = ['./', 'index.html', 'sorok.html', 'three.min.js', 'peerjs.min.js', 'fonts/press-start-2p.woff2', 'manifest.webmanifest', 'icons/icon-192.png', 'icons/icon-512.png'];
self.addEventListener('install', e => { e.waitUntil(caches.open(VERSION).then(c => c.addAll(FILES))); self.skipWaiting(); });
self.addEventListener('activate', e => {
  e.waitUntil(caches.keys().then(keys => Promise.all(keys.filter(k => k !== VERSION).map(k => caches.delete(k)))));
  self.clients.claim();
});
self.addEventListener('fetch', e => {
  const req = e.request;
  if (req.method !== 'GET') return;
  // only the game's own files: other sites (like the online-play server) are left alone and never saved
  if (new URL(req.url).origin !== self.location.origin) return;
  // network first, so updates arrive when online; fall back to the saved copy offline
  // pages are always checked with the web site, so nobody plays an old version next to a friend with a new one
  const ask = req.mode === 'navigate' ? fetch(req.url, { cache: 'no-cache' }) : fetch(req, { cache: 'no-cache' });
  e.respondWith(ask.then(r => {
    if (r.ok) { const copy = r.clone(); caches.open(VERSION).then(c => c.put(req, copy)); } // never save an error page over a good copy
    return r;
  }).catch(() => caches.match(req, { ignoreSearch: true })));
});
