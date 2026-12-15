<script setup lang="ts">
import {computed,ref,onMounted,watch} from 'vue'
import {useRoute,useRouter} from 'vue-router'
import {vTilt} from './tilt'
import Showcase from './components/Showcase.vue'
import {Search,ArrowDownUp,ArrowLeft,ShoppingBag} from 'lucide-vue-next'
import {useStore,local,money,image,fallback,categories,type Product} from './store'
import ProductCard from './components/ProductCard.vue'
import {useI18n} from 'vue-i18n'
const {locale}=useI18n()
const s=useStore(),route=useRoute(),router=useRouter()
const category=ref('all'),search=ref(''),page=ref(1),qty=ref(1),detail=ref<Product>()
const newIn=route.path==='/new',favorites=route.path==='/saved'
const sort=ref('defaultSort'),inStock=ref(false)
const highlights=['nova-c5-7','nova-n14-0','nova-c7-6','nova-c17-1','nova-c1-0','nova-c10-1','nova-c3-6','nova-c8-6']
function rank(p:Product){
 const i=highlights.indexOf(p.image)
 return i>=0?i:p.image.startsWith('nova-')?100:200
}
const results=computed(()=>{
 const term=search.value.trim().toLowerCase()
 const items=s.products.filter(p=>p.active&&(!inStock.value||p.stock>0)&&(!newIn||p.image.startsWith('nova-'))
  &&(!favorites||s.saved.includes(p.id))&&(category.value==='all'||p.category===category.value)
  &&[p.en,p.zh,p.description,p.chinese].join(' ').toLowerCase().includes(term))
 return items.sort((a,b)=>sort.value==='lowest'?a.price-b.price:sort.value==='highest'?b.price-a.price:
  category.value==='writing'?a.id-b.id:rank(a)-rank(b))
})
const related=computed(()=>s.products.filter(p=>p.id!==detail.value?.id&&p.stock>0&&p.category===detail.value?.category).slice(0,4))
const pageSize=12
watch([search,category,sort,inStock],()=>page.value=1)
watch(results,()=>page.value=Math.min(page.value,Math.max(1,Math.ceil(results.value.length/pageSize))))
const jump=()=>document.getElementById('collection')?.scrollIntoView({behavior:matchMedia('(prefers-reduced-motion: reduce)').matches?'instant':'smooth'})
function clear(){search.value='';category.value='all';inStock.value=false}
function open(){if(route.params.id)s.run(async()=>{detail.value=await s.request('/products/'+route.params.id+'?locale='+locale.value)})}
onMounted(open);watch(locale,open)
function add(p:Product,amount=1){
 if(!s.user)return router.push('/login?to=/product/'+p.id)
 s.run(async()=>{
 const n=(s.cart.find(c=>c.productId===p.id)?.quantity||0)+amount
 if(n>p.stock)throw Error('insufficient')
 if(!Number.isInteger(n)||amount<1)throw Error('invalid')
 await s.change(p.id,n);s.notify('added')
 })
}
</script>
<template>
<template v-if="!route.params.id">
<Showcase v-if="!favorites&&!newIn" @browse="jump"/>
<section id="collection">
<div class="row catalog-top">
 <h2>{{$t(favorites?'favorites':newIn?'newIn':'collection')}} <sup>{{results.length}}</sup></h2>
 <div class="catalog-tools">
  <label class="search"><Search :size="19"/><input v-model="search" type="search" :aria-label="$t('search')" :placeholder="$t('search')"></label>
  <label class="sort"><ArrowDownUp :size="16"/><select v-model="sort" :aria-label="$t('sorted')"><option v-for="o in ['defaultSort','lowest','highest']" :key="o" :value="o">{{$t(o)}}</option></select></label>
 </div>
</div>
<div class="row filter-bar">
 <div class="chips"><button v-for="c in ['all',...categories]" :key="c" :aria-pressed="category===c" @click="category=c">{{$t(c)}}</button></div>
 <label class="stock-only"><input type="checkbox" v-model="inStock">{{$t('onlyStock')}}</label>
</div>
<div class="grid" :key="[category,page,sort].join('-')">
 <ProductCard v-for="p in results.slice((page-1)*pageSize,page*pageSize)" :key="p.id" :p="p" @add="add(p)"/>
</div>
<div v-if="!results.length&&!s.pending" class="empty">
 <template v-if="favorites&&!s.saved.length"><h3>{{$t('nothingSaved')}}</h3><RouterLink class="link" to="/">{{$t('goToShop')}}</RouterLink></template>
 <template v-else><h3>{{$t('empty')}}</h3><button class="link" @click="clear">{{$t('reset')}}</button></template>
</div>
<div class="pager" v-if="results.length>pageSize"><button :disabled="page===1" @click="page--;jump()">{{$t('prev')}}</button>{{page}} / {{Math.ceil(results.length/pageSize)}}<button :disabled="page*pageSize>=results.length" @click="page++;jump()">{{$t('next')}}</button></div>
</section>
</template>
<template v-else-if="detail">
<RouterLink class="back" to="/"><ArrowLeft :size="16"/>{{$t('back')}}</RouterLink>
<div class="split detail"><div class="detail-photo" v-tilt><img :class="{cut:detail.image.startsWith('nova-')}" :src="image(detail.image)"  @error="fallback" :alt="local(detail)"></div>
<div class="stack"><div class="eyebrow">{{$t(detail.category)}}</div><h1>{{local(detail)}}</h1><h2>{{money(detail.price)}}</h2><p>{{local(detail,true)}}</p>
<b>{{detail.stock?$t('stock')+' · '+detail.stock:$t('out')}}</b>
<label>{{$t('qty')}}<input type="number" min="1" :max="detail.stock" v-model.number="qty"></label>
<button class="primary" :disabled="!detail.stock||!!s.pending" @click="add(detail,qty)"><ShoppingBag :size="18"/>{{$t('add')}}</button>
<RouterLink class="secondary" to="/cart">{{$t('viewCart')}}</RouterLink></div></div>
<section v-if="related.length" class="related"><h2>{{$t('related')}}</h2><div class="grid"><ProductCard v-for="p in related" :key="p.id" :p="p" @add="add(p)"/></div></section>
</template></template>
