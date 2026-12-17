# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
# legacy-source: admin_spec/bdd/remittance.feature
Feature: 汇款凭证审核

  # legacy: BDD-ADM-035 | SC-035 ↔ TC-035
  @sc-035 @req-adm-057 @p0 @core
  Scenario: 汇款审核通过回写 App
    Given 用户提交了一笔 2000 元的汇款凭证，状态为待确认
    When 财务点击通过
    Then 汇款单状态变为 confirmed
    And App 记录显示汇款成功
    And 用户收到站内信

  # legacy: BDD-ADM-036 | SC-036 ↔ TC-036
  @sc-036 @req-adm-057 @p0 @core
  Scenario: 五万元以上汇款双人复核
    Given 用户提交了一笔 60000 元的汇款凭证
    When 财务 A 初审通过
    Then 汇款单状态变为 pending_recheck
    When 财务 A 尝试复核
    Then 系统拒绝并提示初审人与复核人不得相同
    When 财务 B 复核通过
    Then 汇款单状态变为 confirmed

  # legacy: BDD-ADM-037 | SC-037 ↔ TC-037
  @sc-037 @req-adm-057 @p0 @core
  Scenario: 汇款驳回原因同步
    Given 汇款凭证金额与填写金额不一致
    When 财务驳回并填写原因
    Then 汇款单状态变为 rejected
    And App 记录展示驳回原因
    And 用户可以重新提交生成新记录

  # legacy: BDD-ADM-047 | SC-047 ↔ TC-047
  @sc-047 @req-adm-056 @p0 @core
  Scenario: 未配置收款账户时 App 不展示汇款入口
    Given 后台没有启用状态的默认收款账户
    When App 打开汇款页或请求汇款配置
    Then 汇款入口不展示
    And 接口返回 40401
    When 财务录入并启用一个确认后的收款账户
    Then App 汇款入口可见

  # legacy: BDD-ADM-051 | SC-051 ↔ TC-051
  @sc-051 @req-adm-057 @p1
  Scenario: 汇款审核 SLA 超时
    Given 一笔汇款单提交满 1 个工作日仍未审核
    When 运营打开汇款列表
    Then 该记录标红并进入待办

  # legacy: BDD-ADM-076 | SC-076 ↔ TC-076
  @sc-076 @req-adm-058 @p1 @core
  Scenario: 汇款统计与导出审批
    Given 当日存在提交、通过、驳回与审核中的汇款记录
    When 运营打开汇款统计
    Then 显示提交笔数与金额、通过笔数与金额、驳回率与平均审核时长
    And 导出需审批、带水印且下载链接 24 小时有效

