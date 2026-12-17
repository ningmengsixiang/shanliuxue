//
//  SLXExtendedComponents.ets
//  ShanliuxueDesignSystem (HarmonyOS NEXT - ArkTS / ArkUI)
//
//  闪留学 (Shanliuxue) 鸿蒙原生完整通用基础组件与专属业务组件扩展
//

import { SLXColor, SLXFont, SLXSpacing, SLXRadius, SLXBorder } from '../tokens/SLXTokens'

// MARK: - 1. SLXNavigationBar (统一导航栏)
@Component
export struct SLXNavigationBar {
  @Prop title: string = ''
  @Prop isTransparent: boolean = false
  @Prop rightActionText: string = ''
  onBack?: () => void
  onRightAction?: () => void

  build() {
    Column() {
      Stack({ alignContent: Alignment.Center }) {
        Row() {
          SymbolGlyph($r('sys.symbol.chevron_left'))
            .fontSize(24)
            .fontColor([SLXColor.textPrimary])
            .onClick(() => this.onBack?.())

          Blank()

          if (this.rightActionText.length > 0) {
            Text(this.rightActionText)
              .fontSize(SLXFont.bodyMedium.size)
              .fontWeight(SLXFont.bodyMedium.weight)
              .fontColor(SLXColor.textPrimary)
              .onClick(() => this.onRightAction?.())
          }
        }
        .width('100%')
        .padding({ left: SLXSpacing.md, right: SLXSpacing.pageHorizontal })

        Text(this.title)
          .fontSize(SLXFont.navTitle.size)
          .fontWeight(SLXFont.navTitle.weight)
          .fontColor(SLXColor.textPrimary)
      }
      .width('100%')
      .height(44)
      .backgroundColor(this.isTransparent ? 'transparent' : SLXColor.bgPrimary)

      if (!this.isTransparent) {
        Divider().strokeWidth(SLXBorder.hairlineWidth).color(SLXColor.borderDefault)
      }
    }
  }
}

// MARK: - 2. SLXCheckbox (筛选黄勾 / 商城橙勾)
export enum SLXCheckboxTheme {
  BrandYellow,
  SemanticOrange
}

@Component
export struct SLXCheckbox {
  @Link checked: boolean
  @Prop theme: SLXCheckboxTheme = SLXCheckboxTheme.BrandYellow

  private getBgColor(): string {
    if (!this.checked) return SLXColor.bgPrimary
    return this.theme === SLXCheckboxTheme.BrandYellow ? SLXColor.brandYellow : SLXColor.semanticOrange
  }

  private getBorderColor(): string {
    if (!this.checked) return SLXColor.borderDefault
    return this.theme === SLXCheckboxTheme.BrandYellow ? SLXColor.brandBlack : SLXColor.semanticOrange
  }

  build() {
    Stack({ alignContent: Alignment.Center }) {
      if (this.checked) {
        SymbolGlyph($r('sys.symbol.checkmark'))
          .fontSize(12)
          .fontColor([this.theme === SLXCheckboxTheme.BrandYellow ? SLXColor.brandBlack : SLXColor.textOnDark])
      }
    }
    .width(20)
    .height(20)
    .borderRadius(10)
    .backgroundColor(this.getBgColor())
    .border({ width: 1.5, color: this.getBorderColor() })
    .onClick(() => {
      this.checked = !this.checked
    })
  }
}

// MARK: - 3. SLXFormRow (标准表单行)
@Component
export struct SLXFormRow {
  @Prop title: string = ''
  @Prop required: boolean = false
  @Prop value: string = ''
  @Prop placeholder: string = '请选择'
  @Prop showArrow: boolean = true
  onTap?: () => void

  build() {
    Column() {
      Row() {
        Row({ space: 2 }) {
          Text(this.title)
            .fontSize(SLXFont.bodyMedium.size)
            .fontWeight(SLXFont.bodyMedium.weight)
            .fontColor(SLXColor.textPrimary)
          if (this.required) {
            Text('*')
              .fontSize(SLXFont.bodyMedium.size)
              .fontColor(SLXColor.semanticRed)
          }
        }

        Blank()

        Row({ space: SLXSpacing.xs }) {
          Text(this.value.length > 0 ? this.value : this.placeholder)
            .fontSize(SLXFont.body.size)
            .fontColor(this.value.length > 0 ? SLXColor.textPrimary : SLXColor.textTertiary)
          if (this.showArrow) {
            SymbolGlyph($r('sys.symbol.chevron_right'))
              .fontSize(14)
              .fontColor([SLXColor.textTertiary])
          }
        }
      }
      .width('100%')
      .height(52)
      .padding({ left: SLXSpacing.pageHorizontal, right: SLXSpacing.pageHorizontal })

      Divider()
        .strokeWidth(SLXBorder.hairlineWidth)
        .color(SLXColor.borderDefault)
        .margin({ left: SLXSpacing.pageHorizontal, right: SLXSpacing.pageHorizontal })
    }
    .backgroundColor(SLXColor.bgPrimary)
    .onClick(() => this.onTap?.())
  }
}

// MARK: - 4. SLXStepper (商城数量步进器)
@Component
export struct SLXStepper {
  @Link count: number

  build() {
    Row() {
      Text('−')
        .layoutWeight(1)
        .height('100%')
        .textAlign(TextAlign.Center)
        .fontSize(SLXFont.bodyMedium.size)
        .fontColor(SLXColor.textSecondary)
        .onClick(() => {
          if (this.count > 1) this.count -= 1
        })

      Text(`${this.count}`)
        .layoutWeight(1)
        .height('100%')
        .textAlign(TextAlign.Center)
        .fontSize(SLXFont.caption.size)
        .fontColor(SLXColor.textPrimary)
        .backgroundColor(SLXColor.bgPage)

      Text('+')
        .layoutWeight(1)
        .height('100%')
        .textAlign(TextAlign.Center)
        .fontSize(SLXFont.bodyMedium.size)
        .fontColor(SLXColor.textSecondary)
        .onClick(() => {
          this.count += 1
        })
    }
    .width(84)
    .height(26)
    .borderRadius(SLXRadius.xs)
    .border({ width: 1, color: SLXColor.borderDefault })
    .clip(true)
  }
}

// MARK: - 5. SLXSegmentTabBar (品牌黄短条分段 Tab)
@Component
export struct SLXSegmentTabBar {
  @Prop titles: string[] = []
  @Link selectedIndex: number

  build() {
    Row() {
      ForEach(this.titles, (title: string, idx: number) => {
        Column({ space: 4 }) {
          Text(title)
            .fontSize(idx === this.selectedIndex ? SLXFont.cardTitle.size : SLXFont.body.size)
            .fontWeight(idx === this.selectedIndex ? SLXFont.cardTitle.weight : SLXFont.body.weight)
            .fontColor(idx === this.selectedIndex ? SLXColor.textPrimary : SLXColor.textSecondary)

          Rect()
            .width(20)
            .height(4)
            .radius(2)
            .fill(idx === this.selectedIndex ? SLXColor.brandYellow : 'transparent')
        }
        .layoutWeight(1)
        .height('100%')
        .justifyContent(FlexAlign.Center)
        .onClick(() => {
          this.selectedIndex = idx
        })
      })
    }
    .width('100%')
    .height(44)
    .padding({ left: SLXSpacing.sm, right: SLXSpacing.sm })
    .backgroundColor(SLXColor.bgPrimary)
  }
}

// MARK: - 6. SLXDailyTaskRow (专属组件: 积分每日任务行)
@Component
export struct SLXDailyTaskRow {
  @Prop title: string = ''
  @Prop rewardPoints: number = 0
  @Prop actionText: string = '去关注'
  @Prop isClaimable: boolean = false
  @Prop iconSymbol: Resource = $r('sys.symbol.heart')
  onAction?: () => void

  build() {
    Row({ space: SLXSpacing.md }) {
      Stack({ alignContent: Alignment.Center }) {
        Circle().width(44).height(44).fill(SLXColor.brandYellowSoft)
        SymbolGlyph(this.iconSymbol).fontSize(20).fontColor([SLXColor.textPrimary])
      }

      Column({ space: 2 }) {
        Text(this.title)
          .fontSize(SLXFont.bodyMedium.size)
          .fontWeight(SLXFont.bodyMedium.weight)
          .fontColor(SLXColor.textPrimary)
        Text(`奖励：${this.rewardPoints}积分`)
          .fontSize(SLXFont.caption.size)
          .fontColor(SLXColor.textTertiary)
      }
      .layoutWeight(1)
      .alignItems(HorizontalAlign.Start)

      Text(this.actionText)
        .fontSize(SLXFont.caption.size)
        .fontColor(SLXColor.textPrimary)
        .backgroundColor(this.isClaimable ? SLXColor.brandYellow : SLXColor.bgSubtle)
        .borderRadius(SLXRadius.pill)
        .padding({ left: 16, right: 16, top: 6, bottom: 6 })
        .onClick(() => this.onAction?.())
    }
    .width('100%')
    .height(64)
    .backgroundColor(SLXColor.bgPrimary)
  }
}

// MARK: - 7. SLXPKCompareRow (专属组件: 院校大PK红蓝指标对比行)
@Component
export struct SLXPKCompareRow {
  @Prop leftValue: string = ''
  @Prop metricTitle: string = ''
  @Prop rightValue: string = ''

  build() {
    Row() {
      Text(this.leftValue)
        .layoutWeight(1)
        .textAlign(TextAlign.Center)
        .fontSize(SLXFont.bodyMedium.size)
        .fontWeight(SLXFont.bodyMedium.weight)
        .fontColor('#E60044')

      Text(this.metricTitle)
        .layoutWeight(1)
        .textAlign(TextAlign.Center)
        .fontSize(SLXFont.bodyMedium.size)
        .fontWeight(SLXFont.bodyMedium.weight)
        .fontColor(SLXColor.textPrimary)

      Text(this.rightValue)
        .layoutWeight(1)
        .textAlign(TextAlign.Center)
        .fontSize(SLXFont.bodyMedium.size)
        .fontWeight(SLXFont.bodyMedium.weight)
        .fontColor('#007AFF')
    }
    .width('100%')
    .height(40)
  }
}
