/* 闪留学 H5 · 核心视图：登录 / 身份选择 / 学生首页 / 录取率测试 / AI 小闪 / 翻译 */
(function () {
  const D = window.SLX_DATA;
  const { icon, esc, nav, go, toast, toastOk, toastErr, state, save, modal, closeModal, delay } = SLX;

  /* 首页热门院校中布里斯托 / 卡尔加里的详情数据（data.js 未收录，运行时补齐，仅本文件使用） */
  (function mergeHomeSchools() {
    if (!D.universities) return;
    const extra = [
      { id: 'u101', name: '布里斯托大学', en: 'University of Bristol', country: '英国', city: '布里斯托', qs: 54, type: '公立', founded: '1876', rate: '24%', students: '28,000', tags: ['英国罗素集团', '排名TOP100', '科研强校'], color: 'linear-gradient(135deg,#8A1538,#C8102E)', intro: '布里斯托大学是英国罗素大学集团成员，在工程、计算机、医学、社会科学等领域享有国际声誉，以严谨的科研训练和丰富的本硕项目著称。', majors: ['m1', 'm2', 'm3'], tuition: '约 £26,000 / 年', deadline: 'UCAS: 2026-01-28', stats: { applied: 1520, offers: 365, rate: '24.0%' } },
      { id: 'u102', name: '卡尔加里大学', en: 'University of Calgary', country: '加拿大', city: '卡尔加里 · 阿尔伯塔省', qs: 211, type: '公立', founded: '1966', rate: '27%', students: '30,000', tags: ['加拿大名校', '带薪实习', '排名TOP250'], color: 'linear-gradient(135deg,#C8102E,#F5A623)', intro: '卡尔加里大学位于加拿大能源与科技产业中心，工程、商科、计算机与医学方向实力突出，多数本科项目提供带薪实习（Co-op）机会。', majors: ['m1', 'm2'], tuition: '约 C$32,000 / 年', deadline: '2026-03-01', stats: { applied: 980, offers: 265, rate: '27.0%' } }
    ];
    extra.forEach((u) => { if (!D.universities.some((x) => x.id === u.id)) D.universities.push(u); });
  })();

  /* ================= 登录 ================= */
  SLX.tmp = SLX.tmp || {};
  SLX.auth = SLX.tmp.auth || { tab: 'code', agreed: false };
  SLX.setAuthTab = function (t) { SLX.tmp.auth = SLX.tmp.auth || {}; SLX.tmp.auth.tab = t; SLX.tmp.auth.agreed = SLX.auth.agreed; SLX.render(); };
  SLX.toggleAgree = function () { SLX.auth.agreed = !SLX.auth.agreed; SLX.render(); };
  SLX.doLogin = function () {
    if (!SLX.auth.agreed) {
      toast('请先阅读并勾选同意《用户协议》和《隐私政策》');
      const el = document.getElementById('agree-row'); if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); }
      return;
    }
    state.loggedIn = true; state.agreed = true; save();
    go('identity');
  };
  SLX.quickLogin = function () { if (!SLX.auth.agreed) { toast('请先勾选同意协议后再一键登录'); const el = document.getElementById('agree-row'); if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); } return; } state.loggedIn = true; state.agreed = true; save(); go('identity'); };

  SLX.views['login'] = function () {
    const tab = SLX.auth.tab;
    return `
    <div class="auth">
      <div class="auth-hero">
        <div class="auth-logo"><img src="https://media.doubao.com/space/api/box/stream/download/all_by_mount_point/TeRNbAciMolCqMxpqgTcqGltnCf" alt="闪留学"><span>闪留学</span></div>
        <h1>留学路上，<br>有<i style="color:#000;font-style:normal;background:#111;color:var(--yellow);padding:0 6px;border-radius:6px">小闪</i>陪你</h1>
        <p style="max-width:236px;line-height:1.55">院校查询 · AI 规划 · 名师咨询，一站式留学助手</p>
        <img src="https://media.doubao.com/space/api/box/stream/download/all_by_mount_point/KTEebLBPzoieOuxFgS7ckMxin0b" alt="小闪" style="position:absolute;right:6px;bottom:-8px;width:132px;filter:drop-shadow(0 6px 8px rgba(0,0,0,.18))">
      </div>
      <div class="auth-body">
        <div class="auth-tabs">
          <b style="color:${tab === 'code' ? '#000' : '#999'};opacity:${tab === 'code' ? 1 : .45}" onclick="SLX.setAuthTab('code')">验证码登录</b>
          <b style="color:${tab === 'pwd' ? '#000' : '#999'};opacity:${tab === 'pwd' ? 1 : .45}" onclick="SLX.setAuthTab('pwd')">密码登录</b>
        </div>
        ${tab === 'code' ? `
          <div class="field">
            <div class="auth-phonebar"><span>+86</span><input id="lg-phone" type="tel" inputmode="numeric" maxlength="11" placeholder="请输入手机号" value="13800001234"></div>
          </div>
          <div class="field">
            <div class="auth-phonebar"><input id="lg-code" inputmode="numeric" maxlength="6" placeholder="请输入验证码" value=""><button onclick="SLX.toast('验证码已发送（演示：123456）')">获取验证码</button></div>
          </div>` : `
          <div class="field"><div class="auth-phonebar"><input id="lg-user" placeholder="请输入账号 / 手机号" value="linxiaoman"></div></div>
          <div class="field"><div class="auth-phonebar"><input id="lg-pwd" type="password" placeholder="请输入密码" value="slx2026"></div></div>
          <div class="row between f12 t2" style="margin:-4px 0 12px"><span>演示环境：任意输入即可登录</span><span style="color:var(--blue)" onclick="SLX.toast('已发送重置密码短信（演示）')">忘记密码？</span></div>`}
        <div id="agree-row" class="agree" style="margin:16px 0 14px" onclick="SLX.toggleAgree()">
          <span class="checkbox ${SLX.auth.agreed ? 'on' : ''}">${SLX.auth.agreed ? icon('check', 12) : ''}</span>
          <span>我已阅读并同意 <a onclick="event.stopPropagation();SLX.toast('《闪留学用户协议》演示版')">《闪留学用户协议》</a> 与 <a onclick="event.stopPropagation();SLX.toast('《闪留学隐私政策》演示版')">《闪留学隐私政策》</a>，未满 14 周岁不开放注册，14–18 周岁需监护人同意</span>
        </div>
        <button class="btn btn-primary btn-block" onclick="SLX.doLogin()">登 录</button>
        <div class="auth-or">其他登录方式</div>
        <div class="auth-other">
          <button onclick="SLX.quickLogin()"><i>本</i>本机一键登录</button>
          <button onclick="SLX.quickLogin()"><i style="background:#D9F7E3">微</i>微信登录</button>
          <button onclick="SLX.quickLogin()"><i style="background:#E8F1FF;color:#1677FF;font-size:16px">A</i>Apple</button>
        </div>
      </div>
    </div>`;
  };

  /* ================= 身份选择 ================= */
  SLX.chooseRole = function (role) { state.role = role; save(); go((role === 'teacher' ? 'teacher' : 'student') + '/home'); };
  SLX.views['identity'] = function () {
    return `
    <div class="page">
      <div class="auth-hero" style="padding:56px 24px 28px">
        <div class="auth-logo"><img src="https://media.doubao.com/space/api/box/stream/download/all_by_mount_point/TeRNbAciMolCqMxpqgTcqGltnCf" alt="闪留学"><span>闪留学</span></div>
        <h1 style="font-size:26px">你是</h1>
        <p>选择身份，开启专属于你的留学体验</p>
      </div>
      <div class="page-pad" style="padding-top:20px;display:flex;flex-direction:column;gap:14px">
        <div class="card card-strong" style="padding:18px" onclick="SLX.chooseRole('student')">
          <div class="row gap12">
            <div class="avatar lg" style="background:var(--yellow)">${icon('school', 26)}</div>
            <div class="grow">
              <div class="f16 bold">我是学生</div>
              <div class="f12 t2 mt4">查院校 · 测录取率 · 看案例 · 问小闪</div>
            </div>
            <div class="tag tag-y">推荐</div>
          </div>
          <button class="btn btn-primary btn-block mt12">以学生身份进入</button>
        </div>
        <div class="card card-strong" style="padding:18px" onclick="SLX.chooseRole('teacher')">
          <div class="row gap12">
            <div class="avatar lg" style="background:var(--dark);color:var(--yellow)">${icon('users', 26)}</div>
            <div class="grow">
              <div class="f16 bold">我是老师 / 顾问</div>
              <div class="f12 t2 mt4">查看学生 · 管理咨询 · 跟进规划</div>
            </div>
          </div>
          <button class="btn btn-dark btn-block mt12">以老师身份进入</button>
        </div>
        <div class="f12 t3" style="text-align:center;margin-top:6px">进入后可在「我的」中随时切换身份</div>
      </div>
    </div>`;
  };

  /* ================= 学生首页 ================= */
  SLX.homeSearch = function () {
    const el = document.getElementById('home-q');
    const q = (el && el.value || '').trim();
    SLX.tmp.collegeQ = q;
    SLX.go('student/college');
    // 模块 A 院校库渲染后把搜索词灌入其搜索框并触发过滤（若模块 A 已读取 tmp.collegeQ 则重复执行也无副作用）
    SLX.afterRender = function (key) {
      if (key !== 'student/college') return;
      const input = document.getElementById('ex-college-q');
      if (input && q) {
        input.value = q;
        if (typeof SLX.exCollegeSearch === 'function') SLX.exCollegeSearch(q);
      }
    };
  };

  /* ---------- 学分转化：真实可演示的评估弹层 ---------- */
  const CREDIT_COURSES = [
    { id: 'cr1', name: '高等数学（上）', credits: 4, grade: 'A' },
    { id: 'cr2', name: '大学英语（四）', credits: 4, grade: 'B+' },
    { id: 'cr3', name: '线性代数', credits: 3, grade: 'A-' },
    { id: 'cr4', name: '计算机程序设计', credits: 3, grade: 'A' },
    { id: 'cr5', name: '微观经济学', credits: 3, grade: 'B' },
    { id: 'cr6', name: '数据结构与算法', credits: 4, grade: 'B+' }
  ];
  const GRADE_RANK = { 'A': 4, 'A-': 3.7, 'B+': 3.3, 'B': 3.0, 'B-': 2.7, 'C+': 2.3, 'C': 2.0 };
  SLX._cr = { target: '', picked: {}, result: null, submitted: false };

  function crTargetName() {
    const u = SLX.uid(SLX._cr.target);
    return u ? u.name : '';
  }
  function crSelectedCourses() {
    return CREDIT_COURSES.filter((c) => SLX._cr.picked[c.id]);
  }
  function crEval() {
    const picked = crSelectedCourses();
    if (!picked.length) return { ok: false, msg: '请先勾选已修课程' };
    if (!SLX._cr.target) return { ok: false, msg: '请先选择目标院校' };
    const u = SLX.uid(SLX._cr.target);
    const total = picked.reduce((s, c) => s + c.credits, 0);
    const eligible = picked.filter((c) => (GRADE_RANK[c.grade] || 0) >= 3.0);
    const eligibleCredits = eligible.reduce((s, c) => s + c.credits, 0);
    const cap = !u ? 40 : (u.qs <= 50 ? 30 : u.qs <= 100 ? 40 : 48);
    const accepted = Math.min(eligibleCredits, cap);
    const notEligible = picked.filter((c) => (GRADE_RANK[c.grade] || 0) < 3.0);
    return {
      ok: true,
      total,
      eligibleCredits,
      accepted,
      cap,
      target: u ? u.name : '目标院校',
      rows: picked.map((c) => ({
        name: c.name, credits: c.credits, grade: c.grade,
        status: (GRADE_RANK[c.grade] || 0) >= 3.0 ? '预计可转（需课程大纲匹配）' : '成绩低于 B，需院校评审'
      })),
      note: `${u ? u.name : '目标院校'}通常接受 B 及以上成绩的相关课程学分，且转入学分上限约 ${cap} 学分；最终可转学分以院校学分认定委员会审核为准。`
    };
  }

  SLX.creditOpen = function () {
    SLX._cr.result = null;
    SLX._cr.submitted = false;
    const saved = state.creditIntent;
    const initPicked = crSelectedCourses();
    const initCredits = initPicked.reduce((s, c) => s + c.credits, 0);
    const wrap = modal(`
      <div class="cr-box" id="cr-box">
        <div class="cr-head">
          <b>学分转化评估</b>
          <button type="button" class="cr-x" data-cr-close aria-label="关闭">${icon('close', 20)}</button>
        </div>
        <div class="cr-body">
          ${saved ? `<div class="cr-saved">上次提交：${esc(saved.targetName)} · 预计可转 ${saved.accepted} 学分（${saved.atText || ''}）</div>` : ''}
          <div class="cr-step">1. 选择目标院校</div>
          <button type="button" class="cr-target" id="cr-target-btn">
            <span id="cr-target-text">${SLX._cr.target ? esc(crTargetName()) : '请选择目标院校（可选）'}</span>
            ${icon('down', 18)}
          </button>
          <div class="cr-step">2. 勾选已修课程与成绩</div>
          <div class="cr-courses" id="cr-courses">
            ${CREDIT_COURSES.map((c) => `
              <label class="cr-course ${SLX._cr.picked[c.id] ? 'on' : ''}" data-cr-cid="${c.id}">
                <span class="cr-check">${SLX._cr.picked[c.id] ? icon('check', 13) : ''}</span>
                <span class="cr-cname">${esc(c.name)}</span>
                <span class="cr-credits">${c.credits} 学分</span>
                <span class="cr-grade">${c.grade}</span>
              </label>`).join('')}
          </div>
          <div class="cr-total" id="cr-total">已选 ${initPicked.length} 门 · 共 ${initCredits} 学分</div>
          <button type="button" class="btn btn-primary btn-block" id="cr-eval-btn">评估可转学分</button>
          <div id="cr-result"></div>
        </div>
      </div>`);
    wrap.querySelector('[data-cr-close]').onclick = closeModal;
    wrap.querySelector('#cr-target-btn').onclick = function () {
      SLX.sheet({
        title: '选择目标院校',
        items: D.universities.map((u) => ({ label: u.name, desc: u.en, value: u.id })),
        onPick: function (id) {
          SLX._cr.target = id;
          SLX.creditOpen();
        }
      });
    };
    wrap.querySelectorAll('.cr-course').forEach((row) => {
      row.onclick = function (e) {
        if (e.target.closest('a,button')) return;
        const cid = row.getAttribute('data-cr-cid');
        SLX._cr.picked[cid] = !SLX._cr.picked[cid];
        row.classList.toggle('on', SLX._cr.picked[cid]);
        row.querySelector('.cr-check').innerHTML = SLX._cr.picked[cid] ? icon('check', 13) : '';
        const list = crSelectedCourses();
        wrap.querySelector('#cr-total').textContent = `已选 ${list.length} 门 · 共 ${list.reduce((s, c) => s + c.credits, 0)} 学分`;
        SLX._cr.result = null;
        wrap.querySelector('#cr-result').innerHTML = '';
      };
    });
    wrap.querySelector('#cr-eval-btn').onclick = function () {
      const r = crEval();
      if (!r.ok) { toastErr(r.msg); return; }
      SLX._cr.result = r;
      const box = wrap.querySelector('#cr-result');
      box.innerHTML = `
        <div class="cr-eval">
          <div class="cr-eval-top">
            <div class="cr-eval-num">${r.accepted}<small>学分</small></div>
            <div class="cr-eval-meta">
              <div>所选课程 ${r.total} 学分，其中成绩达标 ${r.eligibleCredits} 学分</div>
              <div>目标院校：${esc(r.target)}（上限约 ${r.cap} 学分）</div>
            </div>
          </div>
          <p class="cr-note">${esc(r.note)}</p>
          <div class="cr-rows">
            ${r.rows.map((x) => `<div class="cr-row"><span>${esc(x.name)} <em>${x.credits}学分 · ${x.grade}</em></span><b class="${x.status.indexOf('低于') >= 0 ? 'warn' : 'ok'}">${esc(x.status)}</b></div>`).join('')}
          </div>
          <button type="button" class="btn btn-primary btn-block" id="cr-submit-btn">提交学分转化意向</button>
        </div>`;
      box.querySelector('#cr-submit-btn').onclick = function (btn) {
        btn.currentTarget.classList.add('is-loading');
        btn.currentTarget.disabled = true;
        delay(650).then(() => {
          const now = new Date();
          const atText = `${now.getMonth() + 1}月${now.getDate()}日 ${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
          state.creditIntent = {
            target: r.target, targetName: r.target, accepted: r.accepted,
            total: r.total, courses: crSelectedCourses().map((c) => c.name),
            at: Date.now(), atText
          };
          save();
          box.innerHTML = `
            <div class="cr-success">
              <div class="cr-success-ic">${icon('check', 30)}</div>
              <b>转化意向已提交</b>
              <p>顾问将在 1 个工作日内联系你，确认课程大纲与目标院校的学分认定结果。</p>
              <button type="button" class="btn btn-primary btn-block" data-cr-close>完成</button>
            </div>`;
          box.querySelector('[data-cr-close]').onclick = closeModal;
          toastOk('学分转化意向提交成功');
        });
      };
    };
  };

  /* ---------- 考虫 CPA 公开直播课：报名确认浮层 ---------- */
  SLX.cpaOpen = function () {
    const signed = state.cpaSignup;
    const wrap = modal(`
      <div class="cpa-box">
        <div class="cpa-cover"><img src="${SLX.img('home-banner')}" alt="考虫CPA公开直播课"></div>
        <div class="cpa-body">
          <h3>考虫 CPA 公开直播课</h3>
          <p class="cpa-sub">2026 注册会计师备考规划 · 科目搭配与学习节奏</p>
          <div class="cpa-meta">
            <span>${icon('calendar', 15)} 1 月 10 日（周六）19:30</span>
            <span>${icon('play', 15)} 线上直播</span>
          </div>
          <ul class="cpa-points">
            <li>CPA 六科备考顺序与难度拆解</li>
            <li>在校生 / 在职考生的时间规划方案</li>
            <li>直播互动答疑 + 备考资料包领取</li>
          </ul>
          ${signed ? `
            <div class="cpa-done">
              <b>已报名成功</b>
              <p>开播前 15 分钟将通过短信提醒你，请注意查收。</p>
            </div>
            <button type="button" class="btn btn-ghost btn-block" data-cpa-close>关闭</button>
            <button type="button" class="btn btn-primary btn-block" style="margin-top:10px" onclick="SLX.go('student/lecture/l1')">查看相关讲座</button>
          ` : `
            <button type="button" class="btn btn-primary btn-block" id="cpa-signup">立即免费报名</button>
            <button type="button" class="btn btn-ghost btn-block" style="margin-top:10px" data-cpa-close>再想想</button>
          `}
        </div>
      </div>`);
    wrap.querySelectorAll('[data-cpa-close]').forEach((b) => { b.onclick = closeModal; });
    const btn = wrap.querySelector('#cpa-signup');
    if (btn) {
      btn.onclick = function () {
        btn.classList.add('is-loading');
        btn.disabled = true;
        delay(700).then(() => {
          state.cpaSignup = { name: '考虫CPA公开直播课', at: Date.now() };
          save();
          closeModal();
          toastOk('报名成功，开播前将短信提醒');
          SLX.cpaOpen();
        });
      };
    }
  };

  SLX.views['student/home'] = function () {
    const img = SLX.img;
    const nick = (state.profile && state.profile.nickname) || 'Jane Bron';
    const grid = [
      ['录取率测试', 'ico-quiz', 'student/quiz'],
      ['排名大全', 'ico-rank', 'student/rankings'],
      ['专业库', 'ico-major', 'student/majors'],
      ['全球案例', 'ico-case', 'student/cases'],
      ['招生项目', 'ico-project', 'student/projects']
    ];
    const ranks = [
      { id: 'qs', short: 'QS', cls: '', org: 'QS 世界大学排名', title: 'QS 2026 世界大学排名', sub: '2026 年最新榜单 · 1500 所院校' },
      { id: 'the', short: 'THE', cls: 'the', org: '泰晤士高等教育', title: 'THE 2026 世界大学排名', sub: '泰晤士高等教育 · 2026 年度' },
      { id: 'usn', short: 'USN', cls: 'usn', org: 'U.S. News', title: 'U.S. News 2026 全球大学排名', sub: '美国新闻与世界报道 · 2026' }
    ];
    const schools = [
      { n: '范德堡大学', en: 'Vanderbilt University', b: 'school-vanderbilt', uid: 'u6' },
      { n: '布里斯托大学', en: 'University of Bristol', b: 'school-bristol', uid: 'u101' },
      { n: '卡尔加里大学', en: 'University of Calgary', b: 'school-calgary', uid: 'u102' }
    ];
    const case0 = D.cases[0] || {};
    const caseMajor = (case0.school || '').split('·')[1] || '计算机';
    const lecs = D.lectures.slice(0, 4);
    // 顶部胶囊文案（小闪弹出后从左到右逐字打出，见 css/app.css .h2-typed）
    const pillText = '10w+留学生都在用';
    const pillTyped = [...pillText].map((ch, i) => `<span style="--i:${i}">${ch}</span>`).join('') + '<i class="h2-caret" aria-hidden="true"></i>';
    return `
    <div class="h2">
      <div class="h2-hero">
        <img class="h2-gif" src="${img('xiaoshan-peek')}" alt="小闪">
        <div class="h2-bubble">
          <div class="h2-b1" title="Hello, ${esc(nick)} 欢迎您使用">Hello, ${esc(nick)} 欢迎您使用</div>
          <div class="h2-b2"><b>闪留学</b><span class="h2-pill"><img src="${img('home-avatars')}" alt=""><b class="h2-typed" aria-label="${pillText}">${pillTyped}</b></span></div>
        </div>
      </div>
      <div class="h2-sheet">
        <div class="h2-searchrow">
          <div class="h2-search h2-search-input">${icon('search', 17)}<input id="home-q" type="search" placeholder="综合搜索院校 / 专业 / 案例" aria-label="综合搜索" onkeydown="if(event.key==='Enter')SLX.homeSearch()"></div>
          <button class="h2-chatbtn" onclick="SLX.go('student/ai')" aria-label="智能小闪">${icon('message', 24)}</button>
        </div>
        <div class="h2-duo">
          <a class="h2-big h2-big-white" href="#/student/college">
            <b>院校库</b>
            <p>Precision college<br>recommendation</p>
            <span class="h2-arrow">&#10230;</span>
            <img src="${img('home-building')}" alt="">
          </a>
          <button type="button" class="h2-big h2-big-dark" onclick="SLX.creditOpen()">
            <b>学分转化</b>
            <p>AI intelligent<br>credit evaluation</p>
            <span class="h2-arrow">&#10230;</span>
            <img src="${img('home-star')}" alt="">
          </button>
        </div>
        <div class="h2-gridcard">
          <div class="h2-grid">
            ${grid.map((g) => `<a href="#/${g[2]}"><img src="${img(g[1])}" alt="">${g[0]}</a>`).join('')}
          </div>
          <div class="h2-dots"><i class="on"></i><i></i></div>
        </div>
        <button type="button" class="h2-banner" onclick="SLX.cpaOpen()" aria-label="考虫CPA公开直播课">
          <img src="${img('home-banner')}" alt="考虫CPA公开直播课">
        </button>

        <div class="h2-sec">
          <div class="h2-sechead">
            <div class="h2-sectitle">热门排名</div>
            <a class="h2-more" href="#/student/rankings">更多${icon('right', 14)}</a>
          </div>
          ${ranks.map((r) => `
            <a class="h2-rank" href="#/student/ranking/${r.id}">
              <span class="h2-rank-logo ${r.cls}">${r.short}<i>2026</i></span>
              <div class="grow">
                <span>${esc(r.org)}</span>
                <b>${esc(r.title)}</b>
                <small class="h2-rank-sub">${esc(r.sub)}</small>
              </div>
            </a>`).join('')}
        </div>

        <div class="h2-sec">
          <div class="h2-sechead">
            <div class="h2-sectitle">热门院校</div>
            <a class="h2-more" href="#/student/college">更多${icon('right', 14)}</a>
          </div>
          <div class="h2-schools">
            ${schools.map((s) => `
              <a class="h2-school" href="#/student/university/${s.uid}">
                <div class="h2-sc"><img src="${img(s.b)}" alt="${esc(s.n)}"><b>${esc(s.n)}</b><span>${esc(s.en)}</span></div>
              </a>`).join('')}
          </div>
        </div>

        <div class="h2-sec">
          <div class="h2-sechead">
            <div class="h2-sectitle">推荐案例</div>
            <a class="h2-more" href="#/student/cases">更多${icon('right', 14)}</a>
          </div>
          <a class="h2-case" href="#/student/case/c1">
            <div class="h2-case-top"><b>${esc(case0.name || '双非逆袭名校案例')}</b><span>${case0.likes || '328'}人点赞</span></div>
            <div class="h2-case-tags">
              <i class="k">${/硕|博/.test(case0.offer || '') ? '硕博' : '本科'}</i>
              <i>${esc(caseMajor)}</i>
              <i>名校录取</i>
            </div>
            <div class="h2-case-score"><em>GPA:</em> ${esc(case0.gpa || '3.7/4.0')} <em style="margin-left:8px">语言:</em> ${esc(case0.lang || 'TOEFL 108')}</div>
            <div class="h2-case-cards">
              <div class="h2-case-card" onclick="event.preventDefault();event.stopPropagation();SLX.go('student/university/${case0.uid || 'u1'}')">
                <div class="h2-case-logo">${esc((case0.offer || 'H').slice(0, 1))}</div>
                <b>${esc((case0.offer || '名校').split(' ')[0])}</b><span>录取案例</span>
              </div>
              <a class="h2-case-card h2-case-more" href="#/student/cases">
                <div class="h2-case-logo plus">${icon('right', 22)}</div>
                <b>更多案例</b><span>全球录取故事</span>
              </a>
            </div>
          </a>
        </div>

        <div class="h2-sec">
          <div class="h2-sechead">
            <div class="h2-sectitle">科研讲座</div>
            <a class="h2-more" href="#/student/lectures">更多${icon('right', 14)}</a>
          </div>
          <div class="h2-lec">
            ${lecs.map((l) => `
              <a class="h2-lec-item" href="#/student/lecture/${l.id}">
                <div class="h2-lec-cover">
                  <img src="${img('home-lecture')}" alt="${esc(l.name)}">
                </div>
                <p>${esc(l.name)}</p>
              </a>`).join('')}
          </div>
        </div>
        <div class="h2-bottom-pad"></div>
      </div>
    </div>`;
  };

  /* ================= 录取率测试（引导 → 选校 → 成绩 → 5 题 → 测试中 → 报告） ================= */
  const QZ_MAJORS = ['计算机与工科', '商科与金融', '人文社科', '艺术与设计', '医学与药学', '其他方向'];
  const QZ_DEGREES = ['本科', '硕士', '博士'];

  function qzFresh() {
    return {
      step: 'intro',
      schools: [],
      search: '',
      degree: '本科',
      gpa: '',
      lang: 'IELTS',
      langScore: '',
      major: '',
      qIndex: 0,
      answers: [],
      result: state.quizResult || null,
      timer: null
    };
  }
  SLX.qzHot = ['斯坦福大学', '哈佛大学', '麻省理工学院', '牛津大学', '剑桥大学', '芝加哥大学', '伦敦大学学院', '新加坡国立大学', '香港大学'];
  SLX.qzFresh = qzFresh;
  SLX.qz = SLX.qz || qzFresh();
  SLX.quizState = SLX.qz; // 兼容旧引用

  function qzClearTimer() {
    if (SLX.qz.timer) { clearTimeout(SLX.qz.timer); SLX.qz.timer = null; }
    if (SLX._qzInterval) { clearInterval(SLX._qzInterval); SLX._qzInterval = null; }
  }

  SLX.qzGo = function (step) {
    if (step !== 'testing') qzClearTimer();
    SLX.qz.step = step;
    SLX.render();
    window.scrollTo(0, 0);
    if (step === 'testing') qzRunTesting();
  };

  /* ---------- 院校选择 ---------- */
  SLX.qzSearch = function () {
    const el = document.getElementById('qz-search');
    SLX.qz.search = (el && el.value || '').trim();
    SLX.render();
    const input = document.getElementById('qz-search');
    if (input) { input.focus(); input.setSelectionRange(input.value.length, input.value.length); }
  };
  SLX.qzAddSchoolById = function (btn) {
    const uid = btn.getAttribute('data-uid') || '';
    const name = btn.getAttribute('data-name') || '';
    qzAddSchool(uid, name);
  };
  SLX.qzAddHot = function (btn) {
    qzAddSchool('', btn.getAttribute('data-name') || btn.textContent.trim());
  };
  SLX.qzAddCustom = function () {
    const name = (SLX.qz.search || '').trim();
    if (!name) { toastErr('请先输入院校名称'); return; }
    qzAddSchool('', name);
  };
  function qzAddSchool(uid, name) {
    if (!name) return;
    if (SLX.qz.schools.length >= 3) { toastErr('最多可选择 3 所目标院校'); return; }
    if (SLX.qz.schools.some((s) => s.name === name)) { toast('该院校已在目标列表中'); return; }
    SLX.qz.schools.push({ uid: uid || '', name });
    SLX.qz.search = '';
    SLX.render();
  }
  SLX.qzRemoveSchool = function (i) {
    SLX.qz.schools.splice(i, 1);
    SLX.render();
  };
  SLX.qzNextScore = function () {
    if (!SLX.qz.schools.length) { toastErr('请至少选择 1 所目标院校'); return; }
    SLX.qzGo('score');
  };

  /* ---------- 成绩 ---------- */
  SLX.qzSetDegree = function (d) { SLX.qz.degree = d; SLX.render(); };
  SLX.qzSetLang = function (l) { SLX.qz.lang = l; SLX.render(); };
  SLX.qzSetMajor = function (m) { SLX.qz.major = m; SLX.render(); };
  SLX.qzInput = function (k, el) { SLX.qz[k] = el ? el.value : ''; };

  function qzParseGpa(raw) {
    const s = String(raw || '').trim();
    if (!s) return null;
    const m = s.match(/(\d+(?:\.\d+)?)\s*\/\s*(\d+(?:\.\d+)?)/);
    let v, den;
    if (m) { v = parseFloat(m[1]); den = parseFloat(m[2]); }
    else { v = parseFloat(s); den = v <= 4.5 ? 4 : 100; }
    if (!isFinite(v) || v <= 0 || v > den + 0.01) return null;
    return Math.max(0, Math.min(1, v / den));
  }
  function qzParseLang(raw, lang) {
    const v = parseFloat(String(raw || '').trim());
    if (!isFinite(v) || v <= 0) return null;
    const max = lang === 'IELTS' ? 9 : 120;
    if (v > max) return null;
    return v / max;
  }

  SLX.qzStart = function () {
    const q = SLX.qz;
    const gpaN = qzParseGpa(q.gpa);
    const langN = qzParseLang(q.langScore, q.lang);
    const err = document.getElementById('qz-form-err');
    const card = document.getElementById('qz-form-card');
    let msg = '';
    if (gpaN == null) msg = '请填写有效的 GPA / 在校成绩（如 3.6/4.0 或 88/100）';
    else if (langN == null) msg = `请填写有效的${q.lang}成绩（${q.lang === 'IELTS' ? '0-9 分' : '0-120 分'}）`;
    else if (!q.major) msg = '请选择你的目标专业方向';
    if (msg) {
      if (err) { err.textContent = msg; err.style.display = 'block'; }
      if (card) { card.classList.remove('shake'); void card.offsetWidth; card.classList.add('shake'); }
      toastErr(msg);
      return;
    }
    if (err) err.style.display = 'none';
    q.gpaNorm = gpaN;
    q.langNorm = langN;
    q.answers = new Array(5).fill(null);
    q.qIndex = 0;
    SLX.qzGo('quiz');
  };

  /* ---------- 5 道选择题 ---------- */
  SLX.qzPickOpt = function (i) {
    SLX.qz.answers[SLX.qz.qIndex] = i;
    SLX.render();
  };
  SLX.qzPrev = function () {
    if (SLX.qz.qIndex > 0) { SLX.qz.qIndex -= 1; SLX.render(); window.scrollTo(0, 0); }
  };
  SLX.qzNext = function () {
    const q = SLX.qz;
    if (q.answers[q.qIndex] == null) { toastErr('请选择一个选项后继续'); return; }
    if (q.qIndex >= D.quiz.length - 1) { SLX.qzSubmit(); return; }
    q.qIndex += 1;
    SLX.render();
    window.scrollTo(0, 0);
  };
  SLX.qzSubmit = function () {
    const q = SLX.qz;
    if (q.answers.some((a) => a == null)) { toastErr('还有题目未作答，请返回检查'); return; }
    SLX.qzGo('testing');
  };

  /* ---------- 测试中动画（约 1.6s，可跳过） ---------- */
  function qzRunTesting() {
    qzClearTimer();
    let p = 0;
    const pct = document.getElementById('qz-pct');
    SLX._qzInterval = setInterval(() => {
      p = Math.min(94, p + 4 + Math.random() * 8);
      if (pct) pct.textContent = Math.round(p) + '%';
    }, 130);
    SLX.qz.timer = setTimeout(() => { qzFinish(); }, 1650);
  }
  SLX.qzSkip = function () { qzFinish(); };

  /* ---------- 结果计算 ---------- */
  function clamp01(v) { return Math.max(0, Math.min(1, v)); }
  function schoolHard(qs) {
    if (!qs || qs <= 10) return 0.52;
    if (qs <= 30) return 0.40;
    if (qs <= 50) return 0.28;
    if (qs <= 100) return 0.16;
    return 0.06;
  }
  function qzLevel(p) {
    if (p < 0.42) return '冲刺';
    if (p < 0.68) return '稳妥';
    return '保底';
  }

  function qzCompute() {
    const q = SLX.qz;
    const gpaN = q.gpaNorm != null ? q.gpaNorm : qzParseGpa(q.gpa) || 0.6;
    const langN = q.langNorm != null ? q.langNorm : qzParseLang(q.langScore, q.lang) || 0.6;
    const opts = D.quiz.map((item) => item.opts.length);
    const ansN = (q.answers || []).reduce((s, a, i) => {
      if (a == null) return s + 0.5;
      return s + (1 - a / Math.max(1, opts[i] - 1));
    }, 0) / D.quiz.length;
    const degreeBonus = q.degree === '硕士' ? 0.02 : q.degree === '博士' ? 0.025 : 0;
    const base = clamp01(0.34 * gpaN + 0.28 * langN + 0.22 * ansN + 0.16 + degreeBonus);

    const primary = q.schools[0] || {};
    const primaryU = primary.uid ? SLX.uid(primary.uid) : null;
    const primaryHard = schoolHard(primaryU ? primaryU.qs : 120);
    const primaryP = clamp01(base - primaryHard);
    const rate = Math.round(primaryP * 100);

    const rows = D.universities.map((u) => {
      const p = clamp01(base - schoolHard(u.qs));
      return { uid: u.id, name: u.name, en: u.en, qs: u.qs, prob: Math.round(p * 100), level: qzLevel(p) };
    });
    // 每个档位选代表院校，不足时用最接近阈值的院校补齐
    const groups = { '冲刺': [], '稳妥': [], '保底': [] };
    rows.forEach((r) => groups[r.level].push(r));
    Object.keys(groups).forEach((k) => groups[k].sort((a, b) => b.prob - a.prob));
    const picked = [];
    ['冲刺', '稳妥', '保底'].forEach((lv) => {
      const cand = groups[lv][0];
      if (cand && !picked.some((x) => x.uid === cand.uid)) picked.push(cand);
    });
    rows.slice().sort((a, b) => b.prob - a.prob).forEach((r) => {
      if (picked.length >= 3) return;
      if (!picked.some((x) => x.uid === r.uid)) picked.push(r);
    });

    const advice = [];
    if (gpaN < 0.78) advice.push('当前 GPA / 在校均分仍有提升空间，建议优先补齐核心专业课成绩，避免成绩单出现明显下滑。');
    if (langN < 0.78) advice.push(`语言成绩（${q.lang} ${q.langScore || ''}）建议继续刷分，目标至少达到院校要求的总分与小分线，优先补强写作与口语。`);
    if (ansN < 0.65) advice.push('建议补充 1 段与目标方向相关的科研、实习或竞赛经历，并用可量化的成果（项目、论文、作品集）支撑申请。');
    if (/计算机|工科/.test(q.major)) advice.push('工科方向建议突出算法、工程项目与科研产出，准备 2-3 个有完整过程与结果的项目经历。');
    else if (/商科|金融/.test(q.major)) advice.push('商科方向建议积累高含金量实习（投行、咨询、券商等），必要时补充 GRE/GMAT 成绩与量化课程。');
    else if (/人文|社科/.test(q.major)) advice.push('人文社科方向建议准备高质量写作样本（Writing Sample）与研究计划，提前锁定匹配的导师方向。');
    else if (/艺术|设计/.test(q.major)) advice.push('艺术设计方向建议尽快打磨作品集，突出个人风格、完整创作过程与跨学科项目经历。');
    else if (/医学|药学/.test(q.major)) advice.push('医学药学方向建议关注先修课程、科研经历与执业资质要求，提前核对目标项目的背景限制。');
    advice.push('采用“冲刺 1-2 所 + 稳妥 2-3 所 + 保底 1-2 所”的梯度选校，并提前 3-6 个月完成文书、推荐信与网申材料。');

    const tier = rate < 42 ? '冲刺' : rate < 68 ? '稳妥' : '保底';
    const summary = rate < 42
      ? `以你当前的成绩与背景，申请${primary.name || '目标院校'}的难度较大，建议优先补齐硬背景、扩大稳妥与保底院校范围，并通过科研、实习与文书提升竞争力。`
      : rate < 68
        ? `你的背景与${primary.name || '目标院校'}处于“冲刺 / 稳妥”区间，建议在保持 GPA 与语言优势的同时，用高质量文书、科研或面试表现提高录取概率。`
        : `你的背景与${primary.name || '目标院校'}匹配度较高，可在确保保底院校的前提下，适当冲刺排名更高的项目，并关注奖学金与滚动录取截止时间。`;

    return {
      at: Date.now(),
      primaryName: primary.name || '目标院校',
      primaryUid: primary.uid || '',
      rate,
      tier,
      summary,
      schools: picked.slice(0, 3),
      advice: advice.slice(0, 5),
      teachers: D.teachers.slice(0, 2).map((t) => ({ id: t.id, name: t.name, title: t.title, rate: t.rate })),
      lectures: D.lectures.slice(0, 2).map((l) => ({ id: l.id, name: l.name, speaker: l.speaker })),
      answers: {
        degree: q.degree, gpa: q.gpa, lang: q.lang, langScore: q.langScore,
        major: q.major, schools: q.schools.map((s) => s.name),
        choices: q.answers.slice()
      }
    };
  }

  function qzFinish() {
    qzClearTimer();
    const result = qzCompute();
    state.quizAnswers = result.answers;
    state.quizResult = result;
    state.quizDone = true;
    state.lastQuizAt = result.at;
    save();
    SLX.qz.result = result;
    SLX.qz.step = 'intro';
    SLX.go('student/quiz-result');
  }

  SLX.qzRestart = function () {
    qzClearTimer();
    SLX.qz = qzFresh();
    SLX.quizState = SLX.qz;
    SLX.go('student/quiz');
  };
  SLX.qzViewReport = function () { SLX.go('student/quiz-result'); };

  /* 报告：加入选校清单 */
  SLX.qzAddChoices = function () {
    const r = state.quizResult;
    if (!r) return;
    let added = 0;
    r.schools.forEach((s) => {
      if (s.uid && state.choices.indexOf(s.uid) < 0) { state.choices.push(s.uid); added += 1; }
    });
    save();
    const btn = document.getElementById('qz-add-choice');
    if (btn) {
      btn.classList.add('is-done');
      btn.innerHTML = `${icon('check', 16)} 已加入选校清单（${state.choices.length}）`;
    }
    toastOk(added ? `已将 ${added} 所梯度院校加入选校清单` : '梯度院校已在选校清单中');
  };

  /* 报告：复制 / 分享 */
  SLX.qzShare = function () {
    const r = state.quizResult;
    if (!r) return;
    const text =
      `【闪留学录取率测试】\n` +
      `目标院校：${r.primaryName}｜预估录取概率 ${r.rate}%（${r.tier}）\n` +
      `梯度院校：${r.schools.map((s) => `${s.name} ${s.prob}%（${s.level}）`).join('；')}\n` +
      `提升建议：\n${r.advice.map((a, i) => `${i + 1}. ${a}`).join('\n')}\n` +
      `快来测测你的录取率：闪留学 · AI 智能选校`;
    const wrap = modal(`
      <div class="qd-share">
        <b>分享我的测试报告</b>
        <textarea readonly>${esc(text)}</textarea>
        <div class="qd-share-act">
          <button type="button" class="btn btn-ghost" data-close>关闭</button>
          <button type="button" class="btn btn-primary" id="qd-copy">${icon('doc', 16)} 复制报告</button>
        </div>
      </div>`);
    wrap.querySelector('[data-close]').onclick = closeModal;
    wrap.querySelector('#qd-copy').onclick = function () {
      SLX.copy(text, '报告内容已复制，可粘贴分享给好友');
    };
  };

  /* ---------- 测试页 ---------- */
  SLX.views['student/quiz'] = function () {
    const q = SLX.qz;
    const shareBtn = `<button class="qz-ib" onclick="SLX.qzShare()" aria-label="分享报告">${SLX.qzShareIcon || ''}</button>`;
    const shareIcon = '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M10 5H7a2 2 0 0 0-2 2v10a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-3"/><path d="M14 4h6v6"/><path d="M20 4l-8 8"/></svg>';

    /* 1) 引导页 */
    if (q.step === 'intro') {
      const feeds = [
        { av: 'quiz-av1', t: ['酸奶火龙果刚刚测试了'], l: 100, top: 219, tw: 140, tl: 100 },
        { av: 'quiz-av2', t: ['明天谁做东刚刚测试了', '伯克利音乐学院录取率'], l: 173, top: 272, tw: 130, tl: 38 },
        { av: 'quiz-av3', t: ['w王泽榕刚刚测试了', '伯克利音乐学院录取率'], l: 162, top: 356, tw: 120, tl: 38 },
        { av: 'quiz-av4', t: ['用户123456刚刚测试了', '伯克利音乐学院录取率'], l: 175, top: 441, tw: 132, tl: 38 },
        { av: 'quiz-av5', t: [], l: 325, top: 186, tw: 0, tl: 0, sm: 1 },
        { av: 'quiz-av6', t: ['赵一铭刚刚测试了'], l: 324, top: 551, tw: 120, tl: 196, sm: 1 }
      ];
      return `
      <div class="qz-page qz-intro">
        <div class="qz-bigcircle"></div>
        <span class="qz-dot" style="left:25px;top:120px"></span>
        <span class="qz-dot" style="left:272px;top:165px"></span>
        <span class="qz-dot" style="left:80px;top:205px"></span>
        <span class="qz-dot" style="left:22px;top:505px"></span>
        <div class="qz-nav">
          <button class="qz-ib" onclick="SLX.back()" aria-label="返回">${icon('back', 24)}</button>
          <div class="qz-nav-t">录取率测试</div>
          <div class="qz-nav-r"><button class="qz-ib" onclick="SLX.qzShare()" aria-label="分享">${shareIcon}</button></div>
        </div>
        ${feeds.map((f) => `<img class="qz-av ${f.sm ? 'sm' : ''}" style="left:${f.l}px;top:${f.top}px" src="${SLX.img(f.av)}" alt="">` + (f.t.length ? `<div class="qz-feed" style="left:${f.tl}px;top:${f.top}px;width:${f.tw}px">${f.t.map((x) => `<span>${x}</span>`).join('')}</div>` : '')).join('')}
        <img class="qz-planet" src="${SLX.img('quiz-planet')}" alt="">
        <div class="qz-bottom">
          <div class="qz-count">有18273893人使用闪留学测试录取率</div>
          <button class="qz-cta" onclick="SLX.qzGo('pick')">立即测试</button>
          ${state.quizResult ? `<button class="qz-cta qz-cta-ghost" onclick="SLX.qzViewReport()">查看上次测试报告</button>` : ''}
        </div>
      </div>`;
    }

    /* 2) 选择院校 */
    if (q.step === 'pick') {
      const kw = (q.search || '').toLowerCase();
      const results = kw
        ? D.universities.filter((u) => [u.name, u.en, u.country].join(' ').toLowerCase().indexOf(kw) >= 0).slice(0, 6)
        : [];
      return `
      <div class="qz-page qz-pickpage">
        <div class="qz-nav">
          <button class="qz-ib" onclick="SLX.qzGo('intro')" aria-label="返回">${icon('back', 24)}</button>
          <div class="qz-nav-t">选择目标院校</div>
          <div class="qz-nav-r">${shareIcon}</div>
        </div>
        <div class="qz-searchwrap">
          <div class="qz-search">
            <input id="qz-search" placeholder="搜索院校名称，如 范德堡 / Harvard" value="${esc(q.search)}"
              onkeydown="if(event.key==='Enter')SLX.qzSearch()">
            <button class="qz-go" onclick="SLX.qzSearch()" aria-label="搜索"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#111" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14"/><path d="M13 6l6 6-6 6"/></svg></button>
          </div>
        </div>
        ${kw ? `
          <div class="qd-search-results">
            ${results.length ? results.map((u) => `
              <button type="button" class="qd-search-item" data-uid="${u.id}" data-name="${esc(u.name)}" onclick="SLX.qzAddSchoolById(this)">
                <span class="qd-si-name">${esc(u.name)}</span><span class="qd-si-en">${esc(u.en)}</span>
              </button>`).join('') : `<div class="qd-search-none">没有找到匹配院校，可直接使用热门院校或手动输入名称后添加</div>`}
            <button type="button" class="qd-search-custom" onclick="SLX.qzAddCustom()">使用「${esc(q.search)}」作为目标院校</button>
          </div>` : ''}
        <div class="qz-hot">
          <div class="qz-hot-t">大家都在测（最多选 3 所，第 1 所为主要目标）</div>
          <div class="qz-chips">
            ${SLX.qzHot.map((n) => `<button class="qz-chip" data-name="${esc(n)}" onclick="SLX.qzAddHot(this)">${esc(n)}</button>`).join('')}
          </div>
        </div>
        ${q.schools.length ? `
          <div class="qd-picked">
            ${q.schools.map((s, i) => `
              <span class="qd-pick-chip ${i === 0 ? 'primary' : ''}">
                ${i === 0 ? '主目标 · ' : ''}${esc(s.name)}
                <i onclick="SLX.qzRemoveSchool(${i})" aria-label="移除">${icon('close', 13)}</i>
              </span>`).join('')}
          </div>` : ''}
        <div class="qd-bottom-cta">
          <button class="qz-cta" ${q.schools.length ? '' : 'disabled'} onclick="SLX.qzNextScore()">下一步：填写成绩</button>
        </div>
      </div>`;
    }

    /* 3) 成绩信息 */
    if (q.step === 'score') {
      const primary = q.schools[0] || {};
      return `
      <div class="qz-page qz-score">
        <div class="qz-nav">
          <button class="qz-ib" onclick="SLX.qzGo('pick')" aria-label="返回">${icon('back', 24)}</button>
          <div class="qz-nav-t">填写成绩与方向</div>
          <div class="qz-nav-r">${shareIcon}</div>
        </div>
        <div class="qz-card qz-school">
          <img class="qz-crest" src="${SLX.img('school-vanderbilt')}" alt="">
          <div class="qz-school-i"><b>${esc(primary.name || '目标院校')}</b><span>${esc(primary.uid && SLX.uid(primary.uid) ? SLX.uid(primary.uid).en : 'Primary target')}</span></div>
          <button class="qz-switch" onclick="SLX.qzGo('pick')">切换院校 <span>▾</span></button>
        </div>
        <div class="qz-card qz-form" id="qz-form-card">
          <div class="qz-row">
            <span class="qz-lb">申请学历<i>*</i></span>
            <span class="qd-seg">
              ${QZ_DEGREES.map((d) => `<button type="button" class="${q.degree === d ? 'on' : ''}" onclick="SLX.qzSetDegree('${d}')">${d}</button>`).join('')}
            </span>
          </div>
          <div class="qz-row">
            <span class="qz-lb">GPA / 均分<i>*</i></span>
            <input class="qz-in" id="qz-gpa" placeholder="如 3.6/4.0 或 88/100" value="${esc(q.gpa)}" oninput="SLX.qzInput('gpa',this)">
          </div>
          <div class="qz-row">
            <span class="qz-lb"><button class="qz-lang" onclick="SLX.qzSetLang('${q.lang === 'IELTS' ? 'TOEFL' : 'IELTS'}')">${q.lang} <span class="qz-chev">▾</span></button><i>*</i></span>
            <input class="qz-in" id="qz-lang-score" placeholder="${q.lang === 'IELTS' ? '满分 9 分，如 7.0' : '满分 120 分，如 105'}" value="${esc(q.langScore)}" oninput="SLX.qzInput('langScore',this)">
          </div>
          <div class="qd-major-row">
            <span class="qz-lb">目标专业方向<i>*</i></span>
            <div class="qd-major-chips">
              ${QZ_MAJORS.map((m) => `<button type="button" class="qd-chip ${q.major === m ? 'on' : ''}" onclick="SLX.qzSetMajor('${m}')">${m}</button>`).join('')}
            </div>
          </div>
          <div class="qd-form-err" id="qz-form-err" style="display:none"></div>
        </div>
        <div class="qz-note">* 若尚未参加考试，可按当前实力评估填写；信息仅用于生成演示报告。</div>
        <button class="qz-cta qz-start" onclick="SLX.qzStart()">下一步：答题</button>
      </div>`;
    }

    /* 4) 5 道选择题 */
    if (q.step === 'quiz') {
      const item = D.quiz[q.qIndex];
      const total = D.quiz.length;
      const answered = q.answers.filter((a) => a != null).length;
      return `
      <div class="qz-page qz-quiz">
        <div class="qz-nav">
          <button class="qz-ib" onclick="SLX.qzPrev()" aria-label="上一题">${icon('back', 24)}</button>
          <div class="qz-nav-t">录取率评估 · ${q.qIndex + 1}/${total}</div>
          <div class="qz-nav-r">${shareIcon}</div>
        </div>
        <div class="qd-progress"><i style="width:${(q.qIndex + 1) / total * 100}%"></i></div>
        <div class="qz-card qd-qcard">
          <div class="qd-qindex">第 ${q.qIndex + 1} 题 / 共 ${total} 题</div>
          <h2 class="qd-qtitle">${esc(item.q)}</h2>
          <div class="qd-opts">
            ${item.opts.map((op, i) => `
              <button type="button" class="qd-opt ${q.answers[q.qIndex] === i ? 'on' : ''}" onclick="SLX.qzPickOpt(${i})">
                <span class="qd-radio">${q.answers[q.qIndex] === i ? icon('check', 14) : ''}</span>
                <span>${esc(op)}</span>
              </button>`).join('')}
          </div>
        </div>
        <div class="qd-qnav">
          <button type="button" class="qz-cta qd-prev" ${q.qIndex === 0 ? 'disabled' : ''} onclick="SLX.qzPrev()">上一题</button>
          <button type="button" class="qz-cta" onclick="SLX.qzNext()">${q.qIndex === total - 1 ? '提交测试' : '下一题'}</button>
        </div>
        <div class="qd-answered">已完成 ${answered}/${total}</div>
      </div>`;
    }

    /* 5) 正在测试 */
    return `
    <div class="qz-page qz-testing">
      <div class="qz-nav">
        <button class="qz-ib" onclick="SLX.qzGo('score')" aria-label="返回">${icon('back', 24)}</button>
        <div class="qz-nav-t"></div>
        <div class="qz-nav-r">${shareIcon}</div>
      </div>
      <div class="qz-ringwrap">
        <div class="qz-ring"><div class="qz-ring2"><div class="qz-pct" id="qz-pct">0%</div></div></div>
        <div class="qz-testing-t">正在测试中...</div>
        <div class="qz-testing-s">正在结合成绩、语言与目标院校计算录取梯度</div>
        <button type="button" class="qd-skip" onclick="SLX.qzSkip()">跳过等待，直接查看报告</button>
      </div>
    </div>`;
  };

  /* ---------- 报告页 ---------- */
  SLX.views['student/quiz-result'] = function () {
    const r = state.quizResult;
    const shareIcon = '<button class="qz-ib" onclick="SLX.qzShare()" aria-label="分享报告"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M10 5H7a2 2 0 0 0-2 2v10a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-3"/><path d="M14 4h6v6"/><path d="M20 4l-8 8"/></svg></button>';
    if (!r) {
      return `
      <div class="qz-page qz-result qd-empty-page">
        <div class="qz-nav">
          <button class="qz-ib" onclick="SLX.back()" aria-label="返回">${icon('back', 24)}</button>
          <div class="qz-nav-t">录取率测试报告</div>
          <div class="qz-nav-r"></div>
        </div>
        <div class="qd-empty">
          <div class="qd-empty-ic">${icon('graph', 34)}</div>
          <b>还没有测试报告</b>
          <p>完成目标院校、成绩与 5 道评估题，即可生成录取概率与梯度选校建议。</p>
          <button class="qz-cta" onclick="SLX.qzRestart()">去测试</button>
        </div>
      </div>`;
    }
    const levelCls = r.tier === '冲刺' ? 'reach' : r.tier === '稳妥' ? 'match' : 'safety';
    return `
    <div class="qz-page qz-result">
      <div class="qz-nav">
        <button class="qz-ib" onclick="SLX.back()" aria-label="返回">${icon('back', 24)}</button>
        <div class="qz-nav-t">录取率测试报告</div>
        <div class="qz-nav-r">${shareIcon}</div>
      </div>
      <div class="qz-rhead">
        <div class="qz-rtitle">录取率测试报告</div>
        <div class="qz-rsub">目标院校：${esc(r.primaryName)} · ${r.at ? new Date(r.at).toLocaleDateString('zh-CN') : ''}</div>
      </div>
      <div class="qd-rate-card">
        <div class="qd-ring ${levelCls}">
          <div class="qd-ring-in"><b>${r.rate}%</b><span>预估录取率</span></div>
        </div>
        <div class="qd-rate-info">
          <span class="qd-tier ${levelCls}">${r.tier}档位</span>
          <p>${esc(r.summary)}</p>
        </div>
      </div>

      <div class="qz-cards">
        <div class="qz-card qz-rcard">
          <div class="qz-tt">梯度院校推荐<i></i></div>
          <div class="qd-grad">
            ${r.schools.map((s) => `
              <a class="qd-gcard" href="#/student/university/${s.uid}">
                <div class="qd-gtop">
                  <span class="qd-glevel ${s.level === '冲刺' ? 'reach' : s.level === '稳妥' ? 'match' : 'safety'}">${s.level}</span>
                  <b class="qd-gprob">${s.prob}%</b>
                </div>
                <div class="qd-gname">${esc(s.name)}</div>
                <div class="qd-gen">${esc(s.en || '')}</div>
                <div class="qd-gbar"><i class="${s.level === '冲刺' ? 'reach' : s.level === '稳妥' ? 'match' : 'safety'}" style="width:${s.prob}%"></i></div>
                <span class="qd-ggo">查看院校详情 ${icon('right', 13)}</span>
              </a>`).join('')}
          </div>
        </div>

        <div class="qz-card qz-rcard">
          <div class="qz-tt">提升建议<i></i></div>
          <ul class="qd-advice">
            ${r.advice.map((a, i) => `<li><em>${i + 1}</em><span>${esc(a)}</span></li>`).join('')}
          </ul>
        </div>

        <div class="qz-card qz-rcard">
          <div class="qz-tt">名师与讲座推荐<i></i></div>
          <div class="qd-rec-teachers">
            ${r.teachers.map((t) => `
              <a class="qd-trow" href="#/student/teacher/${t.id}">
                <img src="${SLX.img('quiz-teacher')}" alt="">
                <div class="qd-tinfo">
                  <b>${esc(t.name)}</b>
                  <span>${esc(t.title)} · 好评率 ${esc(t.rate)}</span>
                </div>
                ${icon('right', 16)}
              </a>`).join('')}
          </div>
          <div class="qd-rec-lecs">
            ${r.lectures.map((l) => `
              <a class="qd-lec" href="#/student/lecture/${l.id}">
                <span class="qd-lec-ic">${icon('play', 18)}</span>
                <span class="grow"><b class="ellipsis">${esc(l.name)}</b><em>${esc(l.speaker)} 老师 · 讲座</em></span>
                ${icon('right', 15)}
              </a>`).join('')}
          </div>
        </div>

        <div class="qd-cta-card">
          <button type="button" class="btn btn-primary btn-block" onclick="SLX.go('student/booking/t1')">${icon('calendar', 17)} 预约名师 1 对 1</button>
          <div class="qd-cta-row">
            <button type="button" class="btn btn-ghost" onclick="SLX.qzRestart()">再测一次</button>
            <button type="button" class="btn btn-ghost" id="qz-add-choice" onclick="SLX.qzAddChoices()">${icon('plus', 16)} 加入选校清单</button>
          </div>
          <div class="qd-cta-row">
            <button type="button" class="btn btn-ghost" onclick="SLX.qzShare()">${icon('doc', 16)} 保存 / 分享报告</button>
            <a class="btn btn-ghost" href="#/student/choices">查看选校清单</a>
          </div>
        </div>
      </div>
    </div>`;
  };

  /* ================= AI 小闪 ================= */
  SLX.aiMsgs = SLX.aiMsgs || [
    { from: 'ai', text: '你好呀，我是 AI 小闪 ✨\n你的目标国家是美国、英国、新加坡，想先从哪一步开始规划呢？可以点下面的问题，或者直接告诉我你的情况～' }
  ];
  SLX.aiSend = function (pre) {
    const el = document.getElementById('ai-input');
    const t = (pre || (el && el.value) || '').trim();
    if (!t) { toast('说点什么吧～'); return; }
    SLX.aiMsgs.push({ from: 'me', text: t });
    let reply = '收到！小闪建议你先做一次「录取率测试」，我可以根据你的成绩和目标给出冲刺 / 稳妥 / 保底三档选校建议。';
    if (/选校|学校|大学/.test(t)) reply = '选校可以按「冲刺 3 所 + 稳妥 3 所 + 保底 2 所」来搭梯度。\n你的背景（GPA 3.82、雅思 7.0）比较适合冲 QS Top 30，建议先去「院校库」收藏几所梦校。';
    else if (/文书|PS|个人陈述/.test(t)) reply = '文书写作可以分三步：\n1. 先列出 3 个高光经历（学术 / 活动 / 挫折成长）；\n2. 用「情境—行动—结果」结构写初稿；\n3. 交给你的规划师做 3 轮打磨。\n可以约陈墨老师做 1 对 1 文书指导。';
    else if (/奖学金|费用|钱/.test(t)) reply = '奖学金可以关注三类：院校 Merit-based 奖学金、院系助研/助教岗位、以及外部机构奖学金。\n申请时在文书里突出你的学术潜力和贡献，记得关注各校截止时间。';
    else if (/雅思|托福|语言/.test(t)) reply = '语言成绩建议目标：美国 Top 30 托福 105+ 或雅思 7.5，英国 G5 雅思 7.0–7.5（单项不低于 6.5）。\n如果时间紧，可以先冲总分，再补单项。';
    SLX.aiMsgs.push({ from: 'ai', text: reply });
    if (el) el.value = '';
    SLX.render();
    setTimeout(() => { window.scrollTo(0, document.body.scrollHeight); }, 30);
  };
  SLX.views['student/ai'] = function () {
    return `
    <div class="page" style="display:flex;flex-direction:column;min-height:100vh;background:var(--page)">
      ${nav('AI 小闪', { right: `<button class="btn-link f12" onclick="SLX.go('student/quiz')">去做测试</button>` })}
      <div class="grow page-pad" style="padding-top:14px;padding-bottom:10px">
        <div class="row gap8 mb12">
          <img src="https://media.doubao.com/space/api/box/stream/download/all_by_mount_point/KTEebLBPzoieOuxFgS7ckMxin0b" style="width:34px" alt="">
          <span class="tag tag-y">在线 · 秒回</span>
        </div>
        ${SLX.aiMsgs.map((m) => `
          <div class="msg ${m.from === 'me' ? 'me' : 'ai'}">
            ${m.from === 'me' ? `<span class="avatar sm" style="background:var(--dark);color:var(--yellow)">${esc(D.me.avatar)}</span>` : `<img src="https://media.doubao.com/space/api/box/stream/download/all_by_mount_point/KTEebLBPzoieOuxFgS7ckMxin0b" style="width:32px" alt="">`}
            <div class="bubble">${esc(m.text)}</div>
          </div>`).join('')}
        <div class="chip-scroll" style="margin:4px -16px 0;padding:4px 16px">
          ${D.quickQuestions.map((q) => `<button class="chip" onclick="SLX.aiSend('${esc(q)}')">${esc(q)}</button>`).join('')}
        </div>
      </div>
      <div class="chat-inputbar">
        <input id="ai-input" placeholder="和小闪聊聊你的留学计划…" onkeydown="if(event.key==='Enter')SLX.aiSend()">
        <button onclick="SLX.aiSend()">${icon('send', 18)}</button>
      </div>
    </div>`;
  };

  /* ================= 翻译 ================= */
  SLX.tr = SLX.tr || { from: '自动检测', to: '英语', text: '', result: '', history: [] };
  SLX.trSwap = function () { const t = SLX.tr.from; SLX.tr.from = SLX.tr.to; SLX.tr.to = t; SLX.render(); };
  SLX.trDo = function () {
    const el = document.getElementById('tr-input');
    const text = (el && el.value || SLX.tr.text || '').trim();
    if (!text) { toast('请输入需要翻译的内容'); return; }
    SLX.tr.text = text;
    const dict = {
      '你好，我想了解一下申请美国本科的流程。': { to: '英语', out: 'Hello, I would like to learn about the application process for undergraduate programs in the United States.' },
      '请问哈佛大学的申请截止时间是什么时候？': { to: '英语', out: 'When is the application deadline for Harvard University?' },
      'Hello, I want to apply for a master’s program in Computer Science.': { to: '中文', out: '你好，我想申请计算机科学硕士项目。' }
    };
    const hit = dict[text];
    SLX.tr.result = hit ? hit.out : (SLX.tr.to === '中文' ? '（示例结果）这是一段中文翻译结果：' + text : '（示例结果）This is a sample translation: ' + text);
    SLX.tr.history.unshift({ text, out: SLX.tr.result, to: SLX.tr.to });
    SLX.render();
  };
  SLX.views['student/translate'] = function () {
    const langs = ['英语', '中文', '日语', '韩语'];
    return `
    <div class="page">
      ${nav('翻译助手')}
      <div class="page-pad" style="padding-top:14px">
        <div class="card card-strong" style="padding:12px">
          <div class="row gap8">
            <span class="chip on" style="flex:1;justify-content:center">${esc(SLX.tr.from)}</span>
            <button class="nav-iconbtn" onclick="SLX.trSwap()">${icon('translate', 20)}</button>
            <span class="chip on" style="flex:1;justify-content:center">${esc(SLX.tr.to)}</span>
          </div>
          <div class="chip-scroll" style="margin:10px -16px 0;padding:2px 16px">
            ${langs.map((l) => `<button class="chip ${SLX.tr.to === l ? 'on' : ''}" onclick="SLX.tr.to='${l}';SLX.render()">${l}</button>`).join('')}
          </div>
          <textarea id="tr-input" class="textarea mt10" rows="4" placeholder="输入或粘贴需要翻译的中 / 英文内容…" style="background:var(--page)">${esc(SLX.tr.text || '')}</textarea>
          <button class="btn btn-primary btn-block mt10" onclick="SLX.trDo()">${icon('translate', 18)} 开始翻译</button>
        </div>
        ${SLX.tr.result ? `
        <div class="card mt12" style="border:2px solid #000">
          <div class="row between"><span class="tag tag-y">${esc(SLX.tr.to)}</span><span class="f11 t3">示例翻译 · 仅供演示</span></div>
          <div class="f15 mt8" style="line-height:1.7">${esc(SLX.tr.result)}</div>
          <div class="divider"></div>
          <div class="row gap8"><button class="btn btn-ghost btn-sm" onclick="SLX.toast('已复制译文')">复制</button><button class="btn btn-ghost btn-sm" onclick="SLX.toast('已收藏到翻译历史')">收藏</button><button class="btn btn-ghost btn-sm" onclick="SLX.toast('已朗读（演示）')">朗读</button></div>
        </div>` : ''}
        <div class="section-title f15 mt20">常用翻译</div>
        <div class="mt8">
          ${['你好，我想了解一下申请美国本科的流程。', '请问哈佛大学的申请截止时间是什么时候？', 'Hello, I want to apply for a master’s program in Computer Science.'].map((s) => `<div class="card mt8" onclick="SLX.tr.text='${esc(s)}';SLX.render()"><div class="f13">${esc(s)}</div><div class="f11 t3 mt4">点击填入翻译框</div></div>`).join('')}
        </div>
        ${SLX.tr.history.length ? `<div class="section-title f15 mt20">翻译历史</div>${SLX.tr.history.slice(0, 5).map((h) => `<div class="card mt8"><div class="f12 t2 ellipsis">${esc(h.text)}</div><div class="f13 semi mt4 clamp2">${esc(h.out)}</div></div>`).join('')}` : ''}
        <div style="height:20px"></div>
      </div>
    </div>`;
  };

  /* ================= 专业库列表（首页 5 宫格入口） ================= */
  SLX.views['student/majors'] = function () {
    return `
    <div class="page">
      ${nav('专业库')}
      <div class="page-pad" style="padding-top:12px">
        <div class="search mb12">${icon('search', 17)}<span class="grow t3">搜索专业名称 / 方向</span></div>
        ${D.majors.map((m) => `
          <a class="card row gap12 mb8" href="#/student/major/${m.id}" style="padding:12px">
            <span class="cell-ic" style="background:${m.color || 'var(--yellow-soft)'};color:#000">${icon('book', 20)}</span>
            <div class="grow"><b class="f15">${esc(m.name)}</b><div class="f12 t3 ellipsis">${esc(m.en || '')} · ${esc(m.field || '')}</div></div>
            <span class="tag tag-y">${esc(m.hot || '热门')}</span>
          </a>`).join('')}
      </div>
      <div style="height:16px"></div>
    </div>`;
  };
})();