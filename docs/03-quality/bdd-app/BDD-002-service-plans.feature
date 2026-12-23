# doc_id: BDD-002
# spec_version: 2.0.0
# status: 已冻结
# language: zh-CN
# 三端验收覆盖（2.0.0）：iOS（Swift + UIKit）/ Android（Kotlin + Jetpack Compose）/ HarmonyOS（ArkTS + ArkUI Stage）原生实现；本场景业务断言三端一致，设备/系统版本前置、自动化框架与证据要求见 TC-003/TC-004；当前未执行。
Feature: App 服务方案 验收场景

  # BDD-APP-031 | SC-120 ↔ TC-134
  @sc-120 @req-app-031 @p1 @core
  Scenario: 服务方案列表/详情与无内容隐藏
    Given 用户已登录并具备访问「服务方案列表/详情与无内容隐藏」的适用身份与前置数据
    When 用户进入「服务方案列表/详情与无内容隐藏」对应功能并执行该需求规定的操作
    Then 服务方案按国家与申请阶段展示服务包（名称、适用人群、包含服务、价格区间）并可预约咨询；业务方提供内容前首页金刚区与入口隐藏，不得上线空白页。
