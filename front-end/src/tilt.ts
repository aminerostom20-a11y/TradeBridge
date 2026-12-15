import type {ObjectDirective} from 'vue'

const reduced=matchMedia('(prefers-reduced-motion: reduce)')
function reset(e:Event){
 const image=(e.currentTarget as HTMLElement).querySelector('img')
 if(image){image.style.translate='';image.style.rotate=''}
}
function follow(e:PointerEvent){
 const area=e.currentTarget as HTMLElement
 const photo=area.querySelector('img')
 if(!photo||e.pointerType==='touch'||reduced.matches||area.closest('.paused'))return reset(e)
 const box=area.getBoundingClientRect()
 const x=(e.clientX-box.left)/box.width-.5,y=(e.clientY-box.top)/box.height-.5
 const lift=area.classList.contains('show-product')||area.classList.contains('cut')
 const amount=lift?10:-9
 photo.style.translate=x*amount+'% '+y*amount+'%'
 photo.style.rotate=lift?x*11+'deg':''
}
export const vTilt:ObjectDirective<HTMLElement>={
 mounted(el){
  el.addEventListener('pointermove',follow)
  el.addEventListener('pointerleave',reset)
  el.addEventListener('pointercancel',reset)
 },
 unmounted(el){
  el.removeEventListener('pointermove',follow)
  el.removeEventListener('pointerleave',reset)
  el.removeEventListener('pointercancel',reset)
 }
}
