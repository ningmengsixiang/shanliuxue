import UIKit

final class MeViewController: UIViewController {
    private let scrollView = UIScrollView()
    private let stack = UIStackView()
    private var loading = false
    private var currentIdentity = ""

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "我的"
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
        stack.spacing = 14
        stack.translatesAutoresizingMaskIntoConstraints = false
        scrollView.addSubview(stack)
        NSLayoutConstraint.activate([
            stack.topAnchor.constraint(equalTo: scrollView.contentLayoutGuide.topAnchor, constant: 16),
            stack.leadingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.leadingAnchor, constant: 16),
            stack.trailingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.trailingAnchor, constant: -16),
            stack.bottomAnchor.constraint(equalTo: scrollView.contentLayoutGuide.bottomAnchor, constant: -30)
        ])
        stack.addArrangedSubview(slxLabel("正在加载个人中心…", size: 14, color: SLXColor.textSecondary))
        load()
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if !stack.arrangedSubviews.isEmpty && !loading { load() }
    }

    @objc private func load() {
        if loading { return }
        loading = true
        Task { @MainActor in
            async let summaryR = SLXAPI.shared.get("/app/me/summary")
            async let favR = SLXAPI.shared.get("/app/me/collections?kind=university&limit=20")
            async let schoolR = SLXAPI.shared.get("/app/me/school-list")
            async let orderR = SLXAPI.shared.get("/app/orders?limit=10")
            let summary = await summaryR
            let fav = await favR
            let school = await schoolR
            let orders = await orderR
            self.loading = false
            guard summary.isOK else {
                self.stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
                self.stack.addArrangedSubview(slxLabel(summary.msg.isEmpty ? "个人信息加载失败" : summary.msg, size: 14, color: SLXColor.semanticRed))
                let retry = slxButton("重新加载", style: "secondary")
                retry.addTarget(self, action: #selector(self.load), for: .touchUpInside)
                self.stack.addArrangedSubview(retry)
                return
            }
            self.render(summary: summary.object, favorites: fav.items, schoolList: school.items, orders: orders.items)
        }
    }

    private func render(summary: [String: Any], favorites: [[String: Any]], schoolList: [[String: Any]], orders: [[String: Any]]) {
        stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        let user = summary.dict("user")
        currentIdentity = user.str("identity")

        let hero = UIStackView()
        hero.axis = .vertical
        hero.spacing = 8
        hero.isLayoutMarginsRelativeArrangement = true
        hero.layoutMargins = UIEdgeInsets(top: 20, left: 18, bottom: 20, right: 18)
        hero.backgroundColor = SLXColor.brandYellow
        hero.layer.cornerRadius = 20
        hero.addArrangedSubview(slxLabel(user.str("nickname", "闪友"), size: 24, weight: .heavy))
        hero.addArrangedSubview(slxLabel("\(user.str("phoneMasked", SLXSession.phone)) · \(slxIdentityName(currentIdentity))", size: 13, color: SLXColor.textSecondary))
        hero.addArrangedSubview(slxLabel("学生实名：\(slxStatusName(user.str("studentCertStatus")))　教师认证：\(slxStatusName(user.str("teacherCertStatus")))", size: 12, weight: .semibold))
        if !user.str("bio").isEmpty {
            hero.addArrangedSubview(slxLabel(user.str("bio"), size: 13, color: SLXColor.textSecondary))
        }
        stack.addArrangedSubview(hero)

        let stats = UIStackView()
        stats.axis = .horizontal
        stats.spacing = 10
        stats.distribution = .fillEqually
        let points = summary.dict("points")
        stats.addArrangedSubview(statCard("\(points.int("available", points.int("balance", user.int("pointsBalance"))))", "可用积分"))
        stats.addArrangedSubview(statCard("\(summary.int("unreadCount"))", "未读消息"))
        stats.addArrangedSubview(statCard("\(user.int("followerCount"))", "我的粉丝"))
        stack.addArrangedSubview(stats)

        let actions = UIStackView()
        actions.axis = .horizontal
        actions.spacing = 10
        actions.distribution = .fillEqually
        let switchBtn = slxButton("切换身份", style: "secondary")
        switchBtn.addTarget(self, action: #selector(switchIdentity), for: .touchUpInside)
        let logoutBtn = slxButton("退出登录", style: "primary")
        logoutBtn.addTarget(self, action: #selector(logout), for: .touchUpInside)
        actions.addArrangedSubview(switchBtn)
        actions.addArrangedSubview(logoutBtn)
        stack.addArrangedSubview(actions)

        stack.addArrangedSubview(sectionHeader("我的服务"))
        let menu: [(String, String)] = [
            ("编辑资料", "profile"), ("学生实名", "cert"), ("消息中心", "messages"), ("咨询记录", "appointments"),
            ("我的积分", "points"), ("我的关注", "follows"), ("我的优惠券", "coupons"), ("留学汇款", "remit"),
            ("服务方案", "solutions"), ("大学联盟", "leagues"), ("其他测评", "otherTest"), ("发布动态", "publishPage")
        ]
        var idx = 0
        while idx < menu.count {
            let row = UIStackView()
            row.axis = .horizontal
            row.spacing = 10
            row.distribution = .fillEqually
            for j in idx..<min(idx + 2, menu.count) {
                let item = menu[j]
                let b = slxButton(item.0, style: "secondary")
                b.titleLabel?.font = .systemFont(ofSize: 14, weight: .semibold)
                b.addAction(UIAction { [weak self] _ in
                    guard let self = self else { return }
                    SLXRouter.open(item.1, from: self)
                }, for: .touchUpInside)
                row.addArrangedSubview(b)
            }
            if row.arrangedSubviews.count == 1 { row.addArrangedSubview(UIView()) }
            stack.addArrangedSubview(row)
            idx += 2
        }
        if currentIdentity == "EDUCATOR" || currentIdentity == "TEACHER" {
            let teachBtn = slxButton("进入老师学生管理", style: "primary")
            teachBtn.addAction(UIAction { [weak self] _ in
                guard let self = self else { return }
                SLXRouter.selectTab("tab_students", from: self)
            }, for: .touchUpInside)
            stack.addArrangedSubview(teachBtn)
        }

        let features = summary.dict("features")
        let featureNames = [("rate_test", "录取率测试"), ("teacher_booking", "名师预约"), ("ai_qa", "AI 问答"), ("community", "社区圈子"), ("other_test", "其他测评"), ("credit_conversion", "学分转换")]
        let featureText = featureNames.map { "\($0.1) \(features.bool($0.0) ? "✓" : "—")" }.joined(separator: "　")
        stack.addArrangedSubview(infoCard("已开通功能", featureText))

        stack.addArrangedSubview(sectionHeader("我的收藏（\(favorites.count)）"))
        if favorites.isEmpty {
            stack.addArrangedSubview(slxLabel("还没有收藏院校，去「院校」看看梦校吧。", size: 13, color: SLXColor.textSecondary))
        } else {
            for f in favorites {
                stack.addArrangedSubview(infoCard(f.str("title", f.str("targetTitle", f.str("nameZh", f.str("targetId", "收藏的院校")))), "类型：院校 · 收藏于 \(slxDateShort(f.str("createdAt")))"))
            }
        }

        stack.addArrangedSubview(sectionHeader("我的选校清单（\(schoolList.count)）"))
        if schoolList.isEmpty {
            stack.addArrangedSubview(slxLabel("还没有选校方案，可在院校详情里「加入选校清单」。", size: 13, color: SLXColor.textSecondary))
        } else {
            for s in schoolList {
                let title = s.str("universityName", s.str("nameZh", s.str("title", "院校")))
                let priority = s.str("priority", s.str("tier", "—"))
                stack.addArrangedSubview(infoCard(title, "批次/优先级：\(priority) · 加入于 \(slxDateShort(s.str("createdAt")))"))
            }
        }

        stack.addArrangedSubview(sectionHeader("我的订单（\(orders.count)）"))
        if orders.isEmpty {
            stack.addArrangedSubview(slxLabel("暂无订单记录。", size: 13, color: SLXColor.textSecondary))
        } else {
            for o in orders {
                stack.addArrangedSubview(infoCard(o.str("goodsPreview", "订单 \(o.str("orderNo"))"), "状态：\(slxStatusName(o.str("status"))) · 金额：\(o.str("payable", "0")) · \(slxDateShort(o.str("createdAt")))"))
            }
        }
    }

    private func statCard(_ value: String, _ label: String) -> UIView {
        let v = UIStackView()
        v.axis = .vertical
        v.spacing = 4
        v.alignment = .center
        v.isLayoutMarginsRelativeArrangement = true
        v.layoutMargins = UIEdgeInsets(top: 14, left: 6, bottom: 14, right: 6)
        v.slxCard(corner: 14)
        v.addArrangedSubview(slxLabel(value, size: 20, weight: .heavy))
        v.addArrangedSubview(slxLabel(label, size: 11, color: SLXColor.textSecondary))
        return v
    }

    private func sectionHeader(_ title: String) -> UIView {
        return slxLabel(title, size: 17, weight: .bold)
    }

    private func infoCard(_ title: String, _ subtitle: String) -> UIView {
        let card = UIStackView()
        card.axis = .vertical
        card.spacing = 4
        card.isLayoutMarginsRelativeArrangement = true
        card.layoutMargins = UIEdgeInsets(top: 13, left: 14, bottom: 13, right: 14)
        card.slxCard(corner: 14)
        card.addArrangedSubview(slxLabel(title, size: 15, weight: .semibold))
        card.addArrangedSubview(slxLabel(subtitle, size: 12, color: SLXColor.textSecondary))
        return card
    }

    @objc private func switchIdentity() {
        let sheet = UIAlertController(title: "切换身份", message: "切换后将按对应身份展示首页和功能", preferredStyle: .actionSheet)
        for (code, name) in [("HIGH_SCHOOL", "高中生"), ("UNDERGRADUATE", "大学生"), ("OVERSEAS_STUDENT", "留学生"), ("EMPLOYED", "在职人员"), ("OTHER", "其他"), ("EDUCATOR", "教育从业者")] {
            if code == currentIdentity { continue }
            sheet.addAction(UIAlertAction(title: name, style: .default) { [weak self] _ in
                self?.applyIdentity(code)
            })
        }
        sheet.addAction(UIAlertAction(title: "取消", style: .cancel))
        if let pop = sheet.popoverPresentationController { pop.sourceView = view; pop.sourceRect = CGRect(x: view.bounds.midX, y: view.bounds.midY, width: 1, height: 1) }
        present(sheet, animated: true)
    }

    private func applyIdentity(_ code: String) {
        Task { @MainActor in
            let resp = await SLXAPI.shared.put("/app/me/identity", ["identity": code, "confirm": true])
            if resp.isOK {
                SLXRoot.showMain()
            } else {
                let alert = UIAlertController(title: "提示", message: resp.msg.isEmpty ? "切换身份失败" : resp.msg, preferredStyle: .alert)
                alert.addAction(UIAlertAction(title: "好的", style: .default))
                self.present(alert, animated: true)
            }
        }
    }

    @objc private func logout() {
        let alert = UIAlertController(title: "退出登录", message: "确定要退出当前账号吗？", preferredStyle: .alert)
        alert.addAction(UIAlertAction(title: "取消", style: .cancel))
        alert.addAction(UIAlertAction(title: "退出", style: .destructive) { _ in
            SLXSession.logout()
            SLXRoot.showLogin()
        })
        present(alert, animated: true)
    }
}
