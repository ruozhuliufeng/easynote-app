<template>
  <view class="custom-tabbar">
    <view
      class="tab-item"
      v-for="(item, index) in tabs"
      :key="index"
      :class="{ active: currentIndex === index }"
      @click="switchTab(item, index)"
    >
      <view class="tab-icon">
        <uni-icons :type="item.icon" size="24" :color="currentIndex === index ? '#22d3ee' : 'var(--text-tertiary)'" />
      </view>
      <text class="tab-text">{{ item.text }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

const props = defineProps<{
  current?: number
}>()

const currentIndex = ref(props.current ?? 0)

const tabs = [
  {
    pagePath: '/pages/home/index',
    text: '首页',
    icon: 'home-filled'
  },
  {
    pagePath: '/pages/ledger/index',
    text: '账本',
    icon: 'wallet-filled'
  },
  {
    pagePath: '/pages/family/index',
    text: '家庭',
    icon: 'staff-filled'
  },
  {
    pagePath: '/pages/setting/index',
    text: '我的',
    icon: 'person-filled'
  }
]

const switchTab = (item: typeof tabs[0], index: number) => {
  if (currentIndex.value === index) return
  currentIndex.value = index
  uni.switchTab({ url: item.pagePath })
}

onMounted(() => {
  // 获取当前页面路径来设置选中状态
  const pages = getCurrentPages()
  if (pages.length > 0) {
    const currentPage = pages[pages.length - 1]
    const route = '/' + currentPage.route
    const index = tabs.findIndex(t => t.pagePath === route)
    if (index >= 0) {
      currentIndex.value = index
    }
  }
})
</script>

<style lang="scss" scoped>
.custom-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 110rpx;
  background: var(--bg-secondary);
  backdrop-filter: blur(20rpx);
  display: flex;
  align-items: center;
  justify-content: space-around;
  box-shadow: var(--shadow-card);
  border-top: 1rpx solid var(--border-color);
  padding-bottom: env(safe-area-inset-bottom);
  z-index: 999;

  // 顶部渐变线条装饰
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 60rpx;
    right: 60rpx;
    height: 1rpx;
    background: var(--gradient-primary);
  }
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 10rpx 0;
  transition: all 0.3s;

  .tab-icon {
    width: 52rpx;
    height: 52rpx;
    border-radius: 14rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 6rpx;
    transition: all 0.3s;
    background: var(--bg-card);
    border: 1rpx solid var(--border-color);
  }

  .tab-text {
    font-size: 22rpx;
    color: var(--text-tertiary);
    transition: all 0.3s;
  }

  &.active {
    .tab-icon {
      transform: scale(1.1);
      background: rgba(74, 158, 255, 0.15);
      border-color: var(--accent-blue);
      box-shadow: var(--shadow-glow);
    }

    .tab-text {
      color: var(--accent-cyan);
      font-weight: 500;
    }
  }

  &:active:not(.active) {
    .tab-icon {
      background: var(--bg-card-hover);
    }
  }
}
</style>
