<template>
  <div class="page-container">
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="标题">
        <el-input v-model="searchForm.title" placeholder="请输入标题" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="table-toolbar">
      <el-button type="primary" @click="openAddDialog">
        <el-icon><Plus /></el-icon> 新增轮播图
      </el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" align="center" width="70" />
      <el-table-column prop="title" label="标题" align="center" show-overflow-tooltip />
      <el-table-column label="图片" align="center" width="160">
        <template #default="{ row }">
          <el-image
            :src="row.imageUrl"
            :preview-src-list="[row.imageUrl]"
            fit="cover"
            style="width: 120px; height: 60px; border-radius: 4px"
            preview-teleported
          />
        </template>
      </el-table-column>
      <el-table-column prop="linkUrl" label="跳转链接" align="center" show-overflow-tooltip>
        <template #default="{ row }">{{ row.linkUrl || '无' }}</template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" align="center" width="80" />
      <el-table-column prop="status" label="状态" align="center" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="success">启用</el-tag>
          <el-tag v-else type="info">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" align="center">
        <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="220">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-button :type="row.status === 1 ? 'warning' : 'success'" link size="small" @click="handleToggle(row)">
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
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
        <el-form-item label="标题" prop="title">
          <el-input v-model="dialogForm.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="轮播图片" prop="imageUrl">
          <el-upload
            class="carousel-uploader"
            action="/api/file/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            accept="image/*"
            with-credentials
          >
            <el-image v-if="dialogForm.imageUrl" :src="dialogForm.imageUrl" fit="cover" class="carousel-preview" />
            <div v-else class="carousel-upload-placeholder">
              <el-icon :size="28"><Plus /></el-icon>
              <span>点击上传图片</span>
            </div>
          </el-upload>
        </el-form-item>
        <el-form-item label="跳转链接">
          <el-input v-model="dialogForm.linkUrl" placeholder="点击图片跳转的路径，如 /studyroom/list" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="dialogForm.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="dialogForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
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
import { getCarouselList, addCarousel, updateCarousel, deleteCarousel } from '../../api/carousel'
import { formatDateTime } from '../../utils/date'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const dialogFormRef = ref(null)
const dialogTitle = ref('')

const searchForm = reactive({
  title: '',
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const dialogForm = reactive({
  id: null,
  title: '',
  imageUrl: '',
  linkUrl: '',
  sortOrder: 0,
  status: 1
})

const dialogRules = {
  imageUrl: [{ required: true, message: '请上传图片', trigger: 'change' }],
  sortOrder: [{ required: true, message: '请输入排序值', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

async function loadData() {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      title: searchForm.title || undefined,
      status: searchForm.status !== null && searchForm.status !== '' ? searchForm.status : undefined
    }
    Object.keys(params).forEach(k => {
      if (params[k] === undefined) delete params[k]
    })
    const res = await getCarouselList(params)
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
  searchForm.title = ''
  searchForm.status = null
  pagination.pageNum = 1
  loadData()
}

function resetDialogForm() {
  dialogForm.id = null
  dialogForm.title = ''
  dialogForm.imageUrl = ''
  dialogForm.linkUrl = ''
  dialogForm.sortOrder = 0
  dialogForm.status = 1
}

function openAddDialog() {
  resetDialogForm()
  isEdit.value = false
  dialogTitle.value = '新增轮播图'
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  dialogTitle.value = '编辑轮播图'
  dialogForm.id = row.id
  dialogForm.title = row.title || ''
  dialogForm.imageUrl = row.imageUrl || ''
  dialogForm.linkUrl = row.linkUrl || ''
  dialogForm.sortOrder = row.sortOrder ?? 0
  dialogForm.status = row.status ?? 1
  dialogVisible.value = true
}

function handleUploadSuccess(response) {
  if (response.code === 200) {
    dialogForm.imageUrl = response.data
    ElMessage.success('图片上传成功')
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

async function handleSubmit() {
  const valid = await dialogFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateCarousel({ ...dialogForm })
      ElMessage.success('更新成功')
    } else {
      await addCarousel({ ...dialogForm })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    // handled by interceptor
  } finally {
    submitLoading.value = false
  }
}

async function handleToggle(row) {
  const newStatus = row.status === 1 ? 0 : 1
  const text = newStatus === 1 ? '启用' : '禁用'
  try {
    await ElMessageBox.confirm(`确定要${text}该轮播图吗？`, '提示', { type: 'warning' })
    await updateCarousel({ id: row.id, status: newStatus })
    ElMessage.success(`${text}成功`)
    loadData()
  } catch (e) {
    // cancelled
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该轮播图吗？', '提示', { type: 'warning' })
    await deleteCarousel(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // cancelled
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

.carousel-uploader {
  width: 100%;
}

.carousel-preview {
  width: 320px;
  height: 120px;
  border-radius: 6px;
  border: 1px solid #e4e7ed;
}

.carousel-upload-placeholder {
  width: 320px;
  height: 120px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8c939d;
  cursor: pointer;
  transition: border-color 0.3s;
}

.carousel-upload-placeholder:hover {
  border-color: #1890ff;
  color: #1890ff;
}

.carousel-upload-placeholder span {
  font-size: 12px;
  margin-top: 6px;
}
</style>
