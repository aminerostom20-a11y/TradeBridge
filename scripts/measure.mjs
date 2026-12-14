import {api,checkout,log,assert,version,login,product,sleep} from './client.mjs'
import {randomBytes} from 'node:crypto'
log('Engineering measurements on localhost',version,new Date().toISOString())
const users=[]
for(let i=0;i<20;i++){
 const account={name:'Load test '+i,email:'bench-'+crypto.randomUUID()+'@example.test',password:randomBytes(14).toString('hex')}
 await api('/auth/register',null,account)
 const token=(await api('/auth/login',null,account)).data.token
 const address=(await api('/me/addresses',token,{detail:'Demo campus '+i})).data[0].id
 users.push({token,address})
}
const stock=(await product(10)).stock
const orders=await Promise.all(users.map(u=>checkout(u.token,10,1,undefined,false,0,u.address)))
const times=orders.map(o=>o.ms).sort((a,b)=>a-b)
log('Checkout 20 distinct authenticated customers, one request each',times)
log('HTTP statuses',orders.map(o=>o.http),'P95 ms nearest rank',times[18])
const details=[]
for(const [i,r] of orders.entries()){
 if(r.http!==200)continue
 const route='/orders/'+r.data.orderId
 details.push((await api(route,users[i].token)).ms)
 await api(route+'/cancel',users[i].token,{})
}
assert.equal((await product(10)).stock,stock)
log('Aggregate detail sequential ms',details,'mean ms',(details.reduce((a,b)=>a+b,0)/details.length).toFixed(2))
assert.equal(details.length,20)
