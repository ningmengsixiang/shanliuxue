# 验收证据目录（evidence）

> 2026-12-29 补充：`EVD-025`（首页小闪 10.5s 动态/尾巴、双卡透明图标、四端小兔、Android 圈子四流/全屏发布/草稿箱/图片上传/关注/加购真实联动；后端 city_code 推导 + 种子补数；Android/iOS 构建与接口层 curl 自验通过；Pixel 4 真机已复验 9 张截图 `EVD-025-01..09`、`EVD-025-10`（GIF 连续抽帧 8 状态拼图）、`EVD-025-11`（无兔/整兔两帧；Android GIF 静帧修复后真机复验），并修复 5 项真机缺陷：Tab 滚动错位、封面跨 Tab 不一致（上传 8 张封面绑定种子帖 `images_json` + `SlxCoverImage` 远程加载）、发布页独立全屏路由、开发口吻文案、发现流新帖置顶）。
>
> 2026-12-29 补充：`EVD-020`（H5 49 路由与管理端 6 个 `/shlx/**` 业务页接真实 API，9/9 + 6/6 浏览器 E2E）、`EVD-021`（管理端工作台去重 + 17 张空业务表测试数据 + 30 个 Tab 浏览器 E2E 全部有数据、0 error）、`EVD-022`（三端原生工程：iOS Swift+UIKit 构建成功 / Android Kotlin+Compose 离线构建成功 APK 6.8M / HarmonyOS ArkTS+ArkUI Stage 14 个 .ets 静态校验通过未编译；学生/老师 `/app/**` 角色穿测 29/29 PASS，管理端 30 Tab E2E FAILS=0；运行态 UI 穿测待环境）、`EVD-023`（Android 真机 Pixel 4 安装启动成功 + 学生核心页面真机 UI 穿测：登录/首页/探索/院校详情/圈子/消息/我的；登录页服务地址可编辑，无网络手机经 adb reverse 联调；截图 4 张）。
>
> 已登记 `EVD-001`（TC-089）、`EVD-002`（TC-087）、`EVD-003`（TC-046）、`EVD-004`（App 闭环 S1–S5 接口层，非三端 UI 验收）、`EVD-005`（App 实名认证→管理端审核→预约→站内信 全链路 S6–S10 接口层，非三端 UI 验收）、`EVD-006`（老师端入驻→管理端审核→offer 墙→资料变更→预约 全链路 TCH-001..010 + 管理端 7 接口，接口层，非三端 UI 验收）、`EVD-007`（学生侧 选校/收藏/关注/搜索/首页 全链路 SCHOOL-001..005 + ME-007/008/009/011/014 + TEACHER-003 + SEARCH-001/002 + HOME-001 共 14 个接口，接口层，非三端 UI 验收）、`EVD-008`（管理端 App 内容运营后台 服务方案 SERVICE-PLAN-* 6 + 科研讲座 LECTURE-* 6 + 话题 TOPIC-* 5 + 搜索热词 HOT-SEARCH-* 2 共 19 个 op → App 首页/搜索可见性，接口层，非三端 UI 验收）、`EVD-009`（文件上传闭环 App FILE-001/002 + 管理端 FILE-UPLOAD-TOKEN / FILE-PREVIEW + 本地签名存储 + 业务 URL 解析（头像/封面/offer 凭证等），接口层，非三端 UI 验收）、`EVD-010`（App 内容消费闭环 服务方案 PLAN-001/002 + 科研讲座 LECTURE-001..003 + 全球案例 CASE-001..003 + 招生项目 PROGRAM-001..003 共 11 个 op，含管理端发布→App 消费→互动→下线→清理全链路，接口层，非三端 UI 验收）、`EVD-011`（App 账户/协议/积分/设备 S8 19 个 op：AUTH-003/004/005/008 + LEGAL-001/002/003 + ABOUT-001 + INVITE-001 + ME-006/010/012/013 + POINTS-001..004 + MSG-005/006，接口层，非三端 UI 验收）、`EVD-012`（App 院校/排名/专业/学分转化/测试 S9 19 个 op：UNIV-003..008 + RANK-001/002 + MAJOR-001/002 + CT-001/002 + LEAD-001 + RATE-001/005 + OTHER-001..004，接口层，非三端 UI 验收）、`EVD-013`（App 社区 S10 13 个 op：COMM-001..013，接口层，非三端 UI 验收）、`EVD-014`（App 汇款 S11 4 个 op：REMIT-001..004，接口层，非三端 UI 验收）、`EVD-015`（App 商城交易 S12 17 个 op：MALL/CART/ORDER/COUPON，接口层，非三端 UI 验收）、`EVD-016`（App AI 小闪 S13 6 个 op + 翻译 S14 6 个 op：AI-001..006 + TRANS-001..006，接口层，非三端 UI 验收）；此 README 仍规定存放与命名。不得把文档自查/自述当作产品验收证据。

## 命名

- `EVD-001-<说明>.png` / `EVD-001-<说明>.json` / `EVD-001-<说明>.md`
- EVD ID 与 `MATRIX.csv.evd_id` 一一对应；EVD 可从矩阵和 TC 双向查到。

## 最小字段

```yaml
evd_id: EVD-001
tc_id: TC-001
sc_id: SC-001
spec_version: 0.1.0
commit: <sha>
environment: <env / browser / API base>
executed_at: 2026-12-17T10:00:00+08:00
executor: <agent or name>
steps: "<可重放命令/操作>"
expected: "<预期>"
actual: "<实际>"
result: 通过 / 失败
artifacts: ["...png", "...log"]
```

## 规则

- 失败证据同样保留；不得补拍、伪造或修改。
- UI 需关键状态截图（含空/加载/错误）；API 需请求/响应/测试报告；数据需查询与结果。
- 不得包含真实个人敏感信息；测试数据须虚构并脱敏。
- 记录环境、commit、命令/步骤，确保他人可重放。
- `EVD-015`（App 商城/购物车/订单/优惠券 S12 17 个 op，接口层，非三端 UI 验收）
- `EVD-016`（App AI 小闪 S13 6 个 op + 翻译 S14 6 个 op：AI-001..006 + TRANS-001..006，接口层，非三端 UI 验收）
- EVD-017：管理端认证/看板/用户 15 op（S15）接口层验证（25/25 PASS）。
- EVD-018：管理端 UGC 审核域 22 op（S16）接口层验证（35/35 PASS）。
- EVD-019：管理端剩余 199 op（S17–S20 内容/院校、考试/AI、业务、平台/系统域）接口层全量验证（202/202 PASS；管理端 283/283 op 接口层实现）。

- `EVD-024`（Android 端按 H5/设计稿全量重做后 Pixel 4 真机逐页验收，24 组截图；取代 EVD-023 作为 Android 界面设计验收依据；含本轮修复与已知限制）

> 2026-12-30 新增：`EVD-026`（首页小兔与 hero 框体比例对齐设计稿：H5 与 Android 首屏几何 174/-20、GIF 182×104 左 -17 顶 50，完整露出洞口；H5 双卡深卡标题左对齐、热门排名 QS/THE/USN 文本牌居中不裁切、案例卡首字徽标去“—”；Android 双卡建筑底图少裁 6dp、5 宫格按钮 weight 自适应 38dp 图标、排名牌 48dp/USN；截图 `EVD-026-01..06`，Pixel 4 真机 + H5 390×844 复核）。

> 2027-01-02 新增：`EVD-028`（对照 `闪留学 设计搞/` 补齐 Android 名师主页/预约表单/录取率测试真实提交与结果页，修正 iOS/HarmonyOS 预约/录取率契约；管理端修复写接口响应信封拆包与搜索配置默认键合并两处缺陷；Chrome CDP 全功能穿测：67 资源 Tab 通用交互 0 失败 + 数据看板 9 Tab + 工作台 + 27 项真实写操作/配置保存/敏感词增删全部 PASS；证据 `EVD-028-admin-67tabs-report.json`、`EVD-028-admin-actions-report.json`、`EVD-028-admin-*.png/log`、`EVD-028-android-api-flows.log`）。
