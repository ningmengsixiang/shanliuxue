import { SlxApi } from '../core/Api';
import { Major, Teacher, University } from '../core/Models';
import { countryName, joinStrings } from '../core/Format';
import { SLX_BLACK, SLX_BORDER, SLX_ORANGE, SLX_PAGE, SLX_SUBTLE, SLX_TEXT, SLX_TEXT_SECONDARY, SLX_WHITE, SLX_YELLOW } from './Theme';

@Component
export struct ExploreView {
  onOpenUniversity: (u: University) => void = () => {};
  @State kind: number = 0;
  @State query: string = '';
  @State loading: boolean = false;
  @State error: string = '';
  @State universities: University[] = [];
  @State majors: Major[] = [];
  @State teachers: Teacher[] = [];

  aboutToAppear(): void {
    this.load();
  }

  async load(): Promise<void> {
    this.loading = true;
    this.error = '';
    if (this.kind === 0) {
      const r = await SlxApi.getUniversities(50);
      if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
        this.universities = r.data.items;
      } else {
        this.universities = [];
        this.error = r.msg.length > 0 ? r.msg : '加载失败';
      }
    } else if (this.kind === 1) {
      const r = await SlxApi.getMajors(50);
      if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
        this.majors = r.data.items;
      } else {
        this.majors = [];
        this.error = r.msg.length > 0 ? r.msg : '加载失败';
      }
    } else {
      const r = await SlxApi.getTeachers(50);
      if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
        this.teachers = r.data.items;
      } else {
        this.teachers = [];
        this.error = r.msg.length > 0 ? r.msg : '加载失败';
      }
    }
    this.loading = false;
  }

  private switchKind(index: number): void {
    this.kind = index;
    this.query = '';
    this.load();
  }

  filteredUniversities(): University[] {
    const q = this.query.trim().toLowerCase();
    if (q.length === 0) {
      return this.universities;
    }
    return this.universities.filter((u: University) => {
      const hay = (u.nameZh !== undefined ? u.nameZh : '') + ' ' + (u.nameEn !== undefined ? u.nameEn : '') + ' ' + (u.country !== undefined ? u.country : '') + ' ' + (u.region !== undefined ? u.region : '');
      return hay.toLowerCase().indexOf(q) >= 0;
    });
  }

  filteredMajors(): Major[] {
    const q = this.query.trim().toLowerCase();
    if (q.length === 0) {
      return this.majors;
    }
    return this.majors.filter((m: Major) => {
      const hay = (m.nameZh !== undefined ? m.nameZh : '') + ' ' + (m.nameEn !== undefined ? m.nameEn : '') + ' ' + (m.category !== undefined ? m.category : '');
      return hay.toLowerCase().indexOf(q) >= 0;
    });
  }

  filteredTeachers(): Teacher[] {
    const q = this.query.trim().toLowerCase();
    if (q.length === 0) {
      return this.teachers;
    }
    return this.teachers.filter((t: Teacher) => {
      const hay = (t.name !== undefined ? t.name : '') + ' ' + (t.city !== undefined ? t.city : '') + ' ' + joinStrings(t.tags, ' ');
      return hay.toLowerCase().indexOf(q) >= 0;
    });
  }

  resultText(): string {
    if (this.loading) {
      return '加载中…';
    }
    if (this.error.length > 0) {
      return this.error;
    }
    const count = this.kind === 0 ? this.filteredUniversities().length : (this.kind === 1 ? this.filteredMajors().length : this.filteredTeachers().length);
    if (count === 0) {
      return this.query.length === 0 ? '暂无数据' : '没有找到匹配结果';
    }
    return '共 ' + count + ' 条结果';
  }

  showMajorDetail(m: Major): void {
    AlertDialog.show({
      title: m.nameZh !== undefined ? m.nameZh : '专业',
      message: '英文名：' + (m.nameEn !== undefined ? m.nameEn : '') + '\n门类：' + (m.category !== undefined ? m.category : '—') + '\n学科方向：' + (m.discipline !== undefined ? m.discipline : '—'),
      confirm: { value: '知道了', action: () => {} }
    });
  }

  showTeacherDetail(t: Teacher): void {
    const countries = t.expertiseCountries !== undefined ? t.expertiseCountries.map((c: string) => countryName(c)).join('、') : '—';
    AlertDialog.show({
      title: (t.name !== undefined ? t.name : '名师') + (t.verified === true ? ' · 已认证' : ''),
      message: '城市：' + (t.city !== undefined ? t.city : '—') + '\n标签：' + joinStrings(t.tags, ' / ') + '\n擅长国家：' + countries + '\n擅长业务：' + joinStrings(t.expertiseBusiness, '、') + '\n粉丝：' + (t.followerCount !== undefined ? t.followerCount : 0),
      confirm: { value: '知道了', action: () => {} }
    });
  }

  @Builder
  KindTab(label: string, index: number) {
    Text(label)
      .fontSize(14)
      .fontWeight(this.kind === index ? FontWeight.Bold : FontWeight.Regular)
      .fontColor(this.kind === index ? SLX_BLACK : SLX_TEXT_SECONDARY)
      .textAlign(TextAlign.Center)
      .layoutWeight(1)
      .padding({ top: 10, bottom: 10 })
      .backgroundColor(this.kind === index ? SLX_YELLOW : SLX_PAGE)
      .borderRadius(10)
      .onClick(() => {
        this.switchKind(index);
      })
  }

  build() {
    Column() {
      Row() {
        Text('探索').fontSize(22).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
      }.width('100%').padding({ left: 16, right: 16, top: 10, bottom: 6 })

      Row({ space: 6 }) {
        this.KindTab('院校', 0)
        this.KindTab('专业', 1)
        this.KindTab('名师', 2)
      }.width('100%').padding({ left: 16, right: 16, bottom: 8 })

      Row({ space: 8 }) {
        TextInput({ placeholder: '搜索院校 / 专业 / 名师', text: this.query })
          .height(42)
          .backgroundColor(SLX_SUBTLE)
          .borderRadius(12)
          .layoutWeight(1)
          .onChange((value: string) => {
            this.query = value;
          })
        Button('刷新')
          .fontSize(12)
          .fontColor(SLX_TEXT)
          .backgroundColor(SLX_WHITE)
          .border({ width: 1, color: SLX_BORDER })
          .height(42)
          .onClick(() => {
            this.load();
          })
      }.width('100%').padding({ left: 16, right: 16, bottom: 6 })

      Text(this.resultText())
        .fontSize(13)
        .fontColor(SLX_TEXT_SECONDARY)
        .width('100%')
        .padding({ left: 16, right: 16, bottom: 4 })

      Scroll() {
        Column({ space: 10 }) {
          if (this.kind === 0) {
            ForEach(this.filteredUniversities(), (u: University) => {
              Column({ space: 5 }) {
                Row() {
                  Text(u.nameZh !== undefined ? u.nameZh : '院校').fontSize(16).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).layoutWeight(1)
                  if (u.worldRank !== undefined && u.worldRank > 0) {
                    Text('QS #' + u.worldRank).fontSize(12).fontWeight(FontWeight.Medium).fontColor(SLX_ORANGE)
                  }
                }.width('100%')
                Text(countryName(u.country !== undefined ? u.country : '') + ' · ' + (u.region !== undefined ? u.region : '') + ' · ' + (u.nameEn !== undefined ? u.nameEn : ''))
                  .fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
                Button('查看详情与招生要求 ›')
                  .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_YELLOW).borderRadius(10).height(30)
                  .onClick(() => {
                    this.onOpenUniversity(u);
                  })
              }
              .width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(16).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }, (u: University) => u.universityId)
          }
          if (this.kind === 1) {
            ForEach(this.filteredMajors(), (m: Major) => {
              Column({ space: 4 }) {
                Text(m.nameZh !== undefined ? m.nameZh : '专业').fontSize(16).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
                Text(m.nameEn !== undefined ? m.nameEn : '').fontSize(12).fontColor(SLX_TEXT_SECONDARY)
                Text('门类：' + (m.category !== undefined ? m.category : '—') + ' · 学科：' + (m.discipline !== undefined ? m.discipline : '—'))
                  .fontSize(12).fontColor(SLX_TEXT_SECONDARY)
                Button('查看专业详情 ›')
                  .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_SUBTLE).borderRadius(10).height(30)
                  .onClick(() => {
                    this.showMajorDetail(m);
                  })
              }
              .width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(16).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }, (m: Major) => m.majorId)
          }
          if (this.kind === 2) {
            ForEach(this.filteredTeachers(), (t: Teacher) => {
              Column({ space: 4 }) {
                Text((t.name !== undefined ? t.name : '名师') + (t.verified === true ? ' · 已认证' : ''))
                  .fontSize(16).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
                Text((t.city !== undefined ? t.city : '—') + ' · 粉丝 ' + (t.followerCount !== undefined ? t.followerCount : 0))
                  .fontSize(12).fontColor(SLX_TEXT_SECONDARY)
                Text('擅长：' + joinStrings(t.expertiseBusiness, '、')).fontSize(12).fontColor(SLX_TEXT_SECONDARY)
                Button('查看名师详情 ›')
                  .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_SUBTLE).borderRadius(10).height(30)
                  .onClick(() => {
                    this.showTeacherDetail(t);
                  })
              }
              .width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(16).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }, (t: Teacher) => t.teacherId)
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
