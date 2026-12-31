import { SlxApi } from '../core/Api';
import { SlxSession } from '../core/Session';
import { CollectionItem, FeatureMap, OrderItem, SchoolListItem, SummaryData } from '../core/Models';
import { dateShort, identityName, statusName } from '../core/Format';
import { SLX_BLACK, SLX_BORDER, SLX_DARK, SLX_PAGE, SLX_RED, SLX_TEXT, SLX_TEXT_SECONDARY, SLX_WHITE, SLX_YELLOW } from './Theme';
import { SLX_YELLOW_SOFT } from './Theme';

interface IdentityOption {
  code: string;
  name: string;
}

interface ServiceDef {
  label: string;
  kind: string;
}

@Component
export struct MeView {
  onLogout: () => void = () => {};
  onOpenFeature: (kind: string) => void = () => {};
  onSwitchIdentity: () => void = () => {};
  @State loading: boolean = true;
  @State error: string = '';
  @State refreshKey: number = 0;
  @State hasSummary: boolean = false;
  @State summary: SummaryData = {};
  @State favorites: CollectionItem[] = [];
  @State schoolList: SchoolListItem[] = [];
  @State orders: OrderItem[] = [];
  @State showIdentity: boolean = false;
  private services: ServiceDef[] = [
    { label: '编辑资料', kind: 'profile' }, { label: '学生实名', kind: 'cert' }, { label: '我的积分', kind: 'points' },
    { label: '咨询记录', kind: 'appointments' }, { label: '名师咨询', kind: 'teachers' }, { label: '我的订单', kind: 'orders' },
    { label: '留学汇款', kind: 'remit' }, { label: '服务方案', kind: 'solutions' }, { label: '留学商城', kind: 'mall' },
    { label: '学分转化', kind: 'credit' }, { label: '其他测评', kind: 'otherTest' }, { label: '发布动态', kind: 'publish' }
  ];
  private identities: IdentityOption[] = [
    { code: 'HIGH_SCHOOL', name: '高中生' },
    { code: 'UNDERGRADUATE', name: '大学生' },
    { code: 'OVERSEAS_STUDENT', name: '留学生' },
    { code: 'EMPLOYED', name: '在职人员' },
    { code: 'OTHER', name: '其他' },
    { code: 'EDUCATOR', name: '教育从业者' }
  ];

  aboutToAppear(): void {
    this.load();
  }

  async load(): Promise<void> {
    this.loading = true;
    this.error = '';
    const s = await SlxApi.getSummary();
    const f = await SlxApi.getCollections();
    const sl = await SlxApi.getSchoolList();
    const o = await SlxApi.getOrders();
    this.loading = false;
    if (s.code === 200 && s.data !== undefined) {
      this.summary = s.data;
      this.hasSummary = true;
      if (f.code === 200 && f.data !== undefined && f.data.items !== undefined) {
        this.favorites = f.data.items;
      }
      if (sl.code === 200 && sl.data !== undefined && sl.data.items !== undefined) {
        this.schoolList = sl.data.items;
      }
      if (o.code === 200 && o.data !== undefined && o.data.items !== undefined) {
        this.orders = o.data.items;
      }
    } else if (s.code === 401) {
      SlxSession.logout();
      this.onLogout();
    } else {
      this.error = s.msg.length > 0 ? s.msg : '个人信息加载失败';
    }
  }

  nickname(): string {
    return this.summary.user !== undefined && this.summary.user.nickname !== undefined ? this.summary.user.nickname : '闪友';
  }

  phoneText(): string {
    return this.summary.user !== undefined && this.summary.user.phoneMasked !== undefined ? this.summary.user.phoneMasked : SlxSession.phone;
  }

  identityText(): string {
    return identityName(this.summary.user !== undefined && this.summary.user.identity !== undefined ? this.summary.user.identity : '');
  }

  studentCertText(): string {
    return statusName(this.summary.user !== undefined && this.summary.user.studentCertStatus !== undefined ? this.summary.user.studentCertStatus : '');
  }

  teacherCertText(): string {
    return statusName(this.summary.user !== undefined && this.summary.user.teacherCertStatus !== undefined ? this.summary.user.teacherCertStatus : '');
  }

  availablePoints(): number {
    if (this.summary.points !== undefined) {
      if (this.summary.points.available !== undefined) {
        return this.summary.points.available;
      }
      if (this.summary.points.balance !== undefined) {
        return this.summary.points.balance;
      }
    }
    return 0;
  }

  unreadCount(): number {
    return this.summary.unreadCount !== undefined ? this.summary.unreadCount : 0;
  }

  followerCount(): number {
    return this.summary.user !== undefined && this.summary.user.followerCount !== undefined ? this.summary.user.followerCount : 0;
  }

  featureText(): string {
    const f: FeatureMap = this.summary.features !== undefined ? this.summary.features : {};
    return '录取率测试 ' + (f.rate_test === true ? '✓' : '—') + '　名师预约 ' + (f.teacher_booking === true ? '✓' : '—') + '　AI 问答 ' + (f.ai_qa === true ? '✓' : '—') + '\n社区圈子 ' + (f.community === true ? '✓' : '—') + '　其他测评 ' + (f.other_test === true ? '✓' : '—') + '　学分转换 ' + (f.credit_conversion === true ? '✓' : '—');
  }

  favoriteTitle(item: CollectionItem): string {
    if (item.title !== undefined) {
      return item.title;
    }
    if (item.targetTitle !== undefined) {
      return item.targetTitle;
    }
    if (item.nameZh !== undefined) {
      return item.nameZh;
    }
    return item.targetId !== undefined ? item.targetId : '收藏的院校';
  }

  schoolTitle(item: SchoolListItem): string {
    if (item.universityName !== undefined) {
      return item.universityName;
    }
    if (item.nameZh !== undefined) {
      return item.nameZh;
    }
    return item.title !== undefined ? item.title : '院校';
  }

  async switchIdentity(code: string): Promise<void> {
    this.showIdentity = false;
    const r = await SlxApi.switchIdentity(code);
    if (r.code === 200) {
      this.onSwitchIdentity();
      this.load();
    } else {
      this.error = r.msg.length > 0 ? r.msg : '切换身份失败';
    }
  }

  @Builder
  StatCard(value: string, label: string) {
    Column({ space: 4 }) {
      Text(value).fontSize(20).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
      Text(label).fontSize(11).fontColor(SLX_TEXT_SECONDARY)
    }
    .layoutWeight(1)
    .padding({ top: 14, bottom: 14, left: 6, right: 6 })
    .backgroundColor(SLX_WHITE)
    .borderRadius(14)
    .border({ width: 1, color: SLX_BORDER })
  }

  build() {
    Column() {
      Row() {
        Text('我的').fontSize(22).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
        Blank()
        Button('刷新')
          .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).height(32)
          .onClick(() => {
            this.load();
          })
      }.width('100%').padding({ left: 16, right: 16, top: 10, bottom: 6 })

      Scroll() {
        Column({ space: 12 }) {
          if (this.loading) {
            Text('正在加载个人中心…').fontSize(14).fontColor(SLX_TEXT_SECONDARY).width('100%')
          }
          if (this.error.length > 0) {
            Column({ space: 6 }) {
              Text(this.error).fontSize(14).fontColor(SLX_RED).width('100%')
              Button('重新加载').fontSize(13).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).onClick(() => { this.load(); })
            }.width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(16).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
          }
          if (!this.loading && this.hasSummary) {
            Column({ space: 6 }) {
              Text(this.nickname()).fontSize(24).fontWeight(FontWeight.Bold).fontColor(SLX_BLACK)
              Text(this.phoneText() + ' · ' + this.identityText()).fontSize(13).fontColor(SLX_TEXT_SECONDARY)
              Text('学生实名：' + this.studentCertText() + '　教师认证：' + this.teacherCertText()).fontSize(12).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT)
              if (this.summary.user !== undefined && this.summary.user.bio !== undefined && this.summary.user.bio.length > 0) {
                Text(this.summary.user.bio).fontSize(13).fontColor(SLX_TEXT_SECONDARY)
              }
            }
            .width('100%').padding(18).backgroundColor(SLX_YELLOW).borderRadius(20).alignItems(HorizontalAlign.Start)

            Row({ space: 10 }) {
              this.StatCard(String(this.availablePoints()), '可用积分')
              this.StatCard(String(this.unreadCount()), '未读消息')
              this.StatCard(String(this.followerCount()), '我的粉丝')
            }.width('100%')

            Row({ space: 10 }) {
              Button('切换身份')
                .fontSize(13).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).borderRadius(14).layoutWeight(1).height(42)
                .onClick(() => {
                  this.showIdentity = !this.showIdentity;
                })
              Button('退出登录')
                .fontSize(13).fontColor(SLX_WHITE).backgroundColor(SLX_BLACK).borderRadius(14).layoutWeight(1).height(42)
                .onClick(() => {
                  SlxSession.logout();
                  this.onLogout();
                })
            }.width('100%')

            if (this.showIdentity) {
              Column({ space: 4 }) {
                Text('切换身份').fontSize(15).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).width('100%')
                ForEach(this.identities, (opt: IdentityOption) => {
                  Button(opt.name + (this.summary.user !== undefined && this.summary.user.identity === opt.code ? '（当前）' : ''))
                    .fontSize(13)
                    .fontColor(SLX_TEXT)
                    .backgroundColor(SLX_PAGE)
                    .borderRadius(10)
                    .height(36)
                    .width('100%')
                    .onClick(() => {
                      this.switchIdentity(opt.code);
                    })
                }, (opt: IdentityOption) => opt.code)
              }.width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(16).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }

            Column({ space: 4 }) {
              Text('已开通功能').fontSize(15).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT).width('100%')
              Text(this.featureText()).fontSize(12).fontColor(SLX_TEXT_SECONDARY).lineHeight(20).width('100%')
            }.width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(16).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)

            Text('我的服务').fontSize(17).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).width('100%')
            Flex({ wrap: FlexWrap.Wrap }) {
              ForEach(this.services, (svc: ServiceDef) => {
                Button(svc.label)
                  .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER })
                  .width('31%').height(40).borderRadius(12).margin({ right: '2.3%', bottom: 8 })
                  .onClick(() => { this.onOpenFeature(svc.kind); })
              }, (svc: ServiceDef) => svc.kind)
            }.width('100%')

            Text('我的收藏（' + this.favorites.length + '）').fontSize(17).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).width('100%')
            if (this.favorites.length === 0) {
              Text('还没有收藏院校，去「院校」看看梦校吧。').fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
            }
            ForEach(this.favorites, (f: CollectionItem, index: number) => {
              Column({ space: 4 }) {
                Text(this.favoriteTitle(f)).fontSize(15).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT).width('100%')
                Text('类型：院校 · 收藏于 ' + dateShort(f.createdAt !== undefined ? f.createdAt : '')).fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
              }.width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(14).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }, (f: CollectionItem, index: number) => String(index))

            Text('我的选校清单（' + this.schoolList.length + '）').fontSize(17).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).width('100%')
            if (this.schoolList.length === 0) {
              Text('还没有选校方案，可在院校详情里「加入选校清单」。').fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
            }
            ForEach(this.schoolList, (s: SchoolListItem, index: number) => {
              Column({ space: 4 }) {
                Text(this.schoolTitle(s)).fontSize(15).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT).width('100%')
                Text('批次/优先级：' + (s.priority !== undefined ? s.priority : (s.tier !== undefined ? s.tier : '—')) + ' · 加入于 ' + dateShort(s.createdAt !== undefined ? s.createdAt : '')).fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
              }.width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(14).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }, (s: SchoolListItem, index: number) => String(index))

            Text('我的订单（' + this.orders.length + '）').fontSize(17).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).width('100%')
            if (this.orders.length === 0) {
              Text('暂无订单记录。').fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
            }
            ForEach(this.orders, (o: OrderItem, index: number) => {
              Column({ space: 4 }) {
                Text(o.goodsPreview !== undefined ? o.goodsPreview : '订单 ' + (o.orderNo !== undefined ? o.orderNo : '')).fontSize(15).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT).width('100%')
                Text('状态：' + statusName(o.status !== undefined ? o.status : '') + ' · 金额：' + (o.payable !== undefined ? o.payable : '0') + ' · ' + dateShort(o.createdAt !== undefined ? o.createdAt : '')).fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
              }.width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(14).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }, (o: OrderItem, index: number) => String(index))
          }
        }
        .width('100%')
        .padding({ left: 16, right: 16, top: 6, bottom: 30 })
      }
      .layoutWeight(1)
      .width('100%')
    }
    .width('100%')
    .height('100%')
    .backgroundColor(SLX_PAGE)
  }
}
