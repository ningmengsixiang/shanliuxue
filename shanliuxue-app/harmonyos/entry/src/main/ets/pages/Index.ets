import { SlxApi } from '../core/Api';
import { SlxSession } from '../core/Session';
import { University } from '../core/Models';
import { LoginView } from '../view/LoginView';
import { HomeView } from '../view/HomeView';
import { CommunityView, PostDetailView } from '../view/CommunityView';
import { MeView } from '../view/MeView';
import { UniversityDetailView } from '../view/UniversityDetailView';
import { FeatureView } from '../view/FeatureView';
import { AiView } from '../view/AiView';
import { TranslateView } from '../view/TranslateView';
import { PublishView } from '../view/PublishView';
import { TeacherStudentsView } from '../view/TeacherStudentsView';
import { SLX_BORDER, SLX_DARK, SLX_PAGE, SLX_TEXT, SLX_TEXT_TERTIARY, SLX_WHITE, SLX_YELLOW } from '../view/Theme';

interface TabDef {
  key: string;
  icon: string;
  label: string;
}

@Entry
@Component
struct Index {
  @State loggedIn: boolean = false;
  @State isTeacher: boolean = false;
  @State tabKey: string = 'home';
  @State route: string = '';
  @State routePayload: string = '';
  @State detailUniId: string = '';
  @State detailUniName: string = '';
  @State detailPostId: string = '';
  @State detailPostTitle: string = '';
  @State toast: string = '';
  private studentTabs: TabDef[] = [
    { key: 'home', icon: '首', label: '首页' },
    { key: 'ai', icon: 'AI', label: 'AI小闪' },
    { key: 'circle', icon: '圈', label: '圈子' },
    { key: 'translate', icon: '译', label: '翻译' },
    { key: 'me', icon: '我', label: '我的' }
  ];
  private teacherTabs: TabDef[] = [
    { key: 'circle', icon: '圈', label: '圈子' },
    { key: 'ai', icon: 'AI', label: 'AI小闪' },
    { key: 'students', icon: '生', label: '我的学生' },
    { key: 'me', icon: '我', label: '我的' }
  ];

  aboutToAppear(): void {
    this.loggedIn = SlxSession.isLoggedIn();
    if (this.loggedIn) {
      this.refreshIdentity();
    }
  }

  async refreshIdentity(): Promise<void> {
    const boot = await SlxApi.getBootstrap();
    if (boot.code === 200 && boot.data !== undefined && boot.data.user !== undefined) {
      this.isTeacher = boot.data.user.identity === 'EDUCATOR';
      if (this.isTeacher && (this.tabKey === 'home' || this.tabKey === 'translate')) {
        this.tabKey = 'circle';
      }
      if (!this.isTeacher && this.tabKey === 'students') {
        this.tabKey = 'home';
      }
    }
  }

  currentTabs(): TabDef[] {
    return this.isTeacher ? this.teacherTabs : this.studentTabs;
  }

  openFeature(kind: string): void {
    if (kind === 'ai') {
      this.tabKey = 'ai';
      return;
    }
    if (kind === 'translate') {
      this.tabKey = 'translate';
      return;
    }
    if (kind === 'publish') {
      this.route = 'publish';
      return;
    }
    this.route = 'feature';
    this.routePayload = kind;
  }

  closeRoute(): void {
    this.route = '';
    this.routePayload = '';
  }

  showToast(msg: string): void {
    this.toast = msg;
  }

  @Builder
  TabItem(item: TabDef, index: number) {
    Column({ space: 2 }) {
      Text(item.icon)
        .fontSize(15)
        .fontWeight(FontWeight.Bold)
        .fontColor(this.tabKey === item.key ? SLX_TEXT : SLX_TEXT_TERTIARY)
        .width(28)
        .height(22)
        .textAlign(TextAlign.Center)
        .backgroundColor(this.tabKey === item.key ? SLX_YELLOW : SLX_WHITE)
        .borderRadius(11)
      Text(item.label)
        .fontSize(11)
        .fontColor(this.tabKey === item.key ? SLX_TEXT : SLX_TEXT_TERTIARY)
    }
    .layoutWeight(1)
    .height(58)
    .justifyContent(FlexAlign.Center)
    .onClick(() => {
      this.tabKey = item.key;
      this.closeRoute();
      this.detailUniId = '';
      this.detailPostId = '';
    })
  }

  build() {
    Stack({ alignContent: Alignment.Bottom }) {
      Column() {
        if (!this.loggedIn) {
          LoginView({
            onLoggedIn: () => {
              this.loggedIn = true;
              this.tabKey = 'home';
              this.refreshIdentity();
            }
          })
        } else if (this.detailUniId.length > 0) {
          UniversityDetailView({
            universityId: this.detailUniId,
            fallbackName: this.detailUniName,
            onBack: () => { this.detailUniId = ''; }
          })
        } else if (this.detailPostId.length > 0) {
          PostDetailView({
            postId: this.detailPostId,
            fallbackTitle: this.detailPostTitle,
            onBack: () => { this.detailPostId = ''; }
          })
        } else if (this.route === 'feature') {
          FeatureView({
            kind: this.routePayload,
            onBack: () => { this.closeRoute(); },
            onToast: (msg: string) => { this.showToast(msg); }
          })
        } else if (this.route === 'publish') {
          PublishView({
            onBack: () => { this.closeRoute(); },
            onPublished: () => {
              this.closeRoute();
              this.tabKey = 'circle';
              this.showToast('发布成功');
            }
          })
        } else if (this.tabKey === 'home') {
          HomeView({
            onOpenUniversity: (u: University) => {
              this.detailUniId = u.universityId;
              this.detailUniName = u.nameZh !== undefined ? u.nameZh : '';
            },
            onGoTab: (key: string) => { this.tabKey = key; },
            onOpenFeature: (kind: string) => { this.openFeature(kind); }
          })
        } else if (this.tabKey === 'ai') {
          AiView()
        } else if (this.tabKey === 'circle') {
          CommunityView({
            onOpenPublish: () => { this.route = 'publish'; },
            onOpenPost: (id: string, title: string) => {
              this.detailPostId = id;
              this.detailPostTitle = title;
            }
          })
        } else if (this.tabKey === 'translate') {
          TranslateView()
        } else if (this.tabKey === 'students') {
          TeacherStudentsView({
            onToast: (msg: string) => { this.showToast(msg); }
          })
        } else {
          MeView({
            onOpenFeature: (kind: string) => { this.openFeature(kind); },
            onSwitchIdentity: () => { this.refreshIdentity(); },
            onLogout: () => {
              this.loggedIn = false;
              this.isTeacher = false;
              this.tabKey = 'home';
            }
          })
        }
        .layoutWeight(1)
        .width('100%')

        if (this.detailUniId.length === 0 && this.detailPostId.length === 0 && this.route.length === 0) {
          Row() {
            ForEach(this.currentTabs(), (item: TabDef, index: number) => {
              this.TabItem(item, index)
            }, (item: TabDef) => item.key)
          }
          .width('100%')
          .height(62)
          .backgroundColor(SLX_WHITE)
          .border({ width: { top: 1 }, color: SLX_BORDER })
        }
      }
      .width('100%')
      .height('100%')

      if (this.toast.length > 0) {
        Text(this.toast)
          .fontSize(13)
          .fontColor('#FFFFFF')
          .backgroundColor(SLX_DARK)
          .borderRadius(18)
          .padding({ left: 16, right: 16, top: 9, bottom: 9 })
          .margin({ bottom: 86 })
          .onClick(() => { this.toast = ''; })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor(SLX_PAGE)
  }
}
