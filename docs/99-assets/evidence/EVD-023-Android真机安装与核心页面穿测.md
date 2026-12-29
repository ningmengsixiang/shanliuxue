---
project_id: shanliuxue
doc_id: EVD-023
doc_type: EVIDENCE
spec_version: 1.0.0
status: 已冻结
owner: lead (AI)
updated_at: 2026-12-29
changelog:
  - 1.0.0 | 2026-12-29 | Android 真机（Pixel 4）安装并启动成功；登录页新增可编辑服务地址（默认局域网 http://172.16.30.94:8086）；通过 adb reverse tcp:8086 连接后端完成学生真机穿测（登录 → 首页 → 探索/院校详情 → 圈子 → 消息 → 我的）
---

# EVD-023 — Android 真机安装与核心页面穿测

- **日期**：2026-12-29
- **执行人**：lead (AI)
- **设备**：Google Pixel 4（`adb devices` 状态 `device`；USB 设备；`model:Pixel_4 product:flame`）
- **应用**：`com.shanliuxue.app`，`versionName=2.0.0`，`versionCode=1`，`minSdk=26`，`targetSdk=34`，APK 6.8M（Debug）
- **环境**：macOS 本机；后端 `http://127.0.0.1:8086`（`*:8086` 监听）；手机无 Wi-Fi/移动网络（`wlan0` 不存在、ping 宿主机 `Network is unreachable`），因此通过 `adb reverse tcp:8086 tcp:8086` 将手机 `127.0.0.1:8086` 转发到本机后端

## 1. 安装与启动

```bash
adb install -r shanliuxue-app/android/app/build/outputs/apk/debug/app-debug.apk
# Performing Streamed Install / Success
adb shell am start -n com.shanliuxue.app/.MainActivity
# topResumedActivity=com.shanliuxue.app/.MainActivity
```
- 安装成功，冷启动进入登录页（截图 `EVD-023-android-login.png`）：品牌标题、服务地址输入框（`http://172.16.30.94:8086` 可编辑）、手机号/验证码、协议勾选、登录按钮。
- 登录页真机可手动修改服务地址；为本次无网络手机联调，将设备本地 `slx_native_session` 的 `apiBase` 设为 `http://127.0.0.1:8086`（代码写入路径 `SlxSession.setApiBase` 保存到 SharedPreferences）。

## 2. 真机 UI 穿测（学生 13800000002）

| 步骤 | 操作 | 结果 |
|---|---|---|
| 登录 | 输入手机号 `13800000002` → 点「获取验证码」→ 输入 `123456` → 点「登录 / 注册」 | 成功进入首页（`EVD-023-android-home.png`）：你好，林同学；大学生 · 已实名：已通过；未读消息 12；可用积分 120；推荐院校 3；墨尔本大学 QS #13、悉尼大学 QS #18、香港大学 |
| 探索 | 点底栏「院校」 | 显示 探索/院校/专业/名师 分段、搜索框、共 4 条结果；墨尔本大学/悉尼大学/香港大学/哥伦比亚大学 列表可见 |
| 院校详情 | 点墨尔本大学「查看详情与招生要求 ›」 | 打开详情（`EVD-023-android-detail.png`）：墨尔本大学、世界排名 #13（QS 2026）、浏览 20、开设项目 4 个、收藏院校/加入选校清单、学校简介、地理位置、本科申请（录取率区间 0.15–0.30、截止时间、语言要求、材料、流程、学费）；返回键回到列表 |
| 圈子 | 点底栏「圈子」 | 显示 共 2 条留学经验与讨论：墨尔本大学教育学硕士申请经验分享（点赞 12、评论 3）、悉尼大学和墨尔本大学怎么选（点赞 6、评论 1），含查看详情入口 |
| 消息 | 点底栏「消息」 | 显示 共 12 条消息 · 12 条未读，列表含老师已接受预约等；有刷新/全部已读按钮与单条已读提示 |
| 我的 | 点底栏「我的」 | 显示 林同学、138****0002 · 大学生、学生实名已通过/教师认证未认证、120 可用积分、12 未读消息、0 我的粉丝、切换身份/退出登录、已开通功能 6 项全 ✓、我的收藏（0）、选校清单、订单区域（`EVD-023-android-me.png`） |

## 3. 本轮 Android 代码改动

- `data/Api.kt`：`SlxSession.apiBase` 默认改为局域网地址 `http://172.16.30.94:8086`（本机局域网实测 `/app/agreements` 返回 200）；新增 `SlxSession.setApiBase(context, base)` 持久化到 SharedPreferences。
- `ui/LoginScreen.kt`：登录页新增「服务地址」输入框，发送验证码/登录前调用 `SlxSession.setApiBase`，真机/模拟器/换网络可现场修改。
- 重新离线构建：`gradle --offline assembleDebug` → `BUILD SUCCESSFUL`（APK 6.8M，`versionName=2.0.0`）。

## 4. 边界与说明

- 本次真机穿测覆盖 Android 端登录、首页、探索、院校详情、圈子、消息、我的核心页面渲染与真实接口连通；**未**在真机上逐项操作收藏/选校/点赞/发评论/切换身份等写交互（这些由 EVD-022 接口角色穿测 29/29 覆盖）。
- 手机无 Wi-Fi/移动网络，使用 `adb reverse` 连接后端；若改用 Wi-Fi 局域网，请在登录页把服务地址改为 `http://172.16.30.94:8086`。拔掉 USB 后 `adb reverse` 失效，App 需在有网络或重新连接 USB 后使用。
- 通过 `adb shell input text` 输入 URL 时 Android 键盘会把标点转为全角导致地址错误（测试工具输入问题，非 App 缺陷）；人工在输入框输入正常。
- iOS 模拟器 runtime 仍无、HarmonyOS 无 DevEco/hvigor/SDK 未编译；`MATRIX.csv` 仍 通过 3 / 未执行 191，不宣称整体验收通过或可上线。

## 5. 证据截图

- `EVD-023-android-login.png`：登录页（服务地址可编辑，默认局域网地址）
- `EVD-023-android-home.png`：学生首页
- `EVD-023-android-detail.png`：墨尔本大学详情
- `EVD-023-android-me.png`：我的页
