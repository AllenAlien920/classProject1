<template>
  <div>
    <el-button type="primary" @click="loadExams">刷新考试列表</el-button>
    <el-table :data="exams" style="width: 100%">
      <el-table-column prop="name" label="考试名称" />
      <el-table-column label="操作">
        <template #default="{row}">
          <el-button type="success" @click="startExam(row)">开始</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import axios from 'axios'
import { ref } from 'vue'
export default {
  props: ['user'],
  setup() {
    const exams = ref([])
    async function loadExams() { exams.value = (await axios.get('/api/exams')).data }
    function startExam(exam) { alert('开始考试: ' + exam.name) }
    loadExams()
    return { exams, loadExams, startExam }
  }
}
</script>
