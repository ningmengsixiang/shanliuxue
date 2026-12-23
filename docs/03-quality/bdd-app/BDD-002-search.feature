# doc_id: BDD-002
# spec_version: 2.0.0
# status: 已冻结
# language: zh-CN
# 三端验收覆盖（2.0.0）：iOS（Swift + UIKit）/ Android（Kotlin + Jetpack Compose）/ HarmonyOS（ArkTS + ArkUI Stage）原生实现；本场景业务断言三端一致，设备/系统版本前置、自动化框架与证据要求见 TC-003/TC-004；当前未执行。
Feature: App 综合搜索 验收场景

  # BDD-APP-041 | SC-130 ↔ TC-144
  @sc-130 @req-app-041 @p1 @core
  Scenario: 综合搜索页与搜索历史
    Given 用户已登录并具备访问「综合搜索页与搜索历史」的适用身份与前置数据
    When 用户进入「综合搜索页与搜索历史」对应功能并执行该需求规定的操作
    Then 综合搜索页含输入框、搜索历史、热门搜索；搜索历史支持单条删除与清空；热门搜索由运营配置。

  # BDD-APP-042 | SC-131 ↔ TC-145
  @sc-131 @req-app-042 @p1 @core
  Scenario: 综合搜索结果、防抖与空态
    Given 用户已登录并具备访问「综合搜索结果、防抖与空态」的适用身份与前置数据
    When 用户进入「综合搜索结果、防抖与空态」对应功能并执行该需求规定的操作
    Then 结果页聚合院校、相关名师、相关圈子；输入即搜防抖 300ms，不做联想与纠错；无结果展示“未找到相关内容”并推荐热门搜索。
