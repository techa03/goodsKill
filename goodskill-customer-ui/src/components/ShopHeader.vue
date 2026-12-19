<template>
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
        <router-link to="/" class="nav-link" :class="{ active: active === 'home' }">首页</router-link>
        <router-link to="/orders" class="nav-link" :class="{ active: active === 'orders' }">我的订单</router-link>
        <router-link to="/profile" class="nav-link" :class="{ active: active === 'profile' }">个人中心</router-link>
      </nav>

      <div class="header-actions">
        <div v-if="showSearch" class="search-box">
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
            <circle cx="11" cy="11" r="7" />
            <line x1="21" y1="21" x2="16.65" y2="16.65" />
          </svg>
          <input
            type="text"
            :value="searchQuery"
            placeholder="搜索商品..."
            @input="$emit('update:searchQuery', $event.target.value)"
          />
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
          <button @click="showUserMenu = !showUserMenu" class="user-trigger">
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
            <router-link to="/profile" @click="showUserMenu = false">个人中心</router-link>
            <router-link to="/orders" @click="showUserMenu = false">我的订单</router-link>
            <div class="dropdown-divider"></div>
            <button class="danger" @click="handleLogout">退出登录</button>
          </div>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore, useThemeStore } from '../stores'

defineProps({
  active: {
    type: String,
    default: 'home'
  },
  showSearch: {
    type: Boolean,
    default: false
  },
  searchQuery: {
    type: String,
    default: ''
  }
})

defineEmits(['update:searchQuery'])

const router = useRouter()
const { user, logout } = useUserStore()
const { toggleTheme } = useThemeStore()
const showUserMenu = ref(false)

const handleLogout = () => {
  showUserMenu.value = false
  logout()
  router.push('/login')
}
</script>
