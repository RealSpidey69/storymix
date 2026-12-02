const json = (value, status = 200) => Response.json(value, { status, headers: { 'Cache-Control': 'no-store' } });
const schema = 'CREATE TABLE IF NOT EXISTS favorites (user_id TEXT PRIMARY KEY, artists TEXT NOT NULL)';
const normalize = value => value.normalize('NFKC').trim().toLowerCase();

function validateFavorites(value) {
  if (!Array.isArray(value) || value.length > 30) return null;
  const result = new Map();
  for (const entry of value) {
    if (!entry || typeof entry.name !== 'string' || !entry.name.trim() || entry.name.length > 120
      || (entry.id !== null && (!Number.isSafeInteger(entry.id) || entry.id < 1))) return null;
    result.set(normalize(entry.name), { name: entry.name.trim(), id: entry.id });
  }
  return [...result.values()];
}

async function apple(path, params) {
  const response = await fetch('https://itunes.apple.com/' + path + '?' + new URLSearchParams({
    country: 'US', explicit: 'No', ...params,
  }), { signal: AbortSignal.timeout(6500) });
  if (!response.ok) throw new Error('Catalog unavailable');
  return (await response.json()).results;
}

async function api(request, env, url) {
  if (url.pathname === '/api/favorites') {
    const user = request.headers.get('oai-authenticated-user-id');
    if (!user) return json({ error: 'Sign in to sync favorites.' }, 401);
    if (!['GET', 'PUT'].includes(request.method)) return json({ error: 'Method unavailable.' }, 405);
    if (request.method === 'PUT' && request.headers.get('origin') !== url.origin) return json({ error: 'Invalid origin.' }, 403);
    await env.DB.prepare(schema).run();
    if (request.method === 'GET') {
      const row = await env.DB.prepare('SELECT artists FROM favorites WHERE user_id = ?').bind(user).first();
      return json({ favorites: row ? JSON.parse(row.artists) : null });
    }
    const raw = await request.text();
    if (raw.length > 8192) return json({ error: 'Preferences are too large.' }, 413);
    let favorites;
    try { favorites = validateFavorites(JSON.parse(raw).favorites); } catch { /* Invalid JSON. */ }
    if (!favorites) return json({ error: 'Invalid artist list.' }, 400);
    await env.DB.prepare('INSERT INTO favorites (user_id, artists) VALUES (?, ?) ON CONFLICT(user_id) DO UPDATE SET artists = excluded.artists')
      .bind(user, JSON.stringify(favorites)).run();
    return json({ favorites });
  }

  if (request.method !== 'GET') return json({ error: 'Method unavailable.' }, 405);
  if (url.pathname === '/api/artists') {
    const query = url.searchParams.get('q')?.trim() ?? '';
    if (query.length < 2 || query.length > 120) return json({ artists: [] });
    const rows = await apple('search', { term: query, entity: 'musicArtist', limit: '12' });
    return json({ artists: rows.filter(row => Number.isSafeInteger(row.artistId) && row.artistName)
      .map(row => ({ id: row.artistId, name: row.artistName })) });
  }
  if (url.pathname === '/api/tracks') {
    const id = Number(url.searchParams.get('id'));
    if (!Number.isSafeInteger(id) || id < 1) return json({ error: 'Invalid artist.' }, 400);
    const rows = await apple('lookup', { id, entity: 'song', limit: '25' });
    const tracks = rows.filter(row => row.kind === 'song' && row.artistId === id && row.trackName
      && row.trackExplicitness !== 'explicit' && /^https:\/\/music\.apple\.com\//.test(row.trackViewUrl))
      .map(row => ({ id: row.trackId, title: row.trackName, genre: row.primaryGenreName ?? '', url: row.trackViewUrl }));
    return json({ tracks: [...new Map(tracks.map(track => [normalize(track.title), track])).values()] });
  }
  return json({ error: 'Endpoint unavailable.' }, 404);
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (url.pathname.startsWith('/api/')) {
      try { return await api(request, env, url); }
      catch { return json({ error: 'Service temporarily unavailable.' }, 503); }
    }
    const file = assets.get(url.pathname);
    if (!file) return new Response('Page unavailable', { status: 404 });
    if (!['GET', 'HEAD'].includes(request.method)) return new Response(null, { status: 405 });
    return new Response(request.method === 'HEAD' ? null : Uint8Array.from(atob(file.data), char => char.charCodeAt(0)), {
      headers: { 'Content-Type': file.type, 'Cache-Control': 'no-cache', 'X-Content-Type-Options': 'nosniff' },
    });
  },
};
