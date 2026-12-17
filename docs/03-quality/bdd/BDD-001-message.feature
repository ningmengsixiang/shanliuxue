# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
# legacy-source: BDD V1.1 §3（原缺 .feature，按表补）
Feature: 消息与推送
  # legacy: BDD-ADM-038 | SC-038 ↔ TC-038
  @sc-038 @req-adm-059 @p1 @core
  Scenario: 消息模板变量渲染
    Given 消息模板含 {teacher_name} 与 {order_no}
    When 触发预约成功通知
    Then 消息记录中变量被实际值替换
    And 没有残留占位符
  # legacy: BDD-ADM-039 | SC-039 ↔ TC-039
  @sc-039 @req-adm-060 @p1 @core
  Scenario: 推送频控
    Given 用户当日已接收 3 条营销推送
    When 创建营销推送并命中该用户
    Then 该用户被过滤
    And 任务报告展示过滤人数

  # legacy: BDD-ADM-077 | SC-077 ↔ TC-077
  @sc-077 @req-adm-061 @p1 @core
  Scenario: 消息记录按用户模板分类查询
    Given 已产生站内信与推送的发送记录
    When 运营按用户、模板、分类与时间查询消息记录
    Then 返回站内信与推送记录及各自的已读状态

  # legacy: BDD-ADM-078 | SC-078 ↔ TC-078
  @sc-078 @req-adm-062 @p1 @core
  Scenario: 客服配置按机构与全局生效
    Given 机构 A 已配置招生项目客服二维码
    When 运营修改全局客服渠道、入口链接、电话与工作时间
    Then 保存后 App 全局客服配置生效
    And 机构 A 的项目详情仍优先展示机构 A 的客服二维码

  # legacy: BDD-ADM-079 | SC-079 ↔ TC-079
  @sc-079 @req-adm-063 @p1 @core
  Scenario: 协议版本发布与旧版归档只读
    Given 用户协议 v1 已发布
    When 运营发布 v2
    Then App 关于我们展示最新协议 v2
    And v1 归档只读
    And 协议记录包含版本号、正文、生效时间与状态

