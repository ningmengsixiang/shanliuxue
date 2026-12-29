import { SlxSession } from '../core/Session';
import { University } from '../core/Models';
import { LoginView } from '../view/LoginView';
import { HomeView } from '../view/HomeView';
import { ExploreView } from '../view/ExploreView';
import { CommunityView, PostDetailView } from '../view/CommunityView';
import { MessagesView } from '../view/MessagesView';
import { MeView } from '../view/MeView';
import { UniversityDetailView } from '../view/UniversityDetailView';
import { SLX_BORDER, SLX_PAGE, SLX_TEXT, SLX_TEXT_TERTIARY, SLX_WHITE, SLX_YELLOW } from '../view/Theme';

interface TabDef {
  icon: string;
  label: string;
}

@Entry
@Component
struct Index {
  @State loggedIn: boolean = false;
  @State tab: number = 0;
  @State detailUniId: string = '';
  @State detailUniName: string = '';
  @State detailPostId: string = '';
  @State detailPostTitle: string = '';
  private tabs: TabDef[] = [
    { icon: '首', label: '首页' },
    { icon: '校', label: '院校' },
    { icon: '圈', label: '圈子' },
    { icon: '信', label: '消息' },
    { icon: '我', label: '我的' }
  ];

  aboutToAppear(): void {
    this.loggedIn = SlxSession.isLoggedIn();
  }

  @Builder
  TabItem(item: TabDef, index: number) {
    Column({ space: 2 }) {
      Text(item.icon)
        .fontSize(15)
        .fontWeight(FontWeight.Bold)
        .fontColor(this.tab === index ? SLX_TEXT : SLX_TEXT_TERTIARY)
        .width(28)
        .height(24)
        .textAlign(TextAlign.Center)
        .backgroundColor(this.tab === index ? SLX_YELLOW : SLX_WHITE)
        .borderRadius(12)
      Text(item.label)
        .fontSize(11)
        .fontColor(this.tab === index ? SLX_TEXT : SLX_TEXT_TERTIARY)
    }
    .layoutWeight(1)
    .height(58)
    .justifyContent(FlexAlign.Center)
    .onClick(() => {
      this.tab = index;
      this.detailUniId = '';
      this.detailPostId = '';
    })
  }

  build() {
    Column() {
      if (!this.loggedIn) {
        LoginView({
          onLoggedIn: () => {
            this.loggedIn = true;
            this.tab = 0;
          }
        })
      } else if (this.detailUniId.length > 0) {
        UniversityDetailView({
          universityId: this.detailUniId,
          fallbackName: this.detailUniName,
          onBack: () => {
            this.detailUniId = '';
          }
        })
      } else if (this.detailPostId.length > 0) {
        PostDetailView({
          postId: this.detailPostId,
          fallbackTitle: this.detailPostTitle,
          onBack: () => {
            this.detailPostId = '';
          }
        })
      } else {
        Column() {
          if (this.tab === 0) {
            HomeView({
              onOpenUniversity: (u: University) => {
                this.detailUniId = u.universityId;
                this.detailUniName = u.nameZh !== undefined ? u.nameZh : '';
              },
              onGoTab: (index: number) => {
                this.tab = index;
              }
            })
          } else if (this.tab === 1) {
            ExploreView({
              onOpenUniversity: (u: University) => {
                this.detailUniId = u.universityId;
                this.detailUniName = u.nameZh !== undefined ? u.nameZh : '';
              }
            })
          } else if (this.tab === 2) {
            CommunityView({
              onOpenPost: (id: string, title: string) => {
                this.detailPostId = id;
                this.detailPostTitle = title;
              }
            })
          } else if (this.tab === 3) {
            MessagesView()
          } else {
            MeView({
              onLogout: () => {
                this.loggedIn = false;
              }
            })
          }
        }
        .layoutWeight(1)
        .width('100%')

        Row() {
          ForEach(this.tabs, (item: TabDef, index: number) => {
            this.TabItem(item, index)
          }, (item: TabDef) => item.label)
        }
        .width('100%')
        .height(62)
        .backgroundColor(SLX_WHITE)
        .border({ width: { top: 1 }, color: SLX_BORDER })
      }
    }
    .width('100%')
    .height('100%')
    .backgroundColor(SLX_PAGE)
  }
}
