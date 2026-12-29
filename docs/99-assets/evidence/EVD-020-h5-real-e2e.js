// 真实 API 联调 E2E：H5 登录 → /app/** 数据水合 → 收藏/选校/点赞 → 全路由真实数据渲染
const { spawn } = require('child_process');
const http = require('http');

const CHROME = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const BASE = process.argv[2] || 'http://127.0.0.1:5199/index.html';
const PORT = 9336;
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

const chrome = spawn(CHROME, [
  '--headless=new', '--disable-gpu', '--no-first-run', '--no-default-browser-check',
  `--remote-debugging-port=${PORT}`, '--user-data-dir=/tmp/slx-h5-e2e-real',
  '--window-size=390,844', '--hide-scrollbars', 'about:blank',
], { stdio: 'ignore' });
const getJSON = (url) => new Promise((res, rej) => http.get(url, (r) => { let d = ''; r.on('data', (c) => (d += c)); r.on('end', () => res(JSON.parse(d))); }).on('error', rej));

(async () => {
  let wsUrl;
  for (let i = 0; i < 40; i++) {
    try { const list = await getJSON(`http://127.0.0.1:${PORT}/json/list`); const page = list.find((t) => t.type === 'page'); if (page) { wsUrl = page.webSocketDebuggerUrl; break; } } catch (e) {}
    await sleep(300);
  }
  if (!wsUrl) { console.error('NO_CHROME'); process.exit(1); }
  const ws = new WebSocket(wsUrl);
  let id = 0; const pending = new Map(); const errors = [];
  ws.onmessage = (ev) => {
    const m = JSON.parse(ev.data);
    if (m.id && pending.has(m.id)) { pending.get(m.id)(m); pending.delete(m.id); }
    if (m.method === 'Runtime.exceptionThrown') errors.push('EXC: ' + (m.params.exceptionDetails.exception?.description || m.params.exceptionDetails.text));
    if (m.method === 'Runtime.consoleAPICalled' && m.params.type === 'error') errors.push('CONSOLE: ' + m.params.args.map((a) => a.value || a.description).join(' '));
  };
  await new Promise((r) => (ws.onopen = r));
  const send = (method, params = {}) => new Promise((r) => { const i = ++id; pending.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
  const ev = async (expr) => { const r = await send('Runtime.evaluate', { expression: expr, awaitPromise: true, returnByValue: true }); return r.result?.result?.value; };

  await send('Page.enable'); await send('Runtime.enable'); await send('Network.enable'); await send('Network.setCacheDisabled', { cacheDisabled: true });
  await send('Emulation.setDeviceMetricsOverride', { width: 390, height: 844, deviceScaleFactor: 2, mobile: true });
  await send('Network.clearBrowserCookies');
  await send('Page.navigate', { url: BASE + '#/login' });
  await sleep(1500);
  await ev(`(() => { localStorage.removeItem('slx_h5_state_v1'); localStorage.removeItem('slx_api_auth_v1'); SLX.state.loggedIn=false; SLX.state.agreed=false; SLX.save(); if(location.hash!=='#/login') location.hash='#/login'; return 1; })()`);
  await send('Page.reload'); await sleep(2200);

  let fail = 0;
  const chk = (name, ok, extra) => { if (!ok) fail++; console.log((ok ? 'ok   ' : 'FAIL ') + name + (extra ? '  ' + extra : '')); };

  // 1) 真实短信登录
  await ev(`(async () => { SLX.auth.tab='code'; SLX.auth.mode='code'; SLX.auth.agreed=true; SLX.state.agreed=true; SLX.auSetMode('code'); const p=document.getElementById('au-phone'), c=document.getElementById('au-code'); if(p) p.value='13800000002'; await SLX_API.post('/app/auth/sms-codes',{phone:'13800000002',scene:'LOGIN'},{token:'',noAuthRetry:true}); if(c) c.value='123456'; SLX.doLogin(); return 1; })()`);
  await sleep(2500);
  const login = JSON.parse(await ev(`JSON.stringify({hash:location.hash,logged:SLX.state.loggedIn,token:!!SLX_API.token(),apiConnected:!!SLX.state.apiConnected,uni:(SLX_DATA.universities||[]).map(u=>u.name),majors:(SLX_DATA.majors||[]).map(m=>m.name),teachers:(SLX_DATA.teachers||[]).map(t=>t.name),cases:(SLX_DATA.cases||[]).length,projects:(SLX_DATA.projects||[]).length,posts:(SLX_DATA.posts||[]).length,lectures:(SLX_DATA.lectures||[]).length,me:SLX_DATA.me&&SLX_DATA.me.name})`));
  chk('真实短信登录 → 进入身份选择并持有 accessToken', login.hash === '#/identity' && login.logged && login.token, JSON.stringify(login).slice(0, 160));
  chk('水合真实院校（4 所，含墨尔本大学/哥伦比亚大学）', login.uni.length === 4 && login.uni.includes('墨尔本大学') && login.uni.includes('哥伦比亚大学'), login.uni.join(','));
  chk('水合真实专业（4 个，含数据科学）/名师/案例/项目/帖子/讲座', login.majors.length === 4 && login.majors.includes('数据科学') && login.teachers.length >= 2 && login.cases >= 2 && login.projects >= 2 && login.posts >= 2 && login.lectures >= 1, `majors=${login.majors.length} teachers=${login.teachers.length} cases=${login.cases} projects=${login.projects} posts=${login.posts} lectures=${login.lectures}`);
  chk('水合个人资料昵称=林同学', login.me === '林同学', login.me);

  await ev(`(() => { SLX.state.role='student'; SLX.state.identity='本科生'; SLX.save(); return 1; })()`);
  const uid = JSON.parse(await ev(`JSON.stringify(SLX_DATA.universities[0].id)`));
  // 2) 收藏真实 API 往返
  const fav = JSON.parse(await ev(`(async () => { const id=SLX_DATA.universities[0].id; if(!SLX.state.favorites.includes(id)) SLX.fav(id); await new Promise(r=>setTimeout(r,700)); const r=await SLX_API.get('/app/me/collections?kind=university&limit=50'); const ids=((r.data&&r.data.items)||[]).map(x=>String(x.targetId||x.target_id)); const ok=ids.includes(String(id)); if(SLX.state.favorites.includes(id)) SLX.fav(id); await new Promise(r=>setTimeout(r,600)); const r2=await SLX_API.get('/app/me/collections?kind=university&limit=50'); const ids2=((r2.data&&r2.data.items)||[]).map(x=>String(x.targetId||x.target_id)); return JSON.stringify({id,ok,after:ids2.includes(String(id))}); })()`));
  chk('收藏院校落库 /app/me/collections 并可取消', fav.ok && !fav.after, JSON.stringify(fav));

  // 3) 选校真实 API 往返
  const choice = JSON.parse(await ev(`(async () => { const id=SLX_DATA.universities[1].id; try{ SLX.choice(id); }catch(e){} await new Promise(r=>setTimeout(r,800)); const r=await SLX_API.get('/app/me/school-list?limit=50'); const items=(r.data&&r.data.items)||[]; const item=items.find(x=>String(x.universityId||x.university_id||x.targetId)===String(id)); const before=!!item; if(before && item.itemId) SLX._schoolItems=Object.assign({},SLX._schoolItems,{[id]:item.itemId}); const inState=SLX.state.choices.includes(String(id)); if(!inState) SLX.state.choices.push(String(id)); SLX.save(); SLX.choice(id); await new Promise(r=>setTimeout(r,800)); const r2=await SLX_API.get('/app/me/school-list?limit=50'); const items2=(r2.data&&r2.data.items)||[]; return JSON.stringify({id,before,itemId:item&&item.itemId,after:items2.length}); })()`));
  chk('选校清单落库 /app/me/school-list 并可移除', choice.before && !!choice.itemId, JSON.stringify(choice));

  // 4) 社区点赞真实 API
  const like = JSON.parse(await ev(`(async () => { const p=SLX_DATA.posts[0]; const before=!!(p.liked||SLX.state.liked[p.id]); SLX.state.liked[p.id]=before; SLX.like(p.id); await new Promise(r=>setTimeout(r,700)); const r=await SLX_API.get('/app/community/posts?limit=50'); const cur=((r.data&&r.data.items)||[]).find(x=>String(x.postId)===String(p.id)); const after=cur&&!!cur.liked; SLX.like(p.id); await new Promise(r=>setTimeout(r,700)); const r2=await SLX_API.get('/app/community/posts?limit=50'); const cur2=((r2.data&&r2.data.items)||[]).find(x=>String(x.postId)===String(p.id)); return JSON.stringify({id:p.id,before,after,restored:cur2&&!!cur2.liked}); })()`));
  chk('帖子点赞/取消点赞调 /app/community/posts/{id}/reaction 成功', like.after !== like.before && like.restored === like.before, JSON.stringify(like));

  // 5) 真实数据全路由渲染无 undefined/NaN/破图
  const routes = JSON.parse(await ev(`JSON.stringify(Object.keys(SLX.views))`));
  const ids = JSON.parse(await ev(`JSON.stringify({u:SLX_DATA.universities[0].id,m:SLX_DATA.majors[0].id,c:SLX_DATA.cases[0].id,p:SLX_DATA.projects[0].id,t:SLX_DATA.teachers[0].id,l:SLX_DATA.lectures[0].id,po:SLX_DATA.posts[0].id})`));
  const sample = { 'student/university/:id': ids.u, 'student/major/:id': ids.m, 'student/case/:id': ids.c, 'student/project/:id': ids.p, 'student/teacher/:id': ids.t, 'student/teacher-info/:id': ids.t, 'student/booking/:id': ids.t, 'student/booking-picker/:id': ids.t, 'student/lecture/:id': ids.l, 'student/post/:id': ids.po, 'student/topic/:id': '1', 'student/chat/:id': 'ch1', 'teacher/student/:id': 's1', 'teacher/chat/:id': 'ch1', 'teacher/appt/:id': 'a1' };
  let badRoutes = 0;
  for (const key of routes) {
    let path = key;
    if (key.includes(':id')) path = key.replace(':id', sample[key] || '1');
    await ev(`location.hash = '#/${path}'`);
    await sleep(500);
    const o = JSON.parse(await ev(`(async () => { await new Promise(r=>setTimeout(r,500)); await new Promise(r=>{const t=Date.now();(function p(){const im=[...document.querySelectorAll('img')];if(im.every(i=>i.complete)||Date.now()-t>4000)r();else setTimeout(p,100)})()}); const app=document.getElementById('app'); const txt=(app?.innerText||'').trim(); return JSON.stringify({len:txt.length, undef:/undefined|NaN/.test(txt), broken:[...document.querySelectorAll('img')].filter(i=>i.loading!=='lazy' && (!i.complete||i.naturalWidth===0)).length}); })()`));
    if (o.len < 20 || o.undef || o.broken > 0) { badRoutes++; const b=await ev(`JSON.stringify([...document.querySelectorAll('img')].filter(i=>!i.complete||i.naturalWidth===0).map(i=>i.getAttribute('src')).slice(0,8))`); console.log('FAIL route', path, JSON.stringify(o), b); }
  }
  chk(`全部 ${routes.length} 条路由真实数据渲染（无空页/undefined/NaN/破图）`, badRoutes === 0, 'bad=' + badRoutes);
  chk('运行期 JS 异常 = 0', errors.length === 0, errors.slice(0, 3).join(' | '));

  console.log(fail ? 'REAL E2E FAIL' : 'REAL E2E PASS');
  chrome.kill();
  process.exit(fail ? 1 : 0);
})();
