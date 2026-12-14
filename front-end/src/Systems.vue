<script setup lang="ts">
import {ref,onMounted} from 'vue'
import {useStore,date} from './store'
import axios from 'axios'
const s=useStore(),ports=ref<number[]>([]),circuits=ref<any[]>([]),cache=ref<any[]>([]),status=ref(0),configs=ref<any[]>([])
async function lb(){ports.value=[];for(let i=0;i<6;i++)ports.value.push((await s.request('/demo/lb')).port)}
async function protection(fail:boolean){
 if(fail)circuits.value=[]
 for(let i=0;i<(fail?5:1);i++)circuits.value.push(await s.request('/demo/protection?fail='+fail))
}
async function hit(){
 cache.value=[await s.request('/demo/cache')]
 for(let i=0;i<2;i++){await s.request('/products/1?locale=en');cache.value.push(await s.request('/demo/cache'))}
}
async function refresh(){configs.value=[...configs.value.slice(-1),await s.request('/store')]}
async function auth(){const r=await axios.get('http://127.0.0.1:7000/api/orders',{validateStatus:()=>true});status.value=r.status}
onMounted(()=>s.run(refresh))
</script>
<template>
<div class="heading"><h1>{{$t('systems')}}</h1></div>
<div class="systems">
<section class="panel stack"><h3>Gateway · {{$t('control')}}</h3><code>GET :7000/api/orders</code><b v-if="status">{{status}} · {{$t('unauth')}}</b><button class="secondary" @click="s.run(auth)">{{$t('testAuth')}}</button></section>
<section class="panel stack"><h3>{{$t('instance')}}</h3><code>Order → OpenFeign → User</code>
<div class="tools"><span v-for="(port,i) in ports" :key="i" class="badge" :class="{CREATED:port===8072}">{{port}}</span></div>
<button class="secondary" :disabled="!!s.pending" @click="s.run(lb)">{{$t('probe')}}</button></section>
<section class="panel stack"><h3>Sentinel · {{$t('circuit')}}</h3>
<div class="tools"><button class="secondary" :disabled="!!s.pending" @click="s.run(()=>protection(true))">{{$t('simulate')}}</button><button class="link" @click="s.run(()=>protection(false))">{{$t('recover')}}</button></div>
<small>{{$t('recovery')}}</small>
<div v-for="(r,i) in circuits" class="row" :key="i"><span>{{i+1}}</span><b>{{$t(r.flow)}}</b><span class="badge" :class="{CREATED:r.circuit!=='HEALTHY'}">{{$t(r.circuit)}}</span></div></section>
<section class="panel stack"><h3>Redis · {{$t('cache')}}</h3><button class="secondary" @click="s.run(hit)">{{$t('cacheTest')}}</button>
<table v-if="cache.length"><thead><tr><th v-for="k in ['reads','misses','hits']">{{$t(k)}}</th></tr></thead><tbody><tr v-for="r in cache"><td v-for="k in ['reads','misses','hits']">{{r[k]}}</td></tr></tbody></table></section>
<section class="panel stack config"><div class="row"><h3>Nacos · {{$t('config')}}</h3><button class="link" @click="s.run(refresh)">{{$t('refresh')}}</button></div>
<code>TRADEBRIDGE / tradebridge.properties</code>
<div class="row" v-for="r in configs"><p>{{$t('notice')}} <b>{{r.notice}}</b></p><span>{{$t('maxItems')}} <b>{{r.maxItems}}</b></span><span>{{$t('expiry')}} <b>{{r.expirySeconds}}</b></span><small>{{$t('started')}} {{date(r.started)}}</small></div></section>
</div></template>
