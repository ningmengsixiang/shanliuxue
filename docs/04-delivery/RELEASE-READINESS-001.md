---
project_id: shanliuxue
doc_id: RELEASE-READINESS-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 发布/运维
updated_at: 2026-12-20
changelog:
  - 0.1.0 | 2026-12-20 | 按 PRE-DEV-001 PRE-09 补上线前模板演示数据/旧菜单清理清单、base/full 差异核对步骤与性能基线模板；仅静态清点，无实测，不关 GAP-001-25/28/29
---

# 发布就绪：模板数据清理与性能基线 RELEASE-READINESS-001

> 关联 [PRE-DEV-001](../00-governance/PRE-DEV-001.md) 的 **PRE-09**；来源 [GAP-001](../00-governance/GAP-001.md) 的 GAP-001-25/28/29、[REL-001](REL-001.md)、[OPS-001](OPS-001.md)、[PRD-002-admin](../01-requirements/PRD-002-admin.md)、[PRD-001-app](../01-requirements/PRD-001-app.md)、[SDD-001](../02-design/SDD-001.md)、[DATA-001](../02-design/DATA-001.md)、[TC-002-nfr](../03-quality/TC-002-nfr.md)、[TC-004-app-nfr](../03-quality/TC-004-app-nfr.md)。
>
> **0.1.0 草稿，未上线、未执行：不是发布记录，也不是 EVD。** 本文没有任何实测值。不得拿本文宣称 GAP 已关闭或 SLA 已达标。

## 0. 定位与使用规则

- 本文只补**开发前**可先写的发布就绪模板：§2 清理清单、§3 base/full 差异核对步骤、§4 性能基线模板。不修改 [REL-001](REL-001.md)、[OPS-001](OPS-001.md) 或任何 NFR 冻结阈值；有冲突时以 1.0.0 冻结基线为准。
- 本轮只是 2026-12-20 对 `HEAD 0921b51731c7e7e85fd0052d44509cd422c0bf04` 的 SQL 文本做只读清点；**没有**导入数据库、执行 SQL、跑浏览器或做压测。下文数字是静态清点，不是运行结果或 EVD。
- 任何 `【待填】`、`【待确认】` 在真正发布前都必须由负责人填实，并有可复现证据；不能用本文占位充作实测结论。
- GAP-001-25/28/29 都仍未闭：本轮只提供可执行的清单/模板，关闭条件见 §5。

### 0.1 源指纹（冻结待测对象；不是验收证据）

| 文件 | 只读清点 SHA-256 |
|---|---|
| [base SQL](../../shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql) | `06532122d4d48a0930b058ee385de382c148024112369101918388e396535b78` |
| [full SQL](../../shanliuxue-admin/backend/script/sql/full/ry_vue_5.X.sql) | `f102193c698f7077f4d0e0adfbbaf238d6ff7dbc067f00ea73a973740e4eff3a` |

> 发布前必须重新计算并与目标构建一致；若实施后新增 SQL，本表数字与哈希都要重记，不能沿用。

## 1. 静态事实基线（2026-12-20，只读）

| 对象 | base | full | 静态结论 |
|---|---:|---:|---|
| `CREATE TABLE` 数 | 57 | 102 | 差 45 = `act_*` 39 + `flw_*` 6；base ⊆ full，无 base 独有表 |
| `sys_menu` 行 | 197 | 197 | 含 I1-02 的 3000–3035；两边内容一致（静态） |
| `sys_role` 行 | 18 | 18 | 9 内置（1、101–108）+ 模板存量 3–11 |
| `sys_config` 行 | 17 | 17 | 5 模板 + 12 SHLX（101–112） |
| `sys_dict_type` / `sys_dict_data` | 10 / 34 | 10 / 34 | 未加 SHLX 字典；不得随意删模板字典 |
| `sys_user` | 9 | 9 | 1 个 admin + 8 个模板演示账号（2–9） |
| `sys_dept` | 10 | 10 | 100 为闪留学根；101–109 是模板部门 |
| `sys_tenant` | 2 | 2 | 000000（闪留学）+ 100001（模板“库克”） |
| `sys_tenant_package` | **0** | **1** | **不一致，待确认**（见 §3.3，不得静默放过） |

> 注：[DATA-001](../02-design/DATA-001.md) §7.5 的 56/101 是 12-17 的旧快照；本轮读到 57/102 的差 1 张来自 [DATA-001-DDL-001](../02-design/DATA-001-DDL-001.md) 已引入的 `slx_appointment`。不许改冻结原文，以本表现状重算。

补充（同为静态清点）：

- full 比 base 多出数据行（INSERT）的表有 30 张：6 张 `test_*`（70 行）+ 17 张流程演示表（`act_*`/`flw_*`）+ 7 张其它（`biz_purchase_request`、`flow_cc`、`flow_notify`、`sj_job`、`sys_logininfor`、`sys_oper_log`、`sys_tenant_package`）。这些数据只允许在 full，**full 绝不能导生产**。
- `sys_role` 新增列 `biz_data_scope`（默认 NULL）、`is_builtin`；`is_builtin=1` 期望 9 行（1、101–108）。
- `slx_appointment` 已出现在 base/full 的建表文本；`sys_role` 有 2 个新增扩列。二者是实施已引入的基线，不属于清理对象。
- 另：`sys_tenant` 两行 insert 的 `package_id` 均为 NULL；full 的 `sys_tenant_package` 1 行没有被任何租户指向。套餐授权是否生效待确认（见 §6 Q-RR-05）。
- `sys_menu` 行中 3000–3035 是 36 行（1 个隐藏分组 + 35 个 F 权限点）；其余 161 行是模板菜单（含待清理的 CLN-01/02/03）。

## 2. 上线前模板演示数据 / 旧菜单清理清单

> 约定：`必须保留` = 我们引入或平台必需，不可当演示数据删；`候选清理` = 需负责人签字后才可删；`待确认` = 当前不能假定可删。执行生产清理必须走 DBA/变更单并先备份。表里**未填写的结论不是默认通过**。

### 2.1 必须保留（我们实际引入的 SHLX 种子；清理时逐项反查，防误删）

| 对象 | ID | 内容 | 期望 |
|---|---|---|---|
| `sys_role` | 1、101–108 | `superadmin`（1）+ 8 个业务角色：101 运营负责人 `operation_lead`、102 内容运营 `content_operator`、103 内容审核员 `content_auditor`、104 认证审核员 `certification_auditor`、105 财务 `finance`、106 客服 `customer_service`、107 数据分析 `data_analyst`、108 系统管理员 `system_admin` | 9 条 `is_builtin=1`；`biz_data_scope` 全为 NULL（待确认，见 §6） |
| `sys_menu` | 3000–3035 | 3000 是隐藏权限分组（`menu_type='M'`、`visible='1'`、`path='slx-permission'`）；3001–3035 是 35 个 `menu_type='F'` 权限点（清单见附录 A） | 36 行；`perms` 与 [permission_matrix.csv](../../admin_spec/rbac/permission_matrix.csv) 一致 |
| `sys_role_menu` | 3001–3035 | 按权限矩阵的非「—」单元授予，共 **127** 条：1=35、101=31、102=5、103=8、104=7、105=8、106=8、107=20、108=5 | 127 条，不得被清理脚本误删（`scripts/ai-gates/check_slx_rbac.py` 已校验） |
| `sys_tenant_package.menu_ids` | 3000–3035 | full 的 1 条「全量套餐」经 UPDATE 追加了 3000–3035；base 无套餐种子行 | **待确认**：base 的 UPDATE 影响 0 行（见 §3.3） |
| `sys_config` | 101–112 | 12 条 SHLX 参数（response 24h / escalate 48h / pay timeout 15m 等）；`config_id=112` 的 `ai_daily_cost_alert` 为 NULL，默认不告警 | 12 条保留；112 需运营确认阈值 |
| 表/列 | — | `slx_appointment`；`sys_role.biz_data_scope`、`sys_role.is_builtin` | 属于已引入基线，不可当模板对象删 |

> 快速核对（应在目标库/隔离库执行；本轮未执行）：`SELECT COUNT(*) FROM sys_role WHERE role_id BETWEEN 101 AND 108;` 期望 8；`SELECT COUNT(*) FROM sys_menu WHERE menu_id BETWEEN 3000 AND 3035;` 期望 36；`SELECT COUNT(*) FROM sys_role_menu WHERE menu_id BETWEEN 3000 AND 3035;` 期望 127。若实际值不同，先停下追因，不得改清理清单来凑数。

### 2.2 模板演示数据 / 旧菜单候选清理（需负责人确认；当前 **未清理**）

| 编号 | 对象（base/full 当前都存在） | 当前静态事实 | 处置建议 / 发布检查点 | 责任（待确认） | 状态 |
|---|---|---|---|---|---|
| CLN-01 | 测试菜单子树 | 根 `5` + `1500–1511` + `1520–1536`，共 **30** 行；路径含 `demo/*` | 建议 **双写删除**（不是只删 base）；若保留，必须走书面豁免并隐藏 | 产品/技术 | 待确认 |
| CLN-02 | 采购管理演示子树 | `2060`、`2061`、`2063–2067`，共 **7** 行；`2062` 本就缺号；full 有 `biz_purchase_request` 6 行 + Flowable 演示数据 | 建议 7 行与 full 的演示单据一起清；关联流程模型/任务/抄送/通知另按 manifest 清 | 产品/技术 | 待确认 |
| CLN-03 | `PLUS官网` 外链菜单 | `menu_id=4`，1 行，外链 | 生产删除或隐藏（不是产品功能） | 产品 | 待确认 |
| CLN-04 | 模板角色 | role_id **3–11**：`pm`、`developer`、`dept_manager`、`finance_clerk`、`finance_manager`、`legal`、`gm`、`buyer`、`ceo`（9 个） | 与 SHLX 角色同名/近名易误授；建议清理或书面确认复用；**不能**和 101–108 混淆 | 产品/业务 | 待确认 |
| CLN-05 | 模板演示账号 | `sys_user` user_id **2–9**（cook/jensen/musk/buffett/munger/graham/luoxiang/bezos 等演示名）；`admin` 是 1 号 | 删除/停用 8 个演示账号及 `sys_user_role`；`admin` 保留但必须更换 `admin123` 的演示口令 | 安全/运维 | 待确认 |
| CLN-06 | 模板部门 | `sys_dept` 101–109（济南总部、青岛分公司等）；100 根是“闪留学运营中心” | 业务组织确认后替换/清理；不得把它们当真实组织公告 | 业务/HR | 待确认 |
| CLN-07 | 模板岗位/用户岗位 | `sys_post` 1–4；`sys_user_post` 3 条 | 按业务组织确认保留或清理；与 CLAR-016 管理员名单一起确认 | 业务 | 待确认 |
| CLN-08 | 模板租户 | `sys_tenant` id=2 / tenant_id=`100001`（“库克”） | 建议清理；只保留 000000 | 运维 | 待确认 |
| CLN-09 | 模板公告 | `sys_notice` 1、2（V2.6.0 发布通知、例行维护） | 生产不得出现模板公告；替换/删除 | 运营 | 待确认 |
| CLN-10 | 模板 OSS/客户端配置与凭据 | `sys_oss_config` 5 条（含 `ruoyi/ruoyi123`、占位 X、127.0.0.1:9000）；`sys_client` 2 条（`pc123`/`app123` 默认 secret） | 生产必须换成密钥管理项并轮换；不得把模板凭据写进仓库后发布 | 运维/安全 | 待确认 |
| CLN-11 | 模板默认配置 | `sys_config` id 1、2、3、5、11（例如 `sys.user.initPassword=123456`） | 复核初始密码等是否适合生产；需要改的走变更 | 运维/安全 | 待确认 |
| CLN-12 | 系统/流程模板菜单 | 根 `1` 系统管理、`6` 租户管理、`2` 系统监控、`3` 系统工具、`2001` 流程管理、`2022` 我的流程 | 不是演示数据；是否全部开放、代码生成等是否生产禁用，需安全检查；Flowable 菜单按产品确认，**不得**与 CLN-01/02 一起误删 | 架构/安全 | 待确认 |
| CLN-13 | 模板演示操作/流程数据 | full 的 6 张 `test_*`（70 行）、17 张 `act_*`/`flw_*` 演示、`biz_purchase_request` 6 行、`flow_cc`/`flow_notify` 各 2 行、`sj_job` 1 行、`sys_logininfor` 57 行、`sys_oper_log` 66 行 | 只禁止导入 full 到生产；若要导入 full 做演示，先确认这类数据可清、非真实审计 | 运维/法务 | 待确认 |

### 2.3 清理执行顺序（模板，未执行）

1. **确认范围**：把 CLN 各行填成 `清理 / 保留（理由+批准人）/ 到期豁免`；未填不得动。清理清单与 SQL change manifest 对齐（menu_id / role_id / user_id / 文件或记录 id）。
2. **备份并留回滚点**：备份受影响表/库快照 + 变动前行数；记录 `[DBA]`、`[CR-ID]`、`[EVD-ID]`、窗口。禁止个人账号直连生产。
3. **先撤授权、再删实体、再同步套餐**：`sys_role_menu` → `sys_user_role` → 菜单/角色/用户/部门/岗位/公告 → `sys_tenant_package.menu_ids`；删除菜单前确认没有仍被引用的子节点；`sys_menu` 的 F 权限点与 `perms` 一并校验。
4. **双写一致**：必须数据（菜单、角色、字典、配置等）要同等修改 base 与 full 两文件；演示数据只从 full 清；不新增第三份 SQL、不用 Flyway。
5. **重跑 §3 全流程**：不能只说“清理完了”。必须在新快照中确认清理目标=0、SHLX 保留清单=期望、base/full 结构仍一致；截图/命令/退出码写 EVD。
6. **不得清真实审计/财务**：清理仅限模板演示；真实的 `sys_oper_log`、登录审计、订单/支付/汇款等留存不得借清理之名删除（法务确认见 §6）。

### 2.4 清理后的最小断言（留 `实际值` / `EVD` 空位）

| 断言 | 期望 | 实际 | EVD |
|---|---:|---:|---:|
| 测试菜单子树残留 | 0（已批准豁免除外） | 【待填】 | 【待填】 |
| 采购演示子树残留 | 0 | 【待填】 | 【待填】 |
| `sys_role` 3–11 残留 | 0（或书面豁免） | 【待填】 | 【待填】 |
| `sys_user` 2–9 残留 / 停用 | 0 | 【待填】 | 【待填】 |
| `sys_menu` 3000–3035 | 36 | 【待填】 | 【待填】 |
| `sys_role` 101–108 | 8；is_builtin=1 共 9 | 【待填】 | 【待填】 |
| `sys_role_menu` 3000–3035 | 127 | 【待填】 | 【待填】 |
| `sys_config` 101–112 | 12 | 【待填】 | 【待填】 |

## 3. base/full 差异核对步骤（发布前试运行；本轮只写步骤）

> 一切用**隔离的空库**（示例库名 `slx_release_base_check`、`slx_release_full_check`，绝不带生产后缀）。命令里的 host/user 是 `【待填】`；密码走交互输入，不写进命令和报告。

### 3.1 建立不可混淆的快照与哈希

1. 记录 `git rev-parse HEAD`、两文件 `shasum -a 256`（2026-12-20 静态值见 §0.1），写进发布记录；每个环节重算一次，哈希变了就作废这次核对。
2. 用 `【待填：DBA】` 在隔离实例建两个空库，分别导入：
   - `mysql --default-character-set=utf8mb4 -h【待填】 -u【待填】 -p slx_release_base_check < shanliuxue-admin/backend/script/sql/base/ry_vue_5.X.sql`
   - `mysql --default-character-set=utf8mb4 -h【待填】 -u【待填】 -p slx_release_full_check < shanliuxue-admin/backend/script/sql/full/ry_vue_5.X.sql`
3. 两次导入的 **exit code 必须都为 0**，保存 stdout/stderr（失败也留证）；任何失败先停。
4. 当前基线预期（本稿只做静态计数）：两库 `CREATE TABLE` 57 / 102；差集 45 全为 `act_*`(39) + `flw_*`(6)；不允许有 base 独有表。

### 3.2 结构一致性

- 查询 `information_schema.tables`：按库比较表集合；base-only 必须 0；full-base 差集必须只落在 `act_*`/`flw_*`。
- 比较共有表的 `information_schema.columns`（字段名、顺序、类型、可空、默认、注释）与索引（`statistics`）、建表语句（`SHOW CREATE TABLE`）：**base 与 full 同表必须相同**（忽略 `AUTO_INCREMENT=N` 的数值差）；发现差异立即 FAIL。
- 特别查 `sys_role.biz_data_scope`、`sys_role.is_builtin` 两列在两边都齐，`slx_appointment` 两边都在；不得漏 DDL。
- 任何结构清理/变更必须同时改 base/full 的两份 SQL 后从 3.1 重跑。

### 3.3 必须数据一致（相同行）

至少逐表比较（内容排序后 diff 或集合差集）：

- `sys_menu`：197 行（当前）两边相同；3000–3035 的 36 行不得丢；除 3000–3035 外的 161 行是模板菜单（含待清理的 CLN-01/02/03）。
- `sys_role`：18 行相同；101–108、1 共 9 行 `is_builtin=1`。
- `sys_role_menu`：SHLX 的 127 条必须等于 permission matrix；其它模板 grants 随角色清理同步。**不要**用总量掩盖集合差。可先跑 `python3 scripts/ai-gates/check_slx_rbac.py`（当前门禁只检文本，不等同于 DB 核对）。
- `sys_config`：17 行相同（含 101–112）；`sys_dict_type` 10 / `sys_dict_data` 34 相同；`sys_user` 9、`sys_dept` 10、`sys_tenant` 2 相同。
- **当前已知不一致（必须裁决，不能算 PASS）**：`sys_tenant_package` base=0 行、full=1 行（「全量套餐」）。full 的 `menu_ids` 经 UPDATE 已含 3000–3035；base 的 UPDATE 影响 0 行。且 `sys_tenant` 两行的 `package_id` 都是 NULL，未见任何租户指向该套餐。请负责人（见 §6）确定：base 是否应补 1 条套餐种子，以及生产如何建立租户-套餐-菜单授权；未裁决前，这条是开放差异，不能宣称 base/full 完全一致。
- `sys_role.biz_data_scope`：当前 101–108（以及 1）都 NULL；填入值前必须由业务负责人确认，不得猜。

### 3.4 full 独有数据检查（防泄漏）

- 逐表差集：full 比 base 多出数据行的表应仅 §1 所述的 30 张（6 `test_*` + 17 流程演示 + 7 其它）；其中 `sys_tenant_package` 是上条的“必须数据”争议，其余是演示/模板数据。
- 抽查询证：`test_*` 的 70 行只在 full；full 的 `act_*` 演示行、`biz_purchase_request`、`flow_cc`、`flow_notify`、`sj_job`、`sys_logininfor`、`sys_oper_log` 只存在 full。
- 必须无：base 中出现 `test_*` 数据行；base 中出现 `slx_*` 业务演示数据（除非是必须种子并已登记）；full 的演示行被导入生产。
- **full 仅用于本地/测试，禁止当生产初始化脚本**（[REL-001](REL-001.md) §3 已写）。
- 若之后新增业务数据只写 full：在 manifest 中新增 allowlist 表/ID 并签字，否则视为泄漏。

### 3.5 负向/权限自检

- 空库导入后不能只看表存在：以真实 DB 查 `sys_role_menu`、`sys_tenant_package.menu_ids`、菜单的 `parent_id`/`perms`；孤儿授权必须 0。
- `check_slx_rbac.py` 的 9 角色 / 35 权限点 / 127 授权应 PASS；`check_slx_config.py` 的 12 个 SHLX 参数应 PASS。两者只是文本门禁，不替代实际数据库核对。
- 若已实现登录/受保护接口：至少一次 admin 允许、一次无权限拒绝（40301）的负向路径；未取得对应 EVD 前不算已做。
- 将每条查询的期望 / 实际 / 退出码 / 时间 / 执行人 / 日志路径填入 EVD 模板；**没有 EVD 就仍不得作为“已核对”**。

### 3.6 记录表模板（逐条复制）

| 编号 | 检查 | 期望（本稿静态） | 实际【待填】 | 结论【待填】 | EVD【待填】 |
|---|---|---|---|---|---|
| BF-01 | base 导入 | exit 0；57 表 | 【待填】 | 【待填】 | 【待填】 |
| BF-02 | full 导入 | exit 0；102 表 | 【待填】 | 【待填】 | 【待填】 |
| BF-03 | base-only / full-only 表集合 | 0 / 45（全流程） | 【待填】 | 【待填】 | 【待填】 |
| BF-04 | 共有表结构 diff | 空 | 【待填】 | 【待填】 | 【待填】 |
| BF-05 | must-seed（menu/role/config/dict） | §1 数字且集合相等 | 【待填】 | 【待填】 | 【待填】 |
| BF-06 | SHLX 保留 | 9 内置、36 菜单、127 授权 | 【待填】 | 【待填】 | 【待填】 |
| BF-07 | `sys_tenant_package` | 待裁决（当前 0 vs 1） | 【待填】 | 【待填】 | 【待填】 |
| BF-08 | full 演示数据缺失/不泄漏 | 见 §3.4 | 【待填】 | 【待填】 | 【待填】 |

任一 BF 失败：记录失败证据 → 停发 → 修复/CR → 重跑全部；不得只改期望。

## 4. 性能基线模板（PB；**当前无实测值**）

### 4.1 门槛（1.0.0 冻结来源，不因本模板改变）

| PB ID | 来源 | 指标 | 门槛 |
|---|---|---|---:|
| PB-01 | NFR-001 | 后台常用列表 P95（10 万级数据、常规筛选） | ≤2 s |
| PB-02 | NFR-001 | 详情 P95 | ≤1 s |
| PB-03 | NFR-001 | 审核/状态变更提交 P95 | ≤500 ms |
| PB-04 | NFR-002 | 数据看板首屏 | ≤3 s |
| PB-05 | NFR-003 | 单次 5 万行导出端到端（异步） | ≤10 min |
| PB-06 | NFR-004 | 后台 200 并发在线用户 | 支撑 200 并发；对照 PB-01..03 记录（NFR 未另定 P95） |
| PB-07 | NFR-004 | App 已发布数据读接口 P95（缓存命中） | ≤300 ms |
| PB-08 | NFR-005 | 图片/视频单文件 ≤500MB；视频分片 | 上限/分片路径通过 |
| PB-09 | NFR-012 | 可用性 99.9%；RPO ≤15 min；RTO ≤2 h | 不是压测；用监控和恢复演练测 |
| PB-10 | NFR-APP-001 | App 首页/列表首屏（iOS 13+ / Android 8+ 范围） | ≤2 s（CLAR-014 已确认） |
| PB-11 | OPS-001 §3 | 发布后 App 可见生效 | ≤1 min |

> 说明：上述阈值来自 [PRD-002-admin](../01-requirements/PRD-002-admin.md) NFR-001..014、[PRD-001-app](../01-requirements/PRD-001-app.md) NFR-APP-001 与 [OPS-001](OPS-001.md) §3；CLAR-014 已确认包括建议值在内的 NFR 阈值进入 1.0.0。测量不达标按原规则提 CR 校准，**不得在基线记录里偷偷改门槛**。

### 4.2 记录表头（一条实测一份；以下必须填完才有资格叫基线）

| 字段 | 本基线值 |
|---|---|
| baseline_id | `PB-【待填：YYYYMMDD-NN】` |
| 指标 / PB ID | 【待填】 |
| 来源门槛 | 【待填，如 NFR-001 / PB-01】 |
| commit / 构建 digest / 版本 | 【待填】 |
| 环境 ID / 部署形态 / 节点数 | 【待填】 |
| 日期时间（含时区）/ 观察窗口 | 【待填】 |
| 数据集版本 / 数据量 / 筛选条件 / 分页 | 【待填】 |
| 采样：预热、次数、并发、时长 | 【待填】 |
| 测量工具及版本 | 【待填】 |
| 结果：请求数、错误数、P50 / P95 / P99 / max | 【待填】 |
| 资源：CPU、内存、DB 连接、慢 SQL、Redis 命中 | 【待填】 |
| 执行人 / 复核人 / 负责人 | 【待确认】 |
| 原始数据路径 / EVD ID / 复现命令 | 【待填】 |
| 与上次基线对比 / 结论 | 【待填】 |

### 4.3 测量方法（模板；细节待负责人确认后冻结）

| PB | 怎么测（必须明示到可复现） |
|---|---|
| PB-01/02 | 隔离环境固定版本与数据集（主要列表表 10 万级；记录每表行数/筛选值/页码）。预热后发请求；用服务端 Timer/访问日志的 p95（**不是平均值**）。服务端口径：收到请求→响应写完（含鉴权、DB、序列化）；客户端整程另记。每轮记录请求数、错误数、p50/p95/p99/max；至少 3 轮。常规筛选的具体字段/组合要负责人确认。 |
| PB-03 | 单条状态变更（成功路径）从提交到响应完成；记录是否含事务与审计；不要用批量脚本。 |
| PB-04 | 生产构建的浏览器，导航到看板并等到首屏关键区块可见；记录 TTFB、API 耗时、前端渲染、总时长与视口。冷/暖缓存分开；Chrome 110+、1440×900 最小（NFR-013）；不用 dev server。 |
| PB-05 | 从创建 5 万行导出任务到下载 URL 可获取；分别记录排队、执行、总计；不把下载时间算入。另记“超过上限提示”负向检查（NFR-003）。 |
| PB-06 | 200 个并发会话持续一段时间；读写比、思考时间与负载生成器均先确认并记录；看错误率、PB-01..03 是否退化、资源是否打满。不得只写“支持 200”而无吞吐/错误数据。 |
| PB-07 | 已在缓存命中的已发布读接口，服务端 p95 ≤300ms；同时记录未命中作为对照并注明是否门槛。 |
| PB-08 | 上传边界 500MB 文件/分片成功路径；记录吞吐、耗时、成功率、失败；视频分片另记。不得在生产或含真实 PII 的库试。 |
| PB-09 | 可用性按窗口内的成功请求/总请求（或监控）算 99.9%；RPO/RTO 用备份恢复演练实测并留日志；不是一次压测能证明。 |
| PB-10 | 指定真机（iOS 13+、Android 8+ 以内选代表设备；记录型号/OS/构建），从冷启动到首页/列表首屏可交互；冷/暖分开；网络条件要记（Wi‑Fi/4G/限速）；结果要写明“首屏”的判定元素。 |
| PB-11 | 记录发布时间→App 读到新版本的首次时间，≤1 min；含缓存失效；用同一时钟/时区。 |

通用要求：

- 每次测前：固定 commit/构建、环境、数据集、配置；写 SHA/哈希；准备可重灌的数据快照；不混用他人测试数据。
- 结果保留原文件（日志/直方图/截图）；不删失败样本；不把“最好一轮”当 baseline。**没有实测前，所有 `【待填】` 不得填数字**（写 0 也不行）。
- 测试数据不得含真实 PII；隔离库和 Redis 命名不能指向生产；状态变更测试后按预定回滚用例清理。
- 补充指标（可作为同表附列，不新增 NFR 门槛）：5xx 错误率、慢 SQL 数、DB 连接/主从延迟、Redis 命中率、导出积压、AI 日成本。告警阈值见 [OPS-001](OPS-001.md) §4；GAP-001-25 的监控采集以该文 SLI 为准。

### 4.4 环境 / 设备登记表（必填；数值全部待测，不得先填）

| 字段 | 值 |
|---|---|
| env_id / 机房区域 / 网络形态 / 带宽与 RTT | 【待填】 |
| 部署：单节点/多节点、副本数、CPU/内存 quota、磁盘 IOPS | 【待填】 |
| OS / kernel / JDK / JVM 参数 / MySQL 版本 / Redis 版本 | 【待填】 |
| MySQL：实例规格、连接池、慢 SQL 阈值、主从延迟 | 【待填】 |
| 数据库快照 ID / 备份时间 / 各表行数 / 数据脱敏 | 【待填】 |
| 负载机规格 / 并发用户数 / 读写比 / 持续时长 | 【待填】 |
| 浏览器：Chrome 110+ / Edge 110+ 版本、系统、1440×900、缩放、CPU/内存、网络限速 | 【待填】 |
| App 真机：型号、OS（iOS 13+/Android 8+）、App 构建、网络条件 | 【待填】 |
| 测量工具及版本 / 预热次数 / 采样数 / 轮次 | 【待填】 |
| 执行人 / 复核人 / 性能 owner / 值班告警人（姓名） | 【待确认】 |

> 最低客户端基线（冻结）：Chrome 110+ / Edge 110+、最小 1440×900（NFR-013）；App iOS 13+ / Android 8+（NFR-APP-001，CLAR-014）。不能拿开发机或 dev server 当唯一基线，除非 owner 书面说明并记入环境表。

### 4.5 首次基线与回归规则（模板）

1. 实现完成并冻结构建后，按上表测一次“首次基线”，填 baseline_id、原始数据路径和 EVD；`失败也保留`。没有 baseline 时不得宣称“性能已达标”。
2. 每次有性能影响的 PR/发布，沿同一环境、同一数据集、同一测量方法复测；记录与上次的 delta。环境/数据集变动需重设基线并写明原因，不能把旧数拼新数。
3. 超过 NFR 门槛：阻断并开缺陷/CR，按冻结规则走阈值校准；不得修改本模板或门槛来“变绿”。
4. 相对上次基线退化但未超门槛：是否阻断由 owner 规则确认（尚未定，见 §6）；不能无记录地带过。
5. 每次结果同步给告警/值班负责人（OPS-001 §4）；未填值班人不得算闭环（GAP-001-25）。

### 4.6 配套的 GAP-001-25 发布门（只列模板，不得当已做）

| 项 | 就绪判断 | 责任 | 当前 |
|---|---|---|---:|
| 核心 E2E 冒烟 | 至少 1 条可重放：发布→1 分钟内生效→缓存失效→回调/补发→审计；记录命令、输入、期望/实际、commit、环境、时间 | 测试 | 【待填】 |
| request_id / Trace | request_id 贯通请求日志与审计，可按 request_id 反查 | 后端 | 【待填】 |
| SLI / 错误日志 | 5xx>1%、支付回调失败、自动发货失败、SLA 扫描未运行、导出失败/积压、主从延迟>10s、AI 日成本等，按 [OPS-001](OPS-001.md) §4 | 运维 | 【待填】 |
| 告警阈值有执行人 | 阈值 + 告警渠道 + 值班人姓名 | 运维/运营 | 【待确认】 |
| 真实环境发布/回滚演练 | staging/prod 同构；发布与回滚可在一个发布周期内完成，记录窗口与回滚点 | 发布/运维 | 【待填】 |
| EVD | evd_id、executor、executed_at、commit、环境、步骤、预期/实际、路径 | 测试 | 【待填】 |

> 以上全部待做：本轮无 E2E 脚本、无监控配置、无真实环境发布，因此 GAP-001-25 未闭。本文不把 §4 的阈值模板当运行证据。

## 5. 与 GAP / PRE-DEV 的关闭关系（不自宣闭环）

| 缺口 | 本文给了什么 | 仍未闭、还需什么 |
|---|---|---|
| GAP-001-28 | §2 清理清单（含 SHLX 保留清单、模板遗留、执行顺序）+ §3 base/full 步骤 | 真正执行清理 + base/full 核对 + EVD；未执行前仍是“未闭” |
| GAP-001-29 | §4 阈值/方法/环境/责任模板 + 记录规则 | 首次实测 baseline + 回归 + 告警/责任人签字；当前无数字 |
| GAP-001-25 | 关联 SLI/告警指针（OPS-001 §4）+ §4.6 发布门模板 + 发布生效与恢复指标 PB-09/11 | 实现、E2E 冒烟、监控/Trace、真环境演练；本模板不替代 |
| PRE-DEV-001 PRE-09 | 本文即该前置的交付物（关联） | 待 lead 汇总回填 PRE-DEV 台账；本文不改 PRE-DEV 原文 |

> 本文件的静态数字只说明写稿时 SQL 文本的样子，**不是** 2026-12-20 的实测，也不是“已完成验收”。本轮不能切 GAP、不能更新 READINESS 为通过。

## 6. 待用户 / 法务 / 负责人确认（阻塞发布，不自行填）

| 编号 | 待确认点 | 找谁签 | 影响 |
|---|---|---|---:|
| Q-RR-01 | CLN-01/02/03 的测试菜单、采购演示、PLUS 外链：删还是留？留要书面豁免并隐藏 | 产品/用户 | 不签字则该清理项不能判闭 |
| Q-RR-02 | CLN-04..09 模板角色 3–11、演示账号 2–9、模板部门/岗位/租户/公告：是否清理；是否与 CLAR-016 的管理员名单/角色分配合用 | 用户/业务负责人 | 决定是否可带模板账号上线（不得默认） |
| Q-RR-03 | CLN-12 模板系统/流程/代码生成菜单是否生产全开；Flowable 菜单哪些保留 | 产品/架构/安全 | 影响菜单安全边界 |
| Q-RR-04 | `sys_role.biz_data_scope` 9 个内置角色各自取 ALL/CONTENT/FINANCE/ASSIGNED/SELF 哪一个（当前 NULL） | 业务/架构负责人 | 数据范围未定不能称权限完成 |
| Q-RR-05 | `sys_tenant_package` base=0 / full=1 是否需补 base 种子；`sys_tenant.package_id` 两行 NULL 是否要迁套餐；`menu_ids` 3000–3035 的生产授权路径 | 运维/架构/发布负责人 | base/full 一致性与菜单授权 |
| Q-RR-06 | 性能基线：被测环境/硬件规格、数据规模与筛选值、200 并发读写比/思考时间、浏览器/真机型号、轮次/样本量、回归阈值 | 运维/测试/产品负责人 | 无环境和负载定义无法复现，GAP-001-29 不能闭 |
| Q-RR-07 | 性能/告警 owner、执行人、复核人、值班人姓名；`ai_daily_cost_alert` 的运营阈值（当前 NULL） | 用户/运维/运营负责人 | GAP-001-25/29 的“责任人”要求 |
| Q-RR-08 | 模板默认口令/客户端 secret/OSS 凭据的轮换安排；模板演示的 `sys_oper_log`、`sys_logininfor` 是否属可清理范围；演示数据是否含真实 PII | 运维/安全/法务 | 清理不碰真实审计/留存；法务确认前不能武断删除 |
| Q-RR-09 | 模板默认配置（`sys.user.initPassword=123456` 等）是否原样用于生产 | 运维/安全 | 生产安全；不默认可用 |

**当前裁决：以上均为【待确认】；本文不代替用户/法务签字。**

## 附录 A：SHLX 权限点 3001–3035（保留清单，`perms` 原样来自 I1-02）

| menu_id | 名称 | perms |
|---:|---|---|
| 3001 | 工作台 | `dashboard:view` |
| 3002 | 用户查看 | `user:view` |
| 3003 | 禁言与临时封禁 | `user:status` |
| 3004 | 永久封禁复核 | `user:status:review` |
| 3005 | 学生实名审核 | `cert:student:review` |
| 3006 | 教师入驻审核 | `cert:teacher:review` |
| 3007 | 教师资料变更审核 | `cert:change:review` |
| 3008 | offer 墙审核 | `cert:offer:review` |
| 3009 | 内容编辑 | `content:*:edit` |
| 3010 | 内容发布终审 | `content:*:publish` |
| 3011 | 社区内容审核 | `ugc:post:moderate` |
| 3012 | 举报处理 | `ugc:report:handle` |
| 3013 | 申诉复核 | `ugc:appeal:review` |
| 3014 | 敏感词库 | `ugc:sensitive:edit` |
| 3015 | 规则配置与发布 | `exam:rule:publish` |
| 3016 | 其他测试题库 | `exam:other:edit` |
| 3017 | AI 与翻译配置 | `exam:ai:edit` |
| 3018 | 预约查看与改派 | `crm:appointment:update` |
| 3019 | 留资线索 | `crm:lead:update` |
| 3020 | 商品管理 | `trade:goods:edit` |
| 3021 | 订单查看与补发 | `trade:order:ship` |
| 3022 | 售后工单 | `trade:aftersale:edit` |
| 3023 | 优惠券 | `growth:coupon:edit` |
| 3024 | 积分调整发起 | `growth:points:adjust` |
| 3025 | 积分调整审批 | `growth:points:approve` |
| 3026 | 汇款审核 | `finance:remittance:review` |
| 3027 | 汇款复核 | `finance:remittance:recheck` |
| 3028 | 消息模板与推送 | `message:push:edit` |
| 3029 | App 配置编辑与发布 | `config:home:publish` |
| 3030 | 数据看板 | `analytics:view` |
| 3031 | 导出含敏感字段数据 | `sys:export:approve` |
| 3032 | 后台账号管理 | `sys:user:edit` |
| 3033 | 角色与权限 | `sys:role:edit` |
| 3034 | 操作日志 | `sys:audit:view` |
| 3035 | 系统参数 | `sys:param:edit` |

（3000 不属 F 权限点：其 `menu_name='闪留学权限点'`、`parent_id=0`、`menu_type='M'`、`visible='1'`、`perms=''`；必须与 3001–3035 一同保留、一同从清理脚本豁免。）
