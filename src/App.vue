<script setup lang="ts">
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import { useThemeStore } from '@/store/theme'
import { isSupported, onPaymentDetected, type PaymentInfo } from '@/utils/paymentMonitor'

onLaunch(() => {
  console.log('App Launch')

  // 初始化主题
  const themeStore = useThemeStore()
  themeStore.initFromStorage()

  // 检查登录状态
  const userStore = useUserStore()
  const token = uni.getStorageSync('token')
  if (token) {
    userStore.setToken(token)
    userStore.getUserInfo()
  }

  // 注册付款监听回调 (仅Android)
  if (isSupported()) {
    console.log('Payment monitoring supported, registering callback')
    onPaymentDetected((info: PaymentInfo) => {
      console.log('Payment detected:', info)
      // 导航到快速记账页面
      uni.navigateTo({
        url: `/pages/expense/quickAdd?amount=${info.amount}&source=${encodeURIComponent(info.source)}`
      })
    })
  }
})

onShow(() => {
  console.log('App Show')
})

onHide(() => {
  console.log('App Hide')
})
</script>

<style lang="scss">
/* ========== 主题 CSS 变量定义 ========== */

// 深色主题（科技感）
:root,
.theme-dark {
  // 背景色
  --bg-primary: #0a0a1a;
  --bg-secondary: #1a1a2e;
  --bg-tertiary: #16213e;
  --bg-card: rgba(255, 255, 255, 0.05);
  --bg-card-hover: rgba(255, 255, 255, 0.08);

  // 文字色
  --text-primary: #ffffff;
  --text-secondary: rgba(255, 255, 255, 0.7);
  --text-tertiary: rgba(255, 255, 255, 0.5);
  --text-placeholder: rgba(255, 255, 255, 0.4);

  // 边框色
  --border-color: rgba(255, 255, 255, 0.1);
  --border-color-light: rgba(255, 255, 255, 0.05);

  // 主题强调色
  --accent-blue: #4a9eff;
  --accent-purple: #a855f7;
  --accent-cyan: #22d3ee;

  // 收支色
  --income-color: #7CB88F;
  --income-bg: rgba(124, 184, 143, 0.2);
  --expense-color: #E8A598;
  --expense-bg: rgba(232, 165, 152, 0.2);

  // 渐变
  --gradient-primary: linear-gradient(135deg, #4a9eff 0%, #a855f7 100%);
  --gradient-bg: linear-gradient(135deg, #0a0a1a 0%, #1a1a2e 50%, #16213e 100%);

  // 网格线颜色
  --grid-color: rgba(74, 158, 255, 0.03);

  // 阴影
  --shadow-glow: 0 0 20rpx rgba(74, 158, 255, 0.3);
  --shadow-card: 0 10rpx 40rpx rgba(0, 0, 0, 0.3);

  // 遮罩
  --mask-bg: rgba(10, 10, 26, 0.8);

  // 输入框
  --input-bg: rgba(255, 255, 255, 0.08);
  --input-focus-bg: rgba(74, 158, 255, 0.1);
  --input-focus-border: #4a9eff;
}

// 浅色主题（温馨文艺）
.theme-light {
  // 背景色
  --bg-primary: #FFFCF8;
  --bg-secondary: #F5EDE3;
  --bg-tertiary: #FFF8F0;
  --bg-card: rgba(255, 255, 255, 0.9);
  --bg-card-hover: rgba(255, 255, 255, 1);

  // 文字色
  --text-primary: #5C4842;
  --text-secondary: #8B7355;
  --text-tertiary: #B5A08A;
  --text-placeholder: #C5B5A5;

  // 边框色
  --border-color: rgba(212, 165, 116, 0.2);
  --border-color-light: rgba(212, 165, 116, 0.1);

  // 主题强调色
  --accent-blue: #D4A574;
  --accent-purple: #9DB5A0;
  --accent-cyan: #E8A598;

  // 收支色
  --income-color: #7CB88F;
  --income-bg: #E8F5EC;
  --expense-color: #E8A598;
  --expense-bg: #FFF0ED;

  // 渐变
  --gradient-primary: linear-gradient(135deg, #D4A574 0%, #C8956C 100%);
  --gradient-bg: linear-gradient(180deg, #FFFCF8 0%, #F5EDE3 100%);

  // 网格线颜色
  --grid-color: rgba(212, 165, 116, 0.08);

  // 阴影
  --shadow-glow: 0 8rpx 24rpx rgba(212, 165, 116, 0.2);
  --shadow-card: 0 8rpx 32rpx rgba(212, 165, 116, 0.12);

  // 遮罩
  --mask-bg: rgba(92, 72, 66, 0.5);

  // 输入框
  --input-bg: #F5EDE3;
  --input-focus-bg: #ffffff;
  --input-focus-border: #D4A574;
}

/* ========== 全局基础样式 ========== */

// 隐藏默认tabBar
uni-tabbar,
.uni-tabbar {
  display: none !important;
  height: 0 !important;
  visibility: hidden !important;
}

// 收支颜色变量（固定）
$income-color: #7CB88F;
$expense-color: #E8A598;

// 全局页面样式
page {
  background: var(--gradient-bg);
  font-size: 28rpx;
  color: var(--text-primary);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  min-height: 100vh;
}

/* 卡片样式 */
.card {
  background: var(--bg-card);
  backdrop-filter: blur(20rpx);
  border-radius: 24rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  box-shadow: var(--shadow-card);
  border: 1rpx solid var(--border-color);
  position: relative;
  overflow: hidden;
}

.card-title {
  font-size: 32rpx;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 24rpx;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid var(--border-color);
  display: flex;
  align-items: center;
}

/* 统计卡片 */
.stat-card {
  border-radius: 20rpx;
  padding: 28rpx;
  color: #fff;
  margin-bottom: 20rpx;
  position: relative;
  overflow: hidden;

  &::after {
    content: '';
    position: absolute;
    right: -20rpx;
    bottom: -20rpx;
    width: 120rpx;
    height: 120rpx;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 50%;
  }

  &.income {
    background: linear-gradient(135deg, #7CB88F 0%, #5EA87A 100%);
  }

  &.expense {
    background: linear-gradient(135deg, #E8A598 0%, #D88F82 100%);
  }

  &.balance {
    background: var(--gradient-primary);
  }

  .stat-title {
    font-size: 24rpx;
    opacity: 0.9;
    margin-bottom: 8rpx;
  }

  .stat-value {
    font-size: 44rpx;
    font-weight: 600;
    letter-spacing: 2rpx;
  }
}

/* 列表样式 */
.list-item {
  display: flex;
  align-items: center;
  padding: 28rpx 0;
  border-bottom: 1rpx solid var(--border-color-light);

  &:last-child {
    border-bottom: none;
  }
}

/* 按钮样式 */
.btn-primary {
  background: var(--gradient-primary);
  color: #fff;
  border: none;
  border-radius: 16rpx;
  font-size: 30rpx;
  padding: 24rpx 48rpx;
  box-shadow: var(--shadow-glow);
  transition: all 0.3s;

  &:active {
    transform: scale(0.98);
  }
}

.btn-secondary {
  background: var(--bg-card);
  color: var(--accent-cyan);
  border: 1rpx solid var(--border-color);
  border-radius: 16rpx;
  font-size: 30rpx;
  padding: 24rpx 48rpx;
}

.btn-outline {
  background: transparent;
  color: var(--accent-blue);
  border: 2rpx solid var(--accent-blue);
  border-radius: 16rpx;
  font-size: 30rpx;
  padding: 22rpx 46rpx;
}

.btn-danger {
  background: linear-gradient(135deg, $expense-color 0%, #D88F82 100%);
  color: #fff;
  border: none;
  border-radius: 16rpx;
  font-size: 28rpx;
  padding: 20rpx 40rpx;
}

/* 金额样式 */
.money {
  font-weight: 600;
  letter-spacing: 1rpx;

  &.income {
    color: $income-color;
  }

  &.expense {
    color: $expense-color;
  }
}

/* 空状态 */
.empty {
  text-align: center;
  padding: 80rpx 40rpx;
  color: var(--text-tertiary);

  .empty-icon {
    font-size: 80rpx;
    margin-bottom: 20rpx;
  }

  .empty-text {
    font-size: 28rpx;
    line-height: 1.6;
  }
}

/* 加载状态 */
.loading {
  text-align: center;
  padding: 60rpx;
  color: var(--text-tertiary);
}

/* 表单样式 */
.form-item {
  margin-bottom: 28rpx;

  .label {
    display: block;
    font-size: 26rpx;
    color: var(--text-secondary);
    margin-bottom: 12rpx;
    font-weight: 500;
  }

  .input {
    width: 100%;
    background: var(--input-bg);
    border: 1rpx solid var(--border-color);
    border-radius: 16rpx;
    padding: 24rpx;
    font-size: 28rpx;
    color: var(--text-primary);
    box-sizing: border-box;
    transition: all 0.3s;

    &:focus {
      border-color: var(--input-focus-border);
      background: var(--input-focus-bg);
    }
  }

  .textarea {
    width: 100%;
    background: var(--input-bg);
    border: 1rpx solid var(--border-color);
    border-radius: 16rpx;
    padding: 24rpx;
    font-size: 28rpx;
    color: var(--text-primary);
    box-sizing: border-box;
    min-height: 140rpx;
  }
}

/* 弹窗样式 */
.dialog-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: var(--mask-bg);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
  backdrop-filter: blur(10rpx);
}

.dialog {
  width: 85%;
  max-height: 85vh;
  background: var(--bg-card);
  backdrop-filter: blur(20rpx);
  border-radius: 32rpx;
  overflow: hidden;
  box-shadow: var(--shadow-card);
  border: 1rpx solid var(--border-color);

  .dialog-header {
    padding: 36rpx;
    text-align: center;
    font-size: 34rpx;
    font-weight: 600;
    color: var(--text-primary);
    border-bottom: 1rpx solid var(--border-color);
  }

  .dialog-body {
    padding: 32rpx;
    max-height: 60vh;
    overflow-y: auto;
  }

  .dialog-footer {
    display: flex;
    border-top: 1rpx solid var(--border-color);

    button {
      flex: 1;
      border: none;
      border-radius: 0;
      font-size: 30rpx;
      padding: 28rpx 0;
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

/* 标签样式 */
.tag {
  font-size: 22rpx;
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
  display: inline-block;

  &.family {
    background: rgba(168, 85, 247, 0.2);
    color: #a855f7;
  }

  &.personal {
    background: rgba(74, 158, 255, 0.2);
    color: #4a9eff;
  }
}
</style>
