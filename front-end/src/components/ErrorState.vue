<script setup lang="ts">
defineProps<{code:string}>()
defineEmits(['retry','close'])
</script>
<template><div role="alert" class="error">{{$t(code)}} <button class="link" @click="$emit('retry')">{{$t('retry')}}</button><button class="link" @click="$emit('close')">{{$t('close')}}</button></div></template>
