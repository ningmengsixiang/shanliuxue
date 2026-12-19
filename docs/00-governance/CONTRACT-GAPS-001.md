---
project_id: shanliuxue
doc_id: CONTRACT-GAPS-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 架构
updated_at: 2026-12-20
changelog:
  - 0.1.0 | 2026-12-20 | predev-testdata 调研发现 3 个契约差；登记待开发前裁决
---

# 新发现的开发前契约差 CONTRACT-GAPS-001

| 编号 | 发现 | 证据 | 待裁决 |
|---|---|---|---|
| CC-01 | API-001 282 operation 中没有 `GET /auth/code` 验证码接口，但启动验收/登录流程依赖它 | 前端 auth.ts 调用 /auth/code，实际实现返回 {captchaEnabled,uuid,img} | 是否新增 x-extension operation；本轮未改 API-001 |
| CC-02 | API-001-FIELDS-001 登录字段为 username/password/captchaCode/captchaUuid/mfaCode，实际模板 LoginBody 为 tenantId/username/password/code/uuid/clientId/grantType 且经加密体；响应是 snake_case access_token/refresh_token/expire_in 等 | 实际 AuthController 与前端 auth.ts；字段增补 001 | 统一登录契约；开发前需定稿 |
| CC-03 | 有 agent 提出一组未见于仓库文档/SQL 的 role code（super_admin 等）；已检查 repo 无该等字样 | grep docs & SQL 0 hit | 以已落库 role_key 为准：superadmin、operation_lead、content_operator、content_auditor、certification_auditor、finance、customer_service、data_analyst、system_admin（role_id 1,101–108）；不采纳无据角色码 |

以上 CC 交 PRE-DEV 台账跟踪，不得在未决时宣称验收通过。