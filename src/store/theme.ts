import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

export type ThemeMode = 'dark' | 'light'

const THEME_STORAGE_KEY = 'easynote_theme'

export const useThemeStore = defineStore('theme', () => {
  const theme = ref<ThemeMode>('dark')

  const isDark = computed(() => theme.value === 'dark')
  const isLight = computed(() => theme.value === 'light')

  // 切换主题
  const toggleTheme = () => {
    theme.value = theme.value === 'dark' ? 'light' : 'dark'
    applyTheme()
    saveToStorage()
  }

  // 设置指定主题
  const setTheme = (mode: ThemeMode) => {
    theme.value = mode
    applyTheme()
    saveToStorage()
  }

  // 应用主题到页面
  const applyTheme = () => {
    // 在 uni-app 中，通过设置页面根元素的 class 来切换主题
    // #ifdef H5
    const html = document.documentElement
    html.classList.remove('theme-dark', 'theme-light')
    html.classList.add(`theme-${theme.value}`)
    // #endif
  }

  // 保存到本地存储
  const saveToStorage = () => {
    try {
      uni.setStorageSync(THEME_STORAGE_KEY, theme.value)
    } catch (e) {
      console.error('保存主题设置失败', e)
    }
  }

  // 从本地存储恢复
  const initFromStorage = () => {
    try {
      const saved = uni.getStorageSync(THEME_STORAGE_KEY) as ThemeMode
      if (saved && (saved === 'dark' || saved === 'light')) {
        theme.value = saved
      }
      applyTheme()
    } catch (e) {
      console.error('读取主题设置失败', e)
      applyTheme()
    }
  }

  return {
    theme,
    isDark,
    isLight,
    toggleTheme,
    setTheme,
    applyTheme,
    initFromStorage
  }
})

// 模块加载时自动初始化
// 注意：这里不能直接调用，需要在 store 创建后调用
