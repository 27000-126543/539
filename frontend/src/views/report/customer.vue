<template>
  <div class="customer-report">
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
        <el-form-item label="渠道来源">
          <el-select v-model="filterForm.channels" multiple collapse-tags placeholder="全部渠道" clearable style="width: 260px">
            <el-option label="APP注册" value="APP" />
            <el-option label="小程序" value="MINIAPP" />
            <el-option label="官网" value="WEB" />
            <el-option label="线下门店" value="STORE" />
            <el-option label="广告投放" value="AD" />
            <el-option label="推荐拉新" value="REFERRAL" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">
            <el-icon><Search /></el-icon>查询
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="16" class="kpi-cards">
      <el-col :span="5">
        <el-card shadow="hover" class="kpi-card total">
          <div class="kpi-icon">
            <el-icon><User /></el-icon>
          </div>
          <div class="kpi-info">
            <div class="kpi-label">总客户数</div>
            <div class="kpi-value">{{ formatNum(kpiData.total) }}</div>
            <div class="kpi-trend up"><el-icon><Top /></el-icon> 12.5%</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="5">
        <el-card shadow="hover" class="kpi-card new">
          <div class="kpi-icon">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div class="kpi-info">
            <div class="kpi-label">新增客户</div>
            <div class="kpi-value">{{ formatNum(kpiData.newCustomers) }}</div>
            <div class="kpi-trend up"><el-icon><Top /></el-icon> 8.3%</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="5">
        <el-card shadow="hover" class="kpi-card active">
          <div class="kpi-icon">
            <el-icon><Avatar /></el-icon>
          </div>
          <div class="kpi-info">
            <div class="kpi-label">活跃客户</div>
            <div class="kpi-value">{{ formatNum(kpiData.active) }}</div>
            <div class="kpi-trend up"><el-icon><Top /></el-icon> 5.2%</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="5">
        <el-card shadow="hover" class="kpi-card lost">
          <div class="kpi-icon">
            <el-icon><UserRemove /></el-icon>
          </div>
          <div class="kpi-info">
            <div class="kpi-label">流失客户</div>
            <div class="kpi-value">{{ formatNum(kpiData.lost) }}</div>
            <div class="kpi-trend down"><el-icon><Bottom /></el-icon> 2.1%</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" class="kpi-card high">
          <div class="kpi-icon">
            <el-icon><Diamond /></el-icon>
          </div>
          <div class="kpi-info">
            <div class="kpi-label">高价值</div>
            <div class="kpi-value">{{ formatNum(kpiData.highValue) }}</div>
            <div class="kpi-trend up"><el-icon><Top /></el-icon> 15.8%</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="14">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="title">RFM 客户价值模型</span>
              <div class="legend-info">
                <span class="dot r1"></span>低价值
                <span class="dot r2"></span>中价值
                <span class="dot r3"></span>高价值
                <span class="dot r4"></span>VIP
              </div>
            </div>
          </template>
          <div ref="rfmChartRef" style="height: 420px"></div>
          <el-row class="rfm-desc">
            <el-col :span="12">
              <el-descriptions size="small" :column="1" border title="RFM 指标说明">
                <el-descriptions-item label="R(Recency)">最近一次消费时间，数值越小越新</el-descriptions-item>
                <el-descriptions-item label="F(Frequency)">消费频次，X轴，越大越活跃</el-descriptions-item>
                <el-descriptions-item label="M(Monetary)">消费金额，Y轴，越大价值越高</el-descriptions-item>
              </el-descriptions>
            </el-col>
            <el-col :span="12">
              <el-descriptions size="small" :column="1" border title="分层统计">
                <el-descriptions-item label="VIP客户 (2%)">
                  <span style="color: #d946ef">3,200 人，贡献42%营收</span>
                </el-descriptions-item>
                <el-descriptions-item label="高价值 (18%)">
                  <span style="color: #f97316">28,800 人，贡献38%营收</span>
                </el-descriptions-item>
                <el-descriptions-item label="中价值 (45%)">
                  <span style="color: #3b82f6">72,000 人，贡献17%营收</span>
                </el-descriptions-item>
                <el-descriptions-item label="低价值 (35%)">
                  <span style="color: #94a3b8">56,000 人，贡献3%营收</span>
                </el-descriptions-item>
              </el-descriptions>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="never" class="chart-card">
          <template #header><span class="title">客户生命周期转化漏斗</span></template>
          <div ref="lifeFunnelRef" style="height: 420px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="16">
        <el-card shadow="never" class="chart-card">
          <template #header><span class="title">客户地域分布（热力图）</span></template>
          <div ref="mapChartRef" style="height: 480px"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="chart-card">
          <template #header><span class="title">客户等级分布</span></template>
          <div ref="levelChartRef" style="height: 320px"></div>
          <el-table :data="levelData" size="small" style="margin-top: 16px">
            <el-table-column prop="name" label="等级" width="100" />
            <el-table-column prop="count" label="人数" width="100">
              <template #default="{ row }">{{ formatNum(row.count) }}</template>
            </el-table-column>
            <el-table-column prop="percent" label="占比" width="100">
              <template #default="{ row }">
                <el-progress :percentage="row.percent" :stroke-width="6" :color="row.color" />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { Search, User, UserFilled, Avatar, UserRemove, Diamond, Top, Bottom } from '@element-plus/icons-vue'
import { getCustomerReport } from '@/api/report/customer'

const filterForm = reactive({ dateRange: [], channels: [] })

const kpiData = reactive({
  total: 0, newCustomers: 0, active: 0, lost: 0, highValue: 0
})

function formatNum(n) {
  if (!n) return '0'
  if (n >= 10000) return (n / 10000).toFixed(1) + 'w'
  return n.toLocaleString()
}

function mockKpi() {
  kpiData.total = 160000
  kpiData.newCustomers = 8600
  kpiData.active = 68500
  kpiData.lost = 4200
  kpiData.highValue = 3200
}

const levelData = ref([
  { name: '钻石VIP', count: 3200, percent: 2, color: '#a855f7' },
  { name: '金卡', count: 28800, percent: 18, color: '#f59e0b' },
  { name: '银卡', count: 48000, percent: 30, color: '#64748b' },
  { name: '普通会员', count: 80000, percent: 50, color: '#0ea5e9' }
])

const rfmChartRef = ref(null)
const lifeFunnelRef = ref(null)
const mapChartRef = ref(null)
const levelChartRef = ref(null)

let rfmChart = null, lifeFunnelChart = null, mapChart = null, levelChart = null

function generateRfmData() {
  const layers = [
    { name: '低价值', count: 560, minX: 1, maxX: 15, minY: 0, maxY: 2000, color: '#94a3b8' },
    { name: '中价值', count: 720, minX: 8, maxX: 40, minY: 1000, maxY: 8000, color: '#3b82f6' },
    { name: '高价值', count: 288, minX: 20, maxX: 80, minY: 5000, maxY: 30000, color: '#f97316' },
    { name: 'VIP', count: 32, minX: 50, maxX: 200, minY: 20000, maxY: 100000, color: '#d946ef' }
  ]
  const series = layers.map(layer => {
    const data = []
    for (let i = 0; i < layer.count; i++) {
      const x = Math.random() * (layer.maxX - layer.minX) + layer.minX
      const y = Math.random() * (layer.maxY - layer.minY) + layer.minY
      const z = Math.random() * 100 + 1
      data.push([Number(x.toFixed(1)), Number(y.toFixed(0)), Number(z.toFixed(1))])
    }
    return {
      name: layer.name,
      type: 'scatter',
      symbolSize: function (val) { return Math.min(Math.max(val[2] / 6, 4), 16) },
      itemStyle: {
        color: layer.color,
        opacity: 0.65
      },
      emphasis: {
        focus: 'series',
        itemStyle: { opacity: 0.95, shadowBlur: 10 }
      },
      data
    }
  })
  return series
}

function initRfmChart() {
  if (!rfmChartRef.value) return
  if (rfmChart) rfmChart.dispose()
  rfmChart = echarts.init(rfmChartRef.value)
  rfmChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: p => `${p.seriesName}<br/>频次(F): ${p.value[0]}次<br/>金额(M): ¥${p.value[1]}<br/>新鲜度(R): ${p.value[2]}`
    },
    legend: { show: false },
    grid: { left: 60, right: 40, top: 30, bottom: 60 },
    xAxis: {
      name: '消费频次(次)',
      nameLocation: 'middle',
      nameGap: 30,
      splitLine: { show: true, lineStyle: { type: 'dashed', color: '#eee' } }
    },
    yAxis: {
      name: '消费金额(元)',
      nameLocation: 'middle',
      nameGap: 50,
      splitLine: { show: true, lineStyle: { type: 'dashed', color: '#eee' } }
    },
    series: generateRfmData()
  })
}

function initLifeFunnel() {
  if (!lifeFunnelRef.value) return
  if (lifeFunnelChart) lifeFunnelChart.dispose()
  lifeFunnelChart = echarts.init(lifeFunnelRef.value)
  const data = [
    { value: 160000, name: '潜在客户', rate: null },
    { value: 96000, name: '意向客户', rate: 60.0 },
    { value: 64000, name: '成交客户', rate: 66.7 },
    { value: 48000, name: '活跃客户', rate: 75.0 },
    { value: 4800, name: '流失客户', rate: 10.0 }
  ]
  lifeFunnelChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: p => {
        const d = data.find(i => i.name === p.name)
        return `${p.name}<br/>数量: ${d.value.toLocaleString()}人<br/>${d.rate ? ('转化率: ' + d.rate + '%') : '初始'}`
      }
    },
    legend: { show: false },
    series: [{
      name: '生命周期',
      type: 'funnel',
      left: '10%',
      top: 20,
      bottom: 20,
      width: '80%',
      min: 0,
      max: 180000,
      sort: 'descending',
      gap: 8,
      label: {
        show: true,
        position: 'inside',
        formatter: params => {
          const d = data.find(i => i.name === params.name)
          return `{a|${params.name}}\n{b|${d.value.toLocaleString()}人}${d.rate ? '\n{c|转化' + d.rate + '%}' : ''}`
        },
        rich: {
          a: { fontSize: 14, color: '#fff', lineHeight: 22, fontWeight: 600 },
          b: { fontSize: 16, color: '#fff', lineHeight: 22 },
          c: { fontSize: 12, color: '#fef3c7', lineHeight: 18 }
        }
      },
      labelLine: { show: false },
      itemStyle: {
        borderColor: '#fff',
        borderWidth: 2,
        borderRadius: 4
      },
      data: [
        { value: 160000, name: '潜在客户', itemStyle: { color: '#60a5fa' } },
        { value: 96000, name: '意向客户', itemStyle: { color: '#34d399' } },
        { value: 64000, name: '成交客户', itemStyle: { color: '#fbbf24' } },
        { value: 48000, name: '活跃客户', itemStyle: { color: '#fb923c' } },
        { value: 4800, name: '流失客户', itemStyle: { color: '#f87171' } }
      ]
    }]
  })
}

function initMapChart() {
  if (!mapChartRef.value) return
  if (mapChart) mapChart.dispose()
  mapChart = echarts.init(mapChartRef.value)
  const provinces = ['北京','上海','广东','江苏','浙江','山东','四川','河南','湖北','湖南','福建','安徽','河北','陕西','辽宁','江西','重庆','广西','云南','山西','贵州','黑龙江','吉林','新疆','甘肃','内蒙古','海南','宁夏','青海','西藏','天津']
  const mapData = provinces.map(n => ({ name: n, value: Math.floor(Math.random() * 15000) + 500 }))
  mapChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: p => `${p.name}<br/>客户数: ${p.value ? p.value.toLocaleString() : 0}人`
    },
    visualMap: {
      min: 0,
      max: 15000,
      left: 20,
      bottom: 20,
      text: ['高', '低'],
      calculable: true,
      inRange: {
        color: ['#e0f3f8', '#abd9e9', '#74add1', '#4575b4', '#313695']
      }
    },
    geo: {
      map: 'china',
      roam: true,
      scaleLimit: { min: 0.8, max: 3 },
      label: { show: false },
      itemStyle: {
        areaColor: '#f8fafc',
        borderColor: '#cbd5e1'
      },
      emphasis: {
        label: { show: true, color: '#fff' },
        itemStyle: { areaColor: '#3b82f6' }
      }
    },
    series: [{
      name: '客户数',
      type: 'map',
      map: 'china',
      geoIndex: 0,
      data: mapData
    }]
  })
}

function initLevelChart() {
  if (!levelChartRef.value) return
  if (levelChart) levelChart.dispose()
  levelChart = echarts.init(levelChartRef.value)
  levelChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
    legend: { bottom: 0, type: 'scroll' },
    series: [{
      name: '客户等级',
      type: 'pie',
      radius: ['45%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, formatter: '{b}\n{d}%' },
      data: levelData.value.map(i => ({ name: i.name, value: i.count, itemStyle: { color: i.color } }))
    }]
  })
}

async function fetchData() {
  try {
    mockKpi()
    await nextTick()
    initRfmChart()
    initLifeFunnel()
    initMapChart()
    initLevelChart()
  } catch (e) {}
}

function handleReset() {
  filterForm.dateRange = []
  filterForm.channels = []
  fetchData()
}

const handleResize = () => {
  rfmChart && rfmChart.resize()
  lifeFunnelChart && lifeFunnelChart.resize()
  mapChart && mapChart.resize()
  levelChart && levelChart.resize()
}

onMounted(() => {
  fetchData()
  window.addEventListener('resize', handleResize)
})
onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  rfmChart && rfmChart.dispose()
  lifeFunnelChart && lifeFunnelChart.dispose()
  mapChart && mapChart.dispose()
  levelChart && levelChart.dispose()
})
</script>

<style scoped lang="scss">
.customer-report {
  padding: 16px;
  .filter-card { margin-bottom: 16px; }
  .kpi-cards { margin-bottom: 16px; }
  .kpi-card {
    display: flex;
    align-items: center;
    .kpi-icon {
      width: 52px;
      height: 52px;
      border-radius: 14px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 26px;
      color: #fff;
      margin-right: 12px;
    }
    &.total .kpi-icon { background: linear-gradient(135deg, #6366f1, #8b5cf6); }
    &.new .kpi-icon { background: linear-gradient(135deg, #10b981, #059669); }
    &.active .kpi-icon { background: linear-gradient(135deg, #3b82f6, #0ea5e9); }
    &.lost .kpi-icon { background: linear-gradient(135deg, #ef4444, #dc2626); }
    &.high .kpi-icon { background: linear-gradient(135deg, #f59e0b, #d97706); }
    .kpi-info {
      flex: 1;
      .kpi-label { font-size: 13px; color: #909399; }
      .kpi-value { font-size: 24px; font-weight: 700; color: #303133; margin-top: 4px; }
      .kpi-trend {
        font-size: 12px;
        margin-top: 4px;
        display: flex;
        align-items: center;
        gap: 3px;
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
    .legend-info {
      font-size: 12px;
      display: flex;
      gap: 14px;
      align-items: center;
      .dot {
        display: inline-block;
        width: 10px;
        height: 10px;
        border-radius: 50%;
        margin-right: 4px;
        &.r1 { background: #94a3b8; }
        &.r2 { background: #3b82f6; }
        &.r3 { background: #f97316; }
        &.r4 { background: #d946ef; }
      }
    }
  }
  .rfm-desc { margin-top: 20px; }
}
</style>
