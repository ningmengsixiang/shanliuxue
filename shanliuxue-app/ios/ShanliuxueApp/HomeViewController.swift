import UIKit

final class HomeViewController: UIViewController {
    private let scrollView = UIScrollView()
    private let refreshControl = UIRefreshControl()
    private let rootStack = UIStackView()
    private let contentStack = UIStackView()
    private let sheet = UIView()
    private let heroView = UIView()
    private let bubbleTitle = slxLabel("你好，闪友", size: 15, weight: .heavy, lines: 1)
    private let bubbleSub = slxLabel("我是小闪，你的留学 AI 伙伴", size: 11, color: SLXColor.textSecondary, lines: 2)
    private var loading = false

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "首页"
        navigationItem.backButtonTitle = "返回"
        view.backgroundColor = SLXColor.bgPage
        navigationItem.rightBarButtonItems = [
            UIBarButtonItem(title: "刷新", style: .plain, target: self, action: #selector(reload)),
            UIBarButtonItem(title: "消息", style: .plain, target: self, action: #selector(goMessages))
        ]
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
        rootStack.axis = .vertical
        rootStack.spacing = 0
        rootStack.translatesAutoresizingMaskIntoConstraints = false
        scrollView.addSubview(rootStack)
        NSLayoutConstraint.activate([
            rootStack.topAnchor.constraint(equalTo: scrollView.contentLayoutGuide.topAnchor),
            rootStack.leadingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.leadingAnchor),
            rootStack.trailingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.trailingAnchor),
            rootStack.bottomAnchor.constraint(equalTo: scrollView.contentLayoutGuide.bottomAnchor)
        ])
        rootStack.addArrangedSubview(slxLabel("正在加载首页…", size: 14, color: SLXColor.textSecondary))
        load()
    }

    @objc private func reload() { load() }
    @objc private func goMessages() { navigationController?.pushViewController(MessagesViewController(), animated: true) }

    private func load() {
        guard !loading else { return }
        loading = true
        Task { @MainActor in
            defer {
                self.loading = false
                self.refreshControl.endRefreshing()
            }
            let boot = await SLXAPI.shared.get("/app/bootstrap")
            guard boot.isOK else {
                self.renderError(boot.msg.isEmpty ? "首页加载失败" : boot.msg)
                return
            }
            let user = boot.object.dict("user")
            if user.str("identity") == "EDUCATOR" {
                async let ovR = SLXAPI.shared.get("/app/teacher/overview")
                async let stuR = SLXAPI.shared.get("/app/teacher/students?limit=20")
                self.renderTeacher(user: user, overview: await ovR, students: await stuR)
            } else {
                async let uniR = SLXAPI.shared.get("/app/universities?limit=3")
                async let boardR = SLXAPI.shared.get("/app/ranking-boards?limit=3")
                async let caseR = SLXAPI.shared.get("/app/cases?limit=3")
                async let lectureR = SLXAPI.shared.get("/app/lectures?limit=4")
                self.renderStudent(user: user, boot: boot, unis: await uniR.items, boards: await boardR.items, cases: await caseR.items, lectures: await lectureR.items)
            }
        }
    }

    private func clearRoot() {
        rootStack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        contentStack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        sheet.subviews.forEach { $0.removeFromSuperview() }
    }

    private func renderError(_ msg: String) {
        clearRoot()
        let box = UIStackView(arrangedSubviews: [slxLabel("加载失败", size: 18, weight: .bold), slxLabel(msg, size: 13, color: SLXColor.textSecondary)])
        box.axis = .vertical
        box.spacing = 8
        box.isLayoutArrangedMargins(top: 30, left: 16, bottom: 20, right: 16)
        let retry = slxButton("重新加载", style: "secondary")
        retry.addTarget(self, action: #selector(reload), for: .touchUpInside)
        box.addArrangedSubview(retry)
        rootStack.addArrangedSubview(box)
    }

    // MARK: - Student home (design draft 2-1-1 aligned)

    private func renderStudent(user: [String: Any], boot: SLXResponse, unis: [[String: Any]], boards: [[String: Any]], cases: [[String: Any]], lectures: [[String: Any]]) {
        clearRoot()
        let name = user.str("nickname", "闪友")
        bubbleTitle.text = "你好，\(name) 👋"
        bubbleSub.text = "我是小闪，你的留学 AI 伙伴，选校/文书/申请都可以问我。"

        heroView.subviews.forEach { $0.removeFromSuperview() }
        heroView.backgroundColor = SLXColor.brandYellow
        heroView.translatesAutoresizingMaskIntoConstraints = false
        heroView.heightAnchor.constraint(equalToConstant: 174).isActive = true
        let gif = UIImageView(image: slxAnimatedImage(named: "xiaoshan_peek") ?? UIImage(named: "xiaoshan_avatar"))
        gif.contentMode = .scaleAspectFit
        gif.translatesAutoresizingMaskIntoConstraints = false
        heroView.addSubview(gif)
        NSLayoutConstraint.activate([
            gif.leadingAnchor.constraint(equalTo: heroView.leadingAnchor, constant: 4),
            gif.bottomAnchor.constraint(equalTo: heroView.bottomAnchor, constant: -2),
            gif.widthAnchor.constraint(equalToConstant: 160),
            gif.heightAnchor.constraint(equalToConstant: 104)
        ])
        let bubble = UIView()
        bubble.backgroundColor = .white
        bubble.layer.cornerRadius = 16
        bubble.layer.shadowColor = UIColor.black.cgColor
        bubble.layer.shadowOpacity = 0.06
        bubble.layer.shadowRadius = 8
        bubble.layer.shadowOffset = CGSize(width: 0, height: 2)
        bubble.translatesAutoresizingMaskIntoConstraints = false
        heroView.addSubview(bubble)
        let bubbleStack = UIStackView(arrangedSubviews: [bubbleTitle, bubbleSub])
        bubbleStack.axis = .vertical
        bubbleStack.spacing = 4
        bubbleStack.translatesAutoresizingMaskIntoConstraints = false
        bubble.addSubview(bubbleStack)
        NSLayoutConstraint.activate([
            bubble.leadingAnchor.constraint(equalTo: heroView.leadingAnchor, constant: 124),
            bubble.trailingAnchor.constraint(equalTo: heroView.trailingAnchor, constant: -10),
            bubble.topAnchor.constraint(equalTo: heroView.topAnchor, constant: 58),
            bubble.heightAnchor.constraint(equalToConstant: 80),
            bubbleStack.topAnchor.constraint(equalTo: bubble.topAnchor, constant: 10),
            bubbleStack.leadingAnchor.constraint(equalTo: bubble.leadingAnchor, constant: 12),
            bubbleStack.trailingAnchor.constraint(equalTo: bubble.trailingAnchor, constant: -10)
        ])
        bubble.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(goAI)))
        rootStack.addArrangedSubview(heroView)

        sheet.backgroundColor = SLXColor.bgPage
        sheet.layer.cornerRadius = 20
        sheet.layer.maskedCorners = [.layerMinXMinYCorner, .layerMaxXMinYCorner]
        sheet.translatesAutoresizingMaskIntoConstraints = false
        contentStack.axis = .vertical
        contentStack.spacing = 14
        contentStack.translatesAutoresizingMaskIntoConstraints = false
        sheet.addSubview(contentStack)
        NSLayoutConstraint.activate([
            contentStack.topAnchor.constraint(equalTo: sheet.topAnchor, constant: 20),
            contentStack.leadingAnchor.constraint(equalTo: sheet.leadingAnchor, constant: 16),
            contentStack.trailingAnchor.constraint(equalTo: sheet.trailingAnchor, constant: -16),
            contentStack.bottomAnchor.constraint(equalTo: sheet.bottomAnchor, constant: -24)
        ])
        let overlap = UIView()
        overlap.translatesAutoresizingMaskIntoConstraints = false
        overlap.addSubview(sheet)
        NSLayoutConstraint.activate([
            sheet.topAnchor.constraint(equalTo: overlap.topAnchor),
            sheet.leadingAnchor.constraint(equalTo: overlap.leadingAnchor),
            sheet.trailingAnchor.constraint(equalTo: overlap.trailingAnchor),
            sheet.bottomAnchor.constraint(equalTo: overlap.bottomAnchor)
        ])
        rootStack.setCustomSpacing(-20, after: heroView)
        rootStack.addArrangedSubview(overlap)

        let cardsRow = UIStackView()
        cardsRow.axis = .horizontal
        cardsRow.spacing = 10
        cardsRow.distribution = .fillEqually
        cardsRow.addArrangedSubview(bigCard(title: "院校库", subtitle: "Precision college\nrecommendation", dark: false, action: #selector(goExplore)))
        cardsRow.addArrangedSubview(bigCard(title: "学分转化", subtitle: "AI intelligent\ncredit evaluation", dark: true, action: #selector(goCredit)))
        contentStack.addArrangedSubview(cardsRow)

        let grid = UIStackView()
        grid.axis = .horizontal
        grid.spacing = 6
        grid.distribution = .fillEqually
        let gridItems: [(String, String, Selector)] = [
            ("doc.text.magnifyingglass", "录取率测试", #selector(goRate)),
            ("globe.asia.australia.fill", "全球案例", #selector(goCases)),
            ("mic.fill", "科研讲座", #selector(goLectures)),
            ("person.2.fill", "名师咨询", #selector(goTeachers)),
            ("bag.fill", "留学商城", #selector(goMall))
        ]
        for item in gridItems { grid.addArrangedSubview(gridButton(item.0, item.1, item.2)) }
        contentStack.addArrangedSubview(grid)

        let banner = UIStackView()
        banner.axis = .vertical
        banner.spacing = 4
        banner.isLayoutMarginsRelativeArrangement = true
        banner.layoutMargins = UIEdgeInsets(top: 14, left: 16, bottom: 14, right: 16)
        banner.backgroundColor = SLXColor.surfaceDark
        banner.layer.cornerRadius = 16
        banner.addArrangedSubview(slxLabel("2026 申请季 · 科研与申请公开课", size: 15, weight: .bold, color: SLXColor.brandYellow))
        banner.addArrangedSubview(slxLabel("名校导师带你拆解选校、文书与背景提升", size: 12, color: .white.withAlphaComponent(0.8)))
        banner.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(goLectures)))
        contentStack.addArrangedSubview(banner)

        contentStack.addArrangedSubview(sectionTitle("热门排名", action: #selector(goRankings)))
        if boards.isEmpty { contentStack.addArrangedSubview(emptyHint("暂无排名数据，下拉刷新试试")) }
        for b in boards { contentStack.addArrangedSubview(rankingCard(b)) }

        contentStack.addArrangedSubview(sectionTitle("热门院校", action: #selector(goExplore)))
        for u in unis { contentStack.addArrangedSubview(universityCard(u)) }

        contentStack.addArrangedSubview(sectionTitle("推荐案例", action: #selector(goCases)))
        if cases.isEmpty { contentStack.addArrangedSubview(emptyHint("暂无申请案例")) }
        for c in cases.prefix(2) {
            let card = infoCard(title: c.str("title", "申请案例"), subtitle: "\(c.str("authorName", "闪友")) · 赞 \(c.int("likeCount"))", body: c.strings("tags").joined(separator: " / "))
            card.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(goCases)))
            contentStack.addArrangedSubview(card)
        }

        contentStack.addArrangedSubview(sectionTitle("科研讲座", action: #selector(goLectures)))
        if lectures.isEmpty { contentStack.addArrangedSubview(emptyHint("暂无科研讲座")) }
        for l in lectures.prefix(3) {
            let card = infoCard(title: l.str("title", "科研讲座"), subtitle: "时长 \(l.int("durationSeconds") / 60) 分钟 · 播放 \(l.int("viewCount"))", body: "")
            card.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(goLectures)))
            contentStack.addArrangedSubview(card)
        }
    }

    private func bigCard(title: String, subtitle: String, dark: Bool, action: Selector) -> UIView {
        let card = UIView()
        card.backgroundColor = dark ? SLXColor.surfaceDark : .white
        card.layer.cornerRadius = 16
        card.layer.shadowColor = UIColor.black.cgColor
        card.layer.shadowOpacity = 0.05
        card.layer.shadowRadius = 8
        card.layer.shadowOffset = CGSize(width: 0, height: 3)
        card.heightAnchor.constraint(equalToConstant: 96).isActive = true
        let stack = UIStackView(arrangedSubviews: [
            slxLabel(title, size: 16, weight: .heavy, color: dark ? SLXColor.brandYellow : SLXColor.textPrimary),
            slxLabel(subtitle, size: 10, color: dark ? .white.withAlphaComponent(0.72) : SLXColor.textTertiary)
        ])
        stack.axis = .vertical
        stack.spacing = 6
        stack.translatesAutoresizingMaskIntoConstraints = false
        card.addSubview(stack)
        let icon = UIImageView(image: UIImage(systemName: dark ? "arrow.left.arrow.right.circle.fill" : "building.columns.fill"))
        icon.tintColor = dark ? SLXColor.brandYellow : SLXColor.brandBlack
        icon.contentMode = .scaleAspectFit
        icon.translatesAutoresizingMaskIntoConstraints = false
        card.addSubview(icon)
        NSLayoutConstraint.activate([
            stack.topAnchor.constraint(equalTo: card.topAnchor, constant: 16),
            stack.leadingAnchor.constraint(equalTo: card.leadingAnchor, constant: 14),
            stack.trailingAnchor.constraint(lessThanOrEqualTo: icon.leadingAnchor, constant: -4),
            icon.trailingAnchor.constraint(equalTo: card.trailingAnchor, constant: -12),
            icon.bottomAnchor.constraint(equalTo: card.bottomAnchor, constant: -12),
            icon.widthAnchor.constraint(equalToConstant: 38),
            icon.heightAnchor.constraint(equalToConstant: 38)
        ])
        card.addGestureRecognizer(UITapGestureRecognizer(target: self, action: action))
        return card
    }

    private func gridButton(_ symbol: String, _ label: String, _ action: Selector) -> UIView {
        let stack = UIStackView()
        stack.axis = .vertical
        stack.spacing = 6
        stack.alignment = .center
        let icon = UIImageView(image: UIImage(systemName: symbol))
        icon.tintColor = SLXColor.brandBlack
        icon.contentMode = .scaleAspectFit
        icon.translatesAutoresizingMaskIntoConstraints = false
        icon.widthAnchor.constraint(equalToConstant: 28).isActive = true
        icon.heightAnchor.constraint(equalToConstant: 28).isActive = true
        let text = slxLabel(label, size: 11, weight: .medium, color: SLXColor.textPrimary, lines: 1)
        text.textAlignment = .center
        text.adjustsFontSizeToFitWidth = true
        text.minimumScaleFactor = 0.8
        stack.addArrangedSubview(icon)
        stack.addArrangedSubview(text)
        stack.isUserInteractionEnabled = true
        stack.addGestureRecognizer(UITapGestureRecognizer(target: self, action: action))
        return stack
    }

    private func rankingCard(_ b: [String: Any]) -> UIView {
        let card = UIView()
        card.backgroundColor = .white
        card.layer.cornerRadius = 14
        card.layer.borderWidth = 1
        card.layer.borderColor = SLXColor.borderDefault.cgColor
        let publisher = b.str("institutionName", "QS")
        let badge = slxLabel(publisher, size: 14, weight: .heavy, color: .white, lines: 1)
        badge.backgroundColor = publisher == "THE" ? SLXColor.semanticBlue : (publisher == "USN" ? SLXColor.semanticGreen : SLXColor.semanticOrange)
        badge.textAlignment = .center
        badge.layer.cornerRadius = 10
        badge.layer.masksToBounds = true
        badge.translatesAutoresizingMaskIntoConstraints = false
        badge.widthAnchor.constraint(equalToConstant: 46).isActive = true
        badge.heightAnchor.constraint(equalToConstant: 46).isActive = true
        let text = UIStackView(arrangedSubviews: [slxLabel(b.str("name", "排名榜"), size: 15, weight: .bold, lines: 1), slxLabel("\(b.int("year")) 年 · 收录 \(b.int("universityCount")) 所院校", size: 12, color: SLXColor.textSecondary)])
        text.axis = .vertical
        text.spacing = 4
        let row = UIStackView(arrangedSubviews: [badge, text])
        row.axis = .horizontal
        row.spacing = 10
        row.alignment = .center
        row.isUserInteractionEnabled = true
        row.translatesAutoresizingMaskIntoConstraints = false
        card.addSubview(row)
        NSLayoutConstraint.activate([
            row.topAnchor.constraint(equalTo: card.topAnchor, constant: 12),
            row.leadingAnchor.constraint(equalTo: card.leadingAnchor, constant: 12),
            row.trailingAnchor.constraint(equalTo: card.trailingAnchor, constant: -12),
            row.bottomAnchor.constraint(equalTo: card.bottomAnchor, constant: -12)
        ])
        objc_setAssociatedObject(row, &HomeViewController.boardKey, b.str("boardId"), .OBJC_ASSOCIATION_RETAIN_NONATOMIC)
        row.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(openBoard(_:))))
        return card
    }
    private static var boardKey: UInt8 = 0
    private static var uniKey: UInt8 = 0

    @objc private func openBoard(_ g: UITapGestureRecognizer) {
        guard let view = g.view, let boardId = objc_getAssociatedObject(view, &HomeViewController.boardKey) as? String, !boardId.isEmpty else { return }
        navigationController?.pushViewController(SLXDetailViewController(title: "排名详情", path: "/app/ranking-boards/\(boardId)", fields: { d in
            var out: [SLXDetailField] = []
            if let intro = d["intro"] as? [String: Any] { out.append(SLXDetailField(label: "榜单介绍", value: intro.str("introRich"))) }
            let rows = d.list("items")
            if !rows.isEmpty {
                out.append(SLXDetailField(label: "院校名次", value: rows.enumerated().map { idx, r in "\(r.int("rankNo", idx + 1)). \(r.str("universityName", "院校"))" }.joined(separator: "\n")))
            }
            return out
        }), animated: true)
    }

    private func universityCard(_ u: [String: Any]) -> UIView {
        let card = infoCard(title: u.str("nameZh", "院校"), subtitle: "\(slxCountryName(u.str("country"))) · QS #\(u.int("worldRank"))", body: u.str("nameEn"))
        card.isUserInteractionEnabled = true
        objc_setAssociatedObject(card, &HomeViewController.uniKey, u.str("universityId"), .OBJC_ASSOCIATION_RETAIN_NONATOMIC)
        card.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(openUniversity(_:))))
        return card
    }

    @objc private func openUniversity(_ g: UITapGestureRecognizer) {
        guard let view = g.view, let uid = objc_getAssociatedObject(view, &HomeViewController.uniKey) as? String, !uid.isEmpty else { return }
        navigationController?.pushViewController(UniversityDetailViewController(universityID: uid, fallbackName: "院校详情"), animated: true)
    }

    private func sectionTitle(_ title: String, action: Selector) -> UIView {
        let row = UIStackView()
        row.axis = .horizontal
        row.alignment = .center
        row.distribution = .equalSpacing
        row.addArrangedSubview(slxLabel(title, size: 18, weight: .heavy))
        let more = UIButton(type: .system)
        more.setTitle("更多 ›", for: .normal)
        more.setTitleColor(SLXColor.textSecondary, for: .normal)
        more.titleLabel?.font = .systemFont(ofSize: 12)
        more.addTarget(self, action: action, for: .touchUpInside)
        row.addArrangedSubview(more)
        return row
    }

    private func infoCard(title: String, subtitle: String, body: String) -> UIView {
        let card = UIStackView()
        card.axis = .vertical
        card.spacing = 5
        card.isLayoutMarginsRelativeArrangement = true
        card.layoutMargins = UIEdgeInsets(top: 13, left: 14, bottom: 13, right: 14)
        card.slxCard(corner: 14)
        card.addArrangedSubview(slxLabel(title, size: 15, weight: .bold, lines: 2))
        if !subtitle.isEmpty { card.addArrangedSubview(slxLabel(subtitle, size: 12, color: SLXColor.textSecondary)) }
        if !body.isEmpty { card.addArrangedSubview(slxLabel(body, size: 12, color: SLXColor.textTertiary)) }
        return card
    }

    private func emptyHint(_ text: String) -> UIView { slxLabel(text, size: 13, color: SLXColor.textTertiary) }

    // MARK: - Teacher home

    private func renderTeacher(user: [String: Any], overview: SLXResponse, students: SLXResponse) {
        clearRoot()
        let box = UIStackView()
        box.axis = .vertical
        box.spacing = 12
        box.isLayoutMarginsRelativeArrangement = true
        box.layoutMargins = UIEdgeInsets(top: 16, left: 16, bottom: 24, right: 16)
        let hero = UIStackView()
        hero.axis = .vertical
        hero.spacing = 6
        hero.isLayoutMarginsRelativeArrangement = true
        hero.layoutMargins = UIEdgeInsets(top: 20, left: 18, bottom: 20, right: 18)
        hero.backgroundColor = SLXColor.surfaceDark
        hero.layer.cornerRadius = 20
        hero.addArrangedSubview(slxLabel("老师工作台", size: 13, weight: .semibold, color: SLXColor.brandYellow))
        hero.addArrangedSubview(slxLabel("\(user.str("nickname", "老师"))，欢迎回来", size: 24, weight: .heavy, color: .white))
        hero.addArrangedSubview(slxLabel("认证状态：\(slxStatusName(overview.object.str("teacherCertStatus", user.str("teacherCertStatus"))))", size: 13, color: .white.withAlphaComponent(0.75)))
        box.addArrangedSubview(hero)
        let stats = UIStackView()
        stats.axis = .horizontal
        stats.spacing = 10
        stats.distribution = .fillEqually
        stats.addArrangedSubview(statCard("\(overview.object.int("pendingStudentCount"))", "待处理学生"))
        stats.addArrangedSubview(statCard("\(overview.object.int("offerCount"))", "Offer 案例"))
        stats.addArrangedSubview(statCard(overview.object.bool("profileCompleted") ? "已完善" : "待完善", "资料状态"))
        box.addArrangedSubview(stats)
        box.addArrangedSubview(slxLabel("我的学生", size: 18, weight: .bold))
        if students.items.isEmpty { box.addArrangedSubview(emptyHint("暂无学生记录，新的预约会出现在这里。")) }
        for s in students.items {
            box.addArrangedSubview(infoCard(title: s.str("studentName", "学生") + " · " + slxStatusName(s.str("status")), subtitle: "预约号：\(s.str("appointmentId")) · 提交：\(slxDateShort(s.str("submittedAt")))", body: "期望咨询：\(slxDateShort(s.str("expectedConsultAt")))"))
        }
        rootStack.addArrangedSubview(box)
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

    // MARK: - Actions

    @objc private func goExplore() { SLXRouter.open("college", from: self) }
    @objc private func goAI() { SLXRouter.selectTab("tab_ai", from: self) }
    @objc private func goRankings() { SLXRouter.open("rankings", from: self) }
    @objc private func goCredit() { SLXRouter.open("credit", from: self) }
    @objc private func goRate() { SLXRouter.open("rate", from: self) }
    @objc private func goCases() { SLXRouter.open("cases", from: self) }
    @objc private func goLectures() { SLXRouter.open("lectures", from: self) }
    @objc private func goTeachers() { SLXRouter.open("teachers", from: self) }
    @objc private func goMall() { SLXRouter.open("mall", from: self) }
}

private extension UIStackView {
    func isLayoutArrangedMargins(top: CGFloat, left: CGFloat, bottom: CGFloat, right: CGFloat) {
        isLayoutMarginsRelativeArrangement = true
        layoutMargins = UIEdgeInsets(top: top, left: left, bottom: bottom, right: right)
    }
}
