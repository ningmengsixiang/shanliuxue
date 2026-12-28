---
project_id: shanliuxue
doc_id: EVD-018
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-29
changelog:
  - 1.0.0 | 2026-12-29 | 首次登记管理端 UGC 审核域切片 S16：UGC 热点配置 2 + 帖子 5 + 评论 2 + 院校讨论 2 + 敏感词 6 + 举报 3 + 申诉 2（共 22 op）接口层验证证据
evd_id: EVD-018
tc_id: TC-161..TC-170（管理端 UGC 审核域接口层补充验证；非管理端 UI 验收，MATRIX 对应行仍为「未执行」）
sc_id: SC-150..SC-160
req_id: REQ-ADM-024..030
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-29 工作区未提交改动
environment: local macOS arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379 db2; API base http://127.0.0.1:8086
executed_at: 2026-12-29T00:45:00+08:00
executor: lead (AI)
steps: |
  1. 代码：新建 ShlxAdminUgcService + ShlxAdminUgcController，覆盖 22 op。
  2. 构建与启动：mvn -q -f shanliuxue-admin/backend/pom.xml -DskipTests -pl ruoyi-admin -am package；java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086（/app/bootstrap 200）。
  3. 运行：python3 docs/99-assets/evidence/EVD-018-admin-ugc-verify.py（临时插入 990001..990005 测试帖子/评论/讨论/举报/申诉，操作完成后清理；热点配置恢复原值）。
expected: |
  T1 HOTSPOT-GET/SAVE：读取热点配置；items 全量保存；缺少 title 40001；恢复原配置成功。
  T2 POST-LIST：分页 total/rows；reviewStatus+keyword 筛选命中；POST-GET 返回全文、reviewLogs、comments。
  T3 POST-MODERATE：take_down 写 reviewLogId 且 status=offline/reviewStatus=taken_down；expectedReviewStatus 不符 40901；restore 成功。
  T4 POST-FEATURE：isFeatured true/false 切换并返回 updatedAt。
  T5 POST-BATCH-MODERATE：单条成功 total=1/succeeded=1；重复 postIds 拒绝。
  T6 COMMENT/DISCUSSION：列表筛选命中；moderate 写审核日志并更新状态。
  T7 SENSITIVE-WORD：列表；新增默认 enabled；重复 40903；详情；更新；导入 skip（新增1/跳过1/失败1）/overwrite（更新1）；删除；删除后 40401。
  T8 REPORT：列表/详情（targetSummary、evidenceFiles）；valid 成立联动下架 targetStatus=offline；重复处理 40901。
  T9 APPEAL：列表；approve 通过恢复内容 restored；重复复核 40901。
  T10 清理：临时数据与审核日志删除；sensitive_word/report/appeal 回到 0；热点配置恢复原 3 条。
actual: |
  35 条断言全部 PASS（exit=0），明细见日志。
  关键结果：hotspot 3 条读取/写入/恢复；posts list total=3、筛选 1；take_down→40901 冲突→restore→feature→batch pass 全通过；评论/讨论审核通过；敏感词 CRUD+导入通过；举报 valid 联动下架、申诉 approve 恢复；清理后 baseline (0,0,0)。
result: 通过
artifacts:
  - docs/99-assets/evidence/EVD-018-管理端UGC审核闭环.md
  - docs/99-assets/evidence/EVD-018-TC-admin-ugc-verification.log
  - docs/99-assets/evidence/EVD-018-admin-ugc-verify.py
---
