<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const navs = [
  { path: '/', label: '首页' },
  { path: '/itineraries', label: '我的行程' },
  { path: '/ai-plan', label: 'AI行程助手' },
  { path: '/orders', label: '我的订单' },
  { path: '/favorites', label: '收藏' },
]

const activePath = ref(route.path)
router.afterEach((to) => {
  activePath.value = to.path
})

const handleCommand = (cmd) => {
  if (cmd === 'logout') {
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/')
  } else if (cmd === 'profile') {
    router.push('/profile')
  }
}

onMounted(() => {
  if (userStore.isLogin && !userStore.userInfo?.nickname) {
    userStore.fetchMe()
  }
})
</script>

<template>
  <div class="layout">
    <header class="header">
      <div class="header-inner">
        <div class="brand" @click="router.push('/')">
          <div class="brand-mark">尚</div>
          <div class="brand-text">
            <span class="brand-name">尚途旅行</span>
            <span class="brand-en">ShangTu Travel</span>
          </div>
        </div>
        <nav class="nav">
          <router-link
            v-for="n in navs"
            :key="n.path"
            :to="n.path"
            class="nav-item"
            :class="{ active: activePath === n.path }"
          >{{ n.label }}</router-link>
        </nav>
        <div class="user-area">
          <template v-if="userStore.isLogin">
            <el-dropdown @command="handleCommand">
              <span class="user-name">
                <el-avatar :size="26" :src="userStore.userInfo?.avatar">
                  {{ (userStore.userInfo?.nickname || userStore.userInfo?.username || '用')?.charAt(0) }}
                </el-avatar>
                <span class="user-nick">{{ userStore.userInfo?.nickname || userStore.userInfo?.username || '用户' }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <el-button v-else type="primary" round @click="router.push('/login')">登录 / 注册</el-button>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <footer class="footer">
      <div class="footer-inner">
        <span class="footer-brand">尚途旅行 · 智能旅行服务平台</span>
        <span class="footer-links">门票 · 酒店 · 交通 · 行程规划 · 社区评价</span>
      </div>
    </footer>
  </div>
</template>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* ---------- 头部 ---------- */
.header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #fff;
  border-bottom: 1px solid var(--jx-border);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 60px;
  display: flex;
  align-items: center;
  gap: 32px;
  padding: 0 16px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
}

.brand-mark {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: linear-gradient(135deg, #1a66ff 0%, #4d8bff 100%);
  color: #fff;
  font-size: 20px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 6px rgba(26, 102, 255, 0.35);
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.15;
}

.brand-name {
  font-size: 20px;
  font-weight: 800;
  color: var(--jx-text);
  letter-spacing: 1px;
}

.brand-en {
  font-size: 10px;
  color: var(--jx-text-muted);
  letter-spacing: 1.5px;
}

.nav {
  flex: 1;
  display: flex;
  gap: 4px;
  height: 100%;
}

.nav-item {
  display: flex;
  align-items: center;
  padding: 0 16px;
  font-size: 15px;
  color: var(--jx-text-sub);
  position: relative;
  transition: color 0.2s;
}

.nav-item:hover {
  color: var(--jx-primary);
}

.nav-item.active {
  color: var(--jx-primary);
  font-weight: 700;
}

.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 12px;
  right: 12px;
  height: 3px;
  border-radius: 3px 3px 0 0;
  background: var(--jx-primary);
}

.user-area {
  flex-shrink: 0;
}

.user-name {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: var(--jx-text);
  outline: none;
}

.user-nick {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ---------- 主内容 ---------- */
.main {
  flex: 1;
}

/* ---------- 页脚 ---------- */
.footer {
  border-top: 1px solid var(--jx-border);
  background: #fff;
  margin-top: 24px;
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 16px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  color: var(--jx-text-muted);
  font-size: 13px;
}

.footer-brand {
  color: var(--jx-text-sub);
  font-weight: 600;
}
</style>
