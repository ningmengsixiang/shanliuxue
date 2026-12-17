# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
# legacy-source: admin_spec/bdd/system_audit_export.feature
Feature: 导出审批与操作日志

  # legacy: BDD-ADM-043 | SC-043 ↔ TC-043
  @sc-043 @req-adm-078 @p0 @core
  Scenario: 敏感导出需审批与水印
    Given 数据分析角色发起含手机号的订单清单导出
    When 提交导出申请
    Then 导出任务进入待审批
    When 审批通过后下载文件
    Then 文件带水印
    And 下载链接 24 小时过期
    And 下载行为写入日志

  # legacy: BDD-ADM-044 | SC-044 ↔ TC-044
  @sc-044 @req-adm-077 @p0 @core
  Scenario: 操作日志完整记录
    Given 运营通过了一个教师入驻审核
    When 查看操作日志
    Then 记录包含操作人、对象、前后状态、IP 与请求 ID
    And 日志没有删除接口

  # legacy: BDD-ADM-049 | SC-049 ↔ TC-049
  @sc-049 @req-adm-078 @p1
  Scenario: 导出审批人不可自批
    Given 运营负责人本人发起含手机号的导出申请
    When 提交导出申请
    Then 该申请不能由本人审批
    And 转由超级管理员审批
    When 超级管理员审批通过
    Then 导出任务生成并可下载带水印文件
