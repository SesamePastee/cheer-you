<template>
  <div class="page-container">
    <el-card class="page-card" shadow="never" body-style="padding:0">
      <div class="page-toolbar">
        <div class="page-title">
          <div class="title-icon" style="background:#fef5e8;color:#e6a23c"><el-icon size="18"><ChatDotSquare /></el-icon></div>
          <span>评论管理</span>
        </div>
      </div>
      <el-table :data="comments" v-loading="loading" style="width:100%" stripe :header-cell-style="{background:'#fafafa',color:'#555',fontWeight:600}">
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column prop="postId" label="动态ID" width="70" align="center" />
        <el-table-column prop="userId" label="用户ID" width="70" align="center" />
        <el-table-column prop="content" label="评论管理" min-width="260">
          <template #default="{ row }"><div class="cell-content">{{ row.content }}</div></template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small" effect="plain">
              {{ row.status === 1 ? '正常' : '已删除' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="评论时间" width="175" />
        <el-table-column label="操作" width="100" align="center">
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
        <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" layout="prev, pager, next" @current-change="fetchComments" background small />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue"
import { ElMessage, ElMessageBox } from "element-plus"
import { ChatDotSquare } from "@element-plus/icons-vue"
import { getComments, updateCommentStatus } from "../api/admin"

const comments = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)

const fetchComments = async () => {
  loading.value = true
  const res = await getComments({ page: page.value, size: size.value })
  if (res.code === 200) { comments.value = res.data.records; total.value = res.data.total }
  loading.value = false
}

const toggleStatus = async (row) => {
  const isDeleted = row.status !== 1
  const msg = isDeleted ? "恢复" : "删除"
  await ElMessageBox.confirm("确定" + msg + "该评论", "确认", { type: "warning", roundButton: true, confirmButtonText: msg, cancelButtonText: "取消" })
  await updateCommentStatus(row.id, isDeleted ? 1 : 2)
  ElMessage.success(msg + "成功")
  fetchComments()
}

onMounted(fetchComments)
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
.cell-content {
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 350px;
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
</style>