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

    <main class="page-main narrow">
      <nav class="breadcrumb">
        <router-link to="/">首页</router-link>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M9 5l7 7-7 7" />
        </svg>
        <router-link to="/orders">我的订单</router-link>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M9 5l7 7-7 7" />
        </svg>
        <span class="current">订单详情</span>
      </nav>

      <!-- Loading State -->
      <div v-if="loading" class="panel detail-skeleton">
        <div class="skeleton-line shimmer" style="width: 28%; height: 22px"></div>
        <div class="skeleton-line shimmer" style="width: 20%"></div>
        <div class="skeleton-body">
          <div class="skeleton-thumb shimmer"></div>
          <div class="skeleton-col">
            <div class="skeleton-line shimmer" style="width: 55%; height: 18px"></div>
            <div class="skeleton-line shimmer" style="width: 40%"></div>
            <div class="skeleton-line shimmer" style="width: 25%; height: 18px"></div>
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
        <button @click="fetchOrderDetail" class="btn-primary">重新加载</button>
      </div>

      <!-- Order Detail Content -->
      <template v-else-if="currentOrder">
        <!-- 状态与进度 -->
        <section class="panel status-card">
          <div class="status-head">
            <div>
              <h1 class="page-title">订单详情</h1>
              <div class="order-id-row">
                <span>订单号</span>
                <code>{{ currentOrder.id }}</code>
                <button @click="copyOrderId" class="copy-btn" title="复制订单号">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <rect x="9" y="9" width="11" height="11" rx="2" />
                    <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1" />
                  </svg>
                </button>
              </div>
            </div>
            <span class="status-pill" :class="getStatusStyle(currentOrder.state)">
              <span class="status-dot" :class="getStatusDotColor(currentOrder.state)"></span>
              {{ currentOrder.stateDesc || '待支付' }}
            </span>
          </div>

          <div class="steps">
            <div class="steps-line"></div>
            <div
              v-for="(step, index) in orderSteps"
              :key="index"
              class="step"
              :class="{ completed: step.completed }"
            >
              <div class="step-dot">
                <svg v-if="step.completed" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4">
                  <path d="M5 13l4 4L19 7" />
                </svg>
                <span v-else>{{ index + 1 }}</span>
              </div>
              <span class="step-label">{{ step.label }}</span>
              <span v-if="step.time" class="step-time">{{ step.time }}</span>
            </div>
          </div>
        </section>

        <div class="detail-columns">
          <!-- 左侧：商品与订单信息 -->
          <div class="detail-main">
            <section class="panel">
              <div class="panel-head">
                <h3 class="panel-title">商品信息</h3>
              </div>
              <div class="product-row">
                <div class="product-thumb">
                  <img
                    :src="currentOrder.goodsImg || 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=200&h=200&fit=crop'"
                    :alt="currentOrder.goodsName"
                  />
                </div>
                <div class="product-info">
                  <h4>{{ currentOrder.goodsName || '商品名称' }}</h4>
                  <p>{{ currentOrder.goodsTitle || '商品描述' }}</p>
                  <div class="price-row">
                    <span class="price-now">¥{{ currentOrder.seckillPrice || 0 }}</span>
                    <span class="price-old">¥{{ (currentOrder.seckillPrice || 0) * 1.2 }}</span>
                    <span class="badge badge-accent">-20%</span>
                  </div>
                </div>
              </div>
            </section>

            <section class="panel">
              <div class="panel-head">
                <h3 class="panel-title">订单信息</h3>
              </div>
              <div class="kv-grid">
                <div class="kv">
                  <span>订单编号</span>
                  <strong class="mono">{{ currentOrder.id }}</strong>
                </div>
                <div class="kv">
                  <span>创建时间</span>
                  <strong>{{ formatTime(currentOrder.createTime) }}</strong>
                </div>
                <div class="kv">
                  <span>用户手机</span>
                  <strong class="mono">{{ maskPhone(currentOrder.userPhone) }}</strong>
                </div>
                <div class="kv">
                  <span>支付方式</span>
                  <strong>{{ currentOrder.alipayTradeNo ? '支付宝' : '待支付' }}</strong>
                </div>
                <div v-if="currentOrder.alipayTradeNo" class="kv">
                  <span>支付流水</span>
                  <strong class="mono">{{ currentOrder.alipayTradeNo }}</strong>
                </div>
                <div class="kv">
                  <span>订单状态</span>
                  <strong class="status-text" :class="getStatusTextColor(currentOrder.state)">
                    {{ currentOrder.stateDesc || '待支付' }}
                  </strong>
                </div>
              </div>
            </section>
          </div>

          <!-- 右侧：支付与帮助 -->
          <aside class="detail-side">
            <section class="panel">
              <div class="panel-head">
                <h3 class="panel-title">支付信息</h3>
              </div>
              <div class="amount-list">
                <div class="amount-row">
                  <span>商品金额</span>
                  <span>¥{{ (currentOrder.seckillPrice || 0) * 1.2 }}</span>
                </div>
                <div class="amount-row">
                  <span>优惠金额</span>
                  <span class="amount-discount">-¥{{ ((currentOrder.seckillPrice || 0) * 0.2).toFixed(2) }}</span>
                </div>
                <div class="amount-row">
                  <span>运费</span>
                  <span>¥0.00</span>
                </div>
                <div class="amount-total">
                  <span>实付金额</span>
                  <strong>¥{{ currentOrder.seckillPrice || 0 }}</strong>
                </div>
              </div>

              <div class="side-actions">
                <button
                  v-if="currentOrder.state === 1"
                  @click="handlePay"
                  :disabled="isPaying"
                  class="btn-primary btn-lg pay-btn"
                >
                  <span v-if="isPaying" class="btn-spinner"></span>
                  <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <rect x="2" y="5" width="20" height="14" rx="2" />
                    <path d="M2 10h20" />
                  </svg>
                  {{ isPaying ? '支付中...' : '立即支付' }}
                </button>
                <button
                  v-if="currentOrder.state === 1"
                  @click="handleCancelOrder"
                  class="btn-danger-outline"
                >
                  取消订单
                </button>
                <button
                  v-if="currentOrder.state === 2"
                  class="btn-secondary"
                >
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M5 13l4 4L19 7" />
                  </svg>
                  确认收货
                </button>
                <router-link to="/orders" class="btn-secondary">
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <path d="M10 19l-7-7m0 0l7-7m-7 7h18" />
                  </svg>
                  返回订单列表
                </router-link>
              </div>
            </section>

            <section class="panel">
              <div class="panel-head">
                <h3 class="panel-title">需要帮助</h3>
              </div>
              <div class="help-list">
                <a href="#">
                  <span class="help-icon">
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                      <circle cx="12" cy="12" r="9" />
                      <path d="M9.5 9a2.5 2.5 0 1 1 3.5 2.3c-.7.4-1 .9-1 1.7M12 17h.01" />
                    </svg>
                  </span>
                  常见问题
                </a>
                <a href="#">
                  <span class="help-icon">
                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                      <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
                    </svg>
                  </span>
                  联系客服
                </a>
              </div>
            </section>
          </aside>
        </div>
      </template>

      <!-- Empty State -->
      <div v-else class="state-box">
        <div class="state-icon">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
            <path d="M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2M9 5a2 2 0 0 0 2 2h2a2 2 0 0 0 2-2M9 5a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2" />
          </svg>
        </div>
        <p class="state-title">订单不存在</p>
        <p class="state-desc">该订单可能已删除或不存在</p>
        <router-link to="/orders" class="btn-primary">返回订单列表</router-link>
      </div>
    </main>

    <!-- Toast Notification -->
    <Transition name="fade">
      <div v-if="showToast" class="shop-toast is-success">
        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="color: var(--success)">
          <path d="M5 13l4 4L19 7" />
        </svg>
        <span>{{ toastMessage }}</span>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { api } from '../api'
import { useOrderStore } from '../stores'
import ConfirmDialog from '../components/ConfirmDialog.vue'
import ShopHeader from '../components/ShopHeader.vue'

const router = useRouter()
const route = useRoute()
const { currentOrder, loading, error, setCurrentOrder, setLoading, setError } = useOrderStore()

const orderId = computed(() => route.params.id)
const isPaying = ref(false)
const showToast = ref(false)
const toastMessage = ref('')
const showConfirmDialog = ref(false)

const orderSteps = computed(() => {
  const state = currentOrder.value?.state || 1
  // 已取消订单显示特殊流程
  if (state === 3) {
    return [
      { label: '提交订单', completed: true, time: formatTime(currentOrder.value?.createTime) },
      { label: '订单取消', completed: true, time: formatTime(currentOrder.value?.updateTime) },
    ]
  }
  return [
    { label: '提交订单', completed: true, time: formatTime(currentOrder.value?.createTime) },
    { label: '支付订单', completed: state >= 2, time: state >= 2 ? formatTime(currentOrder.value?.payCompleteTime) : '' },
    { label: '商家发货', completed: state >= 3, time: '' },
    { label: '确认收货', completed: state >= 4, time: '' },
  ]
})

const formatTime = (timestamp) => {
  if (!timestamp) return ''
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

const maskPhone = (phone) => {
  if (!phone) return '未知'
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

const getStatusStyle = (state) => {
  const styles = {
    1: 'is-pending',
    2: 'is-paid',
    3: 'is-cancelled',
  }
  return styles[state] || ''
}

const getStatusDotColor = (state) => {
  return getStatusStyle(state)
}

const getStatusTextColor = (state) => {
  return getStatusStyle(state)
}

const copyOrderId = () => {
  if (currentOrder.value?.id) {
    navigator.clipboard.writeText(currentOrder.value.id)
    showToastMessage('订单号已复制')
  }
}

const showToastMessage = (message) => {
  toastMessage.value = message
  showToast.value = true
  setTimeout(() => {
    showToast.value = false
  }, 2000)
}

const fetchOrderDetail = async () => {
  setLoading(true)
  setError(null)
  try {
    const response = await api.getOrderDetail(orderId.value)
    console.log('订单详情响应:', response)
    if (response.code === 0 || response.code === 200) {
      const orderData = {
        ...response.data,
        state: Number(response.data.status) || Number(response.data.state) || 1,
        stateDesc: response.data.stateDesc || '待支付',
        seckillPrice: response.data.seckillPrice || 0,
        goodsName: response.data.goodsName || '商品名称',
        goodsTitle: response.data.goodsTitle || '商品描述',
        goodsImg: response.data.goodsImg || 'https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=200&h=200&fit=crop'
      }
      console.log('处理后orderData:', orderData)
      setCurrentOrder(orderData)
    } else {
      setError(response.message || response.msg || '获取订单详情失败')
    }
  } catch (err) {
    setError('获取订单详情失败，请稍后重试')
    console.error('获取订单详情失败:', err)
  } finally {
    setLoading(false)
  }
}

const handlePay = async () => {
  if (isPaying.value) return

  isPaying.value = true
  try {
    const isMobile = /Android|webOS|iPhone|iPad|iPod|BlackBerry|IEMobile|Opera Mini/i.test(navigator.userAgent)

    console.log('开始创建支付订单，参数:', {
      orderId: currentOrder.value.id,
      amount: (currentOrder.value.seckillPrice || 0).toString(),
      subject: currentOrder.value.goodsName || '商品名称',
      payType: isMobile ? 'h5' : 'pc'
    })

    const response = await api.createPayOrder({
      orderId: currentOrder.value.id,
      amount: (currentOrder.value.seckillPrice || 0).toString(),
      subject: currentOrder.value.goodsName || '商品名称',
      payType: isMobile ? 'h5' : 'pc'
    })

    console.log('创建支付订单响应:', response)

    if (response.code === 0 || response.code === 200) {
      console.log('支付表单:', response.data.form)

      const payWindow = window.open('', '_blank', 'width=800,height=600')
      if (payWindow) {
        payWindow.document.write(response.data.form)
        payWindow.document.close()
      } else {
        console.error('浏览器阻止了弹出窗口，请允许弹出窗口后重试')
        showToastMessage('请允许弹出窗口后重试')
      }

      pollPaymentStatus()
    } else {
      console.error('创建支付订单失败:', response.message || response.msg)
      showToastMessage('创建支付订单失败')
    }
  } catch (error) {
    console.error('支付失败:', error)
    showToastMessage('支付失败，请稍后重试')
  } finally {
    isPaying.value = false
  }
}

let pollInterval = null

const pollPaymentStatus = async () => {
  if (pollInterval) {
    clearInterval(pollInterval)
  }

  pollInterval = setInterval(async () => {
    try {
      const response = await api.queryPayStatus(currentOrder.value.id)
      if (response.code === 0) {
        if (response.data.status === 'SUCCESS') {
          clearInterval(pollInterval)
          pollInterval = null
          showToastMessage('支付成功！')
          fetchOrderDetail()
        } else if (response.data.status === 'FAILED' || response.data.status === 'CLOSED') {
          clearInterval(pollInterval)
          pollInterval = null
          showToastMessage('支付失败或已关闭')
        }
      }
    } catch (error) {
      console.error('查询支付状态失败:', error)
    }
  }, 3000)
}

onMounted(() => {
  fetchOrderDetail()
})

const handleCancelOrder = () => {
  showConfirmDialog.value = true
}

const handleConfirmCancelOrder = async () => {
  if (!currentOrder.value) return

  try {
    const response = await api.cancelOrder(currentOrder.value.id)
    if (response.code === 0 || response.code === 200) {
      showToastMessage('取消订单成功')
      // 重新获取订单详情
      fetchOrderDetail()
    } else {
      showToastMessage(response.message || response.msg || '取消订单失败')
    }
  } catch (err) {
    showToastMessage('取消订单失败，请稍后重试')
    console.error('取消订单失败:', err)
  } finally {
    showConfirmDialog.value = false
  }
}

onUnmounted(() => {
  if (pollInterval) {
    clearInterval(pollInterval)
    pollInterval = null
  }
})
</script>

<style scoped>
.status-card {
  margin-bottom: 16px;
}

.status-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 22px;
}

.order-id-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--text-muted);
}

.order-id-row code {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--text-primary);
  font-weight: 600;
}

.copy-btn {
  width: 24px;
  height: 24px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: 1px solid transparent;
  border-radius: var(--radius-sm);
  color: var(--text-muted);
  cursor: pointer;
}

.copy-btn:hover {
  background: var(--bg-tertiary);
  border-color: var(--border-color);
  color: var(--text-primary);
}

/* 进度条 */
.steps {
  position: relative;
  display: flex;
  justify-content: space-between;
  gap: 8px;
  padding-top: 4px;
}

.steps-line {
  position: absolute;
  top: 17px;
  left: 6%;
  right: 6%;
  height: 1px;
  background: var(--border-color);
}

.step {
  position: relative;
  z-index: 1;
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 6px;
  min-width: 0;
}

.step-dot {
  width: 28px;
  height: 28px;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  color: var(--text-muted);
  font-size: 12px;
  font-weight: 600;
  font-family: var(--font-mono);
}

.step.completed .step-dot {
  background: var(--accent-primary);
  border-color: var(--accent-primary);
  color: var(--accent-contrast);
}

.step-label {
  font-size: 12px;
  font-weight: 500;
  color: var(--text-muted);
}

.step.completed .step-label {
  color: var(--text-primary);
}

.step-time {
  font-size: 10px;
  color: var(--text-muted);
  font-family: var(--font-mono);
  max-width: 150px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 布局 */
.detail-columns {
  display: grid;
  grid-template-columns: minmax(0, 1.8fr) minmax(280px, 1fr);
  gap: 16px;
  align-items: start;
}

.detail-main,
.detail-side {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}

.product-row {
  display: flex;
  gap: 16px;
  align-items: center;
}

.product-thumb {
  width: 96px;
  height: 96px;
  flex-shrink: 0;
  overflow: hidden;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  background: var(--bg-tertiary);
}

.product-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.product-info {
  min-width: 0;
}

.product-info h4 {
  margin: 0 0 4px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.product-info p {
  margin: 0 0 10px;
  font-size: 12px;
  color: var(--text-muted);
}

.price-row {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 8px;
}

.price-now {
  font-family: var(--font-mono);
  font-size: 20px;
  font-weight: 700;
  color: var(--accent-primary);
}

.price-old {
  font-size: 12px;
  color: var(--text-muted);
  text-decoration: line-through;
  font-family: var(--font-mono);
}

.kv-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px 24px;
}

.kv {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--border-light);
  font-size: 12px;
}

.kv > span {
  color: var(--text-muted);
  flex-shrink: 0;
}

.kv > strong {
  color: var(--text-primary);
  font-weight: 500;
  text-align: right;
  word-break: break-all;
}

.kv > strong.mono {
  font-family: var(--font-mono);
  font-size: 12px;
}

.status-text.is-pending { color: var(--warning); }
.status-text.is-paid { color: var(--success); }
.status-text.is-cancelled { color: var(--danger); }

/* 支付 */
.amount-list {
  display: flex;
  flex-direction: column;
  gap: 9px;
  font-size: 12px;
  color: var(--text-muted);
}

.amount-row {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

.amount-row span:last-child {
  color: var(--text-primary);
  font-family: var(--font-mono);
}

.amount-discount {
  color: var(--success) !important;
}

.amount-total {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  gap: 10px;
  margin-top: 4px;
  padding-top: 12px;
  border-top: 1px solid var(--border-color);
  font-size: 13px;
  color: var(--text-primary);
}

.amount-total strong {
  font-family: var(--font-mono);
  font-size: 22px;
  font-weight: 700;
  color: var(--accent-primary);
}

.side-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 16px;
}

.side-actions > * {
  width: 100%;
}

.pay-btn {
  width: 100%;
}

.btn-spinner {
  width: 15px;
  height: 15px;
  border: 2px solid rgba(255, 255, 255, 0.35);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.help-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.help-list a {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 10px;
  border-radius: var(--radius-sm);
  text-decoration: none;
  font-size: 13px;
  color: var(--text-secondary);
  transition: background 0.15s ease, color 0.15s ease;
}

.help-list a:hover {
  background: var(--bg-tertiary);
  color: var(--text-primary);
}

.help-icon {
  width: 28px;
  height: 28px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-sm);
  color: var(--text-muted);
}

/* 骨架 */
.detail-skeleton {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.skeleton-body {
  display: flex;
  gap: 16px;
  align-items: center;
  margin-top: 10px;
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

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.18s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 860px) {
  .detail-columns {
    grid-template-columns: 1fr;
  }

  .kv-grid {
    grid-template-columns: 1fr;
  }

  .steps {
    overflow-x: auto;
    padding-bottom: 6px;
  }

  .step {
    min-width: 96px;
  }
}
</style>
