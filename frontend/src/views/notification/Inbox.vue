<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>消息通知</span>
        <el-button size="small" @click="handleMarkAllRead">全部已读</el-button>
      </div>
    </template>
    <el-table :data="tableData.records" border stripe v-loading="loading">
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="content" label="内容" show-overflow-tooltip />
      <el-table-column prop="type" label="类型" width="120">
        <template #default="{ row }">
          <el-tag :type="row.type === 'REPAIR' ? 'primary' : row.type === 'WORK_ORDER' ? 'warning' : 'info'">
            {{ row.type === 'REPAIR' ? '报修' : row.type === 'WORK_ORDER' ? '工单' : '系统' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="isRead" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.isRead === 1 ? 'info' : 'danger'">{{ row.isRead === 1 ? '已读' : '未读' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="时间" width="180" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button v-if="row.isRead === 0" size="small" @click="handleMarkRead(row.id)">标记已读</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="page" :total="tableData.total" :page-size="size"
      layout="total, prev, pager, next" @current-change="fetchData" style="margin-top:16px;justify-content:flex-end" />
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getNotificationPage, markAsRead, markAllAsRead } from '@/api/notification'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const page = ref(1)
const size = ref(10)
const tableData = ref({ records: [], total: 0 })

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getNotificationPage({ page: page.value, size: size.value })
    tableData.value = res.data
  } finally { loading.value = false }
}

const handleMarkRead = async (id) => {
  try {
    await markAsRead(id)
    ElMessage.success('已标记为已读')
    fetchData()
  } catch (e) { /* handled */ }
}

const handleMarkAllRead = async () => {
  try {
    await markAllAsRead()
    ElMessage.success('全部已读')
    fetchData()
  } catch (e) { /* handled */ }
}

onMounted(fetchData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
