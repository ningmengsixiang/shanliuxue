# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
# legacy-source: admin_spec/bdd/cert_review.feature
Feature: 认证与审核

  # legacy: BDD-ADM-003 | SC-003 ↔ TC-003
  @sc-003 @req-adm-008 @p0 @core
  Scenario: 教师入驻审核通过
    Given 一位老师已提交基本资料、实名认证与学历认证，状态为待审核
    And 认证审核员已登录且拥有 cert:teacher:review 权限
    When 审核员点击通过
    Then 审核单状态变为 approved
    And 该老师主页在 App 可见并展示实名认证老师标识
    And 老师收到认证通过站内信

  # legacy: BDD-ADM-004 | SC-004 ↔ TC-004
  @sc-004 @req-adm-008 @p0 @core
  Scenario: 教师入驻驳回后可重提
    Given 一位老师的审核单状态为待审核
    When 审核员驳回并填写原因
    Then 审核单状态变为 rejected 且原因可见
    When 老师修改资料后重新提交
    Then 审核单状态回到 pending
    And 提交次数加一

  # legacy: BDD-ADM-005 | SC-005 ↔ TC-005
  @sc-005 @req-adm-007 @p0 @core
  Scenario: 学生实名审核通过
    Given 学生已提交实名认证，状态为待审核
    When 认证审核员点击通过
    Then 审核单状态变为 approved
    And 用户的实名认证状态同步更新
    And App 展示实名标识

  # legacy: BDD-ADM-007 | SC-007 ↔ TC-007
  @sc-007 @req-adm-010 @p0 @core
  Scenario: offer 墙审核与下架
    Given 老师提交了一条 offer 墙条目
    When 审核员审核通过
    Then 老师主页展示该条目
    When 审核员因造假下架该条目
    Then 老师主页不再展示该条目
    And 老师收到下架通知
  # legacy: BDD-ADM-006 | SC-006 ↔ TC-006
  @sc-006 @req-adm-009 @p1 @core
  Scenario: 教师资料变更未通过不影响线上
    Given 已认证老师提交了教师资料变更单
    When 审核员驳回该变更单
    Then 变更单状态变为 rejected
    And App 继续展示旧资料
