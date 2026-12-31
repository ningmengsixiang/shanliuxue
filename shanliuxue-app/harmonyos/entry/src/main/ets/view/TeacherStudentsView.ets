import { SlxApi } from '../core/Api';
import { StudentItem, TeacherOverview } from '../core/Models';
import { dateShort, statusName } from '../core/Format';
import { SLX_BORDER, SLX_PAGE, SLX_TEXT, SLX_TEXT_SECONDARY, SLX_WHITE, SLX_YELLOW } from './Theme';

@Component
export struct TeacherStudentsView {
  onToast: (msg: string) => void = () => {};
  @State loading: boolean = true;
  @State error: string = '';
  @State overview: TeacherOverview = {};
  @State students: StudentItem[] = [];

  aboutToAppear(): void {
    this.load();
  }

  async load(): Promise<void> {
    this.loading = true;
    this.error = '';
    const ov = await SlxApi.getTeacherOverview();
    const st = await SlxApi.getTeacherStudents();
    if (ov.code === 200 && ov.data !== undefined) {
      this.overview = ov.data;
    }
    if (st.code === 200 && st.data !== undefined && st.data.items !== undefined) {
      this.students = st.data.items;
    } else {
      this.students = [];
      this.error = st.msg.length > 0 ? st.msg : '加载失败';
    }
    this.loading = false;
  }

  async act(id: string, action: string, okText: string): Promise<void> {
    const r = await SlxApi.teacherStudentAction(id, action);
    this.onToast(r.code === 200 ? okText : (r.msg.length > 0 ? r.msg : '操作失败'));
    this.load();
  }

  build() {
    Column() {
      Row() {
        Text('我的学生').fontSize(20).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).layoutWeight(1)
        Button('刷新').fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).height(30)
          .onClick(() => { this.load(); })
      }.width('100%').padding({ left: 16, right: 16, top: 12, bottom: 8 })

      Scroll() {
        Column({ space: 10 }) {
          Row({ space: 10 }) {
            this.StatCard(String(this.overview.pendingStudentCount !== undefined ? this.overview.pendingStudentCount : 0), '待处理')
            this.StatCard(String(this.overview.offerCount !== undefined ? this.overview.offerCount : 0), 'Offer 案例')
            this.StatCard(this.overview.profileCompleted === true ? '已完善' : '待完善', '资料状态')
          }.width('100%')

          if (this.loading) {
            Text('加载中…').fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
          }
          if (this.error.length > 0) {
            Text(this.error).fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
          }
          if (!this.loading && this.students.length === 0) {
            Text('暂无学生，学生预约后会显示在这里。').fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
          }
          ForEach(this.students, (s: StudentItem) => {
            Column({ space: 6 }) {
              Text((s.studentName !== undefined ? s.studentName : '学生') + ' · ' + statusName(s.status !== undefined ? s.status : ''))
                .fontSize(15).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).width('100%')
              Text('预约号 ' + s.appointmentId + ' · 期望咨询 ' + dateShort(s.expectedConsultAt !== undefined ? s.expectedConsultAt : ''))
                .fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
              Row({ space: 8 }) {
                if (s.status === 'PENDING' || s.status === 'PENDING_CONFIRM') {
                  Button('接受预约').fontSize(12).fontColor('#FFFFFF').backgroundColor('#000000').height(32).borderRadius(10).layoutWeight(1)
                    .onClick(() => { this.act(s.appointmentId, 'accept', '已接受预约'); })
                  Button('拒绝').fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).height(32).borderRadius(10).layoutWeight(1)
                    .onClick(() => { this.act(s.appointmentId, 'reject', '已拒绝预约'); })
                }
                if (s.status === 'ACCEPTED') {
                  Button('完成咨询').fontSize(12).fontColor('#FFFFFF').backgroundColor('#000000').height(32).borderRadius(10).layoutWeight(1)
                    .onClick(() => { this.act(s.appointmentId, 'complete', '咨询已完成'); })
                }
              }.width('100%')
            }
            .width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(14).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
          }, (s: StudentItem) => s.appointmentId)
        }.width('100%').padding({ left: 16, right: 16, top: 6, bottom: 24 })
      }.layoutWeight(1).width('100%')
    }.width('100%').height('100%').backgroundColor(SLX_PAGE)
  }

  @Builder
  StatCard(value: string, label: string) {
    Column({ space: 4 }) {
      Text(value).fontSize(19).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
      Text(label).fontSize(11).fontColor(SLX_TEXT_SECONDARY)
    }
    .layoutWeight(1).padding({ top: 14, bottom: 14, left: 6, right: 6 }).backgroundColor(SLX_WHITE).borderRadius(14).border({ width: 1, color: SLX_BORDER })
  }
}
