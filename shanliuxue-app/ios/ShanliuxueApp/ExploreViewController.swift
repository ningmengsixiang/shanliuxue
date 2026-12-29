import UIKit

final class ExploreViewController: UIViewController, UITableViewDataSource, UITableViewDelegate, UISearchBarDelegate {
    private let segmented = UISegmentedControl(items: ["院校", "专业", "名师"])
    private let searchBar = UISearchBar()
    private let tableView = UITableView(frame: .zero, style: .plain)
    private let stateLabel = slxLabel("", size: 13, color: SLXColor.textSecondary)
    private var allItems: [[String: Any]] = []
    private var items: [[String: Any]] = []
    private var kind = 0
    private var loadedKinds = Set<Int>()
    private var loading = false

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "探索"
        navigationItem.backButtonTitle = "返回"
        view.backgroundColor = SLXColor.bgPage

        segmented.selectedSegmentIndex = 0
        segmented.selectedSegmentTintColor = SLXColor.brandYellow
        segmented.addTarget(self, action: #selector(segmentChanged), for: .valueChanged)
        searchBar.placeholder = "搜索院校 / 专业 / 名师"
        searchBar.delegate = self
        searchBar.searchBarStyle = .minimal
        tableView.dataSource = self
        tableView.delegate = self
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
        tableView.rowHeight = 92
        tableView.register(ExploreCell.self, forCellReuseIdentifier: "ExploreCell")
        tableView.refreshControl = UIRefreshControl()
        (tableView.refreshControl!).addTarget(self, action: #selector(refresh), for: .valueChanged)

        let header = UIStackView(arrangedSubviews: [segmented, searchBar, stateLabel])
        header.axis = .vertical
        header.spacing = 8
        header.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(header)
        tableView.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(tableView)
        NSLayoutConstraint.activate([
            header.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor, constant: 8),
            header.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 16),
            header.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -16),
            tableView.topAnchor.constraint(equalTo: header.bottomAnchor, constant: 4),
            tableView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            tableView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            tableView.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])
        load(force: false)
    }

    @objc private func segmentChanged() {
        kind = segmented.selectedSegmentIndex
        searchBar.text = ""
        load(force: false)
    }

    @objc private func refresh() {
        load(force: true)
    }

    private func load(force: Bool) {
        if loading { return }
        if !force && loadedKinds.contains(kind) { applyFilter(); return }
        loading = true
        stateLabel.text = "加载中…"
        let path: String
        switch kind {
        case 0: path = "/app/universities?limit=50"
        case 1: path = "/app/majors?limit=50"
        default: path = "/app/teachers?limit=50"
        }
        Task { @MainActor in
            let resp = await SLXAPI.shared.get(path)
            self.loading = false
            self.tableView.refreshControl?.endRefreshing()
            guard resp.isOK else {
                self.allItems = []
                self.items = []
                self.stateLabel.text = resp.msg.isEmpty ? "加载失败，请下拉重试" : resp.msg
                self.tableView.reloadData()
                return
            }
            self.loadedKinds.insert(self.kind)
            self.allItems = resp.items
            self.applyFilter()
        }
    }

    private func applyFilter() {
        let q = (searchBar.text ?? "").trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        if q.isEmpty {
            items = allItems
        } else {
            items = allItems.filter { item in
                let hay = [item.str("nameZh"), item.str("nameEn"), item.str("name"), item.str("category"), item.str("city"), item.strings("tags").joined(separator: " ")].joined(separator: " ").lowercased()
                return hay.contains(q)
            }
        }
        stateLabel.text = items.isEmpty ? (q.isEmpty ? "暂无数据" : "没有找到匹配结果") : "共 \(items.count) 条结果"
        tableView.reloadData()
    }

    func searchBar(_ searchBar: UISearchBar, textDidChange searchText: String) { applyFilter() }
    func searchBarSearchButtonClicked(_ searchBar: UISearchBar) { searchBar.resignFirstResponder() }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int { items.count }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withIdentifier: "ExploreCell", for: indexPath) as! ExploreCell
        let item = items[indexPath.row]
        cell.configure(kind: kind, item: item)
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
        let item = items[indexPath.row]
        switch kind {
        case 0:
            let vc = UniversityDetailViewController(universityID: item.str("universityId"), fallbackName: item.str("nameZh"))
            navigationController?.pushViewController(vc, animated: true)
        case 1:
            let alert = UIAlertController(title: item.str("nameZh", "专业"), message: "英文名：\(item.str("nameEn"))\n门类：\(item.str("category"))\n学科：\(item.str("discipline"))", preferredStyle: .alert)
            alert.addAction(UIAlertAction(title: "知道了", style: .default))
            present(alert, animated: true)
        default:
            let tags = item.strings("tags").joined(separator: " / ")
            let countries = item.strings("expertiseCountries").map { slxCountryName($0) }.joined(separator: "、")
            let biz = item.strings("expertiseBusiness").joined(separator: "、")
            let alert = UIAlertController(title: item.str("name", "名师") + (item.bool("verified") ? " · 已认证" : ""), message: "城市：\(item.str("city", "—"))\n标签：\(tags)\n擅长国家：\(countries)\n擅长业务：\(biz)\n粉丝：\(item.int("followerCount"))", preferredStyle: .alert)
            alert.addAction(UIAlertAction(title: "知道了", style: .default))
            present(alert, animated: true)
        }
    }
}

final class ExploreCell: UITableViewCell {
    private let card = UIStackView()
    private let titleLabel = slxLabel("", size: 16, weight: .bold)
    private let badgeLabel = slxLabel("", size: 11, weight: .semibold, color: SLXColor.textPrimary)
    private let subLabel = slxLabel("", size: 12, color: SLXColor.textSecondary)
    private let bodyLabel = slxLabel("", size: 12, color: SLXColor.textSecondary)

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = .clear
        selectionStyle = .none
        card.axis = .vertical
        card.spacing = 5
        card.isLayoutMarginsRelativeArrangement = true
        card.layoutMargins = UIEdgeInsets(top: 14, left: 14, bottom: 14, right: 14)
        card.slxCard(corner: 16)
        let top = UIStackView(arrangedSubviews: [titleLabel, badgeLabel])
        top.axis = .horizontal
        top.spacing = 8
        top.alignment = .center
        badgeLabel.setContentHuggingPriority(.required, for: .horizontal)
        badgeLabel.backgroundColor = SLXColor.brandYellowSoft
        badgeLabel.layer.cornerRadius = 6
        badgeLabel.layer.masksToBounds = true
        card.addArrangedSubview(top)
        card.addArrangedSubview(subLabel)
        card.addArrangedSubview(bodyLabel)
        contentView.addSubview(card)
        card.slxPinAll(to: contentView, insets: UIEdgeInsets(top: 5, left: 16, bottom: 5, right: 16))
    }

    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    func configure(kind: Int, item: [String: Any]) {
        if kind == 0 {
            titleLabel.text = item.str("nameZh", "院校")
            badgeLabel.text = " QS #\(item.int("worldRank")) "
            badgeLabel.isHidden = item.int("worldRank") == 0
            subLabel.text = "\(slxCountryName(item.str("country"))) · \(item.str("region")) · \(item.str("nameEn"))"
            bodyLabel.text = "世界排名来源：\(item.str("worldRankSource", "—")) \(item.str("worldRankYear", ""))　点击查看详情与招生要求 ›"
        } else if kind == 1 {
            titleLabel.text = item.str("nameZh", "专业")
            badgeLabel.text = " \(item.str("category", "专业")) "
            badgeLabel.isHidden = item.str("category").isEmpty
            subLabel.text = item.str("nameEn")
            bodyLabel.text = "学科方向：\(item.str("discipline", "—"))"
        } else {
            titleLabel.text = item.str("name", "名师")
            badgeLabel.text = item.bool("verified") ? " 已认证 " : "  "
            badgeLabel.isHidden = !item.bool("verified")
            subLabel.text = "\(item.str("city", "—")) · 粉丝 \(item.int("followerCount"))"
            bodyLabel.text = "擅长：\(item.strings("expertiseBusiness").joined(separator: "、"))"
        }
    }
}
