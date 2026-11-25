<template>
  <div class="page-container">
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="标题">
        <el-input v-model="searchForm.title" placeholder="请输入标题" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="状态" v-if="isAdmin">
        <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
          <el-option label="草稿" :value="0" />
          <el-option label="已发布" :value="1" />
          <el-option label="已撤回" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="table-toolbar" v-if="isAdmin">
      <el-button type="primary" @click="openAddDialog">
        <el-icon><Plus /></el-icon> 发布公告
      </el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" align="center" />
      <el-table-column prop="title" label="标题" align="center" show-overflow-tooltip />
      <el-table-column prop="content" label="内容" align="center" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.content && row.content.length > 50 ? row.content.substring(0, 50) + '...' : row.content }}
        </template>
      </el-table-column>
      <el-table-column prop="publisherName" label="发布人" align="center">
        <template #default="{ row }">{{ row.publisherName || '' }}</template>
      </el-table-column>
      <el-table-column v-if="isAdmin" prop="status" label="状态" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0" type="info">草稿</el-tag>
          <el-tag v-else-if="row.status === 1" type="success">已发布</el-tag>
          <el-tag v-else type="warning">已撤回</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" align="center">
        <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="200">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openDetailDialog(row)">查看</el-button>
          <template v-if="isAdmin">
            <el-button type="warning" link size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
          </template>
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
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="dialogForm.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="dialogForm.content" type="textarea" :rows="6" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="dialogForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="草稿" :value="0" />
            <el-option label="发布" :value="1" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog title="公告详情" v-model="detailVisible" width="560px">
      <div class="detail-content">
        <h3 class="detail-title">{{ detailData.title }}</h3>
        <div class="detail-meta">
          <span>发布人：{{ detailData.publisherName }}</span>
          <span>时间：{{ formatDateTime(detailData.createTime) }}</span>
        </div>
        <el-divider />
        <div class="detail-body" style="white-space: pre-wrap; line-height: 1.8">{{ detailData.content }}</div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getAnnouncementList, addAnnouncement, updateAnnouncement, deleteAnnouncement } from '../../api/announcement'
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
const detailVisible = ref(false)
const isEdit = ref(false)
const dialogFormRef = ref(null)
const dialogTitle = ref('')
const detailData = ref({})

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
  content: '',
  status: 1
})

const dialogRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

async function loadData() {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      title: searchForm.title || undefined,
      status: isAdmin.value
        ? (searchForm.status !== null && searchForm.status !== '' ? searchForm.status : undefined)
        : 1
    }
    Object.keys(params).forEach(k => {
      if (params[k] === undefined) delete params[k]
    })
    const res = await getAnnouncementList(params)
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

function openAddDialog() {
  isEdit.value = false
  dialogTitle.value = '发布公告'
  dialogForm.id = null
  dialogForm.title = ''
  dialogForm.content = ''
  dialogForm.status = 1
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  dialogTitle.value = '编辑公告'
  dialogForm.id = row.id
  dialogForm.title = row.title
  dialogForm.content = row.content
  dialogForm.status = row.status
  dialogVisible.value = true
}

function openDetailDialog(row) {
  detailData.value = row
  detailVisible.value = true
}

async function handleSubmit() {
  const valid = await dialogFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateAnnouncement({ ...dialogForm })
      ElMessage.success('更新成功')
    } else {
      await addAnnouncement({ ...dialogForm })
      ElMessage.success('发布成功')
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
    await ElMessageBox.confirm('确定要删除该公告吗？', '提示', { type: 'warning' })
    await deleteAnnouncement(row.id)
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

.detail-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
}

.detail-meta {
  display: flex;
  gap: 24px;
  font-size: 13px;
  color: #8c8c8c;
}

.detail-body {
  font-size: 14px;
  color: #555;
}
</style>
