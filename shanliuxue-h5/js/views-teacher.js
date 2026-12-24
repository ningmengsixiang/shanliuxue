/* 闪留学 H5 · 老师端视图（按设计稿 7-1 / 7-2 / 7-5 系列 1:1 还原）
 * 仅覆盖 teacher/home|students|student/:id|messages|me；不改动其它文件。
 * 数据：window.SLX_DATA.teacherData（只读）+ 本文件内 mock 兜底。
 */
(function () {
  'use strict';
  const D = window.SLX_DATA || {};
  const TD = D.teacherData || {};
  const { esc, icon, go, back, toast, state, save, img } = SLX;
  SLX.tmp = SLX.tmp || {};

  /* ================= 本地常量（设计稿文案 / 兜底数据） ================= */

  // 老师个人资料（7-5-1 我的页）
  const TC_ME = {
    name: '酸奶火龙果',
    avatar: 'tc-me-avatar',
    following: '0',
    followers: '1.0w'
  };

  // 首页发现流（7-2-1 老师版）
  const TC_FEED = [
    { title: '你是否向往着去国外拓宽自己的视野呢？', author: '张小花', avatar: 'tc-me-avatar', likes: 1540 },
    { title: '你是否向往着去国外拓宽自己的视野呢？', author: '张小花', avatar: 'tc-me-avatar', likes: 1540 },
    { title: '你是否向往着去国外拓宽自己的视野呢？', author: '张小花', avatar: 'tc-me-avatar', likes: 1540 },
    { title: '你是否向往着去国外拓宽自己的视野呢？', author: '张小花', avatar: 'tc-me-avatar', likes: 1540 },
    { title: '你是否向往着去国外拓宽自己的视野呢？', author: '张小花', avatar: 'tc-me-avatar', likes: 1540 },
    { title: '你是否向往着去国外拓宽自己的视野呢？', author: '张小花', avatar: 'tc-me-avatar', likes: 1540 }
  ];
  const TC_FEED_TABS = ['关注', '发现', '济宁'];

  // 学生消息预览（老师端无独立设计稿，按 teacherData.students 派生）
  const TC_MSGS = {
    s1: { last: '老师，我想先补一段科研经历，您看方向怎么选比较好？', time: '10:24', unread: 2 },
    s2: { last: '文书初稿我更新了一版，麻烦您有空帮忙看看。', time: '昨天 18:40', unread: 1 },
    s3: { last: '老师好，我目前雅思 6.5，想冲英国 G5，还有机会吗？', time: '昨天 15:02', unread: 1 },
    s4: { last: '面试通知收到了，谢谢老师这一路的指导！', time: '周一 09:12', unread: 0 }
  };

  // 学生跟进记录（数据缺失时兜底）
  const TC_FOLLOWUPS = {
    s1: [
      { time: '2026-12-22 16:30', text: '完成美英新三地联申定位沟通，确认计算机方向，建议先补一段科研或实习，文书突出量化项目经历。' },
      { time: '2026-12-20 15:30', text: '已发送文书初稿框架、推荐信材料清单与成绩单认证指引。' }
    ],
    s2: [
      { time: '2026-12-21 11:00', text: '文书初稿已收到，需强化实习中的量化成果，周五面谈逐项修改。' }
    ],
    s3: [
      { time: '2026-12-22 16:00', text: '首次沟通完成，学生意向英国 G5 教育/传媒方向，待补充雅思成绩与在校排名。' }
    ],
    s4: [
      { time: '2026-12-23 09:30', text: '申请材料已全部提交，等待面试通知；已提醒准备新加坡国立大学面试。' }
    ]
  };

  const STATUS_CLS = { '进行中': 'tc-tag-y', '待跟进': 'tc-tag-o', '新学生': 'tc-tag-g' };
  const AVATAR_COLORS = ['#FFF202', '#2EC2C8', '#FFD9C7', '#E6D9FF', '#D9F2E0'];

  /* ================= 线性图标（设计稿为 2px 描边，SLX.icon 缺的在此补齐） ================= */
  const TC_PATHS = {
    scan: '<path d="M4 8V5a1 1 0 0 1 1-1h3"/><path d="M16 4h3a1 1 0 0 1 1 1v3"/><path d="M20 16v3a1 1 0 0 1-1 1h-3"/><path d="M8 20H5a1 1 0 0 1-1-1v-3"/>',
    headset: '<path d="M4 13v-1a8 8 0 0 1 16 0v1"/><rect x="3" y="13" width="4" height="6" rx="1.6"/><rect x="17" y="13" width="4" height="6" rx="1.6"/><path d="M19 19v1a3 3 0 0 1-3 3h-3"/>',
    hexset: '<path d="M12 3.2 19.2 7.4v9.2L12 20.8 4.8 16.6V7.4z"/><circle cx="12" cy="12" r="2.6"/>',
    chatdots: '<path d="M4 5.5h16v10.5H9.5L5 19.5v-3.5H4z"/><path d="M8.6 10.8h.01M12 10.8h.01M15.4 10.8h.01"/>',
    bookmark: '<path d="M6.5 4.5h11v15l-5.5-3.6-5.5 3.6z"/>',
    idcard: '<rect x="3.2" y="5.2" width="17.6" height="13.6" rx="2.2"/><circle cx="8.6" cy="10.8" r="2"/><path d="M6.6 15.4c.4-1.2 1.1-1.8 2-1.8s1.6.6 2 1.8"/><path d="M13.4 9.8h4.6M13.4 12.6h3.4"/>',
    inbox: '<path d="M4.5 13.5 6.5 6.5h11l2 7"/><path d="M4.5 13.5V18a1.5 1.5 0 0 0 1.5 1.5h12A1.5 1.5 0 0 0 19.5 18v-4.5"/><path d="M4.5 13.5h4l1.4 2.6h4.2l1.4-2.6h4"/>',
    infoy: '<path d="M12 3.4 19 7.4v9.2L12 20.6 5 16.6V7.4z"/><path d="M12 11v4.6M12 8.2h.01"/>',
    pluscircle: '<circle cx="12" cy="12" r="8.6"/><path d="M12 8.4v7.2M8.4 12h7.2"/>',
    camera: '<path d="M4 8.5h2.6l1.6-2.4h7.6l1.6 2.4H20a1 1 0 0 1 1 1V18a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V9.5a1 1 0 0 1 1-1z"/><circle cx="12" cy="13.2" r="3.2"/>',
    heartfill: '<path d="M12 20.2s-7.6-4.7-7.6-9.8A4.2 4.2 0 0 1 12 7.4a4.2 4.2 0 0 1 7.6 3c0 5.1-7.6 9.8-7.6 9.8z"/>'
  };
  function ti(name, size, sw) {
    const filled = name === 'heartfill';
    return '<svg class="tc-ic" width="' + (size || 22) + '" height="' + (size || 22) + '" viewBox="0 0 24 24" fill="' + (filled ? 'currentColor' : 'none') + '" stroke="currentColor" stroke-width="' + (sw || 1.9) + '" stroke-linecap="round" stroke-linejoin="round">' + (TC_PATHS[name] || '') + '</svg>';
  }
  function avatar(initial, cls, idx) {
    const color = AVATAR_COLORS[(idx || 0) % AVATAR_COLORS.length];
    return '<span class="tc-avatar ' + (cls || '') + '" style="background:' + color + '">' + esc(initial || '?') + '</span>';
  }
  function students() { return TD.students || []; }

  /* ================= 全局交互（内联事件） ================= */
  SLX.tcSetFeedTab = function (t) { SLX.tmp.tcFeedTab = t; SLX.render(); };
  SLX.tcToggleLike = function (i) {
    state.tcLikes = state.tcLikes || {};
    state.tcLikes[i] = !state.tcLikes[i];
    save();
    SLX.render();
  };
  SLX.tcFilterStudents = function (v) {
    const q = (v || '').trim().toLowerCase();
    document.querySelectorAll('[data-tcstudent]').forEach(function (node) {
      const hay = (node.getAttribute('data-hay') || '').toLowerCase();
      node.style.display = (!q || hay.indexOf(q) >= 0) ? '' : 'none';
    });
  };
  SLX.tcSwitchStudent = function () {
    state.role = 'student';
    save();
    go('student/me');
  };
  SLX.tcLogout = function () {
    state.loggedIn = false;
    save();
    go('login');
  };
  // 原型演示开关：直接切换老师端 未认证引导 / 已认证 两种预览状态
  SLX.tcSetVerified = function (v) {
    state.teacherVerified = !!v;
    save();
    SLX.render();
    toast(state.teacherVerified ? '已切换为「已认证」预览' : '已切换为「未认证引导」预览');
  };

  /* ================= B1. 圈子：未认证引导（7-1-1）/ 已认证发现流（7-2-1） ================= */
  // kind = 'wait' → 7-1-1 未提交资料-2（灯泡插画 + 敬请期待…，用于 AI 小闪未认证态）
  function guideHTML(kind) {
    if (kind === 'wait') {
      return `
      <div class="tc-guide tc-guide-wait">
        <img class="tc-guide-img" src="${img('tc-wait-illust')}" alt="敬请期待">
        <div class="tc-guide-title tc-guide-title-wait">敬请期待...</div>
      </div>`;
    }
    return `
    <div class="tc-guide">
      <img class="tc-guide-img" src="${img('tc-auth-illust')}" alt="认证引导">
      <div class="tc-guide-title">您还为进行认证！</div>
      <p class="tc-guide-desc">您提交资料并实名认证成功后，方可查看闪留学教师相关内容</p>
      <button class="tc-btn tc-btn-y tc-guide-btn" onclick="SLX.tcOpenCert('cert')">去认证</button>
    </div>`;
  }
  SLX.tcGuideHTML = guideHTML;
  function isVerified() { return state.teacherVerified === true; }

  function feedHTML() {
    const tab = SLX.tmp.tcFeedTab || '发现';
    const likes = state.tcLikes || {};
    return `
    <div class="tc-feed">
      <div class="tc-feed-bar">
        <button class="tc-iconbtn" aria-label="搜索" onclick="SLX.toast('搜索功能演示')">${icon('search', 23)}</button>
        <div class="tc-tabs">
          ${TC_FEED_TABS.map(function (t) {
            return `<button class="tc-tab ${tab === t ? 'on' : ''}" onclick="SLX.tcSetFeedTab('${t}')">${t}</button>`;
          }).join('')}
        </div>
        <button class="tc-plus" aria-label="发布" onclick="SLX.toast('发布动态（演示）')">${icon('plus', 20)}</button>
      </div>
      <div class="tc-grid">
        ${TC_FEED.map(function (p, i) {
          const liked = !!likes[i];
          return `
          <article class="tc-card" onclick="SLX.toast('动态详情（演示）')">
            <div class="tc-card-img"><img src="${img('tc-feed-photo')}" alt="毕业季"></div>
            <h3 class="tc-card-title">${esc(p.title)}</h3>
            <div class="tc-card-meta">
              <img class="tc-card-avatar" src="${img(p.avatar)}" alt="">
              <span class="tc-card-name">${esc(p.author)}</span>
              <span class="tc-card-like ${liked ? 'on' : ''}" onclick="event.stopPropagation();SLX.tcToggleLike(${i})">
                ${liked ? ti('heartfill', 16) : icon('heart', 17)}
                <b>${p.likes + (liked ? 1 : 0)}</b>
              </span>
            </div>
          </article>`;
        }).join('')}
      </div>
      <div class="tc-feed-end">— 已经到底啦 —</div>
    </div>`;
  }

  SLX.views['teacher/home'] = function () {
    if (!isVerified()) return guideHTML();
    return feedHTML();
  };

  /* ================= B1.1 AI小闪（7-3-1）：未认证 → 敬请期待（7-1-1 未提交资料-2）；已认证 → 复用 AI 小闪页 ================= */
  SLX.views['teacher/ai'] = function (params) {
    if (!isVerified()) return guideHTML('wait');
    const v = SLX.views['student/ai'];
    const html = v ? v(params || {}) : '';
    // 老师端内不跳学生端路由：搜索 / 推荐学校改为演示提示
    return html
      .replace(/SLX\.go\('student\/search'\)/g, "SLX.toast('搜索功能演示')")
      .replace(/href="#\/student\/university\/u6"/g, 'onclick="SLX.toast(\'院校详情（演示）\')"');
  };

  /* ================= B2. 我的学生 ================= */
  SLX.views['teacher/students'] = function () {
    if (!isVerified()) return guideHTML();
    const list = students();
    const st = TD.stats || {};
    return `
    <div class="tc-page">
      <header class="tc-stu-head">
        <div class="tc-head-row">
          <h1 class="tc-h1">我的学生</h1>
          <span class="tc-count-pill">${list.length} 人</span>
        </div>
        <div class="tc-search">
          ${icon('search', 18)}
          <input id="tc-stu-q" placeholder="按学生姓名 / 院校 / 目标搜索" oninput="SLX.tcFilterStudents(this.value)">
        </div>
        <div class="tc-stats">
          <div class="tc-stat"><b>${st.today != null ? st.today : 0}</b><span>今日咨询</span></div>
          <div class="tc-stat"><b>${st.week != null ? st.week : 0}</b><span>本周学生</span></div>
          <div class="tc-stat"><b class="tc-red">${st.unread != null ? st.unread : 0}</b><span>未读消息</span></div>
        </div>
      </header>
      <div class="tc-list">
        ${list.length ? list.map(function (s, i) {
          return `
          <div class="tc-stu-card" data-tcstudent data-hay="${esc(s.name + ' ' + (s.school || '') + ' ' + (s.target || '') + ' ' + (s.stage || ''))}"
               onclick="SLX.go('teacher/student/${s.id}')">
            <div class="tc-stu-top">
              ${avatar(s.avatar, 'tc-avatar-lg', i)}
              <div class="tc-stu-info">
                <div class="tc-stu-name-row">
                  <b>${esc(s.name)}</b>
                  <span class="tc-tag ${STATUS_CLS[s.status] || 'tc-tag'}">${esc(s.status || '进行中')}</span>
                </div>
                <div class="tc-stu-sub ellipsis">${esc(s.school || '')} · ${esc(s.target || '')}</div>
              </div>
              ${icon('right', 18)}
            </div>
            <div class="tc-progress-row">
              <span class="tc-stage">${esc(s.stage || '申请中')}</span>
              <div class="tc-bar"><i style="width:${s.progress || 0}%"></i></div>
              <em>${s.progress || 0}%</em>
            </div>
            <div class="tc-next">${icon('clock', 13)}<span>下次预约：${esc(s.next || '待安排')}</span></div>
          </div>`;
        }).join('') : `
          <div class="tc-empty">
            <img src="${img('tc-wait-illust')}" alt="">
            <p>暂无匹配的学生</p>
          </div>`}
      </div>
    </div>`;
  };

  /* ================= B2.1 学生详情 ================= */
  SLX.views['teacher/student/:id'] = function (params) {
    if (!isVerified()) return guideHTML();
    const s = students().filter(function (x) { return x.id === params.id; })[0];
    if (!s) {
      return `<div class="tc-page">${SLX.nav('学生详情')}
        <div class="tc-empty"><p>未找到该学生</p>
        <button class="tc-btn tc-btn-y" onclick="SLX.go('teacher/students')">返回学生列表</button></div></div>`;
    }
    const records = TC_FOLLOWUPS[s.id] || [{ time: '近期', text: '已建立学生档案，待补充跟进记录。' }];
    return `
    <div class="tc-page tc-detail">
      ${SLX.nav('学生详情')}
      <div class="tc-detail-body">
        <section class="tc-profile-card">
          <div class="tc-stu-top">
            ${avatar(s.avatar, 'tc-avatar-xl', 0)}
            <div class="tc-stu-info">
              <div class="tc-stu-name-row">
                <b class="tc-name-lg">${esc(s.name)}</b>
                <span class="tc-tag ${STATUS_CLS[s.status] || 'tc-tag'}">${esc(s.status || '进行中')}</span>
              </div>
              <div class="tc-stu-sub">${esc(s.school || '')}</div>
              <div class="tc-stu-sub">目标：${esc(s.target || '')}</div>
            </div>
          </div>
          <div class="tc-divider"></div>
          <div class="tc-kv"><span>当前阶段</span><b>${esc(s.stage || '—')}</b></div>
          <div class="tc-kv"><span>申请进度</span><b>${s.progress || 0}%</b></div>
          <div class="tc-bar tc-bar-lg"><i style="width:${s.progress || 0}%"></i></div>
          <div class="tc-kv"><span>下次预约</span><b>${esc(s.next || '待安排')}</b></div>
        </section>

        <section class="tc-timeline-card">
          <h3 class="tc-sec-title">跟进记录</h3>
          <div class="tc-timeline">
            ${records.map(function (r, i) {
              return `
              <div class="tc-tl-item ${i < records.length - 1 ? 'is-last' : ''}">
                <span class="tc-tl-dot"></span>
                <div class="tc-tl-body">
                  <div class="tc-tl-time">${esc(r.time)}</div>
                  <div class="tc-tl-text">${esc(r.text)}</div>
                </div>
              </div>`;
            }).join('')}
          </div>
        </section>

        <div class="tc-actions">
          <button class="tc-btn tc-btn-ghost" onclick="SLX.toast('已记录跟进（演示）')">${icon('edit', 17)} 记录跟进</button>
          <button class="tc-btn tc-btn-y" onclick="SLX.toast('已发起沟通（演示）')">${icon('chat', 17)} 联系学生</button>
        </div>
      </div>
    </div>`;
  };

  /* ================= B3. 消息 ================= */
  SLX.views['teacher/messages'] = function () {
    if (!isVerified()) return guideHTML();
    const list = students();
    const unread = list.reduce(function (n, s) { return n + ((TC_MSGS[s.id] || {}).unread || 0); }, 0);
    return `
    <div class="tc-page">
      <header class="tc-msg-head">
        <h1 class="tc-h1">消息</h1>
        <span class="tc-msg-sub">${unread ? unread + ' 条未读消息' : '学生咨询与沟通记录'}</span>
      </header>
      <div class="tc-msg-list">
        ${list.length ? list.map(function (s, i) {
          const m = TC_MSGS[s.id] || { last: '暂无新消息', time: '', unread: 0 };
          return `
          <a class="tc-msg-row" href="#/teacher/student/${s.id}">
            ${avatar(s.avatar, 'tc-avatar-lg', i)}
            <div class="tc-msg-body">
              <div class="tc-msg-top">
                <b>${esc(s.name)}</b>
                <span class="tc-msg-time">${esc(m.time)}</span>
              </div>
              <div class="tc-msg-bottom">
                <span class="ellipsis">${esc(m.last)}</span>
                ${m.unread ? '<i class="tc-badge">' + m.unread + '</i>' : ''}
              </div>
            </div>
          </a>`;
        }).join('') : `
          <div class="tc-empty"><img src="${img('tc-wait-illust')}" alt=""><p>暂无消息</p></div>`}
      </div>
    </div>`;
  };

  /* ================= B4. 我的（7-5-1 老师版） ================= */
  function meCell(ic, label, onclick, extra) {
    return `
    <button class="tc-me-cell" onclick="${onclick}">
      <span class="tc-me-ic">${ti(ic, 24)}</span>
      <span class="tc-me-label">${esc(label)}</span>
      ${extra || ''}
      ${icon('right', 18)}
    </button>`;
  }

  SLX.views['teacher/me'] = function () {
    const p = state.tcProfile || {};
    const name = p.name || TC_ME.name;
    return `
    <div class="tc-me-page">
      <header class="tc-me-head">
        <div class="tc-me-top">
          <button class="tc-iconbtn" aria-label="扫码" onclick="SLX.toast('扫一扫（演示）')">${ti('scan', 24)}</button>
          <div class="tc-me-top-actions">
            <button class="tc-iconbtn" aria-label="客服" onclick="SLX.toast('客服电话：18953733669（工作日 9:00-17:00）')">${ti('headset', 24)}</button>
            <button class="tc-iconbtn" aria-label="设置" onclick="SLX.toast('账号设置（演示）')">${ti('hexset', 24)}</button>
            <button class="tc-iconbtn" aria-label="消息" onclick="SLX.go('teacher/messages')">${ti('chatdots', 24)}</button>
          </div>
        </div>
        <div class="tc-me-profile">
          <img class="tc-me-avatar" src="${img(TC_ME.avatar)}" alt="">
          <div class="tc-me-id">
            <div class="tc-me-name">${esc(name)}</div>
            <div class="tc-me-fans">关注 ${TC_ME.following}　粉丝 ${TC_ME.followers}</div>
          </div>
          <button class="tc-me-home" onclick="SLX.toast('个人主页（演示）')">个人主页 ${icon('right', 16)}</button>
        </div>
      </header>

      <section class="tc-me-card">
        ${meCell('bookmark', '基本资料', "SLX.tcOpenCert('profile')")}
        ${meCell('idcard', '认证中心', "SLX.tcOpenCert('center')", isVerified() ? '<span class="tc-me-cert">已认证</span>' : '<span class="tc-me-cert tc-me-cert-go">去认证</span>')}
        ${meCell('inbox', '邀请好友', "SLX.toast('邀请好友链接已复制（演示）')")}
        ${meCell('infoy', '关于我们', "SLX.tcOpenCert('about')")}
      </section>

      <section class="tc-preview">
        <div class="tc-preview-head">
          <b>原型演示 · 预览身份</b>
          <span>切换老师端未认证 / 已认证两种状态</span>
        </div>
        <div class="tc-preview-seg" role="tablist">
          <button class="tc-preview-opt ${!isVerified() ? 'on' : ''}" data-verified="0" onclick="SLX.tcSetVerified(false)">未认证引导</button>
          <button class="tc-preview-opt ${isVerified() ? 'on' : ''}" data-verified="1" onclick="SLX.tcSetVerified(true)">已认证</button>
        </div>
        <div class="tc-preview-foot">
          <span>「我的学生」演示数据被改乱后可一键恢复 7 条种子</span>
          <button class="tc-preview-reset" onclick="SLX.tcResetAppts()">重置演示数据</button>
        </div>
      </section>

      <div class="tc-me-actions">
        <button class="tc-btn tc-btn-y tc-btn-block" onclick="SLX.tcSwitchStudent()">${icon('users', 18)} 切换回学生身份</button>
        <button class="tc-btn tc-btn-ghost tc-btn-block tc-logout" onclick="SLX.tcLogout()">${icon('logout', 18)} 退出登录</button>
      </div>
      <div class="tc-me-version">闪留学老师端 · 演示版 V1.0</div>
    </div>`;
  };

  /* ================= 浮层：基本资料 / 认证中心 / 实名认证 / 关于我们 ================= */
  SLX.tcCloseLayer = function () {
    const el = document.getElementById('tc-layer');
    if (el) el.remove();
  };
  window.addEventListener('hashchange', SLX.tcCloseLayer);

  const TC_PROFILE_FIELDS = [
    { k: 'name', label: '姓名', val: '马小花' },
    { k: 'edu', label: '教育经历', ph: '请输入您的毕业院校', req: 1 },
    { k: 'city', label: '所在城市', ph: '请选择您所在的城市', req: 1, select: 1 },
    { k: 'email', label: '邮箱', val: 'helen10qxx@163.com', req: 1 },
    { k: 'years', label: '从业时间', ph: '请选择您的开始从业时间', req: 1, select: 1 },
    { k: 'title', label: '教师职称', val: '暂无', select: 1 },
    { k: 'stage', label: '擅长阶段', ph: '多选', select: 1 },
    { k: 'schools', label: '擅长院校', ph: '多选', select: 1 },
    { k: 'business', label: '擅长业务', ph: '多选', select: 1 },
    { k: 'intro', label: '个人介绍', val: '哈哈哈哈哈哈哈哈哈哈', textarea: 1 }
  ];

  function fieldHTML(f) {
    const req = f.req ? '<i class="tc-req">*</i>' : '';
    const val = esc(f.val || '');
    if (f.textarea) {
      return `
      <div class="tc-form-row tc-form-col">
        <label>${esc(f.label)}${req}</label>
        <textarea class="tc-input tc-textarea" data-k="${f.k}" placeholder="${esc(f.ph || '')}">${val}</textarea>
      </div>`;
    }
    if (f.select) {
      return `
      <button type="button" class="tc-form-row tc-form-select" onclick="SLX.toast('请选择${esc(f.label)}（演示）')">
        <label>${esc(f.label)}${req}</label>
        <span class="tc-form-val ${f.val ? '' : 'ph'}">${esc(f.val || f.ph || '请选择')}</span>
        ${icon('right', 16)}
      </button>`;
    }
    return `
    <div class="tc-form-row">
      <label>${esc(f.label)}${req}</label>
      <input class="tc-input" data-k="${f.k}" value="${val}" placeholder="${esc(f.ph || '')}">
    </div>`;
  }

  function certCenterHTML() {
    const verified = isVerified();
    return `
    <div class="tc-layer-nav">
      <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
      <div class="tc-nav-title">认证中心</div>
      <div class="tc-nav-right"></div>
    </div>
    <div class="tc-layer-body">
      <section class="tc-cert-card">
        <button class="tc-cert-row" onclick="SLX.tcOpenCert('realname')">
          <span class="tc-cert-ic">${ti('idcard', 26)}</span>
          <span class="tc-cert-txt">
            <b>实名认证</b>
            <em>身份认证 / 活体认证</em>
          </span>
          ${verified ? '<span class="tc-cert-status done">已认证</span>' : '<span class="tc-cert-status go">去认证</span>'}
        </button>
        <div class="tc-cert-line"></div>
        <button class="tc-cert-row" onclick="SLX.toast('学历证书上传（演示）')">
          <span class="tc-cert-ic">${ti('inbox', 26)}</span>
          <span class="tc-cert-txt">
            <b>学历认证</b>
            <em>学历 / 证书等职业资格</em>
          </span>
          <span class="tc-cert-status go">去认证</span>
        </button>
      </section>
      <p class="tc-cert-tip">根据监管要求，身份证与学历照片仅用于平台认证。</p>
    </div>`;
  }

  function realnameHTML() {
    return `
    <div class="tc-layer-nav">
      <button class="tc-nav-back" onclick="SLX.tcOpenCert('cert')">${icon('back', 24)}</button>
      <div class="tc-nav-title">实名认证</div>
      <div class="tc-nav-right"></div>
    </div>
    <div class="tc-layer-body">
      <div class="tc-upload-tip">上传身份证　<span>拍摄要求</span></div>
      <p class="tc-upload-note">根据监管要求身份证照片仅用于实名认证</p>
      <div class="tc-upload-boxes">
        <button class="tc-upload-box" onclick="SLX.toast('请上传身份证头像面（演示）')">
          ${ti('camera', 26)}<span>点击上传</span><em>身份证头像面</em>
        </button>
        <button class="tc-upload-box" onclick="SLX.toast('请上传身份证国徽面（演示）')">
          ${ti('camera', 26)}<span>点击上传</span><em>身份证国徽面</em>
        </button>
      </div>
      <section class="tc-form-card tc-mt16">
        <div class="tc-form-row"><label>真实姓名</label><input class="tc-input" value="马小花" data-k="rnName"></div>
        <div class="tc-form-row"><label>证件号码</label><input class="tc-input" value="370812199101213429" data-k="rnNo"></div>
        <div class="tc-form-row"><label>有效期限</label><input class="tc-input" value="2012.10.14-2032.10.14" data-k="rnDate"></div>
      </section>
      <p class="tc-warn">*请确认身份信息，如有误请重新上传</p>
      <button class="tc-btn tc-btn-y tc-btn-block tc-mt16" onclick="SLX.tcSubmitCert()">提交审核</button>
    </div>`;
  }

  /* 7-1-3 之后：老师活体检测（PRD Q15：老师实名 = 身份证 OCR + 第三方活体检测） */
  function livenessHTML() {
    return `
    <div class="tc-layer-nav">
      <button class="tc-nav-back" onclick="SLX.tcOpenCert('realname')">${icon('back', 24)}</button>
      <div class="tc-nav-title">活体认证</div>
      <div class="tc-nav-right"></div>
    </div>
    <div class="tc-layer-body tc-live-body">
      <div class="tc-live-ring" id="tc-live-ring">
        <span class="tc-live-ring-in"><i class="tc-live-face">${SLX.icon('user', 64)}</i></span>
      </div>
      <div class="tc-live-title" id="tc-live-title">请正对屏幕，完成人脸识别</div>
      <p class="tc-live-desc" id="tc-live-desc">点击下方按钮开始活体检测，检测由第三方人脸识别服务完成</p>
      <ul class="tc-live-tips">
        <li><b>1</b><span>保持光线充足，摘下口罩、帽子与墨镜</span></li>
        <li><b>2</b><span>跟随提示依次完成「眨眼 / 张嘴 / 左右摇头」</span></li>
        <li><b>3</b><span>检测过程中请将面部置于取景框内，勿离开屏幕</span></li>
      </ul>
      <button class="tc-btn tc-btn-y tc-btn-block tc-live-btn" id="tc-live-btn" onclick="SLX.tcStartLiveness()">开始活体检测</button>
      <p class="tc-live-safe">${icon('shield', 14)} 您的面部信息仅用于本次身份核验，不作他用</p>
    </div>`;
  }

  /* 演示提交成功页：资料提交 + 活体通过 → 确认已认证 */
  function submittedHTML() {
    return `
    <div class="tc-layer-nav">
      <div class="tc-nav-back"></div>
      <div class="tc-nav-title">认证结果</div>
      <div class="tc-nav-right"></div>
    </div>
    <div class="tc-layer-body tc-done-body">
      <div class="tc-done-badge">${icon('check', 54)}</div>
      <div class="tc-done-title">提交成功</div>
      <p class="tc-done-desc">您的资料与活体检测均已通过（原型演示：审核即时通过），教师身份已认证，现可查看闪留学教师相关内容。</p>
      <section class="tc-done-card">
        <div class="tc-done-row"><span>认证类型</span><b>教师实名认证</b></div>
        <div class="tc-done-row"><span>身份证 OCR</span><b>已通过</b></div>
        <div class="tc-done-row"><span>活体检测</span><b>已通过</b></div>
        <div class="tc-done-row"><span>认证状态</span><b class="tc-done-ok">已认证</b></div>
      </section>
      <button class="tc-btn tc-btn-y tc-btn-block tc-mt16" onclick="SLX.tcDoneCert()">进入老师端</button>
    </div>`;
  }

  function basicFormHTML(mode) {
    const isProfile = mode === 'profile';
    const btn = isProfile ? '提交修改' : '下一步';
    return `
    <div class="tc-layer-nav">
      <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
      <div class="tc-nav-title">基本资料</div>
      <div class="tc-nav-right"></div>
    </div>
    <div class="tc-layer-body">
      <section class="tc-form-card">
        ${TC_PROFILE_FIELDS.map(fieldHTML).join('')}
      </section>
      <button class="tc-btn tc-btn-y tc-btn-block tc-mt16" onclick="SLX.tcNextBasic('${mode}')">${btn}</button>
    </div>`;
  }

  function aboutHTML() {
    return `
    <div class="tc-layer-nav">
      <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
      <div class="tc-nav-title">关于我们</div>
      <div class="tc-nav-right"></div>
    </div>
    <div class="tc-layer-body">
      <section class="tc-about-card">
        <div class="tc-about-row"><span>版本</span><b>闪留学 V1.0</b></div>
        <div class="tc-about-row"><span>客服电话</span><b>18953733669</b></div>
        <div class="tc-about-row"><span>工作日</span><b>9:00 - 17:00</b></div>
      </section>
      <div class="tc-about-links">
        <button class="tc-about-link" onclick="SLX.toast('《闪留学》用户协议（演示）')">《闪留学》用户协议</button>
        <button class="tc-about-link" onclick="SLX.toast('《闪留学》隐私政策（演示）')">《闪留学》隐私政策</button>
      </div>
    </div>`;
  }

  SLX.tcOpenCert = function (mode) {
    SLX.tcCloseLayer();
    const layer = document.createElement('div');
    layer.id = 'tc-layer';
    layer.className = 'tc-layer-mask';
    layer.innerHTML = '<div class="tc-layer">' +
      (mode === 'center' ? certCenterHTML()
        : mode === 'realname' ? realnameHTML()
        : mode === 'liveness' ? livenessHTML()
        : mode === 'submitted' ? submittedHTML()
        : mode === 'about' ? aboutHTML()
        : basicFormHTML(mode || 'cert')) +
      '</div>';
    document.body.appendChild(layer);
  };

  SLX.tcNextBasic = function (mode) {
    if (mode === 'profile') {
      const nameEl = document.querySelector('#tc-layer [data-k="name"]');
      state.tcProfile = Object.assign({}, state.tcProfile || {}, { name: nameEl ? nameEl.value : TC_ME.name });
      save();
      SLX.tcCloseLayer();
      toast('基本资料已提交修改（演示）');
      SLX.render();
      return;
    }
    // 认证流程：基本资料（7-1-2）→ 实名认证（7-1-3）
    SLX.tcOpenCert('realname');
  };

  // 7-1-3 提交审核 → 老师活体检测
  SLX.tcSubmitCert = function () {
    SLX.tcOpenCert('liveness');
  };

  // 开始活体检测（原型演示：1.8s 进度后视为通过）
  SLX.tcStartLiveness = function () {
    if (SLX.tmp.tcLivenessBusy) return;
    SLX.tmp.tcLivenessBusy = true;
    const ring = document.getElementById('tc-live-ring');
    const btn = document.getElementById('tc-live-btn');
    const title = document.getElementById('tc-live-title');
    const desc = document.getElementById('tc-live-desc');
    if (ring) ring.classList.add('scanning');
    if (btn) { btn.classList.add('disabled'); btn.textContent = '检测中…'; }
    if (title) title.textContent = '请跟随提示完成动作…';
    if (desc) desc.textContent = '正在识别：眨眼 → 张嘴 → 左右摇头';
    setTimeout(function () { SLX.tcFinishCert(); }, 1800);
  };

  // 活体通过 → 提交成功页（此步即置为已认证）
  SLX.tcFinishCert = function () {
    SLX.tmp.tcLivenessBusy = false;
    state.teacherVerified = true;
    save();
    SLX.tcOpenCert('submitted');
  };

  // 成功页「进入老师端」
  SLX.tcDoneCert = function () {
    SLX.tcCloseLayer();
    toast('认证成功，已解锁老师端全部功能（演示）');
    // 若当前 hash 已是 teacher/home，不会触发 hashchange，需要手动重渲染切换到已认证态
    if (location.hash === '#/teacher/home') SLX.render(); else go('teacher/home');
  };
})();
