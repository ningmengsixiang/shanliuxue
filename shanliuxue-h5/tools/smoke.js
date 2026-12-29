// CDP 冒烟测试：遍历全部路由，收集 JS 异常与空渲染，并截图首页
const { spawn } = require('child_process');
const http = require('http');

const CHROME = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const BASE = process.argv[2] || 'http://127.0.0.1:5199/index.html?mock=1';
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

  const sample = { ':id': { 'student/university/:id': 'u1', 'student/major/:id': 'm1', 'student/case/:id': 'c1', 'student/project/:id': 'p1', 'student/teacher/:id': 't1', 'student/teacher-info/:id': 't1', 'student/booking/:id': 't1', 'student/booking-picker/:id': 't1', 'student/lecture/:id': 'l1', 'student/post/:id': 'po1', 'student/topic/:id': 't1', 'student/chat/:id': 'ch1', 'teacher/student/:id': 's1', 'teacher/chat/:id': 'ch1', 'teacher/appt/:id': 'a1' } };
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

/* ===== DEMO READY：全站关键交互链路（登录 / 首页 / 探索 / 圈子 / 我的与AI / 翻译） ===== */
  console.log('--- demo ready flows ---');
  const demoLogs = [];
  const dchk = (name, ok, extra) => { if (!ok) fail++; demoLogs.push((ok ? 'ok   ' : 'FAIL ') + name + (extra ? '  ' + extra : '')); };

  // A) 登录：未勾协议拦截 → 验证码 123456 + 勾协议 → 身份选择
  await evalJS(`(() => { try { localStorage.removeItem(SLX.STATE_KEY); } catch (e) {} return 1; })()`);
  await send('Page.reload'); await wst(1700);
  await evalJS(`(() => { SLX.state.loggedIn=false; SLX.state.agreed=false; SLX.auth.agreed=false; if (location.hash !== '#/login') location.hash='#/login'; SLX.auth.tab='code'; SLX.auSetMode('code'); return 1; })()`);
  await wst(700);
  await evalJS(`(() => { const p=document.getElementById('au-phone'), c=document.getElementById('au-code'); if(p) p.value='13800001234'; if(c) c.value='123456'; SLX.doLogin(); return 1; })()`);
  await wst(800);
  const lg1 = JSON.parse(await evalJS(`JSON.stringify({ hash: location.hash, logged: SLX.state.loggedIn })`));
  dchk('登录：未勾协议点登录被拦截（留在登录页且未登录）', lg1.logged === false && lg1.hash === '#/login', lg1.hash);
  await evalJS(`(() => { SLX.auth.agreed = true; SLX.state.agreed = true; const p=document.getElementById('au-phone'), c=document.getElementById('au-code'); if(p) p.value='13800000002'; if(c) c.value='123456'; SLX.doLogin(); return 1; })()`);
  await wst(1200);
  const lg2 = JSON.parse(await evalJS(`JSON.stringify({ hash: location.hash, logged: SLX.state.loggedIn, phone: SLX.state.loginPhone })`));
  dchk('登录：验证码 123456 + 勾协议 → 进入身份选择（落盘手机号）', lg2.logged === true && lg2.hash === '#/identity' && lg2.phone === '13800000002', JSON.stringify(lg2));

  // 进入学生端
  await evalJS(`(() => { SLX.state.loggedIn=true; SLX.state.agreed=true; SLX.state.role='student'; SLX.state.teacherVerified=false; SLX.save(); SLX.go('student/home'); return 1; })()`);
  await wst(900);

  // B) 首页：胶囊打字机 + 学分转化评估弹层
  const hm = JSON.parse(await evalJS(`JSON.stringify({ gif: !!document.querySelector('.h2-gif'), spans: document.querySelectorAll('.h2-typed span').length, txt: document.getElementById('app').innerText })`));
  dchk('首页：小闪 GIF + 胶囊逐字打字（10 字）+ 完整文案', hm.gif && hm.spans === 10 && hm.txt.includes('10w+留学生都在用'), 'spans=' + hm.spans);
  await evalJS(`SLX.creditOpen()`); await wst(500);
  const cr = JSON.parse(await evalJS(`JSON.stringify({ box: !!document.getElementById('cr-box'), txt: (document.getElementById('cr-box')||{}).innerText||'' })`));
  dchk('首页：学分转化评估弹层可打开（选目标院校/勾课程/评估可转学分）', cr.box && /学分转化评估/.test(cr.txt) && /评估可转学分/.test(cr.txt), 'len=' + cr.txt.length);
  await evalJS(`SLX.closeModal()`); await wst(200);

  // C) 院校库：搜索过滤 / 国家筛选 / 空态 + 清空
  await evalJS(`SLX.go('student/college')`); await wst(900);
  const c0 = await evalJS(`document.querySelectorAll('.ex-unirow').length`);
  await evalJS(`(() => { const el=document.getElementById('ex-college-q'); if(el) el.value='哈佛'; SLX.exCollegeSearch('哈佛'); return 1; })()`); await wst(600);
  const c1 = JSON.parse(await evalJS(`JSON.stringify({ n: document.querySelectorAll('.ex-unirow').length, txt: document.getElementById('app').innerText })`));
  dchk('院校库：搜索「哈佛」过滤生效', c1.n >= 1 && c1.n < c0 && /哈佛/.test(c1.txt), c0 + ' → ' + c1.n);
  await evalJS(`SLX.exCollegeSearch(''); SLX.exCollegeCountry('英国'); 1`); await wst(600);
  const c2 = JSON.parse(await evalJS(`JSON.stringify({ n: document.querySelectorAll('.ex-unirow').length, txt: document.getElementById('app').innerText })`));
  dchk('院校库：国家筛选「英国」生效', c2.n >= 1 && c2.n < c0 && /牛津/.test(c2.txt) && !/哈佛/.test(c2.txt), '英国 ' + c2.n + ' 所');
  await evalJS(`SLX.exCollegeSearch('不存在的学校xyz'); 1`); await wst(500);
  const c3 = JSON.parse(await evalJS(`JSON.stringify({ n: document.querySelectorAll('.ex-unirow').length, txt: document.getElementById('app').innerText })`));
  dchk('院校库：无结果空态 + 一键清空', c3.n === 0 && /清空全部筛选/.test(c3.txt), 'n=' + c3.n);
  await evalJS(`SLX.exCollegeSearch(''); SLX.exCollegeCountry('全部'); 1`); await wst(500);

  // D) 院校详情：加对比（2 所自动弹对比表）/ 录取率测算 / 收藏 + 选校
  await evalJS(`SLX.go('student/university/u1')`); await wst(800);
  await evalJS(`SLX.exCompareToggle('u1')`); await wst(300);
  await evalJS(`SLX.go('student/university/u2')`); await wst(800);
  await evalJS(`SLX.exCompareToggle('u2')`); await wst(900);
  const cmp = JSON.parse(await evalJS(`JSON.stringify({ list: (SLX.state.compareList||[]).slice(), modal: !!document.querySelector('.ex-modal'), txt: document.getElementById('app').innerText })`));
  dchk('院校对比：加入 2 所自动弹出对比表', cmp.list.length === 2 && cmp.modal && /对比/.test(cmp.txt), 'list=' + cmp.list.join(','));
  await evalJS(`SLX.exCompareClear()`); await wst(400);
  await evalJS(`SLX.go('student/university/u1')`); await wst(700);
  await evalJS(`SLX.exEstimateOpen('u1')`); await wst(500);
  const est = JSON.parse(await evalJS(`(() => { const m=document.getElementById('ex-est-major'), b=document.getElementById('ex-est-run'); const ok=!!(m&&b); if(m) m.value=m.options[m.options.length>1?1:0].value; if(b) b.click(); return JSON.stringify({ ok, after: document.getElementById('app').innerText }); })()`));
  await wst(500);
  const est2 = await evalJS(`document.body.innerText`);
  dchk('院校详情：录取率测算 → 概率环 + 档位 + 建议', est.ok && /预估录取概率/.test(est2) && /院校/.test(est2), 'len=' + est2.length);
  await evalJS(`SLX.closeModal()`); await wst(200);

  // E) 排名：三大榜单入口 + 榜单切换过滤
  await evalJS(`SLX.go('student/rankings')`); await wst(800);
  const rk0 = JSON.parse(await evalJS(`JSON.stringify({ cards: document.querySelectorAll('.ex-rankcard').length, txt: document.getElementById('app').innerText })`));
  dchk('排名大全：QS/THE/US News 三大榜单入口', rk0.cards === 3 && /QS/.test(rk0.txt) && /排名/.test(rk0.txt), 'cards=' + rk0.cards);
  await evalJS(`SLX.exRankBoard('the')`); await wst(800);
  const rk1 = JSON.parse(await evalJS(`JSON.stringify({ hash: location.hash, rows: document.querySelectorAll('.ex-rankrow').length, txt: document.getElementById('app').innerText.slice(0,80) })`));
  dchk('榜单详情：THE 榜渲染（含排名行）', rk1.hash === '#/student/ranking/the' && rk1.rows >= 5 && /排名|大学/.test(rk1.txt), 'rows=' + rk1.rows);
  await evalJS(`SLX.exRankScopePick('美国')`); await wst(500);
  const rk2 = await evalJS(`document.querySelectorAll('.ex-rankrow').length`);
  dchk('榜单详情：范围切换「美国」过滤生效', rk2 >= 1 && rk2 < rk1.rows, rk1.rows + ' → ' + rk2);

  // F) 专业库：跨学科门类全局搜索
  await evalJS(`SLX.go('student/majors')`); await wst(800);
  await evalJS(`(() => { const el=document.getElementById('ex-major-q') || document.querySelector('.ex-search input'); if(el) el.value='金融'; SLX.exMajorSearch('金融'); return 1; })()`); await wst(500);
  const mj = JSON.parse(await evalJS(`JSON.stringify({ txt: document.getElementById('app').innerText, n: document.querySelectorAll('#ex-major-right .ex-major-row[data-major]').length })`));
  dchk('专业库：全局搜索「金融」跨门类命中', /金融/.test(mj.txt) && mj.n >= 1, 'n=' + mj.n);
  await evalJS(`SLX.exMajorSearch(''); 1`); await wst(300);

  // G) 招生项目：报名 → 二次确认 → 生成订单 → 我的订单可见
  await evalJS(`SLX.go('student/project/p1')`); await wst(800);
  await evalJS(`SLX.exPjSignup('p1')`); await wst(500);
  const cf = await evalJS(`!!document.querySelector('.slx-confirm')`);
  await evalJS(`(() => { const b=document.querySelector('.slx-confirm .slx-c-ok'); if(b) b.click(); return 1; })()`); await wst(800);
  const pj = JSON.parse(await evalJS(`JSON.stringify({ ext: (SLX.state.extOrders||[]).length, inOrders: (window.SLX.state && window.SLX.data && window.SLX.data.orders) ? window.SLX.data.orders.some(o=>o.pid==='p1') : null, no: (SLX.state.extOrders[0]||{}).id || '' })`));
  dchk('项目报名：二次确认 → 生成待支付订单并同步到我的订单', cf === true && pj.ext >= 1 && /^SLX/.test(pj.no), JSON.stringify(pj));
  await evalJS(`SLX.go('student/orders')`); await wst(800);
  const od = JSON.parse(await evalJS(`JSON.stringify({ txt: document.getElementById('app').innerText, n: document.querySelectorAll('.mc-order, .so-order-card, .order-card').length })`));
  dchk('我的订单：项目订单立即可见（含订单号）', od.txt.includes(pj.no) && /待支付/.test(od.txt), 'no=' + pj.no);

  // H) 名师预约：必填校验 + 填单提交 → 成功页 + bookingList 落盘
  await evalJS(`(() => { SLX.state.bookingList = []; SLX.state.bookingDraft = { identity:'我是学生', slot:'', grade:'', countries:[], schools:[], degree:'', major:'', lang:'', acad:'', score:'', budget:'' }; SLX.save(); SLX.go('student/booking/t1'); return 1; })()`); await wst(900);
  await evalJS(`SLX.exBookingSubmit()`); await wst(500);
  const bk0 = JSON.parse(await evalJS(`JSON.stringify({ list: (SLX.state.bookingList||[]).length, mask: !!document.querySelector('.slx-mask'), txt: document.getElementById('app').innerText })`));
  dchk('预约表单：未填必填项提交被拦截（不落库）', bk0.list === 0 && /预约/.test(bk0.txt), 'list=' + bk0.list);
  await evalJS(`(() => { SLX.state.bookingDraft = { identity:'我是学生', slot:'今晚 19:00-20:00', grade:'大三', countries:['美国'], schools:[], degree:'硕士', major:'计算机科学', lang:'雅思 7.0', acad:'', score:'GPA 3.7/4.0', budget:'30-50 万/年' }; SLX.save(); SLX.exBookingSubmit(); return 1; })()`); await wst(1400);
  const bk1 = JSON.parse(await evalJS(`JSON.stringify({ list: SLX.state.bookingList.length, booked: SLX.state.booked.indexOf('t1') >= 0, txt: document.getElementById('app').innerText })`));
  dchk('预约提交：成功页 + bookingList 落盘 + 名师标记已预约', bk1.list === 1 && bk1.booked === true && /预约提交成功/.test(bk1.txt), 'len=' + bk1.txt.length);

  // I) 录取率测试 quiz：选校 → 成绩 → 5 题 → 结果报告
  await evalJS(`(() => { SLX.qzRestart(); SLX.qz.schools=[{uid:'u1',name:'哈佛大学'}]; SLX.qz.degree='本科'; SLX.qz.lang='IELTS'; SLX.qz.langScore='7.0'; SLX.qz.major='计算机与工科'; SLX.qz.gpa='3.7/4.0'; SLX.go('student/quiz'); return 1; })()`); await wst(800);
  await evalJS(`SLX.qzStart()`); await wst(600);
  const qzStep1 = await evalJS(`SLX.qz.step`);
  await evalJS(`(() => { for (let i=0;i<5;i++){ SLX.qzPickOpt(i%4); SLX.qzNext(); } return 1; })()`); await wst(400);
  const qzStep2 = await evalJS(`SLX.qz.step`);
  await evalJS(`SLX.qzSkip()`); await wst(900);
  const qz = JSON.parse(await evalJS(`JSON.stringify({ hash: location.hash, step: SLX.qz.step, res: SLX.state.quizResult || null, txt: document.getElementById('app').innerText })`));
  dchk('录取率测试：选校成绩 → 5 题 → 测试中 → 结果报告', qzStep1 === 'quiz' && qzStep2 === 'testing' && qz.hash === '#/student/quiz-result' && qz.res && /录取/.test(qz.txt), JSON.stringify({ s1: qzStep1, s2: qzStep2, hash: qz.hash }));
  await evalJS(`SLX.qzAddChoices()`); await wst(400);
  const qzc = JSON.parse(await evalJS(`JSON.stringify((SLX.state.choices||[]).slice())`));
  dchk('结果报告：一键加入选校清单', Array.isArray(qzc) && qzc.length >= 1, 'choices=' + qzc.length);

  // J) 圈子社区：搜索 / 帖子详情评论 / 发帖
  await evalJS(`SLX.go('student/search')`); await wst(800);
  await evalJS(`(() => { const el=document.getElementById('so-search-input'); if (el) { el.value='雅思'; SLX.soInput(el); } return 1; })()`); await wst(600);
  const so1 = JSON.parse(await evalJS(`JSON.stringify({ txt: document.getElementById('app').innerText, n: document.querySelectorAll('#so-search-body .so-post, #so-search-body .so-card, #so-search-body .so-feed-item').length })`));
  dchk('圈子搜索：输入关键词实时出结果', /雅思|搜索/.test(so1.txt) && so1.txt.length > 60, 'len=' + so1.txt.length);
  await evalJS(`SLX.tmp.soQ=''; SLX.go('student/post/so1')`); await wst(800);
  await evalJS(`(() => { const el=document.getElementById('comment-input'); if (el) el.value='SMOKE 评论测试：真的太有用了'; SLX.sendComment('so1'); return 1; })()`); await wst(600);
  const so2 = JSON.parse(await evalJS(`JSON.stringify({ list: (SLX.state.postComments && SLX.state.postComments.so1 || []).length, txt: document.getElementById('app').innerText, stored: (JSON.parse(localStorage.getItem('slx_h5_state_v1')).postComments || {}) } )`));
  dchk('帖子详情：发表评论 → 落盘并在评论区显示', so2.list === 1 && /SMOKE 评论测试/.test(so2.txt) && !!so2.stored.so1, 'n=' + so2.list);
  await evalJS(`SLX.go('student/post-new')`); await wst(800);
  await evalJS(`(() => { SLX.onNewTitle('SMOKE 发帖测试'); SLX.onNewText('这是一条用于自动化验证的演示动态，发布后应出现在社区发现流。'); SLX.publishPost(document.getElementById('pn-submit')); return 1; })()`); await wst(1600);
  const so3 = JSON.parse(await evalJS(`JSON.stringify({ hash: location.hash, extra: (SLX.state.postsExtra||[]).length, title: ((SLX.state.postsExtra||[])[0]||{}).title || '', txt: document.getElementById('app').innerText })`));
  dchk('发布动态：校验通过 → 落盘 postsExtra → 回到社区', so3.hash === '#/student/community' && so3.extra >= 1 && so3.title === 'SMOKE 发帖测试', JSON.stringify({ hash: so3.hash, extra: so3.extra }));

  // K) 我的：签到 / 订单支付
  await evalJS(`SLX.go('student/me')`); await wst(800);
  const signTxt = await evalJS(`document.getElementById('app').innerText`);
  dchk('我的页：已登录昵称 + 签到/订单/收藏入口', /我的/.test(signTxt) && /签到|已签到/.test(signTxt) && /我的订单/.test(signTxt), 'len=' + signTxt.length);
  await evalJS(`SLX.go('student/orders')`); await wst(800);
  await evalJS(`(() => { const id=(SLX.state.extOrders[0]||{}).id; if(id) SLX.mcPayOrder(id); return 1; })()`); await wst(500);
  await evalJS(`(() => { const b=document.querySelector('.slx-confirm .slx-c-ok'); if(b) b.click(); return 1; })()`); await wst(1100);
  const pay = JSON.parse(await evalJS(`JSON.stringify({ id:(SLX.state.extOrders[0]||{}).id, st:(SLX.state.ordersState||{})[(SLX.state.extOrders[0]||{}).id] || null, txt: document.getElementById('app').innerText })`));
  dchk('订单支付：二次确认 → 订单变「已完成」', pay.st && pay.st.status === '已完成' && pay.st.paidAt && /已完成/.test(pay.txt), JSON.stringify(pay.st));

  // L) 课程咨询聊天：发送消息 → 自动回复
  await evalJS(`SLX.go('student/chat/ch1')`); await wst(800);
  await evalJS(`(() => { const el=document.getElementById('chat-input'); if (el) el.value='你好，想了解一下美国本科申请'; SLX.sendChat('ch1'); return 1; })()`); await wst(2000);
  const ch = JSON.parse(await evalJS(`JSON.stringify({ last: (SLX.state.chatLast||{}).ch1 || '', txt: document.getElementById('app').innerText, extra: JSON.stringify((SLX.state.chatExtra||{}).ch1 || []).length })`));
  dchk('聊天：发送消息 → 上屏并收到自动回复', /你好，想了解一下美国本科申请/.test(ch.txt) && !!ch.last && ch.last.indexOf('美国本科') < 0 && ch.last.length > 8, 'reply=' + (ch.last || '').slice(0, 20));
  await evalJS(`SLX.go('student/ai')`); await wst(800);
  await evalJS(`SLX.aiAsk('美国留学费用大概多少')`); await wst(1400);
  const ai = JSON.parse(await evalJS(`JSON.stringify({ n: (SLX.state.aiChat||[]).length, last: ((SLX.state.aiChat||[]).slice(-1)[0]||{}), txt: document.getElementById('app').innerText })`));
  dchk('AI 小闪问答：提问 → 关键词答复 + CTA', ai.n >= 2 && ai.last.from === 'ai' && (ai.last.text || '').length > 10, 'n=' + ai.n);

  // M) 翻译工具：输入 → 翻译结果 → 历史落盘
  await evalJS(`SLX.go('student/translate')`); await wst(800);
  await evalJS(`SLX.trDo('你好，我想了解一下申请美国本科的流程。')`); await wst(1100);
  const tr = JSON.parse(await evalJS(`JSON.stringify({ h: (SLX.state.translateHistory||[])[0] || null, txt: document.getElementById('app').innerText })`));
  dchk('翻译工具：输入 → 输出译文 → 写历史', !!tr.h && !!tr.h.out && tr.h.out !== tr.h.text && tr.h.out.length > 3, (tr.h && tr.h.out ? tr.h.out.slice(0, 24) : ''));
  await evalJS(`SLX.trBackHome()`); await wst(600);

  // N) 持久化与重置：reload 后关键数据仍在；resetDemoData 清空并回登录页
  await send('Page.reload'); await wst(1800);
  const per = JSON.parse(await evalJS(`JSON.stringify({ logged: SLX.state.loggedIn, hash: location.hash, booking: (SLX.state.bookingList||[]).length, ext: (SLX.state.extOrders||[]).length, posts: (SLX.state.postsExtra||[]).length, comments: ((SLX.state.postComments||{}).so1||[]).length, tr: (SLX.state.translateHistory||[]).length })`));
  dchk('localStorage 持久化：reload 后预约/订单/发帖/评论/翻译历史仍在', per.logged === true && per.booking >= 1 && per.ext >= 1 && per.posts >= 1 && per.comments >= 1 && per.tr >= 1, JSON.stringify(per));
  await evalJS(`SLX.resetDemoData()`); await wst(1800);
  const resetRes = JSON.parse(await evalJS(`(() => { let raw = null; try { raw = JSON.parse(localStorage.getItem(SLX.STATE_KEY) || 'null'); } catch (e) {} return JSON.stringify({ hash: location.hash, logged: SLX.state.loggedIn, rawBooking: raw ? (raw.bookingList||[]).length : null, rawExt: raw ? (raw.extOrders||[]).length : null, rawPosts: raw ? (raw.postsExtra||[]).length : null, rawLogged: raw ? raw.loggedIn : null, booking:(SLX.state.bookingList||[]).length, ext:(SLX.state.extOrders||[]).length }); })()`));
  dchk('重置演示数据：SLX.resetDemoData() 清空数据并回到登录页', resetRes.hash === '#/login' && resetRes.logged === false && resetRes.rawLogged === false && resetRes.booking === 0 && resetRes.ext === 0 && !resetRes.rawBooking && !resetRes.rawExt && !resetRes.rawPosts, JSON.stringify(resetRes));
  await evalJS(`(() => { SLX.state.loggedIn=true; SLX.state.agreed=true; SLX.state.role='student'; SLX.save(); return 1; })()`); await wst(400);

  demoLogs.forEach((l) => console.log(l + (l.startsWith('FAIL') ? '  <<< FAIL' : '')));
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