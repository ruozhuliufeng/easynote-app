<template>
  <view class="login-page">
    <!-- 装饰元素 -->
    <view class="decoration">
      <text class="deco-item deco-1">叶</text>
      <text class="deco-item deco-2">茶</text>
      <text class="deco-item deco-3">书</text>
      <text class="deco-item deco-4">草</text>
    </view>

    <!-- 头部区域 -->
    <view class="header">
      <view class="logo">记</view>
      <text class="title">简记</text>
      <text class="subtitle">记录生活的点滴温暖</text>
    </view>

    <!-- 登录表单 -->
    <view class="form-card">
      <view class="form-header">
        <text class="form-title">欢迎回来</text>
        <text class="form-desc">登录您的账号，继续记录美好</text>
      </view>

      <view class="form-body">
        <view class="input-group">
          <view class="input-icon">用</view>
          <input
            class="input"
            type="text"
            v-model="form.username"
            placeholder="请输入用户名"
            placeholder-class="placeholder"
          />
        </view>

        <view class="input-group">
          <view class="input-icon">密</view>
          <input
            class="input"
            type="password"
            v-model="form.password"
            placeholder="请输入密码"
            placeholder-class="placeholder"
          />
        </view>

        <button class="login-btn" :loading="loading" @click="handleLogin">
          <text v-if="!loading">登录</text>
        </button>
      </view>

      <view class="form-footer">
        <text class="footer-text">还没有账号？</text>
        <text class="link" @click="goRegister">立即注册</text>
      </view>
    </view>

    <!-- 底部装饰 -->
    <view class="bottom-deco">
      <text class="quote">"生活需要仪式感，记账亦然"</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const handleLogin = async () => {
  if (!form.username) {
    uni.showToast({ title: '请输入用户名', icon: 'none' })
    return
  }
  if (!form.password) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return
  }

  loading.value = true
  try {
    const success = await userStore.login(form.username, form.password)
    if (success) {
      uni.showToast({ title: '欢迎回来~', icon: 'success' })
      uni.switchTab({ url: '/pages/home/index' })
    }
  } finally {
    loading.value = false
  }
}

const goRegister = () => {
  uni.navigateTo({ url: '/pages/auth/register' })
}
</script>

<style lang="scss" scoped>
// 变量定义
$primary: #D4A574;
$primary-dark: #C8956C;
$secondary: #9DB5A0;
$cream: #FFF8F0;
$beige: #F5EDE3;
$text-primary: #5C4842;
$text-secondary: #8B7355;
$text-light: #B5A08A;

.login-page {
  min-height: 100vh;
  background: linear-gradient(160deg, #FFF8F0 0%, #F5EDE3 50%, #EDE4D8 100%);
  padding: 0 48rpx;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}

// 装饰元素
.decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 0;

  .deco-item {
    position: absolute;
    opacity: 0.15;
  }

  .deco-1 {
    top: 80rpx;
    left: 40rpx;
    font-size: 60rpx;
    transform: rotate(-15deg);
  }

  .deco-2 {
    top: 120rpx;
    right: 60rpx;
    font-size: 50rpx;
    transform: rotate(10deg);
  }

  .deco-3 {
    bottom: 200rpx;
    left: 60rpx;
    font-size: 50rpx;
    transform: rotate(-10deg);
  }

  .deco-4 {
    bottom: 160rpx;
    right: 40rpx;
    font-size: 60rpx;
    transform: rotate(15deg);
  }
}

// 头部区域
.header {
  padding-top: 120rpx;
  text-align: center;
  position: relative;
  z-index: 1;

  .logo {
    font-size: 80rpx;
    margin-bottom: 16rpx;
  }

  .title {
    display: block;
    font-size: 56rpx;
    font-weight: 700;
    color: $text-primary;
    letter-spacing: 8rpx;
    margin-bottom: 12rpx;
  }

  .subtitle {
    display: block;
    font-size: 26rpx;
    color: $text-light;
    letter-spacing: 2rpx;
  }
}

// 登录表单卡片
.form-card {
  margin-top: 60rpx;
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
  border-radius: 32rpx;
  padding: 48rpx 40rpx;
  box-shadow: 0 16rpx 48rpx rgba(212, 165, 116, 0.15);
  border: 1rpx solid rgba(212, 165, 116, 0.1);
  position: relative;
  z-index: 1;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 40rpx;
    right: 40rpx;
    height: 4rpx;
    background: linear-gradient(90deg, $secondary, $primary, #E8A598);
    border-radius: 4rpx;
  }

  .form-header {
    text-align: center;
    margin-bottom: 40rpx;

    .form-title {
      display: block;
      font-size: 36rpx;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 8rpx;
    }

    .form-desc {
      display: block;
      font-size: 24rpx;
      color: $text-light;
    }
  }

  .form-body {
    .input-group {
      display: flex;
      align-items: center;
      background: $beige;
      border-radius: 20rpx;
      padding: 8rpx 24rpx;
      margin-bottom: 24rpx;
      border: 2rpx solid transparent;
      transition: all 0.3s;

      &:focus-within {
        border-color: $primary;
        background: #fff;
      }

      .input-icon {
        font-size: 32rpx;
        margin-right: 16rpx;
        opacity: 0.7;
      }

      .input {
        flex: 1;
        height: 80rpx;
        font-size: 28rpx;
        color: $text-primary;
        background: transparent;
      }

      .placeholder {
        color: $text-light;
      }
    }

    .login-btn {
      width: 100%;
      height: 96rpx;
      background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
      border: none;
      border-radius: 20rpx;
      color: #FFFDF9;
      font-size: 32rpx;
      font-weight: 600;
      letter-spacing: 4rpx;
      margin-top: 16rpx;
      box-shadow: 0 12rpx 32rpx rgba(212, 165, 116, 0.35);
      display: flex;
      align-items: center;
      justify-content: center;

      &:active {
        transform: scale(0.98);
        box-shadow: 0 8rpx 20rpx rgba(212, 165, 116, 0.25);
      }
    }
  }

  .form-footer {
    text-align: center;
    margin-top: 36rpx;
    padding-top: 28rpx;
    border-top: 1rpx dashed rgba(212, 165, 116, 0.3);

    .footer-text {
      font-size: 26rpx;
      color: $text-light;
    }

    .link {
      font-size: 26rpx;
      color: $primary;
      font-weight: 500;
      margin-left: 8rpx;
    }
  }
}

// 底部装饰
.bottom-deco {
  flex: 1;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding-bottom: 60rpx;
  position: relative;
  z-index: 1;

  .quote {
    font-size: 24rpx;
    color: $text-light;
    font-style: italic;
    letter-spacing: 1rpx;
  }
}
</style>
