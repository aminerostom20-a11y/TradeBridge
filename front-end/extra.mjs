import { chromium } from 'playwright'
import { creds,login,api,assert,version,sleep } from '../scripts/client.mjs'
const origin='http://127.0.0.1:5173', dir='../../05_SCREENSHOTS_AND_EVIDENCE/'
const browser=await chromium.launch()
const p=await browser.newPage()
p.setDefaultTimeout(20000)
const q=s=>p.locator(s)
async function go(path){
 await p.goto(origin+path,{waitUntil:'domcontentloaded'})
 await q('header').waitFor()
 await q('.loader').waitFor({state:'hidden'})
 await sleep(320)
}
async function snap(name){
 assert(await p.evaluate(()=>document.documentElement.scrollWidth<=innerWidth+1),name)
 await p.screenshot({path:dir+name+'.png'})
}
console.log(new Date().toISOString(),version)
try {
const customer=await login(0)
const last=(await api('/orders',customer)).data[0]
const original=(await api('/cart/items',customer)).data
if(!original.length)await api('/cart/items',customer,{productId:3,quantity:1},200,'PUT')
for(const who of [0,2]){
 await go('/login')
 await q('input[type=email]').fill(creds[who].email)
 await q('input[type=password]').fill(creds[who].password)
 await q('form button.primary').click()
 await p.waitForURL(origin+(who?'/admin':'/'))
 for(const width of [375,1440]){
  await p.setViewportSize({width,height:width===375?812:920})
  for(const lng of ['en','zh-CN']){
   await q('.language select').selectOption(lng)
   const k=width+'-'+lng
   if(!who){
    await go('/checkout');await snap('checkout-check-'+k)
    await go('/orders/'+last.orderId);await q('.badge').first().waitFor();await snap('detail-check-'+k)
    await go('/admin');await snap('denied-'+k)
   }else{await go('/admin/services');await snap('services-'+k)}
   await go(who?'/admin':'/')
   await q('.bubble').click()
   if(who){await q('.chat input[type=checkbox]').check()
    await q('.chat form input').fill(lng==='en'?'How do I cancel?':'如何取消订单？')
    await q('.chat form button').click()
    await q('.answer small').waitFor()
    assert((await q('.answer small').innerText()).includes('FAQ/'))
   }else if(width===375&&lng==='en'){
    await q('.chat .prompt').nth(1).click()
    await q('.answer small').waitFor()
    await q('.answer button').first().click()
    await q('.answer small').nth(1).waitFor()
    for (const ref of await q('.answer small').allTextContents())assert(ref.includes(last.orderId))
    const facts=await q('.facts').allTextContents()
    assert.equal(facts[0].split('CNY ')[1],facts[1].split('CNY ')[1])
    assert(/[\u4e00-\u9fff]/.test(facts[1]))
    console.log('Translated order',last.orderId,facts)
   }
   await sleep(250);await snap((who?'staff-chat-':'shopper-chat-')+k)
   await q('.chatTitle button').click()
   console.log('PASS',who?'Admin':'Customer',k)
  }
 }
 await q('.bar button.icon').click()
 await p.waitForURL(origin+'/login')
}
if(!original.length)await api('/cart/items?productId=3',customer,null,200,'DELETE')
console.log('PASS supplementary layout, translation and FAQ checks')
} catch(err){await p.screenshot({path:'.runtime/extra-error.png'});throw err}
finally{await browser.close()}
