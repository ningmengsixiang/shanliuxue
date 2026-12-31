import UIKit

// MARK: - Shared display helpers

func slxDisplay(_ v: Any?) -> String {
    if let s = v as? String { return s }
    if let n = v as? NSNumber { return n.stringValue }
    if let arr = v as? [Any] {
        return arr.map { slxDisplay($0) }.filter { !$0.isEmpty }.joined(separator: "、")
    }
    if let d = v as? [String: Any] {
        if let a = d["amount"], let c = d["currency"] { return "\(slxDisplay(a)) \(slxDisplay(c))" }
        return d.keys.sorted().compactMap { k -> String? in
            let s = slxDisplay(d[k])
            return s.isEmpty ? nil : "\(k)：\(s)"
        }.joined(separator: "；")
    }
    return ""
}

struct SLXListRow {
    let title: String
    let subtitle: String
    let body: String
    let badge: String
}

struct SLXDetailField {
    let label: String
    let value: String
}

struct SLXDetailAction {
    let title: String
    let style: String
    let handler: (UIViewController, [String: Any]) -> Void
}

final class SLXListViewController: UIViewController, UITableViewDataSource, UITableViewDelegate, UISearchBarDelegate {
    private let config: SLXListConfig
    private let tableView = UITableView(frame: .zero, style: .plain)
    private let stateLabel = slxLabel("", size: 13, color: SLXColor.textSecondary)
    private let searchBar = UISearchBar()
    private var allItems: [[String: Any]] = []
    private var items: [[String: Any]] = []
    private var loading = false

    init(config: SLXListConfig) { self.config = config; super.init(nibName: nil, bundle: nil) }
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    override func viewDidLoad() {
        super.viewDidLoad()
        title = config.title
        navigationItem.backButtonTitle = "返回"
        view.backgroundColor = SLXColor.bgPage

        let header = UIStackView()
        header.axis = .vertical
        header.spacing = 6
        header.translatesAutoresizingMaskIntoConstraints = false
        if config.searchable {
            searchBar.placeholder = "搜索\(config.title)"
            searchBar.delegate = self
            searchBar.searchBarStyle = .minimal
            header.addArrangedSubview(searchBar)
        }
        header.addArrangedSubview(stateLabel)
        view.addSubview(header)

        tableView.translatesAutoresizingMaskIntoConstraints = false
        tableView.dataSource = self
        tableView.delegate = self
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
        tableView.rowHeight = UITableView.automaticDimension
        tableView.estimatedRowHeight = 96
        tableView.register(SLXListCell.self, forCellReuseIdentifier: "SLXListCell")
        tableView.refreshControl = UIRefreshControl()
        tableView.refreshControl?.addTarget(self, action: #selector(load), for: .valueChanged)
        view.addSubview(tableView)
        NSLayoutConstraint.activate([
            header.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor, constant: 8),
            header.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 16),
            header.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -16),
            tableView.topAnchor.constraint(equalTo: header.bottomAnchor, constant: 4),
            tableView.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 12),
            tableView.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -12),
            tableView.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])
        load()
    }

    @objc private func load() {
        if loading { return }
        loading = true
        stateLabel.text = "加载中…"
        Task { @MainActor in
            let resp = await SLXAPI.shared.get(self.config.path)
            self.loading = false
            self.tableView.refreshControl?.endRefreshing()
            guard resp.isOK else {
                self.allItems = []
                self.items = []
                self.stateLabel.text = resp.msg.isEmpty ? "加载失败，请下拉重试" : resp.msg
                self.tableView.reloadData()
                return
            }
            self.allItems = resp.items
            self.applyFilter()
        }
    }

    private func applyFilter() {
        let q = (searchBar.text ?? "").trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        if q.isEmpty { items = allItems } else {
            items = allItems.filter { item in
                let row = config.map(item)
                return [row.title, row.subtitle, row.body, row.badge].joined(separator: " ").lowercased().contains(q)
            }
        }
        stateLabel.text = items.isEmpty ? (q.isEmpty ? config.emptyText : "没有找到匹配结果") : "共 \(items.count) 条 · \(config.title)"
        tableView.reloadData()
    }

    func searchBar(_ searchBar: UISearchBar, textDidChange searchText: String) { applyFilter() }
    func searchBarSearchButtonClicked(_ searchBar: UISearchBar) { searchBar.resignFirstResponder() }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int { items.count }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withIdentifier: "SLXListCell", for: indexPath) as! SLXListCell
        cell.configure(config.map(items[indexPath.row]))
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
        config.onSelect(self, items[indexPath.row])
    }
}

final class SLXListCell: UITableViewCell {
    private let card = UIView()
    private let titleLabel = slxLabel("", size: 15, weight: .bold, lines: 2)
    private let subtitleLabel = slxLabel("", size: 12, color: SLXColor.textSecondary, lines: 2)
    private let bodyLabel = slxLabel("", size: 12, color: SLXColor.textSecondary, lines: 3)
    private let badgeLabel = slxTag("")

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = .clear
        selectionStyle = .none
        card.slxCard(corner: 14)
        card.translatesAutoresizingMaskIntoConstraints = false
        contentView.addSubview(card)
        NSLayoutConstraint.activate([
            card.topAnchor.constraint(equalTo: contentView.topAnchor, constant: 5),
            card.leadingAnchor.constraint(equalTo: contentView.leadingAnchor, constant: 4),
            card.trailingAnchor.constraint(equalTo: contentView.trailingAnchor, constant: -4),
            card.bottomAnchor.constraint(equalTo: contentView.bottomAnchor, constant: -5)
        ])
        let stack = UIStackView(arrangedSubviews: [titleLabel, subtitleLabel, bodyLabel])
        stack.axis = .vertical
        stack.spacing = 4
        stack.translatesAutoresizingMaskIntoConstraints = false
        card.addSubview(stack)
        card.addSubview(badgeLabel)
        badgeLabel.translatesAutoresizingMaskIntoConstraints = false
        badgeLabel.setContentHuggingPriority(.required, for: .horizontal)
        badgeLabel.setContentCompressionResistancePriority(.required, for: .horizontal)
        NSLayoutConstraint.activate([
            stack.topAnchor.constraint(equalTo: card.topAnchor, constant: 12),
            stack.leadingAnchor.constraint(equalTo: card.leadingAnchor, constant: 14),
            stack.bottomAnchor.constraint(equalTo: card.bottomAnchor, constant: -12),
            stack.trailingAnchor.constraint(lessThanOrEqualTo: badgeLabel.leadingAnchor, constant: -8),
            badgeLabel.topAnchor.constraint(equalTo: card.topAnchor, constant: 12),
            badgeLabel.trailingAnchor.constraint(equalTo: card.trailingAnchor, constant: -12)
        ])
    }
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    func configure(_ row: SLXListRow) {
        titleLabel.text = row.title
        subtitleLabel.text = row.subtitle
        bodyLabel.text = row.body
        subtitleLabel.isHidden = row.subtitle.isEmpty
        bodyLabel.isHidden = row.body.isEmpty
        badgeLabel.text = row.badge.isEmpty ? nil : " \(row.badge) "
        badgeLabel.isHidden = row.badge.isEmpty
    }
}

// MARK: - Config factory

struct SLXListConfig {
    let title: String
    let path: String
    let emptyText: String
    var searchable: Bool = false
    let map: ([String: Any]) -> SLXListRow
    let onSelect: (UIViewController, [String: Any]) -> Void
}

// MARK: - Generic detail page

final class SLXDetailViewController: UIViewController {
    private let pageTitle: String
    private let path: String?
    private let initial: [String: Any]
    private let fieldsBuilder: ([String: Any]) -> [SLXDetailField]
    private let actionsBuilder: (([String: Any]) -> [SLXDetailAction])?
    private let scrollView = UIScrollView()
    private let stack = UIStackView()
    private var data: [String: Any] = [:]

    init(title: String, path: String? = nil, initial: [String: Any] = [:], fields: @escaping ([String: Any]) -> [SLXDetailField], actions: (([String: Any]) -> [SLXDetailAction])? = nil) {
        self.pageTitle = title
        self.path = path
        self.initial = initial
        self.fieldsBuilder = fields
        self.actionsBuilder = actions
        super.init(nibName: nil, bundle: nil)
    }
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    override func viewDidLoad() {
        super.viewDidLoad()
        title = pageTitle
        navigationItem.backButtonTitle = "返回"
        view.backgroundColor = SLXColor.bgPage
        scrollView.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(scrollView)
        NSLayoutConstraint.activate([
            scrollView.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor),
            scrollView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            scrollView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            scrollView.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])
        stack.axis = .vertical
        stack.spacing = 12
        stack.translatesAutoresizingMaskIntoConstraints = false
        scrollView.addSubview(stack)
        NSLayoutConstraint.activate([
            stack.topAnchor.constraint(equalTo: scrollView.contentLayoutGuide.topAnchor, constant: 14),
            stack.leadingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.leadingAnchor, constant: 16),
            stack.trailingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.trailingAnchor, constant: -16),
            stack.bottomAnchor.constraint(equalTo: scrollView.contentLayoutGuide.bottomAnchor, constant: -28)
        ])
        data = initial
        if let path = path {
            stack.addArrangedSubview(slxLabel("正在加载…", size: 13, color: SLXColor.textSecondary))
            Task { @MainActor in
                let resp = await SLXAPI.shared.get(path)
                if resp.isOK {
                    self.data = resp.object.merging(initial) { _, new in new }
                    self.render()
                } else {
                    self.stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
                    self.stack.addArrangedSubview(slxLabel(resp.msg.isEmpty ? "加载失败" : resp.msg, size: 14, color: SLXColor.semanticRed))
                }
            }
        } else {
            render()
        }
    }

    private func render() {
        stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        if !initial.isEmpty && path != nil {
            let heroTitle = initial.str("name", initial.str("nameZh", initial.str("title", pageTitle)))
            let hero = UIStackView()
            hero.axis = .vertical
            hero.spacing = 6
            hero.isLayoutMarginsRelativeArrangement = true
            hero.layoutMargins = UIEdgeInsets(top: 18, left: 16, bottom: 18, right: 16)
            hero.slxCard(corner: 18)
            hero.addArrangedSubview(slxLabel(heroTitle, size: 20, weight: .heavy))
            let sub = initial.str("nameEn", initial.str("universityName", initial.str("universityNameZh", "")))
            if !sub.isEmpty { hero.addArrangedSubview(slxLabel(sub, size: 13, color: SLXColor.textSecondary)) }
            stack.addArrangedSubview(hero)
        }
        let fields = fieldsBuilder(data)
        for f in fields where !f.value.isEmpty {
            stack.addArrangedSubview(infoBlock(f.label, f.value))
        }
        if let actionsBuilder = actionsBuilder {
            for a in actionsBuilder(data) {
                let btn = slxButton(a.title, style: a.style)
                btn.addAction(UIAction { [weak self, weak btn] _ in
                    guard let self = self else { return }
                    btn?.isEnabled = false
                    a.handler(self, self.data)
                    DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) { btn?.isEnabled = true }
                }, for: .touchUpInside)
                stack.addArrangedSubview(btn)
            }
        }
    }

    private func infoBlock(_ label: String, _ value: String) -> UIView {
        let card = UIStackView()
        card.axis = .vertical
        card.spacing = 5
        card.isLayoutMarginsRelativeArrangement = true
        card.layoutMargins = UIEdgeInsets(top: 13, left: 14, bottom: 13, right: 14)
        card.slxCard(corner: 14)
        card.addArrangedSubview(slxLabel(label, size: 12, weight: .bold, color: SLXColor.textSecondary))
        card.addArrangedSubview(slxLabel(value, size: 14))
        return card
    }
}

func slxToast(_ vc: UIViewController, _ msg: String, _ title: String = "提示") {
    let alert = UIAlertController(title: title, message: msg, preferredStyle: .alert)
    alert.addAction(UIAlertAction(title: "好的", style: .default))
    vc.present(alert, animated: true)
}

// MARK: - Router (all secondary H5/Android modules)

enum SLXRouter {
    static func push(_ vc: UIViewController, from: UIViewController) {
        if let nav = from.navigationController { nav.pushViewController(vc, animated: true) }
        else if let tab = from.tabBarController, let nav = tab.selectedViewController as? UINavigationController { nav.pushViewController(vc, animated: true) }
    }

    static func open(_ kind: String, from: UIViewController, payload: [String: Any] = [:]) {
        switch kind {
        case "aiTab": selectTab("tab_ai", from: from)
        case "translateTab", "translate": selectTab("tab_translate", from: from)
        case "communityTab", "publish": selectTab("tab_circle", from: from)
        case "college":
            pushList("院校库", "/app/universities?limit=100", "暂无院校数据", from: from, searchable: true) { item in
                SLXListRow(title: item.str("nameZh", "院校"), subtitle: "\(slxCountryName(item.str("country"))) · QS #\(item.int("worldRank"))", body: item.str("nameEn"), badge: item.str("abbreviation"))
            } onSelect: { vc, item in
                SLXRouter.push(UniversityDetailViewController(universityID: item.str("universityId"), fallbackName: item.str("nameZh", "院校详情")), from: vc)
            }
        case "home": selectTab("tab_home", from: from)
        case "messages": push(UINavigationController(rootViewController: MessagesViewController()), from: from)
        case "rankings":
            pushList("排名大全", "/app/ranking-boards?limit=50", "暂无排名数据", from: from) { item in
                SLXListRow(title: item.str("name", "排名榜"), subtitle: "\(item.str("institutionName", "—")) · \(item.int("year")) 年 · \(item.int("universityCount")) 所院校", body: "", badge: item.str("institutionName"))
            } onSelect: { vc, item in
                let boardId = item.str("boardId")
                push(SLXDetailViewController(title: item.str("name", "排名详情"), path: "/app/ranking-boards/\(boardId)", initial: item, fields: { d in
                    var out: [SLXDetailField] = []
                    if let intro = d["intro"] as? [String: Any] { out.append(SLXDetailField(label: "榜单介绍", value: intro.str("introRich"))) }
                    else { out.append(SLXDetailField(label: "榜单介绍", value: d.str("intro"))) }
                    let rows = d.list("items")
                    if !rows.isEmpty {
                        let text = rows.enumerated().map { idx, r in "\(r.int("rankNo", idx + 1)). \(r.str("universityName", "院校"))" }.joined(separator: "\n")
                        out.append(SLXDetailField(label: "院校名次", value: text))
                    }
                    return out
                }), from: vc)
            }
        case "majors":
            pushList("专业库", "/app/majors?limit=100", "暂无专业数据", from: from, searchable: true) { item in
                SLXListRow(title: item.str("nameZh", "专业"), subtitle: item.str("nameEn"), body: "门类：\(item.str("category")) · 学科：\(item.str("discipline"))", badge: item.str("category"))
            } onSelect: { vc, item in
                push(SLXDetailViewController(title: item.str("nameZh", "专业详情"), path: "/app/majors/\(item.str("majorId"))", initial: item, fields: { d in
                    [SLXDetailField(label: "专业定义", value: d.str("definition")), SLXDetailField(label: "细分方向", value: slxDisplay(d["branches"])), SLXDetailField(label: "经典课程", value: slxDisplay(d["classicCourses"])), SLXDetailField(label: "就业方向", value: d.str("employment")), SLXDetailField(label: "职业路径", value: slxDisplay(d["careers"]))]
                }), from: vc)
            }
        case "cases":
            pushList("全球案例", "/app/cases?limit=100", "暂无申请案例", from: from, searchable: true) { item in
                SLXListRow(title: item.str("title", "申请案例"), subtitle: "\(item.str("authorName", "闪友"))\(item.bool("authorCertified") ? " · 认证" : "") · 赞 \(item.int("likeCount"))", body: item.strings("tags").joined(separator: " / "), badge: item.str("admissionStage"))
            } onSelect: { vc, item in
                push(SLXDetailViewController(title: "案例详情", path: "/app/cases/\(item.str("caseId"))", initial: item, fields: { d in
                    [SLXDetailField(label: "录取院校", value: d.str("admissionUniversityName")), SLXDetailField(label: "申请背景", value: "GPA \(d.str("gpa", "—")) · 雅思 \(d.str("ielts", "—"))"), SLXDetailField(label: "申请故事", value: d.str("story")), SLXDetailField(label: "复盘分析", value: d.str("analysis")), SLXDetailField(label: "背景补充", value: slxDisplay(d["background"]))]
                }, actions: { _ in
                    [SLXDetailAction(title: "点赞案例", style: "secondary", handler: { vc, d in
                        Task { @MainActor in
                            let r = await SLXAPI.shared.put("/app/cases/\(d.str("caseId"))/like", [:])
                            slxToast(vc, r.isOK ? "已点赞" : (r.msg.isEmpty ? "操作失败" : r.msg))
                        }
                    })]
                }), from: vc)
            }
        case "lectures":
            pushList("科研讲座", "/app/lectures?limit=100", "暂无科研讲座", from: from, searchable: true) { item in
                SLXListRow(title: item.str("title", "讲座"), subtitle: "时长 \(item.int("durationSeconds") / 60) 分钟 · 播放 \(item.int("viewCount"))", body: "", badge: "科研讲座")
            } onSelect: { vc, item in
                push(SLXDetailViewController(title: "讲座详情", path: "/app/lectures/\(item.str("lectureId"))", initial: item, fields: { d in
                    [SLXDetailField(label: "讲座介绍", value: d.str("intro")), SLXDetailField(label: "关联院校", value: d.list("relatedUniversities").map { $0.str("nameZh") }.joined(separator: "、")), SLXDetailField(label: "关联名师", value: d.list("relatedTeachers").map { $0.str("name") }.joined(separator: "、"))]
                }, actions: { _ in
                    [SLXDetailAction(title: "记录学习进度", style: "primary", handler: { vc, d in
                        let secs = max(1, d.int("durationSeconds") / 10)
                        Task { @MainActor in
                            let r = await SLXAPI.shared.put("/app/lectures/\(d.str("lectureId"))/progress", ["progressSeconds": secs])
                            slxToast(vc, r.isOK ? "已记录学习进度 \(secs) 秒" : (r.msg.isEmpty ? "记录失败" : r.msg))
                        }
                    })]
                }), from: vc)
            }
        case "solutions":
            pushList("服务方案", "/app/service-plans?limit=50", "暂无服务方案", from: from) { item in
                SLXListRow(title: item.str("name", "服务方案"), subtitle: "\(slxCountryName(item.str("country"))) · \(item.str("priceRange", "价格咨询"))", body: item.strings("services").joined(separator: " / "), badge: item.str("stage"))
            } onSelect: { vc, item in
                push(SLXDetailViewController(title: "服务方案", path: "/app/service-plans/\(item.str("planId"))", initial: item, fields: { d in
                    [SLXDetailField(label: "适用人群", value: d.str("audienceDetail", d.str("audience"))), SLXDetailField(label: "服务内容", value: slxDisplay(d["includedServices"])), SLXDetailField(label: "方案介绍", value: d.str("intro")), SLXDetailField(label: "价格区间", value: d.str("priceRange"))]
                }), from: vc)
            }
        case "projects":
            pushList("招生项目", "/app/enrollment-projects?limit=100", "暂无招生项目", from: from, searchable: true) { item in
                SLXListRow(title: item.str("name", "招生项目"), subtitle: "\(item.str("universityNameZh", "—")) · \(item.str("duration", "—"))", body: slxDisplay(item["tuition"]), badge: item.strings("tags").first ?? "项目")
            } onSelect: { vc, item in
                push(SLXDetailViewController(title: "项目详情", path: "/app/enrollment-projects/\(item.str("projectId"))", initial: item, fields: { d in
                    [SLXDetailField(label: "院校", value: d.str("universityNameZh") + " " + d.str("universityNameEn")), SLXDetailField(label: "学制", value: d.str("duration")), SLXDetailField(label: "学费", value: slxDisplay(d["tuition"])), SLXDetailField(label: "申请截止", value: d.str("applicationDeadline")), SLXDetailField(label: "专业介绍", value: d.str("majorIntro")), SLXDetailField(label: "总花费", value: slxDisplay(d["totalCost"]))]
                }), from: vc)
            }
        case "credit":
            pushList("学分转化", "/app/credit-transfer/projects?limit=50", "暂无学分转化项目", from: from, searchable: true) { item in
                SLXListRow(title: item.str("name", "学分转化项目"), subtitle: "\(item.str("universityName", "—")) · \(slxCountryName(item.str("country")))", body: "服务费：\(slxDisplay(item["serviceFee"]))", badge: item.str("ownership") == "PUBLIC" ? "公立" : "合作")
            } onSelect: { vc, item in
                push(SLXDetailViewController(title: "学分转化项目", path: "/app/credit-transfer/projects/\(item.str("projectId"))", initial: item, fields: { d in
                    [SLXDetailField(label: "院校", value: d.str("universityName")), SLXDetailField(label: "项目介绍", value: d.str("intro")), SLXDetailField(label: "服务费", value: slxDisplay(d["serviceFee"])), SLXDetailField(label: "国家/地区", value: slxCountryName(d.str("country")))]
                }), from: vc)
            }
        case "teachers":
            pushList("名师咨询", "/app/teachers?limit=100", "暂无入驻名师", from: from, searchable: true) { item in
                SLXListRow(title: item.str("name", "名师") + (item.bool("verified") ? " · 认证" : ""), subtitle: "\(item.str("city", "—")) · 粉丝 \(item.int("followerCount"))", body: "擅长：\(item.strings("expertiseBusiness").joined(separator: "、"))", badge: item.strings("tags").first ?? "名师")
            } onSelect: { vc, item in push(TeacherDetailViewController(teacher: item), from: vc) }
        case "rate":
            push(RateTestViewController(), from: from)
        case "mall":
            push(MallViewController(), from: from)
        case "orders":
            push(OrdersViewController(), from: from)
        case "appointments":
            push(AppointmentsViewController(), from: from)
        case "follows":
            pushList("我的关注", "/app/me/follows?limit=100", "还没有关注任何人", from: from) { item in
                SLXListRow(title: item.str("nickname", "闪友"), subtitle: slxIdentityName(item.str("identity")), body: item.str("bio"), badge: "已关注")
            } onSelect: { vc, item in push(SLXDetailViewController(title: item.str("nickname", "闪友"), path: "/app/users/\(item.str("userId"))", initial: item, fields: { d in
                [SLXDetailField(label: "简介", value: d.str("bio")), SLXDetailField(label: "身份", value: slxIdentityName(d.str("identity"))), SLXDetailField(label: "粉丝", value: "\(d.int("followerCount"))"), SLXDetailField(label: "关注", value: "\(d.int("followingCount"))")]
            }), from: vc) }
        case "coupons":
            pushList("我的优惠券", "/app/coupons?limit=50", "暂无优惠券", from: from) { item in
                SLXListRow(title: item.str("name", "优惠券"), subtitle: "面值 \(item.str("faceValue", item.dbl("faceValue").description)) 元 · 满 \(item.str("threshold", "0")) 可用", body: "有效期至 \(slxDateShort(item.str("validEnd")))", badge: slxStatusName(item.str("status")))
            } onSelect: { vc, _ in slxToast(vc, "优惠券信息已加载") }
        case "points":
            push(PointsViewController(), from: from)
        case "remit":
            push(RemitViewController(), from: from)
        case "favorites":
            pushList("我的收藏", "/app/me/collections?limit=100", "还没有收藏", from: from) { item in
                SLXListRow(title: item.str("title", item.str("targetTitle", item.str("nameZh", "收藏"))), subtitle: "收藏于 \(slxDateShort(item.str("createdAt")))", body: "", badge: item.str("kind"))
            } onSelect: { vc, item in
                let targetId = item.str("targetId", item.str("universityId"))
                if !targetId.isEmpty { push(UniversityDetailViewController(universityID: targetId, fallbackName: item.str("title", "院校详情")), from: vc) }
            }
        case "schoolList":
            pushList("我的选校", "/app/me/school-list?limit=100", "还没有选校方案", from: from) { item in
                SLXListRow(title: item.str("universityName", item.str("nameZh", "院校")), subtitle: "批次/优先级：\(item.str("priority", item.str("tier", "—")))", body: "加入于 \(slxDateShort(item.str("createdAt")))", badge: "选校")
            } onSelect: { vc, item in
                let uid = item.str("universityId")
                if !uid.isEmpty { push(UniversityDetailViewController(universityID: uid, fallbackName: item.str("universityName", "院校详情")), from: vc) }
            }
        case "otherTest":
            pushList("其他测评", "/app/other-tests?limit=50", "暂无测评", from: from) { item in
                SLXListRow(title: item.str("name", "测评"), subtitle: item.str("description"), body: "", badge: item.bool("enabled", true) ? "可参与" : "已停用")
            } onSelect: { vc, item in
                push(SLXDetailViewController(title: item.str("name", "测评详情"), fields: { _ in
                    [SLXDetailField(label: "测评说明", value: item.str("description")), SLXDetailField(label: "参与状态", value: item.bool("enabled", true) ? "开放中" : "已停用")]
                }, actions: { _ in
                    [SLXDetailAction(title: "开始测评", style: "primary", handler: { vc, _ in
                        Task { @MainActor in
                            let r = await SLXAPI.shared.get("/app/other-tests/\(item.str("testId"))/questions")
                            if r.isOK { slxToast(vc, "已加载 \(r.items.count) 道测评题目，可在 H5 端完成作答") } else { slxToast(vc, r.msg.isEmpty ? "加载失败" : r.msg) }
                        }
                    })]
                }), from: vc)
            }
        case "cert":
            push(CertViewController(), from: from)
        case "profile":
            push(ProfileEditViewController(), from: from)
        case "leagues":
            pushList("大学联盟", "/app/leagues?limit=50", "暂无联盟数据", from: from) { item in
                SLXListRow(title: item.str("nameZh", "联盟"), subtitle: item.str("nameEn"), body: item.str("intro"), badge: "\(item.int("memberCount")) 所")
            } onSelect: { vc, item in
                push(SLXDetailViewController(title: item.str("nameZh", "联盟详情"), path: "/app/leagues/\(item.str("leagueId"))", initial: item, fields: { d in
                    [SLXDetailField(label: "联盟介绍", value: d.str("intro")), SLXDetailField(label: "成员院校", value: d.list("universities").map { $0.str("nameZh") }.joined(separator: "、"))]
                }), from: vc)
            }
        case "publishPage":
            push(UINavigationController(rootViewController: PublishViewController()), from: from)
        case "search":
            pushList("搜索", "/app/search?keyword=留学&limit=50", "暂无搜索结果", from: from, searchable: false) { item in
                SLXListRow(title: item.str("title", item.str("name", "结果")), subtitle: item.str("type", "内容"), body: item.str("summary"), badge: "")
            } onSelect: { vc, item in slxToast(vc, item.str("title", item.str("name", "已选择"))) }
        default:
            slxToast(from, "功能入口：\(kind)")
        }
    }

    static func selectTab(_ id: String, from: UIViewController) {
        var cursor: UIViewController? = from
        while let c = cursor {
            if let tab = c as? MainTabBarController { tab.selectTab(id); return }
            cursor = c.parent ?? c.presentingViewController
        }
    }

    private static func pushList(_ title: String, _ path: String, _ empty: String, from: UIViewController, searchable: Bool = false, map: @escaping ([String: Any]) -> SLXListRow, onSelect: @escaping (UIViewController, [String: Any]) -> Void) {
        let vc = SLXListViewController(config: SLXListConfig(title: title, path: path, emptyText: empty, searchable: searchable, map: map, onSelect: onSelect))
        if from is MainTabBarController || from.navigationController == nil {
            // tab 级页面从根导航推入
            push(vc, from: from)
        } else {
            from.navigationController?.pushViewController(vc, animated: true)
        }
    }
}
