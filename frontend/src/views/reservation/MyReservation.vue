<template>
  <div class="page-container">
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="自习室">
        <el-select v-model="searchForm.roomId" placeholder="请选择自习室" clearable style="width: 180px">
          <el-option v-for="room in allRoomList" :key="room.id" :label="room.roomName" :value="room.id" />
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

    <div class="table-toolbar">
      <el-button type="primary" @click="openAddDialog">
        <el-icon><Plus /></el-icon> 新增预约
      </el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" align="center" />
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
      <el-table-column label="操作" align="center" width="280">
        <template #default="{ row }">
          <el-button
            v-if="row.status === 1"
            type="success"
            link
            size="small"
            @click="handleCheckIn(row)"
          >签到</el-button>
          <el-button
            v-if="row.status === 1"
            type="primary"
            link
            size="small"
            @click="handleCheckOut(row)"
          >签退</el-button>
          <el-button
            v-if="row.status === 0"
            type="primary"
            link
            size="small"
            @click="openEditDialog(row)"
          >编辑</el-button>
          <el-button
            v-if="row.status === 0 || row.status === 1"
            type="warning"
            link
            size="small"
            @click="handleCancel(row)"
          >取消</el-button>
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

    <el-dialog :title="isEdit ? '编辑预约' : '新增预约'" v-model="dialogVisible" width="520px" destroy-on-close>
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="100px">
        <el-form-item label="自习室" prop="roomId">
          <el-select v-model="dialogForm.roomId" placeholder="请选择自习室" style="width: 100%" @change="handleRoomChange">
            <el-option v-for="room in roomList" :key="room.id" :label="room.roomName" :value="room.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="预约日期" prop="reserveDate">
          <el-date-picker
            v-model="dialogForm.reserveDate"
            type="date"
            placeholder="请选择日期"
            value-format="YYYY-MM-DD"
            :disabled-date="disabledDate"
            style="width: 100%"
            @change="handleDateChange"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-time-picker v-model="dialogForm.startTime" format="HH:mm" value-format="HH:mm" placeholder="选择开始时间" style="width: 100%" @change="handleTimeChange" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-time-picker v-model="dialogForm.endTime" format="HH:mm" value-format="HH:mm" placeholder="选择结束时间" style="width: 100%" @change="handleTimeChange" />
        </el-form-item>
        <el-form-item label="座位" prop="seatId">
          <el-select v-model="dialogForm.seatId" placeholder="请先选择自习室和时间" style="width: 100%" :loading="seatsLoading">
            <el-option v-for="seat in availableSeats" :key="seat.id" :label="'座位 ' + seat.seatNumber + (seat.hasPower === 1 ? '（有电源）' : '')" :value="seat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="dialogForm.remark" type="textarea" :rows="2" placeholder="请输入备注（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMyReservations, addReservation, updateReservation, cancelReservation, deleteReservation } from '../../api/reservation'
import { getAllStudyRooms } from '../../api/studyroom'
import { getAvailableSeats } from '../../api/seat'
import { checkIn, checkOut } from '../../api/checkin'
import { formatDateTime, formatDate } from '../../utils/date'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const seatsLoading = ref(false)
const tableData = ref([])
const roomList = ref([])
const allRoomList = ref([])
const availableSeats = ref([])
const dialogVisible = ref(false)
const dialogFormRef = ref(null)
const isEdit = ref(false)
const editingId = ref(null)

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

const dialogForm = reactive({
  roomId: null,
  seatId: null,
  reserveDate: '',
  startTime: '',
  endTime: '',
  remark: ''
})

const dialogRules = {
  roomId: [{ required: true, message: '请选择自习室', trigger: 'change' }],
  reserveDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  seatId: [{ required: true, message: '请选择座位', trigger: 'change' }]
}

function disabledDate(time) {
  return time.getTime() < Date.now() - 86400000
}

async function loadRooms() {
  try {
    const res = await getAllStudyRooms()
    const all = res.data || []
    allRoomList.value = all
    roomList.value = all.filter(r => r.status === 1)
  } catch (e) {
    allRoomList.value = []
    roomList.value = []
  }
}

function resetSearch() {
  searchForm.roomId = null
  searchForm.status = null
  searchForm.dateRange = null
  pagination.pageNum = 1
  loadData()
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
    const res = await getMyReservations(params)
    const data = res.data || {}
    tableData.value = data.list || data.records || []
    pagination.total = data.total || 0
  } catch (e) {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

function handleRoomChange() {
  dialogForm.seatId = null
  availableSeats.value = []
  fetchAvailableSeats()
}

function handleDateChange() {
  dialogForm.seatId = null
  availableSeats.value = []
  fetchAvailableSeats()
}

function handleTimeChange() {
  dialogForm.seatId = null
  availableSeats.value = []
  fetchAvailableSeats()
}

async function fetchAvailableSeats() {
  if (!dialogForm.roomId || !dialogForm.reserveDate || !dialogForm.startTime || !dialogForm.endTime) return
  seatsLoading.value = true
  try {
    const res = await getAvailableSeats({
      roomId: dialogForm.roomId,
      reserveDate: dialogForm.reserveDate,
      startTime: dialogForm.startTime,
      endTime: dialogForm.endTime
    })
    availableSeats.value = res.data || []
  } catch (e) {
    availableSeats.value = []
  } finally {
    seatsLoading.value = false
  }
}

function resetDialogForm() {
  dialogForm.roomId = null
  dialogForm.seatId = null
  dialogForm.reserveDate = ''
  dialogForm.startTime = ''
  dialogForm.endTime = ''
  dialogForm.remark = ''
  availableSeats.value = []
}

function openAddDialog() {
  isEdit.value = false
  editingId.value = null
  resetDialogForm()
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  editingId.value = row.id
  dialogForm.roomId = row.roomId
  dialogForm.seatId = row.seatId
  dialogForm.reserveDate = formatDate(row.reserveDate)
  dialogForm.startTime = row.startTime
  dialogForm.endTime = row.endTime
  dialogForm.remark = row.remark || ''
  availableSeats.value = []
  dialogVisible.value = true
  fetchAvailableSeats()
}

async function handleSubmit() {
  const valid = await dialogFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateReservation({ id: editingId.value, ...dialogForm })
      ElMessage.success('修改成功')
    } else {
      await addReservation({ ...dialogForm })
      ElMessage.success('预约成功，请等待审核')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    // handled by interceptor
  } finally {
    submitLoading.value = false
  }
}

async function handleCheckIn(row) {
  try {
    await ElMessageBox.confirm('确认签到？', '提示', { type: 'info' })
    await checkIn(row.id)
    ElMessage.success('签到成功')
    loadData()
  } catch (e) {
    // cancelled or error
  }
}

async function handleCheckOut(row) {
  try {
    await ElMessageBox.confirm('确认签退？', '提示', { type: 'info' })
    await checkOut(row.id)
    ElMessage.success('签退成功')
    loadData()
  } catch (e) {
    // cancelled or error
  }
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', { type: 'warning' })
    await cancelReservation(row.id)
    ElMessage.success('取消成功')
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
