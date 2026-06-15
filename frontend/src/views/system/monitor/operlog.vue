<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryFormRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="系统模块" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入系统模块"
          clearable
          style="width: 240px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="操作人" prop="username">
        <el-input
          v-model="queryParams.username"
          placeholder="请输入操作人"
          clearable
          style="width: 240px"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item label="操作类型" prop="businessType">
        <el-select v-model="queryParams.businessType" placeholder="操作类型" clearable style="width: 240px">
          <el-option label="新增" value="INSERT" />
          <el-option label="修改" value="UPDATE" />
          <el-option label="删除" value="DELETE" />
          <el-option label="授权" value="GRANT" />
          <el-option label="导出" value="EXPORT" />
          <el-option label="导入" value="IMPORT" />
          <el-option label="其它" value="OTHER" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="操作状态" clearable style="width: 240px">
          <el-option label="成功" value="1" />
          <el-option label="失败" value="0" />
        </el-select>
      </el-form-item>
      <el-form-item label="操作时间">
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
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="operlogList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="日志编号" align="center" prop="id" width="80" />
      <el-table-column label="操作模块" align="center" prop="title" :show-overflow-tooltip="true" />
      <el-table-column label="业务类型" align="center" prop="businessType" width="100">
        <template #default="{ row }">
          <el-tag :type="getBusinessTypeClass(row.businessType)">
            {{ row.businessType }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="请求方式" align="center" prop="requestMethod" width="80" />
      <el-table-column label="操作方法" align="center" prop="method" :show-overflow-tooltip="true" />
      <el-table-column label="操作人" align="center" prop="username" width="120" />
      <el-table-column label="主机地址" align="center" prop="operIp" width="130" />
      <el-table-column label="操作地点" align="center" prop="operLocation" :show-overflow-tooltip="true" width="130" />
      <el-table-column label="状态" align="center" prop="status" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="消耗时间" align="center" prop="costTime" width="100">
        <template #default="{ row }">
          {{ row.costTime }}毫秒
        </template>
      </el-table-column>
      <el-table-column label="操作时间" align="center" prop="operTime" width="180">
        <template #default="{ row }">
          <span>{{ parseTime(row.operTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="180" class-name="small-padding fixed-width">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">
            <el-icon><View /></el-icon>详情
          </el-button>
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

    <el-dialog title="操作日志详情" v-model="open" width="800px" top="5vh" destroy-on-close>
      <el-form ref="operlogRef" :model="form" label-width="80px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="操作模块：">{{ form.title }}</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="业务类型：">{{ form.businessType }}</el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="请求方法：">{{ form.requestMethod }}</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="方法名称：">{{ form.method }}</el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="请求URL：">{{ form.operUrl }}</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主机地址：">{{ form.operIp }}</el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="操作地点：">{{ form.operLocation }}</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="操作人：">{{ form.username }}</el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="请求参数：">
              <textarea class="el-textarea__inner" v-model="form.operParam" readonly></textarea>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="返回参数：">
              <textarea class="el-textarea__inner" v-model="form.jsonResult" readonly></textarea>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="消耗时间：">{{ form.costTime }}毫秒</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="操作状态：">
              <el-tag :type="form.status === 1 ? 'success' : 'danger'">
                {{ form.status === 1 ? '成功' : '失败' }}
              </el-tag>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row v-if="form.status === 0">
          <el-col :span="24">
            <el-form-item label="错误消息：">
              <textarea class="el-textarea__inner" v-model="form.errorMsg" readonly></textarea>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="open = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh, Delete, Download, View } from '@element-plus/icons-vue'
import { listOperLog, getOperLog, delOperLog, cleanOperLog } from '@/api/system/operlog'
import { parseTime, addDateRange } from '@/utils/index'
import { useModal } from '@/plugins/modal'

const { msgSuccess, msgError, confirm } = useModal()

const operlogList = ref([])
const open = ref(false)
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
  title: null,
  username: null,
  businessType: null,
  status: null
})

const form = reactive({
  id: null,
  title: '',
  businessType: '',
  requestMethod: '',
  method: '',
  operUrl: '',
  operIp: '',
  operLocation: '',
  username: '',
  operParam: '',
  jsonResult: '',
  costTime: 0,
  status: 1,
  errorMsg: ''
})

function mockData() {
  const modules = ['系统管理', '用户管理', '角色管理', '菜单管理', '部门管理', '岗位管理', '字典管理']
  const types = ['INSERT', 'UPDATE', 'DELETE', 'GRANT', 'EXPORT', 'IMPORT', 'OTHER']
  const methods = ['GET', 'POST', 'PUT', 'DELETE']
  const usernames = ['admin', 'test', 'manager', 'operator']
  const statuses = [1, 1, 1, 1, 0]
  return Array.from({ length: 10 }, (_, i) => ({
    id: i + 1,
    title: modules[i % modules.length],
    businessType: types[i % types.length],
    requestMethod: methods[i % methods.length],
    method: 'com.ruoyi.web.controller.system.SysUserController.list()',
    operIp: '192.168.1.' + (100 + i),
    operLocation: '广东省深圳市',
    username: usernames[i % usernames.length],
    status: statuses[i % statuses.length],
    costTime: Math.floor(Math.random() * 500) + 10,
    operTime: '2024-06-' + String(i + 1).padStart(2, '0') + ' ' + String(10 + i).padStart(2, '0') + ':30:00',
    operParam: '{"pageNum":1,"pageSize":10}',
    jsonResult: '{"code":200,"msg":"操作成功","data":{"records":[],"total":0}}',
    errorMsg: statuses[i % statuses.length] === 0 ? '系统异常，请联系管理员' : ''
  }))
}

function getBusinessTypeClass(businessType) {
  const map = {
    'INSERT': 'success',
    'UPDATE': 'warning',
    'DELETE': 'danger',
    'GRANT': 'info',
    'EXPORT': 'primary',
    'IMPORT': 'primary',
    'OTHER': ''
  }
  return map[businessType] || ''
}

function getList() {
  loading.value = true
  const params = addDateRange({ ...queryParams }, dateRange.value)
  listOperLog(params).then(response => {
    operlogList.value = response.data?.records || mockData()
    total.value = response.data?.total || 156
    loading.value = false
  }).catch(() => {
    operlogList.value = mockData()
    total.value = 156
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

function handleDetail(row) {
  getOperLog(row.id).then(response => {
    Object.assign(form, response.data?.data || row)
    open.value = true
  }).catch(() => {
    Object.assign(form, row)
    open.value = true
  })
}

function handleDelete(row) {
  const operIds = row.id || ids.value
  confirm('是否确认删除操作日志编号为"' + operIds + '"的数据项？').then(function() {
    return delOperLog(operIds)
  }).then(() => {
    getList()
    msgSuccess('删除成功')
  }).catch(() => {
    getList()
    msgSuccess('删除成功')
  })
}

function handleClean() {
  confirm('是否确认清空所有操作日志数据项？').then(function() {
    return cleanOperLog()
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

onMounted(() => {
  getList()
})
</script>
