import { SlxApi } from '../core/Api';
import { CommentItem, Post } from '../core/Models';
import { dateShort, joinStrings, statusName } from '../core/Format';
import { SLX_BORDER, SLX_ORANGE, SLX_PAGE, SLX_RED, SLX_TEXT, SLX_TEXT_SECONDARY, SLX_WHITE, SLX_YELLOW } from './Theme';

@Component
export struct CommunityView {
  onOpenPost: (id: string, title: string) => void = () => {};
  onOpenPublish: () => void = () => {};
  @State loading: boolean = true;
  @State error: string = '';
  @State posts: Post[] = [];

  aboutToAppear(): void {
    this.load();
  }

  async load(): Promise<void> {
    this.loading = true;
    this.error = '';
    const r = await SlxApi.getPosts(50);
    this.loading = false;
    if (r.code === 200 && r.data !== undefined && r.data.items !== undefined) {
      this.posts = r.data.items;
    } else {
      this.posts = [];
      this.error = r.msg.length > 0 ? r.msg : '加载失败';
    }
  }

  async toggleLike(index: number): Promise<void> {
    const p = this.posts[index];
    const next = !(p.liked === true);
    const r = await SlxApi.reactPost(p.postId, next);
    if (r.code === 200) {
      p.liked = next;
      const oldCount = p.likeCount !== undefined ? p.likeCount : 0;
      p.likeCount = next ? oldCount + 1 : Math.max(0, oldCount - 1);
      this.posts = this.posts.slice();
    }
  }

  build() {
    Column() {
      Row() {
        Text('圈子').fontSize(22).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT)
        Blank()
        Button('发布')
          .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_YELLOW).border({ width: 1, color: SLX_BORDER }).height(32)
          .onClick(() => { this.onOpenPublish(); })
        Button('刷新')
          .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_WHITE).border({ width: 1, color: SLX_BORDER }).height(32).margin({ left: 6 })
          .onClick(() => {
            this.load();
          })
      }.width('100%').padding({ left: 16, right: 16, top: 10, bottom: 6 })

      Scroll() {
        Column({ space: 10 }) {
          if (this.loading) {
            Text('正在加载圈子…').fontSize(14).fontColor(SLX_TEXT_SECONDARY).width('100%')
          }
          if (this.error.length > 0) {
            Text(this.error).fontSize(14).fontColor(SLX_RED).width('100%')
          }
          if (!this.loading && this.error.length === 0) {
            Text('共 ' + this.posts.length + ' 条留学经验与讨论').fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
          }
          ForEach(this.posts, (p: Post, index: number) => {
            Column({ space: 6 }) {
              Text(p.title !== undefined ? p.title : '留学经验分享')
                .fontSize(16).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).width('100%')
              Text((p.authorName !== undefined ? p.authorName : '闪友') + ' · ' + dateShort(p.publishedAt !== undefined ? p.publishedAt : '') + ' · ' + statusName(p.contentStatus !== undefined ? p.contentStatus : ''))
                .fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
              if (p.topicTags !== undefined && p.topicTags.length > 0) {
                Text('#' + p.topicTags.join(' #')).fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
              }
              Row() {
                Button((p.liked === true ? '♥ 已赞 ' : '♡ 点赞 ') + (p.likeCount !== undefined ? p.likeCount : 0))
                  .fontSize(13).fontColor(p.liked === true ? SLX_ORANGE : SLX_TEXT).backgroundColor(SLX_PAGE).height(30)
                  .onClick(() => {
                    this.toggleLike(index);
                  })
                Text('评论 ' + (p.commentCount !== undefined ? p.commentCount : 0))
                  .fontSize(13).fontColor(SLX_TEXT_SECONDARY).margin({ left: 12 })
                Blank()
                Button('查看详情 ›')
                  .fontSize(12).fontColor(SLX_TEXT).backgroundColor(SLX_PAGE).height(30)
                  .onClick(() => {
                    this.onOpenPost(p.postId, p.title !== undefined ? p.title : '帖子详情');
                  })
              }.width('100%')
            }
            .width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(16).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
          }, (p: Post) => p.postId)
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

@Component
export struct PostDetailView {
  @Prop postId: string = '';
  @Prop fallbackTitle: string = '';
  onBack: () => void = () => {};
  @State loading: boolean = true;
  @State error: string = '';
  @State hasPost: boolean = false;
  @State post: Post = { postId: '' };
  @State comments: CommentItem[] = [];

  aboutToAppear(): void {
    this.load();
  }

  async load(): Promise<void> {
    this.loading = true;
    const p = await SlxApi.getPost(this.postId);
    const c = await SlxApi.getComments(this.postId);
    this.loading = false;
    if (p.code === 200 && p.data !== undefined) {
      this.post = p.data;
      this.hasPost = true;
    } else {
      this.error = p.msg.length > 0 ? p.msg : '帖子加载失败';
    }
    if (c.code === 200 && c.data !== undefined && c.data.items !== undefined) {
      this.comments = c.data.items;
    }
  }

  build() {
    Column() {
      Row() {
        Text('‹ 返回')
          .fontSize(15).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT).padding({ top: 10, bottom: 10, right: 12 })
          .onClick(() => {
            this.onBack();
          })
        Text('帖子详情').fontSize(18).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).layoutWeight(1).textAlign(TextAlign.Center)
        Text('      ').fontSize(15).width(48)
      }.width('100%').padding({ left: 12, right: 12, top: 4, bottom: 4 })

      Scroll() {
        Column({ space: 12 }) {
          if (this.loading) {
            Text('正在加载帖子…').fontSize(14).fontColor(SLX_TEXT_SECONDARY).width('100%')
          }
          if (this.error.length > 0) {
            Text(this.error).fontSize(14).fontColor(SLX_RED).width('100%')
          }
          if (this.hasPost) {
            Column({ space: 8 }) {
              Text(this.post.title !== undefined ? this.post.title : this.fallbackTitle)
                .fontSize(20).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).width('100%')
              Text((this.post.authorName !== undefined ? this.post.authorName : '闪友') + ' · ' + dateShort(this.post.publishedAt !== undefined ? this.post.publishedAt : ''))
                .fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
              Text(this.post.content !== undefined ? this.post.content : (this.post.summary !== undefined ? this.post.summary : '正文内容由作者发布。'))
                .fontSize(14).fontColor(SLX_TEXT).lineHeight(22).width('100%')
              Text('点赞 ' + (this.post.likeCount !== undefined ? this.post.likeCount : 0) + ' · 评论 ' + (this.post.commentCount !== undefined ? this.post.commentCount : 0) + ' · 收藏 ' + (this.post.favoriteCount !== undefined ? this.post.favoriteCount : 0))
                .fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
            }
            .width('100%').padding(16).backgroundColor(SLX_WHITE).borderRadius(16).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)

            Text('全部评论（' + this.comments.length + '）').fontSize(17).fontWeight(FontWeight.Bold).fontColor(SLX_TEXT).width('100%')
            if (this.comments.length === 0) {
              Text('还没有评论，去 App 里说说你的看法吧。').fontSize(13).fontColor(SLX_TEXT_SECONDARY).width('100%')
            }
            ForEach(this.comments, (c: CommentItem, index: number) => {
              Column({ space: 4 }) {
                Text((c.authorName !== undefined ? c.authorName : '闪友') + ' · ' + dateShort(c.createdAt !== undefined ? c.createdAt : (c.publishedAt !== undefined ? c.publishedAt : '')))
                  .fontSize(12).fontColor(SLX_TEXT_SECONDARY).width('100%')
                Text(c.content !== undefined ? c.content : (c.body !== undefined ? c.body : ''))
                  .fontSize(14).fontColor(SLX_TEXT).width('100%')
              }
              .width('100%').padding(14).backgroundColor(SLX_WHITE).borderRadius(14).border({ width: 1, color: SLX_BORDER }).alignItems(HorizontalAlign.Start)
            }, (c: CommentItem, index: number) => String(index))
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
