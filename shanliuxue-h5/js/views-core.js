/* 闪留学 H5 · 核心视图：登录 / 身份选择 / 学生首页 / 录取率测试 / AI 小闪 / 翻译 */
(function () {
  const D = window.SLX_DATA;
  const { icon, esc, nav, go, toast, state, save } = SLX;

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
    const el = document.getElementById('home-q'); const q = (el && el.value || '').trim();
    SLX.tmp.collegeQ = q; go('college');
  };
  SLX.views['student/home'] = function () {
    const img = SLX.img;
    const grid = [
      ['录取率测试', 'ico-quiz', 'student/quiz'],
      ['排名大全', 'ico-rank', 'student/rankings'],
      ['专业库', 'ico-major', 'student/majors'],
      ['全球案例', 'ico-case', 'student/cases'],
      ['招生项目', 'ico-project', 'student/projects']
    ];
    const ranks = [
      { t: '泰晤士高等教育', s: '2025世界大学排名' },
      { t: '泰晤士高等教育', s: '2025世界大学排名' },
      { t: '泰晤士高等教育', s: '2025世界大学排名' }
    ];
    const schools = [
      { n: '范德堡大学', en: 'Vanderbilt University', b: 'school-vanderbilt' },
      { n: '布里斯托大学', en: 'University of Bristol', b: 'school-bristol' },
      { n: '卡尔加里大学', en: 'University of Calgary', b: 'school-calgary' }
    ];
    const lecs = [0, 1, 2, 3];
    // 顶部胶囊文案（小闪弹出后从左到右逐字打出，见 css/app.css .h2-typed）
    const pillText = '10w+留学生都在用';
    const pillTyped = [...pillText].map((ch, i) => `<span style="--i:${i}">${ch}</span>`).join('') + '<i class="h2-caret" aria-hidden="true"></i>';
    return `
    <div class="h2">
      <div class="h2-hero">
        <img class="h2-gif" src="${img('xiaoshan-peek')}" alt="小闪">
        <div class="h2-bubble">
          <div class="h2-b1">Hello,Jane Bron欢迎您使用</div>
          <div class="h2-b2"><b>闪留学</b><span class="h2-pill"><img src="${img('home-avatars')}" alt=""><b class="h2-typed" aria-label="${pillText}">${pillTyped}</b></span></div>
        </div>
      </div>
      <div class="h2-sheet">
        <div class="h2-searchrow">
          <a class="h2-search" href="#/student/college">${icon('search', 17)}<span>综合搜索</span></a>
          <button class="h2-chatbtn" onclick="SLX.go('student/ai')" aria-label="智能小闪">${icon('message', 24)}</button>
        </div>
        <div class="h2-duo">
          <a class="h2-big h2-big-white" href="#/student/college">
            <b>院校库</b>
            <p>Precision college<br>recommendation</p>
            <span class="h2-arrow">&#10230;</span>
            <img src="${img('home-building')}" alt="">
          </a>
          <a class="h2-big h2-big-dark" href="javascript:void(0)" onclick="SLX.toast('学分转化功能演示中，即将上线')">
            <b>学分转化</b>
            <p>AI intelligent<br>recommendation</p>
            <span class="h2-arrow">&#10230;</span>
            <img src="${img('home-star')}" alt="">
          </a>
        </div>
        <div class="h2-gridcard">
          <div class="h2-grid">
            ${grid.map((g) => `<a href="#/${g[2]}"><img src="${img(g[1])}" alt="">${g[0]}</a>`).join('')}
          </div>
          <div class="h2-dots"><i class="on"></i><i></i></div>
        </div>
        <a class="h2-banner" href="javascript:void(0)" onclick="SLX.toast('考虫CPA公开直播课 · 演示报名')">
          <img src="${img('home-banner')}" alt="考虫CPA公开直播课">
        </a>

        <div class="h2-sec">
          <div class="h2-sechead">
            <div class="h2-sectitle">热门排名</div>
            <a class="h2-more" href="#/student/rankings">更多${icon('right', 14)}</a>
          </div>
          ${ranks.map((r) => `
            <a class="h2-rank" href="#/student/rankings">
              <img src="${img('home-rank-badge')}" alt="">
              <div><span>${r.t}</span><b>${r.s}</b></div>
            </a>`).join('')}
        </div>

        <div class="h2-sec">
          <div class="h2-sechead">
            <div class="h2-sectitle">热门院校</div>
            <a class="h2-more" href="#/student/college">更多${icon('right', 14)}</a>
          </div>
          <div class="h2-schools">
            ${schools.map((s) => `
              <a class="h2-school" href="#/student/college">
                <div class="h2-sc"><img src="${img(s.b)}" alt=""><b>${s.n}</b><span>${s.en}</span></div>
              </a>`).join('')}
          </div>
        </div>

        <div class="h2-sec">
          <div class="h2-sechead">
            <div class="h2-sectitle">推荐案例</div>
            <a class="h2-more" href="#/student/cases">更多${icon('right', 14)}</a>
          </div>
          <a class="h2-case" href="#/student/cases">
            <div class="h2-case-top"><b>英国本科 理科工科专业</b><span>255人点赞</span></div>
            <div class="h2-case-tags"><i class="k">本科</i><i>教育学</i><i>设计与艺术应用</i></div>
            <div class="h2-case-score"><em>GPA:</em> 3.5 <em style="margin-left:8px">雅思:</em> 0.0</div>
            <div class="h2-case-cards">
              <div class="h2-case-card"><img src="${img('school-vanderbilt')}" alt=""><b>范德堡大学</b><span>本科申请</span></div>
              <div class="h2-case-card"><img src="${img('school-vanderbilt')}" alt=""><b>范德堡大学</b><span>本科申请</span></div>
            </div>
          </a>
        </div>

        <div class="h2-sec">
          <div class="h2-sechead">
            <div class="h2-sectitle">科研讲座</div>
            <a class="h2-more" href="#/student/lectures">更多${icon('right', 14)}</a>
          </div>
          <div class="h2-lec">
            ${lecs.map(() => `
              <a class="h2-lec-item" href="#/student/lectures">
                <div class="h2-lec-cover">
                  <img src="${img('home-lecture')}" alt="">
                </div>
                <p>ABROAD-新闻研究-论环保对世界经济政治的影响...</p>
              </a>`).join('')}
          </div>
        </div>
        <div class="h2-bottom-pad"></div>
      </div>
    </div>`;
  };

  /* ================= 录取率测试（设计稿 2-11：引导 → 选择院校 → 选择成绩 → 正在测试 → 报告） ================= */
  SLX.quizState = SLX.quizState || { step: 'intro', school: '', degree: '本科', lang: 'IELTS', s1: '', s2: '', s3: '' };
  if (typeof SLX.quizState.step !== 'string') SLX.quizState = { step: 'intro', school: '', degree: '本科', lang: 'IELTS', s1: '', s2: '', s3: '' };
  SLX.qzHot = ['香港中文大学', '伯克利音乐学院', '范德堡大学', '牛津大学', '剑桥大学', '澳门科技大学', '麻省理工学院', '哈佛大学', '哥伦比亚大学'];
  SLX.qzShare = '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M10 5H7a2 2 0 0 0-2 2v10a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-3"/><path d="M14 4h6v6"/><path d="M20 4l-8 8"/></svg>';
  SLX.qzGo = function (step) { SLX.quizState.step = step; SLX.render(); window.scrollTo(0, 0); };
  SLX.qzPickSchool = function (name) { SLX.quizState.school = name || '范德堡大学'; SLX.quizState.step = 'score'; SLX.render(); window.scrollTo(0, 0); };
  SLX.qzSearch = function () {
    const el = document.getElementById('qz-search');
    const v = (el && el.value || '').trim();
    SLX.qzPickSchool(v || '范德堡大学');
  };
  SLX.qzSetDegree = function (d) { SLX.quizState.degree = d; SLX.quizState.lang = d === '本科' ? 'IELTS' : 'TOEFL'; SLX.render(); };
  SLX.qzSetLang = function (l) { SLX.quizState.lang = l; SLX.render(); };
  SLX.qzInput = function (k, el) { SLX.quizState[k] = el.value; };
  SLX.qzStart = function () {
    SLX.quizState.step = 'testing'; SLX.render(); window.scrollTo(0, 0);
    clearTimeout(SLX._qzT);
    SLX._qzT = setTimeout(function () { state.quizDone = true; save(); go('student/quiz-result'); }, 1600);
  };
  SLX.qzRestart = function () { SLX.quizState = { step: 'intro', school: '', degree: '本科', lang: 'IELTS', s1: '', s2: '', s3: '' }; go('student/quiz'); };

  SLX.views['student/quiz'] = function () {
    const q = SLX.quizState;
    const shareBtn = `<button class="qz-ib" onclick="SLX.toast('已复制测试链接')" aria-label="分享">${SLX.qzShare}</button>`;
    /* --- 1) 引导页 --- */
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
          <div class="qz-nav-r"><button class="qz-ib" onclick="SLX.toast('已收藏')" aria-label="收藏">${icon('heart', 22)}</button>${shareBtn}</div>
        </div>
        ${feeds.map((f) => `<img class="qz-av ${f.sm ? 'sm' : ''}" style="left:${f.l}px;top:${f.top}px" src="${SLX.img(f.av)}" alt="">` + (f.t.length ? `<div class="qz-feed" style="left:${f.tl}px;top:${f.top}px;width:${f.tw}px">${f.t.map((x) => `<span>${x}</span>`).join('')}</div>` : '')).join('')}
        <img class="qz-planet" src="${SLX.img('quiz-planet')}" alt="">
        <div class="qz-bottom">
          <div class="qz-count">有18273893人使用闪留学测试录取率</div>
          <button class="qz-cta" onclick="SLX.qzGo('pick')">立即测试</button>
        </div>
      </div>`;
    }
    /* --- 2) 选择院校 --- */
    if (q.step === 'pick') {
      return `
      <div class="qz-page qz-pickpage">
        <div class="qz-nav">
          <button class="qz-ib" onclick="SLX.qzGo('intro')" aria-label="返回">${icon('back', 24)}</button>
          <div class="qz-nav-t">选择院校</div>
          <div class="qz-nav-r">${shareBtn}</div>
        </div>
        <div class="qz-searchwrap">
          <div class="qz-search">
            <input id="qz-search" placeholder="请输入您要测试的学校" onkeydown="if(event.key==='Enter')SLX.qzSearch()">
            <button class="qz-go" onclick="SLX.qzSearch()" aria-label="搜索"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#111" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14"/><path d="M13 6l6 6-6 6"/></svg></button>
          </div>
        </div>
        <div class="qz-hot">
          <div class="qz-hot-t">大家都在测</div>
          <div class="qz-chips">${SLX.qzHot.map((n) => `<button class="qz-chip" onclick="SLX.qzPickSchool('${n}')">${n}</button>`).join('')}</div>
        </div>
      </div>`;
    }
    /* --- 3) 选择成绩 --- */
    if (q.step === 'score') {
      const isB = q.degree === '本科';
      const rowScore = isB
        ? `<div class="qz-row"><span class="qz-lb">高考总分<i>*</i></span><input class="qz-in" placeholder="满分700分" value="${esc(q.s1)}" oninput="SLX.qzInput('s1',this)"></div>
           <div class="qz-row"><span class="qz-lb">高考成绩<i>*</i></span><input class="qz-in" placeholder="满分100分" value="${esc(q.s2)}" oninput="SLX.qzInput('s2',this)"></div>`
        : `<div class="qz-row"><span class="qz-lb">学习成绩<i>*</i></span><input class="qz-in" placeholder="满分100分" value="${esc(q.s1)}" oninput="SLX.qzInput('s1',this)"></div>`;
      return `
      <div class="qz-page qz-score">
        <div class="qz-nav">
          <button class="qz-ib" onclick="SLX.qzGo('pick')" aria-label="返回">${icon('back', 24)}</button>
          <div class="qz-nav-t">选择成绩</div>
          <div class="qz-nav-r">${shareBtn}</div>
        </div>
        <div class="qz-card qz-school">
          <img class="qz-crest" src="${SLX.img('school-vanderbilt')}" alt="">
          <div class="qz-school-i"><b>${esc(q.school || '范德堡大学')}</b><span>Vanderbilt University</span></div>
          <button class="qz-switch" onclick="SLX.qzGo('pick')">切换院校 <span>▾</span></button>
        </div>
        <div class="qz-card qz-form">
          <div class="qz-row"><span class="qz-lb">申请项目<i>*</i></span>
            <span class="qz-pick" onclick="SLX.qzSetDegree('${isB ? '硕士' : '本科'}')">${q.degree} <span class="qz-chev">›</span></span>
          </div>
          ${rowScore}
          <div class="qz-row"><span class="qz-lb"><button class="qz-lang" onclick="SLX.qzSetLang('${q.lang === 'IELTS' ? 'TOEFL' : 'IELTS'}')">${q.lang} <span class="qz-chev">▾</span></button><i>*</i></span>
            <input class="qz-in" placeholder="满分${q.lang === 'IELTS' ? '9' : '120'}分" value="${esc(q.s3)}" oninput="SLX.qzInput('s3',this)">
          </div>
        </div>
        <div class="qz-note">*注释：如果您还未参加相应的考试，可以根据自身的实力评估一个大致的分数。</div>
        <button class="qz-cta qz-start" onclick="SLX.qzStart()">开始测试</button>
      </div>`;
    }
    /* --- 4) 正在测试 --- */
    return `
    <div class="qz-page qz-testing">
      <div class="qz-nav">
        <button class="qz-ib" onclick="SLX.qzGo('score')" aria-label="返回">${icon('back', 24)}</button>
        <div class="qz-nav-t"></div>
        <div class="qz-nav-r">${shareBtn}</div>
      </div>
      <div class="qz-ringwrap">
        <div class="qz-ring"><div class="qz-ring2"><div class="qz-pct">85%</div></div></div>
        <div class="qz-testing-t">正在测试中...</div>
        <div class="qz-testing-s">请稍等</div>
      </div>
    </div>`;
  };

  SLX.views['student/quiz-result'] = function () {
    const shareBtn = `<button class="qz-ib" onclick="SLX.toast('已复制测试链接')" aria-label="分享">${SLX.qzShare}</button>`;
    const tt = (s) => `<span class="qz-tt">${s}<i></i></span>`;
    const teachers = [0, 1, 2];
    const paras1 = '根据提供的信息进行初步评估，再不考虑其他补充材料，例如获奖情况，实习/工作经历，专项技能证书等内容，申请人具有一定的本科阶段成绩，语言成绩尚未充分准备。';
    const paras2 = '申请人本科成绩区间处于闪留学学历评估B4等级，语言水平处于闪留学语言评估系统的8级。在没有极具说服力的辅助材料作为申请支撑的情况下，对特定小范围的大学具有一定的申请成功率，而较高排名的院校，要求至少闪留学学历评估B2等级，语言成绩最低在6级。';
    return `
    <div class="qz-page qz-result">
      <div class="qz-nav">
        <button class="qz-ib" onclick="SLX.back()" aria-label="返回">${icon('back', 24)}</button>
        <div class="qz-nav-t"></div>
        <div class="qz-nav-r">${shareBtn}</div>
      </div>
      <div class="qz-rhead">
        <div class="qz-rtitle">录取率测试报告</div>
        <div class="qz-rsub">您的测试结果如下：</div>
      </div>
      <img class="qz-chart" src="${SLX.img('quiz-chart')}" alt="">
      <div class="qz-cards">
        <div class="qz-card qz-rcard">${tt('测试结果')}<p>${paras1}</p></div>
        <div class="qz-card qz-rcard">${tt('评估意见')}<p>${paras2}</p></div>
        <div class="qz-card qz-rcard">${tt('申请建议')}<p>1，申请人尽可能避免DIY申请，导致未能充分向意向院校录取委员会展示自身申请材料，或因材料准备欠佳被录取委员会判定为无效资料。</p><p>2，可以与闪留学教务组老师深入沟通，明确材料优化方向和补充内容，有效提升申请成功率。</p></div>
        <div class="qz-card qz-rcard qz-tcard">
          <div class="qz-tcard-t">名师推荐</div>
          ${teachers.map(() => `<a class="qz-trow" href="#/student/teachers">
            <img src="${SLX.img('quiz-teacher')}" alt="">
            <div class="qz-tinfo">
              <div class="qz-tname"><b>刘亦菲</b><span>${icon('pin', 12)}上海</span></div>
              <div class="qz-tags"><em>大神</em><span>英美院校百科全书</span><span>百强名校申请专家</span></div>
              <div class="qz-tline">擅长国家：本国本科硕士/英国本科硕士/中国...</div>
              <div class="qz-tline">擅长业务：一站式留学规划/专业选择/澳大...</div>
            </div></a>`).join('')}
        </div>
        <button class="qz-again" onclick="SLX.qzRestart()">重新测试</button>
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