<template>
  <div class="page-container">
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="标题">
        <el-input v-model="searchForm.title" placeholder="请输入标题" clearable style="width: 180px" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 180px">
          <el-option label="待回复" :value="0" />
          <el-option label="已回复" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadData">查询</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="table-toolbar" v-if="!isAdmin">
      <el-button type="primary" @click="openAddDialog">
        <el-icon><Plus /></el-icon> 发送留言
      </el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" align="center" />
      <el-table-column v-if="isAdmin" prop="username" label="用户名" align="center" />
      <el-table-column prop="title" label="标题" align="center" show-overflow-tooltip />
      <el-table-column prop="content" label="内容" align="center" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.content && row.content.length > 40 ? row.content.substring(0, 40) + '...' : row.content }}
        </template>
      </el-table-column>
      <el-table-column prop="reply" label="回复" align="center" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.reply || '暂无回复' }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0" type="warning">待回复</el-tag>
          <el-tag v-else type="success">已回复</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" align="center">
        <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="160">
        <template #default="{ row }">
          <el-button v-if="isAdmin && row.status === 0" type="primary" link size="small" @click="openReplyDialog(row)">回复</el-button>
          <el-button v-if="!isAdmin" type="primary" link size="small" @click="openDetailDialog(row)">查看</el-button>
          <el-button v-if="isAdmin" type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog title="发送留言" v-model="addDialogVisible" width="520px" destroy-on-close>
      <el-form ref="addFormRef" :model="addForm" :rules="addRules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="addForm.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="addForm.content" type="textarea" :rows="5" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleAdd">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog title="回复留言" v-model="replyDialogVisible" width="520px" destroy-on-close>
      <div class="reply-info">
        <p><strong>标题：</strong>{{ currentRow.title }}</p>
        <p><strong>内容：</strong>{{ currentRow.content }}</p>
        <el-divider />
      </div>
      <el-form ref="replyFormRef" :model="replyForm" :rules="replyRules" label-width="80px">
        <el-form-item label="回复" prop="reply">
          <el-input v-model="replyForm.reply" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleReply">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog title="留言详情" v-model="detailVisible" width="520px">
      <div class="detail-content">
        <p><strong>标题：</strong>{{ detailData.title }}</p>
        <p style="margin-top: 8px"><strong>内容：</strong></p>
        <p style="white-space: pre-wrap; color: #555; margin-top: 4px">{{ detailData.content }}</p>
        <el-divider />
        <p><strong>回复：</strong></p>
        <p style="white-space: pre-wrap; color: #555; margin-top: 4px">{{ detailData.reply || '暂无回复' }}</p>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getMessageList, addMessage, deleteMessage, replyMessage } from '../../api/message'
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
const addDialogVisible = ref(false)
const replyDialogVisible = ref(false)
const detailVisible = ref(false)
const addFormRef = ref(null)
const replyFormRef = ref(null)
const currentRow = ref({})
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

const addForm = reactive({
  title: '',
  content: ''
})

const replyForm = reactive({
  reply: ''
})

const addRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const replyRules = {
  reply: [{ required: true, message: '请输入回复内容', trigger: 'blur' }]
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
    const res = await getMessageList(params)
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
  addForm.title = ''
  addForm.content = ''
  addDialogVisible.value = true
}

function openReplyDialog(row) {
  currentRow.value = row
  replyForm.reply = ''
  replyDialogVisible.value = true
}

function openDetailDialog(row) {
  detailData.value = row
  detailVisible.value = true
}

async function handleAdd() {
  const valid = await addFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    await addMessage({ ...addForm })
    ElMessage.success('留言成功')
    addDialogVisible.value = false
    loadData()
  } catch (e) {
    // handled by interceptor
  } finally {
    submitLoading.value = false
  }
}

async function handleReply() {
  const valid = await replyFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    await replyMessage(currentRow.value.id, { reply: replyForm.reply })
    ElMessage.success('回复成功')
    replyDialogVisible.value = false
    loadData()
  } catch (e) {
    // handled by interceptor
  } finally {
    submitLoading.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该留言吗？', '提示', { type: 'warning' })
    await deleteMessage(row.id)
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

.reply-info p {
  margin-bottom: 8px;
  font-size: 14px;
  color: #555;
}
</style>
