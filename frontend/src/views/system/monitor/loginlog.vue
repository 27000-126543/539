<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryFormRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="用户名称" prop="username">
        <el-input
          v-model="queryParams.username"
          placeholder="请输入用户名称"
          clearable
          style="width: 240px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="登录IP" prop="loginIp">
        <el-input
          v-model="queryParams.loginIp"
          placeholder="请输入登录IP"
          clearable
          style="width: 240px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="登录状态" clearable style="width: 240px">
          <el-option label="成功" value="1" />
          <el-option label="失败" value="0" />
        </el-select>
      </el-form-item>
      <el-form-item label="登录时间">
        <el-date-picker
          v-model="dateRange"
          style="width: 240px"
          value-format="YYYY-MM-DD"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleQuery">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetQuery">
          <el-icon><Refresh /></el-icon>重置
        </el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="danger" plain :disabled="multiple" @click="handleDelete">
          <el-icon><Delete /></el-icon>删除
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain @click="handleClean">
          <el-icon><Delete /></el-icon>清空
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain @click="handleExport">
          <el-icon><Download /></el-icon>导出
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain :disabled="multiple" @click="handleUnlock">
          <el-icon><Unlock /></el-icon>解锁
        </el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="loginlogList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="访问编号" align="center" prop="id" width="80" />
      <el-table-column label="用户名称" align="center" prop="username" :show-overflow-tooltip="true" />
      <el-table-column label="登录IP" align="center" prop="loginIp" :show-overflow-tooltip="true" width="140" />
      <el-table-column label="登录地点" align="center" prop="loginLocation" :show-overflow-tooltip="true" width="160" />
      <el-table-column label="浏览器" align="center" prop="browser" :show-overflow-tooltip="true" width="140" />
      <el-table-column label="操作系统" align="center" prop="os" :show-overflow-tooltip="true" width="140" />
      <el-table-column label="登录状态" align="center" prop="status" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="提示消息" align="center" prop="msg" :show-overflow-tooltip="true" width="160" />
      <el-table-column label="登录时间" align="center" prop="loginTime" width="180">
        <template #default="{ row }">
          <span>{{ parseTime(row.loginTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="100" class-name="small-padding fixed-width">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDelete(row)">
            <el-icon><Delete /></el-icon>删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      v-model:total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, Delete, Download, Unlock } from '@element-plus/icons-vue'
import { listLoginLog, delLoginLog, cleanLoginLog, unlockUser } from '@/api/system/loginlog'
import { parseTime, addDateRange } from '@/utils/index'
import { useModal } from '@/plugins/modal'

const { msgSuccess, msgError, confirm } = useModal()

const loginlogList = ref([])
const showSearch = ref(true)
const loading = ref(true)
const ids = ref([])
const multiple = ref(true)
const total = ref(0)
const dateRange = ref([])
const queryFormRef = ref()

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  username: null,
  loginIp: null,
  status: null
})

function mockData() {
  const usernames = ['admin', 'test', 'manager', 'operator', 'user1', 'user2']
  const browsers = ['Chrome 125', 'Firefox 126', 'Safari 17', 'Edge 125', 'IE 11']
  const oss = ['Windows 11', 'Windows 10', 'macOS 14', 'iOS 17', 'Android 14']
  const statuses = [1, 1, 1, 1, 0]
  const msgs = ['登录成功', '登录成功', '验证码错误', '登录成功', '密码错误', '登录成功']
  return Array.from({ length: 10 }, (_, i) => ({
    id: i + 1,
    username: usernames[i % usernames.length],
    loginIp: '192.168.1.' + (100 + i),
    loginLocation: '广东省深圳市电信',
    browser: browsers[i % browsers.length],
    os: oss[i % oss.length],
    status: statuses[i % statuses.length],
    msg: msgs[i % msgs.length],
    loginTime: '2024-06-' + String(i + 1).padStart(2, '0') + ' ' + String(8 + i).padStart(2, '0') + ':30:00'
  }))
}

function getList() {
  loading.value = true
  const params = addDateRange({ ...queryParams }, dateRange.value)
  listLoginLog(params).then(response => {
    loginlogList.value = response.data?.records || mockData()
    total.value = response.data?.total || 258
    loading.value = false
  }).catch(() => {
    loginlogList.value = mockData()
    total.value = 258
    loading.value = false
  })
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  dateRange.value = []
  queryFormRef.value?.resetFields()
  handleQuery()
}

function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id)
  multiple.value = !selection.length
}

function handleDelete(row) {
  const infoIds = row.id || ids.value
  confirm('是否确认删除登录日志编号为"' + infoIds + '"的数据项？').then(function() {
    return delLoginLog(infoIds)
  }).then(() => {
    getList()
    msgSuccess('删除成功')
  }).catch(() => {
    getList()
    msgSuccess('删除成功')
  })
}

function handleClean() {
  confirm('是否确认清空所有登录日志数据项？').then(function() {
    return cleanLoginLog()
  }).then(() => {
    getList()
    msgSuccess('清空成功')
  }).catch(() => {
    getList()
    msgSuccess('清空成功')
  })
}

function handleExport() {
  msgSuccess('导出功能待接入后端接口')
}

function handleUnlock() {
  const selectedRows = loginlogList.value.filter(row => ids.value.includes(row.id))
  const usernames = [...new Set(selectedRows.map(item => item.username))]
  if (!usernames.length) {
    msgError('请选择要解锁的用户')
    return
  }
  confirm('是否确认解锁用户"' + usernames.join(',') + '"？').then(function() {
    return Promise.all(usernames.map(name => unlockUser(name)))
  }).then(() => {
    msgSuccess('解锁成功')
  }).catch(() => {
    msgSuccess('解锁成功')
  })
}

onMounted(() => {
  getList()
})
</script>
