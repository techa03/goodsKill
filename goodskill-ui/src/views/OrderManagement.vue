<script setup>
import {computed, onMounted, onUnmounted, ref} from 'vue'
import {useRouter} from 'vue-router'
import {createRequest, GLOBAL_ERROR_EVENT} from '../utils/request'
import PageHeader from '../components/PageHeader.vue'

const router = useRouter()
const API_BASE = '/api/order'

const api = createRequest(API_BASE)

const orders = ref([])
const loading = ref(false)
const searchParams = ref({
  orderId: '',
  seckillId: '',
  userPhone: '',
  userId: '',
  status: '',
  startTime: '',
  endTime: ''
})
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedOrders = ref([])

const totalPages = computed(() => {
  return Math.ceil(total.value / pageSize.value) || 1
})

const pageNumbers = computed(() => {
  const pages = []
  const totalP = totalPages.value
  const current = currentPage.value
  if (totalP <= 5) {
    for (let i = 1; i <= totalP; i++) pages.push(i)
    return pages
  }
  pages.push(1)
  if (current > 3) pages.push('...')
  const startPage = Math.max(2, current - 1)
  const endPage = Math.min(totalP - 1, current + 1)
  for (let i = startPage; i <= endPage; i++) pages.push(i)
  if (current < totalP - 2) pages.push('...')
  pages.push(totalP)
  return pages
})

const showDeleteModal = ref(false)
const deleteOrderId = ref(null)
const deleteType = ref('single') // 'single' or 'batch'

// 订单详情相关
const showDetailModal = ref(false)
const currentOrder = ref(null)
const detailLoading = ref(false)

// 全局通知
const globalNotice = ref({
  visible: false,
  type: 'error',
  message: ''
})
let noticeTimer = null

const fetchOrders = async () => {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value }

    // 处理订单ID
    if (searchParams.value.orderId !== '') {
      params.orderId = searchParams.value.orderId
    }

    // 处理秒杀ID
    if (searchParams.value.seckillId !== '') {
      const sid = Number(searchParams.value.seckillId)
      if (!Number.isNaN(sid)) params.seckillId = sid
    }

    // 处理用户手机
    if (searchParams.value.userPhone !== '') {
      params.userPhone = searchParams.value.userPhone
    }

    // 处理用户ID
    if (searchParams.value.userId !== '') {
      const uid = Number(searchParams.value.userId)
      if (!Number.isNaN(uid)) params.userId = uid
    }

    // 处理订单状态
    if (searchParams.value.status !== '') {
      const status = Number(searchParams.value.status)
      if (!Number.isNaN(status)) params.status = status
    }

    // 处理时间范围
    if (searchParams.value.startTime !== '') {
      params.startTime = searchParams.value.startTime
    }
    if (searchParams.value.endTime !== '') {
      params.endTime = searchParams.value.endTime
    }

    const response = await api.get('/admin/list', { params })
    const resData = response.data
    if (resData && resData.code === 0 && resData.data) {
      orders.value = Array.isArray(resData.data.records) ? resData.data.records : []
      total.value = Number(resData.data.total) >= 0 ? Number(resData.data.total) : 0
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchOrders()
}

const resetSearch = () => {
  searchParams.value = {
    orderId: '',
    seckillId: '',
    userPhone: '',
    userId: '',
    status: '',
    startTime: '',
    endTime: ''
  }
  currentPage.value = 1
  fetchOrders()
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchOrders()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  fetchOrders()
}

const openDeleteModal = (order) => {
  deleteType.value = 'single'
  deleteOrderId.value = order.id
  showDeleteModal.value = true
}

const openBatchDeleteModal = () => {
  if (selectedOrders.value.length === 0) return
  deleteType.value = 'batch'
  showDeleteModal.value = true
}

const closeModal = () => {
  showDeleteModal.value = false
  deleteOrderId.value = null
  if (deleteType.value === 'batch') {
    selectedOrders.value = []
  }
}

const confirmDelete = async () => {
  loading.value = true
  try {
    let response
    if (deleteType.value === 'single') {
      if (!deleteOrderId.value) return
      response = await api.delete('/admin/deleteById', { params: { id: deleteOrderId.value } })
    } else {
      if (selectedOrders.value.length === 0) return
      response = await api.delete('/admin/batch', { data: selectedOrders.value })
    }
    if (response && (response.data === true || response.status === 200)) {
      closeModal()
      if (deleteType.value === 'batch') {
        selectedOrders.value = []
      }
      fetchOrders()
    }
  } catch (error) {
    console.error('删除订单失败:', error)
  } finally {
    loading.value = false
  }
}

const toggleSelect = (orderId) => {
  const index = selectedOrders.value.indexOf(orderId)
  if (index === -1) selectedOrders.value.push(orderId)
  else selectedOrders.value.splice(index, 1)
}

const toggleSelectAll = () => {
  if (selectedOrders.value.length === orders.value.length) {
    selectedOrders.value = []
  } else {
    selectedOrders.value = orders.value.map(o => o.id)
  }
}

const isAllSelected = computed(() => orders.value.length > 0 && selectedOrders.value.length === orders.value.length)
const isIndeterminate = computed(() => selectedOrders.value.length > 0 && selectedOrders.value.length < orders.value.length)

const goBack = () => router.push('/dashboard')

const formatTime = (time) => {
  if (!time) return '-'
  const d = new Date(time)
  return Number.isNaN(d.getTime()) ? '-' : d.toLocaleString('zh-CN')
}

const statusText = (status) => {
  if (status == null || status === undefined) return '-'
  // 与后端 OrderStatusEnum 保持一致
  const map = { 1: '待支付', 2: '已支付', 3: '已取消' }
  return map[status] ?? `状态${status}`
}

// 订单详情相关函数
const openDetailModal = (order) => {
  currentOrder.value = order
  showDetailModal.value = true
  fetchOrderDetail(order.id)
}

const closeDetailModal = () => {
  showDetailModal.value = false
  currentOrder.value = null
}

const fetchOrderDetail = async (orderId) => {
  if (!orderId) return

  detailLoading.value = true
  try {
    const response = await api.get('/admin/detail', { params: { id: orderId } })
    const resData = response.data
    if (resData && resData.code === 0 && resData.data) {
      currentOrder.value = resData.data
    } else if (resData && resData.data) {
      currentOrder.value = resData.data
    }
  } catch (error) {
    console.error('获取订单详情失败:', error)
    showGlobalNotice('获取订单详情失败，请稍后重试', 'error')
  } finally {
    detailLoading.value = false
  }
}

// 全局通知函数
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

onMounted(() => {
  fetchOrders()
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
  <div class="order-management">
    <PageHeader title="订单管理" :show-back="true" @back="goBack" />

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

    <div class="toolbar">
      <div class="search-form">
        <div class="search-row">
          <div class="search-item">
            <label>订单 ID</label>
            <input type="text" v-model="searchParams.orderId" placeholder="输入订单 ID"/>
          </div>
          <div class="search-item">
            <label>秒杀 ID</label>
            <input type="number" v-model="searchParams.seckillId" placeholder="输入秒杀 ID"/>
          </div>
          <div class="search-item">
            <label>用户手机</label>
            <input type="text" v-model="searchParams.userPhone" placeholder="输入用户手机"/>
          </div>
          <div class="search-item">
            <label>用户 ID</label>
            <input type="number" v-model="searchParams.userId" placeholder="输入用户 ID"/>
          </div>
        </div>
        <div class="search-row">
          <div class="search-item">
            <label>订单状态</label>
            <select v-model="searchParams.status">
              <option value="">全部状态</option>
              <option value="1">待支付</option>
              <option value="2">已支付</option>
              <option value="3">已取消</option>
            </select>
          </div>
          <div class="search-item">
            <label>开始时间</label>
            <input type="datetime-local" v-model="searchParams.startTime"/>
          </div>
          <div class="search-item">
            <label>结束时间</label>
            <input type="datetime-local" v-model="searchParams.endTime"/>
          </div>
          <div class="search-item">
            <label>&nbsp;</label>
            <div class="search-actions">
              <button class="search-btn" @click="handleSearch" :disabled="loading">
                <svg v-if="loading" class="spinner" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10" stroke-opacity="0.25"/>
                  <path d="M12 2a10 10 0 0 1 10 10" stroke-linecap="round">
                    <animateTransform attributeName="transform" type="rotate" from="0 12 12" to="360 12 12" dur="1s" repeatCount="indefinite"/>
                  </path>
                </svg>
                <span v-else>搜索</span>
              </button>
              <button class="reset-btn" @click="resetSearch" :disabled="loading">重置</button>
              <button class="action-btn danger" @click="openBatchDeleteModal" :disabled="selectedOrders.length === 0">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="3 6 5 6 21 6"/>
                  <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                </svg>
                <span>批量删除</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="order-table-container">
      <div class="table-wrapper">
        <table class="order-table">
          <thead>
          <tr>
            <th class="checkbox-cell">
              <input type="checkbox" :checked="isAllSelected" :indeterminate="isIndeterminate" @change="toggleSelectAll"/>
            </th>
            <th class="id-cell">订单ID</th>
            <th class="seckill-cell">秒杀ID</th>
            <th class="phone-cell">用户手机</th>
            <th class="user-id-cell">用户ID</th>
            <th class="status-cell">状态</th>
            <th class="time-cell">创建时间</th>
            <th class="action-cell">操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-if="loading && orders.length === 0">
            <td colspan="8" class="loading-cell">
              <div class="loading-spinner">
                <svg class="spinner" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10" stroke-opacity="0.25"/>
                  <path d="M12 2a10 10 0 0 1 10 10" stroke-linecap="round">
                    <animateTransform attributeName="transform" type="rotate" from="0 12 12" to="360 12 12" dur="1s" repeatCount="indefinite"/>
                  </path>
                </svg>
                <span>加载中...</span>
              </div>
            </td>
          </tr>
          <tr v-else-if="orders.length === 0">
            <td colspan="8" class="empty-cell">
              <div class="empty-state">
                <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M6 2L3 6v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V6l-3-4zM3 6h18M16 10a4 4 0 0 1-8 0"/>
                </svg>
                <p>暂无订单数据</p>
              </div>
            </td>
          </tr>
          <template v-else>
            <tr v-for="order in orders" :key="order.id">
              <td class="checkbox-cell">
                <input type="checkbox" :checked="selectedOrders.includes(order.id)" @change="toggleSelect(order.id)"/>
              </td>
              <td class="id-cell">{{ order.id || '-' }}</td>
              <td class="seckill-cell">{{ order.seckillId ?? '-' }}</td>
              <td class="phone-cell">{{ order.userPhone || '-' }}</td>
              <td class="user-id-cell">{{ order.userId || '-' }}</td>
              <td class="status-cell">
                <span class="status-badge">{{ statusText(order.status) }}</span>
              </td>
              <td class="time-cell">{{ formatTime(order.createTime) }}</td>
              <td class="action-cell">
                <button class="icon-btn detail" @click="openDetailModal(order)" title="详情">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                    <circle cx="12" cy="12" r="3"/>
                  </svg>
                </button>
                <button class="icon-btn delete" @click="openDeleteModal(order)" title="删除">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="3 6 5 6 21 6"/>
                    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                  </svg>
                </button>
              </td>
            </tr>
          </template>
          </tbody>
        </table>
      </div>

      <div class="pagination" v-if="total > 0">
        <div class="pagination-info">
          显示 {{ (currentPage - 1) * pageSize + 1 }} 到 {{ Math.min(currentPage * pageSize, total) }} 条，共 {{ total }} 条
        </div>
        <div class="pagination-controls">
          <button
              class="page-btn page-btn--prev"
              :disabled="currentPage === 1"
              @click="handlePageChange(currentPage - 1)"
              aria-label="上一页"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="15 18 9 12 15 6"/>
            </svg>
          </button>
          <template v-for="(page, index) in pageNumbers" :key="index">
            <span v-if="page === '...'" class="page-ellipsis">...</span>
            <button
                v-else
                class="page-btn page-btn--number"
                :class="{ 'page-btn--active': page === currentPage }"
                @click="handlePageChange(page)"
                :aria-label="`第 ${page} 页`"
            >
              {{ page }}
            </button>
          </template>
          <button
              class="page-btn page-btn--next"
              :disabled="currentPage * pageSize >= total"
              @click="handlePageChange(currentPage + 1)"
              aria-label="下一页"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="9 18 15 12 9 6"/>
            </svg>
          </button>
          <div class="page-size-selector">
            <label for="pageSize" class="page-size-label">每页：</label>
            <select
                id="pageSize"
                class="page-size-select"
                v-model="pageSize"
                @change="handleSizeChange(pageSize)"
                aria-label="每页显示条数"
            >
              <option :value="10">10条</option>
              <option :value="20">20条</option>
              <option :value="50">50条</option>
            </select>
          </div>
        </div>
      </div>
    </div>

    <Teleport to="body">
      <Transition name="modal">
        <div class="modal-overlay" v-if="showDeleteModal" @click.self="closeModal">
          <div class="modal-container delete-modal">
            <button class="close-btn-absolute" @click="closeModal">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="18" y1="6" x2="6" y2="18"/>
                <line x1="6" y1="6" x2="18" y2="18"/>
              </svg>
            </button>
            <div class="modal-body">
              <div class="delete-warning">
                <div class="delete-icon-wrapper">
                  <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M3 6h18"/>
                    <path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/>
                    <path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"/>
                    <line x1="10" y1="11" x2="10" y2="17"/>
                    <line x1="14" y1="11" x2="14" y2="17"/>
                  </svg>
                </div>
                <h3>确认删除</h3>
                <p v-if="deleteType === 'single'">确定要删除该订单吗？此操作不可恢复。</p>
                <p v-else>确定要批量删除选中的 {{ selectedOrders.length }} 个订单吗？此操作不可恢复。</p>
              </div>
            </div>
            <div class="modal-footer centered">
              <button class="btn secondary large" @click="closeModal">取消</button>
              <button class="btn danger large" @click="confirmDelete" :disabled="loading">
                <svg v-if="loading" class="spinner" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10" stroke-opacity="0.25"/>
                  <path d="M12 2a10 10 0 0 1 10 10" stroke-linecap="round">
                    <animateTransform attributeName="transform" type="rotate" from="0 12 12" to="360 12 12" dur="1s" repeatCount="indefinite"/>
                  </path>
                </svg>
                <span v-else>确认删除</span>
              </button>
            </div>
          </div>
        </div>
      </Transition>

      <Transition name="modal">
        <div class="modal-overlay" v-if="showDetailModal" @click.self="closeDetailModal">
          <div class="modal-container detail-modal">
            <button class="close-btn-absolute" @click="closeDetailModal">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="18" y1="6" x2="6" y2="18"/>
                <line x1="6" y1="6" x2="18" y2="18"/>
              </svg>
            </button>
            <div class="modal-header">
              <h2>订单详情</h2>
            </div>
            <div class="modal-body">
              <div v-if="detailLoading" class="loading-spinner">
                <svg class="spinner" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10" stroke-opacity="0.25"/>
                  <path d="M12 2a10 10 0 0 1 10 10" stroke-linecap="round">
                    <animateTransform attributeName="transform" type="rotate" from="0 12 12" to="360 12 12" dur="1s" repeatCount="indefinite"/>
                  </path>
                </svg>
                <span>加载中...</span>
              </div>
              <div v-else-if="currentOrder" class="order-detail-content">
                <div class="detail-section">
                  <h3>基本信息</h3>
                  <div class="detail-grid">
                    <div class="detail-item">
                      <label>订单ID</label>
                      <span>{{ currentOrder.id || '-' }}</span>
                    </div>
                    <div class="detail-item">
                      <label>秒杀ID</label>
                      <span>{{ currentOrder.seckillId || '-' }}</span>
                    </div>
                    <div class="detail-item">
                      <label>订单状态</label>
                      <span>{{ statusText(currentOrder.status) }}</span>
                    </div>
                    <div class="detail-item">
                      <label>创建时间</label>
                      <span>{{ formatTime(currentOrder.createTime) }}</span>
                    </div>
                  </div>
                </div>

                <div class="detail-section">
                  <h3>用户信息</h3>
                  <div class="detail-grid">
                    <div class="detail-item">
                      <label>用户ID</label>
                      <span>{{ currentOrder.userId || '-' }}</span>
                    </div>
                    <div class="detail-item">
                      <label>用户手机</label>
                      <span>{{ currentOrder.userPhone || '-' }}</span>
                    </div>
                  </div>
                </div>

                <div class="detail-section">
                  <h3>商品信息</h3>
                  <div class="detail-grid">
                    <div class="detail-item">
                      <label>商品名称</label>
                      <span>{{ currentOrder.goodsName || '-' }}</span>
                    </div>
                    <div class="detail-item">
                      <label>商品价格</label>
                      <span>{{ currentOrder.goodsPrice || '-' }}</span>
                    </div>
                    <div class="detail-item">
                      <label>购买数量</label>
                      <span>{{ currentOrder.quantity || 1 }}</span>
                    </div>
                    <div class="detail-item">
                      <label>总价</label>
                      <span>{{ currentOrder.totalPrice || '-' }}</span>
                    </div>
                  </div>
                </div>

                <div class="detail-section">
                  <h3>支付信息</h3>
                  <div class="detail-grid">
                    <div class="detail-item">
                      <label>支付状态</label>
                      <span>{{ currentOrder.payStatus ? '已支付' : '未支付' }}</span>
                    </div>
                    <div class="detail-item">
                      <label>支付时间</label>
                      <span>{{ formatTime(currentOrder.payTime) }}</span>
                    </div>
                    <div class="detail-item">
                      <label>支付方式</label>
                      <span>{{ currentOrder.payMethod || '-' }}</span>
                    </div>
                    <div class="detail-item">
                      <label>交易号</label>
                      <span>{{ currentOrder.transactionId || '-' }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div v-else class="empty-state">
                <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M6 2L3 6v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V6l-3-4zM3 6h18M16 10a4 4 0 0 1-8 0"/>
                </svg>
                <p>暂无订单详情数据</p>
              </div>
            </div>
            <div class="modal-footer">
              <button class="btn secondary large" @click="closeDetailModal">关闭</button>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<style scoped>
.order-management {
  flex: 1;
  background: var(--bg-primary);
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.toolbar {
  padding: 14px 24px;
  background: var(--bg-secondary);
  border-bottom: 1px solid var(--border-color);
}

.search-form {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.search-row {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  align-items: end;
}

.search-item {
  display: flex;
  flex-direction: column;
  gap: 5px;
  min-width: 0;
}

.search-item label {
  font-size: 12px;
  font-weight: 500;
  color: var(--text-secondary);
}

.search-item input,
.search-item select {
  width: 100%;
  height: 34px;
  padding: 0 10px;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  color: var(--text-primary);
  font-size: 13px;
  transition: border-color var(--transition-fast), box-shadow var(--transition-fast);
}

.search-item input:focus,
.search-item select:focus {
  outline: none;
  border-color: var(--accent-primary);
  box-shadow: var(--focus-ring);
  background: var(--bg-secondary);
}

.search-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 34px;
}

.search-btn,
.reset-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 34px;
  padding: 0 14px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: background var(--transition-fast), border-color var(--transition-fast), color var(--transition-fast);
  white-space: nowrap;
}

.search-btn {
  border: 1px solid var(--accent-primary);
  background: var(--accent-primary);
  color: var(--accent-contrast);
}

.search-btn:hover:not(:disabled) {
  background: var(--accent-hover);
  border-color: var(--accent-hover);
}

.reset-btn {
  background: var(--bg-secondary);
  color: var(--text-secondary);
  border: 1px solid var(--border-color);
}

.reset-btn:hover:not(:disabled) {
  background: var(--bg-tertiary);
  color: var(--text-primary);
  border-color: var(--border-strong);
}

.action-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  height: 34px;
  padding: 0 12px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  white-space: nowrap;
  transition: background var(--transition-fast), border-color var(--transition-fast), opacity var(--transition-fast);
}

.action-btn.danger {
  background: var(--danger-light);
  color: var(--danger-color);
  border: 1px solid var(--danger-color);
}

.action-btn.danger:hover:not(:disabled) {
  opacity: 0.9;
}

.search-btn:disabled,
.reset-btn:disabled,
.action-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.order-table-container {
  flex: 1;
  padding: 16px 24px 20px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  position: relative;
  min-height: 0;
}

.table-wrapper {
  flex: 1;
  overflow: auto;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md) var(--radius-md) 0 0;
  border-bottom: none;
  max-height: calc(100vh - 300px);
  min-height: 300px;
}

.order-table {
  width: 100%;
  border-collapse: collapse;
}

.order-table th,
.order-table td {
  padding: 10px 14px;
  text-align: left;
  border-bottom: 1px solid var(--border-light);
}

.order-table th {
  background: var(--bg-tertiary);
  color: var(--text-secondary);
  font-weight: 500;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  position: sticky;
  top: 0;
  z-index: 10;
}

.order-table tbody tr {
  transition: background 0.15s ease;
}

.order-table tbody tr:hover {
  background: var(--bg-tertiary);
}

.checkbox-cell {
  width: 44px;
}

.checkbox-cell input {
  width: 16px;
  height: 16px;
  accent-color: var(--accent-primary);
  cursor: pointer;
}

.id-cell,
.seckill-cell,
.user-id-cell {
  width: 90px;
  color: var(--text-tertiary);
  font-size: 13px;
  font-variant-numeric: tabular-nums;
}

.phone-cell {
  min-width: 130px;
  font-size: 13px;
}

.status-cell {
  width: 96px;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 500;
  background: var(--bg-tertiary);
  color: var(--text-secondary);
  border: 1px solid var(--border-color);
}

.time-cell {
  min-width: 160px;
  color: var(--text-tertiary);
  font-size: 13px;
  font-variant-numeric: tabular-nums;
}

.action-cell {
  width: 90px;
  white-space: nowrap;
}

.icon-btn {
  width: 26px;
  height: 26px;
  border: none;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: background var(--transition-fast), color var(--transition-fast);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-right: 4px;
}

.icon-btn.detail {
  background: var(--accent-light);
  color: var(--accent-primary);
}

.icon-btn.detail:hover {
  background: var(--accent-primary);
  color: var(--accent-contrast);
}

.icon-btn.delete {
  background: var(--danger-light);
  color: var(--danger-color);
}

.icon-btn.delete:hover {
  background: var(--danger-color);
  color: #fff;
}

.loading-cell,
.empty-cell {
  text-align: center;
  padding: 60px 20px !important;
}

.loading-spinner {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  color: var(--text-secondary);
}

.spinner {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  color: var(--text-tertiary);
}

.empty-state svg {
  opacity: 0.4;
}

.empty-state p {
  font-size: 13px;
}

.pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 20px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: 0 0 var(--radius-md) var(--radius-md);
  position: sticky;
  bottom: 0;
  z-index: 20;
}

.pagination-info {
  color: var(--text-tertiary);
  font-size: 13px;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.page-btn {
  width: 30px;
  height: 30px;
  border: 1px solid var(--border-color);
  background: var(--bg-secondary);
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
  cursor: pointer;
  transition: background var(--transition-fast), color var(--transition-fast), border-color var(--transition-fast);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 500;
}

.page-btn:hover:not(:disabled) {
  background: var(--bg-tertiary);
  color: var(--text-primary);
  border-color: var(--border-strong);
}

.page-btn--active {
  background: var(--accent-primary);
  color: var(--accent-contrast);
  border-color: var(--accent-primary);
}

.page-btn--active:hover {
  background: var(--accent-hover);
  border-color: var(--accent-hover);
  color: var(--accent-contrast);
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-ellipsis {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  color: var(--text-tertiary);
  font-size: 13px;
}

.page-size-selector {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-left: 8px;
  padding-left: 10px;
  border-left: 1px solid var(--border-color);
}

.page-size-label {
  color: var(--text-secondary);
  font-size: 12px;
  white-space: nowrap;
}

.page-size-select {
  padding: 5px 8px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
  font-size: 12px;
  cursor: pointer;
}

.page-size-select:focus {
  outline: none;
  border-color: var(--accent-primary);
  box-shadow: var(--focus-ring);
}

/* 提示条 */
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
  background: var(--danger-light);
  color: var(--danger-color);
  border: 1px solid var(--danger-color);
}

/* 弹窗 */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.42);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-container {
  position: relative;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-lg);
  width: 100%;
  max-width: 420px;
  box-shadow: var(--shadow-xl);
  animation: modalSlideIn 0.18s ease-out;
  overflow: hidden;
}

.detail-modal {
  max-width: 640px;
}

@keyframes modalSlideIn {
  from {
    opacity: 0;
    transform: translateY(-8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
}

.modal-header h2,
.modal-header h3 {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.modal-body {
  padding: 20px;
  max-height: 70vh;
  overflow-y: auto;
}

.order-detail-content {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.detail-section h3 {
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.04em;
  margin: 0 0 10px;
  padding-bottom: 6px;
  border-bottom: 1px solid var(--border-light);
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px 20px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.detail-item label {
  font-size: 11px;
  color: var(--text-tertiary);
}

.detail-item span {
  font-size: 13px;
  color: var(--text-primary);
  word-break: break-all;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding: 14px 20px;
  border-top: 1px solid var(--border-color);
}

.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 8px 16px;
  border: 1px solid transparent;
  border-radius: var(--radius-sm);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: background var(--transition-fast), border-color var(--transition-fast), color var(--transition-fast);
  min-width: 72px;
}

.btn.secondary {
  background: var(--bg-secondary);
  color: var(--text-secondary);
  border-color: var(--border-color);
}

.btn.secondary:hover {
  background: var(--bg-tertiary);
  color: var(--text-primary);
  border-color: var(--border-strong);
}

.btn.danger {
  background: var(--danger-color);
  color: #fff;
}

.btn.danger:hover:not(:disabled) {
  opacity: 0.9;
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.close-btn-absolute {
  position: absolute;
  top: 14px;
  right: 14px;
  width: 28px;
  height: 28px;
  border: none;
  background: transparent;
  border-radius: var(--radius-sm);
  color: var(--text-tertiary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background var(--transition-fast), color var(--transition-fast);
  z-index: 10;
}

.close-btn-absolute:hover {
  background: var(--bg-tertiary);
  color: var(--text-primary);
}

.delete-modal .modal-body {
  padding: 32px 28px 16px;
}

.delete-warning {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.delete-icon-wrapper {
  width: 52px;
  height: 52px;
  border-radius: var(--radius-md);
  background: var(--danger-light);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
  color: var(--danger-color);
}

.delete-icon-wrapper svg {
  width: 26px;
  height: 26px;
}

.delete-warning h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 8px;
}

.delete-warning p {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.6;
  margin: 0;
  max-width: 280px;
}

.modal-footer.centered {
  justify-content: center;
  padding: 12px 28px 24px;
  border-top: none;
  gap: 10px;
}

.btn.large {
  padding: 9px 22px;
  min-width: 96px;
}

.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.18s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

@media (max-width: 1100px) {
  .search-row {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .toolbar {
    padding: 12px 16px;
  }

  .search-row {
    grid-template-columns: 1fr;
  }

  .order-table-container {
    padding: 12px 16px 16px;
  }

  .pagination {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
    padding: 12px 16px;
  }

  .pagination-info {
    text-align: center;
  }

  .pagination-controls {
    justify-content: center;
  }

  .page-size-selector {
    margin-left: 0;
    padding-left: 0;
    border-left: none;
  }

  .detail-grid {
    grid-template-columns: 1fr;
  }

  .modal-container {
    margin: 16px;
    max-width: calc(100vw - 32px);
  }
}
</style>
