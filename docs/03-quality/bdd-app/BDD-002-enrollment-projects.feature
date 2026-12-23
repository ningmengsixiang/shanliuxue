# doc_id: BDD-002
# spec_version: 2.0.0
# status: 已冻结
# language: zh-CN
# 三端验收覆盖（2.0.0）：iOS（Swift + UIKit）/ Android（Kotlin + Jetpack Compose）/ HarmonyOS（ArkTS + ArkUI Stage）原生实现；本场景业务断言三端一致，设备/系统版本前置、自动化框架与证据要求见 TC-003/TC-004；当前未执行。
Feature: App 招生项目 验收场景

  # BDD-APP-022 | SC-111 ↔ TC-125
  @sc-111 @req-app-022 @p0 @core
  Scenario: 招生项目列表与筛选
    Given 用户已登录并具备访问「招生项目列表与筛选」的适用身份与前置数据
    When 用户进入「招生项目列表与筛选」对应功能并执行该需求规定的操作
    Then 列表含搜索、两个入口卡、筛选（阶段/国家/院校排名）；项目卡片显示项目名、院校中英文名、标签、学制、学费。

  # BDD-APP-023 | SC-112 ↔ TC-126
  @sc-112 @req-app-023 @p0 @core
  Scenario: 招生项目详情与机构客服二维码
    Given 用户已登录并具备访问「招生项目详情与机构客服二维码」的适用身份与前置数据
    When 用户进入「招生项目详情与机构客服二维码」对应功能并执行该需求规定的操作
    Then 详情显示项目名+院校名、专业标签、录取率、申请截止时间、申请学期、专业简介、留学费用；底部“添加客服 获取留学计划”弹出按机构分配的客服二维码，支持返回/下载二维码；下载需相册权限。
