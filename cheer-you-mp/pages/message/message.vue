<template>
  <view class="page">
    <view v-for="n in notifications" :key="n.id" class="notif-item">
      <view class="notif-dot" v-if="!n.isRead"></view>
      <view class="notif-content">
        <text class="notif-text">{{ n.content }}</text>
        <text class="notif-time">{{ formatTime(n.createdAt) }}</text>
      </view>
    </view>
    <u-empty v-if="notifications.length === 0" text="暂无通知" marginTop="160"></u-empty>
  </view>
</template>

<script setup>
import { ref, onMounted } from "vue"
import { getNotifications } from "../../api/index"

const notifications = ref([])
onMounted(async () => { const res = await getNotifications({ page: 1, size: 50 }); if (res.code === 200) notifications.value = res.data.records || [] })
</script>

<style scoped>
.page { background: #fff; min-height: 100vh; }
.notif-item { display: flex; align-items: flex-start; padding: 28rpx 30rpx; border-bottom: 1rpx solid #f5f5f5; }
.notif-dot { width: 14rpx; height: 14rpx; border-radius: 50%; background: #ff2442; margin-top: 10rpx; margin-right: 16rpx; flex-shrink: 0; }
.notif-content { flex: 1; }
.notif-text { font-size: 28rpx; color: #333; line-height: 1.6; display: block; }
.notif-time { font-size: 22rpx; color: #c0c0c0; margin-top: 8rpx; display: block; }
</style>