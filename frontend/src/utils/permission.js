import { useUserStore } from '@/store/modules/user'

export function checkPermission(value) {
  if (value && value instanceof Array && value.length > 0) {
    const userStore = useUserStore()
    const permissions = userStore.permissions
    const allPermission = '*:*:*'
    const permissionDatas = value
    const hasPermission = permissions.some(permission => {
      return allPermission === permission || permissionDatas.includes(permission)
    })
    return hasPermission
  }
  return false
}

export function checkRole(value) {
  if (value && value instanceof Array && value.length > 0) {
    const userStore = useUserStore()
    const roles = userStore.roles
    const superAdmin = 'admin'
    const roleDatas = value
    const hasRole = roles.some(role => {
      return superAdmin === role || roleDatas.includes(role)
    })
    return hasRole
  }
  return false
}

export function hasPermi(value) {
  return checkPermission(value)
}

export function hasRole(value) {
  return checkRole(value)
}

export default {
  install(app) {
    app.directive('permission', {
      mounted(el, binding) {
        const { value } = binding
        if (value && value instanceof Array && value.length > 0) {
          const hasPermission = checkPermission(value)
          if (!hasPermission) {
            el.parentNode && el.parentNode.removeChild(el)
          }
        } else {
          throw new Error(`需要设置权限，比如 v-permission="['system:user:add']"`)
        }
      }
    })
    app.directive('role', {
      mounted(el, binding) {
        const { value } = binding
        if (value && value instanceof Array && value.length > 0) {
          const hasRole = checkRole(value)
          if (!hasRole) {
            el.parentNode && el.parentNode.removeChild(el)
          }
        } else {
          throw new Error(`需要设置角色，比如 v-role="['admin']"`)
        }
      }
    })
  }
}
