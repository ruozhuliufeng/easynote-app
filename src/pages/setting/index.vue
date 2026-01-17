<template>
  <view class="setting-page">
    <!-- 用户信息卡片 -->
    <view class="user-card">
      <view class="user-header">
        <view class="user-avatar">
          {{ (userStore.userInfo?.nickname || userStore.userInfo?.username || '用').charAt(0) }}
        </view>
        <view class="user-info">
          <text class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username || '未登录' }}</text>
          <text class="user-id">ID: {{ userStore.userInfo?.id || '-' }}</text>
        </view>
        <view class="edit-icon" @click="openProfileDialog">
          <uni-icons type="compose" size="22" color="rgba(255,255,255,0.8)" />
        </view>
      </view>
      <view class="user-stats">
        <view class="stat-item" @click="uni.switchTab({ url: '/pages/ledger/index' })">
          <uni-icons type="list" size="20" color="rgba(255,255,255,0.9)" />
          <text class="stat-label">账本</text>
        </view>
        <view class="stat-item" @click="goToPage('/pages/income/index')">
          <uni-icons type="plus-filled" size="20" color="rgba(255,255,255,0.9)" />
          <text class="stat-label">收入</text>
        </view>
        <view class="stat-item" @click="goToPage('/pages/expense/index')">
          <uni-icons type="minus-filled" size="20" color="rgba(255,255,255,0.9)" />
          <text class="stat-label">支出</text>
        </view>
      </view>
    </view>

    <!-- 功能菜单 -->
    <view class="menu-section">
      <view class="section-title">
        <text>记账功能</text>
      </view>
      <view class="menu-card">
        <view class="menu-item" @click="goToPage('/pages/income/index')">
          <view class="menu-icon income">
            <uni-icons type="plus-filled" size="22" color="#7CB88F" />
          </view>
          <text class="menu-text">收入记录</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goToPage('/pages/expense/index')">
          <view class="menu-icon expense">
            <uni-icons type="minus-filled" size="22" color="#E8A598" />
          </view>
          <text class="menu-text">支出记录</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goToPage('/pages/bankcard/index')">
          <view class="menu-icon bankcard">
            <uni-icons type="wallet-filled" size="22" color="#4a9eff" />
          </view>
          <text class="menu-text">银行卡管理</text>
          <text class="menu-arrow">›</text>
        </view>
      </view>
    </view>

    <!-- 账户设置 -->
    <view class="menu-section">
      <view class="section-title">
        <text>账户设置</text>
      </view>
      <view class="menu-card">
        <view class="menu-item" @click="openProfileDialog">
          <view class="menu-icon profile">
            <uni-icons type="person-filled" size="22" color="#a855f7" />
          </view>
          <text class="menu-text">个人信息</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="showPasswordDialog = true">
          <view class="menu-icon security">
            <uni-icons type="locked-filled" size="22" color="#22d3ee" />
          </view>
          <text class="menu-text">修改密码</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item has-subtitle" @click="goToPage('/pages/setting/paymentMonitor')">
          <view class="menu-icon monitor">
            <uni-icons type="notification-filled" size="22" color="#4a9eff" />
          </view>
          <view class="menu-content">
            <view class="menu-row">
              <text class="menu-text">付款监听</text>
              <text class="monitor-status" :class="{ enabled: paymentMonitorEnabled }">{{ paymentMonitorStatus }}</text>
            </view>
            <text class="menu-subtitle" v-if="!paymentMonitorEnabled && paymentMonitorSupported">点击开启，支付后自动记账</text>
            <text class="menu-subtitle" v-else-if="paymentMonitorEnabled">支付宝/微信/云闪付付款后自动弹出记账</text>
          </view>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="themeStore.toggleTheme()">
          <view class="menu-icon theme">
            <uni-icons :type="themeStore.isDark ? 'star-filled' : 'circle-filled'" size="22" color="#22d3ee" />
          </view>
          <text class="menu-text">主题切换</text>
          <text class="theme-status">{{ themeStore.isDark ? '深色模式' : '浅色模式' }}</text>
          <text class="menu-arrow">›</text>
        </view>
      </view>
    </view>

    <!-- 关于应用 -->
    <view class="about-card">
      <view class="about-icon">
        <uni-icons type="compose" size="40" color="var(--text-tertiary)" />
      </view>
      <view class="about-info">
        <text class="about-title">简记 EasyNote</text>
        <text class="about-version">版本 1.0.0</text>
        <text class="about-desc">一款简洁温馨的个人/家庭记账应用</text>
      </view>
    </view>

    <!-- 退出登录 -->
    <button class="logout-btn" @click="handleLogout">
      <text>退出登录</text>
    </button>

    <!-- 底部提示 -->
    <view class="bottom-tip">
      <text>记录生活，让每一笔都有意义</text>
    </view>

    <!-- 个人信息弹窗 -->
    <view v-if="showProfileDialog" class="dialog-mask" @click="closeProfileDialog">
      <view class="dialog" @click.stop>
        <view class="dialog-header">
          <text>个人信息</text>
        </view>
        <view class="dialog-body">
          <view class="form-item">
            <text class="label">用户名</text>
            <textarea class="input disabled" :value="userStore.userInfo?.username" disabled auto-height />
          </view>
          <view class="form-item">
            <text class="label">昵称</text>
            <textarea
              class="input"
              v-model="profileNickname"
              placeholder="设置一个昵称~"
              :adjust-position="true"
              @click.stop
              auto-height
            />
          </view>
          <view class="form-item">
            <text class="label">手机号</text>
            <textarea
              class="input"
              v-model="profilePhone"
              placeholder="绑定手机号"
              maxlength="11"
              :adjust-position="true"
              @click.stop
              auto-height
            />
          </view>
        </view>
        <view class="dialog-footer">
          <button class="btn-cancel" @click="closeProfileDialog">取消</button>
          <button class="btn-confirm" @click="handleUpdateProfile">保存</button>
        </view>
      </view>
    </view>

    <!-- 修改密码弹窗 -->
    <view v-if="showPasswordDialog" class="dialog-mask" @click="showPasswordDialog = false">
      <view class="dialog" @click.stop>
        <view class="dialog-header">
          <text>修改密码</text>
        </view>
        <view class="dialog-body">
          <view class="form-item">
            <text class="label">当前密码</text>
            <textarea
              class="input"
              password
              v-model="passwordForm.oldPassword"
              placeholder="请输入当前密码"
              :adjust-position="true"
              @click.stop
              auto-height
            />
          </view>
          <view class="form-item">
            <text class="label">新密码</text>
            <textarea
              class="input"
              password
              v-model="passwordForm.newPassword"
              placeholder="请输入新密码（至少6位）"
              :adjust-position="true"
              @click.stop
              auto-height
            />
          </view>
          <view class="form-item">
            <text class="label">确认新密码</text>
            <textarea
              class="input"
              password
              v-model="passwordForm.confirmPassword"
              placeholder="请再次输入新密码"
              :adjust-position="true"
              @click.stop
              auto-height
            />
          </view>
        </view>
        <view class="dialog-footer">
          <button class="btn-cancel" @click="showPasswordDialog = false">取消</button>
          <button class="btn-confirm" @click="handleUpdatePassword">确定</button>
        </view>
      </view>
    </view>

    <!-- 自定义底部导航 -->
    <CustomTabBar :current="3" />
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import { useThemeStore } from '@/store/theme'
import { put } from '@/utils/request'
import CustomTabBar from '@/components/CustomTabBar.vue'
import {
  isSupported as isPaymentMonitorSupported,
  isAccessibilityEnabled,
  canDrawOverlays
} from '@/utils/paymentMonitor'

const userStore = useUserStore()
const themeStore = useThemeStore()
const showProfileDialog = ref(false)
const showPasswordDialog = ref(false)
const dialogKey = ref(0)

// 付款监听状态
const paymentMonitorSupported = ref(false)
const paymentMonitorEnabled = ref(false)

const checkPaymentMonitorStatus = () => {
  paymentMonitorSupported.value = isPaymentMonitorSupported()
  if (paymentMonitorSupported.value) {
    paymentMonitorEnabled.value = isAccessibilityEnabled() && canDrawOverlays()
  }
}

const paymentMonitorStatus = computed(() => {
  // #ifdef APP-PLUS
  const systemInfo = uni.getSystemInfoSync()
  if (systemInfo.platform !== 'android') {
    return '仅支持Android'
  }
  if (!paymentMonitorSupported.value) {
    return '插件未加载'
  }
  return paymentMonitorEnabled.value ? '已开启' : '未开启'
  // #endif
  // #ifndef APP-PLUS
  return '仅支持App'
  // #endif
})

const profileNickname = ref('')
const profilePhone = ref('')

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const goToPage = (url: string) => {
  uni.navigateTo({ url })
}

const openProfileDialog = async () => {
  uni.showLoading({ title: '加载中...' })
  try {
    await userStore.getUserInfo()
    profileNickname.value = userStore.userInfo?.nickname || ''
    profilePhone.value = userStore.userInfo?.phone || ''
    showProfileDialog.value = true
  } finally {
    uni.hideLoading()
  }
}

const closeProfileDialog = () => {
  showProfileDialog.value = false
}

const handleUpdateProfile = async () => {
  try {
    const res = await put<{ code: number }>('/user/current', {
      nickname: profileNickname.value,
      phone: profilePhone.value
    })
    if (res.code === 200) {
      uni.showToast({ title: '更新成功', icon: 'success' })
      showProfileDialog.value = false
      userStore.getUserInfo()
    }
  } catch (e) {}
}

const handleUpdatePassword = async () => {
  if (!passwordForm.oldPassword) {
    uni.showToast({ title: '请输入当前密码', icon: 'none' })
    return
  }
  if (!passwordForm.newPassword) {
    uni.showToast({ title: '请输入新密码', icon: 'none' })
    return
  }
  if (passwordForm.newPassword.length < 6) {
    uni.showToast({ title: '密码至少6个字符', icon: 'none' })
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    uni.showToast({ title: '两次密码不一致', icon: 'none' })
    return
  }

  try {
    const res = await put<{ code: number }>('/user/password', {
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    if (res.code === 200) {
      uni.showToast({ title: '密码修改成功', icon: 'success' })
      showPasswordDialog.value = false
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      setTimeout(() => {
        userStore.logout()
      }, 1500)
    }
  } catch (e) {}
}

const handleLogout = () => {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出登录吗？',
    confirmColor: '#E8A598',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
      }
    }
  })
}

onMounted(() => {
  userStore.getUserInfo()
  checkPaymentMonitorStatus()
})

onShow(() => {
  userStore.getUserInfo()
  checkPaymentMonitorStatus()
})
</script>

<style lang="scss" scoped>
// 固定颜色（不随主题变化）
$income-color: #7CB88F;
$expense-color: #E8A598;

.setting-page {
  min-height: 100vh;
  background: var(--gradient-bg);
  padding: 24rpx;
  padding-bottom: 140rpx;
  position: relative;

  &::before {
    content: '';
    position: absolute;
    top: 0; left: 0; right: 0; bottom: 0;
    background-image:
      linear-gradient(var(--grid-color) 1px, transparent 1px),
      linear-gradient(90deg, var(--grid-color) 1px, transparent 1px);
    background-size: 60rpx 60rpx;
    pointer-events: none;
    z-index: 0;
  }
}

// 用户卡片
.user-card {
  background: var(--gradient-primary);
  border-radius: 24rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  position: relative;
  overflow: hidden;
  z-index: 1;

  &::after {
    content: '';
    position: absolute;
    right: -50rpx;
    top: -50rpx;
    width: 200rpx;
    height: 200rpx;
    background: radial-gradient(circle, rgba(255, 255, 255, 0.1) 0%, transparent 70%);
    border-radius: 50%;
  }

  .user-header {
    display: flex;
    align-items: center;
    margin-bottom: 28rpx;

    .user-avatar {
      width: 100rpx;
      height: 100rpx;
      border-radius: 50%;
      background: rgba(255, 255, 255, 0.2);
      border: 2rpx solid rgba(255, 255, 255, 0.3);
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 44rpx;
      color: #fff;
      margin-right: 24rpx;
      box-shadow: 0 0 20rpx rgba(255, 255, 255, 0.2);
    }

    .user-info {
      flex: 1;

      .username {
        display: block;
        font-size: 34rpx;
        font-weight: 600;
        color: #fff;
        margin-bottom: 6rpx;
      }

      .user-id {
        font-size: 24rpx;
        color: rgba(255, 255, 255, 0.75);
      }
    }

    .edit-icon {
      font-size: 32rpx;
      padding: 12rpx;
      color: rgba(255, 255, 255, 0.8);
    }
  }

  .user-stats {
    display: flex;
    justify-content: space-around;
    padding-top: 20rpx;
    border-top: 1rpx solid rgba(255, 255, 255, 0.2);

    .stat-item {
      display: flex;
      align-items: center;
      gap: 8rpx;

      .stat-icon {
        font-size: 28rpx;
        color: rgba(255, 255, 255, 0.9);
      }

      .stat-label {
        font-size: 24rpx;
        color: rgba(255, 255, 255, 0.9);
      }
    }
  }
}

// 菜单区域
.menu-section {
  margin-bottom: 24rpx;
  position: relative;
  z-index: 1;

  .section-title {
    display: flex;
    align-items: center;
    font-size: 28rpx;
    font-weight: 600;
    color: var(--text-primary);
    margin-bottom: 16rpx;
    padding-left: 8rpx;

    .icon {
      margin-right: 8rpx;
    }
  }
}

.menu-card {
  background: var(--bg-card);
  backdrop-filter: blur(20rpx);
  border-radius: 20rpx;
  overflow: hidden;
  border: 1rpx solid var(--border-color);

  .menu-item {
    display: flex;
    align-items: center;
    padding: 28rpx 24rpx;
    border-bottom: 1rpx solid var(--border-color-light);
    transition: all 0.3s;

    &:last-child {
      border-bottom: none;
    }

    &:active {
      background: var(--bg-card-hover);
    }

    .menu-icon {
      width: 56rpx;
      height: 56rpx;
      border-radius: 14rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 24rpx;
      font-weight: 600;
      margin-right: 20rpx;

      &.income {
        background: var(--income-bg);
        color: $income-color;
        box-shadow: 0 0 10rpx rgba(124, 184, 143, 0.3);
      }

      &.expense {
        background: var(--expense-bg);
        color: $expense-color;
        box-shadow: 0 0 10rpx rgba(232, 165, 152, 0.3);
      }

      &.bankcard {
        background: rgba(74, 158, 255, 0.2);
        color: var(--accent-blue);
        box-shadow: 0 0 10rpx rgba(74, 158, 255, 0.3);
      }

      &.profile {
        background: rgba(168, 85, 247, 0.2);
        color: var(--accent-purple);
        box-shadow: 0 0 10rpx rgba(168, 85, 247, 0.3);
      }

      &.security {
        background: rgba(34, 211, 238, 0.2);
        color: var(--accent-cyan);
        box-shadow: 0 0 10rpx rgba(34, 211, 238, 0.3);
      }

      &.monitor {
        background: rgba(74, 158, 255, 0.2);
        color: var(--accent-blue);
        box-shadow: 0 0 10rpx rgba(74, 158, 255, 0.3);
      }

      &.theme {
        background: rgba(34, 211, 238, 0.2);
        color: var(--accent-cyan);
        box-shadow: 0 0 10rpx rgba(34, 211, 238, 0.3);
      }
    }

    .menu-text {
      flex: 1;
      font-size: 28rpx;
      color: var(--text-primary);
    }

    .menu-content {
      flex: 1;
      display: flex;
      flex-direction: column;

      .menu-row {
        display: flex;
        align-items: center;

        .menu-text {
          flex: none;
          margin-right: 12rpx;
        }
      }

      .menu-subtitle {
        font-size: 22rpx;
        color: var(--text-tertiary);
        margin-top: 4rpx;
      }
    }

    &.has-subtitle {
      align-items: flex-start;

      .menu-icon {
        margin-top: 4rpx;
      }

      .menu-arrow {
        margin-top: 8rpx;
      }
    }

    .theme-status {
      font-size: 24rpx;
      color: var(--text-tertiary);
      margin-right: 12rpx;
    }

    .monitor-status {
      font-size: 24rpx;
      color: #E8A598;
      margin-right: 12rpx;

      &.enabled {
        color: #7CB88F;
      }
    }

    .menu-arrow {
      font-size: 32rpx;
      color: var(--text-tertiary);
    }
  }
}

// 关于卡片
.about-card {
  background: var(--bg-card);
  backdrop-filter: blur(20rpx);
  border-radius: 24rpx;
  padding: 36rpx;
  margin-bottom: 24rpx;
  text-align: center;
  border: 1rpx solid var(--border-color);
  position: relative;
  overflow: hidden;
  z-index: 1;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 40rpx;
    right: 40rpx;
    height: 2rpx;
    background: var(--gradient-primary);
  }

  .about-icon {
    font-size: 64rpx;
    margin-bottom: 16rpx;
    color: var(--text-tertiary);
  }

  .about-info {
    position: relative;
    z-index: 1;

    .about-title {
      display: block;
      font-size: 32rpx;
      font-weight: 600;
      color: var(--text-primary);
      margin-bottom: 8rpx;
    }

    .about-version {
      display: block;
      font-size: 24rpx;
      color: var(--accent-cyan);
      margin-bottom: 12rpx;
    }

    .about-desc {
      display: block;
      font-size: 26rpx;
      color: var(--text-tertiary);
    }
  }
}

// 退出按钮
.logout-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  width: 100%;
  padding: 28rpx 0;
  background: var(--expense-bg);
  border: 1rpx solid rgba(232, 165, 152, 0.3);
  border-radius: 20rpx;
  color: $expense-color;
  font-size: 30rpx;
  font-weight: 500;
  position: relative;
  z-index: 1;
  transition: all 0.3s;

  &:active {
    background: rgba(232, 165, 152, 0.3);
    box-shadow: 0 0 20rpx rgba(232, 165, 152, 0.3);
  }
}

// 底部提示
.bottom-tip {
  text-align: center;
  padding: 32rpx 0;
  font-size: 24rpx;
  color: var(--text-tertiary);
  position: relative;
  z-index: 1;
}

// 弹窗样式
.dialog-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: var(--mask-bg);
  backdrop-filter: blur(10rpx);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.dialog {
  width: 85%;
  background: var(--bg-secondary);
  border-radius: 32rpx;
  overflow: visible !important;
  border: 1rpx solid var(--border-color);
  box-shadow: var(--shadow-card);
  pointer-events: auto;

  .dialog-header {
    padding: 32rpx;
    text-align: center;
    font-size: 32rpx;
    font-weight: 600;
    color: var(--text-primary);
    border-bottom: 1rpx solid var(--border-color);
  }

  .dialog-body {
    padding: 28rpx;
    pointer-events: auto;
    overflow: visible !important;

    .form-item {
      margin-bottom: 20rpx;

      .label {
        display: block;
        font-size: 26rpx;
        color: var(--text-secondary);
        margin-bottom: 10rpx;
        font-weight: 500;
      }

      .input {
        width: 100%;
        background: var(--input-bg);
        border-radius: 14rpx;
        padding: 20rpx;
        font-size: 28rpx;
        color: var(--text-primary);
        box-sizing: border-box;
        border: 1rpx solid var(--border-color);
        transition: all 0.3s;
        pointer-events: auto !important;

        &:focus {
          border-color: var(--input-focus-border);
          background: var(--input-focus-bg);
        }

        &.disabled {
          color: var(--text-tertiary);
          background: var(--bg-card);
          pointer-events: none;
        }
      }
    }
  }

  .dialog-footer {
    display: flex;
    border-top: 1rpx solid var(--border-color);

    button {
      flex: 1;
      border: none;
      border-radius: 0;
      font-size: 30rpx;
      padding: 26rpx 0;
      margin: 0;

      &.btn-cancel {
        background: var(--bg-card);
        color: var(--text-secondary);
      }

      &.btn-confirm {
        background: var(--gradient-primary);
        color: #fff;
      }
    }
  }
}
</style>
