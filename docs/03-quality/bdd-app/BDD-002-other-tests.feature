# doc_id: BDD-002
# spec_version: 2.0.0
# status: 已冻结
# language: zh-CN
# 三端验收覆盖（2.0.0）：iOS（Swift + UIKit）/ Android（Kotlin + Jetpack Compose）/ HarmonyOS（ArkTS + ArkUI Stage）原生实现；本场景业务断言三端一致，设备/系统版本前置、自动化框架与证据要求见 TC-003/TC-004；当前未执行。
Feature: App 其他测试 验收场景

  # BDD-APP-039 | SC-128 ↔ TC-142
  @sc-128 @req-app-039 @p1 @core
  Scenario: 其他测试列表与答题流程
    Given 用户已登录并具备访问「其他测试列表与答题流程」的适用身份与前置数据
    When 用户进入「其他测试列表与答题流程」对应功能并执行该需求规定的操作
    Then 提供学历提升评估/移民评估两套测试，复用同一答题与结果模板；答题页有标题、进度、题目/选项、上一题/下一题。

  # BDD-APP-040 | SC-129 ↔ TC-143
  @sc-129 @req-app-040 @p1 @core
  Scenario: 其他测试结果与配置开放门槛
    Given 用户已登录并具备访问「其他测试结果与配置开放门槛」的适用身份与前置数据
    When 用户进入「其他测试结果与配置开放门槛」对应功能并执行该需求规定的操作
    Then 结果页展示得分、测试结果、其他建议、其他测评；题库、计分、结果文案由后台配置；题目/分级由业务方提供，配置上线前模块不开放。
