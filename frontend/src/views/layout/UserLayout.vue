<template>
  <div class="user-layout">
    <header class="top-nav">
      <div class="nav-inner">
        <div class="nav-left">
          <div class="brand" @click="$router.push('/dashboard')">
            <el-icon :size="22" color="#1890ff"><Reading /></el-icon>
            <span class="brand-text">高校自习室预约</span>
          </div>
          <nav class="nav-menu">
            <a v-for="item in menuItems" :key="item.path"
              :class="['nav-link', { active: isActive(item) }]"
              @click="navigate(item)">
              <el-icon v-if="item.icon" :size="16"><component :is="item.icon" /></el-icon>
              {{ item.label }}
            </a>
          </nav>
        </div>
        <div class="nav-right">
          <div class="user-area" @click="$router.push('/profile')">
            <el-avatar :size="30" :src="avatarUrl" class="user-avatar">
              <el-icon :size="16"><User /></el-icon>
            </el-avatar>
            <span class="user-name">{{ userStore.userInfo?.realName || userStore.username }}</span>
          </div>
          <el-button link class="logout-link" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon> 退出
          </el-button>
        </div>
      </div>
    </header>
    <main class="user-main">
      <router-view />
    </main>
    <footer class="user-footer">
      <span>© 2026 高校自习室预约管理系统</span>
    </footer>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../../store'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const avatarUrl = computed(() => {
  if (userStore.avatar) {
    if (userStore.avatar.startsWith('http')) return userStore.avatar
    return userStore.avatar
  }
  return ''
})

const menuItems = computed(() => {
  const menus = filterVisible(userStore.menus)
  const flat = []
  const labelMap = {
    '首页': '首页',
    '资源管理': '自习室',
    '自习室列表': '自习室',
    '预约管理': '我的预约',
    '我的预约': '我的预约',
    '签到管理': '签到',
    '签到列表': '签到',
    '公告管理': '公告',
    '公告列表': '公告',
    '互动管理': '互动',
    '留言管理': '留言反馈',
    '留言列表': '留言反馈',
    '投诉管理': '投诉',
    '投诉列表': '投诉',
    '个人信息': '个人中心',
  }
  menus.forEach(m => {
    const name = m.menuName || m.name
    if (m.children && m.children.length > 0) {
      const visibleChildren = filterVisible(m.children)
      if (visibleChildren.length === 1) {
        const child = visibleChildren[0]
        const childName = child.menuName || child.name
        flat.push({ path: child.path, label: labelMap[childName] || labelMap[name] || childName.replace('列表', '').replace('管理', ''), icon: m.icon, childPaths: [child.path] })
      } else {
        visibleChildren.forEach(child => {
          const childName = child.menuName || child.name
          flat.push({ path: child.path, label: labelMap[childName] || childName.replace('列表', '').replace('管理', ''), icon: child.icon || m.icon, childPaths: [child.path] })
        })
      }
    } else if (m.path) {
      flat.push({ path: m.path, label: labelMap[name] || name.replace('列表', '').replace('管理', ''), icon: m.icon, childPaths: [m.path] })
    }
  })
  return flat
})

function filterVisible(menus) {
  if (!menus) return []
  return menus.filter(m => m.visible !== 0 && m.visible !== '0')
}

function isActive(item) {
  return item.childPaths?.some(p => route.path === p || route.path.startsWith(p + '/'))
    || route.path === item.path
}

function navigate(item) {
  router.push(item.path)
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
    })
    await userStore.logout()
  } catch (e) {}
}

onMounted(async () => {
  if (userStore.isLoggedIn) {
    await userStore.fetchUserMenus()
  }
})
</script>

<style scoped>
.user-layout {
  min-height: 100vh; display: flex; flex-direction: column;
  background: #f5f7fa;
}

.top-nav {
  background: #fff; box-shadow: 0 1px 6px rgba(0,0,0,.08);
  position: sticky; top: 0; z-index: 100;
}
.nav-inner {
  max-width: 1280px; margin: 0 auto;
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 24px; height: 60px;
}
.nav-left { display: flex; align-items: center; gap: 40px; }
.brand {
  display: flex; align-items: center; gap: 8px; cursor: pointer;
  user-select: none; flex-shrink: 0;
}
.brand-text { font-size: 17px; font-weight: 700; color: #1a1a1a; white-space: nowrap; }

.nav-menu { display: flex; align-items: center; gap: 4px; }
.nav-link {
  display: flex; align-items: center; gap: 4px;
  padding: 8px 14px; border-radius: 6px;
  font-size: 14px; color: #595959; cursor: pointer;
  transition: all .2s; text-decoration: none; white-space: nowrap;
  user-select: none;
}
.nav-link:hover { background: #f0f5ff; color: #1890ff; }
.nav-link.active {
  background: #e6f4ff; color: #1890ff; font-weight: 600;
}

.nav-right { display: flex; align-items: center; gap: 16px; }
.user-area {
  display: flex; align-items: center; gap: 8px; cursor: pointer;
  padding: 4px 8px; border-radius: 6px; transition: background .2s;
}
.user-area:hover { background: #f5f5f5; }
.user-avatar { background: #1890ff; flex-shrink: 0; }
.user-name { font-size: 14px; color: #333; white-space: nowrap; }
.logout-link { color: #999 !important; font-size: 13px; }
.logout-link:hover { color: #f5222d !important; }

.user-main {
  flex: 1; max-width: 1280px; width: 100%; margin: 0 auto;
  padding: 24px 24px 40px;
}

.user-footer {
  text-align: center; padding: 16px 0;
  font-size: 12px; color: #bbb; border-top: 1px solid #f0f0f0;
  background: #fff;
}
</style>
