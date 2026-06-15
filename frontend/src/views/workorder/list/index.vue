<template>
  <div class="app-container">
    <el-row :gutter="16" class="mb8">
      <el-col :span="4">
        <el-card class="stat-card stat-draft">
          <div class="stat-value">{{ stats.draftCount || 0 }}</div>
          <div class="stat-label">草稿</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card stat-pending">
          <div class="stat-value">{{ stats.pendingCount || 0 }}</div>
          <div class="stat-label">待审批</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card stat-processing">
          <div class="stat-value">{{ stats.processingCount || 0 }}</div>
          <div class="stat-label">处理中</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card stat-completed">
          <div class="stat-value">{{ stats.completedCount || 0 }}</div>
          <div class="stat-label">已完成</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card stat-urgent">
          <div class="stat-value">{{ stats.urgentCount || 0 }}</div>
          <div class="stat-label">紧急</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="stat-card stat-total">
          <div class="stat-value">{{ stats.totalCount || 0 }}</div>
          <div class="stat-label">全部工单</div>
        </el-card>
      </el-col>
    </el-row>

    <el-form :model="queryParams" ref="queryFormRef" :inline="true" label-width="80px">
      <el-form-item label="工单编号" prop="workOrderNo">
        <el-input v-model="queryParams.workOrderNo" placeholder="请输入工单编号" clearable style="width: 200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="标题" prop="title">
        <el-input v-model="queryParams.title" placeholder="请输入标题" clearable style="width: 200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="类型" prop="type">
        <el-select v-model="queryParams.type" placeholder="工单类型" clearable style="width: 160px">
          <el-option label="咨询" value="CONSULT" />
          <el-option label="投诉" value="COMPLAINT" />
          <el-option label="建议" value="SUGGESTION" />
          <el-option label="故障" value="FAULT" />
          <el-option label="其他" value="OTHER" />
        </el-select>
      </el-form-item>
      <el-form-item label="优先级" prop="priority">
        <el-select v-model="queryParams.priority" placeholder="优先级" clearable style="width: 160px">
          <el-option label="低" value="1" />
          <el-option label="中" value="2" />
          <el-option label="高" value="3" />
          <el-option label="紧急" value="4" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="工单状态" clearable style="width: 160px">
          <el-option label="草稿" value="DRAFT" />
          <el-option label="待审批" value="PENDING" />
          <el-option label="处理中" value="PROCESSING" />
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="已关闭" value="CLOSED" />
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

    <el-table v-loading="loading" :data="workOrderList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="工单编号" align="center" prop="workOrderNo" width="140" fixed="left" />
      <el-table-column label="标题" align="center" prop="title" :show-overflow-tooltip="true" min-width="180" />
      <el-table-column label="类型" align="center" prop="type" width="90">
        <template #default="scope">
          <el-tag :type="getTypeTagType(scope.row.type)">{{ getTypeName(scope.row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="优先级" align="center" prop="priority" width="90">
        <template #default="scope">
          <el-tag :type="getPriorityTagType(scope.row.priority)">{{ getPriorityName(scope.row.priority) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="客户" align="center" prop="customerName" width="100" />
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag :type="getStatusTagType(scope.row.status)">{{ getStatusName(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="处理人" align="center" prop="handlerName" width="100" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="240" fixed="right">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="handleDetail(scope.row)">详情</el-button>
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-if="scope.row.status === 'DRAFT'">编辑</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-if="scope.row.status === 'DRAFT'">删除</el-button>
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
            <el-form-item label="工单标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入工单标题" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工单类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择工单类型" style="width: 100%">
                <el-option label="咨询" value="CONSULT" />
                <el-option label="投诉" value="COMPLAINT" />
                <el-option label="建议" value="SUGGESTION" />
                <el-option label="故障" value="FAULT" />
                <el-option label="其他" value="OTHER" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="优先级" prop="priority">
              <el-select v-model="form.priority" placeholder="请选择优先级" style="width: 100%">
                <el-option label="低" :value="1" />
                <el-option label="中" :value="2" />
                <el-option label="高" :value="3" />
                <el-option label="紧急" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联客户">
              <el-input v-model="form.customerName" placeholder="输入客户姓名/手机号搜索" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="问题描述" prop="description">
              <el-input v-model="form.description" type="textarea" placeholder="请详细描述问题" :rows="6" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" @click="submitForm('DRAFT')">保存草稿</el-button>
          <el-button type="success" @click="submitForm('PENDING')">提交审批</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog title="工单详情" v-model="detailOpen" width="800px" append-to-body>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="工单编号">{{ detailForm.workOrderNo }}</el-descriptions-item>
            <el-descriptions-item label="标题">{{ detailForm.title }}</el-descriptions-item>
            <el-descriptions-item label="类型">{{ getTypeName(detailForm.type) }}</el-descriptions-item>
            <el-descriptions-item label="优先级">{{ getPriorityName(detailForm.priority) }}</el-descriptions-item>
            <el-descriptions-item label="状态">{{ getStatusName(detailForm.status) }}</el-descriptions-item>
            <el-descriptions-item label="客户">{{ detailForm.customerName }}</el-descriptions-item>
            <el-descriptions-item label="创建人">{{ detailForm.createByName }}</el-descriptions-item>
            <el-descriptions-item label="处理人">{{ detailForm.handlerName }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ parseTime(detailForm.createTime) }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ parseTime(detailForm.updateTime) }}</el-descriptions-item>
            <el-descriptions-item label="问题描述" :span="2">{{ detailForm.description }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        <el-tab-pane label="审批历史" name="history">
          <el-timeline>
            <el-timeline-item
              v-for="item in approvalHistory"
              :key="item.id"
              :timestamp="parseTime(item.createTime)"
              :type="item.action === 'APPROVE' ? 'success' : item.action === 'REJECT' ? 'danger' : 'primary'"
            >
              <h4>{{ getApprovalActionName(item.action) }} - {{ item.nodeName }}</h4>
              <p>操作人：{{ item.approverName }}</p>
              <p v-if="item.comment">意见：{{ item.comment }}</p>
            </el-timeline-item>
          </el-timeline>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
  </div>
</template>

<script setup name="WorkOrderList">
import { ref, reactive, onMounted } from 'vue'
import {
  listWorkOrder, getWorkOrder, addWorkOrder, updateWorkOrder, delWorkOrder,
  getWorkOrderDashboard, getApprovalHistory, submitApproval
} from '@/api/workorder/workorder'
import { parseTime, addDateRange } from '@/utils/index'
import { useModal } from '@/plugins/modal'

const { msgSuccess, confirm } = useModal()

const queryFormRef = ref()
const formRef = ref()
const loading = ref(true)
const workOrderList = ref([])
const total = ref(0)
const open = ref(false)
const detailOpen = ref(false)
const title = ref('')
const dateRange = ref([])
const ids = ref([])
const activeTab = ref('basic')
const approvalHistory = ref([])

const stats = reactive({
  draftCount: 0,
  pendingCount: 0,
  processingCount: 0,
  completedCount: 0,
  urgentCount: 0,
  totalCount: 0
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  workOrderNo: null,
  title: null,
  type: null,
  priority: null,
  status: null,
  beginTime: null,
  endTime: null
})

const form = reactive({
  id: null,
  title: null,
  type: 'CONSULT',
  priority: 2,
  customerId: null,
  customerName: null,
  description: null
})

const detailForm = reactive({
  id: null,
  workOrderNo: '',
  title: '',
  type: '',
  priority: 1,
  status: '',
  customerName: '',
  createByName: '',
  handlerName: '',
  createTime: '',
  updateTime: '',
  description: ''
})

const rules = {
  title: [{ required: true, message: '工单标题不能为空', trigger: 'blur' }],
  type: [{ required: true, message: '工单类型不能为空', trigger: 'change' }],
  priority: [{ required: true, message: '优先级不能为空', trigger: 'change' }],
  description: [{ required: true, message: '问题描述不能为空', trigger: 'blur' }]
}

const getTypeName = (type) => {
  const map = { CONSULT: '咨询', COMPLAINT: '投诉', SUGGESTION: '建议', FAULT: '故障', OTHER: '其他' }
  return map[type] || type
}

const getTypeTagType = (type) => {
  const map = { CONSULT: 'primary', COMPLAINT: 'danger', SUGGESTION: 'success', FAULT: 'warning', OTHER: 'info' }
  return map[type] || 'info'
}

const getPriorityName = (priority) => {
  const map = { 1: '低', 2: '中', 3: '高', 4: '紧急' }
  return map[priority] || '中'
}

const getPriorityTagType = (priority) => {
  const map = { 1: 'info', 2: '', 3: 'warning', 4: 'danger' }
  return map[priority] || ''
}

const getStatusName = (status) => {
  const map = { DRAFT: '草稿', PENDING: '待审批', PROCESSING: '处理中', COMPLETED: '已完成', CLOSED: '已关闭' }
  return map[status] || status
}

const getStatusTagType = (status) => {
  const map = { DRAFT: 'info', PENDING: 'warning', PROCESSING: 'primary', COMPLETED: 'success', CLOSED: 'danger' }
  return map[status] || 'info'
}

const getApprovalActionName = (action) => {
  const map = { START: '发起审批', APPROVE: '通过', REJECT: '驳回', ADD_SIGN: '加签', TRANSFER: '转办' }
  return map[action] || action
}

const getStats = () => {
  getWorkOrderDashboard().then(response => {
    Object.assign(stats, response.data || {})
  }).catch(() => {})
}

const getList = () => {
  loading.value = true
  const params = addDateRange({ ...queryParams }, dateRange.value)
  listWorkOrder(params).then(response => {
    workOrderList.value = response.data?.records || []
    total.value = response.data?.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const reset = () => {
  form.id = null
  form.title = null
  form.type = 'CONSULT'
  form.priority = 2
  form.customerId = null
  form.customerName = null
  form.description = null
  formRef.value?.resetFields?.()
}

const handleQuery = () => {
  queryParams.pageNum = 1
  getList()
}

const resetQuery = () => {
  dateRange.value = []
  queryParams.workOrderNo = null
  queryParams.title = null
  queryParams.type = null
  queryParams.priority = null
  queryParams.status = null
  queryFormRef.value?.resetFields?.()
  handleQuery()
}

const handleSelectionChange = (selection) => {
  ids.value = selection.map(item => item.id)
}

const handleAdd = () => {
  reset()
  open.value = true
  title.value = '新增工单'
}

const handleUpdate = (row) => {
  reset()
  getWorkOrder(row.id).then(response => {
    Object.assign(form, response.data || {})
    open.value = true
    title.value = '编辑工单'
  })
}

const handleDetail = (row) => {
  Object.assign(detailForm, row)
  detailOpen.value = true
  activeTab.value = 'basic'
  loadApprovalHistory(row.id)
}

const loadApprovalHistory = (workOrderId) => {
  getApprovalHistory(workOrderId).then(response => {
    approvalHistory.value = response.data?.records || response.data || []
  }).catch(() => {
    approvalHistory.value = []
  })
}

const submitForm = (status) => {
  formRef.value?.validate(valid => {
    if (valid) {
      const submitData = { ...form, status }
      if (form.id != null) {
        updateWorkOrder(submitData).then(() => {
          msgSuccess('修改成功')
          open.value = false
          getList()
          getStats()
        })
      } else {
        addWorkOrder(submitData).then(() => {
          msgSuccess(status === 'DRAFT' ? '已保存草稿' : '已提交审批')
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
  confirm('是否确认删除选中的工单？').then(() => {
    return delWorkOrder(delIds)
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
  color: #fff;
  border: none;
  :deep(.el-card__body) { padding: 16px; }
}
.stat-draft { background: linear-gradient(135deg, #909399 0%, #606266 100%); }
.stat-pending { background: linear-gradient(135deg, #e6a23c 0%, #d48806 100%); }
.stat-processing { background: linear-gradient(135deg, #409eff 0%, #1a73e8 100%); }
.stat-completed { background: linear-gradient(135deg, #67c23a 0%, #4b9e2c 100%); }
.stat-urgent { background: linear-gradient(135deg, #f56c6c 0%, #d9363e 100%); }
.stat-total { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.stat-value { font-size: 24px; font-weight: bold; text-align: center; margin-bottom: 4px; }
.stat-label { font-size: 13px; text-align: center; opacity: 0.9; }
</style>
