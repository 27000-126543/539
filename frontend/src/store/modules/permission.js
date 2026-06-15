import { defineStore } from 'pinia'
import { constantRoutes } from '@/router'

const Layout = () => import('@/layout/index.vue')

function loadView(component) {
  if (component === 'Layout') {
    return Layout
  }
  const modules = import.meta.glob('@/views/**/*.vue')
  const viewPath = `/src/views/${component}.vue`
  if (modules[viewPath]) {
    return modules[viewPath]
  }
  const altPath = `/src/views/${component}/index.vue`
  if (modules[altPath]) {
    return modules[altPath]
  }
  return () => import('@/views/404/index.vue')
}

function filterAsyncRoutes(routes) {
  const res = []
  routes.forEach(route => {
    const tmp = { ...route }
    if (tmp.component) {
      tmp.component = loadView(tmp.component)
    }
    if (tmp.children && tmp.children.length) {
      tmp.children = filterAsyncRoutes(tmp.children)
    }
    res.push(tmp)
  })
  return res
}

function transformMenuToRoutes(menus) {
  const routes = []
  menus.forEach(menu => {
    const route = {
      path: menu.path,
      name: menu.name,
      component: menu.component,
      redirect: menu.redirect || undefined,
      meta: {
        title: menu.title || menu.name,
        icon: menu.icon,
        hidden: menu.hidden || false,
        noCache: menu.noCache || false,
        affix: menu.affix || false,
        breadcrumb: menu.breadcrumb !== false,
        menuId: menu.id
      }
    }
    if (menu.children && menu.children.length) {
      route.children = transformMenuToRoutes(menu.children)
    }
    routes.push(route)
  })
  return routes
}

function getVisibleRoutes(routes) {
  return routes.filter(route => {
    if (route.meta && route.meta.hidden) {
      return false
    }
    if (route.children && route.children.length) {
      route.children = getVisibleRoutes(route.children)
    }
    return true
  })
}

export const usePermissionStore = defineStore('permission', {
  state: () => ({
    routes: [...constantRoutes],
    addRoutes: [],
    sidebarRouters: getVisibleRoutes([...constantRoutes])
  }),
  getters: {
    menuRoutes: (state) => state.sidebarRouters
  },
  actions: {
    async generateRoutes(menus) {
      let accessedRoutes = []
      if (menus && menus.length > 0) {
        try {
          const routeData = transformMenuToRoutes(menus)
          accessedRoutes = filterAsyncRoutes(routeData)
          this.addRoutes = accessedRoutes
          this.routes = constantRoutes.concat(accessedRoutes)
          this.sidebarRouters = getVisibleRoutes([...this.routes])
        } catch (e) {
          console.warn('后端菜单加载失败，使用默认菜单', e)
          accessedRoutes = []
          this.routes = [...constantRoutes]
          this.sidebarRouters = getVisibleRoutes([...constantRoutes])
        }
      } else {
        this.routes = [...constantRoutes]
        this.sidebarRouters = getVisibleRoutes([...constantRoutes])
      }
      return accessedRoutes
    },
    setRoutes(routes) {
      this.addRoutes = routes
      this.routes = constantRoutes.concat(routes)
      this.sidebarRouters = getVisibleRoutes([...this.routes])
    },
    resetRoutes() {
      this.routes = [...constantRoutes]
      this.addRoutes = []
      this.sidebarRouters = getVisibleRoutes([...constantRoutes])
    }
  }
})
