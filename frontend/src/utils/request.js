import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/modules/user'

const service = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API || '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

let isRelogin = false

service.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    const token = userStore.token
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    if (config.method === 'get' && config.params) {
      const url = config.url + '?' + tansParams(config.params)
      config.url = url.slice(0, -1)
      config.params = {}
    }
    return config
  },
  (error) => {
    console.error('Request Error:', error)
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  (res) => {
    const code = res.data.code || 200
    const msg = res.data.msg || res.data.message || '请求成功'

    if (code === 401) {
      if (!isRelogin) {
        isRelogin = true
        ElMessageBox.confirm(
          '登录状态已过期，您可以继续留在该页面，或者重新登录',
          '系统提示',
          {
            confirmButtonText: '重新登录',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
          .then(async () => {
            isRelogin = false
            const userStore = useUserStore()
            await userStore.logout()
            location.href = '/login'
          })
          .catch(() => {
            isRelogin = false
          })
      }
      return Promise.reject(new Error('无效的会话，或者会话已过期，请重新登录。'))
    } else if (code === 500) {
      ElMessage.error(msg)
      return Promise.reject(new Error(msg))
    } else if (code === 601) {
      ElMessage.warning(msg)
      return Promise.reject(new Error(msg))
    } else if (code !== 200 && code !== 0) {
      ElMessage.error(msg)
      return Promise.reject(new Error(msg))
    } else {
      return res.data
    }
  },
  (error) => {
    console.error('Response Error:', error)
    let { message } = error
    if (message == 'Network Error') {
      message = '后端接口连接异常'
    } else if (message.includes('timeout')) {
      message = '系统接口请求超时'
    } else if (message.includes('Request failed with status code')) {
      message = '系统接口' + message.substr(message.length - 3) + '异常'
    }
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

function tansParams(params) {
  let result = ''
  Object.keys(params).forEach((propName) => {
    const value = params[propName]
    const part = encodeURIComponent(propName) + '='
    if (value !== null && value !== '' && typeof value !== 'undefined') {
      if (typeof value === 'object') {
        Object.keys(value).forEach((key) => {
          const params = propName + '[' + key + ']'
          const subPart = encodeURIComponent(params) + '='
          result += subPart + encodeURIComponent(value[key]) + '&'
        })
      } else {
        result += part + encodeURIComponent(value) + '&'
      }
    }
  })
  return result
}

export default service
