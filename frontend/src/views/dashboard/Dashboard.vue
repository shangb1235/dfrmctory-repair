<template>
  <el-container>
    <el-aside width="220px" class="sidebar">
      <div class="logo">宿舍报修系统</div>
      <el-menu :default-active="activeMenu" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF">
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>

        <el-sub-menu index="dormitory">
          <template #title>
            <el-icon><OfficeBuilding /></el-icon>
            <span>宿舍管理</span>
          </template>
          <el-menu-item index="/dormitory/buildings">宿舍楼管理</el-menu-item>
          <el-menu-item index="/dormitory/rooms">房间管理</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="repair">
          <template #title>
            <el-icon><Tools /></el-icon>
            <span>报修管理</span>
          </template>
          <el-menu-item index="/repair/submit">提交报修</el-menu-item>
          <el-menu-item index="/repair/my">我的报修</el-menu-item>
          <el-menu-item index="/repair/all">全部报修</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="workorder">
          <template #title>
            <el-icon><DocumentChecked /></el-icon>
            <span>工单管理</span>
          </template>
          <el-menu-item index="/workorder/pending">待审核派单</el-menu-item>
          <el-menu-item index="/workorder/mine">我的任务</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/notification">
          <el-icon><Bell /></el-icon>
          <span>消息通知</span>
          <el-badge v-if="unreadCount > 0" :value="unreadCount" class="badge" />
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <span class="welcome">欢迎，{{ userStore.user?.real_name }}</span>
        <el-button text @click="handleLogout">退出登录</el-button>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getUnreadCount } from '@/api/notification'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const unreadCount = ref(0)

const activeMenu = computed(() => {
  const path = route.path
  const parts = path.split('/').filter(Boolean)
  if (parts.length === 0) return '/'
  if (parts[0] === 'notification') return '/notification'
  return '/' + parts.slice(0, 2).join('/')
})

const fetchUnreadCount = async () => {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data
  } catch (e) { /* ignore */ }
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

onMounted(fetchUnreadCount)
</script>

<style scoped>
.sidebar {
  background-color: #304156;
  min-height: 100vh;
  overflow-y: auto;
}
.logo {
  height: 60px;
  line-height: 60px;
  color: #fff;
  font-size: 18px;
  text-align: center;
  font-weight: bold;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}
.badge {
  margin-left: 8px;
}
.topbar {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 16px;
  border-bottom: 1px solid #e4e7ed;
  padding: 0 20px;
}
.topbar .welcome {
  color: #606266;
}
.el-main {
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}
</style>
