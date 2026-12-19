<template>
  <div class="shop-page">
    <!-- 顶部导航栏 -->
    <header class="site-header">
      <div class="header-inner">
        <router-link to="/" class="brand">
          <span class="brand-mark">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
              <path d="M16 11V7a4 4 0 0 0-8 0v4M5 9h14l1 12H4L5 9z" />
            </svg>
          </span>
          <span class="brand-text">
            <span class="brand-name">秒杀商城</span>
            <span class="brand-sub">GOODSKILL</span>
          </span>
        </router-link>

        <nav class="site-nav">
          <a href="#" class="nav-link active">首页</a>
          <router-link to="/orders" class="nav-link">我的订单</router-link>
        </nav>

        <div class="header-actions">
          <div class="search-box">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
              <circle cx="11" cy="11" r="7" />
              <line x1="21" y1="21" x2="16.65" y2="16.65" />
            </svg>
            <input type="text" v-model="searchQuery" placeholder="搜索商品..." />
          </div>

          <button @click="toggleTheme" class="header-icon-btn" title="切换主题">
            <svg class="sun-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
              <circle cx="12" cy="12" r="4" />
              <path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M4.93 19.07l1.41-1.41M17.66 6.34l1.41-1.41" />
            </svg>
            <svg class="moon-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
              <path d="M20.354 15.354A9 9 0 0 1 8.646 3.646 9.003 9.003 0 0 0 12 21a9.003 9.003 0 0 0 8.354-5.646z" />
            </svg>
          </button>

          <button class="header-icon-btn cart-btn" title="购物车">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
              <path d="M16 11V7a4 4 0 0 0-8 0v4M5 9h14l1 12H4L5 9z" />
            </svg>
            <span class="cart-count">0</span>
          </button>

          <div class="user-menu-wrap">
            <button @click="toggleUserMenu" class="user-trigger">
              <span class="user-avatar">
                <img
                  v-if="user.avatar && user.avatar.trim() !== ''"
                  :src="user.avatar"
                  alt="头像"
                  @error="user.avatar = ''"
                />
                <svg v-else width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                  <path d="M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0zM12 14a7 7 0 0 0-7 7h14a7 7 0 0 0-7-7z" />
                </svg>
              </span>
              <span class="user-name">我的账户</span>
              <svg class="user-chevron" width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M19 9l-7 7-7-7" />
              </svg>
            </button>
            <div v-if="showUserMenu" class="user-dropdown">
              <router-link to="/profile">个人中心</router-link>
              <router-link to="/orders">我的订单</router-link>
              <div class="dropdown-divider"></div>
              <button class="danger" @click="handleLogout">退出登录</button>
            </div>
          </div>
        </div>
      </div>
    </header>

    <!-- Hero -->
    <section class="hero">
      <div class="hero-inner">
        <div class="hero-copy">
          <div class="hero-kicker">
            <span class="kicker-dot"></span>
            <span>限时秒杀 · 正在进行</span>
          </div>
          <h1 class="hero-title">
            发现超值好物<br />
            <span class="hero-em">限时抢购不停</span>
          </h1>
          <p class="hero-desc">每日精选优质商品，限时特价优惠，抢到就是赚到。品质保证，售后无忧。</p>
          <div class="hero-actions">
            <button class="btn-primary hero-btn">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
                <path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z" />
              </svg>
              立即抢购
            </button>
            <button class="btn-secondary hero-btn">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
                <circle cx="12" cy="12" r="9" />
                <polygon points="10 8 16 12 10 16 10 8" />
              </svg>
              了解更多
            </button>
          </div>
          <div class="hero-stats">
            <div class="hero-stat">
              <strong>10K+</strong>
              <span>活跃用户</span>
            </div>
            <div class="hero-stat">
              <strong>50K+</strong>
              <span>商品数量</span>
            </div>
            <div class="hero-stat">
              <strong>99%</strong>
              <span>好评率</span>
            </div>
          </div>
        </div>

        <div class="hero-media">
          <div class="hero-image-frame">
            <img
              src="https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=800&h=600&fit=crop"
              alt="限时秒杀"
            />
            <div class="hero-badge">
              <span class="hero-badge-label">今日已售</span>
              <span class="hero-badge-value">2,847 件</span>
            </div>
          </div>
        </div>
      </div>
    </section>

    <main class="catalog">
      <div class="catalog-inner">
        <!-- 分类 -->
        <section class="category-row">
          <button
            v-for="(category, index) in categories"
            :key="index"
            class="category-btn"
            :class="{ active: activeCategory === index }"
            @click="activeCategory = index"
          >
            <span class="category-index">{{ String(index + 1).padStart(2, '0') }}</span>
            <span>{{ category.name }}</span>
          </button>
        </section>

        <!-- 商品列表 -->
        <section class="goods-section">
          <div class="section-head">
            <div>
              <h2 class="section-title">热门秒杀</h2>
              <p class="section-sub">精选优质商品，限时特价优惠</p>
            </div>
            <div class="filter-tabs">
              <button
                v-for="filter in filters"
                :key="filter.value"
                class="filter-btn"
                :class="{ active: activeFilter === filter.value }"
                @click="activeFilter = filter.value"
              >
                {{ filter.label }}
              </button>
            </div>
          </div>

          <!-- Loading State -->
          <div v-if="loading" class="goods-grid">
            <div v-for="i in 6" :key="i" class="goods-card skeleton-card">
              <div class="skeleton-media shimmer"></div>
              <div class="goods-body">
                <div class="skeleton-line shimmer" style="width: 70%"></div>
                <div class="skeleton-line shimmer" style="width: 45%"></div>
                <div class="skeleton-line shimmer" style="width: 90%; margin-top: 12px"></div>
                <div class="skeleton-line shimmer" style="width: 60%; margin-top: 8px"></div>
              </div>
            </div>
          </div>

          <!-- Error State -->
          <div v-else-if="error" class="state-box">
            <div class="state-icon error">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M12 9v2m0 4h.01M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z" />
              </svg>
            </div>
            <p class="state-title">商品加载失败</p>
            <p class="state-desc">{{ error }}</p>
            <button @click="fetchGoodsList" class="btn-primary">重新加载</button>
          </div>

          <!-- Products Grid -->
          <div v-else class="goods-grid">
            <article
              v-for="goods in filteredGoodsList"
              :key="goods.id"
              class="goods-card"
              @click="$router.push(`/goods/${goods.id}`)"
            >
              <div class="goods-media">
                <img :src="goods.goodsImg" :alt="goods.goodsName" />
                <span class="discount-tag">-{{ Math.round((1 - goods.seckillPrice / goods.goodsPrice) * 100) }}%</span>
                <span v-if="goods.stockCount <= 5" class="stock-tag low">仅剩 {{ goods.stockCount }} 件</span>
                <span v-else class="stock-tag">有货</span>
              </div>
              <div class="goods-body">
                <h3 class="goods-name">{{ goods.goodsName }}</h3>
                <p class="goods-desc">{{ goods.goodsTitle }}</p>
                <div class="goods-timer">
                  <span>距结束</span>
                  <span class="timer-value">{{ formatTimeLeft(goods.endTime - Date.now()) }}</span>
                </div>
                <div class="goods-footer">
                  <div class="price-group">
                    <span class="price-now"><small>¥</small>{{ goods.seckillPrice }}</span>
                    <span class="price-old">¥{{ goods.goodsPrice }}</span>
                  </div>
                  <button class="buy-btn">
                    <span>立即抢购</span>
                    <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M9 5l7 7-7 7" />
                    </svg>
                  </button>
                </div>
              </div>
            </article>
          </div>

          <!-- Empty State -->
          <div v-if="!loading && !error && filteredGoodsList.length === 0" class="state-box">
            <div class="state-icon">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M20 13V6a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v7m16 0v5a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-5m16 0h-2.586a1 1 0 0 0-.707.293l-2.414 2.414a1 1 0 0 1-.707.293h-3.172a1 1 0 0 1-.707-.293l-2.414-2.414A1 1 0 0 0 6.586 13H4" />
              </svg>
            </div>
            <p class="state-title">暂无商品</p>
            <p class="state-desc">换个关键词或稍后再来看看</p>
          </div>
        </section>

        <!-- 服务承诺 -->
        <section class="service-strip">
          <div v-for="(feature, index) in features" :key="index" class="service-item">
            <span class="service-icon">
              <svg v-if="index === 0" width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z" />
              </svg>
              <svg v-else-if="index === 1" width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
                <path d="M9 12l2 2 4-4" />
              </svg>
              <svg v-else width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <rect x="1" y="3" width="15" height="13" />
                <polygon points="16 8 20 8 23 11 23 16 16 16 16 8" />
                <circle cx="5.5" cy="18.5" r="2.5" />
                <circle cx="18.5" cy="18.5" r="2.5" />
              </svg>
            </span>
            <div>
              <h3 class="service-title">{{ feature.title }}</h3>
              <p class="service-desc">{{ feature.description }}</p>
            </div>
          </div>
        </section>
      </div>
    </main>

    <!-- 底部 -->
    <footer class="site-footer">
      <div class="footer-inner">
        <div class="footer-brand">
          <div class="brand footer-brand-row">
            <span class="brand-mark">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
                <path d="M16 11V7a4 4 0 0 0-8 0v4M5 9h14l1 12H4L5 9z" />
              </svg>
            </span>
            <span class="brand-text">
              <span class="brand-name">秒杀商城</span>
              <span class="brand-sub">GOODSKILL</span>
            </span>
          </div>
          <p class="footer-desc">限时秒杀，抢购不停。每日精选商品，限时特价，抢完即止。</p>
        </div>

        <div class="footer-col">
          <h4>关于我们</h4>
          <ul>
            <li><a href="#">公司简介</a></li>
            <li><a href="#">联系我们</a></li>
            <li><a href="#">加入我们</a></li>
            <li><a href="#">商家入驻</a></li>
          </ul>
        </div>
        <div class="footer-col">
          <h4>帮助中心</h4>
          <ul>
            <li><a href="#">购物指南</a></li>
            <li><a href="#">支付方式</a></li>
            <li><a href="#">配送方式</a></li>
            <li><a href="#">售后服务</a></li>
          </ul>
        </div>
        <div class="footer-col">
          <h4>联系我们</h4>
          <ul>
            <li>400-123-4567</li>
            <li>support@seckill.com</li>
            <li>9:00 - 21:00</li>
          </ul>
        </div>
      </div>
      <div class="footer-bottom">
        <span>© 2026 秒杀商城. 保留所有权利.</span>
        <span>GOODSKILL CUSTOMER</span>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../api'
import { useUserStore, useGoodsStore, useThemeStore } from '../stores'

const router = useRouter()
const { user, logout, updateUserInfo } = useUserStore()
const { goodsList, loading, error, setGoodsList, setLoading, setError } = useGoodsStore()
const { toggleTheme, initTheme } = useThemeStore()

// Search and filter states
const searchQuery = ref('')
const activeCategory = ref(0)
const activeFilter = ref('all')
const showUserMenu = ref(false)

const categories = [
  { name: '全部商品' },
  { name: '数码电子' },
  { name: '服装鞋包' },
  { name: '家居生活' },
  { name: '美妆护肤' },
  { name: '运动户外' },
]

const filters = [
  { label: '全部', value: 'all' },
  { label: '热门推荐', value: 'hot' },
  { label: '最新上架', value: 'new' },
  { label: '价格最低', value: 'price' },
]

const features = [
  { title: '极速秒杀', description: '限时抢购，手快有手慢无，抢到就是赚到' },
  { title: '正品保障', description: '100% 正品保证，假一赔十，购物无忧' },
  { title: '快速配送', description: '全国包邮，24 小时发货，极速送达' },
]

const toggleUserMenu = () => {
  showUserMenu.value = !showUserMenu.value
}

const handleLogout = () => {
  logout()
  router.push('/login')
}

const formatTimeLeft = (milliseconds) => {
  if (milliseconds <= 0) return '已结束'

  const seconds = Math.floor((milliseconds / 1000) % 60)
  const minutes = Math.floor((milliseconds / (1000 * 60)) % 60)
  const hours = Math.floor((milliseconds / (1000 * 60 * 60)) % 24)

  return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
}

const filteredGoodsList = computed(() => {
  let result = goodsList.value || []

  // Search filter
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(goods =>
      goods.goodsName.toLowerCase().includes(query) ||
      goods.goodsTitle.toLowerCase().includes(query)
    )
  }

  // Category filter (mock implementation)
  if (activeCategory.value > 0) {
    // In real implementation, filter by category
  }

  // Sort filter
  if (activeFilter.value === 'price') {
    result = [...result].sort((a, b) => a.seckillPrice - b.seckillPrice)
  } else if (activeFilter.value === 'new') {
    result = [...result].sort((a, b) => b.id - a.id)
  }

  return result
})

const fetchGoodsList = async () => {
  setLoading(true)
  setError(null)
  try {
    const response = await api.getGoodsList({ pageNum: 1, pageSize: 12 })
    if (response.code === 0 || response.code === 200) {
      if (response.data && response.data.records) {
        const transformedGoods = response.data.records.map((goods) => {
          let goodsImg = `https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=400&h=300&fit=crop`
          if (goods.goodsImg) {
            goodsImg = goods.goodsImg
          } else if (goods.photoUrl) {
            goodsImg = goods.photoUrl
          }
          return {
            id: goods.id || goods.seckillId,
            goodsName: goods.goodsName || goods.name,
            goodsTitle: goods.goodsTitle || goods.name,
            seckillPrice: goods.seckillPrice || goods.price,
            goodsPrice: goods.goodsPrice || (goods.price * 1.2),
            stockCount: goods.stockCount || goods.number,
            endTime: new Date(goods.endTime).getTime(),
            goodsImg: goodsImg
          }
        })
        setGoodsList(transformedGoods)
      } else if (response.records) {
        setGoodsList(response.records)
      } else {
        setGoodsList([])
      }
    } else {
      setError(response.message || response.msg || '获取商品列表失败')
    }
  } catch (err) {
    setError('获取商品列表失败，请稍后重试')
    console.error('获取商品列表失败:', err)
  } finally {
    setLoading(false)
  }
}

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

onMounted(() => {
  initTheme()
  fetchGoodsList()
  fetchUserInfo()
})
</script>

<style scoped>
.shop-page {
  min-height: 100vh;
  background: var(--bg-primary);
  color: var(--text-primary);
  font-family: var(--font-sans);
}

/* ============ 顶部导航 ============ */
.site-header {
  position: sticky;
  top: 0;
  z-index: 50;
  background: var(--header-bg);
  border-bottom: 1px solid var(--header-border);
  color: var(--header-text);
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 60px;
  padding: 0 24px;
  display: flex;
  align-items: center;
  gap: 28px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  text-decoration: none;
  color: inherit;
  flex-shrink: 0;
}

.brand-mark {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-sm);
  background: var(--accent-primary);
  color: var(--accent-contrast);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.1;
}

.brand-name {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 700;
  letter-spacing: 0.01em;
  color: var(--header-text);
}

.brand-sub {
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.16em;
  color: var(--header-muted);
  margin-top: 2px;
}

.site-nav {
  display: flex;
  align-items: center;
  gap: 2px;
}

.nav-link {
  padding: 6px 10px;
  font-size: 13px;
  color: var(--header-muted);
  text-decoration: none;
  border-radius: var(--radius-sm);
  transition: color 0.15s ease;
  white-space: nowrap;
}

.nav-link:hover,
.nav-link.active {
  color: var(--header-text);
}

.nav-link.active {
  font-weight: 600;
}

.header-actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 8px;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 7px;
  height: 34px;
  width: 220px;
  padding: 0 10px;
  background: var(--header-input-bg);
  border: 1px solid var(--header-border);
  border-radius: var(--radius-sm);
  color: var(--header-muted);
  transition: border-color 0.15s ease;
}

.search-box:focus-within {
  border-color: var(--accent-primary);
}

.search-box input {
  flex: 1;
  min-width: 0;
  border: none;
  outline: none;
  background: transparent;
  color: var(--header-text);
  font-size: 13px;
}

.search-box input::placeholder {
  color: var(--header-muted);
}

.header-icon-btn {
  position: relative;
  width: 34px;
  height: 34px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: 1px solid var(--header-border);
  border-radius: var(--radius-sm);
  color: var(--header-muted);
  cursor: pointer;
  transition: color 0.15s ease, background 0.15s ease;
  flex-shrink: 0;
}

.header-icon-btn:hover {
  color: var(--header-text);
  background: var(--header-input-bg);
}

.header-icon-btn .sun-icon,
.header-icon-btn .moon-icon {
  position: absolute;
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.header-icon-btn .sun-icon {
  opacity: 0;
  transform: rotate(-60deg) scale(0.6);
}

.header-icon-btn .moon-icon {
  opacity: 1;
}

html.light .header-icon-btn .sun-icon {
  opacity: 1;
  transform: rotate(0) scale(1);
}

html.light .header-icon-btn .moon-icon {
  opacity: 0;
}

.cart-count {
  position: absolute;
  top: -5px;
  right: -5px;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  border-radius: 999px;
  background: var(--accent-primary);
  color: var(--accent-contrast);
  font-size: 10px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: var(--font-mono);
}

.user-menu-wrap {
  position: relative;
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 7px;
  height: 34px;
  padding: 0 8px 0 4px;
  background: transparent;
  border: 1px solid var(--header-border);
  border-radius: var(--radius-sm);
  color: var(--header-text);
  font-size: 13px;
  cursor: pointer;
  transition: background 0.15s ease;
}

.user-trigger:hover {
  background: var(--header-input-bg);
}

.user-avatar {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  overflow: hidden;
  background: var(--header-input-bg);
  color: var(--header-muted);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-name {
  white-space: nowrap;
}

.user-chevron {
  color: var(--header-muted);
}

.user-dropdown {
  position: absolute;
  right: 0;
  top: calc(100% + 6px);
  width: 168px;
  padding: 4px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-lg);
  z-index: 60;
  color: var(--text-primary);
}

.user-dropdown a,
.user-dropdown button {
  display: block;
  width: 100%;
  padding: 8px 10px;
  border: none;
  background: transparent;
  border-radius: var(--radius-sm);
  text-align: left;
  font-size: 13px;
  color: var(--text-secondary);
  text-decoration: none;
  cursor: pointer;
}

.user-dropdown a:hover,
.user-dropdown button:hover {
  background: var(--bg-tertiary);
  color: var(--text-primary);
}

.user-dropdown button.danger {
  color: var(--danger);
}

.dropdown-divider {
  height: 1px;
  margin: 4px 0;
  background: var(--border-light);
}

/* ============ Hero ============ */
.hero {
  background: var(--hero-bg);
  color: var(--hero-text);
  border-bottom: 1px solid var(--hero-border);
}

.hero-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 52px 24px 56px;
  display: grid;
  grid-template-columns: minmax(0, 1.05fr) minmax(0, 0.95fr);
  gap: 48px;
  align-items: center;
}

.hero-kicker {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 18px;
  padding: 4px 10px;
  border: 1px solid var(--hero-border);
  border-radius: var(--radius-full);
  font-size: 11px;
  font-family: var(--font-mono);
  letter-spacing: 0.04em;
  color: var(--hero-muted);
}

.kicker-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--accent-primary);
}

.hero-title {
  margin: 0 0 16px;
  font-family: var(--font-display);
  font-size: 42px;
  line-height: 1.2;
  font-weight: 700;
  letter-spacing: -0.02em;
  color: var(--hero-text);
}

.hero-em {
  color: var(--accent-primary);
}

.hero-desc {
  margin: 0 0 26px;
  max-width: 440px;
  font-size: 14px;
  line-height: 1.75;
  color: var(--hero-muted);
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.hero-btn {
  height: 42px;
  padding: 0 20px;
  font-size: 13px;
}

.hero-stats {
  display: flex;
  gap: 32px;
  margin-top: 32px;
  padding-top: 20px;
  border-top: 1px solid var(--hero-border);
}

.hero-stat {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.hero-stat strong {
  font-family: var(--font-display);
  font-size: 22px;
  font-weight: 700;
  letter-spacing: -0.01em;
  color: var(--hero-text);
}

.hero-stat span {
  font-size: 12px;
  color: var(--hero-muted);
}

.hero-media {
  min-width: 0;
}

.hero-image-frame {
  position: relative;
  overflow: hidden;
  border: 1px solid var(--hero-border);
  border-radius: var(--radius-lg);
  background: var(--bg-tertiary);
  box-shadow: var(--shadow-md);
}

.hero-image-frame img {
  display: block;
  width: 100%;
  height: 340px;
  object-fit: cover;
}

.hero-badge {
  position: absolute;
  left: 16px;
  bottom: 16px;
  display: flex;
  flex-direction: column;
  gap: 1px;
  padding: 9px 13px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-md);
}

.hero-badge-label {
  font-size: 11px;
  color: var(--text-muted);
}

.hero-badge-value {
  font-family: var(--font-mono);
  font-size: 15px;
  font-weight: 700;
  color: var(--text-primary);
}

/* ============ 商品目录 ============ */
.catalog {
  padding: 26px 0 56px;
}

.catalog-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

.category-row {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 10px;
  margin-bottom: 26px;
  border-bottom: 1px solid var(--border-color);
  scrollbar-width: none;
}

.category-row::-webkit-scrollbar {
  display: none;
}

.category-btn {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  height: 34px;
  padding: 0 13px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  background: var(--bg-card);
  color: var(--text-secondary);
  font-size: 13px;
  cursor: pointer;
  white-space: nowrap;
  transition: background 0.15s ease, border-color 0.15s ease, color 0.15s ease;
}

.category-index {
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--text-muted);
}

.category-btn:hover {
  border-color: var(--border-strong);
  color: var(--text-primary);
}

.category-btn.active {
  background: var(--accent-primary);
  border-color: var(--accent-primary);
  color: var(--accent-contrast);
  font-weight: 600;
}

.category-btn.active .category-index {
  color: rgba(255, 255, 255, 0.72);
}

.section-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.section-title {
  margin: 0 0 4px;
  font-family: var(--font-display);
  font-size: 22px;
  font-weight: 700;
  letter-spacing: -0.01em;
  color: var(--text-primary);
}

.section-sub {
  margin: 0;
  font-size: 13px;
  color: var(--text-muted);
}

.filter-tabs {
  display: flex;
  gap: 2px;
  padding: 3px;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-sm);
}

.filter-btn {
  height: 26px;
  padding: 0 11px;
  border: none;
  border-radius: 3px;
  background: transparent;
  color: var(--text-secondary);
  font-size: 12px;
  cursor: pointer;
  transition: background 0.15s ease, color 0.15s ease;
  white-space: nowrap;
}

.filter-btn:hover {
  color: var(--text-primary);
}

.filter-btn.active {
  background: var(--bg-card);
  color: var(--text-primary);
  font-weight: 600;
  box-shadow: var(--shadow-sm);
}

/* 商品卡片 */
.goods-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.goods-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: border-color 0.18s ease, box-shadow 0.18s ease;
}

.goods-card:hover {
  border-color: var(--border-strong);
  box-shadow: var(--shadow-md);
}

.goods-media {
  position: relative;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  background: var(--bg-tertiary);
  border-bottom: 1px solid var(--border-light);
}

.goods-media img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.goods-card:hover .goods-media img {
  transform: scale(1.03);
}

.discount-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 2px 7px;
  border-radius: var(--radius-sm);
  background: var(--accent-primary);
  color: var(--accent-contrast);
  font-family: var(--font-mono);
  font-size: 11px;
  font-weight: 700;
}

.stock-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 2px 7px;
  border-radius: var(--radius-sm);
  background: rgba(255, 255, 255, 0.94);
  border: 1px solid var(--border-color);
  color: var(--text-secondary);
  font-size: 11px;
  font-weight: 500;
}

.stock-tag.low {
  color: var(--warning);
  border-color: var(--warning);
}

.goods-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 5px;
  padding: 14px 16px 16px;
}

.goods-name {
  margin: 0;
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 600;
  line-height: 1.4;
  color: var(--text-primary);
}

.goods-desc {
  margin: 0;
  font-size: 12px;
  line-height: 1.5;
  color: var(--text-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.goods-timer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 4px;
  padding: 6px 8px;
  background: var(--bg-tertiary);
  border-radius: var(--radius-sm);
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--text-muted);
}

.timer-value {
  color: var(--text-primary);
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}

.goods-footer {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 10px;
  margin-top: 8px;
  padding-top: 10px;
  border-top: 1px solid var(--border-light);
}

.price-group {
  display: flex;
  align-items: baseline;
  flex-wrap: wrap;
  gap: 6px;
  min-width: 0;
}

.price-now {
  font-family: var(--font-mono);
  font-size: 20px;
  font-weight: 700;
  line-height: 1;
  color: var(--accent-primary);
  letter-spacing: -0.02em;
}

.price-now small {
  font-size: 12px;
  font-weight: 600;
  margin-right: 1px;
}

.price-old {
  font-size: 12px;
  color: var(--text-muted);
  text-decoration: line-through;
  font-family: var(--font-mono);
}

.buy-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  height: 32px;
  padding: 0 12px;
  border: none;
  border-radius: var(--radius-sm);
  background: var(--accent-primary);
  color: var(--accent-contrast);
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
  cursor: pointer;
  transition: background 0.15s ease;
}

.buy-btn:hover {
  background: var(--accent-hover);
}

/* 加载 / 空态 */
.skeleton-card {
  cursor: default;
}

.skeleton-media {
  aspect-ratio: 4 / 3;
  border-bottom: 1px solid var(--border-light);
}

.skeleton-line {
  height: 12px;
  border-radius: var(--radius-sm);
  margin-top: 4px;
}

.state-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 48px 20px;
  border: 1px dashed var(--border-strong);
  border-radius: var(--radius-lg);
  background: var(--bg-card);
  text-align: center;
}

.state-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-md);
  background: var(--bg-tertiary);
  color: var(--text-muted);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 4px;
}

.state-icon.error {
  background: var(--danger);
  color: #fff;
}

.state-title {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.state-desc {
  margin: 0 0 8px;
  font-size: 12px;
  color: var(--text-muted);
}

/* 服务承诺 */
.service-strip {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  margin-top: 36px;
  overflow: hidden;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-lg);
}

.service-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 18px 20px;
  border-right: 1px solid var(--border-light);
}

.service-item:last-child {
  border-right: none;
}

.service-icon {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-sm);
  background: var(--accent-light);
  color: var(--accent-primary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.service-title {
  margin: 0 0 2px;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
}

.service-desc {
  margin: 0;
  font-size: 12px;
  line-height: 1.55;
  color: var(--text-muted);
}

/* 底部 */
.site-footer {
  padding: 36px 0 24px;
  background: var(--bg-card);
  border-top: 1px solid var(--border-color);
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  display: grid;
  grid-template-columns: 1.5fr 1fr 1fr 1fr;
  gap: 32px;
}

.footer-brand-row {
  margin-bottom: 12px;
  color: var(--text-primary);
}

.footer-brand-row .brand-name {
  color: var(--text-primary);
}

.footer-desc {
  margin: 0;
  max-width: 280px;
  font-size: 12px;
  line-height: 1.7;
  color: var(--text-muted);
}

.footer-col h4 {
  margin: 0 0 12px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.02em;
  color: var(--text-primary);
}

.footer-col ul {
  margin: 0;
  padding: 0;
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.footer-col a,
.footer-col li {
  font-size: 12px;
  color: var(--text-muted);
  text-decoration: none;
}

.footer-col a:hover {
  color: var(--accent-primary);
}

.footer-bottom {
  max-width: 1200px;
  margin: 28px auto 0;
  padding: 16px 24px 0;
  border-top: 1px solid var(--border-light);
  display: flex;
  justify-content: space-between;
  gap: 12px;
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--text-muted);
}

/* ============ 方案一：工具风细节 ============ */
html[data-style="tool"] .hero-title {
  font-size: 40px;
}

html[data-style="tool"] .hero-image-frame img {
  height: 320px;
}

/* ============ 方案二：工业 / 终端风细节 ============ */
html[data-style="ops"] .brand-mark,
html[data-style="ops"] .header-icon-btn,
html[data-style="ops"] .search-box,
html[data-style="ops"] .user-trigger,
html[data-style="ops"] .category-btn,
html[data-style="ops"] .goods-card,
html[data-style="ops"] .service-strip,
html[data-style="ops"] .user-dropdown {
  border-radius: 0;
}

html[data-style="ops"] .site-nav {
  gap: 0;
}

html[data-style="ops"] .nav-link {
  border-radius: 0;
  font-family: var(--font-mono);
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  border-bottom: 2px solid transparent;
  padding: 8px 12px;
}

html[data-style="ops"] .nav-link.active {
  border-bottom-color: #ff7a1a;
  color: #ffffff;
}

html[data-style="ops"] .hero-kicker {
  border-radius: 0;
  border-color: #2f363e;
  text-transform: uppercase;
  letter-spacing: 0.12em;
}

html[data-style="ops"] .hero-title {
  font-family: var(--font-mono);
  font-size: 36px;
  line-height: 1.25;
  letter-spacing: -0.03em;
}

html[data-style="ops"] .hero-em {
  color: #ff8a3d;
}

html[data-style="ops"] .hero-btn {
  border-radius: 0;
  font-family: var(--font-mono);
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.08em;
}

html[data-style="ops"] .hero-btn.btn-secondary {
  background: transparent;
  color: #f2f5f8;
  border-color: #3a424b;
}

html[data-style="ops"] .hero-btn.btn-secondary:hover {
  background: #1a1f24;
  border-color: #55606b;
}

html[data-style="ops"] .hero-image-frame {
  border-color: #2a3038;
  border-radius: 0;
  box-shadow: 6px 6px 0 rgba(0, 0, 0, 0.35);
}

html[data-style="ops"] .hero-image-frame img {
  height: 320px;
}

html[data-style="ops"] .hero-badge {
  border-radius: 0;
  border-color: #c9ced5;
  box-shadow: 3px 3px 0 rgba(0, 0, 0, 0.25);
}

html[data-style="ops"] .hero-stat strong {
  font-family: var(--font-mono);
}

html[data-style="ops"] .category-btn {
  font-family: var(--font-mono);
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

html[data-style="ops"] .category-index {
  color: var(--text-muted);
}

html[data-style="ops"] .section-title {
  font-family: var(--font-mono);
  font-size: 18px;
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

html[data-style="ops"] .filter-tabs {
  border-radius: 0;
  border-color: var(--border-color);
}

html[data-style="ops"] .filter-btn {
  border-radius: 0;
  font-family: var(--font-mono);
  font-size: 11px;
  text-transform: uppercase;
}

html[data-style="ops"] .goods-card {
  border-color: var(--border-strong);
  box-shadow: 3px 3px 0 rgba(12, 14, 17, 0.1);
}

html[data-style="ops"] .goods-card:hover {
  box-shadow: 5px 5px 0 rgba(12, 14, 17, 0.16);
}

html[data-style="ops"] .discount-tag,
html[data-style="ops"] .stock-tag,
html[data-style="ops"] .buy-btn,
html[data-style="ops"] .service-icon {
  border-radius: 0;
}

html[data-style="ops"] .buy-btn {
  font-family: var(--font-mono);
  text-transform: uppercase;
  letter-spacing: 0.04em;
  font-size: 11px;
}

html[data-style="ops"] .service-title {
  font-family: var(--font-mono);
  text-transform: uppercase;
  letter-spacing: 0.05em;
  font-size: 11px;
}

html[data-style="ops"] .site-footer {
  border-top-color: var(--border-strong);
}

/* ============ 方案三：清爽电商风细节 ============ */
html[data-style="shop"] .hero-title {
  font-size: 46px;
  letter-spacing: 0;
}

html[data-style="shop"] .hero-kicker {
  background: rgba(255, 255, 255, 0.6);
  border-color: var(--hero-border);
  border-radius: 999px;
}

html[data-style="shop"] .hero-image-frame {
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-lg);
}

html[data-style="shop"] .hero-image-frame img {
  height: 360px;
}

html[data-style="shop"] .hero-badge {
  border-radius: var(--radius-md);
  left: 18px;
  bottom: 18px;
}

html[data-style="shop"] .section-title {
  font-size: 26px;
  letter-spacing: 0;
}

html[data-style="shop"] .goods-card {
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
}

html[data-style="shop"] .goods-card:hover {
  box-shadow: var(--shadow-md);
}

html[data-style="shop"] .goods-name {
  font-size: 17px;
}

html[data-style="shop"] .price-now {
  font-family: var(--font-display);
  font-size: 25px;
  letter-spacing: 0;
}

html[data-style="shop"] .buy-btn {
  border-radius: var(--radius-md);
  padding: 0 14px;
}

html[data-style="shop"] .category-btn {
  border-radius: 999px;
  padding: 0 15px;
}

html[data-style="shop"] .category-index {
  display: none;
}

html[data-style="shop"] .service-strip {
  border-radius: var(--radius-lg);
  background: #fffdf9;
}

html[data-style="shop"] .service-icon {
  border-radius: 50%;
}

html.dark[data-style="shop"] .hero-kicker {
  background: rgba(255, 255, 255, 0.06);
}

html.dark[data-style="shop"] .service-strip {
  background: #1c1814;
}

html.dark[data-style="ops"] .hero-btn.btn-secondary {
  background: transparent;
  color: #f2f5f8;
  border-color: #3a424b;
}

/* ============ 响应式 ============ */
@media (max-width: 1080px) {
  .goods-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .search-box {
    width: 170px;
  }
}

@media (max-width: 920px) {
  .site-nav {
    display: none;
  }

  .hero-inner {
    grid-template-columns: 1fr;
    gap: 28px;
    padding: 36px 20px 40px;
  }

  .hero-image-frame img,
  html[data-style="shop"] .hero-image-frame img,
  html[data-style="ops"] .hero-image-frame img {
    height: 280px;
  }

  .footer-inner {
    grid-template-columns: 1fr 1fr;
  }

  .service-strip {
    grid-template-columns: 1fr;
  }

  .service-item {
    border-right: none;
    border-bottom: 1px solid var(--border-light);
  }

  .service-item:last-child {
    border-bottom: none;
  }
}

@media (max-width: 720px) {
  .search-box,
  .user-name,
  .user-chevron {
    display: none;
  }

  .header-inner {
    gap: 12px;
    padding: 0 16px;
  }

  .catalog-inner,
  .footer-inner {
    padding: 0 16px;
  }

  .section-head {
    flex-direction: column;
    align-items: flex-start;
  }

  .goods-grid {
    grid-template-columns: 1fr;
  }

  .footer-inner {
    grid-template-columns: 1fr;
    gap: 24px;
  }

  .footer-bottom {
    flex-direction: column;
    padding: 16px 16px 0;
  }
}
</style>
