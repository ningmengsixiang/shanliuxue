---
project_id: shanliuxue
doc_id: DDL-REVIEW-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 架构
updated_at: 2026-12-20
changelog:
  - 0.1.0 | 2026-12-20 | 对 DATA-001-DDL-002 §7 的 13 条待评审点逐项裁决（采纳/部分采纳/驳回），给出 1.2.0 回写文字与未确认项；未改冻结原文、未执行 DDL
---

# DATA-001-DDL-002 §7 待评审点裁决记录 DDL-REVIEW-001

> 依据：用户 2026-12-20「暂停开发，先补齐开发前所有未决/缺口文档」；[PRE-DEV-001](PRE-DEV-001.md) 的 PRE-02。
> 评审输入：[DATA-001-DDL-002](../02-design/DATA-001-DDL-002.md) §7 的 13 条（0.1.0，未执行草案）、[DATA-001](../02-design/DATA-001.md)（1.0.0 已冻结）、[DATA-001-mapping.csv](../02-design/DATA-001-mapping.csv)、[TDD V1.1 §4](../../闪留学运营管理端技术方案与开发规格_TDD_V1.1.md)、[DATA-001-DDL-001](../02-design/DATA-001-DDL-001.md) 与模板 SQL 只读事实。
>
> **效力边界**：本文件是开发前裁决记录（`status: 草稿`），不是 CR 批准凭证、不是数据库执行记录。没有修改任何冻结文档、模板 SQL 或 mapping CSV，也没有连接或修改数据库。DDL-002 仍是未执行草案；13 条裁决须经 CR 纳入 1.2.0 回写后才成为下一版权威口径。本文件 frontmatter 的 `spec_version: 0.1.0` 是工作文档自身版本；文中「1.2.0 修订」指下一版 DATA-001 基线增补（当前 1.0.0 冻结；API-001 已到 1.1.0），两者不是同一版本号。

## 1. 裁决摘要

| # | §7 待评审点 | 裁决 | 是否需要 1.2.0 |
|---|---|---|---|
| 1 | 类型推断未评审 | 采纳 §3 的 99 名 / 217 处专名绑定，限本表、不外推 | 文字 |
| 2 | 可空性未定 | 采纳：仅 PK 列与 tenant_id NOT NULL，其余 NULL、无业务 DEFAULT | 仅规则 |
| 3 | tenant_id 是否进唯一键前缀 | 29 个 NEW_SLX UNIQUE 全部把 tenant_id 加到第一列 | SQL / 文字 |
| 4 | del_flag 未加 | 驳回批量加列；本批 NEW_SLX 不新增，EXTEND 不新增 | 仅规则 |
| 5 | 排序规则冲突 | 84 个 CREATE 改 `utf8mb4_general_ci`，弃 0900 | SQL / 文字 |
| 6 | D-09 缺列未补 | 采纳：4 张 NEW_SLX 各补 1 列 + 普通索引；sys_user 补索引 | SQL / 文字 |
| 7 | 6 张 EXTEND 扩列未评审 | 6 张均采纳（按 R-07/R-08/R-09/R-10 微调），不改选新建 | SQL / 文字 |
| 8 | 模板列长度/类型缺口 | 部分采纳：扩 3 列长度；status 不改，VO 映射 | SQL + 规则 |
| 9 | sys_config.config_value 改 JSON 有旧数据风险 | 驳回 `MODIFY JSON`，保留 varchar(500)，不清洗、不 TRUNCATE | 删 SQL / 文字 |
| 10 | EXTEND 新 UNIQUE 需先查重 | 附条件采纳：tenant 前缀 UNIQUE；查重 0 行才执行 | SQL + 预检 |
| 11 | 索引命名与数据库外键 | 采纳：沿用 uk_*/idx_* 名，不加 DB 外键 | 仅规则 |
| 12 | TDD 枚举/默认值未写 | 采纳：不用 DB ENUM/CHECK，不设业务 DEFAULT，应用层与字典负责 | 仅规则 |
| 13 | sys_dict 是否要 ext_json | 仅 sys_dict_item 有 ext_json；sys_dict_type 不加 | 文字 |

- **需要 1.2.0 修订**（改 DDL-002 文本/SQL 后才能落库）：R-01、R-03、R-05、R-06、R-07、R-08、R-09、R-10、R-13，共 9 条。
- **仅规则即可（不改 SQL）**：R-02、R-04、R-11、R-12，共 4 条。
- **版本裁决**：DDL-002 **0.1.0 不得执行**；按本记录回写为 **DDL-002 0.2.0（仍为未执行工作稿）**，并与 **DATA-001 1.2.0** 的数据增补一起走 CR。回写、CR 批准、重新语法验证完成前，不落库、不宣称 GAP-001-08 关闭、不新增 EVD。

## 2. 逐项裁决（R-01–R-13）

### R-01 类型推断未评审（§7-1）—— 采纳

- 复核计数：§3 共覆盖 102 个字段名 / 380 处：其中 `id` 83 处、`created_at` 54 处、`updated_at` 26 处按 TDD §4.1 约定；其余 **99 名 / 217 处**由命名规则（56 个 `*_id` 名 127 处、35 个 `*_at`/`*_until`/`valid_*` 名 58 处、5 个 `*_by` 名 29 处、`ip`/`biz_type`/`request_id` 各 1 处）得出。127+58+29+3=217，与 §3 一致。
- 裁决：**全部采纳 §3 的专名绑定作为 1.2.0 类型基线**，不再写「草案推断」：`*_id`→`BIGINT`（`request_id` 例外→`VARCHAR(64)`）；`*_by`→`BIGINT`；`*_at`/`*_until`/`valid_*`→`DATETIME(3)`；`ip`→`VARCHAR(45)`；`biz_type`→`VARCHAR(50)`；`id`/`created_at`/`updated_at` 按 TDD §4.1（物理列 `id`、`create_time`、`update_time`）。
- 限制：命名规则**只对 §3 列出的 99 个字段名生效，不得外推到新字段**。新字段（无论 `*_type`、`*_status`、`*_name`）仍须单独评审；不得自动套用 `VARCHAR(100)` 等模板。
- 1.2.0 回写：§3 的「草案推断」措辞改成「已裁决（DDL-REVIEW-001 R-01）开发前类型基线」；不改任何 SQL 类型值。

### R-02 可空性未定（§7-2）—— 采纳，仅规则

- 裁决：**NOT NULL 只给主键列与 `tenant_id`**。单列 PK 的 `id` 为 `BIGINT UNSIGNED NOT NULL`；复合 PK 的 `league_id`、`university_id` 由 MySQL 自动 NOT NULL；`tenant_id VARCHAR(20) NOT NULL DEFAULT '000000'`。除此之外的 84 张 NEW_SLX 列（含 `create_dept/create_by/create_time/update_by/update_time` 与全部 TDD 业务字段）保持可空，**不写业务 DEFAULT**。
- 6 张 EXTEND 的新增列一律先 `NULL`，回填完成并经单独 CR 才可收紧。
- `slx_appointment` 已在 DDL-001 应用（含 NOT NULL 与 default）；本轮不改、不反推全表规则。
- 「必填」由 API-001 1.1.0 的 required 字段 + 服务层校验负责；状态初始值由创建动作显式写入，不依赖 DB default。
- 1.2.0 只把 §2 的这句规则改成裁决口径，不改 SQL。

### R-03 tenant_id 是否进唯一键前缀（§7-3）—— 改为全部入前缀

- 前提纠正：CLAR-007 / CLAR-011 并非未决；[CLAR-REG-001](CLAR-REG-001.md) 记录 17 条已于 2026-12-17 全部「已确认」。D-04 已定：保留 tenant_id 机制，首期统一租户 000000。
- 裁决：§4 的 **29 个 NEW_SLX `UNIQUE KEY` 全部把 `tenant_id` 加到第一列**（`(tenant_id, <原列…>)`，清单见附录 A）。主键 `id` 与 `slx_league_university` 的 `(league_id, university_id)` 不变；普通 `KEY` 不变；不新增只含 tenant_id 的索引；索引名不改（仍 `uk_*`，表内唯一）。
- 理由：唯一性应在租户内成立，才与 D-04 的租户拦截语义一致；84 张 NEW_SLX 尚未执行，现在改零迁移成本；将来启用其它 tenant 不必重建索引。
- 同一规则用于 3 个 EXTEND 新 UNIQUE：`(tenant_id, user_name)`、`(tenant_id, config_key)`、`(tenant_id, dict_type, dict_value)`（见 R-10）。
- 1.2.0：逐条改 §4 的 29 个 UNIQUE 与 §2 的规则文字；数量仍为 29 UNIQUE + 109 KEY，无需增索引。

### R-04 del_flag 未加（§7-4）—— 驳回批量加列，仅规则

- 裁决：**本批 84 张 NEW_SLX 不加 `del_flag`**；6 张 EXTEND 不新增 `del_flag`（模板中只有 `sys_user` 已有该列，保留不动、不删不改）。
- 依据：TDD §4.1 只有「逻辑删除只用于用户可删除的对象（如草稿）」的原则，没有逐表白名单，也没有删除 operation 的硬要求；给 90 张表统加一列会让 TDD 字段清单失真。
- 删除语义：用户可删对象用已有 status/状态机或删除状态字段；审核、财务、订单、日志不删除，按 DATA-001 §6.2 保留。
- 将来若确需 `del_flag`，另立 CR 指定表名、列定义（`CHAR(1) NOT NULL DEFAULT '0'`）、索引与所有查询过滤条件；不在本批预设。

### R-05 排序规则冲突（§7-5）—— 采纳 utf8mb4_general_ci，弃 0900

- 事实：§4 的 84 条 CREATE **全部**写 `COLLATE=utf8mb4_0900_ai_ci`；[DATA-001-DDL-001](../02-design/DATA-001-DDL-001.md) 已执行的 `slx_appointment` 用 `utf8mb4_general_ci`；[开发环境](../../shanliuxue-admin/wiki/通用/开发环境.md) 的建库命令与 [docker-compose.yml](../../shanliuxue-admin/backend/script/docker/docker-compose.yml) 的 `--collation-server` 都是 `utf8mb4_general_ci`；6 张复用模板表未显式写 collate，继承库默认。
- 裁决：84 条 CREATE 全部改为 `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci`；6 条 ALTER 不涉及字符集，不改；已执行的 `slx_appointment` 不动。TDD §4.1 的 0900 是未落地约定，本项目按已执行事实统一为 general_ci，并在 DATA-001 1.2.0 记为工程覆盖。
- 不新建 0900 表、不做旧表转换。1.2.0 需机械替换 84 个 CREATE 的 COLLATE 与 §2 该条；改后重跑 syntax dry-run，并以 `information_schema` 核验 84 张表 collation。

### R-06 D-09 缺列未补（§7-6）—— 采纳补 4 列并加普通索引

- 裁决：对 4 张 NEW_SLX 各加 1 个 `CHAR(64) NULL` 的 HMAC 列与普通索引；`sys_user.phone_hash` 已在 §5.1，补一个普通索引。**全部不设 UNIQUE**（重试/重复提交是正常业务形态）。`CHAR(64)` 与 `app_user.phone_hash`、DATA-001 §6.1 的 `CHAR(64)` 一致（不改 TDD 原文）。

| 表（物理） | 新增列 | 新增索引 |
|---|---|---|
| `slx_lead` | `phone_hash CHAR(64) NULL` | `KEY idx_phone_hash (phone_hash)` |
| `slx_student_certification` | `id_no_hash CHAR(64) NULL` | `KEY idx_id_no_hash (id_no_hash)` |
| `slx_teacher_certification` | `id_no_hash CHAR(64) NULL` | `KEY idx_id_no_hash (id_no_hash)` |
| `slx_remittance_account` | `bank_account_hash CHAR(64) NULL` | `KEY idx_bank_account_hash (bank_account_hash)` |
| `sys_user`（EXTEND） | `phone_hash`（§5.1 已有） | `KEY idx_sys_user_phone_hash (phone_hash)` |

- 计数影响：84 张 CREATE 的列数 **1327→1331**（四张 §4.1 行分别 +1：student 20→21、teacher 26→27、lead 18→19、remittance_account 19→20）；非 PK 索引 **138→142**（29 UNIQUE + 109→113 KEY）。`sys_user` 的新索引不在这两个数内。
- 1.2.0 回写：在这四张 CREATE 表中补列与索引，改 §4.1 四行及合计；§6.1 中「缺列」状态改为「已由 1.2.0 补列（待回写）」。未获得批准前不得说 D-09 的缺口已消失。

### R-07 6 张 EXTEND 扩列（§7-7）—— 6 张均采纳，不改选新建

- 结论：6 张 EXTEND **全部采纳扩列**；95 行映射表不变，不新建 `slx_admin_user` 等替代表、不新增第 96 张表。新增列一律先 `NULL`（R-02）。
- 各表采纳内容：
  1. `sys_user`（5.1）：采纳 `phone_cipher VARBINARY(256)`、`phone_hash CHAR(64)`、`phone_mask VARCHAR(20)`、`mfa_enabled TINYINT`、`session_version INT`；`UNIQUE(user_name)`（按 R-03 为 `(tenant_id, user_name)`，先查重，见 R-10）、`KEY(status)`、`KEY idx_sys_user_phone_hash (phone_hash)`。`phonenumber` 停写但不删除。
  2. `sys_oper_log`（5.2）：采纳全部 12 列——`operator_id`、`module`、`action`、`biz_type`、`biz_id`、`permission_code`、`request_id`、`before_json`、`after_json`、`diff_json`、`user_agent`、`duration_ms`——及 `(biz_type, biz_id)`、`(operator_id, oper_time)` 两索引。**不**用模板 `title`/`business_type` 替换 TDD 的 `module`/`action`，模板列保留。这就是 mapping note 9 列 + TDD 另 3 列（module/action/user_agent）的全部。
  3. `sys_logininfor`（5.3）：采纳 `user_id BIGINT NULL` 与 `(user_name, login_time)` 索引；接受 `user_agent` 映射为 `browser`+`os` 的有损落法（原串不入库，1.2.0 写明）。`result` 与模板 `status` 的映射见 R-08。
  4. `sys_dict_type`（5.4）：采纳 `status VARCHAR(16) NULL`；**不加 `ext_json`**（R-13）。
  5. `sys_dict_data`（5.5）：采纳 `status VARCHAR(16) NULL`、`ext_json JSON NULL` 与唯一键（按 R-03/R-10 为 `(tenant_id, dict_type, dict_value)`，先查重）。
  6. `sys_config`（5.6）：**驳回 `MODIFY config_value JSON`**（R-09），保留 `config_value varchar(500)`；只采纳 `(tenant_id, config_key)` 唯一键（先查重，R-10）。
- 1.2.0 回写：§7-7 关闭为「6 张全部采纳，按 R-05–R-10 的文字修改」；§5.1–§5.6 按上述改（不增加新表）。

### R-08 模板列长度/类型缺口（§7-8）—— 部分采纳

- 采纳：把模板三列扩到 TDD 长度（保留原 NOT NULL / DEFAULT 属性）——`sys_user.user_name VARCHAR(30)→VARCHAR(50)`、`nick_name 30→50`、`email 50→100`。这三条 MODIFY 进 1.2.0，且要在加 `user_name` 唯一键之前/同一变更块执行。
- 不采纳：不改两个 `status`。`sys_user.status char(1)` 保持模板 0 正常 / 1 停用的语义，VO 映射 TDD 设计枚举 `enabled` / `disabled`；`sys_logininfor.status char(1)` 保持 0 成功 / 1 失败，VO 映射 TDD `result TINYINT`（0/1）；`sys_oper_log.status int(1)` 保持；`sys_role.status` 等模板状态同法。依据 API 字段增补 G-01 与 RF-03 的枚举建议。
- 其余模板列（`sys_dict_type.dict_type varchar(100)` 等）已经等于或长于 TDD 要求，不改。模板原 `data_scope char(1)` 也不承载业务 `biz_data_scope`（DDL-001 已加 `biz_data_scope varchar(20)`）。
- 1.2.0：§5.1 的「未写」说明与 §7-8 改为「三列已 MODIFY；status 保持模板类型并 VO 适配」。

### R-09 sys_config.config_value 改 JSON 有旧数据风险（§7-9）—— 驳回 MODIFY

- 事实见 DDL-002 §6.2：临时库 base 的 17 条 sys_config 中 3 条非法 JSON（`skin-blue`、`123456`、`theme-dark`），`MODIFY ... JSON` 报 ERROR 3140；TRUNCATE 后语法通过只是空表结果，**不是可上线证据**。
- 裁决：**删除该 `MODIFY config_value JSON`**。`config_value` 保持 `varchar(500) DEFAULT ''`，不清洗、不 TRUNCATE、不改旧值；不以其后语法通过为放行依据。
- 用法：`sys_config` 只放 `slx.*` 简单参数；`slx.*` 的 JSON 文本由应用层校验（可加 `JSON_VALID` 检查），高结构配置仍落 `slx_app_config_version`/`slx_ai_config`。本轮不新增 JSON 列。
- 如产品坚持 TDD 的 JSON 列类型：另立 CR，附 17 条旧值清洗方案、模板读值影响验证、快照与回滚，本记录不批准。
- 1.2.0：§5.6 删 `MODIFY` 行，文字改「保留 varchar(500)」；§7-9 记本裁决。

### R-10 EXTEND 新 UNIQUE 需先查重（§7-10）—— 附条件采纳，tenant 前缀

- 三个新唯一键（均加 tenant_id 第一列）：`sys_user (tenant_id, user_name)`、`sys_config (tenant_id, config_key)`、`sys_dict_data (tenant_id, dict_type, dict_value)`。模板现有 `sys_dict_type (tenant_id, dict_type)` 保留，不另加全局 UNIQUE。
- 执行前必须在目标库跑预检，三条**都返回 0 行**才允许 ALTER；任一条有重复即停止并上报（不得自动删改数据、不得绕过）：

```sql
SELECT tenant_id, user_name, COUNT(*) AS c
  FROM sys_user GROUP BY tenant_id, user_name HAVING c > 1;

SELECT tenant_id, config_key, COUNT(*) AS c
  FROM sys_config GROUP BY tenant_id, config_key HAVING c > 1;

SELECT tenant_id, dict_type, dict_value, COUNT(*) AS c
  FROM sys_dict_data GROUP BY tenant_id, dict_type, dict_value HAVING c > 1;
```

- 预检结果要存 EVD（查询、目标库、时间、exit/行数）；本记录未执行（本机无 mysql 客户端/未连库），不得写「已查重通过」。
- 索引名保持 `uk_sys_user_user_name`、`uk_sys_config_config_key`、`uk_sys_dict_data_dv`；加列顺序与 `info_schema.statistics` 核验记入执行清单。

### R-11 索引命名与数据库外键（§7-11）—— 采纳

- 采纳 §4 的全部索引名（`uk_*` / `idx_*`，表内唯一、均 ≤64 字符；复核 84 个 CREATE 的 138 个索引名无表内重名）。后续新增索引沿用同一命名规则：`uk_<列名>` / `idx_<列名>`，列名同审核字段改名（create_time/update_time）。
- 不加数据库外键；沿用模板「逻辑关联 + 索引」，由应用层校验。如 DBA 要加 FK，另立 CR（含级联/删除策略）。
- 仅规则，不改 SQL 名称。

### R-12 枚举/默认值未写（§7-12）—— 采纳，仅规则

- 不使用 MySQL `ENUM` 类型，也不加 `CHECK` 约束；枚举用 TDD 表定义给出的 VARCHAR 长度存英文编码。
- TDD §4.13 的枚举按原文；TDD 未给的枚举按 [RF-RESOLUTIONS-001](RF-RESOLUTIONS-001.md) RF-03 采纳的「第一阶段枚举候选」，实现前必须集中入字典种子（`sys_dict_type`/`sys_dict_data`）；不得自增候选值。
- 不写业务 DEFAULT；除 `tenant_id` 的 `'000000'` 外，初始状态、flags 等由服务层创建时显式写入。非法取值由服务层校验按 API 返回 4xx。
- 1.2.0 只在文字中记此规则，不改 SQL。

### R-13 sys_dict 是否要 ext_json（§7-13）—— 仅 sys_dict_item 有 ext_json

- TDD §4.2：`sys_dict` 没有 ext_json，`sys_dict_item` 有 `ext_json JSON`；API 字段增补也只把 `extJson` 放在字典项。
- 裁决：**`ext_json` 只加在 `sys_dict_data`（映射 sys_dict_item）**；`sys_dict_type`（映射 sys_dict）不加 `ext_json`。不新增该列。
- 1.2.0 文字修订：把 DATA-001 §4.1「补 status、ext_json」拆开写：「sys_dict_type 补 status；sys_dict_data 补 status、ext_json；UNIQUE(dict_id,item_key) 对等 UNIQUE(tenant_id, dict_type, dict_value)」。不改 SQL（§5.5 的 dict_data ext_json 保留）。

## 3. 对 DDL-002 的建议回写文字（只给文字，未改文件）

> 下面文字供落实 1.2.0 CR 时直接采用；**不是已经写入 DDL-002 0.1.0 的内容**。回写版本：`DATA-001-DDL-002` 0.1.0 → 0.2.0（工作稿），`DATA-001` 1.0.0 → 1.2.0（基线增补）。CR 编号未分配（本文件不杜撰 CR 号）。

### 3.1 §2 的三条替换文字

- 排序规则（替换 §2「引擎/字符集」条）：
  > **引擎/字符集**：统一 `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci`（与 DDL-001 已执行的 `slx_appointment` 一致，见 DDL-REVIEW-001 R-05）。TDD §4.1 的 `utf8mb4_0900_ai_ci` 未采用。
- 空值（替换 §2「空值与默认值」条）：
  > **空值与默认值**：仅主键列与 `tenant_id` 为 NOT NULL；其余列可空、无业务 DEFAULT（DDL-REVIEW-001 R-02）。必填由 API/服务层校验；6 张 EXTEND 新列先 NULL。
- 索引（替换 §2「索引」条）：
  > **索引**：TDD 的 `UNIQUE(...)` 生成 `UNIQUE KEY uk_<列名>`，所有 29 个 UNIQUE 第一列加 `tenant_id`（见 DDL-REVIEW-001 附录 A）；普通 KEY 为 `KEY idx_<列名>`；主键不变；不加 DB 外键（R-03、R-11）。D-09 的 `phone_hash`/`id_no_hash`/`bank_account_hash` 各配普通索引（R-06）。

### 3.2 §3 / §4.1 的改写

- §3 开头或表后追加：
  > 以上 99 个字段名 / 217 处的类型，已按 DDL-REVIEW-001 R-01 裁决为 1.2.0 开发前类型基线；该命名规则只适用于本节列出的字段，不得外推。
- §4.1：`student_certification` 20→21（索引 2→3）、`teacher_certification` 26→27（2→3）、`lead` 18→19（2→3）、`remittance_account` 19→20（1→2）；合计列 1327→1331、非 PK 索引 138→142（29 UNIQUE + 113 KEY）。

### 3.3 §5.1 / §5.5 / §5.6 的替换

- §5.1 末尾补 `ADD KEY idx_sys_user_phone_hash (phone_hash)`；`ADD UNIQUE KEY uk_sys_user_user_name (user_name)` 改成 `(tenant_id, user_name)`；补 R-08 的 3 条 `MODIFY`（`user_name` 50、`nick_name` 50、`email` 100）。
- §5.5 的 `ADD UNIQUE KEY uk_sys_dict_data_dv (dict_type, dict_value)` → `(tenant_id, dict_type, dict_value)`。
- §5.6 删除 `MODIFY COLUMN config_value JSON …` 一行，保留：
  > `config_value` 保持 `varchar(500)`；`ADD UNIQUE KEY uk_sys_config_config_key (tenant_id, config_key)`；执行前查重（R-10）。
- §5.3 的索引 `(user_name, login_time)` 不变；§5.4 仅 `status`，不加 ext_json。

### 3.4 §7 与 §8 的替换文字

- §7 可整节换成：
  > ## 7. 待评审点处置
  > 原 §7 的 13 条已由 [DDL-REVIEW-001](../00-governance/DDL-REVIEW-001.md) R-01–R-13 于 2026-12-20 逐项裁决。本文件 0.2.0 已按裁决回写；1.2.0 数据增补 CR 通过前，仍为未执行草案，不得落库。
- §8 第 1 步补：「先按 DDL-REVIEW-001 完成 0.2.0 回写并通过 CR；随后重跑 §6 的隔离空库语法验证（旧 84 CREATE 的 0900 结果已过时，不得沿用）。」
- 头部：`spec_version: 0.2.0`、`updated_at: 2026-12-20`，changelog 追加 `0.2.0 | 2026-12-20 | 按 DDL-REVIEW-001 回写 R-01–R-13：tenant 前缀唯一键、general_ci、4 个 D-09 列、EXTEND 定稿、删 config_value MODIFY、列数 1327→1331 / 索引 138→142`。

## 4. 回写与落库门（本轮未执行）

1. 用户/负责人确认本裁决，lead 在 CR-REG 登记 CR（对 DATA-001 1.2.0 + DDL-002 0.2.0）。**未分配 CR 前不得回写。**
2. 回写 DATA-001 1.2.0：§5 的空值/唯一键/排序规则约定、§6.1 的四处 D-09 缺列、§8 Q-03/Q-08 的状态与链接；回写 DDL-002 0.2.0 并链接本记录。不改 TDD 原文。
3. 回写后跑 docs 结构门禁、重算 84 CREATE 列/索引数、用 0.2.0 文本重跑 §6 隔离库 syntax dry-run。旧 0.1.0 的 syntax evidence 不能沿用于 0.2.0。
4. 还需 R-10 的查重真实结果；再按 DATA-001 §7.2 走空库/快照/备份/DBA 变更单，按批执行并留 EVD。
5. 未完成前：GAP-001-08 的 DDL/落库条件未达成、不宣称「可执行/已落库/已验收」，不改 MATRIX 状态（EVD=0）。

## 5. 遗留待用户确认 / 法务确认

### 5.1 需要用户或架构负责人确认

1. **本记录的批准**：13 条是按用户 2026-12-20「先补齐」的授权、作为开发前裁决作出，仍是草稿；需经用户/架构负责人批准并登记 CR 后生效。当前未改任何 `spec_version=1.0.0` 基线文档。
2. **F-01（额外发现）已落库 `slx_appointment.id` 与 TDD §4.1 / DDL-002 不一致**：DDL-001 是 `bigint not null auto_increment`，TDD §4.1 及 84 张 DDL-002 是 `BIGINT UNSIGNED` 应用侧雪花 ID。建议 84 张按 TDD 不动；`slx_appointment` 维持已执行现状并记为例外；若用户要统一成 UNSIGNED/雪花，须另立 CR 并评估数据迁移（本轮不擅自 MODIFY）。
3. **F-02（额外发现，文档计数）**：DDL-001 写 `slx_appointment`「33 列」，但按该文摘录的 CREATE 复算为 **32 个列定义**（另有 1 个主键 + 3 个索引定义）。建议 1.2.0 顺手校正文案；不改已执行 schema。
4. **是否需要 `sys_config.config_value` 的 JSON 列**：本裁决驳回 `MODIFY JSON`（保持 varchar(500)）。若产品坚持 TDD 的 JSON 列，须另立 CR + 17 行旧值清洗方案；当前未确认。
5. **手机号/证件号哈希的用途与范围**：R-06 只批准列 + 普通索引。是否允许按 phone_hash/id_no_hash 跨账号精确检索、查重，以及存储周期，需产品/法务确认。不得因加列就实施全量检索或导出。

### 5.2 需要法务确认（本记录不构成合规意见）

- **登录日志保留期**：DATA-001 §6.2 只写「建议 ≥18 个月」，TDD §3.3 未单列期限 → 法务/档案确认后写入 1.2.0。
- **D-09 的 HMAC 列与去标识化**：是否满足 PIPL 最小必要与告知要求、是否有出境/共享，归 PRE-07 的 PIA；本记录只做 DDL 设计，不等于 PIA/法务通过。
- **PIA、数据出境、未成年人策略**（GAP-001-22 / PRE-07）：未确认，仍属待办。
- 本记录未新增任何个人数据收集；不从测试数据写入真实 PII，不用真实号码做查重演示。

### 5.3 执行前待完成（不是用户裁决）

- R-10 的三条查重 SQL 尚未执行（本机无 mysql 客户端、未连库），执行结果须入 EVD；有重复即停。
- 0.2.0 回写后必须重跑隔离库语法 dry-run；当前只存在 0.1.0 的旧 syntax evidence（且其 0900 已被 R-05 推翻），不能引用为 0.2.0 通过。

## 6. 复核证据（文档级，不是数据库验证）

- 用只读解析复核 `DATA-001-DDL-002.md`：84 个 CREATE；1327 列；138 个非 PK 索引（29 UNIQUE + 109 KEY）；84/84 的 COLLATE 都是 `utf8mb4_0900_ai_ci`；138 个索引均有命名、无表内重名、长度 ≤64。
- §3 的计数：99 个字段名/217 处命名规则推断 + id 83 / created_at 54 / updated_at 26 = 102 名 / 380 处。
- DDL-001：`slx_appointment.id bigint not null auto_increment`（区别于 TDD §4.1 的 BIGINT UNSIGNED）、`collate=utf8mb4_general_ci`；`sys_role` 已加 biz_data_scope/is_builtin。base/full 文件同时含两表。
- 排序规则来源：`开发环境.md` 的 `CREATE DATABASE ... COLLATE utf8mb4_general_ci`；docker-compose 的 `--collation-server=utf8mb4_general_ci`；复用模板表未显式 collate。
- §6.2 的 sys_config 17 行 / 3 行非法 JSON / ERROR 3140 是 DDL-002 作者在临时库的记录；**本轮未重跑**。
- **本轮未执行任何 DDL、未连接数据库、未修改 base/full SQL、未修改 1.0.0 冻结文档或 DDL-002**；本文件的链接/结构可由 docs 门禁复核。
- 复核无新增 EVD；GAP-001-08 的 DDL/落库条件未达成（GAP-001 现状栏写「已闭（映射提案）」，不等于 DDL 已执行）。

## 附录 A　R-03 涉及的 29 个 UNIQUE（第一列加 tenant_id）

> 索引名保留；把列序从下表「原列」变为 `tenant_id, 原列`。`slx_league_university` 复合主键不在内；非唯一索引不在内。

| # | 表 | 索引名 | 原列（1.2.0 起前置 tenant_id） |
|---:|---|---|---|
| 1 | `slx_app_user` | `uk_phone_hash` | `phone_hash` |
| 2 | `slx_teacher_profile` | `uk_user_id` | `user_id` |
| 3 | `slx_university` | `uk_country_code_en_name` | `country_code, en_name` |
| 4 | `slx_university_admission_profile` | `uk_university_id_stage` | `university_id, stage` |
| 5 | `slx_university_ranking` | `uk_university_id_source_scope_year` | `university_id, source, scope, year` |
| 6 | `slx_league` | `uk_name` | `name` |
| 7 | `slx_major` | `uk_en_name` | `en_name` |
| 8 | `slx_ranking_board_item` | `uk_board_id_rank_no` | `board_id, rank_no` |
| 9 | `slx_credit_intro_page` | `uk_code` | `code` |
| 10 | `slx_topic` | `uk_name` | `name` |
| 11 | `slx_rate_hot_university` | `uk_university_id` | `university_id` |
| 12 | `slx_content_version` | `uk_biz_type_biz_id_version_no` | `biz_type, biz_id, version_no` |
| 13 | `slx_appeal` | `uk_content_type_content_id` | `content_type, content_id` |
| 14 | `slx_sensitive_word` | `uk_word` | `word` |
| 15 | `slx_rate_rule_version` | `uk_version_no` | `version_no` |
| 16 | `slx_other_test` | `uk_code` | `code` |
| 17 | `slx_ai_config` | `uk_config_key` | `config_key` |
| 18 | `slx_ai_usage_daily` | `uk_stat_date_scene_model` | `stat_date, scene, model` |
| 19 | `slx_order` | `uk_order_no` | `order_no` |
| 20 | `slx_payment_record` | `uk_channel_transaction_no` | `channel, transaction_no` |
| 21 | `slx_after_sale_ticket` | `uk_ticket_no` | `ticket_no` |
| 22 | `slx_points_rule` | `uk_rule_type_rule_key` | `rule_type, rule_key` |
| 23 | `slx_user_task_progress` | `uk_user_id_task_key_stat_date` | `user_id, task_key, stat_date` |
| 24 | `slx_message_template` | `uk_code` | `code` |
| 25 | `slx_agreement` | `uk_type_version` | `type, version` |
| 26 | `slx_app_config_version` | `uk_config_type_identity_scope_version_no` | `config_type, identity_scope, version_no` |
| 27 | `slx_feature_switch` | `uk_switch_key` | `switch_key` |
| 28 | `slx_metric_def` | `uk_metric_key_version` | `metric_key, version` |
| 29 | `slx_metric_daily` | `uk_metric_key_stat_date_dim_hash` | `metric_key, stat_date, dim_hash` |
