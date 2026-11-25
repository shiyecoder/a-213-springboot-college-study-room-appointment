<template>
  <div class="page-container">
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="所属自习室">
        <el-select v-model="searchForm.roomId" placeholder="请选择自习室" clearable style="width: 180px">
          <el-option v-for="room in roomList" :key="room.id" :label="room.roomName" :value="room.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
          <el-option label="可用" :value="1" />
          <el-option label="不可用" :value="0" />
          <el-option label="维护中" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="table-toolbar" v-if="isAdmin">
      <el-button type="primary" @click="openAddDialog">
        <el-icon><Plus /></el-icon> 新增座位
      </el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" align="center" />
      <el-table-column prop="roomName" label="所属自习室" align="center">
        <template #default="{ row }">
          {{ row.roomName || getRoomName(row.roomId) }}
        </template>
      </el-table-column>
      <el-table-column prop="seatNumber" label="座位号" align="center" />
      <el-table-column prop="hasPower" label="有无电源" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.hasPower === 1" type="success">有</el-tag>
          <el-tag v-else type="info">无</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="success">可用</el-tag>
          <el-tag v-else-if="row.status === 0" type="info">不可用</el-tag>
          <el-tag v-else type="warning">维护中</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" align="center">
        <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column v-if="isAdmin" label="操作" align="center" width="200">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openEditDialog(row)">编辑</el-button>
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

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px" destroy-on-close>
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="100px">
        <el-form-item label="所属自习室" prop="roomId">
          <el-select v-model="dialogForm.roomId" placeholder="请选择自习室" style="width: 100%">
            <el-option v-for="room in roomList" :key="room.id" :label="room.roomName" :value="room.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="座位号" prop="seatNumber">
          <el-input v-model="dialogForm.seatNumber" placeholder="请输入座位号" />
        </el-form-item>
        <el-form-item label="有无电源" prop="hasPower">
          <el-radio-group v-model="dialogForm.hasPower">
            <el-radio :value="1">有</el-radio>
            <el-radio :value="0">无</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="dialogForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="可用" :value="1" />
            <el-option label="不可用" :value="0" />
            <el-option label="维护中" :value="2" />
          </el-select>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { getSeatList, addSeat, updateSeat, deleteSeat } from '../../api/seat'
import { getAllStudyRooms } from '../../api/studyroom'
import { formatDateTime } from '../../utils/date'
import { useUserStore } from '../../store'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const isAdmin = computed(() => {
  const roleId = userStore.roleId
  return roleId === 1 || roleId === 3 || roleId === '1' || roleId === '3'
})

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const roomList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const dialogFormRef = ref(null)
const dialogTitle = ref('')

const searchForm = reactive({
  roomId: null,
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const dialogForm = reactive({
  id: null,
  roomId: null,
  seatNumber: '',
  hasPower: 0,
  status: 1
})

const dialogRules = {
  roomId: [{ required: true, message: '请选择自习室', trigger: 'change' }],
  seatNumber: [{ required: true, message: '请输入座位号', trigger: 'blur' }],
  hasPower: [{ required: true, message: '请选择有无电源', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

function getRoomName(roomId) {
  const room = roomList.value.find(r => r.id === roomId)
  return room ? room.roomName : ''
}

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
      ...searchForm
    }
    Object.keys(params).forEach(k => {
      if (params[k] === '' || params[k] === null || params[k] === undefined) delete params[k]
    })
    const res = await getSeatList(params)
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
  pagination.pageNum = 1
  loadData()
}

function resetDialogForm() {
  dialogForm.id = null
  dialogForm.roomId = null
  dialogForm.seatNumber = ''
  dialogForm.hasPower = 0
  dialogForm.status = 1
}

function openAddDialog() {
  isEdit.value = false
  dialogTitle.value = '新增座位'
  resetDialogForm()
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  dialogTitle.value = '编辑座位'
  Object.assign(dialogForm, {
    id: row.id,
    roomId: row.roomId,
    seatNumber: row.seatNumber,
    hasPower: row.hasPower,
    status: row.status
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await dialogFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateSeat({ ...dialogForm })
      ElMessage.success('更新成功')
    } else {
      await addSeat({ ...dialogForm })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    // handled by interceptor
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该座位吗？此操作不可恢复。', '提示', { type: 'warning' })
    await deleteSeat(row.id)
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
