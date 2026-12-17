@config @p0
Feature: App 配置发布与回滚

  @BDD-ADM-040 @ADM-M13-01 @p0
  Scenario: 首页配置草稿不影响线上
    Given 大学生身份的首页配置已发布
    When 运营修改草稿 Banner 并保存
    Then App 读取的仍是已发布版本
    And 首页内容保持不变

  @BDD-ADM-041 @ADM-M13-06 @p0
  Scenario: 回滚到上一版本生成新版本
    Given 大学生首页已发布版本 v1
    And 运营修改后发布了版本 v2
    When 运营选择回滚到 v1
    Then 系统生成版本 v3，其内容与 v1 相同
    And 1 分钟内 App 恢复为 v1 的内容

  @BDD-ADM-042 @ADM-M13-03 @p0
  Scenario: 开关关闭后入口隐藏
    Given 解决方案开关处于关闭状态
    When 打开 App 首页
    Then 金刚区不展示解决方案入口
    And 直接访问该入口接口返回 40401 或隐藏标识
