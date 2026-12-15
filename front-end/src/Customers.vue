<script setup lang="ts">
import {ref,computed,onMounted} from 'vue'
import {RefreshCw,Search} from 'lucide-vue-next'
import {useStore,date} from './store'
type Customer={id:number,name:string,created:string,active:boolean,benchmark:boolean}
const s=useStore(),people=ref<Customer[]>([]),term=ref(''),includeTests=ref(false)
const load=()=>s.run(async()=>people.value=await s.request('/admin/customers'))
onMounted(load)
const visible=computed(()=>people.value.filter(c=>(includeTests.value||!c.benchmark)&&
 (c.name+' #'+c.id).toLowerCase().includes(term.value.trim().toLowerCase())))
</script>
<template>
<div class="row heading"><h1>{{$t('customers')}} <sup>{{visible.length}}</sup></h1>
 <button class="secondary" @click="load"><RefreshCw :size="16"/>{{$t('refresh')}}</button></div>
<div class="row">
 <label class="search"><Search :size="18"/><input type="search" v-model="term" :aria-label="$t('customerSearch')" :placeholder="$t('customerSearch')"></label>
 <label class="stock-only"><input v-model="includeTests" type="checkbox">{{$t('showTests')}}</label>
</div>
<div class="panel inventory directory">
 <div v-for="c in visible" :key="c.id" class="line">
  <span class="avatar">{{c.name.slice(0,1).toUpperCase()}}</span>
  <div class="grow"><h3>{{c.name}}</h3><small>#{{c.id}} · {{$t('customerSince')}} {{date(Date.parse(c.created))}}</small></div>
  <span class="badge" :class="{CANCELLED:!c.active}">{{$t(c.active?'accountActive':'accountInactive')}}</span>
 </div>
 <p v-if="!visible.length&&!s.pending">{{$t('empty')}}</p>
</div></template>
