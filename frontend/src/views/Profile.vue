<template>
  <div class="profile-container">
    <div class="profile-header">
      <el-button @click="$router.push('/')" type="default" :icon="ArrowLeft" round>
        返回首页
      </el-button>
    </div>

    <el-card class="profile-card" shadow="hover" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span><el-icon><User /></el-icon> 个人中心</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" class="profile-tabs">
        <el-tab-pane label="基本信息" name="info">
          <el-form label-width="100px" class="info-form">
            <el-form-item label="用户名">
              <span class="info-text">{{ userInfo.username }}</span>
            </el-form-item>
            <el-form-item label="角色">
              <span class="info-text">{{ roleText }}</span>
            </el-form-item>
            <el-form-item label="注册时间">
              <span class="info-text">{{ userInfo.createdAt }}</span>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="修改密码" name="password">
          <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="100px" class="password-form">
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input type="password" v-model="pwdForm.oldPassword" placeholder="请输入旧密码" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input type="password" v-model="pwdForm.newPassword" placeholder="请输入新密码" show-password />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input type="password" v-model="pwdForm.confirmPassword" placeholder="请再次输入新密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="updatePassword" :loading="pwdLoading">
                <el-icon><Check /></el-icon> 保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User, ArrowLeft, Check } from '@element-plus/icons-vue'
import { getUserInfo, changePassword } from '../api/user'

const loading = ref(false)
const activeTab = ref('info')

const userInfo = ref({
  username: '',
  createdAt: ''
})

const roleText = localStorage.getItem('role') === 'ROLE_ADMIN' ? '管理员' : '普通用户'

const pwdFormRef = ref(null)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const pwdLoading = ref(false)
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 4, message: '密码长度至少4位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const loadUserInfo = async () => {
  loading.value = true
  try {
    const res = await getUserInfo()
    userInfo.value = res.data
  } catch (err) {
    ElMessage.error(err.response?.data?.message || '获取用户信息失败')
  } finally {
    loading.value = false
  }
}

const updatePassword = async () => {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  pwdLoading.value = true
  try {
    await changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    localStorage.clear()
    setTimeout(() => {
      window.location.href = '/login'
    }, 1500)
  } catch (err) {
    ElMessage.error(err.response?.data?.message || '修改失败')
  } finally {
    pwdLoading.value = false
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-container {
  padding: 24px 20px;
  min-height: calc(100vh - 60px);
  background: linear-gradient(135deg, #f5f7fa 0%, #e9edf2 100%);
}

.profile-header {
  max-width: 1000px;
  margin: 0 auto 16px;
}

.profile-card {
  max-width: 1000px;
  margin: 0 auto;
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.98);
}

.card-header {
  font-size: 20px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #1e293b;
}

.profile-tabs {
  margin-top: 8px;
}

.info-form .info-text {
  line-height: 32px;
  color: #334155;
  background: #f8fafc;
  padding: 0 12px;
  border-radius: 12px;
  display: inline-block;
  min-width: 200px;
}

.password-form {
  max-width: 500px;
}
</style>
