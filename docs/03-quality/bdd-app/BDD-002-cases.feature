# doc_id: BDD-002
# spec_version: 2.0.0
# status: 已冻结
# language: zh-CN
# 三端验收覆盖（2.0.0）：iOS（Swift + UIKit）/ Android（Kotlin + Jetpack Compose）/ HarmonyOS（ArkTS + ArkUI Stage）原生实现；本场景业务断言三端一致，设备/系统版本前置、自动化框架与证据要求见 TC-003/TC-004；当前未执行。
Feature: App 全球案例 验收场景

  # BDD-APP-020 | SC-109 ↔ TC-123
  @sc-109 @req-app-020 @p0 @core
  Scenario: 全球案例列表与筛选
    Given 用户已登录并具备访问「全球案例列表与筛选」的适用身份与前置数据
    When 用户进入「全球案例列表与筛选」对应功能并执行该需求规定的操作
    Then 列表含搜索、两个入口卡、筛选（申请阶段/申请国家/申请专业方向）与案例卡片（标题、点赞数、标签、GPA、雅思、录取院校与阶段）。

  # BDD-APP-021 | SC-110 ↔ TC-124
  @sc-110 @req-app-021 @p0 @core
  Scenario: 案例详情与互动
    Given 用户已登录并具备访问「案例详情与互动」的适用身份与前置数据
    When 用户进入「案例详情与互动」对应功能并执行该需求规定的操作
    Then 案例详情展示标题、点赞数、标签、发布人（+关注、认证老师标识）与 Tab：案例信息/案例故事/深度分析/相关案例；案例信息含申请意向与背景信息；学生端只读，可点赞/关注。
