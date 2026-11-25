<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="logo-area">
        <img src="" alt="" class="logo-icon" style="display:none" />
        <span v-show="!isCollapse" class="logo-text">自习室预约系统</span>
        <span v-show="isCollapse" class="logo-text-mini">自</span>
      </div>
      <el-scrollbar class="menu-scrollbar">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :unique-opened="true"
          background-color="#001529"
          text-color="rgba(255,255,255,0.65)"
          active-text-color="#fff"
          router
        >
          <template v-for="menu in filteredMenus" :key="menu.id">
            <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="menu.path || String(menu.id)">
              <template #title>
                <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
                <span>{{ menu.menuName || menu.name }}</span>
              </template>
              <el-menu-item
                v-for="child in filterVisible(menu.children)"
                :key="child.id"
                :index="child.path"
              >
                <el-icon v-if="child.icon"><component :is="child.icon" /></el-icon>
                <span>{{ child.menuName || child.name }}</span>
              </el-menu-item>
            </el-sub-menu>
            <el-menu-item v-else :index="menu.path">
              <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
              <span>{{ menu.menuName || menu.name }}</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>
    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Expand v-if="isCollapse" />
            <Fold v-else />
          </el-icon>
          <span class="header-title">高校自习室预约管理系统</span>
        </div>
        <div class="header-right">
          <div class="user-info" @click="goProfile">
            <el-avatar :size="32" :src="avatarUrl" class="user-avatar">
              <el-icon :size="18"><User /></el-icon>
            </el-avatar>
            <span class="username">{{ userStore.username }}</span>
          </div>
          <el-button type="danger" link @click="handleLogout" class="logout-btn">
            <el-icon><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </el-header>
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../store'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)

const activeMenu = computed(() => {
  return route.path
})

const avatarUrl = computed(() => {
  if (userStore.avatar) {
    if (userStore.avatar.startsWith('http')) return userStore.avatar
    return userStore.avatar
  }
  return ''
})

const filteredMenus = computed(() => {
  return filterVisible(userStore.menus)
})

function filterVisible(menus) {
  if (!menus) return []
  return menus.filter(m => m.visible !== 0 && m.visible !== '0')
}

function toggleCollapse() {
  isCollapse.value = !isCollapse.value
}

function goProfile() {
  router.push('/profile')
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await userStore.logout()
  } catch (e) {
    // cancelled
  }
}

onMounted(async () => {
  if (userStore.isLoggedIn) {
    await userStore.fetchUserMenus()
  }
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
  overflow: hidden;
}

.layout-aside {
  background-color: #001529;
  transition: width 0.3s;
  overflow: hidden;
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  white-space: nowrap;
  overflow: hidden;
}

.logo-text-mini {
  font-size: 20px;
  font-weight: 700;
}

.menu-scrollbar {
  height: calc(100vh - 60px);
}

.layout-header {
  background-color: #001529;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  color: #fff;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #fff;
}

.collapse-btn:hover {
  color: #1890ff;
}

.header-title {
  font-size: 17px;
  font-weight: 600;
  color: #fff;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.user-info:hover .username {
  color: #1890ff;
}

.user-avatar {
  background-color: #1890ff;
}

.username {
  color: rgba(255, 255, 255, 0.85);
  font-size: 14px;
  transition: color 0.3s;
}

.logout-btn {
  color: rgba(255, 255, 255, 0.65) !important;
  font-size: 14px;
}

.logout-btn:hover {
  color: #f5222d !important;
}

.layout-main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}

:deep(.el-menu) {
  border-right: none;
}

:deep(.el-sub-menu__title:hover),
:deep(.el-menu-item:hover) {
  background-color: rgba(24, 144, 255, 0.2) !important;
}

:deep(.el-menu-item.is-active) {
  background-color: #1890ff !important;
  color: #fff !important;
}
</style>
