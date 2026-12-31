import { SlxApi } from '../core/Api';
import { TopicHotItem } from '../core/Models';
import { SLX_BORDER, SLX_DARK, SLX_PAGE, SLX_TEXT, SLX_TEXT_SECONDARY, SLX_WHITE } from './Theme';

@Component
export struct PublishView {
  onBack: () => void = () => {};
  onPublished: () => void = () => {};
  @State title: string = '';
  @State bodyText: string = '';
  @State topicId: string = '';
  @State topics: TopicHotItem[] = [];
  @State submitting: boolean = false;
  @State message: string = '';

  aboutToAppear(): void {
    this.loadHot();
  }

  async loadHot(): Promise<void> {
    const r = await SlxApi.getHot();
    if (r.code === 200 && r.data !== undefined && r.data.hotSpots !== undefined) {
      this.topics = r.data.hotSpots;
      if (this.topics.length > 0 && this.topics[0].topicId !== undefined) {
        this.topicId = this.topics[0].topicId;
      }
    }
  }

  async publish(): Promise<void> {
    if (this.title.trim().length === 0 || this.bodyText.trim().length === 0) {
      this.message = '请填写标题和正文';
      return;
    }
    if (this.submitting) {
      return;
    }
    this.submitting = true;
    const r = await SlxApi.createPost(this.title.trim(), this.bodyText.trim(), this.topicId);
    this.submitting = false;
    if (r.code === 200) {
      this.message = '发布成功，已在「发现」展示';
      this.onPublished();
    } else {
      this.message = r.msg.length > 0 ? r.msg : '发布失败';
    }
  }

  build() {
    Column() {
      Row() {
        Button('‹ 返回')
          .fontSize(13).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).height(32)
          .onClick(() => { this.onBack(); })
        Text('发布动态').fontSize(18).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).margin({ left: 10 }).layoutWeight(1)
      }.width('100%').padding({ left: 12, right: 12, top: 10, bottom: 8 })

      Scroll() {
        Column({ space: 12 }) {
          Text('标题').fontSize(12).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT_SECONDARY).width('100%')
          TextInput({ placeholder: '一句话概括你的分享（最多 100 字）', text: this.title })
            .fontSize(15).height(46).backgroundColor(SLX_WHITE).borderRadius(12).border({ width: 1, color: SLX_BORDER })
            .onChange((v: string) => { if (v.length <= 100) { this.title = v; } })
          Text('正文').fontSize(12).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT_SECONDARY).width('100%')
          TextArea({ placeholder: '分享你的留学经验、选校心得或提问', text: this.bodyText })
            .fontSize(15).height(160).backgroundColor(SLX_WHITE).borderRadius(12).border({ width: 1, color: SLX_BORDER }).padding(10)
            .onChange((v: string) => { this.bodyText = v; })
          Text('选择话题').fontSize(12).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT_SECONDARY).width('100%')
          Flex({ wrap: FlexWrap.Wrap }) {
            ForEach(this.topics, (t: TopicHotItem, index: number) => {
              Button((t.title !== undefined ? t.title : '话题') + (t.heat !== undefined ? ' ' + t.heat : ''))
                .fontSize(12).fontColor(this.topicId === t.topicId ? '#000000' : SLX_TEXT)
                .backgroundColor(this.topicId === t.topicId ? '#FFF202' : SLX_WHITE)
                .border({ width: 1, color: SLX_BORDER }).height(32).margin({ right: 8, bottom: 8 })
                .onClick(() => { this.topicId = t.topicId !== undefined ? t.topicId : ''; })
            }, (t: TopicHotItem, index: number) => 'topic' + String(index))
          }.width('100%')
          if (this.message.length > 0) {
            Text(this.message).fontSize(13).fontColor(SLX_TEXT).width('100%')
          }
          Button(this.submitting ? '发布中…' : '发布')
            .fontSize(15).fontColor('#FFFFFF').backgroundColor(SLX_DARK).height(46).borderRadius(14).width('100%')
            .onClick(() => { this.publish(); })
        }
        .width('100%').padding({ left: 16, right: 16, top: 8, bottom: 24 })
      }.layoutWeight(1).width('100%')
    }
    .width('100%').height('100%').backgroundColor(SLX_PAGE)
  }
}
