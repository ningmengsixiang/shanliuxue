---
project_id: shanliuxue
doc_id: API-001-README
doc_type: README
spec_version: 1.0.0
status: 已冻结
owner: 架构
updated_at: 2026-12-17
changelog:
  - 0.1.0 | 2026-12-17 | 新建：API-001 管理端契约的覆盖、假设、待确认与校验说明
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
---

# API-001 管理端 API 契约说明（0.1.0 草稿）

> 本文件是 [API-001.yaml](API-001.yaml) 的配套说明，**未冻结**；不得据此认定实现/验收通过。

## 1. 交付物

| 文件 | 作用 |
|---|---|
| [API-001.yaml](API-001.yaml) | OpenAPI 3.1.0 草稿：208 条 path、282 个 operation、282 个唯一 `x-api-id` |
| [API-INDEX-001.csv](API-INDEX-001.csv) | 89 条管理端 SC 的 `bdd_id,req_id,sc_id,api_id,x-method,x-path,note` 候选映射（89 行） |
| 本文件 | 覆盖、假设、待确认与校验记录 |

输入依据：`docs/02-design/SDD-001.md`、`docs/00-governance/CLAR-REG-001.md`、`docs/01-requirements/PRD-002-admin.md`、`docs/03-quality/bdd/BDD-001-*.feature`、`docs/03-quality/MATRIX.csv`、`闪留学运营管理端技术方案与开发规格_TDD_V1.1.md` §5、`admin_spec/openapi_admin_v1.yaml`（legacy seed，只读）、`admin_spec/traceability.csv`。**未修改 `docs/03-quality/MATRIX.csv`，也未修改根目录 md、`admin_spec/` 或 `shanliuxue-admin/`。**

## 2. 覆盖

| 指标 | 数值 |
|---|---:|---|
| TDD §5.2 接口清单行（含合并写法，剔除表头/分隔行） | 147 |
| 由 §5.2 解析展开的 operation | 277 |
| 显式 `x-extension: true` 的缺口补充 operation | 5 |
| API-001.yaml operation 总数 | **282** |
| 唯一 `x-api-id` 数 | **282** |
| path 数 | 208 |
| 方法分布 | GET 129 / POST 102 / PUT 48 / DELETE 3 |
| API-INDEX 行数 / 覆盖 SC | 89 / **89（100%）** |
| API-INDEX 引用的唯一 api_id | 79（均存在于 YAML） |
| method/path 与 YAML 不一致的映射 | 0 |
| 空 api_id 的 SC | 0 |

- 每个 operation 都有 `x-api-id`、`summary`、`tags`、`security`、`x-permission` 和唯一 `operationId`。
- 9 个 `x-permission: null` 的 operation 中，3 个 `security: []` 为公开（登录、刷新、App 汇款配置），其余 6 个为“登录即可”（logout/me/otp×2/文件上传/文件预览）。
- 所有 89 条 SC 都有至少一条候选映射；不确定项写在 CSV 的 `note` 列。可多操作覆盖的场景，`note` 给出关联 operation；主映射只取一条以保证 `api_id` 可直接回链唯一 `x-api-id`。
- 5 个扩展操作（TDD §5.2 没有直接接口）已标 `x-extension: true` 与 `x-extension-reason`：`API-USER-CANCELLATION-LIST`、`API-GOODS-DELETE`、`API-SYS-DICT-ITEM-CREATE`、`API-SYS-EXPORT-TASK-CREATE`、`API-REMITTANCE-ACCOUNT-APP-CONFIG-GET`。它们为候选，不视为已确认。

## 3. 契约约定

- `openapi: 3.1.0`；`info.x-doc-id: API-001`、`info.x-spec-version: 0.1.0`、`info.x-status: 草稿`。
- `servers[0].url: /api`（前端代理前缀）；所有 path 为 `/shlx/...`，取自 TDD §5.2 相对路径。operation 的 `x-tdd-method` 与 `x-tdd-path` 保留 TDD 原值，便于回溯；扩展 operation 用 `x-extension` 标注。
- `x-permission`：原样复制 TDD §5.2 权限码（含 `content:...` 等 legacy 前缀）；公开或“登录即可”为 `null`，由 `security` 区分（`[]` = 公开，`bearerAuth` = 需登录）。
- `x-api-id` 规则：`API-<大写资源>-<动作>`，全文唯一；`API-INDEX-001.csv` 的 `api_id` 只引用存在的 `x-api-id`。
- 通用 schema：`R`（`R<T>` 包络）、`TableDataInfo`、`ErrorResponse`、`DraftObject`、`PageQuery`、`ErrorCode`；通用 response：`RSuccess`、`PageSuccess`、`ErrorResponse`、`FileDownloadSuccess`。
- 每个 operation 都有 `200` 成功响应和 `default` 错误响应；列表（`x-api-id` 以 `-LIST` 结尾）引用 `PageSuccess` 并附 `page/pageSize/sortBy/sortOrder` 查询参数。写方法带通用 `DraftObject` 请求体（`required: false`，字段待完善），读方法无请求体。
- `x-assumptions` 共 10 条（ASM-API-01..10），与下文及 YAML `info.x-assumptions` 一致。

## 4. 关键假设（待确认）

1. **路径**：按 D-08 以 `/api` 为 server，将 TDD 相对路径前加 `/shlx` 得暂定物理路径（如 `/api/shlx/universities/{id}`）。本轮没有进一步拆为 `/shlx/<域>/<实体>` 两级；最终域段需架构确认。
2. **合并写法**：顿号并列项逐项展开；省略前缀的后缀接回主路径（如 `/admissions/{stage}` → `/universities/{id}/admissions/{stage}`，`/faculties/{id}` → `/universities/{id}/faculties/{facultyId}`）。collection/detail 的 GET/POST/PUT 按常见 CRUD 展开为列表/详情/创建/更新，且只展开 TDD 行出现过的方法。
3. **响应**：采用 D-08 的 `R<T> {code,msg,data}` 与 `TableDataInfo {code,msg,rows,total}`；**成功 code 暂按 200**（CLAR-009 未决；旧 TDD 为 0）。不使用 legacy 的 `/admin-api/v1` 与 `{code:0,message,request_id,data}/{list,page,pageSize,total}`。`requestId` 为可选兼容占位。
4. **权限码**：`x-permission` 原样保留 TDD §5.2 文案，不擅自加 `shlx:` 前缀（CLAR-017 未决）。
5. **分页/排序**：列表附加 `page`（≥1，默认 1）、`pageSize`（≤100，默认 20）、`sortBy`、`sortOrder`（asc/desc）；筛选与搜索字段待补。
6. **Schema**：所有 operation `x-schema-status: 待完善`，request/response 引用通用占位；字段名、必填、长度、枚举和嵌套结构待 TDD §4 + DATA-001 补全。
7. **错误**：`default` 引用 `ErrorResponse`；错误码沿用 TDD §5.4（40001…70002）。HTTP 状态码/是否以 HTTP 200 承载业务错误的最终口径见 CLAR-009。
8. **参数**：`{id}`、`{facultyId}` 暂定 integer(int64)；`{stage}` 暂定 `bachelor|master`（依据 TDD §4.12 示例）；`{identity}` 取 TDD §4.13 六值；`{code}` 为字符串（枚举待确认）。`X-Request-Id`、`X-Idempotency-Key`、`X-Sensitive-Token` 只在 `components.parameters` 声明，未逐接口强制引用。
9. **扩展操作**：见 §2 的 5 个 `x-extension`。
10. **追溯**：`bdd_id` 沿用 feature 注释的 legacy `BDD-ADM-###`；SC→API 为候选主映射。

## 5. 待确认与仍缺项

| 项 | 当前状态 / 待办 |
|---|---|
| 请求/响应逐字段 schema | ❌ 仍为 `DraftObject` / `R` / `TableDataInfo` 通用占位；须按 TDD §4 + DATA-001 补字段、必填、长度、枚举（GAP-001-06）。 |
| 成功码与分页 | ⚠ CLAR-009 未决；本文暂按 D-08 的 `code=200` 与 `rows/total`。 |
| 权限码前缀 | ⚠ CLAR-017 未决；`x-permission` 用 TDD 原文，未统一成 `shlx:` 或 `content:`。 |
| 字段/枚举与物理表映射 | ⚠ CLAR-007/011 未决；仅保留 TDD 已给枚举/语义。 |
| 查询筛选字段 | ⚠ 只给了 page/pageSize/sortBy/sortOrder；列表筛选、搜索参数待补。 |
| 必带请求头 | ⚠ TDD §5.1 的 X-Request-Id / X-Idempotency-Key / X-Sensitive-Token 只在 components 声明，未逐接口设为 required。 |
| 订单 15 分钟自动取消（SC-031） | ⚠ 由定时任务实现，TDD §5.2 无 HTTP operation；SC 暂映射到人工 `API-ORDER-CLOSE`，自动任务契约待补（原 traceability api_hint 为 XXL-Job orderTimeoutCancel）。 |
| 公告发布/关闭（SC-053） | ⚠ TDD §5.2 无公告接口；SC 暂映射概览 `API-DASHBOARD-OVERVIEW`。 |
| App 侧接口 | ⚠ 不在本管理端契约范围；仅补了 BDD SC-047 需要的 `API-REMITTANCE-ACCOUNT-APP-CONFIG-GET` 扩展占位。 |
| 指标口径发布/冻结（SC-086） | ⚠ 无接口，暂映射 `API-METRIC-DEFINITION-LIST`。 |
| 其他扩展操作 | ⚠ 5 个 `x-extension` 均需评审确认后才纳入正式范围。 |
| 自动化/实现验证 | ❌ 本任务只交契约文档；无实现、无 TC 执行、无 EVD；MATRIX 的 api_id 未改（按任务要求）。 |

未契约化/待补的接口候选：订单超时任务、公告管理、App 端接口、指标口径版本发布与审批、部分列表筛选参数。另：`GET /dashboard/funnel` 与 `GET /analytics/*` 存在语义重叠，以 TDD §5.2 原样保留，是否合并待评审。

## 6. 校验（2026-12-17 执行）

依赖安装（临时目录，不入仓库）：

```bash
python3 -m pip install -q --target /tmp/slx-api-validation pyyaml openapi-spec-validator
```

OpenAPI 3.1 schema 校验命令：

```bash
PYTHONPATH=/tmp/slx-api-validation python3 - <<'PY'
import yaml
from openapi_spec_validator import validate
d = yaml.safe_load(open("docs/02-design/API-001.yaml", encoding="utf-8"))
validate(d)
print("OK: OpenAPI 3.1.0 schema valid")
print("paths=%d operations=%d" % (len(d["paths"]), sum(1 for item in d["paths"].values() for k in item if k in ("get","post","put","delete","patch","head","options","trace"))))
PY
```

结果：`OK: OpenAPI 3.1.0 schema valid`；`paths=208 operations=282`（exit 0）。

附加结构检查（同次执行）：282 个 operation 均有 `summary/tags/security/x-permission/operationId`，282 个 `x-api-id` 唯一且匹配 `API-<大写资源>-<动作>`；CSV 89 行、89 个 SC、无空 api_id、79 个引用 api_id 全部存在、method/path 与 YAML 0 不一致。结果：`ALL REQUIREMENTS OK: operations=282 unique x-api-id=282 paths=208` / `COVERAGE OK 89/89`。
