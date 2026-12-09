import test from 'node:test';
import assert from 'node:assert/strict';
import { rxjsRoutes } from './markdown-support.mjs';

const { openFixture, assertCleanLoad, closeBrowser } = await import(process.env.JWEBMP_BROWSER_HARNESS);
const dir = process.env.PLUGIN_DIR;
const FIXTURE = 'markdown-content';

test.after(closeBrowser);

const respond = (type, body, status = 200) => (req, res) => { res.writeHead(status, { 'content-type': type }); res.end(body); return true; };

/** Opens the page: a real Angular application (JIT) rendering the plugin's own <markdown> tags. */
async function open(extra = {}, contextOptions) {
  const f = await openFixture(dir, FIXTURE, {
    jwScript: false,
    contextOptions,
    extraRoutes: {
      ...rxjsRoutes(dir, FIXTURE),
      '/doc.md': respond('text/markdown', '# Remote doc\n\nfrom **url**'),
      '/missing.md': respond('text/plain', 'nope', 404),
      ...extra,
    },
  });
  try {
    await f.page.waitForFunction(() => window.__bootstrapped || window.__bootstrapError, null, { timeout: 30000 });
    assert.equal(await f.page.evaluate(() => window.__bootstrapError ?? null), null, 'the Angular application must bootstrap');
    // the last scenario (fetched from a url) is the last thing to render
    await f.page.locator('#remote h1').waitFor({ timeout: 30000 });
    return f;
  } catch (e) { await f.close(); throw e; }
}
const ALLOWED_404 = ['/missing.md'];
// the browser logs a generic console error for the one deliberately missing document; failed requests are still checked by url
const clean = (f) => assertCleanLoad({ ...f, consoleErrors: f.consoleErrors.filter((e) => !/Failed to load resource.*404/.test(e)) }, { allowFailed: ALLOWED_404 });

test('the application boots with the plugin providers and renders basic markdown without console errors', async () => {
  const f = await open();
  try {
    clean(f);
    const basic = f.page.locator('#basic');
    assert.equal(await basic.locator('h1').innerText(), 'Heading One');
    assert.equal(await basic.locator('em').innerText(), 'emphasis');
    assert.equal(await basic.locator('strong').innerText(), 'strong');
    assert.equal(await basic.locator('p code').innerText(), 'inline code');
    assert.deepEqual(await basic.locator('li').allInnerTexts(), ['first', 'second']);
    assert.equal(await basic.locator('a').getAttribute('href'), 'https://example.org/x');
  } finally { await f.close(); }
});

test('code fences are highlighted by the plugin Prism setup; unknown and missing languages fall back to plain text', async () => {
  const f = await open();
  try {
    clean(f);
    const java = f.page.locator('#basic pre.language-java code');
    assert.ok((await java.locator('.token.keyword').allInnerTexts()).includes('class'), 'java keyword must be tokenised');
    assert.equal((await java.innerText()).trim(), 'class A { int x = 1; }');
    // unknown language: kept as text, escaped, no tokens, no error
    const unknown = f.page.locator('#fences pre.language-notalanguage code');
    assert.equal((await unknown.innerText()).trim(), 'keep <b>this</b> as text');
    assert.equal(await unknown.locator('*').count(), 0, 'the <b> in the fence must be text, not an element');
    // known javascript fence is tokenised in the same document
    assert.ok((await f.page.locator('#fences pre.language-javascript .token.keyword').allInnerTexts()).includes('const'));
    // no language at all: still a code block with the exact text
    const bare = f.page.locator('#fences pre code').filter({ hasText: 'no language at all' });
    assert.equal(await bare.count(), 1);
    assert.equal(await bare.locator('.token').count(), 0);
    // a table renders as a table
    assert.deepEqual(await f.page.locator('#fences table th').allInnerTexts(), ['a', 'b']);
    assert.deepEqual(await f.page.locator('#fences table td').allInnerTexts(), ['1', '2']);
  } finally { await f.close(); }
});

test('hostile markdown (script, event handlers, javascript: urls, iframes) is neutralised by default and nothing executes', async () => {
  const f = await open();
  try {
    clean(f);
    await f.page.locator('#hostile p').first().waitFor();
    // let any (wrongly) created image fire its error handler
    await f.page.waitForTimeout(500);
    const state = await f.page.evaluate(() => {
      const h = document.querySelector('#hostile');
      return {
        xss: window.__mdXss, scripts: h.querySelectorAll('script').length, iframes: h.querySelectorAll('iframe').length,
        handlers: [...h.querySelectorAll('*')].flatMap((e) => [...e.attributes].map((a) => a.name)).filter((n) => n.startsWith('on')),
        hrefs: [...h.querySelectorAll('a')].map((a) => a.getAttribute('href')),
        text: h.innerText,
      };
    });
    assert.equal(state.xss, undefined, 'no payload may run');
    assert.equal(state.scripts, 0);
    assert.equal(state.iframes, 0);
    assert.deepEqual(state.handlers, [], 'event-handler attributes must be stripped');
    assert.ok(state.hrefs.every((h) => !/^javascript:/i.test(h)), 'javascript: urls must be neutralised ' + JSON.stringify(state.hrefs));
    assert.match(state.text, /Plain bold text and a < b && c > d\./, 'ordinary markup and escaped comparison text survive');
    // clicking the element that carried an onclick does nothing
    await f.page.locator('#hostile div').filter({ hasText: 'click' }).click();
    assert.equal(await f.page.evaluate(() => window.__mdXss), undefined);
  } finally { await f.close(); }
});

test('setDisableSanitizer(true) is a real opt-in: only that component keeps event handlers', async () => {
  const f = await open();
  try {
    clean(f);
    await f.page.locator('#unsafe #unsafeimg').waitFor();
    await f.page.waitForFunction(() => window.__mdUnsafe === 1);
    await f.page.locator('#unsafeclick').click();
    assert.equal(await f.page.evaluate(() => window.__mdUnsafe), 2, 'with the sanitizer off the handlers run (documented opt-in)');
    assert.equal(await f.page.evaluate(() => window.__mdXss), undefined, 'the default (sanitized) component stays inert');
    assert.equal(await f.page.locator('#hostile img').count() >= 0, true);
    assert.equal(await f.page.locator('#hostile [onerror]').count(), 0);
  } finally { await f.close(); }
});

test('content that is special in the generated TypeScript string is shown literally and never evaluated', async () => {
  const f = await open();
  try {
    clean(f);
    const text = await f.page.locator('#literal').innerText();
    assert.equal(await f.page.evaluate(() => window.__tsInjected), undefined, 'a ${...} in content must not be evaluated');
    assert.match(text, /template \$\{window\.__tsInjected = 1\} and a lone backtick ` and \\n kept, path C:\\temp\\new/);
    assert.match(text, /end/);
    assert.doesNotMatch(await f.page.locator('#literal').innerHTML(), /a comment/, 'the sanitizer drops the html comment');
  } finally { await f.close(); }
});

test('empty and whitespace-only content renders nothing and raises no error', async () => {
  const f = await open();
  try {
    clean(f);
    assert.equal(await f.page.locator('#empty').count(), 1);
    assert.equal((await f.page.locator('#empty').innerHTML()).trim(), '');
    assert.equal((await f.page.locator('#blank').innerHTML()).trim(), '');
    assert.equal(await f.page.locator('#blank *').count(), 0);
  } finally { await f.close(); }
});

test('very large input (1500 paragraphs and a 1500 line code block) renders completely', async () => {
  const f = await open();
  try {
    clean(f);
    const large = f.page.locator('#large');
    await large.locator('pre.language-java').waitFor({ timeout: 30000 });
    assert.equal(await large.locator('> p').count(), 1500);
    assert.equal(await large.locator('> p').last().innerText(), 'Paragraph 1499 with bold');
    const code = await large.locator('pre.language-java code').innerText();
    assert.equal(code.trim().split('\n').length, 1500);
  } finally { await f.close(); }
});

test('inline mode renders without a paragraph wrapper', async () => {
  const f = await open();
  try {
    clean(f);
    assert.equal(await f.page.locator('#inline p').count(), 0);
    assert.equal(await f.page.locator('#inline strong').innerText(), 'bold');
    assert.equal((await f.page.locator('#inline').innerText()).trim(), 'plain bold inline');
  } finally { await f.close(); }
});

test('lineNumbers and start produce numbered rows starting at the requested line, only for that block', async () => {
  const f = await open();
  try {
    clean(f);
    const pre = f.page.locator('#lines pre.line-numbers');
    await pre.waitFor();
    assert.equal(await pre.getAttribute('data-start'), '5');
    assert.equal(await pre.locator('.line-numbers-rows > span').count(), 3, 'one row per source line');
    assert.equal(await f.page.locator('#basic pre.line-numbers').count(), 0, 'line numbers are off by default');
  } finally { await f.close(); }
});

test('emoji and katex are on only where the component asked for them', async () => {
  const f = await open();
  try {
    clean(f);
    assert.equal((await f.page.locator('#emoji').innerText()).trim(), 'smile \u{1F604} done');
    assert.equal((await f.page.locator('#noemoji').innerText()).trim(), 'smile :smile: done');
    // katex needs marked-katex-extension, declared by the plugin configurator: inline and display math both render
    assert.ok(await f.page.locator('#katex .katex').count() >= 2);
    assert.equal(await f.page.locator('#katex .katex-display').count(), 1, 'the $$ block is display math');
    assert.equal(await f.page.locator('#nokatex .katex').count(), 0);
    assert.match(await f.page.locator('#nokatex').innerText(), /\$E=mc\^2\$/);
  } finally { await f.close(); }
});

test('clipboard adds a working copy button only to the component that asked for it', async () => {
  const f = await open({}, { permissions: ['clipboard-read', 'clipboard-write'] });
  try {
    clean(f);
    const button = f.page.locator('#clipboard .markdown-clipboard-button');
    assert.equal(await button.count(), 1);
    assert.equal(await f.page.locator('#basic .markdown-clipboard-button, #fences .markdown-clipboard-button').count(), 0);
    await button.click();
    await f.page.waitForFunction(async () => (await navigator.clipboard.readText()).includes('const copied = 1;'), null, { timeout: 5000 });
  } finally { await f.close(); }
});

test('data bound to an application field re-renders when it changes', async () => {
  const f = await open();
  try {
    clean(f);
    assert.equal(await f.page.locator('#live h1').innerText(), 'Live one');
    await f.page.evaluate(() => { window.__app.update((a) => { a.liveDoc = '# Live two\n\nnow *changed*'; }); });
    await f.page.locator('#live h1', { hasText: 'Live two' }).waitFor();
    assert.equal(await f.page.locator('#live em').innerText(), 'changed');
    await f.page.evaluate(() => { window.__app.update((a) => { a.liveDoc = ''; }); });
    await f.page.waitForFunction(() => document.querySelector('#live').innerHTML.trim() === '');
    await f.page.evaluate(() => { window.__app.update((a) => { a.liveDoc = '# Back'; }); });
    await f.page.locator('#live h1', { hasText: 'Back' }).waitFor();
  } finally { await f.close(); }
});

test('content fetched from a source url renders, and a missing source does not break the other components', async () => {
  const f = await open();
  try {
    assert.equal(await f.page.locator('#remote strong').innerText(), 'url');
    assert.ok(f.failedRequests.some((r) => r.includes('/missing.md') && r.includes('404')), 'the missing source was requested');
    assert.equal((await f.page.locator('#remotemissing').innerHTML()).trim().replace(/<!--.*?-->/g, ''), '', 'nothing is rendered for a missing source');
    // everything else still rendered
    assert.equal(await f.page.locator('#basic h1').innerText(), 'Heading One');
    // the only page errors allowed are the failed request for the missing document
    assert.deepEqual(f.pageErrors, []);
  } finally { await f.close(); }
});
