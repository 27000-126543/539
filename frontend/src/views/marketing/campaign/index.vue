<template>
  <div class="campaign-page">
    <el-card class="search-card" shadow="never">
      <el-form :model="searchForm" inline>
        <el-form-item label="活动名称">
          <el-input v-model="searchForm.name" placeholder="请输入活动名称" clearable />
        </el-form-item>
        <el-form-item label="活动类型">
          <el-select v-model="searchForm.type" placeholder="全部类型" clearable>
            <el-option label="短信营销" value="SMS" />
            <el-option label="邮件营销" value="EMAIL" />
            <el-option label="微信推送" value="WECHAT" />
            <el-option label="APP推送" value="PUSH" />
            <el-option label="优惠券活动" value="COUPON" />
          </el-select>
        </el-form-item>
        <el-form-item label="活动状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable>
            <el-option label="草稿" value="DRAFT" />
            <el-option label="待审批" value="PENDING" />
            <el-option label="进行中" value="RUNNING" />
            <el-option label="已暂停" value="PAUSED" />
            <el-option label="已结束" value="ENDED" />
            <el-option label="已驳回" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon total">
            <el-icon><DataLine /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">总活动数</div>
            <div class="stat-value">{{ statCards.total }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon running">
            <el-icon><VideoPlay /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">进行中</div>
            <div class="stat-value">{{ statCards.running }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon ended">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">已结束</div>
            <div class="stat-value">{{ statCards.ended }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon paused">
            <el-icon><VideoPause /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-label">已暂停</div>
            <div class="stat-value">{{ statCards.paused }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="table-card" shadow="never">
      <div class="table-header">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新建活动
        </el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="code" label="活动编码" width="140" />
        <el-table-column prop="name" label="活动名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">{{ getTypeLabel(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="channel" label="渠道" width="100" />
        <el-table-column prop="startTime" label="开始时间" width="170" />
        <el-table-column prop="endTime" label="结束时间" width="170" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="owner" label="负责人" width="100" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
            <el-button link type="primary" :disabled="!canEdit(row)" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 'DRAFT'" link type="success" @click="handleStart(row)">启动</el-button>
            <el-button v-if="row.status === 'RUNNING'" link type="warning" @click="handlePause(row)">暂停</el-button>
            <el-button v-if="row.status === 'PAUSED'" link type="success" @click="handleStart(row)">恢复</el-button>
            <el-button v-if="row.status === 'RUNNING' || row.status === 'PAUSED'" link type="danger" @click="handleEnd(row)">结束</el-button>
            <el-button link type="danger" :disabled="!canDelete(row)" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        class="pagination"
        @size-change="fetchData"
        @current-change="fetchData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="900px" destroy-on-close>
      <el-steps :active="formStep" finish-status="success" align-center class="form-steps">
        <el-step title="基本信息" />
        <el-step title="目标人群" />
        <el-step title="内容配置" />
        <el-step title="触发配置" />
        <el-step title="A/B测试" />
      </el-steps>
      <el-form :model="formData" label-width="100px" class="form-content">
        <div v-show="formStep === 0">
          <el-form-item label="活动名称" required>
            <el-input v-model="formData.name" placeholder="请输入活动名称" />
          </el-form-item>
          <el-form-item label="活动编码" required>
            <el-input v-model="formData.code" placeholder="请输入活动编码" />
          </el-form-item>
          <el-form-item label="活动类型" required>
            <el-select v-model="formData.type" placeholder="请选择活动类型">
              <el-option label="短信营销" value="SMS" />
              <el-option label="邮件营销" value="EMAIL" />
              <el-option label="微信推送" value="WECHAT" />
              <el-option label="APP推送" value="PUSH" />
              <el-option label="优惠券活动" value="COUPON" />
            </el-select>
          </el-form-item>
          <el-form-item label="活动渠道">
            <el-checkbox-group v-model="formData.channels">
              <el-checkbox label="SMS">短信</el-checkbox>
              <el-checkbox label="EMAIL">邮件</el-checkbox>
              <el-checkbox label="WECHAT">微信</el-checkbox>
              <el-checkbox label="PUSH">APP推送</el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          <el-form-item label="活动时间" required>
            <el-date-picker
              v-model="formData.timeRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item label="负责人">
            <el-input v-model="formData.owner" placeholder="请输入负责人" />
          </el-form-item>
          <el-form-item label="活动描述">
            <el-input v-model="formData.description" type="textarea" :rows="3" placeholder="请输入活动描述" />
          </el-form-item>
        </div>
        <div v-show="formStep === 1">
          <el-form-item label="人群类型">
            <el-radio-group v-model="formData.targetType">
              <el-radio label="ALL">全部客户</el-radio>
              <el-radio label="TAG">按标签筛选</el-radio>
              <el-radio label="CONDITION">条件筛选</el-radio>
              <el-radio label="CUSTOM">自定义人群</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-if="formData.targetType === 'TAG'" label="客户标签">
            <el-select v-model="formData.tags" multiple placeholder="请选择标签">
              <el-option label="高价值客户" value="HIGH_VALUE" />
              <el-option label="活跃客户" value="ACTIVE" />
              <el-option label="沉睡客户" value="SLEEP" />
              <el-option label="新客户" value="NEW" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="formData.targetType === 'CONDITION'" label="筛选条件">
            <el-input v-model="formData.condition" type="textarea" :rows="4" placeholder="例如：消费金额>1000 且 注册时间>2024-01-01" />
          </el-form-item>
          <el-form-item label="人群预估">
            <el-button type="primary" @click="handleEstimate">预估人数</el-button>
            <span v-if="estimateCount !== null" class="estimate-info">预估目标人群：<b>{{ estimateCount }}</b> 人</span>
          </el-form-item>
        </div>
        <div v-show="formStep === 2">
          <el-form-item label="模板选择">
            <el-select v-model="formData.templateId" placeholder="请选择内容模板">
              <el-option label="新品推荐模板" value="TPL001" />
              <el-option label="节日祝福模板" value="TPL002" />
              <el-option label="优惠券推送模板" value="TPL003" />
            </el-select>
          </el-form-item>
          <el-form-item label="邮件主题">
            <el-input v-model="formData.subject" placeholder="邮件/推送主题" />
          </el-form-item>
          <el-form-item label="内容正文">
            <el-input v-model="formData.content" type="textarea" :rows="8" placeholder="请输入内容正文，支持变量占位符如{{客户名称}}" />
          </el-form-item>
          <el-form-item label="关联优惠券">
            <el-select v-model="formData.couponId" placeholder="请选择关联优惠券" clearable>
              <el-option label="满100减20券" value="C001" />
              <el-option label="8折优惠券" value="C002" />
            </el-select>
          </el-form-item>
        </div>
        <div v-show="formStep === 3">
          <el-form-item label="触发方式">
            <el-radio-group v-model="formData.triggerType">
              <el-radio label="TIMING">定时发送</el-radio>
              <el-radio label="TRIGGER">事件触发</el-radio>
              <el-radio label="MANUAL">手动触发</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-if="formData.triggerType === 'TIMING'" label="发送时间">
            <el-date-picker
              v-model="formData.triggerTime"
              type="datetime"
              placeholder="选择发送时间"
              style="width: 100%"
            />
          </el-form-item>
          <el-form-item v-if="formData.triggerType === 'TRIGGER'" label="触发事件">
            <el-select v-model="formData.triggerEvent" placeholder="请选择触发事件">
              <el-option label="客户注册" value="REGISTER" />
              <el-option label="客户登录" value="LOGIN" />
              <el-option label="下单未支付" value="ORDER_UNPAID" />
              <el-option label="订单完成" value="ORDER_COMPLETED" />
              <el-option label="客户生日" value="BIRTHDAY" />
            </el-select>
          </el-form-item>
          <el-form-item label="发送频率限制">
            <el-input-number v-model="formData.frequencyLimit" :min="1" :max="100" />
            <span style="margin-left: 8px">次/天/客户</span>
          </el-form-item>
        </div>
        <div v-show="formStep === 4">
          <el-form-item label="是否开启A/B测试">
            <el-switch v-model="formData.enableAbTest" />
          </el-form-item>
          <template v-if="formData.enableAbTest">
            <el-form-item label="分流比例">
              <el-slider
                v-model="formData.splitRatio"
                range
                :min="0"
                :max="100"
                :step="5"
              />
              <span>对照组 {{ formData.splitRatio[0] }}% vs 实验组 {{ 100 - formData.splitRatio[0] }}%</span>
            </el-form-item>
            <el-form-item label="测试指标">
              <el-checkbox-group v-model="formData.abMetrics">
                <el-checkbox label="OPEN_RATE">打开率</el-checkbox>
                <el-checkbox label="CLICK_RATE">点击率</el-checkbox>
                <el-checkbox label="CONVERT_RATE">转化率</el-checkbox>
                <el-checkbox label="REVENUE">营收贡献</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item label="实验周期">
              <el-date-picker
                v-model="formData.abTimeRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                style="width: 100%"
              />
            </el-form-item>
          </template>
        </div>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button v-if="formStep > 0" @click="formStep--">上一步</el-button>
          <el-button v-if="formStep < 4" type="primary" @click="formStep++">下一步</el-button>
          <el-button v-if="formStep === 4" type="primary" @click="handleSubmit">提交</el-button>
        </div>
      </template>
    </el-dialog>

    <el-drawer v-model="detailVisible" title="活动详情" size="700px" destroy-on-close>
      <el-tabs v-model="detailTab">
        <el-tab-pane label="活动信息" name="info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="活动编码">{{ detailData.code }}</el-descriptions-item>
            <el-descriptions-item label="活动名称">{{ detailData.name }}</el-descriptions-item>
            <el-descriptions-item label="活动类型">{{ getTypeLabel(detailData.type) }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusTag(detailData.status)">{{ getStatusLabel(detailData.status) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="开始时间">{{ detailData.startTime }}</el-descriptions-item>
            <el-descriptions-item label="结束时间">{{ detailData.endTime }}</el-descriptions-item>
            <el-descriptions-item label="渠道">{{ detailData.channel }}</el-descriptions-item>
            <el-descriptions-item label="负责人">{{ detailData.owner }}</el-descriptions-item>
            <el-descriptions-item label="活动描述" :span="2">{{ detailData.description }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        <el-tab-pane label="效果数据" name="stats">
          <el-row :gutter="16" class="effect-stats">
            <el-col :span="6">
              <el-card shadow="hover">
                <div class="effect-label">发送人数</div>
                <div class="effect-value">{{ effectStats.sendCount }}</div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover">
                <div class="effect-label">到达人数</div>
                <div class="effect-value">{{ effectStats.arriveCount }}</div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover">
                <div class="effect-label">点击人数</div>
                <div class="effect-value">{{ effectStats.clickCount }}</div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover">
                <div class="effect-label">转化人数</div>
                <div class="effect-value">{{ effectStats.convertCount }}</div>
              </el-card>
            </el-col>
          </el-row>
          <el-card class="chart-card" shadow="never">
            <template #header>转化漏斗</template>
            <div ref="funnelChartRef" class="chart-container" style="height: 350px"></div>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, DataLine, VideoPlay, CircleCheck, VideoPause } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import {
  listCampaign as getCampaignPage,
  addCampaign as createCampaign,
  updateCampaign,
  delCampaign as deleteCampaign,
  startCampaign,
  pauseCampaign,
  endCampaign,
  estimateAudience as estimateTarget,
  getCampaignFunnel
} from '@/api/marketing/campaign'

const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({
  name: '',
  type: '',
  status: '',
  dateRange: []
})
const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})
const statCards = reactive({
  total: 0,
  running: 0,
  ended: 0,
  paused: 0
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formStep = ref(0)
const formData = reactive({
  id: null,
  name: '',
  code: '',
  type: '',
  channels: [],
  timeRange: [],
  owner: '',
  description: '',
  targetType: 'ALL',
  tags: [],
  condition: '',
  templateId: '',
  subject: '',
  content: '',
  couponId: '',
  triggerType: 'TIMING',
  triggerTime: '',
  triggerEvent: '',
  frequencyLimit: 1,
  enableAbTest: false,
  splitRatio: [50, 100],
  abMetrics: [],
  abTimeRange: []
})
const estimateCount = ref(null)

const detailVisible = ref(false)
const detailTab = ref('info')
const detailData = ref({})
const effectStats = reactive({
  sendCount: 0,
  arriveCount: 0,
  clickCount: 0,
  convertCount: 0
})
const funnelChartRef = ref(null)
let funnelChart = null

function getTypeLabel(type) {
  const map = { SMS: '短信营销', EMAIL: '邮件营销', WECHAT: '微信推送', PUSH: 'APP推送', COUPON: '优惠券活动' }
  return map[type] || type
}
function getTypeTag(type) {
  const map = { SMS: 'success', EMAIL: 'primary', WECHAT: 'warning', PUSH: 'info', COUPON: 'danger' }
  return map[type] || ''
}
function getStatusLabel(status) {
  const map = { DRAFT: '草稿', PENDING: '待审批', RUNNING: '进行中', PAUSED: '已暂停', ENDED: '已结束', REJECTED: '已驳回' }
  return map[status] || status
}
function getStatusTag(status) {
  const map = { DRAFT: 'info', PENDING: 'warning', RUNNING: 'success', PAUSED: 'warning', ENDED: 'success', REJECTED: 'danger' }
  return map[status] || ''
}
function canEdit(row) {
  return ['DRAFT', 'REJECTED'].includes(row.status)
}
function canDelete(row) {
  return ['DRAFT', 'REJECTED', 'ENDED'].includes(row.status)
}

function mockData() {
  const types = ['SMS', 'EMAIL', 'WECHAT', 'PUSH', 'COUPON']
  const statuses = ['DRAFT', 'PENDING', 'RUNNING', 'PAUSED', 'ENDED']
  const channels = ['短信', '邮件', '微信', 'APP']
  const names = ['618大促活动', '会员日专属优惠', '新用户注册礼', '老客户回馈', '双11预热', '年货节营销']
  const owners = ['张三', '李四', '王五', '赵六', '孙七']
  return Array.from({ length: 10 }, (_, i) => ({
    id: i + 1,
    code: 'CMP' + String(20240600 + i).padStart(8, '0'),
    name: names[i % names.length] + (i > names.length - 1 ? ' ' + i : ''),
    type: types[i % types.length],
    channel: channels[i % channels.length],
    startTime: '2024-06-01 10:00:00',
    endTime: '2024-06-30 23:59:59',
    status: statuses[i % statuses.length],
    owner: owners[i % owners.length],
    description: '这是一个营销活动的描述信息'
  }))
}

async function fetchData() {
  loading.value = true
  try {
    // const res = await getCampaignPage({ ...searchForm, pageNum: pagination.pageNum, pageSize: pagination.pageSize })
    await new Promise(r => setTimeout(r, 500))
    const all = mockData()
    tableData.value = all.slice(0, pagination.pageSize)
    pagination.total = 68
    statCards.total = 68
    statCards.running = all.filter(i => i.status === 'RUNNING').length * 3
    statCards.ended = all.filter(i => i.status === 'ENDED').length * 5
    statCards.paused = all.filter(i => i.status === 'PAUSED').length * 2
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.pageNum = 1
  fetchData()
}
function handleReset() {
  searchForm.name = ''
  searchForm.type = ''
  searchForm.status = ''
  searchForm.dateRange = []
  handleSearch()
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新建营销活动'
  formStep.value = 0
  estimateCount.value = null
  Object.keys(formData).forEach(k => {
    if (Array.isArray(formData[k])) formData[k] = []
    else if (typeof formData[k] === 'boolean') formData[k] = false
    else if (typeof formData[k] === 'number') formData[k] = k === 'splitRatio' ? [50, 100] : 1
    else formData[k] = k === 'id' ? null : ''
  })
  formData.splitRatio = [50, 100]
  formData.frequencyLimit = 1
  formData.targetType = 'ALL'
  formData.triggerType = 'TIMING'
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  dialogTitle.value = '编辑营销活动'
  formStep.value = 0
  estimateCount.value = null
  Object.assign(formData, row, {
    timeRange: [row.startTime, row.endTime],
    channels: [row.channel]
  })
  dialogVisible.value = true
}

async function handleEstimate() {
  try {
    // estimateCount.value = await estimateTarget(formData.id || 0)
    estimateCount.value = Math.floor(Math.random() * 50000 + 10000)
  } catch (e) {}
}

async function handleSubmit() {
  try {
    const data = {
      ...formData,
      startTime: formData.timeRange?.[0],
      endTime: formData.timeRange?.[1],
      channel: formData.channels?.[0] || ''
    }
    // if (isEdit.value) await updateCampaign(data)
    // else await createCampaign(data)
    await new Promise(r => setTimeout(r, 500))
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    fetchData()
  } catch (e) {}
}

async function handleStart(row) {
  try {
    // await startCampaign(row.id)
    row.status = 'RUNNING'
    ElMessage.success('活动已启动')
  } catch (e) {}
}
async function handlePause(row) {
  try {
    // await pauseCampaign(row.id)
    row.status = 'PAUSED'
    ElMessage.success('活动已暂停')
  } catch (e) {}
}
async function handleEnd(row) {
  await ElMessageBox.confirm('确认结束该活动？结束后不可恢复', '提示', { type: 'warning' })
  try {
    // await endCampaign(row.id)
    row.status = 'ENDED'
    ElMessage.success('活动已结束')
  } catch (e) {}
}
async function handleDelete(row) {
  await ElMessageBox.confirm('确认删除该活动？', '提示', { type: 'warning' })
  try {
    // await deleteCampaign(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {}
}

async function handleDetail(row) {
  detailData.value = row
  effectStats.sendCount = 12580
  effectStats.arriveCount = 11980
  effectStats.clickCount = 4250
  effectStats.convertCount = 1280
  detailVisible.value = true
  await nextTick()
  initFunnelChart()
  try {
    // const res = await getCampaignFunnel(row.id)
  } catch (e) {}
}

function initFunnelChart() {
  if (!funnelChartRef.value) return
  if (funnelChart) funnelChart.dispose()
  funnelChart = echarts.init(funnelChartRef.value)
  funnelChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { top: 'bottom' },
    series: [{
      name: '转化漏斗',
      type: 'funnel',
      left: '10%',
      top: 30,
      bottom: 60,
      width: '80%',
      min: 0,
      max: 15000,
      sort: 'descending',
      gap: 4,
      label: { show: true, position: 'inside', formatter: '{b}\n{c}' },
      labelLine: { length: 10, lineStyle: { width: 1, type: 'solid' } },
      itemStyle: { borderColor: '#fff', borderWidth: 1 },
      emphasis: { label: { fontSize: 16 } },
      data: [
        { value: 12580, name: '发送' },
        { value: 11980, name: '到达' },
        { value: 6500, name: '打开' },
        { value: 4250, name: '点击' },
        { value: 1280, name: '转化' }
      ]
    }]
  })
}

const handleResize = () => funnelChart && funnelChart.resize()

onMounted(() => {
  fetchData()
  window.addEventListener('resize', handleResize)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (funnelChart) funnelChart.dispose()
})
</script>

<style scoped lang="scss">
.campaign-page {
  padding: 16px;
  .search-card { margin-bottom: 16px; }
  .stat-cards { margin-bottom: 16px; }
  .stat-card {
    display: flex;
    align-items: center;
    .stat-icon {
      width: 56px;
      height: 56px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
      color: #fff;
      margin-right: 16px;
      &.total { background: linear-gradient(135deg, #667eea, #764ba2); }
      &.running { background: linear-gradient(135deg, #11998e, #38ef7d); }
      &.ended { background: linear-gradient(135deg, #2193b0, #6dd5ed); }
      &.paused { background: linear-gradient(135deg, #f7971e, #ffd200); }
    }
    .stat-info {
      .stat-label { font-size: 14px; color: #909399; }
      .stat-value { font-size: 26px; font-weight: 600; color: #303133; margin-top: 4px; }
    }
  }
  .table-card {
    .table-header { margin-bottom: 16px; }
    .pagination { margin-top: 16px; text-align: right; }
  }
  .form-steps { margin-bottom: 32px; }
  .form-content { padding: 0 20px; min-height: 400px; }
  .dialog-footer { text-align: center; }
  .estimate-info { margin-left: 16px; color: #409eff; }
  .effect-stats { margin-bottom: 16px;
    .effect-label { font-size: 14px; color: #909399; }
    .effect-value { font-size: 22px; font-weight: 600; color: #303133; margin-top: 4px; }
  }
  .chart-card { margin-top: 16px; }
  .chart-container { width: 100%; }
}
</style>
