const { spawn, execSync } = require('child_process'); const http=require('http');
const CHROME='/Applications/Google Chrome.app/Contents/MacOS/Google Chrome'; const PORT=9335;
const chrome=spawn(CHROME,['--headless=new','--disable-gpu','--no-first-run',`--remote-debugging-port=${PORT}`,'--user-data-dir=/tmp/slx-admin-chrome-e2e','--window-size=1440,900','about:blank'],{stdio:'ignore'});
const sleep=ms=>new Promise(r=>setTimeout(r,ms)); const getJSON=u=>new Promise((res,rej)=>http.get(u,r=>{let d='';r.on('data',c=>d+=c);r.on('end',()=>res(JSON.parse(d)))}).on('error',rej));
(async()=>{
 let wsUrl; for(let i=0;i<50;i++){try{const l=await getJSON(`http://127.0.0.1:${PORT}/json/list`);const p=l.find(t=>t.type==='page');if(p){wsUrl=p.webSocketDebuggerUrl;break}}catch(e){}await sleep(300)}
 const ws=new WebSocket(wsUrl); let id=0; const pend=new Map(); let captchaResp=null; const errors=[];
 ws.onmessage=async ev=>{ const m=JSON.parse(ev.data);
  if(m.id&&pend.has(m.id)){pend.get(m.id)(m);pend.delete(m.id)}
  if(m.method==='Runtime.exceptionThrown') errors.push('EXC '+(m.params.exceptionDetails.exception?.description||m.params.exceptionDetails.text));
  if(m.method==='Runtime.consoleAPICalled'&&m.params.type==='error') errors.push('ERR '+m.params.args.map(a=>a.value||a.description).join(' ').slice(0,200));
  if(m.method==='Network.responseReceived' && m.params.response.url.includes('/auth/code')) {
    const r=await send('Network.getResponseBody',{requestId:m.params.requestId}); try{captchaResp=JSON.parse(r.result.body)}catch(e){}
  }
 };
 await new Promise(r=>ws.onopen=r);
 const send=(method,params={})=>new Promise(r=>{const i=++id;pend.set(i,r);ws.send(JSON.stringify({id:i,method,params}))});
 const ev=async e=>{const r=await send('Runtime.evaluate',{expression:e,awaitPromise:true,returnByValue:true}); return r.result?.result?.value};
 await send('Page.enable'); await send('Runtime.enable'); await send('Network.enable');
 await send('Page.navigate',{url:'http://127.0.0.1:5180/#/auth/login'}); await sleep(4000);
 const uuid=captchaResp?.data?.uuid; let captcha='';
 if(uuid){ try{captcha=execSync(`redis-cli -a ruoyi123 -n 2 --no-auth-warning GET global:captcha_codes:${uuid}`,{encoding:'utf8'}).trim().replace(/^"|"$/g,'');}catch(e){} }
 console.log('captcha',uuid,captcha);
 await ev(`(()=>{const set=(name,val)=>{const el=document.querySelector('input[name="'+name+'"]'); if(!el) return false; const setter=Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set; setter.call(el,val); el.dispatchEvent(new Event('input',{bubbles:true})); el.dispatchEvent(new Event('change',{bubbles:true})); return true;}; set('tenantId','000000'); set('username','admin'); set('password','admin123'); const ci=document.querySelector('input[placeholder="请输入验证码"]'); if(ci){const setter=Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set; setter.call(ci,'${captcha}'); ci.dispatchEvent(new Event('input',{bubbles:true})); ci.dispatchEvent(new Event('change',{bubbles:true}));} return 1;})()`);
 await sleep(300);
 await ev(`(()=>{const b=[...document.querySelectorAll('button')].find(x=>x.innerText.trim()==='登录'); if(b) b.click(); return !!b;})()`);
 await sleep(4500);
 console.log('after login', await ev(`JSON.stringify({hash:location.hash,title:document.title,txt:document.body.innerText.slice(0,160)})`));
 console.log('links', await ev(`JSON.stringify([...document.querySelectorAll('a')].map(a=>a.getAttribute('href')+'::'+a.innerText.trim()).filter(x=>/shlx|闪|运营/.test(x)).slice(0,30))`));
 const routes=[['dashboard','/shlx/dashboard','闪留学运营工作台'],['content','/shlx/content','内容运营'],['users','/shlx/users','用户与预约'],['community','/shlx/community','社区审核'],['trade','/shlx/trade','交易与财务'],['platform','/shlx/platform','平台配置']];
 let fail=0;
 for(const [k,p,needle] of routes){
   await ev(`location.hash='${p}'`); await sleep(2200);
   const r=JSON.parse(await ev(`JSON.stringify({hash:location.hash,txt:document.body.innerText.slice(0,1200),tb:(document.querySelector('.ant-table')?.innerText||'').slice(0,500)})`));
   const ok=r.txt.includes(needle);
   if(!ok) fail++;
   console.log((ok?'ok   ':'FAIL ')+p, 'hash=', r.hash, 'title=', r.txt.includes(needle), 'tableSample=', r.tb.replace(/\n/g,' | ').slice(0,160));
 }
 console.log('H5 console errors:', errors.length, errors.slice(0,5));
 console.log('errors', errors.filter(e=>e.startsWith('EXC')).length);
 chrome.kill(); process.exit(fail?1:0);
})();
