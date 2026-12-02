import { mkdir, readFile, writeFile } from 'node:fs/promises';

const types = {
  'fonts/albert-sans.woff2': 'font/woff2',
  'fonts/ibm-plex-mono.woff2': 'font/woff2',
  'fonts/newsreader.woff2': 'font/woff2',
  'fonts/newsreader-italic.woff2': 'font/woff2',
  'fonts/albertsans-OFL.txt': 'text/plain; charset=UTF-8',
  'fonts/ibmplexmono-OFL.txt': 'text/plain; charset=UTF-8',
  'fonts/newsreader-OFL.txt': 'text/plain; charset=UTF-8',
  'index.html': 'text/html; charset=UTF-8',
  'style.css': 'text/css; charset=UTF-8',
  'app.mjs': 'text/javascript; charset=UTF-8',
  'catalog.mjs': 'text/javascript; charset=UTF-8',
  'sw.js': 'text/javascript; charset=UTF-8',
  'app.webmanifest': 'application/manifest+json',
  'demo.jpg': 'image/jpeg',
  'icon-192.png': 'image/png',
  'icon-512.png': 'image/png',
};
const entries = await Promise.all(Object.entries(types).map(async ([name, type]) => [
  '/' + name, { type, data: (await readFile(new URL('../dist/' + name, import.meta.url))).toString('base64') },
]));
entries.push(['/', entries.find(([path]) => path === '/index.html')[1]]);
const worker = await readFile(new URL('../server/worker.mjs', import.meta.url), 'utf8');
const output = new URL('../dist/server/', import.meta.url);
await mkdir(output, { recursive: true });
await writeFile(new URL('index.js', output), worker + '\nconst assets = new Map(' + JSON.stringify(entries) + ');\n');
