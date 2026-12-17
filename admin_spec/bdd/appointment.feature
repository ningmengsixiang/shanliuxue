@crm @p0
Feature: 预约管理与改派

  @BDD-ADM-025 @ADM-M07-03 @p0
  Scenario: 预约超时标色与催办
    Given 一条预约提交 25 小时仍为待处理
    When 运营打开预约列表
    Then 该记录标黄
    When 运营点击催办
    Then 老师收到站内信与推送
    And 超过 48 小时后该记录标红并进入待办

  @BDD-ADM-026 @ADM-M07-02 @p0
  Scenario: 预约改派
    Given 一条待处理预约当前老师为 A
    When 运营改派给老师 B 并填写原因
    Then 预约状态仍为 pending
    And teacher_id 变为 B
    And reassign_count 加一
    And 老师 A 与老师 B 均收到通知
