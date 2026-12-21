import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layout/Layout.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '数据看板' }
      },
      {
        path: 'heritage/project',
        name: 'HeritageProject',
        component: () => import('@/views/heritage/ProjectList.vue'),
        meta: { title: '非遗项目' }
      },
      {
        path: 'heritage/inheritor',
        name: 'Inheritor',
        component: () => import('@/views/heritage/InheritorList.vue'),
        meta: { title: '传承人' }
      },
      {
        path: 'heritage/region',
        name: 'Region',
        component: () => import('@/views/heritage/RegionList.vue'),
        meta: { title: '地域' }
      },
      {
        path: 'heritage/category',
        name: 'Category',
        component: () => import('@/views/heritage/CategoryList.vue'),
        meta: { title: '分类' }
      },
      {
        path: 'route',
        name: 'Route',
        component: () => import('@/views/RouteList.vue'),
        meta: { title: '主题路线' }
      },
      {
        path: 'route/:id',
        name: 'RouteDetail',
        component: () => import('@/views/RouteDetail.vue'),
        meta: { title: '路线配置' }
      },
      {
        path: 'badge',
        name: 'Badge',
        component: () => import('@/views/BadgeList.vue'),
        meta: { title: '数字徽章' }
      },
      {
        path: 'quiz',
        name: 'Quiz',
        component: () => import('@/views/QuizList.vue'),
        meta: { title: '题库管理' }
      },
      {
        path: 'graph',
        name: 'Graph',
        component: () => import('@/views/Graph.vue'),
        meta: { title: '数字图谱' }
      },
      {
        path: 'hotel',
        name: 'Hotel',
        component: () => import('@/views/HotelList.vue'),
        meta: { title: '酒店推荐' }
      },
      {
        path: 'feedback',
        name: 'Feedback',
        component: () => import('@/views/FeedbackList.vue'),
        meta: { title: '使用反馈' }
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/UserList.vue'),
        meta: { title: '用户管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录跳转登录页
router.beforeEach((to) => {
  document.title = (to.meta.title ? to.meta.title + ' · ' : '') + '滁州非遗数字导览与徽章系统'
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    return { path: '/login' }
  }
  if (to.path === '/login' && token) {
    return { path: '/dashboard' }
  }
  return true
})

export default router
