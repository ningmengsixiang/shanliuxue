/* 闪留学 H5 · 应用壳：状态 / 路由 / 公共组件 / 图标 */
(function () {
  const SLX = (window.SLX = window.SLX || {});
  SLX.views = SLX.views || {};

  /* ---------- 状态 ---------- */
  const KEY = 'slx_h5_state_v1';
  const defaults = { loggedIn: false, agreed: false, role: 'student', favorites: [], choices: [], liked: {}, postsExtra: [], quizDone: false, booked: [], myPostLikes: {}, teacherVerified: false };
  let saved = {};
  try { saved = JSON.parse(localStorage.getItem(KEY) || '{}'); } catch (e) { saved = {}; }
  SLX.state = Object.assign({}, defaults, saved);
  SLX.save = function () { try { localStorage.setItem(KEY, JSON.stringify(SLX.state)); } catch (e) {} };

  /* ---------- 工具 ---------- */
  SLX.esc = function (s) { return String(s == null ? '' : s).replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c])); };
  SLX.uid = function (u) { const d = (window.SLX_DATA.universities || []).find((x) => x.id === u); return d || null; };
  SLX.mid = function (m) { return (window.SLX_DATA.majors || []).find((x) => x.id === m); };
  SLX.scrollMem = {};
  SLX._back = false;
  SLX.go = function (path) { SLX._back = false; location.hash = '#/' + String(path).replace(/^#\//, ''); window.scrollTo(0, 0); };
  SLX.back = function () { SLX._back = true; if (history.length > 1) history.back(); else SLX.go(SLX.state.role + '/home'); };
  SLX.delay = function (ms) { return new Promise((r) => setTimeout(r, ms)); };
  SLX.toast = function (msg, type) {
    let el = document.getElementById('slx-toast');
    if (!el) { el = document.createElement('div'); el.id = 'slx-toast'; document.body.appendChild(el); }
    el.textContent = msg; el.className = 'toast show' + (type ? ' toast-' + type : '');
    clearTimeout(SLX._tt); SLX._tt = setTimeout(() => { el.className = 'toast' + (type ? ' toast-' + type : ''); }, 1800);
  };
  SLX.toastOk = function (msg) { SLX.toast(msg, 'ok'); };
  SLX.toastErr = function (msg) { SLX.toast(msg, 'err'); };

  /* ---------- 演示数据重置（「我的」页 / 老师端「重置演示数据」统一入口） ---------- */
  SLX.STATE_KEY = KEY;
  SLX.resetDemoData = function () {
    try { localStorage.removeItem(KEY); } catch (e) {}
    SLX.state = Object.assign({}, defaults);
    SLX.tmp = {};
    location.hash = '#/login';
    location.reload();
  };
  SLX.resetDemo = function (opts) {
    opts = opts || {};
    SLX.confirm({
      title: opts.title || '重置演示数据',
      text: opts.text || '将清空本机保存的登录态、收藏、发帖、评论、订单、预约等全部演示数据，并回到登录页重新开始演示。',
      okText: '确认重置', cancelText: '再想想', danger: true,
      onOk: SLX.resetDemoData
    });
  };

  /* ---------- 通用浮层：居中弹窗 / 底部选择面板 / 二次确认 ---------- */
  SLX.closeModal = function () {
    const el = document.getElementById('slx-modal');
    if (el && el.parentNode) el.parentNode.removeChild(el);
  };
  SLX.modal = function (inner, opt) {
    opt = opt || {};
    SLX.closeModal();
    const wrap = document.createElement('div');
    wrap.id = 'slx-modal';
    wrap.className = 'slx-mask' + (opt.sheet ? ' is-sheet' : ' is-center');
    wrap.innerHTML = '<div class="slx-dialog' + (opt.sheet ? ' slx-dialog-sheet' : '') + '" role="dialog" aria-modal="true">' + inner + '</div>';
    wrap.addEventListener('click', function (e) { if (e.target === wrap && opt.maskClose !== false) SLX.closeModal(); });
    document.body.appendChild(wrap);
    return wrap;
  };
  SLX.confirm = function (o) {
    o = o || {};
    const wrap = SLX.modal(
      '<div class="slx-confirm">' +
        (o.title ? '<h3>' + SLX.esc(o.title) + '</h3>' : '') +
        (o.text ? '<p>' + SLX.esc(o.text) + '</p>' : '') +
        '<div class="slx-confirm-act">' +
          '<button type="button" class="btn btn-ghost slx-c-cancel">' + SLX.esc(o.cancelText || '取消') + '</button>' +
          '<button type="button" class="btn ' + (o.danger ? 'btn-danger' : 'btn-primary') + ' slx-c-ok">' + SLX.esc(o.okText || '确定') + '</button>' +
        '</div>' +
      '</div>'
    );
    wrap.querySelector('.slx-c-cancel').onclick = function () { SLX.closeModal(); if (o.onCancel) o.onCancel(); };
    wrap.querySelector('.slx-c-ok').onclick = function () { SLX.closeModal(); if (o.onOk) o.onOk(); };
    return wrap;
  };
  SLX.sheet = function (o) {
    o = o || {};
    const list = o.items || [];
    const html = '<div class="slx-sheet">' +
      (o.title ? '<div class="slx-sheet-t">' + SLX.esc(o.title) + '</div>' : '') +
      '<div class="slx-sheet-list">' + list.map(function (it, i) {
        return '<button type="button" class="slx-sheet-item' + (it.danger ? ' danger' : '') + (it.active ? ' active' : '') + '" data-i="' + i + '">' +
          '<b>' + SLX.esc(it.label) + '</b>' + (it.desc ? '<span>' + SLX.esc(it.desc) + '</span>' : '') + '</button>';
      }).join('') + '</div>' +
      '<button type="button" class="btn btn-ghost btn-block slx-sheet-cancel">取消</button>' +
    '</div>';
    const wrap = SLX.modal(html, { sheet: true });
    wrap.querySelectorAll('.slx-sheet-item').forEach(function (btn) {
      btn.onclick = function () {
        const it = list[+btn.getAttribute('data-i')];
        SLX.closeModal();
        if (it.onClick) it.onClick(); else if (o.onPick) o.onPick(it.value, it);
      };
    });
    wrap.querySelector('.slx-sheet-cancel').onclick = SLX.closeModal;
    return wrap;
  };
  SLX.copy = function (text, tip) {
    const t = String(text == null ? '' : text);
    const done = function () { SLX.toast(tip || '已复制到剪贴板', 'ok'); };
    try {
      if (navigator.clipboard && navigator.clipboard.writeText) { navigator.clipboard.writeText(t).then(done, done); return; }
    } catch (e) {}
    try {
      const ta = document.createElement('textarea'); ta.value = t; ta.style.position = 'fixed'; ta.style.opacity = '0';
      document.body.appendChild(ta); ta.select(); document.execCommand('copy'); ta.remove();
    } catch (e) {}
    done();
  };
  SLX.emptyHTML = function (o) {
    o = o || {};
    return '<div class="slx-empty">' +
      (o.icon ? '<div class="slx-empty-ic">' + SLX.icon(o.icon, 28) + '</div>' : '') +
      '<b>' + SLX.esc(o.title || '暂无内容') + '</b>' +
      (o.desc ? '<p>' + SLX.esc(o.desc) + '</p>' : '') + '</div>';
  };
  SLX.fav = function (id) { const a = SLX.state.favorites; const i = a.indexOf(id); if (i >= 0) a.splice(i, 1); else a.push(id); SLX.save(); };
  SLX.isFav = function (id) { return SLX.state.favorites.indexOf(id) >= 0; };
  SLX.choice = function (id) { const a = SLX.state.choices; const i = a.indexOf(id); if (i >= 0) a.splice(i, 1); else a.push(id); SLX.save(); };
  SLX.isChoice = function (id) { return SLX.state.choices.indexOf(id) >= 0; };
  SLX.like = function (id) { SLX.state.liked[id] = !SLX.state.liked[id]; SLX.save(); };
  SLX.ripple = function (e) {};

  /* ---------- 图标（内联 SVG，线性 2px） ---------- */
  const P = {
    home: '<path d="M3 10.5 12 3l9 7.5V21H3z"/><path d="M9 21v-6h6v6"/>',
    school: '<path d="M3 9 12 4l9 5v11H3z"/><path d="M8 20v-6h8v6"/><path d="M12 4v4"/>',
    chat: '<path d="M4 5h16v11H9l-5 4z"/><path d="M8 9h8M8 12h5"/>',
    message: '<path d="M21 12a8 8 0 0 1-8 8H4l2.5-3.5A8 8 0 1 1 21 12z"/><path d="M8.5 12h.01M12 12h.01M15.5 12h.01"/>',
    user: '<circle cx="12" cy="8" r="4"/><path d="M4 21c0-4 3.6-6 8-6s8 2 8 6"/>',
    users: '<circle cx="9" cy="8" r="3.5"/><path d="M2 20c0-3.5 3-5 7-5s7 1.5 7 5"/><circle cx="17.5" cy="8.5" r="2.8"/><path d="M15.6 15.3c2.6.3 5.4 1.6 5.4 4.7"/>',
    back: '<path d="M15 4 7 12l8 8"/>',
    right: '<path d="M9 4l8 8-8 8"/>',
    down: '<path d="M5 8l7 7 7-7"/>',
    search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/>',
    heart: '<path d="M12 20s-7.5-4.6-7.5-9.7A4.3 4.3 0 0 1 12 7.6a4.3 4.3 0 0 1 7.5 2.7C19.5 15.4 12 20 12 20z"/>',
    star: '<path d="m12 3 2.8 5.8 6.2.9-4.5 4.4 1 6.3L12 17.6 6.5 20.4l1-6.3L3 9.7l6.2-.9z"/>',
    plus: '<path d="M12 5v14M5 12h14"/>',
    send: '<path d="M21 3 3 10.5l7 3 3 7z"/><path d="M10 13.5 21 3"/>',
    ai: '<path d="M12 3c1.2 4.2 3.3 6.3 7.5 7.5-4.2 1.2-6.3 3.3-7.5 7.5-1.2-4.2-3.3-6.3-7.5-7.5C8.7 9.3 10.8 7.2 12 3z"/>',
    translate: '<path d="M4 6h9M8 4v2M5.5 6c.6 3 2.6 5.6 5.5 7"/><path d="M11 6c-.6 3.4-2.8 6.2-6.5 7.5"/><path d="M13 20l3.8-9 3.8 9M14.4 17.2h4.8"/>',
    calendar: '<rect x="3" y="5" width="18" height="16" rx="2"/><path d="M3 10h18M8 3v4M16 3v4"/>',
    filter: '<path d="M3 5h18l-7 8v5l-4 2v-7z"/>',
    check: '<path d="m4 12 5 5L20 6"/>',
    close: '<path d="M5 5l14 14M19 5 5 19"/>',
    more: '<circle cx="5" cy="12" r="1.5"/><circle cx="12" cy="12" r="1.5"/><circle cx="19" cy="12" r="1.5"/>',
    bell: '<path d="M6 16V10a6 6 0 1 1 12 0v6l2 2H4z"/><path d="M10 21a2 2 0 0 0 4 0"/>',
    fire: '<path d="M12 3c1 4 5 5 5 10a5 5 0 0 1-10 0c0-2 1-3 2-4 0 2 1 3 2 3 0-3 0-6 1-9z"/>',
    trophy: '<path d="M8 4h8v5a4 4 0 0 1-8 0z"/><path d="M8 6H4a4 4 0 0 0 4 4M16 6h4a4 4 0 0 1-4 4M12 13v4M8 21h8M9 17h6"/>',
    book: '<path d="M4 5a2 2 0 0 1 2-2h14v16H6a2 2 0 0 0-2 2z"/><path d="M4 19a2 2 0 0 1 2-2h14"/>',
    play: '<circle cx="12" cy="12" r="9"/><path d="m10 8 6 4-6 4z"/>',
    edit: '<path d="M4 20h4L20 8l-4-4L4 16z"/><path d="M13 7l4 4"/>',
    camera: '<path d="M4 8h3l2-3h6l2 3h3v12H4z"/><circle cx="12" cy="14" r="3.5"/>',
    pin: '<path d="M12 21s7-6 7-11a7 7 0 1 0-14 0c0 5 7 11 7 11z"/><circle cx="12" cy="10" r="2.5"/>',
    phone: '<rect x="7" y="2" width="10" height="20" rx="2"/><path d="M11 18h2"/>',
    lock: '<rect x="5" y="10" width="14" height="11" rx="2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/>',
    clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
    gift: '<rect x="3" y="8" width="18" height="13" rx="2"/><path d="M3 12h18M12 8v13"/><path d="M12 8c-1-3-5-3-5 0M12 8c1-3 5-3 5 0"/>',
    graph: '<path d="M4 20V5M4 20h16"/><path d="m7 15 4-5 4 3 5-7"/>',
    doc: '<path d="M6 3h9l4 4v14H6z"/><path d="M15 3v4h4M9 12h7M9 16h7"/>',
    coin: '<circle cx="12" cy="12" r="9"/><path d="M9 9h6M9 12h6M12 9v8"/>',
    shop: '<path d="M4 9h16l-1.5 11h-13z"/><path d="M8 9a4 4 0 0 1 8 0"/>',
    set: '<circle cx="12" cy="12" r="3"/><path d="M12 2v3M12 19v3M2 12h3M19 12h3M4.9 4.9l2.1 2.1M17 17l2.1 2.1M19.1 4.9 17 7M7 17l-2.1 2.1"/>',
    booking: '<rect x="4" y="4" width="16" height="17" rx="2"/><path d="M8 3v3M16 3v3M8 11h8M8 15h5"/>',
    logout: '<path d="M10 4H4v16h6"/><path d="m14 8 4 4-4 4M8 12h10"/>',
    eye: '<path d="M2 12s4-7 10-7 10 7 10 7-4 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/>',
    shield: '<path d="M12 3 4 6v6c0 5 3.5 8 8 9 4.5-1 8-4 8-9V6z"/><path d="m8.5 12 2.5 2.5 4.5-5"/>',
    gift2: '<path d="M12 3v18M5 9h14v12H5zM3 9h18v3H3z"/>'
  };
  SLX.icon = function (name, size) {
    const p = P[name] || P.right;
    const s = size || 22;
    return '<svg class="ic" width="' + s + '" height="' + s + '" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">' + p + '</svg>';
  };
  SLX.iconFill = function (name, size) {
    const p = P[name] || P.right;
    const s = size || 22;
    return '<svg class="ic" width="' + s + '" height="' + s + '" viewBox="0 0 24 24" fill="currentColor" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">' + p + '</svg>';
  };

  /* ---------- 公共片段 ---------- */
  SLX.nav = function (title, opts) {
    opts = opts || {};
    return '<div class="navbar ' + (opts.dark ? 'navbar-dark' : '') + '">' +
      '<button class="nav-back" onclick="SLX.back()" aria-label="返回">' + SLX.icon('back', 24) + '</button>' +
      '<div class="nav-title">' + SLX.esc(title) + '</div>' +
      '<div class="nav-right">' + (opts.right || '') + '</div></div>';
  };
  SLX.tabbar = function (role, active) {
    // 老师端 4 Tab（按设计稿 7-1-1 / 7-2-1）：圈子 / AI小闪 / 我的学生 / 我的
    // 学生端 5 Tab（按设计稿）：首页 / AI小闪 / 圈子 / 翻译 / 我的
    const tabs = role === 'teacher' ? [
      ['home', '圈子', 'tab-circle', ''],
      ['ai', 'AI小闪', 'tab-ai', ''],
      ['students', '我的学生', 'tab-student', ''],
      ['me', '我的', 'tab-me', 'tab-me-on']
    ] : [
      ['home', '首页', 'tab-home', 'tab-home-on'],
      ['ai', 'AI小闪', 'tab-ai', ''],
      ['community', '圈子', 'tab-circle', ''],
      ['translate', '翻译', 'tab-translate', ''],
      ['me', '我的', 'tab-me', 'tab-me-on']
    ];
    return '<nav class="tabbar tabbar-img">' + tabs.map((t) => {
      const on = active === t[0];
      const src = SLX.img(on && t[3] ? t[3] : t[2]);
      return '<a class="tab ' + (on ? 'on' : '') + '" href="#/' + role + '/' + t[0] + '">' +
        '<img class="tab-ic' + (on && !t[3] ? ' darken' : '') + '" src="' + src + '" alt=""><span>' + t[1] + '</span></a>';
    }).join('') + '</nav>';
  };
  // 图片资源：js/assets.js 由 tools/upload_assets.py 生成（assets/* -> 平台托管 URL）
  SLX.img = function (name) { return ((window.SLX_ASSETS || {})[name] || ''); };
  SLX.uniCover = function (u, cls) {
    return '<div class="uni-cover ' + (cls || '') + '" style="background:' + u.color + '"><span>' + SLX.esc(u.name.slice(0, 1)) + '</span><b>' + SLX.esc(u.en) + '</b></div>';
  };

  /* ---------- 实体标识：院校校徽 / 名师头像 / 讲座封面（显式唯一映射，禁止循环套用） ---------- */
  // 设计稿里出现的 5 枚真实校徽（统一重裁为 96×96 圆形透明 PNG）；其余院校一律用品牌化字母徽章，严禁用别校 logo 顶替
  SLX.UNI_LOGOS = { u6: 'uni-vanderbilt', u14: 'uni-sussex', u15: 'uni-lincoln', u101: 'uni-bristol', u102: 'uni-calgary' };
  // 无真实校徽的院校：固定 3 位大写字母徽章（与院校一一对应，唯一）
  SLX.UNI_MARKS = { u1: 'HAR', u2: 'MIT', u3: 'OXF', u4: 'STA', u5: 'NUS', u7: 'SYD', u8: 'UOT', u9: 'HKU', u10: 'LSE', u11: 'ICL', u12: 'MEL', u13: 'COL' };
  SLX.UNI_NAMES = { u14: '萨塞克斯大学', u15: '林肯大学', u101: '布里斯托大学', u102: '卡尔加里大学' };
  // 讲座封面：一场讲座一张专属封面（l1..l6）
  SLX.LECTURE_COVERS = { l1: 'cover-lecture-1', l2: 'cover-lecture-2', l3: 'cover-lecture-3', l4: 'cover-lecture-4', l5: 'cover-lecture-5', l6: 'cover-lecture-6' };
  SLX.lectureCover = function (l) { const id = typeof l === 'string' ? l : (l && l.id); return SLX.LECTURE_COVERS[id] || 'home-lecture'; };

  function uniInfo(u) {
    const id = typeof u === 'string' ? u : (u && u.id) || '';
    const rec = (window.SLX_DATA && (window.SLX_DATA.universities || []).filter((x) => x.id === id)[0]) || null;
    const obj = (typeof u === 'object' && u) || rec || {};
    const name = obj.name || SLX.UNI_NAMES[id] || '院校';
    return { id: id, name: name, obj: obj };
  }
  function monoInner(text, fs) {
    return '<svg viewBox="0 0 96 96" aria-hidden="true" focusable="false"><rect class="um-bg" width="96" height="96"/><text class="um-t" x="48" y="49" text-anchor="middle" dominant-baseline="central" font-size="' + (fs || 31) + '" font-weight="900">' + SLX.esc(text) + '</text></svg>';
  }
  // 院校校徽：有设计稿真校徽 → 圆形校徽图；没有 → 统一品牌化字母徽章（黄底墨字）
  SLX.uniLogo = function (u, cls) {
    const info = uniInfo(u);
    const c = cls ? ' ' + cls : '';
    const asset = SLX.UNI_LOGOS[info.id];
    const url = asset ? SLX.img(asset) : '';
    if (asset && url) {
      return '<span class="uni-logo uni-real' + c + '" data-uni="' + SLX.esc(info.id) + '" data-logo="real" data-asset="' + asset + '"><img src="' + url + '" alt="' + SLX.esc(info.name) + '校徽" width="96" height="96"></span>';
    }
    const mark = SLX.UNI_MARKS[info.id] || '校';
    return '<span class="uni-logo uni-mono uni-badge' + c + '" data-uni="' + SLX.esc(info.id) + '" data-logo="mono" data-mark="' + SLX.esc(mark) + '" role="img" aria-label="' + SLX.esc(info.name) + '校徽">' + monoInner(mark, 31) + '</span>';
  };
  // 排名机构徽标：QS 橙 / THE 蓝 / US News 绿（CSS 文本牌，三家各自唯一配色）
  SLX.RANK_PLATE_TEXT = { qs: 'QS', the: 'THE', usn: 'USN' };
  SLX.rankPlate = function (o, cls) {
    const id = (typeof o === 'string' ? o : (o && (o.id || o.board))) || 'qs';
    const key = SLX.RANK_PLATE_TEXT[id] ? id : 'qs';
    return '<span class="rk-plate rk-' + key + (cls ? ' ' + cls : '') + '" data-rank="' + key + '" role="img" aria-label="' + SLX.RANK_PLATE_TEXT[key] + ' 排名机构徽标"><b>' + SLX.RANK_PLATE_TEXT[key] + '</b></span>';
  };
  // 名师头像：t1（陈墨）用设计稿真人头像；其余名师用各自主题色 + 姓氏首字徽章（唯一）
  SLX.teacherAvatar = function (t, cls) {
    const id = (t && t.id) || '';
    const name = (t && t.name) || '名师';
    const c = cls ? ' ' + cls : '';
    if (id === 't1') {
      return '<span class="uni-logo uni-real tch-avatar' + c + '" data-teacher="' + SLX.esc(id) + '" data-logo="real" data-asset="quiz-teacher"><img src="' + SLX.img('quiz-teacher') + '" alt="' + SLX.esc(name) + '老师"></span>';
    }
    const ch = name.slice(0, 1);
    const bg = (t && t.color) || '#FFF202';
    return '<span class="uni-logo uni-mono uni-avatar tch-avatar' + c + '" data-teacher="' + SLX.esc(id) + '" data-logo="mono" data-mark="' + SLX.esc(ch) + '" style="--mono-bg:' + bg + '" role="img" aria-label="' + SLX.esc(name) + '老师">' + monoInner(ch, 42) + '</span>';
  };

  /* ---------- 路由 ---------- */
  function resolve(path) {
    const parts = path.split('/');
    const views = SLX.views;
    if (views[path]) return { key: path, params: {} };
    // 匹配带参数路由：'student/university/u1' -> 'student/university/:id' + {id:'u1'}
    for (let i = parts.length - 1; i >= 1; i--) {
      const k = parts.slice(0, i).join('/') + '/:id';
      if (views[k]) return { key: k, params: { id: parts[i], rest: parts.slice(i + 1).join('/') } };
    }
    return null;
  }
  SLX.TAB_ROUTES = {};
  let lastHash = null;
  function render() {
    const hash = (location.hash || '#/').replace(/^#\/?/, '');
    const path = hash || (SLX.state.loggedIn ? SLX.state.role + '/home' : 'login');
    if (lastHash !== null && lastHash !== path) SLX.scrollMem[lastHash] = window.scrollY || 0;
    const m = resolve(path);
    const app = document.getElementById('app');
    SLX.closeModal();
    if (!m) { app.innerHTML = '<div class="page"><div class="empty"><b>页面不存在</b><p>' + SLX.esc(path) + '</p><button class="btn btn-primary" onclick="SLX.go(\'login\')">回到首页</button></div></div>'; lastHash = path; return; }
    // 未登录守卫
    if (!SLX.state.loggedIn && !m.key.startsWith('login')) { location.hash = '#/login'; return; }
    const view = SLX.views[m.key];
    let html = '';
    try { html = view(m.params) || ''; } catch (e) { console.error(e); html = '<div class="page"><div class="empty"><b>页面渲染出错</b><p>' + SLX.esc(e.message) + '</p><button class="btn btn-primary" onclick="SLX.go(\'' + SLX.state.role + '/home\')">返回首页</button></div></div>'; }
    const tabRole = m.key.startsWith('teacher/') ? 'teacher' : 'student';
    const isTab = /^(student\/(home|ai|community|translate|me)|teacher\/(home|ai|students|me))$/.test(m.key);
    const tabActive = isTab ? m.key.split('/')[1] : '';
    app.innerHTML = '<div class="frame">' + html + (isTab ? SLX.tabbar(tabRole, tabActive) : '') + '</div>';
    const sheet = document.getElementById('explore-sheet');
    if (sheet && m.key !== 'student/college') sheet.remove();
    document.body.className = m.key.startsWith('login') ? 'auth-page' : '';
    document.body.dataset.route = m.key;
    if (SLX.afterRender) { try { SLX.afterRender(m.key, m.params); SLX.afterRender = null; } catch (e) {} }
    const restoreY = (SLX._back && SLX.scrollMem[hash]) ? SLX.scrollMem[hash] : 0;
    SLX._back = false; lastHash = path;
    window.scrollTo(0, restoreY);
  }
  document.addEventListener('keydown', function (e) { if (e.key === 'Escape') SLX.closeModal(); });
  SLX.render = render;
  window.addEventListener('hashchange', render);
  window.addEventListener('DOMContentLoaded', function () {
    if (!location.hash) location.hash = SLX.state.loggedIn ? '#/' + SLX.state.role + '/home' : '#/login';
    const boot = window.SLX_API_READY && typeof window.SLX_API_READY.then === 'function' ? window.SLX_API_READY : null;
    if (boot) boot.then(function () { render(); }, function () { render(); });
    else render();
  });
})();