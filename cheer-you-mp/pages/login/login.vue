<template>
  <view class="page">
    <view class="login-header">
      <view class="logo">☁️</view>
      <text class="title">青柚校园</text>
      <text class="subtitle">校园专属轻社交平台</text>
    </view>

    <view class="form-card">
      <view class="input-wrap">
        <input class="form-input" v-model="phone" placeholder="手机号" type="text" maxlength="11" />
      </view>
      <view class="input-wrap">
        <input class="form-input" :password="!showPwd" v-model="password" placeholder="密码" />
        <view class="eye-btn" @click="togglePwd">
          <text v-if="showPwd" class="eye-icon">显示</text>
          <text v-else class="eye-icon eye-off">隐藏</text>
        </view>
      </view>
      <view class="form-btns">
        <view class="btn btn-primary" @click="handleLogin">登录</view>
        <view class="btn btn-outline" @click="goRegister">注册</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from "vue"
import { login } from "../../api/index"

const phone = ref("")
const password = ref("")
const showPwd = ref(false)

const togglePwd = () => {
  showPwd.value = !showPwd.value
}

const handleLogin = async () => {
  if (!phone.value || !password.value) {
    uni.showToast({ title: "请填写手机号和密码", icon: "none" })
    return
  }
  try {
    const res = await login({ phone: phone.value, password: password.value })
    uni.setStorageSync("token", res.data.token)
    uni.setStorageSync("userInfo", JSON.stringify(res.data))
    uni.showToast({ title: "登录成功" })
    setTimeout(() => uni.reLaunch({ url: "/pages/index/index" }), 500)
  } catch (e) {
  }
}

const goRegister = () => {
  uni.navigateTo({ url: "/pages/register/register" })
}
</script>

<style scoped>
.page { min-height: 100vh; background: #fff; padding: 0 40rpx; display: flex; flex-direction: column; }
.login-header { padding-top: 140rpx; text-align: center; margin-bottom: 60rpx; }
.logo { font-size: 80rpx; }
.title { font-size: 44rpx; font-weight: 700; color: #222; margin-top: 16rpx; display: block; }
.subtitle { font-size: 26rpx; color: #999; margin-top: 8rpx; display: block; }
.form-card { display: flex; flex-direction: column; gap: 24rpx; }
.input-wrap { position: relative; display: flex; align-items: center; }
.form-input { flex: 1; height: 88rpx; background: #f7f8fa; border-radius: 44rpx; padding: 0 90rpx 0 32rpx; font-size: 28rpx; border: none; box-sizing: border-box; }
.eye-btn { position: absolute; right: 20rpx; top: 50%; transform: translateY(-50%); width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; z-index: 10; }
.eye-icon { font-size: 24rpx; color: #999; line-height: 1; }
.eye-off { opacity: 0.5; }
.form-btns { display: flex; flex-direction: column; gap: 16rpx; margin-top: 16rpx; }
.btn { height: 88rpx; border-radius: 44rpx; font-size: 30rpx; font-weight: 600; display: flex; align-items: center; justify-content: center; }
.btn:active { opacity: 0.8; }
.btn-primary { background: #ff2442; color: #fff; }
.btn-outline { background: #fff; color: #ff2442; border: 2rpx solid #ff2442; }
</style>
