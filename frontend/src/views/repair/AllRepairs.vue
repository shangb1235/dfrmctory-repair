<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>全部报修</span>
        <el-select v-model="statusFilter" placeholder="按状态筛选" clearable @change="fetchData" style="width:160px">
          <el-option v-for="s in statuses" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
      </div>
    </template>
    <el-table :data="tableData.records" border stripe v-loading="loading">
      <el-table-column prop="requestNo" label="报修单号" width="180" />
      <el-table-column prop="studentId" label="报修学生ID" width="100" />
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" width="180" />
    </el-table>
    <el-pagination v-model:current-page="page" :total="tableData.total" :page-size="size"
      layout="total, prev, pager, next" @current-change="fetchData" style="margin-top:16px;justify-content:flex-end" />
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRepairPage } from '@/api/repair'

const loading = ref(false)
const page = ref(1)
const size = ref(10)
const statusFilter = ref('')
const tableData = ref({ records: [], total: 0 })

const statuses = [
  { label: '待审核', value: 'PENDING' }, { label: '已通过', value: 'APPROVED' },
  { label: '已驳回', value: 'REJECTED' }, { label: '维修中', value: 'REPAIRING' },
  { label: '待验收', value: 'WAITING_ACCEPT' }, { label: '已完成', value: 'COMPLETED' }
]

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
    const res = await getRepairPage({ page: page.value, size: size.value, status: statusFilter.value || undefined })
    tableData.value = res.data
  } finally { loading.value = false }
}

onMounted(fetchData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
