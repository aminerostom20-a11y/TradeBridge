<script setup lang="ts">
import {useRoute} from 'vue-router'
import {ref,onMounted,computed} from 'vue'
import {Plus,RefreshCw,Trash2} from 'lucide-vue-next'
import {categories,useStore,t,local,image,fallback,money,type Product} from './store'
const s=useStore(),dashboard=useRoute().path==='/admin',summary=ref<any>(),edit=ref<Product>(),search=ref('')
const imageOptions=computed(()=>[...new Map(s.products.map(p=>[p.image,p])).values()])
const quantities=ref<Record<number,number>>({})
const empty={id:0,en:'',zh:'',description:'',chinese:'',image:'6-2',price:1,stock:1,category:'tech',active:true}
const filtered=computed(()=>s.products.filter(x=>(x.en+x.zh).toLowerCase().includes(search.value.toLowerCase())))
async function load(){
 if(dashboard)summary.value=await s.request('/admin/summary')
 else {await s.catalog();s.products.forEach(p=>quantities.value[p.id]=p.stock)}
}
onMounted(()=>s.run(load))
function save(){
 const p=edit.value!
 s.run(async()=>{await s.request('/admin/products',p.id?'PUT':'POST',p);edit.value=undefined;await load();s.notify()})
}
function stock(p:Product){
 const n=quantities.value[p.id]
 if(!Number.isInteger(n)||n<0){s.error='invalid';return}
 if(confirm(t('confirmStock')+' '+n+'?'))s.run(async()=>{await s.request('/admin/stock/'+p.id,'PUT',{stock:n});await load();s.notify()})
}
function hide(id:number){if(confirm(t('confirmHide')))s.run(async()=>{await s.request('/admin/products?id='+id,'DELETE');await load();s.notify()})}
</script>
<template>
<div class="row heading"><h1>{{dashboard?$t('admin'):$t('inventory')}}</h1>
<div class="tools"><button class="secondary" @click="s.run(load)"><RefreshCw :size="16"/>{{$t('refresh')}}</button>
<button class="primary" v-if="!dashboard" @click="edit={...empty}"><Plus :size="16"/>{{$t('productNew')}}</button></div></div>
<template v-if="dashboard&&summary">
<p>{{$t('data')}} · {{$t('sim')}}</p>
<div class="stats"><RouterLink v-for="k in ['sales','orders','awaiting']" :key="k" to="/admin/orders" class="panel"><span>{{$t(k)}}</span><h2>{{k==='sales'?money(summary[k]):summary[k]}}</h2></RouterLink></div>
<section class="panel"><div class="row"><div><h2>{{$t('low')}}</h2><p>{{$t('lowNote')}}</p></div><RouterLink class="link" to="/admin/catalogue">{{$t('manage')}}</RouterLink></div>
<div class="line" v-for="p in summary.lowStock" :key="p.id"><img :src="image(p.image)" :alt="local(p)" @error="fallback"><strong class="grow">{{local(p)}}</strong><span class="badge CREATED">{{p.stock}} {{$t('left')}}</span></div>
<p v-if="!summary.lowStock.length">{{$t('empty')}}</p></section></template>
<template v-else-if="!dashboard">
<input class="search" type="search" :aria-label="$t('search')" v-model="search" :placeholder="$t('search')">
<div class="panel inventory">
<div v-for="p in filtered" :key="p.id" class="line">
<img :src="image(p.image)" @error="fallback" :alt="local(p)"><div class="grow"><h3>{{local(p)}}</h3>{{money(p.price)}} · {{$t(p.active?'active':'inactive')}}</div>
<form @submit.prevent="stock(p)" class="tools"><label>{{$t('available')}}<input type="number" min="0" max="999999" required v-model.number="quantities[p.id]"></label>
<button class="secondary" :disabled="!!s.pending||quantities[p.id]===p.stock">{{$t('submit')}}</button></form>
<button class="link" @click="edit={...p}">{{$t('edit')}}</button><button class="icon" v-if="p.active" :aria-label="$t('remove')" @click="hide(p.id)"><Trash2 :size="18"/></button></div>
<p v-if="!filtered.length&&!s.pending">{{$t('empty')}}</p></div>
<div v-if="edit" class="overlay" @click.self="edit=undefined" @keydown.esc="edit=undefined">
<form class="panel stack editor" role="dialog" aria-modal="true" @submit.prevent="save">
<div class="row"><h2>{{$t(edit.id?'editor':'productNew')}}</h2><button type="button" class="link" @click="edit=undefined">{{$t('close')}}</button></div>
<label>{{$t('name')}} · {{$t('en')}}<input required maxlength="80" v-model.trim="edit.en"></label>
<label>{{$t('name')}} · {{$t('zh')}}<input required maxlength="80" v-model.trim="edit.zh"></label>
<label>{{$t('desc')}} · {{$t('en')}}<textarea required maxlength="600" v-model.trim="edit.description"/></label>
<label>{{$t('desc')}} · {{$t('zh')}}<textarea required maxlength="600" v-model.trim="edit.chinese"/></label>
<div class="row"><label>{{$t('category')}}<select v-model="edit.category"><option v-for="c in categories" :key="c" :value="c">{{$t(c)}}</option></select></label>
<label>{{$t('price')}} (¥)<input type="number" min="0.01" step="0.01" max="999999" required v-model.number="edit.price"></label>
<label v-if="!edit.id">{{$t('available')}}<input type="number" min="0" required v-model.number="edit.stock"></label></div>
<label>{{$t('image')}}<select v-model="edit.image"><option v-for="p in imageOptions" :key="p.image" :value="p.image">{{local(p)}}</option></select></label>
<label class="tools"><input type="checkbox" v-model="edit.active">{{$t('active')}}</label>
<p role="alert" v-if="s.error">{{$t(s.error)}}</p><button class="primary" :disabled="!!s.pending">{{$t('submit')}}</button>
</form></div></template></template>
