# motore di Safari (WebKitGTK) guidato via WebDriver: apt-get install webkit2gtk-driver libwebkit2gtk-4.1-0 xvfb. Schermate in /tmp/wk. Finge iPhone, app sulla Home e Supabase vuoto.
import http.server,threading,json,urllib.request,subprocess,time,base64,os,sys,re
Q=os.path.dirname(os.path.abspath(__file__));D=Q+'/../dist/';os.makedirs('/tmp/wk',exist_ok=True)
INJ='''<script>(function(){var q=new URLSearchParams(location.search),c=sessionStorage.getItem('t_casa')||(q.get('casa')?'1':'');if(q.get('casa'))sessionStorage.setItem('t_casa','1');
var ua=q.get('ua')||'Mozilla/5.0 (iPhone; CPU iPhone OS 18_6 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/27.0 Mobile/15E148 Safari/604.1';
Object.defineProperty(Navigator.prototype,'userAgent',{get:function(){return ua}});if(c)Object.defineProperty(Navigator.prototype,'standalone',{get:function(){return true}});
Object.defineProperty(Navigator.prototype,'languages',{get:function(){return ['it-IT','it']}});Object.defineProperty(Navigator.prototype,'language',{get:function(){return 'it-IT'}});
window.__e=[];addEventListener('error',function(e){__e.push(e.message+' @'+e.lineno)});addEventListener('unhandledrejection',function(e){__e.push('rej '+(e.reason&&e.reason.message||e.reason))});
var f=window.fetch;window.fetch=function(u,o){if(/supabase/.test(String(u)))return Promise.resolve(new Response('null',{status:200,headers:{'content-type':'application/json'}}));return f.apply(this,arguments)}})()</script>'''
class H(http.server.BaseHTTPRequestHandler):
  W=390;H=844;S=0
  def do_GET(s):
    f=s.path.split('?')[0].split('#')[0].split('/')[-1] or 'index.html'
    if f=='f.html':
      s.send_response(200);s.send_header('Content-Type','text/html');s.end_headers();s.wfile.write(b'<body style="margin:0;background:#444"><iframe id=f style="border:0;display:block;width:%dpx;height:%dpx"></iframe><script>f.src="./"+location.search</script>'%(H.W,H.H));return
    if not os.path.exists(D+f):s.send_response(404);s.end_headers();return
    b=open(D+f,'rb').read()
    if f=='index.html':b=b.replace(b'<head>',b'<head>'+INJ.encode(),1)
    if f=='index.html' and H.S:
      b=re.sub(rb'env\(safe-area-inset-top(?:,[^()]*)?\)',b'59px',b);b=re.sub(rb'env\(safe-area-inset-bottom(?:,[^()]*)?\)',b'34px',b)
    s.send_response(200);s.send_header('Content-Type',{'html':'text/html; charset=utf-8','js':'text/javascript','png':'image/png'}.get(f.split('.')[-1],'application/manifest+json'));s.end_headers();s.wfile.write(b)
  def log_message(s,*a):pass
class WK:
  def __init__(s,w=390,h=844,port=4500,dp=90):
    s.srv=http.server.ThreadingHTTPServer(('127.0.0.1',0),H);threading.Thread(target=s.srv.serve_forever,daemon=True).start();s.u=f'http://127.0.0.1:{s.srv.server_port}/app/'
    e=dict(os.environ,DISPLAY=f':{dp}',WEBKIT_DISABLE_COMPOSITING_MODE='1',WEBKIT_DISABLE_SANDBOX_THIS_IS_DANGEROUS='1',LIBGL_ALWAYS_SOFTWARE='1',no_proxy='*',GTK_THEME='Adwaita')
    for k in('http_proxy','https_proxy','HTTP_PROXY','HTTPS_PROXY'):e.pop(k,None)
    s.x=subprocess.Popen(['Xvfb',f':{dp}','-screen','0','1400x1500x24'],stderr=subprocess.DEVNULL);time.sleep(.8)
    s.d=subprocess.Popen(['WebKitWebDriver',f'--port={port}'],env=e,stderr=open(f'/tmp/wk/log{port}','w'));time.sleep(.8);s.b=f'http://127.0.0.1:{port}/session'
    r=s.r('POST','',{'capabilities':{'alwaysMatch':{'webkitgtk:browserOptions':{'binary':'/usr/lib/x86_64-linux-gnu/webkit2gtk-4.1/MiniBrowser','args':['--automation']}}}});s.b+='/'+r['sessionId'];H.W=w;H.H=h;s.fw=w;s.fh=h;s.size(max(w,460),h)
  def r(s,m,p,b=None):
    q=urllib.request.Request(s.b+p,method=m,data=json.dumps(b).encode() if b is not None else None,headers={'Content-Type':'application/json'})
    try:return json.load(urllib.request.build_opener(urllib.request.ProxyHandler({})).open(q,timeout=40))['value']
    except urllib.error.HTTPError as e:raise Exception(e.read().decode()[:400])
  def size(s,w,h):
    s.r('POST','/window/rect',{'width':w,'height':h});time.sleep(.3);i=s.js('return [innerWidth,innerHeight]');s.r('POST','/window/rect',{'width':w+w-i[0],'height':h+h-i[1]});time.sleep(.3)
  def go(s,q=''):s.r('POST','/url',{'url':s.u+'f.html'+q});time.sleep(.6);e=s.r('POST','/element',{'using':'css selector','value':'#f'});s.fe=e;s.r('POST','/frame',{'id':e});time.sleep(1)
  def js(s,c,*a):return s.r('POST','/execute/sync',{'script':c,'args':list(a)})
  def aj(s,c):return s.r('POST','/execute/async',{'script':'var cb=arguments[0];(async()=>{'+c+'})().then(x=>cb(x===undefined?null:x),e=>cb("ERR "+e))','args':[]})
  def shot(s,n):
    from PIL import Image;import io
    Image.open(io.BytesIO(base64.b64decode(s.r('GET','/screenshot')))).convert('RGB').crop((0,0,s.fw,s.fh)).save(f'/tmp/wk/{n}.png')
  def click(s,css):
    e=s.r('POST','/element',{'using':'css selector','value':css});s.r('POST','/element/'+list(e.values())[0]+'/click',{})
  def end(s):
    try:s.r('DELETE','')
    except Exception:pass
    s.d.kill();s.x.kill()
SEED='''localStorage.setItem('ir',JSON.stringify({u:{n:'Prova',sx:'m',w:78,a:27,g:'Forza',lv:'Intermedio',lg:'auto',un:'kg',nt:0},plan:{'Giorno A':[{e:'Panca piana',g:'Petto',s:3,r:8,u:''},{e:'Squat',g:'Quadricipiti',s:3,r:8,u:''}]},log:[7,5,3,1].flatMap((n,i)=>[{e:'Panca piana',g:'Petto',u:'',d:Date.now()-n*864e5,t0:Date.now()-n*864e5,s:[{k:60+i*2,r:8},{k:60,r:8}]},{e:'Squat',g:'Quadricipiti',u:'',d:Date.now()-n*864e5,t0:Date.now()-n*864e5,s:[{k:80,r:8}]}]),ses:[]}))'''
