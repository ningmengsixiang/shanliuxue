---
project_id: shanliuxue
doc_id: EVD-009
doc_type: EVD
spec_version: 1.0.0
status: 已记录
owner: 验证执行
updated_at: 2026-12-27
changelog:
  - 1.0.0 | 2026-12-27 | 首次登记文件上传闭环（App FILE-001/002 + 管理端 FILE-UPLOAD-TOKEN / FILE-PREVIEW + 本地签名存储 + 业务 URL 解析）接口层验证证据
evd_id: EVD-009
tc_id: TC-061 / TC-062 / TC-064 / TC-080（接口层，非三端 UI 验收；MATRIX 无 FILE 独立行）
sc_id: SC-061 / SC-062 / SC-064 / SC-080（文件上传为上述场景的公共支撑能力）
req_id: REQ-ADM-021 / 022 / 029 / 065（文件上传/预览公共能力，覆盖管理端与 App 两侧）
commit: 42b2b97fe8b04fa5527dafd9e9c3852ecfa51ecf + 2026-12-27 工作区未提交改动
environment: local macOS arm64; OpenJDK 21.0.11; MySQL 8 shanliuxue_admin (租户 000000); Redis 127.0.0.1:6379 db2; 本地文件存储 shanliuxue-admin/backend/data/shlx-files; API base http://127.0.0.1:8086（8085 被本机 aiep-focus-admin 进程占用，沿用 8086）
executed_at: 2026-12-27T13:46:33+08:00
executor: lead (AI)
steps: |
  1. 构建：cd shanliuxue-admin/backend && mvn -q -DskipTests -pl ruoyi-admin -am package
  2. 启动：java -jar ruoyi-admin/target/ruoyi-admin.jar --server.port=8086（约 22s 就绪，/app/bootstrap 返回 200）
  3. 运行：PYTHONPATH=/tmp/pylib python3 docs/99-assets/evidence/EVD-009-file-upload-verify.py http://127.0.0.1:8086（脚本全文随附）
  4. 复核数据库：slx_file / slx_sensitive_access_log / slx_lecture.cover_file_id / slx_global_case.cover_file_id / slx_offer_wall_item.proof_file_id / slx_app_user.avatar_file_id（结果追加在日志末尾）
expected: |
  T0 App 上传凭证（API-APP-FILE-001 POST /app/files/upload-url）：未登录 401；缺 purpose / 非法 purpose / 缺 contentType / 缺 fileSize 40001；
     STUDENT_CERT_FRONT（仅 jpeg/png）传 application/pdf → 40002；AVATAR 超 2MB → 40002；合法申请返回 fileId（数字字符串）、
     uploadUrl（/app/files/{id}/content?expires=&sig=）、method=PUT、headers.Content-Type、expiresAt；slx_file 落库 is_private=0、sha256 为空。
  T1 App 签名直传（PUT /app/files/{id}/content）：无 expires/sig、伪造 sig、过期 sig（expires 在 now 之前）均 40002；Content-Type 与申请不一致 40002；
     实际字节少于声明 40002（不落盘、sha256 仍空）；实际字节超过声明 40002（流式截断「文件大小超过声明」）；合法直传返回 size 与实际一致、sha256 为实际字节 SHA-256 且写入 slx_file；已完成文件再次 PUT 40901。
  T2 App 完成确认（API-APP-FILE-002 POST /app/files/{id}/complete）：未 PUT 即 complete 40002；checksum 格式非法 40001；checksum 不符 40002；
     正确 checksum（sha256(png)）返回 {fileId,status:"READY"}；重复 complete 幂等 READY；不存在 fileId / 他人 fileId 40401。
  T3 App 文件读取（GET /app/files/{id}/content）：公开文件（AVATAR）无签名 200 且字节一致；私有用途 STUDENT_CERT_FRONT 落库 is_private=1，
     无签名 / 伪造签名 40301，有效 GET 签名（HMAC 同口径）200 且字节一致。
  T4 业务 URL 解析：PATCH /app/me 绑定 avatarFileId 后返回 UserSummary.avatarUrl=http://127.0.0.1:8086/app/files/{id}/content；/app/me/summary user.avatarUrl 回显；
     GET avatarUrl 200 字节一致；陈立（slx_app_user.avatar_file_id）→ GET /app/teachers 列表 avatarUrl 回显同一 URL；
     OFFER_PROOF 上传 → 绑定 offer 9000000000000001201 → GET /app/teachers/{陈立} offers[].imageUrl 为带 expires+sig 的签名 URL 且直读 200 字节一致。
  T5 管理端上传凭证（API-FILE-UPLOAD-TOKEN POST /shlx/files/upload-token）：未登录 40101；缺 fileName 40001；application/x-msdownload 不支持 70002；
     fileSize=600000000 超 500MB 70001；非法 sha256 40001；合法申请返回 uploadUrl（含 &sha256=<声明值>）、method=PUT、headers.Content-Type、expiresAt；
     用 uploadUrl 直传成功且 sha256/size 一致；声明 sha256 与实际不符 40002 且不落盘。
  T6 管理端预览（API-FILE-PREVIEW GET /shlx/files/{id}/preview）：不存在 40401；未上传完成 40002；公开文件无需 X-Sensitive-Token 返回 isPrivate=false、
     previewUrl（expires+sig+wm）、expiresInSeconds=300、watermarkText=admin+时间，previewUrl 直读 200 图片字节与原图不同（带水印），且不写敏感访问日志；
     私有文件无令牌 / 错误令牌 40103；Redis 注入短时令牌后带 X-Sensitive-Token 返回 200（isPrivate=true、watermarkText 以 admin 开头、expiresInSeconds=300），
     slx_sensitive_access_log 新增 1 行（scene=FILE_PREVIEW、biz_type=slx_file、operator_id=create_by=admin、ip=127.0.0.1），previewUrl 直读 200 带水印，篡改签名 40301。
  T7 管理端上传公开封面 → App 业务回显：lecture.cover_file_id / global_case.cover_file_id 置为该文件 → /app/home lectures[].coverUrl 与 recommended_cases[].coverUrl
     回显 http://127.0.0.1:8086/app/files/{id}/content（AppFileUrlResolver 统一公开直读路径），直读 200 字节一致（无需令牌）；恢复 null 后回 null。
  T8 清理：删除本次 slx_file 行与磁盘文件、slx_sensitive_access_log 测试行、Redis 注入令牌、测试 App 用户；恢复 lecture/global_case/offer/老师头像原值；
     DB 回到基线（slx_file=0、slx_sensitive_access_log=0、cover_file_id=null、proof_file_id=null、avatar_file_id=null）。
actual: |
  63 条断言全部 PASS（exit=0），断言明细见日志 [01]–[63]。
  关键结果：
  - T0：FILE-001 未登录 {"code":401,"msg":"未登录或登录已失效"}；AVATAR 合法票 fileId=2137062508…（脚本内 19 位雪花），uploadUrl 形如
    http://127.0.0.1:8086/app/files/{id}/content?expires=1798350649&sig=<hex>，headers={"Content-Type":"image/png"}；slx_file 行 is_private=0、sha256=None、mime=image/png、size=987。
  - T1：无签名/伪造/过期签名、Content-Type 不一致（image/jpeg）均 40002；声明 1003 实传 987 →「文件大小与申请不一致」且未落盘；声明 10 实传 987 →「文件大小超过声明（10 字节）」；
    合法 PUT 返回 size=987、sha256=742825a4…（= 原图 SHA-256）并落库；再 PUT 40901「文件已上传完成，不可覆盖」。
  - T2：未上传 complete 40002「文件尚未上传完成」；checksum="abc" 40001；checksum="f"*64 40002「文件校验和不一致」；正确 checksum（sha256(png)）返回 {fileId,status:"READY"}；重复 complete 幂等 READY；不存在 fileId / 他人 fileId 40401。
  - T3：STUDENT_CERT_FRONT 票 is_private=1，私有证件 PUT + complete READY 后：无签名 GET 40301、伪造签名 40301、有效 GET 签名 200 且字节一致（942 字节）。
  - T4：PATCH /app/me 后 UserSummary.avatarUrl 与 GET /app/me/summary user.avatarUrl 均为 http://127.0.0.1:8086/app/files/{avatarFileId}/content，GET 200 字节一致；
    陈立列表 avatarUrl 同步；OFFER_PROOF 绑定 offer 9000000000000001201 后 /app/teachers/{陈立} offers[].imageUrl 为 …/app/files/{id}/content?expires=…&sig=…，直读 200 字节一致（942 字节）。
  - T5：未登录 40101「未登录或令牌无效」；缺 fileName 40001；application/x-msdownload 70002；600000000 字节 70001；sha256="xyz" 40001；
    合法票 uploadUrl 携带 &sha256=cdc2eb5e…；直传返回 size=977、sha256 一致；声明 sha256="0"*64 实传不同字节 →「文件校验和不一致」且不落盘、sha256 仍空。
  - T6：公开文件 preview（isPrivate=false）previewUrl 带 expires+sig+wm，直读 200 图片 977→2256 字节（已叠加斜向水印），敏感访问日志 0 行；
    私有文件无令牌 40103、错误令牌 40103；注入 Redis 键 000000:shlx:sensitive_token:<tok>=1（600s）后带 X-Sensitive-Token 返回 200：
    fileName=EVD009-private-proof.png、isPrivate=true、expiresInSeconds=300、watermarkText=admin 2026-12-27 13:46:…；
    slx_sensitive_access_log 1 行 {operator_id:1, scene:FILE_PREVIEW, biz_type:slx_file, biz_id:<priv_fid>, fields:previewUrl, ip:127.0.0.1, create_by:1}；
    previewUrl 直读 200 图片 942→1979 字节（带水印）；篡改 sig 后 40301。
  - T7：lecture / global_case cover_file_id 设为管理端上传的公开文件后 /app/home coverUrl 均为 http://127.0.0.1:8086/app/files/{lec_fid}/content，直读 200 且字节一致（977 字节）；恢复 null 后 coverUrl=null。
  - T8 DB 复核（日志末尾）：slx_file 剩余 0、slx_sensitive_access_log 剩余 0、lecture cover_file_id=None、global_case cover_file_id=None、offer 1201 proof_file_id=None、teacher 陈立 avatar_file_id=None。
  - 存储选型与已知偏差（如实记录）：
    1) 本机未部署对象存储（sys_oss_config 指向的 MinIO 127.0.0.1:9000 未运行），本切片用「本地磁盘 shanliuxue-admin/backend/data/shlx-files + HMAC-SHA256 短时签名 URL」承载签名直传（PUT）与签名读取（GET），
       URL 形态与状态机（ticket → PUT → complete READY）与契约一致；后续接入真实 OSS 只需替换 ShlxFileStorage 的 URL 生成与读写实现。
    2) slx_file 无 status 列：READY 判定 = sha256 非空且磁盘文件存在；重复 PUT 以 sha256 非空判 40901。
    3) X-Sensitive-Token 的签发（A8 OTP）未实现：本轮仅实现校验（Redis 键 000000:shlx:sensitive_token:<token>，值为操作人 userId——RedisUtils 在 000000 租户上下文下会自动加租户前缀），自验脚本用 redis-cli 预置令牌模拟签发。
    4) 管理端 /shlx/files/{id}/content（签名直传/读取目标）在 security.excludes 排除管理端登录拦截，由 HMAC 短时签名自行鉴权；/shlx/files/upload-token 与 /preview 仍走管理端登录（未登录 40101）。
    5) AppFileUrlResolver 对公开文件统一返回 /app/files/{id}/content（App 直读路径），管理端上传的公开文件同样可经该路径读取（同一 slx_file 记录与磁盘文件）。
    6) 本轮过程中一次自验后清理 SQL 条件过宽误删 3 条种子 App 用户（陈立/周岚/林同学），已按 script/sql/shlx_app_seed.sql 原样恢复（原 id），后续清理改为精确按测试 userId 删除。
result: 通过（接口层；不作为三端原生 UI 验收结论，MATRIX 对应行仍为「未执行」）
artifacts:
  - docs/99-assets/evidence/EVD-009-TC-file-upload-verification.log
  - docs/99-assets/evidence/EVD-009-file-upload-verify.py
---

# EVD-009 — 文件上传闭环（App FILE-001/002 + 管理端 FILE-UPLOAD-TOKEN / FILE-PREVIEW + 业务 URL 解析，接口层）

- 被测模块：`shanliuxue-admin/backend/ruoyi-modules/ruoyi-system`（新增 `ShlxFileStorage`（本地签名存储+水印）、`ShlxFileService`、`ShlxFileController`）、`shanliuxue-admin/backend/ruoyi-modules/ruoyi-shlx-app`（新增 `AppFileService`、`AppFileController`、`AppFileUrlResolver`；改写 `AppAuthService`、`AppContentService`、`AppDiscoverService`、`AppTeacherService`、`AppInteractionService`、`AppRateTestService` 的 URL 字段）、`ruoyi-admin/src/main/resources/application.yml`（`shlx.file.*` 配置 + `security.excludes` 增 `/shlx/files/*/content`）
- 执行记录：[EVD-009-TC-file-upload-verification.log](./EVD-009-TC-file-upload-verification.log) ｜ 可重放脚本：[EVD-009-file-upload-verify.py](./EVD-009-file-upload-verify.py)
- 当前结论：**接口层全链路 63 条断言全部通过（exit=0）**；这是 AI 自研自验的阶段证据，不等同于 `TC-003` / `TC-004` 2.0.0 的三端原生（iOS / Android / HarmonyOS）验收，因此未把 `MATRIX.csv` 任何行改为「通过」。

## 1. 闭环路径（上传凭证 → 签名直传 → 完成确认 → 私有保护 → 业务 URL 回显 → 管理端预览水印 → 清理）

| 步骤 | 角色 | 接口（x-api-id） | 结果 |
|---|---|---|---|
| T0 上传凭证 | App 学生 | `API-APP-FILE-001` `POST /app/files/upload-url` | 通过（purpose 决定类型/上限/敏感属性；未登录 401，校验 40001/40002） |
| T1 签名直传 | 客户端直连 | `PUT /app/files/{fileId}/content?expires=&sig=` | 通过（验签、Content-Type、大小与校验和核对；失败不落盘；重复上传 40901） |
| T2 完成确认 | App 学生 | `API-APP-FILE-002` `POST /app/files/{fileId}/complete` | 通过（未上传 40002、checksum 不符 40002、READY 幂等、越权 40401） |
| T3 读取保护 | 公开 / 私有 | `GET /app/files/{fileId}/content` | 通过（公开直读；私有需 GET 签名，无签名/篡改 40301） |
| T4 业务 URL 解析 | App 各端 | `AppFileUrlResolver` → 头像 / 老师头像 / offer 凭证 | 通过（`/app/me`、`/app/me/summary`、`/app/teachers`、`/app/teachers/{id}` 回显可用 URL） |
| T5 管理端上传凭证 | 管理端（登录） | `API-FILE-UPLOAD-TOKEN` `POST /shlx/files/upload-token` | 通过（70001 超 500MB / 70002 不支持类型 / 40001 参数 / 落库 + &sha256= 直传） |
| T6 管理端预览水印 | 管理端（登录） | `API-FILE-PREVIEW` `GET /shlx/files/{id}/preview` + `GET /shlx/files/{id}/content` | 通过（私有需 X-Sensitive-Token 40103；水印实时叠加；写 slx_sensitive_access_log） |
| T7 封面回显 | 管理端 → App | 讲座 / 案例 `cover_file_id` → `/app/home` | 通过（`lectures[].coverUrl`、`recommended_cases[].coverUrl` 回显并可直读） |
| T8 清理与复核 | — | 数据库直查（pymysql） | 通过（slx_file 0、敏感访问日志 0、业务外键字段恢复 null） |

## 2. 本轮新增接口与能力（6 个端点 + 1 个存储组件 + 1 个 URL 解析器）

| 模块 | 方法 / 路径 | x-api-id | 说明 |
|---|---|---|---|
| App 文件 | `POST /app/files/upload-url` | API-APP-FILE-001 | 按 purpose（11 种：STUDENT_CERT_FRONT/BACK、TEACHER_CERT、EDUCATION_CERT、REMITTANCE_PROOF、OFFER_PROOF、POST_IMAGE、AI_IMAGE、TRANSLATE_IMAGE、AVATAR、OTHER）校验类型与大小上限（2/5/10MB），建 slx_file 记录（sha256 空=未上传，敏感用途 is_private=1），返回 FileUploadTicket{fileId,uploadUrl,method:PUT,headers,expiresAt}（有效期 600s） |
| App 文件 | `PUT /app/files/{fileId}/content` | （uploadUrl 目标） | HMAC-SHA256 签名校验（`PUT\|fileId\|expires`）；Content-Type 与申请一致；边写边算 SHA-256 并限制不超过声明大小；大小/校验和不符删除文件并 40002；已上传 40901；完成后写 sha256 |
| App 文件 | `POST /app/files/{fileId}/complete` | API-APP-FILE-002 | 校验归属（create_by=当前用户，否则 40401）、已上传（否则 40002）、可选 checksum（64 位十六进制 SHA-256）；返回 {fileId,status:"READY"}，幂等 |
| App 文件 | `GET /app/files/{fileId}/content` | （文件读取） | 公开文件直读；私有文件需 `GET` 短时签名（否则 40301）；`wm` 参数存在时对图片实时叠加斜向平铺水印；`Cache-Control: no-store`（私有） |
| 管理端文件 | `POST /shlx/files/upload-token` | API-FILE-UPLOAD-TOKEN | 管理端登录即可；fileName≤200、contentType 白名单（图片/pdf/office/zip/mp4/mov 等）、fileSize≤500MB（70001）、不支持类型 70002、sha256 可选 64 hex；落库 slx_file（create_dept/create_by=当前管理员）；返回 uploadUrl 携带 `&sha256=`（若声明） |
| 管理端文件 | `GET /shlx/files/{id}/preview` | API-FILE-PREVIEW | 管理端登录即可；不存在 40401、未上传完成 40002；私有文件需 `X-Sensitive-Token`（Redis 键 `<租户>:shlx:sensitive_token:<token>` 的值为操作人 userId，否则 40103）并写 `slx_sensitive_access_log`（scene=FILE_PREVIEW）；返回 {fileId,fileName,mime,isPrivate,previewUrl(带 expires+sig+wm),expiresAt,watermarkText(用户名+时间),expiresInSeconds:300} |
| 管理端文件 | `GET /shlx/files/{id}/content` + `PUT /shlx/files/{id}/content` | （uploadUrl / previewUrl 目标） | `/shlx/files/*/content` 已加入 `security.excludes`，由 HMAC 短时签名自行鉴权（PUT 需上传签名，GET 私有文件需读取签名）；`wm` 非空时图片实时叠加水印 |
| 存储 | `ShlxFileStorage` | — | 本地磁盘 `./data/shlx-files/{biz}/{yyyyMMdd}/{fileId}`；HMAC-SHA256 签名（`METHOD\|fileId\|expires`，dev 密钥 `shanliuxue-dev-file-sign-secret-2026`）；流式写入+临时文件原子替换+超限清理；图片水印（Java2D 斜向平铺，webp/gif/非图原样返回） |
| URL 解析 | `AppFileUrlResolver` | — | `url(fileId, preferSigned)`：无记录或 sha256 空 → null；is_private=1 或 preferSigned → 300s 签名 URL；否则公开直读 URL `/app/files/{id}/content` |

> 配置（`ruoyi-admin/src/main/resources/application.yml`）：`shlx.file.storage-dir=./data/shlx-files`、`base-url=http://127.0.0.1:8086`、`upload-expire-seconds=600`、`preview-expire-seconds=300`、`sign-secret=shanliuxue-dev-file-sign-secret-2026`；`security.excludes` 追加 `/shlx/files/*/content`。
> 业务 URL 已接入：`UserSummary.avatarUrl`（`slx_app_user.avatar_file_id`）、`UniversitySummary.logoUrl`（`logo_file_id`）、`UniversityDetail.heroImageUrl`（`cover_file_id`）、`TeacherSummary.avatarUrl`（取 `slx_app_user.avatar_file_id`）、`OfferWallItem.imageUrl`（`proof_file_id`，签名 URL）、`/app/home` 推荐案例与科研讲座 `coverUrl`（`cover_file_id`）、公开用户摘要 `avatarUrl`、录取率测试推荐老师 `avatarUrl`。

## 3. 覆盖的 SC / 接口层结论（MATRIX 不改）

| TC | SC | 接口层已验证要点 | MATRIX 仍为 |
|---|---|---|---|
| TC-061 | SC-061 | 服务方案/讲座/话题/案例的封面与凭证类文件走统一上传凭证→签名直传→READY→公开/签名读取；管理端预览水印与敏感访问留痕 | 未执行（三端 UI 未建） |
| TC-062 | SC-062 | 讲座封面 `cover_file_id` 绑定管理端上传的公开文件 → App `/app/home` lectures[].coverUrl 回显并可直读；恢复后回 null | 未执行（三端 UI 未建；视频 `video_file_id` 播放未接） |
| TC-064 | SC-064 | 话题/案例封面类文件同路径上传读取（案例 `cover_file_id` 已在 `/app/home` recommended_cases[].coverUrl 验证） | 未执行（三端 UI 未建） |
| TC-080 | SC-080 | 热词无文件字段；文件能力作为公共支撑已验证（不涉及） | 未执行 |

> 结论：文件上传闭环（App 侧 2 个契约 op + 2 个签名直传/读取端点 + 管理端 2 个契约 op + 2 个签名直传/读取端点）已打通，且业务响应中的头像/封面/offer 凭证 URL 已从硬编码 null 改为按 slx_file 记录解析；管理端 `/shlx/**` 累计新增 op 仍为 29（EVD-005 3 + EVD-006 7 + EVD-008 19；本轮 FILE-UPLOAD-TOKEN / FILE-PREVIEW 按公共能力计，未计入 FIELDS 计数口径）；**不更改 MATRIX 任何行**（仍 通过 3 / 未执行 191）。

## 4. 自验过程中发现并修复的问题

| # | 问题 | 处理 | 复验 |
|---|---|---|---|
| 1 | 脚本初版「过期签名」用例用 `expires = 原值 − 10`，因票有效期 600s 仍 > now，被正确放行；后续用例连带失败 | 改为 `expires = now − 5` 并同口径重算签名 | `[12]` PASS（重跑后 63/63） |
| 2 | 脚本按 `global:shlx:sensitive_token:<tok>` 预置 Redis 令牌，预览仍 40103；用 `redis-cli MONITOR` 抓包发现 `RedisUtils.getCacheObject` 实际读取 `000000:shlx:sensitive_token:<tok>`（RedisUtils 在租户上下文自动加租户前缀，SA-Token 的 `global:` 前缀不适用于 RedisUtils） | 脚本预置键改为 `000000:shlx:sensitive_token:<tok>`，并在 EVD 记录实际键口径 | `[56]` `[57]` PASS |
| 3 | 脚本期望管理端上传的公开封面回显 `/shlx/files/{id}/content`，实际 `AppFileUrlResolver` 统一返回 App 直读路径 `/app/files/{id}/content`（同一 slx_file 记录、公开可读） | 统一口径：App 侧响应一律 `/app/files/{id}/content`；脚本直读该 URL 验证 200 与字节一致 | `[60]`–`[62]` PASS |
| 4 | 一次自验后清理 SQL 条件过宽（`id > 2137060000000000000 and create_time > now() - interval 2 hour`）误删 3 条种子 App 用户（9000000000000000201 陈立、9000000000000000202 周岚、9000000000000000301 林同学） | 按 `backend/script/sql/shlx_app_seed.sql` 第 73–76 行原样 `REPLACE INTO` 恢复 3 行（原 id）；脚本清理改为精确按本次测试 userId 删除，并登记第二个测试用户 | DB 复核（种子用户存在、本次测试用户 0 残留） |

> 已知偏差（不隐瞒）：本轮未接入真实对象存储（本地磁盘 + HMAC 签名替代，契约 URL/状态机不变）；`X-Sensitive-Token` 仅校验不签发（A8 OTP 未实现，脚本模拟写入）；管理端文件操作通过 `@Log` 落 `sys_oper_log`（审计留痕保留）；`slx_file` 无 status 列，READY 以 sha256 非空 + 磁盘文件存在判定。

## 5. 未覆盖 / 待办（不夸大）

- 三端原生 UI 工程（iOS / Android / HarmonyOS）仍未建：本轮未做任何 UI 验收。
- A8 OTP 与 `X-Sensitive-Token` 签发流程未实现（仅校验）；管理端/App 的 OSS 真实通道未接（本机 MinIO 未运行）；图片水印对 webp/gif 原样返回；视频播放（讲座 `video_file_id`）未接；仍有部分 URL 字段为 null（App 品牌 logo、社区帖子作者头像 `authorAvatarUrl`、预约列表/详情的学生与老师头像 `studentAvatarUrl`/`teacherAvatarUrl`、社区帖子封面 `coverUrl`、`/app/search` 帖子作者头像等）。
- FIELDS-003 组 25 op、FIELDS-004 的 `ugc-hot-spots` / `rate-hot-universities` 未实现；`MATRIX.csv` 仍为 通过 3 / 未执行 191；READINESS-003 仍为「开发已获授权、自主验收未就绪」；本轮改动未做 git commit / PR（用户未要求）。