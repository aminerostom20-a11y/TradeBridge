<script setup lang="ts">
import {type Product,local,image,money,fallback,useStore} from '../store'
import {Trash2,Plus,Minus} from 'lucide-vue-next'
const props=defineProps<{p?:Product,id:number,quantity:number,editable:boolean}>()
const s=useStore()
function change(n:number){s.run(()=>s.change(props.id,n))}
</script>
<template><div class="line">
<template v-if="p"><img :src="image(p.image)" @error="fallback" :alt="local(p)"><div class="grow"><h3>{{local(p)}}</h3>
<div v-if="editable" class="stepper"><button :disabled="quantity<=1||!!s.pending" aria-label="−" @click="change(quantity-1)"><Minus :size="15"/></button>{{quantity}}<button :disabled="quantity>=p.stock||!!s.pending" aria-label="+" @click="change(quantity+1)"><Plus :size="15"/></button></div>
<span v-else>{{quantity}} × {{money(p.price)}}</span><p v-if="p.stock<quantity" role="alert">{{$t('insufficient')}}</p></div><b>{{money(p.price*quantity)}}</b></template>
<span v-else class="grow">{{$t('missing')}}</span>
<button v-if="editable" class="icon" :aria-label="$t('remove')" @click="change(0)"><Trash2 :size="18"/></button></div></template>
