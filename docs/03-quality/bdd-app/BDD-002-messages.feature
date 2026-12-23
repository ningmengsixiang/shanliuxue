# doc_id: BDD-002
# spec_version: 2.0.0
# status: 已冻结
# language: zh-CN
# 三端验收覆盖（2.0.0）：iOS（Swift + UIKit）/ Android（Kotlin + Jetpack Compose）/ HarmonyOS（ArkTS + ArkUI Stage）原生实现；本场景业务断言三端一致，设备/系统版本前置、自动化框架与证据要求见 TC-003/TC-004；当前未执行。
Feature: App 消息 验收场景

  # BDD-APP-056 | SC-145 ↔ TC-159
  @sc-145 @req-app-056 @p0 @core
  Scenario: 消息中心四类消息与未读状态
    Given 用户已登录并具备访问「消息中心四类消息与未读状态」的适用身份与前置数据
    When 用户进入「消息中心四类消息与未读状态」对应功能并执行该需求规定的操作
    Then 消息分系统通知、预约通知、订单与兑换通知、互动通知；客服走第三方在线客服，不进消息中心；消息列表按日期分组并展示未读红点；空态显示“暂无消息”。

  # BDD-APP-057 | SC-146 ↔ TC-160
  @sc-146 @req-app-057 @p0 @core
  Scenario: 推送策略与每日上限
    Given 用户已登录并具备访问「推送策略与每日上限」的适用身份与前置数据
    When 用户进入「推送策略与每日上限」对应功能并执行该需求规定的操作
    Then 预约与订单类实时推送，互动类合并推送；每日推送上限 3 条；未读红点与已读状态一致。
