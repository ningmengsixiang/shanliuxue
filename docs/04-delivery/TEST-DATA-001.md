---
project_id: shanliuxue
doc_id: TEST-DATA-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 测试
updated_at: 2026-12-20
changelog:
  - 0.1.0 | 2026-12-20 | 初始草稿（PRE-06 / GAP-001-21）：虚构测试账号/角色/租户与数据清单、隔离测试库初始化与清理步骤、Redis 验证码读取与可逆测试开关方案、TC-001..089 数据映射；全部未执行
---

# 测试数据与隔离环境 TEST-DATA-001（PRE-06）

> **状态：0.1.0 草稿，未执行。** 本文件是 [PRE-DEV-001](../00-governance/PRE-DEV-001.md) PRE-06 与 [GAP-001](../00-governance/GAP-001.md) GAP-001-21 的测试前置设计交付：把「测试账号／角色／租户、虚构数据、隔离测试库初始化／清理、Redis 验证码读取、可逆测试开关」写到开发前可执行的程度。**截至 2026-12-20，没有创建测试库、账号、种子或脚本，没有执行任何 TC，也没有 EVD。** MATRIX 194 行仍是「未执行」；本文不能当作「测试环境就绪」「已通过」或「可自主验收」的证据。
>
> 本文是新工作产物（doc_type: GAP，按 PRE-DEV 的分派）；不是 1.0.0 基线的新增或修改。不改 TDD-001、TC-001、MATRIX、DATA-001、API-001。遇到与冻结基线不一致，登记待确认，不自行裁决。

## 0. 范围与完成定义

### 0.1 覆盖范围

- [TDD-001](../03-quality/TDD-001.md) §6 的数据与环境要求，以及 [TC-001-admin.md](../03-quality/TC-001-admin.md) 的 89 条管理端验收用例（TC-001–TC-089）的前置数据。
- 主租户 000000（已有 admin/admin123）与 9 个内置业务角色（role_id 1、101–108）的测试账号。
- 隔离测试库、种子、清理、Redis 验证码读取、测试开关可逆。
- [DATA-001](../02-design/DATA-001.md)、[DATA-001-DDL-001](../02-design/DATA-001-DDL-001.md)、[DATA-001-DDL-002](../02-design/DATA-001-DDL-002.md) 的当前状态只作依赖引用。

### 0.2 不在范围

- App 的 85 条验收用例（[TC-003-app.md](../03-quality/TC-003-app.md)、[TC-004-app-nfr.md](../03-quality/TC-004-app-nfr.md)）与 App 工程：[TDD-002-app.md](../03-quality/TDD-002-app.md) 的测试数据待 App 工程建立后另行补。
- [TC-002-nfr.md](../03-quality/TC-002-nfr.md) 的 TC-090–TC-103 非功能测试的大批量数据（10 万级／5 万行／200 并发等）与压测脚本：本文只在 §4.13 引用其阈值，不声称已有可用数据或执行。
- 自动化测试代码、脚本、CI 接入、EVD：本文只规定拟落路径和可执行步骤，**不创建脚本，不生成 EVD**。
- PIA／法务同意（见 [PIA-001](../00-governance/PIA-001.md)）；所有真实 PII 一律禁止，不在此替法务作结论。

### 0.3 本文完成判据（尚未满足）

- [ ] PRE-02 已裁定的产品 DDL 可用于测试库（当前只有 slx_appointment 一张业务表进 base/full）。
- [ ] PRE-05 的 PERMISSION-MAP-001.csv（2026-12-20 已产出，纯文本引用）与 sys_role_menu 种子一致（含 Q-TD-02 两处前提冲突）。
- [ ] 测试账号／种子／初始化／清理脚本已落并跑通一次空库（当前没有任何脚本）。
- [ ] Redis 验证码读取、开关恢复的验证有 EVD。
- [ ] 以上由独立执行人写回 PRE-DEV-001／GAP-001；本文件不自行关闭 PRE-06 或 GAP-001-21。

## 1. 依据与只读事实（2026-12-20）

| 事实 | 来源／证据 |
|---|---|
| 要求：专用测试库（不是生产库），base + 测试增量／种子；不得真实手机号／证件号／银行卡号；预置 9 个业务角色测试账号（含同名不同角色、无权限、申请／审批分离），密码统一测试口令；验证码读 Redis db2 的 global:captcha_codes:&lt;uuid&gt;；每用例自建前置并清理；时间用可注入时钟或 DB 时间对比 | [TDD-001](../03-quality/TDD-001.md) §6；[整体规范](../../闪留学 AI 开发测试验收整体规范.md) §6.3 |
| 本地环境：MySQL 8 127.0.0.1:3306，Redis 7 127.0.0.1:6379 的 database 2；开发库 shanliuxue_admin；后端 8085、前端 5778；启动／停止与 GET /auth/code 流程 | [开发环境](../../shanliuxue-admin/wiki/通用/开发环境.md)；[start-acceptance SKILL](../../shanliuxue-admin/.qoder/skills/start-acceptance/SKILL.md) |
| application.yml：captcha.enable: true、captcha.type: math、numberLength: 1；application-dev.yml：Redis database: 2，datasource 默认指 shanliuxue_admin | shanliuxue-admin/backend/ruoyi-admin/src/main/resources/application.yml、application-dev.yml |
| 验证码 key = global:captcha_codes: + uuid；TTL = Constants.CAPTCHA_EXPIRATION = 2 分钟；GET /auth/code 返回 {captchaEnabled, uuid, img}；登录校验时先 GET 再 delete key，校验失败也不保留；比较忽略大小写 | GlobalConstants.java／Constants.java／CaptchaController.java／PasswordAuthStrategy.java／CaptchaVo.java（只读核对） |
| 登录实际字段：tenantId、username、password、code、uuid、clientId、grantType；登录请求带 @ApiEncrypt（request body 加密，前端用 encrypt-key 头），响应为 snake_case access_token 等；pc 的 clientId 种子为 e5cd7e4891bf95d1d19206ce24a7b32e | AuthController.java／LoginBody.java／PasswordAuthStrategy.java／LoginVo.java／前端 auth.ts／sys_client 种子 |
| 2026-12-20 只读统计：base 57 张 CREATE TABLE、full 102 张；base/full 只有 1 张 slx_* 业务表 slx_appointment；DATA-001 的其它 84 张 NEW_SLX 仍在 [DATA-001-DDL-002](../02-design/DATA-001-DDL-002.md) 草案，未执行 | 对 backend/script/sql/base 与 full 的 ry_vue_5.X.sql 的只读 grep |
| 当前 base/full 已含 9 个内置业务角色种子（is_builtin=1）：superadmin(role_id 1)、operation_lead(101)、content_operator(102)、content_auditor(103)、certification_auditor(104)、finance(105)、customer_service(106)、data_analyst(107)、system_admin(108) | base/full 的 ry_vue_5.X.sql（I1-02 种子） |
| base 自带 9 个 sys_user（admin user_id=1 加 8 个模板演示账号）和模板旧角色 pm／developer 等；它们不是本文的 9 个业务角色测试账号。测试只以 admin 与本文 QA 账号登录 | 同上；[开发环境](../../shanliuxue-admin/wiki/通用/开发环境.md) 写明默认 租户 000000，admin/admin123 |
| 当前仍无 seed／夹具脚本、无隔离测试库脚本、无产品级自动化测试；194 条 MATRIX（其中 admin 89）仍为未执行；CHANGELOG / GAP 等未因此改写 | GAP-001-21；[MATRIX.csv](../03-quality/MATRIX.csv)；[TDD-001](../03-quality/TDD-001.md) §8 |

## 2. 开发前测试前置裁决（D-TD，本文草案）

> 这些是**测试夹具层面的设计选择**，不是产品需求裁决，也不替代 PRE-01／PRE-02／PRE-05 的裁决。所有值在开发后实现前可经评审调整，调整后回来改本节并追 changelog。

| 编号 | 测试前置裁决 | 依据 |
|---|---|---|
| D-TD-01 | 专用测试库固定为 **shanliuxue_admin_test**（并行时只允许 shanliuxue_admin_test_&lt;runner&gt;，&lt;runner&gt; 为小写字母数字）；不得指向 shanliuxue_admin、staging 或生产。任何 DROP／TRUNCATE 前必须先确认 SELECT DATABASE() 且 shell 变量通过白名单守卫。 | TDD-001 §6；保守安全 |
| D-TD-02 | 测试库初始数据 = base（模板必须种子） + 本项目 QA 测试种子；**不导入 full（含大量演示数据）**。补齐 PRE-02 的 DDL 后才可加载完整业务表。 | TDD-001 §6 |
| D-TD-03 | 主测试租户 **000000**（base 的 闪留学）；9 个内置业务角色与 admin 都在此。另设仅存在于测试种子的 **900001** 租户，只用于「跨租户不可见」等边界负向；它不代表首期平台业务租户，也不写入 base/full。 | D-04；整体规范 §6.2 |
| D-TD-04 | 角色只以**当前已落库**的 9 个 role_key／role_id 为准（见 §3.2）。不使用无据的角色码（CC-03）；角色→权限以现行 sys_role_menu 种子和已产出的 PERMISSION-MAP-001.csv（纯文本引用，未建链接）为准。admin 作为 000000 的 superadmin 测试登录账号；不为 000000 另造 superadmin QA 账号（ACC-11 的 role 1 只在 900001 边界用）。 | CC-03；base/full 种子；PRE-05 |
| D-TD-05 | 账号：admin + 9 个角色线账号（ACC-01–09；其中 ACC-06 是同角色 finance 第二人，9 个账号仅覆盖 8 个非 superadmin 的 role） + 1 个无权限账号 + 1 个跨租户边界账号 = 12 个条目。内容运营与内容审核员用**相同 nick_name** 证明权限按账号／角色而非姓名；无权限账号不挂任何 sys_user_role。 | TDD-001 §6；整体规范 §6.3 |
| D-TD-06 | 密码：admin 用 wiki 的 admin123；其余虚构账号统一本地测试口令 admin123（BCrypt 存储，不写明文 DB；文档中的口令只能用于本地 QA 库，禁止带入任何共享环境或生产）。 | TDD-001 §6；[开发环境](../../shanliuxue-admin/wiki/通用/开发环境.md) |
| D-TD-07 | 全部数据为**合成**：不抄生产／真实用户数据；手机号仅用 19900000001–19900000099 的占位段，邮箱用 @example.invalid，姓名与编号为虚构占位；证件号／银行卡号／影像不采用任何真实材料的副本。详 §4.1。 | TDD-001 §6；PIA-001；PRE-07 |
| D-TD-08 | 验证码**默认保持开启**：GET /auth/code 取 uuid → Redis db2 读 global:captcha_codes:&lt;uuid&gt; → 登录；该键登录校验时被删除，一次 uuid 只有一次机会。不得用 KEYS／FLUSHDB 清理；只删除本次 uuid。若必须临时关闭，只限本机启动参数 --captcha.enable=false，结束恢复并验 captchaEnabled 回到 true。 | TDD-001 §6；整体规范 §6.3；start-acceptance SKILL |
| D-TD-09 | 所有可逆开关按「快照 → 变更 → 断言 → finally 恢复 → 复核」执行；不许把验证码关闭或任何 auth bypass 写进 application*.yml 或提交；时间相关用测试库里的 DB 时间戳构造（NOW() 减偏移），不写死当前日期；可注入时钟待开发实现，本文不假称存在。 | TDD-001 §6；§4.13 |
| D-TD-10 | 清理以**整库重建**为主（停写 → 校验库名 → DROP／CREATE → base + QA seed）。运行中只删本次 fixture 创建的记录；不得删审计／财务类日志记录来「清理」。Redis 只删本次 uuid 的验证码键。 | TDD-001 §6 |
| D-TD-11 | 本轮**未执行**。未跑任何 DDL／seed／登录／TC；本文件只提供方案、预期与对应关系。MATRIX 的 result 不改为通过；GAP-001-21 与 PRE-06 不因本文存在而关闭。 | PRE-DEV-001 §3 |

## 3. 租户、角色与账号

### 3.1 租户

| 编号 | tenant_id | 名称 | 种子位置 | 用途 |
|---|---|---|---|---|
| T-01 | 000000 | 闪留学 | base 的 sys_tenant（id=1），既有 | 89 条 TC 的默认租户；admin 与 QA 账号均在此 |
| T-02 | 900001 | 隔离验证租户（虚构） | **仅** QA 测试种子新增 sys_tenant 行；不写入 base/full | 跨租户不可见（NFR-011／整体规范 §6.2）负向；不用于任何 TC-001–089 的正向断言 |

T-02 约束：sys_tenant 的公司名称为「隔离验证租户（虚构）」，contact_user_name 等为虚构；套餐可复制 000000 当前套餐的 menu_ids（sys_tenant_package），不新增生产套餐；expire_time 等不设真实日期；如要造账号，只造 ACC-11。不得把 900001 写进 base/full，也不得把它说成机构级租户隔离（D-04）。

### 3.2 9 个内置业务角色（当前已落库）

| role_id | role_key | role_name | 主要测试账号 |
|---:|---|---|---|
| 1 | superadmin | 超级管理员 | ACC-00 admin |
| 101 | operation_lead | 运营负责人 | ACC-01 |
| 102 | content_operator | 内容运营 | ACC-02 |
| 103 | content_auditor | 内容审核员 | ACC-03 |
| 104 | certification_auditor | 认证审核员 | ACC-04 |
| 105 | finance | 财务 | ACC-05、ACC-06 |
| 106 | customer_service | 客服 | ACC-07 |
| 107 | data_analyst | 数据分析 | ACC-08 |
| 108 | system_admin | 系统管理员 | ACC-09 |

说明：

- 角色行来自 base/full 的 I1-02 种子（is_builtin=1）；权限点行是 3001–3035 的 35 个；完整「角色→权限码→菜单→接口→负向用例」见 PRE-05 的 PERMISSION-MAP-001.csv（2026-12-20 已产出，纯文本引用，不建链接；未见其独立摘要/评审结论）。
- 旧模板角色 pm／developer 及 5–11 等仍存在于 base/full 模板数据中，**不在** 9 个业务角色内，不用于本文的账号；不得把它们当业务角色计数。
- 不得按角色名猜权限：一切权限码取自 sys_role_menu 与权限映射文档。当前 base/full 里的 35 个权限点是到功能级的种子，不是按钮／接口级完整授权。

### 3.3 测试账号清单（全部虚构；tenant 000000 除 ACC-11 外）

| 编号 | user_name | 预留 user_id | nick_name | 绑定角色 | 主要用途 |
|---|---|---:|---|---|---|
| ACC-00 | admin | 1（已有） | 运营（base 原值） | role_id 1 superadmin | TDD 的超级管理员登录；TC-049 的兜底审批人；admin/admin123 来自 wiki |
| ACC-01 | qa_ops_lead | 990000101 | 林知秋 | 101 operation_lead | 终审、积分／导出审批（TC-033、043、049、088） |
| ACC-02 | qa_content_operator | 990000102 | 周青禾 | 102 content_operator | 内容编辑、无权限负向（TC-001、045、048） |
| ACC-03 | qa_content_auditor | 990000103 | 周青禾（与 ACC-02 同名） | 103 content_auditor | UGC／举报／申诉审核（TC-015–019、063）；同名不同角色 |
| ACC-04 | qa_certification_auditor | 990000104 | 沈砚 | 104 certification_auditor | 教师／学生认证审核、待办（TC-003–007、052） |
| ACC-05 | qa_finance_a | 990000105 | 程一诺 | 105 finance | 汇款初审（TC-035、036、051、076） |
| ACC-06 | qa_finance_b | 990000106 | 程一宁 | 105 finance | 大额汇款第二人复核（TC-036）；同角色、不同账号 |
| ACC-07 | qa_customer_service | 990000107 | 唐棠 | 106 customer_service | 手机号脱敏、预约改派、线索、售后、积分申请（TC-002、026、027、072） |
| ACC-08 | qa_data_analyst | 990000108 | 陆见微 | 107 data_analyst | 看板、敏感导出申请人、停用账号探针（TC-043、046、083–086） |
| ACC-09 | qa_system_admin | 990000109 | 顾行 | 108 system_admin | 账号／角色／字典／系统参数（TC-046、087、089） |
| ACC-10 | qa_no_permission | 990000110 | 访客甲 | **不绑定 sys_user_role** | 无权限负向 40301；不是 9 个业务角色之一 |
| ACC-11 | qa_isolation_admin | 990000111 | 隔离管理员 | 1 superadmin（tenant 900001） | 仅跨租户边界负向（NFR-011）；不用于 TC-001–089 |

账号约定（QA seed 执行时对齐）：

- 所有 tenant_id=000000（ACC-11 除外）、user_type=sys_user、status=0、del_flag=0；初始二次验证关闭；邮箱可用 qa_&lt;name&gt;@example.invalid；手机号留空，不写明文（D-09）。
- 所有口令 = admin123；seed 用 BCrypt 编码后写 sys_user.password。不得把哈希或口令写进 EVD／截图／日志。
- sys_user_role 只给上表所列角色：ACC-05→105、ACC-06→105、ACC-07→106、ACC-08→107、ACC-09→108；ACC-10 没有任何 sys_user_role。
- 初始 9 个业务角色有 9 个可登录账号：ACC-00（role 1）＋ ACC-01–04、ACC-05、ACC-07–09 共 8 个账号覆盖 101–108；ACC-06 是同角色第二人，不增加角色数。ACC-10 与 ACC-11 是辅助账号，不算 9 个业务角色账号。
- 这些 user_id 990000101–990000111 只是测试库种子的预留区。插入前先按 user_name 查重，存在冲突就报错，不覆盖既有账号。
- ACC-02 与 ACC-03 共用 nick_name「周青禾」：只用于证明权限判定看账号和角色。脚本、证据必须写 user_name／user_id，不能靠昵称定位账号。
- 不把 QA 账号写入 base/full 或 sys_tenant_package；不把它们加入 BASE 的演示名单。

### 3.4 申请／审批分离（测试数据层面的关系）

| 场景 | 申请人 | 审批人（必须不同） | 相关 TC |
|---|---|---|---|
| 积分调整 1000 分（需审批） | ACC-07 qa_customer_service | ACC-01 qa_ops_lead | TC-033 |
| 积分调整自批负向 + 合法通过 | ACC-01 qa_ops_lead（先自试） | 拒绝后 ACC-00 admin | TC-088 |
| 含手机号订单导出 | ACC-08 qa_data_analyst | ACC-01 qa_ops_lead | TC-043 |
| 运营负责人本人申请敏感导出 | ACC-01 qa_ops_lead | ACC-00 admin（不得 self approve） | TC-049 |
| 大额汇款（≥50000 元）双人复核 | ACC-05 qa_finance_a（初审） | ACC-06 qa_finance_b（复核） | TC-036 |
| 永久封禁复核 | ACC-03 qa_content_auditor（申请／临时封禁） | ACC-01 或 ACC-00 | 按权限映射，待 PRE-05 |

「同一个人多角色也不能自批」：TC-088 直接用 ACC-01 验证（operation_lead 同时有 growth:points:adjust 与 growth:points:approve）；以实际种子权限为准。若 PERMISSION-MAP-001.csv 改了角色授权，按改后的角色选申请人，不自行补权限。

## 4. 虚构测试数据清单

### 4.1 合成 PII 规则和标记

- **绝不使用真实 PII**：不抄生产库、不抄用户申请表、不抄真实证件／照片／银行流水；不使用真实手机号、身份证号、银行卡号、真实姓名、真实学校联系人。
- 手机号仅用 19900000001–19900000099（连续占位）；昵称为自造中文名；邮箱用 @example.invalid 或 @qa.invalid；证件号／银行卡号只用无校验含义的合成占位串，密文字段按 D-09 三列模型（cipher/hash/mask）落库，不存明文。证件影像用带「QA-FIXTURE」水印的生成图，不使用真实材料。
- 严禁把合成值当可联系的真实信息；不拨打电话、不发短信、不做任何外部触达。截图／证据上的手机号必须仍是掩码。
- 素材 id／文件名／备注带 QA- 前缀（如 QA-UNI-001、QA-ORDER-001）；这是**测试库专属**标记，不写进 base/full 的演示数据（AGENTS 的拟真命名规则只针对 base/full 演示数据）。
- 出现「同名不同角色」的昵称仅用于权限测试，不代表任何真实自然人；如与现实姓名雷同，纯属巧合。
- 全部合成字段用法与法律定性待 [PIA-001](../00-governance/PIA-001.md)（PRE-07）法务／DPO 确认；本文不称已合规。

### 4.2 App 用户与认证夹具（slx_app_user、slx_student_certification、slx_teacher_certification、teacher_profile、teacher_profile_change、offer_wall_item、global_case）

| fixture key | 虚构昵称 | 手机占位 | identity ／ 关键状态 | 用于 TC |
|---|---|---|---|---:|
| U-PHONE | 沈知夏 | 19900000001 | high_school；normal；无认证 | 002（脱敏）、054 |
| U-STUDENT | 顾小满 | 19900000002 | college；学生认证 pending | 005 |
| U-TEACHER-1 | 陆明远 | 19900000003 | educator；教师认证 pending、attempt_no=1 | 003、004、044、052 |
| U-TEACHER-2 | 许知行 | 19900000004 | educator；教师认证 approved + teacher_profile；资料变更／offer 墙／案例均 pending | 006、007、013 |
| U-360 | 周予安 | 19900000005 | college；认证、预约、订单、积分流水、汇款、操作记录均有 | 054 |
| U-DELETE | 苏晚晴 | 19900000006 | college；deletion_status=申请中，apply_at=NOW()-1 DAY，effective_at=NOW()+6 DAY | 056 |
| U-MUTE | 陈一鸣 | 19900000007 | other；status normal | 055 |
| U-PTS100 | 阮小满 | 19900000008 | points_balance=100、points_frozen=0 | 033 |
| U-PTS119 | 梁清风 | 19900000009 | points_balance=119、points_frozen=5（可用 114） | 034 |
| U-REMIT2000 | 江予川 | 19900000010 | college；汇款 2000 元 pending | 035 |
| U-REMIT60000 | 池书远 | 19900000011 | college；汇款 60000 元 pending | 036 |
| U-REMIT-MISMATCH | 顾南栀 | 19900000012 | international；凭证金额与填写不一致 | 037 |
| U-PUSH3 | 徐闻 | 19900000013 | other；当日已收 3 条营销推送 | 039 |
| U-REMIT-SLA | 闵行之 | 19900000014 | college；汇款提交已超 1 个工作日仍待审 | 051 |
| U-AI | 云朵 | 19900000015 | college；AI 会话文本中含 19900000001 | 024 |
| U-COUPON | 何知意 | 19900000016 | college；持未用券、可发／可回收 | 032、074 |
| U-APPT | 温其琛 | 19900000017 | high_school；预约 pending；SLA 快照按当时配置 | 025、026、069 |
| U-AUTHOR | 童语 | 19900000018 | college；帖子／举报／申诉的数据主体 | 015–018、063、064 |

认证夹具键（数据状态，不是新表）：

| fixture key | 关键状态／值 | 用于 TC |
|---|---|---:|
| T-PENDING-1 | teacher_certification.status=pending，attempt_no=1，实名与学历材料齐 | 003、004、044、052 |
| T-PENDING-2 | 同 pending（与 T-PENDING-1 合起来正好 2 条） | 052 |
| S-PENDING-1 | student_certification.status=pending | 005 |
| T-CHANGE-1 | approved teacher 的 teacher_profile_change.status=pending | 006 |
| O-PENDING-1 | offer_wall_item.status=pending（U-TEACHER-2） | 007 |
| CASE-PENDING-1 | global_case.status=pending（U-TEACHER-2） | 013 |
| T-REJECTED-1 | 驳回原因非空、可重提（attempt_no 递增断言） | 004 |

认证材料 id（文件）只指向本地测试 OSS 里的合成 QA 水印文件；不引用真实文件。给 TC-052 预备「待审核认证数量=2」时，先在同一筛选范围清掉临时 pending 或新建数据，不能只看整个库的 COUNT。

### 4.3 院校与内容夹具（slx_university、faculty、faculty_major、university_program、university_admission_profile、league、major、ranking※、content_source、institution、credit_project、service_plan、lecture、city、app config 等）

| fixture key | 关键状态／值 | 用于 TC |
|---|---|---:|
| UNI-DRAFT-NO-EN | 院校草稿，缺英文名 | 008 |
| UNI-ONE-RANK | 仅录 USNEWS；QS／THE 空 | 009 |
| UNI-LIVE | 已发布，可用于下线 | 010 |
| MAJOR-1 | 已有专业 + 岗位薪资（major_career） | 011 |
| IMPORT-10-1BAD | 10 行榜单导入，其中 1 行院校名不存在 | 012 |
| INSTITUTION-A／ENROLL-PROJECT-A | 机构 A 已配二维码；招生项目归属 A | 014、078 |
| SOURCE-UNAUTH | content_source 授权状态未确认／未启用 | 048 |
| UNI-PANEL-BAD | 本科招生面板有录取率与费用区间，缺来源和更新日期 | 057 |
| FACULTY-2PROG | 院系下有 2 个招生项目 | 058 |
| LEAGUE-3 | 联盟有 3 所成员院校（有序） | 059 |
| CREDIT-PROJECT-1／CREDIT-INTRO-1、2 | 学分转化项目（院校、性质、人民币服务费、简介）+ 两个入口说明页 | 060 |
| SERVICE-PLAN-OFF | 所有服务方案均 off_shelf | 061 |
| LECTURE-1 | 科研讲座：视频、封面、时长、简介、相关院校、相关老师 | 062 |
| CITY-CONFIG-1 | 已启用某城市并设为热门；发现流按城市优先 | 065 |
| ADMISSION-FORM-4 | 录取率测试表单固定四字段 | 066 |

补充：大学榜单的 ranking_board／ranking_board_item（含未匹配行）按 TC-012／009 的导入数据生成；university_media、university_ranking、league_university 等只用与上述 fixture 关联的最小子集，不额外造数。所有院校／项目名都为虚构（如「星湾理工大学」「苍岚理工学院」）。

### 4.4 社区治理夹具（slx_sensitive_word、post、comment、discussion、report、appeal、post_review_log、topic 等）

| fixture key | 关键状态／值 | 用于 TC |
|---|---|---:|
| SW-BLOCK | 敏感词 level=block（如 QA 拦截词甲） | 015 |
| SW-REVIEW | 敏感词 level=review | 016、019 |
| POST-BLOCKED | 含 SW-BLOCK 的帖子，命中后自动下架 | 015 |
| POST-SUSPECT | 含 SW-REVIEW 的帖子，进入疑似队列 | 016 |
| REPORT-1／POST-REPORTED | 举报 pending，对应帖子待处理 | 017 |
| APPEAL-1／POST-TAKEN-DOWN | 帖子已下架；作者 7 天内已申诉 | 018 |
| COMMENT-SUSPECT／DISCUSSION-SUSPECT | 评论与院校讨论各 1 条命中送审词 | 063 |
| POST-APPROVED／TOPIC-1 | 已过审帖子、可用话题 | 064 |

举报人／发帖人用不同 user fixture（如 U-AUTHOR）；内容都为虚构文案，含 QA- 标记。post_review_log 只由实际审核动作产生，不手动伪造通过结果。

### 4.5 测试与智能夹具（rate_rule_version、rate_test_record、other_test*、ai_config、ai_session、ai_message、ai_usage_daily）

| fixture key | 关键状态／值 | 用于 TC |
|---|---|---:|
| RULE-DRAFT-FAIL | 规则草稿的回归用例有 1 条失败 | 020 |
| RULE-V1 | 已发布规则版本；发布后可新建测试记录 | 021 |
| RATE-RECORD-V1／RATE-RECORD-V2 | 两个不同规则版本的录取率测试记录 | 067 |
| OTHER-TEST-GAP | 其他测试结果区间有缺口 | 023 |
| AI-SESSION-PII | 用户与 AI 对话文本含 19900000001 | 024 |
| AI-USAGE-THRESHOLD | 当日 ai_usage_daily 累计成本达到 sys_config.ai_daily_cost_alert（该值默认 NULL，需要临时设置） | 050 |
| SIM-INPUT | 模拟器输入院校与四项成绩（不落库） | 022 |
| TRANSLATION-30D | 翻译开关开、中英语种、历史保留 30 天 | 068 |

### 4.6 预约与线索夹具（slx_appointment、appointment_log、lead、lead_follow）

| fixture key | 关键状态／值 | 用于 TC |
|---|---|---:|
| APPT-25H | 提交 NOW()-25 小时，status=pending，SLA 快照 24h | 025 |
| APPT-REASSIGN／TEACHER-A、TEACHER-B | 待处理预约，当前老师 A，可改派 B | 026 |
| LEAD-PENDING | 线索 status=pending | 027 |
| APPT-FROM-REPORT | 由录取率测试报告发起的预约 | 069 |
| APPT-OLD-24H | 改 sys_config 前创建的旧预约（SLA 仍按 24h） | 089 |

### 4.7 商品、订单与售后夹具（goods、order、order_item、order_delivery、order_status_log、payment_record、after_sale_ticket）

| fixture key | 关键状态／值 | 用于 TC |
|---|---|---:|
| GOODS-NO-PRICE | 商品积分价与现金价都为空 | 028 |
| ORDER-10-0-2 | 商品总价 10 元、运费 0 元、券抵扣 2 元 → 应付 8 元 | 029 |
| ORDER-DELIVERY-FAIL | 已支付订单自动发放失败，pending_delivery，有补发记录 | 030 |
| ORDER-PAY-TIMEOUT | 待付款已超过 15 分钟（建议 NOW()-16 分钟） | 031 |
| GOODS-ZERO-PRICE／GOODS-DRAFT／GOODS-ONSHELF | 两种价格都 0 的草稿、可删的草稿、已上架不可删 | 070 |
| GOODS-VIRTUAL-CONTENT | 链接／兑换码／课程入口之一已配置 | 071 |
| ORDER-PENDING-RECEIPT | 已支付、待收货订单（售后不改订单状态） | 072 |
| ORDER-DAY-SET | 同一日：支付成功、积分兑换、取消三类订单 | 073 |

### 4.8 优惠券与积分夹具（coupon_template、coupon_instance、points_ledger、points_adjustment、points_rule、user_task_progress）

| fixture key | 关键状态／值 | 用于 TC |
|---|---|---:|
| COUPON-49-LIMIT1 | 满 49 元可用、每人限领 1 张，未使用 | 032、074 |
| COUPON-INSTANCE-USED／UNUSED | 已使用不可回收；未使用可回收（原因必填） | 074 |
| POINTS-ADJ-1000 | 调整 1000 分、须审批的调整单（申请人生成） | 033、088 |
| POINTS-RULE-SIGNIN7 | 连续 7 日签到奖励规则 | 075 |
| TASK-DAILY-1 | 每日任务，每日只可奖励 1 次 | 075 |

另按 TDD 边界：999 分不触发审批、1000 分触发；每日上限边界 3／4 条推送（另见 §4.13）。

### 4.9 汇款夹具（remittance_account、remittance_record、remittance_review_log）

| fixture key | 关键状态／值 | 用于 TC |
|---|---|---:|
| REMITTANCE-2000 | 用户提交 2000 元凭证，pending | 035 |
| REMITTANCE-60000 | 用户提交 60000 元凭证，pending；≥50000 须双人 | 036 |
| REMITTANCE-MISMATCH | 凭证金额与填写不一致，驳回原因可同步 | 037 |
| REMITTANCE-SLA-1D | 提交已超 1 个工作日、仍 pending（建议 NOW()-3 DAY，避开工作日历边界） | 051 |
| REMITTANCE-ACCOUNT-NONE／ENABLED | 未配置启用的默认收款账户／临时启用后可见 | 047 |
| REMITTANCE-DAY-STATES | 当日：提交、通过、驳回、审核中四类记录 | 076 |

### 4.10 消息、客服、协议和 App 配置夹具

| fixture key | 关键状态／值 | 用于 TC |
|---|---|---:|
| MSG-TEMPLATE-VARS | 模板含 {teacher_name} 与 {order_no} | 038 |
| MSG-RECORDS | 站内信与推送记录，含各自已读状态 | 077 |
| CS-CONFIG-GLOBAL | 全局客服渠道／链接／电话／工作时间；与 INSTITUTION-A 的二维码并存 | 078 |
| AGREEMENT-V1／V2 | 用户协议 v1 已发布，可发 v2，v1 归档只读 | 079 |
| HOME-V1-PUBLISHED／HOME-V2 | 首页已发布 v1，可改后发 v2、回滚 | 040、041 |
| SWITCH-SOLUTION-OFF | 解决方案开关关闭（用于入口隐藏） | 042 |
| SEARCH-HOT-ACTIVE／EXPIRED | 搜索热词、热点在生效时间内与已过期各一组 | 080 |
| INVITE-OFF／ACTIVE | 邀请活动关闭或过期；另一个配置完整且开关有效 | 081 |
| ABOUT-US-CONFIG | App 展示版本号、客服电话、工作时间、下载页链接、生效协议版本 | 082 |

### 4.11 看板与指标夹具

| fixture key | 关键状态／值 | 用于 TC |
|---|---|---:|
| DASH-ANNOUNCEMENT-1／DASH-TODAY | 超级管理员公告；今日新增用户、预约、订单、待确认汇款各 1 | 053 |
| DASH-MULTIDAY | 多日运营数据（至少昨日与今日两套，含日活、支付金额、兑换数等） | 083 |
| FUNNEL-SIX-STAGES | 测试→报告查看→名师主页访问→预约→老师响应→完成 六阶段事件 | 084 |
| TOPIC-DASHBOARD-DATA | 用户／内容／预约／交易／社区／汇款／老师 7 个专题看板都有数据 | 085 |
| METRIC-DEF-V1 | 已确认冻结的 v1 指标口径（可改后发 v2） | 086 |

### 4.12 系统与权限夹具

| fixture key | 关键状态／值 | 用于 TC |
|---|---|---:|
| ROLE-PERMISSION-CHANGE | 内容运营角色权限的改前／改后快照（存在 Q-TD-02 冲突，见 §9） | 045 |
| DICT-TEST | 新字典类型 + 至少 2 个字典项（一个可停用、有排序） | 087 |
| SYS-CONFIG-BASELINE | base 的 sys_config 基线（§4.13）；改 12h 的临时值 | 089 |
| EXPORT-ORDER-PHONE | 含手机号的订单导出申请；对应 sys_export_task／审批 | 043、049 |
| APPROVAL-POINTS-1000 | 积分调整审批单（与 POINTS-ADJ-1000 同对象） | 088 |
| DICT／ROLE／USER 变更 | 运行期由管理员 API 产生，清理时随整库重建复原 | 045、046、087、089 |

### 4.13 边界值与时间值（不要写死「今天」）

| 项 | 取值（基线与边界） | 来源 |
|---|---|---|
| 预约响应时限 appointment_response_hours | 24 → TC-089 临时改 12；旧预约不回溯 | base sys_config |
| 预约超时 appointment_escalate_hours | 48 | base sys_config |
| 订单支付超时 order_pay_timeout_minutes | 15（用 NOW()-16 分钟造） | base sys_config |
| 自动确认收货 order_auto_confirm_days ／ 评价超时 | 7 天／15 天 | base sys_config |
| 推送每日上限 push_daily_limit | 3（当日已 3 条的用户再触发 → 频控） | base sys_config |
| 登录失败锁定 | 连续 5 次失败／锁 15 分钟 | base sys_config |
| 导出单次上限 export_max_rows | 50000 行；文件 24 小时有效；≤5 万行 | base sys_config／PRD |
| 汇款复核阈值 remittance_recheck_threshold | 50000 元；用 49999／50000／60000 边界 | base sys_config |
| 汇款审核时限 remittance_review_sla_workdays | 1 个工作日；造数用 NOW()-3 DAY 更稳 | base sys_config |
| AI 日成本告警 ai_daily_cost_alert | 默认 NULL（未配置不告警）；测试需临时设置值后再断言 | base sys_config |
| 积分调整审批阈值 | 999／1000；1000 触发审批 | TC-033／TDD |
| 优惠券门槛 | 满 49 元可用，每人限领 1 张 | TC-032 |
| 订单金额恒等式 | 10 - 2 + 0 = 8 元 | TC-029 |
| 积分可用值 | 119 - 5 = 114 | TC-034 |
| 公告可关闭时限 | 24 小时 | PRD／TC-053 |
| 申诉窗口 | 下架后 7 天内 | TC-018 |
| 注销冷静期 | 7 天；apply_at NOW()-1 DAY、effective_at NOW()+6 DAY | TC-056 |
| 缓存生效 | 发布／回滚 1 分钟内生效 | TC-040/041／PRD |
| 指标聚合更新 | 每日 03:00；待办类实时 | TC-086 |

时间相关造数统一用数据库 NOW() 的相对偏移（或测试执行时保存的 DB 时间），不能写死 2026-12-20；代码中若只能用 JVM 当前时间，则执行前对齐 DB 时间并在 EVD 记。**可注入时钟目前不存在**，本文不假称已实现；待开发提供 test-profile 时钟 seam 后再补。

## 5. 隔离测试库建立与清理步骤（未执行，待开发后跑）

> 以下命令仅为步骤草案／样例，不是已通过的命令；实际执行前要按当时 application 的配置键、SQL 文件版本与权限核对。本轮没有创建任何目录、脚本或数据库。**测试库只放本地，不放共享／staging／生产。**

### 5.1 命名与硬性守卫

- 库名固定 **shanliuxue_admin_test**；并行 runner 才可 shanliuxue_admin_test_&lt;runner&gt;（小写字母数字）。
- 所有写库命令前执行：SELECT DATABASE() 必须是白名单库名；不是就中止。shell 也要有相等／正则守卫。
- 禁止：对 shanliuxue_admin 执行任何 DDL／DML 写入；禁止 mysqldump 生产到测试；禁止把生产数据脱敏后当测试数据（达不到「无真实 PII」）。
- 凭据只从本机环境变量读取（MYSQL_QA_USER／MYSQL_QA_PASSWORD），不写进脚本、文档、提交或日志；本地默认值见 wiki，不在此重复。

### 5.2 建立步骤（S0→S7）

1. **S0 门禁**：确认 PRE-02 的 DDL 已可用、PRE-05 的权限映射已用（未满足则停）；确认这是本地机；github working tree 只读；记录 commit 与基线版本。
2. **S1 建库**：本地 MySQL 8 上 DROP IF EXISTS shanliuxue_admin_test → CREATE DATABASE（字符集／排序规则按 base 当时的定义，当前 base 是 utf8mb4/general_ci 语境，以文件为准）→ 再用 SELECT DATABASE() 复核。
3. **S2 导入 base**：把 backend/script/sql/base/ry_vue_5.X.sql 整份导入测试库（不是 full）。验收：导入退出码 0；base 表数量与种子一致（当前 57 张 CREATE TABLE，含 slx_appointment）。
4. **S3 补产品 DDL**：等 PRE-02 裁决后，把 DATA-001 的 84 张 NEW_SLX／EXTEND 变更按批准版应用到测试库（先用临时库 dry-run）。**当前 DDL-002 未执行，不能从 base 拿到完整业务表；没有这些表就无法跑全量 89 条。**
5. **S4 QA seed**：在测试库执行 QA seed（拟路径 §5.5，尚未创建）：先 sys_tenant(900001)/sys_role 状态确认，再 sys_user 990000101–111、sys_user_role、sys_role_menu 白名单检查、业务 fixtures。种子必须幂等（重复跑要么 skip，要么重启整库）。
6. **S5 校验**：按 fixture key 断言（不按全表 COUNT(*)——base 自带模板演示账号）；检查 9 个 role_key、12 个账号条目、同名账号、ACC-10 无角色、900001 只存在于测试种子；检查 sys_config 基线、CAPTCHA 配置 true；记 snapshot。
7. **S6 运行**：用外部化配置把后端数据源指向测试库，**不修改 application-dev.yml**；示例（待开发后确认能实际绑定此键）： --spring.datasource.dynamic.datasource.master.url=jdbc:mysql://127.0.0.1:3306/shanliuxue_admin_test?... 。必须用 SELECT DATABASE()／启动日志确认；错误地连到生产立刻停。前端仍按 5778，后端 8085（按 [start-acceptance SKILL](../../shanliuxue-admin/.qoder/skills/start-acceptance/SKILL.md)）。
8. **S7 跑测与留证**：执行当时用同一 commit、同一 seed、同一环境记录到 EVD；记录命令、时间、执行人、commit、DB 名、主要 seed key 与结果。未执行就没有 EVD。

### 5.3 运行期隔离规则

- 每个 TC 自建前置（以 fixture key 组合），不能用上一用例残留；唯一自然键用 QA-&lt;TC&gt;-&lt;runid&gt; 的格式（或固定 fixture key + 先清后建的幂等）。
- 一个 runner 独占一个 test 库；同一库不并发跑两个写测试 runner；并行要用独立 &lt;runner&gt; 库与独立 Redis uuid 列表（Redis 仍 db2，仅只删各自 uuid）。
- 测试中通过管理员 API 做的业务写操作会写审计日志；这些日志是正常证据，不删不改，清理只靠整库重建（只在测试库）。
- 不得创建「仅测试用」的绕过权限接口、跳过租户过滤器、或永久关闭验证码。

### 5.4 清理与复验

- **每次 suite 前**：重建 shanliuxue_admin_test（DROP→CREATE→base→DDL→QA seed）可消除残留；**suite 后**：确认执行的是测试库，可 DROP DATABASE 并在下次重建。丢库前先保存脱敏的日志／失败证据到临时证据目录；不要只删某条审计或财务记录来清理。
- 也可逐用例在 finally 手动撤：仅限本次 fixture 的数据（按 id / QA 自然键）；审计／财务记录不得单独删除。若无法干净撤销，整库重建；把「已重建」写入 EVD。
- **Redis**：仅 DEL 本次 GET /auth/code 得到的 uuid 对应的 global:captcha_codes:&lt;uuid&gt;（正常已被登录校验删除）。不得 KEYS *／SCAN 删除他人 key／FLUSHDB／FLUSHALL。结束后可对本次 uuid 列表做 EXISTS 检查（应为 0）。
- **配置与权限**：按 §7 的 finally 恢复并以快照比对。suite 结束后用干净的 base+QA seed 验证 sys_config 基线、role 权限基线、账号 status、验证码 captchaEnabled=true、权限负向 40301 仍生效。
- **复验**：清理后 SHOW DATABASES 确认测试库不在；确认 application*.yml、base/full、git 状态没有因测试发生更改（例如 git diff --exit-code 无变化）；任何失败都要留原样证据与 failure_reason，不能删失败证词。
- 保留：执行日志、命令、commit、DB 凭据不落盘／不入证；截图不出现真实或明文敏感。EVD 规范按 [TDD-001](../03-quality/TDD-001.md) §7 与 [MATRIX-001](../03-quality/MATRIX-001.md)。

### 5.5 拟新增的脚本（本轮未创建，别当存在）

| 拟路径 | 职责 | 状态 |
|---|---|---|
| scripts/qa/testdata/qa_seed.sql | 900001 租户、QA 账号、角色映射、业务 fixtures | 未创建／未执行 |
| scripts/qa/testdata/init-test-db.sh | 库名守卫、DROP／CREATE、导 base、校验 | 未创建／未执行 |
| scripts/qa/testdata/cleanup-test-db.sh | 库名守卫、重建／清理、Redis 只删本次 uuid | 未创建／未执行 |
| scripts/qa/testdata/read-captcha.sh | GET /auth/code → 读 Redis → 临时输出 code（不记入 EVD） | 未创建／未执行 |
| scripts/qa/testdata/verify-fixtures.sql | 按 fixture key 校验、基线 snapshot 比对 | 未创建／未执行 |

以上是**建议路径**，不是现有文件；不得为通过门禁而虚报存在。开发后落地须单独评审，不用本文替代。

## 6. Redis 验证码读取方案（未执行）

### 6.1 事实链（只读源码）

- 请求 **GET http://127.0.0.1:8085/auth/code**（无鉴权；start-acceptance SKILL 的同名端点）→ 返回 data: {captchaEnabled: boolean, uuid: string, img: string}。拿到 uuid 后，2 分钟 TTL 内可读。
- Redis key：**global:captcha_codes:&lt;uuid&gt;**；数据库 2；值是验证码答案（数学题是 SpEL 计算后的数字串）。常量 CAPTCHA_EXPIRATION=2 分钟。
- 登录（POST /auth/login）走 PasswordAuthStrategy：验证码开启时按 uuid 取 Redis → **先 deleteObject 再比较**。所以一个 uuid 只能尝试一次，错了必须重新 GET /auth/code。比较忽略大小写。
- 当前 login 请求有 @ApiEncrypt 加密体；不能手写明文 JSON 直发。用前端的 encryptRequestBody 逻辑／浏览器自动化；实际字段见 §1 与 CC-02。

### 6.2 读取步骤（待执行；一个登录一次）

1. GET /auth/code 并检查 data.captchaEnabled === true；若 false 或缺 uuid，直接中止该登录用例（不能把「无验证码」当通过）。
2. 记录 uuid 与发码时间（不把答案写进 EVD）；用单条命令读值：redis-cli --no-auth-warning -a "$QA_REDIS_PASSWORD" -n 2 GET "global:captcha_codes:$QA_CAPTCHA_UUID"。认证建议用 REDISCLI_AUTH 环境变量，不写命令行历史。
3. 读 TTL（应为 >0 且 ≤120 秒）与值（非空）；若过期重取 /auth/code；不要缓存太久。
4. 带 tenantId=000000、username、password、code=该值、uuid=该 uuid（以及 clientId、grantType 和加密体）请求登录；成功后在 Redis 用 EXISTS 确认该 key 已被删（应 0）。
5. 之后每个账号／每次登录都重新走 1–4；不要复用 uuid。若 /auth/code 触发限流（源码 RateLimiter 60 秒 10 次／IP），等待后再试，不关闭验证码。
6. 本次发过的 uuid 记到 run-local 列表；结束时逐个 EXISTS、必要时 DEL 自己 uuid 的 key；**禁止 KEYS/SCAN 全量清、FLUSHDB/FLUSHALL**。

### 6.3 临时关闭验证码（仅最后手段）

- 默认方案是读 Redis，**不建议关闭**。确需关闭：只允许本地开发机重启后端时追加启动参数 --captcha.enable=false（按 start-acceptance SKILL）；结束必须去掉参数重启，GET /auth/code 确认 captchaEnabled=true 且取码成功。
- 不得改 application.yml、不得提交、不要写入其它环境配置；不得为此新建永久开关。
- 关闭期间生成的登录 token／会话只能在测试库与本地用；记录状态并复原；若恢复失败，阻塞测试结论并报 S1。

## 7. 测试开关可逆方案

### 7.1 可逆开关白名单与回滚点

| 可变项 | 初始／基线 | 如何进入测试态（仅本地测试库） | 必须复原到 |
|---|---|---|---|
| captcha.enable（启动参数） | true | --captcha.enable=false（最后手段） | 去掉参数重启，GET /auth/code captchaEnabled=true |
| sys_config.appointment_response_hours | 24 | ACC-09 用管理员 API 改为 12（TC-089） | 24；旧预约的 SLA 快照不回溯 |
| sys_config.ai_daily_cost_alert | NULL | 临时设一个值后造 ai_usage_daily 达阈值（TC-050） | NULL（未配置不告警） |
| sys_config 其它阈值（§4.13） | base 当前值 | 只在该 TC 需要时临时改 | base 的完整快照 |
| slx_feature_switch／配置开关 | seed 基线 | 用配置 API 停用或启用（TC-042 等） | 快照原值；App 入口可见性前后对比 |
| sys_role_menu／角色权限 | seed 基线 | TC-045 改 content_operator 的权限（见 Q-TD-02） | 原授权 + 清权限缓存，/auth/me 权限码回到基线 |
| sys_user.status | normal | ACC-09 停用某 QA 账号（TC-046） | 恢复 normal；用该账号重新登录 |
| 首页配置／店铺内容版本 | v1 | 发布 v2、回滚等（TC-040、041、079） | 下一用例重建种子，不依赖上一条的 v2 |
| 数据时间戳 | NOW() 相对值 | 仅测试库 SQL 把 create_time 等设为 NOW()-N | 不要求恢复：测试库重来（任何最终态都归重建） |
| 可注入时钟 | 不存在 | 待开发实现，只许 test profile | 本文不承诺；不得用全局改 JVM 时间 |

### 7.2 通用回收协议（每个可逆开关都走）

1. **快照**：变更前读原值（通过 API／DB；记录到 run-local state；EVD 只记必要的元信息）。
2. **变更**：通过管理员 API 或测试库 SQL；记录操作者、时间、变更前后（脱敏）。
3. **断言**：按 TC 的预期；失败也继续进入 finally 恢复。
4. **finally 恢复**：用原值恢复（API 优先；SQL 仅测试库）；再次读取并断言与快照相等。
5. **suite 结束二次校验**：重读基线（sys_config、role_menu 计数、用户 status、captchaEnabled、无权限账号 40301）必须相等／仍生效；不通过就把结果标为「环境不可信／阻塞」，不能出通过证据。
6. **失败处理**：恢复失败立即停跑相关 TC、记 failure_reason，按 S1；不要为了通过删失败证据，也不要重跑覆盖。

### 7.3 禁止的「测试开关」

- 禁止任何形式的认证／授权 bypass：不加跳过 Sa-Token 拦截器的 header／接口，不临时把 URL 加白名单，不给无权限账号临时授权（TC-045 的权限修改是受控例外且必须复原）。
- 禁止把 captcha.enable=false 或固定测试密码写进 application*.yml／base／full／提交；
- 禁止长期留在生产式的 sys_config 值或用 SQL 直接改审计／日志。
- 禁止用未记录的全局时钟、全局时区或宿主机日期变更来「造时间」。

## 8. 与 TC 的对应

### 8.1 数据包到 TC 的覆盖概览

| 数据包（§4） | 主要 TC |
|---|---|
| §3 账号／角色／权限 + §4.12 系统 | 001、002、043、045、046、049、054、055、087、088、089 等 |
| §4.2 用户与认证 | 002–007、013、044、052、054–056 |
| §4.3 院校与内容 | 008–014、048、057–062、065、066、078 |
| §4.4 社区治理 | 015–019、063、064 |
| §4.5 测试与智能 | 020–024、050、066–068 |
| §4.6 预约与线索 | 025–027、069、089 |
| §4.7 商品／订单／售后 | 028–031、070–073 |
| §4.8 优惠券／积分 | 032–034、074、075 |
| §4.9 汇款 | 035–037、047、051、076 |
| §4.10 消息／客服／协议／App 配置 | 038–042、077–082 |
| §4.11 看板与指标 | 053、083–086 |

> 覆盖分组只方便导航。逐条对应以下表为准（89 条全部列到，一条不漏）。

### 8.2 逐条 TC 的前置数据（TC-001..TC-089）

| TC | 前置／数据 key（§3、§4） |
|---|---|
| TC-001 | ACC-02 内容运营已登录；调用教师入驻审核接口（无权限 → 40301） |
| TC-002 | U-PHONE；ACC-07 登录；缺敏感二次验证令牌 → 40103 |
| TC-003 | T-PENDING-1（老师已提交资料、实名、学历，pending） |
| TC-004 | T-PENDING-1 → 驳回 → 重提，attempt_no +1；T-REJECTED-1 的驳回原因可读 |
| TC-005 | S-PENDING-1 |
| TC-006 | T-CHANGE-1（approved teacher 的资料变更 pending） |
| TC-007 | O-PENDING-1 |
| TC-008 | UNI-DRAFT-NO-EN |
| TC-009 | UNI-ONE-RANK（只录 USNEWS） |
| TC-010 | UNI-LIVE |
| TC-011 | MAJOR-1（已有专业 + career 薪资） |
| TC-012 | IMPORT-10-1BAD（10 条中 1 条院校不存在） |
| TC-013 | CASE-PENDING-1 |
| TC-014 | INSTITUTION-A + ENROLL-PROJECT-A（机构二维码） |
| TC-015 | SW-BLOCK + POST-BLOCKED |
| TC-016 | SW-REVIEW + POST-SUSPECT |
| TC-017 | REPORT-1 + POST-REPORTED |
| TC-018 | APPEAL-1 + POST-TAKEN-DOWN（7 日内） |
| TC-019 | SW-REVIEW（新增送审词） |
| TC-020 | RULE-DRAFT-FAIL（回归 1 条失败） |
| TC-021 | RULE-V1；发布后新建测试用新版本 |
| TC-022 | SIM-INPUT（院校 + 四项成绩；不落库） |
| TC-023 | OTHER-TEST-GAP（结果区间有缺口） |
| TC-024 | AI-SESSION-PII |
| TC-025 | APPT-25H |
| TC-026 | APPT-REASSIGN + TEACHER-A／B |
| TC-027 | LEAD-PENDING |
| TC-028 | GOODS-NO-PRICE |
| TC-029 | ORDER-10-0-2（10 − 2 + 0 = 8） |
| TC-030 | ORDER-DELIVERY-FAIL |
| TC-031 | ORDER-PAY-TIMEOUT（NOW()-16 分钟） |
| TC-032 | COUPON-49-LIMIT1 |
| TC-033 | U-PTS100 + POINTS-ADJ-1000（ACC-07→ACC-01 审批） |
| TC-034 | U-PTS119（119−5=114） |
| TC-035 | U-REMIT2000 + REMITTANCE-2000 |
| TC-036 | U-REMIT60000 + REMITTANCE-60000（ACC-05/06 双人） |
| TC-037 | U-REMIT-MISMATCH + REMITTANCE-MISMATCH |
| TC-038 | MSG-TEMPLATE-VARS |
| TC-039 | U-PUSH3（当日已 3 条） |
| TC-040 | HOME-V1-PUBLISHED |
| TC-041 | HOME-V1-PUBLISHED → v2 → 回滚 |
| TC-042 | SWITCH-SOLUTION-OFF |
| TC-043 | EXPORT-ORDER-PHONE；ACC-08 申请 → ACC-01 审批 → 水印 |
| TC-044 | 对 T-PENDING-1 执行教师审核后查看操作日志 |
| TC-045 | ROLE-PERMISSION-CHANGE（Q-TD-02 冲突，待权限映射定稿） |
| TC-046 | ACC-09 停用 ACC-08（先登录）；验证 session_version／令牌失效 → 复原 |
| TC-047 | REMITTANCE-ACCOUNT-NONE → 配置 ENABLED 再测可见 |
| TC-048 | SOURCE-UNAUTH |
| TC-049 | EXPORT-OPS-SELF：ACC-01 申请 → ACC-00 审批 |
| TC-050 | AI-USAGE-THRESHOLD + AI 开关开 |
| TC-051 | REMITTANCE-SLA-1D |
| TC-052 | T-PENDING-1 + T-PENDING-2（认证审核员 ACC-04；待审核恰好 2） |
| TC-053 | DASH-ANNOUNCEMENT-1 + DASH-TODAY |
| TC-054 | U-360 |
| TC-055 | U-MUTE + ACC-07 有 user:status（Q-TD-02） |
| TC-056 | U-DELETE（7 天冷静期） |
| TC-057 | UNI-PANEL-BAD |
| TC-058 | FACULTY-2PROG |
| TC-059 | LEAGUE-3 |
| TC-060 | CREDIT-PROJECT-1 + CREDIT-INTRO-1／2 |
| TC-061 | SERVICE-PLAN-OFF |
| TC-062 | LECTURE-1 |
| TC-063 | COMMENT-SUSPECT + DISCUSSION-SUSPECT |
| TC-064 | POST-APPROVED + TOPIC-1 |
| TC-065 | CITY-CONFIG-1 |
| TC-066 | ADMISSION-FORM-4 |
| TC-067 | RATE-RECORD-V1 + RATE-RECORD-V2 |
| TC-068 | TRANSLATION-30D |
| TC-069 | APPT-FROM-REPORT |
| TC-070 | GOODS-ZERO-PRICE + GOODS-DRAFT + GOODS-ONSHELF |
| TC-071 | GOODS-VIRTUAL-CONTENT |
| TC-072 | ORDER-PENDING-RECEIPT |
| TC-073 | ORDER-DAY-SET |
| TC-074 | COUPON-49-LIMIT1 + COUPON-INSTANCE-USED／UNUSED |
| TC-075 | POINTS-RULE-SIGNIN7 + TASK-DAILY-1 |
| TC-076 | REMITTANCE-DAY-STATES |
| TC-077 | MSG-RECORDS |
| TC-078 | CS-CONFIG-GLOBAL + INSTITUTION-A |
| TC-079 | AGREEMENT-V1 → V2 |
| TC-080 | SEARCH-HOT-ACTIVE／EXPIRED |
| TC-081 | INVITE-OFF（关闭／过期）＋ INVITE-ACTIVE |
| TC-082 | ABOUT-US-CONFIG |
| TC-083 | DASH-MULTIDAY |
| TC-084 | FUNNEL-SIX-STAGES |
| TC-085 | TOPIC-DASHBOARD-DATA |
| TC-086 | METRIC-DEF-V1 |
| TC-087 | DICT-TEST |
| TC-088 | POINTS-ADJ-1000 + ACC-01 自试（拒不批）→ ACC-00 通过 |
| TC-089 | SYS-CONFIG-BASELINE（24→12）+ APPT-OLD-24H 不回溯 |

> 每行的「预期结果」不在这里重复，以冻结的 [TC-001-admin.md](../03-quality/TC-001-admin.md) 与 MATRIX 为准。本文只补前置数据与 fixture 对应。

## 9. 执行前待确认、契约差与法务点

### 9.1 新发现契约差（已由 lead 登记于 [CONTRACT-GAPS-001](../00-governance/CONTRACT-GAPS-001.md)，不自行裁决）

| 编号 | 发现（摘要） | 测试数据影响 |
|---|---|---|
| CC-01 | API-001 282 operation 中没有 **GET /auth/code** 验证码接口，但登录／start-acceptance 依赖；实际实现返回 {captchaEnabled, uuid, img} | 读 Redis 验证码需要该接口；是否补 x-extension 并定稿，待架构／API owner。本文按实际实现记步骤，不声称为契约覆盖。 |
| CC-02 | API-001-FIELDS-001 登录字段是 username/password/captchaCode/captchaUuid/mfaCode（未列 tenantId/clientId/grantType）；实际模板 LoginBody 是 tenantId/username/password/code/uuid/clientId/grantType，@ApiEncrypt 加密体，响应 snake_case access_token 等。两套都存在 | 测试用**实际可运行模板**写登录脚本，同时在笔记中保留两套差异；契约最终定稿前不宣称一致／已通过。 |
| CC-03 | 曾流传的 super_admin 等 role code 在仓库 docs／SQL 无据；以落库为准：superadmin、operation_lead、content_operator、content_auditor、certification_auditor、finance、customer_service、data_analyst、system_admin（role_id 1、101–108） | 本文账号角色全部按这些 role_key／role_id；不采信无据角色码 |

### 9.2 待确认／待办（Q-TD；需用户、产品、架构或运维确认）

| 编号 | 待确认 | 影响 |
|---|---|---|
| Q-TD-01 | PRE-02 的 DDL 未落：84 张 NEW_SLX 与 6 张 EXTEND 还未执行，当前 base 只有 slx_appointment；另 PRE-05 的 PERMISSION-MAP-001.csv 已产出（纯文本引用），但未见评审确认摘要，且其自身记有 Q-TD-02 冲突 | 测试库无法建完整业务表／完整权限。**阻塞**全量执行；只能做已验证的模板层。 |
| Q-TD-02 | 权限前提与 9×35 权限矩阵矛盾：TC-045 假设 内容运营 有 content:*:publish（矩阵中 content_operator 为 —）；TC-055 假设 客服 有 user:status（矩阵中 customer_service 为 —）。请 PRE-05／产品确认 | TC-045、TC-055 的 fixture 与期望资格待定；不自行补权限或改 TC。 |
| Q-TD-03 | 是否同意新增仅测试用的租户 900001（只入 QA seed，不入 base/full）与 12 个账号条目（含 admin，11 个新增 QA 账号）／预留 user_id；测试统一用 admin123 是否符合安全要求 | 若否，改账号命名与租户方案。需用户／安全签字（见 §9.3）。 |
| Q-TD-04 | 确认「base + QA seed、无 full 演示」；是否需要为 UI 走查另开独立环境（本文不含 UI 真实数据） | 避免把 full 的演示数据当测试数据。 |
| Q-TD-05 | 谁来提供并运行 init／cleanup 脚本、执行人／owner、EVD 路径；脚本目录用 scripts/qa/testdata/ 是否合适 | 未定，不阻塞文档但阻塞执行 |
| Q-TD-06 | 是否允许在测试库内用 SQL 回拨时间戳（非生产）及可注入时钟的开发排期 | 时间类 TC（025、031、051、056、089）需此方式；目前无时钟 seam |
| Q-TD-07 | CC-01／CC-02 的契约定稿与回归用例更新（auth code、登录 schema 加密、响应字段） | 登录脚本当前按实际模板；契约改动后要重核脚本 |

### 9.3 需用户／法务确认（不冒充已合规）

| 点 | 说明 | 需谁确认 |
|---|---|---|
| 合成 PII 的合法性定性 | 全部合成姓名／手机号／证件号占位／影像生成图，没有真实个人信息；是否可豁免同意、在截图／EVD 中放哪些字段，按 [PIA-001](../00-governance/PIA-001.md) PRE-07 由法务／DPO 确认。本文不称「PIA 通过」 | 法务／DPO |
| 未成年人合成数据 | 若 fixture 用到 high_school 等身份，按 PIA 的未成年人规则只做最少必要；是否可像普通测试一样生成、保留多久待法务定 | 法务／DPO |
| 数据保留与清理 | 测试库 drop／重建及临时 EVD 脱敏截图保留多久、是否需要记录；以及财务／审计类日志≥18 个月／5 年的生产要求不适用于此测试库（须确认） | 法务／DPO、运维 |
| 跨境／共享 | 测试数据不离开本地；若未来用第三方 OCR／模型或外部测试平台，另做 PIA；本文不出境 | 法务／DPO |
| 测试口令 | 本地 admin123 与 QA 统一测试口令的使用范围、是否允许写进文档（不写生产口令） | 用户／安全 |
| 租户 900001 与额外 QA 账号 | 是否接受在测试库增加边界租户／12 个账号（D-TD-03、D-TD-05） | 用户／产品 |

### 9.4 跟踪

- 本文件对应 PRE-DEV-001 的 PRE-06、GAP-001-21；**未关闭**（判据 §0.3 未满足）。
- 所有 CC／Q 的进展由 lead 汇总；本文不改写其他冻结／既有文档，不更新 README／IDREG（回填留给 lead）。
- 下次复评：开发前（PRE-02、PRE-05 完成时）或开发拿到实现后；未执行前不得更新 MATRIX 的 result，不得生成 EVD 或声称「可自主验收」。

## 附录 A. 命令样例（未执行，仅示意）

这一节只补充 §5／§6 的命令形状，便于开发后落地；当前**没有执行**。凭据从环境变量取得，不要把密码写进命令或文档。

### A.1 只读检查

    mysql --protocol=TCP -h 127.0.0.1 -P 3306 -u "$QA_MYSQL_USER" -p -N -e "SELECT @@hostname, @@port; SHOW DATABASES LIKE 'shanliuxue_admin%';"
    redis-cli --no-auth-warning -a "$QA_REDIS_PASSWORD" -n 2 PING

### A.2 重建 + 导入 base（必须已通过 §5.1 守卫）

    export QA_DB=shanliuxue_admin_test
    case "$QA_DB" in
      shanliuxue_admin_test|shanliuxue_admin_test_[a-z0-9]*) ;;
      *) echo "REFUSE: QA_DB 不在白名单"; exit 1 ;;
    esac
    mysql --protocol=TCP -h 127.0.0.1 -P 3306 -u "$QA_MYSQL_USER" -p -e "DROP DATABASE IF EXISTS $QA_DB; CREATE DATABASE $QA_DB DEFAULT CHARACTER SET utf8mb4;"
    mysql --protocol=TCP -h 127.0.0.1 -P 3306 -u "$QA_MYSQL_USER" -p --default-character-set=utf8mb4 "$QA_DB" < shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql
    mysql ... "$QA_DB" -e "SELECT DATABASE(); SHOW TABLES LIKE 'slx_%';"
    # 然后（仅 PRE-02 的 DDL 获批准后）执行已批准的测试库 DDL 与 QA seed；本轮无该文件。

### A.3 验证码（在 /auth/code 的响应里取 uuid；示例只读）

    curl -sS http://127.0.0.1:8085/auth/code
    redis-cli --no-auth-warning -a "$QA_REDIS_PASSWORD" -n 2 GET "global:captcha_codes:$QA_CAPTCHA_UUID"
    redis-cli --no-auth-warning -a "$QA_REDIS_PASSWORD" -n 2 TTL "global:captcha_codes:$QA_CAPTCHA_UUID"

### A.4 清理（仅测试库；先确认 SELECT DATABASE()）

    mysql ... -e "DROP DATABASE IF EXISTS $QA_DB;"
    redis-cli --no-auth-warning -a "$QA_REDIS_PASSWORD" -n 2 DEL "global:captcha_codes:$QA_CAPTCHA_UUID"

注意：A.2 的 DROP DATABASE 是破坏性操作，只可对已经验证过的 shanliuxue_admin_test（或白名单 runner 后缀）使用；生产、开发库 shanliuxue_admin 不得使用。A.3 的 GET 结果和验证码答案是临时敏感值，不写进 EVD。

