<script setup lang="ts">
import {vTilt} from '../tilt'
import {ref,computed,onMounted,onUnmounted,watch} from 'vue'
import {ArrowUpRight,ArrowRight,ChevronLeft,ChevronRight,Play,Pause,AudioLines} from 'lucide-vue-next'
import {useStore,image,local,money,fallback} from '../store'
import LightWaves from './LightWaves.vue'
defineEmits(['browse'])
const s=useStore(),index=ref(0)
const motion=matchMedia('(prefers-reduced-motion: reduce)')
const paused=ref(motion.matches||localStorage.getItem('tb.pause')==='yes')
function toggle(){paused.value=!paused.value;localStorage.setItem('tb.pause',paused.value?'yes':'no')}
function reduce(){if(motion.matches)paused.value=true}

const slides=computed(()=>['nova-c1-0','nova-n14-0','nova-c17-1'].flatMap((key,i)=>{
 const item=s.products.find(p=>p.image===key&&p.active&&p.stock>0)
 return item?[{item,i}]:[]
}))
const slide=computed(()=>slides.value[index.value]??slides.value[0])
const stage=ref<HTMLElement>(),drag=ref(0),direction=ref(1)
let timer:number|undefined,start=0,tracking:number|undefined,swiped=false
function schedule(){
 window.clearTimeout(timer)
 if(paused.value||slides.value.length<2||document.hidden)return
 timer=window.setTimeout(()=>{
  const el=stage.value,box=el?.getBoundingClientRect()
  if(el&&box&&box.bottom>0&&box.top<innerHeight&&tracking===undefined&&
     !el.matches(':hover,:focus-within'))cycle(1)
  else schedule()
 },6500)
}
function cycle(dir:number){
 direction.value=Math.sign(dir)
 index.value=(index.value+dir+slides.value.length)%slides.value.length
 schedule()
}
watch([paused,slides],()=>{
 if(index.value>=slides.value.length)index.value=0
 schedule()
},{immediate:true})
onMounted(()=>{
 motion.addEventListener('change',reduce)
 document.addEventListener('visibilitychange',schedule)
})
onUnmounted(()=>{
 window.clearTimeout(timer)
 motion.removeEventListener('change',reduce)
 document.removeEventListener('visibilitychange',schedule)
})
function down(e:PointerEvent){
 if(!e.isPrimary||e.button!==0)return
 swiped=false
 if(slides.value.length<2)return
 tracking=e.pointerId
 start=e.clientX
 ;(e.currentTarget as HTMLElement).setPointerCapture(e.pointerId)
}
function move(e:PointerEvent){
 if(tracking!==e.pointerId)return
 drag.value=e.clientX-start
 if(Math.abs(drag.value)>9)swiped=true
}
function end(e:PointerEvent){
 if(tracking!==e.pointerId)return
 tracking=undefined
 if(e.type==='pointerup'&&Math.abs(drag.value)>45)cycle(drag.value<0?1:-1)
 drag.value=0
}
function guard(e:MouseEvent){
 if(swiped&&e.detail){e.preventDefault();e.stopPropagation()}
 swiped=false
}
</script>
<template>
<section ref="stage" v-if="slide" @keydown.left.prevent="cycle(-1)" @keydown.right.prevent="cycle(1)" :aria-label="$t('spotlight')" class="showcase" :class="['theme'+slide.i,{paused}]">
 <LightWaves :paused="paused"/>
 <div class="hero-copy">
  <p class="kicker"><AudioLines :size="20"/>{{s.settings.notice&&s.settings.notice!=='TradeBridge'?s.settings.notice:$t('spotlight')}}</p>
  <div :key="slide.item.image" class="copy-in" :aria-live="paused?'polite':'off'">
   <h1>{{$t('title'+slide.i)}}<br><em>{{$t('line'+slide.i)}}</em></h1>
   <p class="caption">{{local(slide.item)}} <span></span> <b>{{money(slide.item.price)}}</b></p>
  </div>
  <div class="hero-actions"><RouterLink class="primary" :to="'/product/'+slide.item.id">{{$t('shopNow')}}<ArrowUpRight :size="19"/></RouterLink>
  <button class="more" @click="$emit('browse')">{{$t('explore')}}<ArrowRight :size="17"/></button></div>
 </div>
 <RouterLink class="show-product" draggable="false" :class="{dragging:drag!==0}" v-tilt
  :style="{'--drag':drag+'px','--from':direction*36+'%'}"
  @pointerdown="down" @pointermove="move" @pointerup="end" @pointercancel="end" @lostpointercapture="end"
  @click.capture="guard" :to="'/product/'+slide.item.id">
  <div class="orbit" aria-hidden="true"><i/><i/><i/></div>
  <div :key="slide.item.image" class="cut-in"><img :src="image(slide.item.image)" :alt="local(slide.item)" @error="fallback" fetchpriority="high"></div>
 </RouterLink>
 <div class="carousel" v-if="slides.length>1">
  <button class="disc" :aria-label="$t('prevSlide')" @click="cycle(-1)"><ChevronLeft :size="17"/></button>
  <span class="slide-num">0{{index+1}}</span>
  <div class="ticks"><button v-for="(a,i) in slides" :key="a.i" :aria-label="local(a.item)" :aria-pressed="index===i" @click="cycle(i-index)"></button></div>
  <span class="slide-num dim">0{{slides.length}}</span>
  <button class="disc" :aria-label="$t('nextSlide')" @click="cycle(1)"><ChevronRight :size="17"/></button>
 </div>
 <button class="disc motion" :title="$t(paused?'resume':'pause')" :aria-label="$t(paused?'resume':'pause')" @click="toggle"><component :is="paused?Play:Pause" :size="14" fill="currentColor"/></button>
</section>
</template>
