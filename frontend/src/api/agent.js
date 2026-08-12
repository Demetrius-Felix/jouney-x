import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

/** AI 智能体专用请求实例：生成耗时较长（约 1-2 分钟），超时放宽到 5 分钟 */
const agentRequest = axios.create({
  baseURL: '/api',
  timeout: 300000,
})

agentRequest.interceptors.request.use((config) => {
  const userStore = useUserStore()
  if (userStore.token) {
    config.headers.Authorization = `Bearer ${userStore.token}`
  }
  return config
})

const handleUnauthorized = () => {
  const userStore = useUserStore()
  userStore.logout()
  if (location.pathname !== '/login') {
    location.href = '/login'
  }
}

agentRequest.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    if (res.code === 401) {
      handleUnauthorized()
      return Promise.reject(new Error(res.msg || '未登录'))
    }
    ElMessage.error(res.msg || '请求失败')
    return Promise.reject(new Error(res.msg || '请求失败'))
  },
  (error) => {
    const status = error.response?.status
    if (status === 401) {
      handleUnauthorized()
    } else {
      const detail = error.response?.data?.detail
      ElMessage.error(detail || error.message || '网络异常，请稍后重试')
    }
    return Promise.reject(error)
  },
)

/** AI 行程规划：表单字段 → 智能体工作流 → 完整行程方案 */
export const planAi = (data) => agentRequest.post('/agent/plan', data)
