import { defineStore } from 'pinia'

export const useAppStore = defineStore('app', {
  state: () => ({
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
