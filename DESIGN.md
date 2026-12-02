---
name: "Parchment Atelier"
slug: "parchment-atelier"
schema: "freedesignmd/v2"
description: "Craft and artisan on parchment and ink: toasted paper, iron-gall ink blue, Newsreader headlines, Albert Sans text and typewriter-grade Plex Mono stamps. For bookbinders, ceramicists, letterpress and small-batch makers."
source: "https://freedesignmd.com/system/parchment-atelier"
aesthetic: "warm"
industry: "commerce"
default_mode: "light"
fonts:
  display: "Newsreader"
  body: "Albert Sans"
  mono: "IBM Plex Mono"
  google_fonts_url: "https://fonts.googleapis.com/css2?family=Newsreader:ital,opsz,wght@0,6..72,400;0,6..72,500;0,6..72,600;1,6..72,400&family=Albert+Sans:wght@400;500;600&family=IBM+Plex+Mono:wght@400;500&display=swap"
colors:
  light:
    background: "#efe3c8"
    foreground: "#2b2118"
    card: "#f7edd3"
    cardForeground: "#2b2118"
    muted: "#e3d4b3"
    mutedForeground: "#5c4c36"
    primary: "#26407a"
    primaryForeground: "#f7edd3"
    secondary: "#dccba5"
    secondaryForeground: "#2b2118"
    accent: "#e8d5a8"
    accentForeground: "#3b2c10"
    border: "rgba(43,33,24,0.28)"
    input: "rgba(43,33,24,0.42)"
    ring: "#26407a"
    destructive: "#9d2b22"
    destructiveForeground: "#fbf2dc"
    success: "#3d6b3a"
    successForeground: "#ffffff"
    warning: "#d49a2a"
    warningForeground: "#2a1c00"
  dark:
    background: "#1c1710"
    foreground: "#eadcbc"
    card: "#261f16"
    cardForeground: "#eadcbc"
    muted: "#30281c"
    mutedForeground: "#b5a583"
    primary: "#8fa8e0"
    primaryForeground: "#12182a"
    secondary: "#352c1f"
    secondaryForeground: "#eadcbc"
    accent: "#2a3350"
    accentForeground: "#c9d6f5"
    border: "rgba(234,220,188,0.2)"
    input: "rgba(234,220,188,0.34)"
    ring: "#8fa8e0"
    destructive: "#e07a6e"
    destructiveForeground: "#1c0d0a"
    success: "#86bd82"
    successForeground: "#0e1a0d"
    warning: "#e0b04a"
    warningForeground: "#1f1500"
chart:
  light: ["#26407a", "#9d2b22", "#b8862a", "#3d6b3a", "#6b4a6e"]
  dark: ["#8fa8e0", "#e07a6e", "#e0b04a", "#86bd82", "#c19ac8"]
type:
  display: { font: display, size: 88, size_mobile: 49, leading: 1, weight: 500, tracking: "-0.03em" }
  h1: { font: display, size: 52, size_mobile: 35, leading: 1.08, weight: 500, tracking: "-0.02em" }
  h2: { font: display, size: 34, size_mobile: 27, leading: 1.15, weight: 500, tracking: "-0.012em" }
  h3: { font: display, size: 24, size_mobile: 24, leading: 1.25, weight: 500, tracking: "-0.005em" }
  body: { font: body, size: 17, size_mobile: 17, leading: 1.6, weight: 400, tracking: "0em" }
  small: { font: body, size: 15, size_mobile: 15, leading: 1.5, weight: 400, tracking: "0em" }
  label: { font: mono, size: 12, size_mobile: 12, leading: 1.3, weight: 500, tracking: "0.08em", uppercase: true }
  mono: { font: mono, size: 13, size_mobile: 13, leading: 1.5, weight: 400, tracking: "0em" }
spacing: [4, 8, 12, 16, 24, 32, 48, 64, 88, 120]
radius: { sm: "2px", md: "4px", lg: "6px", xl: "10px", full: "9999px" }
shadow:
  light:
    sm: "0 1px 0 rgba(43,33,24,0.18)"
    md: "0 6px 16px -8px rgba(43,33,24,0.35)"
    lg: "0 24px 48px -16px rgba(43,33,24,0.5)"
  dark:
    sm: "0 1px 0 rgba(0,0,0,0.5)"
    md: "0 8px 20px -8px rgba(0,0,0,0.7)"
    lg: "0 28px 56px -16px rgba(0,0,0,0.85)"
motion:
  duration_ms: { instant: 100, fast: 180, base: 300, slow: 600 }
  easing: { standard: "cubic-bezier(0.3, 0.1, 0.3, 1)", out: "cubic-bezier(0.25, 0.9, 0.3, 1)", in: "cubic-bezier(0.55, 0, 0.9, 0.4)" }
  reveal: { distance_px: 10, stagger_ms: 70 }
layout: { max_width: 1080, columns: 12, gutter: 28, section_y: 88, section_y_mobile: 52, measure: "62ch" }
---

# Parchment Atelier, DESIGN.md

> Craft and artisan on parchment and ink: toasted paper, iron-gall ink blue, Newsreader headlines, Albert Sans text and typewriter-grade Plex Mono stamps. For bookbinders, ceramicists, letterpress and small-batch makers.

## How to use this file

1. Save this file as `DESIGN.md` in the project root and paste the `tokens.css` block (section 10) into your global stylesheet, or import `https://freedesignmd.com/system/parchment-atelier.css`, which also contains every component class.
2. **Claude Code:** add `Before any UI work, read @DESIGN.md and use only its tokens and component recipes.` to `CLAUDE.md`.
3. **Cursor:** create `.cursor/rules/design.mdc` with `alwaysApply: true` and the line `Follow @DESIGN.md for every color, font, radius, shadow, spacing and duration.`
4. **Lovable:** paste section 10 into `src/index.css` and add this file to Project Knowledge; ask for changes by role name (`primary`, `muted-foreground`), never by hex.
5. Default mode is **light**: dark mode is `class="dark"` on `<html>` (both modes are fully specified). Use semantic names only (`bg-primary`, `text-muted-foreground`, `.btn-primary`, `var(--radius-lg)`); if a value is not in this file, it does not belong in the UI.

## 1. Overview & personality

Parchment Atelier is a maker's workbench ledger. The canvas is toasted parchment `#efe3c8`, text is warm sepia ink `#2b2118`, and the action color is iron-gall ink blue `#26407a`, the blue of a dipped pen. Newsreader, set at its display optical size, gives headlines the calm contrast of a good book face; Albert Sans handles running text with clean, open letters; IBM Plex Mono stamps batch numbers, edition marks and prices like a typewriter. Borders are drawn as double-ruled frames and stitched dashes rather than shadows. Dark mode is candle-lit: umber `#1c1710` with aged-paper type and a pale ink-blue `#8fa8e0` action.

**At a glance**

- Aesthetic: Warm & crafted · Industry: Commerce · Default mode: light
- Type: Newsreader (display) · Albert Sans (body) · IBM Plex Mono (mono)
- Brand color (`primary`): `#26407a` light · `#8fa8e0` dark, on primary, text is `#f7edd3` / `#12182a`
- Corners: 2px / 4px / 6px / 10px · Container 1080px · Base motion 300ms

**Signature moves**

- Double-ruled frames (`3px double`) around feature panels, like a letterpress border
- Dashed stitch lines as dividers between product sections
- Typewriter stamps in IBM Plex Mono for edition numbers: `No. 37 of 120`
- Ink-blue `primary` for links and actions, a wax-red `destructive` used like a seal
- Headlines in Newsreader at weight 500, with Newsreader italics for captions and pull quotes

## 2. Color

Roles follow shadcn/ui naming, so `primary` is always the brand / main-action color and `foreground` is always body text. Every text pair below is WCAG AA (≥ 4.5:1) in both modes.

### Light mode (`:root`)

| Role | CSS variable | Value | Contrast | Usage |
|---|---|---|---|---|
| `background` | `--background` | `#efe3c8` |  | Page canvas |
| `foreground` | `--foreground` | `#2b2118` | 12.37:1 on background | Body text and headings on background |
| `card` | `--card` | `#f7edd3` |  | Cards, panels, popovers |
| `cardForeground` | `--card-foreground` | `#2b2118` | 13.51:1 on card | Text on card |
| `muted` | `--muted` | `#e3d4b3` |  | Subtle fills: table headers, code, skeletons |
| `mutedForeground` | `--muted-foreground` | `#5c4c36` | 5.64:1 on muted | Secondary text, captions, placeholders |
| `primary` | `--primary` | `#26407a` |  | Brand color: primary buttons, links, focus, active states |
| `primaryForeground` | `--primary-foreground` | `#f7edd3` | 8.59:1 on primary | Text and icons on primary |
| `secondary` | `--secondary` | `#dccba5` |  | Secondary buttons and quiet fills |
| `secondaryForeground` | `--secondary-foreground` | `#2b2118` | 9.85:1 on secondary | Text on secondary |
| `accent` | `--accent` | `#e8d5a8` |  | Hover and selected backgrounds (rows, menu items, ghost buttons) |
| `accentForeground` | `--accent-foreground` | `#3b2c10` | 9.34:1 on accent | Text on accent |
| `border` | `--border` | `rgba(43,33,24,0.28)` |  | Dividers and card outlines |
| `input` | `--input` | `rgba(43,33,24,0.42)` |  | Input borders |
| `ring` | `--ring` | `#26407a` |  | Focus ring |
| `destructive` | `--destructive` | `#9d2b22` |  | Errors and destructive actions |
| `destructiveForeground` | `--destructive-foreground` | `#fbf2dc` | 6.72:1 on destructive | Text on destructive |
| `success` | `--success` | `#3d6b3a` |  | Positive status |
| `successForeground` | `--success-foreground` | `#ffffff` | 6.25:1 on success | Text on success |
| `warning` | `--warning` | `#d49a2a` |  | Caution status |
| `warningForeground` | `--warning-foreground` | `#2a1c00` | 6.69:1 on warning | Text on warning |
| `chart-1…5` | `--chart-1…5` | `#26407a` `#9d2b22` `#b8862a` `#3d6b3a` `#6b4a6e` | | Data series, in this order |

### Dark mode (`.dark`)

| Role | CSS variable | Value | Contrast | Usage |
|---|---|---|---|---|
| `background` | `--background` | `#1c1710` |  | Page canvas |
| `foreground` | `--foreground` | `#eadcbc` | 13.11:1 on background | Body text and headings on background |
| `card` | `--card` | `#261f16` |  | Cards, panels, popovers |
| `cardForeground` | `--card-foreground` | `#eadcbc` | 11.99:1 on card | Text on card |
| `muted` | `--muted` | `#30281c` |  | Subtle fills: table headers, code, skeletons |
| `mutedForeground` | `--muted-foreground` | `#b5a583` | 6.00:1 on muted | Secondary text, captions, placeholders |
| `primary` | `--primary` | `#8fa8e0` |  | Brand color: primary buttons, links, focus, active states |
| `primaryForeground` | `--primary-foreground` | `#12182a` | 7.43:1 on primary | Text and icons on primary |
| `secondary` | `--secondary` | `#352c1f` |  | Secondary buttons and quiet fills |
| `secondaryForeground` | `--secondary-foreground` | `#eadcbc` | 10.10:1 on secondary | Text on secondary |
| `accent` | `--accent` | `#2a3350` |  | Hover and selected backgrounds (rows, menu items, ghost buttons) |
| `accentForeground` | `--accent-foreground` | `#c9d6f5` | 8.54:1 on accent | Text on accent |
| `border` | `--border` | `rgba(234,220,188,0.2)` |  | Dividers and card outlines |
| `input` | `--input` | `rgba(234,220,188,0.34)` |  | Input borders |
| `ring` | `--ring` | `#8fa8e0` |  | Focus ring |
| `destructive` | `--destructive` | `#e07a6e` |  | Errors and destructive actions |
| `destructiveForeground` | `--destructive-foreground` | `#1c0d0a` | 6.46:1 on destructive | Text on destructive |
| `success` | `--success` | `#86bd82` |  | Positive status |
| `successForeground` | `--success-foreground` | `#0e1a0d` | 8.20:1 on success | Text on success |
| `warning` | `--warning` | `#e0b04a` |  | Caution status |
| `warningForeground` | `--warning-foreground` | `#1f1500` | 8.99:1 on warning | Text on warning |
| `chart-1…5` | `--chart-1…5` | `#8fa8e0` `#e07a6e` `#e0b04a` `#86bd82` `#c19ac8` | | Data series, in this order |

## 3. Typography

Load fonts with:

```html
<link rel="preconnect" href="https://fonts.googleapis.com" />
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Newsreader:ital,opsz,wght@0,6..72,400;0,6..72,500;0,6..72,600;1,6..72,400&family=Albert+Sans:wght@400;500;600&family=IBM+Plex+Mono:wght@400;500&display=swap" />
```

| Role | Font | Size (390px → 1440px) | Line height | Weight | Tracking | Style | Class |
|---|---|---|---|---|---|---|---|
| `display` | Newsreader | 49px → 88px | 1 | 500 | -0.03em | – | `.type-display` |
| `h1` | Newsreader | 35px → 52px | 1.08 | 500 | -0.02em | – | `.type-h1` |
| `h2` | Newsreader | 27px → 34px | 1.15 | 500 | -0.012em | – | `.type-h2` |
| `h3` | Newsreader | 24px | 1.25 | 500 | -0.005em | – | `.type-h3` |
| `body` | Albert Sans | 17px | 1.6 | 400 | 0em | – | `.type-body` |
| `small` | Albert Sans | 15px | 1.5 | 400 | 0em | – | `.type-small` |
| `label` | IBM Plex Mono | 12px | 1.3 | 500 | 0.08em | uppercase | `.type-label` |
| `mono` | IBM Plex Mono | 13px | 1.5 | 400 | 0em | – | `.type-mono` |

- `h1`–`h3` elements map to the roles of the same name; `display` is for one hero headline per page.
- Fluid sizes use `clamp()` between the two values (see `--type-*-size` in tokens.css).
- Only the weights in this table are loaded; never use other weights.

## 4. Spacing & layout

Spacing is a 4px scale. Use these steps only (`--space-N` = N × 4px):

| Token | `--space-1` | `--space-2` | `--space-3` | `--space-4` | `--space-6` | `--space-8` | `--space-12` | `--space-16` | `--space-22` | `--space-30` |
|---|---|---|---|---|---|---|---|---|---|---|
| px | 4 | 8 | 12 | 16 | 24 | 32 | 48 | 64 | 88 | 120 |

- Container: max 1080px, 28px side gutters (`.container`).
- Grid: 12 columns, 28px gap.
- Sections: 88px vertical padding on desktop, 52px on mobile (`.section`).
- Long text: max 62ch per line (`.prose`).
- Centered single column for stories and product pages; product grids use three columns with stitched dividers.
- Feature panels sit inside a double-ruled frame with 32px inner padding.
- Each page ends with a maker's colophon: workshop address, edition sizes and a hand signature image.

## 5. Shape & elevation

| Radius | Value | Use |
|---|---|---|
| `--radius-sm` | 2px | badges, checkboxes, small chips |
| `--radius-md` | 4px | buttons, inputs, tabs (= shadcn `--radius`) |
| `--radius-lg` | 6px | cards, panels, menus |
| `--radius-xl` | 10px | dialogs, hero media, large surfaces |
| `--radius-full` | 9999px | avatars, pills, toggles |

| Shadow | Mode | Value |
|---|---|---|
| `--shadow-sm` | light | `0 1px 0 rgba(43,33,24,0.18)` |
| `--shadow-md` | light | `0 6px 16px -8px rgba(43,33,24,0.35)` |
| `--shadow-lg` | light | `0 24px 48px -16px rgba(43,33,24,0.5)` |
| `--shadow-sm` | dark | `0 1px 0 rgba(0,0,0,0.5)` |
| `--shadow-md` | dark | `0 8px 20px -8px rgba(0,0,0,0.7)` |
| `--shadow-lg` | dark | `0 28px 56px -16px rgba(0,0,0,0.85)` |

`sm` = resting card · `md` = hover / raised · `lg` = dialogs and popovers. Nothing else casts a shadow.

## 6. Motion

**Ink settling.** Elements fade in over 600ms with a 10px rise, then buttons press down 1px on click, like a stamp meeting paper. Hover recolors to ink blue without sliding; stamps (edition numbers) appear with a brief opacity pulse rather than a bounce.

| Token | Value | Use |
|---|---|---|
| `--duration-instant` | 100ms | press feedback, toggles |
| `--duration-fast` | 180ms | hover, focus, color changes |
| `--duration-base` | 300ms | menus, tabs, popovers, cards lifting |
| `--duration-slow` | 600ms | dialogs and scroll reveals |
| `--ease-standard` | `cubic-bezier(0.3, 0.1, 0.3, 1)` | state changes |
| `--ease-out` | `cubic-bezier(0.25, 0.9, 0.3, 1)` | entrances and reveals |
| `--ease-in` | `cubic-bezier(0.55, 0, 0.9, 0.4)` | exits |

- Scroll reveal (`.reveal` → `.reveal.is-in` via IntersectionObserver): rise 10px and fade over `--duration-slow` with `--ease-out`; siblings stagger by 70ms (`--reveal-index`).
- Use no durations other than the four above.
- `prefers-reduced-motion: reduce` → no transforms, reveals show immediately (included in tokens.css).

## 7. Components

Every component reads only variables from section 10, so light and dark mode work with no extra code. These are the exact rules (also in `https://freedesignmd.com/system/parchment-atelier.css`). In React/shadcn projects, put the same declarations on the matching shadcn component variants.

### Button

```html
<button class="btn btn-primary">Save</button>  <!-- btn-secondary · btn-outline · btn-ghost -->
```

```css
.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  height: 46px;
  padding: 0 24px;
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 500;
  letter-spacing: 0.005em;
  border-radius: var(--radius-sm);
  border: 1px solid transparent;
  white-space: nowrap;
  cursor: pointer;
  text-decoration: none;
  transition: background-color var(--duration-fast) var(--ease-standard), border-color var(--duration-fast) var(--ease-standard), color var(--duration-fast) var(--ease-standard), box-shadow var(--duration-fast) var(--ease-standard), transform var(--duration-fast) var(--ease-standard);
}
.btn-primary {
  background: var(--primary);
  color: var(--primary-foreground);
  box-shadow: 0 2px 0 color-mix(in oklab, var(--primary) 60%, black);
}
.btn-primary:hover:not(:disabled) {
  background: color-mix(in oklab, var(--primary) 88%, black);
}
.btn-primary:active:not(:disabled) {
  transform: translateY(2px);
  box-shadow: 0 0 0 transparent;
}
.btn-secondary {
  background: var(--secondary);
  color: var(--secondary-foreground);
  border-color: var(--border);
}
.btn-secondary:hover:not(:disabled) {
  background: var(--accent);
  color: var(--accent-foreground);
  border-color: var(--primary);
}
.btn-secondary:active:not(:disabled) {
  background: var(--muted);
}
.btn-outline {
  background: transparent;
  color: var(--primary);
  border: 2px solid var(--primary);
}
.btn-outline:hover:not(:disabled) {
  background: var(--primary);
  color: var(--primary-foreground);
}
.btn-outline:active:not(:disabled) {
  background: var(--primary);
  color: var(--primary-foreground);
  transform: translateY(1px);
}
.btn-ghost {
  background: transparent;
  color: var(--primary);
}
.btn-ghost:hover:not(:disabled) {
  background: var(--accent);
  color: var(--accent-foreground);
}
.btn-ghost:active:not(:disabled) {
  background: var(--secondary);
}
.btn:focus-visible {
  outline: 2px dashed var(--ring);
  outline-offset: 3px;
}
.btn:disabled, .btn[aria-disabled="true"] {
  opacity: 0.5;
  cursor: not-allowed;
}
```

### Input

```html
<input class="input" placeholder="you@company.com" />  <!-- aria-invalid="true" for errors -->
```

```css
.input {
  display: block;
  width: 100%;
  height: 46px;
  padding: 0 14px;
  font-family: var(--font-sans);
  font-size: 16px;
  color: var(--foreground);
  background: var(--card);
  border: 1px solid var(--input);
  border-radius: var(--radius-sm);
  outline: none;
  transition: border-color var(--duration-fast) var(--ease-standard), box-shadow var(--duration-fast) var(--ease-standard), background-color var(--duration-fast) var(--ease-standard);
  font-family: var(--font-sans);
}
.input::placeholder {
  color: var(--muted-foreground);
  opacity: 1;
}
.input:hover:not(:disabled):not(:focus) {
  border-color: var(--foreground);
}
.input:focus, .input:focus-visible {
  border-color: var(--ring);
  box-shadow: 0 0 0 3px color-mix(in oklab, var(--ring) 22%, transparent);
}
.input[aria-invalid="true"] {
  border-color: var(--destructive);
  box-shadow: 0 0 0 3px color-mix(in oklab, var(--destructive) 22%, transparent);
}
.input:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: var(--muted);
}
```

### Card

```html
<article class="card">…</article>  <!-- add card-interactive when the whole card is a link -->
```

```css
.card {
  background: var(--card);
  color: var(--card-foreground);
  border: 3px double var(--border);
  border-radius: var(--radius-sm);
  box-shadow: none;
  padding: 28px;
  transition: border-color var(--duration-base) var(--ease-out), box-shadow var(--duration-base) var(--ease-out), transform var(--duration-base) var(--ease-out), background-color var(--duration-base) var(--ease-out);
}
.card-interactive:hover {
  border-color: var(--primary);
}
```

### Badge

```html
<span class="badge badge-soft" data-tone="success">Paid</span>  <!-- badge-solid · badge-outline; tones: primary (default) · success · warning · destructive -->
```

```css
.badge {
  --tone: var(--primary);
  --tone-foreground: var(--primary-foreground);
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 24px;
  padding: 0 10px;
  border-radius: var(--radius-sm);
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 400;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  line-height: 1;
  white-space: nowrap;
}
.badge[data-tone="success"] {
  --tone: var(--success);
  --tone-foreground: var(--success-foreground);
}
.badge[data-tone="warning"] {
  --tone: var(--warning);
  --tone-foreground: var(--warning-foreground);
}
.badge[data-tone="destructive"] {
  --tone: var(--destructive);
  --tone-foreground: var(--destructive-foreground);
}
.badge-solid {
  background: var(--tone);
  color: var(--tone-foreground);
  border: 1px solid var(--tone);
}
.badge-soft {
  background: color-mix(in oklab, var(--tone) 14%, var(--card));
  color: var(--foreground);
  border: 1px solid color-mix(in oklab, var(--tone) 30%, transparent);
}
.badge-outline {
  background: transparent;
  color: var(--foreground);
  border: 1px solid var(--border);
}
```

### Navigation bar

```html
<nav class="nav"><a class="nav-link" aria-current="page">Home</a><a class="nav-link">Docs</a></nav>
```

```css
.nav {
  display: flex;
  align-items: center;
  gap: 4px;
  height: 68px;
  padding: 0 24px;
  background: var(--background);
  border-bottom: 3px double var(--border);
}
.nav-link {
  padding: 6px 2px;
  margin: 0 10px;
  border-bottom: 2px solid transparent;
  border-radius: var(--radius-sm);
  font-family: var(--font-display);
  font-size: 17px;
  font-weight: 500;
  letter-spacing: 0em;
  color: var(--muted-foreground);
  text-decoration: none;
  transition: color var(--duration-fast) var(--ease-standard), background-color var(--duration-fast) var(--ease-standard), border-color var(--duration-fast) var(--ease-standard);
}
.nav-link:hover {
  color: var(--foreground);
  border-bottom-color: var(--border);
}
.nav-link[aria-current="page"] {
  color: var(--foreground);
  border-bottom-color: var(--primary);
}
```

### Tabs

```html
<div class="tabs" role="tablist"><button class="tab" role="tab" aria-selected="true">Overview</button>…</div>
```

```css
.tabs {
  display: flex;
  gap: 24px;
  border-bottom: 1px solid var(--border);
}
.tab {
  height: 42px;
  padding: 0;
  margin-bottom: -1px;
  background: none;
  border: 0;
  border-bottom: 2px solid transparent;
  color: var(--muted-foreground);
  cursor: pointer;
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 500;
  letter-spacing: 0em;
  transition: color var(--duration-base) var(--ease-standard), background-color var(--duration-base) var(--ease-standard), border-color var(--duration-base) var(--ease-standard), box-shadow var(--duration-base) var(--ease-standard);
}
.tab:hover:not([aria-selected="true"]) {
  color: var(--foreground);
}
.tab[aria-selected="true"] {
  color: var(--foreground);
  border-bottom-color: var(--primary);
}
```

### Table

```html
<table class="table"><thead><tr><th>…</th></tr></thead><tbody><tr><td>…</td></tr></tbody></table>
```

```css
.table {
  width: 100%;
  border-collapse: collapse;
  font-size: 15px;
  font-variant-numeric: tabular-nums;
  border-top: 2px solid var(--foreground);
}
.table th {
  text-align: left;
  height: 40px;
  padding: 0 16px;
  font-family: var(--font-mono);
  font-size: 12px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  color: var(--foreground);
  border-bottom: 1px solid var(--foreground);
}
.table td {
  height: 50px;
  padding: 0 16px;
  border-bottom: 1px dashed var(--border);
  color: var(--foreground);
  transition: background-color var(--duration-fast) var(--ease-standard);
}
.table tbody tr:hover td {
  background: var(--accent);
  color: var(--accent-foreground);
}
```

### Dialog / modal

```html
<div class="dialog-overlay"><div class="dialog" role="dialog" aria-modal="true">…</div></div>
```

```css
.dialog-overlay {
  position: fixed;
  inset: 0;
  background: rgba(43,33,24,0.55);
  display: grid;
  place-items: center;
  padding: 24px;
}
.dialog {
  width: min(540px, 100%);
  background: var(--card);
  color: var(--card-foreground);
  border: 3px double var(--foreground);
  border-radius: var(--radius-sm);
  box-shadow: var(--shadow-lg);
  padding: 36px;
}
```

### Text link

```html
<a class="link" href="…">Read more</a>
```

```css
.link {
  color: var(--primary);
  text-decoration: underline;
  text-decoration-color: var(--primary);
  text-decoration-thickness: 1px;
  text-underline-offset: 4px;
  transition: color var(--duration-fast) var(--ease-standard), text-decoration-color var(--duration-fast) var(--ease-standard);
}
.link:hover {
  color: var(--foreground);
  text-decoration-style: dashed;
}
```

## 8. Imagery & iconography

**Imagery.** Warm, slightly overexposed photographs of hands at work: wheel-thrown clay, bookbinding thread, a letterpress bed. Shot on wood and linen at 4:5 or 1:1 with visible grain, captioned in IBM Plex Mono with the maker's name and edition. Hand-drawn borders and ink-stamp marks are allowed; stock photography is not.

**Icons.** Hand-drawn feeling 1.75px round-cap line icons at 22px (tools, a spool, a kiln, a quill), in `foreground` or `primary`. Section dividers use a small printer's fleuron or a row of stitched dashes.

## 9. Do / Don't

**Do**

- Frame feature panels in a `3px double` border and stitch sections with dashed rules
- Stamp edition numbers in IBM Plex Mono uppercase (`No. 37 of 120`)
- Use ink-blue `primary` for links and actions, wax-red `destructive` for removals
- Caption every image with maker, material and year
- Keep prose at 17px Albert Sans with a 62ch measure

**Don't**

- Don't use pure white; paper is always toasted parchment
- Don't use glossy gradients or blurred glass
- Don't set headlines in Albert Sans or running text in Newsreader
- Don't round beyond `--radius-xl` (10px) except for badges
- Don't swap ink blue for a brand color from outside this palette

## 10. tokens.css

Drop-in, shadcn/ui-compatible. Works with Tailwind v4 as-is (the `@theme inline` block creates `bg-primary`, `text-muted-foreground`, `font-heading`, `text-display`, `rounded-ui-lg`, `shadow-ui-md`…). Plain CSS projects can ignore the `@theme` block.

```css
/* Parchment Atelier, tokens.css
 * https://freedesignmd.com/system/parchment-atelier
 * shadcn/ui-compatible variables. Light on :root, dark on .dark.
 * Default mode: light.
 */
@import url("https://fonts.googleapis.com/css2?family=Newsreader:ital,opsz,wght@0,6..72,400;0,6..72,500;0,6..72,600;1,6..72,400&family=Albert+Sans:wght@400;500;600&family=IBM+Plex+Mono:wght@400;500&display=swap");

:root {
  --font-display: "Newsreader", ui-serif, Georgia, 'Times New Roman', serif;
  --font-sans: "Albert Sans", ui-serif, Georgia, 'Times New Roman', serif;
  --font-mono: "IBM Plex Mono", ui-monospace, SFMono-Regular, Menlo, monospace;
  --type-display-size: clamp(49px, 34.51px + 3.714vw, 88px);
  --type-display-leading: 1;
  --type-display-weight: 500;
  --type-display-tracking: -0.03em;
  --type-h1-size: clamp(35px, 28.69px + 1.619vw, 52px);
  --type-h1-leading: 1.08;
  --type-h1-weight: 500;
  --type-h1-tracking: -0.02em;
  --type-h2-size: clamp(27px, 24.40px + 0.667vw, 34px);
  --type-h2-leading: 1.15;
  --type-h2-weight: 500;
  --type-h2-tracking: -0.012em;
  --type-h3-size: 24px;
  --type-h3-leading: 1.25;
  --type-h3-weight: 500;
  --type-h3-tracking: -0.005em;
  --type-body-size: 17px;
  --type-body-leading: 1.6;
  --type-body-weight: 400;
  --type-body-tracking: 0em;
  --type-small-size: 15px;
  --type-small-leading: 1.5;
  --type-small-weight: 400;
  --type-small-tracking: 0em;
  --type-label-size: 12px;
  --type-label-leading: 1.3;
  --type-label-weight: 500;
  --type-label-tracking: 0.08em;
  --type-mono-size: 13px;
  --type-mono-leading: 1.5;
  --type-mono-weight: 400;
  --type-mono-tracking: 0em;
  --space-1: 4px;
  --space-2: 8px;
  --space-3: 12px;
  --space-4: 16px;
  --space-6: 24px;
  --space-8: 32px;
  --space-12: 48px;
  --space-16: 64px;
  --space-22: 88px;
  --space-30: 120px;
  --radius: 4px;
  --radius-sm: 2px;
  --radius-md: 4px;
  --radius-lg: 6px;
  --radius-xl: 10px;
  --radius-full: 9999px;
  --duration-instant: 100ms;
  --duration-fast: 180ms;
  --duration-base: 300ms;
  --duration-slow: 600ms;
  --ease-standard: cubic-bezier(0.3, 0.1, 0.3, 1);
  --ease-out: cubic-bezier(0.25, 0.9, 0.3, 1);
  --ease-in: cubic-bezier(0.55, 0, 0.9, 0.4);
  --reveal-distance: 10px;
  --reveal-stagger: 70ms;
  --container-max: 1080px;
  --gutter: 28px;
  --section-y: 88px;
  --section-y-mobile: 52px;
  --measure: 62ch;
  --background: #efe3c8;
  --foreground: #2b2118;
  --card: #f7edd3;
  --card-foreground: #2b2118;
  --muted: #e3d4b3;
  --muted-foreground: #5c4c36;
  --primary: #26407a;
  --primary-foreground: #f7edd3;
  --secondary: #dccba5;
  --secondary-foreground: #2b2118;
  --accent: #e8d5a8;
  --accent-foreground: #3b2c10;
  --border: rgba(43,33,24,0.28);
  --input: rgba(43,33,24,0.42);
  --ring: #26407a;
  --destructive: #9d2b22;
  --destructive-foreground: #fbf2dc;
  --success: #3d6b3a;
  --success-foreground: #ffffff;
  --warning: #d49a2a;
  --warning-foreground: #2a1c00;
  --chart-1: #26407a;
  --chart-2: #9d2b22;
  --chart-3: #b8862a;
  --chart-4: #3d6b3a;
  --chart-5: #6b4a6e;
  --shadow-sm: 0 1px 0 rgba(43,33,24,0.18);
  --shadow-md: 0 6px 16px -8px rgba(43,33,24,0.35);
  --shadow-lg: 0 24px 48px -16px rgba(43,33,24,0.5);
}

.dark {
  --background: #1c1710;
  --foreground: #eadcbc;
  --card: #261f16;
  --card-foreground: #eadcbc;
  --muted: #30281c;
  --muted-foreground: #b5a583;
  --primary: #8fa8e0;
  --primary-foreground: #12182a;
  --secondary: #352c1f;
  --secondary-foreground: #eadcbc;
  --accent: #2a3350;
  --accent-foreground: #c9d6f5;
  --border: rgba(234,220,188,0.2);
  --input: rgba(234,220,188,0.34);
  --ring: #8fa8e0;
  --destructive: #e07a6e;
  --destructive-foreground: #1c0d0a;
  --success: #86bd82;
  --success-foreground: #0e1a0d;
  --warning: #e0b04a;
  --warning-foreground: #1f1500;
  --chart-1: #8fa8e0;
  --chart-2: #e07a6e;
  --chart-3: #e0b04a;
  --chart-4: #86bd82;
  --chart-5: #c19ac8;
  --shadow-sm: 0 1px 0 rgba(0,0,0,0.5);
  --shadow-md: 0 8px 20px -8px rgba(0,0,0,0.7);
  --shadow-lg: 0 28px 56px -16px rgba(0,0,0,0.85);
}

/* Tailwind v4: utilities like bg-primary, text-muted-foreground, font-heading, text-display, rounded-ui-lg, shadow-ui-md */
@theme inline {
  --color-background: var(--background);
  --color-foreground: var(--foreground);
  --color-card: var(--card);
  --color-card-foreground: var(--card-foreground);
  --color-muted: var(--muted);
  --color-muted-foreground: var(--muted-foreground);
  --color-primary: var(--primary);
  --color-primary-foreground: var(--primary-foreground);
  --color-secondary: var(--secondary);
  --color-secondary-foreground: var(--secondary-foreground);
  --color-accent: var(--accent);
  --color-accent-foreground: var(--accent-foreground);
  --color-border: var(--border);
  --color-input: var(--input);
  --color-ring: var(--ring);
  --color-destructive: var(--destructive);
  --color-destructive-foreground: var(--destructive-foreground);
  --color-success: var(--success);
  --color-success-foreground: var(--success-foreground);
  --color-warning: var(--warning);
  --color-warning-foreground: var(--warning-foreground);
  --color-chart-1: var(--chart-1);
  --color-chart-2: var(--chart-2);
  --color-chart-3: var(--chart-3);
  --color-chart-4: var(--chart-4);
  --color-chart-5: var(--chart-5);
  --font-heading: var(--font-display);
  --font-body: var(--font-sans);
  --font-code: var(--font-mono);
  --radius-ui-sm: var(--radius-sm);
  --radius-ui-md: var(--radius-md);
  --radius-ui-lg: var(--radius-lg);
  --radius-ui-xl: var(--radius-xl);
  --text-display: var(--type-display-size);
  --text-display--line-height: var(--type-display-leading);
  --text-display--letter-spacing: var(--type-display-tracking);
  --text-display--font-weight: var(--type-display-weight);
  --text-h1: var(--type-h1-size);
  --text-h1--line-height: var(--type-h1-leading);
  --text-h1--letter-spacing: var(--type-h1-tracking);
  --text-h1--font-weight: var(--type-h1-weight);
  --text-h2: var(--type-h2-size);
  --text-h2--line-height: var(--type-h2-leading);
  --text-h2--letter-spacing: var(--type-h2-tracking);
  --text-h2--font-weight: var(--type-h2-weight);
  --text-h3: var(--type-h3-size);
  --text-h3--line-height: var(--type-h3-leading);
  --text-h3--letter-spacing: var(--type-h3-tracking);
  --text-h3--font-weight: var(--type-h3-weight);
  --text-body: var(--type-body-size);
  --text-body--line-height: var(--type-body-leading);
  --text-body--letter-spacing: var(--type-body-tracking);
  --text-body--font-weight: var(--type-body-weight);
  --text-small: var(--type-small-size);
  --text-small--line-height: var(--type-small-leading);
  --text-small--letter-spacing: var(--type-small-tracking);
  --text-small--font-weight: var(--type-small-weight);
  --text-label: var(--type-label-size);
  --text-label--line-height: var(--type-label-leading);
  --text-label--letter-spacing: var(--type-label-tracking);
  --text-label--font-weight: var(--type-label-weight);
  --text-mono: var(--type-mono-size);
  --text-mono--line-height: var(--type-mono-leading);
  --text-mono--letter-spacing: var(--type-mono-tracking);
  --text-mono--font-weight: var(--type-mono-weight);
  --shadow-ui-sm: var(--shadow-sm);
  --shadow-ui-md: var(--shadow-md);
  --shadow-ui-lg: var(--shadow-lg);
}

@layer base {
  body {
    background: var(--background);
    color: var(--foreground);
    font-family: var(--font-sans);
    font-size: var(--type-body-size);
    line-height: var(--type-body-leading);
    font-weight: var(--type-body-weight);
    letter-spacing: var(--type-body-tracking);
    -webkit-font-smoothing: antialiased;
  }
  .type-display {
    font-family: var(--font-display);
    font-size: var(--type-display-size);
    line-height: var(--type-display-leading);
    font-weight: var(--type-display-weight);
    letter-spacing: var(--type-display-tracking);
  }
  .type-h1 {
    font-family: var(--font-display);
    font-size: var(--type-h1-size);
    line-height: var(--type-h1-leading);
    font-weight: var(--type-h1-weight);
    letter-spacing: var(--type-h1-tracking);
  }
  .type-h2 {
    font-family: var(--font-display);
    font-size: var(--type-h2-size);
    line-height: var(--type-h2-leading);
    font-weight: var(--type-h2-weight);
    letter-spacing: var(--type-h2-tracking);
  }
  .type-h3 {
    font-family: var(--font-display);
    font-size: var(--type-h3-size);
    line-height: var(--type-h3-leading);
    font-weight: var(--type-h3-weight);
    letter-spacing: var(--type-h3-tracking);
  }
  .type-body {
    font-family: var(--font-sans);
    font-size: var(--type-body-size);
    line-height: var(--type-body-leading);
    font-weight: var(--type-body-weight);
    letter-spacing: var(--type-body-tracking);
  }
  .type-small {
    font-family: var(--font-sans);
    font-size: var(--type-small-size);
    line-height: var(--type-small-leading);
    font-weight: var(--type-small-weight);
    letter-spacing: var(--type-small-tracking);
  }
  .type-label {
    font-family: var(--font-mono);
    font-size: var(--type-label-size);
    line-height: var(--type-label-leading);
    font-weight: var(--type-label-weight);
    letter-spacing: var(--type-label-tracking);
    text-transform: uppercase;
  }
  .type-mono {
    font-family: var(--font-mono);
    font-size: var(--type-mono-size);
    line-height: var(--type-mono-leading);
    font-weight: var(--type-mono-weight);
    letter-spacing: var(--type-mono-tracking);
  }
  h1 {
    font-family: var(--font-display);
    font-size: var(--type-h1-size);
    line-height: var(--type-h1-leading);
    font-weight: var(--type-h1-weight);
    letter-spacing: var(--type-h1-tracking);
  }
  h2 {
    font-family: var(--font-display);
    font-size: var(--type-h2-size);
    line-height: var(--type-h2-leading);
    font-weight: var(--type-h2-weight);
    letter-spacing: var(--type-h2-tracking);
  }
  h3 {
    font-family: var(--font-display);
    font-size: var(--type-h3-size);
    line-height: var(--type-h3-leading);
    font-weight: var(--type-h3-weight);
    letter-spacing: var(--type-h3-tracking);
  }
  code, kbd, samp, pre {
    font-family: var(--font-mono);
  }
  ::selection {
    background: var(--primary);
    color: var(--primary-foreground);
  }
  .container {
    width: 100%;
    max-width: var(--container-max);
    margin-inline: auto;
    padding-inline: var(--gutter);
  }
  .section {
    padding-block: var(--section-y);
  }
  .prose {
    max-width: var(--measure);
  }
  .reveal {
    opacity: 0;
    transform: translateY(var(--reveal-distance));
    transition: opacity var(--duration-slow) var(--ease-out), transform var(--duration-slow) var(--ease-out);
    transition-delay: calc(var(--reveal-index, 0) * var(--reveal-stagger));
  }
  .reveal.is-in {
    opacity: 1;
    transform: none;
  }
  @media (prefers-reduced-motion: reduce) {
    .reveal { opacity: 1; transform: none; transition: none; }
    *, *::before, *::after { transition-duration: 0s !important; animation-duration: 0s !important; animation-iteration-count: 1 !important; }
  }
}
```

Tailwind v3:

```js
// tailwind.config.js, Tailwind v3 (v4 users: the @theme block in tokens.css does this)
module.exports = {
  darkMode: "class",
  theme: {
    extend: {
      colors: {
        "background": "var(--background)",
        "foreground": "var(--foreground)",
        "card": { DEFAULT: "var(--card)", foreground: "var(--card-foreground)" },
        "muted": { DEFAULT: "var(--muted)", foreground: "var(--muted-foreground)" },
        "primary": { DEFAULT: "var(--primary)", foreground: "var(--primary-foreground)" },
        "secondary": { DEFAULT: "var(--secondary)", foreground: "var(--secondary-foreground)" },
        "accent": { DEFAULT: "var(--accent)", foreground: "var(--accent-foreground)" },
        "border": "var(--border)",
        "input": "var(--input)",
        "ring": "var(--ring)",
        "destructive": { DEFAULT: "var(--destructive)", foreground: "var(--destructive-foreground)" },
        "success": { DEFAULT: "var(--success)", foreground: "var(--success-foreground)" },
        "warning": { DEFAULT: "var(--warning)", foreground: "var(--warning-foreground)" },
        chart: { 1: "var(--chart-1)", 2: "var(--chart-2)", 3: "var(--chart-3)", 4: "var(--chart-4)", 5: "var(--chart-5)" },
      },
      fontFamily: { heading: ["var(--font-display)"], body: ["var(--font-sans)"], code: ["var(--font-mono)"] },
      borderRadius: { "ui-sm": "var(--radius-sm)", "ui-md": "var(--radius-md)", "ui-lg": "var(--radius-lg)", "ui-xl": "var(--radius-xl)" },
      boxShadow: { "ui-sm": "var(--shadow-sm)", "ui-md": "var(--shadow-md)", "ui-lg": "var(--shadow-lg)" },
      transitionDuration: { instant: "var(--duration-instant)", fast: "var(--duration-fast)", base: "var(--duration-base)", slow: "var(--duration-slow)" },
      transitionTimingFunction: { standard: "var(--ease-standard)", out: "var(--ease-out)", in: "var(--ease-in)" },
      maxWidth: { container: "var(--container-max)", measure: "var(--measure)" },
    },
  },
};
```

Dependencies: `lucide-react`
