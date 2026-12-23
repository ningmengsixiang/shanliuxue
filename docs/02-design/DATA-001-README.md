---
project_id: shanliuxue
doc_id: DATA-001-README
doc_type: DATA
spec_version: 1.2.0
status: 已冻结
owner: 架构/数据
updated_at: 2026-12-23
changelog:
  - 0.1.0 | 2026-12-17 | 新增 DATA-001 映射 CSV 的列说明、读法与文档级校验记录
  - 1.0.0 | 2026-12-17 | 用户回复「继续」确认采纳假设；冻结 1.0.0 基线
  - 1.2.0 | 2026-12-23 | 随 DATA-001 升 1.2.0：CSV 追加 B3 八行（95→103）；说明 84 张 DDL-002 NEW_SLX、slx_appointment 已随 DDL-001 落库、R-07 六张 EXTEND 的分批归属与 C1 保留期；本地/隔离库验证见 DDL-002 §6
---

# DATA-001 映射阅读说明

本页只解释 [DATA-001.md](DATA-001.md) 与 [DATA-001-mapping.csv](DATA-001-mapping.csv) 的读法。**字段/枚举/状态的真源是 TDD V1.1 §4；B3 增补八表的字段依据 PRD-001/API-002 与 [DATA-002-app.md](DATA-002-app.md)；工程约定以整体规范 §3.2 的 D-01–D-12 与 SDD-001 为准。**

- `schema_version`：DATA-001 **1.2.0（已冻结）**；DDL 文本为 [DATA-001-DDL-002.md](DATA-001-DDL-002.md) 0.2.0，增量脚本 `reports/validation/I1-06-DDL-002-0.2.0-差值.sql`。
- 映射 CSV：**103 条数据行**（TDD 95 + B3 增补 8）；REUSE 合计 **10**（`REUSE_TEMPLATE` 3 + `REUSE_TEMPLATE_EXTEND` 7），`NEW_SLX` **93**（TDD 85 + B3 8）。
- 其中 TDD 85 张 NEW_SLX 里，`slx_appointment` 已随 DDL-001/I1-01 落库（F-01 保留 `auto_increment` 例外），其余 **84 张由 DDL-002 0.2.0/I1-06 落库**；B3 八张 `slx_app_*` 同批落库。
- R-07 的 6 张 EXTEND 表分批落地：`sys_role`（I1-01）、`sys_dict_type`/`sys_dict_data`（I1-03）已在基线；`sys_logininfor`/`sys_config` 由 I1-06 落；`sys_user`（I1-04/PR#36）、`sys_oper_log`（I1-05/PR#41）由各自 PR 落地，I1-06 不重复其块。

## 1. CSV 列与枚举

| 列 | 读法 |
|---|---|
| `logical_table` | TDD V1.1 §4 的逻辑表名，**不改写、不换成物理名**；B3 增补行为 `app_*` 逻辑名（无 TDD 对应），顺序追加在末尾 |
| `domain` | 域的中文名；B3 八行统一为 `App-B3增补（1.2.0）`，其余为系统与权限、用户与认证、内容、社区、测试与智能、预约与线索、交易与增长、财务、消息与配置、数据 |
| `physical_table` | 物理表。`NEW_SLX` 均为 `slx_*`（B3 为 `slx_app_*`）；REUSE 为模板现有表（见 `note` 的字段映射） |
| `mapping_type` | `REUSE_TEMPLATE`、`REUSE_TEMPLATE_EXTEND`、`NEW_SLX`；本批无 RENAME 等其它值 |
| `tenant_strategy` | 该行的租户落法；B3 八行均为 `tenant_id NOT NULL DEFAULT '000000'` |
| `note` | 关键字段/主键/索引映射、保留期与风险；**不是完整字段清单**，完整列定义以 DDL-002 0.2.0 为准 |

| mapping_type | 行数 | 含义 |
|---|---:|---|
| `REUSE_TEMPLATE` | 3 | 复用现有模板表；不改结构，靠字段/主键映射（例：`sys_permission → sys_menu`） |
| `REUSE_TEMPLATE_EXTEND` | 7 | 复用模板表并扩列/补索引；按 I1-01/03/04/05/06 分批落地，详见 DATA-001 §4.2 与 DDL-002 §5 |
| `NEW_SLX` | 93 | TDD 85（含已落库的 `slx_appointment`）+ B3 增补 8；DDL-002 覆盖其中 84 张 |

> `REUSE_TEMPLATE_EXTEND` 不是「可直接使用」；R-01..R-13 已裁决，执行状态与归属见 DATA-001 §4.2、[DDL-REVIEW-001.md](../00-governance/DDL-REVIEW-001.md) 与 DDL-002 §5。

## 2. 读法与边界

- **新建 `slx_*` 的通用约定**：`id BIGINT UNSIGNED` 雪花主键（`slx_appointment` 例外保留 `AUTO_INCREMENT`，F-01）、TDD §4 的字段/索引、`ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci`（R-05）、`tenant_id VARCHAR(20) NOT NULL DEFAULT '000000'`、模板审计列 `create_dept/create_by/create_time/update_by/update_time`；R-02 仅主键与 `tenant_id`  NOT NULL、无业务 DEFAULT；R-04 本批不新增 `del_flag`。逻辑 `created_at/updated_at/created_by/updated_by` 物理列为 `create_time/update_time/create_by/update_by`（见 DATA-001 §5）。
- B3 八表（`slx_app_follow`、`slx_app_interaction`、`slx_app_school_choice`、`slx_app_translation_history`、`slx_app_lecture_progress`、`slx_app_checkin`、`slx_app_device_token`、`slx_app_consent`）是 TDD 95 表之外的增补；搜索历史、帖子草稿仅本地不落库。收藏/点赞合并为多态表 `slx_app_interaction`（`action_type=FAVORITE/LIKE`），若 native 切片要求分表另立 CR。
- 95 张 TDD 表之外、未在 CSV 的模板配套表（`sys_oss`、`sys_tenant`、`sys_tenant_package`、Flowable `act_*`/`flw_*` 等）不占逻辑表席位。
- `tenant_strategy`：NEW_SLX（93 行）均 `tenant_id NOT NULL DEFAULT '000000'`；7 行 EXTEND 沿用模板 `tenant_id`；3 行无 tenant_id（`sys_user_role`、`sys_role_menu` 经父表限定，`sys_menu` 全局菜单经 `sys_tenant_package.menu_ids` 授权）。
- `note` 中「补」的列若已由对应 I1 切片落地，以 DDL-002/差值脚本与 DATA-001 §4.2 的落地标记为准；D-09 哈希列（`phone_hash`/`id_no_hash`/`bank_account_hash`）R-06 已补物理列，但密钥轮换、跨账号检索与 PIA 仍待法务/产品确认。
- 逻辑表名用于需求/回溯；物理名用于 DDL/实现。两者对照以 CSV 为台账，不要手工猜。

## 3. 保留期（C1 数据侧默认值，2026-12-23 批准）

验证码 2 分钟；翻译历史 30 天；AI 会话 180 天；操作/敏感访问日志 18 个月；财务（汇款/订单/支付/对账/财务导出）≥5 年；导出文件 24 小时；备份每日全量 30 天 + binlog。同意记录 `slx_app_consent` 落库、长期可追溯，账号注销按合规匿名化/留存，具体年限待法务确认。详见 DATA-001 §6.2。

## 4. 验证状态（2026-12-23，I1-06，本地/隔离库）

- 本地 `shanliuxue_admin` 首跑与二次幂等执行均退出码 0：`slx_*` 93 张（84 DDL-002 + `slx_appointment` + 8 B3）、`slx_app_*` 8 张、RF-03 字典 27 类型/111 项；`sys_logininfor.user_id`、`sys_config` 租户 UK 存在；违规 UK 首列非 `tenant_id`、非 `utf8mb4_general_ci` 计数均为 0；R-10 三个复用表查重 0 行。
- `slx_i106_base_test`、`slx_i106_full_test` 分别 fresh import base/full 均成功（93 表、111 字典、config UK），再跑差值脚本为 no-op，随后两个临时库已 DROP。
- 这是本地/隔离库结构验证，**不是生产 DBA 发布、不是 MATRIX 验收/EVD 关闭**；完整命令与输出见 [DATA-001-DDL-002 §6](DATA-001-DDL-002.md)。

## 5. 历史文档级校验（2026-12-17，非数据库）

- 用 Python `csv.DictReader` 读取：95 行；`logical_table` 与 TDD §4.2–§4.11 提取的 95 个表名**按原序相等**；missing 0 / extra 0；logical 去重 95；physical 去重 95；空值 0。
- `mapping_type`: `REUSE_TEMPLATE` 3、`REUSE_TEMPLATE_EXTEND` 7、`NEW_SLX` 85；所有 NEW_SLX 以 `slx_` 开头；没有任何 REUSE 指向 `slx_` 或 NEW_SLX 指向模板表。
- 只读提取模板 SQL 的 `CREATE TABLE`: base 56、full 101；两文件无 `slx_*`；full 比 base 多 45 张 Flowable `act_*`/`flw_*` 表。
- **未执行**：任何 DDL、数据库导入/dry-run、模板 SQL 修改、正式验收。以上只证明“文档映射集合完整可解析”。
