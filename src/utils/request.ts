// 根据平台和环境确定 API 基础地址
const getBaseUrl = (): string => {
  // #ifdef APP-PLUS
  // Android App 调试时使用电脑 IP 地址
  // 真机调试时请将下面的 IP 改为你电脑的局域网 IP
  // 模拟器调试时使用 10.0.2.2（Android 模拟器访问宿主机的特殊 IP）
  const DEV_MODE = false  // 开发模式开关，上线前改为 false
  if (DEV_MODE) {
    // 开发调试地址 - 请根据实际情况修改
    // 模拟器: 10.0.2.2:8080
    // 真机: 你电脑的局域网IP，如 192.168.1.100:8080
    return 'http://10.0.2.2:8080/api'
  }
  return 'http://easynote.aixuxi.cn/api'
  // #endif

  // #ifdef H5
  // H5 使用相对路径，通过 vite proxy 代理
  if (import.meta.env.DEV) {
    return '/api'
  }
  return 'http://easynote.aixuxi.cn/api'
  // #endif

  // #ifdef MP-WEIXIN || MP-ALIPAY
  // 小程序使用完整地址
  return 'http://easynote.aixuxi.cn/api'
  // #endif

  // 默认地址
  return 'http://easynote.aixuxi.cn/api'
}

const BASE_URL = getBaseUrl()

// 请求拦截
const request = <T = any>(options: UniApp.RequestOptions): Promise<T> => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')

    uni.request({
      ...options,
      url: BASE_URL + options.url,
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : '',
        ...options.header
      },
      success: (res) => {
        const data = res.data as any

        if (res.statusCode === 200) {
          if (data.code === 200 || data.success === true) {
            resolve(data as T)
          } else if (data.code === 401 || data.code === 2001 || data.code === 2002) {
            // Token 过期
            uni.removeStorageSync('token')
            uni.removeStorageSync('userInfo')
            uni.showToast({
              title: '登录已过期，请重新登录',
              icon: 'none'
            })
            setTimeout(() => {
              uni.reLaunch({ url: '/pages/auth/login' })
            }, 1500)
            reject(data)
          } else {
            // 如果success为false，使用msg作为错误信息
            const errorMsg = data.success === false ? (data.msg || data.message || '请求失败') : (data.message || data.msg || '请求失败')
            uni.showToast({
              title: errorMsg,
              icon: 'none'
            })
            reject(data)
          }
        } else {
          uni.showToast({
            title: '网络错误',
            icon: 'none'
          })
          reject(new Error('网络错误'))
        }
      },
      fail: (err) => {
        console.error('请求失败:', err)
        uni.showToast({
          title: '网络请求失败',
          icon: 'none'
        })
        reject(err)
      }
    })
  })
}

// GET 请求
export const get = <T = any>(url: string, data?: any): Promise<T> => {
  return request<T>({
    url,
    method: 'GET',
    data
  })
}

// POST 请求
export const post = <T = any>(url: string, data?: any): Promise<T> => {
  return request<T>({
    url,
    method: 'POST',
    data
  })
}

// PUT 请求
export const put = <T = any>(url: string, data?: any): Promise<T> => {
  return request<T>({
    url,
    method: 'PUT',
    data
  })
}

// DELETE 请求
export const del = <T = any>(url: string, data?: any): Promise<T> => {
  return request<T>({
    url,
    method: 'DELETE',
    data
  })
}

export default request
