import {api,version,login,assert,product,log} from './client.mjs'
log(new Date().toISOString(),version)
const a=await login(0),m=await login(2)
const person=(await api('/me',a)).data
await api('/me',a,{name:'Amira R.'},200,'PUT')
await api('/me',a,{name:person.name},200,'PUT')
const address=(await api('/me/addresses',a)).data[0]
await api('/me/addresses',a,{id:2,detail:'Should not change'},404,'PUT')
await api('/me/addresses',a,address,200,'PUT')
const fixture=await product(1)
const copy={...fixture,id:0,en:'Sample set',zh:'示例套装'}
await api('/admin/products',m,{...copy,price:-1},400)
const item=(await api('/admin/products',m,copy)).data.at(-1)
await api('/admin/products',m,{...item,price:114},200,'PUT')
assert.equal((await product(item.id)).price,114)
await api('/admin/products?id='+item.id,m,null,200,'DELETE')
await api('/products/'+item.id,null,null,404)
await api('/cart/items',a,{productId:11,quantity:2},200,'PUT')
assert.equal((await api('/cart/items?productId=11',a,null,200,'DELETE')).data.length,0)
await api('/admin/summary',m)
log('PASS profile edits, address isolation, inventory CRUD, validation, cart mutation and admin summary')
