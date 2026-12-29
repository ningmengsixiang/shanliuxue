import { SlxApi } from '../core/Api';
import { SlxSession } from '../core/Session';
import { AgreementItem, LoginData } from '../core/Models';
import { SLX_BLACK, SLX_BORDER, SLX_GREEN, SLX_PAGE, SLX_RED, SLX_SUBTLE, SLX_TEXT, SLX_TEXT_SECONDARY, SLX_WHITE, SLX_YELLOW } from './Theme';

@Component
export struct LoginView {
  onLoggedIn: () => void = () => {};
  @State phone: string = '';
  @State code: string = '';
  @State agreed: boolean = true;
  @State status: string = '';
  @State statusIsError: boolean = false;
  @State sending: boolean = false;
  @State loggingIn: boolean = false;
  private agreementIds: string[] = ['9000000000000000001', '9000000000000000002'];

  aboutToAppear(): void {
    this.loadAgreements();
  }

  async loadAgreements(): Promise<void> {
    const resp = await SlxApi.getAgreements();
    if (resp.code === 200 && resp.data !== undefined) {
      const ids: string[] = [];
      resp.data.forEach((item: AgreementItem) => {
        const id = item.agreementVersionId !== undefined ? item.agreementVersionId : (item.agreementId !== undefined ? item.agreementId : item.id);
        if (id !== undefined && id.length > 0) {
          ids.push(id);
        }
      });
      if (ids.length > 0) {
        this.agreementIds = ids;
      }
    }
  }

  async sendCode(): Promise<void> {
    if (this.sending) {
      return;
    }
    if (this.phone.length !== 11 || !this.phone.startsWith('1')) {
      this.status = '请输入正确的 11 位手机号';
      this.statusIsError = true;
      return;
    }
    this.sending = true;
    this.statusIsError = false;
    this.status = '正在发送验证码…';
    const resp = await SlxApi.sendSmsCode(this.phone);
    this.sending = false;
    if (resp.code === 200 || resp.code === 42901) {
      this.status = '验证码已发送，本地联调验证码为 123456';
      this.statusIsError = false;
    } else {
      this.status = resp.msg.length > 0 ? resp.msg : '验证码发送失败';
      this.statusIsError = true;
    }
  }

  async doLogin(): Promise<void> {
    if (this.loggingIn) {
      return;
    }
    if (!this.agreed) {
      this.status = '请先阅读并勾选同意用户协议与隐私政策';
      this.statusIsError = true;
      return;
    }
    if (this.phone.length !== 11) {
      this.status = '请输入正确的 11 位手机号';
      this.statusIsError = true;
      return;
    }
    if (this.code.length === 0) {
      this.status = '请输入验证码';
      this.statusIsError = true;
      return;
    }
    this.loggingIn = true;
    this.statusIsError = false;
    this.status = '正在登录…';
    const resp = await SlxApi.login(this.phone, this.code, this.agreementIds);
    this.loggingIn = false;
    const data: LoginData | undefined = resp.data;
    if (resp.code === 200 && data !== undefined && data.tokens !== undefined && data.tokens.accessToken.length > 0) {
      SlxSession.save(data.tokens.accessToken, this.phone);
      this.status = '登录成功';
      this.statusIsError = false;
      this.onLoggedIn();
    } else {
      this.status = resp.msg.length > 0 ? resp.msg : '登录失败，请检查验证码';
      this.statusIsError = true;
    }
  }

  build() {
    Scroll() {
      Column({ space: 14 }) {
        Text('闪留学 · SHANLIUXUE')
          .fontSize(13)
          .fontWeight(FontWeight.Bold)
          .fontColor(SLX_TEXT)
          .width('100%')
        Text('从这里，去更大的世界')
          .fontSize(28)
          .fontWeight(FontWeight.Bold)
          .fontColor(SLX_BLACK)
          .width('100%')
        Text('留学选校、名师咨询、申请经验与 AI 助手，一站完成。')
          .fontSize(14)
          .fontColor(SLX_TEXT_SECONDARY)
          .width('100%')

        Column({ space: 10 }) {
          Text('手机号').fontSize(12).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT_SECONDARY).width('100%')
          TextInput({ placeholder: '请输入 11 位手机号', text: this.phone })
            .type(InputType.PhoneNumber)
            .maxLength(11)
            .height(48)
            .backgroundColor(SLX_SUBTLE)
            .borderRadius(12)
            .onChange((value: string) => {
              this.phone = value;
            })
          Text('验证码').fontSize(12).fontWeight(FontWeight.Medium).fontColor(SLX_TEXT_SECONDARY).width('100%')
          Row({ space: 8 }) {
            TextInput({ placeholder: '6 位验证码', text: this.code })
              .type(InputType.Number)
              .maxLength(6)
              .height(48)
              .backgroundColor(SLX_SUBTLE)
              .borderRadius(12)
              .layoutWeight(1)
              .onChange((value: string) => {
                this.code = value;
              })
            Button(this.sending ? '发送中' : '获取验证码')
              .height(48)
              .width(112)
              .fontSize(13)
              .fontColor(SLX_TEXT)
              .backgroundColor(SLX_YELLOW)
              .borderRadius(12)
              .enabled(!this.sending)
              .onClick(() => {
                this.sendCode();
              })
          }.width('100%')
          Text('本地联调验证码：123456（学生 13800000002 / 老师 13900000001）')
            .fontSize(12)
            .fontColor(SLX_TEXT_SECONDARY)
            .width('100%')
          Row({ space: 6 }) {
            Checkbox({ name: 'agreement' })
              .select(this.agreed)
              .selectedColor(SLX_YELLOW)
              .onChange((value: boolean) => {
                this.agreed = value;
              })
            Text('我已阅读并同意《用户协议》与《隐私政策》')
              .fontSize(12)
              .fontColor(SLX_TEXT_SECONDARY)
              .layoutWeight(1)
          }.width('100%')
          Button(this.loggingIn ? '登录中…' : '登录 / 注册')
            .width('100%')
            .height(48)
            .fontWeight(FontWeight.Medium)
            .fontColor(SLX_WHITE)
            .backgroundColor(SLX_BLACK)
            .borderRadius(14)
            .enabled(!this.loggingIn)
            .onClick(() => {
              this.doLogin();
            })
          if (this.status.length > 0) {
            Text(this.status)
              .fontSize(12)
              .fontColor(this.statusIsError ? SLX_RED : SLX_GREEN)
              .width('100%')
          }
        }
        .width('100%')
        .padding(16)
        .backgroundColor(SLX_WHITE)
        .borderRadius(16)
        .border({ width: 1, color: SLX_BORDER })
      }
      .width('100%')
      .padding({ left: 24, right: 24, top: 40, bottom: 24 })
    }
    .width('100%')
    .height('100%')
    .backgroundColor(SLX_PAGE)
  }
}
