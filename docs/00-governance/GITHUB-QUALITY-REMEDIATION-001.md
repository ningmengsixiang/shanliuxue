---
project_id: shanliuxue
doc_id: GITHUB-QUALITY-REMEDIATION-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 文档治理
updated_at: 2026-12-20
changelog:
  - 0.1.0 | 2026-12-20 | GitHub 质量整改复检：Dependabot 从 604 open（全量同步）降至 1 high（zod）；CodeQL 4 warning 与 Java 未扫仍未关闭
---

# GitHub 质量整改与复检 GITHUB-QUALITY-REMEDIATION-001

> 接续 [GITHUB-QUALITY-AUDIT-001](GITHUB-QUALITY-AUDIT-001.md)。初版 113 是刚启用时未全量同步的数字；随后 GitHub 全量同步到 604（含旧模板目录 402）。本文为最新数字。

## 1. 已合并（均走 PR + GitHub checks）

| PR | 合并提交 | 内容 | GitHub checks |
|---|---|---|---|
| #1 质量门禁 | `d3f786f` | code-quality workflow + Dependabot config | 4 checks success |
| #15 前端依赖 | `6df91ab` | pnpm audit-fix + 精确 overrides | docs-gates/backend/frontend/dependency-review/CodeQL 全绿 |
| #16 移除 xlsx | `577bb65` | base-web 未使用 xlsx 及 catalog 条目移除 | 全绿 |
| #21 后端依赖 | `69289f3` | fastjson 1.2.84、fory-core 1.7.8、BouncyCastle 1.84 | 全绿 |

## 2. Dependabot 数字变化（GitHub open alerts）

- 初启用时（未全量同步）：113 open。全量同步后：604 open（5 critical / 288 high / 234 medium / 63 low），其中 402 来自仓库保留的旧模板参考目录 `turing-base-admin-main-...`（ASSETS-001 已记：只作参考，不是本项目基线）。
- 已对 402 个旧模板目录 alerts 以 `not_used` 逐条 dismiss（注释引用 ASSETS-001）；此为可追溯的判断，不是自动关闭。
- 前端 remediation PR #15 后，active frontend 从 199 → 3 high（xlsx×2 + zod×1；GitHub 在同步中）。
- 移除 xlsx 后 xlsx 两条关闭；后端 PR #21 后 fastjson/fory critical 与 bouncycastle medium 关闭。
- **当前 `state=open` 共 1 条：high zod (GHSA-mrhx-c7xc-m3w5)**；critical=0，medium=0，low=0。

## 3. pnpm audit（本地复算，官方 registry）

- 修复前：critical 5 / high 105 / moderate 87 / low 21（218 advisories）。
- PR #15 后：high 3（xlsx×2、zod×1），其余 0。
- PR #16 后：high 1（zod），其余 0。
- 实测 `pnpm check:type` 通过、`pnpm test:unit` 35 files / 309 tests 通过（TZ=Asia/Shanghai）。
- 尝试 zod 4.6.7（>=4.6.6 才修复该 advisory）：表单库 @core form-ui 与 zod 3 API 不兼容（12+ 类型错误，且 zod-defaults@0.1.3 运行时 `TypeError: Cannot read properties of undefined (reading 'name')`）；`zod/v3` 兼容路径仍余 4 个类型错误。已回退，**不伪称已修 zod**。

## 4. 后端 Maven 修复

- `shanliuxue-admin/backend/pom.xml`: fastjson.version 1.2.83→1.2.84；bouncycastle.version 1.83→1.84。
- `ruoyi-common-redis/pom.xml`: fory-core 0.13.1→1.7.8。
- 本地 JDK17 编译 BUILD SUCCESS；3 个 I1 单测类 BUILD SUCCESS。GitHub PR #21 checks 全绿。

## 5. 仍未关闭（不能宣称全部通过）

- **Dependabot high zod**：需要 zod4 major 兼容改造与完整回归，当前未做；不得把 alert 静默 dismiss 成已修。
- **CodeQL**：4 open warnings（活跃路径 2 条：`shanliuxue-admin/frontend/apps/base-web/src/utils/crypto.ts:24` 的 AES/ECB 与相关密码学告警；另 2 条来自旧模板副本）。待安全评审/签认或改协议。
- **Java/Kotlin 未进入 CodeQL default setup**；后端目前仅 Maven compile+unit CI 覆盖。
- 全量验收仍为 1/194 TC 通过（TC-089/EVD-001）；质量门禁不等于产品验收。

## 6. 当前判断

CI/质量门禁和依赖治理已完成一大轮：**critical 依赖清零，Dependabot 剩 1 high (zod)，前端类型检查/309 单测与后端 compile+3 单测、CodeQL 检查全绿**。但由于 zod high 与 CodeQL 4 warning 尚未闭合，**仍不能把当前仓库判为“全仓质量通过/可交付”**；下一阶段需安全负责人确认或完成 zod4/密码学改造后再复评。

## 7. 后续：zod 收口完成（2026-12-20）

- PR #28（commit `84f1635`）完成 zod 4 兼容改造并合并：zod 4.6.7、zod-defaults 0.2.3；form-ui 4 文件 zod4 internals/类型迁移；`required_error`→`error`；修复前轮 audit-fix 引入的 cross-spawn 8.0.0 ESM 回归（exact pin 7.1.2）。
- 本地验证：`pnpm audit` 0 vulnerabilities；`pnpm lint` 0 warnings/0 errors；`pnpm check:type` 通过；35 files / 309 tests 通过；PR checks 全绿。
- GitHub Dependabot open = **0**（合并后已自动关闭 zod alert）。
- 剩余：CodeQL 4 warning（活跃 crypto.ts 2 + 旧模板2）、Java/Kotlin 未进入 CodeQL。
