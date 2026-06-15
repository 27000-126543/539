import dayjs from 'dayjs'

export function parseTime(time, pattern = 'YYYY-MM-DD HH:mm:ss') {
  if (!time) return ''
  return dayjs(time).format(pattern)
}

export function formatTime(time, option) {
  if (!time) return ''
  const t = dayjs(time)
  const now = dayjs()
  const diff = (now.valueOf() - t.valueOf()) / 1000

  if (diff < 30) return '刚刚'
  if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
  if (diff < 3600 * 24) return Math.floor(diff / 3600) + '小时前'
  if (diff < 3600 * 24 * 2) return '1天前'

  if (option) return parseTime(time, option)
  return parseTime(time, 'YYYY-MM-DD')
}

export function formatMoney(value, currency = '¥', decimals = 2) {
  if (value === null || value === undefined || isNaN(value)) return '-'
  const number = Number(value).toFixed(decimals)
  const parts = number.split('.')
  parts[0] = parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ',')
  return currency + parts.join('.')
}

export function formatNumber(num, decimals = 0) {
  if (num === null || num === undefined || isNaN(num)) return '-'
  return Number(num).toLocaleString('zh-CN', {
    minimumFractionDigits: decimals,
    maximumFractionDigits: decimals
  })
}

export function addDateRange(params, dateRange, propName) {
  const search = params
  search.params = typeof search.params === 'object' && search.params !== null && !Array.isArray(search.params) ? search.params : {}
  dateRange = Array.isArray(dateRange) ? dateRange : []
  if (typeof propName === 'undefined') {
    search.params['beginTime'] = dateRange[0] || null
    search.params['endTime'] = dateRange[1] || null
  } else {
    search.params['begin' + propName] = dateRange[0] || null
    search.params['end' + propName] = dateRange[1] || null
  }
  return search
}

export function handleTree(data, id, parentId, children) {
  const config = {
    id: id || 'id',
    parentId: parentId || 'parentId',
    childrenList: children || 'children'
  }
  const childrenListMap = {}
  const nodeIds = {}
  const tree = []

  for (const d of data) {
    const parentVal = d[config.parentId]
    if (childrenListMap[parentVal] == null) {
      childrenListMap[parentVal] = []
    }
    nodeIds[d[config.id]] = d
    childrenListMap[parentVal].push(d)
  }

  for (const d of data) {
    const parentVal = d[config.parentId]
    if (nodeIds[parentVal] == null) {
      tree.push(d)
    }
  }

  for (const t of tree) {
    adaptToChildrenList(t)
  }

  function adaptToChildrenList(o) {
    if (childrenListMap[o[config.id]] !== null) {
      o[config.childrenList] = childrenListMap[o[config.id]]
    }
    if (o[config.childrenList]) {
      for (const c of o[config.childrenList]) {
        adaptToChildrenList(c)
      }
    }
  }

  return tree
}

export function downloadExcel(res, name) {
  const blob = new Blob([res], {
    type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8'
  })
  const filename = name + dayjs().format('YYYYMMDD') + '.xlsx'
  const link = document.createElement('a')
  const href = window.URL.createObjectURL(blob)
  link.href = href
  link.download = decodeURIComponent(filename)
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(href)
}

export function downloadZip(res, name) {
  const blob = new Blob([res], {
    type: 'application/zip;charset=utf-8'
  })
  const filename = name + dayjs().format('YYYYMMDD') + '.zip'
  const link = document.createElement('a')
  const href = window.URL.createObjectURL(blob)
  link.href = href
  link.download = decodeURIComponent(filename)
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(href)
}

export function deepClone(obj) {
  if (obj === null || typeof obj !== 'object') return obj
  if (obj instanceof Date) return new Date(obj.getTime())
  if (obj instanceof Array) return obj.map(item => deepClone(item))
  if (obj instanceof Object) {
    const copy = {}
    for (const key in obj) {
      if (obj.hasOwnProperty(key)) {
        copy[key] = deepClone(obj[key])
      }
    }
    return copy
  }
  return obj
}

export function debounce(fn, wait = 500) {
  let timer = null
  return function (...args) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => {
      fn.apply(this, args)
    }, wait)
  }
}

export function throttle(fn, wait = 500) {
  let lastTime = 0
  return function (...args) {
    const now = Date.now()
    if (now - lastTime > wait) {
      lastTime = now
      fn.apply(this, args)
    }
  }
}

export function generateUUID() {
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function (c) {
    const r = Math.random() * 16 | 0
    const v = c === 'x' ? r : (r & 0x3 | 0x8)
    return v.toString(16)
  })
}
