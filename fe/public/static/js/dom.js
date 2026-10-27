// Tiny DOM helpers.

const ESC = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' };

/** HTML-escapes a value for interpolation into template strings. */
export function esc(value) {
  return String(value ?? '').replace(/[&<>"']/g, (c) => ESC[c]);
}

/** Creates a single element from an HTML string. */
export function el(html) {
  const t = document.createElement('template');
  t.innerHTML = html.trim();
  return t.content.firstElementChild;
}

export const fmt = {
  number: (n) => Number(n || 0).toLocaleString('ko-KR'),
  won: (n) => `${Number(n || 0).toLocaleString('ko-KR')}원`,
  /** 1,234,000 -> "123만" style compact label for axes. */
  compactWon(n) {
    const v = Number(n || 0);
    if (Math.abs(v) >= 100_000_000) return `${(v / 100_000_000).toFixed(1).replace(/\.0$/, '')}억`;
    if (Math.abs(v) >= 10_000) return `${Math.round(v / 10_000).toLocaleString('ko-KR')}만`;
    return v.toLocaleString('ko-KR');
  },
  date: (s) => (s ? String(s).slice(0, 10) : ''),
  datetime: (s) => (s ? String(s).slice(0, 16) : ''),
};
