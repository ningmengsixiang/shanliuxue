# doc_id: BDD-002
# spec_version: 2.0.0
# status: 已冻结
# language: zh-CN
# 三端验收覆盖（2.0.0）：iOS（Swift + UIKit）/ Android（Kotlin + Jetpack Compose）/ HarmonyOS（ArkTS + ArkUI Stage）原生实现；本场景业务断言三端一致，设备/系统版本前置、自动化框架与证据要求见 TC-003/TC-004；当前未执行。
Feature: App 排名大全 验收场景

  # BDD-APP-016 | SC-105 ↔ TC-119
  @sc-105 @req-app-016 @p1 @core
  Scenario: 排名榜单列表与筛选
    Given 用户已登录并具备访问「排名榜单列表与筛选」的适用身份与前置数据
    When 用户进入「排名榜单列表与筛选」对应功能并执行该需求规定的操作
    Then 排名大全支持搜索与筛选（大学/综合排名/世界），展示榜单卡片（发布机构、年份、榜单名称）；点击榜单进入排名列表。

  # BDD-APP-017 | SC-106 ↔ TC-120
  @sc-106 @req-app-017 @p1 @core
  Scenario: 排名列表与排行简介
    Given 用户已登录并具备访问「排名列表与排行简介」的适用身份与前置数据
    When 用户进入「排名列表与排行简介」对应功能并执行该需求规定的操作
    Then 排名列表展示榜单名、机构、介绍入口、院校总数与名次列表，Top1-3 特殊样式；排行简介展示机构 Logo、中英文名与说明；榜单缺失值显示“—”，同院校不同榜单名次分别存储。
