//
//  SLXComponents.swift
//  ShanliuxueDesignSystem
//
//  闪留学 (Shanliuxue) Swift UIKit 可复用组件库
//

import UIKit

// MARK: - 1. SLXButton (按钮组件)
public final class SLXButton: UIButton {

    public enum Style {
        case primaryYellow  // #FFF202 底 + 黑字胶囊 (一键登录/登录/去签到/搜索)
        case primaryDark    // #1A1A1A 底 + 白字胶囊 (名师咨询/确认)
        case outline        // 白底 + 1pt 黑框
        case ghost          // 透明底 + 灰字 (切换登录方式)
    }

    private var buttonStyle: Style = .primaryYellow

    public override var isHighlighted: Bool {
        didSet {
            UIView.animate(withDuration: 0.12) {
                self.transform = self.isHighlighted ? CGAffineTransform(scaleX: 0.97, y: 0.97) : .identity
                if self.buttonStyle == .primaryYellow {
                    self.backgroundColor = self.isHighlighted ? SLXColor.brandYellowHover : SLXColor.brandYellow
                }
            }
        }
    }

    public convenience init(style: Style, title: String) {
        self.init(type: .custom)
        self.buttonStyle = style
        setTitle(title, for: .normal)
        configure()
    }

    private func configure() {
        translatesAutoresizingMaskIntoConstraints = false
        titleLabel?.font = SLXFont.bodyMedium
        contentEdgeInsets = UIEdgeInsets(top: 12, left: 20, bottom: 12, right: 20)

        switch buttonStyle {
        case .primaryYellow:
            backgroundColor = SLXColor.brandYellow
            setTitleColor(SLXColor.brandBlack, for: .normal)
            titleLabel?.font = SLXFont.cardTitle
        case .primaryDark:
            backgroundColor = SLXColor.surfaceDark
            setTitleColor(SLXColor.textOnDark, for: .normal)
            titleLabel?.font = SLXFont.cardTitle
        case .outline:
            backgroundColor = SLXColor.bgPrimary
            setTitleColor(SLXColor.textPrimary, for: .normal)
            layer.borderWidth = 1.0
            layer.borderColor = SLXColor.borderDefault.cgColor
        case .ghost:
            backgroundColor = .clear
            setTitleColor(SLXColor.textSecondary, for: .normal)
        }
    }

    public override func layoutSubviews() {
        super.layoutSubviews()
        layer.cornerRadius = bounds.height / 2.0
    }
}

// MARK: - 2. SLXCardView (卡片容器)
public final class SLXCardView: UIView {

    public enum Style {
        case elevated           // 白底 + 柔和投影 (通用列表/详情卡)
        case signatureBordered  // 白底 + 2pt 纯黑描边 (首页院校库/欢迎气泡)
        case darkFeature        // #1A1A1A 深色卡片 (学分转化/我的积分)
        case softYellow         // #FFFDD6 浅黄卡片 (猜你想问)
    }

    private var cardStyle: Style = .elevated

    public init(style: Style = .elevated, cornerRadius: CGFloat = SLXRadius.lg) {
        super.init(frame: .zero)
        self.cardStyle = style
        translatesAutoresizingMaskIntoConstraints = false
        layer.cornerRadius = cornerRadius
        applyStyle()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        applyStyle()
    }

    private func applyStyle() {
        switch cardStyle {
        case .elevated:
            backgroundColor = SLXColor.bgPrimary
            SLXShadow.applyCardShadow(to: layer)
        case .signatureBordered:
            backgroundColor = SLXColor.bgPrimary
            layer.borderWidth = SLXBorder.signatureWidth
            layer.borderColor = SLXColor.borderStrong.cgColor
        case .darkFeature:
            backgroundColor = SLXColor.surfaceDark
        case .softYellow:
            backgroundColor = SLXColor.brandYellowSoft
            SLXShadow.applyCardShadow(to: layer)
        }
    }
}

// MARK: - 3. SLXBadgeLabel (标签徽章)
public final class SLXBadgeLabel: UILabel {

    public enum Preset {
        case worldRank      // 黑底白字 ("世界")
        case regionRank     // 黄底黑字 ("区域")
        case sprintSchool   // 橙底白字 ("冲刺院校")
        case coreSchool     // 黄底黑字 ("核心院校")
        case safeSchool     // 灰底深字 ("补充院校")
        case masterTag      // 橙底白字 ("大神")
        case plainTag       // 灰底灰字 ("英美院校百科全书")
    }

    private var padding = UIEdgeInsets(top: 3, left: 8, bottom: 3, right: 8)

    public convenience init(preset: Preset, text: String) {
        self.init(frame: .zero)
        self.text = text
        configure(preset: preset)
    }

    private func configure(preset: Preset) {
        translatesAutoresizingMaskIntoConstraints = false
        font = SLXFont.badge
        textAlignment = .center
        layer.masksToBounds = true

        switch preset {
        case .worldRank:
            backgroundColor = SLXColor.brandBlack
            textColor = SLXColor.textOnDark
            layer.cornerRadius = SLXRadius.xs
        case .regionRank:
            backgroundColor = SLXColor.brandYellow
            textColor = SLXColor.brandBlack
            layer.cornerRadius = SLXRadius.xs
        case .sprintSchool:
            backgroundColor = SLXColor.semanticOrange
            textColor = SLXColor.textOnDark
            padding = UIEdgeInsets(top: 5, left: 12, bottom: 5, right: 12)
            layer.cornerRadius = SLXRadius.sm
        case .coreSchool:
            backgroundColor = SLXColor.brandYellow
            textColor = SLXColor.brandBlack
            padding = UIEdgeInsets(top: 5, left: 12, bottom: 5, right: 12)
            layer.cornerRadius = SLXRadius.sm
        case .safeSchool:
            backgroundColor = SLXColor.bgSubtle
            textColor = SLXColor.textSecondary
            padding = UIEdgeInsets(top: 5, left: 12, bottom: 5, right: 12)
            layer.cornerRadius = SLXRadius.sm
        case .masterTag:
            backgroundColor = SLXColor.semanticOrange
            textColor = SLXColor.textOnDark
            layer.cornerRadius = SLXRadius.xs
        case .plainTag:
            backgroundColor = SLXColor.bgPage
            textColor = SLXColor.textSecondary
            layer.cornerRadius = SLXRadius.xs
        }
    }

    public override func drawText(in rect: CGRect) {
        super.drawText(in: rect.inset(by: padding))
    }

    public override var intrinsicContentSize: CGSize {
        let size = super.intrinsicContentSize
        return CGSize(width: size.width + padding.left + padding.right,
                      height: size.height + padding.top + padding.bottom)
    }
}

// MARK: - 4. SLXSectionHeaderView (带品牌闪光笔刷的栏目标题)
public final class SLXSectionHeaderView: UIView {

    public let titleLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.sectionTitle
        lbl.textColor = SLXColor.textPrimary
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    public let actionButton: UIButton = {
        let btn = UIButton(type: .system)
        btn.titleLabel?.font = SLXFont.body
        btn.setTitleColor(SLXColor.textSecondary, for: .normal)
        btn.translatesAutoresizingMaskIntoConstraints = false
        return btn
    }()

    private let highlightBrushView: UIView = {
        let v = UIView()
        v.backgroundColor = SLXColor.brandYellow
        v.layer.cornerRadius = 3
        v.transform = CGAffineTransform(rotationAngle: -0.06)
        v.translatesAutoresizingMaskIntoConstraints = false
        return v
    }()

    public init(title: String, actionTitle: String? = "更多 >") {
        super.init(frame: .zero)
        translatesAutoresizingMaskIntoConstraints = false
        titleLabel.text = title
        if let actionTitle = actionTitle {
            actionButton.setTitle(actionTitle, for: .normal)
        } else {
            actionButton.isHidden = true
        }
        setupLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    private func setupLayout() {
        addSubview(highlightBrushView)
        addSubview(titleLabel)
        addSubview(actionButton)

        NSLayoutConstraint.activate([
            titleLabel.leadingAnchor.constraint(equalTo: leadingAnchor),
            titleLabel.centerYAnchor.constraint(equalTo: centerYAnchor),

            highlightBrushView.trailingAnchor.constraint(equalTo: titleLabel.trailingAnchor, constant: 8),
            highlightBrushView.bottomAnchor.constraint(equalTo: titleLabel.bottomAnchor, constant: 1),
            highlightBrushView.widthAnchor.constraint(equalToConstant: 24),
            highlightBrushView.heightAnchor.constraint(equalToConstant: 7),

            actionButton.trailingAnchor.constraint(equalTo: trailingAnchor),
            actionButton.centerYAnchor.constraint(equalTo: centerYAnchor),
            heightAnchor.constraint(greaterThanOrEqualToConstant: 36)
        ])
    }
}

// MARK: - 5. SLXSearchBarView (胶囊搜索框 & 强描边输入栏)
public final class SLXSearchBarView: UIView {

    public enum Style {
        case subtleGray      // #F7F7F7 胶囊搜索栏 (首页/院校库)
        case signatureInput  // 2pt 黑框 + 黄色圆形箭头按钮 (AI小闪/翻译)
    }

    public let textField: UITextField = {
        let tf = UITextField()
        tf.font = SLXFont.body
        tf.textColor = SLXColor.textPrimary
        tf.translatesAutoresizingMaskIntoConstraints = false
        return tf
    }()

    private let searchIconView: UIImageView = {
        let iv = UIImageView(image: UIImage(systemName: "magnifyingglass"))
        iv.tintColor = SLXColor.textPrimary
        iv.contentMode = .scaleAspectFit
        iv.translatesAutoresizingMaskIntoConstraints = false
        return iv
    }()

    public let sendButton: UIButton = {
        let btn = UIButton(type: .system)
        btn.setImage(UIImage(systemName: "arrow.right"), for: .normal)
        btn.tintColor = SLXColor.brandBlack
        btn.backgroundColor = SLXColor.brandYellow
        btn.layer.cornerRadius = 16
        btn.translatesAutoresizingMaskIntoConstraints = false
        return btn
    }()

    public init(style: Style = .subtleGray, placeholder: String) {
        super.init(frame: .zero)
        translatesAutoresizingMaskIntoConstraints = false
        textField.attributedPlaceholder = NSAttributedString(
            string: placeholder,
            attributes: [.foregroundColor: SLXColor.textTertiary, .font: SLXFont.body]
        )
        configure(style: style)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    private func configure(style: Style) {
        switch style {
        case .subtleGray:
            backgroundColor = SLXColor.bgPage
            addSubview(searchIconView)
            addSubview(textField)
            NSLayoutConstraint.activate([
                heightAnchor.constraint(equalToConstant: 40),
                searchIconView.leadingAnchor.constraint(equalTo: leadingAnchor, constant: 14),
                searchIconView.centerYAnchor.constraint(equalTo: centerYAnchor),
                searchIconView.widthAnchor.constraint(equalToConstant: 18),
                searchIconView.heightAnchor.constraint(equalToConstant: 18),
                textField.leadingAnchor.constraint(equalTo: searchIconView.trailingAnchor, constant: 8),
                textField.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -14),
                textField.centerYAnchor.constraint(equalTo: centerYAnchor)
            ])

        case .signatureInput:
            backgroundColor = SLXColor.bgPrimary
            layer.borderWidth = SLXBorder.signatureWidth
            layer.borderColor = SLXColor.borderStrong.cgColor
            addSubview(textField)
            addSubview(sendButton)
            NSLayoutConstraint.activate([
                heightAnchor.constraint(equalToConstant: 52),
                textField.leadingAnchor.constraint(equalTo: leadingAnchor, constant: 18),
                textField.trailingAnchor.constraint(equalTo: sendButton.leadingAnchor, constant: -10),
                textField.centerYAnchor.constraint(equalTo: centerYAnchor),
                sendButton.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -10),
                sendButton.centerYAnchor.constraint(equalTo: centerYAnchor),
                sendButton.widthAnchor.constraint(equalToConstant: 32),
                sendButton.heightAnchor.constraint(equalToConstant: 32)
            ])
        }
    }

    public override func layoutSubviews() {
        super.layoutSubviews()
        layer.cornerRadius = bounds.height / 2.0
    }
}

// MARK: - 6. SLXTabBarController (学生端 / 老师端 Tab 架构)
public final class SLXTabBarController: UITabBarController {

    public enum Role {
        case student // 首页 / AI小闪 / 圈子 / 翻译 / 我的
        case teacher // 圈子 / AI小闪 / 我的学生 / 我的
    }

    private let role: Role

    public init(role: Role = .student) {
        self.role = role
        super.init(nibName: nil, bundle: nil)
    }

    required init?(coder: NSCoder) {
        self.role = .student
        super.init(coder: coder)
    }

    public override func viewDidLoad() {
        super.viewDidLoad()
        setupTabs()
    }

    private func setupTabs() {
        switch role {
        case .student:
            viewControllers = [
                makeTab(title: "首页",   symbol: "house",               selectedSymbol: "house.fill"),
                makeTab(title: "AI小闪", symbol: "bolt.circle",         selectedSymbol: "bolt.circle.fill"),
                makeTab(title: "圈子",   symbol: "checkmark.square",    selectedSymbol: "checkmark.square.fill"),
                makeTab(title: "翻译",   symbol: "character.bubble",    selectedSymbol: "character.bubble.fill"),
                makeTab(title: "我的",   symbol: "face.smiling",        selectedSymbol: "face.smiling.fill")
            ]
        case .teacher:
            viewControllers = [
                makeTab(title: "圈子",     symbol: "checkmark.square",  selectedSymbol: "checkmark.square.fill"),
                makeTab(title: "AI小闪",   symbol: "bolt.circle",       selectedSymbol: "bolt.circle.fill"),
                makeTab(title: "我的学生", symbol: "person",            selectedSymbol: "person.fill"),
                makeTab(title: "我的",     symbol: "face.smiling",      selectedSymbol: "face.smiling.fill")
            ]
        }
    }

    private func makeTab(title: String, symbol: String, selectedSymbol: String) -> UINavigationController {
        let vc = UIViewController()
        vc.view.backgroundColor = SLXColor.bgPage
        vc.title = title
        let nav = UINavigationController(rootViewController: vc)
        nav.tabBarItem = UITabBarItem(
            title: title,
            image: UIImage(systemName: symbol),
            selectedImage: UIImage(systemName: selectedSymbol)
        )
        return nav
    }
}
