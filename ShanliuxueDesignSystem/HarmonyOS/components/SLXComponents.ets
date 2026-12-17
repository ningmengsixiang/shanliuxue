//
//  SLXComponents.ets
//  ShanliuxueDesignSystem (HarmonyOS NEXT - ArkTS / ArkUI)
//
//  闪留学 (Shanliuxue) 鸿蒙原生核心可复用组件库
//

import {
  SLXColor,
  SLXFont,
  SLXSpacing,
  SLXRadius,
  SLXBorder,
  SLXShadow
} from '../tokens/SLXTokens'

// MARK: - 1. SLXButton (胶囊按钮)
export enum SLXButtonStyle {
  PrimaryYellow,
  PrimaryDark,
  Outline,
  Ghost
}

@Component
export struct SLXButton {
  @Prop title: string = ''
  @Prop btnStyle: SLXButtonStyle = SLXButtonStyle.PrimaryYellow
  @Prop btnEnabled: boolean = true
  onTap?: () => void

  private getBgColor(): string {
    switch (this.btnStyle) {
      case SLXButtonStyle.PrimaryYellow: return SLXColor.brandYellow
      case SLXButtonStyle.PrimaryDark:   return SLXColor.surfaceDark
      case SLXButtonStyle.Outline:       return SLXColor.bgPrimary
      case SLXButtonStyle.Ghost:         return 'transparent'
    }
  }

  private getTextColor(): string {
    switch (this.btnStyle) {
      case SLXButtonStyle.PrimaryYellow: return SLXColor.brandBlack
      case SLXButtonStyle.PrimaryDark:   return SLXColor.textOnDark
      case SLXButtonStyle.Outline:       return SLXColor.textPrimary
      case SLXButtonStyle.Ghost:         return SLXColor.textSecondary
    }
  }

  build() {
    Button(this.title, { type: ButtonType.Capsule })
      .enabled(this.btnEnabled)
      .height(48)
      .padding({ left: 20, right: 20 })
      .backgroundColor(this.getBgColor())
      .fontColor(this.getTextColor())
      .fontSize(SLXFont.cardTitle.size)
      .fontWeight(SLXFont.cardTitle.weight)
      .border(this.btnStyle === SLXButtonStyle.Outline ? {
        width: 1,
        color: SLXColor.borderDefault
      } : undefined)
      .onClick(() => {
        this.onTap?.()
      })
  }
}

// MARK: - 2. SLXCard (卡片容器)
export enum SLXCardStyle {
  Elevated,
  SignatureBordered,
  DarkFeature,
  SoftYellow
}

@Component
export struct SLXCard {
  @Prop cardStyle: SLXCardStyle = SLXCardStyle.Elevated
  @Prop radius: number = SLXRadius.lg
  @BuilderParam content: () => void

  private getBgColor(): string {
    switch (this.cardStyle) {
      case SLXCardStyle.Elevated:
      case SLXCardStyle.SignatureBordered:
        return SLXColor.bgPrimary
      case SLXCardStyle.DarkFeature:
        return SLXColor.surfaceDark
      case SLXCardStyle.SoftYellow:
        return SLXColor.brandYellowSoft
    }
  }

  build() {
    Column() {
      this.content()
    }
    .backgroundColor(this.getBgColor())
    .borderRadius(this.radius)
    .border(this.cardStyle === SLXCardStyle.SignatureBordered ? {
      width: SLXBorder.signatureWidth,
      color: SLXColor.borderStrong
    } : undefined)
    .shadow(this.cardStyle === SLXCardStyle.Elevated || this.cardStyle === SLXCardStyle.SoftYellow
      ? SLXShadow.card
      : undefined)
  }
}

// MARK: - 3. SLXBadge (标签徽章)
export enum SLXBadgePreset {
  WorldRank,
  RegionRank,
  SprintSchool,
  CoreSchool,
  SafeSchool,
  MasterTag,
  PlainTag
}

@Component
export struct SLXBadge {
  @Prop text: string = ''
  @Prop preset: SLXBadgePreset = SLXBadgePreset.WorldRank

  private getBgColor(): string {
    switch (this.preset) {
      case SLXBadgePreset.WorldRank:    return SLXColor.brandBlack
      case SLXBadgePreset.RegionRank:   return SLXColor.brandYellow
      case SLXBadgePreset.SprintSchool: return SLXColor.semanticOrange
      case SLXBadgePreset.CoreSchool:   return SLXColor.brandYellow
      case SLXBadgePreset.SafeSchool:   return SLXColor.bgSubtle
      case SLXBadgePreset.MasterTag:    return SLXColor.semanticOrange
      case SLXBadgePreset.PlainTag:     return SLXColor.bgPage
    }
  }

  private getTextColor(): string {
    switch (this.preset) {
      case SLXBadgePreset.WorldRank:
      case SLXBadgePreset.SprintSchool:
      case SLXBadgePreset.MasterTag:
        return SLXColor.textOnDark
      case SLXBadgePreset.RegionRank:
      case SLXBadgePreset.CoreSchool:
        return SLXColor.brandBlack
      case SLXBadgePreset.SafeSchool:
      case SLXBadgePreset.PlainTag:
        return SLXColor.textSecondary
    }
  }

  private isTierPreset(): boolean {
    return this.preset === SLXBadgePreset.SprintSchool ||
      this.preset === SLXBadgePreset.CoreSchool ||
      this.preset === SLXBadgePreset.SafeSchool
  }

  build() {
    Text(this.text)
      .fontSize(SLXFont.badge.size)
      .fontWeight(SLXFont.badge.weight)
      .fontColor(this.getTextColor())
      .backgroundColor(this.getBgColor())
      .borderRadius(this.isTierPreset() ? SLXRadius.sm : SLXRadius.xs)
      .padding({
        left: this.isTierPreset() ? 12 : 8,
        right: this.isTierPreset() ? 12 : 8,
        top: this.isTierPreset() ? 5 : 3,
        bottom: this.isTierPreset() ? 5 : 3
      })
  }
}

// MARK: - 4. SLXSectionHeader (带品牌闪光笔刷的栏目标题)
@Component
export struct SLXSectionHeader {
  @Prop title: string = ''
  @Prop actionText: string = '更多 >'
  @Prop showAction: boolean = true
  onAction?: () => void

  build() {
    Row() {
      Stack({ alignContent: Alignment.BottomEnd }) {
        Rect()
          .width(26)
          .height(7)
          .radius(3)
          .fill(SLXColor.brandYellow)
          .rotate({ angle: -4 })
          .margin({ right: -6, bottom: 2 })

        Text(this.title)
          .fontSize(SLXFont.sectionTitle.size)
          .fontWeight(SLXFont.sectionTitle.weight)
          .fontColor(SLXColor.textPrimary)
      }

      Blank()

      if (this.showAction) {
        Text(this.actionText)
          .fontSize(SLXFont.body.size)
          .fontColor(SLXColor.textSecondary)
          .onClick(() => {
            this.onAction?.()
          })
      }
    }
    .width('100%')
    .constraintSize({ minHeight: 36 })
  }
}

// MARK: - 5. SLXSearchBar (胶囊搜索框 & 2vp黑框输入栏)
export enum SLXSearchBarStyle {
  SubtleGray,
  SignatureInput
}

@Component
export struct SLXSearchBar {
  @Link text: string
  @Prop placeholder: string = '综合搜索'
  @Prop barStyle: SLXSearchBarStyle = SLXSearchBarStyle.SubtleGray
  onSubmit?: () => void

  build() {
    if (this.barStyle === SLXSearchBarStyle.SubtleGray) {
      Row() {
        SymbolGlyph($r('sys.symbol.magnifyingglass'))
          .fontSize(18)
          .fontColor([SLXColor.textPrimary])
          .margin({ right: SLXSpacing.sm })

        TextInput({ placeholder: this.placeholder, text: this.text })
          .layoutWeight(1)
          .backgroundColor('transparent')
          .placeholderColor(SLXColor.textTertiary)
          .fontColor(SLXColor.textPrimary)
          .fontSize(SLXFont.body.size)
          .onChange((val: string) => {
            this.text = val
          })
          .onSubmit(() => {
            this.onSubmit?.()
          })
      }
      .width('100%')
      .height(40)
      .padding({ left: 14, right: 14 })
      .backgroundColor(SLXColor.bgPage)
      .borderRadius(SLXRadius.pill)
    } else {
      Row() {
        TextInput({ placeholder: this.placeholder, text: this.text })
          .layoutWeight(1)
          .backgroundColor('transparent')
          .placeholderColor(SLXColor.textTertiary)
          .fontColor(SLXColor.textPrimary)
          .fontSize(SLXFont.body.size)
          .onChange((val: string) => {
            this.text = val
          })
          .onSubmit(() => {
            this.onSubmit?.()
          })

        Button({ type: ButtonType.Circle }) {
          SymbolGlyph($r('sys.symbol.arrow_right'))
            .fontSize(16)
            .fontColor([SLXColor.brandBlack])
        }
        .width(32)
        .height(32)
        .backgroundColor(SLXColor.brandYellow)
        .onClick(() => {
          this.onSubmit?.()
        })
      }
      .width('100%')
      .height(52)
      .padding({ left: 18, right: 10 })
      .backgroundColor(SLXColor.bgPrimary)
      .borderRadius(SLXRadius.pill)
      .border({
        width: SLXBorder.signatureWidth,
        color: SLXColor.borderStrong
      })
    }
  }
}
