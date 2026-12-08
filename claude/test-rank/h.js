const {chromium}=require('playwright');
module.exports=async function(file){const b=await chromium.launch();const p=await b.newPage();const errs=[];p.on('pageerror',e=>errs.push(String(e)));p.on('console',m=>{if(m.type()=='error')errs.push(m.text())});
await p.goto('file://'+file);await p.waitForTimeout(800);return {b,p,errs}};
