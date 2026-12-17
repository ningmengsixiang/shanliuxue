//
//  SLXBusinessComponents.ets
//  ShanliuxueDesignSystem (HarmonyOS NEXT - ArkTS / ArkUI)
//
//  闪留学 (Shanliuxue) 鸿蒙原生高频业务组件
//

import { SLXColor, SLXFont, SLXSpacing, SLXRadius, SLXShadow } from '../tokens/SLXTokens'
import { SLXBadge, SLXBadgePreset, SLXCard, SLXCardStyle } from './SLXComponents'

// MARK: - 1. SLXUniversityItem (院校列表卡片)
@Component
export struct SLXUniversityItem {
  @Prop cnName: string = ''
  @Prop enName: string = ''
  @Prop location: string = ''
  @Prop worldRank: string = ''
  @Prop regionRank: string = ''
  @Prop logo: ResourceStr = ''
  onTap?: () => void

  build() {
    Row({ space: SLXSpacing.md }) {
      Image(this.logo)
        .width(64)
        .height(64)
        .objectFit(ImageFit.Contain)
        .borderRadius(32)
        .border({ width: 1, color: SLXColor.borderDefault })
        .backgroundColor(SLXColor.bgPrimary)

      Column({ space: SLXSpacing.xs }) {
        Row() {
          Text(this.cnName)
            .fontSize(SLXFont.cardTitle.size)
            .fontWeight(SLXFont.cardTitle.weight)
            .fontColor(SLXColor.textPrimary)
            .maxLines(1)
            .textOverflow({ overflow: TextOverflow.Ellipsis })
            .layoutWeight(1)

          SymbolGlyph($r('sys.symbol.arrow_right'))
            .fontSize(18)
            .fontColor([SLXColor.textPrimary])
        }
        .width('100%')

        Text(this.enName)
          .fontSize(SLXFont.caption.size)
          .fontColor(SLXColor.textSecondary)
          .maxLines(1)
          .textOverflow({ overflow: TextOverflow.Ellipsis })

        Text(this.location)
          .fontSize(SLXFont.caption.size)
          .fontColor(SLXColor.textTertiary)

        Row({ space: SLXSpacing.sm }) {
          SLXBadge({ text: '世界', preset: SLXBadgePreset.WorldRank })
          Text(`世界综合排名：${this.worldRank}`)
            .fontSize(SLXFont.caption.size)
            .fontColor(SLXColor.textPrimary)
        }
        .margin({ top: SLXSpacing.xs })

        Row({ space: SLXSpacing.sm }) {
          SLXBadge({ text: '区域', preset: SLXBadgePreset.RegionRank })
          Text(`区域综合排名：${this.regionRank}`)
            .fontSize(SLXFont.caption.size)
            .fontColor(SLXColor.textPrimary)
        }
      }
      .layoutWeight(1)
      .alignItems(HorizontalAlign.Start)
    }
    .width('100%')
    .padding({
      left: SLXSpacing.pageHorizontal,
      right: SLXSpacing.pageHorizontal,
      top: SLXSpacing.lg,
      bottom: SLXSpacing.lg
    })
    .backgroundColor(SLXColor.bgPrimary)
    .alignItems(VerticalAlign.Top)
    .onClick(() => this.onTap?.())
  }
}

// MARK: - 2. SLXTeacherItem (资深名师卡片)
@Component
export struct SLXTeacherItem {
  @Prop name: string = ''
  @Prop city: string = ''
  @Prop isMaster: boolean = true
  @Prop tags: string[] = []
  @Prop countries: string = ''
  @Prop specialty: string = ''
  @Prop avatar: ResourceStr = ''
  onTap?: () => void

  build() {
    Row({ space: SLXSpacing.md }) {
      Image(this.avatar)
        .width(80)
        .height(88)
        .objectFit(ImageFit.Cover)
        .borderRadius(SLXRadius.sm)
        .backgroundColor(SLXColor.bgSubtle)

      Column({ space: SLXSpacing.xs }) {
        Row() {
          Text(this.name)
            .fontSize(SLXFont.cardTitle.size)
            .fontWeight(SLXFont.cardTitle.weight)
            .fontColor(SLXColor.textPrimary)
          Blank()
          Text(`📍${this.city}`)
            .fontSize(SLXFont.caption.size)
            .fontColor(SLXColor.textTertiary)
        }
        .width('100%')

        Row({ space: SLXSpacing.xs }) {
          if (this.isMaster) {
            SLXBadge({ text: '大神', preset: SLXBadgePreset.MasterTag })
          }
          ForEach(this.tags.slice(0, 2), (tag: string) => {
            SLXBadge({ text: tag, preset: SLXBadgePreset.PlainTag })
          })
        }

        Text(`擅长国家：${this.countries}`)
          .fontSize(SLXFont.caption.size)
          .fontColor(SLXColor.textSecondary)
          .maxLines(1)
          .textOverflow({ overflow: TextOverflow.Ellipsis })

        Text(`擅长业务：${this.specialty}`)
          .fontSize(SLXFont.caption.size)
          .fontColor(SLXColor.textSecondary)
          .maxLines(1)
          .textOverflow({ overflow: TextOverflow.Ellipsis })
      }
      .layoutWeight(1)
      .alignItems(HorizontalAlign.Start)
    }
    .width('100%')
    .padding({
      left: SLXSpacing.pageHorizontal,
      right: SLXSpacing.pageHorizontal,
      top: SLXSpacing.md,
      bottom: SLXSpacing.md
    })
    .backgroundColor(SLXColor.bgPrimary)
    .alignItems(VerticalAlign.Top)
    .onClick(() => this.onTap?.())
  }
}

// MARK: - 3. SLXWaterfallPostCard (圈子双列瀑布流卡片)
@Component
export struct SLXWaterfallPostCard {
  @Prop title: string = ''
  @Prop author: string = ''
  @Prop likes: number = 0
  @Prop isLiked: boolean = false
  @Prop cover: ResourceStr = ''
  onTap?: () => void
  onLikeTap?: () => void

  build() {
    SLXCard({ cardStyle: SLXCardStyle.Elevated, radius: SLXRadius.md }) {
      Image(this.cover)
        .width('100%')
        .aspectRatio(0.87)
        .objectFit(ImageFit.Cover)
        .borderRadius({ topLeft: SLXRadius.md, topRight: SLXRadius.md })
        .backgroundColor(SLXColor.bgSubtle)

      Column({ space: SLXSpacing.sm }) {
        Text(this.title)
          .fontSize(SLXFont.bodyMedium.size)
          .fontWeight(SLXFont.bodyMedium.weight)
          .fontColor(SLXColor.textPrimary)
          .maxLines(2)
          .textOverflow({ overflow: TextOverflow.Ellipsis })

        Row() {
          Row({ space: SLXSpacing.xs }) {
            Circle()
              .width(20)
              .height(20)
              .fill(SLXColor.bgSubtle)
            Text(this.author)
              .fontSize(SLXFont.caption.size)
              .fontColor(SLXColor.textSecondary)
              .maxLines(1)
          }

          Blank()

          Row({ space: 2 }) {
            SymbolGlyph(this.isLiked ? $r('sys.symbol.heart_fill') : $r('sys.symbol.heart'))
              .fontSize(14)
              .fontColor([this.isLiked ? SLXColor.semanticRed : SLXColor.textSecondary])
            Text(`${this.likes}`)
              .fontSize(SLXFont.caption.size)
              .fontColor(SLXColor.textSecondary)
          }
          .onClick(() => this.onLikeTap?.())
        }
        .width('100%')
      }
      .padding(SLXSpacing.sm)
    }
    .onClick(() => this.onTap?.())
  }
}

// MARK: - 4. SLXProductCard (积分商城商品卡片)
@Component
export struct SLXProductCard {
  @Prop title: string = ''
  @Prop points: number = 0
  @Prop originalPrice: string = ''
  @Prop soldCount: number = 0
  @Prop cover: ResourceStr = ''
  onTap?: () => void
  onCartTap?: () => void

  build() {
    SLXCard({ cardStyle: SLXCardStyle.Elevated, radius: SLXRadius.md }) {
      Image(this.cover)
        .width('100%')
        .aspectRatio(1)
        .objectFit(ImageFit.Cover)
        .borderRadius({ topLeft: SLXRadius.md, topRight: SLXRadius.md })
        .backgroundColor(SLXColor.bgSubtle)

      Column({ space: SLXSpacing.xs }) {
        Text(this.title)
          .fontSize(SLXFont.bodyMedium.size)
          .fontWeight(SLXFont.bodyMedium.weight)
          .fontColor(SLXColor.textPrimary)
          .maxLines(1)
          .textOverflow({ overflow: TextOverflow.Ellipsis })

        Row({ space: SLXSpacing.xs }) {
          Text(`${this.points}积分`)
            .fontSize(SLXFont.cardTitle.size)
            .fontWeight(SLXFont.cardTitle.weight)
            .fontColor(SLXColor.semanticOrange)
          Text(this.originalPrice)
            .fontSize(SLXFont.caption.size)
            .fontColor(SLXColor.textTertiary)
            .decoration({ type: TextDecorationType.LineThrough })
        }

        Row() {
          Text(`${this.soldCount}件已兑换`)
            .fontSize(SLXFont.caption.size)
            .fontColor(SLXColor.textTertiary)
          Blank()
          Button({ type: ButtonType.Circle }) {
            SymbolGlyph($r('sys.symbol.cart'))
              .fontSize(15)
              .fontColor([SLXColor.textOnDark])
          }
          .width(30)
          .height(30)
          .backgroundColor(SLXColor.semanticOrange)
          .onClick(() => this.onCartTap?.())
        }
        .width('100%')
      }
      .padding(SLXSpacing.sm)
    }
    .onClick(() => this.onTap?.())
  }
}

// MARK: - 5. SLXChatBubble (AI 小闪聊天气泡)
export enum SLXChatSender {
  AI,
  User
}

@Component
export struct SLXChatBubble {
  @Prop text: string = ''
  @Prop sender: SLXChatSender = SLXChatSender.AI

  build() {
    Text(this.text)
      .fontSize(SLXFont.body.size)
      .lineHeight(SLXFont.body.lineHeight)
      .fontColor(this.sender === SLXChatSender.User ? SLXColor.textOnDark : SLXColor.textPrimary)
      .backgroundColor(this.sender === SLXChatSender.User ? SLXColor.brandBlack : SLXColor.bgPrimary)
      .borderRadius(SLXRadius.md)
      .padding({
        left: SLXSpacing.lg,
        right: SLXSpacing.lg,
        top: SLXSpacing.md,
        bottom: SLXSpacing.md
      })
      .shadow(this.sender === SLXChatSender.AI ? SLXShadow.card : undefined)
  }
}
