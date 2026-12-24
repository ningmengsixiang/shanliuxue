// 临时测量：输出详情页各区块相对 dbody 的位置/高度
const { spawn } = require('child_process');
const http = require('http');
const path = require('path');
const { pathToFileURL } = require('url');
const CHROME = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const PORT = '9446';
const sleep = ms => new Promise(r => setTimeout(r, ms));
const getJSON = url => new Promise((res, rej) => { http.get(url, r => { let d=''; r.on('data',c=>d+=c); r.on('end',()=>res(JSON.parse(d))); }).on('error',rej); });

(async () => {
  const chrome = spawn(CHROME, ['--headless=new','--disable-gpu',`--remote-debugging-port=${PORT}`,'--user-data-dir=/tmp/slx-measure','about:blank'],{stdio:'ignore'});
  let wsUrl;
  for (let i=0;i<50;i++){ try{const l=await getJSON(`http://127.0.0.1:${PORT}/json/list`);const p=l.find(t=>t.type==='page');if(p){wsUrl=p.webSocketDebuggerUrl;break;}}catch(e){} await sleep(200);}
  const ws = new WebSocket(wsUrl); let id=0; const pend=new Map();
  ws.onmessage=e=>{const m=JSON.parse(e.data); if(m.id&&pend.has(m.id)){pend.get(m.id)(m);pend.delete(m.id);}};
  await new Promise(r=>ws.onopen=r);
  const send=(method,params={})=>new Promise(r=>{const i=++id;pend.set(i,r);ws.send(JSON.stringify({id:i,method,params}));});
  const ev=async expr=>(await send('Runtime.evaluate',{expression:expr,returnByValue:true})).result.result.value;
  await send('Page.enable');
  await send('Emulation.setDeviceMetricsOverride',{width:375,height:812,deviceScaleFactor:2,mobile:true});
  await send('Page.navigate',{url:pathToFileURL(path.join(__dirname,'drafts.html')).href});
  await sleep(800);
  for (const sid of ['s05','s07','s08']) {
    const r = await ev(`(()=>{
      document.querySelectorAll('.screen').forEach(s=>s.style.display=s.id==='${sid}'?'flex':'none');
      const body=document.querySelector('#${sid} .dbody');
      const br=body.getBoundingClientRect();
      const out={bodyClient:body.clientHeight, bodyScroll:body.scrollHeight, blocks:[]};
      body.querySelectorAll(':scope > *').forEach(el=>{
        const r=el.getBoundingClientRect();
        out.blocks.push({cls:el.className, top:Math.round(r.top-br.top), h:Math.round(r.height), bottom:Math.round(r.bottom-br.top)});
      });
      const act=document.querySelector('#${sid} .action').getBoundingClientRect();
      out.actionTop=Math.round(act.top);
      return JSON.stringify(out);
    })()`);
    console.log(sid, r);
  }
  ws.close(); chrome.kill(); process.exit(0);
})();
