import { artists, moods, recommend } from './catalog.mjs';

const android = window.StorymixAndroid;
const get = id => document.getElementById(id);
const preview = get('preview');
const context = preview.getContext('2d');
const state = { mood: 'Nostalgic', index: 0, original: false, favorites: [], enabled: new Set() };
let loadRequest = 0;
let searchVersion = 0;
let searchTimer;
let catalogResults = [];
let syncQueue = Promise.resolve();
let ready = false;
let guest = false;
const trackCache = new Map();
let exportVersion = 0;
let exportFile;
let exportTimer;
const key = name => name.normalize('NFKC').trim().toLowerCase();
try {
  const saved = JSON.parse(localStorage.getItem('storymix-artists'));
  if (Array.isArray(saved)) {
    state.favorites = saved.map(artist => typeof artist === 'string' ? { name: artist, id: null } : artist)
      .filter(artist => typeof artist?.name === 'string').slice(0, 30);
  }
} catch {
  // The account copy can still load.
}

async function request(path, options) {
  const response = await fetch('./api/' + path, { signal: AbortSignal.timeout(9000), ...options });
  if (!response.ok) throw Object.assign(new Error('Storymix service unavailable'), { status: response.status });
  return response.json();
}

function storeFavorites() {
  try { localStorage.setItem('storymix-artists', JSON.stringify(state.favorites)); } catch { /* Optional local copy. */ }
}

function saveFavorites() {
  if (guest) {
    get('sync-status').textContent = 'Favorites are saved in this browser.';
    return;
  }
  const body = JSON.stringify({ favorites: state.favorites });
  try { localStorage.setItem('storymix-favorites-pending', '1'); } catch { /* Optional local copy. */ }
  get('sync-status').textContent = 'Saving favorites…';
  syncQueue = syncQueue.then(async () => {
    try {
      await request('favorites', { method: 'PUT', headers: { 'Content-Type': 'application/json' }, body });
      if (body === JSON.stringify({ favorites: state.favorites })) {
        try { localStorage.removeItem('storymix-favorites-pending'); } catch { /* Optional local copy. */ }
      }
      get('sync-status').textContent = 'Favorites synced.';
    } catch {
      get('sync-status').textContent = 'Sync unavailable. Changes are saved in this browser.';
    }
  });
}

async function initializeFavorites() {
  try {
    const result = await request('favorites');
    guest = false;
    let pending = false;
    try { pending = localStorage.getItem('storymix-favorites-pending') === '1'; } catch { /* Optional local copy. */ }
    if (pending) saveFavorites();
    else if (result.favorites !== null) {
      state.favorites = result.favorites;
      storeFavorites();
      get('sync-status').textContent = 'Favorites synced.';
    } else if (state.favorites.length) saveFavorites();
  } catch (error) {
    guest = error.status === 401;
    get('sync-status').textContent = guest ? 'Favorites are saved in this browser.'
      : 'Account sync unavailable. Favorites are saved in this browser.';
  }
  ready = true;
  showArtists();
  refresh(false);
  loadTracks();
}

async function loadTracks() {
  const active = state.favorites.filter(artist => artist.id && !trackCache.has(artist.id));
  for (let start = 0; start < active.length; start += 4) {
    if (!active.slice(start).some(artist => state.favorites.some(favorite => favorite.id === artist.id))) break;
    await Promise.all(active.slice(start, start + 4).map(async artist => {
      if (trackCache.has(artist.id)) return;
      const pending = request('tracks?id=' + artist.id)
        .then(result => { trackCache.set(artist.id, result.tracks); })
        .catch(() => { trackCache.delete(artist.id); });
      trackCache.set(artist.id, pending);
      await pending;
    }));
    refresh(false, true);
  }
}

function button(label, pressed, action) {
  const element = document.createElement('button');
  element.type = 'button';
  element.textContent = label;
  element.setAttribute('aria-pressed', pressed);
  element.addEventListener('click', action);
  return element;
}

function cover(ctx, image, width, height) {
  const scale = Math.max(width / image.naturalWidth, height / image.naturalHeight);
  const drawnWidth = image.naturalWidth * scale;
  const drawnHeight = image.naturalHeight * scale;
  ctx.drawImage(image, (width - drawnWidth) / 2, (height - drawnHeight) / 2, drawnWidth, drawnHeight);
}

function analyze(image) {
  const sample = document.createElement('canvas');
  sample.width = 45;
  sample.height = 80;
  const ctx = sample.getContext('2d', { willReadFrequently: true });
  ctx.fillStyle = '#16161a';
  ctx.fillRect(0, 0, 45, 80);
  cover(ctx, image, 45, 80);
  const pixels = ctx.getImageData(0, 0, 45, 80).data;
  const bands = [[], []];
  const values = [];
  let warmth = 0;
  for (let i = 0; i < pixels.length; i += 4) {
    const light = (0.2126 * pixels[i] + 0.7152 * pixels[i + 1] + 0.0722 * pixels[i + 2]) / 255;
    const row = Math.floor(i / 180);
    if (row >= 8 && row <= 22) bands[0].push(light);
    if (row >= 58 && row <= 72) bands[1].push(light);
    values.push(light);
    warmth += (pixels[i] - pixels[i + 2]) / 255;
  }
  const mean = list => list.reduce((sum, value) => sum + value, 0) / list.length;
  const spread = list => {
    const average = mean(list);
    return Math.sqrt(mean(list.map(value => (value - average) ** 2)));
  };
  return { light: mean(values), contrast: spread(values) * 1.8, warmth: warmth / values.length, top: spread(bands[0]) + 0.025 < spread(bands[1]) };
}

function editsFor(mood, image) {
  const config = moods[mood];
  const lightDelta = config.tone - image.light;
  const contrastDelta = config.contrast - image.contrast;
  const light = Math.abs(lightDelta) > 0.075;
  const warm = config.warm && image.warmth < 0.15;
  return [
    light ? {
      id: 'tone', name: lightDelta > 0 ? 'Lift the exposure' : 'Lower the exposure',
      detail: lightDelta > 0 ? 'The image is dark for this mood. Bring up the midtones.' : 'The image is bright for this mood. Bring down the overall brightness.',
      filter: `brightness(${Math.max(0.8, Math.min(1.35, 1 + lightDelta * 0.9))})`,
    } : {
      id: 'tone', name: contrastDelta > 0 ? 'Add contrast' : 'Soften the contrast',
      detail: contrastDelta > 0 ? 'Give the light and dark areas more separation.' : 'Bring the light and dark areas closer together.',
      filter: `contrast(${Math.max(0.82, Math.min(1.24, 1 + contrastDelta * 1.2))})`,
    },
    warm ? {
      id: 'color', name: 'Warm the colors', detail: `Add a slight golden tint to match the ${mood.toLowerCase()} mood.`, filter: 'sepia(0.23) saturate(1.08)',
    } : {
      id: 'color', name: mood === 'Hype' ? 'Boost the colors' : 'Soften the colors',
      detail: mood === 'Hype' ? 'Boost saturation for a more energetic look.' : 'Dial back saturation for a softer look.',
      filter: mood === 'Hype' ? 'saturate(1.2)' : 'saturate(0.86)',
    },
    {
      id: 'placement', name: image.top ? 'Move caption to the top' : 'Keep caption near the bottom',
      detail: image.top ? 'The top has more even lighting behind the text.' : 'Use the lower area with a dark backing for readable text.',
    },
  ];
}

function draw(ctx, original, includeCaption = true) {
  const { width, height } = ctx.canvas;
  const draft = state.drafts?.[state.index];
  ctx.fillStyle = '#16161a';
  ctx.fillRect(0, 0, width, height);
  if (!state.image) return;
  ctx.save();
  if (!original) {
    const filters = state.edits.filter(edit => state.enabled.has(edit.id) && edit.filter).map(edit => edit.filter);
    if (filters.length) ctx.filter = filters.join(' ');
  }
  cover(ctx, state.image, width, height);
  ctx.restore();
  if (original || !draft || !includeCaption) return;

  const guided = state.enabled.has('placement');
  const y = guided ? (state.analysis.top ? 285 : 1510) : 1000;
  ctx.font = '700 54px system-ui, sans-serif';
  ctx.textBaseline = 'middle';
  const lines = [''];
  for (const word of draft.caption.split(' ')) {
    const last = lines.length - 1;
    const line = [lines[last], word].filter(Boolean).join(' ');
    if (ctx.measureText(line).width <= 830 || !lines[last]) lines[last] = line;
    else lines.push(word);
  }
  const boxWidth = Math.max(...lines.map(line => ctx.measureText(line).width)) + 82;
  const boxHeight = lines.length * 64 + 42;
  ctx.fillStyle = guided ? '#141417c9' : '#1414179e';
  ctx.beginPath();
  ctx.roundRect(90, y - 25, boxWidth, boxHeight, 23);
  ctx.fill();
  ctx.fillStyle = '#fff';
  lines.forEach((line, index) => ctx.fillText(line, 131, y + 27 + 64 * index));
}

function updateFit() {
  const draft = state.drafts[state.index];
  const score = 70 + (draft.primary ? 12 : draft.live && !draft.genreMatch ? 0 : 5) + Number(state.enabled.has('placement')) * 8
    + Number(state.enabled.has('tone')) * 4 + Number(state.enabled.has('color')) * 3;
  get('fit').textContent = `Story Fit · ${score}/100`;
  const match = draft.primary ? 'a primary' : 'a secondary';
  const placement = state.enabled.has('placement') ? 'The caption uses the suggested position and backing.' : 'The suggested position and backing can improve readability.';
  const pairing = draft.live
    ? (draft.genreMatch ? 'The catalog genre broadly fits this mood.' : 'This pick prioritizes your favorite artist. Its mood match is uncertain.')
    : `This track is ${match} match for ${state.mood.toLowerCase()}.`;
  get('reason').textContent = pairing + ' ' + placement;
}

function updateDraft() {
  const draft = state.drafts[state.index];
  get('drafts').replaceChildren(...state.drafts.map((_, index) => button(String(index + 1), state.index === index, () => {
    state.index = index;
    updateDraft();
    get('drafts').children[index].focus();
  })));
  Array.from(get('drafts').children).forEach((item, index) => item.setAttribute('aria-label', 'Draft ' + (index + 1)));
  get('track').textContent = draft.title;
  const source = draft.favorite ? ' · Favorite' : state.favorites.length ? ' · Outside favorites' : '';
  get('artist').textContent = draft.artist + source;
  get('song').href = draft.url ?? 'https://open.spotify.com/search/' + encodeURIComponent(`${draft.artist} ${draft.title}`);
  get('caption').textContent = draft.caption;
  get('status').textContent = '';
  updateFit();
  draw(context, state.original, get('export-caption').checked);
  prepareExport();
}

function refresh(resetEdits = false, preserveDraft = false) {
  if (!state.analysis) return;
  const previous = state.drafts?.[state.index];
  state.drafts = recommend(state.mood, state.favorites, state.analysis, trackCache);
  state.index = preserveDraft && previous && state.index > 0
    ? Math.max(0, state.drafts.findIndex(draft => draft.artist === previous.artist && draft.title === previous.title))
    : 0;
  if (resetEdits) {
    state.edits = editsFor(state.mood, state.analysis);
    state.enabled = new Set(state.edits.map(edit => edit.id));
    get('edits').replaceChildren(...state.edits.map(edit => {
      const label = document.createElement('label');
      const toggle = document.createElement('input');
      toggle.type = 'checkbox';
      toggle.checked = true;
      const copy = document.createElement('span');
      const title = document.createElement('strong');
      const detail = document.createElement('small');
      title.textContent = edit.name;
      detail.textContent = edit.detail;
      copy.append(title, detail);
      label.append(toggle, copy);
      toggle.addEventListener('change', () => {
        if (toggle.checked) state.enabled.add(edit.id);
        else state.enabled.delete(edit.id);
        setOriginal(false);
        updateFit();
        prepareExport();
      });
      return label;
    }));
  }
  updateDraft();
}

function setOriginal(value) {
  state.original = value;
  get('compare').setAttribute('aria-pressed', value);
  get('compare').textContent = value ? 'Show edited' : 'Show original';
  draw(context, value, get('export-caption').checked);
}

function showMoods() {
  get('moods').replaceChildren(...Object.keys(moods).map((mood, index) => button(mood, state.mood === mood, () => {
    state.mood = mood;
    setOriginal(false);
    refresh(true);
    showMoods();
    get('moods').children[index].focus();
  })));
}

function toggleArtist(artist) {
  if (!ready) return;
  const selected = state.favorites.find(item => key(item.name) === key(artist.name));
  if (selected && artist.id && !selected.id) {
    state.favorites = state.favorites.map(item => item === selected ? artist : item);
  } else if (selected) {
    state.favorites = state.favorites.filter(item => item !== selected);
  } else if (state.favorites.length < 30) {
    state.favorites = [...state.favorites, artist];
  } else {
    get('sync-status').textContent = 'You can save up to 30 artists.';
    return;
  }
  storeFavorites();
  saveFavorites();
  showArtists();
  get('search').focus();
  refresh();
  loadTracks();
}

function showArtists() {
  const query = key(get('search').value);
  const starter = artists.filter(name => key(name).includes(query)).map(name => ({ name, id: null }));
  const matches = [...new Map([...starter, ...catalogResults].map(artist => [key(artist.name), artist])).values()];
  const saved = state.favorites;
  get('saved-artists').replaceChildren(...saved.map(artist => button(artist.name + ' ×', true, () => toggleArtist(artist))));
  get('artists').replaceChildren(...matches.filter(artist => !saved.some(item => key(item.name) === key(artist.name)
    && (item.id || !artist.id))).map(artist => button(artist.name, false, () => toggleArtist(artist))));
  if (!get('artists').children.length && !query) get('artists').textContent = 'Search to add more artists.';
  get('favorites-button').textContent = saved.length ? `Favorite artists (${saved.length})` : 'Favorite artists';
}

function searchArtists() {
  const version = ++searchVersion;
  clearTimeout(searchTimer);
  catalogResults = [];
  showArtists();
  const query = get('search').value.trim();
  if (query.length < 2) return;
  searchTimer = setTimeout(async () => {
    try {
      const result = await request('artists?q=' + encodeURIComponent(query));
      if (version !== searchVersion) return;
      catalogResults = result.artists;
      showArtists();
      if (!get('artists').children.length) get('artists').textContent = 'No additional matches.';
    } catch {
      if (version === searchVersion && !get('artists').children.length) {
        get('artists').textContent = 'Live search unavailable. Try again shortly.';
      }
    }
  }, 300);
}

async function loadPhoto(file) {
  const request = ++loadRequest;
  const url = file ? URL.createObjectURL(file) : 'demo.jpg';
  get('photo-note').textContent = 'Reading photo…';
  try {
    const image = new Image();
    image.src = url;
    await image.decode();
    if (request !== loadRequest) return;
    state.analysis = analyze(image);
    state.image = image;
    state.original = false;
    refresh(true);
    setOriginal(false);
    get('photo-note').textContent = file ? 'Your photo stays on this device.' : 'Sample photo · Your uploads stay on this device.';
  } catch {
    if (request === loadRequest) get('photo-note').textContent = 'Could not read that photo. Try a JPEG, PNG, or WebP.';
  } finally {
    if (file) URL.revokeObjectURL(url);
  }
}

get('photo').addEventListener('change', event => {
  const file = event.target.files[0];
  event.target.value = '';
  if (file) loadPhoto(file);
});
get('demo').addEventListener('click', () => loadPhoto());
get('compare').addEventListener('click', () => setOriginal(!state.original));
get('favorites-button').addEventListener('click', () => get('favorites').showModal());
get('close').addEventListener('click', () => get('favorites').close());
get('search').addEventListener('input', searchArtists);
window.addEventListener('online', () => { if (ready) initializeFavorites(); });
get('copy').addEventListener('click', async () => {
  if (!state.drafts) return;
  try {
    if (android) android.copy(state.drafts[state.index].caption);
    else await navigator.clipboard.writeText(state.drafts[state.index].caption);
    get('status').textContent = 'Caption copied.';
  } catch {
    get('status').textContent = 'Copy unavailable. You can select and copy the caption above.';
  }
});
function prepareExport() {
  const version = ++exportVersion;
  clearTimeout(exportTimer);
  exportFile = undefined;
  get('download').disabled = true;
  get('share').disabled = true;
  const hasDraft = Boolean(state.image && state.drafts?.[state.index]);
  get('copy-song').disabled = !hasDraft;
  get('next-song').disabled = !hasDraft || state.drafts.length < 2;
  if (!hasDraft) return;

  // Prepare the file before the tap so sharing can use the tap's browser permission.
  exportTimer = setTimeout(() => {
    const output = document.createElement('canvas');
    output.width = preview.width;
    output.height = preview.height;
    draw(output.getContext('2d'), false, get('export-caption').checked);
    output.toBlob(blob => {
      if (version !== exportVersion) return;
      if (!blob) {
        get('status').textContent = 'Could not prepare the Story image.';
        return;
      }
      exportFile = new File([blob], 'storymix-story.jpg', { type: 'image/jpeg' });
      get('download').disabled = false;
      if (android) exportFile.androidData = output.toDataURL('image/jpeg', 0.93);
      const canShare = Boolean(android || (navigator.share && navigator.canShare?.({ files: [exportFile] })));
      get('share').hidden = !canShare;
      get('share').disabled = !canShare;
    }, 'image/jpeg', 0.93);
  }, 100);
}

get('export-caption').addEventListener('change', () => {
  setOriginal(false);
  prepareExport();
});
get('download').addEventListener('click', () => {
  if (!exportFile) return;
  if (android) {
    android.export(exportFile.androidData, false);
    return;
  }
  const url = URL.createObjectURL(exportFile);
  const link = document.createElement('a');
  link.href = url;
  link.download = exportFile.name;
  document.body.append(link);
  link.click();
  link.remove();
  setTimeout(() => URL.revokeObjectURL(url), 10000);
  get('status').textContent = 'Story image ready. Find it in your downloads.';
});
get('share').addEventListener('click', async () => {
  if (!exportFile) return;
  try {
    if (android) {
      android.export(exportFile.androidData, true);
      return;
    }
    await navigator.share({ files: [exportFile] });
    get('status').textContent = 'Image handed off to your device’s share menu.';
  } catch (error) {
    if (error.name !== 'AbortError') get('status').textContent = 'Sharing is unavailable. Use Download Story instead.';
  }
});
get('copy-song').addEventListener('click', async () => {
  const draft = state.drafts?.[state.index];
  if (!draft) return;
  try {
    const text = draft.title + ' — ' + draft.artist;
    if (android) android.copy(text);
    else await navigator.clipboard.writeText(text);
    get('status').textContent = 'Song and artist copied.';
  } catch {
    get('status').textContent = 'Copy unavailable. Search for the song title shown above in Instagram.';
  }
});
get('next-song').addEventListener('click', () => {
  if (!state.drafts?.length) return;
  state.index = (state.index + 1) % state.drafts.length;
  setOriginal(false);
  updateDraft();
  get('status').textContent = 'New draft selected: ' + state.drafts[state.index].title + '.';
});

showMoods();
showArtists();
initializeFavorites();
loadPhoto();

if (android) get('song').removeAttribute('target');

if (!android && 'serviceWorker' in navigator) {
  navigator.serviceWorker.register('./sw.js').catch(error => {
    console.warn('Storymix offline support could not start.', error);
  });
}
