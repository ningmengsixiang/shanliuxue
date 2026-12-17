# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
# legacy-source: admin_spec/bdd/appointment.feature
Feature: 预约管理与改派

  # legacy: BDD-ADM-025 | SC-025 ↔ TC-025
  @sc-025 @req-adm-041 @p0 @core
  Scenario: 预约超时标色与催办
    Given 一条预约提交 25 小时仍为待处理
    When 运营打开预约列表
    Then 该记录标黄
    When 运营点击催办
    Then 老师收到站内信与推送
    And 超过 48 小时后该记录标红并进入待办

  # legacy: BDD-ADM-026 | SC-026 ↔ TC-026
  @sc-026 @req-adm-040 @p0 @core
  Scenario: 预约改派
    Given 一条待处理预约当前老师为 A
    When 运营改派给老师 B 并填写原因
    Then 预约状态仍为 pending
    And teacher_id 变为 B
    And reassign_count 加一
    And 老师 A 与老师 B 均收到通知
  # legacy: BDD-ADM-027 | SC-027 ↔ TC-027
  @sc-027 @req-adm-042 @p1 @core
  Scenario: 留资线索状态流转
    Given 一条留资线索为待处理
    When 客服添加跟进并改为已联系，再改为已转化
    Then 每一步都有跟进记录与状态变更时间

  # legacy: BDD-ADM-069 | SC-069 ↔ TC-069
  @sc-069 @req-adm-039 @p0 @core
  Scenario: 预约列表与详情字段完整
    Given 存在一条由录取率测试报告发起的预约
    When 运营打开预约列表与详情
    Then 列表显示预约号、脱敏学生、老师、期望咨询时间、来源、提交时间、首次响应时间、状态与是否超时
    And 详情显示预约表单全部字段、状态历史与老师资料

