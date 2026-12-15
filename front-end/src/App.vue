<script setup lang="ts">
import {ShoppingBag,LogOut,UserRound,Heart} from 'lucide-vue-next'
import {onMounted} from 'vue'
import {useStore} from './store'
import {useRouter} from 'vue-router'
import LanguageSwitcher from './components/LanguageSwitcher.vue'
import LoadingState from './components/LoadingState.vue'
import ErrorState from './components/ErrorState.vue'
import ChatPanel from './components/ChatPanel.vue'
const s=useStore(),router=useRouter()
onMounted(()=>s.run(s.load))
async function leave(){s.logout();await router.push('/login');s.run(s.load)}
function retry(){router.go(0)}
</script>
<template>
<header><div class="wrap bar">
<RouterLink :to="s.admin?'/admin':'/'" class="brand"><img src="/mark.svg" alt="">TradeBridge</RouterLink>
<nav v-if="s.admin" class="admin-nav"><RouterLink to="/admin">{{$t('admin')}}</RouterLink><RouterLink to="/admin/catalogue">{{$t('inventory')}}</RouterLink><RouterLink to="/admin/orders">{{$t('orders')}}</RouterLink><RouterLink to="/admin/customers">{{$t('customers')}}</RouterLink><RouterLink to="/admin/services">{{$t('systems')}}</RouterLink></nav>
<nav v-else><RouterLink to="/">{{$t('shop')}}</RouterLink><RouterLink to="/new">{{$t('newIn')}}</RouterLink><RouterLink to="/orders">{{$t('orders')}}</RouterLink></nav>
<div class="tools"><LanguageSwitcher/><RouterLink v-if="!s.admin" to="/saved" class="favorite-link" :aria-label="$t('favorites')" :title="$t('favorites')"><Heart :size="20"/><i v-if="s.saved.length"/></RouterLink>
<RouterLink v-if="!s.admin" :to="s.user?'/profile':'/login'" class="account"><UserRound :size="19"/><span>{{s.user?.name||$t('signIn')}}</span></RouterLink>
<RouterLink v-if="!s.admin" to="/cart" class="bag" :aria-label="$t('cart')"><ShoppingBag :size="18"/><b :key="s.count">{{s.count}}</b></RouterLink>
<button v-if="s.user" class="icon" :aria-label="$t('signOut')" :title="$t('signOut')" @click="leave"><LogOut :size="18"/></button></div>
</div></header>
<main class="wrap" :class="{storefront:$route.path==='/'}">
<LoadingState v-if="s.pending"/>
<ErrorState v-if="s.error" :code="s.error" @retry="retry" @close="s.error=''"/>
<div class="toast" role="status" v-if="s.toast">{{$t(s.toast)}}</div>
<RouterView :key="$route.fullPath"/>
</main>
<footer class="wrap"><strong>TradeBridge</strong><span>{{$t('demo')}}</span><a href="/assets/credits.txt" target="_blank" rel="noopener" class="link">{{$t('image')}} · Wikimedia Commons</a></footer>
<ChatPanel :key="s.user?.id||0"/>
</template>
