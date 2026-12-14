<script setup lang="ts">
import {computed,ref} from 'vue'
import {useRouter,useRoute} from 'vue-router'
import {useStore,image,fallback} from './store'
const s=useStore(),route=useRoute(),router=useRouter()
const profile=route.path==='/profile',register=route.path==='/register'
const name=ref(s.user?.name||''),email=ref(''),password=ref(''),detail=ref(''),id=ref(0)
const target=computed(()=>String(route.query.to||'/'))
function submit(){s.run(async()=>{
 if(profile){
 const user=await s.request('/me','PUT',{name:name.value});s.remember(user);s.notify();return
 }
 const credentials={name:name.value,email:email.value,password:password.value}
 if(register)await s.request('/auth/register','POST',credentials)
 const data=await s.request('/auth/login','POST',credentials)
 sessionStorage.token=data.token;s.remember(data.user)
 await s.load()
 await router.replace(s.admin?'/admin':/^\/(cart|orders|checkout|profile|product\/\d+)$/.test(target.value)?target.value:'/')
})}
function address(){s.run(async()=>{
 s.addresses=await s.request('/me/addresses',id.value?'PUT':'POST',{id:id.value,detail:detail.value})
 detail.value='';id.value=0;s.notify()
})}
</script>
<template>
<div class="split" :class="{login:!profile}">
<div v-if="!profile" class="loginPhoto"><img :src="image('13-0')" @error="fallback" :alt="$t('writing')"></div>
<form class="stack panel" @submit.prevent="submit">
<h1>{{profile?$t('profile'):register?$t('join'):$t('welcome')}}</h1>
<p role="alert" v-if="route.query.denied">{{$t('denied')}}</p>
<label v-if="profile||register">{{$t('name')}}<input required maxlength="64" v-model.trim="name" autocomplete="name"></label>
<template v-if="!profile">
<label>{{$t('email')}}<input type="email" required v-model.trim="email" autocomplete="email"></label>
<label>{{$t('password')}}<input type="password" required minlength="8" :placeholder="$t('hint')" :autocomplete="register?'new-password':'current-password'" v-model="password"></label>
</template>
<button class="primary" :disabled="!!s.pending">{{profile?$t('submit'):register?$t('signUp'):$t('signIn')}}</button>
<p v-if="!profile">{{register?$t('existing'):$t('new')}} <RouterLink class="link" :to="{path:register?'/login':'/register',query:{to:target}}">{{register?$t('signIn'):$t('signUp')}}</RouterLink></p>
</form>
<form v-if="profile" class="panel stack" @submit.prevent="address">
<h2>{{$t('addresses')}}</h2>
<div v-for="a in s.addresses" class="row" :key="a.id">{{a.detail}}<button type="button" class="link" @click="id=a.id;detail=a.detail">{{$t('edit')}}</button></div>
<label>{{$t('address')}}<textarea v-model.trim="detail" maxlength="255" required/></label>
<button class="primary" :disabled="!!s.pending">{{id?$t('submit'):$t('addAddress')}}</button>
<button v-if="id" type="button" @click="id=0;detail=''">{{$t('cancel')}}</button>
<RouterLink v-if="s.count" to="/checkout" class="link">{{$t('checkout')}}</RouterLink></form>
</div></template>
