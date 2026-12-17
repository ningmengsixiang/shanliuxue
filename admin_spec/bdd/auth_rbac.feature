@auth @p0
Feature: 登录、权限与账号停用

  @BDD-ADM-001 @ADM-M15-02 @p0
  Scenario: 无权限访问被拒绝
    Given 内容运营账号已登录管理端
    When 该账号调用教师入驻审核接口
    Then 返回 40301
    And 页面提示无权限

  @BDD-ADM-002 @ADM-M02-01 @p0
  Scenario: 手机号默认脱敏
    Given 客服账号已登录管理端
    When 打开用户列表
    Then 手机号显示为掩码
    And 未携带二次验证令牌请求完整手机号时返回 40103

  @BDD-ADM-046 @ADM-M15-01 @p0
  Scenario: 停用账号后令牌立即失效
    Given 系统管理员已停用某后台账号
    When 该账号使用原令牌调用任意接口
    Then 返回 40101
    And 该账号的 session_version 已加一
