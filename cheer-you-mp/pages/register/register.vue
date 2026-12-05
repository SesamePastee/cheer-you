<template>
  <view class="page">
    <view class="register-header">
      <view class="logo">⭐</view>
      <text class="title">注册账号</text>
      <text class="subtitle">加入青柠校园社区</text>
    </view>

    <view class="form-card">
      <view class="input-wrap">
        <input class="form-input" v-model="phone" placeholder="手机号" type="text" maxlength="11" />
      </view>
      <view class="input-wrap">
        <input class="form-input" v-model="nickname" placeholder="昵称" type="text" maxlength="20" />
      </view>
      <view class="input-wrap">
        <input class="form-input" :password="!showPwd" v-model="password" placeholder="密码（6-20位）" />
        <view class="eye-btn" @click="togglePwd">
          <text v-if="showPwd" class="eye-icon">显示</text>
          <text v-else class="eye-icon eye-off">隐藏</text>
        </view>
      </view>
      <view class="input-wrap">
        <input class="form-input" :password="!showConfirmPwd" v-model="confirmPassword" placeholder="确认密码" />
        <view class="eye-btn" @click="toggleConfirmPwd">
          <text v-if="showConfirmPwd" class="eye-icon">显示</text>
          <text v-else class="eye-icon eye-off">隐藏</text>
        </view>
      </view>
      <view class="form-btns">
        <view class="btn btn-primary" @click="handleRegister">注册</view>
        <view class="btn btn-outline" @click="goLogin">已有账号？去登录</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from "vue"
import { register } from "../../api/index"
import { getRandomAvatar } from "../../api/request"

const phone = ref("")
const nickname = ref("")
const password = ref("")
const confirmPassword = ref("")
const showPwd = ref(false)
const showConfirmPwd = ref(false)

const togglePwd = () => {
  showPwd.value = !showPwd.value
}

const toggleConfirmPwd = () => {
  showConfirmPwd.value = !showConfirmPwd.value
}

const handleRegister = async () => {
  if (!phone.value || !nickname.value || !password.value || !confirmPassword.value) {
    uni.showToast({ title: "请填写完整信息", icon: "none" })
    return
  }
  if (password.value.length < 6 || password.value.length > 20) {
    uni.showToast({ title: "密码长度需要6-20位", icon: "none" })
    return
  }
  if (password.value !== confirmPassword.value) {
    uni.showToast({ title: "两次密码不一致", icon: "none" })
    return
  }
  try {
    await register({ phone: phone.value, password: password.value, nickname: nickname.value, avatarUrl: getRandomAvatar() })
    uni.showToast({ title: "注册成功" })
    setTimeout(() => uni.navigateBack(), 1000)
  } catch (e) {
  }
}

const goLogin = () => {
  uni.navigateBack()
}
</script>

<style scoped>
.page { min-height: 100vh; background: #fff; padding: 0 40rpx; display: flex; flex-direction: column; }
.register-header { padding-top: 100rpx; text-align: center; margin-bottom: 50rpx; }
.logo { font-size: 80rpx; }
.title { font-size: 44rpx; font-weight: 700; color: #222; margin-top: 16rpx; display: block; }
.subtitle { font-size: 26rpx; color: #999; margin-top: 8rpx; display: block; }
.form-card { display: flex; flex-direction: column; gap: 24rpx; }
.input-wrap { position: relative; display: flex; align-items: center; }
.form-input { flex: 1; height: 88rpx; background: #f7f8fa; border-radius: 44rpx; padding: 0 90rpx 0 32rpx; font-size: 28rpx; border: none; box-sizing: border-box; }
.eye-btn { position: absolute; right: 20rpx; top: 50%; transform: translateY(-50%); width: 60rpx; height: 60rpx; display: flex; align-items: center; justify-content: center; z-index: 10; }
.eye-icon { font-size: 24rpx; color: #999; line-height: 1; }
.eye-off { opacity: 0.5; }
.form-btns { display: flex; flex-direction: column; gap: 8rpx; margin-top: 8rpx; }
.btn { height: 88rpx; border-radius: 44rpx; font-size: 30rpx; font-weight: 600; display: flex; align-items: center; justify-content: center; }
.btn:active { opacity: 0.8; }
.btn-primary { background: #ff2442; color: #fff; }
.btn-outline { background: #fff; color: #ff2442; border: 2rpx solid #ff2442; }
</style>



