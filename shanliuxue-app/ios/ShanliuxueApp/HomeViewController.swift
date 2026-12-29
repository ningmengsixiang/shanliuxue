import UIKit

final class HomeViewController: UIViewController {
    private let scrollView = UIScrollView()
    private let stack = UIStackView()
    private let refreshControl = UIRefreshControl()
    private var loading = false

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "首页"
        navigationItem.backButtonTitle = "返回"
        view.backgroundColor = SLXColor.bgPage
        navigationItem.rightBarButtonItem = UIBarButtonItem(title: "刷新", style: .plain, target: self, action: #selector(reload))

        scrollView.translatesAutoresizingMaskIntoConstraints = false
        scrollView.refreshControl = refreshControl
        refreshControl.addTarget(self, action: #selector(reload), for: .valueChanged)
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
            stack.bottomAnchor.constraint(equalTo: scrollView.contentLayoutGuide.bottomAnchor, constant: -24)
        ])
        load()
    }

    @objc private func reload() { load() }

    private func load() {
        guard !loading else { return }
        loading = true
        if stack.arrangedSubviews.isEmpty {
            stack.addArrangedSubview(slxLabel("正在加载首页…", size: 14, color: SLXColor.textSecondary))
        }
        Task { @MainActor in
            defer {
                self.loading = false
                self.refreshControl.endRefreshing()
            }
            async let bootR = SLXAPI.shared.get("/app/bootstrap")
            async let homeR = SLXAPI.shared.get("/app/home")
            let boot = await bootR
            _ = await homeR
            guard boot.isOK else {
                self.renderError(boot.msg.isEmpty ? "首页加载失败" : boot.msg)
                return
            }
            let user = boot.object.dict("user")
            let identity = user.str("identity")
            if identity == "EDUCATOR" {
                async let ovR = SLXAPI.shared.get("/app/teacher/overview")
                async let stuR = SLXAPI.shared.get("/app/teacher/students?limit=20")
                let overview = await ovR
                let students = await stuR
                self.renderTeacher(user: user, overview: overview, students: students)
            } else {
                async let uniR = SLXAPI.shared.get("/app/universities?limit=3")
                async let teacherR = SLXAPI.shared.get("/app/teachers?limit=3")
                async let postR = SLXAPI.shared.get("/app/community/posts?limit=4")
                let uni = await uniR
                let teachers = await teacherR
                let posts = await postR
                self.renderStudent(user: user, boot: boot, unis: uni.items, teachers: teachers.items, posts: posts.items)
            }
        }
    }

    private func clearStack() {
        stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
    }

    private func renderError(_ msg: String) {
        clearStack()
        stack.addArrangedSubview(slxLabel("加载失败", size: 18, weight: .bold))
        stack.addArrangedSubview(slxLabel(msg, size: 13, color: SLXColor.textSecondary))
        let retry = slxButton("重新加载", style: "secondary")
        retry.addTarget(self, action: #selector(reload), for: .touchUpInside)
        stack.addArrangedSubview(retry)
    }

    private func renderStudent(user: [String: Any], boot: SLXResponse, unis: [[String: Any]], teachers: [[String: Any]], posts: [[String: Any]]) {
        clearStack()
        let name = user.str("nickname", "闪友")
        let hero = UIStackView()
        hero.axis = .vertical
        hero.spacing = 8
        hero.isLayoutMarginsRelativeArrangement = true
        hero.layoutMargins = UIEdgeInsets(top: 20, left: 18, bottom: 20, right: 18)
        hero.backgroundColor = SLXColor.brandYellow
        hero.layer.cornerRadius = 20
        hero.addArrangedSubview(slxLabel("你好，\(name)", size: 24, weight: .heavy))
        hero.addArrangedSubview(slxLabel("\(slxIdentityName(user.str("identity"))) · 已实名：\(slxStatusName(user.str("studentCertStatus")))", size: 13, color: SLXColor.textPrimary))
        hero.addArrangedSubview(slxLabel("今天也离梦校更近一步。", size: 13, color: SLXColor.textSecondary))
        stack.addArrangedSubview(hero)

        let stats = UIStackView()
        stats.axis = .horizontal
        stats.spacing = 10
        stats.distribution = .fillEqually
        let unread = boot.object.dict("unread").int("total")
        let points = user.int("pointsBalance")
        stats.addArrangedSubview(statCard("\(unread)", "未读消息"))
        stats.addArrangedSubview(statCard("\(points)", "可用积分"))
        stats.addArrangedSubview(statCard("\(unis.isEmpty ? 0 : 4)", "合作院校"))
        stack.addArrangedSubview(stats)

        let quick = UIStackView()
        quick.axis = .horizontal
        quick.spacing = 10
        quick.distribution = .fillEqually
        let b1 = slxButton("找院校", style: "secondary")
        let b2 = slxButton("看圈子", style: "secondary")
        let b3 = slxButton("消息中心", style: "secondary")
        b1.addTarget(self, action: #selector(goExplore), for: .touchUpInside)
        b2.addTarget(self, action: #selector(goCommunity), for: .touchUpInside)
        b3.addTarget(self, action: #selector(goMessages), for: .touchUpInside)
        quick.addArrangedSubview(b1); quick.addArrangedSubview(b2); quick.addArrangedSubview(b3)
        stack.addArrangedSubview(quick)

        stack.addArrangedSubview(sectionTitle("推荐院校", action: #selector(goExplore)))
        for u in unis {
            let card = makeUniversityCard(u)
            stack.addArrangedSubview(card)
        }
        stack.addArrangedSubview(sectionTitle("名师推荐", action: #selector(goExplore)))
        for t in teachers {
            stack.addArrangedSubview(infoCard(
                title: t.str("name", "名师") + (t.bool("verified") ? " · 认证" : ""),
                subtitle: "\(t.str("city", "—")) · \(t.strings("tags").joined(separator: " / "))",
                body: "擅长：\(t.strings("expertiseBusiness").joined(separator: "、"))"
            ))
        }
        stack.addArrangedSubview(sectionTitle("社区精选", action: #selector(goCommunity)))
        for p in posts {
            stack.addArrangedSubview(infoCard(title: p.str("title", "帖子"), subtitle: "\(p.str("authorName", "闪友")) · 赞 \(p.int("likeCount")) · 评 \(p.int("commentCount"))", body: ""))
        }
    }

    private func renderTeacher(user: [String: Any], overview: SLXResponse, students: SLXResponse) {
        clearStack()
        let hero = UIStackView()
        hero.axis = .vertical
        hero.spacing = 8
        hero.isLayoutMarginsRelativeArrangement = true
        hero.layoutMargins = UIEdgeInsets(top: 20, left: 18, bottom: 20, right: 18)
        hero.backgroundColor = SLXColor.surfaceDark
        hero.layer.cornerRadius = 20
        hero.addArrangedSubview(slxLabel("老师工作台", size: 13, weight: .semibold, color: SLXColor.brandYellow))
        hero.addArrangedSubview(slxLabel("\(user.str("nickname", "老师"))，欢迎回来", size: 24, weight: .heavy, color: .white))
        hero.addArrangedSubview(slxLabel("认证状态：\(slxStatusName(overview.object.str("teacherCertStatus", user.str("teacherCertStatus"))))", size: 13, color: .white.withAlphaComponent(0.75)))
        stack.addArrangedSubview(hero)

        let stats = UIStackView()
        stats.axis = .horizontal
        stats.spacing = 10
        stats.distribution = .fillEqually
        stats.addArrangedSubview(statCard("\(overview.object.int("pendingStudentCount"))", "待处理学生"))
        stats.addArrangedSubview(statCard("\(overview.object.int("offerCount"))", "Offer 案例"))
        stats.addArrangedSubview(statCard(overview.object.bool("profileCompleted") ? "已完善" : "待完善", "资料状态"))
        stack.addArrangedSubview(stats)

        stack.addArrangedSubview(slxLabel("我的学生", size: 18, weight: .bold))
        let items = students.items
        if items.isEmpty {
            stack.addArrangedSubview(slxLabel("暂无学生记录，新的预约会出现在这里。", size: 13, color: SLXColor.textSecondary))
        } else {
            for s in items {
                stack.addArrangedSubview(infoCard(
                    title: s.str("studentName", "学生") + " · " + slxStatusName(s.str("status")),
                    subtitle: "预约号：\(s.str("appointmentId")) · 提交：\(slxDateShort(s.str("submittedAt")))",
                    body: "期望咨询：\(slxDateShort(s.str("expectedConsultAt")))"
                ))
            }
        }
        stack.addArrangedSubview(slxLabel("当前老师端支持查看认证状态、Offer 案例与预约学生。", size: 12, color: SLXColor.textTertiary))
    }

    private func statCard(_ value: String, _ label: String) -> UIView {
        let v = UIStackView()
        v.axis = .vertical
        v.spacing = 4
        v.alignment = .center
        v.isLayoutMarginsRelativeArrangement = true
        v.layoutMargins = UIEdgeInsets(top: 14, left: 6, bottom: 14, right: 6)
        v.slxCard(corner: 14)
        v.addArrangedSubview(slxLabel(value, size: 20, weight: .heavy, color: SLXColor.textPrimary))
        v.addArrangedSubview(slxLabel(label, size: 11, color: SLXColor.textSecondary))
        return v
    }

    private func sectionTitle(_ title: String, action: Selector) -> UIView {
        let row = UIStackView()
        row.axis = .horizontal
        row.alignment = .center
        row.distribution = .equalSpacing
        row.addArrangedSubview(slxLabel(title, size: 18, weight: .bold))
        let more = UIButton(type: .system)
        more.setTitle("查看全部 ›", for: .normal)
        more.setTitleColor(SLXColor.textSecondary, for: .normal)
        more.titleLabel?.font = .systemFont(ofSize: 12)
        more.addTarget(self, action: action, for: .touchUpInside)
        row.addArrangedSubview(more)
        return row
    }

    private func makeUniversityCard(_ u: [String: Any]) -> UIView {
        let card = UIStackView()
        card.axis = .vertical
        card.spacing = 6
        card.isLayoutMarginsRelativeArrangement = true
        card.layoutMargins = UIEdgeInsets(top: 14, left: 14, bottom: 14, right: 14)
        card.slxCard(corner: 14)
        let top = UIStackView()
        top.axis = .horizontal
        top.spacing = 8
        top.alignment = .center
        top.addArrangedSubview(slxLabel(u.str("nameZh", "院校"), size: 16, weight: .bold))
        top.addArrangedSubview(slxLabel("QS #\(u.int("worldRank"))", size: 12, weight: .semibold, color: SLXColor.semanticOrange))
        card.addArrangedSubview(top)
        card.addArrangedSubview(slxLabel("\(slxCountryName(u.str("country"))) · \(u.str("nameEn"))", size: 12, color: SLXColor.textSecondary))
        let btn = UIButton(type: .system)
        btn.setTitle("查看院校详情 ›", for: .normal)
        btn.setTitleColor(SLXColor.textPrimary, for: .normal)
        btn.titleLabel?.font = .systemFont(ofSize: 12, weight: .semibold)
        btn.contentHorizontalAlignment = .left
        btn.addAction(UIAction { [weak self] _ in
            let vc = UniversityDetailViewController(universityID: u.str("universityId"), fallbackName: u.str("nameZh"))
            self?.navigationController?.pushViewController(vc, animated: true)
        }, for: .touchUpInside)
        card.addArrangedSubview(btn)
        return card
    }

    private func infoCard(title: String, subtitle: String, body: String) -> UIView {
        let card = UIStackView()
        card.axis = .vertical
        card.spacing = 5
        card.isLayoutMarginsRelativeArrangement = true
        card.layoutMargins = UIEdgeInsets(top: 14, left: 14, bottom: 14, right: 14)
        card.slxCard(corner: 14)
        card.addArrangedSubview(slxLabel(title, size: 15, weight: .semibold))
        if !subtitle.isEmpty { card.addArrangedSubview(slxLabel(subtitle, size: 12, color: SLXColor.textSecondary)) }
        if !body.isEmpty { card.addArrangedSubview(slxLabel(body, size: 13, color: SLXColor.textPrimary)) }
        return card
    }

    @objc private func goExplore() { tabBarController?.selectedIndex = 1 }
    @objc private func goCommunity() { tabBarController?.selectedIndex = 2 }
    @objc private func goMessages() { tabBarController?.selectedIndex = 3 }
}
