import UIKit

final class CommunityViewController: UIViewController, UITableViewDataSource, UITableViewDelegate {
    private let tableView = UITableView(frame: .zero, style: .plain)
    private let stateLabel = slxLabel("", size: 13, color: SLXColor.textSecondary)
    private var posts: [[String: Any]] = []
    private var loading = false

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "圈子"
        navigationItem.backButtonTitle = "返回"
        navigationItem.rightBarButtonItem = UIBarButtonItem(title: "发布", style: .plain, target: self, action: #selector(openPublish))
        view.backgroundColor = SLXColor.bgPage
        stateLabel.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(stateLabel)
        tableView.translatesAutoresizingMaskIntoConstraints = false
        tableView.dataSource = self
        tableView.delegate = self
        tableView.backgroundColor = .clear
        tableView.separatorStyle = .none
        tableView.rowHeight = 168
        tableView.register(PostCell.self, forCellReuseIdentifier: "PostCell")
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

    @objc private func openPublish() {
        let nav = UINavigationController(rootViewController: PublishViewController())
        present(nav, animated: true)
    }

    @objc private func load() {
        if loading { return }
        loading = true
        stateLabel.text = "加载中…"
        Task { @MainActor in
            let resp = await SLXAPI.shared.get("/app/community/posts?limit=50")
            self.loading = false
            self.tableView.refreshControl?.endRefreshing()
            guard resp.isOK else {
                self.posts = []
                self.stateLabel.text = resp.msg.isEmpty ? "加载失败，请下拉重试" : resp.msg
                self.tableView.reloadData()
                return
            }
            self.posts = resp.items
            self.stateLabel.text = "共 \(self.posts.count) 条留学经验与讨论"
            self.tableView.reloadData()
        }
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int { posts.count }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withIdentifier: "PostCell", for: indexPath) as! PostCell
        let post = posts[indexPath.row]
        cell.configure(post)
        cell.onLike = { [weak self] in
            self?.toggleLike(at: indexPath.row)
        }
        return cell
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        tableView.deselectRow(at: indexPath, animated: true)
        let post = posts[indexPath.row]
        let vc = PostDetailViewController(postID: post.str("postId"), fallbackTitle: post.str("title"))
        navigationController?.pushViewController(vc, animated: true)
    }

    private func toggleLike(at index: Int) {
        guard index < posts.count else { return }
        let post = posts[index]
        let id = post.str("postId")
        let currentlyLiked = post.bool("liked")
        let next = !currentlyLiked
        Task { @MainActor in
            let resp = await SLXAPI.shared.put("/app/community/posts/\(id)/reaction", ["liked": next])
            guard resp.isOK else {
                let alert = UIAlertController(title: "提示", message: resp.msg.isEmpty ? "操作失败，请稍后重试" : resp.msg, preferredStyle: .alert)
                alert.addAction(UIAlertAction(title: "好的", style: .default))
                self.present(alert, animated: true)
                return
            }
            if index < self.posts.count {
                var updated = self.posts[index]
                updated["liked"] = next
                let delta = next ? 1 : -1
                updated["likeCount"] = max(0, updated.int("likeCount") + delta)
                self.posts[index] = updated
                self.tableView.reloadRows(at: [IndexPath(row: index, section: 0)], with: .none)
            }
        }
    }
}

final class PostCell: UITableViewCell {
    private let card = UIStackView()
    private let titleLabel = slxLabel("", size: 16, weight: .bold, lines: 2)
    private let metaLabel = slxLabel("", size: 12, color: SLXColor.textSecondary)
    private let tagLabel = slxLabel("", size: 11, weight: .semibold, color: SLXColor.textPrimary)
    private let likeButton = UIButton(type: .system)
    private let commentLabel = slxLabel("", size: 12, color: SLXColor.textSecondary)
    var onLike: (() -> Void)?

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        backgroundColor = .clear
        selectionStyle = .none
        card.axis = .vertical
        card.spacing = 8
        card.isLayoutMarginsRelativeArrangement = true
        card.layoutMargins = UIEdgeInsets(top: 14, left: 14, bottom: 14, right: 14)
        card.slxCard(corner: 16)
        card.addArrangedSubview(titleLabel)
        card.addArrangedSubview(metaLabel)
        tagLabel.backgroundColor = SLXColor.brandYellowSoft
        tagLabel.layer.cornerRadius = 6
        tagLabel.layer.masksToBounds = true
        tagLabel.textAlignment = .center
        card.addArrangedSubview(tagLabel)
        let bottom = UIStackView()
        bottom.axis = .horizontal
        bottom.spacing = 12
        bottom.alignment = .center
        likeButton.titleLabel?.font = .systemFont(ofSize: 13, weight: .semibold)
        likeButton.contentHorizontalAlignment = .left
        likeButton.addTarget(self, action: #selector(likeTapped), for: .touchUpInside)
        bottom.addArrangedSubview(likeButton)
        bottom.addArrangedSubview(commentLabel)
        let spacer = UIView()
        spacer.setContentHuggingPriority(.defaultLow, for: .horizontal)
        bottom.addArrangedSubview(spacer)
        bottom.addArrangedSubview(slxLabel("查看详情 ›", size: 12, color: SLXColor.textTertiary))
        card.addArrangedSubview(bottom)
        contentView.addSubview(card)
        card.slxPinAll(to: contentView, insets: UIEdgeInsets(top: 5, left: 16, bottom: 5, right: 16))
    }
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    func configure(_ p: [String: Any]) {
        titleLabel.text = p.str("title", "留学经验分享")
        metaLabel.text = "\(p.str("authorName", "闪友")) · \(slxDateShort(p.str("publishedAt"))) · \(slxStatusName(p.str("contentStatus")))"
        let tags = p.strings("topicTags")
        tagLabel.text = tags.isEmpty ? " " : " #\(tags.joined(separator: " #")) "
        tagLabel.isHidden = tags.isEmpty
        let liked = p.bool("liked")
        likeButton.setTitle(liked ? "♥ 已赞 \(p.int("likeCount"))" : "♡ 点赞 \(p.int("likeCount"))", for: .normal)
        likeButton.setTitleColor(liked ? SLXColor.semanticOrange : SLXColor.textPrimary, for: .normal)
        commentLabel.text = "评论 \(p.int("commentCount"))"
    }

    @objc private func likeTapped() { onLike?() }
}

final class PostDetailViewController: UIViewController {
    private let postID: String
    private let fallbackTitle: String
    private let scrollView = UIScrollView()
    private let stack = UIStackView()

    init(postID: String, fallbackTitle: String) {
        self.postID = postID
        self.fallbackTitle = fallbackTitle
        super.init(nibName: nil, bundle: nil)
    }
    required init?(coder: NSCoder) { fatalError("init(coder:) has not been implemented") }

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "帖子详情"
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
        stack.addArrangedSubview(slxLabel("正在加载帖子…", size: 14, color: SLXColor.textSecondary))
        load()
    }

    private func load() {
        Task { @MainActor in
            async let postR = SLXAPI.shared.get("/app/community/posts/\(self.postID)")
            async let commentsR = SLXAPI.shared.get("/app/community/posts/\(self.postID)/comments?limit=50")
            let post = await postR
            let comments = await commentsR
            self.stack.arrangedSubviews.forEach { $0.removeFromSuperview() }
            guard post.isOK else {
                self.stack.addArrangedSubview(slxLabel(post.msg.isEmpty ? "帖子加载失败" : post.msg, size: 14, color: SLXColor.semanticRed))
                return
            }
            let p = post.object
            let header = UIStackView()
            header.axis = .vertical
            header.spacing = 8
            header.isLayoutMarginsRelativeArrangement = true
            header.layoutMargins = UIEdgeInsets(top: 18, left: 16, bottom: 18, right: 16)
            header.slxCard(corner: 16)
            header.addArrangedSubview(slxLabel(p.str("title", self.fallbackTitle), size: 20, weight: .bold))
            header.addArrangedSubview(slxLabel("\(p.str("authorName", "闪友")) · \(slxDateShort(p.str("publishedAt")))", size: 12, color: SLXColor.textSecondary))
            let content = p.str("content", p.str("body", p.str("summary", "正文内容由作者发布。")))
            header.addArrangedSubview(slxLabel(content, size: 14, color: SLXColor.textPrimary))
            header.addArrangedSubview(slxLabel("点赞 \(p.int("likeCount")) · 评论 \(p.int("commentCount")) · 收藏 \(p.int("favoriteCount"))", size: 12, color: SLXColor.textSecondary))
            self.stack.addArrangedSubview(header)

            self.stack.addArrangedSubview(slxLabel("全部评论（\(comments.items.count)）", size: 17, weight: .bold))
            if comments.items.isEmpty {
                self.stack.addArrangedSubview(slxLabel("还没有评论，去 App 里说说你的看法吧。", size: 13, color: SLXColor.textSecondary))
            } else {
                for c in comments.items {
                    let card = UIStackView()
                    card.axis = .vertical
                    card.spacing = 5
                    card.isLayoutMarginsRelativeArrangement = true
                    card.layoutMargins = UIEdgeInsets(top: 12, left: 14, bottom: 12, right: 14)
                    card.slxCard(corner: 14)
                    card.addArrangedSubview(slxLabel("\(c.str("authorName", "闪友")) · \(slxDateShort(c.str("createdAt", c.str("publishedAt"))))", size: 12, color: SLXColor.textSecondary))
                    card.addArrangedSubview(slxLabel(c.str("content", c.str("body", "")), size: 14))
                    self.stack.addArrangedSubview(card)
                }
            }
        }
    }
}
