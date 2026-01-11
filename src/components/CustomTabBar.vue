<template>
  <view class="custom-tabbar">
    <view
      class="tab-item"
      v-for="(item, index) in tabs"
      :key="index"
      :class="{ active: currentIndex === index }"
      @click="switchTab(item, index)"
    >
      <view class="tab-icon">{{ item.icon }}</view>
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
    icon: '首'
  },
  {
    pagePath: '/pages/ledger/index',
    text: '账本',
    icon: '本'
  },
  {
    pagePath: '/pages/family/index',
    text: '家庭',
    icon: '家'
  },
  {
    pagePath: '/pages/setting/index',
    text: '我的',
    icon: '我'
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
$primary: #D4A574;
$text-secondary: #8B7355;
$text-light: #B5A08A;

.custom-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 110rpx;
  background: linear-gradient(180deg, #FFFFFF 0%, #FFFCF9 100%);
  display: flex;
  align-items: center;
  justify-content: space-around;
  box-shadow: 0 -4rpx 20rpx rgba(212, 165, 116, 0.1);
  border-top: 1rpx solid rgba(212, 165, 116, 0.1);
  padding-bottom: env(safe-area-inset-bottom);
  z-index: 999;
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 10rpx 0;
  transition: all 0.2s;

  .tab-icon {
    width: 48rpx;
    height: 48rpx;
    border-radius: 12rpx;
    font-size: 24rpx;
    font-weight: 600;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 4rpx;
    transition: all 0.2s;
    background: rgba(181, 160, 138, 0.1);
    color: $text-light;
  }

  .tab-text {
    font-size: 22rpx;
    color: $text-light;
  }

  &.active {
    .tab-icon {
      transform: scale(1.1);
      background: rgba(212, 165, 116, 0.2);
      color: $primary;
    }

    .tab-text {
      color: $primary;
      font-weight: 500;
    }
  }
}
</style>
