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
        <view class="edit-icon" @click="openProfileDialog">编</view>
      </view>
      <view class="user-stats">
        <view class="stat-item" @click="uni.switchTab({ url: '/pages/ledger/index' })">
          <text class="stat-icon">本</text>
          <text class="stat-label">账本</text>
        </view>
        <view class="stat-item" @click="goToPage('/pages/income/index')">
          <text class="stat-icon">+</text>
          <text class="stat-label">收入</text>
        </view>
        <view class="stat-item" @click="goToPage('/pages/expense/index')">
          <text class="stat-icon">-</text>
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
          <view class="menu-icon income">+</view>
          <text class="menu-text">收入记录</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goToPage('/pages/expense/index')">
          <view class="menu-icon expense">-</view>
          <text class="menu-text">支出记录</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goToPage('/pages/bankcard/index')">
          <view class="menu-icon bankcard">卡</view>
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
        <view class="menu-item" @click="showProfileDialog = true">
          <view class="menu-icon profile">人</view>
          <text class="menu-text">个人信息</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="showPasswordDialog = true">
          <view class="menu-icon security">锁</view>
          <text class="menu-text">修改密码</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goToPage('/pages/setting/paymentMonitor')">
          <view class="menu-icon monitor">听</view>
          <text class="menu-text">付款监听</text>
          <text class="menu-arrow">›</text>
        </view>
      </view>
    </view>

    <!-- 关于应用 -->
    <view class="about-card">
      <view class="about-icon">记</view>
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
    <view v-if="showProfileDialog" class="dialog-mask" @click="showProfileDialog = false">
      <view class="dialog" @click.stop>
        <view class="dialog-header">
          <text>个人信息</text>
        </view>
        <view class="dialog-body">
          <view class="form-item">
            <text class="label">用户名</text>
            <input class="input disabled" :value="userStore.userInfo?.username" disabled />
          </view>
          <view class="form-item">
            <text class="label">昵称</text>
            <input class="input" v-model="profileForm.nickname" placeholder="设置一个昵称~" />
          </view>
          <view class="form-item">
            <text class="label">手机号</text>
            <input class="input" type="number" v-model="profileForm.phone" placeholder="绑定手机号" />
          </view>
        </view>
        <view class="dialog-footer">
          <button class="btn-cancel" @click="showProfileDialog = false">取消</button>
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
            <input class="input" type="password" v-model="passwordForm.oldPassword" placeholder="请输入当前密码" />
          </view>
          <view class="form-item">
            <text class="label">新密码</text>
            <input class="input" type="password" v-model="passwordForm.newPassword" placeholder="请输入新密码（至少6位）" />
          </view>
          <view class="form-item">
            <text class="label">确认新密码</text>
            <input class="input" type="password" v-model="passwordForm.confirmPassword" placeholder="请再次输入新密码" />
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
import { ref, reactive, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import { put } from '@/utils/request'
import CustomTabBar from '@/components/CustomTabBar.vue'

const userStore = useUserStore()
const showProfileDialog = ref(false)
const showPasswordDialog = ref(false)

const profileForm = reactive({
  nickname: '',
  phone: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const goToPage = (url: string) => {
  uni.navigateTo({ url })
}

const openProfileDialog = () => {
  profileForm.nickname = userStore.userInfo?.nickname || ''
  profileForm.phone = userStore.userInfo?.phone || ''
  showProfileDialog.value = true
}

const handleUpdateProfile = async () => {
  try {
    const res = await put<{ code: number }>('/user/info', profileForm)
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
})

onShow(() => {
  userStore.getUserInfo()
})
</script>

<style lang="scss" scoped>
$primary: #D4A574;
$primary-dark: #C8956C;
$secondary: #9DB5A0;
$cream: #FFF8F0;
$beige: #F5EDE3;
$text-primary: #5C4842;
$text-secondary: #8B7355;
$text-light: #B5A08A;
$income-color: #7CB88F;
$expense-color: #E8A598;

.setting-page {
  padding: 24rpx;
  padding-bottom: 140rpx;
}

// 用户卡片
.user-card {
  background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
  border-radius: 24rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  position: relative;
  overflow: hidden;

  &::after {
    content: '';
    position: absolute;
    right: 30rpx;
    top: 30rpx;
    width: 40rpx;
    height: 40rpx;
    background: rgba(255, 255, 255, 0.15);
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
      background: rgba(255, 255, 255, 0.25);
      border: 4rpx solid rgba(255, 255, 255, 0.4);
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 44rpx;
      color: #fff;
      margin-right: 24rpx;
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

  .section-title {
    display: flex;
    align-items: center;
    font-size: 28rpx;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 16rpx;
    padding-left: 8rpx;

    .icon {
      margin-right: 8rpx;
    }
  }
}

.menu-card {
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
  border-radius: 20rpx;
  overflow: hidden;
  box-shadow: 0 6rpx 24rpx rgba(212, 165, 116, 0.1);
  border: 1rpx solid rgba(212, 165, 116, 0.08);

  .menu-item {
    display: flex;
    align-items: center;
    padding: 28rpx 24rpx;
    border-bottom: 1rpx solid rgba(212, 165, 116, 0.1);

    &:last-child {
      border-bottom: none;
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
        background: rgba(124, 184, 143, 0.15);
        color: #7CB88F;
      }

      &.expense {
        background: rgba(232, 165, 152, 0.15);
        color: #E8A598;
      }

      &.bankcard {
        background: rgba(212, 165, 116, 0.15);
        color: #D4A574;
      }

      &.profile {
        background: rgba(157, 181, 160, 0.15);
        color: #9DB5A0;
      }

      &.security {
        background: rgba(181, 160, 138, 0.15);
        color: #B5A08A;
      }

      &.monitor {
        background: rgba(212, 165, 116, 0.15);
        color: #D4A574;
      }
    }

    .menu-text {
      flex: 1;
      font-size: 28rpx;
      color: $text-primary;
    }

    .menu-arrow {
      font-size: 32rpx;
      color: $text-light;
    }
  }
}

// 关于卡片
.about-card {
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
  border-radius: 24rpx;
  padding: 36rpx;
  margin-bottom: 24rpx;
  text-align: center;
  box-shadow: 0 8rpx 32rpx rgba(212, 165, 116, 0.12);
  border: 1rpx solid rgba(212, 165, 116, 0.1);
  position: relative;
  overflow: hidden;

  .about-icon {
    font-size: 64rpx;
    margin-bottom: 16rpx;
  }

  .about-info {
    position: relative;
    z-index: 1;

    .about-title {
      display: block;
      font-size: 32rpx;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 8rpx;
    }

    .about-version {
      display: block;
      font-size: 24rpx;
      color: $primary;
      margin-bottom: 12rpx;
    }

    .about-desc {
      display: block;
      font-size: 26rpx;
      color: $text-light;
    }
  }

  .about-decoration {
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    width: 150rpx;
    pointer-events: none;

    .deco-1, .deco-2 {
      position: absolute;
      opacity: 0.15;
    }

    .deco-1 {
      top: 20rpx;
      right: 20rpx;
      font-size: 40rpx;
    }

    .deco-2 {
      bottom: 30rpx;
      right: 50rpx;
      font-size: 36rpx;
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
  background: linear-gradient(135deg, rgba(232, 165, 152, 0.1) 0%, rgba(232, 165, 152, 0.05) 100%);
  border: 2rpx solid rgba(232, 165, 152, 0.3);
  border-radius: 20rpx;
  color: $expense-color;
  font-size: 30rpx;
  font-weight: 500;

  .logout-icon {
    font-size: 28rpx;
  }
}

// 底部提示
.bottom-tip {
  text-align: center;
  padding: 32rpx 0;
  font-size: 24rpx;
  color: $text-light;
}

// 弹窗样式
.dialog-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(92, 72, 66, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.dialog {
  width: 85%;
  background: linear-gradient(180deg, #FFFFFF 0%, $cream 100%);
  border-radius: 32rpx;
  overflow: hidden;
  box-shadow: 0 20rpx 60rpx rgba(92, 72, 66, 0.25);

  .dialog-header {
    padding: 32rpx;
    text-align: center;
    font-size: 32rpx;
    font-weight: 600;
    color: $text-primary;
    border-bottom: 2rpx dashed rgba(212, 165, 116, 0.3);
  }

  .dialog-body {
    padding: 28rpx;

    .form-item {
      margin-bottom: 20rpx;

      .label {
        display: block;
        font-size: 26rpx;
        color: $text-secondary;
        margin-bottom: 10rpx;
        font-weight: 500;
      }

      .input {
        width: 100%;
        background: $beige;
        border-radius: 14rpx;
        padding: 20rpx;
        font-size: 28rpx;
        color: $text-primary;
        box-sizing: border-box;

        &.disabled {
          color: $text-light;
          background: rgba(245, 237, 227, 0.6);
        }
      }
    }
  }

  .dialog-footer {
    display: flex;
    border-top: 2rpx dashed rgba(212, 165, 116, 0.3);

    button {
      flex: 1;
      border: none;
      border-radius: 0;
      font-size: 30rpx;
      padding: 26rpx 0;
      margin: 0;

      &.btn-cancel {
        background: $cream;
        color: $text-secondary;
      }

      &.btn-confirm {
        background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
        color: #FFFDF9;
      }
    }
  }
}
</style>
