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
      const chapters = [
        ['What does “ready” mean?', 'What is EventStorming?', 'Who created it?', 'How will we work?'],
        ['Set up one wall per team', 'Two Americanos for table 7', 'Where does the story end?'],
        ['What counts as an event?', 'Write silently on your own', 'Build one timeline per team', 'Can someone else tell the story?'],
        ['Who asked for it?', 'Trace requests back to people', 'When should someone act?', 'Can you change the outcome?'],
        ['Only one cup is ready', 'What must we check together?', 'Who gets to say “ready”?']
      ]
      for (const [h, titles] of chapters.entries()) {
        for (const [v, title] of titles.entries()) {
          if (v || h) await page.keyboard.press(v ? 'ArrowDown' : 'ArrowRight')
          await page.waitForFunction(title => Reveal.getCurrentSlide().querySelector('h2')?.textContent === title, title)
          assert(await page.evaluate(() => Reveal.getCurrentSlide().scrollHeight <= 700), title)
        }
      }
      await page.keyboard.press('ArrowDown')
      await page.locator('#legend.present img').waitFor({state:'visible'})
      for (let n = 1; n <= 2; n++) {
        await page.keyboard.press('Space')
        await page.waitForFunction(n => document.querySelectorAll('#legend .fragment.visible').length === n, n)
      }
      assert(await page.locator('#legend').evaluate(el => el.scrollHeight <= 700))
      await page.keyboard.press('ArrowRight')
      await page.waitForFunction(() => Reveal.getIndices().h === 7)
      await page.keyboard.press('ArrowDown')
      await page.keyboard.press('ArrowDown')
      await page.waitForFunction(() => Reveal.getCurrentSlide().textContent.includes('20:25 · Finish at 20:30'))
    }
    if (name === 'kata') {
      await page.click('nav a[href="#/1/1"]')
      await page.waitForFunction(() => Reveal.getCurrentSlide().textContent.includes('What is an architecture kata?'))
      for (let h=2; h<=7; h++) {
        await page.keyboard.press('ArrowRight')
        await page.waitForFunction(h => Reveal.getIndices().h === h, h)
      }
      assert.match(await page.locator('section.present:not(.stack)').innerText(), /Predict before we look/)
      for (let v=1; v<=5; v++) {
        await page.keyboard.press('ArrowDown')
        await page.waitForFunction(v => Reveal.getIndices().v === v, v)
        assert(await page.evaluate(() => Reveal.getCurrentSlide().scrollHeight <= 700), 'Showcase slide ' + v)
        if (v === 2) await page.locator('.map img').waitFor({state:'visible'})
        if (v === 4) assert.equal(await page.locator('.trace tbody tr').count(), 4)
      }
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
  const mobile = await browser.newPage({viewport:{width:320,height:568},isMobile:true,hasTouch:true})
  mobile.on('pageerror', err => console.error(err))
  await mobile.goto(pathToFileURL('slides/index.html').href)
  await mobile.tap('a[href="kata.html"]')
  await mobile.waitForFunction(() => window.Reveal?.isReady())
  await mobile.waitForSelector('#touch-nav[data-ready="true"]')
  assert(await mobile.evaluate(() => !Reveal.isScrollView()))
  const at = (h,v) => mobile.waitForFunction(([h,v]) => {
    const pos = Reveal.getIndices()
    return pos.h === h && pos.v === v
  }, [h,v], {timeout:5000})
  const move = async (direction,h,v) => {
    await mobile.tap('[data-move="'+direction+'"]')
    await at(h,v).catch(async error => {
      console.error('Navigation failed',direction,await mobile.evaluate(() => JSON.stringify(Reveal.getIndices())))
      throw error
    })
  }
  const checkBar = () => mobile.evaluate(() => [...document.querySelectorAll('#touch-nav button')].every(b => {
    const r = b.getBoundingClientRect()
    return r.left >= 0 && r.right <= innerWidth && r.bottom <= innerHeight && r.width >= 44 && r.height >= 44
  }))
  assert(await checkBar())
  const touch = await mobile.context().newCDPSession(mobile)
  async function swipe(x,y,dx,dy) {
    for (let i=0; i<=5; i++) {
      await touch.send('Input.dispatchTouchEvent', {
        type: i ? 'touchMove' : 'touchStart',
        touchPoints: [{x:x+dx*i/5, y:y+dy*i/5}]
      })
    }
    await touch.send('Input.dispatchTouchEvent',{type:'touchEnd',touchPoints:[]})
  }
  await swipe(260,240,-200,0)
  await at(1,0)
  await swipe(160,400,0,-230)
  await at(1,1)
  await move('left',0,0)
  await move('right',1,0)
  await mobile.tap('nav a[href="#/6"]')
  await at(6,0)
  for (let v=1; v<=6; v++) {
    await move('down',6,v)
    assert(await mobile.evaluate(() => Reveal.getCurrentSlide().scrollHeight <= 1080), 'Portrait detail ' + v)
  }
  await move('up',6,5)
  await move('right',7,0)
  await mobile.tap('#toc')
  await at(1,0)
  await mobile.setViewportSize({width:568,height:320})
  await mobile.waitForFunction(() => Reveal.getConfig().width === 1100)
  assert(await checkBar())
  await mobile.tap('nav a[href="#/8"]')
  await at(8,0)
  await move('down',8,1)
  await mobile.locator('.diagram.present svg').first().waitFor({state:'visible'})
  await mobile.close()
  console.log('Mobile kata navigation and scenario checks passed')
}

chromium.launch({channel:'chrome'}).then(async browser => {
  try { await check(browser) } finally { await browser.close() }
}).catch(error => { console.error(error); process.exitCode = 1 })
