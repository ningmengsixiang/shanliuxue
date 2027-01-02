import { SlxApi } from '../core/Api';
import { SLX_BORDER, SLX_DARK, SLX_ORANGE, SLX_PAGE, SLX_TEXT, SLX_TEXT_SECONDARY, SLX_TEXT_TERTIARY, SLX_WHITE, SLX_YELLOW } from './Theme';
import { countryName, identityName, statusName } from '../core/Format';

interface DisplayItem {
  title: string;
  subtitle: string;
  body: string;
  action: string;
  actionId: string;
}

@Component
export struct FeatureView {
  kind: string = '';
  onBack: () => void = () => {};
  onToast: (msg: string) => void = () => {};
  @State loading: boolean = true;
  @State error: string = '';
  @State items: DisplayItem[] = [];
  @State summary: string = '';

  aboutToAppear(): void {
    this.load();
  }

  titleText(): string {
    const map: Record<string, string> = {
      'college': '院校库', 'rankings': '排名大全', 'cases': '全球案例', 'lectures': '科研讲座',
      'teachers': '名师咨询', 'credit': '学分转化', 'solutions': '服务方案', 'otherTest': '其他测评',
      'mall': '留学商城', 'rate': '录取率测试', 'points': '我的积分', 'remit': '留学汇款',
      'appointments': '咨询记录', 'orders': '我的订单'
    };
    const name = map[this.kind];
    return name !== undefined ? name : '闪留学';
  }

  async load(): Promise<void> {
    this.loading = true;
    this.error = '';
    this.items = [];
    this.summary = '';
    const list: DisplayItem[] = [];
    if (this.kind === 'college') {
      const r = await SlxApi.getUniversities(100);
      if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
        r.data.items.forEach((u) => {
          list.push({ title: u.nameZh !== undefined ? u.nameZh : '院校', subtitle: countryName(u.country !== undefined ? u.country : '') + ' · QS #' + (u.worldRank !== undefined ? String(u.worldRank) : '—'), body: u.nameEn !== undefined ? u.nameEn : '', action: '', actionId: u.universityId });
        });
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'rankings') {
      const r = await SlxApi.getRankingBoards();
      if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
        r.data.items.forEach((b) => {
          list.push({ title: b.name !== undefined ? b.name : '排名榜', subtitle: (b.institutionName !== undefined ? b.institutionName : '—') + ' · ' + (b.year !== undefined ? String(b.year) : '—') + ' 年 · ' + (b.universityCount !== undefined ? String(b.universityCount) : '0') + ' 所院校', body: '', action: '', actionId: b.boardId });
        });
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'cases') {
      const r = await SlxApi.getCases();
      if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
        r.data.items.forEach((c) => {
          list.push({ title: c.title !== undefined ? c.title : '申请案例', subtitle: (c.authorName !== undefined ? c.authorName : '闪友') + ' · 赞 ' + (c.likeCount !== undefined ? String(c.likeCount) : '0'), body: c.tags !== undefined ? c.tags.join(' / ') : '', action: '', actionId: c.caseId });
        });
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'lectures') {
      const r = await SlxApi.getLectures();
      if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
        r.data.items.forEach((l) => {
          const minutes = l.durationSeconds !== undefined ? Math.round(l.durationSeconds / 60) : 0;
          list.push({ title: l.title !== undefined ? l.title : '科研讲座', subtitle: '时长 ' + String(minutes) + ' 分钟 · 播放 ' + (l.viewCount !== undefined ? String(l.viewCount) : '0'), body: '', action: '', actionId: l.lectureId });
        });
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'teachers') {
      const r = await SlxApi.getTeachers(100);
      if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
        r.data.items.forEach((t) => {
          list.push({ title: (t.name !== undefined ? t.name : '名师') + (t.verified === true ? ' · 认证' : ''), subtitle: (t.city !== undefined ? t.city : '—') + ' · 粉丝 ' + (t.followerCount !== undefined ? String(t.followerCount) : '0'), body: '擅长：' + (t.expertiseBusiness !== undefined ? t.expertiseBusiness.join('、') : '—'), action: '立即咨询', actionId: t.teacherId });
        });
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'credit') {
      const r = await SlxApi.getCreditProjects();
      if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
        r.data.items.forEach((p) => {
          list.push({ title: p.name !== undefined ? p.name : '学分转化项目', subtitle: (p.universityName !== undefined ? p.universityName : '—') + ' · ' + countryName(p.country !== undefined ? p.country : ''), body: '服务包含选校评估、课程匹配与学分转化方案', action: '', actionId: p.projectId });
        });
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'solutions') {
      const r = await SlxApi.getServicePlans();
      if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
        r.data.items.forEach((p) => {
          list.push({ title: p.name !== undefined ? p.name : '服务方案', subtitle: (p.priceRange !== undefined ? p.priceRange : '价格咨询') + ' · ' + (p.audience !== undefined ? p.audience : ''), body: p.services !== undefined ? p.services.join(' / ') : '', action: '', actionId: p.planId });
        });
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'otherTest') {
      const r = await SlxApi.getOtherTests();
      if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
        r.data.items.forEach((t) => {
          list.push({ title: t.name !== undefined ? t.name : '测评', subtitle: t.description !== undefined ? t.description : '', body: '', action: '', actionId: t.testId });
        });
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'mall') {
      const r = await SlxApi.getMallHome();
      if (r.code === 200 && r.data !== undefined && r.data.popularGoods !== undefined) {
        r.data.popularGoods.forEach((g) => {
          list.push({ title: g.name !== undefined ? g.name : '商品', subtitle: (g.pointsPrice !== undefined ? String(g.pointsPrice) : '0') + ' 积分 · 已兑 ' + (g.exchangedCount !== undefined ? String(g.exchangedCount) : '0'), body: '', action: '加入购物车', actionId: g.goodsId });
        });
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'rate') {
      const r = await SlxApi.getRateEntry();
      if (r.code === 200 && r.data !== undefined) {
        this.summary = '已有 ' + (r.data.participantCount !== undefined ? String(r.data.participantCount) : '1') + ' 位同学参与录取率测试';
        if (r.data.hotUniversities !== undefined && r.data.hotUniversities.length > 0) {
          r.data.hotUniversities.forEach((u) => {
            const name = u.universityName !== undefined ? u.universityName : (u.nameZh !== undefined ? u.nameZh : '目标院校');
            list.push({ title: name, subtitle: '按你的成绩与语言，预测录取档位', body: '', action: '开始测试', actionId: u.universityId });
          });
        } else if (r.data.tickerItems !== undefined) {
          r.data.tickerItems.forEach((t: string, i: number) => {
            list.push({ title: t, subtitle: '', body: '', action: '', actionId: 'ticker' + i });
          });
        }
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'points') {
      const r = await SlxApi.getPoints();
      if (r.code === 200 && r.data !== undefined) {
        this.summary = '可用积分 ' + (r.data.available !== undefined ? String(r.data.available) : (r.data.balance !== undefined ? String(r.data.balance) : '0')) + ' · 连续签到 ' + (r.data.consecutiveCheckinDays !== undefined ? String(r.data.consecutiveCheckinDays) : '0') + ' 天';
        list.push({ title: r.data.todayCheckedIn === true ? '今日已签到' : '立即签到', subtitle: '每日签到领取积分奖励', body: '', action: r.data.todayCheckedIn === true ? '' : '签到', actionId: 'checkin' });
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'remit') {
      const r = await SlxApi.getRemittance();
      if (r.code === 200 && r.data !== undefined) {
        this.summary = r.data.enabled === true ? '留学汇款服务已开通' : '留学汇款服务暂未开通';
        if (r.data.account !== undefined) {
          const a = r.data.account;
          list.push({ title: a.accountName !== undefined ? a.accountName : '收款户名', subtitle: (a.bankName !== undefined ? a.bankName : '') + ' · ' + (a.accountNoMasked !== undefined ? a.accountNoMasked : ''), body: (a.note !== undefined ? a.note : '') + ' ' + (r.data.instructions !== undefined ? r.data.instructions : ''), action: '', actionId: 'account' });
        }
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'appointments') {
      const r = await SlxApi.getAppointments();
      if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
        r.data.items.forEach((a) => {
          list.push({ title: (a.teacherName !== undefined ? a.teacherName : '老师') + ' · ' + (a.status !== undefined ? a.status : ''), subtitle: '预约号 ' + (a.appointmentId !== undefined ? a.appointmentId : '') + ' · 期望咨询 ' + (a.expectedConsultAt !== undefined ? a.expectedConsultAt.substring(0, 10) : ''), body: a.rejectReason !== undefined ? '老师反馈：' + a.rejectReason : '', action: '', actionId: a.appointmentId !== undefined ? a.appointmentId : 'appointment' });
        });
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'profile' || this.kind === 'cert') {
      const r = await SlxApi.getSummary();
      if (r.code === 200 && r.data !== undefined && r.data.user !== undefined) {
        const u = r.data.user;
        if (this.kind === 'profile') {
          list.push({ title: u.nickname !== undefined ? u.nickname : '闪友', subtitle: (u.phoneMasked !== undefined ? u.phoneMasked : '') + ' · ' + identityName(u.identity !== undefined ? u.identity : ''), body: u.bio !== undefined ? u.bio : '暂无简介', action: '', actionId: 'profile' });
        } else {
          list.push({ title: '学生实名认证', subtitle: '当前状态：' + statusName(u.studentCertStatus !== undefined ? u.studentCertStatus : ''), body: '完成学生实名后可解锁留学商城、积分兑换与学生专属权益', action: '', actionId: 'cert' });
        }
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    } else if (this.kind === 'orders') {
      const r = await SlxApi.getOrders();
      if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
        r.data.items.forEach((o) => {
          list.push({ title: o.goodsPreview !== undefined ? o.goodsPreview : '订单', subtitle: (o.status !== undefined ? o.status : '') + ' · 应付 ' + (o.payable !== undefined ? o.payable : '0'), body: o.orderNo !== undefined ? '订单号 ' + o.orderNo : '', action: '', actionId: o.orderId !== undefined ? o.orderId : 'order' });
        });
      } else { this.error = r.msg.length > 0 ? r.msg : '加载失败'; }
    }
    this.items = list;
    this.loading = false;
  }

  nextConsultTime(): string {
    const d = new Date(Date.now() + 86400000);
    const p = (n: number): string => (n < 10 ? '0' : '') + String(n);
    return String(d.getFullYear()) + '-' + p(d.getMonth() + 1) + '-' + p(d.getDate()) + 'T10:00:00';
  }

  async submitBooking(teacherId: string): Promise<void> {
    const r = await SlxApi.createAppointment(teacherId, '高三', '计算机科学', '20-30 万/年', this.nextConsultTime());
    this.onToast(r.code === 200 ? '预约已提交，老师将在 24 小时内响应' : (r.msg.length > 0 ? r.msg : '预约失败'));
  }

  async submitRate(universityId: string): Promise<void> {
    const r = await SlxApi.submitRateTest(universityId, 'BACHELOR', 'gaokao', 600, 'IELTS', 6.5, 'B30');
    if (r.code === 200 && r.data !== undefined) {
      const d = r.data as Record<string, Object>;
      const tier = d['matchTier'] !== undefined ? String(d['matchTier']) : 'CORE';
      const tierName = tier === 'SAFETY' ? '保底' : (tier === 'SPRINT' ? '冲刺' : '核心');
      this.onToast('测试完成：' + tierName + '档 · 学术 ' + String(d['academicLevel'] !== undefined ? d['academicLevel'] : '—') + ' · 语言 ' + String(d['languageLevel'] !== undefined ? d['languageLevel'] : '—'));
    } else {
      this.onToast(r.msg.length > 0 ? r.msg : '测试失败');
    }
  }

  async runAction(item: DisplayItem): Promise<void> {
    if (item.actionId === 'checkin') {
      const r = await SlxApi.checkin();
      this.onToast(r.code === 200 ? '签到成功' : (r.msg.length > 0 ? r.msg : '签到失败'));
      this.load();
    } else if (this.kind === 'teachers') {
      await this.submitBooking(item.actionId);
    } else if (this.kind === 'rate') {
      await this.submitRate(item.actionId);
    } else if (this.kind === 'mall') {
      const r = await SlxApi.addCartItem(item.actionId);
      this.onToast(r.code === 200 ? '已加入购物车' : (r.msg.length > 0 ? r.msg : '加入购物车失败'));
    }
  }

  build() {
    Column() {
      Row() {
        Button('‹ 返回')
          .fontSize(13).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).height(32)
          .onClick(() => { this.onBack(); })
        Text(this.titleText()).fontSize(18).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).margin({ left: 10 }).layoutWeight(1)
        Button('刷新')
          .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).height(30)
          .onClick(() => { this.load(); })
      }
      .width('100%')
      .padding({ left: 12, right: 12, top: 10, bottom: 8 })

      if (this.summary.length > 0) {
        Text(this.summary)
          .width('90%').padding(14).backgroundColor(SLX_YELLOW).borderRadius(14).fontSize(14).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
      }

      Scroll() {
        Column({ space: 10 }) {
          if (this.loading) {
            Text('加载中…').fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
          }
          if (this.error.length > 0) {
            Text(this.error).fontSize(13).fontColor(SLX_ORANGE).width('100%')
          }
          if (!this.loading && this.error.length === 0 && this.items.length === 0) {
            Text('暂无内容').fontSize(13).fontColor(SLX_TEXT_TERTIARY).width('100%')
          }
          ForEach(this.items, (item: DisplayItem, index: number) => {
            Column({ space: 5 }) {
              Text(item.title).fontSize(15).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).width('100%')
              if (item.subtitle.length > 0) {
                Text(item.subtitle).fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
              }
              if (item.body.length > 0) {
                Text(item.body).fontSize(12).fontColor(SLX_TEXT_TERTIARY).width('100%')
              }
              if (item.action.length > 0) {
                Button(item.action)
                  .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_YELLOW).borderRadius(10).height(30)
                  .onClick(() => { this.runAction(item); })
              }
            }
            .width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(14).border({ width: 1, color: SLX_BORDER })
            .alignItems(HorizontalAlign.Start)
          }, (item: DisplayItem, index: number) => this.kind + '_' + String(index))
        }
        .width('100%')
        .padding({ left: 16, right: 16, top: 8, bottom: 24 })
      }
      .layoutWeight(1)
      .width('100%')
    }
    .width('100%')
    .height('100%')
    .backgroundColor(SLX_PAGE)
  }
}
