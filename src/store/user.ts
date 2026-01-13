import { defineStore } from 'pinia'
import { ref } from 'vue'
import { get, post } from '@/utils/request'

interface UserInfo {
  id: number
  username: string
  nickname?: string
  phone?: string
  avatar?: string
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string>('')
  const userInfo = ref<UserInfo | null>(null)

  const setToken = (newToken: string) => {
    token.value = newToken
    uni.setStorageSync('token', newToken)
  }

  const setUserInfo = (info: UserInfo) => {
    userInfo.value = info
    uni.setStorageSync('userInfo', info)
  }

  const getUserInfo = async () => {
    try {
      const res = await get<{ code: number; data: UserInfo }>('/user/current')
      if (res.code === 200) {
        setUserInfo(res.data)
      }
    } catch (error) {
      console.error('获取用户信息失败', error)
    }
  }

  const login = async (username: string, password: string) => {
    try {
      const res = await post<{ code: number; data: { token: string }; message: string }>('/auth/login', {
        username,
        password
      })
      if (res.code === 200) {
        setToken(res.data.token)
        await getUserInfo()
        return true
      }
      return false
    } catch (error) {
      return false
    }
  }

  const register = async (data: { username: string; password: string; confirmPassword: string; phone?: string; nickname?: string }) => {
    try {
      const res = await post<{ code: number; data: { token: string }; message: string }>('/auth/register', data)
      if (res.code === 200) {
        setToken(res.data.token)
        await getUserInfo()
        return true
      }
      return false
    } catch (error) {
      return false
    }
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
    uni.reLaunch({ url: '/pages/auth/login' })
  }

  // 初始化时从本地存储恢复数据
  const initFromStorage = () => {
    const storedToken = uni.getStorageSync('token')
    const storedUserInfo = uni.getStorageSync('userInfo')
    if (storedToken) {
      token.value = storedToken
    }
    if (storedUserInfo) {
      userInfo.value = storedUserInfo
    }
  }

  initFromStorage()

  return {
    token,
    userInfo,
    setToken,
    setUserInfo,
    getUserInfo,
    login,
    register,
    logout
  }
})
