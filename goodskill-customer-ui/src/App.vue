<template>
  <router-view />
  <StyleSwitcher />
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from './stores'
import StyleSwitcher from './components/StyleSwitcher.vue'

const { checkLoginStatus } = useUserStore()

onMounted(() => {
  checkLoginStatus()
})
</script>

<style scoped>
/* 全局样式 */
</style>
