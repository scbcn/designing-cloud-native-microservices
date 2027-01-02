const { chromium } = require('playwright-core')
const fs = require('node:fs')
const assert = require('node:assert/strict')
const { pathToFileURL } = require('node:url')

async function check(browser) {
  const page = await browser.newPage()
  page.on('requestfailed', req => console.log(req.url(), req.failure()))
  page.on('pageerror', err => console.error(err))
  await page.addScriptTag({path: require.resolve('mermaid/dist/mermaid.min.js')})
  await page.evaluate(() => mermaid.initialize({startOnLoad:false}))
  let count = 0
  for (const file of fs.readdirSync('docs', {recursive:true})) {
    if (!file.endsWith('.md') || file.startsWith('reference/')) continue
    const md = fs.readFileSync('docs/' + file, 'utf8')
    for (const [,source] of md.matchAll(/```mermaid\n([\s\S]*?)```/g)) {
      console.log('Rendering', file)
      await page.evaluate(async src => {
        const {svg} = await mermaid.render('testDiagram', src)
        if (!svg.includes('<svg')) throw Error('Missing diagram')
      }, source)
      count++
    }
  }
  assert(count >= 9)
  for (const name of ['events', 'kata']) {
    await page.goto(pathToFileURL('slides/index.html').href)
    await page.click('a[href="' + name + '.html"]')
    await page.waitForFunction(() => window.Reveal?.isReady())
    assert.deepEqual(await page.locator('.community img').evaluateAll(imgs =>
      imgs.map(i => i.getAttribute('src'))), [3,4,5,6,9,10].map(i => 'community/' + i + '.png'))
    await page.waitForFunction(() => [...document.images].every(i => i.naturalWidth))
    await page.keyboard.press('ArrowDown')
    await page.waitForFunction(() => Reveal.getIndices().v === 1)
    await page.keyboard.press('ArrowRight')
    await page.waitForFunction(() => Reveal.getIndices().h === 1)
    for (const hash of await page.locator('nav a').evaluateAll(links => links.map(a => a.hash))) {
      assert(await page.evaluate(hash => {
        const [h,v] = hash.slice(2).split('/').map(Number)
        return !!Reveal.getSlide(h,v)
      }, hash), hash)
    }
    if (name === 'events') {
      await page.click('nav a[href="#/2"]')
      for (const title of ['What is EventStorming?', 'Who created it?', 'Why put the story on a wall?', 'Who will tell the story?', 'Two Americanos for table 7']) {
        await page.waitForFunction(title => Reveal.getCurrentSlide().querySelector('h2')?.textContent === title, title)
        if (title !== 'Two Americanos for table 7') await page.keyboard.press('ArrowDown')
      }
      await page.evaluate(() => Reveal.slide(5, 3))
      await page.locator('#legend.present img').waitFor({state:'visible'})
      for (let n = 1; n <= 2; n++) {
        await page.keyboard.press('Space')
        await page.waitForFunction(n => document.querySelectorAll('#legend .fragment.visible').length === n, n)
      }
      assert(await page.locator('#legend').evaluate(el => el.scrollHeight <= 700))
    }
    if (name === 'kata') {
      for (let i=0; i<3; i++) {
        const slide = page.locator('section.diagram').nth(i)
        await slide.evaluate(el => {
          const {h,v} = Reveal.getIndices(el)
          Reveal.slide(h,v)
        })
        await slide.locator('svg').first().waitFor({state:'visible'})
      }
    }
    console.log(name, 'navigation and visuals OK')
  }
}

chromium.launch({channel:'chrome'}).then(async browser => {
  try { await check(browser) } finally { await browser.close() }
}).catch(error => { console.error(error); process.exitCode = 1 })
