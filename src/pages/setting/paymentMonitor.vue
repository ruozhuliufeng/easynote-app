<template>
  <view class="payment-monitor-page">
    <!-- 页面标题 -->
    <view class="page-header">
      <text class="page-title">付款监听设置</text>
      <text class="page-subtitle">自动识别付款金额，快速记账</text>
    </view>

    <!-- 功能说明 -->
    <view class="info-card">
      <view class="info-icon">提</view>
      <view class="info-content">
        <text class="info-title">功能介绍</text>
        <text class="info-desc">
          开启后，当您使用支付宝、微信支付或云闪付完成付款时，
          简记会自动弹出记账窗口，帮您快速记录支出。
        </text>
      </view>
    </view>

    <!-- 不支持提示 -->
    <view v-if="!supported" class="unsupported-card">
      <text class="unsupported-icon">机</text>
      <text class="unsupported-text">此功能仅支持 Android 设备</text>
      <text class="unsupported-hint">请在 Android 手机上使用此功能</text>
    </view>

    <!-- 权限设置 -->
    <view v-if="supported" class="permission-section">
      <view class="section-title">
        <text class="icon">权</text>
        <text>权限设置</text>
      </view>

      <view class="permission-card">
        <!-- 无障碍服务 -->
        <view class="permission-item">
          <view class="permission-info">
            <text class="permission-name">无障碍服务</text>
            <text class="permission-desc">用于读取支付页面内容</text>
          </view>
          <view class="permission-status" :class="{ enabled: accessibilityEnabled }">
            <text>{{ accessibilityEnabled ? '已开启' : '未开启' }}</text>
          </view>
          <view class="permission-action" @click="handleAccessibility">
            <text>{{ accessibilityEnabled ? '查看' : '去开启' }}</text>
          </view>
        </view>

        <!-- 悬浮窗权限 -->
        <view class="permission-item">
          <view class="permission-info">
            <text class="permission-name">悬浮窗权限</text>
            <text class="permission-desc">用于显示快速记账窗口</text>
          </view>
          <view class="permission-status" :class="{ enabled: overlayEnabled }">
            <text>{{ overlayEnabled ? '已开启' : '未开启' }}</text>
          </view>
          <view class="permission-action" @click="handleOverlay">
            <text>{{ overlayEnabled ? '查看' : '去开启' }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 监听状态 -->
    <view v-if="supported && allPermissionsGranted" class="status-section">
      <view class="status-card enabled">
        <text class="status-icon">开</text>
        <text class="status-text">付款监听已启用</text>
        <text class="status-hint">当您完成付款后，会自动弹出记账窗口</text>
      </view>
    </view>

    <view v-else-if="supported && !allPermissionsGranted" class="status-section">
      <view class="status-card disabled">
        <text class="status-icon">关</text>
        <text class="status-text">付款监听未完全启用</text>
        <text class="status-hint">请开启上方所有权限以启用此功能</text>
      </view>
    </view>

    <!-- 支持的应用 -->
    <view v-if="supported" class="apps-section">
      <view class="section-title">
        <text class="icon">应</text>
        <text>支持的支付应用</text>
      </view>
      <view class="apps-grid">
        <view class="app-item">
          <text class="app-icon alipay">支</text>
          <text class="app-name">支付宝</text>
        </view>
        <view class="app-item">
          <text class="app-icon wechat">微</text>
          <text class="app-name">微信支付</text>
        </view>
        <view class="app-item">
          <text class="app-icon unionpay">云</text>
          <text class="app-name">云闪付</text>
        </view>
      </view>
    </view>

    <!-- 隐私说明 -->
    <view v-if="supported" class="privacy-notice">
      <text class="notice-icon">锁</text>
      <text class="notice-text">
        简记仅读取支付成功页面的金额信息，不会收集任何敏感数据。
        所有数据仅存储在您的设备上。
      </text>
    </view>

    <!-- 使用说明 -->
    <view v-if="supported" class="tips-section">
      <view class="section-title">
        <text class="icon">用</text>
        <text>使用说明</text>
      </view>
      <view class="tips-card">
        <view class="tip-item">
          <text class="tip-num">1</text>
          <text class="tip-text">开启无障碍服务和悬浮窗权限</text>
        </view>
        <view class="tip-item">
          <text class="tip-num">2</text>
          <text class="tip-text">使用支付宝/微信/云闪付进行付款</text>
        </view>
        <view class="tip-item">
          <text class="tip-num">3</text>
          <text class="tip-text">付款成功后自动弹出记账窗口</text>
        </view>
        <view class="tip-item">
          <text class="tip-num">4</text>
          <text class="tip-text">选择分类并保存，完成快速记账</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import {
  isSupported,
  isAccessibilityEnabled,
  openAccessibilitySettings,
  canDrawOverlays,
  openOverlaySettings
} from '@/utils/paymentMonitor'

const supported = ref(false)
const accessibilityEnabled = ref(false)
const overlayEnabled = ref(false)

const allPermissionsGranted = computed(() =>
  accessibilityEnabled.value && overlayEnabled.value
)

const checkPermissions = () => {
  supported.value = isSupported()
  if (!supported.value) return

  accessibilityEnabled.value = isAccessibilityEnabled()
  overlayEnabled.value = canDrawOverlays()
}

const handleAccessibility = () => {
  openAccessibilitySettings()
}

const handleOverlay = () => {
  openOverlaySettings()
}

onMounted(checkPermissions)
onShow(checkPermissions)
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

.payment-monitor-page {
  padding: 24rpx;
  min-height: 100vh;
  background: $cream;
}

.page-header {
  margin-bottom: 24rpx;

  .page-title {
    display: block;
    font-size: 36rpx;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 8rpx;
  }

  .page-subtitle {
    font-size: 26rpx;
    color: $text-light;
  }
}

// 功能说明卡片
.info-card {
  display: flex;
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
  border-radius: 20rpx;
  padding: 28rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 6rpx 24rpx rgba(212, 165, 116, 0.1);
  border: 1rpx solid rgba(212, 165, 116, 0.08);

  .info-icon {
    width: 48rpx;
    height: 48rpx;
    background: rgba(212, 165, 116, 0.15);
    border-radius: 12rpx;
    font-size: 24rpx;
    font-weight: 600;
    color: $primary;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 20rpx;
  }

  .info-content {
    flex: 1;

    .info-title {
      display: block;
      font-size: 28rpx;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 8rpx;
    }

    .info-desc {
      font-size: 24rpx;
      color: $text-secondary;
      line-height: 1.6;
    }
  }
}

// 不支持提示
.unsupported-card {
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
  border-radius: 20rpx;
  padding: 60rpx 40rpx;
  text-align: center;
  box-shadow: 0 8rpx 32rpx rgba(212, 165, 116, 0.12);

  .unsupported-icon {
    display: block;
    width: 64rpx;
    height: 64rpx;
    background: rgba(181, 160, 138, 0.15);
    border-radius: 16rpx;
    font-size: 28rpx;
    font-weight: 600;
    color: $text-secondary;
    margin: 0 auto 20rpx;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .unsupported-text {
    display: block;
    font-size: 30rpx;
    font-weight: 500;
    color: $text-primary;
    margin-bottom: 10rpx;
  }

  .unsupported-hint {
    display: block;
    font-size: 26rpx;
    color: $text-light;
  }
}

// 权限设置区域
.permission-section {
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

.permission-card {
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
  border-radius: 20rpx;
  overflow: hidden;
  box-shadow: 0 6rpx 24rpx rgba(212, 165, 116, 0.1);
  border: 1rpx solid rgba(212, 165, 116, 0.08);

  .permission-item {
    display: flex;
    align-items: center;
    padding: 24rpx;
    border-bottom: 1rpx solid rgba(212, 165, 116, 0.1);

    &:last-child {
      border-bottom: none;
    }

    .permission-info {
      flex: 1;

      .permission-name {
        display: block;
        font-size: 28rpx;
        font-weight: 500;
        color: $text-primary;
        margin-bottom: 4rpx;
      }

      .permission-desc {
        font-size: 22rpx;
        color: $text-light;
      }
    }

    .permission-status {
      padding: 8rpx 16rpx;
      border-radius: 20rpx;
      font-size: 22rpx;
      margin-right: 16rpx;
      background: rgba(232, 165, 152, 0.15);
      color: $expense-color;

      &.enabled {
        background: rgba(124, 184, 143, 0.15);
        color: $income-color;
      }
    }

    .permission-action {
      padding: 12rpx 24rpx;
      background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
      border-radius: 20rpx;
      font-size: 24rpx;
      color: #FFFDF9;
    }
  }
}

// 状态区域
.status-section {
  margin-bottom: 24rpx;

  .status-card {
    background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
    border-radius: 20rpx;
    padding: 32rpx;
    text-align: center;
    box-shadow: 0 6rpx 24rpx rgba(212, 165, 116, 0.1);
    border: 2rpx solid rgba(124, 184, 143, 0.3);

    &.disabled {
      border-color: rgba(232, 165, 152, 0.3);
    }

    .status-icon {
      display: block;
      width: 48rpx;
      height: 48rpx;
      border-radius: 50%;
      font-size: 24rpx;
      font-weight: 600;
      margin: 0 auto 12rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      background: rgba(124, 184, 143, 0.2);
      color: $income-color;
    }

    &.disabled .status-icon {
      background: rgba(232, 165, 152, 0.2);
      color: $expense-color;
    }

    .status-text {
      display: block;
      font-size: 30rpx;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 8rpx;
    }

    .status-hint {
      font-size: 24rpx;
      color: $text-light;
    }
  }
}

// 支持的应用
.apps-section {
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

  .apps-grid {
    display: flex;
    gap: 20rpx;

    .app-item {
      flex: 1;
      background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
      border-radius: 16rpx;
      padding: 24rpx;
      text-align: center;
      box-shadow: 0 4rpx 16rpx rgba(212, 165, 116, 0.08);
      border: 1rpx solid rgba(212, 165, 116, 0.08);

      .app-icon {
        display: block;
        width: 48rpx;
        height: 48rpx;
        border-radius: 12rpx;
        font-size: 24rpx;
        font-weight: 600;
        margin: 0 auto 8rpx;
        display: flex;
        align-items: center;
        justify-content: center;

        &.alipay {
          background: rgba(0, 167, 224, 0.15);
          color: #00A7E0;
        }

        &.wechat {
          background: rgba(7, 193, 96, 0.15);
          color: #07C160;
        }

        &.unionpay {
          background: rgba(232, 80, 60, 0.15);
          color: #E8503C;
        }
      }

      .app-name {
        font-size: 24rpx;
        color: $text-secondary;
      }
    }
  }
}

// 隐私说明
.privacy-notice {
  display: flex;
  background: rgba(157, 181, 160, 0.1);
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 24rpx;
  border: 1rpx solid rgba(157, 181, 160, 0.2);

  .notice-icon {
    width: 32rpx;
    height: 32rpx;
    background: rgba(157, 181, 160, 0.3);
    border-radius: 8rpx;
    font-size: 18rpx;
    font-weight: 600;
    color: #6B9B72;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 16rpx;
  }

  .notice-text {
    flex: 1;
    font-size: 24rpx;
    color: $text-secondary;
    line-height: 1.6;
  }
}

// 使用说明
.tips-section {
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

  .tips-card {
    background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
    border-radius: 20rpx;
    padding: 24rpx;
    box-shadow: 0 6rpx 24rpx rgba(212, 165, 116, 0.1);
    border: 1rpx solid rgba(212, 165, 116, 0.08);

    .tip-item {
      display: flex;
      align-items: center;
      padding: 16rpx 0;
      border-bottom: 1rpx dashed rgba(212, 165, 116, 0.15);

      &:last-child {
        border-bottom: none;
        padding-bottom: 0;
      }

      &:first-child {
        padding-top: 0;
      }

      .tip-num {
        width: 40rpx;
        height: 40rpx;
        background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 24rpx;
        color: #fff;
        margin-right: 16rpx;
      }

      .tip-text {
        flex: 1;
        font-size: 26rpx;
        color: $text-secondary;
      }
    }
  }
}
</style>
