<script setup lang="ts">
import {ref,onMounted} from 'vue'
import {useRoute} from 'vue-router'
import {RefreshCw} from 'lucide-vue-next'
import {useStore,money,local,image,fallback,date} from './store'
import OrderStatus from './components/OrderStatus.vue'
const s=useStore(),id=useRoute().params.id
const rows=ref<any[]>([]),opened=ref<string>(String(id||''))
const path=(s.admin?'/admin':'')+'/orders'
async function refresh(){rows.value=id?[await s.request(path+'/'+id)]:await s.request(path)}
onMounted(()=>s.run(refresh))
function action(order:string,verb:string){
 if(verb==='cancel'&&!confirm(t('confirmCancel')))return
 s.run(async()=>{await s.request(path+'/'+order+'/'+verb,'POST');await refresh();await s.catalog();s.notify()})
}
import {t} from './store'
</script>
<template><div class="row heading"><h1>{{id?$t('details'):$t('orders')}}</h1>
<div class="tools"><RouterLink v-if="id" class="link" to="/orders">{{$t('history')}}</RouterLink><button class="secondary" @click="s.run(refresh)"><RefreshCw :size="16"/>{{$t('refresh')}}</button></div></div>
<p>{{$t('sim')}}</p>
<div class="empty" v-if="!rows.length&&!s.pending">{{$t('noOrders')}}</div>
<section class="panel order" v-for="r in rows" :key="r.orderId">
<div class="row"><div class="grow"><b>{{r.customer.name}} · {{date(r.created)}}</b><small>{{r.orderId}}</small></div><OrderStatus :status="r.status"/><strong>{{money(r.total)}}</strong>
<RouterLink v-if="!id&&!s.admin" class="link" :to="'/orders/'+r.orderId">{{$t('view')}}</RouterLink>
<button v-if="s.admin" class="link" @click="opened=opened===r.orderId?'':r.orderId">{{opened===r.orderId?$t('close'):$t('view')}}</button>
<button v-if="s.admin&&r.status==='PAID'" :disabled="!!s.pending" class="primary" @click="action(r.orderId,'dispatch')">{{$t('ship')}}</button></div>
<template v-if="opened===r.orderId">
<p>{{$t('address')}} · {{r.customer.address}}</p>
<div class="line" v-for="line in r.items" :key="line.productId"><img :src="image(line.image)" @error="fallback" :alt="local(line)"><div class="grow"><h3>{{local(line)}}</h3>{{line.quantity}} × {{money(line.unitPrice)}}</div><strong>{{money(line.lineTotal)}}</strong></div>
<div class="row"><span>{{$t('total')}}</span><h2>{{money(r.total)}} {{r.currency}}</h2></div>
<p>{{r.history.map((k:string)=>$t(k)).join(' → ')}}</p>
<template v-if="!s.admin&&r.status==='CREATED'"><p>{{$t('expires')}} · {{date(r.expires)}}</p><div class="row"><button class="secondary" :disabled="!!s.pending" @click="action(r.orderId,'cancel')">{{$t('cancelOrder')}}</button><button class="primary" :disabled="!!s.pending" @click="action(r.orderId,'mock-payment')">{{$t('pay')}}</button></div></template>
<button v-if="!s.admin&&r.status==='SHIPPED'" :disabled="!!s.pending" class="primary" @click="action(r.orderId,'confirm-receipt')">{{$t('received')}}</button>
</template></section></template>
