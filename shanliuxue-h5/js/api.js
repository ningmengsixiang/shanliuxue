/* 闪留学 H5 · 真实后端 API 客户端（/app/**，API-002-app） */
(function () {
  const AUTH_KEY = 'slx_api_auth_v1';
  const DEFAULT_BASE = (function () {
    try {
      const q = new URLSearchParams(location.search);
      const fromQuery = q.get('api');
      if (fromQuery) return fromQuery.replace(/\/$/, '');
    } catch (e) {}
    return window.SLX_API_BASE || (location.hostname === '127.0.0.1' || location.hostname === 'localhost'
      ? 'http://127.0.0.1:8086' : window.SLX_API_BASE || '');
  })();
  const CLIENT_ID = 'e5cd7e4891bf95d1d19206ce24a7b32e';

  function auth() {
    try { return JSON.parse(localStorage.getItem(AUTH_KEY) || '{}'); } catch (e) { return {}; }
  }
  function saveAuth(a) {
    try { localStorage.setItem(AUTH_KEY, JSON.stringify(a || {})); } catch (e) {}
  }
  function token() { return auth().accessToken || ''; }
  function clearAuth() { try { localStorage.removeItem(AUTH_KEY); } catch (e) {} }

  async function request(method, path, body, opts) {
    opts = opts || {};
    const headers = { 'clientid': CLIENT_ID };
    if (body !== undefined && body !== null && !(body instanceof FormData)) headers['Content-Type'] = 'application/json';
    const t = opts.token !== undefined ? opts.token : token();
    if (t) headers['Authorization'] = 'Bearer ' + t;
    if (opts.headers) Object.assign(headers, opts.headers);
    let res;
    try {
      res = await fetch(DEFAULT_BASE + path, {
        method: method,
        headers: headers,
        body: body === undefined || body === null ? undefined : (body instanceof FormData ? body : JSON.stringify(body))
      });
    } catch (e) {
      return { code: 0, msg: '无法连接后端服务：' + (e && e.message || e), data: null };
    }
    let json = null;
    try { json = await res.json(); } catch (e) { json = { code: res.status, msg: '响应解析失败', data: null }; }
    if (json && json.code === 401 && !opts.noAuthRetry) {
      clearAuth();
    }
    return json;
  }
  const api = {
    base: DEFAULT_BASE,
    clientId: CLIENT_ID,
    auth: auth,
    saveAuth: saveAuth,
    token: token,
    clearAuth: clearAuth,
    get: function (path, opts) { return request('GET', path, null, opts || {}); },
    post: function (path, body, opts) { return request('POST', path, body || {}, opts || {}); },
    put: function (path, body, opts) { return request('PUT', path, body || {}, opts || {}); },
    patch: function (path, body, opts) { return request('PATCH', path, body || {}, opts || {}); },
    del: function (path, opts) { return request('DELETE', path, null, opts || {}); }
  };
  window.SLX_API = api;
})();
