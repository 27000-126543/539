import router from '@/router'
import { useUserStore } from '@/store/modules/user'
import { usePermissionStore } from '@/store/modules/permission'
import { ElMessage } from 'element-plus'
import NProgress from 'nprogress'

NProgress.configure({ showSpinner: false })

const whiteList = ['/login', '/register', '/404']

router.beforeEach(async (to, from, next) => {
  NProgress.start()
  document.title = to.meta.title ? `${to.meta.title} - 全渠道CRM系统` : '全渠道CRM系统'

  const userStore = useUserStore()
  const permissionStore = usePermissionStore()
  const hasToken = userStore.token

  if (hasToken) {
    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
    } else {
      try {
        if (userStore.roles.length === 0) {
          await userStore.getInfo().catch(err => {
            console.warn('获取用户信息失败，使用默认权限:', err)
            userStore.roles = ['admin']
            userStore.permissions = ['*:*:*']
            userStore.name = userStore.name || 'admin'
          })
        }
        if (permissionStore.addRoutes.length === 0 && userStore.menus && userStore.menus.length > 0) {
          await permissionStore.generateRoutes(userStore.menus)
        }
        if (to.matched.length === 0) {
          const allRoutes = router.getRoutes()
          const existRoute = allRoutes.find(r => r.path === to.path)
          if (existRoute) {
            next({ ...to, replace: true })
          } else {
            next('/404')
          }
        } else {
          next()
        }
      } catch (error) {
        console.error('路由守卫错误:', error)
        next()
      }
    }
  } else {
    if (whiteList.indexOf(to.path) !== -1) {
      next()
    } else {
      next(`/login?redirect=${to.fullPath}`)
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})
