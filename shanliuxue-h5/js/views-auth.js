/* =====================================================================
   views-auth.js · 登录（入口/一键/验证码/密码/忘记/重置）+ 身份选择
   设计稿：闪留学1-1-1 ~ 1-2-2、闪留学身份选择（默认/选择）
   说明：本文件在 views-core.js 之后加载，覆盖 SLX.views.login/identity；
   交互函数挂 SLX.*，不改动 app.js / views-core.js / index.html。
   ===================================================================== */
(function () {
  const SLX = window.SLX;
  const { icon, toast, go, state, save } = SLX;

  SLX.tmp = SLX.tmp || {};
  SLX.auth = SLX.auth || SLX.tmp.auth || { tab: 'code', agreed: false };
  const A = SLX.auth;
  // entry=1-1-1 入口；quick=1-1-2 一键登录弹层；code=1-1-3；pwd=1-1-4；forgot=1-2-1；reset=1-2-2
  if (!A.mode) A.mode = 'entry';

  const img = (n) => SLX.img(n);
  const checkSvg = icon('check', 12);
  const arrowSvg =
    '<svg class="au-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12h15M13 6l6 6-6 6"/></svg>';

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
    toast(msg || '请先阅读并勾选同意《用户协议》和《隐私政策》');
    const el = document.getElementById('agree-row');
    if (el) {
      el.classList.remove('shake');
      void el.offsetWidth;
      el.classList.add('shake');
    }
    return false;
  }

  function loginSuccess() {
    state.loggedIn = true;
    state.agreed = true;
    save();
    go('identity');
  }

  /* 登录 / 一键登录：保留「未勾选→toast+抖动拦截，勾选→#/identity」 */
  SLX.doLogin = function () {
    if (!agreeGate('请先阅读并勾选同意《用户协议》和《隐私政策》')) return;
    loginSuccess();
  };
  SLX.quickLogin = function () {
    if (!agreeGate('请先勾选同意协议后再一键登录')) return;
    loginSuccess();
  };

  /* 模式切换（原 setAuthTab 兼容：code/pwd） */
  SLX.setAuthTab = function (t) {
    A.tab = t;
    A.mode = t === 'pwd' ? 'pwd' : 'code';
    SLX.render();
  };
  SLX.auSetMode = function (m) {
    A.mode = m;
    SLX.render();
    window.scrollTo(0, 0);
  };
  SLX.auBack = function () {
    if (A.mode === 'code' || A.mode === 'pwd') SLX.auSetMode('quick');
    else if (A.mode === 'reset') SLX.auSetMode('forgot');
    else SLX.auSetMode('entry');
  };

  /* 发送验证码（演示：60s 倒计时，仅操作当前按钮） */
  SLX.auSendCode = function (btn) {
    if (!btn || btn.dataset.ticking === '1') return;
    toast('验证码已发送（演示：123456）');
    let n = 60;
    btn.dataset.ticking = '1';
    btn.disabled = true;
    btn.textContent = n + 's 后重发';
    const timer = setInterval(() => {
      n -= 1;
      if (n <= 0) {
        clearInterval(timer);
        btn.dataset.ticking = '';
        btn.disabled = false;
        btn.textContent = '发送验证码';
      } else {
        btn.textContent = n + 's 后重发';
      }
    }, 1000);
  };

  /* 找回密码 → 重置 */
  SLX.auForgotNext = function () {
    const phone = (document.getElementById('au-forgot-phone') || {}).value || '';
    const code = (document.getElementById('au-forgot-code') || {}).value || '';
    if (!/^1\d{10}$/.test(phone.trim())) { toast('请输入正确的手机号'); return; }
    if (!code.trim()) { toast('请输入验证码'); return; }
    SLX.auSetMode('reset');
  };
  SLX.auResetSubmit = function () {
    const p1 = (document.getElementById('au-new-pwd') || {}).value || '';
    const p2 = (document.getElementById('au-confirm-pwd') || {}).value || '';
    if (p1.length < 6 || p1.length > 16) { toast('密码需为 6-16 位，支持数字与符号'); return; }
    if (p1 !== p2) { toast('两次输入的密码不一致'); return; }
    toast('密码已重置，正在登录…');
    loginSuccess();
  };

  /* ---------------- 协议片段 ---------------- */
  function agreeRow(extra) {
    return `
      <div id="agree-row" class="au-agree ${extra || ''} ${A.agreed ? 'on' : ''}" onclick="SLX.toggleAgree()">
        <span class="au-check">${checkSvg}</span>
        <span>登录即同意
          <a onclick="event.stopPropagation();SLX.toast('《中国电信认证服务条款》演示版')">《中国电信认证服务条款》</a>
          <a onclick="event.stopPropagation();SLX.toast('《用户协议》演示版')">《用户协议》</a><br>
          和
          <a onclick="event.stopPropagation();SLX.toast('《隐私政策》演示版')">《隐私政策》</a>
          并同意本机号码登录
        </span>
      </div>`;
  }

  function backNav() {
    return `
      <div class="au-nav">
        <button class="au-back" type="button" aria-label="返回" onclick="SLX.auBack()">${icon('back', 24)}</button>
      </div>`;
  }

  /* ---------------- 1-1-1 入口 ---------------- */
  function entryView() {
    return `
      <div class="au-page au-entry">
        <h1 class="au-sr-only">闪留学 · AI智能选校方案，登录或注册</h1>
        <img class="au-entry-card" src="${img('auth-entry')}" alt="AI智能选校方案">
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
          <button class="au-btn" type="button" onclick="SLX.quickLogin()">本机号码一键登录</button>
          <div class="au-sheet-other">
            <button type="button" onclick="SLX.auSetMode('code')">${icon('phone', 20)}<span>其他号码登录</span></button>
            <span class="au-sheet-sep"></span>
            <button type="button" onclick="SLX.auSetMode('pwd')">${icon('lock', 20)}<span>账号密码登录</span></button>
          </div>
          ${agreeRow('au-sheet-agree')}
        </div>
      </div>`;
  }

  /* ---------------- 1-1-3 手机号验证码 ---------------- */
  function codeView() {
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
              <input id="au-phone" type="tel" inputmode="numeric" maxlength="11" placeholder="请输入手机号码" autocomplete="tel">
            </div>
            <div class="au-field">
              <input id="au-code" type="text" inputmode="numeric" maxlength="6" placeholder="请输入验证码" autocomplete="one-time-code">
              <button class="au-code-btn" type="button" onclick="SLX.auSendCode(this)">发送验证码</button>
            </div>
          </div>
          <p class="au-note">未注册的手机号验证后，自动创建账号</p>
          <button class="au-btn au-submit" type="button" onclick="SLX.doLogin()">登 录</button>
        </div>
        ${agreeRow()}
      </div>`;
  }

  /* ---------------- 1-1-4 账号密码 ---------------- */
  function pwdView() {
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
              <input id="au-account" type="text" placeholder="请输入账号" autocomplete="username">
            </div>
            <div class="au-field">
              <input id="au-pwd" type="password" placeholder="请输入密码" autocomplete="current-password">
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
    return `
      <div class="au-page">
        <div class="au-nav">
          <button class="au-back" type="button" aria-label="返回" onclick="SLX.auBack()">${icon('back', 24)}</button>
          <div class="au-nav-title">找回密码</div>
        </div>
        <div class="au-reset-body">
          <div class="au-fields">
            <div class="au-field">
              <input id="au-forgot-phone" type="tel" inputmode="numeric" maxlength="11" placeholder="请输入您注册的手机号码">
            </div>
            <div class="au-field">
              <input id="au-forgot-code" type="text" inputmode="numeric" maxlength="6" placeholder="请输入验证码">
              <button class="au-code-btn" type="button" onclick="SLX.auSendCode(this)">发送验证码</button>
            </div>
          </div>
          <button class="au-btn" type="button" onclick="SLX.auForgotNext()">下一步</button>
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
            </div>
            <div class="au-field">
              <input id="au-confirm-pwd" type="password" placeholder="请再次输入您的新密码" autocomplete="new-password">
            </div>
          </div>
          <p class="au-hint">*请输入6-16位的密码，支持数字与符号</p>
          <button class="au-btn" type="button" onclick="SLX.auResetSubmit()">重置并登录</button>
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
     身份选择（默认 / 选择）
     设计稿 6 类：高中生/大学生/留学生/在职人员/其他 → 学生端；
     教育从业者 → 老师端（SLX.chooseRole）。
     ===================================================================== */
  const IDENTITIES = [
    { key: 'highschool', name: '高中生', asset: 'auth-id-1', role: 'student' },
    { key: 'college',    name: '大学生', asset: 'auth-id-2', role: 'student' },
    { key: 'abroad',     name: '留学生', asset: 'auth-id-3', role: 'student' },
    { key: 'employed',   name: '在职人员', asset: 'auth-id-4', role: 'student' },
    { key: 'other',      name: '其他', asset: 'auth-id-5', role: 'student' },
    { key: 'educator',   name: '教育从业者', asset: 'auth-id-6', role: 'teacher' }
  ];
  if (A.picked == null) A.picked = -1;

  SLX.auPickIdentity = function (i) {
    A.picked = i;
    SLX.render();
  };

  SLX.auEnterIdentity = function () {
    if (A.picked < 0) { toast('请先选择您的身份'); return; }
    const item = IDENTITIES[A.picked];
    state.identityCategory = item.name;
    save();
    // 保留既有全局入口：student → 学生首页，teacher → 老师首页
    SLX.chooseRole(item.role);
  };

  SLX.views['identity'] = function () {
    const cards = IDENTITIES.map((it, i) => `
      <button type="button" class="au-id-card ${A.picked === i ? 'on' : ''}"
        onclick="SLX.auPickIdentity(${i})" aria-pressed="${A.picked === i}">
        <img src="${img(it.asset)}" alt="${it.name}">
        <span>${it.name}</span>
      </button>`).join('');
    const enabled = A.picked >= 0;
    return `
      <div class="au-page au-identity">
        <div class="au-id-head">
          <img class="au-id-title" src="${img('auth-id-title')}" alt="请选择您的身份">
          <div class="au-id-sub">开启您的闪留学之旅</div>
        </div>
        <div class="au-id-grid">${cards}</div>
        <button type="button"
          class="au-btn au-id-cta ${enabled ? '' : 'is-disabled'}"
          ${enabled ? '' : 'disabled'}
          onclick="SLX.auEnterIdentity()">
          以此身份进入闪留学 ${arrowSvg}
        </button>
      </div>`;
  };
})();
