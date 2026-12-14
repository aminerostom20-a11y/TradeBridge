import {readFileSync} from 'node:fs'
import {execFileSync} from 'node:child_process'
import assert from 'node:assert/strict'
export const base='http://127.0.0.1:7000/api'
export const version=execFileSync('git',['rev-parse','--short','HEAD'],{encoding:'utf8'}).trim()
export const creds=readFileSync('../../00_PROJECT_DOCUMENTS/Demo-credentials.txt','utf8').trim().split(/\r?\n/).slice(1).map(row=>{const [email,password]=row.split(' ');return {email,password}})
export const sleep=ms=>new Promise(r=>setTimeout(r,ms))
export async function api(path,token,body,status=200,method=body?'POST':'GET',headers={}){
 const start=performance.now()
 const r=await fetch(base+path,{method,headers:{...(token?{Authorization:'Bearer '+token}:{}),'Content-Type':'application/json',...headers},body:body?JSON.stringify(body):undefined,signal:AbortSignal.timeout(20000)})
 const raw=await r.text()
 let j
 try{j=JSON.parse(raw)}catch{j={code:'not JSON'}}
 const ms=Math.round((performance.now()-start)*100)/100
 if(status && ![status].flat().includes(r.status))throw new Error(method+' '+path+' expected '+status+' got '+r.status+' code '+j.code+' trace '+j.traceId)
 if(r.status===200)assert.equal(j.code,0)
 return {...j,http:r.status,ms}
}
export async function login(i){return (await api('/auth/login',null,creds[i])).data.token}
export function checkout(a,id=1,q=1,key=crypto.randomUUID(),interrupt=false,status=200,addressId=1){
 return api('/orders',a,{items:[{productId:id,quantity:q}],addressId,interrupt},status,'POST',{'Idempotency-Key':key})
}
export const product=async id=>(await api('/products/'+id)).data
export const log=(...args)=>console.log(...args)
export {assert}
