<template>
  <view class="page">
    <view class="tabs">
      <view class="tab" :class="{ active: tab === 'followers' }" @click="switchTab('followers')">粉丝 {{ count.followers }}</view>
      <view class="tab" :class="{ active: tab === 'following' }" @click="switchTab('following')">关注 {{ count.following }}</view>
    </view>
    <view v-for="u in users" :key="u.id" class="user-item" @click="goUser(u.id)">
      <image :src="u.avatarUrl ? imageUrl(u.avatarUrl) : ''" class="avatar" mode="aspectFill"></image>
      <view class="user-info">
        <text class="user-name">{{ u.nickname }}</text>
        <text class="user-bio" v-if="u.bio">{{ u.bio }}</text>
      </view>
    </view>
    <u-empty v-if="users.length === 0" text="暂无" marginTop="120"></u-empty>
  </view>
</template>

<script setup>
import { ref, onMounted } from "vue"
import { getFollowers, getFollowingList, getFollowCount } from "../../api/index"
import { imageUrl } from "../../api/request"

const tab = ref("followers")
const users = ref([])
const count = ref({ followers: 0, following: 0 })
const userId = ref(0)

onMounted(() => {
  const pages = getCurrentPages()
  userId.value = parseInt(pages[pages.length - 1].options.userId) || 0
  tab.value = pages[pages.length - 1].options.tab || "followers"
  loadData()
})

const loadData = async () => {
  const [userList, cnt] = await Promise.all([
    tab.value === "followers" ? getFollowers(userId.value) : getFollowingList(userId.value),
    getFollowCount(userId.value)
  ])
  if (userList.code === 200) users.value = userList.data || []
  if (cnt.code === 200) count.value = cnt.data
}

const switchTab = (t) => {
  tab.value = t
  loadData()
}

const goUser = (id) => uni.navigateTo({ url: "/pages/user/user?id=" + id })
</script>

<style scoped>
.page { background: #f5f5f5; min-height: 100vh; }
.tabs { display: flex; background: #fff; border-bottom: 1rpx solid #f0f0f0; }
.tab { flex: 1; text-align: center; padding: 24rpx 0; font-size: 28rpx; color: #666; font-weight: 500; }
.tab.active { color: #ff2442; position: relative; }
.tab.active::after { content: ""; position: absolute; bottom: 0; left: 50%; transform: translateX(-50%); width: 40rpx; height: 4rpx; background: #ff2442; border-radius: 2rpx; }
.user-item { display: flex; align-items: center; padding: 20rpx 30rpx; background: #fff; margin-bottom: 2rpx; }
.user-item:active { background: #f8f8f8; }
.avatar { width: 80rpx; height: 80rpx; border-radius: 50%; background: #e8e8e8; flex-shrink: 0; }
.user-info { flex: 1; margin-left: 20rpx; overflow: hidden; }
.user-name { font-size: 28rpx; font-weight: 500; color: #222; display: block; }
.user-bio { font-size: 24rpx; color: #999; margin-top: 4rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; display: block; }
</style>
