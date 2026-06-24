import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/auth/LoginView.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/auth/RegisterView.vue'),
    meta: { requiresAuth: false },
  },
  {
    path: '/',
    component: () => import('../views/LayoutView.vue'),
    meta: { requiresAuth: true },
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/dashboard/DashboardView.vue'),
        meta: { title: '数据仪表盘' },
      },
      {
        path: 'tasks',
        name: 'Tasks',
        component: () => import('../views/task/TaskListView.vue'),
        meta: { title: '任务管理' },
      },
      {
        path: 'tasks/:id',
        name: 'TaskDetail',
        component: () => import('../views/task/TaskDetailView.vue'),
        meta: { title: '任务详情' },
      },
      {
        path: 'news',
        name: 'News',
        component: () => import('../views/news/NewsView.vue'),
        meta: { title: '技术资讯' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && token) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
