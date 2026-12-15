import {api,login,assert} from './client.mjs'
const products=async()=>(await api('/products')).data
const all=await products()
const arrivals=all.filter(p=>p.image.startsWith('nova-'))
assert.equal(arrivals.length,16)
assert(arrivals.every(p=>p.en&&p.zh&&p.description&&p.chinese&&p.active&&p.stock>0&&p.price>0))
console.log('PASS bilingual arrivals',arrivals.length,'listed',all.length,'available',all.filter(p=>p.stock>0).length)
const clients=[]
for(let i=3;i<=12;i++){
 const token=await login(i)
 const [address]=(await api('/me/addresses',token)).data
 assert(address?.detail)
 clients.push({token,addressId:address.id})
}
assert.equal(new Set(clients.map(c=>c.addressId)).size,10)
const {token,addressId}=clients[0]
await api('/admin/customers',null,null,401)
await api('/admin/customers',token,null,403)
const people=(await api('/admin/customers',await login(2))).data
assert(people.filter(c=>!c.benchmark).length>=12)
for(const row of people)assert.deepEqual(Object.keys(row).sort(),['active','benchmark','created','id','name'])
console.log('PASS 10 new customer logins and addresses, admin-only directory with restricted fields')
if(process.argv.includes('--order')){
 // Run against local demo fixtures only. The order remains in history as cancelled.
 const cart=(await api('/cart/items',token)).data
 assert.equal(cart.length,0,'Use the first new demo account with an empty cart')
 const items=arrivals.map(p=>({productId:p.id,quantity:1}))
 const {data}=await api('/orders',token,{items,addressId},200,'POST',{'Idempotency-Key':crypto.randomUUID()})
 const path='/orders/'+data.orderId
 try{
  assert.equal(data.status,'CREATED')
  assert.equal(data.items.length,arrivals.length)
  assert.equal(data.total,arrivals.reduce((sum,p)=>sum+p.price,0))
  await api(path,clients[1].token,null,404)
  const held=await products()
  for(const p of arrivals)assert.equal(held.find(x=>x.id===p.id).stock,p.stock-1)
 }finally{await api(path+'/cancel',token,{})}
 assert.equal((await api(path,token)).data.status,'CANCELLED')
 const restored=await products()
 for(const p of arrivals)assert.equal(restored.find(x=>x.id===p.id).stock,p.stock)
 console.log('PASS checkout with all 16 items, order privacy, cancellation and stock restoration')
}
