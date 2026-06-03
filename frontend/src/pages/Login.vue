<template>
  <el-form :model="form" class="login-form">
    <el-form-item>
      <el-input v-model="form.username" placeholder="用户名"></el-input>
    </el-form-item>
    <el-form-item>
      <el-input v-model="form.password" placeholder="密码" show-password></el-input>
    </el-form-item>
    <el-form-item>
      <el-button type="primary" @click="doLogin">登录</el-button>
    </el-form-item>
  </el-form>
</template>

<script>
import axios from 'axios'
import { reactive } from 'vue'
export default {
  emits: ['login'],
  setup(_, { emit }) {
    const form = reactive({ username: '', password: '' })
    async function doLogin() {
      const res = await axios.post('/api/login', form)
      if (res.data && res.data.status === 'ok') emit('login', res.data.user)
      else alert('登录失败')
    }
    return { form, doLogin }
  }
}
</script>
