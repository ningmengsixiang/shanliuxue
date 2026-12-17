@content @p0
Feature: 内容发布与下线

  @BDD-ADM-008 @ADM-M04-13 @p0
  Scenario: 院校发布必填校验
    Given 院校草稿缺少英文名
    When 内容运营点击发布
    Then 返回 40002
    And 页面定位到英文名字段
    And 不生成新的发布版本

  @BDD-ADM-009 @ADM-M04-02 @p0
  Scenario: 三源排名缺失展示破折号
    Given 某院校只录入了 USNEWS 排名
    When 查看后台院校详情与 App 院校详情
    Then 后台 QS 与泰晤士排名为空
    And App 对应位置显示 "—"

  @BDD-ADM-010 @ADM-M04-13 @p0
  Scenario: 院校下线后 App 不可见
    Given 某院校已发布
    When 运营下线该院校并填写原因
    Then 主表状态变为 offline
    And 当前发布快照的 is_current 为 0
    And App 访问该院校返回 40401

  @BDD-ADM-013 @ADM-M04-08 @p0
  Scenario: 案例审核发布
    Given 老师提交了一个案例，状态为待审核
    When 内容审核员点击通过
    Then 案例状态变为 published
    And App 案例列表可见该案例

  @BDD-ADM-048 @ADM-M04-01 @p0
  Scenario: 未授权数据源禁止批量导入
    Given 数据源登记中某榜单来源的授权状态未确认或未启用
    When 运营使用该来源批量导入排名条目
    Then 返回 40002
    And 页面提示先完成来源授权登记
    And 不写入任何条目
