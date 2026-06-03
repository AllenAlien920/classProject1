<template>
  <el-container>
    <el-header>在线考试系统</el-header>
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
    return { user, onLogin }
  }
}
</script>
