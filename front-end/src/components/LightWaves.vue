<script setup lang="ts">
import {onMounted,onUnmounted,ref,watch} from 'vue'
const props=defineProps<{paused:boolean}>()
const surface=ref<HTMLCanvasElement>()
let frame=0,active=false,elapsed=0,last=0
let observer:IntersectionObserver,resize:ResizeObserver
const stars=Array.from({length:165},()=>[Math.random(),Math.random(),Math.random()])
function draw(){
 const canvas=surface.value,ctx=canvas?.getContext('2d')
 if(!canvas||!ctx)return
 const w=canvas.width,h=canvas.height,t=elapsed/1000
 ctx.clearRect(0,0,w,h)
 const gradient=ctx.createLinearGradient(0,0,w,0)
 gradient.addColorStop(0,'#11695700')
 gradient.addColorStop(.26,'#428c75')
 gradient.addColorStop(.55,'#178268')
 gradient.addColorStop(.76,'#116957')
 gradient.addColorStop(1,'#629e8b')
 ctx.globalCompositeOperation='source-over'
 ctx.fillStyle='#3c9577'
 for(const [x,y,r] of stars){
   ctx.globalAlpha=r*(.35+.25*Math.sin(1.6*t+300*x))
   const size=h/250*(r+.22)
   ctx.fillRect(x*w,y*h,size,size)
 }
 ctx.strokeStyle=gradient
 ctx.fillStyle=gradient
 // Two ribbons of phase-shifted curves carry individual traveling points.
 for(let band=0;band<2;band++){
  const total=band?24:42
  for(let i=0;i<total;i++){
   const v=i/total-.5
   const y=(x:number)=>h*(.55+.12*Math.sin(9*x+1.4+v*1.7+t*.46+band*1.7)
    +.09*Math.sin(x*12+v*3.2-t*.39+band)+v*(.19+.15*Math.cos(x*21+t*.6+band))+band*.07)
   ctx.beginPath()
   for(let j=0;j<=156;j++)ctx.lineTo(w*j/156,y(j/156))
   ctx.globalAlpha=(band?.055:.115)*(1.15-Math.abs(v))
   ctx.lineWidth=h/640
   ctx.stroke()
   ctx.globalAlpha=.52
   for(let j=0;j<5;j++){
    const x=(t*(.027+.001*i)+i*.377+j*.192)%1
    ctx.beginPath()
    ctx.arc(x*w,y(x),h*(i%8===0?.0029:.0015),0,Math.PI*2)
    ctx.fill()
   }
  }
 }
}
function tick(now:number){
 if(!active||props.paused)return
 if(now-last>=33){
  elapsed+=Math.min(now-last,65)
  last=now
  draw()
 }
 frame=requestAnimationFrame(tick)
}
function sync(){
 cancelAnimationFrame(frame)
 if(active&&!props.paused)frame=requestAnimationFrame(tick)
}
watch(()=>props.paused,sync)
onMounted(()=>{
 const canvas=surface.value!
 observer=new IntersectionObserver(([entry])=>{active=entry.isIntersecting;sync()})
 observer.observe(canvas)
 resize=new ResizeObserver(()=>{
  const scale=Math.min(devicePixelRatio,1.75)
  canvas.width=Math.round(canvas.clientWidth*scale)
  canvas.height=Math.round(canvas.clientHeight*scale)
  draw()
 })
 resize.observe(canvas)
})
onUnmounted(()=>{cancelAnimationFrame(frame);observer?.disconnect();resize?.disconnect()})
</script>
<template><canvas ref="surface" aria-hidden="true" class="waves"/></template>
