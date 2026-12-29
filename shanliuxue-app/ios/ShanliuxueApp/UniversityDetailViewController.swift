import UIKit

final class UniversityDetailViewController: UIViewController {
    private let universityID: String
    private let fallbackName: String
    private let scrollView = UIScrollView()
    private let stack = UIStackView()
    private let favoriteButton = slxButton("收藏院校", style: "secondary")
    private let schoolListButton = slxButton("加入选校清单", style: "primary")
    private var favorite = false
    private var loaded = false

    init(universityID: String, fallbackName: String) {
        self.universityID = universityID
        self.fallbackName = fallbackName
        super.init(nibName: nil, bundle: nil)
    }
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    override func viewDidLoad() {
        super.viewDidLoad()
        title = fallbackName.isEmpty ? "院校详情" : fallbackName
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
        stack.spacing = 14
        stack.translatesAutoresizingMaskIntoConstraints = false
        scrollView.addSubview(stack)
        NSLayoutConstraint.activate([
            stack.topAnchor.constraint(equalTo: scrollView.contentLayoutGuide.topAnchor, constant: 16),
            stack.leadingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.leadingAnchor, constant: 16),
            stack.trailingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.trailingAnchor, constant: -16),
            stack.bottomAnchor.constraint(equalTo: scrollView.contentLayoutGuide.bottomAnchor, constant: -30)
        ])
        favoriteButton.addTarget(self, action: #selector(toggleFavorite), for: .touchUpInside)
        schoolListButton.addTarget(self, action: #selector(addToSchoolList), for: .touchUpInside)
        stack.addArrangedSubview(slxLabel("正在加载院校详情…", size: 14, color: SLXColor.textSecondary))
        load()
    }

    private func load() {
        favoriteButton.isEnabled = false
        Task { @MainActor in
            async let detailR = SLXAPI.shared.get("/app/universities/\(self.universityID)")
            async let favR = SLXAPI.shared.get("/app/me/collections?kind=university&limit=100")
            let detail = await detailR
            let fav = await favR
            self.favoriteButton.isEnabled = true
            guard detail.isOK else {
                self.stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
                self.stack.addArrangedSubview(slxLabel(detail.msg.isEmpty ? "院校详情加载失败" : detail.msg, size: 14, color: SLXColor.semanticRed))
                return
            }
            let favItems = fav.items
            self.favorite = favItems.contains { item in
                let target = item.str("targetId", item.str("universityId", item.str("id")))
                return target == self.universityID
            }
            self.render(detail.object)
        }
    }

    private func render(_ u: [String: Any]) {
        stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        title = u.str("nameZh", fallbackName)

        let hero = UIStackView()
        hero.axis = .vertical
        hero.spacing = 8
        hero.isLayoutMarginsRelativeArrangement = true
        hero.layoutMargins = UIEdgeInsets(top: 20, left: 18, bottom: 20, right: 18)
        hero.backgroundColor = SLXColor.brandYellow
        hero.layer.cornerRadius = 20
        hero.addArrangedSubview(slxLabel(u.str("nameZh", "院校"), size: 24, weight: .heavy))
        hero.addArrangedSubview(slxLabel("\(u.str("nameEn")) · \(slxCountryName(u.str("country"))) \(u.str("region"))", size: 13, color: SLXColor.textSecondary))
        let rankText = u.int("worldRank") > 0 ? "世界排名 #\(u.int("worldRank"))（\(u.str("worldRankSource", "—")) \(u.str("worldRankYear", ""))）" : "综合排名以官方最新口径为准"
        hero.addArrangedSubview(slxLabel(rankText, size: 13, weight: .semibold))
        hero.addArrangedSubview(slxLabel("浏览 \(u.int("viewCount")) · 开设项目 \(u.dict("facultyCounts").int("programCount")) 个", size: 12, color: SLXColor.textSecondary))
        stack.addArrangedSubview(hero)

        favoriteButton.setTitle(favorite ? "已收藏（点击取消）" : "收藏院校", for: .normal)
        let actions = UIStackView(arrangedSubviews: [favoriteButton, schoolListButton])
        actions.axis = .horizontal
        actions.spacing = 10
        actions.distribution = .fillEqually
        stack.addArrangedSubview(actions)

        if !u.str("intro").isEmpty {
            stack.addArrangedSubview(sectionCard("学校简介", u.str("intro")))
        }
        if !u.str("history").isEmpty {
            stack.addArrangedSubview(sectionCard("历史沿革", u.str("history")))
        }
        if !u.str("location").isEmpty {
            stack.addArrangedSubview(sectionCard("地理位置", u.str("location")))
        }
        if !u.str("examEnvironment").isEmpty {
            stack.addArrangedSubview(sectionCard("考试与语言环境", u.str("examEnvironment")))
        }

        let admission = u.dict("admission")
        for (stage, key) in [("本科申请", "BACHELOR"), ("硕士申请", "MASTER")] {
            guard let info = admission[key] as? [String: Any], !info.isEmpty else { continue }
            var lines: [String] = []
            lines.append(info.str("intro"))
            let rate = "\(info.str("acceptanceRateMin", "—")) – \(info.str("acceptanceRateMax", "—"))"
            lines.append("录取率区间：\(rate)")
            lines.append("截止时间：\(info.str("deadlineText", "—"))")
            lines.append("入学季：\(info.str("termText", "—"))")
            lines.append("语言要求：\(info.str("examRequirement", "—"))")
            lines.append("申请材料：\(info.str("materials", "—"))")
            lines.append("申请流程：\(info.str("process", "—"))")
            let cost = "学费 \(info.str("tuitionMinUsd", "-"))–\(info.str("tuitionMaxUsd", "-")) USD/年，总计 \(info.str("totalCostMinUsd", "-"))–\(info.str("totalCostMaxUsd", "-")) USD/年"
            lines.append(cost)
            if !info.str("sourceNote").isEmpty { lines.append("数据说明：\(info.str("sourceNote"))") }
            stack.addArrangedSubview(sectionCard(stage, lines.filter { !$0.isEmpty }.joined(separator: "\n")))
        }
        if admission.isEmpty {
            stack.addArrangedSubview(sectionCard("招生信息", "暂未录入招生要求，可咨询闪留学顾问获取最新信息。"))
        }
    }

    private func sectionCard(_ title: String, _ body: String) -> UIView {
        let card = UIStackView()
        card.axis = .vertical
        card.spacing = 8
        card.isLayoutMarginsRelativeArrangement = true
        card.layoutMargins = UIEdgeInsets(top: 16, left: 16, bottom: 16, right: 16)
        card.slxCard(corner: 16)
        card.addArrangedSubview(slxLabel(title, size: 16, weight: .bold))
        card.addArrangedSubview(slxLabel(body, size: 13, color: SLXColor.textSecondary))
        return card
    }

    @objc private func toggleFavorite() {
        favoriteButton.isEnabled = false
        let target = favorite
        Task { @MainActor in
            let resp: SLXResponse
            if target {
                resp = await SLXAPI.shared.delete("/app/me/collections/university/\(self.universityID)")
            } else {
                resp = await SLXAPI.shared.put("/app/me/collections/university/\(self.universityID)")
            }
            self.favoriteButton.isEnabled = true
            if resp.isOK {
                self.favorite = !target
                self.favoriteButton.setTitle(self.favorite ? "已收藏（点击取消）" : "收藏院校", for: .normal)
                self.toast(self.favorite ? "已收藏该院校" : "已取消收藏")
            } else {
                self.toast(resp.msg.isEmpty ? "操作失败" : resp.msg)
            }
        }
    }

    @objc private func addToSchoolList() {
        schoolListButton.isEnabled = false
        Task { @MainActor in
            let resp = await SLXAPI.shared.post("/app/me/school-list", ["universityId": self.universityID])
            self.schoolListButton.isEnabled = true
            if resp.isOK {
                self.schoolListButton.setTitle("已加入选校清单", for: .normal)
                self.toast("已加入选校清单，可在「我的」中查看")
            } else {
                self.toast(resp.msg.isEmpty ? "加入选校清单失败" : resp.msg)
            }
        }
    }

    private func toast(_ message: String) {
        let alert = UIAlertController(title: "提示", message: message, preferredStyle: .alert)
        alert.addAction(UIAlertAction(title: "好的", style: .default))
        present(alert, animated: true)
    }
}
