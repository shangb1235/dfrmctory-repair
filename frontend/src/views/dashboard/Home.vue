<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6" v-for="stat in stats" :key="stat.label">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-card style="margin-top:20px">
      <template #header>快速操作</template>
      <el-space wrap>
        <el-button type="primary" @click="$router.push('/repair/submit')">提交报修</el-button>
        <el-button type="success" @click="$router.push('/repair/my')">查看我的报修</el-button>
        <el-button type="warning" @click="$router.push('/workorder/mine')">我的维修任务</el-button>
        <el-button @click="$router.push('/notification')">查看通知</el-button>
      </el-space>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const stats = ref([
  { label: '待审核报修', value: 0 },
  { label: '维修中', value: 0 },
  { label: '今日完成', value: 0 },
  { label: '本月报修', value: 0 }
])
</script>

<style scoped>
.stat-card { text-align: center; }
.stat-value { font-size: 32px; font-weight: bold; color: #409EFF; }
.stat-label { margin-top: 8px; color: #909399; }
</style>
