<script setup>
import {onMounted, ref} from 'vue'
import {useRouter} from 'vue-router'
import PageHeader from '../components/PageHeader.vue'
import {hasAccessToken} from '../utils/auth'

const router = useRouter()
const currentUser = ref({
  username: '',
  role: '管理员',
  lastLogin: new Date().toLocaleString('zh-CN')
})

const todayText = new Date().toLocaleDateString('zh-CN', {
  weekday: 'long',
  year: 'numeric',
  month: 'long',
  day: 'numeric'
})

const menuItems = ref([
  { icon: 'home', title: '首页概览', description: '系统整体状态' },
  { icon: 'users', title: '用户管理', description: '用户列表和权限' },
  { icon: 'shopping-cart', title: '订单管理', description: '订单处理和追踪' },
  { icon: 'box', title: '商品管理', description: '商品上架和编辑' },
  { icon: 'bolt', title: '秒杀模拟', description: '秒杀策略测试' },
  { icon: 'chart-line', title: '数据统计', description: '销售数据分析' },
  { icon: 'cog', title: '系统设置', description: '系统参数配置' },
  { icon: 'shield-alt', title: '安全管理', description: '权限和安全' }
])

const systemStats = ref([
  { label: '今日订单', value: '128', change: '+12%', trend: 'up' },
  { label: '活跃用户', value: '1,234', change: '+8%', trend: 'up' },
  { label: '商品总数', value: '3,456', change: '+3%', trend: 'up' },
  { label: '待处理', value: '23', change: '-5%', trend: 'down' }
])

const recentActivities = ref([
  { user: '张三', action: '新增商品', target: 'iPhone 15 Pro', time: '10分钟前', type: 'add' },
  { user: '李四', action: '处理订单', target: '订单 #20240128-001', time: '25分钟前', type: 'order' },
  { user: '王五', action: '更新库存', target: 'MacBook Pro 14"', time: '1小时前', type: 'stock' },
  { user: '赵六', action: '审核通过', target: '用户注册申请', time: '2小时前', type: 'approve' }
])

onMounted(() => {
  if (!hasAccessToken()) {
    router.push('/login')
    return
  }
  const savedUser = localStorage.getItem('currentUser')
  if (savedUser) {
    currentUser.value = JSON.parse(savedUser)
  } else {
    currentUser.value.username = 'Admin'
  }
})

const handleMenuClick = (item) => {
  if (item.title === '用户管理') {
    router.push('/users')
  } else if (item.title === '商品管理') {
    router.push('/products')
  } else if (item.title === '订单管理') {
    router.push('/orders')
  } else if (item.title === '秒杀模拟') {
    router.push('/seckill-simulation')
  }
}

const getIconPath = (icon) => {
  const icons = {
    home: 'M3 3h7v7H3V3zm11 0h7v7h-7V3zm0 11h7v7h-7v-7zM3 14h7v7H3v-7z',
    users: 'M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2M9 7a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM23 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75',
    'shopping-cart': 'M6 2L3 6v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V6l-3-4zM3 6h18M16 10a4 4 0 0 1-8 0',
    box: 'M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16zM3.27 6.96L12 12.01l8.73-5.05M12 22.08V12',
    bolt: 'M13 2L3 14h9l-1 8 10-12h-9l1-8z',
    'chart-line': 'M18 20V10M12 20V4M6 20v-6M3 20h18',
    cog: 'M4 21v-7M4 10V3M12 21v-9M12 8V3M20 21v-5M20 12V3M1 14h6M9 8h6M17 16h6',
    'shield-alt': 'M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10zM9 12l2 2 4-4'
  }
  return icons[icon] || ''
}

const statIcons = [
  'M6 2L3 6v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V6l-3-4zM3 6h18M16 10a4 4 0 0 1-8 0',
  'M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2M9 7a4 4 0 1 0 0-8 4 4 0 0 0 0 8z',
  'M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z',
  'M12 22a10 10 0 1 0 0-20 10 10 0 0 0 0 20zM12 8v4M12 16h.01'
]
</script>

<template>
  <div class="dashboard-container">
    <PageHeader title="控制台" :show-back="false" />

    <div class="dashboard-content">
      <main class="dashboard-main">
        <section class="page-intro">
          <div class="intro-text">
            <h2 class="intro-title">早安，{{ currentUser.username }}</h2>
            <p class="intro-meta">{{ todayText }} · 系统运行平稳</p>
          </div>
          <div class="intro-status">
            <span class="status-dot"></span>
            <span>服务状态正常</span>
          </div>
        </section>

        <section class="stats-grid">
          <div class="stat-card" v-for="(stat, index) in systemStats" :key="stat.label">
            <div class="stat-head">
              <span class="stat-label">{{ stat.label }}</span>
              <span class="stat-icon">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                  <path :d="statIcons[index]" />
                </svg>
              </span>
            </div>
            <div class="stat-body">
              <div class="stat-value-group">
                <span class="stat-value">{{ stat.value }}</span>
                <span class="stat-change" :class="stat.trend">
                  <svg width="11" height="11" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4">
                    <polyline v-if="stat.trend === 'up'" points="18 15 12 9 6 15"/>
                    <polyline v-else points="6 9 12 15 18 9"/>
                  </svg>
                  {{ stat.change }}
                </span>
              </div>
              <svg width="64" height="26" viewBox="0 0 64 26" fill="none" stroke="currentColor" stroke-width="1.6" class="sparkline" :class="stat.trend">
                <path d="M1 21 Q12 17 21 19 T42 9 T63 4" v-if="stat.trend === 'up'" />
                <path d="M1 4 Q12 9 21 13 T42 18 T63 22" v-else />
              </svg>
            </div>
          </div>
        </section>

        <div class="dashboard-grid">
          <section class="panel quick-panel">
            <div class="panel-header">
              <h3 class="panel-title">快捷功能</h3>
              <button class="text-btn">查看全部</button>
            </div>
            <div class="quick-grid">
              <button
                v-for="item in menuItems"
                :key="item.title"
                class="quick-item"
                @click="handleMenuClick(item)"
              >
                <span class="quick-icon">
                  <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <path :d="getIconPath(item.icon)"/>
                  </svg>
                </span>
                <span class="quick-info">
                  <span class="quick-title">{{ item.title }}</span>
                  <span class="quick-desc">{{ item.description }}</span>
                </span>
                <svg class="quick-arrow" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                  <line x1="5" y1="12" x2="19" y2="12"/>
                  <polyline points="12 5 19 12 12 19"/>
                </svg>
              </button>
            </div>
          </section>

          <section class="panel activity-panel">
            <div class="panel-header">
              <h3 class="panel-title">最近动态</h3>
              <button class="text-btn icon-only" title="刷新">
                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                  <path d="M23 4v6h-6M1 20v-6h6"/>
                  <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15"/>
                </svg>
              </button>
            </div>
            <div class="activity-list">
              <div
                v-for="(activity, index) in recentActivities"
                :key="index"
                class="activity-item"
              >
                <span class="activity-dot" :class="activity.type"></span>
                <div class="activity-content">
                  <div class="activity-line">
                    <span class="activity-user">{{ activity.user }}</span>
                    <span class="activity-action">{{ activity.action }}</span>
                    <span class="activity-target">{{ activity.target }}</span>
                  </div>
                  <div class="activity-time">{{ activity.time }}</div>
                </div>
              </div>
            </div>
          </section>
        </div>
      </main>
    </div>
  </div>
</template>

<style scoped>
.dashboard-container {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: var(--bg-primary);
  font-family: var(--font-sans);
}

.dashboard-content {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: 24px 28px 72px;
}

.dashboard-main {
  max-width: 1280px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 页面引导 */
.page-intro {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 4px;
}

.intro-title {
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.01em;
  margin: 0 0 4px;
  font-family: var(--font-display);
}

.intro-meta {
  font-size: 13px;
  color: var(--text-tertiary);
  margin: 0;
}

.intro-status {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 12px;
  color: var(--text-secondary);
  padding: 5px 10px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-full);
  background: var(--bg-secondary);
  font-family: var(--font-mono);
}

html[data-style="ops"] .intro-status {
  border-radius: var(--radius-sm);
  text-transform: uppercase;
  letter-spacing: 0.04em;
  font-size: 11px;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--success-color);
}

html[data-style="ops"] .status-dot {
  border-radius: 1px;
}

/* 指标卡 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.stat-card {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-lg);
  padding: 16px 18px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  transition: border-color var(--transition-fast), box-shadow var(--transition-fast);
}

.stat-card:hover {
  border-color: var(--border-strong);
  box-shadow: var(--shadow-sm);
}

html[data-style="ops"] .stat-card,
html[data-style="ops"] .panel {
  border-color: var(--border-strong);
  box-shadow: var(--shadow-md);
}

.stat-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-label {
  font-size: 12px;
  font-weight: 500;
  color: var(--text-secondary);
  letter-spacing: 0.01em;
}

html[data-style="ops"] .stat-label {
  font-family: var(--font-mono);
  text-transform: uppercase;
  letter-spacing: 0.08em;
  font-size: 11px;
  color: var(--text-tertiary);
}

.stat-icon {
  width: 28px;
  height: 28px;
  border-radius: var(--radius-sm);
  background: var(--bg-tertiary);
  border: 1px solid var(--border-light);
  color: var(--text-tertiary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.stat-body {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 10px;
}

.stat-value-group {
  display: flex;
  align-items: baseline;
  gap: 8px;
  flex-wrap: wrap;
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: -0.02em;
  line-height: 1.1;
  font-variant-numeric: tabular-nums;
}

html[data-style="ops"] .stat-value {
  font-family: var(--font-mono);
  font-weight: 600;
}

.stat-change {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: 11px;
  font-weight: 600;
  padding: 1px 5px;
  border-radius: var(--radius-sm);
  font-family: var(--font-mono);
}

.stat-change.up {
  color: var(--success-color);
  background: var(--success-light);
}

.stat-change.down {
  color: var(--danger-color);
  background: var(--danger-light);
}

.sparkline {
  flex-shrink: 0;
  opacity: 0.55;
}

.sparkline.up {
  color: var(--success-color);
}

.sparkline.down {
  color: var(--danger-color);
}

/* 内容网格 */
.dashboard-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.75fr) minmax(300px, 1fr);
  gap: 14px;
  align-items: start;
}

.panel {
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-lg);
  padding: 16px 18px 18px;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 12px;
  margin-bottom: 14px;
  border-bottom: 1px solid var(--border-light);
}

.panel-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
  font-family: var(--font-display);
}

html[data-style="ops"] .panel-title {
  font-family: var(--font-mono);
  text-transform: uppercase;
  letter-spacing: 0.06em;
  font-size: 12px;
}

.text-btn {
  border: none;
  background: transparent;
  color: var(--text-tertiary);
  font-size: 12px;
  cursor: pointer;
  padding: 2px 4px;
  border-radius: var(--radius-sm);
  transition: color var(--transition-fast);
}

.text-btn:hover {
  color: var(--accent-primary);
}

.text-btn.icon-only {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  padding: 0;
}

/* 快捷功能 */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
}

.quick-item {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 10px 12px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  cursor: pointer;
  text-align: left;
  transition: background var(--transition-fast), border-color var(--transition-fast);
  font-family: inherit;
}

.quick-item:hover {
  background: var(--bg-tertiary);
  border-color: var(--border-color);
}

.quick-icon {
  width: 30px;
  height: 30px;
  border-radius: var(--radius-sm);
  background: var(--bg-tertiary);
  color: var(--text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: background var(--transition-fast), color var(--transition-fast);
}

.quick-item:hover .quick-icon {
  background: var(--accent-light);
  color: var(--accent-primary);
}

.quick-info {
  display: flex;
  flex-direction: column;
  gap: 1px;
  min-width: 0;
  flex: 1;
}

.quick-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.35;
}

.quick-desc {
  font-size: 12px;
  color: var(--text-tertiary);
  line-height: 1.35;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.quick-arrow {
  color: var(--text-tertiary);
  opacity: 0;
  transform: translateX(-3px);
  transition: opacity var(--transition-fast), transform var(--transition-fast);
  flex-shrink: 0;
}

.quick-item:hover .quick-arrow {
  opacity: 1;
  transform: translateX(0);
  color: var(--accent-primary);
}

/* 最近动态 */
.activity-list {
  display: flex;
  flex-direction: column;
}

.activity-item {
  display: flex;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid var(--border-light);
}

.activity-item:first-child {
  padding-top: 2px;
}

.activity-item:last-child {
  border-bottom: none;
  padding-bottom: 2px;
}

.activity-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  margin-top: 6px;
  flex-shrink: 0;
  background: var(--text-tertiary);
}

html[data-style="ops"] .activity-dot {
  border-radius: 1px;
}

.activity-dot.add { background: var(--success-color); }
.activity-dot.order { background: var(--warning-color); }
.activity-dot.stock { background: var(--danger-color); }
.activity-dot.approve { background: var(--accent-primary); }

.activity-content {
  flex: 1;
  min-width: 0;
}

.activity-line {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.5;
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  align-items: baseline;
}

.activity-user {
  font-weight: 600;
  color: var(--text-primary);
}

.activity-target {
  color: var(--accent-primary);
  font-weight: 500;
}

.activity-time {
  font-size: 11px;
  color: var(--text-tertiary);
  margin-top: 2px;
  font-family: var(--font-mono);
}

html[data-style="shop"] .intro-title {
  font-size: 24px;
}

html[data-style="shop"] .panel {
  box-shadow: var(--shadow-sm);
}

html[data-style="shop"] .quick-item {
  border-color: var(--border-color);
}

@media (max-width: 1180px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .dashboard-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .dashboard-content {
    padding: 18px 16px 72px;
  }

  .page-intro {
    flex-direction: column;
    align-items: flex-start;
  }

  .stats-grid,
  .quick-grid {
    grid-template-columns: 1fr;
  }
}
</style>
