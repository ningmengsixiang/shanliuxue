// 逐屏渲染 drafts.html -> 750x1624 PNG（CDP）
// 用法: node render.js [port]
const { spawn } = require('child_process');
const http = require('http');
const fs = require('fs');
const path = require('path');
const { pathToFileURL } = require('url');

const ROOT = path.resolve(__dirname, '..');                 // reports/design-drafts
const HTML = path.join(__dirname, 'drafts.html');
const CHROME = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const PORT = process.argv[2] || '9444';

const SCREENS = [
  ['s01', '01-list-pending.png'],
  ['s02', '02-list-accepted.png'],
  ['s03', '03-list-completed.png'],
  ['s04', '04-list-rejected.png'],
  ['s05', '05-detail-pending.png'],
  ['s06', '06-reject-reason.png'],
  ['s07', '07-detail-accepted.png'],
  ['s08', '08-detail-completed.png'],
  ['s09', '09-empty.png'],
];

const sleep = ms => new Promise(r => setTimeout(r, ms));
const getJSON = url => new Promise((res, rej) => {
  http.get(url, r => { let d=''; r.on('data', c => d += c); r.on('end', () => res(JSON.parse(d))); }).on('error', rej);
});

(async () => {
  const chrome = spawn(CHROME, [
    '--headless=new', '--disable-gpu', '--no-first-run', '--no-default-browser-check',
    `--remote-debugging-port=${PORT}`, '--user-data-dir=/tmp/slx-draft-chrome',
    '--window-size=375,812', '--hide-scrollbars', '--force-device-scale-factor=2', 'about:blank',
  ], { stdio: 'ignore' });

  let wsUrl;
  for (let i = 0; i < 50; i++) {
    try {
      const list = await getJSON(`http://127.0.0.1:${PORT}/json/list`);
      const page = list.find(t => t.type === 'page');
      if (page) { wsUrl = page.webSocketDebuggerUrl; break; }
    } catch (e) {}
    await sleep(200);
  }
  if (!wsUrl) { console.error('NO_CHROME'); chrome.kill(); process.exit(1); }

  const ws = new WebSocket(wsUrl);
  let id = 0;
  const pending = new Map();
  ws.onmessage = ev => {
    const m = JSON.parse(ev.data);
    if (m.id && pending.has(m.id)) { pending.get(m.id)(m); pending.delete(m.id); }
  };
  await new Promise(r => ws.onopen = r);
  const send = (method, params = {}) => new Promise(r => {
    const i = ++id; pending.set(i, r);
    ws.send(JSON.stringify({ id: i, method, params }));
  });
  const evalJS = async expr => {
    const r = await send('Runtime.evaluate', { expression: expr, awaitPromise: true, returnByValue: true });
    if (r.result?.exceptionDetails) console.error('JS ERR', JSON.stringify(r.result.exceptionDetails).slice(0, 400));
    return r.result?.result?.value;
  };

  await send('Page.enable');
  await send('Runtime.enable');
  await send('Emulation.setDeviceMetricsOverride', { width: 375, height: 812, deviceScaleFactor: 2, mobile: true });
  await send('Page.navigate', { url: pathToFileURL(HTML).href });

  // 等待图片与字体
  await evalJS(`(async () => {
    await document.fonts.ready;
    await Promise.all([...document.images].map(img => img.complete ? Promise.resolve() :
      new Promise(res => { img.onload = img.onerror = res; })));
    await new Promise(r => setTimeout(r, 400));
    return 1;
  })()`);

  for (const [sid, file] of SCREENS) {
    await evalJS(`(() => {
      document.querySelectorAll('.screen').forEach(s => {
        s.style.display = s.id === '${sid}' ? 'flex' : 'none';
      });
      window.scrollTo(0, 0);
      return 1;
    })()`);
    await sleep(250);

    // 溢出诊断
    const diag = await evalJS(`(() => {
      const sc = document.getElementById('${sid}');
      const out = [];
      const blocks = sc.querySelectorAll('.cards,.dbody,.chips,.reason-grid,.sheet');
      blocks.forEach(b => {
        if (b.scrollHeight > b.clientHeight + 2) {
          out.push(b.className + ' scroll=' + b.scrollHeight + ' client=' + b.clientHeight);
        }
      });
      // 元素超出屏幕右/下边界（排除 tabbar 内部与绝对定位）
      const bad = [];
      sc.querySelectorAll('*').forEach(el => {
        const r = el.getBoundingClientRect();
        if (r.width === 0 || r.height === 0) return;
        if (r.right > 376 || r.bottom > 813) {
          const cs = getComputedStyle(el);
          if (cs.position === 'fixed') return;
          bad.push(el.className || el.tagName + ' r=' + Math.round(r.right) + ' b=' + Math.round(r.bottom));
        }
      });
      return JSON.stringify({ out, bad: bad.slice(0, 8) });
    })()`);

    const shot = await send('Page.captureScreenshot', { format: 'png' });
    if (!shot.result?.data) { console.error('SHOT FAIL', sid); continue; }
    const outPath = path.join(ROOT, file);
    fs.writeFileSync(outPath, Buffer.from(shot.result.data, 'base64'));
    console.log(`OK ${file}  ${diag || ''}`);
  }

  ws.close();
  chrome.kill();
  console.log('DONE');
  process.exit(0);
})().catch(e => { console.error(e); process.exit(1); });
