<template>
  <div class="auth-panel">
    <el-tabs v-model="activeTab" stretch>
      <el-tab-pane label="登录" name="login">
        <el-form :model="loginForm" class="auth-form" @submit.prevent="doLogin">
          <el-form-item>
            <el-input v-model="loginForm.username" placeholder="用户名" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="loginForm.password" placeholder="密码" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" style="width: 100%" @click="doLogin">登录</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
      <el-tab-pane label="注册" name="register">
        <el-form :model="registerForm" class="auth-form" @submit.prevent="doRegister">
          <el-form-item>
            <el-input v-model="registerForm.username" placeholder="用户名（字母、数字、下划线）" maxlength="50" />
          </el-form-item>
          <el-form-item>
            <el-input v-model="registerForm.password" placeholder="密码（至少 6 位）" show-password />
          </el-form-item>
          <el-form-item>
            <el-input v-model="registerForm.confirmPassword" placeholder="确认密码" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="success" :loading="loading" style="width: 100%" @click="doRegister">注册</el-button>
          </el-form-item>
        </el-form>
        <p class="auth-hint">注册账号为普通用户，可参加考试；管理员账号由系统预置。</p>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import axios from 'axios'
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'

export default {
  emits: ['login'],
  setup(_, { emit }) {
    const activeTab = ref('login')
    const loading = ref(false)
    const loginForm = reactive({ username: '', password: '' })
    const registerForm = reactive({ username: '', password: '', confirmPassword: '' })

    async function doLogin() {
      if (!loginForm.username?.trim() || !loginForm.password) {
        ElMessage.warning('请输入用户名和密码')
        return
      }
      loading.value = true
      try {
        const res = await axios.post('/api/login', {
          username: loginForm.username.trim(),
          password: loginForm.password
        })
        if (res.data?.status === 'ok') {
          emit('login', res.data.user)
          ElMessage.success('登录成功')
        } else {
          ElMessage.error(res.data?.message || '登录失败')
        }
      } catch {
        ElMessage.error('登录失败，请检查网络或后端服务')
      } finally {
        loading.value = false
      }
    }

    async function doRegister() {
      if (!registerForm.username?.trim() || !registerForm.password || !registerForm.confirmPassword) {
        ElMessage.warning('请填写完整注册信息')
        return
      }
      loading.value = true
      try {
        const res = await axios.post('/api/register', {
          username: registerForm.username.trim(),
          password: registerForm.password,
          confirmPassword: registerForm.confirmPassword
        })
        if (res.data?.status === 'ok') {
          ElMessage.success('注册成功，已自动登录')
          emit('login', res.data.user)
        } else {
          ElMessage.error(res.data?.message || '注册失败')
        }
      } catch {
        ElMessage.error('注册失败，请检查网络或后端服务')
      } finally {
        loading.value = false
      }
    }

    return { activeTab, loading, loginForm, registerForm, doLogin, doRegister }
  }
}
</script>

<style scoped>
.auth-panel {
  max-width: 400px;
  margin: 0 auto;
}
.auth-form {
  margin-top: 8px;
}
.auth-hint {
  margin: 0;
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
}
</style>
