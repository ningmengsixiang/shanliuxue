# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
# legacy-source: admin_spec/bdd/exam_rule.feature
Feature: 录取率测试规则发布

  # legacy: BDD-ADM-020 | SC-020 ↔ TC-020
  @sc-020 @req-adm-033 @p0 @core
  Scenario: 回归未通过禁止发布
    Given 规则草稿的回归用例有 1 条失败
    When 运营点击发布
    Then 返回 40901
    And 页面列出失败样例
    And 规则版本状态不改为 published

  # legacy: BDD-ADM-021 | SC-021 ↔ TC-021
  @sc-021 @req-adm-032 @p0 @core
  Scenario: 发布后新测试使用新版本
    Given 新的规则版本已发布
    When 学生提交一次录取率测试
    Then 新记录的 rule_version_id 为新版本
    And 档位按新规则计算
    And 旧记录仍保留原版本结果

  # legacy: BDD-ADM-050 | SC-050 ↔ TC-050
  @sc-050 @req-adm-036 @p1 @core
  Scenario: AI 日成本告警不自动停服
    Given 当日 AI 累计成本达到告警阈值
    When 成本统计任务执行
    Then 向运营负责人与系统管理员发送告警
    And AI 小闪开关保持开启
    And 运营负责人可以手动关闭 AI 总开关
  # legacy: BDD-ADM-022 | SC-022 ↔ TC-022
  @sc-022 @req-adm-033 @p1
  Scenario: 模拟器不落库
    Given 运营输入院校与四项成绩
    When 点击模拟
    Then 返回档位与报告预览
    And rate_test_record 数量不增加
  # legacy: BDD-ADM-023 | SC-023 ↔ TC-023
  @sc-023 @req-adm-035 @p1 @core
  Scenario: 其他测试结果区间校验
    Given 其他测试的结果区间存在缺口
    When 点击发布
    Then 返回 40002
    And 提示缺口区间
  # legacy: BDD-ADM-024 | SC-024 ↔ TC-024
  @sc-024 @req-adm-037 @p1 @core
  Scenario: AI 会话审计脱敏
    Given 一段 AI 对话中包含手机号
    When 审核员打开会话详情
    Then 内容中手机号显示为掩码
    And 写入敏感访问日志

  # legacy: BDD-ADM-066 | SC-066 ↔ TC-066
  @sc-066 @req-adm-031 @p0 @core
  Scenario: 录取率测试表单固定四字段
    Given 内容运营进入录取率测试表单配置
    When 尝试新增“高考水平”字段
    Then 系统不允许增减字段，只可调整成绩类型、满分与预算区间选项
    And 本科提供高考总分/高中均分，硕士与博士提供本科均分/GPA
    And 语言成绩提供 TOEFL、IELTS 与暂无

  # legacy: BDD-ADM-067 | SC-067 ↔ TC-067
  @sc-067 @req-adm-034 @p1 @core
  Scenario: 测试记录按规则版本筛选并查看报告
    Given 已有两个不同规则版本的录取率测试记录
    When 运营按其中一个规则版本筛选测试记录
    Then 列表只显示该版本记录，字段包含用户、院校、申请项目、学术成绩、语言成绩、预算、学历档、语言档、匹配档位、规则版本与测试时间
    And 打开详情可查看完整报告且不修改原记录

  # legacy: BDD-ADM-068 | SC-068 ↔ TC-068
  @sc-068 @req-adm-038 @p1 @core
  Scenario: 翻译配置与共享成本告警
    Given 翻译配置已开启中英语种，历史保留天数为 30 天
    When 运营打开翻译配置页
    Then 供应商配置只读显示且密钥已脱敏
    And AI 小闪与翻译共用每日成本统计与告警阈值

