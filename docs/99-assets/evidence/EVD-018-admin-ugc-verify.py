import sys, json, urllib.request, urllib.error, time
sys.path.insert(0,'/tmp'); sys.path.insert(0,'/tmp/pylib')
import admin_login as A
import pymysql
A.BASE='http://127.0.0.1:8086'
CID='e5cd7e4891bf95d1d19206ce24a7b32e'
def db():
    return pymysql.connect(host='127.0.0.1',user='ruoyi',password='RuoYi@2026',database='shanliuxue_admin',charset='utf8mb4',autocommit=True)
def dbq(sql,args=()):
    c=db(); cur=c.cursor(); cur.execute(sql,args); r=cur.fetchall(); c.close(); return r
def dbex(sql,args=()):
    c=db(); cur=c.cursor(); cur.execute(sql,args); n=cur.rowcount; c.close(); return n
results=[]
def check(name,cond,detail=''):
    results.append((name,bool(cond))); print(('PASS' if cond else 'FAIL'),name,str(detail)[:200])
def call(method,path,body=None,token=None,headers=None):
    r=urllib.request.Request(A.BASE+path, data=None if body is None else json.dumps(body,ensure_ascii=False).encode(), method=method)
    r.add_header('Content-Type','application/json'); r.add_header('clientid',CID)
    if token: r.add_header('Authorization','Bearer '+token)
    for k,v in (headers or {}).items(): r.add_header(k,v)
    try:
        with urllib.request.urlopen(r,timeout=30) as x:
            t=x.read().decode(); return json.loads(t)
    except urllib.error.HTTPError as e:
        t=e.read().decode('utf-8','replace')
        try: return json.loads(t)
        except Exception: return {'code':e.code,'msg':t[:200]}

st,resp=A.admin_login(); tok=resp['data']['access_token']
if not tok: print('LOGIN FAIL',resp); sys.exit(1)

# snapshot hot spots
orig_hot=dbq("select id,title,heat_value,topic_id,sort,status from slx_ugc_hot_spot where tenant_id='000000' order by sort,id")
uid='9000000000000000301'
now='2026-12-29 01:00:00'
pid=990001; cid=990002; did=990003; rid=990004; aid=990005
# temp post/comment/discussion
dbex("delete from slx_post where id in (9900000000000000901,990001)"); dbex("delete from slx_post where id=%s",(pid,)); dbex("delete from slx_comment where id=%s",(cid,)); dbex("delete from slx_discussion where id=%s",(did,))
dbex("insert into slx_post (id,tenant_id,author_id,title,content,status,review_status,like_count,comment_count,browse_count,is_featured,create_time,update_time) values (%s,'000000',%s,'EVD-018 测试帖','测试正文','published','suspected',0,0,0,0,now(),now())",(pid,uid))
dbex("insert into slx_comment (id,tenant_id,post_id,author_id,content,status,review_status,like_count,create_time,update_time) values (%s,'000000',%s,%s,'EVD-018 测试评论','published','suspected',0,now(),now())",(cid,pid,uid))
dbex("insert into slx_discussion (id,tenant_id,university_id,author_id,title,content,category_code,status,review_status,create_time,update_time) values (%s,'000000',9000000000000000101,%s,'EVD-018 测试讨论','测试内容','life','published','suspected',now(),now())",(did,uid))

# hot spots
r=call('GET','/shlx/ugc-hot-spots',token=tok); check('HOTSPOT-GET', r.get('code')==200 and len(r['data'].get('items',[]))>=3, r)
items=r['data']['items']+[{'title':'EVD-018 临时热点','heatValue':'1.2万','sort':99,'status':'published'}]
r=call('PUT','/shlx/ugc-hot-spots',{'items':items},token=tok); check('HOTSPOT-SAVE', r.get('code')==200 and any(x['title']=='EVD-018 临时热点' for x in r['data']['items']), r)
r=call('PUT','/shlx/ugc-hot-spots',{'items':[{'heatValue':'x'}]},token=tok); check('HOTSPOT-SAVE validates title', r.get('code')!=200, r)
# restore
restore=[{'id':str(x[0]),'title':x[1],'heatValue':x[2],'topicId':str(x[3]) if x[3] else None,'sort':x[4],'status':x[5]} for x in orig_hot]
r=call('PUT','/shlx/ugc-hot-spots',{'items':restore},token=tok); check('HOTSPOT-RESTORE', r.get('code')==200 and len(r['data']['items'])==len(orig_hot), r)

# posts
r=call('GET','/shlx/posts?page=1&pageSize=50',token=tok); check('POST-LIST', r.get('code')==200 and r.get('total',0)>=1, str(r)[:160])
r=call('GET','/shlx/posts?reviewStatus=suspected&keyword=EVD-018',token=tok); check('POST-LIST filter', r.get('code')==200 and any(x['postId']==str(pid) for x in r.get('rows',[])), str(r)[:160])
r=call('GET',f'/shlx/posts/{pid}',token=tok); check('POST-GET detail', r.get('code')==200 and r['data'].get('content')=='测试正文' and 'reviewLogs' in r['data'] and 'comments' in r['data'], str(r)[:180])
r=call('POST',f'/shlx/posts/{pid}/moderate',{'action':'take_down','reasonCode':'violence','remark':'EVD-018 下架'},token=tok); check('POST-MODERATE take_down', r.get('code')==200 and r['data'].get('reviewStatus')=='taken_down' and r['data'].get('status')=='offline' and r['data'].get('reviewLogId'), r)
r=call('POST',f'/shlx/posts/{pid}/moderate',{'action':'take_down','reasonCode':'x','expectedReviewStatus':'suspected'},token=tok); check('POST-MODERATE expected conflict 40901', r.get('code')==40901, r)
r=call('POST',f'/shlx/posts/{pid}/moderate',{'action':'restore'},token=tok); check('POST-MODERATE restore', r.get('code')==200 and r['data'].get('reviewStatus')=='restored' and r['data'].get('status')=='published', r)
r=call('POST',f'/shlx/posts/{pid}/feature',{'isFeatured':True},token=tok); check('POST-FEATURE true', r.get('code')==200 and r['data'].get('isFeatured') is True, r)
r=call('POST',f'/shlx/posts/{pid}/feature',{'isFeatured':False},token=tok); check('POST-FEATURE false', r.get('code')==200 and r['data'].get('isFeatured') is False, r)
r=call('POST','/shlx/posts/batch-moderate',{'postIds':[str(pid)],'action':'pass'},token=tok); check('POST-BATCH-MODERATE', r.get('code')==200 and r['data'].get('total')==1 and r['data'].get('succeeded')==1, r)
r=call('POST','/shlx/posts/batch-moderate',{'postIds':['1','1'],'action':'pass'},token=tok); check('POST-BATCH duplicate rejected', r.get('code')!=200, r)

# comments
r=call('GET',f'/shlx/comments?postId={pid}',token=tok); check('COMMENT-LIST', r.get('code')==200 and any(x['commentId']==str(cid) for x in r.get('rows',[])), str(r)[:160])
r=call('POST',f'/shlx/comments/{cid}/moderate',{'action':'take_down','reasonCode':'spam'},token=tok); check('COMMENT-MODERATE', r.get('code')==200 and r['data'].get('reviewStatus')=='taken_down' and r['data'].get('commentId')==str(cid), r)

# discussions
r=call('GET','/shlx/discussions?keyword=EVD-018',token=tok); check('DISCUSSION-LIST', r.get('code')==200 and any(x['discussionId']==str(did) for x in r.get('rows',[])), str(r)[:160])
r=call('POST',f'/shlx/discussions/{did}/moderate',{'action':'pass'},token=tok); check('DISCUSSION-MODERATE', r.get('code')==200 and r['data'].get('reviewStatus')=='passed', r)

# sensitive words
dbex("delete from slx_sensitive_word where word like %s",('EVD018%',))
r=call('GET','/shlx/sensitive-words',token=tok); check('SENSITIVE-LIST', r.get('code')==200 and 'rows' in r, str(r)[:120])
r=call('POST','/shlx/sensitive-words',{'word':'EVD018测试词','level':'block','category':'test'},token=tok); check('SENSITIVE-CREATE', r.get('code')==200 and r['data'].get('status')=='enabled', r); wid=(r.get('data') or {}).get('wordId')
r=call('POST','/shlx/sensitive-words',{'word':'EVD018测试词','level':'block','category':'test'},token=tok); check('SENSITIVE-CREATE duplicate 40903', r.get('code')==40903, r)
r=call('GET',f'/shlx/sensitive-words/{wid}',token=tok); check('SENSITIVE-GET', r.get('code')==200 and r['data'].get('word')=='EVD018测试词', r)
r=call('PUT',f'/shlx/sensitive-words/{wid}',{'level':'review','status':'disabled'},token=tok); check('SENSITIVE-UPDATE', r.get('code')==200 and r['data'].get('level')=='review' and r['data'].get('status')=='disabled', r)
r=call('POST','/shlx/sensitive-words/import',{'items':[{'word':'EVD018导入1','level':'review','category':'test'},{'word':'EVD018测试词','level':'replace','category':'test'},{'word':'','level':'block','category':'test'}],'duplicateStrategy':'skip'},token=tok); check('SENSITIVE-IMPORT skip', r.get('code')==200 and r['data'].get('total')==3 and r['data'].get('inserted')==1 and r['data'].get('skipped')==1 and r['data'].get('failed')==1, r)
r=call('POST','/shlx/sensitive-words/import',{'items':[{'word':'EVD018测试词','level':'replace','category':'test2'}],'duplicateStrategy':'overwrite'},token=tok); check('SENSITIVE-IMPORT overwrite', r.get('code')==200 and r['data'].get('updated')==1, r)
r=call('DELETE',f'/shlx/sensitive-words/{wid}',token=tok); check('SENSITIVE-DELETE', r.get('code')==200 and r['data'].get('deleted') is True, r)
r=call('GET',f'/shlx/sensitive-words/{wid}',token=tok); check('SENSITIVE-GET 404 after delete', r.get('code')==40401, r)

# reports
dbex("delete from slx_report where id=%s",(rid,))
dbex("insert into slx_report (id,tenant_id,reporter_id,target_type,target_id,reason_code,description,status,create_time,update_time) values (%s,'000000',%s,'post',%s,'violence','EVD-018 举报','pending',now(),now())",(rid,uid,pid))
r=call('GET','/shlx/reports?status=pending',token=tok); check('REPORT-LIST', r.get('code')==200 and any(x['reportId']==str(rid) for x in r.get('rows',[])), str(r)[:160])
r=call('GET',f'/shlx/reports/{rid}',token=tok); check('REPORT-GET', r.get('code')==200 and r['data'].get('targetSummary')=='EVD-018 测试帖' and 'evidenceFiles' in r['data'], r)
r=call('POST',f'/shlx/reports/{rid}/handle',{'decision':'valid','handleRemark':'EVD-018 成立','linkTakedown':True,'penaltyType':'warning'},token=tok); check('REPORT-HANDLE valid', r.get('code')==200 and r['data'].get('status')=='valid' and r['data'].get('linkedResult',{}).get('targetStatus')=='offline', r)
r=call('POST',f'/shlx/reports/{rid}/handle',{'decision':'invalid'},token=tok); check('REPORT-HANDLE twice 40901', r.get('code')==40901, r)

# appeals
dbex("delete from slx_appeal where id=%s",(aid,))
dbex("insert into slx_appeal (id,tenant_id,content_type,content_id,appellant_id,reason,status,create_time,update_time) values (%s,'000000','post',%s,%s,'EVD-018 申诉','pending',now(),now())",(aid,pid,uid))
r=call('GET','/shlx/appeals?status=pending',token=tok); check('APPEAL-LIST', r.get('code')==200 and any(x['appealId']==str(aid) for x in r.get('rows',[])), str(r)[:160])
r=call('POST',f'/shlx/appeals/{aid}/review',{'decision':'approve','reviewRemark':'EVD-018 恢复'},token=tok); check('APPEAL-REVIEW approve', r.get('code')==200 and r['data'].get('status')=='approved' and r['data'].get('contentStatus')=='restored', r)
r=call('POST',f'/shlx/appeals/{aid}/review',{'decision':'reject'},token=tok); check('APPEAL-REVIEW twice 40901', r.get('code')==40901, r)

# cleanup
for t,i in [('slx_post',pid),('slx_comment',cid),('slx_discussion',did),('slx_report',rid),('slx_appeal',aid)]:
    dbex(f"delete from {t} where id=%s",(i,))
for i in [pid,cid,did]:
    dbex("delete from slx_post_review_log where content_id=%s",(i,))
dbex("delete from slx_sensitive_word where word like %s",('EVD018%',))
left=dbq("select (select count(*) from slx_sensitive_word),(select count(*) from slx_report),(select count(*) from slx_appeal)")[0]
check('CLEANUP baseline', left==(0,0,0), left)
passed=sum(1 for _,ok in results if ok)
print('\nRESULT %d/%d PASS'%(passed,len(results)))
sys.exit(0 if passed==len(results) else 1)
