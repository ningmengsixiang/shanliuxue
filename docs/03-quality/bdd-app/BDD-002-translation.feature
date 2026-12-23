# doc_id: BDD-002
# spec_version: 2.0.0
# status: 已冻结
# language: zh-CN
# 三端验收覆盖（2.0.0）：iOS（Swift + UIKit）/ Android（Kotlin + Jetpack Compose）/ HarmonyOS（ArkTS + ArkUI Stage）原生实现；本场景业务断言三端一致，设备/系统版本前置、自动化框架与证据要求见 TC-003/TC-004；当前未执行。
Feature: App 翻译 验收场景

  # BDD-APP-047 | SC-136 ↔ TC-150
  @sc-136 @req-app-047 @p1 @core
  Scenario: 翻译首页与语言对
    Given 用户已登录并具备访问「翻译首页与语言对」的适用身份与前置数据
    When 用户进入「翻译首页与语言对」对应功能并执行该需求规定的操作
    Then 翻译首页展示场景标签、输入框、拍照翻译/对话翻译入口、语言对（首期保证中英互译，可交换）、历史翻译与时间筛选。

  # BDD-APP-048 | SC-137 ↔ TC-151
  @sc-137 @req-app-048 @p1 @core
  Scenario: 翻译结果与第三方 OCR/翻译
    Given 用户已登录并具备访问「翻译结果与第三方 OCR/翻译」的适用身份与前置数据
    When 用户进入「翻译结果与第三方 OCR/翻译」对应功能并执行该需求规定的操作
    Then 结果页展示原文与译文，支持复制、朗读与输入翻译；接入第三方 OCR 与翻译 API，语种以供应商支持为准；对话翻译使用语音识别与播报。

  # BDD-APP-049 | SC-138 ↔ TC-152
  @sc-138 @req-app-049 @p1 @core
  Scenario: 翻译历史 30 天与删除
    Given 用户已登录并具备访问「翻译历史 30 天与删除」的适用身份与前置数据
    When 用户进入「翻译历史 30 天与删除」对应功能并执行该需求规定的操作
    Then 翻译历史保存在服务端并按用户保留 30 天；支持单条删除与清空。
