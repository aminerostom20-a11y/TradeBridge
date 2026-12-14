<script setup lang="ts">
import {computed,ref,watchEffect,onMounted} from 'vue'
import {useRouter,useRoute} from 'vue-router'
import {useStore,money} from './store'
import CartItem from './components/CartItem.vue'
const s=useStore(),router=useRouter(),checkout=useRoute().path==='/checkout'
const selected=ref<number>(),submitting=ref(false)
watchEffect(()=>{if(!selected.value)selected.value=s.addresses[0]?.id})
onMounted(()=>s.run(s.catalog))
const lines=computed(()=>s.cart.map(c=>({...c,p:s.products.find(p=>p.id===c.productId)})))
const invalid=computed(()=>s.count>s.settings.maxItems||lines.value.some(c=>!c.p||c.quantity>c.p.stock))
const sum=computed(()=>lines.value.reduce((n,c)=>n+c.quantity*(c.p?.price||0),0))
async function place(){
 if(submitting.value)return
 submitting.value=true
 await s.run(async()=>{
 const payload={addressId:selected.value,items:s.cart},signature=JSON.stringify(payload)
 if(sessionStorage.request!==signature){sessionStorage.request=signature;sessionStorage.checkoutKey=crypto.randomUUID()}
 const r=await s.request('/orders','POST',payload,{'Idempotency-Key':sessionStorage.checkoutKey})
 delete sessionStorage.request;delete sessionStorage.checkoutKey
 s.cart=[];s.notify('placed');await router.push('/orders/'+r.orderId);await s.catalog()
 })
 if(s.error&&!['network','unavailable','processing'].includes(s.error))delete sessionStorage.request
 submitting.value=false
}
</script>
<template><div class="row heading"><h1>{{checkout?$t('review'):$t('cart')}}</h1><RouterLink class="link" to="/">{{$t('back')}}</RouterLink></div>
<div class="empty" v-if="!s.cart.length&&!s.pending">{{$t('emptyCart')}}</div>
<div v-else class="split wide">
<div class="panel"><CartItem v-for="c in lines" :key="c.productId" :id="c.productId" :p="c.p" :quantity="c.quantity" :editable="!checkout"/>
<div class="row" v-if="checkout"><RouterLink class="link" to="/cart">{{$t('edit')}}</RouterLink></div></div>
<div class="panel stack"><h2>{{$t('summary')}}</h2>
<template v-if="checkout"><label v-if="s.addresses.length">{{$t('address')}}<select v-model="selected"><option v-for="a in s.addresses" :value="a.id" :key="a.id">{{a.detail}}</option></select></label>
<RouterLink to="/profile" class="link">{{$t('addAddress')}}</RouterLink></template>
<div class="row"><span>{{$t('subtotal')}}</span><h3>{{money(sum)}}</h3></div>
<p>{{$t('sim')}}</p><p role="alert" v-if="s.count>s.settings.maxItems">{{$t('qty')}} ≤ {{s.settings.maxItems}}</p>
<button v-if="checkout" class="primary" :disabled="invalid||!selected||!!s.pending||submitting" @click="place">{{$t('place')}}</button>
<button v-else class="primary" :disabled="invalid||!!s.pending||!s.count" @click="router.push('/checkout')">{{$t('checkout')}}</button></div></div></template>
