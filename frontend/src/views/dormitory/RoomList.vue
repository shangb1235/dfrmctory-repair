<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>房间管理</span>
        <el-button type="primary" @click="handleAdd">新增房间</el-button>
      </div>
    </template>

    <el-select v-model="buildingId" placeholder="选择宿舍楼" clearable @change="fetchData" style="margin-bottom:16px;width:200px">
      <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
    </el-select>

    <el-table :data="tableData.records" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="roomNumber" label="房间号" />
      <el-table-column prop="floor" label="楼层" />
      <el-table-column prop="capacity" label="总床位" />
      <el-table-column prop="occupied" label="已入住" />
      <el-table-column prop="status" label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'warning'">{{ row.status === 1 ? '可用' : '维修中' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button size="small" @click="handleBeds(row)">床位</el-button>
          <el-button size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="page" :total="tableData.total" :page-size="size"
      layout="total, prev, pager, next" @current-change="fetchData" style="margin-top:16px;justify-content:flex-end" />

    <!-- 床位弹窗 -->
    <el-dialog title="房间床位" v-model="bedDialogVisible" width="600px">
      <el-table :data="beds" border>
        <el-table-column prop="bedNumber" label="床位号" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'info' : row.status === 2 ? 'success' : 'warning'">
              {{ row.status === 1 ? '空闲' : row.status === 2 ? '已入住' : '维修中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="studentId" label="入住学生ID" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-if="row.status === 2" size="small" type="danger" @click="handleCheckout(row.id)">退宿</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 房间表单弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="宿舍楼">
          <el-select v-model="form.buildingId" style="width:100%">
            <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="房间号"><el-input v-model="form.roomNumber" /></el-form-item>
        <el-form-item label="楼层"><el-input-number v-model="form.floor" :min="1" /></el-form-item>
        <el-form-item label="床位数"><el-input-number v-model="form.capacity" :min="1" :max="8" /></el-form-item>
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
import { getBuildingPage } from '@/api/building'
import { getRoomPage, createRoom, updateRoom, deleteRoom, getBeds, checkoutBed } from '@/api/room'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const page = ref(1)
const size = ref(10)
const buildingId = ref(null)
const tableData = ref({ records: [], total: 0 })
const buildings = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增房间')
const isEdit = ref(false)
const bedDialogVisible = ref(false)
const beds = ref([])

const form = reactive({ id: null, buildingId: null, roomNumber: '', floor: 1, capacity: 4 })

const fetchBuildings = async () => {
  const res = await getBuildingPage({ page: 1, size: 100 })
  buildings.value = res.data.records
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getRoomPage({ page: page.value, size: size.value, buildingId: buildingId.value })
    tableData.value = res.data
  } finally { loading.value = false }
}

const handleAdd = () => {
  dialogTitle.value = '新增房间'
  isEdit.value = false
  Object.assign(form, { id: null, buildingId: null, roomNumber: '', floor: 1, capacity: 4 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑房间'
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    if (isEdit.value) {
      await updateRoom(form)
    } else {
      await createRoom(form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchData()
  } catch (e) { /* handled */ }
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定删除该房间吗？', '提示', { type: 'warning' })
  try {
    await deleteRoom(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) { /* handled */ }
}

const handleBeds = async (row) => {
  const res = await getBeds(row.id)
  beds.value = res.data
  bedDialogVisible.value = true
}

const handleCheckout = async (bedId) => {
  await ElMessageBox.confirm('确定退宿吗？', '提示', { type: 'warning' })
  try {
    await checkoutBed(bedId)
    ElMessage.success('退宿成功')
    bedDialogVisible.value = false
    fetchData()
  } catch (e) { /* handled */ }
}

onMounted(() => { fetchBuildings(); fetchData() })
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
