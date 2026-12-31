import UIKit

final class MainTabBarController: UITabBarController {
    private var tabIDs: [String] = []
    private var builtIdentity = ""

    override func viewDidLoad() {
        super.viewDidLoad()
        tabBar.backgroundColor = SLXColor.bgPrimary
        tabBar.tintColor = SLXColor.brandBlack
        tabBar.unselectedItemTintColor = SLXColor.textTertiary
        buildTabs(for: "STUDENT")
        refreshIdentity()
    }

    func refreshIdentity() {
        Task { @MainActor in
            let boot = await SLXAPI.shared.get("/app/bootstrap")
            guard boot.isOK else { return }
            let identity = boot.object.dict("user").str("identity", "STUDENT")
            let teacher = identity == "EDUCATOR" || identity == "TEACHER"
            let key = teacher ? "EDUCATOR" : "STUDENT"
            if key != self.builtIdentity { self.buildTabs(for: key) }
        }
    }

    private func buildTabs(for identity: String) {
        builtIdentity = identity
        let isTeacher = identity == "EDUCATOR"
        var controllers: [UIViewController] = []
        if isTeacher {
            controllers = [
                wrap(CommunityViewController(), title: "圈子", symbol: "bubble.left.and.bubble.right.fill", id: "tab_circle"),
                wrap(AIChatViewController(), title: "AI小闪", symbol: "sparkles", id: "tab_ai"),
                wrap(TeacherStudentsViewController(), title: "我的学生", symbol: "person.2.fill", id: "tab_students"),
                wrap(MeViewController(), title: "我的", symbol: "person.fill", id: "tab_me")
            ]
        } else {
            controllers = [
                wrap(HomeViewController(), title: "首页", symbol: "house.fill", id: "tab_home"),
                wrap(AIChatViewController(), title: "AI小闪", symbol: "sparkles", id: "tab_ai"),
                wrap(CommunityViewController(), title: "圈子", symbol: "bubble.left.and.bubble.right.fill", id: "tab_circle"),
                wrap(TranslateViewController(), title: "翻译", symbol: "character.book.closed.fill", id: "tab_translate"),
                wrap(MeViewController(), title: "我的", symbol: "person.fill", id: "tab_me")
            ]
        }
        viewControllers = controllers
        tabIDs = controllers.compactMap { $0.tabBarItem.accessibilityIdentifier }
    }

    func selectTab(_ id: String) {
        if let idx = tabIDs.firstIndex(of: id), idx < (viewControllers?.count ?? 0) {
            selectedIndex = idx
        }
    }

    private func wrap(_ vc: UIViewController, title: String, symbol: String, id: String) -> UINavigationController {
        let nav = UINavigationController(rootViewController: vc)
        nav.tabBarItem.title = title
        nav.tabBarItem.accessibilityIdentifier = id
        if #available(iOS 13.0, *) {
            nav.tabBarItem.image = UIImage(systemName: symbol)
        }
        let appearance = UINavigationBarAppearance()
        appearance.configureWithOpaqueBackground()
        appearance.backgroundColor = SLXColor.bgPrimary
        appearance.shadowColor = SLXColor.borderDefault
        appearance.titleTextAttributes = [.foregroundColor: SLXColor.textPrimary, .font: UIFont.systemFont(ofSize: 17, weight: .semibold)]
        nav.navigationBar.standardAppearance = appearance
        nav.navigationBar.scrollEdgeAppearance = appearance
        return nav
    }
}

final class TeacherStudentsViewController: UIViewController {
    private let scrollView = UIScrollView()
    private let stack = UIStackView()
    private var loading = false

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "我的学生"
        view.backgroundColor = SLXColor.bgPage
        navigationItem.rightBarButtonItem = UIBarButtonItem(title: "刷新", style: .plain, target: self, action: #selector(load))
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
        load()
    }

    @objc private func load() {
        if loading { return }
        loading = true
        stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        stack.addArrangedSubview(slxLabel("加载中…", size: 13, color: SLXColor.textSecondary))
        Task { @MainActor in
            async let ovR = SLXAPI.shared.get("/app/teacher/overview")
            async let listR = SLXAPI.shared.get("/app/teacher/students?limit=50")
            let ov = await ovR
            let list = await listR
            self.loading = false
            self.stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
            guard list.isOK else {
                self.stack.addArrangedSubview(slxLabel(list.msg.isEmpty ? "加载失败" : list.msg, size: 14, color: SLXColor.semanticRed))
                return
            }
            if ov.isOK {
                let stat = UIStackView()
                stat.axis = .horizontal
                stat.spacing = 10
                stat.distribution = .fillEqually
                for (v, l) in [("\(ov.object.int("pendingStudentCount"))", "待处理"), ("\(ov.object.int("offerCount"))", "Offer 案例"), (ov.object.bool("profileCompleted") ? "已完善" : "待完善", "资料状态")] {
                    let box = UIStackView(arrangedSubviews: [slxLabel(v, size: 19, weight: .heavy), slxLabel(l, size: 11, color: SLXColor.textSecondary)])
                    box.axis = .vertical
                    box.alignment = .center
                    box.spacing = 4
                    box.isLayoutMarginsRelativeArrangement = true
                    box.layoutMargins = UIEdgeInsets(top: 14, left: 6, bottom: 14, right: 6)
                    box.slxCard(corner: 14)
                    stat.addArrangedSubview(box)
                }
                self.stack.addArrangedSubview(stat)
            }
            if list.items.isEmpty {
                self.stack.addArrangedSubview(slxLabel("暂无学生，学生预约后会显示在这里。", size: 13, color: SLXColor.textSecondary))
                return
            }
            for s in list.items {
                let card = UIStackView()
                card.axis = .vertical
                card.spacing = 6
                card.isLayoutMarginsRelativeArrangement = true
                card.layoutMargins = UIEdgeInsets(top: 14, left: 14, bottom: 14, right: 14)
                card.slxCard(corner: 14)
                card.addArrangedSubview(slxLabel("\(s.str("studentName", "学生")) · \(slxStatusName(s.str("status")))", size: 15, weight: .bold))
                card.addArrangedSubview(slxLabel("预约号 \(s.str("appointmentId")) · 期望咨询 \(slxDateShort(s.str("expectedConsultAt")))", size: 12, color: SLXColor.textSecondary))
                let form = s.dict("form")
                let detail = [form.str("grade"), form.str("major"), form.str("targetCountries")].filter { !$0.isEmpty }.joined(separator: " · ")
                if !detail.isEmpty { card.addArrangedSubview(slxLabel(detail, size: 13)) }
                let aid = s.str("appointmentId")
                let status = s.str("status")
                let row = UIStackView()
                row.axis = .horizontal
                row.spacing = 8
                row.distribution = .fillEqually
                if status == "PENDING" || status == "PENDING_CONFIRM" {
                    let accept = slxButton("接受预约", style: "primary")
                    accept.addAction(UIAction { [weak self] _ in self?.act(aid, "accept", "已接受预约") }, for: .touchUpInside)
                    let reject = slxButton("拒绝", style: "secondary")
                    reject.addAction(UIAction { [weak self] _ in self?.act(aid, "reject", "已拒绝预约") }, for: .touchUpInside)
                    row.addArrangedSubview(accept); row.addArrangedSubview(reject)
                } else if status == "ACCEPTED" {
                    let done = slxButton("完成咨询", style: "primary")
                    done.addAction(UIAction { [weak self] _ in self?.act(aid, "complete", "咨询已完成") }, for: .touchUpInside)
                    row.addArrangedSubview(done)
                }
                if !row.arrangedSubviews.isEmpty { card.addArrangedSubview(row) }
                self.stack.addArrangedSubview(card)
            }
        }
    }

    private func act(_ id: String, _ action: String, _ okText: String) {
        Task { @MainActor in
            var body: [String: Any] = [:]
            if action == "reject" { body["reason"] = "老师排期已满，建议预约其他时段" }
            let r = await SLXAPI.shared.post("/app/teacher/students/\(id)/\(action)", body)
            slxToast(self, r.isOK ? okText : (r.msg.isEmpty ? "操作失败" : r.msg))
            self.load()
        }
    }
}
