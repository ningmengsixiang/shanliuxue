import UIKit

final class AIChatViewController: UIViewController, UITextFieldDelegate {
    private let header = UIView()
    private let quotaLabel = slxLabel("", size: 12, weight: .semibold, color: SLXColor.textSecondary)
    private let quickStack = UIStackView()
    private let scrollView = UIScrollView()
    private let messagesStack = UIStackView()
    private let inputField = UITextField()
    private let sendButton = slxButton("发送", style: "primary")
    private var sessionId: String = ""
    private var sending = false
    private var loaded = false

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "AI 小闪"
        view.backgroundColor = SLXColor.bgPage
        navigationItem.rightBarButtonItem = UIBarButtonItem(title: "新对话", style: .plain, target: self, action: #selector(newSession))

        header.backgroundColor = SLXColor.brandYellow
        header.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(header)
        let titleLabel = slxLabel("AI 小闪", size: 24, weight: .heavy)
        let subLabel = slxLabel("你的留学 AI 伙伴，选校 / 文书 / 申请规划随时问", size: 12, color: SLXColor.textPrimary)
        let headStack = UIStackView(arrangedSubviews: [titleLabel, subLabel, quotaLabel])
        headStack.axis = .vertical
        headStack.spacing = 4
        headStack.translatesAutoresizingMaskIntoConstraints = false
        header.addSubview(headStack)
        NSLayoutConstraint.activate([
            header.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor),
            header.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            header.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            headStack.topAnchor.constraint(equalTo: header.topAnchor, constant: 14),
            headStack.leadingAnchor.constraint(equalTo: header.leadingAnchor, constant: 16),
            headStack.trailingAnchor.constraint(equalTo: header.trailingAnchor, constant: -16),
            headStack.bottomAnchor.constraint(equalTo: header.bottomAnchor, constant: -14)
        ])

        quickStack.axis = .vertical
        quickStack.spacing = 8
        quickStack.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(quickStack)

        scrollView.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(scrollView)
        messagesStack.axis = .vertical
        messagesStack.spacing = 10
        messagesStack.translatesAutoresizingMaskIntoConstraints = false
        scrollView.addSubview(messagesStack)
        NSLayoutConstraint.activate([
            quickStack.topAnchor.constraint(equalTo: header.bottomAnchor, constant: 10),
            quickStack.leadingAnchor.constraint(equalTo: view.leadingAnchor, constant: 16),
            quickStack.trailingAnchor.constraint(equalTo: view.trailingAnchor, constant: -16),
            scrollView.topAnchor.constraint(equalTo: quickStack.bottomAnchor, constant: 8),
            scrollView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            scrollView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            scrollView.bottomAnchor.constraint(equalTo: view.keyboardLayoutGuide.topAnchor, constant: -56),
            messagesStack.topAnchor.constraint(equalTo: scrollView.contentLayoutGuide.topAnchor, constant: 8),
            messagesStack.leadingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.leadingAnchor, constant: 14),
            messagesStack.trailingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.trailingAnchor, constant: -14),
            messagesStack.bottomAnchor.constraint(equalTo: scrollView.contentLayoutGuide.bottomAnchor, constant: -8)
        ])

        let bar = UIView()
        bar.backgroundColor = .white
        bar.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(bar)
        inputField.placeholder = "问问小闪：英国硕士申请时间线？"
        inputField.font = .systemFont(ofSize: 15)
        inputField.backgroundColor = SLXColor.bgSubtle
        inputField.layer.cornerRadius = 14
        inputField.leftView = UIView(frame: CGRect(x: 0, y: 0, width: 12, height: 1))
        inputField.leftViewMode = .always
        inputField.delegate = self
        inputField.returnKeyType = .send
        inputField.translatesAutoresizingMaskIntoConstraints = false
        sendButton.addTarget(self, action: #selector(sendTapped), for: .touchUpInside)
        sendButton.translatesAutoresizingMaskIntoConstraints = false
        bar.addSubview(inputField); bar.addSubview(sendButton)
        NSLayoutConstraint.activate([
            bar.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            bar.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            bar.bottomAnchor.constraint(equalTo: view.keyboardLayoutGuide.topAnchor),
            bar.heightAnchor.constraint(equalToConstant: 56),
            inputField.leadingAnchor.constraint(equalTo: bar.leadingAnchor, constant: 14),
            inputField.centerYAnchor.constraint(equalTo: bar.centerYAnchor),
            inputField.heightAnchor.constraint(equalToConstant: 42),
            sendButton.leadingAnchor.constraint(equalTo: inputField.trailingAnchor, constant: 8),
            sendButton.trailingAnchor.constraint(equalTo: bar.trailingAnchor, constant: -14),
            sendButton.centerYAnchor.constraint(equalTo: bar.centerYAnchor),
            sendButton.widthAnchor.constraint(equalToConstant: 72),
            sendButton.heightAnchor.constraint(equalToConstant: 42)
        ])
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if !loaded { load(); loaded = true }
    }

    private func load() {
        Task { @MainActor in
            async let homeR = SLXAPI.shared.get("/app/ai/home")
            async let historyR = SLXAPI.shared.get("/app/ai/sessions?limit=20")
            let home = await homeR
            let history = await historyR
            guard home.isOK else {
                self.addBubble("AI 小闪暂时不可用：\(home.msg.isEmpty ? "请稍后重试" : home.msg)", mine: false)
                return
            }
            let d = home.object
            self.quotaLabel.text = "今日剩余额度 \(d.int("quotaRemaining")) / \(d.int("quotaTotal", 8000))"
            self.quickStack.arrangedSubviews.forEach { $0.removeFromSuperview() }
            let prompts = (d["quickPrompts"] as? [String]) ?? []
            if !prompts.isEmpty {
                self.quickStack.addArrangedSubview(slxLabel("猜你想问", size: 13, weight: .bold, color: SLXColor.textSecondary))
                for p in prompts.prefix(4) {
                    let b = UIButton(type: .system)
                    b.setTitle(p, for: .normal)
                    b.setTitleColor(SLXColor.textPrimary, for: .normal)
                    b.titleLabel?.font = .systemFont(ofSize: 13, weight: .medium)
                    b.contentHorizontalAlignment = .left
                    b.backgroundColor = .white
                    b.layer.cornerRadius = 12
                    b.layer.borderWidth = 1
                    b.layer.borderColor = SLXColor.borderDefault.cgColor
                    b.contentEdgeInsets = UIEdgeInsets(top: 9, left: 12, bottom: 9, right: 12)
                    b.addAction(UIAction { [weak self] _ in self?.send(p) }, for: .touchUpInside)
                    self.quickStack.addArrangedSubview(b)
                }
            }
            self.messagesStack.arrangedSubviews.forEach { $0.removeFromSuperview() }
            if let last = history.items.first {
                self.sessionId = last.str("sessionId")
                let msgs = await SLXAPI.shared.get("/app/ai/sessions/\(self.sessionId)/messages?limit=30")
                for m in msgs.items { self.addBubble(m.str("content"), mine: m.str("role").lowercased() == "user") }
            }
            if self.messagesStack.arrangedSubviews.isEmpty {
                self.addBubble("你好，我是 AI 小闪。选校定位、文书准备、申请时间线都可以问我。", mine: false)
            }
        }
    }

    @objc private func newSession() {
        sessionId = ""
        messagesStack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        addBubble("已开启新对话，想问点什么？", mine: false)
    }

    func textFieldShouldReturn(_ textField: UITextField) -> Bool { sendTapped(); return true }

    @objc private func sendTapped() {
        let text = inputField.text ?? ""
        inputField.text = ""
        send(text)
    }

    private func send(_ raw: String) {
        let q = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !q.isEmpty, !sending else { return }
        sending = true
        inputField.text = ""
        addBubble(q, mine: true)
        let typing = addBubble("小闪正在思考…", mine: false)
        Task { @MainActor in
            var sid = self.sessionId
            if sid.isEmpty {
                let s = await SLXAPI.shared.post("/app/ai/sessions", ["title": String(q.prefix(24))])
                if s.isOK { sid = s.object.str("sessionId") }
                self.sessionId = sid
            }
            guard !sid.isEmpty else {
                typing.removeFromSuperview()
                self.addBubble("网络开小差了，暂时无法连接 AI 小闪，请稍后重试。", mine: false)
                self.sending = false
                return
            }
            let r = await SLXAPI.shared.post("/app/ai/sessions/\(sid)/messages", ["content": q, "capability": "TEXT"])
            typing.removeFromSuperview()
            if r.isOK {
                self.quotaLabel.text = "今日剩余额度 \(r.object.int("quotaRemaining"))"
                let msgs = r.object.list("messages").filter { $0.str("role").lowercased() != "user" }
                if msgs.isEmpty { self.addBubble("小闪已收到你的问题，正在整理建议，请稍后再试。", mine: false) }
                for m in msgs { self.addBubble(m.str("content"), mine: false) }
            } else {
                self.addBubble(r.msg.isEmpty ? "AI 小闪暂时不可用，请稍后重试" : r.msg, mine: false)
            }
            self.sending = false
        }
    }

    @discardableResult
    private func addBubble(_ text: String, mine: Bool) -> UIView {
        let bubble = slxLabel(text, size: 14, color: mine ? .white : SLXColor.textPrimary)
        bubble.backgroundColor = mine ? SLXColor.brandBlack : .white
        bubble.layer.cornerRadius = 14
        bubble.layer.masksToBounds = true
        bubble.layoutMargins = UIEdgeInsets(top: 10, left: 12, bottom: 10, right: 12)
        let row = UIStackView()
        row.axis = .horizontal
        if mine { row.addArrangedSubview(UIView()) }
        row.addArrangedSubview(bubble)
        if !mine { row.addArrangedSubview(UIView()) }
        bubble.setContentHuggingPriority(.defaultLow, for: .horizontal)
        messagesStack.addArrangedSubview(row)
        view.layoutIfNeeded()
        let bottom = max(0, scrollView.contentSize.height - scrollView.bounds.height)
        scrollView.setContentOffset(CGPoint(x: 0, y: bottom), animated: true)
        return row
    }
}

final class TranslateViewController: UIViewController, UITextViewDelegate {
    private let header = UIView()
    private let sourceTextView = UITextView()
    private let resultLabel = slxLabel("翻译结果会显示在这里", size: 16, weight: .medium, color: SLXColor.textSecondary)
    private let historyStack = UIStackView()
    private let translateButton = slxButton("立即翻译", style: "primary")
    private let langButton = slxButton("中文 → 英文", style: "secondary")
    private let errorLabel = slxLabel("", size: 12, color: SLXColor.semanticRed)
    private var fromZh = true
    private var translating = false
    private let scrollView = UIScrollView()
    private let contentStack = UIStackView()

    override func viewDidLoad() {
        super.viewDidLoad()
        title = "翻译"
        view.backgroundColor = SLXColor.bgPage
        scrollView.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(scrollView)
        NSLayoutConstraint.activate([
            scrollView.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor),
            scrollView.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            scrollView.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            scrollView.bottomAnchor.constraint(equalTo: view.keyboardLayoutGuide.topAnchor)
        ])
        contentStack.axis = .vertical
        contentStack.spacing = 12
        contentStack.translatesAutoresizingMaskIntoConstraints = false
        scrollView.addSubview(contentStack)
        NSLayoutConstraint.activate([
            contentStack.topAnchor.constraint(equalTo: scrollView.contentLayoutGuide.topAnchor, constant: 0),
            contentStack.leadingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.leadingAnchor, constant: 16),
            contentStack.trailingAnchor.constraint(equalTo: scrollView.frameLayoutGuide.trailingAnchor, constant: -16),
            contentStack.bottomAnchor.constraint(equalTo: scrollView.contentLayoutGuide.bottomAnchor, constant: -28)
        ])

        let hero = UIStackView()
        hero.axis = .vertical
        hero.spacing = 4
        hero.isLayoutMarginsRelativeArrangement = true
        hero.layoutMargins = UIEdgeInsets(top: 18, left: 16, bottom: 18, right: 16)
        hero.backgroundColor = SLXColor.brandYellow
        hero.layer.cornerRadius = 20
        hero.addArrangedSubview(slxLabel("闪留学翻译", size: 24, weight: .heavy))
        hero.addArrangedSubview(slxLabel("出国游 · 考级 · 查单词 · 留学文书", size: 13, color: SLXColor.textPrimary))
        contentStack.addArrangedSubview(hero)

        langButton.addTarget(self, action: #selector(toggleLang), for: .touchUpInside)
        contentStack.addArrangedSubview(langButton)

        sourceTextView.delegate = self
        sourceTextView.font = .systemFont(ofSize: 16)
        sourceTextView.layer.cornerRadius = 16
        sourceTextView.layer.borderWidth = 1
        sourceTextView.layer.borderColor = SLXColor.borderDefault.cgColor
        sourceTextView.backgroundColor = .white
        sourceTextView.textContainerInset = UIEdgeInsets(top: 12, left: 10, bottom: 12, right: 10)
        sourceTextView.heightAnchor.constraint(equalToConstant: 140).isActive = true
        contentStack.addArrangedSubview(sourceTextView)

        errorLabel.isHidden = true
        contentStack.addArrangedSubview(errorLabel)
        translateButton.addTarget(self, action: #selector(translateTapped), for: .touchUpInside)
        contentStack.addArrangedSubview(translateButton)

        let resultCard = UIStackView()
        resultCard.axis = .vertical
        resultCard.spacing = 6
        resultCard.isLayoutMarginsRelativeArrangement = true
        resultCard.layoutMargins = UIEdgeInsets(top: 14, left: 14, bottom: 14, right: 14)
        resultCard.slxCard(corner: 16)
        resultCard.addArrangedSubview(slxLabel("译文", size: 12, weight: .bold, color: SLXColor.textSecondary))
        resultCard.addArrangedSubview(resultLabel)
        contentStack.addArrangedSubview(resultCard)

        contentStack.addArrangedSubview(slxLabel("翻译历史", size: 17, weight: .bold))
        historyStack.axis = .vertical
        historyStack.spacing = 8
        contentStack.addArrangedSubview(historyStack)

        Task { @MainActor in
            let r = await SLXAPI.shared.get("/app/translations/history?limit=20")
            if r.isOK { self.renderHistory(r.items) }
        }
    }

    @objc private func toggleLang() {
        fromZh.toggle()
        langButton.setTitle(fromZh ? "中文 → 英文" : "英文 → 中文", for: .normal)
        resultLabel.text = "翻译结果会显示在这里"
    }

    @objc private func translateTapped() {
        let text = (sourceTextView.text ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty else { errorLabel.isHidden = false; errorLabel.text = "请输入需要翻译的文字"; return }
        guard !translating else { return }
        translating = true
        errorLabel.isHidden = true
        let source = fromZh ? "zh" : "en"
        let target = fromZh ? "en" : "zh"
        Task { @MainActor in
            let r = await SLXAPI.shared.post("/app/translations", ["text": text, "sourceLang": source, "targetLang": target, "scene": "GENERAL"])
            self.translating = false
            if r.isOK {
                self.resultLabel.text = r.object.str("translatedText", "（空）")
                self.resultLabel.textColor = SLXColor.textPrimary
                self.sourceTextView.text = ""
                let h = await SLXAPI.shared.get("/app/translations/history?limit=20")
                if h.isOK { self.renderHistory(h.items) }
            } else {
                self.errorLabel.isHidden = false
                self.errorLabel.text = r.msg.isEmpty ? "翻译失败，请稍后重试" : r.msg
            }
        }
    }

    private func renderHistory(_ items: [[String: Any]]) {
        historyStack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        if items.isEmpty {
            historyStack.addArrangedSubview(slxLabel("暂无翻译记录。", size: 13, color: SLXColor.textSecondary))
            return
        }
        for h in items.prefix(10) {
            let card = UIStackView()
            card.axis = .vertical
            card.spacing = 4
            card.isLayoutMarginsRelativeArrangement = true
            card.layoutMargins = UIEdgeInsets(top: 11, left: 12, bottom: 11, right: 12)
            card.slxCard(corner: 12)
            card.addArrangedSubview(slxLabel(h.str("sourceText"), size: 13, color: SLXColor.textSecondary, lines: 2))
            card.addArrangedSubview(slxLabel(h.str("translatedText"), size: 14, weight: .semibold, lines: 3))
            historyStack.addArrangedSubview(card)
        }
    }
}
