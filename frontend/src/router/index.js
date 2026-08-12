import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  { path: '/', name: 'home', component: () => import('@/views/Home.vue'), meta: { title: '首页' } },
  { path: '/login', name: 'login', component: () => import('@/views/Login.vue'), meta: { title: '登录' } },
  { path: '/attractions/:id', name: 'attraction-detail', component: () => import('@/views/AttractionDetail.vue'), meta: { title: '景点详情' } },
  { path: '/hotels/:id', name: 'hotel-detail', component: () => import('@/views/HotelDetail.vue'), meta: { title: '酒店详情' } },
  { path: '/transports/:id', name: 'transport-detail', component: () => import('@/views/TransportDetail.vue'), meta: { title: '交通详情' } },
  { path: '/order/create', name: 'order-create', component: () => import('@/views/OrderCreate.vue'), meta: { title: '确认订单', requiresAuth: true } },
  { path: '/orders', name: 'orders', component: () => import('@/views/Orders.vue'), meta: { title: '我的订单', requiresAuth: true } },
  { path: '/favorites', name: 'favorites', component: () => import('@/views/Favorites.vue'), meta: { title: '我的收藏', requiresAuth: true } },
  { path: '/itineraries', name: 'itineraries', component: () => import('@/views/Itineraries.vue'), meta: { title: '我的行程', requiresAuth: true } },
  { path: '/itineraries/:id', name: 'itinerary-detail', component: () => import('@/views/ItineraryDetail.vue'), meta: { title: '行程详情', requiresAuth: true } },
  { path: '/ai-plan', name: 'ai-plan', component: () => import('@/views/AiPlan.vue'), meta: { title: 'AI行程助手', requiresAuth: true } },
  { path: '/profile', name: 'profile', component: () => import('@/views/Profile.vue'), meta: { title: '个人中心', requiresAuth: true } },
  { path: '/:pathMatch(.*)*', redirect: '/' },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach((to) => {
  document.title = `${to.meta.title || ''} · 尚途旅行`
  const userStore = useUserStore()
  if (to.meta.requiresAuth && !userStore.isLogin) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
