<script setup lang="ts">
import {computed,ref,onMounted,watch} from 'vue'
import {useRoute,useRouter} from 'vue-router'
import {Search,ArrowRight,ArrowLeft,ChevronRight,ShoppingBag} from 'lucide-vue-next'
import {useStore,local,money,image,fallback,categories,type Product} from './store'
import ProductCard from './components/ProductCard.vue'
import {useI18n} from 'vue-i18n'
const {locale}=useI18n()
const s=useStore(),route=useRoute(),router=useRouter()
const category=ref('all'),search=ref(''),page=ref(1),qty=ref(1),detail=ref<Product>()
const results=computed(()=>[...s.products.slice(1),...s.products.slice(0,1)].filter(p=>(category.value==='all'||p.category===category.value)&&[p.en,p.zh,p.description,p.chinese].join(' ').toLowerCase().includes(search.value.trim().toLowerCase())))
watch([search,category],()=>page.value=1)
const jump=()=>document.getElementById('collection')?.scrollIntoView({behavior:'smooth'})
function open(){if(route.params.id)s.run(async()=>{detail.value=await s.request('/products/'+route.params.id+'?locale='+locale.value)})}
onMounted(open);watch(locale,open)
function add(p:Product){
 if(!s.user)return router.push('/login?to=/product/'+p.id)
 s.run(async()=>{
 const n=(s.cart.find(c=>c.productId===p.id)?.quantity||0)+qty.value
 if(n>p.stock)throw Error('insufficient')
 if(!Number.isInteger(n)||qty.value<1)throw Error('invalid')
 await s.change(p.id,n);s.notify('added')
 })
}
</script>
<template>
<template v-if="!route.params.id">
<section class="hero"><div>
<p class="eyebrow"><span></span>{{s.settings.notice&&s.settings.notice!=='TradeBridge'?s.settings.notice:$t('featured')}}</p>
<h1>{{$t('hero')}}<br><em>{{$t('hero2')}}</em></h1>
<p>{{$t('heroCopy')}}</p>
<button class="primary" @click="jump">{{$t('explore')}} <ArrowRight :size="18"/></button>
</div>
<RouterLink class="heroPhoto" to="/product/1"><img :src="image('6-2')" @error="fallback" :alt="s.products[0]?local(s.products[0]):$t('featured')"><span v-if="s.products[0]">{{local(s.products[0])}} <ChevronRight :size="16"/></span></RouterLink>
</section>
<section id="collection"><div class="row"><h2>{{$t('collection')}}</h2><label class="search"><Search :size="19"/><input v-model="search" type="search" :aria-label="$t('search')" :placeholder="$t('search')"></label></div>
<div class="chips"><button v-for="c in ['all',...categories]" :key="c" :aria-pressed="category===c" @click="category=c">{{$t(c)}}</button></div>
<div class="grid"><ProductCard v-for="p in results.slice((page-1)*8,page*8)" :key="p.id" :p="p" @add="add(p)"/></div>
<div v-if="!results.length&&!s.pending" class="empty"><h3>{{$t('empty')}}</h3><button class="link" @click="search='';category='all'">{{$t('reset')}}</button></div>
<div class="pager" v-if="results.length>8"><button :disabled="page===1" @click="page--;jump()">{{$t('prev')}}</button>{{page}} / {{Math.ceil(results.length/8)}}<button :disabled="page*8>=results.length" @click="page++;jump()">{{$t('next')}}</button></div>
</section></template>
<template v-else-if="detail">
<RouterLink class="back" to="/"><ArrowLeft :size="16"/>{{$t('back')}}</RouterLink>
<div class="split detail"><img :src="image(detail.image)" @error="fallback" :alt="local(detail)">
<div class="stack"><div class="eyebrow">{{$t(detail.category)}}</div><h1>{{local(detail)}}</h1><h2>{{money(detail.price)}}</h2><p>{{local(detail,true)}}</p>
<b>{{detail.stock?$t('stock')+' · '+detail.stock:$t('out')}}</b>
<label>{{$t('qty')}}<input type="number" min="1" :max="detail.stock" v-model.number="qty"></label>
<button class="primary" :disabled="!detail.stock||!!s.pending" @click="add(detail)"><ShoppingBag :size="18"/>{{$t('add')}}</button>
<RouterLink class="secondary" to="/cart">{{$t('viewCart')}}</RouterLink></div></div>
</template></template>
