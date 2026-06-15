<template>
  <div class="app-container">
    <el-row :gutter="16" class="mb8">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ stats.total || 0 }}</div>
            <div class="stat-label">客户总数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ stats.todayNew || 0 }}</div>
            <div class="stat-label">今日新增</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ stats.monthNew || 0 }}</div>
            <div class="stat-label">本月新增</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ stats.vipCount || 0 }}</div>
            <div class="stat-label">VIP客户</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="80px">
      <el-form-item label="姓名" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入姓名/手机号" clearable style="width: 200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="等级" prop="level">
        <el-select v-model="queryParams.level" placeholder="客户等级" clearable style="width: 200px">
          <el-option label="普通客户" value="1" />
          <el-option label="银卡客户" value="2" />
          <el-option label="金卡客户" value="3" />
          <el-option label="钻石客户" value="4" />
        </el-select>
      </el-form-item>
      <el-form-item label="来源" prop="source">
        <el-select v-model="queryParams.source" placeholder="客户来源" clearable style="width: 200px">
          <el-option label="线上注册" value="ONLINE" />
          <el-option label="电话咨询" value="PHONE" />
          <el-option label="线下门店" value="STORE" />
          <el-option label="推荐" value="REFERRAL" />
          <el-option label="其他" value="OTHER" />
        </el-select>
      </el-form-item>
      <el-form-item label="创建时间" prop="dateRange">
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
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="customerList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="编号" align="center" prop="customerNo" width="140" />
      <el-table-column label="姓名" align="center" prop="name" width="100" />
      <el-table-column label="手机号" align="center" prop="mobile" width="120" />
      <el-table-column label="等级" align="center" prop="level" width="100">
        <template #default="scope">
          <el-tag :type="getLevelTagType(scope.row.level)">{{ getLevelName(scope.row.level) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="来源" align="center" prop="source" width="100" />
      <el-table-column label="最近联系" align="center" prop="lastContactTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.lastContactTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="240" fixed="right">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="handleDetail(scope.row)">详情</el-button>
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)">编辑</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <Pagination
      v-show="total > 0"
      v-model:total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog :title="title" v-model="open" width="700px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="客户姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入客户姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号码" prop="mobile">
              <el-input v-model="form.mobile" placeholder="请输入手机号码" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="客户等级" prop="level">
              <el-select v-model="form.level" placeholder="请选择客户等级" style="width: 100%">
                <el-option label="普通客户" :value="1" />
                <el-option label="银卡客户" :value="2" />
                <el-option label="金卡客户" :value="3" />
                <el-option label="钻石客户" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客户来源" prop="source">
              <el-select v-model="form.source" placeholder="请选择客户来源" style="width: 100%">
                <el-option label="线上注册" value="ONLINE" />
                <el-option label="电话咨询" value="PHONE" />
                <el-option label="线下门店" value="STORE" />
                <el-option label="推荐" value="REFERRAL" />
                <el-option label="其他" value="OTHER" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
                <el-radio :label="0">未知</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="地址">
              <el-input v-model="form.address" placeholder="请输入地址" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" placeholder="请输入备注" :rows="3" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <el-drawer v-model="detailOpen" title="客户详情" size="60%" direction="rtl">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="客户编号">{{ detailForm.customerNo }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ detailForm.name }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ detailForm.mobile }}</el-descriptions-item>
            <el-descriptions-item label="等级">{{ getLevelName(detailForm.level) }}</el-descriptions-item>
            <el-descriptions-item label="来源">{{ detailForm.source }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ detailForm.gender === 1 ? '男' : detailForm.gender === 2 ? '女' : '未知' }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ detailForm.email }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ parseTime(detailForm.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="地址" :span="2">{{ detailForm.address }}</el-descriptions-item>
            <el-descriptions-item label="备注" :span="2">{{ detailForm.remark }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        <el-tab-pane label="最近交互" name="interaction">
          <el-table :data="interactionList" v-loading="interactionLoading">
            <el-table-column label="渠道" prop="channel" width="120" />
            <el-table-column label="类型" prop="type" width="120" />
            <el-table-column label="内容" prop="content" :show-overflow-tooltip="true" />
            <el-table-column label="时间" prop="createTime" width="180">
              <template #default="scope">
                {{ parseTime(scope.row.createTime) }}
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-drawer>
  </div>
</template>

<script setup name="CustomerList">
import { ref, reactive, onMounted } from 'vue'
import {
  listCustomer, getCustomer, addCustomer, updateCustomer, delCustomer,
  getCustomerDashboard, getCustomerInteractions
} from '@/api/customer/customer'
import { parseTime, addDateRange } from '@/utils/index'
import { useModal } from '@/plugins/modal'

const { msgSuccess, confirm } = useModal()

const queryFormRef = ref()
const formRef = ref()
const loading = ref(true)
const customerList = ref([])
const total = ref(0)
const open = ref(false)
const detailOpen = ref(false)
const title = ref('')
const dateRange = ref([])
const ids = ref([])
const activeTab = ref('basic')
const interactionLoading = ref(false)
const interactionList = ref([])

const stats = reactive({
  total: 0,
  todayNew: 0,
  monthNew: 0,
  vipCount: 0
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: null,
  level: null,
  source: null,
  lifecycle: null,
  beginTime: null,
  endTime: null
})

const form = reactive({
  id: null,
  name: null,
  mobile: null,
  level: 1,
  source: 'ONLINE',
  gender: 0,
  email: null,
  address: null,
  remark: null
})

const detailForm = reactive({
  id: null,
  customerNo: '',
  name: '',
  mobile: '',
  level: 1,
  source: '',
  gender: 0,
  email: '',
  address: '',
  remark: '',
  createTime: ''
})

const rules = {
  name: [{ required: true, message: '客户姓名不能为空', trigger: 'blur' }],
  mobile: [{ required: true, pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/, message: '请输入正确的手机号码', trigger: 'blur' }]
}

const getLevelName = (level) => {
  const map = { 1: '普通客户', 2: '银卡客户', 3: '金卡客户', 4: '钻石客户' }
  return map[level] || '普通客户'
}

const getLevelTagType = (level) => {
  const map = { 1: 'info', 2: '', 3: 'warning', 4: 'danger' }
  return map[level] || 'info'
}

const getStats = () => {
  getCustomerDashboard().then(response => {
    Object.assign(stats, response.data || {})
  }).catch(() => {})
}

const getList = () => {
  loading.value = true
  const params = addDateRange({ ...queryParams }, dateRange.value)
  listCustomer(params).then(response => {
    customerList.value = response.data?.records || []
    total.value = response.data?.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const reset = () => {
  form.id = null
  form.name = null
  form.mobile = null
  form.level = 1
  form.source = 'ONLINE'
  form.gender = 0
  form.email = null
  form.address = null
  form.remark = null
  formRef.value?.resetFields?.()
}

const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

const resetQuery = () => {
  dateRange.value = []
  queryParams.name = null
  queryParams.level = null
  queryParams.source = null
  queryParams.lifecycle = null
  queryFormRef.value?.resetFields?.()
  handleQuery()
}

const handleSelectionChange = (selection) => {
  ids.value = selection.map(item => item.id)
}

const handleAdd = () => {
  reset()
  open.value = true
  title.value = '新增客户'
}

const handleUpdate = (row) => {
  reset()
  getCustomer(row.id).then(response => {
    Object.assign(form, response.data || {})
    open.value = true
    title.value = '编辑客户'
  })
}

const handleDetail = (row) => {
  Object.assign(detailForm, row)
  detailOpen.value = true
  activeTab.value = 'basic'
  loadInteractions(row.id)
}

const loadInteractions = (customerId) => {
  interactionLoading.value = true
  getCustomerInteractions(customerId).then(response => {
    interactionList.value = response.data?.records || response.data || []
    interactionLoading.value = false
  }).catch(() => {
    interactionLoading.value = false
  })
}

const submitForm = () => {
  formRef.value?.validate(valid => {
    if (valid) {
      if (form.id != null) {
        updateCustomer(form).then(() => {
          msgSuccess('修改成功')
          open.value = false
          getList()
        })
      } else {
        addCustomer(form).then(() => {
          msgSuccess('新增成功')
          open.value = false
          getList()
          getStats()
        })
      }
    }
  })
}

const handleDelete = (row) => {
  const delIds = row.id || ids.value.join(',')
  confirm('是否确认删除选中的客户数据？').then(() => {
    return delCustomer(delIds)
  }).then(() => {
    getList()
    getStats()
    msgSuccess('删除成功')
  }).catch(() => {})
}

const cancel = () => {
  open.value = false
  reset()
}

onMounted(() => {
  getStats()
  getList()
})
</script>

<style lang="scss" scoped>
.mb8 { margin-bottom: 12px; }
.app-container { padding: 20px; }
.stat-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
  :deep(.el-card__body) { padding: 20px; }
}
.stat-item { text-align: center; }
.stat-value { font-size: 28px; font-weight: bold; margin-bottom: 8px; }
.stat-label { font-size: 14px; opacity: 0.9; }
</style>
