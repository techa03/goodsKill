<template>
  <div class="shop-page">
    <ShopHeader active="home" />

    <main class="page-main">
      <nav class="breadcrumb">
        <router-link to="/">首页</router-link>
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M9 5l7 7-7 7" />
        </svg>
        <span class="current">商品详情</span>
      </nav>

      <!-- Loading State -->
      <div v-if="loading" class="panel detail-loading">
        <div class="detail-grid">
          <div class="skeleton-square shimmer"></div>
          <div class="skeleton-info">
            <div class="skeleton-line shimmer" style="width: 62%; height: 26px"></div>
            <div class="skeleton-line shimmer" style="width: 40%"></div>
            <div class="skeleton-line shimmer" style="width: 100%; height: 64px; margin-top: 10px"></div>
            <div class="skeleton-line shimmer" style="width: 80%"></div>
            <div class="skeleton-line shimmer" style="width: 92%"></div>
            <div class="skeleton-line shimmer" style="width: 100%; height: 42px; margin-top: 12px"></div>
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
        <p class="state-title">商品加载失败</p>
        <p class="state-desc">{{ error }}</p>
        <button @click="fetchGoodsDetail" class="btn-primary">重新加载</button>
      </div>

      <!-- Product Detail -->
      <div v-else-if="goods" class="detail-grid">
        <!-- Left: Image Gallery -->
        <section class="gallery">
          <div class="gallery-main">
            <img :src="goods.goodsImg" :alt="goods.goodsName" />
            <span class="tag-discount">
              -{{ Math.round((1 - goods.seckillPrice / goods.goodsPrice) * 100) }}%
            </span>
            <span v-if="goods.stockCount <= 5" class="tag-stock low">仅剩 {{ goods.stockCount }} 件</span>
            <span v-else class="tag-stock">有货</span>
          </div>
          <div class="gallery-thumbs">
            <div
              v-for="i in 4"
              :key="i"
              class="thumb"
              :class="{ active: i === 1 }"
            >
              <img :src="goods.goodsImg" alt="" />
            </div>
          </div>
        </section>

        <!-- Right: Product Info -->
        <section class="info">
          <div class="info-head">
            <h1 class="detail-title">{{ goods.goodsName }}</h1>
            <p class="detail-sub">{{ goods.goodsTitle }}</p>
          </div>

          <div class="rating-row">
            <div class="stars">
              <svg v-for="i in 5" :key="i" viewBox="0 0 20 20" fill="currentColor">
                <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z" />
              </svg>
            </div>
            <span>4.9 · 2,847 条评价</span>
          </div>

          <div class="price-panel">
            <div class="price-row">
              <span class="price-now"><small>¥</small>{{ goods.seckillPrice }}</span>
              <span class="price-old">¥{{ goods.goodsPrice }}</span>
              <span class="badge badge-accent">限时特惠</span>
            </div>
            <div class="countdown-row">
              <span class="countdown-label">距结束</span>
              <div class="countdown-boxes">
                <span class="countdown-box">{{ countdown.hours }}</span>
                <span class="countdown-sep">:</span>
                <span class="countdown-box">{{ countdown.minutes }}</span>
                <span class="countdown-sep">:</span>
                <span class="countdown-box">{{ countdown.seconds }}</span>
              </div>
            </div>
          </div>

          <div class="meta-row">
            <span class="meta-item">
              <span class="status-dot" :class="goods.stockCount > 0 ? 'is-paid' : 'is-cancelled'"></span>
              库存 <strong>{{ goods.stockCount }}</strong> 件
            </span>
            <span class="meta-item">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2M9 7a4 4 0 1 0 0-8 4 4 0 0 0 0 8z" />
              </svg>
              {{ viewerCount }} 人正在浏览
            </span>
          </div>

          <div class="desc-block">
            <h3>商品描述</h3>
            <p>{{ goods.goodsDesc }}</p>
          </div>

          <div class="feature-row">
            <div class="feature-item">
              <span class="feature-icon">
                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                  <path d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </span>
              <span>正品保证</span>
            </div>
            <div class="feature-item">
              <span class="feature-icon">
                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                  <circle cx="12" cy="12" r="9" />
                  <path d="M12 7v5l3 2" />
                </svg>
              </span>
              <span>极速发货</span>
            </div>
            <div class="feature-item">
              <span class="feature-icon">
                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                  <rect x="2" y="5" width="20" height="14" rx="2" />
                  <path d="M2 10h20" />
                </svg>
              </span>
              <span>售后无忧</span>
            </div>
          </div>

          <div class="action-row">
            <button
              @click="handleSeckill"
              :disabled="seckillLoading || goods.stockCount <= 0 || goods.endTime < Date.now()"
              class="btn-primary btn-lg buy-btn"
            >
              <svg v-if="!seckillLoading" width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
                <path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z" />
              </svg>
              <span v-else class="btn-spinner"></span>
              <span>
                {{ seckillLoading ? '抢购中...' : (goods.stockCount <= 0 ? '已售罄' : (goods.endTime < Date.now() ? '已结束' : '立即抢购')) }}
              </span>
            </button>
            <button class="fav-btn" title="收藏">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" />
              </svg>
            </button>
          </div>
        </section>
      </div>

      <!-- Empty State -->
      <div v-else class="state-box">
        <div class="state-icon">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
            <path d="M20 13V6a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v7m16 0v5a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-5m16 0h-2.586a1 1 0 0 0-.707.293l-2.414 2.414a1 1 0 0 1-.707.293h-3.172a1 1 0 0 1-.707-.293l-2.414-2.414A1 1 0 0 0 6.586 13H4" />
          </svg>
        </div>
        <p class="state-title">商品不存在</p>
        <p class="state-desc">该商品可能已下架或活动已结束</p>
        <router-link to="/" class="btn-primary">返回首页</router-link>
      </div>
    </main>

    <!-- 秒杀结果弹窗 -->
    <Transition name="fade">
      <div v-if="showResultModal" class="modal-overlay" @click.self="showResultModal = false">
        <div class="result-card">
          <!-- Success State -->
          <div v-if="seckillResult.success" class="result-body">
            <div class="result-icon success">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M5 13l4 4L19 7" />
              </svg>
            </div>
            <h3 class="result-title">秒杀成功</h3>
            <p class="result-desc">恭喜您成功抢到商品，请在 30 分钟内完成支付</p>

            <div class="result-info">
              <div class="result-row">
                <span>订单号</span>
                <code>{{ seckillResult.data?.orderId }}</code>
              </div>
              <div class="result-row">
                <span>商品</span>
                <strong>{{ goods?.goodsName }}</strong>
              </div>
              <div class="result-row">
                <span>价格</span>
                <strong class="price-accent">¥{{ goods?.seckillPrice }}</strong>
              </div>
            </div>

            <div class="result-actions">
              <button @click="showResultModal = false" class="btn-secondary">稍后支付</button>
              <button @click="goToOrderDetail(seckillResult.data?.orderId)" class="btn-primary">立即支付</button>
            </div>
          </div>

          <!-- Error State -->
          <div v-else class="result-body">
            <div class="result-icon danger">
              <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M6 18L18 6M6 6l12 12" />
              </svg>
            </div>
            <h3 class="result-title">秒杀失败</h3>
            <p class="result-desc">{{ seckillResult.message }}</p>
            <button @click="showResultModal = false" class="btn-secondary result-close">我知道了</button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { api } from '../api'
import { useUserStore, useGoodsStore } from '../stores'
import ShopHeader from '../components/ShopHeader.vue'

const router = useRouter()
const route = useRoute()
const { user, checkLoginStatus } = useUserStore()
const { currentGoods, loading, error, setCurrentGoods, setLoading, setError } = useGoodsStore()

const goodsId = computed(() => route.params.id)
const goods = computed(() => currentGoods.value)

const seckillLoading = ref(false)
const showResultModal = ref(false)
const seckillResult = ref({})
const viewerCount = ref(0)

// Countdown timer
const countdown = ref({ hours: '00', minutes: '00', seconds: '00' })
let countdownInterval = null

const updateCountdown = () => {
  if (!goods.value) return

  const now = Date.now()
  const endTime = goods.value.endTime
  const diff = endTime - now

  if (diff <= 0) {
    countdown.value = { hours: '00', minutes: '00', seconds: '00' }
    return
  }

  const hours = Math.floor((diff / (1000 * 60 * 60)) % 24)
  const minutes = Math.floor((diff / (1000 * 60)) % 60)
  const seconds = Math.floor((diff / 1000) % 60)

  countdown.value = {
    hours: hours.toString().padStart(2, '0'),
    minutes: minutes.toString().padStart(2, '0'),
    seconds: seconds.toString().padStart(2, '0')
  }
}

const goToOrderDetail = (orderId) => {
  showResultModal.value = false
  if (orderId) {
    router.push(`/order/${orderId}`)
  } else {
    router.push('/orders')
  }
}

const fetchGoodsDetail = async () => {
  setLoading(true)
  setError(null)
  try {
    const response = await api.getGoodsDetail(goodsId.value)
    console.log('商品详情响应:', response)
    if (response && (response.seckillId || response.goodsId)) {
      setCurrentGoods(response)
    } else if (response.code === 0 || response.code === 200) {
      let goodsImg = `https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=800&h=800&fit=crop`
      if (response.data.goodsImg) {
        goodsImg = response.data.goodsImg
      } else if (response.data.photoUrl) {
        goodsImg = response.data.photoUrl
      }
      const transformedGoods = {
        id: response.data.seckillId || response.data.id,
        goodsName: response.data.name || response.data.goodsName,
        goodsTitle: response.data.name || response.data.goodsTitle,
        seckillPrice: response.data.price || response.data.seckillPrice,
        goodsPrice: (response.data.price || response.data.seckillPrice) * 1.2,
        stockCount: response.data.number || response.data.stockCount,
        endTime: new Date(response.data.endTime).getTime() || response.data.endTime,
        goodsDesc: (response.data.name || response.data.goodsName || '商品') + ' 是一款非常好的商品，采用优质材料制作，工艺精湛，品质保证。限时秒杀价，抢到就是赚到！',
        goodsImg: goodsImg
      }
      console.log('处理后transformedGoods:', transformedGoods)
      setCurrentGoods(transformedGoods)
    } else {
      setError(response.message || response.msg || '获取商品详情失败')
    }
  } catch (err) {
    setError('获取商品详情失败，请稍后重试')
    console.error('获取商品详情失败:', err)
  } finally {
    setLoading(false)
  }
}

const handleSeckill = async () => {
  if (goods.value.stockCount <= 0 || goods.value.endTime < Date.now()) return

  if (!user.isLoggedIn || !user.phone) {
    seckillResult.value = {
      success: false,
      message: '请先登录并完善手机号信息'
    }
    showResultModal.value = true
    setTimeout(() => {
      showResultModal.value = false
      router.push('/login')
    }, 1500)
    return
  }

  seckillLoading.value = true
  try {
    const exposeResponse = await api.exportSeckillUrl(goodsId.value)
    if (exposeResponse.code === 0 && exposeResponse.data.exposed) {
      const executeResponse = await api.executeSeckill({
        seckillId: goodsId.value,
        userPhone: user.phone,
        userId: user.id,
        md5: exposeResponse.data.md5
      })
      if (executeResponse.code === 0) {
        seckillResult.value = {
          success: true,
          message: '秒杀成功！请在30分钟内完成支付。',
          data: executeResponse.data
        }
      } else {
        seckillResult.value = {
          success: false,
          message: executeResponse.msg || '秒杀失败'
        }
      }
      showResultModal.value = true
      fetchGoodsDetail()
    } else {
      seckillResult.value = {
        success: false,
        message: '秒杀活动未开始或已结束'
      }
      showResultModal.value = true
    }
  } catch (err) {
    seckillResult.value = {
      success: false,
      message: '秒杀失败，请稍后重试'
    }
    showResultModal.value = true
    console.error('秒杀失败:', err)
  } finally {
    seckillLoading.value = false
  }
}

onMounted(() => {
  checkLoginStatus()
  fetchGoodsDetail()
  countdownInterval = setInterval(updateCountdown, 1000)
  updateCountdown()
  // 生成浏览人数
  viewerCount.value = Math.floor(300 + Math.random() * 200)
})

onUnmounted(() => {
  if (countdownInterval) {
    clearInterval(countdownInterval)
  }
})
</script>

<style scoped>
.detail-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 32px;
  align-items: start;
}

/* 图集 */
.gallery-main {
  position: relative;
  aspect-ratio: 1 / 1;
  overflow: hidden;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-lg);
}

.gallery-main img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.tag-discount,
.tag-stock {
  position: absolute;
  top: 12px;
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 600;
}

.tag-discount {
  left: 12px;
  background: var(--accent-primary);
  color: var(--accent-contrast);
  font-family: var(--font-mono);
}

.tag-stock {
  right: 12px;
  background: rgba(255, 255, 255, 0.94);
  color: var(--text-secondary);
  border: 1px solid var(--border-color);
}

.tag-stock.low {
  color: var(--warning);
  border-color: var(--warning);
}

.gallery-thumbs {
  display: flex;
  gap: 10px;
  margin-top: 12px;
}

.thumb {
  width: 68px;
  height: 68px;
  overflow: hidden;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  background: var(--bg-tertiary);
  cursor: pointer;
}

.thumb.active {
  border-color: var(--accent-primary);
  box-shadow: 0 0 0 1px var(--accent-primary);
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 信息区 */
.info {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}

.detail-title {
  margin: 0 0 6px;
  font-size: 26px;
  font-weight: 700;
  line-height: 1.25;
  letter-spacing: -0.01em;
  color: var(--text-primary);
}

.detail-sub {
  margin: 0;
  font-size: 14px;
  color: var(--text-secondary);
}

.rating-row {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: var(--text-muted);
}

.stars {
  display: flex;
  gap: 2px;
  color: var(--warning);
}

.stars svg {
  width: 14px;
  height: 14px;
}

.price-panel {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-lg);
  padding: 16px 18px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.price-row {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 10px;
}

.price-now {
  font-family: var(--font-mono);
  font-size: 32px;
  font-weight: 700;
  line-height: 1;
  color: var(--accent-primary);
  letter-spacing: -0.02em;
}

.price-now small {
  font-size: 16px;
  margin-right: 2px;
}

.price-old {
  font-size: 14px;
  color: var(--text-muted);
  text-decoration: line-through;
  font-family: var(--font-mono);
}

.countdown-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-top: 12px;
  border-top: 1px solid var(--border-light);
}

.countdown-label {
  font-size: 12px;
  color: var(--text-muted);
}

.countdown-boxes {
  display: flex;
  align-items: center;
  gap: 4px;
}

.countdown-box {
  min-width: 34px;
  height: 28px;
  padding: 0 6px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  font-family: var(--font-mono);
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
  font-variant-numeric: tabular-nums;
}

.countdown-sep {
  color: var(--text-muted);
  font-size: 12px;
}

.meta-row {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  font-size: 12px;
  color: var(--text-secondary);
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.meta-item strong {
  color: var(--text-primary);
  font-weight: 600;
}

.desc-block h3 {
  margin: 0 0 6px;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
}

.desc-block p {
  margin: 0;
  font-size: 13px;
  line-height: 1.75;
  color: var(--text-secondary);
}

.feature-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
}

.feature-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 7px;
  padding: 9px 8px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  font-size: 12px;
  color: var(--text-secondary);
}

.feature-icon {
  display: inline-flex;
  color: var(--accent-primary);
}

.action-row {
  display: flex;
  gap: 10px;
  padding-top: 4px;
}

.buy-btn {
  flex: 1;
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

.fav-btn {
  width: 42px;
  height: 42px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  color: var(--text-muted);
  cursor: pointer;
  transition: color 0.15s ease, border-color 0.15s ease, background 0.15s ease;
}

.fav-btn:hover {
  color: var(--accent-primary);
  border-color: var(--accent-primary);
  background: var(--accent-light);
}

/* 加载骨架 */
.detail-loading {
  padding: 28px;
}

.skeleton-square {
  aspect-ratio: 1 / 1;
  border-radius: var(--radius-md);
}

.skeleton-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.skeleton-line {
  height: 14px;
  border-radius: var(--radius-sm);
}

/* 弹窗 */
.modal-overlay {
  position: fixed;
  inset: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 16px;
  background: rgba(15, 23, 42, 0.45);
}

.result-card {
  width: 100%;
  max-width: 400px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-xl);
  padding: 24px;
}

.result-body {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.result-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 14px;
}

.result-icon.success {
  background: var(--success-light);
  color: var(--success);
}

.result-icon.danger {
  background: var(--danger-light);
  color: var(--danger);
}

.result-title {
  margin: 0 0 6px;
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
}

.result-desc {
  margin: 0 0 16px;
  font-size: 13px;
  color: var(--text-secondary);
}

.result-info {
  width: 100%;
  padding: 12px 14px;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.result-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: var(--text-muted);
}

.result-row code,
.result-row strong {
  color: var(--text-primary);
  font-size: 12px;
  font-weight: 600;
  font-family: var(--font-mono);
  word-break: break-all;
  text-align: right;
}

.result-row .price-accent {
  color: var(--accent-primary);
}

.result-actions {
  display: flex;
  gap: 10px;
  width: 100%;
}

.result-actions > * {
  flex: 1;
}

.result-close {
  width: 100%;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.18s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 900px) {
  .detail-grid {
    grid-template-columns: 1fr;
    gap: 22px;
  }

  .detail-title {
    font-size: 22px;
  }

  .price-now {
    font-size: 28px;
  }
}
</style>
