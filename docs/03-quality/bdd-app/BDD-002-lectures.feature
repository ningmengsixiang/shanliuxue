# doc_id: BDD-002
# spec_version: 2.0.0
# status: 已冻结
# language: zh-CN
# 三端验收覆盖（2.0.0）：iOS（Swift + UIKit）/ Android（Kotlin + Jetpack Compose）/ HarmonyOS（ArkTS + ArkUI Stage）原生实现；本场景业务断言三端一致，设备/系统版本前置、自动化框架与证据要求见 TC-003/TC-004；当前未执行。
Feature: App 科研讲座 验收场景

  # BDD-APP-032 | SC-121 ↔ TC-135
  @sc-121 @req-app-032 @p1 @core
  Scenario: 科研讲座列表与详情
    Given 用户已登录并具备访问「科研讲座列表与详情」的适用身份与前置数据
    When 用户进入「科研讲座列表与详情」对应功能并执行该需求规定的操作
    Then 讲座列表双列显示封面、时长、播放量、标题；详情显示标题、播放量、发布日期、简介、相关院校、相关老师与其他推荐。

  # BDD-APP-033 | SC-122 ↔ TC-136
  @sc-122 @req-app-033 @p1 @core
  Scenario: 讲座播放（第三方录播）
    Given 用户已登录并具备访问「讲座播放（第三方录播）」的适用身份与前置数据
    When 用户进入「讲座播放（第三方录播）」对应功能并执行该需求规定的操作
    Then 播放页复用第三方播放器，支持按用户与讲座记忆进度、倍速、全屏；首期只做录播，不做直播。
