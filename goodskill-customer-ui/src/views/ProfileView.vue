<template>
  <div class="shop-page">
    <ShopHeader active="profile" />

    <main class="page-main">
      <div class="page-heading">
        <div>
          <h1 class="page-title">个人中心</h1>
          <p class="page-sub">管理您的个人信息和订单</p>
        </div>
        <router-link to="/" class="btn-secondary">
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
            <path d="M10 19l-7-7m0 0l7-7m-7 7h18" />
          </svg>
          返回首页
        </router-link>
      </div>

      <div class="profile-grid">
        <!-- 左侧 -->
        <div class="profile-main">
          <!-- 基本信息 -->
          <section class="panel">
            <div class="panel-head">
              <h2 class="panel-title">基本信息</h2>
              <div class="head-actions">
                <button v-if="!isEditing" @click="startEditing" class="btn-primary btn-sm">
                  <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9">
                    <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7" />
                    <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z" />
                  </svg>
                  编辑资料
                </button>
                <template v-else>
                  <button @click="cancelEditing" class="btn-secondary btn-sm">取消</button>
                  <button @click="saveUserInfo" :disabled="saving" class="btn-primary btn-sm">
                    <span v-if="saving" class="btn-spinner"></span>
                    <span v-else>保存</span>
                  </button>
                </template>
              </div>
            </div>

            <!-- 头像上传区域 -->
            <div class="avatar-block">
              <div class="avatar-wrap" @click="triggerAvatarUpload">
                <div class="avatar-box">
                  <img
                    v-if="userInfo.avatar && userInfo.avatar.trim() !== ''"
                    :src="userInfo.avatar"
                    alt="头像"
                    @error="userInfo.avatar = ''"
                  />
                  <svg
                    v-else
                    width="30"
                    height="30"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    stroke-width="1.6"
                  >
                    <path d="M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0zM12 14a7 7 0 0 0-7 7h14a7 7 0 0 0-7-7z" />
                  </svg>
                  <div class="avatar-overlay">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                      <path d="M3 9a2 2 0 0 1 2-2h.93a2 2 0 0 0 1.664-.89l.812-1.22A2 2 0 0 1 10.07 4h3.86a2 2 0 0 1 1.664.89l.812 1.22A2 2 0 0 0 18.07 7H19a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V9z" />
                      <circle cx="12" cy="13" r="3" />
                    </svg>
                  </div>
                </div>
                <input
                  ref="avatarInput"
                  type="file"
                  accept="image/jpeg,image/png"
                  class="hidden-input"
                  @change="handleAvatarChange"
                />
                <div v-if="uploadingAvatar" class="avatar-loading">
                  <span class="btn-spinner light"></span>
                </div>
              </div>
              <div class="avatar-meta">
                <h3>{{ userInfo.username || '用户' }}</h3>
                <p>点击头像更换照片</p>
                <span>支持 JPG、PNG 格式，最大 2MB</span>
              </div>
            </div>

            <!-- 用户信息表单 -->
            <div class="form-grid">
              <div class="form-field">
                <label class="form-label">用户名</label>
                <div class="readonly-box">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <path d="M16 7a4 4 0 1 1-8 0 4 4 0 0 1 8 0zM12 14a7 7 0 0 0-7 7h14a7 7 0 0 0-7-7z" />
                  </svg>
                  <span class="readonly-value">{{ userInfo.username || '未设置' }}</span>
                  <span class="readonly-hint">暂不支持修改</span>
                </div>
              </div>

              <div class="form-field">
                <label class="form-label">手机号</label>
                <div class="readonly-box">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <rect x="5" y="2" width="14" height="20" rx="2" />
                    <path d="M12 18h.01" />
                  </svg>
                  <span class="readonly-value">{{ maskedMobile }}</span>
                  <span class="readonly-hint">暂不支持修改</span>
                </div>
              </div>

              <div class="form-field span-2">
                <label class="form-label">邮箱地址</label>
                <input
                  v-if="isEditing"
                  v-model="editForm.emailAddr"
                  type="email"
                  class="form-input"
                  placeholder="请输入邮箱地址"
                />
                <div v-else class="readonly-box plain">
                  <span class="readonly-value">{{ userInfo.emailAddr || '未设置' }}</span>
                </div>
              </div>
            </div>
          </section>

          <!-- 快捷入口 -->
          <section class="panel">
            <div class="panel-head">
              <h2 class="panel-title">快捷入口</h2>
            </div>
            <div class="quick-links">
              <router-link to="/orders" class="quick-link">
                <span class="quick-icon">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <path d="M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2M9 5a2 2 0 0 0 2 2h2a2 2 0 0 0 2-2M9 5a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2" />
                  </svg>
                </span>
                <span class="quick-text">
                  <strong>我的订单</strong>
                  <em>查看和管理您的订单</em>
                </span>
                <svg class="quick-arrow" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                  <path d="M9 5l7 7-7 7" />
                </svg>
              </router-link>

              <router-link to="/" class="quick-link">
                <span class="quick-icon">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <path d="M16 11V7a4 4 0 0 0-8 0v4M5 9h14l1 12H4L5 9z" />
                  </svg>
                </span>
                <span class="quick-text">
                  <strong>继续购物</strong>
                  <em>浏览更多商品</em>
                </span>
                <svg class="quick-arrow" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                  <path d="M9 5l7 7-7 7" />
                </svg>
              </router-link>
            </div>
          </section>
        </div>

        <!-- 右侧：订单统计 -->
        <aside class="profile-side">
          <section class="panel stats-panel">
            <div class="panel-head">
              <h2 class="panel-title">订单统计</h2>
            </div>
            <div class="stat-list">
              <div class="stat-row">
                <span class="stat-icon">
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <path d="M9 5H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V7a2 2 0 0 0-2-2h-2M9 5a2 2 0 0 0 2 2h2a2 2 0 0 0 2-2M9 5a2 2 0 0 1 2-2h2a2 2 0 0 1 2 2" />
                  </svg>
                </span>
                <span class="stat-label">全部订单</span>
                <strong class="stat-value">{{ orderStats.all }}</strong>
              </div>
              <div class="stat-row">
                <span class="stat-icon pending">
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <circle cx="12" cy="12" r="9" />
                    <path d="M12 7v5l3 2" />
                  </svg>
                </span>
                <span class="stat-label">待支付</span>
                <strong class="stat-value">{{ orderStats.pending }}</strong>
              </div>
              <div class="stat-row">
                <span class="stat-icon paid">
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <path d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                  </svg>
                </span>
                <span class="stat-label">已支付</span>
                <strong class="stat-value">{{ orderStats.paid }}</strong>
              </div>
              <div class="stat-row">
                <span class="stat-icon cancelled">
                  <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                    <circle cx="12" cy="12" r="9" />
                    <path d="M15 9l-6 6M9 9l6 6" />
                  </svg>
                </span>
                <span class="stat-label">已取消</span>
                <strong class="stat-value">{{ orderStats.cancelled }}</strong>
              </div>
            </div>
          </section>
        </aside>
      </div>
    </main>

    <!-- Toast提示 -->
    <transition name="fade">
      <div
        v-if="toast.visible"
        class="shop-toast"
        :class="toast.type === 'success' ? 'is-success' : 'is-error'"
      >
        <svg
          v-if="toast.type === 'success'"
          width="15"
          height="15"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          stroke-width="2"
          style="color: var(--success)"
        >
          <path d="M5 13l4 4L19 7" />
        </svg>
        <svg
          v-else
          width="15"
          height="15"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          stroke-width="2"
          style="color: var(--danger)"
        >
          <path d="M6 18L18 6M6 6l12 12" />
        </svg>
        <span>{{ toast.message }}</span>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { api } from '../api'
import { useUserStore } from '../stores'
import ShopHeader from '../components/ShopHeader.vue'

const { updateUserInfo, updateAvatar } = useUserStore()

// 用户信息
const userInfo = reactive({
  userId: null,
  username: '',
  mobile: '',
  avatar: '',
  emailAddr: ''
})

// 编辑状态
const isEditing = ref(false)
const saving = ref(false)
const uploadingAvatar = ref(false)
const avatarInput = ref(null)

// 编辑表单
const editForm = reactive({
  emailAddr: ''
})

// 订单统计
const orderStats = reactive({
  all: 0,
  pending: 0,
  paid: 0,
  cancelled: 0
})

// 手机号脱敏
const maskedMobile = computed(() => {
  if (!userInfo.mobile || userInfo.mobile.length !== 11) {
    return userInfo.mobile || '未绑定'
  }
  return userInfo.mobile.slice(0, 3) + '****' + userInfo.mobile.slice(7)
})

// Toast提示
const toast = reactive({
  visible: false,
  type: 'success',
  message: ''
})

// 显示Toast
const showToast = (message, type = 'success') => {
  toast.visible = true
  toast.type = type
  toast.message = message
  setTimeout(() => {
    toast.visible = false
  }, 2000)
}

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    const response = await api.getCustomerUserInfo()
    if (response.code === 0 || response.code === 200) {
      const data = response.data
      userInfo.userId = data.userId
      userInfo.username = data.username
      userInfo.mobile = data.mobile
      userInfo.avatar = data.avatar
      userInfo.emailAddr = data.emailAddr
    }
  } catch (error) {
    showToast('获取用户信息失败', 'error')
  }
}

// 获取订单统计
const fetchOrderStats = async () => {
  try {
    const response = await api.getOrderList({ pageNum: 1, pageSize: 100 })
    if (response.code === 0 || response.code === 200) {
      const orders = response.data.records || []
      orderStats.all = orders.length
      orderStats.pending = orders.filter(o => o.status === 0 || o.status === 1).length
      orderStats.paid = orders.filter(o => o.status === 2).length
      orderStats.cancelled = orders.filter(o => o.status === 3).length
    }
  } catch (error) {
    console.error('获取订单统计失败:', error)
  }
}

// 开始编辑
const startEditing = () => {
  editForm.emailAddr = userInfo.emailAddr
  isEditing.value = true
}

// 取消编辑
const cancelEditing = () => {
  isEditing.value = false
}

// 保存用户信息
const saveUserInfo = async () => {
  if (!editForm.emailAddr.trim()) {
    showToast('邮箱不能为空', 'error')
    return
  }

  saving.value = true
  try {
    const response = await api.updateCustomerUserInfo({
      username: userInfo.username,
      emailAddr: editForm.emailAddr
    })
    if (response.code === 0 || response.code === 200) {
      userInfo.emailAddr = response.data.emailAddr
      updateUserInfo(response.data)
      showToast('保存成功')
      isEditing.value = false
    } else {
      // 显示服务器返回的错误信息
      const errorMsg = response.msg || response.message || '保存失败'
      showToast(errorMsg, 'error')
    }
  } catch (error) {
    // 显示服务器返回的错误信息
    let errorMsg = '保存失败'
    if (error.response?.data?.msg) {
      errorMsg = error.response.data.msg
    } else if (error.response?.data?.message) {
      errorMsg = error.response.data.message
    } else if (error.msg) {
      errorMsg = error.msg
    } else if (error.message) {
      errorMsg = error.message
    }
    showToast(errorMsg, 'error')
  } finally {
    saving.value = false
  }
}

// 触发头像上传
const triggerAvatarUpload = () => {
  avatarInput.value.click()
}

// 处理头像变更
const handleAvatarChange = async (event) => {
  const file = event.target.files[0]
  if (!file) return

  // 验证文件类型
  if (!['image/jpeg', 'image/png'].includes(file.type)) {
    showToast('只支持 JPG、PNG 格式的图片', 'error')
    return
  }

  // 验证文件大小 (2MB)
  if (file.size > 2 * 1024 * 1024) {
    showToast('图片大小不能超过 2MB', 'error')
    return
  }

  uploadingAvatar.value = true
  try {
    // 上传头像到common服务
    const uploadResponse = await api.uploadAvatar(file)
    if (uploadResponse.code === 0 || uploadResponse.code === 200) {
      const avatarUrl = uploadResponse.data
      // 更新用户头像
      const updateResponse = await api.updateCustomerUserAvatar(avatarUrl)
      if (updateResponse.code === 0 || updateResponse.code === 200) {
        userInfo.avatar = avatarUrl
        updateAvatar(avatarUrl)
        showToast('头像上传成功')
      } else {
        showToast(updateResponse.message || '头像更新失败', 'error')
      }
    } else {
      showToast(uploadResponse.message || '头像上传失败', 'error')
    }
  } catch (error) {
    showToast('头像上传失败', 'error')
  } finally {
    uploadingAvatar.value = false
    // 清空input
    event.target.value = ''
  }
}

onMounted(() => {
  fetchUserInfo()
  fetchOrderStats()
})
</script>

<style scoped>
.profile-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.8fr) minmax(260px, 1fr);
  gap: 16px;
  align-items: start;
}

.profile-main,
.profile-side {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-width: 0;
}

.head-actions {
  display: flex;
  gap: 6px;
}

.avatar-block {
  display: flex;
  align-items: center;
  gap: 18px;
  margin-bottom: 20px;
}

.avatar-wrap {
  position: relative;
  width: 84px;
  height: 84px;
  flex-shrink: 0;
  cursor: pointer;
}

.avatar-box {
  position: relative;
  width: 100%;
  height: 100%;
  overflow: hidden;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  background: var(--bg-tertiary);
  color: var(--text-muted);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-box img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(15, 23, 42, 0.45);
  color: #fff;
  opacity: 0;
  transition: opacity 0.15s ease;
}

.avatar-wrap:hover .avatar-overlay {
  opacity: 1;
}

.hidden-input {
  display: none;
}

.avatar-loading {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(15, 23, 42, 0.5);
  border-radius: var(--radius-md);
}

.avatar-meta h3 {
  margin: 0 0 3px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.avatar-meta p {
  margin: 0 0 2px;
  font-size: 12px;
  color: var(--text-secondary);
}

.avatar-meta span {
  font-size: 11px;
  color: var(--text-muted);
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px 16px;
}

.form-grid .span-2 {
  grid-column: 1 / -1;
}

.readonly-box {
  display: flex;
  align-items: center;
  gap: 8px;
  min-height: 38px;
  padding: 0 12px;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  color: var(--text-muted);
  font-size: 13px;
}

.readonly-box.plain {
  background: var(--bg-card);
}

.readonly-value {
  color: var(--text-primary);
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.readonly-hint {
  margin-left: auto;
  font-size: 11px;
  color: var(--text-muted);
  white-space: nowrap;
}

/* 快捷入口 */
.quick-links {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
}

.quick-link {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  text-decoration: none;
  transition: border-color 0.15s ease, background 0.15s ease;
}

.quick-link:hover {
  background: var(--bg-tertiary);
  border-color: var(--border-strong);
}

.quick-icon {
  width: 32px;
  height: 32px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: var(--accent-light);
  color: var(--accent-primary);
  border-radius: var(--radius-sm);
  flex-shrink: 0;
}

.quick-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.quick-text strong {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
}

.quick-text em {
  font-style: normal;
  font-size: 12px;
  color: var(--text-muted);
}

.quick-arrow {
  margin-left: auto;
  color: var(--text-muted);
  flex-shrink: 0;
}

/* 订单统计 */
.stats-panel {
  position: sticky;
  top: 80px;
}

.stat-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-light);
  border-radius: var(--radius-sm);
}

.stat-icon {
  width: 28px;
  height: 28px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
  flex-shrink: 0;
}

.stat-icon.pending { color: var(--warning); }
.stat-icon.paid { color: var(--success); }
.stat-icon.cancelled { color: var(--danger); }

.stat-label {
  font-size: 12px;
  color: var(--text-secondary);
}

.stat-value {
  margin-left: auto;
  font-family: var(--font-mono);
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
}

.btn-spinner {
  width: 13px;
  height: 13px;
  border: 2px solid rgba(255, 255, 255, 0.35);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

.btn-spinner.light {
  border-color: rgba(255, 255, 255, 0.35);
  border-top-color: #fff;
}

@keyframes spin {
  to { transform: rotate(360deg); }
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
  .profile-grid {
    grid-template-columns: 1fr;
  }

  .stats-panel {
    position: static;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .quick-links {
    grid-template-columns: 1fr;
  }
}
</style>
