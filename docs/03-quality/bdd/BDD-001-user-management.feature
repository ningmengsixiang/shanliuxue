# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
Feature: 用户管理与账号状态

  # legacy: BDD-ADM-054 | SC-054 ↔ TC-054
  @sc-054 @req-adm-004 @p0 @core
  Scenario: 用户详情 360 只读汇总
    Given 某用户存在认证、预约、订单、积分流水、汇款与操作记录
    When 客服打开该用户详情 360
    Then 只读展示基本资料、身份切换记录、认证记录、预约记录、订单记录、积分流水、汇款记录、收藏与选校数量、关注与粉丝数、最近登录设备与后台操作记录
    And 页面不提供直接修改积分的入口

  # legacy: BDD-ADM-055 | SC-055 ↔ TC-055
  @sc-055 @req-adm-005 @p0 @core
  Scenario: 禁言与封禁须填写理由并留日志
    Given 客服拥有 user:status 权限，且某用户状态正常
    When 客服选择禁言 7 天并填写理由后提交
    Then 用户状态变为 muted，禁言到期时间自动计算
    And 写入用户状态变更日志与操作日志
    And 该用户不可发布、评论或回复，但仍可浏览

  # legacy: BDD-ADM-056 | SC-056 ↔ TC-056
  @sc-056 @req-adm-006 @p1 @core
  Scenario: 账号注销冷静期内登录自动撤销
    Given 某用户已提交注销且仍处于 7 天冷静期
    When 用户在该期限内登录
    Then 注销申请自动撤销，账号恢复正常
    And 后台注销列表不再显示该用户为待注销

