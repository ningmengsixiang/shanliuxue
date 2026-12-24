/* 闪留学 H5 · 社交视图 v2（按设计稿 1:1 还原）
 * 圈子 / 搜索 / 城市 / 话题 / 发帖 / 帖子详情 / 消息 / 咨询记录 /
 * 我的 / 收藏 / 选校 / 订单 / AI小闪 / 翻译；老师端路由保留（views-teacher.js 后加载覆盖）。
 */
(function () {
  const D = window.SLX_DATA;
  const { icon, iconFill, esc, nav, go, back, toast, state, save, img } = SLX;
  SLX.tmp = SLX.tmp || {};

  /* ================= 工具 ================= */
  function nowHM() {
    const d = new Date();
    return ('0' + d.getHours()).slice(-2) + ':' + ('0' + d.getMinutes()).slice(-2);
  }
  function ava(name, cls, bg, src) {
    if (src) return '<img class="so-ava ' + (cls || '') + '" src="' + img(src) + '" alt="">';
    const dark = bg === '#1A1A1A' || bg === '#000000' || bg === '#0C2340' || bg === '#002147';
    return '<span class="so-ava ' + (cls || '') + '"' +
      (bg ? ' style="background:' + bg + ';color:' + (dark ? '#fff' : '#000') + '"' : '') +
      '>' + esc(String(name == null ? '?' : name).slice(0, 1)) + '</span>';
  }
  function soEmpty(title, desc, btnText, btnPath, asset) {
    return '<div class="so-empty">' +
      (asset ? '<img src="' + img(asset) + '" alt="">' : '') +
      '<b>' + esc(title) + '</b>' +
      (desc ? '<p>' + esc(desc) + '</p>' : '') +
      (btnText ? '<button class="so-btn-y" onclick="SLX.go(\'' + btnPath + '\')">' + esc(btnText) + '</button>' : '') +
      '</div>';
  }
  // 左对齐标题导航（消息/城市/咨询等设计稿为左标题）
  function soHead(title, opts) {
    opts = opts || {};
    return '<div class="so-head' + (opts.left ? ' left' : '') + (opts.dark ? ' so-head-dark' : '') + '">' +
      '<button class="so-back" onclick="SLX.back()" aria-label="返回">' + icon('back', 24) + '</button>' +
      '<div class="so-head-t">' + esc(title) + '</div>' +
      (opts.right ? '<div class="so-head-r">' + opts.right + '</div>' : '<div class="so-head-r"></div>') +
      '</div>';
  }
  function soIcon(name, size, sw) {
    const P = {
      scan: '<path d="M4 8V5a1 1 0 0 1 1-1h3M16 4h3a1 1 0 0 1 1 1v3M20 16v3a1 1 0 0 1-1 1h-3M8 20H5a1 1 0 0 1-1-1v-3"/><path d="M4 12h16"/>',
      headset: '<path d="M4 13v-1a8 8 0 0 1 16 0v1"/><rect x="3" y="13" width="4" height="6" rx="2"/><rect x="17" y="13" width="4" height="6" rx="2"/><path d="M20 18v1a3 3 0 0 1-3 3h-3"/>',
      service: '<circle cx="8" cy="8" r="3"/><path d="M3 20c0-3 2.2-5 5-5s5 2 5 5"/><path d="M16 6a3 3 0 0 1 0 6M21 20c0-2.4-1.4-4-3.5-4.6"/>',
      pie: '<path d="M12 3a9 9 0 1 0 9 9h-9z"/><path d="M14 3.5A9 9 0 0 1 20.5 10H14z"/>',
      pen: '<path d="M4 20h4L19 9l-4-4L4 16z"/><path d="M13.5 6.5l4 4"/>',
      sync: '<path d="M20 11a8 8 0 0 0-14-5.3L4 8"/><path d="M4 4v4h4"/><path d="M4 13a8 8 0 0 0 14 5.3L20 16"/><path d="M20 20v-4h-4"/>',
      idcard: '<rect x="3" y="5" width="18" height="14" rx="2"/><circle cx="8.5" cy="11" r="2"/><path d="M13 10h5M13 13.5h5M6 16.5c.5-1.4 1.5-2 2.5-2s2 .6 2.5 2"/>',
      camera: '<path d="M4 8h3l1.5-2.5h7L17 8h3a1 1 0 0 1 1 1v9a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V9a1 1 0 0 1 1-1z"/><circle cx="12" cy="13" r="3.2"/>',
      at: '<circle cx="12" cy="12" r="4"/><path d="M16 8v5a2.5 2.5 0 0 0 5 0V12a9 9 0 1 1-3.5-7.1"/>',
      smile: '<circle cx="12" cy="12" r="9"/><path d="M8.5 14a4.5 4.5 0 0 0 7 0"/><path d="M9 9.5h.01M15 9.5h.01"/>',
      image: '<rect x="3" y="4" width="18" height="16" rx="2"/><circle cx="8.5" cy="9.5" r="1.5"/><path d="m4 18 5-5 4 4 3-3 4 4"/>',
      copy: '<rect x="8" y="8" width="12" height="12" rx="2"/><path d="M16 8V6a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v8a2 2 0 0 0 2 2h2"/>',
      speaker: '<path d="M4 9v6h4l5 4V5L8 9z"/><path d="M16 9a4 4 0 0 1 0 6M18.5 6.5a8 8 0 0 1 0 11"/>',
      dots: '<circle cx="5" cy="12" r="1.6"/><circle cx="12" cy="12" r="1.6"/><circle cx="19" cy="12" r="1.6"/>',
      location: '<path d="M12 21s7-6.2 7-11a7 7 0 1 0-14 0c0 4.8 7 11 7 11z"/><circle cx="12" cy="10" r="2.5"/>',
      starfill: '<path d="m12 3 2.8 5.8 6.2.9-4.5 4.4 1 6.3L12 17.6 6.5 20.4l1-6.3L3 9.7l6.2-.9z"/>',
      share: '<circle cx="18" cy="5" r="3"/><circle cx="6" cy="12" r="3"/><circle cx="18" cy="19" r="3"/><path d="m8.6 13.5 6.8 4M15.4 6.5l-6.8 4"/>',
      pluscircle: '<circle cx="12" cy="12" r="9"/><path d="M12 8v8M8 12h8"/>',
      trash: '<path d="M4 7h16M9 7V5a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2m-10 0 1 13a1 1 0 0 0 1 1h8a1 1 0 0 0 1-1l1-13M10 11v6M14 11v6"/>',
      arrow: '<path d="M4 12h15M13 6l6 6-6 6"/>',
      swap: '<path d="M17 3l4 4-4 4"/><path d="M21 7H7"/><path d="M7 21l-4-4 4-4"/><path d="M3 17h14"/>'
    };
    if (P[name]) {
      return '<svg class="so-ic" width="' + (size || 22) + '" height="' + (size || 22) + '" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="' + (sw || 1.8) + '" stroke-linecap="round" stroke-linejoin="round">' + P[name] + '</svg>';
    }
    return icon(name, size || 22);
  }

  /* ================= 圈子 mock（设计稿文案/图） ================= */
  const SO_AUTHOR = '张小花';
  const SO_COVER = 'so-post-cover';
  const SO_ZXH = 'so-zxh-avatar';
  const SO_POSTS = [
    { id: 'so1', author: SO_AUTHOR, avatarImg: SO_ZXH, time: '01-18', title: '你是否向往着去国外拓宽自己的视野呢？', cover: SO_COVER, likes: 1540, comments: 11, stars: 5,
      body: '🌟你是否向往着去国外感受不一样的教育氛围，拓宽自己的视野呢？现在就有超棒的留学项目向你招手哦。\n🎈我们合作的海外院校遍布全球🌍，无论是浪漫文艺的欧洲，还是充满活力的北美，都有适合你的选择。',
      tags: ['留学', '英国', '美国', '范德堡大学'], location: '山东', date: '01-18' },
    { id: 'so2', author: SO_AUTHOR, avatarImg: SO_ZXH, time: '01-18', title: '你是否向往着去国外拓宽自己的视野呢？', cover: SO_COVER, likes: 1540, comments: 11, stars: 5,
      body: '🌟你是否向往着去国外感受不一样的教育氛围，拓宽自己的视野呢？现在就有超棒的留学项目向你招手哦。',
      tags: ['留学', '英国', '美国'], location: '山东', date: '01-18' },
    { id: 'so3', author: SO_AUTHOR, avatarImg: SO_ZXH, time: '01-18', title: '你是否向往着去国外拓宽自己的视野呢？', cover: SO_COVER, likes: 1540, comments: 11, stars: 5,
      body: '我们合作的海外院校遍布全球，无论是浪漫文艺的欧洲，还是充满活力的北美，都有适合你的选择。',
      tags: ['留学', '范德堡大学'], location: '山东', date: '01-18' },
    { id: 'so4', author: SO_AUTHOR, avatarImg: SO_ZXH, time: '01-18', title: '你是否向往着去国外拓宽自己的视野呢？', cover: SO_COVER, likes: 1540, comments: 11, stars: 5,
      body: '申请季的每一步都值得认真对待，欢迎在评论区交流你的背景与目标。',
      tags: ['留学', '美国'], location: '山东', date: '01-18' }
  ];
  const SO_COMMENTS = {
    so1: [
      { author: '张晓华', avatar: '张', color: '#C9D6E8', time: '01-18 山东', text: '同学你好，每年预算10w，那目前是只能排除澳大利亚和新加坡，我所了解西班牙是接受中国全日制大专院校学生直接申请西班牙的硕士，西班牙硕士一年制为主，注册费2000到7000欧元不等，可以考虑加泰罗尼亚大区的学校，费用相对低些。一年制官硕回国认证学历，是一个不错的选择。', likes: 280 },
      { author: '学历提升刘老师', avatar: '刘', color: '#D8E8D0', time: '01-18 山东', text: '一年制官硕回国认证学历，是一个不错的选择。', likes: 12 },
      { author: '学历提升刘老师', avatar: '刘', color: '#D8E8D0', time: '01-18 山东', text: '一年制官硕回国认证学历，是一个不错的选择。', likes: 12 },
      { author: '学历提升刘老师', avatar: '刘', color: '#D8E8D0', time: '01-18 山东', text: '一年制官硕回国认证学历，是一个不错的选择。', likes: 12 }
    ]
  };
  const SO_TOPICS = [
    { name: '我有一个留学梦', views: '2256', dynamics: '7241', intro: '想要了解更多留学事项快来加入我们讨论吧。我是最长简介我是最长简介我是最长简介…', cover: 'so-topic-bg' }
  ];

  function allFeed() {
    const extra = (state.postsExtra || []).map((p) => Object.assign({ cover: SO_COVER, tags: [], location: '', date: p.time || '' }, p));
    const seed = D.posts.map((p) => Object.assign({ cover: SO_COVER, tags: p.tag ? [p.tag] : [], location: '', date: p.time || '' }, p));
    return SO_POSTS.concat(seed).concat(extra);
  }
  function postLikes(p) { return (p.likes || 0) + (state.liked[p.id] ? 1 : 0); }
  function addedComments(pid) { return (SLX.tmp.comments && SLX.tmp.comments[pid]) || []; }
  function commentCount(p) { return (p.comments || 0) + addedComments(p.id).length; }
  function isStar(pid) { return !!(SLX.tmp.stars && SLX.tmp.stars[pid]); }

  SLX.toggleLike = function (id) { SLX.like(id); SLX.render(); };
  SLX.toggleStar = function (id) {
    SLX.tmp.stars = SLX.tmp.stars || {};
    SLX.tmp.stars[id] = !SLX.tmp.stars[id];
    toast(SLX.tmp.stars[id] ? '已收藏该动态' : '已取消收藏');
    SLX.render();
  };
  SLX.toggleFollow = function (name) {
    SLX.tmp.follows = SLX.tmp.follows || {};
    SLX.tmp.follows[name] = !SLX.tmp.follows[name];
    toast(SLX.tmp.follows[name] ? '已关注 ' + name : '已取消关注');
    SLX.render();
  };

  /* ================= 圈子列表 ================= */
  SLX.tmp.soTab = SLX.tmp.soTab || '发现';
  SLX.setSoTab = function (t) { SLX.tmp.soTab = t; SLX.render(); };

  SLX.views['student/community'] = function () {
    const tab = SLX.tmp.soTab;
    const list = allFeed();
    const tabs = ['商城', '关注', '发现', '济宁'];
    return `
    <div class="so-page so-comm">
      <div class="so-comm-top">
        <button class="so-iconbtn" onclick="SLX.go('student/search')" aria-label="搜索">${soIcon('search', 24, 2)}</button>
        <div class="so-comm-tabs">
          ${tabs.map((t) => `
            <button class="so-ctab ${tab === t ? 'on' : ''}" onclick="SLX.setSoTab('${t}')">${t}
              ${tab === t ? '<i></i>' : ''}
            </button>`).join('')}
        </div>
        <button class="so-add-circle" onclick="SLX.go('student/post-new')" aria-label="发布">${soIcon('pluscircle', 28, 2)}</button>
      </div>
      ${tab === '发现' ? `
      <div class="so-waterfall">
        ${list.map((p) => {
          const liked = !!state.liked[p.id];
          return `
          <article class="so-card" onclick="SLX.go('student/post/${p.id}')">
            <div class="so-card-img"><img src="${img(p.cover || SO_COVER)}" alt=""></div>
            <div class="so-card-bd">
              <h3>${esc(p.title)}</h3>
              <div class="so-card-meta">
                ${ava(p.author, 'xs', p.avatarColor || '#C9D6E8', p.avatarImg)}
                <span class="so-card-name">${esc(p.author)}</span>
                <button class="so-like ${liked ? 'on' : ''}" onclick="event.stopPropagation();SLX.toggleLike('${p.id}')">
                  ${liked ? iconFill('heart', 16) : icon('heart', 16)}<b>${postLikes(p)}</b>
                </button>
              </div>
            </div>
          </article>`;
        }).join('')}
      </div>` : tab === '关注' ? `
        ${soEmpty('还没有关注的动态', '关注感兴趣的留学达人，新动态会第一时间出现在这里', '去发现', 'student/community', 'so-empty-msg')}
      ` : tab === '商城' ? `
        ${soEmpty('商城正在上新', '留学服务、课程与好物即将上线，敬请期待', '去逛逛', 'student/orders', 'so-empty-order')}
      ` : `
        ${soEmpty('选择你的城市', '切换城市后查看本地留学活动与同城圈子', '选择城市', 'student/city', 'so-empty-msg')}
      `}
      <div class="so-bottom-space"></div>
    </div>`;
  };

  /* ================= 搜索页 ================= */
  SLX.tmp.soQ = SLX.tmp.soQ || '';
  SLX.soSearch = function () {
    const el = document.getElementById('so-search-input');
    SLX.tmp.soQ = (el && el.value || '').trim();
    SLX.render();
  };
  SLX.soSearchHot = function (q) { SLX.tmp.soQ = q; SLX.render(); };
  SLX.views['student/search'] = function () {
    const q = (SLX.tmp.soQ || '').trim().toLowerCase();
    const history = ['留学', '美国留学', '英语很差可以留学吗'];
    const hot = ['留学故事', '留学政策一目了然', '留学新规', '闪留学更新社区规范啦', '学校推荐', '留学费用低', '留学国家怎么选', '留学新规'];
    const ranks = ['蜩与学鸠笑之曰：“我决起而飞，抢榆枋…', '忽闻水上琵琶声，主人忘归客不发。寻声…', '小知不及大知，小年不及大年。奚以知其…', '蜩与学鸠笑之曰：“我决起而飞，抢榆枋…', '观夫明堂之宏壮也，则突兀瞳曚，乍明乍…'];
    let results = [];
    if (q) {
      results = allFeed().filter((p) => (p.title + p.text + p.author + (p.tags || []).join('')).toLowerCase().indexOf(q) >= 0);
    }
    return `
    <div class="so-page so-search">
      <div class="so-search-bar">
        <button class="so-back" onclick="SLX.back()">${icon('back', 24)}</button>
        <div class="so-search-input">${icon('search', 18)}<input id="so-search-input" placeholder="请输入您要搜索的内容" value="${esc(SLX.tmp.soQ)}" onkeydown="if(event.key==='Enter')SLX.soSearch()"></div>
        <button class="so-search-go" onclick="SLX.soSearch()">搜索</button>
      </div>
      ${q ? `
        <div class="so-sec">
          <div class="so-sec-h"><b>搜索结果</b><span class="so-sec-r">${results.length} 条</span></div>
          ${results.length ? results.map((p) => `
            <div class="so-result" onclick="SLX.go('student/post/${p.id}')">
              <img src="${img(p.cover || SO_COVER)}" alt="">
              <div><h4>${esc(p.title)}</h4><p>${esc((p.text || '').slice(0, 60))}</p><span>${esc(p.author)} · ${postLikes(p)} 赞</span></div>
            </div>`).join('') : soEmpty('没有找到相关内容', '换个关键词试试吧')}
        </div>` : `
        <div class="so-sec">
          <div class="so-sec-h"><b>搜索历史</b><button class="so-trash" onclick="SLX.toast('已清空搜索历史（演示）')">${soIcon('copy', 18)}</button></div>
          <div class="so-chips">${history.map((h) => `<button class="so-chip" onclick="SLX.soSearchHot('${esc(h)}')">${esc(h)}</button>`).join('')}</div>
        </div>
        <div class="so-sec">
          <div class="so-sec-h"><b>热门搜索</b></div>
          <div class="so-chips">${hot.map((h) => `<button class="so-chip" onclick="SLX.soSearchHot('${esc(h)}')">${esc(h)}</button>`).join('')}</div>
        </div>
        <div class="so-sec">
          <div class="so-sec-h"><b>${soIcon('fire', 20)} 闪留学热点</b></div>
          <div class="so-ranklist">
            ${ranks.concat(ranks.slice(0, 6)).slice(0, 11).map((t, i) => `
              <div class="so-rank-row" onclick="SLX.toast('热点详情（演示）')">
                <span class="${i < 3 ? 'top' : ''}">${i + 1}</span>
                <p class="ellipsis">${esc(t)}</p>
                <em>467.7万</em>
              </div>`).join('')}
          </div>
        </div>`}
      <div class="so-bottom-space"></div>
    </div>`;
  };

  /* ================= 城市选择 ================= */
  SLX.tmp.soCity = SLX.tmp.soCity || '济宁';
  SLX.pickCity = function (c) { SLX.tmp.soCity = c; toast('已切换到 ' + c); SLX.back(); };
  SLX.views['student/city'] = function () {
    const hot = ['北京', '上海', '广州', '深圳', '重庆', '杭州', '成都'];
    const letters = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('');
    const data = {
      A: ['阿克苏', '安庆', '安阳', '阿勒泰', '安康', '鞍山'],
      B: ['保定', '包头', '蚌埠'],
      C: ['成都', '重庆', '长沙'],
      D: ['大连', '东莞'],
      F: ['佛山', '福州'],
      G: ['广州', '贵阳'],
      H: ['杭州', '合肥', '呼和浩特'],
      J: ['济南', '济宁', '金华'],
      N: ['南京', '宁波', '南昌'],
      Q: ['青岛', '泉州'],
      S: ['上海', '深圳', '苏州', '沈阳'],
      W: ['武汉', '无锡', '温州'],
      X: ['西安', '厦门', '徐州'],
      Z: ['郑州', '珠海', '淄博']
    };
    return `
    <div class="so-page">
      ${soHead('选择城市', { left: true })}
      <div class="so-city-search">${icon('search', 18)}<input placeholder="请输入城市名或首字母"></div>
      <div class="so-city-block">
        <div class="so-city-label">当前定位城市</div>
        <button class="so-city-cur" onclick="SLX.pickCity('济宁')">${soIcon('location', 18)} 济宁</button>
      </div>
      <div class="so-city-block">
        <div class="so-city-label">热门城市</div>
        <div class="so-chips">${hot.map((c) => `<button class="so-chip so-chip-lg" onclick="SLX.pickCity('${c}')">${c}</button>`).join('')}</div>
      </div>
      <div class="so-city-body">
        <div class="so-index">${letters.map((l) => `<a>${l}</a>`).join('')}</div>
        ${Object.keys(data).map((l) => `
          <div class="so-city-group">
            <div class="so-city-letter">${l}</div>
            ${data[l].map((c) => `<div class="so-city-item" onclick="SLX.pickCity('${c}')">${c}</div>`).join('')}
          </div>`).join('')}
      </div>
    </div>`;
  };

  /* ================= 话题页 ================= */
  SLX.tmp.topicTab = SLX.tmp.topicTab || '综合';
  SLX.setTopicTab = function (t) { SLX.tmp.topicTab = t; SLX.render(); };
  SLX.views['student/topic'] = function () {
    const t = SO_TOPICS[0];
    const p = SO_POSTS[0];
    return `
    <div class="so-topic">
      <div class="so-topic-hero">
        <img src="${img(t.cover)}" alt="${esc(t.name)}">
        <button class="so-hot so-hot-back" onclick="SLX.back()" aria-label="返回"></button>
        <button class="so-hot so-hot-star" onclick="SLX.toggleStar('topic')" aria-label="收藏"></button>
        <button class="so-hot so-hot-search" onclick="SLX.go('student/search')" aria-label="搜索"></button>
        <button class="so-hot so-hot-share" onclick="SLX.toast('分享链接已复制（演示）')" aria-label="分享"></button>
        <button class="so-hot so-hot-follow" onclick="SLX.toggleFollow('${t.name}')" aria-label="关注"></button>
      </div>
      <div class="so-topic-tabs">
        ${['综合', '最新', '最热'].map((x) => `<button class="${SLX.tmp.topicTab === x ? 'on' : ''}" onclick="SLX.setTopicTab('${x}')">${x}</button>`).join('')}
      </div>
      <div class="so-topic-list">
        <article class="so-topic-card" onclick="SLX.go('student/post/${p.id}')">
          <div class="so-card-head">${ava(p.author, 'sm', null, p.avatarImg)}<b>${esc(p.author)}</b>${soIcon('dots', 20)}</div>
          <h3>${esc(p.title)}</h3>
          <p class="so-topic-text">学制：西班牙硕士以一年制为主，相比其他国家可能时间较短，能让学生更快完成学业。注册费范围：注册费在 2000 到 7000 <a class="so-hash">#留学政策一目了然</a> <a class="so-hash">#留学政策一目了然</a></p>
          <div class="so-topic-imgs">
            ${[0, 1, 2].map(() => `<img src="${img(SO_COVER)}" alt="">`).join('')}
          </div>
          <div class="so-topic-meta">
            <span>01-18</span>
            <span class="so-meta-ic">${icon('heart', 18)} 280</span>
            <span class="so-meta-ic">${icon('chat', 18)} 11</span>
            <span class="so-meta-ic">${icon('star', 18)} 5</span>
          </div>
        </article>
      </div>
      <div class="so-fixed-bottom"><button class="so-btn-y block" onclick="SLX.go('student/post-new')">+立即参与</button></div>
    </div>`;
  };

  /* ================= 帖子详情 ================= */
  SLX.sendComment = function (pid) {
    const el = document.getElementById('comment-input');
    const text = (el && el.value || '').trim();
    if (!text) { toast('请输入评论内容'); return; }
    if (!SLX.tmp.comments) SLX.tmp.comments = {};
    if (!SLX.tmp.comments[pid]) SLX.tmp.comments[pid] = [];
    SLX.tmp.comments[pid].push({ author: D.me.name, avatar: D.me.avatar, time: '刚刚', text: text, likes: 0 });
    if (el) el.value = '';
    toast('评论成功');
    SLX.render();
    setTimeout(function () { window.scrollTo(0, document.body.scrollHeight); }, 30);
  };
  SLX.focusComment = function () { const el = document.getElementById('comment-input'); if (el) el.focus(); };

  SLX.views['student/post/:id'] = function (params) {
    const id = params.id;
    const p = allFeed().filter((x) => x.id === id)[0];
    if (!p) {
      return `<div class="so-page">${soHead('帖子详情')}${soEmpty('帖子不存在或已删除', '', '返回圈子', 'student/community')}</div>`;
    }
    const liked = !!state.liked[p.id];
    const followed = SLX.tmp.follows && SLX.tmp.follows[p.author];
    const seed = SO_COMMENTS[p.id] || SO_COMMENTS.so1 || [];
    const comments = seed.concat(addedComments(id));
    const tags = p.tags && p.tags.length ? p.tags : ['留学', '英国', '美国'];
    return `
    <div class="so-post-detail">
      <div class="so-pd-nav">
        <button class="so-back" onclick="SLX.back()">${icon('back', 24)}</button>
        ${ava(p.author, 'sm', null, p.avatarImg)}
        <b class="so-pd-name">${esc(p.author)}</b>
        <button class="so-follow ${followed ? 'done' : ''}" onclick="SLX.toggleFollow('${esc(p.author)}')">${followed ? '已关注' : '关注'}</button>
        <button class="so-pd-share" onclick="SLX.toast('分享链接已复制（演示）')">${soIcon('share', 24)}</button>
      </div>
      <div class="so-pd-cover"><img src="${img(p.cover || SO_COVER)}" alt=""></div>
      <div class="so-pd-dots"><i class="on"></i><i></i><i></i><i></i></div>
      <div class="so-pd-bd">
        <h1>${esc(p.title)}</h1>
        <div class="so-pd-body">
          ${esc(p.body || ('你是否向往着去国外感受不一样的教育氛围，拓宽自己的视野呢？' + p.title)).replace(/\n/g, '<br>')}
          ${tags.map((t) => `<a class="so-hash" onclick="SLX.go('student/topic')">#${esc(t)}</a>`).join(' ')}
        </div>
        <div class="so-pd-date">发布于${esc(p.date || '01-18')} ${esc(p.location || '山东')}</div>
      </div>

      <div class="so-pd-comments">
        <div class="so-pd-cm-title">共${commentCount(p)}条评论</div>
        <div class="so-pd-composer">
          ${ava(D.me.name, 'sm')}
          <div class="so-pd-composer-pill" onclick="SLX.focusComment()">
            ${soIcon('pen', 18)}<span>说点什么…</span>
            <span class="so-pd-cm-acts">${soIcon('at', 20)}${soIcon('smile', 20)}${soIcon('image', 20)}</span>
          </div>
        </div>
        ${comments.map((c) => `
          <div class="so-cm">
            ${ava(c.author, 'sm', c.color || '#D8E0EA', c.avatarImg)}
            <div class="so-cm-bd">
              <div class="so-cm-name">${esc(c.author)}</div>
              <div class="so-cm-text">${esc(c.text)}</div>
              <div class="so-cm-meta">${esc(c.time || '01-18 山东')} <span>回复</span></div>
            </div>
            <button class="so-cm-like ${c.liked ? 'on' : ''}" onclick="SLX.toast('点赞成功（演示）')">
              ${c.liked ? iconFill('heart', 18) : icon('heart', 18)}<b>${c.likes || 0}</b>
            </button>
          </div>`).join('')}
      </div>

      <div class="so-pd-bar">
        <div class="so-pd-input">${soIcon('pen', 18)}<input id="comment-input" placeholder="说点什么…" onkeydown="if(event.key==='Enter')SLX.sendComment('${p.id}')"></div>
        <button class="so-pd-act ${liked ? 'on' : ''}" onclick="SLX.toggleLike('${p.id}')">${liked ? iconFill('heart', 22) : icon('heart', 22)}<b>${postLikes(p)}</b></button>
        <button class="so-pd-act">${icon('chat', 22)}<b>${commentCount(p)}</b></button>
        <button class="so-pd-act ${isStar(p.id) ? 'on' : ''}" onclick="SLX.toggleStar('${p.id}')">${isStar(p.id) ? iconFill('star', 22) : icon('star', 22)}<b>${p.stars || 5}</b></button>
      </div>
    </div>`;
  };

  /* ================= 发帖 ================= */
  SLX.tmp.newTag = SLX.tmp.newTag || '留学新规';
  SLX.tmp.newTitle = SLX.tmp.newTitle || '';
  SLX.tmp.newText = SLX.tmp.newText || '';
  SLX.tmp.newImg = SLX.tmp.newImg || SO_COVER;
  SLX.setNewTag = function (t) { SLX.tmp.newTag = t; SLX.render(); };
  SLX.onNewTitle = function (v) { SLX.tmp.newTitle = v; };
  SLX.onNewText = function (v) { SLX.tmp.newText = v; };
  SLX.removeNewImg = function () { SLX.tmp.newImg = ''; SLX.render(); };
  SLX.publishPost = function () {
    const title = (SLX.tmp.newTitle || '').trim();
    const text = (SLX.tmp.newText || '').trim();
    if (!title) { toast('请填写帖子标题'); const el = document.getElementById('pn-title'); if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); el.focus(); } return; }
    if (!text) { toast('请填写帖子正文'); const el = document.getElementById('pn-text'); if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); el.focus(); } return; }
    const p = {
      id: 'pe' + Date.now(), author: D.me.name, avatar: D.me.avatar, time: '刚刚',
      tag: SLX.tmp.newTag, title: title, text: text, likes: 0, comments: 0,
      cover: SLX.tmp.newImg || SO_COVER, tags: [SLX.tmp.newTag], location: '济宁', date: '刚刚'
    };
    state.postsExtra = state.postsExtra || [];
    state.postsExtra.unshift(p);
    save();
    SLX.tmp.newTitle = ''; SLX.tmp.newText = ''; SLX.tmp.newTag = '留学新规'; SLX.tmp.newImg = SO_COVER;
    toast('发布成功');
    go('student/community');
  };

  SLX.views['student/post-new'] = function () {
    const tags = ['留学新规', '留学政策一目了然', '留学学校推荐', '费用最低', '留学准备', '相关专业', '兴趣爱好', '八卦吐槽'];
    const places = ['任城区人民政府', '任城湿地公园', '龙贵购物广场', '永旺佳世客'];
    return `
    <div class="so-page so-publish">
      ${soHead('发布动态')}
      <div class="so-pub-imgs">
        ${SLX.tmp.newImg ? `
        <div class="so-pub-thumb">
          <img src="${img(SLX.tmp.newImg)}" alt="">
          <button class="so-pub-x" onclick="SLX.removeNewImg()">${icon('close', 14)}</button>
        </div>` : ''}
        <button class="so-pub-add" onclick="SLX.toast('选择图片（演示）')">${icon('plus', 28)}</button>
      </div>
      <input id="pn-title" class="so-pub-title" maxlength="40" placeholder="用你的标题吸引更多人关注吧～" value="${esc(SLX.tmp.newTitle)}" oninput="SLX.onNewTitle(this.value)">
      <textarea id="pn-text" class="so-pub-text" rows="8" maxlength="2000" placeholder="发布动态，一起分享留学相关的事情吧！&#10;留学准备&#10;相关专业&#10;兴趣爱好&#10;八卦吐槽&#10;…" oninput="SLX.onNewText(this.value)">${esc(SLX.tmp.newText)}</textarea>

      <div class="so-pub-tags">
        ${tags.slice(0, 4).map((t) => `<button class="so-hash-chip" onclick="SLX.setNewTag('${t}')">#${t}</button>`).join('')}
      </div>
      <div class="so-pub-tools">
        <button class="so-tool" onclick="SLX.setNewTag('留学话题')">${soIcon('at', 20)} 话题</button>
        <button class="so-tool" onclick="SLX.toast('选择用户（演示）')">${soIcon('at', 20)} @用户</button>
        <button class="so-tool" onclick="SLX.toast('长文编辑（演示）')">${soIcon('doc', 20)} 长文</button>
      </div>
      <div class="so-pub-loc">
        <div class="so-pub-loc-h"><span>${soIcon('location', 20)} 标记地点</span>${icon('right', 18)}</div>
        <div class="so-chips">${places.map((p) => `<button class="so-chip" onclick="SLX.toast('已选择：${p}')">${p}</button>`).join('')}</div>
      </div>
      <div class="so-pub-bar">
        <button class="so-draft" onclick="SLX.toast('已存为草稿（演示）')">${soIcon('doc', 24)}<span>存草稿</span></button>
        <button class="so-draft" onclick="SLX.toast('草稿箱（演示）')">${soIcon('book', 24)}<span>草稿箱</span></button>
        <button class="so-btn-y so-pub-submit" onclick="SLX.publishPost()">发布动态</button>
      </div>
    </div>`;
  };

  /* 共享给 views-social-me.js（我的/消息/AI/翻译） */
  SLX.so = { SO_POSTS: SO_POSTS, SO_COMMENTS: SO_COMMENTS, SO_TOPICS: SO_TOPICS, allFeed: allFeed, postLikes: postLikes, commentCount: commentCount, isStar: isStar, nowHM: nowHM, ava: ava, soEmpty: soEmpty, soHead: soHead, soIcon: soIcon };
})();
