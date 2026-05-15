<template>
  <el-card>
    <template #header><span>待审核派单</span></template>
    <el-table :data="tableData.records" border stripe v-loading="loading">
      <el-table-column prop="requestNo" label="报修单号" width="180" />
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column prop="emergency" label="紧急" width="80">
        <template #default="{ row }">
          <el-tag :type="row.emergency === 1 ? 'danger' : 'info'">{{ row.emergency === 1 ? '紧急' : '普通' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag type="info">{{ row.status === 'PENDING' ? '待审核' : row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280">
        <template #default="{ row }">
          <template v-if="row.status === 'PENDING'">
            <el-button size="small" type="success" @click="handleReview(row, true)">通过</el-button>
            <el-button size="small" type="danger" @click="handleReview(row, false)">驳回</el-button>
          </template>
          <template v-if="row.status === 'APPROVED'">
            <el-button size="small" type="primary" @click="handleAssign(row)">派单</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="page" :total="tableData.total" :page-size="size"
      layout="total, prev, pager, next" @current-change="fetchData" style="margin-top:16px;justify-content:flex-end" />

    <!-- 审核对话框 -->
    <el-dialog title="审核意见" v-model="reviewDialogVisible" width="400px">
      <el-input v-model="reviewComment" type="textarea" placeholder="请输入审核意见" />
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleReviewSubmit">确认</el-button>
      </template>
    </el-dialog>

    <!-- 派单对话框 -->
    <el-dialog title="选择维修工" v-model="assignDialogVisible" width="400px">
      <el-select v-model="assignStaffId" placeholder="选择维修工" style="width:100%">
        <el-option v-for="s in staffList" :key="s.id" :label="s.real_name + ' (' + s.phone + ')'" :value="s.id" />
      </el-select>
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAssignSubmit">确认派单</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRepairPage } from '@/api/repair'
import { reviewRepair, assignStaff } from '@/api/workorder'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const page = ref(1)
const size = ref(10)
const tableData = ref({ records: [], total: 0 })
const reviewDialogVisible = ref(false)
const reviewComment = ref('')
const currentRequest = ref(null)
const currentApproved = ref(false)
const assignDialogVisible = ref(false)
const assignStaffId = ref(null)
const staffList = ref([
  { id: 3, real_name: '李维修', phone: '13800000003' },
  { id: 4, real_name: '王维修', phone: '13800000004' }
])

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getRepairPage({ page: page.value, size: size.value })
    tableData.value = res.data
  } finally { loading.value = false }
}

const handleReview = (row, approved) => {
  currentRequest.value = row
  currentApproved.value = approved
  reviewComment.value = ''
  reviewDialogVisible.value = true
}

const handleReviewSubmit = async () => {
  try {
    await reviewRepair({
      requestId: currentRequest.value.id,
      approved: currentApproved.value,
      comment: reviewComment.value
    })
    ElMessage.success('审核完成')
    reviewDialogVisible.value = false
    fetchData()
  } catch (e) { /* handled */ }
}

const handleAssign = (row) => {
  currentRequest.value = row
  assignStaffId.value = null
  assignDialogVisible.value = true
}

const handleAssignSubmit = async () => {
  if (!assignStaffId.value) {
    ElMessage.warning('请选择维修工')
    return
  }
  try {
    await assignStaff({ requestId: currentRequest.value.id, staffId: assignStaffId.value })
    ElMessage.success('派单成功')
    assignDialogVisible.value = false
    fetchData()
  } catch (e) { /* handled */ }
}

onMounted(fetchData)
</script>
