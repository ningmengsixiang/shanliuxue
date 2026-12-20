---
project_id: shanliuxue
doc_id: SECURITY-REVIEW-CODEQL-CSRF-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 安全评审（待安全负责人签认）
updated_at: 2026-12-20
changelog:
  - 0.1.0 | 2026-12-20 | Java CodeQL 首次扫描发现 ruoyi-monitor-admin CSRF 防护关闭；记录工程接受风险与后续改造条件
---

# Java CodeQL CSRF 告警安全评审 SECURITY-REVIEW-CODEQL-CSRF-001

## 发现

- CodeQL alert #5：`java/spring-disabled-csrf-protection`，severity=error，规则消息「CSRF vulnerability due to protection being disabled」。
- 位置：`shanliuxue-admin/backend/ruoyi-extend/ruoyi-monitor-admin/src/main/java/org/dromara/monitor/admin/config/SecurityConfig.java` 的 `.csrf(AbstractHttpConfigurer::disable)`（约 L50）。
- 该模块是 Spring Boot Admin 监控服务（9090，`docs/04-delivery/REL-001.md`、SDD-001 的端口说明）；当前 filter chain 其余部分要求 anyRequest.authenticated()，有 formLogin + httpBasic。

## 处置判定（工程，待安全负责人确认）

- **不把该告警判为 false positive**：禁用 CSRF 确实是 upstream RuoYi 模板配置，存在被跨站利用的真实类别风险。
- 暂按 `won't fix (accepted risk)` 处理：该监控服务为内部运维端口（9090），文档未声明对公网开放；本轮不更改其认证/CSRF 协议，以免破坏 Spring Boot Admin 客户端 POST /instances 注册、UI POST 与 logout。
- 该接受的前提：9090 仅内网/运维入口、由网络边界访问控制、不暴露公网；上线前安全/运维负责人须确认隔离。若无法保证，必须改用 SBA 的 CSRF cookie 方案并补 UI/客户端注册回归。
- 后续整改：使用 CookieCsrfTokenRepository + 只豁免 SBA 客户端注册端点的配方；需要后端安全与回归测试，本轮未做。
- 这是工程层面的风险接受，不是安全负责人签字，也不是漏洞已修复；安全负责人可撤销 dismiss。
