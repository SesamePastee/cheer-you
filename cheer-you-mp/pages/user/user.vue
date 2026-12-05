<template>
  <view class="page">
    <!-- 用户头部 -->
    <view class="profile-header">
      <u-avatar :src="user ? imageUrl(user.avatarUrl) : ''" size="120"></u-avatar>
      <text class="profile-name">{{ user ? user.nickname : '' }}</text>
      <text class="profile-bio" v-if="user && user.bio">{{ user.bio }}</text>
      <view class="profile-stats">
        <view class="stat-box" @click="goFollowList('following')"><text class="stat-num">{{ count.following || 0 }}</text><text class="stat-label">关注</text></view>
        <view class="stat-box" @click="goFollowList('followers')"><text class="stat-num">{{ count.followers || 0 }}</text><text class="stat-label">粉丝</text></view>
      </view>
      <view class="profile-actions">
        <view class="follow-btn" v-if="currentUserId !== userId" :class="{ following: isFollowing }" @click="toggleFollow">{{ isFollowing ? '已关注' : '关注' }}</view>
        <view class="msg-btn" v-if="currentUserId !== userId" @click="goChat">私信</view>
      </view>
    </view>

    <!-- 双列瀑布流 -->
    <view class="section-title">TA的笔记</view>
    <view class="feed-grid">
      <view class="feed-column">
        <view v-for="(item, idx) in leftCol" :key="item.id" class="post-card" @click="onTap(item)">
          <image v-if="item.imageList && item.imageList.length > 0" :src="imageUrl(item.imageList[0])" mode="aspectFill" class="card-cover" />
          <view v-else class="card-cover text-cover">
            <text class="cover-text">{{ truncateContent(item.content, 30) }}</text>
          </view>
          <view class="card-body">
            <text class="card-title">{{ item.content }}</text>
            <view class="card-meta">
              <text class="stat-item" :class="{ liked: item.isLiked }">{{ item.isLiked ? "❤️" : "🤍" }} {{ item.likeCount || 0 }}</text>
              <text class="stat-item">💬 {{ item.commentCount || 0 }}</text>
            </view>
          </view>
        </view>
      </view>
      <view class="feed-column">
        <view v-for="(item, idx) in rightCol" :key="item.id" class="post-card" @click="onTap(item)">
          <image v-if="item.imageList && item.imageList.length > 0" :src="imageUrl(item.imageList[0])" mode="aspectFill" class="card-cover" />
          <view v-else class="card-cover text-cover">
            <text class="cover-text">{{ truncateContent(item.content, 30) }}</text>
          </view>
          <view class="card-body">
            <text class="card-title">{{ item.content }}</text>
            <view class="card-meta">
              <text class="stat-item" :class="{ liked: item.isLiked }">{{ item.isLiked ? "❤️" : "🤍" }} {{ item.likeCount || 0 }}</text>
              <text class="stat-item">💬 {{ item.commentCount || 0 }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>
    <u-empty v-if="posts.length === 0" text="暂无笔记" marginTop="80" iconSize="80"></u-empty>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from "vue"
import { getUserById, getUserPosts, getFollowStatus, getFollowCount, follow, unfollow } from "../../api/index"
import { imageUrl } from "../../api/request"

const user = ref(null)
const posts = ref([])
const count = ref({})
const isFollowing = ref(false)
const userId = ref(0)
const currentUserId = ref(0)

const leftCol = computed(() => posts.value.filter((_, i) => i % 2 === 0))
const rightCol = computed(() => posts.value.filter((_, i) => i % 2 === 1))

onMounted(() => {
  const pages = getCurrentPages()
  userId.value = parseInt(pages[pages.length - 1].options.id)
  const info = uni.getStorageSync("userInfo")
  if (info) {
    try { currentUserId.value = JSON.parse(info).id } catch(e) { currentUserId.value = 0 }
  }
  fetchData()
})

const fetchData = async () => {
  const [userRes, postRes, statusRes, countRes] = await Promise.all([
    getUserById(userId.value),
    getUserPosts(userId.value, { page: 1, size: 20 }),
    getFollowStatus(userId.value),
    getFollowCount(userId.value)
  ])
  if (userRes.code === 200) user.value = userRes.data
  if (postRes.code === 200) posts.value = postRes.data.records || []
  if (statusRes.code === 200) isFollowing.value = statusRes.data
  if (countRes.code === 200) count.value = countRes.data

  // 合并本地点赞状态
  const likedIds = JSON.parse(uni.getStorageSync('likedPostIds') || '[]')
  posts.value.forEach(p => { if (likedIds.includes(p.id)) p.isLiked = true })
}

const truncateContent = (text, max) => {
  if (!text) return "暂无内容"
  return text.length > max ? text.substring(0, max) + "..." : text
}

const toggleFollow = async () => {
  isFollowing.value ? await unfollow(userId.value) : await follow(userId.value)
  isFollowing.value = !isFollowing.value
}
const goFollowList = (tab) => uni.navigateTo({ url: "/pages/follow-list/follow-list?userId=" + userId.value + "&tab=" + tab })
const goChat = () => uni.navigateTo({ url: "/pages/chat-detail/chat-detail?userId=" + userId.value + "&nickname=" + encodeURIComponent(user.value?.nickname || "") })
const goDetail = (id) => uni.navigateTo({ url: "/pages/detail/detail?id=" + id })
const onTap = (item) => goDetail(item.id)
</script>

<style scoped>
.page { background: #f5f5f5; min-height: 100vh; }

.profile-header { background: #fff; padding: 40rpx 30rpx; display: flex; flex-direction: column; align-items: center; border-bottom: 1rpx solid #f0f0f0; }
.profile-name { font-size: 36rpx; font-weight: 700; color: #222; margin-top: 16rpx; }
.profile-bio { font-size: 26rpx; color: #999; margin-top: 8rpx; }
.profile-stats { display: flex; gap: 60rpx; margin-top: 24rpx; }
.stat-box { display: flex; flex-direction: column; align-items: center; cursor: pointer; }
.stat-num { font-size: 32rpx; font-weight: 700; color: #222; }
.stat-label { font-size: 24rpx; color: #999; margin-top: 4rpx; }
.profile-actions { display: flex; gap: 16rpx; margin-top: 24rpx; }
.follow-btn { padding: 12rpx 48rpx; border-radius: 40rpx; font-size: 26rpx; font-weight: 500; background: #ff2442; color: #fff; transition: all 0.2s; }
.follow-btn.following { background: #fff; color: #666; border: 1rpx solid #ddd; }
.follow-btn:active { opacity: 0.8; }
.msg-btn { padding: 12rpx 40rpx; border-radius: 40rpx; font-size: 26rpx; border: 1rpx solid #ddd; color: #666; }
.msg-btn:active { background: #f5f5f5; }

.section-title { font-size: 30rpx; font-weight: 600; padding: 24rpx 30rpx 12rpx; color: #333; }

/* 双列瀑布流 */
.feed-grid {
  display: flex;
  gap: 16rpx;
  padding: 0 16rpx 16rpx;
}
.feed-column {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.post-card {
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
  transition: transform 0.2s;
}
.post-card:active { transform: scale(0.98); }

.card-cover {
  width: 100%;
  height: 320rpx;
  display: block;
  background: #f0f0f0;
}
.text-cover {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24rpx;
  box-sizing: border-box;
  background: linear-gradient(135deg, #fce4ec, #f3e5f5);
}
.cover-text {
  font-size: 26rpx;
  color: #a06b7a;
  font-weight: 400;
  line-height: 1.7;
  text-align: center;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 4;
  overflow: hidden;
  word-break: break-all;
  letter-spacing: 2rpx;
}

.card-body { padding: 16rpx 18rpx 18rpx; }

.card-title {
  font-size: 26rpx;
  color: #333;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
  margin-bottom: 12rpx;
}

.card-meta {
  display: flex;
  align-items: center;
  gap: 16rpx;
}
.stat-item { font-size: 22rpx; color: #bbb; }
.stat-item.liked { color: #ff2442; }
</style>
