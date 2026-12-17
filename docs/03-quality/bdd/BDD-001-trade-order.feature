# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
# legacy-source: admin_spec/bdd/trade_order.feature
Feature: 商品、订单与积分

  # legacy: BDD-ADM-028 | SC-028 ↔ TC-028
  @sc-028 @req-adm-044 @p0 @core
  Scenario: 商品上架校验
    Given 某商品的积分价与现金价都为空
    When 运营点击上架
    Then 返回 40002
    And 商品保持草稿状态

  # legacy: BDD-ADM-029 | SC-029 ↔ TC-029
  @sc-029 @req-adm-046 @p0 @core
  Scenario: 订单金额恒等式
    Given 订单商品总价 10 元、运费 0 元、优惠券抵扣 2 元
    When 查看订单详情
    Then 实付为 8 元
    And 后端校验实付 = 商品总价 + 运费 − 优惠券抵扣 通过

  # legacy: BDD-ADM-030 | SC-030 ↔ TC-030
  @sc-030 @req-adm-047 @p0 @core
  Scenario: 虚拟发货失败与补发
    Given 一笔已支付订单自动发放失败
    When 运营点击重新发货并成功
    Then 新增一条 delivery 记录
    And 订单状态变为 pending_receipt

  # legacy: BDD-ADM-031 | SC-031 ↔ TC-031
  @sc-031 @req-adm-048 @p0 @core
  Scenario: 待付款 15 分钟自动取消
    Given 一笔订单待付款已超过 15 分钟
    When 定时任务执行
    Then 订单状态变为 cancelled
    And 取消原因为 timeout

  # legacy: BDD-ADM-033 | SC-033 ↔ TC-033
  @sc-033 @req-adm-054 @p0 @core
  Scenario: 积分调整 1000 分需审批
    Given 用户积分余额为 100 分
    When 客服发起加 1500 分的调整
    Then 生成待审批单且余额仍为 100
    When 运营负责人审批通过
    Then 余额变为 1600
    And 写入一条积分流水

  # legacy: BDD-ADM-070 | SC-070 ↔ TC-070
  @sc-070 @req-adm-043 @p0 @core
  Scenario: 商品价格至少一项大于零且仅草稿可删
    Given 运营新建商品并填写名称、封面与详情
    When 将积分价与现金价都填为 0 后保存
    Then 返回 40002，商品无法保存
    And 保存成功后仅草稿状态商品可删除
    And 商品可复制、编辑且虚拟商品固定为是

  # legacy: BDD-ADM-071 | SC-071 ↔ TC-071
  @sc-071 @req-adm-045 @p0 @core
  Scenario: 虚拟交付方式与失败补发记录
    Given 商品已配置链接、兑换码或课程入口之一
    When 用户支付成功
    Then 系统自动发放对应交付内容并记录交付记录与操作时间
    And 发放失败时订单保持待发货并进入异常待办
    And 运营重新发货成功后可查看到操作人与补发时间

  # legacy: BDD-ADM-072 | SC-072 ↔ TC-072
  @sc-072 @req-adm-049 @p1 @core
  Scenario: 售后工单登记不改变订单状态
    Given 某订单已支付并处于待收货
    When 客服登记售后工单，选择类型、订单号与问题描述
    Then 工单状态为待处理并写入处理记录
    And 订单金额与订单状态均不改变

  # legacy: BDD-ADM-073 | SC-073 ↔ TC-073
  @sc-073 @req-adm-050 @p1 @core
  Scenario: 订单按日对账汇总与导出
    Given 某日有支付成功订单、积分兑换订单与取消订单
    When 运营查看该日订单对账汇总
    Then 支付成功笔数与金额、积分兑换笔数与积分消耗、取消与关闭数量与明细一致
    And 导出走导出中心需审批、带水印且 24 小时有效

