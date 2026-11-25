<template>
  <div class="forgot-page">
    <div class="forgot-bg"></div>
    <div class="forgot-mask"></div>

    <div class="forgot-card">
      <div class="card-header">
        <div class="header-icon"><el-icon :size="28"><Key /></el-icon></div>
        <h2>找回密码</h2>
      </div>

      <el-steps :active="step" align-center finish-status="success" class="step-bar">
        <el-step title="验证身份" />
        <el-step title="设置新密码" />
        <el-step title="完成" />
      </el-steps>

      <el-form v-if="step === 0" ref="verifyFormRef" :model="verifyForm" :rules="verifyRules" label-width="0" size="large">
        <el-form-item prop="username">
          <el-input v-model="verifyForm.username" placeholder="用户名" prefix-icon="User" clearable />
        </el-form-item>
        <el-form-item prop="email">
          <el-input v-model="verifyForm.email" placeholder="注册时填写的邮箱" prefix-icon="Message" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="full-btn" :loading="loading" @click="handleVerify">下一步</el-button>
        </el-form-item>
      </el-form>

      <el-form v-if="step === 1" ref="resetFormRef" :model="resetForm" :rules="resetRules" label-width="0" size="large">
        <el-form-item prop="newPassword">
          <el-input v-model="resetForm.newPassword" type="password" placeholder="新密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input v-model="resetForm.confirmPassword" type="password" placeholder="确认新密码" prefix-icon="Lock" show-password @keyup.enter="handleReset" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="full-btn" :loading="loading" @click="handleReset">重置密码</el-button>
        </el-form-item>
      </el-form>

      <div v-if="step === 2" class="done-block">
        <el-icon class="done-icon"><CircleCheck /></el-icon>
        <p class="done-title">密码重置成功</p>
        <p class="done-hint">请使用新密码登录</p>
        <el-button type="primary" class="full-btn" @click="$router.push('/login')">返回登录</el-button>
      </div>

      <div class="back-link">
        <router-link to="/login"><el-icon><ArrowLeft /></el-icon> 返回登录</router-link>
      </div>
    </div>

    <footer class="page-footer">© 2026 高校自习室预约管理系统</footer>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { resetPassword } from '../../api/auth'
import { ElMessage } from 'element-plus'

const step = ref(0)
const loading = ref(false)
const verifyFormRef = ref(null)
const resetFormRef = ref(null)

const verifyForm = reactive({ username: '', email: '' })
const resetForm = reactive({ newPassword: '', confirmPassword: '' })

const verifyRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

const validateConfirm = (rule, value, cb) => {
  if (value !== resetForm.newPassword) cb(new Error('两次密码不一致'))
  else cb()
}

const resetRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

async function handleVerify() {
  const valid = await verifyFormRef.value.validate().catch(() => false)
  if (!valid) return
  step.value = 1
}

async function handleReset() {
  const valid = await resetFormRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await resetPassword({
      username: verifyForm.username,
      email: verifyForm.email,
      newPassword: resetForm.newPassword
    })
    step.value = 2
  } catch (e) {
    ElMessage.error('重置失败，请检查用户名和邮箱是否匹配')
    step.value = 0
  } finally { loading.value = false }
}
</script>

<style scoped>
.forgot-page {
  width: 100vw; height: 100vh;
  display: flex; align-items: center; justify-content: center;
  position: relative;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}
.forgot-bg {
  position: fixed; inset: 0;
  background: url('../../assets/login-bg.jpg') center/cover no-repeat;
  filter: blur(2px) brightness(0.7);
}
.forgot-mask {
  position: fixed; inset: 0;
  background: linear-gradient(120deg, rgba(0,21,41,.72) 0%, rgba(0,50,80,.55) 100%);
}

.forgot-card {
  position: relative; z-index: 2;
  width: 430px;
  padding: 36px 36px 28px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 12px 48px rgba(0,0,0,.35);
}

.card-header { text-align: center; margin-bottom: 20px; }
.header-icon {
  width: 48px; height: 48px; border-radius: 10px;
  background: linear-gradient(135deg, #1890ff, #096dd9);
  display: inline-flex; align-items: center; justify-content: center;
  color: #fff; margin-bottom: 12px;
}
.card-header h2 { font-size: 20px; color: #1a1a1a; font-weight: 600; }

.step-bar { margin-bottom: 24px; }
.forgot-card :deep(.el-input__wrapper) { border-radius: 6px; }

.full-btn {
  width: 100%; height: 42px; font-size: 15px; border-radius: 6px;
  letter-spacing: 3px;
}

.done-block { text-align: center; padding: 12px 0 8px; }
.done-icon { font-size: 56px; color: #52c41a; margin-bottom: 12px; }
.done-title { font-size: 18px; font-weight: 600; color: #1a1a1a; margin-bottom: 4px; }
.done-hint { font-size: 13px; color: #999; margin-bottom: 20px; }

.back-link { text-align: center; margin-top: 16px; }
.back-link a {
  color: #1890ff; font-size: 13px; text-decoration: none;
  display: inline-flex; align-items: center; gap: 4px;
}
.back-link a:hover { color: #40a9ff; }

.page-footer {
  position: fixed; bottom: 16px; left: 0; right: 0;
  text-align: center; font-size: 12px; color: rgba(255,255,255,.35); z-index: 2;
}
</style>
