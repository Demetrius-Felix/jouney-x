<script setup>
import { onMounted, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const collapsed = ref(false)

const menus = [
  { path: '/attractions', title: '景点管理', icon: 'Picture' },
  { path: '/hotels', title: '酒店管理', icon: 'OfficeBuilding' },
  { path: '/transports', title: '交通管理', icon: 'Van' },
  { path: '/orders', title: '订单管理', icon: 'Tickets' },
  { path: '/users', title: '用户管理', icon: 'User' },
  { path: '/search', title: '搜索索引', icon: 'Search' },
]

const activeIndex = ref(route.path)
router.afterEach((to) => {
  activeIndex.value = to.path
})

const onLogout = async () => {
  await ElMessageBox.confirm('确认退出登录？', '提示', { type: 'warning' })
  userStore.logout()
  ElMessage.success('已退出')
  router.push('/login')
}

onMounted(() => {
  if (userStore.isLogin && !userStore.userInfo?.nickname) {
    userStore.fetchMe()
  }
})
</script>

<template>
  <el-container class="layout">
    <el-aside :width="collapsed ? '64px' : '220px'" class="aside">
      <div class="brand" :class="{ collapsed }">
        <el-icon class="brand-icon"><Compass /></el-icon>
        <span v-if="!collapsed" class="brand-text">行迹·管理后台</span>
      </div>
      <el-menu
        :default-active="activeIndex"
        :collapse="collapsed"
        :router="true"
        class="menu"
        background-color="#001529"
        text-color="#c9d1d9"
        active-text-color="#409EFF"
      >
        <el-menu-item v-for="m in menus" :key="m.path" :index="m.path">
          <el-icon><component :is="m.icon" /></el-icon>
          <template #title>{{ m.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button link @click="collapsed = !collapsed">
            <el-icon :size="20"><Fold v-if="!collapsed" /><Expand v-else /></el-icon>
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">管理后台</el-breadcrumb-item>
            <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <el-dropdown @command="(c) => c === 'logout' && onLogout()">
          <span class="user">
            <el-avatar :size="28">
              <el-icon><UserFilled /></el-icon>
            </el-avatar>
            <span class="name">{{ userStore.userInfo?.nickname || userStore.userInfo?.username || 'admin' }}</span>
            <el-tag v-if="userStore.isAdmin" size="small" type="danger" effect="dark">管理员</el-tag>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout {
  min-height: 100vh;
}
.aside {
  background: #001529;
  transition: width 0.2s;
}
.brand {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 60px;
  padding: 0 20px;
  color: #fff;
  font-weight: 700;
  border-bottom: 1px solid #112a45;
  white-space: nowrap;
  overflow: hidden;
}
.brand.collapsed {
  padding: 0;
  justify-content: center;
}
.brand-icon {
  font-size: 22px;
  color: #409EFF;
}
.brand-text {
  font-size: 16px;
}
.menu {
  border-right: none;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  padding: 0 20px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.user {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  outline: none;
}
.name {
  color: #303133;
}
.main {
  background: #f5f7fa;
  padding: 0;
}
</style>
