<template>
  <view class="register-page">
    <!-- 科技风格背景 -->
    <view class="tech-bg">
      <view class="grid-lines"></view>
      <view class="glow-circle circle-1"></view>
      <view class="glow-circle circle-2"></view>
      <view class="glow-circle circle-3"></view>
      <view class="float-dot dot-1"></view>
      <view class="float-dot dot-2"></view>
      <view class="float-dot dot-3"></view>
      <view class="float-dot dot-4"></view>
      <view class="float-dot dot-5"></view>
    </view>

    <!-- 头部区域 -->
    <view class="header">
      <text class="title">简记</text>
    </view>

    <!-- 注册表单 -->
    <view class="form-card">
      <view class="form-header">
        <text class="form-title">创建账号</text>
      </view>

      <view class="form-body">
        <view class="input-group">
          <uni-icons class="input-icon" type="person" size="20" color="rgba(255, 255, 255, 0.5)"></uni-icons>
          <input
            class="input"
            type="text"
            v-model="form.username"
            placeholder="用户名（至少4个字符）"
            placeholder-class="placeholder"
          />
        </view>

        <view class="input-group">
          <uni-icons class="input-icon" type="locked" size="20" color="rgba(255, 255, 255, 0.5)"></uni-icons>
          <input
            class="input"
            type="password"
            v-model="form.password"
            placeholder="密码（至少6个字符）"
            placeholder-class="placeholder"
          />
        </view>

        <view class="input-group">
          <uni-icons class="input-icon" type="locked-filled" size="20" color="rgba(255, 255, 255, 0.5)"></uni-icons>
          <input
            class="input"
            type="password"
            v-model="form.confirmPassword"
            placeholder="确认密码"
            placeholder-class="placeholder"
          />
        </view>

        <view class="input-group optional">
          <uni-icons class="input-icon" type="phone" size="20" color="rgba(255, 255, 255, 0.5)"></uni-icons>
          <input
            class="input"
            type="number"
            v-model="form.phone"
            placeholder="手机号（选填）"
            placeholder-class="placeholder"
          />
        </view>

        <view class="input-group optional">
          <uni-icons class="input-icon" type="contact" size="20" color="rgba(255, 255, 255, 0.5)"></uni-icons>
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

    <!-- 底部语录（点击切换） -->
    <view class="bottom-deco" @click="switchQuote">
      <text class="quote">"{{ currentQuote }}"</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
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

// 语录列表
const quotes = [
  '生活需要仪式感，记账亦然',
  '每一笔记录，都是对生活的尊重',
  '理财从记账开始，幸福从细节积累',
  '数字背后，是生活的轨迹',
  '简单记录，清晰生活',
  '今日的记录，明日的从容',
  '让每一分钱都有它的故事',
  '记账不是约束，而是自由的开始'
]

const quoteIndex = ref(Math.floor(Math.random() * quotes.length))
const currentQuote = computed(() => quotes[quoteIndex.value])

const switchQuote = () => {
  let newIndex = Math.floor(Math.random() * quotes.length)
  while (newIndex === quoteIndex.value && quotes.length > 1) {
    newIndex = Math.floor(Math.random() * quotes.length)
  }
  quoteIndex.value = newIndex
}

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
      confirmPassword: form.confirmPassword,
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
// 变量定义
$primary: #D4A574;
$primary-dark: #C8956C;
$secondary: #9DB5A0;
$cream: #FFF8F0;
$beige: #F5EDE3;
$text-primary: #5C4842;
$text-secondary: #8B7355;
$text-light: #B5A08A;

// 科技感配色
$tech-dark: #0a0a1a;
$tech-blue: #4a9eff;
$tech-purple: #a855f7;
$tech-cyan: #22d3ee;

.register-page {
  min-height: 100vh;
  background: linear-gradient(135deg, $tech-dark 0%, #1a1a2e 50%, #16213e 100%);
  padding: 0 48rpx;
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;
}

// 科技风格背景
.tech-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;

  // 网格线
  .grid-lines {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background-image:
      linear-gradient(rgba(74, 158, 255, 0.03) 1px, transparent 1px),
      linear-gradient(90deg, rgba(74, 158, 255, 0.03) 1px, transparent 1px);
    background-size: 60rpx 60rpx;
  }

  // 发光圆圈
  .glow-circle {
    position: absolute;
    border-radius: 50%;
    filter: blur(60rpx);
    opacity: 0.4;

    &.circle-1 {
      width: 400rpx;
      height: 400rpx;
      background: radial-gradient(circle, $tech-blue 0%, transparent 70%);
      top: -100rpx;
      right: -100rpx;
    }

    &.circle-2 {
      width: 300rpx;
      height: 300rpx;
      background: radial-gradient(circle, $tech-purple 0%, transparent 70%);
      bottom: 200rpx;
      left: -100rpx;
    }

    &.circle-3 {
      width: 200rpx;
      height: 200rpx;
      background: radial-gradient(circle, $tech-cyan 0%, transparent 70%);
      top: 40%;
      right: 20rpx;
      opacity: 0.3;
    }
  }

  // 浮动小点
  .float-dot {
    position: absolute;
    width: 8rpx;
    height: 8rpx;
    background: $tech-blue;
    border-radius: 50%;
    opacity: 0.6;
    box-shadow: 0 0 10rpx $tech-blue;

    &.dot-1 { top: 15%; left: 20%; }
    &.dot-2 { top: 25%; right: 15%; background: $tech-purple; box-shadow: 0 0 10rpx $tech-purple; }
    &.dot-3 { top: 50%; left: 10%; background: $tech-cyan; box-shadow: 0 0 10rpx $tech-cyan; }
    &.dot-4 { bottom: 30%; right: 25%; }
    &.dot-5 { bottom: 15%; left: 30%; background: $tech-purple; box-shadow: 0 0 10rpx $tech-purple; }
  }
}

// 头部区域
.header {
  padding-top: 100rpx;
  text-align: center;
  position: relative;
  z-index: 1;

  .title {
    display: block;
    font-size: 72rpx;
    font-weight: 700;
    background: linear-gradient(135deg, #fff 0%, $tech-cyan 50%, $tech-blue 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    letter-spacing: 16rpx;
    text-shadow: 0 0 40rpx rgba(74, 158, 255, 0.3);
  }
}

// 注册表单卡片
.form-card {
  margin-top: 60rpx;
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(20rpx);
  border-radius: 32rpx;
  padding: 48rpx 40rpx;
  border: 1rpx solid rgba(255, 255, 255, 0.1);
  position: relative;
  z-index: 1;
  box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.3);

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 40rpx;
    right: 40rpx;
    height: 2rpx;
    background: linear-gradient(90deg, transparent, $tech-cyan, $tech-blue, $tech-purple, transparent);
  }

  .form-header {
    text-align: center;
    margin-bottom: 32rpx;

    .form-title {
      display: block;
      font-size: 36rpx;
      font-weight: 600;
      color: #fff;
      margin-bottom: 8rpx;
    }
  }

  .form-body {
    .input-group {
      display: flex;
      align-items: center;
      background: rgba(255, 255, 255, 0.08);
      border-radius: 20rpx;
      padding: 8rpx 24rpx;
      margin-bottom: 20rpx;
      border: 1rpx solid rgba(255, 255, 255, 0.1);
      transition: all 0.3s;

      &.optional {
        background: rgba(255, 255, 255, 0.05);
        border: 1rpx solid rgba(255, 255, 255, 0.06);
      }

      &:focus-within {
        border-color: $tech-blue;
        background: rgba(74, 158, 255, 0.1);
        box-shadow: 0 0 20rpx rgba(74, 158, 255, 0.2);
      }

      .input-icon {
        margin-right: 16rpx;
        display: flex;
        align-items: center;
        justify-content: center;
      }

      .input {
        flex: 1;
        height: 72rpx;
        font-size: 26rpx;
        color: #fff;
        background: transparent;
      }

      .placeholder {
        color: rgba(255, 255, 255, 0.3);
      }
    }

    .register-btn {
      width: 100%;
      height: 96rpx;
      background: linear-gradient(135deg, $tech-purple 0%, $tech-blue 100%);
      border: none;
      border-radius: 20rpx;
      color: #fff;
      font-size: 32rpx;
      font-weight: 600;
      letter-spacing: 4rpx;
      margin-top: 16rpx;
      box-shadow: 0 12rpx 32rpx rgba(168, 85, 247, 0.3);
      display: flex;
      align-items: center;
      justify-content: center;
      position: relative;
      overflow: hidden;

      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: -100%;
        width: 100%;
        height: 100%;
        background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
      }

      &:active {
        transform: scale(0.98);
        box-shadow: 0 8rpx 20rpx rgba(168, 85, 247, 0.25);
      }
    }
  }

  .form-footer {
    text-align: center;
    margin-top: 36rpx;
    padding-top: 28rpx;
    border-top: 1rpx solid rgba(255, 255, 255, 0.1);

    .footer-text {
      font-size: 26rpx;
      color: rgba(255, 255, 255, 0.4);
    }

    .link {
      font-size: 26rpx;
      color: $tech-cyan;
      font-weight: 500;
      margin-left: 8rpx;
    }
  }
}

// 底部语录
.bottom-deco {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;
  padding-bottom: 60rpx;
  position: relative;
  z-index: 1;

  .quote {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.5);
    font-style: italic;
    letter-spacing: 1rpx;
    transition: all 0.3s;
  }

  &:active .quote {
    color: $tech-cyan;
  }
}
</style>
