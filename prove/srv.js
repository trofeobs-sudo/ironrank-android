// server finto: stesse funzioni degli sql in /mnt/project-files/amici
const crypto=require('crypto');
module.exports=function(){const D={users:{},tok:{},prof:{},fr:[],ch:[],cheers:[],bk:{},moved:{},trys:{},mode:'ok',log:[]};
 const id=()=>crypto.randomUUID(),ses=u=>{const t='t'+id(),r='r'+id();D.tok[t]=u;D.tok[r]=u;return{access_token:t,refresh_token:r,expires_in:3600,user:{id:u,email:D.users[u].email||'',app_metadata:{provider:D.users[u].email?'email':'anonymous'},identities:D.users[u].email?[{}]:[]}}};
 const h=c=>String(c||'').toUpperCase().replace(/[^0-9A-Z]/g,'');const now=()=>new Date(D.now?D.now():Date.now()).toISOString();
 const rpc={am_me(u,a){let p=D.prof[u];if(!p){p=D.prof[u]={id:u,name:'Atleta',color:'#5B8CF0',snap:{}}}p.name=((a.p_name||'').trim()||p.name).slice(0,24);p.color=a.p_color||p.color;p.snap=a.p_snap||p.snap;if(!p.code)p.code=(p.name.normalize('NFD').replace(/[^A-Za-z]/g,'')+'XXX').slice(0,3).toUpperCase()+String(100+Object.keys(D.prof).length);return{id:u,name:p.name,color:p.color,code:p.code}},
  am_peek(u,a){let c=a.p_code.replace(/\s/g,'').toUpperCase(),p=Object.values(D.prof).find(p=>p.code==c&&p.id!=u);return p?{id:p.id,name:p.name,color:p.color,snap:p.snap}:null},
  am_add(u,a){let p=rpc.am_peek(u,a);if(!p)return null;[[u,p.id],[p.id,u]].forEach(([x,y])=>{if(!D.fr.some(f=>f.a==x&&f.b==y))D.fr.push({a:x,b:y,at:now()})});return p},
  am_remove(u,a){D.fr=D.fr.filter(f=>!(f.a==u&&f.b==a.p_id||f.b==u&&f.a==a.p_id));return null},
  am_state(u,a){return{friends:D.fr.filter(f=>f.a==u).map(f=>({id:f.b,name:D.prof[f.b].name,color:D.prof[f.b].color,snap:D.prof[f.b].snap,at:now(),since:f.at})),challenges:D.ch.filter(c=>c.members.includes(u)),cheers:D.cheers.filter(c=>c.to==u&&c.at>a.p_since).map(c=>({from:c.from,at:c.at}))}},
  am_cheer(u,a){if(!D.fr.some(f=>f.a==u&&f.b==a.p_to))return false;D.cheers.push({from:u,to:a.p_to,at:now()});return true},
  am_challenge(u,a){D.ch.push({id:D.ch.length+1,kind:a.p_kind,by:u,members:[...a.p_members,u],starts:now(),ends:new Date(Date.parse(now())+a.p_days*864e5).toISOString()});return D.ch.length},
  bk_put(u,a){if(D.moved[u])return{moved:true};let b=D.bk[u]=D.bk[u]||{};b.data=JSON.parse(JSON.stringify(a.p_data));b.n=a.p_n;b.t=now();return{t:b.t,code:!!b.rc}},
  bk_code(u){if(!D.bk[u])throw'no_backup';let c='RK-'+id().toUpperCase().replace(/-/g,'').slice(0,16).match(/.{4}/g).join('-');D.bk[u].rc=h(c);return c},
  bk_look(u,a){if((D.trys[u]||0)>=10)throw'too_many';let b=Object.values(D.bk).find(b=>b.rc&&b.rc==h(a.p_code));if(!b){D.trys[u]=(D.trys[u]||0)+1;return null}return{data:b.data,n:b.n,t:b.t}},
  bk_claim(u,a){if((D.trys[u]||0)>=10)throw'too_many';D.trys[u]=(D.trys[u]||0)+1;let o=Object.keys(D.bk).find(k=>D.bk[k].rc&&D.bk[k].rc==h(a.p_code));if(!o)return null;let b=D.bk[o];if(o!=u){delete D.bk[o];D.bk[u]=b;D.moved[o]=u;delete D.moved[u];let p=D.prof[o];if(p){delete D.prof[o];D.prof[u]=Object.assign(p,{id:u});D.fr.forEach(f=>{if(f.a==o)f.a=u;if(f.b==o)f.b=u})}}let p=D.prof[u];return{data:b.data,n:b.n,t:b.t,me:p?{id:p.id,name:p.name,color:p.color,code:p.code}:null}},
  bk_mine(u){let b=D.bk[u],p=D.prof[u];return b?{data:b.data,n:b.n,t:b.t,me:p?{id:p.id,name:p.name,color:p.color,code:p.code}:null}:null}};
 D.route=async r=>{const q=r.request(),u=new URL(q.url().replace('/sb/','/')),b=q.postDataJSON&&q.postData()?JSON.parse(q.postData()):{};D.log.push(u.pathname);const cors={'access-control-allow-origin':'*','access-control-allow-headers':'*','access-control-allow-methods':'*'};
  const j=(s,o)=>r.fulfill({status:s,headers:cors,contentType:'application/json',body:JSON.stringify(o)});if(q.method()=='OPTIONS')return r.fulfill({status:200,headers:cors});
  if(D.mode=='off')return r.abort('internetdisconnected');if(D.mode=='500')return j(500,{message:'boom'});if(D.mode=='html')return r.fulfill({status:200,headers:cors,contentType:'text/html',body:'<html>wifi hotel</html>'});if(D.mode=='429')return j(429,{msg:'rate limit'});
  const me=D.tok[(q.headers().authorization||'').replace('Bearer ','')];
  if(u.pathname=='/auth/v1/signup'){if(b.email){if(Object.values(D.users).some(x=>x.email==b.email))return j(200,{user:{identities:[]}});let i=id();D.users[i]={email:b.email,pw:b.password};return j(200,D.confirm===0?{id:i,identities:[{}]}:ses(i))}let i=id();D.users[i]={};return j(200,ses(i))}
  if(u.pathname=='/auth/v1/token'){if(u.search.includes('refresh_token')){let w=D.tok[b.refresh_token];return w?j(200,ses(w)):j(400,{msg:'invalid refresh'})}let k=Object.keys(D.users).find(k=>D.users[k].email==b.email&&D.users[k].pw==b.password);return k?j(200,ses(k)):j(400,{msg:'Invalid login credentials'})}
  if(u.pathname=='/auth/v1/user')return me?j(200,{id:me,email:D.users[me].email,app_metadata:{}}):j(401,{});
  let m=u.pathname.match(/rpc\/(\w+)/);if(m){if(!me)return j(401,{message:'JWT expired'});try{return j(200,rpc[m[1]](me,b))}catch(e){return j(400,{message:String(e)})}}return j(404,{})};
 return D};
