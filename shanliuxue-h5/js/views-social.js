/* 闪留学 H5 · 社交视图 v3（圈子 / 搜索 / 城市 / 话题 / 发帖 / 帖子详情）
 * 按设计稿 750×1624 / 375 基准 1:1 还原；全部交互持久化到 SLX.state。
 * 共享导出 SLX.so 保留给 views-social-me.js（我的/消息/AI/翻译）。
 */
(function () {
  const D = window.SLX_DATA;
  const { icon, iconFill, esc, nav, go, back, toast, toastOk, toastErr, confirm, sheet, modal, closeModal, copy, emptyHTML, delay, state, save, img } = SLX;
  SLX.tmp = SLX.tmp || {};

  /* ================= 持久化状态键（模块 B） ================= */
  (function ensureState() {
    const seed = {
      stars: {}, follows: {}, topicJoined: {}, topicFav: [], commentLiked: {},
      searchHistory: ['留学', '美国留学', '英语很差可以留学吗'],
      draftPost: null, drafts: [], city: '济宁', postComments: {},
      liked: {}
    };
    Object.keys(seed).forEach((k) => { if (state[k] === undefined || state[k] === null) state[k] = seed[k]; });
  })();

  /* ================= 工具 ================= */
  function nowHM() {
    const d = new Date();
    return ('0' + d.getHours()).slice(-2) + ':' + ('0' + d.getMinutes()).slice(-2);
  }
  function nowMD() {
    const d = new Date();
    return ('0' + (d.getMonth() + 1)).slice(-2) + '-' + ('0' + d.getDate()).slice(-2);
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
      swap: '<path d="M17 3l4 4-4 4"/><path d="M21 7H7"/><path d="M7 21l-4-4 4-4"/><path d="M3 17h14"/>',
      doccheck: '<path d="M6 3h9l4 4v14H6z"/><path d="M15 3v4h4"/><path d="m9 13 2 2 4-4"/>',
      box: '<path d="m3 7 9-4 9 4v10l-9 4-9-4z"/><path d="M3 7l9 4 9-4M12 11v10"/>'
    };
    if (P[name]) {
      return '<svg class="so-ic" width="' + (size || 22) + '" height="' + (size || 22) + '" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="' + (sw || 1.8) + '" stroke-linecap="round" stroke-linejoin="round">' + P[name] + '</svg>';
    }
    return icon(name, size || 22);
  }

  /* ================= 圈子 mock 数据 ================= */
  const SO_AUTHOR = '张小花';
  const SO_COVER = 'so-post-cover';
  const SO_ZXH = 'so-zxh-avatar';
  // ex-offer-grad2 与 ex-offer-grad1 是同一张图，已从图集池移除；补充 ex-campus-clean / tc-feed-photo
  const SO_GALLERY = ['ex-photo-glass', 'ex-photo-red', 'ex-campus-clean', 'ex-offer-grad1', 'so-post-cover', 'tc-feed-photo'];

  const SO_POSTS = [
    { id: 'so1', author: SO_AUTHOR, avatarImg: SO_ZXH, time: '01-18', title: '你是否向往着去国外拓宽自己的视野呢？', cover: 'cover-post-1', likes: 1540, comments: 11, stars: 5, city: '济宁',
      body: '🌟你是否向往着去国外感受不一样的教育氛围，拓宽自己的视野呢？现在就有超棒的留学项目向你招手哦。\n🎈我们合作的海外院校遍布全球🌍，无论是浪漫文艺的欧洲，还是充满活力的北美，都有适合你的选择。',
      tags: ['留学', '英国', '美国', '范德堡大学'], location: '山东', date: '01-18', topic: 't1', order: 101 },
    { id: 'so2', author: '留学规划师 Amy', avatarColor: '#D8E8D0', time: '01-17', title: '双非均分 82 能冲英国哪些学校？选校梯度这样拉', cover: 'cover-post-2', likes: 326, comments: 47, stars: 18, city: '济南',
      body: '很多双非同学问我 82 分能不能冲英国 G5，先给结论：可以，但要把冲刺、稳妥、保底三档拉开。\n文书里重点解释专业课成绩、排名趋势和相关实习科研，比单纯堆均分更有说服力；雅思尽量在递交前考出，避免后来补语言班。',
      tags: ['英国G5', '留学准备', '选校梯度'], location: '山东济南', date: '01-17', topic: 't1', order: 100,
      imgs: ['ex-photo-glass', 'ex-photo-red'] },
    { id: 'so3', author: '伦敦在读的老王', avatarColor: '#E6D5F0', time: '01-17', title: '非伦敦地区一年花多少？我的房租、吃饭与交通账单', cover: 'cover-post-3', likes: 548, comments: 83, stars: 64, city: '青岛',
      body: '在伦敦读了一年，房租确实是最大头，单间每周 350-450 镑很常见；如果去曼城、利兹、诺丁汉这类非伦敦城市，同样条件能便宜 30% 左右。\n吃饭自己做每月 200 镑上下，交通有学生折扣，整体一年生活费比伦敦少 8-10 万人民币，选校时建议把城市成本一起算进去。',
      tags: ['留学费用低', '英国留学', '生活成本'], location: '山东青岛', date: '01-17', topic: 't1', order: 99,
      imgs: ['ex-offer-grad1', 'ex-photo-glass', 'ex-photo-red'] },
    { id: 'so4', author: '大三启动中', avatarColor: '#D0E8E4', time: '01-16', title: '大三下才开始准备留学，这份时间线请直接照着排', cover: 'cover-post-4', likes: 274, comments: 52, stars: 33, city: '济宁',
      body: '大三下启动其实不算晚，关键是别在选校和文书上反复纠结。\n暑假集中冲雅思/托福并完成第一段实习或科研，9-10 月定稿文书、推荐信和成绩单认证，11 月前完成第一批递交，后面就会从容很多。需要具体月度计划表的可以评论区留言。',
      tags: ['留学准备', '申请时间线', '英国留学'], location: '山东济宁', date: '01-16', topic: 't1', order: 98,
      imgs: ['ex-photo-red', 'ex-campus-clean'] },
    { id: 'so5', author: '学历提升刘老师', avatarColor: '#D8E8D0', time: '01-16', title: '西班牙一年制硕士申请条件与费用整理（2026版）', cover: 'cover-post-5', likes: 682, comments: 96, stars: 42, city: '济南',
      body: '很多同学问专科能不能直接申请西班牙硕士，统一回复：全日制大专学历可以申请，一年制官硕居多，注册费约 2000-7000 欧元。\n建议优先考虑加泰罗尼亚、马德里大区的院校，费用相对低、认证也稳妥。具体专业匹配可以把成绩单和语言情况发我。',
      tags: ['留学政策一目了然', '西班牙留学', '硕士申请'], location: '山东济南', date: '01-16', topic: 't2', order: 97,
      imgs: ['ex-photo-glass', 'ex-photo-red', 'ex-offer-grad1'] },
    { id: 'so6', author: '范德堡学长 Allen', avatarColor: '#C9D6E8', time: '01-15', title: '在范德堡读教育学的真实体验：课堂、教授与求职', cover: 'cover-post-6', likes: 421, comments: 58, stars: 36, city: '青岛',
      body: 'Peabody 学院的课程小而精，教授真的会记得每个学生的名字。我们项目的同学来自 12 个国家，课堂讨论强度不小，但收获非常扎实。\n就业方向主要是国际学校、教育科技公司和读博，想走学术路线的同学建议大一就进教授的课题组。',
      tags: ['范德堡大学', '留学学校推荐', '教育学'], location: '山东青岛', date: '01-15', topic: 't3', order: 96,
      imgs: ['ex-photo-red', 'ex-offer-grad1', 'ex-photo-glass'] },
    { id: 'so7', author: '牛津人', avatarColor: '#E6D5F0', time: '01-14', title: '牛津 PPE 面试全记录：6 道题与我的回答框架', cover: 'cover-post-7', likes: 936, comments: 127, stars: 88, city: '上海',
      body: '面试不是考标准答案，而是看你如何拆解问题。我把被问到的 6 个问题、当时的回答思路和教授追问整理成了文档。\n建议同学们用“结论—论据—反方观点”的结构练习，遇到不会的问题不要硬编，坦诚说明思考过程反而加分。',
      tags: ['英国G5', '留学政策一目了然', '面试经验'], location: '上海', date: '01-14', topic: 't2', order: 95,
      imgs: ['ex-offer-grad1', 'ex-photo-red', 'tc-feed-photo'] },
    { id: 'so8', author: '新国立申请er', avatarColor: '#D0E8E4', time: '01-12', title: 'NUS 春季直录时间线：10 月材料、11 月递交、1 月面试', cover: 'cover-post-8', likes: 358, comments: 44, stars: 21, city: '北京',
      body: '分享一下我申请 NUS 春季入学的完整节奏：10 月确定选校并准备文书，11 月完成递交，1 月初收到面试邀请，面试后两周出结果。\n建议提前把雅思/托福考出来，实习和科研经历在文书里要讲清楚“你做了什么、学到了什么”，而不是只罗列 title。',
      tags: ['新加坡留学', '留学准备', '时间线'], location: '北京', date: '01-12', topic: 't4', order: 94,
      imgs: ['ex-photo-red', 'ex-photo-glass', 'ex-campus-clean'] },
    { id: 'so9', author: '科研小能手', avatarColor: '#F6D9C8', time: '01-10', title: '大二进实验室做科研：给教授发邮件的完整模板', cover: 'cover-post-9', likes: 512, comments: 63, stars: 57, city: '杭州',
      body: '很多同学卡在“不知道怎么联系教授”。邮件主题建议写清楚学校、年级、专业和申请方向；正文用 3 段：我是谁、我读过您哪篇论文、我能贡献什么。\n附件放一页纸简历和成绩单，不要写太长。被拒很正常，多发几位教授，保持礼貌跟进即可。',
      tags: ['科研竞赛', '留学准备', '背景提升'], location: '浙江杭州', date: '01-10', topic: 't3', order: 93,
      imgs: ['tc-feed-photo', 'ex-photo-glass'] },
    { id: 'so10', author: '留学费用研究室', avatarColor: '#F2E3A8', time: '01-08', title: '2026 留学费用最低的 10 个国家：学费+生活费一览', cover: 'cover-post-10', likes: 1204, comments: 189, stars: 132, city: '成都',
      body: '按一年总花费从低到高整理：马来西亚、泰国、西班牙、德国、法国、意大利、韩国、日本、爱尔兰、新西兰。\n其中德国公立大学免学费，西班牙一年制硕士总花费约 15-20 万人民币；具体费用因城市和专业差异较大，欢迎补充你的预算，我帮你匹配国家。',
      tags: ['留学费用低', '留学国家怎么选', '留学政策一目了然'], location: '四川成都', date: '01-08', topic: 't2', order: 92,
      imgs: ['ex-campus-clean', 'ex-photo-red', 'ex-offer-grad1'] }
  ];

  const SO_COMMENTS = {
    so1: [
      { author: '张晓华', avatar: '张', color: '#C9D6E8', time: '01-18 山东', text: '同学你好，每年预算10w，那目前是只能排除澳大利亚和新加坡，我所了解西班牙是接受中国全日制大专院校学生直接申请西班牙的硕士，西班牙硕士一年制为主，注册费2000到7000欧元不等，可以考虑加泰罗尼亚大区的学校，费用相对低些。一年制官硕回国认证学历，是一个不错的选择。', likes: 280 },
      { author: '学历提升刘老师', avatar: '刘', color: '#D8E8D0', time: '01-18 山东', text: '一年制官硕回国认证学历，是一个不错的选择。', likes: 12 },
      { author: '学历提升刘老师', avatar: '刘', color: '#D8E8D0', time: '01-18 山东', text: '一年制官硕回国认证学历，是一个不错的选择。', likes: 12 },
      { author: '学历提升刘老师', avatar: '刘', color: '#D8E8D0', time: '01-18 山东', text: '一年制官硕回国认证学历，是一个不错的选择。', likes: 12, img: 'so-post-cover' }
    ],
    so2: [
      { author: '申请中的小林', avatar: '林', color: '#C9D6E8', time: '01-18 江苏', text: '请问双非均分 82，申请英国硕士还有希望吗？', likes: 36 },
      { author: '留学规划师 Amy', avatar: 'A', color: '#D8E8D0', time: '01-18 上海', text: '可以的，很多学校看均分的同时也看文书和实习，建议把冲刺、稳妥、保底拉开梯度。', likes: 21 }
    ],
    so3: [
      { author: '伦敦在读的老王', avatar: '王', color: '#E6D5F0', time: '01-17 英国', text: '欧洲的学费确实比北美友好很多，不过生活费要看城市，伦敦一年要多准备 10 万左右。', likes: 58 },
      { author: '张小花', avatar: '花', avatarImg: SO_ZXH, time: '01-17 山东', text: '对，非伦敦地区生活会低不少，大家选校时可以把城市成本也纳入考量。', likes: 19 }
    ],
    so4: [
      { author: '大三启动中', avatar: '启', color: '#D0E8E4', time: '01-17 武汉', text: '现在大三下，雅思还没考，请问时间线怎么排比较稳？', likes: 8 },
      { author: '学历提升刘老师', avatar: '刘', color: '#D8E8D0', time: '01-16 山东', text: '暑假集中冲语言，9-10 月定稿文书和推荐信，11 月前完成第一批递交，节奏是来得及的。', likes: 25 }
    ],
    so5: [
      { author: '专科逆袭选手', avatar: '逆', color: '#F6D9C8', time: '01-16 广东', text: '老师，专科均分 78，有两年工作经验，能申请到哪些地区的官硕？', likes: 44 },
      { author: '留学规划师 Amy', avatar: 'A', color: '#D8E8D0', time: '01-16 上海', text: '西班牙、马来西亚、韩国都有可匹配的项目，工作经验在文书里要突出岗位相关成果，方便的话发我简历帮你看看。', likes: 31 },
      { author: '马德里的风', avatar: '马', color: '#C9D6E8', time: '01-15 西班牙', text: '加泰罗尼亚的学校确实性价比高，一年制读完回国认证没问题，就是西语最好提前学一点。', likes: 17 }
    ],
    so6: [
      { author: '教育方向学妹', avatar: '学', color: '#F2E3A8', time: '01-15 北京', text: 'Allen 学长，教育学硕士毕业在国内国际学校就业前景怎么样？', likes: 23 },
      { author: '范德堡学长 Allen', avatar: 'A', color: '#C9D6E8', time: '01-15 美国', text: '我身边同学去国际学校的不少，有教师资格证和双语授课能力会更有竞争力，建议在读期间攒够实习。', likes: 40 }
    ],
    so7: [
      { author: 'PPE 冲刺中', avatar: 'P', color: '#E6D5F0', time: '01-14 杭州', text: '感谢分享！请问面试时被问到没读过的论文，应该怎么回应比较好？', likes: 12 },
      { author: '牛津人', avatar: '奥', color: '#D8E8D0', time: '01-14 英国', text: '可以坦诚说这篇还没细读，然后讲你知道的相关背景和你会怎么去查，面试官更看重思考过程而不是背答案。', likes: 35 }
    ],
    so8: [
      { author: 'NUS 26fall', avatar: 'N', color: '#D0E8E4', time: '01-13 新加坡', text: '请问春季入学的专业选择会不会比秋季少很多？', likes: 9 },
      { author: '新国立申请er', avatar: '新', color: '#C9D6E8', time: '01-12 北京', text: '会少一些，主要是部分授课型项目和工科方向，建议先在官网确认 intake，再按时间线准备。', likes: 16 }
    ],
    so9: [
      { author: '科研小白', avatar: '白', color: '#F6D9C8', time: '01-11 南京', text: '教授回复说“暂无名额”，是直接放弃吗？', likes: 6 },
      { author: '科研小能手', avatar: '科', color: '#D8E8D0', time: '01-10 杭州', text: '不一定，可以礼貌问一句下一轮招生时间，同时继续联系其他教授，不要只等一个回复。', likes: 14 }
    ],
    so10: [
      { author: '预算有限的家长', avatar: '家', color: '#F2E3A8', time: '01-09 郑州', text: '请问德国公立大学真的免学费吗？英语授课的专业多不多？', likes: 28 },
      { author: '留学费用研究室', avatar: '费', color: '#C9D6E8', time: '01-08 成都', text: '公立大学大部分专业免学费，巴登州等少数地区对非欧盟学生收每学期 1500 欧左右；英语授课项目集中在工科和商科，需要雅思/托福。', likes: 47 }
    ]
  };

  // 给 data.js 的种子帖补两条真实评论（SO_COMMENTS 覆盖所有 feed id）
  (function seedDataComments() {
    const pools = {
      '美国大学': [
        { t: '哈佛的课程压力确实大，不过资源和校友网络是真的强，选校时建议把录取概率和专业匹配一起看。', a: '申请季过来人', c: '#C9D6E8' },
        { t: '我也在纠结这两所，建议去参加一下线上宣讲会，感受下学校的气质再决定。', a: '待录取的小周', c: '#D8E8D0' }
      ],
      '范德堡大学': [
        { t: 'Peabody 的教育学院口碑很好，申请时文书里的教育经历一定要具体化。', a: '教育方向学姐', c: '#E6D5F0' },
        { t: '学长能分享一下面试会问哪些问题吗？正在准备下周的面试。', a: '面试冲刺中', c: '#D0E8E4' }
      ],
      '英国G5': [
        { t: 'PPE 面试很看重阅读量，建议提前把核心著作的论点整理成自己的笔记。', a: '牛剑申请er', c: '#F6D9C8' },
        { t: '感谢整理，已经收藏，希望今年能拿到梦校 offer！', a: '双非逆袭', c: '#F2E3A8' }
      ],
      '新加坡留学': [
        { t: 'NUS 的申请节奏确实快，材料一定要提前备齐，特别是推荐信和成绩单认证。', a: 'NUS 在读', c: '#C9D6E8' },
        { t: '春季入学的名额相对少，建议同时申请秋季作为保底。', a: '留学规划师 Amy', c: '#D8E8D0' }
      ],
      '科研竞赛': [
        { t: '第一段科研不用追求顶会，能完整走完“选题-实验-写作”流程就很有收获。', a: '已发论文的学长', c: '#E6D5F0' },
        { t: '邮件模板很实用，请问附件是放成绩单还是简历？', a: '大二萌新', c: '#D0E8E4' }
      ]
    };
    (D.posts || []).forEach((p) => {
      if (SO_COMMENTS[p.id]) return;
      const arr = pools[p.tag] || pools['美国大学'];
      SO_COMMENTS[p.id] = arr.map((x, i) => ({
        author: x.a, avatar: x.a.slice(0, 1), color: x.c,
        time: (i ? '昨天' : '今天') + ' 山东', text: x.t, likes: 10 + i * 7
      }));
    });
  })();

  const SO_TOPICS = [
    { id: 't1', name: '我有一个留学梦', cover: 'so-topic-bg', baked: true, views: '2256', dynamics: '7241', intro: '想要了解更多留学事项？从选校、文书到签证行前，欢迎在这里交流你的申请故事。', introShort: '想要了解更多留学事项，快来加入我们一起讨论吧。', members: ['张', '刘', 'A', '王', '林'], topic: 't1' },
    { id: 't2', name: '留学政策一目了然', cover: 'cover-topic-2', views: '1893', dynamics: '4320', intro: '各国签证、学费、工签与认证政策更新汇总，官方信息优先，帮你少走弯路。', members: ['刘', 'A', '费'], topic: 't2' },
    { id: 't3', name: '留学学校推荐', cover: 'cover-topic-3', views: '3521', dynamics: '8106', intro: '按国家、专业、费用与录取难度整理的院校推荐，欢迎在读同学补充真实就读体验。', members: ['A', '奥', '新'], topic: 't3' },
    { id: 't4', name: '英语很差可以留学吗', cover: 'cover-topic-4', views: '2764', dynamics: '5980', intro: '语言成绩不够怎么办？语言班、预科、免雅思项目与备考经验都在这里讨论。', members: ['林', '启', 'P'], topic: 't4' }
  ];

  function getTopic(idOrName) {
    const key = String(idOrName || 't1').replace(/^#/, '');
    let t = SO_TOPICS.find((x) => x.id === key || x.name === key);
    if (!t) {
      // 审计/异常数字 id 或空值：回退到默认话题，避免出现「#1 / 0 浏览」
      if (!key || /^\d+$/.test(key)) return SO_TOPICS[0];
      t = { id: key, name: key, cover: SO_COVER, views: '1286', dynamics: '3052', intro: '欢迎参与话题讨论，分享你的留学经验与疑问。', members: ['林', '张', '刘'] };
    }
    return t;
  }

  // data.js 种子帖 po1…po5 专属封面（cover-post-11…15），其余回退默认封面
  const SEED_COVERS = { po1: 'cover-post-11', po2: 'cover-post-12', po3: 'cover-post-13', po4: 'cover-post-14', po5: 'cover-post-15' };
  function allFeed() {
    const extra = (state.postsExtra || []).map((p) => Object.assign({
      cover: SO_COVER, tags: [], imgs: [], location: '', date: p.time || '', text: p.body || '', body: p.body || '', order: 10000 + (p.ts || 0)
    }, p));
    const seed = D.posts.map((p) => Object.assign({
      cover: SEED_COVERS[p.id] || SO_COVER, tags: p.tag ? [p.tag] : [], imgs: [], location: '', date: p.time || '', text: p.text || '', body: p.text || '', stars: p.stars != null ? p.stars : 5, order: 5000 - (p.likes || 0)
    }, p));
    // 用户新发布的动态始终置顶
    return extra.concat(SO_POSTS).concat(seed);
  }
  function findPost(id) { return allFeed().filter((p) => p.id === id)[0] || null; }
  function postLikes(p) { return (p.likes || 0) + (state.liked[p.id] ? 1 : 0); }
  function addedComments(pid) { return (state.postComments && state.postComments[pid]) || []; }
  function commentCount(p) { return (p.comments || 0) + addedComments(p.id).length; }
  function isStar(pid) { return !!(state.stars && state.stars[pid]); }
  function starCount(p) { return (p.stars || 0) + (isStar(p.id) ? 1 : 0); }
  function isFollowing(name) { return !!(state.follows && state.follows[name]); }

  function commentBaseList(pid) { return SO_COMMENTS[pid] || []; }
  function commentLiked(pid, idx) {
    const k = pid + '::' + idx;
    return !!(state.commentLiked && state.commentLiked[k]);
  }
  function commentLikeCount(pid, idx, base) {
    return (base || 0) + (commentLiked(pid, idx) ? 1 : 0);
  }

  /* 帖子图集：无显式 imgs 时用封面 + 预设素材补足 */
  function postGallery(p) {
    const first = p.cover || SO_COVER;
    let arr;
    if (p.imgs && p.imgs.length) arr = p.imgs.slice();
    else {
      const pool = SO_GALLERY.filter((k) => k !== first);
      arr = [first, pool[0], pool[1]];
    }
    // 封面置顶（话题卡/搜索缩略图首图唯一），剔除与封面重复及同帖重复项
    const out = [];
    [first].concat(arr).forEach(function (k) {
      if (k && out.indexOf(k) < 0) out.push(k);
    });
    return out.slice(0, 9);
  }

  /* ================= 全局交互（持久化） ================= */
  SLX.toggleLike = function (id) {
    SLX.like(id);
    paintLike(id);
  };
  SLX.toggleStar = function (id) {
    state.stars = state.stars || {};
    state.stars[id] = !state.stars[id];
    save();
    paintStar(id);
    toastOk(state.stars[id] ? '已收藏该动态' : '已取消收藏');
  };
  SLX.toggleFollow = function (name, btn) {
    state.follows = state.follows || {};
    state.follows[name] = !state.follows[name];
    save();
    if (btn) {
      btn.classList.toggle('done', state.follows[name]);
      btn.textContent = state.follows[name] ? '已关注' : '关注';
    }
    toastOk(state.follows[name] ? '已关注 ' + name : '已取消关注');
  };

  function likeSVG(on, size) { return on ? iconFill('heart', size) : icon('heart', size); }
  function paintLike(pid) {
    const p = findPost(pid);
    if (!p) return;
    const on = !!state.liked[pid];
    document.querySelectorAll('[data-like-pid="' + pid + '"]').forEach((b) => {
      b.classList.toggle('on', on);
      const size = b.getAttribute('data-size') || 16;
      b.innerHTML = likeSVG(on, +size) + '<b>' + postLikes(p) + '</b>';
    });
  }
  function paintStar(pid) {
    const p = findPost(pid);
    if (!p) return;
    const on = isStar(pid);
    document.querySelectorAll('[data-star-pid="' + pid + '"]').forEach((b) => {
      b.classList.toggle('on', on);
      const size = b.getAttribute('data-size') || 22;
      b.innerHTML = (on ? iconFill('star', +size) : icon('star', +size)) + '<b>' + starCount(p) + '</b>';
    });
  }
  function paintCommentCount(pid) {
    const p = findPost(pid);
    if (!p) return;
    document.querySelectorAll('[data-comment-count="' + pid + '"]').forEach((el) => { el.textContent = commentCount(p); });
  }

  SLX.openPost = function (el) {
    go('student/post/' + el.getAttribute('data-pid'));
  };

  /* ================= 圈子列表 ================= */
  SLX.tmp.soTab = SLX.tmp.soTab || '发现';
  SLX.setSoTab = function (t) { SLX.tmp.soTab = t; SLX.render(); };

  function cityMatch(p, city) {
    if (!city) return true;
    if (p.city && p.city === city) return true;
    const loc = p.location || '';
    if (loc.indexOf(city) >= 0) return true;
    if (city === '济宁' && /山东|济宁/.test(loc)) return true;
    return false;
  }

  function communityCard(p) {
    const liked = !!state.liked[p.id];
    const starred = isStar(p.id);
    return `
    <article class="so-card" data-pid="${esc(p.id)}" onclick="SLX.openPost(this)">
      <div class="so-card-img"><img src="${img(p.cover || SO_COVER)}" alt="" loading="lazy"></div>
      <div class="so-card-bd">
        <h3>${esc(p.title)}</h3>
        <div class="so-card-meta">
          ${ava(p.author, 'xs', p.avatarColor || '#C9D6E8', p.avatarImg)}
          <span class="so-card-name">${esc(p.author)}</span>
          <button class="so-like so-like-btn ${liked ? 'on' : ''}" data-pid="${esc(p.id)}" data-size="16"
            onclick="event.stopPropagation();SLX.toggleLike(this.getAttribute('data-pid'))" aria-label="点赞">
            ${likeSVG(liked, 16)}<b>${postLikes(p)}</b>
          </button>
          <button class="so-like so-cm-mini" data-pid="${esc(p.id)}" onclick="event.stopPropagation();SLX.openPost(this.closest('.so-card'))" aria-label="评论">
            ${icon('chat', 15)}<b data-comment-count="${esc(p.id)}">${commentCount(p)}</b>
          </button>
          <button class="so-like so-star-mini ${starred ? 'on' : ''}" data-star-pid="${esc(p.id)}" data-size="15"
            onclick="event.stopPropagation();SLX.toggleStar(this.getAttribute('data-star-pid'))" aria-label="收藏">
            ${starred ? iconFill('star', 15) : icon('star', 15)}
          </button>
        </div>
      </div>
    </article>`;
  }

  SLX.views['student/community'] = function () {
    const tab = SLX.tmp.soTab;
    const city = state.city || '济宁';
    const all = allFeed();
    let list = all;
    let localFallback = false;
    if (tab === '关注') {
      list = all.filter((p) => isFollowing(p.author));
    } else if (tab === '济宁') {
      list = all.filter((p) => cityMatch(p, city));
      if (!list.length) { list = all; localFallback = true; }
    }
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
        ${list.map(communityCard).join('')}
      </div>
      ${!list.length ? soEmpty('还没有内容', '去发布第一条动态吧', '去发布', 'student/post-new') : ''}` : ''}
      ${tab === '关注' ? (list.length ? `
        <div class="so-waterfall">${list.map(communityCard).join('')}</div>` :
        soEmpty('还没有关注的动态', '关注感兴趣的留学达人，新动态会第一时间出现在这里', '去发现', 'student/community')) : ''}
      ${tab === '商城' ? `
        <div class="so-mall-entry">
          <div class="so-mall-card" onclick="SLX.go('student/orders')">
            <img src="${img('so-empty-order')}" alt="">
            <div><b>留学服务订单</b><p>咨询、文书、申请服务进度与售后</p></div>
            ${icon('right', 20)}
          </div>
          <div class="so-mall-card" onclick="SLX.go('student/consult')">
            <img src="${img('so-empty-msg')}" alt="">
            <div><b>我的咨询</b><p>与规划老师的沟通记录</p></div>
            ${icon('right', 20)}
          </div>
          <div class="so-mall-card" onclick="SLX.go('student/booking/t1')">
            <img src="${img('so-empty-fav')}" alt="">
            <div><b>预约 1 对 1 规划</b><p>预约资深留学顾问，定制申请方案</p></div>
            ${icon('right', 20)}
          </div>
        </div>` : ''}
      ${tab === '济宁' ? `
        <div class="so-local-bar">
          <div class="so-local-info">
            <span class="so-local-ic">${soIcon('location', 18)}</span>
            <div><b>${esc(city)} · 同城圈子</b><p>${localFallback ? '当前城市暂无同城动态，先看看全站热门内容' : '本地留学活动、院校宣讲与同城伙伴'}</p></div>
          </div>
          <button class="so-local-change" onclick="SLX.go('student/city')">切换城市</button>
        </div>
        <div class="so-waterfall">${list.map(communityCard).join('')}</div>` : ''}
      <div class="so-bottom-space"></div>
    </div>`;
  };

  /* ================= 搜索页 ================= */
  const SO_HOT_WORDS = ['留学故事', '留学政策一目了然', '留学新规', '闪留学更新社区规范啦', '学校推荐', '留学费用低', '留学国家怎么选', '留学新规'];
  const SO_RANKS = [
    { t: '2026 英国硕士申请时间线汇总', k: '英国' },
    { t: '西班牙一年制硕士申请条件与费用', k: '西班牙' },
    { t: '美国本科文书怎么写？附写作框架', k: '文书' },
    { t: '范德堡大学教育学硕士就读体验', k: '范德堡' },
    { t: '英语成绩不好，能申请哪些国家？', k: '英语' },
    { t: '新加坡 NUS 春季入学时间线', k: '新加坡' },
    { t: '留学费用最低的 10 个国家', k: '费用' },
    { t: '科研背景提升怎么做？', k: '科研' },
    { t: '留学生回国落户政策汇总', k: '回国' },
    { t: 'GPA 不高如何逆袭名校？', k: 'GPA' },
    { t: '澳洲八大申请要求更新', k: '澳洲' }
  ];

  function searchHaystack(p) {
    const comments = commentBaseList(p.id).concat(addedComments(p.id)).map((c) => c.text).join(' ');
    return [p.title, p.body || p.text, p.author, p.location, (p.tags || []).join(' '), comments].join(' ').toLowerCase();
  }
  function runSearch(q) {
    q = (q || '').trim().toLowerCase();
    if (!q) return [];
    return allFeed().filter((p) => searchHaystack(p).indexOf(q) >= 0);
  }
  function pushHistory(q) {
    q = (q || '').trim();
    if (!q) return;
    const h = state.searchHistory || [];
    const i = h.indexOf(q);
    if (i >= 0) h.splice(i, 1);
    h.unshift(q);
    state.searchHistory = h.slice(0, 10);
    save();
  }

  function searchBodyHTML(q) {
    q = (q || '').trim();
    if (q) {
      const results = runSearch(q);
      return `
        <div class="so-sec">
          <div class="so-sec-h"><b>搜索结果</b><span class="so-sec-r">${results.length} 条</span></div>
          ${results.length ? results.map((p) => `
            <div class="so-result" data-pid="${esc(p.id)}" onclick="SLX.openPost(this)">
              <img src="${img((postGallery(p)[0]) || SO_COVER)}" alt="" loading="lazy">
              <div class="so-result-bd">
                <h4>${esc(p.title)}</h4>
                <p>${esc((p.body || p.text || '').slice(0, 60))}</p>
                <span>${esc(p.author)} · ${postLikes(p)} 赞 · ${commentCount(p)} 评论</span>
              </div>
            </div>`).join('') : soEmpty('没有找到相关内容', '换个关键词试试，或看看下方热门搜索')}
        </div>`;
    }
    const history = state.searchHistory || [];
    return `
      <div class="so-sec">
        <div class="so-sec-h"><b>搜索历史</b>
          <button class="so-trash-btn" aria-label="清空历史" onclick="SLX.soClearHistory()">${soIcon('trash', 18)}</button>
        </div>
        ${history.length ? `<div class="so-chips">${history.map((h) => `<button class="so-chip" data-q="${esc(h)}" onclick="SLX.soPickQ(this)">${esc(h)}</button>`).join('')}</div>`
          : '<p class="so-history-empty">暂无搜索历史</p>'}
      </div>
      <div class="so-sec">
        <div class="so-sec-h"><b>热门搜索</b></div>
        <div class="so-chips">${SO_HOT_WORDS.map((h) => `<button class="so-chip" data-q="${esc(h)}" onclick="SLX.soPickQ(this)">${esc(h)}</button>`).join('')}</div>
      </div>
      <div class="so-sec">
        <div class="so-sec-h"><span class="so-fire">${icon('fire', 20)}</span><b>闪留学热点</b></div>
        <div class="so-ranklist">
          ${SO_RANKS.map((r, i) => `
            <div class="so-rank-row" data-k="${esc(r.k)}" onclick="SLX.soHotClick(this)">
              <span class="${i < 3 ? 'top' : ''}">${i + 1}</span>
              <p class="ellipsis">${esc(r.t)}</p>
              <em>467.7万</em>
            </div>`).join('')}
        </div>
      </div>`;
  }

  SLX.soInput = function (el) {
    SLX.tmp.soQ = el.value;
    const box = document.getElementById('so-search-body');
    if (box) box.innerHTML = searchBodyHTML(el.value);
  };
  SLX.soCommit = function () {
    const el = document.getElementById('so-search-input');
    const q = (el && el.value || '').trim();
    if (q) pushHistory(q);
    SLX.tmp.soQ = q;
    SLX.render();
  };
  SLX.soPickQ = function (btn) {
    const q = btn.getAttribute('data-q');
    pushHistory(q);
    SLX.tmp.soQ = q;
    SLX.render();
  };
  SLX.soHotClick = function (row) {
    const k = row.getAttribute('data-k');
    pushHistory(k);
    SLX.tmp.soQ = k;
    SLX.render();
  };
  SLX.soClearHistory = function () {
    confirm({
      title: '清空搜索历史', text: '确定要清空本机的全部搜索历史吗？此操作不可恢复。',
      okText: '清空', cancelText: '取消', danger: true,
      onOk: function () {
        state.searchHistory = [];
        save();
        SLX.render();
        toastOk('搜索历史已清空');
      }
    });
  };

  SLX.views['student/search'] = function () {
    const q = SLX.tmp.soQ || '';
    return `
    <div class="so-page so-search">
      <div class="so-search-bar">
        <button class="so-back" onclick="SLX.back()" aria-label="返回">${icon('back', 24)}</button>
        <div class="so-search-input">${icon('search', 18)}
          <input id="so-search-input" placeholder="请输入您要搜索的内容" value="${esc(q)}"
            oninput="SLX.soInput(this)" onkeydown="if(event.key==='Enter')SLX.soCommit()">
          ${q ? '<button class="so-search-clear" aria-label="清除" onclick="SLX.soClearInput()">' + icon('close', 15) + '</button>' : ''}
        </div>
        <button class="so-search-go" onclick="SLX.soCommit()">搜索</button>
      </div>
      <div id="so-search-body">${searchBodyHTML(q)}</div>
      <div class="so-bottom-space"></div>
    </div>`;
  };
  SLX.soClearInput = function () {
    SLX.tmp.soQ = '';
    SLX.render();
    const el = document.getElementById('so-search-input');
    if (el) el.focus();
  };

  /* ================= 城市选择 ================= */
  const SO_HOT_CITIES = ['北京', '上海', '广州', '深圳', '重庆', '杭州', '成都'];
  const SO_CITY_GROUPS = {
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
  SLX.pickCity = function (c) {
    state.city = c;
    save();
    toastOk('已切换到 ' + c);
    SLX.back();
  };
  SLX.soCityInput = function (el) {
    const q = (el.value || '').trim().toLowerCase();
    const groups = document.querySelectorAll('.so-city-group');
    let any = false;
    groups.forEach((g) => {
      let shown = 0;
      g.querySelectorAll('.so-city-item').forEach((it) => {
        const name = it.getAttribute('data-name') || '';
        const letter = (it.getAttribute('data-letter') || '').toLowerCase();
        const ok = !q || name.indexOf(q) >= 0 || (q.length === 1 && letter === q);
        it.style.display = ok ? '' : 'none';
        if (ok) shown++;
      });
      g.style.display = shown ? '' : 'none';
      if (shown) any = true;
    });
    const no = document.getElementById('so-city-noresult');
    if (no) no.style.display = any ? 'none' : 'block';
  };
  SLX.soCityJump = function (letter) {
    if (letter === 'top') { window.scrollTo({ top: 0, behavior: 'smooth' }); return; }
    const el = document.getElementById('so-city-l-' + letter);
    if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' });
  };

  SLX.views['student/city'] = function () {
    const current = state.city || '济宁';
    const letters = Object.keys(SO_CITY_GROUPS);
    return `
    <div class="so-page so-city-page">
      ${soHead('选择城市')}
      <div class="so-city-search">${icon('search', 18)}<input id="so-city-input" placeholder="请输入城市名或首字母" oninput="SLX.soCityInput(this)"></div>
      <div class="so-city-block">
        <div class="so-city-label">当前定位城市</div>
        <button class="so-city-cur" data-city="${esc(current)}" onclick="SLX.pickCity(this.getAttribute('data-city'))">${soIcon('location', 18)} ${esc(current)}</button>
      </div>
      <div class="so-city-block">
        <div class="so-city-label">热门城市</div>
        <div class="so-chips">${SO_HOT_CITIES.map((c) => `<button class="so-chip so-chip-lg ${c === current ? 'on' : ''}" data-city="${esc(c)}" onclick="SLX.pickCity(this.getAttribute('data-city'))">${c}</button>`).join('')}</div>
      </div>
      <div class="so-city-body">
        <div class="so-index">
          <button class="so-index-jump" onclick="SLX.soCityJump('top')">定位</button>
          <button class="so-index-jump" onclick="SLX.soCityJump('hot')">热门</button>
          ${'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('').map((l) => `<a class="${letters.indexOf(l) >= 0 ? '' : 'dim'}" onclick="SLX.soCityJump('${l}')">${l}</a>`).join('')}
        </div>
        <div id="so-city-noresult" class="so-city-noresult" style="display:none">没有找到匹配的城市，试试输入首字母或其他城市名</div>
        ${letters.map((l) => `
          <div class="so-city-group" id="so-city-l-${l}">
            <div class="so-city-letter">${l}</div>
            ${SO_CITY_GROUPS[l].map((c) => `<div class="so-city-item ${c === current ? 'cur' : ''}" data-name="${esc(c)}" data-letter="${l}" data-city="${esc(c)}" onclick="SLX.pickCity(this.getAttribute('data-city'))">${esc(c)}${c === current ? '<em>当前</em>' : ''}</div>`).join('')}
          </div>`).join('')}
      </div>
    </div>`;
  };

  /* ================= 话题页 ================= */
  SLX.tmp.topicTab = SLX.tmp.topicTab || '综合';
  SLX.setTopicTab = function (t) { SLX.tmp.topicTab = t; SLX.render(); };

  function topicPosts(topic) {
    const name = topic.name.replace(/^#/, '');
    let list = allFeed().filter((p) => {
      if (p.topic === topic.id) return true;
      if ((p.tags || []).some((x) => x === name || x.indexOf(name) >= 0 || name.indexOf(x) >= 0)) return true;
      if ((p.body || p.text || '').indexOf(name) >= 0) return true;
      return false;
    });
    const tab = SLX.tmp.topicTab;
    if (tab === '最新') list = list.slice().sort((a, b) => (b.order || 0) - (a.order || 0));
    if (tab === '最热') list = list.slice().sort((a, b) => postLikes(b) - postLikes(a));
    return list;
  }

  function topicCard(p) {
    const imgs = postGallery(p).slice(0, 3);
    return `
    <article class="so-topic-card" data-pid="${esc(p.id)}" onclick="SLX.openPost(this)">
      <div class="so-card-head">
        ${ava(p.author, 'sm', p.avatarColor || '#C9D6E8', p.avatarImg)}
        <b>${esc(p.author)}</b>
        <button class="so-card-more" onclick="event.stopPropagation();SLX.soPostSheet(this)" data-pid="${esc(p.id)}" aria-label="更多">${soIcon('dots', 20)}</button>
      </div>
      <h3>${esc(p.title)}</h3>
      <p class="so-topic-text">${esc((p.body || p.text || '').slice(0, 120))}
        ${(p.tags || []).slice(0, 2).map((t) => ` <a class="so-hash" onclick="event.stopPropagation();SLX.goTopic('${esc(t)}')">#${esc(t)}</a>`).join('')}
      </p>
      <div class="so-topic-imgs n${imgs.length}">
        ${imgs.map((src) => `<img src="${img(src)}" alt="" loading="lazy">`).join('')}
      </div>
      <div class="so-topic-meta">
        <span>${esc(p.date || p.time || '')}</span>
        <span class="so-meta-ic">${icon('heart', 18)} ${postLikes(p)}</span>
        <span class="so-meta-ic">${icon('chat', 18)} ${commentCount(p)}</span>
        <span class="so-meta-ic">${icon('star', 18)} ${starCount(p)}</span>
      </div>
    </article>`;
  }

  SLX.goTopic = function (name) {
    SLX.tmp.topicId = name;
    go('student/topic');
  };
  SLX.soJoinTopic = function (btn) {
    const id = btn.getAttribute('data-id');
    state.topicJoined = state.topicJoined || {};
    state.topicJoined[id] = !state.topicJoined[id];
    save();
    const joined = state.topicJoined[id];
    btn.classList.toggle('joined', joined);
    btn.textContent = joined ? '已加入' : '加入话题';
    toastOk(joined ? '已加入话题' : '已退出话题');
  };
  SLX.soFavTopic = function (btn) {
    const id = btn.getAttribute('data-id');
    state.topicFav = state.topicFav || [];
    const i = state.topicFav.indexOf(id);
    if (i >= 0) state.topicFav.splice(i, 1); else state.topicFav.push(id);
    save();
    btn.classList.toggle('on', i < 0);
    toastOk(i < 0 ? '已收藏话题' : '已取消收藏');
  };
  SLX.soTopicShare = function () {
    copy(location.href, '话题链接已复制，快去分享吧');
  };
  SLX.soPostSheet = function (btn) {
    const id = btn.getAttribute('data-pid');
    sheet({
      title: '更多操作',
      items: [
        { label: '分享给好友', onClick: function () { copy(location.href, '链接已复制'); } },
        { label: '收藏帖子', onClick: function () { SLX.toggleStar(id); } },
        { label: '举报内容', danger: true, onClick: function () { toastOk('举报已提交，我们会尽快审核'); } }
      ]
    });
  };

  function topicView(params) {
    const id = (params && params.id) || SLX.tmp.topicId || 't1';
    const t = getTopic(id);
    const joined = !!(state.topicJoined && state.topicJoined[t.id]);
    const fav = (state.topicFav || []).indexOf(t.id) >= 0;
    const list = topicPosts(t);
    const heroIcons = `
        <button class="so-hot so-hot-back" onclick="SLX.back()" aria-label="返回">${icon('back', 24)}</button>
        <button class="so-hot so-hot-star ${fav ? 'on' : ''}" data-id="${esc(t.id)}" onclick="SLX.soFavTopic(this)" aria-label="收藏">${fav ? iconFill('star', 22) : icon('star', 22)}</button>
        <button class="so-hot so-hot-search" onclick="SLX.go('student/search')" aria-label="搜索">${icon('search', 22)}</button>
        <button class="so-hot so-hot-share" onclick="SLX.soTopicShare()" aria-label="分享">${soIcon('share', 22)}</button>`;
    const heroBaked = t.baked ? `
        <img src="${img(t.cover || SO_COVER)}" alt="${esc(t.name)}">
        <button class="so-hot so-hot-back" onclick="SLX.back()" aria-label="返回"></button>
        <button class="so-hot so-hot-star" data-id="${esc(t.id)}" onclick="SLX.soFavTopic(this)" aria-label="收藏">${fav ? iconFill('star', 20) : ''}</button>
        <button class="so-hot so-hot-search" onclick="SLX.go('student/search')" aria-label="搜索"></button>
        <button class="so-hot so-hot-share" onclick="SLX.soTopicShare()" aria-label="分享"></button>
        <button class="so-hot so-hot-joincover ${joined ? 'joined' : ''}" data-id="${esc(t.id)}" onclick="SLX.soJoinTopic(this)" aria-label="加入话题">${joined ? '已加入' : ''}</button>
        <div class="so-topic-baked-intro"><p>${esc(t.intro)}</p></div>` : `
        <img src="${img(t.cover || SO_COVER)}" alt="${esc(t.name)}">
        <div class="so-topic-mask"></div>
        ${heroIcons}
        <div class="so-topic-info">
          <div class="so-topic-trow">
            <h2 class="so-topic-title">#${esc(t.name)}</h2>
            <button class="so-topic-join ${joined ? 'joined' : ''}" data-id="${esc(t.id)}" onclick="SLX.soJoinTopic(this)">${joined ? '已加入' : '加入话题'}</button>
          </div>
          <div class="so-topic-stats">${esc(t.views)} 浏览 · ${esc(t.dynamics)} 动态</div>
          <div class="so-topic-ava-stack">${(t.members || []).map((m) => `<span>${esc(m)}</span>`).join('')}</div>
          <p class="so-topic-intro">${esc(t.intro)}</p>
        </div>`;
    return `
    <div class="so-topic">
      <div class="so-topic-hero ${t.baked ? 'baked' : ''}">
        ${heroBaked}
      </div>
      <div class="so-topic-tabs">
        ${['综合', '最新', '最热'].map((x) => `<button class="${SLX.tmp.topicTab === x ? 'on' : ''}" onclick="SLX.setTopicTab('${x}')">${x}</button>`).join('')}
      </div>
      <div class="so-topic-list">
        ${list.length ? list.map(topicCard).join('') : soEmpty('话题下暂时没有动态', '来发布第一条带话题的帖子吧', '立即参与', 'student/post-new')}
      </div>
      <div class="so-fixed-bottom"><button class="so-btn-y block" onclick="SLX.soParticipate('${esc(t.name)}')">+立即参与</button></div>
    </div>`;
  }
  SLX.views['student/topic'] = topicView;
  SLX.views['student/topic/:id'] = topicView;
  SLX.soParticipate = function (name) {
    SLX.tmp.presetTopic = name;
    go('student/post-new');
  };

  /* ================= 帖子详情 ================= */
  function commentHTML(pid, c, idx, isUser) {
    const liked = isUser ? !!c.liked : commentLiked(pid, idx);
    const likes = isUser ? (c.likes || 0) : commentLikeCount(pid, idx, c.likes);
    return `
    <div class="so-cm" data-cm-idx="${idx}" data-user="${isUser ? 1 : 0}">
      ${ava(c.author, 'sm', c.color || '#D8E0EA', c.avatarImg)}
      <div class="so-cm-bd">
        <div class="so-cm-name">${esc(c.author)}</div>
        <div class="so-cm-text">${esc(c.text)}</div>
        ${c.img ? `<img class="so-cm-img" src="${img(c.img)}" alt="">` : ''}
        <div class="so-cm-meta">${esc(c.time || '01-18 山东')} <span onclick="SLX.soReplyHint(this)">回复</span></div>
      </div>
      <button class="so-cm-like ${liked ? 'on' : ''}" data-pid="${esc(pid)}" data-idx="${idx}" data-user="${isUser ? 1 : 0}" onclick="SLX.soLikeComment(this)">
        ${liked ? iconFill('heart', 18) : icon('heart', 18)}<b>${likes}</b>
      </button>
    </div>`;
  }

  SLX.soReplyHint = function (el) {
    const input = document.getElementById('comment-input');
    if (input) { input.focus(); input.placeholder = '回复：说点什么…'; }
  };

  SLX.soLikeComment = function (btn) {
    const pid = btn.getAttribute('data-pid');
    const idx = +btn.getAttribute('data-idx');
    const isUser = btn.getAttribute('data-user') === '1';
    let likes;
    if (isUser) {
      const list = state.postComments[pid] || [];
      // data-idx 是「内置评论数 + 用户评论下标」的全局序号，这里换算回用户数组下标
      const localIdx = idx - commentBaseList(pid).length;
      const c = list[localIdx];
      if (!c) return;
      c.liked = !c.liked;
      c.likes = (c.likes || 0) + (c.liked ? 1 : -1);
      likes = c.likes;
    } else {
      const k = pid + '::' + idx;
      state.commentLiked = state.commentLiked || {};
      state.commentLiked[k] = !state.commentLiked[k];
      const base = (commentBaseList(pid)[idx] || {}).likes || 0;
      likes = base + (state.commentLiked[k] ? 1 : 0);
    }
    save();
    const on = btn.classList.contains('on');
    btn.classList.toggle('on', !on);
    btn.innerHTML = (!on ? iconFill('heart', 18) : icon('heart', 18)) + '<b>' + likes + '</b>';
  };

  SLX.sendComment = function (pid) {
    const el = document.getElementById('comment-input');
    const text = (el && el.value || '').trim();
    if (!text) { toastErr('请输入评论内容'); if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); el.focus(); } return; }
    state.postComments = state.postComments || {};
    if (!state.postComments[pid]) state.postComments[pid] = [];
    const pendingImg = (SLX.tmp.cmImgs && SLX.tmp.cmImgs[pid]) || [];
    const c = {
      author: D.me.name, avatar: D.me.avatar, color: '#C9D6E8', time: '刚刚',
      text: text, likes: 0, liked: false, img: pendingImg[0] || ''
    };
    state.postComments[pid].push(c);
    save();
    if (el) el.value = '';
    if (SLX.tmp.cmImgs) SLX.tmp.cmImgs[pid] = [];
    const wrap = document.getElementById('so-comment-list');
    if (wrap) {
      const idx = commentBaseList(pid).length + state.postComments[pid].length - 1;
      wrap.insertAdjacentHTML('beforeend', commentHTML(pid, c, idx, true));
    }
    paintCommentCount(pid);
    const title = document.getElementById('so-cm-title');
    if (title) title.textContent = '共' + commentCount(findPost(pid)) + '条评论';
    toastOk('评论已发布');
    setTimeout(function () {
      const box = document.querySelector('.so-pd-comments');
      if (box) box.scrollIntoView({ behavior: 'smooth', block: 'end' });
      window.scrollBy(0, 80);
    }, 60);
  };
  SLX.focusComment = function () { const el = document.getElementById('comment-input'); if (el) el.focus(); };

  SLX.soCommentEmoji = function () {
    const el = document.getElementById('comment-input');
    if (!el) return;
    const emo = ['😄', '👍', '🎉', '❤️', '🤝', '🔥', '😭', '✨'];
    SLX.sheet({
      title: '选择表情',
      items: emo.map((e) => ({ label: e, onClick: function () { insertAtCursor(el, e); } }))
    });
  };
  SLX.soCommentAt = function () {
    const el = document.getElementById('comment-input');
    if (!el) return;
    const friends = ['张小花', '张晓华', '学历提升刘老师', 'Allen学长', '牛津学姐'];
    SLX.sheet({
      title: '选择要 @ 的人',
      items: friends.map((n) => ({ label: n, onClick: function () { insertAtCursor(el, '@' + n + ' '); } }))
    });
  };
  SLX.soCommentImg = function (pid) {
    openImgPicker((keys) => {
      SLX.tmp.cmImgs = SLX.tmp.cmImgs || {};
      SLX.tmp.cmImgs[pid] = keys.slice(0, 1);
      const box = document.getElementById('so-cm-pending');
      if (box) {
        box.innerHTML = keys.map((k, i) => `
          <span class="so-cm-pending-item"><img src="${img(k)}" alt="">
            <button onclick="SLX.soRemoveCmImg('${pid}',${i})">${icon('close', 12)}</button></span>`).join('');
      }
    }, 1, (SLX.tmp.cmImgs && SLX.tmp.cmImgs[pid]) || []);
  };
  SLX.soRemoveCmImg = function (pid, i) {
    if (SLX.tmp.cmImgs && SLX.tmp.cmImgs[pid]) { SLX.tmp.cmImgs[pid].splice(i, 1); }
    const box = document.getElementById('so-cm-pending');
    if (box) box.innerHTML = '';
  };

  function insertAtCursor(el, text) {
    const start = el.selectionStart != null ? el.selectionStart : el.value.length;
    const end = el.selectionEnd != null ? el.selectionEnd : el.value.length;
    el.value = el.value.slice(0, start) + text + el.value.slice(end);
    el.focus();
    const pos = start + text.length;
    el.setSelectionRange(pos, pos);
  }

  SLX.views['student/post/:id'] = function (params) {
    const id = params.id;
    const p = findPost(id);
    if (!p) {
      return `<div class="so-page">${soHead('帖子详情')}${soEmpty('帖子不存在或已删除', '', '返回圈子', 'student/community')}</div>`;
    }
    const liked = !!state.liked[p.id];
    const starred = isStar(p.id);
    const followed = isFollowing(p.author);
    const seed = commentBaseList(id);
    const mine = addedComments(id);
    const tags = p.tags && p.tags.length ? p.tags : ['留学', '英国', '美国'];
    const gallery = postGallery(p);
    const pendingImgs = (SLX.tmp.cmImgs && SLX.tmp.cmImgs[id]) || [];
    return `
    <div class="so-post-detail">
      <div class="so-pd-nav">
        <button class="so-back" onclick="SLX.back()" aria-label="返回">${icon('back', 24)}</button>
        ${ava(p.author, 'sm', p.avatarColor || '#C9D6E8', p.avatarImg)}
        <b class="so-pd-name">${esc(p.author)}</b>
        <button class="so-follow ${followed ? 'done' : ''}" data-author="${esc(p.author)}"
          onclick="SLX.toggleFollow(this.getAttribute('data-author'),this)">${followed ? '已关注' : '关注'}</button>
        <button class="so-pd-share" onclick="SLX.soSharePost('${esc(p.id)}')" aria-label="分享">${soIcon('share', 24)}</button>
      </div>
      <div class="so-pd-cover so-pd-gallery">
        ${gallery.map((src) => `<img src="${img(src)}" alt="" loading="lazy">`).join('')}
      </div>
      <div class="so-pd-dots">${gallery.map((_, i) => `<i class="${i === 0 ? 'on' : ''}"></i>`).join('')}</div>
      <div class="so-pd-bd">
        <h1>${esc(p.title)}</h1>
        <div class="so-pd-body">
          ${esc(p.body || p.text || ('你是否向往着去国外感受不一样的教育氛围，拓宽自己的视野呢？' + p.title)).replace(/\n/g, '<br>')}
          <div class="so-pd-tags">${tags.map((t) => `<a class="so-hash" onclick="SLX.goTopic('${esc(t)}')">#${esc(t)}</a>`).join(' ')}</div>
        </div>
        <div class="so-pd-date">发布于${esc(p.date || '01-18')} ${esc(p.location || '山东')}</div>
      </div>

      <div class="so-pd-comments">
        <div class="so-pd-cm-title">共<span data-comment-count="${esc(p.id)}">${commentCount(p)}</span>条评论</div>
        <div class="so-pd-composer">
          ${ava(D.me.name, 'sm', '#C9D6E8')}
          <div class="so-pd-composer-pill" onclick="SLX.focusComment()">
            ${soIcon('pen', 18)}<span>说点什么…</span>
            <span class="so-pd-cm-acts" onclick="event.stopPropagation()">
              <button onclick="SLX.soCommentAt()" aria-label="@用户">${soIcon('at', 20)}</button>
              <button onclick="SLX.soCommentEmoji()" aria-label="表情">${soIcon('smile', 20)}</button>
              <button onclick="SLX.soCommentImg('${esc(p.id)}')" aria-label="图片">${soIcon('image', 20)}</button>
            </span>
          </div>
        </div>
        <div id="so-cm-pending" class="so-cm-pending"></div>
        <div id="so-comment-list">
          ${seed.map((c, i) => commentHTML(id, c, i, false)).join('')}
          ${mine.map((c, i) => commentHTML(id, c, seed.length + i, true)).join('')}
        </div>
      </div>

      <div class="so-pd-bar">
        <div class="so-pd-input">${soIcon('pen', 18)}<input id="comment-input" placeholder="说点什么…" onkeydown="if(event.key==='Enter')SLX.sendComment('${esc(p.id)}')"></div>
        <button class="so-pd-act so-like-btn ${liked ? 'on' : ''}" data-pid="${esc(p.id)}" data-size="22" onclick="SLX.toggleLike(this.getAttribute('data-pid'))">
          ${likeSVG(liked, 22)}<b>${postLikes(p)}</b>
        </button>
        <button class="so-pd-act" onclick="SLX.focusComment()">${icon('chat', 22)}<b data-comment-count="${esc(p.id)}">${commentCount(p)}</b></button>
        <button class="so-pd-act so-star-btn ${starred ? 'on' : ''}" data-star-pid="${esc(p.id)}" data-size="22" onclick="SLX.toggleStar(this.getAttribute('data-star-pid'))">
          ${starred ? iconFill('star', 22) : icon('star', 22)}<b>${starCount(p)}</b>
        </button>
      </div>
    </div>`;
  };

  SLX.soSharePost = function (pid) {
    const p = findPost(pid);
    sheet({
      title: '分享动态',
      items: [
        { label: '复制链接', desc: p ? p.title : '', onClick: function () { copy(location.href, '帖子链接已复制'); } },
        { label: '分享给微信好友', onClick: function () { copy(location.href, '链接已复制，快去分享给好友吧'); } },
        { label: '分享到朋友圈', onClick: function () { copy(location.href, '链接已复制，可粘贴到朋友圈'); } },
        { label: '举报该动态', danger: true, onClick: function () { toastOk('举报已提交，审核人员会尽快处理'); } }
      ]
    });
  };

  /* ================= 发帖 ================= */
  const SO_PUB_TAGS = ['留学新规', '留学政策一目了然', '留学学校推荐', '费用最低', '留学准备', '相关专业', '兴趣爱好', '八卦吐槽'];
  const SO_PUB_PLACES = ['任城区人民政府', '任城湿地公园', '龙贵购物广场', '永旺佳世客购物广场', '济宁万达广场'];
  const SO_FRIENDS = ['张小花', '张晓华', '学历提升刘老师', 'Allen学长', '牛津学姐', '新国立申请er'];
  const SO_PICK_IMGS = ['ex-photo-glass', 'ex-photo-red', 'ex-campus-clean', 'ex-offer-grad1', 'so-post-cover', 'tc-feed-photo'];

  function defaultDraft() {
    return { title: '', text: '', tag: '留学新规', imgs: ['ex-photo-glass'], at: [], location: '', long: false, ts: Date.now() };
  }
  function hydrateDraft() {
    if (SLX.tmp.draftHydrated) return;
    const d = state.draftPost;
    if (d && (d.title || d.text)) {
      SLX.tmp.newTitle = d.title || '';
      SLX.tmp.newText = d.text || '';
      SLX.tmp.newTag = d.tag || '留学新规';
      SLX.tmp.newImgs = d.imgs && d.imgs.length ? d.imgs.slice() : [];
      SLX.tmp.newAt = d.at || [];
      SLX.tmp.newLocation = d.location || '';
      SLX.tmp.longMode = !!d.long;
      SLX.tmp.draftId = d.id;
      SLX.tmp.draftRestored = true;
    } else {
      SLX.tmp.newTitle = '';
      SLX.tmp.newText = '';
      SLX.tmp.newTag = '留学新规';
      SLX.tmp.newImgs = ['ex-photo-glass'];
      SLX.tmp.newAt = [];
      SLX.tmp.newLocation = '';
      SLX.tmp.longMode = false;
      SLX.tmp.draftId = null;
      SLX.tmp.draftRestored = false;
    }
    SLX.tmp.draftHydrated = true;
  }

  SLX.setNewTag = function (t) { SLX.tmp.newTag = t; SLX.render(); };
  SLX.onNewTitle = function (v) { SLX.tmp.newTitle = v; };
  SLX.onNewText = function (v) { SLX.tmp.newText = v; };
  SLX.toggleLong = function () { SLX.tmp.longMode = !SLX.tmp.longMode; SLX.render(); };
  SLX.removeNewImg = function (i) {
    const arr = SLX.tmp.newImgs || [];
    arr.splice(i, 1);
    SLX.render();
  };
  SLX.removeAt = function (i) {
    (SLX.tmp.newAt || []).splice(i, 1);
    SLX.render();
  };

  function openImgPicker(onPick, max, selected) {
    max = max || 9;
    const chosen = (selected || SLX.tmp.newImgs || []).slice(0, max);
    const wrap = modal(`
      <div class="so-picker">
        <div class="so-picker-h"><b>选择图片（最多 ${max} 张）</b><button class="so-picker-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="so-picker-grid">
          ${SO_PICK_IMGS.map((k) => `
            <button type="button" class="so-picker-item" data-k="${esc(k)}">
              <img src="${img(k)}" alt="">
              <i class="so-picker-check">${iconFill('check', 14)}</i>
            </button>`).join('')}
        </div>
        <div class="so-picker-foot">
          <span class="so-picker-count">已选 <b id="so-picker-n">${chosen.length}</b>/${max}</span>
          <button class="so-btn-y so-sm" id="so-picker-ok">确定</button>
        </div>
      </div>`, { sheet: true });
    wrap.querySelectorAll('.so-picker-item').forEach((el) => {
      el.classList.toggle('on', chosen.indexOf(el.getAttribute('data-k')) >= 0);
      el.onclick = function () {
        const k = el.getAttribute('data-k');
        const i = chosen.indexOf(k);
        if (i >= 0) { chosen.splice(i, 1); el.classList.remove('on'); }
        else {
          if (chosen.length >= max) { toastErr('最多选择 ' + max + ' 张图片'); return; }
          chosen.push(k); el.classList.add('on');
        }
        const n = wrap.querySelector('#so-picker-n');
        if (n) n.textContent = chosen.length;
      };
    });
    wrap.querySelector('#so-picker-ok').onclick = function () {
      closeModal();
      if (onPick) onPick(chosen);
    };
  }
  SLX.soOpenImgPicker = function () {
    openImgPicker((keys) => { SLX.tmp.newImgs = keys; SLX.render(); }, 9);
  };

  SLX.soOpenAt = function () {
    SLX.sheet({
      title: '选择要 @ 的用户',
      items: SO_FRIENDS.map((n) => ({
        label: n,
        onClick: function () {
          const ta = document.getElementById('pn-text');
          const insert = '@' + n + ' ';
          if (ta) insertAtCursor(ta, insert);
          SLX.tmp.newText = ta ? ta.value : (SLX.tmp.newText || '') + insert;
          SLX.tmp.newAt = SLX.tmp.newAt || [];
          if (SLX.tmp.newAt.indexOf(n) < 0) SLX.tmp.newAt.push(n);
          SLX.render();
          const el = document.getElementById('pn-text');
          if (el) { el.focus(); el.setSelectionRange(el.value.length, el.value.length); }
        }
      }))
    });
  };

  SLX.soOpenTopicPicker = function () {
    const items = SO_TOPICS.map((t) => ({
      label: '#' + t.name,
      desc: t.dynamics + ' 动态',
      active: SLX.tmp.newTag === t.name,
      onClick: function () {
        SLX.tmp.newTag = t.name;
        const ta = document.getElementById('pn-text');
        if (ta && ta.value.indexOf('#' + t.name) < 0) {
          insertAtCursor(ta, '#' + t.name + ' ');
          SLX.tmp.newText = ta.value;
        }
        SLX.render();
      }
    }));
    items.push({ label: '选择其他话题标签', onClick: function () {
      SLX.sheet({ title: '热门标签', items: SO_PUB_TAGS.map((t) => ({ label: '#' + t, onClick: function () { SLX.setNewTag(t); } })) });
    } });
    SLX.sheet({ title: '选择话题', items: items });
  };

  SLX.soOpenLocation = function () {
    const places = SO_PUB_PLACES.concat([(state.city || '济宁') + '市']);
    SLX.sheet({
      title: '标记地点',
      items: places.map((p) => ({
        label: p, active: SLX.tmp.newLocation === p,
        onClick: function () { SLX.tmp.newLocation = p; SLX.render(); }
      }))
    });
  };

  function buildDraft() {
    return {
      id: SLX.tmp.draftId || ('d' + Date.now()),
      title: (SLX.tmp.newTitle || '').trim(),
      text: (SLX.tmp.newText || '').trim(),
      tag: SLX.tmp.newTag || '',
      imgs: (SLX.tmp.newImgs || []).slice(),
      at: (SLX.tmp.newAt || []).slice(),
      location: SLX.tmp.newLocation || '',
      long: !!SLX.tmp.longMode,
      updatedAt: Date.now()
    };
  }
  SLX.soSaveDraft = function () {
    const d = buildDraft();
    if (!d.title && !d.text) { toastErr('草稿内容为空，先写点什么吧'); return; }
    SLX.tmp.draftId = d.id;
    state.draftPost = d;
    state.drafts = state.drafts || [];
    const i = state.drafts.findIndex((x) => x.id === d.id);
    if (i >= 0) state.drafts[i] = d; else state.drafts.unshift(d);
    save();
    toastOk('草稿已保存');
  };

  SLX.soOpenDrafts = function () {
    const drafts = state.drafts || [];
    if (!drafts.length) {
      modal(`<div class="so-draft-box">
        <div class="so-draft-box-h"><b>草稿箱</b><button class="so-picker-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        ${emptyHTML({ icon: 'doc', title: '暂无草稿', desc: '编辑中的内容可以先存为草稿，下次继续' })}
      </div>`, { sheet: true });
      return;
    }
    const wrap = modal(`
      <div class="so-draft-box">
        <div class="so-draft-box-h"><b>草稿箱（${drafts.length}）</b><button class="so-picker-x" onclick="SLX.closeModal()">${icon('close', 18)}</button></div>
        <div class="so-draft-list" id="so-draft-list">
          ${drafts.map((d) => `
            <div class="so-draft-item" data-id="${esc(d.id)}">
              <div class="so-draft-main" onclick="SLX.soRestoreDraft(this)">
                <b class="ellipsis">${esc(d.title || '未命名动态')}</b>
                <p class="ellipsis">${esc((d.text || '').slice(0, 60) || '（无正文）')}</p>
                <span>${d.updatedAt ? new Date(d.updatedAt).toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' }) : ''} · ${d.tag ? '#' + esc(d.tag) : '未选话题'}</span>
              </div>
              <div class="so-draft-acts">
                <button class="so-draft-restore" data-id="${esc(d.id)}" onclick="SLX.soRestoreDraftById(this)">恢复</button>
                <button class="so-draft-del" data-id="${esc(d.id)}" onclick="SLX.soDeleteDraft(this)">删除</button>
              </div>
            </div>`).join('')}
        </div>
      </div>`, { sheet: true });
  };
  SLX.soRestoreDraft = function (el) {
    const id = el.closest('.so-draft-item').getAttribute('data-id');
    SLX.soRestoreDraftById(document.querySelector('.so-draft-restore[data-id="' + id + '"]'));
  };
  SLX.soRestoreDraftById = function (btn) {
    const id = btn.getAttribute('data-id');
    const d = (state.drafts || []).find((x) => x.id === id);
    if (!d) return;
    SLX.tmp.draftId = d.id;
    SLX.tmp.newTitle = d.title || '';
    SLX.tmp.newText = d.text || '';
    SLX.tmp.newTag = d.tag || '留学新规';
    SLX.tmp.newImgs = d.imgs || [];
    SLX.tmp.newAt = d.at || [];
    SLX.tmp.newLocation = d.location || '';
    SLX.tmp.longMode = !!d.long;
    SLX.tmp.draftHydrated = true;
    closeModal();
    SLX.render();
    toastOk('草稿已恢复');
  };
  SLX.soDeleteDraft = function (btn) {
    const id = btn.getAttribute('data-id');
    confirm({
      title: '删除草稿', text: '确定删除这条草稿吗？删除后无法恢复。',
      okText: '删除', cancelText: '取消', danger: true,
      onOk: function () {
        state.drafts = (state.drafts || []).filter((x) => x.id !== id);
        if (state.draftPost && state.draftPost.id === id) state.draftPost = null;
        if (SLX.tmp.draftId === id) SLX.tmp.draftId = null;
        save();
        closeModal();
        toastOk('草稿已删除');
        SLX.soOpenDrafts();
      }
    });
  };

  SLX.publishPost = async function (btn) {
    const title = (SLX.tmp.newTitle || '').trim();
    const text = (SLX.tmp.newText || '').trim();
    if (!title) {
      toastErr('请填写帖子标题');
      const el = document.getElementById('pn-title');
      if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); el.focus(); }
      return;
    }
    if (!text) {
      toastErr('请填写帖子正文');
      const el = document.getElementById('pn-text');
      if (el) { el.classList.remove('shake'); void el.offsetWidth; el.classList.add('shake'); el.focus(); }
      return;
    }
    if (btn) { btn.disabled = true; btn.textContent = '发布中…'; }
    await delay(550);
    const tag = SLX.tmp.newTag || '留学新规';
    const imgs = (SLX.tmp.newImgs || []).slice();
    const p = {
      id: 'pe' + Date.now(),
      ts: Date.now(),
      author: D.me.name, avatar: D.me.avatar, avatarColor: '#C9D6E8',
      time: '刚刚', date: nowMD(),
      title: title, body: text, text: text,
      likes: 0, comments: 0, stars: 0,
      tag: tag, tags: [tag], topic: SLX.tmp.presetTopic || tag,
      cover: imgs[0] || SO_COVER, imgs: imgs.length ? imgs : [SO_COVER],
      location: SLX.tmp.newLocation || (state.city || '济宁'),
      city: state.city || '济宁',
      at: SLX.tmp.newAt || []
    };
    state.postsExtra = state.postsExtra || [];
    state.postsExtra.unshift(p);
    // 发布成功：清空当前草稿
    const draftId = SLX.tmp.draftId;
    state.draftPost = null;
    if (draftId) state.drafts = (state.drafts || []).filter((x) => x.id !== draftId);
    save();
    SLX.tmp.newTitle = ''; SLX.tmp.newText = ''; SLX.tmp.newTag = '留学新规';
    SLX.tmp.newImgs = ['ex-photo-glass']; SLX.tmp.newAt = []; SLX.tmp.newLocation = '';
    SLX.tmp.longMode = false; SLX.tmp.draftId = null; SLX.tmp.draftHydrated = true;
    SLX.tmp.presetTopic = null; SLX.tmp.soTab = '发现';
    toastOk('发布成功');
    go('student/community');
  };

  SLX.views['student/post-new'] = function () {
    hydrateDraft();
    const title = SLX.tmp.newTitle || '';
    const text = SLX.tmp.newText || '';
    const imgs = SLX.tmp.newImgs || [];
    const at = SLX.tmp.newAt || [];
    const restored = SLX.tmp.draftRestored && state.draftPost;
    return `
    <div class="so-page so-publish">
      ${soHead('发布动态')}
      ${restored ? `
        <div class="so-draft-banner">
          <span>已恢复上次未发布的草稿</span>
          <button onclick="SLX.soDiscardDraft()">放弃草稿</button>
        </div>` : ''}
      <div class="so-pub-imgs">
        ${imgs.map((k, i) => `
        <div class="so-pub-thumb">
          <img src="${img(k)}" alt="">
          <button class="so-pub-x" aria-label="删除图片" onclick="SLX.removeNewImg(${i})">${icon('close', 14)}</button>
        </div>`).join('')}
        ${imgs.length < 9 ? `<button class="so-pub-add" onclick="SLX.soOpenImgPicker()" aria-label="添加图片">${icon('plus', 28)}</button>` : ''}
      </div>
      <div class="so-pub-title-wrap">
        <input id="pn-title" class="so-pub-title" maxlength="40" placeholder="用你的标题吸引更多人关注吧～" value="${esc(title)}" oninput="SLX.onNewTitle(this.value)">
        <span class="so-pub-count">${title.length}/40</span>
      </div>
      <textarea id="pn-text" class="so-pub-text ${SLX.tmp.longMode ? 'long' : ''}" rows="${SLX.tmp.longMode ? 14 : 8}" maxlength="2000"
        placeholder="发布动态，一起分享留学相关的事情吧！&#10;留学准备&#10;相关专业&#10;兴趣爱好&#10;八卦吐槽&#10;…"
        oninput="SLX.onNewText(this.value)">${esc(text)}</textarea>
      <div class="so-pub-count-line"><span>${text.length}/2000</span>${SLX.tmp.longMode ? '<em>长文模式</em>' : ''}</div>

      ${at.length ? `<div class="so-pub-at-row">${at.map((n, i) => `<span class="so-at-chip">@${esc(n)}<button onclick="SLX.removeAt(${i})">${icon('close', 11)}</button></span>`).join('')}</div>` : ''}

      <div class="so-pub-tags so-chip-scroll">
        ${SO_PUB_TAGS.map((t) => `<button class="so-hash-chip ${SLX.tmp.newTag === t ? 'on' : ''}" onclick="SLX.setNewTag('${t}')">#${t}</button>`).join('')}
      </div>
      <div class="so-pub-tools">
        <button class="so-tool" onclick="SLX.soOpenTopicPicker()">${soIcon('at', 20)} 话题</button>
        <button class="so-tool" onclick="SLX.soOpenAt()">${soIcon('at', 20)} @用户</button>
        <button class="so-tool ${SLX.tmp.longMode ? 'on' : ''}" onclick="SLX.toggleLong()">${soIcon('doccheck', 20)} 长文</button>
      </div>
      <div class="so-pub-loc">
        <div class="so-pub-loc-h"><span>${soIcon('location', 20)} 标记地点${SLX.tmp.newLocation ? '<em class="so-loc-picked">' + esc(SLX.tmp.newLocation) + '</em>' : ''}</span>${icon('right', 18)}</div>
        <div class="so-chip-scroll so-pub-loc-chips">
          ${SO_PUB_PLACES.map((p) => `<button class="so-chip ${SLX.tmp.newLocation === p ? 'on' : ''}" onclick="SLX.soPickLoc('${esc(p)}')">${p}</button>`).join('')}
          <button class="so-chip" onclick="SLX.soOpenLocation()">更多地点</button>
        </div>
      </div>
      <div class="so-pub-bar">
        <button class="so-draft" onclick="SLX.soSaveDraft()">${soIcon('doccheck', 24)}<span>存草稿</span></button>
        <button class="so-draft" id="so-open-drafts" onclick="SLX.soOpenDrafts()">${soIcon('box', 24)}<span>草稿箱${(state.drafts || []).length ? '(' + state.drafts.length + ')' : ''}</span></button>
        <button class="so-btn-y so-pub-submit" id="pn-submit" onclick="SLX.publishPost(this)">发布动态</button>
      </div>
    </div>`;
  };
  SLX.soPickLoc = function (p) { SLX.tmp.newLocation = (SLX.tmp.newLocation === p ? '' : p); SLX.render(); };
  SLX.soDiscardDraft = function () {
    confirm({
      title: '放弃草稿', text: '放弃后当前编辑内容将被清空，确定继续吗？',
      okText: '放弃', cancelText: '再想想', danger: true,
      onOk: function () {
        state.draftPost = null;
        if (SLX.tmp.draftId) state.drafts = (state.drafts || []).filter((x) => x.id !== SLX.tmp.draftId);
        save();
        SLX.tmp.newTitle = ''; SLX.tmp.newText = ''; SLX.tmp.newImgs = ['ex-photo-glass'];
        SLX.tmp.newAt = []; SLX.tmp.newLocation = ''; SLX.tmp.newTag = '留学新规';
        SLX.tmp.longMode = false; SLX.tmp.draftId = null; SLX.tmp.draftRestored = false;
        SLX.render();
      }
    });
  };

  /* 共享给 views-social-me.js（我的/消息/AI/翻译）——名字与签名保持不变 */
  SLX.so = {
    SO_POSTS: SO_POSTS,
    SO_COMMENTS: SO_COMMENTS,
    SO_TOPICS: SO_TOPICS,
    allFeed: allFeed,
    postLikes: postLikes,
    commentCount: commentCount,
    isStar: isStar,
    nowHM: nowHM,
    ava: ava,
    soEmpty: soEmpty,
    soHead: soHead,
    soIcon: soIcon
  };
})();
