@ugc @p0
Feature: 社区内容审核、举报与申诉

  @BDD-ADM-015 @ADM-M05-01 @p0
  Scenario: 帖子命中拦截词自动下架
    Given 敏感词库中存在拦截词
    When 用户发布包含该词的帖子
    Then 帖子状态变为 taken_down
    And 作者收到通知
    And App 显示 "内容已下架"

  @BDD-ADM-016 @ADM-M05-01 @p0
  Scenario: 疑似帖子人工下架
    Given 一条帖子命中送审词并进入疑似队列
    When 审核员选择下架并填写原因
    Then 帖子状态变为 taken_down
    And 作者收到通知
    And 写入审核日志

  @BDD-ADM-017 @ADM-M05-04 @p0
  Scenario: 举报成立联动下架
    Given 用户举报了一条帖子
    And 审核员核实举报成立
    When 审核员选择成立并下架
    Then 举报单状态为 valid
    And 帖子状态为 taken_down
    And 可以同时对该用户选择处罚

  @BDD-ADM-018 @ADM-M05-05 @p0
  Scenario: 申诉复核恢复
    Given 一条帖子已下架
    And 作者在 7 天内提交了申诉
    When 复核通过该申诉
    Then 申诉单状态为 approved
    And 帖子状态变为 restored
    And App 重新可见该帖子
