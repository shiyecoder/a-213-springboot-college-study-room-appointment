<template>
  <div class="staff-dashboard">
    <div class="welcome-bar">
      <div class="welcome-text">
        <h2>{{ greetingText }}，{{ userStore.userInfo?.realName || userStore.username }}</h2>
        <p>{{ todayStr }}，以下是您今日的工作概览</p>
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

    <div class="content-row">
      <div class="panel pending-panel">
        <div class="panel-header">
          <span class="panel-title"><el-icon><Clock /></el-icon> 待审核预约</span>
          <el-button link type="primary" @click="$router.push('/reservation/list')">查看全部 →</el-button>
        </div>
        <div class="panel-body">
          <el-table :data="pendingList" size="small" stripe v-if="pendingList.length > 0">
            <el-table-column prop="userName" label="用户" min-width="80" />
            <el-table-column prop="roomName" label="自习室" min-width="100" />
            <el-table-column prop="reserveDate" label="预约日期" min-width="100" />
            <el-table-column prop="startTime" label="时段" min-width="100">
              <template #default="{ row }">{{ row.startTime }}-{{ row.endTime }}</template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center">
              <template #default="{ row }">
                <el-button link type="success" size="small" @click="handleAudit(row, 1)">通过</el-button>
                <el-button link type="danger" size="small" @click="handleAudit(row, 2)">拒绝</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-else description="暂无待审核预约" :image-size="60" />
        </div>
      </div>

      <div class="panel">
        <div class="panel-header">
          <span class="panel-title"><el-icon><Bell /></el-icon> 最新公告</span>
          <el-button link type="primary" @click="$router.push('/announcement/list')">查看全部 →</el-button>
        </div>
        <div class="panel-body">
          <div v-if="announcementList.length > 0" class="announcement-list">
            <div class="announcement-item" v-for="item in announcementList" :key="item.id">
              <div class="ann-title">{{ item.title }}</div>
              <div class="ann-time">{{ item.createTime }}</div>
            </div>
          </div>
          <el-empty v-else description="暂无公告" :image-size="60" />
        </div>
      </div>
    </div>

    <div class="chart-row">
      <div class="chart-box half">
        <div class="chart-title">近7日预约趋势</div>
        <div ref="trendChartRef" class="chart-canvas"></div>
      </div>
      <div class="chart-box half">
        <div class="chart-title">签到统计</div>
        <div ref="checkinChartRef" class="chart-canvas"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../store'
import { getOverview, getReservationTrend, getCheckInStats } from '../../api/statistics'
import { getReservationList, auditReservation } from '../../api/reservation'
import { getAnnouncementList } from '../../api/announcement'

const userStore = useUserStore()

const todayStr = computed(() => {
  const d = new Date()
  const week = ['日', '一', '二', '三', '四', '五', '六']
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日 星期${week[d.getDay()]}`
})

const greetingText = computed(() => {
  const h = new Date().getHours()
  if (h < 12) return '上午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const overview = ref({})
const pendingList = ref([])
const announcementList = ref([])

const statCards = computed(() => [
  { label: '自习室总数', value: overview.value.totalRooms || 0, icon: 'House', color: '#1890ff' },
  { label: '今日预约', value: overview.value.todayReservations || 0, icon: 'Calendar', color: '#52c41a' },
  { label: '预约总数', value: overview.value.totalReservations || 0, icon: 'Ticket', color: '#722ed1' },
  { label: '待审核', value: pendingList.value.length, icon: 'Clock', color: '#fa8c16' }
])

const trendChartRef = ref(null)
const checkinChartRef = ref(null)
let charts = []

function handleResize() { charts.forEach(c => c?.resize()) }

async function loadData() {
  try { const res = await getOverview(); overview.value = res.data || {} } catch (e) {}
  try {
    const res = await getReservationList({ pageNum: 1, pageSize: 10, status: 0 })
    pendingList.value = (res.data?.list || res.data?.records || []).slice(0, 5)
  } catch (e) { pendingList.value = [] }
  try {
    const res = await getAnnouncementList({ pageNum: 1, pageSize: 5, status: 1 })
    announcementList.value = (res.data?.list || res.data?.records || []).slice(0, 5)
  } catch (e) { announcementList.value = [] }
}

async function handleAudit(row, status) {
  try {
    await auditReservation(row.id, { status })
    ElMessage.success(status === 1 ? '已通过' : '已拒绝')
    await loadData()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

async function loadTrendChart() {
  try {
    const res = await getReservationTrend()
    const data = res.data || {}
    const chart = echarts.init(trendChartRef.value)
    charts.push(chart)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
      xAxis: { type: 'category', data: data.dates || [], boundaryGap: false },
      yAxis: { type: 'value', minInterval: 1 },
      series: [{ name: '预约数', type: 'line', smooth: true,
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(24,144,255,0.3)' }, { offset: 1, color: 'rgba(24,144,255,0.02)' }]) },
        itemStyle: { color: '#1890ff' }, lineStyle: { width: 2 }, data: data.counts || [] }]
    })
  } catch (e) {}
}

async function loadCheckinChart() {
  try {
    const res = await getCheckInStats()
    const wrapper = res.data || {}
    const chart = echarts.init(checkinChartRef.value)
    charts.push(chart)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, type: 'scroll', textStyle: { fontSize: 11 } },
      color: ['#52c41a', '#1890ff', '#f5222d', '#13c2c2'],
      series: [{ type: 'pie', radius: ['35%', '60%'], center: ['50%', '45%'], label: { show: true, fontSize: 11 },
        data: (wrapper.data || []).map(i => ({ name: i.name, value: i.value })) }]
    })
  } catch (e) {}
}

onMounted(async () => {
  await loadData()
  await nextTick()
  loadTrendChart(); loadCheckinChart()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  charts.forEach(c => c?.dispose())
})
</script>

<style scoped>
.staff-dashboard { padding: 0; }

.welcome-bar {
  background: linear-gradient(135deg, #52c41a 0%, #389e0d 100%);
  border-radius: 8px; padding: 24px 32px; margin-bottom: 20px; color: #fff;
}
.welcome-text h2 { margin: 0 0 4px; font-size: 20px; font-weight: 600; }
.welcome-text p { margin: 0; font-size: 13px; opacity: .8; }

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

.content-row { display: flex; gap: 16px; margin-bottom: 20px; }
.panel {
  flex: 1; background: #fff; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,.06);
  display: flex; flex-direction: column;
}
.panel-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 14px 20px; border-bottom: 1px solid #f0f0f0;
}
.panel-title { font-size: 15px; font-weight: 600; color: #333; display: flex; align-items: center; gap: 6px; }
.panel-body { padding: 12px 16px; flex: 1; min-height: 180px; }

.announcement-list { display: flex; flex-direction: column; gap: 4px; }
.announcement-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: 10px 4px; border-bottom: 1px dashed #f0f0f0; cursor: default;
}
.announcement-item:last-child { border-bottom: none; }
.ann-title { font-size: 13px; color: #333; flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-right: 12px; }
.ann-time { font-size: 12px; color: #999; white-space: nowrap; }

.chart-row { display: flex; gap: 16px; margin-bottom: 16px; }
.chart-box { background: #fff; border-radius: 8px; padding: 16px; box-shadow: 0 1px 4px rgba(0,0,0,.06); }
.chart-box.half { flex: 1; }
.chart-title { font-size: 15px; font-weight: 600; color: #333; margin-bottom: 12px; padding-left: 8px; border-left: 3px solid #52c41a; }
.chart-canvas { width: 100%; height: 240px; }
</style>
