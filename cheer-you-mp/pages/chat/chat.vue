<template>
  <view class="page">
    <view v-for="item in conversations" :key="item.userId" class="conv-item" @click="goChat(item.userId, item.nickname)">
      <view class="conv-avatar">
        <image v-if="item.avatarUrl" :src="imageUrl(item.avatarUrl)" mode="aspectFill" class="conv-avatar-img"></image>
        <view v-else class="conv-avatar-placeholder"></view>
        <view class="badge" v-if="item.unreadCount > 0">{{ item.unreadCount > 99 ? '99+' : item.unreadCount }}</view>
      </view>
      <view class="conv-info">
        <text class="conv-name">{{ item.nickname }}</text>
        <text class="conv-msg">{{ isImageContent(item.lastContent) ? "[图片]" : item.lastContent }}</text>
      </view>
      <text class="conv-time">{{ formatTime(item.lastTime) }}</text>
    </view>
    <u-empty v-if="conversations.length === 0" text="暂无消息" marginTop="160"></u-empty>
  </view>
</template>

<script setup>
import { ref } from "vue"
import { onShow } from "@dcloudio/uni-app"
import { getConversations } from "../../api/index"
import { imageUrl, formatTime } from "../../api/request"


// Detect if content is an image URL
const isImageContent = (content) => {
  if (!content) return false
  const imgExts = [".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp", ".svg"]
  const lower = content.toLowerCase()
  return imgExts.some(ext => lower.includes(ext))
}
const conversations = ref([])
const loading = ref(false)

const loadConversations = async () => {
  loading.value = true
  try {
    const res = await getConversations()
    if (res.code === 200) {
      conversations.value = res.data
    }
  } catch (e) {
    console.log("load conversations error", e)
  }
  loading.value = false
}

let pollTimer = null

onShow(() => {
  loadConversations()
  // Poll for new messages every 5 seconds while page is visible
  if (pollTimer) clearInterval(pollTimer)
  pollTimer = setInterval(() => { loadConversations() }, 5000)
})

// Cleanup when page hides
import { onHide } from "@dcloudio/uni-app"
onHide(() => {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
})
const goChat = (userId, nickname) => uni.navigateTo({ url: "/pages/chat-detail/chat-detail?userId=" + userId + "&nickname=" + encodeURIComponent(nickname) })
</script>

<style scoped>
.page { background: #fff; min-height: 100vh; }
.conv-item { display: flex; align-items: center; padding: 24rpx 30rpx; border-bottom: 1rpx solid #f5f5f5; transition: background 0.2s; }
.conv-item:active { background: #f8f8f8; }
.conv-avatar { position: relative; margin-right: 20rpx; }
.conv-avatar-img, .conv-avatar-placeholder { width: 80rpx; height: 80rpx; border-radius: 50%; background: #e8e8e8; display: block; }
.badge { position: absolute; top: -4rpx; right: -4rpx; background: #ff2442; color: #fff; font-size: 20rpx; min-width: 32rpx; height: 32rpx; border-radius: 16rpx; display: flex; align-items: center; justify-content: center; padding: 0 6rpx; }
.conv-info { flex: 1; overflow: hidden; }
.conv-name { font-size: 28rpx; font-weight: 500; color: #222; display: block; }
.conv-msg { font-size: 24rpx; color: #999; margin-top: 6rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; display: block; }
.conv-time { font-size: 22rpx; color: #c0c0c0; flex-shrink: 0; margin-left: 16rpx; }
</style>