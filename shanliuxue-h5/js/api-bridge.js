/* 闪留学 H5 · 真实 API 数据桥：登录/协议/首页与全站列表数据从 /app/** 水合到 SLX_DATA */
(function () {
  const api = window.SLX_API;
  if (!api) return;
  // ?mock=1 保留纯本地 Mock 原型模式（供离线 UI 回归/演示），默认接入真实 /app/** 后端
  try { if (new URLSearchParams(location.search).get('mock') === '1') return; } catch (e) {}
  const SLX = window.SLX;
  const D = window.SLX_DATA = window.SLX_DATA || {};
  const COLORS = ['linear-gradient(135deg,#003D7C,#009CA6)', 'linear-gradient(135deg,#A51C30,#C8102E)', 'linear-gradient(135deg,#1A1A1A,#CFAE47)', 'linear-gradient(135deg,#0C2340,#A31F34)', 'linear-gradient(135deg,#002147,#1D3A6E)', 'linear-gradient(135deg,#8C1515,#B83A2E)'];
  const COUNTRY = { AU: '澳大利亚', US: '美国', GB: '英国', UK: '英国', HK: '中国香港', CA: '加拿大', SG: '新加坡', NZ: '新西兰', JP: '日本', MY: '马来西亚' };
  let lastHydrate = 0;
  let hydrating = null;

  function listOf(r) { return (r && r.data && (r.data.items || r.data.list)) || []; }
  function pick(o) { for (let i = 1; i < arguments.length; i++) { const v = arguments[i]; if (v !== undefined && v !== null && v !== '') return v; } return ''; }
  function mapUniversity(u, i) {
    const country = COUNTRY[u.country] || u.country || '海外';
    return Object.assign({}, u, {
      id: String(u.universityId || u.id), name: pick(u, u.nameZh, u.name), en: pick(u, u.nameEn, u.en),
      abbr: pick(u, u.abbreviation, u.abbr, String(u.nameEn || '').slice(0, 4)), country: country,
      city: pick(u, u.city, country), qs: Number(u.worldRank) || 999, type: pick(u, u.type, '综合研究型'),
      founded: pick(u, u.founded, '—'), rate: pick(u, u.rate, '—'), rateNum: Number(u.rateNum) || 0,
      students: pick(u, u.students, '—'), tags: Array.isArray(u.tags) ? u.tags : [country, '官方合作'],
      color: u.color || COLORS[i % COLORS.length], intro: pick(u, u.intro, u.description, '查看院校详情了解专业设置与申请要求。'),
      majors: Array.isArray(u.majors) ? u.majors : [], tuition: pick(u, u.tuition, '—'), feeNum: Number(u.feeNum) || 0,
      deadline: pick(u, u.deadline, '滚动录取'), toeflMin: Number(u.toeflMin) || 80, ieltsMin: Number(u.ieltsMin) || 6.5,
      degrees: Array.isArray(u.degrees) ? u.degrees : ['本科', '硕士', '博士'],
      stats: u.stats || { applied: 0, offers: 0, rate: '—' },
      admission: u.admission || { acceptanceRate: '—', totalCost: '—', tuition: '—', livingCost: '—' }
    });
  }
  function mapMajor(m, i) {
    return Object.assign({}, m, {
      id: String(m.majorId || m.id), name: pick(m, m.nameZh, m.name), en: pick(m, m.nameEn, m.en),
      field: pick(m, m.categoryName, m.category, m.field, '综合学科'), hot: String(Number(m.hot) || 80),
      color: m.color || (i % 2 ? '#FFF202' : '#1A1A1A'), intro: pick(m, m.definition, m.intro, m.definitionRich, '查看专业介绍与开设院校。'),
      schools: Array.isArray(m.schools) ? m.schools : [], cases: Array.isArray(m.cases) ? m.cases : [],
      branches: Array.isArray(m.branches) ? m.branches : [], courses: Array.isArray(m.courses) ? m.courses : [], jobs: Array.isArray(m.jobs) ? m.jobs : []
    });
  }
  function mapCase(c, i) {
    // 录取院校为空时从标题推导（“获录墨尔本大学…”“申请香港大学…”），避免首页案例卡首字徽标显示“—”
    const guess = String(c.title || '').match(/(?:获录|拿下|转学|申请|录取)([\u4e00-\u9fa5]{2,8}?(?:大学|学院))/);
    const offerResolved = (c.admissionUniversityName && c.admissionUniversityName !== '—') ? c.admissionUniversityName
      : ((c.offer && c.offer !== '—') ? c.offer : (guess ? guess[1] : '名校录取'));
    return Object.assign({}, c, {
      id: String(c.caseId || c.id), name: pick(c, c.title, c.name), title: pick(c, c.title, c.name),
      school: pick(c, c.admissionUniversityName, c.school, offerResolved), gpa: pick(c, c.gpa, '—'), lang: pick(c, c.ielts, c.lang, '—'),
      offer: offerResolved, year: pick(c, c.admissionYear, c.year, '2026'),
      desc: pick(c, c.desc, c.summary, ''), uid: c.uid || '', country: pick(c, c.country, '—'), stage: pick(c, c.admissionStage, c.stage, '硕士'),
      dir: pick(c, c.dir, '—'), likes: Number(c.likeCount || c.likes) || 0,
      timeline: Array.isArray(c.timeline) ? c.timeline : [], advice: pick(c, c.advice, ''),
      tags: Array.isArray(c.tags) ? c.tags : [], authorName: pick(c, c.authorName, '闪留学学员'), authorCertified: !!c.authorCertified
    });
  }
  function mapProject(p, i) {
    return Object.assign({}, p, {
      id: String(p.projectId || p.id), name: pick(p, p.name, p.title), en: pick(p, p.nameEn, p.en, ''),
      school: pick(p, p.universityNameZh, p.school, '—'), type: pick(p, p.type, '硕士项目'), country: pick(p, p.country, '—'),
      stage: pick(p, p.stage, '硕士'), deadline: pick(p, p.deadline, '滚动录取'), duration: pick(p, p.duration, '—'),
      price: pick(p, p.price, '—'), feeNum: Number(p.feeNum) || 0, seats: Number(p.seats) || 0, seatsLeft: Number(p.seatsLeft) || 0,
      desc: pick(p, p.desc, p.summary, ''), uid: p.uid || '', tags: Array.isArray(p.tags) ? p.tags : [],
      highlights: Array.isArray(p.highlights) ? p.highlights : [], schedule: Array.isArray(p.schedule) ? p.schedule : [], feeDetail: Array.isArray(p.feeDetail) ? p.feeDetail : [],
      tuition: p.tuition || null, universityNameZh: pick(p, p.universityNameZh, '')
    });
  }
  function mapTeacher(t, i) {
    return Object.assign({}, t, {
      id: String(t.teacherId || t.id), name: pick(t, t.name, '名师'), title: pick(t, t.title, '资深留学规划师'),
      school: pick(t, t.school, '—'), city: pick(t, t.city, '—'), years: Number(t.years || t.yearsOfExperience) || 0,
      rate: pick(t, t.rate, '—'), served: Number(t.served || t.servedCount) || 0, rating: Number(t.rating) || 5.0,
      tags: Array.isArray(t.tags) ? t.tags : [], biz: Array.isArray(t.expertiseBusiness) ? t.expertiseBusiness : (Array.isArray(t.biz) ? t.biz : []),
      countries: Array.isArray(t.expertiseCountries) ? t.expertiseCountries : (Array.isArray(t.countries) ? t.countries : []),
      color: t.color || '#FFF202', intro: pick(t, t.intro, t.bio, ''), slots: Array.isArray(t.slots) ? t.slots : [], reviews: Array.isArray(t.reviews) ? t.reviews : [],
      avatarUrl: t.avatarUrl || null, followerCount: Number(t.followerCount) || 0
    });
  }
  function mapLecture(l, i) {
    return Object.assign({}, l, {
      id: String(l.lectureId || l.id), name: pick(l, l.title, l.name), speaker: pick(l, l.speaker, l.speakerName, '闪留学教研组'),
      speakerTitle: pick(l, l.speakerTitle, '特邀讲师'), time: pick(l, l.publishedAt, l.time, '—'),
      viewers: Number(l.viewCount || l.viewers) || 0, tag: pick(l, l.tag, '科研讲座'), type: pick(l, l.type, '视频'),
      uid: l.uid || '', duration: pick(l, l.duration, String(Math.round((Number(l.durationSeconds) || 0) / 60)) + ' 分钟'),
      intro: pick(l, l.intro, l.summary, ''), highlights: Array.isArray(l.highlights) ? l.highlights : []
    });
  }
  function mapPost(p, i) {
    return Object.assign({}, p, {
      id: String(p.postId || p.id), author: pick(p, p.authorName, '闪友'), avatar: p.authorAvatarUrl || '',
      time: pick(p, p.publishedAt, p.time, '刚刚'), tag: (p.topicTags && p.topicTags[0]) || pick(p, p.category, '圈子'),
      title: pick(p, p.title, '动态'), text: pick(p, p.text, p.content, p.summary, ''), likes: Number(p.likeCount || p.likes) || 0,
      comments: Number(p.commentCount || p.comments) || 0, liked: !!p.liked, uid: p.uid || '', coverUrl: p.coverUrl || ''
    });
  }
  function mapNotification(n, i) {
    return { id: String(n.messageId || n.id), type: pick(n, n.type, 'SYSTEM'), title: pick(n, n.title, '通知'), text: pick(n, n.body, n.text, ''), time: pick(n, n.createdAt, n.time, ''), unread: n.read === false || n.unread === true, read: !!n.read, relatedType: n.relatedType, relatedId: n.relatedId };
  }

  async function loadAgreements() {
    const r = await api.get('/app/agreements');
    const items = Array.isArray(r.data) ? r.data : (r.data && (r.data.items || r.data.list)) || [];
    const ids = items.map((x) => String(x.agreementId || x.id || x.agreementCode || '')).filter(Boolean);
    const a = api.auth(); if (ids.length) { a.agreementIds = ids; api.saveAuth(a); }
    return ids;
  }

  async function hydrate() {
    if (!api.token()) { try { await loadAgreements(); } catch (e) {} return; }
    if (hydrating) return hydrating;
    hydrating = (async function () {
      const safe = async (p) => { try { return await api.get(p); } catch (e) { return null; } };
      const [uniR, majorR, caseR, projR, teachR, lecR, postR, rankR, msgR, orderR, meR, colR, schoolR, tchOvR, tchStuR] = await Promise.all([
        safe('/app/universities?limit=100'), safe('/app/majors?limit=100'), safe('/app/cases?limit=100'), safe('/app/enrollment-projects?limit=100'),
        safe('/app/teachers?limit=100'), safe('/app/lectures?limit=100'), safe('/app/community/posts?limit=50'), safe('/app/ranking-boards?limit=50'),
        safe('/app/messages?limit=50'), safe('/app/orders?limit=50'), safe('/app/me/summary'), safe('/app/me/collections?limit=100'), safe('/app/me/school-list?limit=100'),
        safe('/app/teacher/overview'), safe('/app/teacher/students?limit=50')
      ]);
      if (uniR && uniR.code === 200) {
        D.universities = listOf(uniR).map(mapUniversity);
        const details = await Promise.all(D.universities.slice(0, 30).map((u) => safe('/app/universities/' + u.id)));
        details.forEach((dr, i) => {
          if (dr && dr.code === 200 && dr.data) {
            const d = dr.data;
            D.universities[i] = mapUniversity(Object.assign({}, D.universities[i], d, {
              admission: d.admission || d.admissionProfile || D.universities[i].admission,
              intro: pick(d, d.intro, d.description, d.overview, D.universities[i].intro),
              tags: Array.isArray(d.tags) && d.tags.length ? d.tags : D.universities[i].tags
            }), i);
          }
        });
      }
      if (majorR && majorR.code === 200) D.majors = listOf(majorR).map(mapMajor);
      if (caseR && caseR.code === 200) D.cases = listOf(caseR).map(mapCase);
      if (projR && projR.code === 200) D.projects = listOf(projR).map(mapProject);
      if (teachR && teachR.code === 200) D.teachers = listOf(teachR).map(mapTeacher);
      if (lecR && lecR.code === 200) D.lectures = listOf(lecR).map(mapLecture);
      if (postR && postR.code === 200) D.posts = listOf(postR).map(mapPost);
      if (rankR && rankR.code === 200) {
        const boards = listOf(rankR);
        if (boards.length) {
          const first = await safe('/app/ranking-boards/' + boards[0].boardId);
          const entries = first && first.data && (first.data.items || first.data.entries || first.data.list) || [];
          D.rankings = D.rankings || {};
          D.rankings.qs2026 = entries.map((x) => ({ rank: x.rankNo || x.rank, uid: String(x.universityId || ''), name: pick(x, x.universityNameZh, x.name, '—'), score: pick(x, x.score, '—') }));
          D.rankings.boards = boards;
        }
      }
      if (msgR && msgR.code === 200) D.notifications = listOf(msgR).map(mapNotification);
      if (orderR && orderR.code === 200) D.orders = listOf(orderR).map((o, i) => ({ id: String(o.orderId || o.id), name: pick(o, o.goodsName, o.title, '商城订单'), status: pick(o, o.status, '待付款'), price: pick(o, o.payAmount, o.amount, o.totalAmount, '0'), time: pick(o, o.createdAt, o.createTime, ''), cta: '', raw: o }));
      if (meR && meR.data) {
        const u = meR.data.user || {};
        D.me = Object.assign({}, D.me, { name: pick(u, u.nickname, '闪友'), avatar: u.avatarUrl || '', school: pick(D.me, D.me.school, '—'), target: pick(D.me, D.me.target, '—'), major: pick(D.me, D.me.major, '—'), points: meR.data.points || null, userId: String(u.userId || ''), bio: u.bio || '' });
      }
      if (colR && colR.code === 200) {
        const ids = listOf(colR).filter((x) => String(x.kind || '').toLowerCase().indexOf('univ') >= 0).map((x) => String(x.targetId || x.target_id || ''));
        if (ids.length) { SLX.state.favorites = ids; SLX.save(); }
      }
      if (schoolR && schoolR.code === 200) {
        const items = listOf(schoolR);
        const ids = items.map((x) => String(x.universityId || x.university_id || x.targetId || '')).filter(Boolean);
        if (ids.length) { SLX.state.choices = ids; SLX.save(); }
      }
      if (tchOvR && tchOvR.code === 200 && tchOvR.data) {
        D.teacherData = D.teacherData || {};
        D.teacherData.stats = Object.assign({ today: 0, week: 0, unread: 0 }, D.teacherData.stats || {}, { pendingCount: tchOvR.data.pendingCount || tchOvR.data.pendingStudents || 0 });
      }
      if (tchStuR && tchStuR.code === 200) {
        D.teacherData = D.teacherData || {};
        D.teacherData.students = listOf(tchStuR).map((s, i) => ({ id: String(s.appointmentId || s.id || i), name: pick(s, s.studentName, s.name, '学生'), avatar: '', school: pick(s, s.school, '—'), target: pick(s, s.targetCountry, s.target, '—'), progress: pick(s, s.progress, '—'), stage: pick(s, s.stage, '—'), next: pick(s, s.next, '—'), status: pick(s, s.status, 'PENDING'), raw: s }));
      }
      lastHydrate = Date.now();
      SLX.state.apiConnected = true;
      SLX.save();
      if (typeof SLX.render === 'function') { try { SLX.render(); } catch (e) {} }
    })();
    try { await hydrating; } finally { hydrating = null; }
    return true;
  }

  /* 真实登录：验证码 / 密码；保留原界面与校验逻辑 */
  const origDoLogin = SLX.doLogin;
  SLX.doLogin = async function () {
    const A = SLX.auth || {};
    const tab = A.tab || A.mode || 'code';
    const phoneEl = document.getElementById('au-phone');
    const codeEl = document.getElementById('au-code');
    const accountEl = document.getElementById('au-account');
    const pwdEl = document.getElementById('au-pwd');
    const agreed = !!(A.agreed || (SLX.state && SLX.state.agreed));
    if (!agreed) { SLX.toastErr('请先阅读并勾选同意《用户协议》和《隐私政策》'); return; }
    if (tab === 'pwd' || A.mode === 'pwd') {
      const account = (accountEl && accountEl.value || '').trim();
      const pwd = (pwdEl && pwdEl.value || '');
      if (!account || !pwd) { SLX.toastErr('请输入账号和密码'); return; }
      const btn = document.querySelector('.au-pwd-submit'); if (btn) { btn.classList.add('is-loading'); btn.disabled = true; }
      const r = await api.post('/app/auth/password-login', { account: account, password: pwd }, { token: '', noAuthRetry: true });
      if (btn) { btn.classList.remove('is-loading'); btn.disabled = false; }
      if (!r || r.code !== 200 || !r.data || !r.data.tokens) {
        if (!api.base) { return origDoLogin.apply(this, arguments); }
        SLX.toastErr((r && r.msg) || '账号或密码不正确'); return;
      }
      finishLogin(r.data, account);
      return;
    }
    const phone = (phoneEl && phoneEl.value || '').trim();
    const code = (codeEl && codeEl.value || '').trim();
    if (!/^1\d{10}$/.test(phone)) { SLX.toastErr('请输入正确的 11 位手机号'); return; }
    if (!code) { SLX.toastErr('请输入验证码'); return; }
    const btn = document.querySelector('.au-submit'); if (btn) { btn.classList.add('is-loading'); btn.disabled = true; }
    let a = api.auth();
    let agr = a.agreementIds || [];
    if (!agr.length) { try { agr = await loadAgreements(); } catch (e) {} }
    if (!agr.length) agr = ['9000000000000000001', '9000000000000000002'];
    let r = await api.post('/app/auth/sms-login', { phone: phone, code: code, agreementVersionIds: agr }, { token: '', noAuthRetry: true });
    if (btn) { btn.classList.remove('is-loading'); btn.disabled = false; }
    if (!r || r.code !== 200 || !r.data || !r.data.tokens) { SLX.toastErr((r && r.msg) || '登录失败，请检查验证码'); return; }
    finishLogin(r.data, phone);
  };

  function finishLogin(data, account) {
    const a = api.auth();
    a.tokens = data.tokens;
    a.accessToken = data.tokens.accessToken;
    a.refreshToken = data.tokens.refreshToken;
    a.phone = account;
    api.saveAuth(a);
    SLX.state.loggedIn = true; SLX.state.agreed = true; SLX.state.loginPhone = account;
    if (data.user && data.user.nickname) SLX.state.nickname = data.user.nickname;
    SLX.save();
    hydrate().then(function () { SLX.state.loggedIn = true; SLX.state.agreed = true; SLX.save(); SLX.toastOk('登录成功'); SLX.go('identity'); });
  }

  const origSendCode = SLX.auSendCode;
  SLX.auSendCode = async function (btn) {
    if (!btn || btn.dataset.ticking === '1') return;
    const phoneEl = document.getElementById('au-phone') || document.getElementById('au-forgot-phone');
    const phone = (phoneEl && phoneEl.value || '').trim();
    if (!/^1\d{10}$/.test(phone)) { SLX.toastErr('请先输入正确的 11 位手机号'); return; }
    const r = await api.post('/app/auth/sms-codes', { phone: phone, scene: 'LOGIN' }, { token: '', noAuthRetry: true });
    if (!r || (r.code !== 200 && r.code !== 42901)) { SLX.toastErr((r && r.msg) || '验证码发送失败'); return; }
    SLX.toastOk('验证码已发送');
    let n = 60; btn.dataset.ticking = '1'; btn.disabled = true; btn.textContent = n + 's 后重发';
    const hint = document.getElementById('au-code-hint');
    if (hint) { hint.classList.add('show'); hint.textContent = '本地联调验证码：123456'; }
    clearInterval(SLX._auCodeTimer);
    SLX._auCodeTimer = setInterval(function () {
      n -= 1;
      if (n <= 0) { clearInterval(SLX._auCodeTimer); btn.dataset.ticking = ''; btn.disabled = false; btn.textContent = '获取验证码'; }
      else btn.textContent = n + 's 后重发';
    }, 1000);
  };

  /* 收藏 / 选校 / 点赞接真实 API（失败时退回本地状态并提示） */
  SLX.fav = function (id) {
    const a = SLX.state.favorites; const i = a.indexOf(id);
    const payload = i >= 0 ? api.del('/app/me/collections/university/' + encodeURIComponent(id)) : api.put('/app/me/collections/university/' + encodeURIComponent(id));
    payload.then(function (r) { if (r && r.code === 200) { if (i >= 0) a.splice(i, 1); else a.push(id); SLX.save(); } else { SLX.toastErr((r && r.msg) || '收藏失败，请先登录'); } });
  };
  SLX.choice = function (id) {
    const a = SLX.state.choices; const i = a.indexOf(id);
    if (i >= 0) {
      const item = (SLX._schoolItems || {})[id];
      api.del('/app/me/school-list/' + encodeURIComponent(item || id)).then(function (r) { if (r && r.code === 200) { a.splice(i, 1); SLX.save(); } else SLX.toastErr((r && r.msg) || '移除选校失败'); });
    } else {
      api.post('/app/me/school-list', { universityId: id }).then(function (r) {
        if (r && r.code === 200) { a.push(id); SLX._schoolItems = SLX._schoolItems || {}; if (r.data && r.data.itemId) SLX._schoolItems[id] = r.data.itemId; SLX.save(); } else SLX.toastErr((r && r.msg) || '添加选校失败');
      });
    }
  };
  SLX.like = function (id) {
    const next = !(SLX.state.liked[id]);
    api.put('/app/community/posts/' + encodeURIComponent(id) + '/reaction', { liked: next }).then(function (r) {
      if (r && r.code === 200) { SLX.state.liked[id] = next; SLX.save(); } else { SLX.toastErr((r && r.msg) || '点赞失败'); }
    });
  };

  window.SLX_API_READY = hydrate();
  window.SLX_API_HYDRATE = hydrate;
})();
