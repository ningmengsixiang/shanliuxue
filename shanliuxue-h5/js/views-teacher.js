/* 闪留学 H5 · 老师端视图（按设计稿 7-1 / 7-2 / 7-3 / 7-5 系列 1:1 还原）
 * 覆盖 teacher/home|ai|students(由 views-teacher-students.js 实现)|student/:id|messages|me|chat/:id。
 * 数据：SLX_DATA.teacherData（只读兜底）+ state.tc* 持久化（发帖/评论/点赞/收藏/跟进/会话/AI/认证/日程/评价/设置）。
 * 安全：动态文本一律 SLX.esc()；用户输入不拼进 onclick，使用 data-id + 全局函数。
 */
(function () {
  'use strict';
  const D = window.SLX_DATA || {};
  const TD = D.teacherData || {};
  const { esc, icon, go, back, toast, toastOk, toastErr, state, save, img, copy, confirm, sheet, modal, delay, emptyHTML } = SLX;
  SLX.tmp = SLX.tmp || {};

  /* ================= 本地常量（设计稿文案 / 兜底数据） ================= */

  // 老师个人资料（7-5-1 我的页）
  const TC_ME = {
    name: '酸奶火龙果',
    avatar: 'tc-me-avatar',
    following: '0',
    followers: '1.0w'
  };

  // 首页发现流（7-2-1 老师版）：6 条有区分度的留学教学/案例内容
  const TC_FEED = [
    {
      id: 'tf1', author: '张小花', avatarImg: 'tc-me-avatar', time: '2 小时前', city: '济宁',
      title: '美本 CS 申请，科研背景到底怎么补？附 3 条可行路径',
      body: '很多同学到大三才发现科研空白。其实不必硬冲顶会论文：① 校内实验室助研，优先选有明确产出（报告/竞赛/专利）的课题；② 暑假远程科研项目，重点是拿到可量化的成果与推荐信；③ 把课程项目做成完整作品集，用 GitHub 展示工程能力。文书里写清“问题—行动—结果”，比堆头衔更有说服力。',
      tags: ['背景提升', '计算机'], likes: 1540, comments: 36, cover: 'cover-feed-1'
    },
    {
      id: 'tf2', author: '林知夏', avatar: '林', color: '#C9D6E8', time: '5 小时前', city: '济南',
      title: '英国 G5 文书最容易踩的 5 个坑，第 3 个最多人犯',
      body: '1. 通篇罗列成绩与奖项，没有主线；2. 用“我从小就喜欢”开头，缺乏具体事件；3. 把 PS 写成个人简历的扩写版；4. 对项目的理解停留在官网介绍；5. 多次改写后逻辑前后矛盾。建议先列 3 个高光经历，再按“情境—行动—结果—与项目的连接”组织。',
      tags: ['文书干货', '英国G5'], likes: 986, comments: 52, cover: 'cover-feed-2'
    },
    {
      id: 'tf3', author: '陈墨', avatar: '陈', color: '#FFD9C7', time: '昨天 18:20', city: '北京',
      title: '家长问“雅思差 0.5 分要不要 gap”，我通常这样沟通',
      body: '先共情，再给数据：如果目标项目语言班截止尚早，建议 4-6 周内集中冲分；若已错过直录截止，gap 半年用科研/实习补齐反而能提升录取层级。关键是让家长看到“有明确时间节点的 Plan B”，而不是单纯安抚。',
      tags: ['家长沟通', '语言考试'], likes: 743, comments: 28, cover: 'cover-feed-3'
    },
    {
      id: 'tf4', author: '周远', avatar: '周', color: '#E6D9FF', time: '昨天 10:05', city: '上海',
      title: '2027 Fall 美英新联申时间轴（建议直接收藏）',
      body: '9-10 月：定校与文书初稿、推荐信沟通；10-11 月：美国早申/英国首批递交；11-12 月：面试与补材料；次年 1-3 月：滚动录取与奖学金；4 月前：确定 offer、签证与住宿。新加坡与香港部分项目滚动录取，越早递交越有利。',
      tags: ['选校定位', '时间规划'], likes: 1208, comments: 41, cover: 'cover-feed-4'
    },
    {
      id: 'tf5', author: '苏婉', avatar: '苏', color: '#D9F2E0', time: '2 天前', city: '新加坡',
      title: '双非 88 分拿下 NUS 金融工程：选校梯度与推荐信策略复盘',
      body: '学生背景普通但有两段量化实习与一段机器学习项目。选校按“冲刺 2 + 稳妥 3 + 保底 2”搭建，推荐信由实习主管与科研导师各写一封，重点描述量化能力与独立解决问题的过程。面试前针对项目经历做了 3 轮模拟。',
      tags: ['录取案例', '新加坡'], likes: 655, comments: 19, cover: 'cover-feed-5'
    },
    {
      id: 'tf6', author: '张小花', avatarImg: 'tc-me-avatar', time: '3 天前', city: '济宁',
      title: 'NUS 面试复盘：面试官最常追问的 3 类问题',
      body: '① 项目细节类：你具体负责哪一部分、遇到的最大困难、如何验证结果；② 动机类：为什么选这个项目、为什么是现在、毕业后的规划；③ 压力类：如果申请失败怎么办。回答建议用 STAR 结构，控制在 90 秒内，避免背稿感。',
      tags: ['面试辅导', '新加坡'], likes: 432, comments: 17, cover: 'cover-feed-6'
    }
  ];
  const TC_FEED_TABS = ['关注', '发现', '济宁'];
  const TC_TOPICS = ['选校定位', '文书干货', '背景提升', '录取案例', '家长沟通', '语言考试', '面试辅导'];

  // 帖子评论种子（用户新评论写入 state.tcPostComments）
  const TC_COMMENTS = {
    tf1: [
      { author: '周子墨', avatar: '墨', color: '#BFEFF0', time: '3 小时前', text: '老师，科研项目是优先选和申请专业强相关的，还是知名度高的？', likes: 12 },
      { author: '林知夏', avatar: '林', color: '#C9D6E8', time: '2 小时前', text: '优先强相关且能拿到具体产出的，招生官更看重你做了什么，而不是学校名字。', likes: 36 }
    ],
    tf2: [
      { author: '许清欢', avatar: '欢', color: '#FFD9C7', time: '昨天', text: '第 3 条真的中了，我初稿把实习经历全堆上去了，今晚就按主线重排。', likes: 8 }
    ],
    tf4: [
      { author: '顾晨', avatar: '晨', color: '#E6D9FF', time: '昨天', text: '请问英国 G5 首轮和第二轮差距大吗？现在递交还来得及吗？', likes: 5 }
    ]
  };

  // 学生消息预览种子（实际会话以 state.tcChatExtra 为准）
  const TC_MSGS = {
    a1: { last: '老师，我想先补一段科研经历，您看方向怎么选比较好？', time: '10:24', unread: 2 },
    a2: { last: '文书初稿我更新了一版，麻烦您有空帮忙看看。', time: '昨天 18:40', unread: 1 },
    a3: { last: '老师好，孩子目前高二，A-Level 选课怎么搭配更合理？', time: '昨天 15:02', unread: 1 },
    a4: { last: '面试通知收到了，谢谢老师这一路的指导！', time: '周一 09:12', unread: 0 }
  };

  // 学生跟进记录种子（新记录写入 state.tcFollows）
  const TC_FOLLOWUPS = {
    a1: [
      { time: '2026-12-22 16:30', text: '完成美英新三地联申定位沟通，确认计算机方向，建议先补一段科研或实习，文书突出量化项目经历。' },
      { time: '2026-12-20 15:30', text: '已发送文书初稿框架、推荐信材料清单与成绩单认证指引。' }
    ],
    a2: [
      { time: '2026-12-21 11:00', text: '文书初稿已收到，需强化实习中的量化成果，周五面谈逐项修改。' }
    ],
    a3: [
      { time: '2026-12-22 16:00', text: '首次沟通完成，学生意向英国 G5 教育/传媒方向，待补充雅思成绩与在校排名。' }
    ],
    a4: [
      { time: '2026-12-23 09:30', text: '申请材料已全部提交，等待面试通知；已提醒准备新加坡国立大学面试。' }
    ]
  };

  // 日程种子（state.tcSchedule）
  const TC_SCHEDULE = [
    { id: 'sc1', date: '12-25 周五', time: '10:00', name: '林小满', type: '1 对 1 选校沟通', place: '线上会议 · 会议号 8821', status: '待开始' },
    { id: 'sc2', date: '12-25 周五', time: '15:30', name: '周子墨', type: '文书初稿面谈', place: '济宁校区 3 号咨询室', status: '待开始' },
    { id: 'sc3', date: '12-26 周六', time: '09:30', name: '许清欢家长', type: '英港本科规划说明', place: '线上会议 · 会议号 6609', status: '待开始' },
    { id: 'sc4', date: '12-24 周四', time: '14:00', name: '顾晨', type: 'NUS 面试模拟', place: '线上会议 · 会议号 3317', status: '已完成' },
    { id: 'sc5', date: '12-23 周三', time: '16:00', name: '陈一诺', type: '英澳就业政策沟通', place: '济宁校区 2 号咨询室', status: '已完成' }
  ];

  // 学员评价种子（state.tcReviews）
  const TC_REVIEWS = [
    { id: 'rv1', student: '林小满', rating: 5, time: '2026-12-22', text: '老师对 CS 方向的科研路径讲得很细，文书改了三版，逻辑清晰很多。' },
    { id: 'rv2', student: '顾晨', rating: 5, time: '2026-12-20', text: '面试模拟非常真实，复盘时指出的问题都是我自己没注意到的。' },
    { id: 'rv3', student: '陈一诺', rating: 4, time: '2026-12-18', text: '选校梯度合理，英澳两条线的就业和签证对比讲得清楚。' }
  ];

  // 老师端 AI 推荐院校（校徽统一走 SLX.uniLogo；u6=范德堡真校徽，u5=NUS、u1=哈佛为字母徽章）
  const TC_AI_SCHOOLS = [
    { uid: 'u6', world: '20', region: '25' },
    { uid: 'u5', world: '8', region: '—' },
    { uid: 'u1', world: '4', region: '3' }
  ];

  const STATUS_CLS = { '进行中': 'tc-tag-y', '待跟进': 'tc-tag-o', '新学生': 'tc-tag-g' };
  const AVATAR_COLORS = ['#FFF202', '#2EC2C8', '#FFD9C7', '#E6D9FF', '#D9F2E0'];

  /* ================= 状态初始化（全部持久化） ================= */
  function ensure(key, val) { if (state[key] == null) state[key] = val; return state[key]; }
  ensure('tcPosts', []);
  ensure('tcFeedLikes', {});
  ensure('tcFeedFavs', {});
  ensure('tcPostComments', {});
  ensure('tcFollowedAuthors', ['张小花']);
  ensure('tcSearchHistory', []);
  ensure('tcFollows', {});
  ensure('tcChatExtra', {});
  ensure('tcChatUnread', { a1: 2, a2: 1, a3: 1 });
  ensure('tcSchedule', TC_SCHEDULE.map(function (x) { return Object.assign({}, x); }));
  ensure('tcReviews', TC_REVIEWS.map(function (x) { return Object.assign({}, x); }));
  ensure('tcSettings', { notify: true, sound: true, privacy: false });
  ensure('tcCert', {
    name: '马小花', gender: '女', degree: '硕士', edu: '浙江大学', years: '5-10年',
    org: '济宁启途国际教育咨询有限公司', city: '济宁', email: 'helen10qxx@163.com',
    title: '资深留学规划师', stage: '硕士申请', schools: '美国名校', business: '全程规划',
    intro: '从事留学规划 6 年，擅长美英新联申、CS 与商科方向，累计服务学生 200+。',
    rnName: '马小花', rnNo: '370812199101213429', rnDate: '2012.10.14-2032.10.14',
    idFront: 'auth-id-1', idBack: 'auth-id-2', eduFile: '学历学位证书_马小花.pdf'
  });
  ensure('tcAiChat', { currentId: 'c1', sessions: [] });
  if (!state.tcAiChat.sessions.length) {
    state.tcAiChat.sessions.push({
      id: 'c1', title: '教学助手·默认会话', updatedAt: '刚刚',
      msgs: [
        { from: 'ai', time: '09:00', text: '老师好，我是 AI 教学助手小闪，可以帮您做学情分析、起草家长沟通话术、生成选校建议与文书批改思路。点击下方问题，或直接输入学生情况即可。' }
      ]
    });
    state.tcAiChat.currentId = 'c1';
    save();
  }

  /* ================= 工具 ================= */
  function nowText() {
    const d = new Date();
    const p = function (n) { return String(n).padStart(2, '0'); };
    return d.getFullYear() + '-' + p(d.getMonth() + 1) + '-' + p(d.getDate()) + ' ' + p(d.getHours()) + ':' + p(d.getMinutes());
  }
  function hm() { const d = new Date(); return String(d.getHours()).padStart(2, '0') + ':' + String(d.getMinutes()).padStart(2, '0'); }
  // 学生/通用字母头像：与 SLX.teacherAvatar 的 mono 风格统一（正圆、无描边、--mono-bg 取色）
  function avatar(initial, cls, idx, bg) {
    const color = bg || AVATAR_COLORS[(idx || 0) % AVATAR_COLORS.length];
    return '<span class="tc-avatar tc-mono-ava ' + (cls || '') + '" style="--mono-bg:' + color + ';background:' + color + '">' + esc(initial || '?') + '</span>';
  }
  // 老师端作者头像：张小花用本人图片；其余名师统一走 SLX.teacherAvatar
  // （t1 陈墨=quiz-teacher 真人；t2–t6=t.color 底 + 姓氏首字 SVG，容器尺寸类沿用卡片规格）
  const TC_TEACHER_BY_NAME = {};
  (D.teachers || []).forEach(function (t) { if (t && t.name) TC_TEACHER_BY_NAME[t.name] = t; });
  function authorAvatarHTML(p, cls) {
    if (p.avatarImg) {
      return '<img class="' + cls + '" src="' + img(p.avatarImg) + '" alt="' + esc(p.author || '作者') + '头像">';
    }
    const t = TC_TEACHER_BY_NAME[p.author];
    if (t) return SLX.teacherAvatar(t, cls);
    return avatar(p.avatar || (p.author || '?').slice(0, 1), cls, 0, p.color);
  }
  function appts() { return state.tcAppts || []; }
  function apptById(id) { return appts().filter(function (a) { return a.id === id; })[0] || null; }
  // s1 -> a1 映射（老师端学生档案与预约数据同源）
  function chatKey(id) {
    if (/^s\d+$/.test(String(id))) {
      const n = parseInt(String(id).slice(1), 10);
      if (appts()[n - 1]) return appts()[n - 1].id;
    }
    return id;
  }
  function personOf(id) {
    const a = apptById(id);
    if (a) {
      return {
        id: a.id, name: a.name, av: a.av, school: a.school, grade: a.grade,
        sub: a.school + ' · ' + a.grade, target: [].concat(a.countries || []).join(' / ') + ' · ' + a.major,
        stage: a.status === 'pending' ? '待响应' : a.status === 'accepted' ? '咨询进行中' : a.status === 'completed' ? '已完成' : '已拒绝',
        progress: a.status === 'completed' ? 100 : a.status === 'accepted' ? 55 : a.status === 'rejected' ? 30 : 10,
        next: a.respondedAt ? ('响应于 ' + a.respondedAt) : '请在 24 小时内响应', raw: a
      };
    }
    const s = (TD.students || []).filter(function (x) { return x.id === id; })[0];
    if (s) {
      return { id: s.id, name: s.name, av: s.avatar, school: s.school, grade: '', sub: s.school, target: s.target, stage: s.stage, progress: s.progress, next: s.next, raw: null };
    }
    return { id: id, name: '学生', av: '学', school: '', grade: '', sub: '暂无档案', target: '', stage: '待跟进', progress: 0, next: '待安排', raw: null };
  }
  function allPosts() { return (state.tcPosts || []).concat(TC_FEED); }
  function postById(pid) { return allPosts().filter(function (p) { return p.id === pid; })[0] || null; }
  function commentsOf(pid) {
    if (!state.tcPostComments[pid]) state.tcPostComments[pid] = (TC_COMMENTS[pid] || []).map(function (c) { return Object.assign({}, c); });
    return state.tcPostComments[pid];
  }

  /* ================= 线性图标（设计稿为 2px 描边） ================= */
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
    heartfill: '<path d="M12 20.2s-7.6-4.7-7.6-9.8A4.2 4.2 0 0 1 12 7.4a4.2 4.2 0 0 1 7.6 3c0 5.1-7.6 9.8-7.6 9.8z"/>',
    starfill: '<path d="m12 3 2.8 5.8 6.2.9-4.5 4.4 1 6.3L12 17.6 6.5 20.4l1-6.3L3 9.7l6.2-.9z"/>',
    calendar: '<rect x="3" y="5" width="18" height="16" rx="2"/><path d="M3 10h18M8 3v4M16 3v4"/>',
    star: '<path d="m12 3 2.8 5.8 6.2.9-4.5 4.4 1 6.3L12 17.6 6.5 20.4l1-6.3L3 9.7l6.2-.9z"/>',
    users: '<circle cx="9" cy="8" r="3.5"/><path d="M2 20c0-3.5 3-5 7-5s7 1.5 7 5"/><circle cx="17.5" cy="8.5" r="2.8"/><path d="M15.6 15.3c2.6.3 5.4 1.6 5.4 4.7"/>',
    doc: '<path d="M6 3h9l4 4v14H6z"/><path d="M15 3v4h4M9 12h7M9 16h7"/>',
    phone: '<rect x="7" y="2" width="10" height="20" rx="2"/><path d="M11 18h2"/>'
  };
  function ti(name, size, sw) {
    const filled = name === 'heartfill' || name === 'starfill';
    return '<svg class="tc-ic" width="' + (size || 22) + '" height="' + (size || 22) + '" viewBox="0 0 24 24" fill="' + (filled ? 'currentColor' : 'none') + '" stroke="currentColor" stroke-width="' + (sw || 1.9) + '" stroke-linecap="round" stroke-linejoin="round">' + (TC_PATHS[name] || '') + '</svg>';
  }

  /* ================= 全局交互（保留 smoke 依赖的函数名与语义） ================= */
  SLX.tcSetFeedTab = function (t) { SLX.tmp.tcFeedTab = t; SLX.render(); };

  // 点赞（按帖子 id 持久化）
  SLX.tcToggleLike = function (pid) {
    state.tcFeedLikes = state.tcFeedLikes || {};
    state.tcFeedLikes[pid] = !state.tcFeedLikes[pid];
    save();
    if (document.getElementById('tc-post-layer')) tcRenderPostLayer(pid);
    else SLX.render();
  };
  // 收藏
  SLX.tcFavPost = function (pid) {
    state.tcFeedFavs = state.tcFeedFavs || {};
    state.tcFeedFavs[pid] = !state.tcFeedFavs[pid];
    save();
    if (state.tcFeedFavs[pid]) toastOk('已收藏该动态'); else toast('已取消收藏');
    if (document.getElementById('tc-post-layer')) tcRenderPostLayer(pid);
    else SLX.render();
  };

  SLX.tcFilterStudents = function (v) {
    const q = (v || '').trim().toLowerCase();
    document.querySelectorAll('[data-tcstudent]').forEach(function (node) {
      const hay = (node.getAttribute('data-hay') || '').toLowerCase();
      node.style.display = (!q || hay.indexOf(q) >= 0) ? '' : 'none';
    });
  };

  SLX.tcSwitchStudent = function () {
    confirm({
      title: '切换回学生身份？',
      text: '切换后将进入学生端首页，老师端的演示数据仍会保留在本机。',
      okText: '切换身份', cancelText: '再想想',
      onOk: function () {
        state.role = 'student';
        save();
        go('student/home');
      }
    });
  };
  SLX.tcLogout = function () {
    state.loggedIn = false;
    save();
    go('login');
  };
  SLX.tcLogoutConfirm = function () {
    confirm({
      title: '退出登录？', text: '退出后需要重新输入验证码登录，本机演示数据不会被清除。',
      okText: '退出登录', danger: true,
      onOk: SLX.tcLogout
    });
  };

  // 原型演示开关：直接切换老师端 未认证引导 / 已认证 两种预览状态
  SLX.tcSetVerified = function (v) {
    state.teacherVerified = !!v;
    save();
    SLX.render();
    toast(state.teacherVerified ? '已切换为「已认证」预览' : '已切换为「未认证引导」预览');
  };

  function isVerified() { return state.teacherVerified === true; }

  /* ================= B1. 圈子：未认证引导 / 已认证发现流 ================= */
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

  function feedCardHTML(p, i) {
    const liked = !!(state.tcFeedLikes || {})[p.id];
    const faved = !!(state.tcFeedFavs || {})[p.id];
    const authorAvatar = authorAvatarHTML(p, 'tc-card-avatar');
    const cover = p.cover
      ? '<div class="tc-card-img"><img src="' + img(p.cover) + '" alt=""></div>'
      : '<div class="tc-card-img tc-card-cover-color" style="background:' + (p.color || AVATAR_COLORS[i % AVATAR_COLORS.length]) + '"><span>' + esc((p.title || '').slice(0, 1)) + '</span></div>';
    return `
    <article class="tc-card" data-pid="${esc(p.id)}" onclick="SLX.tcOpenPost('${esc(p.id)}')">
      ${cover}
      <h3 class="tc-card-title">${esc(p.title)}</h3>
      <div class="tc-card-meta">
        ${authorAvatar}
        <span class="tc-card-name">${esc(p.author)}</span>
        <button type="button" class="tc-card-fav ${faved ? 'on' : ''}" aria-label="收藏"
          onclick="event.stopPropagation();SLX.tcFavPost('${esc(p.id)}')">
          ${faved ? ti('starfill', 15) : ti('star', 15)}
        </button>
        <button type="button" class="tc-card-like ${liked ? 'on' : ''}" aria-label="点赞"
          onclick="event.stopPropagation();SLX.tcToggleLike('${esc(p.id)}')">
          ${liked ? ti('heartfill', 16) : icon('heart', 17)}
          <b>${(p.likes || 0) + (liked ? 1 : 0)}</b>
        </button>
      </div>
    </article>`;
  }

  function feedHTML() {
    const tab = SLX.tmp.tcFeedTab || '发现';
    const q = (SLX.tmp.tcFeedQ || '').trim().toLowerCase();
    let list = allPosts();
    if (tab === '关注') list = list.filter(function (p) { return (state.tcFollowedAuthors || []).indexOf(p.author) >= 0; });
    if (tab === '济宁') list = list.filter(function (p) { return p.city === '济宁' || (p.tags || []).indexOf('济宁') >= 0; });
    if (q) list = list.filter(function (p) {
      return (p.title + p.body + p.author + (p.tags || []).join('')).toLowerCase().indexOf(q) >= 0;
    });
    return `
    <div class="tc-feed">
      <div class="tc-feed-bar">
        <button class="tc-iconbtn" aria-label="搜索" onclick="SLX.tcOpenSearch()">${icon('search', 23)}</button>
        <div class="tc-tabs">
          ${TC_FEED_TABS.map(function (t) {
            return `<button class="tc-tab ${tab === t ? 'on' : ''}" onclick="SLX.tcSetFeedTab('${t}')">${t}</button>`;
          }).join('')}
        </div>
        <button class="tc-plus" aria-label="发布" onclick="SLX.tcOpenPublish()">${icon('plus', 20)}</button>
      </div>
      ${q ? `<div class="tc-feed-qbar">搜索“${esc(SLX.tmp.tcFeedQ)}” · ${list.length} 条结果<button onclick="SLX.tcClearFeedQ()">清除</button></div>` : ''}
      ${list.length ? `
      <div class="tc-grid">
        ${list.map(feedCardHTML).join('')}
      </div>
      <div class="tc-feed-end">— 已经到底啦 —</div>`
      : `<div class="tc-feed-empty">
          <img src="${img('tc-wait-illust')}" alt="">
          <b>${tab === '关注' ? '还没有关注的老师动态' : '没有找到相关内容'}</b>
          <p>${tab === '关注' ? '在帖子详情里关注感兴趣的老师，新动态会出现在这里' : '换个关键词，或发布一条你的教学经验'}</p>
          ${tab === '关注' ? '<button class="tc-btn tc-btn-y tc-btn-sm" onclick="SLX.tcSetFeedTab(\'发现\')">去发现</button>' : ''}
        </div>`}
    </div>`;
  }

  SLX.views['teacher/home'] = function () {
    if (!isVerified()) return guideHTML();
    return feedHTML();
  };

  /* ---------- 圈子搜索 ---------- */
  SLX.tcOpenSearch = function () {
    const hist = state.tcSearchHistory || [];
    tcLayer(`
      <div class="tc-layer-nav">
        <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
        <div class="tc-nav-title">搜索动态</div>
        <div class="tc-nav-right"></div>
      </div>
      <div class="tc-layer-body">
        <div class="tc-searchbar">
          ${icon('search', 18)}
          <input id="tc-search-input" placeholder="搜索标题、正文、话题或作者" value="${esc(SLX.tmp.tcFeedQ || '')}"
            oninput="SLX.tcSearchInput(this.value)" onkeydown="if(event.key==='Enter')SLX.tcSearchCommit()">
          <button class="tc-search-go" onclick="SLX.tcSearchCommit()">搜索</button>
        </div>
        <div id="tc-search-results"></div>
        <div class="tc-search-hist">
          <div class="tc-search-hist-h"><b>搜索历史</b>${hist.length ? '<button onclick="SLX.tcClearSearchHistory()">清空</button>' : ''}</div>
          ${hist.length ? `<div class="tc-chips">${hist.map(function (h) {
            return `<button class="tc-chip" onclick="SLX.tcSearchPick('${esc(h)}')">${esc(h)}</button>`;
          }).join('')}</div>` : '<p class="tc-search-empty">暂无搜索历史</p>'}
        </div>
      </div>`);
    SLX.tcRenderSearchResults();
    setTimeout(function () { const el = document.getElementById('tc-search-input'); if (el) el.focus(); }, 260);
  };
  SLX.tcSearchInput = function (v) { SLX.tmp.tcFeedQ = v; SLX.tcRenderSearchResults(); };
  SLX.tcSearchCommit = function () {
    const el = document.getElementById('tc-search-input');
    const q = (el && el.value || '').trim();
    if (!q) return;
    state.tcSearchHistory = state.tcSearchHistory || [];
    state.tcSearchHistory = [q].concat(state.tcSearchHistory.filter(function (x) { return x !== q; })).slice(0, 10);
    save();
    SLX.tcRenderSearchResults();
  };
  SLX.tcSearchPick = function (q) {
    SLX.tmp.tcFeedQ = q;
    const el = document.getElementById('tc-search-input');
    if (el) el.value = q;
    SLX.tcRenderSearchResults();
  };
  SLX.tcClearSearchHistory = function () {
    state.tcSearchHistory = []; save(); SLX.tcOpenSearch();
  };
  SLX.tcClearFeedQ = function () { SLX.tmp.tcFeedQ = ''; SLX.render(); };
  SLX.tcRenderSearchResults = function () {
    const box = document.getElementById('tc-search-results');
    if (!box) return;
    const q = (SLX.tmp.tcFeedQ || '').trim().toLowerCase();
    if (!q) { box.innerHTML = ''; return; }
    const hits = allPosts().filter(function (p) {
      return (p.title + p.body + p.author + (p.tags || []).join('')).toLowerCase().indexOf(q) >= 0;
    });
    box.innerHTML = hits.length ? hits.map(function (p) {
      return `<button class="tc-search-item" onclick="SLX.tcOpenPost('${esc(p.id)}')">
        <b>${esc(p.title)}</b><span>${esc(p.author)} · ${(p.tags || []).join(' / ')}</span>
      </button>`;
    }).join('') : emptyHTML({ title: '没有找到相关动态', desc: '换个关键词试试' });
  };

  /* ---------- 发布动态 ---------- */
  SLX.tcOpenPublish = function () {
    SLX.tmp.tcDraft = SLX.tmp.tcDraft || { title: '', body: '', topic: TC_TOPICS[0] };
    const d = SLX.tmp.tcDraft;
    tcLayer(`
      <div class="tc-layer-nav">
        <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
        <div class="tc-nav-title">发布教学动态</div>
        <div class="tc-nav-right"></div>
      </div>
      <div class="tc-layer-body">
        <div class="tc-pub-form">
          <input id="tc-pub-title" class="tc-pub-title" maxlength="40" placeholder="写一个吸引老师同行的标题" value="${esc(d.title)}" oninput="SLX.tcDraftInput('title',this.value)">
          <textarea id="tc-pub-body" class="tc-pub-body" rows="7" maxlength="2000" placeholder="分享教学案例、申请干货或家长沟通经验…" oninput="SLX.tcDraftInput('body',this.value)">${esc(d.body)}</textarea>
          <div class="tc-pub-topic-label">选择话题</div>
          <div class="tc-chips">
            ${TC_TOPICS.map(function (t) {
              return `<button class="tc-chip ${d.topic === t ? 'on' : ''}" onclick="SLX.tcPickTopic('${esc(t)}')">#${esc(t)}</button>`;
            }).join('')}
          </div>
        </div>
        <button class="tc-btn tc-btn-y tc-btn-block" onclick="SLX.tcSubmitPost()">发布</button>
      </div>`);
  };
  SLX.tcDraftInput = function (k, v) { SLX.tmp.tcDraft[k] = v; };
  SLX.tcPickTopic = function (t) { SLX.tmp.tcDraft.topic = t; SLX.tcOpenPublish(); };
  SLX.tcSubmitPost = function () {
    const d = SLX.tmp.tcDraft || {};
    const title = (d.title || '').trim();
    const body = (d.body || '').trim();
    if (!title) { toastErr('请填写标题'); const el = document.getElementById('tc-pub-title'); if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); el.focus(); } return; }
    if (!body) { toastErr('请填写正文内容'); const el = document.getElementById('tc-pub-body'); if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); el.focus(); } return; }
    const me = state.tcProfile || {};
    const post = {
      id: 'tp' + Date.now(),
      author: me.name || TC_ME.name,
      avatar: (me.name || TC_ME.name).slice(0, 1),
      color: AVATAR_COLORS[Math.floor(Math.random() * AVATAR_COLORS.length)],
      time: '刚刚', city: '济宁',
      title: title, body: body, tags: [d.topic || '教学分享'],
      likes: 0, comments: 0, cover: ''
    };
    state.tcPosts = state.tcPosts || [];
    state.tcPosts.unshift(post);
    save();
    SLX.tmp.tcDraft = { title: '', body: '', topic: TC_TOPICS[0] };
    SLX.tmp.tcFeedQ = '';
    SLX.tmp.tcFeedTab = '发现';
    SLX.tcCloseLayer();
    toastOk('动态已发布，已出现在圈子顶部');
    SLX.render();
  };

  /* ---------- 帖子详情 + 评论 ---------- */
  SLX.tcOpenPost = function (pid) {
    const p = postById(pid);
    if (!p) { toastErr('动态不存在或已删除'); return; }
    SLX.tmp.tcOpenPid = pid;
    tcLayer(`<div id="tc-post-root">${tcPostDetailHTML(p)}</div>`);
  };
  function tcPostDetailHTML(p) {
    const liked = !!(state.tcFeedLikes || {})[p.id];
    const faved = !!(state.tcFeedFavs || {})[p.id];
    const followed = (state.tcFollowedAuthors || []).indexOf(p.author) >= 0;
    const comments = commentsOf(p.id);
    const authorAvatar = authorAvatarHTML(p, 'tc-pd-ava');
    return `
      <div class="tc-layer-nav">
        <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
        <div class="tc-nav-title">动态详情</div>
        <div class="tc-nav-right"></div>
      </div>
      <div class="tc-pd-body">
        <div class="tc-pd-head">
          ${authorAvatar}
          <div class="tc-pd-author">
            <b>${esc(p.author)}</b>
            <span>${esc(p.time || '')} · ${esc(p.city || '济宁')}</span>
          </div>
          <button class="tc-follow ${followed ? 'on' : ''}" onclick="SLX.tcFollowAuthor('${esc(p.author)}')">${followed ? '已关注' : '+ 关注'}</button>
        </div>
        <h2 class="tc-pd-title">${esc(p.title)}</h2>
        <div class="tc-pd-text">${esc(p.body || '').replace(/\n/g, '<br>')}</div>
        <div class="tc-pd-tags">${(p.tags || []).map(function (t) { return '<span class="tc-tag tc-tag-y">#' + esc(t) + '</span>'; }).join('')}</div>
        <div class="tc-pd-divider"></div>
        <div class="tc-pd-cm-title">共 ${comments.length} 条评论</div>
        <div id="tc-comment-list">
          ${comments.length ? comments.map(tcCommentHTML).join('') : '<p class="tc-pd-no-cm">还没有评论，来抢沙发吧～</p>'}
        </div>
      </div>
      <div class="tc-pd-bar">
        <div class="tc-pd-input">
          ${icon('edit', 17)}
          <input id="tc-comment-input" placeholder="说点什么…" onkeydown="if(event.key==='Enter')SLX.tcSendComment('${esc(p.id)}')">
        </div>
        <button class="tc-pd-act ${liked ? 'on' : ''}" onclick="SLX.tcToggleLike('${esc(p.id)}')">
          ${liked ? ti('heartfill', 21) : icon('heart', 21)}<b>${(p.likes || 0) + (liked ? 1 : 0)}</b>
        </button>
        <button class="tc-pd-act ${faved ? 'on' : ''}" onclick="SLX.tcFavPost('${esc(p.id)}')">
          ${faved ? ti('starfill', 21) : ti('star', 21)}<b>收藏</b>
        </button>
        <button class="tc-pd-send" onclick="SLX.tcSendComment('${esc(p.id)}')">发送</button>
      </div>`;
  }
  function tcCommentHTML(c) {
    return `
    <div class="tc-cm">
      ${avatar(c.avatar || (c.author || '?').slice(0, 1), 'tc-cm-ava', 0, c.color)}
      <div class="tc-cm-bd">
        <div class="tc-cm-name">${esc(c.author)}</div>
        <div class="tc-cm-text">${esc(c.text)}</div>
        <div class="tc-cm-time">${esc(c.time || '刚刚')}</div>
      </div>
    </div>`;
  }
  function tcRenderPostLayer(pid) {
    const root = document.getElementById('tc-post-root');
    const p = postById(pid);
    if (!root || !p) return;
    root.innerHTML = tcPostDetailHTML(p);
  }
  SLX.tcFollowAuthor = function (name) {
    state.tcFollowedAuthors = state.tcFollowedAuthors || [];
    const i = state.tcFollowedAuthors.indexOf(name);
    if (i >= 0) { state.tcFollowedAuthors.splice(i, 1); toast('已取消关注'); }
    else { state.tcFollowedAuthors.push(name); toastOk('已关注 ' + name); }
    save();
    if (SLX.tmp.tcOpenPid) tcRenderPostLayer(SLX.tmp.tcOpenPid);
  };
  SLX.tcSendComment = function (pid) {
    const el = document.getElementById('tc-comment-input');
    const text = (el && el.value || '').trim();
    if (!text) { toastErr('请输入评论内容'); return; }
    const me = state.tcProfile || {};
    state.tcPostComments = state.tcPostComments || {};
    if (!state.tcPostComments[pid]) state.tcPostComments[pid] = commentsOf(pid);
    state.tcPostComments[pid].push({
      author: me.name || TC_ME.name, avatar: (me.name || TC_ME.name).slice(0, 1),
      time: '刚刚', text: text
    });
    save();
    if (el) el.value = '';
    tcRenderPostLayer(pid);
    toastOk('评论已发布');
    setTimeout(function () { const body = document.querySelector('#tc-layer .tc-pd-body'); if (body) body.scrollTop = body.scrollHeight; }, 60);
  };

  /* ================= 推荐院校详情浮层（老师端内演示） ================= */
  SLX.tcOpenSchool = function (uid) {
    const u = SLX.uid(uid);
    if (!u) { toastErr('院校信息不存在'); return; }
    tcLayer(`
      <div class="tc-layer-nav">
        <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
        <div class="tc-nav-title">院校详情</div>
        <div class="tc-nav-right"></div>
      </div>
      <div class="tc-layer-body">
        <div class="tc-school-hero" style="background:${u.color || '#1A1A1A'}">
          <span class="tc-school-big">${esc(u.name.slice(0, 1))}</span>
          <div><b>${esc(u.name)}</b><p>${esc(u.en)}</p></div>
        </div>
        <div class="tc-school-stats">
          <div><b>QS ${u.qs}</b><span>世界排名</span></div>
          <div><b>${esc(u.country)}</b><span>国家/地区</span></div>
          <div><b>${esc(u.rate)}</b><span>录取率</span></div>
        </div>
        <section class="tc-card-box">
          <h3>院校简介</h3>
          <p>${esc(u.intro)}</p>
        </section>
        <section class="tc-card-box">
          <h3>申请信息</h3>
          <div class="tc-kv"><span>所在城市</span><b>${esc(u.city)}</b></div>
          <div class="tc-kv"><span>院校类型</span><b>${esc(u.type)}</b></div>
          <div class="tc-kv"><span>学费参考</span><b>${esc(u.tuition)}</b></div>
          <div class="tc-kv"><span>截止时间</span><b>${esc(u.deadline)}</b></div>
        </section>
        <div class="tc-school-actions">
          <button class="tc-btn tc-btn-ghost" onclick="SLX.tcCopySchool('${esc(u.id)}')">复制院校信息</button>
          <button class="tc-btn tc-btn-y" onclick="SLX.tcRecommendSchool('${esc(u.id)}')">推荐给学生</button>
        </div>
      </div>`);
  };
  SLX.tcCopySchool = function (uid) {
    const u = SLX.uid(uid);
    if (!u) return;
    copy(u.name + '（' + u.en + '）QS ' + u.qs + '，' + u.country + '，学费 ' + u.tuition);
  };
  SLX.tcRecommendSchool = function (uid) {
    state.tcRecommended = state.tcRecommended || [];
    if (state.tcRecommended.indexOf(uid) < 0) state.tcRecommended.unshift(uid);
    save();
    toastOk('已加入推荐列表，可在学生沟通中发送');
  };

  /* ================= B1.1 AI 小闪（教学助手） ================= */
  const TC_AI_BATCHES = [
    ['林小满目前的背景，帮我做一份学情分析', '家长问“雅思差 0.5 分要不要 gap”，给我一段沟通话术', '美英新联申的选校梯度应该怎么搭？'],
    ['文书初稿如何突出学生的科研经历？', '如何向家长解释申请风险与备选方案？', 'CS 方向科研背景提升有哪些具体路径？'],
    ['面试前一周的准备清单怎么列？', '如何给学生做选校定位复盘？', '推荐信沟通时，怎样请推荐人写出具体事例？']
  ];
  const TC_AI_CATS = [
    { label: '学情分析', q: '请根据学生的成绩与背景，生成一份学情分析报告。' },
    { label: '家长话术', q: '帮我写一段和家长沟通申请风险的话术，语气要专业且安抚。' },
    { label: '选校建议', q: '请按冲刺、稳妥、保底三档，给我一套选校建议框架。' },
    { label: '文书点评', q: '请给我一份文书点评维度清单和常见修改建议。' }
  ];
  SLX.tcAiMode = function (m) { SLX.tmp.tcAiMode = m; SLX.render(); };
  SLX.tcAiNew = function () {
    const chat = state.tcAiChat;
    const id = 'c' + Date.now();
    chat.sessions.unshift({ id: id, title: '新会话', updatedAt: '刚刚', msgs: [{ from: 'ai', time: hm(), text: '老师好，我是 AI 教学助手小闪，可帮您生成学情分析、家长话术、选校建议与文书思路。' }] });
    chat.currentId = id;
    save();
    SLX.tmp.tcAiMode = 'chat';
    SLX.render();
  };
  SLX.tcAiPickSession = function (id) {
    state.tcAiChat.currentId = id;
    save();
    SLX.tcCloseLayer();
    SLX.tmp.tcAiMode = 'chat';
    SLX.render();
  };
  SLX.tcAiDeleteSession = function (id) {
    confirm({
      title: '删除该会话？', text: '删除后对话记录将无法恢复。', okText: '删除', danger: true,
      onOk: function () {
        const chat = state.tcAiChat;
        chat.sessions = chat.sessions.filter(function (s) { return s.id !== id; });
        if (!chat.sessions.length) {
          chat.sessions.push({ id: 'c' + Date.now(), title: '教学助手', updatedAt: '刚刚', msgs: [] });
        }
        chat.currentId = chat.sessions[0].id;
        save();
        SLX.tcCloseLayer();
        SLX.tcAiHistory();
        SLX.render();
      }
    });
  };
  function aiCurrent() {
    const chat = state.tcAiChat;
    let s = chat.sessions.filter(function (x) { return x.id === chat.currentId; })[0];
    if (!s) { s = chat.sessions[0]; chat.currentId = s.id; }
    return s;
  }
  function aiReply(text) {
    if (/学情|成绩|背景|分析|GPA|雅思/.test(text)) {
      return '学情分析建议从四个维度展开：\n1. 学术：当前均分与排名、核心课程匹配度；\n2. 语言：雅思/托福小分与目标项目差距；\n3. 背景：科研、实习、竞赛与目标专业的相关性；\n4. 申请：院校梯度、截止时间与材料完成度。\n以林小满为例：均分 88、雅思 7.0、GPA 3.8，学术基础扎实，短板在科研产出，建议 12 月内补一段量化方向实习或科研，并在文书中用 STAR 结构呈现项目结果。';
    }
    if (/家长|话术|沟通|gap|安抚/.test(text)) {
      return '可以这样和家长说：\n“孩子目前的基础是够的，只差语言小分和科研经历这两块。我们有两个方案：一是 4-6 周集中冲分并同步推进文书，赶上英国首批和新加坡滚动录取；二是如果语言来不及，用半年时间补科研和实习，明年申请层级会更稳。无论哪条路，我们都会给出明确的时间节点和每周任务，您不用焦虑。”\n沟通时先共情、再给数据和 Plan B，避免只说“再等等”。';
    }
    if (/选校|院校|梯度|学校|国家/.test(text)) {
      return '建议按“冲刺 2 + 稳妥 3 + 保底 2”搭建梯度，并结合截止时间排序：\n· 冲刺：范德堡、NUS 等匹配度较高的项目；\n· 稳妥：英国 G5 部分项目、港校相关专业；\n· 保底：澳加及英国滚动录取院校。\n联申时注意不同国家的文书差异：美国重活动与成长，英国重学术动机与专业匹配，新加坡/香港看重院校背景与量化成绩。';
    }
    if (/文书|PS|个人陈述|essay/.test(text)) {
      return '文书点评可按五个维度：\n1. 主线：是否有清晰的专业动机与成长曲线；\n2. 证据：每个经历是否有具体动作和量化结果；\n3. 匹配：课程、科研与目标项目是否对应；\n4. 逻辑：段落之间是否递进，避免简历复述；\n5. 语言：是否符合学术写作规范、有无语法与拼写问题。\n建议让学生先列出 3 个高光经历，再逐段打磨。';
    }
    if (/面试/.test(text)) {
      return '面试准备建议：\n1. 复盘简历与文书中的每个项目，准备“你做了什么、难点、结果”的 90 秒陈述；\n2. 模拟高频问题：为什么选这个专业/学校、职业规划、失败经历；\n3. 准备 2-3 个向面试官提问的问题；\n4. 提前测试设备与网络，着装整洁，控制答题时长。\n可安排 2 轮全真模拟并录像复盘。';
    }
    return '收到。作为教学助手，我可以继续帮您：\n· 生成某个学生的学情分析与提升计划；\n· 起草家长沟通、催材料、面试反馈等话术；\n· 输出选校梯度、文书点评维度与面试清单。\n您可以直接告诉我学生情况或具体场景。';
  }
  SLX.tcAiAsk = function (q) { SLX.tmp.tcAiMode = 'chat'; SLX.tcAiSend(q); };
  SLX.tcAiSend = function (pre) {
    const el = document.getElementById('tc-ai-input');
    const text = (pre || (el && el.value) || '').trim();
    if (!text) { toastErr('请输入内容'); return; }
    const s = aiCurrent();
    s.msgs.push({ from: 'me', text: text, time: hm() });
    s.title = text.slice(0, 14);
    s.updatedAt = '刚刚';
    if (el) el.value = '';
    save();
    SLX.render();
    setTimeout(function () {
      s.msgs.push({ from: 'ai', text: aiReply(text), time: hm() });
      save();
      SLX.render();
      setTimeout(function () { window.scrollTo(0, document.body.scrollHeight); }, 40);
    }, 650);
    setTimeout(function () { window.scrollTo(0, document.body.scrollHeight); }, 40);
  };
  SLX.tcAiHistory = function () {
    const sessions = state.tcAiChat.sessions;
    const rows = sessions.map(function (s) {
      return `<button class="tc-ai-hist-item" onclick="SLX.tcAiPickSession('${esc(s.id)}')">
        <div class="tc-ai-hist-t"><b>${esc(s.title)}</b><span>${esc(s.updatedAt)}</span></div>
        <p>${esc((s.msgs[s.msgs.length - 1] || {}).text || '暂无消息')}</p>
        <em onclick="event.stopPropagation();SLX.tcAiDeleteSession('${esc(s.id)}')">删除</em>
      </button>`;
    }).join('');
    modal(`
      <div class="tc-modal-head"><b>历史会话</b><button class="tc-modal-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
      <div class="tc-ai-hist-list">
        ${rows || '<p class="tc-search-empty">暂无历史会话</p>'}
      </div>
      <button class="tc-btn tc-btn-y tc-btn-block" onclick="SLX.closeModal();SLX.tcAiNew()">+ 新建会话</button>`, { sheet: true });
  };
  SLX.tcAiSearch = function () {
    modal(`
      <div class="tc-modal-head"><b>搜索对话</b><button class="tc-modal-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
      <div class="tc-searchbar tc-modal-search">
        ${icon('search', 18)}
        <input id="tc-ai-search-input" placeholder="搜索历史对话内容" oninput="SLX.tcAiSearchInput(this.value)">
      </div>
      <div id="tc-ai-search-results" class="tc-ai-hist-list"></div>`, { sheet: true });
  };
  SLX.tcAiSearchInput = function (v) {
    const q = (v || '').trim().toLowerCase();
    const box = document.getElementById('tc-ai-search-results');
    if (!box) return;
    if (!q) { box.innerHTML = '<p class="tc-search-empty">输入关键词搜索</p>'; return; }
    const hits = [];
    state.tcAiChat.sessions.forEach(function (s) {
      s.msgs.forEach(function (m) {
        if ((m.text || '').toLowerCase().indexOf(q) >= 0) hits.push({ s: s, m: m });
      });
    });
    box.innerHTML = hits.length ? hits.slice(0, 20).map(function (h) {
      return `<button class="tc-ai-hist-item" onclick="SLX.tcAiPickSession('${esc(h.s.id)}')">
        <div class="tc-ai-hist-t"><b>${esc(h.s.title)}</b><span>${esc(h.m.time || '')}</span></div>
        <p>${esc(h.m.text.slice(0, 80))}</p></button>`;
    }).join('') : emptyHTML({ title: '没有匹配的对话', desc: '换个关键词试试' });
  };

  function aiHomeHTML() {
    const batch = TC_AI_BATCHES[SLX.tmp.tcAiBatch || 0];
    return `
    <div class="tc-ai-home">
      <div class="tc-ai-hero">
        <div class="tc-ai-ht">
          <div><h1>AI小闪问问</h1><p>剩余：8000字可用</p></div>
          <div class="tc-ai-hr">
            <button onclick="SLX.tcAiSearch()">${icon('search', 23)}<span>搜索</span></button>
            <button onclick="SLX.tcAiHistory()">${icon('clock', 23)}<span>历史</span></button>
          </div>
        </div>
      </div>
      <div class="tc-ai-panel">
        <div class="tc-ai-welcome">
          <img src="${img('so-ai-robot')}" alt="AI小闪">
          <div><b>Hi，我是教学助手小闪～</b><p>学情分析、家长话术、选校建议，都可以问我</p></div>
        </div>
        <div class="tc-ai-input">
          <input id="tc-ai-input" placeholder="点击输入聊天内容" onkeydown="if(event.key==='Enter')SLX.tcAiSend()">
          <button onclick="SLX.tcAiSend()" aria-label="发送">${icon('send', 20)}</button>
        </div>
        <div class="tc-ai-cats">
          ${TC_AI_CATS.map(function (c) { return `<button onclick="SLX.tcAiAsk('${esc(c.q)}')">${esc(c.label)}</button>`; }).join('')}
        </div>
      </div>
      <div class="tc-ai-askcard">
        <div class="tc-ai-ask-h"><b>猜你想问</b>
          <button onclick="SLX.tcAiBatch()">换一批 ${icon('right', 15)}</button>
        </div>
        <div class="tc-ai-ask-b">
          ${batch.map(function (q, i) {
            return `<div class="tc-ask-row" onclick="SLX.tcAiAsk('${esc(q)}')">
              <span class="tc-ask-no">0${i + 1}</span><b>${esc(q)}</b></div>`;
          }).join('')}
        </div>
      </div>
      <div class="tc-ai-rec">
        <h2>AI推荐学校<span class="tc-spark"></span></h2>
        ${TC_AI_SCHOOLS.map(function (s) {
          const u = SLX.uid(s.uid);
          if (!u) return '';
          return `<button class="tc-ai-school" onclick="SLX.tcOpenSchool('${s.uid}')">
            ${SLX.uniLogo(u, 'tc-ai-logo')}
            <div class="tc-ai-school-main">
              <b>${esc(u.name)}</b>
              <p class="tc-ai-en">${esc(u.en)}</p>
              <div class="tc-ai-tags">
                <span class="tc-tag-dark">世界</span><em>世界综合排名：${esc(s.world)}</em>
                <span class="tc-tag-y">区域</span><em>美国综合排名：${esc(s.region)}</em>
              </div>
            </div>
            ${icon('right', 20)}
          </button>`;
        }).join('')}
      </div>
      <div class="tc-ai-bottom"></div>
    </div>`;
  }
  SLX.tcAiBatch = function () { SLX.tmp.tcAiBatch = ((SLX.tmp.tcAiBatch || 0) + 1) % TC_AI_BATCHES.length; SLX.render(); };

  function aiChatHTML() {
    const s = aiCurrent();
    return `
    <div class="tc-ai-chat">
      <div class="tc-ai-nav">
        <button class="tc-iconbtn" onclick="SLX.tcAiMode('home')">${icon('back', 23)}</button>
        <img class="tc-ai-navava" src="${img('so-ai-robot')}" alt="">
        <b>AI教学助手</b>
        <span class="grow"></span>
        <button class="tc-iconbtn" aria-label="历史" onclick="SLX.tcAiHistory()">${icon('clock', 21)}</button>
        <button class="tc-iconbtn" aria-label="新建" onclick="SLX.tcAiNew()">${icon('plus', 22)}</button>
      </div>
      <div class="tc-ai-msgs" id="tc-ai-msgs">
        ${s.msgs.map(function (m) {
          if (m.from === 'me') return `<div class="tc-aim me"><div class="tc-aib">${esc(m.text).replace(/\n/g, '<br>')}</div></div>`;
          return `<div class="tc-aim ai"><img src="${img('so-ai-robot')}" alt=""><div class="tc-aib">${esc(m.text).replace(/\n/g, '<br>')}</div></div>`;
        }).join('')}
      </div>
      <div class="tc-ai-quick">
        ${TC_AI_CATS.slice(0, 3).map(function (c) { return `<button onclick="SLX.tcAiAsk('${esc(c.q)}')">${esc(c.label)}</button>`; }).join('')}
      </div>
      <div class="tc-ai-bar">
        <input id="tc-ai-input" placeholder="输入学情分析 / 话术 / 选校问题…" onkeydown="if(event.key==='Enter')SLX.tcAiSend()">
        <button onclick="SLX.tcAiSend()" aria-label="发送">${icon('send', 20)}</button>
      </div>
    </div>`;
  }

  SLX.views['teacher/ai'] = function () {
    if (!isVerified()) return guideHTML('wait');
    return SLX.tmp.tcAiMode === 'chat' ? aiChatHTML() : aiHomeHTML();
  };

  /* ================= B2. 学生档案详情（teacher/student/:id） ================= */
  function followsOf(key) {
    if (!state.tcFollows[key]) {
      state.tcFollows[key] = (TC_FOLLOWUPS[key] || []).map(function (x) { return Object.assign({}, x); });
    }
    return state.tcFollows[key];
  }
  SLX.views['teacher/student/:id'] = function (params) {
    if (!isVerified()) return guideHTML();
    const id = params.id;
    const p = personOf(id);
    if (!p || (!p.raw && !(TD.students || []).some(function (x) { return x.id === id; }))) {
      return `<div class="tc-page">${SLX.nav('学生详情')}
        <div class="tc-empty"><p>未找到该学生档案</p>
        <button class="tc-btn tc-btn-y" onclick="SLX.go('teacher/students')">返回学生列表</button></div></div>`;
    }
    const fkey = chatKey(id);
    const records = followsOf(fkey);
    const apptId = p.raw ? p.raw.id : (/^s(\d+)$/.test(id) && appts()[+id.slice(1) - 1] ? appts()[+id.slice(1) - 1].id : '');
    return `
    <div class="tc-page tc-detail">
      ${SLX.nav('学生档案')}
      <div class="tc-detail-body">
        <section class="tc-profile-card">
          <div class="tc-stu-top">
            ${avatar(p.av, 'tc-avatar-xl', 0)}
            <div class="tc-stu-info">
              <div class="tc-stu-name-row">
                <b class="tc-name-lg">${esc(p.name)}</b>
                <span class="tc-tag ${STATUS_CLS[p.stage] || 'tc-tag-y'}">${esc(p.stage)}</span>
              </div>
              <div class="tc-stu-sub">${esc(p.sub)}</div>
              <div class="tc-stu-sub">目标：${esc(p.target || '待完善')}</div>
            </div>
          </div>
          <div class="tc-divider"></div>
          <div class="tc-kv"><span>当前阶段</span><b>${esc(p.stage || '—')}</b></div>
          <div class="tc-kv"><span>申请进度</span><b>${p.progress}%</b></div>
          <div class="tc-bar tc-bar-lg"><i style="width:${p.progress}%"></i></div>
          <div class="tc-kv"><span>下次安排</span><b>${esc(p.next || '待安排')}</b></div>
          ${apptId ? `<button class="tc-link-btn" onclick="SLX.go('teacher/appt/${apptId}')">查看完整预约表单与处理进度 ${icon('right', 14)}</button>` : ''}
        </section>

        <section class="tc-timeline-card">
          <h3 class="tc-sec-title">跟进记录（${records.length}）</h3>
          <div class="tc-timeline">
            ${records.length ? records.map(function (r, i) {
              return `
              <div class="tc-tl-item ${i < records.length - 1 ? 'is-last' : ''}">
                <span class="tc-tl-dot"></span>
                <div class="tc-tl-body">
                  <div class="tc-tl-time">${esc(r.time)}</div>
                  <div class="tc-tl-text">${esc(r.text)}</div>
                </div>
              </div>`;
            }).join('') : '<p class="tc-pd-no-cm">暂无跟进记录，点击下方按钮添加。</p>'}
          </div>
        </section>

        <div class="tc-actions">
          <button class="tc-btn tc-btn-ghost" onclick="SLX.tcOpenFollow('${esc(fkey)}','${esc(p.name)}')">${icon('edit', 17)} 记录跟进</button>
          <button class="tc-btn tc-btn-y" onclick="SLX.tcContact('${esc(fkey)}')">${icon('chat', 17)} 联系学生</button>
        </div>
      </div>
    </div>`;
  };

  SLX.tcOpenFollow = function (key, name) {
    tcLayer(`
      <div class="tc-layer-nav">
        <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
        <div class="tc-nav-title">记录跟进</div>
        <div class="tc-nav-right"></div>
      </div>
      <div class="tc-layer-body">
        <div class="tc-follow-who">${avatar((name || '?').slice(0, 1), '', 0)}<div><b>${esc(name)}</b><span>跟进内容将同步到学生档案时间线</span></div></div>
        <textarea id="tc-follow-text" class="tc-textarea tc-follow-input" rows="6" maxlength="500" placeholder="记录本次沟通要点、学生诉求、下一步动作与时间节点…"></textarea>
        <div class="tc-follow-quick">
          ${['已电话沟通，学生意向明确', '已发送文书修改建议', '已约下次面谈时间'].map(function (t) {
            return `<button class="tc-chip" onclick="document.getElementById('tc-follow-text').value='${t}';document.getElementById('tc-follow-text').focus()">${t}</button>`;
          }).join('')}
        </div>
        <button class="tc-btn tc-btn-y tc-btn-block" onclick="SLX.tcSaveFollow('${esc(key)}')">保存跟进记录</button>
      </div>`);
  };
  SLX.tcSaveFollow = function (key) {
    const el = document.getElementById('tc-follow-text');
    const text = (el && el.value || '').trim();
    if (!text) { toastErr('请填写跟进内容'); return; }
    state.tcFollows = state.tcFollows || {};
    if (!Array.isArray(state.tcFollows[key])) state.tcFollows[key] = [];
    state.tcFollows[key].unshift({ time: nowText(), text: text });
    save();
    SLX.tcCloseLayer();
    toastOk('跟进记录已保存');
    SLX.render();
  };

  /* ================= B3. 消息列表 + 会话 ================= */
  function chatMsgs(key) {
    if (!state.tcChatExtra[key]) {
      const seed = TC_MSGS[key] || { last: '你好，我是你的留学规划老师，有任何问题都可以在这里留言。', time: '昨天' };
      state.tcChatExtra[key] = [
        { from: 'other', text: seed.last, time: seed.time.replace(/^(昨天|周一|周二|周三|周四|周五|周六|周日)/, function () { return ''; }).trim() || '昨天' }
      ];
      save();
    }
    return state.tcChatExtra[key];
  }
  function chatLast(key) {
    const arr = chatMsgs(key);
    const last = arr[arr.length - 1];
    return last ? last.text : '暂无消息';
  }
  function tcScrollChat() {
    const b = document.getElementById('tc-chat-body');
    if (b) b.scrollTop = b.scrollHeight;
  }
  SLX.views['teacher/messages'] = function () {
    if (!isVerified()) return guideHTML();
    const q = (SLX.tmp.tcMsgQ || '').trim().toLowerCase();
    const rows = appts().map(function (a, i) {
      const key = a.id;
      const unread = (state.tcChatUnread || {})[key] || 0;
      return { a: a, i: i, key: key, unread: unread };
    }).filter(function (x) {
      if (!q) return true;
      return (x.a.name + x.a.school + chatLast(x.key)).toLowerCase().indexOf(q) >= 0;
    });
    const totalUnread = appts().reduce(function (n, a) { return n + ((state.tcChatUnread || {})[a.id] || 0); }, 0);
    return `
    <div class="tc-page tc-msg-page">
      <header class="tc-msg-head">
        <h1 class="tc-h1">消息</h1>
        <span class="tc-msg-sub">${totalUnread ? totalUnread + ' 条未读消息' : '学生咨询与沟通记录'}</span>
        <div class="tc-search tc-msg-search">
          ${icon('search', 18)}
          <input id="tc-msg-q" placeholder="搜索学生 / 消息内容" value="${esc(SLX.tmp.tcMsgQ || '')}" oninput="SLX.tcMsgFilter(this.value)">
        </div>
      </header>
      <div class="tc-msg-list">
        ${rows.length ? rows.map(function (x) {
          const a = x.a;
          return `
          <button class="tc-msg-row" onclick="SLX.go('teacher/chat/${a.id}')">
            ${avatar(a.av, 'tc-avatar-lg', x.i)}
            <div class="tc-msg-body">
              <div class="tc-msg-top">
                <b>${esc(a.name)}</b>
                <span class="tc-msg-time">${esc((chatMsgs(a.id)[chatMsgs(a.id).length - 1] || {}).time || '')}</span>
              </div>
              <div class="tc-msg-bottom">
                <span class="ellipsis">${esc(chatLast(a.id))}</span>
                ${x.unread ? '<i class="tc-badge">' + x.unread + '</i>' : ''}
              </div>
            </div>
          </button>`;
        }).join('') : emptyHTML({ icon: 'message', title: '没有匹配的会话', desc: '换个关键词试试' })}
      </div>
    </div>`;
  };
  SLX.tcMsgFilter = function (v) {
    SLX.tmp.tcMsgQ = v;
    const q = (v || '').trim().toLowerCase();
    document.querySelectorAll('.tc-msg-row').forEach(function (node) {
      const hay = (node.textContent || '').toLowerCase();
      node.style.display = (!q || hay.indexOf(q) >= 0) ? '' : 'none';
    });
  };

  // 会话页（teacher/chat/:id）
  SLX.views['teacher/chat/:id'] = function (params) {
    if (!isVerified()) return guideHTML();
    const key = decodeURIComponent(params.id || '');
    const p = personOf(key);
    const msgs = chatMsgs(key);
    // 进入会话清除未读
    if ((state.tcChatUnread || {})[key]) {
      state.tcChatUnread[key] = 0; save();
    }
    SLX.afterRender = function () { setTimeout(tcScrollChat, 60); };
    return `
    <div class="tc-chat-page">
      <div class="tc-chat-nav">
        <button class="tc-iconbtn" onclick="SLX.back()">${icon('back', 24)}</button>
        ${avatar(p.av, 'tc-chat-ava', 0)}
        <div class="tc-chat-title"><b>${esc(p.name)}</b><span>${esc(p.sub || '学生')}</span></div>
        <button class="tc-iconbtn" aria-label="档案" onclick="SLX.go('teacher/student/${key}')">${ti('idcard', 21)}</button>
      </div>
      <div class="tc-chat-body" id="tc-chat-body">
        <div class="tc-chat-tip">以上是历史消息，发送后会自动保存在本机</div>
        ${msgs.map(function (m) {
          if (m.from === 'me') {
            return `<div class="tc-bubble me"><div class="tc-bb">${esc(m.text).replace(/\n/g, '<br>')}</div></div>`;
          }
          return `<div class="tc-bubble other">${avatar(p.av, 'tc-bb-ava', 0)}<div class="tc-bb">${esc(m.text).replace(/\n/g, '<br>')}</div></div>`;
        }).join('')}
      </div>
      <div class="tc-chat-bar">
        <input id="tc-chat-input" placeholder="输入消息…" onkeydown="if(event.key==='Enter')SLX.tcSendChat('${esc(key)}')">
        <button class="tc-chat-send" onclick="SLX.tcSendChat('${esc(key)}')">${icon('send', 19)}</button>
      </div>
    </div>`;
  };
  SLX.tcSendChat = function (key) {
    const el = document.getElementById('tc-chat-input');
    const text = (el && el.value || '').trim();
    if (!text) { toastErr('请输入消息内容'); return; }
    state.tcChatExtra[key] = chatMsgs(key);
    state.tcChatExtra[key].push({ from: 'me', text: text, time: hm() });
    if (el) el.value = '';
    save();
    SLX.render();
    setTimeout(tcScrollChat, 60);
    setTimeout(function () {
      const replies = [
        '好的老师，我整理一下资料稍后发您。',
        '收到，我按您说的修改文书。',
        '谢谢老师，这个时间安排我没问题。',
        '明白，我先把语言成绩考出来再约下次沟通。'
      ];
      state.tcChatExtra[key].push({ from: 'other', text: replies[Math.floor(Math.random() * replies.length)], time: hm() });
      save();
      SLX.render();
      setTimeout(tcScrollChat, 60);
    }, 900);
  };

  /* ================= B4. 我的（7-5-1） ================= */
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
    const cert = state.tcCert || {};
    const name = p.name || TC_ME.name;
    const verified = isVerified();
    const settings = state.tcSettings || {};
    return `
    <div class="tc-me-page">
      <header class="tc-me-head">
        <div class="tc-me-top">
          <button class="tc-iconbtn" aria-label="扫一扫" onclick="SLX.tcOpenScan()">${ti('scan', 24)}</button>
          <div class="tc-me-top-actions">
            <button class="tc-iconbtn" aria-label="客服" onclick="SLX.tcOpenService()">${ti('headset', 24)}</button>
            <button class="tc-iconbtn" aria-label="设置" onclick="SLX.tcOpenSettings()">${ti('hexset', 24)}</button>
            <button class="tc-iconbtn" aria-label="消息" onclick="SLX.go('teacher/messages')">${ti('chatdots', 24)}</button>
          </div>
        </div>
        <div class="tc-me-profile" onclick="SLX.tcOpenProfile()">
          <img class="tc-me-avatar" src="${img(TC_ME.avatar)}" alt="">
          <div class="tc-me-id">
            <div class="tc-me-name">${esc(name)}${verified ? '<i class="tc-vbadge">' + icon('check', 11) + '</i>' : ''}</div>
            <div class="tc-me-fans">关注 ${TC_ME.following}　粉丝 ${TC_ME.followers}</div>
          </div>
          <button class="tc-me-home" onclick="event.stopPropagation();SLX.tcOpenProfile()">个人主页 ${icon('right', 16)}</button>
        </div>
      </header>

      <section class="tc-me-card">
        ${meCell('calendar', '我的日程', "SLX.tcOpenSchedule()", '<span class="tc-me-extra">' + (state.tcSchedule.filter(function (s) { return s.status === '待开始'; }).length) + ' 个待开始</span>')}
        ${meCell('star', '学员评价', "SLX.tcOpenReviews()", '<span class="tc-me-extra">' + (state.tcReviews.length) + ' 条</span>')}
        ${meCell('idcard', '基本资料', "SLX.tcOpenCert('profile')")}
        ${meCell('idcard', '认证中心', "SLX.tcOpenCert('center')", verified ? '<span class="tc-me-cert">已认证</span>' : '<span class="tc-me-cert tc-me-cert-go">去认证</span>')}
        ${meCell('inbox', '邀请好友', "SLX.tcCopyInvite()")}
        ${meCell('hexset', '账号设置', "SLX.tcOpenSettings()")}
        ${meCell('infoy', '关于我们', "SLX.tcOpenCert('about')")}
      </section>

      <section class="tc-preview">
        <div class="tc-preview-head">
          <b>原型演示 · 预览身份</b>
          <span>切换老师端未认证 / 已认证两种状态</span>
        </div>
        <div class="tc-preview-seg" role="tablist">
          <button class="tc-preview-opt ${!verified ? 'on' : ''}" data-verified="0" onclick="SLX.tcSetVerified(false)">未认证引导</button>
          <button class="tc-preview-opt ${verified ? 'on' : ''}" data-verified="1" onclick="SLX.tcSetVerified(true)">已认证</button>
        </div>
        <div class="tc-preview-foot">
          <span>「我的学生」数据被改乱后可一键恢复 7 条种子预约</span>
          <button class="tc-preview-reset" onclick="SLX.tcResetAppts()">重置演示数据</button>
        </div>
        <div class="tc-preview-foot tc-preview-foot-all">
          <span>清空本机全部演示数据（登录态、帖子、会话、认证等）并回到登录页</span>
          <button class="tc-preview-reset tc-preview-reset-all" onclick="SLX.resetDemo()">重置全部数据</button>
        </div>
      </section>

      <div class="tc-me-actions">
        <button class="tc-btn tc-btn-y tc-btn-block" onclick="SLX.tcSwitchStudent()">${icon('users', 18)} 切换回学生身份</button>
        <button class="tc-btn tc-btn-ghost tc-btn-block tc-logout" onclick="SLX.tcLogoutConfirm()">${icon('logout', 18)} 退出登录</button>
      </div>
      <div class="tc-me-version">闪留学老师端 · 演示版 V1.0</div>
    </div>`;
  };

  // 个人主页资料卡
  SLX.tcOpenProfile = function () {
    const p = state.tcProfile || {};
    const cert = state.tcCert || {};
    const verified = isVerified();
    const name = p.name || TC_ME.name;
    tcLayer(`
      <div class="tc-layer-nav">
        <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
        <div class="tc-nav-title">个人主页</div>
        <div class="tc-nav-right"></div>
      </div>
      <div class="tc-layer-body">
        <div class="tc-profile-hero">
          <img class="tc-profile-ava" src="${img(TC_ME.avatar)}" alt="">
          <div>
            <b>${esc(name)}${verified ? '<i class="tc-vbadge">' + icon('check', 11) + '</i>' : ''}</b>
            <p>${esc(cert.title || '资深留学规划师')} · ${esc(cert.org || '留学咨询机构')}</p>
            <span class="tc-profile-cert ${verified ? 'on' : ''}">${verified ? '已完成教师实名认证' : '尚未完成认证'}</span>
          </div>
        </div>
        <div class="tc-profile-stats">
          <div><b>${(state.tcAppts || []).length + 128}</b><span>累计学生</span></div>
          <div><b>4.9</b><span>学员评分</span></div>
          <div><b>${cert.years || '6 年'}</b><span>从业年限</span></div>
        </div>
        <section class="tc-card-box">
          <h3>擅长方向</h3>
          <div class="tc-profile-tags">
            <span class="tc-tag tc-tag-y">${esc(cert.stage || '硕士申请')}</span>
            <span class="tc-tag tc-tag-o">${esc(cert.schools || '美国名校')}</span>
            <span class="tc-tag tc-tag-g">${esc(cert.business || '全程规划')}</span>
          </div>
          <p class="tc-profile-intro">${esc(cert.intro || '暂无个人介绍，可在基本资料中完善。')}</p>
        </section>
        <div class="tc-school-actions">
          <button class="tc-btn tc-btn-ghost" onclick="SLX.tcCloseLayer();SLX.tcOpenCert('profile')">编辑基本资料</button>
          <button class="tc-btn tc-btn-y" onclick="SLX.tcCloseLayer();SLX.tcOpenCert('center')">${verified ? '查看认证状态' : '去认证'}</button>
        </div>
      </div>`);
  };

  // 我的日程
  SLX.tcOpenSchedule = function () {
    const list = state.tcSchedule || [];
    tcLayer(`
      <div class="tc-layer-nav">
        <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
        <div class="tc-nav-title">我的日程</div>
        <div class="tc-nav-right"></div>
      </div>
      <div class="tc-layer-body">
        ${list.length ? list.map(function (s) {
          const done = s.status === '已完成';
          return `<div class="tc-sched ${done ? 'done' : ''}">
            <div class="tc-sched-date"><b>${esc(s.date.split(' ')[0])}</b><span>${esc(s.date.split(' ')[1] || '')}</span></div>
            <div class="tc-sched-main">
              <div class="tc-sched-top"><b>${esc(s.time)} · ${esc(s.name)}</b><span class="tc-sched-status ${done ? 'is-done' : ''}">${esc(s.status)}</span></div>
              <p>${esc(s.type)}</p>
              <span class="tc-sched-place">${icon('pin', 13)} ${esc(s.place)}</span>
              ${!done ? `<button class="tc-btn-mini" onclick="SLX.tcDoneSchedule('${esc(s.id)}')">标记已完成</button>` : ''}
            </div>
          </div>`;
        }).join('') : emptyHTML({ title: '暂无日程', desc: '新的预约确认后会同步到这里' })}
      </div>`);
  };
  SLX.tcDoneSchedule = function (id) {
    const s = (state.tcSchedule || []).filter(function (x) { return x.id === id; })[0];
    if (!s) return;
    s.status = '已完成'; save();
    toastOk('已标记完成');
    SLX.tcOpenSchedule();
  };

  // 学员评价
  SLX.tcOpenReviews = function () {
    const list = state.tcReviews || [];
    tcLayer(`
      <div class="tc-layer-nav">
        <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
        <div class="tc-nav-title">学员评价（${list.length}）</div>
        <div class="tc-nav-right"></div>
      </div>
      <div class="tc-layer-body">
        ${list.map(function (r) {
          return `<div class="tc-review">
            <div class="tc-review-top">
              <b>${esc(r.student)}</b>
              <span class="tc-stars">${[1, 2, 3, 4, 5].map(function (n) { return '<span class="' + (n <= r.rating ? 'on' : 'off') + '">' + ti('starfill', 14) + '</span>'; }).join('')}</span>
              <time>${esc(r.time)}</time>
            </div>
            <p>${esc(r.text)}</p>
          </div>`;
        }).join('')}
        <button class="tc-btn tc-btn-y tc-btn-block" onclick="SLX.tcOpenReviewForm()">写一条学员评价</button>
      </div>`);
  };
  SLX.tcOpenReviewForm = function () {
    const students = appts();
    SLX.tmp.tcReview = { student: students[0] ? students[0].name : '林小满', rating: 5, text: '' };
    tcLayer(`
      <div class="tc-layer-nav">
        <button class="tc-nav-back" onclick="SLX.tcOpenReviews()">${icon('back', 24)}</button>
        <div class="tc-nav-title">写评价</div>
        <div class="tc-nav-right"></div>
      </div>
      <div class="tc-layer-body">
        <div class="tc-form-card">
          <button class="tc-form-row tc-form-select" onclick="SLX.tcPickReviewStudent()">
            <label>学生</label>
            <span class="tc-form-val" id="tc-review-student">${esc(SLX.tmp.tcReview.student)}</span>${icon('right', 16)}
          </button>
          <div class="tc-form-row">
            <label>评分</label>
            <span class="tc-rate" id="tc-review-rate">
              ${[1, 2, 3, 4, 5].map(function (n) { return `<button type="button" onclick="SLX.tcSetRating(${n})">${ti('starfill', 22)}</button>`; }).join('')}
            </span>
          </div>
        </div>
        <textarea id="tc-review-text" class="tc-textarea tc-follow-input" rows="5" maxlength="300" placeholder="记录本次服务的收获与评价…" oninput="SLX.tcReviewInput(this.value)"></textarea>
        <button class="tc-btn tc-btn-y tc-btn-block" onclick="SLX.tcSubmitReview()">提交评价</button>
      </div>`);
    SLX.tcRenderRating();
  };
  SLX.tcPickReviewStudent = function () {
    const names = appts().map(function (a) { return a.name; });
    sheet({
      title: '选择学生',
      items: names.map(function (n) { return { label: n, active: n === SLX.tmp.tcReview.student, onClick: function () { SLX.tmp.tcReview.student = n; const el = document.getElementById('tc-review-student'); if (el) el.textContent = n; } }; })
    });
  };
  SLX.tcSetRating = function (n) { SLX.tmp.tcReview.rating = n; SLX.tcRenderRating(); };
  SLX.tcRenderRating = function () {
    const box = document.getElementById('tc-review-rate');
    if (!box) return;
    box.querySelectorAll('button').forEach(function (b, i) { b.classList.toggle('on', i < SLX.tmp.tcReview.rating); });
  };
  SLX.tcReviewInput = function (v) { SLX.tmp.tcReview.text = v; };
  SLX.tcSubmitReview = function () {
    const r = SLX.tmp.tcReview || {};
    let text = (r.text || '').trim();
    if (!text) {
      const ta = document.getElementById('tc-review-text');
      if (ta) text = (ta.value || '').trim();
    }
    if (!text) { toastErr('请填写评价内容'); return; }
    r.text = text;
    state.tcReviews = state.tcReviews || [];
    state.tcReviews.unshift({ id: 'rv' + Date.now(), student: r.student, rating: r.rating, time: nowText().slice(0, 10), text: text });
    save();
    toastOk('评价已提交');
    SLX.tcOpenReviews();
  };

  // 邀请好友
  SLX.tcCopyInvite = function () {
    copy('https://slx.study/invite?u=tc8899&from=teacher', '邀请链接已复制，快去分享给同行老师吧');
  };

  // 扫一扫（模拟）
  SLX.tcOpenScan = function () {
    modal(`
      <div class="tc-scan">
        <div class="tc-scan-box"><i></i><span class="tc-scan-line"></span></div>
        <b>将二维码放入框内</b>
        <p>演示环境：1.5 秒后自动识别</p>
      </div>`, { center: true, maskClose: false });
    setTimeout(function () {
      SLX.closeModal();
      toastOk('扫描成功：已识别老师身份二维码');
    }, 1500);
  };

  // 客服
  SLX.tcOpenService = function () {
    tcLayer(`
      <div class="tc-layer-nav">
        <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
        <div class="tc-nav-title">客服与帮助</div>
        <div class="tc-nav-right"></div>
      </div>
      <div class="tc-layer-body">
        <section class="tc-card-box">
          <div class="tc-kv"><span>客服电话</span><b>18953733669</b></div>
          <div class="tc-kv"><span>服务时间</span><b>工作日 9:00-17:00</b></div>
          <div class="tc-kv"><span>企业微信</span><b>slx-teacher-service</b></div>
        </section>
        <button class="tc-btn tc-btn-y tc-btn-block" onclick="SLX.copy('18953733669','客服电话已复制')">复制客服电话</button>
        <button class="tc-btn tc-btn-ghost tc-btn-block" style="margin-top:10px" onclick="SLX.tcOpenCert('about')">查看关于我们</button>
      </div>`);
  };

  // 账号设置
  SLX.tcOpenSettings = function () {
    const s = state.tcSettings || {};
    tcLayer(`
      <div class="tc-layer-nav">
        <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
        <div class="tc-nav-title">账号设置</div>
        <div class="tc-nav-right"></div>
      </div>
      <div class="tc-layer-body">
        <section class="tc-form-card">
          <div class="tc-set-row">
            <div><b>消息通知</b><span>预约、留言与系统通知</span></div>
            <button class="tc-switch ${s.notify ? 'on' : ''}" data-k="notify" onclick="SLX.tcToggleSetting('notify',this)"><i></i></button>
          </div>
          <div class="tc-set-row">
            <div><b>提示音</b><span>新消息时播放提示音</span></div>
            <button class="tc-switch ${s.sound ? 'on' : ''}" data-k="sound" onclick="SLX.tcToggleSetting('sound',this)"><i></i></button>
          </div>
          <div class="tc-set-row">
            <div><b>隐私保护</b><span>隐藏手机号与个人资料</span></div>
            <button class="tc-switch ${s.privacy ? 'on' : ''}" data-k="privacy" onclick="SLX.tcToggleSetting('privacy',this)"><i></i></button>
          </div>
        </section>
        <section class="tc-form-card tc-mt16">
          <button class="tc-form-row tc-form-select" onclick="SLX.tcClearCache()"><label>清理缓存</label><span class="tc-form-val">${SLX.tcCacheSize()} KB</span>${icon('right', 16)}</button>
          <button class="tc-form-row tc-form-select" onclick="SLX.tcOpenAgreement('privacy')"><label>隐私政策</label>${icon('right', 16)}</button>
          <button class="tc-form-row tc-form-select" onclick="SLX.tcOpenAgreement('user')"><label>用户协议</label>${icon('right', 16)}</button>
        </section>
        <button class="tc-btn tc-btn-ghost tc-btn-block tc-logout" style="margin-top:18px" onclick="SLX.tcLogoutConfirm()">退出登录</button>
      </div>`);
  };
  SLX.tcToggleSetting = function (k, el) {
    state.tcSettings = state.tcSettings || {};
    state.tcSettings[k] = !state.tcSettings[k];
    save();
    if (el) el.classList.toggle('on', state.tcSettings[k]);
    toastOk('设置已保存');
  };
  SLX.tcCacheSize = function () { try { return Math.round((JSON.stringify(state).length / 1024) * 10) / 10; } catch (e) { return 0; } };
  SLX.tcClearCache = function () {
    confirm({
      title: '清理缓存？', text: '将清理本地临时图片与缓存文件，不会删除你的演示数据。', okText: '清理',
      onOk: function () { toastOk('缓存已清理（' + SLX.tcCacheSize() + ' KB）'); }
    });
  };

  /* ================= 全屏浮层容器 ================= */
  function tcLayer(inner) {
    SLX.tcCloseLayer();
    const layer = document.createElement('div');
    layer.id = 'tc-layer';
    layer.className = 'tc-layer-mask';
    layer.innerHTML = '<div class="tc-layer">' + inner + '</div>';
    document.body.appendChild(layer);
  }
  SLX.tcCloseLayer = function () {
    const el = document.getElementById('tc-layer');
    if (el) el.remove();
  };
  window.addEventListener('hashchange', SLX.tcCloseLayer);

  /* ================= 认证流程 ================= */
  const TC_FIELD_OPTS = {
    gender: ['女', '男'],
    degree: ['本科', '硕士', '博士'],
    city: ['济宁', '济南', '青岛', '北京', '上海', '杭州', '成都', '其他'],
    years: ['1-3 年', '3-5 年', '5-10 年', '10 年以上'],
    title: ['留学规划师', '资深留学规划师', '首席规划顾问', '前招生官', '其他'],
    stage: ['本科申请', '硕士申请', '博士申请', '语言培训', '背景提升'],
    schools: ['美国名校', '英国 G5', '港新名校', '澳加名校', '欧洲名校'],
    business: ['选校定位', '文书指导', '面试辅导', '签证服务', '全程规划']
  };
  const TC_BASIC_FIELDS = [
    { k: 'name', label: '姓名', req: 1 },
    { k: 'gender', label: '性别', req: 1, select: 1 },
    { k: 'degree', label: '最高学历', req: 1, select: 1 },
    { k: 'edu', label: '毕业院校', req: 1, ph: '请输入毕业院校' },
    { k: 'years', label: '从业年限', req: 1, select: 1 },
    { k: 'org', label: '所在机构', req: 1, ph: '请输入所在机构名称' },
    { k: 'city', label: '所在城市', req: 1, select: 1 },
    { k: 'email', label: '邮箱', req: 1, ph: '请输入工作邮箱' },
    { k: 'title', label: '教师职称', select: 1 },
    { k: 'stage', label: '擅长阶段', select: 1 },
    { k: 'schools', label: '擅长院校', select: 1 },
    { k: 'business', label: '擅长业务', select: 1 },
    { k: 'intro', label: '个人介绍', textarea: 1, ph: '介绍你的从业经历、擅长方向与案例' }
  ];

  function fieldHTML(f) {
    const cert = state.tcCert || {};
    const req = f.req ? '<i class="tc-req">*</i>' : '';
    const val = cert[f.k] || '';
    if (f.textarea) {
      return `
      <div class="tc-form-row tc-form-col">
        <label>${esc(f.label)}${req}</label>
        <textarea class="tc-input tc-textarea" data-k="${f.k}" placeholder="${esc(f.ph || '')}" oninput="SLX.tcCertInput('${f.k}',this.value)">${esc(val)}</textarea>
      </div>`;
    }
    if (f.select) {
      return `
      <button type="button" class="tc-form-row tc-form-select" onclick="SLX.tcPickField('${f.k}')">
        <label>${esc(f.label)}${req}</label>
        <span class="tc-form-val ${val ? '' : 'ph'}" id="tc-val-${f.k}">${esc(val || f.ph || '请选择')}</span>
        ${icon('right', 16)}
      </button>`;
    }
    return `
    <div class="tc-form-row">
      <label>${esc(f.label)}${req}</label>
      <input class="tc-input" data-k="${f.k}" value="${esc(val)}" placeholder="${esc(f.ph || '')}" oninput="SLX.tcCertInput('${f.k}',this.value)">
    </div>`;
  }

  SLX.tcCertInput = function (k, v) {
    state.tcCert = state.tcCert || {};
    state.tcCert[k] = v;
    save();
  };
  SLX.tcPickField = function (k) {
    const opts = TC_FIELD_OPTS[k] || [];
    const cur = (state.tcCert || {})[k];
    sheet({
      title: '请选择',
      items: opts.map(function (o) { return { label: o, active: o === cur, onClick: function () { SLX.tcSetField(k, o); } }; })
    });
  };
  SLX.tcSetField = function (k, v) {
    state.tcCert = state.tcCert || {};
    state.tcCert[k] = v;
    save();
    const el = document.getElementById('tc-val-' + k);
    if (el) { el.textContent = v; el.classList.remove('ph'); }
  };

  function basicFormHTML(mode) {
    const isProfile = mode === 'profile';
    const btn = isProfile ? '保存修改' : '下一步';
    return `
    <div class="tc-layer-nav">
      <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
      <div class="tc-nav-title">基本资料</div>
      <div class="tc-nav-right"></div>
    </div>
    <div class="tc-layer-body">
      <div class="tc-cert-tip-bar">资料仅用于教师资质审核，平台会加密存储</div>
      <section class="tc-form-card">
        ${TC_BASIC_FIELDS.map(fieldHTML).join('')}
      </section>
      <button class="tc-btn tc-btn-y tc-btn-block tc-mt16" onclick="SLX.tcNextBasic('${mode}')">${btn}</button>
    </div>`;
  }

  function certCenterHTML() {
    const verified = isVerified();
    const cert = state.tcCert || {};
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
            <em>身份证 OCR + 活体检测</em>
          </span>
          ${verified ? '<span class="tc-cert-status done">已认证</span>' : '<span class="tc-cert-status go">去认证</span>'}
        </button>
        <div class="tc-cert-line"></div>
        <button class="tc-cert-row" onclick="SLX.tcOpenCert('edu')">
          <span class="tc-cert-ic">${ti('inbox', 26)}</span>
          <span class="tc-cert-txt">
            <b>学历认证</b>
            <em>${cert.eduFile ? esc(cert.eduFile) : '学历 / 学位证书等职业资格'}</em>
          </span>
          <span class="tc-cert-status ${cert.eduFile ? 'done' : 'go'}">${cert.eduFile ? '已上传' : '去上传'}</span>
        </button>
      </section>
      <p class="tc-cert-tip">根据监管要求，身份证与学历照片仅用于平台认证，不会用于其他用途。</p>
      ${verified ? '<button class="tc-btn tc-btn-ghost tc-btn-block" onclick="SLX.tcOpenCert(\'profile\')">修改基本资料</button>' : ''}
    </div>`;
  }

  function uploadBoxHTML(kind, label, sub) {
    const cert = state.tcCert || {};
    const file = cert[kind];
    const uploading = SLX.tmp.tcUploading && SLX.tmp.tcUploading[kind];
    if (uploading) {
      return `<button type="button" class="tc-upload-box uploading" id="tc-up-${kind}">
        <span class="tc-up-progress"><i style="width:${SLX.tmp.tcUploadPct || 30}%"></i></span>
        <em>正在上传…</em>
      </button>`;
    }
    if (file && /^auth-id/.test(file)) {
      return `<button type="button" class="tc-upload-box has" id="tc-up-${kind}" onclick="SLX.tcUpload('${kind}')">
        <img src="${img(file)}" alt="${esc(label)}">
        <span class="tc-up-done">${icon('check', 14)} 已上传 · 点击重传</span>
      </button>`;
    }
    if (file) {
      return `<button type="button" class="tc-upload-box has-file" id="tc-up-${kind}" onclick="SLX.tcUpload('${kind}')">
        ${ti('doc', 28)}<span class="tc-up-fname">${esc(file)}</span>
        <em>已上传 · 点击重传</em>
      </button>`;
    }
    return `<button type="button" class="tc-upload-box" id="tc-up-${kind}" onclick="SLX.tcUpload('${kind}')">
      ${ti('camera', 26)}<span>点击上传</span><em>${esc(sub)}</em>
    </button>`;
  }

  function realnameHTML() {
    const cert = state.tcCert || {};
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
        ${uploadBoxHTML('idFront', '身份证头像面', '身份证头像面')}
        ${uploadBoxHTML('idBack', '身份证国徽面', '身份证国徽面')}
      </div>
      <section class="tc-form-card tc-mt16">
        <div class="tc-form-row"><label>真实姓名</label><input class="tc-input" data-k="rnName" value="${esc(cert.rnName || '')}" oninput="SLX.tcCertInput('rnName',this.value)"></div>
        <div class="tc-form-row"><label>证件号码</label><input class="tc-input" data-k="rnNo" value="${esc(cert.rnNo || '')}" oninput="SLX.tcCertInput('rnNo',this.value)"></div>
        <div class="tc-form-row"><label>有效期限</label><input class="tc-input" data-k="rnDate" value="${esc(cert.rnDate || '')}" oninput="SLX.tcCertInput('rnDate',this.value)"></div>
      </section>
      <p class="tc-warn">*请确认身份信息，如有误请重新上传；证件号仅用于实名核验</p>
      <button class="tc-btn tc-btn-y tc-btn-block tc-mt16" onclick="SLX.tcSubmitCert()">提交审核</button>
    </div>`;
  }

  function eduHTML() {
    const cert = state.tcCert || {};
    return `
    <div class="tc-layer-nav">
      <button class="tc-nav-back" onclick="SLX.tcOpenCert('center')">${icon('back', 24)}</button>
      <div class="tc-nav-title">学历认证</div>
      <div class="tc-nav-right"></div>
    </div>
    <div class="tc-layer-body">
      <p class="tc-upload-note" style="margin-top:0">支持学历证书、学位证书或职业资格证书，图片/PDF 均可（演示环境不会真实上传）。</p>
      <div class="tc-upload-boxes tc-upload-single">
        ${uploadBoxHTML('eduFile', '学历证书', '学历 / 学位证书')}
      </div>
      <section class="tc-form-card tc-mt16">
        <div class="tc-form-row"><label>毕业院校</label><input class="tc-input" value="${esc(cert.edu || '')}" oninput="SLX.tcCertInput('edu',this.value)"></div>
        <div class="tc-form-row"><label>最高学历</label><input class="tc-input" value="${esc(cert.degree || '')}" oninput="SLX.tcCertInput('degree',this.value)"></div>
      </section>
      <button class="tc-btn tc-btn-y tc-btn-block tc-mt16" onclick="SLX.tcOpenCert('center')">完成</button>
    </div>`;
  }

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

  function submittedHTML() {
    const cert = state.tcCert || {};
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
        <div class="tc-done-row"><span>真实姓名</span><b>${esc(cert.rnName || cert.name)}</b></div>
        <div class="tc-done-row"><span>身份证 OCR</span><b>已通过</b></div>
        <div class="tc-done-row"><span>活体检测</span><b>已通过</b></div>
        <div class="tc-done-row"><span>认证状态</span><b class="tc-done-ok">已认证</b></div>
      </section>
      <button class="tc-btn tc-btn-y tc-btn-block tc-mt16" onclick="SLX.tcDoneCert()">进入老师端</button>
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
        <div class="tc-about-row"><span>版本</span><b>闪留学老师端 V2.0</b></div>
        <div class="tc-about-row"><span>客服电话</span><b>18953733669</b></div>
        <div class="tc-about-row"><span>工作日</span><b>9:00 - 17:00</b></div>
      </section>
      <div class="tc-about-links">
        <button class="tc-about-link" onclick="SLX.tcOpenAgreement('user')">《闪留学用户协议》</button>
        <button class="tc-about-link" onclick="SLX.tcOpenAgreement('privacy')">《闪留学隐私政策》</button>
      </div>
    </div>`;
  }

  const AGREEMENTS = {
    user: {
      title: '闪留学用户协议',
      body: [
        '欢迎使用闪留学平台（以下简称“本平台”）。本平台为留学咨询、院校信息查询、在线沟通与教学协作提供技术服务。',
        '一、账号与认证：您应使用真实信息注册并完成教师资质认证，不得冒用他人身份或提交虚假学历、资质材料。认证资料仅用于身份核验与资质审核。',
        '二、服务规范：您在发布动态、评论、私信及上传资料时，应遵守法律法规与平台社区规范，不得发布违法、虚假、骚扰或侵犯他人隐私的内容。',
        '三、知识产权：您在平台发布的内容，知识产权归您所有，但您授予本平台为提供服务所必需的存储、展示与传播权限。',
        '四、数据与隐私：我们按照《隐私政策》收集、使用和保护您的个人信息；学生信息仅用于您在平台内的教学与咨询服务，不得用于无关用途或对外出售。',
        '五、服务变更与终止：本平台可能根据业务调整更新功能或终止部分服务，并以页面公告等方式通知。如您违反本协议，平台有权限制或终止您的账号使用。',
        '六、免责声明：本平台为演示环境，所展示的院校、案例、预约与消息均为模拟数据，不构成真实的留学申请承诺或法律意见。'
      ]
    },
    privacy: {
      title: '闪留学隐私政策',
      body: [
        '我们深知个人信息对您的重要性，并会尽全力保护您的个人信息安全可靠。',
        '一、我们收集的信息：包括手机号、验证码、您主动填写的姓名、学历、从业机构、身份证信息及人脸核验信息，以及您在使用过程中产生的会话、预约、跟进记录与设备日志。',
        '二、信息使用：认证信息仅用于实名与资质审核；学生档案与沟通记录仅用于提供咨询、跟进与教学协作功能；我们不会将您的信息用于与服务无关的商业推销。',
        '三、信息存储：演示环境下数据保存在您的浏览器本地（localStorage），不会上传至真实服务器；清除浏览器数据或使用“重置全部演示数据”即可删除。',
        '四、信息共享：除法律法规要求或获得您的明确同意外，我们不会向第三方共享您的个人信息。第三方人脸识别、短信服务仅在完成核验所必需的范围内处理信息。',
        '五、您的权利：您可以查询、更正、删除自己的资料，也可以注销账号或撤回授权。如有疑问，可通过客服电话 18953733669 联系我们。'
      ]
    }
  };
  SLX.tcOpenAgreement = function (type) {
    const a = AGREEMENTS[type] || AGREEMENTS.user;
    tcLayer(`
      <div class="tc-layer-nav">
        <button class="tc-nav-back" onclick="SLX.tcCloseLayer()">${icon('back', 24)}</button>
        <div class="tc-nav-title">${esc(a.title)}</div>
        <div class="tc-nav-right"></div>
      </div>
      <div class="tc-layer-body tc-agreement">
        ${a.body.map(function (p) { return '<p>' + esc(p) + '</p>'; }).join('')}
        <button class="tc-btn tc-btn-y tc-btn-block" onclick="SLX.tcCloseLayer()">我已阅读</button>
      </div>`);
  };

  SLX.tcOpenCert = function (mode) {
    SLX.tcCloseLayer();
    if (mode === 'center') return tcLayer(certCenterHTML());
    if (mode === 'realname') return tcLayer(realnameHTML());
    if (mode === 'edu') return tcLayer(eduHTML());
    if (mode === 'liveness') return tcLayer(livenessHTML());
    if (mode === 'submitted') return tcLayer(submittedHTML());
    if (mode === 'about') return tcLayer(aboutHTML());
    if (mode === 'agreement') return SLX.tcOpenAgreement('user');
    return tcLayer(basicFormHTML(mode || 'cert'));
  };

  SLX.tcNextBasic = function (mode) {
    const cert = state.tcCert || {};
    const required = ['name', 'gender', 'degree', 'edu', 'years', 'org', 'city', 'email'];
    const labels = { name: '姓名', gender: '性别', degree: '最高学历', edu: '毕业院校', years: '从业年限', org: '所在机构', city: '所在城市', email: '邮箱' };
    for (let i = 0; i < required.length; i++) {
      const k = required[i];
      if (!String(cert[k] || '').trim()) {
        toastErr('请完善' + labels[k]);
        const row = document.querySelector('#tc-layer [data-k="' + k + '"]');
        if (row) { row.classList.remove('shake'); void row.offsetWidth; row.classList.add('shake'); row.focus && row.focus(); }
        return;
      }
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(cert.email)) {
      toastErr('邮箱格式不正确');
      return;
    }
    if (mode === 'profile') {
      state.tcProfile = Object.assign({}, state.tcProfile || {}, { name: cert.name, title: cert.title, org: cert.org });
      save();
      SLX.tcCloseLayer();
      toastOk('基本资料已保存');
      SLX.render();
      return;
    }
    // 认证流程：基本资料（7-1-2）→ 实名认证（7-1-3）
    SLX.tcOpenCert('realname');
  };

  // 模拟上传：进度 1s 后写入文件名/缩略图（可重传）
  SLX.tcUpload = function (kind) {
    SLX.tmp.tcUploading = SLX.tmp.tcUploading || {};
    SLX.tmp.tcUploading[kind] = true;
    SLX.tmp.tcUploadPct = 20;
    const box = document.getElementById('tc-up-' + kind);
    if (box) box.outerHTML = uploadBoxHTML(kind, '', '');
    const timer = setInterval(function () {
      SLX.tmp.tcUploadPct = Math.min(90, (SLX.tmp.tcUploadPct || 20) + 18);
      const bar = document.querySelector('#tc-up-' + kind + ' .tc-up-progress i');
      if (bar) bar.style.width = SLX.tmp.tcUploadPct + '%';
    }, 180);
    setTimeout(function () {
      clearInterval(timer);
      SLX.tmp.tcUploading[kind] = false;
      state.tcCert = state.tcCert || {};
      if (kind === 'eduFile') {
        state.tcCert.eduFile = '学历学位证书_马小花.pdf';
      } else if (kind === 'idFront') {
        state.tcCert.idFront = 'auth-id-1';
      } else if (kind === 'idBack') {
        state.tcCert.idBack = 'auth-id-2';
      }
      save();
      const el = document.getElementById('tc-up-' + kind);
      if (el) el.outerHTML = uploadBoxHTML(kind, '', '');
      toastOk('上传成功');
    }, 1000);
  };

  // 7-1-3 提交审核 → 老师活体检测
  SLX.tcSubmitCert = function () {
    const cert = state.tcCert || {};
    if (!String(cert.rnName || '').trim()) { toastErr('请填写真实姓名'); return; }
    if (!/^\d{17}[\dXx]$/.test(String(cert.rnNo || '').trim())) { toastErr('请填写正确的 18 位证件号码'); return; }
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
    state.tcCert = state.tcCert || {};
    state.tcCert.submittedAt = nowText();
    state.tcProfile = Object.assign({}, state.tcProfile || {}, {
      name: state.tcCert.name || '马小花',
      title: state.tcCert.title,
      org: state.tcCert.org
    });
    save();
    SLX.tcOpenCert('submitted');
  };

  // 成功页「进入老师端」
  SLX.tcDoneCert = function () {
    SLX.tcCloseLayer();
    toastOk('认证成功，已解锁老师端全部功能');
    if (location.hash === '#/teacher/home') SLX.render(); else go('teacher/home');
  };
})();
