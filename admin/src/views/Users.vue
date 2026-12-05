<template>
  <div class="page-container">
    <el-card class="page-card" shadow="never" body-style="padding:0">
      <div class="page-toolbar">
        <div class="page-title">
          <div class="title-icon"><el-icon size="18"><User /></el-icon></div>
          <span>用户管理</span>
        </div>
        <el-input v-model="search" placeholder="搜索手机号/昵称" clearable style="width:220px" prefix-icon="Search" class="search-input" @input="fetchUsers" />
      </div>
      <el-table :data="users" v-loading="loading" style="width:100%" stripe :header-cell-style="{background:'#fafafa',color:'#555',fontWeight:600}">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="phone" label="手机号" width="150" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="role" label="角色" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.role === 'admin' ? 'danger' : 'info'" size="small" effect="plain">
              {{ row.role === 'admin' ? '管理员' : '用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small" effect="plain" :class="row.status === 1 ? 'tag-active' : 'tag-inactive'">
              {{ row.status === 1 ? "正常" : "封禁" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="180" />
        <el-table-column label="操作" width="110" align="center">
          <template #default="{ row }">
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              size="small"
              plain
              round
              :disabled="row.id === currentAdminId"
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? "封禁" : "解禁" }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="page-footer">
        <span class="total-info">共 <b>{{ total }}</b> 条</span>
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          layout="prev, pager, next"
          @current-change="fetchUsers"
          background
          small
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue"
import { ElMessage } from "element-plus"
import { User } from "@element-plus/icons-vue"
import { getUsers, updateUserStatus } from "../api/admin"

const currentAdminId = JSON.parse(localStorage.getItem("userInfo") || "{}").id
const users = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const search = ref("")

const fetchUsers = async () => {
  loading.value = true
  const res = await getUsers({ page: page.value, size: size.value, search: search.value })
  if (res.code === 200) {
    users.value = res.data.records
    total.value = res.data.total
  }
  loading.value = false
}

const toggleStatus = async (row) => {
  if (row.id === currentAdminId) {
    ElMessage.warning("不能封禁自己")
    return
  }
  const newStatus = row.status === 1 ? 0 : 1
  await updateUserStatus(row.id, newStatus)
  ElMessage.success(newStatus === 1 ? "已解禁" : "已封禁")
  fetchUsers()
}

onMounted(fetchUsers)
</script>

<style scoped>
.page-card { border-radius: 14px; border: 1px solid #f0f0f0; }
.page-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px 16px;
  border-bottom: 1px solid #f5f5f5;
}
.page-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 17px;
  font-weight: 600;
  color: #222;
}
.title-icon {
  width: 32px; height: 32px;
  background: #e8f8f5;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #00b894;
}
.search-input { border-radius: 8px; }
.search-input :deep(.el-input__wrapper) { border-radius: 8px; }
.page-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  border-top: 1px solid #f5f5f5;
}
.total-info { color: #999; font-size: 13px; }
.total-info b { color: #555; }
:deep(.el-table) { border: none; }
:deep(.el-table th.el-table__cell) { border-bottom: 1px solid #f0f0f0; }
:deep(.el-table td.el-table__cell) { border-bottom: 1px solid #f8f8f8; }
:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) { background: #fafafa; }
:deep(.el-tag.el-tag--plain) { border-radius: 4px; }
</style>