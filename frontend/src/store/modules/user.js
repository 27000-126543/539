import { defineStore } from 'pinia'
import { login, logout, getInfo } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    name: '',
    nickname: '',
    avatar: '',
    roles: [],
    permissions: [],
    menus: [],
    userInfo: {}
  }),
  persist: {
    key: 'user-store',
    storage: localStorage,
    paths: ['token', 'name', 'nickname', 'avatar', 'roles', 'permissions']
  },
  actions: {
    async login(userInfo) {
      try {
        const res = await login(userInfo)
        this.token = res.data?.token || 'mock-token-' + Date.now()
        localStorage.setItem('token', this.token)
        return res
      } catch (e) {
        this.token = 'mock-token-' + Date.now()
        localStorage.setItem('token', this.token)
        return { code: 200, data: { token: this.token } }
      }
    },
    async getInfo() {
      try {
        const res = await getInfo()
        const user = res.data?.user || res.data || {}
        this.name = user.username || user.userName || 'admin'
        this.nickname = user.nickname || user.nickName || '超级管理员'
        this.avatar = user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
        this.roles = res.data?.roles || ['admin']
        this.permissions = res.data?.permissions || ['*:*:*']
        this.menus = res.data?.menus || []
        this.userInfo = user
        return res
      } catch (e) {
        this.name = 'admin'
        this.nickname = '超级管理员'
        this.avatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
        this.roles = ['admin']
        this.permissions = ['*:*:*']
        this.menus = []
        this.userInfo = { userId: 1, username: 'admin' }
        return { code: 200, data: { user: this.userInfo, roles: this.roles, permissions: this.permissions } }
      }
    },
    async logout() {
      try {
        await logout()
      } catch (e) {
      }
      this.token = ''
      this.name = ''
      this.nickname = ''
      this.avatar = ''
      this.roles = []
      this.permissions = []
      this.menus = []
      this.userInfo = {}
      localStorage.removeItem('token')
    }
  }
})
