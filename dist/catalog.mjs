export const moods = {
  Nostalgic: { tone: 0.56, contrast: 0.37, warm: true, captions: ['A little piece of today to keep.', 'Some days stay with you.', 'Filed under moments worth keeping.'] },
  Chill: { tone: 0.52, contrast: 0.32, warm: false, captions: ['Letting the day take its time.', 'A quiet minute for myself.', 'Nothing to rush here.'] },
  Romantic: { tone: 0.57, contrast: 0.34, warm: true, captions: ['The small things get me every time.', 'Life in softer colors.', 'A moment I’d replay.'] },
  Hype: { tone: 0.56, contrast: 0.57, warm: false, captions: ['Turn this moment up.', 'Right where the good part starts.', 'This one has its own tempo.'] },
};

export const tracks = [
  ['Taylor Swift', 'august', 'Nostalgic', 'Romantic'],
  ['Taylor Swift', 'Daylight', 'Romantic', 'Chill'],
  ['Taylor Swift', 'Cruel Summer', 'Hype', 'Nostalgic'],
  ['Billie Eilish', 'ocean eyes', 'Chill', 'Nostalgic'],
  ['Billie Eilish', 'BIRDS OF A FEATHER', 'Romantic', 'Hype'],
  ['Billie Eilish', 'bad guy', 'Hype'],
  ['The Weeknd', 'Blinding Lights', 'Hype', 'Nostalgic'],
  ['The Weeknd', 'I Feel It Coming', 'Romantic', 'Chill'],
  ['SZA', 'Good Days', 'Chill', 'Nostalgic'],
  ['SZA', 'Snooze', 'Romantic', 'Chill'],
  ['Frank Ocean', 'Pink + White', 'Nostalgic', 'Chill'],
  ['Frank Ocean', 'Sweet Life', 'Chill', 'Romantic'],
  ['Dua Lipa', 'Levitating', 'Hype', 'Romantic'],
  ['Dua Lipa', 'Dance The Night', 'Hype'],
  ['Harry Styles', 'As It Was', 'Nostalgic', 'Hype'],
  ['Harry Styles', 'Adore You', 'Romantic', 'Chill'],
  ['Arijit Singh', 'Kesariya', 'Romantic', 'Chill'],
  ['Arijit Singh', 'Ilahi', 'Hype', 'Nostalgic'],
  ['Laufey', 'From The Start', 'Romantic', 'Nostalgic'],
  ['Laufey', 'Valentine', 'Romantic', 'Chill'],
  ['Coldplay', 'Yellow', 'Romantic', 'Nostalgic'],
  ['Coldplay', 'Adventure of a Lifetime', 'Hype'],
];

export const artists = [...new Set(tracks.map(([artist]) => artist))].sort();

const moodGenres = {
  Nostalgic: /oldies|classic|folk|singer\/songwriter/i,
  Chill: /ambient|jazz|acoustic|singer\/songwriter/i,
  Romantic: /r&b|soul|jazz/i,
  Hype: /dance|electronic|hip-hop|house/i,
};

export function recommend(mood, favorites, image, catalog = new Map()) {
  const config = moods[mood];
  const setting = image.light < 0.36 ? 'low light' : image.light > 0.68 ? 'bright light' : 'soft light';
  const offset = setting === 'low light' ? 1 : setting === 'bright light' ? 2 : 0;
  const nameKey = name => name.normalize('NFKC').toLowerCase();
  const saved = new Set(favorites.map(artist => nameKey(artist.name)));
  const curated = tracks.filter(track => track.slice(2).includes(mood)).map(([artist, title, primary]) => ({
    artist, title, primary: primary === mood, favorite: saved.has(nameKey(artist)),
  }));
  const live = favorites.flatMap(artist => {
    const rows = catalog.get(artist.id);
    if (!Array.isArray(rows)) return [];
    return rows.map(track => ({
      artist: artist.name, title: track.title, url: track.url, favorite: true, live: true,
      genreMatch: moodGenres[mood].test(track.genre),
    })).sort((a, b) => Number(b.genreMatch) - Number(a.genreMatch)).slice(0, 1);
  });
  const rank = draft => Number(draft.favorite) * 10 + (draft.primary ? 4 : draft.live ? Number(draft.genreMatch) * 2 : 3);
  const distinct = new Map();
  for (const draft of [...curated, ...live]) {
    const id = nameKey(draft.artist + ' ' + draft.title);
    const existing = distinct.get(id);
    if (existing && draft.live) existing.url = draft.url;
    else distinct.set(id, draft);
  }
  return [...distinct.values()].sort((a, b) => rank(b) - rank(a)).slice(0, 3)
    .map((draft, index) => ({
      ...draft,
      caption: index === 0 && setting === 'low light' && mood === 'Chill'
        ? 'A quiet moment after dark.'
        : config.captions[(index + offset) % config.captions.length],
    }));
}
