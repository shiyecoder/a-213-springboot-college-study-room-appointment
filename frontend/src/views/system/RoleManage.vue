<template>
  <div class="page-container">
    <div class="table-toolbar">
      <el-button type="primary" @click="openAddDialog">
        <el-icon><Plus /></el-icon> 新增角色
      </el-button>
    </div>

    <el-table :data="tableData" border stripe v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" align="center" />
      <el-table-column prop="roleName" label="角色名称" align="center" />
      <el-table-column prop="roleCode" label="角色编码" align="center" />
      <el-table-column prop="description" label="描述" align="center" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="success">启用</el-tag>
          <el-tag v-else type="danger">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" align="center">
        <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="260">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-button type="success" link size="small" @click="openAssignDialog(row)">分配菜单</el-button>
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
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="dialogForm.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="dialogForm.roleCode" placeholder="请输入角色编码，如 admin" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="dialogForm.description" type="textarea" :rows="3" placeholder="请输入描述" />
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

    <el-dialog title="分配菜单" v-model="assignDialogVisible" width="500px" destroy-on-close>
      <el-tree
        ref="menuTreeRef"
        :data="visibleMenus"
        :props="{ label: 'menuName', children: 'children' }"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedMenuIds"
        default-expand-all
      />
      <template #footer>
        <el-button @click="assignDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="assignLoading" @click="handleAssign">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getRoleList, addRole, updateRole, deleteRole, assignMenus, getRoleMenus } from '../../api/role'
import { getMenuList } from '../../api/menu'
import { formatDateTime } from '../../utils/date'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const assignLoading = ref(false)
const tableData = ref([])
const allMenus = ref([])
const dialogVisible = ref(false)
const assignDialogVisible = ref(false)
const isEdit = ref(false)
const dialogFormRef = ref(null)
const menuTreeRef = ref(null)
const dialogTitle = ref('')
const currentRoleId = ref(null)
const checkedMenuIds = ref([])

const visibleMenus = computed(() => {
  return allMenus.value || []
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const dialogForm = reactive({
  id: null,
  roleName: '',
  roleCode: '',
  description: '',
  status: 1
})

const dialogRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

async function loadMenus() {
  try {
    const res = await getMenuList()
    allMenus.value = res.data || []
  } catch (e) {
    allMenus.value = []
  }
}

async function loadData() {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    const res = await getRoleList(params)
    const data = res.data || {}
    tableData.value = data.list || data.records || []
    pagination.total = data.total || 0
  } catch (e) {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

function resetDialogForm() {
  dialogForm.id = null
  dialogForm.roleName = ''
  dialogForm.roleCode = ''
  dialogForm.description = ''
  dialogForm.status = 1
}

function openAddDialog() {
  isEdit.value = false
  dialogTitle.value = '新增角色'
  resetDialogForm()
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  dialogTitle.value = '编辑角色'
  Object.assign(dialogForm, {
    id: row.id,
    roleName: row.roleName,
    roleCode: row.roleCode,
    description: row.description || '',
    status: row.status
  })
  dialogVisible.value = true
}

async function openAssignDialog(row) {
  currentRoleId.value = row.id
  checkedMenuIds.value = []
  try {
    const res = await getRoleMenus(row.id)
    const menuIds = res.data || []
    checkedMenuIds.value = Array.isArray(menuIds) ? getLeafIds(menuIds, visibleMenus.value) : []
  } catch (e) {
    checkedMenuIds.value = []
  }
  assignDialogVisible.value = true
}

function getLeafIds(selectedIds, menus) {
  const leafIds = []
  function traverse(list) {
    for (const menu of list) {
      if (menu.children && menu.children.length > 0) {
        traverse(menu.children)
      } else {
        if (selectedIds.includes(menu.id)) {
          leafIds.push(menu.id)
        }
      }
    }
  }
  traverse(menus)
  return leafIds
}

async function handleSubmit() {
  const valid = await dialogFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateRole({ ...dialogForm })
      ElMessage.success('更新成功')
    } else {
      const { id, ...data } = dialogForm
      await addRole(data)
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

async function handleAssign() {
  assignLoading.value = true
  try {
    const checkedKeys = menuTreeRef.value.getCheckedKeys()
    const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys()
    const menuIds = [...checkedKeys, ...halfCheckedKeys]
    await assignMenus(currentRoleId.value, menuIds)
    ElMessage.success('分配成功')
    assignDialogVisible.value = false
  } catch (e) {
    // handled by interceptor
  } finally {
    assignLoading.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定要删除该角色吗？', '提示', { type: 'warning' })
    await deleteRole(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // cancelled or error
  }
}

onMounted(() => {
  loadMenus()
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
