<script setup lang="ts">
import {vTilt} from '../tilt'
import {Plus,Heart} from 'lucide-vue-next'
import {local,money,image,fallback,type Product,useStore} from '../store'
defineProps<{p:Product}>()
defineEmits(['add'])
const s=useStore()
</script>
<template><article class="card">
<RouterLink :to="'/product/'+p.id">
<div v-tilt class="photo" :class="{cut:p.image.startsWith('nova-')}"><img :src="image(p.image)" @error="fallback" :alt="local(p)"><span class="flag" v-if="p.stock<=5">{{p.stock?p.stock+' '+$t('left'):$t('out')}}</span></div>
<div class="meta">{{$t(p.category)}}</div>
<h3>{{local(p)}}</h3><strong>{{money(p.price)}}</strong>
</RouterLink>
<button class="disc save" :aria-label="$t(s.saved.includes(p.id)?'unsave':'save')+' '+local(p)" :aria-pressed="s.saved.includes(p.id)" @click="s.favorite(p.id)"><Heart :size="17" :fill="s.saved.includes(p.id)?'currentColor':'none'"/></button>
<button class="round" :aria-label="$t('add')+' '+local(p)" :disabled="!p.stock||!!s.pending" @click="$emit('add')"><Plus :size="19"/></button>
</article></template>
