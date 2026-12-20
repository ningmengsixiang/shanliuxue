---
project_id: shanliuxue
doc_id: GITHUB-QUALITY-AUDIT-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-20
changelog:
  - 0.1.0 | 2026-12-20 | 用 GitHub Actions/CodeQL/Dependabot/Branch protection 实测审查；新增质量门禁 PR #1 已合并，但依赖漏洞/CodeQL 告警未清，不能判定可交付
  - 0.1.1 | 2026-12-20 | 初版数字为未全量同步快照；后续整改与最新数字见 GITHUB-QUALITY-REMEDIATION-001.md
---

# GitHub 代码质量审查 GITHUB-QUALITY-AUDIT-001

> **后被整改更新**：本页 113 是初启用时未全量同步的数字；全量 604 → 最新 open=1 high 见 [GITHUB-QUALITY-REMEDIATION-001.md](GITHUB-QUALITY-REMEDIATION-001.md)。

> 触发：用户要求使用已连接的 GitHub 免费代码检测能力审查当前代码质量、判断能否提交，并通过 GitHub 检查流程提交。开发仍按前令暂停（仅 CI/质量门禁，无产品功能变更）。

## 1. 已启用的 GitHub 能力

- **Dependency graph / Dependabot alerts**：原来未启用；本轮启用（API PUT vulnerability-alerts → 204）。
- **Dependabot security updates**：`automated-security-fixes.enabled=true`。
- **CodeQL default setup**：从 not-configured 设置为 configured；GitHub 实际选择 `javascript, javascript-typescript, python, typescript`（**未含 java-kotlin**，Java 后端无 CodeQL 结果）。
- **Secret scanning**：enabled；push protection enabled（原生已开）；non-provider patterns 仍 disabled（未开）。
- **Actions**：enabled=true。现有 docs-gates；新增 code-quality（后端 compile+I1 unit、前端 typecheck+unit、dependency-review）并加 Dependabot 周更配置。
- **Branch protection（main）**：strict required checks = docs-gates / backend-compile-unit-tests / frontend-typecheck-unit-tests / dependency-review；禁止 force push/delete；尚未要求 review。

## 2. GitHub Actions 实测

- PR #1 `https://github.com/ningmengsixiang/shanliuxue/pull/1`（分支 ci/github-quality-gates），合并提交 `d3f786f`。
- 第一次 frontend 单测失败：`date.test.ts > getSystemTimezone` 在 UTC runner 上 expects IANA timezone；属于环境下 timezone 假失败。修复：workflow 设置 `TZ=Asia/Shanghai`；重跑通过。
- 最终 4 项 check 全部 success：
  - `docs-gates`：ALL DOC GATES PASS
  - `backend-compile-unit-tests`：mvn compile + 3 个 I1 单元测试类通过（不含需要 MySQL 的集成测试）
  - `frontend-typecheck-unit-tests`：typecheck + 309 个 unit tests 通过
  - `dependency-review`：success（PR 没改依赖）
- `mergeStateStatus=CLEAN` 后 squash merge；main 已 pull。

## 3. 风险发现（不能视而不见）

### 3.1 Dependabot alerts：113 open（启用后读取）

| 严重程度 | 数量 |
|---|---:|
| critical | 5 |
| high | 53 |
| medium | 47 |
| low | 8 |

- 生态：npm 110、maven 3。
- 高频包：axios 21（高7/中14）、undici 21、fast-uri 7 高、brace-expansion 8、js-yaml 8、vite 6、tar 5、tinypool 2 critical 等。
- 仍有 first_patched_version 的 alerts；**未修复前不能把这套依赖判为可交付级安全**。
- Dependabot 自动创建了对旧模板目录 `/turing-base-admin-main-.../turing-tenant-admin/frontend` 的安全更新任务，产生 10 条 queued Actions 日志排队（已取消以解除队列）；旧目录本身是仓库内遗留，不应成为正式依赖源。
- 本轮只有新增 `dependabot.yml`（周更、分组），没有升级任何依赖，也未宣称漏洞已修。

### 3.2 CodeQL：4 open warning

- 活跃路径 2 条：`shanliuxue-admin/frontend/apps/base-web/src/utils/crypto.ts:24`
  - js/weak-cryptographic-algorithm — AES/ECB
  - js/insufficient-password-hash — CodeQL 关联到 password 数据流
- 另有 2 条同一告警在仓库旧模板目录 `turing-base-admin-main-.../turing-tenant-admin/frontend/apps/base-web/src/utils/crypto.ts:24` 重复出现。
- 告警是 true positive 的密码学基线风险但仍需业务/安全判断：该函数旧模板用于请求体加密（需要与后端 Hutool AES/ECB 兼容）；不能靠静默 dismiss 冒充已修。

### 3.3 Coverage gap

- CodeQL default-setup 的语言不含 java-kotlin，Java 后端尚未进 CodeQL；后端仅 CI compile/unit 通过。
- dependency-review 只审 PR diff 新增依赖，不覆盖现有 113 alerts。
- Branch protection 虽设 required checks，但没有必需 review；`enforce_admins=false`；自动合并仍不是完全受控。

## 4. 判断

- **PR #1 本身**：GitHub checks 全部 green，可合并；已合并（`d3f786f`）。
- **当前代码整体质量**：**不能判为“可交付”**。主分支 113 个 open dependabot alerts（5 critical/53 high）、4 CodeQL warning、Java 未扫描。需先修依赖漏洞、处理/签认 CodeQL 告警、补 Java 扫描后再判。
- 文档门禁、CI 通过不等于产品功能验收：MATRIX 仍 1/194 TC 通过。

## 5. 下一步

1. 针对可修复的 Dependabot alerts 开 patch 升级 PR；按高/严重优先，并用 code-quality+dependency-review检查。
2. 给 crypto.ts 的 2 条 CodeQL 告警做安全评审：改为兼容的安全协议需后端协同（CR），或明确书面接受风险。
3. 为 Java 后端加 CodeQL workflow（或确认 default setup 不支持后记录风险）。
4. 修完后再复评，不宣称现在已全部通过。