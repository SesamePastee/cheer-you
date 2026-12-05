import request from "./request"

export const login = (data) => request.post("/cheeryou/user/login", data)
export const getDashboard = () => request.get("/cheeryou/admin/dashboard")
export const getUsers = (params) => request.get("/cheeryou/admin/users", { params })
export const updateUserStatus = (id, status) =>
  request.put(`/cheeryou/admin/users/${id}/status?status=${status}`)
export const getPosts = (params) => request.get("/cheeryou/admin/posts", { params })
export const updatePostStatus = (id, status) => request.put(`/cheeryou/admin/posts/${id}/status?status=${status}`)
export const getComments = (params) => request.get("/cheeryou/admin/comments", { params })
export const updateCommentStatus = (id, status) => request.put(`/cheeryou/admin/comments/${id}/status?status=${status}`)
export const getCategories = () => request.get("/cheeryou/admin/categories")
export const createCategory = (data) => request.post("/cheeryou/admin/categories", data)
export const updateCategory = (id, data) => request.put(`/cheeryou/admin/categories/${id}`, data)
export const deleteCategory = (id) => request.delete(`/cheeryou/admin/categories/${id}`)
