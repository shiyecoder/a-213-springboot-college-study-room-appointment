<template>
  <div class="user-dashboard">
    <!-- 顶部区域：轮播 + 个人面板 -->
    <div class="top-row">
      <div class="carousel-panel" v-if="carouselList.length > 0">
        <el-carousel height="260px" :interval="5000" arrow="hover">
          <el-carousel-item v-for="item in carouselList" :key="item.id">
            <div class="carousel-slide" @click="handleCarouselClick(item)">
              <img :src="item.imageUrl" :alt="item.title" />
              <div class="carousel-caption" v-if="item.title">
                <span>{{ item.title }}</span>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>
      <div class="carousel-panel carousel-placeholder" v-else>
        <div class="placeholder-inner">
          <el-icon :size="40" color="#c0c4cc"><Picture /></el-icon>
          <p>暂无轮播图</p>
        </div>
      </div>

      <div class="profile-panel">
        <div class="greeting-box">
          <div class="greeting-avatar">
            <el-avatar :size="52" :src="userStore.avatar || undefined">
              <el-icon :size="26"><User /></el-icon>
            </el-avatar>
          </div>
          <div class="greeting-text">
            <h2>{{ greetingText }}，{{ userStore.userInfo?.realName || userStore.username }}</h2>
            <p>选择自习室，开始今天的学习吧</p>
          </div>
        </div>
        <div class="stat-row">
          <div class="stat-block" v-for="s in miniStats" :key="s.label">
            <div class="stat-num" :style="{ color: s.color }">{{ s.value }}</div>
            <div class="stat-label">{{ s.label }}</div>
          </div>
        </div>
        <div class="action-row">
          <el-button type="primary" round @click="$router.push('/reservation/mine')">
            <el-icon><Calendar /></el-icon> 立即预约
          </el-button>
          <el-button round @click="$router.push('/studyroom/list')">
            <el-icon><House /></el-icon> 查看自习室
          </el-button>
        </div>
      </div>
    </div>

    <!-- 快捷入口条 -->
    <div class="shortcut-bar">
      <div class="shortcut-item" v-for="sc in shortcuts" :key="sc.label" @click="$router.push(sc.path)">
        <div class="shortcut-icon" :style="{ background: sc.bg, color: sc.color }">
          <el-icon :size="20"><component :is="sc.icon" /></el-icon>
        </div>
        <span>{{ sc.label }}</span>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="main-grid">
      <!-- 左列 -->
      <div class="col-left">
        <!-- 我的近期预约 -->
        <div class="card">
          <div class="card-hd">
            <span class="card-tit"><el-icon><Ticket /></el-icon> 我的近期预约</span>
            <el-button link type="primary" @click="$router.push('/reservation/mine')">查看全部 →</el-button>
          </div>
          <div class="card-bd">
            <div v-if="myReservations.length > 0" class="res-list">
              <div class="res-row" v-for="r in myReservations" :key="r.id">
                <div class="res-icon-wrap">
                  <el-icon :size="18" color="#1890ff"><Calendar /></el-icon>
                </div>
                <div class="res-info">
                  <div class="res-name">{{ r.roomName || '自习室' }}</div>
                  <div class="res-time">{{ r.reserveDate }} {{ r.startTime }}–{{ r.endTime }}</div>
                </div>
                <el-tag :type="statusType(r.status)" size="small" round>{{ statusText(r.status) }}</el-tag>
              </div>
            </div>
            <el-empty v-else description="暂无预约记录" :image-size="50">
              <el-button type="primary" size="small" @click="$router.push('/reservation/mine')">去预约</el-button>
            </el-empty>
          </div>
        </div>

        <!-- 自习室一览 -->
        <div class="card">
          <div class="card-hd">
            <span class="card-tit"><el-icon><House /></el-icon> 自习室一览</span>
            <el-button link type="primary" @click="$router.push('/studyroom/list')">查看全部 →</el-button>
          </div>
          <div class="card-bd">
            <div v-if="roomList.length > 0" class="room-grid">
              <div class="room-card" v-for="room in roomList" :key="room.id" @click="$router.push('/studyroom/list')">
                <div class="room-top">
                  <span class="room-name">{{ room.roomName }}</span>
                  <el-tag :type="room.status === 1 ? 'success' : 'info'" size="small">
                    {{ room.status === 1 ? '开放' : '关闭' }}
                  </el-tag>
                </div>
                <div class="room-bottom">
                  <span><el-icon><MapLocation /></el-icon>{{ room.building }} {{ room.floor }}F</span>
                  <span><el-icon><User /></el-icon>{{ room.capacity }}座</span>
                  <span class="room-hours">{{ room.openTime }}–{{ room.closeTime }}</span>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无自习室信息" :image-size="50" />
          </div>
        </div>
      </div>

      <!-- 右列 -->
      <div class="col-right">
        <!-- 最新公告 -->
        <div class="card">
          <div class="card-hd">
            <span class="card-tit"><el-icon><Bell /></el-icon> 最新公告</span>
            <el-button link type="primary" @click="$router.push('/announcement/list')">全部公告 →</el-button>
          </div>
          <div class="card-bd">
            <div v-if="announcements.length > 0" class="ann-list">
              <div class="ann-row" v-for="a in announcements" :key="a.id" @click="showAnnouncement(a)">
                <div class="ann-badge">
                  <el-icon :size="14" color="#1890ff"><Bell /></el-icon>
                </div>
                <div class="ann-body">
                  <div class="ann-tit">{{ a.title }}</div>
                  <div class="ann-date">{{ a.createTime }}</div>
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无公告" :image-size="50" />
          </div>
        </div>

        <!-- 常用功能 -->
        <div class="card">
          <div class="card-hd">
            <span class="card-tit"><el-icon><Grid /></el-icon> 常用功能</span>
          </div>
          <div class="card-bd">
            <div class="func-list">
              <div class="func-row" v-for="fn in funcList" :key="fn.label" @click="$router.push(fn.path)">
                <div class="func-icon" :style="{ background: fn.bg, color: fn.color }">
                  <el-icon :size="18"><component :is="fn.icon" /></el-icon>
                </div>
                <div class="func-text">
                  <div class="func-name">{{ fn.label }}</div>
                  <div class="func-desc">{{ fn.desc }}</div>
                </div>
                <el-icon class="func-arrow"><ArrowRight /></el-icon>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 公告详情弹窗 -->
    <el-dialog v-model="annDialogVisible" :title="annDetail.title" width="560px" destroy-on-close>
      <div class="dlg-time">{{ annDetail.createTime }}</div>
      <div class="dlg-content" v-html="annDetail.content?.replace(/\n/g, '<br/>')"></div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../../store'
import { useRouter } from 'vue-router'
import { getMyReservations } from '../../api/reservation'
import { getAnnouncementList } from '../../api/announcement'
import { getAllStudyRooms } from '../../api/studyroom'
import { getEnabledCarousels } from '../../api/carousel'

const userStore = useUserStore()
const router = useRouter()

const carouselList = ref([])
const myReservations = ref([])
const announcements = ref([])
const roomList = ref([])
const annDialogVisible = ref(false)
const annDetail = ref({})

const greetingText = computed(() => {
  const h = new Date().getHours()
  if (h < 12) return '上午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const miniStats = computed(() => {
  const total = myReservations.value.length
  const pending = myReservations.value.filter(r => r.status === 0).length
  const approved = myReservations.value.filter(r => r.status === 1).length
  const openRooms = roomList.value.filter(r => r.status === 1).length
  return [
    { label: '我的预约', value: total, color: '#1890ff' },
    { label: '待审核', value: pending, color: '#fa8c16' },
    { label: '已通过', value: approved, color: '#52c41a' },
    { label: '可用自习室', value: openRooms, color: '#13c2c2' }
  ]
})

const shortcuts = [
  { label: '预约座位', path: '/reservation/mine', icon: 'Calendar', bg: '#e6f4ff', color: '#1890ff' },
  { label: '签到签退', path: '/checkin/list', icon: 'CircleCheck', bg: '#f6ffed', color: '#52c41a' },
  { label: '留言反馈', path: '/message/list', icon: 'ChatDotRound', bg: '#fff7e6', color: '#fa8c16' },
  { label: '投诉建议', path: '/complaint/list', icon: 'Warning', bg: '#fff1f0', color: '#f5222d' },
  { label: '查看公告', path: '/announcement/list', icon: 'Bell', bg: '#f0f5ff', color: '#2f54eb' },
  { label: '个人中心', path: '/profile', icon: 'User', bg: '#f9f0ff', color: '#722ed1' }
]

const funcList = [
  { label: '预约座位', desc: '选择自习室与时段进行预约', path: '/reservation/mine', icon: 'Calendar', bg: '#e6f4ff', color: '#1890ff' },
  { label: '签到签退', desc: '到达自习室后完成签到', path: '/checkin/list', icon: 'CircleCheck', bg: '#f6ffed', color: '#52c41a' },
  { label: '留言反馈', desc: '向管理人员留言反馈意见', path: '/message/list', icon: 'ChatDotRound', bg: '#fff7e6', color: '#fa8c16' },
  { label: '投诉建议', desc: '提交投诉或改进建议', path: '/complaint/list', icon: 'Warning', bg: '#fff1f0', color: '#f5222d' },
  { label: '个人中心', desc: '修改个人信息与密码', path: '/profile', icon: 'User', bg: '#f9f0ff', color: '#722ed1' }
]

function statusText(s) {
  return ['待审核', '已通过', '已拒绝', '已取消', '已完成'][s] || '未知'
}
function statusType(s) {
  return ['warning', 'success', 'danger', 'info', ''][s] || 'info'
}

function showAnnouncement(a) {
  annDetail.value = a
  annDialogVisible.value = true
}

function handleCarouselClick(item) {
  if (item.linkUrl) {
    if (item.linkUrl.startsWith('http')) {
      window.open(item.linkUrl, '_blank')
    } else {
      router.push(item.linkUrl)
    }
  }
}

async function loadData() {
  try {
    const r = await getEnabledCarousels()
    carouselList.value = r.data || []
  } catch { carouselList.value = [] }
  try {
    const r = await getMyReservations({ pageNum: 1, pageSize: 5 })
    myReservations.value = r.data?.list || r.data?.records || []
  } catch { myReservations.value = [] }
  try {
    const r = await getAnnouncementList({ pageNum: 1, pageSize: 5, status: 1 })
    announcements.value = (r.data?.list || r.data?.records || []).slice(0, 5)
  } catch { announcements.value = [] }
  try {
    const r = await getAllStudyRooms()
    roomList.value = (r.data || []).slice(0, 6)
  } catch { roomList.value = [] }
}

onMounted(loadData)
</script>

<style scoped>
.user-dashboard {
  padding: 0;
  max-width: 1200px;
  margin: 0 auto;
}

/* ========== 顶部区域 ========== */
.top-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.carousel-panel {
  flex: 1;
  min-width: 0;
  border-radius: 14px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 1px 8px rgba(0,0,0,.06);
}
.carousel-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
}
.placeholder-inner {
  text-align: center;
  color: #c0c4cc;
}
.placeholder-inner p {
  margin: 8px 0 0;
  font-size: 13px;
}

.carousel-slide {
  width: 100%;
  height: 260px;
  position: relative;
  cursor: pointer;
}
.carousel-slide img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.carousel-caption {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 14px 20px;
  background: linear-gradient(transparent, rgba(0,0,0,.5));
}
.carousel-caption span {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  text-shadow: 0 1px 3px rgba(0,0,0,.3);
}

:deep(.el-carousel__button) {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255,255,255,.45);
}
:deep(.el-carousel__indicator.is-active .el-carousel__button) {
  background: #fff;
  width: 20px;
  border-radius: 4px;
}

.profile-panel {
  width: 360px;
  flex-shrink: 0;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 1px 8px rgba(0,0,0,.06);
  padding: 24px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.greeting-box {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 20px;
}
.greeting-avatar :deep(.el-avatar) {
  background: linear-gradient(135deg, #1890ff, #096dd9);
}
.greeting-text h2 {
  margin: 0 0 4px;
  font-size: 18px;
  font-weight: 700;
  color: #1a1a1a;
}
.greeting-text p {
  margin: 0;
  font-size: 13px;
  color: #999;
}

.stat-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  margin-bottom: 20px;
}
.stat-block {
  text-align: center;
  padding: 10px 0;
  background: #f7f9fc;
  border-radius: 8px;
}
.stat-num {
  font-size: 22px;
  font-weight: 700;
  line-height: 1.2;
}
.stat-label {
  font-size: 11px;
  color: #999;
  margin-top: 2px;
}

.action-row {
  display: flex;
  gap: 10px;
}
.action-row .el-button {
  flex: 1;
  font-size: 13px;
}

/* ========== 快捷入口条 ========== */
.shortcut-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 1px 8px rgba(0,0,0,.06);
  padding: 16px 24px;
}
.shortcut-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 0;
  border-radius: 10px;
  transition: all .2s;
}
.shortcut-item:hover {
  background: #f5f7fa;
  transform: translateY(-2px);
}
.shortcut-icon {
  width: 42px;
  height: 42px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.shortcut-item span {
  font-size: 12px;
  color: #666;
}

/* ========== 主内容区 ========== */
.main-grid {
  display: flex;
  gap: 20px;
}
.col-left {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}
.col-right {
  width: 360px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* ========== 卡片通用 ========== */
.card {
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 1px 8px rgba(0,0,0,.06);
  display: flex;
  flex-direction: column;
}
.card-hd {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid #f5f5f5;
}
.card-tit {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
  display: flex;
  align-items: center;
  gap: 6px;
}
.card-bd {
  padding: 12px 20px 16px;
  flex: 1;
}

/* ========== 预约列表 ========== */
.res-list {
  display: flex;
  flex-direction: column;
}
.res-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 11px 0;
  border-bottom: 1px solid #f8f8f8;
}
.res-row:last-child {
  border-bottom: none;
}
.res-icon-wrap {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: #e6f4ff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.res-info {
  flex: 1;
  min-width: 0;
}
.res-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}
.res-time {
  font-size: 12px;
  color: #aaa;
  margin-top: 2px;
}

/* ========== 公告列表 ========== */
.ann-list {
  display: flex;
  flex-direction: column;
}
.ann-row {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 11px 0;
  border-bottom: 1px solid #f8f8f8;
  cursor: pointer;
  border-radius: 6px;
  transition: background .15s;
}
.ann-row:hover {
  background: #fafbfc;
  margin: 0 -8px;
  padding-left: 8px;
  padding-right: 8px;
}
.ann-row:last-child {
  border-bottom: none;
}
.ann-badge {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: #e6f4ff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 2px;
}
.ann-body {
  flex: 1;
  min-width: 0;
}
.ann-tit {
  font-size: 13px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.ann-date {
  font-size: 12px;
  color: #c0c4cc;
  margin-top: 3px;
}

/* ========== 自习室网格 ========== */
.room-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}
.room-card {
  border: 1px solid #f0f0f0;
  border-radius: 10px;
  padding: 14px;
  cursor: pointer;
  transition: all .2s;
}
.room-card:hover {
  border-color: #1890ff;
  box-shadow: 0 2px 10px rgba(24,144,255,.1);
  transform: translateY(-2px);
}
.room-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}
.room-name {
  font-size: 14px;
  font-weight: 600;
  color: #1a1a1a;
}
.room-bottom {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  font-size: 12px;
  color: #999;
}
.room-bottom span {
  display: flex;
  align-items: center;
  gap: 2px;
}
.room-hours {
  color: #1890ff;
}

/* ========== 常用功能列表 ========== */
.func-list {
  display: flex;
  flex-direction: column;
}
.func-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #f8f8f8;
  cursor: pointer;
  transition: background .15s;
  border-radius: 6px;
}
.func-row:hover {
  background: #fafbfc;
  margin: 0 -8px;
  padding-left: 8px;
  padding-right: 8px;
}
.func-row:last-child {
  border-bottom: none;
}
.func-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.func-text {
  flex: 1;
  min-width: 0;
}
.func-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}
.func-desc {
  font-size: 12px;
  color: #bbb;
  margin-top: 2px;
}
.func-arrow {
  color: #d9d9d9;
  font-size: 14px;
}

/* ========== 弹窗 ========== */
.dlg-time {
  font-size: 12px;
  color: #999;
  margin-bottom: 12px;
}
.dlg-content {
  font-size: 14px;
  color: #333;
  line-height: 1.8;
}
</style>
