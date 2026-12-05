<template>
  <view class="page">
    <view class="content-scroll">
      <view class="form-section">
        <view class="section-header">
          <text class="form-label">板块</text>
          <text class="required">*</text>
        </view>
        <view class="category-selector" @click="showCategory = true">
          <text :class="['category-text', { placeholder: !selectedCat }]">{{ selectedCat || "请选择板块" }}</text>
          <text class="arrow">›</text>
        </view>
      </view>
      <view class="form-section">
        <textarea v-model="contentText" placeholder="分享你的校园生活..." maxlength="2000" class="content-area"></textarea>
        <view class="count">{{ contentText.length }}/2000</view>
      </view>
      <view class="form-section">
        <text class="form-label">图片</text>
        <view class="image-list">
          <view v-for="(img, idx) in images" :key="idx" class="img-wrapper">
            <image :src="imageUrl(img)" mode="aspectFill" class="preview-img"></image>
            <view class="img-remove" @click="removeImage(idx)">
              <text class="remove-icon">✕</text>
            </view>
          </view>
          <view class="add-image" @click="chooseImage" v-if="images.length < 9">
            <text class="add-icon">+</text>
            <text class="add-text">上传图片</text>
          </view>
        </view>
      </view>
      <view class="form-section">
        <text class="form-label">标签</text>
        <view class="tags-wrap">
          <input v-model="tags" placeholder="用逗号分隔，如：美食，校园" class="form-input" />
        </view>
        <view class="tag-options">
          <text class="tag-option" v-for="t in commonTags" :key="t" :class="{ selected: selectedTags.includes(t) }" @click="toggleTag(t)">{{ t }}</text>
        </view>
      </view>
    </view>
    <view class="bottom-bar">
      <view class="publish-btn" @click="handlePublish">
        <text class="btn-text">发布笔记</text>
      </view>
    </view>
    <u-action-sheet :show="showCategory" :actions="catList" @close="showCategory = false" @select="selectCat" />
  </view>
</template>

<script setup>
import { ref, onMounted } from "vue"
import { getCategories, createPost, uploadImage } from "../../api/index"
import { BASE_URL, imageUrl, getRandomAvatar } from "../../api/request"
import { checkLogin } from "../../api/check"

const contentText = ref("")
const images = ref([])
const tags = ref("")
const uploading = ref(false)
const showCategory = ref(false)
const catList = ref([])
const selectedCat = ref("")
const selectedCatId = ref(null)
const isTreeHole = ref(false)

const selectCat = (e) => {
  selectedCat.value = e.name
  selectedCatId.value = e.id
  isTreeHole.value = e.name === "树洞"
  showCategory.value = false
}

const removeImage = (idx) => {
  images.value.splice(idx, 1)
}

const chooseImage = () => {
  if (uploading.value) return
  if (!checkLogin()) return
  uni.chooseImage({
    count: 9 - images.value.length,
    success: (res) => uploadImages(res.tempFilePaths),
    fail: (err) => {
      if (String(err).indexOf("cancel") === -1) {
        uni.showToast({ title: "选择图片失败", icon: "none" })
      }
    }
  })
}

const commonTags = ["美食", "校园", "学习", "生活", "旅行", "摄影", "运动", "音乐", "电影", "读书", "穿搭", "美妆", "游戏", "动漫", "宠物", "恋爱", "情感", "吐槽", "分享", "求助"]
const selectedTags = ref([])

const toggleTag = (tag) => {
  const idx = selectedTags.value.indexOf(tag)
  if (idx >= 0) {
    selectedTags.value.splice(idx, 1)
  } else {
    selectedTags.value.push(tag)
  }
  tags.value = selectedTags.value.join("，")
}
const uploadImages = async (paths) => {
  const remaining = 9 - images.value.length
  if (remaining <= 0) { uni.showToast({ title: "最多上传9张图片", icon: "none" }); return }
  paths = paths.slice(0, remaining)
  uploading.value = true
  uni.showLoading({ title: "上传中..." })
  for (const path of paths) {
    try {
      const result = await uploadImage(path)
      if (result.code === 200) {
        images.value.push(result.data)
      } else {
        uni.showToast({ title: result.message || "上传失败", icon: "none" })
      }
    } catch (e) {
      uni.showToast({ title: "图片上传失败", icon: "none" })
    }
  }
  uni.hideLoading()
  uploading.value = false
}

const handlePublish = async () => {
  if (!checkLogin()) return
  if (!selectedCatId.value) {
    uni.showToast({ title: "请选择板块", icon: "none" })
    return
  }
  if (!contentText.value.trim()) {
    uni.showToast({ title: "请输入内容", icon: "none" })
    return
  }
  uni.showLoading({ title: "发布中..." })
  try {
    const postData = {
      categoryId: selectedCatId.value,
      content: contentText.value,
      images: images.value.map(u => u.replace(BASE_URL, "")).join(","),
      tags: tags.value,
      isAnonymous: isTreeHole.value ? 1 : 0
    }
    if (isTreeHole.value) {
      postData.avatarUrl = getRandomAvatar()
    }
    await createPost(postData)
    uni.hideLoading()
    uni.showToast({ title: "发布成功" })
    setTimeout(() => uni.switchTab({ url: "/pages/index/index" }), 1000)
  } catch (e) {
    uni.hideLoading()
  }
}

onMounted(async () => {
  const res = await getCategories()
  if (res.code === 200) {
    catList.value = res.data.map(c => ({ id: c.id, name: c.name }))
  } else {
    uni.showToast({ title: "获取板块失败", icon: "none" })
  }
})
</script>

<style scoped>
.page { background: #f5f5f5; min-height: 100vh; display: flex; flex-direction: column; }
.content-scroll { flex: 1; padding: 16rpx 0 140rpx; overflow-y: auto; }
.form-section { background: #fff; padding: 24rpx 32rpx; margin-bottom: 12rpx; }
.section-header { display: flex; align-items: center; gap: 4rpx; margin-bottom: 16rpx; }
.form-label { font-size: 28rpx; font-weight: 600; color: #222; }
.required { color: #ff2442; font-size: 28rpx; }
.category-selector { display: flex; align-items: center; justify-content: space-between; padding: 24rpx 28rpx; background: #f7f8fa; border-radius: 16rpx; }
.category-text { font-size: 28rpx; color: #333; }
.category-text.placeholder { color: #c0c0c0; }
.arrow { color: #c0c0c0; font-size: 32rpx; font-weight: 300; }
.content-area { width: 100%; height: 300rpx; font-size: 28rpx; line-height: 1.8; background: #f7f8fa; border-radius: 16rpx; padding: 24rpx; box-sizing: border-box; border: none; resize: none; }
.count { text-align: right; font-size: 24rpx; color: #c0c0c0; margin-top: 8rpx; }
.image-list { display: flex; flex-wrap: wrap; gap: 12rpx; }
.img-wrapper { width: 160rpx; height: 160rpx; border-radius: 16rpx; overflow: hidden; position: relative; background: #f0f0f0; }
.preview-img { width: 100%; height: 100%; }
.img-remove { position: absolute; top: 0; right: 0; width: 44rpx; height: 44rpx; background: rgba(0,0,0,0.45); border-radius: 0 12rpx 0 12rpx; display: flex; align-items: center; justify-content: center; }
.remove-icon { color: #fff; font-size: 22rpx; }
.add-image { width: 160rpx; height: 160rpx; border-radius: 16rpx; border: 2rpx dashed #e0e0e0; display: flex; flex-direction: column; align-items: center; justify-content: center; background: #fafafa; }
.add-icon { font-size: 44rpx; color: #ccc; line-height: 1; }
.add-text { font-size: 22rpx; color: #ccc; margin-top: 8rpx; }

.tag-options { display: flex; flex-wrap: wrap; gap: 12rpx; padding: 16rpx 0 0; }
.tag-option { font-size: 24rpx; color: #666; background: #f0f0f0; padding: 8rpx 20rpx; border-radius: 24rpx; transition: all 0.2s; }
.tag-option.selected { color: #fff; background: #ff2442; }
.tag-option:active { opacity: 0.7; }
.tags-wrap { background: #f7f8fa; border-radius: 16rpx; padding: 0 24rpx; }
.form-input { width: 100%; height: 80rpx; font-size: 28rpx; border: none; background: transparent; box-sizing: border-box; }
.bottom-bar { position: fixed; left: 0; right: 0; bottom: 0; padding: 16rpx 32rpx 32rpx; background: #fff; box-shadow: 0 -2rpx 12rpx rgba(0,0,0,0.06); z-index: 100; }
.publish-btn { height: 96rpx; background: linear-gradient(135deg, #ff2442, #ff6b81); border-radius: 48rpx; display: flex; align-items: center; justify-content: center; box-shadow: 0 4rpx 16rpx rgba(255,36,66,0.3); }
.publish-btn:active { opacity: 0.85; }
.btn-text { color: #fff; font-size: 32rpx; font-weight: 600; letter-spacing: 2rpx; }
</style>

