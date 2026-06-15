<template>
  <div class="realtime-dashboard">
    <header class="dashboard-header">
      <div class="decor left">
        <span></span><span></span><span></span>
      </div>
      <div class="header-content">
        <h1 class="title">
          <el-icon class="logo-icon"><Monitor /></el-icon>
          全渠道客户关系管理系统 · 实时监控大屏
        </h1>
        <div class="meta">
          <div class="clock">
            <el-icon><Clock /></el-icon>
            <span>{{ currentTime }}</span>
          </div>
          <div class="weather">
            <el-icon><Sunny /></el-icon>
            <span>北京 晴 26°C | 湿度 45% | 空气优</span>
          </div>
        </div>
      </div>
      <div class="decor right">
        <span></span><span></span><span></span>
      </div>
    </header>

    <div class="dashboard-body">
      <section class="col col-left">
        <div class="panel">
          <div class="panel-title">
            <span class="title-bar"></span>
            全渠道流量监控
            <span class="update-tip">每3秒自动刷新</span>
          </div>
          <div class="channel-grid">
            <div
              v-for="ch in channelData"
              :key="ch.key"
              class="channel-card"
              :class="'ch-' + ch.key"
            >
              <div class="ch-icon"><el-icon><component :is="ch.icon" /></el-icon></div>
              <div class="ch-info">
                <div class="ch-name">{{ ch.name }}</div>
                <div class="ch-value">
                  <span class="num-scroll">{{ ch.value.toLocaleString() }}</span>
                </div>
                <div class="ch-trend" :class="ch.trend >= 0 ? 'up' : 'down'">
                  {{ ch.trend >= 0 ? '↑' : '↓' }} {{ Math.abs(ch.trend) }}%
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="panel">
          <div class="panel-title">
            <span class="title-bar"></span>
            坐席实时状态
          </div>
          <div class="agent-status">
            <div class="status-summary">
              <div class="ss-item"><span class="dot online"></span>在线 <b>{{ agentSummary.online }}</b></div>
              <div class="ss-item"><span class="dot busy"></span>忙碌 <b>{{ agentSummary.busy }}</b></div>
              <div class="ss-item"><span class="dot rest"></span>小休 <b>{{ agentSummary.rest }}</b></div>
              <div class="ss-item"><span class="dot offline"></span>离线 <b>{{ agentSummary.offline }}</b></div>
            </div>
            <div class="agent-list">
              <div v-for="a in agentList" :key="a.id" class="agent-item">
                <div class="agent-avatar">
                  <el-avatar :size="32" :style="{ background: a.color }">{{ a.name.slice(-2) }}</el-avatar>
                  <span class="status-dot" :class="a.status"></span>
                </div>
                <div class="agent-meta">
                  <div class="agent-name">{{ a.name }}</div>
                  <div class="agent-dept">{{ a.dept }}</div>
                </div>
                <div class="agent-session">
                  <span class="session-count">{{ a.sessions }}</span>
                  <span class="session-label">会话中</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="col col-center">
        <div class="panel">
          <div class="panel-title">
            <span class="title-bar"></span>
            今日实时会话趋势（分钟级）
            <span class="live-dot"><span></span>LIVE</span>
          </div>
          <div ref="sessionLineRef" class="chart-container"></div>
        </div>

        <el-row :gutter="12">
          <el-col :span="10">
            <div class="panel">
              <div class="panel-title">
                <span class="title-bar"></span>
                工单处理进度
              </div>
              <div class="wo-progress-wrap">
                <div class="wo-ring">
                  <div ref="woRingRef" class="ring-chart"></div>
                  <div class="ring-center">
                    <div class="percent">{{ woProgress.percent }}%</div>
                    <div class="label">处理完成率</div>
                  </div>
                </div>
                <div class="wo-stats">
                  <div class="ws-item">
                    <div class="ws-label">待处理</div>
                    <div class="ws-value pending">{{ woProgress.pending }}</div>
                  </div>
                  <div class="ws-item">
                    <div class="ws-label">处理中</div>
                    <div class="ws-value processing">{{ woProgress.processing }}</div>
                  </div>
                  <div class="ws-item">
                    <div class="ws-label">已完成</div>
                    <div class="ws-value done">{{ woProgress.done }}</div>
                  </div>
                  <div class="ws-item">
                    <div class="ws-label">总工单</div>
                    <div class="ws-value total">{{ woProgress.total }}</div>
                  </div>
                </div>
              </div>
            </div>
          </el-col>
          <el-col :span="14">
            <div class="panel">
              <div class="panel-title">
                <span class="title-bar"></span>
                最新消息动态
              </div>
              <div class="msg-scroll">
                <div class="msg-header">
                  <span style="width: 100px">时间</span>
                  <span style="width: 100px">渠道</span>
                  <span style="flex: 1">内容摘要</span>
                  <span style="width: 80px">状态</span>
                </div>
                <div class="msg-body">
                  <div ref="msgScrollInner" class="msg-inner">
                    <div v-for="(m, idx) in messageList" :key="idx" class="msg-item">
                      <span class="m-time" style="width: 100px">{{ m.time }}</span>
                      <span class="m-channel" :style="{ width: '100px', color: m.color }">{{ m.channel }}</span>
                      <span class="m-content" style="flex: 1">{{ m.content }}</span>
                      <span class="m-status" style="width: 80px">
                        <el-tag size="small" :type="m.tagType" effect="dark">{{ m.status }}</el-tag>
                      </span>
                    </div>
                    <div v-for="(m, idx) in messageList" :key="'dup-' + idx" class="msg-item">
                      <span class="m-time" style="width: 100px">{{ m.time }}</span>
                      <span class="m-channel" :style="{ width: '100px', color: m.color }">{{ m.channel }}</span>
                      <span class="m-content" style="flex: 1">{{ m.content }}</span>
                      <span class="m-status" style="width: 80px">
                        <el-tag size="small" :type="m.tagType" effect="dark">{{ m.status }}</el-tag>
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </section>

      <section class="col col-right">
        <div class="panel">
          <div class="panel-title">
            <span class="title-bar"></span>
            客户满意度指数
          </div>
          <div class="sat-wrap">
            <div ref="satGaugeRef" class="gauge-chart"></div>
            <div class="sat-summary">
              <div class="sat-row">
                <span>评价总数</span>
                <b>{{ satData.total }}</b>
              </div>
              <div class="sat-row">
                <span>非常满意</span>
                <b class="very-good">{{ satData.veryGood }}</b>
              </div>
              <div class="sat-row">
                <span>满意</span>
                <b class="good">{{ satData.good }}</b>
              </div>
              <div class="sat-row">
                <span>一般</span>
                <b class="normal">{{ satData.normal }}</b>
              </div>
              <div class="sat-row">
                <span>不满意</span>
                <b class="bad">{{ satData.bad }}</b>
              </div>
            </div>
          </div>
        </div>

        <div class="panel">
          <div class="panel-title">
            <span class="title-bar"></span>
            工单转化漏斗
          </div>
          <div ref="woFunnelRef" class="chart-container-sm"></div>
        </div>

        <div class="panel">
          <div class="panel-title">
            <span class="title-bar"></span>
            最近告警
            <span class="alert-count" v-if="alertList.length">{{ alertList.length }}条</span>
          </div>
          <el-table :data="alertList" size="small" class="alert-table" :header-cell-style="tableHeaderStyle" :cell-style="tableCellStyle">
            <el-table-column prop="time" label="时间" width="70" show-overflow-tooltip />
            <el-table-column prop="level" label="级别" width="60">
              <template #default="{ row }">
                <el-tag size="small" :type="row.levelType" effect="dark">{{ row.level }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="content" label="告警内容" show-overflow-tooltip />
          </el-table>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { Monitor, Clock, Sunny, Iphone, Message, ChatDotRound, Phone, Promotion, Location } from '@element-plus/icons-vue'
import { getDashboardData } from '@/api/report/marketing'

const currentTime = ref('')
let timerClock = null
function updateClock() {
  const d = new Date()
  const p = n => String(n).padStart(2, '0')
  currentTime.value = `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`
}

const channelData = reactive([
  { key: 'app', name: 'APP渠道', value: 4820, trend: 12.5, icon: Iphone },
  { key: 'wechat', name: '微信渠道', value: 3650, trend: 8.3, icon: Message },
  { key: 'web', name: '官网在线', value: 2890, trend: -2.1, icon: ChatDotRound },
  { key: 'phone', name: '呼叫中心', value: 1820, trend: 5.6, icon: Phone },
  { key: 'email', name: '邮件工单', value: 960, trend: 1.8, icon: Promotion },
  { key: 'store', name: '门店反馈', value: 420, trend: -0.9, icon: Location }
])

const agentSummary = reactive({ online: 68, busy: 32, rest: 8, offline: 12 })

const agentList = ref([])
function genAgents() {
  const names = ['张伟', '王芳', '李娜', '刘洋', '陈静', '杨帆', '赵磊', '黄丽', '周敏', '吴强']
  const depts = ['客服一部', '客服二部', 'VIP客服', '投诉处理']
  const statuses = ['online', 'busy', 'rest', 'online', 'busy']
  const colors = ['#6366f1', '#06b6d4', '#f59e0b', '#10b981', '#ec4899', '#8b5cf6']
  agentList.value = names.map((n, i) => ({
    id: i + 1,
    name: n,
    dept: depts[i % depts.length],
    status: statuses[i % statuses.length],
    sessions: Math.floor(Math.random() * 8),
    color: colors[i % colors.length]
  }))
}

const sessionLineRef = ref(null)
let sessionLineChart = null

function genMinuteLabels() {
  const arr = []
  const now = new Date()
  for (let i = 59; i >= 0; i--) {
    const d = new Date(now.getTime() - i * 60 * 1000)
    arr.push(String(d.getHours()).padStart(2, '0') + ':' + String(d.getMinutes()).padStart(2, '0'))
  }
  return arr
}
function genSessionData(max = 120) {
  return Array.from({ length: 60 }, () => Math.floor(Math.random() * max + 20))
}

function initSessionLine() {
  if (!sessionLineRef.value) return
  if (sessionLineChart) sessionLineChart.dispose()
  sessionLineChart = echarts.init(sessionLineRef.value, 'dark')
  sessionLineChart.setOption({
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis' },
    legend: {
      data: ['进线会话', '在线会话'],
      textStyle: { color: '#cbd5e1' },
      top: 0
    },
    grid: { left: 40, right: 20, top: 40, bottom: 30 },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: genMinuteLabels(),
      axisLine: { lineStyle: { color: '#334155' } },
      axisLabel: { color: '#94a3b8', fontSize: 10 }
    },
    yAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#1e293b' } },
      axisLabel: { color: '#94a3b8', fontSize: 10 }
    },
    series: [
      {
        name: '进线会话',
        type: 'line',
        smooth: true,
        symbol: 'none',
        data: genSessionData(120),
        lineStyle: { width: 2, color: '#22d3ee' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(34,211,238,0.45)' },
            { offset: 1, color: 'rgba(34,211,238,0.02)' }
          ])
        }
      },
      {
        name: '在线会话',
        type: 'line',
        smooth: true,
        symbol: 'none',
        data: genSessionData(80),
        lineStyle: { width: 2, color: '#a78bfa' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(167,139,250,0.4)' },
            { offset: 1, color: 'rgba(167,139,250,0.02)' }
          ])
        }
      }
    ]
  })
}

const woRingRef = ref(null)
let woRingChart = null
const woProgress = reactive({ total: 2580, pending: 320, processing: 560, done: 1700, percent: 65.9 })

function initWoRing() {
  if (!woRingRef.value) return
  if (woRingChart) woRingChart.dispose()
  woRingChart = echarts.init(woRingRef.value, 'dark')
  woRingChart.setOption({
    backgroundColor: 'transparent',
    series: [{
      type: 'pie',
      radius: ['68%', '82%'],
      avoidLabelOverlap: false,
      label: { show: false },
      labelLine: { show: false },
      startAngle: 90,
      data: [
        { value: woProgress.done, itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 1, [
            { offset: 0, color: '#10b981' },
            { offset: 1, color: '#059669' }
          ])
        }},
        { value: woProgress.processing, itemStyle: { color: '#f59e0b' } },
        { value: woProgress.pending, itemStyle: { color: '#64748b' } }
      ]
    }]
  })
}

const messageList = ref([])
const channels = [
  { name: 'APP', color: '#22d3ee' },
  { name: '微信', color: '#34d399' },
  { name: '电话', color: '#f59e0b' },
  { name: '网站', color: '#a78bfa' },
  { name: '邮件', color: '#f472b6' }
]
const statuses = [
  { s: '已分配', t: 'success' },
  { s: '处理中', t: 'warning' },
  { s: '待跟进', t: 'primary' },
  { s: '已解决', t: 'info' }
]
const contents = [
  '客户咨询订单发货状态，物流信息查询',
  '投诉商品质量问题，要求退换货处理',
  '反馈APP登录异常，验证码无法接收',
  '询问会员积分兑换规则与活动详情',
  '申请开具发票，提供发票抬头信息',
  '建议增加夜间人工客服服务时段',
  '表扬客服服务态度，给予五星好评',
  '修改收货地址，订单尚在出库中'
]
function genMessages() {
  const now = new Date()
  const p = n => String(n).padStart(2, '0')
  messageList.value = Array.from({ length: 12 }, (_, i) => {
    const ch = channels[i % channels.length]
    const st = statuses[i % statuses.length]
    const t = new Date(now.getTime() - i * 3 * 60 * 1000)
    return {
      time: `${p(t.getHours())}:${p(t.getMinutes())}:${p(t.getSeconds())}`,
      channel: ch.name,
      color: ch.color,
      content: contents[i % contents.length],
      status: st.s,
      tagType: st.t
    }
  })
}

const satGaugeRef = ref(null)
let satGaugeChart = null
const satData = reactive({ total: 8650, veryGood: 4820, good: 2890, normal: 720, bad: 220, score: 94.6 })

function initSatGauge() {
  if (!satGaugeRef.value) return
  if (satGaugeChart) satGaugeChart.dispose()
  satGaugeChart = echarts.init(satGaugeRef.value, 'dark')
  satGaugeChart.setOption({
    backgroundColor: 'transparent',
    series: [{
      type: 'gauge',
      startAngle: 210,
      endAngle: -30,
      min: 0,
      max: 100,
      splitNumber: 10,
      radius: '92%',
      axisLine: {
        lineStyle: {
          width: 14,
          color: [
            [0.6, '#ef4444'],
            [0.8, '#f59e0b'],
            [1, '#10b981']
          ]
        }
      },
      pointer: { itemStyle: { color: '#e2e8f0' }, width: 4, length: '60%' },
      axisTick: { length: 6, lineStyle: { color: '#475569', width: 1 } },
      splitLine: { length: 12, lineStyle: { color: '#94a3b8', width: 2 } },
      axisLabel: { color: '#94a3b8', fontSize: 10, distance: 18 },
      detail: {
        valueAnimation: true,
        formatter: '{value}分',
        fontSize: 26,
        fontWeight: 700,
        offsetCenter: [0, '30%'],
        color: '#f8fafc'
      },
      title: { show: false },
      data: [{ value: satData.score }]
    }]
  })
}

const woFunnelRef = ref(null)
let woFunnelChart = null

function initWoFunnel() {
  if (!woFunnelRef.value) return
  if (woFunnelChart) woFunnelChart.dispose()
  woFunnelChart = echarts.init(woFunnelRef.value, 'dark')
  woFunnelChart.setOption({
    backgroundColor: 'transparent',
    tooltip: { trigger: 'item', formatter: '{b}: {c}' },
    legend: { show: false },
    series: [{
      name: '工单',
      type: 'funnel',
      left: '8%',
      top: 10,
      bottom: 10,
      width: '84%',
      sort: 'descending',
      gap: 3,
      label: {
        show: true,
        position: 'inside',
        color: '#fff',
        fontSize: 11,
        formatter: '{b}\n{c}'
      },
      itemStyle: { borderColor: 'transparent' },
      data: [
        { value: 2580, name: '创建工单', itemStyle: { color: '#6366f1' } },
        { value: 2260, name: '分配坐席', itemStyle: { color: '#8b5cf6' } },
        { value: 2080, name: '响应客户', itemStyle: { color: '#06b6d4' } },
        { value: 1920, name: '处理问题', itemStyle: { color: '#10b981' } },
        { value: 1700, name: '关闭工单', itemStyle: { color: '#059669' } }
      ]
    }]
  })
}

const alertList = ref([])
function genAlerts() {
  const levels = [
    { l: '紧急', t: 'danger' },
    { l: '重要', t: 'warning' },
    { l: '提醒', t: 'info' }
  ]
  const alerts = [
    '坐席张伟离线超过30分钟未登录',
    '电话队列等待人数超过10人告警',
    '微信渠道消息响应超时 (>60s)',
    'VIP客户投诉工单未及时处理',
    '系统接口调用异常率超过阈值',
    '高优先级工单处理SLA即将超时'
  ]
  const now = new Date()
  const p = n => String(n).padStart(2, '0')
  alertList.value = Array.from({ length: 6 }, (_, i) => {
    const lv = levels[i % levels.length]
    const t = new Date(now.getTime() - i * 8 * 60 * 1000)
    return {
      time: `${p(t.getHours())}:${p(t.getMinutes())}`,
      level: lv.l,
      levelType: lv.t,
      content: alerts[i % alerts.length]
    }
  })
}

const tableHeaderStyle = () => ({ background: 'rgba(30,41,59,0.9)', color: '#cbd5e1', borderColor: '#1e293b' })
const tableCellStyle = () => ({ background: 'transparent', color: '#cbd5e1', borderColor: '#1e293b' })

let refreshTimer = null
let scrollTimer = null
const msgScrollInner = ref(null)
function startMsgScroll() {
  if (!msgScrollInner.value) return
  let top = 0
  scrollTimer = setInterval(() => {
    top += 1
    if (msgScrollInner.value) {
      const half = msgScrollInner.value.scrollHeight / 2
      if (top >= half) top = 0
      msgScrollInner.value.style.transform = `translateY(-${top}px)`
    }
  }, 60)
}

function refreshData() {
  channelData.forEach(ch => {
    ch.value += Math.floor((Math.random() - 0.4) * 20)
    if (ch.value < 0) ch.value = Math.abs(ch.value)
    ch.trend = Number((Math.random() * 20 - 6).toFixed(1))
  })
  agentSummary.online = 60 + Math.floor(Math.random() * 20)
  agentSummary.busy = 20 + Math.floor(Math.random() * 20)
  agentSummary.rest = 4 + Math.floor(Math.random() * 8)
  agentSummary.offline = 8 + Math.floor(Math.random() * 10)
  agentList.value.forEach(a => { a.sessions = Math.floor(Math.random() * 8) })
  if (sessionLineChart) {
    const opt = sessionLineChart.getOption()
    opt.series[0].data.shift()
    opt.series[0].data.push(Math.floor(Math.random() * 120 + 20))
    opt.series[1].data.shift()
    opt.series[1].data.push(Math.floor(Math.random() * 80 + 20))
    sessionLineChart.setOption(opt)
  }
  woProgress.done = 1600 + Math.floor(Math.random() * 200)
  woProgress.processing = 500 + Math.floor(Math.random() * 120)
  woProgress.pending = 280 + Math.floor(Math.random() * 80)
  woProgress.total = woProgress.done + woProgress.processing + woProgress.pending
  woProgress.percent = Number(((woProgress.done / woProgress.total) * 100).toFixed(1))
  satData.score = Number((92 + Math.random() * 6).toFixed(1))
  if (satGaugeChart) satGaugeChart.setOption({ series: [{ data: [{ value: satData.score }] }] })
}

onMounted(async () => {
  updateClock()
  timerClock = setInterval(updateClock, 1000)
  genAgents()
  genMessages()
  genAlerts()
  await nextTick()
  initSessionLine()
  initWoRing()
  initSatGauge()
  initWoFunnel()
  startMsgScroll()
  refreshTimer = setInterval(refreshData, 3000)
})
onBeforeUnmount(() => {
  timerClock && clearInterval(timerClock)
  refreshTimer && clearInterval(refreshTimer)
  scrollTimer && clearInterval(scrollTimer)
  sessionLineChart && sessionLineChart.dispose()
  woRingChart && woRingChart.dispose()
  satGaugeChart && satGaugeChart.dispose()
  woFunnelChart && woFunnelChart.dispose()
})
</script>

<style scoped lang="scss">
.realtime-dashboard {
  min-height: 100vh;
  width: 100%;
  padding: 16px 20px;
  background:
    radial-gradient(circle at 20% 20%, rgba(99, 102, 241, 0.22), transparent 45%),
    radial-gradient(circle at 80% 10%, rgba(6, 182, 212, 0.20), transparent 50%),
    radial-gradient(circle at 50% 100%, rgba(16, 185, 129, 0.15), transparent 55%),
    linear-gradient(180deg, #0b1220 0%, #0f172a 50%, #0b1220 100%);
  color: #e2e8f0;
  box-sizing: border-box;
  overflow-x: hidden;
}
.dashboard-header {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 24px 20px;
  margin-bottom: 18px;
  border-bottom: 1px solid rgba(71, 85, 105, 0.6);
  .decor {
    display: flex;
    flex-direction: column;
    gap: 4px;
    width: 140px;
    &.left { align-items: flex-start; }
    &.right { align-items: flex-end; }
    span {
      display: block;
      height: 2px;
      background: linear-gradient(90deg, transparent, #22d3ee, transparent);
      &:nth-child(1) { width: 100%; }
      &:nth-child(2) { width: 70%; }
      &:nth-child(3) { width: 40%; }
    }
  }
  &.right span {
    background: linear-gradient(-90deg, transparent, #a78bfa, transparent);
  }
  .header-content {
    text-align: center;
    .title {
      margin: 0;
      font-size: 26px;
      font-weight: 800;
      letter-spacing: 2px;
      background: linear-gradient(90deg, #22d3ee, #a78bfa, #f472b6);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 10px;
      .logo-icon { font-size: 30px; color: #22d3ee; -webkit-text-fill-color: #22d3ee; }
    }
    .meta {
      margin-top: 10px;
      display: flex;
      gap: 32px;
      justify-content: center;
      font-size: 14px;
      color: #94a3b8;
      .clock, .weather {
        display: inline-flex;
        align-items: center;
        gap: 6px;
        .el-icon { color: #22d3ee; }
      }
    }
  }
}

.dashboard-body {
  display: grid;
  grid-template-columns: 1fr 1.4fr 1fr;
  gap: 16px;
  align-items: start;
}
.panel {
  position: relative;
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.85), rgba(15, 23, 42, 0.6));
  border: 1px solid rgba(71, 85, 105, 0.5);
  border-radius: 8px;
  padding: 14px 14px 16px;
  margin-bottom: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
  &::before, &::after {
    content: '';
    position: absolute;
    width: 14px;
    height: 14px;
    border: 2px solid #22d3ee;
  }
  &::before { top: -1px; left: -1px; border-right: none; border-bottom: none; }
  &::after { bottom: -1px; right: -1px; border-left: none; border-top: none; }
}
.panel-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 15px;
  font-weight: 600;
  color: #e2e8f0;
  padding-bottom: 10px;
  margin-bottom: 12px;
  border-bottom: 1px dashed rgba(71, 85, 105, 0.5);
  .title-bar {
    display: inline-block;
    width: 4px;
    height: 16px;
    background: linear-gradient(180deg, #22d3ee, #a78bfa);
    border-radius: 2px;
  }
  .update-tip {
    margin-left: auto;
    font-size: 11px;
    color: #64748b;
    font-weight: 400;
  }
  .live-dot {
    margin-left: auto;
    font-size: 11px;
    color: #ef4444;
    font-weight: 400;
    display: inline-flex;
    align-items: center;
    gap: 5px;
    span {
      display: inline-block;
      width: 8px;
      height: 8px;
      background: #ef4444;
      border-radius: 50%;
      box-shadow: 0 0 8px #ef4444;
      animation: blink 1s infinite;
    }
  }
  .alert-count {
    margin-left: auto;
    font-size: 11px;
    background: rgba(239, 68, 68, 0.15);
    color: #f87171;
    padding: 2px 8px;
    border-radius: 10px;
    font-weight: 400;
  }
}
@keyframes blink { 0%, 100% { opacity: 1; } 50% { opacity: 0.2; } }

.chart-container { width: 100%; height: 260px; }
.chart-container-sm { width: 100%; height: 220px; }

.col-left .channel-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}
.channel-card {
  position: relative;
  padding: 12px;
  border-radius: 8px;
  background: linear-gradient(135deg, rgba(30, 41, 59, 0.85), rgba(15, 23, 42, 0.7));
  border: 1px solid rgba(71, 85, 105, 0.6);
  display: flex;
  gap: 10px;
  align-items: center;
  overflow: hidden;
  &::after {
    content: '';
    position: absolute;
    top: 0; right: 0;
    width: 60px; height: 60px;
    border-radius: 50%;
    filter: blur(30px);
    opacity: 0.5;
  }
  &.ch-app::after { background: #22d3ee; }
  &.ch-wechat::after { background: #34d399; }
  &.ch-web::after { background: #a78bfa; }
  &.ch-phone::after { background: #f59e0b; }
  &.ch-email::after { background: #f472b6; }
  &.ch-store::after { background: #ec4899; }
  .ch-icon {
    width: 40px;
    height: 40px;
    border-radius: 10px;
    background: rgba(34, 211, 238, 0.15);
    color: #22d3ee;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 20px;
    flex-shrink: 0;
  }
  &.ch-wechat .ch-icon { background: rgba(52, 211, 153, 0.15); color: #34d399; }
  &.ch-web .ch-icon { background: rgba(167, 139, 250, 0.15); color: #a78bfa; }
  &.ch-phone .ch-icon { background: rgba(245, 158, 11, 0.15); color: #f59e0b; }
  &.ch-email .ch-icon { background: rgba(244, 114, 182, 0.15); color: #f472b6; }
  &.ch-store .ch-icon { background: rgba(236, 72, 153, 0.15); color: #ec4899; }
  .ch-info {
    flex: 1;
    min-width: 0;
    .ch-name { font-size: 12px; color: #94a3b8; }
    .ch-value {
      font-size: 22px;
      font-weight: 700;
      color: #f8fafc;
      line-height: 1.3;
      .num-scroll {
        background: linear-gradient(180deg, #f8fafc, #94a3b8);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
      }
    }
    .ch-trend {
      font-size: 11px;
      margin-top: 2px;
      &.up { color: #34d399; }
      &.down { color: #f87171; }
    }
  }
}

.status-summary {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  margin-bottom: 12px;
  .ss-item {
    padding: 8px;
    border-radius: 6px;
    background: rgba(30, 41, 59, 0.6);
    text-align: center;
    font-size: 12px;
    color: #94a3b8;
    b { display: block; color: #f8fafc; font-size: 18px; margin-top: 2px; }
    .dot {
      display: inline-block;
      width: 8px; height: 8px;
      border-radius: 50%;
      margin-right: 4px;
      &.online { background: #10b981; box-shadow: 0 0 6px #10b981; }
      &.busy { background: #f59e0b; box-shadow: 0 0 6px #f59e0b; }
      &.rest { background: #8b5cf6; }
      &.offline { background: #64748b; }
    }
  }
}
.agent-list {
  max-height: 240px;
  overflow-y: auto;
  &::-webkit-scrollbar { width: 4px; }
  &::-webkit-scrollbar-thumb { background: rgba(100, 116, 139, 0.5); border-radius: 2px; }
}
.agent-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 6px;
  border-radius: 6px;
  & + & { border-top: 1px dashed rgba(71, 85, 105, 0.35); }
  &:hover { background: rgba(30, 41, 59, 0.5); }
  .agent-avatar {
    position: relative;
    .status-dot {
      position: absolute;
      right: 0;
      bottom: 0;
      width: 10px;
      height: 10px;
      border: 2px solid #0f172a;
      border-radius: 50%;
      &.online { background: #10b981; }
      &.busy { background: #f59e0b; }
      &.rest { background: #8b5cf6; }
      &.offline { background: #64748b; }
    }
  }
  .agent-meta {
    flex: 1;
    min-width: 0;
    .agent-name { font-size: 13px; color: #e2e8f0; }
    .agent-dept { font-size: 11px; color: #64748b; margin-top: 2px; }
  }
  .agent-session {
    text-align: right;
    .session-count {
      display: inline-block;
      min-width: 22px;
      padding: 2px 6px;
      background: rgba(34, 211, 238, 0.15);
      color: #22d3ee;
      font-size: 12px;
      font-weight: 600;
      border-radius: 4px;
    }
    .session-label { display: block; font-size: 10px; color: #64748b; margin-top: 2px; }
  }
}

.wo-progress-wrap {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 6px 4px;
}
.wo-ring {
  position: relative;
  width: 150px;
  height: 150px;
  flex-shrink: 0;
  .ring-chart { width: 100%; height: 100%; }
  .ring-center {
    position: absolute;
    inset: 0;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    .percent {
      font-size: 26px;
      font-weight: 700;
      background: linear-gradient(180deg, #10b981, #059669);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
    .label { font-size: 11px; color: #94a3b8; margin-top: 2px; }
  }
}
.wo-stats {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  .ws-item {
    padding: 8px 10px;
    background: rgba(30, 41, 59, 0.5);
    border-radius: 6px;
    .ws-label { font-size: 11px; color: #94a3b8; }
    .ws-value {
      font-size: 18px;
      font-weight: 700;
      margin-top: 2px;
      &.pending { color: #94a3b8; }
      &.processing { color: #f59e0b; }
      &.done { color: #10b981; }
      &.total { color: #22d3ee; }
    }
  }
}

.msg-scroll {
  .msg-header {
    display: flex;
    gap: 8px;
    font-size: 12px;
    color: #94a3b8;
    padding: 8px 10px;
    background: rgba(30, 41, 59, 0.6);
    border-radius: 6px;
    margin-bottom: 6px;
  }
  .msg-body {
    height: 170px;
    overflow: hidden;
    position: relative;
  }
  .msg-inner {
    will-change: transform;
  }
  .msg-item {
    display: flex;
    gap: 8px;
    align-items: center;
    font-size: 12px;
    padding: 8px 10px;
    border-radius: 4px;
    color: #cbd5e1;
    border-bottom: 1px dashed rgba(71, 85, 105, 0.3);
    &:hover { background: rgba(30, 41, 59, 0.5); }
    .m-time { color: #94a3b8; font-family: 'Courier New', monospace; }
  }
}

.sat-wrap {
  display: flex;
  align-items: center;
  gap: 12px;
  .gauge-chart { width: 200px; height: 180px; flex-shrink: 0; }
  .sat-summary {
    flex: 1;
    .sat-row {
      display: flex;
      justify-content: space-between;
      padding: 6px 0;
      font-size: 12px;
      color: #94a3b8;
      border-bottom: 1px dashed rgba(71, 85, 105, 0.3);
      b { color: #e2e8f0; font-size: 14px;
        &.very-good { color: #10b981; }
        &.good { color: #22d3ee; }
        &.normal { color: #f59e0b; }
        &.bad { color: #f87171; }
      }
    }
  }
}

.alert-table {
  background: transparent !important;
  :deep(.el-table__inner-wrapper::before) { height: 0; }
  :deep(.el-table__body tr:hover > td.el-table__cell) { background: rgba(30, 41, 59, 0.7) !important; }
}

@media (max-width: 1400px) {
  .dashboard-body { grid-template-columns: 1fr 1fr; }
  .col-center { grid-column: span 2; }
}
@media (max-width: 960px) {
  .dashboard-body { grid-template-columns: 1fr; }
  .col-center { grid-column: span 1; }
}
</style>
