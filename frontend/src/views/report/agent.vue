<template>
  <div class="agent-report">
    <el-card shadow="never" class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
          />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="filterForm.deptIds" multiple collapse-tags collapse-tags-tooltip placeholder="全部部门" clearable style="width: 240px">
            <el-option v-for="d in deptList" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="坐席">
          <el-select v-model="filterForm.agentIds" multiple collapse-tags collapse-tags-tooltip placeholder="全部坐席" clearable filterable style="width: 240px">
            <el-option v-for="a in agentList" :key="a.id" :label="a.name" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleExport">
            <el-icon><Download /></el-icon>导出
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="16" class="kpi-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="kpi-card">
          <div class="kpi-icon online">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="kpi-info">
            <div class="kpi-label">登录总时长</div>
            <div class="kpi-value">{{ kpiData.totalLoginTime }}</div>
            <div class="kpi-unit">小时</div>
            <div class="kpi-trend up">
              <el-icon><Top /></el-icon> {{ kpiData.loginTrend }}% 同比
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="kpi-card">
          <div class="kpi-icon session">
            <el-icon><ChatDotRound /></el-icon>
          </div>
          <div class="kpi-info">
            <div class="kpi-label">处理会话数</div>
            <div class="kpi-value">{{ kpiData.totalSessions }}</div>
            <div class="kpi-unit">次</div>
            <div class="kpi-trend up">
              <el-icon><Top /></el-icon> {{ kpiData.sessionTrend }}% 同比
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="kpi-card">
          <div class="kpi-icon response">
            <el-icon><Lightning /></el-icon>
          </div>
          <div class="kpi-info">
            <div class="kpi-label">平均响应</div>
            <div class="kpi-value">{{ kpiData.avgResponse }}</div>
            <div class="kpi-unit">秒</div>
            <div class="kpi-trend down">
              <el-icon><Bottom /></el-icon> {{ kpiData.responseTrend }}% 同比
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="kpi-card">
          <div class="kpi-icon sat">
            <el-icon><Star /></el-icon>
          </div>
          <div class="kpi-info">
            <div class="kpi-label">满意度</div>
            <div class="kpi-value">{{ kpiData.satisfaction }}</div>
            <div class="kpi-unit">%</div>
            <div class="kpi-trend up">
              <el-icon><Top /></el-icon> {{ kpiData.satTrend }}% 同比
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="16">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="title">坐席排行榜</span>
              <el-radio-group v-model="rankSort" size="small" @change="sortRanking">
                <el-radio-button label="session">处理数</el-radio-button>
                <el-radio-button label="sat">满意度</el-radio-button>
                <el-radio-button label="resp">响应时间</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <el-table :data="rankList" stripe>
            <el-table-column type="index" label="排名" width="60" align="center">
              <template #default="{ $index }">
                <span v-if="$index < 3" class="rank-badge" :class="'rank-' + ($index + 1)">{{ $index + 1 }}</span>
                <span v-else>{{ $index + 1 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="坐席姓名" width="120" />
            <el-table-column prop="dept" label="所属部门" width="120" />
            <el-table-column prop="sessions" label="处理会话" width="100" sortable @sort-change="sortRanking">
              <template #default="{ row }"><b style="color: #409eff">{{ row.sessions }}</b></template>
            </el-table-column>
            <el-table-column prop="avgResponse" label="平均响应(s)" width="110" sortable>
              <template #default="{ row }">{{ row.avgResponse }}</template>
            </el-table-column>
            <el-table-column prop="resolveRate" label="解决率" width="90">
              <template #default="{ row }">{{ row.resolveRate }}%</template>
            </el-table-column>
            <el-table-column prop="satisfaction" label="满意度" width="120">
              <template #default="{ row }">
                <el-rate v-model="row.rate" disabled :max="5" size="small" style="--el-rate-star-size: 14px" />
                <span style="margin-left: 8px; color: #67c23a">{{ row.satisfaction }}%</span>
              </template>
            </el-table-column>
            <el-table-column prop="workTime" label="在线时长" width="100">
              <template #default="{ row }">{{ row.workTime }}h</template>
            </el-table-column>
          </el-table>
          <div ref="barChartRef" class="bar-chart" style="height: 280px; margin-top: 16px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="chart-card">
          <template #header><span class="title">工作状态分布</span></template>
          <div ref="pieChartRef" style="height: 320px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="24">
        <el-card shadow="never" class="chart-card">
          <template #header><span class="title">综合能力雷达图</span></template>
          <div ref="radarChartRef" style="height: 420px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { Search, Download, Clock, ChatDotRound, Lightning, Star, Top, Bottom } from '@element-plus/icons-vue'
import { getAgentRanking, getAgentWorkStatus, getAgentEfficiency, exportAgentReport } from '@/api/report/agent'

const filterForm = reactive({ dateRange: [], deptIds: [], agentIds: [] })
const deptList = ref([
  { id: 1, name: '客服一部' },
  { id: 2, name: '客服二部' },
  { id: 3, name: '客服三部' },
  { id: 4, name: 'VIP客户服务部' }
])
const agentList = ref([])
const rankSort = ref('session')
const kpiData = reactive({
  totalLoginTime: 0, totalSessions: 0, avgResponse: 0, satisfaction: 0,
  loginTrend: 0, sessionTrend: 0, responseTrend: 0, satTrend: 0
})
const rankList = ref([])

const barChartRef = ref(null)
const pieChartRef = ref(null)
const radarChartRef = ref(null)
let barChart = null, pieChart = null, radarChart = null

function initAgents() {
  const names = ['张三', '李四', '王五', '赵六', '孙七', '周八', '吴九', '郑十', '陈十一', '刘十二', '杨十三', '黄十四']
  const depts = ['客服一部', '客服二部', '客服三部', 'VIP客户服务部']
  agentList.value = names.map((n, i) => ({ id: i + 1, name: n }))
  rankList.value = names.map((n, i) => {
    const sessions = Math.floor(Math.random() * 400) + 100
    const sat = Math.floor(Math.random() * 15) + 85
    return {
      id: i + 1,
      name: n,
      dept: depts[i % depts.length],
      sessions,
      avgResponse: (Math.random() * 20 + 5).toFixed(1),
      resolveRate: Math.floor(Math.random() * 15) + 80,
      satisfaction: sat,
      rate: Math.round(sat / 20),
      workTime: (Math.random() * 80 + 120).toFixed(1)
    }
  })
  sortRanking()
}

function sortRanking() {
  const list = [...rankList.value]
  if (rankSort.value === 'session') list.sort((a, b) => b.sessions - a.sessions)
  else if (rankSort.value === 'sat') list.sort((a, b) => b.satisfaction - a.satisfaction)
  else list.sort((a, b) => parseFloat(a.avgResponse) - parseFloat(b.avgResponse))
  rankList.value = list
}

function mockKpi() {
  kpiData.totalLoginTime = 4862
  kpiData.totalSessions = 15680
  kpiData.avgResponse = 12.8
  kpiData.satisfaction = 94.5
  kpiData.loginTrend = 12.3
  kpiData.sessionTrend = 8.6
  kpiData.responseTrend = 5.2
  kpiData.satTrend = 2.1
}

async function fetchData() {
  try {
    mockKpi()
    initAgents()
    await nextTick()
    initBarChart()
    initPieChart()
    initRadarChart()
  } catch (e) {}
}

function handleReset() {
  filterForm.dateRange = []
  filterForm.deptIds = []
  filterForm.agentIds = []
  fetchData()
}
function handleExport() {
  ElMessage.success('导出成功')
}

function initBarChart() {
  if (!barChartRef.value) return
  if (barChart) barChart.dispose()
  barChart = echarts.init(barChartRef.value)
  const data = rankList.value.slice(0, 10).reverse()
  barChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 60, right: 30, top: 20, bottom: 30 },
    xAxis: { type: 'value', name: '会话数' },
    yAxis: { type: 'category', data: data.map(i => i.name) },
    series: [{
      type: 'bar',
      data: data.map(i => ({
        value: i.sessions,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ]),
          borderRadius: [0, 4, 4, 0]
        }
      })),
      label: { show: true, position: 'right' },
      barWidth: 18
    }]
  })
}

function initPieChart() {
  if (!pieChartRef.value) return
  if (pieChart) pieChart.dispose()
  pieChart = echarts.init(pieChartRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}小时 ({d}%)' },
    legend: { bottom: 0 },
    series: [{
      name: '工作状态',
      type: 'pie',
      radius: ['40%', '65%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}\n{d}%' },
      emphasis: {
        label: { show: true, fontSize: 16, fontWeight: 'bold' },
        itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.2)' }
      },
      data: [
        { value: 2860, name: '在线', itemStyle: { color: '#67c23a' } },
        { value: 1250, name: '忙碌', itemStyle: { color: '#e6a23c' } },
        { value: 430, name: '离线', itemStyle: { color: '#909399' } },
        { value: 322, name: '小休', itemStyle: { color: '#f56c6c' } }
      ]
    }]
  })
}

function initRadarChart() {
  if (!radarChartRef.value) return
  if (radarChart) radarChart.dispose()
  radarChart = echarts.init(radarChartRef.value)
  const top5 = rankList.value.slice(0, 5)
  const colors = ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de']
  radarChart.setOption({
    tooltip: {},
    legend: { data: top5.map(i => i.name), bottom: 0 },
    radar: {
      indicator: [
        { name: '响应速度', max: 100 },
        { name: '解决能力', max: 100 },
        { name: '服务态度', max: 100 },
        { name: '专业水平', max: 100 },
        { name: '沟通技巧', max: 100 }
      ],
      shape: 'polygon',
      splitNumber: 5,
      axisName: { color: '#333', fontSize: 13 },
      splitLine: { lineStyle: { color: 'rgba(0,0,0,0.1)' } },
      splitArea: { areaStyle: { color: ['rgba(100, 149, 237, 0.05)', 'rgba(100, 149, 237, 0.1)'] } }
    },
    series: [{
      type: 'radar',
      data: top5.map((a, idx) => ({
        name: a.name,
        value: [
          100 - parseFloat(a.avgResponse) * 3,
          a.resolveRate,
          a.satisfaction,
          Math.floor(Math.random() * 15 + 80),
          Math.floor(Math.random() * 15 + 78)
        ],
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { width: 2, color: colors[idx] },
        itemStyle: { color: colors[idx] },
        areaStyle: { color: colors[idx], opacity: 0.15 }
      }))
    }]
  })
}

const handleResize = () => {
  barChart && barChart.resize()
  pieChart && pieChart.resize()
  radarChart && radarChart.resize()
}

watch(rankSort, () => { nextTick(() => initBarChart()) })

onMounted(() => {
  fetchData()
  window.addEventListener('resize', handleResize)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  barChart && barChart.dispose()
  pieChart && pieChart.dispose()
  radarChart && radarChart.dispose()
})
</script>

<style scoped lang="scss">
.agent-report {
  padding: 16px;
  .filter-card { margin-bottom: 16px; }
  .kpi-cards { margin-bottom: 16px; }
  .kpi-card {
    display: flex;
    align-items: center;
    position: relative;
    .kpi-icon {
      width: 64px;
      height: 64px;
      border-radius: 16px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 30px;
      color: #fff;
      margin-right: 16px;
      &.online { background: linear-gradient(135deg, #43cea2, #185a9d); }
      &.session { background: linear-gradient(135deg, #667eea, #764ba2); }
      &.response { background: linear-gradient(135deg, #f7971e, #ffd200); }
      &.sat { background: linear-gradient(135deg, #eb3349, #f45c43); }
    }
    .kpi-info {
      flex: 1;
      .kpi-label { font-size: 13px; color: #909399; }
      .kpi-value {
        font-size: 28px;
        font-weight: 700;
        color: #303133;
        margin-top: 4px;
        display: inline-block;
      }
      .kpi-unit {
        display: inline-block;
        font-size: 13px;
        color: #909399;
        margin-left: 4px;
      }
      .kpi-trend {
        font-size: 12px;
        margin-top: 4px;
        display: flex;
        align-items: center;
        gap: 4px;
        &.up { color: #67c23a; }
        &.down { color: #f56c6c; }
      }
    }
  }
  .chart-card { margin-bottom: 16px; }
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    .title { font-weight: 600; font-size: 15px; }
  }
  .rank-badge {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    width: 24px;
    height: 24px;
    border-radius: 50%;
    color: #fff;
    font-weight: 700;
    &.rank-1 { background: linear-gradient(135deg, #f6d365, #fda085); }
    &.rank-2 { background: linear-gradient(135deg, #c3cfe2, #b5c3d1); }
    &.rank-3 { background: linear-gradient(135deg, #e0c3fc, #8ec5fc); }
  }
}
</style>
