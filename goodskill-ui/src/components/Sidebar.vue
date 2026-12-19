<script setup>
import {computed} from 'vue'
import {useRouter} from 'vue-router'

const props = defineProps({
  collapsed: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:collapsed'])

const router = useRouter()
const currentRoute = computed(() => router.currentRoute.value.path)

const menuItems = [
  { icon: 'dashboard', title: '控制台', path: '/dashboard' },
  { icon: 'users-cog', title: '用户管理', path: '/users' },
  { icon: 'shopping-cart', title: '订单管理', path: '/orders' },
  { icon: 'box-open', title: '商品管理', path: '/products' },
  { icon: 'chart-bar', title: '数据统计', path: '/stats' },
  { icon: 'sliders', title: '系统设置', path: '/settings' },
  { icon: 'shield-check', title: '安全管理', path: '/security' },
  { icon: 'file-text', title: '操作日志', path: '/logs' }
]

const toggleSidebar = () => {
  emit('update:collapsed', !props.collapsed)
}

const isActive = (path) => {
  return currentRoute.value === path
}

const getIconPath = (icon) => {
  const icons = {
    dashboard: 'M3 3h7v7H3V3zm11 0h7v7h-7V3zm0 11h7v7h-7v-7zM3 14h7v7H3v-7z',
    'users-cog': 'M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2M9 7a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM23 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75',
    'shopping-cart': 'M6 2L3 6v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V6l-3-4zM3 6h18M16 10a4 4 0 0 1-8 0',
    'box-open': 'M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16zM3.27 6.96L12 12.01l8.73-5.05M12 22.08V12',
    'chart-bar': 'M18 20V10M12 20V4M6 20v-6M3 20h18',
    robot: 'M12 2a2 2 0 0 1 2 2v2a2 2 0 0 1-2 2 2 2 0 0 1-2-2V4a2 2 0 0 1 2-2zM5 10a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V10zM9 13h.01M15 13h.01M9 17h6',
    sliders: 'M4 21v-7M4 10V3M12 21v-9M12 8V3M20 21v-5M20 12V3M1 14h6M9 8h6M17 16h6',
    'shield-check': 'M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10zM9 12l2 2 4-4',
    'file-text': 'M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8zM14 2v6h6M16 13H8M16 17H8M10 9H8'
  }
  return icons[icon] || ''
}
</script>

<template>
  <aside class="sidebar" :class="{ collapsed: collapsed }">
    <div class="sidebar-header">
      <div class="sidebar-logo" v-if="!collapsed">
        <div class="logo-icon-wrapper">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
            <path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/>
          </svg>
        </div>
        <div class="logo-text-group">
          <span class="logo-text">秒杀管理</span>
          <span class="logo-sub">SECKILL ADMIN</span>
        </div>
      </div>
      <button class="collapse-btn" @click="toggleSidebar" title="折叠侧栏">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline v-if="collapsed" points="9 18 15 12 9 6"/>
          <polyline v-else points="15 18 9 12 15 6"/>
        </svg>
      </button>
    </div>

    <div class="sidebar-section-label" v-if="!collapsed">工作台</div>

    <nav class="sidebar-nav">
      <div
        v-for="item in menuItems"
        :key="item.path"
        class="nav-item"
        :class="{ active: isActive(item.path) }"
        :title="collapsed ? item.title : ''"
        @click="router.push(item.path)"
      >
        <div class="nav-icon">
          <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
            <path :d="getIconPath(item.icon)"/>
          </svg>
        </div>
        <span class="nav-title">{{ item.title }}</span>
        <span class="active-indicator" v-if="isActive(item.path)"></span>
      </div>
    </nav>

    <div class="sidebar-footer">
      <div class="footer-info" v-if="!collapsed">
        <span class="footer-version">v1.0.0</span>
        <span class="footer-copy">© 2026 GoodsKill</span>
      </div>
      <span v-else class="footer-dot">v1</span>
    </div>
  </aside>
</template>

<style scoped>
.sidebar {
  width: var(--sidebar-width);
  height: 100vh;
  background: var(--sidebar-bg);
  border-right: 1px solid var(--sidebar-border);
  transition: width 0.2s ease;
  position: fixed;
  left: 0;
  top: 0;
  z-index: 100;
  display: flex;
  flex-direction: column;
  color: var(--sidebar-text);
  font-family: var(--font-sans);
}

.sidebar.collapsed {
  width: var(--sidebar-collapsed-width);
}

.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 14px 0 18px;
  height: 64px;
  border-bottom: 1px solid var(--sidebar-border);
  flex-shrink: 0;
}

.sidebar.collapsed .sidebar-header {
  height: 64px;
  padding: 0;
  justify-content: center;
}

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
  overflow: hidden;
}

.logo-icon-wrapper {
  width: 28px;
  height: 28px;
  background: var(--accent-primary);
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--accent-contrast);
  flex-shrink: 0;
}

.logo-text-group {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
  min-width: 0;
}

.logo-text {
  font-size: 14px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: 0.01em;
  white-space: nowrap;
}

.logo-sub {
  font-size: 9px;
  font-family: var(--font-mono);
  color: var(--sidebar-muted);
  letter-spacing: 0.1em;
  white-space: nowrap;
}

.collapse-btn {
  width: 26px;
  height: 26px;
  border: 1px solid transparent;
  background: transparent;
  border-radius: var(--radius-sm);
  color: var(--sidebar-muted);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background var(--transition-fast), color var(--transition-fast);
  flex-shrink: 0;
}

.collapse-btn:hover {
  background: var(--sidebar-hover-bg);
  color: var(--sidebar-text);
}

.sidebar.collapsed .collapse-btn {
  margin: 0 auto;
}

.sidebar-section-label {
  padding: 22px 20px 8px;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.12em;
  color: var(--sidebar-muted);
  text-transform: uppercase;
}

.sidebar-nav {
  flex: 1;
  padding: 8px 14px 22px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.sidebar.collapsed .sidebar-nav {
  padding: 18px 10px 22px;
  align-items: center;
  gap: 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 42px;
  padding: 0 12px;
  cursor: pointer;
  border-radius: var(--radius-md);
  position: relative;
  color: var(--sidebar-text);
  transition: background var(--transition-fast), color var(--transition-fast);
  border: 1px solid transparent;
}

.sidebar.collapsed .nav-item {
  width: 44px;
  height: 44px;
  padding: 0;
  justify-content: center;
}

.nav-item:hover {
  background: var(--sidebar-hover-bg);
}

.nav-item.active {
  background: var(--sidebar-active-bg);
  color: var(--sidebar-active-text);
}

.nav-icon {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: inherit;
  opacity: 0.85;
}

.nav-item.active .nav-icon {
  opacity: 1;
  color: var(--sidebar-active-text);
}

.nav-title {
  font-size: 13.5px;
  font-weight: 500;
  color: inherit;
  white-space: nowrap;
  transition: color var(--transition-fast);
}

.nav-item.active .nav-title {
  font-weight: 600;
}

.sidebar.collapsed .nav-title {
  display: none;
}

.active-indicator {
  position: absolute;
  left: -1px;
  top: 10px;
  bottom: 10px;
  width: 3px;
  background: var(--sidebar-active-bar);
  border-radius: 0 2px 2px 0;
}

.sidebar-footer {
  padding: 18px 18px 20px;
  border-top: 1px solid var(--sidebar-border);
  flex-shrink: 0;
}

.sidebar.collapsed .sidebar-footer {
  padding: 18px 0 20px;
  display: flex;
  justify-content: center;
}

.footer-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 11px;
  color: var(--sidebar-muted);
  font-family: var(--font-mono);
}

.footer-dot {
  font-size: 10px;
  font-family: var(--font-mono);
  color: var(--sidebar-muted);
}

.sidebar-nav::-webkit-scrollbar {
  width: 0;
}

@media (max-width: 768px) {
  .sidebar {
    transform: translateX(-100%);
  }

  .sidebar.open {
    transform: translateX(0);
  }
}
</style>
