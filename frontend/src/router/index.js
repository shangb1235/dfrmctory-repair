import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue')
  },
  {
    path: '/',
    component: () => import('@/views/dashboard/Dashboard.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('@/views/dashboard/Home.vue') },
      { path: 'dormitory/buildings', name: 'Buildings', component: () => import('@/views/dormitory/BuildingList.vue') },
      { path: 'dormitory/rooms', name: 'Rooms', component: () => import('@/views/dormitory/RoomList.vue') },
      { path: 'repair/submit', name: 'SubmitRepair', component: () => import('@/views/repair/SubmitRepair.vue') },
      { path: 'repair/my', name: 'MyRepairs', component: () => import('@/views/repair/MyRepairs.vue') },
      { path: 'repair/all', name: 'AllRepairs', component: () => import('@/views/repair/AllRepairs.vue') },
      { path: 'workorder/pending', name: 'PendingReview', component: () => import('@/views/workorder/PendingReview.vue') },
      { path: 'workorder/mine', name: 'MyTasks', component: () => import('@/views/workorder/MyTasks.vue') },
      { path: 'notification', name: 'Notification', component: () => import('@/views/notification/Inbox.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
