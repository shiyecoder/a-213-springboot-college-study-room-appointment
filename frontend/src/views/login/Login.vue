<template>
  <div class="login-page">
    <div class="login-bg"></div>
    <div class="login-mask"></div>

    <div class="login-wrapper">
      <div class="brand-side">
        <div class="brand-content">
          <div class="brand-logo">
            <el-icon :size="36"><Reading /></el-icon>
          </div>
          <h1>高校自习室预约管理系统</h1>
          <p class="brand-en">College Study Room Reservation System</p>
          <ul class="brand-features">
            <li><el-icon><Calendar /></el-icon>便捷预约 · 在线选座</li>
            <li><el-icon><MapLocation /></el-icon>多楼栋覆盖 · 实时查询</li>
            <li><el-icon><CircleCheck /></el-icon>签到管理 · 高效运营</li>
            <li><el-icon><DataAnalysis /></el-icon>数据统计 · 智能分析</li>
          </ul>
        </div>
      </div>

      <div class="form-side">
        <div class="form-inner">
          <h2>账号登录</h2>
          <el-form ref="formRef" :model="form" :rules="rules" size="large" class="login-form" hide-required-asterisk>
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" clearable />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
            </el-form-item>
            <div class="form-extra">
              <router-link to="/forgot-password">忘记密码？</router-link>
            </div>
            <el-form-item>
              <el-button type="primary" class="submit-btn" :loading="loading" @click="handleLogin">登 录</el-button>
            </el-form-item>
          </el-form>
          <p class="switch-link">还没有账号？ <router-link to="/register">立即注册</router-link></p>
        </div>
      </div>
    </div>

    <footer class="page-footer">© 2026 高校自习室预约管理系统</footer>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) { /* interceptor */ }
  finally { loading.value = false }
}
</script>

<style scoped>
.login-page {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}
.login-bg {
  position: fixed; inset: 0;
  background: url('../../assets/login-bg.jpg') center/cover no-repeat;
  filter: blur(2px) brightness(0.7);
}
.login-mask {
  position: fixed; inset: 0;
  background: linear-gradient(120deg, rgba(0,21,41,.72) 0%, rgba(0,50,80,.55) 100%);
}

.login-wrapper {
  position: relative; z-index: 2;
  display: flex;
  width: 820px;
  min-height: 460px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 12px 48px rgba(0,0,0,.35);
}

.brand-side {
  flex: 1;
  background: rgba(0,21,41,.88);
  padding: 48px 32px;
  display: flex;
  align-items: center;
}
.brand-content { color: #fff; }
.brand-logo {
  width: 56px; height: 56px; border-radius: 12px;
  background: rgba(24,144,255,.18);
  display: flex; align-items: center; justify-content: center;
  color: #4db8ff; margin-bottom: 20px;
}
.brand-content h1 { font-size: 20px; font-weight: 600; margin-bottom: 6px; }
.brand-en { font-size: 11px; color: rgba(255,255,255,.4); letter-spacing: .5px; margin-bottom: 32px; }
.brand-features { list-style: none; padding: 0; margin: 0; }
.brand-features li {
  display: flex; align-items: center; gap: 8px;
  font-size: 13px; color: rgba(255,255,255,.7);
  margin-bottom: 14px;
}
.brand-features li .el-icon { color: #4db8ff; font-size: 16px; }

.form-side {
  width: 380px;
  background: #fff;
  display: flex; align-items: center; justify-content: center;
  padding: 40px 36px;
}
.form-inner { width: 100%; }
.form-inner h2 { font-size: 22px; font-weight: 600; color: #1a1a1a; margin-bottom: 28px; }

.login-form :deep(.el-input__wrapper) { border-radius: 6px; }
.form-extra { text-align: right; margin: -4px 0 8px; }
.form-extra a { font-size: 13px; color: #1890ff; text-decoration: none; }
.form-extra a:hover { color: #40a9ff; }

.submit-btn {
  width: 100%; height: 42px; font-size: 15px; border-radius: 6px;
  letter-spacing: 4px;
}

.switch-link { text-align: center; font-size: 13px; color: #999; margin-top: 20px; }
.switch-link a { color: #1890ff; text-decoration: none; font-weight: 500; }
.switch-link a:hover { color: #40a9ff; }

.page-footer {
  position: fixed; bottom: 16px; left: 0; right: 0;
  text-align: center; font-size: 12px; color: rgba(255,255,255,.35); z-index: 2;
}
</style>
