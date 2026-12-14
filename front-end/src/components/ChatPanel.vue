<script setup lang="ts">
import {ref,nextTick} from 'vue'
import {useI18n} from 'vue-i18n'
import {MessagesSquare,SendHorizontal,X,Languages} from 'lucide-vue-next'
import {useStore,date} from '../store'
const s=useStore(),{locale,t}=useI18n()
const open=ref(false),busy=ref(false),offline=ref(false),session=ref(''),message=ref(''),messages=ref<any[]>([]),body=ref<HTMLElement>()
const scroll=async()=>{await nextTick();if(body.value)body.value.scrollTop=body.value.scrollHeight}
async function ask(q:string,language=locale.value,translate=false){
 if(!q.trim()||busy.value)return
 busy.value=true;message.value=''
 const entry:any={q,translate,language}
 messages.value.push(entry);scroll()
 try{
  const data=await s.request('/chat/'+(s.admin?'admin':'customer'),'POST',{session:session.value,message:q,locale:language,offline:offline.value})
  session.value=data.session
  entry.answer=data
 }catch(e:any){entry.error=e.message}
 finally{messages.value=[...messages.value];busy.value=false;scroll()}
}
function clear(){messages.value=[];session.value=''}
</script>
<template>
<button class="bubble" v-if="!open" :aria-label="$t('chat')" @click="open=true"><MessagesSquare :size="23"/><span>{{$t('chat')}}</span></button>
<aside v-else class="chat" :aria-label="$t('chat')" @keydown.esc="open=false">
<div class="row chatTitle"><div><h3>{{$t(s.admin?'ops':'support')}}</h3><small>{{$t('noWrites')}}</small></div><button class="icon" :aria-label="$t('close')" @click="open=false"><X :size="20"/></button></div>
<div class="conversation" ref="body" aria-live="polite">
<button v-for="n in (s.admin?[4,5,6]:s.user?[1,2,3]:[1,3])" class="prompt" :disabled="busy" @click="ask(t('suggest'+n))">{{$t('suggest'+n)}}</button>
<div v-for="(r,i) in messages" :key="i">
<div class="question">{{r.translate?$t(r.language==='en'?'toEn':'toZh'):r.q}}</div>
<div v-if="r.error" role="alert">{{$t(r.error)}} <button class="link" @click="ask(r.q,r.language)">{{$t('retry')}}</button></div>
<div v-else-if="r.answer" class="answer">
<b v-if="!['SOCIAL','MISSING'].includes(r.answer.mode)">{{$t(r.answer.mode==='MODEL'?(r.answer.draft?'draft':r.translate?'translation':'model'):r.answer.mode==='VERIFIED'?'evidence':r.answer.mode==='LIMIT'?'limited':r.answer.mode==='CONFIG'?'configMissing':'faq')}}</b>
<div v-if="r.answer.text">{{r.answer.text}}</div>
<div v-if="r.answer.facts || !r.answer.text" class="facts">{{r.answer.facts||$t('unknown')}}</div>
<small v-if="r.answer.source">{{$t('evidence')}} · {{r.answer.source}}<br>{{date(r.answer.observed)}}</small>
<button v-if="r.answer.source || r.answer.mode==='SOCIAL'" class="link" :disabled="busy" @click="ask(r.q,r.answer.language==='en'?'zh-CN':'en',true)"><Languages :size="14"/> {{$t(r.answer.language==='en'?'toZh':'toEn')}}</button>
<button class="link" v-if="['LIMIT','CONFIG','FAQ'].includes(r.answer.mode)" @click="ask(r.q,r.language)">{{$t('retry')}}</button>
</div></div>
<p v-if="busy">{{$t('typing')}}</p>
</div>
<div class="row chatTail"><button class="link" :disabled="busy" @click="clear">{{$t('clear')}}</button><label v-if="s.admin" class="tools"><input type="checkbox" v-model="offline">{{$t('demoOffline')}}</label></div>
<form @submit.prevent="ask(message)"><input v-model="message" :aria-label="$t('chat')" :placeholder="$t(s.admin?'opsHint':'chatHint')" maxlength="500" required><button class="primary" :disabled="busy" :aria-label="$t('send')"><SendHorizontal :size="18"/></button></form>
</aside></template>
<style scoped>
.bubble,.chat{position:fixed;bottom:24px;right:24px;z-index:15;box-shadow:0 12px 42px #102a3533}
.bubble{display:flex;align-items:center;gap:10px;background:var(--green);color:white;border-radius:40px;padding:14px 21px;font-weight:600;font-size:15px}.bubble:hover{background:var(--ink);color:white}
.chat{display:flex;flex-direction:column;width:min(calc(100vw - 32px),419px);height:min(670px,calc(100dvh - 48px));background:white;border-radius:20px;overflow:hidden;border:1px solid var(--line);font-size:15px}
.chatTitle{padding:20px;background:var(--ink);color:white}.chatTitle small{color:#c5ded8;margin-top:4px}.chatTitle button:hover{color:#bce6da}.conversation{padding:16px;overflow:auto;flex:1;overflow-wrap:anywhere}
.prompt,.question{border-radius:15px;padding:9px 13px;margin:4px 0;display:block;text-align:left;font-size:14px}.prompt{border:1px solid #c6ddd6;color:var(--green)}.prompt:hover{background:var(--wash)}.question{width:fit-content;max-width:88%;background:var(--green);color:white;margin:16px 0 12px auto}
.answer{background:#f3f6f3;border-radius:14px;padding:14px;white-space:pre-line}.answer>b{color:var(--green);font-size:13px;display:block;margin-bottom:9px}.answer small,.facts{margin-top:8px}.answer .link{margin:12px 8px 0 0;font-size:13px}
.chat form{display:flex;gap:7px;padding:10px 15px 16px}.chat form input{margin:0;flex:1;font-size:14px}.chat form button{padding:13px}.chatTail{padding:10px 17px 0;border-top:1px solid var(--line)}.chatTail>*{font-size:13px}
@media(max-width:620px){.bubble,.chat{right:16px;bottom:16px}.bubble{padding:15px}.bubble span{display:none}}
</style>
