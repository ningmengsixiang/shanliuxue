/* 闪留学 H5 · 模块 C：我的 / 消息 / 通知 / 聊天 / 咨询 / 收藏 / 选校 / 订单 / AI 小闪 / 翻译
 * 由 views-social.js 拆出；共享辅助通过 SLX.so 访问。所有用户操作写 SLX.state 并 save。
 */
(function () {
  const D = window.SLX_DATA;
  const { icon, iconFill, esc, nav, go, back, toast, toastOk, toastErr, state, save, img } = SLX;
  SLX.tmp = SLX.tmp || {};
  const nowHM = (...a) => SLX.so.nowHM(...a);
  const ava = (...a) => SLX.so.ava(...a);
  const soEmpty = (...a) => SLX.so.soEmpty(...a);
  const soHead = (...a) => SLX.so.soHead(...a);
  const soIcon = (...a) => SLX.so.soIcon(...a);
  const SO_COMMENTS = SLX.so.SO_COMMENTS;
  const SO_TOPICS = SLX.so.SO_TOPICS;
  const allFeed = (...a) => SLX.so.allFeed(...a);
  const commentCount = (...a) => SLX.so.commentCount(...a);
  const isStar = (...a) => SLX.so.isStar(...a);

  /* 头像/缩略图实体映射：名师 → SLX.teacherAvatar（t1 真人，其余字母徽章）；
     院校 → SLX.uniLogo（真校徽/字母徽章）；订单缩略图 alt 统一用订单名 */
  function thumbAlt(html, alt) {
    const a = SLX.esc(alt || '');
    return html
      .replace(/\salt="[^"]*"/, ' alt="' + a + '"')
      .replace(/aria-label="[^"]*"/, 'aria-label="' + a + '"');
  }
  function orderThumb(o) {
    const text = [o.name, o.teacher, o.time, o.desc].filter(Boolean).join(' ');
    const teachers = D.teachers || [];
    const t = teachers.find((x) => x.name && text.indexOf(x.name) >= 0) ||
      (o.teacherId ? teachers.filter((x) => x.id === o.teacherId)[0] : null);
    if (t) return thumbAlt(SLX.teacherAvatar(t, 'so-order-thumb'), o.name);
    let u = o.uid ? SLX.uid(o.uid) : null;
    if (!u) u = (D.universities || []).find((x) => x.name && text.indexOf(x.name) >= 0);
    if (u) return thumbAlt(SLX.uniLogo(u, 'so-order-thumb'), o.name);
    // 学分转化等无院校/名师实体的通用服务单：品牌化「校」字母徽章
    return thumbAlt(SLX.uniLogo(null, 'so-order-thumb'), o.name);
  }
  // 会话/聊天头像：能匹配到名师（如陈墨）时走 teacherAvatar，其余联系人保留字母头像
  function chatAvatar(c, sizeCls, logoCls) {
    const t = (D.teachers || []).find((x) => c && c.name && x.name && c.name.indexOf(x.name) >= 0);
    if (t) return SLX.teacherAvatar(t, logoCls || ('so-chat-ava ' + (sizeCls || '')));
    return ava(c.avatar, sizeCls, c.color);
  }

  /* ================= 通用：状态初始化 / 工具 ================= */
  function pad2(n) { return ('0' + n).slice(-2); }
  function todayStr(d) {
    d = d || new Date();
    return d.getFullYear() + '-' + pad2(d.getMonth() + 1) + '-' + pad2(d.getDate());
  }
  function mcScrollBottom(sel) {
    const el = document.querySelector(sel);
    if (el) { el.scrollTop = el.scrollHeight; }
    window.scrollTo(0, document.body.scrollHeight);
  }
  function yesterdayStr() {
    const d = new Date(); d.setDate(d.getDate() - 1); return todayStr(d);
  }
  function initState() {
    if (!state.profile) {
      state.profile = {
        name: '酸奶火龙果', avatarImg: 'so-me-avatar',
        school: '浙江大学 · 大三', major: '计算机科学', gpa: '3.82 / 4.0',
        ielts: '7.0', target: '美国 · 英国 · 新加坡', intro: '热爱代码与世界的申请者，正在准备美英新联申，目标 CS / 数据分析方向。'
      };
    }
    if (!state.settings) state.settings = { notify: true, sound: true, privacy: false, autoPlay: true };
    if (state.signinDays == null) state.signinDays = 0;
    if (!state.signinDate) state.signinDate = '';
    if (state.points == null) state.points = 119;
    if (!state.chatExtra) state.chatExtra = {};
    if (!state.chatUnread) state.chatUnread = {};
    if (!state.chatLast) state.chatLast = {};
    if (!state.noticesRead) state.noticesRead = [];
    if (!state.ordersState) state.ordersState = {};
    if (!state.ordersExtra) state.ordersExtra = [];
    if (!state.reviews) state.reviews = {};
    if (!state.choiceLevel) state.choiceLevel = {};
    if (!state.favSub) state.favSub = { major: ['m1'], case: ['c1'], teacher: ['t1'], topic: ['我有一个留学梦'] };
    if (!state.remitRecords) state.remitRecords = [];
    if (!state.coupons) state.coupons = [
      { id: 'cp1', title: '新人留学规划券', amount: '¥200', desc: '满 2000 可用 · 咨询/规划服务', claimed: false },
      { id: 'cp2', title: '语言课程抵扣券', amount: '¥500', desc: '满 5000 可用 · 语言班/背景提升', claimed: false },
      { id: 'cp3', title: '暑期科研营券', amount: '¥1000', desc: '满 30000 可用 · 科研营/夏校项目', claimed: false }
    ];
    if (!state.aiChat) {
      state.aiChat = [{
        from: 'ai',
        text: '你好！我是小闪，可以帮你选校定位、梳理文书、规划背景提升与语言考试。你可以直接问我，也可以点击下方推荐问题～'
      }];
    }
    if (state.aiQuickOffset == null) state.aiQuickOffset = 0;
    if (!state.translateHistory) {
      state.translateHistory = [
        { text: '欢迎使用闪留学翻译！', out: 'Welcome to Flash Study Abroad Translation!', from: '中文', to: '英文', at: '' },
        { text: '您可以使用拍照翻译，轻松翻译您看到的内容', out: 'You can use photo translation to translate the content you see with ease.', from: '中文', to: '英文', at: '' }
      ];
    }
    if (!state.trDraft) state.trDraft = { from: '中文', to: '英文', text: '' };
    save();
  }
  initState();

  function meProfile() {
    const p = Object.assign({}, state.profile || {});
    if (state.soMe) {
      if (!p.name && state.soMe.name) p.name = state.soMe.name;
      if (!p.avatarImg && state.soMe.avatarImg) p.avatarImg = state.soMe.avatarImg;
    }
    p.name = p.name || '酸奶火龙果';
    p.avatarImg = p.avatarImg || 'so-me-avatar';
    return p;
  }
  function followCount() {
    const f = state.follows || (SLX.tmp && SLX.tmp.follows) || {};
    return Object.keys(f).filter((k) => f[k]).length;
  }
  function bookingCount() {
    let n = 0;
    (state.bookingList || []).forEach(() => { n++; });
    (D.orders || []).forEach((o) => { if (o.status === '已预约') n++; });
    return n;
  }
  function uiText(s) { return esc(s == null ? '' : s); }

  /* ================= 消息 ================= */
  SLX.views['student/messages'] = function () {
    const unreadNotice = (D.notifications || []).filter((n) => n.unread && state.noticesRead.indexOf(n.id) < 0).length;
    const chats = D.chats || [];
    return `
    <div class="so-page so-msg">
      ${soHead('消息', { left: true, right: '<button class="mc-head-text" onclick="SLX.mcReadAllNotices()">全部已读</button>' })}
      <div class="so-msg-list">
        <div class="so-msg-row" onclick="SLX.go('student/notices')">
          <span class="so-msg-ic"><img src="${img('so-msg-bell')}" alt="">${unreadNotice ? `<i class="red-dot"></i>` : ''}</span>
          <div class="grow">
            <div class="so-msg-top"><b>服务通知</b><span>刚刚</span></div>
            <p>${unreadNotice ? unreadNotice + ' 条未读通知' : '暂无新通知'}</p>
          </div>
        </div>
        <div class="so-msg-row" onclick="SLX.go('student/chat/cs')">
          <span class="so-msg-ic"><img src="${img('so-msg-headset')}" alt=""></span>
          <div class="grow">
            <div class="so-msg-top"><b>客服小闪</b><span>在线</span></div>
            <p>留学咨询、订单问题都可以找我哦～</p>
          </div>
        </div>
      </div>
      <div class="so-msg-list mc-chat-list">
        ${chats.map((c) => {
          const unread = state.chatUnread[c.id] != null ? state.chatUnread[c.id] : (c.unread || 0);
          const last = state.chatLast[c.id] || c.last || '';
          return `
          <div class="so-msg-row" onclick="SLX.go('student/chat/${c.id}')">
            <span class="so-msg-ic">${chatAvatar(c, 'lg', 'so-msg-ava')}${unread ? `<i class="mc-badge">${unread > 99 ? '99+' : unread}</i>` : ''}</span>
            <div class="grow">
              <div class="so-msg-top"><b>${esc(c.name)}</b><span>${esc(c.time || '')}</span></div>
              <p>${esc(last)}</p>
            </div>
          </div>`;
        }).join('')}
      </div>
      <div class="so-bottom-space"></div>
    </div>`;
  };

  SLX.mcReadAllNotices = function () {
    (D.notifications || []).forEach((n) => { if (state.noticesRead.indexOf(n.id) < 0) state.noticesRead.push(n.id); });
    save();
    toastOk('已全部标为已读');
    SLX.render();
  };

  /* ================= 通知 ================= */
  SLX.views['student/notices'] = function () {
    const today = todayStr();
    const items = (D.notifications || []).map((n) => {
      const read = state.noticesRead.indexOf(n.id) >= 0;
      return { n: n, read: read };
    });
    return `
    <div class="so-page so-notices">
      ${nav('消息通知', { right: '<button class="mc-head-text" onclick="SLX.mcReadAllNotices()">全部已读</button>' })}
      <div class="so-notice-date">${today.replace(/-/g, ' 年 ').replace(/ (\d+)$/, ' 月 $1 日')}</div>
      ${items.length ? items.map((it) => `
        <div class="so-notice-card mc-notice ${it.read ? 'is-read' : ''}" data-id="${esc(it.n.id)}" onclick="SLX.mcOpenNotice('${it.n.id}')">
          <div class="so-notice-t"><b>${esc(it.n.title)}</b>${it.read ? '' : '<i class="red-dot"></i>'}<span class="mc-notice-type">${esc(it.n.type || '通知')}</span></div>
          <p>${esc(it.n.text)}</p>
          <div class="mc-notice-foot"><span>${esc(it.n.time || '')}</span>${it.read ? '<em>已读</em>' : '<em class="unread">未读</em>'}</div>
        </div>`).join('')
        : soEmpty('暂无通知', '预约进度、订单状态与活动提醒会出现在这里')}
      <div class="so-bottom-space"></div>
    </div>`;
  };

  SLX.mcOpenNotice = function (id) {
    if (state.noticesRead.indexOf(id) < 0) { state.noticesRead.push(id); save(); }
    const n = (D.notifications || []).filter((x) => x.id === id)[0];
    if (!n) return;
    let action = '';
    if (n.id === 'n2') action = '<button class="btn btn-primary btn-block" onclick="SLX.closeModal();SLX.go(\'student/orders\')">查看预约订单</button>';
    else if (n.id === 'n3') action = '<button class="btn btn-primary btn-block" onclick="SLX.closeModal();SLX.go(\'student/quiz-result\')">查看留学规划报告</button>';
    else if (n.id === 'n4') action = '<button class="btn btn-primary btn-block" onclick="SLX.closeModal();SLX.go(\'student/lectures\')">查看直播安排</button>';
    else action = '<button class="btn btn-primary btn-block" onclick="SLX.closeModal()">我知道了</button>';
    SLX.render();
    SLX.modal(`
      <div class="mc-detail">
        <div class="mc-detail-tag">${esc(n.type || '通知')}</div>
        <h3>${esc(n.title)}</h3>
        <p class="mc-detail-text">${esc(n.text)}</p>
        <div class="mc-detail-time">${esc(n.time || '')}</div>
        <div class="mc-detail-act">${action}</div>
      </div>`);
  };

  /* ================= 聊天 ================= */
  const CHAT_FALLBACK = {
    cs: { name: '客服小闪', avatar: '客', color: '#1A1A1A', isAI: false },
    ch2: { name: '陈墨老师', avatar: '陈', color: '#1A1A1A' },
    ch3: { name: '范德堡学长 Allen', avatar: 'A', color: '#2EC2C8' }
  };
  function chatMeta(id) {
    const c = (D.chats || []).filter((x) => x.id === id)[0];
    if (c) return c;
    return Object.assign({ id: id, name: '聊天', avatar: '聊', color: '#1A1A1A' }, CHAT_FALLBACK[id] || {});
  }
  function chatThread(id) {
    if (!state.chatExtra[id]) {
      const seed = (D.chatThreads && D.chatThreads[id]) || [];
      state.chatExtra[id] = seed.map((m) => Object.assign({}, m));
    }
    return state.chatExtra[id];
  }
  SLX.chatThread = chatThread;

  function aiReply(text) {
    if (/选校|学校|大学|院校|梯度|定位/.test(text)) {
      return {
        text: '建议按「冲刺 3 所 + 稳妥 3 所 + 保底 2 所」搭建梯度。结合你目前的 GPA 3.82、雅思 7.0，美英新联申可以重点考虑 QS Top 30 的 CS / 数据相关项目。先做一次录取率测试，我可以帮你细化到具体院校和专业。',
        actions: [
          { label: '去做录取率测试', route: 'student/quiz' },
          { label: '看看推荐院校', route: 'student/college' }
        ]
      };
    }
    if (/背景提升|科研|实习|竞赛/.test(text)) {
      return {
        text: '背景提升建议围绕「1 段科研 + 1 段高相关实习」展开：大二下可以先联系导师进组，大三暑假完成一段远程或线下科研/实习，并尽量拿到推荐信。需要的话我可以帮你列一份时间规划表。',
        actions: [{ label: '查看科研营项目', route: 'student/projects' }]
      };
    }
    if (/文书|PS|个人陈述|essay|推荐信/.test(text)) {
      return {
        text: '文书可以按「高光经历 — 行动 — 结果」的结构展开，先列出 3 段最有代表性的经历，再针对每个项目的培养方向做匹配。建议至少预留 3 轮修改时间，也可以预约陈墨老师做 1 对 1 文书打磨。',
        actions: [{ label: '预约文书咨询', route: 'student/teacher/t1' }]
      };
    }
    if (/奖学金|费用|学费|预算|钱|生活费/.test(text)) {
      return {
        text: '费用方面，美国本科一年总花费约 40–60 万人民币，英国约 35–50 万，新加坡约 25–35 万。奖学金可关注院校 Merit-based 奖学金、院系助研/助教岗位，以及国家留学基金委等外部项目。',
        actions: [{ label: '查看招生项目', route: 'student/projects' }]
      };
    }
    if (/雅思|托福|语言|成绩|gre|gmat/i.test(text)) {
      return {
        text: '语言成绩建议尽早考出目标分：英国 G5 一般建议雅思 7.0（单项不低于 6.5），美国 Top 30 建议托福 105+；如果申请商科，GMAT 700+ 会更有竞争力。',
        actions: [{ label: '找语言规划老师', route: 'student/teachers' }]
      };
    }
    if (/签证|offer|录取|截止|时间线/.test(text)) {
      return {
        text: '建议按「语言出分 → 文书定稿 → 递交申请 → 面试/补材料 → 等 offer → 签证与行前」推进，热门院校截止多在 12 月至次年 1 月，提前 3 个月完成递交更稳妥。',
        actions: [{ label: '查看申请时间线', route: 'student/quiz-result' }]
      };
    }
    return {
      text: '收到～我已经记下你的问题。你可以补充一下目标国家、专业和目前的成绩，我会给出更具体的建议；也可以点击下方按钮做一次录取率测试。',
      actions: [{ label: '去做录取率测试', route: 'student/quiz' }]
    };
  }
  SLX.aiAutoReply = function (text) { return aiReply(text).text; };

  function csReply(text) {
    if (/订单|支付|付款|退款|取消/.test(text)) {
      return '关于订单：待支付订单可在「我的订单」中完成支付或取消；已预约的咨询支持在开始前 24 小时取消。需要我帮你查看具体订单吗？';
    }
    if (/预约|咨询|老师/.test(text)) {
      return '预约咨询可以在「名师」页面选择老师与时间段，提交后会有顾问与你确认。你也可以直接告诉我想咨询的方向，我帮你推荐合适的老师。';
    }
    if (/人工|客服|真人/.test(text)) {
      return '正在为你转接人工客服，工作时间 9:00–21:00。当前排队人数较少，预计 1 分钟内接入；你也可以先留下问题，客服上线后会第一时间回复。';
    }
    return '你好，我是客服小闪，关于留学规划、订单支付、预约改期等问题都可以问我。若需要人工协助，回复「人工」即可。';
  }

  SLX.mcChatTyping = function (id, on) {
    SLX.tmp.typing = SLX.tmp.typing || {};
    SLX.tmp.typing[id] = on;
  };

  SLX.sendChat = function (id) {
    const el = document.getElementById('chat-input');
    const text = (el && el.value || '').trim();
    if (!text) {
      toastErr('请输入消息内容');
      if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); }
      return;
    }
    const th = chatThread(id);
    th.push({ from: 'me', text: text, time: nowHM() });
    state.chatLast[id] = text;
    save();
    if (el) el.value = '';
    SLX.render();
    setTimeout(function () { mcScrollBottom(document.querySelector('#ai-msgs') ? '#ai-msgs' : '#chat-body'); }, 30);

    const c = chatMeta(id);
    SLX.mcChatTyping(id, true);
    setTimeout(function () {
      if ((location.hash || '').indexOf('student/chat/' + id) < 0) { SLX.mcChatTyping(id, false); return; }
      let reply;
      let replyFrom = 'other';
      if (id === 'ch1' || c.isAI) { reply = aiReply(text); replyFrom = 'ai'; }
      else if (id === 'cs') reply = { text: csReply(text) };
      else reply = { text: '收到你的消息啦，我稍后仔细看一下，会尽快回复你。如果比较紧急，可以先在「我的订单」里查看预约时间，或拨打顾问热线 400-888-0000。' };
      SLX.mcChatTyping(id, false);
      chatThread(id).push(Object.assign({ from: replyFrom, time: nowHM() }, reply));
      state.chatLast[id] = reply.text;
      save();
      SLX.render();
      setTimeout(function () { mcScrollBottom(document.querySelector('#ai-msgs') ? '#ai-msgs' : '#chat-body'); }, 30);
    }, 900);
  };

  SLX.mcChatQuick = function (id, text) {
    const input = document.getElementById('chat-input');
    if (input) { input.value = text; SLX.sendChat(id); }
  };

  SLX.views['student/chat/:id'] = function (params) {
    const id = params.id;
    const c = chatMeta(id);
    const th = chatThread(id);
    const isAI = !!c.isAI || id === 'ch1';
    if (state.chatUnread[id] !== 0) { state.chatUnread[id] = 0; save(); }
    const quick = id === 'ch1'
      ? ['帮我做选校定位', '文书怎么开始写', '奖学金怎么申请', '语言成绩规划']
      : id === 'cs'
        ? ['订单怎么支付', '如何取消预约', '转人工客服']
        : ['老师好，想咨询选校', '预约时间可以改吗', '文书初稿已发您'];
    const typing = SLX.tmp.typing && SLX.tmp.typing[id];
    const html = `
    <div class="so-page so-chat mc-chat">
      <div class="so-chat-nav">
        <button class="so-back" onclick="SLX.back()" aria-label="返回">${icon('back', 24)}</button>
        ${isAI ? `<img class="so-chat-ava" src="${img('so-ai-robot')}" alt="小闪">` : chatAvatar(c, 'sm', 'so-chat-ava')}
        <b>${esc(c.name)}</b>
        <span class="grow"></span>
        ${id === 'ch1' ? '<button class="so-chat-test" onclick="SLX.go(\'student/quiz\')">录取率测试</button>' : ''}
        ${id === 'ch2' ? '<button class="so-chat-test" onclick="SLX.go(\'student/booking/t1\')">预约咨询</button>' : ''}
      </div>
      <div class="so-chat-body" id="chat-body">
        ${th.length ? th.map(function (m) {
          if (m.from === 'me') {
            return `<div class="so-bubble me"><div class="so-bb">${esc(m.text)}</div>${ava(D.me.avatar || '满', 'sm')}</div>`;
          }
          if (m.from === 'ai') {
            return `<div class="so-bubble ai"><img class="so-bb-ava" src="${img('so-ai-robot')}" alt=""><div class="mc-bb-wrap"><div class="so-bb">${esc(m.text).replace(/\n/g, '<br>')}</div>${m.actions ? `<div class="mc-bb-acts">${m.actions.map((a) => `<button class="mc-bb-btn" onclick="SLX.go('${a.route}')">${esc(a.label)}</button>`).join('')}</div>` : ''}</div></div>`;
          }
          return `<div class="so-bubble other">${chatAvatar(c, 'sm', 'so-bb-ava')}<div class="mc-bb-wrap"><div class="so-bb">${esc(m.text).replace(/\n/g, '<br>')}</div>${m.actions ? `<div class="mc-bb-acts">${m.actions.map((a) => `<button class="mc-bb-btn" onclick="SLX.go('${a.route}')">${esc(a.label)}</button>`).join('')}</div>` : ''}</div></div>`;
        }).join('') : `<div class="so-empty"><img src="${img('so-empty-msg')}" alt=""><b>开始聊天吧</b><p>发送第一条消息</p></div>`}
        ${typing ? `<div class="so-bubble other">${chatAvatar(c, 'sm', 'so-bb-ava')}<div class="so-bb mc-typing"><i></i><i></i><i></i></div></div>` : ''}
      </div>
      <div class="mc-chat-quick">
        ${quick.map((q) => `<button class="so-hash-chip" onclick="SLX.mcChatQuick('${id}', this.dataset.q)" data-q="${esc(q)}">${esc(q)}</button>`).join('')}
      </div>
      <div class="so-chat-bar">
        <input id="chat-input" placeholder="输入消息…" autocomplete="off" onkeydown="if(event.key==='Enter')SLX.sendChat('${id}')">
        <button onclick="SLX.sendChat('${id}')" aria-label="发送">${icon('send', 20)}</button>
      </div>
    </div>`;
    setTimeout(function () { mcScrollBottom('#chat-body'); }, 60);
    return html;
  };

  /* ================= 我的 ================= */
  SLX.switchIdentity = function () { go('identity'); };
  SLX.switchTeacher = function () { go('identity'); };
  SLX.logout = function () {
    SLX.confirm({
      title: '退出登录', text: '退出后本地演示数据仍会保留，下次登录可继续体验。确定退出吗？',
      okText: '退出登录', cancelText: '再想想', danger: true,
      onOk: function () { state.loggedIn = false; save(); go('login'); }
    });
  };

  function signToday() { return state.signinDate === todayStr(); }
  SLX.mcSign = function () {
    if (signToday()) { toast('今天已经签到过啦，明天再来吧'); return; }
    const y = yesterdayStr();
    state.signinDays = state.signinDate === y ? state.signinDays + 1 : 1;
    state.signinDate = todayStr();
    state.points = (state.points || 0) + 5;
    save();
    toastOk('签到成功，积分 +5（已连续 ' + state.signinDays + ' 天）');
    SLX.render();
  };

  SLX.mcOpenScan = function () {
    const wrap = SLX.modal(`
      <div class="mc-scan">
        <div class="mc-scan-box">
          <div class="mc-scan-line"></div>
          <i class="mc-corner tl"></i><i class="mc-corner tr"></i><i class="mc-corner bl"></i><i class="mc-corner br"></i>
        </div>
        <p class="mc-scan-tip">将二维码 / 条形码放入框内</p>
        <div class="mc-scan-acts">
          <button class="btn btn-ghost" id="mc-scan-album">从相册选图</button>
          <button class="btn btn-primary" id="mc-scan-go">模拟扫码</button>
        </div>
      </div>`, { center: true, maskClose: false });
    const finish = function (source) {
      SLX.closeModal();
      SLX.modal(`
        <div class="mc-detail">
          <div class="mc-detail-tag">识别结果</div>
          <h3>扫码成功</h3>
          <p class="mc-detail-text">${source === 'album' ? '已从相册识别到一张二维码图片，内容为：' : '已识别到二维码，内容为：'}<br><b class="mc-qr-text">https://slx.example.com/invite?code=SLX2026</b></p>
          <div class="mc-detail-act">
            <button class="btn btn-ghost" onclick="SLX.closeModal()">关闭</button>
            <button class="btn btn-primary" onclick="SLX.closeModal();SLX.copy('https://slx.example.com/invite?code=SLX2026','链接已复制')">复制链接</button>
          </div>
        </div>`);
    };
    wrap.querySelector('#mc-scan-go').onclick = function () {
      const btn = this; btn.classList.add('is-loading'); btn.disabled = true;
      setTimeout(function () { finish('scan'); }, 1100);
    };
    wrap.querySelector('#mc-scan-album').onclick = function () {
      const input = document.createElement('input');
      input.type = 'file'; input.accept = 'image/*';
      input.onchange = function () {
        const btn = wrap.querySelector('#mc-scan-go');
        if (btn) { btn.classList.add('is-loading'); btn.disabled = true; }
        setTimeout(function () { finish('album'); }, 900);
      };
      input.click();
    };
  };

  SLX.mcOpenService = function () {
    SLX.sheet({
      title: '我的服务',
      items: [
        { label: '我的收藏', desc: '院校、专业、案例与帖子', onClick: function () { go('student/favorites'); } },
        { label: '我的选校', desc: '冲刺 / 稳妥 / 保底梯度管理', onClick: function () { go('student/choices'); } },
        { label: '我的订单', desc: '支付、预约与再次购买', onClick: function () { go('student/orders'); } },
        { label: '咨询记录', desc: '历史预约与顾问沟通', onClick: function () { go('student/consult'); } },
        { label: '我的预约', desc: '查看待开始的咨询安排', onClick: function () { go('student/orders'); } },
        { label: '录取率测试', desc: '生成专属选校梯度方案', onClick: function () { go('student/quiz'); } }
      ]
    });
  };

  SLX.mcOpenCoupons = function () {
    const list = state.coupons || [];
    SLX.modal(`
      <div class="mc-sheet-body">
        <div class="mc-modal-h"><b>我的优惠券</b><button class="mc-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="mc-coupon-list">
          ${list.map((c) => `
            <div class="mc-coupon ${c.claimed ? 'claimed' : ''}">
              <div class="mc-coupon-l"><b>${esc(c.amount)}</b><span>${esc(c.title)}</span></div>
              <div class="mc-coupon-r">
                <p>${esc(c.desc)}</p>
                <button class="btn btn-sm ${c.claimed ? 'btn-ghost' : 'btn-primary'}" data-id="${esc(c.id)}" onclick="SLX.mcClaimCoupon(this.dataset.id, this)">${c.claimed ? '已领取' : '立即领取'}</button>
              </div>
            </div>`).join('')}
        </div>
        <p class="mc-modal-note">优惠券为演示数据，领取后保存在本机；实际使用以结算页为准。</p>
      </div>`, { sheet: true });
  };
  SLX.mcClaimCoupon = function (id, btn) {
    const c = (state.coupons || []).filter((x) => x.id === id)[0];
    if (!c) return;
    if (c.claimed) { toast('该券已领取'); return; }
    c.claimed = true; save();
    toastOk('领取成功，可在下单时使用');
    if (btn) { btn.textContent = '已领取'; btn.className = 'btn btn-sm btn-ghost'; }
  };

  SLX.mcOpenMall = function () {
    SLX.sheet({
      title: '留学服务商城',
      items: [
        { label: '名师 1 对 1 咨询', desc: '选校定位 / 文书 / 面试辅导', onClick: function () { go('student/teachers'); } },
        { label: '背景提升项目', desc: '科研营、夏校、实习与学分课程', onClick: function () { go('student/projects'); } },
        { label: '语言培训课程', desc: '雅思 / 托福 / GRE 备考', onClick: function () { go('student/projects'); } },
        { label: '我的订单', desc: '查看已购服务与预约', onClick: function () { go('student/orders'); } }
      ]
    });
  };

  SLX.mcOpenRemit = function () {
    SLX.modal(`
      <div class="mc-sheet-body">
        <div class="mc-modal-h"><b>汇款 / 缴费</b><button class="mc-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="mc-form">
          <label class="mc-field"><span>汇款金额（元）</span><input id="mc-remit-amount" class="input" type="number" inputmode="decimal" placeholder="请输入金额，如 9900"></label>
          <label class="mc-field"><span>收款人 / 机构</span><input id="mc-remit-to" class="input" placeholder="如：闪留学科技有限公司"></label>
          <label class="mc-field"><span>汇款备注</span><input id="mc-remit-memo" class="input" placeholder="订单号 / 学生姓名（选填）"></label>
          <p class="mc-form-tip">演示环境不会真实扣款，提交后生成一条汇款申请记录。</p>
          <button class="btn btn-primary btn-block" id="mc-remit-submit">提交汇款申请</button>
        </div>
        ${(state.remitRecords || []).length ? `
          <div class="mc-remit-h">最近申请</div>
          ${state.remitRecords.slice(0, 3).map((r) => `
            <div class="mc-remit-item">
              <div><b>¥${esc(r.amount)}</b><span>${esc(r.to)}</span></div>
              <em>${esc(r.status)}</em>
            </div>`).join('')}` : ''}
      </div>`, { sheet: true });
    document.getElementById('mc-remit-submit').onclick = function () {
      const amount = document.getElementById('mc-remit-amount').value.trim();
      const to = document.getElementById('mc-remit-to').value.trim();
      const memo = document.getElementById('mc-remit-memo').value.trim();
      if (!amount || isNaN(Number(amount)) || Number(amount) <= 0) { toastErr('请输入正确的汇款金额'); return; }
      if (!to) { toastErr('请填写收款人 / 机构'); return; }
      const btn = this; btn.classList.add('is-loading'); btn.disabled = true;
      setTimeout(function () {
        state.remitRecords.unshift({ amount: amount, to: to, memo: memo, status: '待财务核对', at: nowHM() });
        if (state.remitRecords.length > 20) state.remitRecords.length = 20;
        save();
        SLX.closeModal();
        toastOk('汇款申请已提交，财务核对后将更新状态');
      }, 700);
    };
  };

  SLX.mcOpenVerify = function () {
    if (state.verified) {
      SLX.modal(`
        <div class="mc-detail">
          <div class="mc-verify-ok">${iconFill('check', 34)}</div>
          <h3>已完成实名认证</h3>
          <p class="mc-detail-text">认证信息：${esc(state.verifyInfo.name || '')}（${esc(state.verifyInfo.idNo || '').replace(/^(.{4}).*(.{4})$/, '$1**********$2')}）<br>认证时间：${esc(state.verifyInfo.at || '')}</p>
          <button class="btn btn-primary btn-block" onclick="SLX.closeModal()">知道了</button>
        </div>`);
      return;
    }
    SLX.modal(`
      <div class="mc-sheet-body">
        <div class="mc-modal-h"><b>实名认证</b><button class="mc-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="mc-form">
          <label class="mc-field"><span>真实姓名</span><input id="mc-v-name" class="input" placeholder="与证件一致的姓名"></label>
          <label class="mc-field"><span>证件号码</span><input id="mc-v-idno" class="input" maxlength="18" placeholder="身份证号 / 护照号"></label>
          <p class="mc-form-tip">信息仅用于演示认证流程，不会上传服务器。</p>
          <button class="btn btn-primary btn-block" id="mc-v-submit">提交认证</button>
        </div>
      </div>`, { sheet: true });
    document.getElementById('mc-v-submit').onclick = function () {
      const name = document.getElementById('mc-v-name').value.trim();
      const idNo = document.getElementById('mc-v-idno').value.trim();
      if (!name) { toastErr('请输入真实姓名'); return; }
      if (idNo.length < 6) { toastErr('请输入正确的证件号码'); return; }
      const btn = this; btn.classList.add('is-loading'); btn.disabled = true;
      setTimeout(function () {
        state.verified = true;
        state.verifyInfo = { name: name, idNo: idNo, at: todayStr() };
        save();
        SLX.closeModal();
        toastOk('实名认证成功');
        SLX.render();
      }, 700);
    };
  };

  SLX.mcInvite = function () {
    const code = 'SLX' + (state.profile.name || 'USER').slice(0, 2).toUpperCase() + '2026';
    SLX.copy('https://slx.example.com/invite?code=' + code, '邀请链接已复制，快分享给好友吧');
  };

  SLX.mcOpenAbout = function () {
    SLX.modal(`
      <div class="mc-sheet-body">
        <div class="mc-modal-h"><b>关于我们</b><button class="mc-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="mc-about-logo"><img src="${img('app-icon')}" alt=""></div>
        <h3 class="mc-about-name">闪留学 H5</h3>
        <p class="mc-about-ver">Version 2.0.0（DEMO）</p>
        <p class="mc-about-desc">闪留学是面向留学生的一站式申请服务平台，提供院校库、录取率测试、名师咨询、背景提升与 AI 小闪等能力。当前为前端演示版本，数据仅保存在本机浏览器。</p>
        <div class="mc-about-links">
          <button class="mc-link" onclick="SLX.mcOpenDoc('agreement')">《用户服务协议》</button>
          <button class="mc-link" onclick="SLX.mcOpenDoc('privacy')">《隐私政策》</button>
          <button class="mc-link" onclick="SLX.mcOpenDoc('license')">《开源组件声明》</button>
        </div>
      </div>`, { sheet: true });
  };

  SLX.mcOpenDoc = function (type) {
    const docs = {
      agreement: {
        t: '用户服务协议',
        body: '欢迎使用闪留学服务。本协议是您与闪留学之间就使用本平台所订立的协议。\n\n一、服务内容：平台为用户提供院校信息查询、留学规划、在线咨询、课程与项目报名等服务。\n二、账号与安全：您应妥善保管账号与验证码，因账号出借、泄露造成的损失由您自行承担。\n三、用户行为：您不得发布违法、虚假或侵犯他人权益的内容，不得干扰平台正常运行。\n四、订单与退款：付费服务的退款规则以具体商品说明与订单协议为准；演示环境不产生真实交易。\n五、协议变更：平台可根据业务调整更新本协议，更新后将在页面公示。'
      },
      privacy: {
        t: '隐私政策',
        body: '我们非常重视您的个人信息保护。本演示版本仅在您的浏览器本地保存收藏、订单状态、聊天记录等数据，不会上传至服务器。\n\n一、收集范围：为完成演示，我们会记录您填写的昵称、学校、成绩等资料。\n二、使用方式：上述信息仅用于页面展示、状态持久化与演示交互。\n三、存储与删除：数据保存在浏览器 localStorage 中，您可通过「设置 - 重置演示数据」一键清除。\n四、第三方：演示页面引用的图片资源由对象存储提供，不包含账号体系信息。'
      },
      license: {
        t: '开源组件声明',
        body: '本产品使用了以下开源组件：\n• 原生 JavaScript（ES2017）\n• 自研设计令牌与图标体系\n• 系统字体 PingFang SC / Noto Sans SC\n\n本页面所有院校、教师、订单与聊天数据均为虚构的演示数据，不代表任何真实机构或个人。'
      }
    };
    const d = docs[type] || docs.agreement;
    SLX.modal(`
      <div class="mc-sheet-body">
        <div class="mc-modal-h"><b>${esc(d.t)}</b><button class="mc-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="mc-doc">${esc(d.body).replace(/\n/g, '<br>')}</div>
        <button class="btn btn-primary btn-block mt12" onclick="SLX.closeModal()">我已阅读</button>
      </div>`, { sheet: true });
  };

  SLX.mcOpenSettings = function () {
    const s = state.settings;
    const row = (key, label, desc) => `
      <div class="mc-set-row">
        <div class="grow"><b>${label}</b><p>${desc}</p></div>
        <button class="mc-switch ${s[key] ? 'on' : ''}" data-key="${key}" onclick="SLX.mcToggleSetting(this.dataset.key, this)" role="switch" aria-checked="${s[key] ? 'true' : 'false'}"><i></i></button>
      </div>`;
    SLX.modal(`
      <div class="mc-sheet-body">
        <div class="mc-modal-h"><b>设置</b><button class="mc-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="mc-set-group">
          ${row('notify', '消息通知', '订单状态、预约提醒与评论回复')}
          ${row('sound', '提示音', '新消息与操作成功的声音反馈')}
          ${row('privacy', '隐私模式', '不在公开页面展示我的成绩与目标院校')}
          ${row('autoPlay', '自动播放', 'Wi-Fi 环境下自动播放课程视频')}
        </div>
        <div class="mc-set-group">
          <button class="mc-set-line" onclick="SLX.mcClearCache()"><span>清理缓存</span><em>12.6 MB</em>${icon('right', 16)}</button>
          <button class="mc-set-line" onclick="SLX.mcOpenAbout()"><span>关于我们</span><em>v2.0.0</em>${icon('right', 16)}</button>
          <button class="mc-set-line danger" onclick="SLX.resetDemo()"><span>重置演示数据</span>${icon('right', 16)}</button>
        </div>
        <p class="mc-modal-note">设置会自动保存在本机，刷新后仍然生效。</p>
      </div>`, { sheet: true });
  };
  SLX.mcToggleSetting = function (key, btn) {
    state.settings[key] = !state.settings[key];
    save();
    if (btn) {
      btn.classList.toggle('on', state.settings[key]);
      btn.setAttribute('aria-checked', state.settings[key] ? 'true' : 'false');
    }
    toast(state.settings[key] ? '已开启' : '已关闭');
  };
  SLX.mcClearCache = function () {
    SLX.confirm({
      title: '清理缓存', text: '将清理图片与临时文件缓存（不会删除您的收藏、订单与聊天记录），确定继续吗？',
      okText: '清理', cancelText: '取消',
      onOk: function () { toastOk('缓存已清理（12.6 MB）'); }
    });
  };

  SLX.views['student/me'] = function () {
    const p = meProfile();
    const favN = (state.favorites || []).length;
    const choiceN = (state.choices || []).length;
    const orderN = allOrders().length;
    const bookN = bookingCount();
    const signed = signToday();
    const grid4 = [
      { img: 'so-me-mall', name: '商城', act: 'SLX.mcOpenMall()' },
      { img: 'so-me-coupon', name: '优惠券', act: 'SLX.mcOpenCoupons()' },
      { img: 'so-me-consult', name: '咨询记录', act: "SLX.go('student/consult')" },
      { img: 'so-me-remit', name: '汇款', act: 'SLX.mcOpenRemit()' }
    ];
    const services = [
      { ic: 'service', name: '我的服务', act: 'SLX.mcOpenService()' },
      { ic: 'pie', name: '录取率测试', act: "SLX.go('student/quiz')" },
      { ic: 'pen', name: '其他测试', act: "SLX.go('student/quiz-result')" },
      { ic: 'sync', name: '学分转化', act: "SLX.go('student/projects')" }
    ];
    const rows = [
      { ic: 'star', name: '我的收藏', extra: favN ? String(favN) : '', act: "SLX.go('student/favorites')" },
      { ic: 'book', name: '我的选校', extra: choiceN ? String(choiceN) : '', act: "SLX.go('student/choices')" },
      { ic: 'shop', name: '我的订单', extra: orderN ? String(orderN) : '', act: "SLX.go('student/orders')" },
      { ic: 'idcard', name: '实名认证', extra: state.verified ? '已认证' : '', act: 'SLX.mcOpenVerify()' },
      { ic: 'gift', name: '邀请好友', extra: '', act: 'SLX.mcInvite()' },
      { ic: 'shield', name: '关于我们', extra: 'v2.0.0', act: 'SLX.mcOpenAbout()' }
    ];
    return `
    <div class="so-page so-me">
      <div class="so-me-hero">
        <div class="so-me-top">
          <button class="so-iconbtn" onclick="SLX.mcOpenScan()" aria-label="扫一扫">${soIcon('scan', 24, 2)}</button>
          <div class="so-me-topr">
            <button onclick="SLX.go('student/chat/cs')" aria-label="客服">${soIcon('headset', 24, 2)}</button>
            <button onclick="SLX.mcOpenSettings()" aria-label="设置">${icon('set', 24)}</button>
            <button onclick="SLX.go('student/messages')" aria-label="消息">${icon('message', 24)}</button>
          </div>
        </div>
        <div class="so-me-profile" onclick="SLX.go('student/profile')">
          <img class="so-me-ava" src="${img(p.avatarImg)}" alt="">
          <div class="grow">
            <div class="so-me-name">${esc(p.name)}<i class="so-vbadge">${iconFill('check', 12)}</i></div>
            <div class="so-me-fans">关注 ${followCount()}　粉丝 1.0w</div>
          </div>
          <span class="so-me-home">个人主页 ${icon('right', 16)}</span>
        </div>
      </div>

      <div class="mc-stats">
        <button class="mc-stat" onclick="SLX.go('student/favorites')"><b>${favN}</b><span>收藏</span></button>
        <button class="mc-stat" onclick="SLX.go('student/choices')"><b>${choiceN}</b><span>选校</span></button>
        <button class="mc-stat" onclick="SLX.go('student/consult')"><b>${bookN}</b><span>预约</span></button>
        <button class="mc-stat" onclick="SLX.mcOpenCoupons()"><b>${state.points || 0}</b><span>积分</span></button>
      </div>

      <div class="so-me-card so-me-grid4">
        ${grid4.map((g) => `
          <button class="so-g4" onclick="${g.act}">
            <img src="${img(g.img)}" alt=""><span>${g.name}</span>
          </button>`).join('')}
      </div>

      <div class="so-me-points">
        <div class="so-points-l">
          <svg class="so-star-fill" width="20" height="20" viewBox="0 0 24 24" fill="#fff" stroke="none"><path d="m12 3 2.8 5.8 6.2.9-4.5 4.4 1 6.3L12 17.6 6.5 20.4l1-6.3L3 9.7l6.2-.9z"/></svg>
          <span>我的积分 <b>${state.points || 0}</b></span>
          <em class="mc-streak">连续签到 ${state.signinDays || 0} 天</em>
        </div>
        <button class="so-sign ${signed ? 'is-done' : ''}" ${signed ? 'disabled' : ''} onclick="SLX.mcSign()">${signed ? '已签到' : '去签到'}</button>
        <i class="so-points-tri"></i>
      </div>

      <div class="so-me-card so-me-services">
        ${services.map((s) => `
          <button class="so-svc" onclick="${s.act}">
            <span class="so-svc-ic">${soIcon(s.ic, 28, 1.9)}<i></i></span>
            <span>${s.name}</span>
          </button>`).join('')}
      </div>

      <div class="so-me-card so-me-rows">
        ${rows.map((r, i) => `
          <button class="so-row ${i < rows.length - 1 ? 'border' : ''}" onclick="${r.act}">
            <span class="so-row-ic">${soIcon(r.ic, 22, 1.9)}</span>
            <span class="grow">${r.name}</span>
            ${r.extra ? `<em class="${r.name === '实名认证' && state.verified ? 'mc-verified' : ''}">${esc(r.extra)}</em>` : ''}
            ${icon('right', 18)}
          </button>`).join('')}
      </div>

      <div class="so-me-card so-me-rows">
        <button class="so-row border" onclick="SLX.go('student/ai')">
          <span class="so-row-ic">${icon('ai', 22)}</span><span class="grow">AI 小闪</span>${icon('right', 18)}
        </button>
        <button class="so-row" onclick="SLX.go('student/translate')">
          <span class="so-row-ic">${icon('translate', 22)}</span><span class="grow">翻译助手</span>${icon('right', 18)}
        </button>
      </div>

      <div class="so-me-actions">
        <button class="so-btn-outline" onclick="SLX.switchIdentity()">${icon('users', 18)} 切换身份</button>
        <button class="so-btn-logout" onclick="SLX.logout()">${icon('logout', 18)} 退出登录</button>
      </div>
      <button class="mc-reset-link" onclick="SLX.resetDemo()">重置演示数据</button>
      <div class="so-me-version">闪留学 H5 v2.0.0 · 数据仅保存在本机</div>
      <div class="so-bottom-space"></div>
    </div>`;
  };

  /* ================= 个人主页 ================= */
  SLX.tmp.profileTab = SLX.tmp.profileTab || '动态';
  SLX.setProfileTab = function (t) { SLX.tmp.profileTab = t; SLX.render(); };

  SLX.mcEditProfile = function () {
    const p = meProfile();
    const f = (label, id, val, ph, type) => `
      <label class="mc-field"><span>${label}</span>
        <input id="${id}" class="input" type="${type || 'text'}" placeholder="${ph || ''}" value="${esc(val || '')}">
      </label>`;
    SLX.modal(`
      <div class="mc-sheet-body">
        <div class="mc-modal-h"><b>编辑资料</b><button class="mc-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="mc-form">
          ${f('昵称', 'ep-name', p.name, '请输入昵称')}
          ${f('在读学校', 'ep-school', p.school, '如：浙江大学 · 大三')}
          ${f('申请专业', 'ep-major', p.major, '如：计算机科学')}
          <div class="mc-form-2">
            ${f('GPA', 'ep-gpa', p.gpa, '如 3.82 / 4.0')}
            ${f('语言成绩', 'ep-ielts', p.ielts, '如 雅思 7.0')}
          </div>
          ${f('目标国家 / 地区', 'ep-target', p.target, '如：美国 · 英国 · 新加坡')}
          <label class="mc-field"><span>个人简介</span>
            <textarea id="ep-intro" class="textarea" rows="3" maxlength="120" placeholder="介绍一下你的背景与申请目标">${esc(p.intro || '')}</textarea>
          </label>
          <button class="btn btn-primary btn-block" id="ep-save">保存资料</button>
        </div>
      </div>`, { sheet: true });
    document.getElementById('ep-save').onclick = function () {
      const name = document.getElementById('ep-name').value.trim();
      if (!name) { toastErr('昵称不能为空'); return; }
      const data = {
        name: name,
        school: document.getElementById('ep-school').value.trim(),
        major: document.getElementById('ep-major').value.trim(),
        gpa: document.getElementById('ep-gpa').value.trim(),
        ielts: document.getElementById('ep-ielts').value.trim(),
        target: document.getElementById('ep-target').value.trim(),
        intro: document.getElementById('ep-intro').value.trim()
      };
      Object.assign(state.profile, data);
      if (state.soMe) { state.soMe.name = data.name; }
      save();
      SLX.closeModal();
      toastOk('资料已保存');
      SLX.render();
    };
  };

  SLX.mcProfileMore = function () {
    SLX.sheet({
      items: [
        { label: '分享我的主页', desc: '复制主页链接', onClick: function () { SLX.copy('https://slx.example.com/u/' + encodeURIComponent(meProfile().name), '主页链接已复制'); } },
        { label: '编辑资料', onClick: SLX.mcEditProfile },
        { label: '我的收藏', onClick: function () { go('student/favorites'); } }
      ]
    });
  };

  SLX.views['student/profile'] = function () {
    const p = meProfile();
    const tab = SLX.tmp.profileTab;
    const name = p.name;
    const mine = allFeed().filter((x) => {
      const inExtra = (state.postsExtra || []).some((e) => e.id === x.id);
      return inExtra || x.author === name || x.author === D.me.name;
    });
    const arch = [
      { k: '在读学校', v: p.school },
      { k: '申请专业', v: p.major },
      { k: 'GPA', v: p.gpa },
      { k: '语言成绩', v: p.ielts },
      { k: '目标国家', v: p.target }
    ];
    return `
    <div class="so-profile mc-profile">
      <div class="so-profile-hero">
        <div class="so-profile-nav">
          <button class="so-back white" onclick="SLX.back()">${icon('back', 24)}</button>
          <span class="grow"></span>
          <button class="so-iconbtn" style="color:#fff" onclick="SLX.mcProfileMore()" aria-label="更多">${icon('more', 22)}</button>
        </div>
        <div class="so-profile-mascot"></div>
      </div>
      <div class="so-profile-card">
        <img class="so-profile-ava" src="${img(p.avatarImg)}" alt="">
        <button class="so-edit" onclick="SLX.mcEditProfile()">编辑资料</button>
        <div class="so-profile-name">${esc(p.name)}<i class="so-vbadge">${iconFill('check', 12)}</i></div>
        <p class="so-profile-bio">${esc(p.intro || '这个人很懒，还没有填写个人简介～')}</p>
        <div class="so-profile-fans">关注 ${followCount()}　粉丝 1.0w　获赞 ${(state.postsExtra || []).length * 12 + 36}</div>
      </div>
      <div class="so-profile-tabs">
        <button class="${tab === '动态' ? 'on' : ''}" onclick="SLX.setProfileTab('动态')">动态<i></i></button>
        <button class="${tab === '档案' ? 'on' : ''}" onclick="SLX.setProfileTab('档案')">档案<i></i></button>
      </div>
      ${tab === '动态' ? `
        ${mine.length ? `<div class="so-waterfall so-profile-grid">
          ${mine.map((x) => `
            <article class="so-card" onclick="SLX.go('student/post/${x.id}')">
              <div class="so-card-img"><img src="${img(x.cover || 'so-post-cover')}" alt=""></div>
              <div class="so-card-bd">
                <h3>${esc(x.title)}</h3>
                <div class="so-card-meta">${ava(x.author, 'xs', null, x.avatarImg)}<span class="so-card-name">${esc(x.author)}</span>
                  <span class="so-like">${icon('heart', 16)}<b>${x.likes || 0}</b></span>
                </div>
              </div>
            </article>`).join('')}
        </div>` : soEmpty('还没有发布动态', '分享你的申请日常、选校心得，会被更多同学看到', '去发布', 'student/post-new', 'so-empty-msg')}
        <div class="so-fixed-bottom"><button class="so-btn-y block" onclick="SLX.go('student/post-new')">发布动态</button></div>
      ` : `
        <div class="mc-arch">
          <div class="mc-arch-card">
            <div class="mc-arch-h">教育背景</div>
            ${arch.map((a) => `
              <div class="mc-arch-row"><span>${esc(a.k)}</span><b>${esc(a.v || '未填写')}</b></div>`).join('')}
          </div>
          <div class="mc-arch-card">
            <div class="mc-arch-h">申请标签</div>
            <div class="mc-arch-tags">
              ${(p.target || '').split(/[·\/、,]/).map((t) => t.trim()).filter(Boolean).map((t) => `<span class="tag tag-y">${esc(t)}</span>`).join('') || '<span class="tag">暂未设置目标国家</span>'}
              <span class="tag tag-b">${esc(p.major || '未定专业')}</span>
            </div>
          </div>
          <div class="mc-arch-card">
            <div class="mc-arch-h">个人简介</div>
            <p class="mc-arch-intro">${esc(p.intro || '暂未填写简介，点击右上角「编辑资料」补充吧。')}</p>
          </div>
          <button class="btn btn-primary btn-block" onclick="SLX.mcEditProfile()">编辑档案</button>
        </div>
      `}
      <div class="so-bottom-space"></div>
    </div>`;
  };

  /* ================= 咨询记录 ================= */
  function consultList() {
    const seed = [
      { id: 'c1', name: '葛潇潇', img: 'so-consult-1', teacherId: 't1', time: '2026-01-18 10:30', desc: '美国本科选校定位与文书规划', status: '已完成', type: '1 对 1 咨询' },
      { id: 'c2', name: '苏一鸣', img: 'so-consult-2', teacherId: 't2', time: '2026-01-16 15:00', desc: '英国 G5 笔试面试准备', status: '已完成', type: '1 对 1 咨询' }
    ];
    const booked = (state.bookingList || []).map((b, i) => ({
      id: b.id || ('bk' + i),
      name: b.teacherName || b.name || '预约顾问',
      img: 'so-consult-1',
      teacherId: b.teacherId || b.tid || b.id || 't1',
      time: b.time || b.bookTime || '待确认',
      desc: b.desc || b.topic || '留学规划咨询',
      status: b.status || '待确认',
      type: b.type || '1 对 1 咨询'
    }));
    const orders = (D.orders || []).filter((o) => o.status === '已预约').map((o) => ({
      id: o.id, name: '陈墨老师', img: 'so-consult-1', teacherId: 't1',
      time: o.time, desc: o.name, status: '已预约', type: '名师咨询'
    }));
    return booked.concat(orders).concat(seed);
  }
  // 咨询记录按 teacherId 解析名师：头像走 SLX.teacherAvatar，显示名师姓名（消除同一咨询插画重复与「学员名+老师」语义冲突）
  function consultTeacher(c) {
    const ts = D.teachers || [];
    const t = ts.filter((x) => x.id === (c && c.teacherId))[0];
    return t || { id: (c && c.teacherId) || '', name: (c && c.name) || '预约顾问', color: '#FFF202' };
  }
  function consultName(c) {
    const t = consultTeacher(c);
    return t.id && t.name ? t.name + '老师' : ((c && c.name) || '预约顾问');
  }
  SLX.mcOpenConsult = function (id) {
    const c = consultList().filter((x) => x.id === id)[0];
    if (!c) return;
    SLX.modal(`
      <div class="mc-sheet-body">
        <div class="mc-modal-h"><b>咨询详情</b><button class="mc-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="mc-consult-detail">
          ${SLX.teacherAvatar(consultTeacher(c), 'mc-consult-ava')}
          <div class="grow">
            <b>${esc(consultName(c))}</b>
            <div class="mc-consult-time">${esc(c.time)}</div>
            <span class="tag ${c.status === '已完成' ? 'tag-g' : 'tag-o'}">${esc(c.status)}</span>
          </div>
        </div>
        <div class="mc-detail-lines">
          <div><span>咨询类型</span><b>${esc(c.type)}</b></div>
          <div><span>咨询内容</span><b>${esc(c.desc)}</b></div>
        </div>
        <div class="mc-detail-act">
          <button class="btn btn-ghost" onclick="SLX.closeModal();SLX.go('student/consult')">返回列表</button>
          <button class="btn btn-primary" onclick="SLX.closeModal();SLX.go('student/teacher/${c.teacherId || 't1'}')">再次咨询</button>
        </div>
      </div>`, { sheet: true });
  };

  SLX.views['student/consult'] = function () {
    const list = consultList();
    return `
    <div class="so-page">
      ${nav('咨询记录')}
      <div class="so-consult-list">
        ${list.length ? list.map((c) => `
          <div class="so-consult-card" data-id="${esc(c.id)}" onclick="SLX.mcOpenConsult('${esc(c.id)}')">
            ${SLX.teacherAvatar(consultTeacher(c), 'so-consult-ava')}
            <div class="grow">
              <div class="mc-consult-top"><b>${esc(consultName(c))}</b><span class="tag ${c.status === '已完成' ? 'tag-g' : 'tag-o'}">${esc(c.status)}</span></div>
              <div class="so-consult-time">${esc(c.time)}</div>
              <p>${esc(c.desc)}</p>
            </div>
            ${icon('right', 18)}
          </div>`).join('') : soEmpty('暂无咨询记录', '预约名师 1 对 1 咨询，获得专属申请方案', '去预约', 'student/teachers')}
      </div>
      <div class="so-bottom-space"></div>
    </div>`;
  };

  /* ================= 我的收藏 ================= */
  SLX.tmp.favTab = SLX.tmp.favTab || '院校';
  SLX.setFavTab = function (t) { SLX.tmp.favTab = t; SLX.render(); };
  SLX.removeFav = function (id) {
    SLX.fav(id);
    toastOk('已取消收藏');
    SLX.render();
  };
  SLX.mcToggleSubFav = function (kind, id) {
    const arr = state.favSub[kind] || [];
    const i = arr.indexOf(id);
    if (i >= 0) arr.splice(i, 1); else arr.push(id);
    save();
    toast(i >= 0 ? '已取消收藏' : '已加入收藏');
    SLX.render();
  };
  SLX.mcFavStars = function () {
    return Object.assign({}, state.stars || {}, (SLX.tmp && SLX.tmp.stars) || {});
  };

  SLX.views['student/favorites'] = function () {
    const tab = SLX.tmp.favTab;
    const tabs = ['院校', '专业', '案例', '名师', '帖子', '话题'];
    const unis = (state.favorites || []).map(SLX.uid).filter(Boolean);
    let body = '';
    if (tab === '院校') {
      body = unis.length ? `<div class="so-fav-list">
        ${unis.map((u) => `
          <div class="so-fav-card">
            <a href="#/student/university/${u.id}" class="grow mc-fav-main">
              ${SLX.uniLogo(u, 'so-fav-logo')}
              <div class="grow" style="min-width:0">
                <b class="ellipsis">${esc(u.name)}</b>
                <div class="ellipsis so-sub">${esc(u.en)}</div>
                <div class="so-sub">${esc(u.country)} · QS ${u.qs}</div>
              </div>
            </a>
            <button class="so-mini-outline" onclick="SLX.removeFav('${u.id}')">取消收藏</button>
          </div>`).join('')}
      </div>` : soEmpty('还没有收藏院校', '在院校库中收藏目标学校，方便随时对比', '去院校库', 'student/college', 'so-empty-fav');
    } else if (tab === '专业') {
      const list = (state.favSub.major || []).map(SLX.mid).filter(Boolean);
      body = list.length ? `<div class="so-fav-list">${list.map((m) => `
        <div class="so-fav-card">
          <a href="#/student/major/${m.id}" class="grow mc-fav-main">
            <span class="mc-mini-cover" style="background:${m.color || '#1A1A1A'}">${esc(m.name.slice(0, 1))}</span>
            <div class="grow" style="min-width:0">
              <b class="ellipsis">${esc(m.name)}</b>
              <div class="ellipsis so-sub">${esc(m.en)}</div>
              <div class="so-sub">${esc(m.field)} · 热度 ${esc(m.hot)}</div>
            </div>
          </a>
          <button class="so-mini-outline" onclick="SLX.mcToggleSubFav('major','${m.id}')">取消收藏</button>
        </div>`).join('')}</div>`
        : soEmpty('还没有收藏专业', '在专业库中查看热门专业与申请要求', '去专业库', 'student/majors', 'so-empty-fav');
    } else if (tab === '案例') {
      const list = (state.favSub.case || []).map((id) => (D.cases || []).filter((c) => c.id === id)[0]).filter(Boolean);
      body = list.length ? `<div class="so-fav-list">${list.map((c) => `
        <div class="so-fav-card">
          <a href="#/student/case/${c.id}" class="grow" style="min-width:0">
            <b class="ellipsis">${esc(c.name)}</b>
            <div class="so-sub">${esc(c.school)} · ${esc(c.gpa)} · ${esc(c.lang)}</div>
          </a>
          <button class="so-mini-outline" onclick="SLX.mcToggleSubFav('case','${c.id}')">取消收藏</button>
        </div>`).join('')}</div>`
        : soEmpty('还没有收藏录取案例', '看看学长学姐的真实申请故事', '去案例库', 'student/cases', 'so-empty-fav');
    } else if (tab === '名师') {
      const list = (state.favSub.teacher || []).map((id) => (D.teachers || []).filter((t) => t.id === id)[0]).filter(Boolean);
      body = list.length ? `<div class="so-fav-list">${list.map((t) => `
        <div class="so-fav-card">
          <a href="#/student/teacher/${t.id}" class="grow mc-fav-main">
            ${SLX.teacherAvatar(t, 'so-fav-teacher')}
            <div class="grow" style="min-width:0">
              <b class="ellipsis">${esc(t.name)} · ${esc(t.title)}</b>
              <div class="so-sub">${esc(t.school)} · 评分 ${esc(t.rating)}</div>
            </div>
          </a>
          <button class="so-mini-outline" onclick="SLX.mcToggleSubFav('teacher','${t.id}')">取消收藏</button>
        </div>`).join('')}</div>`
        : soEmpty('还没有收藏名师', '收藏心仪的顾问，预约时更方便', '去找老师', 'student/teachers', 'so-empty-fav');
    } else if (tab === '帖子') {
      const stars = SLX.mcFavStars();
      const list = allFeed().filter((p) => stars[p.id]);
      body = list.length ? `<div class="so-fav-list">${list.map((p) => `
        <div class="so-fav-card">
          <a href="#/student/post/${p.id}" class="grow" style="min-width:0">
            <b class="ellipsis">${esc(p.title)}</b>
            <div class="so-sub">${esc(p.author)} · ${esc(p.time || '')}</div>
          </a>
          <button class="so-mini-outline" onclick="SLX.mcUnstar('${p.id}')">取消收藏</button>
        </div>`).join('')}</div>`
        : soEmpty('还没有收藏帖子', '在圈子里看到好内容可以点星收藏', '去圈子', 'student/community', 'so-empty-fav');
    } else {
      const list = (state.favSub.topic || []).map((name) => (SO_TOPICS || []).filter((t) => t.name === name)[0]).filter(Boolean);
      body = list.length ? `<div class="so-fav-list">${list.map((t) => `
        <div class="so-fav-card">
          <a href="#/student/topic" class="grow" style="min-width:0">
            <b class="ellipsis">${esc(t.name)}</b>
            <div class="so-sub">${esc(t.views)} 浏览 · ${esc(t.dynamics)} 动态</div>
          </a>
          <button class="so-mini-outline" onclick="SLX.mcToggleTopic('${esc(t.name)}')">取消收藏</button>
        </div>`).join('')}</div>`
        : soEmpty('还没有收藏话题', '加入感兴趣的留学话题', '去圈子', 'student/community', 'so-empty-fav');
    }
    return `
    <div class="so-page">
      ${nav('我的收藏')}
      <div class="so-fav-tabs">
        ${tabs.map((t) => `<button class="${tab === t ? 'on' : ''}" onclick="SLX.setFavTab('${t}')">${t}</button>`).join('')}
      </div>
      ${body}
      <div class="so-bottom-space"></div>
    </div>`;
  };
  SLX.mcUnstar = function (pid) {
    if (state.stars) state.stars[pid] = false;
    if (SLX.tmp.stars) SLX.tmp.stars[pid] = false;
    save();
    toastOk('已取消收藏');
    SLX.render();
  };
  SLX.mcToggleTopic = function (name) {
    const arr = state.favSub.topic || [];
    const i = arr.indexOf(name);
    if (i >= 0) arr.splice(i, 1); else arr.push(name);
    save();
    SLX.render();
  };

  /* ================= 我的选校 ================= */
  const LEVELS = ['冲刺', '稳妥', '保底'];
  function defaultLevel(u) {
    const qs = u.qs || 999;
    if (qs <= 10) return '冲刺';
    if (qs <= 60) return '稳妥';
    return '保底';
  }
  SLX.mcCycleLevel = function (id) {
    const u = SLX.uid(id);
    if (!u) return;
    const cur = state.choiceLevel[id] || defaultLevel(u);
    const next = LEVELS[(LEVELS.indexOf(cur) + 1) % LEVELS.length];
    state.choiceLevel[id] = next;
    save();
    toastOk('已调整为「' + next + '」');
    SLX.render();
  };
  SLX.removeChoice = function (id) {
    SLX.confirm({
      title: '移出选校清单', text: '确定将这所院校从选校列表中移除吗？',
      okText: '移出', cancelText: '取消', danger: true,
      onOk: function () { SLX.choice(id); save(); toastOk('已移出选校列表'); SLX.render(); }
    });
  };
  SLX.mcCompare = function () {
    const ids = (state.choices || []).slice(0, 3);
    const list = ids.map(SLX.uid).filter(Boolean);
    if (list.length < 2) { toastErr('至少选择 2 所院校才能对比'); return; }
    const rows = [
      ['QS 排名', (u) => u.qs],
      ['国家 / 地区', (u) => u.country],
      ['城市', (u) => u.city],
      ['类型', (u) => u.type],
      ['学费', (u) => u.tuition],
      ['申请截止', (u) => u.deadline],
      ['录取率', (u) => u.rate],
      ['申请人数', (u) => u.stats ? u.stats.applied : '—']
    ];
    SLX.modal(`
      <div class="mc-sheet-body mc-cmp">
        <div class="mc-modal-h"><b>院校对比</b><button class="mc-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="mc-cmp-scroll">
          <table class="mc-cmp-table">
            <thead><tr><th></th>${list.map((u) => `<th><div class="mc-cmp-name">${esc(u.name)}</div><div class="mc-cmp-en">${esc(u.en)}</div></th>`).join('')}</tr></thead>
            <tbody>
              ${rows.map((r) => `<tr><td class="mc-cmp-k">${r[0]}</td>${list.map((u) => `<td>${esc(String(r[1](u)))}</td>`).join('')}</tr>`).join('')}
            </tbody>
          </table>
        </div>
        <button class="btn btn-primary btn-block mt12" onclick="SLX.closeModal()">完成对比</button>
      </div>`, { sheet: true });
  };

  SLX.views['student/choices'] = function () {
    const list = (state.choices || []).map(SLX.uid).filter(Boolean);
    return `
    <div class="so-page">
      <div class="so-head">
        <button class="so-back" onclick="SLX.back()">${icon('back', 24)}</button>
        <div class="so-head-t">我的选校</div>
        <div class="so-head-r"><button class="so-compare" onclick="SLX.mcCompare()">对比</button></div>
      </div>
      <div class="mc-choice-summary">
        <span class="tag tag-o">冲刺 ${list.filter((u) => (state.choiceLevel[u.id] || defaultLevel(u)) === '冲刺').length}</span>
        <span class="tag tag-y">稳妥 ${list.filter((u) => (state.choiceLevel[u.id] || defaultLevel(u)) === '稳妥').length}</span>
        <span class="tag tag-g">保底 ${list.filter((u) => (state.choiceLevel[u.id] || defaultLevel(u)) === '保底').length}</span>
      </div>
      <div class="so-choice-list">
        ${list.length ? list.map((u, i) => {
          const lv = state.choiceLevel[u.id] || defaultLevel(u);
          const cls = lv === '冲刺' ? 'lv-rush' : lv === '稳妥' ? 'lv-safe' : 'lv-back';
          return `
          <div class="so-choice-card mc-choice">
            <span class="so-rank">#${u.qs || (120 + i)}</span>
            ${SLX.uniLogo(u, 'so-choice-logo')}
            <a href="#/student/university/${u.id}" class="grow" style="min-width:0">
              <b class="ellipsis">${esc(u.name)}</b>
              <p>${esc(u.country)} · ${esc(u.city)} · 已有 ${163 + i * 17} 人选择</p>
            </a>
            <button class="mc-level ${cls}" onclick="SLX.mcCycleLevel('${u.id}')">${lv}</button>
            <button class="so-more" onclick="SLX.removeChoice('${u.id}')" aria-label="移除">${soIcon('dots', 22)}</button>
          </div>`;
        }).join('') : `
          <div class="so-choice-empty">${soEmpty('还没有添加选校', '在院校详情中点击「加入选校」，搭建冲刺 / 稳妥 / 保底梯度', '去选校', 'student/college', 'so-empty-order')}</div>`}
      </div>
      <div class="so-fixed-bottom">
        <button class="so-btn-y block" onclick="SLX.go('student/college')">+ 添加选校</button>
      </div>
    </div>`;
  };

  /* ================= 我的订单 ================= */
  function allOrders() {
    const norm = (o, source) => ({
      id: String(o.id || o.orderId || ('x' + Math.random().toString(36).slice(2, 8))),
      name: o.name || o.title || o.projectName || '留学服务',
      price: o.price || o.amount || o.fee || '0',
      time: o.time || o.createdAt || o.createTime || '',
      status: o.status || '待支付',
      source: source || o.source || 'seed',
      teacher: o.teacher || o.teacherName || '',
      no: o.no || o.orderNo || ''
    });
    const seed = (D.orders || []).map((o) => norm(o, 'seed'));
    const extra = (state.ordersExtra || []).map((o) => norm(o, 'mine'));
    const ext = (state.extOrders || []).map((o) => norm(o, 'ext'));
    return seed.concat(extra).concat(ext).map((o) => {
      const ov = state.ordersState[o.id];
      if (ov) return Object.assign({}, o, ov);
      return o;
    });
  }
  SLX.tmp.orderTab = SLX.tmp.orderTab || '全部';
  SLX.setOrderTab = function (t) { SLX.tmp.orderTab = t; SLX.render(); };

  function orderStatusClass(st) {
    if (st === '待支付') return 'orange';
    if (st === '已预约' || st === '待收货') return 'blue';
    if (st === '已完成') return 'gray';
    if (st === '已取消') return 'cancel';
    return 'gray';
  }
  SLX.mcPayOrder = function (id) {
    const o = allOrders().filter((x) => x.id === id)[0];
    if (!o) return;
    SLX.confirm({
      title: '确认支付', text: '订单：' + o.name + '\n支付金额：¥' + String(o.price).replace(/[^\d.]/g, ''),
      okText: '确认支付', cancelText: '再想想',
      onOk: function () {
        toast('支付处理中…');
        setTimeout(function () {
          state.ordersState[id] = Object.assign({}, state.ordersState[id], { status: '已完成', paidAt: todayStr() });
          save();
          toastOk('支付成功，订单已完成');
          SLX.render();
        }, 700);
      }
    });
  };
  SLX.mcCancelOrder = function (id) {
    SLX.confirm({
      title: '取消订单', text: '取消后订单将关闭，确定取消该订单吗？',
      okText: '确认取消', cancelText: '再想想', danger: true,
      onOk: function () {
        state.ordersState[id] = Object.assign({}, state.ordersState[id], { status: '已取消', cancelAt: todayStr() });
        save();
        toastOk('订单已取消');
        SLX.render();
      }
    });
  };
  SLX.mcViewAppt = function (id) {
    const o = allOrders().filter((x) => x.id === id)[0];
    if (!o) return;
    SLX.modal(`
      <div class="mc-sheet-body">
        <div class="mc-modal-h"><b>预约详情</b><button class="mc-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="mc-appt">
          <div class="mc-appt-ic">${icon('calendar', 26)}</div>
          <b>${esc(o.name)}</b>
          <div class="mc-appt-time">${esc(o.time)}</div>
          <p>${esc(o.teacher || '顾问老师')} 将在咨询开始前 15 分钟发送会议链接，请保持电话畅通。</p>
        </div>
        <div class="mc-detail-act">
          <button class="btn btn-ghost" onclick="SLX.closeModal();SLX.go('student/chat/ch2')">进入沟通</button>
          <button class="btn btn-danger" onclick="SLX.mcCancelAppt('${id}')">取消预约</button>
        </div>
      </div>`, { sheet: true });
  };
  SLX.mcCancelAppt = function (id) {
    SLX.confirm({
      title: '取消预约', text: '咨询开始前 24 小时内取消可能产生服务费，确定取消吗？',
      okText: '确认取消', cancelText: '再想想', danger: true,
      onOk: function () {
        state.ordersState[id] = Object.assign({}, state.ordersState[id], { status: '已取消', cancelAt: todayStr() });
        save();
        SLX.closeModal();
        toastOk('预约已取消');
        SLX.render();
      }
    });
  };
  SLX.mcReview = function (id) {
    const old = state.reviews[id];
    let star = old ? old.stars : 5;
    SLX.modal(`
      <div class="mc-sheet-body">
        <div class="mc-modal-h"><b>评价订单</b><button class="mc-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="mc-rate" id="mc-rate">
          ${[1, 2, 3, 4, 5].map((n) => `<button type="button" data-n="${n}" class="${n <= star ? 'on' : ''}" onclick="SLX.mcSetStar(${n},this)">★</button>`).join('')}
        </div>
        <textarea id="mc-review-text" class="textarea" rows="4" maxlength="200" placeholder="分享你的服务体验吧…">${old ? esc(old.text) : ''}</textarea>
        <button class="btn btn-primary btn-block mt12" onclick="SLX.mcSubmitReview('${id}')">提交评价</button>
      </div>`, { sheet: true });
  };
  SLX.mcSetStar = function (n, btn) {
    const box = document.getElementById('mc-rate');
    if (!box) return;
    box.querySelectorAll('button').forEach((b, i) => b.classList.toggle('on', i < n));
  };
  SLX.mcSubmitReview = function (id) {
    const box = document.getElementById('mc-rate');
    const stars = box ? box.querySelectorAll('button.on').length : 5;
    const text = (document.getElementById('mc-review-text').value || '').trim();
    state.reviews[id] = { stars: stars, text: text, at: todayStr() };
    save();
    SLX.closeModal();
    toastOk('评价已提交，感谢你的反馈');
    SLX.render();
  };
  SLX.mcRebuy = function (id) {
    const o = allOrders().filter((x) => x.id === id)[0];
    if (!o) return;
    const newId = 'mo' + Date.now();
    state.ordersExtra.unshift({
      id: newId, name: o.name, price: o.price, time: todayStr() + ' 刚刚',
      status: '待支付', teacher: o.teacher || ''
    });
    save();
    SLX.tmp.orderTab = '待支付';
    toastOk('已生成新订单，待支付');
    SLX.render();
  };

  SLX.views['student/orders'] = function () {
    const tabs = ['全部', '待支付', '待收货', '已完成'];
    const all = allOrders();
    const tab = SLX.tmp.orderTab;
    const list = tab === '全部' ? all : all.filter((o) => {
      if (tab === '待支付') return o.status === '待支付';
      if (tab === '待收货') return o.status === '已预约' || o.status === '待发货' || o.status === '待收货';
      if (tab === '已完成') return o.status === '已完成';
      return false;
    });
    return `
    <div class="so-page">
      <div class="so-head">
        <button class="so-back" onclick="SLX.back()">${icon('back', 24)}</button>
        <div class="so-head-t">我的订单</div>
        <div class="so-head-r"></div>
      </div>
      <div class="so-order-tabs">
        ${tabs.map((t) => `<button class="${tab === t ? 'on' : ''}" onclick="SLX.setOrderTab('${t}')">${t}</button>`).join('')}
      </div>
      ${list.length ? `<div class="so-order-list">
        ${list.map((o) => {
          const st = o.status;
          const cls = orderStatusClass(st);
          const review = state.reviews[o.id];
          let actions = '';
          if (st === '待支付') {
            actions = `<button class="so-outline" onclick="SLX.mcCancelOrder('${o.id}')">取消订单</button>
              <button class="so-btn-y so-sm" onclick="SLX.mcPayOrder('${o.id}')">立即支付</button>`;
          } else if (st === '已预约' || st === '待收货') {
            actions = `<button class="so-outline" onclick="SLX.mcViewAppt('${o.id}')">查看预约</button>
              <button class="so-btn-y so-sm" onclick="SLX.mcViewAppt('${o.id}')">确认收货</button>`;
          } else if (st === '已完成') {
            actions = review
              ? `<span class="mc-reviewed">已评价 ${'★'.repeat(review.stars)}</span><button class="so-outline" onclick="SLX.mcRebuy('${o.id}')">再次购买</button>`
              : `<button class="so-outline" onclick="SLX.mcReview('${o.id}')">去评价</button><button class="so-btn-y so-sm" onclick="SLX.mcRebuy('${o.id}')">再次购买</button>`;
          } else if (st === '已取消') {
            actions = `<button class="so-btn-y so-sm" onclick="SLX.mcRebuy('${o.id}')">重新下单</button>`;
          }
          return `
          <div class="so-order-card">
            <div class="so-order-top">
              <span>订单编号：${esc(o.no || o.id)}</span>
              <b class="${cls}">${esc(st)}</b>
            </div>
            <div class="so-order-goods">
              ${orderThumb(o)}
              <div class="grow">
                <h4>${esc(o.name)}</h4>
                <div class="so-order-time">${esc(o.time || '')}${o.teacher ? ' · ' + esc(o.teacher) : ''}</div>
                <div class="so-order-price"><b>¥${esc(String(o.price).replace(/[^\d.]/g, ''))}</b><span>x1</span></div>
              </div>
            </div>
            <div class="so-order-actions">${actions}</div>
          </div>`;
        }).join('')}
      </div>` : soEmpty(
        tab === '全部' ? '暂无订单' : '当前分类下暂无订单',
        '预约咨询、科研项目与学分课程都会出现在这里',
        '去逛逛', 'student/projects', 'so-empty-order'
      )}
      <div class="so-bottom-space"></div>
    </div>`;
  };

  /* ================= AI 小闪 ================= */
  const AI_QUESTION_PAGES = [
    ['2026 留学申请指南', '留学申请的完整流程有哪些？', '不同国家的申请时间线怎么安排？'],
    ['我的背景能申请哪些学校？', 'GPA 3.8、雅思 7.0 能冲哪些院校？', '双非本科如何逆袭名校？'],
    ['文书怎么写才能打动招生官？', '个人陈述的结构和选题建议', '推荐信应该找哪位老师写？'],
    ['留学费用与奖学金全解析', '美国本科一年大概要花多少钱？', '如何申请奖学金和助教岗位？']
  ];
  SLX.tmp.aiMode = SLX.tmp.aiMode || 'home';
  SLX.aiMode = function (m) { SLX.tmp.aiMode = m; SLX.render(); };

  SLX.aiAsk = function (q) { SLX.tmp.aiMode = 'chat'; SLX.aiSend(q); };

  SLX.aiSend = function (pre) {
    const el = document.getElementById('ai-input');
    const t = (pre || (el && el.value) || '').trim();
    if (!t) { toastErr('说点什么吧～'); if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); } return; }
    SLX.tmp.aiMode = 'chat';
    state.aiChat.push({ from: 'me', text: t });
    if (el) el.value = '';
    save();
    SLX.render();
    setTimeout(function () { mcScrollBottom(document.querySelector('#ai-msgs') ? '#ai-msgs' : '#chat-body'); }, 30);
    SLX.tmp.aiTyping = true;
    SLX.render();
    setTimeout(function () {
      SLX.tmp.aiTyping = false;
      const r = aiReply(t);
      state.aiChat.push({ from: 'ai', text: r.text, actions: r.actions });
      save();
      SLX.render();
      setTimeout(function () { mcScrollBottom(document.querySelector('#ai-msgs') ? '#ai-msgs' : '#chat-body'); }, 30);
    }, 800);
  };

  SLX.mcAiQuick = function () {
    state.aiQuickOffset = ((state.aiQuickOffset || 0) + 1) % AI_QUESTION_PAGES.length;
    save();
    SLX.render();
  };
  SLX.mcAiHistory = function () {
    const asks = state.aiChat.filter((m) => m.from === 'me');
    SLX.modal(`
      <div class="mc-sheet-body">
        <div class="mc-modal-h"><b>历史提问</b><button class="mc-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        ${asks.length ? `<div class="mc-ai-hist">
          ${asks.slice().reverse().map((m, i) => `<button class="mc-ai-hist-item" data-q="${esc(m.text)}" onclick="SLX.mcReask(this.dataset.q)"><span class="ellipsis">${esc(m.text)}</span>${icon('right', 16)}</button>`).join('')}
        </div>` : '<div class="mc-empty-mini">还没有提问记录</div>'}
        ${asks.length ? '<button class="btn btn-ghost btn-block mt12" onclick="SLX.mcClearAi()">清空会话记录</button>' : ''}
      </div>`, { sheet: true });
  };
  SLX.mcReask = function (q) { SLX.closeModal(); SLX.aiAsk(q); };
  SLX.mcClearAi = function () {
    SLX.confirm({
      title: '清空 AI 对话', text: '将清空当前会话的全部问答记录，确定继续吗？',
      okText: '清空', cancelText: '取消', danger: true,
      onOk: function () {
        state.aiChat = [{ from: 'ai', text: '会话已清空。你好，我是小闪，有什么留学问题都可以问我～' }];
        save(); SLX.closeModal(); SLX.render(); toastOk('已清空');
      }
    });
  };
  SLX.mcAiCamera = function () {
    SLX.sheet({
      title: '拍照答疑',
      items: [
        { label: '拍照解题', desc: '拍摄题目或试卷，小闪帮你分析', onClick: function () { SLX.mcAiPhoto('camera'); } },
        { label: '从相册选择', desc: '选择已有图片进行识别', onClick: function () { SLX.mcAiPhoto('album'); } }
      ]
    });
  };
  SLX.mcAiPhoto = function (source) {
    const run = function () {
      SLX.tmp.aiMode = 'chat';
      state.aiChat.push({ from: 'me', text: source === 'album' ? '【相册图片】帮我看看这道题/这份材料' : '【拍照提问】帮我看看这道题' });
      save();
      SLX.render();
      SLX.tmp.aiTyping = true; SLX.render();
      setTimeout(function () {
        SLX.tmp.aiTyping = false;
        state.aiChat.push({ from: 'ai', text: '图片已识别。这道题的解题思路是：先明确已知条件与求解目标，再套用对应知识点分步推导。如果你把题目文字也发给我，我可以给出完整步骤和类似题型练习。', actions: [{ label: '去做录取率测试', route: 'student/quiz' }] });
        save(); SLX.render();
      }, 1000);
    };
    if (source === 'album') {
      const input = document.createElement('input');
      input.type = 'file'; input.accept = 'image/*';
      input.onchange = run;
      input.click();
    } else {
      run();
    }
  };
  SLX.mcAiEmoji = function () {
    SLX.tmp.aiEmojiOpen = !SLX.tmp.aiEmojiOpen;
    SLX.render();
  };
  SLX.mcInsertEmoji = function (e) {
    const el = document.getElementById('ai-input');
    if (el) { el.value += e; el.focus(); }
  };
  SLX.mcAiMore = function () {
    SLX.sheet({
      title: '更多能力',
      items: [
        { label: '翻译助手', desc: '多语言互译与拍照翻译', onClick: function () { go('student/translate'); } },
        { label: '文书润色', desc: '发送文书片段，小闪帮你修改', onClick: function () { SLX.aiAsk('帮我润色一段个人陈述'); } },
        { label: '录取率测试', desc: '生成专属选校梯度', onClick: function () { go('student/quiz'); } },
        { label: '我的订单', desc: '查看咨询与项目订单', onClick: function () { go('student/orders'); } }
      ]
    });
  };
  SLX.mcAiVoice = function () {
    if (SLX.tmp.aiRecording) {
      SLX.tmp.aiRecording = false;
      SLX.render();
      return;
    }
    SLX.tmp.aiRecording = true;
    SLX.render();
    toast('正在聆听…（演示语音输入）');
    setTimeout(function () {
      SLX.tmp.aiRecording = false;
      const el = document.getElementById('ai-input');
      if (el) { el.value = '帮我分析一下我的选校梯度和背景提升计划'; }
      SLX.render();
      toastOk('语音已转为文字');
    }, 1500);
  };

  SLX.views['student/ai'] = function () {
    if (SLX.tmp.aiMode === 'chat') {
      const chips = ['拍题答疑', 'AI问答', '帮我写作', '润色文案'];
      const msgs = state.aiChat;
      const html = `
      <div class="so-ai-chat mc-ai-chat">
        <div class="so-ai-nav">
          <button class="so-back" onclick="SLX.aiMode('home')">${icon('back', 24)}</button>
          <img class="so-ai-navava" src="${img('so-ai-robot')}" alt="">
          <b>AI智能助手-小闪</b>
          <button class="so-iconbtn" onclick="SLX.mcAiHistory()" aria-label="历史">${icon('clock', 22)}</button>
        </div>
        <div class="so-ai-msgs" id="ai-msgs">
          ${msgs.map((m) => m.from === 'me' ? `
            <div class="so-aim me"><div class="so-aib">${esc(m.text)}</div></div>` : `
            <div class="so-aim ai"><img src="${img('so-ai-robot')}" alt=""><div class="mc-aib-wrap"><div class="so-aib">${esc(m.text).replace(/\n/g, '<br>')}</div>${m.actions ? `<div class="mc-bb-acts">${m.actions.map((a) => `<button class="mc-bb-btn" onclick="SLX.go('${a.route}')">${esc(a.label)}</button>`).join('')}</div>` : ''}</div></div>`).join('')}
          ${SLX.tmp.aiTyping ? `<div class="so-aim ai"><img src="${img('so-ai-robot')}" alt=""><div class="so-aib mc-typing"><i></i><i></i><i></i></div></div>` : ''}
        </div>
        <div class="so-ai-quick">
          ${chips.map((c) => `<button class="so-hash-chip" onclick="SLX.aiAsk('${c}')"># ${c}</button>`).join('')}
        </div>
        ${SLX.tmp.aiEmojiOpen ? `
        <div class="mc-emoji-panel">
          ${['😀','😄','👍','🎉','📚','✈️','💡','🔥','🙏','😊','🤝','⭐'].map((e) => `<button onclick="SLX.mcInsertEmoji('${e}')">${e}</button>`).join('')}
        </div>` : ''}
        <div class="so-ai-bar">
          <button class="so-ai-cam" onclick="SLX.mcAiCamera()" aria-label="拍照">${soIcon('camera', 24)}</button>
          <input id="ai-input" placeholder="${SLX.tmp.aiRecording ? '正在聆听…' : '输入消息，或按住语音'}" autocomplete="off" onkeydown="if(event.key==='Enter')SLX.aiSend()">
          <button onclick="SLX.mcAiVoice()" class="${SLX.tmp.aiRecording ? 'mc-recording' : ''}" aria-label="语音">${icon('message', 22)}</button>
          <button onclick="SLX.mcAiEmoji()" aria-label="表情">${soIcon('smile', 24)}</button>
          <button onclick="SLX.mcAiMore()" aria-label="更多">${icon('plus', 24)}</button>
        </div>
      </div>`;
      setTimeout(function () { mcScrollBottom('#ai-msgs'); }, 60);
      return html;
    }
    const asks = AI_QUESTION_PAGES[state.aiQuickOffset || 0];
    const schools = [
      { uid: 'u6', name: '范德堡大学', en: 'Vanderbilt University', world: '248', region: '25' },
      { uid: 'u102', name: '卡尔加里大学', en: 'University of Calgary', world: '200+', region: '10' }
    ];
    const cats = ['留学问答', '学校推荐', '热门专业', '费用咨询'];
    return `
    <div class="so-page so-ai-home">
      <div class="so-ai-hero">
        <div class="so-ai-ht">
          <div>
            <h1>AI小闪问问</h1>
            <p>剩余：8000字可用</p>
          </div>
          <div class="so-ai-hr">
            <button onclick="SLX.go('student/search')">${icon('search', 24)}<span>搜索</span></button>
            <button onclick="SLX.mcAiHistory()">${icon('clock', 24)}<span>历史</span></button>
          </div>
        </div>
      </div>

      <div class="so-ai-panel">
        <div class="so-ai-welcome">
          <img src="${img('so-ai-robot')}" alt="">
          <div>
            <b>Hi,我是小闪问问～</b>
            <p>您可以向我提问任何关于留学的问题哦</p>
          </div>
        </div>
        <div class="so-ai-input">
          <input id="ai-input" placeholder="点击输入聊天内容" autocomplete="off" onkeydown="if(event.key==='Enter')SLX.aiSend()">
          <button onclick="SLX.aiSend()" aria-label="发送">${soIcon('arrow', 22, 2)}</button>
        </div>
        <div class="so-ai-cats">
          ${cats.map((c) => `<button class="so-chip" onclick="SLX.aiAsk('${c}')">${c}</button>`).join('')}
        </div>
      </div>

      <div class="so-ai-askcard">
        <div class="so-ai-ask-h"><b>猜你想问</b><button onclick="SLX.mcAiQuick()">换一批 ${icon('right', 16)}</button></div>
        <div class="so-ai-ask-b">
          ${asks.map((q, i) => `
            <div class="so-ask-row" onclick="SLX.aiAsk('${q}')">
              <span class="so-ask-no">0${i + 1}</span><b>${esc(q)}</b>
            </div>`).join('')}
        </div>
      </div>

      <div class="so-ai-rec">
        <h2>AI推荐学校<span class="so-spark"></span></h2>
        ${schools.map((s) => `
          <a class="so-ai-school" href="#/student/university/${s.uid}">
            ${SLX.uniLogo(s.uid, 'so-ai-logo')}
            <div class="grow">
              <b>${s.name}</b>
              <p class="so-en">${s.en}</p>
              <div class="so-tags">
                <span class="so-tag-dark">世界</span><em>世界综合排名：${s.world}</em>
                <span class="so-tag-y">区域</span><em>美国综合排名：${s.region}</em>
              </div>
            </div>
            ${icon('right', 22)}
          </a>`).join('')}
      </div>
      <div class="so-bottom-space"></div>
    </div>`;
  };

  /* ================= 翻译 ================= */
  const TR_LANGS = ['中文', '英文', '日文', '韩文', '法文', '德文', '西班牙文', '意大利文', '俄文'];
  const TR_CODE = { '中文': 'zh', '英文': 'en', '日文': 'ja', '韩文': 'ko', '法文': 'fr', '德文': 'de', '西班牙文': 'es', '意大利文': 'it', '俄文': 'ru' };
  const TR_PHRASES = [
    { zh: '你好，我想了解一下申请美国本科的流程。', en: 'Hello, I would like to learn about the application process for undergraduate programs in the United States.', ja: 'こんにちは、アメリカの大学学部への出願手続きについて教えてください。', ko: '안녕하세요, 미국 대학교 학부 지원 절차에 대해 알고 싶습니다.' },
    { zh: '请问哈佛大学的申请截止时间是什么时候？', en: 'When is the application deadline for Harvard University?', ja: 'ハーバード大学の出願締切日はいつですか？', ko: '하버드 대학교의 지원 마감일은 언제인가요?' },
    { zh: '我的GPA是3.82，雅思7.0，能申请哪些学校？', en: 'With a GPA of 3.82 and an IELTS score of 7.0, which universities can I apply to?', ja: 'GPA 3.82、IELTS 7.0 で出願できる大学を教えてください。', ko: 'GPA 3.82에 아이엘츠 7.0인데 지원할 수 있는 학교는 어디인가요?' },
    { zh: '请问留学一年的费用大概是多少？', en: 'How much does it cost to study abroad for one year?', ja: '留学の年間費用はどのくらいですか？', ko: '유학 1년 비용은 대략 얼마인가요?' },
    { zh: '我想申请计算机科学硕士项目。', en: 'I would like to apply for a master’s program in Computer Science.', ja: 'コンピュータサイエンスの修士課程に出願したいです。', ko: '컴퓨터 과학 석사 과정에 지원하고 싶습니다.' },
    { zh: '可以帮我修改一下个人陈述吗？', en: 'Could you help me revise my personal statement?', ja: 'パーソナルステートメントの添削をお願いできますか？', ko: '개인 진술서를 수정해 주실 수 있나요?' },
    { zh: '奖学金需要满足哪些申请条件？', en: 'What are the requirements for applying for a scholarship?', ja: '奨学金の申請条件を教えてください。', ko: '장학금 지원 조건은 무엇인가요?' },
    { zh: '语言成绩最晚什么时候提交？', en: 'What is the latest date to submit language test scores?', ja: '語学スコアの提出期限はいつですか？', ko: '어학 성적은 늦어도 언제까지 제출해야 하나요?' },
    { zh: '可以先读语言班再进入正课吗？', en: 'Can I attend a language course before starting the degree program?', ja: '語学コースを受けてから本科に進むことはできますか？', ko: '어학 연수 후 정규 과정에 진학할 수 있나요?' },
    { zh: '申请需要准备哪些材料？', en: 'What documents are required for the application?', ja: '出願にはどのような書類が必要ですか？', ko: '지원에 필요한 서류는 무엇인가요?' },
    { zh: '雅思和托福哪个更容易出分？', en: 'Which is easier to score well on, IELTS or TOEFL?', ja: 'IELTS と TOEFL、どちらが点数を取りやすいですか？', ko: '아이엘츠와 토플 중 어떤 것이 점수 받기 쉬운가요?' },
    { zh: '英国G5对本科院校背景有要求吗？', en: 'Do UK G5 universities require a specific undergraduate background?', ja: 'イギリスのG5は出身大学の背景に条件がありますか？', ko: '영국 G5는 본과 학교 배경에 요구 사항이 있나요?' },
    { zh: '拿到offer后可以申请延期入学吗？', en: 'Can I defer enrollment after receiving an offer?', ja: 'オファーを受け取った後、入学延期は可能ですか？', ko: '합격 통보 후 입학 연기를 신청할 수 있나요?' },
    { zh: '学生签证一般需要多长时间办理？', en: 'How long does it usually take to process a student visa?', ja: '学生ビザの審査には通常どのくらいかかりますか？', ko: '학생 비자 발급까지 보통 얼마나 걸리나요?' },
    { zh: '你们的留学咨询服务包含哪些内容？', en: 'What does your study-abroad consulting service include?', ja: '留学相談サービスにはどのような内容が含まれますか？', ko: '유학 상담 서비스에는 어떤 내용이 포함되나요?' }
  ];
  function normText(s) { return String(s || '').toLowerCase().replace(/[\s，。！？、,.!?；;：:“”"'（）()]/g, ''); }
  const TR_DICT = {};
  TR_PHRASES.forEach((p) => {
    ['zh', 'en', 'ja', 'ko'].forEach((k) => { TR_DICT[normText(p[k])] = p; });
  });
  const TR_FALLBACK = {
    zh: '（中文示例译文）',
    en: 'This is a sample English translation of your text.',
    ja: 'これは入力文の日本語訳のサンプルです。',
    ko: '입력하신 문장의 한국어 번역 예시입니다.',
    fr: 'Voici une traduction française de votre texte.',
    de: 'Dies ist eine deutsche Übersetzung Ihres Textes.',
    es: 'Esta es una traducción de ejemplo de su texto.',
    it: 'Questa è una traduzione di esempio del suo testo.',
    ru: 'Это пример перевода вашего текста.'
  };
  function detectLang(text) {
    if (/[\u3040-\u30ff]/.test(text)) return '日文';
    if (/[\uac00-\ud7af]/.test(text)) return '韩文';
    if (/[\u4e00-\u9fa5]/.test(text)) return '中文';
    return '英文';
  }
  function trTranslate(text, from, to) {
    const src = from === '自动检测' ? detectLang(text) : from;
    const srcCode = TR_CODE[src] || 'zh';
    const toCode = TR_CODE[to] || 'en';
    if (srcCode === toCode) return text;
    const key = normText(text);
    let hit = TR_DICT[key];
    if (!hit) {
      for (const k in TR_DICT) {
        if (k && (key.indexOf(k) >= 0 || k.indexOf(key) >= 0) && k.length >= 6) { hit = TR_DICT[k]; break; }
      }
    }
    if (hit && hit[toCode]) return hit[toCode];
    if (toCode === 'zh') return '（中文译文）' + text;
    return TR_FALLBACK[toCode] || TR_FALLBACK.en;
  }

  SLX.tr = SLX.tr || {};
  SLX.tr.from = state.trDraft.from;
  SLX.tr.to = state.trDraft.to;
  SLX.tr.text = state.trDraft.text;
  SLX.tr.result = '';
  SLX.tr.mode = 'home';
  SLX.tr.speaking = false;

  SLX.trSwap = function () {
    const t = SLX.tr.from;
    SLX.tr.from = SLX.tr.to;
    SLX.tr.to = t;
    if (SLX.tr.result) {
      const old = SLX.tr.text;
      SLX.tr.text = SLX.tr.result;
      SLX.tr.result = old;
    }
    state.trDraft = { from: SLX.tr.from, to: SLX.tr.to, text: SLX.tr.text };
    save();
    SLX.render();
  };
  SLX.trSetLang = function (side, lang) {
    SLX.tr[side] = lang;
    SLX.tmp.trLangOpen = false;
    state.trDraft = { from: SLX.tr.from, to: SLX.tr.to, text: SLX.tr.text };
    save();
    SLX.render();
  };
  SLX.trOpenLang = function (side) {
    SLX.tmp.trLangSide = side;
    SLX.tmp.trLangOpen = true;
    SLX.render();
  };
  SLX.trCloseLang = function () { SLX.tmp.trLangOpen = false; SLX.render(); };
  SLX.trPickLang = function (side) {
    const cur = SLX.tr[side];
    SLX.sheet({
      title: side === 'from' ? '选择源语言' : '选择目标语言',
      items: (side === 'from' ? ['自动检测'].concat(TR_LANGS) : TR_LANGS).map((l) => ({
        label: l, active: l === cur, onClick: function () { SLX.trSetLang(side, l); }
      }))
    });
  };
  SLX.trClear = function () {
    SLX.tr.text = ''; SLX.tr.result = '';
    state.trDraft.text = ''; save();
    SLX.render();
  };
  SLX.trSample = function () {
    SLX.tr.text = '你好，我想了解一下申请美国本科的流程。';
    state.trDraft.text = SLX.tr.text; save();
    SLX.render();
  };
  SLX.trDo = function (pre) {
    const el = document.getElementById('tr-input');
    const text = (pre || (el && el.value) || SLX.tr.text || '').trim();
    if (!text) { toastErr('请输入需要翻译的内容'); if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); } return; }
    SLX.tr.text = text;
    state.trDraft.text = text;
    SLX.tr.loading = true;
    SLX.render();
    setTimeout(function () {
      const out = trTranslate(text, SLX.tr.from, SLX.tr.to);
      SLX.tr.result = out;
      SLX.tr.loading = false;
      SLX.tr.mode = 'result';
      state.translateHistory.unshift({ text: text, out: out, from: SLX.tr.from, to: SLX.tr.to, at: nowHM() });
      if (state.translateHistory.length > 20) state.translateHistory.length = 20;
      save();
      SLX.render();
    }, 320);
  };
  SLX.trBackHome = function () { SLX.tr.mode = 'home'; SLX.render(); };
  SLX.trCopyField = function (side) {
    const t = side === 'result' ? SLX.tr.result : SLX.tr.text;
    if (!t) { toastErr('暂无可复制的内容'); return; }
    SLX.copy(t, '已复制到剪贴板');
  };
  SLX.trDoIdx = function (i) {
    const h = (state.translateHistory || [])[i];
    if (!h) return;
    SLX.tr.from = h.from || SLX.tr.from;
    SLX.tr.to = h.to || SLX.tr.to;
    SLX.tr.text = h.text;
    state.trDraft = { from: SLX.tr.from, to: SLX.tr.to, text: h.text };
    save();
    SLX.trDo(h.text);
  };
  SLX.trClearHistory = function () {
    SLX.confirm({
      title: '清空翻译历史', text: '将删除本机保存的全部翻译记录，确定继续吗？',
      okText: '清空', cancelText: '取消', danger: true,
      onOk: function () { state.translateHistory = []; save(); toastOk('历史已清空'); SLX.render(); }
    });
  };
  SLX.trSpeak = function (side) {
    if (SLX.tr.speaking) {
      SLX.tr.speaking = false;
      if (window.speechSynthesis) { try { window.speechSynthesis.cancel(); } catch (e) {} }
      SLX.render();
      return;
    }
    const text = side === 'result' ? SLX.tr.result : SLX.tr.text;
    if (!text) return;
    SLX.tr.speaking = true;
    SLX.render();
    if (window.speechSynthesis) {
      try {
        const u = new SpeechSynthesisUtterance(text);
        u.lang = (TR_CODE[side === 'result' ? SLX.tr.to : SLX.tr.from] || 'en') + '-US';
        u.onend = function () { SLX.tr.speaking = false; SLX.render(); };
        window.speechSynthesis.cancel();
        window.speechSynthesis.speak(u);
      } catch (e) {}
    }
    setTimeout(function () { SLX.tr.speaking = false; SLX.render(); }, 1800);
  };
  SLX.mcTrPhoto = function () {
    SLX.modal(`
      <div class="mc-scan">
        <div class="mc-scan-box">
          <div class="mc-scan-line"></div>
          <i class="mc-corner tl"></i><i class="mc-corner tr"></i><i class="mc-corner bl"></i><i class="mc-corner br"></i>
        </div>
        <p class="mc-scan-tip">正在识别图片中的文字…</p>
      </div>`, { center: true, maskClose: false });
    setTimeout(function () {
      SLX.closeModal();
      const src = 'Please submit your transcript and personal statement before the deadline.';
      const out = trTranslate(src, '英文', SLX.tr.to);
      SLX.tr.text = src; SLX.tr.result = out; SLX.tr.mode = 'result';
      state.translateHistory.unshift({ text: src, out: out, from: '英文', to: SLX.tr.to, at: nowHM() });
      save();
      SLX.render();
    }, 1300);
  };
  SLX.mcTrConvo = function () {
    SLX.modal(`
      <div class="mc-convo">
        <div class="mc-modal-h"><b>对话翻译</b><button class="mc-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="mc-convo-body" id="mc-convo-body">
          <div class="mc-cv-row me"><div class="mc-cv-bb">你好，请问图书馆在哪里？</div></div>
          <div class="mc-cv-row other"><div class="mc-cv-bb">The library is on the east side of the campus, next to the teaching building.</div></div>
        </div>
        <div class="mc-convo-bar">
          <button class="btn btn-sm btn-ghost" onclick="SLX.mcConvoTurn()">模拟下一轮</button>
          <button class="btn btn-sm btn-primary" onclick="SLX.closeModal()">完成</button>
        </div>
      </div>`, { sheet: true });
  };
  SLX.mcConvoTurn = function () {
    const body = document.getElementById('mc-convo-body');
    if (!body) return;
    const pairs = [
      ['我想预约明天的咨询。', 'I would like to book a consultation for tomorrow.'],
      ['好的，上午十点可以吗？', 'Sure, is 10 a.m. okay for you?'],
      ['可以，谢谢。', 'Yes, thank you.']
    ];
    SLX.tmp.cvIdx = (SLX.tmp.cvIdx || 0) % pairs.length;
    const p = pairs[SLX.tmp.cvIdx++];
    body.insertAdjacentHTML('beforeend', `<div class="mc-cv-row me"><div class="mc-cv-bb">${esc(p[0])}</div></div><div class="mc-cv-row other"><div class="mc-cv-bb">${esc(p[1])}</div></div>`);
    body.scrollTop = body.scrollHeight;
  };

  SLX.views['student/translate'] = function () {
    if (SLX.tr.mode === 'result') {
      const speaking = SLX.tr.speaking;
      return `
      <div class="so-tr-result mc-tr-result">
        <div class="so-tr-nav">
          <button class="so-back" onclick="SLX.trBackHome()">${icon('back', 24)}</button>
          <button class="so-lang-pill" onclick="SLX.trPickLang('from')">${esc(SLX.tr.from)} ${icon('down', 16)}</button>
          <button class="so-swap" onclick="SLX.trSwap()">${soIcon('swap', 18, 2)}</button>
          <button class="so-lang-pill" onclick="SLX.trPickLang('to')">${esc(SLX.tr.to)} ${icon('down', 16)}</button>
        </div>
        <div class="so-tr-card">
          <div class="so-tr-block">
            <div class="so-tr-txt">${esc(SLX.tr.text)}</div>
            <div class="mc-tr-tools">
              <button class="so-tr-copy" onclick="SLX.trCopyField('text')" aria-label="复制">${soIcon('copy', 22)}</button>
              <button class="so-tr-spk ${speaking ? 'playing' : ''}" onclick="SLX.trSpeak('text')" aria-label="朗读">${soIcon('speaker', 19, 2)}</button>
            </div>
          </div>
          <div class="so-tr-divider"></div>
          <div class="so-tr-block">
            <div class="so-tr-txt en">${esc(SLX.tr.result)}</div>
            <div class="mc-tr-tools">
              <button class="so-tr-copy" onclick="SLX.trCopyField('result')" aria-label="复制">${soIcon('copy', 22)}</button>
              <button class="so-tr-spk ${speaking ? 'playing' : ''}" onclick="SLX.trSpeak('result')" aria-label="朗读">${soIcon('speaker', 19, 2)}</button>
            </div>
          </div>
        </div>
        <div class="so-tr-bottom">
          <button class="so-tr-mini cam" onclick="SLX.mcTrPhoto()" aria-label="拍照翻译">${soIcon('camera', 24)}</button>
          <button class="so-tr-mini chat" onclick="SLX.mcTrConvo()" aria-label="对话翻译">${icon('message', 24)}</button>
          <button class="so-btn-y grow" onclick="SLX.trBackHome()">继续翻译</button>
        </div>
      </div>`;
    }
    const hist = state.translateHistory || [];
    return `
    <div class="so-page so-tr-home mc-tr-home">
      <div class="so-tr-hero">
        <div class="so-tr-ht">
          <h1>闪留学翻译</h1>
          <div class="so-tr-checks"><span>${iconFill('check', 14)} 出国游</span><span>${iconFill('check', 14)} 考级</span><span>${iconFill('check', 14)} 查单词</span></div>
        </div>
        <img class="so-tr-heroimg" src="${img('so-trans-hero')}" alt="">
      </div>
      <div class="so-tr-card">
        <div class="so-tr-input">
          <input id="tr-input" placeholder="输入您要翻译的文字" value="${esc(SLX.tr.text)}" autocomplete="off" onkeydown="if(event.key==='Enter')SLX.trDo()">
          ${SLX.tr.text ? `<button class="mc-tr-clear" onclick="SLX.trClear()" aria-label="清空">${icon('close', 16)}</button>` : ''}
          <button onclick="SLX.trDo()" aria-label="翻译">${SLX.tr.loading ? '<span class="slx-spinner"></span>' : soIcon('arrow', 22, 2)}</button>
        </div>
        <div class="mc-tr-sample-row">
          <button class="mc-sample" onclick="SLX.trSample()">填入示例句子</button>
        </div>
        <div class="so-tr-modes">
          <button class="so-tr-mode" onclick="SLX.mcTrPhoto()">
            <div><b>拍照翻译</b><p>轻松翻译更省心</p></div>
            <span class="so-mode-ic blue">${soIcon('camera', 26)}</span>
          </button>
          <button class="so-tr-mode" onclick="SLX.mcTrConvo()">
            <div><b>对话翻译</b><p>面对面聊更方便</p></div>
            <span class="so-mode-ic red">${icon('message', 26)}</span>
          </button>
        </div>
        <div class="so-tr-langrow">
          <button class="so-lang" onclick="SLX.trPickLang('from')">${esc(SLX.tr.from)} ${icon('down', 16)}</button>
          <button class="so-swap" onclick="SLX.trSwap()" aria-label="交换语言">${icon('translate', 20)}</button>
          <button class="so-lang" onclick="SLX.trPickLang('to')">${esc(SLX.tr.to)} ${icon('down', 16)}</button>
        </div>
      </div>

      <div class="so-tr-hist">
        <div class="so-sec-h"><b>历史翻译</b>${hist.length ? '<button class="mc-hist-clear" onclick="SLX.trClearHistory()">清空</button>' : ''}</div>
        ${hist.length ? hist.slice(0, 6).map((h, hi) => `
          <div class="so-hist-card" onclick="SLX.trDoIdx(${hi})">
            <b class="ellipsis">${esc(h.text)}</b>
            <p class="ellipsis">${esc(h.out)}</p>
            <span class="mc-hist-lang">${esc(h.from || '')} → ${esc(h.to || '')}</span>
          </div>`).join('') : '<div class="mc-empty-mini">暂无翻译历史</div>'}
      </div>
      <div class="so-bottom-space"></div>
    </div>`;
  };

})();
