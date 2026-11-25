import { defineStore } from 'pinia'
import { login as loginApi, logout as logoutApi } from '../api/auth'
import { getUserMenus } from '../api/menu'
import { getUserById } from '../api/user'
import router from '../router'

/**
 * 用户状态管理Store
 * 管理用户登录状态、用户信息、菜单等全局状态
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    /* 用户信息，从localStorage恢复 */
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    /* 菜单列表 */
    menus: []
  }),
  getters: {
    /* 是否已登录 */
    isLoggedIn: (state) => !!state.userInfo,
    /* 角色ID */
    roleId: (state) => state.userInfo?.roleId,
    /* 用户名 */
    username: (state) => state.userInfo?.username || '',
    /* 头像路径 */
    avatar: (state) => state.userInfo?.avatar || '',
    /* 用户ID */
    userId: (state) => state.userInfo?.id
  },
  actions: {
    /**
     * 用户登录
     * 后端使用Session认证，登录成功后保存用户信息到localStorage
     */
    async login(loginForm) {
      const res = await loginApi(loginForm)
      this.userInfo = res.data
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      return res
    },
    /**
     * 用户退出登录
     * 清除本地存储和Session
     */
    async logout() {
      try {
        await logoutApi()
      } catch (e) {
        // 即使退出接口失败也清除本地状态
      }
      this.userInfo = null
      this.menus = []
      localStorage.removeItem('userInfo')
      router.push('/login')
    },
    /**
     * 获取当前用户的动态菜单
     */
    async fetchUserMenus() {
      try {
        const res = await getUserMenus()
        this.menus = res.data || []
        return this.menus
      } catch (e) {
        this.menus = []
        return []
      }
    },
    /**
     * 从后端重新获取当前用户信息
     */
    async fetchUserInfo() {
      if (!this.userId) return
      try {
        const res = await getUserById(this.userId)
        if (res.data) {
          this.setUserInfo(res.data)
        }
      } catch (e) {
        // use cached userInfo
      }
    },
    /**
     * 更新本地存储的用户信息
     */
    setUserInfo(info) {
      this.userInfo = { ...this.userInfo, ...info }
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
    }
  }
})
