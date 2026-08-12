<script setup>
import { ref, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register, sendCode } from '@/api/auth'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeTab = ref('login')
const loading = ref(false)
const countdown = ref(0)

const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({ username: '', password: '', phone: '', code: '', nickname: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名/手机号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  phone: [{ required: true, pattern: /^1\d{10}$/, message: '手机号格式不正确', trigger: 'blur' }],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
}

const doLogin = async () => {
  if (!loginForm.username || !loginForm.password) {
    return ElMessage.warning('请输入用户名和密码')
  }
  loading.value = true
  try {
    await userStore.login(loginForm)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/')
  } finally {
    loading.value = false
  }
}

const doRegister = async () => {
  if (!registerForm.username || !registerForm.password || !registerForm.phone || !registerForm.code) {
    return ElMessage.warning('请填写完整注册信息')
  }
  if (registerForm.password.length < 6) {
    return ElMessage.warning('密码长度至少6位')
  }
  loading.value = true
  try {
    const data = await register(registerForm)
    userStore.setTokens(data)
    userStore.userInfo = { userId: data.userId, username: data.username, role: data.role }
    ElMessage.success('注册成功')
    router.push(route.query.redirect || '/')
  } finally {
    loading.value = false
  }
}

const doSendCode = async () => {
  if (!/^1\d{10}$/.test(registerForm.phone)) {
    return ElMessage.warning('请先输入正确的手机号')
  }
  const data = await sendCode({ target: registerForm.phone, scene: 'REGISTER', channel: 'SMS' })
  if (data) {
    ElMessage.success(`验证码已发送（开发模式）：${data}`)
  } else {
    ElMessage.success('验证码已发送，请注意查收')
  }
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) clearInterval(timer)
  }, 1000)
}
</script>

<template>
  <div class="login-page">
    <el-card class="login-card">
      <div class="login-title">
        <div class="logo">行迹 JX</div>
        <div class="slogan">智能旅行服务平台</div>
      </div>
      <el-tabs v-model="activeTab" stretch>
        <el-tab-pane label="登录" name="login">
          <el-form label-position="top" @keyup.enter="doLogin">
            <el-form-item label="用户名 / 手机号" :rules="rules.username">
              <el-input v-model="loginForm.username" placeholder="请输入用户名或手机号" size="large" />
            </el-form-item>
            <el-form-item label="密码" :rules="rules.password">
              <el-input v-model="loginForm.password" type="password" show-password placeholder="请输入密码" size="large" />
            </el-form-item>
            <el-button type="primary" size="large" class="submit" :loading="loading" @click="doLogin">
              登 录
            </el-button>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <el-form label-position="top">
            <el-form-item label="用户名" :rules="rules.username">
              <el-input v-model="registerForm.username" placeholder="4-20位用户名" size="large" />
            </el-form-item>
            <el-form-item label="密码" :rules="rules.password">
              <el-input v-model="registerForm.password" type="password" show-password placeholder="至少6位" size="large" />
            </el-form-item>
            <el-form-item label="昵称（选填）">
              <el-input v-model="registerForm.nickname" placeholder="昵称" size="large" />
            </el-form-item>
            <el-form-item label="手机号" :rules="rules.phone">
              <el-input v-model="registerForm.phone" placeholder="用于接收验证码" size="large" />
            </el-form-item>
            <el-form-item label="验证码" :rules="rules.code">
              <div class="code-row">
                <el-input v-model="registerForm.code" placeholder="6位验证码" size="large" />
                <el-button size="large" :disabled="countdown > 0" @click="doSendCode">
                  {{ countdown > 0 ? `${countdown}s 后重发` : '获取验证码' }}
                </el-button>
              </div>
            </el-form-item>
            <el-button type="primary" size="large" class="submit" :loading="loading" @click="doRegister">
              注 册
            </el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<style scoped>
.login-page {
  min-height: calc(100vh - 60px);
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #0a4ad0 0%, #1a66ff 55%, #4d8bff 100%);
}
.login-card {
  width: 420px;
  border-radius: 12px;
}
.login-title {
  text-align: center;
  margin-bottom: 12px;
}
.logo {
  font-size: 28px;
  font-weight: 800;
  color: var(--jx-primary);
}
.slogan {
  color: var(--jx-text-muted);
  font-size: 13px;
  margin-top: 4px;
}
.submit {
  width: 100%;
  margin-top: 8px;
}
.code-row {
  display: flex;
  gap: 8px;
  width: 100%;
}
.tip {
  text-align: center;
  color: #c0c4cc;
  font-size: 12px;
  margin-top: 8px;
}
</style>
