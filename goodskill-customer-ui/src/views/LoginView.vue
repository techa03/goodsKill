<template>
  <div class="login-page">
    <div class="login-shell">
      <router-link to="/" class="login-brand">
        <span class="brand-mark">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
            <path d="M16 11V7a4 4 0 0 0-8 0v4M5 9h14l1 12H4L5 9z" />
          </svg>
        </span>
        <span class="brand-text">
          <span class="brand-name">秒杀商城</span>
          <span class="brand-sub">GOODSKILL</span>
        </span>
      </router-link>

      <div class="login-card">
        <div class="card-header">
          <h1>欢迎登录</h1>
          <p>请输入您的账号和密码</p>
        </div>

        <form @submit.prevent="handleLogin" class="login-form">
          <div class="form-group">
            <label for="username">用户名</label>
            <div class="input-box">
              <svg class="input-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0zM12 14a7 7 0 0 0-7 7h14a7 7 0 0 0-7-7z" />
              </svg>
              <input
                type="text"
                id="username"
                v-model="form.username"
                placeholder="请输入用户名"
                required
              />
            </div>
          </div>

          <div class="form-group">
            <label for="password">密码</label>
            <div class="input-box">
              <svg class="input-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <rect x="3" y="11" width="18" height="11" rx="2" />
                <path d="M7 11V7a5 5 0 0 1 10 0v4" />
              </svg>
              <input
                type="password"
                id="password"
                v-model="form.password"
                placeholder="请输入密码"
                required
              />
            </div>
          </div>

          <div v-if="error" class="error-banner">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
              <circle cx="12" cy="12" r="10" />
              <line x1="12" y1="8" x2="12" y2="12" />
              <line x1="12" y1="16" x2="12.01" y2="16" />
            </svg>
            <span>{{ error }}</span>
          </div>

          <button type="submit" :disabled="loading" class="submit-btn">
            <span v-if="loading" class="spinner"></span>
            <span>{{ loading ? '登录中...' : '登录' }}</span>
          </button>
        </form>

        <div class="demo-account">
          <div class="demo-title">本地 Mock 演示账号</div>
          <div class="demo-row">
            <span>用户名</span>
            <code>test03</code>
          </div>
          <div class="demo-row">
            <span>密码</span>
            <code>aa123456</code>
          </div>
        </div>
      </div>

      <p class="login-foot">© 2026 秒杀商城 · GoodsKill Customer</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '../api'
import { useUserStore } from '../stores'

const router = useRouter()
const { login } = useUserStore()

const form = ref({
  username: '',
  password: ''
})

const loading = ref(false)
const error = ref('')

const handleLogin = async () => {
  loading.value = true
  error.value = ''
  try {
    const response = await api.login(form.value)
    if (response.code === 0 || response.code === 200) {
      const { accessToken } = response.data
      login(accessToken, 1, form.value.username, null)
      try {
        const userInfoResponse = await api.getCustomerUserInfo()
        if (userInfoResponse.code === 0 || userInfoResponse.code === 200) {
          login(accessToken, userInfoResponse.data.userId, userInfoResponse.data.username, userInfoResponse.data.mobile)
        }
      } catch (e) {
        console.error('获取用户信息失败:', e)
      }
      router.push('/')
    } else {
      error.value = response.message || response.msg || '登录失败'
    }
  } catch (err) {
    error.value = '登录失败，请稍后重试'
    console.error('登录失败:', err)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px 16px 72px;
  background: var(--bg-primary);
  color: var(--text-primary);
  font-family: var(--font-sans);
}

.login-shell {
  width: 100%;
  max-width: 400px;
}

.login-brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  text-decoration: none;
  color: var(--text-primary);
}

.brand-mark {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-sm);
  background: var(--accent-primary);
  color: var(--accent-contrast);
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.brand-name {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
}

.brand-sub {
  font-family: var(--font-mono);
  font-size: 9px;
  letter-spacing: 0.16em;
  color: var(--text-muted);
  margin-top: 2px;
}

.login-card {
  padding: 28px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-md);
}

.card-header {
  margin-bottom: 22px;
}

.card-header h1 {
  margin: 0 0 6px;
  font-family: var(--font-display);
  font-size: 22px;
  font-weight: 700;
  letter-spacing: -0.01em;
  color: var(--text-primary);
}

.card-header p {
  margin: 0;
  font-size: 13px;
  color: var(--text-muted);
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 6px;
  font-size: 12px;
  font-weight: 500;
  color: var(--text-secondary);
}

.input-box {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 40px;
  padding: 0 12px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.input-box:focus-within {
  border-color: var(--accent-primary);
  box-shadow: 0 0 0 3px var(--accent-light);
}

.input-icon {
  color: var(--text-muted);
  flex-shrink: 0;
}

.input-box:focus-within .input-icon {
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
  color: var(--text-muted);
  opacity: 0.75;
}

.error-banner {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 9px 12px;
  background: var(--danger-light, #fdecea);
  border: 1px solid var(--danger);
  border-radius: var(--radius-sm);
  color: var(--danger);
  font-size: 12px;
}

.submit-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  height: 40px;
  margin-top: 2px;
  border: none;
  border-radius: var(--radius-sm);
  background: var(--accent-primary);
  color: var(--accent-contrast);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.15s ease;
}

.submit-btn:hover:not(:disabled) {
  background: var(--accent-hover);
}

.submit-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.spinner {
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

.demo-account {
  margin-top: 22px;
  padding: 12px 14px;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
}

.demo-title {
  margin-bottom: 8px;
  font-size: 11px;
  font-weight: 600;
  color: var(--text-secondary);
  letter-spacing: 0.02em;
}

.demo-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: var(--text-muted);
  padding: 2px 0;
}

.demo-row code {
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--text-primary);
}

.login-foot {
  margin: 18px 0 0;
  text-align: center;
  font-family: var(--font-mono);
  font-size: 10px;
  color: var(--text-muted);
}

/* ===== 运维 / 终端风 ===== */
html[data-style="ops"] .brand-mark,
html[data-style="ops"] .login-card,
html[data-style="ops"] .input-box,
html[data-style="ops"] .submit-btn,
html[data-style="ops"] .demo-account {
  border-radius: 0;
}

html[data-style="ops"] .login-card {
  border-color: var(--border-strong);
  box-shadow: var(--shadow-lg);
}

html[data-style="ops"] .card-header h1 {
  font-family: var(--font-mono);
  text-transform: uppercase;
  font-size: 18px;
  letter-spacing: 0.02em;
}

html[data-style="ops"] .submit-btn {
  font-family: var(--font-mono);
  text-transform: uppercase;
  letter-spacing: 0.1em;
}

html[data-style="ops"] .demo-title {
  font-family: var(--font-mono);
  text-transform: uppercase;
  letter-spacing: 0.08em;
  font-size: 10px;
}

/* ===== 清爽电商风 ===== */
html[data-style="shop"] .login-card {
  padding: 30px;
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-lg);
}

html[data-style="shop"] .card-header h1 {
  font-size: 26px;
  letter-spacing: 0;
}

html[data-style="shop"] .input-box,
html[data-style="shop"] .submit-btn {
  height: 42px;
  border-radius: var(--radius-md);
}

html[data-style="shop"] .submit-btn {
  font-size: 15px;
}

html[data-style="shop"] .demo-account {
  border-color: var(--border-color);
}
</style>
