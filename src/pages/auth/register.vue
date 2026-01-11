<template>
  <view class="register-page">
    <!-- 装饰元素 -->
    <view class="decoration">
      <text class="deco-item deco-1">花</text>
      <text class="deco-item deco-2">叶</text>
      <text class="deco-item deco-3">星</text>
    </view>

    <!-- 头部区域 -->
    <view class="header">
      <view class="logo">记</view>
      <text class="title">简记</text>
      <text class="subtitle">开启您的记账之旅</text>
    </view>

    <!-- 注册表单 -->
    <view class="form-card">
      <view class="form-header">
        <text class="form-title">创建账号</text>
        <text class="form-desc">填写信息，开始记录生活</text>
      </view>

      <view class="form-body">
        <view class="input-group">
          <view class="input-icon">用</view>
          <input
            class="input"
            type="text"
            v-model="form.username"
            placeholder="用户名（至少4个字符）"
            placeholder-class="placeholder"
          />
        </view>

        <view class="input-group">
          <view class="input-icon">密</view>
          <input
            class="input"
            type="password"
            v-model="form.password"
            placeholder="密码（至少6个字符）"
            placeholder-class="placeholder"
          />
        </view>

        <view class="input-group">
          <view class="input-icon">确</view>
          <input
            class="input"
            type="password"
            v-model="form.confirmPassword"
            placeholder="确认密码"
            placeholder-class="placeholder"
          />
        </view>

        <view class="input-group optional">
          <view class="input-icon">机</view>
          <input
            class="input"
            type="number"
            v-model="form.phone"
            placeholder="手机号（选填）"
            placeholder-class="placeholder"
          />
        </view>

        <view class="input-group optional">
          <view class="input-icon">名</view>
          <input
            class="input"
            type="text"
            v-model="form.nickname"
            placeholder="昵称（选填）"
            placeholder-class="placeholder"
          />
        </view>

        <button class="register-btn" :loading="loading" @click="handleRegister">
          <text v-if="!loading">立即注册</text>
        </button>
      </view>

      <view class="form-footer">
        <text class="footer-text">已有账号？</text>
        <text class="link" @click="goLogin">立即登录</text>
      </view>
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
  password: '',
  confirmPassword: '',
  phone: '',
  nickname: ''
})

const handleRegister = async () => {
  if (!form.username) {
    uni.showToast({ title: '请输入用户名', icon: 'none' })
    return
  }
  if (form.username.length < 4) {
    uni.showToast({ title: '用户名至少4个字符', icon: 'none' })
    return
  }
  if (!form.password) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return
  }
  if (form.password.length < 6) {
    uni.showToast({ title: '密码至少6个字符', icon: 'none' })
    return
  }
  if (form.password !== form.confirmPassword) {
    uni.showToast({ title: '两次密码不一致', icon: 'none' })
    return
  }

  loading.value = true
  try {
    const success = await userStore.register({
      username: form.username,
      password: form.password,
      phone: form.phone || undefined,
      nickname: form.nickname || undefined
    })
    if (success) {
      uni.showToast({ title: '注册成功，欢迎~', icon: 'success' })
      uni.switchTab({ url: '/pages/home/index' })
    }
  } finally {
    loading.value = false
  }
}

const goLogin = () => {
  uni.navigateBack()
}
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

.register-page {
  min-height: 100vh;
  background: linear-gradient(160deg, #FFF8F0 0%, #F5EDE3 50%, #EDE4D8 100%);
  padding: 0 48rpx 60rpx;
  position: relative;
  overflow: hidden;
}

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
    opacity: 0.12;
  }

  .deco-1 {
    top: 60rpx;
    right: 80rpx;
    font-size: 50rpx;
    transform: rotate(15deg);
  }

  .deco-2 {
    top: 200rpx;
    left: 40rpx;
    font-size: 40rpx;
    transform: rotate(-20deg);
  }

  .deco-3 {
    bottom: 100rpx;
    right: 60rpx;
    font-size: 40rpx;
  }
}

.header {
  padding-top: 80rpx;
  text-align: center;
  position: relative;
  z-index: 1;

  .logo {
    font-size: 64rpx;
    margin-bottom: 12rpx;
  }

  .title {
    display: block;
    font-size: 48rpx;
    font-weight: 700;
    color: $text-primary;
    letter-spacing: 6rpx;
    margin-bottom: 8rpx;
  }

  .subtitle {
    display: block;
    font-size: 24rpx;
    color: $text-light;
    letter-spacing: 2rpx;
  }
}

.form-card {
  margin-top: 40rpx;
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
  border-radius: 32rpx;
  padding: 40rpx 36rpx;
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
    margin-bottom: 32rpx;

    .form-title {
      display: block;
      font-size: 34rpx;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 6rpx;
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
      border-radius: 16rpx;
      padding: 6rpx 20rpx;
      margin-bottom: 20rpx;
      border: 2rpx solid transparent;
      transition: all 0.3s;

      &.optional {
        background: rgba(245, 237, 227, 0.6);
      }

      &:focus-within {
        border-color: $primary;
        background: #fff;
      }

      .input-icon {
        font-size: 28rpx;
        margin-right: 14rpx;
        opacity: 0.7;
      }

      .input {
        flex: 1;
        height: 72rpx;
        font-size: 26rpx;
        color: $text-primary;
        background: transparent;
      }

      .placeholder {
        color: $text-light;
      }
    }

    .register-btn {
      width: 100%;
      height: 92rpx;
      background: linear-gradient(135deg, $secondary 0%, #8AA98D 100%);
      border: none;
      border-radius: 18rpx;
      color: #FFFDF9;
      font-size: 30rpx;
      font-weight: 600;
      letter-spacing: 4rpx;
      margin-top: 12rpx;
      box-shadow: 0 12rpx 32rpx rgba(157, 181, 160, 0.35);
      display: flex;
      align-items: center;
      justify-content: center;

      &:active {
        transform: scale(0.98);
      }
    }
  }

  .form-footer {
    text-align: center;
    margin-top: 32rpx;
    padding-top: 24rpx;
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
</style>
