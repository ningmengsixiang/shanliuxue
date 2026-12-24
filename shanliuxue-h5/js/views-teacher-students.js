/* 闪留学 H5 · 老师端「我的学生」纯前端 Mock（DT-GAP-01）
 * 覆盖 teacher/students；新增 teacher/appt/:id（预约详情）。
 * 唯一数据源：SLX.state.tcAppts（首访用 a1–a7 深拷贝种子初始化，变更即 save）。
 * 安全：动态文本只走 SLX.esc()；内联事件仅传数字下标 / 固定字面量 key，不拼用户文本。
 */
(function () {
  'use strict';
  const SLX = window.SLX;
  const { esc, icon, img, go, render, toast, save, state } = SLX;

  SLX.tmp = SLX.tmp || {};

  /* ================= 种子数据（规格表一，字段严格一致） ================= */
  function seedAppts() {
    return [
      {
        id: 'a1', name: '林小满', av: '满', identity: '学生', school: '浙江大学', grade: '大三',
        lang: '雅思 7.0', acad: '均分 88', gpa: '3.8 / 4.0',
        countries: ['美国', '英国', '新加坡'], degree: '硕士',
        schools: ['范德堡大学', '宾夕法尼亚大学'], major: '计算机科学',
        budget: '30 万人民币/年', expect: '2027 年秋季入学',
        note: '想了解美英新联申的计算机方向选校，以及科研背景怎么补。',
        submittedAt: '2026-12-24 09:12', status: 'pending',
        respondedAt: '', completedAt: '', rejectReason: '', remainH: 21
      },
      {
        id: 'a2', name: '周子墨', av: '墨', identity: '学生', school: '南京大学', grade: '大四',
        lang: '托福 105', acad: '均分 85', gpa: '3.6 / 4.0',
        countries: ['美国'], degree: '硕士',
        schools: ['哥伦比亚大学', '康奈尔大学'], major: '数据科学',
        budget: '35 万人民币/年', expect: '2027 年秋季入学',
        note: '文书初稿已经写好，想请老师帮忙看下 PS 的逻辑主线。',
        submittedAt: '2026-12-24 08:05', status: 'pending',
        respondedAt: '', completedAt: '', rejectReason: '', remainH: 20
      },
      {
        id: 'a3', name: '许清欢', av: '欢', identity: '家长', school: '苏州外国语学校', grade: '高二',
        lang: '雅思 6.5', acad: '均分 90', gpa: '3.9 / 4.0',
        countries: ['英国', '中国香港'], degree: '本科',
        schools: ['伦敦大学学院', '香港大学'], major: '教育学',
        budget: '25 万人民币/年', expect: '2028 年秋季入学',
        note: '孩子目前高二，想提前规划英港联申，A-Level 选课怎么搭配？',
        submittedAt: '2026-12-23 22:40', status: 'pending',
        respondedAt: '', completedAt: '', rejectReason: '', remainH: 10
      },
      {
        id: 'a4', name: '顾晨', av: '晨', identity: '学生', school: '中山大学', grade: '大三',
        lang: '雅思 7.5', acad: '均分 89', gpa: '3.8 / 4.0',
        countries: ['新加坡', '中国香港'], degree: '硕士',
        schools: ['新加坡国立大学', '香港科技大学'], major: '金融工程',
        budget: '28 万人民币/年', expect: '2027 年秋季入学',
        note: '已拿到面试通知，想请老师模拟一次面试。',
        submittedAt: '2026-12-22 14:20', status: 'accepted',
        respondedAt: '2026-12-22 15:02', completedAt: '', rejectReason: '', remainH: null
      },
      {
        id: 'a5', name: '陈一诺', av: '诺', identity: '学生', school: '上海财经大学', grade: '大四',
        lang: '雅思 7.0', acad: '均分 87', gpa: '3.7 / 4.0',
        countries: ['英国', '澳大利亚'], degree: '硕士',
        schools: ['帝国理工学院', '墨尔本大学'], major: '商业分析',
        budget: '32 万人民币/年', expect: '2027 年秋季入学',
        note: '想对比英澳两条线的就业与签证政策。',
        submittedAt: '2026-12-21 10:15', status: 'accepted',
        respondedAt: '2026-12-21 11:00', completedAt: '', rejectReason: '', remainH: null
      },
      {
        id: 'a6', name: '王梓涵', av: '涵', identity: '学生', school: '武汉大学', grade: '大四',
        lang: '托福 108', acad: '均分 86', gpa: '3.7 / 4.0',
        countries: ['美国', '加拿大'], degree: '硕士',
        schools: ['多伦多大学', '密歇根大学安娜堡分校'], major: '机械工程',
        budget: '30 万人民币/年', expect: '2027 年秋季入学',
        note: '全套选校清单确认，感谢老师！',
        submittedAt: '2026-12-18 16:30', status: 'completed',
        respondedAt: '2026-12-19 09:10', completedAt: '2026-12-20 17:45', rejectReason: '', remainH: null
      },
      {
        id: 'a7', name: '赵思远', av: '远', identity: '学生', school: '四川大学', grade: '大三',
        lang: '雅思 6.0', acad: '均分 78', gpa: '3.1 / 4.0',
        countries: ['澳大利亚'], degree: '硕士',
        schools: ['悉尼大学'], major: '市场营销',
        budget: '20 万人民币/年', expect: '2027 年春季入学',
        note: '成绩一般，想了解一下澳洲八大的申请要求。',
        submittedAt: '2026-12-17 11:20', status: 'rejected',
        respondedAt: '2026-12-17 18:05', completedAt: '',
        rejectReason: '当前咨询方向为美英新高端申请，澳洲方向建议先联系专项顾问',
        remainH: null
      }
    ];
  }

  /* 首访初始化（深拷贝，避免外部引用污染） */
  if (!Array.isArray(state.tcAppts) || !state.tcAppts.length) {
    state.tcAppts = seedAppts();
    save();
  }
  if (!SLX.tmp.tcStuTab) SLX.tmp.tcStuTab = 'pending';
  if (typeof SLX.tmp.tcStuQ !== 'string') SLX.tmp.tcStuQ = '';

  function appts() { return state.tcAppts || []; }
  function byId(id) { return appts().filter(function (a) { return a.id === id; })[0] || null; }
  /* 内联事件只传数字下标（数组顺序稳定），直接调用时也兼容 id 字符串 */
  function resolveRef(x) {
    if (typeof x === 'number') return appts()[x] || null;
    return byId(x);
  }
  function pad2(n) { return String(n).padStart(2, '0'); }
  function nowText() {
    const d = new Date();
    return d.getFullYear() + '-' + pad2(d.getMonth() + 1) + '-' + pad2(d.getDate()) +
      ' ' + pad2(d.getHours()) + ':' + pad2(d.getMinutes());
  }
  function joinArr(v) { return Array.isArray(v) ? v.filter(Boolean).join('、') : (v || ''); }

  const AV_COLORS = ['#FFF202', '#BFEFF0', '#FFD9C7', '#E6D9FF', '#D9F2E0'];
  function avColor(i) { return AV_COLORS[i % AV_COLORS.length]; }

  const STATUS_TEXT = { pending: '待处理', accepted: '已接受', completed: '已完成', rejected: '已拒绝' };
  const TAB_KEYS = ['pending', 'accepted', 'completed', 'rejected'];

  function countBy(status) {
    return appts().filter(function (a) { return a.status === status; }).length;
  }
  function counts() {
    return {
      pending: countBy('pending'),
      accepted: countBy('accepted'),
      completed: countBy('completed'),
      rejected: countBy('rejected')
    };
  }

  /* 本地素材兜底：assets.js 未收录 tab-student 时回退到工程内 assets/ 同名 PNG */
  const _origImg = SLX.img;
  SLX.img = function (name) {
    const u = _origImg(name);
    if (u) return u;
    return 'assets/' + String(name || '') + '.png';
  };

  /* ================= 列表卡片 ================= */
  function statusTag(status) {
    return '<span class="ts-stag ts-stag-' + status + '">' + esc(STATUS_TEXT[status] || status) + '</span>';
  }

  function cardExtra(a, i) {
    if (a.status === 'pending') {
      const h = Number.isFinite(a.remainH) ? ('剩余 ' + a.remainH + ' 小时') : '请在 24 小时内响应';
      return '<div class="ts-countdown">' + icon('clock', 14) + '<span>' + esc(h) + '</span></div>';
    }
    if (a.status === 'accepted') {
      return '<div class="ts-meta ts-meta-ok">' + icon('check', 13) +
        '<span>已接受 · ' + esc(a.respondedAt || '') + '</span></div>' +
        '<div class="ts-actions">' +
        '<button type="button" class="ts-btn-mini" onclick="event.stopPropagation();SLX.tcContact(' + i + ')">' +
        icon('chat', 14) + '联系学生</button>' +
        '<button type="button" class="ts-btn-mini ts-btn-mini-y" onclick="event.stopPropagation();SLX.tcComplete(' + i + ')">' +
        icon('check', 14) + '标记完成</button></div>';
    }
    if (a.status === 'completed') {
      return '<div class="ts-meta ts-meta-done">' + icon('check', 13) +
        '<span>已完成 · ' + esc(a.completedAt || a.respondedAt || '') + '</span></div>' +
        '<div class="ts-actions">' +
        '<button type="button" class="ts-btn-mini" onclick="event.stopPropagation();SLX.tcContact(' + i + ')">' +
        icon('chat', 14) + '联系学生</button></div>';
    }
    if (a.status === 'rejected') {
      return '<div class="ts-reason"><span class="ts-reason-label">拒绝原因</span>' +
        '<p>' + esc(a.rejectReason || '—') + '</p></div>' +
        '<div class="ts-actions">' +
        '<button type="button" class="ts-btn-mini" onclick="event.stopPropagation();SLX.tcReopen(' + i + ')">重新处理</button></div>';
    }
    return '';
  }

  function cardHay(a) {
    return [a.name, a.identity, a.school, a.grade, a.major, a.degree,
      joinArr(a.countries), joinArr(a.schools)].join(' ').toLowerCase();
  }

  function cardHTML(a, i, extraStyle) {
    const hay = cardHay(a);
    return '<article class="ts-card" data-ts-hay="' + esc(hay) + '"' +
      (extraStyle ? ' style="' + extraStyle + '"' : '') +
      ' onclick="SLX.tsOpen(' + i + ')">' +
      '<div class="ts-card-top">' +
        '<span class="ts-av" style="--mono-bg:' + avColor(i) + ';background:' + avColor(i) + '">' + esc(a.av || a.name.slice(0, 1)) + '</span>' +
        '<div class="ts-card-main">' +
          '<div class="ts-name-row"><b>' + esc(a.name) + '</b>' +
            '<span class="ts-idtag' + (a.identity === '家长' ? ' ts-idtag-parent' : '') + '">' + esc(a.identity) + '</span></div>' +
          '<div class="ts-sub ellipsis">' + esc(a.school) + ' · ' + esc(a.grade) +
            '<i class="ts-sep">|</i>' + esc(joinArr(a.countries)) + '</div>' +
          '<div class="ts-sub ellipsis">专业：' + esc(a.major) + '</div>' +
        '</div>' +
        statusTag(a.status) +
      '</div>' +
      cardExtra(a, i) +
      '<div class="ts-card-foot">' +
        '<span class="ts-submit">提交于 ' + esc(a.submittedAt) + '</span>' +
        '<span class="ts-detail-link">查看详情 ' + icon('right', 13) + '</span>' +
      '</div>' +
    '</article>';
  }

  function emptyHTML(tab, isSearch, q) {
    if (isSearch) {
      return '<div class="ts-empty ts-empty-search">' +
        '<img src="' + img('tc-wait-illust') + '" alt="">' +
        '<b>未找到匹配的学生</b>' +
        '<p>没有与「' + esc(q || '') + '」相关的预约，换个关键词试试</p></div>';
    }
    if (tab === 'pending') {
      return '<div class="ts-empty">' +
        '<img src="' + img('tc-wait-illust') + '" alt="">' +
        '<b>暂无待处理的预约</b>' +
        '<p>新学生提交预约后，会在这里提醒您 24 小时内响应</p>' +
        '<button type="button" class="ts-btn ts-btn-y ts-empty-btn" onclick="SLX.tcStuFilter(\'accepted\')">查看已接受预约</button>' +
        '</div>';
    }
    const map = {
      accepted: ['暂无已接受的预约', '接受预约后，可在此联系学生并跟进进度'],
      completed: ['暂无已完成的预约', '标记完成的咨询会归档在这里'],
      rejected: ['暂无已拒绝的预约', '拒绝原因会同步展示给学生']
    };
    const t = map[tab] || ['暂无相关预约', ''];
    return '<div class="ts-empty"><img src="' + img('tc-wait-illust') + '" alt="">' +
      '<b>' + esc(t[0]) + '</b><p>' + esc(t[1]) + '</p></div>';
  }

  /* ================= 列表页 ================= */
  SLX.views['teacher/students'] = function () {
    if (state.teacherVerified !== true) return SLX.tcGuideHTML();
    const tab = SLX.tmp.tcStuTab || 'pending';
    const q = (SLX.tmp.tcStuQ || '').trim().toLowerCase();
    const c = counts();
    const list = appts()
      .map(function (a, i) { return { a: a, i: i }; })
      .filter(function (x) { return x.a.status === tab; });

    let visibleCount = 0;
    const cardsHTML = list.map(function (x) {
      const hit = !q || cardHay(x.a).indexOf(q) >= 0;
      if (hit) visibleCount++;
      return cardHTML(x.a, x.i, hit ? '' : 'display:none');
    }).join('');
    const showSearchNo = !!q && visibleCount === 0;
    const showTabEmpty = list.length === 0 && !q;

    const chips = TAB_KEYS.map(function (k) {
      return '<button type="button" class="ts-chip' + (tab === k ? ' on' : '') +
        '" onclick="SLX.tcStuFilter(\'' + k + '\')">' +
        esc(STATUS_TEXT[k]) + ' <i>' + c[k] + '</i></button>';
    }).join('');

    return '<div class="ts-page">' +
      '<header class="ts-head">' +
        '<div class="ts-head-row">' +
          '<h1 class="ts-title">我的学生</h1>' +
          '<span class="ts-pill">' + c.pending + ' 条待处理</span>' +
        '</div>' +
        '<div class="ts-search">' + icon('search', 18) +
          '<input id="ts-stu-search" type="search" value="' + esc(SLX.tmp.tcStuQ || '') +
            '" placeholder="搜索学生姓名 / 学校 / 专业" oninput="SLX.tcStuSearch(this.value)">' +
        '</div>' +
        '<div class="ts-stats">' +
          '<div class="ts-stat"><b>' + c.pending + '</b><span>待处理</span></div>' +
          '<div class="ts-stat"><b>' + c.accepted + '</b><span>已接受</span></div>' +
          '<div class="ts-stat"><b>' + c.completed + '</b><span>已完成</span></div>' +
        '</div>' +
      '</header>' +
      '<nav class="ts-chips" id="ts-chips">' + chips + '</nav>' +
      '<main class="ts-list" id="ts-list">' +
        (showTabEmpty ? emptyHTML(tab, false, '') : cardsHTML) +
        '<div class="ts-empty ts-empty-search" id="ts-noresult"' +
          (showSearchNo ? ' style="display:flex"' : ' hidden') + '>' +
          '<img src="' + img('tc-wait-illust') + '" alt="">' +
          '<b>未找到匹配的学生</b>' +
          '<p>没有与当前关键词相关的预约，换个关键词试试</p></div>' +
      '</main>' +
    '</div>';
  };

  /* 搜索：不整页 render（避免输入失焦），直接按 data-hay 显隐；同时持久化关键词 */
  SLX.tcStuSearch = function (v) {
    SLX.tmp.tcStuQ = v || '';
    const q = (v || '').trim().toLowerCase();
    const cards = document.querySelectorAll('#ts-list .ts-card');
    let visible = 0;
    cards.forEach(function (node) {
      const hit = !q || (node.getAttribute('data-ts-hay') || '').indexOf(q) >= 0;
      node.style.display = hit ? '' : 'none';
      if (hit) visible++;
    });
    const nr = document.getElementById('ts-noresult');
    if (nr) {
      const show = q && visible === 0;
      nr.hidden = !show;
      nr.style.display = show ? 'flex' : 'none';
    }
  };

  SLX.tcStuFilter = function (status) {
    if (TAB_KEYS.indexOf(status) < 0) status = 'pending';
    SLX.tmp.tcStuTab = status;
    render();
  };

  SLX.tsOpen = function (i) {
    const a = appts()[i];
    if (a) go('teacher/appt/' + encodeURIComponent(a.id));
  };

  /* ================= 详情页 ================= */
  const FORM_FIELDS = [
    ['identity', '身份'], ['school', '在读学校'], ['grade', '在读年级'],
    ['lang', '语言成绩'], ['acad', '学术成绩'], ['gpa', '在校成绩(GPA)'],
    ['countries', '目标国家'], ['degree', '申请学位'], ['schools', '意向院校'],
    ['major', '申请专业'], ['budget', '留学预算'], ['expect', '期望时间']
  ];

  function kvHTML(a) {
    return FORM_FIELDS.map(function (f) {
      let val = a[f[0]];
      if (f[0] === 'countries' || f[0] === 'schools') val = joinArr(val);
      if (val === '' || val == null) val = '—';
      return '<div class="ts-kv"><span>' + esc(f[1]) + '</span><b>' + esc(val) + '</b></div>';
    }).join('');
  }

  function bannerHTML(a) {
    if (a.status === 'pending') {
      const h = Number.isFinite(a.remainH) ? a.remainH : 24;
      return '<div class="ts-banner ts-banner-pending">' +
        icon('clock', 18) +
        '<div class="ts-banner-txt"><b>请在 24 小时内响应预约，超时将由平台重新分配</b></div>' +
        '<em class="ts-banner-right">剩余 ' + h + ' 小时</em></div>';
    }
    if (a.status === 'accepted') {
      return '<div class="ts-banner ts-banner-ok">' +
        icon('check', 18) +
        '<div class="ts-banner-txt"><b>已接受预约 · 请于 24 小时内联系学生</b>' +
          '<span>接受时间：' + esc(a.respondedAt || '—') + '</span></div></div>';
    }
    if (a.status === 'completed') {
      return '<div class="ts-banner ts-banner-done">' +
        icon('check', 18) +
        '<div class="ts-banner-txt"><b>已完成 · ' + esc(a.completedAt || a.respondedAt || '') + '</b>' +
          '<span>本次咨询已结束，可在消息中继续跟进</span></div></div>';
    }
    if (a.status === 'rejected') {
      return '<div class="ts-banner ts-banner-rej">' +
        icon('close', 18) +
        '<div class="ts-banner-txt"><b>已拒绝该预约</b>' +
          '<span class="ts-banner-reason">' + esc(a.rejectReason || '—') + '</span>' +
          '<span>处理时间：' + esc(a.respondedAt || '—') + '</span></div></div>';
    }
    return '';
  }

  function timelineHTML(a) {
    if (a.status === 'pending') return '';
    const steps = [];
    steps.push({ title: '提交预约', time: a.submittedAt, state: 'done' });
    if (a.status === 'accepted') {
      steps.push({ title: '已接受预约', time: a.respondedAt, state: 'done' });
      steps.push({ title: '待完成', time: '', state: 'todo' });
    } else if (a.status === 'completed') {
      steps.push({ title: '已接受预约', time: a.respondedAt, state: 'done' });
      steps.push({ title: '已完成', time: a.completedAt, state: 'done' });
    } else if (a.status === 'rejected') {
      steps.push({ title: '已拒绝预约', time: a.respondedAt, state: 'rej' });
    }
    return '<section class="ts-card ts-tl-card"><h3 class="ts-card-title">处理进度</h3>' +
      '<div class="ts-steps">' +
      steps.map(function (s) {
        return '<div class="ts-step ts-step-' + s.state + '">' +
          '<span class="ts-step-dot"></span>' +
          '<b>' + esc(s.title) + '</b>' +
          '<time>' + esc(s.time || '') + '</time>' +
          '</div>';
      }).join('') +
      '</div></section>';
  }

  function actionBarHTML(a, i) {
    if (a.status === 'pending') {
      return '<div class="ts-actionbar">' +
        '<button type="button" class="ts-btn ts-btn-ghost ts-action-half" onclick="SLX.tcOpenReject(' + i + ')">拒绝</button>' +
        '<button type="button" class="ts-btn ts-btn-y ts-action-half ts-action-grow" onclick="SLX.tcAccept(' + i + ')">接受预约</button>' +
        '</div>';
    }
    if (a.status === 'accepted') {
      return '<div class="ts-actionbar">' +
        '<button type="button" class="ts-btn ts-btn-ghost ts-action-half" onclick="SLX.tcContact(' + i + ')">' +
        icon('chat', 17) + '联系学生</button>' +
        '<button type="button" class="ts-btn ts-btn-y ts-action-half" onclick="SLX.tcComplete(' + i + ')">' +
        icon('check', 17) + '标记完成</button>' +
        '</div>';
    }
    if (a.status === 'completed') {
      return '<div class="ts-actionbar">' +
        '<button type="button" class="ts-btn ts-btn-ghost ts-action-block" onclick="SLX.tcContact(' + i + ')">' +
        icon('chat', 17) + '联系学生</button>' +
        '</div>';
    }
    if (a.status === 'rejected') {
      return '<div class="ts-actionbar">' +
        '<button type="button" class="ts-btn ts-btn-y ts-action-block" onclick="SLX.tcReopen(' + i + ')">重新处理</button>' +
        '</div>';
    }
    return '';
  }

  SLX.views['teacher/appt/:id'] = function (params) {
    if (state.teacherVerified !== true) return SLX.tcGuideHTML();
    const id = decodeURIComponent((params && params.id) || '');
    const a = byId(id);
    if (!a) {
      return '<div class="ts-page no-tab">' +
        '<nav class="ts-navbar"><button type="button" class="ts-navback" aria-label="返回" onclick="SLX.go(\'teacher/students\')">' +
        icon('back', 24) + '</button><div class="ts-navtitle">预约详情</div><div class="ts-navright"></div></nav>' +
        '<div class="ts-empty"><img src="' + img('tc-wait-illust') + '" alt="">' +
        '<b>未找到该预约</b><p>它可能已被移除，请返回列表查看</p>' +
        '<button type="button" class="ts-btn ts-btn-y ts-empty-btn" onclick="SLX.go(\'teacher/students\')">返回预约列表</button>' +
        '</div></div>';
    }
    const i = appts().indexOf(a);
    return '<div class="ts-page no-tab">' +
      '<nav class="ts-navbar">' +
        '<button type="button" class="ts-navback" aria-label="返回" onclick="SLX.go(\'teacher/students\')">' + icon('back', 24) + '</button>' +
        '<div class="ts-navtitle">预约详情</div>' +
        '<div class="ts-navright"></div>' +
      '</nav>' +
      '<div class="ts-detail-body">' +
        '<section class="ts-stu-card">' +
          '<div class="ts-stu-top">' +
            '<span class="ts-av ts-av-lg" style="--mono-bg:' + avColor(i) + ';background:' + avColor(i) + '">' + esc(a.av || a.name.slice(0, 1)) + '</span>' +
            '<div class="ts-stu-info">' +
              '<div class="ts-name-row"><b class="ts-name-lg">' + esc(a.name) + '</b>' +
                '<span class="ts-idtag' + (a.identity === '家长' ? ' ts-idtag-parent' : '') + '">' + esc(a.identity) + '</span>' + statusTag(a.status) + '</div>' +
              '<div class="ts-stu-meta ellipsis">' + esc(a.school) + ' · ' + esc(a.grade) + ' · ' + esc(joinArr(a.countries)) + '</div>' +
              '<div class="ts-stu-sub ts-stu-time">' + icon('clock', 13) + '提交于 ' + esc(a.submittedAt) + '</div>' +
            '</div>' +
          '</div>' +
        '</section>' +
        bannerHTML(a) +
        '<section class="ts-card ts-form-card">' +
          '<h3 class="ts-card-title">预约表单</h3>' +
          kvHTML(a) +
        '</section>' +
        '<section class="ts-card">' +
          '<h3 class="ts-card-title">情况说明</h3>' +
          '<p class="ts-note">' + esc(a.note || '—') + '</p>' +
        '</section>' +
        timelineHTML(a) +
      '</div>' +
      actionBarHTML(a, i) +
    '</div>';
  };

  /* ================= 状态操作 ================= */
  SLX.tcAccept = function (ref) {
    const a = resolveRef(ref);
    if (!a) return;
    a.status = 'accepted';
    a.respondedAt = nowText();
    save();
    render();
    toast('已接受预约，请在 24 小时内联系学生');
  };

  SLX.tcComplete = function (ref) {
    const a = resolveRef(ref);
    if (!a) return;
    a.status = 'completed';
    a.completedAt = nowText();
    save();
    render();
    toast('已标记完成');
  };

  SLX.tcReopen = function (ref) {
    const a = resolveRef(ref);
    if (!a) return;
    a.status = 'pending';
    a.rejectReason = '';
    a.respondedAt = '';
    save();
    render();
    toast('已重新打开该预约');
  };

  /* ================= 拒绝原因 Sheet ================= */
  const REJECT_REASONS = {
    full: '当前排队已满，暂时无法接单',
    mismatch: '学生背景与咨询方向不匹配',
    other: '建议先咨询其他方向顾问',
    detail: '信息不完整，需补充后重新预约'
  };
  const REJECT_KEYS = ['full', 'mismatch', 'other', 'detail'];

  function rejectSheetHTML(a) {
    const r = SLX.tmp.tcReject || { picks: [], text: '' };
    const picks = r.picks || [];
    const chips = REJECT_KEYS.map(function (k) {
      const on = picks.indexOf(k) >= 0;
      return '<button type="button" class="ts-reason-chip' + (on ? ' on' : '') +
        '" data-key="' + k + '" onclick="SLX.tcRejectPick(\'' + k + '\')">' +
        esc(REJECT_REASONS[k]) + '</button>';
    }).join('');
    return '<div class="ts-mask" id="ts-reject-mask">' +
      '<div class="ts-sheet" role="dialog" aria-label="拒绝预约">' +
        '<div class="ts-sheet-head">' +
          '<div class="ts-sheet-title">拒绝预约</div>' +
          '<button type="button" class="ts-sheet-close" aria-label="关闭" onclick="SLX.tcCloseReject()">' + icon('close', 20) + '</button>' +
        '</div>' +
        '<p class="ts-sheet-sub">请选择或填写拒绝原因，将同步告知 <b>' + esc(a.name) + '</b></p>' +
        '<div class="ts-reason-chips">' + chips + '</div>' +
        '<div class="ts-reject-label">补充说明（选填）</div>' +
        '<div class="ts-textarea-wrap">' +
          '<textarea id="ts-reject-text" maxlength="100" placeholder="请填写具体拒绝原因，帮助学生更好地调整预约" oninput="SLX.tcRejectInput(this)">' +
            esc(r.text || '') + '</textarea>' +
          '<span class="ts-counter"><i id="ts-reject-count">' + (r.text || '').length + '</i>/100</span>' +
        '</div>' +
        '<div class="ts-sheet-actions">' +
          '<button type="button" class="ts-btn ts-btn-ghost ts-action-half" onclick="SLX.tcCloseReject()">取消</button>' +
          '<button type="button" id="ts-reject-ok" class="ts-btn ts-btn-dark ts-action-half" onclick="SLX.tcConfirmReject()">确认拒绝</button>' +
        '</div>' +
      '</div>' +
    '</div>';
  }

  function syncRejectOK() {
    const r = SLX.tmp.tcReject;
    const btn = document.getElementById('ts-reject-ok');
    if (!btn || !r) return;
    const valid = (r.picks && r.picks.length) || (r.text && r.text.trim());
    btn.classList.toggle('is-off', !valid);
  }

  SLX.tcOpenReject = function (ref) {
    const a = resolveRef(ref);
    if (!a) return;
    SLX.tmp.tcReject = { id: a.id, picks: [], text: '' };
    SLX.tcCloseReject();
    const wrap = document.createElement('div');
    wrap.id = 'ts-reject-root';
    wrap.innerHTML = rejectSheetHTML(a);
    document.body.appendChild(wrap.firstChild);
    syncRejectOK();
  };

  SLX.tcRejectPick = function (key) {
    const r = SLX.tmp.tcReject;
    if (!r) return;
    const i = r.picks.indexOf(key);
    if (i >= 0) r.picks.splice(i, 1); else r.picks.push(key);
    const chip = document.querySelector('#ts-reject-mask .ts-reason-chip[data-key="' + key + '"]');
    if (chip) chip.classList.toggle('on', r.picks.indexOf(key) >= 0);
    syncRejectOK();
  };

  SLX.tcRejectInput = function (el) {
    const r = SLX.tmp.tcReject;
    if (!r || !el) return;
    r.text = el.value || '';
    const cnt = document.getElementById('ts-reject-count');
    if (cnt) cnt.textContent = String(r.text.length);
    syncRejectOK();
  };

  SLX.tcCloseReject = function () {
    const m = document.getElementById('ts-reject-mask');
    if (m) m.remove();
    const root = document.getElementById('ts-reject-root');
    if (root) root.remove();
  };

  SLX.tcConfirmReject = function () {
    const r = SLX.tmp.tcReject;
    if (!r) return;
    const picks = r.picks || [];
    const text = (r.text || '').trim();
    if (!picks.length && !text) {
      toast('请至少选择 1 个原因或填写补充说明');
      return;
    }
    const a = byId(r.id);
    if (!a) { SLX.tcCloseReject(); return; }
    let reason = picks.map(function (k) { return REJECT_REASONS[k] || k; }).join('；');
    if (text) reason += (reason ? '；' : '') + '说明：' + text;
    a.status = 'rejected';
    a.rejectReason = reason;
    a.respondedAt = nowText();
    save();
    SLX.tcCloseReject();
    render();
    toast('已拒绝该预约，原因已同步给学生');
  };

  /* ================= 联系学生 Sheet ================= */
  SLX.tcContact = function (ref) {
    const a = resolveRef(ref);
    if (!a) return;
    SLX.tmp.tcContactId = a.id;
    SLX.tcCloseContact();
    const mask = document.createElement('div');
    mask.id = 'ts-contact-mask';
    mask.className = 'ts-mask';
    mask.innerHTML =
      '<div class="ts-sheet ts-contact-sheet" role="dialog" aria-label="联系学生">' +
        '<div class="ts-sheet-head"><div class="ts-sheet-title">联系学生</div>' +
          '<button type="button" class="ts-sheet-close" aria-label="关闭" onclick="SLX.tcCloseContact()">' + icon('close', 20) + '</button></div>' +
        '<div class="ts-contact-name">' + esc(a.name) + ' · ' + esc(a.school) + '</div>' +
        '<button type="button" class="ts-contact-opt" onclick="SLX.tcContactMsg()">' +
          icon('message', 19) + '<span>发私信</span>' + icon('right', 16) + '</button>' +
        '<button type="button" class="ts-contact-opt" onclick="SLX.tcContactCall()">' +
          icon('phone', 19) + '<span>拨打电话</span>' + icon('right', 16) + '</button>' +
        '<button type="button" class="ts-contact-cancel" onclick="SLX.tcCloseContact()">取消</button>' +
      '</div>';
    document.body.appendChild(mask);
  };

  SLX.tcContactMsg = function () {
    const id = SLX.tmp.tcContactId;
    SLX.tcCloseContact();
    // 进入与该学生的真实会话（消息持久化到 state.tcChatExtra）
    if (id) go('teacher/chat/' + encodeURIComponent(id));
    else go('teacher/messages');
  };
  SLX.tcContactCall = function () {
    const a = resolveRef(SLX.tmp.tcContactId);
    const name = a ? a.name : '学生';
    SLX.tcCloseContact();
    SLX.confirm({
      title: '拨打电话',
      text: '是否拨打 ' + name + ' 预留的联系电话？（当前为演示环境，不会真实拨号）',
      okText: '确认拨打',
      cancelText: '取消',
      onOk: function () {
        SLX.modal(
          '<div class="tc-call">' +
            '<span class="tc-call-av">' + esc(name.slice(0, 1)) + '</span>' +
            '<b>' + esc(name) + '</b>' +
            '<p class="tc-call-status" id="tc-call-status">正在呼叫…</p>' +
            '<div class="tc-call-wave"><i></i><i></i><i></i><i></i><i></i></div>' +
            '<button type="button" class="tc-call-hang" aria-label="挂断" onclick="SLX.tcHangupCall()">' + icon('close', 22) + '</button>' +
          '</div>',
          { center: true, maskClose: false }
        );
        setTimeout(function () {
          const st = document.getElementById('tc-call-status');
          if (st) { st.textContent = '通话中 · 00:01'; SLX.toastOk('已发起呼叫'); }
        }, 1500);
      }
    });
  };
  SLX.tcHangupCall = function () {
    SLX.closeModal();
    toast('已挂断');
  };
  SLX.tcCloseContact = function () {
    const m = document.getElementById('ts-contact-mask');
    if (m) m.remove();
  };

  /* 路由切换时关闭浮层（与老师端 tc-layer 行为一致） */
  window.addEventListener('hashchange', function () {
    SLX.tcCloseReject();
    SLX.tcCloseContact();
  });

  /* ================= 演示/测试：重置种子 ================= */
  SLX.tcResetAppts = function () {
    state.tcAppts = seedAppts();
    SLX.tmp.tcStuTab = 'pending';
    SLX.tmp.tcStuQ = '';
    save();
    render();
    toast('已恢复 7 条初始预约数据');
  };
})();
