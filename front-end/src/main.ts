import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { createRouter,createWebHistory } from 'vue-router'
import App from './App.vue'
import Customers from './Customers.vue'
import Shop from './Shop.vue'
import Account from './Account.vue'
import Cart from './Cart.vue'
import Orders from './Orders.vue'
import Admin from './Admin.vue'
import Systems from './Systems.vue'
import { i18n,useStore } from './store'
import './style.css'
import './theme.css'

const router=createRouter({history:createWebHistory(),scrollBehavior:()=>({top:0}),routes:[
 {path:'/',component:Shop},{path:'/new',component:Shop},{path:'/saved',component:Shop},{path:'/admin/customers',component:Customers},{path:'/product/:id',component:Shop},
 ...['login','register','profile'].map(path=>({path:'/'+path,component:Account})),
 {path:'/cart',component:Cart},{path:'/checkout',component:Cart},
 {path:'/orders/:id?',component:Orders},{path:'/admin/orders',component:Orders},
 {path:'/admin',component:Admin},{path:'/admin/catalogue',component:Admin},
 {path:'/admin/services',component:Systems},{path:'/:pathMatch(.*)*',redirect:'/'}
]})
router.beforeEach(to=>{
 const s=useStore()
 s.error=''
 if(to.path.startsWith('/admin')&&!s.admin)return s.user?'/login?denied=1':'/login'
 if(/^\/(orders|profile|cart|checkout)/.test(to.path)&&!s.user)return {path:'/login',query:{to:to.path}}
 if(s.admin&&!to.path.startsWith('/admin')&&to.path!='/login')return '/admin'
})
createApp(App).use(createPinia()).use(i18n).use(router).mount('#app')
