import { defineStore } from 'pinia'
import { login as apiLogin, getUserMe } from '@/api/auth'

const TOKEN_KEY = 'jx_admin_token'
const REFRESH_KEY = 'jx_admin_refresh_token'
const USER_KEY = 'jx_admin_user_info'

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
        const profile = await getUserMe()
        this.userInfo = { ...this.userInfo, ...profile }
        this.persistUser()
      } catch (e) {
        // 401 已被拦截器处理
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
