/* 闪留学 H5 · 全站 mock 数据（与 PRD-001-app / PDD-001 口径一致，仅演示用） */
window.SLX_DATA = {
  me: { name: '林小满', avatar: '满', school: '浙江大学 · 大三', target: '美国 · 英国 · 新加坡', major: '计算机科学', gpa: '3.82 / 4.0', ielts: '7.0' },
  teacher: { name: '陈墨老师', avatar: '陈', title: '哈佛前招生官 · 资深留学规划师', years: '11年', rate: '96%', students: 128, rating: '4.9' },

  countries: ['全部', '美国', '英国', '新加坡', '澳大利亚', '加拿大', '中国香港'],
  tags: ['全部', '美国常春藤', '英国G5', '排名TOP10', '奖学金', '免雅思', '滚动录取'],

  universities: [
    { id: 'u1', name: '哈佛大学', en: 'Harvard University', country: '美国', city: '剑桥市 · 马萨诸塞州', qs: 4, type: '私立', founded: '1636', rate: '3.6%', students: '21,000', tags: ['美国常春藤', '排名TOP10', '奖学金'], color: 'linear-gradient(135deg,#A51C30,#C8102E)', intro: '哈佛大学是一所享誉世界的私立研究型大学，常春藤盟校成员，共培养出 160 余位诺贝尔奖得主。哈佛学院以通识教育著称，学生可在 50 余个专业方向中自由探索。', majors: ['m1', 'm2', 'm5'], tuition: '约 $59,000 / 年', deadline: 'RD: 2026-01-01', stats: { applied: 3859, offers: 312, rate: '8.1%' } },
    { id: 'u2', name: '麻省理工学院', en: 'MIT', country: '美国', city: '剑桥市 · 马萨诸塞州', qs: 1, type: '私立', founded: '1861', rate: '4.8%', students: '11,800', tags: ['美国常春藤', '排名TOP10', '奖学金'], color: 'linear-gradient(135deg,#0C2340,#A31F34)', intro: 'MIT 是全球理工科教育的巅峰，在工程、计算机、物理与经济领域持续领先，强调动手实践与跨学科协作。', majors: ['m1', 'm2'], tuition: '约 $60,150 / 年', deadline: 'EA: 2026-01-01', stats: { applied: 2204, offers: 288, rate: '13.1%' } },
    { id: 'u3', name: '牛津大学', en: 'University of Oxford', country: '英国', city: '牛津郡', qs: 3, type: '公立', founded: '1096', rate: '17.5%', students: '26,000', tags: ['英国G5', '排名TOP10', '奖学金'], color: 'linear-gradient(135deg,#002147,#1D3A6E)', intro: '牛津大学是英语世界中最古老的大学，采用学院导师制，人文社科与基础学科研究居世界前列。', majors: ['m2', 'm3', 'm4'], tuition: '约 £41,500 / 年', deadline: 'UCAS: 2026-01-15', stats: { applied: 1860, offers: 242, rate: '13.0%' } },
    { id: 'u4', name: '斯坦福大学', en: 'Stanford University', country: '美国', city: '斯坦福 · 加利福尼亚州', qs: 6, type: '私立', founded: '1885', rate: '3.9%', students: '17,200', tags: ['排名TOP10', '奖学金'], color: 'linear-gradient(135deg,#8C1515,#B83A2E)', intro: '斯坦福大学位于硅谷腹地，计算机、商科、工程与创业教育世界闻名，校园被誉为“大学中的公园”。', majors: ['m1', 'm2', 'm5'], tuition: '约 $62,484 / 年', deadline: 'RD: 2026-01-05', stats: { applied: 1602, offers: 216, rate: '13.5%' } },
    { id: 'u5', name: '新加坡国立大学', en: 'National University of Singapore', country: '新加坡', city: '新加坡 · 肯特岗', qs: 8, type: '公立', founded: '1905', rate: '6.4%', students: '40,000', tags: ['排名TOP10', '奖学金', '滚动录取'], color: 'linear-gradient(135deg,#003D7C,#EF7C00)', intro: '新加坡国立大学是亚洲排名领先的综合性大学，工程、商科、计算机与公共政策学科实力突出，国际化程度高。', majors: ['m1', 'm2'], tuition: '约 S$38,000 / 年', deadline: '滚动录取', stats: { applied: 980, offers: 145, rate: '14.8%' } },
    { id: 'u6', name: '范德堡大学', en: 'Vanderbilt University', country: '美国', city: '纳什维尔 · 田纳西州', qs: 248, type: '私立', founded: '1873', rate: '6.7%', students: '13,200', tags: ['美国常春藤', '奖学金'], color: 'linear-gradient(135deg,#1C1C1C,#CFAE47)', intro: '范德堡大学被誉为“南方常春藤”，教育与人文学院、工程学院与商学院口碑卓著，师生比高达 1:7。', majors: ['m3', 'm4'], tuition: '约 $63,946 / 年', deadline: 'RD: 2026-01-01', stats: { applied: 1260, offers: 168, rate: '13.3%' } },
    { id: 'u7', name: '悉尼大学', en: 'The University of Sydney', country: '澳大利亚', city: '悉尼 · 新南威尔士州', qs: 18, type: '公立', founded: '1850', rate: '24%', students: '46,000', tags: ['免雅思', '滚动录取'], color: 'linear-gradient(135deg,#012D5A,#E64626)', intro: '悉尼大学是澳大利亚第一所大学，医学、法学、商科与建筑学实力雄厚，允许以高考成绩直接申请本科。', majors: ['m2', 'm3', 'm5'], tuition: '约 A$56,000 / 年', deadline: '滚动录取', stats: { applied: 1210, offers: 402, rate: '33.2%' } },
    { id: 'u8', name: '多伦多大学', en: 'University of Toronto', country: '加拿大', city: '多伦多 · 安大略省', qs: 25, type: '公立', founded: '1827', rate: '27%', students: '97,000', tags: ['奖学金', '滚动录取'], color: 'linear-gradient(135deg,#00204E,#0F6FC6)', intro: '多伦多大学是加拿大规模最大的研究型大学，人工智能、医学、商科与计算机专业在全球具有高影响力。', majors: ['m1', 'm2'], tuition: '约 C$61,000 / 年', deadline: '2026-01-15', stats: { applied: 860, offers: 240, rate: '27.9%' } }
  ],

  rankings: {
    qs2026: [
      { rank: 1, uid: 'u2', label: 'QS 2026 世界大学排名', score: '100.0' },
      { rank: 2, uid: 'u1', label: 'QS 2026 世界大学排名', score: '98.6' },
      { rank: 3, uid: 'u3', label: 'QS 2026 世界大学排名', score: '97.4' },
      { rank: 4, uid: 'u4', label: 'QS 2026 世界大学排名', score: '96.2' },
      { rank: 5, uid: 'u5', label: 'QS 2026 世界大学排名', score: '94.1' },
      { rank: 6, uid: 'u7', label: 'QS 2026 世界大学排名', score: '90.3' },
      { rank: 7, uid: 'u8', label: 'QS 2026 世界大学排名', score: '86.7' }
    ]
  },

  majors: [
    { id: 'm1', name: '计算机科学', en: 'Computer Science', field: '计算机与信息', hot: '98', color: '#1A1A1A', intro: '研究算法、系统、人工智能与软件工程，是近年申请竞争最激烈的方向之一。', schools: ['u1', 'u2', 'u4', 'u5', 'u8'], cases: ['c1', 'c2'] },
    { id: 'm2', name: '金融学', en: 'Finance', field: '商科', hot: '91', color: '#FFF202', intro: '涵盖公司金融、投资、资产定价与金融科技，就业面向投行、咨询与资管。', schools: ['u1', 'u2', 'u4', 'u7', 'u8'], cases: ['c2', 'c3'] },
    { id: 'm3', name: '教育学', en: 'Education', field: '人文社科', hot: '76', color: '#2EC2C8', intro: '关注学习理论、课程设计、教育政策与心理测量等，适合从事教学或教育研究。', schools: ['u3', 'u6', 'u7'], cases: ['c4'] },
    { id: 'm4', name: '心理学', en: 'Psychology', field: '人文社科', hot: '82', color: '#8946EA', intro: '研究人类认知、情绪与行为，涵盖临床心理学、认知神经科学与发展与教育心理。', schools: ['u3', 'u6', 'u1'], cases: ['c4'] },
    { id: 'm5', name: '数字媒体与设计', en: 'Digital Media & Design', field: '艺术设计', hot: '70', color: '#FF682C', intro: '融合交互设计、视觉叙事与技术实现，面向产品设计、新媒体与创意科技岗位。', schools: ['u1', 'u4', 'u7'], cases: ['c1'] }
  ],

  cases: [
    { id: 'c1', name: '双非逆袭哈佛 CS + 奖学金', school: '某211高校 · 计算机', gpa: '3.7/4.0', lang: 'TOEFL 108', offer: '哈佛大学 计算机科学', year: '2025 Fall', desc: '大二开始规划科研与实习，小闪 AI 定制科研路径，最终拿到哈佛 DCG 录取与 $20,000 奖学金。', uid: 'u1' },
    { id: 'c2', name: '斯坦福金融工程录取', school: '985高校 · 金融', gpa: '3.9/4.0', lang: 'GRE 332', offer: '斯坦福大学 金融学', year: '2025 Fall', desc: '三段投行实习 + 量化研究项目，文书突出跨学科背景，获多所顶尖商科录取。', uid: 'u4' },
    { id: 'c3', name: '港本转学牛津 PPE', school: '港校本科 · 社会科学', gpa: '3.8/4.0', lang: 'IELTS 8.0', offer: '牛津大学 PPE', year: '2025 Spring', desc: '通过小闪名校导师 1 对 1 打磨书写与面试，顺利通过牛津笔面试。', uid: 'u3' },
    { id: 'c4', name: '范德堡教育学全奖博士', school: '师范院校 · 教育学', gpa: '3.85/4.0', lang: 'TOEFL 112', offer: '范德堡大学 教育学', year: '2024 Fall', desc: '科研助理 + 两篇一作论文，导师套磁助力全奖录取。', uid: 'u6' }
  ],

  projects: [
    { id: 'p1', name: '哈佛大学 2026 暑期科研营', school: '哈佛大学', type: '夏校', deadline: '2026-03-15', duration: '4 周', price: '¥49,800', seats: '余 8 席', desc: '跟随哈佛教授完成一个独立研究项目，收获教授推荐信与结业证书。', uid: 'u1' },
    { id: 'p2', name: '牛津大学 PPE 暑期课程', school: '牛津大学', type: '暑期课程', deadline: '2026-04-30', duration: '2 周', price: '¥32,600', seats: '余 12 席', desc: '在牛津校内体验导师制小班授课，含写作与公开演讲训练。', uid: 'u3' },
    { id: 'p3', name: '新加坡国立大学 2026 春季直录', school: '新加坡国立大学', type: '本科直录', deadline: '2026-02-28', duration: '3 个月', price: '¥19,900', seats: '余 5 席', desc: '面向高二/高三学生的新国立本科申请直录项目，含面试辅导与签证支持。', uid: 'u5' },
    { id: 'p4', name: '多伦多大学 学分转化项目', school: '多伦多大学', type: '学分项目', deadline: '2026-05-10', duration: '1 学期', price: '¥26,800', seats: '余 20 席', desc: '在校本科生修读学分课程，可转回本校学分，助力转学与申请背景提升。', uid: 'u8' }
  ],

  teachers: [
    { id: 't1', name: '陈墨', title: '哈佛前招生官', school: '哈佛大学 教育学硕士', years: '11 年', rate: '96%', served: '428 人', rating: '4.9', tags: ['本科申请', '美国常春藤', '文书'], color: '#FFF202', intro: '曾任哈佛大学本科录取委员会评审，深谙美国顶尖院校录取逻辑，擅长整体申请策略与文书打磨。', slots: ['今天 18:00', '明天 10:00', '明天 15:30', '周四 14:00'] },
    { id: 't2', name: '林知夏', title: '牛津大学 PPE 硕士', school: '牛津大学 PPE', years: '7 年', rate: '94%', served: '312 人', rating: '4.8', tags: ['英国G5', '笔试面试', '人文社科'], color: '#2EC2C8', intro: '专注英国 G5 申请，尤其擅长牛剑笔试 TSA/LNAT 与面试模拟训练。', slots: ['今天 20:00', '明天 11:00', '周三 16:00'] },
    { id: 't3', name: '周远', title: '斯坦福大学 CS 博士', school: '斯坦福大学 计算机科学博士', years: '9 年', rate: '95%', served: '286 人', rating: '4.9', tags: ['计算机', '科研规划', '奖学金'], color: '#8946EA', intro: '曾在 Google Research 实习，指导学生发表顶会论文并拿到全奖博士录取。', slots: ['明天 09:30', '明天 14:00', '周四 19:00'] },
    { id: 't4', name: '苏婉', title: '新加坡国立大学前招生官', school: '新加坡国立大学 公共政策硕士', years: '6 年', rate: '93%', served: '204 人', rating: '4.8', tags: ['亚洲申请', '新加坡', '本科直录'], color: '#FF682C', intro: '熟悉新加坡与香港院校招生流程，擅长本科直录与奖学金申请。', slots: ['今天 19:00', '周三 10:30', '周五 15:00'] }
  ],

  lectures: [
    { id: 'l1', name: '2026 申请季：美国本科文书趋势解读', speaker: '陈墨', time: '2026-01-08 20:00', viewers: '1,284', tag: '直播', uid: 'u1' },
    { id: 'l2', name: 'CS 科研入门：如何写出第一篇顶会论文', speaker: '周远', time: '2026-01-12 19:30', viewers: '860', tag: '直播', uid: 'u4' },
    { id: 'l3', name: '牛剑面试真题拆解与模拟', speaker: '林知夏', time: '2026-01-15 20:00', viewers: '642', tag: '回放', uid: 'u3' },
    { id: 'l4', name: '新加坡留学申请与生活全攻略', speaker: '苏婉', time: '2026-01-18 19:00', viewers: '510', tag: '直播', uid: 'u5' }
  ],

  posts: [
    { id: 'po1', author: '小鹿同学', avatar: '鹿', time: '2 小时前', tag: '美国大学', title: '哈佛和 MIT 同时录了我，怎么选？', text: '拿到了两所梦校的 offer，专业都是 CS。哈佛的文科氛围和资源更全，MIT 的理工和创业氛围更强，纠结中……大家怎么看？', likes: 128, comments: 46, liked: false, uid: 'u1' },
    { id: 'po2', author: '范德堡学长 Allen', avatar: 'A', time: '5 小时前', tag: '范德堡大学', title: '在范德堡读教育学的真实体验', text: '课程小而精，教授真的会记得你的名字。每天下午在 Peabody 图书馆自习，氛围超好。想申请教育方向的同学可以看看我的经验贴。', likes: 96, comments: 23, liked: false, uid: 'u6' },
    { id: 'po3', author: '牛津人', avatar: '奥', time: '昨天', tag: '英国G5', title: '牛津 PPE 面试全记录（含真题）', text: '整理了我面试的 6 道问题以及我的回答思路，希望能帮到正在准备牛剑面试的学弟学妹。', likes: 214, comments: 87, liked: false, uid: 'u3' },
    { id: 'po4', author: '新国立申请er', avatar: '新', time: '昨天', tag: '新加坡留学', title: 'NUS 春季直录时间线分享', text: '10 月准备材料，11 月递交，1 月初就收到了面试邀请，节奏很快。建议提前准备雅思和文书。', likes: 73, comments: 18, liked: false, uid: 'u5' },
    { id: 'po5', author: '科研小能手', avatar: '科', time: '3 天前', tag: '科研竞赛', title: '复盘一个小白进实验室做科研的全过程', text: '大二下鼓起勇气给教授发了邮件，面试后进组，现在已经有第一篇 working paper。不要怕被拒绝！', likes: 158, comments: 54, liked: false, uid: 'u4' }
  ],

  notifications: [
    { id: 'n1', type: '回复', title: '你的评论收到新回复', text: '范德堡学长 Allen 回复了你：可以试试先看课程设置～', time: '10:24', unread: true },
    { id: 'n2', type: '预约', title: '预约已确认', text: '你与陈墨老师 1 对 1 咨询预约成功，明天 10:00 开始，请提前进入会议室。', time: '昨天', unread: true },
    { id: 'n3', type: '系统', title: '留学规划报告已生成', text: '基于你的录取率测试结果，已为你生成专属选校方案，点击查看。', time: '昨天', unread: false },
    { id: 'n4', type: '直播', title: '讲座即将开始', text: '你预约的《2026 申请季：美国本科文书趋势解读》将于 1 月 8 日 20:00 开播。', time: '2 天前', unread: false }
  ],

  chats: [
    { id: 'ch1', name: 'AI 小闪', avatar: '闪', color: '#FFF202', last: '帮你梳理好了 3 步选校规划，快来看看吧～', time: '刚刚', unread: 1, isAI: true },
    { id: 'ch2', name: '陈墨老师', avatar: '陈', color: '#1A1A1A', last: '明天上午 10 点的咨询我这边已经准备好了。', time: '12:30', unread: 0 },
    { id: 'ch3', name: '范德堡学长 Allen', avatar: 'A', color: '#2EC2C8', last: '你也可以看看教育学院下面的项目，很适合你。', time: '昨天', unread: 0 }
  ],

  chatThreads: {
    ch1: [
      { from: 'ai', text: '你好呀，我是 AI 小闪！你的目标国家是美国、英国、新加坡，想先从哪一步开始规划呢？', time: '10:24' },
      { from: 'me', text: '你好，我的选校规划和背景提升怎么安排？', time: '10:25' },
      { from: 'ai', text: '帮你梳理好了 3 步选校规划：\n1. 先确认专业方向（推荐先用「录取率测试」测一测）；\n2. 匹配院校梯度：冲刺 3 所 + 稳妥 3 所 + 保底 2 所；\n3. 做一份科研或实习背景提升计划。点击下方「录取率测试」试试吧～', time: '10:25' }
    ],
    ch2: [
      { from: 'other', text: '你好小满，我看到你的测试结果了，背景不错。', time: '12:28' },
      { from: 'me', text: '老师好，我打算申请美英新，请问重点提升哪一块比较好？', time: '12:29' },
      { from: 'other', text: '同意。建议先补充一段科研经历，文书部分我来带你看如何写。明天上午 10 点的咨询我这边已经准备好了。', time: '12:30' }
    ],
    ch3: [
      { from: 'other', text: '欢迎来到范德堡圈子！有什么问题都可以问我。', time: '昨天' },
      { from: 'me', text: '学长你好，教育学硕士的申请难度怎么样？', time: '昨天' },
      { from: 'other', text: '你也可以看看教育学院下面的项目，很适合你。', time: '昨天' }
    ]
  },

  quickQuestions: ['我该怎么选校？', '如何提升申请背景？', '文书怎么开始写？', '奖学金怎么申请？'],

  quiz: [
    { q: '你目前的最高学历是？', opts: ['高中 / 中职', '本科在读', '本科毕业', '硕士及以上'] },
    { q: '你的目标国家 / 地区是？', opts: ['美国', '英国', '新加坡 / 中国香港', '澳大利亚 / 加拿大'] },
    { q: '你的目标专业方向是？', opts: ['计算机与工科', '商科与金融', '人文社科', '艺术与设计'] },
    { q: '你的语言成绩情况是？', opts: ['雅思 7.0 / 托福 100+', '雅思 6.0-6.5 / 托福 80+', '正在准备中', '暂时没有'] },
    { q: '你的 GPA / 在校成绩排名是？', opts: ['前 10%', '前 30%', '中等水平', '不太理想'] }
  ],

  quizResult: {
    rate: '68%', level: '冲刺 QS Top 30 很有希望',
    schools: [
      { uid: 'u1', level: '冲刺', prob: '35%' },
      { uid: 'u3', level: '稳妥', prob: '62%' },
      { uid: 'u5', level: '保底', prob: '88%' }
    ],
    advice: ['补充 1 段科研或专业相关实习', '雅思重点提升口语写作到 7.0+', '提前 3 个月准备个人陈述与推荐信']
  },

  orders: [
    { id: 'o1', name: '哈佛大学 2026 暑期科研营', status: '待支付', price: '¥49,800', time: '2026-01-08 20:00', cta: '去支付' },
    { id: 'o2', name: '资深名师 1 对 1 咨询（60 分钟）', status: '已预约', price: '¥9,900', time: '明天 10:00 · 陈墨老师', cta: '查看预约' },
    { id: 'o3', name: '学分转化项目', status: '已完成', price: '¥26,800', time: '2025-11-20', cta: '再次购买' }
  ],

  teacherData: {
    stats: { today: 6, week: 28, unread: 4 },
    students: [
      { id: 's1', name: '林小满', avatar: '满', school: '浙江大学 · 大三', target: '美国 / 英国 / 新加坡', progress: 72, stage: '背景提升', next: '明天 10:00 咨询', status: '进行中' },
      { id: 's2', name: '周子墨', avatar: '墨', school: '南京大学 · 大四', target: '美国 Top 20', progress: 45, stage: '文书初稿', next: '周五 14:00 面谈', status: '待跟进' },
      { id: 's3', name: '许清欢', avatar: '欢', school: '苏州大学 · 大二', target: '英国 G5', progress: 18, stage: '选校定位', next: '今天 18:00 沟通', status: '新学生' },
      { id: 's4', name: '顾晨', avatar: '晨', school: '中山大学 · 大三', target: '新加坡 / 香港', progress: 88, stage: '申请提交', next: '1 月 15 日截止', status: '进行中' }
    ],
    tasks: [
      { title: '待确认的预约申请', count: 2, desc: '许清欢、周子墨申请了咨询' },
      { title: '待审核的规划方案', count: 3, desc: '本周新增 3 份留学规划方案' },
      { title: '学生留言', count: 4, desc: '包含 2 条紧急消息' }
    ]
  },

  filters: {
    degree: ['全部', '本科', '硕士', '博士'],
    country: ['全部', '美国', '英国', '新加坡', '澳大利亚', '加拿大'],
    ranking: ['全部', 'QS Top 10', 'QS Top 30', 'QS Top 50'],
    fee: ['全部', '20万以下', '20-40万', '40万以上']
  }
};