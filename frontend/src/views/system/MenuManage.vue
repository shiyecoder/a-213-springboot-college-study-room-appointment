<template>
  <div class="page-container">
    <div class="table-toolbar">
      <el-button type="primary" @click="openAddDialog(null)">
        <el-icon><Plus /></el-icon> 新增菜单
      </el-button>
    </div>

    <el-table
      :data="filteredMenus"
      border
      stripe
      v-loading="loading"
      style="width: 100%"
      row-key="id"
      :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
      default-expand-all
    >
      <el-table-column prop="menuName" label="菜单名称" align="left" />
      <el-table-column prop="icon" label="图标" align="center">
        <template #default="{ row }">
          <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="path" label="路径" align="center" />
      <el-table-column prop="component" label="组件" align="center" />
      <el-table-column prop="sortOrder" label="排序" align="center" />
      <el-table-column prop="visible" label="是否可见" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.visible === 1 || row.visible === '1'" type="success">可见</el-tag>
          <el-tag v-else type="info">隐藏</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1 || row.status === '1'" type="success">启用</el-tag>
          <el-tag v-else type="danger">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="240">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="openAddDialog(row.id)">新增子菜单</el-button>
          <el-button type="warning" link size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="520px" destroy-on-close>
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="100px">
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="dialogForm.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="dialogForm.parentId"
            :data="menuTreeOptions"
            :props="{ label: 'menuName', value: 'id', children: 'children' }"
            placeholder="请选择上级菜单（留空为顶级）"
            check-strictly
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="路径" prop="path">
          <el-input v-model="dialogForm.path" placeholder="请输入路径，如 /user/list" />
        </el-form-item>
        <el-form-item label="组件" prop="component">
          <el-input v-model="dialogForm.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="dialogForm.icon" placeholder="请输入图标名称，如 User" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="dialogForm.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="是否可见" prop="visible">
          <el-radio-group v-model="dialogForm.visible">
            <el-radio :value="1">可见</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { getMenuList, addMenu, updateMenu, deleteMenu } from '../../api/menu'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitLoading = ref(false)
const allMenus = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const dialogFormRef = ref(null)
const dialogTitle = ref('')

const filteredMenus = computed(() => {
  return allMenus.value || []
})

const menuTreeOptions = computed(() => {
  const top = [{ id: 0, menuName: '顶级菜单', children: allMenus.value || [] }]
  return top
})

const dialogForm = reactive({
  id: null,
  menuName: '',
  parentId: null,
  path: '',
  component: '',
  icon: '',
  sortOrder: 0,
  visible: 1,
  status: 1
})

const dialogRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }]
}

async function loadData() {
  loading.value = true
  try {
    const res = await getMenuList()
    allMenus.value = res.data || []
  } catch (e) {
    allMenus.value = []
  } finally {
    loading.value = false
  }
}

function resetDialogForm() {
  dialogForm.id = null
  dialogForm.menuName = ''
  dialogForm.parentId = null
  dialogForm.path = ''
  dialogForm.component = ''
  dialogForm.icon = ''
  dialogForm.sortOrder = 0
  dialogForm.visible = 1
  dialogForm.status = 1
}

function openAddDialog(parentId) {
  isEdit.value = false
  dialogTitle.value = '新增菜单'
  resetDialogForm()
  dialogForm.parentId = parentId || 0
  dialogVisible.value = true
}

function openEditDialog(row) {
  isEdit.value = true
  dialogTitle.value = '编辑菜单'
  Object.assign(dialogForm, {
    id: row.id,
    menuName: row.menuName,
    parentId: row.parentId,
    path: row.path || '',
    component: row.component || '',
    icon: row.icon || '',
    sortOrder: row.sortOrder || 0,
    visible: row.visible,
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
      await updateMenu({ ...dialogForm })
      ElMessage.success('更新成功')
    } else {
      const { id, ...data } = dialogForm
      await addMenu(data)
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
    await ElMessageBox.confirm('确定要删除该菜单吗？如果有子菜单会一起删除。', '提示', { type: 'warning' })
    await deleteMenu(row.id)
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
</style>
