import axios from "axios"
import { ElMessage } from "element-plus"

const request = axios.create({
  baseURL: "",
  timeout: 10000,
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem("token")
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (res) => {
    if (res.data.code === 401) {
      localStorage.removeItem("token")
      localStorage.removeItem("userInfo")
      window.location.href = "/#/login"
      return Promise.reject(new Error("未登录"))
    }
    if (res.data.code !== 200) {
      ElMessage.error(res.data.message)
      return Promise.reject(new Error(res.data.message))
    }
    return res.data
  },
  (err) => {
    ElMessage.error("网络错误")
    return Promise.reject(err)
  }
)

export default request
