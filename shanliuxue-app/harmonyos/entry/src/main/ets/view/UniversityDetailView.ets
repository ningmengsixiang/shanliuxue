import { SlxApi } from '../core/Api';
import { AdmissionInfo, CollectionItem, University } from '../core/Models';
import { countryName } from '../core/Format';
import { SLX_BLACK, SLX_BORDER, SLX_GREEN, SLX_ORANGE, SLX_PAGE, SLX_RED, SLX_TEXT, SLX_TEXT_SECONDARY, SLX_WHITE, SLX_YELLOW, SLX_YELLOW_SOFT } from './Theme';

@Component
export struct UniversityDetailView {
  @Prop universityId: string = '';
  @Prop fallbackName: string = '';
  onBack: () => void = () => {};
  @State hasDetail: boolean = false;
  @State detail: University = { universityId: '' };
  @State error: string = '';
  @State favorite: boolean = false;
  @State favoriteBusy: boolean = false;
  @State schoolBusy: boolean = false;
  @State notice: string = '';

  aboutToAppear(): void {
    this.load();
  }

  async load(): Promise<void> {
    const d = await SlxApi.getUniversity(this.universityId);
    const fav = await SlxApi.getCollections();
    if (d.code === 200 && d.data !== undefined) {
      this.detail = d.data;
      this.hasDetail = true;
    } else {
      this.error = d.msg.length > 0 ? d.msg : '院校详情加载失败';
    }
    if (fav.code === 200 && fav.data !== undefined && fav.data.items !== undefined) {
      this.favorite = fav.data.items.some((item: CollectionItem) => {
        const target = item.targetId !== undefined ? item.targetId : (item.universityId !== undefined ? item.universityId : '');
        return target === this.universityId;
      });
    }
  }

  async toggleFavorite(): Promise<void> {
    if (this.favoriteBusy) {
      return;
    }
    this.favoriteBusy = true;
    const resp = this.favorite
      ? await SlxApi.removeFavorite(this.universityId)
      : await SlxApi.addFavorite(this.universityId);
    this.favoriteBusy = false;
    if (resp.code === 200) {
      this.favorite = !this.favorite;
      this.notice = this.favorite ? '已收藏该院校' : '已取消收藏';
    } else {
      this.notice = resp.msg.length > 0 ? resp.msg : '操作失败';
    }
  }

  async addSchoolList(): Promise<void> {
    if (this.schoolBusy) {
      return;
    }
    this.schoolBusy = true;
    const resp = await SlxApi.addSchoolList(this.universityId);
    this.schoolBusy = false;
    this.notice = resp.code === 200 ? '已加入选校清单，可在「我的」中查看' : (resp.msg.length > 0 ? resp.msg : '加入选校清单失败');
  }

  @Builder
  DetailSection(title: string, body: string) {
    Column({ space: 6 }) {
      Text(title).fontSize(16).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
      Text(body).fontSize(13).fontColor(SLX_TEXT_SECONDARY).lineHeight(20).width('100%')
    }
    .width('100%')
    .padding(16)
    .backgroundColor(SLX_WHITE)
    .borderRadius(16)
    .border({ width: 1, color: SLX_BORDER })
    .alignItems(HorizontalAlign.Start)
  }

  admissionText(info: AdmissionInfo): string {
    const lines: string[] = [];
    if (info.intro !== undefined && info.intro.length > 0) {
      lines.push(info.intro);
    }
    lines.push('录取率区间：' + (info.acceptanceRateMin !== undefined ? info.acceptanceRateMin : '—') + ' – ' + (info.acceptanceRateMax !== undefined ? info.acceptanceRateMax : '—'));
    lines.push('截止时间：' + (info.deadlineText !== undefined ? info.deadlineText : '—'));
    lines.push('入学季：' + (info.termText !== undefined ? info.termText : '—'));
    lines.push('语言要求：' + (info.examRequirement !== undefined ? info.examRequirement : '—'));
    lines.push('申请材料：' + (info.materials !== undefined ? info.materials : '—'));
    lines.push('申请流程：' + (info.process !== undefined ? info.process : '—'));
    lines.push('学费 ' + (info.tuitionMinUsd !== undefined ? info.tuitionMinUsd : '-') + '–' + (info.tuitionMaxUsd !== undefined ? info.tuitionMaxUsd : '-') + ' USD/年，总计 ' + (info.totalCostMinUsd !== undefined ? info.totalCostMinUsd : '-') + '–' + (info.totalCostMaxUsd !== undefined ? info.totalCostMaxUsd : '-') + ' USD/年');
    if (info.sourceNote !== undefined && info.sourceNote.length > 0) {
      lines.push('数据说明：' + info.sourceNote);
    }
    return lines.join('\n');
  }

  build() {
    Column() {
      Row() {
        Text('‹ 返回')
          .fontSize(15)
          .fontWeight(FontWeight.Medium)
          .fontColor(SLX_TEXT)
          .padding({ top: 10, bottom: 10, right: 12 })
          .onClick(() => {
            this.onBack();
          })
        Text(this.fallbackName.length > 0 ? this.fallbackName : '院校详情')
          .fontSize(18).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).layoutWeight(1).textAlign(TextAlign.Center)
        Text('      ').fontSize(15).width(48)
      }.width('100%').padding({ left: 12, right: 12, top: 4, bottom: 4 })

      Scroll() {
        Column({ space: 12 }) {
          if (this.error.length > 0) {
            Text(this.error).fontSize(14).fontColor(SLX_RED).width('100%')
          }
          if (!this.hasDetail && this.error.length === 0) {
            Text('正在加载院校详情…').fontSize(14).fontColor(SLX_TEXT_SECONDARY).width('100%')
          }
          if (this.hasDetail) {
            Column({ space: 6 }) {
              Text(this.detail.nameZh !== undefined ? this.detail.nameZh : this.fallbackName)
                .fontSize(24).fontWeight(FontWeight.Bold).fontColor(SLX_BLACK)
              Text((this.detail.nameEn !== undefined ? this.detail.nameEn : '') + ' · ' + countryName(this.detail.country !== undefined ? this.detail.country : '') + ' ' + (this.detail.region !== undefined ? this.detail.region : ''))
                .fontSize(13).fontColor(SLX_TEXT_SECONDARY)
              Text(this.detail.worldRank !== undefined && this.detail.worldRank > 0
                ? '世界排名 #' + this.detail.worldRank + '（' + (this.detail.worldRankSource !== undefined ? this.detail.worldRankSource : '—') + ' ' + (this.detail.worldRankYear !== undefined ? this.detail.worldRankYear : '') + '）'
                : '综合排名以官方最新口径为准')
                .fontSize(13).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT)
              Text('浏览 ' + (this.detail.viewCount !== undefined ? this.detail.viewCount : 0) + ' · 开设项目 ' + (this.detail.facultyCounts !== undefined && this.detail.facultyCounts.programCount !== undefined ? this.detail.facultyCounts.programCount : 0) + ' 个')
                .fontSize(12).fontColor(SLX_TEXT_SECONDARY)
            }
            .width('100%').padding(18).backgroundColor(SLX_YELLOW).borderRadius(20).alignItems(HorizontalAlign.Start)

            Row({ space: 10 }) {
              Button(this.favorite ? '已收藏（点击取消）' : '收藏院校')
                .fontSize(13).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).borderRadius(14)
                .layoutWeight(1).height(42).enabled(!this.favoriteBusy)
                .onClick(() => {
                  this.toggleFavorite();
                })
              Button('加入选校清单')
                .fontSize(13).fontColor(SLX_WHITE).backgroundColor(SLX_BLACK).borderRadius(14)
                .layoutWeight(1).height(42).enabled(!this.schoolBusy)
                .onClick(() => {
                  this.addSchoolList();
                })
            }.width('100%')

            if (this.notice.length > 0) {
              Text(this.notice).fontSize(13).fontColor(SLX_TEXT).width('100%').padding(12).backgroundColor(SLX_YELLOW_SOFT).borderRadius(12)
            }

            if (this.detail.intro !== undefined && this.detail.intro.length > 0) {
              this.DetailSection('学校简介', this.detail.intro)
            }
            if (this.detail.history !== undefined && this.detail.history.length > 0) {
              this.DetailSection('历史沿革', this.detail.history)
            }
            if (this.detail.location !== undefined && this.detail.location.length > 0) {
              this.DetailSection('地理位置', this.detail.location)
            }
            if (this.detail.examEnvironment !== undefined && this.detail.examEnvironment.length > 0) {
              this.DetailSection('考试与语言环境', this.detail.examEnvironment)
            }
            if (this.detail.admission !== undefined && this.detail.admission.BACHELOR !== undefined) {
              this.DetailSection('本科申请', this.admissionText(this.detail.admission.BACHELOR))
            }
            if (this.detail.admission !== undefined && this.detail.admission.MASTER !== undefined) {
              this.DetailSection('硕士申请', this.admissionText(this.detail.admission.MASTER))
            }
            if (this.detail.admission === undefined || (this.detail.admission.BACHELOR === undefined && this.detail.admission.MASTER === undefined)) {
              this.DetailSection('招生信息', '暂未录入招生要求，可咨询闪留学顾问获取最新信息。')
            }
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
