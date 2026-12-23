// CDP 冒烟测试：遍历全部路由，收集 JS 异常与空渲染，并截图首页
const { spawn } = require('child_process');
const http = require('http');

const CHROME = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const BASE = process.argv[2] || 'http://127.0.0.1:5199/index.html';
const PORT = 9333;

const chrome = spawn(CHROME, [
  '--headless=new', '--disable-gpu', '--no-first-run', '--no-default-browser-check',
  `--remote-debugging-port=${PORT}`, '--user-data-dir=/tmp/slx-h5-chrome-profile',
  '--window-size=390,844', '--hide-scrollbars', 'about:blank',
], { stdio: 'ignore' });

const sleep = ms => new Promise(r => setTimeout(r, ms));
const getJSON = url => new Promise((res, rej) => http.get(url, r => { let d=''; r.on('data', c => d+=c); r.on('end', () => res(JSON.parse(d))); }).on('error', rej));

(async () => {
  let wsUrl;
  for (let i = 0; i < 40; i++) {
    try { const list = await getJSON(`http://127.0.0.1:${PORT}/json/list`); const page = list.find(t => t.type === 'page'); if (page) { wsUrl = page.webSocketDebuggerUrl; break; } } catch (e) {}
    await sleep(300);
  }
  if (!wsUrl) { console.error('NO_CHROME'); process.exit(1); }
  const ws = new WebSocket(wsUrl);
  let id = 0; const pending = new Map(); const errors = [];
  ws.onmessage = ev => {
    const m = JSON.parse(ev.data);
    if (m.id && pending.has(m.id)) { pending.get(m.id)(m); pending.delete(m.id); }
    if (m.method === 'Runtime.exceptionThrown') errors.push('EXC: ' + (m.params.exceptionDetails.exception?.description || m.params.exceptionDetails.text));
    if (m.method === 'Runtime.consoleAPICalled' && m.params.type === 'error') errors.push('CONSOLE: ' + m.params.args.map(a => a.value || a.description).join(' '));
  };
  await new Promise(r => ws.onopen = r);
  const send = (method, params = {}) => new Promise(r => { const i = ++id; pending.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
  const evalJS = async expr => { const r = await send('Runtime.evaluate', { expression: expr, awaitPromise: true, returnByValue: true }); return r.result?.result?.value; };

  await send('Page.enable'); await send('Runtime.enable');
  await send('Emulation.setDeviceMetricsOverride', { width: 390, height: 844, deviceScaleFactor: 2, mobile: true });
  await send('Page.navigate', { url: BASE + '#/login' });
  await sleep(1500);

  const routes = await evalJS(`JSON.stringify(Object.keys(SLX.views))`);
  const list = JSON.parse(routes || '[]');
  console.log('routes:', list.length);

  // 登录失败拦截
  const gate = await evalJS(`(() => { SLX.state.loggedIn=false; SLX.state.agreed=false; location.hash='#/student/home'; return new Promise(r=>setTimeout(()=>r(location.hash),300)); })()`);
  console.log('gate(未登录访问受保护路由) ->', gate);

  // 勾协议 + 登录
  await evalJS(`(() => { SLX.state.loggedIn=true; SLX.state.agreed=true; SLX.state.role='student'; SLX.save(); return 1; })()`);

  const sample = { ':id': { 'student/university/:id': 'u1', 'student/major/:id': 'm1', 'student/case/:id': 'c1', 'student/project/:id': 'p1', 'student/teacher/:id': 't1', 'student/booking/:id': 't1', 'student/lecture/:id': 'l1', 'student/post/:id': 'po1', 'student/chat/:id': 'ch1', 'teacher/student/:id': 's1' } };
  let fail = 0;
  for (const key of list) {
    let path = key;
    if (key.includes(':id')) path = sample[':id'][key] ? key.replace(':id', sample[':id'][key]) : key.replace(':id', '1');
    await evalJS(`location.hash = '#/${path}'`);
    await sleep(120);
    const res = await evalJS(`(async () => { await new Promise(r=>setTimeout(r,500)); await new Promise(r=>{const t=Date.now();(function p(){const im=[...document.querySelectorAll('img')];if(im.every(i=>i.complete)||Date.now()-t>4000)r();else setTimeout(p,100)})()}); const app=document.getElementById('app'); const txt=(app?.innerText||'').trim(); return JSON.stringify({ len: txt.length, undef: /undefined|NaN/.test(txt), tabbar: !!document.querySelector('.tabbar'), imgBroken: [...document.querySelectorAll('img')].filter(i=>!i.complete||i.naturalWidth===0).length }); })()`);
    const o = JSON.parse(res);
    const bad = o.len < 20 || o.undef || o.imgBroken > 0;
    if (bad) fail++;
    console.log((bad ? 'FAIL ' : 'ok   ') + path.padEnd(30) + ' text=' + o.len + ' tab=' + o.tabbar + ' brokenImg=' + o.imgBroken + (o.undef ? ' HAS_UNDEF' : ''));
  }
  // 截图首页
  await evalJS(`location.hash = '#/student/home'`); await sleep(400);
  const shot = await send('Page.captureScreenshot', { format: 'png' });
  if (shot.result?.data) require('fs').writeFileSync(process.argv[3] || '/tmp/slx-h5-home.png', Buffer.from(shot.result.data, 'base64'));
  console.log('JS errors:', errors.length); errors.slice(0, 20).forEach(e => console.log('  ' + e));
  console.log(fail === 0 && errors.length === 0 ? 'SMOKE PASS' : 'SMOKE FAIL');
  ws.close(); chrome.kill(); process.exit(fail === 0 && errors.length === 0 ? 0 : 2);
})();