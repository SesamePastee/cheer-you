<template>
  <div class="page-container">
    <el-card class="page-card" shadow="never" body-style="padding:0">
      <div class="page-toolbar">
        <div class="page-title">
          <div class="title-icon" style="background:#e8f8f5;color:#00b894"><el-icon size="18"><Collection /></el-icon></div>
          <span>板块管理</span>
        </div>
        <el-button type="primary" round @click="openDialog(null)" class="add-btn">
          <el-icon size="14"><Plus /></el-icon> 新增板块
        </el-button>
      </div>
      <el-table :data="categories" style="width:100%" stripe :header-cell-style="{background:'#fafafa',color:'#555',fontWeight:600}">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="名称" />

        <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small" effect="plain">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <el-button size="small" round @click="openDialog(row)">编辑</el-button>
            <el-button
              size="small"
              round
              :type="row.status === 1 ? 'warning' : 'success'"
              plain
              @click="toggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showDialog" :title="editId ? '编辑板块' : '新增板块'" width="420px" destroy-on-close :close-on-click-modal="false" class="custom-dialog">
      <el-form :model="form" label-width="60px">
        <el-form-item label="名称">
          <el-input v-model="form.name" placeholder="板块名称" class="dialog-input" />
        </el-form-item>

        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" controls-position="right" />
        </el-form-item>
        <el-form-item label="状态" v-if="editId">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-color="#00b894" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false" round>取消</el-button>
        <el-button type="primary" @click="handleSave" round style="background:linear-gradient(135deg,#00b894,#55efc4);border:none">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from "vue"
import { ElMessage, ElMessageBox } from "element-plus"
import { Collection, Plus } from "@element-plus/icons-vue"
import { getCategories, createCategory, updateCategory, deleteCategory } from "../api/admin"

const categories = ref([])
const showDialog = ref(false)
const editId = ref(null)
const form = reactive({ name: "", icon: "", sortOrder: 0, status: 1 })

const fetchData = async () => {
  const res = await getCategories()
  if (res.code === 200) categories.value = res.data
}

const openDialog = (row) => {
  if (row) {
    editId.value = row.id
    form.name = row.name
    form.icon = row.icon || ""
    form.sortOrder = row.sortOrder
    form.status = row.status
  } else {
    editId.value = null
    form.name = ""; form.icon = ""; form.sortOrder = 0; form.status = 1
  }
  showDialog.value = true
}

const handleSave = async () => {
  if (editId.value) {
    await updateCategory(editId.value, form)
    ElMessage.success("修改成功")
  } else {
    await createCategory({ name: form.name, icon: form.icon, sortOrder: form.sortOrder })
    ElMessage.success("修改成功")
  }
  showDialog.value = false
  fetchData()
}

const toggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const msg = newStatus === 0 ? "禁用" : "启用"
  await ElMessageBox.confirm("确定" + msg + "该板块?", "确认", { type: "warning", roundButton: true, confirmButtonText: msg, cancelButtonText: "取消" })
  await updateCategory(row.id, { name: row.name, icon: row.icon, sortOrder: row.sortOrder, status: newStatus })
  ElMessage.success(msg + "成功")
  fetchData()
}

onMounted(fetchData)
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
.add-btn {
  background: linear-gradient(135deg, #00b894, #55efc4);
  border: none;
  height: 36px;
}
.add-btn:hover { background: linear-gradient(135deg, #00a381, #44dbb5); }

:deep(.el-table) { border: none; }
:deep(.el-table th.el-table__cell) { border-bottom: 1px solid #f0f0f0; }
:deep(.el-table td.el-table__cell) { border-bottom: 1px solid #f8f8f8; }
:deep(.el-table--striped .el-table__body tr.el-table__row--striped td) { background: #fafafa; }
:deep(.el-tag.el-tag--plain) { border-radius: 4px; }

.dialog-input :deep(.el-input__wrapper) { border-radius: 8px; }
:deep(.el-dialog) { border-radius: 16px; }
:deep(.el-dialog__header) { padding: 24px 24px 0; }
:deep(.el-dialog__body) { padding: 20px 24px; }
:deep(.el-dialog__footer) { padding: 0 24px 20px; }
</style>