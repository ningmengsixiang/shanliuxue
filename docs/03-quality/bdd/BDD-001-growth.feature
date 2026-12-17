# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
# legacy-source: BDD V1.1 §3（原缺 .feature，按表补）
Feature: 优惠券与积分
  # legacy: BDD-ADM-032 | SC-032 ↔ TC-032
  @sc-032 @req-adm-051 @p1 @core
  Scenario: 优惠券门槛与限领
    Given 优惠券满 49 元可用、每人限领 1 张
    When 同一用户第 2 次领取，并尝试用于未达门槛订单
    Then 第 2 次领取返回 42201
    And 未达门槛订单不可用该券
  # legacy: BDD-ADM-034 | SC-034 ↔ TC-034
  @sc-034 @req-adm-055 @p1 @core
  Scenario: 积分余额与可用积分
    Given 用户积分余额 119，冻结 5
    When 查看用户详情
    Then 展示余额 119、冻结 5、可用 114

  # legacy: BDD-ADM-074 | SC-074 ↔ TC-074
  @sc-074 @req-adm-052 @p1 @core
  Scenario: 优惠券定向发放与回收限制
    Given 一张未使用优惠券每人限领 1 张
    When 通过用户 ID 或手机号批量导入发放
    Then 逐条返回发放结果
    And 未使用的券可回收且原因必填
    And 已使用的券不可回收

  # legacy: BDD-ADM-075 | SC-075 ↔ TC-075
  @sc-075 @req-adm-053 @p0 @core
  Scenario: 积分规则防刷与每日上限
    Given 连续 7 日签到奖励与每日任务已配置，某每日任务每日只可奖励 1 次
    When 同一用户当日再次完成同一任务
    Then 不再重复发放积分
    And 超过每日上限或异常频次写入风控日志

