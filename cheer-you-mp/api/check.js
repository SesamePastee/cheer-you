// 检查登录状态，未登录则跳转登录页
export const checkLogin = () => {
  const token = uni.getStorageSync("token")
  if (!token) {
    uni.showToast({ title: "请先登录", icon: "none" })
    setTimeout(() => {
      uni.navigateTo({ url: "/pages/login/login" })
    }, 500)
    return false
  }
  return true
}
