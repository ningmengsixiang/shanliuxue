---
project_id: shanliuxue
doc_id: IDREG-001
doc_type: IDREG
spec_version: 0.1.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-17
changelog:
  - 0.1.0 | 2026-12-17 | 首次登记：REQ-ADM 001–080、SC/TC 001–051、US/TK 001–015 与文档编号
  - 0.1.0 | 2026-12-17 | 补齐：REQ-APP 001–085、SC/TC 090–174、TC 090–103（NFR）、TC 189–194（NFR-APP）、US/TK 101–180、US/TK-APP 001–085；SC/TC 052–089 覆盖剩余 38 条 ADM REQ
---

# ID 登记 IDREG-001

> **重要**：本登记是 0.1.0 草稿的候选编号，不是已冻结的编号。`ADM-Mxx-yy` 为原 PRD 的需求编号（legacy_id，永久保留）；`REQ-ADM-###`/`REQ-APP-###` 为统一规范号。映射须经确认后才可写入冻结基线。

## 1. 号段

| 类型 | 已用 | 保留/增量 | 说明 |
|---|---|---|---|
| REQ-ADM | 001–080 | 081–099；101–199 | 80 条管理端需求（按 PRD 序号排序） |
| REQ-APP | 001–085 | 086–099；101–199 | 85 条 App 需求（由 App PRD V1.2 拆分） |
| NFR | 001–014 | 015–099 | 管理端 NFR |
| NFR-APP | 001–006 | 007–099 | App NFR |
| US | 001–015（模块 Epics）、101–180（逐 REQ） | 181 起 | `US-001..015` 为模块级候选；`US-101..180` 是逐 REQ 规范故事 |
| TK | 101–180 | 181 起 | 与 US-101..180 一一对应；US-001..015 各有同名 TK-001..015 仅 Epic 级 |
| US-APP | 001–085 | 086 起 | App 逐 REQ 故事 |
| TK-APP | 001–085 | 086 起 | App 逐 REQ 任务 |
| SC | 001–089（ADM）、090–174（APP） | 175–999 | `SC-###` 与 BDD-ADM 或 App BDD 场景一一对应，顺序见 §3/§5 |
| TC | 001–089（ADM）、090–103（ADM NFR）、104–188（APP）、189–194（APP NFR） | 195 起 | 与 SC/NFR 一一对应；见 TC-001..004 |
| BDD | `BDD-001`（ADM 12 files）、`BDD-002`（APP 21 files） | — | 多文件共用 doc_id |
| API | `API-001`（ADM）、`API-002`（APP） | 待定 | x-api-id 分配见 API-INDEX/契约（待子任务补齐）；MATRIX.api_id 回链 |
| EVD | 0 | 001 起 | 尚无验收证据 |
| CLAR | 001–017 | 018 起 | 见 CLAR-REG-001 |
| GAP | 001-01..001-30 | — | 工作产物内编号 |
| RISK | 001–020 | 021 起 | 见 RISK-001 |
| ADR | 001–012 + ADR-013（App） | 014 起 | 管理端 D-01..D-12；App 技术选型 ADR-013 |
| CR | 0 | 001 起 | 无变更请求 |

## 2. REQ-ADM ↔ legacy 映射（80 条）

| req_id | legacy_id | 模块 | 标题 | SC |
|---|---|---|---|---|
| REQ-ADM-001 | ADM-M01-01 | 工作台 | 待办汇总 | SC-052 |
| REQ-ADM-002 | ADM-M01-02 | 工作台 | 概览与公告 | SC-053 |
| REQ-ADM-003 | ADM-M02-01 | 用户管理 | 用户列表与检索 | SC-002 |
| REQ-ADM-004 | ADM-M02-02 | 用户管理 | 用户详情 360 | SC-054 |
| REQ-ADM-005 | ADM-M02-03 | 用户管理 | 用户状态管理 | SC-055 |
| REQ-ADM-006 | ADM-M02-04 | 用户管理 | 账号注销管理 | SC-056 |
| REQ-ADM-007 | ADM-M03-01 | 认证与审核 | 学生实名审核 | SC-005 |
| REQ-ADM-008 | ADM-M03-02 | 认证与审核 | 教师入驻审核 | SC-003;SC-004 |
| REQ-ADM-009 | ADM-M03-03 | 认证与审核 | 教师资料变更审核 | SC-006 |
| REQ-ADM-010 | ADM-M03-04 | 认证与审核 | offer 墙审核 | SC-007 |
| REQ-ADM-011 | ADM-M04-01 | 内容管理 | 院校基础信息 | SC-048 |
| REQ-ADM-012 | ADM-M04-02 | 内容管理 | 院校排名维护 | SC-009 |
| REQ-ADM-013 | ADM-M04-03 | 内容管理 | 院校招生面板 | SC-057 |
| REQ-ADM-014 | ADM-M04-04 | 内容管理 | 院系与招生项目 | SC-058 |
| REQ-ADM-015 | ADM-M04-05 | 内容管理 | 院校联盟 | SC-059 |
| REQ-ADM-016 | ADM-M04-06 | 内容管理 | 专业库 | SC-011 |
| REQ-ADM-017 | ADM-M04-07 | 内容管理 | 排名榜单 | SC-012 |
| REQ-ADM-018 | ADM-M04-08 | 内容管理 | 全球案例 | SC-013 |
| REQ-ADM-019 | ADM-M04-09 | 内容管理 | 招生项目 | SC-014 |
| REQ-ADM-020 | ADM-M04-10 | 内容管理 | 学分转化 | SC-060 |
| REQ-ADM-021 | ADM-M04-11 | 内容管理 | 服务方案 | SC-061 |
| REQ-ADM-022 | ADM-M04-12 | 内容管理 | 科研讲座 | SC-062 |
| REQ-ADM-023 | ADM-M04-13 | 内容管理 | 内容发布与版本 | SC-008;SC-010 |
| REQ-ADM-024 | ADM-M05-01 | 社区治理 | 帖子审核与处置 | SC-015;SC-016 |
| REQ-ADM-025 | ADM-M05-02 | 社区治理 | 评论与讨论审核 | SC-063 |
| REQ-ADM-026 | ADM-M05-03 | 社区治理 | 敏感词库 | SC-019 |
| REQ-ADM-027 | ADM-M05-04 | 社区治理 | 举报处理 | SC-017 |
| REQ-ADM-028 | ADM-M05-05 | 社区治理 | 申诉复核 | SC-018 |
| REQ-ADM-029 | ADM-M05-06 | 社区治理 | 精选与话题运营 | SC-064 |
| REQ-ADM-030 | ADM-M05-07 | 社区治理 | 城市分发配置 | SC-065 |
| REQ-ADM-031 | ADM-M06-01 | 测试与智能 | 录取率测试表单配置 | SC-066 |
| REQ-ADM-032 | ADM-M06-02 | 测试与智能 | 规则版本与阈值 | SC-021 |
| REQ-ADM-033 | ADM-M06-03 | 测试与智能 | 规则模拟与回归 | SC-020;SC-022 |
| REQ-ADM-034 | ADM-M06-04 | 测试与智能 | 测试记录 | SC-067 |
| REQ-ADM-035 | ADM-M06-05 | 测试与智能 | 其他测试题库 | SC-023 |
| REQ-ADM-036 | ADM-M06-06 | 测试与智能 | AI 小闪配置 | SC-050 |
| REQ-ADM-037 | ADM-M06-07 | 测试与智能 | AI 会话审计 | SC-024 |
| REQ-ADM-038 | ADM-M06-08 | 测试与智能 | 翻译配置 | SC-068 |
| REQ-ADM-039 | ADM-M07-01 | 预约与线索 | 预约列表与详情 | SC-069 |
| REQ-ADM-040 | ADM-M07-02 | 预约与线索 | 改派与关闭 | SC-026 |
| REQ-ADM-041 | ADM-M07-03 | 预约与线索 | SLA 超时监控 | SC-025 |
| REQ-ADM-042 | ADM-M07-04 | 预约与线索 | 留资线索 | SC-027 |
| REQ-ADM-043 | ADM-M08-01 | 商品管理 | 商品管理 | SC-070 |
| REQ-ADM-044 | ADM-M08-02 | 商品管理 | 上下架与排序 | SC-028 |
| REQ-ADM-045 | ADM-M08-03 | 商品管理 | 虚拟交付配置 | SC-071 |
| REQ-ADM-046 | ADM-M09-01 | 订单与售后 | 订单列表与详情 | SC-029 |
| REQ-ADM-047 | ADM-M09-02 | 订单与售后 | 虚拟发货与补发 | SC-030 |
| REQ-ADM-048 | ADM-M09-03 | 订单与售后 | 订单关闭与备注 | SC-031 |
| REQ-ADM-049 | ADM-M09-04 | 订单与售后 | 售后工单 | SC-072 |
| REQ-ADM-050 | ADM-M09-05 | 订单与售后 | 订单对账 | SC-073 |
| REQ-ADM-051 | ADM-M10-01 | 优惠券与积分 | 优惠券模板 | SC-032 |
| REQ-ADM-052 | ADM-M10-02 | 优惠券与积分 | 定向发放与回收 | SC-074 |
| REQ-ADM-053 | ADM-M10-03 | 优惠券与积分 | 积分规则 | SC-075 |
| REQ-ADM-054 | ADM-M10-04 | 优惠券与积分 | 积分调整与审批 | SC-033 |
| REQ-ADM-055 | ADM-M10-05 | 优惠券与积分 | 积分流水 | SC-034 |
| REQ-ADM-056 | ADM-M11-01 | 汇款审核 | 收款账户管理 | SC-047 |
| REQ-ADM-057 | ADM-M11-02 | 汇款审核 | 汇款凭证审核 | SC-035;SC-036;SC-037;SC-051 |
| REQ-ADM-058 | ADM-M11-03 | 汇款审核 | 汇款统计与导出 | SC-076 |
| REQ-ADM-059 | ADM-M12-01 | 消息与客服 | 消息模板 | SC-038 |
| REQ-ADM-060 | ADM-M12-02 | 消息与客服 | 推送任务 | SC-039 |
| REQ-ADM-061 | ADM-M12-03 | 消息与客服 | 消息记录 | SC-077 |
| REQ-ADM-062 | ADM-M12-04 | 消息与客服 | 客服配置 | SC-078 |
| REQ-ADM-063 | ADM-M12-05 | 消息与客服 | 协议版本 | SC-079 |
| REQ-ADM-064 | ADM-M13-01 | App 配置中心 | 首页配置 | SC-040 |
| REQ-ADM-065 | ADM-M13-02 | App 配置中心 | 搜索与热词 | SC-080 |
| REQ-ADM-066 | ADM-M13-03 | App 配置中心 | 开关中心 | SC-042 |
| REQ-ADM-067 | ADM-M13-04 | App 配置中心 | 邀请活动 | SC-081 |
| REQ-ADM-068 | ADM-M13-05 | App 配置中心 | 版本与关于我们 | SC-082 |
| REQ-ADM-069 | ADM-M13-06 | App 配置中心 | 发布与回滚 | SC-041 |
| REQ-ADM-070 | ADM-M14-01 | 数据看板 | 运营总览 | SC-083 |
| REQ-ADM-071 | ADM-M14-02 | 数据看板 | 转化漏斗 | SC-084 |
| REQ-ADM-072 | ADM-M14-03 | 数据看板 | 专题看板 | SC-085 |
| REQ-ADM-073 | ADM-M14-04 | 数据看板 | 指标口径与导出 | SC-086 |
| REQ-ADM-074 | ADM-M15-01 | 系统管理 | 后台账号 | SC-046 |
| REQ-ADM-075 | ADM-M15-02 | 系统管理 | 角色权限 | SC-001;SC-045 |
| REQ-ADM-076 | ADM-M15-03 | 系统管理 | 数据字典 | SC-087 |
| REQ-ADM-077 | ADM-M15-04 | 系统管理 | 操作日志 | SC-044 |
| REQ-ADM-078 | ADM-M15-05 | 系统管理 | 导出中心 | SC-043;SC-049 |
| REQ-ADM-079 | ADM-M15-06 | 系统管理 | 审批中心 | SC-088 |
| REQ-ADM-080 | ADM-M15-07 | 系统管理 | 系统参数 | SC-089 |

## 3. ADM BDD ↔ SC ↔ TC 映射（89 条）

| BDD | req_id | SC | TC | 优先级 | core | 标题 |
|---|---|---|---|---|---|---|
| BDD-ADM-001 | REQ-ADM-075 | SC-001 | TC-001 | P0 | 是 | 无权限访问被拒绝 |
| BDD-ADM-002 | REQ-ADM-003 | SC-002 | TC-002 | P0 | 是 | 手机号默认脱敏 |
| BDD-ADM-003 | REQ-ADM-008 | SC-003 | TC-003 | P0 | 是 | 教师入驻审核通过 |
| BDD-ADM-004 | REQ-ADM-008 | SC-004 | TC-004 | P0 | 是 | 教师入驻驳回后可重提 |
| BDD-ADM-005 | REQ-ADM-007 | SC-005 | TC-005 | P0 | 是 | 学生实名审核通过 |
| BDD-ADM-006 | REQ-ADM-009 | SC-006 | TC-006 | P1 | 是 | 教师资料变更未通过不影响线上 |
| BDD-ADM-007 | REQ-ADM-010 | SC-007 | TC-007 | P0 | 是 | offer 墙审核与下架 |
| BDD-ADM-008 | REQ-ADM-023 | SC-008 | TC-008 | P0 | 是 | 院校发布必填校验 |
| BDD-ADM-009 | REQ-ADM-012 | SC-009 | TC-009 | P0 | 是 | 三源排名缺失展示破折号 |
| BDD-ADM-010 | REQ-ADM-023 | SC-010 | TC-010 | P0 | 是 | 院校下线后 App 不可见 |
| BDD-ADM-011 | REQ-ADM-016 | SC-011 | TC-011 | P1 | 是 | 专业岗位薪资保存 |
| BDD-ADM-012 | REQ-ADM-017 | SC-012 | TC-012 | P1 | 是 | 榜单导入匹配失败提示 |
| BDD-ADM-013 | REQ-ADM-018 | SC-013 | TC-013 | P0 | 是 | 案例审核发布 |
| BDD-ADM-014 | REQ-ADM-019 | SC-014 | TC-014 | P1 | 是 | 招生项目客服二维码按机构 |
| BDD-ADM-015 | REQ-ADM-024 | SC-015 | TC-015 | P0 | 是 | 帖子命中拦截词自动下架 |
| BDD-ADM-016 | REQ-ADM-024 | SC-016 | TC-016 | P0 | 是 | 疑似帖子人工下架 |
| BDD-ADM-017 | REQ-ADM-027 | SC-017 | TC-017 | P0 | 是 | 举报成立联动下架 |
| BDD-ADM-018 | REQ-ADM-028 | SC-018 | TC-018 | P0 | 是 | 申诉复核恢复 |
| BDD-ADM-019 | REQ-ADM-026 | SC-019 | TC-019 | P1 | 是 | 敏感词送审等级生效 |
| BDD-ADM-020 | REQ-ADM-033 | SC-020 | TC-020 | P0 | 是 | 回归未通过禁止发布 |
| BDD-ADM-021 | REQ-ADM-032 | SC-021 | TC-021 | P0 | 是 | 发布后新测试使用新版本 |
| BDD-ADM-022 | REQ-ADM-033 | SC-022 | TC-022 | P1 | 否 | 模拟器不落库 |
| BDD-ADM-023 | REQ-ADM-035 | SC-023 | TC-023 | P1 | 是 | 其他测试结果区间校验 |
| BDD-ADM-024 | REQ-ADM-037 | SC-024 | TC-024 | P1 | 是 | AI 会话审计脱敏 |
| BDD-ADM-025 | REQ-ADM-041 | SC-025 | TC-025 | P0 | 是 | 预约超时标色与催办 |
| BDD-ADM-026 | REQ-ADM-040 | SC-026 | TC-026 | P0 | 是 | 预约改派 |
| BDD-ADM-027 | REQ-ADM-042 | SC-027 | TC-027 | P1 | 是 | 留资线索状态流转 |
| BDD-ADM-028 | REQ-ADM-044 | SC-028 | TC-028 | P0 | 是 | 商品上架校验 |
| BDD-ADM-029 | REQ-ADM-046 | SC-029 | TC-029 | P0 | 是 | 订单金额恒等式 |
| BDD-ADM-030 | REQ-ADM-047 | SC-030 | TC-030 | P0 | 是 | 虚拟发货失败与补发 |
| BDD-ADM-031 | REQ-ADM-048 | SC-031 | TC-031 | P0 | 是 | 待付款 15 分钟自动取消 |
| BDD-ADM-032 | REQ-ADM-051 | SC-032 | TC-032 | P1 | 是 | 优惠券门槛与限领 |
| BDD-ADM-033 | REQ-ADM-054 | SC-033 | TC-033 | P0 | 是 | 积分调整 1000 分需审批 |
| BDD-ADM-034 | REQ-ADM-055 | SC-034 | TC-034 | P1 | 是 | 积分余额与可用积分 |
| BDD-ADM-035 | REQ-ADM-057 | SC-035 | TC-035 | P0 | 是 | 汇款审核通过回写 App |
| BDD-ADM-036 | REQ-ADM-057 | SC-036 | TC-036 | P0 | 是 | 大额汇款双人复核 |
| BDD-ADM-037 | REQ-ADM-057 | SC-037 | TC-037 | P0 | 是 | 汇款驳回原因同步 |
| BDD-ADM-038 | REQ-ADM-059 | SC-038 | TC-038 | P1 | 是 | 消息模板变量渲染 |
| BDD-ADM-039 | REQ-ADM-060 | SC-039 | TC-039 | P1 | 是 | 推送频控 |
| BDD-ADM-040 | REQ-ADM-064 | SC-040 | TC-040 | P0 | 是 | 首页配置草稿不影响线上 |
| BDD-ADM-041 | REQ-ADM-069 | SC-041 | TC-041 | P0 | 是 | 首页配置发布与回滚 |
| BDD-ADM-042 | REQ-ADM-066 | SC-042 | TC-042 | P0 | 是 | 开关关闭后入口隐藏 |
| BDD-ADM-043 | REQ-ADM-078 | SC-043 | TC-043 | P0 | 是 | 敏感导出需审批与水印 |
| BDD-ADM-044 | REQ-ADM-077 | SC-044 | TC-044 | P0 | 是 | 操作日志完整记录 |
| BDD-ADM-045 | REQ-ADM-075 | SC-045 | TC-045 | P1 | 否 | 权限变更立即生效 |
| BDD-ADM-046 | REQ-ADM-074 | SC-046 | TC-046 | P0 | 是 | 停用账号后令牌立即失效 |
| BDD-ADM-047 | REQ-ADM-056 | SC-047 | TC-047 | P0 | 是 | 未配置收款账户时 App 不展示汇款入口 |
| BDD-ADM-048 | REQ-ADM-011 | SC-048 | TC-048 | P0 | 是 | 未授权数据源禁止批量导入 |
| BDD-ADM-049 | REQ-ADM-078 | SC-049 | TC-049 | P1 | 否 | 导出审批人不可自批 |
| BDD-ADM-050 | REQ-ADM-036 | SC-050 | TC-050 | P1 | 是 | AI 日成本告警不自动停服 |
| BDD-ADM-051 | REQ-ADM-057 | SC-051 | TC-051 | P1 | 否 | 汇款审核 SLA 超时 |
| BDD-ADM-052 | REQ-ADM-001 | SC-052 | TC-052 | P0 | 是 | 待办汇总与列表筛选联动 |
| BDD-ADM-053 | REQ-ADM-002 | SC-053 | TC-053 | P0 | 是 | 工作台概览与可关闭公告 |
| BDD-ADM-054 | REQ-ADM-004 | SC-054 | TC-054 | P0 | 是 | 用户详情 360 只读汇总 |
| BDD-ADM-055 | REQ-ADM-005 | SC-055 | TC-055 | P0 | 是 | 禁言与封禁须填写理由并留日志 |
| BDD-ADM-056 | REQ-ADM-006 | SC-056 | TC-056 | P1 | 是 | 账号注销冷静期内登录自动撤销 |
| BDD-ADM-057 | REQ-ADM-013 | SC-057 | TC-057 | P0 | 是 | 院校招生面板的录取率与费用区间校验 |
| BDD-ADM-058 | REQ-ADM-014 | SC-058 | TC-058 | P0 | 是 | 存在关联项目时禁止删除院系 |
| BDD-ADM-059 | REQ-ADM-015 | SC-059 | TC-059 | P1 | 是 | 院校联盟成员拖拽排序同步 App |
| BDD-ADM-060 | REQ-ADM-020 | SC-060 | TC-060 | P1 | 是 | 学分转化项目上下架与入口说明页 |
| BDD-ADM-061 | REQ-ADM-021 | SC-061 | TC-061 | P1 | 是 | 服务方案未上架时隐藏入口 |
| BDD-ADM-062 | REQ-ADM-022 | SC-062 | TC-062 | P1 | 是 | 科研讲座录播发布信息完整 |
| BDD-ADM-063 | REQ-ADM-025 | SC-063 | TC-063 | P0 | 是 | 评论与院校讨论审核下架 |
| BDD-ADM-064 | REQ-ADM-029 | SC-064 | TC-064 | P1 | 是 | 帖子加精与话题置顶维护 |
| BDD-ADM-065 | REQ-ADM-030 | SC-065 | TC-065 | P1 | 是 | 城市配置只影响圈子发现流 |
| BDD-ADM-066 | REQ-ADM-031 | SC-066 | TC-066 | P0 | 是 | 录取率测试表单固定四字段 |
| BDD-ADM-067 | REQ-ADM-034 | SC-067 | TC-067 | P1 | 是 | 测试记录按规则版本筛选并查看报告 |
| BDD-ADM-068 | REQ-ADM-038 | SC-068 | TC-068 | P1 | 是 | 翻译配置与共享成本告警 |
| BDD-ADM-069 | REQ-ADM-039 | SC-069 | TC-069 | P0 | 是 | 预约列表与详情字段完整 |
| BDD-ADM-070 | REQ-ADM-043 | SC-070 | TC-070 | P0 | 是 | 商品价格至少一项大于零且仅草稿可删 |
| BDD-ADM-071 | REQ-ADM-045 | SC-071 | TC-071 | P0 | 是 | 虚拟交付方式与失败补发记录 |
| BDD-ADM-072 | REQ-ADM-049 | SC-072 | TC-072 | P1 | 是 | 售后工单登记不改变订单状态 |
| BDD-ADM-073 | REQ-ADM-050 | SC-073 | TC-073 | P1 | 是 | 订单按日对账汇总与导出 |
| BDD-ADM-074 | REQ-ADM-052 | SC-074 | TC-074 | P1 | 是 | 优惠券定向发放与回收限制 |
| BDD-ADM-075 | REQ-ADM-053 | SC-075 | TC-075 | P0 | 是 | 积分规则防刷与每日上限 |
| BDD-ADM-076 | REQ-ADM-058 | SC-076 | TC-076 | P1 | 是 | 汇款统计与导出审批 |
| BDD-ADM-077 | REQ-ADM-061 | SC-077 | TC-077 | P1 | 是 | 消息记录按用户模板分类查询 |
| BDD-ADM-078 | REQ-ADM-062 | SC-078 | TC-078 | P1 | 是 | 客服配置按机构与全局生效 |
| BDD-ADM-079 | REQ-ADM-063 | SC-079 | TC-079 | P1 | 是 | 协议版本发布与旧版归档只读 |
| BDD-ADM-080 | REQ-ADM-065 | SC-080 | TC-080 | P1 | 是 | 搜索热词与热点生效时间生效 |
| BDD-ADM-081 | REQ-ADM-067 | SC-081 | TC-081 | P1 | 是 | 邀请活动过期或关闭时自动停用 |
| BDD-ADM-082 | REQ-ADM-068 | SC-082 | TC-082 | P1 | 是 | 关于我们内容与生效协议版本一致 |
| BDD-ADM-083 | REQ-ADM-070 | SC-083 | TC-083 | P0 | 是 | 运营总览指标卡与日期环比 |
| BDD-ADM-084 | REQ-ADM-071 | SC-084 | TC-084 | P1 | 是 | 转化漏斗按身份与时间筛选 |
| BDD-ADM-085 | REQ-ADM-072 | SC-085 | TC-085 | P1 | 是 | 专题看板可跳转对应明细 |
| BDD-ADM-086 | REQ-ADM-073 | SC-086 | TC-086 | P1 | 是 | 指标口径版本化与聚合口径 |
| BDD-ADM-087 | REQ-ADM-076 | SC-087 | TC-087 | P0 | 是 | 数据字典维护与停用 |
| BDD-ADM-088 | REQ-ADM-079 | SC-088 | TC-088 | P0 | 是 | 审批中心必须申请人与审批人分离 |
| BDD-ADM-089 | REQ-ADM-080 | SC-089 | TC-089 | P0 | 是 | 系统参数修改后新计算按新阈值生效 |

## 4. App REQ ↔ SC ↔ TC 映射（85 条）

| REQ-APP | 标题 | 优先级 | SC | TC | US-APP |
|---|---|---|---|---|---|
| REQ-APP-001 | 登录方式与账号创建 | P0 | SC-090 | TC-104 | US-APP-001 |
| REQ-APP-002 | 协议默认不勾选与登录拦截 | P0 | SC-091 | TC-105 | US-APP-002 |
| REQ-APP-003 | 找回密码与重置密码 | P0 | SC-092 | TC-106 | US-APP-003 |
| REQ-APP-004 | 首次登录身份选择与路由 | P0 | SC-093 | TC-107 | US-APP-004 |
| REQ-APP-005 | 账号设置切换身份与数据范围 | P0 | SC-094 | TC-108 | US-APP-005 |
| REQ-APP-006 | 首页双卡与金刚区按身份配置 | P0 | SC-095 | TC-109 | US-APP-006 |
| REQ-APP-007 | 首页内容区块与更多入口 | P0 | SC-096 | TC-110 | US-APP-007 |
| REQ-APP-008 | 首页消息红点与异常态 | P0 | SC-097 | TC-111 | US-APP-008 |
| REQ-APP-009 | 院校列表、搜索与筛选 | P0 | SC-098 | TC-112 | US-APP-009 |
| REQ-APP-010 | 院校联盟页 | P0 | SC-099 | TC-113 | US-APP-010 |
| REQ-APP-011 | 院校详情与三源排名 | P0 | SC-100 | TC-114 | US-APP-011 |
| REQ-APP-012 | 招生面板与四个功能入口 | P0 | SC-101 | TC-115 | US-APP-012 |
| REQ-APP-013 | 院系 Tab 与院系详情 | P0 | SC-102 | TC-116 | US-APP-013 |
| REQ-APP-014 | 院校讨论列表与发布入口 | P0 | SC-103 | TC-117 | US-APP-014 |
| REQ-APP-015 | 详情底部操作（选校、对比、录取率、收藏、名师咨询） | P0 | SC-104 | TC-118 | US-APP-015 |
| REQ-APP-016 | 排名榜单列表与筛选 | P1 | SC-105 | TC-119 | US-APP-016 |
| REQ-APP-017 | 排名列表与排行简介 | P1 | SC-106 | TC-120 | US-APP-017 |
| REQ-APP-018 | 专业列表、分类与搜索 | P0 | SC-107 | TC-121 | US-APP-018 |
| REQ-APP-019 | 专业详情与岗位薪资来源 | P0 | SC-108 | TC-122 | US-APP-019 |
| REQ-APP-020 | 全球案例列表与筛选 | P0 | SC-109 | TC-123 | US-APP-020 |
| REQ-APP-021 | 案例详情与互动 | P0 | SC-110 | TC-124 | US-APP-021 |
| REQ-APP-022 | 招生项目列表与筛选 | P0 | SC-111 | TC-125 | US-APP-022 |
| REQ-APP-023 | 招生项目详情与机构客服二维码 | P0 | SC-112 | TC-126 | US-APP-023 |
| REQ-APP-024 | 名师列表搜索与筛选 | P0 | SC-113 | TC-127 | US-APP-024 |
| REQ-APP-025 | 名师主页信息与关注 | P0 | SC-114 | TC-128 | US-APP-025 |
| REQ-APP-026 | 预约表单字段与校验 | P0 | SC-115 | TC-129 | US-APP-026 |
| REQ-APP-027 | 预约提交、通知与响应规则 | P0 | SC-116 | TC-130 | US-APP-027 |
| REQ-APP-028 | 名师咨询为前置实名条件 | P0 | SC-117 | TC-131 | US-APP-028 |
| REQ-APP-029 | 学分转化列表与筛选 | P1 | SC-118 | TC-132 | US-APP-029 |
| REQ-APP-030 | 学分转化详情与联系老师留资 | P1 | SC-119 | TC-133 | US-APP-030 |
| REQ-APP-031 | 服务方案列表/详情与无内容隐藏 | P1 | SC-120 | TC-134 | US-APP-031 |
| REQ-APP-032 | 科研讲座列表与详情 | P1 | SC-121 | TC-135 | US-APP-032 |
| REQ-APP-033 | 讲座播放（第三方录播） | P1 | SC-122 | TC-136 | US-APP-033 |
| REQ-APP-034 | 录取率测试入口与选择院校 | P0 | SC-123 | TC-137 | US-APP-034 |
| REQ-APP-035 | 成绩表单固定四字段与动态满分 | P0 | SC-124 | TC-138 | US-APP-035 |
| REQ-APP-036 | 可解释规则模型与匹配档位 | P0 | SC-125 | TC-139 | US-APP-036 |
| REQ-APP-037 | 测试报告内容与免责声明 | P0 | SC-126 | TC-140 | US-APP-037 |
| REQ-APP-038 | 测试报告分享脱敏 | P0 | SC-127 | TC-141 | US-APP-038 |
| REQ-APP-039 | 其他测试列表与答题流程 | P1 | SC-128 | TC-142 | US-APP-039 |
| REQ-APP-040 | 其他测试结果与配置开放门槛 | P1 | SC-129 | TC-143 | US-APP-040 |
| REQ-APP-041 | 综合搜索页与搜索历史 | P1 | SC-130 | TC-144 | US-APP-041 |
| REQ-APP-042 | 综合搜索结果、防抖与空态 | P1 | SC-131 | TC-145 | US-APP-042 |
| REQ-APP-043 | AI小闪首页与对话入口 | P1 | SC-132 | TC-146 | US-APP-043 |
| REQ-APP-044 | AI 额度 8000 字与耗尽引导 | P1 | SC-133 | TC-147 | US-APP-044 |
| REQ-APP-045 | AI 内容安全、免责声明与会话删除 | P1 | SC-134 | TC-148 | US-APP-045 |
| REQ-APP-046 | AI 总开关与老师/学生一致性 | P1 | SC-135 | TC-149 | US-APP-046 |
| REQ-APP-047 | 翻译首页与语言对 | P1 | SC-136 | TC-150 | US-APP-047 |
| REQ-APP-048 | 翻译结果与第三方 OCR/翻译 | P1 | SC-137 | TC-151 | US-APP-048 |
| REQ-APP-049 | 翻译历史 30 天与删除 | P1 | SC-138 | TC-152 | US-APP-049 |
| REQ-APP-050 | 圈子发现页与关注/商城入口 | P0 | SC-139 | TC-153 | US-APP-050 |
| REQ-APP-051 | 城市定位与城市分发范围 | P0 | SC-140 | TC-154 | US-APP-051 |
| REQ-APP-052 | 帖子详情与评论/点赞/收藏 | P0 | SC-141 | TC-155 | US-APP-052 |
| REQ-APP-053 | 发布帖子与草稿 | P0 | SC-142 | TC-156 | US-APP-053 |
| REQ-APP-054 | 圈子搜索、热点与话题页 | P0 | SC-143 | TC-157 | US-APP-054 |
| REQ-APP-055 | 先发后审、举报下架与7日申诉 | P0 | SC-144 | TC-158 | US-APP-055 |
| REQ-APP-056 | 消息中心四类消息与未读状态 | P0 | SC-145 | TC-159 | US-APP-056 |
| REQ-APP-057 | 推送策略与每日上限 | P0 | SC-146 | TC-160 | US-APP-057 |
| REQ-APP-058 | 我的首页与入口 | P0 | SC-147 | TC-161 | US-APP-058 |
| REQ-APP-059 | 个人主页/他人主页与关注列表 | P0 | SC-148 | TC-162 | US-APP-059 |
| REQ-APP-060 | 积分与签到任务 | P0 | SC-149 | TC-163 | US-APP-060 |
| REQ-APP-061 | 我的收藏六类 | P0 | SC-150 | TC-164 | US-APP-061 |
| REQ-APP-062 | 我的选校、标签与两所院校对比 | P0 | SC-151 | TC-165 | US-APP-062 |
| REQ-APP-063 | 学生实名认证 | P0 | SC-152 | TC-166 | US-APP-063 |
| REQ-APP-064 | 邀请好友活动 | P1 | SC-153 | TC-167 | US-APP-064 |
| REQ-APP-065 | 关于我们与协议入口 | P0 | SC-154 | TC-168 | US-APP-065 |
| REQ-APP-066 | 账号设置、隐私与支付设置 | P0 | SC-155 | TC-169 | US-APP-066 |
| REQ-APP-067 | 账号注销与7天冷静期 | P0 | SC-156 | TC-170 | US-APP-067 |
| REQ-APP-068 | 咨询记录与状态 | P0 | SC-157 | TC-171 | US-APP-068 |
| REQ-APP-069 | 汇款（凭证模式）入口与账户门槛 | P0 | SC-158 | TC-172 | US-APP-069 |
| REQ-APP-070 | 汇款凭证上传与状态 | P0 | SC-159 | TC-173 | US-APP-070 |
| REQ-APP-071 | 商城首页与商品详情 | P1 | SC-160 | TC-174 | US-APP-071 |
| REQ-APP-072 | 确认订单与支付方式 | P1 | SC-161 | TC-175 | US-APP-072 |
| REQ-APP-073 | 购物车与结算 | P1 | SC-162 | TC-176 | US-APP-073 |
| REQ-APP-074 | 付款成功页与购物消息 | P1 | SC-163 | TC-177 | US-APP-074 |
| REQ-APP-075 | 订单状态机与列表 | P1 | SC-164 | TC-178 | US-APP-075 |
| REQ-APP-076 | 优惠券领取与使用 | P1 | SC-165 | TC-179 | US-APP-076 |
| REQ-APP-077 | 积分余额与可用积分、兑换扣减 | P1 | SC-166 | TC-180 | US-APP-077 |
| REQ-APP-078 | 购物消息、足迹与商城搜索 | P1 | SC-167 | TC-181 | US-APP-078 |
| REQ-APP-079 | 教育从业者入驻流程与未认证态 | P0 | SC-168 | TC-182 | US-APP-079 |
| REQ-APP-080 | 老师基本资料与多选上限 | P0 | SC-169 | TC-183 | US-APP-080 |
| REQ-APP-081 | 老师实名与学历认证 | P0 | SC-170 | TC-184 | US-APP-081 |
| REQ-APP-082 | 老师版首页与我的页 | P0 | SC-171 | TC-185 | US-APP-082 |
| REQ-APP-083 | 老师个人主页、资料编辑与动态发布 | P0 | SC-172 | TC-186 | US-APP-083 |
| REQ-APP-084 | offer 墙维护与审核 | P0 | SC-173 | TC-187 | US-APP-084 |
| REQ-APP-085 | 我的学生（预约处理） | P0 | SC-174 | TC-188 | US-APP-085 |

## 5. NFR ↔ TC 映射

| NFR | TC | 优先级 | 对象 |
|---|---|---|---|
| NFR-001 | TC-090 | P0 | 性能：后台列表/详情/状态提交 |
| NFR-002 | TC-091 | P1 | 性能：数据看板首屏与更新 |
| NFR-003 | TC-092 | P1 | 导出上限与异步完成 |
| NFR-004 | TC-093 | P1 | 并发与 App 读 P95 |
| NFR-005 | TC-094 | P1 | 上传大小与视频分片 |
| NFR-006 | TC-095 | P0 | 认证、锁定、MFA 与会话空闲 |
| NFR-007 | TC-096 | P0 | 敏感字段加密存储与索引 |
| NFR-008 | TC-097 | P0 | 私有文件桶与访问留痕 |
| NFR-009 | TC-098 | P0 | 隐私最小必要与未成年人保护 |
| NFR-010 | TC-099 | P0 | 审计日志不可变与留存 |
| NFR-011 | TC-100 | P0 | 服务端权限边界 |
| NFR-012 | TC-101 | P0 | 可用性、备份与恢复演练 |
| NFR-013 | TC-102 | P1 | 浏览器与分辨率兼容 |
| NFR-014 | TC-103 | P1 | 数据统计维度与埋点 |
| NFR-APP-001 | TC-189 | P1 | 兼容与性能 |
| NFR-APP-002 | TC-190 | P0 | 敏感数据加密与访问留痕 |
| NFR-APP-003 | TC-191 | P0 | 隐私、个性化开关与未成年人 |
| NFR-APP-004 | TC-192 | P0 | AI 与内容安全 |
| NFR-APP-005 | TC-193 | P1 | 关键埋点 8 类 |
| NFR-APP-006 | TC-194 | P1 | 币种与数据来源口径 |

## 6. 文档编号（本轮）

`CONST-001` `CLAR-REG-001` `PROFILE-001` `PACKAGE-001` `STANDARDS-001` `INV-001` `GAP-001` `MIG-001` `IDREG-001` `SELFCHECK-001` `READINESS-001` `READINESS-002` `ROADMAP-001` `RISK-001` `ASSETS-001` `PRD-001` `PRD-002` `US-001` `US-002` `US-003` `PDD-001` `UI-001` `SDD-001` `SDD-002` `API-001` `API-002` `DATA-001` `DATA-002` `BDD-001` `BDD-002` `TDD-001` `TDD-002` `TC-001` `TC-002` `TC-003` `TC-004` `MATRIX-001` `DIFF-001` `SUBMIT-001` `REL-001` `OPS-001` `ACCEPT-001`

## 7. 不回收/不改号规则

- 编号一旦落在冻结版本里：不重排、不复用、不回收；废止对象保留 ID 并指向替代。
- 本轮无已冻结编号，因此以上均为**首次分配候选**；如与用户既有编号体系冲突，以用户既有编号为准并在下一版统一。
