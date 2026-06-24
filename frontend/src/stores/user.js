import { defineStore } from 'pinia'
import { login as loginApi, register as registerApi, getMentors, getCurrentUser } from '../api/auth'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}'),
    mentors: [],
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    role: (state) => state.userInfo.role || '',
    isMentor: (state) => state.userInfo.role === 'MENTOR',
    isIntern: (state) => state.userInfo.role === 'INTERN',
    userId: (state) => state.userInfo.userId || null,
    userName: (state) => state.userInfo.name || '',
  },

  actions: {
    async login(loginForm) {
      const res = await loginApi(loginForm)
      this.token = res.data.token
      this.userInfo = {
        userId: res.data.userId,
        username: res.data.username,
        name: res.data.name,
        role: res.data.role,
      }
      localStorage.setItem('token', this.token)
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      ElMessage.success('登录成功')
    },

    async register(registerForm) {
      const res = await registerApi(registerForm)
      this.token = res.data.token
      this.userInfo = {
        userId: res.data.userId,
        username: res.data.username,
        name: res.data.name,
        role: res.data.role,
      }
      localStorage.setItem('token', this.token)
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      ElMessage.success('注册成功')
    },

    async fetchMentors() {
      const res = await getMentors()
      this.mentors = res.data
    },

    logout() {
      this.token = ''
      this.userInfo = {}
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      ElMessage.success('已退出登录')
    },
  },
})
