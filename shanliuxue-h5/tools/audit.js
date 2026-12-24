// 全站页面审计（DEMO READY 验收工具）
// 用法：node tools/audit.js [--url http://127.0.0.1:5199/index.html] [--port 9581] [--shots <dir>] [--only student/] [--json out.json]
// 输出：逐路由 × 双视口（390×844 / 375×812）的 JS 错误 / 裂图 / 横向溢出 / 元素越界 / undefined 文案 / 残留「演示」占位入口
const { spawn } = require('child_process');
const http = require('http');
const fs = require('fs');
const path = require('path');

const args = process.argv.slice(2);
const arg = (k, d) => { const i = args.indexOf('--' + k); return i >= 0 ? args[i + 1] : d; };
const BASE = arg('url', 'http://127.0.0.1:5199/index.html');
const PORT = +arg('port', 9500 + Math.floor(Math.random() * 400));
const SHOTS = arg('shots', '');
const ONLY = arg('only', '');
const ONLY_VP = arg('vp', '');
const JSONOUT = arg('json', '');
const CHROME = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const VIEWPORTS = [{ w: 390, h: 844, name: '390x844' }, { w: 375, h: 812, name: '375x812' }].filter((v) => !ONLY_VP || v.name === ONLY_VP);
const SAMPLE = { 'student/university/:id': 'u1', 'student/major/:id': 'm1', 'student/case/:id': 'c1', 'student/project/:id': 'p1', 'student/teacher/:id': 't1', 'student/teacher-info/:id': 't1', 'student/booking/:id': 't1', 'student/booking-picker/:id': 't1', 'student/lecture/:id': 'l1', 'student/post/:id': 'po1', 'student/chat/:id': 'ch1', 'teacher/student/:id': 's1', 'teacher/appt/:id': 'a1' };

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
const getJSON = (url) => new Promise((res, rej) => http.get(url, (r) => { let d = ''; r.on('data', (c) => (d += c)); r.on('end', () => res(JSON.parse(d))); }).on('error', rej));

(async () => {
  if (SHOTS) fs.mkdirSync(SHOTS, { recursive: true });
  const chrome = spawn(CHROME, ['--headless=new', '--disable-gpu', '--no-first-run', '--no-default-browser-check',
    '--remote-debugging-port=' + PORT, '--user-data-dir=/tmp/slx-audit-' + PORT + '-' + Date.now(), '--window-size=390,844', '--hide-scrollbars', 'about:blank'], { stdio: 'ignore' });
  let wsUrl;
  for (let i = 0; i < 50; i++) {
    try { const list = await getJSON('http://127.0.0.1:' + PORT + '/json/list'); const p = list.find((t) => t.type === 'page'); if (p) { wsUrl = p.webSocketDebuggerUrl; break; } } catch (e) {}
    await sleep(300);
  }
  if (!wsUrl) { console.error('NO_CHROME (port ' + PORT + ')'); process.exit(2); }
  const ws = new WebSocket(wsUrl);
  let id = 0; const pending = new Map(); let errors = [];
  ws.onmessage = (ev) => {
    const m = JSON.parse(ev.data);
    if (m.id && pending.has(m.id)) { pending.get(m.id)(m); pending.delete(m.id); }
    if (m.method === 'Runtime.exceptionThrown') errors.push('EXC: ' + (m.params.exceptionDetails.exception?.description || m.params.exceptionDetails.text).split('\n')[0]);
    if (m.method === 'Runtime.consoleAPICalled' && m.params.type === 'error') errors.push('CONSOLE: ' + m.params.args.map((a) => a.value || a.description).join(' ').split('\n')[0]);
  };
  await new Promise((r) => (ws.onopen = r));
  const send = (method, params = {}) => new Promise((r) => { const i = ++id; pending.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
  const ev = async (expr) => { const r = await send('Runtime.evaluate', { expression: expr, awaitPromise: true, returnByValue: true }); return r.result?.result?.value; };
  const shot = async (file) => { const r = await send('Page.captureScreenshot', { format: 'png' }); fs.writeFileSync(file, Buffer.from(r.result.data, 'base64')); };
  await send('Page.enable'); await send('Runtime.enable');

  const PROBLEM = [];
  let totalChecks = 0, first = true, routes = [];
  for (const vp of VIEWPORTS) {
    await send('Emulation.setDeviceMetricsOverride', { width: vp.w, height: vp.h, deviceScaleFactor: 2, mobile: true });
    await send('Page.navigate', { url: BASE + '#/login' });
    await sleep(800);
    for (let i = 0; i < 30; i++) { if (await ev(`!!(window.SLX && SLX.views && Object.keys(SLX.views).length)`)) break; await sleep(300); }
    await sleep(400);
    if (first) {
      await ev(`(() => { try { localStorage.removeItem('slx_h5_state_v1'); } catch(e){} SLX.state.loggedIn = true; SLX.state.agreed = true; SLX.state.role = 'student'; SLX.save(); return 1; })()`);
      routes = JSON.parse(await ev(`JSON.stringify(Object.keys(SLX.views))`));
      first = false;
    } else {
      await ev(`(() => { try { localStorage.removeItem('slx_h5_state_v1'); } catch(e){} SLX.state.loggedIn = true; SLX.state.agreed = true; SLX.state.role = 'student'; SLX.save(); return 1; })()`);
    }
    for (const key of routes) {
      if (ONLY && !key.includes(ONLY)) continue;
      let p = key;
      if (key.includes(':id')) p = SAMPLE[key] ? key.replace(':id', SAMPLE[key]) : key.replace(':id', '1');
      errors = [];
      await ev(`SLX.state.role = ${JSON.stringify(key.startsWith('teacher/') ? 'teacher' : 'student')}; SLX.state.teacherVerified = true; location.hash = '#/${p}'; 1`);
      await sleep(430);
      const res = JSON.parse(await ev(`(async () => {
        await new Promise(r => setTimeout(r, 420));
        await new Promise(r => { const t = Date.now(); (function q(){ const im = [...document.querySelectorAll('img')]; if (im.every(i => i.complete) || Date.now() - t > 4000) r(); else setTimeout(q, 100); })(); });
        const vw = window.innerWidth;
        const imgs = [...document.querySelectorAll('img')];
        const broken = imgs.filter(i => i.getAttribute('src') && (!i.complete || i.naturalWidth === 0)).map(i => (i.getAttribute('src') || '').slice(0, 80));
        const emptySrc = imgs.filter(i => !i.getAttribute('src')).length;
        const doc = document.documentElement;
        const frame = document.querySelector('.frame');
        const txt = (document.getElementById('app')?.innerText || '');
        const bad = [];
        document.querySelectorAll('.frame *').forEach(el => {
          const cs = getComputedStyle(el);
          if (cs.display === 'none' || cs.visibility === 'hidden' || +cs.opacity === 0) return;
          const r = el.getBoundingClientRect();
          if (r.width < 1 || r.height < 1) return;
          if (r.right > vw + 1.5 || r.left < -1.5) {
            let par = el.parentElement, scroll = false;
            while (par && par !== document.body) { const pcs = getComputedStyle(par); if (/(auto|scroll)/.test(pcs.overflowX + pcs.overflow)) { scroll = true; break; } par = par.parentElement; }
            if (scroll) return;
            if (el.closest('.tabbar')) return;
            bad.push((typeof el.className === 'string' && el.className.trim() ? '.' + el.className.trim().split(/\\s+/).join('.') : el.tagName) + '[' + Math.round(r.left) + '..' + Math.round(r.right) + ']');
          }
        });
        const demoBtns = [...document.querySelectorAll('[onclick*="演示"]')].map(e => (e.innerText || '').trim().slice(0, 18)).filter(Boolean);
        return JSON.stringify({
          len: txt.trim().length,
          undef: /undefined|NaN/.test(txt),
          broken, emptySrc,
          docOverflow: doc.scrollWidth - vw,
          frameOverflow: frame ? frame.scrollWidth - frame.clientWidth : 0,
          bad: bad.slice(0, 6),
          demoBtns: demoBtns.slice(0, 6),
          hasTab: !!document.querySelector('.tabbar'),
          errPage: /页面渲染出错|页面不存在/.test(txt)
        });
      })()`));
      totalChecks++;
      const issues = [];
      if (res.errPage) issues.push('渲染出错页');
      if (res.len < 20) issues.push('内容为空 len=' + res.len);
      if (res.undef) issues.push('含 undefined/NaN 文案');
      if (res.broken.length) issues.push('裂图 ' + res.broken.length + ' 张');
      if (res.emptySrc) issues.push('空 src 图片 ' + res.emptySrc + ' 张');
      if (res.docOverflow > 1) issues.push('页面横向溢出 ' + res.docOverflow + 'px');
      if (res.frameOverflow > 1) issues.push('frame 横向溢出 ' + res.frameOverflow + 'px');
      if (res.bad.length) issues.push('元素越界 ' + res.bad.join(', '));
      if (errors.length) issues.push('JS 错误 ' + errors.slice(0, 2).join(' | '));
      if (issues.length) PROBLEM.push({ route: p, vp: vp.name, issues });
      if (res.demoBtns.length) PROBLEM.push({ route: p, vp: vp.name, issues: ['残留演示占位入口: ' + res.demoBtns.join(' / ')] });
      if (SHOTS && vp.name === VIEWPORTS[0].name) await shot(path.join(SHOTS, p.replace(/\//g, '_') + '.png'));
    }
  }
  ws.close(); chrome.kill();
  const hard = PROBLEM.filter((p) => !p.issues[0].startsWith('残留演示占位'));
  const soft = PROBLEM.filter((p) => p.issues[0].startsWith('残留演示占位'));
  console.log('AUDIT routes=' + routes.length + ' viewports=' + VIEWPORTS.length + ' checks=' + totalChecks);
  for (const p of hard) console.log('FAIL [' + p.vp + '] ' + p.route + ' :: ' + p.issues.join(' ; '));
  for (const p of soft) console.log('WARN [' + p.vp + '] ' + p.route + ' :: ' + p.issues.join(' ; '));
  if (JSONOUT) fs.writeFileSync(JSONOUT, JSON.stringify({ routes: routes.length, checks: totalChecks, fail: hard, warn: soft }, null, 1));
  console.log(hard.length ? 'AUDIT FAIL (' + hard.length + ')' : 'AUDIT PASS' + (soft.length ? '（仍有 ' + soft.length + ' 条演示占位 WARN）' : ''));
  process.exit(hard.length ? 1 : 0);
})();