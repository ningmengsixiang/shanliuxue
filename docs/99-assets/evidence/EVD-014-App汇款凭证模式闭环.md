---
project_id: shanliuxue
doc_id: EVD-014
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-28
changelog:
  - 1.0.0 | 2026-12-28 | 首次登记第十一切片 S11：App 汇款 4 个 op（REMIT-001..004：汇款指引/收款账户、提交凭证、我的汇款记录、记录详情）接口层全链路验证证据
evd_id: EVD-014
tc_id: TC-172 / TC-173（含 REMIT-003/004 补充接口层验证；非三端 UI 验收，MATRIX 对应行仍为「未执行」）
sc_id: SC-158 / SC-159
req_id: REQ-APP-069 / 070
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-28 工作区未提交改动
environment: local macOS arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379 db2; API base http://127.0.0.1:8086
executed_at: 2026-12-29T00:05:00+08:00
executor: lead (AI)
steps: |
  1. 代码：新建 AppRemittanceService / AppRemittanceController，覆盖 /app/remittance/** 4 个端点（REMIT-001..004）
  2. 种子：shlx_app_seed.sql 末尾追加 S11 段 slx_remittance_account 默认启用账户 2701（闪留学教育咨询有限公司 / 中国工商银行杭州分行 / 6222 **** **** 5678 / CNY / 备注要求「请备注“学生姓名+汇款编号”」 / is_default=1 / status=active），已执行入库
  3. 构建与启动：mvn -q -f shanliuxue-admin/backend/pom.xml -DskipTests -pl ruoyi-admin -am package；java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086（约 10s 就绪，/app/bootstrap 200）
  4. 运行：PYTHONPATH=/tmp/pylib python3 docs/99-assets/evidence/EVD-014-app-remittance-verify.py http://127.0.0.1:8086
  5. 复核数据库：slx_remittance_account / slx_remittance_record / slx_file / slx_app_user / sys_config(remittance_recheck_threshold)
expected: |
  T1 REMIT-001 门槛：未登录 401；未选择学生身份或老师身份 40311；已选学生身份但未实名 40312；已实名学生（identity 非 EDUCATOR + cert_status=APPROVED）可读。
     无启用默认账户（status=active AND is_default=1 不存在）返回 40401 且 data=null；返回 enabled=true、account{accountName,bankName,accountNoMasked,currency,note}（不泄露完整账号）、
     commonPayers（最近 3 条本人汇款金额/币种/汇款时间）、instructions（线下汇款步骤、备注要求、满 5 万双人复核、不代扣款）。
  T2 REMIT-002 提交凭证：需登录；Idempotency-Key 必填且 ≤128（缺失 400）；金额 1–10 位整数最多两位小数且 >0（非法/0/超两位 400）；currency=CNY（其余 400）；
     remittedAt 必填 ISO 时间且不晚于当前（格式非法/未来 400）；proofFileId 必填，必须为本人创建的 REMITTANCE_PROOF 且已上传完成（不存在/他人/未完成/用途不符 400）；
     同用户同 Idempotency-Key 24h 幂等返回首次记录；落库 slx_remittance_record(status=pending, recheck_required=金额≥sys_config.remittance_recheck_threshold(默认 50000), review_round=0, sla_due_at 非空)；
     返回 recordId/Money{amount 两位小数字符串,currency}/remittedAt/submittedAt/status=PENDING/rejectReason=null/proofFileUrl(短时签名 URL)。
  T3 REMIT-003 我的记录：需已实名学生（401/40311/40312）；仅本人记录，按 submitted_at desc,id desc；range∈7d/30d/90d/1y/all（缺省 all，非法 400）；
     cursor 缺省 0（非法 400）、limit 默认 20 上限 50；返回 items/nextCursor/hasMore；空列表 items=[]、hasMore=false、nextCursor=null。
  T4 REMIT-004 详情：需已实名学生；仅本人（他人/不存在/非法 id 404）；返回与提交一致的 RemittanceRecord；DB 状态映射 pending/pending_recheck→PENDING、confirmed→SUCCESS、rejected→REJECTED，
     驳回原因 reject_reason 原样透出，凭证 URL 为短时签名地址。
  T5 清理：按本次创建 userId 删除 slx_file（含本地文件）、remittance_record、用户及关联记录，恢复收款账户字段与 Redis 幂等键，DB 计数回到清理前基线。
actual: |
  50 条断言全部 PASS（exit=0），断言明细见日志 [01]–[50]。
  关键结果：
  - T1 门槛与概览：未登录 401；未选身份 40311；未实名 40312；用户2 已实名 overview 200；用户1 实名后返回 enabled=true、
    account{闪留学教育咨询有限公司/中国工商银行杭州分行/6222 **** **** 5678/CNY/请备注“学生姓名+汇款编号”}（无 accountNo/bankAccount 明文字段）；
    commonPayers=[]、instructions 含「线下汇款」「5 万」「不代扣款」；DB 置账户 inactive → 40401、active 但 is_default=0 → 40401，恢复后 200。
  - 凭证上传：FILE-001 purpose=REMITTANCE_PROOF 返回 uploadUrl+expires+sig；签名 PUT 成功并写 sha256；FILE-002 complete 返回 READY；DB biz_type=REMITTANCE_PROOF、is_private=1、sha256 非空。
  - T2 提交校验：未登录 401、缺 Idempotency-Key 400、缺金额/金额 abc/金额 0/金额 1.234/USD/时间非法/时间 2099 年/凭证 999999/他人凭证 均 400；
    合法提交（1000.50 CNY，2026-12-28T10:30:00+08:00）返回 recordId、amount{1000.50,CNY}、remittedAt、submittedAt、status=PENDING、rejectReason=null、proofFileUrl 含 /app/files/ + expires + sig；
    DB status=pending、amount=1000.50、currency=CNY、proof_file_id 对应、recheck_required=0、review_round=0、sla_due_at 非空、user_id=uid1；同幂等键重试同 recordId 且 DB 仍 1 条；
    50000 → Money 50000.00、recheck_required=1；49999.99 → recheck_required=0。
  - T3 列表：未登录 401、老师身份 40311；用户2 空列表 {items:[],hasMore:false,nextCursor:null}；用户1 全部 3 条顺序 [rec3,rec2,rec1]；
    limit=2 → [rec3,rec2]、hasMore=true、nextCursor=2；cursor=2&limit=2 → [rec1]、hasMore=false、nextCursor=null；
    range=7d/all 均 3 条；range=bad 400（提示 range 不合法）；cursor=abc 400（提示 cursor 不合法）。
  - T4 详情：未登录 401；用户2 查看用户1 记录 404；999999/abc 404；本人详情字段齐全；DB rejected → status=REJECTED + rejectReason=凭证模糊无法辨认；
    confirmed → status=SUCCESS + rejectReason=null；pending_recheck → status=PENDING。
  - T5 commonPayers 回显 3 条（49999.99/50000.00/1000.50，currency=CNY，lastRemittedAt 非空）。
  - 清理后基线：user 18、remit 0、account 1、file 0，与清理前一致；默认收款账户全部字段恢复。
  - 自验中修复：list 接口 cursor 缺省（null）被误判为非法 cursor 返回 400；已将 cursor 空值默认 0，保留非空非法 400，重打包重启后 50/50 通过。
result: |
  接口层自验 PASS（50/50 断言）。范围仅接口/DB 层，不代表三端原生 UI 验收；MATRIX.csv 对应行未改，仍为「未执行」，不宣称自主验收通过。
artifacts:
  - docs/99-assets/evidence/EVD-014-App汇款凭证模式闭环.md
  - docs/99-assets/evidence/EVD-014-TC-app-remittance-verification.log
  - docs/99-assets/evidence/EVD-014-app-remittance-verify.py
---

# EVD-014 · App 汇款（S11，4 个 op）接口层自验

## 1. 范围

| op | 接口 | 说明 |
|---|---|---|
| REMIT-001 | `GET /app/remittance/overview` | 汇款指引/收款账户；已实名学生；无启用默认账户 40401 |
| REMIT-002 | `POST /app/remittance/records` | 提交汇款凭证；Idempotency-Key 24h 幂等；≥5 万标记双人复核 |
| REMIT-003 | `GET /app/remittance/records` | 我的汇款记录（range + 游标分页，仅本人） |
| REMIT-004 | `GET /app/remittance/records/{recordId}` | 记录详情（状态/驳回原因/凭证短时签名 URL） |

回链：REQ-APP-069/070 / SC-158/159 / TC-172/173（接口层补充验证 REMIT-003/004）。

## 2. 口径

- 门槛 `x-access=student_realname`：未选学生身份或老师身份 `40311`；学生已选但未实名 `40312`；已实名（`cert_status=APPROVED`）放行。
- 收款账户：`status=active AND is_default=1` 才算启用默认账户；无则 `40401`（App 隐藏入口）。只返回掩码账号。
- 双人复核：金额 ≥ `sys_config.remittance_recheck_threshold`（50000）→ `recheck_required=1`，状态仍 `pending`；App 状态枚举 PENDING/SUCCESS/REJECTED。
- 凭证文件：必须为本人创建的 `REMITTANCE_PROOF` 且已上传完成（`sha256` 非空）；响应凭证地址为短时签名 URL。
- `range`：`7d/30d/90d/1y/all`，缺省 all。

## 3. 自验过程与修复

- 首轮 45/50：**代码缺陷**——`list` 的 `cursor` 缺省（null）被 `parseCursor` 判为非法返回 400，导致默认列表/range 查询失败；修复为空值默认 0、仅非空非法值返回 400，重打包重启后 50/50 PASS。
- 测试数据全部清理，DB 基线复核一致（user 18 / remit 0 / account 1 / file 0），收款账户字段完整恢复。

## 4. 未覆盖 / 待办

- 三端原生 UI 未建，MATRIX 对应行保持「未执行」。
- 管理端汇款审核/复核/统计与收款账户后台（API-001 汇钱域 10 op）未实现；`remark` 字段当前无物理列（仅校验长度未落库），待管理端审核域落地时补 schema/落库口径。
- 待继续：S12 商城/购物车/订单/优惠券（17 op）、S13 AI（6 op）、S14 翻译（6 op），以及管理端 236 op。