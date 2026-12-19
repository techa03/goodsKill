<script setup>
import {computed, onMounted, ref} from 'vue'
import {useRouter} from 'vue-router'
import request from '../utils/request'
import {clearAuthState, getRefreshToken} from '../utils/auth'

const props = defineProps({
  title: {
    type: String,
    default: ''
  },
  showBack: {
    type: Boolean,
    default: false
  },
  showThemeToggle: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['back'])

const router = useRouter()
const isDark = ref(false)

const currentTheme = computed(() => isDark.value ? 'dark' : 'light')

const toggleTheme = () => {
  isDark.value = !isDark.value
  document.documentElement.setAttribute('data-theme', currentTheme.value)
  localStorage.setItem('theme', currentTheme.value)
}

const handleBack = () => {
  if (props.showBack) {
    emit('back')
  } else {
    router.push('/dashboard')
  }
}

const handleLogout = async () => {
  try {
    await request.post('/auth/logout', {
      refreshToken: getRefreshToken()
    })
  } catch (error) {
    console.warn('退出登录接口调用失败，将执行本地退出', error)
  } finally {
    clearAuthState()
    router.push('/login')
  }
}

const currentUser = computed(() => {
  try {
    const user = localStorage.getItem('currentUser')
    return user ? JSON.parse(user) : { username: 'Admin' }
  } catch {
    return { username: 'Admin' }
  }
})

const userInitial = computed(() => {
  const name = currentUser.value.username || 'A'
  return name.slice(0, 1).toUpperCase()
})

onMounted(() => {
  const savedTheme = localStorage.getItem('theme')
  isDark.value = savedTheme === 'dark'
  document.documentElement.setAttribute('data-theme', isDark.value ? 'dark' : 'light')
})

defineExpose({ toggleTheme, isDark })
</script>

<template>
  <header class="page-header">
    <div class="header-left">
      <button v-if="showBack" class="icon-btn back-btn" title="返回" @click="handleBack">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M19 12H5M12 19l-7-7 7-7"/>
        </svg>
      </button>
      <span class="title-mark"></span>
      <h1 class="header-title">{{ title }}</h1>
    </div>
    <div class="header-right">
      <button v-if="showThemeToggle" class="icon-btn theme-toggle" :title="isDark ? '切换为浅色' : '切换为深色'" @click="toggleTheme">
        <svg v-if="!isDark" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
          <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
        </svg>
        <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
          <circle cx="12" cy="12" r="5"/>
          <line x1="12" y1="1" x2="12" y2="3"/>
          <line x1="12" y1="21" x2="12" y2="23"/>
          <line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/>
          <line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/>
          <line x1="1" y1="12" x2="3" y2="12"/>
          <line x1="21" y1="12" x2="23" y2="12"/>
          <line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/>
          <line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/>
        </svg>
      </button>
      <div class="user-info">
        <span class="user-avatar">{{ userInitial }}</span>
        <span class="user-name">{{ currentUser.username }}</span>
      </div>
      <button class="logout-btn" @click="handleLogout">
        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
          <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
          <polyline points="16 17 21 12 16 7"/>
          <line x1="21" y1="12" x2="9" y2="12"/>
        </svg>
        <span>退出</span>
      </button>
    </div>
  </header>
</template>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: var(--header-height);
  padding: 0 24px;
  background: var(--header-bg);
  border-bottom: 1px solid var(--border-color);
  flex-shrink: 0;
  font-family: var(--font-sans);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.title-mark {
  width: 3px;
  height: 14px;
  background: var(--accent-primary);
  border-radius: 1px;
  flex-shrink: 0;
}

.header-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  letter-spacing: 0.01em;
  margin: 0;
  white-space: nowrap;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.icon-btn {
  width: 30px;
  height: 30px;
  border: 1px solid transparent;
  background: transparent;
  border-radius: var(--radius-sm);
  color: var(--text-tertiary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background var(--transition-fast), color var(--transition-fast), border-color var(--transition-fast);
}

.icon-btn:hover {
  background: var(--bg-tertiary);
  color: var(--text-primary);
  border-color: var(--border-color);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 4px;
  color: var(--text-secondary);
  font-size: 13px;
}

.user-avatar {
  width: 24px;
  height: 24px;
  border-radius: var(--radius-full);
  background: var(--accent-light);
  color: var(--accent-primary);
  border: 1px solid var(--border-color);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: 700;
  font-family: var(--font-mono);
}

html[data-style="ops"] .user-avatar {
  border-radius: 2px;
}

.logout-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  height: 30px;
  padding: 0 10px;
  border: 1px solid var(--border-color);
  background: var(--bg-secondary);
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
  font-size: 12px;
  cursor: pointer;
  transition: background var(--transition-fast), color var(--transition-fast), border-color var(--transition-fast);
}

.logout-btn:hover {
  background: var(--bg-tertiary);
  color: var(--text-primary);
  border-color: var(--border-strong);
}

@media (max-width: 768px) {
  .page-header {
    padding: 0 14px;
  }

  .user-name,
  .logout-btn span {
    display: none;
  }
}
</style>
