<template>
  <view class="home-page">
    <!-- 顶部问候区 -->
    <view class="greeting-section">
      <view class="greeting-content">
        <view class="avatar">{{ (userStore.userInfo?.nickname || userStore.userInfo?.username || '用').charAt(0) }}</view>
        <view class="greeting-text">
          <text class="hello">{{ getGreeting() }}，</text>
          <text class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username || '亲爱的' }}</text>
        </view>
      </view>
      <text class="date-text">{{ formatDate() }}</text>
    </view>

    <!-- 财务概览卡片 -->
    <view class="overview-card">
      <view class="overview-header">
        <text class="overview-title">本月概览</text>
      </view>
      <view class="overview-stats">
        <view class="stat-item income">
          <text class="stat-label">收入</text>
          <text class="stat-amount">¥{{ formatMoney(totalIncome) }}</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item expense">
          <text class="stat-label">支出</text>
          <text class="stat-amount">¥{{ formatMoney(totalExpense) }}</text>
        </view>
        <view class="stat-divider"></view>
        <view class="stat-item balance">
          <text class="stat-label">结余</text>
          <text class="stat-amount">¥{{ formatMoney(totalBalance) }}</text>
        </view>
      </view>
    </view>

    <!-- 快捷操作 -->
    <view class="quick-section">
      <view class="section-title">
        <text>快捷记账</text>
      </view>
      <view class="quick-grid">
        <view class="quick-item" @click="goToPage('/pages/income/index')">
          <view class="quick-icon income">
            <text class="icon-text">+</text>
          </view>
          <text class="quick-text">记收入</text>
        </view>
        <view class="quick-item" @click="goToPage('/pages/expense/index')">
          <view class="quick-icon expense">
            <text class="icon-text">-</text>
          </view>
          <text class="quick-text">记支出</text>
        </view>
        <view class="quick-item" @click="goToPage('/pages/bankcard/index')">
          <view class="quick-icon bankcard">
            <text class="icon-text">卡</text>
          </view>
          <text class="quick-text">银行卡</text>
        </view>
        <view class="quick-item" @click="uni.switchTab({ url: '/pages/family/index' })">
          <view class="quick-icon family">
            <text class="icon-text">家</text>
          </view>
          <text class="quick-text">家庭</text>
        </view>
      </view>
    </view>

    <!-- 账本列表 -->
    <view class="ledger-section">
      <view class="section-header">
        <view class="section-title">
          <text>我的账本</text>
        </view>
        <text class="more-btn" @click="uni.switchTab({ url: '/pages/ledger/index' })">查看全部 →</text>
      </view>

      <view v-if="loading" class="loading-state">
        <text>正在加载...</text>
      </view>

      <view v-else-if="ledgers.length === 0" class="empty-state">
        <text class="empty-icon">--</text>
        <text class="empty-text">还没有账本哦</text>
        <text class="empty-hint">快去创建一个，开始记录生活~</text>
      </view>

      <view v-else class="ledger-list">
        <view v-for="ledger in ledgers.slice(0, 3)" :key="ledger.id" class="ledger-item">
          <view class="ledger-icon">{{ ledger.isFamilyLedger ? '家' : '本' }}</view>
          <view class="ledger-info">
            <view class="ledger-name-row">
              <text class="ledger-name">{{ ledger.name }}</text>
              <text class="ledger-tag" :class="ledger.isFamilyLedger ? 'family' : 'personal'">
                {{ ledger.isFamilyLedger ? '家庭' : '个人' }}
              </text>
            </view>
            <view class="ledger-stats">
              <text class="stat income">收 ¥{{ formatMoney(ledger.totalIncome) }}</text>
              <text class="stat expense">支 ¥{{ formatMoney(ledger.totalExpense) }}</text>
            </view>
          </view>
          <view class="ledger-balance">
            <text class="balance-label">结余</text>
            <text class="balance-value" :class="ledger.balance >= 0 ? 'positive' : 'negative'">
              ¥{{ formatMoney(ledger.balance) }}
            </text>
          </view>
        </view>
      </view>
    </view>

    <!-- 底部提示 -->
    <view class="bottom-tip">
      <text>坚持记账，让生活更有规划</text>
    </view>

    <!-- 自定义底部导航 -->
    <CustomTabBar :current="0" />
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '@/store/user'
import { getLedgers, type Ledger } from '@/api/ledger'
import CustomTabBar from '@/components/CustomTabBar.vue'

const userStore = useUserStore()
const ledgers = ref<Ledger[]>([])
const loading = ref(false)

const totalIncome = computed(() =>
  ledgers.value.reduce((sum, l) => sum + (l.totalIncome || 0), 0)
)
const totalExpense = computed(() =>
  ledgers.value.reduce((sum, l) => sum + (l.totalExpense || 0), 0)
)
const totalBalance = computed(() => totalIncome.value - totalExpense.value)

const formatMoney = (value: number) => {
  return (value || 0).toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

const getGreeting = () => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  if (hour < 22) return '晚上好'
  return '夜深了'
}

const formatDate = () => {
  const now = new Date()
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const month = now.getMonth() + 1
  const date = now.getDate()
  const weekday = weekdays[now.getDay()]
  return `${month}月${date}日 ${weekday}`
}

const fetchLedgers = async () => {
  loading.value = true
  try {
    const res = await getLedgers()
    if (res.code === 200) {
      ledgers.value = res.data || []
    }
  } finally {
    loading.value = false
  }
}

const goToPage = (url: string) => {
  uni.navigateTo({ url })
}

onMounted(() => {
  if (!userStore.token) {
    uni.reLaunch({ url: '/pages/auth/login' })
    return
  }
  fetchLedgers()
})

onShow(() => {
  if (userStore.token) {
    fetchLedgers()
  }
})
</script>

<style lang="scss" scoped>
$primary: #D4A574;
$primary-dark: #C8956C;
$secondary: #9DB5A0;
$accent: #E8A598;
$cream: #FFF8F0;
$beige: #F5EDE3;
$text-primary: #5C4842;
$text-secondary: #8B7355;
$text-light: #B5A08A;
$income-color: #7CB88F;
$expense-color: #E8A598;

.home-page {
  padding: 24rpx;
  padding-bottom: 140rpx;
}

// 问候区
.greeting-section {
  padding: 32rpx;
  background: linear-gradient(135deg, $primary 0%, $primary-dark 100%);
  border-radius: 24rpx;
  margin-bottom: 24rpx;
  position: relative;
  overflow: hidden;

  &::after {
    content: '';
    position: absolute;
    right: 24rpx;
    top: 50%;
    transform: translateY(-50%);
    width: 60rpx;
    height: 60rpx;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 50%;
  }

  .greeting-content {
    display: flex;
    align-items: center;
    margin-bottom: 12rpx;

    .avatar {
      width: 72rpx;
      height: 72rpx;
      background: rgba(255, 255, 255, 0.25);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 32rpx;
      color: #fff;
      margin-right: 20rpx;
      border: 3rpx solid rgba(255, 255, 255, 0.4);
    }

    .greeting-text {
      .hello {
        font-size: 26rpx;
        color: rgba(255, 255, 255, 0.85);
      }

      .username {
        font-size: 34rpx;
        color: #fff;
        font-weight: 600;
      }
    }
  }

  .date-text {
    font-size: 24rpx;
    color: rgba(255, 255, 255, 0.75);
    padding-left: 92rpx;
  }
}

// 概览卡片
.overview-card {
  background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
  border-radius: 24rpx;
  padding: 28rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 8rpx 32rpx rgba(212, 165, 116, 0.12);
  border: 1rpx solid rgba(212, 165, 116, 0.1);

  .overview-header {
    margin-bottom: 20rpx;

    .overview-title {
      font-size: 28rpx;
      color: $text-secondary;
      font-weight: 500;
    }
  }

  .overview-stats {
    display: flex;
    align-items: center;

    .stat-item {
      flex: 1;
      text-align: center;

      .stat-label {
        display: block;
        font-size: 24rpx;
        color: $text-light;
        margin-bottom: 8rpx;
      }

      .stat-amount {
        display: block;
        font-size: 36rpx;
        font-weight: 600;
      }

      &.income .stat-amount { color: $income-color; }
      &.expense .stat-amount { color: $expense-color; }
      &.balance .stat-amount { color: $primary; }
    }

    .stat-divider {
      width: 1rpx;
      height: 60rpx;
      background: linear-gradient(180deg, transparent, rgba(212, 165, 116, 0.3), transparent);
    }
  }
}

// 快捷操作
.quick-section {
  margin-bottom: 24rpx;

  .section-title {
    display: flex;
    align-items: center;
    font-size: 30rpx;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 20rpx;

    .icon {
      margin-right: 10rpx;
    }
  }

  .quick-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20rpx;

    .quick-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 24rpx 0;
      background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
      border-radius: 20rpx;
      box-shadow: 0 6rpx 20rpx rgba(212, 165, 116, 0.1);
      border: 1rpx solid rgba(212, 165, 116, 0.08);

      .quick-icon {
        width: 72rpx;
        height: 72rpx;
        border-radius: 20rpx;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-bottom: 12rpx;

        .icon-text {
          font-size: 28rpx;
          font-weight: 600;
        }

        &.income {
          background: rgba(124, 184, 143, 0.15);
          .icon-text { color: #7CB88F; }
        }
        &.expense {
          background: rgba(232, 165, 152, 0.15);
          .icon-text { color: #E8A598; }
        }
        &.bankcard {
          background: rgba(212, 165, 116, 0.15);
          .icon-text { color: #D4A574; font-size: 24rpx; }
        }
        &.family {
          background: rgba(157, 181, 160, 0.15);
          .icon-text { color: #9DB5A0; font-size: 24rpx; }
        }
      }

      .quick-text {
        font-size: 24rpx;
        color: $text-secondary;
      }
    }
  }
}

// 账本区域
.ledger-section {
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20rpx;

    .section-title {
      display: flex;
      align-items: center;
      font-size: 30rpx;
      font-weight: 600;
      color: $text-primary;

      .icon {
        margin-right: 10rpx;
      }
    }

    .more-btn {
      font-size: 24rpx;
      color: $primary;
    }
  }

  .loading-state, .empty-state {
    background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
    border-radius: 24rpx;
    padding: 60rpx 40rpx;
    text-align: center;
    box-shadow: 0 8rpx 32rpx rgba(212, 165, 116, 0.12);

    .empty-icon {
      display: block;
      font-size: 64rpx;
      margin-bottom: 16rpx;
    }

    .empty-text {
      display: block;
      font-size: 28rpx;
      color: $text-secondary;
      margin-bottom: 8rpx;
    }

    .empty-hint {
      display: block;
      font-size: 24rpx;
      color: $text-light;
    }
  }

  .ledger-list {
    .ledger-item {
      display: flex;
      align-items: center;
      background: linear-gradient(145deg, #FFFFFF 0%, #FFFCF9 100%);
      border-radius: 20rpx;
      padding: 24rpx;
      margin-bottom: 16rpx;
      box-shadow: 0 6rpx 20rpx rgba(212, 165, 116, 0.1);
      border: 1rpx solid rgba(212, 165, 116, 0.08);

      .ledger-icon {
        font-size: 40rpx;
        margin-right: 20rpx;
      }

      .ledger-info {
        flex: 1;

        .ledger-name-row {
          display: flex;
          align-items: center;
          margin-bottom: 8rpx;

          .ledger-name {
            font-size: 28rpx;
            font-weight: 600;
            color: $text-primary;
            margin-right: 12rpx;
          }

          .ledger-tag {
            font-size: 20rpx;
            padding: 4rpx 12rpx;
            border-radius: 12rpx;

            &.family {
              background: rgba(212, 165, 116, 0.15);
              color: $primary-dark;
            }

            &.personal {
              background: rgba(157, 181, 160, 0.15);
              color: #6B9B72;
            }
          }
        }

        .ledger-stats {
          display: flex;
          gap: 16rpx;

          .stat {
            font-size: 22rpx;

            &.income { color: $income-color; }
            &.expense { color: $expense-color; }
          }
        }
      }

      .ledger-balance {
        text-align: right;

        .balance-label {
          display: block;
          font-size: 22rpx;
          color: $text-light;
          margin-bottom: 4rpx;
        }

        .balance-value {
          font-size: 32rpx;
          font-weight: 600;

          &.positive { color: $income-color; }
          &.negative { color: $expense-color; }
        }
      }
    }
  }
}

// 底部提示
.bottom-tip {
  text-align: center;
  padding: 32rpx 0;
  font-size: 24rpx;
  color: $text-light;
}
</style>
