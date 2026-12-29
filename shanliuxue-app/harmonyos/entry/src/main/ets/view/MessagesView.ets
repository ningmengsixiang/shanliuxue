import { SlxApi } from '../core/Api';
import { MessageItem } from '../core/Models';
import { dateShort } from '../core/Format';
import { SLX_BORDER, SLX_PAGE, SLX_RED, SLX_TEXT, SLX_TEXT_SECONDARY, SLX_WHITE, SLX_YELLOW_SOFT } from './Theme';

@Component
export struct MessagesView {
  @State loading: boolean = true;
  @State error: string = '';
  @State notice: string = '';
  @State messages: MessageItem[] = [];

  aboutToAppear(): void {
    this.load();
  }

  async load(): Promise<void> {
    this.loading = true;
    this.error = '';
    const r = await SlxApi.getMessages();
    this.loading = false;
    if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
      this.messages = r.data.items;
    } else {
      this.messages = [];
      this.error = r.msg.length > 0 ? r.msg : '消息加载失败';
    }
  }

  unreadCount(): number {
    let count = 0;
    this.messages.forEach((m: MessageItem) => {
      if (m.read !== true) {
        count++;
      }
    });
    return count;
  }

  typeName(type: string | undefined): string {
    if (type === 'SYSTEM') {
      return '系统';
    }
    if (type === 'APPOINTMENT') {
      return '预约';
    }
    if (type === 'ORDER') {
      return '订单';
    }
    if (type === 'INTERACTION') {
      return '互动';
    }
    return '通知';
  }

  async markRead(id: string): Promise<void> {
    const r = await SlxApi.markMessageRead(id);
    if (r.code === 200) {
      this.load();
    }
  }

  async markAllRead(): Promise<void> {
    const r = await SlxApi.markAllRead();
    if (r.code === 200) {
      this.notice = '已全部标为已读';
      this.load();
    } else {
      this.notice = r.msg.length > 0 ? r.msg : '操作失败';
    }
  }

  build() {
    Column() {
      Row() {
        Text('消息').fontSize(22).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
        Blank()
        Button('刷新')
          .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).height(32)
          .onClick(() => {
            this.load();
          })
        Button('全部已读')
          .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).height(32).margin({ left: 8 })
          .onClick(() => {
            this.markAllRead();
          })
      }.width('100%').padding({ left: 16, right: 16, top: 10, bottom: 6 })

      Scroll() {
        Column({ space: 10 }) {
          if (this.loading) {
            Text('正在加载消息…').fontSize(14).fontColor(SLX_TEXT_SECONDARY).width('100%')
          }
          if (this.error.length > 0) {
            Text(this.error).fontSize(14).fontColor(SLX_RED).width('100%')
          }
          if (this.notice.length > 0) {
            Text(this.notice).fontSize(13).fontColor(SLX_TEXT).width('100%').padding(12).backgroundColor(SLX_YELLOW_SOFT).borderRadius(12)
          }
          if (!this.loading && this.error.length === 0) {
            Text(this.messages.length === 0 ? '暂无消息' : '共 ' + this.messages.length + ' 条消息 · ' + this.unreadCount() + ' 条未读')
              .fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
          }
          ForEach(this.messages, (m: MessageItem) => {
            Column({ space: 4 }) {
              Row({ space: 6 }) {
                if (m.read !== true) {
                  Text('●').fontSize(11).fontColor(SLX_RED)
                }
                Text(m.title !== undefined ? m.title : '系统消息')
                  .fontSize(15).fontWeight(FontWeight.Bold).fontColor(m.read === true ? SLX_TEXT_SECONDARY : SLX_TEXT).layoutWeight(1)
              }.width('100%')
              Text(this.typeName(m.type) + ' · ' + dateShort(m.createdAt !== undefined ? m.createdAt : ''))
                .fontSize(11).fontColor(SLX_TEXT_SECONDARY).width('100%')
              Text(m.body !== undefined ? m.body : (m.subtitle !== undefined ? m.subtitle : '点击查看详情'))
                .fontSize(13).fontColor(SLX_TEXT_SECONDARY).lineHeight(19).width('100%')
              if (m.read !== true) {
                Text('点击标为已读').fontSize(11).fontColor(SLX_TEXT_SECONDARY).width('100%')
              }
            }
            .width('100%')
            .padding(14)
            .backgroundColor(m.read === true ? SLX_WHITE : SLX_YELLOW_SOFT)
            .borderRadius(16)
            .border({ width: 1, color: SLX_BORDER })
            .alignItems(HorizontalAlign.Start)
            .onClick(() => {
              if (m.read !== true) {
                this.markRead(m.messageId);
              }
            })
          }, (m: MessageItem) => m.messageId)
        }
        .width('100%')
        .padding({ left: 16, right: 16, top: 6, bottom: 24 })
      }
      .layoutWeight(1)
      .width('100%')
    }
    .width('100%')
    .height('100%')
    .backgroundColor(SLX_PAGE)
  }
}
