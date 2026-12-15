import { createRouter, createWebHistory } from 'vue-router'

import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '登录 · 电影票务管理系统', guestOnly: true },
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/RegisterView.vue'),
    meta: { title: '注册 · 电影票务管理系统', guestOnly: true },
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'home',
        component: () => import('@/views/HomeView.vue'),
        meta: { title: '首页 · 电影票务管理系统' },
      },
      {
        path: 'movies/:id',
        name: 'movie-detail',
        component: () => import('@/views/MovieDetailView.vue'),
        meta: { title: '电影详情 · 电影票务管理系统' },
      },
      {
        path: 'showtimes/:showtimeId/seats',
        name: 'seat-selection',
        component: () => import('@/views/SeatSelectionView.vue'),
        meta: { title: '选择座位 · 电影票务管理系统' },
      },
      {
        path: 'orders',
        name: 'my-orders',
        component: () => import('@/views/MyOrdersView.vue'),
        meta: { title: '我的订单 · 电影票务管理系统' },
      },
      {
        path: 'admin',
        component: () => import('@/layouts/AdminLayout.vue'),
        meta: { requiresAdmin: true },
        redirect: { name: 'admin-dashboard' },
        children: [
          {
            path: '',
            name: 'admin-dashboard',
            component: () => import('@/views/AdminDashboardView.vue'),
            meta: { title: '统计看板 · 电影票务管理系统' },
          },
          {
            path: 'movies',
            name: 'admin-movies',
            component: () => import('@/views/AdminMoviesView.vue'),
            meta: { title: '电影管理 · 电影票务管理系统' },
          },
          {
            path: 'halls',
            name: 'admin-halls',
            component: () => import('@/views/AdminHallsView.vue'),
            meta: { title: '影厅管理 · 电影票务管理系统' },
          },
          {
            path: 'showtimes',
            name: 'admin-showtimes',
            component: () => import('@/views/AdminShowtimesView.vue'),
            meta: { title: '场次管理 · 电影票务管理系统' },
          },
          {
            path: 'orders',
            name: 'admin-orders',
            component: () => import('@/views/AdminOrdersView.vue'),
            meta: { title: '订单监控 · 电影票务管理系统' },
          },
          {
            path: 'users',
            name: 'admin-users',
            component: () => import('@/views/AdminUsersView.vue'),
            meta: { title: '用户管理 · 电影票务管理系统' },
          },
        ],
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/',
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach((to) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    return {
      name: 'login',
      query: to.fullPath && to.fullPath !== '/' ? { redirect: to.fullPath } : {},
    }
  }

  if (to.meta.guestOnly && authStore.isAuthenticated) {
    return { name: 'home' }
  }

  if (to.meta.requiresAdmin && !authStore.isAdmin) {
    return { name: 'home' }
  }

  return true
})

router.afterEach((to) => {
  if (to.meta?.title) {
    document.title = to.meta.title
  }
})

export default router
