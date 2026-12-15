import {chromium} from 'playwright'
import {readFileSync,writeFileSync,appendFileSync,mkdirSync} from 'node:fs'
import {creds,sleep,api,login as signIn} from '../scripts/client.mjs'
const work='.runtime/'
mkdirSync(work+'shots',{recursive:true})
const demoUser=await signIn(3)
if((await api('/cart/items',demoUser)).data.length)throw Error('Use a disposable demo copy with an empty Mina Chen cart.')
const size={width:1440,height:704},base='http://127.0.0.1:5173'
const dest=work+'shots/'
const browser=await chromium.launch()
const context=await browser.newContext({viewport:size,recordVideo:{dir:work+'raw',size}})
const p=await context.newPage()
const pageVideo=p.video()
let start=Date.now()
const duration=Number(process.env.VIDEO_SPEED||1)
p.setDefaultTimeout(13000)
const $=q=>p.locator(q)
const b=n=>p.getByRole('button',{name:n,exact:true})
const awaitUI=async()=>{await $('.loader').waitFor({state:'hidden'});await sleep(470)}
const nav=async path=>{await p.goto(base+path,{waitUntil:'domcontentloaded'});await $('header').waitFor();await awaitUI()}
const click=async locator=>{await locator.click();await awaitUI()}
const snap=async (name,fullPage=false)=>{await sleep(250);await p.screenshot({path:dest+name+'.png',fullPage})}
const escape=s=>s.replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;')
const read=path=>readFileSync(path,'utf8').trim().replaceAll('\r','')
const evidence=name=>read('../../04_TESTING_AND_VERIFICATION/'+name+'.txt')
const out=work+'cues.jsonl'
writeFileSync(out,'')
async function at(second,caption,zh){
 const delay=second*duration*1000-(Date.now()-start)
 if(delay>0)await sleep(delay)
 const when=(Date.now()-start)/1000
 appendFileSync(out,JSON.stringify({second,when,caption,zh})+'\n')
 console.log(second,when,caption)
}
async function excerpt(title,sub,lines){
 const body='<html><meta charset="UTF-8"><body style="margin:0;background:#142d33;color:#f8f9f3;padding:36px 68px;font:23px Segoe UI"><div style="font-size:21px;color:#9ad8be">TradeBridge &nbsp; / &nbsp; '+escape(sub)+'</div><h1 style="font-weight:600;margin:14px 0 32px;letter-spacing:-1px">'+escape(title)+'</h1><pre style="font:21px/1.38 Consolas;white-space:pre-wrap;overflow-wrap:anywhere;margin:0;color:#e0f1eb">'+escape(lines)+'</pre></body></html>'
 await p.goto('data:text/html;charset=utf-8,'+encodeURIComponent(body))
 await p.evaluate(()=>{let e=document.querySelector('pre');while(e.getBoundingClientRect().bottom>680&&parseFloat(getComputedStyle(e).fontSize)>15)e.style.fontSize=(parseFloat(getComputedStyle(e).fontSize)-.5)+'px'})
 await snap('code-'+Math.round((Date.now()-start)/1000))
}
async function login(i){
 if(!p.url().includes('/login'))await nav('/login')
 await $('input[type=email]').fill(creds[i].email)
 await $('input[type=password]').fill(creds[i].password)
 await sleep(450)
 await click($('form button.primary'))
 await p.waitForURL(base+(i===2?'/admin':'/'))
 await awaitUI()
}
async function leave(){await click($('.bar button.icon'));await p.waitForURL(base+'/login')}
async function chat(number,name,question){
 if(await $('.bubble').count())await click($('.bubble'))
 const count=await $('.question').count()
 if(question){await $('.chat form input').fill(question);await click($('.chat form button'))}
 else await click($('.chat .prompt').nth(number))
 await $('.question').nth(count).waitFor()
 await $('.chat .conversation > div').last().locator('.answer,[role=alert]').waitFor({timeout:25000})
 await sleep(600);await snap(name)
 console.log(name,(await $('.chat .conversation > div').last().innerText()).slice(0,140))
}
const cfg='http://127.0.0.1:8848/nacos/v1/cs/configs?dataId=tradebridge.properties&group=TRADEBRIDGE'
const original=await(await fetch(cfg)).text()
async function publish(content){
 const result=await fetch(cfg,{method:'POST',body:new URLSearchParams({content})})
 if(await result.text()!=='true')throw Error('Config publish failed')
}
let changed=false
try{
 await nav('/');await $('.showcase').waitFor();await sleep(550);writeFileSync(work+'trim',String((Date.now()-start)/1000));start=Date.now();await at(0,"TradeBridge sells study and office supplies in English and Chinese.","TradeBridge 提供中英文办公及学习用品购物服务。")
 await $('.card').first().waitFor()
 await snap('storefront')
 await sleep(3100);await click($('.carousel .disc').last());await sleep(2320);await click($('.carousel .disc').last())
 await at(10,"The gateway routes requests to four business services.","网关将请求分发给四个业务服务。")
 await excerpt('TradeBridge','Architecture-Based Software Development',[
 'Vue 3    5173     Customer store and administration',
 '   │',
 'Spring Cloud Gateway    7000     JWT checks and request tracing',
 '   ├── Order       8091     OpenFeign calls User and Product',
 '   ├── User        8071, 8072     Shared account database',
 '   ├── Product     8081     Inventory and Redis cache',
 '   └── Assistant   8092     Read-only tools and Gemini',
 '',
 'Nacos 2.2.1    8848     Service discovery and live configuration',
 'H2 TCP         9092     Four separate logical databases',
 'Redis          6379     Product details by language'].join('\n'))
 await at(20,"The startup checks confirm that the gateway and both user instances are ready.","启动检查确认网关和两个用户实例均已就绪。")
 await excerpt('Startup checks','Windows PowerShell',read('../../04_TESTING_AND_VERIFICATION/reproduction.log').split('\n').slice(-12).join('\n'))
 await at(28,"The Nacos service list shows two healthy User instances.","Nacos 显示各服务的健康实例，其中用户服务有两个实例。")
 const reg=readFileSync('../../05_SCREENSHOTS_AND_EVIDENCE/Nacos.png').toString('base64')
 await p.goto('data:text/html;charset=utf-8,'+encodeURIComponent('<body style="margin:0"><img style="width:100%;height:100%;object-fit:contain" src="data:image/png;base64,'+reg+'"></body>'))
 await snap('Nacos')
 await at(40,"Mina Chen signs in and opens New arrivals.","顾客登录演示账户并浏览新品。")
 await nav('/login');await snap('login');await sleep(800);await login(3);await sleep(700);await click($('nav a[href="/new"]'));await sleep(700);await snap('arrivals');await click($('.card .save').first());await $('.photo').first().hover()
 await at(49,"The catalogue supports search, categories and stock checks.","顾客可以搜索商品、按类别筛选并查看库存。")
 await click($('nav a[href="/"]'));await click($('.showcase .more'));await sleep(1300);await click(b('Writing'));await sleep(650);await snap('writing')
 await at(57,"The product page shows the current price in CNY.","商品详情页显示当前人民币价格。")
 await click($('.card a').first());await $('.detail').waitFor();await sleep(800);await snap('product-en');await p.mouse.wheel(0,115)
 await at(64,"The cart records quantities against the signed-in account.","购物车将商品数量保存到当前账户。")
 await click(b('Add to cart'));await click($('.bag'));await snap('cart-en')
 await at(71,"Checkout uses an address that belongs to this customer.","结算时，系统校验收货地址是否属于当前顾客。")
 await click(b('Checkout'));await snap('checkout-en')
 await at(78,"Order calls User and Product, reserves inventory and returns the total.","订单服务调用用户和商品服务，预留库存并返回总价。")
 await click(b('Place order'));await b('Pay now (simulation)').waitFor()
 const order=p.url().split('/').pop()
 await sleep(1900);await snap('order-en');await p.mouse.wheel(0,300)
 await at(87,"Simulated payment moves the order to Paid.","模拟支付后，订单变为已付款。")
 await click(b('Pay now (simulation)'));await $('.PAID').waitFor();await sleep(1600);await snap('paid')
 await at(94,"The administrator reviews sales and opens the customer directory.","管理员查看销售额、待发货订单和顾客账户。")
 await leave();await login(2);await snap('admin-en');await sleep(2300);await click($('a[href="/admin/customers"]'));await snap('customers')
 await at(104,"Only a paid order can move to Shipped. Dispatch is simulated.","只有已付款订单才能模拟发货。")
 await nav('/admin/orders');const card=$('.order').filter({hasText:order});await sleep(2200);await click(card.locator('button.primary'))
 await card.locator('.SHIPPED').waitFor();await snap('dispatch-en')
 await at(114,"The customer opens the shipped order and confirms receipt.","顾客打开本人的订单并确认收货。")
 await leave();await login(3);await nav('/orders/'+order);await sleep(1400);await click(b('Confirm receipt'));await $('.COMPLETED').waitFor();await sleep(1800);await snap('complete-en')
 await at(124,"A separate order demonstrates cancellation before payment.","另一笔订单用于演示付款前取消。")
 await nav('/product/2');await sleep(700);await click(b('Add to cart'));await click($('.bag'));await click(b('Checkout'));await click(b('Place order'))
 await at(135,"Cancellation releases the reservation exactly once.","取消订单时，预留库存只释放一次。")
 p.once('dialog',d=>d.accept());await click(b('Cancel order'));await $('.CANCELLED').waitFor();await sleep(2000);await snap('cancelled');writeFileSync(work+'orders.json',JSON.stringify([order,p.url().split('/').pop()]))
 await at(142,"The administrator can inspect the service controls.","管理员可以查看服务治理功能。")
 await leave();await login(2);await nav('/admin/services')
 await at(150,"The gateway returns HTTP 401 for an order request without a login.","经 7000 端口匿名访问订单接口会返回 401。")
 await click(b('Test without a login'));await snap('gateway')
 await at(161,"The preflight succeeds. A customer cannot open the admin route or another order.","预检通过，顾客无权访问管理接口或他人订单。")
 await excerpt('Gateway access checks','Recorded integration checks / 5b3321c',evidence('governance').split('\n').slice(0,3).join('\n')+'\n\n'+evidence('extended'))
 await at(173,"OpenFeign sends requests to both User instances.","OpenFeign 通过服务发现调用两个用户实例。")
 await nav('/admin/services');await click(b('Test without a login'));await click(b('Send requests'));await snap('balance')
 await at(186,"The responses identify the two instances on ports 8071 and 8072.","每次请求显示实际响应的服务端口。")
 await click(b('Send requests'))
 await at(196,"Controlled failures trigger fallback and then open the circuit.","受控故障先触发降级，随后触发熔断。")
 await click(b('Simulate failures'));await p.mouse.wheel(0,440);await sleep(450);await snap('sentinel-open')
 await at(207,"A new request succeeds after the five-second recovery window.","五秒恢复窗口结束后，新请求成功。")
 await click(b('Check recovery'));await p.mouse.wheel(0,120);await snap('sentinel-recovery')
 await at(217,"The checkout burst test also reached the Sentinel block handler.","结算突发请求测试也触发了 Sentinel 限流处理。")
 await excerpt('Checkout rate limit','Sentinel test T08',evidence('governance').split('\n').slice(3,12).join('\n'))
 await at(228,"Two product reads show how the cache counters change.","连续查询同一商品两次，观察缓存未命中和命中。")
 await nav('/admin/services');await click(b('Read product twice'));await p.mouse.wheel(0,365);await sleep(400);await snap('redis')
 await at(240,"An inventory edit invalidates the English and Chinese entries.","修改库存后，中英文缓存同时失效。")
 await excerpt('Redis cache','Integration results T09',evidence('governance').split('\n').filter(x=>x.startsWith('T09')).join('\n')+'\n\n'+read('scripts/governance.mjs').split('let before=')[1].split("log('T09")[0].split('\n').slice(1).join('\n'))
 await at(250,"The order service reads its checkout limit from Nacos.","订单服务从 Nacos 读取结算数量上限。")
 await nav('/admin/services');await click(b('Test without a login'));await click(b('Send requests'));await click(b('Read product twice'));await p.mouse.wheel(0,600);await sleep(500);await snap('config-before')
 await at(260,"Nacos publishes the campus notice and lowers the checkout limit to 12.","发布新的商店公告，并调低结算数量上限。")
 if(original.trim().replaceAll('\r','')!==read('infra/tradebridge.properties'))throw Error('Store config unexpected');changed=true;await publish('store.notice=Campus edition\ncheckout.maxItems=12\ncheckout.expirySeconds=1800')
 await excerpt('Nacos Config','TRADEBRIDGE / tradebridge.properties',await(await fetch(cfg)).text())
 await at(270,"The limit falls to 12 while the server start time stays the same.","配置值已更新，服务器启动时间保持不变。")
 await nav('/admin/services');await p.mouse.wheel(0,800)
 await snap('config-live')
 await at(280,"The limit returns to 40 on the same running instance.","恢复原始上限并刷新同一运行实例。")
 await publish(original);changed=false;await sleep(2500);await click(b('Refresh'));await p.mouse.wheel(0,500);await sleep(400);await snap('governance',true)
 await at(289,"The customer can change language without changing the cart.","切换语言时，购物车保持不变。")
 await leave();await login(3);await nav('/product/3');await click(b('Add to cart'));await click($('.bag'))
 await at(298,"Simplified Chinese keeps the same item, quantity and price.","切换为简体中文后，商品、数量和人民币价格不变。")
 await $('.language select').selectOption('zh-CN');await sleep(1600);await p.reload();await $('.line').first().waitFor();await snap('cart-switch')
 await at(307,"The assistant compares two headphones and a mouse using product records.","顾客助手根据商品资料进行对比，并标注信息来源。")
 await chat(0,'chat-customer');await $('.chat').screenshot({path:dest+'chat-inset.png'})
 await at(321,"The assistant only reads orders belonging to this account.","助手仅读取当前账户本人的订单。")
 await chat(1,'chat-order')
 await at(331,"A customer request for private store figures is refused.","顾客无权查看商店内部销售数据。")
 await chat(0,'chat-denied','查看销售汇总')
 await sleep(2000);await click($('.chatTitle button'));await $('.language select').selectOption('en');await sleep(500);await click($('.line button.icon'));await leave();await login(2)
 await at(341,"The admin assistant uses sales totals calculated by the order service.","管理助手使用订单服务计算的销售额。")
 await chat(0,'chat-admin')
 await at(352,"The assistant marks its bilingual product description for human review.","双语商品文案仅为草稿，须由管理员审核。")
 await chat(2,'chat-draft')
 await at(362,"A simulated timeout returns a clearly labelled FAQ answer.","模拟模型超时后，助手明确标注仅提供常见问题答案。")
 await $('.chat input[type=checkbox]').check();await chat(0,'chat-fallback','How do I cancel an order?')
 const java=(mod,file)=>read('service-'+mod+'/src/main/java/shop/'+mod+'/'+file+'.java')
 const slice=(s,a,b)=>s.substring(s.indexOf(a),s.indexOf(b,s.indexOf(a))).trim().split('\n').map(l=>l.replace(/^        /,'')).join('\n')
 const app=java('order','OrderApplicationService'),cat=java('product','Catalogue')
 await at(370,"The order service checks the request key before calling either provider.","订单服务在调用提供者之前先检查幂等键。")
 await excerpt('OrderApplicationService.placeOrder','service-order',slice(app,'var existing=','}catch(feign.'))
 await at(385,"UserClient verifies the address. ProductClient reserves items by order ID.","用户客户端校验地址，商品客户端按订单编号预留库存。")
 await excerpt('UserClient and ProductClient','OpenFeign',java('order','UserClient').split('@FeignClient')[1].split('public interface')[1]+'\n\n'+java('order','ProductClient').slice(java('order','ProductClient').indexOf('@FeignClient')))
 await at(397,"The product transaction locks stock rows and rejects insufficient quantities.","商品事务锁定库存记录，库存不足时拒绝请求。")
 await excerpt('Catalogue.reserve','service-product',slice(cat,'var rows=query','lines.add(')+'\n\n'+slice(cat,'if(db.update("update reservation','}else if(status'))
 await at(409,"Recovery revisits interrupted reservations and retries pending releases.","定时任务检查中断的预留记录并重试释放库存。")
 await excerpt('OrderApplicationService.reconcile','service-order',app.slice(app.indexOf('@Scheduled')).trim())
 await at(420,"The gateway handles preflight before it verifies the bearer token.","网关先处理预检请求，再验证令牌。")
 await excerpt('Gateway authentication','api-gateway',slice(read('api-gateway/src/main/java/shop/gateway/Routes.java'),'var r=exchange','}catch(Problem'))
 await at(431,"The block handler and fallback return errors without confirming an order.","限流与降级处理返回错误，不会误报下单成功。")
 await excerpt('Sentinel handlers','service-order',app.split('\n').filter(l=>l.includes('@SentinelResource')||l.includes('Result blocked')||l.includes('Result fallback')).join('\n\n')+'\n\n'+evidence('governance').split('\n').find(l=>l.startsWith('T08')))
 await at(440,"One PowerShell command builds the project and checks each service.","一条 PowerShell 命令即可构建项目并检查各服务。")
 await excerpt('Starting TradeBridge','README.md',read('README.md').split('## Run on Windows 11')[1].split('Open [the store]')[0].replaceAll(String.fromCharCode(96),'').trim())
 await at(450,"The tests cover the complete transaction, recovery and both interface languages.","测试覆盖完整交易、故障恢复和两种界面语言。")
 await excerpt('Acceptance test results','Integration tests / 5b3321c',[...evidence('business').split('\n').filter(x=>x.includes('PASS')),...evidence('qa').split('\n').filter(x=>x.includes('PASS')),...evidence('assistant').split('\n').filter(x=>x.includes('PASS'))].join('\n\n'))
 await at(461,"Mohamed Amine Rostom directed the project. AI assisted implementation and testing.","Mohamed Amine Rostom 确定项目方向，AI 辅助实现和测试。")
 await nav('/admin');await $('.stats').waitFor();await sleep(2400);await leave();await nav('/')
 await at(471,"End","结束")
}catch(e){console.log('Stopped at',p.url().slice(0,70),e.message.slice(0,300));await p.screenshot({path:work+'record-error.png'});process.exitCode=1}
finally{if(changed)await publish(original);await context.close();await pageVideo.saveAs(work+'screen.webm');await browser.close()}
