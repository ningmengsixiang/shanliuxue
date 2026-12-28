import os, sys, json, time, traceback
sys.path.insert(0, '/tmp')
import admin_login as A
import pymysql
A.BASE = 'http://127.0.0.1:8086'
st, r = A.admin_login()
assert st == 200 and r.get('code') == 200, ('login failed', st, r)
TOKEN = r['data']['access_token']
H = {'Authorization': 'Bearer ' + TOKEN, 'clientid': 'e5cd7e4891bf95d1d19206ce24a7b32e'}
PASS = 0; FAIL = []
orig_bal = None
orig_agreements = []
orig_rate_rules = []
def call(method, path, body=None, expect=200):
    s, res = A.req(method, path, body=body, headers=H)
    if isinstance(res, str):
        return {'code': -1, 'msg': res[:200], '_http': s}
    return res
def chk(name, method, path, body=None, expect=200):
    global PASS
    res = call(method, path, body)
    ok = isinstance(res, dict) and res.get('code') == expect
    if ok: PASS += 1
    else: FAIL.append((name, method, path, res.get('code'), res.get('msg'), res.get('_http')))
    return res
def data(res):
    return (res or {}).get('data') if isinstance(res, dict) else None

db = pymysql.connect(host='127.0.0.1', user='ruoyi', password='RuoYi@2026', database='shanliuxue_admin', charset='utf8mb4', autocommit=True)
cur = db.cursor()
TEN = '000000'
created = {'univ': [], 'source': [], 'league': [], 'major': [], 'board': [], 'case': [], 'enroll': [], 'inst': [], 'credit': [], 'other_test': [], 'rule': [], 'goods': [], 'tpl': [], 'msg_tpl': [], 'push': [], 'account': [], 'agreement': [], 'role': [], 'home_versions': [], 'search_words': [], 'switches': [], 'export_ids': []}
def scalar(sql, args=()):
    cur.execute(sql, args); row = cur.fetchone(); return row[0] if row else None

try:
    cur.execute("select id,status from slx_agreement where tenant_id=%s", (TEN,)); orig_agreements = list(cur.fetchall())
    cur.execute("select id,status from slx_rate_rule_version where tenant_id=%s", (TEN,)); orig_rate_rules = list(cur.fetchall())
    # ---------------- Catalog
    u = data(chk('university create', 'POST', '/shlx/universities', {'cnName': 'EVD019测试大学', 'enName': 'EVD019 Test University', 'countryCode': 'US', 'city': 'Boston'}))
    uid = u['id']; created['univ'].append(uid)
    chk('university get', 'GET', f'/shlx/universities/{uid}')
    chk('university update', 'PUT', f'/shlx/universities/{uid}', {'province': 'MA', 'sortWeight': 5})
    chk('university rankings', 'PUT', f'/shlx/universities/{uid}/rankings', {'items': [{'source': 'QS', 'sourceId': '1', 'scope': 'global', 'regionName': 'Global', 'rankNo': 88, 'year': 2026}]})
    chk('university admission save', 'PUT', f'/shlx/universities/{uid}/admissions/bachelor', {'introRich': '<p>本科录取</p>', 'admissionRateMin': 10, 'admissionRateMax': 20})
    chk('university admission get', 'GET', f'/shlx/universities/{uid}/admissions/bachelor')
    chk('university admissions list', 'GET', f'/shlx/universities/{uid}/admissions')
    chk('university admissions batch save', 'PUT', f'/shlx/universities/{uid}/admissions', {'items': [{'stage': 'master', 'introRich': '硕士'}]})
    f = data(chk('faculty create', 'POST', f'/shlx/universities/{uid}/faculties', {'name': 'EVD019商学院', 'enName': 'Business School'}))
    fid = f['id']
    chk('faculty list', 'GET', f'/shlx/universities/{uid}/faculties')
    chk('faculty update', 'PUT', f'/shlx/universities/{uid}/faculties/{fid}', {'introRich': 'updated'})
    chk('university publish', 'POST', f'/shlx/universities/{uid}/publish')
    chk('university offline', 'POST', f'/shlx/universities/{uid}/offline')
    chk('university import', 'POST', '/shlx/universities/import', {'items': [{'cnName': 'EVD019导入大学A'}, {'enName': 'missing cn'}]})
    chk('university export', 'POST', '/shlx/universities/export', {})
    chk('university list', 'GET', '/shlx/universities?keyword=EVD019')
    chk('faculty delete', 'DELETE', f'/shlx/universities/{uid}/faculties/{fid}')

    cs = data(chk('content-source create', 'POST', '/shlx/content-sources', {'name': 'EVD019来源', 'scope': 'official', 'ownerName': '运营'}))
    cid = cs['id']; created['source'].append(cid)
    chk('content-source get', 'GET', f'/shlx/content-sources/{cid}')
    chk('content-source update', 'PUT', f'/shlx/content-sources/{cid}', {'enabled': True})
    chk('content-source list', 'GET', '/shlx/content-sources?keyword=EVD019')

    lg = data(chk('league create', 'POST', '/shlx/leagues', {'name': 'EVD019联盟', 'enName': 'EVD019 League', 'universityIds': [uid]}))
    lid = lg['id']; created['league'].append(lid)
    chk('league get', 'GET', f'/shlx/leagues/{lid}')
    chk('league update', 'PUT', f'/shlx/leagues/{lid}', {'introRich': '联盟介绍'})
    chk('league list', 'GET', '/shlx/leagues?keyword=EVD019')

    mj = data(chk('major create', 'POST', '/shlx/majors', {'cnName': 'EVD019数据科学', 'enName': 'Data Science EVD019'}))
    mid = mj['id']; created['major'].append(mid)
    chk('major get', 'GET', f'/shlx/majors/{mid}')
    chk('major update', 'PUT', f'/shlx/majors/{mid}', {'disciplineCode': '07'})
    chk('major careers save', 'PUT', f'/shlx/majors/{mid}/careers', {'careers': [{'jobName': '数据分析师', 'avgSalaryUsd': 80000}]})
    chk('major publish', 'POST', f'/shlx/majors/{mid}/publish')
    chk('major offline', 'POST', f'/shlx/majors/{mid}/offline')
    chk('major list', 'GET', '/shlx/majors?keyword=EVD019')

    bd = data(chk('board create', 'POST', '/shlx/ranking-boards', {'name': 'EVD019榜单', 'publisher': 'QS', 'year': 2026}))
    bid = bd['id']; created['board'].append(bid)
    chk('board get', 'GET', f'/shlx/ranking-boards/{bid}')
    chk('board update', 'PUT', f'/shlx/ranking-boards/{bid}', {'scope': 'global'})
    chk('board items import', 'POST', f'/shlx/ranking-boards/{bid}/items/import', {'items': [{'universityId': uid, 'universityName': 'EVD019测试大学', 'rankNo': 1}]})
    chk('board items list', 'GET', f'/shlx/ranking-boards/{bid}/items')
    chk('board publish', 'POST', f'/shlx/ranking-boards/{bid}/publish')
    chk('board list', 'GET', '/shlx/ranking-boards?keyword=EVD019')

    ca = data(chk('case create', 'POST', '/shlx/cases', {'title': 'EVD019案例', 'storyRich': '案例故事', 'tagCodes': ['us']}))
    caid = ca['id']; created['case'].append(caid)
    chk('case get', 'GET', f'/shlx/cases/{caid}')
    chk('case update', 'PUT', f'/shlx/cases/{caid}', {'analysisRich': '分析'})
    chk('case review', 'POST', f'/shlx/cases/{caid}/review', {'action': 'approve'})
    chk('case list', 'GET', '/shlx/cases?keyword=EVD019')

    ep = data(chk('enroll create', 'POST', '/shlx/enrollment-projects', {'name': 'EVD019招生项目', 'universityId': uid, 'introRich': '项目介绍'}))
    epid = ep['id']; created['enroll'].append(epid)
    chk('enroll get', 'GET', f'/shlx/enrollment-projects/{epid}')
    chk('enroll update', 'PUT', f'/shlx/enrollment-projects/{epid}', {'tuitionText': '$50,000'})
    chk('enroll publish', 'POST', f'/shlx/enrollment-projects/{epid}/publish')
    chk('enroll offline', 'POST', f'/shlx/enrollment-projects/{epid}/offline')
    chk('enroll list', 'GET', '/shlx/enrollment-projects?keyword=EVD019')

    ist = data(chk('institution create', 'POST', '/shlx/institutions', {'name': 'EVD019机构', 'contactName': '张老师'}))
    istid = ist['id']; created['inst'].append(istid)
    chk('institution get', 'GET', f'/shlx/institutions/{istid}')
    chk('institution update', 'PUT', f'/shlx/institutions/{istid}', {'contactName': '李老师'})
    chk('institution list', 'GET', '/shlx/institutions?keyword=EVD019')

    cp = data(chk('credit project create', 'POST', '/shlx/credit-projects', {'name': 'EVD019学分项目', 'universityId': uid, 'serviceFeeCny': 1999}))
    cpid = cp['id']; created['credit'].append(cpid)
    chk('credit project get', 'GET', f'/shlx/credit-projects/{cpid}')
    chk('credit project update', 'PUT', f'/shlx/credit-projects/{cpid}', {'nature': 'official'})
    chk('credit project publish', 'POST', f'/shlx/credit-projects/{cpid}/publish')
    chk('credit project offline', 'POST', f'/shlx/credit-projects/{cpid}/offline')
    chk('credit project list', 'GET', '/shlx/credit-projects?keyword=EVD019')
    chk('credit intro update', 'PUT', '/shlx/credit-intro-pages/evd019', {'title': 'EVD019说明', 'contentRich': '<p>说明</p>'})
    chk('credit intro get', 'GET', '/shlx/credit-intro-pages/evd019')

    orig_hot = data(chk('rate-hot get', 'GET', '/shlx/rate-hot-universities'))
    chk('rate-hot update', 'PUT', '/shlx/rate-hot-universities', {'items': [{'universityId': uid, 'sort': 1}]})
    chk('rate-hot restore', 'PUT', '/shlx/rate-hot-universities', {'items': [{'universityId': it.get('universityId'), 'sort': it.get('sort', 1), 'status': it.get('status', 'published')} for it in (orig_hot or {}).get('items', [])]})
    chk('city config update', 'PUT', '/shlx/ugc/city-config', {'cityFirstSort': True, 'cities': [{'code': '310000', 'name': '上海'}]})

    # ---------------- Exam / AI
    rv = data(chk('rate rule create', 'POST', '/shlx/rate-rules/versions', {'config': {'baseScore': 65, 'weights': {'academic': 0.6}}, 'note': 'EVD019规则'}))
    rvid = rv['id']; created['rule'].append(rvid)
    chk('rate rule get', 'GET', f'/shlx/rate-rules/versions/{rvid}')
    chk('rate rule update', 'PUT', f'/shlx/rate-rules/versions/{rvid}', {'note': 'EVD019规则更新'})
    chk('rate rule simulate', 'POST', f'/shlx/rate-rules/versions/{rvid}/simulate', {'academicScore': 85})
    chk('rate rule regression', 'POST', f'/shlx/rate-rules/versions/{rvid}/regression', {'records': [{'academicScore': 80, 'languageScore': 7}]})
    chk('rate rule publish', 'POST', f'/shlx/rate-rules/versions/{rvid}/publish')
    chk('rate rule rollback', 'POST', f'/shlx/rate-rules/versions/{rvid}/rollback')
    chk('rate rule list', 'GET', '/shlx/rate-rules/versions')
    chk('rate base get', 'GET', '/shlx/rate-rules/base-config')
    chk('rate base update', 'PUT', '/shlx/rate-rules/base-config', {'baseScore': 60, 'weights': {'academic': 0.6, 'language': 0.4}})
    cur.execute("insert into slx_rate_test_record (id,tenant_id,user_id,university_id,project_stage,academic_type,academic_score,language_type,language_score,rule_version_id,report_json,create_time,update_time) values (%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,now(),now())", (880019, TEN, '9000000000000000301', uid, 'bachelor', 'gaokao', 82, 'ielts', 7, rvid, '{}'))
    chk('rate test list', 'GET', '/shlx/rate-tests/records')
    chk('rate test get', 'GET', '/shlx/rate-tests/records/880019')

    ot = data(chk('other test create', 'POST', '/shlx/other-tests', {'code': 'EVD019', 'name': 'EVD019职业测试'}))
    otid = ot['id']; created['other_test'].append(otid)
    chk('other test get', 'GET', f'/shlx/other-tests/{otid}')
    chk('other test update', 'PUT', f'/shlx/other-tests/{otid}', {'description': '测试说明'})
    chk('other test questions put', 'PUT', f'/shlx/other-tests/{otid}/questions', {'questions': [{'seq': 1, 'title': '你喜欢做什么？', 'options': [{'key': 'A', 'text': '研究'}, {'key': 'B', 'text': '沟通'}]}]})
    chk('other test questions get', 'GET', f'/shlx/other-tests/{otid}/questions')
    chk('other test bands put', 'PUT', f'/shlx/other-tests/{otid}/bands', {'bands': [{'minScore': 0, 'maxScore': 100, 'resultTitle': '研究型', 'resultTextRich': '结果'}]})
    chk('other test bands get', 'GET', f'/shlx/other-tests/{otid}/bands')
    chk('other test publish', 'POST', f'/shlx/other-tests/{otid}/publish')
    chk('other test list', 'GET', '/shlx/other-tests?keyword=EVD019')

    chk('ai config get', 'GET', '/shlx/ai/config')
    chk('ai config update', 'PUT', '/shlx/ai/config', {'enabled': False, 'dailyQuota': 50, 'model': 'test-model'})
    chk('ai usage daily', 'GET', '/shlx/ai/usage/daily')
    cur.execute("insert into slx_ai_session (id,tenant_id,user_id,title,message_count,total_chars,sensitive_hit_count,create_time,update_time) values (%s,%s,%s,%s,%s,%s,%s,now(),now())", (880019, TEN, '9000000000000000301', 'EVD019会话', 1, 5, 0))
    cur.execute("insert into slx_ai_message (id,tenant_id,session_id,role,content_masked,char_count,sensitive_hit,create_time,update_time) values (%s,%s,%s,%s,%s,%s,%s,now(),now())", (880019, TEN, 880019, 'user', '你好', 2, 0))
    chk('ai sessions list', 'GET', '/shlx/ai/sessions')
    chk('ai session get', 'GET', '/shlx/ai/sessions/880019')
    chk('translation config get', 'GET', '/shlx/translation/config')
    chk('translation config update', 'PUT', '/shlx/translation/config', {'enabled': False, 'provider': 'none', 'dailyQuota': 20})

    # ---------------- Business
    cur.execute("insert into slx_appointment (id,tenant_id,student_id,teacher_id,identity_type,status,source,reassign_count,submitted_at,create_time,update_time) values (%s,%s,%s,%s,%s,%s,%s,%s,now(),now(),now())", (880019, TEN, '9000000000000000301', '9000000000000000301', 'high_school', 'accepted', 'evd019', 0))
    chk('appointment list', 'GET', '/shlx/appointments')
    chk('appointment get', 'GET', '/shlx/appointments/880019')
    chk('appointment reassign', 'POST', '/shlx/appointments/880019/reassign', {'teacherId': '9000000000000000301', 'reason': '测试改派'})
    chk('appointment remind', 'POST', '/shlx/appointments/880019/remind', {})
    chk('appointment close', 'POST', '/shlx/appointments/880019/close', {'reason': '测试关闭'})

    cur.execute("insert into slx_lead (id,tenant_id,name,phone_mask,status,source,create_time,update_time) values (%s,%s,%s,%s,%s,%s,now(),now())", (880019, TEN, 'EVD019线索', '138****0019', 'new', 'evd019'))
    chk('lead list', 'GET', '/shlx/leads')
    chk('lead get', 'GET', '/shlx/leads/880019')
    chk('lead assign', 'POST', '/shlx/leads/880019/assign', {'assigneeId': '9000000000000000301'})
    chk('lead follow', 'POST', '/shlx/leads/880019/follow', {'content': '已电话沟通', 'nextFollowAt': '2026-12-30T10:00:00'})
    chk('lead status', 'POST', '/shlx/leads/880019/status', {'status': 'contacted'})

    gd = data(chk('goods create', 'POST', '/shlx/goods', {'name': 'EVD019商品', 'pointsPrice': 100, 'cashPrice': 9.9, 'stock': 10, 'virtualGoods': True}))
    gdid = gd['id']; created['goods'].append(gdid)
    chk('goods get', 'GET', f'/shlx/goods/{gdid}')
    chk('goods update', 'PUT', f'/shlx/goods/{gdid}', {'stock': 20})
    chk('goods sort', 'POST', f'/shlx/goods/{gdid}/sort', {'sortWeight': 99})
    chk('goods publish', 'POST', f'/shlx/goods/{gdid}/publish')
    chk('goods offline', 'POST', f'/shlx/goods/{gdid}/offline')
    chk('goods list', 'GET', '/shlx/goods')
    chk('goods delete', 'DELETE', f'/shlx/goods/{gdid}')
    created['goods'].remove(gdid)

    cur.execute("insert into slx_order (id,tenant_id,order_no,user_id,goods_amount,payable_amount,paid_amount,pay_channel,status,paid_at,create_time,update_time) values (%s,%s,%s,%s,100,100,100,'wechat','paid',now(),now(),now())", (880019, TEN, 'EVD019ORDER', '9000000000000000301'))
    chk('order list', 'GET', '/shlx/orders')
    chk('order get', 'GET', '/shlx/orders/880019')
    chk('order reconciliation', 'GET', '/shlx/orders/reconciliation')
    chk('order remark', 'POST', '/shlx/orders/880019/remark', {'remark': '测试备注'})
    chk('order ship', 'POST', '/shlx/orders/880019/ship', {'deliveryType': 'virtual', 'deliveryPayload': {'code': 'EVD019'}})
    chk('order close', 'POST', '/shlx/orders/880019/close', {'reason': '测试关闭'})

    af = data(chk('after-sale create', 'POST', '/shlx/after-sales', {'orderId': '880019', 'type': 'refund', 'description': 'EVD019售后'}))
    afid = af['id']
    chk('after-sale get', 'GET', f'/shlx/after-sales/{afid}')
    chk('after-sale update', 'PUT', f'/shlx/after-sales/{afid}', {'status': 'closed', 'result': '已处理'})
    chk('after-sale list', 'GET', '/shlx/after-sales')

    tp = data(chk('coupon template create', 'POST', '/shlx/coupon-templates', {'name': 'EVD019券', 'faceValue': 10, 'threshold': 50, 'validType': 'fixed', 'startAt': '2026-12-01T00:00:00', 'endAt': '2027-01-01T00:00:00', 'totalQty': 5}))
    tpid = tp['id']; created['tpl'].append(tpid)
    chk('coupon template get', 'GET', f'/shlx/coupon-templates/{tpid}')
    chk('coupon template update', 'PUT', f'/shlx/coupon-templates/{tpid}', {'threshold': 60})
    chk('coupon template publish', 'POST', f'/shlx/coupon-templates/{tpid}/publish', {})
    gr = chk('coupon grant', 'POST', '/shlx/coupons/grant', {'templateId': tpid, 'recipients': [{'userId': '9000000000000000301'}], 'quantity': 1})
    cinst = (data(gr) or {}).get('results', [{}])[0].get('couponInstanceIds', [None])[0] if isinstance(data(gr), dict) else None
    if cinst: chk('coupon revoke', 'POST', f'/shlx/coupons/{cinst}/revoke', {'reason': '测试回收'})
    chk('coupon template stop', 'POST', f'/shlx/coupon-templates/{tpid}/stop', {})
    chk('coupon template list', 'GET', '/shlx/coupon-templates')

    chk('points rules get', 'GET', '/shlx/points/rules')
    chk('points rules update', 'PUT', '/shlx/points/rules', {'items': [{'ruleType': 'sign_in', 'ruleKey': 'day1', 'name': '第1天签到', 'rewardPoints': 1, 'dailyLimit': 1}]})
    chk('points ledger list', 'GET', '/shlx/points/ledger')
    orig_bal = scalar("select points_balance from slx_app_user where tenant_id=%s and id=%s", (TEN, '9000000000000000301'))
    adj = data(chk('points adjust small', 'POST', '/shlx/points/adjustments', {'userId': '9000000000000000301', 'amount': 100, 'reason': 'EVD019小额调整'}))
    adj2 = data(chk('points adjust large', 'POST', '/shlx/points/adjustments', {'userId': '9000000000000000301', 'amount': 1000, 'reason': 'EVD019大额调整'}))
    chk('points adjust list', 'GET', '/shlx/points/adjustments')
    if adj2:
        cur.execute("update slx_points_adjustment set applicant_id=999999 where id=%s", (adj2['id'],))
        chk('points adjust decision', 'POST', f"/shlx/points/adjustments/{adj2['id']}/decision", {'action': 'approve'})

    acc = data(chk('account create', 'POST', '/shlx/remittance-accounts', {'payeeName': '闪留学 Ltd', 'bankName': 'Test Bank', 'bankAccount': '6222000011112222', 'isDefault': True}))
    acid = acc['id']; created['account'].append(acid)
    chk('account get', 'GET', f'/shlx/remittance-accounts/{acid}')
    chk('account update', 'PUT', f'/shlx/remittance-accounts/{acid}', {'remarkRequired': True})
    chk('account app-config', 'GET', '/shlx/remittance-accounts/app-config')
    chk('account list', 'GET', '/shlx/remittance-accounts')
    cur.execute("insert into slx_remittance_record (id,tenant_id,user_id,amount,currency,status,recheck_required,review_round,submitted_at,create_time,update_time) values (%s,%s,%s,500,'CNY','pending',1,0,now(),now(),now())", (880019, TEN, '9000000000000000301'))
    chk('remittance list', 'GET', '/shlx/remittances')
    chk('remittance get', 'GET', '/shlx/remittances/880019')
    chk('remittance review', 'POST', '/shlx/remittances/880019/review', {'action': 'approve', 'remark': '初审通过'})
    chk('remittance recheck', 'POST', '/shlx/remittances/880019/recheck', {'action': 'approve', 'remark': '复核通过'})
    chk('remittance statistics', 'GET', '/shlx/remittances/statistics')

    # ---------------- Platform
    mt = data(chk('message template create', 'POST', '/shlx/message-templates', {'code': 'EVD019_TPL', 'category': 'system', 'titleTpl': 'EVD019通知', 'contentTpl': '你好 {name}'}))
    mtid = mt['id']; created['msg_tpl'].append(mtid)
    chk('message template get', 'GET', f'/shlx/message-templates/{mtid}')
    chk('message template update', 'PUT', f'/shlx/message-templates/{mtid}', {'contentTpl': '你好 {name}，EVD019'})
    chk('message template publish', 'POST', f'/shlx/message-templates/{mtid}/publish')
    chk('message template list', 'GET', '/shlx/message-templates')

    pt = data(chk('push create', 'POST', '/shlx/push-tasks', {'title': 'EVD019推送', 'content': '推送内容', 'targetType': 'all'}))
    ptid = pt['id']; created['push'].append(ptid)
    chk('push get', 'GET', f'/shlx/push-tasks/{ptid}')
    chk('push send', 'POST', f'/shlx/push-tasks/{ptid}/send')
    pt2 = data(chk('push create 2', 'POST', '/shlx/push-tasks', {'title': 'EVD019推送2', 'content': '取消用', 'targetType': 'all'}))
    ptid2 = pt2['id']; created['push'].append(ptid2)
    chk('push cancel', 'POST', f'/shlx/push-tasks/{ptid2}/cancel')
    chk('push list', 'GET', '/shlx/push-tasks')
    chk('message record list', 'GET', '/shlx/message-records')

    orig_cs = data(chk('cs get', 'GET', '/shlx/customer-service/config'))
    chk('cs save', 'PUT', '/shlx/customer-service/config', {'channel': 'wecom', 'status': 'disabled', 'workHours': '09:00-18:00'})
    ag = data(chk('agreement create', 'POST', '/shlx/agreements', {'type': 'user_agreement', 'version': 'evd019', 'contentRich': '<p>EVD019协议</p>', 'effectiveAt': '2026-12-29T00:00:00'}))
    agid = ag['id']; created['agreement'].append(agid)
    chk('agreement list', 'GET', '/shlx/agreements')
    chk('agreement publish', 'POST', f'/shlx/agreements/{agid}/publish', {})

    chk('home get', 'GET', '/shlx/app-config/home/high_school')
    hv = data(chk('home update', 'PUT', '/shlx/app-config/home/high_school', {'config': {'banner': {'title': 'EVD019'}, 'sections': []}, 'changeSummary': 'EVD019草稿'}))
    hvid = hv['id'] if hv else None
    if hvid: created['home_versions'].append(hvid)
    chk('home versions', 'GET', '/shlx/app-config/home/high_school/versions')
    chk('home publish', 'POST', '/shlx/app-config/home/high_school/publish', {'versionId': hvid, 'publishMode': 'IMMEDIATE', 'previewConfirmed': True})
    if hvid:
        chk('home rollback', 'POST', '/shlx/app-config/home/high_school/rollback', {'versionId': hvid, 'previewConfirmed': True, 'changeSummary': 'EVD019回滚'})

    chk('search get', 'GET', '/shlx/app-config/search')
    chk('search update', 'PUT', '/shlx/app-config/search', {'hotSearchWords': [{'scene': 'global', 'keyword': 'EVD019热词', 'sort': 1}], 'hotSpots': [], 'rateHotUniversities': []})
    chk('switches get', 'GET', '/shlx/app-config/switches')
    chk('switches update', 'PUT', '/shlx/app-config/switches', {'items': [{'switchKey': 'evd019_switch', 'name': 'EVD019开关', 'enabled': True, 'identityScope': 'all'}]})
    chk('invite get', 'GET', '/shlx/app-config/invite')
    chk('invite update', 'PUT', '/shlx/app-config/invite', {'enabled': False, 'rules': []})
    chk('about get', 'GET', '/shlx/app-config/about')
    chk('about update', 'PUT', '/shlx/app-config/about', {'appName': '闪留学', 'version': '2.0.0'})

    for p in ['overview', 'users', 'content', 'appointments', 'trade', 'community', 'remittance', 'teachers']:
        r = chk('analytics ' + p, 'GET', f'/shlx/analytics/{p}')
    chk('metric definitions', 'GET', '/shlx/analytics/metric-definitions')
    ae = data(chk('analytics export', 'POST', '/shlx/analytics/exports', {'module': 'users', 'query': {'dateFrom': '2026-12-01'}, 'fields': ['id', 'nickname']}))
    if ae: created['export_ids'].append(ae['id'])

    chk('roles list', 'GET', '/shlx/sys/roles')
    ro = data(chk('role create', 'POST', '/shlx/sys/roles', {'roleName': 'EVD019角色', 'roleKey': 'evd019_role', 'roleSort': 99}))
    rid = ro['roleId'] if ro else None
    if rid: created['role'].append(rid)
    chk('role get', 'GET', f'/shlx/sys/roles/{rid}')
    chk('role update', 'PUT', f'/shlx/sys/roles/{rid}', {'remark': 'EVD019'})
    chk('role permissions update', 'PUT', f'/shlx/sys/roles/{rid}/permissions', {'permissionIds': [1, 100]})
    chk('permissions list', 'GET', '/shlx/sys/permissions?keyword=dashboard')
    chk('login logs', 'GET', '/shlx/sys/login-logs')
    chk('sensitive logs', 'GET', '/shlx/sys/sensitive-access-logs')
    chk('export tasks list', 'GET', '/shlx/sys/export-tasks')
    et = data(chk('export task create', 'POST', '/shlx/sys/export-tasks', {'module': 'users', 'fields': ['id']}))
    etid = et['id']
    cur.execute("update slx_export_task set applicant_id=999999 where id=%s", (etid,))
    chk('export task approve', 'POST', f'/shlx/sys/export-tasks/{etid}/approve', {})
    chk('export task download', 'GET', f'/shlx/sys/export-tasks/{etid}/download')
    et2 = data(chk('export task create 2', 'POST', '/shlx/sys/export-tasks', {'module': 'content', 'fields': ['id']}))
    chk('export task reject', 'POST', f"/shlx/sys/export-tasks/{et2['id']}/reject", {'remark': 'EVD019拒绝'})
    cur.execute("insert into slx_approval (id,tenant_id,biz_type,biz_id,title,status,create_time,update_time) values (%s,%s,'evd019','880019','EVD019审批', 'pending',now(),now())", (880019, TEN))
    chk('approvals list', 'GET', '/shlx/sys/approvals')
    chk('approval decision', 'POST', '/shlx/sys/approvals/880019/decision', {'action': 'approve', 'remark': '同意'})

except Exception as e:
    FAIL.append(('EXCEPTION', str(e), traceback.format_exc(), '', '', ''))
finally:
    def safe(sql, args=None):
        try:
            if args is None: cur.execute(sql)
            else: cur.execute(sql, args)
        except Exception as ce:
            print('cleanup warn', sql[:60], ce)
    safe("delete from slx_university_ranking where university_id in (select id from slx_university where cn_name like 'EVD019%' or en_name like 'EVD019%')")
    safe("delete from slx_university_admission_profile where university_id in (select id from slx_university where cn_name like 'EVD019%')")
    safe("delete from slx_faculty where university_id in (select id from slx_university where cn_name like 'EVD019%')")
    safe("delete from slx_content_version where biz_type='university' and biz_id in (select id from slx_university where cn_name like 'EVD019%')")
    safe("delete from slx_university where cn_name like 'EVD019%' or en_name like 'EVD019%'")
    safe("delete from slx_major_career where job_name='数据分析师' or major_id in (select id from slx_major where cn_name like 'EVD019%')")
    safe("delete from slx_major where cn_name like 'EVD019%'")
    safe("delete from slx_league_university where league_id in (select id from slx_league where name like 'EVD019%')")
    safe("delete from slx_league where name like 'EVD019%'")
    safe("delete from slx_content_source where name like 'EVD019%'")
    safe("delete from slx_ranking_board_item where board_id in (select id from slx_ranking_board where name like 'EVD019%')")
    safe("delete from slx_ranking_board where name like 'EVD019%'")
    safe("delete from slx_global_case where title like 'EVD019%'")
    safe("delete from slx_enrollment_project where name like 'EVD019%'")
    safe("delete from slx_institution where name like 'EVD019%'")
    safe("delete from slx_credit_project where name like 'EVD019%'")
    safe("delete from slx_other_test_question where test_id in (select id from slx_other_test where code='EVD019')")
    safe("delete from slx_other_test_result_band where test_id in (select id from slx_other_test where code='EVD019')")
    safe("delete from slx_other_test where code='EVD019'")
    safe("delete from slx_rate_rule_version where note like 'EVD019%'")
    safe("delete from slx_coupon_instance where template_id in (select id from slx_coupon_template where name='EVD019券')")
    safe("delete from slx_coupon_template where name='EVD019券'")
    safe("delete from slx_message_template where code='EVD019_TPL'")
    safe("delete from slx_push_task where title like 'EVD019%'")
    safe("delete from slx_remittance_account where payee_name='闪留学 Ltd'")
    safe("delete from slx_agreement where version='evd019'")
    for aid, ast in orig_agreements: safe("update slx_agreement set status=%s where id=%s", (ast, aid))
    for rid, rst in orig_rate_rules: safe("update slx_rate_rule_version set status=%s where id=%s", (rst, rid))
    safe("delete from slx_content_version where biz_type='university' and snapshot_json like '%EVD019%'")
    safe("delete from slx_app_config_version where config_type='home' and identity_scope='high_school' and change_summary like 'EVD019%'")
    safe("delete from slx_feature_switch where switch_key='evd019_switch'")
    safe("delete from slx_hot_search where keyword='EVD019热词'")
    safe("delete from slx_credit_intro_page where code='evd019'")
    safe("delete from slx_export_task where applicant_id='999999' or module in ('users','content') and create_time > now() - interval 10 minute")
    safe("delete from sys_role_menu where role_id in (select role_id from sys_role where role_key='evd019_role')")
    safe("delete from sys_role where role_key='evd019_role'")
    safe("delete from slx_approval where id=880019 or title like 'EVD019%'")
    safe("delete from slx_points_adjustment where reason like 'EVD019%'")
    safe("delete from slx_points_ledger where biz_type='points_adjustment'")
    if orig_bal is not None: safe("update slx_app_user set points_balance=%s where tenant_id=%s and id=%s", (orig_bal, TEN, '9000000000000000301'))
    safe("delete from slx_points_rule where name='第1天签到'")
    safe("delete from slx_rate_test_record where id=880019")
    safe("delete from slx_ai_message where id=880019")
    safe("delete from slx_ai_session where id=880019")
    safe("delete from slx_appointment_log where appointment_id=880019")
    safe("delete from slx_appointment where id=880019")
    safe("delete from slx_lead_follow where lead_id=880019")
    safe("delete from slx_lead where id=880019")
    safe("delete from slx_after_sale_ticket where description='EVD019售后'")
    safe("delete from slx_order_delivery where order_id=880019")
    safe("delete from slx_order_status_log where order_id=880019")
    safe("delete from slx_order where id=880019")
    safe("delete from slx_remittance_review_log where record_id=880019")
    safe("delete from slx_remittance_record where id=880019")
    db.close()

print(f'\nRESULT PASS={PASS} FAIL={len(FAIL)}')
for f in FAIL:
    print('FAIL:', f)
sys.exit(1 if FAIL else 0)
