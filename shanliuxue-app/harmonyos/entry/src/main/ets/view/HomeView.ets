import { SlxApi } from '../core/Api';
import { Post, StudentItem, Teacher, TeacherOverview, University, UserInfo } from '../core/Models';
import { countryName, dateShort, identityName, joinStrings, statusName } from '../core/Format';
import { SLX_BLACK, SLX_BORDER, SLX_DARK, SLX_ORANGE, SLX_PAGE, SLX_TEXT, SLX_TEXT_SECONDARY, SLX_TEXT_TERTIARY, SLX_WHITE, SLX_YELLOW } from './Theme';

@Component
export struct HomeView {
  onOpenUniversity: (u: University) => void = () => {};
  onGoTab: (index: number) => void = () => {};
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
    SlxApi.getHome();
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

  @Builder
  SectionTitle(title: string) {
    Text(title).fontSize(18).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).width('100%')
  }

  build() {
    Column() {
      Row() {
        Text('首页').fontSize(22).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
        Blank()
        Button('刷新')
          .fontSize(12)
          .fontColor(SLX_TEXT)
          .backgroundColor(SLX_WHITE)
          .borderRadius(12)
          .border({ width: 1, color: SLX_BORDER })
          .height(32)
          .onClick(() => {
            this.load();
          })
      }
      .width('100%')
      .padding({ left: 16, right: 16, top: 10, bottom: 6 })

      Scroll() {
        Column({ space: 12 }) {
          if (this.loading) {
            Text('正在加载首页…').fontSize(14).fontColor(SLX_TEXT_SECONDARY).width('100%')
          }
          if (this.error.length > 0) {
            Column({ space: 6 }) {
              Text('加载失败').fontSize(16).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
              Text(this.error).fontSize(13).fontColor(SLX_TEXT_SECONDARY)
              Button('重新加载')
                .fontSize(13)
                .fontColor(SLX_TEXT)
                .backgroundColor(SLX_WHITE)
                .border({ width: 1, color: SLX_BORDER })
                .onClick(() => {
                  this.load();
                })
            }
            .width('100%')
            .padding(14)
            .backgroundColor(SLX_WHITE)
            .borderRadius(16)
            .border({ width: 1, color: SLX_BORDER })
            .alignItems(HorizontalAlign.Start)
          }

          if (!this.loading && this.isEducator) {
            Column({ space: 8 }) {
              Text('老师工作台').fontSize(13).fontWeight(FontWeight.Medium).fontColor(SLX_YELLOW)
              Text((this.user.nickname !== undefined ? this.user.nickname : '老师') + '，欢迎回来')
                .fontSize(24).fontWeight(FontWeight.Bold).fontColor(SLX_WHITE)
              Text('认证状态：' + statusName(this.overview.teacherCertStatus !== undefined ? this.overview.teacherCertStatus : (this.user.teacherCertStatus !== undefined ? this.user.teacherCertStatus : '')))
                .fontSize(13).fontColor('#B8B8B8')
            }
            .width('100%')
            .padding(18)
            .backgroundColor(SLX_DARK)
            .borderRadius(20)
            .alignItems(HorizontalAlign.Start)

            Row({ space: 10 }) {
              this.StatCard(String(this.overview.pendingStudentCount !== undefined ? this.overview.pendingStudentCount : 0), '待处理学生')
              this.StatCard(String(this.overview.offerCount !== undefined ? this.overview.offerCount : 0), 'Offer 案例')
              this.StatCard(this.overview.profileCompleted === true ? '已完善' : '待完善', '资料状态')
            }.width('100%')

            this.SectionTitle('我的学生（' + this.students.length + '）')
            if (this.students.length === 0) {
              Text('暂无学生记录，新的预约会出现在这里。').fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
            }
            ForEach(this.students, (s: StudentItem) => {
              Column({ space: 4 }) {
                Text((s.studentName !== undefined ? s.studentName : '学生') + ' · ' + statusName(s.status !== undefined ? s.status : ''))
                  .fontSize(15).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT)
                Text('预约号：' + s.appointmentId + ' · 提交：' + dateShort(s.submittedAt !== undefined ? s.submittedAt : ''))
                  .fontSize(12).fontColor(SLX_TEXT_SECONDARY)
                Text('期望咨询：' + dateShort(s.expectedConsultAt !== undefined ? s.expectedConsultAt : ''))
                  .fontSize(12).fontColor(SLX_TEXT_SECONDARY)
              }
              .width('100%')
              .padding(14)
              .backgroundColor(SLX_WHITE)
              .borderRadius(14)
              .border({ width: 1, color: SLX_BORDER })
              .alignItems(HorizontalAlign.Start)
            }, (s: StudentItem) => s.appointmentId)
          }

          if (!this.loading && !this.isEducator) {
            Row({ space: 12 }) {
              // 小闪形象统一为小兔子（与 H5 / Android / iOS 同步，不使用机器人头像）
              Image($r('app.media.xiaoshan_avatar'))
                .width(56).height(56).borderRadius(28).objectFit(ImageFit.Cover)
              Column({ space: 6 }) {
                Text('你好，' + (this.user.nickname !== undefined ? this.user.nickname : '闪友'))
                  .fontSize(22).fontWeight(FontWeight.Bold).fontColor(SLX_BLACK)
                Text(identityName(this.user.identity !== undefined ? this.user.identity : '') + ' · 已实名：' + statusName(this.user.studentCertStatus !== undefined ? this.user.studentCertStatus : ''))
                  .fontSize(13).fontColor(SLX_TEXT)
                Text('小闪小兔陪你一起准备留学。').fontSize(13).fontColor(SLX_TEXT_SECONDARY)
              }
              .layoutWeight(1)
              .alignItems(HorizontalAlign.Start)
            }
            .width('100%')
            .padding(18)
            .backgroundColor(SLX_YELLOW)
            .borderRadius(20)
            .alignItems(VerticalAlign.Center)

            Row({ space: 10 }) {
              this.StatCard(String(this.unread), '未读消息')
              this.StatCard(String(this.points), '可用积分')
              this.StatCard(String(this.universities.length), '推荐院校')
            }.width('100%')

            Row({ space: 8 }) {
              Button('找院校').fontSize(13).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).layoutWeight(1).onClick(() => { this.onGoTab(1); })
              Button('看圈子').fontSize(13).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).layoutWeight(1).onClick(() => { this.onGoTab(2); })
              Button('消息中心').fontSize(13).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).layoutWeight(1).onClick(() => { this.onGoTab(3); })
            }.width('100%')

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
                  .onClick(() => {
                    this.onOpenUniversity(u);
                  })
              }
              .width('100%')
              .padding(14)
              .backgroundColor(SLX_WHITE)
              .borderRadius(14)
              .border({ width: 1, color: SLX_BORDER })
              .alignItems(HorizontalAlign.Start)
            }, (u: University) => u.universityId)

            this.SectionTitle('名师推荐')
            ForEach(this.teachers, (t: Teacher) => {
              Column({ space: 4 }) {
                Text((t.name !== undefined ? t.name : '名师') + (t.verified === true ? ' · 认证' : ''))
                  .fontSize(15).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT)
                Text((t.city !== undefined ? t.city : '—') + ' · 擅长：' + joinStrings(t.expertiseBusiness, '、'))
                  .fontSize(12).fontColor(SLX_TEXT_SECONDARY)
              }
              .width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(14).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }, (t: Teacher) => t.teacherId)

            this.SectionTitle('社区精选')
            ForEach(this.posts, (p: Post) => {
              Column({ space: 4 }) {
                Text(p.title !== undefined ? p.title : '帖子').fontSize(15).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT)
                Text((p.authorName !== undefined ? p.authorName : '闪友') + ' · 赞 ' + (p.likeCount !== undefined ? p.likeCount : 0) + ' · 评 ' + (p.commentCount !== undefined ? p.commentCount : 0))
                  .fontSize(12).fontColor(SLX_TEXT_SECONDARY)
              }
              .width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(14).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }, (p: Post) => p.postId)
          }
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
