<template>


  <view class="page">


    <view class="chat-header">
      <view class="header-avatar-wrapper">
      <image v-if="otherAvatar" :src="otherAvatar" class="header-avatar" mode="aspectFill"></image>
      <view v-else class="header-avatar-placeholder"></view>
      <view class="header-dot" v-if="newMsgDot"></view>
    </view>
    </view>
    <scroll-view class="msg-list" scroll-y="true" :scroll-into-view="scrollToId" scroll-with-animation="true" enable-flex="true">

      <view v-for="(msg, idx) in messages" :key="msg.id" :id="'msg-' + msg.id">


        <view class="msg-time" v-if="showTime(idx)">{{ formatTime(msg.createdAt) }}</view>


        <view v-if="msg.fromUserId === myId" class="msg-row mine">
          <view v-if="isImageContent(msg.content)" class="msg-bubble msg-img-bubble">
            <image :src="imageUrl(msg.content)" mode="aspectFill" class="chat-img" @tap="previewChatImage(msg.content)"></image>
          </view>
          <view v-else class="msg-bubble">{{ msg.content }}</view>


        </view>


        <view v-else class="msg-row">
          <view v-if="isImageContent(msg.content)" class="msg-bubble msg-img-bubble">
            <image :src="imageUrl(msg.content)" mode="aspectFill" class="chat-img" @tap="previewChatImage(msg.content)"></image>
          </view>
          <view v-else class="msg-bubble">{{ msg.content }}</view>
        </view>


        </view>


      <view style="height:20rpx"></view>


    </scroll-view>


    <view class="bottom-bar">

      <image src="/static/相册.png" class="img-btn" @click="pickImage" mode="aspectFit"></image>


      <input class="msg-input" v-model="text" placeholder="输入消息..." confirm-type="send" @confirm="send" />


      <view class="send-btn" @click="send">发送</view>


    </view>


  </view>


</template>



<script setup>


import { ref, nextTick } from "vue"


import { onShow, onHide } from "@dcloudio/uni-app"


import { getConversation, sendMessage, getUserById, uploadImage } from "../../api/index"


import { imageUrl } from "../../api/request"



// Detect if a message content is an image URL
const isImageContent = (content) => {
  if (!content) return false
  if (content.startsWith("http://") || content.startsWith("https://") || content.startsWith("/uploads/")) {
    const imgExts = [".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp", ".svg"]
    const lower = content.toLowerCase()
    return imgExts.some(ext => lower.includes(ext))
  }
  return false
}



const messages = ref([])


const text = ref("")


const scrollToId = ref("")


const myId = ref(0)


const myAvatar = ref("")


const otherUserId = ref(0)


const otherAvatar = ref("")


const newMsgDot = ref(false)



const init = async () => {


  const pages = getCurrentPages()


  const page = pages[pages.length - 1]


  otherUserId.value = parseInt(page.options.userId)


  const nickname = (page.options.nickname && page.options.nickname != 'undefined') ? decodeURIComponent(page.options.nickname) : ''


  uni.setNavigationBarTitle({ title: nickname })



  if (!myId.value) {


    const info = uni.getStorageSync("userInfo")


    if (info) {


      try {


        const u = JSON.parse(info)


        myId.value = u.id


        myAvatar.value = imageUrl(u.avatarUrl)


      } catch(e) {}


    }


    const userRes = await getUserById(otherUserId.value)


    if (userRes.code === 200 && userRes.data) {


      otherAvatar.value = imageUrl(userRes.data.avatarUrl)


    }


  }


  fetchMessages()


}



let pollTimer = null



onShow(() => {


  init()


  // Poll for new messages every 3 seconds


  if (pollTimer) clearInterval(pollTimer)


  pollTimer = setInterval(() => {


    if (otherUserId.value) fetchMessages()


  }, 3000)


})



onHide(() => {


  if (pollTimer) {


    clearInterval(pollTimer)


    pollTimer = null


  }


})



const fetchMessages = async () => {


  const oldLen = messages.value.length


  const res = await getConversation(otherUserId.value, { page: 1, size: 100 })


  if (res.code === 200) {


    messages.value = res.data.records || []


    // Show red dot when new messages arrive from the other user
    if (oldLen > 0 && messages.value.length > oldLen) {
      const last = messages.value[messages.value.length - 1]
      if (last && Number(last.fromUserId) === Number(otherUserId.value)) {
        newMsgDot.value = true
      }
    }


    scrollToBottom()


  }


}



const scrollToBottom = () => {


  nextTick(() => {


    const last = messages.value[messages.value.length - 1]


    if (last) scrollToId.value = "msg-" + last.id


  })


}



const send = async () => {


  if (!text.value.trim()) return


  const content = text.value


  text.value = ""
  newMsgDot.value = false


  // Show message immediately in UI


  const tempMsg = { id: Date.now(), fromUserId: myId.value, toUserId: otherUserId.value, content, createdAt: new Date().toISOString() }


  messages.value.push(tempMsg)


  scrollToBottom()


  try {


    await sendMessage({ toUserId: otherUserId.value, content })


    fetchMessages()


  } catch (e) {


    fetchMessages()


  }


}



const showTime = (idx) => {


  if (idx === 0) return true


  const prev = messages.value[idx - 1]


  const curr = messages.value[idx]


  if (!prev || !curr || !prev.createdAt || !curr.createdAt) return false


  const t1 = new Date(prev.createdAt).getTime()


  const t2 = new Date(curr.createdAt).getTime()


  return (t2 - t1) > 300000


}



const pickImage = () => {

  uni.chooseImage({

    count: 1,

    sizeType: ["compressed"],

    sourceType: ["album", "camera"],

    success: async (res) => {

      const tempPath = res.tempFilePaths[0]

      uni.showLoading({ title: "上传中..." })

      try {

        const uploadRes = await uploadImage(tempPath)

        uni.hideLoading()

        const imgUrl = uploadRes.data || uploadRes.url || ""

        if (!imgUrl) {

          uni.showToast({ title: "上传失败", icon: "none" })

          return

        }

        await sendMessage({ toUserId: otherUserId.value, content: imgUrl, type: "image" })

        fetchMessages()

      } catch(e) {

        uni.hideLoading()

        uni.showToast({ title: "上传失败", icon: "none" })

      }

    }

  })

}



const previewChatImage = (url) => {

  uni.previewImage({ urls: [imageUrl(url)], current: 0 })

}



const formatTime = (t) => {
  if (!t) return ""
  const d = new Date(t)
  const pad = n => String(n).padStart(2, "0")
  return pad(d.getHours()) + ":" + pad(d.getMinutes())
}
</script>



<style scoped>


.page { display: flex; flex-direction: column; height: 100vh; overflow: hidden; }
.chat-header { display: flex; align-items: center; gap: 16rpx; padding: 16rpx 24rpx; background: #fff; border-bottom: 1rpx solid #eee; }
.header-avatar-wrapper { position: relative; display: inline-flex; }
.header-avatar, .header-avatar-placeholder { width: 56rpx; height: 56rpx; border-radius: 50%; flex-shrink: 0; background: #e8e8e8; }
.header-dot { position: absolute; top: 0; right: 0; width: 16rpx; height: 16rpx; background: #ff2442; border-radius: 50%; border: 2rpx solid #fff; }

.msg-list { flex: 1; height: 0; padding: 20rpx 24rpx; background: #f5f5f5; }


.msg-time { text-align: center; font-size: 22rpx; color: #c0c0c0; margin: 16rpx 0 8rpx; }


.msg-row { margin-bottom: 20rpx; display: flex; align-items: flex-start; }


.msg-row .avatar, .msg-row .avatar-placeholder { margin: 0 12rpx; }


.msg-row.mine { justify-content: flex-end; padding-right: 24rpx; }


.avatar, .avatar-placeholder { width: 64rpx; height: 64rpx; border-radius: 50%; flex-shrink: 0; background: #e8e8e8; display: none; }


.msg-bubble { max-width: 70%; padding: 20rpx 24rpx; font-size: 28rpx; line-height: 1.6; word-break: break-word; }


.msg-row .msg-bubble { background: #fff; color: #333; border-radius: 4rpx 20rpx 20rpx 20rpx; box-shadow: 0 2rpx 6rpx rgba(0,0,0,0.04); }


.msg-row.mine .msg-bubble { background: linear-gradient(135deg, #ff2442, #ff6b81); color: #fff; border-radius: 20rpx 4rpx 20rpx 20rpx; box-shadow: 0 2rpx 8rpx rgba(255,36,66,0.2); }


.bottom-bar { display: flex; align-items: center; gap: 16rpx; padding: 16rpx 24rpx; padding-bottom: calc(16rpx + env(safe-area-inset-bottom)); background: #fff; border-top: 1rpx solid #eee; }


.msg-input { flex: 1; height: 72rpx; background: #f5f5f5; border-radius: 36rpx; padding: 0 28rpx; font-size: 28rpx; }


.send-btn { color: #ff2442; font-size: 30rpx; font-weight: 600; padding: 8rpx 16rpx; }


.send-btn:active { opacity: 0.7; }

.img-btn { width: 44rpx; height: 44rpx; padding: 4rpx; flex-shrink: 0; }

.img-btn:active { opacity: 0.6; }

.msg-img-bubble { padding: 8rpx; background: transparent !important; box-shadow: none !important; }

.mine .msg-img-bubble { background: transparent !important; }

.chat-img { width: 240rpx; height: 240rpx; border-radius: 12rpx; display: block; }


</style>
