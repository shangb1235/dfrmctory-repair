<template>
  <el-card>
    <template #header><span>提交报修</span></template>
    <el-form :model="form" label-width="80px" style="max-width:600px">
      <el-form-item label="房间">
        <el-cascader v-model="form.roomId" :options="roomOptions" :props="{ value: 'id', label: 'roomNumber', checkStrictly: true }" placeholder="选择宿舍楼→房间" clearable />
      </el-form-item>
      <el-form-item label="报修分类">
        <el-select v-model="form.category" style="width:100%">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
      </el-form-item>
      <el-form-item label="紧急程度">
        <el-radio-group v-model="form.emergency">
          <el-radio :label="0">普通</el-radio>
          <el-radio :label="1">紧急</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="故障描述">
        <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请详细描述故障情况" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交报修</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getBuildingPage } from '@/api/building'
import { getRoomPage } from '@/api/room'
import { submitRepair } from '@/api/repair'
import { ElMessage } from 'element-plus'

const router = useRouter()
const submitting = ref(false)
const categories = ['水电', '木工', '暖通', '门窗', '网络', '其他']
const roomOptions = ref([])

const form = reactive({
  roomId: null, category: '', description: '', emergency: 0
})

const fetchRoomOptions = async () => {
  const buildingsRes = await getBuildingPage({ page: 1, size: 100 })
  const buildings = buildingsRes.data.records
  for (const b of buildings) {
    const roomsRes = await getRoomPage({ page: 1, size: 100, buildingId: b.id })
    roomOptions.value.push({
      id: b.id,
      roomNumber: b.name,
      children: roomsRes.data.records.map(r => ({ id: r.id, roomNumber: r.roomNumber }))
    })
  }
}

const handleSubmit = async () => {
  if (!form.roomId || !form.category || !form.description) {
    ElMessage.warning('请填写完整信息')
    return
  }
  submitting.value = true
  try {
    await submitRepair({
      roomId: Array.isArray(form.roomId) ? form.roomId[form.roomId.length - 1] : form.roomId,
      category: form.category,
      description: form.description,
      emergency: form.emergency,
      images: []
    })
    ElMessage.success('报修提交成功')
    router.push('/repair/my')
  } catch (e) { /* handled */ }
  finally { submitting.value = false }
}

onMounted(fetchRoomOptions)
</script>
