<script setup>
import {ref} from 'vue'
import request from '../utils/request'
import {useRouter} from 'vue-router'
import {setAuthTokens} from '../utils/auth'

const router = useRouter()

const username = ref('')
const password = ref('')
const loading = ref(false)
const errorMessage = ref('')
const isFocused = ref({ username: false, password: false })

const handleLogin = async () => {
  if (!username.value || !password.value) {
    errorMessage.value = '请输入用户名和密码'
    return
  }

  loading.value = true
  errorMessage.value = ''

  try {
    const response = await request.post('/auth/login', {
      username: username.value,
      password: password.value
    })

    if (response.data.code === 0) {
      const loginData = response.data.data
      if (typeof loginData === 'string') {
        setAuthTokens({ accessToken: loginData })
      } else {
        setAuthTokens(loginData || {})
      }
      localStorage.setItem('currentUser', JSON.stringify({
        username: username.value,
        role: '管理员',
        lastLogin: new Date().toLocaleString('zh-CN')
      }))
      router.push('/dashboard')
    } else {
      errorMessage.value = response.data.msg || '登录失败'
    }
  } catch (error) {
    errorMessage.value = '网络错误，请稍后重试'
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <aside class="login-aside">
      <div class="aside-top">
        <div class="brand">
          <span class="brand-mark">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
              <path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/>
            </svg>
          </span>
          <span class="brand-kicker">GOODSKILL ADMIN</span>
        </div>
        <h1 class="aside-title">GoodsKill</h1>
        <p class="aside-subtitle">高性能秒杀后台管理系统</p>
        <p class="aside-desc">统一管理商品、订单、用户与秒杀策略，支撑高并发场景下的运营与演练。</p>
      </div>
      <div class="aside-bottom">
        <div class="aside-status">
          <span class="status-dot"></span>
          <span>系统服务运行正常</span>
        </div>
        <div class="aside-meta">v1.0.0 · 2026</div>
      </div>
    </aside>

    <main class="login-main">
      <div class="login-card">
        <div class="card-header">
          <h2>登录后台</h2>
          <p>请输入管理员账号和密码</p>
        </div>

        <form @submit.prevent="handleLogin" class="login-form">
          <div class="form-group">
            <label for="username">用户名</label>
            <div class="input-box" :class="{ focused: isFocused.username }">
              <svg class="input-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                <circle cx="12" cy="7" r="4"/>
              </svg>
              <input
                type="text"
                id="username"
                v-model="username"
                @focus="isFocused.username = true"
                @blur="isFocused.username = false"
                :disabled="loading"
                autocomplete="username"
                placeholder="请输入用户名"
              />
            </div>
          </div>

          <div class="form-group">
            <label for="password">密码</label>
            <div class="input-box" :class="{ focused: isFocused.password }">
              <svg class="input-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <rect x="3" y="11" width="18" height="11" rx="2"/>
                <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
              </svg>
              <input
                type="password"
                id="password"
                v-model="password"
                @focus="isFocused.password = true"
                @blur="isFocused.password = false"
                :disabled="loading"
                autocomplete="current-password"
                placeholder="请输入密码"
              />
            </div>
          </div>

          <div v-if="errorMessage" class="error-banner">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
              <circle cx="12" cy="12" r="10"/>
              <line x1="12" y1="8" x2="12" y2="12"/>
              <line x1="12" y1="16" x2="12.01" y2="16"/>
            </svg>
            <span>{{ errorMessage }}</span>
          </div>

          <button type="submit" class="submit-btn" :disabled="loading">
            <span v-if="!loading">登 录</span>
            <span v-else class="spinner"></span>
          </button>
        </form>

        <div class="card-footer">
          <p>© 2026 GoodsKill Admin. All rights reserved.</p>
        </div>
      </div>
    </main>
  </div>
</template>

<style scoped>
.login-page {
  width: 100vw;
  height: 100vh;
  display: flex;
  background: var(--bg-primary);
  font-family: var(--font-sans);
  overflow: hidden;
}

/* 左侧品牌区 */
.login-aside {
  width: 44%;
  max-width: 560px;
  min-width: 380px;
  background: var(--sidebar-bg);
  border-right: 1px solid var(--sidebar-border);
  padding: 48px 44px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.aside-top {
  display: flex;
  flex-direction: column;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 44px;
}

.brand-mark {
  width: 30px;
  height: 30px;
  background: var(--accent-primary);
  color: var(--accent-contrast);
  border-radius: var(--radius-sm);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.brand-kicker {
  font-family: var(--font-mono);
  font-size: 11px;
  letter-spacing: 0.14em;
  color: var(--text-tertiary);
}

.aside-title {
  font-family: var(--font-display);
  font-size: 38px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 8px;
  letter-spacing: -0.02em;
  line-height: 1.1;
}

.aside-subtitle {
  font-size: 16px;
  font-weight: 500;
  color: var(--text-secondary);
  margin: 0 0 18px;
}

.aside-desc {
  font-size: 13px;
  line-height: 1.7;
  color: var(--text-tertiary);
  margin: 0;
  max-width: 360px;
}

.aside-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding-top: 20px;
  border-top: 1px solid var(--sidebar-border);
  font-size: 12px;
  color: var(--text-tertiary);
}

.aside-status {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  color: var(--text-secondary);
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--success-color);
}

.aside-meta {
  font-family: var(--font-mono);
  font-size: 11px;
  color: var(--text-tertiary);
}

/* 右侧表单区 */
.login-main {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px;
  overflow-y: auto;
}

.login-card {
  width: 100%;
  max-width: 380px;
  padding: 28px;
  background: var(--bg-card, var(--bg-secondary));
  border: 1px solid var(--border-color);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-sm);
}

.card-header {
  margin-bottom: 26px;
}

.card-header h2 {
  font-family: var(--font-display);
  font-size: 22px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 6px;
  letter-spacing: -0.01em;
}

.card-header p {
  font-size: 13px;
  color: var(--text-tertiary);
  margin: 0;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group label {
  display: block;
  font-size: 12px;
  font-weight: 500;
  color: var(--text-secondary);
  margin-bottom: 6px;
}

.input-box {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 40px;
  padding: 0 12px;
  background: var(--input-bg);
  border: 1px solid var(--input-border);
  border-radius: var(--radius-sm);
  transition: border-color var(--transition-fast), box-shadow var(--transition-fast);
}

.input-box.focused {
  border-color: var(--accent-primary);
  box-shadow: var(--focus-ring);
}

.input-icon {
  color: var(--text-tertiary);
  flex-shrink: 0;
}

.input-box.focused .input-icon {
  color: var(--accent-primary);
}

.input-box input {
  flex: 1;
  min-width: 0;
  height: 100%;
  border: none;
  outline: none;
  background: transparent;
  color: var(--text-primary);
  font-size: 13px;
}

.input-box input::placeholder {
  color: var(--text-tertiary);
  opacity: 0.75;
}

.input-box input:-webkit-autofill,
.input-box input:-webkit-autofill:hover,
.input-box input:-webkit-autofill:focus {
  -webkit-box-shadow: 0 0 0 30px var(--input-bg) inset !important;
  -webkit-text-fill-color: var(--text-primary) !important;
  transition: background-color 5000s ease-in-out 0s;
}

.error-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 12px;
  background: var(--danger-light);
  border: 1px solid var(--danger-color);
  border-radius: var(--radius-sm);
  color: var(--danger-color);
  font-size: 12px;
}

.submit-btn {
  height: 40px;
  margin-top: 4px;
  border: none;
  border-radius: var(--radius-sm);
  background: var(--accent-primary);
  color: var(--accent-contrast);
  font-size: 14px;
  font-weight: 600;
  letter-spacing: 0.04em;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background var(--transition-fast);
}

.submit-btn:hover:not(:disabled) {
  background: var(--accent-hover);
}

.submit-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.35);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.card-footer {
  margin-top: 28px;
  padding-top: 16px;
  border-top: 1px solid var(--border-light);
}

.card-footer p {
  margin: 0;
  font-size: 11px;
  color: var(--text-tertiary);
  font-family: var(--font-mono);
}

/* ===== 运维 / 终端风 ===== */
html[data-style="ops"] .login-aside {
  background: #111417;
  border-right-color: #23282e;
}

html[data-style="ops"] .login-aside .brand-mark {
  border-radius: 2px;
}

html[data-style="ops"] .login-aside .brand-kicker {
  color: #7f8b97;
}

html[data-style="ops"] .login-aside .aside-title,
html[data-style="ops"] .login-aside .aside-subtitle {
  color: #f2f5f8;
}

html[data-style="ops"] .login-aside .aside-desc {
  color: #9aa5b1;
}

html[data-style="ops"] .login-aside .aside-bottom {
  border-top-color: #23282e;
  color: #7f8b97;
}

html[data-style="ops"] .login-aside .aside-status {
  color: #c5ced8;
  font-family: var(--font-mono);
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.06em;
}

html[data-style="ops"] .login-aside .status-dot {
  border-radius: 1px;
  background: #3ddc84;
}

html[data-style="ops"] .login-aside .aside-desc,
html[data-style="ops"] .login-aside .brand-kicker,
html[data-style="ops"] .login-aside .aside-meta {
  font-family: var(--font-mono);
}

html[data-style="ops"] .card-header h2 {
  font-family: var(--font-mono);
  text-transform: uppercase;
  letter-spacing: 0.02em;
  font-size: 18px;
}

html[data-style="ops"] .login-card {
  padding: 26px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-strong);
  box-shadow: var(--shadow-lg);
}

html[data-style="ops"] .submit-btn {
  font-family: var(--font-mono);
  text-transform: uppercase;
  letter-spacing: 0.1em;
}

/* ===== 清爽电商风 ===== */
html[data-style="shop"] .login-aside {
  background: #f3ebe0;
  border-right-color: #e3d7c7;
}

html[data-style="shop"] .login-aside .aside-title {
  font-size: 42px;
  letter-spacing: 0;
}

html[data-style="shop"] .login-aside .aside-subtitle {
  font-family: var(--font-display);
}

html[data-style="shop"] .login-card {
  padding: 30px;
  background: var(--bg-secondary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-md);
}

html[data-theme="dark"][data-style="shop"] .login-aside {
  background: #1a1612;
  border-right-color: #332b24;
}

html[data-theme="dark"][data-style="shop"] .login-aside .aside-bottom {
  border-top-color: #332b24;
}

html[data-style="shop"] .card-header h2 {
  font-size: 24px;
}

html[data-style="shop"] .input-box,
html[data-style="shop"] .submit-btn {
  height: 42px;
  border-radius: var(--radius-md);
}

@media (max-width: 900px) {
  .login-aside {
    display: none;
  }

  .login-main {
    padding: 24px;
  }
}
</style>
