---
project_id: shanliuxue
doc_id: SECURITY-REVIEW-CODEQL-CRYPTO-001
doc_type: GAP
spec_version: 0.1.0
status: 草稿
owner: 安全评审（待安全负责人签认）
updated_at: 2026-12-20
changelog:
  - 0.1.0 | 2026-12-20 | 工程阅读 CodeQL crypto.ts 4 条告警并给出 false positive / won't fix 处置依据；不是安全负责人签字
---

# CodeQL crypto 告警安全评审 SECURITY-REVIEW-CODEQL-CRYPTO-001

## 1. 审查对象

CodeQL 4 条 open warning：`shanliuxue-admin/frontend/apps/base-web/src/utils/crypto.ts:24` 2 条（活跃路径），旧模板路径 2 条（同文件副本）。

| 告警 | 规则 | 评估 |
|---|---|---|
| 1 活跃 / 2 旧模板 | js/weak-cryptographic-algorithm | **真实 baseline（won't fix，接受风险）**。CryptoJS AES-ECB 是 RuoYi `@ApiEncrypt` 请求体传输协议（前端 encryptWithAes ↔ 后端 DecryptRequestBodyWrapper → EncryptUtils.decryptByAes → Hutool SecureUtil.aes）；不是存储密码哈希。RSA 包 AES 会话钥，HTTPS 必须作为传输底线。ECB 无完整性/模式可预测，改 GCM 需要前后端协议与回归，不属于本轮最小质量修复。 |
| 3 活跃 / 4 旧模板 | js/insufficient-password-hash | **false positive**（语义误报）。该函数做可逆请求体加密，不是 hash；无密码摘要/落库。数据流携带 username/password 令规则报警。 |
| 2,4 旧模板 | 同上 | 旧模板目录 `turing-base-admin-...` 是 ASSETS-001 的参考快照，不参与当前构建/运行；不影响当前产品风险面。 |

## 2. 工程处置与剩余风险

- 在安全检查项中按 GitHub 允许的 reason：1/2 用 `won't fix`（记录协议兼容与接受风险）；3 用 `false positive`；4（旧模板目录）同样 `won't fix`，注明不是基线。
- 这意味着 CodeQL open 数量会变为 0，但 **不等于漏洞已被修复**；文档、提交与 dismiss 记录是依据，后续安全负责人可重开。
- 残余风险：ECB 模式及无完整性；本轮不改协议。后续若迁移，需同时改 backend `EncryptUtils`（AES-GCM）与前端（WebCrypto AES-GCM），补认证请求回归后另立切片。
- 加强项（尚未做）：`generateAesKey` 仍用 `Math.random`，建议下一轮使用 `crypto.getRandomValues`（不会改变后端协议，需补测试）。未在本次宣称完成。

## 3. 不是法务/安全签字

本记录是工程评审与处置依据；安全负责人/用户可撤销 dismiss。不得据此声称「密码学风险已消除」或「安全验收通过」。
