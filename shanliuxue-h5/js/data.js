/* 闪留学 H5 · 全站 mock 数据（与 PRD-001-app / PDD-001 口径一致，仅演示用） */
window.SLX_DATA = {
  me: { name: '林小满', avatar: '满', school: '浙江大学 · 大三', target: '美国 · 英国 · 新加坡', major: '计算机科学', gpa: '3.82 / 4.0', ielts: '7.0' },
  teacher: { name: '陈墨老师', avatar: '陈', title: '哈佛前招生官 · 资深留学规划师', years: '11年', rate: '96%', students: 128, rating: '4.9' },

  countries: ['全部', '美国', '英国', '新加坡', '澳大利亚', '加拿大', '中国香港'],
  tags: ['全部', '美国常春藤', '英国G5', '排名TOP10', '奖学金', '免雅思', '滚动录取'],

  universities: [
    { id: 'u1', name: '哈佛大学', en: 'Harvard University', abbr: 'Harvard', country: '美国', city: '剑桥市 · 马萨诸塞州', qs: 4, type: '私立', founded: '1636', rate: '3.6%', rateNum: 3.6, students: '21,000', tags: ['美国常春藤', '排名TOP10', '奖学金'], color: 'linear-gradient(135deg,#A51C30,#C8102E)', intro: '哈佛大学是一所享誉世界的私立研究型大学，常春藤盟校成员，共培养出 160 余位诺贝尔奖得主。哈佛学院以通识教育著称，学生可在 50 余个专业方向中自由探索。', majors: ['m1', 'm2', 'm5'], tuition: '约 $59,000 / 年', feeNum: 59000, deadline: 'RD: 2026-01-01', toeflMin: 100, ieltsMin: 7.0, degrees: ['本科', '硕士', '博士'], stats: { applied: 3859, offers: 312, rate: '8.1%' } },
    { id: 'u2', name: '麻省理工学院', en: 'MIT', abbr: 'MIT', country: '美国', city: '剑桥市 · 马萨诸塞州', qs: 1, type: '私立', founded: '1861', rate: '4.8%', rateNum: 4.8, students: '11,800', tags: ['美国常春藤', '排名TOP10', '奖学金'], color: 'linear-gradient(135deg,#0C2340,#A31F34)', intro: 'MIT 是全球理工科教育的巅峰，在工程、计算机、物理与经济领域持续领先，强调动手实践与跨学科协作。', majors: ['m1', 'm2', 'm7'], tuition: '约 $60,150 / 年', feeNum: 60150, deadline: 'EA: 2026-01-01', toeflMin: 100, ieltsMin: 7.0, degrees: ['本科', '硕士', '博士'], stats: { applied: 2204, offers: 288, rate: '13.1%' } },
    { id: 'u3', name: '牛津大学', en: 'University of Oxford', abbr: 'Oxford', country: '英国', city: '牛津郡', qs: 3, type: '公立', founded: '1096', rate: '17.5%', rateNum: 17.5, students: '26,000', tags: ['英国G5', '排名TOP10', '奖学金'], color: 'linear-gradient(135deg,#002147,#1D3A6E)', intro: '牛津大学是英语世界中最古老的大学，采用学院导师制，人文社科与基础学科研究居世界前列。', majors: ['m2', 'm3', 'm4', 'm8'], tuition: '约 £41,500 / 年', feeNum: 52000, deadline: 'UCAS: 2026-01-15', toeflMin: 100, ieltsMin: 7.0, degrees: ['本科', '硕士', '博士'], stats: { applied: 1860, offers: 242, rate: '13.0%' } },
    { id: 'u4', name: '斯坦福大学', en: 'Stanford University', abbr: 'Stanford', country: '美国', city: '斯坦福 · 加利福尼亚州', qs: 6, type: '私立', founded: '1885', rate: '3.9%', rateNum: 3.9, students: '17,200', tags: ['排名TOP10', '奖学金'], color: 'linear-gradient(135deg,#8C1515,#B83A2E)', intro: '斯坦福大学位于硅谷腹地，计算机、商科、工程与创业教育世界闻名，校园被誉为“大学中的公园”。', majors: ['m1', 'm2', 'm5', 'm7'], tuition: '约 $62,484 / 年', feeNum: 62484, deadline: 'RD: 2026-01-05', toeflMin: 100, ieltsMin: 7.0, degrees: ['本科', '硕士', '博士'], stats: { applied: 1602, offers: 216, rate: '13.5%' } },
    { id: 'u5', name: '新加坡国立大学', en: 'National University of Singapore', abbr: 'NUS', country: '新加坡', city: '新加坡 · 肯特岗', qs: 8, type: '公立', founded: '1905', rate: '6.4%', rateNum: 6.4, students: '40,000', tags: ['排名TOP10', '奖学金', '滚动录取'], color: 'linear-gradient(135deg,#003D7C,#EF7C00)', intro: '新加坡国立大学是亚洲排名领先的综合性大学，工程、商科、计算机与公共政策学科实力突出，国际化程度高。', majors: ['m1', 'm2', 'm6', 'm8'], tuition: '约 S$38,000 / 年', feeNum: 28500, deadline: '滚动录取', toeflMin: 90, ieltsMin: 6.5, degrees: ['本科', '硕士', '博士'], stats: { applied: 980, offers: 145, rate: '14.8%' } },
    { id: 'u6', name: '范德堡大学', en: 'Vanderbilt University', abbr: 'Vanderbilt', country: '美国', city: '纳什维尔 · 田纳西州', qs: 248, type: '私立', founded: '1873', rate: '6.7%', rateNum: 6.7, students: '13,200', tags: ['美国常春藤', '奖学金'], color: 'linear-gradient(135deg,#1C1C1C,#CFAE47)', intro: '范德堡大学被誉为“南方常春藤”，教育与人文学院、工程学院与商学院口碑卓著，师生比高达 1:7。', majors: ['m3', 'm4', 'm5'], tuition: '约 $63,946 / 年', feeNum: 63946, deadline: 'RD: 2026-01-01', toeflMin: 100, ieltsMin: 7.0, degrees: ['本科', '硕士', '博士'], stats: { applied: 1260, offers: 168, rate: '13.3%' } },
    { id: 'u7', name: '悉尼大学', en: 'The University of Sydney', abbr: 'USYD', country: '澳大利亚', city: '悉尼 · 新南威尔士州', qs: 18, type: '公立', founded: '1850', rate: '24%', rateNum: 24, students: '46,000', tags: ['免雅思', '滚动录取'], color: 'linear-gradient(135deg,#012D5A,#E64626)', intro: '悉尼大学是澳大利亚第一所大学，医学、法学、商科与建筑学实力雄厚，允许以高考成绩直接申请本科。', majors: ['m2', 'm3', 'm5', 'm6'], tuition: '约 A$56,000 / 年', feeNum: 37000, deadline: '滚动录取', toeflMin: 85, ieltsMin: 6.5, degrees: ['本科', '硕士', '博士'], stats: { applied: 1210, offers: 402, rate: '33.2%' } },
    { id: 'u8', name: '多伦多大学', en: 'University of Toronto', abbr: 'UofT', country: '加拿大', city: '多伦多 · 安大略省', qs: 25, type: '公立', founded: '1827', rate: '27%', rateNum: 27, students: '97,000', tags: ['奖学金', '滚动录取'], color: 'linear-gradient(135deg,#00204E,#0F6FC6)', intro: '多伦多大学是加拿大规模最大的研究型大学，人工智能、医学、商科与计算机专业在全球具有高影响力。', majors: ['m1', 'm2', 'm7'], tuition: '约 C$61,000 / 年', feeNum: 45000, deadline: '2026-01-15', toeflMin: 90, ieltsMin: 6.5, degrees: ['本科', '硕士', '博士'], stats: { applied: 860, offers: 240, rate: '27.9%' } },
    { id: 'u9', name: '香港大学', en: 'The University of Hong Kong', abbr: 'HKU', country: '中国香港', city: '香港 · 薄扶林', qs: 17, type: '公立', founded: '1911', rate: '12%', rateNum: 12, students: '29,000', tags: ['排名TOP10', '奖学金', '滚动录取'], color: 'linear-gradient(135deg,#003B5C,#0072CE)', intro: '香港大学是香港历史最悠久的高等学府，法学院、商学院、医学院与工程学院享誉亚洲，国际化与学术资源兼备，采用全英文教学。', majors: ['m1', 'm2', 'm3', 'm6', 'm8'], tuition: '约 HK$198,000 / 年', feeNum: 25400, deadline: '本科: 2026-01-31；硕士滚动', toeflMin: 93, ieltsMin: 6.5, degrees: ['本科', '硕士', '博士'], stats: { applied: 2100, offers: 315, rate: '15.0%' } },
    { id: 'u10', name: '伦敦政治经济学院', en: 'London School of Economics and Political Science', abbr: 'LSE', country: '英国', city: '伦敦 · 霍顿街', qs: 50, type: '公立', founded: '1895', rate: '8.5%', rateNum: 8.5, students: '12,000', tags: ['英国G5', '奖学金'], color: 'linear-gradient(135deg,#1A1A1A,#E2001A)', intro: '伦敦政治经济学院是社会科学领域的世界顶尖学府，经济学、国际关系、政治学、社会学与管理学研究长期位居全球前列，校友涵盖众多国家政要与央行行长。', majors: ['m2', 'm3', 'm4', 'm8'], tuition: '约 £38,000 / 年', feeNum: 48000, deadline: 'UCAS: 2026-01-15', toeflMin: 100, ieltsMin: 7.0, degrees: ['本科', '硕士', '博士'], stats: { applied: 1520, offers: 168, rate: '11.1%' } },
    { id: 'u11', name: '帝国理工学院', en: 'Imperial College London', abbr: 'Imperial', country: '英国', city: '伦敦 · 南肯辛顿', qs: 2, type: '公立', founded: '1907', rate: '11%', rateNum: 11, students: '22,000', tags: ['英国G5', '排名TOP10', '奖学金'], color: 'linear-gradient(135deg,#002147,#003F88)', intro: '帝国理工学院是英国顶尖的理工科与医学院校，工程、计算机、医学、自然科学与商业研究实力雄厚，与产业界联系紧密，科研转化能力突出。', majors: ['m1', 'm2', 'm7'], tuition: '约 £40,940 / 年', feeNum: 51800, deadline: 'UCAS: 2026-01-15', toeflMin: 100, ieltsMin: 7.0, degrees: ['本科', '硕士', '博士'], stats: { applied: 1740, offers: 210, rate: '12.1%' } },
    { id: 'u12', name: '墨尔本大学', en: 'The University of Melbourne', abbr: 'Melbourne', country: '澳大利亚', city: '墨尔本 · 维多利亚州', qs: 13, type: '公立', founded: '1853', rate: '22%', rateNum: 22, students: '52,000', tags: ['排名TOP20', '奖学金', '滚动录取'], color: 'linear-gradient(135deg,#003D7C,#009CA6)', intro: '墨尔本大学是澳大利亚历史最悠久的研究型大学之一，医学、法学、教育、工程与商科表现优异，采用墨尔本模型，本科前两年进行宽泛通识学习。', majors: ['m2', 'm3', 'm4', 'm5', 'm6'], tuition: '约 A$52,000 / 年', feeNum: 34400, deadline: '滚动录取', toeflMin: 85, ieltsMin: 6.5, degrees: ['本科', '硕士', '博士'], stats: { applied: 1080, offers: 330, rate: '30.6%' } },
    { id: 'u13', name: '哥伦比亚大学', en: 'Columbia University', abbr: 'Columbia', country: '美国', city: '纽约 · 曼哈顿', qs: 34, type: '私立', founded: '1754', rate: '4.1%', rateNum: 4.1, students: '33,000', tags: ['美国常春藤', '排名TOP50', '奖学金'], color: 'linear-gradient(135deg,#002855,#B9D9EB)', intro: '哥伦比亚大学位于纽约曼哈顿，是常春藤盟校之一，新闻、金融、国际关系、工程与教育学院享誉全球，核心课程体系与纽约的实习资源优势显著。', majors: ['m1', 'm2', 'm3', 'm6', 'm8'], tuition: '约 $65,524 / 年', feeNum: 65524, deadline: 'RD: 2026-01-01', toeflMin: 100, ieltsMin: 7.0, degrees: ['本科', '硕士', '博士'], stats: { applied: 2480, offers: 196, rate: '7.9%' } }
  ],

  rankings: {
    qs2026: [
      { rank: 1, uid: 'u2', label: 'QS 2026 世界大学排名', score: '100.0' },
      { rank: 2, uid: 'u1', label: 'QS 2026 世界大学排名', score: '98.6' },
      { rank: 3, uid: 'u3', label: 'QS 2026 世界大学排名', score: '97.4' },
      { rank: 4, uid: 'u4', label: 'QS 2026 世界大学排名', score: '96.2' },
      { rank: 5, uid: 'u5', label: 'QS 2026 世界大学排名', score: '94.1' },
      { rank: 6, uid: 'u7', label: 'QS 2026 世界大学排名', score: '90.3' },
      { rank: 7, uid: 'u8', label: 'QS 2026 世界大学排名', score: '86.7' },
      { rank: 8, uid: 'u11', label: 'QS 2026 世界大学排名', score: '85.9' },
      { rank: 9, uid: 'u9', label: 'QS 2026 世界大学排名', score: '85.2' },
      { rank: 10, uid: 'u12', label: 'QS 2026 世界大学排名', score: '84.6' },
      { rank: 11, uid: 'u13', label: 'QS 2026 世界大学排名', score: '83.8' },
      { rank: 12, uid: 'u10', label: 'QS 2026 世界大学排名', score: '83.1' }
    ],
    the2025: [
      { rank: 1, uid: 'u2', label: 'THE 2025 世界大学排名', score: '95.8' },
      { rank: 2, uid: 'u4', label: 'THE 2025 世界大学排名', score: '94.9' },
      { rank: 3, uid: 'u1', label: 'THE 2025 世界大学排名', score: '94.2' },
      { rank: 4, uid: 'u3', label: 'THE 2025 世界大学排名', score: '93.6' },
      { rank: 5, uid: 'u11', label: 'THE 2025 世界大学排名', score: '92.1' },
      { rank: 6, uid: 'u5', label: 'THE 2025 世界大学排名', score: '89.4' },
      { rank: 7, uid: 'u13', label: 'THE 2025 世界大学排名', score: '87.8' },
      { rank: 8, uid: 'u9', label: 'THE 2025 世界大学排名', score: '86.5' },
      { rank: 9, uid: 'u8', label: 'THE 2025 世界大学排名', score: '84.2' },
      { rank: 10, uid: 'u12', label: 'THE 2025 世界大学排名', score: '83.0' },
      { rank: 11, uid: 'u7', label: 'THE 2025 世界大学排名', score: '81.6' },
      { rank: 12, uid: 'u6', label: 'THE 2025 世界大学排名', score: '80.1' }
    ],
    usn2025: [
      { rank: 1, uid: 'u1', label: 'US News 2025 世界大学排名', score: '100.0' },
      { rank: 2, uid: 'u2', label: 'US News 2025 世界大学排名', score: '99.1' },
      { rank: 3, uid: 'u4', label: 'US News 2025 世界大学排名', score: '97.8' },
      { rank: 4, uid: 'u13', label: 'US News 2025 世界大学排名', score: '96.4' },
      { rank: 5, uid: 'u3', label: 'US News 2025 世界大学排名', score: '95.2' },
      { rank: 6, uid: 'u11', label: 'US News 2025 世界大学排名', score: '93.7' },
      { rank: 7, uid: 'u8', label: 'US News 2025 世界大学排名', score: '91.5' },
      { rank: 8, uid: 'u5', label: 'US News 2025 世界大学排名', score: '90.3' },
      { rank: 9, uid: 'u6', label: 'US News 2025 世界大学排名', score: '88.9' },
      { rank: 10, uid: 'u9', label: 'US News 2025 世界大学排名', score: '87.6' },
      { rank: 11, uid: 'u7', label: 'US News 2025 世界大学排名', score: '85.4' },
      { rank: 12, uid: 'u12', label: 'US News 2025 世界大学排名', score: '84.1' }
    ]
  },

  majors: [
    { id: 'm1', name: '计算机科学', en: 'Computer Science', field: '计算机与信息', hot: '98', color: '#1A1A1A', intro: '研究算法、系统、人工智能与软件工程，是近年申请竞争最激烈的方向之一，涵盖人工智能、数据科学、计算机系统、人机交互等分支。', schools: ['u1', 'u2', 'u4', 'u5', 'u8', 'u11', 'u13'], cases: ['c1', 'c2', 'c5'],
      branches: [
        { n: '人工智能与机器学习', en: 'Artificial Intelligence & Machine Learning', d: '研究让机器具备感知、学习与决策能力的算法与模型，是当前产业需求最旺盛的方向，涉及深度学习、计算机视觉、自然语言处理等。' },
        { n: '计算机系统与体系结构', en: 'Computer Systems & Architecture', d: '研究操作系统、编译器、分布式系统、网络与硬件体系结构，面向底层基础设施与高性能计算。' },
        { n: '软件工程与人机交互', en: 'Software Engineering & HCI', d: '关注大规模软件的设计、开发、测试与运维，以及人与数字产品之间的交互体验设计。' }
      ],
      courses: [['算法设计与分析', 'Algorithm Design'], ['操作系统', 'Operating Systems'], ['机器学习', 'Machine Learning']],
      jobs: [['算法工程师', 'Algorithm Engineer', '$142,000'], ['后端开发工程师', 'Backend Engineer', '$128,000'], ['数据科学家', 'Data Scientist', '$135,000']] },
    { id: 'm2', name: '金融学', en: 'Finance', field: '商科', hot: '91', color: '#FFF202', intro: '涵盖公司金融、投资、资产定价与金融科技，就业面向投行、咨询、资管、金融科技与企业财务等领域。', schools: ['u1', 'u2', 'u4', 'u7', 'u8', 'u5', 'u9', 'u10', 'u13'], cases: ['c2', 'c3', 'c5'],
      branches: [
        { n: '投资与资产管理', en: 'Investment & Asset Management', d: '研究证券估值、投资组合构建、风险管理与量化交易，面向公募、私募、券商自营与家族办公室。' },
        { n: '公司金融', en: 'Corporate Finance', d: '研究企业融资、并购重组、资本结构与估值，面向投行、企业战投与财务部门。' },
        { n: '金融科技', en: 'Financial Technology', d: '融合大数据、人工智能、区块链与支付技术，覆盖风控、智能投顾、数字货币与监管科技。' }
      ],
      courses: [['公司金融', 'Corporate Finance'], ['投资学', 'Investments'], ['金融建模', 'Financial Modeling']],
      jobs: [['投资银行分析师', 'IB Analyst', '$135,000'], ['量化研究员', 'Quant Researcher', '$158,000'], ['金融科技产品经理', 'FinTech PM', '$126,000']] },
    { id: 'm3', name: '教育学', en: 'Education', field: '人文社科', hot: '76', color: '#2EC2C8', intro: '关注学习理论、课程设计、教育政策与心理测量等，适合从事教学、教育研究、教育科技与教育管理工作。', schools: ['u3', 'u6', 'u7', 'u9', 'u12'], cases: ['c4', 'c6'],
      branches: [
        { n: '课程与教学论', en: 'Curriculum & Instruction', d: '研究课程开发、教学方法与课堂评价，面向中小学、国际学校与教育培训机构。' },
        { n: '教育政策与管理', en: 'Education Policy & Leadership', d: '研究教育治理、教育公平、学校运营与政策评估，面向教育行政部门、国际学校管理层与教育咨询机构。' },
        { n: '教育技术与学习科学', en: 'Educational Technology & Learning Sciences', d: '运用认知科学与数字工具研究高效学习，涉及在线教育、智能辅导系统与学习数据分析。' }
      ],
      courses: [['教育研究方法', 'Research Methods in Education'], ['课程设计', 'Curriculum Design'], ['教育心理学', 'Educational Psychology']],
      jobs: [['国际学校教师', 'International School Teacher', '$78,000'], ['教育产品经理', 'Education Product Manager', '$105,000'], ['教育政策研究员', 'Policy Researcher', '$86,000']] },
    { id: 'm4', name: '心理学', en: 'Psychology', field: '人文社科', hot: '82', color: '#8946EA', intro: '研究人类认知、情绪与行为，涵盖临床心理学、认知神经科学与发展与教育心理，就业面向心理咨询、用户研究、人力资源与医疗健康。', schools: ['u3', 'u6', 'u1', 'u10', 'u12'], cases: ['c4'],
      branches: [
        { n: '临床与咨询心理学', en: 'Clinical & Counseling Psychology', d: '学习心理障碍的评估、诊断与心理治疗方法，面向医院心理科、心理咨询机构与 EAP 服务。' },
        { n: '认知与神经科学', en: 'Cognitive Neuroscience', d: '用实验与脑成像手段研究注意、记忆、决策等认知过程及其神经机制。' },
        { n: '工业与组织心理学', en: 'Industrial-Organizational Psychology', d: '研究人员选拔、组织行为、领导力与员工心理健康，面向企业 HR 与人才咨询。' }
      ],
      courses: [['认知心理学', 'Cognitive Psychology'], ['心理统计与测量', 'Psychometrics'], ['临床评估', 'Clinical Assessment']],
      jobs: [['心理咨询师', 'Psychologist', '$82,000'], ['用户研究员', 'UX Researcher', '$118,000'], ['人力资源顾问', 'HR Consultant', '$96,000']] },
    { id: 'm5', name: '数字媒体与设计', en: 'Digital Media & Design', field: '艺术设计', hot: '70', color: '#FF682C', intro: '融合交互设计、视觉叙事与技术实现，面向产品设计、新媒体与创意科技岗位，强调作品集与项目实践。', schools: ['u1', 'u4', 'u7', 'u6', 'u12'], cases: ['c1'],
      branches: [
        { n: '交互与用户体验设计', en: 'Interaction & UX Design', d: '以用户为中心设计数字产品的信息架构、交互流程与视觉语言，覆盖 App、网页与智能硬件。' },
        { n: '视觉传达与品牌设计', en: 'Visual Communication & Branding', d: '通过平面、字体、包装与品牌系统传递信息，面向品牌设计、广告与出版行业。' },
        { n: '创意技术与新媒体艺术', en: 'Creative Technology', d: '结合编程、传感器、生成式 AI 与影像装置，探索沉浸式体验与数字艺术。' }
      ],
      courses: [['交互设计', 'Interaction Design'], ['视觉传达', 'Visual Communication'], ['创意编程', 'Creative Coding']],
      jobs: [['高级产品设计师', 'Senior Product Designer', '$121,000'], ['品牌设计师', 'Brand Designer', '$88,000'], ['创意技术工程师', 'Creative Technologist', '$112,000']] },
    { id: 'm6', name: '市场营销', en: 'Marketing', field: '商科', hot: '84', color: '#1677FF', intro: '研究消费者行为、品牌管理、数字营销与市场分析，就业面向品牌方、广告咨询、互联网平台与跨境电商。', schools: ['u5', 'u7', 'u9', 'u12', 'u13'], cases: ['c5'],
      branches: [
        { n: '数字营销与增长', en: 'Digital Marketing & Growth', d: '覆盖搜索引擎、社交媒体、内容营销、投放优化与增长实验，是互联网与消费品牌的核心岗位。' },
        { n: '品牌与消费者洞察', en: 'Brand & Consumer Insight', d: '通过定量与定性研究理解消费者，制定品牌定位、产品策略与整合营销传播方案。' },
        { n: '市场营销分析', en: 'Marketing Analytics', d: '运用数据分析与建模评估营销 ROI、用户生命周期价值与渠道效率。' }
      ],
      courses: [['消费者行为学', 'Consumer Behavior'], ['数字营销', 'Digital Marketing'], ['营销分析', 'Marketing Analytics']],
      jobs: [['品牌经理', 'Brand Manager', '$108,000'], ['增长运营', 'Growth Manager', '$115,000'], ['市场分析师', 'Marketing Analyst', '$89,000']] },
    { id: 'm7', name: '数据科学与人工智能', en: 'Data Science & AI', field: '计算机与信息', hot: '96', color: '#0E7C7B', intro: '融合统计学、机器学习、大数据工程与行业应用，培养能独立完成数据治理、建模与业务落地的复合型人才。', schools: ['u2', 'u4', 'u8', 'u11'], cases: ['c1', 'c5'],
      branches: [
        { n: '机器学习与深度学习', en: 'Machine Learning & Deep Learning', d: '研究监督/无监督学习、神经网络、大模型与强化学习，面向算法工程师岗位。' },
        { n: '数据工程与大数据', en: 'Data Engineering', d: '设计数据采集、存储、计算与实时管道，支撑企业级数据平台与数据仓库。' },
        { n: '商业分析与决策科学', en: 'Business Analytics', d: '用统计模型与可视化解决经营、风控与供应链问题，面向数据分析与咨询岗位。' }
      ],
      courses: [['统计学与概率', 'Probability & Statistics'], ['机器学习工程', 'ML Engineering'], ['大数据系统', 'Big Data Systems']],
      jobs: [['机器学习工程师', 'ML Engineer', '$156,000'], ['数据工程师', 'Data Engineer', '$139,000'], ['商业分析师', 'Business Analyst', '$112,000']] },
    { id: 'm8', name: '公共政策与国际关系', en: 'Public Policy & International Relations', field: '人文社科', hot: '68', color: '#8946EA', intro: '研究公共治理、政策分析、国际关系与全球治理，适合进入政府与国际组织、咨询、智库、金融机构与跨国企业战略部门。', schools: ['u3', 'u5', 'u9', 'u10', 'u13'], cases: ['c3', 'c6'],
      branches: [
        { n: '公共政策分析', en: 'Public Policy Analysis', d: '运用经济学、统计学与政策评估方法分析教育、医疗、产业与社会保障政策。' },
        { n: '国际关系与全球治理', en: 'International Relations', d: '研究国家间政治、国际组织、地缘经济与外交政策，面向外事、国际组织与跨国机构。' },
        { n: '发展研究与公共管理', en: 'Development Studies & Public Management', d: '关注发展中国家的经济增长、扶贫、城市治理与公共部门改革。' }
      ],
      courses: [['政策分析方法', 'Policy Analysis Methods'], ['国际关系理论', 'IR Theory'], ['发展经济学', 'Development Economics']],
      jobs: [['政策研究员', 'Policy Researcher', '$84,000'], ['国际组织项目官员', 'IO Program Officer', '$92,000'], ['战略咨询顾问', 'Strategy Consultant', '$128,000']] }
  ],

  cases: [
    { id: 'c1', name: '双非逆袭哈佛 CS + 奖学金', title: '双非逆袭哈佛 CS + 奖学金', school: '某211高校 · 计算机', gpa: '3.7/4.0', lang: 'TOEFL 108', offer: '哈佛大学 计算机科学', year: '2025 Fall', desc: '大二开始规划科研与实习，小闪 AI 定制科研路径，最终拿到哈佛 DCG 录取与 $20,000 奖学金。', uid: 'u1', country: '美国', stage: '硕士', dir: '理科工科', likes: 1286,
      timeline: [{ t: '2023.03', e: '确定 CS 主申方向，完成首版选校定位' }, { t: '2023.06', e: '进入本校实验室参与图像识别课题' }, { t: '2023.12', e: '完成第一段大厂算法实习' }, { t: '2024.03', e: '产出第一篇会议论文并完成推荐信沟通' }, { t: '2024.12', e: '递交哈佛、斯坦福等 8 所院校申请' }, { t: '2025.03', e: '收到哈佛大学 CS 硕士录取及奖学金' }],
      advice: ['科研经历要形成“问题—方法—结果”的完整闭环，比单纯堆砌论文数量更有说服力。', '托福尽量在大三暑假前考出 105+，为文书和面试预留时间。', '推荐信选择真正了解你科研细节的导师，并提前提供个人成果清单。'] },
    { id: 'c2', name: '斯坦福金融工程录取', title: '斯坦福金融工程录取', school: '985高校 · 金融', gpa: '3.9/4.0', lang: 'GRE 332', offer: '斯坦福大学 金融学', year: '2025 Fall', desc: '三段投行实习 + 量化研究项目，文书突出跨学科背景，获多所顶尖商科录取。', uid: 'u4', country: '美国', stage: '硕士', dir: '商科管理', likes: 968,
      timeline: [{ t: '2023.04', e: '完成 GPA 与 GRE 规划，明确量化金融方向' }, { t: '2023.07', e: '进入头部券商金工组实习' }, { t: '2023.11', e: '完成量化策略回测项目并形成报告' }, { t: '2024.09', e: '打磨文书，串联实习与科研叙事' }, { t: '2024.12', e: '递交斯坦福、哥大、MIT 等项目' }, { t: '2025.02', e: '收到斯坦福金融工程录取' }],
      advice: ['量化项目高度看重数学、编程与统计能力，建议用课程成绩和竞赛证明。', '实习不在多而在相关，每段经历都要量化自己的贡献与结果。', '文书要讲清“为什么是这个项目”，避免泛泛而谈的职业目标。'] },
    { id: 'c3', name: '港本转学牛津 PPE', title: '港本转学牛津 PPE', school: '港校本科 · 社会科学', gpa: '3.8/4.0', lang: 'IELTS 8.0', offer: '牛津大学 PPE', year: '2025 Spring', desc: '通过小闪名校导师 1 对 1 打磨书写与面试，顺利通过牛津笔面试。', uid: 'u3', country: '英国', stage: '本科', dir: '人文社科', likes: 742,
      timeline: [{ t: '2024.01', e: '确认转学与牛津 PPE 申请路径' }, { t: '2024.05', e: '完成 TSA 笔试系统训练' }, { t: '2024.09', e: '递交 UCAS 申请与个人陈述' }, { t: '2024.11', e: '收到笔试邀请并完成考试' }, { t: '2024.12', e: '参加牛津学院面试' }, { t: '2025.01', e: '收到牛津 PPE 有条件录取' }],
      advice: ['牛剑笔试与面试重在思维过程，建议每周进行限时写作与模拟面试复盘。', '个人陈述要体现对 PPE 跨学科议题的真实阅读与思考。', '转学申请需提前确认学分转换规则与推荐信要求。'] },
    { id: 'c4', name: '范德堡教育学全奖博士', title: '范德堡教育学全奖博士', school: '师范院校 · 教育学', gpa: '3.85/4.0', lang: 'TOEFL 112', offer: '范德堡大学 教育学', year: '2024 Fall', desc: '科研助理 + 两篇一作论文，导师套磁助力全奖录取。', uid: 'u6', country: '美国', stage: '博士', dir: '人文社科', likes: 533,
      timeline: [{ t: '2022.09', e: '进入导师课题组担任研究助理' }, { t: '2023.03', e: '完成第一篇实证论文并投稿' }, { t: '2023.08', e: '第二篇论文被会议接收' }, { t: '2023.10', e: '确定目标导师并完成套磁' }, { t: '2023.12', e: '递交博士申请与写作样本' }, { t: '2024.03', e: '获得范德堡全奖博士录取' }],
      advice: ['博士申请的核心是研究匹配度，提前阅读目标导师近 3 年论文并提出具体问题。', '写作样本要能展示完整的研究设计与论证能力。', '套磁邮件简洁具体，附上简历、成绩单与代表性成果。'] },
    { id: 'c5', name: '双非本科拿下 NUS 数据科学硕士', title: '双非本科拿下 NUS 数据科学硕士', school: '双非院校 · 软件工程', gpa: '3.72/4.0', lang: 'IELTS 7.0', offer: '新加坡国立大学 数据科学与机器学习', year: '2025 Fall', desc: '用两段数据竞赛与一段数据分析实习弥补院校背景，文书突出项目落地能力，最终逆袭 NUS。', uid: 'u5', country: '新加坡', stage: '硕士', dir: '理科工科', likes: 891,
      timeline: [{ t: '2023.05', e: '确定数据科学方向，补强统计与 Python' }, { t: '2023.09', e: '参加 Kaggle 竞赛获得银牌' }, { t: '2024.01', e: '完成电商用户画像数据分析实习' }, { t: '2024.08', e: '雅思 7.0 出分，完成选校与文书' }, { t: '2024.11', e: '递交 NUS、港大、南洋理工等申请' }, { t: '2025.02', e: '收到 NUS 数据科学硕士录取' }],
      advice: ['双非背景应优先用高 GPA、竞赛、实习与项目成果建立差异化。', '数据分析类项目要讲清业务问题、建模过程与业务价值。', '新加坡名校滚动录取，建议尽早递交并跟进面试。'] },
    { id: 'c6', name: '师范转申港大教育硕士', title: '师范转申港大教育硕士', school: '省属师范大学 · 汉语言文学', gpa: '3.8/4.0', lang: 'IELTS 6.5', offer: '香港大学 教育学', year: '2025 Spring', desc: '围绕语文教学实习与教育研究项目打磨文书，结合真实课堂案例获得港大教育学院录取。', uid: 'u9', country: '中国香港', stage: '硕士', dir: '人文社科', likes: 467,
      timeline: [{ t: '2024.02', e: '确定香港教育硕士方向与申请时间线' }, { t: '2024.04', e: '完成中学语文教育实习' }, { t: '2024.07', e: '参与课堂评价研究并撰写报告' }, { t: '2024.10', e: '雅思 6.5 达标，递交港大、港中文申请' }, { t: '2024.12', e: '参加港大教育学院面试' }, { t: '2025.01', e: '收到香港大学教育学录取' }],
      advice: ['教育类申请重视教学实践，实习中积累的课堂案例比空泛的教育情怀更有说服力。', '文书应体现对特定教育议题的理解，例如分层教学、数字化学习等。', '香港授课型硕士面试常考察教学理念与职业规划，建议提前模拟。'] }
  ],

  projects: [
    { id: 'p1', name: '哈佛大学 2026 暑期科研营', en: 'Harvard Summer Research Program', school: '哈佛大学', type: '夏校', country: '美国', stage: '本科', deadline: '2026-03-15', duration: '4 周', price: '¥49,800', feeNum: 49800, seats: '余 8 席', seatsLeft: 8, desc: '跟随哈佛教授完成一个独立研究项目，收获教授推荐信与结业证书，适合冲刺藤校的本科申请者。', uid: 'u1', tags: ['本科', '科研背景', '推荐信'], highlights: ['哈佛教授全程指导', '独立研究报告与答辩', '优秀学员获推荐信'], schedule: [{ d: '第 1 周', e: '文献精读、研究问题与方法设计' }, { d: '第 2-3 周', e: '数据采集、实验与模型迭代' }, { d: '第 4 周', e: '论文撰写、结题答辩与证书颁发' }], feeDetail: '含学费、项目材料费与结业证书；不含住宿、机票与餐饮。' },
    { id: 'p2', name: '牛津大学 PPE 暑期课程', en: 'Oxford PPE Summer School', school: '牛津大学', type: '暑期课程', country: '英国', stage: '本科', deadline: '2026-04-30', duration: '2 周', price: '¥32,600', feeNum: 32600, seats: '余 12 席', seatsLeft: 12, desc: '在牛津校内体验导师制小班授课，含写作与公开演讲训练，适合申请英国 G5 人文社科方向的学生。', uid: 'u3', tags: ['本科', '英国G5', '笔面试'], highlights: ['牛津学院制教学体验', 'PPE 核心专题研讨', '个人陈述与面试辅导'], schedule: [{ d: '第 1 周', e: '经济学、哲学与政治学基础模块' }, { d: '第 2 周', e: '专题论文写作、小组辩论与模拟面试' }], feeDetail: '含课程费、教材与学院活动费；住宿与机票可代订。' },
    { id: 'p3', name: '新加坡国立大学 2026 春季直录', en: 'NUS Spring Direct Admission', school: '新加坡国立大学', type: '本科直录', country: '新加坡', stage: '本科', deadline: '2026-02-28', duration: '3 个月', price: '¥19,900', feeNum: 19900, seats: '余 5 席', seatsLeft: 5, desc: '面向高二/高三学生的新国立本科申请直录项目，含面试辅导、材料审核与签证支持。', uid: 'u5', tags: ['本科', '亚洲申请', '面试辅导'], highlights: ['选校与时间线规划', '文书逐轮修改', '模拟面试与签证服务'], schedule: [{ d: '11 月', e: '背景评估与选校方案' }, { d: '12 月', e: '文书定稿并递交申请' }, { d: '1 月', e: '面试辅导与录取跟进' }], feeDetail: '含申请评估、文书、面试辅导与签证指导；学校官方申请费另计。' },
    { id: 'p4', name: '多伦多大学学分转化项目', en: 'UofT Credit Transfer Program', school: '多伦多大学', type: '学分项目', country: '加拿大', stage: '本科', deadline: '2026-05-10', duration: '1 学期', price: '¥26,800', feeNum: 26800, seats: '余 20 席', seatsLeft: 20, desc: '在校本科生修读学分课程，可转回本校学分，助力转学与申请背景提升。', uid: 'u8', tags: ['本科', '学分转化', '转学'], highlights: ['官方学分课程', '成绩单与学分认证', '转学申请支持'], schedule: [{ d: '第 1-2 周', e: '选课指导与入学注册' }, { d: '第 3-14 周', e: '线上/线下课程学习与作业考核' }, { d: '第 15 周', e: '期末考试与成绩单寄送' }], feeDetail: '含课程注册与学分管理费；学费按学分另付。' },
    { id: 'p5', name: '香港大学硕士申请直通车', en: 'HKU Master Admission Package', school: '香港大学', type: '硕士直录', country: '中国香港', stage: '硕士', deadline: '2026-03-20', duration: '4 个月', price: '¥39,800', feeNum: 39800, seats: '余 6 席', seatsLeft: 6, desc: '面向申请港校授课型硕士的学生，提供选校定位、文书定制、面试模拟与录取跟进全流程服务。', uid: 'u9', tags: ['硕士', '中国香港', '文书定制'], highlights: ['港校导师文书审核', '多轮模拟面试', '录取后签证与住宿协助'], schedule: [{ d: '第 1 月', e: '背景评估与专业定位' }, { d: '第 2 月', e: '文书创作与推荐信沟通' }, { d: '第 3 月', e: '递交申请与面试准备' }, { d: '第 4 月', e: '录取跟进与入学手续' }], feeDetail: '含全套申请服务与 3 个专业方向；官方申请费、签证费另计。' },
    { id: 'p6', name: '哥伦比亚大学暑期学分课程', en: 'Columbia Summer Credit Program', school: '哥伦比亚大学', type: '暑期课程', country: '美国', stage: '本科', deadline: '2026-04-15', duration: '6 周', price: '¥58,600', feeNum: 58600, seats: '余 10 席', seatsLeft: 10, desc: '在哥大校园修读可转学分的暑期课程，覆盖商科、数据科学与国际关系，适合背景提升与转学准备。', uid: 'u13', tags: ['本科', '美国', '学分转化'], highlights: ['常春藤校园学习', '官方成绩单', '教授推荐信机会'], schedule: [{ d: '第 1 周', e: '入学 orientation 与选课确认' }, { d: '第 2-5 周', e: '课程学习、小组项目与期中考核' }, { d: '第 6 周', e: '期末考试与成绩评定' }], feeDetail: '含学分学费与项目服务费；住宿、餐饮、机票与保险另计。' }
  ],

  teachers: [
    { id: 't1', name: '陈墨', title: '哈佛前招生官', school: '哈佛大学 教育学硕士', city: '上海', years: '11 年', rate: '96%', served: '428 人', rating: '4.9', tags: ['本科申请', '美国常春藤', '文书'], biz: '一站式留学规划 / 美国本科申请 / 文书打磨 / 名校面试', countries: '美国 / 英国 / 中国香港', color: '#FFF202', intro: '曾任哈佛大学本科录取委员会评审，深谙美国顶尖院校录取逻辑，擅长整体申请策略与文书打磨。', slots: ['今天 18:00', '明天 10:00', '明天 15:30', '周四 14:00'],
      reviews: [
        { user: '林同学', rating: 5, text: '陈老师对文书的逻辑梳理非常到位，从选校到面试全程跟进，最终拿到了梦校录取。', date: '2025-04-12' },
        { user: '周同学家长', rating: 5, text: '沟通高效，方案清晰，孩子的焦虑明显减少，推荐给正在准备美本申请的家庭。', date: '2025-03-02' }
      ] },
    { id: 't2', name: '林知夏', title: '牛津大学 PPE 硕士', school: '牛津大学 PPE', city: '北京', years: '7 年', rate: '94%', served: '312 人', rating: '4.8', tags: ['英国G5', '笔试面试', '人文社科'], biz: '英国 G5 申请 / 牛剑笔面试 / 人文社科选校', countries: '英国 / 中国香港', color: '#2EC2C8', intro: '专注英国 G5 申请，尤其擅长牛剑笔试 TSA/LNAT 与面试模拟训练。', slots: ['今天 20:00', '明天 11:00', '周三 16:00'],
      reviews: [
        { user: '许同学', rating: 5, text: '面试模拟还原度很高，老师会逐题复盘思路，牛剑面试不再紧张。', date: '2025-02-20' },
        { user: '陈同学', rating: 4.5, text: 'TSA 训练方法很系统，写作部分的修改意见特别具体。', date: '2025-01-18' }
      ] },
    { id: 't3', name: '周远', title: '斯坦福大学 CS 博士', school: '斯坦福大学 计算机科学博士', city: '杭州', years: '9 年', rate: '95%', served: '286 人', rating: '4.9', tags: ['计算机', '科研规划', '奖学金'], biz: '计算机与数据科学申请 / 科研背景提升 / 博士套磁', countries: '美国 / 新加坡 / 加拿大', color: '#8946EA', intro: '曾在 Google Research 实习，指导学生发表顶会论文并拿到全奖博士录取。', slots: ['明天 09:30', '明天 14:00', '周四 19:00'],
      reviews: [
        { user: '吴同学', rating: 5, text: '科研路径规划非常专业，从选题到论文投稿全程带教，最后拿到了全奖。', date: '2025-05-08' },
        { user: '郑同学', rating: 5, text: '代码和研究方法上的指导让我少走了很多弯路，强烈推荐 CS 方向的同学。', date: '2025-03-25' }
      ] },
    { id: 't4', name: '苏婉', title: '新加坡国立大学前招生官', school: '新加坡国立大学 公共政策硕士', city: '深圳', years: '6 年', rate: '93%', served: '204 人', rating: '4.8', tags: ['亚洲申请', '新加坡', '本科直录'], biz: '新加坡 / 中国香港申请 / 本科直录 / 奖学金规划', countries: '新加坡 / 中国香港', color: '#FF682C', intro: '熟悉新加坡与香港院校招生流程，擅长本科直录与奖学金申请。', slots: ['今天 19:00', '周三 10:30', '周五 15:00'],
      reviews: [
        { user: '黄同学', rating: 5, text: '苏老师对新国立的面试偏好很了解，模拟面试后心里有底多了。', date: '2025-04-30' },
        { user: '刘同学', rating: 4.5, text: '选校梯度合理，奖学金材料准备得很细致。', date: '2025-02-11' }
      ] },
    { id: 't5', name: '赵知微', title: '香港大学教育硕士', school: '香港大学 教育学硕士', city: '广州', years: '8 年', rate: '94%', served: '268 人', rating: '4.9', tags: ['教育专业', '香港申请', '文书'], biz: '香港教育/传媒申请 / 文书定制 / 面试辅导', countries: '中国香港 / 英国', color: '#1677FF', intro: '深耕港校教育与传媒方向申请，熟悉港大、港中文、港科大的录取偏好与面试形式，帮助大量师范生完成跨专业申请。', slots: ['明天 10:00', '周三 19:30', '周六 14:00'],
      reviews: [
        { user: '何同学', rating: 5, text: '文书把我的教学实习经历讲得很有层次，面试问题也都提前演练过。', date: '2025-04-02' },
        { user: '高同学', rating: 5, text: '港校申请节奏把控得很好，截止日前的提醒非常及时。', date: '2025-01-29' }
      ] },
    { id: 't6', name: '何景行', title: '伦敦艺术大学硕士', school: '伦敦艺术大学 视觉传达硕士', city: '上海', years: '7 年', rate: '92%', served: '176 人', rating: '4.8', tags: ['艺术设计', '作品集', '英国G5'], biz: '艺术留学 / 作品集辅导 / 院校选择', countries: '英国 / 澳大利亚 / 中国香港', color: '#FF5A5F', intro: '曾任艺术院校作品集评审，擅长视觉传达、交互设计与新媒体方向的作品集规划，指导学生拿到 RCA、UAL 等院校 offer。', slots: ['今天 16:00', '周四 11:00', '周五 19:00'],
      reviews: [
        { user: '林同学', rating: 5, text: '作品集从选题到排版都给了很多专业意见，最终拿到伦艺录取。', date: '2025-03-18' },
        { user: '徐同学', rating: 4.5, text: '老师很懂国外院校的评审逻辑，面试作品集陈述训练很有用。', date: '2025-02-06' }
      ] }
  ],

  lectures: [
    { id: 'l1', name: '2026 申请季：美国本科文书趋势解读', speaker: '陈墨', speakerTitle: '哈佛前招生官', time: '2026-01-08 20:00', viewers: '1,284', tag: '直播', type: '直播', uid: 'u1', duration: '62:18', intro: '从哈佛等名校最新的文书题目与评审偏好出发，拆解常见误区，讲解如何用真实经历构建有辨识度的个人叙事，并现场点评 3 份文书片段。', highlights: ['2026 文书题目变化解读', '招生官评审逻辑拆解', '现场文书点评与答疑'] },
    { id: 'l2', name: 'CS 科研入门：如何写出第一篇顶会论文', speaker: '周远', speakerTitle: '斯坦福 CS 博士', time: '2026-01-12 19:30', viewers: '860', tag: '直播', type: '直播', uid: 'u2', duration: '71:05', intro: '面向零基础科研同学，讲解如何选择研究问题、阅读论文、设计实验并撰写论文，结合计算机方向的真实案例给出可执行的时间规划。', highlights: ['科研选题与文献阅读方法', '实验设计与论文写作', '本科科研时间线规划'] },
    { id: 'l3', name: '牛剑面试真题拆解与模拟', speaker: '林知夏', speakerTitle: '牛津 PPE 硕士', time: '2026-01-15 20:00', viewers: '642', tag: '回放', type: '回放', uid: 'u3', duration: '58:42', intro: '还原牛津、剑桥多专业的面试流程与高频问题，示范如何在没有标准答案的情况下展现思考过程，并提供面试前 30 天冲刺清单。', highlights: ['牛剑面试流程与评分标准', '真题思路拆解', '模拟面试片段回放'] },
    { id: 'l4', name: '新加坡留学申请与生活全攻略', speaker: '苏婉', speakerTitle: '新国立前招生官', time: '2026-01-18 19:00', viewers: '510', tag: '直播', type: '直播', uid: 'u5', duration: '55:20', intro: '覆盖新加坡国立、南洋理工等院校的申请要求、专业选择、奖学金与就业政策，并分享住宿、交通、实习与留新工作的真实经验。', highlights: ['新加坡院校申请要点', '奖学金与就业政策', '生活成本与住宿指南'] },
    { id: 'l5', name: '港校硕士申请：双非背景如何突出竞争力', speaker: '赵知微', speakerTitle: '港大教育硕士', time: '2026-01-22 19:30', viewers: '733', tag: '直播', type: '直播', uid: 'u9', duration: '49:36', intro: '针对双非与跨专业申请者，讲解港校硕士的录取偏好、文书包装与面试准备，结合教育、传媒、商科方向的真实案例给出提升方案。', highlights: ['双非背景提升路径', '跨专业文书逻辑', '港校面试高频问题'] },
    { id: 'l6', name: '艺术留学作品集评审：RCA 与 UAL 喜欢什么样的作品', speaker: '何景行', speakerTitle: '伦敦艺术大学硕士', time: '2025-12-20 20:00', viewers: '1,026', tag: '回放', type: '回放', uid: 'u11', duration: '66:10', intro: '从作品集排版、项目叙事到调研深度，系统讲解英国艺术院校的评审标准，并对比优秀与常见问题作品，帮助同学建立自己的项目框架。', highlights: ['作品集项目结构', '调研与视觉表达', '名校 offer 案例拆解'] }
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
