/* 闪留学 H5 · 社交视图：圈子 / 帖子 / 消息 / 聊天 / 我的 / 收藏 / 选校 / 订单 / 老师端 */
(function () {
  const D = window.SLX_DATA;
  const { icon, iconFill, esc, nav, go, back, toast, state, save } = SLX;

  SLX.tmp = SLX.tmp || {};

  /* ================= 公共小工具 ================= */
  function nowHM() {
    const d = new Date();
    return ('0' + d.getHours()).slice(-2) + ':' + ('0' + d.getMinutes()).slice(-2);
  }
  function avatar(name, cls, bg) {
    const dark = bg === '#1A1A1A' || bg === '#000000' || bg === '#0C2340' || bg === '#002147';
    return '<span class="avatar ' + (cls || '') + '"' +
      (bg ? ' style="background:' + bg + ';color:' + (dark ? '#fff' : '#000') + '"' : '') +
      '>' + esc(name) + '</span>';
  }
  function emptyState(title, desc, btnText, btnPath) {
    return '<div class="empty">' +
      '<img src="https://media.doubao.com/space/api/box/stream/download/all_by_mount_point/KTEebLBPzoieOuxFgS7ckMxin0b" alt="小闪">' +
      '<b>' + esc(title) + '</b>' +
      (desc ? '<p>' + esc(desc) + '</p>' : '') +
      (btnText ? '<button class="btn btn-primary" onclick="SLX.go(\'' + btnPath + '\')">' + esc(btnText) + '</button>' : '') +
      '</div>';
  }

  const POST_TAG_CLS = {
    '美国大学': 'tag-y', '范德堡大学': 'tag-p', '英国G5': 'tag-b',
    '新加坡留学': 'tag-t', '科研竞赛': 'tag-o', '生活分享': 'tag-g'
  };
  const COMM_TAGS = ['全部', '美国大学', '范德堡大学', '英国G5', '新加坡留学', '科研竞赛'];
  const NEW_TAGS = ['美国大学', '英国G5', '新加坡留学', '科研竞赛', '生活分享'];

  function allPosts() { return D.posts.concat(state.postsExtra || []); }
  function postLikes(p) { return (p.likes || 0) + (state.liked[p.id] ? 1 : 0); }
  function addedComments(pid) { return (SLX.tmp.comments && SLX.tmp.comments[pid]) || []; }
  function postCommentCount(p) { return (p.comments || 0) + addedComments(p.id).length; }

  const SEED_COMMENTS = {
    po1: [
      { author: '范德堡学长 Allen', avatar: 'A', time: '2 小时前', text: '如果更看重本科通识教育和校内资源，哈佛不会让你失望；如果想更早进实验室做项目，MIT 的理工与创业氛围会更适合你。' },
      { author: '小鹿同学', avatar: '鹿', time: '1 小时前', text: '谢谢学长，我再仔细对比一下两边的课程设置和科研方向。' }
    ],
    po2: [
      { author: '教育学院小助手', avatar: '教', time: '4 小时前', text: 'Peabody 的师生比确实很高，建议申请时在文书里具体写出你想跟进的教授方向。' }
    ],
    po3: [
      { author: '牛剑上岸人', avatar: '牛', time: '昨天', text: '面试重在思路展示，不会的题可以先说自己的分析框架，不要直接放弃。' }
    ],
    po4: [
      { author: 'NUS 在读学姐', avatar: 'N', time: '昨天', text: '春季入学的名额相对少，材料一定要提前备齐，雅思建议在递交前考到目标分。' }
    ],
    po5: [
      { author: '科研小白', avatar: '白', time: '2 天前', text: '被拒绝很正常，教授更看重你是否真的读过他的论文、有没有自己的问题。' }
    ]
  };

  /* ================= A1. 圈子列表 ================= */
  SLX.tmp.commTag = SLX.tmp.commTag || '全部';
  SLX.tmp.commQ = SLX.tmp.commQ || '';

  SLX.setCommTag = function (t) { SLX.tmp.commTag = t; SLX.render(); };
  SLX.onCommSearch = function (v) {
    SLX.tmp.commQ = v || '';
    SLX.filterPostCards(v);
  };
  SLX.filterPostCards = function (q) {
    q = (q || '').trim().toLowerCase();
    const nodes = document.querySelectorAll('[data-postcard]');
    for (let i = 0; i < nodes.length; i++) {
      const hay = (nodes[i].getAttribute('data-hay') || '').toLowerCase();
      nodes[i].style.display = (!q || hay.indexOf(q) >= 0) ? '' : 'none';
    }
  };
  SLX.toggleLike = function (id) {
    SLX.like(id);
    SLX.render();
  };

  SLX.views['student/community'] = function () {
    const tag = SLX.tmp.commTag;
    const q = (SLX.tmp.commQ || '').trim().toLowerCase();
    const list = allPosts().filter(function (p) {
      const tagOk = tag === '全部' || p.tag === tag;
      const qOk = !q || (p.title + ' ' + p.text + ' ' + p.author + ' ' + p.tag).toLowerCase().indexOf(q) >= 0;
      return tagOk && qOk;
    });

    return `
    <div class="page">
      <div style="background:var(--yellow);border-bottom:2px solid #000;padding:14px 16px 12px">
        <div class="row between">
          <div style="font-size:22px;font-weight:900;letter-spacing:-.3px">圈子</div>
          <button class="btn btn-dark btn-sm" onclick="SLX.go('student/post-new')">${icon('plus', 15)} 发帖</button>
        </div>
        <div class="search mt10" style="background:#fff;border:1.5px solid #000">
          ${icon('search', 18)}
          <input id="comm-q" placeholder="搜索帖子标题、正文、作者" value="${esc(SLX.tmp.commQ || '')}" oninput="SLX.onCommSearch(this.value)">
        </div>
      </div>
      <div class="chip-scroll" style="padding:12px 16px 4px">
        ${COMM_TAGS.map(function (t) {
          return `<button class="chip ${tag === t ? 'on' : ''}" onclick="SLX.setCommTag('${t}')">${esc(t)}</button>`;
        }).join('')}
      </div>
      <div class="page-pad" style="padding-top:8px">
        ${list.length ? list.map(function (p) {
          const liked = !!state.liked[p.id];
          return `
          <div class="post" data-postcard data-hay="${esc(p.title + ' ' + p.text + ' ' + p.author + ' ' + p.tag)}" onclick="SLX.go('student/post/${p.id}')" style="cursor:pointer">
            <div class="row gap8">
              ${avatar(p.avatar, 'sm')}
              <div class="grow" style="min-width:0">
                <div class="f13 semi ellipsis">${esc(p.author)}</div>
                <div class="f11 t3">${esc(p.time)}</div>
              </div>
              <span class="tag ${POST_TAG_CLS[p.tag] || ''}">${esc(p.tag)}</span>
            </div>
            <div class="f15 bold mt8">${esc(p.title)}</div>
            <div class="f13 t2 clamp2 mt4">${esc(p.text)}</div>
            <div class="row gap16 mt10">
              <button class="row gap4 f12 t2" style="border:0;background:transparent;padding:4px 0" onclick="event.stopPropagation();SLX.toggleLike('${p.id}')">
                <span style="color:${liked ? 'var(--red)' : 'inherit'};display:inline-flex">${liked ? iconFill('heart', 16) : icon('heart', 16)}</span>
                <span>${postLikes(p)}</span>
              </button>
              <span class="row gap4 f12 t2">${icon('chat', 16)} ${postCommentCount(p)}</span>
              <span class="f11 t3" style="margin-left:auto">查看详情 ${icon('right', 13)}</span>
            </div>
          </div>`;
        }).join('') : emptyState('没有符合条件的帖子', '换个标签或关键词试试吧', '去发帖', 'student/post-new')}
        <div style="height:16px"></div>
      </div>
    </div>`;
  };

  /* ================= A2. 帖子详情 + 评论 ================= */
  SLX.sendComment = function (pid) {
    const el = document.getElementById('comment-input');
    const text = (el && el.value || '').trim();
    if (!text) { toast('请输入评论内容'); return; }
    if (!SLX.tmp.comments) SLX.tmp.comments = {};
    if (!SLX.tmp.comments[pid]) SLX.tmp.comments[pid] = [];
    SLX.tmp.comments[pid].push({ author: D.me.name, avatar: D.me.avatar, time: '刚刚', text: text });
    if (el) el.value = '';
    toast('评论成功');
    SLX.render();
    setTimeout(function () { window.scrollTo(0, document.body.scrollHeight); }, 30);
  };

  SLX.views['student/post/:id'] = function (params) {
    const id = params.id;
    const p = allPosts().filter(function (x) { return x.id === id; })[0];
    if (!p) {
      return `<div class="page">${nav('帖子详情')}${emptyState('帖子不存在或已删除', '', '返回圈子', 'student/community')}</div>`;
    }
    const liked = !!state.liked[p.id];
    const comments = (SEED_COMMENTS[id] || []).concat(addedComments(id));

    return `
    <div class="page no-tab" style="display:flex;flex-direction:column;min-height:100vh">
      ${nav('帖子详情')}
      <div class="grow page-pad" style="padding-top:14px;padding-bottom:12px">
        <div class="card">
          <div class="row gap8">
            ${avatar(p.avatar)}
            <div class="grow">
              <div class="f14 semi">${esc(p.author)}</div>
              <div class="f11 t3 mt2">${esc(p.time)} · 发布于留学圈子</div>
            </div>
            <span class="tag ${POST_TAG_CLS[p.tag] || ''}">${esc(p.tag)}</span>
          </div>
          <div class="f17 bold mt12" style="font-size:17px;line-height:1.45">${esc(p.title)}</div>
          <div class="f14 mt10" style="line-height:1.75;color:var(--t1)">${esc(p.text)}</div>
          <div class="divider"></div>
          <div class="row gap16">
            <button class="row gap6 f13" style="border:0;background:transparent;padding:4px 0;color:${liked ? 'var(--red)' : 'var(--t2)'}" onclick="SLX.toggleLike('${p.id}')">
              ${liked ? iconFill('heart', 18) : icon('heart', 18)} ${postLikes(p)}
            </button>
            <span class="row gap6 f13 t2">${icon('chat', 18)} ${postCommentCount(p)}</span>
            <span class="f12 t3" style="margin-left:auto">分享</span>
          </div>
        </div>

        <div class="section-title f15 mt16" style="padding:0 2px">全部评论 ${comments.length}</div>
        <div class="mt8">
          ${comments.length ? comments.map(function (c) {
            return `
            <div class="card mb8">
              <div class="row gap8">
                ${avatar(c.avatar, 'sm')}
                <div class="grow">
                  <div class="f13 semi">${esc(c.author)}</div>
                  <div class="f11 t3">${esc(c.time)}</div>
                </div>
              </div>
              <div class="f13 mt8" style="line-height:1.65">${esc(c.text)}</div>
            </div>`;
          }).join('') : '<div class="f13 t3" style="text-align:center;padding:24px 0">还没有评论，来抢沙发吧～</div>'}
        </div>
      </div>
      <div class="chat-inputbar">
        <input id="comment-input" placeholder="说点什么…" onkeydown="if(event.key==='Enter')SLX.sendComment('${p.id}')">
        <button onclick="SLX.sendComment('${p.id}')" aria-label="发送评论">${icon('send', 18)}</button>
      </div>
    </div>`;
  };

  /* ================= A3. 发布帖子 ================= */
  SLX.tmp.newTag = SLX.tmp.newTag || '美国大学';
  SLX.tmp.newTitle = SLX.tmp.newTitle || '';
  SLX.tmp.newText = SLX.tmp.newText || '';

  SLX.setNewTag = function (t) { SLX.tmp.newTag = t; SLX.render(); };
  SLX.onNewTitle = function (v) { SLX.tmp.newTitle = v; };
  SLX.onNewText = function (v) { SLX.tmp.newText = v; };
  SLX.publishPost = function () {
    const title = (SLX.tmp.newTitle || '').trim();
    const text = (SLX.tmp.newText || '').trim();
    if (!title) {
      toast('请填写帖子标题');
      const el = document.getElementById('pn-title');
      if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); el.focus(); }
      return;
    }
    if (!text) {
      toast('请填写帖子正文');
      const el = document.getElementById('pn-text');
      if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); el.focus(); }
      return;
    }
    const p = {
      id: 'pe' + Date.now(),
      author: D.me.name,
      avatar: D.me.avatar,
      time: '刚刚',
      tag: SLX.tmp.newTag || '美国大学',
      title: title,
      text: text,
      likes: 0,
      comments: 0,
      uid: ''
    };
    state.postsExtra = state.postsExtra || [];
    state.postsExtra.unshift(p);
    save();
    SLX.tmp.newTitle = '';
    SLX.tmp.newText = '';
    SLX.tmp.newTag = '美国大学';
    toast('发布成功');
    go('student/community');
  };

  SLX.views['student/post-new'] = function () {
    return `
    <div class="page no-tab">
      ${nav('发布帖子')}
      <div class="page-pad" style="padding-top:14px">
        <div class="card card-strong">
          <div class="field">
            <div class="field-label">标题<i>*</i></div>
            <input id="pn-title" class="input" maxlength="40" placeholder="用你的标题吸引更多人关注吧～"
              value="${esc(SLX.tmp.newTitle || '')}" oninput="SLX.onNewTitle(this.value)">
          </div>
          <div class="field">
            <div class="field-label">正文<i>*</i></div>
            <textarea id="pn-text" class="textarea" rows="7" maxlength="1000" placeholder="发布动态，一起分享留学相关的事情吧！"
              oninput="SLX.onNewText(this.value)">${esc(SLX.tmp.newText || '')}</textarea>
          </div>
          <div class="field" style="margin-bottom:0">
            <div class="field-label">选择话题标签</div>
            <div class="chip-scroll" style="padding:2px 0;flex-wrap:wrap;overflow:visible">
              ${NEW_TAGS.map(function (t) {
                return `<button type="button" class="chip ${SLX.tmp.newTag === t ? 'on' : ''}" style="margin-right:8px;margin-bottom:8px" onclick="SLX.setNewTag('${t}')">${esc(t)}</button>`;
              }).join('')}
            </div>
          </div>
        </div>
        <div class="f12 t3" style="padding:10px 4px">发布后将展示在圈子列表，请勿发布违规内容；演示数据仅保存在本机。</div>
      </div>
      <div class="sticky-cta">
        <button class="btn btn-primary btn-block" onclick="SLX.publishPost()">${icon('plus', 18)} 发布</button>
      </div>
    </div>`;
  };

  /* ================= A4. 消息（通知 / 私聊） ================= */
  SLX.tmp.mtab = SLX.tmp.mtab || 'notice';
  SLX.setMTab = function (t) { SLX.tmp.mtab = t; SLX.render(); };

  const NOTICE_CLS = { '回复': 'tag-t', '预约': 'tag-y', '系统': 'tag-b', '直播': 'tag-o' };

  function chatRow(c) {
    const badge = c.unread > 0 ? '<span class="badge-red">' + (c.unread > 99 ? '99+' : c.unread) + '</span>' : '';
    return `
    <a class="cell" href="#/student/chat/${c.id}">
      ${avatar(c.avatar, '', c.color)}
      <div class="grow" style="min-width:0">
        <div class="row between gap8">
          <b class="f14 ellipsis">${esc(c.name)}</b>
          <span class="f11 t3" style="flex:none">${esc(c.time)}</span>
        </div>
        <div class="row between gap8 mt4">
          <span class="f12 t2 ellipsis grow">${esc(c.last)}</span>
          ${badge}
        </div>
      </div>
    </a>`;
  }

  SLX.views['student/messages'] = function () {
    const tab = SLX.tmp.mtab;
    return `
    <div class="page">
      <div style="background:var(--yellow);border-bottom:2px solid #000;padding:16px 16px 14px">
        <div style="font-size:22px;font-weight:900;letter-spacing:-.3px">消息</div>
      </div>
      <div class="page-pad" style="padding-top:14px">
        <div style="display:flex;background:var(--subtle);border-radius:var(--r-pill);padding:4px">
          <button class="grow" style="height:34px;border:0;border-radius:var(--r-pill);font-size:14px;${tab === 'notice' ? 'background:#000;color:var(--yellow);font-weight:700' : 'background:transparent;color:var(--t2)'}" onclick="SLX.setMTab('notice')">通知</button>
          <button class="grow" style="height:34px;border:0;border-radius:var(--r-pill);font-size:14px;${tab === 'chat' ? 'background:#000;color:var(--yellow);font-weight:700' : 'background:transparent;color:var(--t2)'}" onclick="SLX.setMTab('chat')">私聊</button>
        </div>

        ${tab === 'notice' ? `
          <div class="mt12">
            ${D.notifications.length ? D.notifications.map(function (n) {
              return `
              <div class="card mb10" onclick="SLX.toast('${esc(n.title)}（演示）')" style="cursor:pointer">
                <div class="row gap8">
                  <span class="tag ${NOTICE_CLS[n.type] || ''}">${esc(n.type)}</span>
                  <b class="f14 grow ellipsis">${esc(n.title)}</b>
                  ${n.unread ? '<span class="dot"></span>' : ''}
                  <span class="f11 t3" style="flex:none">${esc(n.time)}</span>
                </div>
                <div class="f13 t2 clamp2 mt8" style="line-height:1.6">${esc(n.text)}</div>
              </div>`;
            }).join('') : emptyState('暂无通知', '预约、回复与系统消息会出现在这里')}
          </div>` : `
          <div class="card mt12" style="padding:4px 14px">
            ${D.chats.length ? D.chats.map(chatRow).join('') : emptyState('暂无私聊', '去圈子认识更多同学吧', '去圈子', 'student/community')}
          </div>`}
      </div>
    </div>`;
  };

  /* ================= A5. 聊天页 ================= */
  SLX.chatThread = function (id) {
    if (!SLX.tmp.threads) SLX.tmp.threads = {};
    if (!SLX.tmp.threads[id]) {
      const seed = (D.chatThreads && D.chatThreads[id]) || [];
      SLX.tmp.threads[id] = seed.map(function (m) { return Object.assign({}, m); });
    }
    return SLX.tmp.threads[id];
  };
  SLX.aiAutoReply = function (text) {
    if (/选校|学校|大学|院校|申请/.test(text)) {
      return '建议按「冲刺 3 所 + 稳妥 3 所 + 保底 2 所」搭梯度，先做一次录取率测试，我可以帮你细化到具体院校和专业～';
    }
    if (/文书|PS|个人陈述| essay/i.test(text)) {
      return '文书可以按「高光经历—行动—结果」的结构展开，先列出 3 段最有代表性的经历，需要的话我可以帮你梳理大纲。';
    }
    if (/雅思|托福|语言|成绩/.test(text)) {
      return '语言成绩建议尽早考出目标分，英国 G5 一般建议雅思 7.0（单项不低于 6.5），美国 Top 30 建议托福 105+。';
    }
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
    const c = D.chats.filter(function (x) { return x.id === id; })[0] || { name: '聊天', avatar: '聊', color: '#1A1A1A' };
    const th = SLX.chatThread(id);
    const right = c.isAI
      ? '<button class="btn-link f12" onclick="SLX.go(\'student/quiz\')">去做测试</button>'
      : '';

    return `
    <div class="page no-tab" style="display:flex;flex-direction:column;min-height:100vh;background:var(--page)">
      ${nav(c.name, { right: right })}
      <div class="grow page-pad" style="padding-top:14px;padding-bottom:10px">
        ${th.length ? th.map(function (m) {
          if (m.from === 'me') {
            return `
            <div class="msg me">
              ${avatar(D.me.avatar, '')}
              <div class="bubble">${esc(m.text)}</div>
            </div>`;
          }
          if (m.from === 'ai') {
            return `
            <div class="msg ai">
              <img src="https://media.doubao.com/space/api/box/stream/download/all_by_mount_point/KTEebLBPzoieOuxFgS7ckMxin0b" style="width:32px;height:32px;border-radius:50%;border:1.5px solid #000" alt="小闪">
              <div class="bubble">${esc(m.text)}</div>
            </div>`;
          }
          return `
          <div class="msg other">
            ${avatar(c.avatar, '', c.color)}
            <div class="bubble">${esc(m.text)}</div>
          </div>`;
        }).join('') : `
          <div class="empty"><img src="https://media.doubao.com/space/api/box/stream/download/all_by_mount_point/KTEebLBPzoieOuxFgS7ckMxin0b" alt=""><b>开始聊天吧</b><p>发送第一条消息</p></div>`}
      </div>
      <div class="chat-inputbar">
        <input id="chat-input" placeholder="输入消息…" onkeydown="if(event.key==='Enter')SLX.sendChat('${id}')">
        <button onclick="SLX.sendChat('${id}')" aria-label="发送">${icon('send', 18)}</button>
      </div>
    </div>`;
  };

  /* ================= A6. 我的 ================= */
  function meCell(ic, label, onclick, extra) {
    return `
    <div class="cell" onclick="${onclick}" style="cursor:pointer">
      <span class="cell-ic">${icon(ic, 18)}</span>
      <span class="grow f14">${label}</span>
      ${extra || ''}
      ${icon('right', 16)}
    </div>`;
  }

  SLX.switchTeacher = function () {
    state.role = 'teacher';
    save();
    go('teacher/home');
  };
  SLX.logout = function () {
    state.loggedIn = false;
    save();
    go('login');
  };

  SLX.views['student/me'] = function () {
    const m = D.me;
    const favN = (state.favorites || []).length;
    const choiceN = (state.choices || []).length;
    const orderN = (D.orders || []).length;

    return `
    <div class="page">
      <div style="background:var(--yellow);border-bottom:2px solid #000;padding:22px 16px 20px">
        <div class="row gap12">
          ${avatar(m.avatar, 'lg')}
          <div class="grow" style="min-width:0">
            <div class="f18 bold">${esc(m.name)}</div>
            <div class="f12 t2 mt4">${esc(m.school)}</div>
          </div>
          <button class="btn btn-dark btn-sm" onclick="SLX.switchTeacher()">${icon('users', 14)} 切换身份</button>
        </div>
      </div>

      <div class="section" style="padding-top:14px">
        <div class="card card-strong">
          <div style="display:grid;grid-template-columns:1fr 1fr;gap:12px 10px">
            <div><div class="f11 t3">目标国家 / 地区</div><div class="f14 semi mt4">${esc(m.target)}</div></div>
            <div><div class="f11 t3">目标专业</div><div class="f14 semi mt4">${esc(m.major)}</div></div>
            <div><div class="f11 t3">GPA</div><div class="f14 semi mt4">${esc(m.gpa)}</div></div>
            <div><div class="f11 t3">雅思</div><div class="f14 semi mt4">${esc(m.ielts)}</div></div>
          </div>
        </div>

        <div class="card mt12" style="padding:4px 0">
          <div class="row">
            <a class="stat" href="#/student/favorites" style="border-right:1px solid var(--line)"><b>${favN}</b><span>收藏</span></a>
            <a class="stat" href="#/student/choices" style="border-right:1px solid var(--line)"><b>${choiceN}</b><span>选校</span></a>
            <a class="stat" href="#/student/orders"><b>${orderN}</b><span>订单</span></a>
          </div>
        </div>

        <div class="card mt12" style="padding:2px 14px">
          ${meCell('heart', '我的收藏', "SLX.go('student/favorites')")}
          ${meCell('star', '我的选校', "SLX.go('student/choices')")}
          ${meCell('shop', '我的订单', "SLX.go('student/orders')")}
          ${meCell('booking', '我的预约', "SLX.toast('我的预约：演示版暂未开放')")}
        </div>

        <div class="card mt12" style="padding:2px 14px">
          ${meCell('ai', 'AI 小闪', "SLX.go('student/ai')")}
          ${meCell('translate', '翻译助手', "SLX.go('student/translate')")}
          ${meCell('trophy', '录取率测试', "SLX.go('student/quiz')")}
          ${meCell('set', '设置', "SLX.toast('设置：演示版暂未开放')")}
        </div>

        <button class="btn btn-ghost btn-block mt16" style="color:var(--red);border-color:#F0C9C6" onclick="SLX.logout()">
          ${icon('logout', 18)} 退出登录
        </button>
        <div class="f11 t3" style="text-align:center;margin:14px 0 8px">闪留学 H5 演示版 · 数据仅保存在本机</div>
      </div>
    </div>`;
  };

  /* ================= A7. 我的收藏 ================= */
  SLX.removeFav = function (id) {
    SLX.fav(id);
    SLX.render();
    toast('已取消收藏');
  };

  SLX.views['student/favorites'] = function () {
    const list = (state.favorites || []).map(SLX.uid).filter(Boolean);
    return `
    <div class="page">
      ${nav('我的收藏')}
      <div class="page-pad" style="padding-top:14px">
        ${list.length ? list.map(function (u) {
          return `
          <div class="uni-card">
            <a href="#/student/university/${u.id}" style="display:flex;gap:12px;flex:1;min-width:0">
              ${SLX.uniCover(u)}
              <div class="grow" style="min-width:0">
                <b class="f15 ellipsis" style="display:block">${esc(u.name)}</b>
                <div class="f11 t3 ellipsis mt4">${esc(u.en)}</div>
                <div class="f12 t2 mt6">${esc(u.country)} · QS ${u.qs}</div>
                <div class="f11 t3 mt4 ellipsis">${esc(u.city)}</div>
              </div>
            </a>
            <button class="btn btn-ghost btn-sm" style="align-self:center;flex:none" onclick="event.preventDefault();event.stopPropagation();SLX.removeFav('${u.id}')">取消收藏</button>
          </div>`;
        }).join('') : emptyState('还没有收藏院校', '看到心仪的大学，点爱心收藏起来吧', '去院校库', 'student/college')}
        <div style="height:16px"></div>
      </div>
    </div>`;
  };

  /* ================= A8. 我的选校 ================= */
  SLX.removeChoice = function (id) {
    SLX.choice(id);
    SLX.render();
    toast('已移出选校列表');
  };

  function choiceLevels() {
    const map = { '冲刺': [], '稳妥': [], '保底': [] };
    (D.quizResult && D.quizResult.schools || []).forEach(function (s) {
      if (map[s.level] && map[s.level].indexOf(s.uid) < 0) map[s.level].push(s.uid);
    });
    const fb = { '冲刺': ['u1', 'u4'], '稳妥': ['u3', 'u5'], '保底': ['u7', 'u8'] };
    ['冲刺', '稳妥', '保底'].forEach(function (lv) {
      if (!map[lv].length) map[lv] = fb[lv].slice();
    });
    return map;
  }
  const LEVEL_CLS = { '冲刺': 'tag-o', '稳妥': 'tag-y', '保底': 'tag-g' };

  SLX.views['student/choices'] = function () {
    const list = (state.choices || []).map(SLX.uid).filter(Boolean);
    const levels = choiceLevels();
    return `
    <div class="page">
      ${nav('我的选校')}
      <div class="page-pad" style="padding-top:14px">
        <div class="card card-strong" style="background:var(--yellow-soft)">
          <div class="row between">
            <div class="f15 bold">选校梯度建议</div>
            <span class="tag tag-y">${esc(D.quizResult ? D.quizResult.rate : '68%')} 录取率评估</span>
          </div>
          <div class="f12 t2 mt6">基于你的成绩与目标国家生成，仅供参考，可在院校库调整。</div>
          <div class="mt10">
            ${['冲刺', '稳妥', '保底'].map(function (lv) {
              const names = levels[lv].map(function (uid) {
                const u = SLX.uid(uid);
                return u ? u.name : '';
              }).filter(Boolean).join('、');
              return `
              <div class="row gap8" style="padding:7px 0;border-bottom:1px dashed var(--line)">
                <span class="tag ${LEVEL_CLS[lv]}">${lv}</span>
                <span class="f13 grow">${esc(names || '暂未匹配')}</span>
              </div>`;
            }).join('')}
          </div>
        </div>

        <div class="section-title f15 mt16" style="padding:0 2px">已加入选校（${list.length}）</div>
        <div class="mt8">
          ${list.length ? list.map(function (u) {
            return `
            <div class="uni-card">
              <a href="#/student/university/${u.id}" style="display:flex;gap:12px;flex:1;min-width:0">
                ${SLX.uniCover(u)}
                <div class="grow" style="min-width:0">
                  <b class="f15 ellipsis" style="display:block">${esc(u.name)}</b>
                  <div class="f11 t3 ellipsis mt4">${esc(u.en)}</div>
                  <div class="f12 t2 mt6">${esc(u.country)} · QS ${u.qs} · 录取率 ${esc(u.stats ? u.stats.rate : u.rate)}</div>
                </div>
              </a>
              <button class="btn btn-ghost btn-sm" style="align-self:center;flex:none" onclick="event.preventDefault();event.stopPropagation();SLX.removeChoice('${u.id}')">移除</button>
            </div>`;
          }).join('') : emptyState('还没有加入选校', '在院校详情中点击「加入选校」，搭建你的申请梯度', '去院校库', 'student/college')}
        </div>
        <div style="height:16px"></div>
      </div>
    </div>`;
  };

  /* ================= A9. 我的订单 ================= */
  SLX.orderCta = function (cta) { toast('演示环境：' + cta); };
  const ORDER_CLS = { '待支付': 'tag-o', '已预约': 'tag-y', '已完成': 'tag-g' };

  SLX.views['student/orders'] = function () {
    const list = D.orders || [];
    return `
    <div class="page">
      ${nav('我的订单')}
      <div class="page-pad" style="padding-top:14px">
        ${list.length ? list.map(function (o) {
          return `
          <div class="card mb12">
            <div class="row between gap8">
              <b class="f14 grow ellipsis">${esc(o.name)}</b>
              <span class="tag ${ORDER_CLS[o.status] || 'tag'}">${esc(o.status)}</span>
            </div>
            <div class="f12 t3 mt6">${esc(o.time)}</div>
            <div class="divider"></div>
            <div class="row between">
              <b style="color:var(--orange);font-size:16px">${esc(o.price)}</b>
              <button class="btn btn-primary btn-sm" onclick="SLX.orderCta('${esc(o.cta)}')">${esc(o.cta)}</button>
            </div>
          </div>`;
        }).join('') : emptyState('暂无订单', '预约咨询、科研项目与学分课程都会出现在这里')}
        <div style="height:16px"></div>
      </div>
    </div>`;
  };

  /* ================= B1. 老师首页 ================= */
  SLX.switchStudent = function () {
    state.role = 'student';
    save();
    go('student/home');
  };

  SLX.views['teacher/home'] = function () {
    const t = D.teacher;
    const st = D.teacherData.stats;
    const todoN = D.teacherData.tasks.reduce(function (s, x) { return s + x.count; }, 0);
    const students = D.teacherData.students;
    const statusCls = { '进行中': 'tag-y', '待跟进': 'tag-o', '新学生': 'tag-g' };

    return `
    <div class="page">
      <div style="background:var(--yellow);border-bottom:2px solid #000;padding:18px 16px 20px">
        <div class="row gap12">
          ${avatar(t.name.slice(0, 1), 'lg', '#1A1A1A')}
          <div class="grow" style="min-width:0">
            <div class="f18 bold">${esc(t.name)}</div>
            <div class="f12 t2 mt4 clamp2">${esc(t.title)}</div>
          </div>
        </div>
        <div class="row gap8 mt12">
          <span class="tag tag-b">今日待办 ${todoN}</span>
          <span class="tag tag-y">${esc(t.years)}经验</span>
          <span class="tag tag-g">好评率 ${esc(t.rate)}</span>
        </div>
      </div>

      <div class="section" style="padding-top:14px">
        <div class="card card-strong">
          <div class="row">
            <div class="stat"><b>${st.today}</b><span>今日咨询</span></div>
            <div class="stat" style="border-left:1px solid var(--line)"><b>${st.week}</b><span>本周学生</span></div>
            <div class="stat" style="border-left:1px solid var(--line)"><b style="color:var(--red)">${st.unread}</b><span>未读消息</span></div>
          </div>
        </div>

        <div class="section-head mt16">
          <div class="section-title">待办任务</div>
        </div>
        <div class="card" style="padding:2px 14px">
          ${D.teacherData.tasks.map(function (task) {
            return `
            <div class="cell" onclick="SLX.toast('${esc(task.title)}：${esc(task.desc)}（演示）')" style="cursor:pointer">
              <span class="num-badge">${task.count}</span>
              <div class="grow" style="min-width:0">
                <div class="f14 semi">${esc(task.title)}</div>
                <div class="f12 t2 ellipsis mt2">${esc(task.desc)}</div>
              </div>
              ${icon('right', 16)}
            </div>`;
          }).join('')}
        </div>

        <div class="section-head mt16">
          <div class="section-title">我的学生</div>
          <button class="section-more" onclick="SLX.go('teacher/students')">查看全部${icon('right', 14)}</button>
        </div>
        ${students.slice(0, 3).map(function (s) {
          return `
          <div class="card mb10" onclick="SLX.go('teacher/student/${s.id}')" style="cursor:pointer">
            <div class="row gap10">
              ${avatar(s.avatar, '', '#1A1A1A')}
              <div class="grow" style="min-width:0">
                <div class="row between gap8">
                  <b class="f14 ellipsis">${esc(s.name)}</b>
                  <span class="tag ${statusCls[s.status] || 'tag'}">${esc(s.status)}</span>
                </div>
                <div class="f12 t2 ellipsis mt2">${esc(s.school)} · ${esc(s.target)}</div>
              </div>
            </div>
            <div class="row gap8 mt10">
              <div class="progressbar grow"><i style="width:${s.progress}%"></i></div>
              <span class="f11 t2" style="flex:none">${s.progress}%</span>
            </div>
            <div class="f11 t3 mt6">${icon('clock', 12)} ${esc(s.next)}</div>
          </div>`;
        }).join('')}

        <button class="btn btn-ghost btn-block mt12" onclick="SLX.switchStudent()">${icon('user', 18)} 切回学生身份</button>
        <div style="height:16px"></div>
      </div>
    </div>`;
  };

  /* ================= B2. 我的学生 ================= */
  SLX.filterStudents = function (v) {
    const q = (v || '').trim().toLowerCase();
    const nodes = document.querySelectorAll('[data-studentcard]');
    for (let i = 0; i < nodes.length; i++) {
      const hay = (nodes[i].getAttribute('data-name') || '').toLowerCase();
      nodes[i].style.display = (!q || hay.indexOf(q) >= 0) ? '' : 'none';
    }
  };

  SLX.views['teacher/students'] = function () {
    const list = D.teacherData.students;
    const statusCls = { '进行中': 'tag-y', '待跟进': 'tag-o', '新学生': 'tag-g' };
    return `
    <div class="page">
      <div style="background:var(--yellow);border-bottom:2px solid #000;padding:14px 16px 12px">
        <div class="row between">
          <div style="font-size:22px;font-weight:900;letter-spacing:-.3px">我的学生</div>
          <span class="tag tag-b">${list.length} 人</span>
        </div>
        <div class="search mt10" style="background:#fff;border:1.5px solid #000">
          ${icon('search', 18)}
          <input id="st-q" placeholder="按学生姓名搜索" oninput="SLX.filterStudents(this.value)">
        </div>
      </div>
      <div class="page-pad" style="padding-top:12px">
        ${list.length ? list.map(function (s) {
          return `
          <div class="card mb10" data-studentcard data-name="${esc(s.name + s.school + s.target)}" onclick="SLX.go('teacher/student/${s.id}')" style="cursor:pointer">
            <div class="row gap10">
              ${avatar(s.avatar, '', '#1A1A1A')}
              <div class="grow" style="min-width:0">
                <div class="row between gap8">
                  <b class="f15 ellipsis">${esc(s.name)}</b>
                  <span class="tag ${statusCls[s.status] || 'tag'}">${esc(s.status)}</span>
                </div>
                <div class="f12 t2 ellipsis mt2">${esc(s.school)} · ${esc(s.target)}</div>
              </div>
            </div>
            <div class="row gap8 mt10">
              <span class="tag tag-y" style="flex:none">${esc(s.stage)}</span>
              <div class="progressbar grow"><i style="width:${s.progress}%"></i></div>
              <span class="f11 t2" style="flex:none">${s.progress}%</span>
            </div>
            <div class="f11 t3 mt8">${icon('clock', 12)} 下次预约：${esc(s.next)}</div>
          </div>`;
        }).join('') : emptyState('没有匹配的学生', '换个姓名关键词试试')}
        <div style="height:16px"></div>
      </div>
    </div>`;
  };

  /* ================= B2.1 学生详情 ================= */
  const FOLLOWUPS = {
    s1: [
      { time: '2026-12-20 15:30', text: '完成美英新三地联申定位沟通，确认 CS 方向，建议先补一段科研或实习。' },
      { time: '2026-12-18 10:00', text: '已发送文书初稿框架、推荐信材料清单与成绩单认证指引。' }
    ],
    s2: [
      { time: '2026-12-21 11:00', text: '文书初稿已收到，需强化实习中的量化成果，周五面谈逐项修改。' }
    ],
    s3: [
      { time: '2026-12-22 16:00', text: '首次沟通完成，学生意向英国 G5 教育/传媒方向，待补充雅思成绩。' }
    ],
    s4: [
      { time: '2026-12-23 09:30', text: '申请材料已全部提交，等待面试通知；提醒准备新加坡国立面试。' }
    ]
  };

  SLX.views['teacher/student/:id'] = function (params) {
    const s = D.teacherData.students.filter(function (x) { return x.id === params.id; })[0];
    if (!s) {
      return `<div class="page">${nav('学生详情')}${emptyState('未找到该学生', '', '返回学生列表', 'teacher/students')}</div>`;
    }
    const records = FOLLOWUPS[s.id] || [
      { time: '近期', text: '已建立学生档案，待补充跟进记录。' }
    ];
    const statusCls = { '进行中': 'tag-y', '待跟进': 'tag-o', '新学生': 'tag-g' };

    return `
    <div class="page">
      ${nav('学生详情')}
      <div class="page-pad" style="padding-top:14px">
        <div class="card card-strong">
          <div class="row gap12">
            ${avatar(s.avatar, 'lg', '#1A1A1A')}
            <div class="grow" style="min-width:0">
              <div class="row gap8">
                <b class="f17">${esc(s.name)}</b>
                <span class="tag ${statusCls[s.status] || 'tag'}">${esc(s.status)}</span>
              </div>
              <div class="f12 t2 mt4">${esc(s.school)}</div>
              <div class="f12 t2 mt2">目标：${esc(s.target)}</div>
            </div>
          </div>
          <div class="divider"></div>
          <div class="row between f13">
            <span class="t2">当前阶段</span><b>${esc(s.stage)}</b>
          </div>
          <div class="row between f13 mt8">
            <span class="t2">申请进度</span><b>${s.progress}%</b>
          </div>
          <div class="progressbar mt8"><i style="width:${s.progress}%"></i></div>
          <div class="row between f13 mt10">
            <span class="t2">下次预约</span><b>${esc(s.next)}</b>
          </div>
        </div>

        <div class="section-title f15 mt16" style="padding:0 2px">跟进记录</div>
        <div class="card mt8">
          ${records.map(function (r, i) {
            return `
            <div style="display:flex;gap:10px;${i < records.length - 1 ? 'padding-bottom:12px;margin-bottom:12px;border-bottom:1px solid var(--line)' : ''}">
              <span style="width:8px;height:8px;border-radius:50%;background:var(--yellow);border:1.5px solid #000;margin-top:6px;flex:none"></span>
              <div class="grow">
                <div class="f11 t3">${esc(r.time)}</div>
                <div class="f13 mt4" style="line-height:1.65">${esc(r.text)}</div>
              </div>
            </div>`;
          }).join('')}
        </div>

        <div class="row gap10 mt16">
          <button class="btn btn-ghost" style="flex:1" onclick="SLX.toast('已记录跟进（演示）')">${icon('edit', 17)} 记录跟进</button>
          <button class="btn btn-primary" style="flex:1" onclick="SLX.toast('已发起沟通（演示）')">${icon('chat', 17)} 联系学生</button>
        </div>
        <div style="height:16px"></div>
      </div>
    </div>`;
  };

  /* ================= B3. 老师消息 ================= */
  SLX.views['teacher/messages'] = function () {
    return `
    <div class="page">
      <div style="background:var(--yellow);border-bottom:2px solid #000;padding:16px 16px 14px">
        <div style="font-size:22px;font-weight:900;letter-spacing:-.3px">消息</div>
        <div class="f12 t2 mt4">学生咨询与沟通记录</div>
      </div>
      <div class="page-pad" style="padding-top:14px">
        <div class="card" style="padding:4px 14px">
          ${D.chats.length ? D.chats.map(chatRow).join('') : emptyState('暂无消息')}
        </div>
        <div style="height:16px"></div>
      </div>
    </div>`;
  };

  /* ================= B4. 老师我的 ================= */
  SLX.views['teacher/me'] = function () {
    const t = D.teacher;
    return `
    <div class="page">
      <div style="background:var(--yellow);border-bottom:2px solid #000;padding:22px 16px 20px">
        <div class="row gap12">
          ${avatar(t.name.slice(0, 1), 'lg', '#1A1A1A')}
          <div class="grow" style="min-width:0">
            <div class="f18 bold">${esc(t.name)}</div>
            <div class="f12 t2 mt4 clamp2">${esc(t.title)}</div>
          </div>
        </div>
        <div class="row mt14" style="background:#fff;border:1.5px solid #000;border-radius:var(--r-md);padding:10px 0;box-shadow:2px 2px 0 #000">
          <div class="stat"><b>${esc(t.students)}</b><span>累计学生</span></div>
          <div class="stat" style="border-left:1px solid var(--line)"><b>${esc(t.rating)}</b><span>综合评分</span></div>
          <div class="stat" style="border-left:1px solid var(--line)"><b>${esc(t.years)}</b><span>从业年限</span></div>
        </div>
      </div>

      <div class="section" style="padding-top:14px">
        <div class="card" style="padding:2px 14px">
          ${meCell('users', '我的学生', "SLX.go('teacher/students')")}
          ${meCell('calendar', '我的日程', "SLX.toast('我的日程：演示版暂未开放')")}
          ${meCell('star', '学员评价', "SLX.toast('学员评价：演示版暂未开放')")}
          ${meCell('set', '设置', "SLX.toast('设置：演示版暂未开放')")}
        </div>

        <button class="btn btn-primary btn-block mt16" onclick="SLX.switchStudent()">${icon('user', 18)} 切换为学生身份</button>
        <button class="btn btn-ghost btn-block mt10" style="color:var(--red);border-color:#F0C9C6" onclick="SLX.logout()">${icon('logout', 18)} 退出登录</button>
        <div class="f11 t3" style="text-align:center;margin:14px 0 8px">闪留学老师端演示版</div>
      </div>
    </div>`;
  };
})();
