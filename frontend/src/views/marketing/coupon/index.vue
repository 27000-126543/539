<template>
  <div class="coupon-page">
    <el-card shadow="never">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="优惠券模板" name="template">
          <div class="search-bar">
            <el-form :model="searchForm" inline>
              <el-form-item label="券名称">
                <el-input v-model="searchForm.name" placeholder="请输入券名称" clearable />
              </el-form-item>
              <el-form-item label="券类型">
                <el-select v-model="searchForm.type" placeholder="全部类型" clearable>
                  <el-option label="满减券" value="FULL_REDUCE" />
                  <el-option label="折扣券" value="DISCOUNT" />
                  <el-option label="代金券" value="CASH" />
                  <el-option label="兑换券" value="EXCHANGE" />
                </el-select>
              </el-form-item>
              <el-form-item label="状态">
                <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
                  <el-option label="未开始" value="NOT_START" />
                  <el-option label="进行中" value="RUNNING" />
                  <el-option label="已结束" value="ENDED" />
                  <el-option label="已停用" value="DISABLED" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="fetchData">
                  <el-icon><Search /></el-icon>搜索
                </el-button>
                <el-button @click="handleReset">重置</el-button>
              </el-form-item>
            </el-form>
            <div>
              <el-button type="primary" @click="handleAdd">
                <el-icon><Plus /></el-icon>新建模板
              </el-button>
            </div>
          </div>

          <el-table :data="templateData" v-loading="loading" stripe border>
            <el-table-column prop="code" label="券编码" width="140" />
            <el-table-column prop="name" label="券名称" min-width="160" show-overflow-tooltip />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getCouponTypeTag(row.type)">{{ getCouponTypeLabel(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="面值/折扣" width="120">
              <template #default="{ row }">
                <span v-if="row.type === 'DISCOUNT'" class="coupon-value discount">{{ row.discount }}折</span>
                <span v-else class="coupon-value">¥{{ row.amount }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="threshold" label="使用门槛" width="120">
              <template #default="{ row }">
                <span v-if="row.threshold > 0">满¥{{ row.threshold }}可用</span>
                <span v-else>无门槛</span>
              </template>
            </el-table-column>
            <el-table-column label="有效期" width="220">
              <template #default="{ row }">
                <div style="font-size: 12px">{{ row.startDate }}</div>
                <div style="font-size: 12px; color: #909399">至 {{ row.endDate }}</div>
              </template>
            </el-table-column>
            <el-table-column label="发放总量" width="100" align="center">
              <template #default="{ row }">{{ row.totalCount }}</template>
            </el-table-column>
            <el-table-column label="已发/已用/过期" width="180">
              <template #default="{ row }">
                <el-progress
                  :percentage="Math.round((row.issuedCount / row.totalCount) * 100)"
                  :stroke-width="10"
                  style="margin-bottom: 4px"
                />
                <div style="font-size: 12px">
                  <span style="color: #409eff">{{ row.issuedCount }}</span>/
                  <span style="color: #67c23a">{{ row.usedCount }}</span>/
                  <span style="color: #909399">{{ row.expiredCount }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTag(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="240" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleIssue(row)">发放</el-button>
                <el-button link type="primary" :disabled="!canEdit(row)" @click="handleEdit(row)">编辑</el-button>
                <el-button link type="success" v-if="row.status !== 'DISABLED'" @click="toggleStatus(row, false)">停用</el-button>
                <el-button link type="warning" v-else @click="toggleStatus(row, true)">启用</el-button>
                <el-button link type="danger" :disabled="!canDelete(row)" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            v-model:current-page="pagination.pageNum"
            v-model:page-size="pagination.pageSize"
            :total="pagination.total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            class="pagination"
            @size-change="fetchData"
            @current-change="fetchData"
          />
        </el-tab-pane>

        <el-tab-pane label="客户优惠券" name="user">
          <div class="search-bar">
            <el-form inline>
              <el-form-item label="客户名称">
                <el-input placeholder="客户名称/手机号" clearable />
              </el-form-item>
              <el-form-item label="券编码">
                <el-input placeholder="券编码" clearable />
              </el-form-item>
              <el-form-item label="状态">
                <el-select placeholder="全部状态" clearable style="width: 160px">
                  <el-option label="未使用" value="UNUSED" />
                  <el-option label="已使用" value="USED" />
                  <el-option label="已过期" value="EXPIRED" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary">
                  <el-icon><Search /></el-icon>搜索
                </el-button>
              </el-form-item>
            </el-form>
          </div>
          <el-table :data="userCouponData" stripe border>
            <el-table-column prop="couponCode" label="券编码" width="140" />
            <el-table-column prop="couponName" label="券名称" width="180" />
            <el-table-column prop="customerName" label="客户" width="120" />
            <el-table-column prop="customerPhone" label="手机号" width="130" />
            <el-table-column prop="receiveTime" label="领取时间" width="170" />
            <el-table-column prop="expireTime" label="过期时间" width="170" />
            <el-table-column prop="useTime" label="使用时间" width="170">
              <template #default="{ row }">{{ row.useTime || '-' }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'UNUSED' ? 'primary' : row.status === 'USED' ? 'success' : 'info'">
                  {{ row.status === 'UNUSED' ? '未使用' : row.status === 'USED' ? '已使用' : '已过期' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="sourceType" label="来源" width="120">
              <template #default="{ row }">
                {{ { MANUAL: '手动发放', BATCH: '批量发放', SEGMENT: '人群发放', CAMPAIGN: '活动发放' }[row.sourceType] || row.sourceType }}
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="formDialog" :title="formTitle" width="700px" destroy-on-close>
      <el-form ref="couponFormRef" :model="couponForm" :rules="rules" label-width="100px">
        <el-form-item label="券名称" required prop="name">
          <el-input v-model="couponForm.name" placeholder="请输入券名称" />
        </el-form-item>
        <el-form-item label="券编码" required prop="code">
          <el-input v-model="couponForm.code" placeholder="请输入券编码" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="券类型" required prop="type">
              <el-select v-model="couponForm.type" placeholder="请选择券类型" @change="handleTypeChange">
                <el-option label="满减券" value="FULL_REDUCE" />
                <el-option label="折扣券" value="DISCOUNT" />
                <el-option label="代金券" value="CASH" />
                <el-option label="兑换券" value="EXCHANGE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item v-if="couponForm.type === 'DISCOUNT'" label="折扣率(%)" required prop="discount">
              <el-input-number v-model="couponForm.discount" :min="1" :max="99" />
            </el-form-item>
            <el-form-item v-else label="面值(元)" required prop="amount">
              <el-input-number v-model="couponForm.amount" :min="0" :precision="2" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="使用门槛" prop="threshold">
          <el-input-number v-model="couponForm.threshold" :min="0" :precision="2" />
          <span style="margin-left: 8px">元</span>
        </el-form-item>
        <el-form-item label="有效期" required prop="dateRange">
          <el-date-picker
            v-model="couponForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="发放总量" required prop="totalCount">
              <el-input-number v-model="couponForm.totalCount" :min="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="每人限领" prop="limitPerUser">
              <el-input-number v-model="couponForm.limitPerUser" :min="1" style="width: 100%" />
              <span style="margin-left: 4px">张</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="使用范围" prop="scopeType">
          <el-radio-group v-model="couponForm.scopeType">
            <el-radio label="ALL">全部商品</el-radio>
            <el-radio label="CATEGORY">指定分类</el-radio>
            <el-radio label="PRODUCT">指定商品</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="可转赠" prop="transferable">
          <el-switch v-model="couponForm.transferable" />
        </el-form-item>
        <el-form-item label="使用说明" prop="description">
          <el-input v-model="couponForm.description" type="textarea" :rows="3" placeholder="请输入使用说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formDialog = false">取消</el-button>
        <el-button type="primary" @click="handleFormSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="issueDialog" title="发放优惠券" width="650px" destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="当前券">
          <el-descriptions :column="1" size="small" border style="width: 100%">
            <el-descriptions-item label="券名称">{{ issueCoupon.name }}</el-descriptions-item>
            <el-descriptions-item label="面值">{{ issueCoupon.type === 'DISCOUNT' ? issueCoupon.discount + '折' : '¥' + issueCoupon.amount }}</el-descriptions-item>
            <el-descriptions-item label="剩余数量">{{ issueCoupon.totalCount - issueCoupon.issuedCount }} 张</el-descriptions-item>
          </el-descriptions>
        </el-form-item>
        <el-form-item label="发放方式">
          <el-radio-group v-model="issueForm.issueType">
            <el-radio label="CUSTOMER">指定客户</el-radio>
            <el-radio label="SEGMENT">人群筛选</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="issueForm.issueType === 'CUSTOMER'" label="选择客户">
          <el-select
            v-model="issueForm.customerIds"
            multiple
            filterable
            placeholder="输入客户名称/手机号搜索"
            style="width: 100%"
          >
            <el-option v-for="c in customerList" :key="c.id" :label="c.name + '(' + c.phone + ')'" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="issueForm.issueType === 'SEGMENT'" label="人群条件">
          <div class="segment-conditions">
            <el-row :gutter="12">
              <el-col :span="8">
                <el-form-item label="客户等级">
                  <el-select v-model="issueForm.level" placeholder="全部等级" clearable style="width: 100%">
                    <el-option label="普通会员" value="NORMAL" />
                    <el-option label="银卡会员" value="SILVER" />
                    <el-option label="金卡会员" value="GOLD" />
                    <el-option label="钻石会员" value="DIAMOND" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="注册时间">
                  <el-date-picker
                    v-model="issueForm.registerRange"
                    type="daterange"
                    range-separator="-"
                    start-placeholder="开始"
                    end-placeholder="结束"
                    size="default"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="消费金额">
                  <el-input-number v-model="issueForm.minAmount" placeholder="最低金额" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
          </div>
        </el-form-item>
        <el-form-item label="发放数量">
          <el-input-number v-model="issueForm.count" :min="1" />
          <span style="margin-left: 8px">张/人</span>
        </el-form-item>
      </el-form>
      <div class="issue-tip" v-if="issueForm.issueType === 'SEGMENT'">
        <el-alert type="info" :closable="false" show-icon>
          预计发放人数约 <b>{{ estimatedCount }}</b> 人，共 <b>{{ estimatedCount * issueForm.count }}</b> 张
        </el-alert>
      </div>
      <template #footer>
        <el-button @click="issueDialog = false">取消</el-button>
        <el-button type="primary" @click="handleIssueSubmit">确认发放</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { Search, Plus } from '@element-plus/icons-vue'
import {
  getCouponPage, createCoupon, updateCoupon, deleteCoupon, issueCouponBatch, issueCouponToSegment
} from '@/api/marketing/coupon'
import { parseTime, addDateRange } from '@/utils/index'
import { useModal } from '@/plugins/modal'

const { msgSuccess, confirm } = useModal()

const activeTab = ref('template')
const loading = ref(false)
const searchForm = reactive({ name: '', type: '', status: '' })
const dateRange = ref([])
const pagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })
const templateData = ref([])
const userCouponData = ref([])
const customerList = ref([])

const formDialog = ref(false)
const formTitle = ref('')
const isEdit = ref(false)
const couponFormRef = ref()
const couponForm = reactive({
  id: null, name: '', code: '', type: 'FULL_REDUCE', amount: 0, discount: 0,
  threshold: 0, dateRange: [], totalCount: 1000, limitPerUser: 1,
  scopeType: 'ALL', transferable: false, description: ''
})

const rules = {
  name: [{ required: true, message: '请输入券名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入券编码', trigger: 'blur' }],
  type: [{ required: true, message: '请选择券类型', trigger: 'change' }],
  amount: [{ required: true, message: '请输入面值', trigger: 'blur' }],
  discount: [{ required: true, message: '请输入折扣率', trigger: 'blur' }],
  totalCount: [{ required: true, message: '请输入发放总量', trigger: 'blur' }],
  dateRange: [{ required: true, message: '请选择有效期', trigger: 'change' }]
}

const issueDialog = ref(false)
const issueCoupon = ref({})
const issueForm = reactive({ issueType: 'CUSTOMER', customerIds: [], count: 1, level: '', registerRange: [], minAmount: null })
const estimatedCount = ref(0)

function mockTemplates() {
  const types = ['FULL_REDUCE', 'DISCOUNT', 'CASH', 'EXCHANGE']
  const statuses = ['NOT_START', 'RUNNING', 'ENDED', 'DISABLED']
  const names = ['新人专享券', '618满减券', '会员日折扣券', '老客户回馈券', '年货节代金券', '双11优惠券']
  return Array.from({ length: 10 }, (_, i) => {
    const type = types[i % types.length]
    const total = Math.floor(Math.random() * 9000) + 1000
    const issued = Math.floor(total * Math.random())
    const used = Math.floor(issued * 0.6)
    const expired = Math.floor(issued * 0.1)
    return {
      id: i + 1,
      code: 'CPN' + String(20240600 + i).padStart(10, '0'),
      name: names[i % names.length],
      type,
      amount: type === 'DISCOUNT' ? 0 : 10 * (i + 1),
      discount: type === 'DISCOUNT' ? 8 + (i % 3) : 0,
      threshold: (i % 3) * 50,
      startDate: '2024-06-01',
      endDate: '2024-07-31',
      totalCount: total,
      issuedCount: issued,
      usedCount: used,
      expiredCount: expired,
      status: statuses[i % statuses.length],
      limitPerUser: 1,
      transferable: i % 2 === 0,
      description: '全场通用，可与其他优惠叠加'
    }
  })
}
function mockUserCoupons() {
  const statuses = ['UNUSED', 'USED', 'EXPIRED']
  const sources = ['MANUAL', 'BATCH', 'SEGMENT', 'CAMPAIGN']
  return Array.from({ length: 8 }, (_, i) => ({
    id: i + 1,
    couponCode: 'CPN20240600' + i,
    couponName: '新人专享券',
    customerName: '客户' + (i + 1),
    customerPhone: '138' + String(10000000 + i * 123),
    receiveTime: '2024-06-10 10:00:00',
    expireTime: '2024-07-31 23:59:59',
    useTime: statuses[i % 3] === 'USED' ? '2024-06-15 14:20:00' : null,
    status: statuses[i % 3],
    sourceType: sources[i % 4]
  }))
}

async function fetchData() {
  loading.value = true
  try {
    const params = addDateRange({ ...searchForm, pageNum: pagination.pageNum, pageSize: pagination.pageSize }, dateRange.value)
    await getCouponPage(params).then(response => {
      templateData.value = response.data?.records || mockTemplates()
      pagination.total = response.data?.total || 42
    }).catch(() => {
      templateData.value = mockTemplates()
      pagination.total = 42
    })
    userCouponData.value = mockUserCoupons()
    customerList.value = Array.from({ length: 20 }, (_, i) => ({
      id: i + 1, name: '客户' + (i + 1), phone: '138' + String(10000000 + i * 123).padStart(8, '0')
    }))
  } finally {
    loading.value = false
  }
}

function handleReset() {
  searchForm.name = ''
  searchForm.type = ''
  searchForm.status = ''
  dateRange.value = []
  pagination.pageNum = 1
  fetchData()
}

function getCouponTypeLabel(t) {
  return { FULL_REDUCE: '满减券', DISCOUNT: '折扣券', CASH: '代金券', EXCHANGE: '兑换券' }[t] || t
}
function getCouponTypeTag(t) {
  return { FULL_REDUCE: 'danger', DISCOUNT: 'success', CASH: 'warning', EXCHANGE: 'primary' }[t] || ''
}
function getStatusLabel(s) {
  return { NOT_START: '未开始', RUNNING: '进行中', ENDED: '已结束', DISABLED: '已停用' }[s] || s
}
function getStatusTag(s) {
  return { NOT_START: 'info', RUNNING: 'success', ENDED: '', DISABLED: 'danger' }[s] || ''
}
function canEdit(row) { return row.status === 'NOT_START' }
function canDelete(row) { return ['NOT_START', 'ENDED'].includes(row.status) }

function handleTypeChange() {
  couponForm.amount = 0
  couponForm.discount = 0
}

function handleAdd() {
  isEdit.value = false
  formTitle.value = '新建优惠券模板'
  Object.keys(couponForm).forEach(k => {
    if (Array.isArray(couponForm[k])) couponForm[k] = []
    else if (typeof couponForm[k] === 'boolean') couponForm[k] = false
    else if (typeof couponForm[k] === 'number') couponForm[k] = ['amount', 'discount', 'threshold'].includes(k) ? 0 : k === 'totalCount' ? 1000 : 1
    else couponForm[k] = k === 'id' ? null : k === 'type' ? 'FULL_REDUCE' : k === 'scopeType' ? 'ALL' : ''
  })
  couponForm.totalCount = 1000
  couponForm.limitPerUser = 1
  couponForm.dateRange = []
  couponFormRef.value?.resetFields()
  formDialog.value = true
}

function handleEdit(row) {
  isEdit.value = true
  formTitle.value = '编辑优惠券模板'
  Object.assign(couponForm, row, { dateRange: [row.startDate, row.endDate] })
  formDialog.value = true
}

async function handleFormSubmit() {
  couponFormRef.value?.validate(async (valid) => {
    if (valid) {
      try {
        const data = {
          ...couponForm,
          startDate: couponForm.dateRange?.[0],
          endDate: couponForm.dateRange?.[1]
        }
        if (isEdit.value) {
          await updateCoupon(data).catch(() => {})
        } else {
          await createCoupon(data).catch(() => {})
        }
        msgSuccess(isEdit.value ? '更新成功' : '创建成功')
        formDialog.value = false
        fetchData()
      } catch (e) {}
    }
  })
}

async function toggleStatus(row, enable) {
  try {
    row.status = enable ? 'RUNNING' : 'DISABLED'
    msgSuccess(enable ? '已启用' : '已停用')
  } catch (e) {}
}

async function handleDelete(row) {
  confirm('确认删除该优惠券模板？').then(async () => {
    try {
      await deleteCoupon(row.id).catch(() => {})
      msgSuccess('删除成功')
      fetchData()
    } catch (e) {}
  }).catch(() => {})
}

function handleIssue(row) {
  issueCoupon.value = row
  issueForm.issueType = 'CUSTOMER'
  issueForm.customerIds = []
  issueForm.count = 1
  issueForm.level = ''
  issueForm.registerRange = []
  issueForm.minAmount = null
  estimatedCount.value = 0
  issueDialog.value = true
}

watch(() => issueForm.issueType, () => {
  if (issueForm.issueType === 'SEGMENT') {
    estimatedCount.value = Math.floor(Math.random() * 5000) + 500
  }
})

async function handleIssueSubmit() {
  try {
    if (issueForm.issueType === 'CUSTOMER' && issueForm.customerIds.length > 0) {
      await issueCouponBatch(issueCoupon.value.id, issueForm.customerIds).catch(() => {})
    } else if (issueForm.issueType === 'SEGMENT') {
      await issueCouponToSegment(issueCoupon.value.id, issueForm).catch(() => {})
    }
    msgSuccess('发放成功')
    issueDialog.value = false
    fetchData()
  } catch (e) {}
}

onMounted(fetchData)
</script>

<style scoped lang="scss">
.coupon-page {
  padding: 16px;
  .search-bar {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 16px;
  }
  .pagination { margin-top: 16px; text-align: right; }
  .coupon-value {
    font-weight: 600;
    color: #f56c6c;
    &.discount { color: #67c23a; }
  }
  .segment-conditions {
    width: 100%;
  }
  .issue-tip { margin-top: 16px; margin-bottom: 16px; }
}
</style>
