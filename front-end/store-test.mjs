import { chromium } from 'playwright'
import { creds, login, api, assert, sleep, version } from '../scripts/client.mjs'
const browser=await chromium.launch()
const p=await browser.newPage({viewport:{width:1440,height:980}})
const errors=[]
const products=(await api('/products')).data
const token=await login(3)
let restore
const base='http://127.0.0.1:5173'
const q=s=>p.locator(s)
const go=async path=>{await p.goto(base+path);await q('header').waitFor();await q('.loader').waitFor({state:'hidden'})}
const wait=async()=>{await q('.loader').waitFor({state:'hidden'});await sleep(720)}
const snap=async (name,fullPage=false)=>{
 await wait()
 await p.evaluate(()=>document.fonts.ready)
 const status=await p.evaluate(()=>({overflow:document.documentElement.scrollWidth-innerWidth,broken:[...document.images].filter(i=>i.complete&&(!i.naturalWidth||i.src.includes('fallback'))).length}))
 await p.screenshot({path:'.runtime/'+name+'.png',fullPage})
 console.log(name,status)
 assert.equal(status.overflow,0);assert.equal(status.broken,0)
}
const language=async lang=>{await q('.language select').selectOption(lang);await wait()}
const size=width=>p.setViewportSize({width,height:width<600?840:980})
async function enter(i){
 await go('/login')
 await q('input[type=email]').fill(creds[i].email);await q('input[type=password]').fill(creds[i].password)
 await q('form button.primary').click();await p.waitForURL(base+(i===2?'/admin':'/'))
 await wait()
}
p.on('pageerror',e=>errors.push(e.message))
console.log(new Date().toISOString(),version)
try{
 await go('/');await q('.showcase').waitFor();await snap('nova-home')
 await snap('nova-catalog',true)
 const area=q('.show-product'),box=await area.boundingBox()
 const x=box.x+box.width/2,y=box.y+box.height/2
 await p.mouse.move(x,y);await p.mouse.down()
 await p.mouse.move(x-130,y,{steps:12});await p.mouse.up()
 assert.equal(await q('.slide-num').first().textContent(),'02')
 await q('.carousel .disc').first().click()
 await q('.photo').first().hover({position:{x:30,y:50}})
 assert(await q('.photo img').first().evaluate(i=>i.style.translate!==''))
 await p.mouse.move(1,1);await p.evaluate(()=>window.scrollTo(0,0))
 await q('.motion').click();assert(await q('.showcase.paused').count())
 await q('.carousel .disc').last().click();await snap('nova-feature2')
 await q('.carousel .disc').last().click();await snap('nova-feature3')
 await q('.motion').click()
 await q('.card .save').first().click();await q('.favorite-link').click()
 await wait();assert.equal(await q('.card').count(),1)
 await p.reload();await q('.card').first().waitFor()
 await q('.save').first().click();await q('.empty').waitFor()
 await go('/new')
 await q('.sort select').selectOption('lowest');await wait()
 assert.equal(await q('.card strong').first().innerText(),'¥15.00')
 await q('.pager button').last().click();await wait()
 assert.equal(await q('.card').count(),4)
 await q('[type=search]').fill('Orbit');await wait()
 assert.equal(await q('.card').count(),1)
 await q('.card a').click();await q('.detail').waitFor();await snap('nova-item')
 await go('/');await q('.stock-only input').check();await wait()
 assert.equal(Number(await q('.catalog-top sup').textContent()),products.filter(item=>item.stock>0).length)
 await size(375);await snap('nova-phone')
 await language('zh-CN');await snap('nova-phone-cn')
 await size(1440);await snap('nova-cn')
 await language('en');await enter(3)
 await size(375);await snap('nova-member')
 const id=Number((await q('.card a').first().getAttribute('href')).split('/').pop())
 const line=(await api('/cart/items',token)).data.find(l=>l.productId===id)
 restore=()=>line?api('/cart/items',token,{productId:id,quantity:line.quantity},200,'PUT'):api('/cart/items?productId='+id,token,null,200,'DELETE')
 await q('.card .round').first().click();await wait()
 await q('.bag').click();await q('.line').first().waitFor();await snap('nova-cart')
 await q('.stack button.primary').click();await q('.stack select').waitFor();await snap('nova-checkout')
 await q('.bar button.icon').click();await p.waitForURL(base+'/login')
 await enter(2);await go('/admin/customers');await q('.directory .line').first().waitFor();await snap('nova-clients-mobile')
 await size(1440);await snap('nova-clients')
 await q('input[type=search]').fill('Mina Chen');assert.equal(await q('.directory .line').count(),1)
 await go('/admin');await q('.stats').waitFor();await snap('nova-dashboard')
 await language('zh-CN');await go('/admin/customers');await snap('nova-clients-cn')
 assert.deepEqual(errors,[])
 console.log('PASS store UI')
} catch(e){console.log(errors);await p.screenshot({path:'.runtime/nova-error.png'});throw e}
finally{await browser.close();await restore?.()}
