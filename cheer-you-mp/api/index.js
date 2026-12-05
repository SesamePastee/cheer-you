import request, { BASE_URL } from './request'

// 用户
export const login = (data) => request('/cheeryou/user/login', { method: 'POST', data })
export const register = (data) => request('/cheeryou/user/register', { method: 'POST', data })
export const getUserInfo = () => request('/cheeryou/user/info')
export const updateUserInfo = (data) => request('/cheeryou/user/info', { method: 'PUT', data })
export const getUserById = (userId) => request('/cheeryou/user/' + userId)

// 动态
export const deletePost = (id) => request('/cheeryou/post/' + id, { method: 'DELETE' })
export const createPost = (data) => request('/cheeryou/post', { method: 'POST', data })
export const getSquare = (params) => request('/cheeryou/post/square', { data: params })
export const getFeed = (params) => request('/cheeryou/post/feed', { data: params })
export const getByCategory = (categoryId, params) => request('/cheeryou/post/category/' + categoryId, { data: params })
export const getUserPosts = (userId, params) => request('/cheeryou/post/user/' + userId, { data: params })
export const getPostDetail = (id) => request('/cheeryou/post/' + id)
export const uploadImage = (tempFilePath) => {
  return new Promise((resolve) => {
    const token = uni.getStorageSync('token')
    uni.uploadFile({
      url: BASE_URL + '/cheeryou/post/upload',
      filePath: tempFilePath,
      name: 'file',
      header: { Authorization: 'Bearer ' + token },
      success: (res) => {
        resolve(JSON.parse(res.data))
      }
    })
  })
}

// 评论
export const createComment = (data) => request('/cheeryou/comment', { method: 'POST', data })
export const getComments = (postId) => request('/cheeryou/comment/post/' + postId)
export const deleteComment = (id) => request('/cheeryou/comment/' + id, { method: 'DELETE' })

// 点赞
export const toggleLike = (targetId, targetType) => request('/cheeryou/like/toggle', { method: 'POST', data: { targetId, targetType } })

// 关注
export const follow = (userId) => request('/cheeryou/follow/' + userId, { method: 'POST' })
export const unfollow = (userId) => request('/cheeryou/follow/' + userId, { method: 'DELETE' })
export const getFollowStatus = (userId) => request('/cheeryou/follow/status/' + userId)
export const getFollowCount = (userId) => request('/cheeryou/follow/count/' + userId)
export const getFollowers = (userId) => request('/cheeryou/follow/followers/' + userId)
export const getFollowingList = (userId) => request('/cheeryou/follow/following/' + userId)

// 分类
export const getCategories = () => request('/cheeryou/category')

// 通知
export const getNotifications = (params) => request('/cheeryou/notification', { data: params })
export const getUnreadCount = () => request('/cheeryou/notification/unread-count')
export const readAllNotifications = () => request('/cheeryou/notification/read-all', { method: 'PUT' })

// 私聊
export const getConversations = () => request('/cheeryou/chat/conversations')
export const getConversation = (otherUserId, params) => request('/cheeryou/chat/conversation/' + otherUserId, { data: params })
export const sendMessage = (data) => request('/cheeryou/chat/send', { method: 'POST', data })
export const uploadAvatar = (tempFilePath) => {
  return new Promise((resolve) => {
    const token = uni.getStorageSync("token")
    uni.uploadFile({
      url: BASE_URL + "/cheeryou/user/avatar",
      filePath: tempFilePath,
      name: "file",
      header: { Authorization: "Bearer " + token },
      success: (res) => { resolve(JSON.parse(res.data)) }
    })
  })
}

export const getLikedPosts = (params) => request('/cheeryou/like/liked-posts', { data: params })
export const getChatUnreadCount = () => request('/cheeryou/chat/unread-count')