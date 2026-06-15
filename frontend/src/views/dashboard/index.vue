<template>
  <div class="dashboard-container">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="(card, index) in statCards" :key="index">
        <div class="stat-card" :style="{ background: card.gradient }">
          <div class="stat-info">
            <div class="stat-label">{{ card.label }}</div>
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-change" :class="card.trend">
              <el-icon>
                <CaretTop v-if="card.trend === 'up'" />
                <CaretBottom v-else />
              </el-icon>
              <span>{{ card.change }} 较昨日</span>
            </div>
          </div>
          <div class="stat-icon">
            <el-icon><component :is="card.icon" /></el-icon>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="charts-row">
      <el-col :span="8">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="card-title">客户等级分布</span>
            </div>
          </template>
          <div ref="pieChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="card-title">近7天会话趋势</span>
              <el-radio-group v-model="trendType" size="small">
                <el-radio-button label="session">会话数</el-radio-button>
                <el-radio-button label="message">消息数</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="lineChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="card-title">工单状态分布</span>
            </div>
          </template>
          <div ref="barChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row class="recent-row">
      <el-col :span="24">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="card-title">近期工作</span>
              <el-button type="primary" link size="small">查看全部</el-button>
            </div>
          </template>
          <el-table :data="recentWorkList" style="width: 100%">
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="row.tagType" size="small">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="内容" />
            <el-table-column prop="related" label="关联对象" width="150" />
            <el-table-column prop="operator" label="操作人" width="120" />
            <el-table-column prop="time" label="时间" width="180" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.statusType" size="small" effect="light">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'

const pieChartRef = ref()
const lineChartRef = ref()
const barChartRef = ref()

let pieChart = null
let lineChart = null
let barChart = null

const trendType = ref('session')

const statCards = reactive([
  {
    label: '今日新增客户',
    value: '128',
    change: '+12.5%',
    trend: 'up',
    gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    icon: 'UserFilled'
  },
  {
    label: '今日会话',
    value: '1,356',
    change: '+8.2%',
    trend: 'up',
    gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    icon: 'ChatLineSquare'
  },
  {
    label: '处理中工单',
    value: '47',
    change: '-5.3%',
    trend: 'down',
    gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    icon: 'Tickets'
  },
  {
    label: '满意度评分',
    value: '4.86',
    change: '+0.3%',
    trend: 'up',
    gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
    icon: 'StarFilled'
  }
])

const recentWorkList = reactive([
  {
    type: '工单',
    tagType: 'warning',
    title: '客户张先生反馈产品使用问题需要跟进解决',
    related: '工单 #WO20240105001',
    operator: '李经理',
    time: '2024-01-05 14:30',
    status: '处理中',
    statusType: 'warning'
  },
  {
    type: '会话',
    tagType: 'primary',
    title: '微信渠道新客户咨询产品套餐详情',
    related: '客户：王女士',
    operator: '客服小明',
    time: '2024-01-05 13:45',
    status: '已完成',
    statusType: 'success'
  },
  {
    type: '客户',
    tagType: 'success',
    title: '客户等级更新 - 升级为VIP客户',
    related: '客户：陈先生',
    operator: '系统',
    time: '2024-01-05 12:20',
    status: '已完成',
    statusType: 'success'
  },
  {
    type: '工单',
    tagType: 'warning',
    title: '售后服务工单等待审批',
    related: '工单 #WO20240105002',
    operator: '张主管',
    time: '2024-01-05 11:15',
    status: '待审批',
    statusType: 'info'
  },
  {
    type: '会话',
    tagType: 'primary',
    title: 'APP渠道客户投诉配送延迟',
    related: '客户：刘女士',
    operator: '客服小红',
    time: '2024-01-05 10:30',
    status: '处理中',
    statusType: 'warning'
  },
  {
    type: '客户',
    tagType: 'success',
    title: '批量导入新客户资料 50 条',
    related: '客户列表',
    operator: '数据管理员',
    time: '2024-01-05 09:45',
    status: '已完成',
    statusType: 'success'
  },
  {
    type: '工单',
    tagType: 'warning',
    title: '技术问题工单已分配给技术部',
    related: '工单 #WO20240104008',
    operator: '系统',
    time: '2024-01-05 09:00',
    status: '处理中',
    statusType: 'warning'
  }
])

const initPieChart = () => {
  if (!pieChartRef.value) return
  pieChart = echarts.init(pieChartRef.value)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      itemGap: 12,
      textStyle: {
        color: '#606266'
      }
    },
    series: [
      {
        name: '客户等级',
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 6,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          },
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.2)'
          }
        },
        data: [
          { value: 320, name: 'VIP客户', itemStyle: { color: '#f59e0b' } },
          { value: 580, name: '优质客户', itemStyle: { color: '#10b981' } },
          { value: 890, name: '普通客户', itemStyle: { color: '#3b82f6' } },
          { value: 240, name: '潜在客户', itemStyle: { color: '#8b5cf6' } },
          { value: 110, name: '沉睡客户', itemStyle: { color: '#9ca3af' } }
        ]
      }
    ]
  }

  pieChart.setOption(option)
}

const initLineChart = () => {
  if (!lineChartRef.value) return
  lineChart = echarts.init(lineChartRef.value)
  updateLineChart()
}

const updateLineChart = () => {
  if (!lineChart) return
  const dates = ['01-01', '01-02', '01-03', '01-04', '01-05', '01-06', '01-07']
  const sessionData = [820, 932, 1001, 1234, 1190, 1330, 1356]
  const messageData = [3200, 3800, 4200, 5100, 4800, 5500, 5800]

  const option = {
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLine: {
        lineStyle: {
          color: '#e5e7eb'
        }
      },
      axisLabel: {
        color: '#6b7280'
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      splitLine: {
        lineStyle: {
          color: '#f3f4f6',
          type: 'dashed'
        }
      },
      axisLabel: {
        color: '#6b7280'
      }
    },
    series: [
      {
        name: trendType.value === 'session' ? '会话数' : '消息数',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          width: 3,
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ])
        },
        itemStyle: {
          color: '#667eea',
          borderWidth: 2,
          borderColor: '#fff'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
            { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
          ])
        },
        data: trendType.value === 'session' ? sessionData : messageData
      }
    ]
  }

  lineChart.setOption(option)
}

watch(trendType, updateLineChart)

const initBarChart = () => {
  if (!barChartRef.value) return
  barChart = echarts.init(barChartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['待处理', '处理中', '待审核', '已完成', '已关闭'],
      axisLine: {
        lineStyle: {
          color: '#e5e7eb'
        }
      },
      axisLabel: {
        color: '#6b7280',
        interval: 0
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      splitLine: {
        lineStyle: {
          color: '#f3f4f6',
          type: 'dashed'
        }
      },
      axisLabel: {
        color: '#6b7280'
      }
    },
    series: [
      {
        name: '工单数',
        type: 'bar',
        barWidth: '45%',
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: (params) => {
            const colors = [
              new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#ef4444' },
                { offset: 1, color: '#fca5a5' }
              ]),
              new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#f59e0b' },
                { offset: 1, color: '#fcd34d' }
              ]),
              new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#8b5cf6' },
                { offset: 1, color: '#c4b5fd' }
              ]),
              new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#10b981' },
                { offset: 1, color: '#6ee7b7' }
              ]),
              new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#6b7280' },
                { offset: 1, color: '#d1d5db' }
              ])
            ]
            return colors[params.dataIndex]
          }
        },
        data: [23, 47, 18, 156, 64]
      }
    ]
  }

  barChart.setOption(option)
}

const handleResize = () => {
  pieChart?.resize()
  lineChart?.resize()
  barChart?.resize()
}

onMounted(() => {
  initPieChart()
  initLineChart()
  initBarChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  pieChart?.dispose()
  lineChart?.dispose()
  barChart?.dispose()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  width: 100%;

  .stats-row {
    margin-bottom: 20px;

    .stat-card {
      padding: 24px;
      border-radius: 12px;
      color: #fff;
      display: flex;
      align-items: center;
      justify-content: space-between;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
      transition: transform 0.3s, box-shadow 0.3s;

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
      }

      .stat-info {
        .stat-label {
          font-size: 14px;
          opacity: 0.9;
          margin-bottom: 8px;
        }

        .stat-value {
          font-size: 32px;
          font-weight: 700;
          margin-bottom: 8px;
          line-height: 1.2;
        }

        .stat-change {
          font-size: 13px;
          display: flex;
          align-items: center;
          gap: 4px;
          opacity: 0.85;

          &.up {
            color: #bbf7d0;
          }

          &.down {
            color: #fecaca;
          }
        }
      }

      .stat-icon {
        width: 64px;
        height: 64px;
        background: rgba(255, 255, 255, 0.2);
        border-radius: 16px;
        display: flex;
        align-items: center;
        justify-content: center;

        .el-icon {
          font-size: 32px;
        }
      }
    }
  }

  .charts-row {
    margin-bottom: 20px;

    .chart-card {
      height: 100%;
      border-radius: 12px;

      :deep(.el-card__header) {
        padding: 16px 20px;
        border-bottom: 1px solid #f3f4f6;
      }

      :deep(.el-card__body) {
        padding: 16px 20px;
      }

      .card-header {
        display: flex;
        align-items: center;
        justify-content: space-between;

        .card-title {
          font-size: 16px;
          font-weight: 600;
          color: #1f2937;
        }
      }

      .chart-container {
        width: 100%;
        height: 320px;
      }
    }
  }

  .recent-row {
    .chart-card {
      border-radius: 12px;

      :deep(.el-card__header) {
        padding: 16px 20px;
        border-bottom: 1px solid #f3f4f6;
      }

      :deep(.el-card__body) {
        padding: 16px 20px;
      }

      .card-header {
        display: flex;
        align-items: center;
        justify-content: space-between;

        .card-title {
          font-size: 16px;
          font-weight: 600;
          color: #1f2937;
        }
      }
    }
  }
}
</style>
