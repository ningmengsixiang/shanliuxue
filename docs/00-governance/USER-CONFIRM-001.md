---
project_id: shanliuxue
doc_id: USER-CONFIRM-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-20
changelog:
  - 0.1.0 | 2026-12-20 | 汇总需要用户/产品/法务/架构确认的文档与编号，供逐项签认
---

# 待确认文档包 USER-CONFIRM-001

开发保持暂停。以下文档里有明确编号的待确认项；**在确认前不得恢复开发**。按优先级阅读即可。

## 1. 必看（按顺序）

| 文档 | 待确认项 | 需谁确认 |
|---|---|---|
| [DDL-REVIEW-001.md](DDL-REVIEW-001.md) | R-01..R-13（DDL-002 §7 的 13 类裁决）+ §5.1 的 F-01/F-02（预约 id 自增与 TDD 不一致、DDL 列数差） | 架构/数据负责人 |
| [PERMISSION-MAP-001.md](PERMISSION-MAP-001.md) | PM-OPEN-01..15：角色码、只读冲突(18)、API-only 权限(79)、通配符权限(19)、数据范围、sys:role:edit 等 | 用户/产品/架构/安全 |
| [PIA-001.md](PIA-001.md) | PIA-O-01..20：主体/DPO、合法性基础、未成年人、保留期、出境、供应商、权利入口、法务签署 | 用户/法务/DPO |
| [DESIGN-TRACE-001.md](DESIGN-TRACE-001.md) | C-01..C-05（产品/法务冲突）+ 13 项缺页（P0 9 项）；最高优先「我的学生」P0 | 产品/设计/法务 |
| [DESIGN-TOKEN-DECISION-001.md](../02-design/DESIGN-TOKEN-DECISION-001.md) | 是否确认 design-tokens.json v2.0.0 唯一真源、C1–C9 冲突采用值，并按 CR 回写冻结文档 | 设计/架构 |
| [TEST-DATA-001.md](../04-delivery/TEST-DATA-001.md) | Q-TD-01..07：测试账号/租户 900001、隔离库、时间回拨、owner，及 CC-01/02 登录契约差 | 用户/安全/测试 |
| [RELEASE-READINESS-001.md](../04-delivery/RELEASE-READINESS-001.md) | Q-RR-01..09：旧模板菜单/角色/账号清理、数据范围、tenant_package、性能环境、owner、凭据轮换 | 产品/运维/安全 |
| [RF-RESOLUTIONS-001.md](RF-RESOLUTIONS-001.md) | RF-01..19 的裁决确认（尤其 RF-03 枚举、RF-04 敏感头、1.2.0 延后项） | 用户/架构 |
| [CONTRACT-GAPS-001.md](CONTRACT-GAPS-001.md) | CC-01：缺 `GET /auth/code`；CC-02：登录字段/响应不一致；CC-03：角色码只有落库一套可用 | 架构/API owner |
| [CLAR-CORRIGENDA-001.md](CLAR-CORRIGENDA-001.md) | 仅读时纠偏，无新增确认；确认 17 条 CLAR 作为现行结论 | 文档治理（知会即可） |

## 2. 建议回复格式

```text
DDL-REVIEW-001：R-01..R-13 全批准 / 部分批准（写编号）；F-01/F-02 采 ___
PERMISSION-MAP-001：角色码选 PRD 旧码 / I1-02 role_key / 其他；PM-OPEN-02 ... 采 ___
PIA-001：法务由 ___ 确认；未成年人开放方案选 ___
DESIGN-TRACE-001：缺页补稿 / 降期；C-01 售后 Tab 选 ___；C-02 学生活体选 ___
DESIGN-TOKEN-DECISION-001：确认真源 JSON v2.0.0 及采用值
TEST-DATA-001：Q-TD-01..07 采 ___
RELEASE-READINESS-001：Q-RR-01..09 采 ___
RF-RESOLUTIONS-001 / CONTRACT-GAPS-001：确认 / 调整编号
```

## 3. 相关台账

- [PRE-DEV-001.md](PRE-DEV-001.md) — 开发前缺口总台账（10 项交付已完成，待确认项仍开）
- [READINESS-003.md](READINESS-003.md) — 当前就绪度：文档性前置已补齐到可评审，待确认前不恢复开发

任何一项有调整，请写对应的编号与结论；我会回写文档、更新台账，再等全部签认后才恢复开发。
