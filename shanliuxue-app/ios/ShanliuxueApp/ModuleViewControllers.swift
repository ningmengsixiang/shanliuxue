import UIKit

func slxField(_ placeholder: String, keyboard: UIKeyboardType = .default) -> UITextField {
    let f = UITextField()
    f.placeholder = placeholder
    f.keyboardType = keyboard
    f.font = .systemFont(ofSize: 15)
    f.backgroundColor = SLXColor.bgSubtle
    f.layer.cornerRadius = 12
    f.leftView = UIView(frame: CGRect(x: 0, y: 0, width: 12, height: 1))
    f.leftViewMode = .always
    f.heightAnchor.constraint(equalToConstant: 46).isActive = true
    return f
}

final class SLXFormViewController: UIViewController {
    private let scrollView = UIScrollView()
    let stack = UIStackView()
    private let submitTitle: String
    private let onSubmit: ([String: String], SLXFormViewController) -> Void

    init(title: String, submitTitle: String, onSubmit: @escaping ([String: String], SLXFormViewController) -> Void) {
        self.submitTitle = submitTitle
        self.onSubmit = onSubmit
        super.init(nibName: nil, bundle: nil)
        self.title = title
    }
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = SLXColor.bgPage
        navigationItem.backButtonTitle = "返回"
        scrollView.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(scrollView)
        NSLayoutConstraint.activate([
            scrollView.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor),
            scrollView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            scrollView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            scrollView.bottomAnchor.constraint(equalTo: view.keyboardLayoutGuide.topAnchor)
        ])
        stack.axis = .vertical
        stack.spacing = 12
        stack.translatesAutoresizingMaskIntoConstraints = false
        scrollView.addSubview(stack)
        NSLayoutConstraint.activate([
            stack.topAnchor.constraint(equalTo: scrollView.contentLayoutGuide.topAnchor, constant: 16),
            stack.leadingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.leadingAnchor, constant: 16),
            stack.trailingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.trailingAnchor, constant: -16),
            stack.bottomAnchor.constraint(equalTo: scrollView.contentLayoutGuide.bottomAnchor, constant: -24)
        ])
    }

    func addField(_ key: String, _ label: String, _ placeholder: String, keyboard: UIKeyboardType = .default) -> UITextField {
        let field = slxField(placeholder, keyboard: keyboard)
        field.accessibilityIdentifier = key
        stack.addArrangedSubview(slxLabel(label, size: 12, weight: .semibold, color: SLXColor.textSecondary))
        stack.addArrangedSubview(field)
        return field
    }

    func addSubmit() {
        let btn = slxButton(submitTitle, style: "primary")
        btn.addTarget(self, action: #selector(submitTapped(_:)), for: .touchUpInside)
        stack.addArrangedSubview(btn)
    }

    @objc private func submitTapped(_ sender: UIButton) {
        var values: [String: String] = [:]
        func collect(_ v: UIView) {
            if let f = v as? UITextField, let id = f.accessibilityIdentifier { values[id] = f.text ?? "" }
            v.subviews.forEach { collect($0) }
        }
        collect(stack)
        sender.isEnabled = false
        onSubmit(values, self)
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.2) { sender.isEnabled = true }
    }
}

// MARK: - Teacher detail & appointment

final class TeacherDetailViewController: UIViewController {
    private let teacher: [String: Any]
    private let scrollView = UIScrollView()
    private let stack = UIStackView()

    init(teacher: [String: Any]) { self.teacher = teacher; super.init(nibName: nil, bundle: nil) }
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    override func viewDidLoad() {
        super.viewDidLoad()
        title = teacher.str("name", "名师详情")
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
        stack.addArrangedSubview(slxLabel("正在加载名师资料…", size: 13, color: SLXColor.textSecondary))
        load()
    }

    private func load() {
        let id = teacher.str("teacherId")
        Task { @MainActor in
            let resp = await SLXAPI.shared.get("/app/teachers/\(id)")
            let d = resp.isOK ? resp.object : self.teacher
            self.render(d)
        }
    }

    private func render(_ d: [String: Any]) {
        stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        title = d.str("name", "名师详情")
        let hero = UIStackView()
        hero.axis = .vertical
        hero.spacing = 6
        hero.isLayoutMarginsRelativeArrangement = true
        hero.layoutMargins = UIEdgeInsets(top: 18, left: 16, bottom: 18, right: 16)
        hero.slxCard(corner: 18)
        hero.addArrangedSubview(slxLabel(d.str("name", "名师") + (d.bool("verified") ? " · 已认证" : ""), size: 21, weight: .heavy))
        let meta = [d.str("title"), d.str("city"), d.int("years") > 0 ? "\(d.int("years")) 年经验" : ""].filter { !$0.isEmpty }.joined(separator: " · ")
        hero.addArrangedSubview(slxLabel(meta, size: 13, color: SLXColor.textSecondary))
        let tags = slxLabel(d.strings("tags").joined(separator: "  #"), size: 12, weight: .semibold, color: SLXColor.semanticOrange)
        if !d.strings("tags").isEmpty { hero.addArrangedSubview(tags) }
        stack.addArrangedSubview(hero)

        func block(_ title: String, _ text: String) {
            guard !text.isEmpty else { return }
            let card = UIStackView()
            card.axis = .vertical
            card.spacing = 4
            card.isLayoutMarginsRelativeArrangement = true
            card.layoutMargins = UIEdgeInsets(top: 13, left: 14, bottom: 13, right: 14)
            card.slxCard(corner: 14)
            card.addArrangedSubview(slxLabel(title, size: 12, weight: .bold, color: SLXColor.textSecondary))
            card.addArrangedSubview(slxLabel(text, size: 14))
            stack.addArrangedSubview(card)
        }
        block("个人简介", d.str("bio"))
        block("教育背景", slxDisplay(d["education"]))
        block("擅长国家", d.strings("expertiseCountries").map { slxCountryName($0) }.joined(separator: "、"))
        block("擅长业务", d.strings("expertiseBusiness").joined(separator: "、"))
        block("擅长阶段", d.strings("expertiseStages").joined(separator: "、"))
        let offers = d.list("offers")
        if !offers.isEmpty {
            block("Offer 案例", offers.map { "\($0.str("studentName", "同学")) → \($0.str("universityName", $0.str("school", "录取院校")))" }.joined(separator: "\n"))
        }
        let posts = d.list("communityPosts")
        if !posts.isEmpty { block("社区动态", posts.prefix(3).map { $0.str("title", "动态") }.joined(separator: "\n")) }

        let followBtn = slxButton(d.bool("following") ? "已关注 · 取消关注" : "关注老师", style: "secondary")
        followBtn.addAction(UIAction { [weak self] _ in
            guard let self = self else { return }
            Task { @MainActor in
                let r = await SLXAPI.shared.put("/app/teachers/\(d.str("teacherId"))/follow", [:])
                slxToast(self, r.isOK ? "已更新关注状态" : (r.msg.isEmpty ? "操作失败" : r.msg))
                self.load()
            }
        }, for: .touchUpInside)
        stack.addArrangedSubview(followBtn)

        let bookBtn = slxButton("立即咨询", style: "primary")
        bookBtn.addAction(UIAction { [weak self] _ in
            guard let self = self else { return }
            SLXRouter.push(AppointmentFormViewController(teacher: d), from: self)
        }, for: .touchUpInside)
        stack.addArrangedSubview(bookBtn)
    }
}

final class AppointmentFormViewController: UIViewController {
    private let teacher: [String: Any]
    private var form: SLXFormViewController!
    private var fields: [String: UITextField] = [:]

    init(teacher: [String: Any]) { self.teacher = teacher; super.init(nibName: nil, bundle: nil) }
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    override func viewDidLoad() {
        super.viewDidLoad()
        form = SLXFormViewController(title: "预约 \(teacher.str("name", "老师"))", submitTitle: "提交预约") { [weak self] values, vc in
            self?.submit(values, vc)
        }
        addChild(form)
        view.addSubview(form.view)
        form.view.frame = view.bounds
        form.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        form.didMove(toParent: self)
        form.stack.addArrangedSubview(slxLabel("填写咨询信息（带 * 为必填）。提交后可在「咨询记录」查看老师反馈。", size: 13, color: SLXColor.textSecondary))
        fields["identity"] = form.addField("identity", "身份 *", "学生本人")
        fields["identity"]?.text = "学生本人"
        fields["currentSchool"] = form.addField("currentSchool", "在读学校", "如：山东大学")
        fields["grade"] = form.addField("grade", "在读年级 *", "如：大三")
        fields["languageScore"] = form.addField("languageScore", "语言成绩 *", "如：雅思 6.5")
        fields["academicScore"] = form.addField("academicScore", "学术成绩 *", "如：均分 85")
        fields["schoolScore"] = form.addField("schoolScore", "在校成绩（数字）*", "如：85")
        fields["schoolScore"]?.text = "85"
        fields["targetCountries"] = form.addField("targetCountries", "目标国家代码 *", "如：AU,US")
        fields["major"] = form.addField("major", "目标专业 *", "如：计算机科学")
        fields["budget"] = form.addField("budget", "预算 *", "如：20-30万/年")
        fields["expectedConsultAt"] = form.addField("expectedConsultAt", "期望咨询时间 *", "如：2027-01-05T10:00:00+08:00")
        fields["targetCountries"]?.text = "AU"
        fields["degree"] = form.addField("degree", "申请学位（本科/硕士/博士）*", "如：硕士")
        fields["degree"]?.text = "硕士"
        form.addSubmit()
    }

    private func submit(_ values: [String: String], _ vc: SLXFormViewController) {
        func v(_ k: String) -> String { (values[k] ?? "").trimmingCharacters(in: .whitespacesAndNewlines) }
        let required = ["identity", "grade", "languageScore", "academicScore", "schoolScore", "targetCountries", "degree", "major", "budget", "expectedConsultAt"]
        if let missing = required.first(where: { v($0).isEmpty }) {
            slxToast(self, "请填写必填项：\(missing)")
            return
        }
        let countries = v("targetCountries").split(separator: ",").map { String($0).trimmingCharacters(in: .whitespaces).uppercased() }.filter { !$0.isEmpty }
        let rawDegree = v("degree")
        let degree = rawDegree.contains("本科") ? "BACHELOR" : (rawDegree.contains("博士") ? "PHD" : (rawDegree.contains("硕士") ? "MASTER" : rawDegree.uppercased()))
        var body: [String: Any] = [
            "teacherId": teacher.str("teacherId"),
            "identity": v("identity").contains("家长") ? "PARENT" : "STUDENT",
            "grade": v("grade"), "languageScore": v("languageScore"), "academicScore": v("academicScore"),
            "schoolScore": v("schoolScore"), "targetCountries": countries, "degree": degree,
            "targetUniversityIds": [String](), "major": v("major"), "budget": v("budget"), "expectedConsultAt": v("expectedConsultAt")
        ]
        if !v("currentSchool").isEmpty { body["currentSchool"] = v("currentSchool") }
        Task { @MainActor in
            let r = await SLXAPI.shared.post("/app/appointments", body)
            if r.isOK {
                slxToast(self, "预约已提交，预约号 \(r.object.str("appointmentId", "—"))", "预约成功")
                vc.navigationController?.popViewController(animated: true)
            } else {
                slxToast(self, r.msg.isEmpty ? "预约提交失败" : r.msg)
            }
        }
    }
}

final class AppointmentsViewController: UIViewController {
    private let scrollView = UIScrollView()
    private let stack = UIStackView()

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "咨询记录"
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
        load()
    }

    private func load() {
        stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        stack.addArrangedSubview(slxLabel("加载中…", size: 13, color: SLXColor.textSecondary))
        Task { @MainActor in
            let r = await SLXAPI.shared.get("/app/appointments?limit=50")
            self.stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
            guard r.isOK else { self.stack.addArrangedSubview(slxLabel(r.msg.isEmpty ? "加载失败" : r.msg, size: 14, color: SLXColor.semanticRed)); return }
            if r.items.isEmpty { self.stack.addArrangedSubview(slxLabel("暂无咨询记录，去「名师咨询」预约老师吧。", size: 13, color: SLXColor.textSecondary)); return }
            for item in r.items {
                let card = UIStackView()
                card.axis = .vertical
                card.spacing = 5
                card.isLayoutMarginsRelativeArrangement = true
                card.layoutMargins = UIEdgeInsets(top: 13, left: 14, bottom: 13, right: 14)
                card.slxCard(corner: 14)
                card.addArrangedSubview(slxLabel("\(item.str("teacherName", "老师")) · \(slxStatusName(item.str("status")))", size: 15, weight: .bold))
                card.addArrangedSubview(slxLabel("预约号 \(item.str("appointmentId")) · 期望咨询 \(slxDateShort(item.str("expectedConsultAt")))", size: 12, color: SLXColor.textSecondary))
                let reason = item.str("rejectReason")
                if !reason.isEmpty { card.addArrangedSubview(slxLabel("老师反馈：\(reason)", size: 12, color: SLXColor.semanticRed)) }
                let status = item.str("status")
                if status == "PENDING" || status == "PENDING_CONFIRM" || status == "ACCEPTED" {
                    let cancel = slxButton("取消预约", style: "secondary")
                    cancel.addAction(UIAction { [weak self] _ in
                        Task { @MainActor in
                            let res = await SLXAPI.shared.post("/app/appointments/\(item.str("appointmentId"))/cancel", [:])
                            slxToast(self ?? self!, res.isOK ? "已取消预约" : (res.msg.isEmpty ? "取消失败" : res.msg))
                            self?.load()
                        }
                    }, for: .touchUpInside)
                    card.addArrangedSubview(cancel)
                }
                self.stack.addArrangedSubview(card)
            }
        }
    }
}

// MARK: - Rate test

final class RateTestViewController: UIViewController {
    private let scrollView = UIScrollView()
    private let stack = UIStackView()

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "录取率测试"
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
        load()
    }

    private func load() {
        stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        stack.addArrangedSubview(slxLabel("加载中…", size: 13, color: SLXColor.textSecondary))
        Task { @MainActor in
            let r = await SLXAPI.shared.get("/app/rate-tests/entry")
            self.stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
            guard r.isOK else { self.stack.addArrangedSubview(slxLabel(r.msg.isEmpty ? "加载失败" : r.msg, size: 14, color: SLXColor.semanticRed)); return }
            let d = r.object
            let hero = UIStackView()
            hero.axis = .vertical
            hero.spacing = 6
            hero.isLayoutMarginsRelativeArrangement = true
            hero.layoutMargins = UIEdgeInsets(top: 18, left: 16, bottom: 18, right: 16)
            hero.backgroundColor = SLXColor.brandYellow
            hero.layer.cornerRadius = 20
            hero.addArrangedSubview(slxLabel("录取率测试", size: 22, weight: .heavy))
            hero.addArrangedSubview(slxLabel("输入你的背景，一键查看目标院校录取率与冲刺/核心/保底梯度。", size: 13, color: SLXColor.textPrimary))
            hero.addArrangedSubview(slxLabel("已有 \(d.int("participantCount", 1)) 位同学参与测试", size: 12, weight: .semibold))
            self.stack.addArrangedSubview(hero)
            let tickers = (d["tickerItems"] as? [String]) ?? []
            if !tickers.isEmpty {
                self.stack.addArrangedSubview(slxLabel("最新动态", size: 16, weight: .bold))
                for t in tickers { self.stack.addArrangedSubview(slxLabel("• \(t)", size: 12, color: SLXColor.textSecondary)) }
            }
            self.stack.addArrangedSubview(slxLabel("热门测试院校", size: 17, weight: .bold))
            for u in d.list("hotUniversities") {
                let card = UIStackView()
                card.axis = .vertical
                card.spacing = 4
                card.isLayoutMarginsRelativeArrangement = true
                card.layoutMargins = UIEdgeInsets(top: 13, left: 14, bottom: 13, right: 14)
                card.slxCard(corner: 14)
                card.addArrangedSubview(slxLabel(u.str("nameZh", "院校"), size: 15, weight: .bold))
                card.addArrangedSubview(slxLabel(u.str("nameEn"), size: 12, color: SLXColor.textSecondary))
                let btn = slxButton("测一测录取率", style: "secondary")
                btn.addAction(UIAction { [weak self] _ in
                    guard let self = self else { return }
                    SLXRouter.push(RateTestFormViewController(university: u), from: self)
                }, for: .touchUpInside)
                card.addArrangedSubview(btn)
                self.stack.addArrangedSubview(card)
            }
        }
    }
}

final class RateTestFormViewController: UIViewController {
    private let university: [String: Any]
    private var form: SLXFormViewController!
    private var fields: [String: UITextField] = [:]

    init(university: [String: Any]) { self.university = university; super.init(nibName: nil, bundle: nil) }
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    override func viewDidLoad() {
        super.viewDidLoad()
        form = SLXFormViewController(title: "测试 \(university.str("nameZh", "院校"))", submitTitle: "生成录取评估报告") { [weak self] values, _ in
            self?.submit(values)
        }
        addChild(form)
        view.addSubview(form.view)
        form.view.frame = view.bounds
        form.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        form.didMove(toParent: self)
        form.stack.addArrangedSubview(slxLabel("目标院校：\(university.str("nameZh", "院校"))", size: 14, weight: .bold))
        fields["applicationStage"] = form.addField("applicationStage", "申请阶段 *", "如：MASTER")
        fields["academicType"] = form.addField("academicType", "成绩类型 *", "如：GPA")
        fields["academicValue"] = form.addField("academicValue", "成绩数值 *（0-100 / 4.0）", "如：85", keyboard: .decimalPad)
        fields["languageType"] = form.addField("languageType", "语言类型 *", "IELTS / TOEFL / NONE")
        fields["languageValue"] = form.addField("languageValue", "语言分数", "如：6.5")
        fields["budgetRange"] = form.addField("budgetRange", "预算区间 *", "如：20-30万/年")
        fields["applicationStage"]?.text = "MASTER"
        fields["academicType"]?.text = "GPA"
        fields["languageType"]?.text = "IELTS"
        form.addSubmit()
    }

    private func submit(_ values: [String: String]) {
        func v(_ k: String) -> String { (values[k] ?? "").trimmingCharacters(in: .whitespacesAndNewlines) }
        guard !v("applicationStage").isEmpty, let score = Double(v("academicValue")), !v("budgetRange").isEmpty else {
            slxToast(self, "请完整填写申请阶段、成绩数值和预算区间")
            return
        }
        let langType = v("languageType").isEmpty ? "NONE" : v("languageType").uppercased()
        let langValue: Any = v("languageValue").isEmpty ? NSNull() : v("languageValue")
        let body: [String: Any] = [
            "universityId": university.str("universityId"),
            "applicationStage": v("applicationStage").uppercased(),
            "academic": ["type": v("academicType").isEmpty ? "GPA" : v("academicType"), "value": score],
            "language": ["type": langType, "value": langValue],
            "budgetRange": v("budgetRange")
        ]
        Task { @MainActor in
            let r = await SLXAPI.shared.post("/app/rate-tests", body)
            if r.isOK {
                let d = r.object
                let tierRaw = d.str("matchTier", "CORE")
                let tierName = tierRaw == "SAFETY" ? "保底" : (tierRaw == "SPRINT" ? "冲刺" : "核心")
                let tips = d.strings("suggestions").joined(separator: "；")
                let result = "目标院校：\(self.university.str("nameZh", "院校"))\n匹配档位：\(tierName)\n学术档位：\(d.str("academicLevel", "—")) · 语言档位：\(d.str("languageLevel", "—"))\n评估：\(d.str("evaluation", "—"))\n建议：\(tips.isEmpty ? "可结合顾问建议优化选校梯度" : tips)"
                slxToast(self, result, "评估报告")
            } else {
                slxToast(self, r.msg.isEmpty ? "测评提交失败" : r.msg)
            }
        }
    }
}

// MARK: - Mall / orders

final class MallViewController: UIViewController {
    private let scrollView = UIScrollView()
    private let stack = UIStackView()

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "留学商城"
        navigationItem.backButtonTitle = "返回"
        view.backgroundColor = SLXColor.bgPage
        navigationItem.rightBarButtonItem = UIBarButtonItem(title: "购物车", style: .plain, target: self, action: #selector(openCart))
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

    @objc private func openCart() { SLXRouter.push(CartViewController(), from: self) }

    private func load() {
        stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        stack.addArrangedSubview(slxLabel("加载中…", size: 13, color: SLXColor.textSecondary))
        Task { @MainActor in
            let r = await SLXAPI.shared.get("/app/mall/home")
            self.stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
            guard r.isOK else { self.stack.addArrangedSubview(slxLabel(r.msg.isEmpty ? "商城加载失败" : r.msg, size: 14, color: SLXColor.semanticRed)); return }
            let goodsList = r.object.list("popularGoods")
            if goodsList.isEmpty { self.stack.addArrangedSubview(slxLabel("暂无商品", size: 13, color: SLXColor.textSecondary)); return }
            for g in goodsList {
                let card = UIStackView()
                card.axis = .vertical
                card.spacing = 6
                card.isLayoutMarginsRelativeArrangement = true
                card.layoutMargins = UIEdgeInsets(top: 14, left: 14, bottom: 14, right: 14)
                card.slxCard(corner: 14)
                card.addArrangedSubview(slxLabel(g.str("name", "商品"), size: 15, weight: .bold))
                card.addArrangedSubview(slxLabel("\(g.int("pointsPrice")) 积分 / \(slxDisplay(g["cashPrice"])) · 已兑 \(g.int("exchangedCount"))", size: 12, color: SLXColor.textSecondary))
                let row = UIStackView()
                row.axis = .horizontal
                row.spacing = 8
                row.distribution = .fillEqually
                let detail = slxButton("查看详情", style: "secondary")
                detail.addAction(UIAction { [weak self] _ in
                    guard let self = self else { return }
                    SLXRouter.push(SLXDetailViewController(title: g.str("name", "商品详情"), path: "/app/mall/goods/\(g.str("goodsId"))", initial: g, fields: { d in
                        [SLXDetailField(label: "积分价", value: "\(d.int("pointsPrice")) 积分"), SLXDetailField(label: "现金价", value: slxDisplay(d["cashPrice"])), SLXDetailField(label: "商品介绍", value: d.str("intro", d.str("description"))), SLXDetailField(label: "库存状态", value: d.bool("inStock", true) ? "有货" : "缺货")]
                    }, actions: { _ in
                        [SLXDetailAction(title: "加入购物车", style: "primary", handler: { vc, d in
                            Task { @MainActor in
                                let res = await SLXAPI.shared.post("/app/cart/items", ["goodsId": d.str("goodsId", g.str("goodsId")), "quantity": 1])
                                slxToast(vc, res.isOK ? "已加入购物车" : (res.msg.isEmpty ? "加入购物车失败" : res.msg))
                            }
                        })]
                    }), from: self)
                }, for: .touchUpInside)
                let add = slxButton("加入购物车", style: "primary")
                add.addAction(UIAction { [weak self] _ in
                    Task { @MainActor in
                        let res = await SLXAPI.shared.post("/app/cart/items", ["goodsId": g.str("goodsId"), "quantity": 1])
                        slxToast(self ?? self!, res.isOK ? "已加入购物车" : (res.msg.isEmpty ? "加入购物车失败" : res.msg))
                    }
                }, for: .touchUpInside)
                row.addArrangedSubview(detail); row.addArrangedSubview(add)
                card.addArrangedSubview(row)
                self.stack.addArrangedSubview(card)
            }
        }
    }
}

final class CartViewController: UIViewController {
    private let scrollView = UIScrollView()
    private let stack = UIStackView()
    override func viewDidLoad() {
        super.viewDidLoad()
        title = "购物车"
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
        load()
    }
    private func load() {
        Task { @MainActor in
            let r = await SLXAPI.shared.get("/app/cart")
            self.stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
            guard r.isOK else { self.stack.addArrangedSubview(slxLabel(r.msg.isEmpty ? "购物车加载失败" : r.msg, size: 14, color: SLXColor.semanticRed)); return }
            let items = r.object.list("items")
            if items.isEmpty { self.stack.addArrangedSubview(slxLabel("购物车还是空的，去商城逛逛吧。", size: 13, color: SLXColor.textSecondary)); return }
            for it in items {
                let card = UIStackView()
                card.axis = .vertical
                card.spacing = 4
                card.isLayoutMarginsRelativeArrangement = true
                card.layoutMargins = UIEdgeInsets(top: 13, left: 14, bottom: 13, right: 14)
                card.slxCard(corner: 14)
                card.addArrangedSubview(slxLabel(it.str("name", it.str("goodsName", "商品")), size: 15, weight: .bold))
                card.addArrangedSubview(slxLabel("数量：\(it.int("quantity", 1)) · 小计：\(slxDisplay(it["subtotal"] ?? it["payable"] ?? it["cashPrice"]))", size: 12, color: SLXColor.textSecondary))
                self.stack.addArrangedSubview(card)
            }
        }
    }
}

final class OrdersViewController: UIViewController {
    private let scrollView = UIScrollView()
    private let stack = UIStackView()
    override func viewDidLoad() {
        super.viewDidLoad()
        title = "我的订单"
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
        load()
    }
    private func load() {
        Task { @MainActor in
            let r = await SLXAPI.shared.get("/app/orders?limit=50")
            self.stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
            guard r.isOK else { self.stack.addArrangedSubview(slxLabel(r.msg.isEmpty ? "订单加载失败" : r.msg, size: 14, color: SLXColor.semanticRed)); return }
            if r.items.isEmpty { self.stack.addArrangedSubview(slxLabel("暂无订单记录。", size: 13, color: SLXColor.textSecondary)); return }
            for o in r.items {
                let card = UIStackView()
                card.axis = .vertical
                card.spacing = 6
                card.isLayoutMarginsRelativeArrangement = true
                card.layoutMargins = UIEdgeInsets(top: 13, left: 14, bottom: 13, right: 14)
                card.slxCard(corner: 14)
                card.addArrangedSubview(slxLabel(o.str("goodsPreview", "订单 \(o.str("orderNo"))"), size: 15, weight: .bold))
                card.addArrangedSubview(slxLabel("状态：\(slxStatusName(o.str("status"))) · 应付：\(o.str("payable", "0")) · \(slxDateShort(o.str("createdAt")))", size: 12, color: SLXColor.textSecondary))
                let row = UIStackView()
                row.axis = .horizontal
                row.spacing = 8
                let id = o.str("orderId")
                if o.str("status") == "PENDING_PAYMENT" {
                    let pay = slxButton("去支付", style: "primary")
                    pay.addAction(UIAction { [weak self] _ in
                        Task { @MainActor in
                            let res = await SLXAPI.shared.post("/app/orders/\(id)/pay", [:])
                            slxToast(self ?? self!, res.isOK ? "支付成功" : (res.msg.isEmpty ? "支付失败" : res.msg))
                            self?.load()
                        }
                    }, for: .touchUpInside)
                    row.addArrangedSubview(pay)
                }
                if o.str("status") == "PENDING_PAYMENT" || o.str("status") == "PAID" {
                    let cancel = slxButton("取消订单", style: "secondary")
                    cancel.addAction(UIAction { [weak self] _ in
                        Task { @MainActor in
                            let res = await SLXAPI.shared.post("/app/orders/\(id)/cancel", [:])
                            slxToast(self ?? self!, res.isOK ? "订单已取消" : (res.msg.isEmpty ? "取消失败" : res.msg))
                            self?.load()
                        }
                    }, for: .touchUpInside)
                    row.addArrangedSubview(cancel)
                }
                if o.str("status") == "SHIPPED" || o.str("status") == "DELIVERED" {
                    let confirm = slxButton("确认收货", style: "primary")
                    confirm.addAction(UIAction { [weak self] _ in
                        Task { @MainActor in
                            let res = await SLXAPI.shared.post("/app/orders/\(id)/confirm", [:])
                            slxToast(self ?? self!, res.isOK ? "已确认收货" : (res.msg.isEmpty ? "操作失败" : res.msg))
                            self?.load()
                        }
                    }, for: .touchUpInside)
                    row.addArrangedSubview(confirm)
                }
                if !row.arrangedSubviews.isEmpty { card.addArrangedSubview(row) }
                self.stack.addArrangedSubview(card)
            }
        }
    }
}

// MARK: - Points / remit / cert / profile / publish

final class PointsViewController: UIViewController {
    private let scrollView = UIScrollView()
    private let stack = UIStackView()
    override func viewDidLoad() {
        super.viewDidLoad()
        title = "我的积分"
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
        load()
    }
    private func load() {
        Task { @MainActor in
            async let pR = SLXAPI.shared.get("/app/me/points")
            async let lR = SLXAPI.shared.get("/app/me/points/ledger?limit=20")
            let p = await pR
            let l = await lR
            self.stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
            guard p.isOK else { self.stack.addArrangedSubview(slxLabel(p.msg.isEmpty ? "积分加载失败" : p.msg, size: 14, color: SLXColor.semanticRed)); return }
            let d = p.object
            let hero = UIStackView()
            hero.axis = .vertical
            hero.spacing = 6
            hero.isLayoutMarginsRelativeArrangement = true
            hero.layoutMargins = UIEdgeInsets(top: 18, left: 16, bottom: 18, right: 16)
            hero.backgroundColor = SLXColor.brandYellow
            hero.layer.cornerRadius = 20
            hero.addArrangedSubview(slxLabel("可用积分 \(d.int("available", d.int("balance")))", size: 24, weight: .heavy))
            hero.addArrangedSubview(slxLabel("连续签到 \(d.int("consecutiveCheckinDays")) 天 · 冻结 \(d.int("frozen"))", size: 13))
            self.stack.addArrangedSubview(hero)
            let btn = slxButton(d.bool("todayCheckedIn") ? "今日已签到" : "立即签到", style: "primary")
            btn.isEnabled = !d.bool("todayCheckedIn")
            btn.addAction(UIAction { [weak self] _ in
                Task { @MainActor in
                    let r = await SLXAPI.shared.post("/app/me/checkins", [:])
                    slxToast(self ?? self!, r.isOK ? "签到成功，积分 +\(r.object.int("rewardPoints", r.object.int("points", 1)))" : (r.msg.isEmpty ? "签到失败" : r.msg))
                    self?.load()
                }
            }, for: .touchUpInside)
            self.stack.addArrangedSubview(btn)
            self.stack.addArrangedSubview(slxLabel("积分明细", size: 17, weight: .bold))
            if l.items.isEmpty { self.stack.addArrangedSubview(slxLabel("暂无积分明细。", size: 13, color: SLXColor.textSecondary)) }
            for it in l.items {
                self.stack.addArrangedSubview(slxLabel("\(it.str("title", it.str("remark", "积分变动"))) · \(it.int("amount", it.int("delta"))) · \(slxDateShort(it.str("createdAt")))", size: 13))
            }
        }
    }
}

final class RemitViewController: UIViewController {
    private let scrollView = UIScrollView()
    private let stack = UIStackView()
    override func viewDidLoad() {
        super.viewDidLoad()
        title = "留学汇款"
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
        load()
    }
    private func load() {
        Task { @MainActor in
            async let oR = SLXAPI.shared.get("/app/remittance/overview")
            async let rR = SLXAPI.shared.get("/app/remittance/records?limit=20")
            let o = await oR
            let recs = await rR
            self.stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
            guard o.isOK else { self.stack.addArrangedSubview(slxLabel(o.msg.isEmpty ? "汇款信息加载失败" : o.msg, size: 14, color: SLXColor.semanticRed)); return }
            let d = o.object
            let account = d.dict("account")
            self.stack.addArrangedSubview(slxLabel(d.bool("enabled", true) ? "留学汇款服务已开通" : "留学汇款服务暂未开通", size: 20, weight: .heavy))
            for (k, v) in [("收款户名", account.str("accountName")), ("开户行", account.str("bankName")), ("收款账号", account.str("accountNoMasked")), ("币种", account.str("currency")), ("备注", account.str("note")), ("汇款说明", d.str("instructions"))] where !v.isEmpty {
                self.stack.addArrangedSubview(slxLabel("\(k)：\(v)", size: 13))
            }
            self.stack.addArrangedSubview(slxLabel("汇款记录", size: 17, weight: .bold))
            if recs.items.isEmpty { self.stack.addArrangedSubview(slxLabel("暂无汇款记录。", size: 13, color: SLXColor.textSecondary)) }
            for r in recs.items {
                self.stack.addArrangedSubview(slxLabel("\(r.str("recordNo", r.str("id", "记录"))) · \(r.str("amount", "0")) \(r.str("currency", "")) · \(slxStatusName(r.str("status")))", size: 13))
            }
        }
    }
}

final class CertViewController: UIViewController {
    private var form: SLXFormViewController!
    private var fields: [String: UITextField] = [:]
    override func viewDidLoad() {
        super.viewDidLoad()
        form = SLXFormViewController(title: "学生实名认证", submitTitle: "提交认证") { [weak self] values, _ in self?.submit(values) }
        addChild(form)
        view.addSubview(form.view)
        form.view.frame = view.bounds
        form.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        form.didMove(toParent: self)
        form.stack.addArrangedSubview(slxLabel("正在读取认证状态…", size: 13, color: SLXColor.textSecondary))
        Task { @MainActor in
            let r = await SLXAPI.shared.get("/app/certifications/student")
            self.form.stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
            let st = r.isOK ? r.object : [:]
            let status = st.str("status", "NONE")
            self.form.stack.addArrangedSubview(slxLabel("当前认证状态：\(slxStatusName(status))", size: 14, weight: .bold))
            if status == "PENDING" || status == "APPROVED" {
                self.form.stack.addArrangedSubview(slxLabel(status == "APPROVED" ? "已完成实名认证，无需重复提交。" : "认证资料审核中，请耐心等待。", size: 13, color: SLXColor.textSecondary))
                return
            }
            if !st.str("rejectReason").isEmpty { self.form.stack.addArrangedSubview(slxLabel("驳回原因：\(st.str("rejectReason"))", size: 13, color: SLXColor.semanticRed)) }
            self.fields["name"] = self.form.addField("name", "真实姓名 *", "与身份证一致")
            self.fields["idNumber"] = self.form.addField("idNumber", "身份证号 *", "18 位身份证号")
            self.fields["frontFileId"] = self.form.addField("frontFileId", "身份证正面 fileId *", "例如 9000000000000006001")
            self.fields["backFileId"] = self.form.addField("backFileId", "身份证反面 fileId *", "例如 9000000000000006002")
            self.form.stack.addArrangedSubview(slxLabel("提交即表示已确认 OCR 识别信息（ocrConfirmed=true）。", size: 12, color: SLXColor.textSecondary))
            self.form.addSubmit()
        }
    }
    private func submit(_ values: [String: String]) {
        func v(_ k: String) -> String { (values[k] ?? "").trimmingCharacters(in: .whitespacesAndNewlines) }
        guard !v("name").isEmpty, !v("idNumber").isEmpty, !v("frontFileId").isEmpty, !v("backFileId").isEmpty else { slxToast(self, "请完整填写姓名、身份证号与正反面 fileId"); return }
        let body: [String: Any] = ["name": v("name"), "idNumber": v("idNumber"), "frontFileId": v("frontFileId"), "backFileId": v("backFileId"), "ocrConfirmed": true]
        Task { @MainActor in
            let r = await SLXAPI.shared.post("/app/certifications/student", body)
            slxToast(self, r.isOK ? "实名认证已提交，等待审核" : (r.msg.isEmpty ? "提交失败" : r.msg))
        }
    }
}

final class ProfileEditViewController: UIViewController {
    private var form: SLXFormViewController!
    private var nameField: UITextField!
    private var bioField: UITextField!
    private var emailField: UITextField!
    override func viewDidLoad() {
        super.viewDidLoad()
        form = SLXFormViewController(title: "编辑资料", submitTitle: "保存资料") { [weak self] _, _ in self?.save() }
        addChild(form)
        view.addSubview(form.view)
        form.view.frame = view.bounds
        form.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        form.didMove(toParent: self)
        nameField = form.addField("nickname", "昵称", "请输入昵称")
        bioField = form.addField("bio", "个人签名", "介绍一下自己")
        emailField = form.addField("email", "邮箱", "name@example.com", keyboard: .emailAddress)
        form.addSubmit()
        Task { @MainActor in
            let r = await SLXAPI.shared.get("/app/me")
            let u = r.isOK ? r.object : [:]
            self.nameField.text = u.str("nickname")
            self.bioField.text = u.str("bio")
            self.emailField.text = u.str("email")
        }
    }
    private func save() {
        var body: [String: Any] = [:]
        let n = nameField.text?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        if !n.isEmpty { body["nickname"] = n }
        body["bio"] = bioField.text ?? ""
        body["email"] = emailField.text ?? ""
        Task { @MainActor in
            let r = await SLXAPI.shared.request("PATCH", "/app/me", body: body)
            slxToast(self, r.isOK ? "资料已保存" : (r.msg.isEmpty ? "保存失败" : r.msg))
        }
    }
}

final class PublishViewController: UIViewController {
    private var form: SLXFormViewController!
    private var titleField: UITextField!
    private var bodyField: UITextField!
    private var topicField: UITextField!
    private var locationField: UITextField!
    private var topics: [[String: Any]] = []
    override func viewDidLoad() {
        super.viewDidLoad()
        title = "发布动态"
        navigationItem.leftBarButtonItem = UIBarButtonItem(title: "关闭", style: .plain, target: self, action: #selector(close))
        form = SLXFormViewController(title: "发布动态", submitTitle: "发布") { [weak self] _, _ in self?.publish() }
        addChild(form)
        view.addSubview(form.view)
        form.view.frame = view.bounds
        form.view.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        form.didMove(toParent: self)
        titleField = form.addField("title", "标题", "一句话概括你的分享（最多 100 字）")
        bodyField = form.addField("body", "正文", "分享你的留学经验、选校心得或提问")
        topicField = form.addField("topic", "话题编号（可选）", "可留空，或填写热门话题编号")
        locationField = form.addField("location", "地点（可选）", "如：济宁")
        form.addSubmit()
        Task { @MainActor in
            let r = await SLXAPI.shared.get("/app/community/hot")
            self.topics = r.isOK ? (r.object.list("hotSpots")) : []
            let names = self.topics.map { "\($0.str("title"))(\($0.str("topicId")))" }.joined(separator: "、")
            if !names.isEmpty { self.form.stack.insertArrangedSubview(slxLabel("热门话题：\(names)", size: 12, color: SLXColor.textSecondary), at: 2) }
        }
    }
    @objc private func close() {
        if navigationController?.presentingViewController != nil { dismiss(animated: true) } else { navigationController?.popViewController(animated: true) }
    }
    private func publish() {
        let titleText = titleField.text?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        let bodyText = bodyField.text?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        guard !titleText.isEmpty, !bodyText.isEmpty else { slxToast(self, "请填写标题和正文"); return }
        var body: [String: Any] = ["title": titleText, "body": bodyText, "category": "EXPERIENCE", "topicIds": [String](), "imageFileIds": [String](), "longForm": bodyText.count > 500]
        let tid = topicField.text?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        if !tid.isEmpty { body["topicIds"] = [tid] }
        let loc = locationField.text?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        if !loc.isEmpty { body["locationName"] = loc.hasPrefix("济宁") ? loc : "济宁·\(loc)" }
        Task { @MainActor in
            let r = await SLXAPI.shared.post("/app/community/posts", body)
            if r.isOK {
                slxToast(self, "发布成功", "提示")
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.6) { self.close() }
            } else {
                slxToast(self, r.msg.isEmpty ? "发布失败" : r.msg)
            }
        }
    }
}
