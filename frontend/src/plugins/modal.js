import { ElMessage, ElMessageBox } from 'element-plus'
import { addDateRange, downloadExcel, downloadZip, parseTime } from '@/utils/index'

export default {
  install(app) {
    app.config.globalProperties.$modal = {
      msgSuccess(message) {
        ElMessage.success(message || '操作成功')
      },
      msgError(message) {
        ElMessage.error(message || '操作失败')
      },
      msgWarning(message) {
        ElMessage.warning(message || '警告')
      },
      msgInfo(message) {
        ElMessage.info(message || '提示')
      },
      confirm(message, title = '提示', options = {}) {
        return ElMessageBox.confirm(message, title, {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
          ...options
        })
      }
    }

    app.config.globalProperties.addDateRange = addDateRange
    app.config.globalProperties.parseTime = parseTime
    app.config.globalProperties.download = downloadExcel

    app.config.globalProperties.resetForm = (refName) => {
      const refs = app._instance?.refs || {}
      if (refs[refName]) {
        refs[refName].resetFields?.()
      }
    }
  }
}

export function useModal() {
  return {
    msgSuccess: (msg) => ElMessage.success(msg || '操作成功'),
    msgError: (msg) => ElMessage.error(msg || '操作失败'),
    msgWarning: (msg) => ElMessage.warning(msg || '警告'),
    confirm: (msg, title = '提示', opts = {}) =>
      ElMessageBox.confirm(msg, title, {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        ...opts
      })
  }
}
