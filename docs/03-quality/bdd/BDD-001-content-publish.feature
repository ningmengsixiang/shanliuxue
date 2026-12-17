# doc_id: BDD-001
# spec_version: 1.0.0
# status: 已冻结
# language: zh-CN
# legacy-source: admin_spec/bdd/content_publish.feature
Feature: 内容发布与下线

  # legacy: BDD-ADM-008 | SC-008 ↔ TC-008
  @sc-008 @req-adm-023 @p0 @core
  Scenario: 院校发布必填校验
    Given 院校草稿缺少英文名
    When 内容运营点击发布
    Then 返回 40002
    And 页面定位到英文名字段
    And 不生成新的发布版本

  # legacy: BDD-ADM-009 | SC-009 ↔ TC-009
  @sc-009 @req-adm-012 @p0 @core
  Scenario: 三源排名缺失展示破折号
    Given 某院校只录入了 USNEWS 排名
    When 查看后台院校详情与 App 院校详情
    Then 后台 QS 与泰晤士排名为空
    And App 对应位置显示 "—"

  # legacy: BDD-ADM-010 | SC-010 ↔ TC-010
  @sc-010 @req-adm-023 @p0 @core
  Scenario: 院校下线后 App 不可见
    Given 某院校已发布
    When 运营下线该院校并填写原因
    Then 主表状态变为 offline
    And 当前发布快照的 is_current 为 0
    And App 访问该院校返回 40401

  # legacy: BDD-ADM-013 | SC-013 ↔ TC-013
  @sc-013 @req-adm-018 @p0 @core
  Scenario: 案例审核发布
    Given 老师提交了一个案例，状态为待审核
    When 内容审核员点击通过
    Then 案例状态变为 published
    And App 案例列表可见该案例

  # legacy: BDD-ADM-048 | SC-048 ↔ TC-048
  @sc-048 @req-adm-011 @p0 @core
  Scenario: 未授权数据源禁止批量导入
    Given 数据源登记中某榜单来源的授权状态未确认或未启用
    When 运营使用该来源批量导入排名条目
    Then 返回 40002
    And 页面提示先完成来源授权登记
    And 不写入任何条目
  # legacy: BDD-ADM-011 | SC-011 ↔ TC-011
  @sc-011 @req-adm-016 @p1 @core
  Scenario: 专业岗位薪资保存
    Given 专业已存在
    When 保存岗位名、平均年薪、年份与来源
    Then 保存成功
    And App 专业详情展示岗位薪资并带年份与来源
  # legacy: BDD-ADM-012 | SC-012 ↔ TC-012
  @sc-012 @req-adm-017 @p1 @core
  Scenario: 榜单导入匹配失败提示
    Given 导入 10 条排名条目，其中 1 条院校名不存在
    When 提交导入
    Then 9 条入榜
    And 1 条进入未匹配清单，不静默丢弃
  # legacy: BDD-ADM-014 | SC-014 ↔ TC-014
  @sc-014 @req-adm-019 @p1 @core
  Scenario: 招生项目客服二维码按机构
    Given 招生项目归属机构 A，且机构 A 已配置客服二维码
    When App 打开项目详情并点击添加客服
    Then 弹出机构 A 的客服二维码

  # legacy: BDD-ADM-057 | SC-057 ↔ TC-057
  @sc-057 @req-adm-013 @p0 @core
  Scenario: 院校招生面板的录取率与费用区间校验
    Given 某院校草稿的本科招生面板填写了录取率区间与费用区间但缺少来源和更新日期
    When 内容运营保存该招生面板
    Then 返回 40002 并定位到来源或更新日期字段
    And 不保存该面板
    And 本科与研究生面板分别保存且本科可维护普通/艺术生类型筛选

  # legacy: BDD-ADM-058 | SC-058 ↔ TC-058
  @sc-058 @req-adm-014 @p0 @core
  Scenario: 存在关联项目时禁止删除院系
    Given 某院系下存在 2 个招生项目
    When 内容运营尝试删除该院系
    Then 系统拒绝删除并提示存在关联项目
    And 该院系仍存在
    And 招生项目可按学制、标签、学费与培养阶段维护并排序

  # legacy: BDD-ADM-059 | SC-059 ↔ TC-059
  @sc-059 @req-adm-015 @p1 @core
  Scenario: 院校联盟成员拖拽排序同步 App
    Given 某院校联盟已有 3 所成员院校
    When 内容运营拖拽调整成员顺序并保存
    Then App 联盟页按新顺序展示成员
    And 院校库固定展示常春藤联盟、罗素大学集团与 U15 大学联盟入口

  # legacy: BDD-ADM-060 | SC-060 ↔ TC-060
  @sc-060 @req-adm-020 @p1 @core
  Scenario: 学分转化项目上下架与入口说明页
    Given 内容运营新建学分转化项目，填写院校、性质、人民币服务费与简介
    When 发布上线后打开 App 学分转化列表与详情
    Then 列表显示项目名、院校、公立/私立、服务费与地区
    And 两个入口说明页可维护标题与正文；未配置前点击入口弹出客服二维码

  # legacy: BDD-ADM-061 | SC-061 ↔ TC-061
  @sc-061 @req-adm-021 @p1 @core
  Scenario: 服务方案未上架时隐藏入口
    Given 后台所有服务方案均为下架状态
    When App 首页按开关配置渲染
    Then 首页金刚区“解决方案”入口隐藏
    And 直接访问该入口接口返回 40401 或隐藏标识
    And 上架任一服务方案后入口可见

  # legacy: BDD-ADM-062 | SC-062 ↔ TC-062
  @sc-062 @req-adm-022 @p1 @core
  Scenario: 科研讲座录播发布信息完整
    Given 内容运营新建科研讲座并上传视频、封面、时长、简介、相关院校与相关老师
    When 发布上线并打开 App 讲座详情
    Then 显示标题、封面、时长、发布日期、简介、相关院校与相关老师
    And 首期不提供直播入口

