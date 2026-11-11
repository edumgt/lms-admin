// Print a self-contained document (A4) without leaving the SPA: the markup is rendered in a hidden iframe so the
// app shell, dark theme and modals never reach the printer.
const PRINT_CSS = `
  @page { size: A4; margin: 16mm 15mm; }
  * { box-sizing: border-box; }
  body { margin: 0; color: #0b0b0b; font: 11pt/1.55 "Pretendard", "Nanum Gothic", "Malgun Gothic", sans-serif; -webkit-print-color-adjust: exact; print-color-adjust: exact; }
  h1 { margin: 0; font-size: 20pt; letter-spacing: -.01em; }
  h2 { margin: 18pt 0 6pt; padding-bottom: 3pt; border-bottom: 1px solid #0b0b0b; font-size: 12pt; }
  .head { display: flex; justify-content: space-between; align-items: flex-end; padding-bottom: 8pt; border-bottom: 2px solid #0b0b0b; }
  .head small { color: #52514e; font-size: 9pt; }
  dl { display: grid; grid-template-columns: 76pt 1fr 76pt 1fr; gap: 4pt 10pt; margin: 8pt 0 0; }
  dt { color: #52514e; } dd { margin: 0; font-weight: 600; }
  table { width: 100%; border-collapse: collapse; font-size: 10pt; }
  th, td { padding: 5pt 6pt; border-bottom: 1px solid #d9d8d2; text-align: left; }
  th { color: #52514e; font-weight: 600; }
  td.num, th.num { text-align: right; font-variant-numeric: tabular-nums; }
  .bar { height: 7pt; border-radius: 4pt; background: #eceae4; }
  .bar i { display: block; height: 100%; border-radius: 4pt; background: #2a78d6; }
  .big { font-size: 22pt; font-weight: 700; line-height: 1.1; }
  .tiles { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8pt; margin-top: 10pt; }
  .tile { padding: 8pt 10pt; border-radius: 6pt; background: #f5f4f0; }
  .tile small { display: block; color: #52514e; font-size: 8.5pt; }
  p { margin: 0 0 6pt; white-space: pre-wrap; }
  .muted { color: #7a7974; }
  .sign { display: flex; justify-content: flex-end; gap: 28pt; margin-top: 26pt; font-size: 10pt; }
  .sign span { display: inline-block; min-width: 110pt; border-bottom: 1px solid #0b0b0b; padding-bottom: 2pt; }
  footer { margin-top: 16pt; padding-top: 6pt; border-top: 1px solid #d9d8d2; color: #7a7974; font-size: 8pt; }
`;

/** @param {string} title document title (also the default file name when saving as PDF)  @param {string} html already-escaped body markup */
export function printHtml(title, html) {
  const frame = document.createElement('iframe');
  frame.setAttribute('aria-hidden', 'true');
  frame.style.cssText = 'position:fixed;right:0;bottom:0;width:0;height:0;border:0;';
  document.body.append(frame);
  const doc = frame.contentDocument;
  doc.open();
  doc.write(`<!doctype html><html lang="ko"><head><meta charset="utf-8"><title>${title.replace(/[<>&]/g, '')}</title><style>${PRINT_CSS}</style></head><body>${html}</body></html>`);
  doc.close();
  // Hand keyboard focus back to the app so Esc still closes the modal that started the print.
  const done = () => setTimeout(() => { frame.remove(); window.focus(); }, 500);
  frame.contentWindow.addEventListener('afterprint', done);
  // Let the frame lay out (fonts) before the print dialog snapshots it.
  setTimeout(() => { frame.contentWindow.focus(); frame.contentWindow.print(); }, 150);
}
