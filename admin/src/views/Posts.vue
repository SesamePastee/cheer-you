<template>
  <div class="page-container">
    <el-card class="page-card" shadow="never" body-style="padding:0">
      <div class="page-toolbar">
        <div class="page-title">
          <div class="title-icon" style="background:#e8f8f5;color:#67c23a"><el-icon size="18"><Document /></el-icon></div>
          <span>动态管理</span>
        </div>
        <div class="toolbar-right">
          <el-select v-model="statusFilter" placeholder="状态" clearable style="width:100px" @change="fetchPosts" class="filter-select">
            <el-option label="正常" :value="1" />
            <el-option label="已删除" :value="2" />
          </el-select>
          <el-input v-model="search" placeholder="搜索内容" clearable style="width:200px" prefix-icon="Search" class="search-input" @input="fetchPosts" />
        </div>
      </div>
      <el-table :data="posts" v-loading="loading" style="width:100%" stripe :header-cell-style="{background:'#fafafa',color:'#555',fontWeight:600}">
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column prop="userId" label="用户ID" width="70" align="center" />
        <el-table-column label="发布者" width="100">
          <template #default="{ row }">{{ row.nickname || '未知' }}</template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="220">
          <template #default="{ row }">
            <div class="cell-content">{{ row.content }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="所属板块" width="100" align="center" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small" effect="plain">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="likeCount" label="点赞" width="60" align="center" />
        <el-table-column prop="commentCount" label="评论" width="60" align="center" />
        <el-table-column prop="createdAt" label="发布时间" width="175" />
        <el-table-column label="操作" width="110" align="center">
          <template #default="{ row }">
            <el-button
              size="small"
              round
              :type="row.status === 1 ? 'danger' : 'warning'"
              plain
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '删除' : '恢复' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="page-footer">
        <span class="total-info">共 <b>{{ total }}</b> 条</span>
        <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" layout="prev, pager, next" @current-change="fetchPosts" background small />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue"
import { ElMessage, ElMessageBox } from "element-plus"
import { Document } from "@element-plus/icons-vue"
import { getPosts, updatePostStatus } from "../api/admin"

const posts = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const statusFilter = ref(null)
const search = ref("")

const statusType = (s) => ({ 0: "danger", 1: "success", 2: "danger" })[s] || ""
const statusLabel = (s) => ({ 0: "已删除", 1: "正常", 2: "已删除" })[s] || ""

const fetchPosts = async () => {
  loading.value = true
  const res = await getPosts({ page: page.value, size: size.value, status: statusFilter.value, search: search.value })
  if (res.code === 200) { posts.value = res.data.records; total.value = res.data.total }
  loading.value = false
}

const viewDetail = (row) => { /* could navigate to detail */ }

const toggleStatus = async (row) => {
  const isDeleted = row.status !== 1
  const msg = isDeleted ? "恢复" : "删除"
  await ElMessageBox.confirm("确定" + msg + "该动态", "确认", { type: "warning", roundButton: true, confirmButtonText: msg, cancelButtonText: "取消" })
  await updatePostStatus(row.id, isDeleted ? 1 : 2)
  ElMessage.success(msg + "成功")
  fetchPosts()
}

onMounted(fetchPosts)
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
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.toolbar-right { display: flex; gap: 10px; align-items: center; }
.filter-select { border-radius: 8px; }
.filter-select :deep(.el-input__wrapper) { border-radius: 8px; }
.search-input { border-radius: 8px; }
.search-input :deep(.el-input__wrapper) { border-radius: 8px; }
.cell-content {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 300px;
}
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