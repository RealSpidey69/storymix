const cacheName = 'storymix-v5';
const assets = ['./', './index.html', './style.css', './app.mjs', './catalog.mjs',
  './fonts/albert-sans.woff2', './fonts/ibm-plex-mono.woff2', './fonts/newsreader.woff2',
  './fonts/newsreader-italic.woff2', './demo.jpg', './app.webmanifest', './icon-192.png', './icon-512.png'];

self.addEventListener('install', event => {
  event.waitUntil(caches.open(cacheName).then(cache => cache.addAll(assets)).then(() => self.skipWaiting()));
});

self.addEventListener('activate', event => {
  event.waitUntil(caches.keys().then(names => Promise.all(names
    .filter(name => name.startsWith('storymix-') && name !== cacheName)
    .map(name => caches.delete(name)))).then(() => self.clients.claim()));
});

const assetURLs = new Set(assets.map(asset => new URL(asset, self.registration.scope).href));

self.addEventListener('fetch', event => {
  const request = event.request;
  if (request.method !== 'GET' || !assetURLs.has(request.url)) return;
  event.respondWith(fetch(request).catch(async () => {
    const cache = await caches.open(cacheName);
    return (await cache.match(request)) ?? Response.error();
  }));
});
