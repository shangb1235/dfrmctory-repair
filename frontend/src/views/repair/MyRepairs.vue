<template>
  <el-card>
    <template #header><span>我的报修</span></template>
    <el-table :data="tableData.records" border stripe v-loading="loading">
      <el-table-column prop="requestNo" label="报修单号" width="180" />
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="emergency" label="紧急" width="80">
        <template #default="{ row }">
          <el-tag :type="row.emergency === 1 ? 'danger' : 'info'">{{ row.emergency === 1 ? '紧急' : '普通' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" width="180" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PENDING'" size="small" type="danger" @click="handleCancel(row.id)">取消</el-button>
          <el-button v-if="row.status === 'COMPLETED' && !row.rating" size="small" type="warning" @click="handleRate(row)">评价</el-button>
          <el-button size="small" @click="handleDetail(row.id)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="page" :total="tableData.total" :page-size="size"
      layout="total, prev, pager, next" @current-change="fetchData" style="margin-top:16px;justify-content:flex-end" />

    <el-dialog title="评价" v-model="rateDialogVisible" width="400px">
      <el-rate v-model="rateForm.rating" />
      <el-input v-model="rateForm.feedback" placeholder="写下你的评价..." style="margin-top:12px" />
      <template #footer>
        <el-button @click="rateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRateSubmit">提交评价</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getRepairPage, cancelRepair, rateRepair } from '@/api/repair'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const tableData = ref({ records: [], total: 0 })
const rateDialogVisible = ref(false)
const currentRateId = ref(null)

const rateForm = reactive({ rating: 0, feedback: '' })

const statusLabel = (s) => ({
  PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回',
  REPAIRING: '维修中', WAITING_ACCEPT: '待验收', COMPLETED: '已完成', CANCELLED: '已取消'
}[s] || s)

const statusType = (s) => ({
  PENDING: 'info', APPROVED: 'success', REJECTED: 'danger',
  REPAIRING: 'warning', WAITING_ACCEPT: '', COMPLETED: 'success', CANCELLED: 'info'
}[s] || 'info')

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getRepairPage({ page: page.value, size: size.value })
    tableData.value = res.data
  } finally { loading.value = false }
}

const handleCancel = async (id) => {
  await ElMessageBox.confirm('确定取消该报修吗？', '提示', { type: 'warning' })
  try {
    await cancelRepair(id)
    ElMessage.success('已取消')
    fetchData()
  } catch (e) { /* handled */ }
}

const handleRate = (row) => {
  currentRateId.value = row.id
  rateForm.rating = 0
  rateForm.feedback = ''
  rateDialogVisible.value = true
}

const handleRateSubmit = async () => {
  try {
    await rateRepair(currentRateId.value, { rating: rateForm.rating, feedback: rateForm.feedback })
    ElMessage.success('评价成功')
    rateDialogVisible.value = false
    fetchData()
  } catch (e) { /* handled */ }
}

const handleDetail = (id) => {
  ElMessage.info('报修单号: ' + id)
}

onMounted(fetchData)
</script>
