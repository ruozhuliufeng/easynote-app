<template>
  <view class="payment-monitor-page">
    <!-- 页面标题 -->
    <view class="page-header">
      <text class="page-title">付款监听设置</text>
      <text class="page-subtitle">自动识别付款金额，快速记账</text>
    </view>

    <!-- 功能说明 -->
    <view class="info-card">
      <view class="info-icon">
        <uni-icons type="info" size="24" color="#4a9eff" />
      </view>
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
      <view class="unsupported-icon">
        <uni-icons type="phone" size="32" color="var(--text-tertiary)" />
      </view>
      <text class="unsupported-text">此功能仅支持 Android 设备</text>
      <text class="unsupported-hint">请在 Android 手机上使用此功能</text>
    </view>

    <!-- 权限设置 -->
    <view v-if="supported" class="permission-section">
      <view class="section-title">
        <view class="icon">
          <uni-icons type="locked" size="18" color="var(--accent-cyan)" />
        </view>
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

    <!-- 开启指南 -->
    <view v-if="supported && !allPermissionsGranted" class="guide-section">
      <view class="section-title">
        <view class="icon">
          <uni-icons type="help" size="18" color="var(--accent-purple)" />
        </view>
        <text>开启指南</text>
      </view>

      <view class="guide-card" v-if="!accessibilityEnabled">
        <view class="guide-header">
          <text class="guide-title">如何开启无障碍服务</text>
        </view>
        <view class="guide-steps">
          <view class="guide-step">
            <text class="step-num">1</text>
            <text class="step-text">点击上方「去开启」按钮，或手动进入手机设置</text>
          </view>
          <view class="guide-step">
            <text class="step-num">2</text>
            <text class="step-text">找到「无障碍」或「辅助功能」选项</text>
          </view>
          <view class="guide-step">
            <text class="step-num">3</text>
            <text class="step-text">在已安装的服务中找到「简记」</text>
          </view>
          <view class="guide-step">
            <text class="step-num">4</text>
            <text class="step-text">开启服务开关并确认授权</text>
          </view>
        </view>
        <view class="guide-hint">
          <text>不同品牌手机路径可能略有差异：</text>
          <text class="hint-detail">· 华为/荣耀：设置 → 辅助功能 → 无障碍 → 简记</text>
          <text class="hint-detail">· 小米/红米：设置 → 更多设置 → 无障碍 → 简记</text>
          <text class="hint-detail">· OPPO/vivo：设置 → 其他设置 → 无障碍 → 简记</text>
        </view>
      </view>

      <view class="guide-card" v-if="!overlayEnabled">
        <view class="guide-header">
          <text class="guide-title">如何开启悬浮窗权限</text>
        </view>
        <view class="guide-steps">
          <view class="guide-step">
            <text class="step-num">1</text>
            <text class="step-text">点击上方「去开启」按钮，或手动进入手机设置</text>
          </view>
          <view class="guide-step">
            <text class="step-num">2</text>
            <text class="step-text">找到「应用管理」或「应用设置」</text>
          </view>
          <view class="guide-step">
            <text class="step-num">3</text>
            <text class="step-text">选择「简记」应用 → 权限管理</text>
          </view>
          <view class="guide-step">
            <text class="step-num">4</text>
            <text class="step-text">开启「悬浮窗」或「显示在其他应用上层」权限</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 监听状态 -->
    <view v-if="supported && allPermissionsGranted" class="status-section">
      <view class="status-card enabled">
        <view class="status-icon">
          <uni-icons type="checkmarkempty" size="24" color="#7CB88F" />
        </view>
        <text class="status-text">付款监听已启用</text>
        <text class="status-hint">当您完成付款后，会自动弹出记账窗口</text>
      </view>
    </view>

    <view v-else-if="supported && !allPermissionsGranted" class="status-section">
      <view class="status-card disabled">
        <view class="status-icon">
          <uni-icons type="closeempty" size="24" color="#E8A598" />
        </view>
        <text class="status-text">付款监听未完全启用</text>
        <text class="status-hint">请开启上方所有权限以启用此功能</text>
      </view>
    </view>

    <!-- 支持的应用 -->
    <view v-if="supported" class="apps-section">
      <view class="section-title">
        <view class="icon">
          <uni-icons type="shop" size="18" color="var(--accent-purple)" />
        </view>
        <text>支持的支付应用</text>
      </view>
      <view class="apps-grid">
        <view class="app-item">
          <view class="app-icon alipay">
            <uni-icons type="weixin" size="24" color="#00A7E0" />
          </view>
          <text class="app-name">支付宝</text>
        </view>
        <view class="app-item">
          <view class="app-icon wechat">
            <uni-icons type="weixin" size="24" color="#07C160" />
          </view>
          <text class="app-name">微信支付</text>
        </view>
        <view class="app-item">
          <view class="app-icon unionpay">
            <uni-icons type="wallet" size="24" color="#E8503C" />
          </view>
          <text class="app-name">云闪付</text>
        </view>
      </view>
    </view>

    <!-- 隐私说明 -->
    <view v-if="supported" class="privacy-notice">
      <view class="notice-icon">
        <uni-icons type="locked-filled" size="18" color="#7CB88F" />
      </view>
      <text class="notice-text">
        简记仅读取支付成功页面的金额信息，不会收集任何敏感数据。
        所有数据仅存储在您的设备上。
      </text>
    </view>

    <!-- 使用说明 -->
    <view v-if="supported" class="tips-section">
      <view class="section-title">
        <view class="icon">
          <uni-icons type="flag" size="18" color="var(--accent-blue)" />
        </view>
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
// 固定颜色（收支色不随主题变化）
$income-color: #7CB88F;
$expense-color: #E8A598;

.payment-monitor-page {
  min-height: 100vh;
  background: var(--gradient-bg);
  padding: 24rpx;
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

.page-header {
  margin-bottom: 24rpx;
  position: relative;
  z-index: 1;

  .page-title {
    display: block;
    font-size: 36rpx;
    font-weight: 700;
    color: var(--text-primary);
    margin-bottom: 8rpx;
  }

  .page-subtitle {
    font-size: 26rpx;
    color: var(--text-tertiary);
  }
}

// 功能说明卡片
.info-card {
  display: flex;
  background: var(--bg-card);
  backdrop-filter: blur(20rpx);
  border-radius: 20rpx;
  padding: 28rpx;
  margin-bottom: 24rpx;
  border: 1rpx solid var(--border-color);
  position: relative;
  z-index: 1;

  .info-icon {
    width: 48rpx;
    height: 48rpx;
    background: rgba(74, 158, 255, 0.2);
    border-radius: 12rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 20rpx;
    box-shadow: 0 0 10rpx rgba(74, 158, 255, 0.3);
  }

  .info-content {
    flex: 1;

    .info-title {
      display: block;
      font-size: 28rpx;
      font-weight: 600;
      color: var(--text-primary);
      margin-bottom: 8rpx;
    }

    .info-desc {
      font-size: 24rpx;
      color: var(--text-secondary);
      line-height: 1.6;
    }
  }
}

// 不支持提示
.unsupported-card {
  background: var(--bg-card);
  backdrop-filter: blur(20rpx);
  border-radius: 20rpx;
  padding: 60rpx 40rpx;
  text-align: center;
  border: 1rpx solid var(--border-color);
  position: relative;
  z-index: 1;

  .unsupported-icon {
    display: flex;
    width: 64rpx;
    height: 64rpx;
    background: var(--bg-card);
    border-radius: 16rpx;
    align-items: center;
    justify-content: center;
    margin: 0 auto 20rpx;
  }

  .unsupported-text {
    display: block;
    font-size: 30rpx;
    font-weight: 500;
    color: var(--text-primary);
    margin-bottom: 10rpx;
  }

  .unsupported-hint {
    display: block;
    font-size: 26rpx;
    color: var(--text-tertiary);
  }
}

// 权限设置区域
.permission-section {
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
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
}

.permission-card {
  background: var(--bg-card);
  backdrop-filter: blur(20rpx);
  border-radius: 20rpx;
  overflow: hidden;
  border: 1rpx solid var(--border-color);

  .permission-item {
    display: flex;
    align-items: center;
    padding: 24rpx;
    border-bottom: 1rpx solid var(--border-color-light);

    &:last-child {
      border-bottom: none;
    }

    .permission-info {
      flex: 1;

      .permission-name {
        display: block;
        font-size: 28rpx;
        font-weight: 500;
        color: var(--text-primary);
        margin-bottom: 4rpx;
      }

      .permission-desc {
        font-size: 22rpx;
        color: var(--text-tertiary);
      }
    }

    .permission-status {
      padding: 8rpx 16rpx;
      border-radius: 20rpx;
      font-size: 22rpx;
      margin-right: 16rpx;
      background: var(--expense-bg);
      color: $expense-color;

      &.enabled {
        background: var(--income-bg);
        color: $income-color;
      }
    }

    .permission-action {
      padding: 12rpx 24rpx;
      background: var(--gradient-primary);
      border-radius: 20rpx;
      font-size: 24rpx;
      color: #fff;
      box-shadow: var(--shadow-glow);
    }
  }
}

// 开启指南区域
.guide-section {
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
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
}

.guide-card {
  background: var(--bg-card);
  backdrop-filter: blur(20rpx);
  border-radius: 20rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
  border: 1rpx solid var(--border-color);

  &:last-child {
    margin-bottom: 0;
  }

  .guide-header {
    margin-bottom: 16rpx;
    padding-bottom: 12rpx;
    border-bottom: 1rpx solid var(--border-color-light);

    .guide-title {
      font-size: 28rpx;
      font-weight: 600;
      color: var(--text-primary);
    }
  }

  .guide-steps {
    margin-bottom: 16rpx;

    .guide-step {
      display: flex;
      align-items: flex-start;
      padding: 12rpx 0;

      .step-num {
        width: 36rpx;
        height: 36rpx;
        min-width: 36rpx;
        background: rgba(74, 158, 255, 0.2);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 22rpx;
        font-weight: 600;
        color: var(--accent-blue);
        margin-right: 14rpx;
      }

      .step-text {
        flex: 1;
        font-size: 26rpx;
        color: var(--text-secondary);
        line-height: 1.5;
      }
    }
  }

  .guide-hint {
    background: rgba(168, 85, 247, 0.1);
    border-radius: 12rpx;
    padding: 16rpx;
    font-size: 22rpx;
    color: var(--text-tertiary);
    line-height: 1.8;

    text {
      display: block;
    }

    .hint-detail {
      color: var(--text-secondary);
      padding-left: 8rpx;
    }
  }
}

// 状态区域
.status-section {
  margin-bottom: 24rpx;
  position: relative;
  z-index: 1;

  .status-card {
    background: var(--bg-card);
    backdrop-filter: blur(20rpx);
    border-radius: 20rpx;
    padding: 32rpx;
    text-align: center;
    border: 2rpx solid rgba(124, 184, 143, 0.3);

    &.disabled {
      border-color: rgba(232, 165, 152, 0.3);
    }

    .status-icon {
      display: flex;
      width: 48rpx;
      height: 48rpx;
      border-radius: 50%;
      margin: 0 auto 12rpx;
      align-items: center;
      justify-content: center;
      background: var(--income-bg);
      box-shadow: 0 0 15rpx rgba(124, 184, 143, 0.4);
    }

    &.disabled .status-icon {
      background: var(--expense-bg);
      box-shadow: 0 0 15rpx rgba(232, 165, 152, 0.4);
    }

    .status-text {
      display: block;
      font-size: 30rpx;
      font-weight: 600;
      color: var(--text-primary);
      margin-bottom: 8rpx;
    }

    .status-hint {
      font-size: 24rpx;
      color: var(--text-tertiary);
    }
  }
}

// 支持的应用
.apps-section {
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
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }

  .apps-grid {
    display: flex;
    gap: 20rpx;

    .app-item {
      flex: 1;
      background: var(--bg-card);
      backdrop-filter: blur(20rpx);
      border-radius: 16rpx;
      padding: 24rpx;
      text-align: center;
      border: 1rpx solid var(--border-color);

      .app-icon {
        display: flex;
        width: 48rpx;
        height: 48rpx;
        border-radius: 12rpx;
        margin: 0 auto 8rpx;
        align-items: center;
        justify-content: center;

        &.alipay {
          background: rgba(0, 167, 224, 0.2);
          box-shadow: 0 0 10rpx rgba(0, 167, 224, 0.3);
        }

        &.wechat {
          background: rgba(7, 193, 96, 0.2);
          box-shadow: 0 0 10rpx rgba(7, 193, 96, 0.3);
        }

        &.unionpay {
          background: rgba(232, 80, 60, 0.2);
          box-shadow: 0 0 10rpx rgba(232, 80, 60, 0.3);
        }
      }

      .app-name {
        font-size: 24rpx;
        color: var(--text-secondary);
      }
    }
  }
}

// 隐私说明
.privacy-notice {
  display: flex;
  background: var(--income-bg);
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 24rpx;
  border: 1rpx solid rgba(124, 184, 143, 0.2);
  position: relative;
  z-index: 1;

  .notice-icon {
    width: 32rpx;
    height: 32rpx;
    background: rgba(124, 184, 143, 0.3);
    border-radius: 8rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 16rpx;
  }

  .notice-text {
    flex: 1;
    font-size: 24rpx;
    color: var(--text-secondary);
    line-height: 1.6;
  }
}

// 使用说明
.tips-section {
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
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }

  .tips-card {
    background: var(--bg-card);
    backdrop-filter: blur(20rpx);
    border-radius: 20rpx;
    padding: 24rpx;
    border: 1rpx solid var(--border-color);

    .tip-item {
      display: flex;
      align-items: center;
      padding: 16rpx 0;
      border-bottom: 1rpx solid var(--border-color-light);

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
        background: var(--gradient-primary);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 24rpx;
        color: #fff;
        margin-right: 16rpx;
        box-shadow: var(--shadow-glow);
      }

      .tip-text {
        flex: 1;
        font-size: 26rpx;
        color: var(--text-secondary);
      }
    }
  }
}
</style>
