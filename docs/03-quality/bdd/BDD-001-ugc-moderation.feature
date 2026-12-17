# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
# legacy-source: admin_spec/bdd/ugc_moderation.feature
Feature: 社区内容审核、举报与申诉

  # legacy: BDD-ADM-015 | SC-015 ↔ TC-015
  @sc-015 @req-adm-024 @p0 @core
  Scenario: 帖子命中拦截词自动下架
    Given 敏感词库中存在拦截词
    When 用户发布包含该词的帖子
    Then 帖子状态变为 taken_down
    And 作者收到通知
    And App 显示 "内容已下架"

  # legacy: BDD-ADM-016 | SC-016 ↔ TC-016
  @sc-016 @req-adm-024 @p0 @core
  Scenario: 疑似帖子人工下架
    Given 一条帖子命中送审词并进入疑似队列
    When 审核员选择下架并填写原因
    Then 帖子状态变为 taken_down
    And 作者收到通知
    And 写入审核日志

  # legacy: BDD-ADM-017 | SC-017 ↔ TC-017
  @sc-017 @req-adm-027 @p0 @core
  Scenario: 举报成立联动下架
    Given 用户举报了一条帖子
    And 审核员核实举报成立
    When 审核员选择成立并下架
    Then 举报单状态为 valid
    And 帖子状态为 taken_down
    And 可以同时对该用户选择处罚

  # legacy: BDD-ADM-018 | SC-018 ↔ TC-018
  @sc-018 @req-adm-028 @p0 @core
  Scenario: 申诉复核恢复
    Given 一条帖子已下架
    And 作者在 7 天内提交了申诉
    When 复核通过该申诉
    Then 申诉单状态为 approved
    And 帖子状态变为 restored
    And App 重新可见该帖子
  # legacy: BDD-ADM-019 | SC-019 ↔ TC-019
  @sc-019 @req-adm-026 @p1 @core
  Scenario: 敏感词送审等级生效
    Given 新增敏感词，等级为送审
    When 用户发布含该词的帖子
    Then 帖子仍可见
    And 该帖子进入疑似审核队列

  # legacy: BDD-ADM-063 | SC-063 ↔ TC-063
  @sc-063 @req-adm-025 @p0 @core
  Scenario: 评论与院校讨论审核下架
    Given 一条命中送审词的评论进入疑似队列
    When 审核员查看评论并选择下架原因
    Then 该评论状态变为 taken_down 并写入审核日志
    And 作者收到下架通知
    And 院校讨论按所属院校、分类、作者、内容与状态单独列表

  # legacy: BDD-ADM-064 | SC-064 ↔ TC-064
  @sc-064 @req-adm-029 @p1 @core
  Scenario: 帖子加精与话题置顶维护
    Given 一条帖子已通过审核
    When 内容审核员加精该帖子并保存
    Then 该帖子 is_featured=1 并进入精选列表
    When 再次取消加精
    Then is_featured=0
    And 话题可维护简介、封面、是否官方、推荐排序、置顶与停用

  # legacy: BDD-ADM-065 | SC-065 ↔ TC-065
  @sc-065 @req-adm-030 @p1 @core
  Scenario: 城市配置只影响圈子发现流
    Given 城市列表已启用某城市并设为热门城市，发现流开启按城市优先
    When App 请求圈子发现流
    Then 同城内容优先排序
    And 院校与名师推荐结果不受城市配置影响

