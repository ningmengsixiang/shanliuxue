import { SlxApi } from '../core/Api';
import { Post, StudentItem, Teacher, TeacherOverview, University, UserInfo } from '../core/Models';
import { countryName, dateShort, statusName } from '../core/Format';
import { SLX_BLACK, SLX_BORDER, SLX_DARK, SLX_ORANGE, SLX_PAGE, SLX_TEXT, SLX_TEXT_SECONDARY, SLX_TEXT_TERTIARY, SLX_WHITE, SLX_YELLOW } from './Theme';

interface QuickDef {
  title: string;
  sub: string;
  kind: string;
}

@Component
export struct HomeView {
  onOpenUniversity: (u: University) => void = () => {};
  onGoTab: (key: string) => void = () => {};
  onOpenFeature: (kind: string) => void = () => {};
  @State loading: boolean = true;
  @State error: string = '';
  @State user: UserInfo = { userId: '' };
  @State isEducator: boolean = false;
  @State unread: number = 0;
  @State points: number = 0;
  @State universities: University[] = [];
  @State teachers: Teacher[] = [];
  @State posts: Post[] = [];
  @State overview: TeacherOverview = {};
  @State students: StudentItem[] = [];
  private quickItems: QuickDef[] = [
    { title: '录取率测试', sub: '测一测', kind: 'rate' },
    { title: '全球案例', sub: '看 Offer', kind: 'cases' },
    { title: '科研讲座', sub: '听公开课', kind: 'lectures' },
    { title: '名师咨询', sub: '一对一', kind: 'teachers' },
    { title: '留学商城', sub: '兑好礼', kind: 'mall' }
  ];

  aboutToAppear(): void {
    this.load();
  }

  async load(): Promise<void> {
    this.loading = true;
    this.error = '';
    const boot = await SlxApi.getBootstrap();
    if (boot.code !== 200 || boot.data === undefined) {
      this.loading = false;
      this.error = boot.msg.length > 0 ? boot.msg : '首页加载失败';
      return;
    }
    if (boot.data.user !== undefined) {
      this.user = boot.data.user;
    }
    if (boot.data.unread !== undefined && boot.data.unread.total !== undefined) {
      this.unread = boot.data.unread.total;
    }
    this.points = this.user.pointsBalance !== undefined ? this.user.pointsBalance : 0;
    this.isEducator = this.user.identity === 'EDUCATOR';
    if (this.isEducator) {
      const ov = await SlxApi.getTeacherOverview();
      const st = await SlxApi.getTeacherStudents();
      if (ov.code === 200 && ov.data !== undefined) {
        this.overview = ov.data;
      } else if (ov.msg.length > 0) {
        this.error = ov.msg;
      }
      if (st.code === 200 && st.data !== undefined && st.data.items !== undefined) {
        this.students = st.data.items;
      }
    } else {
      const unis = await SlxApi.getUniversities(3);
      const teachers = await SlxApi.getTeachers(3);
      const posts = await SlxApi.getPosts(4);
      if (unis.data !== undefined && unis.data.items !== undefined) {
        this.universities = unis.data.items;
      }
      if (teachers.data !== undefined && teachers.data.items !== undefined) {
        this.teachers = teachers.data.items;
      }
      if (posts.data !== undefined && posts.data.items !== undefined) {
        this.posts = posts.data.items;
      }
    }
    this.loading = false;
  }

  async studentAction(id: string, action: string): Promise<void> {
    const r = await SlxApi.teacherStudentAction(id, action);
    if (r.code !== 200 && r.msg.length > 0) {
      this.error = r.msg;
    }
    this.load();
  }

  @Builder
  StatCard(value: string, label: string) {
    Column({ space: 4 }) {
      Text(value).fontSize(19).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
      Text(label).fontSize(11).fontColor(SLX_TEXT_SECONDARY)
    }
    .layoutWeight(1).padding({ top: 14, bottom: 14, left: 6, right: 6 }).backgroundColor(SLX_PAGE).borderRadius(12)
  }

  @Builder
  QuickCell(item: QuickDef) {
    Column({ space: 4 }) {
      Text(item.title).fontSize(12).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT)
      Text(item.sub).fontSize(10).fontColor(SLX_TEXT_TERTIARY)
    }
    .layoutWeight(1).height(64).justifyContent(FlexAlign.Center)
    .backgroundColor(SLX_PAGE).borderRadius(14)
    .onClick(() => { this.onOpenFeature(item.kind); })
  }

  @Builder
  SectionTitle(title: string) {
    Row() {
      Text(title).fontSize(18).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
      Blank()
    }.width('100%').margin({ top: 2, bottom: 2 })
  }

  build() {
    Column() {
      Column({ space: 4 }) {
        Text('闪留学').fontSize(24).fontWeight(FontWeight.Bold).fontColor(SLX_BLACK).width('100%')
        Text('你的智能留学伙伴').fontSize(12).fontColor(SLX_TEXT).width('100%')
      }.width('100%').padding({ left: 20, right: 20, top: 14, bottom: 12 }).backgroundColor(SLX_YELLOW)

      Scroll() {
        Column({ space: 12 }) {
          if (this.loading) {
            Text('正在加载首页…').fontSize(14).fontColor(SLX_TEXT_SECONDARY).width('100%').padding(20)
          }
          if (this.error.length > 0) {
            Column({ space: 6 }) {
              Text(this.error).fontSize(14).fontColor(SLX_ORANGE).width('100%')
              Button('重新加载').fontSize(13).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).onClick(() => { this.load(); })
            }.width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(16).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
          }

          if (!this.loading && this.isEducator) {
            Column({ space: 8 }) {
              Text('老师工作台').fontSize(13).fontWeight(FontWeight.Medium).fontColor(SLX_YELLOW)
              Text((this.user.nickname !== undefined ? this.user.nickname : '老师') + '，欢迎回来')
                .fontSize(24).fontWeight(FontWeight.Bold).fontColor(SLX_WHITE)
              Text('认证状态：' + statusName(this.overview.teacherCertStatus !== undefined ? this.overview.teacherCertStatus : ''))
                .fontSize(13).fontColor('#B8B8B8')
            }
            .width('100%').padding(18).backgroundColor(SLX_DARK).borderRadius(20).alignItems(HorizontalAlign.Start)

            Row({ space: 10 }) {
              this.StatCard(String(this.overview.pendingStudentCount !== undefined ? this.overview.pendingStudentCount : this.students.length), '待处理学生')
              this.StatCard(String(this.overview.offerCount !== undefined ? this.overview.offerCount : 0), 'Offer 案例')
              this.StatCard(this.overview.profileCompleted === true ? '已完善' : '待完善', '资料状态')
            }.width('100%')

            this.SectionTitle('我的学生（' + this.students.length + '）')
            if (this.students.length === 0) {
              Text('暂无学生记录，新的预约会出现在这里。').fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
            }
            ForEach(this.students, (s: StudentItem) => {
              Column({ space: 5 }) {
                Text((s.studentName !== undefined ? s.studentName : '学生') + ' · ' + statusName(s.status !== undefined ? s.status : ''))
                  .fontSize(15).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).width('100%')
                Text('预约号：' + s.appointmentId + ' · 提交：' + dateShort(s.submittedAt !== undefined ? s.submittedAt : ''))
                  .fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
                Text('期望咨询：' + dateShort(s.expectedConsultAt !== undefined ? s.expectedConsultAt : ''))
                  .fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
                Row({ space: 8 }) {
                  if (s.status === 'PENDING' || s.status === 'PENDING_CONFIRM') {
                    Button('接受').fontSize(12).fontColor('#FFFFFF').backgroundColor(SLX_BLACK).height(30).borderRadius(10).layoutWeight(1)
                      .onClick(() => { this.studentAction(s.appointmentId, 'accept'); })
                    Button('拒绝').fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).height(30).borderRadius(10).layoutWeight(1)
                      .onClick(() => { this.studentAction(s.appointmentId, 'reject'); })
                  }
                  if (s.status === 'ACCEPTED') {
                    Button('完成咨询').fontSize(12).fontColor('#FFFFFF').backgroundColor(SLX_BLACK).height(30).borderRadius(10).layoutWeight(1)
                      .onClick(() => { this.studentAction(s.appointmentId, 'complete'); })
                  }
                }.width('100%')
              }
              .width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(14).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }, (s: StudentItem) => s.appointmentId)
          }

          if (!this.loading && !this.isEducator) {
            // 设计稿 2-1-1：黄色 hero + 小兔从洞中弹出 GIF + 白色气泡 + 白卡上叠（与 H5 / Android / iOS 同构）
            Stack({ alignContent: Alignment.TopStart }) {
              Image($r('app.media.xiaoshan_peek'))
                .width(182).height(104).objectFit(ImageFit.Contain)
                .position({ x: -17, y: 50 })
              Row() {
                Text('你好，' + (this.user.nickname !== undefined ? this.user.nickname : '闪友') + ' 👋\n我是小闪，你的留学 AI 伙伴，选校、文书、规划都可以问我。')
                  .fontSize(11).fontColor(SLX_TEXT).lineHeight(16).maxLines(4)
                  .width('100%')
              }
              .width('100%').padding({ left: 132, right: 14 }).position({ x: 0, y: 54 })
            }
            .width('100%').height(174).backgroundColor(SLX_YELLOW).borderRadius(22)

            Column({ space: 12 }) {
              Row({ space: 10 }) {
                Column({ space: 4 }) {
                  Text('院校库').fontSize(15).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
                  Text('查排名 · 看专业').fontSize(11).fontColor(SLX_TEXT_SECONDARY)
                }
                .layoutWeight(1).padding(14).backgroundColor(SLX_PAGE).borderRadius(16).alignItems(HorizontalAlign.Start)
                .onClick(() => { this.onOpenFeature('college'); })

                Column({ space: 4 }) {
                  Text('学分转化').fontSize(15).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
                  Text('海外学分评估').fontSize(11).fontColor(SLX_TEXT_SECONDARY)
                }
                .layoutWeight(1).padding(14).backgroundColor(SLX_YELLOW).borderRadius(16).alignItems(HorizontalAlign.Start)
                .onClick(() => { this.onOpenFeature('credit'); })
              }.width('100%')

              Row({ space: 6 }) {
                ForEach(this.quickItems, (q: QuickDef) => {
                  this.QuickCell(q)
                }, (q: QuickDef) => q.kind)
              }.width('100%')

              Row({ space: 10 }) {
                Column({ space: 4 }) {
                  Text('热门排名').fontSize(15).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
                  Text('QS / THE / US News 一键查看').fontSize(11).fontColor(SLX_TEXT_SECONDARY)
                }.layoutWeight(1).alignItems(HorizontalAlign.Start)
                Button('查看 ›').fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_PAGE).height(30).borderRadius(10)
                  .onClick(() => { this.onOpenFeature('rankings'); })
              }.width('100%').padding(14).backgroundColor(SLX_PAGE).borderRadius(16)

              Row({ space: 10 }) {
                Column({ space: 4 }) {
                  Text('我的积分 ' + this.points).fontSize(14).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
                  Text('未读消息 ' + this.unread + ' 条').fontSize(11).fontColor(SLX_TEXT_SECONDARY)
                }.layoutWeight(1).alignItems(HorizontalAlign.Start)
                Button('服务方案 ›').fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_YELLOW).height(30).borderRadius(10)
                  .onClick(() => { this.onOpenFeature('solutions'); })
              }.width('100%').padding(14).backgroundColor(SLX_PAGE).borderRadius(16)
            }
            .width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(22)
            .margin({ top: -20 })

            this.SectionTitle('推荐院校')
            ForEach(this.universities, (u: University) => {
              Column({ space: 5 }) {
                Row() {
                  Text(u.nameZh !== undefined ? u.nameZh : '院校').fontSize(16).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).layoutWeight(1)
                  if (u.worldRank !== undefined && u.worldRank > 0) {
                    Text('QS #' + u.worldRank).fontSize(12).fontWeight(FontWeight.Medium).fontColor(SLX_ORANGE)
                  }
                }.width('100%')
                Text(countryName(u.country !== undefined ? u.country : '') + ' · ' + (u.region !== undefined ? u.region : '') + ' · ' + (u.nameEn !== undefined ? u.nameEn : ''))
                  .fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
                Button('查看院校详情 ›')
                  .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_YELLOW).borderRadius(10).height(30)
                  .onClick(() => { this.onOpenUniversity(u); })
              }
              .width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(14).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }, (u: University) => u.universityId)

            this.SectionTitle('名师推荐')
            ForEach(this.teachers, (t: Teacher) => {
              Column({ space: 4 }) {
                Text((t.name !== undefined ? t.name : '名师') + (t.verified === true ? ' · 认证' : ''))
                  .fontSize(15).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT).width('100%')
                Text((t.city !== undefined ? t.city : '—') + ' · 擅长：' + (t.expertiseBusiness !== undefined ? t.expertiseBusiness.join('、') : '—'))
                  .fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
              }.width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(14).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }, (t: Teacher) => t.teacherId)

            this.SectionTitle('社区精选')
            ForEach(this.posts, (p: Post) => {
              Column({ space: 4 }) {
                Text(p.title !== undefined ? p.title : '帖子').fontSize(15).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT).width('100%')
                Text((p.authorName !== undefined ? p.authorName : '闪友') + ' · 赞 ' + (p.likeCount !== undefined ? p.likeCount : 0) + ' · 评 ' + (p.commentCount !== undefined ? p.commentCount : 0))
                  .fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
              }.width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(14).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }, (p: Post) => p.postId)
          }
        }
        .width('100%').padding({ left: 16, right: 16, top: 6, bottom: 24 })
      }
      .layoutWeight(1).width('100%')
    }
    .width('100%').height('100%').backgroundColor(SLX_PAGE)
  }
}
