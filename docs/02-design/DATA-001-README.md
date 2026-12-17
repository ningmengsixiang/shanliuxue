---
project_id: shanliuxue
doc_id: DATA-001-README
doc_type: DATA
spec_version: 1.0.0
status: 已冻结
owner: 架构/数据
updated_at: 2026-12-17
changelog:
  - 0.1.0 | 2026-12-17 | 新增 DATA-001 映射 CSV 的列说明、读法与文档级校验记录
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
---

# DATA-001 映射阅读说明（草稿）

本页只解释 [DATA-001.md](DATA-001.md) 与 [DATA-001-mapping.csv](DATA-001-mapping.csv) 的读法。**字段/枚举/状态的真源仍是 TDD V1.1 §4；工程约定以整体规范 §3.2 的 D-01–D-12 与 SDD-001 为准。** 本页不新增规则，也不把 0.1.0 提案写成已确认决策。

- `schema_version`: **0.1.0（草稿，候选）**，**未落库**，未执行任何 DDL。
- 映射 CSV：**95 条数据行**；REUSE 合计 **10**（`REUSE_TEMPLATE` 3 + `REUSE_TEMPLATE_EXTEND` 7），`NEW_SLX` **85**。

## 1. CSV 列与枚举

| 列 | 读法 |
|---|---|
| `logical_table` | TDD V1.1 §4 的逻辑表名，**不改写、不换成物理名**；顺序与 TDD §4.2–§4.11 一致 |
| `domain` | 域的中文名（系统与权限、用户与认证、内容、社区、测试与智能、预约与线索、交易与增长、财务、消息与配置、数据） |
| `physical_table` | 物理表。`NEW_SLX` 均为 `slx_*`；REUSE 为模板现有表（见 `note` 的字段映射） |
| `mapping_type` | 只能取 `REUSE_TEMPLATE`、`REUSE_TEMPLATE_EXTEND`、`NEW_SLX`；**本稿无 RENAME 等其它值** |
| `tenant_strategy` | 该行的租户落法；取值见 §2 |
| `note` | 关键字段/主键/索引映射、需补列和风险；**不是完整字段清单** |

| mapping_type | 行数 | 含义 |
|---|---:|---|
| `REUSE_TEMPLATE` | 3 | 复用现有模板表；不改结构，靠字段/主键映射（例：`sys_permission → sys_menu`） |
| `REUSE_TEMPLATE_EXTEND` | 7 | 复用模板表，但需评审后 ALTER 补列/扩列型；**当前 SQL 中这些列尚不存在** |
| `NEW_SLX` | 85 | 新建 `slx_*` 表 |

> `REUSE_TEMPLATE_EXTEND` 不是「可直接使用」；明细见 DATA-001 §4。若评审不通过扩列，须改选新建 `slx_` 表。

## 2. 读法与边界

- **新建 `slx_*` 的通用约定不在 95 行里重复**：`id BIGINT UNSIGNED` 雪花主键、TDD §4 的字段/索引、InnoDB/utf8mb4、`tenant_id VARCHAR(20) NOT NULL DEFAULT '000000'`、模板审计列 `create_dept/create_by/create_time/update_by/update_time`、仅可逻辑删除对象才加 `del_flag`。逻辑 `created_at/updated_at/created_by/updated_by` 的物理列名分别为 `create_time/update_time/create_by/update_by`（见 DATA-001 §5）。
- 95 张之外不要自行新增表；**未列入映射的模板表**（`sys_oss`、`sys_tenant`、`sys_tenant_package`、Flowable `act_*`/`flw_*` 等）是配套能力，不占 95 张逻辑表席位。
- `tenant_strategy` 取值：85 行 `tenant_id NOT NULL DEFAULT '000000'`（全部 NEW_SLX）；7 行「沿用模板 tenant_id（000000）」；3 行无 tenant_id（`sys_user_role`、`sys_role_menu` 经父表限定，`sys_menu` 为全局菜单，经 `sys_tenant_package.menu_ids` 授权）。
- `note` 中「补」/「需扩」的列都是评审提案，**不是已存在字段**；「TDD 缺 …hash」是 D-09 与 TDD §4 的缺口，勿擅自当已定字段落到 DDL。
- `note` 写到的 TDD 索引/唯一键（如 `UNIQUE(phone_hash)`）只是摘录；完整索引以 TDD §4 原表行为准。
- 逻辑表名一律用于需求/回溯；物理名只用于 DDL/实现。两者对照以 CSV 为唯一台账，不要手工猜。

## 3. 评审前应复核

- [ ] CSV 为 95 行且 `logical_table` 与 TDD §4 的 95 表完全一致（无缺号、无重名）；`physical_table` 无重复。
- [ ] 类型计数为 3 / 7 / 85；85 张 NEW_SLX 均为 `slx_*`；10 张 REUSE 均能在模板 SQL 找到。
- [ ] 已读 DATA-001 §4 的五个重点处置（`sys_role/sys_permission/sys_dict/sys_config/sys_file`），并决定 7 张 EXTEND 的扩列。
- [ ] 已读 DATA-001 §8 的 Q-01–Q08；CLAR-007/011/017 仍为“未决”，未当成已确认。

## 4. 本轮文档级校验记录（2026-12-17，非数据库）

- 用 Python `csv.DictReader` 读取：95 行；`logical_table` 与 TDD §4.2–§4.11 提取的 95 个表名**按原序相等**；missing 0 / extra 0；logical 去重 95；physical 去重 95；空值 0。
- `mapping_type`: `REUSE_TEMPLATE` 3、`REUSE_TEMPLATE_EXTEND` 7、`NEW_SLX` 85；所有 NEW_SLX 以 `slx_` 开头；没有任何 REUSE 指向 `slx_` 或 NEW_SLX 指向模板表。
- 只读提取模板 SQL 的 `CREATE TABLE`: base 56、full 101；两文件无 `slx_*`；full 比 base 多 45 张 Flowable `act_*`/`flw_*` 表。
- **未执行**：任何 DDL、数据库导入/dry-run、模板 SQL 修改、正式验收。以上只证明“文档映射集合完整可解析”，不证明 DDL 可执行或 GAP-001-08 已关闭。
