# 闪留学 App 三端原生工程（shanliuxue-app）

按 `docs/02-design/SDD-002-app.md` 2.0.0 建立的三端原生工程，接口统一消费 `docs/02-design/API-002-app.yaml` 的 `/app/**` 契约（与 H5 共用同一后端）。

## 目录

| 目录 | 端 | 技术栈 | 说明 |
|---|---|---|---|
| `ios/ShanliuxueApp/` | iOS | Swift + UIKit（纯代码布局） | 10 个 Swift 源文件 + `Info.plist` + 手写 `ShanliuxueApp.xcodeproj`；默认 API `http://127.0.0.1:8086` |
| `android/` | Android | Kotlin + Jetpack Compose（单 Activity + 路由栈） | **已按 H5 现状与 `闪留学 设计搞/` 重做**：登录入口页/一键登录底部弹层/手机号登录/身份 6 卡、学生 5 Tab（首页/AI小闪/圈子/翻译/我的）、老师 4 Tab（圈子/AI小闪/我的学生/我的）、院校库与院校详情（沉浸式封面/排名/5 Tab）、帖子详情/评论/点赞/收藏、消息、我的全部子页、14 类二级页；默认 API `http://172.16.30.94:8086`（登录页可编辑并持久化；模拟器可填 `http://10.0.2.2:8086`；真机无网络时可用 `adb reverse tcp:8086 tcp:8086` + `http://127.0.0.1:8086`） |
| `harmonyos/` | HarmonyOS | ArkTS + ArkUI Stage 模型 | Stage 工程 + `core/` + `view/` + `pages/Index.ets`，含登录/五 Tab/院校详情/帖子详情/身份切换/退出；默认 API `http://10.0.2.2:8086` |
| `tests/roleplay_e2e.py` | 共享 | Python 3（urllib） | 学生/老师角色真实 `/app/**` 接口穿测脚本（29 项断言） |

三端样式均按 `docs/02-design/UI-001.md` 2.0.0 token：品牌黄 `#FFF202`、浅黄 `#FFFDD6`、墨黑 `#000000`、深色表面 `#1A1A1A`、页面灰 `#F7F7F7`、边框 `#E8E8E8`、文字主/次/弱 `#1A1A1A/#666666/#999999`、橙 `#FF682C`、绿 `#1FC742`、红 `#FF3B30`，圆角 14/16/20；无 WebView 冒充原生；登录页勾选协议后才发起登录。

> **2026-12-29 首页与圈子整改（EVD-025）**：Android 首页小闪气泡改为与 H5 一致的 10.5s 打字机+光标+左侧三角尾巴（与 GIF 同步循环）；院校库/学分转化双卡换透明高清图标并去掉白色 tint；H5/Android/iOS/HarmonyOS 四端小闪形象统一为小兔；Android 圈子「商城/关注/发现/济宁」四流全部改为真实接口（`/app/mall/home`、`tab=follow|discover|city`），新增全屏发布动态页（图片直传、分类、真实话题、济宁地点、草稿箱、`Idempotency-Key` 提交）、详情页关注作者/评论/点赞/收藏、商品加入购物车；种子补齐 2 位作者、6 条帖子（4 条济宁同城）与关注关系。已在 Pixel 4 真机逐页验收（9 张截图），真机复验又修复：Tab 切换滚动错位、封面一致性（8 张封面经文件接口上传并绑定种子帖 `images_json`，PostCard/详情用 `SlxCoverImage` 加载 `coverUrl`）、发布页提升为 MainActivity 全屏路由、发现流按最新发布排序。详见 `docs/99-assets/evidence/EVD-025-首页小闪动态图标与圈子联动整改.md`。

> **2026-12-29 补修**：Android 首页小兔 GIF 原用 `ImageView.setImageResource` 只呈静帧；已改为 `ImageDecoder` + `AnimatedImageDrawable`（`REPEAT_INFINITE` + `start()`）真机循环播放，复验见 EVD-025 §4.3 / `EVD-025-10/11` 截图。

> **2026-12-30 首页比例整改（EVD-026）**：Android 首页 hero 174dp/白卡 -20dp、小兔 GIF 182×104dp（left -17 / top 50）完整露出洞口，气泡 124/8/56/80，双卡底图 y=2dp，5 宫格按钮 weight 自适应（38dp 图标/11sp 居中），排名牌 48dp/USN；H5 同步并修深卡按钮对齐、排名牌裁字、案例徽标“—”。

## 已实现功能（三端对齐；Android 已按 H5/设计稿重做）

1. 登录：登录入口页（H5 对齐插画+服务设置）、一键登录底部弹层、手机号验证码 `POST /app/auth/sms-codes` + `POST /app/auth/sms-login`（协议版本勾选）、身份 6 卡选择（`PUT /app/me/identity`），令牌持久化。
2. 首页：兔耳小闪 GIF + Hello 气泡 + 搜索、院校库/学分转化双卡、5 宫格、CPA banner、热门排名、讲座；教育从业者进入 4 Tab（圈子/AI小闪/我的学生/我的）。
3. 院校：院校库（搜索/chips/三筛选/排序/联盟卡/黄圆校徽列表）、院校详情（竖版高清封面、四宫格、世界/区域排名、视频照片、本科/研究生/艺术生/院系/讨论 Tab、底栏对比/录取率/收藏/名师咨询）。
4. 圈子：双列瀑布流（6 封面唯一）、真实帖+设计稿帖、帖子详情（正文/评论/点赞/收藏）、发布弹窗；点赞/收藏走 `PUT /app/community/posts/{id}/reaction`。
5. AI小闪：机器人卡、输入胶囊、快捷问题/猜你想问/推荐学校、发送对话与剩余字数；翻译页：中英切换、示例句、真实翻译结果与历史。
6. 我的：渐变头/头像/4 统计/4 彩色入口/积分签到/积分条/我的服务；我的收藏、我的选校、我的订单（中文状态）、实名认证、个人主页、消息通知（全部已读/单条已读）、切换身份、退出登录。
7. 二级页（14 类）：录取率测试、排名大全、专业库、全球案例、招生项目、学分转化、我的服务、其他测试、留学商城、优惠券、咨询记录、留学汇款、名师咨询、科研讲座。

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

## 当前验证状态（2026-12-29，EVD-024）

- iOS：`xcodebuild` → `** BUILD SUCCEEDED **`；本机无可用模拟器 runtime，**未跑 UI**。
- Android：离线 `assembleDebug` → `BUILD SUCCESSFUL`，产出 `app-debug.apk`（15M，含 68 个 H5 导入素材）；**Pixel 4 真机按 H5/设计稿重做后逐页验收通过（EVD-024，24 组截图）**：登录入口→一键登录弹层→手机号登录(13800000002)→身份选择→学生 5 Tab→AI 对话→圈子/帖子详情/评论/点赞/收藏→翻译→我的及全部子页→院校库/院校详情/5 Tab→14 类二级页→切换老师 13900000001 验证 4 Tab/我的学生/我的。本轮修复：帖子正文取 `body`、评论计数同步、订单状态中文映射；已复验消息全部已读与社区收藏接口。
- Android 已知限制：名师「立即咨询」当前为演示提示（未实现 H5 的名师详情与真实预约表单）；token 过期不会自动续期（401 回登录页）；社区发帖弹窗已打开但未实际提交；院校详情艺术生/讨论 Tab 未逐一点击。
- HarmonyOS：工程文件/资源/14 个 `.ets`（2189 行）静态校验通过；**本机无 DevEco/hvigor/SDK，未编译、未跑 UI**。
- 角色穿测：`roleplay_e2e.py` **29/29 PASS**（学生 23 + 老师 5 + H5 入口 1）；管理端浏览器 E2E 30 Tab 全部有数据、FAILS=0。
- `docs/03-quality/MATRIX.csv` 未改判（通过 3 / 未执行 191）；三端运行态 UI 验收、第三方真实适配器、生产发布配置仍待补齐，**当前不宣称整体验收通过或可上线**。

## 真机/模拟器补充说明

- iOS：需在 Xcode 中安装 iOS Simulator runtime 后运行 `ShanliuxueApp` scheme；或连接真机，把 `Core.swift` 的 `defaultBaseURL` 改为局域网后端地址。
- Android：Pixel 4 真机已通过 USB 调试安装并完成重做后验收（EVD-024，设备序列号 99071FFAZ005A9）；登录页「服务地址」默认 `http://172.16.30.94:8086`，真机需与电脑同 Wi-Fi；无网络手机可 `adb reverse tcp:8086 tcp:8086` 后把服务地址改为 `http://127.0.0.1:8086`。
- HarmonyOS：在 DevEco Studio 中打开 `shanliuxue-app/harmonyos/`，配置 SDK 后同步/编译；真机或模拟器需在 `Session.ets` 调整 API 地址。
