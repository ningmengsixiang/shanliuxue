# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
# legacy-source: admin_spec/bdd/app_config.feature
Feature: App 配置发布与回滚

  # legacy: BDD-ADM-040 | SC-040 ↔ TC-040
  @sc-040 @req-adm-064 @p0 @core
  Scenario: 首页配置草稿不影响线上
    Given 大学生身份的首页配置已发布
    When 运营修改草稿 Banner 并保存
    Then App 读取的仍是已发布版本
    And 首页内容保持不变

  # legacy: BDD-ADM-041 | SC-041 ↔ TC-041
  @sc-041 @req-adm-069 @p0 @core
  Scenario: 回滚到上一版本生成新版本
    Given 大学生首页已发布版本 v1
    And 运营修改后发布了版本 v2
    When 运营选择回滚到 v1
    Then 系统生成版本 v3，其内容与 v1 相同
    And 1 分钟内 App 恢复为 v1 的内容

  # legacy: BDD-ADM-042 | SC-042 ↔ TC-042
  @sc-042 @req-adm-066 @p0 @core
  Scenario: 开关关闭后入口隐藏
    Given 解决方案开关处于关闭状态
    When 打开 App 首页
    Then 金刚区不展示解决方案入口
    And 直接访问该入口接口返回 40401 或隐藏标识

  # legacy: BDD-ADM-080 | SC-080 ↔ TC-080
  @sc-080 @req-adm-065 @p1 @core
  Scenario: 搜索热词与热点生效时间生效
    Given 运营配置综合搜索热词、圈子搜索热词、闪留学热点与大家都在测院校，并设置生效时间
    When 在生效时间内打开 App 搜索页
    Then 热词和热点按排序展示且可跳转对应话题
    And 超过生效时间的配置不展示

  # legacy: BDD-ADM-081 | SC-081 ↔ TC-081
  @sc-081 @req-adm-067 @p1 @core
  Scenario: 邀请活动过期或关闭时自动停用
    Given 邀请活动开关关闭或超过活动结束时间
    When App 打开邀请好友页
    Then 页面不开放
    And 活动开关有效且配置完整时展示优惠券面额、返现文案与活动规则

  # legacy: BDD-ADM-082 | SC-082 ↔ TC-082
  @sc-082 @req-adm-068 @p1 @core
  Scenario: 关于我们内容与生效协议版本一致
    Given 运营修改 App 展示版本号、客服电话、工作时间、下载页链接与当前生效协议版本
    When App 打开关于我们
    Then 展示更新后的版本号、客服电话、工作时间与下载链接
    And 当前生效协议版本与运营配置一致

