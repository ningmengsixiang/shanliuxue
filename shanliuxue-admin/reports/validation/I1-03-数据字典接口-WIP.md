# I1-03 数据字典接口（WIP，未验收）

- 日期：2026-12-21
- 对应：ROADMAP-001 I1 / I1-03 数据字典接口 / REQ-ADM-076（ADM-M15-03）/ SC-087 / TC-087
- 基线：`a6e664d8f753a809f2f939d1e455d5e2e9284ea8`（main）
- 分支：`feat/i1-03-data-dict`（未 commit，dirty 待 review）
- 状态：**实现与本地编译/单测完成；未执行 TC-087、未改 MATRIX/EVD，不能宣称验收通过**

## 1. 已实现接口（7 个 operation）

| API ID | method path | 权限 | 写保护 |
| --- | --- | --- | --- |
| API-SYS-DICT-LIST | GET /shlx/sys/dicts | sys:dict:view | — |
| API-SYS-DICT-CREATE | POST /shlx/sys/dicts | sys:dict:edit | @RepeatSubmit + @Log |
| API-SYS-DICT-GET | GET /shlx/sys/dicts/{id} | sys:dict:view | — |
| API-SYS-DICT-UPDATE | PUT /shlx/sys/dicts/{id} | sys:dict:edit | @RepeatSubmit + @Log |
| API-SYS-DICT-ITEM-GET | GET /shlx/sys/dict-items/{id} | sys:dict:view | — |
| API-SYS-DICT-ITEM-UPDATE | PUT /shlx/sys/dict-items/{id} | sys:dict:edit | @RepeatSubmit + @Log |
| API-SYS-DICT-ITEM-CREATE | POST /shlx/sys/dict-items | sys:dict:edit | @RepeatSubmit + @Log |

实现文件：
- `shanliuxue-admin/backend/ruoyi-modules/ruoyi-system/src/main/java/org/dromara/system/controller/system/ShlxSysDictController.java`
- `.../service/ShlxSysDictService.java`
- `.../domain/bo/ShlxDictTypeCreateBo.java`、`ShlxDictTypeUpdateBo.java`、`ShlxDictItemCreateBo.java`、`ShlxDictItemUpdateBo.java`
- `.../domain/vo/ShlxDictTypeVo.java`、`ShlxDictItemVo.java`

字段/口径：
- DictTypeItem：`dictId`(string)、`code`、`name`、`status`(enabled/disabled)、`remark`、`itemCount`、`createdAt`、`updatedAt`；GET 详情另加 `items[]`。
- DictItemDetail：`dictItemId`(string)、`dictId`(string)、`dictCode`、`dictName`、`itemKey`、`itemValue`、`sort`、`status`、`extJson`(object|null)、`createdAt`、`updatedAt`。
- 物理映射：dictId←dict_id、code←dict_type、name←dict_name、itemKey←dict_value、itemValue←dict_label、sort←dict_sort；itemCount 由 sys_dict_data 按 dict_type 计数（含停用项）。
- 详情 items 按 `dict_sort ASC, dict_code ASC` 取全部项（不过滤 status）。
- list 查询参数按 API-001：`keyword`（code/name 模糊）、`status`、`page`（默认 1）、`pageSize`（1–100，默认 20）、`sortBy`、`sortOrder`。sortBy 白名单：createdAt/updatedAt/code/name/dictId（另容 snake_case）；默认 createdAt 倒序；非法 sortBy/status/sortOrder → 40001。
- `keyword`/`status` 为 null 时不过滤；`status=enabled` 同时包含存量 status NULL 行（NULL 读作 enabled）；`status=disabled` 精确过滤。停用后按 id / 详情仍可读。
- 时间：新 DTO 输出带时区 offset 的 ISO 8601（例 `2026-12-21T14:44:03+08:00`），用 `OffsetDateTime.parse` 验证；不是项目全局的 `yyyy-MM-dd HH:mm:ss`。存量 `update_time` 为 NULL 时 `updatedAt` 回退 `createTime`（否则无法满足必填 string）。
- 新建默认：dict status=enabled；item sort=0、status=enabled。更新时可选字段为 null 表示保留原值（契约未明说，按模板 updateById 语义；在工作记录中标注）。
- 更新不可改：dict 的 `code`、item 的 `dictId`（请求体带不同值时 40002；不传不影响）。已用可选字段实现该保护，不属契约表必填字段。
- 校验长度：code≤50、name≤100、remark≤255、itemKey≤50、itemValue≤100；另做 service 层空值/长度/status 校验（直接调用 service 也能拒绝）。业务异常码使用 40001 参数/40002 业务/40401 不存在；但 `@Validated` 触发的请求体校验走项目 GlobalExceptionHandler，返回 R.fail(msg) 的既有 code=500，非本切片改动范围。

## 2. DDL 差值（按 DDL-REVIEW-001 R-03/R-10/R-13）

- `sys_dict_type` + `status VARCHAR(16) NULL`（无 DEFAULT、无 ext_json）。
- `sys_dict_data` + `status VARCHAR(16) NULL`、`ext_json JSON NULL`、`UNIQUE KEY uk_sys_dict_data_dv (tenant_id, dict_type, dict_value)`。
- 同步 `backend/script/sql/base/ry_vue_5.X.sql` 与 `full/ry_vue_5.X.sql` 的 CREATE TABLE；两文件各 44 条字典 INSERT 改为显式列名（10 type + 34 data），将新增列留空（NULL），避免列数变化破坏导入。
- 本地预检（变更前）：sys_dict_type 10 行、sys_dict_data 34 行；`(tenant_id, dict_type, dict_value)` 重复分组 **0 行**；无冲突，未删数据。
- 可重复执行的差值脚本：`shanliuxue-admin/reports/validation/I1-03-数据字典DDL差值.sql`（information_schema 判列/索引，存在即 no-op）。
  - 本地 `shanliuxue_admin`：连续执行 2 次均 exit 0；首次新增 3 列 + 唯一键，第二次 no-op。
  - 终态 information_schema：3 列均 YES/NULL；索引列序 tenant_id, dict_type, dict_value (NON_UNIQUE=0)。
  - 空库 fresh import：base/full 分别 drop→create→import **各重复两次**，均 exit 0；10 type / 34 data，重复分组 0；对导入后的临时库再跑差值脚本 exit 0。临时库已 DROP。
- 存量行 status 均保持 NULL（未回填）；`sys_dict_type` 10、`sys_dict_data` 34，测试数据清理后 i1_03_* 残留 0。
- 未修改冻结基线文档；未改前端。

## 3. 测试与本地验证

JDK：OpenJDK 17.0.19（JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home）。
Maven 离线 temp repo：`/tmp/slx-m2-links/repository`，`-Duser.home=/tmp/slx-i1-03-home`。

1) 编译（exit 0）：
`mvn -o -q -Duser.home=... -Dmaven.repo.local=... -DskipTests compile`

2) I1-03 测试（exit 0；Contract 1 + Integration 5 = 6，Failures 0 / Errors 0）：
`mvn -o -q ... -DskipTests=false -Dtest=ShlxSysDictIntegrationTest,ShlxSysDictContractTest -Dsurefire.failIfNoSpecifiedTests=false test`

- `ShlxSysDictIntegrationTest`（@SpringBootTest，真实 MySQL，finally 清理）：
  - listFindsByKeywordAndStatusAndIgnoresNullFilters：keyword/status 过滤、null 忽略、itemCount、停用后 status 过滤排除与按 id/详情可读、ISO 时间、dictId string。
  - createEnforcesCodeUniquenessAndValidationAndUpdateRejectsCodeChange：code 唯一、空/超长/非法 status 校验、code 不可改（改时抛错且 DB 不变）、改 name 成功。
  - itemKeyIsUniquePerDictAndDetailItemsAreSortedBySort：同 dict itemKey 唯一、异 dict 可重名、items 按 sort 10/20/30 返回、itemCount=3、dictId 不可改、更新改 sort 生效。
  - disabledItemRemainsReadableAndExtJsonRoundTrips：item 停用后按 id 可读、详情仍返回全部项、模板字典标签读取仍含停用项、extJson 往返、未传 extJson 保留。
  - templateDictServicesStillReadAfterColumnExtend：模板 `ISysDictTypeService`/`ISysDictDataService` 的列表读取仍正常（未破坏 /system/dict 模板）。
- `ShlxSysDictContractTest`：7 个 operation 的权限码、路径、HTTP 方法、写操作 @RepeatSubmit+@Log、读操作无写保护。

3) 既有 Shlx 回归（全部通过，18 tests / 0 failures / 0 errors）：
`-Dtest=ShlxAppointmentIntegrationTest,ShlxAppointmentServiceTest,ShlxAppointmentSlaServiceTest,ShlxSystemParamServiceTest,ShlxSysDictIntegrationTest,ShlxSysDictContractTest`

## 4. 未解决风险 / 口径说明（需要 review）

1. **X-Idempotency-Key 未落地**：沿用项目现有 `@RepeatSubmit`（5s，token+URL+参数 hash 的 Redis 防重，不读 X-Idempotency-Key）。TDD §5.1 的 24h 幂等键 + 首次结果重放仍缺统一拦截器（I1-01 同样如此）。按 lead 指示不新增拦截。
2. **权限种子未落**：`sys:dict:view`/`sys:dict:edit` 在 PERMISSION-MAP-001 标注为 `api_only_unseeded`，sys_menu 无对应权限点、未授给角色；本次仅加 `@SaCheckPermission`，未自行造授权（待用户/架构确认角色归属）。超级管理员之外能否访问取决于现有权限实现。
3. **请求体校验错误码**：`@Validated` 失败走既有 GlobalExceptionHandler → R.fail(msg)（code=500），不是 API-001 的 40001；未改公共 handler。直接调用 service 的参数校验用 40001。
4. **更新可选字段语义**：FIELDS-002 未明说 null 的含义；本实现为 null=保留原值（不是清空）；要清 remark 可传 `""`，extJson 无清空路径。如需 PUT 全量替换语义需确认。
5. **时间格式**：按 FIELDS-002 §1 用带 offset 的 ISO 8601，与项目全局 `yyyy-MM-dd HH:mm:ss` 不同（lead 已确认）。存量 `update_time` NULL 回退 createTime。
6. 未做删除接口、未改 MENU/ROLE 种子、未做前端、未执行 TC-087 / 未写 EVD / 未改 MATRIX。
