//
//  SLXBusinessComponents.swift
//  ShanliuxueDesignSystem
//
//  闪留学 (Shanliuxue) 高频业务组件 (院校卡片 / 名师卡片 / 圈子瀑布流 / 商城卡片 / AI聊天气泡)
//

import UIKit

// MARK: - 1. SLXUniversityCell (院校列表卡片)
public final class SLXUniversityCell: UITableViewCell {

    public static let reuseID = "SLXUniversityCell"

    private let logoImageView: UIImageView = {
        let iv = UIImageView()
        iv.contentMode = .scaleAspectFit
        iv.layer.cornerRadius = 32
        iv.layer.borderWidth = 1
        iv.layer.borderColor = SLXColor.borderDefault.cgColor
        iv.clipsToBounds = true
        iv.backgroundColor = SLXColor.bgPrimary
        iv.translatesAutoresizingMaskIntoConstraints = false
        return iv
    }()

    private let cnNameLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.cardTitle
        lbl.textColor = SLXColor.textPrimary
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let enNameLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.caption
        lbl.textColor = SLXColor.textSecondary
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let locationLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.caption
        lbl.textColor = SLXColor.textTertiary
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let worldBadge = SLXBadgeLabel(preset: .worldRank, text: "世界")
    private let worldRankLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.caption
        lbl.textColor = SLXColor.textPrimary
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let regionBadge = SLXBadgeLabel(preset: .regionRank, text: "区域")
    private let regionRankLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.caption
        lbl.textColor = SLXColor.textPrimary
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let arrowImageView: UIImageView = {
        let iv = UIImageView(image: UIImage(systemName: "arrow.right"))
        iv.tintColor = SLXColor.textPrimary
        iv.contentMode = .scaleAspectFit
        iv.translatesAutoresizingMaskIntoConstraints = false
        return iv
    }()

    public override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        backgroundColor = SLXColor.bgPrimary
        setupLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    public func configure(cnName: String, enName: String, location: String, worldRank: String, regionRank: String, logo: UIImage? = nil) {
        cnNameLabel.text = cnName
        enNameLabel.text = enName
        locationLabel.text = location
        worldRankLabel.text = "世界综合排名：\(worldRank)"
        regionRankLabel.text = "区域综合排名：\(regionRank)"
        logoImageView.image = logo
    }

    private func setupLayout() {
        contentView.addSubview(logoImageView)
        contentView.addSubview(cnNameLabel)
        contentView.addSubview(enNameLabel)
        contentView.addSubview(locationLabel)
        contentView.addSubview(worldBadge)
        contentView.addSubview(worldRankLabel)
        contentView.addSubview(regionBadge)
        contentView.addSubview(regionRankLabel)
        contentView.addSubview(arrowImageView)

        NSLayoutConstraint.activate([
            logoImageView.leadingAnchor.constraint(equalTo: contentView.leadingAnchor, constant: SLXSpacing.pageHorizontal),
            logoImageView.topAnchor.constraint(equalTo: contentView.topAnchor, constant: SLXSpacing.lg),
            logoImageView.widthAnchor.constraint(equalToConstant: 64),
            logoImageView.heightAnchor.constraint(equalToConstant: 64),

            arrowImageView.trailingAnchor.constraint(equalTo: contentView.trailingAnchor, constant: -SLXSpacing.pageHorizontal),
            arrowImageView.topAnchor.constraint(equalTo: contentView.topAnchor, constant: 22),
            arrowImageView.widthAnchor.constraint(equalToConstant: 18),
            arrowImageView.heightAnchor.constraint(equalToConstant: 18),

            cnNameLabel.leadingAnchor.constraint(equalTo: logoImageView.trailingAnchor, constant: SLXSpacing.md),
            cnNameLabel.trailingAnchor.constraint(lessThanOrEqualTo: arrowImageView.leadingAnchor, constant: -SLXSpacing.sm),
            cnNameLabel.topAnchor.constraint(equalTo: logoImageView.topAnchor),

            enNameLabel.leadingAnchor.constraint(equalTo: cnNameLabel.leadingAnchor),
            enNameLabel.trailingAnchor.constraint(equalTo: contentView.trailingAnchor, constant: -SLXSpacing.pageHorizontal),
            enNameLabel.topAnchor.constraint(equalTo: cnNameLabel.bottomAnchor, constant: SLXSpacing.xs),

            locationLabel.leadingAnchor.constraint(equalTo: cnNameLabel.leadingAnchor),
            locationLabel.topAnchor.constraint(equalTo: enNameLabel.bottomAnchor, constant: SLXSpacing.xs),

            worldBadge.leadingAnchor.constraint(equalTo: cnNameLabel.leadingAnchor),
            worldBadge.topAnchor.constraint(equalTo: locationLabel.bottomAnchor, constant: SLXSpacing.sm),
            worldRankLabel.leadingAnchor.constraint(equalTo: worldBadge.trailingAnchor, constant: SLXSpacing.sm),
            worldRankLabel.centerYAnchor.constraint(equalTo: worldBadge.centerYAnchor),

            regionBadge.leadingAnchor.constraint(equalTo: cnNameLabel.leadingAnchor),
            regionBadge.topAnchor.constraint(equalTo: worldBadge.bottomAnchor, constant: SLXSpacing.xs),
            regionRankLabel.leadingAnchor.constraint(equalTo: regionBadge.trailingAnchor, constant: SLXSpacing.sm),
            regionRankLabel.centerYAnchor.constraint(equalTo: regionBadge.centerYAnchor),
            regionBadge.bottomAnchor.constraint(equalTo: contentView.bottomAnchor, constant: -SLXSpacing.lg)
        ])
    }
}

// MARK: - 2. SLXTeacherCell (资深名师卡片)
public final class SLXTeacherCell: UITableViewCell {

    public static let reuseID = "SLXTeacherCell"

    private let avatarView: UIImageView = {
        let iv = UIImageView()
        iv.contentMode = .scaleAspectFill
        iv.layer.cornerRadius = SLXRadius.sm
        iv.clipsToBounds = true
        iv.backgroundColor = SLXColor.bgSubtle
        iv.translatesAutoresizingMaskIntoConstraints = false
        return iv
    }()

    private let nameLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.cardTitle
        lbl.textColor = SLXColor.textPrimary
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let cityLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.caption
        lbl.textColor = SLXColor.textTertiary
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let badgeStack: UIStackView = {
        let st = UIStackView()
        st.axis = .horizontal
        st.spacing = SLXSpacing.xs
        st.translatesAutoresizingMaskIntoConstraints = false
        return st
    }()

    private let countryLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.caption
        lbl.textColor = SLXColor.textSecondary
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let specialtyLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.caption
        lbl.textColor = SLXColor.textSecondary
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    public override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        backgroundColor = SLXColor.bgPrimary
        setupLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    public func configure(name: String, city: String, isMaster: Bool, tags: [String], countries: String, specialty: String, avatar: UIImage? = nil) {
        nameLabel.text = name
        cityLabel.text = "📍\(city)"
        countryLabel.text = "擅长国家：\(countries)"
        specialtyLabel.text = "擅长业务：\(specialty)"
        avatarView.image = avatar

        badgeStack.arrangedSubviews.forEach { $0.removeFromSuperview() }
        if isMaster {
            badgeStack.addArrangedSubview(SLXBadgeLabel(preset: .masterTag, text: "大神"))
        }
        tags.prefix(2).forEach { tag in
            badgeStack.addArrangedSubview(SLXBadgeLabel(preset: .plainTag, text: tag))
        }
    }

    private func setupLayout() {
        contentView.addSubview(avatarView)
        contentView.addSubview(nameLabel)
        contentView.addSubview(cityLabel)
        contentView.addSubview(badgeStack)
        contentView.addSubview(countryLabel)
        contentView.addSubview(specialtyLabel)

        NSLayoutConstraint.activate([
            avatarView.leadingAnchor.constraint(equalTo: contentView.leadingAnchor, constant: SLXSpacing.pageHorizontal),
            avatarView.topAnchor.constraint(equalTo: contentView.topAnchor, constant: SLXSpacing.md),
            avatarView.bottomAnchor.constraint(lessThanOrEqualTo: contentView.bottomAnchor, constant: -SLXSpacing.md),
            avatarView.widthAnchor.constraint(equalToConstant: 80),
            avatarView.heightAnchor.constraint(equalToConstant: 88),

            nameLabel.leadingAnchor.constraint(equalTo: avatarView.trailingAnchor, constant: SLXSpacing.md),
            nameLabel.topAnchor.constraint(equalTo: avatarView.topAnchor),

            cityLabel.trailingAnchor.constraint(equalTo: contentView.trailingAnchor, constant: -SLXSpacing.pageHorizontal),
            cityLabel.centerYAnchor.constraint(equalTo: nameLabel.centerYAnchor),

            badgeStack.leadingAnchor.constraint(equalTo: nameLabel.leadingAnchor),
            badgeStack.topAnchor.constraint(equalTo: nameLabel.bottomAnchor, constant: SLXSpacing.xs),

            countryLabel.leadingAnchor.constraint(equalTo: nameLabel.leadingAnchor),
            countryLabel.trailingAnchor.constraint(equalTo: contentView.trailingAnchor, constant: -SLXSpacing.pageHorizontal),
            countryLabel.topAnchor.constraint(equalTo: badgeStack.bottomAnchor, constant: SLXSpacing.xs),

            specialtyLabel.leadingAnchor.constraint(equalTo: nameLabel.leadingAnchor),
            specialtyLabel.trailingAnchor.constraint(equalTo: countryLabel.trailingAnchor),
            specialtyLabel.topAnchor.constraint(equalTo: countryLabel.bottomAnchor, constant: SLXSpacing.xxs)
        ])
    }
}

// MARK: - 3. SLXWaterfallPostCell (圈子双列瀑布流卡片)
public final class SLXWaterfallPostCell: UICollectionViewCell {

    public static let reuseID = "SLXWaterfallPostCell"

    private let cardContainer = SLXCardView(style: .elevated, cornerRadius: SLXRadius.md)

    private let coverImageView: UIImageView = {
        let iv = UIImageView()
        iv.contentMode = .scaleAspectFill
        iv.clipsToBounds = true
        iv.layer.cornerRadius = SLXRadius.md
        iv.layer.maskedCorners = [.layerMinXMinYCorner, .layerMaxXMinYCorner]
        iv.backgroundColor = SLXColor.bgSubtle
        iv.translatesAutoresizingMaskIntoConstraints = false
        return iv
    }()

    private let titleLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.bodyMedium
        lbl.textColor = SLXColor.textPrimary
        lbl.numberOfLines = 2
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let authorAvatarView: UIImageView = {
        let iv = UIImageView()
        iv.contentMode = .scaleAspectFill
        iv.layer.cornerRadius = 10
        iv.clipsToBounds = true
        iv.backgroundColor = SLXColor.bgSubtle
        iv.translatesAutoresizingMaskIntoConstraints = false
        return iv
    }()

    private let authorNameLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.caption
        lbl.textColor = SLXColor.textSecondary
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let likeButton: UIButton = {
        let btn = UIButton(type: .system)
        btn.titleLabel?.font = SLXFont.caption
        btn.translatesAutoresizingMaskIntoConstraints = false
        return btn
    }()

    public override init(frame: CGRect) {
        super.init(frame: frame)
        setupLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    public func configure(title: String, author: String, likes: Int, isLiked: Bool, cover: UIImage? = nil) {
        titleLabel.text = title
        authorNameLabel.text = author
        coverImageView.image = cover

        let heartName = isLiked ? "heart.fill" : "heart"
        likeButton.setImage(UIImage(systemName: heartName), for: .normal)
        likeButton.tintColor = isLiked ? SLXColor.semanticRed : SLXColor.textSecondary
        likeButton.setTitle(" \(likes)", for: .normal)
        likeButton.setTitleColor(SLXColor.textSecondary, for: .normal)
    }

    private func setupLayout() {
        contentView.addSubview(cardContainer)
        cardContainer.addSubview(coverImageView)
        cardContainer.addSubview(titleLabel)
        cardContainer.addSubview(authorAvatarView)
        cardContainer.addSubview(authorNameLabel)
        cardContainer.addSubview(likeButton)

        NSLayoutConstraint.activate([
            cardContainer.topAnchor.constraint(equalTo: contentView.topAnchor),
            cardContainer.leadingAnchor.constraint(equalTo: contentView.leadingAnchor),
            cardContainer.trailingAnchor.constraint(equalTo: contentView.trailingAnchor),
            cardContainer.bottomAnchor.constraint(equalTo: contentView.bottomAnchor),

            coverImageView.topAnchor.constraint(equalTo: cardContainer.topAnchor),
            coverImageView.leadingAnchor.constraint(equalTo: cardContainer.leadingAnchor),
            coverImageView.trailingAnchor.constraint(equalTo: cardContainer.trailingAnchor),
            coverImageView.heightAnchor.constraint(equalTo: coverImageView.widthAnchor, multiplier: 1.15),

            titleLabel.topAnchor.constraint(equalTo: coverImageView.bottomAnchor, constant: SLXSpacing.sm),
            titleLabel.leadingAnchor.constraint(equalTo: cardContainer.leadingAnchor, constant: SLXSpacing.sm),
            titleLabel.trailingAnchor.constraint(equalTo: cardContainer.trailingAnchor, constant: -SLXSpacing.sm),

            authorAvatarView.topAnchor.constraint(equalTo: titleLabel.bottomAnchor, constant: SLXSpacing.sm),
            authorAvatarView.leadingAnchor.constraint(equalTo: titleLabel.leadingAnchor),
            authorAvatarView.widthAnchor.constraint(equalToConstant: 20),
            authorAvatarView.heightAnchor.constraint(equalToConstant: 20),
            authorAvatarView.bottomAnchor.constraint(equalTo: cardContainer.bottomAnchor, constant: -SLXSpacing.sm),

            authorNameLabel.leadingAnchor.constraint(equalTo: authorAvatarView.trailingAnchor, constant: SLXSpacing.xs),
            authorNameLabel.centerYAnchor.constraint(equalTo: authorAvatarView.centerYAnchor),

            likeButton.trailingAnchor.constraint(equalTo: titleLabel.trailingAnchor),
            likeButton.centerYAnchor.constraint(equalTo: authorAvatarView.centerYAnchor)
        ])
    }
}

// MARK: - 4. SLXProductCardCell (积分商城商品卡片)
public final class SLXProductCardCell: UICollectionViewCell {

    public static let reuseID = "SLXProductCardCell"

    private let cardContainer = SLXCardView(style: .elevated, cornerRadius: SLXRadius.md)

    private let coverImageView: UIImageView = {
        let iv = UIImageView()
        iv.contentMode = .scaleAspectFill
        iv.clipsToBounds = true
        iv.layer.cornerRadius = SLXRadius.md
        iv.layer.maskedCorners = [.layerMinXMinYCorner, .layerMaxXMinYCorner]
        iv.backgroundColor = SLXColor.bgSubtle
        iv.translatesAutoresizingMaskIntoConstraints = false
        return iv
    }()

    private let titleLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.bodyMedium
        lbl.textColor = SLXColor.textPrimary
        lbl.lineBreakMode = .byTruncatingTail
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let pointsLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.cardTitle
        lbl.textColor = SLXColor.semanticOrange
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    private let soldCountLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.caption
        lbl.textColor = SLXColor.textTertiary
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    public let cartButton: UIButton = {
        let btn = UIButton(type: .system)
        btn.setImage(UIImage(systemName: "cart"), for: .normal)
        btn.tintColor = SLXColor.textOnDark
        btn.backgroundColor = SLXColor.semanticOrange
        btn.layer.cornerRadius = 15
        btn.translatesAutoresizingMaskIntoConstraints = false
        return btn
    }()

    public override init(frame: CGRect) {
        super.init(frame: frame)
        setupLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    public func configure(title: String, points: Int, originalPrice: String, soldCount: Int) {
        titleLabel.text = title
        let attr = NSMutableAttributedString(
            string: "\(points)积分 ",
            attributes: [.foregroundColor: SLXColor.semanticOrange, .font: SLXFont.cardTitle]
        )
        attr.append(NSAttributedString(
            string: originalPrice,
            attributes: [
                .foregroundColor: SLXColor.textTertiary,
                .font: SLXFont.caption,
                .strikethroughStyle: NSUnderlineStyle.single.rawValue
            ]
        ))
        pointsLabel.attributedText = attr
        soldCountLabel.text = "\(soldCount)件已兑换"
    }

    private func setupLayout() {
        contentView.addSubview(cardContainer)
        cardContainer.addSubview(coverImageView)
        cardContainer.addSubview(titleLabel)
        cardContainer.addSubview(pointsLabel)
        cardContainer.addSubview(soldCountLabel)
        cardContainer.addSubview(cartButton)

        NSLayoutConstraint.activate([
            cardContainer.topAnchor.constraint(equalTo: contentView.topAnchor),
            cardContainer.leadingAnchor.constraint(equalTo: contentView.leadingAnchor),
            cardContainer.trailingAnchor.constraint(equalTo: contentView.trailingAnchor),
            cardContainer.bottomAnchor.constraint(equalTo: contentView.bottomAnchor),

            coverImageView.topAnchor.constraint(equalTo: cardContainer.topAnchor),
            coverImageView.leadingAnchor.constraint(equalTo: cardContainer.leadingAnchor),
            coverImageView.trailingAnchor.constraint(equalTo: cardContainer.trailingAnchor),
            coverImageView.heightAnchor.constraint(equalTo: coverImageView.widthAnchor),

            titleLabel.topAnchor.constraint(equalTo: coverImageView.bottomAnchor, constant: SLXSpacing.sm),
            titleLabel.leadingAnchor.constraint(equalTo: cardContainer.leadingAnchor, constant: SLXSpacing.sm),
            titleLabel.trailingAnchor.constraint(equalTo: cardContainer.trailingAnchor, constant: -SLXSpacing.sm),

            pointsLabel.topAnchor.constraint(equalTo: titleLabel.bottomAnchor, constant: SLXSpacing.xs),
            pointsLabel.leadingAnchor.constraint(equalTo: titleLabel.leadingAnchor),

            soldCountLabel.topAnchor.constraint(equalTo: pointsLabel.bottomAnchor, constant: SLXSpacing.xs),
            soldCountLabel.leadingAnchor.constraint(equalTo: titleLabel.leadingAnchor),
            soldCountLabel.bottomAnchor.constraint(equalTo: cardContainer.bottomAnchor, constant: -SLXSpacing.sm),

            cartButton.trailingAnchor.constraint(equalTo: titleLabel.trailingAnchor),
            cartButton.centerYAnchor.constraint(equalTo: soldCountLabel.topAnchor),
            cartButton.widthAnchor.constraint(equalToConstant: 30),
            cartButton.heightAnchor.constraint(equalToConstant: 30)
        ])
    }
}

// MARK: - 5. SLXChatBubbleView (AI 小闪聊天气泡)
public final class SLXChatBubbleView: UIView {

    public enum Sender {
        case ai     // 白底 + 柔和投影 + 深色文字
        case user   // 纯黑 #000000 底 + 白色文字
    }

    private let messageLabel: UILabel = {
        let lbl = UILabel()
        lbl.font = SLXFont.body
        lbl.numberOfLines = 0
        lbl.translatesAutoresizingMaskIntoConstraints = false
        return lbl
    }()

    public init(sender: Sender, text: String) {
        super.init(frame: .zero)
        translatesAutoresizingMaskIntoConstraints = false
        layer.cornerRadius = SLXRadius.md
        messageLabel.text = text

        switch sender {
        case .ai:
            backgroundColor = SLXColor.bgPrimary
            messageLabel.textColor = SLXColor.textPrimary
            SLXShadow.applyCardShadow(to: layer)
        case .user:
            backgroundColor = SLXColor.brandBlack
            messageLabel.textColor = SLXColor.textOnDark
        }

        addSubview(messageLabel)
        NSLayoutConstraint.activate([
            messageLabel.topAnchor.constraint(equalTo: topAnchor, constant: SLXSpacing.md),
            messageLabel.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -SLXSpacing.md),
            messageLabel.leadingAnchor.constraint(equalTo: leadingAnchor, constant: SLXSpacing.lg),
            messageLabel.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -SLXSpacing.lg)
        ])
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
