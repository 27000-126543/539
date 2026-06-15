import { defineStore } from 'pinia'
import type { RouteRecordRaw } from 'vue-router'

export interface AppState {
  sidebar: {
    collapsed: boolean
  }
}

export const useAppStore = defineStore('app', {
  state: (): AppState => ({
    sidebar: {
      collapsed: localStorage.getItem('sidebarStatus') ? !!Number(localStorage.getItem('sidebarStatus')) : false
    }
  }),
  actions: {
    toggleSidebar() {
      this.sidebar.collapsed = !this.sidebar.collapsed
      localStorage.setItem('sidebarStatus', this.sidebar.collapsed ? '1' : '0')
    },
    closeSidebar() {
      this.sidebar.collapsed = true
      localStorage.setItem('sidebarStatus', '1')
    }
  }
})

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: {
      userId: 1,
      username: 'admin',
      nickname: '超级管理员',
      avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      roles: ['admin']
    }
  }),
  actions: {
    login() {
      this.token = 'mock-token-' + Date.now()
      localStorage.setItem('token', this.token)
    },
    logout() {
      this.token = ''
      this.userInfo = {
        userId: 0,
        username: '',
        nickname: '',
        avatar: '',
        roles: []
      }
      localStorage.removeItem('token')
    }
  }
})

export const usePermissionStore = defineStore('permission', {
  state: () => ({
    routes: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: 'dashboard/index',
        meta: { title: '仪表盘', icon: 'Odometer' },
        children: [
          {
            path: 'index',
            name: 'DashboardIndex',
            component: 'dashboard/index',
            meta: { title: '首页', icon: 'HomeFilled' }
          },
          {
            path: 'realtime',
            name: 'Realtime',
            component: 'dashboard/realtime',
            meta: { title: '实时监控', icon: 'Monitor' }
          }
        ]
      },
      {
        path: '/customer',
        name: 'Customer',
        component: 'Layout',
        meta: { title: '客户管理', icon: 'User' },
        children: [
          {
            path: 'list',
            name: 'CustomerList',
            component: 'customer/list',
            meta: { title: '客户列表', icon: 'UserFilled' }
          },
          {
            path: 'tag',
            name: 'CustomerTag',
            component: 'customer/tag',
            meta: { title: '客户标签', icon: 'CollectionTag' }
          }
        ]
      },
      {
        path: '/channel',
        name: 'Channel',
        component: 'Layout',
        meta: { title: '渠道管理', icon: 'Connection' },
        children: [
          {
            path: 'config',
            name: 'ChannelConfig',
            component: 'channel/config',
            meta: { title: '渠道配置', icon: 'Setting' }
          },
          {
            path: 'session',
            name: 'ChannelSession',
            component: 'channel/session',
            meta: { title: '会话管理', icon: 'ChatLineRound' }
          }
        ]
      },
      {
        path: '/workorder',
        name: 'WorkOrder',
        component: 'Layout',
        meta: { title: '工单管理', icon: 'Tickets' },
        children: [
          {
            path: 'list',
            name: 'WorkOrderList',
            component: 'workorder/list',
            meta: { title: '工单列表', icon: 'Document' }
          },
          {
            path: 'flow',
            name: 'WorkOrderFlow',
            component: 'workorder/flow',
            meta: { title: '工单流程', icon: 'Share' }
          }
        ]
      },
      {
        path: '/system',
        name: 'System',
        component: 'Layout',
        meta: { title: '系统管理', icon: 'Tools' },
        children: [
          {
            path: 'user',
            name: 'SysUser',
            component: 'system/user',
            meta: { title: '用户管理', icon: 'Avatar' }
          },
          {
            path: 'role',
            name: 'SysRole',
            component: 'system/role',
            meta: { title: '角色管理', icon: 'UserCircle' }
          },
          {
            path: 'menu',
            name: 'SysMenu',
            component: 'system/menu',
            meta: { title: '菜单管理', icon: 'Menu' }
          }
        ]
      }
    ] as any[]
  }),
  getters: {
    menuRoutes: (state) => state.routes
  }
})
