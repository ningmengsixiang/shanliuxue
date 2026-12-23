/* 闪留学 H5 · 探索视图（1:1 还原设计稿）
 * 院校库 / 排名 / 专业库 / 案例 / 招生项目 / 名师 / 预约 / 讲座
 * 仅本文件与 css/views-explore.css 维护；数据来自 window.SLX_DATA，文案与静态结构按设计稿。 */
(function () {
  const D = window.SLX_DATA;
  const { icon, iconFill, esc, nav, go, back, toast, uid, mid, state, save, isFav, isChoice } = SLX;

  SLX.tmp = SLX.tmp || {};

  /* ==================== 基础工具 ==================== */

  function img(n) { return SLX.img(n) || ''; }
  function fmt(n) { return String(n == null ? 0 : n).replace(/\B(?=(\d{3})+(?!\d))/g, ','); }
  function clamp(s, n) { s = String(s || ''); return s.length > n ? s.slice(0, n) + '…' : s; }

  /* 校徽：设计稿真实裁切优先，其余复用已上传校徽 */
  const LOGO_SEQ = ['ex-logo-vanderbilt', 'ex-logo-sussex', 'ex-logo-lincoln', 'school-bristol', 'school-calgary'];
  function logoFor(u, i) {
    if (!u) return LOGO_SEQ[0];
    if (u.id === 'u6') return 'ex-logo-vanderbilt';
    const idx = (i != null ? i : D.universities.indexOf(u));
    return LOGO_SEQ[((idx % LOGO_SEQ.length) + LOGO_SEQ.length) % LOGO_SEQ.length];
  }
  function logoHTML(u, i, cls) {
    return `<img class="ex-logo ${cls || ''}" src="${img(logoFor(u, i))}" alt="${esc(u ? u.name : '')}">`;
  }

  /* 院校展示文案（设计稿口径；mock 无结构化字段时的本地补充，不改 data.js） */
  const U_EX = {
    u6: { alias: '多大、UToronto', loc: '美国-加利福尼亚-帕拉阿图', world: 20, region: 25, views: '2016', us: 10, qs: 108, the: 22, rus: 10, rqs: 17, rth: 12, rate: '8%-10%', deadline: '9月12日-3月29日', fee: '$63,432-88,654', appfee: '$0-200', dorm: '$12,402', living: '$63,432' }
  };
  function uEx(u) { return U_EX[u.id] || {}; }
  function uLoc(u) { const e = uEx(u); return e.loc || `${u.country}-${u.city || ''}`.replace(/-$/, ''); }
  function uWorld(u) { return uEx(u).world || u.qs; }
  function uRegion(u) { return uEx(u).region || Math.max(10, (u.qs || 30) + 5); }

  function favHTML(id, size) {
    const on = isFav(id);
    return `<button type="button" class="ex-iconbtn" aria-label="收藏" onclick="event.stopPropagation();SLX.exFav('${id}',this)">${on ? iconFill('heart', size || 20) : icon('heart', size || 20)}</button>`;
  }
  SLX.exFav = function (id, btn) {
    const i = state.favorites.indexOf(id);
    if (i >= 0) state.favorites.splice(i, 1); else state.favorites.push(id);
    save();
    const on = isFav(id);
    if (btn) { btn.classList.toggle('on', on); btn.innerHTML = on ? iconFill('heart', 20) : icon('heart', 20); }
    toast(on ? '已收藏' : '已取消收藏');
  };

  function choiceBtn(id, cls) {
    const on = isChoice(id);
    return `<button type="button" class="ex-cta ${cls || ''} ${on ? 'is-dark' : ''}" onclick="SLX.exChoice('${id}',this)">
      ${on ? icon('check', 18) : icon('plus', 18)}<span>${on ? '已加入选校' : '加入选校'}</span></button>`;
  }
  SLX.exChoice = function (id, btn) {
    const i = state.choices.indexOf(id);
    if (i >= 0) state.choices.splice(i, 1); else state.choices.push(id);
    save();
    const on = isChoice(id);
    if (btn) { btn.classList.toggle('is-dark', on); btn.innerHTML = (on ? icon('check', 18) : icon('plus', 18)) + `<span>${on ? '已加入选校' : '加入选校'}</span>`; }
    toast(on ? '已加入我的选校' : '已移出选校');
  };

  /* 底部弹层（复用 app.js 自动移除的 #explore-sheet） */
  function sheet(html) {
    let c = document.getElementById('explore-sheet');
    if (!c) { c = document.createElement('div'); c.id = 'explore-sheet'; document.body.appendChild(c); }
    c.innerHTML = `<div class="mask" onclick="if(event.target===this)SLX.exCloseSheet()"><div class="ex-sheet">${html}</div></div>`;
  }
  SLX.exCloseSheet = function () { const c = document.getElementById('explore-sheet'); if (c) c.innerHTML = ''; };

  function empty(title, desc) {
    return `<div class="ex-empty"><b>${esc(title)}</b><p>${esc(desc || '')}</p></div>`;
  }

  /* 通用分组信息行（左灰 label / 右值） */
  function kvRows(rows) {
    return `<div class="ex-kv">${rows.map(([k, v, opt]) =>
      `<div class="ex-kvrow"><span class="ex-k">${esc(k)}</span><span class="ex-v ${opt && opt.blue ? 'is-blue' : ''}">${v == null || v === '' ? '—' : v}</span></div>`).join('')}</div>`;
  }

  /* 顶部搜索 */
  function searchBar(ph, id, val, onInput) {
    return `<div class="ex-search">${icon('search', 18)}<input id="${id}" value="${esc(val || '')}" placeholder="${esc(ph)}" oninput="${onInput}"></div>`;
  }

  /* 三列筛选条 */
  function filterBar(items, active) {
    return `<div class="ex-fbar">${items.map((it) => `
      <button type="button" class="ex-fb ${active === it.key ? 'on' : ''}" onclick="SLX.exFB('${it.key}')">
        <span>${esc(it.label)}</span><i class="ex-caret ${active === it.key ? 'up' : ''}"></i>
      </button>`).join('')}</div>`;
  }

  /* ==================== 1. 院校库 ==================== */

  const college = { q: '', country: '全部', rank: '全部', more: { stage: '不限', toefl: '不限', ielts: '不限', fee: '不限' }, alliance: false };

  function matchCollege(u) {
    if (college.q) {
      const hay = [u.name, u.en, u.country, u.city, (u.tags || []).join(' ')].join(' ').toLowerCase();
      if (hay.indexOf(college.q.toLowerCase()) < 0) return false;
    }
    if (college.country !== '全部' && u.country !== college.country) return false;
    if (college.rank !== '全部') {
      const max = college.rank === '前10名' ? 10 : college.rank === '前30名' ? 30 : college.rank === '前50名' ? 50 : 100;
      if (uWorld(u) > max) return false;
    }
    return true;
  }

  function collegeRow(u, i) {
    return `<div class="ex-unirow" onclick="SLX.go('student/university/${u.id}')">
      ${logoHTML(u, i)}
      <div class="ex-uni-main">
        <div class="ex-uni-name">${esc(u.name)}</div>
        <div class="ex-uni-en">${esc(u.en)}</div>
        <div class="ex-uni-loc">${esc(uLoc(u))}</div>
        <div class="ex-badges">
          <span class="ex-badge ex-b-dark">世界</span><span class="ex-btxt">世界综合排名：${uWorld(u)}</span>
        </div>
        <div class="ex-badges">
          <span class="ex-badge ex-b-yellow">区域</span><span class="ex-btxt">美国综合排名：${uRegion(u)}</span>
        </div>
      </div>
      <span class="ex-arrow">${icon('right', 22)}</span>
    </div>`;
  }

  function collegeListHTML() {
    const list = D.universities.filter(matchCollege);
    if (!list.length) return empty('没有找到匹配的院校', '试试更换关键词或筛选条件');
    return list.map((u) => collegeRow(u, D.universities.indexOf(u))).join('');
  }

  SLX.exCollegeSearch = function (v) { college.q = v || ''; const el = document.getElementById('ex-college-list'); if (el) el.innerHTML = collegeListHTML(); };

  const COUNTRIES = ['全部', '美国', '英国', '新加坡', '澳大利亚', '加拿大', '中国香港'];
  const RANKS = ['全部', '前10名', '前30名', '前50名', '前100名'];

  function optionList(title, options, current, pickFn) {
    return `<div class="ex-sheet-title">${esc(title)}</div>
      <div class="ex-opts">${options.map((o) => `
        <div class="ex-opt ${o === current ? 'on' : ''}" onclick="SLX.${pickFn}('${esc(o)}')">
          <span>${esc(o)}</span>${o === current ? `<i class="ex-check">${iconFill('check', 20)}</i>` : ''}
        </div>`).join('')}</div>`;
  }
  SLX.exCollegeCountry = function (v) { college.country = v; SLX.exCloseSheet(); SLX.exRefreshCollege(); };
  SLX.exCollegeRank = function (v) { college.rank = v; SLX.exCloseSheet(); SLX.exRefreshCollege(); };
  SLX.exRefreshCollege = function () {
    const list = document.getElementById('ex-college-list');
    if (list) list.innerHTML = collegeListHTML();
    const labels = { country: college.country, rank: college.rank };
    document.querySelectorAll('[data-fb]').forEach((b) => {
      const k = b.getAttribute('data-fb');
      const lab = b.querySelector('.ex-fb-txt');
      if (lab && labels[k] && labels[k] !== '全部') lab.textContent = labels[k];
      b.classList.toggle('on', labels[k] !== '全部');
    });
  };

  SLX.exFB = function (kind) {
    if (kind === 'country') {
      sheet(optionList('国家筛选', COUNTRIES, college.country, 'exCollegeCountry'));
    } else if (kind === 'rank') {
      sheet(optionList('综合排名', RANKS, college.rank, 'exCollegeRank'));
    } else {
      moreFilterSheet();
    }
  };

  const MORE_GROUPS = [
    { key: 'stage', title: '求学阶段', opts: ['不限', '高中', '本科', '硕士', '博士'] },
    { key: 'toefl', title: '托福成绩', opts: ['不要求', '不限', '80分以下', '80-90分', '90-100分', '100分以上'] },
    { key: 'ielts', title: '雅思成绩', opts: ['不限', '不要求', '80分以下', '80-90分', '90-100分', '100分以上'] },
    { key: 'fee', title: '年花费(美元)', opts: ['不限', '2万以下', '2-3万', '3-4万', '4万以上'] }
  ];
  function moreFilterSheet() {
    const html = MORE_GROUPS.map((g) => `
      <div class="ex-mgroup">
        <div class="ex-mtitle">${g.title}</div>
        <div class="ex-mchips">${g.opts.map((o) => `
          <button type="button" class="ex-mchip ${college.more[g.key] === o ? 'on' : ''}"
            onclick="SLX.exMorePick('${g.key}','${esc(o)}',this)">${esc(o)}</button>`).join('')}</div>
      </div>`).join('');
    sheet(`${html}
      <div class="ex-sheet-actions">
        <button class="ex-btn-dark" onclick="SLX.exMoreReset()">重置</button>
        <button class="ex-btn-yellow" onclick="SLX.exMoreApply()">完成</button>
      </div>`);
  }
  SLX.exMorePick = function (key, val, el) {
    college.more[key] = val;
    if (el && el.parentElement) el.parentElement.querySelectorAll('.ex-mchip').forEach((c) => c.classList.toggle('on', c === el));
  };
  SLX.exMoreReset = function () {
    college.more = { stage: '不限', toefl: '不限', ielts: '不限', fee: '不限' };
    moreFilterSheet();
  };
  SLX.exMoreApply = function () { SLX.exCloseSheet(); toast('筛选条件已应用'); };

  SLX.exToggleAlliance = function () { college.alliance = !college.alliance; SLX.render(); };

  SLX.views['student/college'] = function () {
    const activeCount = (college.country !== '全部') + (college.rank !== '全部') +
      Object.values(college.more).filter((v) => v !== '不限' && v !== '不要求').length;
    return `
    <div class="ex-page">
      <div class="ex-navbar">
        <button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button>
        <div class="ex-navtitle">院校库</div>
        <div class="ex-navright"></div>
      </div>
      <div class="ex-college-search">${searchBar('院校中文名/英文名/英文缩写', 'ex-college-q', college.q, "SLX.exCollegeSearch(this.value)")}</div>
      <div class="ex-fbar">
        <button type="button" class="ex-fb ${college.country !== '全部' ? 'on' : ''}" data-fb="country" onclick="SLX.exFB('country')">
          <span class="ex-fb-txt">${college.country === '全部' ? '国家筛选' : college.country}</span><i class="ex-caret"></i></button>
        <button type="button" class="ex-fb ${college.rank !== '全部' ? 'on' : ''}" data-fb="rank" onclick="SLX.exFB('rank')">
          <span class="ex-fb-txt">${college.rank === '全部' ? '综合排名' : college.rank}</span><i class="ex-caret"></i></button>
        <button type="button" class="ex-fb ${activeCount ? 'on' : ''}" data-fb="more" onclick="SLX.exFB('more')">
          <span>更多筛选</span><i class="ex-caret"></i></button>
      </div>
      ${college.alliance ? `
      <div class="ex-ally">
        <img class="ex-ally-bg" src="${img('ex-campus-clean')}" alt="">
        <div class="ex-ally-mask"></div>
        <div class="ex-ally-inner">
          <div class="ex-ally-title">罗素大学集团</div>
          <p class="ex-ally-desc">罗素大学集团（英语：The Russell Group），有着英国“常春藤联盟”的美誉，代表着英国最顶尖的研究型大学。</p>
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
        <button class="ex-hnav" onclick="SLX.toast('更多操作')">${icon('more', 22)}</button>
      </div>
      <div class="ex-hero-body">
        <div class="ex-hero-top">
          <div class="ex-hero-logo">${logoHTML(u, i)}</div>
          ${choiceBtn(u.id, 'ex-hero-cta')}
        </div>
        <div class="ex-hero-name">${esc(u.name)}</div>
        <div class="ex-hero-en">${esc(u.en)}</div>
        <div class="ex-hero-meta">
          <span>别名：${esc(e.alias || u.name.replace(/大学$/, '') + '、' + u.en.split(' ')[0])}</span>
        </div>
        <div class="ex-hero-meta between">
          <span>地区：${esc(uLoc(u))}</span>
          <span class="ex-views">${icon('eye', 15)} ${e.views || '2016'}人看过</span>
        </div>
      </div>
      ${uniQuickHTML()}
      <div class="ex-rank-wrap">
        ${rankBarHTML('世界排名', e.us || 10, e.qs || 108, e.the || 22)}
        ${rankBarHTML('区域排名', e.rus || 10, e.rqs || 17, e.rth || 12)}
      </div>
      ${uniGalleryHTML()}
    </div>`;
  }

  function uniQuickHTML() {
    const qs = [
      ['school', '院校简介'], ['graph', '院校数据'], ['book', '择校理由'], ['doc', '申请案例']
    ];
    return `<div class="ex-quick">${qs.map(([ic, t]) => `
      <button type="button" class="ex-quick-item" onclick="SLX.exUniQuick('${t}')">
        <span class="ex-quick-ic">${icon(ic, 26)}</span><span>${t}</span>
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
    return `<div class="ex-gallery-head"><span>视频/照片</span><button onclick="SLX.toast('查看全部照片')">更多 ${icon('right', 14)}</button></div>
      <div class="ex-gallery">
        <img src="${img('ex-photo-red')}" alt="">
        <img src="${img('ex-photo-glass')}" alt="">
        <img src="${img('ex-campus-clean')}" alt="">
      </div>`;
  }

  /* ---- 各 Tab 内容 ---- */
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
          ['申请学期', '大部分研究生项目接受秋季学期入学申请，部分专业接受春季入学申请。']
        ])}
      </div>
      <div class="ex-infosec">
        <div class="ex-infosec-h">留学费用</div>
        ${kvRows([
          ['总花费', '$' + (e.fee || '63,432-88,654')],
          ['申请费', e.appfee || '$0-200'],
          ['学费', '$' + (e.fee || '63,432-88,654')],
          ['住宿费', e.dorm || '$12,402'],
          ['生活费', e.living || '$63,432']
        ])}
      </div>
      ${sec('考试要求', `<p class="ex-p">托福 / 雅思成绩要求因专业与学历层次而异，建议以院校官网最新要求为准。</p>`, false)}
      ${sec('申请材料', `<p class="ex-p">通常包括在线申请表、成绩单、学位证明、语言成绩、推荐信、个人陈述与简历等。</p>`, false)}
      ${sec('申请流程', `<p class="ex-p">选校定位 → 背景提升与材料准备 → 递交申请 → 面试与补件 → 等待录取 → 确认入读与签证。</p>`, false)}`;
  }

  function uniGradTab(u) {
    return `<div class="ex-infosec"><div class="ex-infosec-h">研究生申请</div>
      <p class="ex-p">${esc(u.name)}研究生项目覆盖多个学科方向，多数项目要求本科相关专业背景、语言成绩及 GRE/GMAT（部分项目可选）。</p>
      ${kvRows([['申请周期', '通常 1 年'], ['学制', '1-2 年'], ['学费', uEx(u).fee || '$63,432-88,654']])}</div>
      <div class="ex-infosec"><div class="ex-infosec-h">热门硕士项目</div>
        ${(u.majors || []).map((midv) => { const m = mid(midv); return m ? `<div class="ex-progrow" onclick="SLX.go('student/major/${m.id}')"><div><b>${esc(m.name)}</b><span>${esc(m.en)}</span></div>${icon('right', 18)}</div>` : ''; }).join('')}
      </div>`;
  }
  function uniArtTab(u) {
    return `<div class="ex-infosec"><div class="ex-infosec-h">艺术生申请</div>
      <p class="ex-p">艺术与设计类专业通常需要提交作品集、个人陈述与面试，部分项目接受跨专业申请。</p>
      ${kvRows([['作品集', '10-20 件代表性作品'], ['语言要求', '雅思 6.5-7.0 / 托福 90-100'], ['申请截止', uEx(u).deadline || '9月12日-3月29日']])}</div>`;
  }

  function uniDeptTab() {
    const stats = [['6', '院系数'], ['85', '专业数'], ['2', '本科项目'], ['63', '硕士项目'], ['41', '博士项目']];
    const depts = [
      { n: '社会科学学部', en: 'Times Higher Education', ps: ['互联网-社会科学硕士(MSC)', '社会学与人口学-硕士Mphil', '社会学-硕士MSc'] },
      { n: '人文与艺术学部', en: 'Times Higher Education', ps: ['设计与应用艺术-硕士MA', '视觉传达-硕士MFA', '媒体与传播-硕士MA'] }
    ];
    return `<div class="ex-dept-stats">${stats.map(([v, l]) => `<div><b>${v}</b><span>${l}</span></div>`).join('')}</div>
      ${depts.map((d) => `
      <div class="ex-deptcard">
        <div class="ex-dept-h">
          <span class="ex-the">THE</span>
          <div><b>${esc(d.n)}</b><span>${esc(d.en)}</span></div>
        </div>
        ${d.ps.map((p) => `<div class="ex-dept-prog" onclick="SLX.toast('${esc(p)} 项目详情')">${esc(p)}</div>`).join('')}
      </div>`).join('')}`;
  }

  function uniDiscussTab(u) {
    const list = [
      { n: '张晓华', t: '同学你好，每年预算10w，目前只能排除澳大利亚和新加坡，西班牙接受全日制大专直接申请硕士，一年制为主，注册费2000到7000欧元不等，可考虑加泰罗尼亚大区的学校。', date: '01-18 山东' },
      { n: 'Allen学长', t: '范德堡的教育学院口碑很好，课程小班制，教授会认真记得每一个学生，建议提前准备文书与推荐信。', date: '12-02 美国' }
    ];
    return list.map((q) => `
      <div class="ex-qa">
        <div class="ex-qa-h"><span class="ex-ava-sm">${esc(q.n.slice(0, 1))}</span><b>${esc(q.n)}</b><span class="ex-qa-date">${esc(q.date)}</span></div>
        <p>${esc(q.t)}</p>
        <div class="ex-qa-foot"><span>${icon('chat', 14)} 回复</span><span>${icon('heart', 14)} 有用</span></div>
      </div>`).join('');
  }

  function uniCircleTab(u) {
    const tags = ['#美国大学', '#范德堡大学', '#范德堡学长学姐'];
    const posts = [
      { t: '你是否向往着去国外拓宽自己的视野呢？', n: '张小花', like: '1540' },
      { t: '在范德堡读教育学的真实体验：课程小而精，教授真的会记得你的名字。', n: 'Allen', like: '968' }
    ];
    return `<div class="ex-tags">${tags.map((t) => `<span>${t}</span>`).join('')}</div>
      ${posts.map((p) => `
      <div class="ex-circle-card" onclick="SLX.go('student/community')">
        <p>${esc(p.t)}</p>
        <div class="ex-circle-foot"><span class="ex-ava-sm">${esc(p.n.slice(0, 1))}</span><b>${esc(p.n)}</b><span>${icon('heart', 14)} ${p.like}</span></div>
      </div>`).join('')}`;
  }

  function uniTabBody(u, tab) {
    switch (tab) {
      case '研究生': return uniGradTab(u);
      case '艺术生': return uniArtTab(u);
      case '院系': return uniDeptTab();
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
    el.querySelector('.ex-caret') && el.querySelector('.ex-caret').classList.toggle('up', !body.classList.contains('hide'));
  };
  SLX.exUniQuick = function (t) { toast(`「${t}」模块演示中`); };

  SLX.views['student/university/:id'] = function (params) {
    const u = uid(params.id);
    if (!u) return `<div class="ex-page">${nav('院校详情')}${empty('院校不存在', '返回院校库看看其他学校')}</div>`;
    const i = D.universities.indexOf(u);
    const e = uEx(u);
    const tab = uniTabState[u.id] || '本科';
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
      <div class="ex-bottombar">
        <button class="ex-bb-item" onclick="SLX.toast('对比功能演示中')">${icon('graph', 22)}<span>对比</span></button>
        <button class="ex-bb-item" onclick="SLX.toast('录取率测算演示中')">${icon('eye', 22)}<span>录取率</span></button>
        <button class="ex-bb-item" onclick="SLX.exFav('${u.id}',this)">${icon('heart', 22)}<span>收藏</span></button>
        <button class="ex-bb-main" onclick="SLX.go('student/teachers')">名师咨询</button>
      </div>
    </div>`;
  };

  /* ==================== 3. 排名大全 ==================== */

  const rankState = { org: '大学', type: '综合排名', scope: '世界' };
  const RANK_ORGS = [
    { id: 'the', name: '泰晤士高等教育', en: 'Times Higher Education', year: '2025', title: '2025世界大学排名', count: '1963' },
    { id: 'qs', name: 'QS世界大学排名', en: 'QS World University Rankings', year: '2026', title: '2026世界大学排名', count: '1500' },
    { id: 'usn', name: 'US News世界大学排名', en: 'US News Best Global Universities', year: '2025', title: '2025世界大学排名', count: '2250' }
  ];

  SLX.exRankFilter = function (k) {
    const opts = k === 'org' ? ['大学', ...RANK_ORGS.map((o) => o.name)]
      : k === 'type' ? ['综合排名', '学科排名', '地域排名'] : ['世界', '美国', '英国', '中国香港'];
    const cur = rankState[k === 'org' ? 'org' : k === 'type' ? 'type' : 'scope'];
    sheet(optionList(k === 'org' ? '选择机构' : k === 'type' ? '排名类型' : '排名范围', opts, cur,
      k === 'org' ? 'exRankPickOrg' : k === 'type' ? 'exRankPickType' : 'exRankPickScope'));
  };
  SLX.exRankPickOrg = (v) => { rankState.org = v; SLX.exCloseSheet(); SLX.render(); };
  SLX.exRankPickType = (v) => { rankState.type = v; SLX.exCloseSheet(); SLX.render(); };
  SLX.exRankPickScope = (v) => { rankState.scope = v; SLX.exCloseSheet(); SLX.render(); };

  SLX.views['student/rankings'] = function () {
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">排名大全</div><div class="ex-navright"></div></div>
      <div class="ex-college-search">${searchBar('院校中文名/英文名/英文缩写', 'ex-rank-q', '', "SLX.toast('搜索演示')")}</div>
      <div class="ex-fbar">
        <button class="ex-fb" onclick="SLX.exRankFilter('org')"><span>${rankState.org}</span><i class="ex-caret"></i></button>
        <button class="ex-fb" onclick="SLX.exRankFilter('type')"><span>${rankState.type}</span><i class="ex-caret"></i></button>
        <button class="ex-fb" onclick="SLX.exRankFilter('scope')"><span>${rankState.scope}</span><i class="ex-caret"></i></button>
      </div>
      <div class="ex-rank-cards">
        ${RANK_ORGS.map((o, idx) => `
        <div class="ex-rankcard" onclick="SLX.go('student/ranking/${o.id}')">
          <img class="ex-rank-badge" src="${img('home-rank-badge')}" alt="${o.year}">
          <div class="grow">
            <div class="ex-rank-org">${esc(o.name)}</div>
            <div class="ex-rank-title">${esc(o.title)}</div>
          </div>
        </div>`).join('')}
      </div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };

  /* 榜单详情（新增路由） */
  SLX.views['student/ranking/:id'] = function (params) {
    const o = RANK_ORGS.find((x) => x.id === params.id) || RANK_ORGS[0];
    const rows = (D.rankings.qs2026 || []).slice(0, 7);
    return `
    <div class="ex-page">
      <div class="ex-rank-hero">
        <img class="ex-hero-bg" src="${img('ex-campus-clean')}" alt="">
        <div class="ex-hero-mask"></div>
        <div class="ex-hero-nav"><button class="ex-hnav" onclick="SLX.back()">${icon('back', 24)}</button></div>
        <div class="ex-rank-hero-inner">
          <img class="ex-rank-badge lg" src="${img('home-rank-badge')}" alt="">
          <div>
            <div class="ex-rh-org">${esc(o.name)}</div>
            <div class="ex-rh-title">${esc(o.title)}</div>
          </div>
        </div>
        <button class="ex-rh-intro" onclick="SLX.go('student/rank-intro')">${esc(o.name)}排行榜介绍 ${icon('right', 16)}</button>
        <div class="ex-rh-count">共${o.count}所院校</div>
      </div>
      <div class="ex-rank-list ex-sheet-top">
        ${rows.map((r, i) => {
          const u = uid(r.uid); if (!u) return '';
          const top = i < 3;
          const cls = i === 0 ? 'c1' : i === 1 ? 'c2' : i === 2 ? 'c3' : '';
          const label = top ? `Top${i + 1}` : String(i + 1).padStart(2, '0');
          return `<div class="ex-rankrow" onclick="SLX.go('student/university/${u.id}')">
            <span class="ex-rankno ${cls}">${label}</span>
            ${logoHTML(u, D.universities.indexOf(u), 'sm')}
            <div class="grow"><div class="ex-uni-name">${esc(u.name)}</div><div class="ex-uni-en">${esc(u.en)}</div></div>
          </div>`;
        }).join('')}
      </div>
    </div>`;
  };

  /* 排行简介（新增路由） */
  SLX.views['student/rank-intro'] = function () {
    return `
    <div class="ex-page ex-intro-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle"></div><div class="ex-navright"></div></div>
      <div class="ex-intro-head">
        <img src="${img('ex-the-logo')}" alt="THE">
        <div><b>泰晤士高等教育</b><span>Times Higher Education</span></div>
      </div>
      <div class="ex-intro-body">
        <p>“泰晤士高等教育”常见的英文表达是 Times Higher Education，简称 THE。泰晤士高等教育是一个知名的机构，它提供全球大学的排名和分析。</p>
        <p>泰晤士高等教育世界大学排名是其最知名的业务之一，与 QS 世界大学排名、ARWU 世界大学学术排名、USNews 世界大学排名并称为四大权威大学世界排名，排名每年更新一次，以教学、研究、论文引用、国际化、产业收入等 5 个范畴共计 13 个指标（2024 年有 18 个绩效指标），为全世界最好的 1000 余所大学（涉及近 90 个国家和地区）排列名次。此外还发布世界大学声誉排名、年轻大学排名、亚洲大学排名、日本大学排名、世界大学影响力排名等多个专项排名。</p>
      </div>
    </div>`;
  };

  /* ==================== 4. 专业库 ==================== */

  const TAX = {
    '理科工科': { subs: ['自然资源与保护', '计算机与信息科学', '工程学', '数学与统计学', '物理科学'], items: ['自然资源与保护', '自然资源保护与研究', '林业', '野生省区与野地科学及管理', '计算机与信息科学及支持服务', '数据处理', '信息科学/研究', '计算机系统分析'] },
    '人文社科': { subs: ['教育学', '心理学', '社会学', '语言与文学', '历史与考古'], items: ['教育学', '心理学', '社会学', '英语语言文学', '历史学'] },
    '商科管理': { subs: ['金融', '会计', '工商管理', '市场营销', '经济学'], items: ['金融学', '会计学', '工商管理', '市场营销', '经济学'] },
    '医药生物': { subs: ['临床医学', '药学', '生物科学', '公共卫生', '护理学'], items: ['临床医学', '药学', '生物科学', '公共卫生', '护理学'] },
    '艺术建筑': { subs: ['设计与应用艺术', '视觉与表演艺术', '建筑与规划', '传媒与影视', '音乐与舞蹈'], items: ['设计与应用艺术', '视觉传达设计', '工业设计', '商业摄影', '时尚/服装设计', '室内设计', '平面设计', '插画'] }
  };
  const majorState = { cat: '理科工科', sub: '自然资源与保护', q: '' };

  function majorCatOf(m) {
    if (m.field === '商科') return '商科管理';
    if (m.field === '艺术设计') return '艺术建筑';
    if (m.field === '计算机与信息') return '理科工科';
    return '人文社科';
  }
  function majorDisplayName(m) {
    if (m.id === 'm5') return '设计与应用艺术';
    return m.name;
  }

  SLX.exMajorCat = function (cat) { majorState.cat = cat; majorState.sub = TAX[cat].subs[0]; SLX.render(); };
  SLX.exMajorSub = function (sub) { majorState.sub = sub; SLX.render(); };
  SLX.exMajorSearch = function (v) { majorState.q = v || ''; const el = document.getElementById('ex-major-right'); if (el) el.innerHTML = majorRightHTML(); };

  function majorRightHTML() {
    const tax = TAX[majorState.cat];
    let items = tax.items;
    if (majorState.q) items = items.filter((x) => x.indexOf(majorState.q) >= 0);
    /* 若命中真实 mock 专业，优先展示可点击专业 */
    const matched = D.majors.filter((m) => majorCatOf(m) === majorState.cat &&
      (!majorState.q || (m.name + m.en).toLowerCase().indexOf(majorState.q.toLowerCase()) >= 0));
    const rows = matched.length ? matched.map((m) => `
      <div class="ex-major-row is-link" onclick="SLX.go('student/major/${m.id}')">${esc(majorDisplayName(m))}</div>`)
      : items.map((it) => `<div class="ex-major-row ${it === majorState.sub ? 'is-active' : ''}" onclick="SLX.exMajorPickItem('${esc(it)}')">${esc(it)}</div>`);
    if (!rows.length) return empty('暂无相关专业', '换个关键词试试');
    return rows.join('');
  }
  SLX.exMajorPickItem = function (name) {
    const m = D.majors.find((x) => majorDisplayName(x).indexOf(name.slice(0, 2)) >= 0 || x.name.indexOf(name.slice(0, 2)) >= 0);
    if (m) SLX.go('student/major/' + m.id); else toast('该专业方向详情正在整理中');
  };

  function promoCardsHTML() {
    return `<div class="ex-promos">
      <div class="ex-promo" onclick="SLX.toast('学历提升评估演示')">
        <div class="ex-promo-txt"><b>学历提升评估</b><span>制定学历提升计划</span></div>
        <span class="ex-promo-arrow">${icon('right', 18)}</span>
        <img src="${img('ex-gradcap')}" alt="">
      </div>
      <div class="ex-promo" onclick="SLX.toast('移民评估演示')">
        <div class="ex-promo-txt"><b>移民评估</b><span>您是否符合移民条件</span></div>
        <span class="ex-promo-arrow">${icon('right', 18)}</span>
        <img src="${img('ex-globe')}" alt="">
      </div>
    </div>`;
  }

  SLX.views['student/majors'] = function () {
    const cats = Object.keys(TAX);
    const subs = TAX[majorState.cat].subs;
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">专业库</div><div class="ex-navright"></div></div>
      <div class="ex-college-search">${searchBar('院校中文名/英文名/英文缩写', 'ex-major-q', majorState.q, "SLX.exMajorSearch(this.value)")}</div>
      <div class="ex-pad">${promoCardsHTML()}</div>
      <div class="ex-cattabs">
        ${cats.map((c) => `<button class="${majorState.cat === c ? 'on' : ''}" onclick="SLX.exMajorCat('${c}')">${c}</button>`).join('')}
      </div>
      <div class="ex-major-body">
        <div class="ex-major-left">
          ${subs.map((s) => `<button class="${majorState.sub === s ? 'on' : ''}" onclick="SLX.exMajorSub('${esc(s)}')">${esc(s)}</button>`).join('')}
        </div>
        <div class="ex-major-right" id="ex-major-right">${majorRightHTML()}</div>
      </div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };

  /* ==================== 5. 专业详情 ==================== */

  const MAJOR_TABS = ['专业简介', '院校项目', '相关圈子', '成功案例'];
  const majorTabState = {};
  const BRANCHES = [
    { n: '商业与广告艺术', en: 'Commercial and Advertising Art', c: 'pink', d: '商业艺术是一种以商业目的为导向，运用各种艺术手段来促进商品销售、品牌推广或服务营销的艺术形式，涵盖产品设计、包装设计、品牌形象设计、商业插画、商业摄影等多个领域。' },
    { n: '工业设计', en: 'Industrial design', c: 'orange', d: '工业设计关注产品的功能、外观与用户体验，通过人机工程与材料工艺实现量产与美学的平衡。' },
    { n: '商业摄影', en: 'Commercial Photography', c: 'green', d: '商业摄影以品牌传播与商品销售为目标，涵盖产品、人像、空间与广告影像创作。' },
    { n: '时尚/服装设计', en: 'Fashion Design', c: 'blue', d: '服装设计融合艺术、工艺、面料与商业洞察，涵盖成衣、高定、配饰与品牌系列开发。' },
    { n: '室内设计', en: 'Interior design', c: 'cyan', d: '室内设计通过空间规划、色彩、灯光与材料营造安全、舒适且具有审美价值的居住与商业环境。' },
    { n: '平面设计', en: 'Graphic Design', c: 'purple', d: '平面设计以视觉符号与版式传达信息，应用于品牌、出版物、包装与数字界面。' },
    { n: '插画', en: 'Illustration', c: 'pink2', d: '插画以绘画语言叙述内容，广泛应用于出版、广告、游戏、影视与文创产品。' }
  ];
  const COURSES = [
    ['多媒体创作', 'Industrial design'], ['图像处理', 'Commercial Photography'], ['工业设计与印刷', 'Fashion Design']
  ];
  const JOBS = [
    ['广告公司高管', 'Advertising executives', '$135,900'],
    ['服装设计师', 'Advertising executives', '$135,900'],
    ['工业设计师', 'Advertising executives', '$135,900']
  ];

  function majorInfoCard(m) {
    const isArt = m.id === 'm5';
    return `<div class="ex-m-hero">
      <div class="ex-m-hero-bg"></div>
      <div class="ex-m-nav">
        <button class="ex-hnav" onclick="SLX.back()">${icon('back', 24)}</button>
        <div class="ex-m-actions">
          <button class="ex-hnav" onclick="SLX.exFav('${m.id}',this)">${icon('heart', 22)}</button>
          <button class="ex-hnav" onclick="SLX.toast('分享链接已复制')">${icon('share', 22)}</button>
        </div>
      </div>
      <div class="ex-m-card">
        <div class="ex-m-name">${esc(majorDisplayName(m))}</div>
        <div class="ex-m-en">${esc(m.en)}</div>
        <div class="ex-m-cat">所属门类：<span>${isArt ? '艺术建筑' : m.field}</span></div>
        <div class="ex-m-cat">所属学科：<span>${isArt ? '视觉与表演艺术' : m.field}</span></div>
      </div>
    </div>`;
  }

  function majorIntroHTML(m) {
    return `
      <div class="ex-sec">
        <div class="ex-sec-h">专业定义</div>
        <p class="ex-p">${esc(m.intro)}<button class="ex-inline-more" onclick="SLX.toast('已展开全部内容')">展开</button></p>
      </div>
      <div class="ex-sec">
        <div class="ex-sec-h">专业分支</div>
        <div class="ex-branches">
          ${BRANCHES.map((b, i) => `
          <div class="ex-branch ${b.c} ${i === 0 ? 'open' : ''}">
            <button class="ex-branch-h" onclick="SLX.exBranch(this)">
              <span><b>${esc(b.n)}</b><em>${esc(b.en)}</em></span>
              <i class="ex-caret ${i === 0 ? 'up' : ''}"></i>
            </button>
            <div class="ex-branch-b">${esc(b.d)}</div>
          </div>`).join('')}
        </div>
      </div>
      <div class="ex-sec">
        <div class="ex-sec-h">经典课程</div>
        ${COURSES.map(([n, en]) => `<div class="ex-course"><b>${esc(n)}</b><span>${esc(en)}</span></div>`).join('')}
      </div>
      <div class="ex-sec">
        <div class="ex-sec-h">就业形势</div>
        <p class="ex-p">视觉传达设计（Visual Communication Design）是指依据特定的设计目的，对信息进行分析、归纳并通过文字、图形、色彩、造型等基本视觉元素进行设计创作，以视觉媒介为载体，将信息高效、准确、美观地传达给受众。<button class="ex-inline-more">展开</button></p>
      </div>
      <div class="ex-sec">
        <div class="ex-sec-h">岗位与薪资</div>
        ${JOBS.map(([n, en, sal]) => `<div class="ex-job"><div><b>${esc(n)}</b><span>${esc(en)}</span></div><div class="ex-sal"><b>${sal}</b><em>平均年薪</em></div></div>`).join('')}
      </div>`;
  }

  function majorSchoolsHTML(m) {
    const schools = (m.schools || []).map((id) => uid(id)).filter(Boolean);
    const progs = ['学习设计、创新和技术', '设计研究：减灾与弹性设计-硕士', '城市设计-硕士MArch'];
    return `<div class="ex-m-filter"><span>全球 <i class="ex-caret up"></i></span><span>全部院校 <i class="ex-caret"></i></span></div>
      ${schools.slice(0, 3).map((u, i) => `
      <div class="ex-m-schoolcard">
        <div class="ex-m-school-h" onclick="SLX.go('student/university/${u.id}')">
          ${logoHTML(u, i, 'sm')}
          <div><b>${esc(u.name)}</b><span>${esc(u.en)}</span></div>
        </div>
        ${progs.map((p) => `<div class="ex-m-prog"><b>${esc(p)}</b><span>Industrial design</span></div>`).join('')}
      </div>`).join('')}`;
  }

  function majorCirclesHTML() {
    return [0, 1, 2].map(() => `
      <div class="ex-circle-card">
        <p>你是否向往着去国外拓宽自己的视野呢？</p>
        <div class="ex-circle-foot"><span class="ex-ava-sm">张</span><b>张小花</b><span>${icon('heart', 14)} 1540</span></div>
      </div>`).join('');
  }

  function caseTileHTML(u, label) {
    return `<div class="ex-case-tile" onclick="SLX.go('student/cases')">
      ${logoHTML(u, 0, 'md')}
      <b>${esc(u ? u.name : '范德堡大学')}</b><span>${esc(label || '本科申请')}</span>
    </div>`;
  }
  function majorCasesHTML() {
    return [0, 1, 2].map(() => `
      <div class="ex-casecard">
        <div class="ex-case-top"><b>英国本科 理科工科专业</b><span>255人点赞</span></div>
        <div class="ex-tags-row">
          <span class="ex-tag ex-tag-dark">本科</span><span class="ex-tag ex-tag-y">教育学</span><span class="ex-tag ex-tag-y">设计与艺术应用</span>
        </div>
        <div class="ex-gpa"><em>GPA：</em>3.5 <em>雅思：</em>0.0</div>
        <div class="ex-case-tiles">${caseTileHTML(uid('u6'))}${caseTileHTML(uid('u6'))}</div>
      </div>`).join('');
  }

  SLX.exMajorTab = function (id, tab) {
    majorTabState[id] = tab;
    document.querySelectorAll('[data-mtab]').forEach((b) => b.classList.toggle('on', b.getAttribute('data-mtab') === tab));
    const body = document.getElementById('ex-mtab-body');
    const m = mid(id);
    if (!body || !m) return;
    body.innerHTML = tab === '院校项目' ? majorSchoolsHTML(m) : tab === '相关圈子' ? majorCirclesHTML() : tab === '成功案例' ? majorCasesHTML() : majorIntroHTML(m);
  };
  SLX.exBranch = function (btn) {
    const box = btn.parentElement;
    box.classList.toggle('open');
    const caret = btn.querySelector('.ex-caret');
    if (caret) caret.classList.toggle('up', box.classList.contains('open'));
  };

  SLX.views['student/major/:id'] = function (params) {
    const m = mid(params.id);
    if (!m) return `<div class="ex-page">${nav('专业详情')}${empty('专业不存在', '返回专业库')}</div>`;
    const tab = majorTabState[m.id] || '专业简介';
    return `
    <div class="ex-page ex-major-detail">
      ${majorInfoCard(m)}
      <div class="ex-m-sheet">
        <div class="ex-tabs ex-mtabs">
          ${MAJOR_TABS.map((t) => `<button data-mtab="${t}" class="${tab === t ? 'on' : ''}" onclick="SLX.exMajorTab('${m.id}','${t}')">${t}</button>`).join('')}
        </div>
        <div class="ex-tabbody" id="ex-mtab-body">
          ${tab === '院校项目' ? majorSchoolsHTML(m) : tab === '相关圈子' ? majorCirclesHTML() : tab === '成功案例' ? majorCasesHTML() : majorIntroHTML(m)}
        </div>
        <div class="ex-bottom-space"></div>
      </div>
    </div>`;
  };

  /* ==================== 6. 全球案例 ==================== */

  const caseState = { stage: '申请阶段', country: '申请国家', major: '申请专业方向' };

  function caseFilterBar() {
    const items = [['stage', '申请阶段'], ['country', '申请国家'], ['major', '申请专业方向']];
    return `<div class="ex-fbar ex-fbar3">${items.map(([k, d]) => `
      <button class="ex-fb" onclick="SLX.exCaseFilter('${k}')"><span>${caseState[k] === d ? d : caseState[k]}</span><i class="ex-caret"></i></button>`).join('')}</div>`;
  }
  SLX.exCaseFilter = function (k) {
    const opts = k === 'stage' ? ['申请阶段', '本科', '硕士', '博士'] : k === 'country' ? ['申请国家', '美国', '英国', '中国香港', '新加坡'] : ['申请专业方向', '理科工科', '商科管理', '人文社科', '艺术建筑'];
    const cur = caseState[k];
    sheet(optionList(k === 'stage' ? '申请阶段' : k === 'country' ? '申请国家' : '申请专业方向', opts, cur, 'exCasePick'));
    SLX.tmp._caseKey = k;
  };
  SLX.exCasePick = function (v) { const k = SLX.tmp._caseKey || 'stage'; caseState[k] = v; SLX.exCloseSheet(); SLX.render(); };

  function caseCardHTML(c) {
    const u = uid(c.uid) || uid('u6');
    return `<div class="ex-casecard" onclick="SLX.go('student/case/${c.id}')">
      <div class="ex-case-top"><b>${esc(c.title || '英国本科 理科工科专业')}</b><span>${c.likes || '255人点赞'}</span></div>
      <div class="ex-tags-row">
        <span class="ex-tag ex-tag-dark">${esc(c.stage || '本科')}</span>
        <span class="ex-tag ex-tag-y">${esc(c.tag1 || '教育学')}</span>
        <span class="ex-tag ex-tag-y">${esc(c.tag2 || '理工工科')}</span>
      </div>
      <div class="ex-gpa"><em>GPA：</em>${esc(c.gpa || '3.5')} <em>雅思：</em>${esc(c.ielts || '0.0')}</div>
      <div class="ex-case-tiles">
        ${caseTileHTML(u, '本科申请')}
        ${caseTileHTML(u, '本科申请')}
      </div>
    </div>`;
  }

  SLX.views['student/cases'] = function () {
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">全球案例</div><div class="ex-navright"></div></div>
      <div class="ex-college-search">${searchBar('院校中文名/英文名/英文缩写', 'ex-case-q', '', "SLX.toast('搜索演示')")}</div>
      <div class="ex-pad">${promoCardsHTML()}</div>
      ${caseFilterBar()}
      <div class="ex-case-list">${D.cases.map(caseCardHTML).join('')}</div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };

  /* ==================== 7. 案例详情 ==================== */

  const CASE_TABS = ['案例信息', '案例故事', '深度分析', '相关案例'];
  const caseTabState = {};
  function caseInfoHTML(c) {
    return `
      <div class="ex-infocard">
        <div class="ex-card-h">申请意向</div>
        ${kvRows([
          ['期望入学时间', '2024年'], ['申请时间', '2023年'], ['申请国家', '中国香港'],
          ['申请阶段', '本科'], ['申请专业', '商科管理'], ['期望学校范围', '世界综合排名TOP100']
        ])}
      </div>
      <div class="ex-infocard">
        <div class="ex-card-h">背景信息</div>
        ${kvRows([
          ['当前状态', '其他'], ['本科学校类型', '世界综合排名TOP100的海外大学'], ['本科学校名称', '曼彻斯特大学'],
          ['本科主修专业', '会计学'], ['其他语言成绩', 'GMAT：760']
        ])}
      </div>`;
  }
  function caseStoryHTML(c) {
    return `<div class="ex-infocard"><div class="ex-card-h">案例故事</div><p class="ex-p">${esc(c.desc || '同学在老师指导下完成选校定位、文书打磨与面试准备，最终拿到理想院校录取。')}</p></div>`;
  }
  function caseAnalysisHTML() {
    return `<div class="ex-infocard"><div class="ex-card-h">深度分析</div>
      <p class="ex-p">该案例的核心优势在于清晰的专业方向与扎实的学术背景；文书围绕职业规划串联实习与科研经历，形成完整叙事。建议同类背景同学提前 12 个月启动规划，并针对目标院校的偏好优化材料。</p></div>`;
  }
  function caseRelatedHTML() {
    return `<div class="ex-case-list">${D.cases.slice(1).map(caseCardHTML).join('')}</div>`;
  }

  SLX.exCaseTab = function (id, tab) {
    caseTabState[id] = tab;
    document.querySelectorAll('[data-ctab]').forEach((b) => b.classList.toggle('on', b.getAttribute('data-ctab') === tab));
    const body = document.getElementById('ex-ctab-body');
    const c = D.cases.find((x) => x.id === id);
    if (!body || !c) return;
    body.innerHTML = tab === '案例故事' ? caseStoryHTML(c) : tab === '深度分析' ? caseAnalysisHTML() : tab === '相关案例' ? caseRelatedHTML() : caseInfoHTML(c);
  };
  SLX.exFollow = function (btn) {
    const on = btn.classList.toggle('followed');
    btn.textContent = on ? '已关注' : '+关注';
    toast(on ? '已关注' : '已取消关注');
  };

  SLX.views['student/case/:id'] = function (params) {
    const c = D.cases.find((x) => x.id === params.id) || D.cases[0];
    const u = uid(c.uid) || uid('u6');
    const tab = caseTabState[c.id] || '案例信息';
    return `
    <div class="ex-page ex-case-detail">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">案例详情</div>
        <div class="ex-navright">
          <button class="ex-iconbtn" onclick="SLX.exFav('${c.id}',this)">${icon('heart', 21)}</button>
          <button class="ex-iconbtn" onclick="SLX.toast('分享链接已复制')">${icon('share', 21)}</button>
        </div>
      </div>
      <div class="ex-pad">
        <div class="ex-case-head">
          <div class="ex-case-title">${esc(c.title || '英国本科 理科工科专业')}</div>
          <div class="ex-case-eye">${icon('eye', 17)} 255</div>
          <div class="ex-tags-row">
            <span class="ex-tag ex-tag-dark">${esc(c.stage || '本科')}</span>
            <span class="ex-tag ex-tag-y">${esc(c.tag1 || '教育学')}</span>
            <span class="ex-tag ex-tag-y">${esc(c.tag2 || '设计与艺术应用')}</span>
          </div>
        </div>
        <div class="ex-author">
          <img src="${img('ex-case-avatar')}" alt="">
          <div class="grow">
            <div class="ex-author-name">张小花</div>
            <div class="ex-author-verified">${iconFill('shield', 15)} 闪留学实名认证老师</div>
          </div>
          <button class="ex-follow" onclick="SLX.exFollow(this)">+关注</button>
        </div>
      </div>
      <div class="ex-tabs ex-ctabs">
        ${CASE_TABS.map((t) => `<button data-ctab="${t}" class="${tab === t ? 'on' : ''}" onclick="SLX.exCaseTab('${c.id}','${t}')">${t}</button>`).join('')}
      </div>
      <div class="ex-pad ex-tabbody" id="ex-ctab-body">
        ${tab === '案例故事' ? caseStoryHTML(c) : tab === '深度分析' ? caseAnalysisHTML() : tab === '相关案例' ? caseRelatedHTML() : caseInfoHTML(c)}
      </div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };

  /* ==================== 8. 招生项目 ==================== */

  const PROJ_EX = [
    { school: '美国西北大学', name: '全球广告与品牌', en: 'Northwestern University', tags: ['本科', '教育学', '设计与艺术应用'], duration: '2-3年', fee: '$54,786', rate: '8%-10%', deadline: '9月12日-3月29日', term: '大部分研究生项目接受秋季学期入学申请，部分专业接受春季入学申请。', desc: '视觉传达设计（Visual Communication Design）是指依据特定的设计目的，对信息进行分析、归纳并通过文字、图形、色彩、造型等基本视觉元素进行设计创作，以视觉媒介为载体，将信息高效、准确、美观地传达给受众。', total: '$63,432-88,654', appfee: '$0-200' },
    { school: '美国西北大学', name: '整合营销传播', en: 'Northwestern University', tags: ['硕士', '商科管理', '市场营销'], duration: '1年', fee: '$62,000', rate: '12%-18%', deadline: '1月15日', term: '秋季入学为主，部分项目提供春季入学。', desc: '整合营销传播项目培养品牌策略、数据分析与跨渠道传播能力，适合希望进入市场营销、品牌与咨询领域的学生。', total: '$70,000-90,000', appfee: '$75' },
    { school: '美国西北大学', name: '计算机科学硕士', en: 'Northwestern University', tags: ['硕士', '理科工科', '计算机'], duration: '1.5-2年', fee: '$58,000', rate: '6%-10%', deadline: '12月1日', term: '秋季入学。', desc: '课程覆盖算法、机器学习、分布式系统与软件工程，提供科研与实习机会。', total: '$65,000-85,000', appfee: '$95' },
    { school: '美国西北大学', name: '教育与社会政策硕士', en: 'Northwestern University', tags: ['硕士', '人文社科', '教育学'], duration: '1-2年', fee: '$54,786', rate: '15%-22%', deadline: '2月1日', term: '秋季入学，部分方向可春季入学。', desc: '聚焦教育政策、教育管理与社会公平，强调量化研究与实践项目。', total: '$60,000-80,000', appfee: '$75' }
  ];

  const projState = { stage: '阶段', country: '国家', rank: '院校排名' };
  SLX.exProjFilter = function (k) {
    const opts = k === 'stage' ? ['阶段', '本科', '硕士', '博士'] : k === 'country' ? ['国家', '美国', '英国', '新加坡'] : ['院校排名', 'TOP10', 'TOP30', 'TOP50', 'TOP100'];
    sheet(optionList(k === 'stage' ? '申请阶段' : k === 'country' ? '国家' : '院校排名', opts, projState[k], 'exProjPick'));
    SLX.tmp._pk = k;
  };
  SLX.exProjPick = function (v) { const k = SLX.tmp._pk || 'stage'; projState[k] = v; SLX.exCloseSheet(); SLX.render(); };

  function projRowHTML(p, i) {
    return `<div class="ex-projrow" onclick="SLX.go('student/project/${'p' + (i + 1)}')">
      <span class="ex-schoolchip">${icon('school', 16)}${esc(p.school)}</span>
      <div class="ex-proj-name">${esc(p.name)}</div>
      <div class="ex-proj-en">${esc(p.en)}</div>
      <div class="ex-tags-row">${p.tags.map((t, j) => `<span class="ex-tag ${j === 0 ? 'ex-tag-dark' : 'ex-tag-y'}">${esc(t)}</span>`).join('')}</div>
      <div class="ex-proj-meta"><span>学制：${esc(p.duration)}</span><span>学费：${esc(p.fee)}</span></div>
    </div>`;
  }

  SLX.views['student/projects'] = function () {
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">招生项目</div><div class="ex-navright"></div></div>
      <div class="ex-college-search">${searchBar('院校中文名/英文名/英文缩写', 'ex-pj-q', '', "SLX.toast('搜索演示')")}</div>
      <div class="ex-pad">${promoCardsHTML()}</div>
      <div class="ex-fbar">
        <button class="ex-fb" onclick="SLX.exProjFilter('stage')"><span>${projState.stage}</span><i class="ex-caret"></i></button>
        <button class="ex-fb" onclick="SLX.exProjFilter('country')"><span>${projState.country}</span><i class="ex-caret"></i></button>
        <button class="ex-fb" onclick="SLX.exProjFilter('rank')"><span>${projState.rank}</span><i class="ex-caret"></i></button>
      </div>
      <div class="ex-projlist">${PROJ_EX.map(projRowHTML).join('')}</div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };

  function csQRSheet() {
    sheet(`
      <div class="ex-cs">
        <div class="ex-cs-top">
          <img src="${img('ex-cs-girl')}" alt="客服">
          <div class="ex-cs-slogan">添加客服<br>获取专属<br>留学计划</div>
        </div>
        <img class="ex-cs-qr" src="${img('ex-cs-qr')}" alt="客服二维码">
        <div class="ex-cs-tip">扫码添加客服二维码</div>
        <div class="ex-sheet-actions">
          <button class="ex-btn-white" onclick="SLX.exCloseSheet()">返回</button>
          <button class="ex-btn-yellow" onclick="SLX.toast('二维码已开始下载（演示）')">下载二维码</button>
        </div>
      </div>`);
  }
  SLX.exCS = csQRSheet;

  SLX.views['student/project/:id'] = function (params) {
    const idx = Math.max(0, parseInt(String(params.id).replace(/^p/, ''), 10) - 1);
    const p = PROJ_EX[idx] || PROJ_EX[0];
    const u = uid('u6');
    return `
    <div class="ex-page ex-pj-detail">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle"></div><div class="ex-navright"></div></div>
      <div class="ex-pj-head">
        <div class="grow">
          <div class="ex-pj-title">${esc(p.name)}</div>
          <div class="ex-pj-en">${esc(p.en)}</div>
        </div>
        <button class="ex-cs-sticker" onclick="SLX.exCS()">
          <img src="${img('ex-cs-girl')}" alt="">
          <span>添加客服<br>获取留学计划</span>
        </button>
      </div>
      <div class="ex-pad">
        <div class="ex-infocard">
          <div class="ex-card-h">相关专业</div>
          <div class="ex-tags-row">${p.tags.map((t, j) => `<span class="ex-tag ${j === 0 ? 'ex-tag-dark' : 'ex-tag-y'}">${esc(t)}</span>`).join('')}</div>
        </div>
        <div class="ex-infocard">
          <div class="ex-card-h">基本信息</div>
          ${kvRows([['录取率：', p.rate], ['申请截止时间：', p.deadline], ['申请学期：', p.term]])}
        </div>
        <div class="ex-infocard">
          <div class="ex-card-h">专业简介</div>
          <p class="ex-p">${esc(p.desc)}</p>
        </div>
        <div class="ex-infocard">
          <div class="ex-card-h">留学费用</div>
          ${kvRows([['总花费：', p.total], ['申请费：', p.appfee]])}
        </div>
      </div>
      <div class="ex-bottom-space"></div>
      <div class="ex-bottombar single">
        <button class="ex-bb-main grow" onclick="SLX.exCS()">添加客服 · 获取留学计划</button>
      </div>
    </div>`;
  };

  /* ==================== 9. 资深名师 ==================== */

  const TEACHER_LIST = [
    { id: 't1', name: '刘亦菲', city: '上海', badge: '大神', tags: ['英美院校百科全书', '百强名校申请专家'], countries: '本国本科硕士/英国本科硕士/中国香港', biz: '一站式留学规划/专业选择/澳大利亚...' },
    { id: 't2', name: '刘亦菲', city: '上海', badge: '大神', tags: ['英美院校百科全书', '百强名校申请专家'], countries: '本国本科硕士/英国本科硕士/中国香港', biz: '一站式留学规划/专业选择/澳大利亚...' },
    { id: 't3', name: '刘亦菲', city: '上海', badge: '大神', tags: ['英美院校百科全书', '百强名校申请专家'], countries: '本国本科硕士/英国本科硕士/中国香港', biz: '一站式留学规划/专业选择/澳大利亚...' },
    { id: 't4', name: '刘亦菲', city: '上海', badge: '大神', tags: ['英美院校百科全书', '百强名校申请专家'], countries: '本国本科硕士/英国本科硕士/中国香港', biz: '一站式留学规划/专业选择/澳大利亚...' }
  ];
  const teacherState = { stage: '阶段', country: '国家', biz: '擅长业务' };
  SLX.exTeacherFilter = function (k) {
    const opts = k === 'stage' ? ['阶段', '本科', '硕士', '艺术'] : k === 'country' ? ['国家', '美国', '英国', '澳大利亚', '中国香港'] : ['擅长业务', '一站式规划', '专业选择', '文书指导', '面试辅导'];
    sheet(optionList(k === 'stage' ? '擅长阶段' : k === 'country' ? '国家' : '擅长业务', opts, teacherState[k], 'exTeacherPick'));
    SLX.tmp._tk = k;
  };
  SLX.exTeacherPick = function (v) { const k = SLX.tmp._tk || 'stage'; teacherState[k] = v; SLX.exCloseSheet(); SLX.render(); };

  SLX.views['student/teachers'] = function () {
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">资深名师</div><div class="ex-navright"></div></div>
      <div class="ex-college-search">${searchBar('院校中文名/英文名/英文缩写', 'ex-t-q', '', "SLX.toast('搜索演示')")}</div>
      <div class="ex-fbar">
        <button class="ex-fb" onclick="SLX.exTeacherFilter('stage')"><span>${teacherState.stage}</span><i class="ex-caret"></i></button>
        <button class="ex-fb" onclick="SLX.exTeacherFilter('country')"><span>${teacherState.country}</span><i class="ex-caret"></i></button>
        <button class="ex-fb" onclick="SLX.exTeacherFilter('biz')"><span>${teacherState.biz}</span><i class="ex-caret"></i></button>
      </div>
      <div class="ex-tlist">
        ${TEACHER_LIST.map((t) => `
        <div class="ex-trow" onclick="SLX.go('student/teacher/${t.id}')">
          <img class="ex-tportrait" src="${img('quiz-teacher')}" alt="">
          <div class="ex-tmain">
            <div class="ex-tname-row"><b>${esc(t.name)}</b><span class="ex-tcity">${icon('pin', 14)}${esc(t.city)}</span></div>
            <div class="ex-tags-row">
              <span class="ex-tag ex-tag-red">${esc(t.badge)}</span>
              ${t.tags.map((x) => `<span class="ex-tag ex-tag-outline">${esc(x)}</span>`).join('')}
            </div>
            <div class="ex-tline">擅长国家：${esc(t.countries)}</div>
            <div class="ex-tline">擅长业务：${esc(t.biz)}</div>
          </div>
        </div>`).join('')}
      </div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };

  /* 名师主页 */
  SLX.views['student/teacher/:id'] = function (params) {
    const t = D.teachers.find((x) => x.id === params.id) || D.teachers[0];
    const booked = state.booked.indexOf(t.id) >= 0;
    return `
    <div class="ex-page ex-teacher-detail">
      <div class="ex-thero">
        <img class="ex-thero-mascot" src="${img('xiaoshan-yellow')}" alt="">
        <div class="ex-thero-nav">
          <button class="ex-hnav" onclick="SLX.back()">${icon('back', 24)}</button>
          <button class="ex-hnav" onclick="SLX.toast('更多操作')">${icon('more', 22)}</button>
        </div>
      </div>
      <div class="ex-tcard">
        <img class="ex-tavatar" src="${img('ex-teacher-avatar')}" alt="">
        <button class="ex-follow-y" onclick="SLX.exFollow(this)">+关注</button>
        <div class="ex-tname">张小花</div>
        <div class="ex-tverify">${iconFill('shield', 16)} 闪留学实名认证老师</div>
        <div class="ex-tfans"><span>关注 <b>0</b></span><span>粉丝 <b>1.0w</b></span></div>
        <div class="ex-divider"></div>
        <div class="ex-tags-row">
          <span class="ex-tag ex-tag-red">大神</span>
          <span class="ex-tag ex-tag-outline">英美院校百科全书</span>
          <span class="ex-tag ex-tag-outline">百强名校申请专家</span>
        </div>
        <div class="ex-tline">擅长阶段：本科/艺术/硕士/美国/英国</div>
        <div class="ex-tline">擅长业务：一站式留学规划/专业选择/澳大利亚...</div>
        <div class="ex-t-bookrow">
          <div class="ex-book-ic">${icon('message', 26)}<i>?</i></div>
          <button onclick="SLX.go('student/booking/${t.id}')">预约咨询</button>
        </div>
      </div>
      <div class="ex-offer-card">
        <div class="ex-card-h between"><span>offer墙(8)</span><button class="ex-more" onclick="SLX.toast('更多 offer')">更多 ${icon('right', 15)}</button></div>
        <div class="ex-offer-grid">
          ${[0, 1, 2].map((i) => `
          <div class="ex-offer-item">
            <span class="ex-offer-count">${i === 1 ? 2 : 1}</span>
            ${logoHTML(uid('u6'), 0, 'sm')}
            <b>范德堡大学</b>
          </div>`).join('')}
        </div>
      </div>
      <div class="ex-sec-h ex-dynamic-h">动态</div>
      <div class="ex-dynamic">
        <img src="${img('ex-offer-grad1')}" alt="">
        <img src="${img('ex-offer-grad2')}" alt="">
      </div>
      <div class="ex-bottom-space"></div>
      <div class="ex-bottombar orange">
        <button class="ex-bb-orange" onclick="SLX.go('student/booking/${t.id}')">
          <b>${booked ? '再次预约' : '立即预约'}</b><span>C****1已进行预约</span>
        </button>
      </div>
    </div>`;
  };

  /* 名师基本资料（新增路由） */
  SLX.views['student/teacher-info/:id'] = function (params) {
    const t = D.teachers.find((x) => x.id === params.id) || D.teachers[0];
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">基本资料</div><div class="ex-navright"></div></div>
      <div class="ex-info-head">
        <img src="${img('ex-teacher-avatar')}" alt="">
        <div class="ex-info-name">张小花</div>
        <div class="ex-tags-row center">
          <span class="ex-tag ex-tag-red">大神</span>
          <span class="ex-tag ex-tag-outline">英美院校百科全书</span>
          <span class="ex-tag ex-tag-outline">百强名校申请专家</span>
        </div>
      </div>
      <div class="ex-pad">
        <div class="ex-infocard">
          <div class="ex-card-h">基本信息</div>
          ${kvRows([['真实姓名', '张小花'], ['教育经历', '新加坡管理大学/国际商务'], ['所在城市', '中国上海']])}
        </div>
        <div class="ex-infocard">
          <div class="ex-card-h">从业信息</div>
          ${kvRows([['从业时间', '15年'], ['教师职称', '闪留学资深专家'], ['擅长业务', '一站式规划/国家对比/专业选择/选定学校/转学/学分转化/面试指导']])}
        </div>
        <div class="ex-infocard">
          <div class="ex-card-h">个人介绍</div>
          <p class="ex-p">${esc(t.intro || '资深留学规划师，擅长英美及亚洲名校申请，帮助众多学生拿到理想 offer。')}</p>
        </div>
      </div>
      <div class="ex-bottom-space"></div>
      <div class="ex-bottombar single"><button class="ex-bb-orange grow" onclick="SLX.go('student/booking/${t.id}')"><b>立即预约</b><span>C****1已进行预约</span></button></div>
    </div>`;
  };

  /* ==================== 10. 预约填写 ==================== */

  const booking = { identity: '家长', school: '孔子国际学校', grade: '高二', lang: '暂无', acad: '暂无', score: '80', countries: ['美国', '英国'], degree: '本科', schools: ['范德堡大学', '哈佛大学'], major: '美术', budget: '10万人民币/年' };

  function bookingRow(label, value, key, opts) {
    return `<div class="ex-brow" ${key ? `onclick="SLX.exBookingPick('${key}')"` : ''}>
      <span class="ex-blabel">${label}${opts && opts.req ? '<i>*</i>' : ''}</span>
      <span class="ex-bvalue ${opts && opts.placeholder ? 'ph' : ''}">${esc(value)}</span>
      ${key ? `<i class="ex-bchev">${icon('right', 18)}</i>` : ''}
    </div>`;
  }

  SLX.exBookingIdentity = function (v, el) {
    booking.identity = v;
    document.querySelectorAll('[data-idn]').forEach((b) => b.classList.toggle('on', b.getAttribute('data-idn') === v));
  };

  const COUNTRY_ALL = ['美国', '英国', '加拿大', '澳大利亚', '日本', '韩国', '新加坡', '中国香港', '德国', '瑞士', '法国', '瑞典', '荷兰', '马来西亚', '俄罗斯', '其他国家'];
  const SCHOOL_ALL = D.universities.map((u) => u.name);

  function pickerPage(title, selected, all, multi, saveFn, searchable) {
    return `
    <div class="ex-page ex-picker">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">${title}</div><div class="ex-navright"></div></div>
      ${searchable ? `<div class="ex-college-search">${searchBar('搜索院校', 'ex-pick-q', '', "SLX.exPickerSearch(this.value)")}</div>` : ''}
      <div class="ex-picker-selected">
        <div class="ex-picker-count">已选(${selected.length}/${multi ? (title === '目标国家' ? 6 : 3) : 1})</div>
        <div class="ex-picker-chips">
          ${selected.map((s, i) => `<span class="ex-sel-chip">${esc(s)}<button onclick="SLX.exPickerRemove('${saveFn}',${i})">${icon('close', 14)}</button></span>`).join('')}
        </div>
      </div>
      <div class="ex-picker-title">${title === '意向院校' ? '所有院校' : title}</div>
      <div class="ex-picker-list" id="ex-picker-list">
        ${all.map((x) => pickerItem(x, selected, title === '意向院校')).join('')}
      </div>
      <div class="ex-bottom-space"></div>
      <div class="ex-bottombar single"><button class="ex-btn-yellow grow" onclick="SLX.exPickerSave('${saveFn}')">保存</button></div>
    </div>`;
  }
  function pickerItem(x, selected, isSchool) {
    const on = selected.indexOf(x) >= 0;
    if (isSchool) {
      const u = D.universities.find((q) => q.name === x);
      return `<div class="ex-pick-school" onclick="SLX.exPickerToggle(this,'${esc(x)}')">
        ${logoHTML(u, 0, 'sm')}
        <div><b>${esc(x)}</b><span>${u ? esc(u.en) : ''}</span></div>
        <i class="ex-pick-check ${on ? 'on' : ''}">${on ? iconFill('check', 18) : ''}</i>
      </div>`;
    }
    return `<button class="ex-pick-chip ${on ? 'on' : ''}" onclick="SLX.exPickerToggle(this,'${esc(x)}')">${esc(x)}</button>`;
  }

  SLX.exPickerState = { title: '目标国家', selected: booking.countries.slice(), all: COUNTRY_ALL, multi: true, saveFn: 'countries' };
  SLX.exPickerToggle = function (el, val) {
    const st = SLX.exPickerState;
    const i = st.selected.indexOf(val);
    if (st.multi) { if (i >= 0) st.selected.splice(i, 1); else st.selected.push(val); }
    else { st.selected = [val]; }
    if (el) {
      if (el.classList.contains('ex-pick-school')) {
        el.classList.toggle('on', i < 0);
        const ck = el.querySelector('.ex-pick-check');
        if (ck) ck.innerHTML = i < 0 ? iconFill('check', 18) : '';
      } else el.classList.toggle('on', i < 0);
    }
    const cnt = document.querySelector('.ex-picker-count');
    if (cnt) cnt.textContent = `已选(${st.selected.length}/${st.title === '目标国家' ? 6 : 3})`;
    const chips = document.querySelector('.ex-picker-chips');
    if (chips) chips.innerHTML = st.selected.map((s, idx) => `<span class="ex-sel-chip">${esc(s)}<button onclick="SLX.exPickerRemove('${st.saveFn}',${idx})">${icon('close', 14)}</button></span>`).join('');
  };
  SLX.exPickerRemove = function (fn, idx) {
    SLX.exPickerState.selected.splice(idx, 1);
    SLX.render();
  };
  SLX.exPickerSearch = function (v) {
    const list = document.getElementById('ex-picker-list');
    if (!list) return;
    const st = SLX.exPickerState;
    list.innerHTML = st.all.filter((x) => x.indexOf(v || '') >= 0).map((x) => pickerItem(x, st.selected, st.title === '意向院校')).join('');
  };

  SLX.views['student/booking/:id'] = function (params) {
    const t = D.teachers.find((x) => x.id === params.id) || D.teachers[0];
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">个人信息</div><div class="ex-navright"></div></div>
      <div class="ex-formgroup">
        <div class="ex-brow identity">
          <span class="ex-blabel">您的身份<i>*</i></span>
          <div class="ex-seg">
            <button data-idn="学生" class="${booking.identity === '学生' ? 'on' : ''}" onclick="SLX.exBookingIdentity('学生',this)">学生</button>
            <button data-idn="家长" class="${booking.identity === '家长' ? 'on' : ''}" onclick="SLX.exBookingIdentity('家长',this)">家长</button>
          </div>
        </div>
        ${bookingRow('在读学校', booking.school, '')}
        ${bookingRow('在读年级', booking.grade, 'grade', { req: true })}
      </div>
      <div class="ex-formgroup">
        ${bookingRow('语言成绩', booking.lang, '', { req: true })}
        ${bookingRow('学术成绩', booking.acad, '', { req: true })}
        ${bookingRow('在校成绩', booking.score, '', { req: true })}
      </div>
      <div class="ex-formgroup">
        ${bookingRow('目标国家', booking.countries.join('/'), 'countries', { req: true })}
        ${bookingRow('申请学位', booking.degree, 'degree', { req: true })}
        ${bookingRow('意向院校', booking.schools.length ? booking.schools.join('、') : '请选择意向院校', 'schools', { placeholder: !booking.schools.length })}
        ${bookingRow('申请专业', booking.major, '', { req: true })}
        ${bookingRow('留学预算', booking.budget, '', { req: true })}
      </div>
      <div class="ex-bottom-space"></div>
      <div class="ex-bottombar single">
        <button class="ex-btn-yellow grow" id="ex-booking-submit" onclick="SLX.exBookingSubmit('${t.id}')">提交</button>
      </div>
    </div>`;
  };

  /* 选择页通过独立路由进入，保证返回正确 */
  SLX.views['student/booking-picker/:id'] = function (params) {
    if (!SLX.exPickerState || !SLX.exPickerState.all || !SLX.exPickerState.all.length) {
      SLX.exPickerState = { title: '目标国家', selected: booking.countries.slice(), all: COUNTRY_ALL, multi: true, saveFn: 'countries' };
    }
    const st = SLX.exPickerState;
    return pickerPage(st.title, st.selected, st.all, st.multi, st.saveFn, st.title === '意向院校');
  };
  /* 重写进入选择：跳转独立路由（避免同 hash 不刷新） */
  SLX.exBookingPick = function (key) {
    if (key === 'countries') {
      SLX.exPickerState = { title: '目标国家', selected: booking.countries.slice(), all: COUNTRY_ALL, multi: true, saveFn: 'countries', _picker: true };
      SLX.go('student/booking-picker/' + 't1');
    } else if (key === 'schools') {
      SLX.exPickerState = { title: '意向院校', selected: booking.schools.slice(), all: SCHOOL_ALL, multi: true, saveFn: 'schools', _picker: true };
      SLX.go('student/booking-picker/' + 't1');
    } else if (key === 'degree') {
      SLX.exPickerState = { title: '申请学位', selected: [booking.degree], all: ['本科', '硕士', '博士'], multi: false, saveFn: 'degree', _picker: true };
      SLX.go('student/booking-picker/' + 't1');
    } else if (key === 'grade') {
      SLX.exPickerState = { title: '在读年级', selected: [booking.grade], all: ['高一', '高二', '高三', '大一', '大二', '大三', '大四'], multi: false, saveFn: 'grade', _picker: true };
      SLX.go('student/booking-picker/' + 't1');
    } else {
      toast('该选项演示中');
    }
  };
  /* 选择页保存后回到表单路由 */
  SLX.exPickerSave = function (fn) {
    booking[fn] = fn === 'countries' || fn === 'schools' ? SLX.exPickerState.selected : (SLX.exPickerState.selected[0] || booking[fn]);
    SLX.exPickerState._picker = false;
    SLX.go('student/booking/t1');
    toast('已保存');
  };

  SLX.exBookingSubmit = function (id) {
    if (!booking.countries.length) return toast('请选择目标国家');
    const btn = document.getElementById('ex-booking-submit');
    if (btn) { btn.classList.add('disabled'); btn.textContent = '提交中…'; }
    if (state.booked.indexOf(id) < 0) state.booked.push(id);
    save();
    setTimeout(() => { toast('预约提交成功，顾问将在 24 小时内联系你'); go('student/teacher/' + id); }, 600);
  };

  /* ==================== 11. 科研讲座 ==================== */

  const LEC_TITLE = 'ABROAD-新闻研究-论环保对世界经济政治的影响...';

  SLX.views['student/lectures'] = function () {
    return `
    <div class="ex-page">
      <div class="ex-navbar"><button class="ex-navback" onclick="SLX.back()">${icon('back', 24)}</button><div class="ex-navtitle">科研讲座</div><div class="ex-navright"></div></div>
      <div class="ex-lec-grid">
        ${D.lectures.map((l, i) => `
        <a class="ex-lec-card" href="#/student/lecture/${l.id}">
          <div class="ex-lec-cover"><img src="${img('home-lecture')}" alt=""><span class="ex-lec-dur">40:13</span></div>
          <div class="ex-lec-title">${esc(LEC_TITLE)}</div>
        </a>`).join('')}
      </div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };

  SLX.views['student/lecture/:id'] = function (params) {
    const l = D.lectures.find((x) => x.id === params.id) || D.lectures[0];
    const u = uid(l.uid) || uid('u6');
    return `
    <div class="ex-page ex-lec-detail">
      <div class="ex-lec-video">
        <img src="${img('home-lecture')}" alt="">
        <div class="ex-lec-play">${icon('play', 40)}</div>
        <div class="ex-lec-nav">
          <button class="ex-hnav" onclick="SLX.back()">${icon('back', 24)}</button>
          <div><button class="ex-hnav" onclick="SLX.exFav('${l.id}',this)">${icon('heart', 22)}</button>
          <button class="ex-hnav" onclick="SLX.toast('分享链接已复制')">${icon('share', 22)}</button></div>
        </div>
      </div>
      <div class="ex-pad">
        <h1 class="ex-lec-h1">${esc(LEC_TITLE)}</h1>
        <div class="ex-lec-meta"><span>${icon('eye', 16)} 2016人看过</span><span>2020-04-10</span></div>
        <p class="ex-p">视觉传达设计（Visual Communication Design）是指依据特定的设计目的，对信息进行分析、归纳并通过文字、图形、色彩、造型等基本视觉元素进行设计创作，以视觉媒介为载体，将信息高效、准确、美观地传达给受众。</p>

        <div class="ex-sec-h">相关院校</div>
        <div class="ex-rel-school" onclick="SLX.go('student/university/${u.id}')">
          ${logoHTML(u, 0, 'md')}
          <div class="grow"><b>${esc(u.name)}</b><span>${esc(u.en)}</span></div>
          ${icon('right', 20)}
        </div>

        <div class="ex-sec-h">相关老师</div>
        <div class="ex-rel-teacher">
          <span class="ex-bolt">${iconFill('graph', 22)}</span>
          <div class="grow"><b>张晓华</b><span>擅长业务：留学一站式规划/国家对比/专业选择</span></div>
        </div>

        <div class="ex-sec-h">其他推荐</div>
        <div class="ex-lec-grid">
          ${[0, 1, 2, 3].map(() => `
          <a class="ex-lec-card" href="#/student/lectures">
            <div class="ex-lec-cover"><img src="${img('home-lecture')}" alt=""><span class="ex-lec-dur">40:13</span></div>
            <div class="ex-lec-title">${esc(LEC_TITLE)}</div>
          </a>`).join('')}
        </div>
      </div>
      <div class="ex-bottom-space"></div>
    </div>`;
  };

})();
