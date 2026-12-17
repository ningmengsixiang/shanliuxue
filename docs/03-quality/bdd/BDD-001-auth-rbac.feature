# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
# legacy-source: admin_spec/bdd/auth_rbac.feature
Feature: 登录、权限与账号停用

  # legacy: BDD-ADM-001 | SC-001 ↔ TC-001
  @sc-001 @req-adm-075 @p0 @core
  Scenario: 无权限访问被拒绝
    Given 内容运营账号已登录管理端
    When 该账号调用教师入驻审核接口
    Then 返回 40301
    And 页面提示无权限

  # legacy: BDD-ADM-002 | SC-002 ↔ TC-002
  @sc-002 @req-adm-003 @p0 @core
  Scenario: 手机号默认脱敏
    Given 客服账号已登录管理端
    When 打开用户列表
    Then 手机号显示为掩码
    And 未携带二次验证令牌请求完整手机号时返回 40103

  # legacy: BDD-ADM-046 | SC-046 ↔ TC-046
  @sc-046 @req-adm-074 @p0 @core
  Scenario: 停用账号后令牌立即失效
    Given 系统管理员已停用某后台账号
    When 该账号使用原令牌调用任意接口
    Then 返回 40101
    And 该账号的 session_version 已加一
  # legacy: BDD-ADM-045 | SC-045 ↔ TC-045
  @sc-045 @req-adm-075 @p1
  Scenario: 权限变更立即生效
    Given 修改内容运营角色，去掉内容发布终审
    When 内容运营账号点击发布
    Then 返回 40301
    And 权限缓存已失效

  # legacy: BDD-ADM-087 | SC-087 ↔ TC-087
  @sc-087 @req-adm-076 @p0 @core
  Scenario: 数据字典维护与停用
    Given 管理员新增字典类型与字典项并设置排序
    When 将某字典项停用
    Then 前端不再提供该字典项作为新选项，已有数据仍可读取
    And 字典支持启停与排序调整

  # legacy: BDD-ADM-088 | SC-088 ↔ TC-088
  @sc-088 @req-adm-079 @p0 @core
  Scenario: 审批中心必须申请人与审批人分离
    Given 存在一条由当前账号发起的积分调整审批单
    When 该账号在审批中心尝试通过该审批单
    Then 系统拒绝并提示申请人与审批人不得相同
    When 另一名有审批权限的账号通过
    Then 审批单状态变为 approved 并留痕

  # legacy: BDD-ADM-089 | SC-089 ↔ TC-089
  @sc-089 @req-adm-080 @p0 @core
  Scenario: 系统参数修改后新计算按新阈值生效
    Given 系统管理员修改预约响应时限为 12 小时并保存
    When 保存系统参数后新提交一条预约
    Then 新预约的 SLA 按 12 小时计算
    And 旧预约不回溯修改
    And 非有权限账号不能修改系统参数

