<template>
  <div class="page-container">
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
          <el-option label="待签到" :value="0" />
          <el-option label="已签到" :value="1" />
          <el-option label="已签退" :value="2" />
          <el-option label="缺勤" :value="3" />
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
      <el-table-column prop="checkInTime" label="签到时间" align="center">
        <template #default="{ row }">{{ formatDateTime(row.checkInTime) }}</template>
      </el-table-column>
      <el-table-column prop="checkOutTime" label="签退时间" align="center">
        <template #default="{ row }">{{ formatDateTime(row.checkOutTime) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0" type="warning">待签到</el-tag>
          <el-tag v-else-if="row.status === 1" type="success">已签到</el-tag>
          <el-tag v-else-if="row.status === 2" type="">已签退</el-tag>
          <el-tag v-else-if="row.status === 3" type="danger">缺勤</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="240">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" type="success" link size="small" @click="handleCheckIn(row)">确认签到</el-button>
          <el-button v-if="row.status === 1" type="primary" link size="small" @click="handleCheckOut(row)">确认签退</el-button>
          <el-button v-if="isAdmin && row.status === 0" type="danger" link size="small" @click="handleAbsent(row)">标记缺勤</el-button>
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
import { getCheckInList, checkIn, checkOut, updateCheckInStatus } from '../../api/checkin'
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

const searchForm = reactive({
  status: null,
  dateRange: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

async function loadData() {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      status: searchForm.status !== null && searchForm.status !== '' ? searchForm.status : undefined,
      startDate: searchForm.dateRange ? searchForm.dateRange[0] : undefined,
      endDate: searchForm.dateRange ? searchForm.dateRange[1] : undefined
    }
    Object.keys(params).forEach(k => {
      if (params[k] === undefined) delete params[k]
    })
    const res = await getCheckInList(params)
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
  searchForm.status = null
  searchForm.dateRange = null
  pagination.pageNum = 1
  loadData()
}

async function handleCheckIn(row) {
  try {
    await ElMessageBox.confirm('确认该用户已签到？', '提示', { type: 'info' })
    await checkIn(row.reservationId)
    ElMessage.success('签到成功')
    loadData()
  } catch (e) {
    // cancelled or error
  }
}

async function handleCheckOut(row) {
  try {
    await ElMessageBox.confirm('确认该用户已签退？', '提示', { type: 'info' })
    await checkOut(row.reservationId)
    ElMessage.success('签退成功')
    loadData()
  } catch (e) {
    // cancelled or error
  }
}

async function handleAbsent(row) {
  try {
    await ElMessageBox.confirm('确定要标记该用户为缺勤吗？', '提示', { type: 'warning' })
    await updateCheckInStatus(row.id, 3)
    ElMessage.success('已标记缺勤')
    loadData()
  } catch (e) {
    // cancelled or error
  }
}

onMounted(() => {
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
