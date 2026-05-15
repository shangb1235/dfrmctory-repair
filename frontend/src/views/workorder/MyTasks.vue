<template>
  <el-card>
    <template #header><span>我的维修任务</span></template>
    <el-table :data="tableData.records" border stripe v-loading="loading">
      <el-table-column prop="requestNo" label="报修单号" width="180" />
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button v-if="row.status === 'APPROVED' || row.status === 'REPAIRING'" size="small" type="primary" @click="handleStart(row)">开始维修</el-button>
          <el-button v-if="row.status === 'REPAIRING'" size="small" type="success" @click="handleFinish(row)">完工</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="page" :total="tableData.total" :page-size="size"
      layout="total, prev, pager, next" @current-change="fetchData" style="margin-top:16px;justify-content:flex-end" />

    <el-dialog title="完工汇报" v-model="finishDialogVisible" width="400px">
      <el-input v-model="repairNotes" type="textarea" placeholder="维修备注" />
      <el-input v-model="materialsUsed" placeholder="耗材记录" style="margin-top:12px" />
      <template #footer>
        <el-button @click="finishDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleFinishSubmit">确认完工</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRepairPage } from '@/api/repair'
import { startWork, finishWork } from '@/api/workorder'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const page = ref(1)
const size = ref(10)
const tableData = ref({ records: [], total: 0 })
const finishDialogVisible = ref(false)
const currentRequest = ref(null)
const repairNotes = ref('')
const materialsUsed = ref('')

const statusLabel = (s) => ({
  APPROVED: '待维修', REPAIRING: '维修中', WAITING_ACCEPT: '待验收', COMPLETED: '已完成'
}[s] || s)

const statusType = (s) => ({
  APPROVED: 'warning', REPAIRING: '', WAITING_ACCEPT: 'info', COMPLETED: 'success'
}[s] || 'info')

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getRepairPage({
      page: page.value, size: size.value,
      status: undefined
    })
    tableData.value = res.data
  } finally { loading.value = false }
}

const handleStart = async (row) => {
  try {
    await startWork({ requestId: row.id })
    ElMessage.success('开始维修')
    fetchData()
  } catch (e) { /* handled */ }
}

const handleFinish = (row) => {
  currentRequest.value = row
  repairNotes.value = ''
  materialsUsed.value = ''
  finishDialogVisible.value = true
}

const handleFinishSubmit = async () => {
  try {
    await finishWork({
      requestId: currentRequest.value.id,
      repairNotes: repairNotes.value,
      materialsUsed: materialsUsed.value
    })
    ElMessage.success('完工汇报成功')
    finishDialogVisible.value = false
    fetchData()
  } catch (e) { /* handled */ }
}

onMounted(fetchData)
</script>
