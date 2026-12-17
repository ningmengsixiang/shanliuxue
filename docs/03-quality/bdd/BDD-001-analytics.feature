# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
Feature: 数据看板与指标口径

  # legacy: BDD-ADM-083 | SC-083 ↔ TC-083
  @sc-083 @req-adm-070 @p0 @core
  Scenario: 运营总览指标卡与日期环比
    Given 已产生多日运营数据
    When 运营打开运营总览并切换日期范围
    Then 显示今日新增用户、日活、预约提交、预约 24 小时响应率、订单数、支付金额、积分兑换数与待办积压
    And 日期筛选与环比随选择更新

  # legacy: BDD-ADM-084 | SC-084 ↔ TC-084
  @sc-084 @req-adm-071 @p1 @core
  Scenario: 转化漏斗按身份与时间筛选
    Given 已产生测试、报告查看、名师主页访问、预约、老师响应与完成事件
    When 分别按时间与身份筛选转化漏斗
    Then 展示六个阶段且各阶段数值随筛选变化
    And 各阶段可追溯到对应明细

  # legacy: BDD-ADM-085 | SC-085 ↔ TC-085
  @sc-085 @req-adm-072 @p1 @core
  Scenario: 专题看板可跳转对应明细
    Given 某专题看板（用户/内容/预约/交易/社区/汇款/老师）有数据
    When 按时间筛选并打开任意专题看板
    Then 展示趋势、分布与排行
    And 点击数据项可跳转到对应明细列表

  # legacy: BDD-ADM-086 | SC-086 ↔ TC-086
  @sc-086 @req-adm-073 @p1 @core
  Scenario: 指标口径版本化与聚合口径
    Given 指标口径 v1 已由业务负责人确认并冻结
    When 修改公式并发布新口径
    Then 生成 v2 且保留 v1，看板展示 metric_version
    And 聚合指标每日 03:00 更新、待办类实时，导出走导出中心与审批

