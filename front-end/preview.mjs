import {chromium} from 'playwright'
const browser=await chromium.launch()
const page=await browser.newPage()
page.on('pageerror',e=>console.log(e.message))
page.on('requestfailed',r=>console.log(r.url(),r.failure()))
await page.goto('http://127.0.0.1:5173/',{waitUntil:'domcontentloaded',timeout:60000})
await page.waitForSelector('.card',{timeout:9000})
for(const width of [1440,375]){
 await page.setViewportSize({width,height:915})
 await page.screenshot({path:'.runtime/shop'+width+'.jpg',quality:86})
}
await browser.close()
