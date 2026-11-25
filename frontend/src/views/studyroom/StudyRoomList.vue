<template>
  <div class="page-container">
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="自习室名称">
        <el-input v-model="searchForm.roomName" placeholder="请输入自习室名称" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="所在楼栋">
        <el-input v-model="searchForm.building" placeholder="请输入楼栋" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
          <el-option label="开放" :value="1" />
          <el-option label="关闭" :value="0" />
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
        <el-icon><Plus /></el-icon> 新增自习室
      </el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" align="center" />
      <el-table-column prop="roomName" label="自习室名称" align="center" />
      <el-table-column prop="building" label="所在楼栋" align="center" />
      <el-table-column prop="floor" label="楼层" align="center" />
      <el-table-column prop="capacity" label="容量" align="center" />
      <el-table-column prop="openTime" label="开放时间" align="center" />
      <el-table-column prop="closeTime" label="关闭时间" align="center" />
      <el-table-column label="图片" align="center">
        <template #default="{ row }">
          <el-image
            v-if="row.image"
            :src="row.image"
            :preview-src-list="[row.image]"
            style="width: 60px; height: 40px"
            fit="cover"
            preview-teleported
          />
          <span v-else>暂无</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="success">开放</el-tag>
          <el-tag v-else-if="row.status === 0" type="info">关闭</el-tag>
          <el-tag v-else type="warning">维护中</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" align="center">
        <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column v-if="isAdmin" label="操作" align="center" width="200">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-button v-if="row.status === 1" type="warning" link size="small" @click="handleToggleStatus(row, 0)">关闭</el-button>
          <el-button v-if="row.status === 0 || row.status === 2" type="success" link size="small" @click="handleToggleStatus(row, 1)">开放</el-button>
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

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="560px" destroy-on-close>
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="100px">
        <el-form-item label="自习室名称" prop="roomName">
          <el-input v-model="dialogForm.roomName" placeholder="请输入自习室名称" />
        </el-form-item>
        <el-form-item label="所在楼栋" prop="building">
          <el-input v-model="dialogForm.building" placeholder="请输入所在楼栋" />
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input-number v-model="dialogForm.floor" :min="1" :max="99" />
        </el-form-item>
        <el-form-item label="容量" prop="capacity">
          <el-input-number v-model="dialogForm.capacity" :min="1" :max="9999" />
        </el-form-item>
        <el-form-item label="开放时间" prop="openTime">
          <el-time-picker v-model="dialogForm.openTime" format="HH:mm" value-format="HH:mm" placeholder="选择开放时间" />
        </el-form-item>
        <el-form-item label="关闭时间" prop="closeTime">
          <el-time-picker v-model="dialogForm.closeTime" format="HH:mm" value-format="HH:mm" placeholder="选择关闭时间" />
        </el-form-item>
        <el-form-item label="图片" prop="image">
          <el-upload
            class="image-uploader"
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            :with-credentials="true"
          >
            <el-image v-if="dialogForm.image" :src="dialogForm.image" style="width: 120px; height: 80px" fit="cover" />
            <el-icon v-else class="image-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="dialogForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="开放" :value="1" />
            <el-option label="关闭" :value="0" />
            <el-option label="维护中" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="dialogForm.description" type="textarea" :rows="3" placeholder="请输入描述" />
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
import { getStudyRoomList, addStudyRoom, updateStudyRoom, deleteStudyRoom, updateStudyRoomStatus } from '../../api/studyroom'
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
const dialogVisible = ref(false)
const isEdit = ref(false)
const dialogFormRef = ref(null)
const dialogTitle = ref('')


const searchForm = reactive({
  roomName: '',
  building: '',
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const dialogForm = reactive({
  id: null,
  roomName: '',
  building: '',
  floor: 1,
  capacity: 50,
  openTime: '08:00',
  closeTime: '22:00',
  image: '',
  status: 1,
  description: ''
})

const dialogRules = {
  roomName: [{ required: true, message: '请输入自习室名称', trigger: 'blur' }],
  building: [{ required: true, message: '请输入所在楼栋', trigger: 'blur' }],
  floor: [{ required: true, message: '请输入楼层', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容量', trigger: 'blur' }],
  openTime: [{ required: true, message: '请选择开放时间', trigger: 'change' }],
  closeTime: [{ required: true, message: '请选择关闭时间', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

function handleUploadSuccess(response) {
  if (response.code === 200) {
    dialogForm.image = response.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

function beforeUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB')
    return false
  }
  return true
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
    const res = await getStudyRoomList(params)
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
  searchForm.roomName = ''
  searchForm.building = ''
  searchForm.status = null
  pagination.pageNum = 1
  loadData()
}

function resetDialogForm() {
  dialogForm.id = null
  dialogForm.roomName = ''
  dialogForm.building = ''
  dialogForm.floor = 1
  dialogForm.capacity = 50
  dialogForm.openTime = '08:00'
  dialogForm.closeTime = '22:00'
  dialogForm.image = ''
  dialogForm.status = 1
  dialogForm.description = ''
}

function openAddDialog() {
  isEdit.value = false
  dialogTitle.value = '新增自习室'
  resetDialogForm()
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  dialogTitle.value = '编辑自习室'
  Object.assign(dialogForm, {
    id: row.id,
    roomName: row.roomName,
    building: row.building,
    floor: row.floor,
    capacity: row.capacity,
    openTime: row.openTime,
    closeTime: row.closeTime,
    image: row.image || '',
    status: row.status,
    description: row.description || ''
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await dialogFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateStudyRoom({ ...dialogForm })
      ElMessage.success('更新成功')
    } else {
      await addStudyRoom({ ...dialogForm })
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

async function handleToggleStatus(row, status) {
  try {
    await ElMessageBox.confirm(`确定要${status === 1 ? '开放' : '关闭'}该自习室吗？`, '提示', { type: 'warning' })
    await updateStudyRoomStatus(row.id)
    ElMessage.success('操作成功')
    loadData()
  } catch (e) {
    // cancelled or error
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该自习室吗？此操作不可恢复。', '提示', { type: 'warning' })
    await deleteStudyRoom(row.id)
    ElMessage.success('删除成功')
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

.image-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  display: inline-block;
  width: 120px;
  height: 80px;
  line-height: 80px;
  text-align: center;
}

.image-uploader:hover {
  border-color: #1890ff;
}

.image-uploader-icon {
  font-size: 24px;
  color: #8c939d;
}
</style>
