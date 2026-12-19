<script setup>
import {computed, onMounted, onUnmounted, ref} from 'vue'
import {RouterView, useRoute} from 'vue-router'
import Sidebar from './components/Sidebar.vue'
import StyleSwitcher from './components/StyleSwitcher.vue'
import AIChat from './views/AIChat.vue'
import {GLOBAL_ERROR_EVENT} from './utils/request'

const sidebarCollapsed = ref(false)
const route = useRoute()
const isLoginPage = computed(() => route.path === '/login')
const isLoading = ref(true)
const globalNotice = ref({
  visible: false,
  type: 'error',
  message: ''
})
let noticeTimer = null

const closeGlobalNotice = () => {
  globalNotice.value.visible = false
}

const showGlobalNotice = (message, type = 'error') => {
  if (!message) return

  globalNotice.value = {
    visible: true,
    type,
    message
  }

  if (noticeTimer) {
    clearTimeout(noticeTimer)
  }
  noticeTimer = setTimeout(() => {
    closeGlobalNotice()
  }, 2600)
}

const handleGlobalError = (event) => {
  const message = event?.detail?.message || '系统异常，请稍后重试'
  const type = event?.detail?.type || 'error'
  showGlobalNotice(message, type)
}

// 页面加载动画
onMounted(() => {
  setTimeout(() => {
    isLoading.value = false
  }, 300)

  window.addEventListener(GLOBAL_ERROR_EVENT, handleGlobalError)
})

onUnmounted(() => {
  window.removeEventListener(GLOBAL_ERROR_EVENT, handleGlobalError)
  if (noticeTimer) {
    clearTimeout(noticeTimer)
  }
})
</script>

<template>
  <div class="app-container" :class="{ 'app-loaded': !isLoading }">
    <transition name="notice-slide">
      <div
        v-if="globalNotice.visible"
        class="global-notice"
        :class="`global-notice-${globalNotice.type}`"
      >
        <i class="fas fa-exclamation-triangle"></i>
        <span>{{ globalNotice.message }}</span>
      </div>
    </transition>

    <!-- 页面加载动画 -->
    <div v-if="isLoading" class="page-loader">
      <div class="loader-content">
        <div class="loader-logo">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
            <path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/>
          </svg>
        </div>
        <div class="loader-title">秒杀后台管理</div>
        <div class="loader-progress">
          <div class="progress-bar"></div>
        </div>
      </div>
    </div>

    <template v-else>
      <template v-if="!isLoginPage">
        <Sidebar v-model:collapsed="sidebarCollapsed" />
        <main class="main-content" :class="{ 'sidebar-collapsed': sidebarCollapsed }">
          <RouterView v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" @error="(err) => console.error('Component error:', err)" />
            </transition>
          </RouterView>
        </main>
        <!-- AI聊天助手 - 全局可访问 -->
        <AIChat />
      </template>
      <template v-else>
        <RouterView v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" @error="(err) => console.error('Component error:', err)" />
            </transition>
          </RouterView>
      </template>
    </template>

    <StyleSwitcher />
  </div>
</template>

<style>
.notice-slide-enter-active,
.notice-slide-leave-active {
  transition: all 0.2s ease;
}

.notice-slide-enter-from,
.notice-slide-leave-to {
  opacity: 0;
  transform: translate(-50%, -8px);
}

.global-notice {
  position: fixed;
  top: 16px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 12000;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 9px 14px;
  border-radius: var(--radius-md);
  font-size: 13px;
  font-weight: 500;
  box-shadow: var(--shadow-lg);
}

.global-notice-error {
  background: var(--danger-light);
  color: var(--danger-color);
  border: 1px solid var(--danger-color);
}

/* 全局动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.18s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 页面加载器 */
.page-loader {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: var(--bg-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.loader-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
}

.loader-logo {
  width: 40px;
  height: 40px;
  background: var(--accent-primary);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--accent-contrast);
}

.loader-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  font-family: var(--font-sans);
  letter-spacing: 0.02em;
}

.loader-progress {
  width: 140px;
  height: 2px;
  background: var(--border-color);
  border-radius: var(--radius-full);
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background: var(--accent-primary);
  animation: progress 0.6s ease-out forwards;
}

@keyframes progress {
  0% {
    width: 0%;
  }
  100% {
    width: 100%;
  }
}

/* 主容器 */
.app-container {
  display: flex;
  min-height: 100vh;
  background: var(--bg-primary);
  font-family: var(--font-sans);
}

/* 主内容区域 */
.main-content {
  flex: 1;
  margin-left: var(--sidebar-width);
  width: calc(100% - var(--sidebar-width));
  transition: margin-left 0.2s ease, width 0.2s ease;
  min-height: 100vh;
  height: 100vh;
  overflow: hidden;
  position: relative;
  display: flex;
  flex-direction: column;
  background: var(--bg-primary);
}

.main-content > * {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

.main-content.sidebar-collapsed {
  margin-left: var(--sidebar-collapsed-width);
  width: calc(100% - var(--sidebar-collapsed-width));
}

/* 统一 AI 助手悬浮入口，避免与整体风格冲突 */
html[data-style] .ai-assistant-icon {
  background: var(--bg-secondary) !important;
  color: var(--accent-primary) !important;
  border: 1px solid var(--border-color) !important;
  border-radius: var(--radius-md) !important;
  box-shadow: var(--shadow-lg) !important;
}

html[data-style] .ai-assistant-icon:hover {
  background: var(--accent-light) !important;
  transform: none !important;
  box-shadow: var(--shadow-lg) !important;
}

html[data-style] .ai-assistant-icon.is-active {
  background: var(--accent-primary) !important;
  color: var(--accent-contrast) !important;
}

html[data-style] .ai-assistant-icon .pulse-ring,
html[data-style] .ai-assistant-icon .icon-glow {
  display: none !important;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-content,
  .main-content.sidebar-collapsed {
    margin-left: 0;
    width: 100%;
  }
}
</style>
