<script setup lang="ts">
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import { isSupported, onPaymentDetected, type PaymentInfo } from '@/utils/paymentMonitor'

onLaunch(() => {
  console.log('App Launch')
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
/* ========== 温馨文艺风格全局样式 ========== */

// 主色调
$primary: #D4A574;           // 暖棕色
$primary-light: #E8C9A8;     // 浅暖棕
$primary-dark: #C8956C;      // 深暖棕
$secondary: #9DB5A0;         // 柔和绿
$accent: #E8A598;            // 暖珊瑚
$cream: #FFF8F0;             // 奶油白
$beige: #F5EDE3;             // 米色
$warm-bg: #FFFCF8;           // 温暖背景

// 文字颜色
$text-primary: #5C4842;      // 深棕文字
$text-secondary: #8B7355;    // 中棕文字
$text-light: #B5A08A;        // 浅棕文字
$text-white: #FFFDF9;        // 暖白文字

// 收支颜色
$income-color: #7CB88F;      // 温暖绿
$income-bg: #E8F5EC;
$expense-color: #E8A598;     // 暖珊瑚
$expense-bg: #FFF0ED;

// 全局页面样式
page {
  background: linear-gradient(180deg, $warm-bg 0%, $beige 100%);
  font-size: 28rpx;
  color: $text-primary;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  min-height: 100vh;
}

/* 卡片样式 */
.card {
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
  border-radius: 24rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 8rpx 32rpx rgba(212, 165, 116, 0.12);
  border: 1rpx solid rgba(212, 165, 116, 0.1);
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 4rpx;
    background: linear-gradient(90deg, $primary 0%, $secondary 50%, $accent 100%);
    opacity: 0.6;
  }
}

.card-title {
  font-size: 32rpx;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 24rpx;
  padding-bottom: 20rpx;
  border-bottom: 2rpx dashed rgba(212, 165, 116, 0.3);
  display: flex;
  align-items: center;

  &::before {
    content: '✦';
    margin-right: 12rpx;
    color: $primary;
    font-size: 24rpx;
  }
}

/* 统计卡片 */
.stat-card {
  border-radius: 20rpx;
  padding: 28rpx;
  color: $text-white;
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
    background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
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
  border-bottom: 1rpx dashed rgba(212, 165, 116, 0.2);

  &:last-child {
    border-bottom: none;
  }
}

/* 按钮样式 */
.btn-primary {
  background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
  color: $text-white;
  border: none;
  border-radius: 16rpx;
  font-size: 30rpx;
  padding: 24rpx 48rpx;
  box-shadow: 0 8rpx 24rpx rgba(212, 165, 116, 0.3);
  transition: all 0.3s;

  &:active {
    transform: scale(0.98);
    box-shadow: 0 4rpx 12rpx rgba(212, 165, 116, 0.2);
  }
}

.btn-secondary {
  background: linear-gradient(135deg, $secondary 0%, #8AA98D 100%);
  color: $text-white;
  border: none;
  border-radius: 16rpx;
  font-size: 30rpx;
  padding: 24rpx 48rpx;
  box-shadow: 0 8rpx 24rpx rgba(157, 181, 160, 0.3);
}

.btn-outline {
  background: transparent;
  color: $primary;
  border: 2rpx solid $primary;
  border-radius: 16rpx;
  font-size: 30rpx;
  padding: 22rpx 46rpx;
}

.btn-danger {
  background: linear-gradient(135deg, $accent 0%, #D88F82 100%);
  color: $text-white;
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
  color: $text-light;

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
  color: $text-light;
}

/* 表单样式 */
.form-item {
  margin-bottom: 28rpx;

  .label {
    display: block;
    font-size: 26rpx;
    color: $text-secondary;
    margin-bottom: 12rpx;
    font-weight: 500;
  }

  .input {
    width: 100%;
    background: $beige;
    border: 2rpx solid transparent;
    border-radius: 16rpx;
    padding: 24rpx;
    font-size: 28rpx;
    color: $text-primary;
    box-sizing: border-box;
    transition: all 0.3s;

    &:focus {
      border-color: $primary;
      background: #fff;
    }
  }

  .textarea {
    width: 100%;
    background: $beige;
    border: 2rpx solid transparent;
    border-radius: 16rpx;
    padding: 24rpx;
    font-size: 28rpx;
    color: $text-primary;
    box-sizing: border-box;
    min-height: 140rpx;
  }

  .picker-input {
    background: $beige;
    border-radius: 16rpx;
    padding: 24rpx;
    font-size: 28rpx;
    color: $text-primary;
  }
}

/* 弹窗样式 */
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
  backdrop-filter: blur(4rpx);
}

.dialog {
  width: 85%;
  max-height: 85vh;
  background: linear-gradient(180deg, #FFFFFF 0%, $cream 100%);
  border-radius: 32rpx;
  overflow: hidden;
  box-shadow: 0 20rpx 60rpx rgba(92, 72, 66, 0.25);

  .dialog-header {
    padding: 36rpx;
    text-align: center;
    font-size: 34rpx;
    font-weight: 600;
    color: $text-primary;
    background: linear-gradient(180deg, #FFFFFF 0%, $cream 100%);
    border-bottom: 2rpx dashed rgba(212, 165, 116, 0.3);
  }

  .dialog-body {
    padding: 32rpx;
    max-height: 60vh;
    overflow-y: auto;
  }

  .dialog-footer {
    display: flex;
    border-top: 2rpx dashed rgba(212, 165, 116, 0.3);

    button {
      flex: 1;
      border: none;
      border-radius: 0;
      font-size: 30rpx;
      padding: 28rpx 0;
      margin: 0;

      &.btn-cancel {
        background: $cream;
        color: $text-secondary;
      }

      &.btn-confirm {
        background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
        color: $text-white;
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
    background: rgba(212, 165, 116, 0.15);
    color: $primary-dark;
  }

  &.personal {
    background: rgba(157, 181, 160, 0.15);
    color: #6B9B72;
  }
}

/* 装饰性元素 */
.decoration-leaf {
  position: absolute;
  font-size: 40rpx;
  opacity: 0.3;
}

/* 渐变文字 */
.gradient-text {
  background: linear-gradient(135deg, $primary 0%, $accent 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
</style>
