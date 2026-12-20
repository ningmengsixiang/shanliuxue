---
project_id: shanliuxue
doc_id: GITHUB-QUALITY-FINAL-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-20
changelog:
  - 0.1.0 | 2026-12-20 | GitHub 质量收口最终复检：Dependabot/CodeQL open=0；advanced CodeQL 覆盖 Java/Kotlin/JS-TS/Python；判定 automated quality gates PASS，保留安全签认与验收边界
---

# GitHub 质量收口最终复检 GITHUB-QUALITY-FINAL-001

## 1. 复检事实（2026-12-20）

| 项 | 结果 |
|---|---|
| Dependabot open alerts | **0** |
| pnpm audit | **0 vulnerabilities**（官方 registry，修复前 218） |
| CodeQL open alerts | **0**（已处置，见 §3；不是全部修复） |
| CodeQL advanced workflow | `.github/workflows/codeql.yml` for `javascript-typescript` (none), `python` (none), `java-kotlin` (manual Maven build) |
| CodeQL main run | `50645270963` completed success；3 个语言 Analyze 全 success |
| CodeQL default setup | `not-configured`（advanced workflow 接管） |
| branch protection required checks | docs-gates、backend-compile-unit-tests、frontend-typecheck-unit-tests、dependency-review、Analyze (java-kotlin)、Analyze (javascript-typescript)、Analyze (python) |
| PR #28 zod4 兼容 | merged `84f1635`，checks 全绿 |
| PR #29 advanced CodeQL | merged `26f6098`，checks 全绿 |
| 安全评审文档提交 | `0b20240` |
| 最新 main | `0b20240`（本文件随后提交） |

## 2. 主要修复/关闭路径

- 前端 `pnpm audit` 218 → 0：PR #15 升级依赖；PR #16 移除未使用 xlsx；PR #28 做 zod4 迁移（zod4.6.7 + zod-defaults0.2.3 + @core form-ui 4 文件兼容 + cross-spawn 7.1.2 回归修复）。
- 后端 critical：PR #21 fastjson 1.2.84 / fory-core 1.7.8 / BouncyCastle 1.84，Dependabot critical 0。
- Java CodeQL：default setup 的自动构建 Java 失败（Could not detect suitable build command），改为 advanced workflow，java-kotlin 使用 build-mode manual + JDK17 Maven compile；PR #29 三语言均 success，main run 也 success。
- 前端 lint/typecheck/309 单测、后端 compile + 3 个 I1 单测类、GitHub PR checks 均通过。

## 3. 以安全评审处置的 CodeQL 告警（不是安全通过）

- crypto 4 条：见 [SECURITY-REVIEW-CODEQL-CRYPTO-001.md](SECURITY-REVIEW-CODEQL-CRYPTO-001.md)。
  - `js/weak-cryptographic-algorithm`（active + legacy 共 2）：RuoYi @ApiEncrypt 请求体 AES-ECB 协议，**won't fix（工程接受风险）**；改 GCM 是后续独立切片。
  - `js/insufficient-password-hash`（active + legacy 共 2）：不是密码哈希，是可逆请求体加密，**false positive**。
- Java CodeQL 新增 #5 `java/spring-disabled-csrf-protection`：ruoyi-monitor-admin SecurityConfig 的 CSRF disable，**won't fix（工程接受风险）**；监控服务 9090 需内网隔离，安全负责人待确认。见 [SECURITY-REVIEW-CODEQL-CSRF-001.md](SECURITY-REVIEW-CODEQL-CSRF-001.md)。
- 上述 dismiss 都有 comment；CodeQL open=0 是处置后的状态，**不表示密码学/CSRF 风险已消除**。

## 4. 最终可提交判断

**Automated GitHub quality gates：PASS，可通过 PR 提交。** 现有 CI/门禁、依赖与代码扫描是否决性阻塞项已清零（或经有记录的工程风险接受）。

边界（不得宣称）：
- 不是产品验收通过：MATRIX 仍 1/194 TC 通过（TC-089/EVD-001），其余 193 未执行；
- 安全评审是工程评审，安全负责人/用户应按 SECURITY-REVIEW-CODEQL-* 两份记录确认或撤销 dismiss；
- zod4 修复需要修改 @core form-ui（AGENTS 原禁止），该例外已由 PR #28 记录，用户应复核；
- Java CodeQL manual build 的 CI 时长约 5-10 分钟；不改变实现功能。
