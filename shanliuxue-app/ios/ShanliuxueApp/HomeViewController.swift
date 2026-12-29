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
        hero.spacing = 10
        hero.isLayoutMarginsRelativeArrangement = true
        hero.layoutMargins = UIEdgeInsets(top: 20, left: 18, bottom: 20, right: 18)
        hero.backgroundColor = SLXColor.brandYellow
        hero.layer.cornerRadius = 20
        // 小闪形象统一为小兔子（与 H5 / Android / HarmonyOS 同步，不使用机器人头像）
        let heroRow = UIStackView()
        heroRow.axis = .horizontal
        heroRow.spacing = 12
        heroRow.alignment = .center
        let rabbit = UIImageView(image: slxRabbitAvatar)
        rabbit.contentMode = .scaleAspectFill
        rabbit.layer.cornerRadius = 28
        rabbit.clipsToBounds = true
        rabbit.backgroundColor = SLXColor.brandYellow
        rabbit.translatesAutoresizingMaskIntoConstraints = false
        rabbit.widthAnchor.constraint(equalToConstant: 56).isActive = true
        rabbit.heightAnchor.constraint(equalToConstant: 56).isActive = true
        let heroText = UIStackView()
        heroText.axis = .vertical
        heroText.spacing = 6
        heroText.addArrangedSubview(slxLabel("你好，\(name)", size: 22, weight: .heavy))
        heroText.addArrangedSubview(slxLabel("\(slxIdentityName(user.str("identity"))) · 已实名：\(slxStatusName(user.str("studentCertStatus")))", size: 13, color: SLXColor.textPrimary))
        heroText.addArrangedSubview(slxLabel("小闪小兔陪你一起准备留学。", size: 13, color: SLXColor.textSecondary))
        heroRow.addArrangedSubview(rabbit)
        heroRow.addArrangedSubview(heroText)
        hero.addArrangedSubview(heroRow)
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


// 小闪小兔头像（四端统一的小兔形象；由 H5 assets/xiaoshan-yellow.png 压缩为 112px JPEG 内嵌）
private let slxRabbitAvatar: UIImage? = {
    guard let data = Data(base64Encoded: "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") else { return nil }
    return UIImage(data: data)
}()
