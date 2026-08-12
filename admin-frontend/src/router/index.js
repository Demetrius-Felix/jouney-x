import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const Layout = () => import('@/views/AdminLayout.vue')

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/AdminLogin.vue'),
    meta: { title: '登录', layout: 'blank' },
  },
  {
    path: '/',
    component: Layout,
    redirect: '/attractions',
    children: [
      { path: 'attractions', name: 'attractions', component: () => import('@/views/AdminAttractions.vue'), meta: { title: '景点管理' } },
      { path: 'hotels', name: 'hotels', component: () => import('@/views/AdminHotels.vue'), meta: { title: '酒店管理' } },
      { path: 'transports', name: 'transports', component: () => import('@/views/AdminTransports.vue'), meta: { title: '交通管理' } },
      { path: 'orders', name: 'orders', component: () => import('@/views/AdminOrders.vue'), meta: { title: '订单管理' } },
      { path: 'users', name: 'users', component: () => import('@/views/AdminUsers.vue'), meta: { title: '用户管理' } },
      { path: 'search', name: 'search', component: () => import('@/views/AdminSearch.vue'), meta: { title: '搜索索引' } },
    ],
  },
  { path: '/:pathMatch(.*)*', redirect: '/' },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

router.beforeEach((to) => {
  document.title = `${to.meta.title || ''} · 行迹管理后台`
  const userStore = useUserStore()
  if (to.path !== '/login' && !userStore.isLogin) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.path === '/login' && userStore.isLogin && !userStore.isAdmin) {
    // 已登录但非管理员
    return { path: '/login', query: { error: 'no_admin' } }
  }
  if (to.path !== '/login' && !userStore.isAdmin) {
    userStore.logout()
    return { path: '/login', query: { error: 'no_admin' } }
  }
  return true
})

export default router
