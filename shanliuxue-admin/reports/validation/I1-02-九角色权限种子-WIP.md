# I1-02 九角色与权限矩阵种子（WIP，未验收）

- 日期：2026-12-18
- 对应：ROADMAP-001 I1 / REQ-ADM-075 / 权限矩阵 admin_spec/rbac/permission_matrix.csv
- 状态：**数据种子已落库并门禁通过**；SC-001 / SC-045 未执行，不能宣称 I1 通过。

## 已实现

1. `sys_role` 扩展 `biz_data_scope`（可空，待逐角色确认）、`is_builtin`（默认 0）；既有 `role_id=1` 超级管理员更新 `is_builtin=1`。
2. 新增 8 个内置业务角色（role_id 101–108）+ 既有超级管理员 = 9 个内置角色：运营负责人(operation_lead)、内容运营(content_operator)、内容审核员(content_auditor)、认证审核员(certification_auditor)、财务(finance)、客服(customer_service)、数据分析(data_analyst)、系统管理员(system_admin)。
3. 新增隐藏分组 menu_id=3000 和 35 个 F 型权限点 menu_id=3001–3035，permission code 严格来自 `permission_matrix.csv`（含通配符文案原样）。
4. 新增 127 条 `sys_role_menu` 授权：按矩阵所有非「—」单元授予。各角色数：超级管理员35、运营负责人31、内容运营5、内容审核员8、认证审核员7、财务8、客服8、数据分析20、系统管理员5。
5. `base` 与 `full` 追加相同 I1-02 块；空库导入 base 成功（9 builtin、36 menu 行含分组、127 grants、slx_appointment 0 行）。
6. 新门禁 `scripts/ai-gates/check_slx_rbac.py`：校验 role/permission 与矩阵及 127 授权集合一致、base/full 同块、tenant package 已带 3000–3035；已接 run_all。
7. 补租户套餐同步：I1-02 SQL 块追加 `update sys_tenant_package set menu_ids = concat(menu_ids, ',3000…3035') ...`；本地库 `find_in_set=62/97`（含首尾），空库 full 导入验证通过。

## 未做 / 边界

- 模板自带旧角色（3–11 等）仍在；未做清理/迁移或分配后台账号到新角色。
- `biz_data_scope` 仍 NULL：规范只给五档值，未给每个角色对应值，未自行编造。
- 仅落权限点；完整管理端菜单/路由结构（M/C 菜单）未建。
- SC-001（调用教师入驻审核接口应 40301）等场景还没有对应业务接口；SC-045 同理；本轮不动 MATRIX。
- 无 EVD、未做审批/审计/二次验证/导出审批骨架。

## 验证（本地）

- `python3 scripts/ai-gates/check_slx_rbac.py` → PASS：9 roles / 35 permission points / 127 grants，base/full identical。
- `PYTHONPATH=/tmp/slx-api-validation bash scripts/ai-gates/run_all.sh` → ALL DOC GATES PASS。
- 空库导入 base SQL：exit 0；查询 9/36/127（套餐在 full 才有）。
- 空库导入 full SQL：exit 0；套餐行已含 3000/3035；is_builtin=9。
- MySQL 本地 `shanliuxue_admin`：is_builtin=1 有 9 行；3000–3035 有 36 行；3000–3035 关联 sys_role_menu 127 行。