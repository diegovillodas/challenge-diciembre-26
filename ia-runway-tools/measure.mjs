const { chromium } = await import(`playwright-core`);
const browser = await chromium.launch({ channel: `chrome`, headless: true });
const sizes = [[1440, 900], [1280, 720], [390, 844]];
for (const r of [`tecnologia`, `negocio`]) {
  for (const [w, h] of sizes) {
    const page = await browser.newPage({ viewport: { width: w, height: h } });
    const errors = [];
    page.on(`pageerror`, (e) => errors.push(e.message));
    page.on(`console`, (m) => { if (m.type() === `error`) errors.push(m.text()); });
    await page.goto(`http://localhost:4200/#/${r}`, { waitUntil: `networkidle` });
    await page.waitForTimeout(1500);
    const data = await page.evaluate(() => {
      const box = (s) => { const e = document.querySelector(s); if (!e) return null; const b = e.getBoundingClientRect(); return [b.x, b.y, b.width, b.height].map(Math.round).join(`,`); };
      const css = (s, p) => { const e = document.querySelector(s); return e ? getComputedStyle(e).getPropertyValue(p).trim() : null; };
      const cards = [...document.querySelectorAll(`app-look-card`)].map((c) => Math.round(c.getBoundingClientRect().height));
      return { docH: document.documentElement.scrollHeight, docW: document.documentElement.scrollWidth, header: box(`header`), hero: box(`.hero`), h1: box(`h1`), h1Font: css(`h1`, `font-size`), filters: box(`app-edition-page .toolbar`), rack: box(`.rack`), card1: box(`app-look-card`), swatch: box(`.look__swatch`), cards: cards.join(`/`), pageMax: css(`html`, `--page-max`), bodyFont: css(`body`, `font-size`) };
    });
    console.log(JSON.stringify({ r, w, h, ...data, errors }));
    await page.screenshot({ path: `shot-${r}-${w}.png` });
    await page.close();
  }
}
await browser.close();
