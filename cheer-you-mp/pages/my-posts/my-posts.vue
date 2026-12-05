<template>
  <view class="page">
    <!-- 页面标题 -->
    <view class="page-header">
      <text class="page-title">我的笔记</text>
      <text class="page-count" v-if="posts.length > 0">共 {{ posts.length }} 篇</text>
    </view>

    <!-- 双列瀑布流 -->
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
              <text class="stat-item" :class="{ liked: item.isLiked }">{{ item.isLiked ? "♥" : "♡" }} {{ item.likeCount || 0 }}</text>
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
              <text class="stat-item" :class="{ liked: item.isLiked }">{{ item.isLiked ? "♥" : "♡" }} {{ item.likeCount || 0 }}</text>
              <text class="stat-item">💬 {{ item.commentCount || 0 }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <u-empty v-if="posts.length === 0" text="暂无笔记" marginTop="100" iconSize="80"></u-empty>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from "vue"
import { getUserPosts, getLikedPosts } from "../../api/index"
import { imageUrl } from "../../api/request"

const posts = ref([])

const leftCol = computed(() => posts.value.filter((_, i) => i % 2 === 0))
const rightCol = computed(() => posts.value.filter((_, i) => i % 2 === 1))

onMounted(async () => {
  const info = uni.getStorageSync("userInfo")
  if (!info) return
  const userId = JSON.parse(info).id
  if (!userId) return
  const res = await getUserPosts(userId, { page: 1, size: 100 })
  if (res.code === 200) {
    posts.value = res.data.records || []
    syncLikedStatus()
  }
})

const syncLikedStatus = async () => {
  try {
    const likedRes = await getLikedPosts({ page: 1, size: 999 })
    if (likedRes.code === 200) {
      const likedList = likedRes.data.records || likedRes.data || []
      const likedIds = likedList.map(p => p.id || p.postId)
      posts.value.forEach(p => {
        p.isLiked = likedIds.includes(p.id)
      })
    }
  } catch(e) {}
}

const truncateContent = (text, max) => {
  if (!text) return "暂无内容"
  return text.length > max ? text.substring(0, max) + "..." : text
}

const goDetail = (id) => uni.navigateTo({ url: "/pages/detail/detail?id=" + id })
const onTap = (item) => goDetail(item.id)
</script>

<style scoped>
.page { background: #f5f5f5; min-height: 100vh; }

.page-header {
  display: flex;
  align-items: baseline;
  padding: 28rpx 30rpx 8rpx;
  gap: 12rpx;
}
.page-title { font-size: 32rpx; font-weight: 700; color: #222; }
.page-count { font-size: 24rpx; color: #bbb; }

/* 双列瀑布流 */
.feed-grid {
  display: flex;
  gap: 16rpx;
  padding: 16rpx;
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
.stat-item { font-size: 28rpx; color: #bbb; }
.stat-item.liked { color: #ff2442; }
</style>
