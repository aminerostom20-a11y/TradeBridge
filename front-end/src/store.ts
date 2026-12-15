import {defineStore} from 'pinia'
import {computed,ref} from 'vue'
import {createI18n} from 'vue-i18n'
import axios from 'axios'
import en from './locales/en.json'
import zh from './locales/zh-CN.json'

export const i18n=createI18n({legacy:false,locale:localStorage.lang==='zh-CN'?'zh-CN':'en',fallbackLocale:'en',messages:{en,'zh-CN':zh}})
export const categories=['tech','paper','writing','tools','everyday']
export type Product={id:number,en:string,zh:string,description:string,chinese:string,price:number,stock:number,image:string,category:string,active:boolean}
export const money=(n:number)=>'¥'+Number(n).toLocaleString(i18n.global.locale.value,{minimumFractionDigits:2,maximumFractionDigits:2})
export const date=(n:number)=>new Date(n).toLocaleString(i18n.global.locale.value,{dateStyle:'medium',timeStyle:'short'})
export const image=(name:string)=>'/assets/products/'+name+'.webp'
export function fallback(e:Event){
 const el=e.target as HTMLImageElement
 if(!el.src.endsWith('/fallback.svg'))el.src='/assets/fallback.svg'
}
export const t=(key:string)=>i18n.global.t(key)
export function local(p:any,desc=false){
 const [a,b]=desc?['description','chinese']:['en','zh']
 const primary=i18n.global.locale.value==='en'?a:b
 return p[primary]||t('source')+' · '+p[primary===a?b:a]
}
const errors:Record<number,string>={400:'invalid',401:'auth',403:'denied',404:'missing',409:'conflict',4101:'insufficient',4102:'duplicate',4103:'transition',4104:'processing',4105:'payFail',429:'busy',5105:'interrupted',500:'unavailable',503:'unavailable'}
const http=axios.create({baseURL:'http://127.0.0.1:7000/api',timeout:24000})
export const useStore=defineStore('store',()=>{
 const user=ref(JSON.parse(sessionStorage.account||'null')),admin=computed(()=>user.value?.role==='ADMIN')
 const products=ref<Product[]>([]),cart=ref<{productId:number,quantity:number}[]>([]),addresses=ref<any[]>([]),settings=ref<any>({})
 const count=computed(()=>cart.value.reduce((n,i)=>n+i.quantity,0))
 const owner=computed(()=>'tb.favorites.'+(user.value?.id||'guest'))
 const saved=ref<number[]>([])
 function loadSaved(){
  try{const a=JSON.parse(localStorage.getItem(owner.value)||'[]');saved.value=Array.isArray(a)?a:[]}
  catch{saved.value=[]}
 }
 function favorite(id:number){
  saved.value=saved.value.includes(id)?saved.value.filter(v=>v!==id):[...saved.value,id]
  localStorage.setItem(owner.value,JSON.stringify(saved.value))
 }
 loadSaved()
 const error=ref(''),toast=ref(''),pending=ref(0)
 let timer:number
 function notify(k='saved'){toast.value=k;clearTimeout(timer);timer=window.setTimeout(()=>toast.value='',2500)}
 function logout(){sessionStorage.clear();user.value=null;loadSaved();cart.value=[];addresses.value=[];products.value=[]}
 function remember(person:any){user.value=person;loadSaved();sessionStorage.account=JSON.stringify(person)}
 async function request(path:string,method='GET',data?:any,extra:Record<string,string>={}){
  const token=sessionStorage.token
  try{
   const res=await http.request({url:path,method,data,headers:{...extra,...(token?{Authorization:'Bearer '+token}:{})}})
   return res.data.data
  }catch(e:any){
   const code=e.response?.data?.code??e.response?.status
   if(code===401&&token)logout()
   throw new Error(path==='/auth/login'&&code===401?'wrong':!code?'network':errors[code]||'unavailable')
  }
 }
 async function run(task:()=>Promise<any>){
  pending.value++;error.value=''
  try{await task()}catch(e:any){error.value=Object.values(errors).concat(['wrong','network']).includes(e.message)?e.message:'unavailable'}
  finally{pending.value--}
 }
 async function catalog(){products.value=await request('/products?locale='+i18n.global.locale.value+'&all='+admin.value)}
 async function load(){
  await Promise.all([catalog(),request('/store').then(x=>settings.value=x),
   ...(user.value&&!admin.value?[request('/cart/items').then(x=>cart.value=x),request('/me/addresses').then(x=>addresses.value=x)]:[])])
 }
 async function change(productId:number,quantity:number){
  cart.value=quantity>0?await request('/cart/items','PUT',{productId,quantity}):await request('/cart/items?productId='+productId,'DELETE')
 }
 return {user,admin,saved,favorite,products,cart,addresses,count,error,toast,pending,settings,notify,logout,remember,request,run,catalog,load,change}
})
