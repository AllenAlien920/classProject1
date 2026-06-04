<template>
  <el-container>
    <el-header class="app-header">
      <span>在线考试系统</span>
      <div v-if="user" class="app-header__user">
        <span>{{ user.username }}</span>
        <el-tag v-if="user.role === 'ADMIN'" type="warning" size="small">管理员</el-tag>
        <el-tag v-else size="small">考生</el-tag>
        <el-button link type="primary" @click="logout">退出</el-button>
      </div>
    </el-header>
    <el-main>
      <Login v-if="!user" @login="onLogin" />
      <ExamList v-else :user="user" />
    </el-main>
  </el-container>
</template>

<script>
import { ref } from 'vue'
import Login from './pages/Login.vue'
import ExamList from './pages/ExamList.vue'

export default {
  components: { Login, ExamList },
  setup() {
    const user = ref(null)
    function onLogin(u) { user.value = u }
    function logout() { user.value = null }
    return { user, onLogin, logout }
  }
}
</script>

<style>
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 18px;
  font-weight: 600;
}
.app-header__user {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: normal;
}
</style>
