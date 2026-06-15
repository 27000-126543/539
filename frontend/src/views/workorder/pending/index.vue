<template>
  <div class="page-container">
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane label="待我审批" name="pending">
        <div class="search-form">
          <el-form :model="queryForm" inline label-width="80px">
            <el-form-item label="工单编号">
              <el-input v-model="queryForm.orderNo" placeholder="请输入" clearable style="width: 180px" />
            </el-form-item>
            <el-form-item label="工单类型">
              <el-select v-model="queryForm.type" placeholder="请选择" clearable style="width: 140px">
                <el-option label="咨询类" value="CONSULT" />
                <el-option label="投诉类" value="COMPLAINT" />
                <el-option label="建议类" value="SUGGESTION" />
                <el-option label="故障类" value="FAULT" />
              </el-select>
            </el-form-item>
            <el-form-item label="优先级">
              <el-select v-model="queryForm.priority" placeholder="请选择" clearable style="width: 120px">
                <el-option label="低" value="LOW" />
                <el-option label="中" value="MEDIUM" />
                <el-option label="高" value="HIGH" />
                <el-option label="紧急" value="URGENT" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadData">搜索</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <div class="table-wrapper">
          <el-table :data="tableData" border stripe>
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="orderNo" label="工单编号" width="140" />
            <el-table-column prop="title" label="工单标题" min-width="220" show-overflow-tooltip />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag>{{ typeLabel(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="priority" label="优先级" width="90">
              <template #default="{ row }">
                <el-tag :type="priorityTagType(row.priority)" effect="dark">{{ priorityLabel(row.priority) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="creatorName" label="发起人" width="100" />
            <el-table-column prop="nodeName" label="审批节点" width="120" />
            <el-table-column prop="arriveTime" label="到达时间" width="170" />
            <el-table-column label="操作" width="280" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleViewDetail(row)">详情</el-button>
                <el-popover
                  placement="bottom"
                  :width="450"
                  trigger="click"
                  @show="currentRow = row"
                >
                  <template #reference>
                    <el-button link type="success">通过</el-button>
                  </template>
                  <div>
                    <h4 style="margin-bottom: 12px">审批通过 - {{ row.title }}</h4>
                    <el-form label-width="80px">
                      <el-form-item label="审批意见">
                        <el-input v-model="approveForm.opinion" type="textarea" :rows="3" placeholder="请输入审批意见（选填）" />
                      </el-form-item>
                      <el-form-item label="附件">
                        <el-upload v-model:file-list="approveForm.fileList" action="/api/common/upload" multiple :limit="3">
                          <el-button size="small">上传附件</el-button>
                        </el-upload>
                      </el-form-item>
                      <div style="text-align: right">
                        <el-button size="small" @click="handleQuickAction('approve')">确认通过</el-button>
                      </div>
                    </el-form>
                  </div>
                </el-popover>
                <el-popover
                  placement="bottom"
                  :width="450"
                  trigger="click"
                  @show="currentRow = row"
                >
                  <template #reference>
                    <el-button link type="danger">驳回</el-button>
                  </template>
                  <div>
                    <h4 style="margin-bottom: 12px">审批驳回 - {{ row.title }}</h4>
                    <el-form label-width="80px">
                      <el-form-item label="驳回原因" required>
                        <el-input v-model="rejectForm.opinion" type="textarea" :rows="3" placeholder="请输入驳回原因" />
                      </el-form-item>
                      <div style="text-align: right">
                        <el-button size="small" type="danger" @click="handleQuickAction('reject')">确认驳回</el-button>
                      </div>
                    </el-form>
                  </div>
                </el-popover>
                <el-popover
                  placement="bottom"
                  :width="450"
                  trigger="click"
                  @show="currentRow = row"
                >
                  <template #reference>
                    <el-button link type="warning">加签</el-button>
                  </template>
                  <div>
                    <h4 style="margin-bottom: 12px">审批加签 - {{ row.title }}</h4>
                    <el-form label-width="80px">
                      <el-form-item label="加签人员" required>
                        <el-input v-model="addSignForm.userId" placeholder="请输入人员ID" />
                      </el-form-item>
                      <el-form-item label="加签意见">
                        <el-input v-model="addSignForm.opinion" type="textarea" :rows="3" placeholder="请输入意见" />
                      </el-form-item>
                      <div style="text-align: right">
                        <el-button size="small" type="warning" @click="handleQuickAction('addSign')">确认加签</el-button>
                      </div>
                    </el-form>
                  </div>
                </el-popover>
                <el-popover
                  placement="bottom"
                  :width="450"
                  trigger="click"
                  @show="currentRow = row"
                >
                  <template #reference>
                    <el-button link>转办</el-button>
                  </template>
                  <div>
                    <h4 style="margin-bottom: 12px">审批转办 - {{ row.title }}</h4>
                    <el-form label-width="80px">
                      <el-form-item label="转办给" required>
                        <el-input v-model="transferForm.userId" placeholder="请输入人员ID" />
                      </el-form-item>
                      <el-form-item label="转办原因">
                        <el-input v-model="transferForm.opinion" type="textarea" :rows="3" placeholder="请输入原因" />
                      </el-form-item>
                      <div style="text-align: right">
                        <el-button size="small" @click="handleQuickAction('transfer')">确认转办</el-button>
                      </div>
                    </el-form>
                  </div>
                </el-popover>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="pagination.pageNum"
              v-model:page-size="pagination.pageSize"
              :total="pagination.total"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadData"
              @current-change="loadData"
            />
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="我已审批" name="approved">
        <div class="search-form">
          <el-form :model="queryForm" inline label-width="80px">
            <el-form-item label="工单编号">
              <el-input v-model="queryForm.orderNo" clearable style="width: 180px" />
            </el-form-item>
            <el-form-item label="审批结果">
              <el-select v-model="queryForm.result" placeholder="请选择" clearable style="width: 140px">
                <el-option label="通过" value="APPROVED" />
                <el-option label="驳回" value="REJECTED" />
                <el-option label="加签" value="SIGNED" />
                <el-option label="转办" value="TRANSFERRED" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadData">搜索</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <div class="table-wrapper">
          <el-table :data="approvedList" border stripe>
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="orderNo" label="工单编号" width="140" />
            <el-table-column prop="title" label="工单标题" min-width="220" show-overflow-tooltip />
            <el-table-column prop="action" label="我的操作" width="100">
              <template #default="{ row }">
                <el-tag :type="actionTagType(row.action)">{{ actionLabel(row.action) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="opinion" label="审批意见" min-width="200" show-overflow-tooltip />
            <el-table-column prop="nodeName" label="节点" width="120" />
            <el-table-column prop="createTime" label="审批时间" width="170" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleViewDetail(row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="approvedPagination.pageNum"
              v-model:page-size="approvedPagination.pageSize"
              :total="approvedPagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadApproved"
              @current-change="loadApproved"
            />
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="我发起的" name="initiated">
        <div class="search-form">
          <el-form :model="queryForm" inline label-width="80px">
            <el-form-item label="工单编号">
              <el-input v-model="queryForm.orderNo" clearable style="width: 180px" />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="queryForm.status" placeholder="请选择" clearable style="width: 140px">
                <el-option label="草稿" value="DRAFT" />
                <el-option label="审批中" value="PENDING_APPROVAL" />
                <el-option label="处理中" value="PROCESSING" />
                <el-option label="已完成" value="COMPLETED" />
                <el-option label="已关闭" value="CLOSED" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadData">搜索</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </div>

        <div class="table-wrapper">
          <el-table :data="initiatedList" border stripe>
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="orderNo" label="工单编号" width="140" />
            <el-table-column prop="title" label="工单标题" min-width="220" show-overflow-tooltip />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }"><el-tag>{{ typeLabel(row.type) }}</el-tag></template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusTagType(row.status)">{{ statusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="currentNode" label="当前节点" width="120" />
            <el-table-column prop="handlerName" label="处理人" width="100" />
            <el-table-column prop="createTime" label="创建时间" width="170" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleViewDetail(row)">详情</el-button>
                <el-button link type="primary" @click="handleViewApprovalHistory(row)">审批历史</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="initiatedPagination.pageNum"
              v-model:page-size="initiatedPagination.pageSize"
              :total="initiatedPagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadInitiated"
              @current-change="loadInitiated"
            />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="detailDialogVisible" :title="`工单详情 - ${currentDetail?.orderNo}`" width="900px">
      <el-descriptions :column="2" border style="margin-bottom: 20px">
        <el-descriptions-item label="工单编号">{{ currentDetail?.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ currentDetail?.title }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ typeLabel(currentDetail?.type) }}</el-descriptions-item>
        <el-descriptions-item label="优先级">{{ priorityLabel(currentDetail?.priority) }}</el-descriptions-item>
        <el-descriptions-item label="发起人">{{ currentDetail?.creatorName }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentDetail?.createTime }}</el-descriptions-item>
      </el-descriptions>
      <el-divider>审批历史</el-divider>
      <el-timeline>
        <el-timeline-item
          v-for="(log, idx) in approvalHistory"
          :key="idx"
          :timestamp="log.createTime"
          :type="timelineType(log.action)"
        >
          <div style="display: flex; align-items: center; gap: 10px">
            <el-avatar :size="36" :style="{ backgroundColor: avatarColor(log.approverName) }">
              {{ (log.approverName || '系')[0] }}
            </el-avatar>
            <div>
              <div style="font-weight: 600; display: flex; align-items: center; gap: 8px">
                {{ log.approverName || '系统' }}
                <el-tag size="small" :type="actionTagType(log.action)">{{ actionLabel(log.action) }}</el-tag>
                <el-tag size="small" type="info">{{ log.nodeName }}</el-tag>
              </div>
              <div v-if="log.opinion" style="margin-top: 6px; color: #606266">{{ log.opinion }}</div>
              <div v-if="log.attachments && log.attachments.length" style="margin-top: 6px">
                <el-link v-for="f in log.attachments" :key="f.name" type="primary" style="margin-right: 8px">
                  <el-icon><Paperclip /></el-icon>{{ f.name }}
                </el-link>
              </div>
            </div>
          </div>
        </el-timeline-item>
      </el-timeline>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  pagePendingApproval, pageApproved, pageMyInitiated,
  approve, reject, addSign, transferApproval, getApprovalHistory
} from '@/api/workorder/approval'
import { getWorkOrder } from '@/api/workorder/workorder'

const activeTab = ref('pending')

const queryForm = reactive({
  orderNo: '',
  type: '',
  priority: '',
  result: '',
  status: ''
})

const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const tableData = ref([])

const approvedPagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const approvedList = ref([])

const initiatedPagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const initiatedList = ref([])

const currentRow = ref(null)
const approveForm = reactive({ opinion: '', fileList: [] })
const rejectForm = reactive({ opinion: '' })
const addSignForm = reactive({ userId: '', opinion: '' })
const transferForm = reactive({ userId: '', opinion: '' })

const detailDialogVisible = ref(false)
const currentDetail = ref(null)
const approvalHistory = ref([])

function handleTabChange(tab) {
  if (tab === 'pending') loadData()
  else if (tab === 'approved') loadApproved()
  else loadInitiated()
}

function loadData() {
  const params = { ...queryForm, pageNum: pagination.pageNum, pageSize: pagination.pageSize }
  pagePendingApproval(params).then(res => {
    tableData.value = res.data?.list || []
    pagination.total = res.data?.total || 0
  })
}

function loadApproved() {
  const params = { ...queryForm, pageNum: approvedPagination.pageNum, pageSize: approvedPagination.pageSize }
  pageApproved(params).then(res => {
    approvedList.value = res.data?.list || []
    approvedPagination.total = res.data?.total || 0
  })
}

function loadInitiated() {
  const params = { ...queryForm, pageNum: initiatedPagination.pageNum, pageSize: initiatedPagination.pageSize }
  pageMyInitiated(params).then(res => {
    initiatedList.value = res.data?.list || []
    initiatedPagination.total = res.data?.total || 0
  })
}

function handleReset() {
  Object.assign(queryForm, { orderNo: '', type: '', priority: '', result: '', status: '' })
  handleTabChange(activeTab.value)
}

function handleQuickAction(action) {
  const row = currentRow.value
  if (!row) return
  let api, params = { id: row.id, approvalId: row.approvalId || row.id }

  if (action === 'approve') {
    api = approve
    params.opinion = approveForm.opinion
    approveForm.opinion = ''
    approveForm.fileList = []
  } else if (action === 'reject') {
    if (!rejectForm.opinion.trim()) { ElMessage.warning('请输入驳回原因'); return }
    api = reject
    params.opinion = rejectForm.opinion
    rejectForm.opinion = ''
  } else if (action === 'addSign') {
    if (!addSignForm.userId.trim()) { ElMessage.warning('请输入加签人员'); return }
    api = addSign
    params.userId = addSignForm.userId
    params.opinion = addSignForm.opinion
    addSignForm.userId = ''
    addSignForm.opinion = ''
  } else {
    if (!transferForm.userId.trim()) { ElMessage.warning('请输入转办人员'); return }
    api = transferApproval
    params.userId = transferForm.userId
    params.opinion = transferForm.opinion
    transferForm.userId = ''
    transferForm.opinion = ''
  }

  api(params).then(() => {
    ElMessage.success('操作成功')
    loadData()
  })
}

function handleViewDetail(row) {
  getWorkOrder(row.workOrderId || row.id).then(res => {
    currentDetail.value = res.data || row
    handleViewApprovalHistory({ workOrderId: row.workOrderId || row.id })
  })
}

function handleViewApprovalHistory(row) {
  getApprovalHistory(row.workOrderId || row.id).then(res => {
    approvalHistory.value = res.data || []
    detailDialogVisible.value = true
  })
}

function typeLabel(t) { const m = { CONSULT: '咨询', COMPLAINT: '投诉', SUGGESTION: '建议', FAULT: '故障', REQUIREMENT: '需求' }; return m[t] || t }
function priorityLabel(p) { const m = { LOW: '低', MEDIUM: '中', HIGH: '高', URGENT: '紧急' }; return m[p] || p }
function priorityTagType(p) { const m = { LOW: 'info', MEDIUM: '', HIGH: 'warning', URGENT: 'danger' }; return m[p] || '' }
function statusLabel(s) { const m = { DRAFT: '草稿', PENDING_APPROVAL: '审批中', PROCESSING: '处理中', COMPLETED: '已完成', CLOSED: '已关闭' }; return m[s] || s }
function statusTagType(s) { const m = { DRAFT: 'info', PENDING_APPROVAL: 'warning', PROCESSING: 'primary', COMPLETED: 'success', CLOSED: 'info' }; return m[s] || '' }
function actionLabel(a) { const m = { SUBMIT: '提交', APPROVE: '通过', APPROVED: '通过', REJECT: '驳回', REJECTED: '驳回', ADD_SIGN: '加签', SIGNED: '加签', TRANSFER: '转办', TRANSFERRED: '转办' }; return m[a] || a }
function actionTagType(a) {
  const map = { SUBMIT: 'primary', APPROVE: 'success', APPROVED: 'success', REJECT: 'danger', REJECTED: 'danger', ADD_SIGN: 'warning', SIGNED: 'warning', TRANSFER: '', TRANSFERRED: '' }
  return map[a] || ''
}
function timelineType(a) { return actionTagType(a) }
function avatarColor(name) {
  const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#9b59b6', '#1abc9c']
  let hash = 0
  for (let i = 0; i < (name || '').length; i++) hash = name.charCodeAt(i) + ((hash << 5) - hash)
  return colors[Math.abs(hash) % colors.length]
}

onMounted(() => { loadData() })
</script>
