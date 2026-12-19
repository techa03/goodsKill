<template>
  <div class="shop-page">
    <!-- 确认弹窗 -->
    <ConfirmDialog
      :visible="showConfirmDialog"
      title="取消订单"
      message="确定要取消这个订单吗？"
      confirm-text="确定取消"
      cancel-text="再想想"
      @confirm="handleConfirmCancelOrder"
      @cancel="showConfirmDialog = false"
    />

    <ShopHeader active="orders" />

    <main class="page-main">
      <div class="page-heading">
        <div>
          <h1 class="page-title">我的订单</h1>
          <p class="page-sub">查看和管理您的所有订单</p>
        </div>
        <router-link to="/" class="btn-secondary">
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
            <path d="M10 19l-7-7m0 0l7-7m-7 7h18" />
          </svg>
          继续购物
        </router-link>
      </div>

      <!-- 订单状态筛选 -->
      <div class="status-tabs">
        <button
          v-for="status in orderStatuses"
          :key="status.value"
          class="status-tab"
          :class="{ active: activeStatus === status.value }"
          @click="activeStatus = status.value"
        >
          <span>{{ status.label }}</span>
          <span v-if="status.count > 0" class="status-count">{{ status.count }}</span>
        </button>
      </div>

      <!-- Loading State -->
      <div v-if="loading" class="orders-list">
        <div v-for="i in 3" :key="i" class="panel order-card skeleton-card">
          <div class="skeleton-row">
            <div class="skeleton-line shimmer" style="width: 180px; height: 16px"></div>
            <div class="skeleton-line shimmer" style="width: 70px"></div>
          </div>
          <div class="skeleton-body">
            <div class="skeleton-thumb shimmer"></div>
            <div class="skeleton-col">
              <div class="skeleton-line shimmer" style="width: 40%; height: 16px"></div>
              <div class="skeleton-line shimmer" style="width: 65%"></div>
              <div class="skeleton-line shimmer" style="width: 30%; height: 18px"></div>
            </div>
          </div>
        </div>
      </div>

      <!-- Error State -->
      <div v-else-if="error" class="state-box">
        <div class="state-icon danger">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
            <path d="M12 9v2m0 4h.01M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z" />
          </svg>
        </div>
        <p class="state-title">订单加载失败</p>
        <p class="state-desc">{{ error }}</p>
        <button @click="fetchOrderList" class="btn-primary">重新加载</button>
      </div>

      <!-- Empty State -->
      <div v-else-if="filteredOrders.length === 0" class="state-box">
        <div class="state-icon">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
            <path d="M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2M9 5a2 2 0 0 0 2 2h2a2 2 0 0 0 2-2M9 5a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2" />
          </svg>
        </div>
        <p class="state-title">暂无订单</p>
        <p class="state-desc">您还没有相关订单，快去选购心仪的商品吧</p>
        <router-link to="/" class="btn-primary">去购物</router-link>
      </div>

      <!-- Orders List -->
      <div v-else class="orders-list">
        <article
          v-for="order in filteredOrders"
          :key="order.id"
          class="panel order-card"
        >
          <!-- Order Header -->
          <div class="order-head">
            <div class="order-head-left">
              <span class="order-id-label">订单号</span>
              <span class="order-id">{{ order.id }}</span>
              <span class="order-time">{{ formatTime(order.createTime) }}</span>
            </div>
            <span class="status-pill" :class="getStatusStyle(order.status)">
              <span class="status-dot" :class="getStatusDotColor(order.status)"></span>
              {{ getStatusText(order.status) }}
            </span>
          </div>

          <!-- Order Content -->
          <div class="order-body">
            <div class="order-thumb">
              <img
                :src="order.goodsImg || 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=200&h=200&fit=crop'"
                :alt="order.goodsName"
              />
            </div>

            <div class="order-info">
              <h3 class="order-goods-name">{{ order.goodsName || '商品名称' }}</h3>
              <p class="order-goods-desc">{{ order.goodsTitle || '商品描述' }}</p>
              <div class="order-price-row">
                <span class="order-price">¥{{ order.seckillPrice || 0 }}</span>
                <span class="order-price-old">¥{{ (order.seckillPrice || 0) * 1.2 }}</span>
                <span class="badge badge-accent">-20%</span>
              </div>
            </div>

            <div class="order-actions">
              <router-link :to="`/order/${order.id}`" class="btn-secondary btn-sm">查看详情</router-link>
              <button
                v-if="order.status === 0 || order.status === 1"
                @click="handlePay(order)"
                class="btn-primary btn-sm"
              >
                立即支付
              </button>
              <button
                v-if="order.status === 0 || order.status === 1"
                @click="handleCancelOrder(order)"
                class="btn-danger-outline btn-sm"
              >
                取消订单
              </button>
              <button
                v-if="order.status === 2"
                class="btn-secondary btn-sm"
              >
                查看物流
              </button>
            </div>
          </div>

          <!-- Order Footer -->
          <div class="order-foot">
            <div class="order-total">
              <span>共 <strong>1</strong> 件商品</span>
              <span>实付 <strong class="order-total-price">¥{{ order.seckillPrice || 0 }}</strong></span>
            </div>
            <div class="order-safe">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
              </svg>
              安全支付保障
            </div>
          </div>
        </article>

        <!-- 分页控件 -->
        <div v-if="total > 0" class="pagination-bar">
          <span class="pagination-info">第 {{ currentPage }} / {{ totalPages }} 页</span>
          <nav class="pagination-nav">
            <button
              class="page-btn"
              @click="handlePageChange(1)"
              :disabled="currentPage === 1"
              title="首页"
            >
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M11 19l-7-7 7-7m8 14l-7-7 7-7" />
              </svg>
            </button>
            <button
              class="page-btn"
              @click="handlePageChange(currentPage - 1)"
              :disabled="currentPage === 1"
              title="上一页"
            >
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M15 19l-7-7 7-7" />
              </svg>
            </button>
            <span class="page-indicator">{{ currentPage }} / {{ totalPages }}</span>
            <button
              class="page-btn"
              @click="handlePageChange(currentPage + 1)"
              :disabled="currentPage === totalPages"
              title="下一页"
            >
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M9 5l7 7-7 7" />
              </svg>
            </button>
            <button
              class="page-btn"
              @click="handlePageChange(totalPages)"
              :disabled="currentPage === totalPages"
              title="末页"
            >
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M13 5l7 7-7 7M5 5l7 7-7 7" />
              </svg>
            </button>
          </nav>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../api'
import { useUserStore, useOrderStore } from '../stores'
import ConfirmDialog from '../components/ConfirmDialog.vue'
import ShopHeader from '../components/ShopHeader.vue'

const router = useRouter()
const { updateUserInfo } = useUserStore()
const { orderList, loading, error, setOrderList, setLoading, setError } = useOrderStore()

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    const response = await api.getCustomerUserInfo()
    if (response.code === 0 || response.code === 200) {
      updateUserInfo(response.data)
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const activeStatus = ref('all')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const totalPages = ref(0)
const showConfirmDialog = ref(false)
const currentOrder = ref(null)

const orderStatuses = [
  { label: '全部订单', value: 'all', count: 0 },
  { label: '待支付', value: '1', count: 0 },
  { label: '已支付', value: '2', count: 0 },
  { label: '已取消', value: '3', count: 0 },
]

const formatTime = (timestamp) => {
  if (!timestamp) return '未知时间'
  const date = new Date(timestamp)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const getStatusStyle = (state) => {
  const styles = {
    0: 'is-pending',
    1: 'is-pending',
    2: 'is-paid',
    3: 'is-cancelled',
  }
  return styles[state] || ''
}

const getStatusDotColor = (state) => {
  return getStatusStyle(state)
}

const getStatusText = (state) => {
  const statusMap = {
    0: '待支付',
    1: '待支付',
    2: '已支付',
    3: '已取消',
  }
  return statusMap[state] || '未知状态'
}

const filteredOrders = computed(() => {
  if (activeStatus.value === 'all') {
    return orderList.value || []
  }
  const targetStatus = parseInt(activeStatus.value)
  return (orderList.value || []).filter(order => {
    const orderStatus = typeof order.status === 'string' ? parseInt(order.status) : order.status
    return orderStatus === targetStatus
  })
})

const handlePay = (order) => {
  router.push(`/order/${order.id}`)
}

const handleCancelOrder = (order) => {
  currentOrder.value = order
  showConfirmDialog.value = true
}

const handleConfirmCancelOrder = async () => {
  if (!currentOrder.value) return

  try {
    const response = await api.cancelOrder(currentOrder.value.id)
    if (response.code === 0 || response.code === 200) {
      showToastMessage('取消订单成功')
      // 重新获取订单列表
      fetchOrderList()
    } else {
      showToastMessage(response.message || response.msg || '取消订单失败')
    }
  } catch (err) {
    showToastMessage('取消订单失败，请稍后重试')
    console.error('取消订单失败:', err)
  } finally {
    showConfirmDialog.value = false
    currentOrder.value = null
  }
}

const showToastMessage = (message) => {
  const toast = document.createElement('div')
  toast.className = 'shop-toast is-success'
  toast.innerHTML = `
    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="color: var(--success)">
      <path d="M5 13l4 4L19 7" />
    </svg>
    <span style="color: var(--text-primary)">${message}</span>
  `
  document.body.appendChild(toast)

  setTimeout(() => {
    toast.style.opacity = '0'
    toast.style.transition = 'opacity 0.25s ease'
    setTimeout(() => {
      document.body.removeChild(toast)
    }, 250)
  }, 2000)
}

const fetchOrderList = async () => {
  setLoading(true)
  setError(null)
  try {
    const response = await api.getOrderList({
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      sortField: 'createTime',
      sortOrder: 'desc'
    })
    if (response.code === 0 || response.code === 200) {
      setOrderList(Array.isArray(response.data.records) ? response.data.records : [])
      total.value = response.data.total || 0
      totalPages.value = response.data.pages || 0

      // Update counts
      const orders = response.data.records || []
      orderStatuses[1].count = orders.filter(o => {
        const status = typeof o.status === 'string' ? parseInt(o.status) : o.status
        return status === 0 || status === 1
      }).length
      orderStatuses[2].count = orders.filter(o => {
        const status = typeof o.status === 'string' ? parseInt(o.status) : o.status
        return status === 2
      }).length
      orderStatuses[3].count = orders.filter(o => {
        const status = typeof o.status === 'string' ? parseInt(o.status) : o.status
        return status === 3
      }).length
    } else {
      setError(response.message || response.msg)
    }
  } catch (err) {
    setError('获取订单列表失败，请稍后重试')
    console.error('获取订单列表失败:', err)
  } finally {
    setLoading(false)
  }
}

const handlePageChange = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    fetchOrderList()
  }
}

onMounted(() => {
  fetchOrderList()
  fetchUserInfo()
})
</script>

<style scoped>
.status-tabs {
  display: flex;
  gap: 6px;
  overflow-x: auto;
  padding-bottom: 12px;
  margin-bottom: 16px;
  border-bottom: 1px solid var(--border-color);
  scrollbar-width: none;
}

.status-tabs::-webkit-scrollbar {
  display: none;
}

.status-tab {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 32px;
  padding: 0 12px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  background: var(--bg-card);
  color: var(--text-secondary);
  font-size: 12px;
  cursor: pointer;
  white-space: nowrap;
  transition: background 0.15s ease, border-color 0.15s ease, color 0.15s ease;
}

.status-tab:hover {
  border-color: var(--border-strong);
  color: var(--text-primary);
}

.status-tab.active {
  background: var(--accent-primary);
  border-color: var(--accent-primary);
  color: var(--accent-contrast);
  font-weight: 600;
}

.status-count {
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  border-radius: var(--radius-full);
  background: var(--bg-tertiary);
  color: var(--text-secondary);
  font-size: 10px;
  font-family: var(--font-mono);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.status-tab.active .status-count {
  background: rgba(255, 255, 255, 0.22);
  color: #fff;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-card {
  padding: 0;
  overflow: hidden;
}

.order-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  padding: 11px 16px;
  background: var(--bg-tertiary);
  border-bottom: 1px solid var(--border-light);
}

.order-head-left {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  font-size: 12px;
}

.order-id-label {
  color: var(--text-muted);
}

.order-id {
  color: var(--text-primary);
  font-family: var(--font-mono);
  font-weight: 600;
}

.order-time {
  color: var(--text-muted);
  font-family: var(--font-mono);
  font-size: 11px;
}

.order-body {
  display: flex;
  gap: 16px;
  padding: 16px;
  align-items: center;
}

.order-thumb {
  width: 96px;
  height: 96px;
  flex-shrink: 0;
  overflow: hidden;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
}

.order-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.order-info {
  flex: 1;
  min-width: 0;
}

.order-goods-name {
  margin: 0 0 4px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.order-goods-desc {
  margin: 0 0 10px;
  font-size: 12px;
  color: var(--text-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.order-price-row {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 8px;
}

.order-price {
  font-family: var(--font-mono);
  font-size: 19px;
  font-weight: 700;
  color: var(--accent-primary);
}

.order-price-old {
  font-size: 12px;
  color: var(--text-muted);
  text-decoration: line-through;
  font-family: var(--font-mono);
}

.order-actions {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex-shrink: 0;
}

.order-actions > * {
  min-width: 92px;
}

.order-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
  padding: 10px 16px;
  background: var(--bg-tertiary);
  border-top: 1px solid var(--border-light);
  font-size: 12px;
  color: var(--text-muted);
}

.order-total {
  display: flex;
  align-items: center;
  gap: 18px;
}

.order-total strong {
  color: var(--text-primary);
  font-weight: 600;
}

.order-total-price {
  font-family: var(--font-mono);
  font-size: 14px;
  color: var(--accent-primary) !important;
}

.order-safe {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: var(--text-muted);
}

/* 分页 */
.pagination-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: 6px;
  padding: 12px 14px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
}

.pagination-info {
  font-size: 12px;
  color: var(--text-muted);
  font-family: var(--font-mono);
}

.pagination-nav {
  display: flex;
  align-items: center;
  gap: 6px;
}

.page-btn {
  width: 30px;
  height: 30px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
  cursor: pointer;
  transition: background 0.15s ease, border-color 0.15s ease, color 0.15s ease;
}

.page-btn:hover:not(:disabled) {
  background: var(--bg-tertiary);
  border-color: var(--border-strong);
  color: var(--text-primary);
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-indicator {
  min-width: 54px;
  text-align: center;
  font-size: 12px;
  color: var(--text-secondary);
  font-family: var(--font-mono);
}

/* 骨架 */
.skeleton-card {
  padding: 16px;
}

.skeleton-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 14px;
}

.skeleton-body {
  display: flex;
  gap: 16px;
  align-items: center;
}

.skeleton-thumb {
  width: 96px;
  height: 96px;
  border-radius: var(--radius-md);
  flex-shrink: 0;
}

.skeleton-col {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.skeleton-line {
  height: 12px;
  border-radius: var(--radius-sm);
}

@media (max-width: 720px) {
  .order-body {
    flex-wrap: wrap;
  }

  .order-actions {
    flex-direction: row;
    width: 100%;
  }

  .order-actions > * {
    flex: 1;
    min-width: 0;
  }
}
</style>
