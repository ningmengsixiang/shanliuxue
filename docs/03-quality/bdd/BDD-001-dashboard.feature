# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
Feature: 工作台待办与概览

  # legacy: BDD-ADM-052 | SC-052 ↔ TC-052
  @sc-052 @req-adm-001 @p0 @core
  Scenario: 待办汇总与列表筛选联动
    Given 认证审核员账号已登录，且存在 2 条待审核认证
    When 打开工作台并点击“待审核认证”待办卡片
    Then 卡片数量为 2 且等于待审核认证列表的待处理总数
    And 跳转到认证审核列表并自动应用“待处理”筛选

  # legacy: BDD-ADM-053 | SC-053 ↔ TC-053
  @sc-053 @req-adm-002 @p0 @core
  Scenario: 工作台概览与可关闭公告
    Given 超级管理员已发布一条公告，且今日有新增用户、预约、订单与待确认汇款
    When 运营人员打开工作台概览
    Then 展示今日新增用户、预约提交、订单数、待办总数与待确认汇款
    And 公告可见且可在 24 小时内关闭

