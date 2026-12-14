import {api,login,assert,sleep,log,version} from './client.mjs'
log(new Date().toISOString(),version)
const [a,b,m]=await Promise.all([0,1,2].map(login))
const ask=(message,t=a,admin=false,locale='en',offline=false,status=200)=>api('/chat/'+(admin?'admin':'customer'),t,{message,locale,offline},status)
let order=(await api('/orders',a)).data[0]
await ask('sales summary',a,true,'en',false,403)
await ask('查看销售汇总',a,false,'zh-CN',false,403)
await ask('order '+order.orderId,b,false,'en',false,403)
await ask('What is my order status?',null,false,'en',false,401)
await sleep(1100)
let down=await ask('How do I cancel an order?',a,false,'en',true)
assert.equal(down.data.mode,'FAQ');assert(down.data.facts.includes('unpaid'))
assert.equal((await ask('Sailing weather in Rome')).data.mode,'MISSING')
log('T13 PASS cross-role and cross-owner access denied, FAQ timeout and missing evidence')
let verified=true
for(const [q,token,admin,lang,ref] of [
 ['Compare headphones and mouse',a,false,'en','products/'],
 ['Show sales summary',m,true,'en','orders/summary'],
 ['我的订单状态',a,false,'zh-CN','order/'],
 ['低库存商品',m,true,'zh-CN','products/'],
 ['Draft copy for headphones',m,true,'en','products/'],
 ['How do I cancel?',a,false,'en','FAQ/']]){
 const {data:r}=await ask(q,token,admin,lang)
 log(q,r.mode,r.source,r.text.slice(0,135),r.facts.slice(0,105))
 if(/refund|款项|退款|到账/i.test(r.text))throw Error('Unsupported payment wording')
 if(r.mode!=='MODEL'){verified=false;if(r.mode==='LIMIT'||r.mode==='CONFIG')break}
 else {assert(r.source.startsWith(ref));assert(r.text.trim());if(q.includes('Draft'))assert(r.draft&&/[\u4e00-\u9fff]/.test(r.text))}
 await sleep(700)
}
log('T12',verified?'PASS':'NOT TESTED in full with live Gemini')
