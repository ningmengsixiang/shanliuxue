@trade @p0
Feature: 商品、订单与积分

  @BDD-ADM-028 @ADM-M08-02 @p0
  Scenario: 商品上架校验
    Given 某商品的积分价与现金价都为空
    When 运营点击上架
    Then 返回 40002
    And 商品保持草稿状态

  @BDD-ADM-029 @ADM-M09-01 @p0
  Scenario: 订单金额恒等式
    Given 订单商品总价 10 元、运费 0 元、优惠券抵扣 2 元
    When 查看订单详情
    Then 实付为 8 元
    And 后端校验实付 = 商品总价 + 运费 − 优惠券抵扣 通过

  @BDD-ADM-030 @ADM-M09-02 @p0
  Scenario: 虚拟发货失败与补发
    Given 一笔已支付订单自动发放失败
    When 运营点击重新发货并成功
    Then 新增一条 delivery 记录
    And 订单状态变为 pending_receipt

  @BDD-ADM-031 @ADM-M09-03 @p0
  Scenario: 待付款 15 分钟自动取消
    Given 一笔订单待付款已超过 15 分钟
    When 定时任务执行
    Then 订单状态变为 cancelled
    And 取消原因为 timeout

  @BDD-ADM-033 @ADM-M10-04 @p0
  Scenario: 积分调整 1000 分需审批
    Given 用户积分余额为 100 分
    When 客服发起加 1500 分的调整
    Then 生成待审批单且余额仍为 100
    When 运营负责人审批通过
    Then 余额变为 1600
    And 写入一条积分流水
