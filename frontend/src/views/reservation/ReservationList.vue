<template>
  <div class="page-container">
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="自习室">
        <el-select v-model="searchForm.roomId" placeholder="请选择自习室" clearable style="width: 180px">
          <el-option v-for="room in roomList" :key="room.id" :label="room.roomName" :value="room.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
          <el-option label="待审核" :value="0" />
          <el-option label="已通过" :value="1" />
          <el-option label="已拒绝" :value="2" />
          <el-option label="已取消" :value="3" />
          <el-option label="已完成" :value="4" />
        </el-select>
      </el-form-item>
      <el-form-item label="日期范围">
        <el-date-picker
          v-model="searchForm.dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 260px"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" align="center" />
      <el-table-column prop="username" label="用户名" align="center" />
      <el-table-column prop="roomName" label="自习室" align="center" />
      <el-table-column prop="seatNumber" label="座位号" align="center" />
      <el-table-column prop="reserveDate" label="预约日期" align="center">
        <template #default="{ row }">{{ formatDate(row.reserveDate) }}</template>
      </el-table-column>
      <el-table-column label="时间段" align="center">
        <template #default="{ row }">{{ row.startTime }} - {{ row.endTime }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0" type="warning">待审核</el-tag>
          <el-tag v-else-if="row.status === 1" type="success">已通过</el-tag>
          <el-tag v-else-if="row.status === 2" type="danger">已拒绝</el-tag>
          <el-tag v-else-if="row.status === 3" type="info">已取消</el-tag>
          <el-tag v-else-if="row.status === 4" type="">已完成</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" align="center" show-overflow-tooltip />
      <el-table-column prop="createTime" label="创建时间" align="center">
        <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column v-if="isAdmin" label="操作" align="center" width="200">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" type="success" link size="small" @click="handleAudit(row, 1)">通过</el-button>
          <el-button v-if="row.status === 0" type="danger" link size="small" @click="handleAudit(row, 2)">拒绝</el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="pagination.pageNum"
      v-model:page-size="pagination.pageSize"
      :page-sizes="[10, 20, 50]"
      :total="pagination.total"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="loadData"
      @current-change="loadData"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getReservationList, auditReservation, deleteReservation } from '../../api/reservation'
import { getAllStudyRooms } from '../../api/studyroom'
import { formatDateTime, formatDate } from '../../utils/date'
import { useUserStore } from '../../store'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const isAdmin = computed(() => {
  const roleId = userStore.roleId
  return roleId === 1 || roleId === 3 || roleId === '1' || roleId === '3'
})

const loading = ref(false)
const tableData = ref([])
const roomList = ref([])

const searchForm = reactive({
  roomId: null,
  status: null,
  dateRange: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

async function loadRooms() {
  try {
    const res = await getAllStudyRooms()
    roomList.value = res.data || []
  } catch (e) {
    roomList.value = []
  }
}

async function loadData() {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      roomId: searchForm.roomId || undefined,
      status: searchForm.status !== null && searchForm.status !== '' ? searchForm.status : undefined,
      startDate: searchForm.dateRange ? searchForm.dateRange[0] : undefined,
      endDate: searchForm.dateRange ? searchForm.dateRange[1] : undefined
    }
    Object.keys(params).forEach(k => {
      if (params[k] === undefined) delete params[k]
    })
    const res = await getReservationList(params)
    const data = res.data || {}
    tableData.value = data.list || data.records || []
    pagination.total = data.total || 0
  } catch (e) {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

function resetSearch() {
  searchForm.roomId = null
  searchForm.status = null
  searchForm.dateRange = null
  pagination.pageNum = 1
  loadData()
}

async function handleAudit(row, status) {
  const text = status === 1 ? '通过' : '拒绝'
  try {
    await ElMessageBox.confirm(`确定要${text}该预约吗？`, '提示', { type: 'warning' })
    await auditReservation(row.id, { status })
    ElMessage.success('操作成功')
    loadData()
  } catch (e) {
    // cancelled or error
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该预约记录吗？', '提示', { type: 'warning' })
    await deleteReservation(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // cancelled or error
  }
}

onMounted(() => {
  loadRooms()
  loadData()
})
</script>

<style scoped>
.search-form {
  margin-bottom: 16px;
  padding: 16px 16px 0;
  background: #fff;
  border-radius: 4px;
}
</style>
