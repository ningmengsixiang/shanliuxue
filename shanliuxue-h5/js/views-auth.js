/* =====================================================================
   views-auth.js · 登录（入口/一键/验证码/密码/忘记/重置/第三方授权）+ 身份选择
   设计稿：闪留学1-1-1 ~ 1-2-2、闪留学身份选择（默认/选择）
   说明：本文件在 views-core.js 之后加载，覆盖 SLX.views.login/identity；
   交互函数挂 SLX.*，不改动 app.js / views-core.js / index.html。
   状态键：state.loggedIn / agreed / loginPhone / loginAccount / loginPwd /
          role / identityType / identityCategory。
   ===================================================================== */
(function () {
  const SLX = window.SLX;
  const { icon, toast, toastOk, toastErr, go, state, save, delay, modal, closeModal } = SLX;

  SLX.tmp = SLX.tmp || {};
  SLX.auth = SLX.auth || SLX.tmp.auth || { tab: 'code', agreed: false };
  const A = SLX.auth;
  // entry=1-1-1 入口；quick=1-1-2 一键登录弹层；code=1-1-3；pwd=1-1-4；forgot=1-2-1；reset=1-2-2
  if (!A.mode) A.mode = 'entry';
  if (A.agreed == null) A.agreed = !!state.agreed;
  if (!A.tab) A.tab = 'code';
  if (A.picked == null) A.picked = -1;
  if (!A.resetPhone) A.resetPhone = '';

  const img = (n) => SLX.img(n);
  const checkSvg = icon('check', 12);
  const arrowSvg =
    '<svg class="au-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12h15M13 6l6 6-6 6"/></svg>';

  const PHONE_RE = /^1\d{10}$/;
  const DEMO_CODE = '123456';

  /* ---------------- 通用：抖动 / 字段错误 ---------------- */
  function shakeEl(el) {
    if (!el) return;
    el.classList.remove('shake');
    void el.offsetWidth;
    el.classList.add('shake');
    setTimeout(() => el.classList.remove('shake'), 360);
  }
  function fieldOf(input) {
    return input && input.closest ? input.closest('.au-field') : null;
  }
  function setFieldError(input, msg) {
    const f = fieldOf(input);
    if (!f) return;
    f.classList.add('au-field-err');
    let tip = f.querySelector('.au-field-msg');
    if (!tip) {
      tip = document.createElement('div');
      tip.className = 'au-field-msg';
      f.parentNode.insertBefore(tip, f.nextSibling);
    }
    tip.textContent = msg;
  }
  function clearFieldError(input) {
    const f = fieldOf(input);
    if (!f) return;
    f.classList.remove('au-field-err');
    const tip = f.querySelector('.au-field-msg');
    if (tip) tip.textContent = '';
  }
  function shakeInput(id) {
    const el = document.getElementById(id);
    if (el) { shakeEl(fieldOf(el) || el); el.focus && el.focus(); }
  }

  /* ---------------- 协议勾选（不整页重绘，避免输入丢失） ---------------- */
  SLX.toggleAgree = function () {
    A.agreed = !A.agreed;
    state.agreed = A.agreed;
    save();
    const row = document.getElementById('agree-row');
    if (row) row.classList.toggle('on', A.agreed);
  };

  function agreeGate(msg) {
    if (A.agreed) return true;
    toastErr(msg || '请先阅读并勾选同意《用户协议》和《隐私政策》');
    const el = document.getElementById('agree-row');
    if (el) shakeEl(el);
    return false;
  }

  function loginSuccess() {
    state.loggedIn = true;
    state.agreed = true;
    save();
    go('identity');
  }

  /* ---------------- 协议正文浮层（完整成文，可滚动） ---------------- */
  const DOCS = {
    user: {
      title: '闪留学用户协议',
      updated: '更新日期：2026 年 12 月 24 日 · 生效日期：2026 年 12 月 24 日',
      body: `
        <h4>一、协议的确认与接受</h4>
        <p>欢迎使用闪留学（以下简称“本平台”）提供的留学信息查询、院校匹配、录取率测试、选校方案、课程咨询与预约等服务。您在注册、登录或使用本平台服务前，应当认真阅读并充分理解本协议全部内容，特别是以加粗、下划线等形式提示的免除或限制责任条款。您勾选同意、点击确认或实际使用服务，即视为已阅读并接受本协议的全部约定。</p>
        <h4>二、账号注册与使用</h4>
        <p>1. 您应使用真实、合法、有效的手机号码注册账号，并妥善保管账号、密码及验证码。因您主动泄露、保管不善或遭受他人攻击导致的损失，由您自行承担。</p>
        <p>2. 您不得将账号出借、出租、转让或售卖；账号下的一切操作均视为您本人行为。如发现账号被盗用或存在安全风险，应立即通知本平台。</p>
        <p>3. 未满 14 周岁的用户不开放注册；14 至 18 周岁的未成年人使用本平台服务，应取得监护人同意，并在监护人指导下使用。</p>
        <h4>三、服务内容</h4>
        <p>本平台为您提供院校与专业信息、排名与案例展示、录取率测算、学分转化评估、讲座报名、名师咨询预约、选校清单管理等演示功能。当前版本为产品演示环境，部分数据、测算结果与报名、支付、预约流程均为模拟实现，不构成任何录取承诺、教育服务合同或付费交易凭证。</p>
        <p>录取率、排名、学费、截止日期等信息可能随院校官方更新而变化，具体请以院校官网及官方渠道公布的信息为准。</p>
        <h4>四、用户行为规范</h4>
        <p>您承诺不利用本平台从事违法违规活动，不得发布、传播违法违规、骚扰、欺诈、侵权或违背公序良俗的内容；不得对平台进行逆向工程、恶意攻击、批量抓取数据或干扰系统正常运行。</p>
        <h4>五、知识产权</h4>
        <p>本平台的页面设计、图标、文案、程序代码、商标及相关素材，其知识产权归本平台或相应权利人所有。未经书面许可，任何人不得复制、转载、镜像、商用或用于其他商业用途。</p>
        <h4>六、个人信息保护</h4>
        <p>本平台按照《隐私政策》收集、使用、存储和保护您的个人信息。您在使用部分功能时授权的手机号、昵称、成绩、目标院校等信息，仅用于提供对应服务与演示数据统计。</p>
        <h4>七、服务变更、中断与终止</h4>
        <p>本平台有权根据业务发展需要变更、暂停或终止部分或全部服务，并通过页面公告等方式通知您。如您违反本协议，本平台有权限制或终止向您提供服务，并保留追究责任的权利。</p>
        <h4>八、免责声明</h4>
        <p>因不可抗力、网络故障、系统维护、第三方服务中断等原因导致的服务中断或数据丢失，本平台在法律允许范围内不承担责任。本平台提供的测算结果与建议仅供参考，不替代专业的留学规划、法律、税务或移民意见。</p>
        <h4>九、协议修改与法律适用</h4>
        <p>本协议可能不定期更新，更新后将在本页面公示。若您在协议更新后继续使用服务，视为接受更新后的协议。本协议的订立、执行与解释适用中华人民共和国法律。如发生争议，双方应友好协商解决；协商不成的，可向本平台运营者所在地有管辖权的人民法院提起诉讼。</p>`
    },
    privacy: {
      title: '闪留学隐私政策',
      updated: '更新日期：2026 年 12 月 24 日 · 生效日期：2026 年 12 月 24 日',
      body: `
        <h4>一、我们收集的信息</h4>
        <p>为完成注册登录、身份选择、录取率测试、选校清单、预约咨询等功能，我们可能收集：手机号码、验证码、账号密码（演示环境仅保存在本机浏览器）、昵称与头像、学历与成绩、语言成绩、目标院校与专业、搜索记录、收藏与选校记录、预约与报名信息、设备标识与日志信息。</p>
        <h4>二、信息的使用</h4>
        <p>我们使用上述信息完成身份核验、账号安全、个性化推荐、录取概率测算、讲座报名与咨询预约、客户服务及演示数据统计。录取率测算依赖您主动填写的成绩与偏好，结果仅用于演示，不代表真实录取结论。</p>
        <h4>三、信息的存储与保护</h4>
        <p>演示版本的数据保存在您本地浏览器的 localStorage 中，不会上传至真实服务器；清除浏览器数据或点击“重置演示数据”后将被删除。我们采取访问控制、加密传输等合理措施保护信息安全，但互联网传输不存在绝对安全。</p>
        <h4>四、信息的共享、转让与公开披露</h4>
        <p>除获得您的单独同意、法律法规要求或为完成短信、认证、支付等必要第三方服务外，我们不会向第三方出售、出租或共享您的个人信息。一键登录、微信、Apple 等第三方授权仅用于完成对应登录流程，授权范围以第三方页面展示为准。</p>
        <h4>五、您的权利</h4>
        <p>您可以查询、更正、删除自己的个人信息，也可以撤回授权同意、注销账号。演示环境中，您可在“我的”页面使用“重置演示数据”一键清除本机全部数据。</p>
        <h4>六、未成年人保护</h4>
        <p>我们高度重视未成年人个人信息保护。未满 14 周岁的用户不开放注册；14 至 18 周岁用户应在监护人同意与指导下使用，监护人可要求删除相关信息。</p>
        <h4>七、Cookie 与同类技术</h4>
        <p>我们可能使用本地存储、Cookie 等技术记录您的登录状态、偏好设置与页面访问情况，以保障功能正常运行并改善体验。</p>
        <h4>八、政策更新与联系我们</h4>
        <p>本政策可能适时更新，重大变更将以页面显著方式提示。如您对本政策或个人信息保护有任何疑问、意见或投诉，可通过平台客服渠道与我们联系，我们将在合理期限内回复处理。</p>`
    },
    carrier: {
      title: '中国电信认证服务条款（演示）',
      updated: '更新日期：2026 年 12 月 24 日',
      body: `
        <h4>一、服务说明</h4>
        <p>本机号码一键登录由中国电信等运营商提供号码认证能力。您授权闪留学在登录时获取您当前设备的本机号码（脱敏展示），用于完成身份核验与账号登录。</p>
        <h4>二、授权与撤回</h4>
        <p>您在点击“本机号码一键登录”并确认授权后，运营商将向闪留学返回认证结果。您可以随时停止使用该方式，改用验证码或账号密码登录；撤回授权不影响此前已完成的登录状态。</p>
        <h4>三、信息安全</h4>
        <p>认证过程采用加密传输，闪留学不会获取您的短信内容、通话记录或其他运营商敏感信息。如发现号码被他人冒用，请及时联系运营商与平台客服处理。</p>
        <p>本页面为产品演示环境，认证服务为模拟实现，不会真实调用运营商接口。</p>`
    }
  };

  SLX.auOpenDoc = function (type) {
    const doc = DOCS[type] || DOCS.user;
    const wrap = modal(`
      <div class="au-doc" role="dialog" aria-modal="true">
        <div class="au-doc-h">
          <b>${doc.title}</b>
          <button type="button" class="au-doc-x" aria-label="关闭" data-au-close>${icon('close', 20)}</button>
        </div>
        <div class="au-doc-b">
          <div class="au-doc-updated">${doc.updated}</div>
          ${doc.body}
        </div>
        <div class="au-doc-f">
          <button type="button" class="btn btn-primary btn-block" data-au-close>我已阅读并同意</button>
        </div>
      </div>`);
    wrap.querySelectorAll('[data-au-close]').forEach((b) => { b.onclick = closeModal; });
  };

  /* ---------------- 登录成功 ---------------- */
  SLX.doLogin = function () {
    const phoneEl = document.getElementById('au-phone');
    const codeEl = document.getElementById('au-code');
    const accountEl = document.getElementById('au-account');
    const pwdEl = document.getElementById('au-pwd');

    if (A.tab === 'pwd' || A.mode === 'pwd') {
      const account = (accountEl && accountEl.value || '').trim();
      const pwd = (pwdEl && pwdEl.value || '');
      if (!account) { toastErr('请输入账号'); shakeInput('au-account'); return; }
      if (!pwd) { toastErr('请输入密码'); shakeInput('au-pwd'); return; }
      const validPwd = state.loginPwd || 'slx2026';
      if (account !== 'linxiaoman' && account !== (state.loginAccount || 'linxiaoman')) {
        toastErr('账号或密码不正确，请重试');
        shakeInput('au-account'); shakeInput('au-pwd');
        return;
      }
      if (pwd !== validPwd) {
        toastErr('账号或密码不正确，请重试');
        shakeInput('au-pwd');
        return;
      }
      if (!agreeGate()) return;
      const btn = document.querySelector('.au-pwd-submit');
      if (btn) { btn.classList.add('is-loading'); btn.disabled = true; }
      delay(520).then(() => {
        state.loginAccount = account;
        save();
        loginSuccess();
      });
      return;
    }

    // 验证码登录
    const phone = (phoneEl && phoneEl.value || '').trim();
    const code = (codeEl && codeEl.value || '').trim();
    if (!PHONE_RE.test(phone)) {
      toastErr('请输入正确的 11 位手机号');
      shakeInput('au-phone');
      return;
    }
    if (!code) { toastErr('请输入验证码'); shakeInput('au-code'); return; }
    if (code !== DEMO_CODE) {
      toastErr('验证码错误，请输入演示验证码 123456');
      shakeInput('au-code');
      if (codeEl) { codeEl.value = ''; }
      return;
    }
    if (!agreeGate()) return;
    const btn = document.querySelector('.au-submit');
    if (btn) { btn.classList.add('is-loading'); btn.disabled = true; }
    delay(560).then(() => {
      state.loginPhone = phone;
      save();
      loginSuccess();
    });
  };

  /* 一键/第三方授权：先弹授权确认浮层 */
  const THIRD_META = {
    quick: {
      title: '本机号码一键登录',
      sub: '中国电信提供认证服务',
      account: '189****6130',
      desc: '闪留学将通过运营商认证获取您的本机号码，用于创建或登录账号。',
      brand: 'phone'
    },
    wechat: {
      title: '微信授权登录',
      sub: '微信登录',
      account: '微信用户 · 小满',
      desc: '将获取您的微信昵称、头像，用于闪留学账号展示与登录。',
      brand: 'wechat'
    },
    apple: {
      title: '通过 Apple 登录',
      sub: 'Apple ID 登录',
      account: 'Apple ID · 189****6130',
      desc: '使用 Apple ID 快速、安全地登录闪留学，我们不会获取您的 Apple 密码。',
      brand: 'apple'
    }
  };

  SLX.auThirdLogin = function (type) {
    if (!agreeGate('请先阅读并勾选同意《用户协议》和《隐私政策》')) return;
    const m = THIRD_META[type] || THIRD_META.quick;
    const brandSvg = type === 'wechat'
      ? '<svg viewBox="0 0 24 24" width="30" height="30" fill="#fff"><path d="M9.4 4C5.3 4 2 6.8 2 10.2c0 1.9 1 3.6 2.6 4.8l-.6 2 2.3-1.2c.8.2 1.5.4 2.3.4h.5a5.6 5.6 0 0 1-.2-1.5c0-3.2 3-5.7 6.7-5.7h.5C15.6 6.1 12.8 4 9.4 4zm-2.4 3.2a.9.9 0 1 1 0 1.8.9.9 0 0 1 0-1.8zm4.8 0a.9.9 0 1 1 0 1.8.9.9 0 0 1 0-1.8z"/><path d="M22 14.7c0-2.8-2.8-5.1-6.2-5.1s-6.2 2.3-6.2 5.1 2.8 5.1 6.2 5.1c.7 0 1.4-.1 2-.3l1.9 1-.5-1.7c1.6-.9 2.8-2.4 2.8-4.1zm-8.2-1a.8.8 0 1 1 0-1.6.8.8 0 0 1 0 1.6zm4 0a.8.8 0 1 1 0-1.6.8.8 0 0 1 0 1.6z"/></svg>'
      : type === 'apple'
        ? '<svg viewBox="0 0 24 24" width="28" height="28" fill="#fff"><path d="M16.4 12.9c0-2.2 1.8-3.3 1.9-3.3-1-1.5-2.6-1.7-3.2-1.7-1.4-.1-2.6.8-3.3.8-.7 0-1.7-.8-2.8-.7-1.4 0-2.8.8-3.5 2.1-1.5 2.6-.4 6.5 1.1 8.6.7 1 1.5 2.2 2.6 2.2 1 0 1.4-.6 2.7-.6 1.2 0 1.6.6 2.7.6 1.1 0 1.8-1 2.5-2 .8-1.2 1.1-2.3 1.1-2.4-.1 0-2.1-.8-2.1-3.6zM14.3 6.6c.6-.7 1-1.7.9-2.6-.8 0-1.9.5-2.5 1.2-.5.6-1 1.6-.9 2.6 1 .1 1.9-.5 2.5-1.2z"/></svg>'
        : icon('phone', 28);
    const wrap = modal(`
      <div class="au-auth-confirm">
        <div class="au-ac-logo ${type}">${brandSvg}</div>
        <h3>${m.title}</h3>
        <p class="au-ac-sub">${m.sub}</p>
        <div class="au-ac-account">${m.account}</div>
        <p class="au-ac-desc">${m.desc}</p>
        <div class="au-ac-act">
          <button type="button" class="btn btn-ghost" data-cancel>取消</button>
          <button type="button" class="btn btn-primary" data-ok>确认授权</button>
        </div>
      </div>`);
    document.body.classList.add('au-modal-open');
    const restoreSheet = () => document.body.classList.remove('au-modal-open');
    wrap.addEventListener('click', (e) => { if (e.target === wrap) restoreSheet(); });
    wrap.querySelector('[data-cancel]').onclick = function () {
      closeModal();
      restoreSheet();
      SLX.auSetMode('entry');
    };
    wrap.querySelector('[data-ok]').onclick = function (e) {
      const btn = e.currentTarget;
      btn.classList.add('is-loading');
      btn.disabled = true;
      delay(650).then(() => {
        closeModal();
        restoreSheet();
        state.loginPhone = state.loginPhone || '189****6130';
        save();
        loginSuccess();
      });
    };
  };

  /* 兼容旧名：一键登录（无浮层时的兜底入口，实际走授权确认） */
  SLX.quickLogin = function () { SLX.auThirdLogin('quick'); };

  /* 模式切换（原 setAuthTab 兼容：code/pwd） */
  SLX.setAuthTab = function (t) {
    A.tab = t;
    A.mode = t === 'pwd' ? 'pwd' : 'code';
    SLX.render();
  };
  SLX.auSetMode = function (m) {
    A.mode = m;
    if (m === 'code' || m === 'pwd') A.tab = m;
    SLX.render();
    window.scrollTo(0, 0);
  };
  SLX.auBack = function () {
    if (A.mode === 'code' || A.mode === 'pwd') SLX.auSetMode('quick');
    else if (A.mode === 'forgot') SLX.auSetMode('pwd');
    else if (A.mode === 'reset') SLX.auSetMode('forgot');
    else SLX.auSetMode('entry');
  };

  /* 密码显示/隐藏 */
  SLX.auTogglePwd = function (btn) {
    const input = document.getElementById('au-pwd');
    if (!input) return;
    const show = input.type === 'password';
    input.type = show ? 'text' : 'password';
    if (btn) btn.innerHTML = show
      ? '<svg class="ic" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3 3l18 18"/><path d="M10.6 5.1A9.8 9.8 0 0 1 12 5c5 0 9 4.5 10 7-.4 1-.9 1.9-1.6 2.7M6.2 6.2C3.9 7.8 2.5 10 2 12c1 2.5 5 7 10 7 1.6 0 3.1-.4 4.4-1"/><path d="M9.9 9.9a3 3 0 0 0 4.2 4.2"/></svg>'
      : icon('eye', 20);
  };

  /* 发送验证码（真实 60s 倒计时 + 行内演示码提示） */
  SLX.auSendCode = function (btn) {
    if (!btn || btn.dataset.ticking === '1') return;
    const phoneEl = document.getElementById('au-phone') || document.getElementById('au-forgot-phone');
    const phone = (phoneEl && phoneEl.value || '').trim();
    if (!PHONE_RE.test(phone)) {
      toastErr('请先输入正确的 11 位手机号');
      shakeInput(phoneEl && phoneEl.id);
      return;
    }
    if (phoneEl) clearFieldError(phoneEl);
    let n = 60;
    btn.dataset.ticking = '1';
    btn.disabled = true;
    btn.textContent = n + 's 后重发';
    const hint = document.getElementById('au-code-hint');
    if (hint) { hint.classList.add('show'); hint.textContent = '演示验证码：' + DEMO_CODE; }
    toastOk('验证码已发送，演示验证码为 123456');
    clearInterval(SLX._auCodeTimer);
    SLX._auCodeTimer = setInterval(() => {
      n -= 1;
      if (n <= 0) {
        clearInterval(SLX._auCodeTimer);
        btn.dataset.ticking = '';
        btn.disabled = false;
        btn.textContent = '获取验证码';
      } else {
        btn.textContent = n + 's 后重发';
      }
    }, 1000);
  };

  /* 忘记密码 → 校验手机号+验证码 → 重置页 */
  SLX.auForgotNext = function () {
    const phone = (document.getElementById('au-forgot-phone') || {}).value || '';
    const code = (document.getElementById('au-forgot-code') || {}).value || '';
    if (!PHONE_RE.test(phone.trim())) { toastErr('请输入正确的手机号'); shakeInput('au-forgot-phone'); return; }
    if (!code.trim()) { toastErr('请输入验证码'); shakeInput('au-forgot-code'); return; }
    if (code.trim() !== DEMO_CODE) {
      toastErr('验证码错误，请输入演示验证码 123456');
      shakeInput('au-forgot-code');
      return;
    }
    A.resetPhone = phone.trim();
    SLX.auSetMode('reset');
  };

  SLX.auResetSubmit = function () {
    const p1 = (document.getElementById('au-new-pwd') || {}).value || '';
    const p2 = (document.getElementById('au-confirm-pwd') || {}).value || '';
    if (!A.resetPhone || !PHONE_RE.test(A.resetPhone)) {
      toastErr('手机号校验失效，请重新获取验证码');
      SLX.auSetMode('forgot');
      return;
    }
    if (p1.length < 6 || p1.length > 16) { toastErr('密码需为 6-16 位，支持数字与符号'); shakeInput('au-new-pwd'); return; }
    if (p1 !== p2) { toastErr('两次输入的密码不一致'); shakeInput('au-confirm-pwd'); return; }
    const btn = document.querySelector('.au-reset-submit');
    if (btn) { btn.classList.add('is-loading'); btn.disabled = true; }
    delay(560).then(() => {
      state.loginPwd = p1;
      state.loginPhone = A.resetPhone;
      save();
      toastOk('密码重置成功，请使用新密码登录');
      A.mode = 'pwd';
      A.tab = 'pwd';
      SLX.render();
      window.scrollTo(0, 0);
    });
  };

  /* ---------------- 协议片段 ---------------- */
  function agreeRow(extra) {
    return `
      <div id="agree-row" class="au-agree ${extra || ''} ${A.agreed ? 'on' : ''}" onclick="SLX.toggleAgree()">
        <span class="au-check">${checkSvg}</span>
        <span class="au-agree-txt">登录即同意
          <a onclick="event.stopPropagation();SLX.auOpenDoc('carrier')">《中国电信认证服务条款》</a>
          <a onclick="event.stopPropagation();SLX.auOpenDoc('user')">《用户协议》</a><br>
          和
          <a onclick="event.stopPropagation();SLX.auOpenDoc('privacy')">《隐私政策》</a>
          并同意本机号码登录
        </span>
      </div>`;
  }

  function backNav(title) {
    return `
      <div class="au-nav">
        <button class="au-back" type="button" aria-label="返回" onclick="SLX.auBack()">${icon('back', 24)}</button>
        ${title ? `<div class="au-nav-title">${title}</div>` : ''}
      </div>`;
  }

  /* ---------------- 1-1-1 入口 ---------------- */
  function entryView() {
    return `
      <div class="au-page au-entry">
        <h1 class="au-sr-only">闪留学 · AI智能选校方案，登录或注册</h1>
        <img class="au-entry-card" src="${img('auth-entry')}" alt="AI智能选校方案" onerror="this.onerror=null;this.src='assets/auth-entry.png'">
        <button class="au-btn au-entry-btn" type="button" onclick="SLX.auSetMode('quick')">登录/注册</button>
        <div class="au-entry-foot"></div>
      </div>`;
  }

  /* ---------------- 1-1-2 一键登录 ---------------- */
  function quickSheet() {
    return `
      <div class="au-mask" onclick="if(event.target===this)SLX.auSetMode('entry')">
        <div class="au-sheet">
          <button class="au-sheet-close" type="button" aria-label="关闭" onclick="SLX.auSetMode('entry')">${icon('close', 24)}</button>
          <img class="au-sheet-logo" src="${img('auth-logo')}" alt="闪留学">
          <div class="au-sheet-phone">189****6130</div>
          <div class="au-sheet-carrier">中国电信提供认证服务</div>
          <button class="au-btn" type="button" onclick="SLX.auThirdLogin('quick')">本机号码一键登录</button>
          <div class="au-sheet-other">
            <button type="button" onclick="SLX.auSetMode('code')">${icon('phone', 20)}<span>其他号码登录</span></button>
            <span class="au-sheet-sep"></span>
            <button type="button" onclick="SLX.auSetMode('pwd')">${icon('lock', 20)}<span>账号密码登录</span></button>
          </div>
          <div class="au-third-row">
            <button type="button" class="au-third" onclick="SLX.auThirdLogin('wechat')" aria-label="微信登录">
              <svg viewBox="0 0 24 24" width="26" height="26" fill="#07C160"><path d="M9.4 4C5.3 4 2 6.8 2 10.2c0 1.9 1 3.6 2.6 4.8l-.6 2 2.3-1.2c.8.2 1.5.4 2.3.4h.5a5.6 5.6 0 0 1-.2-1.5c0-3.2 3-5.7 6.7-5.7h.5C15.6 6.1 12.8 4 9.4 4zm-2.4 3.2a.9.9 0 1 1 0 1.8.9.9 0 0 1 0-1.8zm4.8 0a.9.9 0 1 1 0 1.8.9.9 0 0 1 0-1.8z"/><path d="M22 14.7c0-2.8-2.8-5.1-6.2-5.1s-6.2 2.3-6.2 5.1 2.8 5.1 6.2 5.1c.7 0 1.4-.1 2-.3l1.9 1-.5-1.7c1.6-.9 2.8-2.4 2.8-4.1zm-8.2-1a.8.8 0 1 1 0-1.6.8.8 0 0 1 0 1.6zm4 0a.8.8 0 1 1 0-1.6.8.8 0 0 1 0 1.6z"/></svg>
              <span>微信</span>
            </button>
            <button type="button" class="au-third" onclick="SLX.auThirdLogin('apple')" aria-label="Apple 登录">
              <svg viewBox="0 0 24 24" width="24" height="24" fill="#111"><path d="M16.4 12.9c0-2.2 1.8-3.3 1.9-3.3-1-1.5-2.6-1.7-3.2-1.7-1.4-.1-2.6.8-3.3.8-.7 0-1.7-.8-2.8-.7-1.4 0-2.8.8-3.5 2.1-1.5 2.6-.4 6.5 1.1 8.6.7 1 1.5 2.2 2.6 2.2 1 0 1.4-.6 2.7-.6 1.2 0 1.6.6 2.7.6 1.1 0 1.8-1 2.5-2 .8-1.2 1.1-2.3 1.1-2.4-.1 0-2.1-.8-2.1-3.6zM14.3 6.6c.6-.7 1-1.7.9-2.6-.8 0-1.9.5-2.5 1.2-.5.6-1 1.6-.9 2.6 1 .1 1.9-.5 2.5-1.2z"/></svg>
              <span>Apple</span>
            </button>
          </div>
          ${agreeRow('au-sheet-agree')}
        </div>
      </div>`;
  }

  /* ---------------- 1-1-3 手机号验证码 ---------------- */
  function codeView() {
    const phone = state.loginPhone || '13800001234';
    return `
      <div class="au-page">
        ${backNav()}
        <div class="au-auth-body">
          <div class="au-auth-head">
            <img class="au-logo" src="${img('auth-logo')}" alt="闪留学">
            <h1 class="au-title">手机号码登录</h1>
          </div>
          <div class="au-fields">
            <div class="au-field">
              <input id="au-phone" type="tel" inputmode="numeric" maxlength="11" placeholder="请输入手机号码" autocomplete="tel" value="${SLX.esc(phone)}">
            </div>
            <div class="au-field">
              <input id="au-code" type="text" inputmode="numeric" maxlength="6" placeholder="请输入验证码" autocomplete="one-time-code">
              <button class="au-code-btn" type="button" onclick="SLX.auSendCode(this)">获取验证码</button>
            </div>
            <div class="au-code-hint" id="au-code-hint"></div>
          </div>
          <p class="au-note">未注册的手机号验证后，将自动创建闪留学账号</p>
          <button class="au-btn au-submit" type="button" onclick="SLX.doLogin()">登 录</button>
        </div>
        ${agreeRow()}
      </div>`;
  }

  /* ---------------- 1-1-4 账号密码 ---------------- */
  function pwdView() {
    const account = state.loginAccount || 'linxiaoman';
    const pwd = state.loginPwd || 'slx2026';
    return `
      <div class="au-page">
        ${backNav()}
        <div class="au-auth-body">
          <div class="au-auth-head">
            <img class="au-logo" src="${img('auth-logo')}" alt="闪留学">
            <h1 class="au-title">账号密码登录</h1>
          </div>
          <div class="au-fields">
            <div class="au-field">
              <input id="au-account" type="text" placeholder="请输入账号" autocomplete="username" value="${SLX.esc(account)}">
            </div>
            <div class="au-field">
              <input id="au-pwd" type="password" placeholder="请输入密码" autocomplete="current-password" value="${SLX.esc(pwd)}">
              <button class="au-eye" type="button" aria-label="显示或隐藏密码" onclick="SLX.auTogglePwd(this)">${icon('eye', 20)}</button>
              <button class="au-forgot" type="button" onclick="SLX.auSetMode('forgot')">忘记密码?</button>
            </div>
          </div>
          <button class="au-btn au-submit au-pwd-submit" type="button" onclick="SLX.doLogin()">登 录</button>
        </div>
        ${agreeRow()}
      </div>`;
  }

  /* ---------------- 1-2-1 忘记密码 ---------------- */
  function forgotView() {
    const phone = A.resetPhone || state.loginPhone || '13800001234';
    return `
      <div class="au-page">
        <div class="au-nav">
          <button class="au-back" type="button" aria-label="返回" onclick="SLX.auBack()">${icon('back', 24)}</button>
          <div class="au-nav-title">找回密码</div>
        </div>
        <div class="au-reset-body">
          <div class="au-fields">
            <div class="au-field">
              <input id="au-forgot-phone" type="tel" inputmode="numeric" maxlength="11" placeholder="请输入您注册的手机号码" value="${SLX.esc(phone)}">
            </div>
            <div class="au-field">
              <input id="au-forgot-code" type="text" inputmode="numeric" maxlength="6" placeholder="请输入验证码">
              <button class="au-code-btn" type="button" onclick="SLX.auSendCode(this)">获取验证码</button>
            </div>
            <div class="au-code-hint" id="au-code-hint"></div>
          </div>
          <button class="au-btn au-forgot-next" type="button" onclick="SLX.auForgotNext()">下一步</button>
        </div>
      </div>`;
  }

  /* ---------------- 1-2-2 重置密码 ---------------- */
  function resetView() {
    return `
      <div class="au-page">
        <div class="au-nav">
          <button class="au-back" type="button" aria-label="返回" onclick="SLX.auBack()">${icon('back', 24)}</button>
          <div class="au-nav-title">重置密码</div>
        </div>
        <div class="au-reset-body">
          <div class="au-fields">
            <div class="au-field">
              <input id="au-new-pwd" type="password" placeholder="请输入您的新密码" autocomplete="new-password">
              <button class="au-eye" type="button" aria-label="显示或隐藏密码" onclick="SLX.auTogglePwd(this)">${icon('eye', 20)}</button>
            </div>
            <div class="au-field">
              <input id="au-confirm-pwd" type="password" placeholder="请再次输入您的新密码" autocomplete="new-password">
            </div>
          </div>
          <p class="au-hint">*请输入 6-16 位密码，支持数字与符号；重置成功后请使用新密码登录</p>
          <button class="au-btn au-reset-submit" type="button" onclick="SLX.auResetSubmit()">确认重置</button>
        </div>
      </div>`;
  }

  SLX.views['login'] = function () {
    switch (A.mode) {
      case 'quick':
        return entryView() + quickSheet();
      case 'code':
        return codeView();
      case 'pwd':
        return pwdView();
      case 'forgot':
        return forgotView();
      case 'reset':
        return resetView();
      case 'entry':
      default:
        return entryView();
    }
  };

  /* =====================================================================
     身份选择（保持 smoke 断言的 6 类顺序与函数签名）
     0 高中生 / 1 大学生 / 2 留学生 / 3 在职人员 / 4 其他 → student
     5 教育从业者（顾问/招生官/国际学校教师子标签）→ teacher
     ===================================================================== */
  const IDENTITIES = [
    {
      key: 'highschool', name: '高中生', asset: 'auth-id-1', role: 'student',
      desc: '备战高考与海外本科申请，规划选校、语言与背景提升。',
      tags: ['高考/国际课程', '本科申请', '夏校与科研']
    },
    {
      key: 'college', name: '大学生', asset: 'auth-id-2', role: 'student',
      desc: '本科在读，规划转学、硕士申请、科研实习与职业发展。',
      tags: ['转学/转学申请', '硕士申请', '背景提升']
    },
    {
      key: 'abroad', name: '留学生', asset: 'auth-id-3', role: 'student',
      desc: '已在海外就读，寻求转学、硕博申请、实习就业与本地资源。',
      tags: ['海外转学', '硕博申请', '实习求职']
    },
    {
      key: 'employed', name: '在职人员', asset: 'auth-id-4', role: 'student',
      desc: '在职深造、MBA/硕士/短训项目，兼顾工作与申请节奏。',
      tags: ['在职硕士', 'MBA/EMBA', '短期课程']
    },
    {
      key: 'other', name: '其他', asset: 'auth-id-5', role: 'student',
      desc: '学生家长、留学爱好者或其他有留学规划需求的用户。',
      tags: ['学生家长', '留学咨询', '其他需求']
    },
    {
      key: 'educator', name: '教育从业者', asset: 'auth-id-6', role: 'teacher',
      desc: '面向教育咨询师/顾问、院校招生官、国际学校与机构教师，管理学生、跟进申请与授课协作。',
      tags: ['教育咨询师/顾问', '院校招生官', '国际学校/机构教师']
    }
  ];

  SLX.auPickIdentity = function (i) {
    if (i == null || i < 0 || i >= IDENTITIES.length) return;
    // 已选中的卡片再次点击：直接进入
    if (A.picked === i) { SLX.auEnterIdentity(); return; }
    A.picked = i;
    SLX.render();
  };

  SLX.auEnterIdentity = function () {
    if (A.picked < 0) { toastErr('请先选择您的身份'); return; }
    const item = IDENTITIES[A.picked];
    state.identityCategory = item.name;
    state.identityType = item.key;
    state.role = item.role;
    save();
    SLX.chooseRole(item.role);
  };

  SLX.auIdentityBack = function () {
    A.mode = 'entry';
    A.tab = 'code';
    go('login');
  };

  SLX.views['identity'] = function () {
    const cards = IDENTITIES.map((it, i) => `
      <button type="button" class="au-id-card ${A.picked === i ? 'on' : ''}"
        data-i="${i}" aria-pressed="${A.picked === i}"
        onclick="SLX.auPickIdentity(${i})">
        <img src="${img(it.asset)}" alt="${SLX.esc(it.name)}" onerror="this.onerror=null;this.src='assets/${it.asset}.png'">
        <span>${SLX.esc(it.name)}</span>
      </button>`).join('');
    const picked = A.picked >= 0 ? IDENTITIES[A.picked] : null;
    const enabled = !!picked;
    return `
      <div class="au-page au-identity">
        <button class="au-id-back" type="button" aria-label="返回登录" onclick="SLX.auIdentityBack()">${icon('back', 22)}</button>
        <div class="au-id-head">
          <img class="au-id-title" src="${img('auth-id-title')}" alt="请选择您的身份" onerror="this.onerror=null;this.src='assets/auth-id-title.png'">
          <div class="au-id-sub">开启您的闪留学之旅</div>
        </div>
        <div class="au-id-grid">${cards}</div>
        <div class="au-id-detail ${picked ? 'show' : ''}">
          ${picked ? `
            <div class="au-id-desc">${SLX.esc(picked.desc)}</div>
            <div class="au-id-tags">${picked.tags.map((t) => `<i>${SLX.esc(t)}</i>`).join('')}</div>`
            : `<div class="au-id-desc au-id-hint">选择您的身份后，可查看对应的服务与代表标签；再次点击已选卡片可直接进入。</div>`}
        </div>
        <button type="button"
          class="au-btn au-id-cta ${enabled ? '' : 'is-disabled'}"
          ${enabled ? '' : 'disabled'}
          onclick="SLX.auEnterIdentity()">
          ${enabled ? `以${SLX.esc(picked.name)}身份进入` : '请先选择身份'} ${arrowSvg}
        </button>
      </div>`;
  };
})();
