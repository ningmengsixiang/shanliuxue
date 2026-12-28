import sys, json, urllib.request, urllib.error, random, string, base64, subprocess
sys.path.insert(0, '/tmp')
import admin_login as A
A.BASE = 'http://127.0.0.1:8086'
CID = 'e5cd7e4891bf95d1d19206ce24a7b32e'
results = []
def check(name, cond, detail=''):
    results.append((name, bool(cond), detail))
    print(('PASS' if cond else 'FAIL'), name, str(detail)[:180])

def raw_call(method, path, body=None, headers=None, raw_body=None, base=None):
    data = raw_body if raw_body is not None else (None if body is None else json.dumps(body, ensure_ascii=False).encode())
    r = urllib.request.Request((base or A.BASE) + path, data=data, method=method)
    r.add_header('Content-Type', 'application/json')
    for k, v in (headers or {}).items(): r.add_header(k, v)
    try:
        with urllib.request.urlopen(r, timeout=20) as x:
            return x.status, json.loads(x.read().decode())
    except urllib.error.HTTPError as e:
        t = e.read().decode('utf-8', 'replace')
        try: return e.code, json.loads(t)
        except Exception: return e.code, t

# ---- Auth code + encrypted login via /shlx/auth/login
st, code = raw_call('GET', '/shlx/auth/code')
check('AUTH-CODE 200 + uuid', st == 200 and code.get('code') == 200 and (code.get('data') or {}).get('uuid'), str(code)[:120])
d = code['data']
captcha = '0000'
if d.get('captchaEnabled'):
    captcha = A.redis_get('global:captcha_codes:' + str(d.get('uuid')))
aes_key = ''.join(random.choice(string.ascii_letters + string.digits) for _ in range(32))
payload = {'tenantId':'000000','username':'admin','password':'admin123','code':captcha,'uuid':d.get('uuid'),'clientId':CID,'grantType':'password'}
enc_key = A.rsa_encrypt(base64.b64encode(aes_key.encode()).decode())
body = A.aes_encrypt(json.dumps(payload, ensure_ascii=False), aes_key)
st, login = raw_call('POST', '/shlx/auth/login', raw_body=body.encode(), headers={'encrypt-key': enc_key, 'clientid': CID})
ld = login.get('data') or {}
tok = ld.get('access_token')
check('AUTH-LOGIN 加密登录', st == 200 and login.get('code') == 200 and tok and 'expire_in' in ld, str(login)[:100])
H = {'Authorization': 'Bearer ' + tok, 'clientid': CID}

def call(method, path, body=None, headers=None):
    h = dict(H); h.update(headers or {})
    return raw_call(method, path, body=body, headers=h)

# ---- me
st, r = call('GET', '/shlx/auth/me')
m = r.get('data') or {}
check('AUTH-ME', r.get('code') == 200 and m.get('username') == 'admin' and m.get('roles') and 'dashboard:view' in m.get('permissionCodes', []), str(r)[:120])

# ---- refresh
st, r = call('POST', '/shlx/auth/refresh', {'refreshToken': tok})
rd = r.get('data') or {}
check('AUTH-REFRESH', r.get('code') == 200 and rd.get('access_token'), str(r)[:120])
# old token invalid after rotation
st, oldr = raw_call('GET', '/shlx/auth/me', headers=H)
check('AUTH-REFRESH rotates old token', oldr.get('code') in (40101, 401), str(oldr)[:100])
tok2 = rd.get('access_token')
H['Authorization'] = 'Bearer ' + tok2

# ---- otp send/verify
st, r = call('POST', '/shlx/auth/otp/send', {'scene': 'user_detail_sensitive'})
check('OTP-SEND', r.get('code') == 200 and r['data'].get('sent') and r['data'].get('expiresInSeconds') == 300, str(r)[:140])
st, r = call('POST', '/shlx/auth/otp/verify', {'scene': 'user_detail_sensitive', 'code': '123456'})
check('OTP-VERIFY', r.get('code') == 200 and r['data'].get('sensitiveToken') and r['data'].get('expiresInSeconds') == 900, str(r)[:140])
st, r = call('POST', '/shlx/auth/otp/verify', {'scene': 'user_detail_sensitive', 'code': '123456'})
check('OTP-VERIFY single-use', r.get('code') != 200, str(r)[:120])

# ---- dashboard
st, r = call('GET', '/shlx/dashboard/todos')
check('DASHBOARD-TODOS', r.get('code') == 200 and isinstance(r['data'].get('items'), list), str(r)[:140])
st, r = call('GET', '/shlx/dashboard/overview')
od = r.get('data') or {}
check('DASHBOARD-OVERVIEW', r.get('code') == 200 and 'todayNewUsers' in od and 'pendingTodoTotal' in od, str(r)[:160])
st, r = call('GET', '/shlx/dashboard/funnel?dateFrom=2026-01-01T00:00:00%2B08:00&dateTo=2026-12-31T23:59:59%2B08:00')
stages = (r.get('data') or {}).get('stages') or []
check('DASHBOARD-FUNNEL 6 stages', r.get('code') == 200 and [x['key'] for x in stages] == ['rate_test_completed','report_viewed','teacher_profile_viewed','appointment_submitted','teacher_responded','completed'], str(stages)[:140])
st, r = call('GET', '/shlx/dashboard/funnel?dateFrom=2026-12-01T00:00:00%2B08:00&dateTo=2026-12-31T23:59:59%2B08:00&identity=undergraduate')
check('DASHBOARD-FUNNEL identity filter', r.get('code') == 200 and (r['data'].get('identity') == 'undergraduate'), str(r)[:100])

# ---- users list/detail/logs/cancellations/status
st, r = call('GET', '/shlx/users?page=1&pageSize=5')
rows = r.get('rows') or r.get('data') or []
check('USER-LIST pagination', r.get('code') == 200 and isinstance(rows, list) and len(rows) > 0 and 'total' in r, str(r)[:160])
uid = str(rows[0]['userId']) if rows else '18'
st, r = call('GET', '/shlx/users/' + uid)
dd = r.get('data') or {}
check('USER-GET 360', r.get('code') == 200 and all(k in dd for k in ['profile','identityHistory','studentCertifications','teacherCertifications','teacherProfile','appointments','orders','pointsLedger','remittances','collectionCount','schoolSelectionCount','followingCount','followerCount','recentLogin','recentOperationLogs','generatedAt']), str(r)[:140])
st, r = call('GET', '/shlx/users/' + uid)
check('USER-GET existing', r.get('code') == 200 and (r['data']['profile'].get('userId') == uid), str(r)[:100])
st, r = call('GET', '/shlx/users/' + uid + '/logs?logType=status_change')
check('USER-LOGS-LIST', r.get('code') == 200 and ('rows' in r or 'data' in r), str(r)[:140])
st, r = call('GET', '/shlx/users/cancellations')
check('USER-CANCELLATION-LIST', r.get('code') == 200, str(r)[:100])
st, r = call('POST', '/shlx/users/' + uid + '/status', {'action': 'mute', 'durationDays': 1, 'reason': 'EVD-017 验证禁言'})
sd = r.get('data') or {}
check('USER-STATUS mute', r.get('code') == 200 and sd.get('status') == 'muted' and sd.get('statusLogId') and sd.get('mutedUntil'), str(r)[:140])
st, r = call('GET', '/shlx/users/' + uid + '/logs?logType=status_change')
lrows = r.get('rows') or []
check('USER-LOGS has mute log', r.get('code') == 200 and any(x.get('action') == 'mute' for x in lrows), str(lrows)[:120])
st, r = call('POST', '/shlx/users/' + uid + '/status', {'action': 'unmute', 'reason': 'EVD-017 验证解除'})
check('USER-STATUS unmute', r.get('code') == 200 and r['data'].get('status') == 'normal', str(r)[:140])
st, r = call('POST', '/shlx/users/' + uid + '/status', {'action': 'mute', 'durationDays': 2, 'reason': 'x'})
check('USER-STATUS rejects invalid duration', r.get('code') != 200, str(r)[:120])
st, r = call('POST', '/shlx/users/' + uid + '/status', {'action': 'ban', 'reason': 'EVD-017 临时封禁', 'bannedUntil': '2027-01-05T00:00:00+08:00'})
check('USER-STATUS ban', r.get('code') == 200 and r['data'].get('status') == 'banned' and r['data'].get('bannedUntil'), str(r)[:140])
st, r = call('POST', '/shlx/users/' + uid + '/status', {'action': 'unban', 'reason': 'EVD-017 验证解封'})
check('USER-STATUS unban', r.get('code') == 200 and r['data'].get('status') == 'normal', str(r)[:140])

# ---- logout (separate login)
st, l2 = raw_call('POST', '/shlx/auth/login', raw_body=body.encode(), headers={'encrypt-key': enc_key, 'clientid': CID})
tok3 = (l2.get('data') or {}).get('access_token')
# reuse same captcha may fail; fallback direct admin_login
if not tok3:
    st, l2 = A.admin_login(); tok3 = l2['data']['access_token']
H3 = {'Authorization': 'Bearer ' + tok3, 'clientid': CID}
st, r = raw_call('POST', '/shlx/auth/logout', headers=H3)
check('AUTH-LOGOUT', r.get('code') == 200, str(r)[:100])
st, r = raw_call('GET', '/shlx/auth/me', headers=H3)
check('AUTH-LOGOUT invalidates token', r.get('code') in (40101, 401), str(r)[:100])

passed = sum(1 for _, ok, _ in results if ok)
print('\nRESULT %d/%d PASS' % (passed, len(results)))
sys.exit(0 if passed == len(results) else 1)
