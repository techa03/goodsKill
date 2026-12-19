<script setup>
import {computed, ref} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {STYLE_OPTIONS, applyStyle, getStyle} from '../utils/styleTheme'

const route = useRoute()
const router = useRouter()
const activeStyle = ref(getStyle())
const collapsed = ref(false)

const isLoggedIn = computed(() => Boolean(localStorage.getItem('access_token')))
const showDemoEntry = computed(() => !isLoggedIn.value && route.path !== '/')

const switchStyle = (value) => {
  activeStyle.value = applyStyle(value)
  router.replace({query: {...route.query, style: activeStyle.value}})
}

const enterDemo = () => {
  localStorage.setItem('access_token', 'mock-access-token')
  localStorage.setItem('userinfo', JSON.stringify({
    userId: 1,
    username: 'test03',
    phone: '13800138000'
  }))
  router.push({path: '/', query: {style: activeStyle.value}})
}
</script>

<template>
  <div class="style-switcher" :class="{ collapsed }">
    <button v-if="collapsed" class="switcher-chip" @click="collapsed = false">
      风格预览 · {{ STYLE_OPTIONS.find(i => i.value === activeStyle)?.label }}
    </button>
    <template v-else>
      <span class="switcher-label">风格预览</span>
      <div class="switcher-options">
        <button
          v-for="item in STYLE_OPTIONS"
          :key="item.value"
          class="switcher-btn"
          :class="{ active: activeStyle === item.value }"
          :title="item.hint"
          @click="switchStyle(item.value)"
        >
          {{ item.label }}
        </button>
      </div>
      <button v-if="showDemoEntry" class="switcher-demo" @click="enterDemo">进入商城预览</button>
      <button class="switcher-collapse" title="收起" @click="collapsed = true">×</button>
    </template>
  </div>
</template>

<style scoped>
.style-switcher {
  position: fixed;
  left: 50%;
  bottom: 18px;
  transform: translateX(-50%);
  z-index: 13000;
  display: flex;
  align-items: center;
  gap: 8px;
  height: 36px;
  padding: 0 6px 0 12px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-lg);
  font-family: var(--font-sans);
  color: var(--text-secondary);
  white-space: nowrap;
}

.switcher-label {
  font-size: 12px;
  color: var(--text-muted);
  letter-spacing: 0.02em;
}

.switcher-options {
  display: flex;
  align-items: center;
  gap: 2px;
  padding: 2px;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-sm);
}

.switcher-btn {
  height: 24px;
  padding: 0 10px;
  border: none;
  border-radius: 3px;
  background: transparent;
  color: var(--text-secondary);
  font-size: 12px;
  cursor: pointer;
  transition: background 0.15s ease, color 0.15s ease;
}

.switcher-btn:hover {
  color: var(--text-primary);
}

.switcher-btn.active {
  background: var(--bg-card);
  color: var(--accent-primary);
  font-weight: 600;
  box-shadow: var(--shadow-sm);
}

.switcher-demo {
  height: 24px;
  padding: 0 10px;
  border: 1px solid var(--accent-primary);
  border-radius: var(--radius-sm);
  background: var(--accent-primary);
  color: var(--accent-contrast);
  font-size: 12px;
  cursor: pointer;
}

.switcher-demo:hover {
  background: var(--accent-hover);
}

.switcher-collapse {
  width: 24px;
  height: 24px;
  border: none;
  border-radius: var(--radius-sm);
  background: transparent;
  color: var(--text-muted);
  font-size: 16px;
  line-height: 1;
  cursor: pointer;
}

.switcher-collapse:hover {
  background: var(--bg-tertiary);
  color: var(--text-primary);
}

.switcher-chip {
  height: 30px;
  padding: 0 12px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  background: var(--bg-card);
  color: var(--text-secondary);
  font-size: 12px;
  cursor: pointer;
  box-shadow: var(--shadow-md);
}

@media (max-width: 640px) {
  .switcher-label {
    display: none;
  }
}
</style>
