/* 闪留学 H5 · 探索视图（DEMO READY 打磨版）
 * 院校库 / 排名 / 专业库 / 案例 / 招生项目 / 名师 / 预约 / 讲座
 * 仅本文件与 css/views-explore.css 维护；数据来自 window.SLX_DATA。 */
(function () {
  const D = window.SLX_DATA;
  const { icon, iconFill, esc, nav, go, back, toast, toastOk, toastErr, uid, mid, state, save, isFav, isChoice } = SLX;

  SLX.tmp = SLX.tmp || {};

  /* ---------- 模块 A 持久化键初始化（刷新不丢） ---------- */
  const AKEYS = {
    exploreHistory: [], compareList: [], bookingList: [], extOrders: [], projectEnrolled: [],
    lectureBooked: {}, lectureRemind: {}, lectureProgress: {}, caseFavs: [], majorFavs: [],
    evalRecords: [], admitRecords: [], exUaLike: {}, exUaReply: {}, caseFollow: {}, teacherFollow: {}
  };
  Object.keys(AKEYS).forEach((k) => { if (state[k] == null) state[k] = AKEYS[k]; });
  /* 已生成订单同步进静态 D.orders，供「我的订单」模块读取 */
  (state.extOrders || []).forEach((o) => { if (o && o.id && !(D.orders || []).some((x) => x.id === o.id)) D.orders.push(o); });

  /* 通用收藏集合（专业 / 案例 / 讲座，避免与院校 favorites 混淆） */
  function inSet(key, id) { return (state[key] || []).indexOf(id) >= 0; }
  function toggleSet(key, id) {
    const a = state[key] || (state[key] = []);
    const i = a.indexOf(id);
    if (i >= 0) a.splice(i, 1); else a.push(id);
    save();
    return i < 0;
  }

  /* ==================== 基础工具 ==================== */

  function img(n) { return SLX.img(n) || ''; }
  function fmt(n) { return String(n == null ? 0 : n).replace(/\B(?=(\d{3})+(?!\d))/g, ','); }
  function clamp(s, n) { s = String(s || ''); return s.length > n ? s.slice(0, n) + '…' : s; }

  /* 局部补充图标（app.js 图标表没有的） */
  const EX_P = {
    share: '<circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><path d="m8.6 13.5 6.8 4M15.4 6.5l-6.8 4"/>',
    video: '<rect x="3" y="6" width="13" height="12" rx="2"/><path d="m16 10 5-3v10l-5-3"/>',
    checkCircle: '<circle cx="12" cy="12" r="9"/><path d="m8.5 12 2.5 2.5 4.5-5"/>',
    userCheck: '<circle cx="12" cy="8" r="4"/><path d="M4 21c0-4 3.6-6 8-6s8 2 8 6"/><path d="m16.5 11.5 1.5 1.5 3-3"/>'
  };
  function I(name, size) {
    if (EX_P[name]) return '<svg class="ic" width="' + (size || 22) + '" height="' + (size || 22) + '" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">' + EX_P[name] + '</svg>';
    return icon(name, size);
  }
  /* 实心绿色对勾圆（app 图标库缺 checkCircle，避免回退成箭头） */
  function okCircle(size) {
    const s = size || 56;
    return '<svg width="' + s + '" height="' + s + '" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">' +
      '<circle cx="12" cy="12" r="11" fill="#16A34A"/>' +
      '<path d="m7.4 12.3 3.1 3.1 6.3-6.9" stroke="#fff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
  }

  const LOGO_SEQ = ['ex-logo-vanderbilt', 'ex-logo-sussex', 'ex-logo-lincoln', 'school-bristol', 'school-calgary'];
  function logoFor(u, i) {
    if (!u) return LOGO_SEQ[0];
    if (u.id === 'u6') return 'ex-logo-vanderbilt';
    const idx = (i != null ? i : D.universities.indexOf(u));
    return LOGO_SEQ[((idx % LOGO_SEQ.length) + LOGO_SEQ.length) % LOGO_SEQ.length];
  }
  function logoHTML(u, i, cls) {
    const src = img(logoFor(u, i));
    if (!src) return '<div class="ex-logo ex-logo-fallback ' + (cls || '') + '">' + esc((u && u.name || '?').slice(0, 1)) + '</div>';
    return '<img class="ex-logo ' + (cls || '') + '" src="' + src + '" alt="' + esc(u ? u.name : '') + '">';
  }

  /* 院校展示文案（设计稿口径；mock 无结构化字段时的本地补充） */
  const U_EX = {
    u6: { alias: '多大、UToronto', loc: '美国-加利福尼亚-帕拉阿图', world: 20, region: 25, views: '2016', us: 10, qs: 108, the: 22, rus: 10, rqs: 17, rth: 12, rate: '8%-10%', deadline: '9月12日-3月29日', fee: '$63,432-88,654', appfee: '$0-200', dorm: '$12,402', living: '$63,432' }
  };
  function uEx(u) { return U_EX[u.id] || {}; }
  function uLoc(u) {
    const e = uEx(u);
    if (e.loc) return e.loc;
    const c = u.country || '';
    const city = (u.city || '').trim();
    if (!city) return c;
    const short = c.replace(/^中国/, '');
    if (short && city.indexOf(short) === 0) return city;
    return (c + '-' + city).replace(/-$/, '');
  }
  function uWorld(u) { return uEx(u).world || u.qs; }
  function uRegion(u) { return uEx(u).region || Math.max(10, (u.qs || 30) + 5); }

  function favHTML(id, size) {
    const on = isFav(id);
    return '<button type="button" class="ex-iconbtn ' + (on ? 'on' : '') + '" aria-label="收藏" data-fav="' + esc(id) + '" onclick="event.stopPropagation();SLX.exFav(this.dataset.fav,this)">' + (on ? iconFill('heart', size || 20) : icon('heart', size || 20)) + '</button>';
  }
  SLX.exFav = function (id, btn) {
    const on = toggleSet('favorites', id);
    if (btn) { btn.classList.toggle('on', on); btn.innerHTML = on ? iconFill('heart', 20) : icon('heart', 20); }
    toast(on ? '已收藏' : '已取消收藏');
  };

  function choiceBtn(id, cls) {
    const on = isChoice(id);
    return '<button type="button" class="ex-cta ' + (cls || '') + ' ' + (on ? 'is-dark' : '') + '" data-choice="' + esc(id) + '" onclick="SLX.exChoice(this.dataset.choice,this)">' +
      (on ? icon('check', 18) : icon('plus', 18)) + '<span>' + (on ? '已加入选校' : '加入选校') + '</span></button>';
  }
  SLX.exChoice = function (id, btn) {
    const on = toggleSet('choices', id);
    if (btn) { btn.classList.toggle('is-dark', on); btn.innerHTML = (on ? icon('check', 18) : icon('plus', 18)) + '<span>' + (on ? '已加入选校' : '加入选校') + '</span>'; }
    toast(on ? '已加入我的选校' : '已移出选校');
  };

  /* 底部弹层（复用 app.js 自动移除的 #explore-sheet） */
  function sheet(html) {
    let c = document.getElementById('explore-sheet');
    if (!c) { c = document.createElement('div'); c.id = 'explore-sheet'; document.body.appendChild(c); }
    c.innerHTML = '<div class="mask" onclick="if(event.target===this)SLX.exCloseSheet()"><div class="ex-sheet">' + html + '</div></div>';
  }
  SLX.exCloseSheet = function () { const c = document.getElementById('explore-sheet'); if (c) c.innerHTML = ''; };

  function empty(title, desc, actionHTML) {
    return '<div class="ex-empty"><b>' + esc(title) + '</b>' + (desc ? '<p>' + esc(desc) + '</p>' : '') + (actionHTML || '') + '</div>';
  }

  function kvRows(rows) {
    return '<div class="ex-kv">' + rows.map(([k, v, opt]) =>
      '<div class="ex-kvrow"><span class="ex-k">' + esc(k) + '</span><span class="ex-v ' + (opt && opt.blue ? 'is-blue' : '') + '">' + (v == null || v === '' ? '—' : v) + '</span></div>').join('') + '</div>';
  }

  function searchBar(ph, id, val, handler) {
    return '<div class="ex-search">' + icon('search', 18) + '<input id="' + id + '" value="' + esc(val || '') + '" placeholder="' + esc(ph) + '" oninput="' + handler + '"></div>';
  }

  function optionList(title, options, current, pickFn) {
    return '<div class="ex-sheet-title">' + esc(title) + '</div>' +
      '<div class="ex-opts">' + options.map((o) => `
        <div class="ex-opt ${o === current ? 'on' : ''}" data-opt="${esc(o)}" onclick="SLX.${pickFn}(this.dataset.opt)">
          <span>${esc(o)}</span>${o === current ? '<i class="ex-check">' + iconFill('check', 20) + '</i>' : ''}
        </div>`).join('') + '</div>';
  }

  /* ==================== 1. 院校库 ==================== */

  const college = { q: '', country: '全部', tag: '全部', rank: '全部', sort: 'qs', more: { stage: '不限', toefl: '不限', ielts: '不限', fee: '不限' } };
  const COUNTRIES = ['全部', '美国', '英国', '新加坡', '澳大利亚', '加拿大', '中国香港'];
  const RANKS = ['全部', '前10名', '前30名', '前50名', '前100名'];
  const SORTS = [
    { k: 'qs', label: '综合排名' }, { k: 'rate', label: '录取率高→低' }, { k: 'fee', label: '学费低→高' }
  ];
  const FEE_BANDS = [
    { k: '2万以下', min: 0, max: 20000 }, { k: '2-3万', min: 20000, max: 30000 },
    { k: '3-4万', min: 30000, max: 40000 }, { k: '4万以上', min: 40000, max: Infinity }
  ];
  function scoreBand(v, min, max) { return v >= min && v < max; }

  function matchCollege(u) {
    if (college.q) {
      const hay = [u.name, u.en, u.abbr, u.country, u.city, (u.tags || []).join(' ')].join(' ').toLowerCase();
      if (hay.indexOf(college.q.toLowerCase()) < 0) return false;
    }
    if (college.country !== '全部' && u.country !== college.country) return false;
    if (college.tag !== '全部' && (u.tags || []).indexOf(college.tag) < 0) return false;
    if (college.rank !== '全部') {
      const max = college.rank === '前10名' ? 10 : college.rank === '前30名' ? 30 : college.rank === '前50名' ? 50 : 100;
      if (uWorld(u) > max) return false;
    }
    if (college.more.stage !== '不限' && !(u.degrees || []).includes(college.more.stage)) return false;
    if (college.more.fee !== '不限') {
      const b = FEE_BANDS.find((x) => x.k === college.more.fee);
      if (b && !scoreBand(u.feeNum || 0, b.min, b.max)) return false;
    }
    if (college.more.toefl !== '不限' && college.more.toefl !== '不要求') {
      const v = u.toeflMin || 0;
      if (college.more.toefl === '80分以下' && v >= 80) return false;
      if (college.more.toefl === '80-90分' && !(v >= 80 && v < 90)) return false;
      if (college.more.toefl === '90-100分' && !(v >= 90 && v < 100)) return false;
      if (college.more.toefl === '100分以上' && v < 100) return false;
    }
    if (college.more.ielts !== '不限' && college.more.ielts !== '不要求') {
      const v = u.ieltsMin || 0;
      if (college.more.ielts === '80分以下' && v >= 6) return false;
      if (college.more.ielts === '80-90分' && !(v >= 6 && v < 6.5)) return false;
      if (college.more.ielts === '90-100分' && !(v >= 6.5 && v < 7)) return false;
      if (college.more.ielts === '100分以上' && v < 7) return false;
    }
    return true;
  }

  function sortedCollege(list) {
    const a = list.slice();
    if (college.sort === 'rate') a.sort((x, y) => (y.rateNum || 0) - (x.rateNum || 0));
    else if (college.sort === 'fee') a.sort((x, y) => (x.feeNum || 0) - (y.feeNum || 0));
    else a.sort((x, y) => uWorld(x) - uWorld(y));
    return a;
  }

  function collegeRow(u, i) {
    return '<div class="ex-unirow" data-uid="' + esc(u.id) + '">' +
      logoHTML(u, i) +
      '<div class="ex-uni-main">' +
        '<div class="ex-uni-name">' + esc(u.name) + '</div>' +
        '<div class="ex-uni-en">' + esc(u.en) + (u.abbr ? ' · ' + esc(u.abbr) : '') + '</div>' +
        '<div class="ex-uni-loc">' + esc(uLoc(u)) + '</div>' +
        '<div class="ex-badges"><span class="ex-badge ex-b-dark">世界</span><span class="ex-btxt">世界综合排名：' + uWorld(u) + '</span></div>' +
        '<div class="ex-badges"><span class="ex-badge ex-b-yellow">区域</span><span class="ex-btxt">' + esc(u.country) + '排名：' + uRegion(u) + '</span></div>' +
      '</div>' +
      '<span class="ex-arrow">' + icon('right', 22) + '</span>' +
    '</div>';
  }

  function collegeHistoryHTML() {
    const h = state.exploreHistory || [];
    if (college.q || !h.length) return '';
    return '<div class="ex-hist"><div class="ex-hist-h"><span>搜索历史</span><button type="button" data-hclear="1">清空</button></div>' +
      '<div class="ex-hist-chips">' + h.map((w) => '<button type="button" class="ex-hist-chip" data-h="' + esc(w) + '">' + esc(w) + '</button>').join('') + '</div></div>';
  }

  function collegeListHTML() {
    const list = sortedCollege(D.universities.filter(matchCollege));
    if (!list.length) {
      return empty('没有找到匹配的院校', '试试更换关键词，或清空当前筛选条件',
        '<button class="btn btn-primary btn-sm ex-empty-btn" data-clearall="1">清空全部筛选</button>');
    }
    return '<div class="ex-result-count">共 ' + list.length + ' 所院校</div>' +
      list.map((u) => collegeRow(u, D.universities.indexOf(u))).join('');
  }

  function refreshCollege() {
    const list = document.getElementById('ex-college-list');
    if (list) list.innerHTML = collegeListHTML();
    const hist = document.getElementById('ex-college-history');
    if (hist) hist.innerHTML = collegeHistoryHTML();
    document.querySelectorAll('[data-fb]').forEach((b) => {
      const k = b.getAttribute('data-fb');
      const lab = b.querySelector('.ex-fb-txt');
      const map = { country: college.country, rank: college.rank };
      if (lab && map[k] != null && map[k] !== '全部') lab.textContent = map[k];
      b.classList.toggle('on', map[k] != null && map[k] !== '全部');
    });
    const moreActive = Object.values(college.more).filter((v) => v !== '不限' && v !== '不要求').length;
    const moreBtn = document.querySelector('[data-fb="more"]');
    if (moreBtn) moreBtn.classList.toggle('on', moreActive > 0);
    document.querySelectorAll('[data-sort]').forEach((c) => c.classList.toggle('on', c.getAttribute('data-sort') === college.sort));
    document.querySelectorAll('[data-tag]').forEach((c) => c.classList.toggle('on', c.getAttribute('data-tag') === college.tag));
  }

  SLX.exCollegeSearch = function (v) { college.q = v || ''; refreshCollege(); };
  SLX.exCollegeCommit = function (v) {
    const w = (v || '').trim();
    if (!w) return;
    const h = state.exploreHistory;
    const i = h.indexOf(w);
    if (i >= 0) h.splice(i, 1);
    h.unshift(w);
    state.exploreHistory = h.slice(0, 10);
    save();
    refreshCollege();
  };
  SLX.exCollegeHistoryClick = function (el) {
    const w = el.getAttribute('data-h');
    college.q = w;
    const input = document.getElementById('ex-college-q');
    if (input) input.value = w;
    refreshCollege();
  };
  SLX.exCollegeHistoryClear = function () {
    SLX.confirm({
      title: '清空搜索历史', text: '确定清空全部搜索历史吗？', okText: '清空', danger: true,
      onOk: function () { state.exploreHistory = []; save(); refreshCollege(); toastOk('搜索历史已清空'); }
    });
  };
  SLX.exClearCollegeAll = function () {
    college.q = ''; college.country = '全部'; college.tag = '全部'; college.rank = '全部'; college.sort = 'qs';
    college.more = { stage: '不限', toefl: '不限', ielts: '不限', fee: '不限' };
    const input = document.getElementById('ex-college-q');
    if (input) input.value = '';
    refreshCollege();
    toastOk('已清空筛选条件');
  };
  SLX.exCollegeCountry = function (v) { college.country = v; SLX.exCloseSheet(); refreshCollege(); };
  SLX.exCollegeRank = function (v) { college.rank = v; SLX.exCloseSheet(); refreshCollege(); };
  SLX.exCollegeTag = function (v) { college.tag = v; refreshCollege(); };
  SLX.exCollegeSort = function (v) { college.sort = v; SLX.exCloseSheet(); refreshCollege(); };

  const MORE_GROUPS = [
    { key: 'stage', title: '求学阶段', opts: ['不限', '本科', '硕士', '博士'] },
    { key: 'toefl', title: '托福要求', opts: ['不限', '不要求', '80分以下', '80-90分', '90-100分', '100分以上'] },
    { key: 'ielts', title: '雅思要求', opts: ['不限', '不要求', '6.0以下', '6.0-6.5分', '6.5-7.0分', '7.0分以上'] },
    { key: 'fee', title: '年花费(美元)', opts: ['不限', '2万以下', '2-3万', '3-4万', '4万以上'] }
  ];
  function moreFilterSheet() {
    const html = MORE_GROUPS.map((g) => `
      <div class="ex-mgroup">
        <div class="ex-mtitle">${esc(g.title)}</div>
        <div class="ex-mchips">${g.opts.map((o) => `
          <button type="button" class="ex-mchip ${college.more[g.key] === o ? 'on' : ''}" data-mk="${g.key}" data-mv="${esc(o)}">${esc(o)}</button>`).join('')}
        </div>
      </div>`).join('');
    sheet(html +
      '<div class="ex-sheet-actions">' +
        '<button class="ex-btn-dark" id="ex-more-reset">重置</button>' +
        '<button class="ex-btn-yellow" id="ex-more-apply">完成</button>' +
      '</div>');
    document.querySelectorAll('#explore-sheet .ex-mchip').forEach((b) => {
      b.onclick = function () {
        college.more[b.getAttribute('data-mk')] = b.getAttribute('data-mv');
        const key = b.getAttribute('data-mk');
        b.parentElement.querySelectorAll('.ex-mchip').forEach((c) => c.classList.toggle('on', c === b));
      };
    });
    document.getElementById('ex-more-reset').onclick = function () {
      college.more = { stage: '不限', toefl: '不限', ielts: '不限', fee: '不限' };
      moreFilterSheet();
    };
    document.getElementById('ex-more-apply').onclick = function () {
      SLX.exCloseSheet(); refreshCollege();
      const n = Object.values(college.more).filter((v) => v !== '不限' && v !== '不要求').length;
      toastOk(n ? '已应用 ' + n + ' 项筛选' : '筛选条件已重置');
    };
  }
  SLX.exFB = function (kind) {
    if (kind === 'country') sheet(optionList('国家/地区筛选', COUNTRIES, college.country, 'exCollegeCountry'));
    else if (kind === 'rank') sheet(optionList('综合排名筛选', RANKS, college.rank, 'exCollegeRank'));
    else moreFilterSheet();
  };
  SLX.exToggleAlliance = function () { college.alliance = !college.alliance; SLX.render(); };

  SLX.views['student/college'] = function () {
    const activeCount = (college.country !== '全部') + (college.rank !== '全部') +
      (college.tag !== '全部') + Object.values(college.more).filter((v) => v !== '不限' && v !== '不要求').length;
    return `
    <div class="ex-page">
      <div class="ex-navbar">
        <button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button>
        <div class="ex-navtitle">院校库</div>
        <div class="ex-navright"></div>
      </div>
      <div class="ex-college-search">
        <div class="ex-search">${icon('search', 18)}<input id="ex-college-q" value="${esc(college.q)}" placeholder="院校中文名/英文名/缩写/城市" oninput="SLX.exCollegeSearch(this.value)" onkeydown="if(event.key==='Enter')SLX.exCollegeCommit(this.value)"></div>
      </div>
      <div class="ex-hist-wrap" id="ex-college-history">${collegeHistoryHTML()}</div>
      <div class="ex-chiprow">
        ${D.tags.map((t) => `<button type="button" class="ex-chip ${college.tag === t ? 'on' : ''}" data-tag="${esc(t)}">${esc(t)}</button>`).join('')}
      </div>
      <div class="ex-fbar">
        <button type="button" class="ex-fb ${college.country !== '全部' ? 'on' : ''}" data-fb="country" onclick="SLX.exFB('country')">
          <span class="ex-fb-txt">${college.country === '全部' ? '国家筛选' : esc(college.country)}</span><i class="ex-caret"></i></button>
        <button type="button" class="ex-fb ${college.rank !== '全部' ? 'on' : ''}" data-fb="rank" onclick="SLX.exFB('rank')">
          <span class="ex-fb-txt">${college.rank === '全部' ? '综合排名' : esc(college.rank)}</span><i class="ex-caret"></i></button>
        <button type="button" class="ex-fb ${activeCount ? 'on' : ''}" data-fb="more" onclick="SLX.exFB('more')">
          <span>更多筛选</span><i class="ex-caret"></i></button>
      </div>
      <div class="ex-sortbar">
        <span class="ex-sort-label">排序</span>
        ${SORTS.map((s) => `<button type="button" class="ex-sort ${college.sort === s.k ? 'on' : ''}" data-sort="${s.k}" onclick="SLX.exCollegeSort('${s.k}')">${esc(s.label)}</button>`).join('')}
      </div>
      ${college.alliance ? `
      <div class="ex-ally">
        <img class="ex-ally-bg" src="${img('ex-campus-clean')}" alt="">
        <div class="ex-ally-mask"></div>
        <div class="ex-ally-inner">
          <div class="ex-ally-title">罗素大学集团</div>
          <p class="ex-ally-desc">罗素大学集团（The Russell Group）有着英国“常春藤联盟”的美誉，代表英国最顶尖的研究型大学。</p>
          <button class="ex-ally-more" onclick="SLX.exToggleAlliance()">收起</button>
        </div>
      </div>` : `
      <button class="ex-ally-entry" onclick="SLX.exToggleAlliance()">
        <img src="${img('ex-campus-clean')}" alt="">
        <span>学校联盟 · 罗素大学集团</span>${icon('right', 16)}
      </button>`}
      <div class="ex-uni-list" id="ex-college-list">${collegeListHTML()}</div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };
  /* 事件委托：列表行跳转 / 历史与清空按钮（避免动态用户文本拼进 onclick） */
  document.addEventListener('click', function (e) {
    const hist = e.target.closest('[data-h]');
    if (hist && hist.closest('#ex-college-history')) { SLX.exCollegeHistoryClick(hist); return; }
    if (e.target.closest('[data-hclear]')) { SLX.exCollegeHistoryClear(); return; }
    if (e.target.closest('[data-clearall]')) { SLX.exClearCollegeAll(); return; }
    const row = e.target.closest('[data-uid]');
    if (row && !e.target.closest('button')) { SLX.go('student/university/' + row.getAttribute('data-uid')); }
  });

  /* ==================== 2. 院校详情 ==================== */

  const UNI_TABS = ['本科', '研究生', '艺术生', '院系', '讨论', '圈子'];
  const uniTabState = {};

  function uniHeroHTML(u, i) {
    const e = uEx(u);
    return `<div class="ex-hero">
      <img class="ex-hero-bg" src="${img('ex-campus-clean')}" alt="">
      <div class="ex-hero-mask"></div>
      <div class="ex-hero-nav">
        <button class="ex-hnav" onclick="SLX.back()">${icon('back', 24)}</button>
        <button class="ex-hnav" onclick="SLX.exUniMore('${u.id}')">${icon('more', 22)}</button>
      </div>
      <div class="ex-hero-body">
        <div class="ex-hero-top">
          <div class="ex-hero-logo">${logoHTML(u, i)}</div>
          ${choiceBtn(u.id, 'ex-hero-cta')}
        </div>
        <div class="ex-hero-name">${esc(u.name)}</div>
        <div class="ex-hero-en">${esc(u.en)}</div>
        <div class="ex-hero-meta">
          <span>别名：${esc(e.alias || u.name.replace(/大学$/, '') + '、' + (u.abbr || u.en.split(' ')[0]))}</span>
        </div>
        <div class="ex-hero-meta between">
          <span>地区：${esc(uLoc(u))}</span>
          <span class="ex-views">${icon('eye', 15)} ${e.views || '2016'}人看过</span>
        </div>
      </div>
      ${uniQuickHTML(u.id)}
      <div class="ex-rank-wrap">
        ${rankBarHTML('世界排名', e.us || 10, e.qs || u.qs, e.the || 22)}
        ${rankBarHTML('区域排名', e.rus || 10, e.rqs || uRegion(u), e.rth || 12)}
      </div>
      ${uniGalleryHTML()}
    </div>`;
  }

  function uniQuickHTML(id) {
    const qs = [
      ['school', '院校简介'], ['graph', '院校数据'], ['book', '择校理由'], ['doc', '申请案例']
    ];
    return `<div class="ex-quick">${qs.map(([ic, t]) => `
      <button type="button" class="ex-quick-item" data-q="${t}" onclick="SLX.exUniQuick('${id}',this.dataset.q)">
        <span class="ex-quick-ic">${icon(ic, 26)}</span><span>${esc(t)}</span>
      </button>`).join('')}</div>`;
  }

  function rankBarHTML(label, a, b, c) {
    return `<div class="ex-rankbar">
      <div class="ex-rank-label">${label}</div>
      <div class="ex-rank-cells">
        <div><b>${a}</b><span>USNEWS</span></div>
        <div><b>${b}</b><span>QS</span></div>
        <div><b>${c}</b><span>泰晤士高等教育</span></div>
      </div>
    </div>`;
  }

  function uniGalleryHTML() {
    return `<div class="ex-gallery-head"><span>视频/照片</span><button onclick="SLX.exGallery()">更多 ${icon('right', 14)}</button></div>
      <div class="ex-gallery">
        <img src="${img('ex-photo-red')}" alt="校园照片" data-photo="ex-photo-red">
        <img src="${img('ex-photo-glass')}" alt="校园建筑" data-photo="ex-photo-glass">
        <img src="${img('ex-campus-clean')}" alt="校园风景" data-photo="ex-campus-clean">
      </div>`;
  }

  function uniIntroTab(u) {
    const e = uEx(u);
    const sec = (t, body, open) => `<div class="ex-infosec">
      <div class="ex-infosec-h" onclick="SLX.exToggleSec(this)">${t}<i class="ex-caret ${open ? 'up' : ''}"></i></div>
      <div class="ex-infosec-b ${open ? '' : 'hide'}">${body}</div></div>`;
    return `
      ${sec('申请简介', `<p class="ex-p">${esc(u.intro)}</p>`, true)}
      <div class="ex-infosec">
        <div class="ex-infosec-h">录取信息</div>
        ${kvRows([
          ['录取率', e.rate || u.rate],
          ['申请截止时间', e.deadline || u.deadline],
          ['申请学期', '大部分研究生项目接受秋季学期入学申请，部分专业接受春季入学申请。'],
          ['托福 / 雅思', '托福建议 ' + (u.toeflMin || 100) + ' 分以上 / 雅思 ' + (u.ieltsMin || 7.0) + ' 分以上（具体以项目要求为准）']
        ])}
      </div>
      <div class="ex-infosec">
        <div class="ex-infosec-h">留学费用</div>
        ${kvRows([
          ['学费', u.tuition],
          ['年花费参考', '$' + (e.fee || (u.feeNum ? Math.round(u.feeNum * 1.4 / 1000) + 'k-88k' : '63,432-88,654'))],
          ['申请费', e.appfee || '$0-200'],
          ['住宿费', e.dorm || '$12,402'],
          ['生活费', e.living || '$20,000-30,000']
        ])}
      </div>
      ${sec('考试要求', `<p class="ex-p">托福 / 雅思成绩要求因专业与学历层次而异，建议以院校官网最新要求为准。</p>`, false)}
      ${sec('申请材料', `<p class="ex-p">通常包括在线申请表、成绩单、学位证明、语言成绩、推荐信、个人陈述与简历等。</p>`, false)}
      ${sec('申请流程', `<p class="ex-p">选校定位 → 背景提升与材料准备 → 递交申请 → 面试与补件 → 等待录取 → 确认入读与签证。</p>`, false)}`;
  }

  function uniGradTab(u) {
    return `<div class="ex-infosec"><div class="ex-infosec-h">研究生申请</div>
      <p class="ex-p">${esc(u.name)}研究生项目覆盖多个学科方向，多数项目要求本科相关专业背景、语言成绩及 GRE/GMAT（部分项目可选）。</p>
      ${kvRows([['申请周期', '通常 1 年'], ['学制', '1-2 年'], ['学费', u.tuition]])}</div>
      <div class="ex-infosec"><div class="ex-infosec-h">热门硕士项目</div>
        ${(u.majors || []).map((midv) => { const m = mid(midv); return m ? `<div class="ex-progrow" data-major="${m.id}"><div><b>${esc(m.name)}</b><span>${esc(m.en)}</span></div>${icon('right', 18)}</div>` : ''; }).join('')}
      </div>`;
  }
  function uniArtTab(u) {
    return `<div class="ex-infosec"><div class="ex-infosec-h">艺术生申请</div>
      <p class="ex-p">艺术与设计类专业通常需要提交作品集、个人陈述与面试，部分项目接受跨专业申请。</p>
      ${kvRows([['作品集', '10-20 件代表性作品'], ['语言要求', '雅思 6.5-7.0 / 托福 90-100'], ['申请截止', uEx(u).deadline || u.deadline]])}</div>`;
  }

  function uniDeptTab(u) {
    const stats = [['6', '院系数'], ['85', '专业数'], ['2', '本科项目'], ['63', '硕士项目'], ['41', '博士项目']];
    const depts = [
      { n: '社会科学学部', en: 'Faculty of Social Sciences', ps: ['社会科学硕士 MSc', '社会学研究硕士 MPhil', '公共政策硕士 MPP'] },
      { n: '人文与艺术学部', en: 'Faculty of Arts & Humanities', ps: ['设计与应用艺术硕士 MA', '视觉传达硕士 MFA', '媒体与传播硕士 MA'] }
    ];
    return `<div class="ex-dept-stats">${stats.map(([v, l]) => `<div><b>${v}</b><span>${l}</span></div>`).join('')}</div>
      ${depts.map((d) => `
      <div class="ex-deptcard">
        <div class="ex-dept-h">
          <span class="ex-the">${esc(u.abbr || 'U')}</span>
          <div><b>${esc(d.n)}</b><span>${esc(d.en)}</span></div>
        </div>
        ${d.ps.map((p) => `<div class="ex-dept-prog" data-prog="${esc(p)}" data-uid="${u.id}">${esc(p)}</div>`).join('')}
      </div>`).join('')}`;
  }

  function uniDiscussTab(u) {
    const list = state.exUaReply[u.id] || [
      { n: '张晓华', t: '同学你好，每年预算 10w 左右可以重点考虑欧洲与亚洲的一年制硕士，西班牙、马来西亚等地区的注册费和生活费相对较低。', date: '01-18 山东' },
      { n: 'Allen学长', t: u.name + '的课程小班制，教授会认真记得每一个学生，建议提前准备文书与推荐信。', date: '12-02 美国' }
    ];
    return `<div class="ex-qa">
      <div class="ex-qa-input">
        <input id="ex-qa-input" placeholder="写下你的问题或经验…" maxlength="200">
        <button class="ex-btn-yellow ex-btn-sm" data-qa-send="${u.id}">发布</button>
      </div>
    </div>` + list.map((q, qi) => `
      <div class="ex-qa">
        <div class="ex-qa-h"><span class="ex-ava-sm">${esc(q.n.slice(0, 1))}</span><b>${esc(q.n)}</b><span class="ex-qa-date">${esc(q.date)}</span></div>
        <p>${esc(q.t)}</p>
        <div class="ex-qa-foot">
          <span data-qa-like="${u.id}-${qi}" class="${state.exUaLike[u.id + '-' + qi] ? 'on' : ''}">${icon('heart', 14)} 有用</span>
          <span data-qa-reply="${u.id}">${icon('chat', 14)} 回复</span>
        </div>
      </div>`).join('');
  }

  function uniCircleTab(u) {
    const tags = ['#' + u.name, '#留学申请', '#学长学姐'];
    const posts = [
      { t: '你是否向往着去国外拓宽自己的视野呢？', n: '张小花', like: '1540' },
      { t: '在' + u.name + '读书的真实体验：课程小而精，教授真的会记得你的名字。', n: 'Allen', like: '968' }
    ];
    return `<div class="ex-tags">${tags.map((t) => `<span>${esc(t)}</span>`).join('')}</div>
      ${posts.map((p) => `
      <div class="ex-circle-card" data-go="student/community">
        <p>${esc(p.t)}</p>
        <div class="ex-circle-foot"><span class="ex-ava-sm">${esc(p.n.slice(0, 1))}</span><b>${esc(p.n)}</b><span>${icon('heart', 14)} ${p.like}</span></div>
      </div>`).join('')}`;
  }

  function uniTabBody(u, tab) {
    switch (tab) {
      case '研究生': return uniGradTab(u);
      case '艺术生': return uniArtTab(u);
      case '院系': return uniDeptTab(u);
      case '讨论': return uniDiscussTab(u);
      case '圈子': return uniCircleTab(u);
      default: return uniIntroTab(u);
    }
  }

  SLX.exUniTab = function (id, tab) {
    uniTabState[id] = tab;
    document.querySelectorAll('[data-utab]').forEach((b) => b.classList.toggle('on', b.getAttribute('data-utab') === tab));
    const body = document.getElementById('ex-utab-body');
    const u = uid(id);
    if (body && u) body.innerHTML = uniTabBody(u, tab);
  };
  SLX.exToggleSec = function (el) {
    const body = el.nextElementSibling;
    if (!body) return;
    body.classList.toggle('hide');
    const caret = el.querySelector('.ex-caret');
    if (caret) caret.classList.toggle('up', !body.classList.contains('hide'));
  };
  SLX.exUniQuick = function (id, t) {
    if (t === '院校简介') {
      SLX.exUniTab(id, '本科');
      const body = document.getElementById('ex-utab-body');
      if (body) body.scrollIntoView({ behavior: 'smooth', block: 'start' });
    } else if (t === '院校数据') {
      const u = uid(id);
      SLX.modal(`<div class="ex-modal">
        <div class="ex-modal-h">${esc(u.name)} · 录取数据</div>
        <div class="ex-statgrid">
          <div><b>${fmt(u.stats.applied)}</b><span>申请人数</span></div>
          <div><b>${fmt(u.stats.offers)}</b><span>录取人数</span></div>
          <div><b>${esc(u.stats.rate)}</b><span>整体录取率</span></div>
          <div><b>${esc(u.rate)}</b><span>官方参考录取率</span></div>
        </div>
        ${kvRows([['建校时间', u.founded + ' 年'], ['学校类型', u.type], ['在校学生', u.students], ['申请截止', u.deadline]])}
        <button class="btn btn-primary btn-block" data-close-modal>知道了</button>
      </div>`);
    } else if (t === '择校理由') {
      const u = uid(id);
      const reasons = [
        '学术声誉与学科实力突出，适合追求高质量科研与课程训练的学生。',
        '国际化程度高，多元的同学背景与校友网络有助于职业发展。',
        '地理位置与产业资源优势明显，实习与就业机会丰富。',
        '奖学金与助研机会较多，可降低留学成本（具体以官方政策为准）。'
      ];
      SLX.modal(`<div class="ex-modal">
        <div class="ex-modal-h">为什么选择 ${esc(u.name)}</div>
        <div class="ex-reason-list">${reasons.map((r, i) => `<div><i>${i + 1}</i><p>${esc(r)}</p></div>`).join('')}</div>
        <button class="btn btn-primary btn-block" data-close-modal>我知道了</button>
      </div>`);
    } else if (t === '申请案例') {
      SLX.tmp.caseUid = id;
      SLX.go('student/cases');
    }
  };
  SLX.exUniMore = function (id) {
    const u = uid(id);
    SLX.sheet({
      title: u.name,
      items: [
        { label: isFav(id) ? '取消收藏' : '收藏院校', onClick: function () { SLX.exFav(id); SLX.render(); } },
        { label: isChoice(id) ? '移出选校' : '加入选校清单', onClick: function () { SLX.exChoice(id); SLX.render(); } },
        { label: '复制院校名称与链接', onClick: function () { SLX.copy(u.name + ' ' + location.href, '院校信息已复制'); } },
        { label: '分享给好友', onClick: function () { SLX.copy(location.href, '链接已复制，快去分享吧'); } }
      ]
    });
  };
  SLX.exGallery = function () {
    SLX.modal(`<div class="ex-modal ex-photo-modal">
      <div class="ex-modal-h">校园相册</div>
      <div class="ex-photo-grid">
        <img src="${img('ex-photo-red')}" alt="校园照片">
        <img src="${img('ex-photo-glass')}" alt="校园建筑">
        <img src="${img('ex-campus-clean')}" alt="校园风景">
      </div>
      <button class="btn btn-primary btn-block" data-close-modal>关闭</button>
    </div>`);
  };
  SLX.exDeptProg = function (el) {
    const p = el.getAttribute('data-prog');
    SLX.modal(`<div class="ex-modal">
      <div class="ex-modal-h">${esc(p)}</div>
      <p class="ex-p">该项目为${esc(p.split(' ')[0] || '研究生')}层次的热门方向，课程涵盖核心理论、研究方法与实践项目。具体培养方案、申请要求与截止时间请以院校官网为准。</p>
      <div class="ex-modal-actions">
        <button class="btn btn-ghost" data-close-modal>关闭</button>
        <button class="btn btn-primary" data-go-major>查看相关专业</button>
      </div>
    </div>`);
  };
  SLX.exQaLike = function (key) {
    const map = state.exUaLike;
    map[key] = !map[key];
    save();
    const el = document.querySelector('[data-qa-like="' + key + '"]');
    if (el) { el.classList.toggle('on', map[key]); toast(map[key] ? '已标记有用' : '已取消'); }
  };
  SLX.exQaReply = function (id) {
    SLX.modal(`<div class="ex-modal">
      <div class="ex-modal-h">写下你的回答</div>
      <textarea id="ex-qa-reply" class="textarea" rows="4" maxlength="300" placeholder="分享你的申请经验或看法…"></textarea>
      <div class="ex-modal-actions">
        <button class="btn btn-ghost" data-close-modal>取消</button>
        <button class="btn btn-primary" id="ex-qa-send">发布</button>
      </div>
    </div>`);
    document.getElementById('ex-qa-send').onclick = function () {
      const v = (document.getElementById('ex-qa-reply').value || '').trim();
      if (!v) return toastErr('请先填写回答内容');
      const list = state.exUaReply[id] || [];
      list.unshift({ n: '林小满', t: v, date: '刚刚 山东' });
      state.exUaReply[id] = list;
      save();
      SLX.closeModal();
      SLX.exUniTab(id, '讨论');
      toastOk('回答已发布');
    };
  };
  SLX.exQaSend = function (id) {
    const input = document.getElementById('ex-qa-input');
    const v = (input && input.value || '').trim();
    if (!v) return toastErr('请先填写内容');
    const list = state.exUaReply[id] || [];
    list.unshift({ n: '林小满', t: v, date: '刚刚 山东' });
    state.exUaReply[id] = list;
    save();
    SLX.exUniTab(id, '讨论');
    toastOk('已发布');
  };

  /* ---- 对比清单 ---- */
  SLX.exCompareToggle = function (id, btn) {
    const list = state.compareList;
    const i = list.indexOf(id);
    if (i >= 0) {
      list.splice(i, 1);
      save();
      if (btn) { btn.classList.remove('on'); btn.innerHTML = icon('graph', 22) + '<span>对比</span>'; }
      toast('已移出对比清单');
    } else {
      if (list.length >= 3) return toastErr('最多同时对比 3 所院校');
      list.push(id);
      save();
      if (btn) { btn.classList.add('on'); btn.innerHTML = iconFill('graph', 22) + '<span>对比中</span>'; }
      toastOk('已加入对比（' + list.length + '/3）');
      if (list.length >= 2) setTimeout(() => SLX.exCompareOpen(), 350);
    }
    renderCompareDock();
  };
  function compareDockInner() {
    const n = state.compareList.length;
    return `<div class="ex-cdock">
      <div class="ex-cdock-list">${state.compareList.map((id) => {
        const u = uid(id);
        return u ? `<span class="ex-cdock-item">${esc(u.name)}<button data-cremove="${id}" aria-label="移除">${icon('close', 13)}</button></span>` : '';
      }).join('')}</div>
      <button class="ex-cdock-btn" data-copen>${n >= 2 ? '开始对比' : '再选 ' + (2 - n) + ' 所'}</button>
      <button class="ex-cdock-clear" data-cclear>清空</button>
    </div>`;
  }
  function compareDockHTML() {
    if (!state.compareList.length) return '<div id="ex-compare-dock" class="ex-cdock-wrap" style="display:none"></div>';
    return '<div id="ex-compare-dock" class="ex-cdock-wrap">' + compareDockInner() + '</div>';
  }
  function renderCompareDock() {
    const dock = document.getElementById('ex-compare-dock');
    if (!dock) return;
    if (!state.compareList.length) { dock.style.display = 'none'; dock.innerHTML = ''; return; }
    dock.style.display = 'block';
    dock.innerHTML = compareDockInner();
  }
  SLX.exCompareOpen = function () {
    const list = state.compareList.map(uid).filter(Boolean);
    if (list.length < 2) return toast('请至少选择 2 所院校');
    const rows = [
      ['国家/地区', (u) => u.country],
      ['城市', (u) => u.city],
      ['QS 排名', (u) => u.qs],
      ['录取率', (u) => u.rate],
      ['学费', (u) => u.tuition],
      ['申请截止', (u) => u.deadline],
      ['优势专业', (u) => (u.majors || []).map((m) => (mid(m) || {}).name).filter(Boolean).join('、')]
    ];
    SLX.modal(`<div class="ex-modal ex-cmp">
      <div class="ex-modal-h">院校对比（${list.length}）</div>
      <div class="ex-cmp-scroll">
        <table class="ex-cmp-table">
          <thead><tr><th></th>${list.map((u) => `<th><div class="ex-cmp-head">${logoHTML(u, 0, 'sm')}<b>${esc(u.name)}</b></div></th>`).join('')}</tr></thead>
          <tbody>${rows.map(([k, fn]) => `<tr><td class="ex-cmp-k">${k}</td>${list.map((u) => `<td>${esc(fn(u) || '—')}</td>`).join('')}</tr>`).join('')}
            <tr><td class="ex-cmp-k">操作</td>${list.map((u) => `<td><button class="btn btn-primary btn-sm" data-go-uni="${u.id}">查看详情</button></td>`).join('')}</tr>
          </tbody>
        </table>
      </div>
      <div class="ex-modal-actions"><button class="btn btn-primary btn-block" data-close-modal>关闭</button></div>
    </div>`, { sheet: true });
  };
  SLX.exCompareRemove = function (id) {
    state.compareList = state.compareList.filter((x) => x !== id);
    save();
    renderCompareDock();
    const bb = document.querySelector('[data-bb-compare]');
    if (bb) { bb.classList.remove('on'); bb.innerHTML = icon('graph', 22) + '<span>对比</span>'; }
    SLX.closeModal();
  };
  SLX.exCompareClear = function () {
    SLX.confirm({ title: '清空对比清单', text: '确定移除全部对比院校吗？', okText: '清空', danger: true, onOk: function () {
      state.compareList = []; save(); renderCompareDock();
      const bb = document.querySelector('[data-bb-compare]');
      if (bb) { bb.classList.remove('on'); bb.innerHTML = icon('graph', 22) + '<span>对比</span>'; }
      toastOk('已清空');
    } });
  };

  /* ---- 录取率测算 ---- */
  const EST = { gpa: '3.5-3.79', lang: '雅思 6.5-7.0', major: '' };
  SLX.exEstimateOpen = function (id) {
    const u = uid(id);
    const majorOpts = D.majors.map((m) => m.name);
    SLX.modal(`<div class="ex-modal">
      <div class="ex-modal-h">录取率测算 · ${esc(u.name)}</div>
      <div class="ex-form">
        <label>在校 GPA / 成绩</label>
        <div class="ex-seg2" data-est="gpa">
          ${['3.8+', '3.5-3.79', '3.2-3.49', '3.2以下'].map((o) => `<button type="button" class="${EST.gpa === o ? 'on' : ''}" data-v="${esc(o)}">${esc(o)}</button>`).join('')}
        </div>
        <label>语言成绩</label>
        <div class="ex-seg2" data-est="lang">
          ${['雅思 7.0+ / 托福 100+', '雅思 6.5-7.0', '雅思 6.0-6.5', '暂未出分'].map((o) => `<button type="button" class="${EST.lang === o ? 'on' : ''}" data-v="${esc(o)}">${esc(o)}</button>`).join('')}
        </div>
        <label>申请专业方向</label>
        <select id="ex-est-major" class="input">
          <option value="">请选择专业</option>
          ${majorOpts.map((n) => `<option ${EST.major === n ? 'selected' : ''}>${esc(n)}</option>`).join('')}
        </select>
      </div>
      <div class="ex-modal-actions">
        <button class="btn btn-ghost" data-close-modal>取消</button>
        <button class="btn btn-primary" id="ex-est-run">开始测算</button>
      </div>
    </div>`);
    document.querySelectorAll('.ex-seg2').forEach((box) => {
      box.querySelectorAll('button').forEach((b) => b.onclick = function () {
        EST[box.getAttribute('data-est')] = b.getAttribute('data-v');
        box.querySelectorAll('button').forEach((x) => x.classList.toggle('on', x === b));
      });
    });
    document.getElementById('ex-est-run').onclick = function () {
      const major = document.getElementById('ex-est-major').value;
      if (!major) return toastErr('请选择申请专业方向');
      EST.major = major;
      const prob = estimateProb(u, EST);
      const level = prob >= 60 ? '保底' : prob >= 35 ? '稳妥' : '冲刺';
      const rec = { uid: u.id, gpa: EST.gpa, lang: EST.lang, major, prob, level, at: new Date().toLocaleString('zh-CN', { hour12: false }) };
      state.admitRecords.unshift(rec);
      state.admitRecords = state.admitRecords.slice(0, 20);
      save();
      SLX.closeModal();
      SLX.modal(`<div class="ex-modal ex-est-result">
        <div class="ex-est-ring" style="--p:${prob}"><b>${prob}%</b><span>预估录取概率</span></div>
        <div class="ex-est-level ex-lv-${level}">${level}院校 · ${esc(u.name)}</div>
        <p class="ex-p">基于你的 GPA、语言成绩与专业方向，结合该校公开录取数据综合估算，结果仅供参考。</p>
        <div class="ex-est-advice">
          <div><i>1</i><p>保持并提升 GPA，重点课程成绩对申请影响最大。</p></div>
          <div><i>2</i><p>语言成绩建议达到 ${u.ieltsMin || 7.0} / 托福 ${u.toeflMin || 100} 以上，预留刷分时间。</p></div>
          <div><i>3</i><p>围绕「${esc(major)}」补充科研、实习或竞赛经历，形成完整叙事。</p></div>
        </div>
        <div class="ex-modal-actions">
          <button class="btn btn-ghost" data-close-modal>关闭</button>
          <button class="btn btn-primary" data-go-teacher>咨询规划师</button>
        </div>
      </div>`);
    };
  };
  function estimateProb(u, e) {
    let p = u.rateNum || 10;
    if (e.gpa === '3.8+') p += 18; else if (e.gpa === '3.5-3.79') p += 10; else if (e.gpa === '3.2-3.49') p += 4; else p -= 6;
    if (e.lang.indexOf('7.0+') >= 0 || e.lang.indexOf('100+') >= 0) p += 8;
    else if (e.lang.indexOf('6.5') >= 0) p += 4;
    else if (e.lang.indexOf('6.0') >= 0) p -= 2;
    else p -= 8;
    const matched = (u.majors || []).some((midv) => { const m = mid(midv); return m && m.name === e.major; });
    if (matched) p += 5;
    return Math.max(3, Math.min(92, Math.round(p)));
  }

  SLX.views['student/university/:id'] = function (params) {
    const u = uid(params.id);
    if (!u) return `<div class="ex-page">${nav('院校详情')}${empty('院校不存在', '返回院校库看看其他学校', '<button class="btn btn-primary btn-sm" data-go-college>返回院校库</button>')}</div>`;
    const i = D.universities.indexOf(u);
    const tab = uniTabState[u.id] || '本科';
    const inCmp = state.compareList.indexOf(u.id) >= 0;
    return `
    <div class="ex-page ex-uni-detail">
      ${uniHeroHTML(u, i)}
      <div class="ex-uni-body">
        <div class="ex-tabs ex-utabs">
          ${UNI_TABS.map((t) => `<button type="button" data-utab="${t}" class="${tab === t ? 'on' : ''}" onclick="SLX.exUniTab('${u.id}','${t}')">${t}</button>`).join('')}
        </div>
        <div class="ex-tabbody" id="ex-utab-body">${uniTabBody(u, tab)}</div>
        <div class="ex-bottom-space"></div>
      </div>
      ${compareDockHTML()}
      <div class="ex-bottombar">
        <button class="ex-bb-item ${inCmp ? 'on' : ''}" data-bb-compare onclick="SLX.exCompareToggle('${u.id}',this)">${inCmp ? iconFill('graph', 22) : icon('graph', 22)}<span>${inCmp ? '对比中' : '对比'}</span></button>
        <button class="ex-bb-item" onclick="SLX.exEstimateOpen('${u.id}')">${icon('eye', 22)}<span>录取率</span></button>
        <button class="ex-bb-item ${isFav(u.id) ? 'on' : ''}" id="ex-bb-fav" onclick="SLX.exFav('${u.id}',this)">${isFav(u.id) ? iconFill('heart', 22) : icon('heart', 22)}<span>收藏</span></button>
        <button class="ex-bb-main" data-go-teachers>名师咨询</button>
      </div>
    </div>`;
  };

  /* 院校详情内事件委托（动态列表） */
  document.addEventListener('click', function (e) {
    const close = e.target.closest('[data-close-modal]');
    if (close) { SLX.closeModal(); return; }
    if (e.target.closest('[data-go-teacher]')) { SLX.closeModal(); SLX.go('student/teachers'); return; }
    if (e.target.closest('[data-go-teachers]')) { SLX.go('student/teachers'); return; }
    if (e.target.closest('[data-go-college]')) { SLX.go('student/college'); return; }
    const gu = e.target.closest('[data-go-uni]');
    if (gu) { SLX.closeModal(); SLX.go('student/university/' + gu.getAttribute('data-go-uni')); return; }
    const gm = e.target.closest('[data-major]');
    if (gm) { SLX.go('student/major/' + gm.getAttribute('data-major')); return; }
    const dp = e.target.closest('[data-prog]');
    if (dp) { SLX.exDeptProg(dp); return; }
    const like = e.target.closest('[data-qa-like]');
    if (like) { SLX.exQaLike(like.getAttribute('data-qa-like')); return; }
    const rep = e.target.closest('[data-qa-reply]');
    if (rep) { SLX.exQaReply(rep.getAttribute('data-qa-reply')); return; }
    const send = e.target.closest('[data-qa-send]');
    if (send) { SLX.exQaSend(send.getAttribute('data-qa-send')); return; }
    const cr = e.target.closest('[data-cremove]');
    if (cr) { SLX.exCompareRemove(cr.getAttribute('data-cremove')); return; }
    if (e.target.closest('[data-copen]')) { SLX.exCompareOpen(); return; }
    if (e.target.closest('[data-cclear]')) { SLX.exCompareClear(); return; }
    const photo = e.target.closest('[data-photo]');
    if (photo) { SLX.exGallery(); return; }
    const goComm = e.target.closest('[data-go="student/community"]');
    if (goComm) { SLX.go('student/community'); return; }
  });
  /* ==================== 3. 排名大全 ==================== */

  const RANK_BOARDS = {
    qs: { id: 'qs', key: 'qs2026', name: 'QS世界大学排名', en: 'QS World University Rankings', year: '2026', title: '2026世界大学排名', count: '1500', logo: 'home-rank-badge',
      intro: {
        head: 'QS 世界大学排名由英国 QS 公司发布，是全球关注度最高的大学排名之一，每年更新一次。',
        blocks: [
          'QS 排名以学术声誉、雇主声誉、师生比、单位教师论文引用、国际教职工比例与国际学生比例等指标进行综合评估，其中学术声誉与雇主声誉合计占比超过一半，因此更能反映院校的行业认可度与就业表现。',
          '排名结果可作为选校定位的参考之一，但不应作为唯一依据。建议结合目标专业的学科实力、课程设置、地理位置、学费与奖学金、就业数据等因素综合判断。',
          '对于申请硕士或博士的同学，专业排名、导师研究方向与科研资源往往比综合排名更重要。'
        ]
      } },
    the: { id: 'the', key: 'the2025', name: '泰晤士高等教育排名', en: 'Times Higher Education World University Rankings', year: '2025', title: '2025世界大学排名', count: '1963', logo: 'ex-the-logo',
      intro: {
        head: '泰晤士高等教育世界大学排名（THE World University Rankings）由英国《泰晤士高等教育》发布，是与 QS、US News、ARWU 并列的四大权威世界大学排名之一。',
        blocks: [
          'THE 排名从教学、研究、论文引用、国际视野与产业收入五个维度评估大学，指标体系更强调科研产出、教学环境与知识转化，2024 年起进一步引入了更多绩效指标。',
          'THE 同时发布学科排名、亚洲大学排名、年轻大学排名与影响力排名等专项榜单，适合关注科研实力、学科水平与国际化程度的申请者参考。',
          '排名每年更新，申请时请以院校官网与最新榜单为准。'
        ]
      } },
    usn: { id: 'usn', key: 'usn2025', name: 'US News 世界大学排名', en: 'US News Best Global Universities', year: '2025', title: '2025世界大学排名', count: '2250', logo: 'home-rank-badge',
      intro: {
        head: 'US News 世界大学排名由美国《美国新闻与世界报道》发布，侧重院校的学术研究表现与全球声誉。',
        blocks: [
          'US News 排名主要依据全球研究声誉、地区研究声誉、出版物、书籍、会议论文、高被引论文与国际合作等科研指标，因此对研究型大学与博士申请的参考价值较高。',
          '需要注意 US News 同时发布美国本土大学排名，其指标与世界排名不同；申请美国本科时，应结合本土排名、专业排名与就业资源综合比较。',
          '榜单仅反映特定评价体系下的相对位置，不代表单个专业或项目的实际录取难度。'
        ]
      } }
  };
  const RANK_ORGS = [RANK_BOARDS.the, RANK_BOARDS.qs, RANK_BOARDS.usn];
  const rankState = { q: '', type: '综合排名', scope: '世界' };
  const RANK_SCOPES = ['世界', '美国', '英国', '中国香港', '新加坡', '澳大利亚', '加拿大'];

  SLX.exRankSearch = function (v) {
    rankState.q = v || '';
    const list = document.getElementById('ex-rank-cards');
    if (list) list.innerHTML = rankCardsHTML();
  };
  SLX.exRankFilter = function (k) {
    if (k === 'org') {
      sheet(optionList('选择排名机构', RANK_ORGS.map((o) => o.name), RANK_BOARDS[SLX.tmp.rankBoard || 'qs'].name, 'exRankPickOrg'));
    } else if (k === 'type') {
      sheet(optionList('排名类型', ['综合排名', '学科排名', '地域排名'], rankState.type, 'exRankPickType'));
    } else {
      sheet(optionList('排名范围', RANK_SCOPES, rankState.scope, 'exRankPickScope'));
    }
  };
  SLX.exRankPickOrg = function (name) {
    const b = RANK_ORGS.find((o) => o.name === name);
    SLX.exCloseSheet();
    if (b) SLX.go('student/ranking/' + b.id);
  };
  SLX.exRankPickType = function (v) { rankState.type = v; SLX.exCloseSheet(); SLX.render(); };
  SLX.exRankPickScope = function (v) {
    rankState.scope = v;
    SLX.tmp.rankScope = v === '世界' ? '' : v;
    SLX.exCloseSheet();
    SLX.go('student/ranking/qs');
  };
  SLX.exRankBoard = function (id) { SLX.go('student/ranking/' + id); };
  SLX.exRankScopePick = function (v) {
    SLX.tmp.rankScope = v === '全部' ? '' : v;
    SLX.exCloseSheet();
    const list = document.getElementById('ex-rank-list');
    if (list) list.innerHTML = rankListHTML(SLX.tmp.rankBoard || 'qs');
    document.querySelectorAll('[data-rscope]').forEach((c) => c.classList.toggle('on', c.getAttribute('data-rscope') === v));
  };
  SLX.exRankIntro = function (id) { SLX.tmp.rankIntro = id; SLX.go('student/rank-intro'); };

  function rankCardsHTML() {
    const q = rankState.q.trim().toLowerCase();
    const list = RANK_ORGS.filter((o) => !q || (o.name + o.en + o.title).toLowerCase().indexOf(q) >= 0);
    if (!list.length) return empty('没有找到相关榜单', '试试更换关键词');
    return list.map((o) => `
      <div class="ex-rankcard" data-rankgo="${o.id}">
        <img class="ex-rank-badge" src="${img(o.logo)}" alt="${esc(o.name)}">
        <div class="grow">
          <div class="ex-rank-org">${esc(o.name)}</div>
          <div class="ex-rank-title">${esc(o.title)}</div>
        </div>
        ${icon('right', 20)}
      </div>`).join('');
  }

  SLX.views['student/rankings'] = function () {
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">排名大全</div><div class="ex-navright"></div></div>
      <div class="ex-college-search">${searchBar('搜索排名机构 / 榜单名称', 'ex-rank-q', rankState.q, "SLX.exRankSearch(this.value)")}</div>
      <div class="ex-fbar">
        <button class="ex-fb" data-fb="org" onclick="SLX.exRankFilter('org')"><span>${esc(RANK_BOARDS[SLX.tmp.rankBoard || 'qs'].name)}</span><i class="ex-caret"></i></button>
        <button class="ex-fb ${rankState.type !== '综合排名' ? 'on' : ''}" onclick="SLX.exRankFilter('type')"><span>${esc(rankState.type)}</span><i class="ex-caret"></i></button>
        <button class="ex-fb ${rankState.scope !== '世界' ? 'on' : ''}" onclick="SLX.exRankFilter('scope')"><span>${esc(rankState.scope)}</span><i class="ex-caret"></i></button>
      </div>
      ${rankState.type === '综合排名' ? `<div class="ex-rank-cards" id="ex-rank-cards">${rankCardsHTML()}</div>` :
        `<div class="ex-rank-cards">${empty(rankState.type + '榜单正在整理', '当前版本已上线三大权威综合排名，学科与地域榜单可先查看综合排名。', '<button class="btn btn-primary btn-sm" data-rank-reset-type>查看综合排名</button>')}</div>`}
      <div class="ex-bottom-space"></div>
    </div>`;
  };

  function rankListHTML(boardId) {
    const b = RANK_BOARDS[boardId] || RANK_BOARDS.qs;
    const scope = SLX.tmp.rankScope || '';
    const q = (SLX.tmp.rankQ || '').trim().toLowerCase();
    let rows = (D.rankings[b.key] || []).slice();
    if (scope) rows = rows.filter((r) => { const u = uid(r.uid); return u && u.country === scope; });
    if (q) rows = rows.filter((r) => { const u = uid(r.uid); return u && (u.name + u.en + u.abbr).toLowerCase().indexOf(q) >= 0; });
    if (!rows.length) return empty('该筛选条件下暂无院校', '试试切换国家/地区或清空搜索');
    return rows.map((r, i) => {
      const u = uid(r.uid); if (!u) return '';
      const cls = i === 0 ? 'c1' : i === 1 ? 'c2' : i === 2 ? 'c3' : '';
      const label = r.rank <= 3 ? 'Top' + r.rank : String(r.rank).padStart(2, '0');
      return `<div class="ex-rankrow" data-uid="${u.id}">
        <span class="ex-rankno ${cls}">${label}</span>
        ${logoHTML(u, D.universities.indexOf(u), 'sm')}
        <div class="grow"><div class="ex-uni-name">${esc(u.name)}</div><div class="ex-uni-en">${esc(u.en)} · ${esc(u.country)}</div></div>
        <span class="ex-rank-score">${esc(r.score)}</span>
      </div>`;
    }).join('');
  }

  SLX.views['student/ranking/:id'] = function (params) {
    const id = RANK_BOARDS[params.id] ? params.id : 'qs';
    SLX.tmp.rankBoard = id;
    const o = RANK_BOARDS[id];
    const scope = SLX.tmp.rankScope || '';
    const scopes = ['全部'].concat(RANK_SCOPES.slice(1));
    return `
    <div class="ex-page">
      <div class="ex-rank-hero">
        <img class="ex-hero-bg" src="${img('ex-campus-clean')}" alt="">
        <div class="ex-hero-mask"></div>
        <div class="ex-hero-nav"><button class="ex-hnav" onclick="SLX.back()">${icon('back', 24)}</button></div>
        <div class="ex-rank-hero-inner">
          <img class="ex-rank-badge lg" src="${img(o.logo)}" alt="">
          <div>
            <div class="ex-rh-org">${esc(o.name)}</div>
            <div class="ex-rh-title">${esc(o.title)}</div>
          </div>
        </div>
        <button class="ex-rh-intro" data-rank-intro="${id}">${esc(o.name)}排行榜介绍 ${icon('right', 16)}</button>
        <div class="ex-rh-count">共 ${o.count} 所院校 · 榜单得分 ${(D.rankings[o.key] || []).length} 所示例</div>
      </div>
      <div class="ex-rank-boardtabs">
        ${Object.keys(RANK_BOARDS).map((k) => `<button class="${k === id ? 'on' : ''}" data-rboard="${k}">${esc(RANK_BOARDS[k].name.split('世界')[0])}</button>`).join('')}
      </div>
      <div class="ex-college-search ex-rank-search">
        <div class="ex-search">${icon('search', 18)}<input id="ex-rank-q" value="${esc(SLX.tmp.rankQ || '')}" placeholder="搜索榜单内院校" oninput="SLX.exRankRowSearch(this.value)"></div>
      </div>
      <div class="ex-chiprow ex-rank-scopes">
        ${scopes.map((s) => `<button class="ex-chip ${(scope || '全部') === s ? 'on' : ''}" data-rscope="${s}">${esc(s)}</button>`).join('')}
      </div>
      <div class="ex-rank-list ex-sheet-top" id="ex-rank-list">${rankListHTML(id)}</div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };
  SLX.exRankRowSearch = function (v) {
    SLX.tmp.rankQ = v || '';
    const list = document.getElementById('ex-rank-list');
    if (list) list.innerHTML = rankListHTML(SLX.tmp.rankBoard || 'qs');
  };

  SLX.views['student/rank-intro'] = function () {
    const id = SLX.tmp.rankIntro || 'qs';
    const b = RANK_BOARDS[id] || RANK_BOARDS.qs;
    return `
    <div class="ex-page ex-intro-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">榜单介绍</div><div class="ex-navright"></div></div>
      <div class="ex-intro-switch">
        ${Object.keys(RANK_BOARDS).map((k) => `<button class="${k === id ? 'on' : ''}" data-intro-board="${k}">${esc(RANK_BOARDS[k].name.replace('世界大学排名', ''))}</button>`).join('')}
      </div>
      <div class="ex-intro-head">
        <img src="${img(b.logo)}" alt="${esc(b.name)}">
        <div><b>${esc(b.name)}</b><span>${esc(b.en)}</span></div>
      </div>
      <div class="ex-intro-body">
        <p>${esc(b.intro.head)}</p>
        ${b.intro.blocks.map((p) => `<p>${esc(p)}</p>`).join('')}
        <div class="ex-intro-cta">
          <button class="btn btn-primary btn-block" data-view-rank="${id}">查看${esc(b.name)}榜单</button>
        </div>
      </div>
    </div>`;
  };

  /* ==================== 4. 专业库 ==================== */

  const TAX = {
    '理科工科': { subs: ['计算机与信息', '工程学', '数学与统计学', '物理科学', '自然资源与保护'], items: ['计算机科学', '数据科学与人工智能', '软件工程', '电子电气工程', '机械工程', '数学与应用数学'] },
    '人文社科': { subs: ['教育学', '心理学', '社会学', '语言与文学', '历史与考古'], items: ['教育学', '心理学', '社会学', '英语语言文学', '历史学', '公共政策'] },
    '商科管理': { subs: ['金融', '会计', '工商管理', '市场营销', '经济学'], items: ['金融学', '会计学', '工商管理', '市场营销', '经济学', '商业分析'] },
    '医药生物': { subs: ['临床医学', '药学', '生物科学', '公共卫生', '护理学'], items: ['临床医学', '药学', '生物科学', '公共卫生', '护理学'] },
    '艺术建筑': { subs: ['设计与应用艺术', '视觉与表演艺术', '建筑与规划', '传媒与影视', '音乐与舞蹈'], items: ['视觉传达设计', '工业设计', '商业摄影', '时尚/服装设计', '室内设计', '平面设计', '插画'] }
  };
  const majorState = { cat: '理科工科', sub: '计算机与信息', q: '', sort: 'hot' };

  function majorCatOf(m) {
    if (m.field === '商科') return '商科管理';
    if (m.field === '艺术设计') return '艺术建筑';
    if (m.field === '计算机与信息') return '理科工科';
    if (m.field === '医药') return '医药生物';
    return '人文社科';
  }
  function majorDisplayName(m) { return m.name; }

  SLX.exMajorCat = function (cat) { majorState.cat = cat; majorState.sub = TAX[cat].subs[0]; SLX.render(); };
  SLX.exMajorSub = function (sub) { majorState.sub = sub; SLX.render(); };
  SLX.exMajorSearch = function (v) { majorState.q = v || ''; const el = document.getElementById('ex-major-right'); if (el) el.innerHTML = majorRightHTML(); };
  SLX.exMajorSort = function () {
    SLX.sheet({
      title: '排序方式',
      items: [{ label: '热门优先', active: majorState.sort === 'hot', onClick: function () { majorState.sort = 'hot'; SLX.render(); } },
        { label: '名称 A-Z', active: majorState.sort === 'name', onClick: function () { majorState.sort = 'name'; SLX.render(); } }]
    });
  };
  SLX.exMajorPickItem = function (name) {
    const m = D.majors.find((x) => majorDisplayName(x).indexOf(name.slice(0, 2)) >= 0 || x.name.indexOf(name.slice(0, 2)) >= 0);
    if (m) SLX.go('student/major/' + m.id);
    else SLX.exMajorTaxDetail(name);
  };
  SLX.exMajorTaxDetail = function (name) {
    const related = D.majors.filter((m) => (m.name + m.field + (m.intro || '')).indexOf(name.slice(0, 2)) >= 0).slice(0, 3);
    SLX.modal(`<div class="ex-modal">
      <div class="ex-modal-h">${esc(name)}</div>
      <p class="ex-p">${esc(name)}是海外院校常见的专业方向之一，通常涉及系统的专业理论、研究方法与实践训练。不同国家与院校的课程设置、申请要求差异较大，建议结合目标院校官网与自身背景进一步规划。</p>
      ${related.length ? `<div class="ex-modal-sub">可先了解这些相关专业：</div><div class="ex-modal-links">${related.map((m) => `<button data-major="${m.id}">${esc(m.name)}</button>`).join('')}</div>` : ''}
      <div class="ex-modal-actions"><button class="btn btn-primary btn-block" data-close-modal>知道了</button></div>
    </div>`);
  };

  function majorRightHTML() {
    const q = (majorState.q || '').trim();
    const tax = TAX[majorState.cat];
    /* 有关键词时全局搜索所有门类；无关键词时按左侧学科分类展示 */
    let matched = D.majors.filter((m) => {
      if (q) return (m.name + m.en + m.field + (m.intro || '')).toLowerCase().indexOf(q.toLowerCase()) >= 0;
      return majorCatOf(m) === majorState.cat;
    });
    if (majorState.sort === 'name') matched.sort((a, b) => a.name.localeCompare(b.name, 'zh'));
    else matched.sort((a, b) => (+b.hot || 0) - (+a.hot || 0));
    let items = [];
    if (!q) {
      items = tax.items.slice();
    }
    if (!matched.length && !items.length) return empty('暂无相关专业', '换个关键词或学科门类试试');
    const realRows = matched.map((m) => `<div class="ex-major-row is-link" data-major="${m.id}">
      <b>${esc(m.name)}</b><span class="ex-major-en">${esc(m.en)} · ${esc(m.field)}</span>
      <i class="ex-hot">热度 ${esc(m.hot)}</i></div>`).join('');
    const taxRows = items.map((it) => `<div class="ex-major-row ${it === majorState.sub ? 'is-active' : ''}" data-tax="${esc(it)}">${esc(it)}</div>`).join('');
    return (q ? '<div class="ex-result-count">全局匹配 ' + matched.length + ' 个专业</div>' : '') + realRows + taxRows;
  }

  function promoCardsHTML() {
    return `<div class="ex-promos">
      <button type="button" class="ex-promo" data-eval="degree">
        <div class="ex-promo-txt"><b>学历提升评估</b><span>制定学历提升计划</span></div>
        <span class="ex-promo-arrow">${icon('right', 18)}</span>
        <img src="${img('ex-gradcap')}" alt="">
      </button>
      <button type="button" class="ex-promo" data-eval="immig">
        <div class="ex-promo-txt"><b>移民评估</b><span>您是否符合移民条件</span></div>
        <span class="ex-promo-arrow">${icon('right', 18)}</span>
        <img src="${img('ex-globe')}" alt="">
      </button>
    </div>`;
  }

  SLX.views['student/majors'] = function () {
    const cats = Object.keys(TAX);
    const subs = TAX[majorState.cat].subs;
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">专业库</div><div class="ex-navright"></div></div>
      <div class="ex-college-search">${searchBar('搜索专业名称 / 英文名', 'ex-major-q', majorState.q, "SLX.exMajorSearch(this.value)")}</div>
      <div class="ex-pad">${promoCardsHTML()}</div>
      <div class="ex-cattabs">
        ${cats.map((c) => `<button class="${majorState.cat === c ? 'on' : ''}" data-mcat="${c}">${c}</button>`).join('')}
        <button class="ex-cattab-sort" onclick="SLX.exMajorSort()">${icon('filter', 15)} 排序</button>
      </div>
      <div class="ex-major-body">
        <div class="ex-major-left">
          ${subs.map((s) => `<button class="${majorState.sub === s ? 'on' : ''}" data-msub="${esc(s)}">${esc(s)}</button>`).join('')}
        </div>
        <div class="ex-major-right" id="ex-major-right">${majorRightHTML()}</div>
      </div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };

  /* ==================== 5. 专业详情 ==================== */

  const MAJOR_TABS = ['专业简介', '院校项目', '相关圈子', '成功案例'];
  const majorTabState = {};
  const GENERIC_BRANCHES = [
    { n: '核心方向', en: 'Core Focus', d: '该方向围绕专业基础理论、研究方法与行业实践展开，通常包含核心课程、选修模块与毕业项目。' },
    { n: '实践与应用', en: 'Practice & Application', d: '通过实习、工作室、项目制学习与企业合作，将理论应用于真实业务场景，提升就业竞争力。' },
    { n: '研究与深造', en: 'Research & Further Study', d: '面向继续攻读硕士、博士的学生，提供科研训练、论文写作与导师匹配支持。' }
  ];

  function majorInfoCard(m) {
    const fav = inSet('majorFavs', m.id);
    return `<div class="ex-m-hero">
      <div class="ex-m-hero-bg"></div>
      <div class="ex-m-nav">
        <button class="ex-hnav" onclick="SLX.back()">${icon('back', 24)}</button>
        <div class="ex-m-actions">
          <button class="ex-hnav" data-mfav="${m.id}" aria-label="收藏">${fav ? iconFill('heart', 22) : icon('heart', 22)}</button>
          <button class="ex-hnav" data-mshare="${m.id}" aria-label="分享">${I('share', 22)}</button>
        </div>
      </div>
      <div class="ex-m-card">
        <div class="ex-m-name">${esc(m.name)}</div>
        <div class="ex-m-en">${esc(m.en)}</div>
        <div class="ex-m-cat">所属门类：<span>${esc(m.field)}</span></div>
        <div class="ex-m-cat">热门指数：<span>${esc(m.hot)}</span></div>
      </div>
    </div>`;
  }

  function majorIntroHTML(m) {
    const branches = m.branches || GENERIC_BRANCHES;
    const courses = m.courses || [['专业核心课程', 'Core Courses'], ['研究方法', 'Research Methods'], ['毕业项目', 'Capstone Project']];
    const jobs = m.jobs || [['相关岗位', 'Related Roles', '$90,000'], ['资深岗位', 'Senior Roles', '$120,000'], ['管理岗位', 'Management Roles', '$150,000']];
    return `
      <div class="ex-sec">
        <div class="ex-sec-h">专业定义</div>
        <p class="ex-p" id="ex-m-intro">${esc(m.intro)}<button class="ex-inline-more" data-m-more>展开全部</button></p>
      </div>
      <div class="ex-sec">
        <div class="ex-sec-h">专业分支</div>
        <div class="ex-branches">
          ${branches.map((b, i) => `
          <div class="ex-branch ${['pink', 'orange', 'green', 'blue', 'cyan', 'purple', 'pink2'][i % 7]} ${i === 0 ? 'open' : ''}">
            <button class="ex-branch-h" data-branch>
              <span><b>${esc(b.n)}</b><em>${esc(b.en)}</em></span>
              <i class="ex-caret ${i === 0 ? 'up' : ''}"></i>
            </button>
            <div class="ex-branch-b">${esc(b.d)}</div>
          </div>`).join('')}
        </div>
      </div>
      <div class="ex-sec">
        <div class="ex-sec-h">经典课程</div>
        ${courses.map(([n, en]) => `<div class="ex-course"><b>${esc(n)}</b><span>${esc(en)}</span></div>`).join('')}
      </div>
      <div class="ex-sec">
        <div class="ex-sec-h">就业形势</div>
        <p class="ex-p">${esc(m.name)}毕业生的就业方向覆盖行业龙头企业、互联网与金融机构、科研院所及政府公共部门。随着行业数字化与交叉学科发展，具备复合能力的毕业生更具竞争力。</p>
      </div>
      <div class="ex-sec">
        <div class="ex-sec-h">岗位与薪资（参考）</div>
        ${jobs.map(([n, en, sal]) => `<div class="ex-job"><div><b>${esc(n)}</b><span>${esc(en)}</span></div><div class="ex-sal"><b>${esc(sal)}</b><em>平均年薪</em></div></div>`).join('')}
      </div>`;
  }

  function majorSchoolsHTML(m) {
    const schools = (m.schools || []).map((id) => uid(id)).filter(Boolean);
    if (!schools.length) return empty('暂无关联院校', '可先浏览院校库');
    return `<div class="ex-m-filter"><span>全球院校 ${schools.length} 所</span><span>按综合排名</span></div>` +
      schools.map((u, i) => {
        const related = (u.majors || []).map((midv) => mid(midv)).filter(Boolean).slice(0, 3);
        return `<div class="ex-m-schoolcard">
          <div class="ex-m-school-h" data-uid="${u.id}">
            ${logoHTML(u, i, 'sm')}
            <div class="grow"><b>${esc(u.name)}</b><span>${esc(u.en)} · ${esc(u.country)}</span></div>
            ${icon('right', 18)}
          </div>
          <div class="ex-m-progs">
            ${related.map((mm) => `<button class="ex-m-prog" data-major="${mm.id}"><b>${esc(mm.name)}</b><span>${esc(mm.en)}</span></button>`).join('')}
          </div>
        </div>`;
      }).join('');
  }

  function majorCirclesHTML(m) {
    return [0, 1, 2].map((i) => `
      <div class="ex-circle-card">
        <p>正在准备${esc(m.name)}申请，想问问大家的背景提升与选校经验，欢迎交流～</p>
        <div class="ex-circle-foot"><span class="ex-ava-sm">${['张', '李', '王'][i]}</span><b>${['张小花', '李同学', '王学长'][i]}</b><span>${icon('heart', 14)} ${[1540, 862, 431][i]}</span></div>
      </div>`).join('') +
      '<button class="btn btn-ghost btn-block" data-go-community>去圈子看更多讨论</button>';
  }

  function majorCasesHTML(m) {
    const list = (m.cases || []).map((id) => D.cases.find((c) => c.id === id)).filter(Boolean);
    if (!list.length) return empty('暂无该专业的成功案例', '可先查看全部案例');
    return list.map((c) => caseCardHTML(c)).join('');
  }

  SLX.exMajorTab = function (id, tab) {
    majorTabState[id] = tab;
    document.querySelectorAll('[data-mtab]').forEach((b) => b.classList.toggle('on', b.getAttribute('data-mtab') === tab));
    const body = document.getElementById('ex-mtab-body');
    const m = mid(id);
    if (!body || !m) return;
    body.innerHTML = tab === '院校项目' ? majorSchoolsHTML(m) : tab === '相关圈子' ? majorCirclesHTML(m) : tab === '成功案例' ? majorCasesHTML(m) : majorIntroHTML(m);
  };
  SLX.exBranch = function (btn) {
    const box = btn.parentElement;
    box.classList.toggle('open');
    const caret = btn.querySelector('.ex-caret');
    if (caret) caret.classList.toggle('up', box.classList.contains('open'));
  };

  SLX.views['student/major/:id'] = function (params) {
    const m = mid(params.id);
    if (!m) return `<div class="ex-page">${nav('专业详情')}${empty('专业不存在', '返回专业库', '<button class="btn btn-primary btn-sm" data-go-majors>返回专业库</button>')}</div>`;
    const tab = majorTabState[m.id] || '专业简介';
    return `
    <div class="ex-page ex-major-detail">
      ${majorInfoCard(m)}
      <div class="ex-m-sheet">
        <div class="ex-tabs ex-mtabs">
          ${MAJOR_TABS.map((t) => `<button data-mtab="${t}" class="${tab === t ? 'on' : ''}" onclick="SLX.exMajorTab('${m.id}','${t}')">${t}</button>`).join('')}
        </div>
        <div class="ex-tabbody" id="ex-mtab-body">
          ${tab === '院校项目' ? majorSchoolsHTML(m) : tab === '相关圈子' ? majorCirclesHTML(m) : tab === '成功案例' ? majorCasesHTML(m) : majorIntroHTML(m)}
        </div>
        <div class="ex-bottom-space"></div>
      </div>
      <div class="ex-bottombar single">
        <button class="ex-bb-main grow" data-go-cases>查看相关成功案例</button>
      </div>
    </div>`;
  };

  /* ==================== 6. 全球案例 ==================== */

  const caseState = { q: '', stage: '全部', country: '全部', dir: '全部' };
  const CASE_STAGES = ['全部', '本科', '硕士', '博士'];
  const CASE_DIRS = ['全部', '理科工科', '商科管理', '人文社科', '艺术设计', '医药生物'];

  function caseMatch(c) {
    if (caseState.q) {
      const hay = [c.name, c.title, c.school, c.offer, c.gpa, c.lang, c.country, c.stage, c.dir].join(' ').toLowerCase();
      if (hay.indexOf(caseState.q.toLowerCase()) < 0) return false;
    }
    if (caseState.stage !== '全部' && c.stage !== caseState.stage) return false;
    if (caseState.country !== '全部' && c.country !== caseState.country) return false;
    if (caseState.dir !== '全部' && c.dir !== caseState.dir) return false;
    return true;
  }

  function caseCardHTML(c) {
    const u = uid(c.uid);
    return `<div class="ex-casecard" data-cid="${c.id}">
      <div class="ex-case-top"><b>${esc(c.name || c.title)}</b><span>${esc(c.year || '')}</span></div>
      <div class="ex-gpa">GPA <em>${esc(c.gpa || '—')}</em> · ${esc(c.lang || '')}</div>
      <div class="ex-tags ex-case-tags">
        <span class="ex-tag ex-tag-outline">${esc(c.stage || '申请')}</span>
        <span class="ex-tag ex-tag-outline">${esc(c.dir || '综合')}</span>
        <span class="ex-tag ex-tag-outline">${esc(c.country || '')}</span>
      </div>
      <div class="ex-case-tiles">
        <div class="ex-case-tile" data-uid="${c.uid}">
          ${u ? logoHTML(u, D.universities.indexOf(u)) : '<div class="ex-logo">校</div>'}
          <b>${esc(c.offer || (u ? u.name : ''))}</b>
          <span>${esc(c.school || '')}</span>
        </div>
      </div>
      <div class="ex-case-foot">
        <span class="ex-case-likes">${icon('heart', 14)} ${fmt(c.likes || 0)}</span>
        <span class="ex-case-more">查看案例 ${icon('right', 14)}</span>
      </div>
    </div>`;
  }

  SLX.exCaseSearch = function (v) { caseState.q = v || ''; refreshCaseList(); };
  SLX.exCasePick = function (k) {
    if (k === 'stage') sheet(optionList('申请阶段', CASE_STAGES, caseState.stage, 'exCasePickStage'));
    else if (k === 'country') sheet(optionList('国家/地区', ['全部'].concat(D.countries.slice(1)), caseState.country, 'exCasePickCountry'));
    else sheet(optionList('专业方向', CASE_DIRS, caseState.dir, 'exCasePickDir'));
  };
  SLX.exCasePickStage = function (v) { caseState.stage = v; SLX.exCloseSheet(); refreshCaseList(); };
  SLX.exCasePickCountry = function (v) { caseState.country = v; SLX.exCloseSheet(); refreshCaseList(); };
  SLX.exCasePickDir = function (v) { caseState.dir = v; SLX.exCloseSheet(); refreshCaseList(); };
  SLX.exCaseClear = function () {
    caseState.q = ''; caseState.stage = '全部'; caseState.country = '全部'; caseState.dir = '全部';
    const input = document.getElementById('ex-case-q');
    if (input) input.value = '';
    refreshCaseList();
  };
  function refreshCaseList() {
    const box = document.getElementById('ex-case-list');
    if (!box) return;
    const list = D.cases.filter(caseMatch);
    box.innerHTML = list.length
      ? `<div class="ex-result-count">共 ${list.length} 个真实案例</div>` + list.map(caseCardHTML).join('')
      : empty('没有符合条件的案例', '试试调整筛选条件', '<button class="btn btn-primary btn-sm" data-case-clear>清空筛选</button>');
    document.querySelectorAll('[data-cfbar]').forEach((b) => {
      const k = b.getAttribute('data-cfbar');
      const val = caseState[k];
      const lab = b.querySelector('.ex-fb-txt');
      if (lab) lab.textContent = val === '全部' ? { stage: '申请阶段', country: '国家/地区', dir: '专业方向' }[k] : val;
      b.classList.toggle('on', val !== '全部');
    });
  }

  SLX.views['student/cases'] = function () {
    if (SLX.tmp.caseUid) { caseState.q = ''; caseState.country = '全部'; caseState.stage = '全部'; caseState.dir = '全部'; }
    const presetUid = SLX.tmp.caseUid;
    if (presetUid) {
      const u = uid(presetUid);
      if (u) { caseState.q = u.name; }
    }
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">全球案例</div><div class="ex-navright"></div></div>
      <div class="ex-college-search">${searchBar('搜索院校 / 专业 / 录取结果', 'ex-case-q', caseState.q, "SLX.exCaseSearch(this.value)")}</div>
      <div class="ex-fbar">
        <button class="ex-fb ${caseState.stage !== '全部' ? 'on' : ''}" data-cfbar="stage" onclick="SLX.exCasePick('stage')"><span class="ex-fb-txt">${caseState.stage === '全部' ? '申请阶段' : esc(caseState.stage)}</span><i class="ex-caret"></i></button>
        <button class="ex-fb ${caseState.country !== '全部' ? 'on' : ''}" data-cfbar="country" onclick="SLX.exCasePick('country')"><span class="ex-fb-txt">${caseState.country === '全部' ? '国家/地区' : esc(caseState.country)}</span><i class="ex-caret"></i></button>
        <button class="ex-fb ${caseState.dir !== '全部' ? 'on' : ''}" data-cfbar="dir" onclick="SLX.exCasePick('dir')"><span class="ex-fb-txt">${caseState.dir === '全部' ? '专业方向' : esc(caseState.dir)}</span><i class="ex-caret"></i></button>
      </div>
      <div class="ex-pad">${promoCardsHTML()}</div>
      <div class="ex-case-list" id="ex-case-list">${D.cases.filter(caseMatch).map(caseCardHTML).join('') || empty('没有符合条件的案例', '试试调整筛选条件', '<button class="btn btn-primary btn-sm" data-case-clear>清空筛选</button>')}</div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };

  const CASE_TABS = ['案例信息', '案例故事', '深度分析', '相关案例'];
  const caseTabState = {};

  SLX.exCaseTab = function (id, tab) {
    caseTabState[id] = tab;
    document.querySelectorAll('[data-ctab]').forEach((b) => b.classList.toggle('on', b.getAttribute('data-ctab') === tab));
    const body = document.getElementById('ex-ctab-body');
    const c = D.cases.find((x) => x.id === id);
    if (!body || !c) return;
    body.innerHTML = caseTabBody(c, tab);
  };

  function caseTabBody(c, tab) {
    const u = uid(c.uid);
    if (tab === '案例故事') return `<div class="ex-sec"><p class="ex-p">${esc(c.desc || '该案例的详细申请故事正在整理中，可先查看案例背景与时间线。')}</p></div>`;
    if (tab === '深度分析') {
      const adv = c.advice || ['建议结合自身背景与目标项目要求，提前规划科研、实习与语言成绩。'];
      return `<div class="ex-sec"><div class="ex-sec-h">顾问建议</div><div class="ex-advice-list">${adv.map((a, i) => `<div><i>${i + 1}</i><p>${esc(a)}</p></div>`).join('')}</div></div>`;
    }
    if (tab === '相关案例') {
      const rel = D.cases.filter((x) => x.id !== c.id && (x.dir === c.dir || x.country === c.country)).slice(0, 4);
      return rel.length ? rel.map(caseCardHTML).join('') : empty('暂无更多相关案例');
    }
    /* 案例信息 */
    return `
      <div class="ex-sec">
        <div class="ex-sec-h">申请意向</div>
        ${kvRows([
          ['申请阶段', c.stage], ['目标国家', c.country], ['专业方向', c.dir], ['申请年份', c.year], ['录取结果', c.offer]
        ])}
      </div>
      <div class="ex-sec">
        <div class="ex-sec-h">申请背景</div>
        ${kvRows([['本科院校', c.school], ['GPA / 成绩', c.gpa], ['语言成绩', c.lang]])}
      </div>
      ${c.timeline && c.timeline.length ? `<div class="ex-sec">
        <div class="ex-sec-h">申请时间线</div>
        <div class="ex-timeline">${c.timeline.map((t) => `<div class="ex-tl-item"><span class="ex-tl-dot"></span><div><b>${esc(t.t)}</b><p>${esc(t.e)}</p></div></div>`).join('')}</div>
      </div>` : ''}
      ${u ? `<div class="ex-sec">
        <div class="ex-sec-h">相关院校</div>
        <div class="ex-rel-school" data-uid="${u.id}">
          ${logoHTML(u, D.universities.indexOf(u), 'sm')}
          <div class="grow"><b>${esc(u.name)}</b><span>${esc(u.en)} · ${esc(u.country)}</span></div>
          ${icon('right', 18)}
        </div>
      </div>` : ''}`;
  }

  SLX.views['student/case/:id'] = function (params) {
    const c = D.cases.find((x) => x.id === params.id);
    if (!c) return `<div class="ex-page">${nav('案例详情')}${empty('案例不存在', '', '<button class="btn btn-primary btn-sm" data-go-cases>返回案例列表</button>')}</div>`;
    const u = uid(c.uid);
    const tab = caseTabState[c.id] || '案例信息';
    const followed = state.caseFollow[c.id];
    const fav = inSet('caseFavs', c.id);
    return `
    <div class="ex-page ex-case-detail">
      <div class="ex-case-topbar">
        <button class="ex-hnav" onclick="SLX.back()">${icon('back', 24)}</button>
        <div class="ex-top-actions">
          <button class="ex-hnav" data-case-fav="${c.id}" aria-label="收藏">${fav ? iconFill('heart', 22) : icon('heart', 22)}</button>
          <button class="ex-hnav" data-case-share="${c.id}" aria-label="分享">${I('share', 22)}</button>
        </div>
      </div>
      <div class="ex-case-head">
        <div class="ex-case-title">${esc(c.name || c.title)}</div>
        <div class="ex-case-eye">${icon('eye', 15)} ${fmt(c.likes || 0)}</div>
        <div class="ex-tags ex-case-tags" style="margin-top:10px">
          <span class="ex-tag ex-tag-yellow">${esc(c.stage)}</span>
          <span class="ex-tag ex-tag-outline">${esc(c.dir)}</span>
          <span class="ex-tag ex-tag-outline">${esc(c.country)}</span>
        </div>
      </div>
      <div class="ex-author">
        <img src="${img('ex-teacher-avatar')}" alt="">
        <div class="grow"><div class="ex-author-name">${esc(c.school || '留学案例')}</div>
        <div class="ex-author-verified">${I('checkCircle', 14)} 真实申请案例 · 已脱敏</div></div>
        <button class="ex-follow ${followed ? 'followed' : ''}" data-case-follow="${c.id}">${followed ? '已关注' : '关注'}</button>
      </div>
      <div class="ex-tabs ex-ctabs">
        ${CASE_TABS.map((t) => `<button data-ctab="${t}" class="${tab === t ? 'on' : ''}" onclick="SLX.exCaseTab('${c.id}','${t}')">${t}</button>`).join('')}
      </div>
      <div class="ex-tabbody" id="ex-ctab-body">${caseTabBody(c, tab)}</div>
      <div class="ex-bottom-space"></div>
      <div class="ex-bottombar single">
        <button class="ex-bb-main grow" data-go-teacher>预约同款规划</button>
      </div>
    </div>`;
  };

  /* ==================== 7. 招生项目 ==================== */

  const pjState = { type: '全部', stage: '全部', country: '全部', rank: '全部', q: '' };
  function pjMatch(p) {
    if (pjState.type !== '全部' && p.type !== pjState.type) return false;
    if (pjState.stage !== '全部' && p.stage !== pjState.stage) return false;
    if (pjState.country !== '全部' && p.country !== pjState.country) return false;
    if (pjState.rank !== '全部') {
      const u = uid(p.uid); const qs = u ? u.qs : 999;
      const max = pjState.rank === 'TOP10' ? 10 : pjState.rank === 'TOP30' ? 30 : 50;
      if (qs > max) return false;
    }
    if (pjState.q) {
      const hay = [p.name, p.en, p.school, p.desc, (p.tags || []).join(' ')].join(' ').toLowerCase();
      if (hay.indexOf(pjState.q.toLowerCase()) < 0) return false;
    }
    return true;
  }
  SLX.exPjSearch = function (v) { pjState.q = v || ''; refreshPjList(); };
  SLX.exPjType = function (t) { pjState.type = t; refreshPjList(); };
  SLX.exPjFilter = function (k) {
    if (k === 'stage') sheet(optionList('申请阶段', ['全部', '本科', '硕士', '博士'], pjState.stage, 'exPjPick'));
    else if (k === 'country') sheet(optionList('国家/地区', ['全部'].concat(D.countries.slice(1)), pjState.country, 'exPjPick'));
    else sheet(optionList('院校排名', ['全部', 'TOP10', 'TOP30', 'TOP50'], pjState.rank, 'exPjPick'));
  };
  SLX.exPjPick = function (v) {
    const k = SLX.tmp.pjFilterKey || 'stage';
    pjState[k] = v;
    SLX.exCloseSheet();
    refreshPjList();
  };
  function pjCardHTML(p) {
    const u = uid(p.uid);
    return `<div class="ex-projrow" data-pid="${p.id}">
      <span class="ex-schoolchip">${icon('school', 16)}${esc(p.school)}</span>
      <div class="ex-proj-name">${esc(p.name)}</div>
      <div class="ex-proj-en">${esc(p.en || '')}</div>
      <div class="ex-proj-meta">
        <span>${icon('clock', 14)} ${esc(p.duration)}</span>
        <span>${icon('pin', 14)} ${esc(p.country)}</span>
        <span class="ex-pj-seats">${esc(p.seats || '余位有限')}</span>
      </div>
      <div class="ex-tags-row" style="margin-top:10px">${(p.tags || []).slice(0, 3).map((t) => `<span class="ex-tag ex-tag-outline">${esc(t)}</span>`).join('')}</div>
      <div class="ex-proj-foot">
        <b class="ex-price">${esc(p.price)}</b>
        <span class="ex-proj-go">查看详情 ${icon('right', 14)}</span>
      </div>
    </div>`;
  }
  function refreshPjList() {
    const box = document.getElementById('ex-pj-list');
    if (!box) return;
    const list = D.projects.filter(pjMatch);
    box.innerHTML = list.length ? list.map(pjCardHTML).join('') : empty('没有符合条件的项目', '试试调整筛选', '<button class="btn btn-primary btn-sm" data-pj-clear>清空筛选</button>');
    document.querySelectorAll('[data-pjfbar]').forEach((b) => {
      const k = b.getAttribute('data-pjfbar');
      const val = pjState[k];
      const lab = b.querySelector('.ex-fb-txt');
      if (lab) lab.textContent = val === '全部' ? { stage: '申请阶段', country: '国家/地区', rank: '院校排名' }[k] : val;
      b.classList.toggle('on', val !== '全部');
    });
  }

  SLX.views['student/projects'] = function () {
    const types = ['全部'].concat(Array.from(new Set(D.projects.map((p) => p.type))));
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">招生项目</div><div class="ex-navright"></div></div>
      <div class="ex-college-search">${searchBar('搜索项目 / 院校 / 关键词', 'ex-pj-q', pjState.q, "SLX.exPjSearch(this.value)")}</div>
      <div class="ex-chiprow">${types.map((t) => `<button class="ex-chip ${pjState.type === t ? 'on' : ''}" data-pjtype="${esc(t)}">${esc(t)}</button>`).join('')}</div>
      <div class="ex-fbar">
        <button class="ex-fb ${pjState.stage !== '全部' ? 'on' : ''}" data-pjfbar="stage" onclick="SLX.exPjOpenFilter('stage')"><span class="ex-fb-txt">${pjState.stage === '全部' ? '申请阶段' : esc(pjState.stage)}</span><i class="ex-caret"></i></button>
        <button class="ex-fb ${pjState.country !== '全部' ? 'on' : ''}" data-pjfbar="country" onclick="SLX.exPjOpenFilter('country')"><span class="ex-fb-txt">${pjState.country === '全部' ? '国家/地区' : esc(pjState.country)}</span><i class="ex-caret"></i></button>
        <button class="ex-fb ${pjState.rank !== '全部' ? 'on' : ''}" data-pjfbar="rank" onclick="SLX.exPjOpenFilter('rank')"><span class="ex-fb-txt">${pjState.rank === '全部' ? '院校排名' : esc(pjState.rank)}</span><i class="ex-caret"></i></button>
      </div>
      <div class="ex-projlist" id="ex-pj-list">${D.projects.filter(pjMatch).map(pjCardHTML).join('')}</div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };
  SLX.exPjOpenFilter = function (k) { SLX.tmp.pjFilterKey = k; SLX.exPjFilter(k); };
  SLX.exPjClear = function () {
    pjState.q = ''; pjState.type = '全部'; pjState.stage = '全部'; pjState.country = '全部'; pjState.rank = '全部';
    const input = document.getElementById('ex-pj-q');
    if (input) input.value = '';
    refreshPjList();
  };

  SLX.exPjSignup = function (id) {
    const p = D.projects.find((x) => x.id === id);
    if (!p) return;
    if (state.projectEnrolled.indexOf(id) >= 0) {
      const order = state.extOrders.find((o) => o.pid === id);
      SLX.modal(`<div class="ex-modal">
        <div class="ex-modal-h">已报名</div>
        <p class="ex-p">你已报名「${esc(p.name)}」，订单号 ${esc(order ? order.id : '')}，可在「我的订单」中查看支付与进度。</p>
        <button class="btn btn-primary btn-block" data-go-orders>查看我的订单</button>
      </div>`);
      return;
    }
    SLX.confirm({
      title: '确认报名信息',
      text: '项目：' + p.name + '\n费用：' + p.price + '（含学费与项目服务费）\n报名后请在 24 小时内完成支付，超时订单将自动取消。',
      okText: '确认提交',
      onOk: function () {
        const no = 'SLX' + new Date().toISOString().slice(0, 10).replace(/-/g, '') + String(Date.now()).slice(-6);
        const now = new Date();
        const pad = (n) => String(n).padStart(2, '0');
        const time = now.getFullYear() + '-' + pad(now.getMonth() + 1) + '-' + pad(now.getDate()) + ' ' + pad(now.getHours()) + ':' + pad(now.getMinutes());
        const order = { id: no, pid: p.id, name: p.name, status: '待支付', price: p.price, time: time, cta: '去支付', kind: 'project' };
        state.extOrders.unshift(order);
        if (D.orders && !D.orders.some((o) => o.id === no)) D.orders.unshift(order);
        if (state.projectEnrolled.indexOf(id) < 0) state.projectEnrolled.push(id);
        save();
        SLX.modal(`<div class="ex-modal ex-success">
          <div class="ex-success-ic">${okCircle(56)}</div>
          <div class="ex-success-title">报名提交成功</div>
          <p class="ex-p">订单号 <b>${esc(no)}</b><br>请尽快完成支付，顾问将在 1 个工作日内联系你。</p>
          <div class="ex-modal-actions">
            <button class="btn btn-ghost" data-close-modal>继续浏览</button>
            <button class="btn btn-primary" data-go-orders>查看订单</button>
          </div>
        </div>`);
      }
    });
  };

  SLX.views['student/project/:id'] = function (params) {
    const p = D.projects.find((x) => x.id === params.id);
    if (!p) return `<div class="ex-page">${nav('项目详情')}${empty('项目不存在', '', '<button class="btn btn-primary btn-sm" data-go-projects>返回项目列表</button>')}</div>`;
    const enrolled = state.projectEnrolled.indexOf(p.id) >= 0;
    const u = uid(p.uid);
    return `
    <div class="ex-page ex-pj-detail">
      <div class="ex-pj-head">
        <div class="grow">
          <span class="ex-schoolchip">${icon('school', 16)}${esc(p.school)}</span>
          <div class="ex-pj-title">${esc(p.name)}</div>
          <div class="ex-pj-en">${esc(p.en || '')}</div>
        </div>
        <button class="ex-cs-sticker" data-cs="${p.id}"><span>留学顾问<br>在线咨询</span><img src="${img('ex-cs-girl')}" alt=""></button>
      </div>
      <div class="ex-infocard">
        <div class="ex-info-head"><div class="ex-info-name" style="font-size:18px">${esc(p.name)}</div></div>
        ${kvRows([
          ['项目类型', p.type], ['申请阶段', p.stage], ['国家/地区', p.country],
          ['截止时间', p.deadline], ['项目周期', p.duration], ['剩余名额', p.seats || '以实际为准']
        ])}
        <div class="ex-tags-row" style="margin-top:12px">${(p.tags || []).map((t) => `<span class="ex-tag ex-tag-yellow">${esc(t)}</span>`).join('')}</div>
      </div>
      <div class="ex-infocard">
        <div class="ex-sec-h">项目介绍</div>
        <p class="ex-p">${esc(p.desc)}</p>
        ${(p.highlights || []).length ? `<div class="ex-highlight-list">${p.highlights.map((h) => `<div>${icon('checkCircle', 16)}<span>${esc(h)}</span></div>`).join('')}</div>` : ''}
      </div>
      ${(p.schedule || []).length ? `<div class="ex-infocard">
        <div class="ex-sec-h">项目日程</div>
        <div class="ex-timeline">${p.schedule.map((s) => `<div class="ex-tl-item"><span class="ex-tl-dot"></span><div><b>${esc(s.d)}</b><p>${esc(s.e)}</p></div></div>`).join('')}</div>
      </div>` : ''}
      <div class="ex-infocard">
        <div class="ex-sec-h">费用说明</div>
        <div class="ex-fee-row"><b class="ex-price lg">${esc(p.price)}</b><span>项目服务费（不含官方申请费/学费）</span></div>
        <p class="ex-p" style="margin-top:8px">${esc(p.feeDetail || '费用包含项目服务与材料费，具体以合同为准。')}</p>
      </div>
      ${u ? `<div class="ex-infocard">
        <div class="ex-sec-h">关联院校</div>
        <div class="ex-rel-school" data-uid="${u.id}">
          ${logoHTML(u, D.universities.indexOf(u), 'sm')}
          <div class="grow"><b>${esc(u.name)}</b><span>${esc(u.en)} · QS ${u.qs}</span></div>${icon('right', 18)}
        </div>
      </div>` : ''}
      <div class="ex-bottom-space"></div>
      <div class="ex-bottombar single">
        ${enrolled
          ? `<button class="ex-bb-main grow" data-go-orders>已报名 · 查看订单</button>`
          : `<button class="ex-bb-main grow" data-pj-signup="${p.id}">立即报名 · ${esc(p.price)}</button>`}
      </div>
    </div>`;
  };

  SLX.exCS = function () {
    SLX.modal(`<div class="ex-modal ex-cs-modal">
      <div class="ex-cs-top">
        <div class="ex-cs-slogan">留学顾问<br>1对1咨询</div>
        <img src="${img('ex-cs-girl')}" alt="">
      </div>
      <img class="ex-cs-qr" src="${img('ex-cs-qr')}" alt="顾问二维码">
      <div class="ex-cs-tip">长按识别二维码，添加顾问微信</div>
      <button class="btn btn-primary btn-block" data-copy-wechat>复制顾问微信号</button>
    </div>`);
  };

  /* ==================== 8. 名师 ==================== */

  const teacherState = { dir: '全部', country: '全部', biz: '全部', q: '' };
  const BIZ_OPTIONS = ['一站式规划', '文书指导', '面试辅导', '科研规划', '奖学金', '选校定位'];
  const ALL_DIRS = Array.from(new Set(D.teachers.reduce((a, t) => a.concat(t.tags || []), [])));

  function teacherMatch(t) {
    if (teacherState.q) {
      const hay = [t.name, t.title, t.school, t.city, t.biz, (t.tags || []).join(' ')].join(' ').toLowerCase();
      if (hay.indexOf(teacherState.q.toLowerCase()) < 0) return false;
    }
    if (teacherState.dir !== '全部' && (t.tags || []).indexOf(teacherState.dir) < 0) return false;
    if (teacherState.country !== '全部' && (t.countries || '').indexOf(teacherState.country) < 0) return false;
    if (teacherState.biz !== '全部' && (t.biz || '').indexOf(teacherState.biz) < 0) return false;
    return true;
  }
  SLX.exTeacherSearch = function (v) { teacherState.q = v || ''; refreshTeacherList(); };
  SLX.exTeacherDir = function (d) { teacherState.dir = d; refreshTeacherList(); };
  SLX.exTeacherFilter = function (k) {
    if (k === 'dir') sheet(optionList('擅长方向', ['全部'].concat(ALL_DIRS), teacherState.dir, 'exTeacherPickDir'));
    else if (k === 'country') sheet(optionList('擅长国家/地区', ['全部', '美国', '英国', '新加坡', '中国香港', '澳大利亚', '加拿大'], teacherState.country, 'exTeacherPickCountry'));
    else sheet(optionList('擅长业务', ['全部'].concat(BIZ_OPTIONS), teacherState.biz, 'exTeacherPickBiz'));
  };
  SLX.exTeacherPickDir = function (v) { teacherState.dir = v; SLX.exCloseSheet(); refreshTeacherList(); };
  SLX.exTeacherPickCountry = function (v) { teacherState.country = v; SLX.exCloseSheet(); refreshTeacherList(); };
  SLX.exTeacherPickBiz = function (v) { teacherState.biz = v; SLX.exCloseSheet(); refreshTeacherList(); };
  function refreshTeacherList() {
    const box = document.getElementById('ex-tlist');
    if (!box) return;
    const list = D.teachers.filter(teacherMatch);
    box.innerHTML = list.length ? list.map(teacherRowHTML).join('') : empty('没有符合条件的名师', '试试更换筛选条件');
    document.querySelectorAll('[data-tfbar]').forEach((b) => {
      const k = b.getAttribute('data-tfbar');
      const val = teacherState[k];
      const lab = b.querySelector('.ex-fb-txt');
      if (lab) lab.textContent = val === '全部' ? { dir: '擅长方向', country: '擅长国家', biz: '擅长业务' }[k] : val;
      b.classList.toggle('on', val !== '全部');
    });
    document.querySelectorAll('[data-tdir]').forEach((c) => c.classList.toggle('on', c.getAttribute('data-tdir') === teacherState.dir));
  }

  function teacherRowHTML(t) {
    return `<div class="ex-trow" data-tid="${t.id}">
      <img class="ex-tportrait" src="${img('quiz-teacher')}" alt="${esc(t.name)}">
      <div class="ex-tmain">
        <div class="ex-tname-row">
          <b>${esc(t.name)}</b>
          <span class="ex-tcity">${icon('pin', 13)}${esc(t.city)}</span>
        </div>
        <div class="ex-tline">${esc(t.title)} · ${esc(t.school)}</div>
        <div class="ex-tline">擅长国家：${esc(t.countries)}</div>
        <div class="ex-tline">擅长业务：${esc(t.biz)}</div>
        <div class="ex-tags-row" style="margin-top:6px">${(t.tags || []).slice(0, 3).map((x) => `<span class="ex-tag ex-tag-outline">${esc(x)}</span>`).join('')}</div>
      </div>
    </div>`;
  }

  SLX.views['student/teachers'] = function () {
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">名师预约</div><div class="ex-navright"></div></div>
      <div class="ex-college-search">${searchBar('搜索名师 / 方向 / 国家', 'ex-t-q', teacherState.q, "SLX.exTeacherSearch(this.value)")}</div>
      <div class="ex-chiprow">${['全部'].concat(ALL_DIRS).map((d) => `<button class="ex-chip ${teacherState.dir === d ? 'on' : ''}" data-tdir="${esc(d)}" onclick="SLX.exTeacherDir('${esc(d)}')">${esc(d)}</button>`).join('')}</div>
      <div class="ex-fbar">
        <button class="ex-fb ${teacherState.dir !== '全部' ? 'on' : ''}" data-tfbar="dir" onclick="SLX.exTeacherFilter('dir')"><span class="ex-fb-txt">${teacherState.dir === '全部' ? '擅长方向' : esc(teacherState.dir)}</span><i class="ex-caret"></i></button>
        <button class="ex-fb ${teacherState.country !== '全部' ? 'on' : ''}" data-tfbar="country" onclick="SLX.exTeacherFilter('country')"><span class="ex-fb-txt">${teacherState.country === '全部' ? '擅长国家' : esc(teacherState.country)}</span><i class="ex-caret"></i></button>
        <button class="ex-fb ${teacherState.biz !== '全部' ? 'on' : ''}" data-tfbar="biz" onclick="SLX.exTeacherFilter('biz')"><span class="ex-fb-txt">${teacherState.biz === '全部' ? '擅长业务' : esc(teacherState.biz)}</span><i class="ex-caret"></i></button>
      </div>
      <div class="ex-tlist" id="ex-tlist">${D.teachers.filter(teacherMatch).map(teacherRowHTML).join('')}</div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };

  function teacherLatestBooking(tid) {
    return (state.bookingList || []).filter((b) => b.teacherId === tid).sort((a, b) => (b.createdAt || '').localeCompare(a.createdAt || ''))[0] || null;
  }

  SLX.exTeacherSlot = function (tid, slot, btn) {
    SLX.tmp.teacherSlot = slot;
    document.querySelectorAll('[data-slot]').forEach((b) => b.classList.toggle('on', b === btn));
  };
  SLX.exTeacherFollow = function (id, btn) {
    const map = state.teacherFollow || (state.teacherFollow = {});
    map[id] = !map[id]; save();
    if (btn) { btn.classList.toggle('followed', map[id]); btn.textContent = map[id] ? '已关注' : '关注'; }
    toast(map[id] ? '已关注名师' : '已取消关注');
  };
  SLX.exTeacherBook = function (tid) {
    SLX.tmp.bookingTeacher = tid;
    SLX.go('student/booking/' + tid);
  };

  SLX.views['student/teacher/:id'] = function (params) {
    const t = D.teachers.find((x) => x.id === params.id);
    if (!t) return `<div class="ex-page">${nav('名师详情')}${empty('名师不存在', '', '<button class="btn btn-primary btn-sm" data-go-teachers>返回名师列表</button>')}</div>`;
    const followed = state.teacherFollow[t.id];
    const booking = teacherLatestBooking(t.id);
    const booked = state.booked.indexOf(t.id) >= 0 || !!booking;
    const offers = ['u1', 'u2', 'u3', 'u5'].map(uid).filter(Boolean);
    const reviews = t.reviews || [];
    return `
    <div class="ex-page ex-teacher-detail">
      <div class="ex-thero">
        <img class="ex-thero-mascot" src="${img('quiz-teacher')}" alt="">
        <div class="ex-thero-nav">
          <button class="ex-hnav" onclick="SLX.back()">${icon('back', 24)}</button>
          <button class="ex-hnav" data-teacher-share="${t.id}">${I('share', 22)}</button>
        </div>
      </div>
      <div class="ex-tcard">
        <img class="ex-tavatar" src="${img('ex-teacher-avatar')}" alt="${esc(t.name)}">
        <button class="ex-follow-y ${followed ? 'followed' : ''}" data-teacher-follow="${t.id}">${followed ? '已关注' : '关注'}</button>
        <div class="ex-tname">${esc(t.name)}</div>
        <div class="ex-tverify">${I('checkCircle', 15)} 已实名认证 · ${esc(t.title)}</div>
        <div class="ex-tfans">
          <span><b>${esc(t.rating)}</b>评分</span>
          <span><b>${esc(t.served)}</b>服务学生</span>
          <span><b>${esc(t.years)}</b>从业经验</span>
        </div>
        <div class="ex-tags-row" style="margin-top:12px">${(t.tags || []).map((x) => `<span class="ex-tag ex-tag-yellow">${esc(x)}</span>`).join('')}</div>
        <div class="ex-divider"></div>
        <p class="ex-p">${esc(t.intro)}</p>
        <div class="ex-divider"></div>
        <div class="ex-info-head" style="text-align:left;padding:4px 0">
          <div class="ex-sec-h">擅长方向</div>
        </div>
        <div class="ex-kv">
          ${kvRows([['擅长国家', t.countries], ['擅长业务', t.biz], ['毕业院校', t.school], ['所在城市', t.city]])}
        </div>
        <div class="ex-divider"></div>
        <div class="ex-sec-h">可预约时段</div>
        <div class="ex-slotlist">
          ${(t.slots || []).map((s, i) => `<button type="button" class="ex-slot ${SLX.tmp.teacherSlot === s ? 'on' : ''}" data-slot="${esc(s)}" onclick="SLX.exTeacherSlot('${t.id}','${esc(s)}',this)">${esc(s)}</button>`).join('')}
        </div>
        ${booking ? `<div class="ex-booked-banner">${I('checkCircle', 18)} 你已预约 ${esc(booking.slot || '')}，状态：${esc(booking.status || '待确认')}</div>` : ''}
      </div>
      <div class="ex-offer-card">
        <div class="ex-card-h"><b>服务院校案例</b><button data-teacher-info="${t.id}">查看老师主页 ${icon('right', 14)}</button></div>
        <div class="ex-offer-grid">
          ${offers.map((u, i) => `<div class="ex-offer-item" data-uid="${u.id}"><span class="ex-offer-count">${i === 0 ? '20+' : i === 1 ? '15+' : '8+'}</span>${logoHTML(u, i)}<b>${esc(u.name)}</b></div>`).join('')}
        </div>
      </div>
      <div class="ex-infocard">
        <div class="ex-sec-h">学生评价（${reviews.length}）</div>
        ${reviews.length ? reviews.map((r) => `
          <div class="ex-review">
            <div class="ex-review-h"><span class="ex-ava-sm">${esc(r.user.slice(0, 1))}</span><b>${esc(r.user)}</b><span class="ex-stars">${'★'.repeat(Math.round(r.rating))}</span><time>${esc(r.date)}</time></div>
            <p>${esc(r.text)}</p>
          </div>`).join('') : empty('暂无评价')}
      </div>
      <div class="ex-bottom-space"></div>
      <div class="ex-bottombar single">
        <button class="ex-bb-main grow" data-teacher-book="${t.id}">${booked ? '再次预约咨询' : '立即预约咨询'}</button>
      </div>
    </div>`;
  };

  SLX.views['student/teacher-info/:id'] = function (params) {
    const t = D.teachers.find((x) => x.id === params.id);
    if (!t) return `<div class="ex-page">${nav('老师主页')}${empty('老师不存在', '', '<button class="btn btn-primary btn-sm" data-go-teachers>返回名师列表</button>')}</div>`;
    return `
    <div class="ex-page ex-teacher-info">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">老师主页</div><div class="ex-navright"></div></div>
      <div class="ex-info-head">
        <img src="${img('ex-teacher-avatar')}" alt="${esc(t.name)}">
        <div class="ex-info-name">${esc(t.name)}</div>
        <div class="ex-tags-row">${(t.tags || []).map((x) => `<span class="ex-tag ex-tag-yellow">${esc(x)}</span>`).join('')}</div>
      </div>
      <div class="ex-infocard">
        ${kvRows([
          ['职称', t.title], ['毕业院校', t.school], ['所在城市', t.city], ['从业年限', t.years],
          ['服务学生', t.served], ['综合评分', t.rating + ' 分'], ['擅长国家', t.countries], ['擅长业务', t.biz]
        ])}
      </div>
      <div class="ex-infocard">
        <div class="ex-sec-h">个人介绍</div>
        <p class="ex-p">${esc(t.intro)}</p>
      </div>
      <div class="ex-bottom-space"></div>
      <div class="ex-bottombar single">
        <button class="ex-bb-main grow" data-teacher-book="${t.id}">预约 ${esc(t.name)} 老师</button>
      </div>
    </div>`;
  };

  /* ==================== 9. 预约流程 + 时段选择 ==================== */

  const BOOK_FIELDS = [
    { k: 'grade', label: '目前年级/阶段', pick: 'grade', required: true, ph: '请选择' },
    { k: 'countries', label: '意向国家/地区', pick: 'countries', multi: true, required: true, ph: '请选择（可多选）' },
    { k: 'schools', label: '意向院校', pick: 'schools', multi: true, required: false, ph: '请选择（可多选）' },
    { k: 'degree', label: '学历/学位', pick: 'degree', required: true, ph: '请选择' },
    { k: 'major', label: '申请专业方向', pick: 'major', required: true, ph: '请选择' }
  ];
  const TEXT_FIELDS = [
    { k: 'lang', label: '语言成绩', ph: '如：雅思 7.0 / 托福 100', required: true },
    { k: 'acad', label: '学术成绩', ph: '如：GRE 325 / GMAT 700', required: false },
    { k: 'score', label: '在校成绩', ph: '如：GPA 3.7/4.0', required: true },
    { k: 'budget', label: '留学预算', ph: '如：30-50 万/年', required: true }
  ];
  function bookingDraft() {
    if (!state.bookingDraft) {
      state.bookingDraft = { identity: '我是学生', slot: '', grade: '', countries: [], schools: [], degree: '', major: '', lang: '', acad: '', score: '', budget: '' };
    }
    return state.bookingDraft;
  }
  function bookingValueText(k) {
    const b = bookingDraft();
    const v = b[k];
    if (Array.isArray(v)) return v.length ? v.join('、') : '';
    return v || '';
  }

  SLX.exBookingIdentity = function (v) {
    bookingDraft().identity = v; save();
    document.querySelectorAll('[data-identity]').forEach((b) => b.classList.toggle('on', b.getAttribute('data-identity') === v));
  };
  SLX.exBookingPick = function (key) {
    SLX.tmp.pickerKey = key;
    SLX.go('student/booking-picker/' + (SLX.tmp.bookingTeacher || 't1'));
  };
  SLX.exBookingInput = function (el) {
    const k = el.getAttribute('data-k');
    bookingDraft()[k] = el.value;
    save();
  };
  SLX.exBookingSubmit = function () {
    const b = bookingDraft();
    const required = ['slot', 'grade', 'countries', 'degree', 'major', 'lang', 'score', 'budget'];
    const labelMap = { slot: '咨询时段', grade: '年级/阶段', countries: '意向国家/地区', degree: '学历/学位', major: '专业方向', lang: '语言成绩', score: '在校成绩', budget: '留学预算' };
    for (const k of required) {
      const v = b[k];
      if (!v || (Array.isArray(v) && !v.length)) {
        toastErr('请完善「' + labelMap[k] + '」');
        const row = document.querySelector('[data-brow="' + k + '"]');
        if (row) { row.classList.remove('ex-shake'); void row.offsetWidth; row.classList.add('ex-shake'); row.scrollIntoView({ behavior: 'smooth', block: 'center' }); }
        return;
      }
    }
    const btn = document.getElementById('ex-booking-submit');
    if (btn) { btn.disabled = true; btn.innerHTML = '提交中…'; }
    setTimeout(function () {
      const tid = SLX.tmp.bookingTeacher || 't1';
      const t = D.teachers.find((x) => x.id === tid);
      const no = 'BK' + Date.now().toString().slice(-10);
      const now = new Date();
      const pad = (n) => String(n).padStart(2, '0');
      const createdAt = now.getFullYear() + '-' + pad(now.getMonth() + 1) + '-' + pad(now.getDate()) + ' ' + pad(now.getHours()) + ':' + pad(now.getMinutes());
      const rec = { id: no, teacherId: tid, teacherName: t ? t.name : '名师', slot: b.slot, form: JSON.parse(JSON.stringify(b)), status: '待确认', createdAt };
      state.bookingList.unshift(rec);
      if (state.booked.indexOf(tid) < 0) state.booked.push(tid);
      save();
      state.bookingDraft = { identity: '我是学生', slot: '', grade: '', countries: [], schools: [], degree: '', major: '', lang: '', acad: '', score: '', budget: '' };
      SLX.tmp.bookingDone = rec;
      SLX.render();
    }, 650);
  };
  SLX.exBookingBackTeacher = function (tid) {
    SLX.tmp.bookingDone = null;
    SLX.go('student/teacher/' + tid);
  };
  SLX.exBookingAgain = function (tid) {
    SLX.tmp.bookingDone = null;
    SLX.tmp.bookingTeacher = tid;
    SLX.render();
  };

  SLX.views['student/booking/:id'] = function (params) {
    const tid = params.id || 't1';
    SLX.tmp.bookingTeacher = tid;
    const t = D.teachers.find((x) => x.id === tid);
    if (SLX.tmp.bookingDone && SLX.tmp.bookingDone.teacherId === tid) {
      const r = SLX.tmp.bookingDone;
      return `
      <div class="ex-page">
        <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">预约结果</div><div class="ex-navright"></div></div>
        <div class="ex-success-page">
          <div class="ex-success-ic lg">${okCircle(64)}</div>
          <div class="ex-success-title">预约提交成功</div>
          <p class="ex-p">预约号 <b>${esc(r.id)}</b><br>${esc(r.teacherName)} 老师 · ${esc(r.slot)}<br>顾问将在 24 小时内与你确认，请保持电话畅通。</p>
          <div class="ex-success-card">
            ${kvRows([['预约时段', r.slot], ['意向国家', (r.form.countries || []).join('、')], ['专业方向', r.form.major], ['当前状态', r.status]])}
          </div>
          <button class="btn btn-primary btn-block" data-booking-teacher="${tid}">返回名师详情</button>
          <button class="btn btn-ghost btn-block" data-booking-again="${tid}">再预约一个时段</button>
        </div>
      </div>`;
    }
    const b = bookingDraft();
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">预约咨询</div><div class="ex-navright"></div></div>
      <div class="ex-booking-teacher">
        <img src="${img('ex-teacher-avatar')}" alt="">
        <div><b>${esc(t ? t.name : '名师')}</b><span>${esc(t ? t.title : '')}</span></div>
      </div>
      <div class="ex-formgroup">
        <div class="ex-brow" data-brow="identity">
          <span class="ex-blabel"><i>*</i>我的身份</span>
          <div class="ex-seg">
            ${['我是学生', '家长', '机构'].map((v) => `<button type="button" data-identity="${v}" class="${b.identity === v ? 'on' : ''}" onclick="SLX.exBookingIdentity('${v}')">${v}</button>`).join('')}
          </div>
        </div>
        <div class="ex-brow" data-brow="slot">
          <span class="ex-blabel"><i>*</i>咨询时段</span>
          <span class="ex-bvalue ${b.slot ? '' : 'ph'}" data-bpick="slot" onclick="SLX.exBookingPick('slot')">${b.slot || '请选择可预约时段'}</span>
          <span class="ex-bchev">${icon('right', 18)}</span>
        </div>
        ${BOOK_FIELDS.map((f) => `
          <div class="ex-brow" data-brow="${f.k}">
            <span class="ex-blabel">${f.required ? '<i>*</i>' : ''}${esc(f.label)}</span>
            <span class="ex-bvalue ${bookingValueText(f.k) ? '' : 'ph'}" data-bpick="${f.k}" onclick="SLX.exBookingPick('${f.k}')">${bookingValueText(f.k) || f.ph}</span>
            <span class="ex-bchev">${icon('right', 18)}</span>
          </div>`).join('')}
        ${TEXT_FIELDS.map((f) => `
          <div class="ex-brow ex-brow-input" data-brow="${f.k}">
            <span class="ex-blabel">${f.required ? '<i>*</i>' : ''}${esc(f.label)}</span>
            <input class="ex-binput" data-k="${f.k}" value="${esc(b[f.k] || '')}" placeholder="${esc(f.ph)}" oninput="SLX.exBookingInput(this)">
          </div>`).join('')}
      </div>
      <div class="ex-booking-tip">提交后名师顾问将在 24 小时内与你确认预约时间，如需修改可在「我的订单-我的预约」中处理。</div>
      <div class="ex-bottom-space"></div>
      <div class="ex-bottombar single">
        <button class="ex-bb-main grow" id="ex-booking-submit" onclick="SLX.exBookingSubmit()">提交预约</button>
      </div>
    </div>`;
  };

  /* ---- booking-picker 选择页（时段 / 单选 / 多选） ---- */
  const PICKER_CONFIG = {
    slot: { title: '选择咨询时段', multi: false, all: [], save: 'slot' },
    grade: { title: '选择目前年级/阶段', multi: false, all: ['高一', '高二', '高三', '大一', '大二', '大三', '大四', '硕士', '博士'], save: 'grade' },
    degree: { title: '选择学历/学位', multi: false, all: ['本科', '硕士', '博士'], save: 'degree' },
    major: { title: '选择申请专业方向', multi: false, all: D.majors.map((m) => m.name), save: 'major' },
    countries: { title: '选择意向国家/地区（可多选）', multi: true, all: D.countries.slice(1), save: 'countries' },
    schools: { title: '选择意向院校（可多选）', multi: true, all: D.universities.map((u) => u.id), save: 'schools', school: true }
  };
  SLX.exPickerToggle = function (value) {
    const cfg = SLX.tmp.pickerCfg;
    if (!cfg) return;
    const b = bookingDraft();
    if (cfg.multi) {
      const arr = b[cfg.save] || [];
      const i = arr.indexOf(value);
      if (i >= 0) arr.splice(i, 1); else arr.push(value);
      b[cfg.save] = arr;
    } else {
      b[cfg.save] = value;
    }
    save();
    SLX.render();
  };
  SLX.exPickerRemove = function (value) {
    const cfg = SLX.tmp.pickerCfg;
    if (!cfg || !cfg.multi) return;
    const b = bookingDraft();
    b[cfg.save] = (b[cfg.save] || []).filter((x) => x !== value);
    save();
    SLX.render();
  };
  SLX.exPickerSearch = function (v) {
    SLX.tmp.pickerQ = v || '';
    const list = document.getElementById('ex-picker-list');
    if (list) list.innerHTML = pickerListHTML();
  };
  SLX.exPickerSave = function () {
    const key = SLX.tmp.pickerKey || 'grade';
    const tid = SLX.tmp.bookingTeacher || 't1';
    SLX.tmp.pickerQ = '';
    SLX.go('student/booking/' + tid);
  };

  function pickerSelected() {
    const cfg = SLX.tmp.pickerCfg;
    if (!cfg) return [];
    const v = bookingDraft()[cfg.save];
    return Array.isArray(v) ? v : (v ? [v] : []);
  }
  function pickerListHTML() {
    const cfg = SLX.tmp.pickerCfg;
    if (!cfg) return '';
    const sel = pickerSelected();
    const q = (SLX.tmp.pickerQ || '').toLowerCase();
    if (cfg.school) {
      const list = D.universities.filter((u) => !q || (u.name + u.en + u.abbr).toLowerCase().indexOf(q) >= 0);
      return list.map((u) => {
        const on = sel.indexOf(u.id) >= 0;
        return `<div class="ex-pick-school" data-pick="${u.id}">
          ${logoHTML(u, D.universities.indexOf(u), 'sm')}
          <div class="grow"><b>${esc(u.name)}</b><span>${esc(u.en)}</span></div>
          <i class="ex-pick-check ${on ? 'on' : ''}">${on ? iconFill('check', 16) : ''}</i>
        </div>`;
      }).join('');
    }
    const all = cfg.all.filter((x) => !q || String(x).toLowerCase().indexOf(q) >= 0);
    return all.map((x) => {
      const on = sel.indexOf(x) >= 0;
      return `<button type="button" class="ex-pick-chip ${on ? 'on' : ''}" data-pick="${esc(x)}">${esc(x)}</button>`;
    }).join('');
  }

  SLX.views['student/booking-picker/:id'] = function (params) {
    const tid = params.id || 't1';
    SLX.tmp.bookingTeacher = tid;
    const key = SLX.tmp.pickerKey || 'grade';
    let cfg = PICKER_CONFIG[key];
    if (key === 'slot') {
      const t = D.teachers.find((x) => x.id === tid);
      cfg = { title: '选择咨询时段', multi: false, all: (t && t.slots) || [], save: 'slot' };
    }
    SLX.tmp.pickerCfg = cfg;
    const sel = pickerSelected();
    const selectedLabels = sel.map((v) => {
      if (cfg.school) { const u = uid(v); return u ? u.name : v; }
      return v;
    });
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">${esc(cfg.title)}</div><div class="ex-navright"></div></div>
      ${cfg.school ? `<div class="ex-college-search">${searchBar('搜索院校', 'ex-picker-q', SLX.tmp.pickerQ || '', "SLX.exPickerSearch(this.value)")}</div>` : ''}
      ${cfg.multi ? `<div class="ex-picker-selected">
        <div class="ex-picker-count">已选择 ${sel.length} 项</div>
        <div class="ex-picker-chips">${selectedLabels.map((x, i) => `<span class="ex-sel-chip">${esc(x)}<button data-pick-remove="${esc(sel[i])}" aria-label="移除">${icon('close', 14)}</button></span>`).join('')}</div>
      </div>` : ''}
      <div class="ex-picker-list" id="ex-picker-list">${pickerListHTML()}</div>
      <div class="ex-bottom-space"></div>
      <div class="ex-bottombar single">
        <button class="ex-bb-main grow" onclick="SLX.exPickerSave()">确定</button>
      </div>
    </div>`;
  };

  /* ==================== 10. 讲座 ==================== */

  const lecState = { type: '全部', q: '' };
  SLX.exLecType = function (t) { lecState.type = t; refreshLecList(); };
  SLX.exLecSearch = function (v) { lecState.q = v || ''; refreshLecList(); };
  function lecMatch(l) {
    if (lecState.type !== '全部' && l.type !== lecState.type) return false;
    if (lecState.q) {
      const hay = [l.name, l.speaker, l.speakerTitle, l.tag].join(' ').toLowerCase();
      if (hay.indexOf(lecState.q.toLowerCase()) < 0) return false;
    }
    return true;
  }
  function lecCardHTML(l) {
    const booked = state.lectureBooked[l.id];
    return `<div class="ex-lec-card" data-lid="${l.id}">
      <div class="ex-lec-cover">
        <img src="${img('home-lecture')}" alt="${esc(l.name)}">
        <span class="ex-lec-dur">${esc(l.duration || '')}</span>
        <span class="ex-lec-badge ${l.type === '直播' ? 'live' : 'replay'}">${l.type === '直播' ? (booked ? '已预约' : '直播') : '回放'}</span>
      </div>
      <div class="ex-lec-title">${esc(l.name)}</div>
      <div class="ex-lec-meta" style="margin:6px 0 0"><span>${icon('user', 13)} ${esc(l.speaker)}</span><span>${icon('clock', 13)} ${esc(l.time)}</span></div>
    </div>`;
  }
  function refreshLecList() {
    const box = document.getElementById('ex-lec-grid');
    if (!box) return;
    const list = D.lectures.filter(lecMatch);
    box.innerHTML = list.length ? list.map(lecCardHTML).join('') : empty('暂无讲座', '试试切换直播/回放筛选');
  }

  SLX.exLecBook = function (id) {
    const l = D.lectures.find((x) => x.id === id);
    if (!l) return;
    if (state.lectureBooked[id]) {
      SLX.confirm({
        title: '取消预约', text: '确定取消预约「' + l.name + '」吗？', okText: '取消预约', danger: true,
        onOk: function () { delete state.lectureBooked[id]; save(); SLX.render(); toast('已取消预约'); }
      });
    } else {
      state.lectureBooked[id] = { at: new Date().toISOString() };
      save();
      toastOk('预约成功，开播前将提醒你');
      SLX.render();
    }
  };
  SLX.exLecRemind = function (id) {
    if (state.lectureRemind[id]) {
      delete state.lectureRemind[id];
      toast('已关闭开播提醒');
    } else {
      state.lectureRemind[id] = true;
      toastOk('已设置开播提醒');
    }
    save();
    SLX.render();
  };
  SLX.exLecPlay = function (id, btn) {
    const l = D.lectures.find((x) => x.id === id);
    if (!l) return;
    let p = state.lectureProgress[id] || 0;
    const bar = document.getElementById('ex-lec-progress');
    const time = document.getElementById('ex-lec-time');
    const playIc = document.getElementById('ex-lec-play-ic');
    if (SLX.tmp.lecTimer) {
      clearInterval(SLX.tmp.lecTimer);
      SLX.tmp.lecTimer = null;
      if (playIc) playIc.innerHTML = icon('play', 40);
      if (btn) btn.classList.remove('playing');
      return;
    }
    if (p >= 100) { p = 0; }
    if (playIc) playIc.innerHTML = icon('pause', 40);
    if (btn) btn.classList.add('playing');
    SLX.tmp.lecTimer = setInterval(function () {
      p = Math.min(100, p + 1.2);
      state.lectureProgress[id] = Math.round(p);
      if (bar) bar.style.width = p + '%';
      if (time) time.textContent = Math.round(p) + '%';
      if (p >= 100) {
        clearInterval(SLX.tmp.lecTimer);
        SLX.tmp.lecTimer = null;
        if (playIc) playIc.innerHTML = icon('play', 40);
        toastOk('本集回放已播放完成');
        save();
      }
    }, 300);
  };

  SLX.views['student/lectures'] = function () {
    const types = ['全部', '直播', '回放'];
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">讲座直播</div><div class="ex-navright"></div></div>
      <div class="ex-college-search">${searchBar('搜索讲座 / 讲师', 'ex-lec-q', lecState.q, "SLX.exLecSearch(this.value)")}</div>
      <div class="ex-chiprow">${types.map((t) => `<button class="ex-chip ${lecState.type === t ? 'on' : ''}" data-lec-type="${t}" onclick="SLX.exLecType('${t}')">${t}</button>`).join('')}</div>
      <div class="ex-lec-grid" id="ex-lec-grid">${D.lectures.filter(lecMatch).map(lecCardHTML).join('')}</div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };

  SLX.views['student/lecture/:id'] = function (params) {
    const l = D.lectures.find((x) => x.id === params.id);
    if (!l) return `<div class="ex-page">${nav('讲座详情')}${empty('讲座不存在', '', '<button class="btn btn-primary btn-sm" data-go-lectures>返回讲座列表</button>')}</div>`;
    const booked = !!state.lectureBooked[l.id];
    const reminded = !!state.lectureRemind[l.id];
    const progress = state.lectureProgress[l.id] || 0;
    const teacher = D.teachers.find((t) => t.name === l.speaker);
    const u = uid(l.uid);
    const related = D.lectures.filter((x) => x.id !== l.id).slice(0, 2);
    return `
    <div class="ex-page ex-lec-detail">
      <div class="ex-lec-video">
        <img src="${img('home-lecture')}" alt="">
        <div class="ex-lec-nav">
          <button class="ex-hnav" onclick="SLX.back()">${icon('back', 24)}</button>
        </div>
        ${l.type === '回放'
          ? `<button class="ex-lec-play" data-lec-play="${l.id}"><span id="ex-lec-play-ic">${icon('play', 40)}</span></button>
             <div class="ex-lec-progress-wrap"><div class="ex-lec-progress" id="ex-lec-progress" style="width:${progress}%"></div><span id="ex-lec-time">${progress}%</span></div>`
          : `<div class="ex-live-mask"><span class="ex-live-tag">${booked ? '已预约' : '未开播'}</span><b>${esc(l.time)}</b></div>`}
      </div>
      <div class="ex-lec-body">
        <div class="ex-lec-h1">${esc(l.name)}</div>
        <div class="ex-lec-meta">
          <span>${icon('user', 14)} ${esc(l.speaker)} · ${esc(l.speakerTitle || '')}</span>
          <span>${icon('eye', 14)} ${esc(l.viewers)} 人观看</span>
          <span>${icon('clock', 14)} ${esc(l.time)}</span>
        </div>
        <div class="ex-tags-row"><span class="ex-tag ${l.type === '直播' ? 'ex-tag-red' : 'ex-tag-outline'}">${esc(l.type)}</span><span class="ex-tag ex-tag-outline">时长 ${esc(l.duration || '—')}</span></div>
        <div class="ex-divider"></div>
        <div class="ex-sec-h">讲座介绍</div>
        <p class="ex-p">${esc(l.intro || '本场讲座将围绕申请规划、院校选择与文书准备等主题展开，欢迎预约收听。')}</p>
        ${(l.highlights || []).length ? `<div class="ex-highlight-list">${l.highlights.map((h) => `<div>${icon('checkCircle', 16)}<span>${esc(h)}</span></div>`).join('')}</div>` : ''}
        ${teacher ? `<div class="ex-rel-teacher" data-tid="${teacher.id}">
          <img src="${img('ex-teacher-avatar')}" alt="">
          <div class="grow"><b>${esc(teacher.name)}</b><span>${esc(teacher.title)} · ${esc(teacher.school)}</span></div>${icon('right', 18)}
        </div>` : ''}
        ${u ? `<div class="ex-rel-school" data-uid="${u.id}">
          ${logoHTML(u, D.universities.indexOf(u), 'sm')}
          <div class="grow"><b>${esc(u.name)}</b><span>${esc(u.en)}</span></div>${icon('right', 18)}
        </div>` : ''}
        <div class="ex-divider"></div>
        <div class="ex-sec-h">相关讲座</div>
        ${related.map((r) => `<div class="ex-rel-lecture" data-lid="${r.id}">
          <img src="${img('home-lecture')}" alt="">
          <div class="grow"><b>${esc(r.name)}</b><span>${esc(r.speaker)} · ${esc(r.time)}</span></div>${icon('right', 16)}
        </div>`).join('')}
      </div>
      <div class="ex-bottom-space"></div>
      <div class="ex-bottombar">
        ${l.type === '直播' ? `
          <button class="ex-bb-item" data-lec-remind="${l.id}" style="${reminded ? 'color:#FF6A2B' : ''}">${I('bell', 22)}<span>${reminded ? '已提醒' : '提醒我'}</span></button>
          <button class="ex-bb-main grow" data-lec-book="${l.id}">${booked ? '已预约 · 取消' : '立即预约'}</button>`
        : `<button class="ex-bb-main grow" data-lec-play="${l.id}">${progress >= 100 ? '重新播放' : progress > 0 ? '继续播放' : '播放回放'}</button>`}
      </div>
    </div>`;
  };

  /* ==================== 11. 学历/移民评估表单 ==================== */

  const EVAL_QUIZ = {
    degree: {
      title: '学历提升评估',
      qs: [
        { q: '你目前的最高学历是？', opts: ['高中/中职', '本科在读', '本科毕业', '硕士及以上'] },
        { q: '你计划提升到的学历是？', opts: ['本科', '硕士', '博士', '转学/专升本'] },
        { q: '你的在校成绩/GPA 情况？', opts: ['专业前 10%', '前 30%', '中等水平', '不太理想'] },
        { q: '语言成绩情况？', opts: ['已达到目标要求', '正在备考', '暂无成绩'] }
      ],
      result: function (a) {
        const good = a[2].indexOf('前 10') >= 0 || a[2].indexOf('前 30') >= 0;
        const langOk = a[3].indexOf('已达到') >= 0;
        const level = good && langOk ? '竞争力较强，可冲刺 QS Top 50 院校' : good ? '基础不错，建议尽快补齐语言成绩' : '建议先提升 GPA 与语言，再定位院校梯度';
        return { level, advice: ['结合目标学历与专业，尽快完成选校梯度定位（冲刺/稳妥/保底）。', '语言成绩建议预留 2-3 次考试机会，避免截止前出分压力。', '补充科研、实习或竞赛经历，提升申请材料的完整度。'] };
      }
    },
    immig: {
      title: '移民可行性评估',
      qs: [
        { q: '你意向的国家/地区是？', opts: ['加拿大', '澳大利亚', '英国', '中国香港/新加坡', '其他地区'] },
        { q: '你的年龄段是？', opts: ['25 岁以下', '25-35 岁', '36-45 岁', '45 岁以上'] },
        { q: '你的学历与专业背景？', opts: ['本科及以上 · 理工科', '本科及以上 · 商科/金融', '本科及以上 · 人文/教育', '大专或其他'] },
        { q: '语言能力与工作经验？', opts: ['语言好且有多年相关经验', '语言一般，有一定工作经验', '语言较弱，经验有限'] }
      ],
      result: function (a) {
        const strong = a[3].indexOf('语言好') >= 0 && a[1].indexOf('35') < 0;
        const level = strong ? '综合条件较好，可重点评估技术/雇主担保类路径' : '可通过留学、雇主担保或技能积累等方式提升移民条件';
        return { level, advice: ['移民政策随年份与职业清单调整，建议结合目标国最新政策评估。', '留学路径可同时提升学历、语言与本地工作经验，是常见的过渡方式。', '建议准备语言成绩、工作证明与学历认证等基础材料。'] };
      }
    }
  };
  SLX.exEvalOpen = function (type) {
    const cfg = EVAL_QUIZ[type];
    if (!cfg) return;
    const answers = [];
    let step = 0;
    const renderStep = function () {
      if (step < cfg.qs.length) {
        const item = cfg.qs[step];
        SLX.modal(`<div class="ex-modal ex-eval">
          <div class="ex-eval-progress"><i style="width:${(step / cfg.qs.length) * 100}%"></i></div>
          <div class="ex-modal-h">${esc(cfg.title)} <span class="ex-eval-step">${step + 1}/${cfg.qs.length}</span></div>
          <div class="ex-eval-q">${esc(item.q)}</div>
          <div class="ex-eval-opts">${item.opts.map((o) => `<button type="button" data-eval-opt="${esc(o)}">${esc(o)}</button>`).join('')}</div>
          <div class="ex-modal-actions"><button class="btn btn-ghost" data-close-modal>取消</button></div>
        </div>`);
        document.querySelectorAll('[data-eval-opt]').forEach((b) => b.onclick = function () {
          answers[step] = b.getAttribute('data-eval-opt');
          step++;
          if (step < cfg.qs.length) renderStep();
          else renderResult();
        });
      }
    };
    const renderResult = function () {
      const r = cfg.result(answers);
      SLX.modal(`<div class="ex-modal ex-eval">
        <div class="ex-eval-result">
          <div class="ex-eval-badge">评估完成</div>
          <div class="ex-eval-level">${esc(r.level)}</div>
          <div class="ex-eval-advice">${r.advice.map((a) => `<div><i>✓</i><span>${esc(a)}</span></div>`).join('')}</div>
        </div>
        <div class="ex-eval-lead">
          <div class="ex-modal-sub">留下联系方式，获取专属方案</div>
          <input id="ex-eval-name" class="input" placeholder="你的称呼" maxlength="20">
          <input id="ex-eval-phone" class="input" type="tel" placeholder="手机号码" maxlength="11">
          <button class="btn btn-primary btn-block" id="ex-eval-submit">提交并获取报告</button>
        </div>
      </div>`);
      document.getElementById('ex-eval-submit').onclick = function () {
        const name = document.getElementById('ex-eval-name').value.trim();
        const phone = document.getElementById('ex-eval-phone').value.trim();
        if (!name) return toastErr('请填写称呼');
        if (!/^1\d{10}$/.test(phone)) return toastErr('请填写正确的 11 位手机号');
        state.evalRecords.unshift({ type, answers, name, phone, at: new Date().toLocaleString('zh-CN', { hour12: false }) });
        state.evalRecords = state.evalRecords.slice(0, 20);
        save();
        SLX.modal(`<div class="ex-modal ex-success">
          <div class="ex-success-ic">${okCircle(56)}</div>
          <div class="ex-success-title">提交成功</div>
          <p class="ex-p">顾问将在 1 个工作日内联系你，<br>请保持手机畅通。</p>
          <button class="btn btn-primary btn-block" data-close-modal>好的</button>
        </div>`);
      };
    };
    renderStep();
  };

  /* ==================== 12. 全局事件委托（无内联 onclick 的 data-* 操作） ==================== */

  document.addEventListener('click', function (e) {
    const t = e.target.closest('button, [data-cid], [data-pid], [data-tid], [data-lid], [data-rankgo], [data-major], [data-tax], [data-uid], [data-go], [data-pick], [data-eval]');
    if (!t) return;

    /* 通用关闭 / 跳转 */
    if (e.target.closest('[data-close-modal]')) { SLX.closeModal(); return; }
    const goMap = {
      'data-go-teacher': 'student/teachers', 'data-go-teachers': 'student/teachers',
      'data-go-orders': 'student/orders', 'data-go-community': 'student/community',
      'data-go-cases': 'student/cases', 'data-go-projects': 'student/projects',
      'data-go-teachers': 'student/teachers', 'data-go-majors': 'student/majors',
      'data-go-college': 'student/college', 'data-go-lectures': 'student/lectures'
    };
    for (const attr in goMap) {
      if (e.target.closest('[' + attr + ']')) { SLX.closeModal(); SLX.go(goMap[attr]); return; }
    }

    /* 评估入口 */
    const ev = e.target.closest('[data-eval]');
    if (ev) { SLX.exEvalOpen(ev.getAttribute('data-eval')); return; }

    /* 专业 */
    const mj = e.target.closest('[data-major]');
    if (mj) { SLX.go('student/major/' + mj.getAttribute('data-major')); return; }
    const tax = e.target.closest('[data-tax]');
    if (tax) { SLX.exMajorPickItem(tax.getAttribute('data-tax')); return; }
    const mMore = e.target.closest('[data-m-more]');
    if (mMore) {
      const p = mMore.parentElement;
      const expanded = p.classList.toggle('expanded');
      mMore.textContent = expanded ? '收起' : '展开全部';
      return;
    }
    const branch = e.target.closest('[data-branch]');
    if (branch) { SLX.exBranch(branch); return; }
    const mfav = e.target.closest('[data-mfav]');
    if (mfav) {
      const id = mfav.getAttribute('data-mfav');
      const on = toggleSet('majorFavs', id);
      mfav.innerHTML = on ? iconFill('heart', 22) : icon('heart', 22);
      toast(on ? '已收藏专业' : '已取消收藏');
      return;
    }
    const mshare = e.target.closest('[data-mshare]');
    if (mshare) { SLX.copy(location.href, '专业链接已复制'); return; }

    /* 案例 */
    const cf = e.target.closest('[data-case-follow]');
    if (cf) { SLX.exFollow(cf.getAttribute('data-case-follow'), cf, 'caseFollow'); return; }
    const cfav = e.target.closest('[data-case-fav]');
    if (cfav) {
      const id = cfav.getAttribute('data-case-fav');
      const on = toggleSet('caseFavs', id);
      cfav.innerHTML = on ? iconFill('heart', 22) : icon('heart', 22);
      toast(on ? '已收藏案例' : '已取消收藏');
      return;
    }
    const cshare = e.target.closest('[data-case-share]');
    if (cshare) { SLX.copy(location.href, '案例链接已复制'); return; }
    const cclear = e.target.closest('[data-case-clear]');
    if (cclear) { SLX.exCaseClear(); return; }
    const cidEl = e.target.closest('[data-cid]');
    if (cidEl && !e.target.closest('[data-uid]')) { SLX.go('student/case/' + cidEl.getAttribute('data-cid')); return; }

    /* 项目 */
    const psign = e.target.closest('[data-pj-signup]');
    if (psign) { SLX.exPjSignup(psign.getAttribute('data-pj-signup')); return; }
    const pclear = e.target.closest('[data-pj-clear]');
    if (pclear) { SLX.exPjClear(); return; }
    const cs = e.target.closest('[data-cs]');
    if (cs) { SLX.exCS(); return; }
    const copyWx = e.target.closest('[data-copy-wechat]');
    if (copyWx) { SLX.copy('shaxue-liuxue2026', '顾问微信号已复制'); return; }
    const pidEl = e.target.closest('[data-pid]');
    if (pidEl && !e.target.closest('[data-uid]')) { SLX.go('student/project/' + pidEl.getAttribute('data-pid')); return; }

    /* 名师 */
    const tf = e.target.closest('[data-teacher-follow]');
    if (tf) { SLX.exTeacherFollow(tf.getAttribute('data-teacher-follow'), tf); return; }
    const tshare = e.target.closest('[data-teacher-share]');
    if (tshare) { SLX.copy(location.href, '老师主页链接已复制'); return; }
    const tinfo = e.target.closest('[data-teacher-info]');
    if (tinfo) { SLX.go('student/teacher-info/' + tinfo.getAttribute('data-teacher-info')); return; }
    const tbook = e.target.closest('[data-teacher-book]');
    if (tbook) { SLX.exTeacherBook(tbook.getAttribute('data-teacher-book')); return; }
    const tidEl = e.target.closest('[data-tid]');
    if (tidEl && !e.target.closest('[data-uid]')) { SLX.go('student/teacher/' + tidEl.getAttribute('data-tid')); return; }

    /* 排名 */
    const rgo = e.target.closest('[data-rankgo]');
    if (rgo) { SLX.go('student/ranking/' + rgo.getAttribute('data-rankgo')); return; }
    const rboard = e.target.closest('[data-rboard]');
    if (rboard) { SLX.go('student/ranking/' + rboard.getAttribute('data-rboard')); return; }
    const rintro = e.target.closest('[data-rank-intro]');
    if (rintro) { SLX.exRankIntro(rintro.getAttribute('data-rank-intro')); return; }
    const introBoard = e.target.closest('[data-intro-board]');
    if (introBoard) { SLX.exRankIntro(introBoard.getAttribute('data-intro-board')); return; }
    const viewRank = e.target.closest('[data-view-rank]');
    if (viewRank) { SLX.go('student/ranking/' + viewRank.getAttribute('data-view-rank')); return; }
    const rscope = e.target.closest('[data-rscope]');
    if (rscope) { SLX.exRankScopePick(rscope.getAttribute('data-rscope')); return; }
    const rankReset = e.target.closest('[data-rank-reset-type]');
    if (rankReset) { rankState.type = '综合排名'; SLX.render(); return; }

    /* 讲座 */
    const lbook = e.target.closest('[data-lec-book]');
    if (lbook) { SLX.exLecBook(lbook.getAttribute('data-lec-book')); return; }
    const lrem = e.target.closest('[data-lec-remind]');
    if (lrem) { SLX.exLecRemind(lrem.getAttribute('data-lec-remind')); return; }
    const lplay = e.target.closest('[data-lec-play]');
    if (lplay) { SLX.exLecPlay(lplay.getAttribute('data-lec-play'), lplay); return; }
    const lidEl = e.target.closest('[data-lid]');
    if (lidEl && !e.target.closest('[data-uid]')) { SLX.go('student/lecture/' + lidEl.getAttribute('data-lid')); return; }

    /* 预约成功页 */
    const bkT = e.target.closest('[data-booking-teacher]');
    if (bkT) { SLX.exBookingBackTeacher(bkT.getAttribute('data-booking-teacher')); return; }
    const bkA = e.target.closest('[data-booking-again]');
    if (bkA) { SLX.exBookingAgain(bkA.getAttribute('data-booking-again')); return; }

    /* 选择器 */
    const pickRemove = e.target.closest('[data-pick-remove]');
    if (pickRemove) { e.stopPropagation(); SLX.exPickerRemove(pickRemove.getAttribute('data-pick-remove')); return; }
    const pick = e.target.closest('[data-pick]');
    if (pick) { SLX.exPickerToggle(pick.getAttribute('data-pick')); return; }

    /* 院校跳转（最高优先级的通用 data-uid） */
    const uidEl = e.target.closest('[data-uid]');
    if (uidEl && !e.target.closest('button')) { SLX.go('student/university/' + uidEl.getAttribute('data-uid')); return; }
  });

  /* 通用关注（案例） */
  SLX.exFollow = function (id, btn, key) {
    const map = state[key] || (state[key] = {});
    map[id] = !map[id];
    save();
    if (btn) {
      btn.classList.toggle('followed', map[id]);
      btn.textContent = map[id] ? '已关注' : '关注';
    }
    toast(map[id] ? '已关注' : '已取消关注');
  };

})();
