/* 闪留学 H5 · 社交视图（我的 / 消息 / 聊天 / 咨询 / 收藏 / 选校 / 订单 / AI 小闪 / 翻译）
 * 由 views-social.js 拆出；共享辅助与圈子 mock 通过 SLX.so 访问。
 */
(function () {
  const D = window.SLX_DATA;
  const { icon, iconFill, esc, nav, go, back, toast, state, save, img } = SLX;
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

  /* ================= 消息 ================= */
  SLX.views['student/messages'] = function () {
    return `
    <div class="so-page so-msg">
      ${soHead('消息', { left: true })}
      <div class="so-msg-list">
        <div class="so-msg-row" onclick="SLX.go('student/notices')">
          <span class="so-msg-ic"><img src="${img('so-msg-bell')}" alt=""><i class="red-dot"></i></span>
          <div class="grow">
            <div class="so-msg-top"><b>服务通知</b><span>01月25日</span></div>
            <p>您有一新的订单信息</p>
          </div>
        </div>
        <div class="so-msg-row" onclick="SLX.go('student/chat/ch1')">
          <span class="so-msg-ic"><img src="${img('so-msg-headset')}" alt=""></span>
          <div class="grow">
            <div class="so-msg-top"><b>客服消息</b><span>01月25日</span></div>
            <p>暂无新的客服消息</p>
          </div>
        </div>
      </div>
      <div class="so-empty so-msg-empty">
        <img src="${img('so-empty-msg')}" alt="">
        <b>暂无消息</b>
      </div>
    </div>`;
  };

  SLX.views['student/notices'] = function () {
    const items = [
      { title: '您已预约赵老师的名师咨询', desc: '恭喜！您预约成功' },
      { title: '您已预约赵老师的名师咨询', desc: '恭喜！您预约成功' }
    ];
    return `
    <div class="so-page so-notices">
      ${nav('消息通知')}
      <div class="so-notice-date">2022年12月09日</div>
      ${items.map((n) => `
        <div class="so-notice-card" onclick="SLX.toast('${esc(n.title)}')">
          <div class="so-notice-t"><b>${esc(n.title)}</b><i class="red-dot"></i></div>
          <p>${esc(n.desc)}</p>
        </div>`).join('')}
      ${D.notifications.map((n) => `
        <div class="so-notice-card" onclick="SLX.toast('${esc(n.title)}')">
          <div class="so-notice-t"><b>${esc(n.title)}</b>${n.unread ? '<i class="red-dot"></i>' : ''}</div>
          <p>${esc(n.text)}</p>
        </div>`).join('')}
    </div>`;
  };

  /* ================= 聊天 ================= */
  SLX.chatThread = function (id) {
    if (!SLX.tmp.threads) SLX.tmp.threads = {};
    if (!SLX.tmp.threads[id]) {
      const seed = (D.chatThreads && D.chatThreads[id]) || [];
      SLX.tmp.threads[id] = seed.map(function (m) { return Object.assign({}, m); });
    }
    return SLX.tmp.threads[id];
  };
  SLX.aiAutoReply = function (text) {
    if (/选校|学校|大学|院校|申请/.test(text)) return '建议按「冲刺 3 所 + 稳妥 3 所 + 保底 2 所」搭梯度，先做一次录取率测试，我可以帮你细化到具体院校和专业～';
    if (/文书|PS|个人陈述| essay/i.test(text)) return '文书可以按「高光经历—行动—结果」的结构展开，先列出 3 段最有代表性的经历，需要的话我可以帮你梳理大纲。';
    if (/雅思|托福|语言|成绩/.test(text)) return '语言成绩建议尽早考出目标分，英国 G5 一般建议雅思 7.0（单项不低于 6.5），美国 Top 30 建议托福 105+。';
    return '收到～我已经记下你的问题啦。你也可以点击右上角「去做测试」，生成专属选校梯度方案。';
  };
  SLX.sendChat = function (id) {
    const el = document.getElementById('chat-input');
    const text = (el && el.value || '').trim();
    if (!text) { toast('请输入消息内容'); return; }
    const th = SLX.chatThread(id);
    th.push({ from: 'me', text: text, time: nowHM() });
    if (el) el.value = '';
    SLX.render();
    setTimeout(function () { window.scrollTo(0, document.body.scrollHeight); }, 30);
    const c = D.chats.filter(function (x) { return x.id === id; })[0];
    if (c && c.isAI) {
      setTimeout(function () {
        if ((location.hash || '').indexOf('student/chat/' + id) < 0) return;
        SLX.chatThread(id).push({ from: 'ai', text: SLX.aiAutoReply(text), time: nowHM() });
        SLX.render();
        setTimeout(function () { window.scrollTo(0, document.body.scrollHeight); }, 30);
      }, 700);
    }
  };

  SLX.views['student/chat/:id'] = function (params) {
    const id = params.id;
    const c = D.chats.filter(function (x) { return x.id === id; })[0] || { name: '聊天', avatar: '聊', color: '#1A1A1A', isAI: id === 'ch1' };
    const th = SLX.chatThread(id);
    const isAI = !!c.isAI;
    return `
    <div class="so-page so-chat">
      <div class="so-chat-nav">
        <button class="so-back" onclick="SLX.back()">${icon('back', 24)}</button>
        ${isAI ? '<img class="so-chat-ava" src="' + img('so-ai-robot') + '" alt="">' : ava(c.avatar, 'sm', c.color)}
        <b>${esc(c.name)}</b>
        <span class="grow"></span>
        ${isAI ? '<button class="so-chat-test" onclick="SLX.go(\'student/quiz\')">录取率测试</button>' : ''}
      </div>
      <div class="so-chat-body">
        ${th.length ? th.map(function (m) {
          if (m.from === 'me') return `<div class="so-bubble me"><div class="so-bb">${esc(m.text)}</div>${ava(D.me.avatar, 'sm')}</div>`;
          if (m.from === 'ai') return `<div class="so-bubble ai"><img class="so-bb-ava" src="${img('so-ai-robot')}" alt=""><div class="so-bb">${esc(m.text)}</div></div>`;
          return `<div class="so-bubble other">${ava(c.avatar, 'sm', c.color)}<div class="so-bb">${esc(m.text)}</div></div>`;
        }).join('') : `<div class="so-empty"><img src="${img('so-empty-msg')}" alt=""><b>开始聊天吧</b><p>发送第一条消息</p></div>`}
      </div>
      <div class="so-chat-bar">
        <input id="chat-input" placeholder="输入消息…" onkeydown="if(event.key==='Enter')SLX.sendChat('${id}')">
        <button onclick="SLX.sendChat('${id}')" aria-label="发送">${icon('send', 20)}</button>
      </div>
    </div>`;
  };

  /* ================= 我的 ================= */
  const SO_ME = { name: '酸奶火龙果', verified: true, follow: '0', fans: '1.0w', avatar: 'so-me-avatar' };
  SLX.switchTeacher = function () { state.role = 'teacher'; save(); go('teacher/home'); };
  SLX.logout = function () { state.loggedIn = false; save(); go('login'); };

  SLX.views['student/me'] = function () {
    const favN = (state.favorites || []).length;
    const choiceN = (state.choices || []).length;
    const orderN = (D.orders || []).length;
    const grid4 = [
      { img: 'so-me-mall', name: '商城', act: "SLX.toast('商城即将上线')" },
      { img: 'so-me-coupon', name: '优惠券', act: "SLX.toast('优惠券：暂无可用')" },
      { img: 'so-me-consult', name: '咨询记录', act: "SLX.go('student/consult')" },
      { img: 'so-me-remit', name: '汇款', act: "SLX.toast('汇款功能演示中')" }
    ];
    const services = [
      { ic: 'service', name: '我的服务', act: "SLX.toast('我的服务')" },
      { ic: 'pie', name: '录取率测试', act: "SLX.go('student/quiz')" },
      { ic: 'pen', name: '其他测试', act: "SLX.go('student/quiz-result')" },
      { ic: 'sync', name: '学分转化', act: "SLX.toast('学分转化功能即将上线')" }
    ];
    const rows = [
      { ic: 'star', name: '我的收藏', extra: favN ? String(favN) : '', act: "SLX.go('student/favorites')" },
      { ic: 'book', name: '我的选校', extra: choiceN ? String(choiceN) : '', act: "SLX.go('student/choices')" },
      { ic: 'shop', name: '我的订单', extra: orderN ? String(orderN) : '', act: "SLX.go('student/orders')" },
      { ic: 'idcard', name: '实名认证', extra: '', act: "SLX.toast('实名认证（演示）')" },
      { ic: 'gift', name: '邀请好友', extra: '', act: "SLX.toast('邀请好友（演示）')" },
      { ic: 'shield', name: '关于我们', extra: '', act: "SLX.toast('闪留学 H5 演示版 v2.0')" }
    ];
    return `
    <div class="so-page so-me">
      <div class="so-me-hero">
        <div class="so-me-top">
          <button class="so-iconbtn" onclick="SLX.toast('扫一扫（演示）')">${soIcon('scan', 24, 2)}</button>
          <div class="so-me-topr">
            <button onclick="SLX.toast('客服（演示）')">${soIcon('headset', 24, 2)}</button>
            <button onclick="SLX.toast('设置（演示）')">${icon('set', 24)}</button>
            <button onclick="SLX.go('student/messages')">${icon('message', 24)}</button>
          </div>
        </div>
        <div class="so-me-profile" onclick="SLX.go('student/profile')">
          <img class="so-me-ava" src="${img(SO_ME.avatar)}" alt="">
          <div class="grow">
            <div class="so-me-name">${esc(SO_ME.name)}<i class="so-vbadge">${iconFill('check', 12)}</i></div>
            <div class="so-me-fans">关注 ${SO_ME.follow}　粉丝 ${SO_ME.fans}</div>
          </div>
          <span class="so-me-home">个人主页 ${icon('right', 16)}</span>
        </div>
      </div>

      <div class="so-me-card so-me-grid4">
        ${grid4.map((g) => `
          <button class="so-g4" onclick="${g.act}">
            <img src="${img(g.img)}" alt=""><span>${g.name}</span>
          </button>`).join('')}
      </div>

      <div class="so-me-points">
        <div class="so-points-l"><svg class="so-star-fill" width="20" height="20" viewBox="0 0 24 24" fill="#fff" stroke="none"><path d="m12 3 2.8 5.8 6.2.9-4.5 4.4 1 6.3L12 17.6 6.5 20.4l1-6.3L3 9.7l6.2-.9z"/></svg><span>我的积分 <b>119</b></span></div>
        <button class="so-sign" onclick="SLX.toast('签到成功，积分+5（演示）')">去签到</button>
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
            ${r.extra ? `<em>${r.extra}</em>` : ''}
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
        <button class="so-btn-outline" onclick="SLX.switchTeacher()">${icon('users', 18)} 切换到老师端</button>
        <button class="so-btn-logout" onclick="SLX.logout()">${icon('logout', 18)} 退出登录</button>
      </div>
      <div class="so-me-version">闪留学 H5 演示版 · 数据仅保存在本机</div>
      <div class="so-bottom-space"></div>
    </div>`;
  };

  /* ================= 个人主页 ================= */
  SLX.views['student/profile'] = function () {
    const p = SLX.so.SO_POSTS[0];
    return `
    <div class="so-profile">
      <div class="so-profile-hero">
        <div class="so-profile-nav">
          <button class="so-back white" onclick="SLX.back()">${icon('back', 24)}</button>
          <span class="grow"></span>
          <button onclick="SLX.toast('更多（演示）')">${icon('more', 22)}</button>
        </div>
        <div class="so-profile-mascot"></div>
      </div>
      <div class="so-profile-card">
        <img class="so-profile-ava" src="${img(SO_ME.avatar)}" alt="">
        <button class="so-edit">编辑资料</button>
        <div class="so-profile-name">${esc(SO_ME.name)}<i class="so-vbadge">${iconFill('check', 12)}</i></div>
        <p class="so-profile-bio">这个人很懒什么都没有留下…</p>
        <div class="so-profile-fans">关注 ${SO_ME.follow}　粉丝 ${SO_ME.fans}</div>
      </div>
      <div class="so-profile-tabs">
        <button class="on">动态<i></i></button><button onclick="SLX.toast('档案（演示）')">档案</button>
      </div>
      <div class="so-waterfall so-profile-grid">
        ${SLX.so.SO_POSTS.slice(0, 2).map((x) => `
          <article class="so-card" onclick="SLX.go('student/post/${x.id}')">
            <div class="so-card-img"><img src="${img(x.cover)}" alt=""></div>
            <div class="so-card-bd">
              <h3>${esc(x.title)}</h3>
              <div class="so-card-meta">${ava(x.author, 'xs', null, x.avatarImg)}<span class="so-card-name">${esc(x.author)}</span>
                <span class="so-like">${icon('heart', 16)}<b>${x.likes}</b></span>
              </div>
            </div>
          </article>`).join('')}
      </div>
      <div class="so-fixed-bottom"><button class="so-btn-y block" onclick="SLX.go('student/post-new')">发布动态</button></div>
    </div>`;
  };

  /* ================= 咨询记录 ================= */
  SLX.views['student/consult'] = function () {
    const list = [
      { name: '葛潇潇', img: 'so-consult-1', time: '今天(8.16) 10:30', desc: '向ta提交咨询资料' },
      { name: '苏一鸣', img: 'so-consult-2', time: '今天(8.16) 10:30', desc: '向ta提交咨询资料' }
    ];
    return `
    <div class="so-page">
      ${nav('咨询记录')}
      <div class="so-consult-list">
        ${list.map((c) => `
          <div class="so-consult-card" onclick="SLX.go('student/booking/t1')">
            <img src="${img(c.img)}" alt="">
            <div class="grow">
              <b>${esc(c.name)}</b>
              <div class="so-consult-time">${esc(c.time)}</div>
              <p>${esc(c.desc)}</p>
            </div>
          </div>`).join('')}
      </div>
    </div>`;
  };

  /* ================= 我的收藏 ================= */
  SLX.tmp.favTab = SLX.tmp.favTab || '院校';
  SLX.setFavTab = function (t) { SLX.tmp.favTab = t; SLX.render(); };
  SLX.removeFav = function (id) { SLX.fav(id); SLX.render(); toast('已取消收藏'); };
  SLX.views['student/favorites'] = function () {
    const tabs = ['院校', '专业', '案例', '名师', '帖子', '话题'];
    const list = (state.favorites || []).map(SLX.uid).filter(Boolean);
    return `
    <div class="so-page">
      ${nav('我的收藏')}
      <div class="so-fav-tabs">
        ${tabs.map((t) => `<button class="${SLX.tmp.favTab === t ? 'on' : ''}" onclick="SLX.setFavTab('${t}')">${t}</button>`).join('')}
      </div>
      ${SLX.tmp.favTab === '院校' ? (list.length ? `
        <div class="so-fav-list">
          ${list.map((u) => `
            <div class="so-fav-card">
              <a href="#/student/university/${u.id}" class="grow" style="display:flex;gap:12px;min-width:0">
                ${SLX.uniCover(u)}
                <div class="grow" style="min-width:0">
                  <b class="ellipsis">${esc(u.name)}</b>
                  <div class="ellipsis so-sub">${esc(u.en)}</div>
                  <div class="so-sub">${esc(u.country)} · QS ${u.qs}</div>
                </div>
              </a>
              <button class="so-mini-outline" onclick="event.preventDefault();SLX.removeFav('${u.id}')">取消收藏</button>
            </div>`).join('')}
        </div>` : soEmpty('暂无收藏', '', '', '', 'so-empty-fav'))
        : soEmpty('暂无收藏', '收藏的' + SLX.tmp.favTab + '会展示在这里', '', '', 'so-empty-fav')}
    </div>`;
  };

  /* ================= 我的选校 ================= */
  SLX.removeChoice = function (id) { SLX.choice(id); SLX.render(); toast('已移出选校列表'); };
  SLX.views['student/choices'] = function () {
    const list = (state.choices || []).map(SLX.uid).filter(Boolean);
    return `
    <div class="so-page">
      <div class="so-head">
        <button class="so-back" onclick="SLX.back()">${icon('back', 24)}</button>
        <div class="so-head-t">我的选校</div>
        <div class="so-head-r"><button class="so-compare" onclick="SLX.toast('选校对比（演示）')">对比</button></div>
      </div>
      <div class="so-choice-list">
        ${list.length ? list.map((u, i) => `
          <div class="so-choice-card">
            <span class="so-rank">#${u.qs || (120 + i)}</span>
            <a href="#/student/university/${u.id}" class="grow" style="min-width:0">
              <b class="ellipsis">${esc(u.name)}</b>
              <p>已有${163 + i * 17}人选择</p>
            </a>
            <span class="so-core-badge">核</span>
            <button class="so-more" onclick="SLX.removeChoice('${u.id}')">${soIcon('dots', 22)}</button>
          </div>`).join('') : `
          <div class="so-choice-empty">${soEmpty('还没有添加选校', '在院校详情中点击「加入选校」，搭建申请梯度', '', '', 'so-empty-order')}</div>`}
      </div>
      <div class="so-fixed-bottom">
        <button class="so-btn-y block" onclick="SLX.go('student/college')">+添加选校</button>
      </div>
    </div>`;
  };

  /* ================= 我的订单 ================= */
  SLX.tmp.orderTab = SLX.tmp.orderTab || '全部订单';
  SLX.setOrderTab = function (t) { SLX.tmp.orderTab = t; SLX.render(); };
  SLX.orderCta = function (cta) { toast('演示环境：' + cta); };
  function orderGroup(o) {
    if (o.status === '待支付') return '待付款';
    if (o.status === '已预约') return '待收货';
    if (o.status === '已完成') return '已完成';
    return '全部订单';
  }
  SLX.views['student/orders'] = function () {
    const tabs = ['全部订单', '待付款', '待收货', '退款/售后'];
    const all = D.orders || [];
    const list = SLX.tmp.orderTab === '全部订单' ? all : all.filter((o) => orderGroup(o) === SLX.tmp.orderTab);
    const statusMap = { '待支付': '待发货', '已预约': '待收货', '已完成': '待评价' };
    return `
    <div class="so-page">
      <div class="so-head">
        <button class="so-back" onclick="SLX.back()">${icon('back', 24)}</button>
        <div class="so-head-t">我的订单</div>
        <div class="so-head-r"><button onclick="SLX.toast('更多（演示）')">${soIcon('dots', 22)}</button></div>
      </div>
      <div class="so-order-tabs">
        ${tabs.map((t) => `<button class="${SLX.tmp.orderTab === t ? 'on' : ''}" onclick="SLX.setOrderTab('${t}')">${t}</button>`).join('')}
      </div>
      ${list.length ? `<div class="so-order-list">
        ${list.map((o) => {
          const st = statusMap[o.status] || o.status;
          const actions = o.status === '待支付'
            ? `<button class="so-outline" onclick="SLX.orderCta('取消订单')">取消订单</button><button class="so-btn-y so-sm" onclick="SLX.orderCta('立即支付')">立即支付</button>`
            : o.status === '已预约'
              ? `<button class="so-btn-y so-sm" onclick="SLX.orderCta('确认收货')">确认收货</button>`
              : `<button class="so-outline" onclick="SLX.orderCta('去评价')">去评价</button>`;
          return `
          <div class="so-order-card">
            <div class="so-order-top">
              <span>订单编号：20230628000149</span>
              <b class="${st === '待评价' ? 'gray' : 'orange'}">${st}</b>
            </div>
            <div class="so-order-goods">
              <img src="${img('so-order-goods')}" alt="">
              <div class="grow">
                <h4>${esc(o.name)}</h4>
                <div class="so-order-price"><b>¥${esc(String(o.price).replace(/[^\d.]/g, ''))}</b><span>x1</span></div>
              </div>
            </div>
            <div class="so-order-actions">${actions}</div>
          </div>`;
        }).join('')}
      </div>` : soEmpty('暂无订单', '预约咨询、科研项目与学分课程都会出现在这里', '', '', 'so-empty-order')}
      <div class="so-bottom-space"></div>
    </div>`;
  };

  /* ================= AI 小闪（覆盖 views-core） ================= */
  SLX.aiMsgs = SLX.aiMsgs || [
    { from: 'ai', text: '你好！欢迎使用闪留学 AI 智能助手，我是您的助手小闪，我拥有以下独特能力：\n• 回答你的一切问题，在大模型的基础上，我集成了全网搜索结果，提供更加可信的回答\n• 帮你创作、提供灵感，包括社交媒体文案 / 生成图片 / 写周报\n• 根据你的个性需求辅助你做决策' }
  ];
  SLX.tmp.aiMode = SLX.tmp.aiMode || 'home';
  SLX.aiMode = function (m) { SLX.tmp.aiMode = m; SLX.render(); };
  SLX.aiAsk = function (q) { SLX.tmp.aiMode = 'chat'; SLX.aiSend(q); };
  SLX.aiSend = function (pre) {
    const el = document.getElementById('ai-input');
    const t = (pre || (el && el.value) || '').trim();
    if (!t) { toast('说点什么吧～'); return; }
    SLX.tmp.aiMode = 'chat';
    SLX.aiMsgs.push({ from: 'me', text: t });
    let reply = '收到！小闪建议你先做一次「录取率测试」，我可以根据你的成绩和目标给出冲刺 / 稳妥 / 保底三档选校建议。';
    if (/选校|学校|大学/.test(t)) reply = '选校可以按「冲刺 3 所 + 稳妥 3 所 + 保底 2 所」来搭梯度。你的背景（GPA 3.82、雅思 7.0）比较适合冲 QS Top 30，建议先去「院校库」收藏几所梦校。';
    else if (/文书|PS|个人陈述/.test(t)) reply = '文书写作可以分三步：\n1. 先列出 3 个高光经历（学术 / 活动 / 挫折成长）；\n2. 用「情境—行动—结果」结构写初稿；\n3. 交给你的规划师做 3 轮打磨。';
    else if (/奖学金|费用|钱/.test(t)) reply = '奖学金可以关注三类：院校 Merit-based 奖学金、院系助研 / 助教岗位、以及外部机构奖学金。';
    else if (/雅思|托福|语言/.test(t)) reply = '语言成绩建议目标：美国 Top 30 托福 105+ 或雅思 7.5，英国 G5 雅思 7.0–7.5（单项不低于 6.5）。';
    SLX.aiMsgs.push({ from: 'ai', text: reply });
    if (el) el.value = '';
    SLX.render();
    setTimeout(() => { window.scrollTo(0, document.body.scrollHeight); }, 30);
  };
  SLX.views['student/ai'] = function () {
    if (SLX.tmp.aiMode === 'chat') {
      const chips = ['拍题答疑', 'AI问答', '帮我写作', '润色文案'];
      return `
      <div class="so-ai-chat">
        <div class="so-ai-nav">
          <button class="so-back" onclick="SLX.aiMode('home')">${icon('back', 24)}</button>
          <img class="so-ai-navava" src="${img('so-ai-robot')}" alt="">
          <b>AI智能助手-小闪</b>
        </div>
        <div class="so-ai-msgs">
          ${SLX.aiMsgs.map((m) => m.from === 'me' ? `
            <div class="so-aim me"><div class="so-aib">${esc(m.text)}</div></div>` : `
            <div class="so-aim ai"><img src="${img('so-ai-robot')}" alt=""><div class="so-aib">${esc(m.text).replace(/\n/g, '<br>')}</div></div>`).join('')}
        </div>
        <div class="so-ai-quick">
          ${chips.map((c) => `<button class="so-hash-chip" onclick="SLX.aiAsk('${c}')"># ${c}</button>`).join('')}
        </div>
        <div class="so-ai-bar">
          <button class="so-ai-cam" onclick="SLX.toast('拍照答疑（演示）')">${soIcon('camera', 24)}</button>
          <input id="ai-input" placeholder="按住说话" onkeydown="if(event.key==='Enter')SLX.aiSend()">
          <button onclick="SLX.toast('表情（演示）')">${soIcon('smile', 24)}</button>
          <button onclick="SLX.toast('更多（演示）')">${icon('plus', 24)}</button>
        </div>
      </div>`;
    }
    const asks = ['2025留学申请指南', '留学申请的流程有哪些?', '留学的国家应该怎么选?'];
    const schools = [
      { logo: 'school-vanderbilt', name: '范德堡大学', en: 'Vanderbilt University', world: '20', region: '25' },
      { logo: 'school-calgary', name: '卡尔加里大学', en: 'University of Calgary', world: '200+', region: '10' }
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
            <button onclick="SLX.toast('历史记录（演示）')">${icon('clock', 24)}<span>历史</span></button>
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
          <input id="ai-input" placeholder="点击输入聊天内容" onkeydown="if(event.key==='Enter')SLX.aiSend()">
          <button onclick="SLX.aiSend()" aria-label="发送">${soIcon('arrow', 22, 2)}</button>
        </div>
        <div class="so-ai-cats">
          ${cats.map((c) => `<button class="so-chip" onclick="SLX.aiAsk('${c}')">${c}</button>`).join('')}
        </div>
      </div>

      <div class="so-ai-askcard">
        <div class="so-ai-ask-h"><b>猜你想问</b><button onclick="SLX.toast('换一批（演示）')">换一批 ${icon('right', 16)}</button></div>
        <div class="so-ai-ask-b">
          ${asks.map((q, i) => `
            <div class="so-ask-row" onclick="SLX.aiAsk('${q}')">
              <span class="so-ask-no">0${i + 1}</span><b>${q}</b>
            </div>`).join('')}
        </div>
      </div>

      <div class="so-ai-rec">
        <h2>AI推荐学校<span class="so-spark"></span></h2>
        ${schools.map((s) => `
          <a class="so-ai-school" href="#/student/university/u6">
            <img src="${img(s.logo)}" alt="">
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

  /* ================= 翻译（覆盖 views-core） ================= */
  SLX.tr = SLX.tr || {};
  if (!SLX.tr._soInit) {
    SLX.tr.from = '中文';
    SLX.tr.to = '英文';
    SLX.tr.text = '';
    SLX.tr.result = '';
    SLX.tr.mode = 'home';
    SLX.tr._soInit = true;
  }
  if (!Array.isArray(SLX.tr.history) || !SLX.tr.history.length) {
    SLX.tr.history = [
      { text: '欢迎使用闪留学翻译！', out: 'Welcome to Flash Study Abroad Translation!' },
      { text: '您可以使用拍照翻译，轻松翻译您看到的内容', out: 'You can use photo translation to easily translate the content you see!' }
    ];
  }
  SLX.trSwap = function () { const t = SLX.tr.from; SLX.tr.from = SLX.tr.to; SLX.tr.to = t; SLX.render(); };
  SLX.trSetLang = function (side, lang) { SLX.tr[side] = lang; SLX.tmp.trLangOpen = false; SLX.render(); };
  SLX.trOpenLang = function (side) { SLX.tmp.trLangSide = side; SLX.tmp.trLangOpen = true; SLX.render(); };
  SLX.trCloseLang = function () { SLX.tmp.trLangOpen = false; SLX.render(); };
  SLX.trDo = function (pre) {
    const el = document.getElementById('tr-input');
    const text = (pre || (el && el.value) || SLX.tr.text || '').trim();
    if (!text) { toast('请输入需要翻译的内容'); return; }
    SLX.tr.text = text;
    const dict = {
      '你好，我想了解一下申请美国本科的流程。': 'Hello, I would like to learn about the application process for undergraduate programs in the United States.',
      '请问哈佛大学的申请截止时间是什么时候？': 'When is the application deadline for Harvard University?',
      '欢迎来到闪留学翻译！': 'Welcome to Flash Study Abroad Translation!',
      'Hello, I want to apply for a master’s program in Computer Science.': '你好，我想申请计算机科学硕士项目。'
    };
    SLX.tr.result = dict[text] || (SLX.tr.to === '中文' ? '（示例结果）这是一段中文翻译：' + text : '（示例结果）This is a sample translation: ' + text);
    SLX.tr.history.unshift({ text: text, out: SLX.tr.result });
    SLX.tr.mode = 'result';
    SLX.render();
  };
  SLX.trBackHome = function () { SLX.tr.mode = 'home'; SLX.render(); };
  SLX.trCopy = function (t) { toast('已复制：' + (t || '译文')); };
  SLX.trCopyField = function (side) { SLX.trCopy(side === 'result' ? SLX.tr.result : SLX.tr.text); };
  SLX.trDoIdx = function (i) { const h = (SLX.tr.history || [])[i]; if (h) SLX.trDo(h.text); };
  SLX.trSpeak = function () { toast('朗读中（演示）'); };
  SLX.views['student/translate'] = function () {
    if (SLX.tr.mode === 'result') {
      return `
      <div class="so-tr-result">
        <div class="so-tr-nav">
          <button class="so-back" onclick="SLX.trBackHome()">${icon('back', 24)}</button>
          <button class="so-lang-pill" onclick="SLX.trOpenLang('from')">${SLX.tr.from} ${icon('down', 16)}</button>
          <button class="so-swap" onclick="SLX.trSwap()">${soIcon('swap', 18, 2)}</button>
          <button class="so-lang-pill" onclick="SLX.trOpenLang('to')">${SLX.tr.to} ${icon('down', 16)}</button>
        </div>
        <div class="so-tr-card">
          <div class="so-tr-block">
            <div class="so-tr-txt">${esc(SLX.tr.text)}</div>
            <button class="so-tr-copy" onclick="SLX.trCopyField('text')">${soIcon('copy', 22)}</button>
            <button class="so-tr-spk" onclick="SLX.trSpeak()">${soIcon('speaker', 19, 2)}</button>
          </div>
          <div class="so-tr-divider"></div>
          <div class="so-tr-block">
            <div class="so-tr-txt en">${esc(SLX.tr.result)}</div>
            <button class="so-tr-copy" onclick="SLX.trCopyField('result')">${soIcon('copy', 22)}</button>
            <button class="so-tr-spk" onclick="SLX.trSpeak()">${soIcon('speaker', 19, 2)}</button>
          </div>
        </div>
        <div class="so-tr-bottom">
          <button class="so-tr-mini cam" onclick="SLX.toast('拍照翻译（演示）')">${soIcon('camera', 24)}</button>
          <button class="so-tr-mini chat" onclick="SLX.toast('对话翻译（演示）')">${icon('message', 24)}</button>
          <button class="so-btn-y grow" onclick="SLX.trBackHome()">输入翻译</button>
        </div>
      </div>`;
    }
    const langs = ['自动检测语言', '法文', '中文', '英文', '韩文', '爱沙尼亚文', '爱尔兰语', '阿塞拜疆语', '阿姆哈拉语', '阿尔尼亚语', '阿拉伯文', '保加利亚文', '冰岛语'];
    return `
    <div class="so-page so-tr-home">
      <div class="so-tr-hero">
        <div class="so-tr-ht">
          <h1>闪留学翻译</h1>
          <div class="so-tr-checks"><span>${iconFill('check', 14)} 出国游</span><span>${iconFill('check', 14)} 考级</span><span>${iconFill('check', 14)} 查单词</span></div>
        </div>
        <img class="so-tr-heroimg" src="${img('so-trans-hero')}" alt="">
      </div>
      <div class="so-tr-card">
        <div class="so-tr-input">
          <input id="tr-input" placeholder="输入您要翻译的文字" value="${esc(SLX.tr.text)}" onkeydown="if(event.key==='Enter')SLX.trDo()">
          <button onclick="SLX.trDo()" aria-label="翻译">${soIcon('arrow', 22, 2)}</button>
        </div>
        <div class="so-tr-modes">
          <button class="so-tr-mode" onclick="SLX.toast('拍照翻译（演示）')">
            <div><b>拍照翻译</b><p>轻松翻译更省心</p></div>
            <span class="so-mode-ic blue">${soIcon('camera', 26)}</span>
          </button>
          <button class="so-tr-mode" onclick="SLX.toast('对话翻译（演示）')">
            <div><b>对话翻译</b><p>面对面聊更方便</p></div>
            <span class="so-mode-ic red">${icon('message', 26)}</span>
          </button>
        </div>
        <div class="so-tr-langrow">
          <button class="so-lang" onclick="SLX.trOpenLang('from')">${SLX.tr.from} ${icon('down', 16)}</button>
          <button class="so-swap" onclick="SLX.trSwap()">${icon('translate', 20)}</button>
          <button class="so-lang" onclick="SLX.trOpenLang('to')">${SLX.tr.to} ${icon('down', 16)}</button>
        </div>
      </div>

      <div class="so-tr-hist">
        <div class="so-sec-h"><b>历史翻译</b><button class="so-hist-range">近3天 ${icon('down', 14)}</button></div>
        ${(SLX.tr.history || []).slice(0, 4).map((h, hi) => `
          <div class="so-hist-card" onclick="SLX.trDoIdx(${hi})">
            <b>${esc(h.text)}</b>
            <p>${esc(h.out)}</p>
          </div>`).join('')}
      </div>
      <div class="so-bottom-space"></div>

      ${SLX.tmp.trLangOpen ? `
      <div class="so-mask" onclick="SLX.trCloseLang()">
        <div class="so-lang-sheet" onclick="event.stopPropagation()">
          <div class="so-lang-sel">
            <button class="so-lang-pill on" onclick="SLX.trCloseLang()">${SLX.tr[SLX.tmp.trLangSide] || '中文'} ${icon('down', 16)}</button>
            <button class="so-swap" onclick="SLX.trSwap()">${icon('translate', 20)}</button>
            <button class="so-lang-pill" onclick="SLX.trOpenLang(SLX.tmp.trLangSide === 'from' ? 'to' : 'from')">${SLX.tr[SLX.tmp.trLangSide === 'from' ? 'to' : 'from']} ${icon('down', 16)}</button>
          </div>
          <div class="so-lang-label">常用语言</div>
          ${langs.map((l) => `<div class="so-lang-item ${l === SLX.tr[SLX.tmp.trLangSide] ? 'on' : ''}" onclick="SLX.trSetLang('${SLX.tmp.trLangSide}', '${l}')">${l}</div>`).join('')}
        </div>
      </div>` : ''}
    </div>`;
  };

})();
