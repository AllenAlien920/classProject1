<template>
  <div>
    <div v-if="!selected">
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
    <div v-else>
      <ExamTaking :exam="selected" :user="user" @finished="onFinished" @close="selected = null" />
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import { ref } from 'vue'
import ExamTaking from './ExamTaking.vue'
export default {
  props: ['user'],
  components: { ExamTaking },
  setup() {
    const exams = ref([])
    const selected = ref(null)
    async function loadExams() { exams.value = (await axios.get('/api/exams')).data }
    function startExam(exam) { selected.value = exam }
    function onFinished(result) { alert('考试完成，得分: ' + result.total); selected.value = null }
    loadExams()
    return { exams, loadExams, startExam, selected, onFinished }
  }
}
</script>
