import { defineStore } from 'pinia'
import { login as apiLogin, getUserMe } from '@/api/auth'

const TOKEN_KEY = 'jx_token'
const REFRESH_KEY = 'jx_refresh_token'
const USER_KEY = 'jx_user_info'

function loadUserInfo() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch (e) {
    return null
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    refreshToken: localStorage.getItem(REFRESH_KEY) || '',
    // 持久化用户信息（含 role），保证刷新后路由守卫可同步判断管理员身份
    userInfo: loadUserInfo(),
  }),
  getters: {
    isLogin: (state) => !!state.token,
    isAdmin: (state) => state.userInfo?.role === 1,
  },
  actions: {
    persistUser() {
      localStorage.setItem(USER_KEY, JSON.stringify(this.userInfo || {}))
    },
    setTokens(data) {
      this.token = data.accessToken
      this.refreshToken = data.refreshToken
      localStorage.setItem(TOKEN_KEY, this.token)
      localStorage.setItem(REFRESH_KEY, this.refreshToken)
    },
    async login(form) {
      const data = await apiLogin(form)
      this.setTokens(data)
      this.userInfo = { userId: data.userId, username: data.username, role: data.role }
      this.persistUser()
      return data
    },
    async fetchMe() {
      try {
        // 合并资料（保留登录时已有的 role，UserVO 不含 role 字段）
        const profile = await getUserMe()
        this.userInfo = { ...this.userInfo, ...profile }
        this.persistUser()
      } catch (e) {
        // 401 由拦截器统一处理
      }
    },
    logout() {
      this.token = ''
      this.refreshToken = ''
      this.userInfo = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(REFRESH_KEY)
      localStorage.removeItem(USER_KEY)
    },
  },
})
