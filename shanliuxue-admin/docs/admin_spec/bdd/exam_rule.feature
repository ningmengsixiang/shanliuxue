@exam @p0
Feature: 录取率测试规则发布

  @BDD-ADM-020 @ADM-M06-03 @p0
  Scenario: 回归未通过禁止发布
    Given 规则草稿的回归用例有 1 条失败
    When 运营点击发布
    Then 返回 40901
    And 页面列出失败样例
    And 规则版本状态不改为 published

  @BDD-ADM-021 @ADM-M06-02 @p0
  Scenario: 发布后新测试使用新版本
    Given 新的规则版本已发布
    When 学生提交一次录取率测试
    Then 新记录的 rule_version_id 为新版本
    And 档位按新规则计算
    And 旧记录仍保留原版本结果

  @BDD-ADM-050 @ADM-M06-06 @p1
  Scenario: AI 日成本告警不自动停服
    Given 当日 AI 累计成本达到告警阈值
    When 成本统计任务执行
    Then 向运营负责人与系统管理员发送告警
    And AI 小闪开关保持开启
    And 运营负责人可以手动关闭 AI 总开关
