<template>
  <div class="register-page">
    <div class="reg-bg"></div>
    <div class="reg-mask"></div>

    <div class="reg-wrapper">
      <div class="brand-side">
        <div class="brand-content">
          <div class="brand-logo">
            <el-icon :size="36"><Reading /></el-icon>
          </div>
          <h1>高校自习室预约管理系统</h1>
          <p class="brand-en">College Study Room Reservation System</p>
          <div class="tips-box">
            <h3>注册须知</h3>
            <ul>
              <li>请使用真实信息注册</li>
              <li>注册后需管理员审核通过方可使用</li>
              <li>一个账号仅限本人使用</li>
              <li>如遇问题请联系管理员</li>
            </ul>
          </div>
        </div>
      </div>

      <div class="form-side">
        <div class="form-inner">
          <h2>新用户注册</h2>
          <el-form ref="formRef" :model="form" :rules="rules" size="large" label-width="0" class="reg-form" hide-required-asterisk>
            <el-form-item prop="username">
              <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" clearable />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码" prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item prop="realName">
              <el-input v-model="form.realName" placeholder="真实姓名" prefix-icon="Postcard" />
            </el-form-item>
            <el-form-item prop="phone">
              <el-input v-model="form.phone" placeholder="手机号" prefix-icon="Phone" />
            </el-form-item>
            <el-form-item prop="email">
              <el-input v-model="form.email" placeholder="邮箱" prefix-icon="Message" />
            </el-form-item>
            <el-form-item prop="gender">
              <el-radio-group v-model="form.gender" class="gender-group">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="submit-btn" :loading="loading" @click="handleRegister">注 册</el-button>
            </el-form-item>
          </el-form>
          <p class="switch-link">已有账号？ <router-link to="/login">返回登录</router-link></p>
        </div>
      </div>
    </div>

    <footer class="page-footer">© 2026 高校自习室预约管理系统</footer>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '../../api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '', password: '', confirmPassword: '',
  realName: '', phone: '', email: '', gender: 1
})

const validateConfirm = (rule, value, cb) => {
  if (value !== form.password) cb(new Error('两次密码不一致'))
  else cb()
}

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }]
}

async function handleRegister() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const { confirmPassword, ...data } = form
    await register(data)
    ElMessage.success('注册成功，请等待管理员审核')
    router.push('/login')
  } catch (e) { /* interceptor */ }
  finally { loading.value = false }
}
</script>

<style scoped>
.register-page {
  width: 100vw; height: 100vh;
  display: flex; align-items: center; justify-content: center;
  position: relative;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}
.reg-bg {
  position: fixed; inset: 0;
  background: url('../../assets/login-bg.jpg') center/cover no-repeat;
  filter: blur(2px) brightness(0.7);
}
.reg-mask {
  position: fixed; inset: 0;
  background: linear-gradient(120deg, rgba(0,21,41,.72) 0%, rgba(0,50,80,.55) 100%);
}

.reg-wrapper {
  position: relative; z-index: 2;
  display: flex;
  width: 860px;
  min-height: 540px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 12px 48px rgba(0,0,0,.35);
}

.brand-side {
  width: 320px;
  background: rgba(0,21,41,.88);
  padding: 44px 28px;
  display: flex; align-items: center;
}
.brand-content { color: #fff; }
.brand-logo {
  width: 52px; height: 52px; border-radius: 10px;
  background: rgba(24,144,255,.18);
  display: flex; align-items: center; justify-content: center;
  color: #4db8ff; margin-bottom: 16px;
}
.brand-content h1 { font-size: 18px; font-weight: 600; margin-bottom: 4px; }
.brand-en { font-size: 11px; color: rgba(255,255,255,.4); margin-bottom: 28px; }
.tips-box h3 { font-size: 14px; margin-bottom: 12px; color: rgba(255,255,255,.85); }
.tips-box ul { list-style: none; padding: 0; margin: 0; }
.tips-box li {
  font-size: 13px; color: rgba(255,255,255,.6);
  margin-bottom: 10px; padding-left: 14px;
  position: relative;
}
.tips-box li::before {
  content: ''; position: absolute; left: 0; top: 7px;
  width: 5px; height: 5px; border-radius: 50%;
  background: #4db8ff;
}

.form-side {
  flex: 1;
  background: #fff;
  padding: 36px 36px;
  display: flex; align-items: center; justify-content: center;
  overflow-y: auto;
}
.form-inner { width: 100%; }
.form-inner h2 { font-size: 20px; font-weight: 600; color: #1a1a1a; margin-bottom: 24px; }

.reg-form :deep(.el-input__wrapper) { border-radius: 6px; }
.gender-group { padding-top: 4px; }

.submit-btn {
  width: 100%; height: 42px; font-size: 15px; border-radius: 6px;
  letter-spacing: 4px;
}

.switch-link { text-align: center; font-size: 13px; color: #999; margin-top: 16px; }
.switch-link a { color: #1890ff; text-decoration: none; font-weight: 500; }
.switch-link a:hover { color: #40a9ff; }

.page-footer {
  position: fixed; bottom: 16px; left: 0; right: 0;
  text-align: center; font-size: 12px; color: rgba(255,255,255,.35); z-index: 2;
}
</style>
