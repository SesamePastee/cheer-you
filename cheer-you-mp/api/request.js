const BASE_URL = 'http://localhost:8080'

const request = (url, options = {}) => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')
    const header = {}
    if (token) header.Authorization = 'Bearer ' + token
    
    uni.request({
      url: BASE_URL + url,
      method: options.method || 'GET',
      data: options.data || {},
      header,
      success: (res) => {
        if (res.data.code === 401) {
          uni.removeStorageSync('token')
          uni.removeStorageSync('userInfo')
          uni.reLaunch({ url: '/pages/login/login' })
          reject(new Error('未登录'))
          return
        }
        if (res.data.code !== 200) {
          uni.showToast({ title: res.data.message, icon: 'none' })
          reject(new Error(res.data.message))
          return
        }
        resolve(res.data)
      },
      fail: (err) => {
        uni.showToast({ title: '网络错误', icon: 'none' })
        reject(err)
      }
    })
  })
}

export { BASE_URL }

// Convert relative image path to full URL

// Format ISO datetime string to readable format (remove T)
export const formatTime = (t) => {
  if (!t) return ""
  return t.replace("T", " ").substring(0, 16)
}
export const imageUrl = (path) => {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  if (path.startsWith('/static/')) return path
  return BASE_URL + path
}


// 随机头像 - 根据种子返回 static 中的头像路径
export const getRandomAvatar = (seed) => {
  const avatars = ['/static/头像1.png', '/static/头像2.png', '/static/头像3.png', '/static/头像4.png']
  const idx = Math.abs(seed || Date.now()) % avatars.length
  return avatars[idx]
}

export const getAnonAvatar = (id) => {
  const avatars = ['/static/头像1.png', '/static/头像2.png', '/static/头像3.png', '/static/头像4.png']
  const str = String(id)
  let hash = 0
  for (let i = 0; i < str.length; i++) {
    hash = ((hash << 5) - hash) + str.charCodeAt(i)
    hash = hash & hash
  }
  return avatars[Math.abs(hash) % avatars.length]
}

export default request
