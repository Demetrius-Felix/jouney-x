<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const form = reactive({ username: 'admin', password: 'admin123' })

const onSubmit = async () => {
  if (!form.username || !form.password) {
    return ElMessage.warning('请输入账号和密码')
  }
  loading.value = true
  try {
    const data = await userStore.login(form)
    if (data.role !== 1) {
      userStore.logout()
      return ElMessage.error('该账号非管理员，无权登录后台')
    }
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/attractions')
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (route.query.error === 'no_admin') {
    ElMessage.warning('该账号非管理员，请使用管理员账号登录')
  }
})
</script>

<template>
  <div class="admin-login">
    <div class="brand">
      <div class="logo">行迹 JX</div>
      <div class="sub">管理后台 · Admin Console</div>
    </div>
    <el-card class="card" shadow="always">
      <h2>管理员登录</h2>
      <el-form label-position="top" @keyup.enter="onSubmit">
        <el-form-item label="账号">
          <el-input v-model="form.username" placeholder="管理员账号" size="large" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="密码" size="large" />
        </el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="onSubmit">
          登 录
        </el-button>
      </el-form>
      <div class="tip">默认管理员：admin / admin123</div>
    </el-card>
    <div class="footer">© 行迹 JX · 内部管理端，仅供授权人员使用</div>
  </div>
</template>

<style scoped>
.admin-login {
  min-height: 100vh;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px;
}
.brand {
  text-align: center;
  color: #fff;
  margin-bottom: 28px;
}
.logo {
  font-size: 32px;
  font-weight: 800;
  letter-spacing: 2px;
}
.sub {
  margin-top: 6px;
  opacity: 0.7;
  font-size: 13px;
}
.card {
  width: 420px;
  border-radius: 12px;
  padding: 8px 4px;
}
.card h2 {
  margin: 0 0 18px;
  text-align: center;
  color: #303133;
}
.submit {
  width: 100%;
  margin-top: 8px;
}
.tip {
  text-align: center;
  color: #c0c4cc;
  font-size: 12px;
  margin-top: 10px;
}
.footer {
  position: absolute;
  bottom: 24px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 12px;
}
</style>
