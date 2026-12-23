/* 闪留学 H5 · 探索视图：院校库 / 排名 / 专业 / 案例 / 招生项目 / 名师 / 预约 / 讲座
 * 纯原生 JS 字符串模板；数据全部来自 window.SLX_DATA；事件挂在 SLX 上供内联调用。 */
(function () {
  const D = window.SLX_DATA;
  const { icon, iconFill, esc, nav, go, toast, uid, mid, state, save, isFav, isChoice, uniCover } = SLX;

  SLX.tmp = SLX.tmp || {};

  /* ================= 通用小工具 ================= */

  function fmtNum(n) { return String(n == null ? 0 : n).replace(/\B(?=(\d{3})+(?!\d))/g, ','); }

  /* 数据色（teacher/major 等）归一到 design token，避免裸色值；u.color 渐变按契约允许直接使用 */
  const COLOR_MAP = {
    '#FFF202': 'var(--yellow)',
    '#2EC2C8': 'var(--teal)',
    '#8946EA': 'var(--purple)',
    '#FF682C': 'var(--orange)',
    '#1A1A1A': 'var(--dark)'
  };
  const FALLBACK_COLORS = ['var(--yellow)', 'var(--teal)', 'var(--purple)', 'var(--orange)'];
  function dataColor(c, i) { return COLOR_MAP[String(c || '').toUpperCase()] || FALLBACK_COLORS[i % FALLBACK_COLORS.length]; }
  function avatarTextColor(bg) { return bg === 'var(--yellow)' ? 'var(--black)' : 'var(--on-dark)'; }

  function emptyHTML(title, desc, btn) {
    return `<div class="empty">
      <img src="https://media.doubao.com/space/api/box/stream/download/all_by_mount_point/KTEebLBPzoieOuxFgS7ckMxin0b" alt="小闪">
      <b>${esc(title)}</b>
      <p>${esc(desc)}</p>
      ${btn || ''}
    </div>`;
  }

  function infoRow(label, value, opts) {
    opts = opts || {};
    return `<div class="cell">
      <span class="f13 t2" style="width:76px;flex:none">${esc(label)}</span>
      <span class="f13 grow ${opts.bold ? 'bold' : ''}" style="${opts.color ? 'color:' + opts.color : ''}">${value}</span>
    </div>`;
  }

  /* 收藏心形（院校卡 / 详情导航共用） */
  function favBtnHTML(id, size) {
    const on = isFav(id);
    return `<button class="nav-iconbtn" style="color:${on ? 'var(--red)' : 'var(--t2)'}" aria-label="收藏"
      onclick="event.stopPropagation();SLX.exploreFav('${id}',this)">${on ? iconFill('heart', size || 20) : icon('heart', size || 20)}</button>`;
  }
  SLX.exploreFav = function (id, btn) {
    const idx = state.favorites.indexOf(id);
    if (idx >= 0) state.favorites.splice(idx, 1); else state.favorites.push(id);
    save();
    const on = isFav(id);
    if (btn) {
      btn.style.color = on ? 'var(--red)' : 'var(--t2)';
      btn.innerHTML = on ? iconFill('heart', 20) : icon('heart', 20);
    }
    toast(on ? '已收藏' : '已取消收藏');
  };

  /* 加入选校 CTA（详情页底部） */
  function choiceCTAHTML(id) {
    const on = isChoice(id);
    return `<button class="btn grow ${on ? 'btn-dark' : 'btn-primary'}" onclick="SLX.exploreChoice('${id}',this)">
      ${on ? icon('check', 18) : icon('plus', 18)}<span>${on ? '已加入选校' : '加入选校'}</span>
    </button>`;
  }
  SLX.exploreChoice = function (id, btn) {
    const idx = state.choices.indexOf(id);
    if (idx >= 0) state.choices.splice(idx, 1); else state.choices.push(id);
    save();
    const on = isChoice(id);
    if (btn) {
      btn.className = 'btn grow ' + (on ? 'btn-dark' : 'btn-primary');
      btn.innerHTML = (on ? icon('check', 18) : icon('plus', 18)) + '<span>' + (on ? '已加入选校' : '加入选校') + '</span>';
    }
    toast(on ? '已加入我的选校' : '已移出选校');
  };

  /* 底部弹层（独立容器，避免与壳/其他视图冲突） */
  SLX.exploreOpenSheet = function (html) {
    let c = document.getElementById('explore-sheet');
    if (!c) { c = document.createElement('div'); c.id = 'explore-sheet'; document.body.appendChild(c); }
    c.innerHTML = `<div class="mask" onclick="if(event.target===this)SLX.exploreCloseSheet()"><div class="sheet">${html}</div></div>`;
  };
  SLX.exploreCloseSheet = function () {
    const c = document.getElementById('explore-sheet');
    if (c) c.innerHTML = '';
  };

  /* ================= 1. 院校库 ================= */

  const collegeState = {
    q: '',
    country: '全部',
    tag: '全部',
    f: { degree: '全部', country: '全部', ranking: '全部', fee: '全部' }
  };

  function matchCollege(u) {
    const q = collegeState.q.trim().toLowerCase();
    if (q) {
      const hay = [u.name, u.en, u.country, u.city, (u.tags || []).join(' ')].join(' ').toLowerCase();
      if (hay.indexOf(q) < 0) return false;
    }
    if (collegeState.country !== '全部' && u.country !== collegeState.country) return false;
    if (collegeState.tag !== '全部' && (u.tags || []).indexOf(collegeState.tag) < 0) return false;
    const f = collegeState.f;
    if (f.country !== '全部' && u.country !== f.country) return false;
    if (f.ranking !== '全部') {
      const max = f.ranking === 'QS Top 10' ? 10 : f.ranking === 'QS Top 30' ? 30 : 50;
      if (u.qs > max) return false;
    }
    /* 学位 / 学费：mock 院校无结构化学位与人民币学费字段，筛选组仅保留选择态，不做数值过滤（见交付说明） */
    return true;
  }

  function collegeCardHTML(u) {
    return `<div class="uni-card" onclick="SLX.go('student/university/${u.id}')">
      ${uniCover(u)}
      <div class="grow" style="min-width:0">
        <div class="row between gap8">
          <b class="f15 ellipsis grow">${esc(u.name)}</b>
          ${favBtnHTML(u.id, 18)}
        </div>
        <div class="f11 t3 ellipsis mt4">${esc(u.en)} · ${esc(u.city)}</div>
        <div class="row wrap gap6 mt8">
          <span class="tag tag-y">QS ${u.qs}</span>
          <span class="tag">${esc(u.country)}</span>
          <span class="tag tag-g">录取率 ${esc(u.rate)}</span>
        </div>
        <div class="row wrap gap6 mt8">
          ${(u.tags || []).slice(0, 3).map((t) => `<span class="tag tag-t">${esc(t)}</span>`).join('')}
        </div>
      </div>
    </div>`;
  }

  function collegeListHTML() {
    const list = D.universities.filter(matchCollege);
    if (!list.length) {
      return emptyHTML('没有找到匹配的院校', '试试更换关键词、国家或筛选条件',
        `<button class="btn btn-ghost btn-sm" onclick="SLX.exploreResetAll()">重置全部条件</button>`);
    }
    return `<div class="f12 t3" style="margin:2px 2px 8px">共 ${list.length} 所院校</div>` +
      list.map(collegeCardHTML).join('');
  }

  SLX.exploreRenderCollegeList = function () {
    const el = document.getElementById('college-list');
    if (el) el.innerHTML = collegeListHTML();
  };

  SLX.exploreSearch = function (v) {
    collegeState.q = v || '';
    SLX.exploreRenderCollegeList();
  };

  SLX.exploreChip = function (kind, val, el) {
    collegeState[kind] = val;
    if (el && el.parentElement) {
      el.parentElement.querySelectorAll('.chip').forEach((c) => c.classList.toggle('on', c.getAttribute('data-v') === val));
    }
    SLX.exploreRenderCollegeList();
  };

  function filterGroupHTML(key, title, options) {
    return `<div class="mb16">
      <div class="f13 bold" style="margin-bottom:8px">${esc(title)}</div>
      <div class="row wrap gap8">
        ${options.map((o) => `<button type="button" class="chip ${collegeState.f[key] === o ? 'on' : ''}" data-v="${esc(o)}"
          onclick="SLX.exploreFilterPick('${key}','${esc(o)}',this)">${esc(o)}</button>`).join('')}
      </div>
    </div>`;
  }

  function filterSheetHTML() {
    const f = D.filters;
    return `<div class="sheet-title">筛选院校</div>
      ${filterGroupHTML('degree', '学位', f.degree)}
      ${filterGroupHTML('country', '国家 / 地区', f.country)}
      ${filterGroupHTML('ranking', '排名区间', f.ranking)}
      ${filterGroupHTML('fee', '年学费（人民币）', f.fee)}
      <div class="row gap10 mt16">
        <button class="btn btn-ghost grow" onclick="SLX.exploreFilterReset()">重置</button>
        <button class="btn btn-primary grow" onclick="SLX.exploreFilterApply()">确认</button>
      </div>`;
  }

  SLX.exploreOpenFilter = function () { SLX.exploreOpenSheet(filterSheetHTML()); };

  SLX.exploreFilterPick = function (key, val, el) {
    collegeState.f[key] = val;
    if (el && el.parentElement) {
      el.parentElement.querySelectorAll('.chip').forEach((c) => c.classList.toggle('on', c.getAttribute('data-v') === val));
    }
  };

  SLX.exploreFilterReset = function () {
    collegeState.f = { degree: '全部', country: '全部', ranking: '全部', fee: '全部' };
    SLX.exploreOpenSheet(filterSheetHTML());
  };

  SLX.exploreFilterApply = function () {
    SLX.exploreCloseSheet();
    /* 同步顶部国家 chip */
    const country = collegeState.f.country;
    collegeState.country = country;
    const row = document.getElementById('college-countries');
    if (row) row.querySelectorAll('.chip').forEach((c) => c.classList.toggle('on', c.getAttribute('data-v') === country));
    SLX.exploreRenderCollegeList();
    const active = Object.keys(collegeState.f).filter((k) => collegeState.f[k] !== '全部');
    toast(active.length ? '筛选条件已应用' : '已显示全部院校');
  };

  SLX.exploreResetAll = function () {
    collegeState.q = '';
    collegeState.country = '全部';
    collegeState.tag = '全部';
    collegeState.f = { degree: '全部', country: '全部', ranking: '全部', fee: '全部' };
    const input = document.getElementById('college-q');
    if (input) input.value = '';
    ['college-countries', 'college-tags'].forEach((id) => {
      const row = document.getElementById(id);
      if (row) row.querySelectorAll('.chip').forEach((c) => c.classList.toggle('on', c.getAttribute('data-v') === '全部'));
    });
    SLX.exploreRenderCollegeList();
    toast('已重置筛选条件');
  };

  SLX.views['student/college'] = function () {
    if (SLX.tmp.collegeQ) { collegeState.q = SLX.tmp.collegeQ; SLX.tmp.collegeQ = ''; }
    const q = collegeState.q;
    return `
    <div class="page no-tab">
      <div style="background:var(--yellow);padding:12px 16px 14px;border-bottom:2px solid #000">
        <div class="row between">
          <div style="font-size:22px;font-weight:900;letter-spacing:-.5px">院校库</div>
          <button class="btn btn-sm btn-ghost" onclick="SLX.exploreOpenFilter()">${icon('filter', 14)}筛选</button>
        </div>
        <div class="search mt10">
          ${icon('search', 18)}
          <input id="college-q" value="${esc(q)}" placeholder="搜索校名 / 英文名 / 国家" oninput="SLX.exploreSearch(this.value)">
        </div>
      </div>
      <div class="chip-scroll" id="college-countries" style="padding-top:10px">
        ${D.countries.map((c) => `<button type="button" class="chip ${collegeState.country === c ? 'on' : ''}" data-v="${esc(c)}"
          onclick="SLX.exploreChip('country','${esc(c)}',this)">${esc(c)}</button>`).join('')}
      </div>
      <div class="chip-scroll" id="college-tags" style="padding-top:0">
        ${D.tags.map((t) => `<button type="button" class="chip ${collegeState.tag === t ? 'on' : ''}" data-v="${esc(t)}"
          onclick="SLX.exploreChip('tag','${esc(t)}',this)">${esc(t)}</button>`).join('')}
      </div>
      <div class="page-pad" style="padding-top:10px;padding-bottom:24px">
        <div id="college-list">${collegeListHTML()}</div>
      </div>
    </div>`;
  };

  /* ================= 2. 院校详情 ================= */

  SLX.views['student/university/:id'] = function (params) {
    const u = uid(params.id);
    if (!u) {
      return `<div class="page no-tab">${nav('院校详情')}${emptyHTML('院校不存在或已下架', '返回院校库看看其他学校',
        `<button class="btn btn-primary btn-sm" onclick="SLX.go('student/college')">去院校库</button>`)}</div>`;
    }
    const majors = (u.majors || []).map((id) => mid(id)).filter(Boolean);
    return `
    <div class="page no-tab" style="display:flex;flex-direction:column;min-height:100vh">
      ${nav(u.name, { right: favBtnHTML(u.id, 20) })}
      <div class="grow">
        <div class="page-pad" style="padding-top:14px">
          <div class="card card-strong" style="padding:0;overflow:hidden">
            <div style="background:${u.color};padding:22px 18px;color:var(--on-dark)">
              <div class="f12" style="opacity:.85">QS 2026 排名 #${u.qs} · ${esc(u.country)}${u.city ? ' · ' + esc(u.city) : ''}</div>
              <div style="font-size:22px;font-weight:900;letter-spacing:-.3px;margin-top:6px">${esc(u.name)}</div>
              <div class="f13" style="opacity:.85;margin-top:2px">${esc(u.en)}</div>
              <div class="row gap8 mt12">
                <span class="tag" style="background:rgba(255,255,255,.18);color:#fff;border:1px solid rgba(255,255,255,.35)">${esc(u.type)}</span>
                <span class="tag" style="background:rgba(255,255,255,.18);color:#fff;border:1px solid rgba(255,255,255,.35)">建校 ${esc(u.founded)}</span>
              </div>
            </div>
            <div class="row" style="padding:14px 12px">
              <div class="stat"><b>${fmtNum(u.stats.applied)}</b><span>申请数</span></div>
              <div class="stat"><b>${fmtNum(u.stats.offers)}</b><span>Offer 数</span></div>
              <div class="stat"><b style="color:var(--orange)">${esc(u.stats.rate)}</b><span>录取率</span></div>
            </div>
          </div>

          <div class="card mt12">
            <div class="section-title f15">院校介绍</div>
            <p class="f13 t2" style="line-height:1.75;margin:8px 0 0">${esc(u.intro)}</p>
            <div class="row wrap gap6 mt12">
              ${(u.tags || []).map((t) => `<span class="tag tag-y">${esc(t)}</span>`).join('')}
            </div>
          </div>

          <div class="card mt12">
            <div class="section-title f15">优势专业</div>
            ${majors.length ? majors.map((m) => `
              <div class="cell" onclick="SLX.go('student/major/${m.id}')" style="cursor:pointer">
                <span class="cell-ic">${icon('book', 18)}</span>
                <div class="grow">
                  <div class="f14 semi">${esc(m.name)}</div>
                  <div class="f11 t3 ellipsis">${esc(m.en)} · ${esc(m.field)}</div>
                </div>
                ${icon('right', 16)}
              </div>`).join('') : '<div class="f12 t3" style="padding:8px 0">暂无专业信息</div>'}
          </div>

          <div class="card mt12">
            <div class="section-title f15">申请信息</div>
            ${infoRow('参考学费', esc(u.tuition))}
            ${infoRow('截止时间', esc(u.deadline))}
            ${infoRow('录取率', esc(u.rate))}
            ${infoRow('在校人数', esc(u.students))}
          </div>

          <div style="height:16px"></div>
        </div>
      </div>
      <div class="sticky-cta">
        ${choiceCTAHTML(u.id)}
        <button class="btn btn-ghost" style="flex:none;padding:0 16px" onclick="SLX.go('student/teachers')">
          ${icon('users', 18)}<span>预约名师</span>
        </button>
      </div>
    </div>`;
  };

  /* ================= 3. 排名大全 ================= */

  const rankState = { src: 'qs' };

  function rankRowsHTML() {
    const list = D.rankings.qs2026 || [];
    if (!list.length) return emptyHTML('暂无排名数据', '请稍后再来查看');
    return `<div class="card" style="padding:4px 14px">
      ${list.map((r) => {
        const u = uid(r.uid);
        if (!u) return '';
        const top = r.rank <= 3;
        return `<div class="rankrow" onclick="SLX.go('student/university/${u.id}')">
          <div class="rankno ${top ? 'top' : ''}">${top ? `<em>${r.rank}</em>` : r.rank}</div>
          <div style="width:42px;height:42px;border-radius:10px;background:${u.color};color:var(--on-dark);display:grid;place-items:center;font-weight:900;font-size:17px;flex:none">${esc(u.name.slice(0, 1))}</div>
          <div class="grow" style="min-width:0">
            <div class="f14 bold ellipsis">${esc(u.name)}</div>
            <div class="f11 t3 ellipsis">${esc(u.en)} · ${esc(u.country)}</div>
          </div>
          <div style="text-align:right;flex:none">
            <div class="f14 bold">${esc(r.score)}</div>
            <div class="f11 t3">综合得分</div>
          </div>
        </div>`;
      }).join('')}
    </div>`;
  }

  SLX.exploreRankTab = function (src, el) {
    rankState.src = src;
    if (el && el.parentElement) {
      el.parentElement.querySelectorAll('.chip').forEach((c) => c.classList.toggle('on', c.getAttribute('data-v') === src));
    }
    const body = document.getElementById('rank-body');
    if (body) {
      body.innerHTML = src === 'qs' ? rankRowsHTML() : emptyHTML('该榜单正在接入中', '演示版本暂仅提供 QS 2026 世界大学排名',
        `<button class="btn btn-primary btn-sm" onclick="SLX.exploreRankTab('qs',document.querySelector('[data-v=qs]'))">查看 QS 2026</button>`);
    }
  };

  SLX.views['student/rankings'] = function () {
    const tabs = [['qs', 'QS 2026'], ['the', 'THE 2026'], ['usnews', 'US News 2026']];
    return `
    <div class="page no-tab">
      ${nav('排名大全')}
      <div class="page-pad" style="padding-top:14px">
        <div class="chip-scroll" style="padding:0 0 10px;margin:0 -16px">
          ${tabs.map(([k, label]) => `<button type="button" class="chip ${rankState.src === k ? 'on' : ''}" data-v="${k}"
            onclick="SLX.exploreRankTab('${k}',this)">${label}</button>`).join('')}
        </div>
        <div class="card" style="background:var(--yellow-soft)">
          <div class="row gap8">
            <span class="cell-ic" style="background:var(--yellow)">${icon('trophy', 18)}</span>
            <div class="grow">
              <div class="f14 bold">QS 2026 世界大学排名</div>
              <div class="f12 t2 mt4">基于学术声誉、雇主声誉、师生比、引用等指标综合评定</div>
            </div>
          </div>
        </div>
        <div id="rank-body" class="mt12">${rankState.src === 'qs' ? rankRowsHTML() : ''}</div>
        <p class="f11 t3" style="line-height:1.7;margin:14px 4px 0">说明：当前为产品演示 Mock 数据，仅展示部分院校；完整排名与最新指标请以 QS 官方发布为准。</p>
      </div>
    </div>`;
  };

  /* ================= 4. 专业详情 ================= */

  SLX.views['student/major/:id'] = function (params) {
    const m = mid(params.id);
    if (!m) {
      return `<div class="page no-tab">${nav('专业详情')}${emptyHTML('专业不存在', '返回专业库看看其他方向')}</div>`;
    }
    const schools = (m.schools || []).map((id) => uid(id)).filter(Boolean);
    const cases = (m.cases || []).map((id) => D.cases.find((c) => c.id === id)).filter(Boolean);
    return `
    <div class="page no-tab">
      ${nav(m.name)}
      <div class="page-pad" style="padding-top:14px;padding-bottom:24px">
        <div class="card card-strong">
          <div class="row gap10">
            <div style="width:48px;height:48px;border-radius:12px;background:${dataColor(m.color, 0)};color:${avatarTextColor(dataColor(m.color, 0))};display:grid;place-items:center;font-weight:900;font-size:20px;flex:none">${esc(m.name.slice(0, 1))}</div>
            <div class="grow">
              <div class="f16 bold">${esc(m.name)}</div>
              <div class="f12 t3 mt4">${esc(m.en)} · ${esc(m.field)}</div>
            </div>
            <span class="tag tag-o">热度 ${esc(m.hot)}</span>
          </div>
          <p class="f13 t2" style="line-height:1.75;margin:12px 0 0">${esc(m.intro)}</p>
        </div>

        <div class="section" style="padding:18px 0 0">
          <div class="section-head"><div class="section-title">相关院校</div></div>
          <div class="card" style="padding:4px 14px">
            ${schools.length ? schools.map((u) => `
              <div class="cell" onclick="SLX.go('student/university/${u.id}')" style="cursor:pointer">
                ${uniCover(u, 'sm')}
                <div class="grow" style="min-width:0">
                  <div class="f14 semi ellipsis">${esc(u.name)}</div>
                  <div class="f11 t3 ellipsis">${esc(u.country)} · QS ${u.qs}</div>
                </div>
                ${icon('right', 16)}
              </div>`).join('') : '<div class="f12 t3" style="padding:10px 0">暂无关联院校</div>'}
          </div>
        </div>

        <div class="section" style="padding:18px 0 0">
          <div class="section-head"><div class="section-title">成功案例</div></div>
          ${cases.length ? cases.map((c) => `
            <div class="card" style="margin-bottom:10px" onclick="SLX.go('student/case/${c.id}')">
              <div class="row between gap8">
                <b class="f14 grow ellipsis">${esc(c.name)}</b>
                <span class="tag tag-y">${esc(c.year)}</span>
              </div>
              <div class="f12 t2 mt6">${esc(c.school)}</div>
              <div class="row wrap gap6 mt8">
                <span class="tag">GPA ${esc(c.gpa)}</span>
                <span class="tag">${esc(c.lang)}</span>
              </div>
              <div class="f13 bold mt8" style="color:var(--orange)">${esc(c.offer)}</div>
            </div>`).join('') : emptyHTML('暂无相关案例', '其他专业方向的案例正在整理中')}
        </div>
      </div>
    </div>`;
  };

  /* ================= 5. 全球案例列表 ================= */

  const caseState = { country: '全部', year: '全部' };

  function caseCountries() {
    const set = {};
    D.cases.forEach((c) => { const u = uid(c.uid); if (u) set[u.country] = true; });
    return ['全部'].concat(Object.keys(set));
  }
  function caseYears() {
    const set = {};
    D.cases.forEach((c) => { set[String(c.year).slice(0, 4)] = true; });
    return ['全部'].concat(Object.keys(set).sort().reverse());
  }

  function caseCardHTML(c) {
    return `<div class="card" style="margin-bottom:10px" onclick="SLX.go('student/case/${c.id}')">
      <div class="row between gap8">
        <b class="f15 grow clamp2">${esc(c.name)}</b>
        <span class="tag tag-y" style="flex:none">${esc(c.year)}</span>
      </div>
      <div class="f12 t2 mt6">${esc(c.school)}</div>
      <div class="row wrap gap6 mt8">
        <span class="tag">GPA ${esc(c.gpa)}</span>
        <span class="tag">${esc(c.lang)}</span>
        <span class="tag tag-g">成功录取</span>
      </div>
      <div class="row gap6 mt10">
        ${icon('school', 16)}
        <span class="f13 bold grow ellipsis" style="color:var(--orange)">${esc(c.offer)}</span>
        ${icon('right', 16)}
      </div>
    </div>`;
  }

  function caseListHTML() {
    const list = D.cases.filter((c) => {
      const u = uid(c.uid);
      if (caseState.country !== '全部' && (!u || u.country !== caseState.country)) return false;
      if (caseState.year !== '全部' && String(c.year).slice(0, 4) !== caseState.year) return false;
      return true;
    });
    if (!list.length) return emptyHTML('暂无符合条件的案例', '换个国家或年份试试');
    return list.map(caseCardHTML).join('');
  }

  SLX.exploreCaseChip = function (kind, val, el) {
    caseState[kind] = val;
    if (el && el.parentElement) {
      el.parentElement.querySelectorAll('.chip').forEach((c) => c.classList.toggle('on', c.getAttribute('data-v') === val));
    }
    const body = document.getElementById('case-list');
    if (body) body.innerHTML = caseListHTML();
  };

  SLX.views['student/cases'] = function () {
    const countries = caseCountries();
    const years = caseYears();
    return `
    <div class="page no-tab">
      ${nav('全球案例')}
      <div class="chip-scroll" style="padding-top:10px">
        ${countries.map((c) => `<button type="button" class="chip ${caseState.country === c ? 'on' : ''}" data-v="${esc(c)}"
          onclick="SLX.exploreCaseChip('country','${esc(c)}',this)">${esc(c)}</button>`).join('')}
      </div>
      <div class="chip-scroll" style="padding-top:0">
        ${years.map((y) => `<button type="button" class="chip ${caseState.year === y ? 'on' : ''}" data-v="${esc(y)}"
          onclick="SLX.exploreCaseChip('year','${esc(y)}',this)">${esc(y)}届</button>`).join('')}
      </div>
      <div class="page-pad" style="padding-top:10px;padding-bottom:24px">
        <div id="case-list">${caseListHTML()}</div>
      </div>
    </div>`;
  };

  /* ================= 6. 案例详情 ================= */

  SLX.views['student/case/:id'] = function (params) {
    const c = D.cases.find((x) => x.id === params.id);
    if (!c) return `<div class="page no-tab">${nav('案例详情')}${emptyHTML('案例不存在', '返回全球案例列表')}</div>`;
    const u = uid(c.uid);
    return `
    <div class="page no-tab">
      ${nav('案例详情')}
      <div class="page-pad" style="padding-top:14px;padding-bottom:24px">
        <div class="card card-strong" style="background:var(--yellow-soft)">
          <div class="row gap8 mb8"><span class="tag tag-y">${esc(c.year)}</span><span class="tag tag-g">成功录取</span></div>
          <div class="f16 bold" style="line-height:1.5">${esc(c.name)}</div>
          <div class="f13 t2 mt8">${esc(c.school)}</div>
          <div class="row gap6 mt10">
            ${icon('school', 16)}<b class="f14" style="color:var(--orange)">${esc(c.offer)}</b>
          </div>
        </div>

        <div class="card mt12">
          <div class="section-title f15">背景与成绩</div>
          <div class="mt8">
            ${infoRow('本科背景', esc(c.school))}
            ${infoRow('GPA', esc(c.gpa))}
            ${infoRow('语言成绩', esc(c.lang))}
            ${infoRow('录取院校', esc(c.offer))}
            ${infoRow('申请年份', esc(c.year))}
          </div>
        </div>

        <div class="card mt12">
          <div class="section-title f15">案例故事</div>
          <p class="f13 t2" style="line-height:1.8;margin:8px 0 0">${esc(c.desc)}</p>
        </div>

        ${u ? `
        <div class="section" style="padding:18px 0 0">
          <div class="section-head"><div class="section-title">录取院校</div></div>
          <div class="uni-card" onclick="SLX.go('student/university/${u.id}')" style="margin-bottom:0">
            ${uniCover(u)}
            <div class="grow">
              <b class="f15 ellipsis">${esc(u.name)}</b>
              <div class="f11 t3 ellipsis mt4">${esc(u.en)} · ${esc(u.country)}</div>
              <div class="row gap6 mt8"><span class="tag tag-y">QS ${u.qs}</span><span class="tag tag-g">录取率 ${esc(u.rate)}</span></div>
            </div>
            ${icon('right', 18)}
          </div>
        </div>` : ''}
      </div>
    </div>`;
  };

  /* ================= 7. 招生项目列表 ================= */

  SLX.views['student/projects'] = function () {
    return `
    <div class="page no-tab">
      ${nav('招生项目')}
      <div class="page-pad" style="padding-top:14px;padding-bottom:24px">
        ${D.projects.map((p) => `
          <div class="card" style="margin-bottom:10px" onclick="SLX.go('student/project/${p.id}')">
            <div class="row between gap8">
              <b class="f15 grow clamp2">${esc(p.name)}</b>
              <span class="tag tag-b" style="flex:none">${esc(p.type)}</span>
            </div>
            <div class="f12 t2 mt6">${esc(p.school)}</div>
            <div class="row wrap gap8 mt8 f12 t2">
              <span class="row gap4">${icon('calendar', 14)}截止 ${esc(p.deadline)}</span>
              <span class="row gap4">${icon('clock', 14)}${esc(p.duration)}</span>
            </div>
            <div class="row between mt10">
              <b class="f16" style="color:var(--orange)">${esc(p.price)}</b>
              <span class="tag tag-o">${esc(p.seats)}</span>
            </div>
          </div>`).join('')}
        <p class="f11 t3" style="text-align:center;margin:14px 0 0">项目名额与费用以院校官方及顾问最新通知为准</p>
      </div>
    </div>`;
  };

  /* ================= 8. 招生项目详情 ================= */

  SLX.views['student/project/:id'] = function (params) {
    const p = D.projects.find((x) => x.id === params.id);
    if (!p) return `<div class="page no-tab">${nav('项目详情')}${emptyHTML('项目不存在或已截止', '返回招生项目列表')}</div>`;
    const u = uid(p.uid);
    return `
    <div class="page no-tab" style="display:flex;flex-direction:column;min-height:100vh">
      ${nav('项目详情')}
      <div class="grow">
        <div class="page-pad" style="padding-top:14px">
          <div class="card card-strong" style="padding:0;overflow:hidden">
            <div style="background:${u ? u.color : 'var(--dark)'};padding:22px 18px;color:var(--on-dark)">
              <span class="tag" style="background:rgba(255,255,255,.18);color:#fff;border:1px solid rgba(255,255,255,.35)">${esc(p.type)}</span>
              <div class="f16 bold mt10" style="line-height:1.5">${esc(p.name)}</div>
              <div class="f13" style="opacity:.85;margin-top:4px">${esc(p.school)}</div>
            </div>
            <div class="row" style="padding:14px 12px">
              <div class="stat"><b style="font-size:16px;color:var(--orange)">${esc(p.price)}</b><span>项目费用</span></div>
              <div class="stat"><b style="font-size:16px">${esc(p.duration)}</b><span>项目时长</span></div>
              <div class="stat"><b style="font-size:16px">${esc(p.seats)}</b><span>剩余名额</span></div>
            </div>
          </div>

          <div class="card mt12">
            <div class="section-title f15">项目介绍</div>
            <p class="f13 t2" style="line-height:1.8;margin:8px 0 0">${esc(p.desc)}</p>
          </div>

          <div class="card mt12">
            <div class="section-title f15">申请信息</div>
            ${infoRow('申请截止', esc(p.deadline))}
            ${infoRow('项目时长', esc(p.duration))}
            ${infoRow('剩余名额', esc(p.seats))}
            ${infoRow('项目费用', esc(p.price), { bold: true, color: 'var(--orange)' })}
          </div>

          ${u ? `
          <div class="section" style="padding:18px 0 0">
            <div class="section-head"><div class="section-title">主办院校</div></div>
            <div class="uni-card" style="margin-bottom:0" onclick="SLX.go('student/university/${u.id}')">
              ${uniCover(u)}
              <div class="grow">
                <b class="f15 ellipsis">${esc(u.name)}</b>
                <div class="f11 t3 ellipsis mt4">${esc(u.en)} · ${esc(u.country)}</div>
                <div class="row gap6 mt8"><span class="tag tag-y">QS ${u.qs}</span><span class="tag">${esc(u.type)}</span></div>
              </div>
              ${icon('right', 18)}
            </div>
          </div>` : ''}
          <div style="height:16px"></div>
        </div>
      </div>
      <div class="sticky-cta">
        <button class="btn btn-primary btn-block" onclick="SLX.toast('咨询请求已提交，顾问将在 24 小时内联系你')">
          ${icon('booking', 18)}立即咨询
        </button>
      </div>
    </div>`;
  };

  /* ================= 9. 资深名师列表 ================= */

  SLX.views['student/teachers'] = function () {
    return `
    <div class="page no-tab">
      ${nav('资深名师')}
      <div class="page-pad" style="padding-top:14px;padding-bottom:24px">
        <div class="card" style="background:var(--yellow-soft);margin-bottom:12px">
          <div class="f13 semi">海量名校前招生官与资深规划师，平均从业 8 年以上</div>
        </div>
        ${D.teachers.map((t, i) => {
          const bg = dataColor(t.color, i);
          return `<div class="card" style="margin-bottom:10px" onclick="SLX.go('student/teacher/${t.id}')">
            <div class="row gap12">
              <div class="avatar lg" style="background:${bg};color:${avatarTextColor(bg)}">${esc(t.name.slice(0, 1))}</div>
              <div class="grow" style="min-width:0">
                <div class="row gap8">
                  <b class="f16">${esc(t.name)}</b>
                  <span class="tag tag-y">认证名师</span>
                </div>
                <div class="f12 t2 ellipsis mt4">${esc(t.title)}</div>
                <div class="row gap10 mt6 f11 t3">
                  <span>从业 ${esc(t.years)}</span>
                  <span>好评 ${esc(t.rate)}</span>
                  <span>服务 ${esc(t.served)}</span>
                  <span class="row gap4" style="color:var(--orange)">${icon('star', 13)}${esc(t.rating)}</span>
                </div>
              </div>
              ${icon('right', 18)}
            </div>
            <div class="row wrap gap6 mt10">
              ${t.tags.map((tag) => `<span class="tag tag-t">${esc(tag)}</span>`).join('')}
            </div>
          </div>`;
        }).join('')}
      </div>
    </div>`;
  };

  /* ================= 10. 名师主页 ================= */

  const teacherSlot = {};

  SLX.explorePickTeacherSlot = function (id, val, el) {
    teacherSlot[id] = val;
    if (el && el.parentElement) {
      el.parentElement.querySelectorAll('.chip').forEach((c) => c.classList.toggle('on', c.getAttribute('data-v') === val));
    }
  };

  SLX.exploreGoBooking = function (id) {
    const slot = teacherSlot[id] || (SLX.tmp.bookingSlot || '');
    if (!slot) { toast('请先选择一个可预约时段'); return; }
    SLX.tmp.bookingSlot = slot;
    SLX.go('student/booking/' + id);
  };

  SLX.views['student/teacher/:id'] = function (params) {
    const t = D.teachers.find((x) => x.id === params.id);
    if (!t) return `<div class="page no-tab">${nav('名师主页')}${emptyHTML('名师信息不存在', '返回名师列表')}</div>`;
    const idx = D.teachers.indexOf(t);
    const bg = dataColor(t.color, idx);
    const booked = state.booked.indexOf(t.id) >= 0;
    return `
    <div class="page no-tab" style="display:flex;flex-direction:column;min-height:100vh">
      ${nav('名师主页')}
      <div class="grow">
        <div class="page-pad" style="padding-top:14px">
          <div class="card card-strong">
            <div class="row gap12">
              <div class="avatar lg" style="width:60px;height:60px;font-size:22px;background:${bg};color:${avatarTextColor(bg)}">${esc(t.name.slice(0, 1))}</div>
              <div class="grow">
                <div class="row gap8">
                  <b style="font-size:18px">${esc(t.name)}</b>
                  <span class="tag tag-y">实名认证</span>
                </div>
                <div class="f12 t2 mt4">${esc(t.title)}</div>
                <div class="f11 t3 mt4">${esc(t.school)}</div>
              </div>
            </div>
            <div class="row mt12" style="text-align:center">
              <div class="stat"><b>${esc(t.years)}</b><span>从业年限</span></div>
              <div class="stat"><b>${esc(t.rate)}</b><span>好评率</span></div>
              <div class="stat"><b>${esc(t.served)}</b><span>服务人数</span></div>
              <div class="stat"><b style="color:var(--orange)">${esc(t.rating)}</b><span>综合评分</span></div>
            </div>
            <div class="row wrap gap6 mt12">
              ${t.tags.map((tag) => `<span class="tag tag-t">${esc(tag)}</span>`).join('')}
            </div>
          </div>

          <div class="card mt12">
            <div class="section-title f15">个人介绍</div>
            <p class="f13 t2" style="line-height:1.8;margin:8px 0 0">${esc(t.intro)}</p>
          </div>

          <div class="card mt12">
            <div class="section-title f15">可预约时段</div>
            <div class="row wrap gap8 mt10">
              ${(t.slots || []).map((s) => `<button type="button" class="chip ${teacherSlot[t.id] === s ? 'on' : ''}" data-v="${esc(s)}"
                onclick="SLX.explorePickTeacherSlot('${t.id}','${esc(s)}',this)">${esc(s)}</button>`).join('')}
            </div>
            <div class="f11 t3 mt10">预约后顾问将在 24 小时内确认，咨询时长约 60 分钟</div>
          </div>
          <div style="height:16px"></div>
        </div>
      </div>
      <div class="sticky-cta">
        <button class="btn btn-primary btn-block" onclick="SLX.exploreGoBooking('${t.id}')">
          ${icon('booking', 18)}${booked ? '已提交预约 · 再次预约' : '预约 1 对 1 咨询'}
        </button>
      </div>
    </div>`;
  };

  /* ================= 11. 预约咨询表单 ================= */

  const bookingForm = { countries: [], schools: [], slot: '' };

  SLX.exploreBookingMulti = function (key, val, el) {
    const arr = bookingForm[key];
    const i = arr.indexOf(val);
    if (i >= 0) arr.splice(i, 1); else arr.push(val);
    if (el) el.classList.toggle('on', i < 0);
  };

  SLX.exploreBookingSlot = function (val, el) {
    bookingForm.slot = val;
    if (el && el.parentElement) {
      el.parentElement.querySelectorAll('.chip').forEach((c) => c.classList.toggle('on', c.getAttribute('data-v') === val));
    }
  };

  function shakeField(id) {
    const f = document.getElementById(id);
    if (f) { f.classList.remove('shake'); void f.offsetWidth; f.classList.add('shake'); }
  }

  SLX.exploreBookingSubmit = function (id) {
    const nameEl = document.getElementById('b-name');
    const phoneEl = document.getElementById('b-phone');
    const majorEl = document.getElementById('b-major');
    const descEl = document.getElementById('b-desc');
    const name = (nameEl && nameEl.value || '').trim();
    const phone = (phoneEl && phoneEl.value || '').replace(/\s/g, '');
    const major = (majorEl && majorEl.value || '').trim();

    if (!name) { toast('请填写您的姓名'); shakeField('f-name'); return; }
    if (!/^1\d{10}$/.test(phone)) { toast('请填写正确的 11 位手机号'); shakeField('f-phone'); return; }
    if (!bookingForm.countries.length) { toast('请选择意向国家 / 地区'); shakeField('f-countries'); return; }
    if (!bookingForm.slot) { toast('请选择可预约时段'); shakeField('f-slots'); return; }

    const btn = document.getElementById('booking-submit');
    if (btn) { btn.classList.add('btn-disabled'); btn.innerHTML = '提交中…'; }

    if (state.booked.indexOf(id) < 0) state.booked.push(id);
    save();
    SLX.tmp.bookingSlot = bookingForm.slot;

    setTimeout(function () {
      toast('预约提交成功，顾问将在 24 小时内联系你');
      go('student/home');
    }, 500);
  };

  SLX.views['student/booking/:id'] = function (params) {
    const t = D.teachers.find((x) => x.id === params.id);
    const me = D.me || {};

    /* 进入页面时初始化：意向国家按 me.target 预选，时段沿名师页选择 */
    bookingForm.countries = String(me.target || '').split(/[·/、,]/).map((s) => s.trim()).filter((s) => D.countries.indexOf(s) >= 0);
    bookingForm.schools = [];
    bookingForm.slot = SLX.tmp.bookingSlot || '';

    const countryOpts = D.countries.filter((c) => c !== '全部');
    const schoolOpts = D.universities.map((u) => u.name);
    const slots = (t && t.slots) || ['今天 18:00', '明天 10:00', '明天 15:30'];

    return `
    <div class="page no-tab" style="display:flex;flex-direction:column;min-height:100vh">
      ${nav('预约咨询')}
      <div class="grow">
        <div class="page-pad" style="padding-top:14px">
          ${t ? `
          <div class="card row gap12">
            <div class="avatar" style="background:${dataColor(t.color, D.teachers.indexOf(t))};color:${avatarTextColor(dataColor(t.color, D.teachers.indexOf(t)))}">${esc(t.name.slice(0, 1))}</div>
            <div class="grow">
              <div class="f15 bold">${esc(t.name)} · 1 对 1 咨询</div>
              <div class="f12 t2 mt4">${esc(t.title)} · 约 60 分钟</div>
            </div>
            <span class="tag tag-y">${esc(bookingForm.slot || '待选时段')}</span>
          </div>` : ''}

          <div class="card mt12">
            <div class="field" id="f-name">
              <div class="field-label">姓名 <i>*</i></div>
              <input id="b-name" class="input" maxlength="20" placeholder="请输入您的姓名" value="${esc(me.name || '')}">
            </div>
            <div class="field" id="f-phone">
              <div class="field-label">手机号 <i>*</i></div>
              <input id="b-phone" class="input" type="tel" inputmode="numeric" maxlength="11" placeholder="请输入 11 位手机号" value="${esc(me.phone || '13800001234')}">
            </div>
            <div class="field" id="f-countries">
              <div class="field-label">意向国家 / 地区 <i>*</i><span class="f11 t3" style="font-weight:400">（可多选）</span></div>
              <div class="row wrap gap8">
                ${countryOpts.map((c) => `<button type="button" class="chip ${bookingForm.countries.indexOf(c) >= 0 ? 'on' : ''}" data-v="${esc(c)}"
                  onclick="SLX.exploreBookingMulti('countries','${esc(c)}',this)">${esc(c)}</button>`).join('')}
              </div>
            </div>
            <div class="field">
              <div class="field-label">意向院校 <span class="f11 t3" style="font-weight:400">（可多选，选填）</span></div>
              <div class="row wrap gap8">
                ${schoolOpts.map((s) => `<button type="button" class="chip ${bookingForm.schools.indexOf(s) >= 0 ? 'on' : ''}" data-v="${esc(s)}"
                  onclick="SLX.exploreBookingMulti('schools','${esc(s)}',this)">${esc(s)}</button>`).join('')}
              </div>
            </div>
            <div class="field">
              <div class="field-label">目标专业</div>
              <input id="b-major" class="input" placeholder="如：计算机科学 / 金融学" value="${esc(me.major || '')}">
            </div>
            <div class="field">
              <div class="field-label">问题描述</div>
              <textarea id="b-desc" class="textarea" rows="4" maxlength="500" placeholder="可以简单描述你的背景、目标院校或想咨询的问题…"></textarea>
            </div>
            <div class="field" id="f-slots">
              <div class="field-label">可预约时段 <i>*</i></div>
              <div class="row wrap gap8">
                ${slots.map((s) => `<button type="button" class="chip ${bookingForm.slot === s ? 'on' : ''}" data-v="${esc(s)}"
                  onclick="SLX.exploreBookingSlot('${esc(s)}',this)">${esc(s)}</button>`).join('')}
              </div>
            </div>
          </div>
          <div class="f11 t3" style="line-height:1.7;margin:4px 4px 0">提交即表示同意顾问在 24 小时内通过电话或微信与你联系；演示环境不会真实发送信息。</div>
          <div style="height:16px"></div>
        </div>
      </div>
      <div class="sticky-cta">
        <button id="booking-submit" class="btn btn-primary btn-block" onclick="SLX.exploreBookingSubmit('${params.id}')">
          ${icon('send', 18)}提交预约
        </button>
      </div>
    </div>`;
  };

  /* ================= 12. 科研讲座列表 ================= */

  SLX.views['student/lectures'] = function () {
    return `
    <div class="page no-tab">
      ${nav('科研讲座')}
      <div class="page-pad" style="padding-top:14px;padding-bottom:24px">
        <div class="card" style="background:var(--dark);color:var(--on-dark);margin-bottom:12px">
          <div class="row gap10">
            <span class="cell-ic dark" style="background:var(--yellow);color:#000">${icon('play', 18)}</span>
            <div class="grow">
              <div class="f14 bold">名校申请 · 科研入门系列讲座</div>
              <div class="f12" style="color:#bbb;margin-top:2px">直播可互动，回放可随时观看</div>
            </div>
          </div>
        </div>
        ${D.lectures.map((l) => `
          <div class="card" style="margin-bottom:10px" onclick="SLX.go('student/lecture/${l.id}')">
            <div class="row between gap8">
              <b class="f15 grow clamp2">${esc(l.name)}</b>
              <span class="tag ${l.tag === '直播' ? 'tag-o' : 'tag-t'}" style="flex:none">${esc(l.tag)}</span>
            </div>
            <div class="f12 t2 mt8 row gap8" style="flex-wrap:wrap">
              <span class="row gap4">${icon('users', 14)}${esc(l.speaker)}</span>
              <span class="row gap4">${icon('clock', 14)}${esc(l.time)}</span>
              <span class="row gap4">${icon('eye', 14)}${esc(l.viewers)} 人观看</span>
            </div>
          </div>`).join('')}
      </div>
    </div>`;
  };

  /* ================= 13. 讲座详情 ================= */

  SLX.views['student/lecture/:id'] = function (params) {
    const l = D.lectures.find((x) => x.id === params.id);
    if (!l) return `<div class="page no-tab">${nav('讲座详情')}${emptyHTML('讲座不存在', '返回讲座列表')}</div>`;
    return `
    <div class="page no-tab" style="display:flex;flex-direction:column;min-height:100vh">
      ${nav('讲座详情')}
      <div class="grow">
        <div class="page-pad" style="padding-top:14px">
          <div class="card card-strong" style="padding:0;overflow:hidden">
            <div style="background:var(--dark);padding:44px 18px;color:var(--on-dark);text-align:center">
              <span style="display:inline-grid;place-items:center;width:56px;height:56px;border-radius:50%;background:var(--yellow);color:#000;margin-bottom:10px">${icon('play', 26)}</span>
              <div class="f16 bold" style="line-height:1.5">${esc(l.name)}</div>
              <div class="f12" style="color:#bbb;margin-top:8px">${esc(l.tag)} · ${esc(l.time)}</div>
            </div>
            <div class="row" style="padding:14px 12px">
              <div class="stat"><b>${esc(l.speaker)}</b><span>主讲老师</span></div>
              <div class="stat"><b>${esc(l.viewers)}</b><span>累计观看</span></div>
              <div class="stat"><b>${esc(l.tag)}</b><span>讲座形式</span></div>
            </div>
          </div>

          <div class="card mt12">
            <div class="section-title f15">讲座简介</div>
            <p class="f13 t2" style="line-height:1.8;margin:8px 0 0">
              本场讲座由 ${esc(l.speaker)} 老师主讲，围绕「${esc(l.name)}」展开，结合近年申请案例与招生偏好，
              讲解申请节奏、背景提升与材料准备的关键动作，讲座结束后设有答疑环节。
            </p>
          </div>
          <div style="height:16px"></div>
        </div>
      </div>
      <div class="sticky-cta">
        <button class="btn btn-primary btn-block" onclick="SLX.toast('${l.tag === '直播' ? '报名成功，开播前将提醒你' : '正在为你打开回放（演示）'}')">
          ${icon('booking', 18)}${l.tag === '直播' ? '立即报名' : '观看回放'}
        </button>
      </div>
    </div>`;
  };
})();
