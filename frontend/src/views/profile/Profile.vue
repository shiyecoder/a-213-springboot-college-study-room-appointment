<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <div class="profile-card">
          <h3 class="card-title">头像设置</h3>
          <div class="avatar-section">
            <el-upload
              class="avatar-uploader"
            action="/api/user/uploadAvatar"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
            :with-credentials="true"
            name="file"
            >
              <el-avatar :size="120" :src="avatarUrl" class="avatar-display">
                <el-icon :size="40"><User /></el-icon>
              </el-avatar>
              <div class="avatar-overlay">
                <el-icon :size="24"><Camera /></el-icon>
                <span>更换头像</span>
              </div>
            </el-upload>
            <p class="avatar-tip">点击头像更换，支持 JPG/PNG 格式，大小不超过 2MB</p>
          </div>
          <div class="user-basic-info">
            <p><strong>用户名：</strong>{{ userStore.username }}</p>
            <p><strong>角色：</strong>{{ roleName }}</p>
          </div>
        </div>
      </el-col>

      <el-col :span="16">
        <div class="profile-card">
          <h3 class="card-title">基本信息</h3>
          <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="80px" style="max-width: 500px">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="profileForm.gender">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="profileLoading" @click="handleUpdateProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </div>

        <div class="profile-card" style="margin-top: 20px">
          <h3 class="card-title">修改密码</h3>
          <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px" style="max-width: 500px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="passwordLoading" @click="handleUpdatePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { updateProfile, updatePassword } from '../../api/user'
import { useUserStore } from '../../store'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const profileFormRef = ref(null)
const passwordFormRef = ref(null)
const profileLoading = ref(false)
const passwordLoading = ref(false)

const avatarUrl = computed(() => {
  const avatar = userStore.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return avatar
})

const roleName = computed(() => {
  const roleId = userStore.roleId
  if (roleId === 1 || roleId === '1') return '管理员'
  if (roleId === 2 || roleId === '2') return '用户'
  if (roleId === 3 || roleId === '3') return '工作人员'
  return userStore.userInfo?.roleName || '用户'
})

const profileForm = reactive({
  realName: '',
  phone: '',
  email: '',
  gender: null
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const profileRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }]
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

function initProfileForm() {
  const info = userStore.userInfo
  if (info) {
    profileForm.realName = info.realName || ''
    profileForm.phone = info.phone || ''
    profileForm.email = info.email || ''
    profileForm.gender = info.gender || null
  }
}

function handleAvatarSuccess(response) {
  if (response.code === 200) {
    const newAvatar = response.data
    const updatedInfo = { ...userStore.userInfo, avatar: newAvatar }
    userStore.setUserInfo(updatedInfo)
    ElMessage.success('头像更新成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

function beforeAvatarUpload(file) {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传 JPG/PNG 格式图片')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

async function handleUpdateProfile() {
  const valid = await profileFormRef.value.validate().catch(() => false)
  if (!valid) return
  profileLoading.value = true
  try {
    await updateProfile({ ...profileForm })
    const updatedInfo = { ...userStore.userInfo, ...profileForm }
    userStore.setUserInfo(updatedInfo)
    ElMessage.success('信息更新成功')
  } catch (e) {
    // handled by interceptor
  } finally {
    profileLoading.value = false
  }
}

async function handleUpdatePassword() {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return
  passwordLoading.value = true
  try {
    await updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    setTimeout(() => {
      userStore.logout()
    }, 1500)
  } catch (e) {
    // handled by interceptor
  } finally {
    passwordLoading.value = false
  }
}

onMounted(async () => {
  await userStore.fetchUserInfo()
  initProfileForm()
})
</script>

<style scoped>
.profile-container {
  padding: 0;
}

.profile-card {
  background: #fff;
  border-radius: 4px;
  padding: 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 24px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 24px;
}

.avatar-uploader {
  position: relative;
  cursor: pointer;
  display: inline-block;
  border-radius: 50%;
  overflow: hidden;
}

.avatar-display {
  background-color: #1890ff;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  opacity: 0;
  transition: opacity 0.3s;
  font-size: 12px;
  gap: 4px;
}

.avatar-uploader:hover .avatar-overlay {
  opacity: 1;
}

.avatar-tip {
  margin-top: 12px;
  font-size: 12px;
  color: #8c8c8c;
  text-align: center;
}

.user-basic-info {
  text-align: center;
  border-top: 1px solid #f0f0f0;
  padding-top: 16px;
}

.user-basic-info p {
  margin-bottom: 8px;
  font-size: 14px;
  color: #555;
}
</style>
