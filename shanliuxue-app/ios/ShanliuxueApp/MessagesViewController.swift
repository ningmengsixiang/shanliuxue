import UIKit

final class MessagesViewController: UIViewController, UITableViewDataSource, UITableViewDelegate {
    private let tableView = UITableView(frame: .zero, style: .plain)
    private let stateLabel = slxLabel("", size: 13, color: SLXColor.textSecondary)
    private var messages: [[String: Any]] = []
    private var loading = false

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "消息"
        view.backgroundColor = SLXColor.bgPage
        navigationItem.rightBarButtonItem = UIBarButtonItem(title: "全部已读", style: .plain, target: self, action: #selector(readAll))
        stateLabel.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(stateLabel)
        tableView.translatesAutoresizingMaskIntoConstraints = false
        tableView.dataSource = self
        tableView.delegate = self
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
        tableView.rowHeight = 112
        tableView.register(MessageCell.self, forCellReuseIdentifier: "MessageCell")
        tableView.refreshControl = UIRefreshControl()
        tableView.refreshControl?.addTarget(self, action: #selector(load), for: .valueChanged)
        view.addSubview(tableView)
        NSLayoutConstraint.activate([
            stateLabel.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor, constant: 10),
            stateLabel.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 16),
            stateLabel.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -16),
            tableView.topAnchor.constraint(equalTo: stateLabel.bottomAnchor, constant: 6),
            tableView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            tableView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            tableView.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])
        load()
    }

    @objc private func load() {
        if loading { return }
        loading = true
        stateLabel.text = "加载中…"
        Task { @MainActor in
            let resp = await SLXAPI.shared.get("/app/messages?limit=50")
            self.loading = false
            self.tableView.refreshControl?.endRefreshing()
            guard resp.isOK else {
                self.messages = []
                self.stateLabel.text = resp.msg.isEmpty ? "消息加载失败，请下拉重试" : resp.msg
                self.tableView.reloadData()
                return
            }
            self.messages = resp.items
            let unread = self.messages.filter { !$0.bool("read") }.count
            self.stateLabel.text = self.messages.isEmpty ? "暂无消息" : "共 \(self.messages.count) 条消息 · \(unread) 条未读"
            self.tableView.reloadData()
        }
    }

    @objc private func readAll() {
        Task { @MainActor in
            let resp = await SLXAPI.shared.post("/app/messages/read-all")
            if resp.isOK {
                self.load()
            } else {
                let alert = UIAlertController(title: "提示", message: resp.msg.isEmpty ? "操作失败" : resp.msg, preferredStyle: .alert)
                alert.addAction(UIAlertAction(title: "好的", style: .default))
                self.present(alert, animated: true)
            }
        }
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int { messages.count }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withIdentifier: "MessageCell", for: indexPath) as! MessageCell
        cell.configure(messages[indexPath.row])
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
        let msg = messages[indexPath.row]
        if msg.bool("read") { return }
        let id = msg.str("messageId")
        Task { @MainActor in
            let resp = await SLXAPI.shared.put("/app/messages/\(id)/read")
            if resp.isOK { self.load() }
        }
    }
}

final class MessageCell: UITableViewCell {
    private let card = UIStackView()
    private let dot = slxLabel("●", size: 10, weight: .bold, color: SLXColor.semanticRed)
    private let titleLabel = slxLabel("", size: 15, weight: .bold)
    private let metaLabel = slxLabel("", size: 11, color: SLXColor.textSecondary)
    private let bodyLabel = slxLabel("", size: 13, color: SLXColor.textSecondary, lines: 2)

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = .clear
        selectionStyle = .none
        card.axis = .vertical
        card.spacing = 5
        card.isLayoutMarginsRelativeArrangement = true
        card.layoutMargins = UIEdgeInsets(top: 13, left: 14, bottom: 13, right: 14)
        card.slxCard(corner: 16)
        let top = UIStackView(arrangedSubviews: [dot, titleLabel])
        top.axis = .horizontal
        top.spacing = 6
        top.alignment = .center
        dot.setContentHuggingPriority(.required, for: .horizontal)
        card.addArrangedSubview(top)
        card.addArrangedSubview(metaLabel)
        card.addArrangedSubview(bodyLabel)
        contentView.addSubview(card)
        card.slxPinAll(to: contentView, insets: UIEdgeInsets(top: 5, left: 16, bottom: 5, right: 16))
    }
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    func configure(_ m: [String: Any]) {
        let read = m.bool("read")
        dot.isHidden = read
        titleLabel.text = m.str("title", "系统消息")
        titleLabel.textColor = read ? SLXColor.textSecondary : SLXColor.textPrimary
        let typeMap = ["SYSTEM": "系统", "APPOINTMENT": "预约", "ORDER": "订单", "INTERACTION": "互动"]
        let typeName = typeMap[m.str("type")] ?? m.str("type", "通知")
        metaLabel.text = "\(typeName) · \(slxDateShort(m.str("createdAt")))"
        bodyLabel.text = m.str("body", m.str("subtitle", "点击查看详情"))
    }
}
