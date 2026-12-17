---
project_id: shanliuxue
doc_id: APP-TECH-README
doc_type: README
spec_version: 1.0.0
status: 已冻结
owner: 架构
updated_at: 2026-12-17
changelog:
  - 0.1.0 | 2026-12-17 | App 技术文档索引（SDD-002/API-002/DATA-002/API-INDEX-002）
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
---

# App 技术文档索引 APP-TECH-README（草稿）

> 状态：草稿 / 未冻结 / 未实现。技术栈与仓库为建议假设（待用户确认），对应 CLAR-001 与 ADR-013。

## 1. 本轮新增（只新增这些文件）

| 文件 | 内容 |
|---|---|
| `SDD-002-app.md` | App 端 SDD：架构、21 模块→85 REQ 映射、状态管理、导航、数据/缓存、认证隐私、AI/翻译/内容安全、离线降级、测试/构建/环境、ADR-013 |
| `API-002-app.yaml` | OpenAPI 3.1.0；`x-doc-id: API-002`、`x-spec-version: 0.1.0`、`x-status: 草稿`；155 个 operation / 138 个 path，全部带 `x-api-id: API-APP-…`；`x-requirement-coverage` 覆盖 85 条 REQ |
| `DATA-002-app.md` | App 数据对象、与 DATA-001 的 95 张 TDD 逻辑表关系、schema_version、缓存/清理、PII/保留、数据获取契约、缺表登记 |
| `API-INDEX-002.csv` | 85 行 SC-090..174 的**主映射**（sc_id,api_id,x-method,x-path,note），供 MATRIX.api_id 回链 |

## 2. 校验（2026-12-17，草稿级）

- OpenAPI：`openapi: 3.1.0`；`openapi-spec-validator.validate()` 通过；paths=138，operations=155，x-api-id 155 个且唯一。
- REQ 覆盖：`x-requirement-coverage` 85/85 条 REQ-APP 有引用，所有 `x-api-id` 均存在于 paths。
- API-INDEX：85 行（SC-090..174）、85 个唯一 SC，`sc_id/api_id/x-method/x-path` 与 API-002 完全一致；无缺行。
- 以上仅为文档结构与映射校验，**不是**接口实现、联调、验收或测试通过的证据（无 EVD、无代码、无环境）。

## 3. 怎么用

- 回溯：`API-INDEX-002.csv.sc_id → api_id`；详细 REQ→API 多对多映射见 `API-002-app.yaml` 的 `x-requirement-coverage`。
- 读顺序：SDD-002 §1–§2（假设/ADR-013）→ §4（模块映射）→ §5–§10（落点）→ API-002 `info` + `x-conventions` + `x-gaps` → DATA-002 §4/§6。
- MATRIX 回填建议（由主线做，本子任务未改 MATRIX）：把 `API-INDEX-002.csv` 的 `api_id` 按 `sc_id` 填入 `MATRIX.csv.api_id`。**这是主映射建议，不是已验证支持**；一个 SC 的其余 API 见 note 的 supporting 列与 x-requirement-coverage。

## 4. 关键假设与缺口（必须先确认）

- **CLAR-001 未关闭**：Flutter 单代码库、Riverpod/go_router/Dio、`shanliuxue-app/` 仓库、`/api/app/*` 前缀、消费端 Bearer 会话均为「建议假设（待用户确认）」，仅写入 ADR-013（SDD-002 §2.2），不得开始实现。
- **CLAR-009 未决**：API 暂按成功 `code=200` 的 `R<T>` 信封 + App 游标页（`{items,nextCursor,hasMore,total}`）；与 API-001 的共享领域/信封/权限码尚未对齐。
- **数据缺表**：DATA-002 §4.3 登记 11 项 App 缺口（关注、收藏、选校、翻译历史、播放进度、签到、设备、同意记录等，TDD 95 表没有）；未改 DATA-001，需主线补。
- **第三方/子流程未展开**：见 API-002 `x-gaps`（语音翻译、活体 ticket、offer 墙分页、专业子列表、邀请明细、埋点通道、申诉状态查询等）。
- **未改**：CLAR-REG-001、IDREG-001、README.md、MATRIX.csv、任何其他文档；CLAR-001 的假设登记、ADR-013 索引与 MATRIX.api_id 回填由主线另行写回。
- 设计稿缺页 GAP-001-19、PIA/未成年人 GAP-001-22、无 App 工程 GAP-001-11 仍开放。

## 5. 下一步（建议）

1. 用户确认或否决 ADR-013（技术栈/仓库/API 前缀/会话）。
2. 主线写回 CLAR-001 假设、CLAR-009 裁决；把 API-INDEX 主映射填入 MATRIX.api_id。
3. 补 DATA-001 缺表/物理映射（CLAR-007/011），评审 API-002 与 API-001 共享领域一致性。
4. 建 App 工程与最小冒烟之前，先满足 AGENTS.md §0 的冻结/门禁条件。