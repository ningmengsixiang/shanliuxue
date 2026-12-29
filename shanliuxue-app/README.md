# 闪留学 App 三端原生工程（shanliuxue-app）

按 `docs/02-design/SDD-002-app.md` 2.0.0 建立的三端原生工程，接口统一消费 `docs/02-design/API-002-app.yaml` 的 `/app/**` 契约（与 H5 共用同一后端）。

## 目录

| 目录 | 端 | 技术栈 | 说明 |
|---|---|---|---|
| `ios/ShanliuxueApp/` | iOS | Swift + UIKit（纯代码布局） | 10 个 Swift 源文件 + `Info.plist` + 手写 `ShanliuxueApp.xcodeproj`；默认 API `http://127.0.0.1:8086` |
| `android/` | Android | Kotlin + Jetpack Compose（单 Activity） | 登录、五 Tab、院校详情/收藏/选校、帖子详情/评论/点赞、消息、我的/身份切换；默认 API `http://172.16.30.94:8086`（登录页可编辑并持久化；模拟器可填 `http://10.0.2.2:8086`；真机无网络时可用 `adb reverse tcp:8086 tcp:8086` + `http://127.0.0.1:8086`） |
| `harmonyos/` | HarmonyOS | ArkTS + ArkUI Stage 模型 | Stage 工程 + `core/` + `view/` + `pages/Index.ets`，含登录/五 Tab/院校详情/帖子详情/身份切换/退出；默认 API `http://10.0.2.2:8086` |
| `tests/roleplay_e2e.py` | 共享 | Python 3（urllib） | 学生/老师角色真实 `/app/**` 接口穿测脚本（29 项断言） |

三端样式均按 `docs/02-design/UI-001.md` 2.0.0 token：品牌黄 `#FFF202`、浅黄 `#FFFDD6`、墨黑 `#000000`、深色表面 `#1A1A1A`、页面灰 `#F7F7F7`、边框 `#E8E8E8`、文字主/次/弱 `#1A1A1A/#666666/#999999`、橙 `#FF682C`、绿 `#1FC742`、红 `#FF3B30`，圆角 14/16/20；无 WebView 冒充原生；登录页勾选协议后才发起登录。

## 已实现功能（三端对齐）

1. 登录：短信验证码 `POST /app/auth/sms-codes` + `POST /app/auth/sms-login`（协议版本勾选），令牌持久化。
2. 首页：学生首页 9 区块；教育从业者显示老师工作台（`GET /app/teacher/overview` + `GET /app/teacher/students`）。
3. 探索：院校/专业/名师分段 + 搜索；院校详情（简介/历史/地理/考试环境/本硕招生要求/费用）；收藏/取消收藏、加入选校清单。
4. 圈子：帖子列表、点赞/取消点赞、帖子详情、评论列表。
5. 消息：列表、单条标记已读、全部已读。
6. 我的：资料/认证状态/积分/未读/功能开关、我的收藏、选校清单、订单、切换身份、退出登录。

## 构建与验证命令

```bash
# iOS（macOS + Xcode；模拟器构建）
xcodebuild -project shanliuxue-app/ios/ShanliuxueApp.xcodeproj -scheme ShanliuxueApp \
  -sdk iphonesimulator -configuration Debug -derivedDataPath /tmp/slx-ios-derived \
  CODE_SIGNING_ALLOWED=NO build

# Android（离线构建；JAVA_HOME 与本地 Gradle 8.7 按本机实际路径）
cd shanliuxue-app/android
JAVA_HOME=/Users/wanzichanpinjingli/Library/Java/JavaVirtualMachines/jbr-21.0.11/Contents/Home \
  ~/.gradle/wrapper/dists/gradle-8.7-bin/*/gradle-8.7/bin/gradle --offline assembleDebug --console=plain

# HarmonyOS（需 DevEco Studio / hvigor / HarmonyOS SDK；本机当前未安装，仅做静态结构校验）

# 角色穿测（需后端 8086 运行且已导入演示种子）
python3 shanliuxue-app/tests/roleplay_e2e.py http://127.0.0.1:8086
```

## 当前验证状态（2026-12-29，EVD-022）

- iOS：`xcodebuild` → `** BUILD SUCCEEDED **`；本机无可用模拟器 runtime，**未跑 UI**。
- Android：`gradle --offline assembleDebug` → `BUILD SUCCESSFUL`，产出 `app-debug.apk`（6.8M）；**Pixel 4 真机已安装启动并完成学生核心页面 UI 穿测（EVD-023）**；真机写交互未逐项点击（EVD-022 接口层覆盖）。
- HarmonyOS：工程文件/资源/14 个 `.ets`（2189 行）静态校验通过；**本机无 DevEco/hvigor/SDK，未编译、未跑 UI**。
- 角色穿测：`roleplay_e2e.py` **29/29 PASS**（学生 23 + 老师 5 + H5 入口 1）；管理端浏览器 E2E 30 Tab 全部有数据、FAILS=0。
- `docs/03-quality/MATRIX.csv` 未改判（通过 3 / 未执行 191）；三端运行态 UI 验收、第三方真实适配器、生产发布配置仍待补齐，**当前不宣称整体验收通过或可上线**。

## 真机/模拟器补充说明

- iOS：需在 Xcode 中安装 iOS Simulator runtime 后运行 `ShanliuxueApp` scheme；或连接真机，把 `Core.swift` 的 `defaultBaseURL` 改为局域网后端地址。
- Android：Pixel 4 真机已通过 USB 调试安装（EVD-023）；登录页「服务地址」默认 `http://172.16.30.94:8086`，真机需与电脑同 Wi-Fi；无网络手机可 `adb reverse tcp:8086 tcp:8086` 后把服务地址改为 `http://127.0.0.1:8086`。
- HarmonyOS：在 DevEco Studio 中打开 `shanliuxue-app/harmonyos/`，配置 SDK 后同步/编译；真机或模拟器需在 `Session.ets` 调整 API 地址。
