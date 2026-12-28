---
project_id: shanliuxue
doc_id: EVD-016
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-28
changelog:
  - 1.0.0 | 2026-12-28 | 首次登记第十三/十四切片 S13+S14：App AI 小闪 6 个 op（AI-001..006）与翻译 6 个 op（TRANS-001..006）接口层全链路验证证据
evd_id: EVD-016
tc_id: TC-146..TC-152（AI 小闪/翻译接口层补充验证；非三端 UI 验收，MATRIX 对应行仍为「未执行」）
sc_id: SC-132..SC-138
req_id: REQ-APP-043..049
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-28 工作区未提交改动
environment: local macOS arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379 db2; API base http://127.0.0.1:8086
executed_at: 2026-12-29T00:40:00+08:00
executor: lead (AI)
steps: |
  1. 代码：新建 AppAiService / AppAiController（AI-001..006）与 AppTranslationService / AppTranslationController（TRANS-001..006）
  2. 种子：slx_ai_config 新增 ai_enabled=true、ai_default_quota=8000、ai_quick_prompts(4)、ai_guessed_questions(3)、ai_disclaimer、translation_text_max_length=2000（已写入 shlx_app_seed.sql 并入库）
  3. 构建与启动：mvn -q -f shanliuxue-admin/backend/pom.xml -DskipTests -pl ruoyi-admin -am package；java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086（/app/bootstrap 200）
  4. 运行：PYTHONPATH=/tmp/pylib python3 docs/99-assets/evidence/EVD-016-app-ai-translation-verify.py http://127.0.0.1:8086
  5. 复核数据库：slx_ai_config / slx_ai_session / slx_ai_message / slx_app_translation_history / slx_app_user(ai_quota_total/ai_quota_used) / slx_sensitive_word / slx_file / slx_university
expected: |
  T1 AI-001 首页：未登录 401；新用户自动初始化额度 8000（total=8000/used=0），返回 quotaTotal/quotaRemaining/quickPrompts(4)/guessedQuestions(3)/recommendedUniversities(3 所 published 院校)/disclaimer/enabled=true。
  T2 AI-002/003 会话：会话列表游标分页（仅本人，字段 sessionId/title/lastMessageAt/messageCount）；新建会话默认「新对话」、自定义标题、超 200 字 400。
  T3 AI-005 发送与额度：缺 Idempotency-Key 400；空内容/超 2000 字/非法 capability/PHOTO 缺 imageFileId/不存在会话/他人会话均 400/404；成功返回 USER+ASSISTANT 两条消息，助手带免责声明与 usage(inputChars/outputChars)、quotaAfter；额度一次性扣减=输入+输出字符数并落库 ai_quota_used，quotaRemaining=8000-扣减；默认标题自动取首条提问前 20 字；同 Idempotency-Key 重试幂等不重复扣额；输入含敏感词 400 不扣额；PHOTO 带本人 AI_IMAGE 文件成功、不存在文件 400；额度不足 42210 不扣额不落消息；总开关关闭 AI-001..005 全部 40302。
  T4 AI-004 消息列表：返回 items 与 quotaRemaining、游标分页（limit=1 nextCursor=1 翻页）；他人会话 404。
  T5 AI-006 删除会话：他人 404；本人成功 success=true 并清除会话及消息；删除后消息列表 404、重复删除 404。
  T6 TRANS-001 配置：语言 zh/en、两对互译、3 场景、textMaxLength=2000；未登录 401。
  T7 TRANS-002 文本翻译：auto 识别中→英词典译文（你好→Hello、我想申请留学→I want to apply to study abroad）、英→中 Hello→你好；指定源语言未命中词典返回 Mock 模板译文；空文本/非法 targetLang/源=目标/非法 scene 400；超 2000 字 42901；恰好 2000 字通过；历史落库 source_type=TEXT、expire_at≈30 天后。
  T8 TRANS-003 图片 OCR：FILE-001/002 上传 TRANSLATE_IMAGE 后调用 OCR，Mock OcrProvider 返回固定原文并译为中英对应译文，落库 source_type=OCR+ocr_file_id；缺 fileId/不存在/他人文件/源=目标 400。
  T9 TRANS-004 历史：倒序分页（total/nextCursor/hasMore）、字段齐全、range=3d/7d 可用、非法 range 400、limit=2 翻页不重复；过期（expire_at 已过）记录不返回；按用户隔离。
  T10 TRANS-005/006：他人删除 404；本人单删成功并移除 DB、重复删除 404、非法 ID 404；清空历史 success=true 且 DB/列表归零。
  T11 清理：删除测试用户及其 AI 会话/消息/翻译历史/文件，删除测试敏感词与幂等键，恢复 ai_enabled=true；DB 计数回到基线。
actual: |
  92 条断言全部 PASS（exit=0），明细见日志 [01]–[92]。
  关键结果：
  - AI 首页：quotaTotal=8000/quotaRemaining=8000，quickPrompts 4 条、guessedQuestions 3 条、推荐院校 3 所（墨尔本大学/悉尼大学/香港大学），disclaimer 含「不构成录取承诺或专业建议」。
  - 会话与发送：默认标题自动更新为首条提问；首条消息 input=16/out=125 扣 141，DB ai_quota_used=141；PHOTO 二次消息累计扣减一致；同幂等键重试 messageId 相同、消息数仍 2；额度只剩 5 时返回 42210 不扣额不落消息；总开关关闭 5 个接口均 40302。
  - 敏感词：插入测试词后包含该词返回 400 且不扣额度；删除后恢复。
  - 删除会话：DB 会话与消息清零，重复删除 404。
  - 翻译：auto「你好」→Hello；「我想申请留学」→I want to apply to study abroad；OCR→「这是一段用于申请文书的示例 OCR 文本。」；历史 6 条倒序 total=6，limit=2 翻页 nextCursor=2，过期记录隐藏后 total=5；单删/清空归零。
  - 基线：清理后 user=18、session=0、message=0、translation=0、file=0、sensitive_word=0，与初始一致。
result: 通过
artifacts:
  - docs/99-assets/evidence/EVD-016-App-AI小闪与翻译闭环.md
  - docs/99-assets/evidence/EVD-016-TC-app-ai-translation-verification.log
  - docs/99-assets/evidence/EVD-016-app-ai-translation-verify.py
---

# EVD-016：App AI 小闪与翻译（S13+S14）

- 范围：API-APP-AI-001..006（6 op）+ API-APP-TRANS-001..006（6 op），共 12 个 op，App 端全部 155 个 op 至此均有实现与接口层验证。
- 适配器：开发期按 SDD D-APP-09 走 Mock（固定 AI 回复 / 固定翻译词典与模板 / 固定 OCR 原文），未接第三方。
- 结论：**接口层 92/92 断言 PASS**；三端原生 UI、真机与外部供应商接入尚未执行，不声称验收通过，未改 `MATRIX.csv`。
