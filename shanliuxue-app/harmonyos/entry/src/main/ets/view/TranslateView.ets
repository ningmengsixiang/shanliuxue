import { SlxApi } from '../core/Api';
import { TranslationItem } from '../core/Models';
import { SLX_BORDER, SLX_DARK, SLX_PAGE, SLX_ORANGE, SLX_TEXT, SLX_TEXT_SECONDARY, SLX_WHITE, SLX_YELLOW } from './Theme';

@Component
export struct TranslateView {
  @State fromZh: boolean = true;
  @State input: string = '';
  @State result: string = '翻译结果会显示在这里';
  @State error: string = '';
  @State translating: boolean = false;
  @State history: TranslationItem[] = [];

  aboutToAppear(): void {
    this.loadHistory();
  }

  async loadHistory(): Promise<void> {
    const r = await SlxApi.getTranslationHistory();
    if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
      this.history = r.data.items;
    }
  }

  async translate(): Promise<void> {
    const text = this.input.trim();
    if (text.length === 0) {
      this.error = '请输入需要翻译的文字';
      return;
    }
    if (this.translating) {
      return;
    }
    this.translating = true;
    this.error = '';
    const r = await SlxApi.translate(text, this.fromZh ? 'zh' : 'en', this.fromZh ? 'en' : 'zh');
    this.translating = false;
    if (r.code === 200 && r.data !== undefined) {
      this.result = r.data.translatedText !== undefined ? r.data.translatedText : '（空）';
      this.input = '';
      this.loadHistory();
    } else {
      this.error = r.msg.length > 0 ? r.msg : '翻译失败，请稍后重试';
    }
  }

  build() {
    Scroll() {
      Column({ space: 12 }) {
        Column({ space: 4 }) {
          Text('闪留学翻译').fontSize(24).fontWeight(FontWeight.Bold).fontColor('#000000').width('100%')
          Text('出国游 · 考级 · 查单词 · 留学文书').fontSize(13).fontColor(SLX_TEXT).width('100%')
        }
        .width('100%').padding(18).backgroundColor(SLX_YELLOW).borderRadius(20).alignItems(HorizontalAlign.Start)

        Button(this.fromZh ? '中文 → 英文' : '英文 → 中文')
          .fontSize(14).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).width('100%').height(42).borderRadius(14)
          .onClick(() => { this.fromZh = !this.fromZh; this.result = '翻译结果会显示在这里'; })

        TextArea({ placeholder: '请输入要翻译的内容', text: this.input })
          .fontSize(15).height(130).backgroundColor(SLX_WHITE).borderRadius(16).border({ width: 1, color: SLX_BORDER }).padding(10)
          .onChange((value: string) => { this.input = value; })

        if (this.error.length > 0) {
          Text(this.error).fontSize(12).fontColor(SLX_ORANGE).width('100%')
        }

        Button(this.translating ? '翻译中…' : '立即翻译')
          .fontSize(15).fontColor('#FFFFFF').backgroundColor(SLX_DARK).height(46).borderRadius(14).width('100%')
          .onClick(() => { this.translate(); })

        Column({ space: 5 }) {
          Text('译文').fontSize(12).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT_SECONDARY).width('100%')
          Text(this.result).fontSize(15).fontColor(SLX_TEXT).width('100%')
        }
        .width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(16).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)

        Text('翻译历史').fontSize(17).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).width('100%')
        if (this.history.length === 0) {
          Text('暂无翻译记录').fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
        }
        ForEach(this.history, (h: TranslationItem, index: number) => {
          Column({ space: 4 }) {
            Text(h.sourceText !== undefined ? h.sourceText : '').fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
            Text(h.translatedText !== undefined ? h.translatedText : '').fontSize(14).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT).width('100%')
          }
          .width('100%').padding(12).backgroundColor(SLX_WHITE).borderRadius(12).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
        }, (h: TranslationItem, index: number) => 'th' + String(index))
      }
      .width('100%').padding({ left: 16, right: 16, top: 12, bottom: 24 })
    }
    .width('100%').height('100%').backgroundColor(SLX_PAGE)
  }
}
