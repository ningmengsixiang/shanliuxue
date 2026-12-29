import UIKit

final class LoginViewController: UIViewController, UITextFieldDelegate {
    private let phoneField = UITextField()
    private let codeField = UITextField()
    private let sendButton = UIButton(type: .system)
    private let loginButton = slxButton("登录 / 注册", style: "primary")
    private let agreeButton = UIButton(type: .system)
    private let hintLabel = slxLabel("本地联调验证码：123456（测试账号 13800000002）", size: 12, color: SLXColor.textSecondary)
    private let statusLabel = slxLabel("", size: 12, color: SLXColor.semanticRed)
    private var agreed = true
    private var agreementIDs: [String] = []
    private var sending = false

    override func viewDidLoad() {
        super.viewDidLoad()
        navigationController?.setNavigationBarHidden(true, animated: false)
        view.backgroundColor = SLXColor.bgPage
        buildUI()
        loadAgreements()
    }

    private func buildUI() {
        let scroll = UIScrollView()
        scroll.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(scroll)
        NSLayoutConstraint.activate([
            scroll.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor),
            scroll.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            scroll.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            scroll.bottomAnchor.constraint(equalTo: view.bottomAnchor)
        ])
        let content = UIStackView()
        content.axis = .vertical
        content.spacing = 16
        content.translatesAutoresizingMaskIntoConstraints = false
        scroll.addSubview(content)
        NSLayoutConstraint.activate([
            content.topAnchor.constraint(equalTo: scroll.contentLayoutGuide.topAnchor, constant: 48),
            content.leadingAnchor.constraint(equalTo: scroll.frameLayoutGuide.leadingAnchor, constant: 24),
            content.trailingAnchor.constraint(equalTo: scroll.frameLayoutGuide.trailingAnchor, constant: -24),
            content.bottomAnchor.constraint(equalTo: scroll.contentLayoutGuide.bottomAnchor, constant: -24)
        ])

        let badge = slxLabel("闪留学 · SHANLIUXUE", size: 13, weight: .bold, color: SLXColor.textPrimary)
        let title = slxLabel("从这里，去更大的世界", size: 28, weight: .heavy)
        let subtitle = slxLabel("留学选校、名师咨询、申请经验与 AI 助手，一站完成。", size: 14, color: SLXColor.textSecondary)
        content.addArrangedSubview(badge)
        content.addArrangedSubview(title)
        content.addArrangedSubview(subtitle)

        let card = UIStackView()
        card.axis = .vertical
        card.spacing = 12
        card.isLayoutMarginsRelativeArrangement = true
        card.layoutMargins = UIEdgeInsets(top: 20, left: 16, bottom: 20, right: 16)
        card.slxCard()
        content.addArrangedSubview(card)

        phoneField.placeholder = "请输入 11 位手机号"
        phoneField.keyboardType = .phonePad
        phoneField.textContentType = .telephoneNumber
        phoneField.delegate = self
        phoneField.font = .systemFont(ofSize: 15)
        phoneField.backgroundColor = SLXColor.bgSubtle
        phoneField.layer.cornerRadius = 12
        phoneField.leftView = UIView(frame: CGRect(x: 0, y: 0, width: 12, height: 1))
        phoneField.leftViewMode = .always
        phoneField.heightAnchor.constraint(equalToConstant: 48).isActive = true
        card.addArrangedSubview(slxLabel("手机号", size: 12, weight: .semibold, color: SLXColor.textSecondary))
        card.addArrangedSubview(phoneField)

        card.addArrangedSubview(slxLabel("验证码", size: 12, weight: .semibold, color: SLXColor.textSecondary))
        let codeRow = UIStackView()
        codeRow.axis = .horizontal
        codeRow.spacing = 8
        codeField.placeholder = "6 位验证码"
        codeField.keyboardType = .numberPad
        codeField.font = .systemFont(ofSize: 15)
        codeField.backgroundColor = SLXColor.bgSubtle
        codeField.layer.cornerRadius = 12
        codeField.leftView = UIView(frame: CGRect(x: 0, y: 0, width: 12, height: 1))
        codeField.leftViewMode = .always
        codeField.heightAnchor.constraint(equalToConstant: 48).isActive = true
        sendButton.setTitle("获取验证码", for: .normal)
        sendButton.setTitleColor(SLXColor.textPrimary, for: .normal)
        sendButton.titleLabel?.font = .systemFont(ofSize: 13, weight: .semibold)
        sendButton.backgroundColor = SLXColor.brandYellow
        sendButton.layer.cornerRadius = 12
        sendButton.widthAnchor.constraint(equalToConstant: 108).isActive = true
        sendButton.heightAnchor.constraint(equalToConstant: 48).isActive = true
        sendButton.addTarget(self, action: #selector(sendCode), for: .touchUpInside)
        codeRow.addArrangedSubview(codeField)
        codeRow.addArrangedSubview(sendButton)
        card.addArrangedSubview(codeRow)
        card.addArrangedSubview(hintLabel)

        agreeButton.setTitle("☑ 我已阅读并同意《用户协议》与《隐私政策》", for: .normal)
        agreeButton.setTitleColor(SLXColor.textSecondary, for: .normal)
        agreeButton.titleLabel?.font = .systemFont(ofSize: 12)
        agreeButton.contentHorizontalAlignment = .leading
        agreeButton.addTarget(self, action: #selector(toggleAgree), for: .touchUpInside)
        card.addArrangedSubview(agreeButton)

        loginButton.addTarget(self, action: #selector(doLogin), for: .touchUpInside)
        card.addArrangedSubview(loginButton)
        card.addArrangedSubview(statusLabel)

        let tips = slxLabel("老师端测试账号：13900000001（验证码 123456）\n学生端测试账号：13800000002（验证码 123456）", size: 12, color: SLXColor.textSecondary)
        content.addArrangedSubview(tips)
    }

    private func loadAgreements() {
        Task { @MainActor in
            let resp = await SLXAPI.shared.get("/app/agreements", auth: false)
            var list: [[String: Any]] = resp.array
            if list.isEmpty, let d = resp.data as? [String: Any] { list = d.list("items") }
            var ids: [String] = []
            for item in list {
                let id = item.str("agreementVersionId", item.str("agreementId", item.str("id")))
                if !id.isEmpty { ids.append(id) }
            }
            if ids.isEmpty { ids = ["9000000000000000001", "9000000000000000002"] }
            self.agreementIDs = ids
        }
    }

    @objc private func toggleAgree() {
        agreed.toggle()
        agreeButton.setTitle(agreed ? "☑ 我已阅读并同意《用户协议》与《隐私政策》" : "☐ 我已阅读并同意《用户协议》与《隐私政策》", for: .normal)
    }

    @objc private func sendCode() {
        guard !sending else { return }
        let phone = (phoneField.text ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
        guard phone.count == 11, phone.hasPrefix("1"), phone.allSatisfy({ $0.isNumber }) else {
            statusLabel.text = "请输入正确的 11 位手机号"
            return
        }
        sending = true
        sendButton.isEnabled = false
        statusLabel.text = "正在发送验证码…"
        Task { @MainActor in
            let resp = await SLXAPI.shared.post("/app/auth/sms-codes", ["phone": phone, "scene": "LOGIN"], auth: false)
            self.sending = false
            self.sendButton.isEnabled = true
            if resp.isOK || resp.code == 42901 {
                self.statusLabel.text = "验证码已发送"
                self.statusLabel.textColor = SLXColor.semanticGreen
                self.hintLabel.text = "验证码已发送至 \(phone)，本地联调验证码为 123456"
            } else {
                self.statusLabel.text = resp.msg.isEmpty ? "验证码发送失败" : resp.msg
                self.statusLabel.textColor = SLXColor.semanticRed
            }
        }
    }

    @objc private func doLogin() {
        view.endEditing(true)
        let phone = (phoneField.text ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
        let code = (codeField.text ?? "").trimmingCharacters(in: .whitespacesAndNewlines)
        guard agreed else { statusLabel.text = "请先阅读并勾选同意用户协议与隐私政策"; return }
        guard phone.count == 11 else { statusLabel.text = "请输入正确的 11 位手机号"; return }
        guard !code.isEmpty else { statusLabel.text = "请输入验证码"; return }
        loginButton.isEnabled = false
        statusLabel.textColor = SLXColor.textSecondary
        statusLabel.text = "正在登录…"
        Task { @MainActor in
            let resp = await SLXAPI.shared.post("/app/auth/sms-login", [
                "phone": phone, "code": code, "agreementVersionIds": self.agreementIDs
            ], auth: false)
            self.loginButton.isEnabled = true
            guard resp.isOK, let data = resp.data as? [String: Any], let tokens = data["tokens"] as? [String: Any], let access = tokens["accessToken"] as? String, !access.isEmpty else {
                self.statusLabel.textColor = SLXColor.semanticRed
                self.statusLabel.text = resp.msg.isEmpty ? "登录失败，请检查验证码" : resp.msg
                return
            }
            SLXSession.token = access
            SLXSession.refreshToken = tokens["refreshToken"] as? String
            SLXSession.phone = phone
            self.statusLabel.textColor = SLXColor.semanticGreen
            self.statusLabel.text = "登录成功"
            SLXRoot.showMain()
        }
    }

    func textFieldShouldReturn(_ textField: UITextField) -> Bool {
        textField.resignFirstResponder()
        return true
    }
}
