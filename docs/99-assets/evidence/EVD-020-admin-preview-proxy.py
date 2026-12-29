import http.server, socketserver, urllib.request, urllib.error, os, sys
ROOT='/Users/wanzichanpinjingli/Desktop/shanliuxue_v2.0/shanliuxue-admin/frontend/apps/base-web/dist'
class H(http.server.BaseHTTPRequestHandler):
    def log_message(self,*a): pass
    def _proxy(self, method):
        target='http://127.0.0.1:8086'+self.path[len('/api'):]
        length=int(self.headers.get('Content-Length') or 0)
        body=self.rfile.read(length) if length else None
        headers={k:v for k,v in self.headers.items() if k.lower() not in ('host','content-length','connection','accept-encoding')}
        req=urllib.request.Request(target,data=body,method=method,headers=headers)
        try:
            resp=urllib.request.urlopen(req,timeout=30)
            data=resp.read(); code=resp.status; rh=resp.headers
        except urllib.error.HTTPError as e:
            data=e.read(); code=e.code; rh=e.headers
        except Exception as e:
            data=('{"code":502,"msg":"proxy: %s"}'%e).encode(); code=502; rh={}
        self.send_response(code)
        for k in ('Content-Type','Set-Cookie','Location'):
            if rh.get(k): self.send_header(k,rh.get(k))
        self.send_header('Content-Length',str(len(data))); self.end_headers(); self.wfile.write(data)
    def do_GET(self):
        if self.path.startswith('/api'): return self._proxy('GET')
        p=self.path.split('?')[0]
        file=os.path.join(ROOT,p.lstrip('/'))
        if not os.path.isfile(file): file=os.path.join(ROOT,'index.html')
        ext=os.path.splitext(file)[1]
        ct={'html':'text/html; charset=utf-8','js':'application/javascript','css':'text/css','svg':'image/svg+xml','png':'image/png','jpg':'image/jpeg','json':'application/json','woff2':'font/woff2'}.get(ext[1:],'application/octet-stream')
        data=open(file,'rb').read()
        self.send_response(200); self.send_header('Content-Type',ct); self.send_header('Content-Length',str(len(data))); self.end_headers(); self.wfile.write(data)
    def do_POST(self): return self._proxy('POST')
    def do_PUT(self): return self._proxy('PUT')
    def do_DELETE(self): return self._proxy('DELETE')
    def do_PATCH(self): return self._proxy('PATCH')
    def do_OPTIONS(self):
        self.send_response(200); self.send_header('Access-Control-Allow-Origin','*'); self.end_headers()
class S(socketserver.ThreadingMixIn, http.server.HTTPServer): allow_reuse_address=True
S(('127.0.0.1',5180),H).serve_forever()
