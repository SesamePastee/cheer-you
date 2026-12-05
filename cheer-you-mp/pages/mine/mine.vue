<template>
  <view class="page">
    <!-- 未登录 -->
    <view class="login-prompt" v-if="!isLoggedIn">
      <view class="login-card" @click="goLogin">
        <view class="login-avatar">👤</view>
        <text class="login-title">点击登录</text>
        <text class="login-desc">登录后可发布笔记、评论互动</text>
      </view>
    </view>
    <!-- 已登录 -->
    <view v-else>
      <!-- 用户头部 -->
      <view class="profile-header">
        <view class="avatar-wrap" @click="changeAvatar">
          <u-avatar :src="imageUrl(userInfo?.avatarUrl) || ''" size="128"></u-avatar>
          <view class="avatar-overlay">
            <text class="avatar-camera">📷</text>
            <text class="avatar-hint">换头像</text>
          </view>
        </view>
        <text class="profile-name">{{ userInfo?.nickname || '未知用户' }}</text>
        <text class="profile-bio" v-if="userInfo?.bio">{{ userInfo?.bio }}</text>
        <view class="profile-stats">
          <view class="stat-box" @click="goFollowList('following')">
            <text class="stat-num">{{ followCount.following }}</text>
            <text class="stat-label">关注</text>
          </view>
          <view class="stat-box" @click="goFollowList('followers')">
            <text class="stat-num">{{ followCount.followers }}</text>
            <text class="stat-label">粉丝</text>
          </view>
          <view class="stat-box">
            <text class="stat-num">{{ totalPosts }}</text>
            <text class="stat-label">笔记</text>
          </view>
        </view>
        <view class="profile-edit" @click="showEditDialog = true">编辑资料</view>
      </view>
      <!-- 我的笔记 -->
      <view class="section-header">
        <text class="section-title">我的笔记</text>
        <text class="section-more" @click="goMyPosts">更多 <text class="arrow">›</text></text>
      </view>
      <view v-for="item in posts.slice(0, 2)" :key="item.id" class="note-item" @click="onTap(item)">
        <image v-if="item.imageList && item.imageList.length > 0" :src="imageUrl(item.imageList[0])" mode="aspectFill" class="note-thumb"></image>
        <view class="note-info">
          <text class="note-text">{{ item.content }}</text>
          <view class="note-footer">
            <text class="note-meta" :class="{ liked: item.isLiked }">{{ item.isLiked ? "♥" : "♡" }} {{ item.likeCount }}   💬 {{ item.commentCount }}</text>
          </view>
        </view>
      </view>
      <u-empty v-if="posts.length === 0" text="暂无笔记" marginTop="40" iconSize="80"></u-empty>
      <!-- 功能菜单 -->
      <view class="menu-section">
        <view class="menu-item" @click="showEditDialog = true">
          <image class="menu-icon-img" src="/static/编辑.png" mode="aspectFit"></image>
          <text class="menu-label">编辑资料</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goLikedPosts">
          <image class="menu-icon-img" src="/static/点赞.png" mode="aspectFit"></image>
          <text class="menu-label">点赞过的笔记</text>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="handleLogout">
          <image class="menu-icon-img" src="/static/退出.png" mode="aspectFit"></image>
          <text class="menu-label logout-label">退出登录</text>
        </view>
      </view>
      <!-- 编辑资料弹窗 -->
      <u-popup :show="showEditDialog" mode="center" @close="showEditDialog = false">
        <view class="popup-box">
          <text class="popup-title">编辑资料</text>
          <view class="popup-field">
            <text class="popup-field-label">昵称</text>
            <input class="popup-input" v-model="editForm.nickname" placeholder="输入昵称" maxlength="20" />
          </view>
          <view class="popup-field">
            <text class="popup-field-label">签名</text>
            <input class="popup-input" v-model="editForm.bio" placeholder="一句话介绍自己" maxlength="60" />
          </view>
          <view class="popup-btns">
            <view class="popup-btn cancel" @click="cancelEdit">取消</view>
            <view class="popup-btn save" @click="saveProfile">保存</view>
          </view>
        </view>
      </u-popup>
    </view>
  </view>
</template>
<script setup>
import { ref, reactive, onMounted } from "vue"
import { onShow } from "@dcloudio/uni-app"
import { checkLogin } from "../../api/check"
import { getUserInfo, getUserPosts, getFollowCount, updateUserInfo, uploadAvatar, getLikedPosts } from "../../api/index"
import { imageUrl } from "../../api/request"
const userInfo = ref(null)
const posts = ref([])
const totalPosts = ref(0)
const followCount = ref({ following: 0, followers: 0 })
const showEditDialog = ref(false)
const editForm = reactive({ nickname: "", bio: "" })
const isLoggedIn = ref(false)
// 初始化加载
const loadData = async () => {
  const token = uni.getStorageSync("token")
  if (!token) {
    isLoggedIn.value = false
    return
  }
  isLoggedIn.value = true
  const info = uni.getStorageSync("userInfo")
  let userId = null
  if (info) {
    try { userId = JSON.parse(info).id } catch(e) {}
  }
  try {
    const [userRes, postRes, followRes] = await Promise.all([
      getUserInfo(),
      userId ? getUserPosts(userId, { page: 1, size: 20 }) : Promise.resolve(null),
      userId ? getFollowCount(userId) : Promise.resolve(null)
    ])
    if (userRes && userRes.code === 200) {
      userInfo.value = userRes.data
      editForm.nickname = userRes.data.nickname || ""
      editForm.bio = userRes.data.bio || ""
    }
    if (postRes && postRes.code === 200) {
      posts.value = postRes.data.records || []
      totalPosts.value = postRes.data.total || posts.value.length
      syncLikedStatus()
    }
    if (followRes && followRes.code === 200) {
      followCount.value = followRes.data
    }
  } catch(e) {
    console.error("加载数据失败", e)
  }
}
onMounted(() => { loadData() })
onShow(() => {
  // 每次显示页面时刷新数据（登录状态可能变化）
  if (isLoggedIn.value) loadData()
})

const syncLikedStatus = async () => {
  try {
    const likedRes = await getLikedPosts({ page: 1, size: 999 })
    if (likedRes.code === 200) {
      const likedList = likedRes.data.records || likedRes.data || []
      const likedIds = likedList.map(p => p.id || p.postId)
      posts.value.forEach(p => { p.isLiked = likedIds.includes(p.id) })
    }
  } catch(e) {}
}

// 导航
const goLogin = () => uni.navigateTo({ url: "/pages/login/login" })
const onTap = (item) => goDetail(item.id)
const goDetail = (id) => uni.navigateTo({ url: "/pages/detail/detail?id=" + id })
const goMyPosts = () => uni.navigateTo({ url: "/pages/my-posts/my-posts" })
const goLikedPosts = () => {
  if (!checkLogin()) return
  uni.navigateTo({ url: "/pages/liked-posts/liked-posts" })
}
const goFollowList = (tab) => {
  const id = userInfo.value?.id
  if (!id) return
  uni.navigateTo({ url: "/pages/follow-list/follow-list?userId=" + id + "&tab=" + tab })
}
// 头像上传
const changeAvatar = () => {
  uni.chooseImage({
    count: 1,
    sizeType: ["compressed"],
    sourceType: ["album", "camera"],
    success: async (res) => {
      const tempPath = res.tempFilePaths[0]
      try {
        uni.showLoading({ title: "上传中..." })
        const uploadRes = await uploadAvatar(tempPath)
        uni.hideLoading()
        if (uploadRes.code === 200) {
          userInfo.value.avatarUrl = uploadRes.data
          uni.showToast({ title: "头像已更新" })
        } else {
          uni.showToast({ title: uploadRes.message || "上传失败", icon: "none" })
        }
      } catch(e) {
        uni.hideLoading()
        uni.showToast({ title: "上传失败", icon: "none" })
      }
    }
  })
}
// 编辑资料
const cancelEdit = () => {
  showEditDialog.value = false
  editForm.nickname = userInfo.value?.nickname || ""
  editForm.bio = userInfo.value?.bio || ""
}
const saveProfile = async () => {
  if (!editForm.nickname.trim()) {
    uni.showToast({ title: "昵称不能为空", icon: "none" })
    return
  }
  try {
    const res = await updateUserInfo({ nickname: editForm.nickname.trim(), bio: editForm.bio.trim() })
    if (res.code === 200) {
      userInfo.value.nickname = editForm.nickname.trim()
      userInfo.value.bio = editForm.bio.trim()
      showEditDialog.value = false
      uni.showToast({ title: "保存成功" })
    }
  } catch(e) {}
}

const handleLogout = () => {
  uni.showModal({
    title: "提示",
    content: "确定退出登录吗？",
    success: (res) => {
      if (res.confirm) {
        uni.removeStorageSync("token")
        uni.removeStorageSync("userInfo")
        isLoggedIn.value = false
        userInfo.value = null
        posts.value = []
        followCount.value = { following: 0, followers: 0 }
        uni.showToast({ title: "已退出" })
      }
    }
  })
}
</script>
<style scoped>
.page {
  background: #f5f5f5;
  min-height: 100vh;
  padding-bottom: 40rpx;
}
/* ===== 登录提示 ===== */
.login-prompt { padding: 160rpx 40rpx; }
.login-card {
  background: #fff;
  border-radius: 24rpx;
  padding: 100rpx 40rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.06);
  transition: transform 0.2s;
}
.login-card:active { transform: scale(0.97); }
.login-avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #fce4ec, #f3e5f5);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 60rpx;
  margin-bottom: 24rpx;
}
.login-title { font-size: 34rpx; font-weight: 600; color: #333; }
.login-desc { font-size: 26rpx; color: #999; margin-top: 12rpx; }
/* ===== 用户头部 ===== */
.profile-header {
  background: linear-gradient(180deg, #fff 0%, #fafafa 100%);
  padding: 48rpx 30rpx 36rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  border-bottom: 1rpx solid #f0f0f0;
}
.avatar-wrap { position: relative; border-radius: 50%; }
.avatar-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,0.35);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.25s;
}
.avatar-wrap:active .avatar-overlay { opacity: 1; }
.avatar-camera { font-size: 36rpx; }
.avatar-hint { font-size: 20rpx; color: #fff; margin-top: 4rpx; }
.profile-name { font-size: 38rpx; font-weight: 700; color: #222; margin-top: 20rpx; }
.profile-bio { font-size: 26rpx; color: #999; margin-top: 8rpx; max-width: 80%; text-align: center; }
.profile-stats { display: flex; gap: 80rpx; margin-top: 28rpx; }
.stat-box { display: flex; flex-direction: column; align-items: center; cursor: pointer; }
.stat-num { font-size: 34rpx; font-weight: 700; color: #222; }
.stat-label { font-size: 24rpx; color: #999; margin-top: 6rpx; }
.profile-edit {
  margin-top: 28rpx;
  padding: 14rpx 52rpx;
  border: 1rpx solid #e0e0e0;
  border-radius: 40rpx;
  font-size: 26rpx;
  color: #666;
  background: #fff;
  transition: all 0.2s;
}
.profile-edit:active { background: #f5f5f5; border-color: #ccc; }
/* ===== 笔记列表 ===== */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28rpx 30rpx 12rpx;
}
.section-title { font-size: 30rpx; font-weight: 600; color: #333; }
.section-more {
  font-size: 26rpx;
  color: #999;
  display: flex;
  align-items: center;
  gap: 4rpx;
}
.section-more:active { color: #666; }
.arrow { font-size: 32rpx; font-weight: 300; }
.note-item {
  background: #fff;
  margin: 0 24rpx 16rpx;
  padding: 24rpx;
  border-radius: 18rpx;
  display: flex;
  gap: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
  transition: transform 0.2s;
}
.note-item:active { transform: scale(0.98); }
.note-thumb {
  width: 180rpx;
  height: 180rpx;
  border-radius: 14rpx;
  background: #f0f0f0;
  flex-shrink: 0;
}
.note-info { flex: 1; display: flex; flex-direction: column; justify-content: space-between; min-width: 0; }
.note-text {
  font-size: 26rpx;
  color: #333;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 3;
  overflow: hidden;
  word-break: break-all;
}
.note-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12rpx;
}
.note-meta { font-size: 28rpx; color: #bbb; margin-top: 8rpx; }
.note-meta.liked { color: #ff2442; }
/* ===== 功能菜单 ===== */
.menu-section {
  background: #fff;
  border-radius: 18rpx;
  margin: 28rpx 24rpx 0;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.04);
}
.menu-item {
  display: flex;
  align-items: center;
  padding: 30rpx 28rpx;
  border-bottom: 1rpx solid #f5f5f5;
  transition: background 0.15s;
}
.menu-item:last-child { border-bottom: none; }
.menu-item:active { background: #f8f8f8; }
.menu-icon { font-size: 32rpx; margin-right: 20rpx; width: 40rpx; text-align: center; }
.menu-icon-img {
  width: 36rpx;
  height: 36rpx;
  margin-right: 20rpx;
  flex-shrink: 0;
  display: block;
}
.menu-label { flex: 1; font-size: 28rpx; color: #333; }
.menu-arrow { font-size: 32rpx; color: #ccc; font-weight: 300; }
.logout-label { color: #ff2442; }
/* ===== 编辑弹窗 ===== */
.popup-box { padding: 48rpx 40rpx 40rpx; width: 580rpx; box-sizing: border-box; }
.popup-title { font-size: 34rpx; font-weight: 700; text-align: center; margin-bottom: 32rpx; color: #222; }
.popup-field { margin-bottom: 20rpx; }
.popup-field-label { font-size: 26rpx; color: #666; margin-bottom: 8rpx; display: block; }
.popup-input {
  width: 100%;
  height: 76rpx;
  background: #f5f5f5;
  border-radius: 14rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  box-sizing: border-box;
  color: #333;
}
.popup-btns { display: flex; gap: 16rpx; margin-top: 32rpx; }
.popup-btn {
  flex: 1;
  height: 76rpx;
  border-radius: 38rpx;
  font-size: 28rpx;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: opacity 0.15s;
}
.popup-btn:active { opacity: 0.8; }
.popup-btn.cancel { background: #f5f5f5; color: #666; }
.popup-btn.save { background: #ff2442; color: #fff; }
</style>


