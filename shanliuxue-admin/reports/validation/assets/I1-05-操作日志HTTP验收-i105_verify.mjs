import {createPublicKey, publicEncrypt, randomBytes, createCipheriv, constants} from 'node:crypto';
import {execFileSync} from 'node:child_process';

const BASE='http://localhost:8085';
const CLIENT='e5cd7e4891bf95d1d19206ce24a7b32e';
const TENANT='000000';
const PUB='MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBAKoR8mX0rGKLqzcWmOzbfj64K8ZIgOdHnzkXSOVOZbFu/TJhZ7rFAN+eaGkl3C4buccQd/EjEsj9ir7ijT7h96MCAwEAAQ==';
const MYSQL='/opt/homebrew/opt/mysql@8.0/bin/mysql';
const sleep=(ms)=>new Promise(r=>setTimeout(r,ms));

function sql(q){
  return execFileSync(MYSQL,['-h127.0.0.1','-uruoyi','-N','-B','shanliuxue_admin','-e',q],
    {env:{...process.env, MYSQL_PWD:'RuoYi@2026'}}).toString().trim();
}
function redisGet(key){
  return execFileSync('redis-cli',['-n','2','--raw','GET',key],
    {env:{...process.env, REDISCLI_AUTH:'ruoyi123'}}).toString().trim();
}
async function login(username, password){
  await sleep(1500); // /auth/code 有 IP 限流 20 次/60s，避免多账号登录触发
  const cr=await fetch(BASE+'/auth/code',{headers:{clientid:CLIENT,'tenant-id':TENANT}});
  const cj=await cr.json();
  if(!cj.data||!cj.data.uuid) throw new Error('captcha failed: '+JSON.stringify(cj).slice(0,200));
  const u=cj.data.uuid;
  let raw=redisGet('global:captcha_codes:'+u);
  let code=raw; try { code=JSON.parse(raw); } catch {}
  const aesKey=randomBytes(8).toString('hex');
  const pub=createPublicKey({key:Buffer.from(PUB,'base64'),format:'der',type:'spki'});
  const ek=publicEncrypt({key:pub,padding:constants.RSA_PKCS1_PADDING},Buffer.from(Buffer.from(aesKey,'utf8').toString('base64'))).toString('base64');
  const body={clientId:CLIENT,grantType:'password',tenantId:TENANT,username,password,code:String(code),uuid:u};
  const cipher=createCipheriv('aes-128-ecb',Buffer.from(aesKey,'utf8'),null);
  const enc=Buffer.concat([cipher.update(JSON.stringify(body),'utf8'),cipher.final()]).toString('base64');
  const lr=await fetch(BASE+'/auth/login',{method:'POST',headers:{'clientid':CLIENT,'tenant-id':TENANT,'Content-Type':'application/json','encrypt-key':ek},body:enc});
  const lj=await lr.json();
  console.log('LOGIN',username,'-> code='+lj.code, lj.msg||'');
  if(lj.code!==200) throw new Error('login failed for '+username+': '+JSON.stringify(lj).slice(0,300));
  return lj.data.access_token||lj.data.accessToken;
}

let fails=0;
function check(cond,msg,extra){ if(cond) console.log('PASS '+msg); else { fails++; console.log('FAIL '+msg+(extra!==undefined?' '+JSON.stringify(extra).slice(0,500):'')); } }
function info(msg,extra){ console.log('INFO '+msg+(extra!==undefined?' '+JSON.stringify(extra).slice(0,500):'')); }
async function call(method,path,token,body,extraHeaders={}){
  const headers={'clientid':CLIENT,'tenant-id':TENANT,'Content-Type':'application/json','Authorization':'Bearer '+token, ...extraHeaders};
  const r=await fetch(BASE+path,{method,headers,body:body===undefined?undefined:JSON.stringify(body)});
  const txt=await r.text(); let j; try{j=JSON.parse(txt)}catch{j={raw:txt.slice(0,300)}}
  console.log('HTTP',method,path,'-> status',r.status,'code=',j.code,'msg=',j.msg??'','len=',txt.length);
  return {status:r.status, j, txt};
}

const suffix=Date.now().toString(36);
const prefix='IT-I105-'+suffix;
const password='Tc044!Passw0rd';
const usernameA='iti105a_'+suffix;
const usernameB='iti105b_'+suffix;
const usernameC='iti105c_'+suffix;
const usernameD='iti105d_'+suffix;
const uids=[];
let admin=null;

function findRow(rows, requestId){
  return (rows||[]).find(r=>r.requestId===requestId);
}

try{
  console.log('=== I1-05 操作日志 HTTP 验收（TC-044 等价能力 + 权限负向）开始 '+new Date().toISOString()+' ===');
  admin=await login('admin','admin123');

  // ---------- 1. 准备被审计的写操作（后台账号：创建 → 更新 → 停用） ----------
  const cr=await call('POST','/shlx/sys/users',admin,
    {username:usernameA,realName:'审计临时A',phone:'13812345678',email:usernameA+'@example.test',roleIds:['102'],mfaEnabled:false,status:'enabled',initialPassword:password},
    {'X-Request-Id':prefix+'-create','User-Agent':'ShlxI105Verify/1.0'});
  check(cr.j.code===200 && cr.j.data?.userId, 'create temp user A', cr.j);
  const uidA=cr.j.data?.userId; if(uidA) uids.push(uidA);

  const up=await call('PUT','/shlx/sys/users/'+uidA,admin,{realName:'审计临时A改'},{'X-Request-Id':prefix+'-update','User-Agent':'ShlxI105Verify/1.0'});
  check(up.j.code===200 && up.j.data?.realName==='审计临时A改', 'update temp user A realName', up.j);

  const dis=await call('POST','/shlx/sys/users/'+uidA+'/disable',admin,{reason:'I1-05 审计验收'},{'X-Request-Id':prefix+'-disable','User-Agent':'ShlxI105Verify/1.0'});
  check(dis.j.code===200 && dis.j.data?.status==='disabled', 'disable temp user A', dis.j);

  await sleep(2500); // 等待 @Async 事件落库

  // ---------- 2. 查询审计日志：创建 ----------
  const q1=await call('GET','/shlx/sys/audit-logs?requestId='+prefix+'-create',admin);
  const r1=findRow(q1.j.rows, prefix+'-create');
  check(q1.j.code===200 && !!r1, 'audit-logs query by requestId(create) returns row', {code:q1.j.code,total:q1.j.total});
  if(r1){
    check(typeof r1.logId==='string' && r1.logId.length>0, 'create log: logId string', r1.logId);
    check(r1.operatorId==='1', 'create log: operatorId=1', r1.operatorId);
    check(r1.operatorName==='admin', 'create log: operatorName=admin', r1.operatorName);
    check(r1.module==='后台账号', 'create log: module=后台账号', r1.module);
    check(r1.action==='INSERT', 'create log: action=INSERT', r1.action);
    check(r1.permissionCode==='sys:user:edit', 'create log: permissionCode=sys:user:edit', r1.permissionCode);
    check(r1.requestMethod==='POST', 'create log: requestMethod=POST', r1.requestMethod);
    check(String(r1.requestPath||'').includes('/shlx/sys/users'), 'create log: requestPath includes /shlx/sys/users', r1.requestPath);
    check(r1.requestId===prefix+'-create', 'create log: requestId matches X-Request-Id header', r1.requestId);
    check(r1.bizType==='sys_user' && r1.bizId===uidA, 'create log: bizType=sys_user & bizId=userId', {bizType:r1.bizType,bizId:r1.bizId});
    check(!!r1.ip && r1.ip.length>0, 'create log: ip recorded', r1.ip);
    check(r1.userAgent==='ShlxI105Verify/1.0', 'create log: userAgent recorded', r1.userAgent);
    check(r1.success===true, 'create log: success=true', r1.success);
    check(typeof r1.durationMs==='number' && r1.durationMs>=0, 'create log: durationMs recorded', r1.durationMs);
    check(!!r1.createdAt, 'create log: createdAt recorded', r1.createdAt);
    const afterStr=JSON.stringify(r1.afterJson||{});
    check(!!r1.afterJson && r1.afterJson.realName==='审计临时A', 'create log: afterJson.realName=审计临时A', r1.afterJson);
    check(!afterStr.includes('13812345678'), 'create log: afterJson has NO plaintext phone', afterStr.slice(0,300));
    check(!afterStr.includes(password), 'create log: afterJson has NO plaintext password');
    check(afterStr.includes('138****5678'), 'create log: afterJson keeps masked phone 138****5678', afterStr.slice(0,300));
    check(r1.beforeJson===null || r1.beforeJson===undefined, 'create log: beforeJson null on create', r1.beforeJson);
  }

  // ---------- 3. 查询审计日志：更新（前后状态 + diff） ----------
  const q2=await call('GET','/shlx/sys/audit-logs?requestId='+prefix+'-update',admin);
  const r2=findRow(q2.j.rows, prefix+'-update');
  check(q2.j.code===200 && !!r2, 'audit-logs query by requestId(update) returns row', {code:q2.j.code,total:q2.j.total});
  if(r2){
    check(r2.action==='UPDATE' && r2.module==='后台账号', 'update log: module=后台账号, action=UPDATE', {module:r2.module,action:r2.action});
    check(r2.bizId===uidA, 'update log: bizId=userId', r2.bizId);
    check(r2.beforeJson?.realName==='审计临时A', 'update log: beforeJson.realName=审计临时A', r2.beforeJson);
    check(r2.afterJson?.realName==='审计临时A改', 'update log: afterJson.realName=审计临时A改', r2.afterJson);
    const diff=r2.diffJson||{};
    check(diff.realName && diff.realName.before==='审计临时A' && diff.realName.after==='审计临时A改', 'update log: diffJson.realName {before,after}', diff.realName||diff);
    const upStr=JSON.stringify(r2.afterJson||{})+JSON.stringify(r2.beforeJson||{})+JSON.stringify(r2.diffJson||{});
    check(!upStr.includes('13812345678'), 'update log: snapshots have NO plaintext phone');
  }

  // ---------- 4. 查询审计日志：停用 ----------
  const q3=await call('GET','/shlx/sys/audit-logs?requestId='+prefix+'-disable',admin);
  const r3=findRow(q3.j.rows, prefix+'-disable');
  check(q3.j.code===200 && !!r3, 'audit-logs query by requestId(disable) returns row', {code:q3.j.code,total:q3.j.total});
  if(r3){
    check(r3.module==='后台账号-停用' && r3.action==='UPDATE', 'disable log: module=后台账号-停用, action=UPDATE', {module:r3.module,action:r3.action});
    check(r3.beforeJson?.status==='enabled' && r3.afterJson?.status==='disabled', 'disable log: before status=enabled, after status=disabled', {before:r3.beforeJson?.status,after:r3.afterJson?.status});
    check(r3.diffJson?.status!=null, 'disable log: diffJson has status diff', r3.diffJson?.status);
  }

  // ---------- 5. 筛选 / 分页 / 排序 / 非法参数 ----------
  const qk=await call('GET','/shlx/sys/audit-logs?keyword='+encodeURIComponent(prefix)+'&action=UPDATE&success=true&page=1&pageSize=10',admin);
  check(qk.j.code===200 && (qk.j.total||0)===2 && (qk.j.rows||[]).every(r=>r.action==='UPDATE'&&r.success===true), 'audit-logs filter keyword+action=UPDATE+success=true -> 2 rows (update, disable)', {code:qk.j.code,total:qk.j.total});

  const qm=await call('GET','/shlx/sys/audit-logs?module='+encodeURIComponent('后台账号')+'&keyword='+encodeURIComponent(prefix),admin);
  const qmActs=(qm.j.rows||[]).map(r=>r.action).sort().join(',');
  check(qm.j.code===200 && qm.j.total===2 && qmActs==='INSERT,UPDATE', 'audit-logs module exact match 后台账号 -> create+update rows (disable has 后台账号-停用)', {code:qm.j.code,total:qm.j.total,acts:qmActs});

  const qp=await call('GET','/shlx/sys/audit-logs?keyword='+encodeURIComponent(prefix)+'&page=1&pageSize=2',admin);
  check(qp.j.code===200 && (qp.j.rows||[]).length===2 && (qp.j.total||0)>=3, 'audit-logs pagination pageSize=2', {rows:(qp.j.rows||[]).length,total:qp.j.total});

  const qs=await call('GET','/shlx/sys/audit-logs?keyword='+encodeURIComponent(prefix)+'&sortBy=createdAt&sortOrder=asc',admin);
  const times=(qs.j.rows||[]).map(r=>new Date(r.createdAt).getTime());
  const ascOk=times.every((t,i)=>i===0||times[i-1]<=t);
  check(qs.j.code===200 && ascOk, 'audit-logs sort createdAt asc', times);

  for (const [label,q] of [['pageSize=1000','pageSize=1000'],['sortBy=evil','sortBy=evil'],['success=maybe','success=maybe'],['createdAtFrom=bad','createdAtFrom=not-a-date']]){
    const r=await call('GET','/shlx/sys/audit-logs?'+q,admin);
    check(r.j.code===40001, 'audit-logs invalid param '+label+' -> 40001', r.j);
  }

  // ---------- 6. 日志没有删除/修改接口 ----------
  for (const m of ['POST','PUT','DELETE','PATCH']){
    const r=await call(m,'/shlx/sys/audit-logs',admin,{});
    check(r.j.code!==200 && (r.status>=400 || (r.j.code&&r.j.code!==200)), 'no '+m+' endpoint on /shlx/sys/audit-logs', {httpStatus:r.status,code:r.j.code});
  }

  // ---------- 7. DB 核对 ----------
  const dbRow=sql(`SELECT operator_id, module, action, biz_type, biz_id, permission_code, request_id, status, duration_ms, IFNULL(LENGTH(user_agent),0), JSON_UNQUOTE(JSON_EXTRACT(after_json,'$.realName')) FROM sys_oper_log WHERE request_id='${prefix}-update' LIMIT 1`).split('\t');
  console.log('DB_AUDIT_ROW',JSON.stringify(dbRow));
  check(dbRow[0]==='1' && dbRow[1]==='后台账号' && dbRow[2]==='UPDATE' && dbRow[3]==='sys_user' && dbRow[4]===String(uidA) && dbRow[5]==='sys:user:edit' && dbRow[6]===prefix+'-update' && dbRow[7]==='0' && dbRow[10]==='审计临时A改', 'DB sys_oper_log row matches (operator/module/action/biz/perm/requestId/status/snapshot)', dbRow);

  const dbCnt=sql(`SELECT COUNT(*) FROM sys_oper_log WHERE request_id LIKE '${prefix}-%'`).trim();
  check(Number(dbCnt)>=3, 'DB sys_oper_log has >=3 rows for prefix', dbCnt);

  // ---------- 8. 权限负向：角色 102 内容运营（无 sys:audit:view / sys:user:*） ----------
  const crB=await call('POST','/shlx/sys/users',admin,{username:usernameB,realName:'I105权限B',roleIds:['102'],mfaEnabled:false,status:'enabled',initialPassword:password});
  check(crB.j.code===200 && crB.j.data?.userId, 'create perm-test user B (role 102)', crB.j.code); if(crB.j.data?.userId) uids.push(crB.j.data.userId);
  const tokenB=await login(usernameB,password);
  const b1=await call('GET','/shlx/sys/audit-logs',tokenB);
  check(b1.j.code===40301, 'role102 GET /shlx/sys/audit-logs -> 40301', b1.j);
  const b2=await call('GET','/shlx/sys/users',tokenB);
  check(b2.j.code===40301, 'role102 GET /shlx/sys/users -> 40301', b2.j);
  const b3=await call('POST','/shlx/sys/users',tokenB,{username:'x_'+suffix,realName:'无权限',roleIds:['102'],initialPassword:'Xx!12345678'});
  check(b3.j.code===40301, 'role102 POST /shlx/sys/users -> 40301', b3.j);

  // ---------- 9. 权限正向：角色 101 运营负责人（sys:audit:view 只读） ----------
  const crC=await call('POST','/shlx/sys/users',admin,{username:usernameC,realName:'I105权限C',roleIds:['101'],mfaEnabled:false,status:'enabled',initialPassword:password});
  check(crC.j.code===200 && crC.j.data?.userId, 'create perm-test user C (role 101)', crC.j.code); if(crC.j.data?.userId) uids.push(crC.j.data.userId);
  const tokenC=await login(usernameC,password);
  const c1=await call('GET','/shlx/sys/audit-logs?page=1&pageSize=5',tokenC);
  check(c1.j.code===200 && Array.isArray(c1.j.rows), 'role101 GET /shlx/sys/audit-logs (sys:audit:view 只读) -> 200', {code:c1.j.code,total:c1.j.total});
  const c2=await call('GET','/shlx/sys/users',tokenC);
  info('role101 GET /shlx/sys/users (no sys:user:view seed)', {code:c2.j.code});
  const c3=await call('DELETE','/shlx/sys/audit-logs',tokenC);
  check(c3.j.code!==200, 'role101 DELETE /shlx/sys/audit-logs rejected', {httpStatus:c3.status,code:c3.j.code});

  // ---------- 10. 权限映射缺口观察：角色 108 系统管理员（sys:user:edit / sys:audit:view 已种） ----------
  const crD=await call('POST','/shlx/sys/users',admin,{username:usernameD,realName:'I105权限D',roleIds:['108'],mfaEnabled:false,status:'enabled',initialPassword:password});
  check(crD.j.code===200 && crD.j.data?.userId, 'create perm-test user D (role 108)', crD.j.code); if(crD.j.data?.userId) uids.push(crD.j.data.userId);
  const tokenD=await login(usernameD,password);
  const d1=await call('GET','/shlx/sys/audit-logs?page=1&pageSize=5',tokenD);
  info('role108 GET /shlx/sys/audit-logs (expect 200: sys:audit:view seeded)', {code:d1.j.code});
  const d2=await call('GET','/shlx/sys/users?page=1&pageSize=5',tokenD);
  info('role108 GET /shlx/sys/users (sys:user:view 未种，PM-OPEN-03 待确认)', {code:d2.j.code});
  const d3=await call('GET','/shlx/sys/params',tokenD);
  info('role108 GET /shlx/sys/params (sys:param:view 未种，PM-OPEN-03 待确认)', {code:d3.j.code});

  console.log('RESULT '+(fails?'FAIL':'PASS')+' fails='+fails);
}catch(e){
  fails++; console.log('EXCEPTION '+e.stack);
}finally{
  try{
    if(uids.length){
      sql(`DELETE FROM sys_user_role WHERE user_id IN (${uids.join(',')}); DELETE FROM sys_user WHERE user_id IN (${uids.join(',')});`);
      console.log('CLEANUP deleted temp users '+uids.join(','));
    }
    sql(`DELETE FROM sys_oper_log WHERE request_id LIKE '${prefix}-%' OR (biz_type='sys_user' AND biz_id IN (${uids.length?uids.join(','):'-1'}));`);
    const left=sql(`SELECT COUNT(*) FROM sys_user WHERE user_name LIKE 'iti105%_${suffix}'`).trim();
    const leftLog=sql(`SELECT COUNT(*) FROM sys_oper_log WHERE request_id LIKE '${prefix}-%'`).trim();
    console.log('CLEANUP verify temp users remaining='+left+', audit logs remaining='+leftLog);
  }catch(e){ console.log('CLEANUP ERR '+e.message); }
  console.log('=== I1-05 HTTP 验收结束 '+new Date().toISOString()+' fails='+fails+' ===');
  process.exitCode=fails?1:0;
}