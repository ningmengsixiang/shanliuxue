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
    const p = SO_POSTS[0];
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
        ${SO_POSTS.slice(0, 2).map((x) => `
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

  /* ================= 老师端（保留；views-teacher.js 加载后可覆盖） ================= */
  SLX.switchStudent = function () { state.role = 'student'; save(); go('student/home'); };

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
          ${ava(t.name.slice(0, 1), 'lg', '#1A1A1A')}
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
        <div class="card card-strong"><div class="row">
          <div class="stat"><b>${st.today}</b><span>今日咨询</span></div>
          <div class="stat" style="border-left:1px solid var(--line)"><b>${st.week}</b><span>本周学生</span></div>
          <div class="stat" style="border-left:1px solid var(--line)"><b style="color:var(--red)">${st.unread}</b><span>未读消息</span></div>
        </div></div>
        <div class="section-head mt16"><div class="section-title">待办任务</div></div>
        <div class="card" style="padding:2px 14px">
          ${D.teacherData.tasks.map(function (task) {
            return `<div class="cell" onclick="SLX.toast('${esc(task.title)}：${esc(task.desc)}（演示）')" style="cursor:pointer">
              <span class="num-badge">${task.count}</span>
              <div class="grow" style="min-width:0"><div class="f14 semi">${esc(task.title)}</div><div class="f12 t2 ellipsis mt2">${esc(task.desc)}</div></div>
              ${icon('right', 16)}</div>`;
          }).join('')}
        </div>
        <div class="section-head mt16"><div class="section-title">我的学生</div>
          <button class="section-more" onclick="SLX.go('teacher/students')">查看全部${icon('right', 14)}</button></div>
        ${students.slice(0, 3).map(function (s) {
          return `<div class="card mb10" onclick="SLX.go('teacher/student/${s.id}')" style="cursor:pointer">
            <div class="row gap10">${ava(s.avatar, '', '#1A1A1A')}
              <div class="grow" style="min-width:0">
                <div class="row between gap8"><b class="f14 ellipsis">${esc(s.name)}</b><span class="tag ${statusCls[s.status] || ''}">${esc(s.status)}</span></div>
                <div class="f12 t2 ellipsis mt2">${esc(s.school)} · ${esc(s.target)}</div>
              </div></div>
            <div class="row gap8 mt10"><div class="progressbar grow"><i style="width:${s.progress}%"></i></div><span class="f11 t2" style="flex:none">${s.progress}%</span></div>
            <div class="f11 t3 mt6">${icon('clock', 12)} ${esc(s.next)}</div>
          </div>`;
        }).join('')}
        <button class="btn btn-ghost btn-block mt12" onclick="SLX.switchStudent()">${icon('user', 18)} 切回学生身份</button>
        <div style="height:16px"></div>
      </div>
    </div>`;
  };

  SLX.filterStudents = function (v) {
    const q = (v || '').trim().toLowerCase();
    document.querySelectorAll('[data-studentcard]').forEach(function (n) {
      const hay = (n.getAttribute('data-name') || '').toLowerCase();
      n.style.display = (!q || hay.indexOf(q) >= 0) ? '' : 'none';
    });
  };
  SLX.views['teacher/students'] = function () {
    const list = D.teacherData.students;
    const statusCls = { '进行中': 'tag-y', '待跟进': 'tag-o', '新学生': 'tag-g' };
    return `
    <div class="page">
      <div style="background:var(--yellow);border-bottom:2px solid #000;padding:14px 16px 12px">
        <div class="row between"><div style="font-size:22px;font-weight:900">我的学生</div><span class="tag tag-b">${list.length} 人</span></div>
        <div class="search mt10" style="background:#fff;border:1.5px solid #000">${icon('search', 18)}
          <input id="st-q" placeholder="按学生姓名搜索" oninput="SLX.filterStudents(this.value)"></div>
      </div>
      <div class="page-pad" style="padding-top:12px">
        ${list.map(function (s) {
          return `<div class="card mb10" data-studentcard data-name="${esc(s.name + s.school + s.target)}" onclick="SLX.go('teacher/student/${s.id}')" style="cursor:pointer">
            <div class="row gap10">${ava(s.avatar, '', '#1A1A1A')}
              <div class="grow"><div class="row between"><b class="f15">${esc(s.name)}</b><span class="tag ${statusCls[s.status] || ''}">${esc(s.status)}</span></div>
              <div class="f12 t2 mt2">${esc(s.school)} · ${esc(s.target)}</div></div></div>
            <div class="row gap8 mt10"><span class="tag tag-y">${esc(s.stage)}</span><div class="progressbar grow"><i style="width:${s.progress}%"></i></div><span class="f11 t2">${s.progress}%</span></div>
          </div>`;
        }).join('')}
      </div>
    </div>`;
  };

  const FOLLOWUPS = {
    s1: [{ time: '2026-12-20 15:30', text: '完成美英新三地联申定位沟通，确认 CS 方向，建议先补一段科研或实习。' }, { time: '2026-12-18 10:00', text: '已发送文书初稿框架、推荐信材料清单与成绩单认证指引。' }],
    s2: [{ time: '2026-12-21 11:00', text: '文书初稿已收到，需强化实习中的量化成果，周五面谈逐项修改。' }],
    s3: [{ time: '2026-12-22 16:00', text: '首次沟通完成，学生意向英国 G5 教育/传媒方向，待补充雅思成绩。' }],
    s4: [{ time: '2026-12-23 09:30', text: '申请材料已全部提交，等待面试通知；提醒准备新加坡国立面试。' }]
  };
  SLX.views['teacher/student/:id'] = function (params) {
    const s = D.teacherData.students.filter(function (x) { return x.id === params.id; })[0];
    if (!s) return `<div class="page">${nav('学生详情')}${soEmpty('未找到该学生', '', '返回学生列表', 'teacher/students')}</div>`;
    const records = FOLLOWUPS[s.id] || [{ time: '近期', text: '已建立学生档案，待补充跟进记录。' }];
    return `
    <div class="page">${nav('学生详情')}
      <div class="page-pad" style="padding-top:14px">
        <div class="card card-strong">
          <div class="row gap12">${ava(s.avatar, 'lg', '#1A1A1A')}
            <div class="grow"><b class="f17">${esc(s.name)}</b>
              <div class="f12 t2 mt4">${esc(s.school)}</div><div class="f12 t2 mt2">目标：${esc(s.target)}</div></div></div>
          <div class="divider"></div>
          <div class="row between f13"><span class="t2">当前阶段</span><b>${esc(s.stage)}</b></div>
          <div class="row between f13 mt8"><span class="t2">申请进度</span><b>${s.progress}%</b></div>
          <div class="progressbar mt8"><i style="width:${s.progress}%"></i></div>
          <div class="row between f13 mt10"><span class="t2">下次预约</span><b>${esc(s.next)}</b></div>
        </div>
        <div class="section-title f15 mt16" style="padding:0 2px">跟进记录</div>
        <div class="card mt8">${records.map(function (r, i) {
          return `<div style="display:flex;gap:10px;${i < records.length - 1 ? 'padding-bottom:12px;margin-bottom:12px;border-bottom:1px solid var(--line)' : ''}">
            <span style="width:8px;height:8px;border-radius:50%;background:var(--yellow);border:1.5px solid #000;margin-top:6px;flex:none"></span>
            <div class="grow"><div class="f11 t3">${esc(r.time)}</div><div class="f13 mt4" style="line-height:1.65">${esc(r.text)}</div></div></div>`;
        }).join('')}</div>
        <div class="row gap10 mt16">
          <button class="btn btn-ghost" style="flex:1" onclick="SLX.toast('已记录跟进（演示）')">${icon('edit', 17)} 记录跟进</button>
          <button class="btn btn-primary" style="flex:1" onclick="SLX.toast('已发起沟通（演示）')">${icon('chat', 17)} 联系学生</button>
        </div>
      </div>
    </div>`;
  };

  SLX.views['teacher/messages'] = function () {
    return `<div class="page">
      <div style="background:var(--yellow);border-bottom:2px solid #000;padding:16px">
        <div style="font-size:22px;font-weight:900">消息</div><div class="f12 t2 mt4">学生咨询与沟通记录</div>
      </div>
      <div class="page-pad" style="padding-top:14px">
        <div class="card" style="padding:4px 14px">
          ${D.chats.map(function (c) {
            return `<a class="cell" href="#/student/chat/${c.id}">${ava(c.avatar, '', c.color)}
              <div class="grow"><div class="row between"><b class="f14">${esc(c.name)}</b><span class="f11 t3">${esc(c.time)}</span></div>
              <div class="f12 t2 ellipsis mt4">${esc(c.last)}</div></div></a>`;
          }).join('')}
        </div>
      </div></div>`;
  };

  SLX.views['teacher/me'] = function () {
    const t = D.teacher;
    return `
    <div class="page">
      <div style="background:var(--yellow);border-bottom:2px solid #000;padding:22px 16px 20px">
        <div class="row gap12">${ava(t.name.slice(0, 1), 'lg', '#1A1A1A')}
          <div class="grow"><div class="f18 bold">${esc(t.name)}</div><div class="f12 t2 mt4 clamp2">${esc(t.title)}</div></div></div>
        <div class="row mt14" style="background:#fff;border:1.5px solid #000;border-radius:12px;padding:10px 0;box-shadow:2px 2px 0 #000">
          <div class="stat"><b>${esc(t.students)}</b><span>累计学生</span></div>
          <div class="stat" style="border-left:1px solid var(--line)"><b>${esc(t.rating)}</b><span>综合评分</span></div>
          <div class="stat" style="border-left:1px solid var(--line)"><b>${esc(t.years)}</b><span>从业年限</span></div>
        </div>
      </div>
      <div class="section" style="padding-top:14px">
        <div class="card" style="padding:2px 14px">
          <div class="cell" onclick="SLX.go('teacher/students')"><span class="cell-ic">${icon('users', 18)}</span><span class="grow f14">我的学生</span>${icon('right', 16)}</div>
          <div class="cell" onclick="SLX.toast('我的日程（演示）')"><span class="cell-ic">${icon('calendar', 18)}</span><span class="grow f14">我的日程</span>${icon('right', 16)}</div>
          <div class="cell" onclick="SLX.toast('学员评价（演示）')"><span class="cell-ic">${icon('star', 18)}</span><span class="grow f14">学员评价</span>${icon('right', 16)}</div>
          <div class="cell" onclick="SLX.toast('设置（演示）')"><span class="cell-ic">${icon('set', 18)}</span><span class="grow f14">设置</span>${icon('right', 16)}</div>
        </div>
        <button class="btn btn-primary btn-block mt16" onclick="SLX.switchStudent()">${icon('user', 18)} 切换为学生身份</button>
        <button class="btn btn-ghost btn-block mt10" style="color:var(--red);border-color:#F0C9C6" onclick="SLX.logout()">${icon('logout', 18)} 退出登录</button>
      </div>
    </div>`;
  };

  /* 测量 tabbar 高度并给 body 打类，供 fixed 底栏避让（仅本文件样式使用） */
  const __soRender = SLX.render;
  if (typeof __soRender === 'function') {
    SLX.render = function () {
      const ret = __soRender.apply(this, arguments);
      try {
        const key = (location.hash || '').replace(/^#\/?/, '');
        const isTab = /^(student\/(home|ai|community|translate|me)|teacher\/(home|students|messages|me))$/.test(key);
        document.body.classList.toggle('so-tab', isTab);
        requestAnimationFrame(() => {
          const tb = document.querySelector('.tabbar');
          if (tb) document.documentElement.style.setProperty('--so-tab-h', tb.offsetHeight + 'px');
        });
      } catch (e) {}
      return ret;
    };
  }
})();
