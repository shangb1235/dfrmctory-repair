<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>宿舍楼管理</span>
        <el-button type="primary" @click="handleAdd">新增宿舍楼</el-button>
      </div>
    </template>
    <el-table :data="tableData.records" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="楼栋名称" />
      <el-table-column prop="code" label="编号" />
      <el-table-column prop="location" label="位置" />
      <el-table-column prop="floors" label="楼层数" />
      <el-table-column prop="status" label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '正常' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-model:current-page="page"
      :total="tableData.total"
      :page-size="size"
      layout="total, prev, pager, next"
      @current-change="fetchData"
      style="margin-top:16px;justify-content:flex-end"
    />

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="楼栋名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="编号"><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="位置"><el-input v-model="form.location" /></el-form-item>
        <el-form-item label="楼层数"><el-input-number v-model="form.floors" :min="1" :max="20" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getBuildingPage, createBuilding, updateBuilding, deleteBuilding } from '@/api/building'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const page = ref(1)
const size = ref(10)
const tableData = ref({ records: [], total: 0 })
const dialogVisible = ref(false)
const dialogTitle = ref('新增宿舍楼')
const isEdit = ref(false)

const form = reactive({
  id: null, name: '', code: '', location: '', floors: 6
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getBuildingPage({ page: page.value, size: size.value })
    tableData.value = res.data
  } finally { loading.value = false }
}

const handleAdd = () => {
  dialogTitle.value = '新增宿舍楼'
  isEdit.value = false
  Object.assign(form, { id: null, name: '', code: '', location: '', floors: 6 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑宿舍楼'
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (isEdit.value) {
      await updateBuilding(form)
    } else {
      await createBuilding(form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchData()
  } catch (e) { /* handled by interceptor */ }
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定删除该宿舍楼吗？', '提示', { type: 'warning' })
  try {
    await deleteBuilding(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) { /* handled */ }
}

onMounted(fetchData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
