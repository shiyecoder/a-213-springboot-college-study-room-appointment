<template>
  <div class="admin-dashboard">
    <div class="welcome-bar">
      <div class="welcome-text">
        <h2>欢迎回来，{{ userStore.userInfo?.realName || userStore.username }}</h2>
        <p>{{ todayStr }}，祝您工作顺利</p>
      </div>
      <div class="quick-actions">
        <el-button type="primary" @click="$router.push('/reservation/list')">
          <el-icon><Calendar /></el-icon> 预约审核
        </el-button>
        <el-button @click="$router.push('/announcement/list')">
          <el-icon><Bell /></el-icon> 发布公告
        </el-button>
      </div>
    </div>

    <div class="stat-cards">
      <div class="stat-card" v-for="card in statCards" :key="card.label" :style="{ borderTop: '3px solid ' + card.color }">
        <div class="stat-info">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
        </div>
        <el-icon class="stat-icon" :style="{ color: card.color }"><component :is="card.icon" /></el-icon>
      </div>
    </div>

    <div class="chart-row">
      <div class="chart-box half">
        <div class="chart-title">近7日预约趋势</div>
        <div ref="trendChartRef" class="chart-canvas"></div>
      </div>
      <div class="chart-box half">
        <div class="chart-title">自习室使用排名</div>
        <div ref="roomUsageChartRef" class="chart-canvas"></div>
      </div>
    </div>

    <div class="chart-row">
      <div class="chart-box third">
        <div class="chart-title">预约状态分布</div>
        <div ref="statusChartRef" class="chart-canvas-sm"></div>
      </div>
      <div class="chart-box third">
        <div class="chart-title">时段预约热度</div>
        <div ref="heatChartRef" class="chart-canvas-sm"></div>
      </div>
      <div class="chart-box third">
        <div class="chart-title">签到统计</div>
        <div ref="checkinChartRef" class="chart-canvas-sm"></div>
      </div>
    </div>

    <div class="chart-row">
      <div class="chart-box full">
        <div class="chart-title">新增用户趋势</div>
        <div ref="activityChartRef" class="chart-canvas"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { useUserStore } from '../../store'
import {
  getOverview, getReservationTrend, getRoomUsage,
  getReservationStatus, getTimeSlotHeat, getCheckInStats, getUserActivity
} from '../../api/statistics'

const userStore = useUserStore()

const todayStr = computed(() => {
  const d = new Date()
  const week = ['日', '一', '二', '三', '四', '五', '六']
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 星期${week[d.getDay()]}`
})

const overview = ref({})
const statCards = computed(() => [
  { label: '用户总数', value: overview.value.totalUsers || 0, icon: 'User', color: '#1890ff' },
  { label: '自习室总数', value: overview.value.totalRooms || 0, icon: 'House', color: '#52c41a' },
  { label: '预约总数', value: overview.value.totalReservations || 0, icon: 'Ticket', color: '#722ed1' },
  { label: '今日预约', value: overview.value.todayReservations || 0, icon: 'Calendar', color: '#13c2c2' }
])

const trendChartRef = ref(null)
const roomUsageChartRef = ref(null)
const statusChartRef = ref(null)
const heatChartRef = ref(null)
const checkinChartRef = ref(null)
const activityChartRef = ref(null)

let charts = []

function handleResize() { charts.forEach(c => c?.resize()) }

async function loadOverview() {
  try { const res = await getOverview(); overview.value = res.data || {} } catch (e) { overview.value = {} }
}

function initChart(domRef, optionFn) {
  const chart = echarts.init(domRef)
  charts.push(chart)
  return chart
}

async function loadTrendChart() {
  try {
    const res = await getReservationTrend()
    const data = res.data || {}
    const chart = initChart(trendChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
      xAxis: { type: 'category', data: data.dates || [], boundaryGap: false },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{ name: '预约数', type: 'line', smooth: true,
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(24,144,255,0.3)' }, { offset: 1, color: 'rgba(24,144,255,0.02)' }]) },
        itemStyle: { color: '#1890ff' }, lineStyle: { width: 2, color: '#1890ff' }, data: data.counts || [] }]
    })
  } catch (e) {}
}

async function loadRoomUsageChart() {
  try {
    const res = await getRoomUsage()
    const data = res.data || {}
    const chart = initChart(roomUsageChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
      xAxis: { type: 'category', data: data.names || [], axisLabel: { rotate: 30, fontSize: 11 } },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{ name: '使用次数', type: 'bar', barMaxWidth: 40,
        itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#1890ff' }, { offset: 1, color: '#69c0ff' }]), borderRadius: [4, 4, 0, 0] },
        data: data.counts || [] }]
    })
  } catch (e) {}
}

async function loadStatusChart() {
  try {
    const res = await getReservationStatus()
    const wrapper = res.data || {}
    const chart = initChart(statusChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, type: 'scroll', textStyle: { fontSize: 11 } },
      color: ['#1890ff', '#52c41a', '#f5222d', '#13c2c2', '#8c8c8c'],
      series: [{ type: 'pie', radius: ['35%', '60%'], center: ['50%', '45%'], label: { show: true, fontSize: 11 },
        data: (wrapper.data || []).map(i => ({ name: i.name, value: i.value })) }]
    })
  } catch (e) {}
}

async function loadHeatChart() {
  try {
    const res = await getTimeSlotHeat()
    const data = res.data || {}
    const chart = initChart(heatChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
      xAxis: { type: 'category', data: data.timeSlots || [], axisLabel: { fontSize: 10, rotate: 30 } },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{ name: '预约次数', type: 'bar', barMaxWidth: 30,
        itemStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#52c41a' }, { offset: 1, color: '#95de64' }]), borderRadius: [4, 4, 0, 0] },
        data: data.counts || [] }]
    })
  } catch (e) {}
}

async function loadCheckinChart() {
  try {
    const res = await getCheckInStats()
    const wrapper = res.data || {}
    const chart = initChart(checkinChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, type: 'scroll', textStyle: { fontSize: 11 } },
      color: ['#52c41a', '#1890ff', '#f5222d', '#13c2c2'],
      series: [{ type: 'pie', radius: ['35%', '60%'], center: ['50%', '45%'], label: { show: true, fontSize: 11 },
        data: (wrapper.data || []).map(i => ({ name: i.name, value: i.value })) }]
    })
  } catch (e) {}
}

async function loadActivityChart() {
  try {
    const res = await getUserActivity()
    const data = res.data || {}
    const chart = initChart(activityChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
      xAxis: { type: 'category', data: data.dates || [], boundaryGap: false },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{ name: '新增用户数', type: 'line', smooth: true,
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(19,194,194,0.3)' }, { offset: 1, color: 'rgba(19,194,194,0.02)' }]) },
        itemStyle: { color: '#13c2c2' }, lineStyle: { width: 2, color: '#13c2c2' }, data: data.counts || [] }]
    })
  } catch (e) {}
}

onMounted(async () => {
  await loadOverview()
  await nextTick()
  loadTrendChart(); loadRoomUsageChart(); loadStatusChart()
  loadHeatChart(); loadCheckinChart(); loadActivityChart()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c?.dispose())
})
</script>

<style scoped>
.admin-dashboard { padding: 0; }

.welcome-bar {
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  border-radius: 8px; padding: 24px 32px; margin-bottom: 20px;
  display: flex; align-items: center; justify-content: space-between; color: #fff;
}
.welcome-text h2 { margin: 0 0 4px; font-size: 20px; font-weight: 600; }
.welcome-text p { margin: 0; font-size: 13px; opacity: .8; }
.quick-actions { display: flex; gap: 12px; }
.quick-actions .el-button { border-color: rgba(255,255,255,.5); color: #fff; }
.quick-actions .el-button:first-child { background: rgba(255,255,255,.2); }
.quick-actions .el-button:last-child { background: transparent; }

.stat-cards { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
.stat-card {
  background: #fff; padding: 20px 24px; border-radius: 8px;
  display: flex; align-items: center; justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0,0,0,.06); transition: transform .2s;
}
.stat-card:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,.1); }
.stat-label { font-size: 14px; color: #8c8c8c; margin-bottom: 8px; }
.stat-value { font-size: 28px; font-weight: 700; }
.stat-icon { font-size: 40px; opacity: .85; }

.chart-row { display: flex; gap: 16px; margin-bottom: 16px; }
.chart-box { background: #fff; border-radius: 8px; padding: 16px; box-shadow: 0 1px 4px rgba(0,0,0,.06); }
.chart-box.half { flex: 1; }
.chart-box.third { flex: 1; }
.chart-box.full { flex: 1; }
.chart-title { font-size: 15px; font-weight: 600; color: #333; margin-bottom: 12px; padding-left: 8px; border-left: 3px solid #1890ff; }
.chart-canvas { width: 100%; height: 240px; }
.chart-canvas-sm { width: 100%; height: 220px; }
</style>
