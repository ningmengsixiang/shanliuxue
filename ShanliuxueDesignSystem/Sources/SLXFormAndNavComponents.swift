//
//  SLXFormAndNavComponents.swift
//  ShanliuxueDesignSystem (iOS - Swift UIKit)
//
//  闪留学 (Shanliuxue) 完整通用基础组件与专属业务组件扩展
//

import UIKit

// MARK: - 1. SLXNavigationBar (统一导航栏: 透明渐变/纯白模式)
public final class SLXNavigationBar: UIView {

    public let backButton: UIButton = {
        let btn = UIButton(type: .system)
        btn.setImage(UIImage(systemName: "chevron.left"), for: .normal)
        btn.tintColor = SLXColor.textPrimary
        btn.translatesAutoresizingMaskIntoConstraints = false
        return btn
    }()

    public let titleLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.navTitle
        lbl.textColor = SLXColor.textPrimary
        lbl.textAlignment = .center
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    public let rightActionButton: UIButton = {
        let btn = UIButton(type: .system)
        btn.titleLabel?.font = SLXFont.bodyMedium
        btn.setTitleColor(SLXColor.textPrimary, for: .normal)
        btn.tintColor = SLXColor.textPrimary
        btn.translatesAutoresizingMaskIntoConstraints = false
        return btn
    }()

    private let bottomHairline: UIView = {
        let v = UIView()
        v.backgroundColor = SLXColor.borderDefault
        v.translatesAutoresizingMaskIntoConstraints = false
        return v
    }()

    public init(title: String, isTransparent: Bool = false, rightTitle: String? = nil) {
        super.init(frame: .zero)
        translatesAutoresizingMaskIntoConstraints = false
        titleLabel.text = title
        backgroundColor = isTransparent ? .clear : SLXColor.bgPrimary
        bottomHairline.isHidden = isTransparent
        if let rightTitle = rightTitle {
            rightActionButton.setTitle(rightTitle, for: .normal)
        } else {
            rightActionButton.isHidden = true
        }
        setupLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    private func setupLayout() {
        addSubview(backButton)
        addSubview(titleLabel)
        addSubview(rightActionButton)
        addSubview(bottomHairline)

        NSLayoutConstraint.activate([
            heightAnchor.constraint(equalToConstant: 44),

            backButton.leadingAnchor.constraint(equalTo: leadingAnchor, constant: SLXSpacing.md),
            backButton.centerYAnchor.constraint(equalTo: centerYAnchor),
            backButton.widthAnchor.constraint(equalToConstant: 32),
            backButton.heightAnchor.constraint(equalToConstant: 32),

            titleLabel.centerXAnchor.constraint(equalTo: centerXAnchor),
            titleLabel.centerYAnchor.constraint(equalTo: centerYAnchor),
            titleLabel.leadingAnchor.constraint(greaterThanOrEqualTo: backButton.trailingAnchor, constant: SLXSpacing.sm),

            rightActionButton.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -SLXSpacing.pageHorizontal),
            rightActionButton.centerYAnchor.constraint(equalTo: centerYAnchor),

            bottomHairline.leadingAnchor.constraint(equalTo: leadingAnchor),
            bottomHairline.trailingAnchor.constraint(equalTo: trailingAnchor),
            bottomHairline.bottomAnchor.constraint(equalTo: bottomAnchor),
            bottomHairline.heightAnchor.constraint(equalToConstant: SLXBorder.hairlineWidth)
        ])
    }
}

// MARK: - 2. SLXCheckbox (单选/多选勾选框: 筛选黄勾 / 商城橙勾)
public final class SLXCheckbox: UIControl {

    public enum Theme {
        case brandYellow    // 筛选弹窗 (#FFF202 底 + 黑边框黑勾)
        case semanticOrange // 购物车 (#FF682C 实心底 + 白勾)
    }

    public var isChecked: Bool = false {
        didSet { updateAppearance() }
    }

    private let theme: Theme
    private let checkImageView: UIImageView = {
        let iv = UIImageView(image: UIImage(systemName: "checkmark", withConfiguration: UIImage.SymbolConfiguration(pointSize: 11, weight: .bold)))
        iv.contentMode = .scaleAspectFit
        iv.translatesAutoresizingMaskIntoConstraints = false
        return iv
    }()

    public init(theme: Theme = .brandYellow, isChecked: Bool = false) {
        self.theme = theme
        self.isChecked = isChecked
        super.init(frame: .zero)
        translatesAutoresizingMaskIntoConstraints = false
        layer.cornerRadius = 10
        addSubview(checkImageView)
        NSLayoutConstraint.activate([
            widthAnchor.constraint(equalToConstant: 20),
            heightAnchor.constraint(equalToConstant: 20),
            checkImageView.centerXAnchor.constraint(equalTo: centerXAnchor),
            checkImageView.centerYAnchor.constraint(equalTo: centerYAnchor)
        ])
        addTarget(self, action: #selector(toggleChecked), for: .touchUpInside)
        updateAppearance()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    @objc private func toggleChecked() {
        isChecked.toggle()
        sendActions(for: .valueChanged)
    }

    private func updateAppearance() {
        checkImageView.isHidden = !isChecked
        if isChecked {
            switch theme {
            case .brandYellow:
                backgroundColor = SLXColor.brandYellow
                layer.borderWidth = 1.5
                layer.borderColor = SLXColor.brandBlack.cgColor
                checkImageView.tintColor = SLXColor.brandBlack
            case .semanticOrange:
                backgroundColor = SLXColor.semanticOrange
                layer.borderWidth = 0
                checkImageView.tintColor = SLXColor.textOnDark
            }
        } else {
            backgroundColor = SLXColor.bgPrimary
            layer.borderWidth = 1.2
            layer.borderColor = SLXColor.borderDefault.cgColor
        }
    }
}

// MARK: - 3. SLXFormRowView (预约/认证标准表单行)
public final class SLXFormRowView: UIControl {

    private let titleLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.bodyMedium
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let valueLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.body
        lbl.textAlignment = .right
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let chevronView: UIImageView = {
        let iv = UIImageView(image: UIImage(systemName: "chevron.right"))
        iv.tintColor = SLXColor.textTertiary
        iv.contentMode = .scaleAspectFit
        iv.translatesAutoresizingMaskIntoConstraints = false
        return iv
    }()

    private let hairline: UIView = {
        let v = UIView()
        v.backgroundColor = SLXColor.borderDefault
        v.translatesAutoresizingMaskIntoConstraints = false
        return v
    }()

    public init(title: String, required: Bool = false, value: String? = nil, placeholder: String = "请选择", showArrow: Bool = true) {
        super.init(frame: .zero)
        translatesAutoresizingMaskIntoConstraints = false
        backgroundColor = SLXColor.bgPrimary

        let attr = NSMutableAttributedString(string: title, attributes: [.foregroundColor: SLXColor.textPrimary, .font: SLXFont.bodyMedium])
        if required {
            attr.append(NSAttributedString(string: " *", attributes: [.foregroundColor: SLXColor.semanticRed, .font: SLXFont.bodyMedium]))
        }
        titleLabel.attributedText = attr
        setValue(value, placeholder: placeholder)
        chevronView.isHidden = !showArrow
        setupLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    public func setValue(_ value: String?, placeholder: String = "请选择") {
        if let value = value, !value.isEmpty {
            valueLabel.text = value
            valueLabel.textColor = SLXColor.textPrimary
        } else {
            valueLabel.text = placeholder
            valueLabel.textColor = SLXColor.textTertiary
        }
    }

    private func setupLayout() {
        addSubview(titleLabel)
        addSubview(valueLabel)
        addSubview(chevronView)
        addSubview(hairline)

        NSLayoutConstraint.activate([
            heightAnchor.constraint(equalToConstant: 52),
            titleLabel.leadingAnchor.constraint(equalTo: leadingAnchor, constant: SLXSpacing.pageHorizontal),
            titleLabel.centerYAnchor.constraint(equalTo: centerYAnchor),

            chevronView.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -SLXSpacing.pageHorizontal),
            chevronView.centerYAnchor.constraint(equalTo: centerYAnchor),
            chevronView.widthAnchor.constraint(equalToConstant: 12),
            chevronView.heightAnchor.constraint(equalToConstant: 14),

            valueLabel.trailingAnchor.constraint(equalTo: chevronView.isHidden ? trailingAnchor : chevronView.leadingAnchor, constant: chevronView.isHidden ? -SLXSpacing.pageHorizontal : -SLXSpacing.xs),
            valueLabel.leadingAnchor.constraint(greaterThanOrEqualTo: titleLabel.trailingAnchor, constant: SLXSpacing.md),
            valueLabel.centerYAnchor.constraint(equalTo: centerYAnchor),

            hairline.leadingAnchor.constraint(equalTo: leadingAnchor, constant: SLXSpacing.pageHorizontal),
            hairline.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -SLXSpacing.pageHorizontal),
            hairline.bottomAnchor.constraint(equalTo: bottomAnchor),
            hairline.heightAnchor.constraint(equalToConstant: SLXBorder.hairlineWidth)
        ])
    }
}

// MARK: - 4. SLXStepperView (商城数量步进器 - [1] +)
public final class SLXStepperView: UIView {

    public var count: Int = 1 {
        didSet { countLabel.text = "\(count)" }
    }
    public var onCountChanged: ((Int) -> Void)?

    private let minusButton = UIButton(type: .system)
    private let plusButton = UIButton(type: .system)
    private let countLabel = UILabel()

    public override init(frame: CGRect) {
        super.init(frame: frame)
        translatesAutoresizingMaskIntoConstraints = false
        layer.cornerRadius = 4
        layer.borderWidth = 1
        layer.borderColor = SLXColor.borderDefault.cgColor
        clipsToBounds = true
        setupLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    private func setupLayout() {
        minusButton.setTitle("−", for: .normal)
        plusButton.setTitle("+", for: .normal)
        [minusButton, plusButton].forEach {
            $0.setTitleColor(SLXColor.textSecondary, for: .normal)
            $0.titleLabel?.font = SLXFont.bodyMedium
            $0.translatesAutoresizingMaskIntoConstraints = false
        }
        minusButton.addTarget(self, action: #selector(tapMinus), for: .touchUpInside)
        plusButton.addTarget(self, action: #selector(tapPlus), for: .touchUpInside)

        countLabel.text = "\(count)"
        countLabel.font = SLXFont.caption
        countLabel.textColor = SLXColor.textPrimary
        countLabel.textAlignment = .center
        countLabel.backgroundColor = SLXColor.bgPage
        countLabel.translatesAutoresizingMaskIntoConstraints = false

        let stack = UIStackView(arrangedSubviews: [minusButton, countLabel, plusButton])
        stack.axis = .horizontal
        stack.distribution = .fillEqually
        stack.translatesAutoresizingMaskIntoConstraints = false
        addSubview(stack)

        NSLayoutConstraint.activate([
            widthAnchor.constraint(equalToConstant: 84),
            heightAnchor.constraint(equalToConstant: 26),
            stack.topAnchor.constraint(equalTo: topAnchor),
            stack.bottomAnchor.constraint(equalTo: bottomAnchor),
            stack.leadingAnchor.constraint(equalTo: leadingAnchor),
            stack.trailingAnchor.constraint(equalTo: trailingAnchor)
        ])
    }

    @objc private func tapMinus() {
        guard count > 1 else { return }
        count -= 1
        onCountChanged?(count)
    }

    @objc private func tapPlus() {
        count += 1
        onCountChanged?(count)
    }
}

// MARK: - 5. SLXSegmentTabBar (带品牌黄色短条指示器的分段 Tab)
public final class SLXSegmentTabBar: UIView {

    public var selectedIndex: Int = 0 {
        didSet { updateSelection() }
    }
    public var onSelect: ((Int) -> Void)?

    private var buttons: [UIButton] = []
    private let indicatorView: UIView = {
        let v = UIView()
        v.backgroundColor = SLXColor.brandYellow
        v.layer.cornerRadius = 2
        return v
    }()

    public init(titles: [String]) {
        super.init(frame: .zero)
        translatesAutoresizingMaskIntoConstraints = false
        backgroundColor = SLXColor.bgPrimary

        let stack = UIStackView()
        stack.axis = .horizontal
        stack.distribution = .fillEqually
        stack.translatesAutoresizingMaskIntoConstraints = false
        addSubview(stack)
        addSubview(indicatorView)

        titles.enumerated().forEach { idx, title in
            let btn = UIButton(type: .system)
            btn.setTitle(title, for: .normal)
            btn.tag = idx
            btn.addTarget(self, action: #selector(didTapTab(_:)), for: .touchUpInside)
            buttons.append(btn)
            stack.addArrangedSubview(btn)
        }

        NSLayoutConstraint.activate([
            heightAnchor.constraint(equalToConstant: 44),
            stack.topAnchor.constraint(equalTo: topAnchor),
            stack.bottomAnchor.constraint(equalTo: bottomAnchor),
            stack.leadingAnchor.constraint(equalTo: leadingAnchor, constant: SLXSpacing.sm),
            stack.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -SLXSpacing.sm)
        ])
        updateSelection()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    @objc private func didTapTab(_ sender: UIButton) {
        selectedIndex = sender.tag
        onSelect?(selectedIndex)
    }

    private func updateSelection() {
        for (idx, btn) in buttons.enumerated() {
            let active = idx == selectedIndex
            btn.setTitleColor(active ? SLXColor.textPrimary : SLXColor.textSecondary, for: .normal)
            btn.titleLabel?.font = active ? SLXFont.cardTitle : SLXFont.body
        }
        setNeedsLayout()
    }

    public override func layoutSubviews() {
        super.layoutSubviews()
        guard selectedIndex < buttons.count else { return }
        let target = buttons[selectedIndex]
        let frameInSelf = target.convert(target.bounds, to: self)
        UIView.animate(withDuration: 0.2) {
            self.indicatorView.frame = CGRect(x: frameInSelf.midX - 10, y: self.bounds.height - 6, width: 20, height: 4)
        }
    }
}

// MARK: - 6. SLXBottomActionBar (底部悬浮操作栏: 详情页 / 发布页 / 购物车)
public final class SLXBottomActionBar: UIView {

    public init(leftView: UIView, primaryButton: SLXButton) {
        super.init(frame: .zero)
        translatesAutoresizingMaskIntoConstraints = false
        backgroundColor = SLXColor.bgPrimary
        layer.borderWidth = SLXBorder.hairlineWidth
        layer.borderColor = SLXColor.borderDefault.cgColor

        leftView.translatesAutoresizingMaskIntoConstraints = false
        addSubview(leftView)
        addSubview(primaryButton)

        NSLayoutConstraint.activate([
            heightAnchor.constraint(greaterThanOrEqualToConstant: 64),
            leftView.leadingAnchor.constraint(equalTo: leadingAnchor, constant: SLXSpacing.pageHorizontal),
            leftView.centerYAnchor.constraint(equalTo: centerYAnchor),

            primaryButton.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -SLXSpacing.pageHorizontal),
            primaryButton.centerYAnchor.constraint(equalTo: centerYAnchor),
            primaryButton.heightAnchor.constraint(equalToConstant: 44),
            primaryButton.leadingAnchor.constraint(greaterThanOrEqualTo: leftView.trailingAnchor, constant: SLXSpacing.md)
        ])
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

// MARK: - 7. SLXDailyTaskRow (专属组件: 积分每日任务行)
public final class SLXDailyTaskRow: UIView {

    public enum Status {
        case todo(String)       // 灰底白字/黑字胶囊 ("去关注", "去浏览")
        case claimable(String)  // #FFF202 品牌黄胶囊 ("领取")
    }

    public init(icon: UIImage?, title: String, rewardPoints: Int, status: Status, onTap: (() -> Void)? = nil) {
        super.init(frame: .zero)
        translatesAutoresizingMaskIntoConstraints = false
        backgroundColor = SLXColor.bgPrimary

        let iconBg = UIView()
        iconBg.backgroundColor = SLXColor.brandYellowSoft
        iconBg.layer.cornerRadius = 22
        iconBg.translatesAutoresizingMaskIntoConstraints = false

        let iv = UIImageView(image: icon)
        iv.tintColor = SLXColor.textPrimary
        iv.contentMode = .scaleAspectFit
        iv.translatesAutoresizingMaskIntoConstraints = false
        iconBg.addSubview(iv)

        let titleLbl = UILabel()
        titleLbl.text = title
        titleLbl.font = SLXFont.bodyMedium
        titleLbl.textColor = SLXColor.textPrimary

        let subLbl = UILabel()
        subLbl.text = "奖励：\(rewardPoints)积分"
        subLbl.font = SLXFont.caption
        subLbl.textColor = SLXColor.textTertiary

        let textStack = UIStackView(arrangedSubviews: [titleLbl, subLbl])
        textStack.axis = .vertical
        textStack.spacing = 2
        textStack.translatesAutoresizingMaskIntoConstraints = false

        let actionBtn = UIButton(type: .system)
        actionBtn.titleLabel?.font = SLXFont.caption
        actionBtn.layer.cornerRadius = 15
        actionBtn.contentEdgeInsets = UIEdgeInsets(top: 6, left: 16, bottom: 6, right: 16)
        actionBtn.translatesAutoresizingMaskIntoConstraints = false

        switch status {
        case .todo(let text):
            actionBtn.setTitle(text, for: .normal)
            actionBtn.backgroundColor = SLXColor.bgSubtle
            actionBtn.setTitleColor(SLXColor.textPrimary, for: .normal)
        case .claimable(let text):
            actionBtn.setTitle(text, for: .normal)
            actionBtn.backgroundColor = SLXColor.brandYellow
            actionBtn.setTitleColor(SLXColor.brandBlack, for: .normal)
        }

        addSubview(iconBg)
        addSubview(textStack)
        addSubview(actionBtn)

        NSLayoutConstraint.activate([
            heightAnchor.constraint(equalToConstant: 64),
            iconBg.leadingAnchor.constraint(equalTo: leadingAnchor),
            iconBg.centerYAnchor.constraint(equalTo: centerYAnchor),
            iconBg.widthAnchor.constraint(equalToConstant: 44),
            iconBg.heightAnchor.constraint(equalToConstant: 44),

            iv.centerXAnchor.constraint(equalTo: iconBg.centerXAnchor),
            iv.centerYAnchor.constraint(equalTo: iconBg.centerYAnchor),
            iv.widthAnchor.constraint(equalToConstant: 20),
            iv.heightAnchor.constraint(equalToConstant: 20),

            textStack.leadingAnchor.constraint(equalTo: iconBg.trailingAnchor, constant: SLXSpacing.md),
            textStack.centerYAnchor.constraint(equalTo: centerYAnchor),

            actionBtn.trailingAnchor.constraint(equalTo: trailingAnchor),
            actionBtn.centerYAnchor.constraint(equalTo: centerYAnchor)
        ])
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

// MARK: - 8. SLXPKCompareRow (专属组件: 院校大PK红蓝双侧指标对比行)
public final class SLXPKCompareRow: UIView {

    public init(leftValue: String, metricTitle: String, rightValue: String) {
        super.init(frame: .zero)
        translatesAutoresizingMaskIntoConstraints = false

        let leftLbl = UILabel()
        leftLbl.text = leftValue
        leftLbl.font = SLXFont.bodyMedium
        leftLbl.textColor = UIColor(hex: "#E60044") // PK Red
        leftLbl.textAlignment = .center

        let centerLbl = UILabel()
        centerLbl.text = metricTitle
        centerLbl.font = SLXFont.bodyMedium
        centerLbl.textColor = SLXColor.textPrimary
        centerLbl.textAlignment = .center

        let rightLbl = UILabel()
        rightLbl.text = rightValue
        rightLbl.font = SLXFont.bodyMedium
        rightLbl.textColor = UIColor(hex: "#007AFF") // PK Blue
        rightLbl.textAlignment = .center

        let stack = UIStackView(arrangedSubviews: [leftLbl, centerLbl, rightLbl])
        stack.axis = .horizontal
        stack.distribution = .fillEqually
        stack.translatesAutoresizingMaskIntoConstraints = false
        addSubview(stack)

        NSLayoutConstraint.activate([
            heightAnchor.constraint(equalToConstant: 40),
            stack.topAnchor.constraint(equalTo: topAnchor),
            stack.bottomAnchor.constraint(equalTo: bottomAnchor),
            stack.leadingAnchor.constraint(equalTo: leadingAnchor),
            stack.trailingAnchor.constraint(equalTo: trailingAnchor)
        ])
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
