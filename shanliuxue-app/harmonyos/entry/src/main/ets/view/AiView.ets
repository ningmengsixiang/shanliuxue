import { SlxApi } from '../core/Api';
import { SLX_BORDER, SLX_DARK, SLX_PAGE, SLX_TEXT, SLX_TEXT_SECONDARY, SLX_WHITE, SLX_YELLOW } from './Theme';

interface ChatLine {
  role: string;
  content: string;
}

@Component
export struct AiView {
  @State loading: boolean = true;
  @State quotaText: string = '';
  @State prompts: string[] = [];
  @State lines: ChatLine[] = [];
  @State input: string = '';
  @State sending: boolean = false;
  private sessionId: string = '';

  aboutToAppear(): void {
    this.load();
  }

  async load(): Promise<void> {
    this.loading = true;
    const r = await SlxApi.getAiHome();
    if (r.code === 200 && r.data !== undefined) {
      const remain = r.data.quotaRemaining !== undefined ? r.data.quotaRemaining : 0;
      const total = r.data.quotaTotal !== undefined ? r.data.quotaTotal : 8000;
      this.quotaText = '今日剩余额度 ' + String(remain) + ' / ' + String(total);
      this.prompts = r.data.quickPrompts !== undefined ? r.data.quickPrompts : [];
    } else {
      this.lines = [{ role: 'assistant', content: r.msg.length > 0 ? r.msg : 'AI 小闪暂时不可用，请稍后重试' }];
    }
    if (this.lines.length === 0) {
      this.lines = [{ role: 'assistant', content: '你好，我是 AI 小闪。选校定位、文书准备、申请时间线都可以问我。' }];
    }
    this.loading = false;
  }

  async send(text: string): Promise<void> {
    const q = text.trim();
    if (q.length === 0 || this.sending) {
      return;
    }
    this.input = '';
    this.sending = true;
    this.lines = this.lines.concat([{ role: 'user', content: q }]);
    if (this.sessionId.length === 0) {
      const s = await SlxApi.createAiSession(q.substring(0, Math.min(24, q.length)));
      if (s.code === 200 && s.data !== undefined) {
        this.sessionId = s.data.sessionId;
      }
    }
    if (this.sessionId.length === 0) {
      this.lines = this.lines.concat([{ role: 'assistant', content: '网络开小差了，暂时无法连接 AI 小闪，请稍后重试。' }]);
      this.sending = false;
      return;
    }
    const r = await SlxApi.sendAiMessage(this.sessionId, q);
    if (r.code === 200 && r.data !== undefined) {
      if (r.data.quotaRemaining !== undefined) {
        this.quotaText = '今日剩余额度 ' + String(r.data.quotaRemaining);
      }
      const added: ChatLine[] = [];
      if (r.data.messages !== undefined) {
        r.data.messages.forEach((m) => {
          if (m.role !== undefined && m.role.toLowerCase() !== 'user' && m.content !== undefined) {
            added.push({ role: 'assistant', content: m.content });
          }
        });
      }
      if (added.length === 0) {
        added.push({ role: 'assistant', content: '小闪已收到你的问题，正在整理建议，请稍后再试。' });
      }
      this.lines = this.lines.concat(added);
    } else {
      this.lines = this.lines.concat([{ role: 'assistant', content: r.msg.length > 0 ? r.msg : 'AI 小闪暂时不可用，请稍后重试' }]);
    }
    this.sending = false;
  }

  build() {
    Column() {
      Column({ space: 4 }) {
        Text('AI 小闪').fontSize(24).fontWeight(FontWeight.Bold).fontColor('#000000').width('100%')
        Text('你的留学 AI 伙伴，选校 / 文书 / 申请规划随时问').fontSize(12).fontColor(SLX_TEXT).width('100%')
        Text(this.quotaText).fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
      }
      .width('100%').padding({ left: 16, right: 16, top: 14, bottom: 14 }).backgroundColor(SLX_YELLOW)

      if (this.prompts.length > 0) {
        Scroll() {
          Row({ space: 8 }) {
            ForEach(this.prompts, (p: string, index: number) => {
              Button(p)
                .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).height(32)
                .onClick(() => { this.send(p); })
            }, (p: string, index: number) => 'p' + String(index))
          }.padding({ left: 14, right: 14, top: 8, bottom: 4 })
        }.scrollable(ScrollDirection.Horizontal).scrollBar(BarState.Off).width('100%')
      }

      Scroll() {
        Column({ space: 12 }) {
          if (this.loading) {
            Text('正在加载 AI 小闪…').fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
          }
          ForEach(this.lines, (line: ChatLine, index: number) => {
            Row() {
              if (line.role === 'user') { Blank() }
              Text(line.content)
                .fontSize(14).fontColor(line.role === 'user' ? '#FFFFFF' : SLX_TEXT)
                .backgroundColor(line.role === 'user' ? '#000000' : SLX_WHITE)
                .borderRadius(14).padding(12).constraintSize({ maxWidth: '82%' })
              if (line.role !== 'user') { Blank() }
            }.width('100%')
          }, (line: ChatLine, index: number) => 'm' + String(index))
        }
        .width('100%').padding({ left: 14, right: 14, top: 8, bottom: 12 })
      }
      .layoutWeight(1).width('100%')

      Row({ space: 8 }) {
        TextInput({ placeholder: '问问小闪：英国硕士申请时间线？', text: this.input })
          .fontSize(14).backgroundColor(SLX_WHITE).borderRadius(14).layoutWeight(1).height(44)
          .onChange((value: string) => { this.input = value; })
        Button(this.sending ? '发送中' : '发送')
          .fontSize(14).fontColor('#FFFFFF').backgroundColor(SLX_DARK).height(44).borderRadius(14)
          .onClick(() => { this.send(this.input); })
      }
      .width('100%').padding({ left: 12, right: 12, top: 6, bottom: 10 }).backgroundColor(SLX_WHITE)
    }
    .width('100%').height('100%').backgroundColor(SLX_PAGE)
  }
}
