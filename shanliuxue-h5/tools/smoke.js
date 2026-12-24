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
  /* ===== 老师端（v3）：身份分流 / 4 Tab / 未认证引导 / 认证流程 / 预览开关 / 我的学生 Mock ===== */
  console.log('--- teacher (v3) ---');
  const tcLogs = [];
  const chk = (name, ok, extra) => { if (!ok) fail++; tcLogs.push((ok ? 'ok   ' : 'FAIL ') + name + (extra ? '  ' + extra : '')); };
  const wst = (ms) => new Promise((r) => setTimeout(r, ms));

  // 1) 身份分流：5 类学生身份 → student/home；教育从业者(index 5) → teacher/home
  const idRoutes = JSON.parse(await evalJS(`(() => { SLX.state.loggedIn=true; SLX.state.agreed=true; SLX.state.role='student'; SLX.save(); const r=[]; for (let i=0;i<6;i++){ SLX.auPickIdentity(i); SLX.auEnterIdentity(); r.push(location.hash); } return JSON.stringify(r); })()`));
  chk('身份分流：高中生/大学生/留学生/在职人员/其他 → student/home', idRoutes.slice(0, 5).every((h) => h === '#/student/home'), idRoutes.slice(0, 5).join(','));
  chk('身份分流：教育从业者 → teacher/home', idRoutes[5] === '#/teacher/home', idRoutes[5]);

  // 2) 未认证态：4 Tab + 引导页（7-1-1）/ 敬请期待
  await evalJS(`(() => { SLX.state.role='teacher'; SLX.state.teacherVerified=false; SLX.state.identityCategory='教育从业者'; SLX.save(); SLX.tmp.tcFeedTab='发现'; location.hash='#/teacher/home'; return 1; })()`);
  await wst(900);
  const g1 = JSON.parse(await evalJS(`JSON.stringify({ tabs:[...document.querySelectorAll('.tabbar .tab span')].map(x=>x.textContent.trim()), active:[...document.querySelectorAll('.tabbar .tab.on span')].map(x=>x.textContent.trim()), broken:[...document.querySelectorAll('img')].filter(i=>!i.complete||i.naturalWidth===0).length, txt:document.getElementById('app').innerText })`));
  chk('老师端底部 4 Tab = 圈子/AI小闪/我的学生/我的', g1.tabs.join('/') === '圈子/AI小闪/我的学生/我的', g1.tabs.join('/'));
  chk('未认证·圈子(teacher/home) = 7-1-1 引导页（文案 + 去认证）', /您还为进行认证/.test(g1.txt) && /去认证/.test(g1.txt) && g1.active.join() === '圈子', 'active=' + g1.active.join());
  chk('未认证·圈子无破图', g1.broken === 0, 'broken=' + g1.broken);

  await evalJS(`location.hash='#/teacher/ai'`); await wst(800);
  const g2 = await evalJS(`document.getElementById('app').innerText`);
  chk('未认证·AI小闪 = 「敬请期待」引导（7-1-1 未提交资料-2）', /敬请期待/.test(g2) && !/AI小闪问问/.test(g2));
  await evalJS(`location.hash='#/teacher/students'`); await wst(800);
  const g3 = await evalJS(`document.getElementById('app').innerText`);
  chk('未认证·我的学生 = 引导页（不泄露预约数据）', /您还为进行认证/.test(g3) && !/林小满/.test(g3));

  // 3) 认证流程：7-1-2 基本资料 → 7-1-3 实名认证 → 活体认证 → 提交成功 → 已认证
  await evalJS(`location.hash='#/teacher/home'`); await wst(700);
  const cflow = [];
  cflow.push(await evalJS(`(() => { SLX.tcOpenCert('cert'); return (document.querySelector('#tc-layer .tc-nav-title')||{}).textContent||''; })()`));
  cflow.push(await evalJS(`(() => { SLX.tcNextBasic('cert'); return (document.querySelector('#tc-layer .tc-nav-title')||{}).textContent||''; })()`));
  cflow.push(await evalJS(`(() => { SLX.tcSubmitCert(); return (document.querySelector('#tc-layer .tc-nav-title')||{}).textContent||''; })()`));
  await evalJS(`SLX.tcStartLiveness()`);
  await wst(2400);
  const live = JSON.parse(await evalJS(`JSON.stringify({ done:(document.querySelector('#tc-layer .tc-done-title')||{}).textContent||'', verified: SLX.state.teacherVerified, stored: JSON.parse(localStorage.getItem('slx_h5_state_v1')).teacherVerified })`));
  chk('认证流程：基本资料 → 实名认证 → 活体认证', cflow.join(' → ') === '基本资料 → 实名认证 → 活体认证', cflow.join(' → '));
  chk('活体检测通过 → 提交成功页 + teacherVerified=true 已落盘', live.done === '提交成功' && live.verified === true && live.stored === true, JSON.stringify(live));
  await evalJS(`SLX.tcDoneCert()`); await wst(900);
  const afterCert = JSON.parse(await evalJS(`JSON.stringify({ feed: !!document.querySelector('.tc-feed'), txt: document.getElementById('app').innerText.slice(0, 24) })`));
  chk('认证后自动进入已认证圈子 feed（7-2-1）', afterCert.feed === true, afterCert.txt.replace(/\n/g, ' '));

  // 4) 已认证：AI 小闪（7-3-1）/ 我的（预览开关）
  await evalJS(`location.hash='#/teacher/ai'`); await wst(900);
  const aiV = JSON.parse(await evalJS(`JSON.stringify({ t: document.getElementById('app').innerText, broken:[...document.querySelectorAll('img')].filter(i=>!i.complete||i.naturalWidth===0).length })`));
  chk('已认证·AI小闪（7-3-1）渲染正常且无破图', /AI小闪问问/.test(aiV.t) && aiV.broken === 0, 'broken=' + aiV.broken);

  await evalJS(`location.hash='#/teacher/me'`); await wst(900);
  const meV = JSON.parse(await evalJS(`JSON.stringify({ sw: !!document.querySelector('.tc-preview'), opts: [...document.querySelectorAll('.tc-preview-opt')].map(x=>x.textContent.trim()+(x.classList.contains('on')?'*':'')) })`));
  chk('我的页含「预览身份」演示开关，当前=已认证', meV.sw && meV.opts.join('/') === '未认证引导/已认证*', meV.opts.join('/'));
  await evalJS(`SLX.tcSetVerified(false)`); await wst(500);
  const meV2 = JSON.parse(await evalJS(`JSON.stringify({ on:[...document.querySelectorAll('.tc-preview-opt.on')].map(x=>x.textContent.trim()), v: SLX.state.teacherVerified })`));
  chk('演示开关切到「未认证引导」立即生效', meV2.v === false && meV2.on.join() === '未认证引导');
  await evalJS(`SLX.tcSetVerified(true)`); await wst(500);

  // 5) 我的学生 Mock：列表/筛选/详情/接受/联系/完成/拒绝(含校验与原因)/重开/持久化/重置
  await evalJS(`if (SLX.tcResetAppts) SLX.tcResetAppts(); if (location.hash !== '#/teacher/students') location.hash='#/teacher/students';`); await wst(900);
  const s0 = JSON.parse(await evalJS(`JSON.stringify({ n: (SLX.state.tcAppts||[]).length, cards: document.querySelectorAll('.ts-card').length, chips: [...document.querySelectorAll('.ts-chip')].map(x=>x.textContent.replace(/\\s+/g,' ').trim()), txt: document.getElementById('app').innerText })`));
  chk('我的学生·默认待处理：种子 7 条 + 3 张卡片 + 4 个筛选 chips', s0.n === 7 && s0.cards === 3 && s0.chips.length === 4 && /待处理/.test(s0.txt), 'cards=' + s0.cards + ' chips=' + s0.chips.join('|'));
  chk('待处理卡片含剩余响应小时（21/20/10 小时）', /剩余 21 小时/.test(s0.txt) && /剩余 20 小时/.test(s0.txt) && /剩余 10 小时/.test(s0.txt));
  await evalJS(`SLX.tcStuFilter('accepted')`); await wst(600);
  const s1 = JSON.parse(await evalJS(`JSON.stringify({ cards: document.querySelectorAll('.ts-card').length, txt: document.getElementById('app').innerText })`));
  chk('筛选·已接受：2 张（顾晨 / 陈一诺）', s1.cards === 2 && /顾晨/.test(s1.txt) && /陈一诺/.test(s1.txt) && !/林小满/.test(s1.txt), 'cards=' + s1.cards);
  await evalJS(`SLX.tcStuFilter('completed')`); await wst(500);
  const s1b = JSON.parse(await evalJS(`JSON.stringify({ cards: document.querySelectorAll('.ts-card').length, txt: document.getElementById('app').innerText })`));
  chk('筛选·已完成：1 张（王梓涵）', s1b.cards === 1 && /王梓涵/.test(s1b.txt));
  await evalJS(`SLX.tcStuFilter('rejected')`); await wst(500);
  const s2 = JSON.parse(await evalJS(`JSON.stringify({ cards: document.querySelectorAll('.ts-card').length, txt: document.getElementById('app').innerText })`));
  chk('筛选·已拒绝：1 张（赵思远）+ 拒绝原因', s2.cards === 1 && /赵思远/.test(s2.txt) && /拒绝原因/.test(s2.txt));

  await evalJS(`SLX.go('teacher/appt/a1')`); await wst(900);
  const d0 = JSON.parse(await evalJS(`JSON.stringify({ txt: document.getElementById('app').innerText, broken: [...document.querySelectorAll('img')].filter(i=>!i.complete||i.naturalWidth===0).length })`));
  chk('预约详情(a1)：12 项预约表单 + 24h 提示 + 拒绝/接受预约', ['林小满','浙江大学','大三','雅思 7.0','均分 88','3.8 / 4.0','美国','硕士','范德堡大学','计算机科学','30 万人民币/年','2027 年秋季入学','24 小时','接受预约','拒绝'].every((k) => d0.txt.includes(k)) && d0.broken === 0, 'len=' + d0.txt.length);

  await evalJS(`SLX.tcAccept('a1')`); await wst(700);
  const ac = JSON.parse(await evalJS(`JSON.stringify({ st: SLX.state.tcAppts.find(a=>a.id==='a1'), stored: (JSON.parse(localStorage.getItem('slx_h5_state_v1')).tcAppts.find(a=>a.id==='a1')||{}).status, txt: document.getElementById('app').innerText })`));
  chk('接受预约：a1 → accepted + respondedAt + localStorage 落盘 + 详情切已接受态', ac.st.status === 'accepted' && !!ac.st.respondedAt && ac.stored === 'accepted' && /标记完成/.test(ac.txt) && /联系学生/.test(ac.txt), ac.st.respondedAt);

  await evalJS(`SLX.tcContact('a1')`); await wst(400);
  const cs = JSON.parse(await evalJS(`JSON.stringify({ sheet: !!document.getElementById('ts-contact-mask'), txt: (document.getElementById('ts-contact-mask')||{}).innerText||'' })`));
  chk('联系入口：弹出联系学生 sheet（发私信 / 拨打电话）', cs.sheet && /发私信/.test(cs.txt) && /拨打电话/.test(cs.txt));
  await evalJS(`SLX.tcCloseContact()`); await wst(250);

  await evalJS(`SLX.go('teacher/appt/a4')`); await wst(800);
  await evalJS(`SLX.tcComplete('a4')`); await wst(600);
  const cp = JSON.parse(await evalJS(`JSON.stringify({ st: SLX.state.tcAppts.find(a=>a.id==='a4'), txt: document.getElementById('app').innerText })`));
  chk('标记完成：a4 → completed + completedAt + 详情显示已完成', cp.st.status === 'completed' && !!cp.st.completedAt && /已完成/.test(cp.txt), cp.st.completedAt);

  await evalJS(`SLX.go('teacher/appt/a2')`); await wst(800);
  await evalJS(`SLX.tcOpenReject('a2')`); await wst(400);
  const rj0 = JSON.parse(await evalJS(`JSON.stringify({ mask: !!document.getElementById('ts-reject-mask'), chips: document.querySelectorAll('#ts-reject-mask .ts-reason-chip').length })`));
  chk('拒绝原因弹层：4 个常见原因 chips + 补充说明', rj0.mask && rj0.chips === 4, 'chips=' + rj0.chips);
  await evalJS(`SLX.tcConfirmReject()`); await wst(400);
  const rj1 = JSON.parse(await evalJS(`JSON.stringify({ still: !!document.getElementById('ts-reject-mask'), st: (SLX.state.tcAppts.find(a=>a.id==='a2')||{}).status })`));
  chk('拒绝校验：未选原因且未填写时不提交', rj1.still === true && rj1.st === 'pending');
  await evalJS(`SLX.tcRejectPick('mismatch'); SLX.tcConfirmReject();`); await wst(600);
  const rj2 = JSON.parse(await evalJS(`JSON.stringify({ closed: !document.getElementById('ts-reject-mask'), st: SLX.state.tcAppts.find(a=>a.id==='a2'), txt: document.getElementById('app').innerText })`));
  chk('拒绝（含原因）：a2 → rejected + rejectReason + 详情显示已拒绝与原因', rj2.closed && rj2.st.status === 'rejected' && (rj2.st.rejectReason || '').length > 6 && /已拒绝该预约/.test(rj2.txt) && rj2.txt.includes(rj2.st.rejectReason), rj2.st.rejectReason);

  await evalJS(`SLX.tcReopen('a7')`); await wst(500);
  const ro = JSON.parse(await evalJS(`JSON.stringify(SLX.state.tcAppts.find(a=>a.id==='a7'))`));
  chk('重新处理：a7 已拒绝 → pending 且清空原因', ro.status === 'pending' && !ro.rejectReason);

  await evalJS(`location.hash='#/teacher/students'`); await wst(500);
  await send('Page.reload'); await wst(1800);
  const rl = JSON.parse(await evalJS(`JSON.stringify({ s: SLX.state.tcAppts ? SLX.state.tcAppts.map(a=>a.id+':'+a.status) : [], txt: document.getElementById('app').innerText.slice(0, 20) })`));
  chk('localStorage 持久化：reload 后状态保持（a1 accepted / a2 rejected / a4 completed）', rl.s.includes('a1:accepted') && rl.s.includes('a2:rejected') && rl.s.includes('a4:completed'), rl.s.join(','));
  await evalJS(`if (SLX.tcResetAppts) SLX.tcResetAppts()`); await wst(500);
  const rs = JSON.parse(await evalJS(`JSON.stringify(SLX.state.tcAppts.map(a=>a.status))`));
  chk('重置演示数据：恢复 3 待处理 / 2 已接受 / 1 已完成 / 1 已拒绝', rs.filter((x) => x === 'pending').length === 3 && rs.filter((x) => x === 'accepted').length === 2 && rs.filter((x) => x === 'completed').length === 1 && rs.filter((x) => x === 'rejected').length === 1, rs.join(','));
  tcLogs.forEach((l) => console.log(l + (l.startsWith('FAIL') ? '  <<< FAIL' : '')));

  // 恢复学生端状态，供后续截图
  await evalJS(`(() => { SLX.state.role='student'; SLX.state.teacherVerified=false; SLX.tmp.tcFeedTab='发现'; SLX.save(); return 1; })()`);

  // 截图首页
  await evalJS(`location.hash = '#/student/home'`); await sleep(400);
  const shot = await send('Page.captureScreenshot', { format: 'png' });
  if (shot.result?.data) require('fs').writeFileSync(process.argv[3] || '/tmp/slx-h5-home.png', Buffer.from(shot.result.data, 'base64'));
  console.log('JS errors:', errors.length); errors.slice(0, 20).forEach(e => console.log('  ' + e));
  console.log(fail === 0 && errors.length === 0 ? 'SMOKE PASS' : 'SMOKE FAIL');
  ws.close(); chrome.kill(); process.exit(fail === 0 && errors.length === 0 ? 0 : 2);
})();