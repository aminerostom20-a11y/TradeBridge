<script setup lang="ts">
import {useI18n} from 'vue-i18n'
import {Globe2} from 'lucide-vue-next'
import {watchEffect} from 'vue'
const {locale}=useI18n()
watchEffect(()=>{localStorage.lang=locale.value;document.documentElement.lang=locale.value})
</script>
<template><label class="language"><Globe2 :size="17"/><select v-model="locale" aria-label="English / 简体中文"><option value="en">English</option><option value="zh-CN">简体中文</option></select></label></template>
