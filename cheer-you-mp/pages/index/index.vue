<template>
  <view class="page">
    <!-- 顶部 Tab -->
    <view class="tabs-fixed">
      <u-tabs :list="tabs" :current="currentTab" @change="switchTab" :activeStyle="{ color: '#ff2442', fontWeight: 'bold', fontSize: '30rpx' }" :inactiveStyle="{ color: '#666', fontSize: '28rpx' }"></u-tabs>
      <view class="tabs-indicator"></view>
    </view>
    <view class="tabs-placeholder"></view>

    <!-- 双列瀑布流?-->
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
              <view class="card-user">
                <u-avatar :src="item.isAnonymous ? getAnonAvatar(item.id) : (imageUrl(item.avatarUrl) || '')" size="36"></u-avatar>
                <text class="card-nickname">{{ item.isAnonymous ? getAnonName(item.id) : item.nickname }}</text>
              </view>
              <view class="card-stats">
                <text class="stat-item" :class="{ liked: item.isLiked }">{{ item.isLiked ? "♥" : "♡" }} {{ item.likeCount || 0 }}</text>
              </view>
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
              <view class="card-user">
                <u-avatar :src="item.isAnonymous ? getAnonAvatar(item.id) : (imageUrl(item.avatarUrl) || '')" size="36"></u-avatar>
                <text class="card-nickname">{{ item.isAnonymous ? getAnonName(item.id) : item.nickname }}</text>
              </view>
              <view class="card-stats">
                <text class="stat-item" :class="{ liked: item.isLiked }">{{ item.isLiked ? "♥" : "♡" }} {{ item.likeCount || 0 }}</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 空状态?-->
    <u-empty v-if="posts.length === 0 && !loading" text="暂无内容" marginTop="100"></u-empty>

    <!-- 发布按钮 -->
    <view class="publish-btn" @click="goPublish">
      <text class="publish-icon">＋</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from "vue"
import { onShow, onPullDownRefresh, onReachBottom, onTabItemTap } from "@dcloudio/uni-app"
import { checkLogin } from "../../api/check"
import { getSquare, getFeed, getByCategory, getCategories, toggleLike, getLikedPosts } from "../../api/index"
import { imageUrl, getAnonAvatar } from "../../api/request"


const tabs = ref([{ name: "发现" }, { name: "关注" }])
const categories = ref([])
const currentTab = ref(0)
const posts = ref([])
const page = ref(1)
const loading = ref(false)

// 灏嗗笘瀛愬垎閰嶅埌宸﹀彸涓ゅ垪
const leftCol = computed(() => posts.value.filter((_, i) => i % 2 === 0))
const rightCol = computed(() => posts.value.filter((_, i) => i % 2 === 1))

const switchTab = async (e) => {
  const idx = typeof e === 'object' ? e.index : e
  currentTab.value = idx
  page.value = 1
  await fetchPosts()
}

const fetchPosts = async () => {
  loading.value = true
  let res
  const params = { page: page.value, size: 10 }
  if (currentTab.value === 0) {
    res = await getSquare(params)
  } else if (currentTab.value <= tabs.value.length - 1) {
    const cat = categories.value[currentTab.value - 2]
    if (cat) res = await getByCategory(cat.id, params)
    else res = await getFeed(params)
  } else {
    res = await getFeed(params)
  }
  if (res) {
    posts.value = page.value === 1 ? res.data.records : [...posts.value, ...res.data.records]
    // 合并本地点赞状态
    let likedIds = []
      if (typeof likedIds === 'string') {
      try { likedIds = JSON.parse(likedIds) } catch(e) { likedIds = [] }
    } else if (!Array.isArray(likedIds)) {
      likedIds = []
    }
  posts.value.forEach(p => { if (likedIds.includes(p.id)) p.isLiked = true })
    // 从服务端同步点赞状态
    const token = uni.getStorageSync('token')
    if (token) {
      try {
        const likeRes = await getLikedPosts({ page: 1, size: 999 })
        if (likeRes.code === 200) {
          const likedList = likeRes.data.records || likeRes.data || []
          const serverLikedIds = (Array.isArray(likedList) ? likedList : []).map(p => p.id).filter(Boolean)
          posts.value.forEach(p => { p.isLiked = serverLikedIds.includes(p.id) })
          // 同步到本地存储
          uni.setStorageSync('likedPostIds', JSON.stringify(serverLikedIds))
        }
      } catch(e) {}
    }
  }
  loading.value = false
}

const truncateContent = (text, max) => {
  if (!text) return "暂无内容"
  return text.length > max ? text.substring(0, max) + "..." : text
}


const getAnonName = (id) => {
  const chars = 'abcdefghijklmnopqrstuvwxyz0123456789'
  const str = String(id)
  let result = '柚子'
  for (let i = 0; i < 4; i++) {
    const idx = (str.charCodeAt(i % str.length) + i * 7) % chars.length
    result += chars[idx]
  }
  return result
}
const onTap = (item) => goDetail(item.id)

const goDetail = (id) => uni.navigateTo({ url: "/pages/detail/detail?id=" + id })
const goPublish = () => {
  if (!checkLogin()) return
  uni.navigateTo({ url: "/pages/publish/publish" })
}



onShow(async () => {
  page.value = 1
  await fetchPosts()
})

onMounted(async () => {
  const catRes = await getCategories()
  if (catRes.code === 200) {
    categories.value = catRes.data
    catRes.data.forEach(c => tabs.value.push({ name: c.name }))
  }
})

onPullDownRefresh(async () => {
  page.value = 1
  await fetchPosts()
  uni.stopPullDownRefresh()
})

onReachBottom(async () => {
  page.value++
  await fetchPosts()
})

onTabItemTap(() => {
  page.value = 1
  fetchPosts()
})
</script>

<style scoped>
.page { background: #f5f5f5; min-height: 100vh; }

/* === Tabs === */
.tabs-fixed {
  position: fixed; top: 0; left: 0; right: 0; z-index: 100; background: #fff;
  border-bottom: 1rpx solid #f0f0f0;
}
.tabs-placeholder { height: 88rpx; }

/* === 双列瀑布流?=== */
.feed-grid {
  display: flex; gap: 16rpx; padding: 16rpx;
}
.feed-column {
  flex: 1; display: flex; flex-direction: column; gap: 16rpx;
}

/* === 鍗＄墖 === */
.post-card {
  background: #fff; border-radius: 16rpx; overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.06);
  transition: transform 0.2s;
}
.post-card:active { transform: scale(0.98); }

.card-cover {
  width: 100%; height: 320rpx; display: block;
  background: #f0f0f0;
}
.placeholder-cover {
  display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #fce4ec, #f3e5f5);
}
.placeholder-text { font-size: 60rpx; }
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
  font-size: 26rpx; color: #333; line-height: 1.6;
  display: -webkit-box; -webkit-box-orient: vertical;
  -webkit-line-clamp: 2; overflow: hidden;
  margin-bottom: 12rpx;
}

.card-meta {
  display: flex; align-items: center; justify-content: space-between;
}
.card-user { display: flex; align-items: center; gap: 8rpx; }
.card-nickname { font-size: 22rpx; color: #999; max-width: 120rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.card-stats { }
.stat-item { font-size: 28rpx; color: #bbb; }
.stat-item.liked { color: #ff2442; }

/* === 发布按钮 === */
.publish-btn {
  position: fixed; right: 32rpx; bottom: 100rpx;
  width: 100rpx; height: 100rpx; border-radius: 50%;
  background: #ff2442; color: #fff;
  box-shadow: 0 6rpx 20rpx rgba(255,36,66,0.4);
  display: flex; align-items: center; justify-content: center;
  z-index: 999; transition: transform 0.2s;
}
.publish-btn:active { transform: scale(0.9); }
.publish-icon { font-size: 48rpx; font-weight: 300; }
</style>










