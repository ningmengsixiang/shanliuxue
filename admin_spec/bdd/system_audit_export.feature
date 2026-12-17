@system @p0
Feature: 导出审批与操作日志

  @BDD-ADM-043 @ADM-M15-05 @p0
  Scenario: 敏感导出需审批与水印
    Given 数据分析角色发起含手机号的订单清单导出
    When 提交导出申请
    Then 导出任务进入待审批
    When 审批通过后下载文件
    Then 文件带水印
    And 下载链接 24 小时过期
    And 下载行为写入日志

  @BDD-ADM-044 @ADM-M15-04 @p0
  Scenario: 操作日志完整记录
    Given 运营通过了一个教师入驻审核
    When 查看操作日志
    Then 记录包含操作人、对象、前后状态、IP 与请求 ID
    And 日志没有删除接口

  @BDD-ADM-049 @ADM-M15-05 @p1
  Scenario: 导出审批人不可自批
    Given 运营负责人本人发起含手机号的导出申请
    When 提交导出申请
    Then 该申请不能由本人审批
    And 转由超级管理员审批
    When 超级管理员审批通过
    Then 导出任务生成并可下载带水印文件
