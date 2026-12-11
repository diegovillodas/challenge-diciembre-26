const { chromium } = await import(`playwright-core`);
const browser = await chromium.launch({ channel: `chrome`, headless: true });
for (const r of [`tecnologia`, `negocio`]) {
  const page = await browser.newPage({ viewport: { width: 1440, height: 900 } });
  const errors = [];
  page.on(`pageerror`, (e) => errors.push(e.message));
  page.on(`console`, (m) => { if (m.type() === `error`) errors.push(m.text()); });
  await page.goto(`http://localhost:4200/#/${r}`, { waitUntil: `networkidle` });
  await page.waitForTimeout(1200);
  const docW = await page.evaluate(() => document.documentElement.scrollWidth);
  console.log(`== ${r} docW=${docW}`);
  const buttons = page.getByTestId(`edition.open-detail`);
  const n = await buttons.count();
  for (let i = 0; i < n; i++) {
    await buttons.nth(i).click();
    await page.getByTestId(`edition.detail`).waitFor();
    await page.waitForTimeout(400);
    const info = await page.evaluate(() => {
      const sel = (id) => `[data-testid=${JSON.stringify(id)}]`;
      const panel = document.querySelector(sel(`edition.detail`));
      const blocks = [...panel.querySelectorAll(sel(`shared.block`))].map((b) => {
        const h = b.querySelector(`h3`); const s = getComputedStyle(h);
        const body = b.querySelector(`dl`) ? `dl` : b.querySelector(`ol`) ? `ol` : b.querySelector(`.tags`) ? `tags` : b.querySelector(`ul`) ? `ul` : `?`;
        return `${h.textContent.trim()} [${body}] h3=${s.fontSize}/${s.fontWeight}/${s.color}`;
      });
      const active = document.activeElement;
      return { title: panel.querySelector(`h2`).textContent.trim().slice(0, 40), blocks, focus: active ? active.getAttribute(`data-testid`) : null, swatchH: Math.round(panel.querySelector(`app-swatch`).getBoundingClientRect().height) };
    });
    await page.keyboard.press(`ArrowRight`);
    await page.waitForTimeout(200);
    const next = await page.getByTestId(`edition.detail`).locator(`h2`).textContent();
    if (i === 0) await page.screenshot({ path: `detail-${r}.png` });
    await page.keyboard.press(`Escape`);
    await page.waitForTimeout(300);
    const open = await page.getByTestId(`edition.detail`).count();
    const after = await page.evaluate(() => ({ focus: document.activeElement ? document.activeElement.getAttribute(`data-testid`) : null, text: document.activeElement ? document.activeElement.textContent.trim() : null }));
    console.log(JSON.stringify({ i, ...info, arrowChanged: next.trim().slice(0, 40) !== info.title, afterEsc: { open: open > 0, ...after } }));
  }
  console.log(`errors=${JSON.stringify(errors)}`);
  await page.close();
}
await browser.close();
