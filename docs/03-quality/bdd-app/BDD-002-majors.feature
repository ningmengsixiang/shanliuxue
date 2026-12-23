# doc_id: BDD-002
# spec_version: 2.0.0
# status: 已冻结
# language: zh-CN
# 三端验收覆盖（2.0.0）：iOS（Swift + UIKit）/ Android（Kotlin + Jetpack Compose）/ HarmonyOS（ArkTS + ArkUI Stage）原生实现；本场景业务断言三端一致，设备/系统版本前置、自动化框架与证据要求见 TC-003/TC-004；当前未执行。
Feature: App 专业库 验收场景

  # BDD-APP-018 | SC-107 ↔ TC-121
  @sc-107 @req-app-018 @p0 @core
  Scenario: 专业列表、分类与搜索
    Given 用户已登录并具备访问「专业列表、分类与搜索」的适用身份与前置数据
    When 用户进入「专业列表、分类与搜索」对应功能并执行该需求规定的操作
    Then 专业库列表含搜索、学历提升评估/移民评估入口卡、学科分类与专业列表（专业名+英文名）；点击进入详情。

  # BDD-APP-019 | SC-108 ↔ TC-122
  @sc-108 @req-app-019 @p0 @core
  Scenario: 专业详情与岗位薪资来源
    Given 用户已登录并具备访问「专业详情与岗位薪资来源」的适用身份与前置数据
    When 用户进入「专业详情与岗位薪资来源」对应功能并执行该需求规定的操作
    Then 详情展示专业中英文名、门类、学科；Tab 为专业简介/院校项目/相关圈子/成功案例；专业简介含定义、分支、经典课程、就业形势、岗位与薪资（美元、年份、来源），来源须为已授权数据源。
