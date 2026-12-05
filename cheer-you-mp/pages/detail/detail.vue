﻿<template>

  <view class="container">

    <!-- 笔记卡片 -->

    <view class="note-card">

      <!-- 用户信息 -->

      <view class="note-header" :class="{ clickable: !post.isAnonymous }" @click="post.isAnonymous ? null : goUser(post.userId)">

        <block v-if="!post.isAnonymous">

          <image :src="imageUrl(post.avatarUrl) || getAnonAvatar(post.id)" mode="aspectFill" class="header-avatar"></image>

          <view class="note-user">

            <text class="note-nickname">{{ post.nickname }}</text>

            <text class="note-time">{{ formatTime(post.createdAt) }}</text>

          </view>

        </block>

        <block v-else>

          <image class="header-avatar" :src="getAnonAvatar(post.id)" mode="aspectFill"></image>

          <view class="note-user">

            <text class="note-nickname">{{ getAnonName(post.id) }}</text>

            <text class="note-time">{{ formatTime(post.createdAt) }}</text>

          </view>

        </block>

      </view>

      <!-- 内容 -->

      <view class="note-content">{{ post.content }}</view>

      <!-- 图片 -->

      <scroll-view scroll-x class="img-scroll" v-if="post.imageList && post.imageList.length > 0" enable-flex>

        <image v-for="(img, idx) in post.imageList" :key="idx" :src="imageUrl(img)" mode="aspectFill" class="detail-img" @tap="previewImages(idx)" />

      </scroll-view>

      <!-- 标签 -->

      <view class="note-tags" v-if="post.tagList && post.tagList.length > 0">

        <text class="tag" v-for="tag in post.tagList" :key="tag">#{{ tag }}</text>

      </view>

      <!-- 操作栏 -->

      <view class="note-actions">

        <view class="action-btn" @click="handleLike">

          <text class="action-icon" :class="{ liked: post.isLiked }">{{ post.isLiked ? "♥" : "♡" }}</text>

          <text class="action-num" :class="{ liked: post.isLiked }">{{ post.likeCount || "" }}</text>

        </view>

        <view class="action-btn">

          <text class="action-icon">💬</text>

          <text class="action-num">{{ post.commentCount || "" }}</text>

        </view>

        <view class="action-spacer"></view>

        <view class="action-btn" v-if="post.userId === Number(currentUserId)" @click="handleDeletePost">

          <text class="action-icon delete-icon">🗑</text>

        </view>

      </view>

    </view>

    <!-- 评论区标题 -->

    <view class="comment-header">

      <text class="comment-title">评论 {{ post.commentCount || 0 }}</text>

    </view>

    <!-- 评论列表 -->

    <view class="comment-section">

      <view v-for="c in comments" :key="c.id" class="comment-item">

        <image v-if="post.isAnonymous" class="comment-avatar-img" :src="getAnonAvatar(post.id + '-' + c.userId)" mode="aspectFill"></image>

        <image v-else-if="c.avatarUrl" class="comment-avatar-img" :src="imageUrl(c.avatarUrl)" mode="aspectFill" @click="goUser(c.userId)"></image>

        <view v-else class="comment-avatar" @click="goUser(c.userId)">{{ c.nickname ? c.nickname.charAt(0) : "?" }}</view>

        <view class="comment-body">

          <text class="comment-user" @click="!post.isAnonymous && goUser(c.userId)">{{ post.isAnonymous ? getPostAnonName(c.userId) : c.nickname }}</text>

          <view class="comment-text">{{ c.content }}</view>

          <view class="comment-actions">

            <text class="comment-time">{{ formatTime(c.createdAt) }}</text>

            <text class="comment-reply" @click="replyTo = c.id">回复</text>

            <text class="comment-delete" v-if="c.userId === Number(currentUserId) || post.userId === Number(currentUserId)" @click="handleDeleteComment(c.id)">删除</text>
          </view>

          <view v-for="r in c.replies || []" :key="r.id" class="reply-item">

            <text class="reply-user">{{ post.isAnonymous ? getPostAnonName(r.userId) : r.nickname }}</text>

            <text class="reply-text">: {{ r.content }}</text>

            <text class="reply-delete" v-if="r.userId === Number(currentUserId) || post.userId === Number(currentUserId)" @click="handleDeleteComment(r.id)">删除</text>

          </view>
        </view>

      </view>


    </view>

    <!-- 底部输入 -->

    <view class="bottom-input-bar">

      <view class="input-area">

        <view class="reply-indicator" v-if="replyTo" @click="replyTo = null">

          <text class="reply-hint">回复 @{{ getReplyName(replyTo) }}</text>

          <text class="reply-cancel">取消</text>

        </view>

        <input class="comment-input" v-model="commentText" :placeholder="replyTo ? '回复...' : '说点什么..'" confirm-type="send" @confirm="submitComment" />

      </view>

      <view class="send-btn" @click="submitComment">发送</view>

    </view>

  </view>

</template>

<script setup>

import { ref, onMounted } from "vue"

import { checkLogin } from "../../api/check"

import { getPostDetail, getComments, createComment, toggleLike, deletePost, deleteComment } from "../../api/index"

import { imageUrl, formatTime, getAnonAvatar } from "../../api/request"

const post = ref({})

const comments = ref([])

const commentText = ref("")

const replyTo = ref(null)

const id = ref(0)

const currentUserId = ref(0)

onMounted(() => {

  const infoStr = uni.getStorageSync("userInfo")



  try { currentUserId.value = infoStr ? JSON.parse(infoStr).id || 0 : 0 } catch(e) {}



})

onMounted(async () => {

  const pages = getCurrentPages()

  const cur = pages[pages.length - 1]

  if (cur && cur.options && cur.options.id) {

    id.value = Number(cur.options.id)

    await fetchData()

  }

})

const fetchData = async () => {

  try {

    const res = await getPostDetail(id.value)

    if (res.code === 200) {

      post.value = res.data

      syncLikedStatus()

    }

    const cmtRes = await getComments(id.value)

    if (cmtRes.code === 200) comments.value = cmtRes.data || []

  } catch(e) {}

}



const syncLikedStatus = async () => {

  let likedIds = uni.getStorageSync("likedPostIds")

  if (typeof likedIds === "string") {

    try { likedIds = JSON.parse(likedIds) } catch(e) { likedIds = [] }

  }

  if (Array.isArray(likedIds)) {

    post.value.isLiked = likedIds.includes(post.value.id)

    return

  }

  try {

    const likedRes = await getLikedPosts({ page: 1, size: 999 })

    if (likedRes.code === 200) {

      const likedList = likedRes.data.records || likedRes.data || []

      const ids = likedList.map(p => p.id || p.postId)

      post.value.isLiked = ids.includes(post.value.id)

    }

  } catch(e) {}

}





const handleLike = async () => {

  if (!checkLogin()) return

  try {

    await toggleLike(id.value, 'post')

    post.value.isLiked = !post.value.isLiked

    post.value.likeCount += post.value.isLiked ? 1 : -1

    let likedIds = uni.getStorageSync("likedPostIds") || []

    if (typeof likedIds === "string") {

      try { likedIds = JSON.parse(likedIds) } catch(e) { likedIds = [] }

    }

    if (!Array.isArray(likedIds)) likedIds = []

    if (post.value.isLiked) {

      if (!likedIds.includes(post.value.id)) likedIds.push(post.value.id)

    } else {

      const idx = likedIds.indexOf(post.value.id)

      if (idx > -1) likedIds.splice(idx, 1)

    }

    uni.setStorageSync("likedPostIds", JSON.stringify(likedIds))

  } catch(e) {}

}



const handleDeletePost = () => {

  uni.showModal({

    title: "提示",

    content: "确定删除这条笔记吗？",

    success: async (res) => {

      if (res.confirm) {

        try {

          await deletePost(post.value.id)

          uni.showToast({ title: "已删除" })

          setTimeout(() => uni.navigateBack(), 500)

        } catch(e) {}

      }

    }

  })

}



const submitComment = async () => {

  if (!commentText.value || !checkLogin()) return

  await createComment({ postId: id.value, parentId: replyTo.value, content: commentText.value })

  commentText.value = ""; replyTo.value = null; fetchData()

}

const handleDeleteComment = (id) => {
  uni.showModal({
    title: '提示',
    content: '确定删除该评论吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await deleteComment(id)
          uni.showToast({ title: '已删除' })
          fetchData()
        } catch(e) {}
      }
    }
  })
}

const previewImages = (idx) => uni.previewImage({ urls: (post.value.imageList || []).map(url => imageUrl(url)), current: idx })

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

const getReplyName = (replyToId) => {
  if (!replyToId) return ''
  for (const c of comments.value) {
    if (c.id === replyToId) return post.value.isAnonymous ? getPostAnonName(c.userId) : c.nickname || '用户'
    for (const r of c.replies || []) {
      if (r.id === replyToId) return post.value.isAnonymous ? getPostAnonName(r.userId) : r.nickname || '用户'
    }
  }
  return '用户'
}

const getPostAnonName = (userId) => {
  const seed = String(post.value.id) + '-' + String(userId)
  const chars = 'abcdefghijklmnopqrstuvwxyz0123456789'
  let result = '柚子'
  for (let i = 0; i < 4; i++) {
    const idx = (seed.charCodeAt(i % seed.length) + i * 7) % chars.length
    result += chars[idx]
  }
  return result
}

const goUser = (userId) => uni.navigateTo({ url: "/pages/user/user?id=" + userId })

</script>

<style scoped>

.container { padding-bottom: 120rpx; background: #fafafa; }

/* 笔记卡片 */

.note-card { background: #fff; padding: 28rpx; margin-bottom: 16rpx; }

.note-header { display: flex; align-items: center; margin-bottom: 20rpx; }

.note-header.clickable { }

.note-user { margin-left: 14rpx; flex: 1; }

.note-nickname { font-size: 26rpx; font-weight: 600; color: #222; display: block; }

.note-time { font-size: 20rpx; color: #c0c0c0; margin-top: 2rpx; display: block; }

.anon-badge { width: 48rpx; height: 48rpx; border-radius: 50%; background: #f0f0f0; color: #999; font-size: 22rpx; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }

.header-avatar { width: 48rpx; height: 48rpx; border-radius: 50%; flex-shrink: 0; background: #f0f0f0; }

.note-content { font-size: 28rpx; line-height: 1.8; color: #333; margin-bottom: 20rpx; }

.img-scroll { display: flex; gap: 8rpx; margin-bottom: 16rpx; white-space: nowrap; overflow-x: auto; }

.detail-img { width: 400rpx; height: 400rpx; border-radius: 12rpx; background: #f5f5f5; display: inline-block; flex-shrink: 0; }

.note-tags { display: flex; flex-wrap: wrap; gap: 8rpx; margin-bottom: 16rpx; }

.tag { color: #ff2442; font-size: 22rpx; background: #fff5f7; padding: 4rpx 14rpx; border-radius: 6rpx; }

/* 操作栏 */

.note-actions { display: flex; align-items: center; gap: 32rpx; padding-top: 16rpx; border-top: 1rpx solid #f5f5f5; }

.action-btn { display: flex; align-items: center; gap: 6rpx; }

.action-icon { font-size: 36rpx; }

.action-icon.liked { color: #ff2442; }

.action-num { font-size: 24rpx; color: #999; }

.action-num.liked { color: #ff2442; }

.delete-icon { font-size: 32rpx; }

.action-spacer { flex: 1; }

/* 评论 */

.comment-header { padding: 20rpx 28rpx 0; background: #fff; }

.comment-title { font-size: 28rpx; font-weight: 600; color: #333; padding-bottom: 16rpx; border-bottom: 1rpx solid #f0f0f0; }

.comment-section { background: #fff; padding: 0 28rpx 20rpx; }

.comment-item { display: flex; padding: 20rpx 0; border-bottom: 1rpx solid #f5f5f5; }

.comment-item:last-child { border-bottom: none; }

.comment-avatar { width: 48rpx; height: 48rpx; border-radius: 50%; background: linear-gradient(135deg, #ff6b81, #ff2442); color: #fff; font-size: 22rpx; display: flex; align-items: center; justify-content: center; flex-shrink: 0; margin-right: 14rpx; }

.comment-avatar-img {

  width: 48rpx;

  height: 48rpx;

  border-radius: 50%;

  flex-shrink: 0;

  margin-right: 14rpx;

  background: #f0f0f0;

}

.comment-body { flex: 1; }

.comment-user { font-size: 24rpx; font-weight: 600; color: #666; display: block; margin-bottom: 4rpx; }

.comment-text { font-size: 28rpx; color: #333; line-height: 1.6; }

.comment-actions { display: flex; gap: 20rpx; margin-top: 8rpx; }

.comment-time { font-size: 22rpx; color: #c0c0c0; }

.comment-reply { font-size: 22rpx; color: #999; }

.comment-delete { font-size: 22rpx; color: #c0c0c0; margin-left: auto; }

.reply-item { margin-top: 10rpx; padding: 12rpx 14rpx; background: #f8f8f8; border-radius: 8rpx; display: flex; align-items: center; gap: 8rpx; }

.reply-user { font-size: 24rpx; font-weight: 600; color: #666; }

.reply-text { font-size: 26rpx; color: #333; }
.reply-delete { font-size: 22rpx; color: #c0c0c0; margin-left: auto; }

.no-comment { text-align: center; padding: 40rpx 0; font-size: 26rpx; color: #ccc; }

/* 底部输入 */

.bottom-input-bar {

  position: fixed; bottom: 0; left: 0; right: 0; background: #fff;

  padding: 16rpx 20rpx; padding-bottom: calc(16rpx + env(safe-area-inset-bottom));

  display: flex; align-items: center; gap: 16rpx; border-top: 1rpx solid #eee;

}

.input-area { flex: 1; }

.reply-indicator { display: flex; align-items: center; justify-content: space-between; padding: 0 24rpx 8rpx; }

.reply-hint { font-size: 22rpx; color: #ff2442; }

.reply-cancel { font-size: 22rpx; color: #999; padding: 4rpx 8rpx; }

.comment-input { width: 100%; height: 64rpx; background: #f5f5f5; border-radius: 32rpx; padding: 0 24rpx; font-size: 26rpx; box-sizing: border-box; }

.send-btn { color: #ff2442; font-size: 28rpx; font-weight: 500; flex-shrink: 0; padding: 8rpx 12rpx; }

</style>

